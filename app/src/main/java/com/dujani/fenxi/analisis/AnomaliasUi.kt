// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// ---------- Fase 5: pantallas clon de fase05-*.webp ----------
// Fase 22: distribución interna según lámina (filas densas con
// badge/mini-velas, TrioStats22, Subtarjetas22, Rejilla22,
// BarraSegmentada22 y CabeceraTabla22); datos/callbacks intactos.
// Etiquetas tal cual las imágenes aprobadas; valores reales medidos.

@Composable
private fun ChipFase5(texto: String, seleccionado: Boolean, alTocar: () -> Unit) {
    Chip27(texto, Cian, elegido = seleccionado, alTocar = alTocar)  // Fase 27
}

// ----- ANOMALÍAS (clon fase05-anomalias) -----

// ----- FLUJOS Y LIQUIDEZ (clon fase05-flujos-liquidez) -----

// ----- CALENDARIO MACRO (clon fase05-calendario-macro) -----

