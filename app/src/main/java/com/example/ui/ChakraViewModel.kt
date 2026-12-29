package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioDspProcessor
import com.example.audio.AudioPlayerManager
import com.example.audio.IntroVoiceManager
import com.example.audio.IntroVoiceUiState
import com.example.audio.SoundEngineParams
import com.example.audio.SoundModeEngine
import com.example.audio.VoiceRecorderManager
import com.example.data.AudioRepository
import com.example.model.BinauralWavePreset
import com.example.model.ChakraAudioStyle
import com.example.model.ChakraCatalog
import com.example.model.ChakraFrequency
import com.example.model.IntroVoiceKey
import com.example.model.MantraCategory
import com.example.model.MantraItem
import com.example.model.PlaybackMode
import com.example.model.ProtocolSessionConfig
import com.example.model.Spatial8DSpeed
import com.example.model.VitalJourneyMode
import java.util.UUID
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

data class ChakraSessionConfig(
  val frequency: ChakraFrequency = ChakraCatalog.findById("chakra_528"),
  val audioStyle: ChakraAudioStyle = ChakraAudioStyle.PURE_SOLFEGGIO,
  val binauralPreset: BinauralWavePreset = BinauralWavePreset.THETA,
  val spatial8DSpeed: Spatial8DSpeed = Spatial8DSpeed.MEDIUM,
  val durationMinutes: Int = 10,
  val voiceRepeatSeconds: Int = 30,
  val useRecordedVoice: Boolean = true,
  val mantraId: String = ChakraCatalog.defaultMantraFor(ChakraCatalog.findById("chakra_528")).id,
)

data class VitalHarmonyConfig(
  val journeyMode: VitalJourneyMode = VitalJourneyMode.SEVEN_CHAKRAS_ASC,
  val minutesPerChakra: Int = 2,
  val audioStyle: ChakraAudioStyle = ChakraAudioStyle.PURE_SOLFEGGIO,
  val binauralPreset: BinauralWavePreset = BinauralWavePreset.SCHUMANN,
  val spatial8DSpeed: Spatial8DSpeed = Spatial8DSpeed.SLOW,
)

data class MantraPreviewPlaybackState(
  val playingMantraId: String? = null,
  val playingKind: AudioKind? = null,
  val progress: Float = 0f,
)

data class ChakraSoundPreviewState(
  val isPreviewing: Boolean = false,
  val remainingSec: Int = 0,
)

data class MantraStudioState(
  val mantraId: String = "",
  val phase: StudioPhase = StudioPhase.READY,
  val isPermissionPermanentlyDenied: Boolean = false,
  val elapsedMs: Long = 0L,
  val amplitudes: List<Float> = List(28) { 0.08f },
  val isPlayingPreview: Boolean = false,
  val previewProgress: Float = 0f,
  val hasExistingVoice: Boolean = false,
  val hasExistingMusic: Boolean = false,
  val errorMessage: String? = null,
  val statusMessage: String? = null,
)

class ChakraViewModel(application: Application) : AndroidViewModel(application) {

  private companion object {
    const val PREF_INTRO_VOICE_ENABLED = "chakra_intro_voice_enabled"
  }

  private val prefs =
    application.getSharedPreferences("tuta_killa_chakra_prefs", Context.MODE_PRIVATE)
  private val repository = AudioRepository(application)
  private val recorder = VoiceRecorderManager(application)
  private val previewPlayer = AudioPlayerManager()
  private val introVoiceManager = IntroVoiceManager(application)
  private val soundPreviewEngine = SoundModeEngine()

  val introVoiceState: StateFlow<IntroVoiceUiState> = introVoiceManager.state

  private val _vitalConfig = MutableStateFlow(VitalHarmonyConfig())
  val vitalConfig: StateFlow<VitalHarmonyConfig> = _vitalConfig.asStateFlow()

  private val _chakraConfig = MutableStateFlow(ChakraSessionConfig())
  val chakraConfig: StateFlow<ChakraSessionConfig> = _chakraConfig.asStateFlow()

  private val _customMantras = MutableStateFlow(repository.loadCustomMantras())
  val customMantras: StateFlow<List<MantraItem>> = _customMantras.asStateFlow()

