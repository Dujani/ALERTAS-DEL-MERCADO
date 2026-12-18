package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.currentStateAsState
import kotlin.math.cos
import kotlin.math.sin

// Icono animado de Dujani (diseño 13 editado) recreado en Compose:
// radar girando en sentido horario siguiendo su línea vertical
// delantera difuminada, cambio INSTANTÁNEO de color al tocar cada
// semicírculo (verde arriba, rojo abajo), semicírculos estáticos con
// partículas de su color y continentes teñidos del color tocado.
// Solo anima con la app en primer plano (RESUMED): en segundo plano
// no gasta batería.

private val VerdeRadar = MotorDiseno.verde
private val RojoRadar = MotorDiseno.rojoRadar

@Composable
fun IconoAnimadoRadar(tamano: Int = 54) {
    val cicloVida = LocalLifecycleOwner.current.lifecycle
    val estado by cicloVida.currentStateAsState()
    var angulo by remember { mutableFloatStateOf(-90f) } // empieza arriba

    LaunchedEffect(estado) {
        if (estado != Lifecycle.State.RESUMED || ModoCaptura.activo) return@LaunchedEffect
        var anterior = withFrameMillis { it }
        while (true) {
            val ahora = withFrameMillis { it }
            val dt = (ahora - anterior).coerceIn(0L, 100L)
            anterior = ahora
            // Una vuelta completa cada 6 segundos, sentido horario.
            angulo = (angulo + dt * 360f / 6000f) % 360f
        }
    }

    Box(Modifier.size(tamano.dp)) {
        Image(
            painter = painterResource(R.drawable.icono_radar),
            contentDescription = "Crypto Alert AI",
            modifier = Modifier.size(tamano.dp)
        )
        Canvas(Modifier.size(tamano.dp)) {
            val centro = Offset(size.width / 2f, size.height / 2f)
            val radio = size.minDimension / 2f * 0.92f
            val radioGlobo = size.minDimension / 2f * 0.58f
            // Color instantáneo según el semicírculo que toca la punta:
            // mitad superior verde, mitad inferior roja, sin transición.
            val rad = Math.toRadians(angulo.toDouble())
            val enVerde = sin(rad) < 0.0
            val color = if (enVerde) VerdeRadar else RojoRadar

            // Continentes/globo teñidos del color tocado.
            drawCircle(color.copy(alpha = 0.13f), radioGlobo, centro)

            // Estela difuminada detrás de la línea delantera.
            for (k in 1..28) {
                val a = Math.toRadians((angulo - k * 2f).toDouble())
                val alfa = 0.30f * (1f - k / 28f)
                drawLine(
                    color.copy(alpha = alfa), centro,
                    Offset(
                        centro.x + (radio * cos(a)).toFloat(),
                        centro.y + (radio * sin(a)).toFloat()
                    ),
                    strokeWidth = size.minDimension * 0.035f
                )
            }
            // Línea vertical delantera del radar.
            drawLine(
                color, centro,
                Offset(
                    centro.x + (radio * cos(rad)).toFloat(),
                    centro.y + (radio * sin(rad)).toFloat()
                ),
                strokeWidth = size.minDimension * 0.045f
            )
            drawCircle(color, size.minDimension * 0.035f, centro)

            // Partículas en los semicírculos estáticos, cada una de su
            // color, avanzando con el mismo reloj del radar.
            val radioArco = size.minDimension / 2f * 0.74f
            for (i in 0 until 14) {
                val baseVerde = 180f + (i * 37f + angulo * 0.6f) % 180f
                val aV = Math.toRadians(baseVerde.toDouble())
                drawCircle(
                    VerdeRadar.copy(alpha = 0.85f),
                    size.minDimension * 0.018f,
                    Offset(
                        centro.x + (radioArco * cos(aV)).toFloat(),
                        centro.y + (radioArco * sin(aV)).toFloat()
                    )
                )
                val baseRoja = (i * 41f + angulo * 0.6f) % 180f
                val aR = Math.toRadians(baseRoja.toDouble())
                drawCircle(
                    RojoRadar.copy(alpha = 0.85f),
                    size.minDimension * 0.018f,
                    Offset(
                        centro.x + (radioArco * cos(aR)).toFloat(),
                        centro.y + (radioArco * sin(aR)).toFloat()
                    )
                )
            }
            // Relieve 1000: anillos cristal/metal con glow acumulado.
            for ((factor, alfa, grosor) in listOf(
                Triple(0.99f, 0.35f, 0.05f), Triple(0.94f, 0.55f, 0.03f),
                Triple(0.86f, 0.30f, 0.02f), Triple(0.66f, 0.25f, 0.018f)
            )) {
                drawCircle(
                    color.copy(alpha = alfa), radio * factor, centro,
                    style = Stroke(size.minDimension * grosor)
                )
            }
            // Reflejo diagonal de cristal sobre el globo.
            drawLine(
                MotorDiseno.blanco.copy(alpha = 0.35f),
                Offset(centro.x - radioGlobo * 0.55f, centro.y - radioGlobo * 0.8f),
                Offset(centro.x - radioGlobo * 0.15f, centro.y + radioGlobo * 0.75f),
                strokeWidth = size.minDimension * 0.035f
            )
            // Marco OMEGA 1000: hexágono luminoso multicapa y ticks HUD.
            val rHex = size.minDimension / 2f * 0.98f
            for (capa in 0..2) {
             val rCapa = rHex * (1f - capa * 0.07f)
             val colorCapa = when (capa) {
                 0 -> MotorDiseno.cian.copy(alpha = 0.35f)
                 1 -> MotorDiseno.cian.copy(alpha = 0.9f)
                 else -> MotorDiseno.verde.copy(alpha = 0.75f)
             }
             for (i in 0 until 6) {
                val a1 = Math.toRadians((60.0 * i - 90.0))
                val a2 = Math.toRadians((60.0 * (i + 1) - 90.0))
                drawLine(colorCapa,
                    Offset(centro.x + (rCapa * cos(a1)).toFloat(), centro.y + (rCapa * sin(a1)).toFloat()),
                    Offset(centro.x + (rCapa * cos(a2)).toFloat(), centro.y + (rCapa * sin(a2)).toFloat()),
                    strokeWidth = size.minDimension * (0.034f - capa * 0.008f))
             }
            }
            // Anillo tenue de contorno para cerrar el símbolo.
            drawArc(
                color.copy(alpha = 0.35f), angulo - 55f, 55f, false,
                topLeft = Offset(centro.x - radio, centro.y - radio),
                size = Size(radio * 2, radio * 2),
                style = Stroke(size.minDimension * 0.02f)
            )
        }
    }
}
