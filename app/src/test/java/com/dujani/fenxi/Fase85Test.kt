// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.diseno.BotonesCabecera85Core
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase85Test {
    @Test fun botonesGrisMateComoPlaca() {
        assertEquals(0.5f, BotonesCabecera85Core.texturaAlpha, 0.001f)
        assertEquals(0f, BotonesCabecera85Core.bandaBlancaBrillante, 0.001f)
    }
    @Test fun nombreYPaqueteFenxi() {
        assertEquals("FĒNXĪ", com.dujani.fenxi.ajustes.TemaAjustesCore.nombreApp)
    }
    @Test fun cabeceraNeonYEspacio20() {
        assertEquals(0.20f, BotonesCabecera85Core.espacioCabeceraFraccion, 0.001f)
        assertTrue(BotonesCabecera85Core.neonCabecera.size >= 3)
        assertTrue(BotonesCabecera85Core.espacioCabeceraDp > 0f)
    }
}
