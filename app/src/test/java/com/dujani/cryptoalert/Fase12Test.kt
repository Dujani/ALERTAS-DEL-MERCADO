package com.dujani.cryptoalert

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*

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
