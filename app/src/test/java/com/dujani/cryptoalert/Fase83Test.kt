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
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase83Test {
    @Test fun vwapAutomaticoDxyFuturoIceLuegoEtfUup() {
        val dxy = ACTIVOS.first { it.id == "usd" }
        val fuentes = fuentesVwap83(dxy)
        assertEquals(listOf("DX=F", "UUP"),
            fuentes.map { it.simbolo })
        assertEquals("FUTURO ICE DX=F", fuentes[0].descripcion)
        assertEquals("ETF UUP", fuentes[1].descripcion)
        assertEquals("ÍNDICE SIN VOLUMEN PROPIO",
            textoSinVolumen83(dxy))
    }

    @Test fun vwapAutomaticoCualquierMercado() {
        // Indices: futuro y luego ETF.
        assertEquals(listOf("ES=F", "SPY"),
            fuentesVwap83(ACTIVOS.first { it.id == "sp500" })
                .map { it.simbolo })
        assertEquals(listOf("NQ=F", "QQQ"),
            fuentesVwap83(ACTIVOS.first { it.id == "nasdaq" })
                .map { it.simbolo })
        // Divisa al contado: futuro CME equivalente.
        assertEquals(listOf("6M=F"),
            fuentesVwap83(ACTIVOS.first { it.id == "mxn" })
                .map { it.simbolo })
        // Cripto Kraken: par Yahoo con volumen.
        assertEquals(listOf("BTC-USD"),
            fuentesVwap83(ACTIVOS.first { it.id == "btc" })
                .map { it.simbolo })
        // Accion/ETF negociable: su propio simbolo.
        val spy = Mercados54.todos.first { it.simbolo == "SPY" }
        assertEquals(listOf("SPY"),
            fuentesVwap83(spy).map { it.simbolo })
        // Forex de los diez mercados: futuro CME.
        val eur = Mercados54.todos.first { it.simbolo == "EUR/USD" }
        assertEquals(listOf("6E=F"),
            fuentesVwap83(eur).map { it.simbolo })
        // Rendimiento de bono: futuro y ETF.
        val us10y = Mercados54.todos.first { it.simbolo == "US10Y" }
        assertEquals(listOf("ZN=F", "TLT"),
            fuentesVwap83(us10y).map { it.simbolo })
        assertTrue(textoSinVolumen83(
            ACTIVOS.first { it.id == "btc" }) ==
            "SIN VOLUMEN EN LA FUENTE")
    }
}
