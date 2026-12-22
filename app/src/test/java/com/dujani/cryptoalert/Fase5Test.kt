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
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.math.abs

// Fase 5: fixtures reales capturados en vivo el 2026-12-17 de las
// fuentes oficiales (Fed, BCE, BEA) y públicas (Kraken, DefiLlama).
class Fase5Test {

    @Test
    fun puntuacionZDetectaMovimientoExtremo() {
        val historial = listOf(0.5, -0.4, 0.3, -0.2, 0.6, -0.5, 0.1, 0.0, -0.3, 0.4)
        val z = puntuacionZ(historial, 4.8)
        assertNotNull(z)
        assertTrue(z!! > 5.0)
        assertNull(puntuacionZ(listOf(1.0, 2.0), 3.0))
    }

    @Test
    fun anomaliaDesdeSerieRealConSinNoticia() {
        // Serie diaria tranquila con salto final: Z alta y hueco.
        val cierres = ArrayList<Double>()
        var precio = 100.0
        for (i in 0 until 80) {
            precio *= if (i % 2 == 0) 1.004 else 0.997
            cierres += precio
        }
        cierres += precio * 1.09
        val serie = SerieActivo(
            "btc",
            cierres.mapIndexed { i, c -> PuntoSerie(i * 86_400_000L, c) },
            "Kraken histórico", 1_000L
        )
        val anomalias = calcularAnomalias(
            listOf(serie), emptyMap(), emptyList(), 2.5,
            System.currentTimeMillis()
        )
        assertEquals(1, anomalias.size)
        assertTrue(anomalias[0].zAbs >= 2.5)
        assertTrue(anomalias[0].sinNoticia)
        assertNotNull(anomalias[0].huecoPct)
        // Con umbral imposible no aparece: no se inventa.
        assertTrue(
            calcularAnomalias(
                listOf(serie), emptyMap(), emptyList(), 99.0,
                System.currentTimeMillis()
            ).isEmpty()
        )
    }

    @Test
    fun anomaliaUniversoTransversalPorLote() {
        val items = (1..50).map { i ->
            ItemCatalogo(
                id = "cg-$i", simbolo = "A$i", nombre = "Activo $i",
                precio = 10.0, variacion24h = if (i == 1) 38.0 else 0.5,
                volumen24h = 1_000_000.0, capitalizacion = null,
                puesto = i, fuente = "CoinGecko", claveFuente = "a$i",
                categoria = Categoria.CRIPTO
            )
        }
        val anomalias = anomaliasUniverso(items, 2.5, 123L)
        assertEquals(1, anomalias.size)
        assertEquals("A1", anomalias[0].simbolo)
        assertTrue(anomalias[0].explicacion.contains("lote de 50"))
    }

    @Test
    fun profundidadKrakenReal() {
        // Fragmento real de api.kraken.com Depth XBTUSD, 2026-12-17.
        val json = """{"error":[],"result":{"XXBTZUSD":{
            "asks":[["45795.20000","0.055",1797538003],
                    ["45795.40000","0.342",1797538003],
                    ["46000.00000","2.000",1797538003]],
            "bids":[["45790.00000","0.500",1797538003],
                    ["45700.00000","1.500",1797538003],
                    ["45000.00000","1.000",1797538003]]}}}"""
        val prof = parseKrakenProfundidad(json, "BTC/USDT")
        assertNotNull(prof)
        assertEquals(45790.0, prof!!.mejorCompra, 0.001)
        assertEquals(45795.2, prof.mejorVenta, 0.001)
        assertTrue(prof.spreadPct > 0)
        assertTrue(prof.compras2Pct > prof.compras1Pct)
        assertTrue(prof.liquidezTotal > 0)
    }

    @Test
    fun stablecoinsDefiLlamaReal() {
        // Fragmento real de stablecoins.llama.fi, 2026-12-17 (USDT).
        val json = """{"peggedAssets":[
            {"name":"Tether","symbol":"USDT","pegType":"peggedUSD",
             "circulating":{"peggedUSD":171485077562.7},
             "circulatingPrevDay":{"peggedUSD":172278731338.27},
             "circulatingPrevWeek":{"peggedUSD":172188760522.01},
             "circulatingPrevMonth":{"peggedUSD":175239657738.9}},
            {"name":"Euro Coin","symbol":"EURC","pegType":"peggedEUR",
             "circulating":{"peggedEUR":1000}}]}"""
        val s = parseDefiLlamaStablecoins(json)
        assertNotNull(s)
        assertEquals(171485077562.7, s!!.totalUsd, 1.0)
        assertTrue(s.cambioDiaUsd < 0) // quema neta ese día
        assertEquals("USDT", s.principales.first().first)
    }

    @Test
    fun interesAbiertoKrakenFuturosReal() {
        // Fragmento real de futures.kraken.com tickers, 2026-12-17.
        val json = """{"result":"success","tickers":[
            {"symbol":"PF_XBTUSD","markPrice":45795.2,
             "openInterest":3073.6803,"fundingRate":-0.000126,
             "volumeQuote":12345678.0},
            {"symbol":"FF_SOLUSD_261225","markPrice":57.6,
             "openInterest":429.93}]}"""
        val oi = parseKrakenFuturos(json)
        assertEquals(1, oi.size) // el vencimiento FF_ se excluye
        assertEquals("XBT", oi[0].simbolo)
        assertTrue(abs(oi[0].interesAbiertoUsd - 3073.6803 * 45795.2) < 1.0)
    }

