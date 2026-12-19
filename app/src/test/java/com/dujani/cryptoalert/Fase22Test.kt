package com.dujani.cryptoalert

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
