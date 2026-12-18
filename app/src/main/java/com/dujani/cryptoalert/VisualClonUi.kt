package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Pasada de fidelidad visual (queja de Dujani 2026-12-17 14:49 CST):
// la app se veía plana frente a las referencias. Este archivo clona en
// código, sin captura como fondo, la profundidad de las imágenes:
// fondo con hexágonos luminosos y resplandor ambiental, tarjetas cristal
// con gradiente/borde neón/glow/sombra en capas, encabezados grandes,
// iconos detallados en hexágono, chips con relieve, navegación con
// selección hexagonal luminosa y anillos de puntuación.

/** Gradiente cristal de tarjeta, medido de la paleta de CLONACION-DISENO. */
fun gradienteCristal(): Brush = Brush.linearGradient(
    listOf(
        MotorDiseno.cristalClaro, MotorDiseno.tarjeta,
        MotorDiseno.cristalOscuro, MotorDiseno.tarjeta2
    )
)

fun gradienteBordeNeon(): Brush = Brush.linearGradient(
    listOf(
        Cian.copy(alpha = 0.95f), MotorDiseno.bordeNeonMedio,
        Verde.copy(alpha = 0.75f), MotorDiseno.borde,
        Cian.copy(alpha = 0.55f)
    )
)

/** Sombra en capas + glow cian/verde como en las referencias. */
fun Modifier.glowCristal(radio: Int = 18): Modifier = this
    .shadow(
        elevation = 14.dp, shape = RoundedCornerShape(radio.dp),
        ambientColor = Cian.copy(alpha = 0.55f),
        spotColor = Verde.copy(alpha = 0.45f)
    )
    .shadow(
        elevation = 4.dp, shape = RoundedCornerShape(radio.dp),
        ambientColor = MotorDiseno.negro, spotColor = Cian.copy(alpha = 0.35f)
    )

/** Fondo profundo: degradado, resplandores, hexágonos grandes y rejilla. */
@Composable
fun FondoProfundoClon(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        // .screen del ejemplo: radial cian abajo, azul arriba-derecha,
        // lineal #07101E -> #050A14 60% -> #040812.
        drawRect(
            Brush.verticalGradient(
                listOf(MotorDiseno.fondoAlto, MotorDiseno.fondo, MotorDiseno.cristalProfundo)
            )
        )
        drawCircle(
            Brush.radialGradient(
                listOf(Cian.copy(alpha = 0.10f), MotorDiseno.transparente),
                center = Offset(size.width * 0.5f, size.height),
                radius = size.width * 1.2f
            ),
            radius = size.width * 1.2f,
            center = Offset(size.width * 0.5f, size.height)
        )
        // Resplandor ambiental cian arriba-derecha y verde abajo-izquierda.
        drawCircle(
            Brush.radialGradient(
                listOf(Cian.copy(alpha = 0.22f), MotorDiseno.transparente),
                center = Offset(size.width * 0.88f, size.height * 0.04f),
                radius = size.width * 0.85f
            ),
            radius = size.width * 0.85f,
            center = Offset(size.width * 0.88f, size.height * 0.04f)
        )
        drawCircle(
            Brush.radialGradient(
                listOf(Verde.copy(alpha = 0.16f), MotorDiseno.transparente),
                center = Offset(size.width * 0.05f, size.height * 0.96f),
                radius = size.width * 0.9f
            ),
            radius = size.width * 0.9f,
            center = Offset(size.width * 0.05f, size.height * 0.96f)
        )
        drawCircle(
            Brush.radialGradient(
                listOf(MotorDiseno.azulResplandor.copy(alpha = 0.18f), MotorDiseno.transparente),
                center = Offset(size.width * 0.15f, size.height * 0.35f),
                radius = size.width * 0.65f
            ),
            radius = size.width * 0.65f,
            center = Offset(size.width * 0.15f, size.height * 0.35f)
        )
        // Hexágonos grandes luminosos de las esquinas, como la referencia.
        fun hexagono(centro: Offset, r: Float, color: Color, grosor: Float) {
            val hex = Path()
            for (i in 0..5) {
                val ang = PI / 3 * i - PI / 2
                val px = centro.x + (cos(ang) * r).toFloat()
                val py = centro.y + (sin(ang) * r).toFloat()
                if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
            }
            hex.close()
            drawPath(hex, color, style = Stroke(grosor))
        }
        hexagono(
            Offset(size.width * 0.96f, size.height * 0.16f),
            size.width * 0.34f, Cian.copy(alpha = 0.20f), 2.5f
        )
        hexagono(
            Offset(size.width * 0.96f, size.height * 0.16f),
            size.width * 0.25f, Verde.copy(alpha = 0.14f), 2f
        )
        hexagono(
            Offset(size.width * 0.02f, size.height * 0.78f),
            size.width * 0.30f, Cian.copy(alpha = 0.13f), 2f
        )
        hexagono(
            Offset(size.width * 0.10f, size.height * 0.05f),
            size.width * 0.18f, Verde.copy(alpha = 0.10f), 1.8f
        )
        // Rejilla hexagonal tenue.
        val r = 44f
        val alto = r * 1.5f
        val ancho = r * 1.732f
        var fila = 0
        var y = -r
        while (y < size.height + r) {
            var x = if (fila % 2 == 0) -r else -r + ancho / 2
            while (x < size.width + r) {
                hexagono(Offset(x, y), r, Cian.copy(alpha = 0.05f), 1f)
                x += ancho
            }
            y += alto
            fila++
        }
        // Puntos de circuito.
        var semilla = 17
        repeat(46) {
            semilla = (semilla * 1103515245 + 12345) and 0x7fffffff
            val px = (semilla % 1000) / 1000f * size.width
            semilla = (semilla * 1103515245 + 12345) and 0x7fffffff
            val py = (semilla % 1000) / 1000f * size.height
            drawCircle(
                if (it % 3 == 0) Verde.copy(alpha = 0.35f)
                else Cian.copy(alpha = 0.28f),
                radius = 2.2f, center = Offset(px, py)
            )
        }
    }
}

