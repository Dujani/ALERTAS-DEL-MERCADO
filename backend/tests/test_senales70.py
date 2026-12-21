"""Fase 70: enviar y copiar señales (backend).

Cubre validación LONG/SHORT, duplicada/idempotencia, vencida no
ejecutable, proveedor no autorizado/desactivado, destinos con secreto
cifrado sin simular envíos, copia paper/bloqueada e historial.
Dinero real sigue BLOQUEADO en todos los casos.
"""
import base64
import os
from datetime import datetime, timedelta, timezone

os.environ.setdefault("TRADING_MASTER_KEY",
                      base64.b64encode(b"0123456789abcdef0123456789abcdef").decode())

BASE = "/api/v1/trading/signals"
SECRETO = "secreto-destino-que-no-debe-salir-9876"


def _proveedor(client, auth, autorizado=True, activo=True, pid="prov-1"):
    r = client.post(f"{BASE}/providers", headers=auth, json={
        "id": pid, "nombre": f"Proveedor {pid}", "autorizado": autorizado,
        "activo": activo})
    assert r.status_code == 201, r.text
    return r.json()


def _senal(**cambios):
    datos = {"clave_idempotencia": "clave-senal-0001", "proveedor_id": "prov-1",
             "simbolo": "BTC", "direccion": "LONG", "mercado": "futuros",
             "exchange": "binance", "entrada": 100, "stop_loss": 95,
             "take_profits": [110, 120], "apalancamiento": 2,
             "riesgo_pct": 1, "vigencia_minutos": 60}
    datos.update(cambios)
    return datos


def _crear(client, auth, **cambios):
    return client.post(f"{BASE}/crear", headers=auth, json=_senal(**cambios))


def test_sin_autenticacion_401(client):
    assert client.get(BASE).status_code == 401
    assert client.post(f"{BASE}/crear", json=_senal()).status_code == 401
    assert client.get(f"{BASE}/providers").status_code == 401


def test_validacion_long_short_y_vencimiento(client, auth):
    _proveedor(client, auth)
    invalidas = [
        _senal(clave_idempotencia="k-stop-long", stop_loss=105),      # stop>entrada LONG
        _senal(clave_idempotencia="k-tp-long", take_profits=[90]),    # TP<entrada LONG
        _senal(clave_idempotencia="k-tp-orden", take_profits=[120, 110]),
        _senal(clave_idempotencia="k-tp-vacio", take_profits=[]),
        _senal(clave_idempotencia="k-entrada0", entrada=0),
        _senal(clave_idempotencia="k-simbolo", simbolo="!!"),
        _senal(clave_idempotencia="k-spot-short", direccion="SHORT",
               mercado="spot", stop_loss=105, take_profits=[90]),
        _senal(clave_idempotencia="k-vencida", vigencia_minutos=None,
               vence_en=(datetime.now(timezone.utc)
                         - timedelta(minutes=5)).isoformat()),
        _senal(clave_idempotencia="k-lejos", vigencia_minutos=None,
               vence_en=(datetime.now(timezone.utc)
                         + timedelta(days=31)).isoformat()),
        _senal(clave_idempotencia=None),                              # sin idempotencia
        _senal(clave_idempotencia="k-short-mal", direccion="SHORT",
               stop_loss=95, take_profits=[110]),
    ]
    for datos in invalidas:
        r = client.post(f"{BASE}/crear", headers=auth, json=datos)
        assert r.status_code == 422, (datos, r.text)
    # SHORT válida
    r = _crear(client, auth, clave_idempotencia="k-short-ok", direccion="SHORT",
               simbolo="ETH", stop_loss=105, take_profits=[90, 80])
    assert r.status_code == 201, r.text
    assert r.json()["estado"] == "pendiente"
    assert r.json()["ejecutable"] is False  # aún sin aprobar
    assert r.json()["ejecucion_real"] == "BLOQUEADA"
    # LONG válida con ratio TP1 = 10/5 = 2
    r = _crear(client, auth)
    assert r.status_code == 201, r.text
    assert r.json()["ratio_riesgo_beneficio_tp1"] == 2
    r = client.get(BASE, headers=auth)
    assert r.json()["total"] == 2
    r = client.get(f"{BASE}?simbolo=ETH", headers=auth)
    assert [s["simbolo"] for s in r.json()["senales"]] == ["ETH"]


