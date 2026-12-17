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

## Añadidas en la fase 3 (verificación de noticias)

Reverificadas en vivo el **2026-12-17 ~18:32 UTC** probando los endpoints
reales. Se usan solo las que respondieron HTTP 200 con titulares; máximo
20 titulares por feed y actualización, con enlace siempre al original y
resumen breve del propio RSS (no se reproducen artículos completos).

| Fuente | Categoría | Endpoint | Respuesta |
|---|---|---|---|
| RSS Decrypt | Cripto (EN) | `decrypt.co/feed` | HTTP 200, 35 titulares |
| RSS The Block | Cripto (EN) | `theblock.co/rss.xml` | HTTP 200, 20 titulares |
| RSS CoinDesk | Cripto (EN) | `coindesk.com/arc/outboundfeeds/rss/` | HTTP 200, 15 titulares (en fase 1 dio 429; si vuelve a limitar, la app muestra el error) |
| RSS El País Economía | Mercados (ES) | `feeds.elpais.com/.../section/economia/portada` | HTTP 200, 42 titulares |
| RSS BBC Business | Mercados (EN) | `feeds.bbci.co.uk/news/business/rss.xml` | HTTP 200, 50 titulares |
| Reserva Federal (primaria oficial) | Macro (EN) | `federalreserve.gov/feeds/press_monetary.xml` | HTTP 200, 15 comunicados de política monetaria |
| BCE (primaria oficial) | Macro (EN) | `ecb.europa.eu/rss/press.html` | HTTP 200, 15 comunicados |
| SEC (primaria oficial) | Regulación (EN) | `sec.gov/news/pressreleases.rss` | HTTP 200, 25 comunicados |
| CFTC (primaria oficial) | Regulación (EN) | `cftc.gov/RSS/RSSGP/rssgp.xml` | HTTP 200, 10 comunicados |
| RSS BBC World | Geopolítica (EN) | `feeds.bbci.co.uk/news/world/rss.xml` | HTTP 200, 25 titulares |
| RSS The Guardian | Geopolítica (EN) | `theguardian.com/world/rss` | HTTP 200, 45 titulares |
| RSS TechCrunch | Tecnología (EN) | `techcrunch.com/feed/` | HTTP 200, 20 titulares |
| RSS Ars Technica | Tecnología (EN) | `feeds.arstechnica.com/arstechnica/index` | HTTP 200, 20 titulares |

Notas honestas de la fase 3:

- Decrypt mezcla cripto con IA/tecnología y la SEC publica poco y
  mayormente no cripto: la app filtra por categoría, activo y estado, y
  el expediente dice qué fuentes cuentan cada hecho.
- «Fuente primaria oficial» significa que lo publica el propio organismo
  (Fed, BCE, SEC, CFTC); no convierte en verdad todo lo que un medio
  interprete de ese comunicado.
- El contraste es entre titulares y resúmenes RSS con reglas locales
  visibles; no se leen los artículos completos ni se usa IA en esta fase.

### Comprobadas y descartadas en la fase 3

| Fuente | Resultado el 2026-12-17 |
|---|---|
| Banxico RSS | HTTP 404 en el endpoint probado |
| FMI (IMF) RSS | HTTP 403 |
| Yahoo Finance RSS | HTTP 404 |
| Forbes Crypto RSS | HTTP 404 |
| Blockworks | HTTP 200 pero Atom (`<entry>`), no RSS `<item>`; no se usa |
| Bitcoin Magazine, CryptoSlate, CNBC, MarketWatch, Expansión | HTTP 200; no se añaden para no saturar la actualización ni duplicar cobertura |

## Series históricas (fase 4)

Reverificado en vivo el 2026-12-17: Kraken OHLC diario
(`api.kraken.com/0/public/OHLC?pair=…&interval=1440`, 200, cientos de
velas diarias por par) y Yahoo Finance chart
(`query1.finance.yahoo.com/v8/finance/chart/…?range=6mo&interval=1d`,
200, ~128 cierres diarios por símbolo; el índice dólar trae huecos que
se descartan, no se rellenan). Sin clave, uso personal con atribución;
Yahoo puede limitar peticiones y dar el último cierre de mercado
cerrado, y la app lo muestra con su hora.
