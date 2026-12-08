package com.example.pulsewave.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pulsewave.data.Song
import com.example.pulsewave.data.SongShelf
import com.example.pulsewave.ui.screens.PulseWaveAuthScreen
import com.example.pulsewave.ui.screens.PulseWaveFavoritesScreen
import com.example.pulsewave.ui.screens.PulseWaveHomeScreen
import com.example.pulsewave.ui.screens.PulseWaveLyricsScreen
import com.example.pulsewave.ui.screens.PulseWavePlayerScreen
import com.example.pulsewave.ui.screens.PulseWaveProfileScreen
import com.example.pulsewave.ui.screens.PulseWaveSearchScreen
import com.example.pulsewave.ui.screens.PulseWaveVideoScreen
import com.example.pulsewave.ui.screens.PulseWaveWelcomeScreen
import kotlinx.coroutines.delay

@Composable
fun PulseWaveAppHost(
    viewModel: PulseWavePlayerViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val authState by authViewModel.uiState.collectAsState()
    val favoriteSongs = viewModel.allFavoriteSongs()

    LaunchedEffect(uiState.fallbackNotice) {
        if (uiState.fallbackNotice != null) {
            delay(4_500L)
            viewModel.dismissFallbackNotice()
        }
    }

    if (authState.isCheckingSession) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF08090F)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "PulseWave",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black
                )
                CircularProgressIndicator(color = Color(0xFF06B6D4))
            }
        }
        return
    }

    if (!authState.isAuthenticated && !authState.isGuest) {
        PulseWaveAuthScreen(
            isLoading = authState.isLoading,
            errorMessage = authState.errorMessage,
            onLoginSubmit = { email, pass -> authViewModel.loginWithEmail(email, pass) },
            onRegisterSubmit = { email, pass, name -> authViewModel.registerWithEmail(email, pass, name) },
            onGoogleRealLogin = { idToken, email, name, picture -> authViewModel.loginWithGoogleReal(idToken, email, name, picture) },
            onGuestClick = { authViewModel.enterAsGuest() }
        )
        return
    }

    PulseWaveAppContent(
        uiState = uiState,
        authState = authState,
        favoriteSongs = favoriteSongs,
        onSelectTab = viewModel::selectTab,
        onCategorySelected = viewModel::selectCategory,
        onPlaylistSelected = { shelf -> viewModel.selectPlaylist(shelf.id, autoPlayFirst = false) },
        onPlaylistPlayClick = { shelf -> viewModel.selectPlaylist(shelf.id, autoPlayFirst = true) },
        onClearPlaylistFilter = viewModel::clearSelectedPlaylist,
        onSearchQueryChange = viewModel::onSearchQueryChanged,
        onSearchMusic = viewModel::searchMusic,
        onSelectSong = { song, openPlayer -> viewModel.selectSong(song, openPlayer) },
        onTogglePlayForSong = viewModel::togglePlayForSong,
        onTogglePlay = viewModel::togglePlay,
        onSeek = viewModel::seekTo,
        onNextTrack = viewModel::nextTrack,
        onPrevTrack = viewModel::prevTrack,
        onToggleShuffle = viewModel::toggleShuffle,
        onToggleRepeatMode = viewModel::toggleRepeatMode,
        onPlayShuffledFavorites = viewModel::playShuffledFavorites,
        onPlayFavoritesList = { songs, index -> viewModel.playFavoritesList(songs, index) },
        onToggleLike = viewModel::toggleLike,
        onDismissFallbackNotice = viewModel::dismissFallbackNotice,
        onOpenPlayer = viewModel::openPlayer,
        onClosePlayer = viewModel::closePlayer,
        onCycleSpeed = viewModel::cyclePlaybackSpeed,
        onSpeedChange = viewModel::setPlaybackSpeed,
        onOpenLyrics = viewModel::openLyrics,
        onCloseLyrics = viewModel::closeLyrics,
        onSeekToMs = viewModel::seekToMs,
        onAdjustLyricOffset = viewModel::adjustLyricOffsetMs,
        onResetLyricOffset = viewModel::resetLyricOffset,
        onSelectTheme = viewModel::selectTheme,
        onUpdateProfile = { name, avatar -> authViewModel.updateProfile(name, avatar) },
        onSignOut = { authViewModel.logout() },
        onSignInClick = { authViewModel.logout() }
    )
}

