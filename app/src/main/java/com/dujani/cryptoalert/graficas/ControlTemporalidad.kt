// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert.graficas

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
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
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Timeframe Controller (fase 76): al seleccionar otra
 * temporalidad se reconstruye la grafica COMPLETA con los
 * datos OHLCV correspondientes a esa temporalidad, no solo
 * cambia el grosor de la ultima vela. Sin datos ficticios:
 * si la fuente no tiene resolucion suficiente se declara
 * insuficiente y se usa la resolucion real mas fina.
 */
data class VelaOHLCV(
    val tiempoEn: Long, val apertura: Double, val maximo: Double,
    val minimo: Double, val cierre: Double,
    val volumen: Double? = null
) {
    val alcista: Boolean get() = cierre >= apertura
    fun aVela() = Vela(tiempoEn, apertura, maximo, minimo, cierre,
        volumen ?: 0.0)
}

sealed interface ChartDataState {
    data object Cargando : ChartDataState
    data class Datos(val temporalidad: String,
        val velas: List<VelaOHLCV>,
        val indicadores: IndicadoresTF) : ChartDataState
    data class Insuficiente(val temporalidad: String,
        val motivo: String,
        val velas: List<VelaOHLCV>) : ChartDataState
    data class SinDatos(val motivo: String) : ChartDataState
}

data class IndicadoresTF(
    val rsi: Double? = null, val macd: Double? = null,
    val ema20: Double? = null, val sma20: Double? = null,
    val bollingerSup: Double? = null,
    val bollingerInf: Double? = null,
    val atr: Double? = null, val vwap: Double? = null
)

/** Registro central de graficos de velas de la aplicacion. */
object ChartRegistry {
    private val graficos = linkedSetOf<String>()
    fun registrar(id: String) { graficos += id }
    fun todos(): List<String> = graficos.toList()
    fun limpiar() = graficos.clear()
}

/** Cache de datos reales por activo y temporalidad. */
object MarketDataRepository {
    private val cache = mutableMapOf<String, List<VelaOHLCV>>()
    fun guardar(activo: String, temporalidad: String,
                velas: List<VelaOHLCV>) {
        cache["$activo|$temporalidad"] = velas
    }
    fun obtener(activo: String, temporalidad: String) =
        cache["$activo|$temporalidad"]
    fun limpiar() = cache.clear()
}

object OHLCVAggregator {
    /** Reconstruye velas de la temporalidad desde puntos reales. */
    fun desdePuntos(puntos: List<PuntoGrafico>,
                    temporalidad: String): List<VelaOHLCV> {
        val d = GraficosVelas.duracionMs(temporalidad)
        return puntos.filter { it.precio > 0 }
            .sortedBy { it.tiempoEn }
            .groupBy { it.tiempoEn - Math.floorMod(it.tiempoEn, d) }
            .toSortedMap().map { (inicio, ps) ->
                VelaOHLCV(inicio, ps.first().precio,
                    ps.maxOf { it.precio }, ps.minOf { it.precio },
                    ps.last().precio)
            }
    }

    /** Reconstruye desde velas reales de resolucion mas fina. */
    fun desdeVelas(velas: List<VelaOHLCV>,
                   temporalidad: String): List<VelaOHLCV> {
        val d = GraficosVelas.duracionMs(temporalidad)
        return velas.sortedBy { it.tiempoEn }
            .groupBy { it.tiempoEn - Math.floorMod(it.tiempoEn, d) }
            .toSortedMap().map { (inicio, vs) ->
                VelaOHLCV(inicio, vs.first().apertura,
                    vs.maxOf { it.maximo }, vs.minOf { it.minimo },
                    vs.last().cierre,
                    if (vs.all { it.volumen != null })
                        vs.sumOf { it.volumen!! } else null)
            }
    }

    /**
     * Reconstruye desde cierres reales con su intervalo base
     * conocido (p. ej. serie horaria Kraken/Yahoo = 1H).
     * Temporalidad mayor: agrupa cierres en OHLC real.
     * Menor que la base: no se inventa, devuelve la base.
     */
    fun desdeCierres(cierres: List<Double>, baseMs: Long,
                     temporalidad: String,
                     finMs: Long): List<VelaOHLCV> {
        val limpios = cierres.filter { it > 0 }
        if (limpios.isEmpty()) return emptyList()
        val d = GraficosVelas.duracionMs(temporalidad)
        val grupo = max(1L, d / baseMs).toInt()
        val inicio0 = finMs - limpios.size * baseMs
        return limpios.chunked(grupo).mapIndexed { i, g ->
            VelaOHLCV(inicio0 + i * grupo * baseMs, g.first(),
                g.max(), g.min(), g.last())
        }
    }
}

