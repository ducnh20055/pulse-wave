package com.example.pulsewave.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

class PulseWaveMusicRepository(
    private val apiService: PulseWaveApiService = PulseWaveRetrofitClient.apiService
) {
    private val searchCache = ConcurrentHashMap<String, List<Song>>()

    @Volatile
    private var hotShelvesCache: List<SongShelf>? = null

    val supportedCategories: List<String> = listOf(
        "All",
        "V-Pop",
        "US-UK",
        "Chill"
    )

    fun getInitialHotSeedShelves(): List<SongShelf> {
        return hotShelvesCache ?: hotHitSeedShelves
    }

    fun filterShelvesByCategory(
        shelves: List<SongShelf>,
        category: String
    ): List<SongShelf> {
        if (category.equals("All", ignoreCase = true) || category.isBlank()) {
            return shelves
        }
        return shelves.filter { it.category.equals(category, ignoreCase = true) }
    }

    fun findShelf(
        shelves: List<SongShelf>,
        shelfId: String?
    ): SongShelf? {
        if (shelfId.isNullOrBlank()) return null
        return shelves.firstOrNull { it.id == shelfId }
    }

    suspend fun getHotHomeData(): List<SongShelf> = withContext(Dispatchers.IO) {
        hotShelvesCache?.let { cached ->
            if (cached.isNotEmpty()) return@withContext cached
        }

        try {
            val response = apiService.getHome()
            val mapped = response.shelves.mapIndexed { index, shelfDto ->
                mapShelfDto(shelfDto, index)
            }.filter { it.songs.isNotEmpty() }

            if (mapped.isNotEmpty()) {
                hotShelvesCache = mapped
                return@withContext mapped
            }
        } catch (_: Exception) {
            // Fallback sang dữ liệu cục bộ nếu backend chưa chạy hoặc mất mạng
        }

        hotHitSeedShelves
    }

    suspend fun searchTracks(query: String): List<Song> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return@withContext getHotHomeData().flatMap { it.songs }
        }

        val cacheKey = trimmed.lowercase()
        searchCache[cacheKey]?.let { cached ->
            if (cached.isNotEmpty()) return@withContext cached
        }

        try {
            val response = apiService.searchTracks(query = trimmed, limit = 15)
            val mapped = response.tracks.map { dto ->
                mapTrackDto(dto, playlistTitle = "Search: $trimmed")
            }
            if (mapped.isNotEmpty()) {
                searchCache[cacheKey] = mapped
                return@withContext mapped
            }
        } catch (_: Exception) {
            // Fallback lọc trên danh sách cục bộ để app không bao giờ crash
        }

        filterLocalFallbackSongs(trimmed)
    }

    suspend fun resolvePlayableSong(song: Song): Song = withContext(Dispatchers.IO) {
        // Step 1: Thử lấy stream qua FastAPI backend (/api/stream)
        try {
            val resolvedVideoId = song.videoId ?: extractYoutubeVideoId(song.videoUrl)
            val streamDto = apiService.resolveStream(
                videoId = resolvedVideoId,
                title = song.title,
                artist = song.artist
            )

            val streamUrl = streamDto.streamUrl?.takeIf { it.isNotBlank() }
            if (streamUrl != null) {
                val finalVideoId = streamDto.videoId ?: resolvedVideoId
                val finalDuration = streamDto.durationMs?.takeIf { it > 0L } ?: song.durationMs
                val finalThumbnail = streamDto.thumbnailUrl?.takeIf { it.isNotBlank() } ?: song.thumbnailUrl
                val finalSourceType = streamDto.sourceType?.takeIf { it.isNotBlank() }
                    ?: SongSourceType.YOUTUBE_FULL

                return@withContext song.copy(
                    videoId = finalVideoId,
                    videoUrl = finalVideoId?.let { "https://www.youtube.com/watch?v=$it" } ?: song.videoUrl,
                    streamUrl = streamUrl,
                    durationMs = finalDuration,
                    thumbnailUrl = finalThumbnail,
                    sourceType = finalSourceType
                )
            }
        } catch (_: Exception) {
            // Backend offline hoặc lỗi kết nối -> chuyển sang fallback trực tiếp client
        }

        // Step 2: Tìm kiếm bản xem trước 30s từ Deezer API trực tiếp tại client
        val deezerFallback = fetchDeezerFallbackStream(song.title, song.artist)
        if (deezerFallback != null) {
            return@withContext song.copy(
                streamUrl = deezerFallback.streamUrl,
                durationMs = deezerFallback.durationMs,
                sourceType = deezerFallback.sourceType
            )
        }

        // Step 3: Dùng audio demo mở nếu không có kết nối Deezer
        val openAudioFallback = getOpenAudioFallbackStream(song.id)
        song.copy(
            streamUrl = openAudioFallback.streamUrl,
            durationMs = openAudioFallback.durationMs,
            sourceType = openAudioFallback.sourceType
        )
    }

    suspend fun fetchLyrics(
        title: String,
        artist: String = "",
        videoId: String? = null,
        durationSec: Long? = null
    ): LyricsResponseDto = withContext(Dispatchers.IO) {
        try {
            apiService.getLyrics(
                title = title,
                artist = artist,
                videoId = videoId,
                durationSec = durationSec
            )
        } catch (_: Exception) {
            LyricsResponseDto(synced = false, lines = emptyList(), plainLyrics = "")
        }
    }

    private data class StreamResolutionResult(
        val streamUrl: String,
        val durationMs: Long,
        val sourceType: String
    )

    private fun fetchDeezerFallbackStream(title: String, artist: String): StreamResolutionResult? {
        return try {
            val query = "$title $artist".trim()
            if (query.isBlank()) return null
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val url = URL("https://api.deezer.com/search?q=$encodedQuery&limit=5")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("Accept", "application/json")
            }
            try {
                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val root = JSONObject(body)
                    val dataArray = root.optJSONArray("data")
                    if (dataArray != null) {
                        for (i in 0 until dataArray.length()) {
                            val item = dataArray.optJSONObject(i) ?: continue
                            val preview = item.optString("preview").takeIf { it.isNotBlank() }
                            if (preview != null) {
                                val httpsPreview = if (preview.startsWith("http://", ignoreCase = true)) {
                                    "https://" + preview.substring(7)
                                } else preview
                                return StreamResolutionResult(
                                    streamUrl = httpsPreview,
                                    durationMs = 30_000L,
                                    sourceType = SongSourceType.DEEZER_FALLBACK
                                )
                            }
                        }
                    }
                }
            } finally {
                connection.disconnect()
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun getOpenAudioFallbackStream(songId: String): StreamResolutionResult {
        val index = (abs(songId.hashCode()) % 16) + 1
        return StreamResolutionResult(
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-$index.mp3",
            durationMs = 180_000L,
            sourceType = SongSourceType.LOCAL_FALLBACK
        )
    }

    suspend fun fetchFavoritesFromBackend(userId: String): List<Song>? = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getFavorites(userId)
            response.favorites.mapIndexed { index, dto ->
                mapFavoriteDto(dto, index)
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun toggleFavoriteOnBackend(userId: String, song: Song): ToggleFavoriteResult? =
        withContext(Dispatchers.IO) {
            try {
                val request = FavoriteToggleRequestDto(
                    userId = userId,
                    trackId = song.id,
                    title = song.title,
                    artist = song.artist,
                    thumbnailUrl = song.thumbnailUrl,
                    videoId = song.videoId ?: extractYoutubeVideoId(song.videoUrl)
                )
                val response = apiService.toggleFavorite(request)
                ToggleFavoriteResult(
                    isLiked = response.isLiked,
                    trackId = response.trackId.ifBlank { song.id },
                    favorites = response.favorites.mapIndexed { index, dto ->
                        mapFavoriteDto(dto, index)
                    }
                )
            } catch (_: Exception) {
                null
            }
        }

    suspend fun loginWithBackend(email: String, password: String): BackendAuthResult =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.login(
                    LoginRequestDto(
                        email = email.trim(),
                        password = password
                    )
                )
                mapAuthResponse(response)
            } catch (httpEx: HttpException) {
                BackendAuthResult.ApiError(
                    parseHttpErrorDetail(httpEx) ?: "Đăng nhập thất bại (HTTP ${httpEx.code()})"
                )
            } catch (_: Exception) {
                BackendAuthResult.NetworkError(
                    "Không kết nối được backend (${PulseWaveRetrofitClient.BASE_URL}). Hãy bật FastAPI server hoặc chọn Continue as Guest."
                )
            }
        }

    suspend fun registerWithBackend(
        fullName: String,
        email: String,
        password: String
    ): BackendAuthResult = withContext(Dispatchers.IO) {
        try {
            val response = apiService.register(
                RegisterRequestDto(
                    email = email.trim(),
                    password = password,
                    fullName = fullName.trim().takeIf { it.isNotEmpty() }
                )
            )
            mapAuthResponse(response)
        } catch (httpEx: HttpException) {
            BackendAuthResult.ApiError(
                parseHttpErrorDetail(httpEx) ?: "Đăng ký thất bại (HTTP ${httpEx.code()})"
            )
        } catch (_: Exception) {
            BackendAuthResult.NetworkError(
                "Không kết nối được backend (${PulseWaveRetrofitClient.BASE_URL}). Hãy bật FastAPI server hoặc chọn Continue as Guest."
            )
        }
    }

    private fun mapAuthResponse(response: AuthResponseDto): BackendAuthResult {
        val userId = response.userId.orEmpty()
        if (userId.isBlank()) {
            return BackendAuthResult.ApiError("Phản hồi xác thực không hợp lệ từ server")
        }
        return BackendAuthResult.Success(
            UserSession(
                userId = userId,
                email = response.email.orEmpty(),
                accessToken = response.accessToken.orEmpty(),
                isAuthenticated = true,
                isDemoMode = response.isDemoMode
            )
        )
    }

    private fun mapShelfDto(dto: ShelfDto, index: Int): SongShelf {
        val id = dto.id.ifBlank { "shelf_$index" }
        val title = dto.title.ifBlank { "Hot Hits" }
        val category = dto.category?.takeIf { it.isNotBlank() } ?: inferCategoryFromTitle(title)
        val songs = dto.tracks.map { trackDto ->
            mapTrackDto(trackDto, playlistTitle = title)
        }
        val coverUrl = songs.firstOrNull { it.thumbnailUrl.isNotBlank() }?.thumbnailUrl
        val accentColor = ACCENT_COLORS[index % ACCENT_COLORS.size]

        return SongShelf(
            id = id,
            title = title,
            subtitle = "$title • Curated via PulseWave Cloud",
            category = category,
            coverUrl = coverUrl,
            accentColor = accentColor,
            songs = songs
        )
    }

    private fun mapTrackDto(dto: TrackDto, playlistTitle: String?): Song {
        val id = dto.id.ifBlank { dto.videoId ?: "track_${dto.hashCode()}" }
        val videoId = dto.videoId?.takeIf { it.isNotBlank() }
        val durationMs = dto.durationMs?.takeIf { it > 0L } ?: 210_000L
        val sourceType = dto.sourceType?.takeIf { it.isNotBlank() } ?: SongSourceType.YOUTUBE_FULL

        return Song(
            id = id,
            title = dto.title.ifBlank { "Untitled Track" },
            artist = dto.artist.ifBlank { "PulseWave Artist" },
            thumbnailUrl = dto.thumbnailUrl.orEmpty(),
            videoId = videoId,
            durationMs = durationMs,
            streamUrl = null,
            sourceType = sourceType,
            album = playlistTitle ?: "PulseWave",
            videoUrl = videoId?.let { "https://www.youtube.com/watch?v=$it" },
            coverColors = coverColorsForSeed(id),
            playlistTitle = playlistTitle
        )
    }

    private fun mapFavoriteDto(dto: FavoriteDto, index: Int): Song {
        val trackId = dto.trackId?.takeIf { it.isNotBlank() }
            ?: dto.id?.takeIf { it.isNotBlank() }
            ?: "fav_$index"
        val videoId = dto.videoId?.takeIf { it.isNotBlank() }

        return Song(
            id = trackId,
            title = dto.title?.takeIf { it.isNotBlank() } ?: "Untitled Track",
            artist = dto.artist?.takeIf { it.isNotBlank() } ?: "PulseWave Artist",
            thumbnailUrl = dto.thumbnailUrl.orEmpty(),
            videoId = videoId,
            durationMs = 210_000L,
            streamUrl = null,
            sourceType = SongSourceType.YOUTUBE_FULL,
            album = "Favorites",
            videoUrl = videoId?.let { "https://www.youtube.com/watch?v=$it" },
            coverColors = coverColorsForSeed(trackId),
            playlistTitle = "Your Favorites"
        )
    }

    private fun filterLocalFallbackSongs(query: String): List<Song> {
        val matches = hotHitSeedSongs.filter { song ->
            song.title.contains(query, ignoreCase = true) ||
                song.artist.contains(query, ignoreCase = true) ||
                song.album.contains(query, ignoreCase = true)
        }
        return matches.ifEmpty { hotHitSeedSongs }
    }

    private fun parseHttpErrorDetail(httpEx: HttpException): String? {
        return try {
            val errorJson = httpEx.response()?.errorBody()?.string().orEmpty()
            if (errorJson.isBlank()) return null
            JSONObject(errorJson).optString("detail").takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractYoutubeVideoId(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val vRegex = Regex("[?&]v=([a-zA-Z0-9_-]{11})")
        return vRegex.find(url)?.groupValues?.getOrNull(1)
    }

    private fun inferCategoryFromTitle(title: String): String {
        val lower = title.lowercase()
        return when {
            "v-pop" in lower || "vpop" in lower -> "V-Pop"
            "us-uk" in lower || "global" in lower -> "US-UK"
            "chill" in lower || "night" in lower -> "Chill"
            else -> "Music"
        }
    }

    private companion object {
        val ACCENT_COLORS = listOf(
            0xFF7C3AEDL,
            0xFF06B6D4L,
            0xFFF43F5EL,
            0xFF10B981L
        )
    }
}
