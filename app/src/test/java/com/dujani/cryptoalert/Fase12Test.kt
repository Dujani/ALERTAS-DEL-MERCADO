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
        assertEquals(Color(0xFF04101E), MotorDiseno.tarjeta)
        assertEquals(Color(0xFF0B354B), MotorDiseno.chipFondo)
        assertEquals(Color(0xFF2586A4), MotorDiseno.chipBorde)
        assertEquals(Color(0xFF35EAFF), MotorDiseno.cian)
        assertEquals(Color(0xFFC9FAFF), MotorDiseno.cianSuave)
        assertEquals(Color(0xFF3D8BFF), MotorDiseno.azul)
        assertEquals(Color(0xFF35FF9D), MotorDiseno.verde)
        assertEquals(Color(0xFFFF4267), MotorDiseno.rojo)
        assertEquals(Color(0xFFFFB447), MotorDiseno.ambar)
        assertEquals(Color(0xFFF5D90A), MotorDiseno.amarillo)
        assertEquals(Color(0xFF8C74FF), MotorDiseno.violeta)
        assertEquals(Color(0xFFC9FAFF), MotorDiseno.texto2)
        assertEquals(Color(0xFF7392A8), MotorDiseno.textoSuave)
        assertEquals(8.dp, MotorDiseno.radioTarjeta)
        assertEquals(4.dp, MotorDiseno.radioChip)
        assertEquals(5.dp, MotorDiseno.radioBoton)
    }
}
