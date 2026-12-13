package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

data class PlayableTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val releaseTitle: String,
    val artworkKey: String,
    val audioUri: String,
    val durationSeconds: Int
)

data class PlayerState(
    val queue: List<PlayableTrack> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val positionSeconds: Int = 0,
    val volume: Float = 0.85f,
    val isFullScreenOpen: Boolean = false,
    val statusMessage: String? = null
) {
    val currentTrack: PlayableTrack?
        get() = queue.getOrNull(currentIndex)
}

/**
 * Built-in music player supporting local user-owned audio files via MediaPlayer
 * and clean studio synth previews for demo/placeholder tracks without autoplay.
 */
class SawanAudioPlayer(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var synthJob: Job? = null
    private var tickerJob: Job? = null

    fun playQueue(tracks: List<PlayableTrack>, startIndex: Int = 0) {
        if (tracks.isEmpty()) return
        val safeIdx = startIndex.coerceIn(0, tracks.lastIndex)
        _state.update {
            it.copy(
                queue = tracks,
                currentIndex = safeIdx,
                positionSeconds = 0,
                statusMessage = null
            )
        }
        startPlayback(tracks[safeIdx])
    }

    fun togglePlayPause() {
        val current = _state.value.currentTrack ?: return
        if (_state.value.isPlaying) {
            pause()
        } else {
            if (mediaPlayer != null) {
                mediaPlayer?.start()
                _state.update { it.copy(isPlaying = true) }
                startTicker()
            } else {
                startPlayback(current, resumeFrom = _state.value.positionSeconds)
            }
        }
    }

    fun pause() {
        runCatching { mediaPlayer?.pause() }
        synthJob?.cancel()
        tickerJob?.cancel()
        _state.update { it.copy(isPlaying = false) }
    }

    fun next() {
        val s = _state.value
        if (s.queue.isEmpty()) return
        val nextIdx = (s.currentIndex + 1) % s.queue.size
        _state.update { it.copy(currentIndex = nextIdx, positionSeconds = 0) }
        startPlayback(s.queue[nextIdx])
    }

    fun previous() {
        val s = _state.value
        if (s.queue.isEmpty()) return
        val prevIdx = if (s.currentIndex - 1 < 0) s.queue.lastIndex else s.currentIndex - 1
        _state.update { it.copy(currentIndex = prevIdx, positionSeconds = 0) }
        startPlayback(s.queue[prevIdx])
    }

    fun seekTo(seconds: Int) {
        val track = _state.value.currentTrack ?: return
        val clamped = seconds.coerceIn(0, track.durationSeconds.coerceAtLeast(1))
        runCatching { mediaPlayer?.seekTo(clamped * 1000) }
        _state.update { it.copy(positionSeconds = clamped) }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        runCatching { mediaPlayer?.setVolume(clamped, clamped) }
        _state.update { it.copy(volume = clamped) }
    }

    fun setFullScreenOpen(open: Boolean) {
        _state.update { it.copy(isFullScreenOpen = open) }
    }

    fun stopAndClear() {
        stopInternal()
        _state.value = PlayerState()
    }

    private fun startPlayback(track: PlayableTrack, resumeFrom: Int = 0) {
        stopInternal()
        val uriStr = track.audioUri
        if (uriStr.startsWith("content://") || uriStr.startsWith("file://")) {
            val loaded = runCatching {
                val mp = MediaPlayer()
                mp.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                mp.setDataSource(context, Uri.parse(uriStr))
                mp.prepare()
                val vol = _state.value.volume
                mp.setVolume(vol, vol)
                if (resumeFrom > 0) mp.seekTo(resumeFrom * 1000)
                mp.setOnCompletionListener { next() }
                mp.start()
                mediaPlayer = mp
                true
            }.getOrDefault(false)

            if (loaded) {
                _state.update { it.copy(isPlaying = true, statusMessage = null) }
                startTicker()
                return
            }
        }

        // Studio harmonic preview for demo / metadata-only tracks
        _state.update {
            it.copy(
                isPlaying = true,
                statusMessage = if (uriStr.startsWith("demo")) "Playing studio audio preview" else "Playing local reference preview"
            )
        }
        startSynthPreview(track)
        startTicker()
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive && _state.value.isPlaying) {
                delay(1000L)
                val s = _state.value
                val track = s.currentTrack ?: break
                val mpPos = mediaPlayer?.let { runCatching { it.currentPosition / 1000 }.getOrNull() }
                val nextPos = mpPos ?: (s.positionSeconds + 1)
                if (nextPos >= track.durationSeconds.coerceAtLeast(1)) {
                    next()
                } else {
                    _state.update { it.copy(positionSeconds = nextPos) }
                }
            }
        }
    }

    private fun startSynthPreview(track: PlayableTrack) {
        synthJob?.cancel()
        synthJob = scope.launch(Dispatchers.Default) {
            val sampleRate = 22050
            val chunkSamples = sampleRate / 2
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(chunkSamples * 2)

            val audioTrack = runCatching {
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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            val chords = listOf(
                doubleArrayOf(220.0, 261.63, 329.63),
                doubleArrayOf(174.61, 220.0, 261.63),
                doubleArrayOf(196.0, 246.94, 293.66),
                doubleArrayOf(164.81, 196.0, 246.94)
            )
            val seedShift = ((track.id % 5).toInt()) * 0.05
            runCatching {
                audioTrack.play()
                var step = 0
                val buffer = ShortArray(chunkSamples)
                while (isActive && _state.value.isPlaying) {
                    val chord = chords[step % chords.size]
                    val vol = _state.value.volume * 0.10f
                    for (i in 0 until chunkSamples) {
                        val t = (step * chunkSamples + i).toDouble() / sampleRate
                        val env = 0.5 + 0.5 * sin(2.0 * PI * 1.0 * t)
                        var mixed = 0.0
                        for (f in chord) {
                            mixed += sin(2.0 * PI * (f * (1.0 + seedShift)) * t)
                        }
                        val sample = (mixed / chord.size) * env * vol
                        buffer[i] = (sample * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    audioTrack.write(buffer, 0, buffer.size)
                    step++
                }
            }
            runCatching {
                audioTrack.stop()
                audioTrack.release()
            }
        }
    }

    private fun stopInternal() {
        tickerJob?.cancel()
        synthJob?.cancel()
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun release() {
        stopInternal()
    }
}
