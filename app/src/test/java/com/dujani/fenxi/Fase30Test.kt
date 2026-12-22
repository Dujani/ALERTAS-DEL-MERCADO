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

class Fase30Test {
    @Test
    fun maquetaDeterminista() {
        val a = estadoEjemploCaptura()
        val b = estadoEjemploCaptura()
        assertEquals(a.quotes, b.quotes)
        assertEquals(a.series, b.series)
        assertEquals(a.expedientes, b.expedientes)
        assertEquals(a.alertas, b.alertas)
        assertEquals(a.anomalias, b.anomalias)
        assertEquals(a.miedoCodicia, b.miedoCodicia)
        assertEquals(AHORA_CAPTURA_30, a.ultimaActualizacion)
        assertEquals(68, a.miedoCodicia?.valor)
        assertEquals(97842.0, a.quotes["btc"]?.precio ?: 0.0, 0.001)
    }

    @Test
    fun relojCapturaFijoSoloEnCaptura() {
        ModoCaptura.activo = true
        try {
            assertEquals(AHORA_CAPTURA_30, ahoraUi30())
            // Antigüedad de Inicio estable: obtenido 12 s antes.
            assertEquals(
                antigüedad(AHORA_CAPTURA_30 - 12_000, AHORA_CAPTURA_30),
                antigüedad(AHORA_CAPTURA_30 - 12_000, ahoraUi30())
            )
        } finally {
            ModoCaptura.activo = false
        }
        assertTrue(ahoraUi30() > AHORA_CAPTURA_30)
        assertEquals(listOf("INICIO", "OPORTUNIDADES"), PANTALLAS_FASE30)
    }
}
