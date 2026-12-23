# Fase 91 — MLC estable v0.20.0 recompilado

- Orden de Dujani: compilar la version estable de MLC.
  La version actual (fase 90) compila TVM+MLC desde fuente
  emparejados e importa, pero `mlc_llm package` falla
  dentro del propio mlc-llm actual (TypeError
  ir.Call/ir.PrimExpr en AttachGlobalSymbol, con Qwen3
  0.6B y con Llama 3.2 1B): fallo upstream.
- Workflow `.github/workflows/mlc-motor.yml`: mismo
  procedimiento desde fuente sin ruedas de mlc-ai, pero
  clon fijado a `--branch v0.20.0` (estable anterior a
  ese fallo; su ejemplo Android oficial incluye Qwen3
  0.6B), cache nueva `fase91-mlc-v020-build-v1` para no
  reutilizar la compilacion de la version actual,
  prefill 128 como el ejemplo oficial, y verificacion
  `git describe --exact-match` de la version fijada.
  Modelo Qwen3 0.6B q4f16_0, Android OpenCL Adreno
  (Snapdragon 8 en adelante; el 8 Elite de Dujani usa la
  misma libreria y la app la elige prioritariamente al
  detectar el chip, fase 87). Relanzable a mano: motor
  actualizable para futuras Snapdragon o modelos nuevos.
- Honesto: hasta que el workflow termine verde, la
  libreria compilada se incluya en la APK y se pruebe en
  el RedMagic, la inferencia MLC sigue PRÓXIMAMENTE rojo
  con motivo. No se finge libreria ni respuesta;
  llama.cpp sigue funcionando con GGUF.
- v1.1.76 Alfa vc93, actualiza encima de v1.1.75.
  Nada instalado por Muse; pendiente comprobacion en el
  RedMagic de Dujani.

- Boton de activo (contorno verde elegido): misma
  informacion en todos los apartados porque es el mismo
  SelectorMercado71: icono a la izquierda, simbolo
  (BTC y el que toque), nombre, precio y TOCA PARA
  ELEGIR MERCADO; al tocar abre la misma lista.

- Senal destacada IA: mismo diseno, informacion y
  acomodo que la tarjeta de Oportunidad: numero, icono,
  simbolo/USDT, nombre, precio y variacion, porcentaje
  con CONFIANZA a la derecha, barra verde alcista o
  roja bajista, riesgo e hipotesis, boton compra/venta,
  entrada/objetivo/stop centrados y FUERZA centrada
  con su barra. Titulo e IA CALIBRADA en azul.

- Buscador universal: ZEC (Zcash, Kraken ZECUSD) en el
  catalogo y Mercados busca al momento en Yahoo Finance
  y CoinGecko cualquier activo/par/simbolo que no este
  en el catalogo local, igual que el selector.
- Algoritmos internos: de 31 a 50 complementandose en
  los 10 apartados de Analisis IA. Nuevos 32-50:
  Momentum ROC, Williams %R, CCI, ADX/DMI, OBV, VWAP
  desviacion, Ichimoku, Supertrend, Parabolic SAR,
  Bollinger %B, ATR regimen, Estocastico, MFI, Chaikin,
  Aroon, Donchian, Keltner, Noticias impacto y
  Noticias verificadas impacto (tono de expedientes
  reales del activo; confirmadas pesan mas, desmentidas
  restan; sin noticias del activo, PRÓXIMAMENTE honesto).

- Todo el mercado: Oportunidades puntua el universo real
  de los diez mercados mas los seguidos (senales para
  todos con cotizacion real), la senal destacada rota
  sobre ese mismo universo y la IA universal de 50
  algoritmos con noticias impacto aplica a cualquier
  activo elegido en el buscador universal.

- Noticias: mismo diseno y colores, barra de impacto con
  semaforo (rojo impacto alto, ambar medio, verde positivo
  confirmado) en principal y tarjetas, impacto de
  afectados y fuentes reales del expediente.
- Anti-congelamiento: senal destacada, oportunidades y
  50 algoritmos se calculan con remember por datos, no en
  cada recomposicion del hilo principal.

- Aprendizajes avanzados internos en Analisis IA (y
  alimentan Noticias impacto/Senal por los 50 algoritmos):
  transformer profundo multi-cabeza, refuerzo profundo
  Q-learning, autosupervisado enmascarado y federado
  local FedAvg declarado sin servidor; sin serie
  suficiente, PRÓXIMAMENTE honesto.

- MLC v0.20.0: TVM+MLC compilaron desde fuente, pero
  verificar pareja fallo con registro duplicado
  __ffi_repr__ type index 130 entre ffi de pip y el
  enlazado; workflow corregido para instalar tvm-ffi
  del propio checkout y relanzable. Inferencia MLC
  sigue PRÓXIMAMENTE rojo honesto hasta package verde
  y prueba en RedMagic; llama.cpp sigue funcionando.
