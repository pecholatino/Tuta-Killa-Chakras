package com.example.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioDspProcessor
import com.example.audio.AudioPlayerManager
import com.example.audio.IntroVoiceManager
import com.example.audio.SoundEngineParams
import com.example.audio.SoundModeEngine
import com.example.data.AudioRepository
import com.example.data.CustomPresetRepository
import com.example.licensing.LicenseManager
import com.example.licensing.RemoteConfigManager
import com.example.model.ChakraFrequency
import com.example.model.CustomFrequencyPreset
import com.example.model.IntroVoiceKey
import com.example.model.OrbitSpeed
import com.example.model.ProtocolSessionConfig
import com.example.model.QuickFrequencyTab
import com.example.model.QuickTabKind
import com.example.model.SessionType
import com.example.model.SolfeggioCatalog
import com.example.model.SoundMode
import com.example.model.TherapyPhaseStep
import com.example.model.TreatmentProtocol
import com.example.model.TutaKillaAffirmations
import com.example.model.formatHz
import java.io.File
import java.util.UUID
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ProtocolActiveUiState(
  val isLoaded: Boolean = false,
  val isRunning: Boolean = false,
  val isPaused: Boolean = false,
  val isVoiceSpeaking: Boolean = false,
  val config: ProtocolSessionConfig? = null,
  val totalSeconds: Int = 900,
  val remainingSeconds: Int = 900,
  val phaseLabel: String = "Listo para iniciar",
  val backgroundColor: Color = Color(0xFF141A33),
  val secondaryGlowColor: Color = Color(0xFF141A33),
  val isDarkText: Boolean = false,
  val lightEnvelope: Double = 1.0,
  val orbitProgress: Float = 0f,
  val previewing: Boolean = false,
  val hasProtocolVoice: Boolean = false,
  val isVoicePreviewing: Boolean = false,
  val journeyStepIndex: Int = 0,
  val activeJourneyFrequency: ChakraFrequency? = null,
  val multiPhaseStepIndex: Int = 0,
  val activePhaseStep: TherapyPhaseStep? = null,
)

data class CustomGeneratorState(
  val carrierHz: Double = 528.0,
  val carrierText: String = "528",
  val soundMode: SoundMode = SoundMode.BINAURAL,
  val beatHz: Double = 7.83,
  val orbitSpeed: OrbitSpeed = OrbitSpeed.SLOW,
  val durationMinutes: Int = 15,
  val selectedLightKey: String = "golden_yellow",
  val selectedQuickTabId: String? = "hz_528",
  val useRecordedVoice: Boolean = false,
  val isPreviewing: Boolean = false,
  val previewRemainingSec: Int = 0,
  val favorites: List<CustomFrequencyPreset> = emptyList(),
  val feedbackMessage: String? = null,
  val hasVoice: Boolean = false,
  val isVoicePreviewing: Boolean = false,
) {
  val activeSpecialWaveHz: Double?
    get() =
      when (selectedQuickTabId) {
        "wave_schumann" -> 7.83
        "wave_gamma" -> 40.0
        else -> null
      }
}

class ProtocolSessionViewModel(application: Application) : AndroidViewModel(application) {

  private companion object {
    const val START_FADE_IN_MS = 1500L
    const val PREVIEW_DURATION_MS = 4000L
    const val PREVIEW_FADE_MS = 450L
    const val VOICE_TRANSITION_FADE_MS = 1400L
    const val HARDWARE_SILENCE_SETTLE_MS = 260L
    const val POST_VOICE_BREATH_MS = 220L
    const val FINAL_LIGHT_FADE_MS = 600L
    const val MUSIC_TARGET_VOLUME = 0.45f
  }

  private val soundEngine = SoundModeEngine()
  private val voicePlayer = AudioPlayerManager()
  private val musicPlayer = AudioPlayerManager()
  private val introVoiceManager = IntroVoiceManager(application)
  private val audioRepository = AudioRepository(application)
  private val presetRepository = CustomPresetRepository(application)
  private val licenseManager = LicenseManager(application)
  private val remoteConfigManager = RemoteConfigManager(application)

  private val _customState =
    MutableStateFlow(
      CustomGeneratorState(
        favorites = presetRepository.loadPresets(),
        hasVoice = audioRepository.hasProtocolVoice("custom_frequency") || (
          audioRepository.hasVoice(SessionType.SUENIO, TutaKillaAffirmations.todayDayIndex()) ||
            audioRepository.hasVoice(SessionType.ESTRES, TutaKillaAffirmations.todayDayIndex()) ||
            audioRepository.hasVoice(SessionType.BIENESTAR, TutaKillaAffirmations.todayDayIndex())
        ),
      )
    )
  val customState: StateFlow<CustomGeneratorState> = _customState.asStateFlow()

  private val _sessionState = MutableStateFlow(ProtocolActiveUiState())
  val sessionState: StateFlow<ProtocolActiveUiState> = _sessionState.asStateFlow()

  private var previewJob: Job? = null
  private var orchestratorJob: Job? = null
  private var secondsJob: Job? = null
  private var lightJob: Job? = null
  private var voiceRepeatJob: Job? = null
  private var lightFadeJob: Job? = null
  private var musicFadeJob: Job? = null
  private var closingJob: Job? = null

  @Volatile private var lightEnvelope: Double = 1.0
  @Volatile private var isClosingSession: Boolean = false
  @Volatile private var isMusicLoopActive: Boolean = false

  fun hasTodayVoiceAvailable(): Boolean {
    val today = TutaKillaAffirmations.todayDayIndex()
    val status = licenseManager.currentStatus(trialDays = remoteConfigManager.loadCached().trialDays)
    return status.canUseVoice && (
      audioRepository.hasVoice(SessionType.SUENIO, today) ||
        audioRepository.hasVoice(SessionType.ESTRES, today) ||
        audioRepository.hasVoice(SessionType.BIENESTAR, today)
      )
  }

  private fun pickAvailableVoiceFile(): File? {
    val today = TutaKillaAffirmations.todayDayIndex()
    val order = listOf(SessionType.ESTRES, SessionType.BIENESTAR, SessionType.SUENIO)
    return order.firstOrNull { audioRepository.hasVoice(it, today) }?.let {
      audioRepository.voiceFile(it, today)
    }
  }

  // --- Custom Frequency Generator Controls ---

  private fun allQuickTabs(): List<QuickFrequencyTab> =
    SolfeggioCatalog.solfeggioQuickTabs + SolfeggioCatalog.specialQuickTabs

  private fun findMatchingCarrierTabId(hz: Double): String? =
    allQuickTabs()
      .firstOrNull { it.kind == QuickTabKind.CARRIER_HZ && kotlin.math.abs(it.valueHz - hz) < 0.5 }
      ?.id

  private fun findMatchingWaveTabId(mode: SoundMode, beatHz: Double): String? =
    if (mode != SoundMode.BINAURAL) null
    else {
      allQuickTabs()
        .firstOrNull {
          it.kind == QuickTabKind.BINAURAL_BEAT_HZ && kotlin.math.abs(it.valueHz - beatHz) < 0.05
        }
        ?.id
    }

