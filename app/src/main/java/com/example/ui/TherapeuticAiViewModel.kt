package com.example.ui

import android.app.Application
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import com.google.ai.client.generativeai.type.content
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

data class TherapeuticAiUiState(
  val messages: List<ChatMessage> = listOf(TherapeuticAiAssistant.getInitialGreeting()),
  val isLoading: Boolean = false,
  val statusMessage: String? = null,
  val useCloudAi: Boolean = true,
  val errorMessage: String? = null,
  val lastFailedQuery: String? = null,
  val usedMantras: Set<String> = emptySet(),
)

class TherapeuticAiViewModel(application: Application) : AndroidViewModel(application) {

  private val jsonSchemaInstruction = """
    Responde ÚNICAMENTE con un objeto JSON válido (sin bloques de código markdown ni texto adicional) que cumpla exactamente con la siguiente estructura:
    {
      "title": "Título del protocolo",
      "emoji": "✨",
      "category": "SALUD" (o MENTE, AMOR, DINERO),
      "summary": "Resumen corto",
      "benefits": "Beneficios de bienestar",
      "rationale": "Por qué se eligió esta progresión",
      "consultantGuide": "Guía práctica de uso",
      "mantra": "Mantra en español",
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
        },
        {
          "phaseTitle": "Núcleo 1",
          "carrierHz": 528.0,
          "soundMode": "PURE_TONE",
          "beatHz": 6.0,
          "orbitSpeed": "SLOW",
          "durationMinutes": 4,
          "lightColorHex": "#00FF00",
          "lightColorName": "Verde",
          "purpose": "Sanación",
          "breathGuide": "Mantén y suelta",
          "mantra": "Sano mi ser"
        },
        {
          "phaseTitle": "Núcleo 2",
          "carrierHz": 639.0,
          "soundMode": "EIGHT_D",
          "beatHz": 10.0,
          "orbitSpeed": "HARMONIC",
          "durationMinutes": 4,
          "lightColorHex": "#0000FF",
          "lightColorName": "Azul",
          "purpose": "Armonía",
          "breathGuide": "Fluido y libre",
          "mantra": "Conecto con todo"
        },
        {
          "phaseTitle": "Cierre",
          "carrierHz": 136.1,
          "soundMode": "BINAURAL",
          "beatHz": 2.0,
          "orbitSpeed": "SLOW",
          "durationMinutes": 3,
          "lightColorHex": "#800080",
          "lightColorName": "Violeta",
          "purpose": "Integración",
          "breathGuide": "Regreso suave",
          "mantra": "Estoy en paz"
        }
      ]
    }
  """.trimIndent()

  private val sharedSystemInstruction = content {
    text(
      """
      Eres el diseñador experto en psicoacústica, naturopatía complementaria, frecuencias de Solfeggio, armónicas y entrenamiento EEG de la app Tuta Killa Chakras.
      Diseña SIEMPRE un protocolo multifase de EXACTAMENTE 4 etapas: Entrada, Núcleo 1, Núcleo 2 y Cierre.
      Cada etapa usa un ÚNICO modo de audio independiente: PURE_TONE, BINAURAL o EIGHT_D.
      carrierHz entre 80 y 1200, beatHz entre 0.5 y 40.
      $jsonSchemaInstruction
      """.trimIndent()
    )
  }

  private val primaryModel by lazy {
    GenerativeModel(
      modelName = "gemini-1.5-flash",
      apiKey = "AIzaSyDummyKeyForBuild"
    )
  }

  private val fallbackModel by lazy {
    GenerativeModel(
      modelName = "gemini-1.5-flash",
      apiKey = "AIzaSyDummyKeyForBuild"
    )
  }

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
          val response = model.generateContent(prompt)
          response.text.orEmpty()
        }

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
            errorMessage = "La conexión con Gemini tardó demasiado. Puedes reintentar o usar el motor multifase offline.",
            lastFailedQuery = query,
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Generative AI call failed", e)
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

  private fun buildPrompt(query: String, recentMantras: List<String>): String =
    buildString {
      append("Eres el diseñador experto en psicoacústica, naturopatía complementaria, frecuencias de Solfeggio, armónicas y entrenamiento EEG de la app Tuta Killa Chakras.\n")
      append("Diseña SIEMPRE un protocolo multifase de EXACTAMENTE 4 etapas: Entrada, Núcleo 1, Núcleo 2 y Cierre.\n")
      append("Cada etapa usa un ÚNICO modo de audio independiente: PURE_TONE, BINAURAL o EIGHT_D.\n")
      append("Responde ÚNICAMENTE con un objeto JSON válido (sin markdown ni texto adicional) que siga esta estructura:\n")
      append(jsonSchemaInstruction)
      append("\n\nConsulta del usuario/consultante: \"$query\"\n")
      if (recentMantras.isNotEmpty()) {
        append("Mantras ya usados recientemente (NO repetir ni parafrasear):\n")
        recentMantras.forEach { append("- $it\n") }
      }
    }

  private suspend fun <T> runWithFallback(
    block: suspend (GenerativeModel) -> T,
  ): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.w(TAG, "Primary model hit error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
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
