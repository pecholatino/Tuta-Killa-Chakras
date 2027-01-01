package com.example.ui

import android.app.Application
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.model.AiResponseSource
import com.example.model.ChatMessage
import com.example.model.MessageSender
import com.example.model.OrbitSpeed
import com.example.model.ProtocolCategory
import com.example.model.SoundMode
import com.example.model.TherapeuticAiAssistant
import com.example.model.TherapyPhaseStep
import com.example.model.TreatmentProtocol
import java.io.IOException
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "TherapeuticAiVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val GEMINI_API_BASE = "https://generativelanguage.googleapis.com/v1beta"

data class TherapeuticAiUiState(
  val messages: List<ChatMessage> = listOf(TherapeuticAiAssistant.getInitialGreeting()),
  val isLoading: Boolean = false,
  val statusMessage: String? = null,
  val useCloudAi: Boolean = true,
  val errorMessage: String? = null,
  val lastFailedQuery: String? = null,
  val pendingOfflineConfirmQuery: String? = null,
  val pendingOfflineReason: String? = null,
  val usedMantras: Set<String> = emptySet(),
)

class TherapeuticAiViewModel(application: Application) : AndroidViewModel(application) {

  private val jsonSchemaInstruction = """
    Responde ÚNICAMENTE con un objeto JSON válido (sin bloques markdown ni texto fuera del JSON) con esta estructura:
    {
      "responseType": "PROTOCOL" (usa "PROTOCOL" solo si hay un síntoma físico, emocional, de sueño o meta de bienestar humana real; usa "CONVERSATION" para saludos, agradecimientos, preguntas sobre la app o pedidos demasiado vagos que requieran aclarar; usa "REJECT_ABSURD" para palabras sueltas incoherentes o molestias atribuidas a objetos/animales como "me duele la mesa" o "mi perro tiene insomnio"; usa "RED_FLAG" para emergencias médicas graves),
      "assistantMessage": "Respuesta empática, humana y clara en español. Si no corresponde protocolo, conversa o explica con amabilidad por qué no se genera tratamiento.",
      "title": "Título del protocolo (solo si responseType es PROTOCOL)",
      "emoji": "✨",
      "category": "SALUD" (o MENTE, AMOR, DINERO),
      "summary": "Resumen corto",
      "benefits": "Beneficios de bienestar",
      "rationale": "Por qué se eligió esta progresión",
      "consultantGuide": "Guía práctica de uso",
      "mantra": "Mantra único en español (vacío si no es PROTOCOL)",
      "isRedFlag": false,
      "safetyAlert": "",
      "phases": [
        {
          "phaseTitle": "Entrada",
          "carrierHz": 432.0,
          "soundMode": "BINAURAL",
          "beatHz": 7.83,
          "orbitSpeed": "SLOW",
          "durationMinutes": 3,
          "lightColorHex": "#40E0D0",
          "lightColorName": "Turquesa",
          "purpose": "Calma inicial",
          "breathGuide": "Inhala profundo",
          "mantra": "Respiro en paz"
        }
      ]
    }
    REGLAS ESTRICTAS:
    - Cuando responseType sea PROTOCOL, incluye EXACTAMENTE 4 etapas (Entrada, Núcleo 1, Núcleo 2, Cierre), cada una con soundMode en [PURE_TONE, BINAURAL, EIGHT_D], carrierHz entre 80 y 1200, beatHz entre 0.5 y 40.
    - Cuando responseType sea CONVERSATION, REJECT_ABSURD o RED_FLAG, deja "phases": [] y "mantra": "".
  """.trimIndent()

  private val sharedSystemInstructionText = """
    Eres el asistente terapéutico experto en psicoacústica, naturopatía complementaria, frecuencias Solfeggio y entrenamiento EEG de la app Tuta Killa Chakras.
    Mantén un trato cálido, humano, profesional y coherente en español.
    Nunca inventes tratamientos para frases absurdas, objetos inanimados o animales; aclara amablemente que trabajas solo con síntomas y bienestar humanos.
    Ante emergencias médicas o crisis graves (dolor de pecho, dificultad para respirar, desmayos, autolesión), marca responseType="RED_FLAG" y NO generes audio terapéutico.
    $jsonSchemaInstruction
  """.trimIndent()

