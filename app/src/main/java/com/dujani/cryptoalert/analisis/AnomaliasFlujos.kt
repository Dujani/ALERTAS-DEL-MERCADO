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
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.sqrt

// ---------- Fase 5: anomalías, flujos/liquidez y calendario macro ----------
// Todo se calcula de datos reales ya descargados o de fuentes gratuitas
// verificadas en vivo el 2026-12-17 (docs/FUENTES.md). Lo que no tiene
// fuente fiable se declara no disponible; nunca se inventa una cifra.

// ----- Anomalías -----

data class Anomalia(
    val assetId: String,
    val simbolo: String,
    val nombre: String,
    val precio: Double,
    val variacion24h: Double,
    /** Puntuación Z del rendimiento diario frente a su historia. */
    val zRendimiento: Double?,
    /** Volumen reciente frente a su media (1 = normal); null sin volumen real. */
    val volumenRatio: Double?,
    /** Volatilidad realizada reciente frente a la larga, en % (0 = igual). */
    val volatilidadDeltaPct: Double?,
    /** Rango del último día frente al rango típico, en %; null sin velas. */
    val rangoDeltaPct: Double?,
    /** Salto entre cierres consecutivos mayor que el umbral (hueco). */
    val huecoPct: Double?,
    val sinNoticia: Boolean,
    val muestras: Int,
    val fuente: String,
    val datoEn: Long,
    val explicacion: String,
    val velas: List<Vela> = emptyList()
) {
    val zAbs: Double get() = abs(zRendimiento ?: 0.0)
}

fun mediaDesviacion(valores: List<Double>): Pair<Double, Double>? {
    if (valores.size < 5) return null
    val media = valores.average()
    val varianza = valores.sumOf { (it - media) * (it - media) } / valores.size
    val desv = sqrt(varianza)
    if (desv <= 0.0 || desv.isNaN()) return null
    return media to desv
}

/** Puntuación Z del último valor frente a los anteriores. */
fun puntuacionZ(historial: List<Double>, actual: Double): Double? {
    val (media, desv) = mediaDesviacion(historial) ?: return null
    return (actual - media) / desv
}

fun rendimientosDiarios(cierres: List<Double>): List<Double> =
    cierres.zipWithNext { a, b ->
        if (a > 0 && b > 0) ln(b / a) * 100.0 else Double.NaN
    }.filter { !it.isNaN() }

/** Volatilidad realizada (desviación de rendimientos) de una ventana. */
fun volatilidadRealizada(rendimientos: List<Double>): Double? {
    if (rendimientos.size < 5) return null
    val media = rendimientos.average()
    return sqrt(rendimientos.sumOf { (it - media) * (it - media) } / rendimientos.size)
}

/**
 * Anomalías de los activos seguidos desde sus series diarias reales.
 * Sin serie suficiente no hay puntuación Z: se dice, no se inventa.
 */
