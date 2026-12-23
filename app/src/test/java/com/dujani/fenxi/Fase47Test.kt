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
        // Fase 98: 048 borrado de Ajustes por orden de Dujani.
        assertEquals(56, IndustrialRetrofuturistaCore.pantallas.size)
        assertEquals((1..57).map { "%03d".format(it) }.toSet() - "048",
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
