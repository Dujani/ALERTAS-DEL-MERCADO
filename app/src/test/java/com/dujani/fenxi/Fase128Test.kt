// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Algoritmos31
import com.dujani.fenxi.analisis.Complemento128
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase128Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    private fun algoritmos(valor: Double?): List<Algoritmos31.Resultado> =
        Algoritmos31.nombres.map {
            Algoritmos31.Resultado(it, valor) }

    @Test fun consensoConjuntoSinDuplicar() {
        val indicadores = mapOf<String, Double?>(
            "MAPA DE CALOR" to 0.6, "BOLLINGER" to 0.4,
            "VWAP" to 0.8, "ICHIMOKU" to 0.8,
            "FIBONACCI" to 0.5, "VOLUMEN" to 0.7,
            "RSI" to 0.6, "MACD" to 0.9)
        val r = Complemento128.calcular(
            indicadores, algoritmos(60.0),
            noticiasImpacto = 70.0,
            noticiasDetalle = "3 NOTICIA(S) DEL ACTIVO",
            iaPuntuacion = 55.0, iaDetalle = "IA LOCAL",
            aprendizaje = listOf(50.0, 60.0, null, 40.0),
            miedoCodicia = 65)
        // VWAP, Ichimoku y Bollinger no votan dos veces.
        assertEquals(3, r.duplicadosQuitados)
        assertTrue((r.consenso ?: 0.0) > 40)
        assertTrue((r.confianza ?: 0.0) > 50)
        assertTrue(r.faltantes.isEmpty())
        assertTrue(r.decision.contains("ALCISTA"))
        val resumen = Complemento128.resumen(r)
        assertTrue(resumen.contains("CONSENSO CONJUNTO"))
        assertTrue(resumen.contains("CORRELACIÓN NO ES CAUSA"))
        assertTrue(resumen.contains("NO RECOMENDACIÓN"))
    }

    @Test fun sinDatosNoInventa() {
        val r = Complemento128.calcular(
            mapOf("RSI" to null, "MACD" to null),
            algoritmos(null))
        assertNull(r.consenso)
        assertNull(r.confianza)
        assertTrue(r.decision.contains("PRÓXIMAMENTE"))
        assertTrue(r.faltantes.isNotEmpty())
        assertTrue(Complemento128.resumen(r)
            .contains("PRÓXIMAMENTE"))
    }

    @Test fun faltantesDeclaradosYDuplicadoSoloConDato() {
        // Sin dato del indicador, su algoritmo equivalente
        // si vota: no se quita nada por duplicado.
        val r = Complemento128.calcular(
            mapOf("VWAP" to null), algoritmos(-50.0))
        assertEquals(0, r.duplicadosQuitados)
        assertTrue((r.consenso ?: 0.0) < 0)
        assertTrue(r.faltantes.any {
            it.contains("NOTICIAS RELEVANTES") })
        assertTrue(r.faltantes.any {
            it.contains("IA DISPONIBLE") })
    }

    @Test fun conectadoEnPanelYMiedoPropio() {
        val panel = leer(
            "src/main/java/com/dujani/fenxi/analisis/" +
                "Algoritmos31.kt")
        assertTrue(panel.contains("Complemento128.calcular"))
        assertTrue(panel.contains("COMPLEMENTO CONJUNTO"))
        assertTrue(panel.contains("Indicadores121.voto"))
        val miedo = leer(
            "src/main/java/com/dujani/fenxi/pantallas/" +
                "MiedoPropio120.kt")
        assertTrue(miedo.contains("aprendizaje(state)"))
        assertTrue(miedo.contains("indicadores121(state)"))
    }

    @Test fun version128() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 134"))
        assertTrue(gradle.contains("1.3.7-fase133"))
    }
}
