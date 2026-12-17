# Fase 2: alertas y seguimiento

Versión `0.2.0-fase2` (versionCode 2), rama `fase2-alertas` desde
`fase1-fundacion`. Sin instalación por Muse: la APK firmada se entrega
para que Dujani la pruebe en su RedMagic.

## Reglas de alerta

- Por activo prioritario, creadas por el usuario: crear, editar,
  activar/desactivar y borrar, persistidas en Room (base v2 con migración
  desde la v1 de la fase 1, sin perder caché ni ajustes).
- Tipos: precio por encima/debajo de un valor, variación % en 1 h y 24 h
  por encima/debajo de un umbral con signo, y volumen inusual (veces su
  media) solo donde la fuente da volumen real verificable:
  - Kraken: volumen horario de la última hora completa frente a la media
    de las horas previas (5 criptomonedas).
  - Yahoo Finance: volumen horario de futuros e índices frente a su media.
  - Índice dólar (DXY) y USD/MXN devuelven volumen 0: la regla de volumen
    no se ofrece para esos activos y nunca dispara con un valor inventado.
- Variación 1 h desde serie horaria real (Kraken OHLC 60 min; Yahoo
  `interval=60m`). Si la fuente no da el dato, la regla no dispara.
- Los valores iniciales del editor son un punto de partida editable, no
  una recomendación financiera.

## Motor de evaluación

- Al abrir la app, al actualizar y al guardar una regla (con cotización
  fresca de menos de 20 minutos).
- En segundo plano con WorkManager periódico cada 15 minutos (mínimo real
  de Android) con restricción de red y sin despertar exacto. Declarado en
  la app: no es tiempo real ni 24/7; eso es la fase 7 con servidor.
- Solo se evalúa con cotizaciones recién obtenidas en esa evaluación.
  Sin conexión no se dispara nada con datos viejos; el fallo queda
  registrado en el registro de evaluaciones (Alertas → Historial).
- Cada evaluación registra hora, origen, reglas evaluadas y disparadas.

## Puntuación explicable 0–100

Magnitud del movimiento (0–40) + volumen frente a su media (0–25, 0 si la
fuente no da volumen) + amplitud en activos relacionados que se mueven en
la misma dirección 24 h (0–20) + frescura del dato de la fuente (0–15).
Niveles de la especificación: Informativo 0–24, Bajo 25–44, Moderado
45–64, Alto 65–84, Crítico 85–100. El desglose y las evidencias quedan
guardados en cada alerta y la fórmula se muestra en el detalle. No es una
señal de compra o venta ni una predicción.

## Notificaciones

- Permiso `POST_NOTIFICATIONS` solicitado en contexto (al crear una regla
  o desde la tarjeta de aviso en Alertas).
- Canales por nivel con sonido y vibración configurables en Ajustes,
  nivel mínimo que notifica configurable (las demás se guardan sin avisar).
- Anti-spam: enfriamiento configurable por regla y agrupación de alertas
  relacionadas del mismo activo en la misma ventana.
- Al tocar la notificación se abre el detalle de la alerta.

## Seguimiento de reacción

Al dispararse una alerta se guardan precio y hora y se programan
comprobaciones a +5, +15, +30 y +60 minutos, +4 h y +24 h (trabajos
únicos de WorkManager con red, más la revisión periódica de respaldo).
Cada comprobación registra el precio real de ese momento y la variación
desde la alerta. Si el teléfono estaba apagado o sin red, consta la hora
real de la comprobación tardía («tarde») o «sin dato»: nunca un valor
fingido de la hora exacta. Historial con evolución y registro de
evaluaciones en Alertas → Historial y en la sección Historial.

## Límites honestos

- La vigilancia en segundo plano depende de Android y del fabricante:
  WorkManager puede retrasar trabajos con batería baja o restricciones.
- El dato de Yahoo Finance puede ser de mercado cerrado (fin de semana,
  festivos); la frescura de la puntuación lo refleja y el detalle muestra
  la hora del dato.
- Esto prueba compilación, pruebas unitarias y lint en CI y firma
  correcta; el comportamiento en el RedMagic (permiso, notificaciones,
  segundo plano, seguimiento) lo comprueba Dujani en su teléfono.
