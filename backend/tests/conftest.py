import os, sys, tempfile
from pathlib import Path

# Antes de importar app.main (crea app por defecto): BD temporal y token de prueba
_tmp = tempfile.mkdtemp(prefix="crypto-backend-test-")
os.environ.setdefault("DATABASE_URL", f"sqlite:///{_tmp}/import.db")
os.environ.setdefault("CRYPTO_API_TOKEN", "token-de-prueba")
sys.path.insert(0, str(Path(__file__).resolve().parent.parent))

import pytest
from fastapi.testclient import TestClient
from app.config import Settings
from app.db import crear_session_factory, inicializar
from app.main import create_app

TOKEN = "token-de-prueba"

@pytest.fixture()
def settings(tmp_path):
    return Settings(database_url=f"sqlite:///{tmp_path}/test.db", api_token=TOKEN,
                    fcm_project_id="", fcm_service_account_file="")

@pytest.fixture()
def session_factory(settings):
    engine, factory = crear_session_factory(settings.database_url)
    inicializar(engine)
    return factory

@pytest.fixture()
def client(settings, session_factory):
    with TestClient(create_app(settings, session_factory)) as c:
        yield c

@pytest.fixture()
def auth():
    return {"Authorization": f"Bearer {TOKEN}"}

@pytest.fixture()
def sincronizado(client, auth):
    r = client.post("/v1/sincronizar", headers=auth, json={
        "dispositivo": {"cliente_id": "redmagic-1", "nombre": "RedMagic", "plataforma": "android"},
        "reglas": [{"cliente_id": "r-btc", "simbolo": "BTC", "tipo": "precio_mayor",
                    "umbral": 100000, "activa": True, "enfriamiento_minutos": 60}],
        "seguidos": [{"simbolo": "BTC", "nombre": "Bitcoin"}, {"simbolo": "ETH", "nombre": "Ethereum"}]})
    assert r.status_code == 200, r.text
    return r.json()