    @Test
    fun calendarioFomcOficial2027() {
        // Fragmento real de federalreserve.gov, 2026-12-17.
        val html = """
            <div class="panel-heading"><h4><a id="45694">2027 FOMC Meetings</a></h4></div>
            <div class="fomc-meeting__month col-xs-5"><strong>January</strong></div>
            <div class="fomc-meeting__date col-xs-4">26-27</div>
            <div class="fomc-meeting--shaded fomc-meeting__month"><strong>March</strong></div>
            <div class="fomc-meeting__date col-xs-4">16-17*</div>
        """.trimIndent()
        val eventos = parseCalendarioFomc(html)
        assertEquals(2, eventos.size)
        val esperado = LocalDateTime.of(2027, 1, 27, 14, 0)
            .atZone(ZoneId.of("America/New_York")).toInstant().toEpochMilli()
        assertEquals(esperado, eventos[0].instanteEn)
        assertEquals(ImpactoMacro.ALTO, eventos[0].impacto)
        assertNull(eventos[0].expectativa) // la Fed no publica expectativa
    }

    @Test
    fun calendarioBceOficial2027() {
        // Fragmento real de ecb.europa.eu, 2026-12-17.
        val html = """
            <dt>03/02/2027</dt>
            <dd>Governing Council of the ECB: monetary policy meeting in Frankfurt (Day 1)<br></dd>
            <dt>04/02/2027</dt>
            <dd>Governing Council of the ECB: monetary policy meeting in Frankfurt (Day 2), followed by press conference<br></dd>
            <dt>24/02/2027</dt>
            <dd>Governing Council of the ECB: non-monetary policy meeting (virtual)<br></dd>
        """.trimIndent()
        val eventos = parseCalendarioBce(html)
        assertEquals(1, eventos.size) // solo el día 2, decisión
        val esperado = LocalDateTime.of(2027, 2, 4, 14, 15)
            .atZone(ZoneId.of("Europe/Berlin")).toInstant().toEpochMilli()
        assertEquals(esperado, eventos[0].instanteEn)
        // En México es la mañana del mismo día (07:15 CST).
        val enMexico = LocalDateTime.ofInstant(
            java.time.Instant.ofEpochMilli(eventos[0].instanteEn),
            ZoneId.of("America/Mexico_City")
        )
        assertEquals(7, enMexico.hour)
        assertEquals(15, enMexico.minute)
    }

    @Test
    fun calendarioBeaOficial() {
        // Fragmento real de bea.gov/news/schedule, 2026-12-17.
        val html = """
            <h2>Year 2026</h2>
            <table><tr>
            <td><div class="release-date">December 23</div>
            <small>8:30 AM</small></td>
            <td><div><span>N</span><span>ews</span></div></td>
            <td>GDP (Third Estimate), Industries, Corporate Profits,
            State GDP, and State Personal Income, 3rd Quarter 2026</td>
            </tr></table>
        """.trimIndent()
        val eventos = parseCalendarioBea(html)
        assertEquals(1, eventos.size)
        assertEquals("PIB de EE. UU. (BEA)", eventos[0].titulo)
        val esperado = LocalDateTime.of(2026, 12, 23, 8, 30)
            .atZone(ZoneId.of("America/New_York")).toInstant().toEpochMilli()
        assertEquals(esperado, eventos[0].instanteEn)
    }

    @Test
    fun cuentaAtrasYRecordatorio() {
        val ahora = 1_000_000_000_000L
        assertEquals(
            "02d : 14h : 37m",
            cuentaAtras(ahora + (2 * 24 + 14) * 3_600_000L + 37 * 60_000L, ahora)
        )
        val evento = EventoMacro(
            "fed-1", "FED", "FOMC", "detalle", ahora + 12 * 3_600_000L,
            "America/New_York", ImpactoMacro.ALTO, "https://example.org",
            "Reserva Federal"
        )
        assertEquals(
            1, eventosParaRecordar(listOf(evento), ahora, 24, emptySet()).size
        )
        assertTrue(
            eventosParaRecordar(listOf(evento), ahora, 24, setOf("fed-1"))
                .isEmpty()
        )
        assertTrue(
            eventosParaRecordar(listOf(evento), ahora, 6, emptySet()).isEmpty()
        )
    }

    @Test
    fun cacheFlujosIdaYVuelta() {
        val original = Red.ResultadoFlujos(
            profundidad = ProfundidadLibro(
                "BTC/USDT", 45790.0, 45795.2, 0.011,
                1e6, 2e6, 3e6, 4e6, 5e6, 6e6, 200
            ),
            stablecoins = Stablecoins(
                3.0e11, -7.9e8, -1.0e9, -2.0e9,
                listOf("USDT" to 1.7e11, "USDC" to 7.0e10)
            ),
            interesAbierto = listOf(
                InteresAbierto("XBT", 3073.0, 1.4e8, -0.0001, 1.2e7)
            ),
            estados = emptyList(), obtenidoEn = 42L
        )
        val recuperado = decodificarFlujos(codificarFlujos(original), 42L)
        assertNotNull(recuperado)
        assertEquals(45790.0, recuperado!!.profundidad!!.mejorCompra, 0.001)
        assertEquals(3.0e11, recuperado.stablecoins!!.totalUsd, 1.0)
        assertEquals("USDT", recuperado.stablecoins!!.principales[0].first)
        assertEquals(1, recuperado.interesAbierto.size)
    }
}
