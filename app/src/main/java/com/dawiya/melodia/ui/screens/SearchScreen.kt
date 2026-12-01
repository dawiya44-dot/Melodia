package com.dawiya.melodia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dawiya.melodia.data.DummyData
import com.dawiya.melodia.data.local.entity.PlaylistEntity
import com.dawiya.melodia.data.remote.ItunesSong
import com.dawiya.melodia.player.PlayerViewModel
import com.dawiya.melodia.ui.components.ApiSongItem
import com.dawiya.melodia.ui.components.CategoryCard
import com.dawiya.melodia.ui.components.SectionHeader
import com.dawiya.melodia.ui.theme.*
import com.dawiya.melodia.ui.viewmodel.LibraryViewModel
import com.dawiya.melodia.ui.viewmodel.SearchUiState
import com.dawiya.melodia.ui.viewmodel.SearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = viewModel(factory = SearchViewModel.Factory),
    playerViewModel: PlayerViewModel,
    libraryViewModel: LibraryViewModel,
    onOpenNowPlaying: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val favoriteIds by libraryViewModel.favoriteIds.collectAsStateWithLifecycle()
    val playlists by libraryViewModel.playlists.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    // State untuk dialog "Tambah ke Playlist"
    var songToAddToPlaylist by remember { mutableStateOf<ItunesSong?>(null) }
    if (songToAddToPlaylist != null) {
        AddToPlaylistDialog(
            song = songToAddToPlaylist!!,
            playlists = playlists,
            onSelectPlaylist = { playlist ->
                libraryViewModel.addSongToPlaylist(playlist.id, songToAddToPlaylist!!)
                songToAddToPlaylist = null
            },
            onCreateAndAdd = { name ->
                libraryViewModel.createPlaylist(name)
                // Tambahkan ke playlist setelah dibuat (observasi di ViewModel)
                songToAddToPlaylist = null
            },
            onDismiss = { songToAddToPlaylist = null }
        )
    }

    Column(
        modifier = modifier.fillMaxSize().background(MelodiaBackground)
    ) {
        // ── Title ─────────────────────────────────────────────────────────────
        Text(
            text = "Cari",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = Color.White,
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 16.dp, top = 8.dp, bottom = 16.dp, end = 16.dp)
        )

        // ── Search Bar ────────────────────────────────────────────────────────
        TextField(
            value = query,
            onValueChange = { viewModel.onQueryChange(it) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            placeholder = { Text("Ketik nama lagu atau penyanyi…", color = MelodiaSubtitle) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = if (uiState is SearchUiState.Loading) MelodiaPurple else MelodiaSubtitle
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                viewModel.search()
                focusManager.clearFocus()
            }),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MelodiaCardBackground,
                unfocusedContainerColor = MelodiaCardBackground,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = MelodiaPurple,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedLeadingIconColor = MelodiaPurple,
                unfocusedLeadingIconColor = MelodiaSubtitle
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        // ── Content ───────────────────────────────────────────────────────────
        when (val state = uiState) {
            is SearchUiState.Idle    -> BrowseCategoriesView(onCategoryClick = { categoryName ->
                viewModel.onQueryChange(categoryName)
                viewModel.search()
                focusManager.clearFocus()
            })
            is SearchUiState.Loading -> SearchLoadingView()
            is SearchUiState.Success -> SearchResultsView(
                songs = state.songs,
                favoriteIds = favoriteIds,
                onSongClick = { song ->
                    // Set the full search result list as queue, play clicked song
                    playerViewModel.setQueueAndPlay(
                        queue = state.songs,
                        startIndex = state.songs.indexOfFirst { it.trackId == song.trackId }.coerceAtLeast(0)
                    )
                    onOpenNowPlaying()
                },
                onToggleFavorite = { song -> libraryViewModel.toggleFavorite(song) },
                onAddToPlaylist = { song -> songToAddToPlaylist = song }
            )
            is SearchUiState.Empty   -> SearchEmptyView(query = state.query)
            is SearchUiState.Error   -> SearchErrorView(message = state.message, onRetry = { viewModel.search() })
        }
    }
}

// ─── Add to Playlist Dialog ───────────────────────────────────────────────────

