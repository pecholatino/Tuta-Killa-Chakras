package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlayerManager
import com.example.audio.VoiceRecorderManager
import com.example.data.AudioRepository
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

data class ProtocolVoiceStudioState(
  val protocolId: String = "",
  val title: String = "",
  val emoji: String = "🕉️",
  val mantra: String = "",
  val isMantra: Boolean = false,
  val phase: StudioPhase = StudioPhase.READY,
  val hasVoice: Boolean = false,
  val amplitudes: List<Float> = List(28) { 0.1f },
  val elapsedMs: Long = 0L,
  val isPlayingPreview: Boolean = false,
  val previewProgress: Float = 0f,
  val isPermissionPermanentlyDenied: Boolean = false,
  val statusMessage: String? = null,
  val errorMessage: String? = null,
)

class ProtocolVoiceStudioViewModel(application: Application) : AndroidViewModel(application) {
  private val audioRepository = AudioRepository(application)
  private val recorder = VoiceRecorderManager(application)
  private val previewPlayer = AudioPlayerManager()

  private val _state = MutableStateFlow(ProtocolVoiceStudioState())
  val state: StateFlow<ProtocolVoiceStudioState> = _state.asStateFlow()

  private var meterJob: Job? = null
  private var previewJob: Job? = null
  private var recordingStartedAtMs: Long = 0L

  private fun checkHasVoice(id: String, isMantra: Boolean): Boolean =
    if (isMantra) audioRepository.hasMantraVoice(id) else audioRepository.hasProtocolVoice(id)

  private fun discardActiveTemp(isMantra: Boolean) {
    if (isMantra) audioRepository.discardTempMantraRecording() else audioRepository.discardTempRecording()
  }

  fun openForProtocol(protocolId: String, title: String, emoji: String, mantra: String) {
    stopAll()
    val hasVoice = audioRepository.hasProtocolVoice(protocolId)
    _state.value =
      ProtocolVoiceStudioState(
        protocolId = protocolId,
        title = title,
        emoji = emoji,
        mantra = mantra,
        isMantra = false,
        phase = if (hasVoice) StudioPhase.SAVED else StudioPhase.READY,
        hasVoice = hasVoice,
        amplitudes = List(28) { if (hasVoice) 0.24f else 0.1f },
        statusMessage = if (hasVoice) "Tu voz ya está guardada para este tratamiento." else null,
      )
  }

  fun openForMantra(mantraId: String, title: String, emoji: String, mantra: String) {
    stopAll()
    val hasVoice = audioRepository.hasMantraVoice(mantraId)
    _state.value =
      ProtocolVoiceStudioState(
        protocolId = mantraId,
        title = title,
        emoji = emoji,
        mantra = mantra,
        isMantra = true,
        phase = if (hasVoice) StudioPhase.SAVED else StudioPhase.READY,
        hasVoice = hasVoice,
        amplitudes = List(28) { if (hasVoice) 0.24f else 0.1f },
        statusMessage = if (hasVoice) "Tu voz ya está guardada para este mantra." else null,
      )
  }

  fun startRecording() {
    val st = _state.value
    val protocolId = st.protocolId
    if (protocolId.isBlank()) return
    stopPreview()
    val tempFile =
      if (st.isMantra) audioRepository.tempMantraVoiceFile() else audioRepository.tempVoiceFile()
    val started = recorder.startRecording(tempFile)
    started
      .onSuccess {
        recordingStartedAtMs = System.currentTimeMillis()
        _state.update {
          it.copy(
            phase = StudioPhase.RECORDING,
            elapsedMs = 0L,
            amplitudes = List(28) { 0.08f },
            errorMessage = null,
            statusMessage = null,
            isPermissionPermanentlyDenied = false,
          )
        }
        startMeterLoop()
      }
      .onFailure { err ->
        _state.update {
          it.copy(
            phase = if (_state.value.hasVoice) StudioPhase.SAVED else StudioPhase.READY,
            errorMessage = err.message ?: "No se pudo iniciar la grabación de voz.",
          )
        }
      }
  }

  private fun startMeterLoop() {
    meterJob?.cancel()
    meterJob =
      viewModelScope.launch {
        while (isActive && _state.value.phase == StudioPhase.RECORDING) {
          val amp = recorder.getNormalizedAmplitude()
          val elapsed = (System.currentTimeMillis() - recordingStartedAtMs).coerceAtLeast(0L)
          _state.update { st ->
            val shifted = st.amplitudes.drop(1) + amp
            st.copy(amplitudes = shifted, elapsedMs = elapsed)
          }
          delay(65L)
        }
      }
  }

  fun stopAndSaveRecording(onSaved: () -> Unit = {}) {
    val st = _state.value
    val protocolId = st.protocolId
    val isMantra = st.isMantra
    if (protocolId.isBlank() || st.phase != StudioPhase.RECORDING) return
    meterJob?.cancel()
    meterJob = null

    viewModelScope.launch {
      val result =
        withContext(Dispatchers.IO) {
          recorder.stopRecording().flatMap {
            if (isMantra) audioRepository.commitTempMantraRecording(protocolId)
            else audioRepository.commitTempProtocolRecording(protocolId)
          }
        }
      result
        .onSuccess {
          _state.update {
            it.copy(
              phase = StudioPhase.SAVED,
              hasVoice = true,
              amplitudes = List(28) { 0.24f },
              statusMessage =
                if (isMantra) "✅ Voz guardada y lista para este mantra."
                else "✅ Voz guardada y lista para tu tratamiento.",
              errorMessage = null,
            )
          }
          onSaved()
        }
        .onFailure { err ->
          discardActiveTemp(isMantra)
          val savedNow = checkHasVoice(protocolId, isMantra)
          _state.update {
            it.copy(
              phase = if (savedNow) StudioPhase.SAVED else StudioPhase.READY,
              hasVoice = savedNow,
              errorMessage = err.message ?: "No se pudo guardar la grabación.",
            )
          }
        }
    }
  }

