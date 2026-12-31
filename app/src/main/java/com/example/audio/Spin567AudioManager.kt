package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.util.Log
import com.example.R

/**
 * Lifecycle-aware audio manager for Spin 567 background music (home.mp3),
 * Spin Wheel sound effect (spin.mp3), and UI open/close SFX (open.wav / close.wav).
 */
class Spin567AudioManager(private val appContext: Context) {

    private var homePlayer: MediaPlayer? = null
    private var spinPlayer: MediaPlayer? = null
    private var sfxPool: SoundPool? = null
    private var openSoundId: Int = 0
    private var closeSoundId: Int = 0

    private fun musicAttributes(): AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    private fun sfxAttributes(): AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private fun ensureSfxPool(): SoundPool {
        val existing = sfxPool
        if (existing != null) return existing
        return SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(sfxAttributes())
            .build()
            .also { pool ->
                openSoundId = runCatching { pool.load(appContext, R.raw.open, 1) }.getOrDefault(0)
                closeSoundId = runCatching { pool.load(appContext, R.raw.close, 1) }.getOrDefault(0)
                sfxPool = pool
            }
    }

    fun warmupUiSounds() {
        runCatching { ensureSfxPool() }
    }

    fun playOpenSound() {
        runCatching {
            val pool = ensureSfxPool()
            if (openSoundId != 0) {
                pool.play(openSoundId, 1.0f, 1.0f, 1, 0, 1.0f)
            }
        }.onFailure { err ->
            Log.w(TAG, "Unable to play open.wav: ${err.localizedMessage}")
        }
    }

    fun playCloseSound() {
        runCatching {
            val pool = ensureSfxPool()
            if (closeSoundId != 0) {
                pool.play(closeSoundId, 1.0f, 1.0f, 1, 0, 1.0f)
            }
        }.onFailure { err ->
            Log.w(TAG, "Unable to play close.wav: ${err.localizedMessage}")
        }
    }

    fun startOrResumeHomeMusic() {
        runCatching {
            val existing = homePlayer
            if (existing != null) {
                if (!existing.isPlaying) {
                    existing.start()
                }
                return
            }
            val player = MediaPlayer().apply {
                setAudioAttributes(musicAttributes())
                val afd = appContext.resources.openRawResourceFd(R.raw.home)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = true
                setVolume(0.38f, 0.38f)
                prepare()
                start()
            }
            homePlayer = player
        }.onFailure { err ->
            Log.w(TAG, "Unable to play home music: ${err.localizedMessage}")
            runCatching { homePlayer?.release() }
            homePlayer = null
        }
    }

    fun pauseHomeMusic() {
        runCatching {
            val player = homePlayer ?: return
            if (player.isPlaying) {
                player.pause()
            }
        }
    }

    fun playSpinSound() {
        runCatching {
            val existing = spinPlayer
            if (existing != null) {
                if (existing.isPlaying) {
                    existing.pause()
                }
                existing.seekTo(0)
                existing.start()
                return
            }
            val player = MediaPlayer().apply {
                setAudioAttributes(sfxAttributes())
                val afd = appContext.resources.openRawResourceFd(R.raw.spin)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = false
                setVolume(1.0f, 1.0f)
                prepare()
                start()
            }
            spinPlayer = player
        }.onFailure { err ->
            Log.w(TAG, "Unable to play spin SFX: ${err.localizedMessage}")
            runCatching { spinPlayer?.release() }
            spinPlayer = null
        }
    }

    fun stopSpinSound() {
        runCatching {
            val player = spinPlayer ?: return
            if (player.isPlaying) {
                player.pause()
            }
            player.seekTo(0)
        }
    }

    fun releaseAll() {
        runCatching { homePlayer?.stop() }
        runCatching { homePlayer?.release() }
        homePlayer = null

        runCatching { spinPlayer?.stop() }
        runCatching { spinPlayer?.release() }
        spinPlayer = null

        runCatching { sfxPool?.release() }
        sfxPool = null
        openSoundId = 0
        closeSoundId = 0
    }

    companion object {
        private const val TAG = "Spin567Audio"
    }
}