fun calcularAnomalias(
    series: List<SerieActivo>,
    quotes: Map<String, Quote>,
    expedientes: List<Expediente>,
    umbralZ: Double,
    ahoraMs: Long,
    definiciones: List<AssetDef> = ACTIVOS
): List<Anomalia> {
    val defs = definiciones.associateBy { it.id }
    val salida = ArrayList<Anomalia>()
    for (serie in series) {
        val def = defs[serie.assetId] ?: continue
        val quote = quotes[serie.assetId]
        val cierres = serie.puntos.sortedBy { it.diaEn }.map { it.cierre }
        if (cierres.size < 20) continue
        val rend = rendimientosDiarios(cierres)
        if (rend.size < 15) continue
        val actual = rend.last()
        val historial = rend.dropLast(1).takeLast(60)
        val z = puntuacionZ(historial, actual)
        val volReciente = volatilidadRealizada(rend.takeLast(14))
        val volLarga = volatilidadRealizada(rend.takeLast(90).dropLast(14))
        val volDelta = if (volReciente != null && volLarga != null && volLarga > 0) {
            (volReciente / volLarga - 1.0) * 100.0
        } else null
        // Rango inusual desde las velas reales guardadas, si las hay.
        val velas = quote?.velas ?: emptyList()
        val rangoDelta = if (velas.size >= 10) {
            val rangos = velas.map {
                if (it.cierre > 0) (it.maximo - it.minimo) / it.cierre * 100.0 else 0.0
            }
            val tipico = rangos.dropLast(1).average()
            if (tipico > 0) (rangos.last() / tipico - 1.0) * 100.0 else null
        } else null
        // Hueco: salto entre el cierre anterior y el actual muy superior
        // al movimiento diario típico de la propia serie.
        val hueco = if (z != null && abs(actual) >= 3.0 && abs(z) >= 2.0) actual else null
        val sinNoticia = expedientes.none { exp ->
            serie.assetId in exp.activos &&
                ahoraMs - exp.ultimaPublicacionEn < 48 * 3_600_000L
        }
        // El umbral editable manda sobre todos los criterios: con un
        // umbral imposible no aparece nada.
        val esAnomalia = (z != null && abs(z) >= umbralZ) ||
            (volDelta != null && volDelta >= 80.0 * (umbralZ / 2.5) &&
                z != null && abs(z) >= umbralZ * 0.6)
        if (!esAnomalia) continue
        val partes = ArrayList<String>()
        if (z != null) partes += "rendimiento diario ${formatoVariacion(actual)} " +
            "con Z ${String.format(java.util.Locale.US, "%+.2f", z)} frente a " +
            "${historial.size} días"
        if (volDelta != null) partes += "volatilidad 14 días " +
            "${formatoVariacion(volDelta)} frente a la de 90 días"
        if (quote?.volumenRatio != null) partes += "volumen reciente " +
            "${String.format(java.util.Locale.US, "%.2f", quote.volumenRatio)}× su media"
        if (hueco != null) partes += "hueco de ${formatoVariacion(hueco)} entre cierres"
        if (sinNoticia) partes += "sin noticia localizada en los expedientes " +
            "de las últimas 48 h (no afirma que no exista causa)"
        salida += Anomalia(
            assetId = serie.assetId,
            simbolo = def.simbolo,
            nombre = def.nombre,
            precio = quote?.precio ?: cierres.last(),
            variacion24h = quote?.variacion24h ?: actual,
            zRendimiento = z,
            volumenRatio = quote?.volumenRatio,
            volatilidadDeltaPct = volDelta,
            rangoDeltaPct = rangoDelta,
            huecoPct = hueco,
            sinNoticia = sinNoticia,
            muestras = historial.size,
            fuente = serie.fuente,
            datoEn = quote?.actualizadoEn ?: serie.descargadaEn,
            explicacion = partes.joinToString("; ") + ".",
            velas = velas
        )
    }
    return salida.sortedByDescending { it.zAbs }
}

/**
 * Anomalías del universo completo por lotes: Z transversal de la
 * variación 24 h dentro del lote descargado (todo el mercado, sin
 * preferencia; el lote se declara en la explicación).
 */
