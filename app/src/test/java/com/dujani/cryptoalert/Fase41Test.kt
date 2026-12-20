package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase41Test {
    @Test fun inventario48() {
        assertEquals(48, Fase41Core.pantallasCobre.size)
        assertEquals("001-inicio", Fase41Core.pantallasCobre.first())
        assertEquals("048-marca-botones-extra", Fase41Core.pantallasCobre.last())
        assertTrue(Fase41Core.entro.isNotEmpty())
    }
}