/** Icono detallado dentro de hexágono luminoso, como la referencia. */
@Composable
fun IconoHexagonoDetalle(
    icono: ImageVector,
    color: Color = Cian,
    tamano: Int = 54
) {
    Box(Modifier.size(tamano.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val centro = Offset(size.width / 2, size.height / 2)
            // Glow exterior.
            drawCircle(
                Brush.radialGradient(
                    listOf(color.copy(alpha = 0.35f), MotorDiseno.transparente),
                    center = centro, radius = size.minDimension / 2
                ),
                radius = size.minDimension / 2, center = centro
            )
            fun hex(r: Float): Path {
                val p = Path()
                for (i in 0..5) {
                    val ang = PI / 3 * i - PI / 2
                    val px = centro.x + (cos(ang) * r).toFloat()
                    val py = centro.y + (sin(ang) * r).toFloat()
                    if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
                }
                p.close()
                return p
            }
            val r = size.minDimension / 2 - 3f
            drawPath(
                hex(r),
                Brush.linearGradient(
                    listOf(MotorDiseno.cristalMedio, MotorDiseno.cristalOscuro)
                )
            )
            drawPath(hex(r), color.copy(alpha = 0.35f), style = Stroke(7f))
            drawPath(
                hex(r),
                Brush.linearGradient(listOf(Cian, Verde, color)),
                style = Stroke(2.6f)
            )
            drawPath(hex(r * 0.78f), color.copy(alpha = 0.28f), style = Stroke(1.4f))
        }
        Icon(
            icono, null, tint = color,
            modifier = Modifier.size((tamano * 0.46f).dp)
        )
    }
}

/** Logo hexágono con velas, cabecera de la referencia. */
@Composable
fun LogoHexagonoVelas(tamano: Int = 50) {
    IconoHexagonoDetalle(Icons.Filled.CandlestickChart, Cian, tamano)
}

/**
 * Encabezado grande de pantalla clonado: etiqueta de fase en píldora,
 * título enorme en dos tonos, subtítulo y chip de estado, con hexágono
 * luminoso a la derecha.
 */
