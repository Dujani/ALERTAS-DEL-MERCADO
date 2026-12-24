# Fase 129 — Sincronización indicadores con velas (v1.3.3 Alfa)

Doce puntos de Dujani, sin resumir:

1. **Mapa de calor compra venta neutro** — Pintar detrás de
   las velas el calor real del libro de órdenes verde compra,
   rojo venta y oscuro neutro difuminado sin tapar velas,
   moviéndose junto con el mercado, las noticias y los
   algoritmos como las velas.
2. **Bollinger azul sobre velas** — Banda superior e inferior
   azul siguiendo velas reales, moviéndose sincronizada con
   precio, temporalidad y mercado sin mezclar otro activo.
3. **VWAP morado sobre velas** — Precio promedio ponderado
   por volumen real en morado, moviéndose sincronizado con
   las velas y declarando sin volumen donde no haya.
4. **Ichimoku nube verde roja** — Nube translúcida verde y
   roja sobre velas, moviéndose sincronizada con tendencia,
   soporte y resistencia sin tapar velas.
5. **Fibonacci dorado porcentajes** — Líneas doradas 0.0,
   23.6, 38.2, 50, 61.8 y 100 por ciento desde máximo y
   mínimo reales, actualizándose sincronizadas con el tramo
   visible.
6. **Volumen abajo contorno** — Barras volumen real verdes y
   rojas alineadas con cada vela, moviéndose sincronizadas
   con la fuerza de compra y venta.
7. **RSI abajo contorno** — Línea RSI entre 30 y 70 con
   cierres reales, moviéndose sincronizada en el tiempo con
   las velas de arriba.
8. **MACD abajo contorno** — Barras MACD verdes y rojas con
   línea de señal, moviéndose sincronizadas con cruces e
   impulso.
9. **Interno votando visible activado** — Todos votarán por
   dentro con 31 y 50 algoritmos, noticias, IA y aprendizaje,
   encender o apagar cada uno sin perder cálculo interno.
10. **Sin inventar declarando faltante** — Sin libro, volumen
    o velas suficientes se declarará sin dato o
    PRÓXIMAMENTE rojo con motivo, no dibujado inventado.
11. **Nombres izquierda cada indicador** — A la izquierda
    MAPA DE CALOR, BOLLINGER, VWAP, ICHIMOKU, FIBONACCI,
    VOLUMEN, RSI y MACD junto a su línea o franja sin
    encimarse.
12. **Todo sincronizado moviéndose junto** — Esto se
    sincronizará junto con las velas, la gráfica, los
    algoritmos y las noticias, porque ahorita no se mueve y
    nada más se mueve la vela; todo se moverá junto con el
    mercado en vivo.

## Causa encontrada y qué se implementó

- Causa: las velas reales se descargaban una sola vez; al
  cambiar de temporalidad ni siquiera se recargaban (el bucle
  solo corría con la lista vacía y el estado no dependía de
  la temporalidad), el libro de órdenes se refrescaba cada
  20 s y el volumen de la vela activa nunca se actualizaba
  desde la fuente. Los indicadores se calculaban de esa foto
  fija: solo se movía la última vela con el precio cada 3 s.
  Además la clave de recálculo de los 50 algoritmos no
  incluía la última vela ni la noticia más reciente.
- `graficas/Sincronia129.kt`: fusión de velas descargadas con
  la vela activa en vivo (manda la fuente en OHLC/volumen
  reales, se conserva el cierre en vivo), porcentaje de
  compra del libro real y formato de valor; refrescos precio
  3 s, libro 5 s, velas 15 s.
- `diseno/PrimitivasPantallasUi.kt` (`Grafico43`): estado de
  velas por activo y temporalidad, descarga continua cada
  15 s fusionada, libro cada 5 s y letrero «SINCRONIZADO
  HH:mm:ss · INDICADORES, ALGORITMOS Y NOTICIAS CON LA VELA
  ACTIVA» con la hora real.
- `diseno/GraficoIndicadores121.kt`: junto a cada nombre a la
  izquierda su valor real de ahora (MAPA DE CALOR COMPRA %,
  BOLLINGER %B, VWAP, ICHIMOKU sobre/bajo/en la nube,
  FIBONACCI nivel cercano, VOLUMEN, RSI y MACD), recalculado
  de la misma lista de velas en el mismo dibujo.
- `analisis/Algoritmos31.kt`: la clave de recálculo incluye
  última vela completa, hora de cotización y noticia más
  reciente, para que algoritmos, noticias y el complemento
  conjunto se recalculen sincronizados con la vela.
- Prueba `Fase129Test` y versión v1.3.3 vc130.

## Límites honestos

- Cada indicador se mueve al ritmo real de su fuente: precio
  3 s, libro 5 s, velas/volumen 15 s; entre refrescos no se
  inventa movimiento. Mercados cerrados o sin libro/volumen
  se declaran sin dato, como antes.
- Pendiente comprobación de Dujani en su RedMagic; su
  captura manda. No perfecto ni 1:1 por compilación o CI.
- Publicar automáticamente en el repositorio como más
  reciente con su commit, resumen solo en el commit, sin
  instalar por Muse.
