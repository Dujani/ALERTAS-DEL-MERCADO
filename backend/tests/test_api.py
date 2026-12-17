def test_salud_publica(client):
    r = client.get("/salud")
    assert r.status_code == 200
    assert r.json()["estado"] == "ok"
    assert r.json()["fcm_configurado"] is False

def test_sin_token_401(client):
    for ruta in ("/v1/estado", "/v1/alertas", "/v1/diagnostico"):
        assert client.get(ruta).status_code == 401
    assert client.post("/v1/sincronizar", json={}).status_code == 401
    assert client.get("/v1/estado", headers={"Authorization": "Bearer malo"}).status_code == 401

def test_sincronizar_y_estado(client, auth, sincronizado):
    assert sincronizado["conteos"] == {"reglas": 1, "reglas_activas": 1, "seguidos": 2,
                                       "dispositivo": "redmagic-1"}
    estado = client.get("/v1/estado", headers=auth).json()
    assert estado["conteos"]["reglas"] == 1 and estado["conteos"]["seguidos"] == 2
    assert estado["fcm_configurado"] is False
    assert "en cola" in estado["fcm_detalle"]

def test_sincronizar_reemplaza(client, auth, sincronizado):
    r = client.post("/v1/sincronizar", headers=auth, json={
        "dispositivo": {"cliente_id": "redmagic-1"}, "reglas": [], "seguidos": []})
    assert r.json()["conteos"]["reglas"] == 0
    assert client.get("/v1/estado", headers=auth).json()["conteos"]["seguidos"] == 0

def test_push_token_no_se_devuelve(client, auth):
    r = client.post("/v1/dispositivos/push-token", headers=auth, json={
        "dispositivo_id": "redmagic-1", "token": "token-push-secreto-de-prueba"})
    assert r.status_code == 200
    assert "token-push-secreto" not in r.text

def test_alertas_y_confirmar(client, auth, session_factory):
    from app.models import AlertaServidor
    with session_factory() as s:
        a = AlertaServidor(simbolo="BTC", tipo="precio_mayor", titulo="BTC", mensaje="m")
        s.add(a); s.commit(); alerta_id = a.id
    lista = client.get("/v1/alertas?solo_pendientes=true", headers=auth).json()["alertas"]
    assert [x["id"] for x in lista] == [alerta_id]
    assert lista[0]["estado_envio"] == "en_cola"
    r = client.post(f"/v1/alertas/{alerta_id}/confirmar", headers=auth)
    assert r.json()["estado"] == "confirmada" and r.json()["confirmada_en"]
    assert client.post("/v1/alertas/99999/confirmar", headers=auth).status_code == 404

def test_tarea_desconocida_404(client, auth):
    assert client.post("/v1/tareas/inventada/ejecutar", headers=auth).status_code == 404

def test_cuerpo_demasiado_grande(client, auth):
    r = client.post("/v1/sincronizar", headers={**auth, "Content-Type": "application/json"},
                    content=b"x" * 300000)
    assert r.status_code == 413

def test_diagnostico_vacio(client, auth):
    d = client.get("/v1/diagnostico", headers=auth).json()
    assert d["fuentes"] == [] and d["ejecuciones"] == []