  private fun isWaveTabId(tabId: String?): Boolean =
    tabId != null &&
      allQuickTabs().any { it.id == tabId && it.kind == QuickTabKind.BINAURAL_BEAT_HZ }

  fun updateCarrierFromSlider(hz: Float) {
    val rounded = hz.roundToInt().coerceIn(80, 1200)
    val newHz = rounded.toDouble()
    _customState.update { st ->
      st.copy(
        carrierHz = newHz,
        carrierText = rounded.toString(),
        selectedQuickTabId = findMatchingCarrierTabId(newHz),
        selectedLightKey = SolfeggioCatalog.recommendedLightKeyForHz(newHz),
      )
    }
  }

  fun updateCarrierFromText(raw: String) {
    val filtered = raw.filter { it.isDigit() || it == '.' }.take(6)
    val parsed = filtered.toDoubleOrNull()
    _customState.update { st ->
      if (parsed != null && parsed in 80.0..1200.0) {
        st.copy(
          carrierText = filtered,
          carrierHz = parsed,
          selectedQuickTabId = findMatchingCarrierTabId(parsed),
          selectedLightKey = SolfeggioCatalog.recommendedLightKeyForHz(parsed),
        )
      } else {
        st.copy(carrierText = filtered)
      }
    }
  }

  fun selectQuickFrequency(hz: Int) {
    val clamped = hz.coerceIn(80, 1200)
    val newHz = clamped.toDouble()
    _customState.update {
      it.copy(
        carrierHz = newHz,
        carrierText = clamped.toString(),
        selectedQuickTabId = findMatchingCarrierTabId(newHz),
        selectedLightKey = SolfeggioCatalog.recommendedLightKeyForHz(newHz),
      )
    }
  }

  fun selectQuickTab(tab: QuickFrequencyTab) {
    when (tab.kind) {
      QuickTabKind.CARRIER_HZ -> {
        val clamped = tab.valueHz.coerceIn(SoundModeEngine.MIN_CARRIER_HZ, SoundModeEngine.MAX_CARRIER_HZ)
        _customState.update {
          it.copy(
            carrierHz = clamped,
            carrierText = formatHz(clamped),
            selectedQuickTabId = tab.id,
            selectedLightKey = SolfeggioCatalog.recommendedLightKeyForHz(clamped),
          )
        }
      }
      QuickTabKind.BINAURAL_BEAT_HZ -> {
        val clampedBeat = tab.valueHz.coerceIn(SoundModeEngine.MIN_BEAT_HZ, SoundModeEngine.MAX_BEAT_HZ)
        _customState.update {
          it.copy(
            soundMode = SoundMode.BINAURAL,
            beatHz = clampedBeat,
            carrierText = formatHz(clampedBeat),
            selectedQuickTabId = tab.id,
            selectedLightKey = SolfeggioCatalog.recommendedLightKeyForHz(it.carrierHz, specialWaveHz = clampedBeat),
            feedbackMessage = "🎧 ${tab.subtitle} (${tab.hzLabel}) activo · solo modo Binaural",
          )
        }
      }
    }
  }

  fun selectSoundMode(mode: SoundMode) {
    _customState.update { st ->
      // Keep sound mode strictly locked to Binaural while 7.83 Hz Schumann or 40 Hz Gamma tab is active
      if (isWaveTabId(st.selectedQuickTabId) && mode != SoundMode.BINAURAL) {
        st
      } else {
        st.copy(soundMode = mode)
      }
    }
  }

  fun selectBeatHz(beatHz: Double) {
    val clamped = beatHz.coerceIn(SoundModeEngine.MIN_BEAT_HZ, SoundModeEngine.MAX_BEAT_HZ)
    _customState.update { st ->
      if (isWaveTabId(st.selectedQuickTabId)) {
        // Lock strictly to the active quick wave tab (7.83 Hz Schumann or 40 Hz Gamma)
        st
      } else {
        st.copy(beatHz = clamped)
      }
    }
  }

  fun selectOrbitSpeed(speed: OrbitSpeed) {
    _customState.update { it.copy(orbitSpeed = speed) }
  }

  fun selectDurationMinutes(minutes: Int) {
    _customState.update { it.copy(durationMinutes = minutes.coerceIn(5, 60)) }
  }

  fun selectLightOption(key: String) {
    _customState.update { it.copy(selectedLightKey = key) }
  }

  fun setCustomUseRecordedVoice(enabled: Boolean) {
    val hasAny = audioRepository.hasProtocolVoice("custom_frequency") || hasTodayVoiceAvailable()
    _customState.update { it.copy(useRecordedVoice = enabled && hasAny) }
  }

  fun refreshCustomVoiceStatus(autoEnableIfPresent: Boolean = false) {
    val hasCustom = audioRepository.hasProtocolVoice("custom_frequency")
    val hasToday = hasTodayVoiceAvailable()
    val hasAny = hasCustom || hasToday
    _customState.update { st ->
      val nextUse = if (autoEnableIfPresent && hasAny) true else (st.useRecordedVoice && hasAny)
      st.copy(
        hasVoice = hasAny,
        useRecordedVoice = nextUse,
      )
    }
  }

  fun toggleCustomVoicePreview() {
    val file =
      if (audioRepository.hasProtocolVoice("custom_frequency")) {
        audioRepository.protocolVoiceFile("custom_frequency")
      } else {
        pickAvailableVoiceFile()
      } ?: return

    if (_customState.value.isVoicePreviewing) {
      voicePlayer.stop()
      _customState.update { it.copy(isVoicePreviewing = false) }
      return
    }

    _customState.update { it.copy(isVoicePreviewing = true) }
    voicePlayer.playFile(
      file = file,
      volume = 1.0f,
      looping = false,
      onCompletion = {
        _customState.update { it.copy(isVoicePreviewing = false) }
      },
      onError = {
        _customState.update { it.copy(isVoicePreviewing = false) }
      },
    )
  }

  fun clearCustomFeedback() {
    _customState.update { it.copy(feedbackMessage = null) }
  }

  fun saveCurrentAsFavorite(customName: String) {
    val st = _customState.value
    val light =
      SolfeggioCatalog.customLightColors.firstOrNull { it.key == st.selectedLightKey }
        ?: SolfeggioCatalog.customLightColors.first()
    val safeName =
      customName.trim().ifBlank {
        when (st.activeSpecialWaveHz) {
          7.83 -> "Schumann 7.83 Hz · Binaural"
          40.0 -> "Gamma 40 Hz · Binaural"
          else -> "${formatHz(st.carrierHz)} Hz · ${st.soundMode.shortLabel}"
        }
      }
    val preset =
      CustomFrequencyPreset(
        id = "custom_${UUID.randomUUID()}",
        name = safeName,
        carrierHz = st.carrierHz.coerceIn(80.0, 1200.0),
        soundMode = st.soundMode,
        beatHz = st.beatHz.coerceIn(SoundModeEngine.MIN_BEAT_HZ, SoundModeEngine.MAX_BEAT_HZ),
        orbitSpeed = st.orbitSpeed,
        durationMinutes = st.durationMinutes,
        lightColorHex = light.hex,
        lightColorName = light.name,
        isSoftDarkLight = light.isSoftDark,
        sourceType = "CUSTOM",
        emoji = "🎛️",
        mantra = "Respiro lento y permito que esta vibración me acompañe en calma y bienestar.",
        guideNote = st.soundMode.badgeText,
        protocolId = "custom_frequency",
        secondaryLightColorHex = light.secondaryColor?.let { colorToHex(it) },
      )
    val updated = presetRepository.savePreset(preset)
    _customState.update {
      it.copy(
        favorites = updated,
        feedbackMessage = "✅ Guardado en Mis Tratamientos: $safeName",
      )
    }
  }

