// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase125Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    @Test fun mapaCalorTenueDifuminadoSinTaparVelas() {
        val grafico = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "GraficoIndicadores121.kt")
        // Color tenue difuminado, no tan intenso.
        assertTrue(grafico.contains("alpha = .07f"))
        assertTrue(grafico.contains(".02f + .13f * intensidad"))
        assertTrue(grafico.contains("altoFila * 5.0f"))
        // Ya no el pico intenso de la fase 122.
        assertTrue(!grafico.contains(".05f + .30f"))
        assertTrue(!grafico.contains("alpha = .16f"))
        // Velas distinguibles encima del difuminado.
        assertTrue(grafico.contains("se distingan"))
        assertTrue(grafico.contains("Color.Black.copy(alpha = .35f)"))
    }

    @Test fun version125() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 150"))
        assertTrue(gradle.contains("1.5.3-fase149"))
    }
}
