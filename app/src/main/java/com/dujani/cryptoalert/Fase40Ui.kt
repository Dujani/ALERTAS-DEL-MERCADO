package com.dujani.cryptoalert

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import kotlin.math.cos
import kotlin.math.sin

val Cian200 = Color(0xFF22C8EE)
val Verde200 = Color(0xFF22F05E)

/** Fondo 200%: textura exacta recortada de 001 + resplandores +
 *  particulas y barrido animados, como las imagenes 001-048. */
@Composable
fun Fondo200(modifier: Modifier = Modifier) {
    val transicion = rememberInfiniteTransition(label = "fondo200")
    val fase by transicion.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "barrido200"
    )
    Box(modifier.fillMaxSize().background(Color(0xFF000617))) {
        Image(
            painterResource(R.drawable.textura200_fase40), null,
            Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alpha = 0.55f
        )
        Canvas(Modifier.fillMaxSize()) {
            // Resplandores cian/verde de las imagenes 200%.
            drawCircle(
                Brush.radialGradient(listOf(Cian200.copy(alpha = .20f), Color.Transparent)),
                radius = size.width * .75f, center = Offset(size.width * .5f, size.height * .18f)
            )
            drawCircle(
                Brush.radialGradient(listOf(Verde200.copy(alpha = .14f), Color.Transparent)),
                radius = size.width * .65f, center = Offset(size.width * .5f, size.height * .82f)
            )
            // Particulas luminosas animadas.
            for (i in 0 until 70) {
                val x = ((i * 137) % 100) / 100f * size.width
                val y = (((i * 89) % 100) / 100f + fase * .06f) % 1f * size.height
                drawCircle(
                    if (i % 3 == 0) Verde200.copy(alpha = .8f) else Cian200.copy(alpha = .7f),
                    radius = 1.6f + (i % 4), center = Offset(x, y)
                )
            }
            // Barrido radar girando.
            val cx = size.width / 2; val cy = size.height * .30f
            val ang = fase * 2f * Math.PI.toFloat()
            drawLine(
                Verde200.copy(alpha = .35f), Offset(cx, cy),
                Offset(cx + cos(ang) * size.width * .42f, cy + sin(ang) * size.width * .42f), 3f
            )
        }
    }
}
