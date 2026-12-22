// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase32Test {
    @Test
    fun densidadNoticiasEvaluacion() {
        assertEquals(
            "estados-una-fila", DENSIDAD_FASE32["NOTICIAS"]?.get(3)
        )
        assertEquals(
            "tarjeta-grafico-fuentes", DENSIDAD_FASE32["NOTICIAS"]?.get(4)
        )
        assertEquals(
            "precision-hexagono", DENSIDAD_FASE32["EVALUACION"]?.get(1)
        )
        // Pestañas conservadas al final, no entre precisión y periodos.
        assertEquals("pestanas", DENSIDAD_FASE32["EVALUACION"]?.last())
    }

    @Test
    fun estadosCabenEnUnaFila() {
        val visibles = EstadoVerificacion.entries
            .filter { it != EstadoVerificacion.DESMENTIDA }
        assertEquals(4, visibles.size)
        assertEquals(
            "Parcialmente confirmada",
            etiquetaEstadoCorta32(EstadoVerificacion.PARCIAL)
        )
        // La etiqueta larga recibe más peso que las cortas.
        assertTrue(
            pesoEstado32(EstadoVerificacion.PARCIAL) >
                pesoEstado32(EstadoVerificacion.CONFIRMADA)
        )
    }
}
