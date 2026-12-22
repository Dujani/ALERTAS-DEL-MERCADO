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
