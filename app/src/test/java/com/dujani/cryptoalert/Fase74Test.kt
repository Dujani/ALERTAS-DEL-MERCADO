// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import androidx.compose.ui.graphics.Color

class Fase74Test {
    @Test fun selectorUniversoTodosLosMercados() {
        val u = Fase71SelectorCore.universo71()
        assertTrue(u.size > 50)
        assertEquals(u.size, u.distinctBy { it.second.id }.size)
        assertTrue(Fase71SelectorCore.filtrar71(u, "", "BTC")
            .any { it.second.simbolo == "BTC" })
    }
    @Test fun fondoNegroTodaLaApp() {
        assertEquals(Color(0xFF000000), Fase47Core.fondo)
        assertEquals(Color(0xFF000000), Fase47Core.metalOscuro)
        assertEquals(Color(0xFF000000),
            Fase73Industrial.esquemaIndustrial73().background)
        assertEquals(Color(0xFF000000),
            Fase73Industrial.esquemaIndustrial73().surface)
    }
    @Test fun alturaContornosTodas() {
        assertEquals(11f, Fase69Core.relleno69(11f, 50), 0.001f)
        assertTrue(Fase69Core.relleno69(11f, 100) > 25f)
        assertTrue(Fase69Core.relleno69(11f, 0) < 11f)
        assertTrue(Fase68Core.altura68(58f, 100) > 58f)
    }
}
