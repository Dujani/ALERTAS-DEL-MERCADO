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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase36Test {
    @Test
    fun organizacionFase35SinMover() {
        assertEquals(
            listOf(
                "CABECERA", "FASE1_INICIO", "RADAR_DE_MERCADO",
                "MIEDO_Y_CODICIA", "INDICADORES_DE_ACTIVOS", "NAVEGACION"
            ),
            INICIO35_ORDEN
        )
    }

    @Test
    fun tokensMedidosDeLaImagen() {
        assertEquals("#000C18", TOKENS36_HEX["fondo"])
        assertEquals("#071826", TOKENS36_HEX["panel"])
        assertTrue(TOKENS36_HEX.values.all { it.matches(Regex("#[0-9A-F]{6}")) })
    }

    @Test
    fun motoresConSitioVisible() {
        assertEquals(4, MOTORES36_DONDE_SE_VEN.size)
        assertTrue(MOTORES36_DONDE_SE_VEN.any { it.first.contains("Filament") })
        assertTrue(MOTORES36_DONDE_SE_VEN.any { it.first.contains("Haze") })
        assertTrue(MOTORES36_DONDE_SE_VEN.any { it.first.contains("AGSL") })
    }
}
