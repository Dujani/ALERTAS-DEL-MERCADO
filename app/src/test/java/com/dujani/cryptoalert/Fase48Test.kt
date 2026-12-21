package com.dujani.cryptoalert

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase48Test {
    @Test fun docePuntosYNombreNuevo() {
        assertEquals(12, Fase48Core.puntos.size)
        assertEquals("ALERTAS DEL MERCADO", Fase48Core.nombreApp)
        assertEquals("SEÑALES INTELIGENTES", Fase48Core.subtituloApp)
        assertTrue(Fase48Core.puntos.any { it.contains("SECCIONES") })
    }
    @Test fun seccionesAlCentroEntreSenalesYAlertas() {
        assertEquals(listOf("INICIO", "SEÑALES", "SECCIONES", "ALERTAS", "AJUSTES"),
            Fase48Core.barraInferior)
        assertEquals("043", Fase48Core.destinosBarra[2])
        assertEquals(2, Fase48Core.barraInferior.indexOf("SECCIONES"))
    }
    @Test fun temasContornoYAncho0a100() {
        assertEquals(0.dp, Fase48Core.bordeDp(0))
        assertEquals(2.5.dp, Fase48Core.bordeDp(100))
        assertEquals(0.65f, Fase48Core.escalaControles(0), 0.001f)
        assertEquals(1.35f, Fase48Core.escalaControles(100), 0.001f)
        assertEquals(4, Fase48Core.fuentes.size)
        // Fuera de rango se recorta, nunca rompe.
        assertEquals(2.5.dp, Fase48Core.bordeDp(500))
    }
    @Test fun sinPerderFunciones48() {
        assertTrue(Fase46Core.apartados.flatMap { it.funciones }.size >= 56)
    }
}
