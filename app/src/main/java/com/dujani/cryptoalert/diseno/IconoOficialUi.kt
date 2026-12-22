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
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Fase 50: marca oficial exactamente centrada en el circulo.
 *  Sin bitmap descentrado ni brillo desplazado que empuje la
 *  lectura visual hacia una esquina. */
@Composable
fun IconoOficial50(simbolo: String, tam: Int = 48) {
    val marca = marcaOficial50(simbolo)
    val color = Color(marca.colorArgb)
    Box(
        Modifier.tamanoContorno69(tam)
            .shadow(8.dp, forma42Chica, spotColor = color.copy(alpha = .55f))
            .clip(forma42Chica)
            .background(Brush.radialGradient(
                listOf(Color(0xFF000000), Color(0xFF000000), Color(0xFF000000))))
            .border(TemaAjustesCore.bordeDp(LocalTema48.current.contorno), TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica),
        contentAlignment = Alignment.Center
    ) {
        // Fase 54: placa industrial con relieve y colores.
        TexturaMetal44(.65f)
        MarcoMetal44(forma42Chica)
        Canvas(Modifier.matchParentSize()) {
            val c = center
            val r = size.minDimension / 2f
            // Aro interior y luz superior centrados: el centro
            // geometrico del glifo coincide con el del circulo.
            drawCircle(Color.Black.copy(alpha = .45f), r * .88f, c,
                style = Stroke(r * .035f))
            drawArc(Color.White.copy(alpha = .30f), 205f, 130f, false,
                Offset(c.x - r * .86f, c.y - r * .86f),
                Size(r * 1.72f, r * 1.72f),
                style = Stroke(r * .025f, cap = StrokeCap.Round))

            fun punto(x: Float, y: Float) = Offset(c.x + x * r, c.y + y * r)
            fun poligono(puntos: List<Offset>, relleno: Color) {
                val path = Path().apply {
                    moveTo(puntos.first().x, puntos.first().y)
                    puntos.drop(1).forEach { lineTo(it.x, it.y) }
                    close()
                }
                drawPath(path, relleno)
            }

            when (marca.tipo) {
                TipoMarca50.ETHEREUM -> {
                    poligono(listOf(punto(0f, -.58f), punto(.34f, -.05f),
                        punto(0f, .18f), punto(-.34f, -.05f)), Color(0xFF8A9CFF))
                    poligono(listOf(punto(0f, -.58f), punto(0f, .18f),
                        punto(-.34f, -.05f)), Color(0xFFC7D2FF))
                    poligono(listOf(punto(-.34f, .08f), punto(0f, .60f),
                        punto(.34f, .08f), punto(0f, .30f)), Color(0xFF627EEA))
                }
                TipoMarca50.SOLANA -> {
                    val colores = listOf(Color(0xFF9945FF),
                        Color(0xFF19B5FE), Color(0xFF14F195))
                    listOf(-.34f, 0f, .34f).forEachIndexed { i, y ->
                        poligono(listOf(punto(-.38f, y + .11f),
                            punto(-.20f, y - .11f), punto(.38f, y - .11f),
                            punto(.20f, y + .11f)), colores[i])
                    }
                }
                TipoMarca50.NVIDIA -> {
                    drawArc(color, -35f, 305f, false,
                        Offset(c.x - r * .48f, c.y - r * .48f),
                        Size(r * .96f, r * .96f),
                        style = Stroke(r * .20f, cap = StrokeCap.Round))
                    drawArc(color, 145f, 285f, false,
                        Offset(c.x - r * .25f, c.y - r * .25f),
                        Size(r * .50f, r * .50f),
                        style = Stroke(r * .17f, cap = StrokeCap.Round))
                    drawCircle(color, r * .10f, c)
                }
                TipoMarca50.NASDAQ -> {
                    // N oficial estilizada, centrada y en azul Nasdaq.
                    val trazo = Stroke(r * .17f, cap = StrokeCap.Square)
                    drawLine(color, punto(-.34f, .42f), punto(-.34f, -.42f), r * .17f)
                    drawLine(color, punto(-.34f, -.42f), punto(.34f, .42f), r * .17f)
                    drawLine(color, punto(.34f, .42f), punto(.34f, -.42f), r * .17f)
                    drawLine(Color.White.copy(alpha = .75f),
                        punto(-.34f, -.42f), punto(.34f, -.42f), r * .045f)
                }
                TipoMarca50.PETROLEO -> {
                    val gota = Path().apply {
                        moveTo(c.x, c.y - r * .58f)
                        cubicTo(c.x + r * .34f, c.y - r * .18f,
                            c.x + r * .42f, c.y + r * .08f,
                            c.x + r * .42f, c.y + r * .25f)
                        cubicTo(c.x + r * .42f, c.y + r * .52f,
                            c.x + r * .22f, c.y + r * .62f, c.x, c.y + r * .62f)
                        cubicTo(c.x - r * .22f, c.y + r * .62f,
                            c.x - r * .42f, c.y + r * .52f,
                            c.x - r * .42f, c.y + r * .25f)
                        cubicTo(c.x - r * .42f, c.y + r * .08f,
                            c.x - r * .34f, c.y - r * .18f,
                            c.x, c.y - r * .58f)
                        close()
                    }
                    drawPath(gota, Color(0xFF151515))
                    drawPath(gota, color, style = Stroke(r * .055f))
                    drawCircle(Color.White.copy(alpha = .55f), r * .07f,
                        punto(-.15f, .25f))
                }
                TipoMarca50.APPLE -> {
                    drawCircle(color, r * .34f, punto(-.08f, .13f))
                    drawCircle(color, r * .34f, punto(.14f, .13f))
                    drawCircle(Color(0xFF100D0A), r * .20f, punto(.38f, .02f))
                    val hoja = Path().apply {
                        moveTo(c.x + r * .03f, c.y - r * .28f)
                        cubicTo(c.x + r * .08f, c.y - r * .58f,
                            c.x + r * .34f, c.y - r * .62f,
                            c.x + r * .42f, c.y - r * .58f)
                        cubicTo(c.x + r * .36f, c.y - r * .34f,
                            c.x + r * .18f, c.y - r * .25f,
                            c.x + r * .03f, c.y - r * .28f)
                        close()
                    }
                    drawPath(hoja, color)
                }
                TipoMarca50.MICROSOFT -> {
                    val lado = r * .34f
                    val hueco = r * .07f
                    val colores = listOf(Color(0xFFF25022), Color(0xFF7FBA00),
                        Color(0xFF00A4EF), Color(0xFFFFB900))
                    listOf(-1f to -1f, 1f to -1f, -1f to 1f, 1f to 1f)
                        .forEachIndexed { i, (sx, sy) ->
                            drawRect(colores[i],
                                topLeft = Offset(
                                    c.x + if (sx < 0) -lado - hueco / 2 else hueco / 2,
                                    c.y + if (sy < 0) -lado - hueco / 2 else hueco / 2),
                                size = Size(lado, lado))
                        }
                }
                TipoMarca50.META -> {
                    val infinito = Path().apply {
                        moveTo(c.x - r * .48f, c.y)
                        cubicTo(c.x - r * .48f, c.y - r * .34f,
                            c.x - r * .08f, c.y - r * .34f, c.x, c.y)
                        cubicTo(c.x + r * .08f, c.y + r * .34f,
                            c.x + r * .48f, c.y + r * .34f, c.x + r * .48f, c.y)
                        cubicTo(c.x + r * .48f, c.y - r * .34f,
                            c.x + r * .08f, c.y - r * .34f, c.x, c.y)
                        cubicTo(c.x - r * .08f, c.y + r * .34f,
                            c.x - r * .48f, c.y + r * .34f,
                            c.x - r * .48f, c.y)
                    }
                    drawPath(infinito, color,
                        style = Stroke(r * .16f, cap = StrokeCap.Round))
                }
                TipoMarca50.STELLAR -> {
                    drawCircle(color, r * .46f, c, style = Stroke(r * .13f))
                    drawLine(Color(0xFF100D0A), punto(-.52f, .28f),
                        punto(.52f, -.28f), r * .18f, cap = StrokeCap.Round)
                    drawLine(color, punto(-.52f, .28f), punto(.52f, -.28f),
                        r * .07f, cap = StrokeCap.Round)
                }
                TipoMarca50.HEDERA -> {
                    // Fase 63: marca oficial de Hedera (hbar)
                    // dibujada vectorial: dos hastas verticales
                    // unidas por la barra horizontal, no el
                    // glifo generico de la fuente.
                    val grosor = r * .17f
                    drawLine(color, punto(-.30f, -.52f), punto(-.30f, .52f),
                        grosor, cap = StrokeCap.Round)
                    drawLine(color, punto(.30f, -.52f), punto(.30f, .52f),
                        grosor, cap = StrokeCap.Round)
                    drawLine(color, punto(-.44f, -.10f), punto(.44f, -.10f),
                        grosor, cap = StrokeCap.Round)
                }
                TipoMarca50.XRP -> {
                    drawLine(color, punto(-.36f, -.42f), punto(.36f, .42f),
                        r * .19f, cap = StrokeCap.Round)
                    drawLine(color, punto(.36f, -.42f), punto(-.36f, .42f),
                        r * .19f, cap = StrokeCap.Round)
                }
                else -> Unit
            }
        }
        val glifo = when (marca.tipo) {
            TipoMarca50.SP500 -> "S&P"
            TipoMarca50.DOLAR_PESO -> "MXN" // Fase 71: solo MXN, sin $MXN
            TipoMarca50.GLIFO -> marca.glifo
            else -> ""
        }
        if (glifo.isNotEmpty()) {
            val factor = when {
                glifo.contains("\n") -> .25f
                glifo.length >= 5 -> .20f
                glifo.length == 4 -> .25f
                glifo.length == 3 -> .31f
                glifo.length == 2 -> .38f
                else -> .50f
            }
            Text(
                glifo,
                color = color,
                fontSize = (tam * factor).sp,
                lineHeight = (tam * factor).sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(includeFontPadding = false))
            )
        }
    }
}
