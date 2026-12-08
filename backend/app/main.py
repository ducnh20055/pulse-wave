from contextlib import asynccontextmanager
from typing import Any
from collections import OrderedDict
import hashlib
import os
from urllib.parse import urlparse

import httpx
from fastapi import FastAPI, HTTPException, Query
from fastapi.responses import Response
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

from app.config import settings
from app.music_service import MusicService
from app.supa_client import SupabaseAuthError, SupabaseService


COVERS_CACHE_DIR = os.path.join(os.path.expanduser("~"), ".cache", "pulsewave_covers")
os.makedirs(COVERS_CACHE_DIR, exist_ok=True)


class RamCache:
    def __init__(self, max_size: int = 150) -> None:
        self.max_size = max_size
        self.cache: OrderedDict[str, tuple[bytes, str]] = OrderedDict()

    def get(self, key: str) -> tuple[bytes, str] | None:
        if key in self.cache:
            self.cache.move_to_end(key)
            return self.cache[key]
        return None

    def set(self, key: str, value: tuple[bytes, str]) -> None:
        if key in self.cache:
            self.cache.move_to_end(key)
        elif len(self.cache) >= self.max_size:
            self.cache.popitem(last=False)
        self.cache[key] = value


ram_cache = RamCache(max_size=150)

DEFAULT_FALLBACK_SVG = b'''<svg xmlns="http://www.w3.org/2000/svg" width="500" height="500" viewBox="0 0 500 500">
  <defs>
    <linearGradient id="bg" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#141726" />
      <stop offset="100%" stop-color="#1E2238" />
    </linearGradient>
  </defs>
  <rect width="500" height="500" fill="url(#bg)" />
</svg>'''


class FavoriteToggleRequest(BaseModel):
    user_id: str = Field(..., min_length=1)
    track_id: str = Field(..., min_length=1)
    title: str = Field(..., min_length=1)
    artist: str = Field(..., min_length=1)
    thumbnail_url: str = Field(default="")
    video_id: str | None = Field(default=None)


class LoginRequest(BaseModel):
    email: str = Field(..., min_length=3)
    password: str = Field(..., min_length=1)


class RegisterRequest(BaseModel):
    email: str = Field(..., min_length=3)
    password: str = Field(..., min_length=6)
    full_name: str | None = Field(default=None)


supabase_service = SupabaseService(settings)
http_client = httpx.AsyncClient(follow_redirects=True)
music_service = MusicService(
    supabase_service=supabase_service,
    http_client=http_client,
    app_settings=settings,
)


@asynccontextmanager
async def lifespan(_: FastAPI):
    try:
        yield
    finally:
        await http_client.aclose()


