package com.example.ui

import android.app.Application
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.ensureFirebaseInitialized
import com.example.model.AiResponseSource
import com.example.model.ChatMessage
import com.example.model.MessageSender
import com.example.model.OrbitSpeed
import com.example.model.ProtocolCategory
import com.example.model.SoundMode
import com.example.model.TherapeuticAiAssistant
import com.example.model.TherapyPhaseStep
import com.example.model.TreatmentProtocol
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import java.io.IOException
import java.net.ConnectException
import java.net.UnknownHostException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "TherapeuticAiVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
  "unavailable",
  "overloaded",
  "high demand",
  "resource exhausted",
  "resource_exhausted",
  "quota",
  "rate limit",
  "too many requests",
  "deadline exceeded",
)

data class TherapeuticAiUiState(
  val messages: List<ChatMessage> = listOf(TherapeuticAiAssistant.getInitialGreeting()),
  val isLoading: Boolean = false,
  val statusMessage: String? = null,
  val useCloudAi: Boolean = false,
  val errorMessage: String? = null,
  val lastFailedQuery: String? = null,
  val usedMantras: Set<String> = emptySet(),
)

class TherapeuticAiViewModel(application: Application) : AndroidViewModel(application) {

  private val phaseSchema = Schema.obj(
    properties = mapOf(
      "phaseTitle" to Schema.string(description = "Nombre corto de etapa: Entrada, Núcleo 1, Núcleo 2 o Cierre"),
      "carrierHz" to Schema.double(description = "Frecuencia portadora en Hz entre 80 y 1200 (puede usar Solfeggio, 432, 256, 136.1, 128, 200 u otra armónica segura)"),
      "soundMode" to Schema.enumeration(
        values = listOf("PURE_TONE", "BINAURAL", "EIGHT_D"),
        description = "Modo independiente de esta fase (NUNCA mezclar 8D sobre binaural)",
      ),
      "beatHz" to Schema.double(description = "Pulso binaural en Hz entre 0.5 y 40 (Delta ~2, Theta ~6, Schumann 7.83, Alfa ~10, Beta baja ~12-14, Gamma 40)"),
      "orbitSpeed" to Schema.enumeration(
        values = listOf("SLOW", "HARMONIC", "ACTIVE"),
        description = "Velocidad de órbita si soundMode es EIGHT_D",
      ),
      "durationMinutes" to Schema.integer(description = "Duración de esta fase en minutos (1 a 10)"),
      "lightColorHex" to Schema.string(description = "Color hexadecimal #RRGGBB armonizado con la fase"),
      "lightColorName" to Schema.string(description = "Nombre corto en español del color de luz"),
      "purpose" to Schema.string(description = "Objetivo psicoacústico o emocional de la fase (máximo 12 palabras)"),
      "breathGuide" to Schema.string(description = "Indicación breve de respiración (máximo 10 palabras)"),
      "mantra" to Schema.string(description = "Frase breve en español para esta fase"),
    ),
  )

  private val protocolResponseSchema = Schema.obj(
    properties = mapOf(
      "title" to Schema.string(description = "Título claro y original del protocolo multifase"),
      "emoji" to Schema.string(description = "Un solo emoji representativo"),
      "category" to Schema.enumeration(
        values = listOf("SALUD", "MENTE", "AMOR", "DINERO"),
        description = "Categoría principal",
      ),
      "summary" to Schema.string(description = "Resumen corto en 1 oración"),
      "benefits" to Schema.string(description = "Explicación honesta y prudente del acompañamiento sonoro"),
      "rationale" to Schema.string(description = "Por qué se eligió esta progresión de 4 fases y frecuencias"),
      "consultantGuide" to Schema.string(description = "Guía práctica breve de postura, audífonos y ambiente"),
      "mantra" to Schema.string(description = "Mantra sanador ÚNICO en español (no repetir mantras previos)"),
      "isRedFlag" to Schema.boolean(description = "true si hay síntomas de alarma médica o crisis emocional grave"),
      "safetyAlert" to Schema.string(description = "Mensaje de seguridad breve si isRedFlag es true; cadena vacía si no aplica"),
      "phases" to Schema.array(
        items = phaseSchema,
        description = "Exactamente 4 fases secuenciales: Entrada, Núcleo 1, Núcleo 2, Cierre",
      ),
    ),
  )

