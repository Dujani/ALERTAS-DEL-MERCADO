# Fuentes de datos — verificación en vivo

Verificadas el **2026-12-17 ~17:51 UTC** probando los endpoints reales.
Solo se usan las que respondieron; sin claves API en ningún caso.

## Usadas en la fase 1

| Fuente | Uso | Endpoint | Respuesta en la verificación |
|---|---|---|---|
| Kraken (API pública) | BTC, ETH, XRP, XLM, HBAR: precio, apertura 24 h y velas horarias | `api.kraken.com/0/public/Ticker` y `/OHLC` | HTTP 200, JSON con los 5 pares |
| Yahoo Finance (endpoint público de gráficos) | Oro `GC=F`, plata `SI=F`, petróleo `CL=F`, Nasdaq `^IXIC`, S&P 500 `^GSPC`, índice dólar `DX-Y.NYB`, USD/MXN `MXN=X` | `query1.finance.yahoo.com/v8/finance/chart/<símbolo>?range=5d&interval=1d` | HTTP 200 en los 7 símbolos, con precio y cierres diarios |
| RSS Cointelegraph | Noticias cripto (EN) | `cointelegraph.com/rss` | HTTP 200, 30 titulares |
| RSS BBC Mundo | Noticias generales/mercado (ES) | `feeds.bbci.co.uk/mundo/rss.xml` | HTTP 200, 34 titulares |
| RSS El Economista | Noticias mercado México (ES) | `eleconomista.com.mx/rss/ultimas-noticias` | HTTP 200 |
| RSS Investing.com | Noticias mercado (EN) | `investing.com/rss/news.rss` | HTTP 200 |

Notas honestas:

- Oro, plata y petróleo de Yahoo son **futuros** (COMEX/NYMEX), no precio spot;
  la app lo dice en pantalla.
- La variación de cripto es frente a la apertura 24 h de Kraken; la del resto,
  frente al cierre anterior diario.
- Yahoo puede limitar peticiones (HTTP 429); la app muestra el error y la caché
  con su antigüedad, nunca datos viejos como actuales.
- Los titulares RSS pertenecen a cada medio; se enlaza siempre al original y
  en fase 1 se marcan «una fuente · sin verificar».

## Comprobadas y descartadas

| Fuente | Resultado |
|---|---|
| Binance público | HTTP 451 (ubicación restringida) |
| Stooq | HTTP 404 en los endpoints probados |
| CoinDesk RSS | HTTP 429 (checkpoint anti-bot) |
| Cointelegraph en español | HTTP 410 Gone |
| Frankfurter (FX diario) | HTTP 200; verificado como alternativa para USD/MXN, no usado en fase 1 |
| Coinbase público | HTTP 200 en BTC-USD; no usado, Kraken cubre las 5 cripto |
