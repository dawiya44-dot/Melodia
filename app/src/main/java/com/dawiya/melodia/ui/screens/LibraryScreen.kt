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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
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
    val tabs = listOf("Playlist", "Favorit")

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
            .background(MelodiaBackground)
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        LibraryHeader(onCreatePlaylist = { libraryViewModel.showCreatePlaylist() })

        // ── Tab Row ───────────────────────────────────────────────────────────
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MelodiaBackground,
            contentColor = MelodiaPurple
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    selectedContentColor = MelodiaPurple,
                    unselectedContentColor = MelodiaSubtitle,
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
            text = "Koleksimu",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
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
            Icon(imageVector = Icons.Default.Add, contentDescription = "Buat Playlist", modifier = Modifier.size(20.dp))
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

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MelodiaSurfaceVariant,
        title = {
            Text("Buat Playlist Baru", color = Color.White, fontWeight = FontWeight.Bold)
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("Nama playlist…", color = MelodiaSubtitle) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = MelodiaPurple,
                    unfocusedBorderColor = MelodiaGrey,
                    cursorColor = MelodiaPurple
                )
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name) },
                enabled = name.isNotBlank()
            ) {
                Text("Buat", color = MelodiaPurple, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = MelodiaSubtitle)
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
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            LikedSongsCard(favoriteCount = favoriteCount, onClick = onOpenFavorites)
            Spacer(modifier = Modifier.height(8.dp))
            if (playlists.isNotEmpty()) {
                Text(
                    text = "Playlist Saya",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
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
                        Icon(imageVector = Icons.Default.MusicNote, contentDescription = null, tint = MelodiaGrey, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Belum ada playlist", style = MaterialTheme.typography.bodyLarge, color = MelodiaSubtitle)
                        Text("Tap + untuk membuat playlist baru", style = MaterialTheme.typography.bodySmall, color = MelodiaGrey)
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
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(text = "Playlist", style = MaterialTheme.typography.bodySmall, color = MelodiaSubtitle)
        }
        Box {
            IconButton(onClick = { showMenu = true }) {
                Icon(imageVector = Icons.Default.PlaylistAdd, contentDescription = "Opsi", tint = MelodiaSubtitle)
            }
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                containerColor = MelodiaSurfaceVariant
            ) {
                DropdownMenuItem(
                    text = { Text("Hapus Playlist", color = MelodiaError) },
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
            Text("Lagu Favorit", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Text("$favoriteCount lagu", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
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
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Box(
                modifier = Modifier.fillMaxWidth().padding(16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MelodiaSurfaceVariant).padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Favorite, contentDescription = null, tint = MelodiaPurple, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Lagu Favoritmu", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Text("${favorites.size} lagu disukai", style = MaterialTheme.typography.bodySmall, color = MelodiaSubtitle)
                    }
                }
            }
        }
        if (favorites.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(top = 60.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.FavoriteBorder, contentDescription = null, tint = MelodiaGrey, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Belum ada lagu favorit", style = MaterialTheme.typography.bodyLarge, color = MelodiaSubtitle)
                        Text("Tap ♡ pada lagu hasil pencarian", style = MaterialTheme.typography.bodySmall, color = MelodiaGrey)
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
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onPlay() }.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(6.dp)).background(MelodiaSurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (favorite.artworkUrl.isNotBlank()) {
                AsyncImage(
                    model = favorite.artworkUrl,
                    contentDescription = "Album Art",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(imageVector = Icons.Default.MusicNote, contentDescription = null, tint = MelodiaSubtitle, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = favorite.trackName.ifBlank { "Unknown" }, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = favorite.artistName.ifBlank { "Unknown" }, style = MaterialTheme.typography.bodySmall, color = MelodiaSubtitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Toggle Favorite",
                tint = if (isFavorite) MelodiaPurple else MelodiaSubtitle,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
