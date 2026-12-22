package com.dujani.cryptoalert.analisis

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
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
import org.json.JSONObject
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.sign
import kotlin.math.sqrt

// ---------- Intermercado y grafo (fase 4) ----------
// Correlaciones calculadas con series reales de Kraken (OHLC diario) y
// Yahoo Finance (chart 6 meses, intervalo diario). Una correlación
// describe cómo se han movido dos activos juntos en una ventana; no
// demuestra que uno cause el movimiento del otro.

const val DIA_MS = 86_400_000L

/** Punto diario de una serie histórica real (cierre del día, UTC). */
data class PuntoSerie(val diaEn: Long, val cierre: Double)

data class SerieActivo(
    val assetId: String,
    val puntos: List<PuntoSerie>,
    val fuente: String,
    val descargadaEn: Long
) {
    val suficiente: Boolean get() = puntos.size >= 40
}

private fun diaUtc(ms: Long): Long = ms - (ms % DIA_MS)

/** OHLC diario de Kraken: [hora, apertura, máximo, mínimo, cierre, vwap, volumen, operaciones]. */
fun parseKrakenOhlcDiario(json: String): List<PuntoSerie> {
    val result = JSONObject(json).getJSONObject("result")
    val clave = result.keys().asSequence().firstOrNull { it != "last" } ?: return emptyList()
    val velas = result.getJSONArray(clave)
    val porDia = LinkedHashMap<Long, Double>()
    for (i in 0 until velas.length()) {
        val vela = velas.getJSONArray(i)
        val cierre = vela.optString(4).toDoubleOrNull() ?: continue
        if (cierre <= 0) continue
        porDia[diaUtc(vela.optLong(0) * 1000L)] = cierre
    }
    return porDia.entries.sortedBy { it.key }.map { PuntoSerie(it.key, it.value) }
}

/** Chart diario de Yahoo Finance: timestamp[] + indicators.quote[0].close[]. */
fun parseYahooHistorico(json: String): List<PuntoSerie> {
    val resultado = JSONObject(json).getJSONObject("chart")
        .getJSONArray("result").getJSONObject(0)
    val tiempos = resultado.optJSONArray("timestamp") ?: return emptyList()
    val cierres = resultado.getJSONObject("indicators")
        .getJSONArray("quote").getJSONObject(0).getJSONArray("close")
    val porDia = LinkedHashMap<Long, Double>()
    for (i in 0 until minOf(tiempos.length(), cierres.length())) {
        if (cierres.isNull(i)) continue
        val cierre = cierres.optDouble(i, 0.0)
        if (cierre <= 0) continue
        porDia[diaUtc(tiempos.optLong(i) * 1000L)] = cierre
    }
    return porDia.entries.sortedBy { it.key }.map { PuntoSerie(it.key, it.value) }
}

/**
 * Rendimientos logarítmicos diarios por día UTC. Un rendimiento solo se
 * calcula si el punto anterior está a 4 días o menos (fin de semana y
 * festivos); con huecos mayores no se inventa el tramo que falta.
 */
fun rendimientosPorDia(puntos: List<PuntoSerie>): Map<Long, Double> {
    val ordenados = puntos.sortedBy { it.diaEn }
    val salida = LinkedHashMap<Long, Double>()
    for (i in 1 until ordenados.size) {
        val anterior = ordenados[i - 1]
        val actual = ordenados[i]
        val huecoDias = (actual.diaEn - anterior.diaEn) / DIA_MS
        if (huecoDias in 1..4 && anterior.cierre > 0 && actual.cierre > 0) {
            salida[actual.diaEn] = ln(actual.cierre / anterior.cierre)
        }
    }
    return salida
}

/** Coeficiente de Pearson; null si no hay variación o muestras mínimas. */
fun pearson(xs: List<Double>, ys: List<Double>): Double? {
    if (xs.size != ys.size || xs.size < 3) return null
    val mx = xs.average()
    val my = ys.average()
    var sxy = 0.0
    var sxx = 0.0
    var syy = 0.0
    for (i in xs.indices) {
        val dx = xs[i] - mx
        val dy = ys[i] - my
        sxy += dx * dy
        sxx += dx * dx
        syy += dy * dy
    }
    if (sxx <= 0.0 || syy <= 0.0) return null
    return (sxy / sqrt(sxx * syy)).coerceIn(-1.0, 1.0)
}

/** Muestras mínimas para mostrar un coeficiente en cada ventana. */
fun muestrasMinimas(ventanaDias: Int): Int = when (ventanaDias) {
    7 -> 4
    30 -> 12
    else -> 35
}

