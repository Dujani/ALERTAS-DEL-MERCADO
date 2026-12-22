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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class Fase47Test {
    @Test fun tokensIndustrialesExactosDelPrompt() {
        assertEquals(Color(0xFF000000), IndustrialRetrofuturistaCore.fondo)
        assertEquals(Color(0xFF000000), IndustrialRetrofuturistaCore.fondoSecundario)
        assertEquals(Color(0xFF000000), IndustrialRetrofuturistaCore.superficieElevada)
        assertEquals(Color(0xFF000000), IndustrialRetrofuturistaCore.metalOscuro)
        assertEquals(Color(0xFF394552), IndustrialRetrofuturistaCore.bordeMetalico)
        assertEquals(Color(0xFF566575), IndustrialRetrofuturistaCore.biselIluminado)
        assertEquals(Color(0xFFE7EDF3), IndustrialRetrofuturistaCore.texto)
        assertEquals(Color(0xFF9AA8B6), IndustrialRetrofuturistaCore.textoSecundario)
        assertEquals(Color(0xFF36D17A), IndustrialRetrofuturistaCore.verdeEstado)
        assertEquals(Color(0xFFF2B84B), IndustrialRetrofuturistaCore.ambarAdvertencia)
        assertEquals(Color(0xFFF05B61), IndustrialRetrofuturistaCore.rojoCritico)
        assertEquals(Color(0xFF48A9E8), IndustrialRetrofuturistaCore.azulTecnico)
    }

    @Test fun tresCondicionesEInventario48SinPerderFunciones() {
        assertEquals(3, IndustrialRetrofuturistaCore.condiciones.size)
        assertEquals(57, IndustrialRetrofuturistaCore.pantallas.size)
        assertEquals((1..57).map { "%03d".format(it) }.toSet(),
            IndustrialRetrofuturistaCore.pantallas.map { it.numero }.toSet())
        assertEquals(8, ApartadosCore.apartados.size)
        assertTrue(IndustrialRetrofuturistaCore.salio.any { it.contains("cobre") })
        assertTrue(IndustrialRetrofuturistaCore.entro.any { it.contains("tokens globales") })
    }

    @Test fun contrasteTextoPrincipalSobreFondo() {
        fun lum(c: Color): Double {
            fun f(v: Float) = if (v <= .03928f) v / 12.92
                else ((v + .055) / 1.055).pow(2.4)
            return .2126 * f(c.red) + .7152 * f(c.green) + .0722 * f(c.blue)
        }
        val ratio = (lum(IndustrialRetrofuturistaCore.texto) + .05) /
            (lum(IndustrialRetrofuturistaCore.fondo) + .05)
        assertTrue("contraste $ratio", ratio > 12.0)
    }
}
