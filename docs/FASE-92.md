# Fase 92 — Noticias impacto / optimización / MLC relanzado

- Noticias con el diseño de la imagen de impacto de Dujani:
  ORDENADO POR IMPACTO, primera destacada más grande con
  IMPACTO ALTO, icono, titular completo, variación y mini
  gráfica reales, PUBLICÓ/DECLARA en horizontal, impacto
  sobre 10 y correlación noticia-precio con barras de
  semáforo segmentadas (verde positivo confirmado, amarillo
  medio, rojo alto/no verificada). Las demás ordenadas de
  mayor a menor impacto con la misma organización. Sin dato
  real de precio, correlación SIN DATO REAL, sin inventar.
- Optimización: algoritmos, orden de noticias y señal
  destacada en segundo plano con caché; solo recalcula con
  precio, noticia o activo nuevo. Caché de afectados.
- MLC: relanzada la compilación v0.20.0 con la pareja
  TVM+MLC corregida (tvm-ffi del checkout al final, caché
  de compilación limpia v3), chip Elite primero y genérica.
  Si package no queda verde, inferencia PRÓXIMAMENTE rojo
  con motivo, sin fingir.

- Muchos activos SIN DATO: cada resultado del buscador pide
  precio y variación reales con fuentes de respaldo en orden
  y fuente declarada en la fila. Cripto: CoinGecko,
  CoinMarketCap (clave de Dujani), Binance, Kraken, Yahoo.
  Tradicional: Yahoo (futuros ZC=F), Twelve Data y Alpha
  Vantage (clave de Dujani). Causa: los resultados nunca
  pedían cotización y Kraken quedaba fuera de quotesSeguidos.

- Optimización completa: cálculo en segundo plano con caché
  (algoritmos, noticias impacto/correlación, señales), solo
  recalcula con precio/noticia/activo nuevo; listas por
  partes en noticias/mercados/buscador conforme baja; buscar
  espera letras y cancela la búsqueda anterior; filas con
  clave para no repintar toda la pantalla por un cambio
  chico; iconos/marcas en caché reutilizados sin descargar.
