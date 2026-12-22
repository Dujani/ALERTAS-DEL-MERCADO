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

class Fase20Test {
    @Test
    fun titulosDeTodasLasPantallasReconstruidas() {
        val claves = listOf(
            "RADAR", "NOTICIAS", "ALERTAS", "OPORTUNIDADES", "RIESGOS",
            "INTERMERCADO", "IA", "MERCADOS", "TODO_MERCADO", "FLUJOS",
            "BALLENAS", "CALENDARIO", "SIMULADOR", "HISTORIAL",
            "EVALUACION", "INFORMES", "FUENTES", "VIGILANCIA",
            "CONSOLIDACION", "AJUSTES", "SECCIONES"
        )
        claves.forEach { clave ->
            assertTrue(clave, tituloFase20(clave).isNotBlank())
            assertTrue(clave, subtituloFase20(clave).isNotBlank())
        }
        assertEquals("RADAR MUNDIAL", tituloFase20("RADAR"))
        assertEquals("FLUJOS DE CAPITAL", tituloFase20("FLUJOS"))
        assertEquals("CALENDARIO ECONÓMICO", tituloFase20("CALENDARIO"))
    }

    @Test
    fun nivelDeRiesgoDesdeVariacionesReales() {
        assertEquals(0, nivelRiesgo20(emptyList()))
        assertEquals(0, nivelRiesgo20(listOf(0.0, 0.0)))
        assertTrue(nivelRiesgo20(listOf(5.0, -5.0)) >= 65)
        assertEquals(100, nivelRiesgo20(listOf(50.0)))
    }

    @Test
    fun etiquetasDeNivelComoLaLamina() {
        assertEquals("CRÍTICO", etiquetaNivel20(92))
        assertEquals("ALTO", etiquetaNivel20(78))
        assertEquals("MODERADO", etiquetaNivel20(64))
        assertEquals("BAJO", etiquetaNivel20(20))
    }
}
