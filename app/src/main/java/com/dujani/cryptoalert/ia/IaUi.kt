package com.dujani.cryptoalert.ia

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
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

