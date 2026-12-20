package com.dujani.cryptoalert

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
