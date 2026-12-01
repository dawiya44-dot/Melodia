package com.dawiya.melodia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dawiya.melodia.R
import com.dawiya.melodia.data.DummyData
import com.dawiya.melodia.data.Playlist
import com.dawiya.melodia.data.Song
import com.dawiya.melodia.data.remote.ItunesSong
import com.dawiya.melodia.player.PlayerViewModel
import com.dawiya.melodia.ui.theme.*

/**
 * Detail halaman untuk playlist dummy dari Home screen.
 * Menampilkan lagu-lagu dummy yang ada di playlist tersebut.
 * Ketika lagu diklik → playerViewModel.playSong dipanggil dengan ItunesSong.
 */
@Composable
fun DummyPlaylistDetailScreen(
    playlist: Playlist,
    playerViewModel: PlayerViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playerState by playerViewModel.playerState.collectAsStateWithLifecycle()
    val colors = melodiaColors

    // Ambil lagu sesuai playlist: rotasi dari DummyData.songs berdasarkan playlist.id
    val songs: List<Song> = remember(playlist.id) {
        val allSongs = DummyData.songs
        // Ambil subset berbeda per playlist agar tiap playlist terasa unik
        val offset = ((playlist.id - 1) * 3) % allSongs.size
        (allSongs + allSongs).subList(offset, offset + playlist.songCount.coerceAtMost(allSongs.size))
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(playlist.colorHex).copy(alpha = 0.9f),
                                colors.background
                            )
                        )
                    )
            ) {
                // Back button
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(top = 8.dp, start = 8.dp)
                        .align(Alignment.TopStart)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBackIosNew,
                        contentDescription = stringResource(R.string.back),
                        tint = Color.White
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    // Playlist cover
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(playlist.colorHex).copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(56.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = playlist.name,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                    Text(
                        text = playlist.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.library_songs_count, songs.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }
        }

        // Info: lagu ini adalah demo tanpa preview
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(8.dp),
                color = colors.surfaceVariant
            ) {
                Text(
                    text = stringResource(R.string.playlist_demo_info),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.subtitle,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Song list
        items(songs) { song ->
            val isCurrentSong = playerState.currentSong?.trackName == song.title
            val isPlaying = isCurrentSong && playerState.isPlaying

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        // Lagu dummy tidak memiliki previewUrl — tampilkan di NowPlaying dengan pesan
                        val itunesSong = ItunesSong(
                            trackId = song.id.toLong(),
                            trackName = song.title,
                            artistName = song.artist,
                            collectionName = song.album,
                            artworkUrl100 = null,
                            previewUrl = null,
                            trackTimeMillis = null,
                            primaryGenreName = null,
                            releaseDate = null
                        )
                        playerViewModel.playSong(itunesSong)
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Playing indicator
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(song.colorHex)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPlaying) {
                        Icon(
                            imageVector = Icons.Default.Pause,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    } else if (isCurrentSong) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = MelodiaPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isCurrentSong) MelodiaPurple else colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.subtitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = song.duration,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.subtitle
                )
            }
        }
    }
}
