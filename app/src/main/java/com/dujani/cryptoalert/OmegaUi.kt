package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource

// Fase 14 OMEGA 300: interfaz reconstruida desde cero según
// Crypto_Alert_AI_OMEGA_300.zip (styles/ultra-futurista.css, cascada
// final OMEGA-300). Sin excepción de diseño: fondo espacial con
// retícula técnica y scanlines, paneles multicapa biselados con
// esquinas cortadas, marcos luminosos, navegación de consola y
// microdetalles HUD en todas las pantallas. Datos reales intactos.

/** Corte de esquina del panel OMEGA según ancho: nunca deforma. */
fun corteBisel(anchoDp: Float, corteDp: Float = 13f): Float =
    corteDp.coerceAtMost(anchoDp / 4f).coerceAtLeast(0f)

/** clip-path del CSS: esquinas superior-derecha e inferior-izquierda cortadas. */
fun formaBiselada(corte: Dp): Shape = GenericShape { size, _ ->
    // Corte proporcional (≈13 dp en pantalla de 360 dp), sin Density.
    val c = (size.width * corte.value / 360f)
        .coerceAtMost(size.minDimension / 3f)
    moveTo(0f, 0f)
    lineTo(size.width - c, 0f)
    lineTo(size.width, c)
    lineTo(size.width, size.height)
    lineTo(c, size.height)
    lineTo(0f, size.height - c)
    close()
}

/** Fondo OMEGA: gradiente espacial, resplandores, retícula 36 y scanlines. */
@Composable
fun FondoOmega(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().hazeSource(estadoHazeOmega).background(MotorDiseno.fondo)) {
        // Fase 38: textura exacta recortada de la zona vacia con
        // resplandor de fase01-inicio (metodo FreeLLMAPI), solo
        // textura de fondo, nunca la captura de la pantalla.
        Image(
            painterResource(R.drawable.textura_fondo38), null,
            Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alpha = 0.55f
        )
        Canvas(Modifier.fillMaxSize()) {
            // Resplandores ambientales (ambient-a/b del CSS)
            drawRect(
                Brush.radialGradient(
                    listOf(MotorDiseno.cian.copy(alpha = 0.30f), Color.Transparent),
                    center = Offset(size.width * 0.85f, -size.height * 0.12f),
                    radius = size.width * 0.95f
                )
            )
            drawRect(
                Brush.radialGradient(
                    listOf(MotorDiseno.verde.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 1.05f),
                    radius = size.width * 0.8f
                )
            )
            drawRect(
                Brush.radialGradient(
                    listOf(MotorDiseno.violeta.copy(alpha = 0.07f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.45f),
                    radius = size.width * 0.9f
                )
            )
            // Retícula técnica de instrumentación (36 dp)
            val paso = 36.dp.toPx()
            val linea = MotorDiseno.cian.copy(alpha = 0.055f)
            var x = paso
            while (x < size.width) {
                drawLine(linea, Offset(x, 0f), Offset(x, size.height), 1f)
                x += paso
            }
            var y = paso
            while (y < size.height) {
                drawLine(linea, Offset(0f, y), Offset(size.width, y), 1f)
                y += paso
            }
            // Diagonal sutil de la retícula OMEGA
            val diag = MotorDiseno.cian.copy(alpha = 0.03f)
            var d = -size.height
            while (d < size.width) {
                drawLine(diag, Offset(d, size.height), Offset(d + size.height, 0f), 1f)
                d += paso * 3
            }
            // Hexágonos grandes multicapa con glow (profundidad 1000%).
            fun hexFondo(centro: Offset, radio: Float, color: Color, grosor: Float) {
                val ruta = androidx.compose.ui.graphics.Path()
                for (i in 0..5) {
                    val a = Math.PI / 3 * i - Math.PI / 2
                    val px = centro.x + (kotlin.math.cos(a) * radio).toFloat()
                    val py = centro.y + (kotlin.math.sin(a) * radio).toFloat()
                    if (i == 0) ruta.moveTo(px, py) else ruta.lineTo(px, py)
                }
                ruta.close()
                drawPath(ruta, color, style = androidx.compose.ui.graphics.drawscope.Stroke(grosor))
            }
            hexFondo(Offset(size.width * 0.97f, size.height * 0.14f), size.width * 0.36f, MotorDiseno.cian.copy(alpha = 0.22f), 3f)
            hexFondo(Offset(size.width * 0.97f, size.height * 0.14f), size.width * 0.27f, MotorDiseno.verde.copy(alpha = 0.16f), 2.4f)
            hexFondo(Offset(size.width * 0.97f, size.height * 0.14f), size.width * 0.18f, MotorDiseno.violeta.copy(alpha = 0.14f), 2f)
            hexFondo(Offset(size.width * 0.01f, size.height * 0.82f), size.width * 0.32f, MotorDiseno.cian.copy(alpha = 0.15f), 2.6f)
            hexFondo(Offset(size.width * 0.01f, size.height * 0.82f), size.width * 0.22f, MotorDiseno.verde.copy(alpha = 0.11f), 2f)
            // Particulas de profundidad y suelo en perspectiva.
            var px = 14f
            var fila = 0
            while (px < size.width) {
                var py = 18f + (fila % 5) * 9f
                while (py < size.height) {
                    drawCircle(MotorDiseno.cian.copy(alpha = 0.16f), 1.6f, Offset(px, py))
                    py += 74f
                }
                px += 46f; fila++
            }
            for (i in 0..8) {
                val y0 = size.height * (0.72f + i * 0.035f)
                drawLine(MotorDiseno.cian.copy(alpha = 0.10f), Offset(0f, y0), Offset(size.width, y0), 1.2f)
            }
            // Scanlines
            val scan = MotorDiseno.cianSuave.copy(alpha = 0.035f)
            var sy = 0f
            while (sy < size.height) {
                drawLine(scan, Offset(0f, sy), Offset(size.width, sy), 1f)
                sy += 5.dp.toPx()
            }
        }
    }
}

