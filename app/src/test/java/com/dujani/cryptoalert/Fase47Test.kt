package com.dujani.cryptoalert

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class Fase47Test {
    @Test fun tokensIndustrialesExactosDelPrompt() {
        assertEquals(Color(0xFF000000), Fase47Core.fondo)
        assertEquals(Color(0xFF000000), Fase47Core.fondoSecundario)
        assertEquals(Color(0xFF000000), Fase47Core.superficieElevada)
        assertEquals(Color(0xFF000000), Fase47Core.metalOscuro)
        assertEquals(Color(0xFF394552), Fase47Core.bordeMetalico)
        assertEquals(Color(0xFF566575), Fase47Core.biselIluminado)
        assertEquals(Color(0xFFE7EDF3), Fase47Core.texto)
        assertEquals(Color(0xFF9AA8B6), Fase47Core.textoSecundario)
        assertEquals(Color(0xFF36D17A), Fase47Core.verdeEstado)
        assertEquals(Color(0xFFF2B84B), Fase47Core.ambarAdvertencia)
        assertEquals(Color(0xFFF05B61), Fase47Core.rojoCritico)
        assertEquals(Color(0xFF48A9E8), Fase47Core.azulTecnico)
    }

    @Test fun tresCondicionesEInventario48SinPerderFunciones() {
        assertEquals(3, Fase47Core.condiciones.size)
        assertEquals(57, Fase47Core.pantallas.size)
        assertEquals((1..57).map { "%03d".format(it) }.toSet(),
            Fase47Core.pantallas.map { it.numero }.toSet())
        assertEquals(8, Fase46Core.apartados.size)
        assertTrue(Fase47Core.salio.any { it.contains("cobre") })
        assertTrue(Fase47Core.entro.any { it.contains("tokens globales") })
    }

    @Test fun contrasteTextoPrincipalSobreFondo() {
        fun lum(c: Color): Double {
            fun f(v: Float) = if (v <= .03928f) v / 12.92
                else ((v + .055) / 1.055).pow(2.4)
            return .2126 * f(c.red) + .7152 * f(c.green) + .0722 * f(c.blue)
        }
        val ratio = (lum(Fase47Core.texto) + .05) /
            (lum(Fase47Core.fondo) + .05)
        assertTrue("contraste $ratio", ratio > 12.0)
    }
}
