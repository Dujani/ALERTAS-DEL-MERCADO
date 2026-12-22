# Fase 81 — autenticación automática del motor integrado

- Reporte de Dujani en su RedMagic (v1.1.65): «AUTENTICACIÓN
  REQUERIDA · 0 MODELOS» y texto rojo «MOTOR INTEGRADO NO
  RESPONDIO: EL MOTOR INTERNO TERMINÓ CON CÓDIGO 1». Código 1
  significa que el proceso Node terminó con error al arrancar
  (salida distinta de 0); ese texto además quedaba viejo en
  pantalla porque la rama 401 no actualizaba el mensaje.
- Comparación con FreeLLMAPI Android (`MotorService.java` +
  `Api.java`): allí el motor funciona porque, además de
  encender Node (stdin mantenido abierto, WakeLock,
  verificación de las 10 nativas, copia atómica de assets,
  `FREEAPI_VERSION`), la app hace la **autenticación
  automática de primer uso**: `GET /api/auth/status`; si
  `needsSetup`, crea la cuenta local con contraseña aleatoria
  guardada cifrada **antes** de crearla
  (`POST /api/auth/setup`); si ya está configurado,
  `POST /api/auth/login` con esas credenciales; con el token
  pide la clave unificada en `GET /api/settings/api-key` y
  con ella `GET /v1/models`.
- Fēnxī pedía `/v1/models` sin clave: el motor responde 401
  «Invalid API key». Verificado ejecutando el mismo
  `server.mjs` de la APK: sin clave 401 y `needsSetup:true`;
  con el flujo completo, `/v1/models` devolvió 73 modelos
  reales.
- Corrección: mismo flujo en `MotorInterno78`
  (`claveUnificada81`, credenciales cifradas en la bóveda
  Keystore existente, recuperación apartando la base como
  `.respaldo81` si el motor estaba configurado sin
  credenciales guardadas), usado al actualizar modelos,
  probar modelo e inferir. Reintento **en bucle** hasta que
  `/api/ping` conecte (espera creciente; solo se detiene con
  PAUSAR/DETENER). Del motor original también: stdin
  mantenido abierto, WakeLock, verificación de nativas,
  copia atómica, `FREEAPI_VERSION`, error real limpiado al
  conectar y mensaje 401 actualizado con la causa.
- v1.1.66 Alfa vc83, instalable encima de v1.1.65, sin
  instalar. Pendiente comprobación en RedMagic: INICIAR
  enciende, se autentica solo y da los modelos reales.
