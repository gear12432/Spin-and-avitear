package com.example.ui.teenpatti

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural low-latency sound effects engine for Teen Patti:
 * - Crisp gold coin clink for Chaal & boot deductions
 * - Card deal/flip swish for Queen dealing & Show
 * - Multicolor electric lightning zap for Sideshow
 * - Subtle pack drop & celebratory victory chime
 */
internal class TeenPattiSoundEngine {
    private val sampleRate = 22_050
    @Volatile private var soundEnabled = true

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
    }

    fun playCoinSound() {
        if (!soundEnabled) return
        playAsync {
            val durationMs = 240
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env1 = exp(-14.0 * t)
                val env2 = if (t > 0.045) exp(-16.0 * (t - 0.045)) else 0.0
                val ring1 = sin(2.0 * PI * 2280.0 * t) * 0.45 + sin(2.0 * PI * 3420.0 * t) * 0.25
                val ring2 = sin(2.0 * PI * 2960.0 * t) * 0.40 + sin(2.0 * PI * 4410.0 * t) * 0.22
                val sample = (ring1 * env1 + ring2 * env2).coerceIn(-1.0, 1.0)
                pcm[i] = (sample * 19_000).toInt().toShort()
            }
            pcm
        }
    }

    fun playCardFlipSound() {
        if (!soundEnabled) return
        playAsync {
            val durationMs = 110
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = sin(PI * (i.toDouble() / count)) * exp(-18.0 * t)
                val noise = (Random.nextDouble() * 2.0 - 1.0) * 0.55
                val snap = sin(2.0 * PI * (420.0 + 1800.0 * t) * t) * 0.30
                pcm[i] = ((noise + snap) * env * 15_000).toInt().coerceIn(-32767, 32767).toShort()
            }
            pcm
        }
    }

    fun playLightningSideshowSound() {
        if (!soundEnabled) return
        playAsync {
            val durationMs = 680
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val pulse = 0.55 + 0.45 * sin(2.0 * PI * 19.0 * t)
                val env = exp(-2.4 * t) * pulse
                val zap = sin(2.0 * PI * (180.0 + 950.0 * sin(2.0 * PI * 7.5 * t)) * t) * 0.40
                val crackle = (Random.nextDouble() * 2.0 - 1.0) * 0.48 * (if (Random.nextFloat() < 0.35f) 1.0 else 0.35)
                val sample = ((zap + crackle) * env).coerceIn(-1.0, 1.0)
                pcm[i] = (sample * 21_000).toInt().toShort()
            }
            pcm
        }
    }

    fun playPackSound() {
        if (!soundEnabled) return
        playAsync {
            val durationMs = 170
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val freq = 340.0 - 190.0 * (i.toDouble() / count)
                val env = exp(-12.0 * t)
                pcm[i] = (sin(2.0 * PI * freq * t) * env * 13_000).toInt().toShort()
            }
            pcm
        }
    }

    fun playWinFanfare() {
        if (!soundEnabled) return
        playAsync {
            val notes = listOf(523.25, 659.25, 783.99, 1046.50)
            val noteLen = (sampleRate * 0.14).toInt()
            val pcm = ShortArray(noteLen * notes.size + (sampleRate * 0.25).toInt())
            notes.forEachIndexed { idx, freq ->
                val start = idx * noteLen
                val end = minOf(pcm.size, start + (sampleRate * 0.30).toInt())
                for (i in start until end) {
                    val t = (i - start).toDouble() / sampleRate
                    val env = exp(-5.0 * t)
                    val tone = sin(2.0 * PI * freq * t) * 0.50 + sin(2.0 * PI * freq * 1.5 * t) * 0.18
                    val added = pcm[i] + (tone * env * 12_000).toInt()
                    pcm[i] = added.coerceIn(-32767, 32767).toShort()
                }
            }
            pcm
        }
    }

    /** Crisp casino timer tick played during the last 3 seconds of Color Game betting. */
    fun playCountdownTickSound(urgent: Boolean = false) {
        if (!soundEnabled) return
        playAsync {
            val durationMs = if (urgent) 120 else 80
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            val freq = if (urgent) 1280.0 else 920.0
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-28.0 * t)
                val tone = sin(2.0 * PI * freq * t) * 0.7 + sin(2.0 * PI * freq * 2.0 * t) * 0.3
                pcm[i] = (tone * env * 14_000).toInt().coerceIn(-32767, 32767).toShort()
            }
            pcm
        }
    }

    /** Grand victory brass/chime fanfare layered with sparkling coin cascade shower for Winner dialog. */
    fun playBigWinSound() {
        if (!soundEnabled) return
        playAsync {
            val notes = listOf(523.25, 659.25, 783.99, 1046.50, 1318.51, 1567.98)
            val noteGap = (sampleRate * 0.11).toInt()
            val totalLen = noteGap * notes.size + (sampleRate * 0.75).toInt()
            val pcm = ShortArray(totalLen)

            // Ascending royal fanfare arpeggio
            notes.forEachIndexed { idx, freq ->
                val start = idx * noteGap
                val end = minOf(totalLen, start + (sampleRate * 0.55).toInt())
                for (i in start until end) {
                    val t = (i - start).toDouble() / sampleRate
                    val env = exp(-3.6 * t) * (1.0 - exp(-90.0 * t))
                    val tone = sin(2.0 * PI * freq * t) * 0.45 +
                        sin(2.0 * PI * freq * 2.0 * t) * 0.16 +
                        sin(2.0 * PI * freq * 0.5 * t) * 0.14
                    val added = pcm[i] + (tone * env * 11_500).toInt()
                    pcm[i] = added.coerceIn(-32767, 32767).toShort()
                }
            }

            // Sparkling coin cascade shimmer
            for (c in 0 until 7) {
                val start = (sampleRate * (0.18 + c * 0.10)).toInt()
                val baseFreq = 2200.0 + (c % 3) * 480.0
                val end = minOf(totalLen, start + (sampleRate * 0.16).toInt())
                for (i in start until end) {
                    val t = (i - start).toDouble() / sampleRate
                    val env = exp(-18.0 * t)
                    val sparkle = sin(2.0 * PI * baseFreq * t) * 0.25 + sin(2.0 * PI * baseFreq * 1.48 * t) * 0.15
                    val added = pcm[i] + (sparkle * env * 8_500).toInt()
                    pcm[i] = added.coerceIn(-32767, 32767).toShort()
                }
            }
            pcm
        }
    }

    /** Soft descending chime when a betting round reveals without a user win. */
    fun playLoseTone() {
        if (!soundEnabled) return
        playAsync {
            val notes = listOf(392.0, 311.13)
            val noteGap = (sampleRate * 0.15).toInt()
            val totalLen = noteGap * notes.size + (sampleRate * 0.20).toInt()
            val pcm = ShortArray(totalLen)
            notes.forEachIndexed { idx, freq ->
                val start = idx * noteGap
                val end = minOf(totalLen, start + (sampleRate * 0.26).toInt())
                for (i in start until end) {
                    val t = (i - start).toDouble() / sampleRate
                    val env = exp(-7.0 * t)
                    val tone = sin(2.0 * PI * freq * t) * 0.55
                    val added = pcm[i] + (tone * env * 9_500).toInt()
                    pcm[i] = added.coerceIn(-32767, 32767).toShort()
                }
            }
            pcm
        }
    }

    private fun playAsync(builder: () -> ShortArray) {
        Thread {
            runCatching {
                val pcm = builder()
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.size * 2)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep(((pcm.size.toLong() * 1000L) / sampleRate) + 40L)
                track.stop()
                track.release()
            }
        }.start()
    }
}
