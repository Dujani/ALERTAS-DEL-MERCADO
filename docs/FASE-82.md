# Fase 82 — Conexion automatica y motores locales reales

- Cualquier repositorio agregado: autenticacion automatica
  (flujo /api/auth/* tipo FreeLLMAPI en cualquier servidor que lo
  ofrezca, credenciales generadas guardadas cifradas), conexion
  automatica con reintentos, modelos reales y descarga automatica
  del archivo de modelo compatible mas ligero (Hugging Face,
  GitHub con assets/archivos, archivo directo), instalado dentro
  de la app y probado con su runtime.
- Motores integrados en la APK (codigo + nativas ARM64):
  llama.cpp GGUF (llamacpp-kotlin 0.5.3), ONNX Runtime oficial
  1.32.0 y ExecuTorch oficial 1.5.1, con inferencia local real
  (MarketAlertsAIProvider y boton PROBAR en descargados).
- MLC LLM queda PRÓXIMAMENTE honesto: no publica runtime Android
  listo; se compila por modelo con TVM/NDK/Rust y cada modelo
  lleva su libreria para el chip. El mismo modelo en GGUF corre
  con llama.cpp.
- Repositorio de codigo sin servidor ni modelo (p. ej.
  all-uncensored-ai, instalador Python + Ollama para computadora):
  NO COMPATIBLE con la causa, sin ejecutar scripts remotos.
- v1.1.67 Alfa vc84, instalable encima de v1.1.66, sin instalar
  por Muse. Pendiente comprobacion en RedMagic.
