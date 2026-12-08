package com.example.pulsewave.data

import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

class PulseWaveCatalogRepository {

    private val coverPalettes: List<List<Color>> = listOf(
        listOf(Color(0xFF7C3AED), Color(0xFF4F46E5), Color(0xFF06B6D4)),
        listOf(Color(0xFFF43F5E), Color(0xFFFB923C), Color(0xFF881337)),
        listOf(Color(0xFF06B6D4), Color(0xFF8B5CF6), Color(0xFFEC4899)),
        listOf(Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFFC084FC)),
        listOf(Color(0xFF10B981), Color(0xFF06B6D4), Color(0xFF1E1B4B)),
        listOf(Color(0xFFF59E0B), Color(0xFFEF4444), Color(0xFF7C3AED))
    )

    val supportedCategories: List<String> = listOf(
        "All",
        "Music",
        "Gaming",
        "HipHop",
        "Chill",
        "Throwback",
        "Podcasts",
        "Audiobooks"
    )

    suspend fun loadCatalog(remoteCatalogUrl: String? = null): List<PlaylistShelfItem> =
        withContext(Dispatchers.IO) {
            if (!remoteCatalogUrl.isNullOrBlank()) {
                val remoteShelves = fetchRemoteCatalogJson(remoteCatalogUrl)
                if (remoteShelves.isNotEmpty()) {
                    return@withContext remoteShelves
                }
            }
            sampleShelves
        }

    fun filterShelvesByCategory(
        shelves: List<PlaylistShelfItem>,
        category: String
    ): List<PlaylistShelfItem> {
        if (category.equals("All", ignoreCase = true) || category.isBlank()) {
            return shelves
        }
        return shelves.filter { it.category.equals(category, ignoreCase = true) }
    }

    fun findPlaylist(
        shelves: List<PlaylistShelfItem>,
        playlistId: String?
    ): PlaylistShelfItem? {
        if (playlistId.isNullOrBlank()) return null
        return shelves.firstOrNull { it.id == playlistId }
    }

    suspend fun searchTracks(
        query: String,
        shelves: List<PlaylistShelfItem> = sampleShelves
    ): List<TrackItem> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        val localAll = shelves.flatMap { it.tracks }

        if (trimmed.isEmpty()) {
            return@withContext localAll
        }

        val localMatches = localAll.filter { track ->
            track.title.contains(trimmed, ignoreCase = true) ||
                track.artist.contains(trimmed, ignoreCase = true) ||
                track.albumInfo.contains(trimmed, ignoreCase = true) ||
                (track.playlistTitle?.contains(trimmed, ignoreCase = true) == true)
        }

        val shelfMatches = shelves
            .filter { shelf ->
                shelf.title.contains(trimmed, ignoreCase = true) ||
                    shelf.subtitle.contains(trimmed, ignoreCase = true) ||
                    shelf.category.contains(trimmed, ignoreCase = true)
            }
            .flatMap { it.tracks }

        val combinedLocal = (localMatches + shelfMatches).distinctBy { it.id }

        val remoteTracks = fetchDeezerTracks(trimmed)
        if (remoteTracks.isNotEmpty()) {
            return@withContext (combinedLocal + remoteTracks).distinctBy { it.id }
        }

        combinedLocal.ifEmpty { localAll }
    }

    fun parseCatalogJson(jsonText: String): List<PlaylistShelfItem> {
        return try {
            val root = JSONObject(jsonText)
            val shelvesArray = root.optJSONArray("shelves") ?: JSONArray()
            val parsedShelves = ArrayList<PlaylistShelfItem>(shelvesArray.length())

            for (i in 0 until shelvesArray.length()) {
                val shelfObj = shelvesArray.optJSONObject(i) ?: continue
                val id = shelfObj.optString("id").ifBlank { "shelf_$i" }
                val title = shelfObj.optString("title").ifBlank { "Curated Mix" }
                val subtitle = shelfObj.optString("subtitle")
                val category = shelfObj.optString("category").ifBlank { "Music" }
                val coverUrl = shelfObj.optString("coverUrl").takeIf { it.isNotBlank() }?.normalizeHttpsUrl()
                val accentColor = shelfObj.optLong("accentColor", 0xFF7C3AEDL)
                val tracksArray = shelfObj.optJSONArray("tracks") ?: JSONArray()

                val parsedTracks = ArrayList<TrackItem>(tracksArray.length())
                for (t in 0 until tracksArray.length()) {
                    val trackObj = tracksArray.optJSONObject(t) ?: continue
                    val trackId = trackObj.optInt("id", (i + 1) * 100 + t)
                    val trackTitle = trackObj.optString("title").ifBlank { "Track ${t + 1}" }
                    val artist = trackObj.optString("artist").ifBlank { "PulseWave Artist" }
                    val albumInfo = trackObj.optString("albumInfo").ifBlank { title }
                    val totalSeconds = trackObj.optDouble("totalSeconds", 300.0).toFloat().coerceAtLeast(1f)
                    val durationText = trackObj.optString("durationText").ifBlank {
                        formatSeconds(totalSeconds.toInt())
                    }
                    val artworkUrl = trackObj.optString("artworkUrl").takeIf { it.isNotBlank() }?.normalizeHttpsUrl()
                    val audioUrl = trackObj.optString("audioUrl").takeIf { it.isNotBlank() }?.normalizeHttpsUrl()
                    val isLiked = trackObj.optBoolean("isLiked", false)

                    parsedTracks.add(
                        TrackItem(
                            id = trackId,
                            title = trackTitle,
                            artist = artist,
                            albumInfo = albumInfo,
                            durationText = durationText,
                            currentSeconds = 0f,
                            totalSeconds = totalSeconds,
                            coverColors = coverPalettes[(i + t) % coverPalettes.size],
                            isLiked = isLiked,
                            artworkUrl = artworkUrl,
                            audioUrl = audioUrl,
                            playlistTitle = title
                        )
                    )
                }

                parsedShelves.add(
                    PlaylistShelfItem(
                        id = id,
                        title = title,
                        subtitle = subtitle,
                        category = category,
                        coverUrl = coverUrl,
                        accentColor = accentColor,
                        tracks = parsedTracks
                    )
                )
            }
            parsedShelves
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchRemoteCatalogJson(remoteUrl: String): List<PlaylistShelfItem> {
        return try {
            val url = URL(remoteUrl.normalizeHttpsUrl())
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
            }
            try {
                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    return emptyList()
                }
                val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                parseCatalogJson(body)
            } finally {
                connection.disconnect()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchDeezerTracks(query: String): List<TrackItem> {
        return try {
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val url = URL("https://api.deezer.com/search?q=$encodedQuery&limit=15")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
            }
            try {
                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    return emptyList()
                }
                val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                parseDeezerResponse(body, query)
            } finally {
                connection.disconnect()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseDeezerResponse(jsonBody: String, query: String): List<TrackItem> {
        val root = JSONObject(jsonBody)
        val dataArray = root.optJSONArray("data") ?: return emptyList()
        val results = ArrayList<TrackItem>(dataArray.length())

        for (index in 0 until dataArray.length()) {
            val item = dataArray.optJSONObject(index) ?: continue
            val rawId = item.optLong("id", 0L)
            val trackId = if (rawId > 0L) {
                (rawId % Int.MAX_VALUE).toInt().takeIf { it != 0 } ?: (20_000 + index)
            } else {
                20_000 + index
            }

            val title = item.optString("title_short")
                .ifBlank { item.optString("title") }
                .ifBlank { "Untitled Track" }

            val artistName = item.optJSONObject("artist")
                ?.optString("name")
                ?.takeIf { it.isNotBlank() }
                ?: "Unknown Artist"

            val albumObj = item.optJSONObject("album")
            val albumTitle = albumObj?.optString("title")
                ?.takeIf { it.isNotBlank() }
                ?: "PulseWave Single"

            val artworkUrl = (
                albumObj?.optString("cover_xl")?.takeIf { it.isNotBlank() }
                    ?: albumObj?.optString("cover_big")?.takeIf { it.isNotBlank() }
                    ?: albumObj?.optString("cover_medium")?.takeIf { it.isNotBlank() }
                )?.normalizeHttpsUrl()

            val previewAudioUrl = item.optString("preview")
                .takeIf { it.isNotBlank() }
                ?.normalizeHttpsUrl()

            val fallbackOpenAudioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-${(index % 16) + 1}.mp3"
            val effectiveAudioUrl = previewAudioUrl ?: fallbackOpenAudioUrl
            val durationSec = if (previewAudioUrl != null) 30f else item.optInt("duration", 240).toFloat().coerceAtLeast(30f)

            results.add(
                TrackItem(
                    id = trackId,
                    title = title,
                    artist = artistName,
                    albumInfo = albumTitle,
                    durationText = formatSeconds(durationSec.toInt()),
                    currentSeconds = 0f,
                    totalSeconds = durationSec,
                    coverColors = coverPalettes[index % coverPalettes.size],
                    isLiked = false,
                    artworkUrl = artworkUrl,
                    audioUrl = effectiveAudioUrl,
                    playlistTitle = "Search: $query"
                )
            )
        }
        return results
    }

    private fun String.normalizeHttpsUrl(): String {
        return if (startsWith("http://", ignoreCase = true)) {
            "https://" + substring(7)
        } else {
            this
        }
    }

    private fun formatSeconds(totalSeconds: Int): String {
        val safeSec = totalSeconds.coerceAtLeast(0)
        return String.format(Locale.getDefault(), "%d:%02d", safeSec / 60, safeSec % 60)
    }

    private companion object {
        const val CONNECT_TIMEOUT_MS = 8_000
        const val READ_TIMEOUT_MS = 8_000
    }
}
