package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.exp

internal class TactileAudioEngine(context: Context) {

    private val appContext = context.applicationContext
    private val soundExecutor = Executors.newSingleThreadExecutor()
    private val sampleRate = 22050
    private val primaryPcm = synthesizeClickPcm(startFreq = 520.0, endFreq = 140.0)
    private val standardPcm = synthesizeClickPcm(startFreq = 680.0, endFreq = 160.0)

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            mgr?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun triggerFeedback(
        isPrimaryKey: Boolean,
        soundEnabled: Boolean,
        hapticEnabled: Boolean
    ) {
        if (hapticEnabled) {
            playHaptic(isPrimaryKey)
        }
        if (soundEnabled) {
            playSynthClick(isPrimaryKey)
        }
    }

    private fun playHaptic(isPrimary: Boolean) {
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effect = if (isPrimary) {
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
                } else {
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                }
                v.vibrate(effect)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val ms = if (isPrimary) 18L else 11L
                val amp = if (isPrimary) 170 else 110
                v.vibrate(VibrationEffect.createOneShot(ms, amp))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(if (isPrimary) 16L else 10L)
            }
        }
    }

    private fun playSynthClick(isPrimary: Boolean) {
        val pcm = if (isPrimary) primaryPcm else standardPcm
        soundExecutor.execute {
            runCatching {
                val track = buildStaticTrack(pcm.size * 2)
                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep(42)
                track.stop()
                track.release()
            }
        }
    }

    private fun buildStaticTrack(byteCount: Int): AudioTrack {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(byteCount)
                .build()
        } else {
            @Suppress("DEPRECATION")
            AudioTrack(
                AudioManager.STREAM_SYSTEM,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                byteCount,
                AudioTrack.MODE_STATIC
            )
        }
    }

    private fun synthesizeClickPcm(startFreq: Double, endFreq: Double): ShortArray {
        val durationSec = 0.032
        val numSamples = (sampleRate * durationSec).toInt()
        val buffer = ShortArray(numSamples)
        var phase = 0.0
        for (i in 0 until numSamples) {
            val t = i.toDouble() / numSamples.toDouble()
            val freq = startFreq * Math.pow(endFreq / startFreq, t)
            phase += freq / sampleRate
            val frac = phase - kotlin.math.floor(phase)
            val triangle = 4.0 * abs(frac - 0.5) - 1.0
            val env = exp(-t * 4.5) * 0.22
            buffer[i] = (triangle * env * Short.MAX_VALUE).toInt().toShort()
        }
        return buffer
    }

    fun release() {
        soundExecutor.shutdownNow()
    }
}
