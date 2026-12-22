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