  private val _mantraVoiceSet = MutableStateFlow<Set<String>>(emptySet())
  val mantraVoiceSet: StateFlow<Set<String>> = _mantraVoiceSet.asStateFlow()

  private val _mantraMusicSet = MutableStateFlow<Set<String>>(emptySet())
  val mantraMusicSet: StateFlow<Set<String>> = _mantraMusicSet.asStateFlow()

  private val _introVoiceEnabled = MutableStateFlow(prefs.getBoolean(PREF_INTRO_VOICE_ENABLED, true))
  val introVoiceEnabled: StateFlow<Boolean> = _introVoiceEnabled.asStateFlow()

  private val _hasCustomIntroAudio = MutableStateFlow(repository.hasWelcomeAudio())
  val hasCustomIntroAudio: StateFlow<Boolean> = _hasCustomIntroAudio.asStateFlow()

  private val _previewState = MutableStateFlow(MantraPreviewPlaybackState())
  val previewState: StateFlow<MantraPreviewPlaybackState> = _previewState.asStateFlow()

  private val _soundPreviewState = MutableStateFlow(ChakraSoundPreviewState())
  val soundPreviewState: StateFlow<ChakraSoundPreviewState> = _soundPreviewState.asStateFlow()

  private val _studioState = MutableStateFlow(MantraStudioState())
  val studioState: StateFlow<MantraStudioState> = _studioState.asStateFlow()

  private val _feedbackBanner = MutableStateFlow<String?>(null)
  val feedbackBanner: StateFlow<String?> = _feedbackBanner.asStateFlow()

  private var recordingTickerJob: Job? = null
  private var previewTickerJob: Job? = null
  private var introPreviewJob: Job? = null
  private var soundPreviewJob: Job? = null

  init {
    refreshAllMantraStatuses()
  }

  fun allMantras(): List<MantraItem> =
    ChakraCatalog.chakraMantras + ChakraCatalog.sacredMantras + _customMantras.value

  fun findMantraById(id: String): MantraItem =
    allMantras().firstOrNull { it.id == id } ?: ChakraCatalog.chakraMantras.first()

  fun refreshAllMantraStatuses() {
    val all = allMantras()
    _mantraVoiceSet.value = all.filter { repository.hasMantraVoice(it.id) }.map { it.id }.toSet()
    _mantraMusicSet.value = all.filter { repository.hasMantraMusic(it.id) }.map { it.id }.toSet()
    _hasCustomIntroAudio.value = repository.hasWelcomeAudio()
    val currentId = _studioState.value.mantraId
    if (currentId.isNotBlank()) {
      _studioState.update {
        it.copy(
          hasExistingVoice = repository.hasMantraVoice(currentId),
          hasExistingMusic = repository.hasMantraMusic(currentId),
        )
      }
    }
  }

  fun clearBanner() {
    _feedbackBanner.value = null
  }

  // --- Vital Harmony Config ---

  fun selectVitalJourneyMode(mode: VitalJourneyMode) {
    _vitalConfig.update { it.copy(journeyMode = mode) }
  }

  fun selectVitalMinutesPerChakra(mins: Int) {
    _vitalConfig.update { it.copy(minutesPerChakra = mins.coerceIn(1, 10)) }
  }

  fun selectVitalAudioStyle(style: ChakraAudioStyle) {
    _vitalConfig.update { it.copy(audioStyle = style) }
  }

  fun selectVitalBinauralPreset(preset: BinauralWavePreset) {
    _vitalConfig.update { it.copy(binauralPreset = preset) }
  }

  fun selectVital8DSpeed(speed: Spatial8DSpeed) {
    _vitalConfig.update { it.copy(spatial8DSpeed = speed) }
  }

  // --- Single Chakra Config ---

  fun selectChakraFrequency(freq: ChakraFrequency, mantraIdOverride: String? = null) {
    stopAllPreviews()
    val defaultMantra = mantraIdOverride ?: ChakraCatalog.defaultMantraFor(freq).id
    _chakraConfig.update {
      it.copy(
        frequency = freq,
        mantraId = defaultMantra,
      )
    }
    refreshAllMantraStatuses()
  }

