package com.dawiya.melodia.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dawiya.melodia.data.local.MelodiaDatabase
import com.dawiya.melodia.data.local.entity.FavoriteEntity
import com.dawiya.melodia.data.local.entity.PlaylistEntity
import com.dawiya.melodia.data.local.entity.PlaylistSongEntity
import com.dawiya.melodia.data.remote.ItunesSong
import com.dawiya.melodia.data.repository.LibraryRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class LibraryViewModel(application: Application) : AndroidViewModel(application) {

    private val db = MelodiaDatabase.getInstance(application)
    private val repository = LibraryRepository(
        db.favoriteDao(),
        db.playlistDao(),
        db.playlistSongDao()
    )

    // ── Expose data as StateFlow ──────────────────────────────────────────────

    val favorites: StateFlow<List<FavoriteEntity>> =
        repository.getAllFavorites()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteIds: StateFlow<Set<Long>> =
        repository.getAllFavoriteIds()
            .map { it.toSet() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val playlists: StateFlow<List<PlaylistEntity>> =
        repository.getAllPlaylists()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Dialogs state ─────────────────────────────────────────────────────────

    private val _showCreatePlaylistDialog = MutableStateFlow(false)
    val showCreatePlaylistDialog: StateFlow<Boolean> = _showCreatePlaylistDialog.asStateFlow()

    // ── Favorites ─────────────────────────────────────────────────────────────

    fun addFavorite(song: ItunesSong) = viewModelScope.launch {
        repository.addFavorite(song)
    }

    fun removeFavorite(trackId: Long) = viewModelScope.launch {
        repository.removeFavorite(trackId)
    }

    fun toggleFavorite(song: ItunesSong) = viewModelScope.launch {
        if (song.trackId in favoriteIds.value) {
            repository.removeFavorite(song.trackId)
        } else {
            repository.addFavorite(song)
        }
    }

    fun isFavorite(trackId: Long): Boolean = trackId in favoriteIds.value

    // ── Playlists ─────────────────────────────────────────────────────────────

    fun showCreatePlaylist() { _showCreatePlaylistDialog.value = true }
    fun hideCreatePlaylist() { _showCreatePlaylistDialog.value = false }

    fun createPlaylist(name: String) = viewModelScope.launch {
        if (name.isNotBlank()) {
            repository.createPlaylist(name)
        }
        _showCreatePlaylistDialog.value = false
    }

    fun deletePlaylist(id: Long) = viewModelScope.launch {
        repository.deletePlaylist(id)
    }

    fun renamePlaylist(id: Long, newName: String) = viewModelScope.launch {
        repository.renamePlaylist(id, newName)
    }

    // ── Playlist Songs ────────────────────────────────────────────────────────

    fun getSongsInPlaylist(playlistId: Long): Flow<List<PlaylistSongEntity>> =
        repository.getSongsInPlaylist(playlistId)

    fun getSongCountInPlaylist(playlistId: Long): Flow<Int> =
        repository.getSongCountInPlaylist(playlistId)

    fun addSongToPlaylist(playlistId: Long, song: ItunesSong) = viewModelScope.launch {
        repository.addSongToPlaylist(playlistId, song)
    }

    fun removeSongFromPlaylist(playlistId: Long, trackId: Long) = viewModelScope.launch {
        repository.removeSongFromPlaylist(playlistId, trackId)
    }
}
