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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
                listOf(Color(0xFF000000), Color(0xFF000000), Color(0xFF000000))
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
        // Fase 83: sin linea/contorno interior en la grafica.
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

