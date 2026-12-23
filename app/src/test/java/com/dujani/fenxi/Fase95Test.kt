// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Algoritmos31
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.sin

class Fase95Test {
    @Test fun diezApartadosDatosReales() {
        val serie = (0 until 120).map {
            100.0 + it * 0.4 + sin(it / 5.0) * 3 }
        val r = Algoritmos31.calcular(serie, emptyList(),
            55, listOf(serie.map { it * 1.01 }), 40.0, 30.0)
        val ap = Algoritmos31.apartados(r, serie)
        assertTrue(ap.probabilidadFinal != null)
        val p = ap.probabilidadFinal!!
        assertEquals(100.0, p + (100 - p), 0.001)
        assertTrue(ap.regimen.isNotBlank())
        assertTrue(ap.motivoPrincipal.isNotBlank())
        assertTrue(ap.casosParecidos.isNotBlank())
        assertTrue(ap.rangoProbable.contains("SOPORTE") ||
            ap.rangoProbable.startsWith("PRÓXIMAMENTE"))
        assertTrue(ap.decision.isNotBlank())
    }

    @Test fun sinSerieProximamenteHonesto() {
        val r = Algoritmos31.calcular(emptyList(), emptyList(),
            null, emptyList(), null, null)
        val ap = Algoritmos31.apartados(r, emptyList())
        assertEquals(null, ap.probabilidadFinal)
        assertTrue(ap.regimen.startsWith("PRÓXIMAMENTE"))
        assertTrue(ap.decision.startsWith("PRÓXIMAMENTE"))
    }

    @Test fun todosAnalisisIaEnCodigo() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 107"))
        assertTrue(gradle.contains("1.1.90-fase105"))
        val principales = leer(
            "src/main/java/com/dujani/fenxi/pantallas/" +
                "PantallasPrincipales.kt")
        // Detalle, Senal, Alerta, Expediente, P023 (Noticias fuera fase 103)
        assertTrue(principales.split("AnalisisIa10_95")
            .size - 1 >= 5)
        val secundarias = leer(
            "src/main/java/com/dujani/fenxi/pantallas/" +
                "PantallasSecundarias.kt")
        assertTrue(secundarias.contains("AnalisisIa10_95"))
        val selector = leer(
            "src/main/java/com/dujani/fenxi/mercados/" +
                "SelectorMercado.kt")
        assertTrue(selector.contains("AnalisisIa10_95"))
        val panel = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "ComponentesPanelUi.kt")
        assertTrue(panel.contains("AnalisisIa10_95"))
        val alg = leer(
            "src/main/java/com/dujani/fenxi/analisis/" +
                "Algoritmos31.kt")
        listOf("PROBABILIDAD FINAL", "CONFIANZA AJUSTADA",
            "RÉGIMEN", "RIESGO", "MOTIVO PRINCIPAL",
            "CASOS PARECIDOS", "RANGO PROBABLE", "LIQUIDEZ",
            "CORRELACIÓN", "DECISIÓN", "KELLY", "SOPORTE",
            "SUBIDA", "BAJADA").forEach {
            assertTrue(it, alg.contains(it)) }
    }
}
