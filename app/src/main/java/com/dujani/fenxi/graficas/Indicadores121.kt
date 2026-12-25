// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.graficas

import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Fase 121: indicadores del grafico con el formato de la
 * imagen de Dujani. Todo se calcula con las velas reales de
 * la temporalidad elegida y, para el mapa de calor, con el
 * libro de ordenes real donde la fuente lo da (Kraken Depth
 * publico sin clave). Sin dato real el indicador queda null
 * y se declara SIN DATO / PRÓXIMAMENTE, nunca inventado.
 */
object Indicadores121 {
    val nombres = listOf(
        "MAPA DE CALOR", "BOLLINGER", "VWAP", "ICHIMOKU",
        "FIBONACCI", "VOLUMEN", "RSI", "MACD")
    val nivelesFibonacci = listOf(0.0, 23.6, 38.2, 50.0, 61.8, 100.0)

    data class NivelLibro(
        val precio: Double, val cantidad: Double,
        val compra: Boolean) {
        val valorUsd: Double get() = precio * cantidad
    }

    data class Voto(
        val puntuacion: Double?, // -1 venta .. +1 compra
        val componentes: Map<String, Double?>) {
        val conDato: Int get() = componentes.values.count { it != null }
    }

    /** Libro Kraken Depth: result.<par>.bids/asks [precio, cantidad, hora]. */
    fun parseLibroKraken(json: String): List<NivelLibro> =
        runCatching {
            val result = JSONObject(json).optJSONObject("result")
                ?: return emptyList()
            val clave = result.keys().asSequence().firstOrNull()
                ?: return emptyList()
            val libro = result.optJSONObject(clave)
                ?: return emptyList()
            fun niveles(nombre: String, compra: Boolean):
                    List<NivelLibro> {
                val arr = libro.optJSONArray(nombre)
                    ?: return emptyList()
                return (0 until arr.length()).mapNotNull { i ->
                    val n = arr.optJSONArray(i) ?: return@mapNotNull null
                    val precio = n.optString(0).toDoubleOrNull()
                    val cantidad = n.optString(1).toDoubleOrNull()
                    if (precio == null || cantidad == null ||
                        precio <= 0 || cantidad <= 0) null
                    else NivelLibro(precio, cantidad, compra)
                }
            }
            niveles("bids", true) + niveles("asks", false)
        }.getOrDefault(emptyList())

    private fun emaSerie(valores: List<Double>, periodo: Int):
            List<Double?> {
        if (valores.size < periodo) return List(valores.size) { null }
        val k = 2.0 / (periodo + 1)
        var e = valores.take(periodo).average()
        return valores.mapIndexed { i, v ->
            when {
                i < periodo - 1 -> null
                i == periodo - 1 -> e
                else -> { e = v * k + e * (1 - k); e }
            }
        }
    }

    /** Bandas de Bollinger 20, 2 desviaciones, por vela. */
    fun bollinger(velas: List<VelaOHLCV>, periodo: Int = 20):
            List<Pair<Double, Double>?> {
        val cierres = velas.map { it.cierre }
        return cierres.indices.map { i ->
            if (i < periodo - 1) null else {
                val ventana = cierres.subList(i - periodo + 1, i + 1)
                val media = ventana.average()
                val desv = sqrt(ventana.sumOf {
                    (it - media) * (it - media) } / periodo)
                (media + 2 * desv) to (media - 2 * desv)
            }
        }
    }

    /** VWAP acumulado solo con volumen real por vela. */
    fun vwap(velas: List<VelaOHLCV>): List<Double?> {
        var sumaPV = 0.0; var sumaV = 0.0
        return velas.map { v ->
            val vol = v.volumen ?: 0.0
            if (vol > 0) {
                sumaPV += (v.maximo + v.minimo + v.cierre) / 3 * vol
                sumaV += vol
            }
            if (sumaV > 0) sumaPV / sumaV else null
        }
    }

    private fun puntoMedio(velas: List<VelaOHLCV>, hasta: Int,
                           periodo: Int): Double? {
        if (hasta < periodo - 1) return null
        val ventana = velas.subList(hasta - periodo + 1, hasta + 1)
        return (ventana.maxOf { it.maximo } +
            ventana.minOf { it.minimo }) / 2
    }

    /**
     * Nube Ichimoku: Senkou A (tenkan 9 + kijun 26)/2 y
     * Senkou B (punto medio 52), desplazadas 26 velas como
     * manda el indicador; sin historia suficiente, null.
     */
    fun ichimoku(velas: List<VelaOHLCV>):
            List<Pair<Double, Double>?> =
        velas.indices.map { i ->
            val origen = i - 26
            if (origen < 0) null else {
                val tenkan = puntoMedio(velas, origen, 9)
                val kijun = puntoMedio(velas, origen, 26)
                val senkouB = puntoMedio(velas, origen, 52)
                if (tenkan == null || kijun == null ||
                    senkouB == null) null
                else ((tenkan + kijun) / 2) to senkouB
            }
        }

    /** Fibonacci desde maximo/minimo reales del tramo visible. */
    fun fibonacci(visibles: List<VelaOHLCV>):
            List<Pair<Double, Double>> {
        if (visibles.isEmpty()) return emptyList()
        val maximo = visibles.maxOf { it.maximo }
        val minimo = visibles.minOf { it.minimo }
        val rango = maximo - minimo
        return nivelesFibonacci.map { pct ->
            pct to (maximo - rango * pct / 100.0)
        }
    }

