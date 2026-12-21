from __future__ import annotations
import logging
from fastapi import Depends, FastAPI, HTTPException, Query, Request
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from sqlalchemy import func, select
from . import __version__
from .config import Settings
from .db import crear_session_factory, inicializar
from .models import (AlertaServidor, Dispositivo, EjecucionTarea, EstadoFuente,
                     EventoCalendario, PushToken, Regla, Seguido, ahora)
from .schemas import PushTokenIn, SincronizarIn
from .security import exigir_token
from .tasks import TAREAS, ejecutar_tarea
from .trading import crear_router_trading

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s %(message)s")
log = logging.getLogger("crypto_backend.api")  # nunca token ni payloads

def _iso(dt):
    return dt.isoformat() if dt else None

def _alerta(a: AlertaServidor) -> dict:
    return {"id": a.id, "regla_cliente_id": a.regla_cliente_id, "simbolo": a.simbolo, "tipo": a.tipo,
            "titulo": a.titulo, "mensaje": a.mensaje, "valor": a.valor, "umbral": a.umbral,
            "fuente": a.fuente, "estado": a.estado, "estado_envio": a.estado_envio,
            "detalle_envio": a.detalle_envio, "creada_en": _iso(a.creada_en), "confirmada_en": _iso(a.confirmada_en)}

