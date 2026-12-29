package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.OrbitSpeed
import com.example.model.SoundMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class SoundEngineParams(
  val carrierHz: Double = 528.0,
  val mode: SoundMode = SoundMode.PURE_TONE,
  val beatHz: Double = 7.83,
  val orbitSpeed: OrbitSpeed = OrbitSpeed.SLOW,
)

data class EightDFrameParams(
  val panLeftGain: Double,
  val panRightGain: Double,
  val depthEnvelope: Double,
  val itdDelaySamples: Double,
  val fundamentalWeight: Double,
  val subOctaveWeight: Double,
)

/**
 * Click-free 3-mode stereo PCM synthesizer for Tuta Killa Pro:
 * 1. PURE_TONE: Exact sine wave (Left = Right = carrierHz)
 * 2. BINAURAL: Symmetric carrier offset (L = carrier - beat/2, R = carrier + beat/2)
 * 3. EIGHT_D: Constant-power 360° orbit panning [0.10, 0.90], front-back depth envelope
 *    (0.80 + 0.20 * depth), interaural micro-delay (max ±0.35 ms), warm sub-octave blend (10-14%).
 */
class SoundModeEngine(private val sampleRate: Int = 44100) {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

  @Volatile private var params = SoundEngineParams()
  @Volatile private var isPaused: Boolean = false
  @Volatile private var isRunning: Boolean = false
  @Volatile private var currentOrbitPhase: Double = 0.0

  // Per-sample master cosine S-curve envelope state (click-free fades)
  private val envLock = Any()
  private var envStart: Double = 0.0
  private var envTarget: Double = 0.0
  private var envCurrent: Double = 0.0
  private var envTotalSamples: Long = 0L
  private var envElapsedSamples: Long = 0L

  private var audioTrack: AudioTrack? = null
  private var generatorJob: Job? = null

  companion object {
    const val MIN_CARRIER_HZ = 80.0
    const val MAX_CARRIER_HZ = 1200.0
    const val MIN_BEAT_HZ = 0.5
    const val MAX_BEAT_HZ = 40.0
    const val MAX_ITD_SECONDS = 0.00035 // ±0.35 ms micro interaural time difference
    const val MIN_PAN = 0.10
    const val MAX_PAN = 0.90

    /**
     * Exact comfortable loudness curve so high frequencies never sound piercing.
     */
    fun comfortGainForHz(carrierHz: Double): Double =
      when {
        carrierHz <= 210.0 -> 0.58
        carrierHz <= 300.0 -> 0.50
        carrierHz <= 430.0 -> 0.42
        carrierHz <= 550.0 -> 0.36
        carrierHz <= 660.0 -> 0.31
        carrierHz <= 770.0 -> 0.27
        carrierHz <= 880.0 -> 0.24
        else -> 0.21
      }

    fun binauralFrequencies(carrierHz: Double, beatHz: Double): Pair<Double, Double> {
      val safeCarrier = carrierHz.coerceIn(MIN_CARRIER_HZ, MAX_CARRIER_HZ)
      val safeBeat = beatHz.coerceIn(MIN_BEAT_HZ, MAX_BEAT_HZ)
      val left = (safeCarrier - safeBeat / 2.0).coerceAtLeast(20.0)
      val right = (safeCarrier + safeBeat / 2.0).coerceAtLeast(20.0)
      return left to right
    }

    /**
     * Computes instantaneous 360° 8D spatial parameters for normalized orbit angle [orbitPhaseRad].
     */
    fun computeEightDParams(
      orbitPhaseRad: Double,
      carrierHz: Double,
      sampleRate: Int = 44100,
    ): EightDFrameParams {
      // Azimuth oscillates smoothly around the listener
      val panRaw = 0.5 + 0.4 * sin(orbitPhaseRad)
      val pan = panRaw.coerceIn(MIN_PAN, MAX_PAN)
      // Constant-power panning gains
      val angle = pan * (PI / 2.0)
      val gainL = cos(angle)
      val gainR = sin(angle)

      // Front (+1) to back (0) depth envelope: [0.80, 1.00]
      val depth = 0.5 * (1.0 + cos(orbitPhaseRad))
      val depthEnv = 0.80 + 0.20 * depth

      // Micro-delay interaural ±0.35 ms (positive = right ear delayed slightly, sound on left)
      val maxDelaySamples = MAX_ITD_SECONDS * sampleRate
      val itdSamples = (-sin(orbitPhaseRad) * maxDelaySamples).coerceIn(-maxDelaySamples, maxDelaySamples)

      // Warm harmonic mix: 86–90% fundamental + 10–14% sub-octave
      val warmthRatio = if (carrierHz >= 500.0) 0.14 else if (carrierHz >= 300.0) 0.12 else 0.10
      val fundamentalWeight = 1.0 - warmthRatio
      return EightDFrameParams(
        panLeftGain = gainL,
        panRightGain = gainR,
        depthEnvelope = depthEnv,
        itdDelaySamples = itdSamples,
        fundamentalWeight = fundamentalWeight,
        subOctaveWeight = warmthRatio,
      )
    }
  }

