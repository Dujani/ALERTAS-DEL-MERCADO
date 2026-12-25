<!-- © 2026 Dujani. Todos los derechos reservados. -->

# Fase 151 — Corrección de los once fallos de la fase 148

Versión 1.5.5 Alfa, versionCode 152. Rama
`fase151-correccion148` desde fase 150 (`dd70bf5`).
Corrección insertada en secuencia por autorización expresa
de Dujani, sobre la verificación solo informe de la fase
148 v1.5.2 Alfa. Once puntos:

1. **Farside bloqueado sin inventar el flujo ETF.**
   Verificado en vivo el 2026-12-25: Farside responde 403
   en `/btc/`, `/eth/`, `www` y la ruta de datos completa
   (bloqueo Cloudflare); su RSS responde pero no trae el
   flujo diario completo. Ninguna fuente gratuita sin
   clave de la lista unificada publica el flujo diario
   completo BTC+ETH: iShares/BlackRock, Bitwise, Grayscale
   y Fidelity publican tenencias de un solo fondo (dato
   incompleto; no se mezcla ni se vende como flujo total,
   y no se calcula entrada/salida sin dato completo con
   fecha y monto). SoSoValue sí publica el flujo neto
   diario completo con clave gratuita oficial verificada
   en su documentación: plan Free 10.000 llamadas/mes y
   100/minuto, sin tarjeta, cabecera `x-soso-api-key`;
   sin clave su API responde 401 (medido). La app usa
   Farside si responde y SoSoValue si Dujani guardó su
   clave gratuita en Administración de APIs, declarando
   fuente, fecha, monto y que es flujo neto publicado (no
   calculado desde tenencias, nunca mezclados). Si ninguna
   responde con dato real completo, FONDOS/ETF queda con
   PRÓXIMAMENTE en rojo y su motivo, y la opción con clave
   gratuita y las de pago (CoinGlass y demás) se presentan
   con costo verificado antes de activar nada; nada de
   pago se activa sin su orden.
2. **Evidencia completa en mini ventana y Análisis IA.**
   Cada mini ventana FONDOS/ETF y DERIVADOS lleva segunda
   línea con fuente, dato real que la provocó y
   antigüedad, con la fuente y tamaño elegidos, creciendo
   en alto sin amontonar (la organización por tercios
   reparte con ese alto). Bajo la gráfica, la línea
   tocable EVIDENCIA abre fuentes combinadas, hora de
   consulta, edad del dato, umbral superado o no, fuentes
   que no respondieron o no alcanzaron el umbral y
   diagnóstico de peticiones y tiempos; la misma evidencia
   completa vive en Análisis IA (`AnalisisIa10_95`), sin
   quitar información.
3. **Hyperliquid en el catálogo.** La verificación usa la
   petición que cada fuente exige de verdad: Hyperliquid
   por POST `metaAndAssetCtxs` (con GET responde 405,
   medido, causa del falso no alcanzable) y SoSoValue con
   su cabecera de clave si está guardada. Cada resultado
   dice respondió, bloqueo, límite de velocidad, tiempo
   agotado, pide clave o caída, en vez de no alcanzable
   genérico.
4. **Falsos no alcanzables y clasificación uniforme.** La
   misma clasificación distingue bloqueo (403/405/451),
   límite (429), tiempo agotado, clave faltante (401),
   respuesta vacía y caída, con reintento corto (3
   intentos, espera creciente, sin reintentar bloqueo ni
   clave) antes de declarar no alcanzable una fuente
   pública, declarando que el resultado es desde la red
   del teléfono en ese momento. Binance y Bybit declaran
   por separado datos públicos sin clave y clave solamente
   para cuenta u órdenes bloqueadas, igual en catálogo y
   administrador de gratuitas. SoSoValue queda clasificado
   igual en ambos según su acceso real verificado (clave
   gratuita con registro), sin activar pago ni fingir
   datos.
5. **Sin guardar fallos en caché.** Fallo de red,
   respuesta vacía, bloqueo o cambio de formato no se
   guardan cinco minutos como resultado válido: se
   reintenta con espera corta y creciente en el mismo
   ciclo y la caché por fuente solamente guarda respuestas
   reales completas validadas por su parser, con su hora;
   la antigüedad se declara en la evidencia y cada fuente
   ausente deja motivo en diagnóstico
   (`FuentesExternas148.diagnostico151`) y en Análisis IA,
   sin inventar señal ni tragar el error en silencio.
6. **Descarga solo donde se dibuja, sin duplicados y en
   paralelo.** Las fuentes externas solamente se descargan
   en gráficas con velas visibles donde las mini ventanas
   se dibujan; la descarga del mismo símbolo se comparte
   entre gráficas (una sola en curso por símbolo) y las
   fuentes se piden en paralelo en segundo plano (pool de
   4) en vez de una tras otra, sin congelar la pantalla y
   cuidando datos y batería, declarando peticiones y
   tiempos en el diagnóstico y en la línea de evidencia.
