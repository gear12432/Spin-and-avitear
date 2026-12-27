package com.example.ui.diamond777

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight zero-dependency procedural audio engine for Diamond 777 / Pukar:
 * - Mechanical arcade reel ticks while spinning
 * - Punchy reel lock-in thuds when each reel stops
 * - Ascending neon win fanfare / respin chime
 * - Crisp tactile button clicks
 */
class Diamond777SoundEngine {

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var soundEnabled: Boolean = true

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
    }

    fun playSpinTick() {
        if (!soundEnabled) return
        playTone(freqStart = 520.0, freqEnd = 280.0, durationSec = 0.045, decay = 38.0, volume = 0.22)
    }

    fun playReelStop() {
        if (!soundEnabled) return
        playTone(freqStart = 185.0, freqEnd = 68.0, durationSec = 0.11, decay = 18.0, volume = 0.50)
    }

    fun playButtonClick() {
        if (!soundEnabled) return
        playTone(freqStart = 760.0, freqEnd = 520.0, durationSec = 0.04, decay = 42.0, volume = 0.25)
    }

    fun playRespinChime() {
        if (!soundEnabled) return
        scope.launch {
            playToneBlocking(523.25, 659.25, 0.10, 12.0, 0.36)
            playToneBlocking(783.99, 1046.50, 0.18, 9.0, 0.42)
        }
    }

    fun playWinFanfare(bigWin: Boolean) {
        if (!soundEnabled) return
        scope.launch {
            val notes = if (bigWin) {
                listOf(523.25, 659.25, 783.99, 1046.50, 1318.51)
            } else {
                listOf(587.33, 739.99, 880.00)
            }
            notes.forEachIndexed { idx, freq ->
                playToneBlocking(freq, freq * 1.015, if (idx == notes.lastIndex) 0.26 else 0.085, 9.0, 0.40)
            }
        }
    }

    private fun playTone(
        freqStart: Double,
        freqEnd: Double,
        durationSec: Double,
        decay: Double,
        volume: Double,
    ) {
        scope.launch {
            playToneBlocking(freqStart, freqEnd, durationSec, decay, volume)
        }
    }

    private suspend fun playToneBlocking(
        freqStart: Double,
        freqEnd: Double,
        durationSec: Double,
        decay: Double,
        volume: Double,
    ) {
        var track: AudioTrack? = null
        try {
            val count = (sampleRate * durationSec).toInt().coerceAtLeast(128)
            val pcm = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / count.toDouble()
                val freq = freqStart + (freqEnd - freqStart) * progress
                phase += (2.0 * PI * freq) / sampleRate
                val env = exp(-t * decay)
                val s = sin(phase) * env * volume
                pcm[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
            }
            track = AudioTrack.Builder()
                .setAudioAttributes(audioAttributes)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            delay((durationSec * 1000).toLong() + 35L)
        } catch (_: Throwable) {
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }

    fun release() {
        scope.cancel()
    }
}
