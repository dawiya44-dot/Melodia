package com.dawiya.melodia.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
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
                    when (currentDestination) {
                        BottomNavDestination.Home -> HomeScreen(
                            modifier = Modifier.fillMaxSize(),
                            onSongClick = { song ->
                                playerViewModel.playSong(song)
                                showNowPlaying = true
                            },
                            onPlaylistClick = { playlist ->
                                currentDummyPlaylist = playlist
                            },
                            onNotificationClick = { showNotifications = true },
                            onSettingsClick = { showSettings = true }
                        )
                        BottomNavDestination.Search -> SearchScreen(
                            modifier = Modifier.fillMaxSize(),
                            playerViewModel = playerViewModel,
                            libraryViewModel = libraryViewModel,
                            onOpenNowPlaying = { showNowPlaying = true }
                        )
                        BottomNavDestination.Library -> LibraryScreen(
                            modifier = Modifier.fillMaxSize(),
                            libraryViewModel = libraryViewModel,
                            playerViewModel = playerViewModel,
                            onOpenPlaylist = { playlist -> currentPlaylist = playlist }
                        )
                    }
                }
            }
        }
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
