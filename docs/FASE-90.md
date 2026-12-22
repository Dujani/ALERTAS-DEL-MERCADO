# Fase 90 — MLC compilado desde fuente TVM+MLC emparejados

- Orden de Dujani: compilar desde fuente, no esperar ruedas
  compatibles. Las ruedas oficiales no emparejan (fase 89).
- Workflow .github/workflows/mlc-motor.yml reescrito: sin
  ninguna rueda de mlc-ai. Clona mlc-llm con submodulos,
  compila primero el TVM fijado en 3rdparty/tvm (LLVM 18,
  OpenCL, Ninja) y despues mlc_llm del mismo checkout
  (OpenCL), verifica que la pareja importa (tvm + mlc_llm)
  y ejecuta mlc_llm package para Android OpenCL Adreno
  (Snapdragon 8 en adelante; el 8 Elite usa la misma
  libreria y la app la elige prioritariamente al detectar
  el chip, fase 87). Modelo: Qwen3 0.6B q4f16_0.
  Relanzable a mano: motor actualizable para futuras
  Snapdragon o modelos nuevos.
- Honesto: hasta que el workflow termine verde y la
  libreria compilada se incluya en la APK y se pruebe en el
  RedMagic, la inferencia MLC sigue PRÓXIMAMENTE rojo con
  motivo. No se finge libreria ni respuesta.
- v1.1.75 Alfa vc92, actualiza encima de v1.1.74.
  Nada instalado por Muse; pendiente comprobacion en el
  RedMagic de Dujani.