@Composable
private fun AddToPlaylistDialog(
    song: ItunesSong,
    playlists: List<PlaylistEntity>,
    onSelectPlaylist: (PlaylistEntity) -> Unit,
    onCreateAndAdd: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newPlaylistName by remember { mutableStateOf("") }
    var showCreateField by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MelodiaSurfaceVariant,
        title = { Text("Tambah ke Playlist", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    text = "\"${song.trackName ?: "Lagu"}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MelodiaSubtitle
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (playlists.isNotEmpty()) {
                    playlists.forEach { playlist ->
                        TextButton(
                            onClick = { onSelectPlaylist(playlist) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.PlaylistAdd, contentDescription = null, tint = MelodiaPurple)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(playlist.name, color = Color.White, modifier = Modifier.weight(1f))
                        }
                    }
                    HorizontalDivider(color = MelodiaGrey.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (showCreateField) {
                    OutlinedTextField(
                        value = newPlaylistName,
                        onValueChange = { newPlaylistName = it },
                        placeholder = { Text("Nama playlist baru…", color = MelodiaSubtitle) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = MelodiaPurple,
                            unfocusedBorderColor = MelodiaGrey,
                            cursorColor = MelodiaPurple
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = { if (newPlaylistName.isNotBlank()) onCreateAndAdd(newPlaylistName) },
                        enabled = newPlaylistName.isNotBlank()
                    ) {
                        Text("Buat & Tambahkan", color = MelodiaPurple, fontWeight = FontWeight.Bold)
                    }
                } else {
                    TextButton(onClick = { showCreateField = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("+ Buat Playlist Baru", color = MelodiaPurpleLight)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = MelodiaSubtitle) }
        }
    )
}

// ─── Loading ──────────────────────────────────────────────────────────────────

@Composable
private fun SearchLoadingView() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = MelodiaPurple, modifier = Modifier.size(48.dp), strokeWidth = 3.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Mencari lagu…", style = MaterialTheme.typography.bodyMedium, color = MelodiaSubtitle)
        }
    }
}

// ─── Hasil Pencarian API ──────────────────────────────────────────────────────

@Composable
private fun SearchResultsView(
    songs: List<ItunesSong>,
    favoriteIds: Set<Long>,
    onSongClick: (ItunesSong) -> Unit,
    onToggleFavorite: (ItunesSong) -> Unit,
    onAddToPlaylist: (ItunesSong) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Text(
                text = "${songs.size} lagu ditemukan",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        items(songs, key = { it.trackId }) { song ->
            ApiSongItem(
                song = song,
                isFavorite = song.trackId in favoriteIds,
                onClick = { onSongClick(song) },
                onToggleFavorite = { onToggleFavorite(song) },
                onAddToPlaylist = { onAddToPlaylist(song) }
            )
        }
    }
}

// ─── Empty / Error / Browse ───────────────────────────────────────────────────

@Composable
private fun SearchEmptyView(query: String) {
    Box(modifier = Modifier.fillMaxSize().padding(top = 60.dp), contentAlignment = Alignment.TopCenter) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🎵", style = MaterialTheme.typography.displayMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Tidak ada hasil untuk", style = MaterialTheme.typography.bodyLarge, color = MelodiaSubtitle)
            Spacer(modifier = Modifier.height(4.dp))
            Text("\"$query\"", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Coba kata kunci lain", style = MaterialTheme.typography.bodySmall, color = MelodiaSubtitle)
        }
    }
}

@Composable
private fun SearchErrorView(message: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().padding(top = 60.dp), contentAlignment = Alignment.TopCenter) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = Icons.Default.WifiOff, contentDescription = null, tint = MelodiaGrey, modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MelodiaSubtitle)
            Spacer(modifier = Modifier.height(20.dp))
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = MelodiaPurple)) {
                Text("Coba Lagi", color = Color.White)
            }
        }
    }
}

@Composable
private fun BrowseCategoriesView(onCategoryClick: (String) -> Unit) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val columns = if (isLandscape) 3 else 2

    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item { SectionHeader(title = "Jelajahi Kategori", actionLabel = "") }
        items(
            DummyData.categories.chunked(columns)
        ) { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { category ->
                    CategoryCard(
                        category = category,
                        modifier = Modifier.weight(1f),
                        onClick = { onCategoryClick(it.name) }
                    )
                }
                // Tambah spacer kalau baris tidak penuh
                repeat(columns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
