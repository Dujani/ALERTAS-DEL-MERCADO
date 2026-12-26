// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase162Test {
    @Test fun ordenEstrictoImpacto() {
        val imp = File("src/main/java/com/dujani/fenxi/" +
            "noticias/NoticiasImpacto92.kt").readText()
        assertTrue(imp.contains("orden estricto"))
        assertFalse(imp.contains("it.second.grupo"))
        assertTrue(imp.contains("15_000L"))
        val pp = File("src/main/java/com/dujani/fenxi/" +
            "pantallas/PantallasPrincipales.kt").readText()
        assertFalse(pp.contains(
            "Etiqueta43(\"SENTIMIENTO DEL MERCADO\")"))
        assertFalse(pp.contains(
            "Boton43(\"ACTIVAR ALERTAS DE NOTICIAS\")"))
    }

    @Test fun version162() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("1.7.3-fase169"))
        assertTrue(gradle.contains("versionCode = 170"))
    }
}
