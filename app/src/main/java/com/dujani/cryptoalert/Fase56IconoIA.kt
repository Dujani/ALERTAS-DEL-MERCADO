package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Fase 56 (anadido): icono de Inteligencia IA, lupa con cerebro
 * centrado. Lente industrial cobre/ambar con brillo de cristal,
 * mango mecanizado en diagonal y cerebro exactamente en el centro
 * optico de la lente, sobre fondo de circuitos industriales
 * (pistas, nodos y vias cobre/ambar/cian), placas/relieve/colores.
 */
@Composable
fun IconoInteligenciaIA56(tam: Int = 150) {
    Box(Modifier.size(tam.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(tam.dp)) {
            val centro = Offset(size.width * 0.44f, size.height * 0.44f)
            val radio = size.minDimension * 0.34f
            // Fondo de circuitos: pistas ortogonales con nodos y vias,
            // detras de la lupa, en cobre/ambar/cian industrial.
            val pista = size.minDimension * 0.014f
            val circuitos = listOf(
                listOf(Offset(0.02f, 0.18f), Offset(0.20f, 0.18f), Offset(0.20f, 0.34f)),
                listOf(Offset(0.98f, 0.14f), Offset(0.80f, 0.14f), Offset(0.80f, 0.30f)),
                listOf(Offset(0.04f, 0.82f), Offset(0.22f, 0.82f), Offset(0.22f, 0.66f)),
                listOf(Offset(0.70f, 0.98f), Offset(0.70f, 0.84f), Offset(0.86f, 0.84f)),
                listOf(Offset(0.50f, 0.02f), Offset(0.50f, 0.12f), Offset(0.64f, 0.12f)),
                listOf(Offset(0.02f, 0.52f), Offset(0.12f, 0.52f), Offset(0.12f, 0.40f)),
                listOf(Offset(0.98f, 0.56f), Offset(0.88f, 0.56f), Offset(0.88f, 0.44f)),
                listOf(Offset(0.34f, 0.98f), Offset(0.34f, 0.88f), Offset(0.20f, 0.88f)))
            circuitos.forEachIndexed { i, puntos ->
                val color = when (i % 3) {
                    0 -> Color(0xFFB87333); 1 -> Color(0xFFF5A623)
                    else -> Color(0xFF22C8EE) }
                val abs = puntos.map { Offset(it.x * size.width, it.y * size.height) }
                for (j in 0 until abs.size - 1)
                    drawLine(color.copy(alpha = .75f), abs[j], abs[j + 1],
                        pista, cap = StrokeCap.Round)
                abs.forEach { nodo ->
                    drawCircle(Color(0xFF0B0F16), size.minDimension * 0.026f, nodo)
                    drawCircle(color, size.minDimension * 0.026f, nodo,
                        style = Stroke(pista))
                    drawCircle(color.copy(alpha = .9f),
                        size.minDimension * 0.009f, nodo)
                }
            }
            // Mango mecanizado de la lupa, detras de la lente.
            drawLine(
                brush = Brush.linearGradient(
                    listOf(Color(0xFF8A4B00), Color(0xFFF5A623), Color(0xFF5E3408))),
                start = centro + Offset(radio * 0.72f, radio * 0.72f),
                end = Offset(size.width * 0.92f, size.height * 0.92f),
                strokeWidth = size.minDimension * 0.11f, cap = StrokeCap.Round)
            drawLine(
                color = Color(0xFFFFD9A0).copy(alpha = .8f),
                start = centro + Offset(radio * 0.78f, radio * 0.66f),
                end = Offset(size.width * 0.90f, size.height * 0.86f),
                strokeWidth = size.minDimension * 0.025f, cap = StrokeCap.Round)
            // Cristal de la lente con profundidad industrial.
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF2A3646), Color(0xFF141B26), Color(0xFF070A10)),
                    center = centro, radius = radio),
                radius = radio, center = centro)
            // Aro cobre en relieve: sombra, cuerpo y luz superior.
            drawCircle(Color(0xFF05070A), radius = radio, center = centro,
                style = Stroke(size.minDimension * 0.075f))
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(Color(0xFFFFD9A0), Color(0xFFB87333), Color(0xFF5E3408),
                        Color(0xFFF5A623), Color(0xFFFFD9A0)),
                    center = centro),
                radius = radio, center = centro,
                style = Stroke(size.minDimension * 0.055f))
            drawCircle(Color(0xFF3A4656), radius = radio * 0.88f, center = centro,
                style = Stroke(size.minDimension * 0.012f))
            // Brillo de cristal arriba a la izquierda.
            drawArc(
                color = Color.White.copy(alpha = .55f),
                startAngle = 150f, sweepAngle = 70f, useCenter = false,
                topLeft = centro - Offset(radio * 0.72f, radio * 0.72f),
                size = androidx.compose.ui.geometry.Size(radio * 1.44f, radio * 1.44f),
                style = Stroke(size.minDimension * 0.03f, cap = StrokeCap.Round))
        }
        // Cerebro centrado en el centro optico de la lente (44 %, 44 %).
        Box(Modifier.size(tam.dp), contentAlignment = Alignment.TopStart) {
            Box(Modifier.size((tam * 0.88f).dp), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Psychology, "Inteligencia IA",
                    tint = Ambar41, modifier = Modifier.size((tam * 0.42f).dp))
            }
        }
    }
}
