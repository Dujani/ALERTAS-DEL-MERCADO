// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/** Fase 67: etiqueta de quien publico, esquina superior
 *  derecha dentro del contorno, mismo tamano de letra que la
 *  etiqueta verificada/no verificada de abajo a la derecha. */
@Composable
fun EtiquetaQuienPublico67(e: Expediente) {
    val quien = e.clasificacion.quien?.takeIf { it.isNotBlank() }
    Column(horizontalAlignment = Alignment.End,
        modifier = Modifier.widthIn(max = 132.dp)) {
        Text("PUBLICÓ: " + e.fuentes.joinToString(" · ")
            .ifBlank { "SIN FUENTE" },
            color = Ambar41,
            fontSize = Fase67Core.tamanoEtiquetaNoticia67.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
        if (quien != null) Text("DECLARA: $quien", color = Cobre41,
            fontSize = Fase67Core.tamanoEtiquetaNoticia67.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
    }
}

@Composable
fun EtiquetaVerificada67(e: Expediente) {
    val noVerificada = e.estado.etiqueta.uppercase()
        .startsWith("NO")
    Text(e.estado.etiqueta, color = if (noVerificada) Rojo43
        else Verde43,
        fontSize = Fase67Core.tamanoEtiquetaNoticia67.sp,
        fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
}

/** Tarjeta de noticia fase 67: titulo completo sin recorte,
 *  quien publico arriba a la derecha dentro del contorno y
 *  verificada/no verificada abajo a la derecha. */
@Composable
fun TarjetaNoticia67(e: Expediente, alTocar: () -> Unit) {
    val af = Fase65Core.afectados(e)
    Placa43(Modifier.fillMaxWidth(), alTocar = alTocar) { Column {
        Row(verticalAlignment = Alignment.Top) {
            IconoDiseno49(Icons.Filled.Newspaper, 46)
            Spacer(Modifier.width(11.dp))
            Text(e.titulo, color = Crema42, fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            EtiquetaQuienPublico67(e)
        }
        Spacer(Modifier.height(7.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text((if (af.isEmpty()) "🟡 SIN MERCADO CLARO"
                  else "🔴 " + af.first().simbolo) + " · " +
                hora43(e.ultimaPublicacionEn) + " CDMX",
                color = if (af.isEmpty()) Ambar41 else Rojo43,
                fontSize = 12.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f))
            EtiquetaVerificada67(e)
            Text("  ›", color = Ambar41, fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold)
        }
    } }
}

private val Dorado67 = Color(0xFFD9A441)
private val DoradoClaro67 = Color(0xFFFFD98A)
private val FondoIa67 = Color(0xFF0A1420)

/** Inteligencia IA fase 67, Clonacion pro universal: diseno de
 *  la primera imagen de Dujani reemplazando la lupa de la
 *  segunda. Marco dorado con esquinas mecanizadas, circuitos
 *  dorados/cian sobre fondo azul oscuro, chip central dorado
 *  con grafica de barras y flecha, velocimetro semicircular
 *  miedo/codicia con el valor real y BTC/ETH/SOL abajo con su
 *  variacion real. Sin captura como fondo: todo dibujado. */
@Composable
fun PanelInteligenciaIA67(state: UiState) {
    val miedo = state.miedoCodicia?.valor
    Box(Modifier.fillMaxWidth().clip(forma42)
        .background(Brush.verticalGradient(listOf(
            Color(0xFF101E2E), FondoIa67, Color(0xFF060B12))))
        .border(2.dp, Brush.verticalGradient(listOf(
            DoradoClaro67, Dorado67, Color(0xFF7A5510))), forma42)
        .padding(horizontal = 14.dp, vertical = 12.dp)) {
        Canvas(Modifier.matchParentSize()) {
            // Circuitos dorados con nodos y una pista cian, como
            // en la primera imagen, detras del chip y el medidor.
            val pistas = listOf(
                listOf(Offset(.03f, .16f), Offset(.22f, .16f),
                    Offset(.22f, .30f), Offset(.34f, .30f)),
                listOf(Offset(.97f, .14f), Offset(.78f, .14f),
                    Offset(.78f, .28f), Offset(.66f, .28f)),
                listOf(Offset(.04f, .52f), Offset(.18f, .52f),
                    Offset(.18f, .66f), Offset(.30f, .66f)),
                listOf(Offset(.96f, .50f), Offset(.82f, .50f),
                    Offset(.82f, .64f), Offset(.70f, .64f)),
                listOf(Offset(.12f, .86f), Offset(.12f, .74f),
                    Offset(.24f, .74f)),
                listOf(Offset(.88f, .86f), Offset(.88f, .74f),
                    Offset(.76f, .74f)))
            pistas.forEachIndexed { i, puntos ->
                val color = if (i == 2 || i == 3)
                    Color(0xFF2EA8D8) else Dorado67
                val abs = puntos.map {
                    Offset(it.x * size.width, it.y * size.height) }
                for (j in 0 until abs.size - 1)
                    drawLine(color.copy(alpha = .8f), abs[j],
                        abs[j + 1], 3f, cap = StrokeCap.Round)
                abs.forEach { nodo ->
                    drawCircle(FondoIa67, 9f, nodo)
                    drawCircle(color, 9f, nodo, style = Stroke(3f))
                    drawCircle(color, 3f, nodo)
                }
            }
            // Esquinas mecanizadas del marco dorado.
            val e = 26f
            listOf(Offset(0f, 0f), Offset(size.width, 0f),
                Offset(0f, size.height),
                Offset(size.width, size.height)).forEach { c ->
                drawCircle(Dorado67.copy(alpha = .9f), 5f,
                    Offset(c.x.coerceIn(e, size.width - e),
                        c.y.coerceIn(e, size.height - e)))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()) {
            // Chip central dorado con grafica de barras y flecha.
            Canvas(Modifier.size(width = 168.dp, height = 138.dp)) {
                val marco = Size(size.width * .86f, size.height * .88f)
                val origen = Offset(size.width * .07f, size.height * .06f)
                // Patas del chip a los lados.
                for (i in 0..2) {
                    val y = size.height * (.28f + i * .22f)
                    drawRoundRect(Dorado67,
                        Offset(0f, y), Size(size.width * .09f, 12f),
                        CornerRadius(5f, 5f))
                    drawRoundRect(Dorado67,
                        Offset(size.width * .91f, y),
                        Size(size.width * .09f, 12f),
                        CornerRadius(5f, 5f))
                }
                drawRoundRect(
                    Brush.verticalGradient(listOf(
                        DoradoClaro67, Dorado67, Color(0xFF8A6414))),
                    origen, marco, CornerRadius(26f, 26f))
                val interior = Size(marco.width * .82f, marco.height * .80f)
                val oIn = Offset(origen.x + marco.width * .09f,
                    origen.y + marco.height * .10f)
                drawRoundRect(
                    Brush.verticalGradient(listOf(
                        Color(0xFF12233A), Color(0xFF081120))),
                    oIn, interior, CornerRadius(18f, 18f))
                // Rejilla tenue, barras doradas y flecha alcista.
                for (i in 1..3) {
                    val x = oIn.x + interior.width * i / 4f
                    drawLine(Dorado67.copy(alpha = .25f),
                        Offset(x, oIn.y + 8f),
                        Offset(x, oIn.y + interior.height - 8f), 2f)
                }
                val alturas = listOf(.18f, .30f, .46f, .62f, .80f)
                alturas.forEachIndexed { i, h ->
                    val bw = interior.width * .11f
                    val x = oIn.x + interior.width *
                        (.12f + i * .17f)
                    val alto = interior.height * h
                    drawRect(
                        Brush.verticalGradient(listOf(
                            DoradoClaro67, Dorado67)),
                        Offset(x, oIn.y + interior.height - alto - 10f),
                        Size(bw, alto))
                }
                val flecha = Path().apply {
                    moveTo(oIn.x + interior.width * .10f,
                        oIn.y + interior.height * .72f)
                    lineTo(oIn.x + interior.width * .38f,
                        oIn.y + interior.height * .48f)
                    lineTo(oIn.x + interior.width * .56f,
                        oIn.y + interior.height * .58f)
                    lineTo(oIn.x + interior.width * .84f,
                        oIn.y + interior.height * .20f)
                }
                drawPath(flecha, DoradoClaro67,
                    style = Stroke(9f, cap = StrokeCap.Round))
                val punta = Offset(oIn.x + interior.width * .84f,
                    oIn.y + interior.height * .20f)
                drawLine(DoradoClaro67, punta,
                    punta + Offset(-26f, 2f), 9f, cap = StrokeCap.Round)
                drawLine(DoradoClaro67, punta,
                    punta + Offset(-4f, 26f), 9f, cap = StrokeCap.Round)
            }
            // Velocimetro miedo/codicia con el valor real.
            Box(contentAlignment = Alignment.BottomCenter) {
                Canvas(Modifier.size(width = 240.dp, height = 126.dp)) {
                    val centro = Offset(size.width / 2f, size.height * .96f)
                    val radio = size.width * .44f
                    val caja = Size(radio * 2f, radio * 2f)
                    val esquina = Offset(centro.x - radio, centro.y - radio)
                    // Aro dorado del medidor.
                    drawArc(Dorado67, 180f, 180f, false, esquina, caja,
                        style = Stroke(7f, cap = StrokeCap.Round))
                    // Segmentos rojo -> amarillo -> verde.
                    val segmentos = 24
                    for (i in 0 until segmentos) {
                        val f = i / (segmentos - 1f)
                        val color = when {
                            f < .35f -> Color(0xFFE5483C)
                            f < .55f -> Color(0xFFF2A93B)
                            f < .75f -> Color(0xFFD8D84A)
                            else -> Color(0xFF3ED97E)
                        }
                        drawArc(color, 180f + i * (180f / segmentos),
                            180f / segmentos - 1.6f, false,
                            Offset(esquina.x + 12f, esquina.y + 12f),
                            Size(caja.width - 24f, caja.height - 24f),
                            style = Stroke(22f))
                    }
                    // Aguja segun el indice real; sin dato, al centro
                    // declarado SIN DATO debajo, sin inventar valor.
                    val valor = (miedo ?: 50).coerceIn(0, 100)
                    val angulo = Math.toRadians(
                        180.0 - valor / 100.0 * 180.0)
                    val fin = Offset(
                        centro.x + (radio * .82f * cos(angulo)).toFloat(),
                        centro.y - (radio * .82f * sin(angulo)).toFloat())
                    drawLine(DoradoClaro67, centro, fin, 7f,
                        cap = StrokeCap.Round)
                    drawCircle(Dorado67, 15f, centro)
                    drawCircle(Color(0xFF5E430C), 15f, centro,
                        style = Stroke(3f))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 2.dp)) {
                    Text(miedo?.toString() ?: "SIN DATO",
                        color = DoradoClaro67, fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text("MIEDO Y CODICIA", color = Dorado67,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Row(Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text("MIEDO", color = Rojo43, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
                Text("CODICIA", color = Verde43, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(ACTIVOS[0], ACTIVOS[1], sol43()).forEach { def ->
                    val q = state.quotes[def.id]
                    Chip43("${def.simbolo} " +
                        (q?.let { formatoVariacion(it.variacion24h) }
                            ?: "SIN DATO"),
                        elegido = def.id == "btc",
                        modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
