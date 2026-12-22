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
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Fase 90: 31 algoritmos internos complementandose en los
 * 10 apartados del Analisis IA, sin quitar informacion.
 * Cada algoritmo calcula sobre la serie y las velas reales
 * ya descargadas y devuelve una puntuacion de -100 (bajista)
 * a +100 (alcista). Sin velas suficientes devuelve null y
 * se declara PRÓXIMAMENTE honesto, nunca se inventa.
 * El consenso pondera cada apartado por igual para que los
 * algoritmos se complementen y no se dupliquen entre si.
 */
object Algoritmos31 {
    data class Resultado(val apartado: String, val nombre: String,
                         val puntuacion: Double?)
    data class Consenso(val valor: Double, val acuerdoPct: Int,
                        val alcistas: Int, val bajistas: Int,
                        val conDato: Int)

    val apartados = listOf(
        "1 · TENDENCIA", "2 · MOMENTO", "3 · OSCILADORES",
        "4 · VOLATILIDAD", "5 · VOLUMEN",
        "6 · SOPORTE Y RESISTENCIA", "7 · PATRONES DE VELA",
        "8 · ESTADÍSTICA", "9 · RIESGO", "10 · FUERZA")

    private fun lim(v: Double) = v.coerceIn(-100.0, 100.0)
    private fun pct(parte: Double, total: Double) =
        if (total == 0.0) 0.0 else parte / total * 100
    private fun retornos(c: List<Double>) =
        c.zipWithNext { a, b -> if (a == 0.0) 0.0 else (b - a) / a }
    private fun media(v: List<Double>) =
        if (v.isEmpty()) 0.0 else v.average()
    private fun desviacion(v: List<Double>): Double {
        if (v.size < 2) return 0.0
        val m = media(v)
        return sqrt(v.sumOf { (it - m) * (it - m) } / v.size)
    }