  fun selectMantraForChakra(mantra: MantraItem) {
    val freq =
      mantra.linkedFrequencyId?.let { ChakraCatalog.findById(it) }
        ?: ChakraCatalog.findById("chakra_528")
    selectChakraFrequency(freq, mantraIdOverride = mantra.id)
  }

  fun selectChakraAudioStyle(style: ChakraAudioStyle) {
    _chakraConfig.update { it.copy(audioStyle = style) }
  }

  fun selectChakraBinauralPreset(preset: BinauralWavePreset) {
    _chakraConfig.update { it.copy(binauralPreset = preset) }
  }

  fun selectChakra8DSpeed(speed: Spatial8DSpeed) {
    _chakraConfig.update { it.copy(spatial8DSpeed = speed) }
  }

  fun selectChakraDuration(minutes: Int) {
    _chakraConfig.update { it.copy(durationMinutes = minutes.coerceIn(5, 60)) }
  }

  fun selectChakraVoiceRepeat(seconds: Int) {
    _chakraConfig.update { it.copy(voiceRepeatSeconds = seconds.coerceIn(15, 90)) }
  }

  fun selectChakraMantraId(mantraId: String) {
    stopAllPreviews()
    _chakraConfig.update { it.copy(mantraId = mantraId) }
  }

  fun toggleChakraUseRecordedVoice(enabled: Boolean) {
    _chakraConfig.update { it.copy(useRecordedVoice = enabled) }
  }

  // --- Intro Voice Guide (TTS + Custom Audio) ---

  fun toggleIntroVoice(enabled: Boolean) {
    if (!enabled) introVoiceManager.stop()
    _introVoiceEnabled.value = enabled
    prefs.edit().putBoolean(PREF_INTRO_VOICE_ENABLED, enabled).apply()
  }

  fun previewIntroVoice(key: IntroVoiceKey) {
    if (introVoiceManager.isActive()) {
      introPreviewJob?.cancel()
      introPreviewJob = null
      introVoiceManager.stop()
      return
    }
    stopAudioPreview()
    val customFile =
      if (repository.hasWelcomeAudio()) repository.treatmentAudioFile(isWelcome = true) else null
    introPreviewJob =
      viewModelScope.launch {
        introVoiceManager.speakAndAwait(key, customFile = customFile)
      }
  }

  fun importCustomIntroAudio(uri: Uri) {
    stopAllPreviews()
    viewModelScope.launch {
      repository.importTreatmentAudioFromUri(isWelcome = true, uri = uri)
        .onSuccess {
          _hasCustomIntroAudio.value = true
          _feedbackBanner.value = "✅ Audio guía propio guardado."
        }
        .onFailure { err ->
          _feedbackBanner.value = err.message ?: "No se pudo importar el audio guía."
        }
    }
  }

  fun deleteCustomIntroAudio() {
    introVoiceManager.stop()
    repository.deleteTreatmentAudio(isWelcome = true)
    _hasCustomIntroAudio.value = false
    _feedbackBanner.value = "Audio guía propio eliminado."
  }

  // --- Custom Mantras CRUD ---

  fun createCustomMantra(title: String, tag: String, text: String, meaning: String) {
    val cleanTitle = title.trim()
    val cleanText = text.trim()
    if (cleanTitle.isBlank() || cleanText.isBlank()) return
    val newItem =
      MantraItem(
        id = "custom_${UUID.randomUUID().toString().take(12)}",
        title = cleanTitle,
        bijaOrTag = tag.trim().uppercase().ifBlank { "PROPIO" }.take(12),
        text = cleanText,
        meaning = meaning.trim().ifBlank { "Mantra personal creado por ti" },
        category = MantraCategory.CUSTOM,
        linkedFrequencyId = null,
        accentColor = Color(0xFFF5D36F),
      )
    val updated = listOf(newItem) + _customMantras.value
    _customMantras.value = updated
    repository.saveCustomMantras(updated)
    refreshAllMantraStatuses()
    _feedbackBanner.value = "✨ Mantra \"$cleanTitle\" guardado."
  }