  fun saveAiProtocolAsFavorite(
    protocol: TreatmentProtocol,
    mantra: String,
    customName: String,
  ) {
    val safeName = customName.trim().ifBlank { "IA · ${protocol.title}" }
    val presetId = "ai_${UUID.randomUUID()}"
    val preset =
      CustomFrequencyPreset(
        id = presetId,
        name = safeName,
        carrierHz = protocol.carrierHz.coerceIn(80.0, 1200.0),
        soundMode = protocol.soundMode,
        beatHz = protocol.beatHz.coerceIn(SoundModeEngine.MIN_BEAT_HZ, SoundModeEngine.MAX_BEAT_HZ),
        orbitSpeed = protocol.orbitSpeed,
        durationMinutes = protocol.durationMinutes,
        lightColorHex = protocol.lightColorHex,
        lightColorName = protocol.lightColorName,
        isSoftDarkLight = false,
        sourceType = "AI",
        emoji = protocol.emoji,
        mantra = mantra.ifBlank { protocol.mantra },
        guideNote = protocol.consultantGuide,
        protocolId = presetId,
        secondaryLightColorHex = protocol.secondaryLightColor?.let { colorToHex(it) },
        multiPhaseSteps = protocol.multiPhaseSteps,
      )
    val updated = presetRepository.savePreset(preset)
    _customState.update {
      it.copy(
        favorites = updated,
        feedbackMessage = "✅ Tratamiento IA guardado: $safeName",
      )
    }
  }

  fun saveCurrentLoadedAsFavorite(customName: String) {
    val cfg = _sessionState.value.config ?: return
    val isAi = cfg.protocolId.startsWith("ai_") || cfg.protocolId.startsWith("saved_")
    val safeName = customName.trim().ifBlank { cfg.title }
    val presetId = "saved_${UUID.randomUUID()}"
    val preset =
      CustomFrequencyPreset(
        id = presetId,
        name = safeName,
        carrierHz = cfg.carrierHz.coerceIn(80.0, 1200.0),
        soundMode = cfg.soundMode,
        beatHz = cfg.beatHz.coerceIn(SoundModeEngine.MIN_BEAT_HZ, SoundModeEngine.MAX_BEAT_HZ),
        orbitSpeed = cfg.orbitSpeed,
        durationMinutes = cfg.durationMinutes,
        lightColorHex = cfg.lightColorHex,
        lightColorName = cfg.lightColorName,
        isSoftDarkLight = cfg.isSoftDarkLight,
        sourceType = if (isAi || cfg.protocolId != "custom_frequency") "AI" else "CUSTOM",
        emoji = cfg.emoji,
        mantra = cfg.affirmationText,
        guideNote = cfg.guideNote,
        protocolId = cfg.protocolId,
        secondaryLightColorHex = cfg.secondaryLightColor?.let { colorToHex(it) },
        multiPhaseSteps = cfg.multiPhaseSteps,
      )
    val updated = presetRepository.savePreset(preset)
    _customState.update {
      it.copy(
        favorites = updated,
        feedbackMessage = "✅ Guardado en Mis Tratamientos: $safeName",
      )
    }
  }

  fun loadSavedTreatment(preset: CustomFrequencyPreset) {
    stopAll()
    val primaryColor = parseHexColor(preset.lightColorHex, Color(0xFF141A33))
    val secondaryColor = preset.secondaryLightColorHex?.let { parseHexColor(it, primaryColor) }
    val hzText = formatHz(preset.carrierHz.coerceIn(80.0, 1200.0))
    val specLabel =
      if (preset.multiPhaseSteps.size >= 2) {
        val totalMin = preset.multiPhaseSteps.sumOf { it.durationMinutes.coerceAtLeast(1) }
        "${preset.multiPhaseSteps.size} fases · $totalMin min (modos independientes)"
      } else {
        when (preset.soundMode) {
          SoundMode.PURE_TONE -> "$hzText Hz · Tono Puro Solfeggio"
          SoundMode.BINAURAL -> "$hzText Hz · Binaural ${formatHz(preset.beatHz)} Hz"
          SoundMode.EIGHT_D -> "$hzText Hz · 8D ${preset.orbitSpeed.label}"
        }
      }
    val hasProtoVoice = audioRepository.hasProtocolVoice(preset.protocolId)
    val config =
      ProtocolSessionConfig(
        protocolId = preset.protocolId,
        title = preset.name,
        subtitle = specLabel,
        emoji = preset.emoji,
        carrierHz = preset.carrierHz.coerceIn(80.0, 1200.0),
        soundMode = preset.soundMode,
        beatHz = preset.beatHz.coerceIn(SoundModeEngine.MIN_BEAT_HZ, SoundModeEngine.MAX_BEAT_HZ),
        orbitSpeed = preset.orbitSpeed,
        durationMinutes = preset.durationMinutes,
        lightColor = primaryColor,
        secondaryLightColor = secondaryColor,
        lightColorHex = preset.lightColorHex,
        lightColorName = preset.lightColorName,
        isSoftDarkLight = preset.isSoftDarkLight,
        useRecordedVoice = hasProtoVoice,
        affirmationText =
          preset.mantra.ifBlank {
            "Respiro lento y permito que esta vibración me acompañe en calma y bienestar."
          },
        guideNote = preset.guideNote.ifBlank { preset.soundMode.badgeText },
        multiPhaseSteps = preset.multiPhaseSteps,
      )
    _sessionState.value =
      ProtocolActiveUiState(
        isLoaded = true,
        isRunning = false,
        isPaused = false,
        config = config,
        totalSeconds = config.durationMinutes * 60,
        remainingSeconds = config.durationMinutes * 60,
        phaseLabel = "Listo para iniciar",
        backgroundColor = config.lightColor,
        secondaryGlowColor = config.secondaryLightColor ?: config.lightColor,
        isDarkText = shouldUseDarkText(config.lightColor),
        lightEnvelope = 1.0,
        hasProtocolVoice = hasProtoVoice,
        activePhaseStep = config.multiPhaseSteps.firstOrNull(),
      )
  }

  private fun parseHexColor(hex: String, fallback: Color): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(fallback)

  private fun colorToHex(color: Color): String {
    val r = (color.red * 255).roundToInt().coerceIn(0, 255)
    val g = (color.green * 255).roundToInt().coerceIn(0, 255)
    val b = (color.blue * 255).roundToInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
  }

