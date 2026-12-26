// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase169Test {
    @Test fun analisisIaLimpio() {
        val a = File("src/main/java/com/dujani/fenxi/" +
            "analisis/Algoritmos31.kt").readText()
        assertFalse(a.contains("INVALIDACIÓN SI EL PRECIO"))
        assertTrue(a.contains("CON CONFIANZA"))
        val sec = File("src/main/java/com/dujani/fenxi/" +
            "noticias/SecCongreso155.kt").readText()
        assertTrue(sec.contains("oculto sin documento"))
    }

    @Test fun version169() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("1.7.4-fase170"))
        assertTrue(gradle.contains("versionCode = 171"))
    }
}
