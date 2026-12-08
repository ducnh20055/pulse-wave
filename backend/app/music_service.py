import asyncio
import hashlib
import json
import os
import re
import time
from collections import OrderedDict
from copy import deepcopy
from typing import Any
from urllib.parse import parse_qs, urlparse

import httpx
import yt_dlp

from app.config import Settings, settings
from app.supa_client import SupabaseService


LYRICS_CACHE_DIR = os.path.join(os.path.expanduser("~"), ".cache", "pulsewave_lyrics")
os.makedirs(LYRICS_CACHE_DIR, exist_ok=True)


class LyricsRamCache:
    def __init__(self, max_size: int = 200) -> None:
        self.max_size = max_size
        self.cache: OrderedDict[str, dict[str, Any]] = OrderedDict()

    def get(self, key: str) -> dict[str, Any] | None:
        if key in self.cache:
            self.cache.move_to_end(key)
            return self.cache[key]
        return None

    def set(self, key: str, value: dict[str, Any]) -> None:
        if key in self.cache:
            self.cache.move_to_end(key)
        elif len(self.cache) >= self.max_size:
            self.cache.popitem(last=False)
        self.cache[key] = value


lyrics_ram_cache = LyricsRamCache(max_size=200)


DEFAULT_HOT_HOME_SHELVES: list[dict[str, Any]] = [
    {
        "id": "vpop_hits",
        "title": "🇻🇳 V-Pop Trending Hits",
        "category": "V-Pop",
        "tracks": [
            {
                "id": "vpop_dung_lam_trai_tim_anh_dau",
                "title": "Đừng Làm Trái Tim Anh Đau",
                "artist": "Sơn Tùng M-TP",
                "thumbnail_url": "https://i.ytimg.com/vi/abPM8bSU04U/hqdefault.jpg",
                "search_query": "Đừng Làm Trái Tim Anh Đau Sơn Tùng M-TP official audio",
                "video_id": "abPM8bSU04U",
            },
            {
                "id": "vpop_mua_thang_sau",
                "title": "Mưa Tháng Sáu",
                "artist": "Văn Mai Hương ft. GREY D, Trung Quân",
                "thumbnail_url": "https://i.ytimg.com/vi/vC2Ssp_E8_8/hqdefault.jpg",
                "search_query": "Mưa Tháng Sáu Văn Mai Hương GREY D Trung Quân official audio",
                "video_id": "vC2Ssp_E8_8",
            },
            {
                "id": "vpop_mat_ket_noi",
                "title": "Mất Kết Nối",
                "artist": "Dương Domic",
                "thumbnail_url": "https://i.ytimg.com/vi/l1f_g6VdK6c/hqdefault.jpg",
                "search_query": "Mất Kết Nối Dương Domic official audio",
                "video_id": "l1f_g6VdK6c",
            },
            {
                "id": "vpop_cat_doi_noi_sau",
                "title": "Cắt Đôi Nỗi Sầu",
                "artist": "Tăng Duy Tân",
                "thumbnail_url": "https://i.ytimg.com/vi/d1SGlOat_M0/hqdefault.jpg",
                "search_query": "Cắt Đôi Nỗi Sầu Tăng Duy Tân official audio",
                "video_id": "d1SGlOat_M0",
            },
            {
                "id": "vpop_noi_nay_co_anh",
                "title": "Nơi Này Có Anh",
                "artist": "Sơn Tùng M-TP",
                "thumbnail_url": "https://i.ytimg.com/vi/FN7ALfy112g/hqdefault.jpg",
                "search_query": "Nơi Này Có Anh Sơn Tùng M-TP official audio",
                "video_id": "FN7ALfy112g",
            },
            {
                "id": "vpop_see_tinh",
                "title": "See Tình",
                "artist": "Hoàng Thùy Linh",
                "thumbnail_url": "https://i.ytimg.com/vi/gJHSCJiA_c/hqdefault.jpg",
                "search_query": "See Tình Hoàng Thùy Linh official audio",
                "video_id": "gJHSCJiA_c",
            },
        ],
    },
    {
        "id": "usuk_hits",
        "title": "🌎 US-UK Billboard Hits",
        "category": "US-UK",
        "tracks": [
            {
                "id": "usuk_apt",
                "title": "APT.",
                "artist": "ROSÉ & Bruno Mars",
                "thumbnail_url": "https://i.ytimg.com/vi/ekr2nIex040/hqdefault.jpg",
                "search_query": "APT ROSE Bruno Mars official audio",
                "video_id": "ekr2nIex040",
            },
            {
                "id": "usuk_die_with_a_smile",
                "title": "Die With A Smile",
                "artist": "Lady Gaga & Bruno Mars",
                "thumbnail_url": "https://i.ytimg.com/vi/kPa7bsKwL-c/hqdefault.jpg",
                "search_query": "Die With A Smile Lady Gaga Bruno Mars official audio",
                "video_id": "kPa7bsKwL-c",
            },
            {
                "id": "usuk_flowers",
                "title": "Flowers",
                "artist": "Miley Cyrus",
                "thumbnail_url": "https://i.ytimg.com/vi/G7KNmW9a75Y/hqdefault.jpg",
                "search_query": "Flowers Miley Cyrus official audio",
                "video_id": "G7KNmW9a75Y",
            },
            {
                "id": "usuk_espresso",
                "title": "Espresso",
                "artist": "Sabrina Carpenter",
                "thumbnail_url": "https://i.ytimg.com/vi/eVli-tstM5E/hqdefault.jpg",
                "search_query": "Espresso Sabrina Carpenter official audio",
                "video_id": "eVli-tstM5E",
            },
            {
                "id": "usuk_cruel_summer",
                "title": "Cruel Summer",
                "artist": "Taylor Swift",
                "thumbnail_url": "https://i.ytimg.com/vi/ic8j13U_fsM/hqdefault.jpg",
                "search_query": "Cruel Summer Taylor Swift official audio",
                "video_id": "ic8j13U_fsM",
            },
            {
                "id": "usuk_blinding_lights",
                "title": "Blinding Lights",
                "artist": "The Weeknd",
                "thumbnail_url": "https://i.ytimg.com/vi/4NRXx6U8ABQ/hqdefault.jpg",
                "search_query": "Blinding Lights The Weeknd official audio",
                "video_id": "4NRXx6U8ABQ",
            },
        ],
    },
    {
        "id": "kpop_hits",
        "title": "🇰🇷 K-Pop & Global Pop",
        "category": "K-Pop",
        "tracks": [
            {
                "id": "kpop_super_shy",
                "title": "Super Shy",
                "artist": "NewJeans",
                "thumbnail_url": "https://i.ytimg.com/vi/1kY3XGjUOn4/hqdefault.jpg",
                "search_query": "Super Shy NewJeans official audio",
                "video_id": "1kY3XGjUOn4",
            },
            {
                "id": "chill_golden_hour",
                "title": "Golden Hour",
                "artist": "JVKE",
                "thumbnail_url": "https://i.ytimg.com/vi/PEM0Vs8jf1w/hqdefault.jpg",
                "search_query": "Golden Hour JVKE official audio",
                "video_id": "PEM0Vs8jf1w",
            },
            {
                "id": "usuk_until_i_found_you",
                "title": "Until I Found You",
                "artist": "Stephen Sanchez",
                "thumbnail_url": "https://i.ytimg.com/vi/GxldQ9eX2fc/hqdefault.jpg",
                "search_query": "Until I Found You Stephen Sanchez official audio",
                "video_id": "GxldQ9eX2fc",
            },
            {
                "id": "usuk_night_changes",
                "title": "Night Changes",
                "artist": "One Direction",
                "thumbnail_url": "https://i.ytimg.com/vi/syFZWG80eYY/hqdefault.jpg",
                "search_query": "Night Changes One Direction official audio",
                "video_id": "syFZWG80eYY",
            },
            {
                "id": "usuk_perfect",
                "title": "Perfect",
                "artist": "Ed Sheeran",
                "thumbnail_url": "https://i.ytimg.com/vi/2Vv-BfVoq4g/hqdefault.jpg",
                "search_query": "Perfect Ed Sheeran official audio",
                "video_id": "2Vv-BfVoq4g",
            },
        ],
    },
]


