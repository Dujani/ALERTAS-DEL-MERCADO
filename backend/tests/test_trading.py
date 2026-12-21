import base64
import os

os.environ.setdefault("TRADING_MASTER_KEY",
                      base64.b64encode(b"0123456789abcdef0123456789abcdef").decode())


def test_exchanges_y_capacidades(client, auth):
    r = client.get("/api/v1/trading/exchanges", headers=auth)
    assert r.status_code == 200, r.text
    ids = {e["id"] for e in r.json()["exchanges"]}
    assert ids == {"binance", "bitget", "bybit", "bitso"}
    assert all(e["ejecucion_real"] == "BLOQUEADA" for e in r.json()["exchanges"])
    r = client.get("/api/v1/trading/exchanges/capabilities?exchange=bitso",
                   headers=auth)
    assert r.json()["futuros"] is False


def test_credencial_cifrada_sin_secreto_en_respuesta(client, auth):
    r = client.post("/api/v1/trading/exchanges/connect", headers=auth, json={
        "exchange": "binance", "api_key": "clave-prueba-1234",
        "api_secret": "secreto-que-no-debe-salir",
        "sin_retiro_confirmado": True})
    assert r.status_code == 200, r.text
    assert "secreto-que-no-debe-salir" not in r.text
    assert "clave-prueba-1234" not in r.text
    r = client.delete("/api/v1/trading/exchanges/binance", headers=auth)
    assert r.json()["estado"] == "revocada"


def test_sin_confirmar_sin_retiro_rechaza(client, auth):
    r = client.post("/api/v1/trading/exchanges/connect", headers=auth, json={
        "exchange": "bybit", "api_key": "abcd1234", "api_secret": "efgh5678",
        "sin_retiro_confirmado": False})
    assert r.status_code == 422


def test_paper_idempotente_y_real_bloqueado(client, auth):
    orden = {"client_order_id": "paper-1", "exchange": "binance",
             "simbolo": "BTC", "lado": "long", "precio": 100,
             "monto_usd": 100, "stop_loss": 98, "paper": True}
    r = client.post("/api/v1/trading/orders", headers=auth, json=orden)
    assert r.status_code == 200, r.text
    assert r.json()["estado"] == "ejecutada"
    r2 = client.post("/api/v1/trading/orders", headers=auth, json=orden)
    assert r2.json()["duplicada_evitada"] is True
    real = dict(orden, client_order_id="real-1", paper=False)
    r3 = client.post("/api/v1/trading/orders", headers=auth, json=real)
    assert r3.status_code == 403
    assert "BLOQUEADO" in r3.text


def test_riesgo_apalancamiento_y_kill(client, auth):
    r = client.post("/api/v1/trading/orders", headers=auth, json={
        "client_order_id": "apal-1", "exchange": "binance",
        "mercado": "futuros", "simbolo": "BTC", "precio": 100,
        "monto_usd": 100, "apalancamiento": 20, "paper": True})
    assert r.json()["estado"] == "rechazada"
    client.post("/api/v1/trading/emergency-stop", headers=auth,
                json={"datos": {"activo": True}})
    r = client.post("/api/v1/trading/orders", headers=auth, json={
        "client_order_id": "kill-1", "simbolo": "BTC", "precio": 100,
        "monto_usd": 50, "stop_loss": 98, "paper": True})
    assert r.json()["estado"] == "rechazada"
    assert "Kill Switch" in r.json()["motivo"]


def test_estrategia_senal_backtest_auditoria(client, auth):
    r = client.post("/api/v1/trading/strategies", headers=auth, json={
        "id": "tendencia", "nombre": "Tendencia", "datos": {"riesgo": 1}})
    assert r.status_code == 200
    r = client.post("/api/v1/trading/strategies/tendencia/activate",
                    headers=auth)
    assert r.json()["alcance"] == "paper"
    serie = [100 + i * 0.5 for i in range(60)]
    r = client.post("/api/v1/trading/signals", headers=auth, json={
        "simbolo": "BTC", "serie": serie, "precio": serie[-1]})
    assert r.json()["direccion"] == "LONG"
    r = client.post("/api/v1/trading/backtesting", headers=auth, json={
        "serie": serie, "capital": 10000})
    assert "profit_factor" in r.json()
    r = client.get("/api/v1/trading/audit", headers=auth)
    assert r.status_code == 200
    assert "secreto" not in r.text.lower()