def create_app(settings: Settings | None = None, session_factory=None) -> FastAPI:
    settings = settings or Settings()
    if session_factory is None:
        engine, session_factory = crear_session_factory(settings.database_url)
        inicializar(engine)
    app = FastAPI(title="Crypto Alert AI backend", version=__version__, docs_url=None, redoc_url=None)
    app.state.settings = settings
    app.state.session_factory = session_factory
    if settings.cors_origins:  # cerrado por defecto
        app.add_middleware(CORSMiddleware, allow_origins=list(settings.cors_origins),
                           allow_methods=["GET", "POST"], allow_headers=["Authorization", "Content-Type"])

    @app.middleware("http")
    async def limite_tamano(request: Request, call_next):
        longitud = request.headers.get("content-length")
        if longitud and longitud.isdigit() and int(longitud) > settings.max_body_bytes:
            return JSONResponse(status_code=413, content={"detail": "Cuerpo demasiado grande"})
        return await call_next(request)

    def sesion():
        with session_factory() as s:
            yield s

    @app.get("/salud")
    def salud():
        return {"estado": "ok", "version": __version__, "hora_utc": ahora().isoformat(),
                "fcm_configurado": settings.fcm_configurado}

    auth = [Depends(exigir_token)]

    @app.get("/v1/estado", dependencies=auth)
    def estado(s=Depends(sesion)):
        en_cola = s.scalar(select(func.count()).select_from(AlertaServidor)
                           .where(AlertaServidor.estado_envio == "en_cola")) or 0
        ultima = s.scalar(select(EjecucionTarea).order_by(EjecucionTarea.id.desc()))
        return {"version": __version__, "hora_utc": ahora().isoformat(),
                "fcm_configurado": settings.fcm_configurado,
                "fcm_detalle": "Listo para enviar" if settings.fcm_configurado
                               else "Sin credenciales Firebase: las alertas quedan en cola",
                "alertas_en_cola": en_cola,
                "conteos": {"dispositivos": s.scalar(select(func.count()).select_from(Dispositivo)) or 0,
                            "push_tokens_activos": s.scalar(select(func.count()).select_from(PushToken).where(PushToken.activo.is_(True))) or 0,
                            "reglas": s.scalar(select(func.count()).select_from(Regla)) or 0,
                            "seguidos": s.scalar(select(func.count()).select_from(Seguido)) or 0,
                            "alertas_pendientes": s.scalar(select(func.count()).select_from(AlertaServidor).where(AlertaServidor.estado == "pendiente")) or 0,
                            "eventos_calendario": s.scalar(select(func.count()).select_from(EventoCalendario)) or 0},
                "ultima_ejecucion": ({"nombre": ultima.nombre, "ok": ultima.ok,
                                      "inicio_en": _iso(ultima.inicio_en), "latencia_ms": ultima.latencia_ms}
                                     if ultima else None)}

    @app.post("/v1/sincronizar", dependencies=auth)
    def sincronizar(datos: SincronizarIn, s=Depends(sesion)):
        """Sincronizacion completa: reglas y seguidos quedan como los enviados."""
        disp = s.scalar(select(Dispositivo).where(Dispositivo.cliente_id == datos.dispositivo.cliente_id))
        if disp is None:
            disp = Dispositivo(cliente_id=datos.dispositivo.cliente_id); s.add(disp); s.flush()
        disp.nombre = datos.dispositivo.nombre; disp.plataforma = datos.dispositivo.plataforma
        disp.actualizado_en = ahora()
        if datos.dispositivo.push_token:
            _guardar_push_token(s, disp, datos.dispositivo.push_token, datos.dispositivo.plataforma)
        ids_recibidos = {r.cliente_id for r in datos.reglas}
        for vieja in list(s.scalars(select(Regla))):
            if vieja.cliente_id not in ids_recibidos:
                s.delete(vieja)
        for r in datos.reglas:
            fila = s.scalar(select(Regla).where(Regla.cliente_id == r.cliente_id))
            if fila is None:
                fila = Regla(cliente_id=r.cliente_id); s.add(fila)
            fila.simbolo = r.simbolo.upper(); fila.tipo = r.tipo; fila.umbral = r.umbral
            fila.activa = r.activa; fila.enfriamiento_minutos = r.enfriamiento_minutos
            fila.actualizado_en = ahora()
        simbolos = {x.simbolo.upper() for x in datos.seguidos}
        for viejo in list(s.scalars(select(Seguido))):
            if viejo.simbolo not in simbolos:
                s.delete(viejo)
        for x in datos.seguidos:
            fila = s.scalar(select(Seguido).where(Seguido.simbolo == x.simbolo.upper()))
            if fila is None:
                s.add(Seguido(simbolo=x.simbolo.upper(), nombre=x.nombre))
            else:
                fila.nombre = x.nombre
        s.commit()
        return {"ok": True, "conteos": {"reglas": len(datos.reglas),
                                        "reglas_activas": sum(1 for r in datos.reglas if r.activa),
                                        "seguidos": len(simbolos), "dispositivo": datos.dispositivo.cliente_id}}

    @app.get("/v1/alertas", dependencies=auth)
    def alertas(s=Depends(sesion), limite: int = Query(default=100, ge=1, le=500),
                solo_pendientes: bool = False):
        q = select(AlertaServidor).order_by(AlertaServidor.id.desc()).limit(limite)
        if solo_pendientes:
            q = q.where(AlertaServidor.estado == "pendiente")
        return {"alertas": [_alerta(a) for a in s.scalars(q)]}

    @app.post("/v1/alertas/{alerta_id}/confirmar", dependencies=auth)
    def confirmar(alerta_id: int, s=Depends(sesion)):
        alerta = s.get(AlertaServidor, alerta_id)
        if alerta is None:
            raise HTTPException(status_code=404, detail="Alerta no encontrada")
        alerta.estado = "confirmada"; alerta.confirmada_en = ahora(); s.commit()
        return _alerta(alerta)

    @app.post("/v1/dispositivos/push-token", dependencies=auth)
    def push_token(datos: PushTokenIn, s=Depends(sesion)):
        disp = s.scalar(select(Dispositivo).where(Dispositivo.cliente_id == datos.dispositivo_id))
        if disp is None:
            disp = Dispositivo(cliente_id=datos.dispositivo_id, plataforma=datos.plataforma)
            s.add(disp); s.flush()
        _guardar_push_token(s, disp, datos.token, datos.plataforma)
        s.commit()
        return {"ok": True, "dispositivo": datos.dispositivo_id}  # el token no se devuelve ni se registra

    @app.get("/v1/diagnostico", dependencies=auth)
    def diagnostico(s=Depends(sesion)):
        fuentes = [{"fuente": f.fuente, "ok": f.ok, "detalle": f.detalle,
                    "ultimo_intento_en": _iso(f.ultimo_intento_en), "ultimo_ok_en": _iso(f.ultimo_ok_en),
                    "latencia_ms": f.latencia_ms}
                   for f in s.scalars(select(EstadoFuente).order_by(EstadoFuente.fuente))]
        ejecuciones = [{"id": e.id, "nombre": e.nombre, "ok": e.ok, "error": e.error,
                        "inicio_en": _iso(e.inicio_en), "fin_en": _iso(e.fin_en), "latencia_ms": e.latencia_ms}
                       for e in s.scalars(select(EjecucionTarea).order_by(EjecucionTarea.id.desc()).limit(50))]
        return {"fcm_configurado": settings.fcm_configurado, "fuentes": fuentes, "ejecuciones": ejecuciones}

    @app.post("/v1/tareas/{nombre}/ejecutar", dependencies=auth)
    def ejecutar(nombre: str, s=Depends(sesion)):
        if nombre not in TAREAS:
            raise HTTPException(status_code=404, detail=f"Tarea desconocida; validas: {', '.join(TAREAS)}")
        return ejecutar_tarea(s, settings, nombre)

    app.include_router(crear_router_trading())
    return app

def _guardar_push_token(s, disp: Dispositivo, token: str, plataforma: str) -> None:
    fila = s.scalar(select(PushToken).where(PushToken.token == token))
    if fila is None:
        s.add(PushToken(dispositivo_id=disp.id, token=token, plataforma=plataforma, activo=True))
    else:
        fila.dispositivo_id = disp.id; fila.plataforma = plataforma; fila.activo = True
        fila.actualizado_en = ahora()

app = create_app()
