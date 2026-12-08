package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.chord.StrumMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.tanh
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GuitarAudioEngine {

  private val sampleRate = 44_100
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

  private var playJob: Job? = null
  private var visualJob: Job? = null
  private var activeTrack: AudioTrack? = null

  private val _isPlaying = MutableStateFlow(false)
  val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

  private val _activeStringIndex = MutableStateFlow<Int?>(null)
  val activeStringIndex: StateFlow<Int?> = _activeStringIndex.asStateFlow()

  fun playChord(
    midiNotes: List<Int?>,
    strumMode: StrumMode,
    strumSpeedMs: Int = 34,
  ) {
    stop()

    val indexedNotes = midiNotes.mapIndexedNotNull { idx, midi ->
      if (midi != null) idx to midi else null
    }
    if (indexedNotes.isEmpty()) return

    val orderedNotes = when (strumMode) {
      StrumMode.DOWN -> indexedNotes
      StrumMode.UP -> indexedNotes.reversed()
      StrumMode.ARPEGGIO -> indexedNotes
    }

    val stepDelayMs = when (strumMode) {
      StrumMode.DOWN -> strumSpeedMs.coerceIn(18, 80)
      StrumMode.UP -> (strumSpeedMs * 0.85f).roundToInt().coerceIn(16, 70)
      StrumMode.ARPEGGIO -> 145
    }

    val ringSeconds = if (strumMode == StrumMode.ARPEGGIO) 2.6 else 2.2
    val totalSamples = (sampleRate * (ringSeconds + orderedNotes.size * (stepDelayMs / 1000.0))).roundToInt()

    // Visual string highlight sequence
    visualJob = scope.launch {
      _isPlaying.value = true
      for ((stringIdx, _) in orderedNotes) {
        if (!isActive) break
        _activeStringIndex.value = stringIdx
        delay(stepDelayMs.toLong().coerceAtLeast(35L))
      }
      delay(450L)
      _activeStringIndex.value = null
      _isPlaying.value = false
    }

    playJob = scope.launch {
      val mixBuffer = DoubleArray(totalSamples)

      orderedNotes.forEachIndexed { orderIdx, (stringIdx, midi) ->
        if (!isActive) return@launch
        val startSample = ((orderIdx * stepDelayMs) / 1000.0 * sampleRate).roundToInt()
        val noteSamples = totalSamples - startSample
        if (noteSamples > 0) {
          val plucked = synthesizeKarplusStrong(
            midiNote = midi,
            numSamples = noteSamples,
            stringIndex = stringIdx,
          )
          val gain = 0.30 // Headroom for up to 6 simultaneous strings
          for (i in 0 until noteSamples) {
            mixBuffer[startSample + i] += plucked[i] * gain
          }
        }
      }

      val pcm = ShortArray(totalSamples)
      for (i in 0 until totalSamples) {
        // Gentle soft clipping + fade out tail
        val fadeOut = if (i > totalSamples - 2205) {
          (totalSamples - i) / 2205.0
        } else {
          1.0
        }
        val sample = tanh(mixBuffer[i] * 1.15) * fadeOut
        pcm[i] = (sample * Short.MAX_VALUE).roundToInt()
          .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
          .toShort()
      }

      writeAndPlayPcm(pcm)
    }
  }

  fun playSingleString(stringIndex: Int, midiNote: Int) {
    stop()
    val numSamples = (sampleRate * 1.8).roundToInt()

    visualJob = scope.launch {
      _isPlaying.value = true
      _activeStringIndex.value = stringIndex
      delay(500L)
      _activeStringIndex.value = null
      _isPlaying.value = false
    }

    playJob = scope.launch {
      val raw = synthesizeKarplusStrong(
        midiNote = midiNote,
        numSamples = numSamples,
        stringIndex = stringIndex,
      )
      val pcm = ShortArray(numSamples)
      for (i in 0 until numSamples) {
        val fadeOut = if (i > numSamples - 1500) (numSamples - i) / 1500.0 else 1.0
        val s = tanh(raw[i] * 0.72) * fadeOut
        pcm[i] = (s * Short.MAX_VALUE).roundToInt()
          .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
          .toShort()
      }
      writeAndPlayPcm(pcm)
    }
  }

  private fun synthesizeKarplusStrong(
    midiNote: Int,
    numSamples: Int,
    stringIndex: Int,
  ): DoubleArray {
    val freq = 440.0 * 2.0.pow((midiNote - 69) / 12.0)
    val periodFloat = sampleRate / freq
    val delayLen = periodFloat.roundToInt().coerceAtLeast(2)

    val ringBuffer = DoubleArray(delayLen)
    val rng = Random(midiNote * 31 + stringIndex * 17)

    // Warm pick excitation: blend low-passed noise with fundamental pulse
    var prevNoise = 0.0
    for (i in 0 until delayLen) {
      val white = rng.nextDouble(-1.0, 1.0)
      val filtered = 0.55 * white + 0.45 * prevNoise
      prevNoise = filtered
      val fundamental = 0.25 * cos(2.0 * PI * i / delayLen)
      ringBuffer[i] = (filtered * 0.85 + fundamental).coerceIn(-1.0, 1.0)
    }

    val output = DoubleArray(numSamples)
    // Bass strings sustain slightly longer than thin treble strings
    val decay = when (stringIndex) {
      0, 1 -> 0.9968
      2, 3 -> 0.9960
      else -> 0.9950
    }
    // Brightness blend factor (guitar body warmth)
    val brightness = when (stringIndex) {
      0, 1 -> 0.48
      2, 3 -> 0.50
      else -> 0.52
    }

    var idx = 0
    var prevSample = ringBuffer[delayLen - 1]
    for (n in 0 until numSamples) {
      val current = ringBuffer[idx]
      // Smooth attack over first ~4ms to avoid click
      val env = if (n < 180) n / 180.0 else 1.0
      output[n] = current * env

      val next = decay * (brightness * current + (1.0 - brightness) * prevSample)
      prevSample = current
      ringBuffer[idx] = next
      idx = (idx + 1) % delayLen
    }
    return output
  }

  private suspend fun writeAndPlayPcm(pcm: ShortArray) {
    val minBufBytes = AudioTrack.getMinBufferSize(
      sampleRate,
      AudioFormat.CHANNEL_OUT_MONO,
      AudioFormat.ENCODING_PCM_16BIT,
    )
    val bufBytes = maxOf(minBufBytes, pcm.size * 2)

    val track = try {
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
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        )
        .setTransferMode(AudioTrack.MODE_STATIC)
        .setBufferSizeInBytes(bufBytes)
        .build()
    } catch (_: Throwable) {
      return
    }

    activeTrack = track
    try {
      track.write(pcm, 0, pcm.size)
      track.play()
      val durationMs = (pcm.size * 1000L) / sampleRate
      delay(durationMs + 60L)
    } catch (_: Throwable) {
      // Ignore playback interruption
    } finally {
      try {
        if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
          track.stop()
        }
        track.release()
      } catch (_: Throwable) {
      }
      if (activeTrack === track) {
        activeTrack = null
      }
    }
  }

  fun stop() {
    playJob?.cancel()
    visualJob?.cancel()
    playJob = null
    visualJob = null
    activeTrack?.let { track ->
      try {
        if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
          track.stop()
        }
        track.release()
      } catch (_: Throwable) {
      }
    }
    activeTrack = null
    _activeStringIndex.value = null
    _isPlaying.value = false
  }

  fun release() {
    stop()
    scope.cancel()
  }
}
