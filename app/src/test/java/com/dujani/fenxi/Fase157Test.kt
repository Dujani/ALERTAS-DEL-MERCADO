// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Algoritmos31
import com.dujani.fenxi.analisis.Familias157
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase157Test {
    @Test fun catalogoUnico68() {
        val catalogo = Familias157.catalogo()
        assertEquals(68, catalogo.size)
        assertEquals(50, Algoritmos31.nombres.size)
        assertEquals(18, Familias157.extras.size)
        // Cada uno de los 50 en una familia, sin repetir.
        assertEquals(50, Familias157.familiaDe50.size)
        val conteo = Familias157.conteoPorFamilia()
        assertEquals(9, conteo.size)
        assertEquals(68, conteo.values.sum())
        // VWAP/Ichimoku/Bollinger de la grafica y
        // miedo/codicia no se cuentan aparte.
        assertFalse(catalogo.any { it.nombre == "VWAP" })
        assertFalse(catalogo.any {
            it.nombre == "Miedo/codicia" })
    }

    @Test fun nueveFamiliasUnaBarra() {
        val resultados = Algoritmos31.nombres.mapIndexed {
                i, nombre ->
            Algoritmos31.Resultado(nombre,
                if (i % 3 == 0) null else (i - 25).toDouble(),
                "FALTAN VELAS") }
        val votos = Familias157.votar(resultados,
            mapOf("VWAP" to 0.5, "RSI" to -0.2),
            listOf("Transformer profundo" to 10.0,
                "Refuerzo profundo Q" to null,
                "Autosupervisado" to null,
                "Federado local FedAvg" to 5.0),
            ia = 20.0, noticias = 30.0, miedo = 55)
        assertEquals(9, votos.size)
        // VWAP de grafica vota una vez en tendencia.
        val tendencia = votos[0]
        assertTrue(tendencia.detalle.any {
            it.first.contains("gráfica") &&
                it.second == 50.0 })
        assertEquals(1, tendencia.detalle.count {
            it.first.startsWith("VWAP") })
        // Noticias relevantes/EDGAR/Congreso no repiten
        // voto ni consenso en la familia.
        val noticias = votos[7]
        assertTrue(noticias.detalle.any {
            it.first.contains("SEC EDGAR") &&
                it.second == null })
        // Sin dato: PRÓXIMAMENTE con motivo, no inventado.
        assertTrue(votos.all { it.total > 0 })
    }

    @Test fun panelUnificadoEnCodigo() {
        val alg = File("src/main/java/com/dujani/fenxi/" +
            "analisis/Algoritmos31.kt").readText()
        assertTrue(alg.contains("CONSENSO FINAL ÚNICO"))
        assertTrue(alg.contains("PanelFamilias157"))
        assertFalse(alg.contains("LOS 50 ALGORITMOS\""))
        assertFalse(alg.contains("filaApartado"))
        val comp = File("src/main/java/com/dujani/fenxi/" +
            "analisis/Complemento128.kt").readText()
        assertTrue(comp.contains("36 to \"VWAP\""))
        assertTrue(comp.contains("40 to \"BOLLINGER\""))
    }

    @Test fun version157() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("1.7.5-fase171"))
        assertTrue(gradle.contains("versionCode = 172"))
    }
}
