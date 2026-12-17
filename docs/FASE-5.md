# Fase 5 — Anomalías, flujos/liquidez y calendario macro (0.5.0-fase5)

Diseño clonado de las imágenes aprobadas `fase05-anomalias.webp`,
`fase05-ballenas.webp`, `fase05-flujos-liquidez.webp` y
`fase05-calendario-macro.webp` (etiquetas tal cual; valores reales
medidos, no los de ejemplo de la imagen).

## Anomalías (sección «Anomalías»)

- Puntuación Z del rendimiento diario frente a los últimos 60 días de
  la serie real guardada (Kraken/Yahoo), volatilidad realizada de
  14 días frente a 90, rango inusual desde las velas guardadas, hueco
  entre cierres y volumen reciente frente a su media cuando la fuente
  da volumen real.
- «Movimiento sin noticia localizada»: ningún expediente con el activo
  en las últimas 48 h. No afirma que no exista causa.
- Todo el mercado sin excepción ni preferencia: además de los
  seguidos, el universo se descarga por lotes de CoinGecko (2 páginas,
  200 activos) y se calcula la Z transversal dentro del lote,
  declarado en la explicación de cada anomalía.
- Umbral Z editable 1,5–5,0 (defecto 2,5), historial guardado en Room
  y alerta opcional desactivada por defecto con enfriamiento de 6 h.
- Sin serie suficiente no hay Z: se dice en pantalla, no se inventa.

## Flujos y liquidez (sección «Flujos y liquidez»)

Fuentes gratuitas verificadas en vivo el 2026-12-17:

- **Libro de Kraken** (`Depth`, 500 niveles): liquidez en USD a
  ±1 %/±2 %/±5 %, spread y desequilibrio compras/ventas por par.
- **DefiLlama stablecoins**: circulación total USD y cambio neto
  día/semana/mes (emisión/quema neta = liquidez potencial, no compra
  confirmada).
- **Kraken Futuros** (API pública): interés abierto y funding de
  perpetuos.
- **Ballenas** (0.4.2) integradas con botón desde Flujos.
- **No disponible, declarado en pantalla**: flujo por billeteras
  (exchange inflow/outflow) y flujos ETF, sin fuente gratuita
  verificada. No se estiman como reales.
- Caché en Room para pintar al instante con su antigüedad.

## Calendario macro (sección «Calendario macro»)

Calendarios oficiales verificados en vivo el 2026-12-17:

- **Reserva Federal**: reuniones del FOMC; decisión el segundo día a
  las 14:00 hora del Este, como publica la Fed.
- **Banco Central Europeo**: reuniones de política monetaria; decisión
  y rueda de prensa el día 2 a las 14:15 hora de Fráncfort.
- **BEA**: publicaciones de PIB e ingreso/gasto personal (PCE), hora
  del Este publicada.
- Horas convertidas a `America/Mexico_City`, cuenta atrás, impacto,
  filtros Todos/FED/BCE/BEA/CPI/Empleo, enlace al calendario oficial
  y expedientes relacionados tras el evento.
- Expectativa y dato anterior solo si la fuente los publica; las
  fuentes oficiales usadas no publican expectativa y así se dice.
- **No disponibles, declarados**: Banxico (sitio con JavaScript, sin
  calendario legible por máquina), BLS e INEGI (403 al acceso
  automático), verificado el 2026-12-17. No se inventan sus fechas.
- Recordatorio opcional desactivado por defecto (1/6/24/72 h antes),
  comprobado al abrir y al actualizar; sin servidor no hay aviso con
  la app cerrada garantizado (fase 7).
- Eventos guardados en Room: sin conexión se muestra el calendario
  guardado con su antigüedad.

## Datos y migración

Room v6 con migración desde v5 conservando reglas, alertas,
expedientes, series, ajustes y caché. Tablas nuevas:
`anomalias_historial`, `eventos_macro`, `cache_fase5`.

## Inventario de etiquetas contra las imágenes fase05

- Anomalías: «FASE 5», «ANOMALÍAS», «Detecta movimientos extremos sin
  noticia localizada en todo el mercado.», «Todo el mercado»,
  «UMBRAL EDITABLE», «Puntuación Z mínima», «|Z| ≥», «Solo se muestran
  activos con |Z| igual o superior al umbral.», «Puntuación Z /
  Desviación respecto al comportamiento habitual.», «Volatilidad /
  Expansión del rango y volumen reciente.», «Movimiento sin noticia /
  Sin noticia localizada en fuentes rastreadas.», «PUNTUACIÓN Z»,
  «Volatilidad», «Movimiento sin noticia localizada», navegación
  Inicio/Radar/Alertas/Mercados/Secciones.
- Flujos y liquidez: «FASE 5 · FLUJOS Y LIQUIDEZ», «Liquidez, entradas
  y salidas en tiempo real», «LIQUIDEZ TOTAL», «ENTRADAS», «SALIDAS»,
  «Gráfico de flujo», «Flujo neto · Entradas · Salidas», rangos
  1H/4H/24H/7D, «Profundidad del libro», «Compras», «Ventas»,
  «±1 %/±2 %/±5 %», «Spread», «Óptimo», «Bid/Ask», «Métrica no
  disponible», «Flujo por billeteras (Exchange Inflow/Outflow)»,
  «Sin datos por ahora», «No es asesoramiento financiero».
- Calendario macro: «FASE 5», «CALENDARIO MACRO», «Eventos que mueven
  el mercado cripto», filtros «Todos/Fed/BCE/CPI/Empleo» (+BEA),
  «PRÓXIMO EVENTO», «CUENTA ATRÁS», «DÍAS/HORAS/MIN/SEG», «Hora de
  México», «IMPACTO ALTO/MEDIO», «Expectativa», «Ver detalle ›»,
  «Contexto BTC/USD», «Velas recientes · Antes de eventos macro»,
  «Alcista/Bajista».
- Ballenas: sin cambios de diseño en esta fase (ya clonada en 0.4.2),
  accesible desde Flujos.
- Diferencias honestas frente a la imagen: los valores son reales
  medidos (no los de ejemplo); «ENTRADAS/SALIDAS» son emisión/quema
  neta de stablecoins de DefiLlama porque el inflow/outflow por
  billeteras no tiene fuente gratuita y va en la tarjeta de métrica
  no disponible, como en la propia imagen; el gráfico de flujo usa
  barras día/semana/mes reales en vez de una serie horaria inventada.

## Límites

- La Z de seguidos usa rendimientos diarios; intradía puede tardar en
  reflejarse hasta el cierre diario de la serie.
- El universo por lotes es Z transversal del lote descargado, no
  historia propia de cada activo.
- DefiLlama actualiza la circulación con cadencia diaria aproximada.
- El interés abierto es solo de Kraken Futuros, no de todo el mercado
  de derivados.
- Sin servidor (fase 7) no hay vigilancia 24/7 con la app cerrada.
