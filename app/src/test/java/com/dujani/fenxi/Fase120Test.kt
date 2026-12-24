// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.nucleo.Quote
import com.dujani.fenxi.pantallas.MiedoPropio120
import com.dujani.fenxi.seguridad.PaisReal120
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase120Test {
    private fun estado() = UiState(quotes = mapOf(
        "btc" to Quote("btc", 100000.0, 2.0,
            (1..40).map { 90000.0 + it * 200 }, "Kraken",
            System.currentTimeMillis(), variacion1h = 0.8,
            volumenRatio = 1.6),
        "eth" to Quote("eth", 3000.0, 1.0,
            (1..40).map { 2800.0 + it * 4 }, "Kraken",
            System.currentTimeMillis(), variacion1h = 0.5,
            volumenRatio = 1.3)))

    @Test fun calculoPropioConDatosReales() {
        val r = MiedoPropio120.calcular(estado(), 54.0, 12,
            emptyMap())
        assertNotNull(r.valor)
        assertTrue(r.valor!! in 0..100)
        assertTrue(r.medidos >= 4)
        // IA sin analisis reciente: declarada sin dato.
        assertTrue("IA DISPONIBLE" in r.faltantes)
    }

    @Test fun sinDatosNoInventa() {
        val r = MiedoPropio120.calcular(UiState(), null, null,
            emptyMap())
        assertNull(r.valor)
        // Fase 128: aprendizaje tambien vota, 9 componentes.
        assertEquals(9, r.faltantes.size)
    }

    @Test fun parsersCoinGecko() {
        assertEquals(54.5, MiedoPropio120.parseDominancia(
            """{"data":{"market_cap_percentage":{"btc":54.5}}}""")!!,
            0.001)
        assertEquals(2, MiedoPropio120.parseTendencias(
            """{"coins":[{},{}]}"""))
        assertNull(MiedoPropio120.parseDominancia("{}"))
    }

    @Test fun aprendizajeAjustaPesos() {
        val anterior = MiedoPropio120.Resultado(80, "", 0L, listOf(
            MiedoPropio120.Componente("VOLATILIDAD", 85.0, ""),
            MiedoPropio120.Componente("NOTICIAS", 15.0, "")))
        val pesos = MiedoPropio120.aprender(emptyMap(), anterior,
            100.0, 103.0)
        assertTrue(pesos["VOLATILIDAD"]!! > pesos["NOTICIAS"]!!)
    }

    @Test fun historialYPesosIdaYVuelta() {
        val h = listOf(1000L to 13, 2000L to 55)
        assertEquals(h, MiedoPropio120.decodificarHistorial(
            MiedoPropio120.codificarHistorial(h)))
        val p = mapOf("VOLUMEN" to 1.2)
        assertEquals(p, MiedoPropio120.decodificarPesos(
            MiedoPropio120.codificarPesos(p)))
    }

    @Test fun paisRealNoEsElDelIdiomaConfigurado() {
        // Mexico con idioma es-US: manda la red movil MX,
        // no el US del idioma configurado.
        assertEquals("MX" to "RED MÓVIL",
            PaisReal120.elegirPais("mx", "mx", "MX", "US"))
        assertEquals("MX" to "SIM",
            PaisReal120.elegirPais("", "mx", null, "US"))
        assertEquals("MX" to "ZONA HORARIA",
            PaisReal120.elegirPais(null, null, "MX", "US"))
        assertEquals("US" to "IDIOMA CONFIGURADO",
            PaisReal120.elegirPais(null, "", "ZZ", "US"))
        assertNull(PaisReal120.elegirPais(null, "", "ZZ", ""))
        assertNull(PaisReal120.normalizar("MEX"))
        assertNull(PaisReal120.normalizar("zz"))
    }

    @Test fun iconosNoticiasTamanoNormal() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val icono = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/diseno/IconoOficialUi.kt").readText()
        // El glifo no se unifica a 16/13: conserva su
        // tamano normal en la placa de 48.
        assertTrue(icono.contains(
            "androidx.compose.material3.Text("))
        assertTrue(icono.contains("else -> .50f"))
        assertTrue(icono.contains("glifo.length == 3 -> .31f"))
    }
}
