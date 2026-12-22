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
