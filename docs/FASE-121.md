# Fase 121 — Indicadores con formato de la imagen (v1.2.5 Alfa, vc122)

Doce puntos autorizados por Dujani, sin resumir:

1. Mapa de calor de compra, venta y neutro detrás de las
   velas: calor real del libro de órdenes (Kraken Depth
   público sin clave) donde la fuente lo da, verde intenso
   compra acumulada, rojo intenso venta acumulada y oscuro
   neutro donde hay poco, sin tapar las velas y sin inventar
   calor donde no hay libro, declarando sin dato.
2. Bandas de Bollinger azul claro sobre las velas reales de
   la temporalidad elegida, recalculadas al cambiar
   temporalidad o mercado.
3. Línea VWAP morada con volumen real por vela; sin volumen
   real se declara y no se inventa la línea. El volumen por
   vela ya venía en las velas reales y se descartaba al
   mapear a VelaOHLCV; ahora pasa.
4. Nube Ichimoku translúcida verde/roja (Senkou A/B
   desplazadas 26) sin tapar velas ni línea de media.
5. Líneas Fibonacci doradas discontinuas con 0.0%, 23.6%,
   38.2%, 50%, 61.8% y 100% desde máximo/mínimo reales del
   tramo visible.
6. Volumen abajo dentro del mismo contorno: barras reales
   verdes/rojas alineadas con cada vela.
7. RSI abajo dentro del contorno: línea morada como en la
   imagen, entre 30 y 70 con etiquetas 70/50/30 a la derecha.
8. MACD abajo dentro del contorno: histograma verde/rojo,
   línea azul y señal naranja alineados con las velas.
9. Interno votando y visible solo lo activado: los ocho
   indicadores votan por dentro en Señal/Análisis IA y en
   miedo y codicia propio junto con los 31 algoritmos; en el
   gráfico se enciende/apaga cada uno con su botón y solo se
   ve lo activado, sin perder el cálculo interno.
10. Sin inventar: indicador sin libro, volumen o velas
    suficientes se declara PRÓXIMAMENTE · SIN DATO REAL EN
    ESTE MERCADO en rojo y no se dibuja inventado.
11. Nombres a la izquierda de cada indicador: MAPA DE
    CALOR, BOLLINGER, VWAP, ICHIMOKU, FIBONACCI, VOLUMEN,
    RSI y MACD junto a su línea o franja.
12. Mismo formato, información, estilo y colores de la
    imagen de Dujani, tenues, sólidos o tipo neón según cada
    uno, cada opción identificada con su color a la
    izquierda: mapa de calor tres colores, Bollinger azul,
    VWAP morado, Ichimoku verde/rojo, Fibonacci naranja,
    volumen verde/rojo, RSI morado y MACD azul/naranja.

Dónde: `graficas/Indicadores121.kt` (cálculos y voto),
`diseno/GraficoIndicadores121.kt` (dibujo tal cual imagen),
`diseno/PrimitivasPantallasUi.kt` (botones encender/apagar,
libro en vivo y declaración de faltantes),
`datos/BaseDatosLocal.kt` (`Red.mapaCalor121`),
`ia/SenalDestacadaIa.kt` y `pantallas/MiedoPropio120.kt`
(voto interno). Publicar automáticamente en el repositorio
como más reciente con su commit, resumen solo en el commit,
sin instalar por Muse. No perfecto ni 1:1; la captura de
Dujani en su RedMagic manda.
