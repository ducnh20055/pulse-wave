package com.example.pulsewave.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import com.example.pulsewave.audio.PulseWaveAudioManager
import com.example.pulsewave.data.BackendAuthResult
import com.example.pulsewave.data.PulseWaveMusicRepository
import com.example.pulsewave.data.PulseWaveSessionStore
import com.example.pulsewave.data.LyricLine
import com.example.pulsewave.data.Song
import com.example.pulsewave.data.SongShelf
import com.example.pulsewave.data.UserSession
import com.example.pulsewave.data.hotHitSeedShelves
import com.example.pulsewave.data.hotHitSeedSongs
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ScreenState {
    WELCOME,
    LOGIN,
    REGISTER,
    MAIN_TABS
}

data class PulseWaveUiState(
    val currentScreen: ScreenState = ScreenState.WELCOME,
    val selectedTab: Int = 0,
    val isPlayerOpen: Boolean = false,
    val isAuthenticated: Boolean = false,
    val userEmail: String = "",
    val isLoading: Boolean = false,
    val authError: String? = null,
    val shelves: List<SongShelf> = hotHitSeedShelves,
    val selectedCategory: String = "All",
    val selectedPlaylistId: String? = null,
    val searchQuery: String = "",
    val songs: List<Song> = hotHitSeedSongs,
    val isLoadingSongs: Boolean = false,
    val currentSong: Song? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val progress: Float = 0f,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 210_000L,
    val likedSongIds: Set<String> = setOf(
        "vpop_dung_lam_trai_tim_anh_dau",
        "vpop_mat_ket_noi",
        "usuk_die_with_a_smile",
        "chill_tung_quen"
    ),
    val isShuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val playbackSpeed: Float = 1.0f,
    val fallbackNotice: String? = null,
    val lyricsLines: List<LyricLine> = emptyList(),
    val isSyncedLyrics: Boolean = false,
    val plainLyrics: String = "",
    val isLoadingLyrics: Boolean = false,
    val isLyricsOpen: Boolean = false,
    val lyricOffsetMs: Long = 300L,
    val selectedTheme: String = "Deep Dark"
) {
    val isRepeatEnabled: Boolean
        get() = repeatMode != Player.REPEAT_MODE_OFF
}

