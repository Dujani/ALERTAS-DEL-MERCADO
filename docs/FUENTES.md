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

## Añadidas en la 0.4.2 (verificadas en vivo el 2026-12-17 ~19:33–19:45 UTC)

| Fuente | Uso | Endpoint | Respuesta en la verificación |
|---|---|---|---|
| alternative.me | Índice de miedo y codicia cripto 0–100, diario, con valor de ayer | `api.alternative.me/fng/?limit=2` | HTTP 200 en ~0,95 s; valor 8 «Extreme Fear», día anterior 6 |
| Kraken WebSocket v2 | Tickers y velas de 1 min en tiempo real (BTC/ETH/XRP/XLM/HBAR) | `wss://ws.kraken.com/v2` canales `ticker` y `ohlc` interval 1 | 101 Switching Protocols; snapshot y actualizaciones en <1 s |
| CoinGecko | Mercado cripto completo por capitalización (páginas de 100), buscador y precios por lotes | `api.coingecko.com/api/v3/coins/markets`, `/search`, `/simple/price`, `/coins/<id>/market_chart` | HTTP 200; BTC/ETH/USDT… con precio, capitalización, volumen y sparkline |
| Yahoo Finance buscador/screener | Todo el mercado tradicional: buscar cualquier símbolo y listas (más activas, subidas, bajadas) | `query2.finance.yahoo.com/v1/finance/search`, `/v1/finance/screener/predefined/saved` | HTTP 200; NVDA localizada y en «most_actives» con precio y volumen |
| Kraken Trades/Depth | Compras/ventas grandes ejecutadas y desequilibrio del libro | `api.kraken.com/0/public/Trades`, `/Depth?count=100` | HTTP 200 con precio, volumen, lado y niveles |
| mempool.space | Transferencias BTC grandes sin confirmar | `mempool.space/api/mempool/recent` | HTTP 200 con txid y valor en satoshis |
| Blockscout | Transferencias ETH grandes confirmadas | `eth.blockscout.com/api/v2/transactions?filter=validated` | HTTP 200 (~120 KB), valor en wei, origen/destino |
| Horizon (Stellar) | Pagos XLM nativos grandes | `horizon.stellar.org/payments?limit=200&order=desc` | HTTP 200; se filtran pagos nativos |
| Hedera mirror node | Transferencias HBAR grandes | `mainnet-public.mirrornode.hedera.com/api/v1/transactions` | HTTP 200 con transfers en tinybars |
| XRPL | Pagos XRP grandes del último ledger validado | `xrplcluster.com` JSON-RPC `ledger` validated expand | HTTP 200 (~1 MB por ledger; solo bajo demanda al abrir Ballenas) |
| SEC EDGAR | Formularios 4 de insiders (con retraso declarado) | `sec.gov/cgi-bin/browse-edgar?action=getcurrent&type=4&output=atom` | HTTP 200 Atom; exige User-Agent identificable |

Límites honestos:

- **Todo el mercado sin preferencia**: son miles de activos; el catálogo se
  carga por lotes y bajo demanda (páginas de 100 en CoinGecko, listas de
  Yahoo), no todos tick a tick en tiempo real gratis. Lo seguido por el
  usuario se actualiza con prioridad de sondeo; eso no es preferencia
  editorial. NVDA es un activo más del universo.
- **Ballenas**: solo se etiqueta «hacia/desde exchange» si la dirección está
  en una lista conocida con fuente verificable. En 0.4.2 esa lista está
  vacía a propósito (sin fuente fiable comprobada), así que todo destino
  desconocido se muestra «destino no identificado» y nunca se afirma
  billetera fría/caliente. Sin flujo institucional tradicional en tiempo
  real gratuito: volumen inusual de Yahoo y Form 4 de la SEC con retraso.
- **Yahoo** puede devolver 429 en query1; la app reintenta en query2.
- **alternative.me** se actualiza a diario; si falla se muestra el último
  guardado con antigüedad, nunca un valor inventado.

## Añadidas en la fase 5 (anomalías, flujos/liquidez y calendario macro)

Verificadas en vivo el **2026-12-17 ~20:06 UTC** probando los endpoints
reales. Solo se usan las que respondieron con datos legibles.

| Fuente | Uso | Endpoint | Respuesta |
|---|---|---|---|
| Kraken libro | Profundidad ±1/2/5 %, spread | `api.kraken.com/0/public/Depth?pair=XBTUSD&count=500` | HTTP 200, niveles reales |
| DefiLlama stablecoins | Circulación USD y cambio día/semana/mes | `stablecoins.llama.fi/stablecoins?includePrices=false` | HTTP 200 (USDT 171,5 mil M USD ese día) |
| Kraken Futuros | Interés abierto y funding de perpetuos | `futures.kraken.com/derivatives/api/v3/tickers` | HTTP 200 (PF_XBTUSD con OI real) |
| Reserva Federal | Calendario oficial del FOMC 2026/2027 | `federalreserve.gov/monetarypolicy/fomccalendars.htm` | HTTP 200, mes y días de reunión |
| Banco Central Europeo | Calendario oficial de reuniones | `ecb.europa.eu/press/calendars/mgcgc/html/index.en.html` | HTTP 200, fechas dd/MM/aaaa |
| BEA | Calendario oficial PIB/PCE | `bea.gov/news/schedule` | HTTP 200, fecha, hora ET y título |

Descartadas en la fase 5, declaradas no disponibles en la app:

| Fuente | Resultado |
|---|---|
| Banxico | Sitio con JavaScript; sin calendario legible por máquina (las rutas antiguas dan 404) |
| BLS (CPI/empleo) | HTTP 403 al acceso automático |
| INEGI | HTTP 403 al acceso automático |
| Flujo por billeteras (exchange inflow/outflow) y flujos ETF | Sin fuente gratuita verificada; no se estiman |

## Añadidas en la fase 6 (IA híbrida, clave del usuario)

Verificadas en la documentación oficial de cada proveedor el
**2026-12-17**. Solo se llaman con la clave del propio usuario, cifrada
en el dispositivo, tras vista previa exacta y consentimiento por
destino. Precios USD por millón de tokens en esa fecha:

| Proveedor | Endpoint | Modelo de partida | Entrada | Salida | Cuota |
|---|---|---|---|---|---|
| OpenAI | `api.openai.com/v1/chat/completions` | `gpt-6-luna` | 0,10 | 0,50 | Sin nivel gratuito de API; créditos prepagados |
| Anthropic | `api.anthropic.com/v1/messages` | `claude-haiku-5-5` | 0,10 | 0,50 | Sin nivel gratuito; precio en prompts ≤100 000 tokens |
| Google Gemini | `generativelanguage.googleapis.com/v1beta/models/{modelo}:generateContent` | `gemini-3.8-flash` | 0,75 | 3,75 | Nivel gratuito con límites; sube a 1,50/7,50 el 2027-01-01 |
| Compatible / Nube Casa-Rentado | el del usuario | el del usuario | desconocido | desconocido | Coste declarado desconocido, no se inventa |