  fun applyFavorite(preset: CustomFrequencyPreset) {
    val matchedLight =
      SolfeggioCatalog.customLightColors.firstOrNull {
        it.hex.equals(preset.lightColorHex, ignoreCase = true)
      } ?: SolfeggioCatalog.customLightColors.first()
    val safeCarrier = preset.carrierHz.coerceIn(80.0, 1200.0)
    val safeBeat = preset.beatHz.coerceIn(SoundModeEngine.MIN_BEAT_HZ, SoundModeEngine.MAX_BEAT_HZ)
    val matchedTabId =
      findMatchingWaveTabId(preset.soundMode, safeBeat) ?: findMatchingCarrierTabId(safeCarrier)
    val displayText =
      when (matchedTabId) {
        "wave_schumann" -> "7.83"
        "wave_gamma" -> "40"
        else -> formatHz(safeCarrier)
      }
    _customState.update {
      it.copy(
        carrierHz = safeCarrier,
        carrierText = displayText,
        soundMode = preset.soundMode,
        beatHz = safeBeat,
        orbitSpeed = preset.orbitSpeed,
        durationMinutes = preset.durationMinutes,
        selectedLightKey = matchedLight.key,
        selectedQuickTabId = matchedTabId,
        feedbackMessage = "✨ Cargado: ${preset.name}",
      )
    }
  }

  fun deleteFavorite(presetId: String) {
    val updated = presetRepository.deletePreset(presetId)
    _customState.update { it.copy(favorites = updated) }
  }

  fun buildConfigFromCustomState(): ProtocolSessionConfig {
    val st = _customState.value
    val light =
      SolfeggioCatalog.customLightColors.firstOrNull { it.key == st.selectedLightKey }
        ?: SolfeggioCatalog.customLightColors.first()
    val hzText = formatHz(st.carrierHz.coerceIn(80.0, 1200.0))
    val sub =
      when (st.soundMode) {
        SoundMode.PURE_TONE -> "$hzText Hz · Tono Puro Solfeggio"
        SoundMode.BINAURAL -> "$hzText Hz · Binaural ${formatHz(st.beatHz)} Hz"
        SoundMode.EIGHT_D -> "$hzText Hz · 8D ${st.orbitSpeed.label}"
      }
    return ProtocolSessionConfig(
      title = "Frecuencia Personalizada",
      subtitle = sub,
      emoji = "🎛️",
      carrierHz = st.carrierHz.coerceIn(80.0, 1200.0),
      soundMode = st.soundMode,
      beatHz = st.beatHz.coerceIn(SoundModeEngine.MIN_BEAT_HZ, SoundModeEngine.MAX_BEAT_HZ),
      orbitSpeed = st.orbitSpeed,
      durationMinutes = st.durationMinutes,
      lightColor = light.color,
      secondaryLightColor = light.secondaryColor,
      lightColorHex = light.hex,
      lightColorName = light.name,
      isSoftDarkLight = light.isSoftDark,
      useRecordedVoice = st.useRecordedVoice && (audioRepository.hasProtocolVoice("custom_frequency") || hasTodayVoiceAvailable()),
      affirmationText = "Respiro lento y permito que esta vibración me acompañe en calma y bienestar.",
      guideNote = st.soundMode.badgeText,
    )
  }

  // --- Loading Protocol Ready Screen ---

  fun loadTreatmentProtocol(protocol: TreatmentProtocol) {
    stopAll()
    val hasProtoVoice = audioRepository.hasProtocolVoice(protocol.id)
    val config =
      ProtocolSessionConfig(
        protocolId = protocol.id,
        title = protocol.title,
        subtitle = protocol.soundSpecLabel(),
        emoji = protocol.emoji,
        carrierHz = protocol.carrierHz,
        soundMode = protocol.soundMode,
        beatHz = protocol.beatHz,
        orbitSpeed = protocol.orbitSpeed,
        durationMinutes = protocol.durationMinutes,
        lightColor = protocol.lightColor,
        secondaryLightColor = protocol.secondaryLightColor,
        lightColorHex = protocol.lightColorHex,
        lightColorName = protocol.lightColorName,
        isSoftDarkLight = false,
        useRecordedVoice = hasProtoVoice,
        affirmationText = protocol.mantra,
        guideNote = protocol.consultantGuide,
        multiPhaseSteps = protocol.multiPhaseSteps,
      )
    val totalMin =
      if (protocol.multiPhaseSteps.size >= 2) {
        protocol.multiPhaseSteps.sumOf { it.durationMinutes.coerceAtLeast(1) }.coerceIn(4, 60)
      } else {
        config.durationMinutes
      }
    val adjustedCfg = config.copy(durationMinutes = totalMin)
    _sessionState.value =
      ProtocolActiveUiState(
        isLoaded = true,
        isRunning = false,
        isPaused = false,
        config = adjustedCfg,
        totalSeconds = totalMin * 60,
        remainingSeconds = totalMin * 60,
        phaseLabel = "Listo para iniciar",
        backgroundColor = adjustedCfg.lightColor,
        secondaryGlowColor = adjustedCfg.secondaryLightColor ?: adjustedCfg.lightColor,
        isDarkText = shouldUseDarkText(adjustedCfg.lightColor),
        lightEnvelope = 1.0,
        hasProtocolVoice = hasProtoVoice,
        activePhaseStep = adjustedCfg.multiPhaseSteps.firstOrNull(),
      )
  }

  fun updateLoadedMantra(mantra: String) {
    _sessionState.update { st ->
      val cfg = st.config ?: return@update st
      st.copy(config = cfg.copy(affirmationText = mantra))
    }
  }

  fun refreshProtocolVoiceStatus(autoEnableIfPresent: Boolean = false) {
    _sessionState.update { st ->
      val cfg = st.config ?: return@update st
      val hasProto = audioRepository.hasProtocolVoice(cfg.protocolId)
      val nextUseVoice =
        when {
          autoEnableIfPresent && hasProto -> true
          !hasProto && !hasTodayVoiceAvailable() -> false
          else -> cfg.useRecordedVoice
        }
      st.copy(
        hasProtocolVoice = hasProto,
        config = cfg.copy(useRecordedVoice = nextUseVoice),
      )
    }
  }

  fun updateLoadedDuration(minutes: Int) {
    _sessionState.update { st ->
      val cfg = st.config ?: return@update st
      val safeMin = minutes.coerceIn(5, 60)
      val rescaledPhases =
        if (cfg.multiPhaseSteps.size >= 2) {
          rescaleMultiPhaseDurations(cfg.multiPhaseSteps, safeMin)
        } else {
          cfg.multiPhaseSteps
        }
      val newTotalMin =
        if (rescaledPhases.size >= 2) rescaledPhases.sumOf { it.durationMinutes } else safeMin
      val updatedSub =
        if (rescaledPhases.size >= 2) {
          "${rescaledPhases.size} fases · $newTotalMin min (modos independientes)"
        } else {
          cfg.subtitle
        }
      st.copy(
        config = cfg.copy(
          durationMinutes = newTotalMin,
          subtitle = updatedSub,
          multiPhaseSteps = rescaledPhases,
        ),
        totalSeconds = newTotalMin * 60,
        remainingSeconds = newTotalMin * 60,
        activePhaseStep = rescaledPhases.firstOrNull(),
      )
    }
  }

