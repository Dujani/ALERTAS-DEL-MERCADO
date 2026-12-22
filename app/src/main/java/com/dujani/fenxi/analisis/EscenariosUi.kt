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