fun anomaliasUniverso(
    items: List<ItemCatalogo>,
    umbralZ: Double,
    ahoraMs: Long
): List<Anomalia> {
    val conDato = items.filter { it.variacion24h != null && it.precio != null }
    if (conDato.size < 20) return emptyList()
    val variaciones = conDato.map { it.variacion24h!! }
    val (media, desv) = mediaDesviacion(variaciones) ?: return emptyList()
    val volumenes = conDato.mapNotNull { it.volumen24h }.sorted()
    val medianaVol = if (volumenes.isEmpty()) null
        else volumenes[volumenes.size / 2]
    return conDato.mapNotNull { item ->
        val z = (item.variacion24h!! - media) / desv
        if (abs(z) < umbralZ) return@mapNotNull null
        val volRatio = if (medianaVol != null && medianaVol > 0 &&
            item.volumen24h != null
        ) item.volumen24h / medianaVol else null
        Anomalia(
            assetId = item.id,
            simbolo = item.simbolo,
            nombre = item.nombre,
            precio = item.precio!!,
            variacion24h = item.variacion24h,
            zRendimiento = z,
            volumenRatio = volRatio,
            volatilidadDeltaPct = null,
            rangoDeltaPct = null,
            huecoPct = null,
            sinNoticia = false,
            muestras = conDato.size,
            fuente = item.fuente,
            datoEn = ahoraMs,
            explicacion = "Variación 24 h ${formatoVariacion(item.variacion24h)} " +
                "con Z transversal ${String.format(java.util.Locale.US, "%+.2f", z)} " +
                "dentro del lote de ${conDato.size} activos descargado de " +
                "${item.fuente}. Es comparación dentro del lote, no historia propia."
        )
    }.sortedByDescending { it.zAbs }
}

// ----- Flujos y liquidez -----

data class ProfundidadLibro(
    val par: String,
    val mejorCompra: Double,
    val mejorVenta: Double,
    val spreadPct: Double,
    /** Liquidez en USD a ±1 %, ±2 % y ±5 % del precio medio. */
    val compras1Pct: Double, val ventas1Pct: Double,
    val compras2Pct: Double, val ventas2Pct: Double,
    val compras5Pct: Double, val ventas5Pct: Double,
    val niveles: Int
) {
    val liquidezTotal: Double get() = compras2Pct + ventas2Pct
    val desequilibrio: Double
        get() = if (ventas2Pct > 0) compras2Pct / ventas2Pct else 0.0
}

fun parseKrakenProfundidad(json: String, par: String): ProfundidadLibro? {
    val result = JSONObject(json).optJSONObject("result") ?: return null
    val clave = result.keys().asSequence().firstOrNull() ?: return null
    val libro = result.optJSONObject(clave) ?: return null
    fun niveles(nombre: String): List<Pair<Double, Double>> {
        val arr = libro.optJSONArray(nombre) ?: return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val n = arr.optJSONArray(i) ?: return@mapNotNull null
            val precio = n.optString(0).toDoubleOrNull() ?: return@mapNotNull null
            val volumen = n.optString(1).toDoubleOrNull() ?: return@mapNotNull null
            precio to volumen
        }
    }
    val bids = niveles("bids")
    val asks = niveles("asks")
    if (bids.isEmpty() || asks.isEmpty()) return null
    val mejorCompra = bids.maxOf { it.first }
    val mejorVenta = asks.minOf { it.first }
    val medio = (mejorCompra + mejorVenta) / 2.0
    if (medio <= 0) return null
    fun suma(niveles: List<Pair<Double, Double>>, pct: Double, esCompra: Boolean): Double =
        niveles.filter {
            if (esCompra) it.first >= medio * (1 - pct / 100.0)
            else it.first <= medio * (1 + pct / 100.0)
        }.sumOf { it.first * it.second }
    return ProfundidadLibro(
        par = par,
        mejorCompra = mejorCompra,
        mejorVenta = mejorVenta,
        spreadPct = (mejorVenta - mejorCompra) / medio * 100.0,
        compras1Pct = suma(bids, 1.0, true), ventas1Pct = suma(asks, 1.0, false),
        compras2Pct = suma(bids, 2.0, true), ventas2Pct = suma(asks, 2.0, false),
        compras5Pct = suma(bids, 5.0, true), ventas5Pct = suma(asks, 5.0, false),
        niveles = bids.size + asks.size
    )
}

data class Stablecoins(
    val totalUsd: Double,
    val cambioDiaUsd: Double,
    val cambioSemanaUsd: Double,
    val cambioMesUsd: Double,
    val principales: List<Pair<String, Double>>
)