@Composable
fun EncabezadoReferencia(
    etiquetaFase: String,
    tituloA: String,
    tituloB: String,
    subtitulo: String,
    chip: String? = null,
    chipColor: Color = Verde,
    icono: ImageVector? = null,
    tituloEnLinea: Boolean = false
) {
    // Fase 11: en la referencia el título va directo sobre el fondo,
    // sin tarjeta que lo encierre; hexágono luminoso a la derecha.
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val centro = Offset(size.width * 0.90f, size.height * 0.42f)
            for (i in 1..2) {
                drawCircle(
                    Cian.copy(alpha = 0.13f), radius = size.height * 0.20f * i,
                    center = centro, style = Stroke(1.6f)
                )
            }
            val hex = Path()
            val r = size.height * 0.40f
            for (i in 0..5) {
                val ang = PI / 3 * i - PI / 2
                val px = centro.x + (cos(ang) * r).toFloat()
                val py = centro.y + (sin(ang) * r).toFloat()
                if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
            }
            hex.close()
            drawPath(hex, Verde.copy(alpha = 0.20f), style = Stroke(2f))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.clip(RoundedCornerShape(9.dp))
                            .background(Cian.copy(alpha = 0.13f))
                            .border(
                                1.dp, Cian.copy(alpha = 0.65f),
                                RoundedCornerShape(9.dp)
                            )
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            etiquetaFase, color = Cian, fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (chip != null) {
                        Spacer(Modifier.width(8.dp))
                        ChipRelieve(chip, chipColor)
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (tituloEnLinea) {
                    // Láminas fase03/04/07/08/09: título en una línea.
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            tituloA, color = Texto, fontSize = 29.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 32.sp, maxLines = 1, softWrap = false
                        )
                        if (tituloB.isNotBlank()) {
                            Text(
                                tituloB, color = Cian, fontSize = 29.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 32.sp, maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                } else {
                    Text(
                        tituloA, color = Texto, fontSize = 37.sp,
                        fontWeight = FontWeight.ExtraBold, lineHeight = 39.sp
                    )
                    if (tituloB.isNotBlank()) {
                        Text(
                            tituloB, color = Cian, fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 36.sp
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(subtitulo, color = TextoSuave, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier.width(64.dp).height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            Brush.horizontalGradient(listOf(Cian, Verde))
                        )
                )
            }
            if (icono != null) {
                IconoHexagonoDetalle(icono, Verde, 68)
            }
        }
    }
}

/** Chip píldora con relieve y glow. */
@Composable
fun ChipRelieve(texto: String, color: Color) {
    // Fase 13: .tag del ejemplo.
    Box(
        Modifier.height(22.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
            .padding(horizontal = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/** Botón principal degradado cian→verde con relieve, como la referencia. */
@Composable
fun BotonNeon(
    texto: String,
    modifier: Modifier = Modifier,
    colorA: Color = Cian,
    colorB: Color = Verde,
    alTocar: () -> Unit
) {
    Box(
        modifier.height(52.dp).glowCristal(16)
            .clip(RoundedCornerShape(MotorDiseno.radioBoton))
            .background(Brush.linearGradient(listOf(colorA, colorB)))
            .border(
                1.dp, MotorDiseno.blanco.copy(alpha = 0.35f),
                RoundedCornerShape(MotorDiseno.radioBoton)
            )
            .clickable { alTocar() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, color = Fondo, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
    }
}

/** Botón secundario cristal con borde neón y relieve. */
@Composable
fun BotonCristal(
    texto: String,
    modifier: Modifier = Modifier,
    color: Color = Cian,
    alTocar: () -> Unit
) {
    Box(
        modifier.height(52.dp).glowCristal(16)
            .clip(RoundedCornerShape(MotorDiseno.radioBoton))
            .background(gradienteCristal())
            .border(1.2.dp, gradienteBordeNeon(), RoundedCornerShape(MotorDiseno.radioBoton))
            .clickable { alTocar() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

/** Color de marca aproximado por activo para el icono circular. */
fun colorActivo(simbolo: String): Color = when (simbolo.uppercase()) {
    "BTC" -> MotorDiseno.activoBtc
    "ETH" -> MotorDiseno.activoEth
    "XRP" -> MotorDiseno.activoXrp
    "XLM" -> MotorDiseno.activoXlm
    "HBAR" -> MotorDiseno.activoHbar
    "SOL" -> MotorDiseno.activoSol
    "ORO", "XAU" -> MotorDiseno.activoOro
    "PLATA", "XAG" -> MotorDiseno.activoPlata
    "WTI", "PETROLEO" -> MotorDiseno.activoPetroleo
    "NASDAQ", "S&P 500", "NVDA" -> MotorDiseno.activoIndice
    "USD", "USD/MXN" -> MotorDiseno.verde
    else -> Cian
}

/** Icono circular de activo con anillo y brillo, fila de la referencia. */
@Composable
fun IconoActivoCircular(simbolo: String, tamano: Int = 46) {
    val color = colorActivo(simbolo)
    Box(
        Modifier.size(tamano.dp).shadow(
            8.dp, CircleShape,
            ambientColor = color.copy(alpha = 0.65f),
            spotColor = color.copy(alpha = 0.5f)
        )
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        color.copy(alpha = 0.95f),
                        color.copy(alpha = 0.55f),
                        MotorDiseno.cristalOscuro
                    )
                )
            )
            .border(1.4.dp, color.copy(alpha = 0.9f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            when (simbolo.uppercase()) {
                "BTC" -> "₿"
                "ETH" -> "Ξ"
                "XRP" -> "✕"
                "ORO", "XAU" -> "Au"
                "PLATA", "XAG" -> "Ag"
                else -> simbolo.take(2).uppercase()
            },
            color = MotorDiseno.blanco, fontWeight = FontWeight.ExtraBold,
            fontSize = if (tamano >= 46) 17.sp else 13.sp
        )
    }
}

/** Anillo de puntuación con glow, alertas de la referencia. */
@Composable
fun AnilloPuntuacion(puntuacion: Int, color: Color, tamano: Int = 68) {
    Box(Modifier.size(tamano.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val trazo = 7.dp.toPx()
            // Glow.
            drawArc(
                color.copy(alpha = 0.28f), -90f,
                360f * puntuacion.coerceIn(0, 100) / 100f, false,
                Offset(trazo, trazo),
                Size(size.width - trazo * 2, size.height - trazo * 2),
                style = Stroke(trazo * 2.1f, cap = StrokeCap.Round)
            )
            drawArc(
                Borde.copy(alpha = 0.8f), -90f, 360f, false,
                Offset(trazo, trazo),
                Size(size.width - trazo * 2, size.height - trazo * 2),
                style = Stroke(trazo, cap = StrokeCap.Round)
            )
            drawArc(
                Brush.sweepGradient(listOf(Cian, Verde, color, color)),
                -90f, 360f * puntuacion.coerceIn(0, 100) / 100f, false,
                Offset(trazo, trazo),
                Size(size.width - trazo * 2, size.height - trazo * 2),
                style = Stroke(trazo, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "$puntuacion", color = Texto, fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp, lineHeight = 20.sp
            )
            Text("PUNTUACIÓN", color = TextoSuave, fontSize = 7.sp)
        }
    }
}

/** Barra de progreso neón con glow. */
@Composable
fun BarraNeon(fraccion: Float, color: Color = Verde, alto: Int = 9) {
    Box(
        Modifier.fillMaxWidth().height(alto.dp)
            .clip(RoundedCornerShape(50)).background(MotorDiseno.pistaBarra)
            .border(0.7.dp, Borde, RoundedCornerShape(50))
    ) {
        Box(
            Modifier.fillMaxWidth(fraccion.coerceIn(0f, 1f)).height(alto.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(Cian, color)))
        )
    }
}

/** Fila de estadística grande de la referencia (icono, cifra, etiqueta). */
@Composable
fun EstadisticaReferencia(
    icono: ImageVector,
    cifra: String,
    etiqueta: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.clip(RoundedCornerShape(14.dp))
            .background(MotorDiseno.cristalIcono2.copy(alpha = 0.72f))
            .border(0.8.dp, Borde, RoundedCornerShape(14.dp))
            .padding(vertical = 9.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icono, null, tint = color, modifier = Modifier.size(19.dp))
        Text(cifra, color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
        Text(etiqueta, color = TextoSuave, fontSize = 9.sp)
    }
}

/** Selección hexagonal luminosa de la navegación inferior. */
@Composable
fun FondoSeleccionHexagonal(color: Color = Cian) {
    Canvas(Modifier.fillMaxSize()) {
        val centro = Offset(size.width / 2, size.height / 2)
        drawCircle(
            Brush.radialGradient(
                listOf(color.copy(alpha = 0.38f), MotorDiseno.transparente),
                center = centro, radius = size.minDimension * 0.72f
            ),
            radius = size.minDimension * 0.72f, center = centro
        )
        val hex = Path()
        val rx = size.width / 2 - 3f
        val ry = size.height / 2 - 3f
        val puntos = listOf(
            Offset(centro.x - rx * 0.55f, centro.y - ry),
            Offset(centro.x + rx * 0.55f, centro.y - ry),
            Offset(centro.x + rx, centro.y),
            Offset(centro.x + rx * 0.55f, centro.y + ry),
            Offset(centro.x - rx * 0.55f, centro.y + ry),
            Offset(centro.x - rx, centro.y)
        )
        puntos.forEachIndexed { i, p ->
            if (i == 0) hex.moveTo(p.x, p.y) else hex.lineTo(p.x, p.y)
        }
        hex.close()
        drawPath(
            hex,
            Brush.linearGradient(
                listOf(Cian.copy(alpha = 0.30f), Verde.copy(alpha = 0.16f))
            )
        )
        drawPath(hex, color.copy(alpha = 0.35f), style = Stroke(7f))
        drawPath(
            hex, Brush.linearGradient(listOf(Cian, Verde)),
            style = Stroke(2.4f)
        )
    }
}
