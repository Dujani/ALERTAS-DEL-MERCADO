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
        assertTrue(CatalogoApis.catalogo.any { it.id == "binance" && !it.pideClave })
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
