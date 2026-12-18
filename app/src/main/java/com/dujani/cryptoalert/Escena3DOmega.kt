package com.dujani.cryptoalert

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.chrisbanes.haze.HazeState
import io.github.sceneview.SceneView
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.node.CylinderNode
import io.github.sceneview.node.SphereNode
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes

// Adaptador mínimo a motores compatibles reales (fase 17):
// Haze 1.7.0 (Kotlin 2.2.21 exacto; 1.7.3 exige AGP9.1/compileSdk37) (cristal/blur) y SceneView 4.18.0 (fila SDK36/Kotlin2.2/JVM21)
// (3D PBR), Apache-2.0, dentro de la APK. No es un motor propio.
val estadoHazeOmega = HazeState()

/** Globo/núcleo 3D PBR con anillos orbitales (Filament). */
@Composable
fun Globo3DOmega(modifier: Modifier = Modifier) {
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
        cameraNode = cameraNode,
        childNodes = rememberNodes {
            add(
                SphereNode(
                    engine = engine, radius = 0.85f,
                    materialInstance = materialLoader.createColorInstance(
                        Color(0xFF0A3D5C), metallic = 0.85f, roughness = 0.18f
                    )
                )
            )
            add(
                CylinderNode(
                    engine = engine, radius = 1.25f, height = 0.035f,
                    materialInstance = materialLoader.createColorInstance(
                        MotorDiseno.cian, metallic = 0.9f, roughness = 0.12f
                    )
                ).apply { rotation = Rotation(x = 72f, z = 18f) }
            )
            add(
                CylinderNode(
                    engine = engine, radius = 1.45f, height = 0.03f,
                    materialInstance = materialLoader.createColorInstance(
                        MotorDiseno.verde, metallic = 0.9f, roughness = 0.12f
                    )
                ).apply { rotation = Rotation(x = 58f, z = -24f) }
            )
        },
        onFrame = { frameTime ->
            childNodes.forEachIndexed { i, node ->
                node.rotation = Rotation(
                    x = if (i == 0) 12f else 72f - i * 14f,
                    y = (frameTime * (12 + i * 7)) % 360f,
                    z = if (i == 0) 0f else 18f - i * 20f
                )
            }
        }
    )
}