  private fun rescaleMultiPhaseDurations(
    steps: List<TherapyPhaseStep>,
    targetTotalMinutes: Int,
  ): List<TherapyPhaseStep> {
    if (steps.isEmpty()) return steps
    val safeTarget = targetTotalMinutes.coerceAtLeast(steps.size)
    val baseSum = steps.sumOf { it.durationMinutes.coerceAtLeast(1) }.coerceAtLeast(steps.size)
    val rawScaled =
      steps.map { step ->
        ((step.durationMinutes.coerceAtLeast(1).toDouble() / baseSum.toDouble()) * safeTarget)
          .roundToInt()
          .coerceAtLeast(1)
      }.toMutableList()
    var diff = safeTarget - rawScaled.sum()
    var idx = if (steps.size >= 3) 1 else 0
    while (diff != 0) {
      if (diff > 0) {
        rawScaled[idx % rawScaled.size] += 1
        diff -= 1
      } else if (rawScaled[idx % rawScaled.size] > 1) {
        rawScaled[idx % rawScaled.size] -= 1
        diff += 1
      }
      idx += 1
      if (idx > 120) break
    }
    return steps.mapIndexed { i, step -> step.copy(durationMinutes = rawScaled[i]) }
  }

  fun updateLoadedVoiceToggle(enabled: Boolean) {
    val cfg = _sessionState.value.config ?: return
    val hasProto = audioRepository.hasProtocolVoice(cfg.protocolId)
    val allowed = enabled && (hasProto || hasTodayVoiceAvailable())
    _sessionState.update { st ->
      val currentCfg = st.config ?: return@update st
      st.copy(
        hasProtocolVoice = hasProto,
        config = currentCfg.copy(useRecordedVoice = allowed),
      )
    }
  }

  // --- Short 4-second Sound Preview (with smooth cosine fade-in/out) ---

  fun togglePreview(config: ProtocolSessionConfig) {
    if (_customState.value.isPreviewing || _sessionState.value.previewing) {
      stopPreview()
      return
    }
    stopPreview()
    val wasRunning = _sessionState.value.isRunning
    if (wasRunning) return

    _customState.update { it.copy(isPreviewing = true, previewRemainingSec = 4) }
    _sessionState.update { it.copy(previewing = true) }

    soundEngine.start(
      initialParams =
        SoundEngineParams(
          carrierHz = config.carrierHz,
          mode = config.soundMode,
          beatHz = config.beatHz,
          orbitSpeed = config.orbitSpeed,
        ),
      initialGain = 0.0,
    )
    soundEngine.fadeIn(PREVIEW_FADE_MS)

    previewJob =
      viewModelScope.launch {
        val startedAt = System.currentTimeMillis()
        var fadeOutStarted = false
        while (isActive) {
          val elapsed = System.currentTimeMillis() - startedAt
          val leftMs = (PREVIEW_DURATION_MS - elapsed).coerceAtLeast(0L)
          val secLeft = ((leftMs + 999L) / 1000L).toInt()
          _customState.update { it.copy(previewRemainingSec = secLeft) }
          if (!fadeOutStarted && elapsed >= PREVIEW_DURATION_MS - PREVIEW_FADE_MS) {
            fadeOutStarted = true
            soundEngine.fadeOut(PREVIEW_FADE_MS)
          }
          if (elapsed >= PREVIEW_DURATION_MS) break
          delay(80L)
        }
        soundEngine.stop()
        _customState.update { it.copy(isPreviewing = false, previewRemainingSec = 0) }
        _sessionState.update { it.copy(previewing = false) }
      }
  }

  fun stopPreview() {
    previewJob?.cancel()
    previewJob = null
    if (!_sessionState.value.isRunning) {
      soundEngine.stop()
    }
    _customState.update { it.copy(isPreviewing = false, previewRemainingSec = 0) }
    _sessionState.update { it.copy(previewing = false) }
  }

  fun toggleProtocolVoicePreview() {
    val cfg = _sessionState.value.config ?: return
    if (_sessionState.value.isVoicePreviewing) {
      voicePlayer.stop()
      _sessionState.update { it.copy(isVoicePreviewing = false) }
      return
    }
    if (!audioRepository.hasProtocolVoice(cfg.protocolId)) return
    val file = audioRepository.protocolVoiceFile(cfg.protocolId)
    _sessionState.update { it.copy(isVoicePreviewing = true) }
    voicePlayer.playFile(
      file = file,
      volume = 1.0f,
      looping = false,
      onCompletion = {
        _sessionState.update { it.copy(isVoicePreviewing = false) }
      },
      onError = {
        _sessionState.update { it.copy(isVoicePreviewing = false) }
      },
    )
  }

  // --- Full Synchronized Light + Audio Session ---