  fun deleteCustomMantra(mantraId: String) {
    stopAllPreviews()
    repository.deleteMantraVoice(mantraId)
    repository.deleteMantraMusic(mantraId)
    val updated = _customMantras.value.filterNot { it.id == mantraId }
    _customMantras.value = updated
    repository.saveCustomMantras(updated)
    refreshAllMantraStatuses()
    _feedbackBanner.value = "Mantra eliminado."
  }

  // --- Mantra Recording Studio ---

  fun openMantraStudio(mantraId: String) {
    if (_studioState.value.phase == StudioPhase.RECORDING) {
      cancelRecording()
    }
    stopAllPreviews()
    val hasV = repository.hasMantraVoice(mantraId)
    val hasM = repository.hasMantraMusic(mantraId)
    _studioState.value =
      MantraStudioState(
        mantraId = mantraId,
        phase = if (hasV) StudioPhase.SAVED else StudioPhase.READY,
        hasExistingVoice = hasV,
        hasExistingMusic = hasM,
        amplitudes = List(28) { if (hasV) 0.24f else 0.08f },
        statusMessage = if (hasV) "Ya tienes una grabación para este mantra." else null,
      )
  }

  fun closeMantraStudio() {
    if (_studioState.value.phase == StudioPhase.RECORDING) {
      cancelRecording()
    }
    stopAllPreviews()
    refreshAllMantraStatuses()
  }

  fun startRecording() {
    val mantraId = _studioState.value.mantraId
    if (mantraId.isBlank()) return
    stopAllPreviews()
    val tempFile = repository.tempMantraVoiceFile()
    val started = recorder.startRecording(tempFile)
    if (started.isFailure) {
      _studioState.update {
        it.copy(
          phase = if (it.hasExistingVoice) StudioPhase.SAVED else StudioPhase.READY,
          errorMessage = "No se pudo activar el micrófono. Revisa permisos o sube un archivo.",
        )
      }
      return
    }
    val startMs = System.currentTimeMillis()
    _studioState.update {
      it.copy(
        phase = StudioPhase.RECORDING,
        elapsedMs = 0L,
        amplitudes = List(28) { 0.08f },
        errorMessage = null,
        statusMessage = "Recita con calma, te estamos grabando...",
      )
    }
    recordingTickerJob?.cancel()
    recordingTickerJob =
      viewModelScope.launch {
        while (isActive && _studioState.value.phase == StudioPhase.RECORDING) {
          val amp = recorder.getNormalizedAmplitude()
          val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(0L)
          _studioState.update { st ->
            st.copy(elapsedMs = elapsed, amplitudes = st.amplitudes.drop(1) + amp)
          }
          delay(65L)
        }
      }
  }

  fun stopAndSaveRecording() {
    val mantraId = _studioState.value.mantraId
    if (mantraId.isBlank() || _studioState.value.phase != StudioPhase.RECORDING) return
    recordingTickerJob?.cancel()
    recordingTickerJob = null

    viewModelScope.launch {
      val result =
        withContext(Dispatchers.IO) {
          val stopRes = recorder.stopRecording()
          if (stopRes.isFailure) {
            Result.failure(stopRes.exceptionOrNull() ?: IllegalStateException("Grabación muy corta."))
          } else {
            repository.commitTempMantraRecording(mantraId)
          }
        }
      result
        .onSuccess {
          refreshAllMantraStatuses()
          _studioState.update {
            it.copy(
              phase = StudioPhase.SAVED,
              hasExistingVoice = true,
              amplitudes = List(28) { 0.24f },
              errorMessage = null,
              statusMessage = "✅ ¡Listo! Tu voz quedó guardada y nivelada.",
            )
          }
        }
        .onFailure { err ->
          repository.discardTempMantraRecording()
          val exists = repository.hasMantraVoice(mantraId)
          _studioState.update {
            it.copy(
              phase = if (exists) StudioPhase.SAVED else StudioPhase.READY,
              hasExistingVoice = exists,
              errorMessage = err.message ?: "No se pudo guardar la grabación.",
            )
          }
        }
    }
  }

