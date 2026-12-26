// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase122Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    @Test fun mapaCalorDifuminadoNoSolido() {
        val grafico = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "GraficoIndicadores121.kt")
        assertTrue(grafico.contains("difuminado"))
        assertTrue(grafico.contains("Brush.verticalGradient"))
        assertTrue(grafico.contains("Brush.radialGradient"))
        // Ya no bandas horizontales solidas de alfa alta.
        assertTrue(!grafico.contains(".10f + .45f"))
    }

    @Test fun ichimokuIdentificadoConSuColor() {
        val grafico = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "GraficoIndicadores121.kt")
        assertTrue(grafico.contains("\"ICHIMOKU\""))
        assertTrue(grafico.contains("0xFF7ED957"))
    }

    @Test fun graficaDeContornoAContorno() {
        val grafico = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "GraficoIndicadores121.kt")
        assertTrue(grafico.contains("val x0 = 2f"))
        assertTrue(grafico.contains("val x1 = size.width - 2f"))
        assertTrue(!grafico.contains("margenIzq"))
    }

    @Test fun version122() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 165"))
        assertTrue(gradle.contains("1.6.8-fase164"))
    }
}
