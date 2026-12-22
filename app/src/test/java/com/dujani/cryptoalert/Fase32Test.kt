package com.dujani.cryptoalert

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
