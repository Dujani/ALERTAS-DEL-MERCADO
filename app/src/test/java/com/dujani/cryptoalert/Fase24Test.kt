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