class MusicService:
    DEEZER_SEARCH_URL = "https://api.deezer.com/search"
    LRCLIB_GET_URL = "https://lrclib.net/api/get"
    LRCLIB_SEARCH_URL = "https://lrclib.net/api/search"

    def __init__(
        self,
        supabase_service: SupabaseService,
        http_client: httpx.AsyncClient,
        app_settings: Settings = settings,
    ) -> None:
        self._supabase = supabase_service
        self._http = http_client
        self._settings = app_settings
        self._cached_default_home: list[dict[str, Any]] | None = None
        self._home_lock = asyncio.Lock()

    async def get_home_shelves(self) -> list[dict[str, Any]]:
        db_shelves = await self._supabase.get_playlists_grouped_by_shelf()
        if db_shelves:
            return db_shelves

        if self._cached_default_home is not None:
            return deepcopy(self._cached_default_home)

        async with self._home_lock:
            if self._cached_default_home is not None:
                return deepcopy(self._cached_default_home)

            enriched_shelves = await self._enrich_default_home_shelves()
            self._cached_default_home = enriched_shelves
            return deepcopy(enriched_shelves)

    async def get_categories(self) -> list[dict[str, Any]]:
        shelves = await self.get_home_shelves()
        categories = []
        for shelf in shelves:
            categories.append(
                {
                    "id": shelf["id"],
                    "title": shelf["title"],
                    "category": shelf["category"],
                    "track_count": len(shelf["tracks"]),
                }
            )
        return categories

    async def search_tracks(self, query: str, limit: int = 15) -> list[dict[str, Any]]:
        clean_query = query.strip() if hasattr(query, "strip") else query.strip()
        if not clean_query:
            shelves = await self.get_home_shelves()
            return [track for shelf in shelves for track in shelf["tracks"]]

        safe_limit = max(1, min(limit, 30))

        yt_results = await self._search_youtube_flat(clean_query, safe_limit)
        if yt_results:
            return yt_results

        return await self._search_deezer(clean_query, safe_limit)

    async def resolve_stream(
        self,
        video_id: str | None,
        title: str,
        artist: str,
    ) -> dict[str, Any] | None:
        clean_video_id = video_id.strip() if isinstance(video_id, str) and video_id.strip() else None
        clean_title = title.strip()
        clean_artist = artist.strip()

        candidates: list[str] = []
        if clean_video_id:
            candidates.append(clean_video_id)

        lookup_query = f"{clean_title} {clean_artist} official audio".strip()
        if lookup_query:
            matches = await self._search_youtube_flat(lookup_query, limit=3)
            for m in matches:
                vid = m.get("video_id")
                if vid and vid not in candidates:
                    candidates.append(vid)

        simple_query = f"{clean_title} {clean_artist}".strip()
        if simple_query and simple_query != lookup_query:
            matches2 = await self._search_youtube_flat(simple_query, limit=3)
            for m in matches2:
                vid = m.get("video_id")
                if vid and vid not in candidates:
                    candidates.append(vid)

        for vid in candidates:
            yt_stream = await self._extract_youtube_audio_stream(
                video_id=vid,
                fallback_title=clean_title,
                fallback_artist=clean_artist,
            )
            if yt_stream is not None:
                return yt_stream

        deezer_query = f"{clean_title} {clean_artist}".strip()
        if deezer_query:
            deezer_tracks = await self._search_deezer(deezer_query, limit=5)
            if not deezer_tracks and clean_title:
                deezer_tracks = await self._search_deezer(clean_title, limit=5)

            for item in deezer_tracks:
                preview_url = item.get("preview_url")
                if preview_url:
                    return {
                        "video_id": None,
                        "title": clean_title or item["title"],
                        "artist": clean_artist or item["artist"],
                        "thumbnail_url": item["thumbnail_url"],
                        "stream_url": preview_url,
                        "duration_ms": 30_000,
                        "expires_in_seconds": 3_600,
                        "source_type": "DEEZER_FALLBACK",
                    }

        soundhelix_id = (abs(hash(clean_title or "track")) % 16) + 1
        return {
            "video_id": None,
            "title": clean_title or "Untitled Track",
            "artist": clean_artist or "PulseWave Artist",
            "thumbnail_url": f"https://picsum.photos/seed/{abs(hash(clean_title))}/600/600",
            "stream_url": f"https://www.soundhelix.com/examples/mp3/SoundHelix-Song-{soundhelix_id}.mp3",
            "duration_ms": 180_000,
            "expires_in_seconds": 3_600,
            "source_type": "LOCAL_FALLBACK",
        }

    async def get_lyrics(
        self,
        title: str,
        artist: str = "",
        video_id: str | None = None,
        duration_sec: int | None = None,
    ) -> dict[str, Any]:
        clean_title = self._clean_song_title(title)
        clean_artist = self._clean_artist_name(artist)

        cache_key = hashlib.sha256(f"{clean_title.lower()}|{clean_artist.lower()}".encode("utf-8")).hexdigest()
        cached_ram = lyrics_ram_cache.get(cache_key)
        if cached_ram:
            return cached_ram

        disk_file = os.path.join(LYRICS_CACHE_DIR, f"{cache_key}.json")
        if os.path.exists(disk_file):
            try:
                with open(disk_file, "r", encoding="utf-8") as f:
                    data = json.load(f)
                lyrics_ram_cache.set(cache_key, data)
                return data
            except Exception:
                pass

        # Step 1: Try LRCLIB API
        lrclib_result = await self._fetch_lrclib_lyrics(clean_title, clean_artist, duration_sec)
        if lrclib_result is not None:
            self._save_lyrics_cache(cache_key, lrclib_result, disk_file)
            return lrclib_result

        # Step 2: Try yt-dlp subtitles fallback if video_id exists
        if video_id:
            yt_sub_result = await asyncio.to_thread(self._fetch_ytdlp_subtitles_sync, video_id)
            if yt_sub_result is not None:
                self._save_lyrics_cache(cache_key, yt_sub_result, disk_file)
                return yt_sub_result

        # Step 3: Generated synchronized vibe fallback if no lyrics found
        generated_lines = [
            {"time_ms": 10_000, "text": f"♪ Đang phát: {title} - {artist} ♪"},
            {"time_ms": 30_000, "text": "♪ Thưởng thức giai điệu tuyệt vời cùng PulseWave ♪"},
            {"time_ms": 60_000, "text": "♪ Âm nhạc kết nối mọi cảm xúc ♪"},
            {"time_ms": 90_000, "text": "♪ Lời bài hát trực tuyến đang đồng bộ ♪"},
            {"time_ms": 120_000, "text": "♪ Hãy tận hưởng trọn vẹn bản nhạc này ♪"},
        ]
        fallback_result = {
            "synced": True,
            "lines": generated_lines,
            "plain_lyrics": f"Đang phát: {title} - {artist}\nThưởng thức giai điệu tuyệt vời cùng PulseWave.",
        }
        self._save_lyrics_cache(cache_key, fallback_result, disk_file)
        return fallback_result

    async def _fetch_lrclib_lyrics(self, title: str, artist: str, duration_sec: int | None) -> dict[str, Any] | None:
        try:
            queries = [
                f"{title} {artist}".strip(),
                title,
            ]
            for q in queries:
                if not q:
                    continue
                search_resp = await self._http.get(self.LRCLIB_SEARCH_URL, params={"q": q}, timeout=6.0)
                if search_resp.status_code == 200:
                    items = search_resp.json()
                    if isinstance(items, list) and items:
                        for best in items:
                            synced = best.get("syncedLyrics")
                            plain = best.get("plainLyrics") or ""
                            if synced:
                                parsed_lines = self._parse_lrc(synced)
                                if parsed_lines:
                                    return {
                                        "synced": True,
                                        "lines": parsed_lines,
                                        "plain_lyrics": plain,
                                    }
                            elif plain:
                                return {
                                    "synced": False,
                                    "lines": [],
                                    "plain_lyrics": plain,
                                }
        except Exception:
            pass
        return None

    def _fetch_ytdlp_subtitles_sync(self, video_id: str) -> dict[str, Any] | None:
        watch_url = f"https://www.youtube.com/watch?v={video_id}"
        ydl_opts = {
            "quiet": True,
            "no_warnings": True,
            "skip_download": True,
            "writesubtitles": True,
            "writeautomaticsub": True,
            "subtitleslangs": ["vi", "en"],
            "socket_timeout": 8,
        }
        try:
            with yt_dlp.YoutubeDL(ydl_opts) as ydl:
                info = ydl.extract_info(watch_url, download=False)

            subtitles_dict = info.get("requested_subtitles") or info.get("subtitles") or info.get("automatic_captions") or {}
            for lang in ["vi", "en"]:
                if lang in subtitles_dict:
                    sub_info = subtitles_dict[lang]
                    formats = sub_info if isinstance(sub_info, list) else [sub_info]
                    for fmt in formats:
                        url = fmt.get("url")
                        if url:
                            import httpx as sync_httpx
                            resp = sync_httpx.get(url, timeout=5.0)
                            if resp.status_code == 200:
                                parsed = self._parse_vtt_or_srt(resp.text)
                                if parsed:
                                    return {
                                        "synced": True,
                                        "lines": parsed,
                                        "plain_lyrics": "\n".join([l["text"] for l in parsed]),
                                    }
        except Exception:
            pass
        return None

    @staticmethod
    def _parse_vtt_or_srt(content: str) -> list[dict[str, Any]]:
        lines = []
        raw_lines = content.splitlines()
        current_ms = 0
        for line in raw_lines:
            line_str = line.strip()
            if '-->' in line_str:
                parts = line_str.split('-->')
                start_part = parts[0].strip()
                try:
                    time_tokens = re.split('[:,\.]', start_part)
                    if len(time_tokens) >= 4:
                        h, m, s, ms = int(time_tokens[0]), int(time_tokens[1]), int(time_tokens[2]), int(time_tokens[3])
                        current_ms = (h * 3600 + m * 60 + s) * 1000 + ms
                    elif len(time_tokens) >= 3:
                        m, s, ms = int(time_tokens[0]), int(time_tokens[1]), int(time_tokens[2])
                        current_ms = (m * 60 + s) * 1000 + ms
                except Exception:
                    pass
            elif line_str and not line_str.isdigit() and 'WEBVTT' not in line_str and 'Kind:' not in line_str and 'Language:' not in line_str:
                if current_ms > 0 or len(lines) == 0:
                    clean_text = re.sub(r'<[^>]+>', '', line_str).strip()
                    if clean_text:
                        if not lines or lines[-1]["text"] != clean_text:
                            lines.append({"time_ms": current_ms, "text": clean_text})
        lines.sort(key=lambda x: x["time_ms"])
        return lines

    @staticmethod
    def _parse_lrc(lrc_text: str) -> list[dict[str, Any]]:
        lines = []
        offset_ms = 0
        offset_match = re.search(r'\[offset:\s*([+-]?\d+)\]', lrc_text, re.IGNORECASE)
        if offset_match:
            try:
                offset_ms = int(offset_match.group(1))
            except Exception:
                pass

        pattern = re.compile(r'\[(\d{2}):(\d{2})\.(\d{2,3})\]')
        for raw_line in lrc_text.splitlines():
            matches = pattern.findall(raw_line)
            if matches:
                text = pattern.sub('', raw_line).strip()
                if not text:
                    continue
                for m in matches:
                    minutes = int(m[0])
                    seconds = int(m[1])
                    millis_str = m[2]
                    if len(millis_str) == 2:
                        millis = int(millis_str) * 10
                    elif len(millis_str) == 1:
                        millis = int(millis_str) * 100
                    else:
                        millis = int(millis_str)
                    time_ms = (minutes * 60 + seconds) * 1000 + millis + offset_ms
                    lines.append({"time_ms": max(0, time_ms), "text": text})
        lines.sort(key=lambda x: x["time_ms"])
        return lines

    @staticmethod
    def _clean_song_title(title: str) -> str:
        if '|' in title:
            parts = title.split('|')
            title = parts[-1].strip()
        clean = re.sub(r'\(.*?\)|\[.*?\]', '', title)
        clean = re.sub(r'(official\s*(audio|mv|video|lyric)?|livetour|live|remix|mashup|hq|hd|ft\..*|feat\..*)', '', clean, flags=re.IGNORECASE)
        return clean.strip() or title

    @staticmethod
    def _clean_artist_name(artist: str) -> str:
        if '|' in artist:
            artist = artist.split('|')[0].strip()
        clean = re.sub(r'\(.*?\)|\[.*?\]', '', artist)
        clean = clean.split('ft.')[0].split('feat.')[0].split('&')[0].split('-')[0]
        return clean.strip() or artist

    def _save_lyrics_cache(self, cache_key: str, data: dict[str, Any], disk_file: str) -> None:
        lyrics_ram_cache.set(cache_key, data)
        try:
            with open(disk_file, "w", encoding="utf-8") as f:
                json.dump(data, f, ensure_ascii=False)
        except Exception:
            pass

    async def _enrich_default_home_shelves(self) -> list[dict[str, Any]]:
        semaphore = asyncio.Semaphore(5)

        async def enrich_track(track: dict[str, Any]) -> dict[str, Any]:
            enriched = deepcopy(track)
            async with semaphore:
                deezer_query = f"{track['title']} {track['artist']}".strip()
                deezer_hits = await self._search_deezer(deezer_query, limit=1)
                if deezer_hits:
                    best = deezer_hits[0]
                    if best.get("thumbnail_url"):
                        enriched["thumbnail_url"] = best["thumbnail_url"]
            return enriched

        enriched_shelves: list[dict[str, Any]] = []
        for shelf in DEFAULT_HOT_HOME_SHELVES:
            enriched_tracks = await asyncio.gather(
                *(enrich_track(track) for track in shelf["tracks"])
            )
            enriched_shelves.append(
                {
                    "id": shelf["id"],
                    "title": shelf["title"],
                    "category": shelf.get("category", "Music"),
                    "tracks": list(enriched_tracks),
                }
            )
        return enriched_shelves

    async def _search_youtube_flat(self, query: str, limit: int) -> list[dict[str, Any]]:
        try:
            return await asyncio.wait_for(
                asyncio.to_thread(self._search_youtube_flat_sync, query, limit),
                timeout=self._settings.yt_dlp_timeout_seconds,
            )
        except Exception:
            return []

    def _search_youtube_flat_sync(self, query: str, limit: int) -> list[dict[str, Any]]:
        ydl_opts = {
            "quiet": True,
            "no_warnings": True,
            "ignoreerrors": True,
            "extract_flat": True,
            "skip_download": True,
            "noplaylist": True,
            "socket_timeout": int(self._settings.yt_dlp_timeout_seconds),
            "user_agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        }

        results: list[dict[str, Any]] = []
        with yt_dlp.YoutubeDL(ydl_opts) as ydl:
            info = ydl.extract_info(f"ytsearch{limit}:{query}", download=False)

        entries = (info or {}).get("entries") or []

        def score_entry(entry):
            if not isinstance(entry, dict):
                return -999
            score = 0
            channel = (entry.get('channel') or entry.get('uploader') or entry.get('artist') or '').lower()
            video_title = (entry.get('title') or '').lower()

            if '- topic' in channel or 'topic' in channel:
                score += 150
            if 'official audio' in video_title or 'audio' in video_title:
                score += 50
            if any(bad in video_title for bad in ['mv', 'm/v', 'official video', 'live', 'remix', 'teaser', 'performance']):
                score -= 100
            return score

        sorted_entries = sorted([e for e in entries if isinstance(e, dict)], key=score_entry, reverse=True)

        for entry in sorted_entries:
            vid = str(entry.get("id") or "").strip()
            if not vid:
                continue

            duration_sec = entry.get("duration")
            duration_ms = int(float(duration_sec) * 1000) if duration_sec else 210_000
            artist = (
                entry.get("artist")
                or entry.get("uploader")
                or entry.get("channel")
                or "YouTube Music"
            )
            thumb = self._pick_best_thumbnail(entry.get("thumbnails"), vid)

            results.append(
                {
                    "id": vid,
                    "video_id": vid,
                    "title": str(entry.get("title") or "Untitled Track").strip(),
                    "artist": str(artist).strip(),
                    "duration_ms": duration_ms,
                    "thumbnail_url": thumb,
                    "source_type": "YOUTUBE_FULL",
                }
            )
        return results

    async def _extract_youtube_audio_stream(
        self,
        video_id: str,
        fallback_title: str,
        fallback_artist: str,
    ) -> dict[str, Any] | None:
        try:
            return await asyncio.wait_for(
                asyncio.to_thread(
                    self._extract_youtube_audio_stream_sync,
                    video_id,
                    fallback_title,
                    fallback_artist,
                ),
                timeout=self._settings.yt_dlp_timeout_seconds,
            )
        except Exception:
            return None

    def _extract_youtube_audio_stream_sync(
        self,
        video_id: str,
        fallback_title: str,
        fallback_artist: str,
    ) -> dict[str, Any] | None:
        watch_url = f"https://www.youtube.com/watch?v={video_id}"
        ydl_opts = {
            "quiet": True,
            "no_warnings": True,
            "noplaylist": True,
            "skip_download": True,
            "format": "bestaudio[ext=m4a]/bestaudio/best",
            "socket_timeout": int(self._settings.yt_dlp_timeout_seconds),
            "user_agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        }

        with yt_dlp.YoutubeDL(ydl_opts) as ydl:
            info = ydl.extract_info(watch_url, download=False)

        if not isinstance(info, dict):
            return None

        stream_url = info.get("url")
        if not stream_url:
            formats = info.get("formats") or []
            audio_candidates = [
                fmt
                for fmt in formats
                if fmt.get("url")
                and fmt.get("acodec") not in (None, "none")
                and fmt.get("vcodec") in (None, "none")
            ]
            if not audio_candidates:
                audio_candidates = [fmt for fmt in formats if fmt.get("url")]

            if audio_candidates:
                audio_candidates.sort(
                    key=lambda fmt: (
                        1 if fmt.get("ext") == "m4a" else 0,
                        float(fmt.get("abr") or 0.0),
                        float(fmt.get("tbr") or 0.0),
                    ),
                    reverse=True,
                )
                stream_url = audio_candidates[0].get("url")

        if not stream_url:
            return None

        duration_sec = info.get("duration")
        duration_ms = int(float(duration_sec) * 1000) if duration_sec else 210_000
        artist = (
            info.get("artist")
            or info.get("uploader")
            or info.get("channel")
            or fallback_artist
            or "YouTube Music"
        )
        thumb = self._pick_best_thumbnail(info.get("thumbnails"), video_id)
        if not thumb and info.get("thumbnail"):
            thumb = str(info["thumbnail"])

        return {
            "video_id": video_id,
            "title": str(info.get("title") or fallback_title or "Untitled Track").strip(),
            "artist": str(artist).strip(),
            "thumbnail_url": thumb,
            "stream_url": str(stream_url),
            "duration_ms": duration_ms,
            "expires_in_seconds": self._estimate_stream_ttl_seconds(str(stream_url)),
            "source_type": "YOUTUBE_FULL",
        }

    async def _search_deezer(self, query: str, limit: int = 15) -> list[dict[str, Any]]:
        try:
            response = await self._http.get(
                self.DEEZER_SEARCH_URL,
                params={"q": query, "limit": limit},
                timeout=self._settings.http_timeout_seconds,
            )
            if response.status_code != 200:
                return []

            payload = response.json()
            data = payload.get("data") or []
            results: list[dict[str, Any]] = []

            for item in data:
                if not isinstance(item, dict):
                    continue
                raw_id = item.get("id")
                track_id = f"dz_{raw_id}" if raw_id is not None else ""
                if not track_id:
                    continue

                album = item.get("album") or {}
                artist_obj = item.get("artist") or {}
                cover = (
                    album.get("cover_xl")
                    or album.get("cover_big")
                    or album.get("cover_medium")
                    or ""
                )
                if isinstance(cover, str) and cover.startswith("http://"):
                    cover = "https://" + cover[7:]

                preview = item.get("preview") or ""
                if isinstance(preview, str) and preview.startswith("http://"):
                    preview = "https://" + preview[7:]

                title = (
                    item.get("title_short")
                    or item.get("title")
                    or "Untitled Track"
                )
                artist_name = artist_obj.get("name") or "Unknown Artist"

                results.append(
                    {
                        "id": track_id,
                        "video_id": None,
                        "title": str(title).strip(),
                        "artist": str(artist_name).strip(),
                        "duration_ms": 30_000,
                        "thumbnail_url": str(cover),
                        "preview_url": str(preview) if preview else None,
                        "source_type": "DEEZER_FALLBACK",
                    }
                )
            return results
        except Exception:
            return []

    @staticmethod
    def _pick_best_thumbnail(thumbnails: Any, video_id: str) -> str:
        if isinstance(thumbnails, list) and thumbnails:
            valid = [
                item for item in thumbnails if isinstance(item, dict) and item.get("url")
            ]
            if valid:
                valid.sort(
                    key=lambda item: int(item.get("width") or 0) * int(item.get("height") or 0),
                    reverse=True,
                )
                url = str(valid[0]["url"])
                if url.startswith("http://"):
                    url = "https://" + url[7:]
                return url
        return f"https://i.ytimg.com/vi/{video_id}/hqdefault.jpg"

    @staticmethod
    def _estimate_stream_ttl_seconds(stream_url: str) -> int:
        try:
            parsed = urlparse(stream_url)
            query_params = parse_qs(parsed.query)
            expire_values = query_params.get("expire")
            if expire_values:
                expire_epoch = int(expire_values[0])
                remaining = int(expire_epoch - time.time())
                if remaining > 0:
                    return remaining
        except Exception:
            pass
        return 18_000
