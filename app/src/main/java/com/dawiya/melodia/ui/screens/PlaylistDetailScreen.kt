package com.dawiya.melodia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.dawiya.melodia.R
import com.dawiya.melodia.data.local.entity.PlaylistEntity
import com.dawiya.melodia.data.local.entity.PlaylistSongEntity
import com.dawiya.melodia.data.remote.ItunesSong
import com.dawiya.melodia.player.PlayerViewModel
import com.dawiya.melodia.ui.theme.*
import com.dawiya.melodia.ui.viewmodel.LibraryViewModel

@Composable
fun PlaylistDetailScreen(
    playlist: PlaylistEntity,
    libraryViewModel: LibraryViewModel,
    playerViewModel: PlayerViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val songs by libraryViewModel.getSongsInPlaylist(playlist.id).collectAsStateWithLifecycle(emptyList())
    val playerState by playerViewModel.playerState.collectAsStateWithLifecycle()
    val colors = melodiaColors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // ── Top Bar ───────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp)
                .padding(top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBackIosNew, contentDescription = stringResource(R.string.back), tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        // ── Playlist Header Card ──────────────────────────────────────────────
        PlaylistHeaderCard(playlist = playlist, songCount = songs.size)

        Spacer(modifier = Modifier.height(8.dp))

        // ── Song List ─────────────────────────────────────────────────────────
        if (songs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.MusicNote, contentDescription = null, tint = colors.grey, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(stringResource(R.string.playlist_empty), style = MaterialTheme.typography.bodyLarge, color = colors.subtitle)
                    Text(stringResource(R.string.playlist_empty_hint), style = MaterialTheme.typography.bodySmall, color = colors.grey)
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                item {
                    Text(
                        text = stringResource(R.string.library_songs_count, songs.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.subtitle,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
                items(songs, key = { it.trackId }) { song ->
                    PlaylistSongItem(
                        song = song,
                        isCurrentlyPlaying = playerState.currentSong?.trackId == song.trackId && playerState.isPlaying,
                        onPlay = {
                            // Build queue from all playlist songs, start from clicked song
                            val queue = songs.map { s ->
                                ItunesSong(
                                    trackId = s.trackId,
                                    trackName = s.trackName,
                                    artistName = s.artistName,
                                    collectionName = s.collectionName,
                                    artworkUrl100 = s.artworkUrl,
                                    previewUrl = s.previewUrl,
                                    trackTimeMillis = null,
                                    primaryGenreName = null,
                                    releaseDate = null
                                )
                            }
                            val idx = songs.indexOfFirst { it.trackId == song.trackId }.coerceAtLeast(0)
                            playerViewModel.setQueueAndPlay(queue, idx)
                        },
                        onRemove = { libraryViewModel.removeSongFromPlaylist(playlist.id, song.trackId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistHeaderCard(playlist: PlaylistEntity, songCount: Int) {
    val colors = melodiaColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(MelodiaPurpleDark, colors.surfaceVariant)))
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(MelodiaPurple, MelodiaDeepPurple))),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = playlist.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = colors.onSurface)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = stringResource(R.string.library_songs_count, songCount), style = MaterialTheme.typography.bodyMedium, color = colors.lightGrey)
        }
    }
}

@Composable
private fun PlaylistSongItem(
    song: PlaylistSongEntity,
    isCurrentlyPlaying: Boolean,
    onPlay: () -> Unit,
    onRemove: () -> Unit
) {
    val colors = melodiaColors
    val unknownStr = stringResource(R.string.unknown)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPlay() }
            .background(if (isCurrentlyPlaying) MelodiaPurple.copy(alpha = 0.08f) else Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(6.dp)).background(colors.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (song.artworkUrl.isNotBlank()) {
                AsyncImage(model = song.artworkUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Icon(imageVector = Icons.Default.MusicNote, contentDescription = null, tint = colors.subtitle, modifier = Modifier.size(24.dp))
            }
            // Playing indicator overlay
            if (isCurrentlyPlaying) {
                Box(modifier = Modifier.fillMaxSize().background(MelodiaPurple.copy(alpha = 0.5f)), contentAlignment = Alignment.Center) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.trackName.ifBlank { unknownStr },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (isCurrentlyPlaying) MelodiaPurpleLight else colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(text = song.artistName.ifBlank { unknownStr }, style = MaterialTheme.typography.bodySmall, color = colors.subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        IconButton(onClick = onRemove) {
            Icon(imageVector = Icons.Default.Delete, contentDescription = stringResource(R.string.playlist_remove_song), tint = colors.grey, modifier = Modifier.size(20.dp))
        }
    }
}
