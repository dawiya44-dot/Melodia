package com.dawiya.melodia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlaylistAdd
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
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.dawiya.melodia.R
import com.dawiya.melodia.data.local.entity.FavoriteEntity
import com.dawiya.melodia.data.local.entity.PlaylistEntity
import com.dawiya.melodia.data.local.entity.PlaylistSongEntity
import com.dawiya.melodia.data.remote.ItunesSong
import com.dawiya.melodia.player.PlayerViewModel
import com.dawiya.melodia.ui.theme.*
import com.dawiya.melodia.ui.viewmodel.LibraryViewModel

@Composable
fun LibraryScreen(
    modifier: Modifier = Modifier,
    libraryViewModel: LibraryViewModel,
    playerViewModel: PlayerViewModel,
    onOpenPlaylist: (PlaylistEntity) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val colors = melodiaColors
    val tabs = listOf(
        stringResource(R.string.library_tab_playlist),
        stringResource(R.string.library_tab_favorites)
    )

    val favorites by libraryViewModel.favorites.collectAsStateWithLifecycle()
    val favoriteIds by libraryViewModel.favoriteIds.collectAsStateWithLifecycle()
    val playlists by libraryViewModel.playlists.collectAsStateWithLifecycle()
    val showDialog by libraryViewModel.showCreatePlaylistDialog.collectAsStateWithLifecycle()

    // Dialog buat playlist
    if (showDialog) {
        CreatePlaylistDialog(
            onConfirm = { name -> libraryViewModel.createPlaylist(name) },
            onDismiss = { libraryViewModel.hideCreatePlaylist() }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        LibraryHeader(onCreatePlaylist = { libraryViewModel.showCreatePlaylist() })

        // ── Tab Row ───────────────────────────────────────────────────────────
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = colors.background,
            contentColor = MelodiaPurple
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    selectedContentColor = MelodiaPurple,
                    unselectedContentColor = colors.subtitle,
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> PlaylistTab(
                playlists = playlists,
                favoriteCount = favorites.size,
                onOpenPlaylist = onOpenPlaylist,
                onDeletePlaylist = { libraryViewModel.deletePlaylist(it.id) },
                onOpenFavorites = { selectedTab = 1 }
            )
            1 -> FavoritesTab(
                favorites = favorites,
                favoriteIds = favoriteIds,
                onToggleFavorite = { song -> libraryViewModel.removeFavorite(song.trackId) },
                onPlaySong = { song ->
                    // Build queue from all favorites, start at clicked song
                    val queue = favorites.map { f ->
                        ItunesSong(
                            trackId = f.trackId,
                            trackName = f.trackName,
                            artistName = f.artistName,
                            collectionName = f.collectionName,
                            artworkUrl100 = f.artworkUrl,
                            previewUrl = f.previewUrl,
                            trackTimeMillis = null,
                            primaryGenreName = null,
                            releaseDate = null
                        )
                    }
                    val idx = favorites.indexOfFirst { it.trackId == song.trackId }.coerceAtLeast(0)
                    playerViewModel.setQueueAndPlay(queue, idx)
                }
            )
        }
    }
}

// ─── Header ───────────────────────────────────────────────────────────────────

@Composable
private fun LibraryHeader(onCreatePlaylist: () -> Unit) {
    val colors = melodiaColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.library_title),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = colors.onBackground
            )
        )
        FloatingActionButton(
            onClick = onCreatePlaylist,
            modifier = Modifier.size(44.dp),
            shape = CircleShape,
            containerColor = MelodiaPurple,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(0.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(R.string.create_playlist_btn), modifier = Modifier.size(20.dp))
        }
    }
}

// ─── Create Playlist Dialog ───────────────────────────────────────────────────

@Composable
private fun CreatePlaylistDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    val colors = melodiaColors

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceVariant,
        title = {
            Text(stringResource(R.string.library_create_playlist), color = colors.onSurface, fontWeight = FontWeight.Bold)
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text(stringResource(R.string.library_create_playlist_hint), color = colors.subtitle) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.onSurface,
                    unfocusedTextColor = colors.onSurface,
                    focusedBorderColor = MelodiaPurple,
                    unfocusedBorderColor = colors.grey,
                    cursorColor = MelodiaPurple
                )
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name) },
                enabled = name.isNotBlank()
            ) {
                Text(stringResource(R.string.library_create), color = MelodiaPurple, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.search_cancel), color = colors.subtitle)
            }
        }
    )
}

// ─── Playlist Tab ─────────────────────────────────────────────────────────────

