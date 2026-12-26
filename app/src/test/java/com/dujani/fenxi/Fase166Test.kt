// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase166Test {
    @Test fun ordenRealSinBloques() {
        val imp = File("src/main/java/com/dujani/fenxi/" +
            "noticias/NoticiasImpacto92.kt").readText()
        assertTrue(imp.contains("impacto histórico"))
        val sec = File("src/main/java/com/dujani/fenxi/" +
            "noticias/SecCongreso155.kt").readText()
        assertTrue(sec.contains("mezclado166"))
        assertTrue(sec.contains("sin bloque SEC"))
        assertTrue(sec.contains("sin bloque Rastreador"))
    }

    @Test fun version166() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("1.7.4-fase170"))
        assertTrue(gradle.contains("versionCode = 171"))
    }
}
