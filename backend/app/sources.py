"""Fuentes reales y parsers acotados. Nada se inventa: si un dato no viene
en la respuesta, se omite o se registra el error."""
from __future__ import annotations
import html, re
import xml.etree.ElementTree as ET
import httpx

UA = {"User-Agent": "CryptoAlertAI-backend/0.7 (+uso personal)"}
PARES_KRAKEN = {"BTC": "XBTUSD", "ETH": "ETHUSD", "XRP": "XRPUSD", "XLM": "XLMUSD",
                "HBAR": "HBARUSD", "SOL": "SOLUSD", "ADA": "ADAUSD", "DOGE": "DOGEUSD",
                "LTC": "LTCUSD", "DOT": "DOTUSD", "LINK": "LINKUSD", "AVAX": "AVAXUSD"}

# Kraken devuelve nombres internos (XXBTZUSD) distintos al par pedido (XBTUSD)
PARES_KRAKEN_RESPUESTA = {"XXBTZUSD": "BTC", "XETHZUSD": "ETH", "XXRPZUSD": "XRP",
                          "XXLMZUSD": "XLM", "XLTCZUSD": "LTC", "XXDGZUSD": "DOGE"}

def parse_kraken_ticker(payload: dict, simbolo_por_par: dict[str, str]) -> dict[str, dict]:
    if payload.get("error"):
        raise ValueError(f"Kraken error: {payload['error']}")
    salida = {}
    for par, datos in (payload.get("result") or {}).items():
        simbolo = (simbolo_por_par.get(par) or PARES_KRAKEN_RESPUESTA.get(par)
                   or next((s for s, p in PARES_KRAKEN.items()
                            if par.replace("X", "", 1).replace("ZUSD", "USD") == p), None))
        if not simbolo:
            continue
        try:
            precio = float(datos["c"][0]); apertura = float(datos["o"])
            volumen = float(datos["v"][1]) if len(datos.get("v", [])) > 1 else None
        except (KeyError, IndexError, TypeError, ValueError):
            continue
        variacion = ((precio - apertura) / apertura * 100) if apertura else None
        salida[simbolo] = {"precio": precio, "variacion_pct": variacion, "volumen_24h": volumen, "fuente": "kraken"}
    return salida

def obtener_precios_kraken(simbolos: list[str], timeout: float = 15.0, client: httpx.Client | None = None) -> dict[str, dict]:
    pares = {PARES_KRAKEN[s.upper()]: s.upper() for s in simbolos if s.upper() in PARES_KRAKEN}
    if not pares:
        return {}
    propio = client is None
    client = client or httpx.Client(timeout=timeout, headers=UA)
    try:
        r = client.get("https://api.kraken.com/0/public/Ticker", params={"pair": ",".join(pares)})
        r.raise_for_status()
        return parse_kraken_ticker(r.json(), pares)
    finally:
        if propio:
            client.close()

def parse_rss(texto_xml: str, maximo: int = 50) -> list[dict]:
    """RSS 2.0 y Atom, acotado. Titulares tal cual vienen."""
    raiz = ET.fromstring(texto_xml)
    items = []
    for item in raiz.iter("item"):
        titulo = (item.findtext("title") or "").strip()
        if titulo:
            items.append({"titulo": titulo[:500], "enlace": (item.findtext("link") or "").strip()[:1000],
                          "fecha": (item.findtext("pubDate") or "").strip()[:100]})
        if len(items) >= maximo:
            return items
    ns = {"a": "http://www.w3.org/2005/Atom"}
    for entry in raiz.findall(".//a:entry", ns):
        titulo = (entry.findtext("a:title", default="", namespaces=ns) or "").strip()
        enlace_el = entry.find("a:link", ns)
        if titulo:
            items.append({"titulo": titulo[:500],
                          "enlace": (enlace_el.get("href", "") if enlace_el is not None else "")[:1000],
                          "fecha": (entry.findtext("a:updated", default="", namespaces=ns) or "")[:100]})
        if len(items) >= maximo:
            break
    return items

def obtener_rss(url: str, timeout: float = 15.0, client: httpx.Client | None = None) -> list[dict]:
    propio = client is None
    client = client or httpx.Client(timeout=timeout, headers=UA, follow_redirects=True)
    try:
        r = client.get(url); r.raise_for_status()
        return parse_rss(r.text)
    finally:
        if propio:
            client.close()

