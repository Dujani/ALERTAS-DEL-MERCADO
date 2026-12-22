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
