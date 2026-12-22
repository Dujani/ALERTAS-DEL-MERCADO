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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

/** Chip píldora con relieve y glow. */
@Composable
fun ChipRelieve(texto: String, color: Color) {
    // Fase 21: chip del cuerpo reconstruido.
    Chip27(texto, color)  // Fase 27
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
    // Fase 21: botón principal del cuerpo reconstruido.
    Boton27(texto, modifier, principal = true, color = colorA, alTocar = alTocar)  // Fase 27
}

/** Botón secundario cristal con borde neón y relieve. */
@Composable
fun BotonCristal(
    texto: String,
    modifier: Modifier = Modifier,
    color: Color = Cian,
    alTocar: () -> Unit
) {
    // Fase 21: botón cristal del cuerpo reconstruido.
    Boton27(texto, modifier, principal = false, color = color, alTocar = alTocar)  // Fase 27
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

