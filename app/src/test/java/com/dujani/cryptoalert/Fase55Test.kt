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
        val ids = CatalogoApis.catalogo.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(CatalogoApis.catalogo.size >= 30)
        assertTrue(CatalogoApis.catalogo.any { it.id == "kraken" && !it.pideClave })
        assertTrue(CatalogoApis.catalogo.any { it.id == "binance" && it.pideClave })
        assertTrue(CatalogoApis.esHttpsValida("https://api.kraken.com/0/public/Time"))
        assertTrue(!CatalogoApis.esHttpsValida("http://inseguro.example"))
    }
    @Test fun ventanaCompactaYSecciones() {
        assertTrue(VentanaActualizacionCore.ventanaAltoMaxDp <= 430)
        assertEquals(158, VentanaActualizacionCore.botonSeccionAltoDp)
        assertTrue("041" in VentanaActualizacionCore.seccionesSinManual)
        assertTrue(VentanaActualizacionCore.iconoFraccion < 0.61f)
    }
}
