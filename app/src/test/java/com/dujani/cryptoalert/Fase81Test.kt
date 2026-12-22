// © 2026 Dujani. Todos los derechos reservados.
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
