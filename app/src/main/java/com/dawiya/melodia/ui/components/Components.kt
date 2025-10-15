package com.dawiya.melodia.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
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
import coil.compose.AsyncImage
import com.dawiya.melodia.data.MusicCategory
import com.dawiya.melodia.data.Playlist
import com.dawiya.melodia.data.Song
import com.dawiya.melodia.data.remote.ItunesSong
import com.dawiya.melodia.ui.theme.*

// ─── Album Art Placeholder ───────────────────────────────────────────────────

@Composable
fun AlbumArtPlaceholder(
    colorHex: Long,
    size: Int = 56,
    cornerRadius: Int = 8
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(cornerRadius.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(colorHex),
                        Color(colorHex).copy(alpha = 0.6f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.MusicNote,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.size((size * 0.4f).dp)
        )
    }
}

// ─── Album Art dari URL (Coil) ────────────────────────────────────────────────

@Composable
fun AlbumArtFromUrl(
    url: String?,
    size: Int = 56,
    cornerRadius: Int = 8
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(cornerRadius.dp))
            .background(MelodiaSurfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (!url.isNullOrBlank()) {
            AsyncImage(
                model = url,
                contentDescription = "Album Art",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = null,
                tint = MelodiaSubtitle,
                modifier = Modifier.size((size * 0.4f).dp)
            )
        }
    }
}

// ─── Song List Item (Dummy Data) ─────────────────────────────────────────────

@Composable
fun SongListItem(
    song: Song,
    modifier: Modifier = Modifier,
    showFavoriteButton: Boolean = false,
    isFavorite: Boolean = false,
    onClick: (Song) -> Unit = {},
    onFavoriteToggle: (Song) -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(song) }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumArtPlaceholder(
            colorHex = song.colorHex,
            size = 52,
            cornerRadius = 6
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MelodiaOnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodySmall,
                color = MelodiaSubtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (showFavoriteButton) {
            IconButton(onClick = { onFavoriteToggle(song) }) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                    tint = if (isFavorite) MelodiaPurple else MelodiaSubtitle,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else {
            IconButton(onClick = { }) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "More options",
                    tint = MelodiaSubtitle,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ─── API Song Item (iTunes result) ───────────────────────────────────────────

@Composable
fun ApiSongItem(
    song: ItunesSong,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onClick: () -> Unit = {},
    onToggleFavorite: () -> Unit = {},
    onAddToPlaylist: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumArtFromUrl(
            url = song.artworkUrl100,
            size = 56,
            cornerRadius = 8
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.trackName ?: "Unknown Title",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MelodiaOnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = song.artistName ?: "Unknown Artist",
                style = MaterialTheme.typography.bodySmall,
                color = MelodiaLightGrey,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!song.collectionName.isNullOrBlank()) {
                Text(
                    text = song.collectionName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MelodiaSubtitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        // Tombol Favorite
        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (isFavorite) "Hapus dari favorit" else "Tambah ke favorit",
                tint = if (isFavorite) MelodiaPurple else MelodiaSubtitle,
                modifier = Modifier.size(20.dp)
            )
        }
        // Tombol tambah ke playlist
        IconButton(onClick = onAddToPlaylist) {
            Icon(
                imageVector = Icons.Default.PlaylistAdd,
                contentDescription = "Tambah ke playlist",
                tint = MelodiaSubtitle,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ─── Playlist Card ───────────────────────────────────────────────────────────

@Composable
fun PlaylistCard(
    playlist: Playlist,
    modifier: Modifier = Modifier,
    onClick: (Playlist) -> Unit = {}
) {
    Card(
        modifier = modifier
            .width(160.dp)
            .clickable { onClick(playlist) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MelodiaCardBackground)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(playlist.colorHex),
                                Color(playlist.colorHex).copy(alpha = 0.5f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(40.dp)
                )
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MelodiaOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${playlist.songCount} lagu",
                    style = MaterialTheme.typography.bodySmall,
                    color = MelodiaSubtitle
                )
            }
        }
    }
}

// ─── Category Card ───────────────────────────────────────────────────────────

@Composable
fun CategoryCard(
    category: MusicCategory,
    modifier: Modifier = Modifier,
    onClick: (MusicCategory) -> Unit = {}
) {
    Box(
        modifier = modifier
            .height(80.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(category.colorHex),
                        Color(category.colorHex).copy(alpha = 0.6f)
                    )
                )
            )
            .clickable { onClick(category) },
        contentAlignment = Alignment.BottomStart
    ) {
        Text(
            text = category.name,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.padding(12.dp)
        )
    }
}

// ─── Section Header ──────────────────────────────────────────────────────────

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String = "Lihat Semua",
    onActionClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MelodiaOnSurface
        )
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MelodiaPurpleLight,
            modifier = Modifier.clickable { onActionClick() }
        )
    }
}

// ─── Library Playlist Row ────────────────────────────────────────────────────

@Composable
fun LibraryPlaylistItem(
    playlist: Playlist,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(playlist.colorHex),
                            Color(playlist.colorHex).copy(alpha = 0.6f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MelodiaOnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = playlist.description,
                style = MaterialTheme.typography.bodySmall,
                color = MelodiaSubtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = "More options",
            tint = MelodiaSubtitle,
            modifier = Modifier.size(20.dp)
        )
    }
}

// ─── Chip Tag ────────────────────────────────────────────────────────────────

@Composable
fun MelodiaChip(
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) MelodiaPurple else MelodiaSurfaceVariant)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) Color.White else MelodiaLightGrey
        )
    }
}
