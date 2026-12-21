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
    @Test fun puntos49() {
        assertEquals(6, Fase49Core.puntos.size)
        assertTrue(Fase49Core.puntos.all { it == it.uppercase() })
    }
}
