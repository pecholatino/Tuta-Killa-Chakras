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

  fun openForProtocol(protocolId: String, title: String, emoji: String, mantra: String) {
    stopAll()
    val hasVoice = audioRepository.hasProtocolVoice(protocolId)
    _state.value =
      ProtocolVoiceStudioState(
        protocolId = protocolId,
        title = title,
        emoji = emoji,
        mantra = mantra,
        phase = if (hasVoice) StudioPhase.SAVED else StudioPhase.READY,
        hasVoice = hasVoice,
        amplitudes = List(28) { if (hasVoice) 0.24f else 0.1f },
        statusMessage = if (hasVoice) "Tu voz ya está guardada para este tratamiento." else null,
      )
  }

  fun startRecording() {
    val protocolId = _state.value.protocolId
    if (protocolId.isBlank()) return
    stopPreview()
    val tempFile = audioRepository.tempVoiceFile()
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
    val protocolId = _state.value.protocolId
    if (protocolId.isBlank() || _state.value.phase != StudioPhase.RECORDING) return
    meterJob?.cancel()
    meterJob = null

    viewModelScope.launch {
      val result =
        withContext(Dispatchers.IO) {
          recorder.stopRecording().flatMap {
            audioRepository.commitTempProtocolRecording(protocolId)
          }
        }
      result
        .onSuccess {
          _state.update {
            it.copy(
              phase = StudioPhase.SAVED,
              hasVoice = true,
              amplitudes = List(28) { 0.24f },
              statusMessage = "✅ Voz guardada y lista para tu tratamiento.",
              errorMessage = null,
            )
          }
          onSaved()
        }
        .onFailure { err ->
          audioRepository.discardTempRecording()
          val savedNow = audioRepository.hasProtocolVoice(protocolId)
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
    meterJob?.cancel()
    meterJob = null
    recorder.stopAndRelease()
    audioRepository.discardTempRecording()
    val hasVoice =
      _state.value.protocolId.takeIf { it.isNotBlank() }?.let {
        audioRepository.hasProtocolVoice(it)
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
    val protocolId = _state.value.protocolId
    if (protocolId.isBlank() || !audioRepository.hasProtocolVoice(protocolId)) return
    val file = audioRepository.protocolVoiceFile(protocolId)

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
    val protocolId = _state.value.protocolId
    if (protocolId.isBlank()) return
    stopPreview()
    viewModelScope.launch {
      val result = audioRepository.importProtocolVoiceFromUri(protocolId, uri)
      result
        .onSuccess {
          _state.update {
            it.copy(
              phase = StudioPhase.SAVED,
              hasVoice = true,
              amplitudes = List(28) { 0.24f },
              statusMessage = "✅ Audio cargado para este tratamiento.",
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
    val protocolId = _state.value.protocolId
    if (protocolId.isBlank()) return
    stopPreview()
    audioRepository.deleteProtocolVoice(protocolId)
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
    audioRepository.discardTempRecording()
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
