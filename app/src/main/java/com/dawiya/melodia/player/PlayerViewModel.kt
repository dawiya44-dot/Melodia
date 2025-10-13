package com.dawiya.melodia.player

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.dawiya.melodia.data.remote.ItunesSong
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ─── Player State ─────────────────────────────────────────────────────────────

data class PlayerState(
    val currentSong: ItunesSong? = null,
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val error: String? = null,
    val isLoading: Boolean = false,
    // Queue info
    val queue: List<ItunesSong> = emptyList(),
    val queueIndex: Int = -1
) {
    val hasPrevious: Boolean get() = queueIndex > 0
    val hasNext: Boolean get() = queueIndex >= 0 && queueIndex < queue.size - 1
}

// ─── ViewModel ────────────────────────────────────────────────────────────────

class PlayerViewModel(application: Application) : AndroidViewModel(application) {

    val exoPlayer: ExoPlayer = ExoPlayer.Builder(application).build()

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    init {
        exoPlayer.addListener(object : Player.Listener {

            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        _playerState.update { it.copy(isLoading = true, error = null) }
                    }
                    Player.STATE_READY -> {
                        _playerState.update {
                            it.copy(
                                isLoading = false,
                                durationMs = exoPlayer.duration.coerceAtLeast(0L),
                                error = null
                            )
                        }
                    }
                    Player.STATE_ENDED -> {
                        // Auto-play next song when preview ends
                        val state = _playerState.value
                        if (state.hasNext) {
                            playAtIndex(state.queueIndex + 1)
                        } else {
                            _playerState.update {
                                it.copy(isPlaying = false, currentPositionMs = 0L)
                            }
                            exoPlayer.seekTo(0)
                            exoPlayer.pause()
                        }
                    }
                    Player.STATE_IDLE -> {
                        _playerState.update { it.copy(isLoading = false) }
                    }
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _playerState.update { it.copy(isPlaying = isPlaying) }
            }

            override fun onPlayerError(error: PlaybackException) {
                _playerState.update {
                    it.copy(
                        isPlaying = false,
                        isLoading = false,
                        error = "Gagal memutar audio. Coba lagi."
                    )
                }
            }
        })

        // Poll posisi setiap 500ms untuk progress bar
        viewModelScope.launch {
            while (true) {
                delay(500)
                if (exoPlayer.isPlaying) {
                    _playerState.update {
                        it.copy(
                            currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L),
                            durationMs = exoPlayer.duration.coerceAtLeast(0L)
                        )
                    }
                }
            }
        }
    }

    // ─── Queue Management ───────────────────────────────────────────────────

    /**
     * Set antrean dan langsung putar lagu di index tertentu.
     * Gunakan ini dari HomeScreen, SearchScreen, PlaylistDetailScreen.
     */
    fun setQueueAndPlay(queue: List<ItunesSong>, startIndex: Int = 0) {
        if (queue.isEmpty()) return
        val idx = startIndex.coerceIn(0, queue.size - 1)
        _playerState.update { it.copy(queue = queue, queueIndex = idx) }
        playAtIndex(idx)
    }

    /**
     * Putar satu lagu tanpa mengganti antrean yang sedang aktif.
     * Jika lagu ini tidak ada di antrean, jadikan antrean single-item.
     */
    fun playSong(song: ItunesSong) {
        val currentQueue = _playerState.value.queue
        val existingIdx = currentQueue.indexOfFirst { it.trackId == song.trackId }
        if (existingIdx >= 0) {
            // Lagu ada di antrean — putar dari sana
            _playerState.update { it.copy(queueIndex = existingIdx) }
            playAtIndex(existingIdx)
        } else {
            // Lagu baru, buat antrean single-item
            _playerState.update { it.copy(queue = listOf(song), queueIndex = 0) }
            playAtIndex(0)
        }
    }

    /** Putar lagu di index dalam antrean aktif */
    private fun playAtIndex(index: Int) {
        val queue = _playerState.value.queue
        if (queue.isEmpty() || index !in queue.indices) return

        val song = queue[index]
        _playerState.update { it.copy(queueIndex = index) }

        val url = song.previewUrl
        if (url.isNullOrBlank()) {
            _playerState.update {
                it.copy(
                    currentSong = song,
                    isPlaying = false,
                    isLoading = false,
                    error = "Preview tidak tersedia untuk lagu ini.",
                    currentPositionMs = 0L,
                    durationMs = 0L
                )
            }
            return
        }

        _playerState.update {
            it.copy(
                currentSong = song,
                isPlaying = false,
                isLoading = true,
                error = null,
                currentPositionMs = 0L,
                durationMs = 0L
            )
        }

        exoPlayer.setMediaItem(MediaItem.fromUri(url))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    // ─── Previous / Next ────────────────────────────────────────────────────

    fun playPrevious() {
        val state = _playerState.value
        // Jika sudah lebih dari 3 detik, restart lagu ini
        if (exoPlayer.currentPosition > 3000L) {
            exoPlayer.seekTo(0)
            if (!exoPlayer.isPlaying) exoPlayer.play()
            return
        }
        if (state.hasPrevious) {
            playAtIndex(state.queueIndex - 1)
        }
        // Jika sudah di lagu pertama dan < 3 detik, restart saja
        else {
            exoPlayer.seekTo(0)
            if (!exoPlayer.isPlaying) exoPlayer.play()
        }
    }

    fun playNext() {
        val state = _playerState.value
        if (!state.hasNext) return
        // Cari lagu berikutnya yang punya previewUrl
        val nextIdx = (state.queueIndex + 1 until state.queue.size)
            .firstOrNull { state.queue[it].previewUrl != null }
        if (nextIdx != null) {
            playAtIndex(nextIdx)
        } else {
            _playerState.update { it.copy(error = "Tidak ada lagu berikutnya yang dapat diputar.") }
        }
    }

    // ─── Play / Pause / Seek ────────────────────────────────────────────────

    /** Toggle Play / Pause */
    fun togglePlayPause() {
        if (_playerState.value.error != null) return
        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
    }

    /** Seek ke posisi tertentu (dalam ms) */
    fun seekTo(positionMs: Long) {
        exoPlayer.seekTo(positionMs)
        _playerState.update { it.copy(currentPositionMs = positionMs) }
    }

    override fun onCleared() {
        super.onCleared()
        exoPlayer.release()
    }
}
