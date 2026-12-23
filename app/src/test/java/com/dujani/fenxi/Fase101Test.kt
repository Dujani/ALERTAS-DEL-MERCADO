// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ia.Mlc85
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase101Test {
    @Test fun modelosRecientesEnCatalogo() {
        val g = Mlc85.catalogo.first { it.slug == "gemma-3-4b" }
        val p = Mlc85.catalogo.first { it.slug == "phi-4-mini" }
        assertEquals("GEMMA 3 4B", g.nombre)
        assertEquals("PHI-4 MINI", p.nombre)
        assertTrue(g.repoHf!!.contains("gemma-3-4b"))
        assertTrue(p.repoHf!!.contains("Phi-4-mini"))
        assertTrue(Mlc85.MOTIVO.startsWith("PRÓXIMAMENTE"))
    }
    @Test fun version101() {
        val gradle = File("app/build.gradle.kts").let {
            if (it.exists()) it.readText()
            else File("../app/build.gradle.kts").readText() }
        assertTrue(gradle.contains("1.1.86-fase101"))
        assertTrue(gradle.contains("versionCode = 103"))
    }
}