    fun calcular(serie: List<Double>, velas: List<Vela>): List<Resultado> {
        val c = serie.filter { it > 0 }
        val precio = c.lastOrNull() ?: 0.0
        val r = mutableListOf<Resultado>()
        fun add(ap: Int, nombre: String, valor: Double?) {
            r += Resultado(apartados[ap], nombre,
                valor?.let { lim(it) })
        }
        // 1 · TENDENCIA (4)
        val emaCorta = ema(c, 9); val emaLarga = ema(c, 21)
        add(0, "Cruce EMA 9/21", if (emaCorta != null && emaLarga != null)
            pct(emaCorta - emaLarga, precio) * 40 else null)
        val smaCorta = mediaMovil(c, 10); val smaLarga = mediaMovil(c, 30)
        add(0, "Cruce SMA 10/30", if (smaCorta != null && smaLarga != null)
            pct(smaCorta - smaLarga, precio) * 40 else null)
        add(0, "Regresión lineal", if (c.size >= 20) {
            val t = c.takeLast(30); val n = t.size
            val mx = (n - 1) / 2.0; val my = media(t)
            val num = t.indices.sumOf { (it - mx) * (t[it] - my) }
            val den = t.indices.sumOf { (it - mx) * (it - mx) }
            if (den == 0.0) null else pct(num / den * n, precio) * 8
        } else null)
        add(0, "Ichimoku Tenkan/Kijun", if (velas.size >= 26) {
            fun medio(n: Int): Double {
                val t = velas.takeLast(n)
                return (t.maxOf { it.maximo } + t.minOf { it.minimo }) / 2
            }
            pct(medio(9) - medio(26), precio) * 40
        } else null)
        // 2 · MOMENTO (4)
        add(1, "RSI 14", rsi(c)?.let { (it - 50) * 2 })
        add(1, "MACD histograma", macd(c)?.let {
            if (precio == 0.0) null else pct(it.histograma, precio) * 60 })
        add(1, "Estocástico 14", if (velas.size >= 14) {
            val t = velas.takeLast(14)
            val hi = t.maxOf { it.maximo }; val lo = t.minOf { it.minimo }
            if (hi == lo) null else ((precio - lo) / (hi - lo) * 100 - 50) * 2
        } else null)
        add(1, "ROC 12", if (c.size > 12)
            pct(c.last() - c[c.size - 13], c[c.size - 13]) * 12 else null)
        // 3 · OSCILADORES (3)
        add(2, "CCI 20", if (velas.size >= 20) {
            val tp = velas.takeLast(20).map {
                (it.maximo + it.minimo + it.cierre) / 3 }
            val m = media(tp)
            val md = media(tp.map { abs(it - m) })
            if (md == 0.0) null else (tp.last() - m) / (0.015 * md) / 2
        } else null)
        add(2, "Williams %R 14", if (velas.size >= 14) {
            val t = velas.takeLast(14)
            val hi = t.maxOf { it.maximo }; val lo = t.minOf { it.minimo }
            if (hi == lo) null else ((hi - precio) / (hi - lo) * -100 + 50) * 2
        } else null)
        add(2, "Oscilador sin tendencia", if (c.size >= 24) {
            val sma = mediaMovil(c, 20)
            if (sma == null) null else pct(precio - sma, precio) * 25
        } else null)
        // 4 · VOLATILIDAD (3): posicion, no direccion inventada
        add(3, "ATR 14 %", atr56(velas)?.let {
            if (precio == 0.0) null else 50 - pct(it, precio) * 12 })
        add(3, "Bandas de Bollinger", bollinger56(c)?.let {
            (it.posicionPct - 50) * 1.6 })
        add(3, "Canal de Keltner", if (velas.size >= 20) {
            val ema20 = ema(c, 20); val atr = atr56(velas)
            if (ema20 == null || atr == null || atr == 0.0) null
            else (precio - ema20) / (2 * atr) * 100
        } else null)
        // 5 · VOLUMEN (3): solo volumen real de la fuente
        val conVolumen = velas.filter { it.volumen > 0 }
        add(4, "OBV pendiente", if (conVolumen.size >= 15) {
            var obv = 0.0; val puntos = mutableListOf<Double>()
            for (i in 1 until conVolumen.size) {
                val v = conVolumen[i]
                obv += when {
                    v.cierre > conVolumen[i - 1].cierre -> v.volumen
                    v.cierre < conVolumen[i - 1].cierre -> -v.volumen
                    else -> 0.0
                }
                puntos += obv
            }
            val ultimos = puntos.takeLast(10)
            val escala = conVolumen.takeLast(10).sumOf { it.volumen }
            if (escala == 0.0) null
            else (ultimos.last() - ultimos.first()) / escala * 100
        } else null)
        add(4, "MFI 14", if (conVolumen.size >= 15) {
            var positivo = 0.0; var negativo = 0.0
            val t = conVolumen.takeLast(15)
            for (i in 1 until t.size) {
                val tp = (t[i].maximo + t[i].minimo + t[i].cierre) / 3
                val tpPrev = (t[i - 1].maximo + t[i - 1].minimo +
                    t[i - 1].cierre) / 3
                val flujo = tp * t[i].volumen
                if (tp > tpPrev) positivo += flujo else negativo += flujo
            }
            if (positivo + negativo == 0.0) null
            else (positivo / (positivo + negativo) * 100 - 50) * 2
        } else null)
        add(4, "Distancia al VWAP", vwap82(velas)?.let {
            if (precio == 0.0) null else pct(precio - it, precio) * 30 })
        // 6 · SOPORTE Y RESISTENCIA (3)
        add(5, "Posición en rango 50", if (velas.size >= 20) {
            val t = velas.takeLast(50)
            val hi = t.maxOf { it.maximo }; val lo = t.minOf { it.minimo }
            if (hi == lo) null else ((precio - lo) / (hi - lo) * 100 - 50) * 1.6
        } else null)
        add(5, "Pivote clásico", if (velas.size >= 2) {
            val v = velas[velas.size - 2]
            val pivote = (v.maximo + v.minimo + v.cierre) / 3
            if (precio == 0.0) null else pct(precio - pivote, precio) * 60
        } else null)
        add(5, "Retroceso Fibonacci", if (velas.size >= 30) {
            val t = velas.takeLast(50)
            val hi = t.maxOf { it.maximo }; val lo = t.minOf { it.minimo }
            if (hi == lo) null else {
                val retroceso = (hi - precio) / (hi - lo)
                (0.618 - retroceso) * 160
            }
        } else null)
        // 7 · PATRONES DE VELA (3), ultimas velas reales
        add(6, "Envolvente", if (velas.size >= 2) {
            val a = velas[velas.size - 2]; val b = velas.last()
            when {
                b.cierre > b.apertura && a.cierre < a.apertura &&
                    b.cierre >= a.apertura && b.apertura <= a.cierre -> 80.0
                b.cierre < b.apertura && a.cierre > a.apertura &&
                    b.cierre <= a.apertura && b.apertura >= a.cierre -> -80.0
                else -> if (b.cierre >= b.apertura) 15.0 else -15.0
            }
        } else null)
        add(6, "Mechas de rechazo", velas.lastOrNull()?.let { v ->
            val rango = v.maximo - v.minimo
            if (rango == 0.0) null else {
                val mechaInf = min(v.apertura, v.cierre) - v.minimo
                val mechaSup = v.maximo - max(v.apertura, v.cierre)
                (mechaInf - mechaSup) / rango * 100
            }
        })
        add(6, "Cuerpo de la vela", velas.lastOrNull()?.let { v ->
            val rango = v.maximo - v.minimo
            if (rango == 0.0) null
            else (v.cierre - v.apertura) / rango * 100
        })
        // 8 · ESTADÍSTICA (3)
        add(7, "Z-score 30", if (c.size >= 30) {
            val t = c.takeLast(30); val sd = desviacion(t)
            if (sd == 0.0) null else (precio - media(t)) / sd * 40
        } else null)
        add(7, "Autocorrelación", if (c.size >= 30) {
            val ret = retornos(c.takeLast(40))
            val m = media(ret); val sd = desviacion(ret)
            if (sd == 0.0 || ret.size < 3) null else {
                val num = (0 until ret.size - 1).sumOf {
                    (ret[it] - m) * (ret[it + 1] - m) }
                val signo = if ((ret.lastOrNull() ?: 0.0) >= 0) 1 else -1
                num / ((ret.size - 1) * sd * sd) * 100 * signo
            }
        } else null)
        add(7, "Hurst aproximado", if (c.size >= 40) {
            val ret = retornos(c.takeLast(60))
            val m = media(ret); var acumulado = 0.0
            var maximo = 0.0; var minimo = 0.0
            ret.forEach { acumulado += it - m
                maximo = max(maximo, acumulado)
                minimo = min(minimo, acumulado) }
            val sd = desviacion(ret)
            if (sd == 0.0) null else {
                val hurst = ln((maximo - minimo) / sd) / ln(ret.size.toDouble())
                val direccion = if (c.last() >= c[c.size - 20]) 1 else -1
                (hurst - 0.5) * 160 * direccion
            }
        } else null)
        // 9 · RIESGO (3)
        add(8, "Sharpe de ventana", if (c.size >= 30) {
            val ret = retornos(c.takeLast(40))
            val sd = desviacion(ret)
            if (sd == 0.0) null else media(ret) / sd * 120
        } else null)
        add(8, "Drawdown actual", if (c.size >= 20) {
            val t = c.takeLast(60)
            val pico = t.max()
            if (pico == 0.0) null else 60 + pct(precio - pico, pico) * 6
        } else null)
        add(8, "VaR histórico 95 %", if (c.size >= 40) {
            val ret = retornos(c.takeLast(80)).sorted()
            val var95 = ret[(ret.size * 0.05).toInt()
                .coerceIn(0, ret.size - 1)]
            60 + var95 * 100 * 8
        } else null)
        // 10 · FUERZA (2)
        add(9, "ADX aproximado", if (velas.size >= 28) {
            var mas = 0.0; var menos = 0.0; var tr = 0.0
            for (i in velas.size - 14 until velas.size) {
                val v = velas[i]; val a = velas[i - 1]
                val sube = v.maximo - a.maximo
                val baja = a.minimo - v.minimo
                if (sube > baja && sube > 0) mas += sube
                if (baja > sube && baja > 0) menos += baja
                tr += max(v.maximo - v.minimo,
                    max(abs(v.maximo - a.cierre),
                        abs(v.minimo - a.cierre)))
            }
            if (tr == 0.0) null else (mas - menos) / tr * 140
        } else null)
        add(9, "Aroon 25", if (velas.size >= 25) {
            val t = velas.takeLast(25)
            val desdeMax = 24 - t.indexOfFirst {
                it.maximo == t.maxOf { v -> v.maximo } }
            val desdeMin = 24 - t.indexOfFirst {
                it.minimo == t.minOf { v -> v.minimo } }
            ((25 - desdeMax) - (25 - desdeMin)) / 25.0 * 100
        } else null)
        return r
    }

