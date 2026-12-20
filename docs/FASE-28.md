# Fase 28 — pantallas con peor SSIM (2026-12-19)

Autorizada textualmente por Dujani pese al aviso: corregir INICIO,
VIGILANCIA, NOTICIAS, ESTADOS e IA con el skill de clonación de
diseño y bucle 1:1, sin degradar Inicio aprobado. Base fase27
`6904beb`, rama `fase28-peor-ssim`, 1.1.14-fase28 vc31.

## Diagnóstico desde las capturas CI de la fase 27
- VIGILANCIA (0,2627) y ESTADOS (0,2784) capturaban INICIO: la
  sección inicial se aplicaba en `LaunchedEffect` tras componer
  Inicio (ANR de 7,2 s en el emulador qemu) y la captura salía
  antes del cambio. No era la pantalla real.
- NOTICIAS (0,2674) e IA (0,2814) duplicaban cabecera: panel
  genérico fase 24 encima de la cabecera FASE propia del cuerpo,
  empujando el contenido de la referencia fuera de pantalla.
- INICIO (0,2392): «CODICIA» solapado por el 72 del velocímetro,
  sparkline recortado abajo, «STOP LOSS» truncado a «STOP»,
  etiqueta de precio del gráfico recortada a la derecha y las
  filas de OPORTUNIDADES IA fuera de pantalla como en la
  referencia sí entran.

## Qué cambió
- Sección inicial síncrona desde el extra (`seccionInicial28`),
  igual Ballenas/Secciones/Todo el mercado: primer frame ya en la
  pantalla pedida, sin componer Inicio antes.
- Sin panel genérico duplicado en NOTICIAS, IA, VIGILANCIA y
  CONSOLIDACION/ESTADOS (`mostrarPanelDuplicado28`): el cuerpo ya
  trae su cabecera FASE 3/6/7/10 como la referencia. El resto de
  pantallas conserva su panel.
- Inicio sin degradar lo aprobado: velocímetro sin solape,
  sparkline completo, «STOP LOSS» entero, etiqueta de precio sin
  recorte y compactación leve (radar 184→176 dp, velas 66→58 dp)
  para que entre la primera oportunidad como en la referencia.
- `Fase28Test` nuevo. Datos, funciones, destinos y PRÓXIMAMENTE
  rojo intactos; sin captura como fondo.

## Honestidad
- Métricas CI SSIM/PSNR/DeltaE/MAE/RMSE con superposición y mapa
  de calor; tabla antes/después en el informe de entrega. Sin
  medición no se declara 1:1 ni 100 %.
- Nada instalado, sin release, `main` intacto, ADB solo emulador
  qemu de CI, nunca `emulator-5554` ni el RedMagic.
- La comprobación de Dujani en su RedMagic es la evidencia final.
