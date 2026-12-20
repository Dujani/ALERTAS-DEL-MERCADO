package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

// Fase 32: primitivas densas para Noticias y Evaluación, misma
// forma biselada de Inicio/cuerpo 26 con menos aire, como la
// referencia (tarjetas compactas, chips de una fila).

private val forma32 = RoundedCornerShape(
    topStart = 4.dp, topEnd = 16.dp, bottomEnd = 4.dp, bottomStart = 16.dp
)
private val forma32Chica = RoundedCornerShape(
    topStart = 3.dp, topEnd = 9.dp, bottomEnd = 3.dp, bottomStart = 9.dp
)

/** Tarjeta densa: bisel y cristal con padding compacto. */
@Composable
fun TarjetaDensa32(
    modifier: Modifier = Modifier,
    acento: Color = Cian,
    alTocar: (() -> Unit)? = null,
    contenido: @Composable () -> Unit
) {
    var m = modifier
        .shadow(8.dp, forma32, spotColor = acento.copy(alpha = 0.5f))
        .clip(forma32)
        .background(
            Brush.verticalGradient(
                listOf(Color(0xFF281909), Color(0xFF1B1006), Color(0xFF010A13))
            )
        )
        .border(1.dp, acento.copy(alpha = 0.55f), forma32)
    if (alTocar != null) m = m.clickable { alTocar() }
    Box(m) {
        Box(
            Modifier.fillMaxWidth(0.42f).height(2.dp)
                .background(
                    Brush.horizontalGradient(listOf(acento, Color.Transparent))
                )
        )
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            contenido()
        }
    }
}

