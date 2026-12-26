// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.mercados.parseBinanceKlines93
import com.dujani.fenxi.mercados.parseCoinGeckoMarketsQuotes
import com.dujani.fenxi.mercados.parseKrakenOhlcSerie93
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase93Test {
    @Test fun miniGraficaSerieRealCoinGeckoBinanceKraken() {
        val def = AssetDef("cg:zcash", "ZEC", "Zcash",
            Categoria.CRIPTO, "CoinGecko", "zcash", 2)
        val json = """[{"id":"zcash","symbol":"zec","name":"Zcash",
            "current_price":742.77,
            "price_change_percentage_24h":22.5,
            "sparkline_in_7d":{"price":[600.0,650.0,700.0,742.77]}}]"""
        val q = parseCoinGeckoMarketsQuotes(json, listOf(def), 1L)
            .firstOrNull()
        assertEquals("CoinGecko", q?.fuente)
        assertTrue((q?.serie?.size ?: 0) >= 2)
        assertEquals(listOf(10.0, 11.0), parseBinanceKlines93(
            """[[1,"9","11","8","10.0","1"],[2,"10","12","9","11.0","1"]]"""))
        assertEquals(listOf(10.0, 11.0), parseKrakenOhlcSerie93(
            """{"error":[],"result":{"ZECUSD":[[1,"9","11","8","10.0","1","1"],
            [2,"10","12","9","11.0","1","1"]],"last":2}}"""))
    }

    @Test fun correcciones93EnCodigo() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val principales = leer(
            "src/main/java/com/dujani/fenxi/pantallas/PantallasPrincipales.kt")
        assertTrue(principales.contains("DatoSinContorno93(\"ENTRAR\""))
        assertTrue(principales.contains("DatoSinContorno93(\"COBRAR GANANCIA\""))
        assertTrue(principales.contains("DatoSinContorno93(\"CORTAR PÉRDIDA\""))
        assertTrue(principales.contains("\"FILTRO\""))
        assertTrue(principales.contains("verFiltro93"))
        assertTrue(principales.contains("tamanoSp = 12"))
        assertTrue(!principales.contains("\"\$rojos85 EN ROJO\""))
        assertTrue(principales.contains("Arrangement.spacedBy(4.dp)"))
        val cabecera = leer(
            "src/main/java/com/dujani/fenxi/diseno/PrimitivasCobreUi.kt")
        assertTrue(cabecera.contains("Fase 96: SEÑALES arriba"))
        val main = leer("src/main/java/com/dujani/fenxi/MainActivity.kt")
        assertTrue(main.contains("Triple(\"NOTICIAS\""))
        assertTrue(!main.contains("Triple(\"OPORTUNIDADES\""))
        val red = leer(
            "src/main/java/com/dujani/fenxi/datos/BaseDatosLocal.kt")
        assertTrue(red.contains("coins/markets"))
        assertTrue(red.contains("sparkline=true"))
        assertTrue(red.contains("conSerieReal93"))
        val noticias = leer(
            "src/main/java/com/dujani/fenxi/noticias/NoticiasImpacto92.kt")
        assertTrue(noticias.contains("ancho completo"))
    }
}
