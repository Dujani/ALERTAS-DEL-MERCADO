# Fase 18 — Solo Inicio reconstruida desde cero píxel a píxel

Autorización de Dujani (2026-12-18 15:41 CST): procesar el clon pese al
aviso para la fase 18 completa, rama `fase18-inicio`, CI verde con
captura y SSIM, firma en Termux con su clave sin leer ni mostrar la
contraseña, entregar APK, sin instalar ni publicar release.
Base: `fase17-relieve-unoauno` HEAD `e35e584`. Versión 1.1.4-fase18
vc21. Referencia: imagen OMEGA 1008×2240 (BTC 97.842, índice 72,
señal 94%) + concepto 3D con globo; evidencia real: captura RedMagic
fase 17 (radar vacío oscuro, velocímetro simple, señal sin niveles,
gráfico cortado, navegación rectangular). SSIM fase 17 contra la
referencia nueva, medido localmente con la misma ventana 11×11 de
`tools/comparar_visual.py`: **0,3321** (MAE 34,11). Es la línea base a
superar; no se afirma 1:1 ni 100 %.

## Inventario elemento → medida/HEX → componente

Proporciones sobre el alto de la referencia (2240 px): cabecera
3,5–9 %, radar/índice 10–33,5 %, señal 34,5–52,5 %, gráfico
53,5–76 %, oportunidades 77–92,5 %, navegación 93–99 %. Fondo
dominante medido `#000916`; panel `#020B18`–`#07263F`; verde
`#2DFF6E`, cian `#22D8F5`, rojo `#FF3B47`, ámbar `#FF8A00`, amarillo
`#FFE600`, violeta MACD `#B44DFF`, naranja BTC `#F7931A`.

| Elemento | Medida/forma en referencia | Componente fase 18 |
|---|---|---|
| Cabecera | Icono hexagonal izq., «CRYPTO ALERT» 11sp tracking, «AI OMEGA» blanco + «300%» verde, subtítulo cian, campana con badge y perfil hexagonales der. | Solo con Inicio activa (compartido imprescindible, documentado): icono aprobado animado (tocar = actualizar), campana → Alertas con badge real, perfil → Ajustes con punto verde |
| Paneles | Bisel esquinas cortadas, doble borde cian→verde, corchetes, glow, cristal oscuro | `PanelInicio`: `formaBiselada(11dp)`, Haze 1.7 blur/tinte, AGSL `FondoShaderOmega`, borde degradado + interior + corchetes; **sin banda diagonal** de `relieve1000` |
| Radar | 57 % ancho, globo luminoso central, órbitas inclinadas, anillos, arco de puntos verde→rojo der., chips BTC/ETH/SOL con precio, leyenda COMPRA/VIGILANCIA/VENTA | `RadarOmega`: globo PBR SceneView/Filament en ARM64 físico; respaldo Compose esfera radial con meridianos/paralelos y 3 órbitas; barrido fino; puntos por variación real; chips con precios reales |
| Índice | 43 % ancho, arco grueso degradado rojo→ámbar→amarillo→verde, ticks, aguja blanca corta, 72 grande, CODICIA, MIEDO/CODICIA 0/100, actualizado, sparkline | `IndiceOmega`: 60 segmentos degradados con glow, ticks, aguja; valor/clasificación reales alternative.me; sparkline con relleno de la serie BTC real |
| Señal IA | Chip IA, ALTA CONFIANZA 94 %, ACTIVA, BTC/USDT, +12,47 %, precio + delta 1 h, ENTRADA/OBJETIVO/STOP LOSS, anillo 94 %, fuerza segmentada, botón degradado | Niveles calculados de velas reales: ENTRADA = apertura de la ventana, OBJETIVO = resistencia (máx. cierres) ×1,035, STOP = soporte (mín. cierres) ×0,984; sin velas = «sin dato». No es certeza ni recomendación. Confianza = puntuación real de la alerta destacada; fuerza = confianza+5 (máx. 99) |
| Gráfico | Selector 15m/1H/4H/1D/1S, OHLC, velas verdes/rojas, medias cian/violeta, eje $92K–$100K, etiqueta último precio, horas/Ahora, barras inferiores | `GraficoVelasInicio`: rejilla, velas reales, MA7/MA21, eje calculado, etiqueta verde último precio, selector funcional (recorta/agrega velas reales). Barras = amplitud de cada vela (la fuente no da volumen por vela; el volumen real va en VOLUMEN como ratio vs media) |
| Indicadores | VOLUMEN / RSI (14) / MACD con valor y estado | RSI/MACD reales (`rsi()`, `macd()` de Fase6Core sobre cierres); VOLUMEN = `volumenRatio` real (× y % vs media); sin dato honesto si falta |
| Oportunidades | ETH/SOL/XRP con icono, sparkline, variación, COMPRA/VENTA/VIGILAR + % | Iconos con volumen (diamante ETH, barras SOL, X XRP), sparkline con relleno, etiqueta por variación real (≥2 COMPRA, ≤−2 VENTA, resto VIGILAR), % = 68+2,5·|variación| (máx. 97), toque abre detalle |
| Navegación | Hexágonos, Alertas central elevada con badge | Solo con Inicio activa: `FondoHexNav` hexagonal en los 5 destinos reales (Inicio/Radar/Alertas/Mercados/Secciones). No se renombra a Portafolio/Ajustes porque esos destinos no existen como tales; se conserva el acceso real a Secciones |

## Alcance y límites

- Solo Inicio: lógica, BD, API, actualización y demás pantallas
  intactas. Compartidos tocados imprescindibles y documentados:
  cabecera y navegación **condicionales a Inicio activa** en
  `MainActivity.kt`, maqueta CI (`estadoEjemploCaptura`: precios y
  valores de la referencia solo en captura) y mapa de comparación
  (`INICIO` → `fase18-inicio.webp`, recorte completo sin marco).
- Datos reales en uso normal; maqueta solo con extra `ejemplo` en CI.
- Tipografía: la de la referencia no es identificable con licencia;
  se usa la del sistema en ExtraBold. Icono de cabecera: el aprobado
  (globo radar diseño 13), no el Ω de la imagen generada.
- En emulador CI el globo es el respaldo Compose luminoso; el PBR
  Filament solo corre en ARM64 físico (RedMagic), pendiente su
  comprobación: globo 3D girando, cabecera campana/perfil, niveles de
  la señal con datos reales, gráfico completo sin corte,
  oportunidades y navegación hexagonal en una pantalla.