  @Volatile
  private var discoveredWorkingModel: String? = null

  private val preferredModelCandidates = listOf(
    "gemini-3.5-flash-lite",
    "gemini-flash-latest",
    "gemini-2.5-flash-lite",
    "gemini-2.5-flash",
  )

  private fun configuredApiKey(): String = BuildConfig.GEMINI_API_KEY.trim()

  private fun isApiKeyConfigured(): Boolean {
    val key = configuredApiKey()
    return key.isNotEmpty() &&
      key != "YOUR_GEMINI_API_KEY" &&
      key != "GEMINI_API_KEY_DEFAULT_VALUE" &&
      key != "AIzaSyDummyKeyForBuild"
  }

  private val _uiState = MutableStateFlow(TherapeuticAiUiState())
  val uiState: StateFlow<TherapeuticAiUiState> = _uiState.asStateFlow()

  private fun isNetworkAvailable(): Boolean {
    return runCatching {
      val cm = getApplication<Application>().getSystemService(ConnectivityManager::class.java)
        ?: return false
      val network = cm.activeNetwork ?: return false
      val caps = cm.getNetworkCapabilities(network) ?: return false
      caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrDefault(false)
  }

  private fun isConnectivityFailure(error: Throwable): Boolean {
    if (!isNetworkAvailable()) return true
    var current: Throwable? = error
    while (current != null) {
      if (
        current is UnknownHostException ||
        current is ConnectException ||
        current is SocketException ||
        current is SocketTimeoutException ||
        current is TimeoutCancellationException
      ) {
        return true
      }
      current = current.cause
    }
    return false
  }

  fun setUseCloudAi(enabled: Boolean) {
    _uiState.update {
      it.copy(
        useCloudAi = enabled,
        errorMessage = null,
        pendingOfflineConfirmQuery = null,
        pendingOfflineReason = null,
      )
    }
  }

  fun dismissError() {
    _uiState.update { it.copy(errorMessage = null) }
  }

  fun dismissOfflineConfirm() {
    _uiState.update {
      it.copy(
        pendingOfflineConfirmQuery = null,
        pendingOfflineReason = null,
      )
    }
  }

  fun confirmUseOfflineForPending() {
    val pendingQuery = _uiState.value.pendingOfflineConfirmQuery?.trim().orEmpty()
    _uiState.update {
      it.copy(
        useCloudAi = false,
        pendingOfflineConfirmQuery = null,
        pendingOfflineReason = null,
        errorMessage = null,
      )
    }
    if (pendingQuery.isNotBlank()) {
      runOfflineFallbackFor(pendingQuery)
    }
  }

  fun runOfflineFallbackFor(query: String) {
    val clean = query.trim()
    if (clean.isBlank()) return
    val currentState = _uiState.value
    val offlineMsg = TherapeuticAiAssistant.processUserQuery(
      query = clean,
      recentMantras = currentState.usedMantras,
      conversationHistory = currentState.messages,
    )
    _uiState.update { st ->
      st.copy(
        messages = st.messages + offlineMsg,
        isLoading = false,
        statusMessage = null,
        errorMessage = null,
        lastFailedQuery = null,
        pendingOfflineConfirmQuery = null,
        pendingOfflineReason = null,
        usedMantras = offlineMsg.generatedMantra?.let { st.usedMantras + it } ?: st.usedMantras,
      )
    }
  }

  fun sendQuery(rawQuery: String) {
    val query = rawQuery.trim()
    if (query.isBlank() || _uiState.value.isLoading) return

    val historyBeforeUser = _uiState.value.messages
    val userMsg = ChatMessage(
      id = "user_${System.currentTimeMillis()}",
      sender = MessageSender.USER,
      text = query,
    )
    _uiState.update {
      it.copy(
        messages = it.messages + userMsg,
        errorMessage = null,
        lastFailedQuery = null,
        pendingOfflineConfirmQuery = null,
        pendingOfflineReason = null,
      )
    }

    if (!_uiState.value.useCloudAi) {
      val currentMantras = _uiState.value.usedMantras
      val offlineMsg = TherapeuticAiAssistant.processUserQuery(
        query = query,
        recentMantras = currentMantras,
        conversationHistory = historyBeforeUser,
      )
      _uiState.update { st ->
        st.copy(
          messages = st.messages + offlineMsg,
          isLoading = false,
          statusMessage = null,
          errorMessage = null,
          lastFailedQuery = null,
          usedMantras = offlineMsg.generatedMantra?.let { st.usedMantras + it } ?: st.usedMantras,
        )
      }
      return
    }

    // Seguridad inmediata antes de salir a la nube
    val (localRedFlag, localSafetyAlert) = TherapeuticAiAssistant.detectSafetyAlert(query)
    if (localRedFlag && !localSafetyAlert.isNullOrBlank()) {
      val offlineSafetyMsg = TherapeuticAiAssistant.processUserQuery(
        query = query,
        recentMantras = _uiState.value.usedMantras,
        conversationHistory = historyBeforeUser,
      )
      _uiState.update { st ->
        st.copy(
          messages = st.messages + offlineSafetyMsg,
          isLoading = false,
          statusMessage = null,
        )
      }
      return
    }

    if (!isNetworkAvailable()) {
      _uiState.update {
        it.copy(
          isLoading = false,
          statusMessage = null,
          errorMessage = null,
          pendingOfflineConfirmQuery = query,
          pendingOfflineReason = "No se detectó conexión a internet en tu teléfono.",
        )
      }
      return
    }

    if (!isApiKeyConfigured()) {
      _uiState.update {
        it.copy(
          isLoading = false,
          statusMessage = null,
          errorMessage = "Falta configurar GEMINI_API_KEY en el panel de Secrets para usar Gemini en la nube sin App Check. Puedes usar el Motor Experto Offline ahora mismo.",
          lastFailedQuery = query,
        )
      }
      return
    }

    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isLoading = true,
          statusMessage = "Conversando con Gemini en la nube...",
        )
      }
      try {
        val recentMantras = _uiState.value.usedMantras.takeLastSafe(8)
        val prompt = buildPrompt(query, recentMantras, historyBeforeUser)
        val jsonString = callGeminiWithDiscovery(prompt)

        val cleanJson = cleanJsonOutput(jsonString)
        if (cleanJson.isBlank()) {
          throw IllegalStateException("Gemini devolvió una respuesta vacía.")
        }

        val aiMessage = parseGeminiResponse(query, cleanJson)
        _uiState.update { st ->
          st.copy(
            messages = st.messages + aiMessage,
            isLoading = false,
            statusMessage = null,
            errorMessage = null,
            lastFailedQuery = null,
            usedMantras = aiMessage.generatedMantra?.let { st.usedMantras + it } ?: st.usedMantras,
          )
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Gemini request timed out", e)
        _uiState.update {
          it.copy(
            isLoading = false,
            statusMessage = null,
            errorMessage = null,
            pendingOfflineConfirmQuery = query,
            pendingOfflineReason = "No hubo respuesta de internet o el servidor de Gemini tardó demasiado.",
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Generative AI call failed", e)
        if (isConnectivityFailure(e)) {
          _uiState.update {
            it.copy(
              isLoading = false,
              statusMessage = null,
              errorMessage = null,
              pendingOfflineConfirmQuery = query,
              pendingOfflineReason = "No hay conexión a internet disponible para Gemini.",
            )
          }
        } else {
          val errorDesc = e.localizedMessage ?: "No se pudo completar la consulta con Gemini."
          _uiState.update {
            it.copy(
              isLoading = false,
              statusMessage = null,
              errorMessage = errorDesc,
              lastFailedQuery = query,
            )
          }
        }
      }
    }
  }

  private fun cleanJsonOutput(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.startsWith("```json")) {
      return trimmed.removePrefix("```json").removeSuffix("```").trim()
    }
    if (trimmed.startsWith("```")) {
      return trimmed.removePrefix("```").removeSuffix("```").trim()
    }
    return trimmed
  }

