package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase44Test {
    @Test fun detalleYMotores() {
        assertEquals(9, Fase44Core.detalle001.size)
        assertTrue(Fase44Core.motores.any { it.first.contains("AGSL") })
        assertTrue(Fase44Core.entro.any { it.contains("fondo negro") })
        assertTrue(Fase44Core.salio.any { it.contains("planos") })
    }
}
