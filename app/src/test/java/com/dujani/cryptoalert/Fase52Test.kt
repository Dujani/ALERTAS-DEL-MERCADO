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

import org.junit.Assert.*
import org.junit.Test

class Fase52Test {
    private fun estadoListo(): EstadoTrading52 = EstadoTrading52().apply {
        corriendo = true; pausado = false; killSwitch = false
    }

    @Test fun exchangesYCapacidades() {
        assertEquals(4, Exchange52.entries.size)
        assertTrue(Exchange52.BINANCE.futuros)
        assertTrue(Exchange52.BITGET.passphrase)
        assertFalse(Exchange52.BITSO.futuros)
        assertFalse(Motor52.EJECUCION_REAL_PERMITIDA)
    }

    @Test fun paperEjecutaConComisionEIdempotencia() {
        val e = estadoListo()
        val o = Motor52.ejecutarPaper(e, Lado52.LONG, TipoOrden52.MARKET,
            100.0, 100.0, 98.0, 104.0, "orden-1")
        assertEquals(EstadoOrden52.EJECUTADA, o.estado)
        assertEquals(1, e.posiciones.size)
        assertTrue(o.comision > 0)
        val duplicada = Motor52.ejecutarPaper(e, Lado52.LONG,
            TipoOrden52.MARKET, 100.0, 100.0, 98.0, 104.0, "orden-1")
        assertEquals(o.id, duplicada.id)
        assertEquals(1, e.posiciones.size)
    }

    @Test fun riesgoRechazaSinStopApalancadoYSpotShort() {
        val e = estadoListo().apply {
            mercado = Mercado52.FUTUROS; apalActivo = true; apalancamiento = 3
        }
        val o = Motor52.ejecutarPaper(e, Lado52.LONG, TipoOrden52.MARKET,
            100.0, 100.0, null, null, "sin-stop")
        assertEquals(EstadoOrden52.RECHAZADA, o.estado)
        val spot = estadoListo()
        val s = Motor52.ejecutarPaper(spot, Lado52.SHORT, TipoOrden52.MARKET,
            100.0, 100.0, 102.0, 96.0, "spot-short")
        assertEquals(EstadoOrden52.RECHAZADA, s.estado)
    }

    @Test fun apalancamientoEfectivoRespetaLimite3() {
        val e = estadoListo().apply {
            mercado = Mercado52.FUTUROS; apalActivo = true
            apalancamiento = 20; limiteApalGlobal = 3
        }
        assertEquals(3, Motor52.apalEfectivo(e))
        e.mercado = Mercado52.SPOT
        assertEquals(1, Motor52.apalEfectivo(e))
    }

    @Test fun cierreParcialYKillSwitch() {
        val e = estadoListo()
        Motor52.ejecutarPaper(e, Lado52.LONG, TipoOrden52.MARKET,
            100.0, 100.0, 90.0, 120.0, "cierre")
        val pnl = Motor52.cerrarPosicion(e, e.posiciones[0].id, 110.0, 0.5)
        assertNotNull(pnl); assertEquals(1, e.posiciones.size)
        Motor52.killSwitch(e, mapOf("BTC" to 110.0))
        assertTrue(e.killSwitch); assertFalse(e.corriendo)
        val rechazada = Motor52.ejecutarPaper(e, Lado52.LONG,
            TipoOrden52.MARKET, 110.0, 50.0, 100.0, 120.0, "tras-kill")
        assertEquals(EstadoOrden52.RECHAZADA, rechazada.estado)
    }

    @Test fun ordenPendienteSeActivaYStopProtege() {
        val e = estadoListo()
        val o = Motor52.ejecutarPaper(e, Lado52.LONG, TipoOrden52.LIMIT,
            95.0, 100.0, 90.0, 110.0, "limite")
        assertEquals(EstadoOrden52.PENDIENTE, o.estado)
        Motor52.procesarPrecio(e, "BTC", 94.0)
        assertEquals(1, e.posiciones.size)
        Motor52.procesarPrecio(e, "BTC", 89.0)
        assertEquals(0, e.posiciones.size)
    }

    @Test fun backtestYSenalConSerieRealista() {
        val serie = (1..80).map { 100.0 + it * 0.4 + kotlin.math.sin(it / 4.0) * 3 }
        val b = Motor52.backtest(serie)
        assertTrue(b.operaciones >= 0)
        assertTrue(b.nota.contains("no garantiza"))
        val senal = Motor52.senal("BTC", serie, serie.last())
        assertNotNull(senal)
        assertTrue(senal!!.confianza in 5..90)
        assertTrue(senal.contrarias.any { it.contains("no es probabilidad") })
    }

    @Test fun botonesSeccionesMismoDisenoBarraInferior() {
        // 8 botones de Secciones = barra inferior: mismo
        // contorno y textura desde una sola fuente de valores.
        assertEquals(8, DisenoBarraSecciones52.botonesSecciones)
        assertEquals(8, ApartadosCore.apartados.size)
        assertEquals(1.4, DisenoBarraSecciones52.contornoDp, 0.0)
        assertEquals(.7f, DisenoBarraSecciones52.texturaAlpha)
    }

    @Test fun estrategiasBaseCompletas() {
        assertEquals(11, estrategiasBase52().size)
        assertTrue(estrategiasBase52().none { it.activa })
    }
}
