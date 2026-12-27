package com.example.ui.aviator

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight zero-dependency procedural audio engine for Aviator:
 * - Continuous rising propeller/jet flight loop while the plane flies
 * - Punchy descending crash/fly-away burst when the round crashes
 * - Crisp upward chime on Cash Out
 *
 * Always wrapped in try/catch so devices/emulators without audio hardware remain crash-free.
 */
class AviatorSoundEngine {

    private val sampleRate = 22050
    private val audioScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var flightPitchFactor: Float = 1.0f

    @Volatile
    private var soundEnabled: Boolean = true

    private var flightJob: Job? = null
    private var activeFlightTrack: AudioTrack? = null

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
        if (!enabled) {
            stopFlightSound()
        }
    }

    fun updateMultiplierPitch(multiplier: Double) {
        flightPitchFactor = (1.0 + ((multiplier - 1.0).coerceIn(0.0, 10.0) * 0.14)).toFloat()
    }

    fun startFlightSound() {
        if (!soundEnabled) return
        stopFlightSound()
        flightPitchFactor = 1.0f

        flightJob = audioScope.launch {
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                ).coerceAtLeast(2048)

                track = AudioTrack.Builder()
                    .setAudioAttributes(audioAttributes)
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                activeFlightTrack = track
                track.play()

                val chunkSize = 1024
                val buffer = ShortArray(chunkSize)
                var phaseLow = 0.0
                var phaseProp = 0.0
                var phaseHarm = 0.0
                var lastNoise = 0f

                while (isActive && soundEnabled) {
                    val pitch = flightPitchFactor
                    val lowFreq = 62.0 * pitch
                    val propFreq = 118.0 * pitch
                    val harmFreq = 176.0 * pitch

                    for (i in 0 until chunkSize) {
                        phaseLow += (2.0 * PI * lowFreq) / sampleRate
                        phaseProp += (2.0 * PI * propFreq) / sampleRate
                        phaseHarm += (2.0 * PI * harmFreq) / sampleRate

                        // Gentle low-pass filtered wind hiss
                        val rawNoise = Random.nextFloat() * 2f - 1f
                        lastNoise = lastNoise * 0.88f + rawNoise * 0.12f

                        // Smooth propeller blade pulsation envelope
                        val bladePulse = 0.65 + 0.35 * sin(phaseLow * 0.5)
                        val sample = (
                            sin(phaseLow) * 0.30 +
                                sin(phaseProp) * 0.24 * bladePulse +
                                sin(phaseHarm) * 0.10 +
                                lastNoise * 0.20
                            ) * 0.36

                        buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                    }
                    track.write(buffer, 0, chunkSize)
                }
            } catch (_: Throwable) {
                // Ignore safely on devices without audio output
            } finally {
                try {
                    track?.pause()
                    track?.flush()
                    track?.release()
                } catch (_: Throwable) {
                }
                if (activeFlightTrack === track) {
                    activeFlightTrack = null
                }
            }
        }
    }

    fun stopFlightSound() {
        flightJob?.cancel()
        flightJob = null
        val track = activeFlightTrack
        activeFlightTrack = null
        if (track != null) {
            try {
                track.pause()
                track.flush()
                track.release()
            } catch (_: Throwable) {
            }
        }
    }

    fun playCrashSound() {
        stopFlightSound()
        if (!soundEnabled) return
        audioScope.launch {
            var track: AudioTrack? = null
            try {
                val durationSec = 0.68
                val totalSamples = (sampleRate * durationSec).toInt()
                val samples = ShortArray(totalSamples)
                var phase = 0.0
                var lastNoise = 0f

                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * 4.4)
                    val dropFreq = 195.0 * exp(-t * 3.1) + 38.0
                    phase += (2.0 * PI * dropFreq) / sampleRate

                    val noise = Random.nextFloat() * 2f - 1f
                    lastNoise = lastNoise * 0.70f + noise * 0.30f

                    val boom = sin(phase) * 0.62
                    val whoosh = lastNoise * 0.55 * exp(-t * 2.6)
                    val mixed = (boom + whoosh) * env * 0.82
                    samples[i] = (mixed.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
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
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                kotlinx.coroutines.delay((durationSec * 1000).toLong() + 120L)
            } catch (_: Throwable) {
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun playCashOutSound() {
        if (!soundEnabled) return
        audioScope.launch {
            var track: AudioTrack? = null
            try {
                val durationSec = 0.28
                val totalSamples = (sampleRate * durationSec).toInt()
                val samples = ShortArray(totalSamples)
                var phase = 0.0

                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = if (t < 0.11) 660.0 else 990.0
                    phase += (2.0 * PI * freq) / sampleRate
                    val env = exp(-(if (t < 0.11) t else t - 0.11) * 14.0)
                    val mixed = sin(phase) * env * 0.45
                    samples[i] = (mixed.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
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
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                kotlinx.coroutines.delay(380L)
            } catch (_: Throwable) {
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun release() {
        stopFlightSound()
        audioScope.cancel()
    }
}
