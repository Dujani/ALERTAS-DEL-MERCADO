# Fase 126 — Anchos volumen/RSI/MACD y quitar fondo negro (v1.3.0 Alfa)

Dujani pidió, con sus capturas del gráfico y de la
notificación, todo detallado sin resumir nada:

1. Volumen 10 por ciento menos ancho: el apartado de
   volumen pasa de peso 1.0 a 1.0 x 0.90 dentro del
   contorno, alineado con las velas.
2. RSI 40 por ciento menos ancho: de 1.45 a 1.45 x 0.60,
   con su línea morada y niveles 70, 50 y 30 visibles
   completos.
3. MACD 50 por ciento menos ancho: de 1.45 a 1.45 x 0.50,
   con histograma verde y rojo y líneas azul y naranja
   completas. El espacio liberado lo ganan las velas.
4. Quitar el fondo negro: la gráfica ya no pinta el
   degradado negro sólido; lleva el mismo fondo que ya
   tiene la aplicación en sus placas (metal, textura,
   shader y marco), con relleno mínimo para que la
   información llegue de ancho izquierdo a derecho y de
   altura arriba a abajo completa. Los nombres a la
   izquierda ya no llevan rectángulo negro detrás (sombra
   tenue en el texto) y la tarjeta de notificación ya no
   lleva fondo negro, va transparente sobre la
   notificación.

Dónde: `diseno/GraficoIndicadores121.kt`,
`diseno/PrimitivasPantallasUi.kt` (Grafico43) y
`res/layout/notificacion_tarjeta114.xml`, con prueba
`Fase126Test`.

Pendiente comprobación de Dujani en su RedMagic. Su
captura manda; no se declara perfecto ni 1:1.
