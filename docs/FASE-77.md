# Fase 77 — Temporalidad y vela activa

Causa raíz (captura/video de Dujani en su RedMagic): Grafico43
recibía cierres diarios y los trataba como horarios; para
temporalidades menores de 1H el agrupador devolvía las mismas
velas y lo único que cambiaba era el ancho de la última vela
según la fracción transcurrida ("solo engruesa la vela"). La
vela activa no se movía porque la serie era estática.

Corrección: al cambiar la temporalidad se descarga OHLC real de
esa temporalidad (Kraken OHLC por intervalo exacto, 15S/30S
desde operaciones reales de Kraken, Yahoo chart rango/intervalo
con reagrupación 4H/12H, CoinGecko puntos reales) y se
reconstruye toda la gráfica en todos los gráficos de velas
(Grafico43 con def en todas sus pantallas y Simulador). Ancho de
vela fijo. Vela activa: precio real cada 3 s (precioRapido) más
el precio en vivo del estado; actualiza cierre/máximo/mínimo/
cuerpo/mechas/color y al terminar el intervalo se cierra y nace
la siguiente. Sin resolución en la fuente (15S/30S fuera de
Kraken) la vela se forma con ticks reales en vivo, sin inventar
histórico. Estado visible bajo los botones: temporalidad,
número de velas reales y vela activa en vivo.
