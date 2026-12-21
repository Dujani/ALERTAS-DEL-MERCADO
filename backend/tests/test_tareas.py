from datetime import datetime, timedelta, timezone
from sqlalchemy import select
from app.fcm import enviar_pendientes
from app.models import AlertaServidor, EjecucionTarea, Regla
from app.sources import parse_coingecko_markets, parse_eventos_calendario, parse_kraken_ticker, parse_rss
from app.tasks import detectar_anomalias, ejecutar_tarea, evaluar_reglas

def _regla(session_factory):
    with session_factory() as s:
        s.add(Regla(cliente_id="r1", simbolo="BTC", tipo="precio_mayor", umbral=100000,
                    activa=True, enfriamiento_minutos=60))
        s.commit()

def test_regla_dispara_y_enfriamiento(session_factory):
    _regla(session_factory)
    precios = {"BTC": {"precio": 110000.0, "variacion_pct": 2.0, "fuente": "kraken"}}
    t0 = datetime(2026, 12, 17, 12, 0, tzinfo=timezone.utc)
    with session_factory() as s:
        assert len(evaluar_reglas(s, precios, t0)) == 1
        assert len(evaluar_reglas(s, precios, t0 + timedelta(minutes=30))) == 0  # enfriamiento
        assert len(evaluar_reglas(s, precios, t0 + timedelta(minutes=61))) == 1
        assert len(evaluar_reglas(s, {"BTC": {"precio": 90000.0, "fuente": "kraken"}},
                                  t0 + timedelta(hours=3))) == 0

def test_cola_fcm_sin_credenciales(session_factory, settings):
    with session_factory() as s:
        s.add(AlertaServidor(simbolo="BTC", tipo="precio_mayor", titulo="t", mensaje="m"))
        s.commit()
        resultado = enviar_pendientes(s, settings)
        assert resultado["fcm_configurado"] is False and resultado["en_cola"] == 1
        alerta = s.scalar(select(AlertaServidor))
        assert alerta.estado_envio == "en_cola"  # no se finge el envio

def test_tarea_fcm_registra_ejecucion(session_factory, settings):
    with session_factory() as s:
        r = ejecutar_tarea(s, settings, "fcm")
        assert r["ok"] is True and r["latencia_ms"] is not None
        ejecucion = s.scalar(select(EjecucionTarea))
        assert ejecucion.nombre == "fcm" and ejecucion.fin_en is not None

def test_anomalia_z_transversal():
    mercado = [{"simbolo": f"C{i}", "precio": 1.0, "variacion_pct_24h": float(i % 5 - 2)}
               for i in range(99)]
    mercado.append({"simbolo": "EXTREMO", "precio": 1.0, "variacion_pct_24h": 80.0})
    anomalias = detectar_anomalias(mercado)
    assert [a["simbolo"] for a in anomalias] == ["EXTREMO"]
    assert anomalias[0]["muestra"] == 100 and anomalias[0]["z"] >= 3
    assert detectar_anomalias(mercado[:5]) == []  # muestra insuficiente: nada

def test_parser_kraken():
    payload = {"error": [], "result": {"XXBTZUSD": {"c": ["110000.0", "0.1"],
                                                    "o": "100000.0", "v": ["1", "123.4"]}}}
    precios = parse_kraken_ticker(payload, {"XBTUSD": "BTC"})
    assert precios["BTC"]["precio"] == 110000.0
    assert precios["BTC"]["variacion_pct"] == 10.0

def test_parser_rss():
    xml = """<rss version="2.0"><channel>
      <item><title>Titular uno</title><link>https://ejemplo.test/1</link>
      <pubDate>Wed, 17 Dec 2026 12:00:00 GMT</pubDate></item>
      <item><title></title></item></channel></rss>"""
    titulares = parse_rss(xml)
    assert titulares == [{"titulo": "Titular uno", "enlace": "https://ejemplo.test/1",
                          "fecha": "Wed, 17 Dec 2026 12:00:00 GMT"}]

def test_parser_coingecko():
    lote = parse_coingecko_markets([{"symbol": "btc", "current_price": 110000,
                                     "price_change_percentage_24h": 2.5},
                                    {"symbol": "malo"}])
    assert lote == [{"simbolo": "BTC", "precio": 110000.0, "variacion_pct_24h": 2.5}]

def test_parser_calendario_solo_fechas_explicitas():
    html = """<html><body>
      <p>FOMC meeting January 27, 2027</p>
      <p>Reunion del 5 de marzo de 2027</p>
      <p>2027-04-15 Publicacion BEA</p>
      <p>Proxima reunion en junio</p>
      <p>March 17-18</p>
    </body></html>"""
    eventos = parse_eventos_calendario(html, "fed", "https://ejemplo.test")
    assert [e["fecha"] for e in eventos] == ["2027-01-27", "2027-03-05", "2027-04-15"]
    assert all(e["fuente"] == "fed" for e in eventos)

def test_migraciones_idempotentes(settings):
    from app.db import crear_engine
    from app.migrations import aplicar_migraciones
    engine = crear_engine(settings.database_url)
    assert aplicar_migraciones(engine) == ["001_inicial", "002_auto_trading",
                                           "003_senales"]
    assert aplicar_migraciones(engine) == []