  private fun Set<String>.takeLastSafe(n: Int): List<String> =
    if (size <= n) toList() else toList().takeLast(n)

  private fun buildPrompt(
    query: String,
    recentMantras: List<String>,
    history: List<ChatMessage>,
  ): String =
    buildString {
      val recentTurns = history.filter { it.id != "greeting_0" }.takeLast(6)
      if (recentTurns.isNotEmpty()) {
        append("Contexto reciente de la conversación:\n")
        recentTurns.forEach { msg ->
          val role = if (msg.sender == MessageSender.USER) "Consultante" else "Asistente"
          val summaryLine = msg.recommendedProtocol?.let {
            " [Protocolo previo: ${it.title}, ${it.durationMinutes} min]"
          } ?: ""
          append("- $role: ${msg.text.take(220).replace('\n', ' ')}$summaryLine\n")
        }
        append("\n")
      }
      append("Mensaje actual del consultante: \"$query\"\n")
      if (recentMantras.isNotEmpty()) {
        append("Mantras ya usados recientemente (NO repetir ni parafrasear):\n")
        recentMantras.forEach { append("- $it\n") }
      }
      append("\nRecuerda responder ÚNICAMENTE con el objeto JSON válido siguiendo el esquema indicado.")
    }

  private class GeminiHttpException(
    val statusCode: Int,
    message: String,
  ) : IOException(message)

