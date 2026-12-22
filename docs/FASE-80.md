# Fase 80 — motor integrado real, un solo puerto, 9 botones

- Causa raíz del ERROR · 0 MODELOS en el RedMagic (captura de
  Dujani, arriba 3002 y abajo texto rojo 3001): el servidor
  `server.mjs` exige `ENCRYPTION_KEY` de 64 caracteres hex
  (32 bytes) en producción, pero la fase 78 generaba una clave
  Base64 de 44 caracteres; el motor se cerraba al arrancar y
  nunca respondía en 3002. El texto 3001 era la causa vieja
  guardada en preferencias, que no se limpiaba al convertir la
  tarjeta al motor integrado.
- Verificado en la APK v1.1.64: `assets/server.mjs` (6.005.489
  bytes), `assets/cert.pem` y las 10 nativas ARM64
  (`libnode_exec.so` y compañía) van dentro; el servicio
  `MotorInterno78` está declarado en el manifiesto.
- Corrección: clave hex de 64 generada y validada; si la
  guardada no es válida se regenera y cualquier base creada a
  medias se aparta como `.respaldo80` sin borrarla. La salida
  del motor se captura y su última línea de error real se
  muestra como causa. Causas guardadas con 3001/«ABRELA» se
  limpian al leerlas: un solo puerto, 3002, sin pedir abrir
  FreeLLMAPI.
- 9 botones verificados en código uno por uno: GUARDAR CLAVE
  (bóveda cifrada), VERIFICAR/ACTUALIZAR MODELOS (enciende el
  motor y trae /v1/models), PROBAR MODELO (chat real),
  ELIMINAR REPOSITORIO, INICIAR (enciende y activa con
  modelos), PAUSAR (ahora detiene el motor integrado de
  verdad), REANUDAR (vuelve a encender), DETENER (apaga el
  motor) y GUARDAR (persiste repositorio/modelo/manifiesto).
- v1.1.65 Alfa vc82, instalable encima de v1.1.64, sin instalar.
