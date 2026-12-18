package com.dujani.cryptoalert

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.chrisbanes.haze.HazeState
import io.github.sceneview.SceneView
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader

// Adaptador mínimo a motores compatibles reales (fase 17):
// Haze 1.7.0 (cristal/blur) y SceneView 4.18.0 + Filament
// (3D PBR, fila SDK36/Kotlin2.2/JVM21), Apache-2.0, en la APK.
val estadoHazeOmega = HazeState()

/** Globo/núcleo 3D PBR con anillos orbitales (Filament). */
@Composable
fun Globo3DOmega(modifier: Modifier = Modifier) {
    // Filament en emulador x86_64 sin GPU real cerraba la app en CI;
    // el 3D PBR se activa en ARM64 fisico (RedMagic) y en el resto
    // queda el radar Compose encima, sin cierre.
    val esEmulador = Build.FINGERPRINT.contains("generic") || Build.MODEL.contains("sdk", true) || Build.HARDWARE.contains("ranchu")
    if (esEmulador || !Build.SUPPORTED_ABIS.contains("arm64-v8a")) return
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val materialLoader = rememberMaterialLoader(engine)
    val cameraNode = rememberCameraNode(engine) {
        position = Position(z = 4.2f)
    }
    SceneView(
        modifier = modifier,
        engine = engine,
        modelLoader = modelLoader,
        cameraNode = cameraNode
    ) {
        SphereNode(
            radius = 0.85f,
            materialInstance = materialLoader.createColorInstance(
                Color(0xFF0A3D5C), metallic = 0.85f, roughness = 0.18f
            )
        )
        TorusNode(
            majorRadius = 1.25f, minorRadius = 0.035f,
            rotation = Rotation(x = 72f, z = 18f),
            materialInstance = materialLoader.createColorInstance(
                MotorDiseno.cian, metallic = 0.9f, roughness = 0.12f
            )
        )
        TorusNode(
            majorRadius = 1.45f, minorRadius = 0.03f,
            rotation = Rotation(x = 58f, z = -24f),
            materialInstance = materialLoader.createColorInstance(
                MotorDiseno.verde, metallic = 0.9f, roughness = 0.12f
            )
        )
    }
}
