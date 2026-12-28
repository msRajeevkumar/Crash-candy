package com.example.game

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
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

/**
 * Procedural real-time audio engine for Fruity Crash:
 * cheerful looping marimba-style orchard music + juicy synthesized sound effects + haptics.
 */
class SoundManager(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    private var musicTrack: AudioTrack? = null

    @Volatile var sfxEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true
    @Volatile var hapticsEnabled: Boolean = true
    @Volatile private var isAppForeground: Boolean = true

    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Exception) {
        null
    }

    private val sampleRate = 22050

    fun updateSettings(sfx: Boolean, music: Boolean, haptics: Boolean) {
        sfxEnabled = sfx
        musicEnabled = music
        hapticsEnabled = haptics
        if (musicEnabled && isAppForeground) {
            startMusic()
        } else {
            stopMusic()
        }
    }

    fun onForegroundChanged(foreground: Boolean) {
        isAppForeground = foreground
        if (foreground && musicEnabled) startMusic() else stopMusic()
    }

    fun startMusic() {
        if (!musicEnabled || !isAppForeground) return
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            val bpm = 112.0
            val beatSamples = (sampleRate * 60.0 / bpm).toInt()
            // Playful pentatonic sunny orchard loop (C major / G major bright feel)
            val melody = doubleArrayOf(
                523.25, 659.25, 783.99, 659.25,
                880.00, 783.99, 659.25, 587.33,
                523.25, 587.33, 659.25, 783.99,
                698.46, 659.25, 587.33, 0.0,
                659.25, 783.99, 1046.50, 783.99,
                880.00, 698.46, 659.25, 523.25,
                587.33, 698.46, 880.00, 783.99,
                659.25, 587.33, 523.25, 0.0,
            )
            val bass = doubleArrayOf(
                130.81, 130.81, 164.81, 164.81,
                174.61, 174.61, 196.00, 196.00,
                130.81, 130.81, 146.83, 146.83,
                174.61, 196.00, 130.81, 130.81,
            )
            val stepSamples = beatSamples / 2
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(stepSamples * 2)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Exception) {
                return@launch
            }
            musicTrack = track
            try {
                track.play()
                val stepBuffer = ShortArray(stepSamples)
                var step = 0
                while (isActive && musicEnabled && isAppForeground) {
                    val mFreq = melody[step % melody.size]
                    val bFreq = bass[(step / 2) % bass.size]
                    for (i in 0 until stepSamples) {
                        val t = i.toDouble() / sampleRate
                        val mEnv = exp(-t * 8.5)
                        val bEnv = exp(-t * 4.0)
                        val mSample = if (mFreq > 0.0) {
                            (sin(2.0 * PI * mFreq * t) + 0.25 * sin(4.0 * PI * mFreq * t)) * mEnv * 0.08
                        } else 0.0
                        val bSample = sin(2.0 * PI * bFreq * t) * bEnv * 0.045
                        val v = ((mSample + bSample) * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        stepBuffer[i] = v.toShort()
                    }
                    track.write(stepBuffer, 0, stepBuffer.size)
                    step++
                }
            } catch (_: Exception) {
                // Ignore playback teardown errors
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) { }
                if (musicTrack === track) musicTrack = null
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
        try {
            musicTrack?.pause()
            musicTrack?.flush()
            musicTrack?.release()
        } catch (_: Exception) { }
        musicTrack = null
    }

    fun playButtonClick() = playTone(560.0, 740.0, 65, 0.16)

    fun playSwap() = playTone(360.0, 540.0, 75, 0.15)

    fun playInvalidSwap() = playTone(260.0, 175.0, 140, 0.18).also { vibrate(25) }

    fun playMatch(combo: Int) {
        val boost = (combo.coerceIn(1, 7) - 1) * 70.0
        val start = 440.0 + boost
        val end = 660.0 + boost * 1.15
        playTone(start, end, 150, 0.24)
        vibrate(if (combo >= 2) 30L else 18L)
    }

    fun playBlast() {
        playSequence(
            listOf(
                Triple(220.0, 90.0, 140),
                Triple(680.0, 1120.0, 130),
            ),
            volume = 0.28
        )
        vibrate(55)
    }

    fun playColorBomb() {
        playSequence(
            listOf(
                Triple(523.25, 659.25, 70),
                Triple(659.25, 783.99, 70),
                Triple(783.99, 1046.5, 90),
                Triple(1046.5, 1318.5, 150),
            ),
            volume = 0.24
        )
        vibrate(70)
    }

    fun playCoin() = playSequence(
        listOf(Triple(987.77, 1318.5, 70), Triple(1318.5, 1568.0, 110)),
        volume = 0.18
    )

    fun playVictory() = playSequence(
        listOf(
            Triple(523.25, 523.25, 95),
            Triple(659.25, 659.25, 95),
            Triple(783.99, 783.99, 110),
            Triple(1046.5, 1046.5, 260),
        ),
        volume = 0.24
    ).also { vibrate(65) }

    fun playGameOver() = playSequence(
        listOf(
            Triple(392.0, 349.23, 160),
            Triple(329.63, 293.66, 180),
            Triple(261.63, 196.0, 280),
        ),
        volume = 0.2
    ).also { vibrate(45) }

    private fun playTone(startHz: Double, endHz: Double, durationMs: Int, volume: Double) {
        if (!sfxEnabled) return
        scope.launch {
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val frac = i.toDouble() / count
                val freq = startHz + (endHz - startHz) * frac
                val env = (1.0 - frac) * exp(-frac * 2.2)
                phase += 2.0 * PI * freq / sampleRate
                val s = (sin(phase) + 0.2 * sin(phase * 2.0)) * env * volume
                pcm[i] = (s * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            emitPcm(pcm)
        }
    }

    private fun playSequence(notes: List<Triple<Double, Double, Int>>, volume: Double) {
        if (!sfxEnabled) return
        scope.launch {
            val totalSamples = notes.sumOf { (sampleRate * it.third) / 1000 }
            val pcm = ShortArray(totalSamples)
            var cursor = 0
            for ((sHz, eHz, durMs) in notes) {
                val count = (sampleRate * durMs) / 1000
                var phase = 0.0
                for (i in 0 until count) {
                    val frac = i.toDouble() / count
                    val freq = sHz + (eHz - sHz) * frac
                    val env = sin(frac * PI) * 0.8 + (1.0 - frac) * 0.2
                    phase += 2.0 * PI * freq / sampleRate
                    val v = (sin(phase) + 0.18 * sin(phase * 2.0)) * env * volume
                    pcm[cursor + i] = (v * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                cursor += count
            }
            emitPcm(pcm)
        }
    }

    private fun emitPcm(pcm: ShortArray) {
        val bytes = pcm.size * 2
        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bytes.coerceAtLeast(1024))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        } catch (_: Exception) {
            return
        }
        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = (pcm.size * 1000L) / sampleRate + 40L
            Thread.sleep(sleepMs)
        } catch (_: Exception) {
        } finally {
            try {
                track.stop()
                track.release()
            } catch (_: Exception) { }
        }
    }

    private fun vibrate(ms: Long) {
        if (!hapticsEnabled) return
        try {
            val vib = vibrator ?: return
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(ms)
            }
        } catch (_: Exception) { }
    }

    fun release() {
        stopMusic()
        scope.cancel()
    }
}