fun parseDefiLlamaStablecoins(json: String): Stablecoins? {
    val activos = JSONObject(json).optJSONArray("peggedAssets") ?: return null
    var total = 0.0; var prevDia = 0.0; var prevSemana = 0.0; var prevMes = 0.0
    val porSimbolo = ArrayList<Pair<String, Double>>()
    for (i in 0 until activos.length()) {
        val a = activos.optJSONObject(i) ?: continue
        if (a.optString("pegType") != "peggedUSD") continue
        fun valor(clave: String): Double =
            a.optJSONObject(clave)?.optDouble("peggedUSD", 0.0) ?: 0.0
        val actual = valor("circulating")
        if (actual <= 0) continue
        total += actual
        prevDia += valor("circulatingPrevDay")
        prevSemana += valor("circulatingPrevWeek")
        prevMes += valor("circulatingPrevMonth")
        porSimbolo += a.optString("symbol") to actual
    }
    if (total <= 0) return null
    return Stablecoins(
        totalUsd = total,
        cambioDiaUsd = total - prevDia,
        cambioSemanaUsd = total - prevSemana,
        cambioMesUsd = total - prevMes,
        principales = porSimbolo.sortedByDescending { it.second }.take(5)
    )
}

data class InteresAbierto(
    val simbolo: String,
    val interesAbiertoMonedas: Double,
    val interesAbiertoUsd: Double,
    val fundingRate: Double?,
    val volumen24hUsd: Double?
)

fun parseKrakenFuturos(json: String): List<InteresAbierto> {
    val tickers = JSONObject(json).optJSONArray("tickers") ?: return emptyList()
    val salida = ArrayList<InteresAbierto>()
    for (i in 0 until tickers.length()) {
        val t = tickers.optJSONObject(i) ?: continue
        val simbolo = t.optString("symbol")
        // Solo perpetuos PF_*USD para no mezclar vencimientos.
        if (!simbolo.startsWith("PF_") || !simbolo.endsWith("USD")) continue
        val oi = t.optDouble("openInterest", Double.NaN)
        val marca = t.optDouble("markPrice", Double.NaN)
        if (oi.isNaN() || marca.isNaN() || oi <= 0 || marca <= 0) continue
        salida += InteresAbierto(
            simbolo = simbolo.removePrefix("PF_").removeSuffix("USD"),
            interesAbiertoMonedas = oi,
            interesAbiertoUsd = oi * marca,
            fundingRate = t.optDouble("fundingRate", Double.NaN)
                .takeIf { !it.isNaN() },
            volumen24hUsd = t.optDouble("volumeQuote", Double.NaN)
                .takeIf { !it.isNaN() && it > 0 }
        )
    }
    return salida.sortedByDescending { it.interesAbiertoUsd }
}

// ----- Calendario macro -----

enum class ImpactoMacro(val etiqueta: String) {
    ALTO("ALTO"), MEDIO("MEDIO"), BAJO("BAJO")
}

data class EventoMacro(
    val id: String,
    val organismo: String,
    val titulo: String,
    val detalle: String,
    val instanteEn: Long,
    val zonaOrigen: String,
    val impacto: ImpactoMacro,
    val enlace: String,
    val fuente: String,
    /** Expectativa y dato anterior solo si la fuente los publica. */
    val expectativa: String? = null,
    val anterior: String? = null,
    val tituloTraducido: String = "", val detalleTraducido: String = "",
    val idiomaDetectado: String = ""
)

private val MESES_EN = mapOf(
    "January" to 1, "February" to 2, "March" to 3, "April" to 4,
    "May" to 5, "June" to 6, "July" to 7, "August" to 8,
    "September" to 9, "October" to 10, "November" to 11, "December" to 12
)

private fun instanteEnZona(
    fecha: LocalDate, hora: LocalTime, zona: String
): Long = LocalDateTime.of(fecha, hora).atZone(ZoneId.of(zona))
    .toInstant().toEpochMilli()

