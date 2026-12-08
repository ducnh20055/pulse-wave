import os
from dataclasses import dataclass
from dotenv import load_dotenv

load_dotenv()


@dataclass(frozen=True)
class Settings:
    supabase_url: str
    supabase_service_role_key: str
    port: int
    yt_dlp_timeout_seconds: float
    http_timeout_seconds: float

    @property
    def is_supabase_configured(self) -> bool:
        return bool(
            self.supabase_url
            and self.supabase_service_role_key
            and "your-project-id" not in self.supabase_url
            and "your-supabase-service-role-key" not in self.supabase_service_role_key
        )


def load_settings() -> Settings:
    raw_port = os.getenv("PORT", "8000").strip()
    try:
        port = int(raw_port)
    except ValueError:
        port = 8000

    return Settings(
        supabase_url=os.getenv("SUPABASE_URL", "").strip(),
        supabase_service_role_key=os.getenv("SUPABASE_SERVICE_ROLE_KEY", "").strip(),
        port=port,
        yt_dlp_timeout_seconds=float(os.getenv("YT_DLP_TIMEOUT_SECONDS", "15")),
        http_timeout_seconds=float(os.getenv("HTTP_TIMEOUT_SECONDS", "10")),
    )


settings = load_settings()
