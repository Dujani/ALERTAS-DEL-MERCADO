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
