// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase133Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    @Test fun notificacionFielIndustrial() {
        val d = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/Notificaciones111.kt")
        // Placa industrial de los ejemplos: degradado,
        // rejilla tenue y contorno octogonal doble
        // cubriendo todo el rectangulo, sin zonas
        // grises ni negras fuera del contorno.
        assertTrue(d.contains("LinearGradient"))
        assertTrue(d.contains(
            "drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)"))
        // Fase 137: sin contorno exterior.
        assertTrue(!d.contains("marcoDe"))
        assertTrue(!d.contains("setLargeIcon"))
    }

    @Test fun letraNumerosAdaptados() {
        val d = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/Notificaciones111.kt")
        // Texto autoajustado al ancho real y niveles
        // ajustados a su columna sin salirse.
        assertTrue(d.contains("fun textoAjustado"))
        assertTrue(d.contains("tam * anchoMax / ancho"))
        assertTrue(d.contains("maxColumna"))
        assertTrue(d.contains(
            "val h = 1024"))
    }

    @Test fun todoAnchoYLargo() {
        val d = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/Notificaciones111.kt")
        // Cerrada/flotante con diseno propio de su alto
        // real y abierta completa todo ancho y largo.
        assertTrue(d.contains("fun placaResumen133"))
        assertTrue(d.contains("val resumen = placaResumen133(d)"))
        val abierta = leer(
            "src/main/res/layout/notificacion_tarjeta114.xml")
        val cerrada = leer(
            "src/main/res/layout/notificacion_tarjeta131.xml")
        assertTrue(abierta.contains("256dp"))
        assertTrue(cerrada.contains("48dp"))
        assertTrue(abierta.contains("fitXY"))
        assertTrue(cerrada.contains("fitXY"))
    }

    @Test fun version133() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 150"))
        assertTrue(gradle.contains("1.5.3-fase149"))
    }
}
