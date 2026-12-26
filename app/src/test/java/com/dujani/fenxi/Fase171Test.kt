// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase171Test {
    @Test fun consensoPrimeraFamilia() {
        val a = File("src/main/java/com/dujani/fenxi/" +
            "analisis/Algoritmos31.kt").readText()
        assertTrue(a.contains("primera familia arriba"))
        assertTrue(a.contains("desglose171"))
        assertTrue(a.contains("PROBABILIDAD FINAL"))
    }

    @Test fun version171() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("1.7.5-fase171"))
        assertTrue(gradle.contains("versionCode = 172"))
    }
}
