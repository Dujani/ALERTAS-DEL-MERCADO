# Fase 8 — Escenarios, oportunidades/riesgos, simulador, informes, memoria histórica e investigación profunda

Versión 0.8.0-fase8 (versionCode 10), rama `fase8-escenarios-simulador`
desde `fase7-backend-24-7`. Diseño clon de `fase08-escenarios.webp`,
`fase08-oportunidades-riesgos.webp`, `fase08-simulador.webp` y
`fase08-informes-memoria.webp` aplicando
`docs/PROMPT-CLONACION-IMAGEN.md`: etiquetas tal cual (ALCISTA /
NEUTRAL / BAJISTA, PROBABILIDAD, Evidencias, Invalidación, Objetivo,
OPORTUNIDADES, RIESGOS, SCORE/RIESGO, Parámetros, Capital, Riesgo
Conservador/Moderado/Agresivo, Horizonte, Resultado por escenario,
Ejecutar simulación, DIARIO/SEMANAL/IA, Historial de escenarios,
Investigación profunda, Iniciar investigación), paleta HEX medida,
tarjetas cristal con borde neón y glow, componentes modulares, nunca
la captura como fondo. Las cifras de las imágenes son de ejemplo: en
la app, datos reales o aviso honesto. El capital del simulador va en
USD (la referencia lo muestra en euros de ejemplo).

## Qué hace

- **Escenarios** (sección Oportunidades): selector de cualquier activo
  seguido (todo el mercado sin preferencia), precio y velas reales,
  tres escenarios con probabilidad **estimada** por reglas visibles
  (EMA 20/50, RSI, MACD, variación 24 h, volumen, soporte/resistencia
  60 días, miedo/codicia) que suma 100 con mínimo 5 por escenario,
  evidencias, invalidación, rango/objetivo estimado, confianza por
  cobertura y riesgos. Sin 30+ cierres diarios reales no se inventa
  probabilidad: se declara. Botón para guardar en memoria histórica.
- **Oportunidades y Riesgos**: puntuación 0–100 separada por activo
  seguido con desglose tocable (impulso, tendencia, RSI, MACD,
  volumen, volatilidad), cobertura declarada (serie real o solo
  precio), mini-velas reales, conteos DETECTADAS/ACTIVOS y sesgo
  general. No son señales de compra/venta.
- **Simulador**: Capital 100–50.000 USD, Riesgo
  Conservador/Moderado/Agresivo (exposición 30/60/100 %, resto en
  efectivo), Horizonte 1–24 meses. Resultado por escenario desde
  **ventanas históricas reales** del activo (percentiles 25/50/75,
  peor/mejor ventana y peor caída dentro de ventana). Si la serie no
  alcanza el horizonte se usa el máximo real y se declara. Sin
  comisiones/impuestos/deslizamiento, declarado. Cada simulación se
  guarda en memoria.
- **Informes**: DIARIO/SEMANAL/IA generados desde datos reales
  cargados (miedo/codicia, puntuaciones, anomalías, expedientes con
  enlace, calendario macro), guardados en memoria y exportables por
  el menú compartir de Android (texto). No se finge un PDF con tamaño
  inventado como en la imagen de ejemplo.
- **Memoria histórica**: Room v9 (migración 8→9 conservando datos),
  tabla `memoria_fase8` con escenarios, informes, simulaciones e
  investigaciones (hora de México, precio al guardar, probabilidad
  estimada). Estado medido del escenario: EN CURSO (<24 h), ACIERTO,
  NO SE CUMPLIÓ o SIN DATO comparando con el precio actual real.
- **Investigación profunda**: análisis a demanda del activo elegido
  con precio, puntuación y desglose, indicadores locales, escenarios,
  correlaciones 30 días (sin causalidad), expedientes enlazados a la
  fuente original y límites. Se guarda y se exporta igual que un
  informe.

## Límites honestos

- Probabilidades y puntuaciones son estimaciones por reglas visibles,
  no probabilidades medidas ni asesoría financiera.
- El simulador resume el pasado cargado (series Kraken/Yahoo de ~6
  meses); no proyecta ni garantiza rendimientos.
- Activos seguidos sin serie diaria cargada puntúan solo con
  precio/variación/volumen y la cobertura lo dice; los escenarios
  exigen serie real.
- Sin SSIM/PSNR: no se captura en el teléfono de Dujani; su captura
  comparada con `fase08-*.webp` es la evidencia que manda.
