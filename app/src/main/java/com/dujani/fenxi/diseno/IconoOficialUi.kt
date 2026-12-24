// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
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

/** Fase 50: marca oficial exactamente centrada.
 *  Fase 119: iconos oficiales del mismo tamano en toda la
 *  aplicacion (48, el de mercado de la fase 103) y SIN
 *  circulo: fuera el aro interior y el arco de luz que
 *  rodeaban la marca; queda la marca oficial centrada en
 *  su placa industrial, sin circulo alrededor. */
@Composable
fun IconoOficial50(simbolo: String, tamPedido: Int = 48) {
    @Suppress("UNUSED_PARAMETER") val pedido119 = tamPedido
    val tam = TAMANO_ICONO_MERCADO103
    val marca = androidx.compose.runtime.remember(simbolo) {
        marcaOficial50(simbolo) }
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
            // Fase 119: sin circulo alrededor de la marca.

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
            // Fase 120, captura de Noticias: el glifo del
            // icono NO pasa por el Text compartido, porque
            // ese unifica todo a titulo 16/descripcion 13 y
            // un solo caracter (BTC, O) se veia pequeno
            // frente a MXN. Directo a Material3 conserva su
            // tamano normal segun la placa de 48.
            androidx.compose.material3.Text(
                glifo.uppercase(),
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