  fun cancelRecording() {
    recordingTickerJob?.cancel()
    recordingTickerJob = null
    recorder.stopAndRelease()
    repository.discardTempMantraRecording()
    val mantraId = _studioState.value.mantraId
    val exists = mantraId.isNotBlank() && repository.hasMantraVoice(mantraId)
    _studioState.update {
      it.copy(
        phase = if (exists) StudioPhase.SAVED else StudioPhase.READY,
        hasExistingVoice = exists,
        elapsedMs = 0L,
        amplitudes = List(28) { if (exists) 0.24f else 0.08f },
      )
    }
  }

  fun showMicrophonePermissionHelp(permanentlyDenied: Boolean) {
    _studioState.update {
      it.copy(
        phase = StudioPhase.PERMISSION_NEEDED,
        isPermissionPermanentlyDenied = permanentlyDenied,
      )
    }
  }

  fun dismissPermissionHelp() {
    val exists =
      _studioState.value.mantraId.takeIf { it.isNotBlank() }?.let { repository.hasMantraVoice(it) }
        ?: false
    _studioState.update {
      it.copy(
        phase = if (exists) StudioPhase.SAVED else StudioPhase.READY,
        isPermissionPermanentlyDenied = false,
      )
    }
  }

  fun importMantraAudio(kind: AudioKind, uri: Uri) {
    val mantraId = _studioState.value.mantraId
    if (mantraId.isBlank()) return
    stopAllPreviews()
    viewModelScope.launch {
      repository.importMantraAudioFromUri(
        mantraId = mantraId,
        isVoice = (kind == AudioKind.VOICE),
        uri = uri,
      ).onSuccess {
        refreshAllMantraStatuses()
        _studioState.update {
          it.copy(
            phase = if (kind == AudioKind.VOICE) StudioPhase.SAVED else it.phase,
            hasExistingVoice = repository.hasMantraVoice(mantraId),
            hasExistingMusic = repository.hasMantraMusic(mantraId),
            errorMessage = null,
            statusMessage =
              if (kind == AudioKind.VOICE) "✅ Voz importada y lista."
              else "🎵 Audio/música guardado para este mantra.",
          )
        }
      }.onFailure { err ->
        _studioState.update {
          it.copy(errorMessage = err.message ?: "No se pudo importar el audio.")
        }
      }
    }
  }

  fun deleteMantraAudio(kind: AudioKind) {
    val mantraId = _studioState.value.mantraId
    if (mantraId.isBlank()) return
    stopAllPreviews()
    if (kind == AudioKind.VOICE) {
      repository.deleteMantraVoice(mantraId)
    } else {
      repository.deleteMantraMusic(mantraId)
    }
    refreshAllMantraStatuses()
    _studioState.update {
      val hasV = repository.hasMantraVoice(mantraId)
      val hasM = repository.hasMantraMusic(mantraId)
      it.copy(
        phase = if (kind == AudioKind.VOICE) StudioPhase.READY else it.phase,
        hasExistingVoice = hasV,
        hasExistingMusic = hasM,
        amplitudes = if (kind == AudioKind.VOICE) List(28) { 0.08f } else it.amplitudes,
      )
    }
  }

  // --- Audio Previews ---

  fun toggleMantraPreview(mantraId: String, kind: AudioKind) {
    val current = _previewState.value
    if (current.playingMantraId == mantraId && current.playingKind == kind) {
      stopAudioPreview()
      return
    }
    if (kind == AudioKind.VOICE && _studioState.value.isPlayingPreview && _studioState.value.mantraId == mantraId) {
      stopAudioPreview()
      return
    }
    introVoiceManager.stop()
    stopAudioPreview()

    val file =
      when (kind) {
        AudioKind.VOICE -> repository.mantraVoiceFile(mantraId)
        AudioKind.MUSIC ->
          repository.availableMantraMusicFile(mantraId, allMantras().map { it.id }) ?: return
      }
    if (!file.exists() || file.length() <= 0L) return

    _previewState.value = MantraPreviewPlaybackState(mantraId, kind, 0f)
    if (kind == AudioKind.VOICE && _studioState.value.mantraId == mantraId) {
      _studioState.update { it.copy(isPlayingPreview = true, previewProgress = 0f) }
    }

    previewTickerJob =
      viewModelScope.launch {
        if (kind == AudioKind.VOICE) {
          withContext(Dispatchers.IO) { AudioDspProcessor.boostExistingVoiceIfQuiet(file) }
        }
        previewPlayer.playFile(
          file = file,
          volume = if (kind == AudioKind.VOICE) 1.0f else 0.7f,
          looping = false,
          onCompletion = { stopAudioPreview() },
          onError = { msg ->
            stopAudioPreview()
            _feedbackBanner.value = msg
          },
        )
        while (isActive && _previewState.value.playingMantraId == mantraId) {
          val p = previewPlayer.progressFraction()
          _previewState.update { it.copy(progress = p) }
          if (kind == AudioKind.VOICE && _studioState.value.mantraId == mantraId) {
            _studioState.update { it.copy(previewProgress = p) }
          }
          delay(90L)
        }
      }
  }

