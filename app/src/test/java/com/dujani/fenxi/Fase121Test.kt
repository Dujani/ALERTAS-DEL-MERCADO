// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.Indicadores121
import com.dujani.fenxi.graficas.VelaOHLCV
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase121Test {
    private fun velas(n: Int = 120, volumen: Boolean = true) =
        (0 until n).map { i ->
            val base = 100.0 + i * 0.8 +
                kotlin.math.sin(i / 6.0) * 4
            VelaOHLCV(i * 900_000L, base, base + 2, base - 2,
                base + 0.5, if (volumen) 10.0 + i else null)
        }

    @Test fun nombresIzquierdaOchoIndicadores() {
        assertEquals(listOf("MAPA DE CALOR", "BOLLINGER",
            "VWAP", "ICHIMOKU", "FIBONACCI", "VOLUMEN",
            "RSI", "MACD"), Indicadores121.nombres)
    }

    @Test fun bollingerVwapIchimokuConVelasReales() {
        val v = velas()
        val banda = Indicadores121.bollinger(v).last()
        assertNotNull(banda)
        assertTrue(banda!!.first > banda.second)
        assertNotNull(Indicadores121.vwap(v).last())
        assertNotNull(Indicadores121.ichimoku(v).last())
        // Sin volumen real VWAP no se inventa.
        assertNull(Indicadores121.vwap(velas(volumen = false))
            .last())
    }

    @Test fun fibonacciPorcentajesImagen() {
        val fib = Indicadores121.fibonacci(velas().takeLast(36))
        assertEquals(listOf(0.0, 23.6, 38.2, 50.0, 61.8, 100.0),
            fib.map { it.first })
        assertTrue(fib.first().second > fib.last().second)
    }

    @Test fun rsiMacdYVolumen() {
        val v = velas()
        val rsi = Indicadores121.rsi(v).last()
        assertNotNull(rsi)
        assertTrue(rsi!! in 0.0..100.0)
        val macd = Indicadores121.macd(v)
        assertNotNull(macd.macd.last())
        assertNotNull(macd.senal.last())
        assertNotNull(macd.histograma.last())
    }

    @Test fun mapaCalorLibroKrakenYSinLibroNoInventa() {
        val json = """{"result":{"XXBTZUSD":{"bids":
            [["100.0","2.0",1],["99.0","1.0",1]],
            "asks":[["101.0","1.0",1]]}}}"""
        val libro = Indicadores121.parseLibroKraken(json)
        assertEquals(3, libro.size)
        assertEquals(2, libro.count { it.compra })
        val votoConLibro = Indicadores121.voto(velas(), libro)
        assertNotNull(votoConLibro.componentes["MAPA DE CALOR"])
        val votoSinLibro = Indicadores121.voto(velas())
        assertNull(votoSinLibro.componentes["MAPA DE CALOR"])
        assertTrue("MAPA DE CALOR" in
            Indicadores121.faltantes(velas(), emptyList()))
    }

    @Test fun votoInternoConDatoYSinDato() {
        val voto = Indicadores121.voto(velas())
        assertNotNull(voto.puntuacion)
        assertTrue(voto.puntuacion!! in -1.0..1.0)
        assertTrue(voto.conDato >= 6)
        val vacio = Indicadores121.voto(emptyList())
        assertNull(vacio.puntuacion)
        assertEquals(0, vacio.conDato)
    }

    @Test fun version121() {
        val gradle = File("app/build.gradle.kts").let {
            if (it.exists()) it.readText()
            else File("build.gradle.kts").readText()
        }
        assertTrue(gradle.contains("versionCode = 122"))
        assertTrue(gradle.contains("1.2.5-fase121"))
    }
}
