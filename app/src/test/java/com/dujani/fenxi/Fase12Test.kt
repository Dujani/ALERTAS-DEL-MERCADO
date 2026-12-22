// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*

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
