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
