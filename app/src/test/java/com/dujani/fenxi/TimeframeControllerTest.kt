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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeframeControllerTest {
    // 2 dias de puntos reales de 1 minuto (2880 puntos).
    private fun puntos1m(): List<PuntoGrafico> =
        (0 until 2880).map {
            PuntoGrafico(it * 60_000L, 100.0 + (it % 60))
        }

    @Test fun cambio1mA1DReconstruyeTodo() {
        val m = TimeframeController.cambiar("btc", "1M",
            puntos = puntos1m())
        val d = TimeframeController.cambiar("btc", "1D",
            puntos = puntos1m())
        assertTrue(m is ChartDataState.Datos)
        assertTrue(d is ChartDataState.Datos)
        val vm = (m as ChartDataState.Datos).velas
        val vd = (d as ChartDataState.Datos).velas
        assertEquals(2880, vm.size)
        assertEquals(2, vd.size)
        // OHLC diario real: apertura 100, maximo 159, cierre 159.
        assertEquals(100.0, vd[0].apertura, 0.001)
        assertEquals(159.0, vd[0].maximo, 0.001)
        assertEquals(100.0, vd[0].minimo, 0.001)
        assertEquals(159.0, vd[0].cierre, 0.001)
    }

    @Test fun indicadoresConNuevaTemporalidad() {
        val h = TimeframeController.cambiar("btc", "1H",
            puntos = puntos1m()) as ChartDataState.Datos
        assertEquals(48, h.velas.size)
        assertNotNull(h.indicadores.rsi)
        assertNotNull(h.indicadores.ema20)
        assertNotNull(h.indicadores.sma20)
        assertNotNull(h.indicadores.bollingerSup)
        assertNotNull(h.indicadores.atr)
        // Sin volumen real, VWAP no se inventa.
        assertNull(h.indicadores.vwap)
    }

    @Test fun sinResolucionNoInventa() {
        val e = TimeframeController.cambiar("btc", "1M",
            cierres = listOf(100.0, 101.0, 102.0),
            baseMs = 3_600_000L, ahoraMs = 3 * 3_600_000L)
        assertTrue(e is ChartDataState.Insuficiente)
        val d = TimeframeController.cambiar("btc", "1D",
            cierres = (1..48).map { it.toDouble() },
            baseMs = 3_600_000L, ahoraMs = 48 * 3_600_000L)
        assertTrue(d is ChartDataState.Datos)
        assertEquals(2, (d as ChartDataState.Datos).velas.size)
    }

    @Test fun tickTiempoRealAbreVelaNueva() {
        val base = OHLCVAggregator.desdePuntos(puntos1m(), "1H")
        val t = RealtimeMarketSynchronizer.tick(base, 200.0,
            48 * 3_600_000L, "1H")
        assertEquals(base.size + 1, t.size)
        assertEquals(200.0, t.last().cierre, 0.001)
    }
}
