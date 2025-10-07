package com.dawiya.melodia.data

object DummyData {

    val songs = listOf(
        Song(1, "Blinding Lights", "The Weeknd", "After Hours", "3:20", 0xFF1A1A2E),
        Song(2, "Shape of You", "Ed Sheeran", "÷ (Divide)", "3:53", 0xFF16213E),
        Song(3, "Stay", "The Kid LAROI & Justin Bieber", "F*CK LOVE 3", "2:21", 0xFF0F3460),
        Song(4, "Levitating", "Dua Lipa", "Future Nostalgia", "3:23", 0xFF533483),
        Song(5, "Montero", "Lil Nas X", "Montero", "2:17", 0xFF2D1B69),
        Song(6, "Good 4 U", "Olivia Rodrigo", "SOUR", "2:58", 0xFF4A0E8F),
        Song(7, "Peaches", "Justin Bieber ft. Daniel Caesar", "Justice", "3:18", 0xFF1B4332),
        Song(8, "Kiss Me More", "Doja Cat ft. SZA", "Planet Her", "3:35", 0xFF6B2D5E),
        Song(9, "Dynamite", "BTS", "Dynamite", "3:19", 0xFF1D3557),
        Song(10, "Save Your Tears", "The Weeknd", "After Hours", "3:35", 0xFF7B2D00),
    )

    val recommendedSongs = songs.take(5)

    val playlists = listOf(
        Playlist(1, "Top Hits 2024", "Lagu-lagu terpopuler tahun ini", 25, 0xFF7B1FA2),
        Playlist(2, "Chill Vibes", "Santai dan nikmati musiknya", 18, 0xFF1565C0),
        Playlist(3, "Workout Mix", "Semangat berolahraga!", 30, 0xFF2E7D32),
        Playlist(4, "Late Night Drive", "Menemanimu malam hari", 22, 0xFF4A148C),
        Playlist(5, "Morning Mood", "Mulai pagi dengan semangat", 15, 0xFFE65100),
        Playlist(6, "K-Pop Hits", "Lagu-lagu K-Pop terbaru", 40, 0xFF880E4F),
    )

    val favoriteSongs = songs.shuffled().take(6)

    val categories = listOf(
        MusicCategory(1, "Pop", 0xFF7B1FA2),
        MusicCategory(2, "Hip-Hop", 0xFF1565C0),
        MusicCategory(3, "Rock", 0xFF4E342E),
        MusicCategory(4, "Electronic", 0xFF00695C),
        MusicCategory(5, "R&B", 0xFF880E4F),
        MusicCategory(6, "Jazz", 0xFF4A148C),
        MusicCategory(7, "K-Pop", 0xFFAD1457),
        MusicCategory(8, "Indie", 0xFF37474F),
        MusicCategory(9, "Classical", 0xFF5D4037),
        MusicCategory(10, "Metal", 0xFF263238),
        MusicCategory(11, "Country", 0xFF6D4C41),
        MusicCategory(12, "Latin", 0xFFBF360C),
    )
}
