# Fase 44 — acabado realista metálico cobre

Queja de Dujani con capturas fase 43 vs imagen 001: contornos
planos, superficie plana, botones planos, sin relieve; fondo
negro, hebillas y contornos realistas, velocímetro realista.

## Detalle medido en 001 (1152×2048)
- Panel interior `#1B1918`, cobre claro `#EFA268`, botón `#FD8B29`.
- Textura metal exacta recortada de zona vacía del panel
  (`textura_metal44`), monedas BTC/ETH/SOL exactas, tira del
  botón Ver radar (`textura_boton44`). Nunca la captura de fondo.

## Aplicado a las 48 pantallas
- Fondo negro `#050403` + textura + resplandor ámbar + brasas.
- Cada placa: textura exacta, AGSL `FondoShaderOmega`, doble
  bisel (luz superior, sombra inferior), hebillas en L con
  tornillo cúpula/ranura/brillo, marco interior.
- Cabecera y título metálico degradado con sombra ámbar.
- Botón principal ámbar con especular, textura y marco.
- Velocímetro: 50 segmentos rojo→ámbar→verde con glow, bisel
  por segmento, aros metálicos, marcas, MIEDO/CODICIA, aguja
  con volumen y buje tornillo; valor real de alternative.me.
- Monedas exactas BTC/ETH/SOL; resto con bisel radial.

## Motores
Textura exacta 001, AGSL RuntimeShader, Haze 1.7.0,
SceneView 4.18.0 + Filament en APK, Canvas de relieve.
Código propio solo adaptador de primitivas.

Sin afirmar 1:1: medición SSIM/PSNR/ΔE contra las 48 en el
informe visual de la entrega; clase según cifra.