  fun orbitProgressNormalized(): Double = ((currentOrbitPhase % (2.0 * PI)) + (2.0 * PI)) % (2.0 * PI) / (2.0 * PI)

  fun start(initialParams: SoundEngineParams, initialGain: Double = 0.0) {
    stop()
    params =
      initialParams.copy(
        carrierHz = initialParams.carrierHz.coerceIn(MIN_CARRIER_HZ, MAX_CARRIER_HZ),
        beatHz = initialParams.beatHz.coerceIn(MIN_BEAT_HZ, MAX_BEAT_HZ),
      )
    isPaused = false
    isRunning = true
    currentOrbitPhase = 0.0

    val clampedInitial = initialGain.coerceIn(0.0, 1.0)
    synchronized(envLock) {
      envStart = clampedInitial
      envTarget = clampedInitial
      envCurrent = clampedInitial
      envTotalSamples = 0L
      envElapsedSamples = 0L
    }

    val minBufferBytes =
      AudioTrack.getMinBufferSize(
        sampleRate,
        AudioFormat.CHANNEL_OUT_STEREO,
        AudioFormat.ENCODING_PCM_16BIT,
      )
    val bufferBytes = maxOf(minBufferBytes, sampleRate / 5 * 4)

    val track =
      AudioTrack.Builder()
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        )
        .setAudioFormat(
          AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
            .build()
        )
        .setBufferSizeInBytes(bufferBytes)
        .setTransferMode(AudioTrack.MODE_STREAM)
        .build()

    audioTrack = track
    runCatching { track.play() }

