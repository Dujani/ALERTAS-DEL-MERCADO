# Fase 27 — componentes específicos uno a uno (2026-12-19)

Autorizada textualmente por Dujani pese al aviso: unificar los
componentes específicos con el skill de clonación de diseño y
bucle 1:1. Base fase26 `021f8bb`, rama `fase27-componentes`,
1.1.13-fase27 vc30.

## Qué cambió
- Nuevo `Fase27Ui.kt`: forma biselada única `forma27`
  (4/18 dp, igual que Inicio/panel 25/cuerpo 26) y
  `forma27Chica` (3/10 dp) para chips/etiquetas/cajas de icono,
  con `Tarjeta27`, `Chip27`, `Boton27`, `Etiqueta27` y
  `CajaIcono27`.
- Unificados uno a uno (inventario en
  `COMPONENTES_UNIFICADOS_27`, verificado por `Fase27Test`):
  TarjetaAlerta (antes redondeada 18 dp con franja propia),
  TarjetaEscenario, ChipFiltro, ChipFase5/6, ChipVentana,
  Chip10, Tarjeta9/10, EtiquetaFase6, ChipEjemplo, TagEjemplo,
  EnVivoEjemplo, BotonIconoEjemplo, NotaEjemplo,
  ConceptoEjemplo, tarjetas de declaración/ballena del ejemplo,
  Boton/Chip/TarjetaMotor, Panel/Pill/EstadoEjemplo,
  BotonNeon/Cristal, ChipRelieve, TarjetaEjemplo, Tarjeta, Chip
  y BarraComponente.
- Iconos circulares de activo y medidores conservan su círculo:
  son el activo/la medición, no el contenedor.
- Datos, funciones, destinos y PRÓXIMAMENTE rojo intactos; sin
  captura como fondo.

## Honestidad
- Métricas CI SSIM/PSNR/DeltaE/MAE/RMSE con superposición y
  mapa de calor; tabla antes/después en el informe de entrega.
  Sin medición no se declara 1:1 ni 100 %.
- Nada instalado, sin release, `main` intacto, ADB solo
  emulador qemu de CI, nunca `emulator-5554` ni el RedMagic.
- La comprobación de Dujani en su RedMagic es la evidencia final.
