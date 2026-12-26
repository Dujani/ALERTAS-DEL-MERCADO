// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import com.dujani.fenxi.*
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.FuentesExternas148
import com.dujani.fenxi.graficas.Indicadores121
import com.dujani.fenxi.graficas.Vela
import com.dujani.fenxi.graficas.VelaOHLCV
import com.dujani.fenxi.noticias.NoticiasImpacto92
import com.dujani.fenxi.noticias.ResumenSecBreve158
import com.dujani.fenxi.ia.senalIA39
import com.dujani.fenxi.ia.ema
import com.dujani.fenxi.ia.macd
import com.dujani.fenxi.ia.rsi
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.MotorRust115
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*
import kotlin.random.Random

/**
 * Fases 90-91: 50 algoritmos internos complementandose, unificados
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
        val correlacion: Double?, val decision: String,
        val kelly: Double? = null)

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
        "Red neuronal", "Regresión logística + KNN",
        "Momentum ROC", "Williams %R", "CCI", "ADX / DMI",
        "OBV volumen", "VWAP desviación", "Ichimoku",
        "Supertrend", "Parabolic SAR", "Bollinger %B",
        "ATR régimen", "Estocástico", "MFI dinero",
        "Chaikin flujo", "Aroon", "Donchian ruptura",
        "Keltner", "Noticias impacto",
        "Noticias verificadas impacto")

    private fun lim(v: Double) = v.coerceIn(-100.0, 100.0)
    private fun retornos(c: List<Double>) =
        c.zipWithNext { a, b -> if (a == 0.0) 0.0 else (b - a) / a }
    // Fase 115 punto 1: algoritmos calculan en Rust por dentro.
    private fun media(v: List<Double>) = MotorRust115.media(v)
    private fun desv(v: List<Double>): Double =
        MotorRust115.desviacion(v)
    private fun sigmoide(x: Double) = 1 / (1 + exp(-x.coerceIn(-30.0, 30.0)))
    // Fase 115 punto 2: correlacion calculada en Rust.
    private fun correlacion(a: List<Double>, b: List<Double>): Double? =
        MotorRust115.correlacion(a, b)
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
                 otrasSeries: List<List<Double>> = emptyList(),
                 impactoNoticias: Double? = null,
                 impactoVerificado: Double? = null):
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

        // 32-50 (fase 91): indicadores reales sobre la serie
        // y las velas; noticias impacto desde expedientes
        // reales del activo. Sin dato: PRÓXIMAMENTE honesto.
        val v20 = velas.takeLast(20)
        val max20 = v20.maxOfOrNull { it.maximo }
        val min20 = v20.minOfOrNull { it.minimo }
        // 32 Momentum ROC 12
        add(31, if (c.size > 12 && c[c.size - 13] > 0)
            (precio / c[c.size - 13] - 1) * 100 * 12 else null)
        // 33 Williams %R
        add(32, if (max20 != null && min20 != null &&
                max20 > min20)
            ((max20 - precio) / (max20 - min20) * -100 + 50) * 2
            else null, "SIN VELAS OHLC")
        // 34 CCI
        add(33, if (v20.size >= 15) {
            val tp = v20.map { (it.maximo + it.minimo + it.cierre) / 3 }
            val m = media(tp); val md = media(tp.map { abs(it - m) })
            if (md == 0.0) null else (tp.last() - m) / (0.015 * md) / 2
        } else null, "SIN VELAS OHLC")
        // 35 ADX/DMI simplificado
        add(34, if (velas.size >= 28) {
            var mas = 0.0; var menos = 0.0; var tr = 0.0
            velas.takeLast(14).zipWithNext { a, b ->
                val sube = b.maximo - a.maximo
                val baja = a.minimo - b.minimo
                if (sube > baja && sube > 0) mas += sube
                if (baja > sube && baja > 0) menos += baja
                tr += max(b.maximo - b.minimo,
                    max(abs(b.maximo - a.cierre),
                        abs(b.minimo - a.cierre)))
            }
            if (tr == 0.0) null else (mas - menos) / tr * 100
        } else null, "SIN VELAS OHLC")
        // 36 OBV: pendiente del volumen acumulado con signo
        add(35, if (conVolumen.size >= 15) {
            var obv = 0.0; val serieObv = mutableListOf<Double>()
            conVolumen.forEach {
                obv += (if (it.cierre >= it.apertura) 1 else -1) *
                    it.volumen
                serieObv += obv
            }
            val total = conVolumen.sumOf { it.volumen }
            if (total == 0.0) null
            else (serieObv.last() -
                serieObv[serieObv.size - 11]) / total * 300
        } else null, "SIN VOLUMEN REAL EN LA FUENTE")
        // 37 VWAP desviación (precio frente a VWAP de velas)
        add(36, if (conVolumen.size >= 10) {
            val t = conVolumen.takeLast(30)
            val vol = t.sumOf { it.volumen }
            if (vol == 0.0) null else {
                val vwap = t.sumOf {
                    (it.maximo + it.minimo + it.cierre) / 3 *
                        it.volumen } / vol
                if (vwap == 0.0) null
                else (precio - vwap) / vwap * 100 * 25
            }
        } else null, "SIN VOLUMEN REAL EN LA FUENTE")
        // 38 Ichimoku: precio frente a Tenkan/Kijun y nube
        add(37, if (velas.size >= 52) {
            fun medio(n: Int): Double {
                val t = velas.takeLast(n)
                return (t.maxOf { it.maximo } +
                    t.minOf { it.minimo }) / 2
            }
            val tenkan = medio(9); val kijun = medio(26)
            val nube = medio(52)
            ((tenkan - kijun) + (precio - nube)) / precio * 100 * 20
        } else null, "SIN VELAS OHLC")
        // 39 Supertrend (ATR x3 sobre EMA)
        add(38, if (velas.size >= 20 && precio > 0) {
            val atr = media(velas.takeLast(14).map {
                it.maximo - it.minimo })
            val base = ema(c, 10) ?: precio
            (precio - base) / (atr + 1e-9) * 35
        } else null, "SIN VELAS OHLC")
        // 40 Parabolic SAR simplificado
        add(39, if (velas.size >= 15) {
            var sar = velas[velas.size - 15].minimo
            var af = 0.02; var extremo = velas[velas.size - 15].maximo
            velas.takeLast(14).forEach { v ->
                sar += af * (extremo - sar)
                if (v.maximo > extremo) {
                    extremo = v.maximo
                    af = min(af + 0.02, 0.2)
                }
            }
            if (precio == 0.0) null
            else (precio - sar) / precio * 100 * 15
        } else null, "SIN VELAS OHLC")
        // 41 Bollinger %B
        add(40, bollinger56(c)?.let { (it.posicionPct - 50) * 1.6 })
        // 42 ATR régimen: volatilidad frente a su media
        add(41, if (velas.size >= 28) {
            val rangos = velas.map { it.maximo - it.minimo }
            val atr = media(rangos.takeLast(14))
            val atrLargo = media(rangos.takeLast(28))
            val direccion = if ((tend ?: 0.0) >= 0) 1 else -1
            if (atrLargo == 0.0) null
            else direccion * (atr / atrLargo - 1) * 80
        } else null, "SIN VELAS OHLC")
        // 43 Estocástico %K
        add(42, if (max20 != null && min20 != null &&
                max20 > min20)
            ((precio - min20) / (max20 - min20) * 100 - 50) * 1.6
            else null, "SIN VELAS OHLC")
        // 44 MFI: flujo de dinero con volumen real
        add(43, if (conVolumen.size >= 15) {
            var positivo = 0.0; var negativo = 0.0
            conVolumen.takeLast(14).zipWithNext { a, b ->
                val tpA = (a.maximo + a.minimo + a.cierre) / 3
                val tpB = (b.maximo + b.minimo + b.cierre) / 3
                if (tpB >= tpA) positivo += tpB * b.volumen
                else negativo += tpB * b.volumen
            }
            if (positivo + negativo == 0.0) null
            else (positivo - negativo) /
                (positivo + negativo) * 100
        } else null, "SIN VOLUMEN REAL EN LA FUENTE")
        // 45 Chaikin: acumulacion/distribucion
        add(44, if (conVolumen.size >= 15) {
            val t = conVolumen.takeLast(20)
            val ad = t.sumOf { v ->
                val rango = v.maximo - v.minimo
                if (rango == 0.0) 0.0 else
                    ((v.cierre - v.minimo) -
                        (v.maximo - v.cierre)) / rango * v.volumen
            }
            val vol = t.sumOf { it.volumen }
            if (vol == 0.0) null else ad / vol * 100
        } else null, "SIN VOLUMEN REAL EN LA FUENTE")
        // 46 Aroon: recencia de maximo y minimo
        add(45, if (velas.size >= 25) {
            val t = velas.takeLast(25)
            val desdeMax = 24 - t.indices.maxByOrNull {
                t[it].maximo }!!
            val desdeMin = 24 - t.indices.minByOrNull {
                t[it].minimo }!!
            (desdeMin - desdeMax).toDouble() / 25 * 100
        } else null, "SIN VELAS OHLC")
        // 47 Donchian ruptura 20
        add(46, if (max20 != null && min20 != null &&
                max20 > min20)
            ((precio - (max20 + min20) / 2) /
                (max20 - min20)) * 160
            else null, "SIN VELAS OHLC")
        // 48 Keltner: precio frente a EMA20 en ATR
        add(47, if (velas.size >= 20 && precio > 0) {
            val atr = media(velas.takeLast(14).map {
                it.maximo - it.minimo })
            val base = ema(c, 20) ?: precio
            (precio - base) / (2 * atr + 1e-9) * 60
        } else null, "SIN VELAS OHLC")
        // 49 Noticias impacto: tono de expedientes reales
        //    del activo (positivo/negativo ponderado).
        add(48, impactoNoticias,
            "SIN NOTICIAS DEL ACTIVO EN EXPEDIENTES")
        // 50 Noticias verificadas impacto: solo confirmadas
        //    y parciales; desmentidas restan.
        add(49, impactoVerificado,
            "SIN NOTICIAS VERIFICADAS DEL ACTIVO")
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
                (conDato.size / 50.0)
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
        val soporte95 = if (serie.size >= 20)
            serie.takeLast(20).min() else null
        val rango = ultimoMonteCarlo?.let {
            "%.2f – %.2f".format(it.second.first, it.second.second) +
                (soporte95?.let { s -> " · SOPORTE %.2f".format(s) }
                    ?: "")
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
            ultimaCorrelacion?.let { it * 100 }, decision,
            resultados.getOrNull(5)?.puntuacion)
    }
}

/** Fase 101: barra unificada, un solo componente con el
 *  mismo tamano que Probabilidad Final, color segun valor,
 *  llenado y porcentaje de verificacion visible. */
