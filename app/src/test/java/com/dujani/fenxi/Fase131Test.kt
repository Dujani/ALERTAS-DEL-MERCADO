// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase131Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    @Test fun primerContornoFueraYAnchos30() {
        val primitivas = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "PrimitivasPantallasUi.kt")
        // Sin el primer contorno del centro en la grafica;
        // queda el exterior acercado a los botones.
        val grafico = primitivas.substringAfter("fun Grafico43")
            .substringBefore("fun serieEnVivo119")
        assertTrue(!grafico.contains("MarcoMetal44()"))
        assertTrue(grafico.contains("rellenoContorno69(2f)"))
        val indicadores = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "GraficoIndicadores121.kt")
        // Volumen, RSI y MACD 30 por ciento menos anchos.
        assertTrue(indicadores.contains(
            "\"VOLUMEN\" to 1.0f * 0.90f * 0.70f"))
        assertTrue(indicadores.contains(
            "\"RSI\" to 1.45f * 0.60f * 0.70f"))
        assertTrue(indicadores.contains(
            "\"MACD\" to 1.45f * 0.50f * 0.70f"))
    }

    @Test fun notificacionCompletaSinZorroDerecha() {
        val diseno = leer(
            "src/main/java/com/dujani/fenxi/alertas/" +
                "Notificaciones111.kt")
        // Sin zorro a la derecha ni negro fuera del azul.
        assertTrue(!diseno.contains("setLargeIcon"))
        assertTrue(diseno.contains("clipPath(marco)"))
        // Altura real de sentimiento y niveles ajustados.
        assertTrue(diseno.contains(
            "val h = 700 + mercados.size * 220"))
        assertTrue(diseno.contains("maxColumna"))
        val abierta = leer(
            "src/main/res/layout/notificacion_tarjeta114.xml")
        val cerrada = leer(
            "src/main/res/layout/notificacion_tarjeta131.xml")
        // Completa todo el ancho y largo, sin recorte.
        assertTrue(abierta.contains("256dp"))
        assertTrue(cerrada.contains("64dp"))
        assertTrue(abierta.contains("fitXY"))
        assertTrue(cerrada.contains("fitXY"))
        assertTrue(abierta.contains("transparent"))
        assertTrue(cerrada.contains("transparent"))
    }

    @Test fun version131() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 132"))
        assertTrue(gradle.contains("1.3.5-fase131"))
    }
}
