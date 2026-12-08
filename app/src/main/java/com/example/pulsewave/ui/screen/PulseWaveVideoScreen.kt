package com.example.pulsewave.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.pulsewave.data.Song

@Composable
fun PulseWaveVideoScreen(
    searchQuery: String = "",
    songs: List<Song> = emptyList(),
    currentPlayingSongId: String? = null,
    isAudioPlaying: Boolean = false,
    isBuffering: Boolean = false,
    onSearchQueryChange: (String) -> Unit = {},
    onSearchSubmit: (String) -> Unit = {},
    onCategorySelected: (String) -> Unit = {},
    onSongClick: (Song) -> Unit = {},
    onSongPlayToggle: (Song) -> Unit = {},
    onNavigateTab: (Int) -> Unit = {},
    showBottomNavBar: Boolean = true,
    bottomContentPadding: Dp = 156.dp
) {
    PulseWaveSearchScreen(
        searchQuery = searchQuery,
        songs = songs,
        currentPlayingSongId = currentPlayingSongId,
        isAudioPlaying = isAudioPlaying,
        isBuffering = isBuffering,
        onSearchQueryChange = onSearchQueryChange,
        onSearchSubmit = onSearchSubmit,
        onCategorySelected = onCategorySelected,
        onSongClick = onSongClick,
        onSongPlayToggle = onSongPlayToggle,
        onNavigateTab = onNavigateTab,
        showBottomNavBar = showBottomNavBar,
        bottomContentPadding = bottomContentPadding
    )
}