    /** Consenso complementario: cada apartado pesa igual,
     *  asi 4 algoritmos de tendencia no aplastan al volumen. */
    fun consenso(resultados: List<Resultado>): Consenso {
        val porApartado = resultados
            .filter { it.puntuacion != null }
            .groupBy { it.apartado }
            .values.map { grupo ->
                grupo.mapNotNull { it.puntuacion }.average() }
        val valor = if (porApartado.isEmpty()) 0.0
            else porApartado.average()
        val conDato = resultados.count { it.puntuacion != null }
        val alcistas = resultados.count { (it.puntuacion ?: 0.0) > 10 }
        val bajistas = resultados.count { (it.puntuacion ?: 0.0) < -10 }
        val acuerdo = if (conDato == 0) 0 else
            (max(alcistas, bajistas) * 100 / conDato)
        return Consenso(lim(valor), acuerdo, alcistas, bajistas, conDato)
    }
}

@Composable
fun PanelAlgoritmos31(state: UiState, def: AssetDef,
                      serie: List<Double>) {
    val velas = state.quotes[def.id]?.velas ?: emptyList()
    val resultados = Algoritmos31.calcular(serie, velas)
    val consenso = Algoritmos31.consenso(resultados)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Etiqueta43("31 ALGORITMOS INTERNOS · 10 APARTADOS · " +
            "SE COMPLEMENTAN", Ambar41, 13)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("CONSENSO COMPLEMENTARIO",
                color = Crema42, fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f))
            Text(if (consenso.conDato == 0) "PRÓXIMAMENTE"
                else "%+.0f · ACUERDO %d %%".format(
                    consenso.valor, consenso.acuerdoPct),
                color = when {
                    consenso.conDato == 0 -> Rojo43
                    consenso.valor >= 0 -> Verde43
                    else -> Rojo43 },
                fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        }
        Barra43(((consenso.valor + 100) / 200).toFloat()
            .coerceIn(0f, 1f),
            if (consenso.valor >= 0) Verde43 else Rojo43, alto = 14)
        Text("${consenso.alcistas} ALCISTAS · " +
            "${consenso.bajistas} BAJISTAS · " +
            "${consenso.conDato}/31 CON DATO REAL · " +
            "CADA APARTADO PESA IGUAL",
            color = Suave43, fontSize = 11.sp)
        Algoritmos31.apartados.forEach { apartado ->
            Etiqueta43(apartado, Ambar41, 11)
            resultados.filter { it.apartado == apartado }
                .forEach { resultado ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(resultado.nombre, color = Crema42,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f))
                        val p = resultado.puntuacion
                        Text(if (p == null)
                                "PRÓXIMAMENTE · FALTAN VELAS"
                            else "%+.0f".format(p),
                            color = when {
                                p == null -> Rojo43
                                p >= 0 -> Verde43
                                else -> Rojo43 },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold)
                    }
                    Barra43((((resultado.puntuacion ?: 0.0) + 100) / 200)
                        .toFloat().coerceIn(0f, 1f),
                        when {
                            resultado.puntuacion == null -> Suave43
                            resultado.puntuacion >= 0 -> Verde43
                            else -> Rojo43 }, alto = 8)
                }
        }
        Text("HIPÓTESIS DE LOS 31 ALGORITMOS CON DATOS REALES, " +
            "NO RECOMENDACIÓN DE COMPRA NI VENTA",
            color = Suave43, fontSize = 11.sp)
    }
}
