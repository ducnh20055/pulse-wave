package com.example.pulsewave.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulsewave.data.Song
import com.example.pulsewave.data.SongShelf
import com.example.pulsewave.data.formattedDuration
import com.example.pulsewave.data.hotHitSeedShelves
import com.example.pulsewave.data.hotHitSeedSongs
import com.example.pulsewave.ui.CoverArtworkBox
import com.example.pulsewave.ui.PulseWaveFloatingNavBar

@Composable
fun PulseWaveHomeScreen(
    songs: List<Song> = hotHitSeedSongs,
    shelves: List<SongShelf> = hotHitSeedShelves,
    selectedCategory: String = "All",
    selectedPlaylistId: String? = null,
    isLoadingSongs: Boolean = false,
    searchQuery: String = "",
    currentPlayingSongId: String? = null,
    isAudioPlaying: Boolean = false,
    isBuffering: Boolean = false,
    onCategorySelected: (String) -> Unit = {},
    onPlaylistSelected: (SongShelf) -> Unit = {},
    onPlaylistPlayClick: (SongShelf) -> Unit = {},
    onClearPlaylistFilter: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onSearchSubmit: (String) -> Unit = {},
    onSongClick: (Song) -> Unit = {},
    onSongPlayToggle: (Song) -> Unit = onSongClick,
    onCheckOutMoodClick: () -> Unit = {},
    onNavigateTab: (Int) -> Unit = {},
    showBottomNavBar: Boolean = true,
    bottomContentPadding: Dp = 156.dp
) {
    var selectedNavIndex by remember { mutableIntStateOf(0) }

    val electricViolet = Color(0xFF7C3AED)
    val cyanGlow = Color(0xFF06B6D4)
    val coralPink = Color(0xFFF43F5E)

    val topPickSongs = songs.take(4)
    val activePlaylist = shelves.firstOrNull { it.id == selectedPlaylistId }
    val songSectionTitle = when {
        activePlaylist != null -> activePlaylist.title
        selectedCategory != "All" -> "$selectedCategory Hot Hits (20 bài)"
        else -> "Danh sách bài hát nổi bật"
    }

    // In 'All' mode, display up to 4 shelves with max 6 tracks each; when category is selected, display all 20 tracks
    val displayedShelves = if (selectedCategory.equals("All", ignoreCase = true)) {
        shelves.take(4).map { shelf ->
            shelf.copy(songs = shelf.songs.take(6))
        }
    } else {
        emptyList()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF08090F))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            electricViolet.copy(alpha = 0.30f),
                            cyanGlow.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(920f, 150f),
                        radius = 760f
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            cyanGlow.copy(alpha = 0.18f),
                            coralPink.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(160f, 760f),
                        radius = 700f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PulseWave",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.4.sp
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(bottom = bottomContentPadding)
            ) {
                if (topPickSongs.isNotEmpty() && searchQuery.isBlank()) {
                    item(key = "top_picks_section") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Top Picks",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                topPickSongs.chunked(2).forEach { rowSongs ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowSongs.forEach { song ->
                                            val isSelected = currentPlayingSongId == song.id
                                            Row(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(58.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            colors = listOf(
                                                                if (isSelected) cyanGlow.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.09f),
                                                                Color.White.copy(alpha = 0.04f)
                                                            )
                                                        )
                                                    )
                                                    .border(
                                                        width = 1.dp,
                                                        color = if (isSelected) cyanGlow.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.12f),
                                                        shape = RoundedCornerShape(16.dp)
                                                    )
                                                    .clickable { onSongClick(song) }
                                                    .padding(end = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                CoverArtworkBox(
                                                    colors = song.coverColors,
                                                    title = song.title,
                                                    isBannerStyle = false,
                                                    artworkUrl = song.thumbnailUrl.takeIf { it.isNotBlank() },
                                                    modifier = Modifier.size(58.dp)
                                                )

                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text(
                                                        text = song.title,
                                                        color = Color.White,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = song.artist,
                                                        color = Color.White.copy(alpha = 0.65f),
                                                        fontSize = 11.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                        if (rowSongs.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (searchQuery.isBlank() && selectedCategory.equals("All", ignoreCase = true)) {
                    item(key = "for_you_hero") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "For you",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(168.dp)
                                    .shadow(20.dp, RoundedCornerShape(28.dp), spotColor = cyanGlow.copy(alpha = 0.30f))
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFF1E1B4B),
                                                Color(0xFF312E81),
                                                Color(0xFF0E7490),
                                                Color(0xFF22D3EE)
                                            )
                                        )
                                    )
                                    .border(
                                        width = 1.1.dp,
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = 0.28f),
                                                cyanGlow.copy(alpha = 0.45f)
                                            )
                                        ),
                                        shape = RoundedCornerShape(28.dp)
                                    )
                                    .clickable { onCheckOutMoodClick() }
                                    .padding(20.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(0.84f),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "Hot Hits Mix 2026",
                                            color = Color.White,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Bản nhạc full-length chất lượng cao — từ V-Pop thịnh hành đến US-UK đỉnh cao",
                                            color = Color.White.copy(alpha = 0.88f),
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color(0xFF0B0D14).copy(alpha = 0.90f))
                                            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                                            .padding(horizontal = 16.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Phát ngay",
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = cyanGlow,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (displayedShelves.isNotEmpty() && searchQuery.isBlank() && selectedCategory.equals("All", ignoreCase = true)) {
                    item(key = "curated_playlists_shelf") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Hot Hit Playlists",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(displayedShelves, key = { it.id }) { shelf ->
                                    val accent = Color(shelf.accentColor)
                                    val isSelected = selectedPlaylistId == shelf.id
                                    Column(
                                        modifier = Modifier
                                            .width(156.dp)
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(Color.White.copy(alpha = if (isSelected) 0.12f else 0.06f))
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) accent.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.12f),
                                                shape = RoundedCornerShape(22.dp)
                                            )
                                            .clickable {
                                                onCategorySelected(shelf.category)
                                            }
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(136.dp)
                                        ) {
                                            CoverArtworkBox(
                                                colors = listOf(accent, electricViolet, Color(0xFF0F172A)),
                                                title = shelf.title,
                                                isBannerStyle = false,
                                                artworkUrl = shelf.coverUrl,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(RoundedCornerShape(16.dp))
                                            )

                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(8.dp)
                                                    .size(36.dp)
                                                    .shadow(10.dp, CircleShape, spotColor = accent)
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.linearGradient(
                                                            colors = listOf(accent, cyanGlow)
                                                        )
                                                    )
                                                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                                                    .clickable { onPlaylistPlayClick(shelf) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PlayArrow,
                                                    contentDescription = "Phát playlist",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }

                                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(
                                                text = shelf.title,
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Nhấn để xem 20 bài",
                                                color = Color.White.copy(alpha = 0.62f),
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "songs_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = songSectionTitle,
                                color = Color.White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isLoadingSongs) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = cyanGlow,
                                    strokeWidth = 2.dp
                                )
                            }
                        }

                        if (activePlaylist != null || !selectedCategory.equals("All", ignoreCase = true)) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.10f))
                                    .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                                    .clickable { onCategorySelected("All") }
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "Tất cả",
                                    color = cyanGlow,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            Text(
                                text = "${songs.size} bài hát",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                val songsToRender = if (selectedCategory.equals("All", ignoreCase = true) && searchQuery.isBlank()) {
                    songs.take(6)
                } else {
                    songs
                }

                itemsIndexed(songsToRender, key = { index, item -> "${item.id}_$index" }) { _, item ->
                    val isSelectedSong = currentPlayingSongId == item.id
                    val isItemPlaying = isSelectedSong && isAudioPlaying
                    val isItemBuffering = isSelectedSong && isBuffering && !isAudioPlaying

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (isSelectedSong) 0.12f else 0.07f),
                                        Color.White.copy(alpha = 0.03f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelectedSong) cyanGlow.copy(alpha = 0.58f) else Color.White.copy(alpha = 0.10f),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .clickable { onSongClick(item) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CoverArtworkBox(
                            colors = item.coverColors,
                            title = item.title,
                            isBannerStyle = false,
                            artworkUrl = item.thumbnailUrl.takeIf { it.isNotBlank() },
                            modifier = Modifier.size(54.dp)
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.artist} • ${item.formattedDuration()}",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isItemPlaying || isItemBuffering) {
                                        Brush.linearGradient(listOf(electricViolet, cyanGlow))
                                    } else {
                                        Brush.linearGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.12f),
                                                Color.White.copy(alpha = 0.07f)
                                            )
                                        )
                                    }
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                                .clickable { onSongPlayToggle(item) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isItemBuffering) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (isItemPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Phát bài hát",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showBottomNavBar) {
            PulseWaveFloatingNavBar(
                selectedNavIndex = selectedNavIndex,
                onTabSelected = { index ->
                    selectedNavIndex = index
                    onNavigateTab(index)
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "PulseWave Home Screen Preview")
@Composable
fun PulseWaveHomeScreenPreview() {
    PulseWaveHomeScreen()
}
