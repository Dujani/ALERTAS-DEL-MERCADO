# Fase 17 relieve fuerte uno a uno
Evidencia: capturas reales fase16 de Dujani; botón 250 mil USD con relieve y otras partes planas.
Causa: el fondo plano posterior tapaba el relieve dibujado detrás.
Corrección: relieve1000 con capa de cristal sobre cualquier fondo (bisel, banda diagonal, micro-retícula, glow, grosor lateral), aplicado a paneles, tarjetas Secciones/Noticias, chips FilterChip, ChipOmega, botones neón/cristal/motor, selección de navegación, nota/tag/en vivo e icono.
Actualización tipo MicMask verificada: Atom+update.json sin caché, más reciente aunque se salten números, al abrir/cada 3 min/primer plano/cambio pantalla, diálogo+tarjeta, descarga 0-100 solo si acepta.
Medición: capturas CI y SSIM/PSNR/DeltaE en informe-visual; sin afirmar 1:1 sin medición.

## OMEGA 300 Universal Adapter (añadido 2026-12-18)
Modo A VISUAL ONLY: solo capa visual; funciones/servicios/BD/API/lógica intactos. Selección inteligente de motores solo visuales REQUIRED, financieros/IA/datos/API/auth/BD DISABLED para este añadido. Manifest en docs/omega-dependency-manifest.json con versiones reales; Compose/Skia nativo basta, sin dependencias nuevas. Referencia: ZIP 53 imágenes SHA-256 f1c6ad90…66550e, formas/tamaños/texturas/colores/superficies/gráficas detalladas, nunca captura como fondo, datos reales en uso normal.

## Dónde se ejecuta cada motor (aclaración 2026-12-18)
| Motor | Dónde | Archivo/componente real | Estado |
|---|---|---|---|
| Reference Image Analysis / Segmentation / Token Extraction / Pixel Geometry | Aquí/CI al construir | docs/MANIFIESTO-DISENO.md, MotorDiseno.kt | Verificado en repo |
| Screenshot Comparison / SSIM / PSNR / DeltaE | CI emulador efímero | tools/comparar_visual.py, artefacto comparacion-visual | Verificado run 50369931895 |
| Global Theme / Material Surface / Lighting / Reflection / relieve 3D | Dentro de la APK (Compose/Skia) | MotorDiseno.kt, Relieve1000Ui.kt, OmegaUi.kt | Compilado CI verde |
| Animation / icono radar | Dentro de la APK | IconoAnimadoUi.kt | Compilado |
| Responsive Geometry / HUD Navigation | Dentro de la APK | MotorDiseno.kt, OmegaUi.kt FondoSeleccionOmega | Compilado |
| Financial Graphics velas/radar/grafo | Dentro de la APK | VelasCore.kt, IntermercadoUi.kt, UnoAUnoUi.kt | Compilado, datos reales |
| Dependencias compilación | Gradle/CI | build.gradle.kts, Compose BOM 2025.12.01 | Sin dependencias nuevas |
| Termux | Solo clon/push/firma con clave | ~/CryptoAlertAI, ~/claves | Sin motores permanentes ni paquetes pesados |
Compose/Skia nativo basta; no se instalan 100 motores ni SDK 3D.

## Motor visual descargado o propio (2026-12-18)
Evaluado Haze (glass/blur Compose, Apache-2.0, Maven Central): su 2.3.0 exige compileSdk 37.1 y el proyecto usa 36, incompatible sin migración mayor; no se descarga algo incompatible ni sin usar. En su lugar motor propio real implementado: shader AGSL RuntimeShader en MotorVisualOmega.kt conectado a PanelOmega (todas las pantallas), cristal/metal/fresnel/especular/retícula/glow dentro de la APK, respaldo relieve Compose en Android <13. Sin crecimiento por dependencia externa.

## Motores compatibles 3D (corrección 2026-12-18, no motor propio)
- SceneView 4.18.0 (fila SDK36/Kotlin2.2/JVM21) (Apache-2.0, Maven Central): fila compatible con Kotlin 2.2.21/compileSdk 36 (4.18 exige Kotlin 2.3, 4.81 compileSdk37). Implementado en Escena3DOmega.kt: globo PBR metálico + anillos orbitales en el radar de Inicio, rotando, dentro de la APK.
- Haze 1.7.0 (Kotlin 2.2.21 exacto; 1.7.3 exige AGP9.1/compileSdk37) (Apache-2.0): cristal/blur en PanelOmega con fuente FondoOmega; 2.3 exige compileSdk 37.1, descartada esa versión.
- AGSL RuntimeShader nativo Android 13+ como shader de superficie en PanelOmega, respaldo Compose.
- Código nuestro solo adaptador/escena/tokens. Rajawali/Unity/Unreal descartados.
