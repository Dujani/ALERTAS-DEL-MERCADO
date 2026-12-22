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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Fase 9: evaluación contra precios reales posteriores, precisión con
// denominador, calibración por tramos con n real y aprendizaje medido
// solo con muestra suficiente. Sin precio posterior no hay acierto.
class Fase9Test {

    private val ahora = 1_800_000_000_000L
    private val dia = 86_400_000L

    private fun alerta(id: Long, variacion24h: Double, puntuacion: Int = 75) =
        AlertaEntity(
            id = id, reglaId = 1, assetId = "btc",
            descripcion = "Precio BTC encima de umbral", precio = 100.0,
            valorObservado = 100.0, variacion1h = null,
            variacion24h = variacion24h, puntuacion = puntuacion,
            nivel = "ALTO", desglose = "", fuente = "Kraken",
            datoEn = ahora - 2 * dia, disparadaEn = ahora - 2 * dia,
            notificada = true
        )

    private fun seguimiento(alertaId: Long, variacion: Double?) =
        SeguimientoEntity(
            id = alertaId, alertaId = alertaId, minutosObjetivo = 1440,
            programadaPara = ahora - dia, comprobadaEn = ahora - dia,
            precio = variacion?.let { 100.0 * (1 + it / 100.0) },
            variacionDesdeAlerta = variacion,
            estado = if (variacion == null) "SIN_DATO" else "COMPROBADO"
        )

    @Test
    fun alertaAlcistaQueSubeEsAciertoYQueBajaEsFallo() {
        val casos = casosDesdeAlertas(
            listOf(alerta(1, 3.0), alerta(2, 3.0), alerta(3, -2.0)),
            listOf(seguimiento(1, 2.5), seguimiento(2, -1.0), seguimiento(3, -4.0))
        ) { "BTC" }
        assertEquals(ResultadoCaso.ACIERTO, casos[0].resultado)
        assertEquals(ResultadoCaso.FALLO, casos[1].resultado)
        assertEquals(ResultadoCaso.ACIERTO, casos[2].resultado)
        val r = resumirCasos(casos)
        assertEquals(2, r.aciertos); assertEquals(1, r.fallos)
        assertEquals(66.667, r.precisionPct!!, 0.01)
    }

    @Test
    fun sinSeguimientoComprobadoNoHayResultadoNiPrecision() {
        val casos = casosDesdeAlertas(
            listOf(alerta(1, 3.0)), listOf(seguimiento(1, null))
        ) { "BTC" }
        assertEquals(ResultadoCaso.SIN_RESULTADO, casos[0].resultado)
        assertNull(resumirCasos(casos).precisionPct)
        assertEquals(1, resumirCasos(casos).sinResultado)
    }

    @Test
    fun escenarioSoloSeEvaluaTras24hConCotizacionReal() {
        val memoria = listOf(
            MemoriaFase8Entity(
                id = 1, tipo = "ESCENARIO", assetId = "btc", simbolo = "BTC",
                titulo = "Escenario BTC", detalle = "", sesgo = "ALCISTA",
                probabilidad = 70, precio = 100.0, creadoEn = ahora - 2 * dia
            ),
            MemoriaFase8Entity(
                id = 2, tipo = "ESCENARIO", assetId = "btc", simbolo = "BTC",
                titulo = "Escenario BTC", detalle = "", sesgo = "ALCISTA",
                probabilidad = 70, precio = 100.0, creadoEn = ahora - 3_600_000L
            )
        )
        val quotes = mapOf(
            "btc" to Quote("btc", 110.0, 5.0, emptyList(), "Kraken", ahora)
        )
        val casos = casosDesdeEscenarios(memoria, quotes, ahora)
        assertEquals(ResultadoCaso.ACIERTO, casos[0].resultado)
        assertEquals(10.0, casos[0].variacionPct!!, 0.001)
        assertEquals(ResultadoCaso.SIN_RESULTADO, casos[1].resultado)
        // Sin cotización tampoco se inventa el resultado.
        assertEquals(
            ResultadoCaso.SIN_RESULTADO,
            casosDesdeEscenarios(memoria, emptyMap(), ahora)[0].resultado
        )
    }

