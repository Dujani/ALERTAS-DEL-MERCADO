// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase80Test {
    @Test fun claveMotorEsHexDe64() {
        val clave = MotorInterno78.claveHex80(ByteArray(32) { it.toByte() })
        assertEquals(64, clave.length)
        assertTrue(MotorInterno78.claveValida80(clave))
        // La Base64 de 44 de la fase 78 cerraba el motor.
        assertFalse(MotorInterno78.claveValida80("A".repeat(44)))
        assertFalse(MotorInterno78.claveValida80(null))
        assertFalse(MotorInterno78.claveValida80("z".repeat(64)))
    }

    @Test fun unSoloPuerto3002() {
        assertEquals(3002, MotorInterno78.PUERTO78)
        assertEquals("http://127.0.0.1:3002", MotorInterno78.BASE78)
        assertEquals(MotorInterno78.BASE78,
            Fase62Core.URL_FREELLMAPI_LOCAL)
    }
}