  private suspend fun callGeminiWithDiscovery(prompt: String): String {
    val apiKey = configuredApiKey()
    val candidates = buildList {
      discoveredWorkingModel?.let { add(it) }
      preferredModelCandidates.forEach { if (it !in this) add(it) }
    }

    var lastException: Exception? = null
    var sawNotFound = false

    for ((index, model) in candidates.withIndex()) {
      val timeoutMs = if (index == 0) PRIMARY_TIMEOUT_MS else FALLBACK_TIMEOUT_MS
      try {
        val text = withTimeout(timeoutMs) {
          executeGenerateContent(model = model, apiKey = apiKey, prompt = prompt)
        }
        discoveredWorkingModel = model
        return text
      } catch (e: CancellationException) {
        if (e is TimeoutCancellationException) {
          currentCoroutineContext().ensureActive()
          lastException = e
          Log.w(TAG, "Model $model timed out", e)
        } else {
          throw e
        }
      } catch (e: GeminiHttpException) {
        lastException = e
        Log.w(TAG, "Model $model failed with HTTP ${e.statusCode}: ${e.message}")
        if (e.statusCode == 404) {
          sawNotFound = true
          continue
        }
        if (e.statusCode in listOf(400, 401, 403)) {
          throw e
        }
      } catch (e: Exception) {
        lastException = e
        Log.w(TAG, "Model $model failed", e)
      }
    }

    if (sawNotFound) {
      val discoveredModels = withTimeout(PRIMARY_TIMEOUT_MS) {
        discoverAvailableFlashModels(apiKey)
      }.filterNot { it in candidates }

      for (model in discoveredModels.take(3)) {
        try {
          val text = withTimeout(FALLBACK_TIMEOUT_MS) {
            executeGenerateContent(model = model, apiKey = apiKey, prompt = prompt)
          }
          discoveredWorkingModel = model
          return text
        } catch (e: CancellationException) {
          if (e is TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            lastException = e
          } else {
            throw e
          }
        } catch (e: Exception) {
          lastException = e
          Log.w(TAG, "Discovered model $model failed", e)
        }
      }
    }

    throw lastException ?: IllegalStateException("No se pudo conectar con ningún modelo Gemini disponible.")
  }

