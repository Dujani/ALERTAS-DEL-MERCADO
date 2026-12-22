// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import com.dujani.fenxi.*
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.Vela
import com.dujani.fenxi.ia.ema
import com.dujani.fenxi.ia.macd
import com.dujani.fenxi.ia.mediaMovil
import com.dujani.fenxi.ia.rsi
import com.dujani.fenxi.nucleo.AssetDef
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*
import kotlin.random.Random

/**
 * Fase 90: 31 algoritmos internos complementandose, unificados
 * en 10 apartados del Analisis IA sin quitar informacion:
 * probabilidad final, confianza ajustada, regimen, riesgo,
 * motivo principal, casos parecidos, rango probable, liquidez,
 * correlacion y decision. Cada algoritmo calcula sobre la
 * serie, las velas, el sentimiento y las series de otros
 * activos ya descargados (datos reales). Sin dato suficiente
 * devuelve null y se declara PRÓXIMAMENTE honesto con motivo.
 * Los modelos de aprendizaje son ligeros y se entrenan en el
 * telefono con la propia serie real (division cronologica);
 * hipotesis, nunca recomendacion de compra ni venta.
 */
object Algoritmos31 {
    data class Resultado(val nombre: String,
                         val puntuacion: Double?,
                         val motivoSinDato: String = "FALTAN VELAS")
    data class Apartados(
        val probabilidadFinal: Double?, val confianza: Double?,
        val regimen: String, val riesgo: Double?,
        val motivoPrincipal: String, val casosParecidos: String,
        val rangoProbable: String, val liquidez: Double?,
        val correlacion: Double?, val decision: String)

    val nombres = listOf(
        "Ensemble ponderado", "Backtesting", "Régimen de mercado",
        "Anomalías", "Correlación intermercado", "Kelly",
        "Sentimiento miedo/codicia", "Ballenas ponderadas",
        "Walk-forward", "Monte Carlo", "GARCH", "HMM",
        "Filtro de Kalman", "Clustering", "PCA", "Cointegración",
        "Order flow", "Liquidez", "Drawdown",
        "Optimización de cartera", "Random Forest", "XGBoost",
        "LSTM", "Transformer", "Reinforcement (paper)",
        "Bayesiano", "Wavelet", "Fourier", "Genético",
        "Red neuronal", "Regresión logística + KNN")

    private fun lim(v: Double) = v.coerceIn(-100.0, 100.0)
    private fun retornos(c: List<Double>) =
        c.zipWithNext { a, b -> if (a == 0.0) 0.0 else (b - a) / a }
    private fun media(v: List<Double>) =
        if (v.isEmpty()) 0.0 else v.average()
    private fun desv(v: List<Double>): Double {
        if (v.size < 2) return 0.0
        val m = media(v)
        return sqrt(v.sumOf { (it - m) * (it - m) } / v.size)
    }
    private fun sigmoide(x: Double) = 1 / (1 + exp(-x.coerceIn(-30.0, 30.0)))
    private fun correlacion(a: List<Double>, b: List<Double>): Double? {
        val n = min(a.size, b.size)
        if (n < 20) return null
        val x = a.takeLast(n); val y = b.takeLast(n)
        val mx = media(x); val my = media(y)
        val num = x.indices.sumOf { (x[it] - mx) * (y[it] - my) }
        val den = sqrt(x.sumOf { (it - mx).pow(2) } *
            y.sumOf { (it - my).pow(2) })
        return if (den == 0.0) null else num / den
    }
    /** Caracteristicas con rezagos reales; etiqueta: sube despues. */
    private fun datosMl(c: List<Double>):
        Pair<List<DoubleArray>, List<Double>> {
        val ret = retornos(c)
        val x = mutableListOf<DoubleArray>()
        val y = mutableListOf<Double>()
        for (i in 10 until ret.size - 1) {
            val ventana = ret.subList(i - 10, i)
            x += doubleArrayOf(
                ret[i - 1] * 100, ret[i - 2] * 100, ret[i - 3] * 100,
                media(ventana) * 100, desv(ventana) * 100,
                media(ret.subList(i - 5, i)) * 100, 1.0)
            y += if (ret[i] > 0) 1.0 else 0.0
        }
        return x to y
    }
    private fun actualMl(c: List<Double>): DoubleArray? {
        val ret = retornos(c)
        if (ret.size < 11) return null
        val ventana = ret.takeLast(10)
        return doubleArrayOf(
            ret.last() * 100, ret[ret.size - 2] * 100,
            ret[ret.size - 3] * 100, media(ventana) * 100,
            desv(ventana) * 100, media(ret.takeLast(5)) * 100, 1.0)
    }
    /** Regresion ridge pequena por eliminacion gaussiana. */
    private fun ridge(x: List<DoubleArray>, y: List<Double>,
                      lambda: Double = 1.0): DoubleArray? {
        if (x.size < 15) return null
        val d = x[0].size
        val a = Array(d) { DoubleArray(d) }
        val b = DoubleArray(d)
        for (fila in x.indices) for (i in 0 until d) {
            b[i] += x[fila][i] * y[fila]
            for (j in 0 until d) a[i][j] += x[fila][i] * x[fila][j]
        }
        for (i in 0 until d) a[i][i] += lambda
        for (i in 0 until d) {
            var pivote = i
            for (r in i until d)
                if (abs(a[r][i]) > abs(a[pivote][i])) pivote = r
            if (abs(a[pivote][i]) < 1e-12) return null
            val tmpA = a[i]; a[i] = a[pivote]; a[pivote] = tmpA
            val tmpB = b[i]; b[i] = b[pivote]; b[pivote] = tmpB
            for (r in i + 1 until d) {
                val f = a[r][i] / a[i][i]
                for (j in i until d) a[r][j] -= f * a[i][j]
                b[r] -= f * b[i]
            }
        }
        val w = DoubleArray(d)
        for (i in d - 1 downTo 0) {
            var s = b[i]
            for (j in i + 1 until d) s -= a[i][j] * w[j]
            w[i] = s / a[i][i]
        }
        return w
    }
    private fun probScore(p: Double) = lim((p - 0.5) * 200)

