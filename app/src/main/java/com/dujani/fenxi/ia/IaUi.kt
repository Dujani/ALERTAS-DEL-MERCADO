// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ia

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// ---------- Fase 6: pantallas clon de fase06-*.webp ----------
// Fase 22: filas densas con badge/mini-velas, TrioStats22,
// Subtarjetas22 (A favor|En contra, Riesgos|Invalidación),
// Rejilla22 de modos y BarraSegmentada22 de niveles.
// Etiquetas tal cual las imágenes aprobadas; valores reales medidos.

@Composable
private fun ChipFase6(texto: String, seleccionado: Boolean, alTocar: () -> Unit) {
    Chip27(texto, Cian, elegido = seleccionado, alTocar = alTocar)  // Fase 27
}

@Composable
private fun EtiquetaFase6(texto: String, color: Color) {
    Etiqueta27(texto, color)  // Fase 27
}

// ----- ANÁLISIS IA (clon fase06-analisis-ia) -----

// ----- MODOS DE IA (clon fase06-modos-ia) -----

// ----- CLAVE CIFRADA Y LÍMITE DE GASTO (clon fase06-clave-limite-gasto) -----

// ----- EVIDENCIAS, CONFIANZA Y RIESGOS (clon fase06-evidencias) -----

