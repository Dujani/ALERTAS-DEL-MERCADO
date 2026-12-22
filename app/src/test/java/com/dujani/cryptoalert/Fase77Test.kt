// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase77Test {
    @Test fun intervalosRealesPorTemporalidad() {
        assertNull(Fase77Core.intervaloKraken77("15S"))
        assertEquals(1, Fase77Core.intervaloKraken77("1M"))
        assertEquals(15, Fase77Core.intervaloKraken77("15M"))
        assertEquals(60, Fase77Core.intervaloKraken77("1H"))
        assertEquals(1440, Fase77Core.intervaloKraken77("1D"))
        assertEquals("15m", Fase77Core.yahoo77("15M")!!.second)
        assertNull(Fase77Core.yahoo77("15S"))
    }

    @Test fun velas15sDesdeOperacionesReales() {
        val json = """{"result":{"XXBTZUSD":[
            ["100.0","0.1",1700000000.0,"b","m",""],
            ["110.0","0.1",1700000005.0,"b","m",""],
            ["105.0","0.1",1700000016.0,"s","m",""]],
            "last":"1"}}"""
        val velas = Fase77Core.velasDesdeOperacionesKraken(json, "15S")
        assertEquals(2, velas.size)
        assertEquals(100.0, velas[0].apertura, 0.0)
        assertEquals(110.0, velas[0].maximo, 0.0)
        assertEquals(105.0, velas[1].cierre, 0.0)
    }

    @Test fun temporalidadesDistintasReconstruyenDistinto() {
        // Serie de 1 minuto real: 1M y 15M no pueden dar lo mismo.
        val base = (0 until 60).map {
            Vela(it * 60_000L, 100.0 + it, 101.0 + it,
                99.0 + it, 100.5 + it) }
        val m1 = Fase77Core.ajustarResolucion77(base, "1M")
        val h4 = Graficos75.reagrupar(base, "4H")
        assertEquals(60, m1.size)
        assertEquals(1, h4.size)
        assertNotEquals(m1.size, h4.size)
    }

    @Test fun velaActivaSeMueveYCierra() {
        val t0 = Graficos75.inicioVela(1_700_000_000_000L, "15M")
        var velas = listOf(Vela(t0, 100.0, 100.0, 100.0, 100.0))
        velas = Graficos75.actualizarEnCurso(velas, 110.0, t0 + 60_000, "15M")
        assertEquals(1, velas.size)
        assertEquals(110.0, velas[0].cierre, 0.0)
        assertEquals(110.0, velas[0].maximo, 0.0)
        assertTrue(velas[0].alcista)
        velas = Graficos75.actualizarEnCurso(velas, 90.0, t0 + 120_000, "15M")
        assertEquals(90.0, velas[0].minimo, 0.0)
        assertTrue(!velas[0].alcista)
        // Al terminar el intervalo nace la siguiente.
        velas = Graficos75.actualizarEnCurso(
            velas, 95.0, t0 + 15 * 60_000L + 1, "15M")
        assertEquals(2, velas.size)
        assertEquals(95.0, velas[1].apertura, 0.0)
        assertEquals(90.0, velas[0].cierre, 0.0)
    }
}
