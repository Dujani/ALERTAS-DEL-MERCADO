package com.dujani.cryptoalert

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase49Test {
    @Test fun colorSegunBarra() {
        assertEquals(Color(0xFFF05B61), colorMiedo49(14))
        assertEquals(Color(0xFFF2B84B), colorMiedo49(50))
        assertEquals(Color(0xFF36D17A), colorMiedo49(90))
    }
    @Test fun iconoAutomatico49() {
        assertTrue(iconoActivo49("NVDA").ojoNvidia)
        assertTrue(iconoActivo49("NVIDIA").ojoNvidia)
        assertEquals(Color(0xFF76B900), iconoActivo49("NVDA").color)
        assertEquals("₮", iconoActivo49("USDT").glifo)
        assertEquals("₿", iconoActivo49("BTC/USDT").glifo)
    }
    @Test fun barrasRojoVerde49() {
        assertEquals(Color(0xFFF05B61), colorBarra49(false))
        assertEquals(Color(0xFF36D17A), colorBarra49(true))
    }
    @Test fun puntos49() {
        assertEquals(10, Fase49Core.puntos.size)
        assertTrue(Fase49Core.puntos.all { it == it.uppercase() })
    }
}