  fun stopAudioPreview() {
    previewTickerJob?.cancel()
    previewTickerJob = null
    previewPlayer.stop()
    _previewState.value = MantraPreviewPlaybackState()
    _studioState.update { it.copy(isPlayingPreview = false, previewProgress = 0f) }
  }

  fun toggleSoundPreview(
    frequency: ChakraFrequency,
    audioStyle: ChakraAudioStyle,
    binauralPreset: BinauralWavePreset,
    spatial8DSpeed: Spatial8DSpeed,
  ) {
    if (_soundPreviewState.value.isPreviewing) {
      stopSoundPreview()
      return
    }
    stopAudioPreview()
    introVoiceManager.stop()
    soundPreviewJob?.cancel()
    soundPreviewEngine.start(
      initialParams =
        SoundEngineParams(
          carrierHz = frequency.hz.toDouble(),
          mode = audioStyle.toSoundMode(),
          beatHz = binauralPreset.beatHz,
          orbitSpeed = spatial8DSpeed.toOrbitSpeed(),
        ),
      initialGain = 0.0,
    )
    soundPreviewEngine.fadeIn(350L)
    _soundPreviewState.value = ChakraSoundPreviewState(isPreviewing = true, remainingSec = 4)
    soundPreviewJob =
      viewModelScope.launch {
        for (sec in 4 downTo 1) {
          if (!isActive) break
          _soundPreviewState.value = ChakraSoundPreviewState(isPreviewing = true, remainingSec = sec)
          delay(1000L)
        }
        soundPreviewEngine.fadeOut(320L)
        delay(340L)
        soundPreviewEngine.stop()
        _soundPreviewState.value = ChakraSoundPreviewState()
      }
  }

  fun stopSoundPreview() {
    soundPreviewJob?.cancel()
    soundPreviewJob = null
    soundPreviewEngine.stop()
    _soundPreviewState.value = ChakraSoundPreviewState()
  }

  fun stopAllPreviews() {
    introPreviewJob?.cancel()
    introPreviewJob = null
    introVoiceManager.stop()
    stopAudioPreview()
    stopSoundPreview()
  }

  // --- Builders for the Existing Active Session Player ---

