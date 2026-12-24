// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ia.Mlc85
import com.dujani.fenxi.alertas.Alertas101
import com.dujani.fenxi.nucleo.Quote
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
        assertTrue(gradle.contains("1.1.95-fase110"))
        assertTrue(gradle.contains("versionCode = 112"))
    }

    @Test fun alertas101CatalogoYRojoHonesto() {
        assertTrue(Alertas101.catalogo.size >= 17)
        val rojos = Alertas101.catalogo.filter { it.motivoRojo != null }
        assertEquals(4, rojos.size)
        assertTrue(rojos.all { it.motivoRojo!!.contains("SIN FUENTE") })
        val q = Quote("bitcoin", 100.0, 20.0, listOf(90.0, 95.0),
            "prueba", 0L, volumenRatio = 3.0)
        val avisos = Alertas101.detectar(listOf(q), 10 * 3600_000L)
        assertTrue(avisos.any { it.first == "volumen-volatilidad" })
        assertTrue(avisos.any { it.first == "fuente-caida" })
    }
}
