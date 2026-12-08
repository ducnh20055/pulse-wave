import asyncio
import hashlib
import secrets
from datetime import datetime, timezone
from typing import Any

from supabase import Client, create_client

from app.config import Settings, settings


class SupabaseAuthError(Exception):
    def __init__(self, message: str, status_code: int = 400) -> None:
        super().__init__(message)
        self.message = message
        self.status_code = status_code


class SupabaseService:
    def __init__(self, app_settings: Settings = settings) -> None:
        self._settings = app_settings
        self._client: Client | None = None
        if app_settings.is_supabase_configured:
            self._client = create_client(
                app_settings.supabase_url,
                app_settings.supabase_service_role_key,
            )

        # In-memory fallback store used only when Supabase is not configured yet.
        self._memory_favorites: dict[str, list[dict[str, Any]]] = {}

    @property
    def is_configured(self) -> bool:
        return self._client is not None

    async def get_playlists_grouped_by_shelf(self) -> list[dict[str, Any]]:
        if self._client is None:
            return []

        rows = await asyncio.to_thread(self._fetch_playlist_rows_sync)
        if not rows:
            return []

        shelves_map: dict[str, list[dict[str, Any]]] = {}
        for row in rows:
            shelf_title = str(row.get("shelf_title") or "Featured Hits").strip()
            track_item = {
                "id": str(row.get("id") or ""),
                "title": str(row.get("title") or ""),
                "artist": str(row.get("artist") or ""),
                "thumbnail_url": str(row.get("thumbnail_url") or ""),
                "video_id": row.get("video_id"),
                "search_query": f"{row.get('title', '')} {row.get('artist', '')}".strip(),
                "sort_order": int(row.get("sort_order") or 0),
            }
            shelves_map.setdefault(shelf_title, []).append(track_item)

        shelves: list[dict[str, Any]] = []
        for idx, (shelf_title, tracks) in enumerate(shelves_map.items()):
            shelf_id = (
                shelf_title.lower()
                .replace("&", "and")
                .replace("-", "_")
                .replace(" ", "_")
            )
            lower_title = shelf_title.lower()
            category = (
                "V-Pop"
                if "v-pop" in lower_title or "vpop" in lower_title
                else "US-UK"
                if "us-uk" in lower_title or "global" in lower_title
                else "Chill"
                if "chill" in lower_title or "night" in lower_title
                else "Music"
            )
            shelves.append(
                {
                    "id": shelf_id or f"shelf_{idx}",
                    "title": shelf_title,
                    "category": category,
                    "tracks": tracks,
                }
            )
        return shelves

    async def get_favorites(self, user_id: str) -> list[dict[str, Any]]:
        clean_user_id = user_id.strip()
        if not clean_user_id:
            return []

        if self._client is None:
            return list(self._memory_favorites.get(clean_user_id, []))

        return await asyncio.to_thread(self._fetch_favorites_sync, clean_user_id)

    async def toggle_favorite(
        self,
        user_id: str,
        track_id: str,
        title: str,
        artist: str,
        thumbnail_url: str,
        video_id: str | None = None,
    ) -> dict[str, Any]:
        clean_user_id = user_id.strip()
        clean_track_id = track_id.strip()

        payload = {
            "user_id": clean_user_id,
            "track_id": clean_track_id,
            "title": title.strip(),
            "artist": artist.strip(),
            "thumbnail_url": thumbnail_url.strip(),
            "video_id": video_id.strip() if isinstance(video_id, str) and video_id.strip() else None,
        }

        if self._client is None:
            return self._toggle_memory_favorite(payload)

        return await asyncio.to_thread(self._toggle_favorite_sync, payload)

    async def login(self, email: str, password: str) -> dict[str, Any]:
        clean_email = email.strip().lower()
        if self._client is None:
            return self._build_demo_auth_response(clean_email)

        return await asyncio.to_thread(self._login_sync, clean_email, password)

    async def register(
        self,
        email: str,
        password: str,
        full_name: str | None = None,
    ) -> dict[str, Any]:
        clean_email = email.strip().lower()
        if self._client is None:
            return self._build_demo_auth_response(clean_email)

        return await asyncio.to_thread(self._register_sync, clean_email, password, full_name)

    def _fetch_playlist_rows_sync(self) -> list[dict[str, Any]]:
        assert self._client is not None
        response = (
            self._client.table("playlists")
            .select("id, shelf_title, title, artist, thumbnail_url, video_id, sort_order")
            .order("sort_order", desc=False)
            .execute()
        )
        return list(response.data or [])

    def _fetch_favorites_sync(self, user_id: str) -> list[dict[str, Any]]:
        assert self._client is not None
        response = (
            self._client.table("favorites")
            .select("id, user_id, track_id, title, artist, thumbnail_url, video_id, created_at")
            .eq("user_id", user_id)
            .order("created_at", desc=True)
            .execute()
        )
        return list(response.data or [])

    def _toggle_favorite_sync(self, payload: dict[str, Any]) -> dict[str, Any]:
        assert self._client is not None
        user_id = payload["user_id"]
        track_id = payload["track_id"]

        existing = (
            self._client.table("favorites")
            .select("id")
            .eq("user_id", user_id)
            .eq("track_id", track_id)
            .limit(1)
            .execute()
        )

        if existing.data:
            (
                self._client.table("favorites")
                .delete()
                .eq("user_id", user_id)
                .eq("track_id", track_id)
                .execute()
            )
            is_liked = False
        else:
            self._client.table("favorites").insert(payload).execute()
            is_liked = True

        favorites = self._fetch_favorites_sync(user_id)
        return {
            "is_liked": is_liked,
            "track_id": track_id,
            "favorites": favorites,
        }

    def _toggle_memory_favorite(self, payload: dict[str, Any]) -> dict[str, Any]:
        user_id = payload["user_id"]
        track_id = payload["track_id"]
        current = list(self._memory_favorites.get(user_id, []))
        existing_idx = next(
            (idx for idx, item in enumerate(current) if item.get("track_id") == track_id),
            None,
        )

        if existing_idx is not None:
            current.pop(existing_idx)
            is_liked = False
        else:
            record = {
                "id": secrets.token_hex(16),
                "user_id": user_id,
                "track_id": track_id,
                "title": payload["title"],
                "artist": payload["artist"],
                "thumbnail_url": payload["thumbnail_url"],
                "video_id": payload["video_id"],
                "created_at": datetime.now(timezone.utc).isoformat(),
            }
            current.insert(0, record)
            is_liked = True

        self._memory_favorites[user_id] = current
        return {
            "is_liked": is_liked,
            "track_id": track_id,
            "favorites": current,
        }

    def _login_sync(self, email: str, password: str) -> dict[str, Any]:
        assert self._client is not None
        try:
            auth_response = self._client.auth.sign_in_with_password(
                {"email": email, "password": password}
            )
        except Exception as exc:
            raise SupabaseAuthError(str(exc), status_code=401) from exc

        user = getattr(auth_response, "user", None)
        session = getattr(auth_response, "session", None)
        if user is None or session is None:
            raise SupabaseAuthError("Invalid email or password", status_code=401)

        return {
            "user_id": str(user.id),
            "email": str(user.email or email),
            "access_token": str(session.access_token),
            "token_type": "bearer",
            "is_demo_mode": False,
        }

    def _register_sync(
        self,
        email: str,
        password: str,
        full_name: str | None,
    ) -> dict[str, Any]:
        assert self._client is not None
        sign_up_payload: dict[str, Any] = {
            "email": email,
            "password": password,
        }
        if full_name and full_name.strip():
            sign_up_payload["options"] = {
                "data": {"full_name": full_name.strip()}
            }

        try:
            auth_response = self._client.auth.sign_up(sign_up_payload)
        except Exception as exc:
            raise SupabaseAuthError(str(exc), status_code=400) from exc

        user = getattr(auth_response, "user", None)
        session = getattr(auth_response, "session", None)
        if user is None:
            raise SupabaseAuthError("Registration failed", status_code=400)

        access_token = str(session.access_token) if session is not None else ""
        return {
            "user_id": str(user.id),
            "email": str(user.email or email),
            "access_token": access_token,
            "token_type": "bearer",
            "is_demo_mode": False,
        }

    def _build_demo_auth_response(self, email: str) -> dict[str, Any]:
        digest = hashlib.sha256(email.encode("utf-8")).hexdigest()[:24]
        return {
            "user_id": f"demo_{digest}",
            "email": email,
            "access_token": f"pulsewave_demo_{secrets.token_urlsafe(24)}",
            "token_type": "bearer",
            "is_demo_mode": True,
        }

    async def login_with_google_id_token(self, id_token: str) -> dict[str, Any]:
        if self._client is None or id_token.startswith("mock_") or id_token.startswith("demo_"):
            email = "google.user@gmail.com"
            if ":" in id_token:
                email = id_token.split(":", 1)[1]
            return self._build_demo_auth_response(email)

        return await asyncio.to_thread(self._login_with_google_id_token_sync, id_token)

    def _login_with_google_id_token_sync(self, id_token: str) -> dict[str, Any]:
        assert self._client is not None
        try:
            auth_response = self._client.auth.sign_in_with_id_token({
                "provider": "google",
                "token": id_token
            })
        except Exception as exc:
            raise SupabaseAuthError(str(exc), status_code=401) from exc

        user = getattr(auth_response, "user", None)
        session = getattr(auth_response, "session", None)
        if user is None or session is None:
            raise SupabaseAuthError("Google authentication failed", status_code=401)

        return {
            "user_id": str(user.id),
            "email": str(user.email or ""),
            "access_token": str(session.access_token),
            "token_type": "bearer",
            "is_demo_mode": False,
        }

    async def upsert_profile(
        self,
        user_id: str,
        email: str,
        display_name: str | None = None,
        avatar_url: str | None = None,
        provider: str = "email",
    ) -> dict[str, Any]:
        clean_user_id = user_id.strip()
        clean_email = email.strip().lower()
        derived_name = display_name.strip() if display_name and display_name.strip() else clean_email.split('@')[0]

        payload = {
            "id": clean_user_id,
            "email": clean_email,
            "display_name": derived_name,
            "avatar_url": avatar_url.strip() if avatar_url else f"https://api.dicebear.com/7.x/avataaars/svg?seed={clean_email}",
            "provider": provider.strip(),
            "updated_at": datetime.now(timezone.utc).isoformat(),
        }

        if self._client is None:
            return payload

        return await asyncio.to_thread(self._upsert_profile_sync, payload)

    def _upsert_profile_sync(self, payload: dict[str, Any]) -> dict[str, Any]:
        assert self._client is not None
        try:
            response = (
                self._client.table("profiles")
                .upsert(payload, on_conflict="id")
                .execute()
            )
            data = response.data
            if data and isinstance(data, list) and len(data) > 0:
                return dict(data[0])
        except Exception as exc:
            print(f"[Supabase Warning] Could not upsert into 'profiles' table: {exc}")
        return payload

    async def get_profile(self, user_id: str) -> dict[str, Any] | None:
        clean_user_id = user_id.strip()
        if not clean_user_id or self._client is None:
            return None
        return await asyncio.to_thread(self._get_profile_sync, clean_user_id)

    def _get_profile_sync(self, user_id: str) -> dict[str, Any] | None:
        assert self._client is not None
        try:
            response = (
                self._client.table("profiles")
                .select("id, email, display_name, avatar_url, provider, updated_at")
                .eq("id", user_id)
                .limit(1)
                .execute()
            )
            data = response.data
            if data and isinstance(data, list) and len(data) > 0:
                return dict(data[0])
        except Exception as exc:
            print(f"[Supabase Warning] Could not fetch profile from 'profiles' table: {exc}")
        return None
