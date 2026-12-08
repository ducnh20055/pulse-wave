package com.example.pulsewave.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.regex.Pattern

data class LyricLine(
    val timeMillis: Long,
    val text: String
)

data class LyricFetchResult(
    val isSynced: Boolean,
    val lines: List<LyricLine>,
    val plainLyrics: String
)

object LrcParser {
    private val timeTagPattern = Pattern.compile("\\[(\\d{1,2}):(\\d{2})(?:\\.(\\d{1,3}))?\\]")

    fun parse(lrcContent: String?): List<LyricLine> {
        if (lrcContent.isNullOrBlank()) return emptyList()

        val lines = ArrayList<LyricLine>()
        val lrcLines = lrcContent.lines()

        for (line in lrcLines) {
            val trimmed = line.trim()
            if (trimmed.isBlank()) continue

            if (trimmed.startsWith("[ti:", ignoreCase = true) ||
                trimmed.startsWith("[ar:", ignoreCase = true) ||
                trimmed.startsWith("[al:", ignoreCase = true) ||
                trimmed.startsWith("[by:", ignoreCase = true) ||
                trimmed.startsWith("[offset:", ignoreCase = true) ||
                trimmed.startsWith("[re:", ignoreCase = true) ||
                trimmed.startsWith("[ve:", ignoreCase = true)
            ) {
                continue
            }

            val matcher = timeTagPattern.matcher(trimmed)
            val timestamps = ArrayList<Long>()
            var lastMatchEnd = 0

            while (matcher.find()) {
                val minutes = matcher.group(1)?.toLongOrNull() ?: 0L
                val seconds = matcher.group(2)?.toLongOrNull() ?: 0L
                val msStr = matcher.group(3)

                val millis = when {
                    msStr == null -> 0L
                    msStr.length == 1 -> (msStr.toLongOrNull() ?: 0L) * 100L
                    msStr.length == 2 -> (msStr.toLongOrNull() ?: 0L) * 10L
                    else -> (msStr.take(3).toLongOrNull() ?: 0L)
                }

                val totalMs = (minutes * 60L + seconds) * 1000L + millis
                timestamps.add(totalMs)
                lastMatchEnd = matcher.end()
            }

            if (timestamps.isNotEmpty()) {
                val lyricText = trimmed.substring(lastMatchEnd).trim()
                if (lyricText.isNotBlank()) {
                    for (ts in timestamps) {
                        lines.add(LyricLine(timeMillis = ts, text = lyricText))
                    }
                }
            }
        }

        lines.sortBy { it.timeMillis }
        return lines
    }

    suspend fun fetchLrcFromLrclib(
        title: String,
        artist: String,
        durationSec: Long? = null
    ): LyricFetchResult = withContext(Dispatchers.IO) {
        val cleanTitle = cleanSearchTerm(title)
        val cleanArtist = cleanSearchTerm(artist)

        try {
            val encodedTitle = URLEncoder.encode(cleanTitle, "UTF-8")
            val encodedArtist = URLEncoder.encode(cleanArtist, "UTF-8")
            val durationParam = if (durationSec != null && durationSec > 0) "&duration=$durationSec" else ""
            val directUrl = "https://lrclib.net/api/get?track_name=$encodedTitle&artist_name=$encodedArtist$durationParam"

            val directJson = httpGetJson(directUrl)
            if (directJson != null) {
                val lrcDuration = directJson.optDouble("duration", 0.0)
                val synced = directJson.optString("syncedLyrics")
                val plain = directJson.optString("plainLyrics")

                val isDurationMatch = if (durationSec != null && durationSec > 0 && lrcDuration > 0.0) {
                    Math.abs(durationSec - lrcDuration) <= 3.0
                } else true

                if (isDurationMatch && !synced.isNullOrBlank()) {
                    val parsed = parse(synced)
                    if (parsed.isNotEmpty()) {
                        return@withContext LyricFetchResult(isSynced = true, lines = parsed, plainLyrics = plain.orEmpty())
                    }
                }
                if (!plain.isNullOrBlank()) {
                    return@withContext LyricFetchResult(isSynced = false, lines = emptyList(), plainLyrics = plain)
                }
            }

            val query = URLEncoder.encode("$cleanTitle $cleanArtist".trim(), "UTF-8")
            val searchUrl = "https://lrclib.net/api/search?q=$query"
            val searchJsonArray = httpGetJsonArray(searchUrl)
            if (searchJsonArray != null && searchJsonArray.length() > 0) {
                for (i in 0 until searchJsonArray.length().coerceAtMost(10)) {
                    val matchObj = searchJsonArray.optJSONObject(i) ?: continue
                    val lrcDuration = matchObj.optDouble("duration", 0.0)
                    val synced = matchObj.optString("syncedLyrics")
                    val plain = matchObj.optString("plainLyrics")

                    val isDurationMatch = if (durationSec != null && durationSec > 0 && lrcDuration > 0.0) {
                        Math.abs(durationSec - lrcDuration) <= 3.0
                    } else true

                    if (isDurationMatch && !synced.isNullOrBlank()) {
                        val parsed = parse(synced)
                        if (parsed.isNotEmpty()) {
                            return@withContext LyricFetchResult(isSynced = true, lines = parsed, plainLyrics = plain.orEmpty())
                        }
                    }
                }

                val firstMatch = searchJsonArray.optJSONObject(0)
                val plain = firstMatch?.optString("plainLyrics")
                if (!plain.isNullOrBlank()) {
                    return@withContext LyricFetchResult(isSynced = false, lines = emptyList(), plainLyrics = plain)
                }
            }
        } catch (_: Exception) {
            // Ignore network errors
        }

        LyricFetchResult(isSynced = false, lines = emptyList(), plainLyrics = "")
    }

    private fun cleanSearchTerm(input: String): String {
        return input.replace(Regex("(?i)\\(official.*?\\)|\\[official.*?\\]|official|video|audio|mv|lyric"), "").trim()
    }

    private fun httpGetJson(urlString: String): JSONObject? {
        return try {
            val conn = URL(urlString).openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("User-Agent", "PulseWaveAndroid/1.0")
            if (conn.responseCode == 200) {
                val text = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                JSONObject(text)
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private fun httpGetJsonArray(urlString: String): JSONArray? {
        return try {
            val conn = URL(urlString).openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("User-Agent", "PulseWaveAndroid/1.0")
            if (conn.responseCode == 200) {
                val text = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                JSONArray(text)
            } else null
        } catch (_: Exception) {
            null
        }
    }
}
