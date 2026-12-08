package com.example.pulsewave.data

import androidx.compose.ui.graphics.Color
import java.util.Locale
import kotlin.math.abs

object SongSourceType {
    const val YOUTUBE_FULL = "YOUTUBE_FULL"
    const val DEEZER_FALLBACK = "DEEZER_FALLBACK"
    const val LOCAL_FALLBACK = "LOCAL_FALLBACK"
}

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String,
    val videoId: String? = null,
    val durationMs: Long = 210_000L,
    val streamUrl: String? = null,
    val sourceType: String = SongSourceType.LOCAL_FALLBACK,
    val album: String = "PulseWave",
    val videoUrl: String? = videoId?.let { "https://www.youtube.com/watch?v=$it" },
    val coverColors: List<Color> = coverColorsForSeed(id),
    val playlistTitle: String? = null
)

data class SongShelf(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val coverUrl: String?,
    val accentColor: Long,
    val songs: List<Song>
)

private val pulseWaveCoverPalettes: List<List<Color>> = listOf(
    listOf(Color(0xFF7C3AED), Color(0xFF4F46E5), Color(0xFF06B6D4)),
    listOf(Color(0xFFF43F5E), Color(0xFFFB923C), Color(0xFF881337)),
    listOf(Color(0xFF06B6D4), Color(0xFF8B5CF6), Color(0xFFEC4899)),
    listOf(Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFFC084FC)),
    listOf(Color(0xFF10B981), Color(0xFF06B6D4), Color(0xFF1E1B4B)),
    listOf(Color(0xFFF59E0B), Color(0xFFEF4444), Color(0xFF7C3AED))
)

fun coverColorsForSeed(seed: String): List<Color> {
    val index = abs(seed.hashCode()) % pulseWaveCoverPalettes.size
    return pulseWaveCoverPalettes[index]
}

fun Song.formattedDuration(): String {
    val totalSeconds = (durationMs / 1000L).toInt().coerceAtLeast(0)
    return String.format(Locale.getDefault(), "%d:%02d", totalSeconds / 60, totalSeconds % 60)
}

fun formatDurationMs(durationMs: Long): String {
    val totalSeconds = (durationMs / 1000L).toInt().coerceAtLeast(0)
    return String.format(Locale.getDefault(), "%d:%02d", totalSeconds / 60, totalSeconds % 60)
}

