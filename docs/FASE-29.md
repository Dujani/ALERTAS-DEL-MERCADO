# Fase 29 — Noticias, Estados y Riesgos reales (2026-12-19)

Autorizada textualmente por Dujani pese al aviso. Base fase28
`7989f19`, rama `fase29-noticias-estados-riesgos`, 1.1.15-fase29
vc32. Skill de clonación de diseño, bucle 1:1.

## Diagnóstico desde capturas CI fase 28
- NOTICIAS 0,2489: título «Titulares» duplicado, pestañas, buscador
  y cinco filas de filtros empujaban la primera tarjeta fuera de
  pantalla. La referencia trae buscador, Estado/Fuente/Activo,
  estados y tarjetas.
- RIESGOS 0,2459: diálogo «Pixel Launcher isn't responding» del
  emulador tapando la captura (PSNR 7,25) y el panel mapa de
  calor/contagio ocupando la primera pantalla, con Anomalías
  —su referencia fase05— bajo el pliegue.
- ESTADOS 0,2602: se capturaba la vista previa de diseño contra
  la referencia de Consolidación; no era el estado general real.

## Qué cambió
- Noticias sin título duplicado ni trío repetido; buscador como la
  referencia; Estado/Activo visibles y el resto de filtros
  plegados tras el botón Filtros, sin perder ninguna opción ni
  función. Primera tarjeta en pantalla.
- Riesgos: Anomalías primero como su referencia; mapa de calor,
  riesgos acumulados y contagio al final del cuerpo
  (`PanelRiesgos29`), con navegación real a Intermercado.
- Estados captura Consolidación real; sin título duplicado en
  Consolidación, Noticias ni Anomalías.
- Captura CI: se detiene Pixel Launcher del emulador antes de
  capturar para que su ANR no tape la pantalla.
- `Fase29Test` nuevo. Datos reales, PRÓXIMAMENTE rojo intacto,
  sin captura como fondo.

## Honestidad
Métricas CI SSIM/PSNR/DeltaE/MAE/RMSE con tabla antes/después en
la entrega; sin medición no se declara 1:1 ni 100 %. Nada
instalado, sin release, `main` intacto, ADB solo emulador qemu
de CI, nunca `emulator-5554`. La comprobación de Dujani en su
RedMagic es la evidencia final.
