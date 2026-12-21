"""Fase 52/70: Auto Trading y enviar/copiar señales (backend).

Paper y lectura de cuentas reales; ejecución con dinero real
BLOQUEADA por diseño hasta despliegue, credenciales validadas
sin retiro, autorización expresa y pruebas críticas aprobadas.
Las credenciales se cifran AES-256-GCM con clave maestra del
entorno del servidor (KMS externo queda como adaptador futuro);
nunca se devuelven ni se registran en logs/auditoría.
"""
from __future__ import annotations

import base64
import hashlib
import hmac
import json
import math
import os
import re
import time
import uuid
from datetime import datetime, timedelta, timezone
from typing import Any, Literal
from urllib.parse import urlparse

import httpx
from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from fastapi import APIRouter, Body, Depends, Header, HTTPException, Query, Request
from fastapi.responses import JSONResponse
from pydantic import BaseModel, Field
from sqlalchemy import Boolean, DateTime, Float, Integer, String, Text, UniqueConstraint
from sqlalchemy.orm import Mapped, mapped_column
from sqlalchemy import select

from .models import Base, ahora
from .security import exigir_token

EXCHANGES: dict[str, dict[str, Any]] = {
    "binance": {"nombre": "Binance", "spot": True, "futuros": True,
                "margen": True, "passphrase": False, "apal_max": 20,
                "docs": "https://developers.binance.com/docs"},
    "bitget": {"nombre": "Bitget", "spot": True, "futuros": True,
               "margen": True, "passphrase": True, "apal_max": 20,
               "docs": "https://www.bitget.com/api-doc/common/intro"},
    "bybit": {"nombre": "Bybit", "spot": True, "futuros": True,
              "margen": True, "passphrase": False, "apal_max": 20,
              "docs": "https://bybit-exchange.github.io/docs/v5/intro"},
    "bitso": {"nombre": "Bitso", "spot": True, "futuros": False,
              "margen": False, "passphrase": False, "apal_max": 1,
              "docs": "https://docs.bitso.com"},
}
EJECUCION_REAL_PERMITIDA = False


class TradingCuenta(Base):
    __tablename__ = "trading_cuentas"
    id: Mapped[int] = mapped_column(primary_key=True)
    exchange: Mapped[str] = mapped_column(String(30), unique=True, index=True)
    alias: Mapped[str] = mapped_column(String(120), default="")
    estado: Mapped[str] = mapped_column(String(40), default="sin_validar")
    permisos: Mapped[str] = mapped_column(Text, default="{}")
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)
    actualizado_en: Mapped[datetime] = mapped_column(
        DateTime(timezone=True), default=ahora, onupdate=ahora)


class TradingCredencial(Base):
    __tablename__ = "trading_credenciales"
    id: Mapped[int] = mapped_column(primary_key=True)
    exchange: Mapped[str] = mapped_column(String(30), unique=True, index=True)
    cifrado: Mapped[str] = mapped_column(Text)  # AES-GCM, nunca en claro
    ultimos4: Mapped[str] = mapped_column(String(8), default="")
    sin_retiro_confirmado: Mapped[bool] = mapped_column(Boolean, default=False)
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)


class TradingEstrategia(Base):
    __tablename__ = "trading_estrategias"
    id: Mapped[str] = mapped_column(String(80), primary_key=True)
    nombre: Mapped[str] = mapped_column(String(160))
    datos: Mapped[str] = mapped_column(Text, default="{}")
    activa: Mapped[bool] = mapped_column(Boolean, default=False)
    pausada: Mapped[bool] = mapped_column(Boolean, default=False)


class TradingOrden(Base):
    __tablename__ = "trading_ordenes"
    __table_args__ = (UniqueConstraint("client_order_id", name="uq_trading_client"),)
    id: Mapped[str] = mapped_column(String(80), primary_key=True)
    client_order_id: Mapped[str] = mapped_column(String(120), index=True)
    exchange: Mapped[str] = mapped_column(String(30))
    mercado: Mapped[str] = mapped_column(String(20), default="spot")
    simbolo: Mapped[str] = mapped_column(String(30), index=True)
    lado: Mapped[str] = mapped_column(String(10))
    tipo: Mapped[str] = mapped_column(String(30), default="market")
    estado: Mapped[str] = mapped_column(String(30), default="pendiente")
    precio: Mapped[float] = mapped_column(Float, default=0)
    monto_usd: Mapped[float] = mapped_column(Float, default=0)
    ejecutado_usd: Mapped[float] = mapped_column(Float, default=0)
    comision: Mapped[float] = mapped_column(Float, default=0)
    paper: Mapped[bool] = mapped_column(Boolean, default=True)
    motivo: Mapped[str] = mapped_column(Text, default="")
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)


class TradingPosicion(Base):
    __tablename__ = "trading_posiciones"
    id: Mapped[str] = mapped_column(String(80), primary_key=True)
    exchange: Mapped[str] = mapped_column(String(30))
    mercado: Mapped[str] = mapped_column(String(20), default="spot")
    simbolo: Mapped[str] = mapped_column(String(30), index=True)
    lado: Mapped[str] = mapped_column(String(10))
    precio_entrada: Mapped[float] = mapped_column(Float)
    cantidad: Mapped[float] = mapped_column(Float)
    monto_usd: Mapped[float] = mapped_column(Float)
    apalancamiento: Mapped[int] = mapped_column(Integer, default=1)
    stop_loss: Mapped[float | None] = mapped_column(Float, nullable=True)
    take_profit: Mapped[float | None] = mapped_column(Float, nullable=True)
    paper: Mapped[bool] = mapped_column(Boolean, default=True)
    abierta: Mapped[bool] = mapped_column(Boolean, default=True)
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)


class TradingConfig(Base):
    __tablename__ = "trading_config"
    clave: Mapped[str] = mapped_column(String(80), primary_key=True)
    valor: Mapped[str] = mapped_column(Text, default="{}")


class TradingAuditoria(Base):
    __tablename__ = "trading_auditoria"
    id: Mapped[int] = mapped_column(primary_key=True)
    tipo: Mapped[str] = mapped_column(String(60), index=True)
    detalle: Mapped[str] = mapped_column(Text, default="")
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)


class ConectarIn(BaseModel):
    exchange: str
    api_key: str = Field(min_length=4, max_length=512)
    api_secret: str = Field(min_length=4, max_length=512)
    passphrase: str = Field(default="", max_length=512)
    alias: str = Field(default="", max_length=120)
    sin_retiro_confirmado: bool = False


class ExchangeIn(BaseModel):
    exchange: str


class EstrategiaIn(BaseModel):
    id: str | None = None
    nombre: str = Field(min_length=1, max_length=160)
    datos: dict[str, Any] = Field(default_factory=dict)


class OrdenIn(BaseModel):
    client_order_id: str = Field(min_length=1, max_length=120)
    exchange: str = "binance"
    mercado: Literal["spot", "futuros", "margen"] = "spot"
    simbolo: str = Field(min_length=1, max_length=30)
    lado: Literal["long", "short"] = "long"
    tipo: Literal["market", "limit", "stop_loss", "take_profit",
                  "stop_limit", "trailing_stop", "oco"] = "market"
    precio: float = Field(gt=0)
    monto_usd: float = Field(gt=0)
    stop_loss: float | None = None
    take_profit: float | None = None
    apalancamiento: int = Field(default=1, ge=1, le=125)
    paper: bool = True
    confirmado: bool = False


class SenalIn(BaseModel):
    simbolo: str = "BTC"
    serie: list[float] = Field(min_length=20, max_length=5000)
    precio: float = Field(gt=0)


class BacktestIn(BaseModel):
    serie: list[float] = Field(min_length=30, max_length=10000)
    capital: float = Field(default=10000, gt=0)
    riesgo_pct: float = Field(default=1, gt=0, le=10)
    comision_pct: float = Field(default=0.1, ge=0, le=5)
    deslizamiento_pct: float = Field(default=0.02, ge=0, le=5)
    funding_pct: float = Field(default=0, ge=0, le=5)


class ConfigIn(BaseModel):
    datos: dict[str, Any]


def _clave_maestra() -> bytes:
    valor = os.environ.get("TRADING_MASTER_KEY", "")
    if not valor:
        raise HTTPException(503, "Servidor sin TRADING_MASTER_KEY: "
                            "no se guardan credenciales")
    try:
        crudo = base64.b64decode(valor, validate=True)
        if len(crudo) == 32:
            return crudo
    except Exception:
        pass
    return hashlib.sha256(valor.encode()).digest()


def cifrar_credencial(datos: dict[str, str]) -> str:
    aes = AESGCM(_clave_maestra())
    nonce = os.urandom(12)
    cifrado = aes.encrypt(nonce, json.dumps(datos).encode(), b"trading52")
    return base64.b64encode(nonce + cifrado).decode()


def descifrar_credencial(texto: str) -> dict[str, str]:
    crudo = base64.b64decode(texto)
    aes = AESGCM(_clave_maestra())
    return json.loads(aes.decrypt(crudo[:12], crudo[12:], b"trading52"))