@Composable
private fun PlaylistTab(
    playlists: List<PlaylistEntity>,
    favoriteCount: Int,
    onOpenPlaylist: (PlaylistEntity) -> Unit,
    onDeletePlaylist: (PlaylistEntity) -> Unit,
    onOpenFavorites: () -> Unit
) {
    val colors = melodiaColors
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            LikedSongsCard(favoriteCount = favoriteCount, onClick = onOpenFavorites)
            Spacer(modifier = Modifier.height(8.dp))
            if (playlists.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.library_my_playlists),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
        if (playlists.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.MusicNote, contentDescription = null, tint = colors.grey, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(stringResource(R.string.library_empty_playlist), style = MaterialTheme.typography.bodyLarge, color = colors.subtitle)
                        Text(stringResource(R.string.library_empty_playlist_hint), style = MaterialTheme.typography.bodySmall, color = colors.grey)
                    }
                }
            }
        } else {
            items(playlists, key = { it.id }) { playlist ->
                PlaylistLibraryItem(
                    playlist = playlist,
                    onClick = { onOpenPlaylist(playlist) },
                    onDelete = { onDeletePlaylist(playlist) }
                )
            }
        }
    }
}

@Composable
private fun PlaylistLibraryItem(
    playlist: PlaylistEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val colors = melodiaColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(listOf(MelodiaPurpleDark, MelodiaPurple.copy(alpha = 0.5f)))),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.MusicNote, contentDescription = null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(text = stringResource(R.string.library_playlist_label), style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
        }
        Box {
            IconButton(onClick = { showMenu = true }) {
                Icon(imageVector = Icons.Default.PlaylistAdd, contentDescription = stringResource(R.string.more_options), tint = colors.subtitle)
            }
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                containerColor = colors.surfaceVariant
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.library_delete_playlist), color = MelodiaError) },
                    onClick = { showMenu = false; onDelete() }
                )
            }
        }
    }
}

@Composable
private fun LikedSongsCard(favoriteCount: Int, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(listOf(MelodiaPurpleDark, MelodiaPurple.copy(alpha = 0.6f))))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp)).background(MelodiaPurple.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(stringResource(R.string.library_liked_songs), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Text(stringResource(R.string.library_songs_count, favoriteCount), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
        }
    }
}

// ─── Favorites Tab ────────────────────────────────────────────────────────────

@Composable
private fun FavoritesTab(
    favorites: List<FavoriteEntity>,
    favoriteIds: Set<Long>,
    onToggleFavorite: (FavoriteEntity) -> Unit,
    onPlaySong: (FavoriteEntity) -> Unit
) {
    val colors = melodiaColors
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Box(
                modifier = Modifier.fillMaxWidth().padding(16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surfaceVariant).padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Favorite, contentDescription = null, tint = MelodiaPurple, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(stringResource(R.string.library_favorites_title), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.onSurface)
                        Text(stringResource(R.string.library_songs_liked, favorites.size), style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
                    }
                }
            }
        }
        if (favorites.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(top = 60.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.FavoriteBorder, contentDescription = null, tint = colors.grey, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(stringResource(R.string.library_empty_favorites), style = MaterialTheme.typography.bodyLarge, color = colors.subtitle)
                        Text(stringResource(R.string.library_empty_favorites_hint), style = MaterialTheme.typography.bodySmall, color = colors.grey)
                    }
                }
            }
        } else {
            items(favorites, key = { it.trackId }) { fav ->
                FavoriteSongItem(
                    favorite = fav,
                    isFavorite = fav.trackId in favoriteIds,
                    onToggleFavorite = { onToggleFavorite(fav) },
                    onPlay = { onPlaySong(fav) }
                )
            }
        }
    }
}

@Composable
private fun FavoriteSongItem(
    favorite: FavoriteEntity,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onPlay: () -> Unit
) {
    val colors = melodiaColors
    val unknownStr = stringResource(R.string.unknown)
    val albumArtDesc = stringResource(R.string.album_art)
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onPlay() }.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(6.dp)).background(colors.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (favorite.artworkUrl.isNotBlank()) {
                AsyncImage(
                    model = favorite.artworkUrl,
                    contentDescription = albumArtDesc,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(imageVector = Icons.Default.MusicNote, contentDescription = null, tint = colors.subtitle, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = favorite.trackName.ifBlank { unknownStr }, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = favorite.artistName.ifBlank { unknownStr }, style = MaterialTheme.typography.bodySmall, color = colors.subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = stringResource(if (isFavorite) R.string.toggle_favorite_remove else R.string.toggle_favorite_add),
                tint = if (isFavorite) MelodiaPurple else colors.subtitle,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
