# Fase 99 — MLC en APK, velas OHLC y letras horizontales

- Librería MLC compilada en fase 97 (mlc-llm v0.20.0 + TVM
  emparejados, Qwen3 0.6B q4f16_0, OpenCL Adreno Snapdragon
  8 Elite SM8750 y genérica) incluida en la APK: CI la baja
  de la release `mlc-motor` verificando SHA-256 (127 MB, no
  cabe en git). Manifiesto `mlc-motor.json` publicado en esa
  release. Qwen3 0.6B infiere de verdad con pesos descargados
  (PROBAR); los demás modelos siguen PRÓXIMAMENTE rojo porque
  cada modelo lleva su librería compilada.
- Velas OHLC: causa de ADX/Ichimoku/ATR/Aroon en rojo era el
  recorte a 24 velas (piden 25–52). Ahora 120 velas reales:
  Kraken OHLC, Yahoo 1 mes/60m, y respaldo Binance klines,
  Kraken, CoinGecko /ohlc y Yahoo cuando faltan. Sin velas en
  ninguna fuente se declara, sin inventar.
- Letras verticales: Chip43 ya no se expande a todo el ancho
  en una Row estrangulando el texto vecino (Reglas de Alerta:
  precio cae debajo, cambio 1H, y demás menús/submenús).
  Quien lo quiere ancho completo pasa fillMaxWidth/weight.
  FilaActivo43 valor acotado igual que Fila43.
- Versión v1.1.84 Alfa vc101, actualiza encima de v1.1.83.
