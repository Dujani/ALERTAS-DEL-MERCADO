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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * 0.4.2: miedo/codicia, velas, caché inmediata, ballenas,
 * clasificación de declaraciones y mercado completo sin preferencia.
 * Fixtures reales guardados de las verificaciones en vivo 2026-12-17.
 */
class Mejora042Test {

    private fun recurso(nombre: String): String =
        javaClass.classLoader!!.getResourceAsStream(nombre)!!
            .bufferedReader().readText()

    // ---------- Miedo y codicia ----------

    @Test
    fun miedoCodiciaFixtureReal() {
        val indice = parseMiedoCodicia(
            recurso("alternative-fng.json"), 1_797_000_000_000L
        )
        assertTrue(indice.valor in 0..100)
        assertEquals(clasificacionMiedoCodicia(indice.valor), indice.clasificacion)
        assertTrue(indice.datoEn > 0)
    }

    @Test
    fun miedoCodiciaClasificacionYAguja() {
        assertEquals("Miedo extremo", clasificacionMiedoCodicia(0))
        assertEquals("Miedo extremo", clasificacionMiedoCodicia(24))
        assertEquals("Miedo", clasificacionMiedoCodicia(25))
        assertEquals("Neutral", clasificacionMiedoCodicia(50))
        assertEquals("Codicia", clasificacionMiedoCodicia(74))
        assertEquals("Codicia extrema", clasificacionMiedoCodicia(100))
        assertEquals(180f, anguloAguja(0), 0.01f)
        assertEquals(90f, anguloAguja(50), 0.01f)
        assertEquals(0f, anguloAguja(100), 0.01f)
    }

    @Test
    fun miedoCodiciaFalloYCaducado() {
        try {
            parseMiedoCodicia("""{"data":[]}""", 0L)
            fail("Debía lanzar sin datos")
        } catch (_: Exception) { }
        val ahora = 1_800_000_000_000L
        assertTrue(miedoCodiciaCaducado(ahora - 37 * 3_600_000L, ahora))
        assertFalse(miedoCodiciaCaducado(ahora - 3_600_000L, ahora))
    }

    // ---------- Velas ----------

    @Test
    fun velasAlcistaYBajista() {
        assertTrue(Vela(0, 100.0, 110.0, 95.0, 108.0).alcista)
        assertFalse(Vela(0, 100.0, 105.0, 90.0, 92.0).alcista)
    }

    @Test
    fun agregacionOhlcConservaExtremos() {
        val velas = (0 until 200).map { i ->
            Vela(i * 60_000L, 100.0 + i, 105.0 + i, 95.0 + i, 102.0 + i)
        }
        val agregadas = agregarVelas(velas, 50)
        assertTrue(agregadas.size <= 50)
        assertEquals(100.0, agregadas.first().apertura, 0.001)
        assertEquals(velas.maxOf { it.maximo }, agregadas.maxOf { it.maximo }, 0.001)
        assertEquals(velas.minOf { it.minimo }, agregadas.minOf { it.minimo }, 0.001)
        assertEquals(velas.last().cierre, agregadas.last().cierre, 0.001)
    }

    @Test
    fun velaEnCursoSeActualizaYAbraNueva() {
        val base = listOf(Vela(60_000L, 100.0, 101.0, 99.0, 100.5))
        val misma = actualizarVelaEnCurso(base, 103.0, 90_000L)
        assertEquals(1, misma.size)
        assertEquals(103.0, misma[0].cierre, 0.001)
        assertEquals(103.0, misma[0].maximo, 0.001)
        val nueva = actualizarVelaEnCurso(base, 98.0, 130_000L)
        assertEquals(2, nueva.size)
        assertEquals(120_000L, nueva[1].tiempoEn)
    }

    @Test
    fun parsersWsTickerYVela() {
        val tickers = parseWsTicker(
            """{"channel":"ticker","data":[{"symbol":"BTC/USD","last":45915.0,"change_pct":2.5}]}""",
            123L
        )
        assertEquals(1, tickers.size)
        assertEquals("btc", tickers[0].assetId)
        assertEquals(45915.0, tickers[0].precio, 0.001)
        val vela = parseWsVela(
            """{"channel":"ohlc","data":[{"symbol":"ETH/USD","open":100.0,"high":110.0,"low":95.0,"close":108.0,"interval_begin":"2026-12-17T19:40:00.123456789Z"}]}"""
        )
        assertNotNull(vela)
        assertEquals("eth", vela!!.first)
        assertTrue(vela.second.alcista)
    }