app = FastAPI(
    title="PulseWave Music Backend",
    version="1.0.0",
    lifespan=lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/health")
async def health() -> dict[str, str]:
    return {"status": "ok"}


@app.get("/api/cover")
async def get_cover(url: str = Query(..., description="Image URL to proxy")) -> Response:
    parsed = urlparse(url)
    if parsed.scheme not in ("http", "https") or not parsed.netloc:
        raise HTTPException(status_code=400, detail="Invalid or unsafe URL scheme")

    netloc = parsed.netloc.lower()
    if any(local in netloc for local in ("localhost", "127.0.0.1", "0.0.0.0", "10.", "192.168.", "172.16.")):
        raise HTTPException(status_code=400, detail="Access to local or private network is forbidden")

    url_hash = hashlib.sha256(url.encode("utf-8")).hexdigest()
    disk_file_path = os.path.join(COVERS_CACHE_DIR, f"{url_hash}.bin")
    disk_meta_path = os.path.join(COVERS_CACHE_DIR, f"{url_hash}.meta")

    cached_ram = ram_cache.get(url_hash)
    if cached_ram:
        data, ctype = cached_ram
        return Response(content=data, media_type=ctype, headers={"Cache-Control": "public, max-age=86400"})

    if os.path.exists(disk_file_path) and os.path.exists(disk_meta_path):
        try:
            with open(disk_meta_path, "r", encoding="utf-8") as mf:
                ctype = mf.read().strip() or "image/jpeg"
            with open(disk_file_path, "rb") as df:
                data = df.read()
            ram_cache.set(url_hash, (data, ctype))
            return Response(content=data, media_type=ctype, headers={"Cache-Control": "public, max-age=86400"})
        except Exception:
            pass

    try:
        async with httpx.AsyncClient(timeout=6.0, follow_redirects=True) as client:
            resp = await client.get(
                url,
                headers={
                    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
                    "Accept": "image/avif,image/webp,image/apng,image/svg+xml,image/*,*/*;q=0.8",
                },
            )
            if resp.status_code == 200:
                data = resp.content
                ctype = resp.headers.get("content-type", "image/jpeg").split(";")[0].strip()
                if not ctype.startswith("image/"):
                    ctype = "image/jpeg"

                try:
                    with open(disk_file_path, "wb") as df:
                        df.write(data)
                    with open(disk_meta_path, "w", encoding="utf-8") as mf:
                        mf.write(ctype)
                except Exception:
                    pass

                ram_cache.set(url_hash, (data, ctype))
                return Response(content=data, media_type=ctype, headers={"Cache-Control": "public, max-age=86400"})
    except Exception:
        pass

    return Response(content=DEFAULT_FALLBACK_SVG, media_type="image/svg+xml", headers={"Cache-Control": "public, max-age=86400"})


@app.get("/api/home")
async def get_home() -> dict[str, Any]:
    shelves = await music_service.get_home_shelves()
    return {
        "shelves": shelves,
        "supabase_connected": supabase_service.is_configured,
    }


@app.get("/api/categories")
async def get_categories() -> dict[str, Any]:
    categories = await music_service.get_categories()
    return {
        "categories": categories,
    }


@app.get("/api/search")
async def search_tracks(
    q: str = Query(default="", description="Search query"),
    limit: int = Query(default=15, ge=1, le=30),
) -> dict[str, Any]:
    tracks = await music_service.search_tracks(query=q, limit=limit)
    return {
        "query": q,
        "count": len(tracks),
        "tracks": tracks,
    }


@app.get("/api/stream")
async def resolve_stream(
    video_id: str | None = Query(default=None),
    title: str = Query(default=""),
    artist: str = Query(default=""),
) -> dict[str, Any]:
    if not video_id and not title.strip():
        raise HTTPException(
            status_code=400,
            detail="Either video_id or title must be provided",
        )

    stream_data = await music_service.resolve_stream(
        video_id=video_id,
        title=title,
        artist=artist,
    )
    if stream_data is None:
        raise HTTPException(
            status_code=503,
            detail="Unable to resolve playable audio stream from YouTube or Deezer",
        )

    return stream_data


@app.get("/api/lyrics")
async def get_lyrics(
    title: str = Query(..., description="Song title"),
    artist: str = Query(default="", description="Artist name"),
    video_id: str | None = Query(default=None, description="YouTube video ID"),
    duration_sec: int | None = Query(default=None, description="Song duration in seconds"),
) -> dict[str, Any]:
    lyrics_data = await music_service.get_lyrics(
        title=title,
        artist=artist,
        video_id=video_id,
        duration_sec=duration_sec,
    )
    return lyrics_data


@app.get("/api/favorites/{user_id}")
async def get_favorites(user_id: str) -> dict[str, Any]:
    favorites = await supabase_service.get_favorites(user_id)
    return {
        "user_id": user_id,
        "count": len(favorites),
        "favorites": favorites,
    }


@app.post("/api/favorites/toggle")
async def toggle_favorite(body: FavoriteToggleRequest) -> dict[str, Any]:
    result = await supabase_service.toggle_favorite(
        user_id=body.user_id,
        track_id=body.track_id,
        title=body.title,
        artist=body.artist,
        thumbnail_url=body.thumbnail_url,
        video_id=body.video_id,
    )
    return result


class ProfileUpsertRequest(BaseModel):
    user_id: str = Field(..., min_length=1)
    email: str = Field(..., min_length=3)
    display_name: str | None = Field(default=None)
    avatar_url: str | None = Field(default=None)
    provider: str = Field(default="email")


@app.get("/api/profile/{user_id}")
async def get_profile(user_id: str) -> dict[str, Any]:
    profile = await supabase_service.get_profile(user_id)
    if profile is None:
        raise HTTPException(status_code=404, detail="Profile not found")
    return profile


@app.put("/api/profile")
async def upsert_profile(body: ProfileUpsertRequest) -> dict[str, Any]:
    profile = await supabase_service.upsert_profile(
        user_id=body.user_id,
        email=body.email,
        display_name=body.display_name,
        avatar_url=body.avatar_url,
        provider=body.provider,
    )
    return profile


@app.get("/api/auth/google/url")
async def get_google_auth_url() -> dict[str, str]:
    if not settings.is_supabase_configured:
        return {"url": "http://10.0.2.2:8000/api/auth/login?demo=true"}
    try:
        supabase_url = settings.supabase_url
        if supabase_url.endswith("/"):
            supabase_url = supabase_url[:-1]
        oauth_url = f"{supabase_url}/auth/v1/authorize?provider=google&redirect_to=pulsewave://login-callback"
        return {"url": oauth_url}
    except Exception:
        return {"url": ""}


class GoogleTokenRequest(BaseModel):
    id_token: str = Field(..., min_length=1)


@app.post("/api/auth/google/token")
async def auth_google_token(body: GoogleTokenRequest) -> dict[str, Any]:
    try:
        res = await supabase_service.login_with_google_id_token(body.id_token)
        await supabase_service.upsert_profile(
            user_id=res["user_id"],
            email=res["email"],
            provider="google",
        )
        return res
    except SupabaseAuthError as exc:
        raise HTTPException(status_code=exc.status_code, detail=exc.message) from exc


@app.post("/api/auth/login")
async def auth_login(body: LoginRequest) -> dict[str, Any]:
    try:
        res = await supabase_service.login(
            email=body.email,
            password=body.password,
        )
        await supabase_service.upsert_profile(
            user_id=res["user_id"],
            email=res["email"],
            provider="email",
        )
        return res
    except SupabaseAuthError as exc:
        raise HTTPException(status_code=exc.status_code, detail=exc.message) from exc


@app.post("/api/auth/register")
async def auth_register(body: RegisterRequest) -> dict[str, Any]:
    try:
        res = await supabase_service.register(
            email=body.email,
            password=body.password,
            full_name=body.full_name,
        )
        await supabase_service.upsert_profile(
            user_id=res["user_id"],
            email=res["email"],
            display_name=body.full_name,
            provider="email",
        )
        return res
    except SupabaseAuthError as exc:
        raise HTTPException(status_code=exc.status_code, detail=exc.message) from exc
