// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase127Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    @Test fun notificacionSoloContornoTodoLargo() {
        val diseno = leer(
            "src/main/java/com/dujani/fenxi/alertas/" +
                "Notificaciones111.kt")
        // Sin puntas negras fuera del contorno azul: el
        // bitmap queda transparente fuera y recortado.
        assertTrue(diseno.contains("drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)"))
        // Fase 133: la placa industrial cubre todo el
        // rectangulo, sin zonas grises ni negras.
        // Sin icono grande a la derecha ni cabecera
        // decorada: todo fuera del contorno se quita.
        assertTrue(!diseno.contains("setLargeIcon"))
        assertTrue(!diseno.contains(
            "DecoratedCustomViewStyle()"))
        // Abierta, cerrada y flotante con la misma tarjeta.
        assertTrue(diseno.contains("setCustomContentView"))
        assertTrue(diseno.contains(
            "setCustomBigContentView"))
        assertTrue(diseno.contains(
            "setCustomHeadsUpContentView"))
        val layout = leer(
            "src/main/res/layout/notificacion_tarjeta114.xml")
        // Todo el largo, sin fondo ni margenes.
        assertTrue(layout.contains("fitXY"))
        assertTrue(layout.contains("transparent"))
        assertTrue(!layout.contains("fitCenter"))
    }

    @Test fun version127() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 134"))
        assertTrue(gradle.contains("1.3.7-fase133"))
    }
}