  private val sharedSystemInstruction = content {
    text(
      """
      Eres el diseñador experto en psicoacústica, naturopatía complementaria, frecuencias de Solfeggio, armónicas (432 Hz, 256 Hz, 136.1 Hz Ohm, 128 Hz, 200 Hz, 512 Hz) y entrenamiento EEG (Delta 2 Hz, Theta 6 Hz, Schumann 7.83 Hz, Alfa 10 Hz, Beta baja 12-14 Hz, Gamma 40 Hz) de la app Tuta Killa Chakras.

      Reglas estrictas:
      1. Diseña SIEMPRE un protocolo multifase de EXACTAMENTE 4 etapas: Entrada, Núcleo 1, Núcleo 2 y Cierre.
      2. Cada etapa usa un ÚNICO modo de audio independiente: PURE_TONE, BINAURAL o EIGHT_D. NUNCA propongas mezclar 8D sobre binaural en la misma etapa.
      3. Mantén carrierHz estrictamente en [80, 1200] Hz y beatHz en [0.5, 40] Hz.
      4. La duración total sumando las 4 fases debe estar entre 10 y 22 minutos (1 a 10 min por fase).
      5. Crea SIEMPRE un mantra original y diferente en español, evitando repetir mantras previos indicados en el prompt.
      6. No hagas promesas de curación médica, diagnósticos ni uses frecuencias Rife. Usa lenguaje responsable de bienestar complementario y relajación.
      7. Si detectas banderas rojas (dolor de pecho, dificultad respiratoria grave, desmayo, fiebre alta, sangrado, parálisis, convulsiones, embarazo de riesgo, ideas de autolesión/suicidio), marca isRedFlag=true y redacta una alerta clara recomendando atención médica o línea de crisis prioritaria.
      8. Responde estrictamente en español cumpliendo el esquema JSON.
      """.trimIndent()
    )
  }

  private fun requireFirebaseApp(): FirebaseApp =
    ensureFirebaseInitialized(getApplication())
      ?: throw IllegalStateException(
        "Firebase no está inicializado en esta compilación del APK (faltan google_app_id / app/google-services.json). " +
          "Recompila desde AI Studio o confirma que app/google-services.json esté incluido en tu compilación."
      )

