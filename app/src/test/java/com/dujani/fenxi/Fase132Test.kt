// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase132Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    @Test fun anchosUniformesCincoPorCiento() {
        val indicadores = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "GraficoIndicadores121.kt")
        // Volumen y RSI mismo ancho/alto 5% menos y MACD
        // ajustado a ese ancho: los tres uniformes.
        assertTrue(indicadores.contains(
            "val pesoUniforme132 = 0.63f * 0.95f"))
        assertTrue(indicadores.contains(
            "\"VOLUMEN\" to pesoUniforme132"))
        assertTrue(indicadores.contains(
            "\"RSI\" to pesoUniforme132"))
        assertTrue(indicadores.contains(
            "\"MACD\" to pesoUniforme132"))
    }

    @Test fun textosOcultosYMapaRojo() {
        val primitivas = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "PrimitivasPantallasUi.kt")
        val grafico = primitivas.substringAfter("fun Grafico43")
            .substringBefore("fun serieEnVivo119")
        // Ocultos botones flotantes y próximamente mapa.
        assertTrue(!grafico.contains(
            "BOTONES FLOTANTES COMPRA/VENTA"))
        assertTrue(!grafico.contains(
            "SIN DATO REAL EN ESTE MERCADO"))
        // MAPA DE CALOR rojo solo si no disponible.
        assertTrue(grafico.contains("colorTexto = if (nombre =="))
        assertTrue(grafico.contains("libro121.isEmpty()"))
        val indicadores = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "GraficoIndicadores121.kt")
        assertTrue(indicadores.contains("libro.isEmpty()"))
        assertTrue(indicadores.contains(
            "android.graphics.Color.rgb(230, 59, 59)"))
    }

    @Test fun botonesIntermitentesContinuos() {
        val indicadores = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "GraficoIndicadores121.kt")
        // Visibles 6 s, ocultos 4 s, repiten cada 10 s
        // mientras la detección siga; detección nueva
        // reinicia el ciclo al momento.
        assertTrue(indicadores.contains(
            "edad130 = (edad130 + 250L) % 10_000L"))
        assertTrue(indicadores.contains(
            "while (botones130.isNotEmpty())"))
        assertTrue(indicadores.contains("edad130 < 6_000L"))
    }

    @Test fun version132() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 133"))
        assertTrue(gradle.contains("1.3.6-fase132"))
    }
}