def _exchange(nombre: str) -> str:
    clave = nombre.strip().lower()
    if clave not in EXCHANGES:
        raise HTTPException(404, f"Exchange no soportado: {nombre}")
    return clave


def _auditar(s, tipo: str, detalle: str) -> None:
    # Nunca secretos: solo tipo de evento y contexto no sensible.
    s.add(TradingAuditoria(tipo=tipo, detalle=detalle[:1000]))


def _config(s, clave: str, defecto: dict) -> dict:
    fila = s.get(TradingConfig, clave)
    if fila is None:
        return dict(defecto)
    try:
        return {**defecto, **json.loads(fila.valor)}
    except Exception:
        return dict(defecto)


def _guardar_config(s, clave: str, datos: dict) -> dict:
    fila = s.get(TradingConfig, clave)
    if fila is None:
        fila = TradingConfig(clave=clave); s.add(fila)
    fila.valor = json.dumps(datos)
    return datos


def evaluar_riesgo(riesgo: dict, orden: OrdenIn, abiertas: int,
                   exposicion: float, kill: bool) -> list[str]:
    motivos = []
    if kill:
        motivos.append("Kill Switch activo")
    if orden.mercado == "spot" and orden.lado == "short":
        motivos.append("Spot no admite SHORT sin margen")
    if orden.apalancamiento > int(riesgo.get("limite_apalancamiento", 3)):
        motivos.append("Apalancamiento sobre el límite autorizado")
    if orden.apalancamiento > 1 and not orden.stop_loss:
        motivos.append("Stop-Loss obligatorio con apalancamiento")
    if abiertas >= int(riesgo.get("max_simultaneas", 5)):
        motivos.append("Máximo de operaciones simultáneas")
    capital = float(riesgo.get("capital_total", 10000))
    if exposicion + orden.monto_usd > capital * float(
            riesgo.get("exposicion_max_pct", 50)) / 100:
        motivos.append("Exposición máxima superada")
    if orden.stop_loss:
        riesgo_usd = orden.monto_usd * abs(orden.precio - orden.stop_loss) / orden.precio
        if riesgo_usd > capital * float(riesgo.get("riesgo_operacion_pct", 1)) / 100:
            motivos.append("Riesgo por operación superado")
    cap = EXCHANGES[orden.exchange]
    if orden.mercado == "futuros" and not cap["futuros"]:
        motivos.append("El exchange no declara futuros")
    if orden.mercado == "margen" and not cap["margen"]:
        motivos.append("El exchange no declara margen")
    return motivos


def backtest(datos: BacktestIn) -> dict:
    s = [x for x in datos.serie if x > 0]
    equity = pico = datos.capital; dd = 0.0
    dentro = False; entrada = monto = 0.0; pnls: list[float] = []
    for i in range(20, len(s)):
        corta = sum(s[i-7:i]) / 7; larga = sum(s[i-20:i]) / 20
        if not dentro and corta > larga:
            dentro = True; entrada = s[i] * (1 + datos.deslizamiento_pct / 100)
            monto = equity * datos.riesgo_pct / 100 * 10
        elif dentro and (corta < larga or i == len(s) - 1):
            salida = s[i] * (1 - datos.deslizamiento_pct / 100)
            pnl = monto * (salida - entrada) / entrada - monto * (
                datos.comision_pct * 2 + datos.funding_pct) / 100
            pnls.append(pnl); equity += pnl; dentro = False
            pico = max(pico, equity)
            dd = max(dd, (pico - equity) / pico * 100 if pico else 0)
    ganancias = [p for p in pnls if p > 0]; perdidas = [p for p in pnls if p < 0]
    return {"operaciones": len(pnls),
            "win_rate": len(ganancias) * 100 / len(pnls) if pnls else 0,
            "profit_factor": (sum(ganancias) / abs(sum(perdidas))
                              if perdidas else (999 if ganancias else 0)),
            "expectativa": sum(pnls) / len(pnls) if pnls else 0,
            "beneficio_neto": sum(pnls), "drawdown_max_pct": dd,
            "nota": "Histórico con costes; no garantiza rendimiento futuro"}


def _firmar(exchange: str, cred: dict[str, str]) -> tuple[str, dict[str, str]]:
    """Petición firmada de SOLO LECTURA (cuenta/balances)."""
    key, secret = cred["api_key"], cred["api_secret"]
    ts = str(int(time.time() * 1000))
    if exchange == "binance":
        query = f"timestamp={ts}&recvWindow=10000"
        firma = hmac.new(secret.encode(), query.encode(), hashlib.sha256).hexdigest()
        return (f"https://api.binance.com/api/v3/account?{query}&signature={firma}",
                {"X-MBX-APIKEY": key})
    if exchange == "bybit":
        query = "accountType=UNIFIED"; recv = "10000"
        firma = hmac.new(secret.encode(), f"{ts}{key}{recv}{query}".encode(),
                         hashlib.sha256).hexdigest()
        return (f"https://api.bybit.com/v5/account/wallet-balance?{query}",
                {"X-BAPI-API-KEY": key, "X-BAPI-TIMESTAMP": ts,
                 "X-BAPI-RECV-WINDOW": recv, "X-BAPI-SIGN": firma})
    if exchange == "bitget":
        ruta = "/api/v2/spot/account/assets"
        firma = base64.b64encode(hmac.new(
            secret.encode(), f"{ts}GET{ruta}".encode(), hashlib.sha256).digest()).decode()
        return ("https://api.bitget.com" + ruta,
                {"ACCESS-KEY": key, "ACCESS-SIGN": firma,
                 "ACCESS-TIMESTAMP": ts,
                 "ACCESS-PASSPHRASE": cred.get("passphrase", "")})
    # Bitso
    ruta = "/v3/balance/"; nonce = ts
    firma = hmac.new(secret.encode(), f"{nonce}GET{ruta}".encode(),
                     hashlib.sha256).hexdigest()
    return ("https://api.bitso.com" + ruta,
            {"Authorization": f"Bitso {key}:{nonce}:{firma}"})


def _mercado_publico(exchange: str, simbolo: str) -> dict:
    par = simbolo.upper().replace("/", "")
    if not par.endswith(("USDT", "MXN")):
        par += "USDT"
    urls = {
        "binance": f"https://api.binance.com/api/v3/ticker/price?symbol={par}",
        "bybit": f"https://api.bybit.com/v5/market/tickers?category=spot&symbol={par}",
        "bitget": f"https://api.bitget.com/api/v2/spot/market/tickers?symbol={par}",
        "bitso": f"https://api.bitso.com/v3/ticker/?book={simbolo.lower()}_mxn",
    }
    with httpx.Client(timeout=15) as cliente:
        r = cliente.get(urls[exchange], headers={"Accept": "application/json"})
        r.raise_for_status(); j = r.json()
    precio = {
        "binance": float(j["price"]),
        "bybit": float(j["result"]["list"][0]["lastPrice"]),
        "bitget": float(j["data"][0]["lastPr"]),
        "bitso": float(j["payload"]["last"]),
    }[exchange]
    return {"exchange": exchange, "simbolo": simbolo.upper(),
            "precio": precio, "fuente": urls[exchange]}


