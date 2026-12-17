package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreTest {
    private fun recurso(nombre: String): String =
        javaClass.classLoader!!.getResourceAsStream(nombre)!!.bufferedReader().readText()

    @Test
    fun krakenTickerReal() {
        val quotes = parseKrakenTicker(recurso("kraken-ticker.json"), 1_000L)
        assertEquals(5, quotes.size)
        val btc = quotes.first { it.assetId == "btc" }
        assertTrue(btc.precio > 0)
        assertEquals("Kraken", btc.fuente)
        assertEquals(1_000L, btc.actualizadoEn)
        assertTrue(quotes.all { it.variacion24h > -50 && it.variacion24h < 50 })
    }

    @Test
    fun yahooChartReal() {
        val def = ACTIVOS.first { it.id == "oro" }
        val q = parseYahooChart(recurso("yahoo-gc.json"), def, 2_000L)
        assertEquals("oro", q.assetId)
        assertTrue(q.precio > 100)
        assertTrue(q.serie.size >= 3)
        assertEquals("Yahoo Finance", q.fuente)
    }

    @Test
    fun rssRealBbcYCointelegraph() {
        val bbc = parseRss(recurso("bbc-mundo.xml"), "BBC Mundo", "ES", "Mercados")
        assertEquals(3, bbc.size)
        assertTrue(bbc.all { it.titulo.isNotEmpty() && it.enlace.startsWith("http") })
        assertTrue(bbc.any { it.publicadoEn > 0 })
        val ct = parseRss(recurso("cointelegraph.xml"), "Cointelegraph", "EN", "Cripto")
        assertEquals(3, ct.size)
        assertTrue(ct.all { it.enlace.startsWith("http") })
    }

    @Test
    fun deduplicacionPorTitulo() {
        val a = NewsItem("Bitcoin sube fuerte hoy", "https://a.example/1", "A", "ES", "Cripto", 2, "")
        val b = NewsItem("¡Bitcoin sube fuerte hoy!", "https://b.example/2", "B", "ES", "Cripto", 1, "")
        val c = NewsItem("El oro marca máximo", "https://c.example/3", "C", "ES", "Mercados", 3, "")
        val r = deduplicar(listOf(a, b, c))
        assertEquals(2, r.size)
        assertEquals("https://a.example/1", r[0].enlace)
    }

    @Test
    fun puntuacionTransparente() {
        assertNull(puntuacionGlobal(emptyList()))
        assertEquals(50, puntuacionGlobal(listOf(0.0, 0.0)))
        assertEquals(90, puntuacionGlobal(listOf(10.0, 10.0)))
        assertEquals(0, puntuacionGlobal(listOf(-30.0)))
        assertEquals(100, puntuacionGlobal(listOf(30.0)))
        assertNotNull(etiquetaPuntuacion(50))
    }

    @Test
    fun antiguedadYFormato() {
        val ahora = 1_000_000_000L
        assertEquals("hace 30 s", antigüedad(ahora - 30_000, ahora))
        assertEquals("hace 5 min", antigüedad(ahora - 5 * 60_000, ahora))
        assertEquals("hace 2 h", antigüedad(ahora - 2 * 3_600_000, ahora))
        assertEquals("+1.50 %", formatoVariacion(1.5))
        assertEquals("-0.25 %", formatoVariacion(-0.25))
        assertTrue(formatoPrecio(1234.5, 2).contains("234"))
    }

    @Test
    fun fechaRss() {
        assertTrue(parseFechaRss("Thu, 17 Dec 2026 17:52:08 GMT") > 0)
        assertEquals(0L, parseFechaRss("no es fecha"))
    }

    @Test
    fun activosPrioritariosCompletos() {
        assertEquals(12, ACTIVOS.size)
        assertEquals(
            setOf("btc", "eth", "xrp", "xlm", "hbar", "oro", "plata", "petroleo",
                "nasdaq", "sp500", "usd", "mxn"),
            ACTIVOS.map { it.id }.toSet()
        )
    }
}