  fun buildChakraSessionConfig(mode: PlaybackMode): ProtocolSessionConfig {
    val cfg = _chakraConfig.value
    val freq = cfg.frequency
    val mantra = findMantraById(cfg.mantraId)
    val soundMode = cfg.audioStyle.toSoundMode()
    val introKey = IntroVoiceKey.forChakra(cfg.audioStyle, isVitalJourney = false)
    val allIds = allMantras().map { it.id }

    val voicePath =
      if (mode == PlaybackMode.VOICE || (mode == PlaybackMode.SCREEN_ONLY && cfg.useRecordedVoice)) {
        if (repository.hasMantraVoice(mantra.id)) repository.mantraVoiceFile(mantra.id).absolutePath
        else null
      } else null
    val musicPath =
      if (mode == PlaybackMode.MUSIC) {
        repository.availableMantraMusicFile(mantra.id, allIds)?.absolutePath
      } else null
    val welcomePath =
      if (repository.hasWelcomeAudio()) repository.treatmentAudioFile(isWelcome = true).absolutePath
      else null
    val closingPath =
      if (repository.hasClosingAudio()) repository.treatmentAudioFile(isWelcome = false).absolutePath
      else null

    val hexColor = colorToHex(freq.color)
    return ProtocolSessionConfig(
      protocolId = "chakra_${freq.hz}",
      title = "${freq.hz} Hz • ${freq.spanishName}",
      subtitle = "${freq.sanskritName} · ${cfg.audioStyle.title}",
      emoji = freq.emoji,
      carrierHz = freq.hz.toDouble(),
      soundMode = soundMode,
      beatHz = cfg.binauralPreset.beatHz,
      orbitSpeed = cfg.spatial8DSpeed.toOrbitSpeed(),
      durationMinutes = cfg.durationMinutes,
      lightColor = freq.color,
      lightColorHex = hexColor,
      lightColorName = freq.sanskritName,
      isSoftDarkLight = false,
      useRecordedVoice = voicePath != null,
      voiceIntervalSeconds = cfg.voiceRepeatSeconds,
      affirmationText = mantra.text,
      guideNote = freq.purpose,
      musicFilePath = musicPath,
      voiceFileOverridePath = voicePath,
      introVoiceEnabled = _introVoiceEnabled.value,
      introVoiceKey = introKey,
      customWelcomeAudioPath = welcomePath,
      customClosingAudioPath = closingPath,
    )
  }

  fun buildVitalHarmonySessionConfig(mode: PlaybackMode): ProtocolSessionConfig {
    val cfg = _vitalConfig.value
    val sequence = cfg.journeyMode.sequence()
    val first = sequence.first()
    val totalMinutes = sequence.size * cfg.minutesPerChakra
    val soundMode = cfg.audioStyle.toSoundMode()
    val introKey = IntroVoiceKey.forChakra(cfg.audioStyle, isVitalJourney = true)
    val allIds = allMantras().map { it.id }

    val musicPath =
      if (mode == PlaybackMode.MUSIC) {
        repository.availableMantraMusicFile(ChakraCatalog.defaultMantraFor(first).id, allIds)
          ?.absolutePath
      } else null
    val welcomePath =
      if (repository.hasWelcomeAudio()) repository.treatmentAudioFile(isWelcome = true).absolutePath
      else null
    val closingPath =
      if (repository.hasClosingAudio()) repository.treatmentAudioFile(isWelcome = false).absolutePath
      else null

    return ProtocolSessionConfig(
      protocolId = "vital_harmony_${cfg.journeyMode.name.lowercase()}",
      title = "Armonización Vital",
      subtitle = "${cfg.journeyMode.shortLabel} · ${first.hz} Hz • ${first.sanskritName}",
      emoji = cfg.journeyMode.emoji,
      carrierHz = first.hz.toDouble(),
      soundMode = soundMode,
      beatHz = cfg.binauralPreset.beatHz,
      orbitSpeed = cfg.spatial8DSpeed.toOrbitSpeed(),
      durationMinutes = totalMinutes,
      lightColor = first.color,
      lightColorHex = colorToHex(first.color),
      lightColorName = first.sanskritName,
      isSoftDarkLight = false,
      useRecordedVoice = false,
      affirmationText = first.defaultMantraText,
      guideNote = cfg.journeyMode.subtitle,
      journeySteps = sequence,
      minutesPerStep = cfg.minutesPerChakra,
      musicFilePath = musicPath,
      introVoiceEnabled = _introVoiceEnabled.value,
      introVoiceKey = introKey,
      customWelcomeAudioPath = welcomePath,
      customClosingAudioPath = closingPath,
    )
  }

  private fun colorToHex(color: Color): String {
    val r = (color.red * 255).roundToInt().coerceIn(0, 255)
    val g = (color.green * 255).roundToInt().coerceIn(0, 255)
    val b = (color.blue * 255).roundToInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
  }

  override fun onCleared() {
    super.onCleared()
    recordingTickerJob?.cancel()
    previewTickerJob?.cancel()
    introPreviewJob?.cancel()
    soundPreviewJob?.cancel()
    recorder.stopAndRelease()
    previewPlayer.stop()
    soundPreviewEngine.release()
    introVoiceManager.release()
  }
}
