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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Fase 15: relieve real multicapa 300/400/1000% futurista. Nada plano
// tipo zinc: cada superficie lleva sombra profunda desplazada, capa
// metálica inferior, cristal con degradado, bisel luminoso superior,
// luz rasante diagonal, borde interior, glow de acento y micro
// hexágonos. Se aplica en los componentes compartidos (paneles,
// tarjetas, botones, chips, navegación, fondo, icono y tarjeta de
// actualización), así llega a todas las pantallas sin excepción.

/** Capas de relieve detrás del contenido: profundidad física. */
fun Modifier.relieve1000(
    acento: Color = MotorDiseno.cian,
    forma: Shape,
    elevacion: Int = 22
): Modifier = this
    .shadow(
        elevacion.dp, forma,
        ambientColor = MotorDiseno.negro.copy(alpha = 0.9f),
        spotColor = acento.copy(alpha = 0.75f)
    )
    .shadow(
        (elevacion / 2).dp, forma,
        ambientColor = acento.copy(alpha = 0.55f),
        spotColor = MotorDiseno.verde.copy(alpha = 0.45f)
    )
    .drawBehind {
        val r = CornerRadius(18f, 18f)
        // Capa metálica inferior desplazada (grosor físico del panel).
        drawRoundRect(
            Brush.linearGradient(
                listOf(MotorDiseno.cristalIcono, MotorDiseno.cristalOscuro, acento.copy(alpha = 0.5f))
            ),
            topLeft = Offset(0f, 7f), size = Size(size.width, size.height), cornerRadius = r
        )
        drawRoundRect(
            MotorDiseno.negro.copy(alpha = 0.55f),
            topLeft = Offset(0f, 12f), size = Size(size.width, size.height), cornerRadius = r
        )
        // Cristal principal con degradado multicapa.
        drawRoundRect(
            Brush.linearGradient(
                listOf(
                    MotorDiseno.cristalClaro.copy(alpha = 0.95f),
                    MotorDiseno.tarjeta2, MotorDiseno.tarjeta,
                    MotorDiseno.cristalOscuro, MotorDiseno.superficie3.copy(alpha = 0.7f)
                ),
                start = Offset(0f, 0f), end = Offset(size.width, size.height)
            ),
            cornerRadius = r
        )
        // Luz rasante diagonal de cristal.
        drawRoundRect(
            Brush.linearGradient(
                listOf(
                    MotorDiseno.blanco.copy(alpha = 0.16f), Color.Transparent,
                    acento.copy(alpha = 0.10f), Color.Transparent
                ),
                start = Offset(0f, 0f), end = Offset(size.width * 0.7f, size.height)
            ),
            cornerRadius = r
        )
        // Bisel superior luminoso + borde interior + glow inferior.
        drawLine(
            Brush.horizontalGradient(listOf(Color.Transparent, MotorDiseno.blanco.copy(alpha = 0.75f), acento, Color.Transparent)),
            Offset(14f, 1.5f), Offset(size.width - 14f, 1.5f), strokeWidth = 3f
        )
        drawRoundRect(
            acento.copy(alpha = 0.35f), topLeft = Offset(3f, 3f),
            size = Size(size.width - 6f, size.height - 6f),
            cornerRadius = CornerRadius(15f, 15f), style = Stroke(1.4f)
        )
        drawLine(
            Brush.horizontalGradient(listOf(Color.Transparent, acento.copy(alpha = 0.8f), MotorDiseno.verde.copy(alpha = 0.6f), Color.Transparent)),
            Offset(18f, size.height - 2f), Offset(size.width - 18f, size.height - 2f), strokeWidth = 3f
        )
        // Grosor lateral metálico y resplandor radial superior (fase 17).
        drawRect(Brush.horizontalGradient(listOf(acento.copy(alpha=0.35f), Color.Transparent, MotorDiseno.negro.copy(alpha=0.45f))), size=Size(size.width, size.height))
        drawRect(Brush.radialGradient(listOf(MotorDiseno.blanco.copy(alpha=0.20f), Color.Transparent), center=Offset(size.width*0.25f,0f), radius=size.width*0.7f))
    }
    // Capa de cristal SOBRE cualquier fondo posterior: bisel,
    // micro-retícula y glow inferior visibles siempre, también en
    // chips/botones seleccionados. Fase 19: SIN banda diagonal sobre
    // el contenido (en las capturas de Dujani cruzaba texto y filas
    // de activos); el relieve queda en bordes, cristal y glow.
    .drawWithContent {
        drawContent()
        drawLine(Brush.horizontalGradient(listOf(Color.Transparent, MotorDiseno.blanco.copy(alpha=0.85f), acento, Color.Transparent)), Offset(10f,2f), Offset(size.width-10f,2f), strokeWidth=3.5f)
        drawLine(Brush.horizontalGradient(listOf(Color.Transparent, acento.copy(alpha=0.9f), MotorDiseno.verde.copy(alpha=0.7f), Color.Transparent)), Offset(14f,size.height-2.5f), Offset(size.width-14f,size.height-2.5f), strokeWidth=3.5f)
        drawLine(acento.copy(alpha=0.45f), Offset(2f,12f), Offset(2f,size.height-12f), strokeWidth=2.5f)
        drawLine(MotorDiseno.negro.copy(alpha=0.55f), Offset(size.width-2f,12f), Offset(size.width-2f,size.height-12f), strokeWidth=2.5f)
        var gx=18f
        while(gx<size.width-8f){ var gy=14f; while(gy<size.height-8f){ drawCircle(acento.copy(alpha=0.10f),1.1f,Offset(gx,gy)); gy+=22f }; gx+=22f }
    }

/** Micro-hexágonos y destellos sobre la superficie, sin tapar datos. */
@Composable
fun CapasRelieve1000(acento: Color = MotorDiseno.cian) {
    Canvas(Modifier.fillMaxSize()) {
        fun hex(centro: Offset, radio: Float, color: Color, grosor: Float) {
            val p = Path()
            for (i in 0..5) {
                val a = PI / 3 * i - PI / 2
                val x = centro.x + (cos(a) * radio).toFloat()
                val y = centro.y + (sin(a) * radio).toFloat()
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close(); drawPath(p, color, style = Stroke(grosor))
        }
        hex(Offset(size.width - 26f, 24f), 17f, acento.copy(alpha = 0.28f), 1.6f)
        hex(Offset(size.width - 26f, 24f), 10f, MotorDiseno.verde.copy(alpha = 0.22f), 1.2f)
        hex(Offset(20f, size.height - 18f), 12f, acento.copy(alpha = 0.16f), 1.2f)
        drawCircle(acento.copy(alpha = 0.5f), 2.4f, Offset(size.width - 52f, 14f))
        drawCircle(MotorDiseno.verde.copy(alpha = 0.45f), 2f, Offset(34f, size.height - 10f))
    }
}