@OptIn(FlowPreview::class)
class PulseWavePlayerViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = PulseWaveMusicRepository()
    private val audioManager = PulseWaveAudioManager(application, repository)
    private val sessionStore = PulseWaveSessionStore(application)

    private val _uiState = MutableStateFlow(PulseWaveUiState())
    val uiState: StateFlow<PulseWaveUiState> = _uiState.asStateFlow()

    private val searchInputFlow = MutableStateFlow("")
    private var allHotShelves: List<SongShelf> = repository.getInitialHotSeedShelves()
    private val knownSongsById = linkedMapOf<String, Song>().apply {
        hotHitSeedSongs.forEach { put(it.id, it) }
    }
    private var currentSession: UserSession = sessionStore.loadSession()
    private var searchJob: Job? = null

    init {
        if (currentSession.isAuthenticated) {
            _uiState.update {
                it.copy(
                    currentScreen = ScreenState.MAIN_TABS,
                    isAuthenticated = true,
                    userEmail = currentSession.email
                )
            }
        }
        observeAudioState()
        observeDebouncedSearch()
        loadHotHomeCatalog()
        syncFavoritesFromBackend()
    }

    private fun observeAudioState() {
        viewModelScope.launch {
            audioManager.playbackState.collect { audioState ->
                audioState.currentSong?.let { song ->
                    knownSongsById[song.id] = song
                    fetchLyricsForSong(song)
                }
                _uiState.update { state ->
                    val resolvedSong = audioState.currentSong ?: state.currentSong
                    val resolvedDurationMs = if (audioState.durationMs > 0L) {
                        audioState.durationMs
                    } else {
                        resolvedSong?.durationMs ?: state.durationMs
                    }

                    state.copy(
                        currentSong = resolvedSong,
                        isPlaying = audioState.isPlaying,
                        isBuffering = audioState.isBuffering,
                        progress = audioState.progress,
                        currentPositionMs = audioState.currentPositionMs,
                        durationMs = resolvedDurationMs,
                        isShuffleEnabled = audioState.isShuffleEnabled,
                        repeatMode = audioState.repeatMode,
                        playbackSpeed = audioState.playbackSpeed,
                        fallbackNotice = audioState.fallbackNotice
                    )
                }
            }
        }
    }

    private fun observeDebouncedSearch() {
        viewModelScope.launch {
            searchInputFlow
                .drop(1)
                .debounce(SEARCH_DEBOUNCE_MS)
                .distinctUntilChanged()
                .collectLatest { query ->
                    executeSearch(query)
                }
        }
    }

    private fun loadHotHomeCatalog() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSongs = true) }

            val hotShelves = repository.getHotHomeData()
            allHotShelves = hotShelves
            hotShelves.flatMap { it.songs }.forEach { song ->
                knownSongsById[song.id] = song
            }

            val currentState = _uiState.value
            val filteredShelves = repository.filterShelvesByCategory(
                shelves = hotShelves,
                category = currentState.selectedCategory
            )

            val refreshedSongs = if (currentState.searchQuery.isNotBlank()) {
                currentState.songs
            } else {
                val activeShelf = repository.findShelf(hotShelves, currentState.selectedPlaylistId)
                activeShelf?.songs ?: filteredShelves.flatMap { it.songs }
            }

            val refreshedCurrentSong = currentState.currentSong?.let { current ->
                knownSongsById[current.id] ?: current
            }

            if (refreshedCurrentSong != null && refreshedSongs.isNotEmpty()) {
                audioManager.updateQueueMetadata(refreshedSongs)
                if (!currentState.isPlaying && !currentState.isBuffering && currentState.currentPositionMs == 0L) {
                    val currentIdx = refreshedSongs.indexOfFirst { it.id == refreshedCurrentSong.id }.coerceAtLeast(0)
                    audioManager.playQueue(
                        songs = refreshedSongs,
                        startIndex = currentIdx,
                        autoPlay = false
                    )
                }
            }

            _uiState.update { state ->
                state.copy(
                    shelves = filteredShelves,
                    songs = refreshedSongs,
                    currentSong = refreshedCurrentSong,
                    durationMs = refreshedCurrentSong?.durationMs ?: state.durationMs,
                    isLoadingSongs = false
                )
            }
        }
    }

    private fun syncFavoritesFromBackend() {
        viewModelScope.launch {
            val remoteFavorites = repository.fetchFavoritesFromBackend(currentSession.userId)
            if (remoteFavorites != null) {
                remoteFavorites.forEach { song ->
                    knownSongsById[song.id] = song
                }
                if (remoteFavorites.isNotEmpty() || currentSession.isAuthenticated) {
                    _uiState.update { state ->
                        state.copy(likedSongIds = remoteFavorites.map { it.id }.toSet())
                    }
                }
            }
        }
    }

    fun openLogin() {
        _uiState.update { it.copy(currentScreen = ScreenState.LOGIN, authError = null) }
    }

    fun openRegister() {
        _uiState.update { it.copy(currentScreen = ScreenState.REGISTER, authError = null) }
    }

    fun backToWelcome() {
        _uiState.update { it.copy(currentScreen = ScreenState.WELCOME, authError = null) }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null) }
            when (val result = repository.loginWithBackend(email = email, password = password)) {
                is BackendAuthResult.Success -> {
                    currentSession = result.session
                    sessionStore.saveSession(result.session)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            userEmail = result.session.email,
                            authError = null,
                            currentScreen = ScreenState.MAIN_TABS
                        )
                    }
                    syncFavoritesFromBackend()
                }
                is BackendAuthResult.ApiError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authError = result.message
                        )
                    }
                }
                is BackendAuthResult.NetworkError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authError = result.message
                        )
                    }
                }
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null) }
            when (
                val result = repository.registerWithBackend(
                    fullName = name,
                    email = email,
                    password = password
                )
            ) {
                is BackendAuthResult.Success -> {
                    currentSession = result.session
                    sessionStore.saveSession(result.session)
                    val notice = if (result.session.accessToken.isBlank() && !result.session.isDemoMode) {
                        "Tài khoản đã tạo. Hãy kiểm tra email xác nhận nếu Supabase yêu cầu."
                    } else {
                        null
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            userEmail = result.session.email,
                            authError = null,
                            fallbackNotice = notice,
                            currentScreen = ScreenState.MAIN_TABS
                        )
                    }
                    syncFavoritesFromBackend()
                }
                is BackendAuthResult.ApiError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authError = result.message
                        )
                    }
                }
                is BackendAuthResult.NetworkError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authError = result.message
                        )
                    }
                }
            }
        }
    }

    fun continueAsGuest() {
        currentSession = UserSession(
            userId = PulseWaveSessionStore.GUEST_USER_ID,
            email = "",
            accessToken = "",
            isAuthenticated = false,
            isDemoMode = true
        )
        _uiState.update {
            it.copy(
                isAuthenticated = false,
                userEmail = "",
                authError = null,
                currentScreen = ScreenState.MAIN_TABS
            )
        }
        syncFavoritesFromBackend()
    }

    fun logout() {
        if (_uiState.value.isPlaying) {
            audioManager.togglePlayPause()
        }
        sessionStore.clearSession()
        currentSession = sessionStore.loadSession()
        _uiState.update {
            it.copy(
                isAuthenticated = false,
                userEmail = "",
                isPlayerOpen = false,
                selectedTab = 0,
                authError = null,
                currentScreen = ScreenState.WELCOME
            )
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index.coerceIn(0, 3)) }
    }

    fun selectCategory(category: String) {
        searchJob?.cancel()
        val filteredShelves = repository.filterShelvesByCategory(allHotShelves, category)
        val categorySongs = filteredShelves.flatMap { it.songs }

        _uiState.update { state ->
            state.copy(
                selectedCategory = category,
                selectedPlaylistId = null,
                searchQuery = "",
                shelves = filteredShelves,
                songs = categorySongs,
                isLoadingSongs = false
            )
        }
    }

    fun selectPlaylist(playlistId: String, autoPlayFirst: Boolean = false) {
        val shelf = repository.findShelf(allHotShelves, playlistId) ?: return
        val shelfSongs = shelf.songs

        _uiState.update { state ->
            state.copy(
                selectedPlaylistId = shelf.id,
                searchQuery = "",
                songs = shelfSongs
            )
        }

        if (autoPlayFirst && shelfSongs.isNotEmpty()) {
            audioManager.playQueue(songs = shelfSongs, startIndex = 0, autoPlay = true)
            _uiState.update { state ->
                state.copy(
                    currentSong = shelfSongs.first(),
                    isBuffering = true
                )
            }
        }
    }

    fun clearSelectedPlaylist() {
        val currentCat = _uiState.value.selectedCategory
        val filteredShelves = repository.filterShelvesByCategory(allHotShelves, currentCat)
        _uiState.update { state ->
            state.copy(
                selectedPlaylistId = null,
                searchQuery = "",
                shelves = filteredShelves,
                songs = filteredShelves.flatMap { it.songs }
            )
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, selectedPlaylistId = null) }
        searchInputFlow.value = query
    }

    fun searchMusic(query: String) {
        _uiState.update { it.copy(searchQuery = query, selectedPlaylistId = null) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            executeSearch(query)
        }
    }

    private suspend fun executeSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            val currentCat = _uiState.value.selectedCategory
            val filteredShelves = repository.filterShelvesByCategory(allHotShelves, currentCat)
            _uiState.update { state ->
                state.copy(
                    shelves = filteredShelves,
                    songs = filteredShelves.flatMap { it.songs },
                    isLoadingSongs = false
                )
            }
            return
        }

        _uiState.update { it.copy(isLoadingSongs = true) }
        val results = repository.searchTracks(trimmed)
        results.forEach { song ->
            knownSongsById[song.id] = song
        }

        _uiState.update { state ->
            if (state.searchQuery.trim() != trimmed) {
                state
            } else {
                state.copy(
                    songs = results,
                    isLoadingSongs = false
                )
            }
        }
    }

    fun selectSong(song: Song, openPlayer: Boolean = true) {
        knownSongsById[song.id] = song
        val currentQueue = _uiState.value.songs.ifEmpty { allHotShelves.flatMap { it.songs } }
        val existingIndex = currentQueue.indexOfFirst { it.id == song.id }
        val queueToPlay = if (existingIndex >= 0) currentQueue else listOf(song) + currentQueue
        val startIndex = if (existingIndex >= 0) existingIndex else 0

        audioManager.playQueue(songs = queueToPlay, startIndex = startIndex, autoPlay = true)

        _uiState.update { state ->
            state.copy(
                currentSong = song,
                isBuffering = true,
                isPlayerOpen = openPlayer
            )
        }
    }

    fun togglePlayForSong(song: Song) {
        val activeId = _uiState.value.currentSong?.id
        if (activeId == song.id) {
            togglePlay()
        } else {
            selectSong(song = song, openPlayer = false)
        }
    }

    fun togglePlay() {
        val activeSong = _uiState.value.currentSong ?: _uiState.value.songs.firstOrNull() ?: return
        val audioState = audioManager.playbackState.value
        if (audioState.currentSong?.id != activeSong.id) {
            val queue = _uiState.value.songs.ifEmpty { listOf(activeSong) }
            val index = queue.indexOfFirst { it.id == activeSong.id }.coerceAtLeast(0)
            audioManager.playQueue(songs = queue, startIndex = index, autoPlay = true)
        } else {
            audioManager.togglePlayPause()
        }
    }

    fun seekTo(newProgress: Float) {
        val clamped = newProgress.coerceIn(0f, 1f)
        audioManager.seekToFraction(clamped)
        _uiState.update { state ->
            val targetMs = (state.durationMs.coerceAtLeast(1L) * clamped).toLong()
            state.copy(
                progress = clamped,
                currentPositionMs = targetMs
            )
        }
    }

    fun nextTrack() {
        audioManager.next()
    }

    fun prevTrack() {
        audioManager.previous()
    }

    fun toggleShuffle() {
        val next = !_uiState.value.isShuffleEnabled
        audioManager.setShuffleEnabled(next)
        _uiState.update { it.copy(isShuffleEnabled = next) }
    }

    fun toggleRepeatMode() {
        val nextMode = audioManager.toggleRepeatMode()
        _uiState.update { it.copy(repeatMode = nextMode) }
    }

    fun playFavoritesList(favoriteSongs: List<Song>, startIndex: Int = 0) {
        if (favoriteSongs.isEmpty()) return
        audioManager.setShuffleEnabled(false)
        val validIndex = startIndex.coerceIn(0, favoriteSongs.size - 1)
        audioManager.playQueue(songs = favoriteSongs, startIndex = validIndex, autoPlay = true)
        _uiState.update { state ->
            state.copy(
                songs = favoriteSongs,
                isShuffleEnabled = false,
                currentSong = favoriteSongs[validIndex],
                isBuffering = true,
                isPlayerOpen = true
            )
        }
    }

    fun playShuffledFavorites() {
        val favorites = allFavoriteSongs()
        if (favorites.isEmpty()) return
        if (!_uiState.value.isShuffleEnabled) {
            audioManager.setShuffleEnabled(true)
        }
        val randomStart = favorites.indices.random()
        audioManager.playQueue(songs = favorites, startIndex = randomStart, autoPlay = true)
        _uiState.update { state ->
            state.copy(
                isShuffleEnabled = true,
                currentSong = favorites[randomStart],
                isBuffering = true,
                isPlayerOpen = true
            )
        }
    }

    fun selectTheme(theme: String) {
        _uiState.update { it.copy(selectedTheme = theme) }
    }

    fun setPlaybackSpeed(speed: Float) {
        audioManager.setPlaybackSpeed(speed)
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    private val speedSteps = listOf(0.5f, 0.65f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f)

    fun cyclePlaybackSpeed() {
        val current = _uiState.value.playbackSpeed
        val currentIndex = speedSteps.indexOfFirst { kotlin.math.abs(it - current) < 0.02f }
        val nextIndex = if (currentIndex < 0 || currentIndex >= speedSteps.size - 1) 0 else currentIndex + 1
        setPlaybackSpeed(speedSteps[nextIndex])
    }

    private var lastFetchedLyricsSongId: String? = null

    fun fetchLyricsForSong(song: Song?) {
        if (song == null) {
            lastFetchedLyricsSongId = null
            _uiState.update {
                it.copy(
                    lyricsLines = emptyList(),
                    isSyncedLyrics = false,
                    plainLyrics = "",
                    isLoadingLyrics = false
                )
            }
            return
        }
        if (lastFetchedLyricsSongId == song.id) return
        lastFetchedLyricsSongId = song.id

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLyrics = true) }
            try {
                val dto = repository.fetchLyrics(
                    title = song.title,
                    artist = song.artist,
                    videoId = song.videoId,
                    durationSec = song.durationMs / 1000L
                )
                val parsedLines = if (dto.lines.isNotEmpty()) {
                    dto.lines.map { LyricLine(timeMillis = it.timeMs, text = it.text) }
                } else {
                    listOf(
                        LyricLine(10_000L, "♪ Đang phát: ${song.title} - ${song.artist} ♪"),
                        LyricLine(30_000L, "♪ Thưởng thức âm nhạc chất lượng cao cùng PulseWave ♪"),
                        LyricLine(60_000L, "♪ Âm nhạc kết nối mọi cảm xúc ♪"),
                        LyricLine(90_000L, "♪ Tận hưởng trọn vẹn từng khoảnh khắc ♪")
                    )
                }
                val isSynced = if (dto.lines.isNotEmpty()) dto.synced else true

                _uiState.update {
                    it.copy(
                        lyricsLines = parsedLines,
                        isSyncedLyrics = isSynced,
                        plainLyrics = dto.plainLyrics,
                        isLoadingLyrics = false
                    )
                }
            } catch (_: Exception) {
                val fallbackLines = listOf(
                    LyricLine(10_000L, "♪ Đang phát: ${song.title} - ${song.artist} ♪"),
                    LyricLine(30_000L, "♪ Thưởng thức âm nhạc chất lượng cao cùng PulseWave ♪"),
                    LyricLine(60_000L, "♪ Âm nhạc kết nối mọi cảm xúc ♪"),
                    LyricLine(90_000L, "♪ Tận hưởng trọn vẹn từng khoảnh khắc ♪")
                )
                _uiState.update {
                    it.copy(
                        lyricsLines = fallbackLines,
                        isSyncedLyrics = true,
                        plainLyrics = "",
                        isLoadingLyrics = false
                    )
                }
            }
        }
    }

    fun openLyrics() {
        _uiState.update { it.copy(isLyricsOpen = true) }
        fetchLyricsForSong(_uiState.value.currentSong)
    }

    fun closeLyrics() {
        _uiState.update { it.copy(isLyricsOpen = false) }
    }

    fun toggleLyrics() {
        val next = !_uiState.value.isLyricsOpen
        if (next) openLyrics() else closeLyrics()
    }

    fun adjustLyricOffsetMs(deltaMs: Long) {
        _uiState.update { state ->
            val newOffset = (state.lyricOffsetMs + deltaMs).coerceIn(-3000L, 3000L)
            state.copy(lyricOffsetMs = newOffset)
        }
    }

    fun resetLyricOffset() {
        _uiState.update { it.copy(lyricOffsetMs = 300L) }
    }

    fun seekToMs(positionMs: Long) {
        val duration = _uiState.value.durationMs.coerceAtLeast(1L)
        val fraction = (positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
        seekTo(fraction)
    }

    fun toggleLike(songId: String) {
        _uiState.update { currentState ->
            val updatedLiked = if (currentState.likedSongIds.contains(songId)) {
                currentState.likedSongIds.filter { it != songId }.toSet()
            } else {
                (linkedSetOf(songId) + currentState.likedSongIds)
            }
            currentState.copy(likedSongIds = updatedLiked)
        }

        val targetSong = knownSongsById[songId]
            ?: _uiState.value.songs.firstOrNull { it.id == songId }
            ?: _uiState.value.currentSong?.takeIf { it.id == songId }
            ?: return

        viewModelScope.launch {
            val synced = repository.toggleFavoriteOnBackend(currentSession.userId, targetSong)
            if (synced != null) {
                synced.favorites.forEach { fav ->
                    knownSongsById[fav.id] = fav
                }
                _uiState.update { state ->
                    val remoteIds = synced.favorites.map { it.id }.reversed().toSet()
                    state.copy(likedSongIds = remoteIds)
                }
            }
        }
    }

    fun allFavoriteSongs(): List<Song> {
        val likedIds = _uiState.value.likedSongIds
        val combinedMap = (allHotShelves.flatMap { it.songs } + _uiState.value.songs + knownSongsById.values)
            .associateBy { it.id }
        return likedIds.mapNotNull { id -> combinedMap[id] }
    }

    fun dismissFallbackNotice() {
        audioManager.clearFallbackNotice()
        _uiState.update { it.copy(fallbackNotice = null) }
    }

    fun openPlayer() {
        if (_uiState.value.currentSong != null) {
            _uiState.update { it.copy(isPlayerOpen = true) }
        }
    }

    fun closePlayer() {
        _uiState.update { it.copy(isPlayerOpen = false) }
    }

    override fun onCleared() {
        audioManager.release()
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 450L
    }
}
