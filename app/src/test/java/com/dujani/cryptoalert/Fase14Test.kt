package com.dujani.cryptoalert

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

// Fase 14 OMEGA 300: tokens de la cascada final ultra-futurista.css.
class Fase14Test {
    @Test fun tokensOmega() {
        assertEquals(Color(0xFF01040B), MotorDiseno.fondo)
        assertEquals(Color(0xFF04101E), MotorDiseno.tarjeta)
        assertEquals(Color(0xFF061A2C), MotorDiseno.tarjeta2)
        assertEquals(Color(0xFF09243A), MotorDiseno.superficie3)
        assertEquals(Color(0xFF35EAFF), MotorDiseno.cian)
        assertEquals(Color(0xFFC9FAFF), MotorDiseno.cianSuave)
        assertEquals(Color(0xFF35FF9D), MotorDiseno.verde)
        assertEquals(Color(0xFF8C74FF), MotorDiseno.violeta)
        assertEquals(Color(0xFFFF4267), MotorDiseno.rojo)
        assertEquals(Color(0xFFFFB447), MotorDiseno.ambar)
        assertEquals(13.dp, MotorDiseno.cortePanel)
        assertEquals(36.dp, MotorDiseno.reticulaDp)
    }
    @Test fun corteBiselNoDeforma() {
        assertEquals(13f, corteBisel(400f), 0.001f)
        assertEquals(10f, corteBisel(40f), 0.001f)
        assertEquals(0f, corteBisel(0f), 0.001f)
    }
}
