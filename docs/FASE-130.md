# Fase 130 — Botones flotantes compra y venta (v1.3.4 Alfa)

Diecisiete puntos de Dujani, sin resumir:

1. **Compra minorista** — Mini botoncito verde flotando sobre la vela cuando se detecte compra minorista, sin importar si la vela es alcista o bajista, desaparece solo, estilo industrial de la aplicación.
2. **Compra institucional** — Mini botoncito verde flotando cuando se detecte compra institucional, desaparece solo.
3. **Compra ballena** — Mini botoncito verde flotando cuando sea compra de una ballena, desaparece solo.
4. **Venta minorista** — Mini botoncito rojo flotando cuando se detecte venta minorista, desaparece solo.
5. **Venta institucional** — Mini botoncito rojo flotando cuando se detecte venta institucional, desaparece solo.
6. **Venta ballena** — Mini botoncito rojo flotando cuando sea venta de una ballena, desaparece solo.
7. **Compra y venta de fondos y ETF** — Flujo de fondos y ETF comprando o vendiendo, detectado donde la fuente lo dé.
8. **Compra y venta de derivados** — Opciones y futuros, cobertura y apalancamiento, donde la fuente lo dé.
9. **Acumulación y distribución** — Compra silenciosa acumulando o venta distribuyendo por volumen y precio.
10. **Liquidez barrida** — Barrido de stops arriba o abajo antes de revertir.
11. **Orden grande oculta** — Orden iceberg grande partida en pedazos detectada por volumen repetido.
12. **Compra y venta por noticia** — Reacción inmediata a noticia relevante afectando ese mercado.
13. **Ballena moviendo a exchange** — Cripto moviéndose hacia exchange venta probable o saliendo compra probable, declarado probable.
14. **Minorista en pánico o euforia** — Ventas de pánico o compras de euforia por volumen y sentimiento.
15. **Institucional defendiendo nivel** — Compra o venta fuerte defendiendo soporte o resistencia Fibonacci.
16. **Sin inventar** — Cada botón solo si la fuente lo detecta de verdad, si no se declara sin dato, en todo el mercado sin excepción.
17. **Dónde se verían los mini botoncitos** — Flotando encima de la vela donde se detectó la compra o venta, dentro del contorno de la gráfica, sin tapar indicadores, desaparecen solos en unos segundos.

## Qué se implementó

- `graficas/BotonesFlotantes130.kt`: detección con velas OHLCV reales y libro de órdenes real. Minorista/institucional/ballena por volumen relativo a la mediana previa (x1.3/x2.5/x4) con cuerpo y cierre direccionales; ballena también si un nivel del libro concentra 25% o más del valor cerca del precio; pánico/euforia por volumen y rango extremos; liquidez barrida por mecha que supera máximo/mínimo previo y cierra dentro; defendiendo soporte/resistencia Fibonacci con rechazo y volumen; acumulación/distribución por rango estrecho y volumen creciente; orden oculta por volumen repetido en precio parecido.
- Fondos/ETF, derivados, compra/venta por noticia y ballena moviendo a exchange solo se dibujan si una fuente externa real entrega la señal (`SenalExterna130` con fuente); la gráfica hoy no tiene esa fuente y se declara sin dato bajo la gráfica, sin inventar el botón.
- `diseno/GraficoIndicadores121.kt`: mini botones industriales verdes compra / rojos venta con borde cobre y punta hacia su vela, dentro del contorno, máximo seis recientes y dos por vela, se apagan solos a los seis segundos de la detección nueva.
- Prueba `Fase130Test` y versión v1.3.4 vc131.

## Límites honestos

- La clasificación minorista/institucional/ballena es por tamaño relativo de volumen y libro, no identidad real del comprador; sin volumen real no hay botón de tamaño.
- Pendiente comprobación de Dujani en su RedMagic; su captura manda. No perfecto ni 1:1 por compilación o CI.
- Publicar automáticamente en el repositorio como más reciente con su commit, resumen solo en el commit, sin instalar por Muse.
