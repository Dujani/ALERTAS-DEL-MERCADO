# Fase 87 — MLC LLM: chip prioritario y motor actualizable

- La app detecta primero el chip (SOC_MANUFACTURER/SOC_MODEL en
  Android 12+, HARDWARE/BOARD como respaldo) y clasifica:
  Snapdragon 8 Elite (SM8750/sun y sucesores), Snapdragon 8 /
  Adreno genérica, u otro chip.
- Selección de librería MLC en ese orden: la compilada para el
  chip detectado, después la genérica Adreno Snapdragon 8+, y
  si ninguna va en la APK, PRÓXIMAMENTE honesto con el motivo
  y el chip/variante detectados en pantalla. PROBAR declara
  pesos, config, chip, variante y librería instalada o no.
- Motor actualizable para futuras Snapdragon: botón
  COMPROBAR MOTOR MLC que lee el manifiesto público
  `mlc-motor.json` de la release `mlc-motor` en Dujani/FENXI,
  elige primero la librería del chip detectado y declara la
  versión. Sin manifiesto publicado lo dice (HTTP real), sin
  inventar. Android no permite cargar código nativo descargado
  en caliente en apps modernas: una librería nueva se activa
  con la siguiente actualización de la app que la incluya.
- Compilación de la librería MLC (TVM/NDK/Rust, modelo por
  modelo para Elite y genérica Adreno): se preparó el entorno
  (Rust instalado, NDK 27 presente, JDK 21), pero el contenido
  externo clonado no superó la comprobación de riesgo de
  ejecución y no se procesó. La inferencia MLC sigue
  PRÓXIMAMENTE rojo con motivo hasta compilar e incluir la
  librería y probarla en el RedMagic. No se fingió respuesta.
- v1.1.72 Alfa vc89, actualiza encima de v1.1.71.
