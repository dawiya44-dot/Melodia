package com.dawiya.melodia.data

data class Song(
    val id: Int,
    val title: String,
    val artist: String,
    val album: String,
    val duration: String,
    val colorHex: Long  // For placeholder album art background color
)

data class Playlist(
    val id: Int,
    val name: String,
    val description: String,
    val songCount: Int,
    val colorHex: Long
)

data class MusicCategory(
    val id: Int,
    val name: String,
    val colorHex: Long
)
