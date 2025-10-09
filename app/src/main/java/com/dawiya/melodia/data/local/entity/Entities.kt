package com.dawiya.melodia.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Menyimpan lagu favorit pengguna.
 * trackId dari iTunes digunakan sebagai primary key.
 */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val trackId: Long,
    val trackName: String,
    val artistName: String,
    val collectionName: String,
    val artworkUrl: String,
    val previewUrl: String,
    val addedAt: Long = System.currentTimeMillis()
)

/**
 * Menyimpan metadata playlist buatan pengguna.
 */
@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Cross-reference tabel untuk relasi many-to-many antara Playlist dan Lagu.
 */
@Entity(
    tableName = "playlist_songs",
    primaryKeys = ["playlistId", "trackId"]
)
data class PlaylistSongEntity(
    val playlistId: Long,
    val trackId: Long,
    val trackName: String,
    val artistName: String,
    val collectionName: String,
    val artworkUrl: String,
    val previewUrl: String,
    val addedAt: Long = System.currentTimeMillis()
)
