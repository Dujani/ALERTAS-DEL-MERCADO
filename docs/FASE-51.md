# FASE 51 — RADAR SIN CONTORNO Y CAMPANA FUNCIONAL

Orden de Dujani con capturas de CONTAGIO, ANOMALÍAS y
ALERTAS (2026-12-20):

- CONTAGIO (primera imagen) con el mismo diseño de radar
  que ANOMALÍAS (segunda imagen): puntos brillantes con
  halo naranja, fondo con textura, línea naranja recorriendo
  los puntos y núcleo rojo bajista / verde alcista según la
  variación real. Sustituye el mapa de nodos plano anterior;
  riesgo, correlación media, aristas y rutas de contagio
  reales se conservan debajo.
- El círculo del radar SIN contorno en ambas: fuera el aro
  exterior cobre grueso con glow, el anillo brillante y las
  marcas del borde; quedan los anillos concéntricos finos
  interiores, la cruz, el barrido y los puntos.
- La imagen/fondo del radar ampliada a la totalidad del
  contorno del panel DETECCIÓN EN VIVO (y del mapa de
  contagio): `PanelRadar51` a sangre, sin el relleno
  interior de la placa; textura, microlineas y granulado
  cubren todo el rectángulo del panel, no solo el disco.
  El mismo radar sin contorno se aplica donde ya había
  radar (RADAR EN VIVO y VIGILANCIA).
- Campana de alertas funcional: la insignia contaba las
  alertas disparadas (2) pero la pantalla ALERTAS solo
  listaba reglas (0), así que tocarla parecía no funcionar.
  Ahora ALERTAS lista ALERTAS DISPARADAS (N) con cada
  alerta tocable hacia su detalle (008), en los filtros
  Todas y Disparadas.
- Firebase integrado: `app/google-services.json` del
  proyecto Alertas de mercado (`cryptoalertai-a2c3e`,
  paquete `com.dujani.cryptoalert` verificado) con el
  plugin `com.google.gms.google-services` 4.4.2 y
  firebase-messaging (BoM 34.11.0). El token FCM se pide
  al abrir y se guarda local; el servicio
  `ServicioPushFcm` ya existía. Para enviar push con la
  app cerrada sigue haciendo falta el servidor que envíe
  (backend Casa/Rentado con la credencial del proyecto);
  sin servidor no se finge envío 24/7.
- Nombre de la aplicación: ALERTAS DEL MERCADO en
  cabecera y ALERTAS DEL MERCADO en el escritorio.
- Repositorio GitHub renombrado a
  `Dujani/ALERTAS-DEL-MERCADO` (antes CryptoAlertAI);
  GitHub redirige la URL anterior.

Versión 1.1.36-fase51 vc53, rama
`fase51-radar-sin-contorno` desde fase50 `1a9f6b1`.
Sin instalar por Muse y sin release. La captura de
Dujani en su RedMagic manda.

- Actualización real sin excepción: detecta Alpha, Beta,
  Release y Estable desde `Dujani/ALERTAS-DEL-MERCADO`
  (Atom + update.json sin caché), ventana de aviso con
  canal y tamaño de la nueva; el botón DESCARGAR lleva al
  apartado Actualización (039), donde NUEVA/TAMAÑO son los
  reales de la release y se descarga con progreso 0–100
  solo si se acepta. AVISARME desactivado (persistido): no
  avisa hasta comprobar a mano en ese apartado.
- Secciones y todas las placas: mismo diseño industrial
  de placas con relieve en grafito/cobre/ámbar; fuera el
  azul verdoso del shader de fondo y del panel radar.
- Release publicada autorizada por Dujani con APK firmada
  y update.json para que la detección funcione de verdad.

- 19 links en Proveedores Ballenas (014): 9 proveedores
  (Arkham, Whale Alert, Lookonchain, Nansen, CoinGlass,
  CryptoQuant, Santiment, DexCheck, Glassnode) y 10
  exploradores con API pública (Etherscan, BscScan,
  PolygonScan, Arbiscan, BaseScan, Solscan, Blockchair,
  Blockchain.com, Blockstream, TronScan). Cada uno abre su
  link y su API/docs; donde la API pide clave, campo para
  guardarla cifrada (AES-256-GCM Keystore) solo en el
  teléfono, enmascarada, con borrado. Sin clave:
  PRÓXIMAMENTE rojo y no se consulta.

- Flujo ETF (045): fuentes SoSoValue, Farside, BTC ETF y
  ETH ETF de Farside, CoinGlass ETF, CoinFlows, The Block,
  Glassnode y Arkham, con link y API/docs; clave cifrada
  donde la API la pide (CoinGlass, Glassnode, Arkham,
  compartida con Proveedores). Sin API pública verificada
  o sin clave, el flujo se declara PRÓXIMAMENTE y no se
  inventa ninguna cifra.

- Regiones y sentimiento (046): 29 links de fuentes
  mundiales (Chainalysis, TRM, Allium, Crystal, Elliptic,
  Coin Dance, Google Trends, Similarweb, GDELT, ACLED,
  Kaiko, Coin Metrics, CCData, CoinGecko, CoinMarketCap,
  DefiLlama, Dune, FMI, Banco Mundial, OCDE, BIS, FRED,
  UNCTAD, WTO, Eurostat, BEA, BLS, Banxico e INEGI), con
  link y API/docs; clave cifrada donde la API la pide.
  Sin fuente verificada en app no se inventa sentimiento
  por región: PRÓXIMAMENTE honesto.

- Calendario (047): 42 links — México 10 (Banxico, INEGI,
  SHCP, BMV, BIVA, DOF, SENER, SAT, Cetes Directo,
  CONASAMI), EEUU 14 (Fed, BLS, BEA, Census, Tesoro, SEC,
  CFTC, EIA, FRED, Atlanta/NY/Cleveland/Chicago/Dallas
  Fed), internacionales 12 (BCE, Eurostat, BoE, BoJ, BoC,
  RBA, SNB, FMI, Banco Mundial, OCDE, BIS, OPEP) y
  complementarios 6 (Investing, Trading Economics,
  FXStreet, Forex Factory, DailyFX, Nasdaq). Link y
  API/docs en cada uno; clave cifrada donde la API la
  pide. Sin fuente verificada no se inventan eventos.
