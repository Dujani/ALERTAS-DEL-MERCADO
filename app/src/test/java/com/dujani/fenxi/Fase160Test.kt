// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase160Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun botonesOcultosYOperativoFuera() {
        val tarjeta = leer("noticias/TarjetaOficial156.kt")
        assertFalse(tarjeta.contains(
            "VER CONSENSO IA Y ALGORITMOS"))
        val sec = leer("noticias/SecCongreso155.kt")
        assertFalse(sec.contains("-> \"OPERATIVO\""))
        assertTrue(sec.contains("abrirFicha"))
    }

    @Test fun tapAbreFichaYBotonesTitular() {
        val pp = leer("pantallas/PantallasPrincipales.kt")
        assertTrue(pp.contains("nav.abrirActivo(def160)"))
        val imp = leer("noticias/NoticiasImpacto92.kt")
        assertTrue(imp.contains("ABRIR TITULAR "))
        assertTrue(imp.contains("ABRIR DOCUMENTO OFICIAL"))
    }

    @Test fun version160() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("1.6.6-fase162"))
        assertTrue(gradle.contains("versionCode = 163"))
    }
}
