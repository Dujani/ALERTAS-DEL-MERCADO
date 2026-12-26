// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase167Test {
    @Test fun congresoNoEsBallena() {
        val pp = File("src/main/java/com/dujani/fenxi/" +
            "pantallas/PantallasPrincipales.kt").readText()
        assertTrue(pp.contains("no ballena"))
        assertTrue(pp.contains("MOVIMIENTOS GRANDES VERIFICADOS"))
        assertEquals(1, pp.split("PanelCongreso155(state")
            .size - 1)
    }

    @Test fun version167() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("1.7.2-fase168"))
        assertTrue(gradle.contains("versionCode = 169"))
    }
}
