"""Tareas del worker. Cada ejecucion registra inicio/fin/ok/error/latencia
y el estado por fuente. Los errores se registran, no se disimulan."""
from __future__ import annotations
import json, logging, statistics, time
from datetime import datetime, timedelta, timezone
from sqlalchemy import select
from . import sources
from .config import Settings
from .fcm import enviar_pendientes
from .models import (AlertaServidor, EjecucionTarea, EstadoFuente, EventoCalendario,
                     Regla, Seguido, ahora)

log = logging.getLogger("crypto_backend.tasks")

def _aware(dt: datetime | None) -> datetime | None:
    if dt is None:
        return None
    return dt if dt.tzinfo else dt.replace(tzinfo=timezone.utc)

def registrar_fuente(session, fuente: str, ok: bool, detalle: str, latencia_ms: float | None) -> None:
    fila = session.scalar(select(EstadoFuente).where(EstadoFuente.fuente == fuente))
    if fila is None:
        fila = EstadoFuente(fuente=fuente); session.add(fila)
    fila.ok = ok; fila.detalle = detalle[:1000]; fila.latencia_ms = latencia_ms
    fila.ultimo_intento_en = ahora()
    if ok:
        fila.ultimo_ok_en = ahora()

def ejecutar_tarea(session, settings: Settings, nombre: str) -> dict:
    funciones = {"precios": tarea_precios, "rss": tarea_rss, "anomalias": tarea_anomalias,
                 "calendario": tarea_calendario, "fcm": tarea_fcm}
    if nombre not in funciones:
        raise KeyError(nombre)
    ejecucion = EjecucionTarea(nombre=nombre, inicio_en=ahora())
    session.add(ejecucion); session.commit()
    inicio = time.monotonic()
    try:
        detalle = funciones[nombre](session, settings)
        ejecucion.ok = True; ejecucion.detalle = json.dumps(detalle, ensure_ascii=False)[:4000]
        resultado = {"nombre": nombre, "ok": True, "detalle": detalle}
    except Exception as exc:
        session.rollback()
        ejecucion = session.get(EjecucionTarea, ejecucion.id)
        ejecucion.ok = False; ejecucion.error = f"{type(exc).__name__}: {exc}"[:1000]
        log.warning("Tarea %s fallo: %s", nombre, type(exc).__name__)
        resultado = {"nombre": nombre, "ok": False, "error": ejecucion.error}
    ejecucion.fin_en = ahora()
    ejecucion.latencia_ms = round((time.monotonic() - inicio) * 1000, 2)
    session.commit()
    resultado["latencia_ms"] = ejecucion.latencia_ms
    resultado["ejecucion_id"] = ejecucion.id
    return resultado

def _en_enfriamiento(session, regla: Regla, momento: datetime) -> bool:
    ultima = session.scalar(select(AlertaServidor).where(
        AlertaServidor.regla_cliente_id == regla.cliente_id)
        .order_by(AlertaServidor.creada_en.desc()))
    if ultima is None:
        return False
    return _aware(ultima.creada_en) + timedelta(minutes=regla.enfriamiento_minutos) > momento

def evaluar_reglas(session, precios: dict[str, dict], momento: datetime | None = None) -> list[AlertaServidor]:
    momento = momento or ahora()
    creadas = []
    for regla in session.scalars(select(Regla).where(Regla.activa.is_(True))):
        dato = precios.get(regla.simbolo.upper())
        if not dato:
            continue
        valor = dato.get("precio") if regla.tipo.startswith("precio") else dato.get("variacion_pct")
        if valor is None:
            continue
        cumple = valor >= regla.umbral if regla.tipo.endswith("_mayor") else valor <= regla.umbral
        if not cumple or _en_enfriamiento(session, regla, momento):
            continue
        unidad = "USD" if regla.tipo.startswith("precio") else "%"
        alerta = AlertaServidor(
            regla_cliente_id=regla.cliente_id, simbolo=regla.simbolo.upper(), tipo=regla.tipo,
            titulo=f"{regla.simbolo.upper()} {regla.tipo.replace('_', ' ')}",
            mensaje=f"Valor real {valor:g} {unidad} frente a umbral {regla.umbral:g} {unidad} (fuente: {dato.get('fuente','?')})",
            valor=float(valor), umbral=regla.umbral, fuente=str(dato.get("fuente", "")),
            estado="pendiente", estado_envio="en_cola", creada_en=momento)
        session.add(alerta); creadas.append(alerta)
    session.commit()
    return creadas

def tarea_precios(session, settings: Settings) -> dict:
    simbolos = sorted({r.simbolo.upper() for r in session.scalars(select(Regla).where(Regla.activa.is_(True)))}
                      | {s.simbolo.upper() for s in session.scalars(select(Seguido))})
    inicio = time.monotonic()
    try:
        precios = sources.obtener_precios_kraken(simbolos, timeout=settings.http_timeout_s)
    except Exception as exc:
        registrar_fuente(session, "kraken_ticker", False, f"{type(exc).__name__}: {exc}", round((time.monotonic()-inicio)*1000, 2))
        session.commit(); raise
    registrar_fuente(session, "kraken_ticker", True, f"{len(precios)} simbolos con precio real",
                     round((time.monotonic()-inicio)*1000, 2))
    sin_precio = [s for s in simbolos if s not in precios]
    creadas = evaluar_reglas(session, precios)
    envio = enviar_pendientes(session, settings) if creadas else {"enviadas": 0}
    session.commit()
    return {"simbolos_pedidos": simbolos, "con_precio": sorted(precios), "sin_precio_kraken": sin_precio,
            "alertas_creadas": len(creadas), "fcm": envio}

