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
