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

class Fase81Test {
    @Test fun passwordLocal32ConClases() {
        repeat(20) {
            val p = MotorInterno.generarPassword81()
            assertEquals(32, p.length)
            assertTrue(p.any { it.isUpperCase() })
            assertTrue(p.any { it.isLowerCase() })
            assertTrue(p.any { it.isDigit() })
            assertTrue(p.any { !it.isLetterOrDigit() })
        }
    }

    @Test fun extraeTokenYClaveUnificada() {
        // Formas reales verificadas ejecutando server.mjs:
        // setup -> {"token":...,"email":...}
        // settings/api-key -> {"apiKey":...}
        assertEquals("abc", MotorInterno.extraerToken81(
            """{"token":"abc","email":"dujani@example.com"}"""))
        assertEquals("xyz", MotorInterno.extraerToken81(
            """{"data":{"accessToken":"xyz"}}"""))
        assertNull(MotorInterno.extraerToken81(
            """{"error":{"message":"Invalid API key"}}"""))
        assertEquals("clave-1", MotorInterno.extraerApiKey81(
            """{"apiKey":"clave-1"}"""))
        assertNull(MotorInterno.extraerApiKey81(
            """{"error":{"message":"Authentication required"}}"""))
    }
}