/**
 * Calendario oficial del FOMC (federalreserve.gov). La decisión se
 * anuncia el segundo día a las 14:00 hora del Este, como publica la
 * propia Fed; la página solo da mes y días de reunión.
 */
fun parseCalendarioFomc(html: String): List<EventoMacro> {
    val salida = ArrayList<EventoMacro>()
    val patronAnio = Regex("""(\d{4}) FOMC Meetings""")
    val patronReunion = Regex(
        """fomc-meeting__month[^>]*><strong>([A-Za-z/]+)</strong>.*?""" +
            """fomc-meeting__date[^>]*>([^<]+)</div>""",
        RegexOption.DOT_MATCHES_ALL
    )
    // Recorrer por años: cada bloque "AAAA FOMC Meetings" hasta el siguiente.
    val bloques = patronAnio.findAll(html).toList()
    for ((indice, bloque) in bloques.withIndex()) {
        val anio = bloque.groupValues[1].toIntOrNull() ?: continue
        val desde = bloque.range.first
        val hasta = bloques.getOrNull(indice + 1)?.range?.first ?: html.length
        val trozo = html.substring(desde, hasta)
        for (m in patronReunion.findAll(trozo)) {
            val mesTexto = m.groupValues[1].substringBefore("/")
            val mes = MESES_EN[mesTexto] ?: continue
            val dias = m.groupValues[2].trim().removeSuffix("*")
            if (dias.contains("notation")) continue
            val diaDecision = dias.substringAfterLast("-").trim()
                .filter { it.isDigit() }.toIntOrNull() ?: continue
            val mesDecision = if (m.groupValues[1].contains("/") &&
                diaDecision < 10
            ) mes % 12 + 1 else mes
            val anioDecision = if (mesDecision < mes) anio + 1 else anio
            val fecha = try {
                LocalDate.of(anioDecision, mesDecision, diaDecision)
            } catch (_: Exception) { continue }
            salida += EventoMacro(
                id = "fed-fomc-$fecha",
                organismo = "FED",
                titulo = "FOMC · Decisión de tasas",
                detalle = "Reserva Federal de EE. UU. · decisión el segundo " +
                    "día de reunión, 14:00 hora del Este",
                instanteEn = instanteEnZona(
                    fecha, LocalTime.of(14, 0), "America/New_York"
                ),
                zonaOrigen = "America/New_York",
                impacto = ImpactoMacro.ALTO,
                enlace = "https://www.federalreserve.gov/monetarypolicy/fomccalendars.htm",
                fuente = "Reserva Federal (calendario oficial del FOMC)"
            )
        }
    }
    return salida.distinctBy { it.id }.sortedBy { it.instanteEn }
}

/**
 * Calendario oficial del BCE: reuniones de política monetaria, decisión
 * el día 2 con rueda de prensa (14:15 hora de Fráncfort, como publica
 * el BCE). La página da fecha dd/MM/aaaa y descripción.
 */
fun parseCalendarioBce(html: String): List<EventoMacro> {
    val salida = ArrayList<EventoMacro>()
    val patron = Regex(
        """(\d{2})/(\d{2})/(\d{4})\s*</[^>]+>\s*<[^>]+>\s*""" +
            """(Governing Council of the ECB: monetary policy meeting[^<]*)""",
        RegexOption.IGNORE_CASE
    )
    for (m in patron.findAll(html)) {
        val descripcion = m.groupValues[4]
        if (!descripcion.contains("Day 2", ignoreCase = true)) continue
        val fecha = try {
            LocalDate.of(
                m.groupValues[3].toInt(), m.groupValues[2].toInt(),
                m.groupValues[1].toInt()
            )
        } catch (_: Exception) { continue }
        salida += EventoMacro(
            id = "bce-$fecha",
            organismo = "BCE",
            titulo = "Decisión de tipos de interés",
            detalle = "Banco Central Europeo · rueda de prensa 14:15 " +
                "hora de Fráncfort",
            instanteEn = instanteEnZona(
                fecha, LocalTime.of(14, 15), "Europe/Berlin"
            ),
            zonaOrigen = "Europe/Berlin",
            impacto = ImpactoMacro.ALTO,
            enlace = "https://www.ecb.europa.eu/press/calendars/mgcgc/html/index.en.html",
            fuente = "Banco Central Europeo (calendario oficial)"
        )
    }
    return salida.distinctBy { it.id }.sortedBy { it.instanteEn }
}

