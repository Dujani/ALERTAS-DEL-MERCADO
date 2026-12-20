# Fase 30 — Estabilizar Inicio y Oportunidades (2026-12-19)

Autorizada textualmente por Dujani pese al aviso. Base fase29
`561a4cb`, rama `fase30-inicio-oportunidades`, 1.1.16-fase30
vc33. Skill de clonación de diseño, bucle 1:1, sin degradar
Inicio aprobado.

## Diagnóstico
INICIO bajó 0,2538→0,2343 y OPORTUNIDADES 0,3108→0,2960 en la
fase 29 sin tocar esas pantallas: la captura CI no era
determinista.
- La maqueta heredaba el estado real (`estadoEjemploCaptura(
  estadoReal)`) y se regeneraba cada vez que el flujo de ajustes
  emitía, incorporando lo que la caché/alertas reales hubieran
  cargado en carrera.
- La maqueta usaba la hora real: antigüedades («hace X s»),
  velas, expedientes y escenarios cambiaban entre corridas.
- El barrido del radar de ejemplo y la aguja del velocímetro
  se animaban durante la captura.
- El ViewModel cargaba caché, alertas y series reales también
  en modo captura, compitiendo por CPU con el primer frame.

## Qué cambió (solo captura CI, datos reales intactos)
- Reloj fijo de maqueta `AHORA_CAPTURA_30` y `ahoraUi30()`:
  fijo solo con el extra «ejemplo» de CI; en uso real, hora
  real y datos reales como siempre.
- Maqueta desde `UiState()` por defecto, sin heredar estado
  real ni regenerarse por ajustes: mismos datos de la
  referencia (BTC 97.842, índice 72) en cada corrida.
- Inicio: antigüedad del índice con reloj de captura.
  Oportunidades: escenarios generados con reloj de captura.
- Radar de ejemplo y aguja del velocímetro quietos en captura.
- ViewModel sin cargar caché/alertas/series reales en captura.
- `Fase30Test` nuevo: maqueta idéntica entre dos generaciones
  y reloj fijo solo en captura.

## Honestidad
Métricas CI SSIM/PSNR/DeltaE/MAE/RMSE con tabla antes/después
en la entrega; sin medición no se declara 1:1 ni 100 %. Nada
instalado, sin release, `main` intacto, ADB solo emulador qemu
de CI, nunca `emulator-5554`. La comprobación de Dujani en su
RedMagic es la evidencia final.