object RealtimeMarketSynchronizer {
    /** Tick real: actualiza la vela en curso o abre la nueva. */
    fun tick(velas: List<VelaOHLCV>, precio: Double,
             ahoraMs: Long, temporalidad: String,
             volumen: Double? = null): List<VelaOHLCV> {
        if (precio <= 0) return velas
        val inicio = GraficosVelas.inicioVela(ahoraMs, temporalidad)
        val ultima = velas.lastOrNull()
        return if (ultima != null && ultima.tiempoEn >= inicio) {
            velas.dropLast(1) + ultima.copy(
                maximo = max(ultima.maximo, precio),
                minimo = minOf(ultima.minimo, precio),
                cierre = precio,
                volumen = if (ultima.volumen != null &&
                    volumen != null) ultima.volumen + volumen
                    else ultima.volumen)
        } else {
            (velas + VelaOHLCV(inicio, precio, precio, precio,
                precio, volumen)).takeLast(500)
        }
    }
}

object IndicadoresTimeframe {
    fun calcular(velas: List<VelaOHLCV>): IndicadoresTF {
        val c = velas.map { it.cierre }
        if (c.size < 2) return IndicadoresTF()
        fun sma(n: Int) = if (c.size >= n)
            c.takeLast(n).average() else null
        fun ema(n: Int): Double? {
            if (c.size < n) return null
            val k = 2.0 / (n + 1)
            var e = c.take(n).average()
            for (v in c.drop(n)) e = v * k + e * (1 - k)
            return e
        }
        val rsi = if (c.size >= 15) {
            val difs = c.zipWithNext { a, b -> b - a }.takeLast(14)
            val ganancias = difs.filter { it > 0 }.sum() / 14
            val perdidas = difs.filter { it < 0 }.sum() / 14
            when {
                perdidas == 0.0 && ganancias == 0.0 -> 50.0
                perdidas == 0.0 -> 100.0
                else -> 100 - 100 / (1 + ganancias / abs(perdidas))
            }
        } else null
        val macd = if (c.size >= 26) {
            val e12 = ema(12); val e26 = ema(26)
            if (e12 != null && e26 != null) e12 - e26 else null
        } else null
        val sma20 = sma(20)
        val (bs, bi) = if (sma20 != null) {
            val ult = c.takeLast(20)
            val desv = sqrt(ult.sumOf {
                (it - sma20) * (it - sma20) } / 20)
            (sma20 + 2 * desv) to (sma20 - 2 * desv)
        } else null to null
        val atr = if (velas.size >= 15) {
            velas.zipWithNext { a, b ->
                max(b.maximo - b.minimo,
                    max(abs(b.maximo - a.cierre),
                        abs(b.minimo - a.cierre)))
            }.takeLast(14).average()
        } else null
        // VWAP solo con volumen real; sin volumen, null honesto.
        val vwap = if (velas.all { it.volumen != null } &&
            velas.sumOf { it.volumen!! } > 0) {
            velas.sumOf {
                (it.maximo + it.minimo + it.cierre) / 3 *
                    it.volumen!!
            } / velas.sumOf { it.volumen!! }
        } else null
        return IndicadoresTF(rsi, macd, ema(20), sma20, bs, bi,
            atr, vwap)
    }
}

object TimeframeController {
    /**
     * Cambia la temporalidad reconstruyendo TODA la grafica
     * e indicadores desde los datos reales disponibles.
     */
    fun cambiar(activo: String, temporalidad: String,
                puntos: List<PuntoGrafico> = emptyList(),
                velasBase: List<VelaOHLCV> = emptyList(),
                cierres: List<Double> = emptyList(),
                baseMs: Long = 3_600_000L,
                ahoraMs: Long = System.currentTimeMillis()
    ): ChartDataState {
        ChartRegistry.registrar(activo)
        val d = GraficosVelas.duracionMs(temporalidad)
        val velas = when {
            velasBase.isNotEmpty() ->
                OHLCVAggregator.desdeVelas(velasBase, temporalidad)
            puntos.isNotEmpty() ->
                OHLCVAggregator.desdePuntos(puntos, temporalidad)
            cierres.isNotEmpty() ->
                OHLCVAggregator.desdeCierres(cierres, baseMs,
                    temporalidad, ahoraMs)
            else -> MarketDataRepository.obtener(activo,
                temporalidad) ?: emptyList()
        }
        if (velas.isEmpty())
            return ChartDataState.SinDatos(
                "Sin datos reales para $activo en $temporalidad")
        MarketDataRepository.guardar(activo, temporalidad, velas)
        val insuficiente = cierres.isNotEmpty() &&
            puntos.isEmpty() && velasBase.isEmpty() && d < baseMs
        return if (insuficiente) ChartDataState.Insuficiente(
            temporalidad,
            "La fuente da resolucion de ${baseMs / 60000} min; " +
                "no se inventan velas de $temporalidad", velas)
        else ChartDataState.Datos(temporalidad, velas,
            IndicadoresTimeframe.calcular(velas))
    }
}
