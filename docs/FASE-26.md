# Fase 26 — cuerpo de cada subpantalla (2026-12-19)

Autorizada por Dujani: reconstruir el cuerpo de cada subpantalla
elemento por elemento, skill de clonación de diseño actualizado
(bucle 1:1). Base fase25 `028135c`, rama
`fase26-cuerpo-subpantallas`, 1.1.12-fase26 vc29.

## Qué cambió
- Nuevo `Fase26Ui.kt`: primitivas del cuerpo con la forma biselada
  del panel fase 25/Inicio (esquinas cortadas 4/18 dp), riel de
  acento, línea de luz superior, chips y botones biselados, filas
  con separador luminoso y PRÓXIMAMENTE rojo debajo del nombre.
- Todos los controles del cuerpo que usaban primitivas fase 21
  (tarjeta redondeada 16 dp) pasan a primitivas 26 en 14 archivos,
  sin tocar datos, funciones ni destinos.
- `ordenCuerpo26` fija el orden de secciones de las 23
  subpantallas según su lámina; `Fase26Test` lo verifica.

## Honestidad
- Componentes específicos (TarjetaAlerta, TarjetaExpediente,
  ChipFiltro, BotonNeon/Cristal, etc.) conservan su forma propia:
  pendiente exacto unificarlos uno a uno.
- Métricas CI con SSIM/PSNR/DeltaE/MAE/RMSE, superposición y mapa
  de calor (`tools/comparar_visual.py`); tabla antes/después en el
  informe de entrega. Sin medición no se declara 1:1.
- Nada instalado, sin release, `main` intacto, ADB solo emulador
  qemu de CI, nunca `emulator-5554` ni el RedMagic.
