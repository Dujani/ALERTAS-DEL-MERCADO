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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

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
        .border(1.4.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma)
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