/** Panel OMEGA: bisel metálico, esquina cortada, línea luminosa superior. */
@Composable
fun PanelOmega(
    modifier: Modifier = Modifier,
    acento: Color = MotorDiseno.cian,
    alTocar: (() -> Unit)? = null,
    contenido: @Composable () -> Unit
) {
    val forma = formaBiselada(MotorDiseno.cortePanel)
    var m = modifier.fillMaxWidth()
        .hazeEffect(estadoHazeOmega) {
            blurRadius = 18.dp
            noiseFactor = 0.08f
            backgroundColor = MotorDiseno.tarjeta
            tints = listOf(HazeTint(acento.copy(alpha = 0.16f)))
        }
        .relieve1000(acento, forma, elevacion = 26)
        .clip(forma)
        .border(1.4.dp, Brush.linearGradient(listOf(acento, MotorDiseno.verde.copy(alpha=0.7f), acento.copy(alpha=0.4f))), forma)
    if (alTocar != null) m = m.clickable { alTocar() }
    Box(m) {
        FondoShaderOmega(forma, acento)
        CapasRelieve1000(acento)
        // Línea luminosa superior (panel:before) y marca inferior
        Box(
            Modifier.align(Alignment.TopEnd).padding(end = 16.dp)
                .width(52.dp).height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, acento, Color.Transparent)
                    )
                )
        )
        Box(
            Modifier.align(Alignment.BottomStart).padding(start = 16.dp)
                .width(72.dp).height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(acento.copy(alpha = 0.85f), Color.Transparent)
                    )
                )
        )
        Column(Modifier.padding(13.dp)) { contenido() }
    }
}

/** Título OMEGA con degradado blanco→cian→verde y eyebrow HUD. */
@Composable
fun TituloOmega(titulo: String, subtitulo: String = "") {
    Column {
        Spacer(Modifier.height(3.dp))
        Text(
            titulo.uppercase(),
            style = TextStyle(
                brush = Brush.linearGradient(
                    listOf(
                        MotorDiseno.blanco, MotorDiseno.cianSuave,
                        MotorDiseno.cian, MotorDiseno.verde
                    )
                ),
                fontWeight = FontWeight.ExtraBold, fontSize = 25.sp,
                letterSpacing = 1.sp
            ),
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Box(
            Modifier.width(84.dp).height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(MotorDiseno.cian, MotorDiseno.verde, Color.Transparent)
                    )
                )
        )
        if (subtitulo.isNotEmpty()) {
            Spacer(Modifier.height(5.dp))
            Text(
                subtitulo.uppercase(), color = MotorDiseno.textoSuave,
                fontWeight = FontWeight.Medium, fontSize = 12.sp,
                letterSpacing = 0.6.sp, maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Chip HUD biselado con punto de estado luminoso. */
@Composable
fun ChipOmega(texto: String, color: Color = MotorDiseno.cian) {
    val forma = formaBiselada(7.dp)
    Row(
        Modifier.height(28.dp).relieve1000(color, forma, elevacion=14).clip(forma)
            .background(
                Brush.linearGradient(
                    listOf(color.copy(alpha = 0.20f), MotorDiseno.tarjeta2)
                )
            )
            .border(1.dp, color.copy(alpha = 0.65f), forma)
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(7.dp)
                .shadow(5.dp, forma, spotColor = color)
                .background(color)
        )
        Spacer(Modifier.width(7.dp))
        Text(
            texto, color = color, fontSize = 11.sp,
            fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp,
            maxLines = 1
        )
    }
}

/** Fondo de selección de navegación de consola: bisel + barra cian. */
@Composable
fun FondoSeleccionOmega(color: Color = MotorDiseno.cian) {
    val forma = formaBiselada(10.dp)
    Box(
        Modifier.fillMaxSize().padding(horizontal = 3.dp, vertical = 2.dp)
            .relieve1000(color, forma, elevacion=18)
            .shadow(12.dp, forma, spotColor = color)
            .clip(forma)
            .background(
                Brush.linearGradient(
                    listOf(
                        color.copy(alpha = 0.30f),
                        MotorDiseno.superficie3,
                        MotorDiseno.tarjeta
                    )
                )
            )
            .border(1.dp, color.copy(alpha = 0.85f), forma)
    ) {
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, color, MotorDiseno.verde, Color.Transparent)
                    )
                )
        )
        Box(
            Modifier.align(Alignment.TopEnd).padding(5.dp).size(5.dp)
                .shadow(5.dp, forma, spotColor = MotorDiseno.verde)
                .background(MotorDiseno.verde)
        )
    }
}
