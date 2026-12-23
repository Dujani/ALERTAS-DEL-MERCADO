# Fase 100 — Librerías MLC por modelo descargables

- Compilar en GitHub Actions (mlc-llm v0.20.0 + TVM emparejados,
  OpenCL Adreno Snapdragon 8 Elite y genérica) las librerías de
  Phi-3.5 mini, Qwen3 1.7B, Gemma 2 2B, Llama 3.2 3B y
  Mistral 7B, matriz en `.github/workflows/mlc-motor.yml`.
- Cada librería en verde se publica en la release `mlc-motor`
  como `libmlc-<slug>.so` y el manifiesto `mlc-motor.json`
  fusiona solo las que compilaron; la que no compila sigue
  PRÓXIMAMENTE rojo con motivo en la app, sin fingir.
- La app descarga la librería junto a los pesos del modelo
  (progreso 0-100 por bytes totales, SHA-256 verificado,
  guardada en la carpeta del modelo y eliminada sin residuos
  con él). PROBAR intenta cargar la librería descargada e
  inferir de verdad; si Android bloquea código nativo
  descargado, declara el error real.
- Qwen3 0.6B sigue dentro de la APK (fase 99).
- Versión v1.1.85 Alfa vc102, actualiza encima de v1.1.84.
