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
/**
 * Sistema universal de graficos (fase 75): velas japonesas en
 * tiempo real para todos los mercados. Motor OHLC unico:
 * agrega puntos/velas reales (Kraken, Yahoo, CoinGecko, ticks
 * en vivo) en la temporalidad elegida sin inventar precios.
 * 15S/30S se forman con ticks reales en vivo (ninguna fuente
 * gratuita da historico de segundos: se declara, no se finge).
 * Los demas graficos (linea, barras, velocimetro) intactos.
 */
object GraficosVelas {
    val temporalidades = listOf(
        "15S", "30S", "1M", "5M", "15M", "30M",
        "1H", "4H", "12H", "1D", "1S", "1MES")

    fun duracionMs(t: String): Long = when (t.uppercase()) {
        "15S" -> 15_000L
        "30S" -> 30_000L
        "1M" -> 60_000L
        "5M" -> 5 * 60_000L
        "15M" -> 15 * 60_000L
        "30M" -> 30 * 60_000L
        "1H" -> 3_600_000L
        "4H" -> 4 * 3_600_000L
        "12H" -> 12 * 3_600_000L
        "1D" -> 86_400_000L
        "1S" -> 7 * 86_400_000L
        "1MES" -> 30 * 86_400_000L
        else -> 15 * 60_000L
    }

    fun inicioVela(ahoraMs: Long, t: String): Long {
        val d = duracionMs(t)
        return ahoraMs - Math.floorMod(ahoraMs, d)
    }

    /** OHLC real desde puntos con hora, agrupados por vela. */
    fun velasDesdePuntos(puntos: List<PuntoGrafico>,
                         t: String): List<Vela> {
        val d = duracionMs(t)
        return puntos.filter { it.precio > 0 }
            .sortedBy { it.tiempoEn }
            .groupBy { it.tiempoEn - Math.floorMod(it.tiempoEn, d) }
            .toSortedMap().map { (inicio, ps) ->
                Vela(inicio, ps.first().precio,
                    ps.maxOf { it.precio }, ps.minOf { it.precio },
                    ps.last().precio)
            }
    }

    /** Reagrupa velas reales a una temporalidad mayor. */
    fun reagrupar(velas: List<Vela>, t: String): List<Vela> {
        val d = duracionMs(t)
        return velas.sortedBy { it.tiempoEn }
            .groupBy { it.tiempoEn - Math.floorMod(it.tiempoEn, d) }
            .toSortedMap().map { (inicio, vs) ->
                Vela(inicio, vs.first().apertura,
                    vs.maxOf { it.maximo }, vs.minOf { it.minimo },
                    vs.last().cierre, vs.sumOf { it.volumen })
            }
    }

    /** Vela en curso en tiempo real con un precio nuevo. */
    fun actualizarEnCurso(velas: List<Vela>, precio: Double,
                          ahoraMs: Long, t: String): List<Vela> {
        if (precio <= 0) return velas
        val inicio = inicioVela(ahoraMs, t)
        val ultima = velas.lastOrNull()
        return if (ultima != null && ultima.tiempoEn >= inicio) {
            velas.dropLast(1) + ultima.copy(
                maximo = maxOf(ultima.maximo, precio),
                minimo = minOf(ultima.minimo, precio),
                cierre = precio)
        } else {
            (velas + Vela(inicio, precio, precio, precio, precio))
                .takeLast(240)
        }
    }

    /** Intervalo Kraken (minutos) mas cercano sin inventar. */
    fun intervaloKraken(t: String): Int = when (t.uppercase()) {
        "15S", "30S", "1M" -> 1
        "5M" -> 5; "15M" -> 15; "30M" -> 30
        "1H" -> 60; "4H" -> 240; "12H" -> 720
        else -> 1440
    }

    /** Intervalo Yahoo equivalente. */
    fun intervaloYahoo(t: String): String = when (t.uppercase()) {
        "15S", "30S", "1M" -> "1m"
        "5M" -> "5m"; "15M" -> "15m"; "30M" -> "30m"
        "1H" -> "60m"; "4H", "12H" -> "60m"
        "1D" -> "1d"; "1S" -> "1wk"; else -> "1mo"
    }
}