@Composable
fun PulseWaveAppContent(
    uiState: PulseWaveUiState,
    authState: AuthUiState,
    favoriteSongs: List<Song>,
    onSelectTab: (Int) -> Unit,
    onCategorySelected: (String) -> Unit,
    onPlaylistSelected: (SongShelf) -> Unit,
    onPlaylistPlayClick: (SongShelf) -> Unit,
    onClearPlaylistFilter: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSearchMusic: (String) -> Unit,
    onSelectSong: (Song, Boolean) -> Unit,
    onTogglePlayForSong: (Song) -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Float) -> Unit,
    onNextTrack: () -> Unit,
    onPrevTrack: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeatMode: () -> Unit,
    onPlayShuffledFavorites: () -> Unit,
    onPlayFavoritesList: (List<Song>, Int) -> Unit = { _, _ -> },
    onToggleLike: (String) -> Unit,
    onDismissFallbackNotice: () -> Unit,
    onOpenPlayer: () -> Unit,
    onClosePlayer: () -> Unit,
    onCycleSpeed: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onOpenLyrics: () -> Unit,
    onCloseLyrics: () -> Unit,
    onSeekToMs: (Long) -> Unit,
    onAdjustLyricOffset: (Long) -> Unit,
    onResetLyricOffset: () -> Unit,
    onSelectTheme: (String) -> Unit = {},
    onUpdateProfile: (String, String) -> Unit,
    onSignOut: () -> Unit,
    onSignInClick: () -> Unit
) {
    val activeSong = uiState.currentSong
    val showMiniPlayer = (!uiState.isPlayerOpen) && (activeSong != null)
    val listBottomPadding = if (showMiniPlayer) 196.dp else 96.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF08090F))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (uiState.selectedTab) {
                0 -> {
                    PulseWaveHomeScreen(
                        songs = uiState.songs,
                        shelves = uiState.shelves,
                        selectedCategory = uiState.selectedCategory,
                        selectedPlaylistId = uiState.selectedPlaylistId,
                        isLoadingSongs = uiState.isLoadingSongs,
                        searchQuery = uiState.searchQuery,
                        currentPlayingSongId = activeSong?.id,
                        isAudioPlaying = uiState.isPlaying,
                        isBuffering = uiState.isBuffering,
                        onCategorySelected = onCategorySelected,
                        onPlaylistSelected = onPlaylistSelected,
                        onPlaylistPlayClick = onPlaylistPlayClick,
                        onClearPlaylistFilter = onClearPlaylistFilter,
                        onSearchQueryChange = onSearchQueryChange,
                        onSearchSubmit = onSearchMusic,
                        onSongClick = { song -> onSelectSong(song, true) },
                        onSongPlayToggle = onTogglePlayForSong,
                        onCheckOutMoodClick = {
                            uiState.songs.firstOrNull()?.let { first ->
                                onSelectSong(first, true)
                            }
                        },
                        onNavigateTab = onSelectTab,
                        showBottomNavBar = true,
                        bottomContentPadding = listBottomPadding
                    )
                }

                1 -> {
                    PulseWaveVideoScreen(
                        searchQuery = uiState.searchQuery,
                        songs = uiState.songs,
                        currentPlayingSongId = activeSong?.id,
                        isAudioPlaying = uiState.isPlaying,
                        isBuffering = uiState.isBuffering,
                        onSearchQueryChange = onSearchQueryChange,
                        onSearchSubmit = onSearchMusic,
                        onCategorySelected = onCategorySelected,
                        onSongClick = { song -> onSelectSong(song, true) },
                        onSongPlayToggle = onTogglePlayForSong,
                        onNavigateTab = onSelectTab,
                        showBottomNavBar = true,
                        bottomContentPadding = listBottomPadding
                    )
                }

                2 -> {
                    PulseWaveFavoritesScreen(
                        likedSongs = favoriteSongs,
                        currentPlayingSongId = activeSong?.id,
                        isAudioPlaying = uiState.isPlaying,
                        onSongClick = { song ->
                            val index = favoriteSongs.indexOf(song)
                            onPlayFavoritesList(favoriteSongs, if (index >= 0) index else 0)
                        },
                        onSongPlayToggle = onTogglePlayForSong,
                        onToggleLike = onToggleLike,
                        onPlayAllClick = { onPlayFavoritesList(favoriteSongs, 0) },
                        onShuffleClick = onPlayShuffledFavorites,
                        onNavigateTab = onSelectTab,
                        showBottomNavBar = true,
                        bottomContentPadding = listBottomPadding
                    )
                }

                3 -> {
                    PulseWaveProfileScreen(
                        currentUser = authState.currentUser,
                        isGuest = authState.isGuest,
                        selectedTheme = uiState.selectedTheme,
                        onUpdateProfile = onUpdateProfile,
                        onSignOut = onSignOut,
                        onSignInClick = onSignInClick,
                        onSelectTheme = onSelectTheme,
                        onNavigateTab = onSelectTab,
                        showBottomNavBar = true,
                        bottomContentPadding = listBottomPadding
                    )
                }
            }
        }

        if (showMiniPlayer) {
            activeSong.let { song ->
                PulseWaveMiniPlayerBar(
                    song = song,
                    isPlaying = uiState.isPlaying,
                    isBuffering = uiState.isBuffering,
                    progress = uiState.progress,
                    isLiked = uiState.likedSongIds.contains(song.id),
                    onOpenPlayer = onOpenPlayer,
                    onTogglePlay = onTogglePlay,
                    onNextTrack = onNextTrack,
                    onToggleLike = { onToggleLike(song.id) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 76.dp, start = 12.dp, end = 12.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = uiState.isPlayerOpen &&
                activeSong != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            activeSong?.let { song ->
                PulseWavePlayerScreen(
                    song = song,
                    isPlaying = uiState.isPlaying,
                    isBuffering = uiState.isBuffering,
                    progress = uiState.progress,
                    currentPositionMs = uiState.currentPositionMs,
                    durationMs = uiState.durationMs,
                    isLiked = uiState.likedSongIds.contains(song.id),
                    isShuffleEnabled = uiState.isShuffleEnabled,
                    repeatMode = uiState.repeatMode,
                    playbackSpeed = uiState.playbackSpeed,
                    onBackClick = onClosePlayer,
                    onShareClick = {},
                    onTogglePlay = onTogglePlay,
                    onSeek = onSeek,
                    onPrevClick = onNextTrack,
                    onNextClick = onPrevTrack,
                    onToggleShuffle = onToggleShuffle,
                    onToggleRepeat = onToggleRepeatMode,
                    onToggleLike = { onToggleLike(song.id) },
                    onLyricsClick = onOpenLyrics,
                    onCycleSpeed = onCycleSpeed,
                    onSpeedChange = onSpeedChange
                )
            }
        }

        AnimatedVisibility(
            visible = uiState.isLyricsOpen && activeSong != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            activeSong?.let { song ->
                PulseWaveLyricsScreen(
                    song = song,
                    currentPositionMs = uiState.currentPositionMs,
                    durationMs = uiState.durationMs,
                    isPlaying = uiState.isPlaying,
                    isBuffering = uiState.isBuffering,
                    lyricsLines = uiState.lyricsLines,
                    isSynced = uiState.isSyncedLyrics,
                    plainLyrics = uiState.plainLyrics,
                    isLoadingLyrics = uiState.isLoadingLyrics,
                    onClose = onCloseLyrics,
                    onSeekToMs = onSeekToMs,
                    onTogglePlay = onTogglePlay,
                    onPrevClick = onNextTrack,
                    onNextClick = onPrevTrack,
                    lyricOffsetMs = uiState.lyricOffsetMs,
                    onAdjustLyricOffset = onAdjustLyricOffset,
                    onResetLyricOffset = onResetLyricOffset
                )
            }
        }

        AnimatedVisibility(
            visible = uiState.fallbackNotice != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            val noticeText = uiState.fallbackNotice.orEmpty()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF1E2238).copy(alpha = 0.95f))
                    .border(1.dp, Color(0xFF06B6D4).copy(alpha = 0.40f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = Color(0xFF22D3EE),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = noticeText,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Đóng thông báo",
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onDismissFallbackNotice() }
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "PulseWave App Host")
@Composable
fun PulseWaveAppHostPreview() {
    val initialState = PulseWaveUiState()
    PulseWaveAppHost()
}
