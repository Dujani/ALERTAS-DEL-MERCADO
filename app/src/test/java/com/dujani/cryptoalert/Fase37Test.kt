package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Test

class Fase37Test {
    @Test fun inventario() {
        assertEquals(5, IMAGENES_FASE37.size)
        assertEquals("fase01-inicio", IMAGENES_FASE37.first())
    }
    @Test fun hitos() {
        assertEquals("+5 MINUTOS", etiquetaHito37(5))
        assertEquals("+60 MINUTOS", etiquetaHito37(60))
        assertEquals("+4 HORAS", etiquetaHito37(240))
        assertEquals("+24 HORAS", etiquetaHito37(1440))
    }
}
