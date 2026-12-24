# Fase 124 — Notificaciones que sí notifican (v1.2.8 Alfa)

Dujani reportó que las notificaciones no notificaban nada y no
aparecía nada en el apartado de notificaciones, y pidió verificar
si quedó implementado el diseño de cómo iba a ir la notificación.

## Verificación del diseño
El diseño sí estaba implementado desde las fases 111/112/114:
tarjeta RemoteViews con DecoratedCustomViewStyle en tres formatos
(ANÁLISIS IA · SENTIMIENTO, IMPACTO ALTO y NOTICIA · MERCADO
AFECTADO) tal cual las imágenes de Dujani, una por una sin grupo.
Lo que fallaba era el disparo, no el diseño.

## Causas encontradas
1. El permiso POST_NOTIFICATIONS (Android 13+) nunca se pedía en
   tiempo de ejecución: estaba en el manifiesto pero sin solicitud,
   así que Android descartaba todos los avisos en silencio y
   `permisoConcedido` devolvía falso siempre.
2. El ciclo de alertas de todo tipo (Alertas101.ciclo) solo corría
   en el servicio de Segundo Plano, apagado por defecto; con la app
   abierta nunca se evaluaba.
3. La noticia de impacto alto automática no existía: MotorNoticias
   solo avisaba si el usuario había creado una regla de noticias, y
   el formato impacto solo salía con el botón de prueba.
4. Los canales `alertas101` y `noticias_*` nacieron con importancia
   DEFAULT (sin aviso en pantalla) y Android no deja subir la
   importancia de un canal ya creado en el teléfono.
5. Las notificaciones de Alertas101 no tenían acción al tocarlas.

## Correcciones
1. Al abrir la app se pide POST_NOTIFICATIONS si no está concedido
   (no en copia alterada ni en modo captura). El aviso de prueba,
   si están apagadas, abre el ajuste de notificaciones de la app.
2. Alertas101.ciclo también corre al actualizar con la app abierta.
3. Noticia de impacto alto (>= 7/10) automática en MotorNoticias,
   una vez por expediente y día, máximo 3 por ciclo, respetando el
   interruptor NOTICIA CONFIRMADA DE IMPACTO, con la tarjeta de las
   imágenes, una por una.
4. Canales nuevos `alertas124` y `noticias124_*` de importancia
   ALTA y prioridad ALTA.
5. Acción al tocar la notificación: abre FĒNXĪ.

Sin servidor sigue sin haber push con la app cerrada y el teléfono
apagado; con Segundo Plano encendido el servicio vigila cada
5 minutos. Pendiente comprobación de Dujani en su RedMagic:
aceptar el permiso al abrir, aviso de prueba visible y llegada de
alertas/noticia de impacto con su diseño. Su captura manda.