def crear_router_trading() -> APIRouter:
    router = APIRouter(prefix="/api/v1/trading", tags=["trading"],
                       dependencies=[Depends(exigir_token)])

    def sesion(request: Request):
        with request.app.state.session_factory() as s:
            yield s

    @router.get("/exchanges")
    def exchanges(s=Depends(sesion)):
        cuentas = {c.exchange: c for c in s.scalars(select(TradingCuenta))}
        return {"exchanges": [
            {**cap, "id": clave,
             "estado": cuentas[clave].estado if clave in cuentas else "sin_conectar",
             "ejecucion_real": "BLOQUEADA"}
            for clave, cap in EXCHANGES.items()]}

    @router.post("/exchanges/connect")
    def conectar(datos: ConectarIn, s=Depends(sesion)):
        clave = _exchange(datos.exchange)
        if EXCHANGES[clave]["passphrase"] and not datos.passphrase:
            raise HTTPException(422, "Este exchange requiere passphrase")
        if not datos.sin_retiro_confirmado:
            raise HTTPException(422, "Confirma que la clave NO tiene permiso de retiro")
        cifrado = cifrar_credencial({"api_key": datos.api_key,
            "api_secret": datos.api_secret, "passphrase": datos.passphrase})
        cred = s.scalar(select(TradingCredencial).where(
            TradingCredencial.exchange == clave))
        if cred is None:
            cred = TradingCredencial(exchange=clave, cifrado=cifrado); s.add(cred)
        cred.cifrado = cifrado; cred.ultimos4 = datos.api_key[-4:]
        cred.sin_retiro_confirmado = True
        cuenta = s.scalar(select(TradingCuenta).where(
            TradingCuenta.exchange == clave))
        if cuenta is None:
            cuenta = TradingCuenta(exchange=clave); s.add(cuenta)
        cuenta.alias = datos.alias; cuenta.estado = "sin_validar"
        _auditar(s, "credencial_guardada", clave); s.commit()
        return {"ok": True, "exchange": clave, "estado": "sin_validar",
                "clave": "····" + datos.api_key[-4:],
                "ejecucion_real": "BLOQUEADA"}

    @router.delete("/exchanges/{exchange}")
    def desconectar(exchange: str, s=Depends(sesion)):
        clave = _exchange(exchange)
        cred = s.scalar(select(TradingCredencial).where(
            TradingCredencial.exchange == clave))
        if cred:
            s.delete(cred)
        cuenta = s.scalar(select(TradingCuenta).where(
            TradingCuenta.exchange == clave))
        if cuenta:
            cuenta.estado = "revocada"
        _auditar(s, "credencial_revocada", clave); s.commit()
        return {"ok": True, "exchange": clave, "estado": "revocada"}

    def _validar(s, exchange: str) -> dict:
        clave = _exchange(exchange)
        cred = s.scalar(select(TradingCredencial).where(
            TradingCredencial.exchange == clave))
        if cred is None:
            raise HTTPException(404, "Sin credenciales guardadas para este exchange")
        datos = descifrar_credencial(cred.cifrado)
        url, headers = _firmar(clave, datos)
        try:
            with httpx.Client(timeout=15) as cliente:
                r = cliente.get(url, headers=headers)
            ok = 200 <= r.status_code < 300
            detalle = "Cuenta leída correctamente" if ok else \
                f"El exchange respondió {r.status_code}; revisa permisos/IP"
        except Exception as ex:
            ok = False; detalle = f"Sin conexión: {type(ex).__name__}"
        cuenta = s.scalar(select(TradingCuenta).where(
            TradingCuenta.exchange == clave))
        if cuenta:
            cuenta.estado = "validada_lectura" if ok else "error_validacion"
            cuenta.permisos = json.dumps({"lectura": ok, "retiro": False,
                                          "trading_real": "BLOQUEADA"})
        _auditar(s, "validacion", f"{clave}: {detalle}"); s.commit()
        return {"exchange": clave, "ok": ok, "detalle": detalle,
                "permisos": {"lectura": ok, "retiro": False,
                             "trading_real": "BLOQUEADA"}}

    @router.post("/exchanges/validate")
    def validar(datos: ExchangeIn, s=Depends(sesion)):
        return _validar(s, datos.exchange)

    @router.get("/exchanges/capabilities")
    def capacidades(exchange: str = Query(...)):
        clave = _exchange(exchange)
        return {"exchange": clave, **EXCHANGES[clave],
                "ordenes_reales": "BLOQUEADAS",
                "websocket": "PRÓXIMAMENTE en backend desplegado"}

    @router.get("/balances")
    def balances(exchange: str = Query(...), s=Depends(sesion)):
        resultado = _validar(s, exchange)
        if not resultado["ok"]:
            raise HTTPException(502, resultado["detalle"])
        return {"exchange": exchange, "lectura_ok": True,
                "nota": "Balances leídos del exchange; no se inventan saldos"}

    @router.get("/markets")
    def mercados(exchange: str = Query("binance"),
                 simbolo: str = Query("BTC")):
        clave = _exchange(exchange)
        try:
            return _mercado_publico(clave, simbolo)
        except Exception as ex:
            raise HTTPException(502, f"Mercado público no disponible: "
                                f"{type(ex).__name__}")

    @router.get("/strategies")
    def estrategias(s=Depends(sesion)):
        return {"estrategias": [
            {"id": e.id, "nombre": e.nombre, "activa": e.activa,
             "pausada": e.pausada, "datos": json.loads(e.datos or "{}")}
            for e in s.scalars(select(TradingEstrategia))]}

    @router.post("/strategies")
    def crear_estrategia(datos: EstrategiaIn, s=Depends(sesion)):
        eid = datos.id or uuid.uuid4().hex[:16]
        fila = s.get(TradingEstrategia, eid)
        if fila is None:
            fila = TradingEstrategia(id=eid, nombre=datos.nombre); s.add(fila)
        fila.nombre = datos.nombre; fila.datos = json.dumps(datos.datos)
        _auditar(s, "estrategia", eid); s.commit()
        return {"id": eid, "nombre": fila.nombre, "activa": fila.activa}

    @router.post("/strategies/{eid}/activate")
    def activar_estrategia(eid: str, s=Depends(sesion)):
        fila = s.get(TradingEstrategia, eid)
        if fila is None:
            raise HTTPException(404, "Estrategia no encontrada")
        fila.activa = True; fila.pausada = False
        _auditar(s, "estrategia_activa_paper", eid); s.commit()
        return {"id": eid, "activa": True, "alcance": "paper"}

    @router.post("/strategies/{eid}/pause")
    def pausar_estrategia(eid: str, s=Depends(sesion)):
        fila = s.get(TradingEstrategia, eid)
        if fila is None:
            raise HTTPException(404, "Estrategia no encontrada")
        fila.pausada = True; s.commit()
        return {"id": eid, "pausada": True}

    @router.delete("/strategies/{eid}")
    def borrar_estrategia(eid: str, s=Depends(sesion)):
        fila = s.get(TradingEstrategia, eid)
        if fila:
            s.delete(fila); s.commit()
        return {"ok": True, "id": eid}

    @router.post("/signals")
    def senal(datos: SenalIn):
        serie = [x for x in datos.serie if x > 0]
        if len(serie) < 20:
            raise HTTPException(422, "Serie insuficiente")
        corta = sum(serie[-7:]) / 7; larga = sum(serie[-20:]) / 20
        direccion = "LONG" if corta > larga else "SHORT" if corta < larga else "NEUTRAL"
        distancia = datos.precio * 0.02
        return {"simbolo": datos.simbolo.upper(), "direccion": direccion,
                "precio": datos.precio,
                "stop_loss": datos.precio - distancia if direccion != "SHORT"
                    else datos.precio + distancia,
                "take_profit": datos.precio + distancia * 2 if direccion != "SHORT"
                    else datos.precio - distancia * 2,
                "confianza_informativa": 60 if direccion != "NEUTRAL" else 40,
                "nota": "La confianza no es probabilidad de beneficio; "
                        "el motor de riesgo puede rechazar"}

    @router.get("/orders")
    def ordenes(s=Depends(sesion)):
        return {"ordenes": [_orden(o) for o in s.scalars(
            select(TradingOrden).order_by(TradingOrden.creado_en.desc()))]}

    @router.post("/orders")
    def crear_orden(datos: OrdenIn, s=Depends(sesion)):
        datos.exchange = _exchange(datos.exchange)
        existente = s.scalar(select(TradingOrden).where(
            TradingOrden.client_order_id == datos.client_order_id))
        if existente:
            return {**_orden(existente), "duplicada_evitada": True}
        if not datos.paper:
            _auditar(s, "orden_real_bloqueada", datos.exchange); s.commit()
            raise HTTPException(403, "Dinero real BLOQUEADO: falta despliegue, "
                "validación sin retiro, autorización por exchange/modalidad "
                "y pruebas críticas aprobadas")
        riesgo = _config(s, "riesgo", {"capital_total": 10000,
            "riesgo_operacion_pct": 1, "exposicion_max_pct": 50,
            "max_simultaneas": 5, "limite_apalancamiento": 3})
        abiertas = list(s.scalars(select(TradingPosicion).where(
            TradingPosicion.abierta.is_(True))))
        kill = bool(_config(s, "kill", {"activo": False}).get("activo"))
        motivos = evaluar_riesgo(riesgo, datos, len(abiertas),
            sum(p.monto_usd for p in abiertas), kill)
        oid = uuid.uuid4().hex[:20]
        orden = TradingOrden(id=oid, client_order_id=datos.client_order_id,
            exchange=datos.exchange, mercado=datos.mercado,
            simbolo=datos.simbolo.upper(), lado=datos.lado, tipo=datos.tipo,
            precio=datos.precio, monto_usd=datos.monto_usd, paper=True)
        if motivos:
            orden.estado = "rechazada"; orden.motivo = "; ".join(motivos)
            s.add(orden); _auditar(s, "orden_rechazada", orden.motivo)
            s.commit(); return _orden(orden)
        if datos.tipo != "market":
            orden.estado = "pendiente"; orden.motivo = "Paper pendiente de precio"
            s.add(orden); s.commit(); return _orden(orden)
        comision = datos.monto_usd * 0.001
        orden.estado = "ejecutada"; orden.ejecutado_usd = datos.monto_usd
        orden.comision = comision
        orden.motivo = "Paper ejecutada al precio aportado por la app"
        s.add(orden)
        s.add(TradingPosicion(id="pos-" + oid, exchange=datos.exchange,
            mercado=datos.mercado, simbolo=datos.simbolo.upper(),
            lado=datos.lado, precio_entrada=datos.precio,
            cantidad=datos.monto_usd / datos.precio,
            monto_usd=datos.monto_usd, apalancamiento=datos.apalancamiento,
            stop_loss=datos.stop_loss, take_profit=datos.take_profit))
        _auditar(s, "orden_paper", f"{datos.simbolo} {datos.lado}")
        s.commit(); return _orden(orden)

    @router.get("/orders/{oid}")
    def orden(oid: str, s=Depends(sesion)):
        fila = s.get(TradingOrden, oid)
        if fila is None:
            raise HTTPException(404, "Orden no encontrada")
        return _orden(fila)

    @router.delete("/orders/{oid}")
    def cancelar_orden(oid: str, s=Depends(sesion)):
        fila = s.get(TradingOrden, oid)
        if fila is None:
            raise HTTPException(404, "Orden no encontrada")
        if fila.estado == "pendiente":
            fila.estado = "cancelada"; fila.motivo = "Cancelada por el usuario"
            s.commit()
        return _orden(fila)

    @router.get("/positions")
    def posiciones(s=Depends(sesion)):
        return {"posiciones": [_posicion(p) for p in s.scalars(
            select(TradingPosicion).where(TradingPosicion.abierta.is_(True)))]}

    @router.post("/positions/{pid}/close")
    def cerrar_posicion(pid: str, datos: ConfigIn, s=Depends(sesion)):
        fila = s.get(TradingPosicion, pid)
        if fila is None or not fila.abierta:
            raise HTTPException(404, "Posición no abierta")
        precio = float(datos.datos.get("precio", 0))
        if precio <= 0:
            raise HTTPException(422, "Precio de cierre requerido")
        fraccion = min(1.0, max(0.01, float(datos.datos.get("fraccion", 1))))
        dir_ = 1 if fila.lado == "long" else -1
        pnl = fila.cantidad * fraccion * (precio - fila.precio_entrada) * dir_
        comision = fila.monto_usd * fraccion * 0.001
        if fraccion >= 0.999:
            fila.abierta = False
        else:
            fila.cantidad *= 1 - fraccion; fila.monto_usd *= 1 - fraccion
        _auditar(s, "cierre_paper", fila.simbolo); s.commit()
        return {"id": pid, "pnl": pnl - comision, "comision": comision,
                "cerrada": not fila.abierta}

    @router.get("/risk")
    def riesgo(s=Depends(sesion)):
        return _config(s, "riesgo", {"capital_total": 10000,
            "riesgo_operacion_pct": 1, "perdida_diaria_pct": 3,
            "perdida_semanal_pct": 6, "perdida_mensual_pct": 10,
            "drawdown_max_pct": 15, "max_simultaneas": 5,
            "exposicion_max_pct": 50, "limite_apalancamiento": 3})

    @router.put("/risk")
    def guardar_riesgo(datos: ConfigIn, s=Depends(sesion)):
        actual = riesgo(s); actual.update(datos.datos)
        _guardar_config(s, "riesgo", actual)
        _auditar(s, "riesgo", "actualizado"); s.commit(); return actual

    @router.get("/leverage")
    def apalancamiento(s=Depends(sesion)):
        r = riesgo(s)
        return {"limite_global": r.get("limite_apalancamiento", 3),
                "inicial_sistema": 3, "spot": 1,
                "nota": "El efectivo es el menor entre usuario, sistema, "
                        "exchange e instrumento"}

    @router.put("/leverage")
    def guardar_apalancamiento(datos: ConfigIn, s=Depends(sesion)):
        limite = int(datos.datos.get("limite_global", 3))
        if limite < 1 or limite > 20:
            raise HTTPException(422, "Límite entre 1x y 20x")
        r = riesgo(s); r["limite_apalancamiento"] = limite
        _guardar_config(s, "riesgo", r); s.commit()
        return {"limite_global": limite}

    @router.get("/paper")
    def paper(s=Depends(sesion)):
        ordenes_ = list(s.scalars(select(TradingOrden).where(
            TradingOrden.paper.is_(True))))
        return {"paper": True, "ordenes": len(ordenes_),
                "ejecutadas": sum(1 for o in ordenes_ if o.estado == "ejecutada"),
                "comisiones": sum(o.comision for o in ordenes_),
                "posiciones_abiertas": len(list(s.scalars(
                    select(TradingPosicion).where(
                        TradingPosicion.abierta.is_(True)))))}

    @router.post("/backtesting")
    def ejecutar_backtest(datos: BacktestIn):
        return backtest(datos)

    @router.get("/statistics")
    def estadisticas(s=Depends(sesion)):
        return paper(s)

    @router.get("/authorization")
    def autorizacion(s=Depends(sesion)):
        return _config(s, "autorizacion", {"infra_real": False,
            "autorizado": False, "ejecucion_real": "BLOQUEADA"})

    @router.put("/authorization")
    def guardar_autorizacion(datos: ConfigIn, s=Depends(sesion)):
        valor = {"infra_real": bool(datos.datos.get("infra_real", False)),
                 "autorizado": bool(datos.datos.get("autorizado", False)),
                 "ejecucion_real": "BLOQUEADA"}
        _guardar_config(s, "autorizacion", valor)
        _auditar(s, "autorizacion", str(valor)); s.commit(); return valor

    @router.post("/emergency-stop")
    def emergency_stop(datos: ConfigIn, s=Depends(sesion)):
        activo = bool(datos.datos.get("activo", True))
        _guardar_config(s, "kill", {"activo": activo,
            "politica": datos.datos.get("politica", "proteger")})
        canceladas = 0
        if activo:
            for o in s.scalars(select(TradingOrden).where(
                    TradingOrden.estado == "pendiente")):
                o.estado = "cancelada"; o.motivo = "Kill Switch"; canceladas += 1
        _auditar(s, "kill_switch", str(activo)); s.commit()
        return {"kill_switch": activo, "ordenes_canceladas": canceladas}

    @router.get("/audit")
    def auditoria(s=Depends(sesion)):
        return {"eventos": [
            {"id": a.id, "tipo": a.tipo, "detalle": a.detalle,
             "creado_en": a.creado_en.isoformat() if a.creado_en else None}
            for a in s.scalars(select(TradingAuditoria).order_by(
                TradingAuditoria.id.desc()).limit(200))]}

    _registrar_rutas_senales(router, sesion)  # fase 70
    return router