    fun calcular(serie: List<Double>, velas: List<Vela>,
                 miedo: Int? = null,
                 otrasSeries: List<List<Double>> = emptyList()):
        List<Resultado> {
        val c = serie.filter { it > 0 }
        val precio = c.lastOrNull() ?: 0.0
        val ret = retornos(c)
        val conVolumen = velas.filter { it.volumen > 0 }
        val r = mutableListOf<Resultado>()
        fun add(i: Int, valor: Double?,
                motivo: String = "FALTAN VELAS") {
            r += Resultado(nombres[i], valor?.let { lim(it) }, motivo)
        }
        fun tendencia(): Double? {
            val e9 = ema(c, 9); val e21 = ema(c, 21)
            val rsiV = rsi(c); val macdV = macd(c)
            if (e9 == null || e21 == null || precio == 0.0) return null
            var s = (e9 - e21) / precio * 100 * 40
            if (rsiV != null) s += (rsiV - 50) * 0.6
            if (macdV != null) s += macdV.histograma / precio * 100 * 20
            return lim(s)
        }
        // Backtesting de cruce EMA con la serie real completa.
        fun backtest(desde: Int = 0): Triple<Double, Double, Int>? {
            if (c.size < 60) return null
            var aciertos = 0; var operaciones = 0
            var ganancia = 0.0; var perdida = 0.0
            for (i in max(30, desde) until c.size - 1) {
                val tramo = c.subList(0, i + 1)
                val e9 = ema(tramo, 9) ?: continue
                val e21 = ema(tramo, 21) ?: continue
                val alcista = e9 > e21
                val siguiente = ret.getOrNull(i) ?: continue
                operaciones++
                val resultado = if (alcista) siguiente else -siguiente
                if (resultado > 0) { aciertos++; ganancia += resultado }
                else perdida += -resultado
            }
            if (operaciones < 20) return null
            return Triple(aciertos.toDouble() / operaciones,
                if (perdida == 0.0) 2.0 else ganancia / perdida,
                operaciones)
        }
        val bt = backtest()
        val tend = tendencia()
        // 1 Ensemble ponderado (tendencia, momento, volatilidad)
        add(0, tend?.let { t ->
            val bb = bollinger56(c)?.let { (it.posicionPct - 50) * 1.2 }
            val mom = if (c.size > 12)
                (c.last() - c[c.size - 13]) / c[c.size - 13] * 100 * 10
                else null
            var suma = t * 0.5; var peso = 0.5
            if (bb != null) { suma += bb * 0.25; peso += 0.25 }
            if (mom != null) { suma += lim(mom) * 0.25; peso += 0.25 }
            suma / peso
        })
        // 2 Backtesting
        add(1, bt?.let { (it.first - 0.5) * 200 *
            (if ((tend ?: 0.0) >= 0) 1 else -1) })
        // 3 Régimen
        add(2, if (ret.size >= 40) {
            val vol = desv(ret.takeLast(20))
            val volLarga = desv(ret.takeLast(60))
            val direccion = if (c.last() >= c[c.size - 20]) 1 else -1
            direccion * (60 - (if (volLarga == 0.0) 1.0
                else vol / volLarga) * 25)
        } else null)
        // 4 Anomalías: z-score del ultimo retorno
        add(3, if (ret.size >= 30) {
            val ventana = ret.dropLast(1).takeLast(40)
            val sd = desv(ventana)
            if (sd == 0.0) null
            else -(ret.last() - media(ventana)) / sd * 35
        } else null)
        // 5 Correlación intermercado
        val retOtras = otrasSeries.map { retornos(it.filter { v -> v > 0 }) }
            .filter { it.size >= 20 }
        val correlaciones = retOtras.mapNotNull { correlacion(ret, it) }
        add(4, if (correlaciones.isEmpty()) null else {
            val mercado = media(retOtras.map { media(it.takeLast(5)) })
            media(correlaciones) * sign(mercado) * 80
        }, "SIN SERIES DE OTROS ACTIVOS")
        // 6 Kelly desde el backtesting real
        add(5, bt?.let {
            val p = it.first; val b = max(it.second, 0.1)
            val kelly = p - (1 - p) / b
            kelly * 200 * (if ((tend ?: 0.0) >= 0) 1 else -1)
        })
        // 7 Sentimiento
        add(6, miedo?.let { (it - 50) * 1.6 },
            "SIN DATO DE ALTERNATIVE.ME")
        // 8 Ballenas ponderadas: direccion ponderada por volumen
        //    real de las velas grandes (proxy declarado, sin
        //    inventar billeteras).
        add(7, if (conVolumen.size >= 15) {
            val umbral = conVolumen.map { it.volumen }.sorted()[
                (conVolumen.size * 0.8).toInt()
                    .coerceIn(0, conVolumen.size - 1)]
            val grandes = conVolumen.filter { it.volumen >= umbral }
            val total = grandes.sumOf { it.volumen }
            if (total == 0.0) null else grandes.sumOf {
                (if (it.cierre >= it.apertura) 1 else -1) * it.volumen
            } / total * 100
        } else null, "SIN VOLUMEN REAL EN LA FUENTE")
        // 9 Walk-forward: consistencia en ventanas recientes
        add(8, if (c.size >= 120) {
            val ventanas = listOf(c.size - 90, c.size - 60, c.size - 30)
            val resultados = ventanas.mapNotNull { backtest(it) }
            if (resultados.isEmpty()) null else
                (media(resultados.map { it.first }) - 0.5) * 200 *
                    (if ((tend ?: 0.0) >= 0) 1 else -1)
        } else null)
        // 10 Monte Carlo bootstrap determinista
        var monteCarlo: Pair<Double, Pair<Double, Double>>? = null
        if (ret.size >= 40 && precio > 0) {
            val azar = Random(90)
            val muestra = ret.takeLast(80)
            var sube = 0; val finales = mutableListOf<Double>()
            repeat(400) {
                var p = precio
                repeat(10) { p *= 1 + muestra[azar.nextInt(muestra.size)] }
                finales += p
                if (p > precio) sube++
            }
            finales.sort()
            monteCarlo = sube / 400.0 to
                (finales[40] to finales[359])
        }
        add(9, monteCarlo?.let { probScore(it.first) })
        // 11 GARCH(1,1) estimado sobre retornos reales
        add(10, if (ret.size >= 50) {
            var varianza = desv(ret.takeLast(50)).pow(2)
            val omega = varianza * 0.05
            ret.takeLast(50).forEach { r0 ->
                varianza = omega + 0.08 * r0 * r0 + 0.87 * varianza }
            val volPrevista = sqrt(varianza)
            val volActual = desv(ret.takeLast(10))
            val direccion = if ((tend ?: 0.0) >= 0) 1 else -1
            direccion * (50 - (if (volActual == 0.0) 1.0
                else volPrevista / volActual) * 30)
        } else null)
        // 12 HMM de 2 estados (gaussiano, EM ligero)
        add(11, if (ret.size >= 60) {
            val datos = ret.takeLast(80)
            var muBajo = datos.min(); var muAlto = datos.max()
            var sdBajo = desv(datos) + 1e-9
            var sdAlto = sdBajo
            var probAlto = 0.5
            repeat(25) {
                val resp = datos.map { x ->
                    val pBajo = exp(-0.5 * ((x - muBajo) / sdBajo).pow(2)) /
                        sdBajo * (1 - probAlto)
                    val pAlto = exp(-0.5 * ((x - muAlto) / sdAlto).pow(2)) /
                        sdAlto * probAlto
                    if (pBajo + pAlto == 0.0) 0.5
                    else pAlto / (pBajo + pAlto)
                }
                val sumaAlto = resp.sum()
                val sumaBajo = resp.size - sumaAlto
                if (sumaAlto < 1 || sumaBajo < 1) return@repeat
                muAlto = datos.indices.sumOf { resp[it] * datos[it] } / sumaAlto
                muBajo = datos.indices.sumOf {
                    (1 - resp[it]) * datos[it] } / sumaBajo
                sdAlto = sqrt(datos.indices.sumOf {
                    resp[it] * (datos[it] - muAlto).pow(2) } / sumaAlto) + 1e-9
                sdBajo = sqrt(datos.indices.sumOf {
                    (1 - resp[it]) * (datos[it] - muBajo).pow(2) } /
                    sumaBajo) + 1e-9
                probAlto = sumaAlto / resp.size
            }
            val ultimo = ret.last()
            val pBajo = exp(-0.5 * ((ultimo - muBajo) / sdBajo).pow(2)) / sdBajo
            val pAlto = exp(-0.5 * ((ultimo - muAlto) / sdAlto).pow(2)) / sdAlto
            if (pBajo + pAlto == 0.0) null
            else probScore(pAlto / (pBajo + pAlto))
        } else null)
        // 13 Kalman: pendiente del nivel filtrado
        add(12, if (c.size >= 30) {
            var nivel = c.first(); var velocidad = 0.0
            var p00 = 1.0; var p11 = 1.0
            val q = 0.001; val rMedida = desv(ret.takeLast(40))
                .pow(2) * precio * precio + 1e-9
            c.takeLast(60).forEach { medida ->
                nivel += velocidad
                p00 += p11 + q
                val k = p00 / (p00 + rMedida)
                val innovacion = medida - nivel
                nivel += k * innovacion
                velocidad += k * innovacion * 0.1
                p00 *= (1 - k)
            }
            if (precio == 0.0) null else velocidad / precio * 100 * 60
        } else null)
        // 14 Clustering k-means de ventanas retorno/volatilidad
        add(13, if (ret.size >= 60) {
            val puntos = (10 until ret.size).map { i ->
                val ventana = ret.subList(i - 10, i)
                doubleArrayOf(media(ventana) * 100, desv(ventana) * 100) to
                    ret[i]
            }
            val azar = Random(31)
            var centroides = List(3) {
                puntos[azar.nextInt(puntos.size)].first.copyOf() }
            var asignacion = List(puntos.size) { 0 }
            repeat(20) {
                asignacion = puntos.map { (punto, _) ->
                    centroides.indices.minByOrNull { k ->
                        (punto[0] - centroides[k][0]).pow(2) +
                            (punto[1] - centroides[k][1]).pow(2)
                    } ?: 0
                }
                centroides = centroides.indices.map { k ->
                    val grupo = puntos.indices
                        .filter { asignacion[it] == k }
                    if (grupo.isEmpty()) centroides[k]
                    else doubleArrayOf(
                        media(grupo.map { puntos[it].first[0] }),
                        media(grupo.map { puntos[it].first[1] }))
                }
            }
            val ventanaActual = ret.takeLast(10)
            val actual = doubleArrayOf(media(ventanaActual) * 100,
                desv(ventanaActual) * 100)
            val cluster = centroides.indices.minByOrNull { k ->
                (actual[0] - centroides[k][0]).pow(2) +
                    (actual[1] - centroides[k][1]).pow(2)
            } ?: 0
            val siguientes = puntos.indices
                .filter { asignacion[it] == cluster }
                .map { puntos[it].second }
            if (siguientes.size < 5) null
            else probScore(siguientes.count { it > 0 }
                .toDouble() / siguientes.size)
        } else null)
        // 15 PCA del intermercado (iteracion de potencia)
        add(14, if (retOtras.size >= 3 && ret.size >= 30) {
            val series = listOf(ret) + retOtras.take(7)
            val n = series.minOf { it.size }.coerceAtMost(60)
            val matriz = series.map { s ->
                val tramo = s.takeLast(n)
                val m = media(tramo); val sd = desv(tramo)
                if (sd == 0.0) List(n) { 0.0 }
                else tramo.map { (it - m) / sd }
            }
            var vector = DoubleArray(series.size) { 1.0 }
            repeat(30) {
                val nuevo = DoubleArray(series.size) { i ->
                    series.indices.sumOf { j ->
                        matriz[i].indices.sumOf { t ->
                            matriz[i][t] * matriz[j][t] } / n * vector[j] }
                }
                val norma = sqrt(nuevo.sumOf { it * it })
                if (norma == 0.0) return@repeat
                vector = DoubleArray(nuevo.size) { nuevo[it] / norma }
            }
            val factor = media(matriz.indices.map { i ->
                vector[i] * matriz[i].takeLast(5).average() })
            lim(vector[0] * factor * 60)
        } else null, "SIN SERIES DE OTROS ACTIVOS")
        // 16 Cointegración: spread contra el activo mas correlacionado
        add(15, if (otrasSeries.isNotEmpty() && c.size >= 40) {
            val candidata = otrasSeries
                .map { it.filter { v -> v > 0 } }
                .filter { it.size >= 40 }
                .maxByOrNull { correlacion(ret, retornos(it)) ?: -2.0 }
            if (candidata == null) null else {
                val n = min(c.size, candidata.size).coerceAtMost(80)
                val spread = (0 until n).map { i ->
                    ln(c[c.size - n + i]) -
                        ln(candidata[candidata.size - n + i]) }
                val sd = desv(spread)
                if (sd == 0.0) null
                else -(spread.last() - media(spread)) / sd * 40
            }
        } else null, "SIN SERIES DE OTROS ACTIVOS")
        // 17 Order flow: desequilibrio cuerpo x volumen real
        add(16, if (conVolumen.size >= 10) {
            val t = conVolumen.takeLast(20)
            val compra = t.sumOf {
                max(it.cierre - it.apertura, 0.0) * it.volumen }
            val venta = t.sumOf {
                max(it.apertura - it.cierre, 0.0) * it.volumen }
            if (compra + venta == 0.0) null
            else (compra - venta) / (compra + venta) * 100
        } else null, "SIN VOLUMEN REAL EN LA FUENTE")
        // 18 Liquidez: volumen relativo contra volatilidad
        add(17, if (conVolumen.size >= 20 && precio > 0) {
            val reciente = media(conVolumen.takeLast(5).map { it.volumen })
            val base = media(conVolumen.map { it.volumen })
            val atr = atr56(velas)
            if (base == 0.0 || atr == null) null else {
                val direccion = if ((tend ?: 0.0) >= 0) 1 else -1
                direccion * ((reciente / base - 1) * 60 -
                    atr / precio * 100 * 4 + 30)
            }
        } else null, "SIN VOLUMEN REAL EN LA FUENTE")
        // 19 Drawdown
        add(18, if (c.size >= 20) {
            val pico = c.takeLast(60).max()
            if (pico == 0.0) null
            else 60 + (precio - pico) / pico * 100 * 6
        } else null)
        // 20 Optimización de cartera (paridad de riesgo)
        add(19, if (retOtras.isNotEmpty() && ret.size >= 30) {
            val volPropia = desv(ret.takeLast(40))
            val volOtras = media(retOtras.map { desv(it.takeLast(40)) })
            if (volPropia == 0.0 || volOtras == 0.0) null else {
                val peso = (1 / volPropia) /
                    ((1 / volPropia) + (1 / volOtras))
                (peso - 0.5) * 160 *
                    (if ((tend ?: 0.0) >= 0) 1 else -1)
            }
        } else null, "SIN SERIES DE OTROS ACTIVOS")
        // Aprendizaje ligero con la serie real
        val (xMl, yMl) = datosMl(c)
        val actual = actualMl(c)
        fun probMl(p: Double?) = p?.let { probScore(it) }
        // 21 Random Forest: arboles de decision con bagging
        add(20, if (xMl.size >= 40 && actual != null) {
            val azar = Random(21)
            var votos = 0.0; var arboles = 0
            repeat(31) {
                val muestra = List(xMl.size) { azar.nextInt(xMl.size) }
                var prediccion = media(muestra.map { yMl[it] })
                // Arbol de profundidad 3 por divisiones voraces
                fun dividir(indices: List<Int>, profundidad: Int,
                            punto: DoubleArray): Double {
                    if (profundidad == 0 || indices.size < 8)
                        return media(indices.map { yMl[it] })
                    var mejor: Triple<Int, Double, Double>? = null
                    for (f in 0 until 6) {
                        val umbral = media(indices.map { xMl[it][f] })
                        val izq = indices.filter { xMl[it][f] <= umbral }
                        val der = indices.filter { xMl[it][f] > umbral }
                        if (izq.size < 4 || der.size < 4) continue
                        val error = izq.sumOf {
                            (yMl[it] - media(izq.map { i -> yMl[i] })).pow(2) } +
                            der.sumOf {
                                (yMl[it] - media(der.map { i -> yMl[i] })).pow(2) }
                        if (mejor == null || error < mejor!!.third)
                            mejor = Triple(f, umbral, error)
                    }
                    val division = mejor ?: return prediccion
                    val siguientes = indices.filter {
                        if (punto[division.first] <= division.second)
                            xMl[it][division.first] <= division.second
                        else xMl[it][division.first] > division.second
                    }
                    return dividir(siguientes, profundidad - 1, punto)
                }
                votos += dividir(muestra, 3, actual)
                arboles++
            }
            if (arboles == 0) null else probMl(votos / arboles)
        } else null)
        // 22 XGBoost: boosting de arboles pequenos (stumps)
        add(21, if (xMl.size >= 40 && actual != null) {
            var predicciones = DoubleArray(xMl.size) { media(yMl) }
            var actualPred = media(yMl)
            repeat(40) {
                val residuos = yMl.indices.map { yMl[it] - predicciones[it] }
                var mejor: Triple<Int, Double, Double>? = null
                for (f in 0 until 6) {
                    val umbral = media(xMl.map { it[f] })
                    val izq = xMl.indices.filter { xMl[it][f] <= umbral }
                    val der = xMl.indices.filter { xMl[it][f] > umbral }
                    if (izq.size < 5 || der.size < 5) continue
                    val error = izq.sumOf {
                        (residuos[it] - media(izq.map { i -> residuos[i] })).pow(2) } +
                        der.sumOf {
                            (residuos[it] - media(der.map { i -> residuos[i] })).pow(2) }
                    if (mejor == null || error < mejor!!.third)
                        mejor = Triple(f, umbral, error)
                }
                val division = mejor ?: return@repeat
                val izq = xMl.indices.filter {
                    xMl[it][division.first] <= division.second }
                val der = xMl.indices.filter {
                    xMl[it][division.first] > division.second }
                val valorIzq = media(izq.map { residuos[it] }) * 0.1
                val valorDer = media(der.map { residuos[it] }) * 0.1
                xMl.indices.forEach {
                    predicciones[it] += if (xMl[it][division.first] <=
                        division.second) valorIzq else valorDer
                }
                actualPred += if (actual[division.first] <= division.second)
                    valorIzq else valorDer
            }
            probMl(actualPred.coerceIn(0.0, 1.0))
        } else null)
        // 23 LSTM ligera: celda real, lectura entrenada (ridge)
        add(22, if (ret.size >= 60) {
            val oculto = 6
            val azar = Random(23)
            val wEntrada = DoubleArray(oculto * 4) { azar.nextDouble(-0.5, 0.5) }
            val wRecurrente = DoubleArray(oculto * oculto * 4) {
                azar.nextDouble(-0.3, 0.3) }
            fun estados(ventana: List<Double>): DoubleArray {
                var h = DoubleArray(oculto)
                var celda = DoubleArray(oculto)
                ventana.forEach { entrada ->
                    val puertas = DoubleArray(oculto * 4)
                    for (g in 0 until oculto * 4) {
                        var suma = wEntrada[g] * entrada * 100
                        for (j in 0 until oculto)
                            suma += wRecurrente[g * oculto + j] * h[j]
                        puertas[g] = suma
                    }
                    val nuevoH = DoubleArray(oculto)
                    val nuevaCelda = DoubleArray(oculto)
                    for (j in 0 until oculto) {
                        val olvido = sigmoide(puertas[j])
                        val entradaP = sigmoide(puertas[oculto + j])
                        val salida = sigmoide(puertas[2 * oculto + j])
                        val candidato = tanh(puertas[3 * oculto + j])
                        nuevaCelda[j] = olvido * celda[j] +
                            entradaP * candidato
                        nuevoH[j] = salida * tanh(nuevaCelda[j])
                    }
                    h = nuevoH; celda = nuevaCelda
                }
                return h + 1.0
            }
            val xs = mutableListOf<DoubleArray>()
            val ys = mutableListOf<Double>()
            for (i in 15 until ret.size - 1) {
                xs += estados(ret.subList(i - 15, i))
                ys += if (ret[i] > 0) 1.0 else 0.0
            }
            val pesos = ridge(xs, ys, 2.0)
            if (pesos == null) null else {
                val h = estados(ret.takeLast(15))
                probMl(sigmoide(h.indices.sumOf { h[it] * pesos[it] }))
            }
        } else null)
        // 24 Transformer ligero: atencion + lectura entrenada
        add(23, if (ret.size >= 60) {
            fun atencion(ventana: List<Double>): DoubleArray {
                val d = 4
                val azar = Random(24)
                val proyeccion = Array(d) {
                    DoubleArray(3) { azar.nextDouble(-0.5, 0.5) } }
                val tokens = ventana.indices.map { i ->
                    val rasgos = doubleArrayOf(ventana[i] * 100,
                        i.toDouble() / ventana.size, 1.0)
                    DoubleArray(d) { j ->
                        rasgos.indices.sumOf { rasgos[it] * proyeccion[j][it] } }
                }
                val ultimo = tokens.last()
                val pesosAtencion = tokens.map { token ->
                    exp(ultimo.indices.sumOf { ultimo[it] * token[it] } / 2)
                }
                val total = pesosAtencion.sum()
                return DoubleArray(d + 1) { j ->
                    if (j == d) 1.0 else tokens.indices.sumOf {
                        pesosAtencion[it] / total * tokens[it][j] }
                }
            }
            val xs = mutableListOf<DoubleArray>()
            val ys = mutableListOf<Double>()
            for (i in 15 until ret.size - 1) {
                xs += atencion(ret.subList(i - 15, i))
                ys += if (ret[i] > 0) 1.0 else 0.0
            }
            val pesos = ridge(xs, ys, 2.0)
            if (pesos == null) null else {
                val h = atencion(ret.takeLast(15))
                probMl(sigmoide(h.indices.sumOf { h[it] * pesos[it] }))
            }
        } else null)
        // 25 Reinforcement (paper): Q-learning tabular, sin dinero
        add(24, if (ret.size >= 80) {
            val q = Array(9) { DoubleArray(3) }
            fun estado(i: Int): Int {
                val rsiAprox = media(ret.subList(max(0, i - 14), i)) * 100
                val vol = desv(ret.subList(max(0, i - 14), i)) * 100
                val a = when { rsiAprox < -0.2 -> 0; rsiAprox > 0.2 -> 2; else -> 1 }
                val b = when { vol < 0.5 -> 0; vol > 1.5 -> 2; else -> 1 }
                return a * 3 + b
            }
            for (i in 15 until ret.size - 1) {
                val s = estado(i)
                val accion = q[s].indices.maxByOrNull { q[s][it] } ?: 1
                val recompensa = when (accion) {
                    0 -> -ret[i] * 100; 2 -> ret[i] * 100; else -> 0.0 }
                val siguiente = estado(i + 1)
                q[s][accion] += 0.1 * (recompensa +
                    0.9 * q[siguiente].max() - q[s][accion])
            }
            val s = estado(ret.size - 1)
            lim((q[s][2] - q[s][0]) * 30)
        } else null)
        // 26 Bayesiano: posterior con prior del sentimiento
        add(25, if (ret.size >= 40) {
            val subidas = ret.takeLast(40).count { it > 0 }
            val prior = miedo?.let { it / 100.0 } ?: 0.5
            val alfa = prior * 10 + subidas
            val beta = (1 - prior) * 10 + (40 - subidas)
            probMl(alfa / (alfa + beta))
        } else null)
        // 27 Wavelet Haar multiescala
        add(26, if (c.size >= 32) {
            var nivel = c.takeLast(32).map { ln(it) }
            var energia = 0.0; var escala = 1.0
            while (nivel.size >= 2) {
                val detalles = nivel.chunked(2)
                    .filter { it.size == 2 }
                    .map { (it[1] - it[0]) / sqrt(2.0) }
                energia += media(detalles) * escala
                nivel = nivel.chunked(2).filter { it.size == 2 }
                    .map { (it[0] + it[1]) / sqrt(2.0) }
                escala *= 1.6
            }
            lim(energia * 100 * 8)
        } else null)
        // 28 Fourier: ciclo dominante y su fase
        add(27, if (ret.size >= 64) {
            val datos = ret.takeLast(64)
            val m = media(datos)
            var mejorK = 1; var mejorAmplitud = 0.0
            var mejorFase = 0.0
            for (k in 2..16) {
                var re = 0.0; var im = 0.0
                datos.indices.forEach { n ->
                    val angulo = 2 * PI * k * n / datos.size
                    re += (datos[n] - m) * cos(angulo)
                    im -= (datos[n] - m) * sin(angulo)
                }
                val amplitud = sqrt(re * re + im * im)
                if (amplitud > mejorAmplitud) {
                    mejorAmplitud = amplitud; mejorK = k
                    mejorFase = atan2(im, re)
                }
            }
            val siguiente = -sin(mejorFase +
                2 * PI * mejorK * datos.size / datos.size)
            lim(siguiente * 70)
        } else null)
        // 29 Genético: evoluciona periodos EMA por backtesting
        add(28, if (c.size >= 80) {
            val azar = Random(29)
            fun aptitud(corta: Int, larga: Int): Double {
                if (corta >= larga) return -9.0
                var total = 0.0
                for (i in 40 until c.size - 1) {
                    val tramo = c.subList(0, i + 1)
                    val eC = ema(tramo, corta) ?: continue
                    val eL = ema(tramo, larga) ?: continue
                    total += (if (eC > eL) 1 else -1) * (ret.getOrNull(i) ?: 0.0)
                }
                return total
            }
            var poblacion = List(16) {
                (3 + azar.nextInt(15)) to (15 + azar.nextInt(30)) }
            repeat(12) {
                val ordenada = poblacion
                    .sortedByDescending { aptitud(it.first, it.second) }
                val elite = ordenada.take(6)
                poblacion = elite + List(10) {
                    val padre = elite[azar.nextInt(elite.size)]
                    val madre = elite[azar.nextInt(elite.size)]
                    val corta = (if (azar.nextBoolean()) padre.first
                        else madre.first) + azar.nextInt(-2, 3)
                    val larga = (if (azar.nextBoolean()) padre.second
                        else madre.second) + azar.nextInt(-3, 4)
                    corta.coerceIn(2, 30) to larga.coerceIn(10, 60)
                }
            }
            val mejor = poblacion.maxByOrNull { aptitud(it.first, it.second) }
            if (mejor == null) null else {
                val eC = ema(c, mejor.first); val eL = ema(c, mejor.second)
                if (eC == null || eL == null || precio == 0.0) null
                else (eC - eL) / precio * 100 * 40
            }
        } else null)
        // 30 Red neuronal MLP entrenada por gradiente
        add(29, if (xMl.size >= 40 && actual != null) {
            val azar = Random(30)
            val ocultas = 6
            val w1 = Array(ocultas) { DoubleArray(6) { azar.nextDouble(-0.4, 0.4) } }
            val b1 = DoubleArray(ocultas)
            val w2 = DoubleArray(ocultas) { azar.nextDouble(-0.4, 0.4) }
            var b2 = 0.0
            fun adelante(x: DoubleArray): Pair<DoubleArray, Double> {
                val h = DoubleArray(ocultas) { j ->
                    tanh(b1[j] + (0 until 6).sumOf { x[it] * w1[j][it] }) }
                return h to sigmoide(b2 + h.indices.sumOf { h[it] * w2[it] })
            }
            repeat(60) {
                xMl.indices.forEach { i ->
                    val (h, salida) = adelante(xMl[i])
                    val error = salida - yMl[i]
                    val gradSalida = error * salida * (1 - salida)
                    for (j in 0 until ocultas) {
                        val gradH = gradSalida * w2[j] * (1 - h[j] * h[j])
                        for (k in 0 until 6)
                            w1[j][k] -= 0.02 * gradH * xMl[i][k]
                        b1[j] -= 0.02 * gradH
                        w2[j] -= 0.02 * gradSalida * h[j]
                    }
                    b2 -= 0.02 * gradSalida
                }
            }
            probMl(adelante(actual).second)
        } else null)
        // 31 Regresión logística + KNN casos parecidos
        var knnTexto = "PRÓXIMAMENTE · FALTAN VELAS"
        add(30, if (xMl.size >= 40 && actual != null) {
            val pesos = DoubleArray(7)
            repeat(200) {
                xMl.indices.forEach { i ->
                    val salida = sigmoide(pesos.indices.sumOf {
                        pesos[it] * xMl[i][it] })
                    val error = salida - yMl[i]
                    pesos.indices.forEach { j ->
                        pesos[j] -= 0.01 * error * xMl[i][j] }
                }
            }
            val logistica = sigmoide(pesos.indices.sumOf {
                pesos[it] * actual[it] })
            val vecinos = xMl.indices.map { i ->
                i to sqrt((0 until 6).sumOf {
                    (xMl[i][it] - actual[it]).pow(2) })
            }.sortedBy { it.second }.take(15)
            val knn = media(vecinos.map { yMl[it.first] })
            knnTexto = "${vecinos.size} CASOS PARECIDOS · " +
                "${(knn * 100).toInt()} % SUBIÓ DESPUÉS"
            probMl((logistica + knn) / 2)
        } else null)
        // Guardar textos auxiliares para los 10 apartados
        ultimoKnn = knnTexto
        ultimoMonteCarlo = monteCarlo
        ultimaCorrelacion = if (correlaciones.isEmpty()) null
            else media(correlaciones)
        return r
    }

