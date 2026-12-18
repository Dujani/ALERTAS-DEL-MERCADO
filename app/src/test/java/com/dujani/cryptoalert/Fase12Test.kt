package com.dujani.cryptoalert

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

// Fase 12: tokens exactos del ejemplo (styles/tokens.css) en el motor.
class Fase12Test {
    @Test fun tokensDelEjemplo() {
        assertEquals(Color(0xFF050A14), MotorDiseno.fondo)
        assertEquals(Color(0xFF060D1A), MotorDiseno.fondoAlto)
        assertEquals(Color(0xFF0A1526), MotorDiseno.tarjeta)
        assertEquals(Color(0xFF0D2034), MotorDiseno.chipFondo)
        assertEquals(Color(0xFF27506D), MotorDiseno.chipBorde)
        assertEquals(Color(0xFF1ED8FF), MotorDiseno.cian)
        assertEquals(Color(0xFF6FDCFF), MotorDiseno.cianSuave)
        assertEquals(Color(0xFF3D8BFF), MotorDiseno.azul)
        assertEquals(Color(0xFF22E06B), MotorDiseno.verde)
        assertEquals(Color(0xFFFF3B4E), MotorDiseno.rojo)
        assertEquals(Color(0xFFFF9F1A), MotorDiseno.ambar)
        assertEquals(Color(0xFFF5D90A), MotorDiseno.amarillo)
        assertEquals(Color(0xFFA45BFF), MotorDiseno.violeta)
        assertEquals(Color(0xFFC7D6E6), MotorDiseno.texto2)
        assertEquals(Color(0xFF8EA4BA), MotorDiseno.textoSuave)
        assertEquals(14.dp, MotorDiseno.radioTarjeta)
        assertEquals(9.dp, MotorDiseno.radioChip)
        assertEquals(12.dp, MotorDiseno.radioBoton)
    }
}
