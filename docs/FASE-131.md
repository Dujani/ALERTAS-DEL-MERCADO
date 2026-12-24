# FĒNXĪ fase 131 · v1.3.5 Alfa

Cuatro puntos de las capturas de Dujani del 2026-12-24, sin quitar
información ni modificar el contenido de la segunda imagen:

1. **Primer contorno fuera y ajuste al segundo** — En la gráfica se
   quitó el primer contorno, el del centro (`MarcoMetal44` dentro de
   `Grafico43` en `diseno/PrimitivasPantallasUi.kt`); queda el
   contorno exterior, el más acercado a los botones, y todo el
   contenido se ajusta a ese contorno con relleno mínimo
   (1 dp horizontal y `rellenoContorno69(2f)`).
2. **Volumen, RSI y MACD 30 % menos anchos** — Cada peso de la fase
   126 se multiplicó por 0.70 en `diseno/GraficoIndicadores121.kt`;
   el espacio liberado lo ganan las velas, completos dentro del
   contorno sin cortar información.
3. **Notificaciones completas, no cuadradas** — La tarjeta de
   sentimiento calculaba su altura con 210 por mercado pero cada
   mercado avanzaba 274: el último se recortaba y la barra de
   cálculo se encimaba sobre sus niveles. Ahora la altura es
   `700 + mercados * 220` con avance real de 220 por mercado, los
   valores de Entrada/Objetivo/Stop se ajustan a su columna sin
   salirse del contorno ni encimarse, y las vistas cerrada/flotante
   (64 dp, `notificacion_tarjeta131.xml`) y abierta (256 dp,
   `notificacion_tarjeta114.xml`) tienen altura fija con `fitXY`
   para verse completas todo el ancho y todo el largo.
4. **Sin zorro a la derecha ni negro fuera del contorno azul** —
   Sin `setLargeIcon` en ninguna notificación y el bitmap sigue
   transparente fuera del contorno azul con recorte al contorno
   (fase 127); solo queda el icono pequeño de la izquierda que
   pone el sistema. Límite honesto: Android pone su marco y ese
   icono pequeño; eso no lo quita la aplicación.

Versión 1.3.5-fase131, versionCode 132, actualiza encima de
v1.3.4. Publicación automática como más reciente con commit junto,
resumen solamente en el commit, sin instalar nada.
