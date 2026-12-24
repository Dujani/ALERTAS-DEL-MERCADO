# Fase 128 — Indicadores complementando todo (v1.3.2 Alfa)

Tres puntos de Dujani, sin resumir:

1. **Indicadores de la gráfica votando con todo** — Mapa de calor,
   Bollinger, VWAP, Ichimoku, Fibonacci, volumen, RSI y MACD ya
   visibles en la gráfica ayudan y se complementan con los 31
   algoritmos de mercado, los algoritmos internos y de noticias
   hasta 50, las noticias relevantes, toda la información que da
   la aplicación, las IA disponibles y los algoritmos de
   aprendizaje, votando juntos sin duplicar lo mismo.
2. **Información precisa que realmente afecta al mercado** — El
   resultado conjunto es información precisa y real que afecta al
   mercado, no información que divague ni relleno, declarando
   evidencia, confianza y qué dato faltó, sin inventar correlación
   como causa.
3. **Todos los mercados y criptomonedas** — Ese complemento
   preciso aplica a todo el mercado sin excepción, criptomonedas,
   acciones, forex, materias primas, índices, bonos, ETF,
   derivados, REITs y mercado monetario, sin dejar ninguno fuera.

## Qué se implementó y dónde

- `analisis/Complemento128.kt`: consenso conjunto ponderado
  (-100..+100) de siete grupos con dato real — indicadores de la
  gráfica (8), 31 algoritmos de mercado, algoritmos internos y
  de noticias hasta 50, noticias relevantes del activo, IA
  disponible reciente de ese activo, aprendizaje avanzado y
  miedo/codicia — con confianza por cobertura y acuerdo,
  evidencia por grupo y faltantes declarados. Sin duplicar:
  VWAP, Ichimoku y Bollinger ya votan como indicadores, así que
  sus algoritmos equivalentes no votan dos veces cuando el
  indicador tiene dato real (se declara cuántos se quitaron).
  Sin datos reales no hay consenso inventado: PRÓXIMAMENTE.
- `analisis/Algoritmos31.kt` (`PanelAlgoritmos31`, el panel de
  Análisis IA de cualquier activo/mercado): sección
  «COMPLEMENTO CONJUNTO» con consenso, confianza, decisión,
  evidencia, faltantes y cada grupo con su conteo con dato real
  y su barra, encima de los 10 apartados y los 50 algoritmos
  uno por uno, sin quitar información.
- `pantallas/MiedoPropio120.kt`: el aprendizaje avanzado también
  vota en el miedo/codicia propio junto con indicadores,
  algoritmos, noticias e IA, con pesos que aprenden cada hora;
  declaración de algoritmos corregida (31 de mercado + internos
  y de noticias hasta 50, sin inflar conteos).
- Prueba `Fase128Test`: consenso sin duplicar, sin datos no
  inventa, faltantes declarados, conexión en panel y miedo
  propio, versión v1.3.2 vc129.

## Límites honestos

- Hipótesis con evidencia y confianza, no recomendación de
  compra ni venta ni certeza; correlación no es causa.
- La IA solo vota si hay análisis reciente (menos de 2 h) de ese
  activo; sin análisis se declara faltante, no se inventa.
- Miles de activos tick a tick gratis sigue sin ser posible: el
  complemento calcula sobre el activo visto/seguido con sus
  velas, serie, noticias e IA reales, por lotes y bajo demanda.
- Pendiente comprobación de Dujani en su RedMagic; su captura
  manda. No perfecto ni 1:1 por compilación o CI.
