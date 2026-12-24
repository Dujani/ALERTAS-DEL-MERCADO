# Fase 125 — Mapa de calor difuminado sin tapar velas (v1.2.9 Alfa)

Dujani pidió que el mapa de calor quede así como la imagen de
ejemplo: verde compra, rojo venta y oscuro neutro no tan
intensos, difuminados, para que las velas se distingan
claramente encima.

## Qué se implementó
1. Color tenue difuminado: el resplandor ambiental verde/rojo
   baja de alfa .16 a .07 y el pico de cada fila del libro de
   órdenes baja de .05+.30 a .02+.13 según intensidad, con
   degradado vertical ancho de cinco filas y caída suave a
   transparente (0 / .30 / .50 / .70 / 1), en
   `diseno/GraficoIndicadores121.kt`.
2. Velas distinguibles: contorno oscuro tenue alrededor del
   cuerpo de cada vela para que se lea claramente sobre el
   difuminado, sin cambiar colores ni información.
3. Sin inventar: sigue pintándose solo con libro de órdenes
   real; sin libro no se pinta calor y se declara sin dato.

Pendiente comprobación de Dujani en su RedMagic. Su captura
manda; no se declara perfecto ni 1:1.
