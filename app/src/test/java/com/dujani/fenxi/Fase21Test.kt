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
