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
import kotlin.math.abs

class Fase56Test {
    @Test fun clasificacionGratuidadHonesta() {
        val porId = CatalogoApis.catalogo.associateBy { it.id }
        assertEquals(ApisGratuitasCore.Gratuidad.SIN_CLAVE,
            ApisGratuitasCore.gratuidad(porId.getValue("kraken")).first)
        assertEquals(ApisGratuitasCore.Gratuidad.PAGO,
            ApisGratuitasCore.gratuidad(porId.getValue("nansen")).first)
        assertEquals(ApisGratuitasCore.Gratuidad.DESCONOCIDO,
            ApisGratuitasCore.gratuidad(porId.getValue("lookonchain")).first)
        assertTrue(CatalogoApis.catalogo.count { ApisGratuitasCore.esGratuita(it) } >= 15)
    }
    @Test fun monedaCatalogoCompletoYConversion() {
        val catalogo = Moneda56.catalogo()
        assertTrue(catalogo.size >= 150)
        assertTrue(catalogo.any { it.codigo == "MXN" })
        assertTrue(catalogo.any { it.codigo == "EUR" })
        assertEquals("USD", catalogo.first().codigo)
        Moneda56.fijar("MXN", 17.5)
        assertEquals(175.0, Moneda56.convertirUsd(10.0), 0.001)
        assertTrue(formatoPrecio(10.0, 2).contains("175"))
        assertTrue(formatoNumero(10.0, 2).contains("10"))
        Moneda56.fijar("USD", 1.0)
        assertEquals(10.0, Moneda56.convertirUsd(10.0), 0.001)
    }
    @Test fun parsearTasasReales() {
        val tasas = Moneda56.parsearTasas(
            "{\"rates\":{\"USD\":1,\"MXN\":17.25,\"EUR\":0.92}}")
        assertEquals(17.25, tasas.getValue("MXN"), 0.001)
        assertTrue(Moneda56.parsearTasas("no json").isEmpty())
    }
    @Test fun sensibilidadLetraCambiaConElNivel() {
        assertEquals("MUY SENSIBLE", nivelSensibilidad56(1.5))
        assertEquals("SENSIBLE", nivelSensibilidad56(2.5))
        assertEquals("NORMAL", nivelSensibilidad56(3.0))
        assertEquals("POCO SENSIBLE", nivelSensibilidad56(4.0))
    }
    @Test fun atrRealSobreVelas() {
        val velas = (0 until 20).map { i ->
            Vela(i * 60000L, 100.0 + i, 102.0 + i, 99.0 + i, 101.0 + i) }
        val atr = atr56(velas)
        assertTrue(atr != null && atr > 2.0 && atr < 4.0)
        assertEquals(null, atr56(velas.take(5)))
    }
    @Test fun bollingerRealSobreCierres() {
        val cierres = (0 until 30).map { 100.0 + it }
        val bb = bollinger56(cierres)
        assertTrue(bb != null && bb.superior > bb.media && bb.media > bb.inferior)
        assertTrue(bb!!.posicionPct > 50)
        assertEquals(null, bollinger56(cierres.take(10)))
    }
    @Test fun senalDestacadaEsLaMasFuerteYCambia() {
        fun q(id: String, precio: Double, var24: Double) = Quote(
            id, precio, var24, listOf(precio * 0.99, precio), "prueba", 0L)
        val defs = ACTIVOS.take(3)
        val floja = mapOf("btc" to q("btc", 100.0, 0.1),
            "eth" to q("eth", 50.0, 3.0), "xrp" to q("xrp", 2.0, -0.2))
        assertEquals("eth", senalMasFuerte56(defs, floja)?.first?.id)
        val cambia = floja + ("xrp" to q("xrp", 2.0, -6.0))
        assertEquals("xrp", senalMasFuerte56(defs, cambia)?.first?.id)
        assertEquals(null, senalMasFuerte56(defs, emptyMap()))
    }
    @Test fun aprendizajeProgresivoReal() {
        fun caso(conf: Int, acierto: Boolean) = CasoEvaluado(
            "IA", "btc", "BTC", "Análisis IA", "ALCISTA", conf, 100.0,
            if (acierto) 101.0 else 99.0, if (acierto) 1.0 else -1.0,
            if (acierto) ResultadoCaso.ACIERTO else ResultadoCaso.FALLO,
            0L, 1L, "24 h", "prueba")
        // Sin casos: no corrige nada.
        assertEquals(70, confianzaCalibrada56(70, emptyList()))
        // Sobreconfianza medida: 20 casos al 75 % con 25 % de aciertos
        // corrige hacia abajo, progresivo (no todo el error de golpe).
        val casos = (0 until 20).map { caso(75, it < 5) }
        val ap = aprendizajeProgresivo56(casos)
        assertEquals(20, ap.casosCerrados)
        val calibrada = ap.calibrar(75)
        assertTrue(calibrada in 40..60)
        assertTrue(ap.brierDespues!! < ap.brierAntes!!)
        // Mas casos, correccion mayor (progresivo).
        val pocos = aprendizajeProgresivo56((0 until 4).map { caso(75, it < 1) })
        assertTrue(abs(pocos.correccionPara(75)) < abs(ap.correccionPara(75)))
    }
    @Test fun deteccionUniversalAmbosAdministradores() {
        val porHost = CatalogoApis.detectarUniversal("https://api.kraken.com/0/public/Time")
        assertEquals("kraken", porHost.api?.id)
        assertTrue(porHost.confianza >= 90)
        assertEquals("binance",
            CatalogoApis.detectarUniversal("Binance").api?.id)
        val porClave = CatalogoApis.detectarUniversal("sk-ejemplo-no-real")
        assertEquals("ia-online", porClave.api?.id)
        assertTrue(porClave.confianza <= 40)
        val desconocido = CatalogoApis.detectarUniversal("https://api.ejemplo-nuevo.com/v1")
        assertEquals(null, desconocido.api)
        assertEquals("api.ejemplo-nuevo.com", desconocido.hostDetectado)
    }
    @Test fun cifradoIndividualAliasPorApi() {
        assertEquals("cryptoalert_api_kraken",
            BovedaProveedores.aliasIndividual("kraken"))
        assertTrue(BovedaProveedores.aliasIndividual("ia-online") !=
            BovedaProveedores.aliasIndividual("firebase"))
    }
    @Test fun ahorroPotencialEsEstimacion() {
        val a = ApisGratuitasCore.ahorro(100.0, 80)
        assertEquals(80.0, a.mensual, 0.001)
        assertEquals(960.0, a.anual, 0.001)
        assertEquals(0.0, ApisGratuitasCore.ahorro(-5.0, 150).mensual, 0.001)
        assertEquals(100, ApisGratuitasCore.ahorro(10.0, 150).equivalencia)
    }
}
