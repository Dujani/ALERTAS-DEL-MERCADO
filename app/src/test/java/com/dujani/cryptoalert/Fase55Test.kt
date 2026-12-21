package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase55Test {
    @Test fun solEnTickerKrakenComoBtc() {
        val json = """{"error":[],"result":{
          "XXBTZUSD":{"c":["45961.6","1"],"o":"46400.0"},
          "SOLUSD":{"c":["59.07","1.5"],"o":"59.45"}}}"""
        val q = parseKrakenTicker(json, 1000L)
        assertTrue(q.any { it.assetId == "btc" })
        val sol = q.first { it.assetId == "sol" }
        assertEquals(59.07, sol.precio, 0.001)
    }
    @Test fun catalogoApisUniversal() {
        val ids = Fase55Apis.catalogo.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(Fase55Apis.catalogo.size >= 30)
        assertTrue(Fase55Apis.catalogo.any { it.id == "kraken" && !it.pideClave })
        assertTrue(Fase55Apis.catalogo.any { it.id == "binance" && it.pideClave })
        assertTrue(Fase55Apis.esHttpsValida("https://api.kraken.com/0/public/Time"))
        assertTrue(!Fase55Apis.esHttpsValida("http://inseguro.example"))
    }
    @Test fun ventanaCompactaYSecciones() {
        assertTrue(Fase55Core.ventanaAltoMaxDp <= 430)
        assertEquals(158, Fase55Core.botonSeccionAltoDp)
        assertTrue("041" in Fase55Core.seccionesSinManual)
        assertTrue(Fase55Core.iconoFraccion < 0.61f)
    }
}