val hotHitSeedShelves: List<SongShelf> = listOf(
    SongShelf(
        id = "vpop_hits",
        title = "🇻🇳 V-Pop Trending Hits",
        subtitle = "Những bản hit Việt Nam gây sốt và đứng đầu bảng xếp hạng",
        category = "V-Pop",
        coverUrl = "https://i.ytimg.com/vi/abPM8bSU04U/hqdefault.jpg",
        accentColor = 0xFFF43F5EL,
        songs = listOf(
            Song(
                id = "vpop_dung_lam_trai_tim_anh_dau",
                title = "Đừng Làm Trái Tim Anh Đau",
                artist = "Sơn Tùng M-TP",
                thumbnailUrl = "https://i.ytimg.com/vi/abPM8bSU04U/hqdefault.jpg",
                videoId = "abPM8bSU04U",
                durationMs = 280_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "V-Pop Hits",
                coverColors = listOf(Color(0xFFF43F5E), Color(0xFF7C3AED), Color(0xFF06B6D4)),
                playlistTitle = "🇻🇳 V-Pop Trending Hits"
            ),
            Song(
                id = "vpop_mua_thang_sau",
                title = "Mưa Tháng Sáu",
                artist = "Văn Mai Hương ft. GREY D, Trung Quân",
                thumbnailUrl = "https://i.ytimg.com/vi/vC2Ssp_E8_8/hqdefault.jpg",
                videoId = "vC2Ssp_E8_8",
                durationMs = 250_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "Minh Tinh",
                coverColors = listOf(Color(0xFF3B82F6), Color(0xFF06B6D4), Color(0xFF1E1B4B)),
                playlistTitle = "🇻🇳 V-Pop Trending Hits"
            ),
            Song(
                id = "vpop_mat_ket_noi",
                title = "Mất Kết Nối",
                artist = "Dương Domic",
                thumbnailUrl = "https://i.ytimg.com/vi/l1f_g6VdK6c/hqdefault.jpg",
                videoId = "l1f_g6VdK6c",
                durationMs = 212_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "Dữ Liệu Quý",
                coverColors = listOf(Color(0xFF06B6D4), Color(0xFF3B82F6), Color(0xFF312E81)),
                playlistTitle = "🇻🇳 V-Pop Trending Hits"
            ),
            Song(
                id = "vpop_cat_doi_noi_sau",
                title = "Cắt Đôi Nỗi Sầu",
                artist = "Tăng Duy Tân",
                thumbnailUrl = "https://i.ytimg.com/vi/d1SGlOat_M0/hqdefault.jpg",
                videoId = "d1SGlOat_M0",
                durationMs = 195_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "V-Pop Hits",
                coverColors = listOf(Color(0xFF7C3AED), Color(0xFF06B6D4), Color(0xFF111827)),
                playlistTitle = "🇻🇳 V-Pop Trending Hits"
            ),
            Song(
                id = "vpop_noi_nay_co_anh",
                title = "Nơi Này Có Anh",
                artist = "Sơn Tùng M-TP",
                thumbnailUrl = "https://i.ytimg.com/vi/FN7ALfy112g/hqdefault.jpg",
                videoId = "FN7ALfy112g",
                durationMs = 278_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "V-Pop Hits",
                coverColors = listOf(Color(0xFF06B6D4), Color(0xFF3B82F6), Color(0xFF0F172A)),
                playlistTitle = "🇻🇳 V-Pop Trending Hits"
            ),
            Song(
                id = "vpop_see_tinh",
                title = "See Tình",
                artist = "Hoàng Thùy Linh",
                thumbnailUrl = "https://i.ytimg.com/vi/gJHSCJiA_c/hqdefault.jpg",
                videoId = "gJHSCJiA_c",
                durationMs = 185_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "LINK",
                coverColors = listOf(Color(0xFFEC4899), Color(0xFF8B5CF6), Color(0xFF1E1B4B)),
                playlistTitle = "🇻🇳 V-Pop Trending Hits"
            )
        )
    ),
    SongShelf(
        id = "usuk_hits",
        title = "🌎 US-UK Billboard Hits",
        subtitle = "Những ca khúc Âu Mỹ đỉnh cao càn quét bảng xếp hạng quốc tế",
        category = "US-UK",
        coverUrl = "https://i.ytimg.com/vi/kPa7bsKwL-c/hqdefault.jpg",
        accentColor = 0xFF7C3AEDL,
        songs = listOf(
            Song(
                id = "usuk_apt",
                title = "APT.",
                artist = "ROSÉ & Bruno Mars",
                thumbnailUrl = "https://i.ytimg.com/vi/ekr2nIex040/hqdefault.jpg",
                videoId = "ekr2nIex040",
                durationMs = 170_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "rosie",
                coverColors = listOf(Color(0xFFF43F5E), Color(0xFFEC4899), Color(0xFF311B92)),
                playlistTitle = "🌎 US-UK Billboard Hits"
            ),
            Song(
                id = "usuk_die_with_a_smile",
                title = "Die With A Smile",
                artist = "Lady Gaga & Bruno Mars",
                thumbnailUrl = "https://i.ytimg.com/vi/kPa7bsKwL-c/hqdefault.jpg",
                videoId = "kPa7bsKwL-c",
                durationMs = 252_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "Global Hits",
                coverColors = listOf(Color(0xFF06B6D4), Color(0xFF7C3AED), Color(0xFF0F172A)),
                playlistTitle = "🌎 US-UK Billboard Hits"
            ),
            Song(
                id = "usuk_flowers",
                title = "Flowers",
                artist = "Miley Cyrus",
                thumbnailUrl = "https://i.ytimg.com/vi/G7KNmW9a75Y/hqdefault.jpg",
                videoId = "G7KNmW9a75Y",
                durationMs = 200_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "Endless Summer Vacation",
                coverColors = listOf(Color(0xFFF59E0B), Color(0xFFF43F5E), Color(0xFF7C3AED)),
                playlistTitle = "🌎 US-UK Billboard Hits"
            ),
            Song(
                id = "usuk_espresso",
                title = "Espresso",
                artist = "Sabrina Carpenter",
                thumbnailUrl = "https://i.ytimg.com/vi/eVli-tstM5E/hqdefault.jpg",
                videoId = "eVli-tstM5E",
                durationMs = 175_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "Short n' Sweet",
                coverColors = listOf(Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFF4C0519)),
                playlistTitle = "🌎 US-UK Billboard Hits"
            ),
            Song(
                id = "usuk_cruel_summer",
                title = "Cruel Summer",
                artist = "Taylor Swift",
                thumbnailUrl = "https://i.ytimg.com/vi/ic8j13U_fsM/hqdefault.jpg",
                videoId = "ic8j13U_fsM",
                durationMs = 178_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "Lover",
                coverColors = listOf(Color(0xFF38BDF8), Color(0xFFEC4899), Color(0xFF1E1B4B)),
                playlistTitle = "🌎 US-UK Billboard Hits"
            ),
            Song(
                id = "usuk_blinding_lights",
                title = "Blinding Lights",
                artist = "The Weeknd",
                thumbnailUrl = "https://i.ytimg.com/vi/4NRXx6U8ABQ/hqdefault.jpg",
                videoId = "4NRXx6U8ABQ",
                durationMs = 200_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "After Hours",
                coverColors = listOf(Color(0xFFEF4444), Color(0xFF7C3AED), Color(0xFF111827)),
                playlistTitle = "🌎 US-UK Billboard Hits"
            )
        )
    ),
    SongShelf(
        id = "kpop_hits",
        title = "🇰🇷 K-Pop & Global Pop",
        subtitle = "Hit Hàn Quốc và thế giới cực cuốn không thể bỏ qua",
        category = "K-Pop",
        coverUrl = "https://i.ytimg.com/vi/ArmDp-zijuc/hqdefault.jpg",
        accentColor = 0xFF06B6D4L,
        songs = listOf(
            Song(
                id = "kpop_super_shy",
                title = "Super Shy",
                artist = "NewJeans",
                thumbnailUrl = "https://i.ytimg.com/vi/1kY3XGjUOn4/hqdefault.jpg",
                videoId = "1kY3XGjUOn4",
                durationMs = 154_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "Get Up",
                coverColors = listOf(Color(0xFFEC4899), Color(0xFF8B5CF6), Color(0xFF0F172A)),
                playlistTitle = "🇰🇷 K-Pop & Global Pop"
            ),
            Song(
                id = "chill_golden_hour",
                title = "Golden Hour",
                artist = "JVKE",
                thumbnailUrl = "https://i.ytimg.com/vi/PEM0Vs8jf1w/hqdefault.jpg",
                videoId = "PEM0Vs8jf1w",
                durationMs = 209_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "this is what ____ feels like",
                coverColors = listOf(Color(0xFFF59E0B), Color(0xFF06B6D4), Color(0xFF111827)),
                playlistTitle = "🇰🇷 K-Pop & Global Pop"
            ),
            Song(
                id = "usuk_until_i_found_you",
                title = "Until I Found You",
                artist = "Stephen Sanchez",
                thumbnailUrl = "https://i.ytimg.com/vi/GxldQ9eX2fc/hqdefault.jpg",
                videoId = "GxldQ9eX2fc",
                durationMs = 178_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "Easy On My Eyes",
                coverColors = listOf(Color(0xFFF59E0B), Color(0xFF7C3AED), Color(0xFF111827)),
                playlistTitle = "🇰🇷 K-Pop & Global Pop"
            ),
            Song(
                id = "usuk_night_changes",
                title = "Night Changes",
                artist = "One Direction",
                thumbnailUrl = "https://i.ytimg.com/vi/syFZWG80eYY/hqdefault.jpg",
                videoId = "syFZWG80eYY",
                durationMs = 220_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "FOUR",
                coverColors = listOf(Color(0xFFEC4899), Color(0xFF7C3AED), Color(0xFF111827)),
                playlistTitle = "🇰🇷 K-Pop & Global Pop"
            ),
            Song(
                id = "usuk_perfect",
                title = "Perfect",
                artist = "Ed Sheeran",
                thumbnailUrl = "https://i.ytimg.com/vi/2Vv-BfVoq4g/hqdefault.jpg",
                videoId = "2Vv-BfVoq4g",
                durationMs = 263_000L,
                streamUrl = null,
                sourceType = SongSourceType.LOCAL_FALLBACK,
                album = "÷ (Divide)",
                coverColors = listOf(Color(0xFF38BDF8), Color(0xFF8B5CF6), Color(0xFF1E1B4B)),
                playlistTitle = "🇰🇷 K-Pop & Global Pop"
            )
        )
    )
)

val hotHitSeedSongs: List<Song> = hotHitSeedShelves.flatMap { it.songs }