def _orden(o: TradingOrden) -> dict:
    return {"id": o.id, "client_order_id": o.client_order_id,
            "exchange": o.exchange, "mercado": o.mercado,
            "simbolo": o.simbolo, "lado": o.lado, "tipo": o.tipo,
            "estado": o.estado, "precio": o.precio,
            "monto_usd": o.monto_usd, "ejecutado_usd": o.ejecutado_usd,
            "comision": o.comision, "paper": o.paper, "motivo": o.motivo}


def _posicion(p: TradingPosicion) -> dict:
    return {"id": p.id, "exchange": p.exchange, "mercado": p.mercado,
            "simbolo": p.simbolo, "lado": p.lado,
            "precio_entrada": p.precio_entrada, "cantidad": p.cantidad,
            "monto_usd": p.monto_usd, "apalancamiento": p.apalancamiento,
            "stop_loss": p.stop_loss, "take_profit": p.take_profit,
            "paper": p.paper, "abierta": p.abierta}


# ---------------------------------------------------------------------------
# Fase 70: Enviar y copiar señales.
# - Proveedores autorizados crean señales LONG/SHORT validadas y con
#   vencimiento; se aprueban/rechazan/cancelan y caducan solas (perezoso).
# - Copiar una señal NUNCA crea una orden real: como máximo una solicitud
#   paper pendiente (sujeta al motor de riesgo) o un registro bloqueado.
# - Distribuir a telegram/webhook/api NO simula envíos: sin conector real
#   configurado cada intento queda "no_enviado" con su motivo.
# - Secretos de destino cifrados con cifrar_credencial (AES-256-GCM);
#   nunca se devuelven ni entran en historial/auditoría.
# El POST /signals informativo de la fase 52 se conserva; la creación de
# señales persistentes va en POST /signals/crear (alias /create).
# ---------------------------------------------------------------------------

class SenalProveedor(Base):
    __tablename__ = "senal_proveedores"
    id: Mapped[str] = mapped_column(String(80), primary_key=True)
    nombre: Mapped[str] = mapped_column(String(160), unique=True, index=True)
    descripcion: Mapped[str] = mapped_column(Text, default="")
    autorizado: Mapped[bool] = mapped_column(Boolean, default=False)
    activo: Mapped[bool] = mapped_column(Boolean, default=True)
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)
    actualizado_en: Mapped[datetime] = mapped_column(
        DateTime(timezone=True), default=ahora, onupdate=ahora)


class SenalDestino(Base):
    __tablename__ = "senal_destinos"
    id: Mapped[str] = mapped_column(String(80), primary_key=True)
    nombre: Mapped[str] = mapped_column(String(160), unique=True, index=True)
    tipo: Mapped[str] = mapped_column(String(20))  # telegram|webhook|api
    destino: Mapped[str] = mapped_column(String(1000))  # chat_id o URL, sin secreto
    secreto_cifrado: Mapped[str | None] = mapped_column(Text, nullable=True)
    secreto_ultimos4: Mapped[str] = mapped_column(String(8), default="")
    activo: Mapped[bool] = mapped_column(Boolean, default=True)
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)
    actualizado_en: Mapped[datetime] = mapped_column(
        DateTime(timezone=True), default=ahora, onupdate=ahora)


