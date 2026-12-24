// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ia

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import kotlin.math.abs
import kotlin.math.sqrt

// Fase 39: SEÑAL DESTACADA IA para cada criptomoneda, tal cual la
// captura de Dujani, con datos reales calculados de la cotización
// (precio, variación 24 h y serie real). Sin datos no hay señal:
// se declara, no se inventa. No es recomendación de compra/venta.
data class SenalIA39(
    val activoId: String,
    val alcista: Boolean,
    val confianza: Int,       // 0..100
    val fuerza: Int,          // 0..100
    val precioActual: Double,
    val variacion24h: Double,
    val entrada: Double,
    val objetivo: Double,
    val stopLoss: Double
) {
    val fuerzaEtiqueta: String get() = when {
        fuerza >= 75 -> "MUY ALTA"; fuerza >= 55 -> "ALTA"
        fuerza >= 35 -> "MEDIA"; else -> "BAJA"
    }
}

fun senalIA39(def: AssetDef, q: Quote?): SenalIA39? {
    if (q == null || q.precio <= 0) return null
    val serie = q.serie.filter { it > 0 }
    // Tendencia real: media corta vs larga de la serie disponible.
    // Fase 96: misma ventana comparable que impulso78
    // (ultimas 48), no toda la serie de cada fuente.
    val corta = if (serie.size >= 4) serie.takeLast(4).average() else q.precio
    val larga = if (serie.isNotEmpty())
        serie.takeLast(48).average() else q.precio
    val tendencia = if (larga > 0) (corta - larga) / larga * 100 else 0.0
    // Fase 121: los indicadores del grafico (mapa de calor,
    // Bollinger, VWAP, Ichimoku, Fibonacci, volumen, RSI y
    // MACD) votan por dentro en Analisis IA con las velas
    // reales, aunque en el grafico solo se vea lo activado.
    val voto121 = Indicadores121.voto(
        q.velas.map { VelaOHLCV(it.tiempoEn, it.apertura,
            it.maximo, it.minimo, it.cierre,
            if (it.volumen > 0) it.volumen else null) })
        .puntuacion ?: 0.0
    val impulso = tendencia * 2 + q.variacion24h + voto121 * 1.5
    val alcista = impulso >= 0
    // Volatilidad real de la serie (desviación de retornos).
    val retornos = serie.zipWithNext { a, b -> if (a > 0) (b - a) / a else 0.0 }
    val vol = if (retornos.size >= 3) {
        val m = retornos.average()
        sqrt(retornos.sumOf { (it - m) * (it - m) } / retornos.size)
    } else 0.01
    val riesgo = (vol * 4).coerceIn(0.004, 0.08) // fracción de precio
    val dir = if (alcista) 1.0 else -1.0
    val entrada = q.precio * (1 + dir * riesgo * 0.35)
    val objetivo = q.precio * (1 + dir * riesgo * 2.2)
    val stop = q.precio * (1 - dir * riesgo * 1.1)
    val fuerza = (abs(impulso) * 9).toInt().coerceIn(4, 96)
    val confianza = (32 + fuerza * 0.55).toInt().coerceIn(20, 88)
    return SenalIA39(def.id, alcista, confianza, fuerza, q.precio,
        q.variacion24h, entrada, objetivo, stop)
}

/** Fase 56: la senal destacada es la MAS FUERTE entre los activos
 *  con cotizacion real y cambia sola cuando otra la supera
 *  (fuerza y, en empate, confianza). Sin datos no hay destacada. */
fun senalMasFuerte56(defs: List<AssetDef>,
                     quotes: Map<String, Quote>): Pair<AssetDef, SenalIA39>? =
    defs.mapNotNull { def -> senalIA39(def, quotes[def.id])?.let { def to it } }
        .maxWithOrNull(compareBy<Pair<AssetDef, SenalIA39>> { it.second.fuerza }
            .thenBy { it.second.confianza })

// Inicio más oscuro y compacto como fase01-inicio (fase 39).
const val RADAR_ALTO39 = 176
const val VELOCIMETRO_ALTO39 = 96
const val PANEL_BORDE39 = 1.2f
