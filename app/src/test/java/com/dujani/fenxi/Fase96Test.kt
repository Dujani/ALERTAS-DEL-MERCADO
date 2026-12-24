// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ia.SenalDestacadaCore
import com.dujani.fenxi.pantallas.MiedoGrafico90
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.nucleo.Quote
import com.dujani.fenxi.nucleo.parseNetflixOficial96
import com.dujani.fenxi.nucleo.parseOficialHtml96
import com.dujani.fenxi.nucleo.parseRss
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase96Test {
    @Test fun atomOficialAppleConEmpresaYPais() {
        val xml = """<feed><entry><title>Apple announces
            new chip</title><link href="https://www.apple.com/newsroom/2026/12/x/"/>
            <updated>2026-12-22T10:00:00Z</updated>
            <summary>Resumen oficial</summary></entry></feed>"""
        val items = parseRss(xml, "Apple oficial", "EN",
            "Oficial empresas", true, "Apple", "Estados Unidos")
        assertEquals(1, items.size)
        assertEquals("Apple", items[0].empresa)
        assertEquals("Estados Unidos", items[0].pais)
        assertTrue(items[0].primaria)
        assertTrue(items[0].publicadoEn > 0)
    }

    @Test fun htmlOficialAnthropicSinInventar() {
        val html = """<a href="/news/crypto-notes">Announcements
            Post-quantum research notes Dec 22, 2026</a>
            <a href="/news/x">corto</a>
            <a href="/about">About us page here</a>"""
        val items = parseOficialHtml96(html,
            "https://www.anthropic.com", "/news/",
            "Anthropic oficial", "Anthropic",
            "Estados Unidos", "Oficial empresas")
        assertEquals(1, items.size)
        assertEquals("Anthropic", items[0].empresa)
        assertTrue(items[0].titulo.contains("Post-quantum"))
        assertTrue(items[0].publicadoEn > 0)
        assertTrue(items[0].primaria)
    }

    @Test fun netflixOficialJson() {
        val json = """{"entities":{"global":{"globalArticles":[
            {"title":"Netflix announces new slate",
            "slug":"netflix-new-slate",
            "date":"2026-12-20T00:00:00.000Z"}]}}}"""
        val items = parseNetflixOficial96(json)
        assertEquals(1, items.size)
        assertEquals("Netflix", items[0].empresa)
        assertTrue(items[0].enlace.endsWith("netflix-new-slate"))
    }

    @Test fun zecAlcistaEntraSenalDestacada() {
        // ZEC +25 % con serie horaria Kraken (720 velas):
        // antes la media larga de 30 dias y la variacion
        // contra apertura UTC lo dejaban fuera; PLTR +15,62
        // con serie Yahoo de 5 dias quedaba 1 de 10.
        val zecSerie = (0 until 720).map {
            if (it < 696) 600.0 else 600.0 + (it - 695) * 6.25 }
        val pltrSerie = (0 until 35).map { 178.0 + it * 0.8 }
        val zec = AssetDef("zec", "ZEC", "Zcash",
            Categoria.CRIPTO, "Kraken", "ZECUSD")
        val pltr = AssetDef("pltr", "PLTR", "Palantir",
            Categoria.ACCIONES, "Yahoo Finance", "PLTR")
        val quotes = mapOf(
            "zec" to Quote("zec", 750.0, 25.0, zecSerie,
                "Kraken", 1L),
            "pltr" to Quote("pltr", 205.75, 15.62, pltrSerie,
                "Yahoo Finance", 1L))
        val top = SenalDestacadaCore.top20_85(
            listOf(pltr, zec), quotes)
        assertTrue(top.isNotEmpty())
        assertEquals("zec", top.first().first.id)
        assertTrue(top.first().second.alcista)
    }

    @Test fun miedoBotonesYColores() {
        // Fase 101: botones 1 a 12 meses velas reales.
        assertEquals((1..12).map {
            if (it == 1) "1MES" else "${it}MESES" },
            MiedoGrafico90.temporalidades)
        assertTrue(MiedoGrafico90.temporalidades.none {
            MiedoGrafico90.esIntradia96(it) })
        assertEquals(30, MiedoGrafico90.dias("1MES"))
        assertEquals(60, MiedoGrafico90.dias("2MESES"))
        assertEquals(360, MiedoGrafico90.dias("12MESES"))
        assertEquals("MIEDO", MiedoGrafico90.zona(12))
        assertEquals("NEUTRAL", MiedoGrafico90.zona(50))
        assertEquals("CODICIA", MiedoGrafico90.zona(80))
    }

    @Test fun codigoFase96() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 113"))
        assertTrue(gradle.contains("1.1.96-fase111"))
        val base = leer("src/main/java/com/dujani/fenxi/" +
            "datos/BaseDatosLocal.kt")
        assertTrue(base.contains("Anthropic oficial"))
        assertTrue(base.contains("Netflix oficial"))
        assertTrue(base.contains("JPMorganChase oficial"))
        assertTrue(base.contains("variacionReal96"))
        val tarjeta = leer("src/main/java/com/dujani/fenxi/" +
            "noticias/NoticiasImpacto92.kt")
        assertTrue(!tarjeta.contains("if (destacada && quote"))
        assertTrue(tarjeta.contains("SIN SERIE REAL"))
        assertTrue(tarjeta.contains("OFICIAL · "))
        val cabecera = leer("src/main/java/com/dujani/fenxi/" +
            "diseno/PrimitivasCobreUi.kt")
        assertTrue(cabecera.contains("\"SEÑALES\""))
        assertTrue(cabecera.contains("\"INTELIGENTES\""))
        assertTrue(cabecera.contains("ACTUALIZANDO"))
    }
}
