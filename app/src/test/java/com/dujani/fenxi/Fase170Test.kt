// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase170Test {
    @Test fun textoHorizontal() {
        val sec = File("src/main/java/com/dujani/fenxi/" +
            "noticias/SecCongreso155.kt").readText()
        assertTrue(sec.contains("ancho completo"))
        assertTrue(sec.contains("softWrap = true"))
    }

    @Test fun version170() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("1.7.4-fase170"))
        assertTrue(gradle.contains("versionCode = 171"))
    }
}
