package com.dujani.cryptoalert.diseno

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

// Fase 47: materiales industriales compartidos. Luz unica desde
// arriba: bisel claro superior, sombra inferior, sin glow neon,
// sin glassmorphism dominante y sin texturas ruidosas sobre datos.

/** Fondo negro mate con acero cepillado extremadamente sutil. */
@Composable
fun FondoIndustrial47(modifier: Modifier = Modifier) {
    // Fase 79: marco interior al Color de contornos global.
    val contorno79 = Color(LocalTema48.current.colorContorno)
    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(
        IndustrialRetrofuturistaCore.fondoSecundario, IndustrialRetrofuturistaCore.fondo, IndustrialRetrofuturistaCore.fondo)))) {
        Canvas(Modifier.fillMaxSize()) {
            // Microestrias horizontales de metal cepillado.
            var y = 0f; var i = 0
            while (y < size.height) {
                drawLine(Color.White.copy(alpha = if (i % 4 == 0) .028f else .012f),
                    Offset(0f, y), Offset(size.width, y), 1f)
                y += 5f; i++
            }
            // Iluminacion tecnica superior, contenida.
            drawRect(Brush.verticalGradient(listOf(
                IndustrialRetrofuturistaCore.biselIluminado.copy(alpha = .14f),
                Color.Transparent, Color.Black.copy(alpha = .35f))))
            // Marco mecanizado interior de la consola.
            val m = 10f
            drawRect(contorno79.copy(alpha = .55f),
                Offset(m, m), Size(size.width - m * 2, size.height - m * 2),
                style = Stroke(1.6f))
            drawRect(Color.Black.copy(alpha = .6f),
                Offset(m + 4f, m + 4f),
                Size(size.width - (m + 4f) * 2, size.height - (m + 4f) * 2),
                style = Stroke(1.2f))
            listOf(Offset(26f, 26f), Offset(size.width - 26f, 26f),
                Offset(26f, size.height - 26f),
                Offset(size.width - 26f, size.height - 26f)
            ).forEach { tornillo47(it, 8f) }
        }
    }
}

/** Superficie de panel: grafito con cepillado y volumen fisico. */
@Composable
fun BoxScope.TexturaAcero47(alpha: Float = .5f) {
    Canvas(Modifier.matchParentSize()) {
        drawRect(Brush.verticalGradient(listOf(
            IndustrialRetrofuturistaCore.metalOscuro.copy(alpha = .55f * alpha + .25f),
            IndustrialRetrofuturistaCore.superficieElevada.copy(alpha = .65f),
            IndustrialRetrofuturistaCore.fondoSecundario.copy(alpha = .8f))))
        var y = 2f; var i = 0
        while (y < size.height) {
            drawLine(Color.White.copy(alpha = (if (i % 5 == 0) .045f else .018f) * alpha),
                Offset(0f, y), Offset(size.width, y), 1f)
            y += 4f; i++
        }
        // Luz superior y sombra inferior: una sola direccion de luz.
        drawRect(Brush.verticalGradient(listOf(
            Color.White.copy(alpha = .07f), Color.Transparent,
            Color.Transparent, Color.Black.copy(alpha = .45f))))
    }
}

/** Doble marco mecanizado, hebillas de esquina y tornillos de acero. */
@Composable
fun BoxScope.MarcoMecanizado47(forma: FormaOctogonal42 = forma42) {
    // Fase 79: el marco interior tambien sigue el Color de
    // contornos global (antes azul/gris fijo: por eso muchos
    // contornos no cambiaban, p. ej. Acerca de).
    val contorno79 = Color(LocalTema48.current.colorContorno)
    Canvas(Modifier.matchParentSize()) {
        val w = size.width; val h = size.height; val inset = 7f
        drawRect(contorno79.copy(alpha = .65f),
            Offset(inset, inset), Size(w - inset * 2, h - inset * 2),
            style = Stroke(1.4f))
        drawLine(contorno79.copy(alpha = .9f),
            Offset(18f, 2.5f), Offset(w - 18f, 2.5f), 2.6f)
        drawLine(Color.Black.copy(alpha = .9f),
            Offset(18f, h - 2.5f), Offset(w - 18f, h - 2.5f), 3.6f)
        drawLine(contorno79.copy(alpha = .4f),
            Offset(2.5f, 18f), Offset(2.5f, h - 18f), 2.2f)
        drawLine(Color.Black.copy(alpha = .55f),
            Offset(w - 2.5f, 18f), Offset(w - 2.5f, h - 18f), 2.2f)
        val l = minOf(42f, w * .15f, h * .3f)
        listOf(Offset(0f, 0f) to Offset(1f, 1f),
            Offset(w, 0f) to Offset(-1f, 1f),
            Offset(0f, h) to Offset(1f, -1f),
            Offset(w, h) to Offset(-1f, -1f)).forEach { (esquina, dir) ->
            val p = Path().apply {
                moveTo(esquina.x + dir.x * 3f, esquina.y + dir.y * l)
                lineTo(esquina.x + dir.x * 3f, esquina.y + dir.y * 3f)
                lineTo(esquina.x + dir.x * l, esquina.y + dir.y * 3f)
            }
            drawPath(p, Brush.linearGradient(listOf(
                contorno79, contorno79.copy(alpha = .55f))),
                style = Stroke(4.4f))
            drawPath(p, Color.White.copy(alpha = .28f), style = Stroke(1.2f))
            tornillo47(Offset(esquina.x + dir.x * 15f,
                esquina.y + dir.y * 15f), 7f)
        }
    }
}

/** Tornillo de acero pavonado: cupula, ranura y brillo puntual. */
fun DrawScope.tornillo47(c: Offset, r: Float) {
    drawCircle(Brush.radialGradient(listOf(
        IndustrialRetrofuturistaCore.biselIluminado, IndustrialRetrofuturistaCore.metalOscuro,
        IndustrialRetrofuturistaCore.fondo),
        center = Offset(c.x - r * .35f, c.y - r * .35f),
        radius = r * 1.6f), r, c)
    drawCircle(Color.Black.copy(alpha = .8f), r, c, style = Stroke(1.3f))
    drawLine(Color.Black.copy(alpha = .85f),
        Offset(c.x - r * .62f, c.y + r * .2f),
        Offset(c.x + r * .62f, c.y - r * .2f), r * .32f)
    drawCircle(Color.White.copy(alpha = .65f), r * .2f,
        Offset(c.x - r * .38f, c.y - r * .42f))
}

/** Placa industrial reutilizable con la misma firma visual. */
@Composable
fun Placa47(modifier: Modifier = Modifier,
            contenido: @Composable BoxScope.() -> Unit) {
    Box(modifier.shadow(IndustrialRetrofuturistaCore.elevacionPanel, forma42,
            spotColor = Color.Black.copy(alpha = .8f))
        .clip(forma42)
        .background(Brush.verticalGradient(listOf(
            IndustrialRetrofuturistaCore.metalOscuro, IndustrialRetrofuturistaCore.superficieElevada,
            IndustrialRetrofuturistaCore.fondoSecundario)))
        .border(IndustrialRetrofuturistaCore.bordePanel, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42)) { // Fase 61: solo contorno naranja
        TexturaAcero47()
        MarcoMecanizado47()
        // Fase 68: ALTURA DE CONTORNOS tambien en Placa47.
        Box(Modifier.rellenoContorno69(4f)) { contenido() }
    }
}
