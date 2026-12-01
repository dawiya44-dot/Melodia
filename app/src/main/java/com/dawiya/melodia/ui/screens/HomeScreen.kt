package com.dawiya.melodia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.dawiya.melodia.R
import com.dawiya.melodia.data.DummyData
import com.dawiya.melodia.data.Playlist
import com.dawiya.melodia.data.remote.ItunesSong
import com.dawiya.melodia.ui.components.*
import com.dawiya.melodia.ui.theme.*
import com.dawiya.melodia.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    homeViewModel: HomeViewModel = viewModel(),
    onSongClick: (ItunesSong) -> Unit = {},
    onPlaylistClick: (Playlist) -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    var selectedChip by remember { mutableStateOf("") }
    selectedChip = stringResource(R.string.chip_all)
    val colors = melodiaColors
    val chips = listOf(
        stringResource(R.string.chip_all),
        stringResource(R.string.chip_music),
        stringResource(R.string.chip_artist)
    )

    val recommendedSongs by homeViewModel.recommendedSongs.collectAsStateWithLifecycle()
    val allSongs by homeViewModel.allSongs.collectAsStateWithLifecycle()
    val isLoading by homeViewModel.isLoading.collectAsStateWithLifecycle()

    val displayedPlaylists = DummyData.playlists
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        item {
            HomeHeader(
                onNotificationClick = onNotificationClick,
                onSettingsClick = onSettingsClick
            )
        }

        // ── Chips ─────────────────────────────────────────────────────────────
        item {
            QuickPlaylistChips(
                chips = chips,
                selectedChip = selectedChip,
                onChipSelected = { selectedChip = it }
            )
        }

        // ── Playlist Untukmu ──────────────────────────────────────────────────
        item {
            SectionHeader(title = stringResource(R.string.home_playlist_for_you), actionLabel = stringResource(R.string.see_all), onActionClick = {})
        }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(displayedPlaylists) { playlist ->
                    PlaylistCard(playlist = playlist, onClick = { onPlaylistClick(it) })
                }
            }
        }

        // ── Rekomendasi Untukmu ───────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.home_recommendations),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurface
                )
                if (!isLoading) {
                    IconButton(
                        onClick = { homeViewModel.loadHomeSongs() },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.refresh),
                            tint = colors.subtitle,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = MelodiaPurple,
                            modifier = Modifier.size(32.dp),
                            strokeWidth = 3.dp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.home_loading),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.subtitle
                        )
                    }
                }
            }
        } else if (recommendedSongs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.home_error_load),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.subtitle,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        } else {
            items(recommendedSongs, key = { it.trackId }) { song ->
                ItunesSongListItem(
                    song = song,
                    onClick = { onSongClick(song) }
                )
            }
        }

        // ── Semua Lagu ─────────────────────────────────────────────────────────
        if (allSongs.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeader(title = stringResource(R.string.home_all_songs), actionLabel = stringResource(R.string.see_all), onActionClick = {})
            }
            items(allSongs, key = { "all_${it.trackId}" }) { song ->
                ItunesSongListItem(
                    song = song,
                    onClick = { onSongClick(song) }
                )
            }
        }
    }
}

// ─── ItunesSongListItem ───────────────────────────────────────────────────────
// Row item untuk menampilkan ItunesSong di HomeScreen (tanpa tombol favorite/playlist)

@Composable
fun ItunesSongListItem(
    song: ItunesSong,
    onClick: () -> Unit
) {
    val colors = melodiaColors
    val unknownText = stringResource(R.string.unknown)
    val unknownArtistText = stringResource(R.string.unknown_artist)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Album art
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            val artUrl = song.artworkUrl100
            if (!artUrl.isNullOrBlank()) {
                AsyncImage(
                    model = artUrl,
                    contentDescription = stringResource(R.string.album_art),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = colors.subtitle,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.trackName ?: unknownText,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.artistName ?: unknownArtistText,
                style = MaterialTheme.typography.bodySmall,
                color = colors.subtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Preview indicator
        if (!song.previewUrl.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(MelodiaPurple)
            )
        }
    }
}

// ─── Header ───────────────────────────────────────────────────────────────────

@Composable
private fun HomeHeader(
    onNotificationClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    val colors = melodiaColors
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MelodiaPurpleDark.copy(alpha = 0.8f),
                        colors.background
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = if (isLandscape) 8.dp else 20.dp)
                .padding(top = if (isLandscape) 4.dp else 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Logo + App Name
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(MelodiaPurple, MelodiaDeepPurple)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "M",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Melodia",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.onBackground
                        )
                    )
                }
                // Action Icons
                Row {
                    IconButton(onClick = onNotificationClick) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = stringResource(R.string.notifications_icon),
                            tint = colors.lightGrey
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings_icon),
                            tint = colors.lightGrey
                        )
                    }
                }
            }
            if (!isLandscape) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.home_greeting),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.lightGrey
                )
                Text(
                    text = stringResource(R.string.home_user),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = colors.onBackground
                    )
                )
            }
        }
    }
}

@Composable
private fun QuickPlaylistChips(
    chips: List<String>,
    selectedChip: String,
    onChipSelected: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chips.forEach { label ->
            MelodiaChip(
                label = label,
                selected = label == selectedChip,
                onClick = { onChipSelected(label) }
            )
        }
    }
}
