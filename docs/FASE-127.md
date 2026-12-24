# Fase 127 — Notificación solo contorno, todo el largo (v1.3.1 Alfa)

Dujani pidió, con su captura de la notificación, todo
detallado sin resumir nada:

1. Quitar las puntas negras que están fuera del contorno
   azul y que la notificación abarque todo el largo de la
   notificación, abierta y cerrada. Causa: la tarjeta
   rellenaba de negro todo el rectángulo y el contorno
   iba insetado, así que las esquinas fuera del contorno
   salían negras. Ahora el bitmap queda transparente
   fuera del contorno, el contorno va al borde y el
   dibujo queda recortado al contorno.
2. Quitar el icono de la aplicación a la derecha y dejar
   solo el de la izquierda para que abarque todo lo
   largo, solamente el contorno y todo lo que está
   dentro del contorno. Se quitó el icono grande de la
   derecha y la cabecera decorada; queda el icono
   pequeño de la izquierda que pone el sistema.
3. Todo lo que esté fuera del contorno quitarlo: la
   tarjeta va a todo el largo (fitXY, sin márgenes ni
   fondo) en la vista cerrada, abierta y flotante.

Dónde: `alertas/Notificaciones111.kt`,
`res/layout/notificacion_tarjeta114.xml`, con prueba
`Fase127Test`. Sin perder información ni diseño de la
tarjeta. Límite honesto: Android pone su propio marco y
el icono pequeño de la izquierda; eso no lo quita la
aplicación.

Pendiente comprobación de Dujani en su RedMagic. Su
captura manda; no se declara perfecto ni 1:1.
