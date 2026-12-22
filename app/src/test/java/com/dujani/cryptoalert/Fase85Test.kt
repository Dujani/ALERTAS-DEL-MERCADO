// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import com.dujani.cryptoalert.diseno.BotonesCabecera85Core
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase85Test {
    @Test fun botonesGrisMateComoPlaca() {
        assertEquals(0.5f, BotonesCabecera85Core.texturaAlpha, 0.001f)
        assertEquals(0f, BotonesCabecera85Core.bandaBlancaBrillante, 0.001f)
    }
    @Test fun cabeceraNeonYEspacio20() {
        assertEquals(0.20f, BotonesCabecera85Core.espacioCabeceraFraccion, 0.001f)
        assertTrue(BotonesCabecera85Core.neonCabecera.size >= 3)
        assertTrue(BotonesCabecera85Core.espacioCabeceraDp > 0f)
    }
}
