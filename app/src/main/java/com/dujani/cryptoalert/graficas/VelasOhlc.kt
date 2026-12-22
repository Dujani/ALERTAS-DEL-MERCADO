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
import org.json.JSONObject
import kotlin.math.abs

// ---------- Velas OHLC reales (0.4.2, petición de Dujani) ----------

/** Vela real de la fuente: apertura, máximo, mínimo y cierre. */
data class Vela(
    val tiempoEn: Long,
    val apertura: Double,
    val maximo: Double,
    val minimo: Double,
    val cierre: Double,
    // Fase 82: volumen real por vela de la fuente ya integrada
    // (Kraken OHLC indice 6, Yahoo chart volume). 0 = la fuente
    // no lo dio en esa vela; nunca se inventa.
    val volumen: Double = 0.0
) {
    /** Verde si cierra por encima de la apertura; roja si por debajo. */
    val alcista: Boolean get() = cierre >= apertura
}

/** Velas OHLC de Kraken (intervalo según rango), ordenadas, sin duplicados. */
fun parseKrakenVelas(json: String): List<Vela> {
    val result = JSONObject(json).getJSONObject("result")
    val clave = result.keys().asSequence().firstOrNull { it != "last" }
        ?: return emptyList()
    val velas = result.getJSONArray(clave)
    val porHora = LinkedHashMap<Long, Vela>()
    for (i in 0 until velas.length()) {
        val v = velas.getJSONArray(i)
        val apertura = v.optString(1).toDoubleOrNull() ?: continue
        val maximo = v.optString(2).toDoubleOrNull() ?: continue
        val minimo = v.optString(3).toDoubleOrNull() ?: continue
        val cierre = v.optString(4).toDoubleOrNull() ?: continue
        if (listOf(apertura, maximo, minimo, cierre).any { it <= 0 }) continue
        val hora = v.optLong(0) * 1000L
        porHora[hora] = Vela(hora, apertura, maximo, minimo, cierre,
            v.optString(6).toDoubleOrNull() ?: 0.0)
    }
    return porHora.values.sortedBy { it.tiempoEn }
}

/** Velas OHLC de Yahoo chart; descarta puntos con cualquier nulo. */
fun parseYahooVelas(json: String): List<Vela> {
    val resultado = JSONObject(json).getJSONObject("chart")
        .getJSONArray("result").getJSONObject(0)
    val tiempos = resultado.optJSONArray("timestamp") ?: return emptyList()
    val q = resultado.getJSONObject("indicators")
        .getJSONArray("quote").getJSONObject(0)
    val aperturas = q.optJSONArray("open") ?: return emptyList()
    val maximos = q.optJSONArray("high") ?: return emptyList()
    val minimos = q.optJSONArray("low") ?: return emptyList()
    val cierres = q.optJSONArray("close") ?: return emptyList()
    val volumenes = q.optJSONArray("volume")
    val porHora = LinkedHashMap<Long, Vela>()
    val n = listOf(
        tiempos.length(), aperturas.length(), maximos.length(),
        minimos.length(), cierres.length()
    ).min()
    for (i in 0 until n) {
        if (aperturas.isNull(i) || maximos.isNull(i) ||
            minimos.isNull(i) || cierres.isNull(i)
        ) continue
        val a = aperturas.optDouble(i, 0.0)
        val mx = maximos.optDouble(i, 0.0)
        val mn = minimos.optDouble(i, 0.0)
        val c = cierres.optDouble(i, 0.0)
        if (listOf(a, mx, mn, c).any { it <= 0 }) continue
        val hora = tiempos.optLong(i) * 1000L
        porHora[hora] = Vela(hora, a, mx, mn, c,
            if (volumenes != null && i < volumenes.length() &&
                !volumenes.isNull(i))
                volumenes.optDouble(i, 0.0) else 0.0)
    }
    return porHora.values.sortedBy { it.tiempoEn }
}

/**
 * Agrega velas en tramos para no dibujar miles: apertura de la primera,
 * máximo de máximos, mínimo de mínimos y cierre de la última del tramo.
 * No inventa precios: solo resume velas reales.
 */
fun agregarVelas(velas: List<Vela>, maxVelas: Int = 90): List<Vela> {
    if (velas.size <= maxVelas || maxVelas < 2) return velas
    val porTramo = (velas.size + maxVelas - 1) / maxVelas
    return velas.chunked(porTramo).map { tramo ->
        Vela(
            tiempoEn = tramo.first().tiempoEn,
            apertura = tramo.first().apertura,
            maximo = tramo.maxOf { it.maximo },
            minimo = tramo.minOf { it.minimo },
            cierre = tramo.last().cierre,
            volumen = tramo.sumOf { it.volumen }
        )
    }
}

/**
 * Actualiza la vela en curso con un precio nuevo (WebSocket/sondeo):
 * si el precio cae en el mismo minuto que la última vela, mueve su
 * cierre y extremos; si es un minuto nuevo, abre vela nueva.
 */
fun actualizarVelaEnCurso(velas: List<Vela>, precio: Double, ahoraMs: Long): List<Vela> {
    if (precio <= 0) return velas
    val minuto = ahoraMs - (ahoraMs % 60_000L)
    val ultima = velas.lastOrNull()
    return if (ultima != null && ultima.tiempoEn >= minuto) {
        velas.dropLast(1) + ultima.copy(
            maximo = maxOf(ultima.maximo, precio),
            minimo = minOf(ultima.minimo, precio),
            cierre = precio
        )
    } else {
        (velas + Vela(minuto, precio, precio, precio, precio)).takeLast(240)
    }
}