  fun startSession(config: ProtocolSessionConfig) {
    stopAll()
    val journey = config.journeySteps
    val isJourney = journey.isNotEmpty()
    val multiPhases = config.multiPhaseSteps
    val isMultiPhase = !isJourney && multiPhases.size >= 2
    val totalSecs =
      when {
        isJourney -> (journey.size * config.minutesPerStep.coerceIn(1, 30) * 60)
        isMultiPhase -> multiPhases.sumOf { it.durationMinutes.coerceIn(1, 30) * 60 }
        else -> config.durationMinutes.coerceIn(1, 60) * 60
      }
    isClosingSession = false
    lightEnvelope = 0.0

    val firstStep = journey.firstOrNull()
    val firstPhase = if (isMultiPhase) multiPhases.firstOrNull() else null
    val initialCarrierHz = firstStep?.hz?.toDouble() ?: firstPhase?.carrierHz ?: config.carrierHz
    val initialLightColor = firstStep?.color ?: firstPhase?.lightColor ?: config.lightColor
    val effectiveConfig =
      when {
        firstStep != null ->
          config.copy(
            carrierHz = initialCarrierHz,
            lightColor = initialLightColor,
            secondaryLightColor = null,
            affirmationText = firstStep.defaultMantraText,
          )
        firstPhase != null ->
          config.copy(
            carrierHz = firstPhase.carrierHz,
            soundMode = firstPhase.soundMode,
            beatHz = firstPhase.beatHz,
            orbitSpeed = firstPhase.orbitSpeed,
            lightColor = firstPhase.lightColor,
            secondaryLightColor = null,
            lightColorHex = firstPhase.lightColorHex,
            lightColorName = firstPhase.lightColorName,
            affirmationText = firstPhase.mantra.ifBlank { config.affirmationText },
            subtitle = "Fase 1/${multiPhases.size} · ${firstPhase.phaseTitle} · ${firstPhase.soundSpecLabel()}",
          )
        else -> config
      }

    val musicFile = config.musicFilePath?.let { File(it) }?.takeIf { it.exists() && it.length() > 0L }
    isMusicLoopActive = musicFile != null

    _sessionState.value =
      ProtocolActiveUiState(
        isLoaded = true,
        isRunning = true,
        isPaused = false,
        isVoiceSpeaking = false,
        config = effectiveConfig,
        totalSeconds = totalSecs,
        remainingSeconds = totalSecs,
        phaseLabel = "Iniciando suavemente...",
        backgroundColor = Color.Black,
        secondaryGlowColor = Color.Black,
        isDarkText = false,
        lightEnvelope = 0.0,
        orbitProgress = 0f,
        journeyStepIndex = 0,
        activeJourneyFrequency = firstStep,
        multiPhaseStepIndex = 0,
        activePhaseStep = firstPhase,
      )

    startLightLoop(effectiveConfig)

    val overrideVoice =
      config.voiceFileOverridePath?.let { File(it) }?.takeIf { it.exists() && it.length() > 44L }
    val customWelcome =
      config.customWelcomeAudioPath?.let { File(it) }?.takeIf { it.exists() && it.length() > 44L }
    val welcomeFile = customWelcome ?: if (!config.introVoiceEnabled) audioRepository.optionalWelcomeFile(SessionType.ESTRES) else null

    val voiceFile =
      when {
        overrideVoice != null -> overrideVoice
        config.useRecordedVoice -> {
          if (audioRepository.hasProtocolVoice(config.protocolId)) {
            audioRepository.protocolVoiceFile(config.protocolId)
          } else {
            pickAvailableVoiceFile()
          }
        }
        else -> null
      }

    orchestratorJob =
      viewModelScope.launch {
        if (voiceFile != null) {
          withContext(Dispatchers.IO) {
            AudioDspProcessor.boostExistingVoiceIfQuiet(voiceFile)
          }
        }

        if (config.introVoiceEnabled && config.introVoiceKey != null) {
          if (!isActive || !_sessionState.value.isRunning) return@launch
          _sessionState.update { it.copy(isVoiceSpeaking = true, phaseLabel = "🌅 Bienvenida") }
          introVoiceManager.speakAndAwait(config.introVoiceKey, customFile = customWelcome)
          _sessionState.update { it.copy(isVoiceSpeaking = false) }
          delayWhileNotPaused(POST_VOICE_BREATH_MS)
        } else if (welcomeFile != null) {
          withContext(Dispatchers.IO) {
            AudioDspProcessor.boostExistingVoiceIfQuiet(welcomeFile)
          }
          if (!isActive || !_sessionState.value.isRunning) return@launch
          _sessionState.update { it.copy(isVoiceSpeaking = true, phaseLabel = "🌅 Bienvenida") }
          voicePlayer.playFileAndAwaitCompletion(welcomeFile, volume = 1.0f)
          _sessionState.update { it.copy(isVoiceSpeaking = false) }
          delayWhileNotPaused(POST_VOICE_BREATH_MS)
        }

        if (!isActive || !_sessionState.value.isRunning || isClosingSession) return@launch

        soundEngine.start(
          initialParams =
            SoundEngineParams(
              carrierHz = effectiveConfig.carrierHz,
              mode = effectiveConfig.soundMode,
              beatHz = effectiveConfig.beatHz,
              orbitSpeed = effectiveConfig.orbitSpeed,
            ),
          initialGain = 0.0,
        )
        soundEngine.fadeIn(START_FADE_IN_MS)
        launchLightFade(1.0, START_FADE_IN_MS)

        if (isMusicLoopActive && musicFile != null) {
          musicPlayer.playFile(file = musicFile, volume = 0f, looping = true)
          musicFadeJob?.cancel()
          musicFadeJob =
            viewModelScope.launch {
              musicPlayer.fadeVolume(from = 0f, to = MUSIC_TARGET_VOLUME, durationMs = START_FADE_IN_MS)
            }
        }

        _sessionState.update { it.copy(phaseLabel = activePhaseLabel(effectiveConfig)) }

        startSecondsLoop(effectiveConfig)

        if (voiceFile != null) {
          startVoiceRepetitionLoop(effectiveConfig, voiceFile)
        }
      }
  }

  private fun activePhaseLabel(config: ProtocolSessionConfig): String =
    when (config.soundMode) {
      SoundMode.PURE_TONE -> "Tono Puro · ${formatHz(config.carrierHz)} Hz"
      SoundMode.BINAURAL -> "Binaural · ${formatHz(config.beatHz)} Hz"
      SoundMode.EIGHT_D -> "8D 360° · ${config.orbitSpeed.label}"
    }

  private fun startVoiceRepetitionLoop(config: ProtocolSessionConfig, voiceFile: File) {
    voiceRepeatJob?.cancel()
    voiceRepeatJob =
      viewModelScope.launch {
        var first = true
        while (isActive && _sessionState.value.isRunning && !isClosingSession) {
          val waitMs = if (first) 3500L else config.voiceIntervalSeconds.coerceIn(20, 90) * 1000L
          first = false
          if (!delayWhileNotPaused(waitMs)) break

          soundEngine.fadeOut(VOICE_TRANSITION_FADE_MS)
          val lightOut = launchLightFade(0.0, VOICE_TRANSITION_FADE_MS)
          var activeMusicFade: Job? = null
          if (isMusicLoopActive && musicPlayer.isPlaying()) {
            val fromVol = musicPlayer.currentVolume()
            activeMusicFade =
              viewModelScope.launch {
                musicPlayer.fadeVolume(from = fromVol, to = 0f, durationMs = VOICE_TRANSITION_FADE_MS)
              }
            musicFadeJob = activeMusicFade
          }
          val waitedFade = delayWhileNotPaused(VOICE_TRANSITION_FADE_MS)
          lightOut.join()
          activeMusicFade?.join()
          if (isMusicLoopActive) musicPlayer.pause()
          if (!waitedFade || !isActive || !_sessionState.value.isRunning || isClosingSession) break

          if (!delayWhileNotPaused(HARDWARE_SILENCE_SETTLE_MS)) break

          _sessionState.update { it.copy(isVoiceSpeaking = true, phaseLabel = "🎙️ Escucha tu voz") }
          voicePlayer.playFileAndAwaitCompletion(voiceFile, volume = 1.0f)
          _sessionState.update { it.copy(isVoiceSpeaking = false) }

          if (!delayWhileNotPaused(POST_VOICE_BREATH_MS)) break

          val latestCfg = _sessionState.value.config ?: config
          _sessionState.update { it.copy(phaseLabel = activePhaseLabel(latestCfg)) }
          soundEngine.fadeIn(VOICE_TRANSITION_FADE_MS)
          val lightIn = launchLightFade(1.0, VOICE_TRANSITION_FADE_MS)
          if (isMusicLoopActive) {
            musicPlayer.resume()
            musicFadeJob?.cancel()
            musicFadeJob =
              viewModelScope.launch {
                musicPlayer.fadeVolume(from = 0f, to = MUSIC_TARGET_VOLUME, durationMs = VOICE_TRANSITION_FADE_MS)
              }
          }
          lightIn.join()
        }
      }
  }

