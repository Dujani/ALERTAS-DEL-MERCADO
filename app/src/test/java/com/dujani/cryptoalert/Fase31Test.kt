package com.dujani.cryptoalert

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