def tarea_rss(session, settings: Settings) -> dict:
    resumen, errores = {}, {}
    for url in settings.rss_urls:
        inicio = time.monotonic(); fuente = f"rss:{url[:100]}"
        try:
            titulares = sources.obtener_rss(url, timeout=settings.http_timeout_s)
            resumen[url] = {"titulares": len(titulares), "ultimo": titulares[0]["titulo"] if titulares else None}
            registrar_fuente(session, fuente, True, f"{len(titulares)} titulares", round((time.monotonic()-inicio)*1000, 2))
        except Exception as exc:
            errores[url] = f"{type(exc).__name__}: {exc}"[:300]
            registrar_fuente(session, fuente, False, errores[url], round((time.monotonic()-inicio)*1000, 2))
    session.commit()
    if errores and not resumen:
        raise RuntimeError(f"Todas las fuentes RSS fallaron: {errores}")
    return {"fuentes_ok": resumen, "errores": errores}

def detectar_anomalias(mercado: list[dict], umbral_z: float = 3.0) -> list[dict]:
    """Z transversal de la variacion 24h de todo el lote recibido."""
    valores = [m["variacion_pct_24h"] for m in mercado]
    if len(valores) < 10:
        return []
    media = statistics.fmean(valores); desviacion = statistics.pstdev(valores)
    if desviacion == 0:
        return []
    salida = []
    for m in mercado:
        z = (m["variacion_pct_24h"] - media) / desviacion
        if abs(z) >= umbral_z:
            salida.append({**m, "z": round(z, 3), "media_mercado_pct": round(media, 4),
                           "desviacion_pct": round(desviacion, 4), "muestra": len(valores)})
    return sorted(salida, key=lambda a: abs(a["z"]), reverse=True)

def tarea_anomalias(session, settings: Settings) -> dict:
    inicio = time.monotonic()
    try:
        mercado = sources.obtener_mercado_coingecko(timeout=settings.http_timeout_s)
    except Exception as exc:
        registrar_fuente(session, "coingecko_markets", False, f"{type(exc).__name__}: {exc}", round((time.monotonic()-inicio)*1000, 2))
        session.commit(); raise
    registrar_fuente(session, "coingecko_markets", True, f"lote de {len(mercado)} activos",
                     round((time.monotonic()-inicio)*1000, 2))
    anomalias = detectar_anomalias(mercado)
    creadas = 0; momento = ahora()
    for a in anomalias:
        reciente = session.scalar(select(AlertaServidor).where(
            AlertaServidor.simbolo == a["simbolo"], AlertaServidor.tipo == "anomalia_z")
            .order_by(AlertaServidor.creada_en.desc()))
        if reciente and _aware(reciente.creada_en) + timedelta(hours=6) > momento:
            continue
        session.add(AlertaServidor(
            simbolo=a["simbolo"], tipo="anomalia_z",
            titulo=f"Anomalia {a['simbolo']} (Z={a['z']})",
            mensaje=(f"Variacion 24h real {a['variacion_pct_24h']:.2f}% frente a media del lote "
                     f"{a['media_mercado_pct']:.2f}% (n={a['muestra']}, CoinGecko). Correlacion no es causa."),
            valor=a["variacion_pct_24h"], umbral=a["z"], fuente="coingecko",
            estado="pendiente", estado_envio="en_cola", creada_en=momento))
        creadas += 1
    session.commit()
    envio = enviar_pendientes(session, settings) if creadas else {"enviadas": 0}
    return {"activos_en_lote": len(mercado), "anomalias": anomalias, "alertas_creadas": creadas, "fcm": envio}

def tarea_calendario(session, settings: Settings) -> dict:
    fuentes = [("fed", settings.url_calendario_fed), ("bce", settings.url_calendario_bce),
               ("bea", settings.url_calendario_bea)]
    resumen, errores = {}, {}
    for nombre, url in fuentes:
        inicio = time.monotonic()
        try:
            eventos = sources.obtener_calendario(url, nombre, timeout=settings.http_timeout_s)
            nuevos = 0
            for e in eventos:
                existe = session.scalar(select(EventoCalendario).where(
                    EventoCalendario.fuente == e["fuente"], EventoCalendario.fecha == e["fecha"],
                    EventoCalendario.titulo == e["titulo"]))
                if existe is None:
                    session.add(EventoCalendario(**e)); nuevos += 1
            session.commit()
            detalle = f"{len(eventos)} eventos con fecha explicita, {nuevos} nuevos"
            if not eventos:
                detalle += " (la pagina no trajo fechas completas parseables; no se inventa ninguna)"
            resumen[nombre] = detalle
            registrar_fuente(session, f"calendario_{nombre}", True, detalle, round((time.monotonic()-inicio)*1000, 2))
        except Exception as exc:
            session.rollback()
            errores[nombre] = f"{type(exc).__name__}: {exc}"[:300]
            registrar_fuente(session, f"calendario_{nombre}", False, errores[nombre], round((time.monotonic()-inicio)*1000, 2))
        session.commit()
    if errores and not resumen:
        raise RuntimeError(f"Todos los calendarios fallaron: {errores}")
    return {"fuentes": resumen, "errores": errores}

def tarea_fcm(session, settings: Settings) -> dict:
    return enviar_pendientes(session, settings)

TAREAS = ("precios", "rss", "anomalias", "calendario", "fcm")
