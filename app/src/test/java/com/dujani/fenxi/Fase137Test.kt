// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase137Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    private fun notificaciones(): String = leer(
        "src/main/java/com/dujani/fenxi/" +
            "alertas/Notificaciones111.kt")

    @Test fun completaComoYoutubeSinContorno() {
        val d = notificaciones()
        // Fase 137: fondo industrial de borde a borde,
        // sin marco ni contorno octogonal exterior y
        // coloreado de toda el area que Android permite.
        assertTrue(d.contains("Fase 139: informacion en toda la notificacion"))
        assertTrue(d.contains("setColorized(true)"))
        assertTrue(!d.contains("marcoDe"))
        assertTrue(!d.contains("setLargeIcon"))
        val abierta = leer(
            "src/main/res/layout/notificacion_tarjeta114.xml")
        val cerrada = leer(
            "src/main/res/layout/notificacion_tarjeta131.xml")
        assertTrue(abierta.contains("256dp"))
        assertTrue(cerrada.contains("48dp"))
        assertTrue(abierta.contains("#17202A"))
        assertTrue(cerrada.contains("#17202A"))
        assertTrue(abierta.contains("fitXY"))
    }

    @Test fun informacionAdaptadaSinEncimarse() {
        val d = notificaciones()
        // Alto real por mercado segun el espacio hasta
        // el pie reservado; si hay mas mercados de los
        // que caben se declara cuantos mas hay.
        assertTrue(d.contains("altoMercado = disponible"))
        assertTrue(d.contains("MERCADOS MÁS"))
        assertTrue(d.contains("tamEtiqueta"))
        assertTrue(d.contains("maxColumna"))
        assertTrue(d.contains("SIN DATO"))
    }

    @Test fun version137() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 157"))
        assertTrue(gradle.contains("1.6.1-fase157"))
    }
}
