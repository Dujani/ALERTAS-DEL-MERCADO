// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.diseno.TemporalidadPersistente143
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase143Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    @Test fun notificacionCompletaLargoAncho143() {
        val d = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/Notificaciones111.kt")
        // Expandida como imagen grande de la plantilla
        // del sistema: borde a borde a todo ancho y
        // todo largo, sin margenes grises de la vista
        // personalizada de Android 12+.
        assertTrue(d.contains("BigPictureStyle()"))
        assertTrue(d.contains(".bigPicture(tarjeta)"))
        assertTrue(d.contains("bigLargeIcon(null as Bitmap?)"))
        assertTrue(d.contains("setBigContentTitle(\"\")"))
        assertTrue(!d.contains("setCustomBigContentView"))
        // Cerrada y flotante en su alto real de 48dp.
        assertTrue(d.contains("val w = 1440; val h = 192"))
        val cerrada = leer(
            "src/main/res/layout/notificacion_tarjeta131.xml")
        assertTrue(cerrada.contains("48dp"))
        assertTrue(cerrada.contains("fitXY"))
    }

    @Test fun temporalidadPersistente143() {
        // Solo temporalidades reales de la grafica; una
        // guardada invalida cae a 15M sin inventar.
        assertEquals("5M",
            TemporalidadPersistente143.valida143("5m"))
        assertEquals("4H",
            TemporalidadPersistente143.valida143("4H"))
        assertEquals("15M",
            TemporalidadPersistente143.valida143("99X"))
        val g = leer("src/main/java/com/dujani/fenxi/" +
            "diseno/PrimitivasPantallasUi.kt")
        assertTrue(g.contains(
            "object TemporalidadPersistente143"))
        assertTrue(g.contains("temporalidad_grafica"))
        assertTrue(g.contains(
            "val tiempo = TemporalidadPersistente143.actual"))
        assertTrue(!g.contains(
            "var tiempo by remember { mutableStateOf(tiempoInicial) }"))
        val main = leer("src/main/java/com/dujani/fenxi/" +
            "MainActivity.kt")
        assertTrue(main.contains(
            "TemporalidadPersistente143"))
    }

    @Test fun version143() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 165"))
        assertTrue(gradle.contains("1.6.8-fase164"))
    }
}
