package com.example.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.model.IntroVoiceKey
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

sealed interface IntroVoiceUiState {
  data object Idle : IntroVoiceUiState
  data object Preparing : IntroVoiceUiState
  data class Speaking(val detail: String) : IntroVoiceUiState
  data class Error(val message: String) : IntroVoiceUiState
}

/**
 * Offline welcome & closing voice guide supporting:
 * 1) User-imported custom audio files (via AudioPlayerManager)
 * 2) Local Spanish TextToSpeech synthesis of IntroVoiceKey scripts
 */
class IntroVoiceManager(private val context: Context) {

  private val _state = MutableStateFlow<IntroVoiceUiState>(IntroVoiceUiState.Idle)
  val state: StateFlow<IntroVoiceUiState> = _state.asStateFlow()

  private val customAudioPlayer = AudioPlayerManager()

  @Volatile private var tts: TextToSpeech? = null
  @Volatile private var ttsReady: Boolean = false
  @Volatile private var activeUtteranceId: String? = null
  private var activeDeferred: CompletableDeferred<Boolean>? = null
  private var initDeferred: CompletableDeferred<Boolean>? = null

  private suspend fun ensureTtsReady(): Boolean =
    withContext(Dispatchers.Main) {
      if (ttsReady && tts != null) return@withContext true
      initDeferred?.let { return@withContext it.await() }

      val deferred = CompletableDeferred<Boolean>()
      initDeferred = deferred
      runCatching {
        val engine =
          TextToSpeech(context.applicationContext) { status ->
            val ok =
              if (status == TextToSpeech.SUCCESS) {
                val e = tts
                if (e != null) {
                  val spanish = Locale.forLanguageTag("es-ES")
                  val langRes = e.setLanguage(spanish)
                  if (langRes == TextToSpeech.LANG_MISSING_DATA ||
                    langRes == TextToSpeech.LANG_NOT_SUPPORTED
                  ) {
                    e.setLanguage(Locale.forLanguageTag("es"))
                  }
                  e.setSpeechRate(0.86f)
                  e.setPitch(0.95f)
                  e.setOnUtteranceProgressListener(
                    object : UtteranceProgressListener() {
                      override fun onStart(utteranceId: String?) = Unit

                      override fun onDone(utteranceId: String?) {
                        if (utteranceId == activeUtteranceId) {
                          completeCurrent(true)
                        }
                      }

                      @Deprecated("Deprecated in Java")
                      override fun onError(utteranceId: String?) {
                        if (utteranceId == activeUtteranceId) {
                          completeCurrent(false)
                        }
                      }

                      override fun onError(utteranceId: String?, errorCode: Int) {
                        if (utteranceId == activeUtteranceId) {
                          completeCurrent(false)
                        }
                      }
                    }
                  )
                  true
                } else {
                  false
                }
              } else {
                false
              }
            ttsReady = ok
            deferred.complete(ok)
          }
        tts = engine
      }.onFailure {
        ttsReady = false
        deferred.complete(false)
      }

      val ready = deferred.await()
      if (!ready) initDeferred = null
      ready
    }

  private fun completeCurrent(success: Boolean) {
    val def = activeDeferred
    activeDeferred = null
    activeUtteranceId = null
    _state.value = IntroVoiceUiState.Idle
    def?.complete(success)
  }

  suspend fun speakAndAwait(key: IntroVoiceKey, customFile: File? = null): Boolean {
    stop()
    _state.value = IntroVoiceUiState.Preparing

    if (customFile != null && customFile.exists() && customFile.length() > 44L) {
      _state.value = IntroVoiceUiState.Speaking(key.soundDescriptor)
      val ok = customAudioPlayer.playFileAndAwaitCompletion(customFile, volume = 1.0f)
      _state.value = IntroVoiceUiState.Idle
      return ok
    }

    val ready = ensureTtsReady()
    val engine = tts
    if (!ready || engine == null) {
      _state.value = IntroVoiceUiState.Error("Voz del sistema no disponible en este teléfono")
      return false
    }

    val utteranceId = "intro_${UUID.randomUUID()}"
    val deferred = CompletableDeferred<Boolean>()
    activeUtteranceId = utteranceId
    activeDeferred = deferred
    _state.value = IntroVoiceUiState.Speaking(key.soundDescriptor)

    val queued =
      runCatching {
        val params = Bundle()
        engine.speak(key.spokenScript, TextToSpeech.QUEUE_FLUSH, params, utteranceId) ==
          TextToSpeech.SUCCESS
      }.getOrDefault(false)

    if (!queued) {
      completeCurrent(false)
      _state.value = IntroVoiceUiState.Error("No se pudo reproducir la voz guía")
      return false
    }

    return try {
      deferred.await()
    } finally {
      if (activeUtteranceId == utteranceId) {
        activeUtteranceId = null
        activeDeferred = null
        _state.value = IntroVoiceUiState.Idle
      }
    }
  }

  fun stop() {
    customAudioPlayer.stop()
    runCatching { tts?.stop() }
    val def = activeDeferred
    activeDeferred = null
    activeUtteranceId = null
    _state.value = IntroVoiceUiState.Idle
    def?.complete(false)
  }

  fun isActive(): Boolean =
    _state.value is IntroVoiceUiState.Preparing || _state.value is IntroVoiceUiState.Speaking

  fun release() {
    stop()
    runCatching {
      tts?.shutdown()
    }
    tts = null
    ttsReady = false
    initDeferred = null
  }
}
