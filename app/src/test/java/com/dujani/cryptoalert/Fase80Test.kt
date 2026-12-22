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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase80Test {
    @Test fun claveMotorEsHexDe64() {
        val clave = MotorInterno.claveHex80(ByteArray(32) { it.toByte() })
        assertEquals(64, clave.length)
        assertTrue(MotorInterno.claveValida80(clave))
        // La Base64 de 44 de la fase 78 cerraba el motor.
        assertFalse(MotorInterno.claveValida80("A".repeat(44)))
        assertFalse(MotorInterno.claveValida80(null))
        assertFalse(MotorInterno.claveValida80("z".repeat(64)))
    }

    @Test fun unSoloPuerto3002() {
        assertEquals(3002, MotorInterno.PUERTO78)
        assertEquals("http://127.0.0.1:3002", MotorInterno.BASE78)
        assertEquals(MotorInterno.BASE78,
            InstalacionFreellmapiCore.URL_FREELLMAPI_LOCAL)
    }
}
