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

val Cobre41 = Color(0xFFE88434)
val Ambar41 = Color(0xFFF5A623)

/** Fondo cobre industrial fase 45: textura y emblema exactos de
 *  la imagen de esta pantalla + resplandor ambar, brasas y remaches. */
@Composable
fun FondoCobre41(modifier: Modifier = Modifier) {
    val piel = LocalPiel45.current
    val transicion = rememberInfiniteTransition(label = "cobre41")
    val fase by transicion.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
        label = "brasas41"
    )
    Box(modifier.fillMaxSize().background(Color(0xFF050403))) {
        Image(
            painterResource(textura45(piel.numero)), null,
            Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alpha = 0.42f
        )
        Emblema45(.22f)
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                Brush.radialGradient(listOf(Ambar41.copy(alpha = .22f), Color.Transparent)),
                radius = size.width * .8f, center = Offset(size.width * .5f, -size.height * .05f)
            )
            drawCircle(
                Brush.radialGradient(listOf(Cobre41.copy(alpha = .12f), Color.Transparent)),
                radius = size.width * .7f, center = Offset(size.width * .5f, size.height * .9f)
            )
            // Brasas subiendo.
            for (i in 0 until 55) {
                val x = ((i * 149) % 100) / 100f * size.width
                val y = (1f - (((i * 71) % 100) / 100f + fase * .08f) % 1f) * size.height
                drawCircle(
                    if (i % 3 == 0) Ambar41.copy(alpha = .85f) else Cobre41.copy(alpha = .7f),
                    radius = 1.4f + (i % 4), center = Offset(x, y)
                )
            }
            // Remaches industriales en esquinas.
            val m = 26f
            listOf(
                Offset(m, m), Offset(size.width - m, m),
                Offset(m, size.height - m), Offset(size.width - m, size.height - m)
            ).forEach { c ->
                drawCircle(Color(0xFF3A2A1E), 9f, c)
                drawCircle(Cobre41.copy(alpha = .8f), 4.5f, c)
            }
        }
    }
}
