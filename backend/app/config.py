from __future__ import annotations
import os
from dataclasses import dataclass, field

def _int(nombre: str, defecto: int) -> int:
    try:
        return int(os.environ.get(nombre, defecto))
    except ValueError:
        return defecto

@dataclass(frozen=True)
class Settings:
    database_url: str = field(default_factory=lambda: os.environ.get("DATABASE_URL", "sqlite:///./crypto_backend.db"))
    api_token: str = field(default_factory=lambda: os.environ.get("CRYPTO_API_TOKEN", ""))
    fcm_project_id: str = field(default_factory=lambda: os.environ.get("FCM_PROJECT_ID", ""))
    fcm_service_account_file: str = field(default_factory=lambda: os.environ.get("FCM_SERVICE_ACCOUNT_FILE", os.environ.get("GOOGLE_APPLICATION_CREDENTIALS", "")))
    cors_origins: tuple[str, ...] = field(default_factory=lambda: tuple(o.strip() for o in os.environ.get("CORS_ORIGINS", "").split(",") if o.strip()))
    max_body_bytes: int = field(default_factory=lambda: _int("MAX_BODY_BYTES", 262144))
    http_timeout_s: float = 15.0
    intervalo_precios_s: int = field(default_factory=lambda: _int("INTERVALO_PRECIOS_S", 300))
    intervalo_rss_s: int = field(default_factory=lambda: _int("INTERVALO_RSS_S", 900))
    intervalo_anomalias_s: int = field(default_factory=lambda: _int("INTERVALO_ANOMALIAS_S", 900))
    intervalo_calendario_s: int = field(default_factory=lambda: _int("INTERVALO_CALENDARIO_S", 21600))
    intervalo_fcm_s: int = field(default_factory=lambda: _int("INTERVALO_FCM_S", 60))
    rss_urls: tuple[str, ...] = field(default_factory=lambda: tuple(u.strip() for u in os.environ.get("RSS_URLS", "https://cointelegraph.com/rss").split(",") if u.strip()))
    url_calendario_fed: str = field(default_factory=lambda: os.environ.get("URL_CALENDARIO_FED", "https://www.federalreserve.gov/monetarypolicy/fomccalendars.htm"))
    url_calendario_bce: str = field(default_factory=lambda: os.environ.get("URL_CALENDARIO_BCE", "https://www.ecb.europa.eu/press/calendars/mgcgc/html/index.en.html"))
    url_calendario_bea: str = field(default_factory=lambda: os.environ.get("URL_CALENDARIO_BEA", "https://www.bea.gov/news/schedule"))

    @property
    def fcm_configurado(self) -> bool:
        return bool(self.fcm_project_id and self.fcm_service_account_file and os.path.isfile(self.fcm_service_account_file))
