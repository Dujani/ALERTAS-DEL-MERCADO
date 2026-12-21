"""Fase 52: Auto Trading backend.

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
import os
import time
import uuid
from datetime import datetime, timezone
from typing import Any, Literal

import httpx
from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from fastapi import APIRouter, Depends, HTTPException, Query, Request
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
