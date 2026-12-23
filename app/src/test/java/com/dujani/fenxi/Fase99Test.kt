// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Algoritmos31
import com.dujani.fenxi.graficas.Vela
import com.dujani.fenxi.graficas.parseBinanceVelas99
import com.dujani.fenxi.graficas.parseCoinGeckoVelas99
import com.dujani.fenxi.ia.Mlc85
import com.dujani.fenxi.ia.Mlc99
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import kotlin.math.sin

class Fase99Test {
    @Test fun velasBinanceYCoinGeckoReales() {
        val binance = parseBinanceVelas99(
            """[[1700000000000,"100","110","90","105","12.5"],""" +
            """[1700003600000,"105","115","95","112","9"]]""")
        assertEquals(2, binance.size)
        assertEquals(105.0, binance[0].cierre, 0.001)
        assertEquals(12.5, binance[0].volumen, 0.001)
        val cg = parseCoinGeckoVelas99(
            """[[1700000000000,100,110,90,105]]""")
        assertEquals(1, cg.size)
        assertEquals(0.0, cg[0].volumen, 0.001)
    }

    @Test fun indicadoresCon120VelasSinRojo() {
        // Con 120 velas reales ADX, Ichimoku, ATR y Aroon
        // calculan; con 24 quedaban PRÓXIMAMENTE sin velas.
        val velas = (0 until 120).map { i ->
            val base = 100.0 + i * 0.5 + sin(i / 5.0) * 3
            Vela(i * 3_600_000L, base, base + 2, base - 2,
                base + 1, 1000.0 + i)
        }
        val serie = velas.map { it.cierre }
        val r = Algoritmos31.calcular(serie, velas)
        for (nombre in listOf("ADX", "ICHIMOKU", "ATR", "AROON")) {
            val res = r.first { it.nombre.uppercase().contains(nombre) }
            assertNotNull(nombre + " sin dato con 120 velas",
                res.puntuacion)
        }
        val r24 = Algoritmos31.calcular(serie.takeLast(24),
            velas.takeLast(24))
        assertNull(r24.first { it.nombre.uppercase().contains("ICHIMOKU") }
            .puntuacion)
    }

    @Test fun mlcOperativoSoloModeloCompilado() {
        assertEquals("QWEN3 0.6B", Mlc99.MODELO_COMPILADO)
        assertEquals("qwen3_q4f16_0", Mlc99.MODEL_LIB)
        assertTrue(Mlc85.OPERATIVO99.contains("INCLUIDA EN LA APK"))
        assertTrue(Mlc85.MOTIVO.startsWith("PRÓXIMAMENTE"))
        assertTrue(File("libs/tvm4j_core.jar").exists())
        assertTrue(File(
            "src/main/java/ai/mlc/mlcllm/JSONFFIEngine.java")
            .exists())
    }

    @Test fun chipSinEstrangularYVersion99() {
        val primitivas = File("src/main/java/com/dujani/fenxi/" +
            "diseno/PrimitivasPantallasUi.kt").readText()
        assertTrue(primitivas.contains("Fase 99: sin fillMaxWidth"))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 101"))
        assertTrue(gradle.contains("1.1.84-fase99"))
        assertTrue(gradle.contains("tvm4j_core.jar"))
    }
}
