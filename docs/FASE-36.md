# Fase 36: relieve y colores de la imagen original

Evidencia: captura de Dujani en su RedMagic (fase35) — organizacion
correcta como fase01-inicio, pero plano, sin relieve ni los colores
del render original. Esta fase no mueve la organizacion: aplica
acabado sobre los componentes fase01 (Inicio, Radar, Mercados,
Fuentes/Ajustes).

## Colores HEX medidos de pixeles

Medidos sobre fase01-inicio/radar/mercados/fuentes-ajustes
(1008x2240, cuantizacion + clusters saturados):
fondo `#000C18`, panel `#071826`, panel claro `#0C2432`,
cian `#2080A0`..`#22C8EE`, verde `#00E040`, rojo `#E02020`,
ambar `#E08000`. Tokens en `Fase36Core.kt` (`TOKENS36_HEX`).

## Motor -> donde se ve

| Motor | Donde se ve |
|---|---|
| SceneView 4.18.0 + Filament (3D PBR, en la APK) | Globo con anillos orbitales en el centro del RADAR DE MERCADO de Inicio, ARM64 fisico (RedMagic). En emulador x86_64 no compone y queda el radar Compose como respaldo declarado. |
| Haze 1.7.0 | Cristal/blur real detras de cada `Panel35` de fase01. |
| AGSL RuntimeShader | `FondoShaderOmega`: cristal, fresnel y reticula dentro de cada `Panel35`. |
| Relieve multicapa Compose | Sombra, cristal, bisel luminoso y glow en paneles, chips, iconos de activo, radar y velocimetro. |

Codigo propio solo como adaptador; nunca la captura como fondo.
Datos reales intactos; organizacion fase35 sin mover (verificado
por `Fase36Test`).