  private suspend fun executeGenerateContent(
    model: String,
    apiKey: String,
    prompt: String,
  ): String = withContext(Dispatchers.IO) {
    val cleanModel = model.removePrefix("models/")
    val endpoint = URL("$GEMINI_API_BASE/models/$cleanModel:generateContent")
    val conn = (endpoint.openConnection() as HttpURLConnection).apply {
      requestMethod = "POST"
      connectTimeout = 15_000
      readTimeout = 25_000
      doOutput = true
      setRequestProperty("Content-Type", "application/json; charset=UTF-8")
      setRequestProperty("x-goog-api-key", apiKey)
    }

    val payload = JSONObject().apply {
      put(
        "systemInstruction",
        JSONObject().put(
          "parts",
          JSONArray().put(JSONObject().put("text", sharedSystemInstructionText))
        )
      )
      put(
        "contents",
        JSONArray().put(
          JSONObject().apply {
            put("role", "user")
            put("parts", JSONArray().put(JSONObject().put("text", prompt)))
          }
        )
      )
      put(
        "generationConfig",
        JSONObject().apply {
          put("temperature", 0.65)
          put("responseMimeType", "application/json")
        }
      )
    }

    try {
      conn.outputStream.use { out ->
        out.write(payload.toString().toByteArray(Charsets.UTF_8))
      }
      val statusCode = conn.responseCode
      val stream = if (statusCode in 200..299) conn.inputStream else conn.errorStream
      val rawBody = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

      if (statusCode !in 200..299) {
        val parsedMsg = runCatching {
          JSONObject(rawBody).optJSONObject("error")?.optString("message").orEmpty()
        }.getOrDefault("")
        val detail = parsedMsg.ifBlank { rawBody.ifBlank { "Error HTTP $statusCode" } }
        throw GeminiHttpException(statusCode, "HTTP $statusCode ($cleanModel): $detail")
      }

      val responseJson = JSONObject(rawBody)
      val candidates = responseJson.optJSONArray("candidates")
      val parts = candidates?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
      val combinedText = buildString {
        if (parts != null) {
          for (i in 0 until parts.length()) {
            val partText = parts.optJSONObject(i)?.optString("text").orEmpty()
            if (partText.isNotBlank()) append(partText)
          }
        }
      }
      combinedText
    } finally {
      conn.disconnect()
    }
  }

  private suspend fun discoverAvailableFlashModels(apiKey: String): List<String> = withContext(Dispatchers.IO) {
    val endpoint = URL("$GEMINI_API_BASE/models")
    val conn = (endpoint.openConnection() as HttpURLConnection).apply {
      requestMethod = "GET"
      connectTimeout = 12_000
      readTimeout = 15_000
      setRequestProperty("x-goog-api-key", apiKey)
    }

    try {
      val statusCode = conn.responseCode
      if (statusCode !in 200..299) return@withContext emptyList()
      val rawBody = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
      val modelsArray = JSONObject(rawBody).optJSONArray("models") ?: return@withContext emptyList()

      val excludedTokens = listOf("tts", "image", "embedding", "aqa", "audio", "robotics", "computer-use", "live")
      val candidates = mutableListOf<String>()
      for (i in 0 until modelsArray.length()) {
        val obj = modelsArray.optJSONObject(i) ?: continue
        val name = obj.optString("name").removePrefix("models/")
        if (!name.contains("gemini") || !name.contains("flash")) continue
        if (excludedTokens.any { name.contains(it) }) continue
        val methods = obj.optJSONArray("supportedGenerationMethods") ?: continue
        val supportsGenerate = (0 until methods.length()).any { idx ->
          methods.optString(idx) == "generateContent"
        }
        if (supportsGenerate) candidates.add(name)
      }

      candidates.sortedBy { name ->
        when {
          name.contains("3.5-flash-lite") -> 0
          name.contains("3.5-flash") -> 1
          name.contains("3-flash") -> 2
          name.contains("flash-lite") -> 3
          name.contains("flash-latest") -> 4
          else -> 5
        }
      }
    } catch (_: Exception) {
      emptyList()
    } finally {
      conn.disconnect()
    }
  }

