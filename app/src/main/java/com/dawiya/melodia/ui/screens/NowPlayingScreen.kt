package com.dawiya.melodia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.dawiya.melodia.R
import com.dawiya.melodia.player.PlayerState
import com.dawiya.melodia.player.PlayerViewModel
import com.dawiya.melodia.ui.theme.*

@Composable
fun NowPlayingScreen(
    playerViewModel: PlayerViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by playerViewModel.playerState.collectAsStateWithLifecycle()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val colors = melodiaColors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MelodiaPurpleDark.copy(alpha = 0.95f),
                        colors.background.copy(alpha = 0.95f),
                        colors.background
                    )
                )
            )
    ) {
        if (isLandscape) {
            // ── Landscape: album art kiri, info & kontrol kanan ───────────────
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                NowPlayingTopBar(onBack = onBack, modifier = Modifier.padding(horizontal = 8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Album art — lebih kecil di landscape
                    AlbumArtLarge(
                        artworkUrl = state.currentSong?.artworkUrl100,
                        size = 180
                    )
                    Spacer(modifier = Modifier.width(24.dp))
                    // Info + kontrol di sisi kanan, scrollable
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SongInfo(state = state)
                        Spacer(modifier = Modifier.height(12.dp))
                        if (state.error != null) {
                            ErrorBanner(message = state.error!!)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        PlayerProgress(
                            positionMs = state.currentPositionMs,
                            durationMs = state.durationMs,
                            onSeek = { playerViewModel.seekTo(it) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        PlayerControls(
                            isPlaying = state.isPlaying,
                            isLoading = state.isLoading,
                            hasError = state.error != null,
                            hasPrevious = state.hasPrevious,
                            hasNext = state.hasNext,
                            onPlayPause = { playerViewModel.togglePlayPause() },
                            onPrevious = { playerViewModel.playPrevious() },
                            onNext = { playerViewModel.playNext() }
                        )
                        if (state.queue.size > 1) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.now_playing_queue, state.queueIndex + 1, state.queue.size),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.subtitle,
                            )
                        }
                    }
                }
            }
        } else {
            // ── Portrait: layout vertikal ─────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 28.dp)
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                NowPlayingTopBar(onBack = onBack)

                Spacer(modifier = Modifier.weight(0.5f))

                AlbumArtLarge(artworkUrl = state.currentSong?.artworkUrl100)

                Spacer(modifier = Modifier.weight(0.6f))

                SongInfo(state = state)

                Spacer(modifier = Modifier.height(20.dp))

                if (state.error != null) {
                    ErrorBanner(message = state.error!!)
                    Spacer(modifier = Modifier.height(12.dp))
                }

                PlayerProgress(
                    positionMs = state.currentPositionMs,
                    durationMs = state.durationMs,
                    onSeek = { playerViewModel.seekTo(it) }
                )

                Spacer(modifier = Modifier.height(20.dp))

                PlayerControls(
                    isPlaying = state.isPlaying,
                    isLoading = state.isLoading,
                    hasError = state.error != null,
                    hasPrevious = state.hasPrevious,
                    hasNext = state.hasNext,
                    onPlayPause = { playerViewModel.togglePlayPause() },
                    onPrevious = { playerViewModel.playPrevious() },
                    onNext = { playerViewModel.playNext() }
                )

                Spacer(modifier = Modifier.weight(0.3f))

                if (state.queue.size > 1) {
                    Text(
                        text = stringResource(R.string.now_playing_queue, state.queueIndex + 1, state.queue.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.subtitle,
                    )
                }
            }
        }
    }
}

@Composable
private fun NowPlayingTopBar(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val colors = melodiaColors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.Default.ArrowBackIosNew,
                contentDescription = stringResource(R.string.back),
                tint = Color.White
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.now_playing_label),
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = colors.lightGrey
            )
        }
        // Spacer untuk balance
        Spacer(modifier = Modifier.size(48.dp))
    }
}

