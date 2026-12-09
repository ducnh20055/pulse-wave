package com.example.pulsewave.data

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class HomeResponseDto(
    @SerializedName("shelves") val shelves: List<ShelfDto> = emptyList(),
    @SerializedName("supabase_connected") val supabaseConnected: Boolean = false
)

data class ShelfDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("title") val title: String = "",
    @SerializedName("category") val category: String? = null,
    @SerializedName("tracks") val tracks: List<TrackDto> = emptyList()
)

data class SearchResponseDto(
    @SerializedName("query") val query: String = "",
    @SerializedName("count") val count: Int = 0,
    @SerializedName("tracks") val tracks: List<TrackDto> = emptyList()
)

data class TrackDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("video_id") val videoId: String? = null,
    @SerializedName("title") val title: String = "",
    @SerializedName("artist") val artist: String = "",
    @SerializedName("duration_ms") val durationMs: Long? = null,
    @SerializedName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerializedName("source_type") val sourceType: String? = null,
    @SerializedName("search_query") val searchQuery: String? = null
)

data class StreamResponseDto(
    @SerializedName("video_id") val videoId: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("artist") val artist: String? = null,
    @SerializedName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerializedName("stream_url") val streamUrl: String? = null,
    @SerializedName("duration_ms") val durationMs: Long? = null,
    @SerializedName("expires_in_seconds") val expiresInSeconds: Long? = null,
    @SerializedName("source_type") val sourceType: String? = null
)

data class LyricLineDto(
    @SerializedName("time_ms") val timeMs: Long = 0L,
    @SerializedName("text") val text: String = ""
)

data class LyricsResponseDto(
    @SerializedName("synced") val synced: Boolean = false,
    @SerializedName("lines") val lines: List<LyricLineDto> = emptyList(),
    @SerializedName("plain_lyrics") val plainLyrics: String = ""
)

data class FavoritesResponseDto(
    @SerializedName("user_id") val userId: String = "",
    @SerializedName("count") val count: Int = 0,
    @SerializedName("favorites") val favorites: List<FavoriteDto> = emptyList()
)

data class FavoriteToggleRequestDto(
    @SerializedName("user_id") val userId: String,
    @SerializedName("track_id") val trackId: String,
    @SerializedName("title") val title: String,
    @SerializedName("artist") val artist: String,
    @SerializedName("thumbnail_url") val thumbnailUrl: String,
    @SerializedName("video_id") val videoId: String? = null
)

data class FavoriteToggleResponseDto(
    @SerializedName("is_liked") val isLiked: Boolean = false,
    @SerializedName("track_id") val trackId: String = "",
    @SerializedName("favorites") val favorites: List<FavoriteDto> = emptyList()
)

data class FavoriteDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("user_id") val userId: String? = null,
    @SerializedName("track_id") val trackId: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("artist") val artist: String? = null,
    @SerializedName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerializedName("video_id") val videoId: String? = null
)

data class LoginRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RegisterRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("full_name") val fullName: String? = null
)

data class AuthResponseDto(
    @SerializedName("user_id") val userId: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("access_token") val accessToken: String? = null,
    @SerializedName("token_type") val tokenType: String? = null,
    @SerializedName("is_demo_mode") val isDemoMode: Boolean = false
)

sealed class BackendAuthResult {
    data class Success(val session: UserSession) : BackendAuthResult()
    data class ApiError(val message: String) : BackendAuthResult()
    data class NetworkError(val message: String) : BackendAuthResult()
}

data class ToggleFavoriteResult(
    val isLiked: Boolean,
    val trackId: String,
    val favorites: List<Song>
)

interface PulseWaveApiService {
    @GET("/api/home")
    suspend fun getHome(): HomeResponseDto

    @GET("/api/search")
    suspend fun searchTracks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 15
    ): SearchResponseDto

    @GET("/api/stream")
    suspend fun resolveStream(
        @Query("video_id") videoId: String?,
        @Query("title") title: String,
        @Query("artist") artist: String
    ): StreamResponseDto

    @GET("/api/lyrics")
    suspend fun getLyrics(
        @Query("title") title: String,
        @Query("artist") artist: String = "",
        @Query("video_id") videoId: String? = null,
        @Query("duration_sec") durationSec: Long? = null
    ): LyricsResponseDto

    @GET("/api/favorites/{userId}")
    suspend fun getFavorites(
        @Path("userId") userId: String
    ): FavoritesResponseDto

    @POST("/api/favorites/toggle")
    suspend fun toggleFavorite(
        @Body body: FavoriteToggleRequestDto
    ): FavoriteToggleResponseDto

    @POST("/api/auth/login")
    suspend fun login(
        @Body body: LoginRequestDto
    ): AuthResponseDto

    @POST("/api/auth/register")
    suspend fun register(
        @Body body: RegisterRequestDto
    ): AuthResponseDto
}

object PulseWaveRetrofitClient {
    private val rawBaseUrl: String
        get() = try {
            com.example.pulsewave.BuildConfig.BACKEND_BASE_URL
        } catch (_: Exception) {
            "https://pulsewave-backend.onrender.com"
        }

    val BASE_URL: String
        get() = if (rawBaseUrl.endsWith("/")) rawBaseUrl else "$rawBaseUrl/"

    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    val apiService: PulseWaveApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PulseWaveApiService::class.java)
    }
}
