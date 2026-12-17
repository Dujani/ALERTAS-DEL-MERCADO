# Fase 4 (0.4.0-fase4): intermercado y grafo

## Series históricas reales

- Kraken OHLC diario (`interval=1440`) para BTC, ETH, XRP, XLM y HBAR;
  Yahoo Finance chart `range=6mo&interval=1d` para oro, plata, petróleo
  (futuros), Nasdaq, S&P 500, índice dólar y USD/MXN. Reverificado en
  vivo el 2026-12-17: ambos responden 200 con serie diaria.
- Se guardan en Room (base v4, migración desde v3 conservando reglas,
  alertas, expedientes, ajustes y caché) con fuente y hora de descarga;
  se refrescan si tienen más de 6 horas. Sin conexión se calcula con la
  caché guardada diciendo su antigüedad.
- Activo sin serie suficiente: se dice en pantalla y sus pares no
  muestran coeficiente. Nada se rellena con datos inventados.

## Correlaciones calculadas

- Rendimientos logarítmicos diarios alineados por día UTC; un
  rendimiento solo se calcula si el punto anterior está a 4 días o
  menos (fin de semana/festivos), sin inventar tramos con huecos.
- Pearson por ventanas de 7, 30 y 90 días entre los 12 activos, con
  muestras mínimas (4 / 12 / 35), número de muestras, fuerza, hora de
  cálculo y cambio frente a la ventana anterior de igual longitud.
- Explicación visible: correlación no es causalidad.

## Grafo, matriz y divergencias

- Grafo tocable con los 12 activos y las entidades más citadas con
  ellos en los expedientes actuales. Aristas tipificadas y
  distinguibles por color: correlación calculada 30 días (|r| ≥ 0,35),
  co-mención en expedientes (con enlace a cada expediente) y relación
  estructural conocida con explicación. Cada arista: intensidad,
  evidencia, confianza, vigencia y actualización.
- Matriz/mapa de calor por ventana; «—» sin muestras suficientes.
- Relaciones positivas y negativas más fuertes con Δ frente a la
  ventana anterior.
- Divergencias: pares con |r30| ≥ 0,50 moviéndose hoy contra lo
  esperado sobre un umbral % editable. A investigar, no oportunidad
  confirmada.

## Contagio y ruptura

- Cadena de contagio desde un expediente elegido: activos conectados
  por aristas con evidencia, dirección potencial solo como hipótesis
  con evidencias e invalidación, sin señal de compra o venta. El
  propio expediente no cuenta como evidencia de contagio.
- Alerta opcional de ruptura de correlación (apagada por defecto):
  avisa si un par cambia su r de 30 días frente a la ventana anterior
  más que el umbral elegido (Δ ≥ 0,25 / 0,35 / 0,50), con
  enfriamiento de 24 h por par, al actualizar y en segundo plano si
  está activa. La notificación abre Intermercado.

## Límites honestos

- Yahoo puede dar el último cierre de mercado cerrado; la serie diaria
  de futuros e índices solo tiene días de cotización.
- La co-mención depende de los expedientes cargados y de su estado de
  verificación; no prueba relación económica.
- Las relaciones estructurales son contexto conocido, no medición; su
  fuerza real la dice la correlación calculada de cada ventana.

## Corrección 0.4.1 (reporte real en el RedMagic, 2026-12-17)

Dujani reportó con capturas: tarda mucho en cargar, no se puede
acceder a los gráficos, presionar el círculo del grafo no funciona,
BTC no va en tiempo real y la app se siente atorada. Causas raíz y
corrección:

- **Carga lenta**: la actualización era secuencial (30 peticiones de
  precios y noticias, una tras otra, más 12 de series históricas) y
  la pantalla no pintaba hasta terminar la última. Medido con las
  fuentes reales: secuencial ≈ 23 s todo y ≈ 9 s las series; en
  paralelo ≈ 3 s todo y ≈ 1,5 s los precios. Ahora cada fuente va en
  paralelo con timeout corto (6/8 s), pinta en cuanto responde sobre
  la caché, las series solo se descargan al abrir Intermercado y los
  motores corren en segundo plano tras pintar. Mientras carga se ve
  la caché con su antigüedad y «Cargando precio…», nunca «sin fuente
  verificada» si solo está cargando.
- **Gráficos inaccesibles**: las tarjetas de activo no eran tocables.
  Ahora tocar un activo en Inicio, Mercados o Radar abre su detalle
  con gráfico grande real (rangos 1H/24H/7D/30D/6M/1A, mínimo,
  máximo, fuente y hora) y botón de crear alerta de ese activo.