def parse_coingecko_markets(payload: list) -> list[dict]:
    salida = []
    for c in payload[:250]:
        try:
            salida.append({"simbolo": str(c["symbol"]).upper()[:30], "precio": float(c["current_price"]),
                           "variacion_pct_24h": float(c["price_change_percentage_24h"])})
        except (KeyError, TypeError, ValueError):
            continue
    return salida

def obtener_mercado_coingecko(timeout: float = 15.0, client: httpx.Client | None = None) -> list[dict]:
    propio = client is None
    client = client or httpx.Client(timeout=timeout, headers=UA)
    try:
        r = client.get("https://api.coingecko.com/api/v3/coins/markets",
                       params={"vs_currency": "usd", "order": "market_cap_desc", "per_page": 100,
                               "page": 1, "price_change_percentage": "24h"})
        r.raise_for_status()
        return parse_coingecko_markets(r.json())
    finally:
        if propio:
            client.close()

# --- Calendario oficial: parsers acotados, solo fechas explicitas ---
MESES = {m: i + 1 for i, m in enumerate(
    ["january", "february", "march", "april", "may", "june", "july", "august",
     "september", "october", "november", "december"])}
MESES.update({m: i + 1 for i, m in enumerate(
    ["enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto",
     "septiembre", "octubre", "noviembre", "diciembre"])})
MESES.update({m[:3]: n for m, n in list(MESES.items())})
_RE_ISO = re.compile(r"\b(20\d{2})-(\d{2})-(\d{2})\b")
_RE_MES_DIA = re.compile(r"\b([A-Za-zÁÉÍÓÚáéíóú]{3,10})\.?\s+(\d{1,2})(?:st|nd|rd|th)?,?\s+(20\d{2})\b")
_RE_DIA_MES = re.compile(r"\b(\d{1,2})\s+(?:de\s+)?([A-Za-zÁÉÍÓÚáéíóú]{3,10})\.?\s+(?:de\s+)?(20\d{2})\b")

def _texto_plano(html_o_texto: str) -> str:
    sin_tags = re.sub(r"<(script|style)[^>]*>.*?</\1>", " ", html_o_texto, flags=re.I | re.S)
    sin_tags = re.sub(r"<[^>]+>", "\n", sin_tags)
    return html.unescape(sin_tags)

def parse_eventos_calendario(contenido: str, fuente: str, url: str = "", maximo: int = 100) -> list[dict]:
    """Extrae solo lineas con fecha completa explicita (ISO o mes+dia+ano).

    Si la pagina no trae fechas completas, devuelve [] y la tarea lo registra;
    nunca completa un ano ni un dia que la fuente no diga.
    """
    eventos, vistos = [], set()
    for linea in _texto_plano(contenido).splitlines():
        linea = " ".join(linea.split())[:500]
        if len(linea) < 8:
            continue
        fecha = None
        m = _RE_ISO.search(linea)
        if m:
            fecha = f"{m.group(1)}-{m.group(2)}-{m.group(3)}"
        else:
            m = _RE_MES_DIA.search(linea)
            if m and m.group(1).lower() in MESES:
                fecha = f"{m.group(3)}-{MESES[m.group(1).lower()]:02d}-{int(m.group(2)):02d}"
            else:
                m = _RE_DIA_MES.search(linea)
                if m and m.group(2).lower() in MESES:
                    fecha = f"{m.group(3)}-{MESES[m.group(2).lower()]:02d}-{int(m.group(1)):02d}"
        if not fecha:
            continue
        clave = (fecha, linea)
        if clave in vistos:
            continue
        vistos.add(clave)
        eventos.append({"fuente": fuente, "fecha": fecha, "titulo": linea, "url": url[:1000]})
        if len(eventos) >= maximo:
            break
    return eventos

def obtener_calendario(url: str, fuente: str, timeout: float = 15.0, client: httpx.Client | None = None) -> list[dict]:
    propio = client is None
    client = client or httpx.Client(timeout=timeout, headers=UA, follow_redirects=True)
    try:
        r = client.get(url); r.raise_for_status()
        return parse_eventos_calendario(r.text, fuente, url)
    finally:
        if propio:
            client.close()