class SenalTrading(Base):
    __tablename__ = "senal_senales"
    __table_args__ = (UniqueConstraint("clave_idempotencia",
                                       name="uq_senal_idempotencia"),)
    id: Mapped[str] = mapped_column(String(80), primary_key=True)
    clave_idempotencia: Mapped[str] = mapped_column(String(120), index=True)
    huella: Mapped[str] = mapped_column(String(64), default="")
    proveedor_id: Mapped[str] = mapped_column(String(80), index=True)
    simbolo: Mapped[str] = mapped_column(String(30), index=True)
    direccion: Mapped[str] = mapped_column(String(10))  # LONG|SHORT
    mercado: Mapped[str] = mapped_column(String(20), default="futuros")
    exchange: Mapped[str] = mapped_column(String(30), default="binance")
    entrada: Mapped[float] = mapped_column(Float)
    stop_loss: Mapped[float] = mapped_column(Float)
    take_profits: Mapped[str] = mapped_column(Text, default="[]")  # JSON [float]
    apalancamiento: Mapped[int] = mapped_column(Integer, default=1)
    riesgo_pct: Mapped[float] = mapped_column(Float, default=1)
    nota: Mapped[str] = mapped_column(Text, default="")
    estado: Mapped[str] = mapped_column(
        String(30), default="pendiente", index=True)
    # pendiente|aprobada|rechazada|cancelada|vencida
    motivo_estado: Mapped[str] = mapped_column(Text, default="")
    vence_en: Mapped[datetime] = mapped_column(DateTime(timezone=True))
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)
    actualizado_en: Mapped[datetime] = mapped_column(
        DateTime(timezone=True), default=ahora, onupdate=ahora)


class SenalEnvio(Base):
    __tablename__ = "senal_envios"
    __table_args__ = (UniqueConstraint("senal_id", "destino_id",
                                       name="uq_senal_envio_destino"),)
    id: Mapped[str] = mapped_column(String(80), primary_key=True)
    senal_id: Mapped[str] = mapped_column(String(80), index=True)
    destino_id: Mapped[str] = mapped_column(String(80), index=True)
    destino_nombre: Mapped[str] = mapped_column(String(160), default="")
    tipo: Mapped[str] = mapped_column(String(20))
    estado: Mapped[str] = mapped_column(String(30), default="no_enviado")
    motivo: Mapped[str] = mapped_column(Text, default="")
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)


class SenalHistorial(Base):
    __tablename__ = "senal_historial"
    id: Mapped[int] = mapped_column(primary_key=True)
    senal_id: Mapped[str | None] = mapped_column(String(80), nullable=True, index=True)
    entidad: Mapped[str] = mapped_column(String(30), index=True)
    entidad_id: Mapped[str] = mapped_column(String(80), index=True)
    evento: Mapped[str] = mapped_column(String(60), index=True)
    detalle: Mapped[str] = mapped_column(Text, default="")  # nunca secretos
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)


class ProveedorIn(BaseModel):
    id: str | None = Field(default=None, max_length=80)
    nombre: str = Field(min_length=1, max_length=160)
    descripcion: str = Field(default="", max_length=1000)
    autorizado: bool = False
    activo: bool = True


class ProveedorActualizarIn(BaseModel):
    nombre: str | None = Field(default=None, min_length=1, max_length=160)
    descripcion: str | None = Field(default=None, max_length=1000)
    autorizado: bool | None = None
    activo: bool | None = None


class DestinoIn(BaseModel):
    id: str | None = Field(default=None, max_length=80)
    nombre: str = Field(min_length=1, max_length=160)
    tipo: Literal["telegram", "webhook", "api"]
    destino: str = Field(min_length=1, max_length=1000)
    secreto: str | None = Field(default=None, max_length=512)
    activo: bool = True


class DestinoActualizarIn(BaseModel):
    nombre: str | None = Field(default=None, min_length=1, max_length=160)
    tipo: Literal["telegram", "webhook", "api"] | None = None
    destino: str | None = Field(default=None, min_length=1, max_length=1000)
    secreto: str | None = Field(default=None, max_length=512)
    borrar_secreto: bool = False
    activo: bool | None = None


class SenalCrearIn(BaseModel):
    clave_idempotencia: str | None = Field(default=None, min_length=8,
                                           max_length=120)
    proveedor_id: str = Field(min_length=1, max_length=80)
    simbolo: str = Field(min_length=2, max_length=30)
    direccion: Literal["LONG", "SHORT"]
    mercado: Literal["spot", "futuros", "margen"] = "futuros"
    exchange: str = "binance"
    entrada: float = Field(gt=0)
    stop_loss: float = Field(gt=0)
    take_profits: list[float] = Field(min_length=1, max_length=10)
    apalancamiento: int = Field(default=1, ge=1, le=20)
    riesgo_pct: float = Field(default=1, gt=0, le=10)
    nota: str = Field(default="", max_length=1000)
    vence_en: datetime | None = None
    vigencia_minutos: int | None = Field(default=None, ge=1, le=43200)


class MotivoIn(BaseModel):
    motivo: str = Field(default="", max_length=1000)


class CopiaIn(BaseModel):
    modo: Literal["paper", "real"] = "paper"
    monto_usd: float = Field(default=100, gt=0)
    exchange: str | None = None
    clave_idempotencia: str | None = Field(default=None, min_length=8,
                                           max_length=120)


class DistribuirIn(BaseModel):
    destino_ids: list[str] | None = Field(default=None, max_length=100)


def _aware(dt: datetime | None) -> datetime | None:
    if dt is None:
        return None
    return dt if dt.tzinfo else dt.replace(tzinfo=timezone.utc)


def _hist(s, entidad: str, entidad_id: str, evento: str, detalle: str,
          senal_id: str | None = None) -> None:
    s.add(SenalHistorial(senal_id=senal_id, entidad=entidad,
                         entidad_id=entidad_id, evento=evento,
                         detalle=detalle[:1000]))
    _auditar(s, f"senal_{evento}"[:60], detalle)


def _proveedor_dict(p: SenalProveedor) -> dict:
    return {"id": p.id, "nombre": p.nombre, "descripcion": p.descripcion,
            "autorizado": p.autorizado, "activo": p.activo,
            "creado_en": _aware(p.creado_en).isoformat() if p.creado_en else None}


def _destino_dict(d: SenalDestino) -> dict:
    return {"id": d.id, "nombre": d.nombre, "tipo": d.tipo,
            "destino": d.destino, "activo": d.activo,
            "tiene_secreto": bool(d.secreto_cifrado),
            "secreto": ("····" + d.secreto_ultimos4) if d.secreto_cifrado else None,
            "conector_real": False,
            "nota_envio": "Sin conector real: los envíos quedan no_enviado, "
                          "nunca se simulan"}


def _senal_dict(x: SenalTrading) -> dict:
    tps = json.loads(x.take_profits or "[]")
    riesgo = abs(x.entrada - x.stop_loss)
    rr = (abs(tps[0] - x.entrada) / riesgo) if tps and riesgo else None
    vence = _aware(x.vence_en)
    return {"id": x.id, "proveedor_id": x.proveedor_id, "simbolo": x.simbolo,
            "direccion": x.direccion, "mercado": x.mercado,
            "exchange": x.exchange, "entrada": x.entrada,
            "stop_loss": x.stop_loss, "take_profits": tps,
            "apalancamiento": x.apalancamiento, "riesgo_pct": x.riesgo_pct,
            "ratio_riesgo_beneficio_tp1": round(rr, 4) if rr else None,
            "nota": x.nota, "estado": x.estado,
            "motivo_estado": x.motivo_estado,
            "vence_en": vence.isoformat() if vence else None,
            "creado_en": _aware(x.creado_en).isoformat() if x.creado_en else None,
            "ejecutable": x.estado == "aprobada" and bool(vence)
                          and vence > ahora(),
            "ejecucion_real": "BLOQUEADA"}


def _envio_dict(e: SenalEnvio) -> dict:
    return {"id": e.id, "senal_id": e.senal_id, "destino_id": e.destino_id,
            "destino_nombre": e.destino_nombre, "tipo": e.tipo,
            "estado": e.estado, "motivo": e.motivo,
            "creado_en": _aware(e.creado_en).isoformat() if e.creado_en else None}


def _expirar(s, x: SenalTrading) -> bool:
    if x.estado in ("pendiente", "aprobada") and _aware(x.vence_en) <= ahora():
        x.estado = "vencida"
        x.motivo_estado = "Venció sin ejecutarse"
        _hist(s, "senal", x.id, "vencida",
              f"{x.simbolo} {x.direccion} venció", senal_id=x.id)
        return True
    return False


def _slug(valor: str | None, prefijo: str) -> str:
    if not valor:
        return f"{prefijo}-{uuid.uuid4().hex[:16]}"
    limpio = valor.strip().lower()
    if not re.fullmatch(r"[a-z0-9][a-z0-9_-]{1,79}", limpio):
        raise HTTPException(422, "id: minúsculas, dígitos, - o _ (2-80)")
    return limpio


