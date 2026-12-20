package com.dujani.cryptoalert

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
        assertEquals(72, a.miedoCodicia?.valor)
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
