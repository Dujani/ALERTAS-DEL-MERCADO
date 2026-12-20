# Fase 47 — Industrial Retrofuturista Metálico Esqueuomórfico

Prompt maestro aplicado solo a la capa visual, base fase 46
(`977f988`), rama `fase47-industrial`, 1.1.32-fase47 vc49.

## Tres condiciones
1. Fidelidad visual: negro/grafito/acero oscuro, superficies
   metálicas, biseles, contornos mecanizados e iluminación técnica
   en las 48 pantallas, menús, submenús y diálogos.
2. Integridad funcional: no se tocó lógica, cálculos, señales,
   APIs, bases de datos, navegación, permisos, validaciones,
   procesos ni acciones. Mismas firmas de primitivas compartidas.
3. Verificación: CI con pruebas unitarias + lint + backend,
   capturas en emulador qemu de las 48 pantallas, comparación
   SSIM/PSNR/ΔE contra las referencias cobre 001-048 (tabla en el
   informe visual; el diseño nuevo ya no es cobre, así que la
   cifra mide distancia a la referencia anterior, no fidelidad
   al prompt) y comprobación de Dujani en su RedMagic.

## Diagnóstico
Kotlin + Jetpack Compose, compileSdk/targetSdk 36, minSdk 29.
La capa visual compartida vive en `MotorDiseno` (diccionario
global), `Fase41Ui` (fondo/acentos), `Fase42Ui` (placa/cabecera/
título/botón), `Fase43Ui` (placas/chips/filas/controles),
`Fase44Ui` (textura/marco/tornillo) y `MaterialTheme` en
`MainActivity` (diálogos). Aplicar los tokens ahí cubre las 48
pantallas sin reescribirlas ni mover funciones de su apartado
(fase 46 intacta: 8 apartados, sin rejilla numerada).

## Tokens globales (`Fase47Core`)
Fondo `#07090C`, fondo secundario `#0D1117`, superficie elevada
`#151B22`, metal oscuro `#202832`, borde metálico `#394552`,
bisel iluminado `#566575`, texto `#E7EDF3`, secundario `#9AA8B6`,
tenue `#687684`, verde `#36D17A`, ámbar `#F2B84B`, rojo
`#F05B61`, azul técnico `#48A9E8`. Radios 8/6/4 dp, elevaciones
6/3 dp, bordes 1.2/1 dp. Sin dependencias nuevas: Canvas nativo
para acero cepillado, marco mecanizado y tornillos; se reutilizan
Haze/AGSL/Filament ya presentes donde ya se usaban.

## Qué salió / qué entró
Salió: paleta cobre/naranja dominante, brasas, glow permanente,
textura cobre por imagen en placas y fondo, botón ámbar luminoso,
sombras de acento de color.
Entró: tokens negro/grafito/acero, acero cepillado sutil con
microestrías, bisel superior + sombra inferior (una dirección de
luz), doble marco mecanizado con hebillas y tornillos de acero,
botones de consola grafito con indicador ámbar, campos hundidos,
interruptores/deslizadores de precisión y colores de estado solo
con significado real (verde positivo, ámbar advertencia, rojo
crítico/PRÓXIMAMENTE, azul técnico).

## Archivos
Nuevos: `Fase47Core.kt`, `Fase47Ui.kt`, `Fase47Test.kt`,
`docs/FASE-47.md`. Modificados solo visuales: `MotorDiseno.kt`,
`Fase41Ui.kt`, `Fase42Ui.kt`, `Fase43Ui.kt`, `Fase44Ui.kt`,
`MainActivity.kt` (MaterialTheme), `app/build.gradle.kts`
(versión) y pruebas de tokens `Fase12Test`/`Fase14Test`.
