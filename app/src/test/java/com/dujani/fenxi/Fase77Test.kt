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
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase77Test {
    @Test fun intervalosRealesPorTemporalidad() {
        assertNull(TemporalidadVelasCore.intervaloKraken77("15S"))
        assertEquals(1, TemporalidadVelasCore.intervaloKraken77("1M"))
        assertEquals(15, TemporalidadVelasCore.intervaloKraken77("15M"))
        assertEquals(60, TemporalidadVelasCore.intervaloKraken77("1H"))
        assertEquals(1440, TemporalidadVelasCore.intervaloKraken77("1D"))
        assertEquals("15m", TemporalidadVelasCore.yahoo77("15M")!!.second)
        assertNull(TemporalidadVelasCore.yahoo77("15S"))
    }

    @Test fun velas15sDesdeOperacionesReales() {
        val json = """{"result":{"XXBTZUSD":[
            ["100.0","0.1",1700000000.0,"b","m",""],
            ["110.0","0.1",1700000005.0,"b","m",""],
            ["105.0","0.1",1700000016.0,"s","m",""]],
            "last":"1"}}"""
        val velas = TemporalidadVelasCore.velasDesdeOperacionesKraken(json, "15S")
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
        val m1 = TemporalidadVelasCore.ajustarResolucion77(base, "1M")
        val h4 = GraficosVelas.reagrupar(base, "4H")
        assertEquals(60, m1.size)
        assertEquals(1, h4.size)
        assertNotEquals(m1.size, h4.size)
    }

    @Test fun velaActivaSeMueveYCierra() {
        val t0 = GraficosVelas.inicioVela(1_700_000_000_000L, "15M")
        var velas = listOf(Vela(t0, 100.0, 100.0, 100.0, 100.0))
        velas = GraficosVelas.actualizarEnCurso(velas, 110.0, t0 + 60_000, "15M")
        assertEquals(1, velas.size)
        assertEquals(110.0, velas[0].cierre, 0.0)
        assertEquals(110.0, velas[0].maximo, 0.0)
        assertTrue(velas[0].alcista)
        velas = GraficosVelas.actualizarEnCurso(velas, 90.0, t0 + 120_000, "15M")
        assertEquals(90.0, velas[0].minimo, 0.0)
        assertTrue(!velas[0].alcista)
        // Al terminar el intervalo nace la siguiente.
        velas = GraficosVelas.actualizarEnCurso(
            velas, 95.0, t0 + 15 * 60_000L + 1, "15M")
        assertEquals(2, velas.size)
        assertEquals(95.0, velas[1].apertura, 0.0)
        assertEquals(90.0, velas[0].cierre, 0.0)
    }
}
