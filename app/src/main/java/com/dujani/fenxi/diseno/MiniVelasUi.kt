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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import kotlin.math.sin

// ---------- Diseño futurista compartido (0.4.2) ----------
// Neón cian/verde controlado, cristal con borde luminoso, rejilla
// hexagonal tenue y microanimaciones suaves. Respeta la escala de
// animación del sistema: si es 0, no se anima nada.

// ---------- Velas verdes/rojas ----------

/** Mini-velas a la derecha de cada activo, en tiempo real. */
@Composable
fun MiniVelas(velas: List<Vela>, modifier: Modifier = Modifier) {
    if (velas.size < 2) return
    val visibles = velas.takeLast(18)
    Canvas(modifier.size(width = 92.dp, height = 38.dp)) {
        val max = visibles.maxOf { it.maximo }
        val min = visibles.minOf { it.minimo }
        val rango = if (max - min == 0.0) 1.0 else max - min
        fun y(v: Double) =
            size.height - 2f - ((v - min) / rango).toFloat() * (size.height - 4f)
        val paso = size.width / visibles.size
        val anchoCuerpo = maxOf(2.5f, paso * 0.62f)
        visibles.forEachIndexed { i, vela ->
            val color = if (vela.alcista) Verde else Rojo
            val x = paso * i + paso / 2
            drawLine(color, Offset(x, y(vela.maximo)), Offset(x, y(vela.minimo)), 1.6f)
            val arriba = y(maxOf(vela.apertura, vela.cierre))
            val abajo = y(minOf(vela.apertura, vela.cierre))
            drawRect(
                color,
                topLeft = Offset(x - anchoCuerpo / 2, arriba),
                size = Size(anchoCuerpo, maxOf(2f, abajo - arriba))
            )
        }
    }
}

// ---------- Velocímetro de miedo y codicia ----------

// ---------- Ballenas / grandes movimientos ----------

// ---------- Mercado completo sin preferencia ----------

