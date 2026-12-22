package com.dujani.cryptoalert

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Fase 56 (anadido): siglas completas y funcionales.
 * RSI, MACD, ATR, EMA, SMA y BB con su nombre completo, valor real
 * calculado de la serie/velas descargadas y barra amplia
 * industrial. Fase 82: VWAP funcionando con el volumen real
 * por vela de las fuentes ya integradas (Kraken OHLC y Yahoo
 * chart, que ya lo traian y se descartaba); sin volumen en la
 * fuente se declara sin dato, nunca se inventa.
 * Sin la letra suelta de la puntuacion de anomalia en la interfaz.
 */

/** Nivel de sensibilidad: la letra cambia al mover el deslizador.
 *  Umbral bajo = detecta mas = mas sensible. */
fun nivelSensibilidad56(umbral: Double): String = when {
    umbral <= 2.0 -> "MUY SENSIBLE"
    umbral <= 2.8 -> "SENSIBLE"
    umbral <= 3.4 -> "NORMAL"
    else -> "POCO SENSIBLE"
}

/** Fase 82: VWAP real = suma(precio tipico x volumen) /
 *  suma(volumen), solo velas con volumen real de la fuente
 *  (Kraken/Yahoo). Null honesto si ninguna vela trae volumen. */
fun vwap82(velas: List<Vela>): Double? {
    val conVolumen = velas.filter { it.volumen > 0 }
    val total = conVolumen.sumOf { it.volumen }
    if (conVolumen.isEmpty() || total <= 0) return null
    return conVolumen.sumOf {
        (it.maximo + it.minimo + it.cierre) / 3 * it.volumen
    } / total
}

/** Fase 83: un indice (DXY, Nasdaq, S&P 500) no se negocia en
 *  si mismo y Yahoo no da volumen por vela; el volumen real
 *  esta en su futuro equivalente, que si se negocia. VWAP se
 *  calcula con las velas con volumen de ese futuro y se
 *  etiqueta como futuro, sin fingir volumen del indice. */
fun simboloFuturoVwap83(def: AssetDef): String? = when (def.claveFuente) {
    "DX-Y.NYB" -> "DX=F"
    "^GSPC" -> "ES=F"
    "^IXIC", "^NDX" -> "NQ=F"
    "^DJI" -> "YM=F"
    else -> null
}

/** Fase 83: texto honesto cuando no hay volumen: solo indices
 *  y divisas al contado carecen de volumen propio; en el resto
 *  es la fuente la que no lo dio en esas velas. */
fun textoSinVolumen83(def: AssetDef): String = when {
    def.categoria == Categoria.INDICES || def.unidad == "pts" ->
        "ÍNDICE SIN VOLUMEN PROPIO"
    def.categoria == Categoria.DIVISAS ->
        "DIVISA SIN VOLUMEN PROPIO"
    else -> "SIN VOLUMEN EN LA FUENTE"
}

/** ATR: rango verdadero medio de Wilder sobre velas reales. */
fun atr56(velas: List<Vela>, periodo: Int = 14): Double? {
    if (velas.size < periodo + 1) return null
    fun rango(i: Int): Double {
        val v = velas[i]; val cierrePrev = velas[i - 1].cierre
        return max(v.maximo - v.minimo,
            max(abs(v.maximo - cierrePrev), abs(v.minimo - cierrePrev)))
    }
    var atr = (1..periodo).sumOf { rango(it) } / periodo
    for (i in periodo + 1 until velas.size)
        atr = (atr * (periodo - 1) + rango(i)) / periodo
    return atr
}

data class Bollinger56(val superior: Double, val media: Double,
                       val inferior: Double, val posicionPct: Double)

/** BB: Bandas de Bollinger 20, 2 desviaciones, sobre cierres reales.
 *  posicionPct: 0 = banda inferior, 100 = banda superior. */
fun bollinger56(cierres: List<Double>, periodo: Int = 20,
                desviaciones: Double = 2.0): Bollinger56? {
    if (cierres.size < periodo) return null
    val tramo = cierres.takeLast(periodo)
    val media = tramo.average()
    val varianza = tramo.sumOf { (it - media) * (it - media) } / periodo
    val sd = sqrt(varianza)
    val superior = media + desviaciones * sd
    val inferior = media - desviaciones * sd
    val ultimo = cierres.last()
    val posicion = if (superior > inferior)
        (ultimo - inferior) / (superior - inferior) * 100 else 50.0
    return Bollinger56(superior, media, inferior, posicion)
}

@Composable
private fun FilaIndicador56(nombre: String, valor: String,
                            fraccion: Float, color: Color) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(nombre, color = Crema42, fontSize = 13.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(valor, color = color, fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(4.dp))
        // Barra amplia industrial, todo el ancho de la placa.
        Barra43(fraccion.coerceIn(0f, 1f), color, alto = 14)
    }
}