7. **SEC EDGAR fuera de conectadas.** Sale de la lista
   interna de conectadas a mini ventanas y queda solamente
   como catálogo con su acceso real declarado, hasta
   conectarse de verdad con formularios 8-K y resultados
   oficiales en su fase; ninguna lista ni pantalla afirma
   una conexión que el código no hace.
8. **DERIVADOS calibrado.** Combina financiamiento real,
   interés abierto real y su cambio entre consultas reales
   de OKX, Hyperliquid y Deribit en puntuación declarada
   de presión compradora o vendedora probable: cada fuente
   aporta en escala con tope ±2 (OKX funding/0,0001,
   Hyperliquid funding-hora/0,00005, Deribit
   ln(call/put)/ln(1,15) con su retraso de 8 h declarado),
   el cambio de OI ≥2 % refuerza ×1,25 o debilita ×0,75 el
   signo del funding sin crear dirección solo, y la
   ventana aparece solo si la combinación supera |1,00|
   (una fuente sola necesita el doble de su umbral),
   siempre con evidencia de qué fuente aportó, qué valor
   trajo, qué superó y qué quedó neutro. Con los valores
   reales medidos el 2026-12-25 (OKX 0,00001907,
   Hyperliquid 0,0000125/h) la puntuación queda bajo el
   umbral: no aparece por ruido normal ni se vende presión
   probable como identidad real.
9. **Pruebas con respuestas reales grabadas y fallos.**
   `Fase151Test` usa respuestas reales grabadas y
   limpiadas de OKX, Hyperliquid y Deribit del 2026-12-25
   y el formato oficial documentado de SoSoValue, además
   de sintéticos, y prueba bloqueo, tiempo agotado,
   respuesta vacía, caída, clave faltante, reintento,
   umbrales y puntuación (ruido real sin ventana, presión
   significativa con ventana), evidencia visible y
   descarga solo con velas, verificación correcta de
   Hyperliquid por POST y que SEC EDGAR no figure
   conectada sin entregar dato. La caché sin guardar
   fallos queda fijada en código y prueba de lectura.
10. **Visuales y desplazamiento de CI sin esconderlos.**
    Revisado trabajo por trabajo en las corridas 148/149:
    los 4 visuales fallaban en el paso Capturar pantalla
    con artefactos de ~1,5 KB sin ningún PNG, y los scroll
    fallidos (Intermercado, Inicio, Evaluación, Historial,
    Noticias, Vigilancia, Consolidación y otros según la
    corrida) dejaban artefactos de ~0,5 KB sin PNG:
    `screencap` colgado agotaba 60 s × 5 intentos por
    pantalla y el paso moría a los 15 min, con 12 pantallas
    por trabajo visual y 12 emuladores en paralelo entre
    visual y scroll. Corrección sin borrar trabajos ni
    bajar la exigencia (mismo PNG validado por cabecera y
    tamaño): captura por `adb exec-out` con timeout de
    25 s y 3 intentos con relanzamiento, pantalla despierta
    y sin bloqueo, visual repartido en 8 trabajos de 6
    pantallas, máximo 4 emuladores en paralelo por trabajo
    y tiempos de paso/trabajo 25/35 min. El estado real
    completo de CI se declara al publicar; no se declara
    verde una corrida que no lo esté.
11. **Su comprobación en el RedMagic manda.** Tras
    corregir, compilar, firmar y publicar automáticamente
    como más reciente sin instalar nada, queda su
    comprobación exacta: detección y actualización encima
    sin perder datos, BTC y ETH con hora de captura para
    DERIVADOS y FONDOS/ETF con fuente, fecha y monto (o
    PRÓXIMAMENTE rojo con motivo si Farside sigue bloqueado
    desde su red y no hay clave gratuita de SoSoValue
    guardada), SOL o XRP con presión real significativa,
    ventanas sin amontonarse verdes arriba y rojas abajo
    con línea y segunda línea de evidencia, gráfica sin
    congelarse ni cerrarse y catálogo corregido desde su
    red. No se declara correcto en su dispositivo hasta que
    su captura lo confirme.

Dónde: `graficas/FuentesExternas148.kt`,
`graficas/BotonesFlotantes130.kt`,
`diseno/GraficoIndicadores121.kt`,
`diseno/PrimitivasPantallasUi.kt`,
`analisis/Algoritmos31.kt`, `apis/CatalogoApis.kt`,
`apis/ApisGratuitas.kt`, `.github/workflows/build.yml`,
`tools/capturar_ci.sh`, `tools/scroll_ci.sh`. Prueba nueva
`Fase151Test`; pruebas heredadas de versión actualizadas a
versionCode 152 y `1.5.5-fase151`.

Honesto: no perfecto ni 1:1; falta su comprobación en el
RedMagic y su captura manda. Sin ejecutor de órdenes
reales.