  private fun createModel(
    firebaseApp: FirebaseApp,
    modelName: String,
    level: ThinkingLevel,
  ): GenerativeModel =
    Firebase.ai(app = firebaseApp).generativeModel(
      modelName = modelName,
      systemInstruction = sharedSystemInstruction,
      generationConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = protocolResponseSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
          thinkingLevel = level
        }
      },
    )

  private fun getPrimaryModel(): GenerativeModel {
    val app = requireFirebaseApp()
    // gemini-4-hydrogen rejects ThinkingLevel.MINIMAL with HTTP 400; LOW minimizes latency safely.
    return primaryModelCache ?: createModel(app, "gemini-4-hydrogen", ThinkingLevel.LOW).also {
      primaryModelCache = it
    }
  }

  private fun getFallbackModel(): GenerativeModel {
    val app = requireFirebaseApp()
    return fallbackModelCache ?: createModel(app, "gemini-3.5-flash-lite", ThinkingLevel.MINIMAL).also {
      fallbackModelCache = it
    }
  }

  private var primaryModelCache: GenerativeModel? = null
  private var fallbackModelCache: GenerativeModel? = null

  private val _uiState = MutableStateFlow(TherapeuticAiUiState())
  val uiState: StateFlow<TherapeuticAiUiState> = _uiState.asStateFlow()

  fun setUseCloudAi(enabled: Boolean) {
    _uiState.update { it.copy(useCloudAi = enabled, errorMessage = null) }
  }

  fun dismissError() {
    _uiState.update { it.copy(errorMessage = null) }
  }

  fun runOfflineFallbackFor(query: String) {
    val clean = query.trim()
    if (clean.isBlank()) return
    val currentMantras = _uiState.value.usedMantras
    val offlineMsg = TherapeuticAiAssistant.processUserQuery(clean, currentMantras)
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
  }

  fun sendQuery(rawQuery: String) {
    val query = rawQuery.trim()
    if (query.isBlank() || _uiState.value.isLoading) return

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
      )
    }

    if (!_uiState.value.useCloudAi) {
      runOfflineFallbackFor(query)
      return
    }

    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isLoading = true,
          statusMessage = "Diseñando protocolo multifase con Gemini...",
        )
      }
      try {
        val recentMantras = _uiState.value.usedMantras.takeLastSafe(8)
        val prompt = buildPrompt(query, recentMantras)
        val jsonString = runWithFallback { model ->
          val buffer = StringBuilder()
          model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
              buffer.append(delta)
              if (buffer.length > 60) {
                _uiState.update { st ->
                  st.copy(statusMessage = "Estructurando 4 fases de audio y luz...")
                }
              }
            }
          }
          buffer.toString()
        }

        if (jsonString.isBlank()) {
          throw IllegalStateException("Gemini devolvió una respuesta vacía.")
        }

        val aiMessage = parseGeminiResponse(query, jsonString)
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
        Log.e(TAG, "Gemini request timed out after fallback", e)
        _uiState.update {
          it.copy(
            isLoading = false,
            statusMessage = null,
            errorMessage = "La conexión con Gemini tardó demasiado. Puedes reintentar o usar el motor multifase offline.",
            lastFailedQuery = query,
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        if (isNoNetworkError(e) || isAppCheckOrAuthError(e)) {
          Log.w(TAG, "Cloud AI unavailable due to network or App Check; routing seamlessly to offline multi-phase engine", e)
          val offlineMsg = TherapeuticAiAssistant.processUserQuery(query, _uiState.value.usedMantras)
          val reason = if (isAppCheckOrAuthError(e)) "App Check / attestación remota no disponible en entorno local" else "Sin conexión"
          val noteMsg = offlineMsg.copy(
            text = "$reason — generé tu protocolo con el **motor multifase offline**.\n\n${offlineMsg.text}",
          )
          _uiState.update { st ->
            st.copy(
              messages = st.messages + noteMsg,
              isLoading = false,
              statusMessage = null,
              errorMessage = null,
              usedMantras = noteMsg.generatedMantra?.let { st.usedMantras + it } ?: st.usedMantras,
            )
          }
        } else {
          Log.e(TAG, "Firebase AI generation failed", e)
          _uiState.update {
            it.copy(
              isLoading = false,
              statusMessage = null,
              errorMessage = e.localizedMessage ?: "No se pudo completar la consulta con Gemini.",
              lastFailedQuery = query,
            )
          }
        }
      }
    }
  }

  private fun Set<String>.takeLastSafe(n: Int): List<String> =
    if (size <= n) toList() else toList().takeLast(n)

  private fun buildPrompt(query: String, recentMantras: List<String>): String =
    buildString {
      append("Consulta del usuario/consultante: \"$query\"\n")
      if (recentMantras.isNotEmpty()) {
        append("Mantras ya usados recientemente (NO repetir ni parafrasear de forma casi idéntica):\n")
        recentMantras.forEach { append("- $it\n") }
      }
      val (hasLocalRedFlag, localAlert) = TherapeuticAiAssistant.detectSafetyAlert(query)
      if (hasLocalRedFlag && !localAlert.isNullOrBlank()) {
        append("Nota de triaje detectada localmente: $localAlert. Asegúrate de mantener isRedFlag=true y ofrecer solo apoyo de calma seguro.\n")
      }
      append("Diseña el mejor protocolo multifase de 4 etapas independientes.")
    }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private fun isNoNetworkError(e: Throwable): Boolean {
    var cursor: Throwable? = e
    var depth = 0
    while (cursor != null && depth < 6) {
      if (cursor is UnknownHostException || cursor is ConnectException) return true
      if (cursor is IOException) {
        val msg = cursor.message.orEmpty().lowercase()
        if ("unable to resolve host" in msg || "failed to connect" in msg || "network is unreachable" in msg) {
          return true
        }
      }
      cursor = cursor.cause
      depth++
    }
    return false
  }

  private fun isAppCheckOrAuthError(e: Throwable): Boolean {
    var cursor: Throwable? = e
    var depth = 0
    while (cursor != null && depth < 6) {
      val msg = cursor.message.orEmpty().lowercase()
      if ("app check" in msg || "token is invalid" in msg || "403" in msg || "permission" in msg || "unauthorized" in msg) {
        return true
      }
      cursor = cursor.cause
      depth++
    }
    return false
  }

  private suspend fun <T> runWithFallback(
    block: suspend (GenerativeModel) -> T,
  ): T {
    val primary = getPrimaryModel()
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    val fallback = getFallbackModel()
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
  }

  private fun parseGeminiResponse(query: String, rawJson: String): ChatMessage {
    val json = JSONObject(rawJson)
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

    val (localRedFlag, localSafetyAlert) = TherapeuticAiAssistant.detectSafetyAlert(query)
    val aiRedFlag = json.optBoolean("isRedFlag", false)
    val isRedFlag = aiRedFlag || localRedFlag
    val safetyAlertRaw = json.optString("safetyAlert", "").trim()
    val safetyAlert =
      when {
        isRedFlag && safetyAlertRaw.isNotBlank() -> safetyAlertRaw
        isRedFlag && !localSafetyAlert.isNullOrBlank() -> localSafetyAlert
        else -> null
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

    val safePhases =
      if (parsedPhases.size >= 2) {
        parsedPhases
      } else {
        TherapeuticAiAssistant.processUserQuery(query, _uiState.value.usedMantras)
          .recommendedProtocol?.multiPhaseSteps.orEmpty()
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
      append("He analizado tu consulta (\"$query\") con **Gemini** y diseñé un **protocolo multifase de ${safePhases.size} etapas** ($totalMin min) con modos de audio independientes.\n\n")
      if (!safetyAlert.isNullOrBlank()) {
        append("⚠️ **Seguridad prioritaria:** $safetyAlert\n\n")
      }
      append("**$emoji $title**\n")
      append("• **Criterio psicoacústico:** $rationale\n")
      append("• **Beneficio esperado:** $benefits\n\n")
      append("🎼 **Secuencia de fases:**\n")
      safePhases.forEachIndexed { idx, p ->
        append("${idx + 1}. **${p.phaseTitle}** (${p.durationMinutes} min): ${p.soundSpecLabel()} — ${p.purpose}\n")
      }
      append("\n✨ **Mantra Único para Esta Sesión:**\n\"$mainMantra\"\n\n")
      append("Pulsa **Siguiente · Configurar tratamiento** para revisar las fases, grabar tu voz o enviarlo por QR.")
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
