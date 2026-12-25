// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ajustes.Fuentes54
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase140Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    @Test fun familiaCanvasSigueLaFuenteElegida() {
        assertEquals("PERSONALIZADA",
            Fuentes54.familiaCanvas140("PERSONALIZADA"))
        assertEquals("SERIF",
            Fuentes54.familiaCanvas140("serif"))
        assertEquals("MONO",
            Fuentes54.familiaCanvas140("MONO"))
        assertEquals("REDONDA",
            Fuentes54.familiaCanvas140("REDONDA"))
        assertEquals("SISTEMA",
            Fuentes54.familiaCanvas140("SISTEMA"))
        assertEquals("SISTEMA",
            Fuentes54.familiaCanvas140("OTRA"))
    }

    @Test fun graficaSinFuenteFijaDelSistema() {
        val grafico = leer("src/main/java/com/dujani/fenxi/" +
            "diseno/GraficoIndicadores121.kt")
        // Letras, numeros y porcentajes de la grafica y las
        // mini ventanas con la fuente actual elegida.
        assertTrue(grafico.contains("typefaceCanvas140"))
        assertTrue(grafico.contains("LocalTema48.current"))
        assertFalse(grafico.contains("DEFAULT_BOLD"))
        val primitivas = leer("src/main/java/com/dujani/" +
            "fenxi/diseno/PrimitivasPantallasUi.kt")
        assertFalse(primitivas.contains("DEFAULT_BOLD"))
        listOf("pantallas/MiedoGrafico90.kt",
            "pantallas/MiedoPropio120.kt").forEach { ruta ->
            val texto = leer("src/main/java/com/dujani/" +
                "fenxi/" + ruta)
            assertTrue(texto.contains("typefaceCanvas140"))
            assertFalse(texto.contains("isFakeBoldText"))
        }
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 146"))
        assertTrue(gradle.contains("1.4.9-fase145"))
    }
}
