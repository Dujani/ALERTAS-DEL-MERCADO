// © 2026 Dujani. Todos los derechos reservados.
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