@Composable
fun BarraUnificada101(fraccion: Float, positivo: Boolean?) {
    val f = fraccion.coerceIn(0f, 1f)
    val color = when (positivo) {
        true -> Verde43; false -> Rojo43; null -> Ambar41 }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { Barra43(f, color, alto = 10) }
        Spacer(Modifier.width(8.dp))
        Text("%.0f %%".format(f * 100), color = color,
            fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun PanelAlgoritmos31(state: UiState, def: AssetDef,
                      serie: List<Double>,
                      completo95: Boolean = true) {
    // Fase 101: sin velas o serie corta (noticia/expediente
    // de un activo no seguido) se traen velas reales de las
    // fuentes con respaldo, en segundo plano, sin inventar.
    var traida101 by remember(def.id) {
        mutableStateOf<com.dujani.fenxi.nucleo.Quote?>(null) }
    val serieBase = serie
    val velasBase = state.quotes[def.id]?.velas ?: emptyList()
    LaunchedEffect(def.id) {
        if (serieBase.size < 30 || velasBase.size < 52) {
            traida101 = withContext(Dispatchers.IO) {
                runCatching { com.dujani.fenxi.datos.Red
                    .cotizacionConRespaldo92(def,
                        System.currentTimeMillis()) }.getOrNull() }
        }
    }
    val serie = if (serieBase.size >= 30) serieBase
        else traida101?.serie?.takeIf { it.size > serieBase.size }
            ?: serieBase
    val velas = if (velasBase.size >= 52) velasBase
        else traida101?.velas?.takeIf { it.size > velasBase.size }
            ?: velasBase
    val otras = state.quotes.values
        .filter { it.assetId != def.id }
        .map { it.serie }.filter { it.size >= 30 }
    val noticiasActivo = state.expedientes.filter { e ->
        def.id in e.activos ||
            e.titulo.contains(def.simbolo, true) ||
            e.titulo.contains(def.nombre, true) }
    fun impacto(soloVerificadas: Boolean): Double? {
        val lista = if (soloVerificadas) noticiasActivo.filter {
            it.estado.name == "CONFIRMADA" ||
                it.estado.name == "PARCIAL" ||
                it.estado.name == "DESMENTIDA" }
            else noticiasActivo
        if (lista.isEmpty()) return null
        var suma = 0.0; var peso = 0.0
        lista.forEach { e ->
            val tono = when (e.tono) {
                "Positivo" -> 1.0; "Negativo" -> -1.0; else -> 0.0 }
            val w = when (e.estado.name) {
                "CONFIRMADA" -> 2.0; "PARCIAL" -> 1.0
                "DESMENTIDA" -> -1.0; else -> 0.5 }
            suma += tono * w; peso += abs(w)
        }
        return if (peso == 0.0) null else suma / peso * 100
    }
    // Fase 92: 50 algoritmos y aprendizajes en segundo
    // plano con cache; solo recalcula con precio, vela o
    // noticia nueva del activo. La pantalla no se congela.
    // Fase 129: la clave incluye la ultima vela completa
    // (cierre, maximo, minimo y volumen reales), la hora de
    // la cotizacion y la noticia mas reciente, para que los
    // 31+50 algoritmos, las noticias y el complemento se
    // recalculen sincronizados cuando se mueve la vela,
    // no solo cuando cambia el tamano de la serie.
    val ultimaVela129 = velas.lastOrNull()
    val claveAlg92 = "alg50|" + def.id + "|" + serie.size + "|" +
        (serie.lastOrNull()?.times(1000)?.toLong() ?: 0L) + "|" +
        velas.size + "|" + state.miedoCodicia?.valor + "|" +
        noticiasActivo.size + "|" + otras.size + "|" +
        (ultimaVela129?.tiempoEn ?: 0L) + "|" +
        (ultimaVela129?.cierre?.times(1000)?.toLong() ?: 0L) +
        "|" + (ultimaVela129?.maximo?.times(1000)?.toLong()
            ?: 0L) + "|" +
        (ultimaVela129?.minimo?.times(1000)?.toLong() ?: 0L) +
        "|" + (ultimaVela129?.volumen?.toLong() ?: 0L) + "|" +
        (state.quotes[def.id]?.actualizadoEn ?: 0L) + "|" +
        (noticiasActivo.maxOfOrNull { it.ultimaPublicacionEn } ?: 0L)
    val calculado92 = calculoSegundoPlano92(claveAlg92,
        null as Triple<List<Algoritmos31.Resultado>,
            Algoritmos31.Apartados,
            List<Pair<String, Double?>>>?) {
        val r = Algoritmos31.calcular(serie, velas,
            state.miedoCodicia?.valor, otras,
            impacto(false), impacto(true))
        Triple(r, Algoritmos31.apartados(r, serie), listOf(
            "Transformer profundo" to
                AprendizajeAvanzado91.transformerProfundo(serie),
            "Refuerzo profundo Q" to
                AprendizajeAvanzado91.refuerzoProfundo(serie),
            "Autosupervisado" to
                AprendizajeAvanzado91.autosupervisado(serie),
            "Federado local FedAvg" to
                AprendizajeAvanzado91.federadoLocal(
                    r.mapNotNull { it.puntuacion })))
    }
    if (calculado92 == null) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Etiqueta43("IA UNIVERSAL · 50 ALGORITMOS · TODO EL MERCADO",
                Ambar41, 13)
            Text("CALCULANDO EN SEGUNDO PLANO CON DATOS REALES… " +
                "LA PANTALLA SIGUE RESPONDIENDO",
                color = Suave43, fontSize = 11.sp)
            Barra43(0.5f, Ambar41, alto = 10)
        }
        return
    }
    val resultados = calculado92.first
    val ap = calculado92.second
    val conDato = resultados.count { it.puntuacion != null }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Etiqueta43("IA UNIVERSAL · 50 ALGORITMOS · TODO EL MERCADO",
            Ambar41, 13)
        Text("$conDato/50 CON DATO REAL · MODELOS LIGEROS " +
            "ENTRENADOS EN EL TELÉFONO CON LA SERIE REAL",
            color = Suave43, fontSize = 11.sp)
        // Fase 101: resumen de la noticia del activo debajo
        // de IA UNIVERSAL 50 ALGORITMOS.
        val noticia101 = noticiasActivo.firstOrNull()
        Text(if (noticia101 == null)
                "RESUMEN NOTICIA DEL ACTIVO: SIN NOTICIA REAL " +
                "DE " + def.simbolo + " TODAVÍA, NO SE INVENTA"
            else "RESUMEN NOTICIA DEL ACTIVO: " +
                noticia101.titulo.uppercase() + " · TONO " +
                noticia101.tono.uppercase() + " · " +
                noticia101.estado.etiqueta.uppercase() + " · " +
                noticiasActivo.size + " NOTICIA(S) DEL ACTIVO",
            color = Crema42, fontSize = 11.sp,
            fontWeight = FontWeight.Bold)
        // Fase 128: indicadores visibles de la grafica
        // votando y complementandose con los 31 algoritmos
        // de mercado, los algoritmos internos y de noticias
        // hasta 50, las noticias relevantes, la IA
        // disponible, el aprendizaje y el miedo/codicia,
        // sin duplicar lo mismo y declarando lo que falte.
        // Aplica a este activo sea el mercado que sea.
        val votoInd128 = Indicadores121.voto(
            velas.map { VelaOHLCV(it.tiempoEn, it.apertura,
                it.maximo, it.minimo, it.cierre,
                if (it.volumen > 0) it.volumen else null) })
        val ia128 = state.iaAnalisis?.takeIf {
            it.assetId == def.id &&
                System.currentTimeMillis() - it.generadoEn <
                    2L * 3600_000 }
        val impactoMax128 = noticiasActivo.maxOfOrNull {
            NoticiasImpacto92.impacto10(it) }
        val complemento128 = Complemento128.calcular(
            indicadores = votoInd128.componentes,
            algoritmos = resultados,
            noticiasImpacto = impacto(false),
            noticiasDetalle = if (noticiasActivo.isEmpty())
                "SIN NOTICIAS RELEVANTES DE " + def.simbolo
            else noticiasActivo.size.toString() +
                " NOTICIA(S) DEL ACTIVO · IMPACTO MÁX " +
                "%.1f/10".format(impactoMax128 ?: 0.0),
            iaPuntuacion = ia128?.puntuacion?.toDouble(),
            iaDetalle = ia128?.let {
                it.proveedor + " · " + it.modelo + " · " +
                    it.sesgo } ?: "",
            aprendizaje = calculado92.third.map { it.second },
            miedoCodicia = state.miedoCodicia?.valor)
        // Fase 157: tarjeta unica de consenso final y
        // nueve familias unificadas con una barra por
        // familia y detalle desplegable. Antes salian
        // decenas de barras: grupos del complemento, 10
        // apartados con barra, aprendizajes con barra y
        // los 50 uno por uno con barra. Ningun algoritmo
        // se quita ni se esconde; los equivalentes no
        // votan dos veces y el conteo unico auditado es
        // 68 (50 + 18 extras; VWAP/Ichimoku/Bollinger de
        // la grafica y miedo/codicia son el mismo dato
        // que sus algoritmos y no se cuentan aparte).
        var desglose171Global by remember(def.id) {
            mutableStateOf(false) }
        Placa43(Modifier.fillMaxWidth(),
            alTocar = { desglose171Global =
                !desglose171Global }) { Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // Fase 171: consenso final único de los 68
            // dentro de algoritmos unificados como
            // primera familia arriba, tendencia y precio
            // después; tap abre y cierra el desglose y
            // el párrafo consenso conjunto queda oculto
            // hasta desplegar.
            val desglose171 = desglose171Global
            Etiqueta43("CONSENSO FINAL ÚNICO · " +
                Familias157.catalogo().size +
                " ALGORITMOS · TOCA PARA " +
                if (desglose171) "CERRAR" else "ABRIR",
                Ambar41, 13)
            if (desglose171) Text(
                Complemento128.resumen(complemento128),
                color = when {
                    complemento128.consenso == null -> Rojo43
                    complemento128.consenso >= 18 -> Verde43
                    complemento128.consenso <= -18 -> Rojo43
                    else -> Crema42 },
                fontSize = 11.sp, fontWeight = FontWeight.Bold)
            BarraUnificada101(
                (((complemento128.consenso ?: 0.0) + 100) / 200)
                    .toFloat(),
                complemento128.consenso?.let { it >= 0 })
            @Composable fun renglon(nombre: String,
                                   valor: String) {
                Row(verticalAlignment =
                    Alignment.CenterVertically) {
                    Text(nombre, color = Suave43,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f))
                    Text(valor, color = when {
                            valor.startsWith("PRÓXIMAMENTE") ->
                                Rojo43
                            else -> Crema42 },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
            }
            if (desglose171) {
            renglon("PROBABILIDAD FINAL",
                ap.probabilidadFinal?.let {
                    "%.0f %% SUBIDA · %.0f %% BAJADA"
                        .format(it, 100 - it) }
                    ?: "PRÓXIMAMENTE · FALTAN VELAS")
            renglon("CONFIANZA AJUSTADA",
                ap.confianza?.let { "%.0f %%".format(it) }
                    ?: "PRÓXIMAMENTE · SIN ACIERTOS MEDIDOS")
            renglon("RÉGIMEN", ap.regimen)
            renglon("RIESGO",
                ap.riesgo?.let { r ->
                    (when { r < 33 -> "BAJO"; r < 66 -> "MEDIO"
                            else -> "ALTO" }) +
                        " %.0f/100 · KELLY ".format(r) +
                        (ap.kelly?.let { "%.0f %%".format(
                            it.coerceIn(0.0, 100.0)) }
                            ?: "PRÓXIMAMENTE · FALTAN VELAS") }
                    ?: "PRÓXIMAMENTE · FALTAN VELAS")
            renglon("MOTIVO PRINCIPAL", ap.motivoPrincipal)
            renglon("CASOS PARECIDOS", ap.casosParecidos)
            renglon("RANGO PROBABLE CON SOPORTE",
                ap.rangoProbable)
            renglon("LIQUIDEZ",
                ap.liquidez?.let { l ->
                    (when { l >= 33 -> "ALTA"
                            l >= -33 -> "MEDIA"
                            else -> "BAJA" }) +
                        " %+.0f".format(l) }
                    ?: "PRÓXIMAMENTE · SIN VOLUMEN REAL")
            renglon("CORRELACIÓN",
                ap.correlacion?.let { "%+.0f %%".format(it) }
                    ?: "PRÓXIMAMENTE · SIN OTROS ACTIVOS")
            renglon("DECISIÓN HIPÓTESIS", ap.decision)
            complemento128.grupos.forEach { grupo ->
                renglon(grupo.nombre + " " + grupo.conDato +
                    "/" + grupo.total,
                    grupo.puntuacion?.let {
                        "%+.0f".format(it) }
                        ?: "PRÓXIMAMENTE · SIN DATO REAL")
            }
            if (complemento128.faltantes.isNotEmpty())
                Text("FALTANTES: " +
                    complemento128.faltantes
                        .joinToString(" · ").uppercase(),
                    color = Rojo43, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold)
            }
        } }
        PanelFamilias157(Familias157.votar(
            resultados = resultados,
            indicadores = votoInd128.componentes,
            avanzados = calculado92.third,
            ia = ia128?.puntuacion?.toDouble(),
            noticias = impacto(false),
            miedo = state.miedoCodicia?.valor))
        // Fase 149: maquina del tiempo complementada con
        // este mismo consenso, sin contar dos veces.
        PanelMaquinaTiempo149(state, def,
            complemento = complemento128,
            velasCrudas = velas)
        Text("HIPÓTESIS UNIFICADA DE LOS ALGORITMOS CON " +
            "DATOS REALES, NO RECOMENDACIÓN DE COMPRA NI VENTA",
            color = Suave43, fontSize = 11.sp)
    }
}

