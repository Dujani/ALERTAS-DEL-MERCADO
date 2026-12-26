// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.apis.CatalogoApis
import com.dujani.fenxi.graficas.FuentesExternas148
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase148Test {
    @Test fun listaUnificadaSinRepetir148() {
        assertEquals(41, FuentesExternas148
            .listaUnificada148.size)
        assertEquals(41, FuentesExternas148
            .listaUnificada148.distinct().size)
        // Ningun proveedor duplicado en el catalogo.
        val ids = CatalogoApis.catalogo.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
        val nombres = CatalogoApis.catalogo.map { it.nombre }
        listOf("Deribit", "OKX", "Hyperliquid", "SEC EDGAR",
            "Bloomberg ETF", "ETF.com", "VettaFi", "Nasdaq",
            "NYSE", "iShares", "Vanguard", "CME", "OCC",
            "Kaiko", "CoinShares", "Bitwise", "Grayscale",
            "Fidelity", "BlackRock", "FINRA", "Cboe",
            "Nasdaq Trader", "NYSE TAQ", "Tiingo", "Polygon",
            "Alpha Vantage", "Laevitas", "Velo Data",
            "Blockchain.com").forEach {
            assertTrue(it, it in nombres) }
    }

    @Test fun parsers148() {
        val farside = FuentesExternas148.parseFarside148(
            "<table><tr><td>23 Dec 2026</td><td>58.7</td>" +
            "<td>5.1</td><td>19.8</td></tr>" +
            "<tr><td>24 Dec 2026</td><td>135.7</td>" +
            "<td>140.8</td><td>281.7</td></tr></table>")
        assertNotNull(farside)
        assertEquals(281.7, farside!!.netoMillones, 0.001)
        val deribit = FuentesExternas148.parseDeribit148(
            """{"result":[{"instrument_name":"BTC-1-C",""" +
            """"open_interest":120},{"instrument_name":""" +
            """"BTC-1-P","open_interest":100}]}""")
        assertEquals(1.2, deribit!!, 0.001)
        assertEquals(0.0002, FuentesExternas148
            .parseOkxFunding148(
            """{"code":"0","data":[{"fundingRate":""" +
            """"0.0002"}]}""")!!, 0.000001)
        val hl = FuentesExternas148.parseHyperliquid148(
            """[{"universe":[{"name":"BTC"}]},""" +
            """[{"funding":"0.00006","openInterest":"100"}]]""",
            "BTC")
        assertNotNull(hl)
        assertEquals(0.00006, hl!!.first, 0.000001)
    }

    @Test fun conectadoGrafica148() {
        val ui = File("src/main/java/com/dujani/fenxi/" +
            "diseno/PrimitivasPantallasUi.kt").readText()
        assertTrue(ui.contains("FuentesExternas148.informe151"))
        assertTrue(ui.contains("externas148.map"))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 169"))
        assertTrue(gradle.contains("1.7.2-fase168"))
    }
}
