// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase81Test {
    @Test fun passwordLocal32ConClases() {
        repeat(20) {
            val p = MotorInterno78.generarPassword81()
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
        assertEquals("abc", MotorInterno78.extraerToken81(
            """{"token":"abc","email":"dujani@example.com"}"""))
        assertEquals("xyz", MotorInterno78.extraerToken81(
            """{"data":{"accessToken":"xyz"}}"""))
        assertNull(MotorInterno78.extraerToken81(
            """{"error":{"message":"Invalid API key"}}"""))
        assertEquals("clave-1", MotorInterno78.extraerApiKey81(
            """{"apiKey":"clave-1"}"""))
        assertNull(MotorInterno78.extraerApiKey81(
            """{"error":{"message":"Authentication required"}}"""))
    }
}
