// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase69Test {
    @Test fun en50QuedaComoEstaba() {
        assertEquals(0f, Fase69Core.extra69(50), 0.001f)
        assertEquals(11f, Fase69Core.relleno69(11f, 50), 0.001f)
        assertEquals(46f, Fase69Core.altoIcono69(46f, 50), 0.001f)
    }

    @Test fun en100CadaContornoMasAltoDeVerdad() {
        // 14 dp por lado: una placa gana 28 dp de alto.
        assertEquals(25f, Fase69Core.relleno69(11f, 100), 0.001f)
        assertTrue(Fase69Core.relleno69(7f, 100) > 7f)
        assertTrue(Fase69Core.altoIcono69(46f, 100) > 46f)
    }

    @Test fun en0MenorAlturaSinCortarTexto() {
        assertEquals(2f, Fase69Core.relleno69(11f, 0), 0.001f)
        assertEquals(2f, Fase69Core.relleno69(4f, 0), 0.001f)
        assertTrue(Fase69Core.altoIcono69(46f, 0) < 46f)
        assertTrue(Fase69Core.altoIcono69(46f, 0) >= 46f * 0.6f)
    }

    @Test fun monotonoYSinSalirDeRango() {
        var anterior = -1f
        for (v in 0..100 step 5) {
            val r = Fase69Core.relleno69(11f, v)
            assertTrue(r >= anterior); anterior = r
        }
        assertEquals(Fase69Core.extra69(0), Fase69Core.extra69(-30), 0.001f)
        assertEquals(Fase69Core.extra69(100), Fase69Core.extra69(500), 0.001f)
    }

    @Test fun inventarioCubreMenusYSubmenus() {
        assertTrue(Fase69Core.contornos69.contains("menus y submenus"))
        assertTrue(Fase69Core.contornos69.size >= 12)
    }
}
