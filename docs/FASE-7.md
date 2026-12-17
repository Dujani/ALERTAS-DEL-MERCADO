# Fase 7 — Backend 24/7, push y autodiagnóstico

Versión **0.7.0-fase7** (versionCode 9), rama `fase7-backend-24-7`.

## Lo que queda listo

1. **Backend real en `backend/`**: Python FastAPI + PostgreSQL,
   worker con tareas programadas (precios y reglas con enfriamiento,
   RSS, anomalías Z de todo el mercado CoinGecko, calendario
   Fed/BCE/BEA, envío FCM), API autenticada con token Bearer del
   usuario, Docker Compose para Casa/Rentado, migraciones SQL
   idempotentes, 18 pruebas pytest en CI y manual paso a paso en
   `backend/README.md` (sin precios no verificados).
2. **App — Vigilancia 24/7**: estado real del servidor o «sin
   servidor conectado», reglas/seguidos/alertas del servidor,
   actividad con mini-velas reales y confirmación de alertas.
3. **App — Backend**: conectar Casa/Rentado con URL y token cifrado
   con Android Keystore, HTTPS exigido (HTTP solo red local
   declarada), sincronización de reglas/seguimiento con vista previa
   exacta y consentimiento por URL, tareas del servidor con su
   última ejecución real y botón Ejecutar.
4. **App — Notificaciones push**: FCM preparado (registro de token y
   recepción con prioridades, críticas inmediatas, resumen diario y
   silencio nocturno 22:00–08:00 México). Ejemplo etiquetado como
   ejemplo cuando no hay alerta real.
5. **App — Autodiagnóstico**: medición real de cada fuente (latencia,
   último éxito/error), servidor, base de datos Room cronometrada,
   notificaciones, batería y red, con salud general y botones de
   reparación que abren el ajuste real de Android.
6. **Pasada de fidelidad visual en toda la app** según
   `docs/PROMPT-CLONACION-IMAGEN.md` y la queja de Dujani del
   2026-12-17 14:49 CST: fondo con profundidad y hexágonos
   luminosos, tarjetas cristal con gradiente/borde neón/glow,
   encabezados grandes, iconos en hexágono, chips y botones con
   relieve, navegación inferior con selección hexagonal,
   velocímetros con arco grueso y aguja con brillo, filas de activo
   con icono circular y mini-velas, Alertas como
   `fase02-alertas.webp`, Inicio como `fase01-inicio.webp` y
   Ballenas como `fase05-ballenas.webp`. Detalle antes/después en
   `docs/CLONACION-DISENO.md`.
7. **Room v8** con migración 7→8 conservando datos (diagnósticos y
   alertas del servidor).

## Lo que necesita Dujani para 24/7 real

Sin estas dos cosas **no hay vigilancia 24/7 real ni push**, y la app
lo declara en pantalla en vez de fingirlo:

1. **Su servidor encendido** (Casa: un equipo en su red; Rentado: un
   VPS) con `backend/` desplegado según `backend/README.md`, su
   token propio y HTTPS si sale a Internet.
2. **Su proyecto Firebase**: `google-services.json` en la app y la
   credencial de cuenta de servicio en su backend. Sin eso, las
   alertas quedan en cola en el servidor y en el teléfono solo
   vigila WorkManager local (mínimo cada 15 min, Android puede
   retrasarlo; con la app cerrada no es 24/7).

## Límites honestos

- Reglas de volumen viajan desactivadas al servidor: aún no las
  evalúa; no se finge vigilancia que no existe.
- Precios del servidor solo para símbolos con par Kraken mapeado; el
  resto queda listado como sin precio en el detalle de la tarea.
- El calendario solo acepta fechas explícitas parseables de las
  páginas oficiales; si no las hay, registra cero eventos.
- FCM: dependencia oficial BoM 34.11.0 verificada el 2026-12-17 en
  firebase.google.com. Sin `google-services.json`, Firebase no se
  inicializa y no hay token: la app lo dice.
- Fidelidad visual: sin captura en el teléfono de Dujani no hay
  SSIM/PSNR; no se afirma clon perfecto. Su captura manda.
