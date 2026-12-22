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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase24Test {
    @Test
    fun correlacionSeriesIdenticasEsUno() {
        val serie = (1..30).map { 100.0 + it * 1.7 + (it % 3) }
        val c = correlacion24(serie, serie)
        assertTrue(c != null && c > 0.999)
    }

    @Test
    fun correlacionSeriesOpuestasEsNegativa() {
        // Rendimientos opuestos con varianza: correlación negativa.
        val a = (1..30).map { 100.0 + it * 2.0 + (it % 4) * 3.0 }
        val b = (1..30).map { 300.0 - it * 2.0 - (it % 4) * 3.0 }
        val c = correlacion24(a, b)
        assertTrue(c != null && c < 0.0)
    }

    @Test
    fun correlacionSinSerieSuficienteEsNull() {
        assertNull(correlacion24(listOf(1.0, 2.0, 3.0), listOf(1.0, 2.0, 3.0)))
        assertNull(correlacion24(emptyList(), emptyList()))
    }

    @Test
    fun titulosPanelFase24SiguenReferencia() {
        assertEquals("RADAR MUNDIAL", tituloFase20("RADAR"))
        assertEquals("FLUJOS DE CAPITAL", tituloFase20("FLUJOS"))
        assertEquals("CALENDARIO ECONÓMICO", tituloFase20("CALENDARIO"))
        assertEquals("ANÁLISIS IA", tituloFase20("IA"))
    }
}