/**
 * Calendario oficial de la BEA (PIB, ingreso/gasto personal y PCE).
 * La página lista mes, día, hora del Este y título por año.
 */
fun parseCalendarioBea(html: String): List<EventoMacro> {
    val texto = html.replace(Regex("<[^>]+>"), "\n")
        .lines().map { it.trim() }.filter { it.isNotEmpty() }
    val salida = ArrayList<EventoMacro>()
    var anio = LocalDate.now().year
    val patronFecha = Regex("""^([A-Za-z]+) (\d{1,2})$""")
    val patronHora = Regex("""^(\d{1,2}):(\d{2}) (AM|PM)$""")
    var i = 0
    while (i < texto.size) {
        val linea = texto[i]
        Regex("""^(20\d{2}) Schedule$""").find(linea)?.let {
            anio = it.groupValues[1].toInt()
        }
        Regex("""^Year (20\d{2})$""").find(linea)?.let {
            anio = it.groupValues[1].toInt()
        }
        val fechaM = patronFecha.find(linea)
        if (fechaM != null && MESES_EN.containsKey(fechaM.groupValues[1])) {
            val horaM = texto.getOrNull(i + 1)?.let { patronHora.find(it) }
            // La BEA parte el tipo en líneas («N» / «ews»): el título es
            // la primera línea cercana que nombra la publicación.
            val titulo = (i + 2..i + 5).firstNotNullOfOrNull { j ->
                texto.getOrNull(j)?.takeIf {
                    it.contains("GDP") || it.contains("Personal Income")
                }
            }
            if (horaM != null && titulo != null &&
                (titulo.contains("GDP") || titulo.contains("Personal Income"))
            ) {
                var hora = horaM.groupValues[1].toInt() % 12
                if (horaM.groupValues[3] == "PM") hora += 12
                val fecha = try {
                    LocalDate.of(
                        anio, MESES_EN.getValue(fechaM.groupValues[1]),
                        fechaM.groupValues[2].toInt()
                    )
                } catch (_: Exception) { null }
                if (fecha != null) {
                    salida += EventoMacro(
                        id = "bea-$fecha-${titulo.hashCode()}",
                        organismo = "BEA",
                        titulo = if (titulo.contains("GDP")) {
                            "PIB de EE. UU. (BEA)"
                        } else {
                            "Ingreso y gasto personal · PCE (BEA)"
                        },
                        detalle = titulo,
                        instanteEn = instanteEnZona(
                            fecha,
                            LocalTime.of(hora, horaM.groupValues[2].toInt()),
                            "America/New_York"
                        ),
                        zonaOrigen = "America/New_York",
                        impacto = ImpactoMacro.ALTO,
                        enlace = "https://www.bea.gov/news/schedule",
                        fuente = "BEA (calendario oficial de publicaciones)"
                    )
                }
            }
        }
        i++
    }
    return salida.distinctBy { it.id }.sortedBy { it.instanteEn }
}

/** Cuenta atrás legible: «02d : 14h : 37m» o «en 3 h 12 min». */
fun cuentaAtras(instanteEn: Long, ahoraMs: Long): String {
    val resto = instanteEn - ahoraMs
    if (resto <= 0) return "ya ocurrió · " + antigüedad(instanteEn, ahoraMs)
    val seg = resto / 1000
    val dias = seg / 86_400
    val horas = (seg % 86_400) / 3600
    val min = (seg % 3600) / 60
    return when {
        dias > 0 -> "%02dd : %02dh : %02dm".format(dias, horas, min)
        horas > 0 -> "en ${horas} h ${min} min"
        else -> "en ${min} min"
    }
}

