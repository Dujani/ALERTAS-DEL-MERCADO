# Fase 24 — reconstrucción elemento por elemento (cinco puntos)

Base `fase23-scroll-ci` `b315844`, rama `fase24-reconstruccion`,
versión 1.1.10-fase24 vc27. Modalidad 3 Teléfono Android + GitHub:
CI compila/prueba/captura en emulador qemu efímero (nunca
`emulator-5554` ni el RedMagic), firma en Termux, Dujani instala
y valida. Sin release, `main` intacto.

## Cinco puntos (orden de Dujani, método Inicio fase 18)
1. Inventario píxel por imagen: tabla de las 53 abajo.
2. Código nuevo por componente: `Fase24Ui.kt` sustituye al panel
   genérico fase 20 en todas las pantallas; cada panel sigue la
   distribución de su lámina elemento por elemento.
3. Motores reales físicos en APK: SceneView/Filament (globo
   Inicio ARM64), Haze cristal, AGSL; Canvas solo dibuja datos.
4. Datos reales del estado; sin dato, estado honesto y
   PRÓXIMAMENTE rojo pulsable (ETF, Regiones geográficas,
   Banxico/BLS/INEGI, Sentimiento social).
5. Captura CI qemu + SSIM/PSNR/DeltaE honesto; clase E medida en
   fases anteriores, sin declarar 1:1 ni 100 % sin medición.

Inicio fase 18, traducción fase 19, deduplicación de alertas y
cabecera/navegación hexagonales fase 23 intactas. El cuerpo
funcional completo de cada pantalla sigue debajo del panel con
sus controles reales.

## Paneles reconstruidos en esta fase (elemento por elemento)
- RADAR: mapa mundial de puntos con arcos y nodos por variación
  real, leyenda Bajo/Medio/Alto/Crítico, trío de cifras y
  REGIONES por grupo con barras segmentadas.
- MERCADOS: trío Riesgo/Volatilidad/Actualizado, índice global
  con serie real normalizada y mayor movimiento; sin duplicar la
  tabla del cuerpo.
- ALERTAS/HISTORIAL: pestañas CRÍTICO/ALTO/MODERADO con conteo
  real, tarjeta principal con medidor, nivel, gráfico y cajas
  Evidencias/Evolución.
- NOTICIAS: chips, titular principal con gráfico a la derecha,
  etiquetas de categoría/estado de expediente y segundo titular;
  traducción con marca intacta en el cuerpo.
- INTERMERCADO: grafo en anillo (BTC/NASDAQ/ORO/USD/MXN/
  PETRÓLEO), CORRELACIONES CLAVE Pearson reales de las series y
  lectura sin causalidad.
- IA: ESCENARIOS con barras, INVALIDACIÓN en caja roja y
  EXPLICACIÓN con evidencias/riesgos reales del análisis.
- FLUJOS/BALLENAS: diagrama de nodos con flechas curvas
  (ETF PRÓXIMAMENTE rojo, EXCHANGES, STABLECOINS, ORO, LIBRO/
  BALLENAS) y liquidez por destino con estado real.
- OPORTUNIDADES: HIPÓTESIS, gráfico, CONFIANZA y evidencias a
  favor/en contra en dos columnas.
- RIESGOS: MAPA DE CALOR en rejilla HOY/3D/7D/14D/30D desde
  variación/anomalía Z reales, RIESGOS ACUMULADOS y CONTAGIO.
- CALENDARIO: EVENTO CLAVE con cuenta atrás en 4 cajas, impacto
  y próximos eventos reales con expectativa/anterior si existen.
- SIMULADOR: gráfico multilínea real BTC/XRP/ORO/NASDAQ,
  escenario Pesimista/Base/Optimista y activos a comparar.
- EVALUACIÓN: trío Precisión/Aciertos/Falsos con denominador
  real, precisión por tipo y acumulada.
- INFORMES: pestañas, resumen, donut de precisión real y
  alertas por día en barras con conteo real.
- FUENTES/VIGILANCIA: salud, filas de proveedor con latencia y
  barra, motores físicos y estado de servidor honesto.
- CONSOLIDACIÓN, AJUSTES (modos 2×2) y SECCIONES (rejilla).

## Inventario 53 imágenes → estado fase 24
Láminas 01–04 (IMG-41..44): paneles de sus 16 pantallas
reconstruidos arriba; cuerpo funcional debajo. Láminas restantes
(IMG-45..53): compuestas/duplicadas de las mismas pantallas,
mapeadas a los mismos paneles. Fase-por-fase IMG-01..40: pantalla
principal de cada fase con panel fase 24; subpantallas (detalle
de alerta, reglas, seguimiento, expediente, contradicciones,
declaraciones, matriz, cadena de contagio, divergencias, clave/
límite, evidencias, modos IA, backend, push, autodiagnóstico,
escenarios, calibración, aprendizaje, manual, seguridad,
actualización) conservan cuerpo fases 20–22 y quedan como
pendiente exacto de reconstrucción elemento por elemento en la
continuidad, sin declararlas completas.

## Pendiente exacto
- Reconstrucción elemento por elemento de las subpantallas
  listadas arriba (cuerpo, no solo panel).
- Capturas visuales CI de pantallas que el emulador swiftshader
  no logra lanzar (ver informe visual de la corrida).
- Comprobación de Dujani en su RedMagic instalando encima de la
  fase 23: su captura manda.
