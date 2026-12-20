package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

// Fase 44: acabado realista metalico como la imagen 001 cobre.
// Queja Dujani fase43: contornos planos, superficie plana, botones
// planos, sin relieve; fondo debe ser negro y hebillas/contornos
// realistas, velocimetro realista.
// Motores en ruta de render: textura exacta recortada de 001
// (textura_metal44, zona vacia del panel, nunca la captura),
// AGSL FondoShaderOmega, Haze 1.7.0 en paneles cristal anteriores
// y relieve multicapa Canvas (bisel, hebilla, tornillo, especular).

val Negro44 = Color(0xFF050403)
val Metal44 = Color(0xFF1B1918)      // medido panel 001
val CobreClaro44 = Color(0xFFEFA268) // medido borde/icono 001
val Boton44 = Color(0xFFFD8B29)      // medido boton Ver radar 001

/** Fase 45: textura metal exacta de la imagen de ESTA pantalla
 *  (001-048 subidas por Dujani), oscurecida sobre negro. */
@Composable
fun BoxScope.TexturaMetal44(alpha: Float = .62f) {
    val piel = LocalPiel45.current
    Image(painterResource(textura45(piel.numero)), null,
        Modifier.matchParentSize(), contentScale = ContentScale.Crop, alpha = alpha)
    Canvas(Modifier.matchParentSize()) {
        // Velo negro: el interior de la imagen es casi negro.
        drawRect(Color.Black.copy(alpha = .45f))
        // Luz superior calida y sombra inferior: volumen de placa.
        drawRect(Brush.verticalGradient(listOf(
            Color(0xFFFFB35C).copy(alpha = .16f), Color.Transparent,
            Color.Transparent, Color.Black.copy(alpha = .55f))))
        // Brillo diagonal de metal pulido.
        drawRect(Brush.linearGradient(listOf(
            Color.Transparent, Color(0xFFFFD9A0).copy(alpha = .07f),
            Color.Transparent),
            start = Offset(0f, 0f), end = Offset(size.width, size.height)))
    }
}

/** Hebillas de esquina + tornillos realistas + doble bisel interior. */
@Composable
fun BoxScope.MarcoMetal44(forma: FormaOctogonal42 = forma42) {
    Canvas(Modifier.matchParentSize()) {
        val w = size.width; val h = size.height
        // Bisel interior: linea clara arriba/izquierda, oscura abajo.
        val inset = 7f
        drawRect(CobreClaro44.copy(alpha = .35f), Offset(inset, inset),
            Size(w - inset * 2, h - inset * 2), style = Stroke(1.6f))
        drawLine(Color(0xFFFFE2B8).copy(alpha = .8f),
            Offset(18f, 2.5f), Offset(w - 18f, 2.5f), 3f)
        drawLine(Color.Black.copy(alpha = .85f),
            Offset(18f, h - 2.5f), Offset(w - 18f, h - 2.5f), 4f)
        drawLine(Color(0xFFFFE2B8).copy(alpha = .35f),
            Offset(2.5f, 18f), Offset(2.5f, h - 18f), 2.5f)
        // Hebillas en L en cada esquina con tornillo.
        val L = minOf(46f, w * .16f, h * .3f)
        listOf(Offset(0f, 0f) to Offset(1f, 1f), Offset(w, 0f) to Offset(-1f, 1f),
               Offset(0f, h) to Offset(1f, -1f), Offset(w, h) to Offset(-1f, -1f)
        ).forEach { (esquina, dir) ->
            val p = Path().apply {
                moveTo(esquina.x + dir.x * 3f, esquina.y + dir.y * L)
                lineTo(esquina.x + dir.x * 3f, esquina.y + dir.y * 3f)
                lineTo(esquina.x + dir.x * L, esquina.y + dir.y * 3f)
            }
            drawPath(p, Brush.linearGradient(listOf(
                Color(0xFFFFC65C), Color(0xFF8A4A12))),
                style = Stroke(5f))
            drawPath(p, Color(0xFFFFE2B8).copy(alpha = .55f), style = Stroke(1.6f))
            tornillo44(Offset(esquina.x + dir.x * 15f, esquina.y + dir.y * 15f), 7.5f)
        }
    }
}

/** Tornillo metalico: cupula radial, ranura y brillo puntual. */
fun androidx.compose.ui.graphics.drawscope.DrawScope.tornillo44(c: Offset, r: Float) {
    drawCircle(Brush.radialGradient(listOf(
        Color(0xFFFFD9A0), Color(0xFFB96A24), Color(0xFF3A1E08)),
        center = Offset(c.x - r * .35f, c.y - r * .35f), radius = r * 1.6f), r, c)
    drawCircle(Color(0xFF2A1604).copy(alpha = .8f), r, c, style = Stroke(1.4f))
    drawLine(Color(0xFF2A1604), Offset(c.x - r * .62f, c.y + r * .2f),
        Offset(c.x + r * .62f, c.y - r * .2f), r * .34f)
    drawCircle(Color.White.copy(alpha = .75f), r * .22f,
        Offset(c.x - r * .38f, c.y - r * .42f))
}
