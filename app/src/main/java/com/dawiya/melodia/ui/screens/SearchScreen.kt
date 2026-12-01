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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dawiya.melodia.R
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
    val colors = melodiaColors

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
        modifier = modifier.fillMaxSize().background(colors.background)
    ) {
        // ── Title ─────────────────────────────────────────────────────────────
        Text(
            text = stringResource(R.string.search_title),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = colors.onSurface,
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 16.dp, top = 8.dp, bottom = 16.dp, end = 16.dp)
        )

        // ── Search Bar ────────────────────────────────────────────────────────
        TextField(
            value = query,
            onValueChange = { viewModel.onQueryChange(it) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            placeholder = { Text(stringResource(R.string.search_placeholder), color = colors.subtitle) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.search_title),
                    tint = if (uiState is SearchUiState.Loading) MelodiaPurple else colors.subtitle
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
                focusedContainerColor = colors.cardBackground,
                unfocusedContainerColor = colors.cardBackground,
                focusedTextColor = colors.onSurface,
                unfocusedTextColor = colors.onSurface,
                cursorColor = MelodiaPurple,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedLeadingIconColor = MelodiaPurple,
                unfocusedLeadingIconColor = colors.subtitle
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
    val colors = melodiaColors

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceVariant,
        title = { Text(stringResource(R.string.search_add_to_playlist), color = colors.onSurface, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    text = "\"${song.trackName ?: stringResource(R.string.song_fallback)}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.subtitle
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
                            Text(playlist.name, color = colors.onSurface, modifier = Modifier.weight(1f))
                        }
                    }
                    HorizontalDivider(color = colors.grey.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (showCreateField) {
                    OutlinedTextField(
                        value = newPlaylistName,
                        onValueChange = { newPlaylistName = it },
                        placeholder = { Text(stringResource(R.string.search_new_playlist_hint), color = colors.subtitle) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = colors.onSurface,
                            unfocusedTextColor = colors.onSurface,
                            focusedBorderColor = MelodiaPurple,
                            unfocusedBorderColor = colors.grey,
                            cursorColor = MelodiaPurple
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = { if (newPlaylistName.isNotBlank()) onCreateAndAdd(newPlaylistName) },
                        enabled = newPlaylistName.isNotBlank()
                    ) {
                        Text(stringResource(R.string.search_create_and_add), color = MelodiaPurple, fontWeight = FontWeight.Bold)
                    }
                } else {
                    TextButton(onClick = { showCreateField = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.search_create_new_playlist), color = MelodiaPurpleLight)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.search_cancel), color = colors.subtitle) }
        }
    )
}

// ─── Loading ──────────────────────────────────────────────────────────────────

@Composable
private fun SearchLoadingView() {
    val colors = melodiaColors
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = MelodiaPurple, modifier = Modifier.size(48.dp), strokeWidth = 3.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(stringResource(R.string.search_loading), style = MaterialTheme.typography.bodyMedium, color = colors.subtitle)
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
    val colors = melodiaColors
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Text(
                text = stringResource(R.string.search_results_count, songs.size),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.onSurface,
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
    val colors = melodiaColors
    Box(modifier = Modifier.fillMaxSize().padding(top = 60.dp), contentAlignment = Alignment.TopCenter) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🎵", style = MaterialTheme.typography.displayMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Text(stringResource(R.string.search_empty_prefix), style = MaterialTheme.typography.bodyLarge, color = colors.subtitle)
            Spacer(modifier = Modifier.height(4.dp))
            Text("\"$query\"", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.onSurface)
            Spacer(modifier = Modifier.height(8.dp))
            Text(stringResource(R.string.search_empty_hint), style = MaterialTheme.typography.bodySmall, color = colors.subtitle)
        }
    }
}

@Composable
private fun SearchErrorView(message: String, onRetry: () -> Unit) {
    val colors = melodiaColors
    Box(modifier = Modifier.fillMaxSize().padding(top = 60.dp), contentAlignment = Alignment.TopCenter) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = Icons.Default.WifiOff, contentDescription = null, tint = colors.grey, modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = colors.subtitle)
            Spacer(modifier = Modifier.height(20.dp))
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = MelodiaPurple)) {
                Text(stringResource(R.string.search_retry), color = Color.White)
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
        item { SectionHeader(title = stringResource(R.string.search_browse_categories), actionLabel = "") }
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