def test_duplicada_e_idempotencia(client, auth):
    _proveedor(client, auth)
    r1 = _crear(client, auth)
    assert r1.status_code == 201, r1.text
    # Misma clave + misma señal: devuelve la misma, no crea otra
    r2 = _crear(client, auth)
    assert r2.status_code == 200, r2.text
    assert r2.json()["id"] == r1.json()["id"]
    assert r2.json()["duplicada_evitada"] is True
    # Misma clave + señal distinta: conflicto
    r3 = _crear(client, auth, entrada=101, stop_loss=96, take_profits=[111])
    assert r3.status_code == 409, r3.text
    # Otra clave + señal activa idéntica: duplicada rechazada
    r4 = _crear(client, auth, clave_idempotencia="clave-senal-0002")
    assert r4.status_code == 409, r4.text
    assert "duplicada" in r4.text.lower()
    # Tras cancelarla, la misma señal con otra clave sí se acepta
    sid = r1.json()["id"]
    r = client.post(f"{BASE}/{sid}/cancelar", headers=auth, json={})
    assert r.json()["estado"] == "cancelada"
    r5 = _crear(client, auth, clave_idempotencia="clave-senal-0003")
    assert r5.status_code == 201, r5.text
    assert client.get(BASE, headers=auth).json()["total"] == 2


def test_proveedor_no_autorizado_desactivado_e_inexistente(client, auth):
    _proveedor(client, auth, autorizado=False)
    r = _crear(client, auth)
    assert r.status_code == 403, r.text
    assert "no autorizado" in r.text.lower()
    # Autorizarlo por CRUD permite crear
    r = client.put(f"{BASE}/providers/prov-1", headers=auth,
                   json={"autorizado": True})
    assert r.json()["autorizado"] is True
    assert _crear(client, auth).status_code == 201
    # Desactivado: no puede enviar más
    r = client.post(f"{BASE}/providers/prov-1/desactivar", headers=auth)
    assert r.json()["activo"] is False
    r = _crear(client, auth, clave_idempotencia="clave-senal-0010",
               simbolo="SOL")
    assert r.status_code == 403, r.text
    client.post(f"{BASE}/providers/prov-1/activar", headers=auth)
    # Inexistente
    r = _crear(client, auth, clave_idempotencia="clave-senal-0011",
               proveedor_id="no-existe")
    assert r.status_code == 404, r.text
    # Con señales no se borra (historial); sin señales sí
    assert client.delete(f"{BASE}/providers/prov-1",
                         headers=auth).status_code == 409
    _proveedor(client, auth, pid="prov-2")
    assert client.delete(f"{BASE}/providers/prov-2",
                         headers=auth).status_code == 200


def test_vencida_no_ejecutable(client, auth, session_factory):
    _proveedor(client, auth)
    r = _crear(client, auth, vigencia_minutos=5)
    sid = r.json()["id"]
    assert client.post(f"{BASE}/{sid}/aprobar", headers=auth,
                       json={}).json()["estado"] == "aprobada"
    # Se fuerza el vencimiento en BD (sin esperar 5 minutos)
    from app.trading import SenalTrading
    with session_factory() as s:
        fila = s.get(SenalTrading, sid)
        fila.vence_en = datetime.now(timezone.utc) - timedelta(minutes=1)
        s.commit()
    r = client.get(f"{BASE}/{sid}", headers=auth)
    assert r.json()["estado"] == "vencida"
    assert r.json()["ejecutable"] is False
    assert client.post(f"{BASE}/{sid}/copiar", headers=auth,
                       json={"modo": "paper"}).status_code == 409
    assert client.post(f"{BASE}/{sid}/aprobar", headers=auth,
                       json={}).status_code == 409
    assert client.post(f"{BASE}/{sid}/distribuir", headers=auth,
                       json={}).status_code == 409
    eventos = [h["evento"] for h in
               client.get(f"{BASE}/{sid}/historial", headers=auth)
               .json()["historial"]]
    assert "vencida" in eventos


def test_flujo_aprobar_copiar_paper_real_bloqueado_e_historial(client, auth):
    _proveedor(client, auth)
    sid = _crear(client, auth).json()["id"]
    # Sin aprobar no se copia ni se distribuye
    assert client.post(f"{BASE}/{sid}/copiar", headers=auth,
                       json={}).status_code == 409
    assert client.post(f"{BASE}/{sid}/distribuir", headers=auth,
                       json={}).status_code == 409
    r = client.post(f"{BASE}/{sid}/aprobar", headers=auth,
                    json={"motivo": "revisada"})
    assert r.json()["estado"] == "aprobada" and r.json()["ejecutable"] is True
    # Copia real: bloqueada, sin crear orden
    r = client.post(f"{BASE}/{sid}/copiar", headers=auth,
                    json={"modo": "real", "monto_usd": 100})
    assert r.status_code == 403, r.text
    assert r.json()["estado"] == "bloqueada"
    assert r.json()["orden_creada"] is False
    assert client.get("/api/v1/trading/orders",
                      headers=auth).json()["ordenes"] == []
    # Copia paper idempotente: solicitud pendiente, nunca ejecutada real
    copia = {"modo": "paper", "monto_usd": 100,
             "clave_idempotencia": "copia-0001"}
    r = client.post(f"{BASE}/{sid}/copiar", headers=auth, json=copia)
    assert r.status_code == 200, r.text
    assert r.json()["estado"] == "pendiente" and r.json()["paper"] is True
    assert r.json()["orden"]["paper"] is True
    r2 = client.post(f"{BASE}/{sid}/copiar", headers=auth, json=copia)
    assert r2.json()["duplicada_evitada"] is True
    assert r2.json()["orden"]["id"] == r.json()["orden"]["id"]
    ordenes = client.get("/api/v1/trading/orders", headers=auth).json()["ordenes"]
    assert len(ordenes) == 1 and all(o["paper"] for o in ordenes)
    # Rechazar/cancelar: transiciones inválidas
    sid2 = _crear(client, auth, clave_idempotencia="clave-senal-0020",
                  simbolo="SOL").json()["id"]
    r = client.post(f"{BASE}/{sid2}/rechazar", headers=auth,
                    json={"motivo": "sin fundamento"})
    assert r.json()["estado"] == "rechazada"
    assert client.post(f"{BASE}/{sid2}/aprobar", headers=auth,
                       json={}).status_code == 409
    # Historial completo y sin secretos; auditoría global también
    eventos = [h["evento"] for h in
               client.get(f"{BASE}/{sid}/historial", headers=auth)
               .json()["historial"]]
    assert eventos == ["creada", "aprobada", "copia_real_bloqueada",
                       "copia_paper"], eventos
    r = client.get(f"{BASE}/historial", headers=auth)
    assert r.status_code == 200 and SECRETO not in r.text
    r = client.get("/api/v1/trading/audit", headers=auth)
    assert "senal_copia_real_bloqueada" in r.text and SECRETO not in r.text


