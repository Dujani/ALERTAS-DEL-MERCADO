package com.dujani.cryptoalert

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

// Tokens del motor: fase 12 ejemplo, sustituidos por OMEGA 300 en fase 14.
class Fase12Test {
    @Test fun tokensDelEjemplo() {
        assertEquals(Color(0xFF000000), MotorDiseno.fondo)
        assertEquals(Color(0xFF000000), MotorDiseno.fondoAlto)
        assertEquals(Color(0xFF000000), MotorDiseno.tarjeta)
        assertEquals(Color(0xFF000000), MotorDiseno.chipFondo)
        assertEquals(Color(0xFF48A9E8), MotorDiseno.chipBorde)
        assertEquals(Color(0xFF48A9E8), MotorDiseno.cian)
        assertEquals(Color(0xFF48A9E8), MotorDiseno.cianSuave)
        assertEquals(Color(0xFF48A9E8), MotorDiseno.azul)
        assertEquals(Color(0xFF36D17A), MotorDiseno.verde)
        assertEquals(Color(0xFFF05B61), MotorDiseno.rojo)
        assertEquals(Color(0xFFF2B84B), MotorDiseno.ambar)
        assertEquals(Color(0xFFF2B84B), MotorDiseno.amarillo)
        assertEquals(Color(0xFF48A9E8), MotorDiseno.violeta)
        assertEquals(Color(0xFF9AA8B6), MotorDiseno.texto2)
        assertEquals(Color(0xFF9AA8B6), MotorDiseno.textoSuave)
        assertEquals(8.dp, MotorDiseno.radioTarjeta)
        assertEquals(4.dp, MotorDiseno.radioChip)
        assertEquals(5.dp, MotorDiseno.radioBoton)
    }
}