  private fun parseGeminiResponse(query: String, rawJson: String): ChatMessage {
    val json = JSONObject(rawJson)
    val responseType = json.optString("responseType", "PROTOCOL").uppercase().trim()
    val assistantMessage = json.optString("assistantMessage", "").trim()

    val (localRedFlag, localSafetyAlert) = TherapeuticAiAssistant.detectSafetyAlert(query)
    val aiRedFlag = json.optBoolean("isRedFlag", false) || responseType == "RED_FLAG"
    val isRedFlag = aiRedFlag || localRedFlag
    val safetyAlertRaw = json.optString("safetyAlert", "").trim()
    val safetyAlert =
      when {
        isRedFlag && safetyAlertRaw.isNotBlank() -> safetyAlertRaw
        isRedFlag && !localSafetyAlert.isNullOrBlank() -> localSafetyAlert
        else -> null
      }

    if (isRedFlag || responseType == "CONVERSATION" || responseType == "REJECT_ABSURD") {
      val fallbackText = when {
        isRedFlag ->
          "He leído con suma atención tu mensaje: *\"$query\"*.\n\n⚠️ **Prioridad de Cuidado:**\n${safetyAlert ?: "Por los síntomas descritos, busca atención médica presencial o apoyo de urgencias de inmediato."}"
        responseType == "REJECT_ABSURD" ->
          "No identifiqué una molestia o necesidad de bienestar humano válida en *\"$query\"*. Cuéntame qué sientes tú (por ejemplo: insomnio, ansiedad, dolor muscular o de cabeza) para diseñar tu sesión."
        else ->
          "Aquí estoy para acompañarte. Cuéntame cómo te sientes hoy o qué síntoma físico, emocional o de descanso deseas trabajar."
      }
      return ChatMessage(
        id = "gemini_${System.currentTimeMillis()}",
        sender = MessageSender.AI_EXPERT,
        text = assistantMessage.ifBlank { fallbackText },
        recommendedProtocol = null,
        generatedMantra = null,
        source = AiResponseSource.GEMINI_CLOUD,
        safetyAlert = safetyAlert,
        isRedFlag = isRedFlag,
        rationale = if (isRedFlag) "Protocolo omitido por prioridad clínica de seguridad." else null,
      )
    }

    val title = json.optString("title", "Protocolo Multifase Personalizado").ifBlank { "Protocolo Multifase Personalizado" }
    val emoji = json.optString("emoji", "✨").ifBlank { "✨" }
    val category = runCatching {
      ProtocolCategory.valueOf(json.optString("category", "MENTE").uppercase())
    }.getOrDefault(ProtocolCategory.MENTE)
    val summary = json.optString("summary", "Secuencia personalizada de 4 fases sonoras.")
    val benefits = json.optString("benefits", "Acompañamiento sonoro complementario para el bienestar y la calma.")
    val rationale = json.optString("rationale", "Progresión armónica en 4 etapas con modos independientes.")
    val consultantGuide = json.optString("consultantGuide", "Usa audífonos en fases binaural/8D y mantén volumen confortable.")
    val mainMantra = json.optString("mantra", "Respiro profundo y regreso a mi centro de paz.").ifBlank {
      "Respiro profundo y regreso a mi centro de paz."
    }

    val phasesArray = json.optJSONArray("phases")
    val parsedPhases = buildList {
      if (phasesArray != null) {
        val count = phasesArray.length().coerceAtMost(4)
        for (i in 0 until count) {
          val p = phasesArray.optJSONObject(i) ?: continue
          val phaseTitle = p.optString("phaseTitle", defaultPhaseTitle(i)).ifBlank { defaultPhaseTitle(i) }
          val carrierHz = p.optDouble("carrierHz", 432.0).coerceIn(80.0, 1200.0)
          val mode = parseSoundMode(p.optString("soundMode", "PURE_TONE"))
          val beatHz = p.optDouble("beatHz", 7.83).coerceIn(0.5, 40.0)
          val orbit = parseOrbitSpeed(p.optString("orbitSpeed", "SLOW"))
          val durationMin = p.optInt("durationMinutes", 3).coerceIn(1, 10)
          val rawHex = p.optString("lightColorHex", "#40E0D0")
          val safeHex = normalizeHexColor(rawHex)
          val color = parseColorSafe(safeHex)
          val colorName = p.optString("lightColorName", "Luz armónica").ifBlank { "Luz armónica" }
          add(
            TherapyPhaseStep(
              phaseIndex = i,
              phaseTitle = phaseTitle,
              carrierHz = carrierHz,
              soundMode = mode,
              beatHz = beatHz,
              orbitSpeed = orbit,
              durationMinutes = durationMin,
              lightColorHex = safeHex,
              lightColorName = colorName,
              lightColor = color,
              purpose = p.optString("purpose", ""),
              breathGuide = p.optString("breathGuide", ""),
              mantra = p.optString("mantra", mainMantra).ifBlank { mainMantra },
            )
          )
        }
      }
    }

    if (parsedPhases.isEmpty()) {
      return ChatMessage(
        id = "gemini_${System.currentTimeMillis()}",
        sender = MessageSender.AI_EXPERT,
        text = assistantMessage.ifBlank {
          "Entiendo tu mensaje (*\"$query\"*). Cuéntame un poco más sobre cómo te sientes para diseñar las 4 fases exactas."
        },
        recommendedProtocol = null,
        generatedMantra = null,
        source = AiResponseSource.GEMINI_CLOUD,
        safetyAlert = safetyAlert,
        isRedFlag = false,
      )
    }

    val safePhases =
      if (parsedPhases.size >= 2) {
        parsedPhases
      } else {
        TherapeuticAiAssistant.processUserQuery(query, _uiState.value.usedMantras)
          .recommendedProtocol?.multiPhaseSteps ?: parsedPhases
      }

    val corePhase = safePhases.getOrNull(1) ?: safePhases.firstOrNull()
    val totalMin = safePhases.sumOf { it.durationMinutes }.coerceIn(4, 60)

    val protocol = TreatmentProtocol(
      id = "ai_gemini_${System.currentTimeMillis()}",
      number = 0,
      emoji = emoji,
      title = title,
      category = category,
      summary = summary,
      benefits = benefits,
      mantra = mainMantra,
      consultantGuide = consultantGuide,
      carrierHz = corePhase?.carrierHz ?: 432.0,
      soundMode = corePhase?.soundMode ?: SoundMode.BINAURAL,
      beatHz = corePhase?.beatHz ?: 7.83,
      orbitSpeed = corePhase?.orbitSpeed ?: OrbitSpeed.SLOW,
      durationMinutes = totalMin,
      lightColorHex = corePhase?.lightColorHex ?: "#40E0D0",
      lightColorName = corePhase?.lightColorName ?: "Luz armónica",
      lightColor = corePhase?.lightColor ?: Color(0xFF40E0D0),
      secondaryLightColor = safePhases.firstOrNull()?.lightColor,
      multiPhaseSteps = safePhases,
    )

    val text = buildString {
      if (assistantMessage.isNotBlank()) {
        append("$assistantMessage\n\n")
      } else {
        append("He analizado con atención tu pedido: *\"$query\"*.\n\n")
      }
      if (!safetyAlert.isNullOrBlank()) {
        append("⚠️ **Seguridad prioritaria:** $safetyAlert\n\n")
      }
      append("**$emoji $title**\n")
      append("• **Criterio psicoacústico:** $rationale\n")
      append("• **Beneficio esperado:** $benefits\n\n")
      append("🎼 **Secuencia de fases ($totalMin min):**\n")
      safePhases.forEachIndexed { idx, p ->
        append("${idx + 1}. **${p.phaseTitle}** (${p.durationMinutes} min): ${p.soundSpecLabel()} — ${p.purpose}\n")
      }
      append("\n💎 **Afirmación / Mantra Guía:**\n\"$mainMantra\"\n\n")
      append("Pulsa **Continuar · Configurar sesión** para revisar las fases, grabar tu voz o enviarlo por QR.")
    }

    return ChatMessage(
      id = "gemini_${System.currentTimeMillis()}",
      sender = MessageSender.AI_EXPERT,
      text = text,
      recommendedProtocol = protocol,
      suggestedFrequencyLabel = protocol.soundSpecLabel(),
      generatedMantra = mainMantra,
      source = AiResponseSource.GEMINI_CLOUD,
      safetyAlert = safetyAlert,
      isRedFlag = isRedFlag,
      rationale = rationale,
    )
  }

  private fun defaultPhaseTitle(index: Int): String =
    when (index) {
      0 -> "Entrada"
      1 -> "Núcleo 1"
      2 -> "Núcleo 2"
      else -> "Cierre"
    }

  private fun parseSoundMode(raw: String): SoundMode =
    when (raw.uppercase().trim()) {
      "BINAURAL" -> SoundMode.BINAURAL
      "EIGHT_D", "8D" -> SoundMode.EIGHT_D
      else -> SoundMode.PURE_TONE
    }

  private fun parseOrbitSpeed(raw: String): OrbitSpeed =
    when (raw.uppercase().trim()) {
      "HARMONIC" -> OrbitSpeed.HARMONIC
      "ACTIVE" -> OrbitSpeed.ACTIVE
      else -> OrbitSpeed.SLOW
    }

  private fun normalizeHexColor(raw: String): String {
    val clean = raw.trim().let { if (it.startsWith("#")) it else "#$it" }
    return if (Regex("^#[0-9A-Fa-f]{6}$").matches(clean)) clean.uppercase() else "#40E0D0"
  }

  private fun parseColorSafe(hex: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Color(0xFF40E0D0))
}