@Composable
private fun AlbumArtLarge(artworkUrl: String?, size: Int = 300) {
    // Naikkan resolusi: ganti 100x100bb → 600x600bb
    val highResUrl = artworkUrl
        ?.replace("100x100bb", "600x600bb")
        ?.replace("60x60bb", "600x600bb")

    var isLoading by remember(highResUrl) { mutableStateOf(true) }
    var isError by remember(highResUrl) { mutableStateOf(false) }
    val colors = melodiaColors

    Box(
        modifier = Modifier
            .size(size.dp)
            .shadow(elevation = 32.dp, shape = RoundedCornerShape(20.dp), ambientColor = MelodiaPurple.copy(alpha = 0.4f))
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (!highResUrl.isNullOrBlank() && !isError) {
            AsyncImage(
                model = highResUrl,
                contentDescription = stringResource(R.string.album_art),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onLoading = { isLoading = true; isError = false },
                onSuccess = { isLoading = false; isError = false },
                onError = { isLoading = false; isError = true }
            )
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize().background(colors.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MelodiaPurple,
                        modifier = Modifier.size(40.dp),
                        strokeWidth = 3.dp
                    )
                }
            }
        } else {
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = null,
                tint = colors.subtitle,
                modifier = Modifier.size(80.dp)
            )
        }
    }
}

@Composable
private fun SongInfo(state: PlayerState) {
    val colors = melodiaColors
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = state.currentSong?.trackName ?: stringResource(R.string.now_playing_no_song),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = state.currentSong?.artistName ?: "—",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.lightGrey,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!state.currentSong?.collectionName.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = state.currentSong?.collectionName ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = colors.subtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MelodiaError.copy(alpha = 0.15f)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MelodiaError,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun PlayerProgress(
    positionMs: Long,
    durationMs: Long,
    onSeek: (Long) -> Unit
) {
    val progress = if (durationMs > 0) positionMs.toFloat() / durationMs.toFloat() else 0f
    val colors = melodiaColors

    Column(modifier = Modifier.fillMaxWidth()) {
        Slider(
            value = progress,
            onValueChange = { fraction ->
                if (durationMs > 0) onSeek((fraction * durationMs).toLong())
            },
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = MelodiaPurple,
                inactiveTrackColor = colors.grey
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDuration(positionMs),
                style = MaterialTheme.typography.labelSmall,
                color = colors.subtitle
            )
            Text(
                text = formatDuration(durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = colors.subtitle
            )
        }
    }
}

@Composable
private fun PlayerControls(
    isPlaying: Boolean,
    isLoading: Boolean,
    hasError: Boolean,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    val colors = melodiaColors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ── Previous ──────────────────────────────────────────────────────────
        IconButton(
            onClick = onPrevious,
            enabled = hasPrevious || isPlaying, // allow restart even at index 0
            modifier = Modifier.size(56.dp)
        ) {
            Icon(
                imageVector = Icons.Default.SkipPrevious,
                contentDescription = stringResource(R.string.player_previous),
                tint = if (hasPrevious || isPlaying) Color.White else colors.grey,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.width(20.dp))

        // ── Play / Pause ──────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(
                    if (hasError) colors.grey else MelodiaPurple
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(32.dp),
                    strokeWidth = 3.dp
                )
            } else {
                IconButton(
                    onClick = onPlayPause,
                    enabled = !hasError,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) stringResource(R.string.player_pause) else stringResource(R.string.player_play),
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(20.dp))

        // ── Next ──────────────────────────────────────────────────────────────
        IconButton(
            onClick = onNext,
            enabled = hasNext,
            modifier = Modifier.size(56.dp)
        ) {
            Icon(
                imageVector = Icons.Default.SkipNext,
                contentDescription = stringResource(R.string.player_next),
                tint = if (hasNext) Color.White else colors.grey,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

/** Format ms ke mm:ss */
fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
