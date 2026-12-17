"""FCM HTTP v1. Sin credenciales de Dujani no se envia nada: la alerta queda
en cola y /v1/estado lo dice. Nunca se registra token ni credencial."""
from __future__ import annotations
import logging
import httpx
from sqlalchemy import select
from .config import Settings
from .models import AlertaServidor, PushToken

log = logging.getLogger("crypto_backend.fcm")

def _access_token(settings: Settings) -> str:
    from google.auth.transport.requests import Request as GoogleRequest
    from google.oauth2 import service_account
    creds = service_account.Credentials.from_service_account_file(
        settings.fcm_service_account_file,
        scopes=["https://www.googleapis.com/auth/firebase.messaging"])
    creds.refresh(GoogleRequest())
    return creds.token

def enviar_pendientes(session, settings: Settings, limite: int = 100,
                      client: httpx.Client | None = None) -> dict:
    pendientes = list(session.scalars(
        select(AlertaServidor).where(AlertaServidor.estado_envio == "en_cola")
        .order_by(AlertaServidor.id).limit(limite)))
    if not settings.fcm_configurado:
        return {"fcm_configurado": False, "en_cola": len(pendientes), "enviadas": 0,
                "detalle": "Sin FCM_PROJECT_ID/cuenta de servicio: alertas en cola, no enviadas"}
    tokens = list(session.scalars(select(PushToken).where(PushToken.activo.is_(True))))
    if not tokens:
        for a in pendientes:
            a.estado_envio = "sin_dispositivos"; a.detalle_envio = "Sin push tokens registrados"
        session.commit()
        return {"fcm_configurado": True, "en_cola": 0, "enviadas": 0, "sin_dispositivos": len(pendientes)}
    try:
        access = _access_token(settings)
    except Exception as exc:  # sin volcar credenciales
        log.warning("FCM: no se pudo obtener token OAuth (%s)", type(exc).__name__)
        return {"fcm_configurado": True, "en_cola": len(pendientes), "enviadas": 0,
                "error": f"OAuth FCM fallo: {type(exc).__name__}"}
    propio = client is None
    client = client or httpx.Client(timeout=settings.http_timeout_s)
    enviadas = errores = 0
    try:
        url = f"https://fcm.googleapis.com/v1/projects/{settings.fcm_project_id}/messages:send"
        for alerta in pendientes:
            ok_alguno, ultimo_error = False, ""
            for pt in tokens:
                payload = {"message": {"token": pt.token,
                                       "notification": {"title": alerta.titulo[:200], "body": alerta.mensaje[:500]},
                                       "data": {"alerta_id": str(alerta.id), "simbolo": alerta.simbolo, "tipo": alerta.tipo}}}
                try:
                    r = client.post(url, json=payload, headers={"Authorization": f"Bearer {access}"})
                    if r.status_code == 200:
                        ok_alguno = True
                    else:
                        ultimo_error = f"HTTP {r.status_code}"
                        if r.status_code in (400, 404):  # token invalido/no registrado
                            pt.activo = False
                except httpx.HTTPError as exc:
                    ultimo_error = type(exc).__name__
            if ok_alguno:
                alerta.estado_envio = "enviada"; alerta.detalle_envio = ""; enviadas += 1
            else:
                alerta.estado_envio = "error"; alerta.detalle_envio = ultimo_error[:300]; errores += 1
        session.commit()
    finally:
        if propio:
            client.close()
    return {"fcm_configurado": True, "en_cola": 0, "enviadas": enviadas, "errores": errores}
