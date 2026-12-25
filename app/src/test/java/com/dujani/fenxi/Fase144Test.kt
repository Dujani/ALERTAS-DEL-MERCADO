// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase144Test {
    private fun leer(ruta: String) = File(ruta).readText()

    @Test fun barraProgresoCalculoPropio144() {
        val ui = leer("src/main/java/com/dujani/fenxi/" +
            "pantallas/PantallasPrincipales.kt")
        val bloque = ui.substringAfter("Fase 144:")
            .substringBefore("val pool62")
        assertTrue(bloque.contains("Barra43("))
        assertTrue(bloque.contains("GROSOR_BARRA103"))
        assertTrue(bloque.contains("(c.valor ?: 0.0) / 100.0"))
        assertTrue(bloque.contains("Color.Transparent"))
        assertFalse(bloque.contains("c.valor.toInt().toString()"))
        assertFalse(bloque.contains("c.detalle"))
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 148"))
        assertTrue(gradle.contains("1.5.1-fase147"))
    }
}
