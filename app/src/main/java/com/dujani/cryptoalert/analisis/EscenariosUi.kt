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
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// ---------- Fase 8 UI: clon de fase08-*.webp ----------
// Fase 22: filas densas badge/mini-velas, TrioStats22,
// Subtarjetas22 Evidencias|Invalidación, Rejilla22 de 3 col
// en Simulador/Informes y BarraSegmentada22 de niveles.
// Escenarios (ALCISTA/NEUTRAL/BAJISTA con PROBABILIDAD estimada,
// Evidencias, Invalidación y Objetivo), Oportunidades y Riesgos con
// SCORE/RIESGO y mini-velas, Simulador (Parámetros, Capital, Riesgo
// Conservador/Moderado/Agresivo, Horizonte, Resultado por escenario,
// Ejecutar simulación) e Informes y memoria histórica (DIARIO/
// SEMANAL/IA, Historial de escenarios, Investigación profunda,
// Iniciar investigación). Datos reales; la imagen es concepto.

private fun defsConPrecio(state: UiState): List<AssetDef> {
    val extra = state.ajustes.seguidosExtraDefs()
    return (ACTIVOS + extra).distinctBy { it.id }
        .filter { state.quotes.containsKey(it.id) }
}

private fun cierresDe(state: UiState, assetId: String): List<Double> =
    state.series.firstOrNull { it.assetId == assetId }
        ?.puntos?.sortedBy { it.diaEn }?.map { it.cierre } ?: emptyList()

private fun expedientesDe(state: UiState, def: AssetDef): List<Expediente> =
    state.expedientes.filter { e ->
        def.id in e.activos || def.simbolo in e.activos
    }

private fun puntuaciones(state: UiState): List<PuntuacionActivo> =
    defsConPrecio(state).mapNotNull { def ->
        val q = state.quotes[def.id] ?: return@mapNotNull null
        puntuarActivo(def, q, cierresDe(state, def.id), expedientesDe(state, def).size)
    }

// ---------- Simulador ----------

// ---------- Informes, memoria e investigación ----------