    @Test
    fun cacheVelasSerializaYRestaura() {
        // La caché inmediata pinta mini-velas sin esperar a la red.
        val quote = Quote(
            "btc", 100.0, 1.0, listOf(99.0, 100.0), "Kraken", 1000L,
            velas = listOf(Vela(60_000L, 99.0, 101.0, 98.0, 100.0))
        )
        val restaurada = QuoteEntity.de(quote).aQuote()
        assertEquals(1, restaurada.velas.size)
        assertEquals(100.0, restaurada.velas[0].cierre, 0.001)
        assertEquals(100.0, restaurada.precio, 0.001)
    }

    // ---------- Ballenas ----------

    @Test
    fun krakenTradesYLibroFixtureReal() {
        val trades = parseKrakenTrades(
            recurso("kraken-trades.json"), "btc", "BTC", 1.0
        )
        assertTrue(trades.isNotEmpty())
        assertTrue(trades.all { it.valorUsd != null && it.valorUsd!! >= 1.0 })
        val libro = parseKrakenDepth(recurso("kraken-depth.json"))
        assertNotNull(libro)
        assertTrue(libro!!.comprasUsd > 0 && libro.ventasUsd > 0)
    }

    @Test
    fun ballenasOnChainFixturesReales() {
        val btc = parseMempoolRecientes(
            recurso("mempool-recent.json"), 45_915.0, 1.0
        )
        assertTrue(btc.isNotEmpty())
        assertTrue(btc.all { it.tipo == TipoMovimiento.TRANSFERENCIA })
        val eth = parseBlockscout(
            recurso("blockscout-tx.json"), 1_486.0, 1.0
        )
        assertTrue(eth.all { it.tipo == TipoMovimiento.TRANSFERENCIA })
        val xlm = parseHorizon(recurso("horizon-payments.json"), 0.2, 0.0)
        assertTrue(xlm.all { it.simbolo == "XLM" })
        val hbar = parseHedera(recurso("hedera-tx.json"), 0.1, 0.0)
        assertTrue(hbar.all { it.simbolo == "HBAR" })
        val xrp = parseXrplLedger(
            recurso("xrpl-ledger.json"), 1.5, 0.0, 1000L
        )
        assertTrue(xrp.all { it.simbolo == "XRP" })
    }

    @Test
    fun noEtiquetaDesconocidosComoExchange() {
        // Sin lista verificada, ningún destino es «exchange».
        assertEquals(
            "destino no identificado",
            etiquetaDireccion("bc1qdirecciondesconocida")
        )
        assertEquals(
            TipoMovimiento.TRANSFERENCIA,
            tipoTransferencia("origenX", "destinoY")
        )
    }

    @Test
    fun umbralBallenasUsdYMonedas() {
        val m = MovimientoGrande(
            "1", "btc", "BTC", TipoMovimiento.COMPRA_GRANDE,
            cantidad = 5.0, valorUsd = 250_000.0, precioUsd = 50_000.0,
            horaEn = 0L, origen = null, destino = null,
            fuente = "Kraken", enlace = "https://example.com", detalle = ""
        )
        assertTrue(superaUmbral(m, 250_000.0, 0.0))
        assertFalse(superaUmbral(m, 250_001.0, 0.0))
        assertTrue(superaUmbral(m, 0.0, 5.0))
        assertFalse(superaUmbral(m, 0.0, 5.1))
    }

    @Test
    fun secForm4FixtureReal() {
        val filings = parseSecForm4(recurso("sec-form4.atom"))
        assertTrue(filings.isNotEmpty())
        assertTrue(filings.all { it.enlace.startsWith("http") })
    }

    // ---------- Clasificación de declaraciones ----------

    private fun item(titulo: String, fuente: String = "Medio", primaria: Boolean = false) =
        NewsItem(titulo, "https://example.com/${titulo.hashCode()}", fuente,
            "ES", "Mercados", 1_797_000_000_000L, "", primaria, 1_797_000_000_000L)