@Composable
fun PanelIndicadores56(state: UiState, def: AssetDef, serie: List<Double>) {
    val q = state.quotes[def.id]
    val precio = q?.precio ?: serie.lastOrNull()
    val rsiV = rsi(serie)
    val macdV = macd(serie)
    val atrV = q?.velas?.let { atr56(it) }
    val emaV = ema(serie, 21)
    val periodoSma = if (serie.size >= 50) 50 else 20
    val smaV = mediaMovil(serie, periodoSma)
    val bbV = bollinger56(serie)
    fun dinero(v: Double?) = v?.let {
        formatoPrecio(it, def.decimales.coerceAtMost(2))
    } ?: "SIN DATO"
    fun fraccionPrecio(v: Double?): Float =
        if (v == null || precio == null || precio == 0.0) 0f
        else (v / precio).toFloat().coerceIn(0f, 1f)
    Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Etiqueta43("INDICADORES · NOMBRE COMPLETO Y VALOR REAL", Ambar41, 13)
        FilaIndicador56("RSI · ÍNDICE DE FUERZA RELATIVA",
            rsiV?.let { "%.1f".format(it) } ?: "SIN DATO",
            ((rsiV ?: 0.0) / 100).toFloat(),
            when { rsiV == null -> Suave43; rsiV > 70 -> Rojo43
                rsiV < 30 -> Verde43; else -> Ambar41 })
        FilaIndicador56("MACD · CONVERGENCIA Y DIVERGENCIA DE MEDIAS MÓVILES",
            macdV?.let { "%.4f".format(it.histograma) } ?: "SIN DATO",
            if (macdV == null || precio == null || precio == 0.0) 0f
            else (0.5 + macdV.histograma / precio * 20).toFloat(),
            if ((macdV?.histograma ?: 0.0) >= 0) Verde43 else Rojo43)
        FilaIndicador56("ATR · RANGO VERDADERO MEDIO", dinero(atrV),
            if (atrV == null || precio == null || precio == 0.0) 0f
            else (atrV / precio * 10).toFloat(), Ambar41)
        FilaIndicador56("EMA 21 · MEDIA MÓVIL EXPONENCIAL", dinero(emaV),
            fraccionPrecio(emaV),
            if (precio != null && emaV != null && precio >= emaV) Verde43 else Rojo43)
        FilaIndicador56("SMA $periodoSma · MEDIA MÓVIL SIMPLE", dinero(smaV),
            fraccionPrecio(smaV),
            if (precio != null && smaV != null && precio >= smaV) Verde43 else Rojo43)
        FilaIndicador56("BB · BANDAS DE BOLLINGER",
            bbV?.let { "${"%.0f".format(it.posicionPct)} % · " +
                dinero(it.inferior) + " / " + dinero(it.superior) } ?: "SIN DATO",
            ((bbV?.posicionPct ?: 0.0) / 100).toFloat(),
            when { bbV == null -> Suave43
                bbV.posicionPct > 100 -> Rojo43
                bbV.posicionPct < 0 -> Verde43
                else -> Ambar41 })
        // Fase 82/83: VWAP con volumen real por vela
        // (Kraken/Yahoo). En indices sin volumen propio (DXY)
        // se busca el futuro equivalente con volumen real y
        // se etiqueta como futuro; si tampoco responde, se
        // declara indice sin volumen propio, sin inventar.
        val vwapPropio = q?.velas?.let { vwap82(it) }
        val futuro83 = if (vwapPropio == null)
            simboloFuturoVwap83(def) else null
        var vwapFuturo by remember(def.id) {
            mutableStateOf<Double?>(null) }
        LaunchedEffect(def.id, futuro83) {
            if (futuro83 != null)
                vwapFuturo = Red.vwapFuturo83(futuro83)
        }
        val vwapV = vwapPropio ?: vwapFuturo
        FilaIndicador56("VWAP · PRECIO MEDIO PONDERADO POR VOLUMEN" +
            when {
                vwapFuturo != null && futuro83 != null ->
                    " · FUTURO $futuro83 · YAHOO FINANCE"
                else -> q?.fuente?.let { " · " + it.uppercase() } ?: ""
            },
            vwapV?.let {
                if (def.unidad == "USD") dinero(it)
                else formatoNumero(it, def.decimales) + " " +
                    def.unidad.uppercase()
            } ?: textoSinVolumen83(def),
            fraccionPrecio(vwapV),
            if (precio != null && vwapV != null && precio >= vwapV)
                Verde43 else Rojo43)
    } }
}
