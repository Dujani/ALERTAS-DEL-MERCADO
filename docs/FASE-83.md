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
- VWAP automatico para cualquier mercado: decia SIN VOLUMEN
  EN LA FUENTE en DXY porque un indice no se negocia en si
  mismo y Yahoo (DX-Y.NYB) no da volumen por vela. Ahora,
  sin que Dujani elija, se detecta sola la fuente
  equivalente con volumen real y se prueban en orden hasta
  que una responda con volumen: DXY -> futuro ICE DX=F y si
  no ETF UUP; S&P 500 -> ES=F/SPY; Nasdaq -> NQ=F/QQQ; Dow
  -> YM=F/DIA; VIX, FTSE, Nikkei, Hang Seng e IPC -> futuro
  o ETF equivalente; divisas al contado -> futuro CME
  (6E/6B/6A/6J/6M/6C/6S); rendimientos de bonos -> futuro
  (ZN/ZF/ZB) o ETF; negociables (accion, ETF, cripto,
  futuro, materia prima) -> su propio simbolo en Yahoo
  (cripto Kraken -> par Yahoo). La fuente usada se declara
  en pantalla: FUENTE AUTOMATICA: FUTURO ICE DX=F · YAHOO
  FINANCE, con la unidad de esa fuente; barra y color solo
  se comparan si el VWAP esta en la misma escala que el
  precio. Si ninguna responde con volumen, se declara
  INDICE/DIVISA SIN VOLUMEN PROPIO, sin inventar volumen.
  Donde la fuente da volumen (Kraken/Yahoo) VWAP sigue con
  su valor real de la fase 82.
- v1.1.68 Alfa vc85, instalable encima de v1.1.67, sin
  instalar por Muse. Pendiente comprobacion en RedMagic.
