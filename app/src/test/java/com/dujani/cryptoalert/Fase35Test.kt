package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Test

class Fase35Test {
    @Test
    fun ordenInicioComoLaImagen() {
        assertEquals(
            listOf(
                "CABECERA", "FASE1_INICIO", "RADAR_DE_MERCADO",
                "MIEDO_Y_CODICIA", "INDICADORES_DE_ACTIVOS", "NAVEGACION"
            ),
            INICIO35_ORDEN
        )
        assertEquals(listOf("BTC", "ETH", "ORO", "NASDAQ"), INICIO35_ACTIVOS)
    }

    @Test
    fun senalesRealesDelRadar() {
        val (total, alcistas, bajistas) =
            senalesRadar35(listOf(2.84, 1.67, 0.42, -0.73, -1.8, 2.4))
        assertEquals(6, total)
        assertEquals(4, alcistas)
        assertEquals(2, bajistas)
    }

    @Test
    fun etiquetasMiedoComoLaReferencia() {
        assertEquals("AVARICIA MODERADA" to "NEUTRAL", etiquetaMiedo35(68))
        assertEquals("NEUTRAL-ALCISTA", chipMiedo35(68))
        assertEquals("MIEDO EXTREMO", chipMiedo35(10))
    }
}