    @Test
    fun clasificaPresidenteCeoEmpresaYRumor() {
        val presidente = clasificarExpediente(listOf(
            item("Trump dice que aprobará regulación cripto clara este año")
        ))
        assertEquals(TipoActor.PRESIDENTE_GOBIERNO, presidente.actor)
        assertEquals("Donald Trump", presidente.quien)

        val ceo = clasificarExpediente(listOf(
            item("Jensen Huang, CEO de Nvidia, advierte sobre la demanda de chips")
        ))
        assertEquals(TipoActor.CEO_EMPRESARIO, ceo.actor)
        assertEquals("Jensen Huang", ceo.quien)

        val tesla = clasificarExpediente(listOf(
            item("Elon Musk afirma que Tesla aceptará pagos con bitcoin")
        ))
        assertEquals(TipoActor.CEO_EMPRESARIO, tesla.actor)

        val bancoCentral = clasificarExpediente(listOf(
            item("La Reserva Federal mantiene las tasas de interés", "Reserva Federal", true)
        ))
        assertEquals(TipoActor.BANCO_CENTRAL, bancoCentral.actor)

        val rumor = clasificarExpediente(listOf(
            item("Rumor sin confirmar: ETF spot de XRP podría anunciarse pronto")
        ))
        assertEquals(TipoAcontecimiento.ETF_FLUJOS, rumor.acontecimiento)
    }

    @Test
    fun enlaceActivoNoticiaYClases() {
        // NVDA es un activo más; la noticia se enlaza a su detalle.
        assertTrue("nvda" in activosEnTexto("Nvidia cae tras declaraciones de su CEO"))
        assertTrue(ACTIVOS.any { it.id == "nvda" && it.simbolo == "NVDA" })
        assertEquals(listOf("Acciones"), clasesDeActivos(listOf("nvda")))
        assertEquals(listOf("Cripto"), clasesDeActivos(listOf("btc", "cg:solana")))
        assertEquals(
            listOf("Materias primas", "Divisas"),
            clasesDeActivos(listOf("oro", "mxn"))
        )
    }

    @Test
    fun reaccionPrecioMedidaSinCausalidad() {
        val serie = listOf(
            PuntoGrafico(0L, 100.0),
            PuntoGrafico(3_600_000L, 102.0),
            PuntoGrafico(7_200_000L, 105.0)
        )
        val reaccion = reaccionPrecio(serie, 1_800_000L)
        assertNotNull(reaccion)
        assertEquals(5.0, reaccion!!, 0.001)
        assertNull(reaccionPrecio(serie, 100_000_000L))
    }

    // ---------- Mercado completo sin preferencia ----------

    @Test
    fun catalogoCoinGeckoFixtureRealYPaginacion() {
        val pagina1 = parseCoinGeckoMarkets(recurso("coingecko-markets.json"))
        assertTrue(pagina1.isNotEmpty())
        assertTrue(pagina1.all { it.id.startsWith("cg:") })
        val fusion = fusionarPagina(pagina1, pagina1)
        assertEquals(pagina1.size, fusion.size)
        val porSubidas = ordenarCatalogo(pagina1, OrdenMercado.SUBIDAS)
        val variaciones = porSubidas.mapNotNull { it.variacion24h }
        assertEquals(variaciones.sortedDescending(), variaciones)
    }

    @Test
    fun buscadorYahooFixtureReal() {
        val resultados = parseYahooSearch(recurso("yahoo-search.json"))
        assertTrue(resultados.any { it.simbolo == "NVDA" })
        val screener = parseYahooScreener(recurso("yahoo-screener.json"))
        assertTrue(screener.isNotEmpty())
        assertTrue(screener.all { it.id.startsWith("yf:") })
    }

    @Test
    fun seguirActivoFueraDeListaInicial() {
        val solana = ItemCatalogo(
            "cg:solana", "SOL", "Solana", 57.66, 7.5, null, null, 7,
            "CoinGecko", "solana", Categoria.CRIPTO
        ).aDef()
        val codificado = codificarSeguido(solana)
        val restaurado = decodificarSeguido(codificado)
        assertNotNull(restaurado)
        assertEquals("cg:solana", restaurado!!.id)
        val universo = universoSeguido(
            ACTIVOS.map { it.id }.toSet(), listOf(restaurado)
        )
        assertTrue(universo.any { it.id == "cg:solana" })
        assertEquals(ACTIVOS.size + 1, universo.size)
        assertTrue(buscarEnUniverso(universo, "solana").isNotEmpty())
    }

    @Test
    fun velasDesdePreciosCoinGecko() {
        val puntos = (0 until 288).map { i ->
            PuntoGrafico(i * 300_000L, 50.0 + i * 0.01)
        }
        val velas = velasDesdePrecios(puntos, 90)
        assertTrue(velas.size in 2..90)
        assertTrue(velas.all { it.maximo >= it.minimo })
    }
}
