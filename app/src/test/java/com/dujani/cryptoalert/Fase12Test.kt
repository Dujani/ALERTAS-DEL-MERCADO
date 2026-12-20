package com.dujani.cryptoalert

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

// Tokens del motor: fase 12 ejemplo, sustituidos por OMEGA 300 en fase 14.
class Fase12Test {
    @Test fun tokensDelEjemplo() {
        assertEquals(Color(0xFF01040B), MotorDiseno.fondo)
        assertEquals(Color(0xFF020A14), MotorDiseno.fondoAlto)
        assertEquals(Color(0xFF1A0D07), MotorDiseno.tarjeta)
        assertEquals(Color(0xFF3F2019), MotorDiseno.chipFondo)
        assertEquals(Color(0xFFE88434), MotorDiseno.chipBorde)
        assertEquals(Color(0xFFE88434), MotorDiseno.cian)
        assertEquals(Color(0xFFE88434), MotorDiseno.cianSuave)
        assertEquals(Color(0xFFE88434), MotorDiseno.azul)
        assertEquals(Color(0xFF35FF9D), MotorDiseno.verde)
        assertEquals(Color(0xFFFF4267), MotorDiseno.rojo)
        assertEquals(Color(0xFFFFB447), MotorDiseno.ambar)
        assertEquals(Color(0xFFF5D90A), MotorDiseno.amarillo)
        assertEquals(Color(0xFFE88434), MotorDiseno.violeta)
        assertEquals(Color(0xFFE88434), MotorDiseno.texto2)
        assertEquals(Color(0xFFE88434), MotorDiseno.textoSuave)
        assertEquals(8.dp, MotorDiseno.radioTarjeta)
        assertEquals(4.dp, MotorDiseno.radioChip)
        assertEquals(5.dp, MotorDiseno.radioBoton)
    }
}
