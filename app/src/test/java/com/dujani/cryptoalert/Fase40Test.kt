package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase40Test {
    @Test fun inventario48() {
        assertEquals(48, Fase40Core.pantallas200.size)
        assertEquals("001-inicio", Fase40Core.pantallas200.first())
        assertEquals("048-marca-botones-extra", Fase40Core.pantallas200.last())
        assertTrue(Fase40Core.entro.isNotEmpty())
    }
}