data class CorrelacionPar(
    val a: String,
    val b: String,
    val ventanaDias: Int,
    val coeficiente: Double,
    val muestras: Int,
    val calculadaEn: Long,
    /** Coeficiente de la ventana anterior de igual longitud, si hay datos. */
    val coeficienteAnterior: Double? = null,
    val muestrasAnterior: Int = 0
) {
    val cambio: Double?
        get() = coeficienteAnterior?.let { coeficiente - it }
    val fuerza: String
        get() = when {
            abs(coeficiente) >= 0.7 -> "fuerte"
            abs(coeficiente) >= 0.4 -> "moderada"
            abs(coeficiente) >= 0.2 -> "débil"
            else -> "casi nula"
        }
}

private fun coeficienteEnVentana(
    ra: Map<Long, Double>, rb: Map<Long, Double>,
    desdeExclusivo: Long, hastaInclusivo: Long
): Pair<Double, Int>? {
    val dias = (ra.keys intersect rb.keys)
        .filter { it > desdeExclusivo && it <= hastaInclusivo }
        .sorted()
    if (dias.size < 3) return null
    val coef = pearson(dias.map { ra.getValue(it) }, dias.map { rb.getValue(it) })
        ?: return null
    return coef to dias.size
}

/**
 * Correlaciones de todos los pares con serie en la ventana pedida.
 * Solo se devuelven pares con muestras suficientes; el resto se dice
 * «sin muestras suficientes» en la pantalla, sin coeficiente inventado.
 */
fun calcularCorrelaciones(
    series: List<SerieActivo>, ventanaDias: Int, ahoraMs: Long
): List<CorrelacionPar> {
    val rendimientos = series.associate { it.assetId to rendimientosPorDia(it.puntos) }
    val ids = series.map { it.assetId }
    val hasta = diaUtc(ahoraMs) + DIA_MS - 1
    val desde = hasta - ventanaDias * DIA_MS
    val desdeAnterior = desde - ventanaDias * DIA_MS
    val minimo = muestrasMinimas(ventanaDias)
    val salida = ArrayList<CorrelacionPar>()
    for (i in ids.indices) {
        for (j in i + 1 until ids.size) {
            val ra = rendimientos[ids[i]] ?: continue
            val rb = rendimientos[ids[j]] ?: continue
            val actual = coeficienteEnVentana(ra, rb, desde, hasta) ?: continue
            if (actual.second < minimo) continue
            val anterior = coeficienteEnVentana(ra, rb, desdeAnterior, desde)
            salida += CorrelacionPar(
                a = ids[i], b = ids[j], ventanaDias = ventanaDias,
                coeficiente = actual.first, muestras = actual.second,
                calculadaEn = ahoraMs,
                coeficienteAnterior = anterior
                    ?.takeIf { it.second >= minimo }?.first,
                muestrasAnterior = anterior?.second ?: 0
            )
        }
    }
    return salida.sortedByDescending { abs(it.coeficiente) }
}

// ---------- Divergencias ----------

data class Divergencia(
    val a: String, val b: String, val coeficiente30: Double,
    val variacionA: Double, val variacionB: Double, val umbralPct: Double
)

/**
 * Pares con correlación de 30 días apreciable (|r| >= 0,5) que hoy se
 * mueven contra lo que esa relación haría esperar, con ambos
 * movimientos por encima del umbral elegido. Es algo a investigar,
 * no una oportunidad confirmada.
 */
fun detectarDivergencias(
    correlaciones30: List<CorrelacionPar>,
    variaciones24h: Map<String, Double>,
    umbralPct: Double
): List<Divergencia> = correlaciones30.mapNotNull { c ->
    if (abs(c.coeficiente) < 0.5) return@mapNotNull null
    val va = variaciones24h[c.a] ?: return@mapNotNull null
    val vb = variaciones24h[c.b] ?: return@mapNotNull null
    if (abs(va) < umbralPct || abs(vb) < umbralPct) return@mapNotNull null
    val signoEsperadoB = sign(c.coeficiente) * sign(va)
    if (sign(vb) == signoEsperadoB || vb == 0.0) return@mapNotNull null
    Divergencia(c.a, c.b, c.coeficiente, va, vb, umbralPct)
}

// ---------- Grafo: nodos y aristas tipificadas ----------

enum class TipoArista(val etiqueta: String) {
    CORRELACION("Correlación calculada"),
    COMENCION("Co-mención en noticias"),
    ESTRUCTURAL("Relación estructural")
}

data class AristaGrafo(
    val desde: String,
    val hasta: String,
    val tipo: TipoArista,
    /** 0..1, para el grosor en el grafo. */
    val intensidad: Double,
    val evidencia: String,
    val confianza: String,
    val vigencia: String,
    val actualizadaEn: Long,
    val expedienteIds: List<String> = emptyList()
)

/**
 * Relaciones estructurales conocidas entre activos prioritarios, con su
 * explicación. Son contexto, no una medición: la medición es la
 * correlación calculada y el contraste es la co-mención en noticias.
 */