def _validar_destino(tipo: str, destino: str) -> str:
    destino = destino.strip()
    if tipo == "telegram":
        if not re.fullmatch(r"@?[A-Za-z0-9_-]{3,64}|-?\d{5,20}", destino):
            raise HTTPException(422, "Destino Telegram: @canal o chat_id numérico")
        return destino
    partes = urlparse(destino)
    local = partes.hostname in ("localhost", "127.0.0.1", "::1")
    if partes.scheme != "https" and not (local and partes.scheme == "http"):
        raise HTTPException(422, "Destino webhook/api: URL https "
                            "(http solo en localhost)")
    if not partes.hostname or partes.username or partes.password:
        raise HTTPException(422, "URL sin credenciales incrustadas; "
                            "el secreto va en el campo secreto (cifrado)")
    return destino


def _guardar_secreto_destino(d: SenalDestino, secreto: str | None) -> None:
    if secreto is None:
        return
    if len(secreto) < 4:
        raise HTTPException(422, "Secreto demasiado corto")
    # 503 si el servidor no tiene TRADING_MASTER_KEY: nunca en claro.
    d.secreto_cifrado = cifrar_credencial({"secreto": secreto})
    d.secreto_ultimos4 = secreto[-4:]


def _registrar_rutas_senales(router: APIRouter, sesion) -> None:
    # -- Proveedores (antes que /signals/{id} para no colisionar) ---------
    @router.get("/signals/providers")
    @router.get("/signals/proveedores")
    def listar_proveedores(s=Depends(sesion)):
        return {"proveedores": [_proveedor_dict(p) for p in s.scalars(
            select(SenalProveedor).order_by(SenalProveedor.nombre))]}

    @router.post("/signals/providers", status_code=201)
    @router.post("/signals/proveedores", status_code=201)
    def crear_proveedor(datos: ProveedorIn, s=Depends(sesion)):
        pid = _slug(datos.id, "prov")
        if s.get(SenalProveedor, pid):
            raise HTTPException(409, f"Proveedor ya existe: {pid}")
        if s.scalar(select(SenalProveedor).where(
                SenalProveedor.nombre == datos.nombre.strip())):
            raise HTTPException(409, "Ya hay un proveedor con ese nombre")
        p = SenalProveedor(id=pid, nombre=datos.nombre.strip(),
                           descripcion=datos.descripcion,
                           autorizado=datos.autorizado, activo=datos.activo)
        s.add(p)
        _hist(s, "proveedor", pid, "proveedor_creado",
              f"{p.nombre} autorizado={p.autorizado} activo={p.activo}")
        s.commit()
        return _proveedor_dict(p)

    @router.get("/signals/providers/{pid}")
    @router.get("/signals/proveedores/{pid}")
    def ver_proveedor(pid: str, s=Depends(sesion)):
        p = s.get(SenalProveedor, pid)
        if p is None:
            raise HTTPException(404, "Proveedor no encontrado")
        return _proveedor_dict(p)

    @router.put("/signals/providers/{pid}")
    @router.put("/signals/proveedores/{pid}")
    @router.patch("/signals/providers/{pid}")
    @router.patch("/signals/proveedores/{pid}")
    def actualizar_proveedor(pid: str, datos: ProveedorActualizarIn,
                             s=Depends(sesion)):
        p = s.get(SenalProveedor, pid)
        if p is None:
            raise HTTPException(404, "Proveedor no encontrado")
        if datos.nombre is not None:
            otro = s.scalar(select(SenalProveedor).where(
                SenalProveedor.nombre == datos.nombre.strip()))
            if otro and otro.id != pid:
                raise HTTPException(409, "Ya hay un proveedor con ese nombre")
            p.nombre = datos.nombre.strip()
        if datos.descripcion is not None:
            p.descripcion = datos.descripcion
        if datos.autorizado is not None:
            p.autorizado = datos.autorizado
        if datos.activo is not None:
            p.activo = datos.activo
        _hist(s, "proveedor", pid, "proveedor_actualizado",
              f"{p.nombre} autorizado={p.autorizado} activo={p.activo}")
        s.commit()
        return _proveedor_dict(p)

    @router.post("/signals/providers/{pid}/activate")
    @router.post("/signals/providers/{pid}/activar")
    @router.post("/signals/proveedores/{pid}/activate")
    @router.post("/signals/proveedores/{pid}/activar")
    def activar_proveedor(pid: str, s=Depends(sesion)):
        return _activar_proveedor(s, pid, True)

    @router.post("/signals/providers/{pid}/deactivate")
    @router.post("/signals/providers/{pid}/desactivar")
    @router.post("/signals/proveedores/{pid}/deactivate")
    @router.post("/signals/proveedores/{pid}/desactivar")
    def desactivar_proveedor(pid: str, s=Depends(sesion)):
        return _activar_proveedor(s, pid, False)

    def _activar_proveedor(s, pid: str, activo: bool):
        p = s.get(SenalProveedor, pid)
        if p is None:
            raise HTTPException(404, "Proveedor no encontrado")
        p.activo = activo
        _hist(s, "proveedor", pid,
              "proveedor_activado" if activo else "proveedor_desactivado",
              p.nombre)
        s.commit()
        return _proveedor_dict(p)

    @router.delete("/signals/providers/{pid}")
    @router.delete("/signals/proveedores/{pid}")
    def borrar_proveedor(pid: str, s=Depends(sesion)):
        p = s.get(SenalProveedor, pid)
        if p is None:
            raise HTTPException(404, "Proveedor no encontrado")
        if s.scalar(select(SenalTrading).where(
                SenalTrading.proveedor_id == pid)):
            raise HTTPException(409, "Tiene señales: desactívalo en vez de "
                                "borrarlo (se conserva el historial)")
        s.delete(p)
        _hist(s, "proveedor", pid, "proveedor_borrado", p.nombre)
        s.commit()
        return {"ok": True, "id": pid}

    # -- Destinos de distribución -----------------------------------------
    @router.get("/signals/destinations")
    @router.get("/signals/destinos")
    def listar_destinos(s=Depends(sesion)):
        return {"destinos": [_destino_dict(d) for d in s.scalars(
            select(SenalDestino).order_by(SenalDestino.nombre))]}

    @router.post("/signals/destinations", status_code=201)
    @router.post("/signals/destinos", status_code=201)
    def crear_destino(datos: DestinoIn, s=Depends(sesion)):
        did = _slug(datos.id, "dest")
        if s.get(SenalDestino, did):
            raise HTTPException(409, f"Destino ya existe: {did}")
        if s.scalar(select(SenalDestino).where(
                SenalDestino.nombre == datos.nombre.strip())):
            raise HTTPException(409, "Ya hay un destino con ese nombre")
        d = SenalDestino(id=did, nombre=datos.nombre.strip(), tipo=datos.tipo,
                         destino=_validar_destino(datos.tipo, datos.destino),
                         activo=datos.activo)
        _guardar_secreto_destino(d, datos.secreto)
        s.add(d)
        _hist(s, "destino", did, "destino_creado",
              f"{d.nombre} ({d.tipo}) secreto={'sí' if d.secreto_cifrado else 'no'}")
        s.commit()
        return _destino_dict(d)

    @router.get("/signals/destinations/{did}")
    @router.get("/signals/destinos/{did}")
    def ver_destino(did: str, s=Depends(sesion)):
        d = s.get(SenalDestino, did)
        if d is None:
            raise HTTPException(404, "Destino no encontrado")
        return _destino_dict(d)

    @router.put("/signals/destinations/{did}")
    @router.put("/signals/destinos/{did}")
    @router.patch("/signals/destinations/{did}")
    @router.patch("/signals/destinos/{did}")
    def actualizar_destino(did: str, datos: DestinoActualizarIn,
                           s=Depends(sesion)):
        d = s.get(SenalDestino, did)
        if d is None:
            raise HTTPException(404, "Destino no encontrado")
        tipo = datos.tipo or d.tipo
        destino = datos.destino if datos.destino is not None else d.destino
        d.destino = _validar_destino(tipo, destino)
        d.tipo = tipo
        if datos.nombre is not None:
            otro = s.scalar(select(SenalDestino).where(
                SenalDestino.nombre == datos.nombre.strip()))
            if otro and otro.id != did:
                raise HTTPException(409, "Ya hay un destino con ese nombre")
            d.nombre = datos.nombre.strip()
        if datos.borrar_secreto:
            d.secreto_cifrado = None
            d.secreto_ultimos4 = ""
        _guardar_secreto_destino(d, datos.secreto)
        if datos.activo is not None:
            d.activo = datos.activo
        _hist(s, "destino", did, "destino_actualizado",
              f"{d.nombre} ({d.tipo}) activo={d.activo}")
        s.commit()
        return _destino_dict(d)

    @router.post("/signals/destinations/{did}/activate")
    @router.post("/signals/destinations/{did}/activar")
    @router.post("/signals/destinos/{did}/activate")
    @router.post("/signals/destinos/{did}/activar")
    def activar_destino(did: str, s=Depends(sesion)):
        return _activar_destino(s, did, True)

    @router.post("/signals/destinations/{did}/deactivate")
    @router.post("/signals/destinations/{did}/desactivar")
    @router.post("/signals/destinos/{did}/deactivate")
    @router.post("/signals/destinos/{did}/desactivar")
    def desactivar_destino(did: str, s=Depends(sesion)):
        return _activar_destino(s, did, False)

    def _activar_destino(s, did: str, activo: bool):
        d = s.get(SenalDestino, did)
        if d is None:
            raise HTTPException(404, "Destino no encontrado")
        d.activo = activo
        _hist(s, "destino", did,
              "destino_activado" if activo else "destino_desactivado", d.nombre)
        s.commit()
        return _destino_dict(d)

    @router.delete("/signals/destinations/{did}")
    @router.delete("/signals/destinos/{did}")
    def borrar_destino(did: str, s=Depends(sesion)):
        d = s.get(SenalDestino, did)
        if d is None:
            raise HTTPException(404, "Destino no encontrado")
        s.delete(d)
        _hist(s, "destino", did, "destino_borrado", f"{d.nombre} ({d.tipo})")
        s.commit()
        return {"ok": True, "id": did}

    # -- Historial / auditoría de señales ----------------------------------
    @router.get("/signals/history")
    @router.get("/signals/historial")
    def historial(s=Depends(sesion), limite: int = Query(200, ge=1, le=1000),
                  senal_id: str | None = None, entidad: str | None = None):
        q = select(SenalHistorial).order_by(SenalHistorial.id.desc())
        if senal_id:
            q = q.where(SenalHistorial.senal_id == senal_id)
        if entidad:
            q = q.where(SenalHistorial.entidad == entidad)
        return {"historial": [_hist_dict(h) for h in s.scalars(q.limit(limite))]}

    @router.get("/signals/distributions")
    @router.get("/signals/envios")
    def envios(s=Depends(sesion), limite: int = Query(200, ge=1, le=1000),
               senal_id: str | None = None):
        q = select(SenalEnvio).order_by(SenalEnvio.creado_en.desc())
        if senal_id:
            q = q.where(SenalEnvio.senal_id == senal_id)
        return {"envios": [_envio_dict(e) for e in s.scalars(q.limit(limite))]}

    def _hist_dict(h: SenalHistorial) -> dict:
        return {"id": h.id, "senal_id": h.senal_id, "entidad": h.entidad,
                "entidad_id": h.entidad_id, "evento": h.evento,
                "detalle": h.detalle,
                "creado_en": _aware(h.creado_en).isoformat()
                             if h.creado_en else None}

    # -- Señales ------------------------------------------------------------
    @router.get("/signals")
    def listar_senales(s=Depends(sesion),
                       limite: int = Query(200, ge=1, le=1000),
                       estado: str | None = None,
                       proveedor_id: str | None = None,
                       simbolo: str | None = None):
        filas = list(s.scalars(select(SenalTrading).order_by(
            SenalTrading.creado_en.desc())))
        if any(_expirar(s, x) for x in filas):
            s.commit()
        if estado:
            filas = [x for x in filas if x.estado == estado]
        if proveedor_id:
            filas = [x for x in filas if x.proveedor_id == proveedor_id]
        if simbolo:
            filas = [x for x in filas if x.simbolo == simbolo.upper()]
        return {"senales": [_senal_dict(x) for x in filas[:limite]],
                "total": len(filas), "ejecucion_real": "BLOQUEADA"}

    @router.post("/signals/crear")
    @router.post("/signals/create")
    def crear_senal(datos: SenalCrearIn, s=Depends(sesion),
                    idempotency_key: str | None = Header(default=None)):
        clave = datos.clave_idempotencia or idempotency_key
        if not clave or len(clave) < 8 or len(clave) > 120:
            raise HTTPException(422, "clave_idempotencia requerida "
                                "(8-120) o cabecera Idempotency-Key")
        simbolo = datos.simbolo.strip().upper()
        if not re.fullmatch(r"[A-Z0-9]{2,15}([/-][A-Z0-9]{2,10})?", simbolo):
            raise HTTPException(422, "Símbolo no válido")
        numeros = [datos.entrada, datos.stop_loss, *datos.take_profits]
        if not all(math.isfinite(n) and n > 0 for n in numeros):
            raise HTTPException(422, "Entrada, stop y TP deben ser > 0 y finitos")
        if datos.mercado == "spot" and datos.direccion == "SHORT":
            raise HTTPException(422, "Spot no admite SHORT sin margen")
        if datos.apalancamiento > 1 and datos.mercado == "spot":
            raise HTTPException(422, "Spot no admite apalancamiento")
        exchange = _exchange(datos.exchange)
        if datos.mercado == "futuros" and not EXCHANGES[exchange]["futuros"]:
            raise HTTPException(422, "El exchange no declara futuros")
        if datos.mercado == "margen" and not EXCHANGES[exchange]["margen"]:
            raise HTTPException(422, "El exchange no declara margen")
        tps = datos.take_profits
        if datos.direccion == "LONG":
            if not datos.stop_loss < datos.entrada:
                raise HTTPException(422, "LONG: stop_loss debe ser < entrada")
            if any(tp <= datos.entrada for tp in tps):
                raise HTTPException(422, "LONG: cada TP debe ser > entrada")
            if tps != sorted(tps) or len(set(tps)) != len(tps):
                raise HTTPException(422, "LONG: TP en orden ascendente estricto")
        else:
            if not datos.stop_loss > datos.entrada:
                raise HTTPException(422, "SHORT: stop_loss debe ser > entrada")
            if any(tp >= datos.entrada for tp in tps):
                raise HTTPException(422, "SHORT: cada TP debe ser < entrada")
            if tps != sorted(tps, reverse=True) or len(set(tps)) != len(tps):
                raise HTTPException(422, "SHORT: TP en orden descendente estricto")
        ahora_ = ahora()
        if datos.vence_en is not None:
            vence = _aware(datos.vence_en)
        else:
            vence = ahora_ + timedelta(minutes=datos.vigencia_minutos or 60)
        if vence <= ahora_:
            raise HTTPException(422, "La señal ya estaría vencida: "
                                "vence_en debe ser futuro")
        if vence > ahora_ + timedelta(days=30):
            raise HTTPException(422, "Vencimiento máximo: 30 días")
        proveedor = s.get(SenalProveedor, datos.proveedor_id)
        if proveedor is None:
            raise HTTPException(404, "Proveedor no encontrado")
        if not proveedor.autorizado:
            raise HTTPException(403, "Proveedor no autorizado para enviar señales")
        if not proveedor.activo:
            raise HTTPException(403, "Proveedor desactivado")
        huella = hashlib.sha256(json.dumps({
            "proveedor_id": datos.proveedor_id, "simbolo": simbolo,
            "direccion": datos.direccion, "mercado": datos.mercado,
            "exchange": exchange, "entrada": datos.entrada,
            "stop_loss": datos.stop_loss, "take_profits": tps,
            "apalancamiento": datos.apalancamiento,
            "riesgo_pct": datos.riesgo_pct, "nota": datos.nota,
            "vence_en": _aware(datos.vence_en).isoformat() if datos.vence_en else None,
            "vigencia_minutos": datos.vigencia_minutos},
            sort_keys=True).encode()).hexdigest()
        existente = s.scalar(select(SenalTrading).where(
            SenalTrading.clave_idempotencia == clave))
        if existente:
            if existente.huella != huella:
                raise HTTPException(409, "clave_idempotencia ya usada con "
                                    "otra señal distinta")
            _expirar(s, existente)
            s.commit()
            return JSONResponse(status_code=200, content={
                **_senal_dict(existente), "duplicada_evitada": True,
                "idempotente": True})
        # Duplicada activa idéntica con otra clave: se rechaza, no se crea.
        for otra in s.scalars(select(SenalTrading).where(
                SenalTrading.proveedor_id == datos.proveedor_id,
                SenalTrading.simbolo == simbolo,
                SenalTrading.direccion == datos.direccion,
                SenalTrading.entrada == datos.entrada,
                SenalTrading.stop_loss == datos.stop_loss,
                SenalTrading.estado.in_(("pendiente", "aprobada")))):
            if _expirar(s, otra):
                continue
            if json.loads(otra.take_profits or "[]") == tps:
                s.commit()
                raise HTTPException(409, {
                    "mensaje": "Señal duplicada activa ya existente",
                    "duplicada": True, "senal_id": otra.id})
        x = SenalTrading(
            id="sig-" + uuid.uuid4().hex[:16], clave_idempotencia=clave,
            huella=huella, proveedor_id=datos.proveedor_id, simbolo=simbolo,
            direccion=datos.direccion, mercado=datos.mercado,
            exchange=exchange, entrada=datos.entrada,
            stop_loss=datos.stop_loss, take_profits=json.dumps(tps),
            apalancamiento=datos.apalancamiento, riesgo_pct=datos.riesgo_pct,
            nota=datos.nota, estado="pendiente", vence_en=vence)
        s.add(x)
        _hist(s, "senal", x.id, "creada",
              f"{simbolo} {datos.direccion} entrada={datos.entrada} "
              f"stop={datos.stop_loss} tp={tps} proveedor={proveedor.nombre}",
              senal_id=x.id)
        s.commit()
        return JSONResponse(status_code=201, content=_senal_dict(x))

    def _senal_o_404(s, senal_id: str) -> SenalTrading:
        x = s.get(SenalTrading, senal_id)
        if x is None:
            raise HTTPException(404, "Señal no encontrada")
        if _expirar(s, x):
            s.commit()
        return x

    @router.get("/signals/{senal_id}")
    def ver_senal(senal_id: str, s=Depends(sesion)):
        return _senal_dict(_senal_o_404(s, senal_id))

    @router.get("/signals/{senal_id}/history")
    @router.get("/signals/{senal_id}/historial")
    def historial_senal(senal_id: str, s=Depends(sesion)):
        _senal_o_404(s, senal_id)
        return {"historial": [_hist_dict(h) for h in s.scalars(
            select(SenalHistorial).where(
                SenalHistorial.senal_id == senal_id)
            .order_by(SenalHistorial.id))]}

    def _transicion(s, senal_id: str, datos: MotivoIn, desde: tuple,
                    hasta: str, evento: str):
        x = _senal_o_404(s, senal_id)
        if x.estado == "vencida":
            raise HTTPException(409, "Señal vencida: no ejecutable ni "
                                "aprobable; crea una nueva")
        if x.estado not in desde:
            raise HTTPException(409, f"No se puede pasar de {x.estado} a {hasta}")
        x.estado = hasta
        x.motivo_estado = datos.motivo
        _hist(s, "senal", x.id, evento,
              f"{x.simbolo} {x.direccion} -> {hasta}"
              + (f": {datos.motivo}" if datos.motivo else ""), senal_id=x.id)
        s.commit()
        return _senal_dict(x)

    @router.post("/signals/{senal_id}/approve")
    @router.post("/signals/{senal_id}/aprobar")
    def aprobar_senal(senal_id: str, datos: MotivoIn = Body(default_factory=MotivoIn),
                      s=Depends(sesion)):
        return _transicion(s, senal_id, datos, ("pendiente",),
                           "aprobada", "aprobada")

    @router.post("/signals/{senal_id}/reject")
    @router.post("/signals/{senal_id}/rechazar")
    def rechazar_senal(senal_id: str, datos: MotivoIn = Body(default_factory=MotivoIn),
                       s=Depends(sesion)):
        return _transicion(s, senal_id, datos, ("pendiente",),
                           "rechazada", "rechazada")

    @router.post("/signals/{senal_id}/cancel")
    @router.post("/signals/{senal_id}/cancelar")
    def cancelar_senal(senal_id: str, datos: MotivoIn = Body(default_factory=MotivoIn),
                       s=Depends(sesion)):
        return _transicion(s, senal_id, datos, ("pendiente", "aprobada"),
                           "cancelada", "cancelada")

    @router.post("/signals/{senal_id}/copy")
    @router.post("/signals/{senal_id}/copiar")
    def copiar_senal(senal_id: str, datos: CopiaIn = Body(default_factory=CopiaIn),
                     s=Depends(sesion)):
        x = _senal_o_404(s, senal_id)
        if x.estado == "vencida":
            raise HTTPException(409, "Señal vencida: no ejecutable")
        if x.estado != "aprobada":
            raise HTTPException(409, f"Solo se copia una señal aprobada "
                                f"(estado actual: {x.estado})")
        if datos.modo == "real":  # EJECUCION_REAL_PERMITIDA sigue en False
            motivo = ("Dinero real BLOQUEADO: copiar una señal nunca crea "
                      "una orden real; falta despliegue, validación sin "
                      "retiro, autorización expresa y pruebas críticas")
            _hist(s, "copia", x.id, "copia_real_bloqueada",
                  f"{x.simbolo} {x.direccion}: {motivo}", senal_id=x.id)
            s.commit()
            return JSONResponse(status_code=403, content={
                "estado": "bloqueada", "orden_creada": False,
                "ejecucion_real": "BLOQUEADA", "motivo": motivo,
                "senal_id": x.id})
        exchange = _exchange(datos.exchange or x.exchange)
        clave_orden = (f"senal-{x.id}-{datos.clave_idempotencia}"
                       if datos.clave_idempotencia
                       else f"senal-{x.id}-{uuid.uuid4().hex[:12]}")[:120]
        existente = s.scalar(select(TradingOrden).where(
            TradingOrden.client_order_id == clave_orden))
        if existente:
            return {"estado": existente.estado, "orden": _orden(existente),
                    "duplicada_evitada": True, "paper": True,
                    "ejecucion_real": "BLOQUEADA"}
        tps = json.loads(x.take_profits or "[]")
        orden_in = OrdenIn(
            client_order_id=clave_orden, exchange=exchange,
            mercado=x.mercado, simbolo=x.simbolo,
            lado="long" if x.direccion == "LONG" else "short",
            tipo="limit", precio=x.entrada, monto_usd=datos.monto_usd,
            stop_loss=x.stop_loss, take_profit=tps[0] if tps else None,
            apalancamiento=x.apalancamiento, paper=True)
        riesgo = _config(s, "riesgo", {"capital_total": 10000,
            "riesgo_operacion_pct": 1, "exposicion_max_pct": 50,
            "max_simultaneas": 5, "limite_apalancamiento": 3})
        abiertas = list(s.scalars(select(TradingPosicion).where(
            TradingPosicion.abierta.is_(True))))
        kill = bool(_config(s, "kill", {"activo": False}).get("activo"))
        motivos = evaluar_riesgo(riesgo, orden_in, len(abiertas),
                                 sum(p.monto_usd for p in abiertas), kill)
        orden = TradingOrden(
            id=uuid.uuid4().hex[:20], client_order_id=clave_orden,
            exchange=exchange, mercado=x.mercado, simbolo=x.simbolo,
            lado=orden_in.lado, tipo="limit", precio=x.entrada,
            monto_usd=datos.monto_usd, paper=True,
            estado="rechazada" if motivos else "pendiente",
            motivo=("; ".join(motivos) if motivos else
                    f"Solicitud paper por copia de señal {x.id}; pendiente "
                    f"de precio de entrada, no es orden real"))
        s.add(orden)
        _hist(s, "copia", x.id,
              "copia_paper_rechazada" if motivos else "copia_paper",
              f"{x.simbolo} {x.direccion} orden_paper={orden.id} "
              f"estado={orden.estado} monto_usd={datos.monto_usd}",
              senal_id=x.id)
        s.commit()
        return {"estado": orden.estado, "orden": _orden(orden),
                "paper": True, "ejecucion_real": "BLOQUEADA",
                "senal_id": x.id}

    @router.post("/signals/{senal_id}/distribute")
    @router.post("/signals/{senal_id}/distribuir")
    @router.post("/signals/{senal_id}/enviar")
    def distribuir_senal(senal_id: str, datos: DistribuirIn = Body(default_factory=DistribuirIn),
                         s=Depends(sesion)):
        x = _senal_o_404(s, senal_id)
        if x.estado == "vencida":
            raise HTTPException(409, "Señal vencida: no se distribuye")
        if x.estado != "aprobada":
            raise HTTPException(409, f"Solo se distribuye una señal aprobada "
                                f"(estado actual: {x.estado})")
        if datos.destino_ids:
            destinos = []
            for did in datos.destino_ids:
                d = s.get(SenalDestino, did)
                if d is None:
                    raise HTTPException(404, f"Destino no encontrado: {did}")
                if not d.activo:
                    raise HTTPException(409, f"Destino desactivado: {d.nombre}")
                destinos.append(d)
        else:
            destinos = list(s.scalars(select(SenalDestino).where(
                SenalDestino.activo.is_(True))))
        envios = []
        for d in destinos:
            previo = s.scalar(select(SenalEnvio).where(
                SenalEnvio.senal_id == x.id, SenalEnvio.destino_id == d.id))
            if previo:
                envios.append({**_envio_dict(previo),
                               "duplicada_evitada": True})
                continue
            # Sin conector real telegram/webhook/api: NO se envía ni se
            # simula; el intento queda registrado como no_enviado.
            envio = SenalEnvio(
                id="env-" + uuid.uuid4().hex[:16], senal_id=x.id,
                destino_id=d.id, destino_nombre=d.nombre, tipo=d.tipo,
                estado="no_enviado",
                motivo=f"Sin conector real de {d.tipo} configurado en el "
                       f"backend: no se envió ni se simuló el envío")
            s.add(envio)
            _hist(s, "envio", envio.id, "distribucion_no_enviada",
                  f"{x.simbolo} {x.direccion} -> {d.nombre} ({d.tipo}): "
                  f"no_enviado, sin conector real", senal_id=x.id)
            envios.append(_envio_dict(envio))
        s.commit()
        return {"senal_id": x.id, "envios": envios,
                "enviados": 0, "no_enviados": len(envios),
                "nota": "Ningún envío se simuló: sin conector real quedan "
                        "no_enviado"}

    @router.get("/signals/{senal_id}/distributions")
    @router.get("/signals/{senal_id}/envios")
    def envios_senal(senal_id: str, s=Depends(sesion)):
        _senal_o_404(s, senal_id)
        return {"envios": [_envio_dict(e) for e in s.scalars(
            select(SenalEnvio).where(SenalEnvio.senal_id == senal_id)
            .order_by(SenalEnvio.creado_en))]}
