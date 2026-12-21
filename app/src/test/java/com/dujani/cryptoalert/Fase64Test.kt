package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase64Test {
    @Test fun sparkDeFilaConAnchoFijo() {
        // Causa tarjetas altas: fillMaxWidth dentro de Row.
        assertEquals(92, Fase64Core.anchoSparkFilaDp)
        assertEquals(38, Fase64Core.altoSparkDp)
        assertTrue(Fase64Core.anchoSparkFilaDp in 60..140)
    }
    @Test fun radarVerdeTerceraImagen() {
        assertEquals(0xFF39FF6AL, Fase64Core.verdeRadar)
        assertEquals(2, Fase64Core.puntos.size)
    }
}
