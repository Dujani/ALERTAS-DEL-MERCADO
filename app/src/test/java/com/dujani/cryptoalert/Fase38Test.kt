package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase38Test {
    @Test fun inventario() {
        assertEquals(8, IMAGENES_FASE38.size)
        assertEquals("fase01-inicio", IMAGENES_FASE38.first())
    }
    @Test fun proporcionesCompactas() {
        assertTrue(RADAR_ALTO38 < 262)
        assertTrue(VELOCIMETRO_ALTO38 < 150)
    }
}