  fun cancelRecording() {
    val st = _state.value
    val isMantra = st.isMantra
    meterJob?.cancel()
    meterJob = null
    recorder.stopAndRelease()
    discardActiveTemp(isMantra)
    val hasVoice =
      st.protocolId.takeIf { it.isNotBlank() }?.let {
        checkHasVoice(it, isMantra)
      } ?: false
    _state.update {
      it.copy(
        phase = if (hasVoice) StudioPhase.SAVED else StudioPhase.READY,
        hasVoice = hasVoice,
        elapsedMs = 0L,
        amplitudes = List(28) { if (hasVoice) 0.24f else 0.1f },
        errorMessage = null,
      )
    }
  }

  fun toggleVoicePreview() {
    if (_state.value.isPlayingPreview) {
      stopPreview()
      return
    }
    val st = _state.value
    val protocolId = st.protocolId
    val isMantra = st.isMantra
    if (protocolId.isBlank() || !checkHasVoice(protocolId, isMantra)) return
    val file =
      if (isMantra) audioRepository.mantraVoiceFile(protocolId)
      else audioRepository.protocolVoiceFile(protocolId)

    previewPlayer.playFile(
      file = file,
      volume = 1.0f,
      looping = false,
      onCompletion = { stopPreview() },
      onError = { msg ->
        stopPreview()
        _state.update { it.copy(errorMessage = msg) }
      },
    )
    _state.update { it.copy(isPlayingPreview = true, previewProgress = 0f, errorMessage = null) }
    previewJob?.cancel()
    previewJob =
      viewModelScope.launch {
        while (isActive && _state.value.isPlayingPreview) {
          val progress = previewPlayer.progressFraction()
          _state.update { it.copy(previewProgress = progress) }
          delay(60L)
        }
      }
  }

  fun stopPreview() {
    previewJob?.cancel()
    previewJob = null
    previewPlayer.stop()
    _state.update { it.copy(isPlayingPreview = false, previewProgress = 0f) }
  }

  fun importVoiceFromUri(uri: Uri, onSaved: () -> Unit = {}) {
    val st = _state.value
    val protocolId = st.protocolId
    val isMantra = st.isMantra
    if (protocolId.isBlank()) return
    stopPreview()
    viewModelScope.launch {
      val result =
        if (isMantra) audioRepository.importMantraAudioFromUri(protocolId, isVoice = true, uri = uri)
        else audioRepository.importProtocolVoiceFromUri(protocolId, uri)
      result
        .onSuccess {
          _state.update {
            it.copy(
              phase = StudioPhase.SAVED,
              hasVoice = true,
              amplitudes = List(28) { 0.24f },
              statusMessage =
                if (isMantra) "✅ Audio cargado para este mantra."
                else "✅ Audio cargado para este tratamiento.",
              errorMessage = null,
            )
          }
          onSaved()
        }
        .onFailure { err ->
          _state.update {
            it.copy(
              errorMessage = err.message ?: "No se pudo importar el archivo de audio.",
            )
          }
        }
    }
  }

  fun deleteVoice(onDeleted: () -> Unit = {}) {
    val st = _state.value
    val protocolId = st.protocolId
    val isMantra = st.isMantra
    if (protocolId.isBlank()) return
    stopPreview()
    if (isMantra) audioRepository.deleteMantraVoice(protocolId)
    else audioRepository.deleteProtocolVoice(protocolId)
    _state.update {
      it.copy(
        phase = StudioPhase.READY,
        hasVoice = false,
        elapsedMs = 0L,
        amplitudes = List(28) { 0.1f },
        statusMessage = null,
        errorMessage = null,
      )
    }
    onDeleted()
  }

  fun showMicrophonePermissionHelp(permanentlyDenied: Boolean) {
    _state.update {
      it.copy(
        phase = StudioPhase.PERMISSION_NEEDED,
        isPermissionPermanentlyDenied = permanentlyDenied,
      )
    }
  }

  fun dismissPermissionHelp() {
    _state.update {
      it.copy(
        phase = if (_state.value.hasVoice) StudioPhase.SAVED else StudioPhase.READY,
        isPermissionPermanentlyDenied = false,
      )
    }
  }

  fun closeStudio() {
    stopAll()
  }

  private fun stopAll() {
    meterJob?.cancel()
    meterJob = null
    previewJob?.cancel()
    previewJob = null
    recorder.stopAndRelease()
    previewPlayer.stop()
    discardActiveTemp(_state.value.isMantra)
    _state.update { it.copy(isPlayingPreview = false, previewProgress = 0f) }
  }

  override fun onCleared() {
    super.onCleared()
    stopAll()
  }
}

private inline fun <T, R> Result<T>.flatMap(transform: (T) -> Result<R>): Result<R> =
  fold(
    onSuccess = { transform(it) },
    onFailure = { Result.failure(it) },
  )