/** Eventos dentro de la ventana de recordatorio aún no avisados. */
fun eventosParaRecordar(
    eventos: List<EventoMacro>,
    ahoraMs: Long,
    ventanaHoras: Int,
    yaAvisados: Set<String>
): List<EventoMacro> = eventos.filter {
    it.id !in yaAvisados &&
        it.instanteEn > ahoraMs &&
        it.instanteEn - ahoraMs <= ventanaHoras * 3_600_000L
}.sortedBy { it.instanteEn }

/** Serialización simple de flujos para la caché Room (pintado instantáneo). */
fun codificarFlujos(r: Red.ResultadoFlujos): String {
    val p = r.profundidad
    val s = r.stablecoins
    val lineas = ArrayList<String>()
    if (p != null) {
        lineas += listOf(
            "P", p.par, p.mejorCompra, p.mejorVenta, p.spreadPct,
            p.compras1Pct, p.ventas1Pct, p.compras2Pct, p.ventas2Pct,
            p.compras5Pct, p.ventas5Pct, p.niveles
        ).joinToString("|")
    }
    if (s != null) {
        lineas += listOf(
            "S", s.totalUsd, s.cambioDiaUsd, s.cambioSemanaUsd, s.cambioMesUsd
        ).joinToString("|")
        lineas += "T|" + s.principales.joinToString(",") {
            "${it.first}:${it.second}"
        }
    }
    r.interesAbierto.take(12).forEach { oi ->
        lineas += listOf(
            "O", oi.simbolo, oi.interesAbiertoMonedas, oi.interesAbiertoUsd,
            oi.fundingRate ?: "", oi.volumen24hUsd ?: ""
        ).joinToString("|")
    }
    return lineas.joinToString("\n")
}

fun decodificarFlujos(texto: String, obtenidoEn: Long): Red.ResultadoFlujos? {
    var profundidad: ProfundidadLibro? = null
    var stable: Stablecoins? = null
    var principales: List<Pair<String, Double>> = emptyList()
    val oi = ArrayList<InteresAbierto>()
    for (linea in texto.lines()) {
        val p = linea.split("|")
        when (p.firstOrNull()) {
            "P" -> if (p.size >= 12) {
                val n = p.drop(2).map { it.toDoubleOrNull() ?: 0.0 }
                profundidad = ProfundidadLibro(
                    p[1], n[0], n[1], n[2], n[3], n[4], n[5], n[6],
                    n[7], n[8], n[9].toInt()
                )
            }
            "S" -> if (p.size >= 5) {
                val n = p.drop(1).map { it.toDoubleOrNull() ?: 0.0 }
                stable = Stablecoins(n[0], n[1], n[2], n[3], emptyList())
            }
            "T" -> principales = p.getOrNull(1)?.split(",")
                ?.mapNotNull { trozo ->
                    val partes = trozo.split(":")
                    val valor = partes.getOrNull(1)?.toDoubleOrNull()
                    if (partes.size == 2 && valor != null) {
                        partes[0] to valor
                    } else null
                } ?: emptyList()
            "O" -> if (p.size >= 6) {
                oi += InteresAbierto(
                    p[1],
                    p[2].toDoubleOrNull() ?: 0.0,
                    p[3].toDoubleOrNull() ?: 0.0,
                    p[4].toDoubleOrNull(),
                    p[5].toDoubleOrNull()
                )
            }
        }
    }
    if (profundidad == null && stable == null) return null
    return Red.ResultadoFlujos(
        profundidad = profundidad,
        stablecoins = stable?.copy(principales = principales),
        interesAbierto = oi,
        estados = emptyList(),
        obtenidoEn = obtenidoEn
    )
}
