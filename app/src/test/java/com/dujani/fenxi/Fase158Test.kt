// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase158Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun barrasFueraDeAnalisisIa() {
        val alg = leer("analisis/Algoritmos31.kt")
        assertTrue(alg.contains(
            "CONSENSO Y ALGORITMOS UNIFICADOS"))
        assertTrue(alg.contains("FUERA DE ANÁLISIS IA"))
        assertTrue(alg.contains("SESGO"))
        assertTrue(alg.contains("INVALIDACIÓN"))
        assertTrue(alg.contains("ResumenSecBreve158"))
        assertTrue(alg.contains("EvidenciaVisual158"))
        // Detalle tecnico solo al tocar.
        assertTrue(alg.contains("if (detalle) Text("))
        assertTrue(alg.contains("PRESIÓN COMPRADORA"))
    }

    @Test fun secCompletoSoloEnNoticias() {
        val detalle = leer(
            "pantallas/PantallasPrincipales.kt")
        assertFalse(detalle.contains(
            "PanelSecFicha155(state, def)"))
        assertTrue(detalle.contains(
            "RESULTADOS OFICIALES SEC COMPLETOS EN"))
        val sec = leer("noticias/SecCongreso155.kt")
        assertTrue(sec.contains(
            "seguidas.forEach { def -> " +
                "PanelSecFicha155(state, def) }"))
        assertTrue(sec.contains("ResumenSecBreve158"))
        assertTrue(sec.contains("RESUMEN SEC Y 8-K"))
        assertTrue(sec.contains("SIN ESA FUENTE"))
    }

    @Test fun version158() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("1.6.3-fase159"))
        assertTrue(gradle.contains("versionCode = 160"))
    }
}
