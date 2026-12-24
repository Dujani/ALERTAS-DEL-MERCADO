// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase126Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    @Test fun anchosVolumenRsiMacdYsinFondoNegro() {
        val grafico = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "GraficoIndicadores121.kt")
        // Volumen 10% menos, RSI 40% menos, MACD 50% menos.
        assertTrue(grafico.contains("1.0f * 0.90f"))
        assertTrue(grafico.contains("1.45f * 0.60f"))
        assertTrue(grafico.contains("1.45f * 0.50f"))
        // Sin fondo negro tras los nombres a la izquierda.
        assertTrue(!grafico.contains("0xFF050505"))
        assertTrue(grafico.contains("sin fondo negro"))
        val primitivas = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "PrimitivasPantallasUi.kt")
        // La grafica ya no pinta el degradado negro solido:
        // mismo fondo de placa de la aplicacion.
        assertTrue(!primitivas.contains(
            "Color(0xFF000000), Color(0xFF000000)"))
        assertTrue(primitivas.contains("Fase 126: sin fondo negro"))
        val notif = leer(
            "src/main/res/layout/notificacion_tarjeta114.xml")
        assertTrue(!notif.contains("#05080A"))
        assertTrue(notif.contains("transparent"))
    }

    @Test fun version126() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 128"))
        assertTrue(gradle.contains("1.3.1-fase127"))
    }
}