val RELACIONES_ESTRUCTURALES: List<Triple<String, String, String>> = listOf(
    Triple(
        "btc", "eth",
        "Las dos mayores criptomonedas comparten mercado, liquidez y " +
            "sentimiento de riesgo cripto; suelen moverse juntas."
    ),
    Triple(
        "oro", "plata",
        "Metales preciosos: la plata suma uso industrial, el oro es más " +
            "refugio; comparten demanda de protección."
    ),
    Triple(
        "oro", "usd",
        "El oro cotiza en dólares: un dólar fuerte tiende a encarecerlo " +
            "para compradores de otras divisas."
    ),
    Triple(
        "petroleo", "nasdaq",
        "La energía cara presiona costes e inflación, lo que suele pesar " +
            "sobre las valoraciones tecnológicas."
    ),
    Triple(
        "nasdaq", "sp500",
        "Índices de EE. UU. con grandes tecnológicas en común: el Nasdaq " +
            "concentra lo que el S&P 500 reparte entre sectores."
    ),
    Triple(
        "usd", "mxn",
        "USD/MXN es el precio del dólar en pesos: si el índice dólar " +
            "sube, el par suele subir (peso más débil), y al revés."
    ),
    Triple(
        "btc", "nasdaq",
        "Ambos se han comportado como activos de riesgo en fases de " +
            "liquidez abundante o escasa; la relación cambia por épocas."
    ),
    Triple(
        "xrp", "xlm",
        "Redes de pagos transfronterizos: comparten narrativa de " +
            "remesas y sensibilidad a la regulación de pagos."
    )
)

fun construirAristas(
    correlaciones30: List<CorrelacionPar>,
    expedientes: List<Expediente>,
    ahoraMs: Long
): List<AristaGrafo> {
    val aristas = ArrayList<AristaGrafo>()

    // Correlación calculada (30 días, solo relaciones apreciables).
    for (c in correlaciones30) {
        if (abs(c.coeficiente) < 0.35) continue
        aristas += AristaGrafo(
            desde = c.a, hasta = c.b, tipo = TipoArista.CORRELACION,
            intensidad = abs(c.coeficiente),
            evidencia = "r = ${formatoCoef(c.coeficiente)} en 30 días con " +
                "${c.muestras} rendimientos diarios alineados (${c.fuerza}).",
            confianza = if (c.muestras >= 20) "Alta (muestras suficientes)"
            else "Media (muestras justas)",
            vigencia = "Ventana de 30 días hasta hoy",
            actualizadaEn = c.calculadaEn
        )
    }

    // Co-mención: activos y entidades que aparecen en el mismo expediente.
    data class Acumulado(var veces: Int = 0, val ids: MutableList<String> = mutableListOf())
    val paresActivos = HashMap<Pair<String, String>, Acumulado>()
    val paresEntidad = HashMap<Pair<String, String>, Acumulado>()
    for (exp in expedientes) {
        val activos = exp.activos.distinct().sorted()
        for (i in activos.indices) {
            for (j in i + 1 until activos.size) {
                val ac = paresActivos.getOrPut(activos[i] to activos[j]) { Acumulado() }
                ac.veces++; ac.ids += exp.id
            }
            for (entidad in exp.entidades.distinct()) {
                val ac = paresEntidad.getOrPut(entidad to activos[i]) { Acumulado() }
                ac.veces++; ac.ids += exp.id
            }
        }
    }
    for ((par, ac) in paresActivos) {
        aristas += AristaGrafo(
            desde = par.first, hasta = par.second, tipo = TipoArista.COMENCION,
            intensidad = minOf(1.0, ac.veces / 3.0),
            evidencia = "Aparecen juntos en ${ac.veces} expediente(s) de " +
                "noticias actuales. Toca para verlos.",
            confianza = "Según el estado de verificación de cada expediente",
            vigencia = "Expedientes cargados ahora",
            actualizadaEn = ahoraMs, expedienteIds = ac.ids.distinct()
        )
    }
    for ((par, ac) in paresEntidad) {
        aristas += AristaGrafo(
            desde = par.first, hasta = par.second, tipo = TipoArista.COMENCION,
            intensidad = minOf(1.0, ac.veces / 3.0),
            evidencia = "La entidad aparece con este activo en " +
                "${ac.veces} expediente(s) de noticias actuales.",
            confianza = "Según el estado de verificación de cada expediente",
            vigencia = "Expedientes cargados ahora",
            actualizadaEn = ahoraMs, expedienteIds = ac.ids.distinct()
        )
    }

    // Estructurales conocidas.
    for ((a, b, explicacion) in RELACIONES_ESTRUCTURALES) {
        aristas += AristaGrafo(
            desde = a, hasta = b, tipo = TipoArista.ESTRUCTURAL,
            intensidad = 0.5, evidencia = explicacion,
            confianza = "Contexto conocido, no medición",
            vigencia = "Relación de fondo; su fuerza real varía por épocas",
            actualizadaEn = ahoraMs
        )
    }
    return aristas
}

