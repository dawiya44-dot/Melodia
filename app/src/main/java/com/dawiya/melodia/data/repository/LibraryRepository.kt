package com.dawiya.melodia.data.repository

import com.dawiya.melodia.data.local.dao.FavoriteDao
import com.dawiya.melodia.data.local.dao.PlaylistDao
import com.dawiya.melodia.data.local.dao.PlaylistSongDao
import com.dawiya.melodia.data.local.entity.FavoriteEntity
import com.dawiya.melodia.data.local.entity.PlaylistEntity
import com.dawiya.melodia.data.local.entity.PlaylistSongEntity
import com.dawiya.melodia.data.remote.ItunesSong
import kotlinx.coroutines.flow.Flow

class LibraryRepository(
    private val favoriteDao: FavoriteDao,
    private val playlistDao: PlaylistDao,
    private val playlistSongDao: PlaylistSongDao
) {
    // ── Favorites ─────────────────────────────────────────────────────────────

    fun getAllFavorites(): Flow<List<FavoriteEntity>> = favoriteDao.getAllFavorites()
    fun getAllFavoriteIds(): Flow<List<Long>> = favoriteDao.getAllFavoriteIds()
    fun isFavorite(trackId: Long): Flow<Boolean> = favoriteDao.isFavorite(trackId)
    fun getFavoriteCount(): Flow<Int> = favoriteDao.getFavoriteCount()

    suspend fun toggleFavorite(song: ItunesSong) {
        val entity = FavoriteEntity(
            trackId = song.trackId,
            trackName = song.trackName ?: "",
            artistName = song.artistName ?: "",
            collectionName = song.collectionName ?: "",
            artworkUrl = song.artworkUrl100 ?: "",
            previewUrl = song.previewUrl ?: ""
        )
        // Cek dulu apakah sudah ada (pakai single query)
        // isFavorite adalah Flow; untuk suspend kita gunakan insert/delete logic
        try {
            favoriteDao.addFavorite(entity)
        } catch (e: Exception) {
            favoriteDao.removeFavorite(song.trackId)
        }
    }

    suspend fun addFavorite(song: ItunesSong) {
        favoriteDao.addFavorite(
            FavoriteEntity(
                trackId = song.trackId,
                trackName = song.trackName ?: "",
                artistName = song.artistName ?: "",
                collectionName = song.collectionName ?: "",
                artworkUrl = song.artworkUrl100 ?: "",
                previewUrl = song.previewUrl ?: ""
            )
        )
    }

    suspend fun removeFavorite(trackId: Long) {
        favoriteDao.removeFavorite(trackId)
    }

    // ── Playlists ─────────────────────────────────────────────────────────────

    fun getAllPlaylists(): Flow<List<PlaylistEntity>> = playlistDao.getAllPlaylists()

    suspend fun createPlaylist(name: String): Long =
        playlistDao.insertPlaylist(PlaylistEntity(name = name.trim()))

    suspend fun deletePlaylist(id: Long) {
        playlistSongDao.clearPlaylist(id)
        playlistDao.deletePlaylist(id)
    }

    suspend fun renamePlaylist(id: Long, newName: String) =
        playlistDao.renamePlaylist(id, newName.trim())

    // ── Playlist Songs ────────────────────────────────────────────────────────

    fun getSongsInPlaylist(playlistId: Long): Flow<List<PlaylistSongEntity>> =
        playlistSongDao.getSongsInPlaylist(playlistId)

    fun getSongCountInPlaylist(playlistId: Long): Flow<Int> =
        playlistSongDao.getSongCount(playlistId)

    fun isSongInPlaylist(playlistId: Long, trackId: Long): Flow<Boolean> =
        playlistSongDao.isSongInPlaylist(playlistId, trackId)

    suspend fun addSongToPlaylist(playlistId: Long, song: ItunesSong) {
        playlistSongDao.addSongToPlaylist(
            PlaylistSongEntity(
                playlistId = playlistId,
                trackId = song.trackId,
                trackName = song.trackName ?: "",
                artistName = song.artistName ?: "",
                collectionName = song.collectionName ?: "",
                artworkUrl = song.artworkUrl100 ?: "",
                previewUrl = song.previewUrl ?: ""
            )
        )
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, trackId: Long) =
        playlistSongDao.removeSongFromPlaylist(playlistId, trackId)
}
