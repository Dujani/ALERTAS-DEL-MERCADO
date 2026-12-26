// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase165Test {
    @Test fun anacroniaBotones() {
        val m = File("src/main/java/com/dujani/fenxi/" +
            "analisis/MaquinaTiempo149.kt").readText()
        assertTrue(m.contains("sin contorno exterior"))
        assertTrue(m.contains("CONFIRMACIÓN DE ENTRADA"))
        assertTrue(m.contains("\"NO ENTRAR\""))
        assertTrue(m.contains("\"COMPRAR\""))
        assertTrue(m.contains("\"VENDER\""))
    }

    @Test fun version165() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("1.7.4-fase170"))
        assertTrue(gradle.contains("versionCode = 171"))
    }
}