- **Círculos que no responden**: el grafo dibujaba nodos de 13 px y
  aceptaba toques a 44 px, sin convertir desde dp; en una pantalla
  densa eso es un círculo de ~4 dp imposible de tocar, y el detalle
  quedaba fuera de pantalla. Ahora nodo de 15 dp, radio táctil de
  30 dp, tolerancia de arista de 20 dp, desplazamiento automático
  al detalle y lista tocable equivalente de nodos y relaciones bajo
  el grafo. Celdas de la matriz más grandes (54×42 dp) y tarjetas
  tocables con el `onClick` de la propia tarjeta.
- **Tiempo real honesto**: el detalle abierto sondea el precio del
  activo visible cada 5 s por defecto (ajustable: apagado/3/5/10/30
  s), añade el punto al gráfico y muestra la hora del último dato.
  Es sondeo a la fuente, no streaming tick a tick, y se pausa en
  segundo plano para no gastar batería ni datos.
- **Fluidez**: agrupación de expedientes y correlaciones fuera del
  hilo principal; cálculos del grafo memorizados.

## 0.4.2-fase4 (miedo/codicia, velas, ballenas, declaraciones, todo el mercado)

Peticiones de Dujani del 2026-12-17 13:30–13:43 CST, con fidelidad visual
a las láminas aprobadas (`diseno-aprobado/01`–`05`, la 05 es la futurista
de Inicio/Mercados/Declaraciones/Ballenas): misma paleta, etiquetas,
composición, tarjetas cristal con borde luminoso, navegación inferior
Inicio/Radar/Alertas/Mercados/Secciones y velocímetro semicircular.

- **Carga prácticamente instantánea — causa raíz**: en 0.4.1 los precios y
  los 17 RSS competían por la red a la vez, Kraken no pintaba hasta
  terminar ticker + 5 OHLC, Yahoo esperaba a todos los activos y había
  carreras de estado que podían pisar precios recién pintados. Ahora:
  caché persistida (precios, mini-velas y miedo/codicia) pintada al
  instante, precios y miedo antes que noticias, cada activo pinta en
  cuanto responde su fuente, todo el estado con `update {}` y cada precio
  se persiste al llegar. Primera instalación: pintado progresivo desde la
  primera fuente que responde.
- **Tiempo real**: WebSocket público de Kraken v2 (ticker + velas 1 min)
  para las 5 cripto iniciales con reconexión y respaldo a sondeo; Yahoo y
  CoinGecko por sondeo declarado. Chip «EN VIVO» honesto según la vía.
- **Velas**: OHLC reales verdes alcistas y rojas bajistas en el detalle por
  rango (1H/24H/7D/30D/6M/1A) y mini-velas a la derecha de cada activo en
  Inicio, Mercados y Radar, actualizándose con el precio.
- **Miedo y codicia**: velocímetro 0–100 bajo el radar con aguja animada,
  clasificación, fuente alternative.me, hora, valor de ayer y caducidad;
  el termómetro propio de la app va separado y etiquetado distinto.
- **Ballenas**: compras/ventas masivas y desequilibrio del libro (Kraken),
  transferencias BTC/ETH/XLM/HBAR/XRP (mempool.space, Blockscout, Horizon,
  Hedera, XRPL) con umbral editable en USD y monedas, filtros, enlace al
  explorador, interpretación prudente e invalidación; etiquetado de
  exchange solo con dirección conocida con fuente (lista vacía en 0.4.2:
  «destino no identificado»). Tradicionales: volumen inusual Yahoo y
  Form 4 SEC con retraso; flujo institucional en tiempo real declarado
  no disponible. Alerta opcional desactivada por defecto con enfriamiento.
- **Declaraciones que mueven el mercado**: clasificación por actor
  (presidente/gobierno, banco central, CEO/empresario, empresa, regulador,
  analista, rumor) y acontecimiento (declaración, comunicado, resultados
  y guía, regulación, hack, ETF/flujos, macro), quién declara, fuente
  primaria u oficial, activos y clases afectadas enlazados, tono,
  verificación y reacción de precio medida («coincidió con», sin
  causalidad), ordenable por hora y por magnitud de reacción.
- **Todo el mercado sin excepción ni preferencia**: catálogo/buscador de
  criptomonedas (CoinGecko, páginas de 100 ordenables por capitalización,
  subidas, bajadas y volumen) y de activos tradicionales (Yahoo:
  Criptomonedas/Acciones/Materias primas/Divisas, buscador y listas);
  cualquier activo se abre en detalle con velas, se sigue con ★ y crea
  alertas igual que los demás. La lista inicial queda como seguimiento
  inicial editable.
- La fase 5 sigue sin implementarse en esta entrega; por orden de Dujani
  (2026-12-17 13:43 CST) las fases 5 a 10 van después, en orden, cada una
  con su rama, CI, APK firmada e imagen, aplicando todo lo anterior.
