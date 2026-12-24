# Fase 122 — Colores difuminados y gráfica de contorno a contorno (v1.2.6 Alfa, vc123)

Tres puntos autorizados por Dujani tras comparar la primera
imagen con su captura, sin resumir:

1. Mapa de calor difuminado como la primera imagen: no quedó
   difuminado sino sólido, por lo que se corrige a difuminado
   verde, rojo y neutro detrás de las velas, con los mismos
   colores tenues y neón de su imagen. Causa: cada nivel del
   libro se pintaba como banda horizontal de alfa alta y al
   acumularse formaban bloques sólidos rojo/verde. Ahora el
   libro real se agrupa por filas de precio y cada fila se
   pinta con degradado vertical que se apaga arriba y abajo,
   alfa baja, más resplandor ambiental verde a la izquierda
   y rojo a la derecha, sin inventar calor donde no hay libro.
2. Color verde entre azul y morado identificado: ese verde
   entre el azul de Bollinger y el morado de VWAP es la nube
   de Ichimoku, y queda identificado a la izquierda con su
   color verde/rojo como cada indicador. La nube baja su
   alfa para no formar masa sólida y la escala se calcula
   por las velas visibles, recortando los indicadores en el
   contorno para que no encogan las velas. El VWAP se ancla
   al tramo visible para seguir al precio como en la imagen.
3. Gráfica de contorno izquierdo a derecho sin cortarse: la
   gráfica llega de contorno izquierdo a contorno derecho,
   con velas, indicadores, volumen, RSI y MACD completos
   dentro del contorno. Causa del corte: un margen izquierdo
   del 20.5% para los nombres y 54px a la derecha dejaban la
   gráfica cortada. Ahora el área va de borde a borde, los
   nombres a la izquierda van encima con fondo oscuro tenue
   legible y los porcentajes de Fibonacci y niveles RSI van
   dentro del borde derecho.

Dónde: `diseno/GraficoIndicadores121.kt`. Publicar
automáticamente en el repositorio como más reciente con su
commit, resumen solo en el commit, sin instalar por Muse.
No perfecto ni 1:1; la captura de Dujani en su RedMagic manda.
