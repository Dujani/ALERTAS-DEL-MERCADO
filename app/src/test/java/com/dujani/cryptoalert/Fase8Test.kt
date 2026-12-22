package com.dujani.cryptoalert

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Fase 8: escenarios con probabilidades estimadas que suman 100,
// puntuación oportunidad/riesgo con desglose, simulador de ventanas
// históricas reales, informes/investigación exportables y estado de
// escenarios guardados en memoria histórica.
class Fase8Test {

    private val btc = ACTIVOS.first { it.id == "btc" }
    private val ahora = 1_800_000_000_000L

    private fun serieAlcista(n: Int = 180): List<Double> =
        (0 until n).map { 50_000.0 + it * 180.0 + (it % 7) * 120.0 }

    private fun serieBajista(n: Int = 180): List<Double> =
        (0 until n).map { 90_000.0 - it * 170.0 + (it % 5) * 90.0 }

    private fun quote(precio: Double, variacion: Double) = Quote(
        "btc", precio, variacion, emptyList(), "Kraken", ahora,
        volumenRatio = 1.6, datoEn = ahora
    )

    @Test
    fun escenariosSuman100ConEvidenciasEInvalidacion() {
        val cierres = serieAlcista()
        val c = generarEscenarios(
            btc, quote(cierres.last(), 3.0), cierres, 2, 25, ahora
        )
        assertNotNull(c)
        assertEquals(100, c!!.escenarios.sumOf { it.probabilidadPct })
        assertEquals(
            listOf("ALCISTA", "NEUTRAL", "BAJISTA"),
            c.escenarios.map { it.nombre }
        )
        assertTrue(c.escenarios.all { it.evidencias.isNotEmpty() })
        assertTrue(c.escenarios.all { it.invalidacion.isNotBlank() })
        assertTrue(c.escenarios.all { it.probabilidadPct >= 5 })
        assertEquals(1, c.escenarios.count { it.principal })
        // Tendencia alcista clara: el alcista debe mandar.
        assertEquals("ALCISTA", c.principal.nombre)
        assertTrue(c.riesgos.any { it.contains("estimadas") })
    }

    @Test
    fun escenarioBajistaConSerieBajista() {
        val cierres = serieBajista()
        val c = generarEscenarios(
            btc, quote(cierres.last(), -3.5), cierres, 0, 85, ahora
        )
        assertNotNull(c)
        assertEquals("BAJISTA", c!!.principal.nombre)
        assertEquals(100, c.escenarios.sumOf { it.probabilidadPct })
    }

    @Test
    fun sinSerieSuficienteNoSeInventaProbabilidad() {
        assertNull(
            generarEscenarios(btc, quote(100.0, 1.0), listOf(1.0, 2.0, 3.0), 0, null, ahora)
        )
        assertNull(generarEscenarios(btc, null, serieAlcista(), 0, null, ahora))
    }

    @Test
    fun puntuacionConDesgloseYCobertura() {
        val cierres = serieAlcista()
        val p = puntuarActivo(btc, quote(cierres.last(), 3.0), cierres, 1)
        assertTrue(p.oportunidad in 0..100)
        assertTrue(p.riesgo in 0..100)
        assertTrue(p.oportunidad > p.riesgo)
        assertTrue(p.desgloseOportunidad.isNotEmpty())
        assertTrue(p.desgloseRiesgo.isNotEmpty())
        assertTrue(p.cobertura.contains("180"))
        // Sin serie: cobertura honesta, puntuación solo con precio.
        val sinSerie = puntuarActivo(btc, quote(100.0, -4.0), emptyList(), 0)
        assertTrue(sinSerie.cobertura.contains("sin serie"))
        assertTrue(sinSerie.riesgo > sinSerie.oportunidad)
    }

    @Test
    fun simuladorVentanasHistoricasReales() {
        val cierres = serieAlcista()
        val r = simularHistorico(
            "BTC", cierres, 1000.0, RiesgoSimulador.MODERADO, 6, "Kraken"
        )
        assertNotNull(r)
        // 6 meses = 126 días; serie de 180 -> 54 ventanas.
        assertEquals(126, r!!.diasVentana)
        assertEquals(54, r.ventanas)
        assertTrue(r.retornoAlcistaPct >= r.retornoNeutralPct)
        assertTrue(r.retornoNeutralPct >= r.retornoBajistaPct)
        assertTrue(r.valorNeutral > 1000.0)
        assertTrue(r.aviso.contains("pasado no garantiza"))
        // Exposición conservadora reduce el retorno frente a agresiva.
        val conservador = simularHistorico(
            "BTC", cierres, 1000.0, RiesgoSimulador.CONSERVADOR, 6, "Kraken"
        )!!
        assertTrue(conservador.retornoNeutralPct < r.retornoNeutralPct)
    }

    @Test
    fun simuladorHorizonteMayorQueSerieSeDeclara() {
        val r = simularHistorico(
            "BTC", serieAlcista(90), 500.0, RiesgoSimulador.AGRESIVO, 24, "Kraken"
        )
        assertNotNull(r)
        assertTrue(r!!.diasVentana < 24 * 21)
        assertTrue(r.aviso.contains("máximo real"))
        assertNull(simularHistorico("BTC", listOf(1.0, 2.0), 100.0,
            RiesgoSimulador.MODERADO, 6, "Kraken"))
    }

    @Test
    fun informeEInvestigacionExportablesConFuentes() {
        val cierres = serieAlcista()
        val p = puntuarActivo(btc, quote(cierres.last(), 2.0), cierres, 0)
        val informe = generarInformeTexto(
            "diario", ahora, listOf(p), null, emptyList(), emptyList(), emptyList()
        )
        assertTrue(informe.contains("Informe diario"))
        assertTrue(informe.contains("BTC"))
        assertTrue(informe.contains("no señales de compra/venta"))
        val conjunto = generarEscenarios(
            btc, quote(cierres.last(), 2.0), cierres, 0, null, ahora
        )
        val investigacion = generarInvestigacionTexto(
            btc, conjunto, p, cierres, "Kraken", emptyList(),
            listOf("BTC–ETH: r=0.80 (30 muestras, 30 días)"), ahora
        )
        assertTrue(investigacion.contains("Investigación profunda"))
        assertTrue(investigacion.contains("ALCISTA"))
        assertTrue(investigacion.contains("no implican causalidad"))
        assertTrue(investigacion.contains("Invalidación"))
    }

    @Test
    fun estadoEscenarioGuardadoMedido() {
        val dia = 24 * 3600_000L
        assertEquals("EN CURSO", estadoEscenarioGuardado(
            "ALCISTA", 100.0, 110.0, ahora, ahora + 3600_000L))
        assertEquals("ACIERTO", estadoEscenarioGuardado(
            "ALCISTA", 100.0, 110.0, ahora, ahora + 2 * dia))
        assertEquals("NO SE CUMPLIÓ", estadoEscenarioGuardado(
            "ALCISTA", 100.0, 90.0, ahora, ahora + 2 * dia))
        assertEquals("ACIERTO", estadoEscenarioGuardado(
            "BAJISTA", 100.0, 90.0, ahora, ahora + 2 * dia))
        assertEquals("ACIERTO", estadoEscenarioGuardado(
            "NEUTRAL", 100.0, 101.0, ahora, ahora + 2 * dia))
        assertEquals("SIN DATO", estadoEscenarioGuardado(
            "ALCISTA", 100.0, null, ahora, ahora + 2 * dia))
    }
}
