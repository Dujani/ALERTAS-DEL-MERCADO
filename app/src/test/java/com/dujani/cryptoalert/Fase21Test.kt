package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase21Test {
    @Test
    fun ordenDeCuerpoDeLas21PantallasYSubpantallas() {
        val claves = listOf(
            "RADAR", "NOTICIAS", "ALERTAS", "OPORTUNIDADES", "RIESGOS",
            "INTERMERCADO", "IA", "MERCADOS", "TODO_MERCADO", "FLUJOS",
            "BALLENAS", "CALENDARIO", "SIMULADOR", "HISTORIAL",
            "EVALUACION", "INFORMES", "FUENTES", "VIGILANCIA",
            "CONSOLIDACION", "AJUSTES", "SECCIONES", "DETALLE_ACTIVO"
        )
        claves.forEach { clave ->
            val orden = ordenCuerpo21(clave)
            assertTrue(clave, orden.size >= 2)
            assertTrue(clave, orden.all { it.isNotBlank() })
            assertEquals(clave, orden.size, orden.distinct().size)
        }
    }

    @Test
    fun ordenComoLaReferenciaEnPantallasClave() {
        assertEquals("Resumen", ordenCuerpo21("RADAR").first())
        assertEquals("Reglas", ordenCuerpo21("ALERTAS").first())
        assertEquals("Grafo", ordenCuerpo21("INTERMERCADO").first())
        assertEquals("Movimientos grandes", ordenCuerpo21("BALLENAS").first())
        assertEquals("Precio", ordenCuerpo21("DETALLE_ACTIVO").first())
    }
}
