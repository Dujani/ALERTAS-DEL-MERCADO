package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase56Test {
    @Test fun clasificacionGratuidadHonesta() {
        val porId = Fase55Apis.catalogo.associateBy { it.id }
        assertEquals(Fase56Apis.Gratuidad.SIN_CLAVE,
            Fase56Apis.gratuidad(porId.getValue("kraken")).first)
        assertEquals(Fase56Apis.Gratuidad.PAGO,
            Fase56Apis.gratuidad(porId.getValue("nansen")).first)
        assertEquals(Fase56Apis.Gratuidad.DESCONOCIDO,
            Fase56Apis.gratuidad(porId.getValue("lookonchain")).first)
        assertTrue(Fase55Apis.catalogo.count { Fase56Apis.esGratuita(it) } >= 15)
    }
    @Test fun ahorroPotencialEsEstimacion() {
        val a = Fase56Apis.ahorro(100.0, 80)
        assertEquals(80.0, a.mensual, 0.001)
        assertEquals(960.0, a.anual, 0.001)
        assertEquals(0.0, Fase56Apis.ahorro(-5.0, 150).mensual, 0.001)
        assertEquals(100, Fase56Apis.ahorro(10.0, 150).equivalencia)
    }
}
