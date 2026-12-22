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

import org.junit.Assert.assertTrue
import org.junit.Test

class Fase22Test {
    @Test
    fun especificacionDeDistribucionDeLas21Pantallas() {
        val claves = listOf(
            "RADAR", "NOTICIAS", "ALERTAS", "OPORTUNIDADES", "RIESGOS",
            "INTERMERCADO", "IA", "MERCADOS", "TODO_MERCADO", "FLUJOS",
            "BALLENAS", "CALENDARIO", "SIMULADOR", "HISTORIAL",
            "EVALUACION", "INFORMES", "FUENTES", "VIGILANCIA",
            "CONSOLIDACION", "AJUSTES", "SECCIONES", "DETALLE_ACTIVO"
        )
        claves.forEach { clave ->
            val e = espec22(clave)
            assertTrue(clave, e.columnasRejilla in 1..3)
            assertTrue(clave, e.iconoDp in 28..44)
            assertTrue(clave, e.separacionDp in 6..12)
        }
        // Mercados y Radar van en filas densas de una columna, como
        // su lámina; Secciones e Informes en rejilla de tres.
        assertTrue(espec22("MERCADOS").filaDensa)
        assertTrue(espec22("SECCIONES").columnasRejilla == 3)
    }
}