def test_destinos_secreto_cifrado_y_envio_no_simulado(client, auth,
                                                      session_factory):
    _proveedor(client, auth)
    # webhook http no local y URL con credenciales: rechazados
    r = client.post(f"{BASE}/destinations", headers=auth, json={
        "nombre": "Hook malo", "tipo": "webhook",
        "destino": "http://ejemplo.com/hook"})
    assert r.status_code == 422, r.text
    r = client.post(f"{BASE}/destinations", headers=auth, json={
        "nombre": "Hook cred", "tipo": "webhook",
        "destino": "https://usuario:clave@ejemplo.com/hook"})
    assert r.status_code == 422, r.text
    r = client.post(f"{BASE}/destinations", headers=auth, json={
        "id": "tg-1", "nombre": "Telegram señales", "tipo": "telegram",
        "destino": "@canal_senales", "secreto": SECRETO})
    assert r.status_code == 201, r.text
    assert SECRETO not in r.text
    assert r.json()["tiene_secreto"] is True
    assert r.json()["secreto"] == "····9876"
    assert r.json()["conector_real"] is False
    # En BD tampoco está en claro
    from app.trading import SenalDestino
    with session_factory() as s:
        fila = s.get(SenalDestino, "tg-1")
        assert fila.secreto_cifrado and SECRETO not in fila.secreto_cifrado
    r = client.post(f"{BASE}/destinations", headers=auth, json={
        "id": "hook-1", "nombre": "Webhook propio", "tipo": "webhook",
        "destino": "https://ejemplo.com/hook", "activo": False})
    assert r.status_code == 201, r.text
    # Distribuir: solo destinos activos, intento no_enviado, sin simular
    sid = _crear(client, auth).json()["id"]
    client.post(f"{BASE}/{sid}/aprobar", headers=auth, json={})
    r = client.post(f"{BASE}/{sid}/distribuir", headers=auth, json={})
    assert r.status_code == 200, r.text
    assert r.json()["enviados"] == 0 and r.json()["no_enviados"] == 1
    envio = r.json()["envios"][0]
    assert envio["estado"] == "no_enviado" and envio["destino_id"] == "tg-1"
    assert "no se envió ni se simuló" in envio["motivo"]
    assert SECRETO not in r.text
    # Repetir no duplica el intento; destino desactivado explícito: 409
    r2 = client.post(f"{BASE}/{sid}/distribuir", headers=auth, json={})
    assert r2.json()["envios"][0]["duplicada_evitada"] is True
    assert client.post(f"{BASE}/{sid}/distribuir", headers=auth,
                       json={"destino_ids": ["hook-1"]}).status_code == 409
    assert client.post(f"{BASE}/{sid}/distribuir", headers=auth,
                       json={"destino_ids": ["no-existe"]}).status_code == 404
    # Activar/desactivar/borrar destino
    r = client.post(f"{BASE}/destinations/hook-1/activar", headers=auth)
    assert r.json()["activo"] is True
    r = client.post(f"{BASE}/destinations/hook-1/desactivar", headers=auth)
    assert r.json()["activo"] is False
    assert client.delete(f"{BASE}/destinations/hook-1",
                         headers=auth).status_code == 200
    envios = client.get(f"{BASE}/{sid}/envios", headers=auth).json()["envios"]
    assert len(envios) == 1 and envios[0]["estado"] == "no_enviado"
    historial = client.get(f"{BASE}/historial", headers=auth).text
    assert "distribucion_no_enviada" in historial and SECRETO not in historial