    /** RSI 14 por vela (media simple de ganancias/perdidas). */
    fun rsi(velas: List<VelaOHLCV>, periodo: Int = 14):
            List<Double?> {
        val cierres = velas.map { it.cierre }
        return cierres.indices.map { i ->
            if (i < periodo) null else {
                val difs = (i - periodo + 1..i).map {
                    cierres[it] - cierres[it - 1] }
                val ganancias = difs.filter { it > 0 }.sum() / periodo
                val perdidas = -difs.filter { it < 0 }.sum() / periodo
                when {
                    ganancias == 0.0 && perdidas == 0.0 -> 50.0
                    perdidas == 0.0 -> 100.0
                    else -> 100 - 100 / (1 + ganancias / perdidas)
                }
            }
        }
    }

    data class MacdSerie(
        val macd: List<Double?>, val senal: List<Double?>,
        val histograma: List<Double?>)

    /** MACD 12/26/9 por vela. */
    fun macd(velas: List<VelaOHLCV>): MacdSerie {
        val cierres = velas.map { it.cierre }
        val ema12 = emaSerie(cierres, 12)
        val ema26 = emaSerie(cierres, 26)
        val linea = cierres.indices.map { i ->
            val a = ema12[i]; val b = ema26[i]
            if (a == null || b == null) null else a - b
        }
        val valores = linea.filterNotNull()
        val senalValores = emaSerie(valores, 9)
        var j = 0
        val senal = linea.map { v ->
            if (v == null) null else senalValores[j++]
        }
        val histograma = linea.indices.map { i ->
            val m = linea[i]; val s = senal[i]
            if (m == null || s == null) null else m - s
        }
        return MacdSerie(linea, senal, histograma)
    }

    /**
     * Voto interno de los indicadores 121 (punto 9): votan en
     * volatilidad/Analisis IA/miedo y codicia propio junto con
     * los 31 algoritmos, aunque en el grafico solo se vea lo
     * activado. Cada componente sin dato real queda null y no
     * vota inventado.
     */
    fun voto(velas: List<VelaOHLCV>,
             libro: List<NivelLibro> = emptyList()): Voto {
        val ultimo = velas.lastOrNull()
        val precio = ultimo?.cierre
        fun signo(v: Double?) = v?.let {
            (it).coerceIn(-1.0, 1.0) }
        // Fase 146: desequilibrio ponderado por
        // cercania al precio actual; la liquidez lejana
        // ya no manda sobre la que el precio toca ya.
        val calor = MapaCalor146.desequilibrioPonderado(
            libro, precio,
            if (velas.isEmpty()) 0.0 else
                velas.maxOf { it.maximo } -
                    velas.minOf { it.minimo })
        val banda = bollinger(velas).lastOrNull()
        val votoBollinger = if (banda == null || precio == null ||
            banda.first <= banda.second) null else {
            val pos = (precio - banda.second) /
                (banda.first - banda.second) // 0 inf, 1 sup
            // Tocar banda superior = estirado (frena compra);
            // banda inferior = sobreventa (rebote).
            (0.5 - pos) * 1.4
        }
        val vwapUltimo = vwap(velas).lastOrNull()
        val votoVwap = if (vwapUltimo == null || precio == null ||
            vwapUltimo <= 0) null
            else (precio / vwapUltimo - 1) * 60
        val nube = ichimoku(velas).lastOrNull()
        val votoIchimoku = if (nube == null || precio == null)
            null else when {
                precio > maxOf(nube.first, nube.second) -> 0.8
                precio < minOf(nube.first, nube.second) -> -0.8
                else -> 0.0
            }
        val fib = fibonacci(velas.takeLast(36))
        val votoFibonacci = if (fib.isEmpty() || precio == null)
            null else {
            val nivel50 = fib.firstOrNull { it.first == 50.0 }
                ?.second
            if (nivel50 == null || nivel50 <= 0) null
            else (precio / nivel50 - 1) * 40
        }
        val volumenes = velas.mapNotNull { it.volumen }
            .filter { it > 0 }
        val votoVolumen = if (volumenes.size < 6 || ultimo == null)
            null else {
            val reciente = volumenes.takeLast(3).average()
            val previas = volumenes.dropLast(3).takeLast(20)
            val base = if (previas.isEmpty()) 0.0
                else previas.average()
            if (base <= 0) null else {
                val fuerza = ((reciente / base - 1) * 0.7)
                    .coerceIn(-0.8, 0.8)
                if (ultimo.alcista) fuerza else -fuerza
            }
        }
        val rsiUltimo = rsi(velas).lastOrNull()
        val votoRsi = rsiUltimo?.let { (it - 50) / 50 }
        val macdSerie = macd(velas)
        val hist = macdSerie.histograma.lastOrNull()
        val votoMacd = if (hist == null || precio == null ||
            precio <= 0) null else hist / precio * 400
        val componentes = linkedMapOf<String, Double?>(
            "MAPA DE CALOR" to signo(calor),
            "BOLLINGER" to signo(votoBollinger),
            "VWAP" to signo(votoVwap),
            "ICHIMOKU" to signo(votoIchimoku),
            "FIBONACCI" to signo(votoFibonacci),
            "VOLUMEN" to signo(votoVolumen),
            "RSI" to signo(votoRsi),
            "MACD" to signo(votoMacd))
        val conDato = componentes.values.filterNotNull()
        return Voto(
            if (conDato.isEmpty()) null else conDato.average(),
            componentes)
    }

    /** Estado honesto por indicador para declarar lo que falte. */
    fun faltantes(velas: List<VelaOHLCV>,
                  libro: List<NivelLibro>): List<String> {
        val voto = voto(velas, libro)
        return voto.componentes.filter { it.value == null }
            .keys.toList()
    }
}
