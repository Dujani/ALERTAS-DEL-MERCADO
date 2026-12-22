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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase31Test {
    @Test
    fun ordenReferenciaCuatroPantallas() {
        assertEquals(
            listOf(
                "titulo", "buscador", "filtros", "estados",
                "acontecimientos", "declaraciones", "alertas"
            ),
            ORDEN_FASE31["NOTICIAS"]
        )
        assertEquals("estado", ORDEN_FASE31["VIGILANCIA"]?.get(1))
        assertEquals("tarjeta-analisis", ORDEN_FASE31["IA"]?.get(1))
        assertEquals("precision", ORDEN_FASE31["EVALUACION"]?.get(1))
    }

    @Test
    fun evaluacionSinPanelDuplicado() {
        assertFalse(mostrarPanelDuplicado28(Seccion.EVALUACION))
        assertFalse(mostrarPanelDuplicado28(Seccion.ALERTAS)) // fase37
    }

    @Test
    fun maquetaTraeAnalisisYCasosCerrados() {
        val e = estadoEjemploCaptura()
        assertEquals(72, e.iaAnalisis?.confianza)
        assertEquals(3, e.iaAnalisis?.evidencias?.size)
        assertEquals(4, e.seguimientos.size)
        assertTrue(e.seguimientos.all { it.variacionDesdeAlerta != null })
        val casos = casosDesdeAlertas(e.alertas, e.seguimientos) { it }
        assertEquals(4, resumirCasos(casos).cerrados)
    }
}