    private var ultimoKnn = "PRÓXIMAMENTE · FALTAN VELAS"
    private var ultimoMonteCarlo: Pair<Double, Pair<Double, Double>>? = null
    private var ultimaCorrelacion: Double? = null

    fun apartados(resultados: List<Resultado>,
                  serie: List<Double>): Apartados {
        val conDato = resultados.mapNotNull { it.puntuacion }
        val probabilidad = if (conDato.isEmpty()) null
            else (media(conDato) + 100) / 2
        val alcistas = conDato.count { it > 10 }
        val bajistas = conDato.count { it < -10 }
        val confianza = if (conDato.isEmpty()) null else
            max(alcistas, bajistas).toDouble() / conDato.size * 100 *
                (conDato.size / 31.0)
        val regimenScore = resultados.getOrNull(2)?.puntuacion
        val regimen = when {
            regimenScore == null -> "PRÓXIMAMENTE · FALTAN VELAS"
            regimenScore > 25 -> "TENDENCIA ALCISTA"
            regimenScore < -25 -> "TENDENCIA BAJISTA"
            else -> "LATERAL / INDECISO"
        }
        val ret = retornos(serie.filter { it > 0 })
        val riesgo = if (ret.size < 20) null else {
            val vol = desv(ret.takeLast(40)) * 100
            val ordenados = ret.takeLast(80).sorted()
            val var95 = abs(ordenados[(ordenados.size * 0.05).toInt()
                .coerceIn(0, ordenados.size - 1)]) * 100
            lim(vol * 18 + var95 * 10)
        }
        val motivo = resultados.filter { it.puntuacion != null }
            .maxByOrNull { abs(it.puntuacion ?: 0.0) }
            ?.let { "${it.nombre.uppercase()} " +
                "%+.0f".format(it.puntuacion) }
            ?: "PRÓXIMAMENTE · SIN DATOS"
        val precio = serie.lastOrNull() ?: 0.0
        val rango = ultimoMonteCarlo?.let {
            "%.2f – %.2f".format(it.second.first, it.second.second)
        } ?: "PRÓXIMAMENTE · FALTAN VELAS"
        val decision = when {
            probabilidad == null -> "PRÓXIMAMENTE · SIN DATOS"
            probabilidad >= 58 -> "HIPÓTESIS ALCISTA"
            probabilidad <= 42 -> "HIPÓTESIS BAJISTA"
            else -> "ESPERAR · SIN VENTAJA CLARA"
        }
        return Apartados(probabilidad, confianza, regimen, riesgo,
            motivo, ultimoKnn, rango,
            resultados.getOrNull(17)?.puntuacion,
            ultimaCorrelacion?.let { it * 100 }, decision)
    }
}

