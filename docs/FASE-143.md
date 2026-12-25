<!-- © 2026 Dujani. Todos los derechos reservados. -->

# Fase 143 — Notificación completa a lo largo y lo ancho y temporalidad persistente

Versión 1.4.7 Alfa, versionCode 144. Rama `fase143-notificacion` desde fase 142.

Dos puntos de la captura y el reporte de Dujani del 2026-12-25, todo detallado sin resumir nada:

1. **Información bien, completo a lo largo y lo ancho** — Toda la información que aparece en la notificación está bien, pero la notificación no aparece completa de lo largo y lo ancho; verificar que todo aparezca a lo largo y a lo ancho, más que nada lo largo, porque todavía hay zonas grises.
   - Causa: desde Android 12, una vista personalizada expandida ya no usa toda el área de la notificación; el sistema la mete en su plantilla estándar con márgenes grises a los lados y abajo y menos largo del pedido. Por eso la tarjeta se veía completa en información pero no ocupaba todo el ancho ni todo el largo, aunque el diseño y el lienzo ya eran de borde a borde.
   - Corrección en `alertas/Notificaciones111.kt`: la notificación expandida va como imagen grande de la plantilla del sistema (`BigPictureStyle`), igual que la miniatura de YouTube que Dujani puso de ejemplo, de borde a borde a todo el ancho y con todo su largo de 256 dp, sin zonas grises a los lados. Título y resumen expandidos van vacíos para que no ocupen largo encima de la tarjeta; el texto completo sigue en título y cuerpo para accesibilidad, sin quitar información. Sin icono grande a la derecha.
   - La cerrada y la flotante se ajustan a su alto real: Android 12 o superior recorta el contenido personalizado cerrado a 48 dp; con 64 dp la parte de abajo se cortaba. Lienzo de resumen 1440×192 (360×48 dp) y layout a 48 dp.
   - Límite honesto: queda la cabecera del sistema con icono pequeño, nombre de la aplicación y hora, que ninguna aplicación puede quitar; eso no lo quita FĒNXĪ. No perfecto ni 1:1; su captura en el RedMagic manda.

2. **Temporalidad persistente al volver a la gráfica** — Que sea persistente la elección de la temporalidad: si elige temporalidad de cinco minutos y se sale de la gráfica, que aún persista al momento de volver a entrar a la gráfica, porque si elige temporalidad de cuatro horas y se sale de la gráfica, la temporalidad se quita.
   - Causa: `Grafico43` guardaba el tiempo solo en `remember`, así que al salir de la gráfica la composición se destruía y al volver regresaba a 15M.
   - Corrección en `diseno/PrimitivasPantallasUi.kt`: nuevo `TemporalidadPersistente143`, estado único de la aplicación para que todas las gráficas muestren la misma temporalidad elegida, guardada en el teléfono (`fenxi143` / `temporalidad_grafica`). Persiste al salir y volver a la gráfica, al cambiar de pantalla y al cerrar y abrir la aplicación, hasta que elija otra. Se carga en `MainActivity.onCreate` antes de dibujar para que no parpadee 15M. Solo se aceptan las temporalidades reales de la gráfica; una guardada inválida cae a 15M sin inventar.

Prueba nueva `Fase143Test`. Pruebas heredadas actualizadas: las que fijaban la vista personalizada expandida y el alto cerrado de 64 dp (114, 127, 131, 133, 137) y las de versión.
