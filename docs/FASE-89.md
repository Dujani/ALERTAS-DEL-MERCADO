# Fase 89 — MLC compilación de nuevo + Detalle + botones

- Compilación MLC de nuevo, esta vez en GitHub Actions con
  TVM/NDK 27/Rust/JDK 17 (`.github/workflows/mlc-motor.yml`,
  relanzable a mano para futuras Snapdragon: motor
  actualizable). Modelo a compilar: Qwen3 0.6B q4f16_0
  (build MLC oficial de mlc-ai, verificado en Hugging Face;
  Qwen3 0.6B y 1.7B entran al catálogo con repo real).
- Resultado honesto: la compilación avanzó hasta
  `mlc_llm package` y bloqueó por incompatibilidad de las
  ruedas oficiales actuales de mlc-ai: `mlc-llm-nightly-cpu`
  llama `tvm.tirx.is_buffer_var`, que ya no existe en
  `mlc-ai-nightly-cpu` (runs 51157740899 y 51159622532,
  AttributeError). La pareja estable tampoco empareja
  (undefined symbol en libtvm_runtime.so, run 51158724325).
  No se fingió librería ni respuesta: la inferencia MLC
  sigue PRÓXIMAMENTE rojo con este motivo hasta que mlc-ai
  publique ruedas emparejadas o se compile TVM+MLC desde
  fuente. El workflow queda listo para relanzar.
- Detección prioritaria del chip y motor actualizable:
  ya en fase 87 (Snapdragon 8 Elite primero, genérica
  Adreno después, manifiesto mlc-motor.json).
- Detalle: símbolo siempre horizontal (softWrap = false en
  el selector BTC/USDT y equivalentes), nunca partido en
  vertical; gráfica visible más alta (190 dp) y aviso
  horizontal si aún no llegan velas reales.
- Títulos principales en tamaño principal y números como
  descripción (Dato43: título 15 sp, número 13 sp por
  defecto). Todos los botones iguales: Chip43 con alto
  mínimo uniforme; BotonAmbar42 ya era uniforme.
- Botón COMPRA / LARGO y VENTA / CORTO: tamaño y color
  originales, sin modificar.
- v1.1.74 Alfa vc91, actualiza encima de v1.1.73.
  Nada instalado por Muse; pendiente comprobación en el
  RedMagic de Dujani.
