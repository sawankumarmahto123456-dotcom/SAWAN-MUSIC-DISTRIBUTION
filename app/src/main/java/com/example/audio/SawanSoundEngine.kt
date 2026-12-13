package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class UiSoundEffect {
    CLICK,
    NAVIGATE,
    UPLOAD_COMPLETE,
    SUCCESS,
    NOTIFICATION,
    ERROR,
    ACHIEVEMENT
}

/**
 * Synthesizes crisp, subtle UI sound effects via Android AudioTrack PCM synthesis
 * without external audio assets or unexpected autoplay.
 */
class SawanSoundEngine {
    @Volatile
    var soundsEnabled: Boolean = true

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun play(effect: UiSoundEffect) {
        if (!soundsEnabled) return
        scope.launch {
            runCatching {
                when (effect) {
                    UiSoundEffect.CLICK -> playTone(freqs = listOf(780.0), durationMs = 28, volume = 0.08f)
                    UiSoundEffect.NAVIGATE -> playTone(freqs = listOf(520.0, 660.0), durationMs = 45, volume = 0.07f)
                    UiSoundEffect.UPLOAD_COMPLETE -> playTone(freqs = listOf(523.25, 659.25, 783.99, 1046.5), durationMs = 95, volume = 0.12f)
                    UiSoundEffect.SUCCESS -> playTone(freqs = listOf(587.33, 880.0), durationMs = 85, volume = 0.11f)
                    UiSoundEffect.NOTIFICATION -> playTone(freqs = listOf(880.0, 1174.66), durationMs = 70, volume = 0.10f)
                    UiSoundEffect.ERROR -> playTone(freqs = listOf(310.0, 230.0), durationMs = 90, volume = 0.11f)
                    UiSoundEffect.ACHIEVEMENT -> playTone(freqs = listOf(523.25, 659.25, 783.99, 1046.5, 1318.5), durationMs = 90, volume = 0.13f)
                }
            }
        }
    }

    private fun playTone(freqs: List<Double>, durationMs: Int, volume: Float) {
        val sampleRate = 22050
        val noteSamples = (sampleRate * durationMs) / 1000
        val totalSamples = noteSamples * freqs.size
        if (totalSamples <= 0) return

        val pcm = ShortArray(totalSamples)
        freqs.forEachIndexed { idx, freq ->
            val offset = idx * noteSamples
            for (i in 0 until noteSamples) {
                val t = i.toDouble() / sampleRate
                val env = exp(-5.0 * i.toDouble() / noteSamples)
                val sample = sin(2.0 * PI * freq * t) * env * volume
                pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(pcm.size * 2)

        val track = AudioTrack.Builder()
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
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        Thread.sleep((durationMs * freqs.size + 40).toLong())
        track.stop()
        track.release()
    }
}