fun formatoCoef(v: Double): String =
    (if (v >= 0) "+" else "") + String.format(Locale.US, "%.2f", v)

// ---------- Cadena de contagio (hipótesis, no predicción) ----------

data class EslabonContagio(
    val assetId: String,
    val viaActivo: String,
    val arista: AristaGrafo,
    val hipotesis: String
)

/**
 * Activos conectados con los del expediente por aristas con evidencia.
 * La dirección potencial es solo una hipótesis a contrastar, con su
 * invalidación; nunca una señal de compra o venta.
 */
fun cadenaContagio(
    expediente: Expediente,
    aristas: List<AristaGrafo>,
    simbolos: Map<String, String>
): List<EslabonContagio> {
    val directos = expediente.activos.toSet()
    val mejores = HashMap<String, EslabonContagio>()
    for (arista in aristas) {
        if (arista.tipo == TipoArista.COMENCION &&
            expediente.id in arista.expedienteIds
        ) continue // el propio expediente no es evidencia de contagio
        val (via, destino) = when {
            arista.desde in directos && arista.hasta !in directos &&
                arista.hasta in simbolos -> arista.desde to arista.hasta
            arista.hasta in directos && arista.desde !in directos &&
                arista.desde in simbolos -> arista.hasta to arista.desde
            else -> continue
        }
        val hipotesis = "Si el hecho mueve a ${simbolos[via] ?: via}, " +
            "${simbolos[destino] ?: destino} podría verse afectado por esta " +
            "relación (${arista.tipo.etiqueta.lowercase(Locale.ROOT)}). " +
            "Se invalidaría si ${simbolos[destino] ?: destino} no reacciona " +
            "en las próximas horas o si el expediente se desmiente."
        val eslabon = EslabonContagio(destino, via, arista, hipotesis)
        val previo = mejores[destino]
        if (previo == null || arista.intensidad > previo.arista.intensidad) {
            mejores[destino] = eslabon
        }
    }
    return mejores.values.sortedByDescending { it.arista.intensidad }
}

// ---------- Alerta opcional de ruptura de correlación ----------

fun rupturasCorrelacion(
    correlaciones: List<CorrelacionPar>, umbralCambio: Double
): List<CorrelacionPar> = correlaciones.filter { c ->
    val cambio = c.cambio ?: return@filter false
    abs(cambio) >= umbralCambio
}

// ---------- Hit-testing del grafo (corrección 0.4.1) ----------
// Coordenadas en píxeles del lienzo; el radio táctil se pasa ya convertido
// desde dp (28 dp mínimo) para que el dedo acierte en pantallas densas.

/** Nodo más cercano al toque si está dentro del radio táctil; si no, null. */
fun nodoEnToque(
    posiciones: Map<String, Pair<Float, Float>>,
    toqueX: Float, toqueY: Float, radioPx: Float
): String? {
    var mejor: String? = null
    var mejorDistancia = Float.MAX_VALUE
    for ((id, pos) in posiciones) {
        val d = kotlin.math.hypot(toqueX - pos.first, toqueY - pos.second)
        if (d < mejorDistancia) { mejorDistancia = d; mejor = id }
    }
    return if (mejorDistancia <= radioPx) mejor else null
}

/** Distancia de un punto al segmento a-b (para tocar aristas). */
fun distanciaAlSegmento(
    px: Float, py: Float, ax: Float, ay: Float, bx: Float, by: Float
): Float {
    val dx = bx - ax
    val dy = by - ay
    val longitud2 = dx * dx + dy * dy
    if (longitud2 == 0f) return kotlin.math.hypot(px - ax, py - ay)
    val t = (((px - ax) * dx + (py - ay) * dy) / longitud2).coerceIn(0f, 1f)
    return kotlin.math.hypot(px - (ax + t * dx), py - (ay + t * dy))
}

/** Arista más cercana al toque si está dentro de la tolerancia; si no, null. */
fun aristaEnToque(
    aristas: List<AristaGrafo>,
    posiciones: Map<String, Pair<Float, Float>>,
    toqueX: Float, toqueY: Float, toleranciaPx: Float
): AristaGrafo? {
    var mejor: AristaGrafo? = null
    var mejorDistancia = Float.MAX_VALUE
    for (a in aristas) {
        val desde = posiciones[a.desde] ?: continue
        val hasta = posiciones[a.hasta] ?: continue
        val d = distanciaAlSegmento(
            toqueX, toqueY, desde.first, desde.second, hasta.first, hasta.second
        )
        if (d < mejorDistancia) { mejorDistancia = d; mejor = a }
    }
    return if (mejorDistancia <= toleranciaPx) mejor else null
}
