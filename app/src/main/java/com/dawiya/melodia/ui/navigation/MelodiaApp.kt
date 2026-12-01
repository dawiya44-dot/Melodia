package com.dawiya.melodia.ui.navigation

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dawiya.melodia.data.Playlist
import com.dawiya.melodia.data.local.entity.PlaylistEntity
import com.dawiya.melodia.player.PlayerViewModel
import com.dawiya.melodia.ui.components.MiniPlayer
import com.dawiya.melodia.ui.screens.DummyPlaylistDetailScreen
import com.dawiya.melodia.ui.screens.HomeScreen
import com.dawiya.melodia.ui.screens.LibraryScreen
import com.dawiya.melodia.ui.screens.NotificationsScreen
import com.dawiya.melodia.ui.screens.NowPlayingScreen
import com.dawiya.melodia.ui.screens.PlaylistDetailScreen
import com.dawiya.melodia.ui.screens.SearchScreen
import com.dawiya.melodia.ui.screens.SettingsScreen
import com.dawiya.melodia.ui.theme.*
import com.dawiya.melodia.ui.viewmodel.LibraryViewModel

@Composable
fun MelodiaApp() {
    var currentDestination by remember {
        mutableStateOf<BottomNavDestination>(BottomNavDestination.Home)
    }
    var showNowPlaying by remember { mutableStateOf(false) }
    var currentPlaylist by remember { mutableStateOf<PlaylistEntity?>(null) }
    var currentDummyPlaylist by remember { mutableStateOf<com.dawiya.melodia.data.Playlist?>(null) }
    var showNotifications by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    val playerViewModel: PlayerViewModel = viewModel()
    val libraryViewModel: LibraryViewModel = viewModel()

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    when {
        showNowPlaying -> {
            NowPlayingScreen(
                playerViewModel = playerViewModel,
                onBack = { showNowPlaying = false }
            )
        }
        showNotifications -> {
            NotificationsScreen(onBack = { showNotifications = false })
        }
        showSettings -> {
            SettingsScreen(onBack = { showSettings = false })
        }
        currentPlaylist != null -> {
            PlaylistDetailScreen(
                playlist = currentPlaylist!!,
                libraryViewModel = libraryViewModel,
                playerViewModel = playerViewModel,
                onBack = { currentPlaylist = null }
            )
        }
        currentDummyPlaylist != null -> {
            DummyPlaylistDetailScreen(
                playlist = currentDummyPlaylist!!,
                playerViewModel = playerViewModel,
                onBack = { currentDummyPlaylist = null }
            )
        }
        else -> {
            if (isLandscape) {
                // ── Landscape: NavigationRail di kiri ─────────────────────────
                Row(modifier = Modifier.fillMaxSize()) {
                    MelodiaNavigationRail(
                        currentDestination = currentDestination,
                        onDestinationChanged = { currentDestination = it }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Box(modifier = Modifier.weight(1f)) {
                            MainContent(
                                currentDestination = currentDestination,
                                playerViewModel = playerViewModel,
                                libraryViewModel = libraryViewModel,
                                showNowPlaying = { showNowPlaying = true },
                                openPlaylist = { currentPlaylist = it },
                                openDummyPlaylist = { currentDummyPlaylist = it },
                                showNotifications = { showNotifications = true },
                                showSettings = { showSettings = true }
                            )
                        }
                        MiniPlayer(
                            playerViewModel = playerViewModel,
                            onExpand = { showNowPlaying = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                // ── Portrait: NavigationBar di bawah ──────────────────────────
                Scaffold(
                    containerColor = MelodiaBackground,
                    bottomBar = {
                        Column {
                            MiniPlayer(
                                playerViewModel = playerViewModel,
                                onExpand = { showNowPlaying = true },
                                modifier = Modifier.fillMaxWidth()
                            )
                            MelodiaBottomNavBar(
                                currentDestination = currentDestination,
                                onDestinationChanged = { currentDestination = it }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        MainContent(
                            currentDestination = currentDestination,
                            playerViewModel = playerViewModel,
                            libraryViewModel = libraryViewModel,
                            showNowPlaying = { showNowPlaying = true },
                            openPlaylist = { currentPlaylist = it },
                            openDummyPlaylist = { currentDummyPlaylist = it },
                            showNotifications = { showNotifications = true },
                            showSettings = { showSettings = true }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MainContent(
    currentDestination: BottomNavDestination,
    playerViewModel: PlayerViewModel,
    libraryViewModel: LibraryViewModel,
    showNowPlaying: () -> Unit,
    openPlaylist: (PlaylistEntity) -> Unit,
    openDummyPlaylist: (Playlist) -> Unit,
    showNotifications: () -> Unit,
    showSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (currentDestination) {
        BottomNavDestination.Home -> HomeScreen(
            modifier = modifier.fillMaxSize(),
            onSongClick = { song ->
                playerViewModel.playSong(song)
                showNowPlaying()
            },
            onPlaylistClick = { playlist -> openDummyPlaylist(playlist) },
            onNotificationClick = showNotifications,
            onSettingsClick = showSettings
        )
        BottomNavDestination.Search -> SearchScreen(
            modifier = modifier.fillMaxSize(),
            playerViewModel = playerViewModel,
            libraryViewModel = libraryViewModel,
            onOpenNowPlaying = showNowPlaying
        )
        BottomNavDestination.Library -> LibraryScreen(
            modifier = modifier.fillMaxSize(),
            libraryViewModel = libraryViewModel,
            playerViewModel = playerViewModel,
            onOpenPlaylist = { playlist -> openPlaylist(playlist) }
        )
    }
}

@Composable
fun MelodiaBottomNavBar(
    currentDestination: BottomNavDestination,
    onDestinationChanged: (BottomNavDestination) -> Unit
) {
    NavigationBar(
        containerColor = MelodiaNavBackground,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        bottomNavItems.forEach { destination ->
            val isSelected = currentDestination == destination
            NavigationBarItem(
                selected = isSelected,
                onClick = { onDestinationChanged(destination) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = destination.label
                    )
                },
                label = {
                    Text(
                        text = destination.label,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = Color.White,
                    unselectedIconColor = MelodiaSubtitle,
                    unselectedTextColor = MelodiaSubtitle,
                    indicatorColor = MelodiaPurple.copy(alpha = 0.3f)
                )
            )
        }
    }
}

@Composable
fun MelodiaNavigationRail(
    currentDestination: BottomNavDestination,
    onDestinationChanged: (BottomNavDestination) -> Unit
) {
    NavigationRail(
        containerColor = MelodiaNavBackground,
        contentColor = MelodiaPurple
    ) {
        bottomNavItems.forEach { destination ->
            val isSelected = currentDestination == destination
            NavigationRailItem(
                selected = isSelected,
                onClick = { onDestinationChanged(destination) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = destination.label
                    )
                },
                label = {
                    Text(
                        text = destination.label,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = Color.White,
                    unselectedIconColor = MelodiaSubtitle,
                    unselectedTextColor = MelodiaSubtitle,
                    indicatorColor = MelodiaPurple.copy(alpha = 0.3f)
                )
            )
        }
    }
}