  private fun startSecondsLoop(config: ProtocolSessionConfig) {
    secondsJob?.cancel()
    secondsJob =
      viewModelScope.launch {
        while (isActive && _sessionState.value.isRunning && !isClosingSession) {
          delay(1000L)
          val st = _sessionState.value
          if (st.isPaused || isClosingSession) continue
          if (st.remainingSeconds <= 1) {
            beginClosingSequence()
            break
          }
          val nextRemaining = st.remainingSeconds - 1
          val journey = config.journeySteps
          if (journey.isNotEmpty()) {
            val stepDurationSec = (config.minutesPerStep.coerceIn(1, 30) * 60)
            val elapsedSec = (st.totalSeconds - nextRemaining).coerceAtLeast(0)
            val nextIdx = (elapsedSec / stepDurationSec).coerceIn(0, journey.lastIndex)
            if (nextIdx != st.journeyStepIndex) {
              val nextFreq = journey[nextIdx]
              val updatedCfg =
                (st.config ?: config).copy(
                  carrierHz = nextFreq.hz.toDouble(),
                  lightColor = nextFreq.color,
                  secondaryLightColor = null,
                  affirmationText = nextFreq.defaultMantraText,
                  subtitle = "${nextFreq.hz} Hz • ${nextFreq.sanskritName}",
                )
              soundEngine.updateParams(
                SoundEngineParams(
                  carrierHz = nextFreq.hz.toDouble(),
                  mode = updatedCfg.soundMode,
                  beatHz = updatedCfg.beatHz,
                  orbitSpeed = updatedCfg.orbitSpeed,
                )
              )
              _sessionState.update {
                it.copy(
                  remainingSeconds = nextRemaining,
                  journeyStepIndex = nextIdx,
                  activeJourneyFrequency = nextFreq,
                  config = updatedCfg,
                  phaseLabel = if (it.isVoiceSpeaking) it.phaseLabel else activePhaseLabel(updatedCfg),
                )
              }
              continue
            }
          }
          val multiPhases = config.multiPhaseSteps
          if (journey.isEmpty() && multiPhases.size >= 2) {
            val elapsedSec = (st.totalSeconds - nextRemaining).coerceAtLeast(0)
            var cumulative = 0
            var nextPhaseIdx = multiPhases.lastIndex
            for (i in multiPhases.indices) {
              cumulative += multiPhases[i].durationMinutes.coerceIn(1, 30) * 60
              if (elapsedSec < cumulative) {
                nextPhaseIdx = i
                break
              }
            }
            if (nextPhaseIdx != st.multiPhaseStepIndex) {
              val nextPhase = multiPhases[nextPhaseIdx]
              val updatedCfg =
                (st.config ?: config).copy(
                  carrierHz = nextPhase.carrierHz,
                  soundMode = nextPhase.soundMode,
                  beatHz = nextPhase.beatHz,
                  orbitSpeed = nextPhase.orbitSpeed,
                  lightColor = nextPhase.lightColor,
                  secondaryLightColor = null,
                  lightColorHex = nextPhase.lightColorHex,
                  lightColorName = nextPhase.lightColorName,
                  affirmationText = nextPhase.mantra.ifBlank { (st.config ?: config).affirmationText },
                  subtitle = "Fase ${nextPhaseIdx + 1}/${multiPhases.size} · ${nextPhase.phaseTitle} · ${nextPhase.soundSpecLabel()}",
                )
              _sessionState.update {
                it.copy(
                  remainingSeconds = nextRemaining,
                  multiPhaseStepIndex = nextPhaseIdx,
                  activePhaseStep = nextPhase,
                  config = updatedCfg,
                  phaseLabel = if (it.isVoiceSpeaking) it.phaseLabel else activePhaseLabel(updatedCfg),
                )
              }
              if (!_sessionState.value.isVoiceSpeaking) {
                viewModelScope.launch {
                  soundEngine.fadeOut(480L)
                  delay(500L)
                  if (isActive && _sessionState.value.isRunning && !isClosingSession && !_sessionState.value.isVoiceSpeaking) {
                    soundEngine.updateParams(
                      SoundEngineParams(
                        carrierHz = nextPhase.carrierHz,
                        mode = nextPhase.soundMode,
                        beatHz = nextPhase.beatHz,
                        orbitSpeed = nextPhase.orbitSpeed,
                      )
                    )
                    soundEngine.fadeIn(680L)
                  }
                }
              } else {
                soundEngine.updateParams(
                  SoundEngineParams(
                    carrierHz = nextPhase.carrierHz,
                    mode = nextPhase.soundMode,
                    beatHz = nextPhase.beatHz,
                    orbitSpeed = nextPhase.orbitSpeed,
                  )
                )
              }
              continue
            }
          }
          _sessionState.update { it.copy(remainingSeconds = nextRemaining) }
        }
      }
  }

  private fun startLightLoop(config: ProtocolSessionConfig) {
    lightJob?.cancel()
    lightJob =
      viewModelScope.launch {
        var lastMs = System.currentTimeMillis()
        var breathPhase = 0.0
        while (isActive && _sessionState.value.isRunning) {
          val st = _sessionState.value
          if (!st.isPaused) {
            val now = System.currentTimeMillis()
            val dt = ((now - lastMs) / 1000.0).coerceIn(0.0, 0.05)
            lastMs = now
            // Gentle breathing modulation for comfort (no harsh strobe on high Hz carriers)
            val liveCfg = st.config ?: config
            val modFreq =
              when (liveCfg.soundMode) {
                SoundMode.PURE_TONE -> 0.12 // Calm slow breath ~8s cycle
                SoundMode.BINAURAL -> (liveCfg.beatHz * 0.08).coerceIn(0.14, 0.45)
                SoundMode.EIGHT_D -> 1.0 / liveCfg.orbitSpeed.seconds
              }
            breathPhase = (breathPhase + dt * modFreq * 2.0 * PI) % (2.0 * PI)
            val pulse = 0.5 + 0.5 * sinSafe(breathPhase)
            val maxBrightness = if (liveCfg.isSoftDarkLight) 0.45 else 0.92
            val minBrightness = if (liveCfg.isSoftDarkLight) 0.22 else 0.62
            val env = lightEnvelope.coerceIn(0.0, 1.0)
            val brightness = ((minBrightness + (maxBrightness - minBrightness) * pulse) * env).toFloat()

            val base = liveCfg.lightColor
            val secondary = liveCfg.secondaryLightColor ?: base
            val bgColor =
              Color(
                red = (base.red * brightness).coerceIn(0f, 1f),
                green = (base.green * brightness).coerceIn(0f, 1f),
                blue = (base.blue * brightness).coerceIn(0f, 1f),
                alpha = 1f,
              )
            val glowColor =
              Color(
                red = (secondary.red * (brightness * 0.95f)).coerceIn(0f, 1f),
                green = (secondary.green * (brightness * 0.95f)).coerceIn(0f, 1f),
                blue = (secondary.blue * (brightness * 0.95f)).coerceIn(0f, 1f),
                alpha = 1f,
              )

            val orbitNorm =
              if (liveCfg.soundMode == SoundMode.EIGHT_D) {
                soundEngine.orbitProgressNormalized().toFloat()
              } else {
                (breathPhase / (2.0 * PI)).toFloat()
              }

            _sessionState.update {
              it.copy(
                backgroundColor = bgColor,
                secondaryGlowColor = glowColor,
                isDarkText = shouldUseDarkText(bgColor),
                lightEnvelope = env,
                orbitProgress = orbitNorm,
              )
            }
          }
          delay(24L)
        }
      }
  }

  private fun sinSafe(rad: Double): Float = kotlin.math.sin(rad).toFloat()

  private fun shouldUseDarkText(color: Color): Boolean {
    val luminance = 0.299f * color.red + 0.587f * color.green + 0.114f * color.blue
    return luminance > 0.58f
  }