/**
 * Fase 158: Analisis IA solo explicacion en palabras
 * (sesgo, fuerza, invalidacion, resumen de noticia,
 * resumen breve SEC/8-K y consenso en texto claro);
 * las barras unificadas de familias van fuera, en
 * apartado industrial separado con titulo propio,
 * tarjeta de consenso y nueve barras de familia con
 * detalle desplegable, no dentro del contorno de IA
 * ni amontonadas. La evidencia Fondos/ETF y
 * Derivados es tarjeta visual con barra de presion
 * y detalle tecnico solo al tocar, sin pared de
 * texto y sin quitar informacion. El consenso se
 * repite una sola vez por pantalla.
 */
@Composable
fun AnalisisIa10_95(state: UiState, def: AssetDef?) {
    if (def == null) {
        Text("PRÓXIMAMENTE · SIN ACTIVO IDENTIFICADO PARA " +
            "EL ANÁLISIS IA CON DATOS REALES",
            color = Rojo43, fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val senal = senalIA39(def, state.quotes[def.id])
        Text(if (senal == null)
                // Fase 169: sesgo complementado con
                // confianza y fuerza una sola vez, sin
                // invalidación, stop, entrada, objetivo
                // ni hipótesis no recomendación.
                "SESGO: SIN COTIZACIÓN REAL DE " +
                    def.simbolo + " TODAVÍA, NO SE INVENTA " +
                    "ANÁLISIS."
            else "SESGO " +
                (if (senal.alcista) "ALCISTA" else "BAJISTA") +
                " CON CONFIANZA " + senal.confianza +
                " % · FUERZA " +
                (when { senal.confianza >= 70 -> "ALTA"
                        senal.confianza >= 45 -> "MEDIA"
                        else -> "BAJA" }) +
                ".",
            color = Crema42, fontSize = 12.sp)
        val noticia = state.expedientes.firstOrNull { e ->
            def.id in e.activos ||
                e.titulo.contains(def.simbolo, true) ||
                e.titulo.contains(def.nombre, true) }
        Text(if (noticia == null)
                "RESUMEN NOTICIA DEL ACTIVO: SIN NOTICIA " +
                    "REAL DE " + def.simbolo +
                    " TODAVÍA, NO SE INVENTA"
            else "RESUMEN NOTICIA DEL ACTIVO: " +
                noticia.titulo.uppercase() + " · TONO " +
                noticia.tono.uppercase() + " · " +
                noticia.estado.etiqueta.uppercase(),
            color = Crema42, fontSize = 12.sp,
            fontWeight = FontWeight.Bold)
        ResumenSecBreve158(state, def)
        EvidenciaVisual158(def)
    }
    // Barras fuera de Analisis IA: apartado separado.
    Spacer(Modifier.height(8.dp))
    Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Etiqueta43("CONSENSO Y ALGORITMOS UNIFICADOS · " +
            "FUERA DE ANÁLISIS IA", Ambar41, 13)
        PanelAlgoritmos31(state, def,
            cierres43(state, def.id), completo95 = false)
    } }
}

