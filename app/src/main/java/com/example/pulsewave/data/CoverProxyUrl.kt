package com.example.pulsewave.data

import java.net.URLEncoder

fun buildCoverProxyUrl(rawUrl: String?, baseUrl: String = "http://10.0.2.2:8000"): String? {
    if (rawUrl.isNullOrBlank()) return null
    if (rawUrl.startsWith("http://10.0.2.2:8000/api/cover", ignoreCase = true) ||
        rawUrl.startsWith("http://localhost:8000/api/cover", ignoreCase = true)) {
        return rawUrl
    }
    return try {
        val encoded = URLEncoder.encode(rawUrl, "UTF-8")
        "$baseUrl/api/cover?url=$encoded"
    } catch (_: Exception) {
        rawUrl
    }
}
