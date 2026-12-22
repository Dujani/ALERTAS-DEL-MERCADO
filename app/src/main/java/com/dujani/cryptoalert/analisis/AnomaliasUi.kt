package com.dujani.cryptoalert.analisis

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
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

