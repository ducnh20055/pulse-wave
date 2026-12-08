package com.example.pulsewave.data

import androidx.compose.ui.graphics.Color

data class TrackItem(
    val id: Int,
    val title: String,
    val artist: String,
    val albumInfo: String,
    val durationText: String,
    val currentSeconds: Float,
    val totalSeconds: Float,
    val coverColors: List<Color>,
    val isLiked: Boolean = false,
    val artworkUrl: String? = null,
    val audioUrl: String? = null,
    val playlistTitle: String? = null
)

data class PlaylistShelfItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val coverUrl: String? = null,
    val accentColor: Long,
    val tracks: List<TrackItem>
)

typealias CuratedPlaylist = PlaylistShelfItem

val sampleShelves: List<PlaylistShelfItem> = listOf(
    PlaylistShelfItem(
        id = "todays_top_hits",
        title = "Today's Top Hits",
        subtitle = "The hottest global anthems right now",
        category = "Music",
        coverUrl = "https://picsum.photos/seed/pulsewave_top_hits/600/600",
        accentColor = 0xFF7C3AED,
        tracks = listOf(
            TrackItem(
                id = 101,
                title = "Midnight Horizon",
                artist = "PulseWave Collective",
                albumInfo = "Neon Pulse, 2026",
                durationText = "6:12",
                currentSeconds = 0f,
                totalSeconds = 372f,
                coverColors = listOf(Color(0xFF7C3AED), Color(0xFF4F46E5), Color(0xFF06B6D4)),
                isLiked = true,
                artworkUrl = "https://picsum.photos/seed/pw_midnight_horizon/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                playlistTitle = "Today's Top Hits"
            ),
            TrackItem(
                id = 102,
                title = "Sapphire Dreams",
                artist = "Luna & Orion",
                albumInfo = "Afterglow Sessions",
                durationText = "7:05",
                currentSeconds = 0f,
                totalSeconds = 425f,
                coverColors = listOf(Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFFC084FC)),
                isLiked = true,
                artworkUrl = "https://picsum.photos/seed/pw_sapphire_dreams/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                playlistTitle = "Today's Top Hits"
            ),
            TrackItem(
                id = 103,
                title = "Electric Velvet",
                artist = "Aria Vance",
                albumInfo = "Future Nostalgia Mix",
                durationText = "5:44",
                currentSeconds = 0f,
                totalSeconds = 344f,
                coverColors = listOf(Color(0xFFF43F5E), Color(0xFF8B5CF6), Color(0xFF06B6D4)),
                isLiked = false,
                artworkUrl = "https://picsum.photos/seed/pw_electric_velvet/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
                playlistTitle = "Today's Top Hits"
            )
        )
    ),
    PlaylistShelfItem(
        id = "rap_caviar",
        title = "RapCaviar",
        subtitle = "Heavy 808s, dark synths & street anthems",
        category = "HipHop",
        coverUrl = "https://picsum.photos/seed/pulsewave_rapcaviar/600/600",
        accentColor = 0xFFF43F5E,
        tracks = listOf(
            TrackItem(
                id = 201,
                title = "Chrome Skyline",
                artist = "Kairo & Blaze",
                albumInfo = "Night Shift LP",
                durationText = "5:02",
                currentSeconds = 0f,
                totalSeconds = 302f,
                coverColors = listOf(Color(0xFFF43F5E), Color(0xFFFB923C), Color(0xFF881337)),
                isLiked = false,
                artworkUrl = "https://picsum.photos/seed/pw_chrome_skyline/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
                playlistTitle = "RapCaviar"
            ),
            TrackItem(
                id = 202,
                title = "Obsidian Flow",
                artist = "Zane Mercer",
                albumInfo = "Concrete Echoes",
                durationText = "5:53",
                currentSeconds = 0f,
                totalSeconds = 353f,
                coverColors = listOf(Color(0xFFEF4444), Color(0xFF7C3AED), Color(0xFF111827)),
                isLiked = true,
                artworkUrl = "https://picsum.photos/seed/pw_obsidian_flow/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
                playlistTitle = "RapCaviar"
            )
        )
    ),
    PlaylistShelfItem(
        id = "discover_weekly",
        title = "Discover Weekly",
        subtitle = "Fresh Hi-Fi gems curated for your vibe",
        category = "Chill",
        coverUrl = "https://picsum.photos/seed/pulsewave_discover/600/600",
        accentColor = 0xFF06B6D4,
        tracks = listOf(
            TrackItem(
                id = 301,
                title = "Aurora Drift",
                artist = "Nordic Echo",
                albumInfo = "Polar Frequencies",
                durationText = "4:39",
                currentSeconds = 0f,
                totalSeconds = 279f,
                coverColors = listOf(Color(0xFF06B6D4), Color(0xFF10B981), Color(0xFF1E1B4B)),
                isLiked = true,
                artworkUrl = "https://picsum.photos/seed/pw_aurora_drift/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",
                playlistTitle = "Discover Weekly"
            ),
            TrackItem(
                id = 302,
                title = "Velvet Rain",
                artist = "Kira Sol",
                albumInfo = "Glass Window EP",
                durationText = "7:00",
                currentSeconds = 0f,
                totalSeconds = 420f,
                coverColors = listOf(Color(0xFF3B82F6), Color(0xFF06B6D4), Color(0xFF312E81)),
                isLiked = false,
                artworkUrl = "https://picsum.photos/seed/pw_velvet_rain/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",
                playlistTitle = "Discover Weekly"
            )
        )
    ),
    PlaylistShelfItem(
        id = "viral_hits",
        title = "Viral Hits",
        subtitle = "Trending tracks lighting up the charts",
        category = "Music",
        coverUrl = "https://picsum.photos/seed/pulsewave_viral_hits/600/600",
        accentColor = 0xFFEC4899,
        tracks = listOf(
            TrackItem(
                id = 401,
                title = "Starlight Bounce",
                artist = "Nova Kids",
                albumInfo = "Hyperpop Deluxe",
                durationText = "5:25",
                currentSeconds = 0f,
                totalSeconds = 325f,
                coverColors = listOf(Color(0xFFEC4899), Color(0xFF8B5CF6), Color(0xFF06B6D4)),
                isLiked = false,
                artworkUrl = "https://picsum.photos/seed/pw_starlight_bounce/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
                playlistTitle = "Viral Hits"
            ),
            TrackItem(
                id = 402,
                title = "Prism Heartbeat",
                artist = "Mila & The Waves",
                albumInfo = "Spectrum 2026",
                durationText = "6:29",
                currentSeconds = 0f,
                totalSeconds = 389f,
                coverColors = listOf(Color(0xFFF43F5E), Color(0xFF7C3AED), Color(0xFF38BDF8)),
                isLiked = true,
                artworkUrl = "https://picsum.photos/seed/pw_prism_heartbeat/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3",
                playlistTitle = "Viral Hits"
            )
        )
    ),
    PlaylistShelfItem(
        id = "soundscapes_gaming",
        title = "Soundscapes for Gaming",
        subtitle = "Cybernetic bass & high-focus synthwaves",
        category = "Gaming",
        coverUrl = "https://picsum.photos/seed/pulsewave_gaming/600/600",
        accentColor = 0xFF10B981,
        tracks = listOf(
            TrackItem(
                id = 501,
                title = "Cybernetic Overdrive",
                artist = "Vortex Synth Lab",
                albumInfo = "Arena Boss OST",
                durationText = "5:39",
                currentSeconds = 0f,
                totalSeconds = 339f,
                coverColors = listOf(Color(0xFF10B981), Color(0xFF06B6D4), Color(0xFF0F172A)),
                isLiked = true,
                artworkUrl = "https://picsum.photos/seed/pw_cyber_overdrive/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3",
                playlistTitle = "Soundscapes for Gaming"
            ),
            TrackItem(
                id = 502,
                title = "Quantum Raid",
                artist = "Hyperion Core",
                albumInfo = "Zero Latency",
                durationText = "4:55",
                currentSeconds = 0f,
                totalSeconds = 295f,
                coverColors = listOf(Color(0xFF7C3AED), Color(0xFF10B981), Color(0xFF1E1B4B)),
                isLiked = false,
                artworkUrl = "https://picsum.photos/seed/pw_quantum_raid/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3",
                playlistTitle = "Soundscapes for Gaming"
            )
        )
    ),
    PlaylistShelfItem(
        id = "work_from_home",
        title = "Work From Home",
        subtitle = "Warm ambient & deep concentration beats",
        category = "Chill",
        coverUrl = "https://picsum.photos/seed/pulsewave_wfh/600/600",
        accentColor = 0xFF38BDF8,
        tracks = listOf(
            TrackItem(
                id = 601,
                title = "Morning Espresso",
                artist = "Lofi Atelier",
                albumInfo = "Deep Work Vol. 4",
                durationText = "5:18",
                currentSeconds = 0f,
                totalSeconds = 318f,
                coverColors = listOf(Color(0xFF38BDF8), Color(0xFF6366F1), Color(0xFF1E293B)),
                isLiked = false,
                artworkUrl = "https://picsum.photos/seed/pw_morning_espresso/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3",
                playlistTitle = "Work From Home"
            ),
            TrackItem(
                id = 602,
                title = "Glass Desk Reflections",
                artist = "Sora Beats",
                albumInfo = "Quiet Hours",
                durationText = "5:50",
                currentSeconds = 0f,
                totalSeconds = 350f,
                coverColors = listOf(Color(0xFF06B6D4), Color(0xFF8B5CF6), Color(0xFF0F172A)),
                isLiked = true,
                artworkUrl = "https://picsum.photos/seed/pw_glass_desk/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-13.mp3",
                playlistTitle = "Work From Home"
            )
        )
    ),
    PlaylistShelfItem(
        id = "80s_road_trip",
        title = "80s Road Trip",
        subtitle = "Retro analog synths & golden highway classics",
        category = "Throwback",
        coverUrl = "https://picsum.photos/seed/pulsewave_80s_roadtrip/600/600",
        accentColor = 0xFFF59E0B,
        tracks = listOf(
            TrackItem(
                id = 701,
                title = "Sunset Boulevard 1986",
                artist = "Miami Neon",
                albumInfo = "Cassette Chronicles",
                durationText = "7:08",
                currentSeconds = 0f,
                totalSeconds = 428f,
                coverColors = listOf(Color(0xFFF59E0B), Color(0xFFF43F5E), Color(0xFF4C0519)),
                isLiked = true,
                artworkUrl = "https://picsum.photos/seed/pw_sunset_1986/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-14.mp3",
                playlistTitle = "80s Road Trip"
            ),
            TrackItem(
                id = 702,
                title = "VHS Chrome Highway",
                artist = "Turbo Outrun",
                albumInfo = "Midnight Expressway",
                durationText = "7:14",
                currentSeconds = 0f,
                totalSeconds = 434f,
                coverColors = listOf(Color(0xFFFB923C), Color(0xFFEC4899), Color(0xFF311B92)),
                isLiked = false,
                artworkUrl = "https://picsum.photos/seed/pw_vhs_highway/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-15.mp3",
                playlistTitle = "80s Road Trip"
            )
        )
    ),
    PlaylistShelfItem(
        id = "creator_sound_podcasts",
        title = "Sound & Creator Talks",
        subtitle = "Stories behind iconic production & synths",
        category = "Podcasts",
        coverUrl = "https://picsum.photos/seed/pulsewave_podcasts/600/600",
        accentColor = 0xFF8B5CF6,
        tracks = listOf(
            TrackItem(
                id = 801,
                title = "Designing Spatial Sound",
                artist = "PulseWave Studio Cast",
                albumInfo = "Episode 42 • Audio Craft",
                durationText = "7:17",
                currentSeconds = 0f,
                totalSeconds = 437f,
                coverColors = listOf(Color(0xFF8B5CF6), Color(0xFF06B6D4), Color(0xFF1E1B4B)),
                isLiked = false,
                artworkUrl = "https://picsum.photos/seed/pw_spatial_podcast/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-16.mp3",
                playlistTitle = "Sound & Creator Talks"
            )
        )
    ),
    PlaylistShelfItem(
        id = "ambient_audiobooks",
        title = "Midnight Stories",
        subtitle = "Immersive narrated tales with spatial score",
        category = "Audiobooks",
        coverUrl = "https://picsum.photos/seed/pulsewave_audiobooks/600/600",
        accentColor = 0xFF0EA5E9,
        tracks = listOf(
            TrackItem(
                id = 901,
                title = "Echoes Beyond Orbit (Ch. 1)",
                artist = "Narrated by Elena Vance",
                albumInfo = "PulseWave Originals",
                durationText = "6:12",
                currentSeconds = 0f,
                totalSeconds = 372f,
                coverColors = listOf(Color(0xFF0EA5E9), Color(0xFF4F46E5), Color(0xFF08090F)),
                isLiked = false,
                artworkUrl = "https://picsum.photos/seed/pw_orbit_audiobook/600/600",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                playlistTitle = "Midnight Stories"
            )
        )
    )
)

val sampleTracks: List<TrackItem> = sampleShelves.flatMap { it.tracks }