    generatorJob =
      scope.launch {
        val framesPerChunk = 1024
        val pcmBuffer = ShortArray(framesPerChunk * 2)
        val twoPi = 2.0 * PI

        var phaseLeft = 0.0
        var phaseRight = 0.0
        var phaseSub = 0.0
        var orbitPhase = 0.0

        // Small circular delay buffer for smooth interaural micro-delay (±0.35 ms)
        val delayBufSize = 64
        val delayMask = delayBufSize - 1
        val delayBuf = DoubleArray(delayBufSize)
        var delayWriteIdx = 0

        while (isActive && isRunning) {
          if (isPaused) {
            delay(40L)
            continue
          }

          val p = params
          val carrier = p.carrierHz.coerceIn(MIN_CARRIER_HZ, MAX_CARRIER_HZ)
          val comfortGain = comfortGainForHz(carrier)
          val maxAmp = comfortGain * Short.MAX_VALUE

          val (freqL, freqR) =
            when (p.mode) {
              SoundMode.PURE_TONE -> carrier to carrier
              SoundMode.BINAURAL -> binauralFrequencies(carrier, p.beatHz)
              SoundMode.EIGHT_D -> carrier to carrier
            }

          val incL = twoPi * freqL / sampleRate
          val incR = twoPi * freqR / sampleRate
          val incSub = twoPi * (carrier * 0.5) / sampleRate
          val orbitInc = twoPi / (p.orbitSpeed.seconds * sampleRate)

          // Snapshot envelope state once per chunk to keep inner sample loop lock-free
          var start: Double
          var target: Double
          var total: Long
          var elapsed: Long
          var current: Double
          synchronized(envLock) {
            start = envStart
            target = envTarget
            total = envTotalSamples
            elapsed = envElapsedSamples
            current = envCurrent
          }

          for (i in 0 until framesPerChunk) {
            val envGain =
              if (total > 0L && elapsed < total) {
                elapsed++
                val progress = (elapsed.toDouble() / total.toDouble()).coerceIn(0.0, 1.0)
                val sCurve = 0.5 * (1.0 - cos(PI * progress))
                current = start + (target - start) * sCurve
                if (elapsed >= total) {
                  current = target
                  total = 0L
                }
                current
              } else {
                current
              }

            val rawL: Double
            val rawR: Double

            when (p.mode) {
              SoundMode.PURE_TONE -> {
                val s = sin(phaseLeft)
                rawL = s
                rawR = s
                phaseLeft += incL
                if (phaseLeft >= twoPi) phaseLeft -= twoPi
              }
              SoundMode.BINAURAL -> {
                rawL = sin(phaseLeft)
                rawR = sin(phaseRight)
                phaseLeft += incL
                if (phaseLeft >= twoPi) phaseLeft -= twoPi
                phaseRight += incR
                if (phaseRight >= twoPi) phaseRight -= twoPi
              }
              SoundMode.EIGHT_D -> {
                val ed = computeEightDParams(orbitPhase, carrier, sampleRate)
                val mono =
                  ed.fundamentalWeight * sin(phaseLeft) +
                    ed.subOctaveWeight * sin(phaseSub)

                // Store mono sample into delay buffer for fractional ITD interpolation
                delayBuf[delayWriteIdx] = mono
                val baseDelayCenter = 20.0
                val delaySamplesL = (baseDelayCenter + ed.itdDelaySamples.coerceAtLeast(0.0))
                val delaySamplesR = (baseDelayCenter + (-ed.itdDelaySamples).coerceAtLeast(0.0))

                val sampleDelL = readFractionalDelay(delayBuf, delayWriteIdx, delayMask, delaySamplesL)
                val sampleDelR = readFractionalDelay(delayBuf, delayWriteIdx, delayMask, delaySamplesR)

                // Normalize constant power peak slightly (sqrt(2) scaling keeps loudness balanced)
                val norm = sqrt(1.4)
                rawL = (sampleDelL * ed.panLeftGain * ed.depthEnvelope * norm).coerceIn(-1.0, 1.0)
                rawR = (sampleDelR * ed.panRightGain * ed.depthEnvelope * norm).coerceIn(-1.0, 1.0)

                delayWriteIdx = (delayWriteIdx + 1) and delayMask
                phaseLeft += incL
                if (phaseLeft >= twoPi) phaseLeft -= twoPi
                phaseSub += incSub
                if (phaseSub >= twoPi) phaseSub -= twoPi
                orbitPhase += orbitInc
                if (orbitPhase >= twoPi) orbitPhase -= twoPi
              }
            }

            pcmBuffer[i * 2] = (rawL * maxAmp * envGain).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            pcmBuffer[i * 2 + 1] = (rawR * maxAmp * envGain).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
          }

          currentOrbitPhase = orbitPhase

          synchronized(envLock) {
            if (envStart == start && envTarget == target && envTotalSamples > 0L) {
              envElapsedSamples = elapsed
              envCurrent = current
              if (total == 0L) {
                envTotalSamples = 0L
                envCurrent = target
              }
            }
          }

          runCatching {
            track.write(pcmBuffer, 0, pcmBuffer.size, AudioTrack.WRITE_BLOCKING)
          }
        }
      }
  }

  private fun readFractionalDelay(
    buffer: DoubleArray,
    writeIdx: Int,
    mask: Int,
    delaySamples: Double,
  ): Double {
    val intDelay = delaySamples.toInt()
    val frac = delaySamples - intDelay
    val idx0 = (writeIdx - intDelay) and mask
    val idx1 = (idx0 - 1) and mask
    return buffer[idx0] * (1.0 - frac) + buffer[idx1] * frac
  }

  fun updateParams(newParams: SoundEngineParams) {
    params =
      newParams.copy(
        carrierHz = newParams.carrierHz.coerceIn(MIN_CARRIER_HZ, MAX_CARRIER_HZ),
        beatHz = newParams.beatHz.coerceIn(MIN_BEAT_HZ, MAX_BEAT_HZ),
      )
  }

  fun fadeTo(target: Double, durationMs: Long) {
    val clamped = target.coerceIn(0.0, 1.0)
    synchronized(envLock) {
      envStart = envCurrent
      envTarget = clamped
      val samples = ((sampleRate * durationMs.coerceAtLeast(0L)) / 1000.0).roundToLong()
      if (samples <= 0L || abs(envTarget - envStart) < 1e-6) {
        envCurrent = clamped
        envTotalSamples = 0L
        envElapsedSamples = 0L
      } else {
        envTotalSamples = samples
        envElapsedSamples = 0L
      }
    }
  }

  fun fadeIn(durationMs: Long = 1400L) = fadeTo(1.0, durationMs)

  fun fadeOut(durationMs: Long = 1400L) = fadeTo(0.0, durationMs)

  fun pause() {
    isPaused = true
    runCatching { audioTrack?.pause() }
  }

  fun resume() {
    isPaused = false
    runCatching { audioTrack?.play() }
  }

  fun stop() {
    isRunning = false
    isPaused = false
    generatorJob?.cancel()
    generatorJob = null
    synchronized(envLock) {
      envStart = 0.0
      envTarget = 0.0
      envCurrent = 0.0
      envTotalSamples = 0L
      envElapsedSamples = 0L
    }
    runCatching {
      audioTrack?.let { track ->
        if (track.playState == AudioTrack.PLAYSTATE_PLAYING ||
          track.playState == AudioTrack.PLAYSTATE_PAUSED
        ) {
          track.pause()
          track.flush()
          track.stop()
        }
        track.release()
      }
    }
    audioTrack = null
  }

  fun release() {
    stop()
    scope.cancel()
  }
}
