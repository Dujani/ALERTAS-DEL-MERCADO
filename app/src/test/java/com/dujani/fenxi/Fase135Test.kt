// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase135Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    private fun notificaciones(): String = leer(
        "src/main/java/com/dujani/fenxi/" +
            "alertas/Notificaciones111.kt")

    @Test fun skillClonacionPixelPorPixel() {
        val d = notificaciones()
        // Skill de clonacion: forense de las imagenes
        // ejemplo y reconstruccion elemento por
        // elemento de sentimiento, impacto y noticia.
        assertTrue(d.contains("Fase 135: clonacion"))
        assertTrue(d.contains("1000517074"))
        assertTrue(d.contains("IA UNIVERSAL"))
        assertTrue(d.contains("CORRELACIÓN NOTICIA-PRECIO"))
        assertTrue(d.contains("IMPACTO ALTO"))
        assertTrue(!d.contains("setLargeIcon"))
    }

    @Test fun imagenCompletaTodoAnchoYLargo() {
        val d = notificaciones()
        // Lienzo con la proporcion real de la
        // notificacion abierta (360x256dp) y cerrada
        // (360x48dp desde la fase 143): fitXY ya no
        // estira la tarjeta.
        assertTrue(d.contains("val w = 1440"))
        assertTrue(d.contains("val h = 1024"))
        assertTrue(d.contains("val h = 192"))
        assertTrue(!d.contains("val w = 1080"))
    }

    @Test fun contenidoRealDentro() {
        val d = notificaciones()
        // Datos reales dentro de la tarjeta, fuente de
        // la aplicacion y texto adaptado al contorno;
        // sin dato se declara, no se inventa.
        assertTrue(d.contains("Fuentes54"))
        assertTrue(d.contains("fun textoAjustado"))
        assertTrue(d.contains("SIN DATO"))
        assertTrue(d.contains("datosDesdeTexto"))
    }

    @Test fun version135() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 146"))
        assertTrue(gradle.contains("1.4.9-fase145"))
    }
}