// ---------- Miedo y codicia (alternative.me, verificado en vivo) ----------

data class MiedoCodicia(
    val valor: Int,
    /** Clasificación tal cual la da la fuente, traducida. */
    val clasificacion: String,
    /** Valor del día anterior si la fuente lo da; null si no. */
    val valorAyer: Int?,
    /** Hora del dato según la fuente. */
    val datoEn: Long,
    /** Cuándo lo obtuvo la app. */
    val obtenidoEn: Long
)

/** Rangos públicos del índice: 0-24, 25-44, 45-55, 56-74, 75-100. */
fun clasificacionMiedoCodicia(valor: Int): String = when (valor.coerceIn(0, 100)) {
    in 0..24 -> "Miedo extremo"
    in 25..44 -> "Miedo"
    in 45..55 -> "Neutral"
    in 56..74 -> "Codicia"
    else -> "Codicia extrema"
}

/** Ángulo de la aguja: 0 puntos a la izquierda (180°), 100 a la derecha (0°). */
fun anguloAguja(valor: Int): Float = 180f - valor.coerceIn(0, 100) * 1.8f

/** El índice se actualiza a diario; con más de 36 h se marca caducado. */
fun miedoCodiciaCaducado(datoEn: Long, ahoraMs: Long): Boolean =
    datoEn <= 0 || ahoraMs - datoEn > 36 * 3_600_000L

/**
 * Parser de api.alternative.me/fng. Lanza si la respuesta no trae un
 * valor válido: la app muestra el guardado o «sin dato», nunca inventa.
 */
fun parseMiedoCodicia(json: String, ahoraMs: Long): MiedoCodicia {
    val raiz = JSONObject(json)
    val datos = raiz.getJSONArray("data")
    require(datos.length() > 0) { "alternative.me sin datos" }
    val hoy = datos.getJSONObject(0)
    val valor = hoy.getString("value").toInt()
    require(valor in 0..100) { "Valor fuera de rango: $valor" }
    val ayer = if (datos.length() > 1) {
        datos.getJSONObject(1).optString("value").toIntOrNull()
            ?.takeIf { it in 0..100 }
    } else null
    return MiedoCodicia(
        valor = valor,
        clasificacion = clasificacionMiedoCodicia(valor),
        valorAyer = ayer,
        datoEn = hoy.optString("timestamp").toLongOrNull()?.times(1000L) ?: 0L,
        obtenidoEn = ahoraMs
    )
}

// ---------- Mensajes WebSocket público de Kraken v2 ----------

data class TickKraken(
    val assetId: String,
    val precio: Double,
    val variacion24h: Double,
    val datoEn: Long
)

private val SIMBOLO_WS_A_ID = mapOf(
    "BTC/USD" to "btc", "ETH/USD" to "eth", "XRP/USD" to "xrp",
    "XLM/USD" to "xlm", "HBAR/USD" to "hbar", "SOL/USD" to "sol"
)

/** Ticker WS: precio último y variación % 24 h reales del mensaje. */
fun parseWsTicker(json: String, ahoraMs: Long): List<TickKraken> {
    val raiz = JSONObject(json)
    if (raiz.optString("channel") != "ticker") return emptyList()
    val datos = raiz.optJSONArray("data") ?: return emptyList()
    return (0 until datos.length()).mapNotNull { i ->
        val d = datos.optJSONObject(i) ?: return@mapNotNull null
        val id = SIMBOLO_WS_A_ID[d.optString("symbol")] ?: return@mapNotNull null
        val precio = d.optDouble("last", 0.0)
        if (precio <= 0) return@mapNotNull null
        TickKraken(id, precio, d.optDouble("change_pct", 0.0), ahoraMs)
    }
}

/** Vela de 1 minuto WS en curso, con su activo. */
fun parseWsVela(json: String): Pair<String, Vela>? {
    val raiz = JSONObject(json)
    if (raiz.optString("channel") != "ohlc") return null
    val datos = raiz.optJSONArray("data") ?: return null
    if (datos.length() == 0) return null
    val d = datos.optJSONObject(0) ?: return null
    val id = SIMBOLO_WS_A_ID[d.optString("symbol")] ?: return null
    val apertura = d.optDouble("open", 0.0)
    val maximo = d.optDouble("high", 0.0)
    val minimo = d.optDouble("low", 0.0)
    val cierre = d.optDouble("close", 0.0)
    if (listOf(apertura, maximo, minimo, cierre).any { it <= 0 }) return null
    // interval_begin viene en ISO-8601 UTC con nanosegundos.
    val inicio = d.optString("interval_begin")
    val tiempo = try {
        java.time.Instant.parse(
            inicio.replace(Regex("\\.(\\d{3})\\d*Z$"), ".$1Z")
        ).toEpochMilli()
    } catch (_: Exception) {
        System.currentTimeMillis().let { it - it % 60_000L }
    }
    return id to Vela(tiempo, apertura, maximo, minimo, cierre)
}

/** Fusiona la vela WS en la lista: reemplaza la de su minuto o añade. */
fun fusionarVelaWs(velas: List<Vela>, vela: Vela): List<Vela> {
    val sinEsa = velas.filter { it.tiempoEn != vela.tiempoEn }
    return (sinEsa + vela).sortedBy { it.tiempoEn }.takeLast(240)
}

/** Variación % entre dos precios; null si la base no sirve. */
fun variacionEntre(base: Double, actual: Double): Double? =
    if (base == 0.0) null else (actual - base) / abs(base) * 100.0
