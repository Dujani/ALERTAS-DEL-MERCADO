# Fase 83 — Graficas sin contorno interior y VWAP DXY

- Detalle de activo: fuera el apartado de en medio
  (simbolo/precio repetido) entre el selector de mercado y
  la grafica; el selector ya muestra simbolo, nombre y precio.
- Todas las graficas: fuera el contorno interior rectangular,
  el mas cercano al centro (borde propio de Grafico43 y
  GraficoVelasCobre69, y lineas de borde de la rejilla en
  Grafico43, GraficoVelas, GraficoGrande, GraficoVelasInicio
  y VelasDensas32). Queda solo el contorno exterior de la
  placa que contiene cada grafica.
- VWAP: decia SIN VOLUMEN EN LA FUENTE en DXY porque un
  indice no se negocia en si mismo y Yahoo (DX-Y.NYB) no da
  volumen por vela. Ahora se calcula con el volumen real
  por vela de su futuro equivalente (DX=F; ES=F para S&P 500,
  NQ=F para Nasdaq, YM=F para Dow) y se etiqueta
  FUTURO DX=F · YAHOO FINANCE. Si el futuro no responde, se
  declara INDICE SIN VOLUMEN PROPIO (y DIVISA SIN VOLUMEN
  PROPIO en divisas al contado), sin inventar volumen.
  Donde la fuente da volumen (Kraken/Yahoo) VWAP sigue con
  su valor real de la fase 82.
- v1.1.68 Alfa vc85, instalable encima de v1.1.67, sin
  instalar por Muse. Pendiente comprobacion en RedMagic.