/** Chip denso pulsable: 28 dp, texto pequeño, una sola línea. */
@Composable
fun ChipDenso32(
    texto: String,
    modifier: Modifier = Modifier,
    color: Color = Cian,
    elegido: Boolean = false,
    fontSize: Float = 10.5f,
    alTocar: () -> Unit
) {
    Box(
        modifier.height(28.dp)
            .clip(forma32Chica)
            .background(
                if (elegido) Brush.horizontalGradient(listOf(color, Verde))
                else Brush.verticalGradient(
                    listOf(color.copy(alpha = 0.16f), Color(0xFF1B1006))
                )
            )
            .border(1.dp, color.copy(alpha = 0.8f), forma32Chica)
            .clickable { alTocar() }
            .padding(horizontal = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            texto,
            color = if (elegido) Color(0xFF180F05) else color,
            fontSize = fontSize.sp, fontWeight = FontWeight.ExtraBold,
            lineHeight = (fontSize + 2).sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/** Etiqueta/tag densa de tarjeta (activo, categoría, estado). */
@Composable
fun Tag32(texto: String, color: Color = Cian, destacada: Boolean = false) {
    Box(
        Modifier.clip(forma32Chica)
            .background(color.copy(alpha = if (destacada) 0.32f else 0.15f))
            .border(1.dp, color.copy(alpha = 0.85f), forma32Chica)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            texto, color = if (destacada) Texto else color,
            fontSize = 9.5.sp, lineHeight = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.4.sp, maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Icono hexagonal denso con símbolo, como la referencia. */
@Composable
fun IconoHex32(simbolo: String, color: Color = Cian, tamano: Int = 38) {
    Box(Modifier.size(tamano.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f - 2f
            val cx = size.width / 2f
            val cy = size.height / 2f
            val ruta = Path()
            for (i in 0 until 6) {
                val ang = Math.toRadians(60.0 * i - 90.0)
                val x = cx + (r * cos(ang)).toFloat()
                val y = cy + (r * sin(ang)).toFloat()
                if (i == 0) ruta.moveTo(x, y) else ruta.lineTo(x, y)
            }
            ruta.close()
            drawPath(ruta, color.copy(alpha = 0.18f))
            drawPath(ruta, color, style = Stroke(2.4f))
        }
        Text(
            simbolo.take(4), color = Texto, fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold, maxLines = 1
        )
    }
}

/** Velas densas a todo el ancho de su mitad de tarjeta. */
@Composable
fun VelasDensas32(velas: List<Vela>, modifier: Modifier = Modifier) {
    if (velas.size < 2) return
    val visibles = velas.takeLast(24)
    Canvas(modifier.fillMaxWidth().height(38.dp)) {
        val max = visibles.maxOf { it.maximo }
        val min = visibles.minOf { it.minimo }
        val rango = if (max - min == 0.0) 1.0 else max - min
        fun y(v: Double) =
            size.height - 2f - ((v - min) / rango).toFloat() * (size.height - 4f)
        drawLine(
            Cian.copy(alpha = 0.25f), Offset(0f, size.height - 1f),
            Offset(size.width, size.height - 1f), 1f
        )
        val paso = size.width / visibles.size
        val ancho = maxOf(2.5f, paso * 0.62f)
        visibles.forEachIndexed { i, vela ->
            val color = if (vela.alcista) Verde else Rojo
            val x = paso * i + paso / 2
            drawLine(color, Offset(x, y(vela.maximo)), Offset(x, y(vela.minimo)), 1.6f)
            val arriba = y(maxOf(vela.apertura, vela.cierre))
            val abajo = y(minOf(vela.apertura, vela.cierre))
            drawRect(
                color, topLeft = Offset(x - ancho / 2, arriba),
                size = Size(ancho, maxOf(2f, abajo - arriba))
            )
        }
    }
}

/**
 * Hexágono de precisión de la referencia fase09: anillo hexagonal
 * segmentado cian→verde según el porcentaje real, con la cifra y
 * «PRECISIÓN» dentro. Sin dato, anillo vacío y «—».
 */
@Composable
fun HexagonoPrecision32(precisionPct: Double?, tamano: Int = 118) {
    val fraccion = ((precisionPct ?: 0.0) / 100.0).coerceIn(0.0, 1.0)
    Box(Modifier.size(tamano.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f - 7.dp.toPx()
            val cx = size.width / 2f
            val cy = size.height / 2f
            val vertices = (0 until 6).map { i ->
                val ang = Math.toRadians(60.0 * i - 90.0)
                Offset(
                    cx + (r * cos(ang)).toFloat(),
                    cy + (r * sin(ang)).toFloat()
                )
            }
            // Fondo del anillo.
            val fondo = Path()
            vertices.forEachIndexed { i, p ->
                if (i == 0) fondo.moveTo(p.x, p.y) else fondo.lineTo(p.x, p.y)
            }
            fondo.close()
            drawPath(fondo, Borde.copy(alpha = 0.9f), style = Stroke(9.dp.toPx()))
            drawPath(
                fondo, Cian.copy(alpha = 0.10f), style = Stroke(13.dp.toPx())
            )
            // Tramo activo por perímetro, segmentado como la lámina.
            val segmentos = 36
            val activos = (fraccion * segmentos).toInt()
            val perimetro = vertices + vertices.first()
            val lados = (0 until 6).map { i ->
                val a = perimetro[i]
                val b = perimetro[i + 1]
                kotlin.math.hypot(b.x - a.x, b.y - a.y)
            }
            val total = lados.sum()
            fun puntoEn(distancia: Float): Offset {
                var restante = distancia
                for (i in 0 until 6) {
                    if (restante <= lados[i]) {
                        val t = if (lados[i] == 0f) 0f else restante / lados[i]
                        val a = perimetro[i]
                        val b = perimetro[i + 1]
                        return Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
                    }
                    restante -= lados[i]
                }
                return perimetro.first()
            }
            for (s in 0 until activos) {
                val d0 = total * s / segmentos
                val d1 = total * (s + 0.82f) / segmentos
                val t = if (segmentos == 0) 0f else s.toFloat() / segmentos
                val color = Color(
                    red = Cian.red + (Verde.red - Cian.red) * t,
                    green = Cian.green + (Verde.green - Cian.green) * t,
                    blue = Cian.blue + (Verde.blue - Cian.blue) * t
                )
                drawLine(
                    color, puntoEn(d0), puntoEn(d1),
                    strokeWidth = 9.dp.toPx()
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                if (precisionPct == null) "—"
                else String.format(
                    java.util.Locale("es", "MX"), "%.1f %%", precisionPct
                ),
                color = Texto, fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold, maxLines = 1
            )
            Text(
                "PRECISIÓN", color = Cian, fontSize = 8.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp
            )
        }
    }
}

/** Fila densa de barra con etiqueta y valor, como 7/30/90 días. */
@Composable
fun FilaBarra32(
    etiqueta: String,
    fraccion: Float,
    valor: String,
    color: Color = Verde
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            etiqueta, color = TextoSuave, fontSize = 11.5.sp,
            modifier = Modifier.padding(end = 8.dp)
        )
        Box(Modifier.weight(1f)) { BarraNeon(fraccion, color, alto = 7) }
        Text(
            valor, color = Texto, fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}