/** Fase 158: evidencia Fondos/ETF y Derivados como
 *  tarjeta visual industrial: icono, titulo, estado,
 *  barra de presion compradora/vendedora probable,
 *  fuente con valor real en renglones claros, hora de
 *  consulta y antiguedad; detalle tecnico completo
 *  solo al tocar, sin quitar informacion. */
@Composable
fun EvidenciaVisual158(def: AssetDef) {
    var detalle by remember(def.id) { mutableStateOf(false) }
    Placa43(Modifier.fillMaxWidth(),
        alTocar = { detalle = !detalle }) { Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        // Fase 168: sin título amarillo Evidencia
        // Fondos/ETF ni texto rojo PRÓXIMAMENTE fuera;
        // esa información va en el detalle al tocar.
        val informe = FuentesExternas148.ultimoInforme151
            ?.takeIf { it.simbolo == def.simbolo
                .uppercase().substringBefore("/")
                .substringBefore("-") }
        if (informe == null) Text(
            "PRÓXIMAMENTE · ABRE LA GRAFICA CON VELAS DE " +
            def.simbolo.uppercase() + " PARA DESCARGAR LAS " +
            "FUENTES EXTERNAS; SOLO SE DESCARGA DONDE LAS " +
            "MINI VENTANAS SE DIBUJAN, SIN INVENTAR DATO",
            color = Rojo43, fontSize = 11.sp,
            fontWeight = FontWeight.Bold)
        else {
            val presion = informe.puntuacionDerivados
            Text("ESTADO: " + when {
                    presion == null -> "SIN DATO DE DERIVADOS"
                    kotlin.math.abs(presion) < 1.0 ->
                        "RESPONDIÓ NEUTRO, SIN SUPERAR UMBRAL"
                    presion > 0 -> "PRESIÓN COMPRADORA PROBABLE"
                    else -> "PRESIÓN VENDEDORA PROBABLE" } +
                " · " + informe.peticiones +
                " PETICIONES EN PARALELO · " +
                informe.msTotal + " MS TOTAL",
                color = Crema42, fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
            BarraUnificada101(
                (((presion ?: 0.0).coerceIn(-3.0, 3.0) + 3) / 6)
                    .toFloat(),
                presion?.let { it >= 0 })
            informe.evidencias.forEach { ev ->
                Row(verticalAlignment =
                    Alignment.CenterVertically) {
                    Text(ev.fuente.uppercase() + " · " +
                        ev.resultado.etiqueta,
                        color = Crema42, fontSize = 12.sp,
                        modifier = Modifier.weight(1f))
                    Text(ev.valor.ifBlank { "SIN VALOR" },
                        color = if (ev.valor.isBlank())
                            Rojo43 else Verde43,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold)
                }
            }
            Text("CONSULTADO " +
                java.text.SimpleDateFormat("dd/MM HH:mm:ss",
                    java.util.Locale("es", "MX"))
                    .format(java.util.Date(
                        informe.consultadoEn)) +
                " · ANTIGÜEDAD " +
                ((System.currentTimeMillis() -
                    informe.consultadoEn) / 1000) +
                " S · TOCA PARA EL DETALLE TÉCNICO COMPLETO",
                color = Suave43, fontSize = 11.sp)
            // Fase 164: tarjeta visual corta, sin pared
            // roja de letras ETF; motivo breve y el
            // detalle Farside/SoSoValue/pago solo al
            // tocar, sin tapar ANACRONÍA.
            if (informe.fondosProximamente != null &&
                !detalle) Text(
                "TOCA PARA EL DETALLE DE FONDOS/ETF",
                color = Suave43, fontSize = 11.sp)
            if (detalle) {
                informe.fondosProximamente?.let {
                    Text("FONDOS/ETF: " + it.uppercase(),
                        color = Rojo43, fontSize = 11.sp) }
                Text(informe.textoCompleto151().uppercase(),
                    color = Suave43, fontSize = 11.sp) }
        }
    } }
}
