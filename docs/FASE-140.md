# Fase 140 — Fuente actual también dentro de la gráfica

Dos puntos de la captura de Dujani (2026-12-24):

1. Al cambiar el tipo de fuente, las letras que están
   dentro de la gráfica también lo detectan: nombres de
   indicadores (MAPA DE CALOR, BOLLINGER, VWAP, ICHIMOKU,
   FIBONACCI, VOLUMEN, RSI, MACD) y las mini ventanas de
   compra/venta se dibujan con la fuente actual elegida
   (sistema, serif, mono, redonda o personalizada
   descargada/subida) y cambian al cambiarla. La causa
   era que el Canvas de la gráfica usaba siempre la
   fuente del sistema en negrita.
2. Los números y los porcentajes de la gráfica también:
   valores junto a cada indicador, porcentajes de
   Fibonacci, niveles 70/50/30 del RSI, grados del radar,
   MIEDO/CODICIA y escala 0/50/100 del velocímetro y los
   meses ENE a DIC de las gráficas de miedo/codicia.

Dónde: `Fuentes54.typefaceCanvas140` resuelve la fuente
elegida a un Typeface de Canvas; lo usan
`GraficoIndicadores121`, `PrimitivasPantallasUi`
(velocímetro y radar), `MiedoGrafico90` y
`MiedoPropio120`. Prueba `Fase140Test`.