@Composable
fun PanelAlgoritmos31(state: UiState, def: AssetDef,
                      serie: List<Double>) {
    val velas = state.quotes[def.id]?.velas ?: emptyList()
    val otras = state.quotes.values
        .filter { it.assetId != def.id }
        .map { it.serie }.filter { it.size >= 30 }
    val resultados = Algoritmos31.calcular(serie, velas,
        state.miedoCodicia?.valor, otras)
    val ap = Algoritmos31.apartados(resultados, serie)
    val conDato = resultados.count { it.puntuacion != null }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Etiqueta43("31 ALGORITMOS INTERNOS · SE COMPLEMENTAN",
            Ambar41, 13)
        Text("$conDato/31 CON DATO REAL · MODELOS LIGEROS " +
            "ENTRENADOS EN EL TELÉFONO CON LA SERIE REAL",
            color = Suave43, fontSize = 11.sp)
        // Los 10 apartados unificados
        @Composable fun filaApartado(numero: Int, nombre: String,
                         valor: String, fraccion: Float,
                         positivo: Boolean?) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$numero · $nombre", color = Crema42,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                Text(valor, color = when (positivo) {
                        true -> Verde43; false -> Rojo43
                        null -> Ambar41 },
                    fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
            Barra43(fraccion.coerceIn(0f, 1f), when (positivo) {
                true -> Verde43; false -> Rojo43; null -> Ambar41 },
                alto = 10)
        }
        filaApartado(1, "PROBABILIDAD FINAL",
            ap.probabilidadFinal?.let { "%.0f %% ALCISTA".format(it) }
                ?: "PRÓXIMAMENTE",
            ((ap.probabilidadFinal ?: 50.0) / 100).toFloat(),
            ap.probabilidadFinal?.let { it >= 50 })
        filaApartado(2, "CONFIANZA AJUSTADA",
            ap.confianza?.let { "%.0f %%".format(it) }
                ?: "PRÓXIMAMENTE",
            ((ap.confianza ?: 0.0) / 100).toFloat(),
            ap.confianza?.let { it >= 50 })
        filaApartado(3, "RÉGIMEN", ap.regimen, 0.5f,
            when {
                ap.regimen.contains("ALCISTA") -> true
                ap.regimen.contains("BAJISTA") -> false
                else -> null })
        filaApartado(4, "RIESGO",
            ap.riesgo?.let { "%.0f / 100".format(it) }
                ?: "PRÓXIMAMENTE",
            ((ap.riesgo ?: 0.0) / 100).toFloat(),
            ap.riesgo?.let { it < 50 })
        filaApartado(5, "MOTIVO PRINCIPAL", ap.motivoPrincipal,
            0.5f, null)
        filaApartado(6, "CASOS PARECIDOS", ap.casosParecidos,
            0.5f, null)
        filaApartado(7, "RANGO PROBABLE", ap.rangoProbable,
            0.5f, null)
        filaApartado(8, "LIQUIDEZ",
            ap.liquidez?.let { "%+.0f".format(it) }
                ?: "PRÓXIMAMENTE · SIN VOLUMEN REAL",
            (((ap.liquidez ?: 0.0) + 100) / 200).toFloat(),
            ap.liquidez?.let { it >= 0 })
        filaApartado(9, "CORRELACIÓN",
            ap.correlacion?.let { "%+.0f %%".format(it) }
                ?: "PRÓXIMAMENTE · SIN OTROS ACTIVOS",
            (((ap.correlacion ?: 0.0) + 100) / 200).toFloat(),
            ap.correlacion?.let { it >= 0 })
        filaApartado(10, "DECISIÓN", ap.decision, 0.5f,
            when {
                ap.decision.contains("ALCISTA") -> true
                ap.decision.contains("BAJISTA") -> false
                else -> null })
        // Los 31 algoritmos, uno por uno
        Etiqueta43("LOS 31 ALGORITMOS", Ambar41, 11)
        resultados.forEachIndexed { i, resultado ->
            val p = resultado.puntuacion
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${i + 1}. ${resultado.nombre}",
                    color = Crema42, fontSize = 12.sp,
                    modifier = Modifier.weight(1f))
                Text(if (p == null)
                        "PRÓXIMAMENTE · ${resultado.motivoSinDato}"
                    else "%+.0f".format(p),
                    color = when {
                        p == null -> Rojo43
                        p >= 0 -> Verde43
                        else -> Rojo43 },
                    fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Barra43((((p ?: 0.0) + 100) / 200).toFloat()
                .coerceIn(0f, 1f), when {
                    p == null -> Suave43
                    p >= 0 -> Verde43
                    else -> Rojo43 }, alto = 8)
        }
        Text("HIPÓTESIS DE LOS 31 ALGORITMOS CON DATOS REALES, " +
            "NO RECOMENDACIÓN DE COMPRA NI VENTA",
            color = Suave43, fontSize = 11.sp)
    }
}