  private fun beginClosingSequence() {
    if (isClosingSession || !_sessionState.value.isRunning) return
    isClosingSession = true
    voiceRepeatJob?.cancel()
    orchestratorJob?.cancel()
    secondsJob?.cancel()

    val activeCfg = _sessionState.value.config
    closingJob =
      viewModelScope.launch {
        _sessionState.update { it.copy(phaseLabel = "🌙 Cerrando sesión...") }
        soundEngine.fadeOut(VOICE_TRANSITION_FADE_MS)
        val lightOut = launchLightFade(0.0, VOICE_TRANSITION_FADE_MS)
        var pendingMusicFade: Job? = null
        if (isMusicLoopActive && musicPlayer.isPlaying()) {
          val fromVol = musicPlayer.currentVolume()
          pendingMusicFade =
            viewModelScope.launch {
              musicPlayer.fadeVolume(from = fromVol, to = 0f, durationMs = VOICE_TRANSITION_FADE_MS)
            }
          musicFadeJob = pendingMusicFade
        }
        delay(VOICE_TRANSITION_FADE_MS)
        lightOut.join()
        pendingMusicFade?.join()
        musicPlayer.stop()
        delay(HARDWARE_SILENCE_SETTLE_MS)
        soundEngine.stop()

        val customClosing =
          activeCfg?.customClosingAudioPath?.let { File(it) }?.takeIf { it.exists() && it.length() > 44L }
        if (activeCfg?.introVoiceEnabled == true && isActive && _sessionState.value.isRunning) {
          _sessionState.update { it.copy(isVoiceSpeaking = true) }
          introVoiceManager.speakAndAwait(IntroVoiceKey.SESSION_CLOSING, customFile = customClosing)
          _sessionState.update { it.copy(isVoiceSpeaking = false) }
        } else {
          val closingFile = customClosing ?: audioRepository.optionalClosingFile(SessionType.ESTRES)
          if (closingFile != null && isActive && _sessionState.value.isRunning) {
            withContext(Dispatchers.IO) {
              AudioDspProcessor.boostExistingVoiceIfQuiet(closingFile)
            }
            _sessionState.update { it.copy(isVoiceSpeaking = true) }
            voicePlayer.playFileAndAwaitCompletion(closingFile, volume = 1.0f)
            _sessionState.update { it.copy(isVoiceSpeaking = false) }
          }
        }

        val finalFade = launchLightFade(0.0, FINAL_LIGHT_FADE_MS)
        finalFade.join()
        stopSessionKeepLoaded()
      }
  }

  fun pauseSession() {
    val st = _sessionState.value
    if (!st.isRunning || st.isPaused) return
    soundEngine.pause()
    voicePlayer.pause()
    musicPlayer.pause()
    introVoiceManager.stop()
    _sessionState.update { it.copy(isPaused = true, phaseLabel = "⏸ PAUSADO") }
  }

  fun resumeSession() {
    val st = _sessionState.value
    val cfg = st.config ?: return
    if (!st.isRunning || !st.isPaused) return
    soundEngine.resume()
    if (isMusicLoopActive && !st.isVoiceSpeaking) musicPlayer.resume()
    if (st.isVoiceSpeaking) voicePlayer.resume()
    _sessionState.update {
      it.copy(
        isPaused = false,
        phaseLabel = if (it.isVoiceSpeaking) "🎙️ Escucha tu voz" else activePhaseLabel(cfg),
      )
    }
  }

  fun stopSessionKeepLoaded() {
    cancelSessionJobs()
    soundEngine.stop()
    voicePlayer.stop()
    musicPlayer.stop()
    introVoiceManager.stop()
    isMusicLoopActive = false
    lightEnvelope = 1.0
    isClosingSession = false
    val cfg = _sessionState.value.config
    _sessionState.update {
      it.copy(
        isRunning = false,
        isPaused = false,
        isVoiceSpeaking = false,
        remainingSeconds = (cfg?.durationMinutes ?: 15) * 60,
        phaseLabel = "Listo para iniciar",
        backgroundColor = cfg?.lightColor ?: Color(0xFF141A33),
        secondaryGlowColor = cfg?.secondaryLightColor ?: cfg?.lightColor ?: Color(0xFF141A33),
        isDarkText = shouldUseDarkText(cfg?.lightColor ?: Color(0xFF141A33)),
        lightEnvelope = 1.0,
      )
    }
  }

  fun stopAll() {
    stopPreview()
    cancelSessionJobs()
    soundEngine.stop()
    voicePlayer.stop()
    musicPlayer.stop()
    introVoiceManager.stop()
    isMusicLoopActive = false
    lightEnvelope = 1.0
    isClosingSession = false
    _sessionState.update {
      it.copy(
        isRunning = false,
        isPaused = false,
        isVoiceSpeaking = false,
        previewing = false,
        isVoicePreviewing = false,
      )
    }
    _customState.update {
      it.copy(
        isVoicePreviewing = false,
      )
    }
  }

  private fun cancelSessionJobs() {
    orchestratorJob?.cancel()
    secondsJob?.cancel()
    lightJob?.cancel()
    voiceRepeatJob?.cancel()
    lightFadeJob?.cancel()
    musicFadeJob?.cancel()
    closingJob?.cancel()
    orchestratorJob = null
    secondsJob = null
    lightJob = null
    voiceRepeatJob = null
    lightFadeJob = null
    musicFadeJob = null
    closingJob = null
  }

  private fun launchLightFade(target: Double, durationMs: Long): Job {
    lightFadeJob?.cancel()
    val job = viewModelScope.launch { animateLightEnvelope(target, durationMs) }
    lightFadeJob = job
    return job
  }

  private suspend fun animateLightEnvelope(target: Double, durationMs: Long) {
    val startVal = lightEnvelope.coerceIn(0.0, 1.0)
    val endVal = target.coerceIn(0.0, 1.0)
    if (durationMs <= 0L) {
      lightEnvelope = endVal
      return
    }
    val stepMs = 20L
    val totalSteps = (durationMs / stepMs).coerceAtLeast(1L).toInt()
    var step = 0
    while (step < totalSteps && _sessionState.value.isRunning) {
      if (_sessionState.value.isPaused) {
        delay(50L)
        continue
      }
      step++
      val p = (step.toDouble() / totalSteps.toDouble()).coerceIn(0.0, 1.0)
      val sCurve = 0.5 * (1.0 - cos(PI * p))
      lightEnvelope = (startVal + (endVal - startVal) * sCurve).coerceIn(0.0, 1.0)
      delay(stepMs)
    }
    lightEnvelope = endVal
  }

  private suspend fun delayWhileNotPaused(durationMs: Long): Boolean {
    var remaining = durationMs
    while (remaining > 0L) {
      if (!_sessionState.value.isRunning || isClosingSession) return false
      if (_sessionState.value.isPaused) {
        delay(50L)
        continue
      }
      val slice = remaining.coerceAtMost(50L)
      delay(slice)
      remaining -= slice
    }
    return _sessionState.value.isRunning && !isClosingSession
  }

  override fun onCleared() {
    super.onCleared()
    stopAll()
    soundEngine.release()
    introVoiceManager.release()
  }
}