    @Test
    fun calibracionPorTramosConNRealYErrorPonderado() {
        fun caso(confianza: Int, acierto: Boolean) = CasoEvaluado(
            "IA", "btc", "BTC", "Análisis IA", "ALCISTA", confianza,
            100.0, 101.0, 1.0,
            if (acierto) ResultadoCaso.ACIERTO else ResultadoCaso.FALLO,
            ahora - dia, ahora, "24 h", "Kraken"
        )
        val casos = (1..10).map { caso(75, it <= 5) } +
            (1..10).map { caso(85, it <= 9) }
        val tramos = calibracionPorTramos(casos)
        val t70 = tramos.first { it.desde == 70 }
        assertEquals(10, t70.n)
        assertEquals(75.0, t70.predichoMedioPct!!, 0.001)
        assertEquals(50.0, t70.realPct!!, 0.001)
        assertEquals(25.0, t70.errorPct!!, 0.001)
        val t80 = tramos.first { it.desde == 80 }
        assertEquals(90.0, t80.realPct!!, 0.001)
        assertEquals(15.0, errorCalibracion(tramos)!!, 0.001)
        assertEquals("MUESTRA PEQUEÑA", etiquetaFiabilidad(2.0, 5))
        assertEquals("SIN DATOS", etiquetaFiabilidad(null, 0))
    }

    @Test
    fun propuestasSoloConMuestraYErrorSuficientes() {
        fun caso(confianza: Int, acierto: Boolean) = CasoEvaluado(
            "IA", "btc", "BTC", "Análisis IA", "ALCISTA", confianza,
            100.0, 101.0, 1.0,
            if (acierto) ResultadoCaso.ACIERTO else ResultadoCaso.FALLO,
            ahora - dia, ahora, "24 h", "Kraken"
        )
        // n=5: no propone nada aunque el error sea grande.
        val pocos = calibracionPorTramos((1..5).map { caso(75, false) })
        assertTrue(propuestasAprendizaje(pocos).isEmpty())
        // n=10 con sobreconfianza clara: propone reducir.
        val muchos = calibracionPorTramos((1..10).map { caso(75, it <= 5) })
        val propuestas = propuestasAprendizaje(muchos)
        assertEquals(1, propuestas.size)
        assertEquals(-25, propuestas[0].deltaConfianza)
        assertEquals(10, propuestas[0].n)
    }

    @Test
    fun mejoraMedidaExigeMuestraAntesYDespues() {
        fun caso(creadoEn: Long, acierto: Boolean) = CasoEvaluado(
            "ALERTA", "btc", "BTC", "Precio", "ALCISTA", 70,
            100.0, 101.0, 1.0,
            if (acierto) ResultadoCaso.ACIERTO else ResultadoCaso.FALLO,
            creadoEn, creadoEn + dia, "+1440 min", "Kraken"
        )
        val aplicadoEn = ahora
        val casos = (1..10).map { caso(ahora - 10 * dia, it <= 5) } +
            (1..10).map { caso(ahora + dia, it <= 8) }
        assertEquals(30.0, mejoraMedidaAjuste(casos, aplicadoEn)!!, 0.001)
        assertNull(mejoraMedidaAjuste(casos.take(12), aplicadoEn))
    }

    @Test
    fun confianzaAjustadaSoloConAjustesAplicadosDeSuTramo() {
        val ajustes = listOf(
            AjusteAprendizajeEntity(
                "tramo-70-80", "t", "d", -25, 10, "APLICADO", ahora
            ),
            AjusteAprendizajeEntity(
                "tramo-80-90", "t", "d", -10, 10, "DESCARTADO", ahora
            )
        )
        assertEquals(50, confianzaAjustada(75, ajustes))
        assertEquals(85, confianzaAjustada(85, ajustes))
        assertEquals(60, confianzaAjustada(60, ajustes))
    }

    @Test
    fun precisionPorTipoYEnElTiempoConDenominadores() {
        fun caso(tipo: String, acierto: Boolean, evaluadoEn: Long) =
            CasoEvaluado(
                "ALERTA", "btc", "BTC", tipo, "ALCISTA", 70,
                100.0, 101.0, 1.0,
                if (acierto) ResultadoCaso.ACIERTO else ResultadoCaso.FALLO,
                evaluadoEn - dia, evaluadoEn, "+1440 min", "Kraken"
            )
        val casos = listOf(
            caso("Precio", true, ahora - 2 * dia),
            caso("Precio", false, ahora - dia),
            caso("Volumen", true, ahora)
        )
        val porTipo = precisionPorTipo(casos)
        assertEquals("Precio", porTipo[0].tipo)
        assertEquals(50.0, porTipo[0].resumen.precisionPct!!, 0.001)
        assertEquals(
            listOf(100.0, 50.0, 66.667),
            precisionEnElTiempo(casos).map { Math.round(it * 1000) / 1000.0 }
        )
        assertEquals(2, casosEnPeriodo(casos, 2, ahora).size)
    }
}
