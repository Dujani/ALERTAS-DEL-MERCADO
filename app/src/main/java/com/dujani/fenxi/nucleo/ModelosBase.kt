// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.nucleo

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
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs

enum class Categoria(val etiqueta: String) {
    CRIPTO("Cripto"), METALES("Metales"), ENERGIA("Energía"),
    INDICES("Índices"), DIVISAS("Divisas"), ACCIONES("Acciones")
}

data class AssetDef(
    val id: String, val simbolo: String, val nombre: String,
    val categoria: Categoria, val fuente: String, val claveFuente: String,
    val decimales: Int = 2, val unidad: String = "USD"
)

val ACTIVOS: List<AssetDef> = listOf(
    AssetDef("btc", "BTC", "Bitcoin", Categoria.CRIPTO, "Kraken", "XXBTZUSD"),
    AssetDef("eth", "ETH", "Ethereum", Categoria.CRIPTO, "Kraken", "XETHZUSD"),
    AssetDef("xrp", "XRP", "XRP", Categoria.CRIPTO, "Kraken", "XXRPZUSD", 4),
    AssetDef("xlm", "XLM", "Stellar", Categoria.CRIPTO, "Kraken", "XXLMZUSD", 4),
    AssetDef("hbar", "HBAR", "Hedera", Categoria.CRIPTO, "Kraken", "HBARUSD", 4),
    AssetDef("sol", "SOL", "Solana", Categoria.CRIPTO, "Kraken", "SOLUSD", 2),
    AssetDef("zec", "ZEC", "Zcash", Categoria.CRIPTO, "Kraken", "ZECUSD", 2),
    AssetDef("oro", "ORO", "Oro (futuro COMEX)", Categoria.METALES, "Yahoo Finance", "GC=F"),
    AssetDef("plata", "PLATA", "Plata (futuro COMEX)", Categoria.METALES, "Yahoo Finance", "SI=F"),
    AssetDef("petroleo", "WTI", "Petróleo WTI (futuro)", Categoria.ENERGIA, "Yahoo Finance", "CL=F"),
    AssetDef("nasdaq", "NASDAQ", "Nasdaq Composite", Categoria.INDICES, "Yahoo Finance", "^IXIC", 2, "pts"),
    AssetDef("sp500", "S&P 500", "S&P 500", Categoria.INDICES, "Yahoo Finance", "^GSPC", 2, "pts"),
    AssetDef("usd", "USD", "Índice dólar (DXY)", Categoria.DIVISAS, "Yahoo Finance", "DX-Y.NYB", 3, "pts"),
    AssetDef("mxn", "USD/MXN", "Dólar / peso mexicano", Categoria.DIVISAS, "Yahoo Finance", "MXN=X", 4, "MXN"),
    // Un activo más del universo, sin preferencia: el mercado completo
    // permite seguir cualquier otro igual que este.
    AssetDef("nvda", "NVDA", "Nvidia", Categoria.ACCIONES, "Yahoo Finance", "NVDA")
)

data class Quote(
    val assetId: String, val precio: Double, val variacion24h: Double,
    val serie: List<Double>, val fuente: String, val actualizadoEn: Long,
    /** Variación de la última hora si la fuente da serie horaria real; null si no. */
    val variacion1h: Double? = null,
    /** Volumen de la última hora completa frente a la media de horas previas; null sin volumen real. */
    val volumenRatio: Double? = null,
    /** Hora del dato en la fuente (puede ser anterior si el mercado está cerrado). */
    val datoEn: Long = actualizadoEn,
    /** Velas OHLC reales recientes para las mini-velas de la lista (0.4.2). */
    val velas: List<Vela> = emptyList()
)

data class NewsItem(
    val titulo: String, val enlace: String, val fuente: String,
    val idioma: String, val categoria: String, val publicadoEn: Long,
    val resumen: String,
    /** Fuente primaria oficial (banco central, regulador…), fase 3. */
    val primaria: Boolean = false,
    /** Primera vez que la app vio este ítem; detecta republicadas. */
    val primeraVistaEn: Long = 0L,
    // Fase 19: traducción automática al español. titulo/resumen son
    // SIEMPRE el original de la fuente (fuente/enlace/fecha intactos);
    // lo traducido vive aparte y la UI decide qué mostrar.
    val tituloTraducido: String = "",
    val resumenTraducido: String = "",
    /** Código ML Kit detectado (es/en/…), "" sin procesar, "und" dudoso. */
    val idiomaDetectado: String = "",
    /** SIN_PROCESAR / ESPANOL / TRADUCIDO / SIN_TRADUCIR. */
    val estadoTraduccion: String = "SIN_PROCESAR",
    /** Motivo visible si quedó sin traducir. */
    val motivoTraduccion: String = "",
    /** Fase 96: empresa oficial que publica y su pais;
     *  vacio si la fuente es un medio, no la empresa. */
    val empresa: String = "",
    val pais: String = ""
) {
    val tituloMostrado: String
        get() = if (estadoTraduccion == "TRADUCIDO" && tituloTraducido.isNotBlank())
            tituloTraducido else titulo
    val resumenMostrado: String
        get() = if (estadoTraduccion == "TRADUCIDO" && resumenTraducido.isNotBlank())
            resumenTraducido else resumen
    val estaTraducido: Boolean get() = estadoTraduccion == "TRADUCIDO"
}

data class ProviderStatus(
    val nombre: String, val ok: Boolean, val latenciaMs: Long,
    val detalle: String, val comprobadoEn: Long, val cobertura: String
)

/** Termómetro transparente: 50 + media de variaciones 24 h x 4, limitado a 0..100. No es predicción. */
fun puntuacionGlobal(variaciones: List<Double>): Int? {
    if (variaciones.isEmpty()) return null
    val media = variaciones.average()
    return (50.0 + media * 4.0).coerceIn(0.0, 100.0).toInt()
}

fun etiquetaPuntuacion(p: Int): String = when {
    p < 35 -> "Mercado en rojo"
    p < 48 -> "Sesgo bajista"
    p <= 52 -> "Neutral"
    p <= 65 -> "Sesgo alcista"
    else -> "Mercado en verde"
}

/** Numero sin convertir (cantidades de monedas, puntos, pares). */
fun formatoNumero(v: Double, decimales: Int): String {
    val nf = NumberFormat.getNumberInstance(Locale("es", "MX"))
    nf.minimumFractionDigits = decimales
    nf.maximumFractionDigits = decimales
    return nf.format(v)
}

/** Cifra monetaria completa (fase 57): signo al inicio,
 *  cantidad convertida en medio y divisa al final, por
 *  ejemplo "$ 1,486.29 USD" o "$ 1,486.29 MXN". */
fun formatoPrecio(v: Double, decimales: Int): String =
    Moneda56.formatoDinero(v, decimales)

/** Precio de activo: convierte solo si su unidad es USD. */
fun formatoPrecioActivo(unidad: String, v: Double, decimales: Int): String =
    if (unidad == "USD") formatoPrecio(v, decimales) else formatoNumero(v, decimales)

fun codigoActivo(unidad: String): String =
    if (unidad == "USD") "" else unidad

fun formatoVariacion(v: Double): String =
    (if (v >= 0) "+" else "") + String.format(Locale.US, "%.2f", v) + " %"

fun antigüedad(desdeMs: Long, ahoraMs: Long): String {
    val seg = ((ahoraMs - desdeMs) / 1000).coerceAtLeast(0)
    return when {
        seg < 60 -> "hace ${seg} s"
        seg < 3600 -> "hace ${seg / 60} min"
        seg < 86400 -> "hace ${seg / 3600} h"
        else -> "hace ${seg / 86400} d"
    }
}

fun normalizarTitulo(t: String): String =
    t.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9áéíóúñ ]"), " ")
        .replace(Regex("\\s+"), " ").trim()

/**
 * Deduplica por enlace exacto y por título idéntico de la misma fuente.
 * El mismo hecho contado por fuentes distintas se conserva: es la base
 * del contraste de la fase 3.
 */
fun deduplicar(noticias: List<NewsItem>): List<NewsItem> {
    val enlaces = HashSet<String>()
    val titulosFuente = HashSet<String>()
    return noticias.filter { n ->
        enlaces.add(n.enlace) &&
            titulosFuente.add(n.fuente + "|" + normalizarTitulo(n.titulo))
    }
}

// ---------- Parsers (probados con respuestas reales guardadas) ----------

fun parseKrakenTicker(json: String, ahoraMs: Long): List<Quote> {
    val raiz = JSONObject(json)
    val errores = raiz.optJSONArray("error")
    if (errores != null && errores.length() > 0) throw IllegalStateException("Kraken: ${errores.optString(0)}")
    val result = raiz.getJSONObject("result")
    return ACTIVOS.filter { it.fuente == "Kraken" }.mapNotNull { def ->
        val nodo = result.optJSONObject(def.claveFuente) ?: return@mapNotNull null
        val precio = nodo.getJSONArray("c").getString(0).toDouble()
        val apertura = nodo.getString("o").toDouble()
        val variacion = if (apertura != 0.0) (precio - apertura) / apertura * 100.0 else 0.0
        Quote(def.id, precio, variacion, emptyList(), "Kraken", ahoraMs)
    }
}

data class SerieOhlc(
    val cierres: List<Double>,
    val variacion1h: Double?,
    val volumenRatio: Double?,
    val ultimaVelaEn: Long
)

fun parseKrakenOhlc(json: String): SerieOhlc {
    val result = JSONObject(json).getJSONObject("result")
    val clave = result.keys().asSequence().firstOrNull { it != "last" }
        ?: return SerieOhlc(emptyList(), null, null, 0L)
    val velas = result.getJSONArray(clave)
    val cierres = ArrayList<Double>()
    val volumenes = ArrayList<Double>()
    var ultimaVelaEn = 0L
    for (i in 0 until velas.length()) {
        val vela = velas.getJSONArray(i)
        cierres.add(vela.getString(4).toDouble())
        volumenes.add(vela.optString(6).toDoubleOrNull() ?: 0.0)
        ultimaVelaEn = vela.optLong(0) * 1000L
    }
    val variacion1h = if (cierres.size >= 2 && cierres[cierres.size - 2] != 0.0) {
        (cierres.last() - cierres[cierres.size - 2]) / abs(cierres[cierres.size - 2]) * 100.0
    } else null
    // Última hora completa = penúltima vela (la última está en curso).
    val volumenRatio = if (volumenes.size >= 8) {
        val ultimaCompleta = volumenes[volumenes.size - 2]
        val previas = volumenes.dropLast(2).takeLast(23).filter { it > 0 }
        if (previas.size >= 5 && previas.average() > 0) {
            ultimaCompleta / previas.average()
        } else null
    } else null
    return SerieOhlc(cierres.takeLast(24), variacion1h, volumenRatio, ultimaVelaEn)
}

fun parseYahooChart(json: String, def: AssetDef, ahoraMs: Long): Quote {
    val chart = JSONObject(json).getJSONObject("chart")
    val resultado = chart.getJSONArray("result").getJSONObject(0)
    val meta = resultado.getJSONObject("meta")
    val precio = meta.getDouble("regularMarketPrice")
    val indicador = resultado.getJSONObject("indicators").getJSONArray("quote").getJSONObject(0)
    val cierresJson = indicador.getJSONArray("close")
    val volumenJson = indicador.optJSONArray("volume")
    val tiemposJson = resultado.optJSONArray("timestamp")
    val puntos = ArrayList<Triple<Long, Double, Double>>() // hora, cierre, volumen
    for (i in 0 until cierresJson.length()) {
        if (cierresJson.isNull(i)) continue
        val hora = if (tiemposJson != null && i < tiemposJson.length()) {
            tiemposJson.optLong(i) * 1000L
        } else 0L
        val volumen = if (volumenJson != null && i < volumenJson.length() &&
            !volumenJson.isNull(i)
        ) volumenJson.optDouble(i, 0.0) else 0.0
        puntos.add(Triple(hora, cierresJson.getDouble(i), volumen))
    }
    val cierres = puntos.map { it.second }
    val previo = when {
        meta.has("chartPreviousClose") && !meta.isNull("chartPreviousClose") ->
            meta.getDouble("chartPreviousClose")
        cierres.size >= 2 -> cierres[cierres.size - 2]
        else -> precio
    }
    val variacion = if (previo != 0.0) (precio - previo) / abs(previo) * 100.0 else 0.0
    val serie = (if (cierres.isNotEmpty() && cierres.last() != precio) {
        cierres + precio
    } else cierres).takeLast(48)

    // Variación 1 h solo si hay puntos horarios reales alrededor de hace una hora.
    val datoEn = meta.optLong("regularMarketTime", 0L) * 1000L
    val referencia = if (datoEn > 0) datoEn else puntos.lastOrNull()?.first ?: 0L
    val variacion1h = if (referencia > 0 && puntos.size >= 2) {
        val objetivo = referencia - 3_600_000L
        val cercano = puntos.filter { it.first in (objetivo - 1_800_000L)..(objetivo + 1_800_000L) }
            .minByOrNull { abs(it.first - objetivo) }
        if (cercano != null && cercano.second != 0.0) {
            (precio - cercano.second) / abs(cercano.second) * 100.0
        } else null
    } else null

    // Volumen: última hora con volumen > 0 frente a la media de las previas.
    // DXY y USD/MXN devuelven volumen 0: queda null y la regla no se ofrece.
    val volumenes = puntos.map { it.third }.filter { it > 0 }
    val volumenRatio = if (volumenes.size >= 6) {
        val previas = volumenes.dropLast(1).takeLast(24)
        if (previas.size >= 5 && previas.average() > 0) {
            volumenes.last() / previas.average()
        } else null
    } else null

    return Quote(
        def.id, precio, variacion, serie, "Yahoo Finance", ahoraMs,
        variacion1h = variacion1h, volumenRatio = volumenRatio,
        datoEn = if (datoEn > 0) datoEn else ahoraMs,
        velas = try { parseYahooVelas(json).takeLast(120) } // Fase 99 catch (_: Exception) {
            emptyList()
        }
    )
}

private fun desescapar(s: String): String = s
    .replace("<![CDATA[", "").replace("]]>", "")
    .replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
    .replace("&quot;", "\"").replace("&#39;", "'").replace("&apos;", "'")
    .replace(Regex("<[^>]+>"), " ")
    .replace(Regex("\\s+"), " ").trim()

private fun campo(item: String, etiqueta: String): String {
    val m = Regex("<$etiqueta[^>]*>(.*?)</$etiqueta>", RegexOption.DOT_MATCHES_ALL).find(item)
    return m?.groupValues?.get(1)?.let { desescapar(it) } ?: ""
}

fun parseFechaRss(texto: String): Long {
    val formatos = listOf(
        "EEE, dd MMM yyyy HH:mm:ss Z", "EEE, dd MMM yyyy HH:mm:ss zzz",
        "yyyy-MM-dd'T'HH:mm:ssZ", "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd", "MMM dd, yyyy", "MMMM dd, yyyy",
        "dd MMM yyyy", "MMM d, yyyy"
    )
    for (f in formatos) {
        try {
            val sdf = SimpleDateFormat(f, Locale.ENGLISH)
            return sdf.parse(texto.trim())?.time ?: continue
        } catch (_: Exception) { /* siguiente formato */ }
    }
    return 0L
}

fun parseRss(
    xml: String, fuente: String, idioma: String, categoria: String,
    primaria: Boolean = false, empresa: String = "",
    pais: String = ""
): List<NewsItem> {
    val items = Regex("<item>(.*?)</item>", RegexOption.DOT_MATCHES_ALL).findAll(xml)
    val rss = items.mapNotNull { m ->
        val cuerpo = m.groupValues[1]
        val titulo = campo(cuerpo, "title")
        val enlace = campo(cuerpo, "link")
        if (titulo.isEmpty() || enlace.isEmpty()) return@mapNotNull null
        NewsItem(
            titulo = titulo, enlace = enlace, fuente = fuente, idioma = idioma,
            categoria = categoria,
            publicadoEn = parseFechaRss(campo(cuerpo, "pubDate")),
            resumen = campo(cuerpo, "description").take(280),
            primaria = primaria, empresa = empresa, pais = pais
        )
    }.toList()
    if (rss.isNotEmpty()) return rss
    // Fase 96: Atom oficial (Apple Newsroom): <entry> con
    // <link href="...">, <updated>/<published> y <summary>.
    val entradas = Regex("<entry>(.*?)</entry>",
        RegexOption.DOT_MATCHES_ALL).findAll(xml)
    return entradas.mapNotNull { m ->
        val cuerpo = m.groupValues[1]
        val titulo = campo(cuerpo, "title")
        val enlace = Regex("<link[^>]*href=\"([^\"]+)\"")
            .find(cuerpo)?.groupValues?.get(1)?.let { desescapar(it) }
            ?: campo(cuerpo, "link")
        if (titulo.isEmpty() || enlace.isEmpty())
            return@mapNotNull null
        val fecha = campo(cuerpo, "published")
            .ifBlank { campo(cuerpo, "updated") }
        NewsItem(
            titulo = titulo, enlace = enlace, fuente = fuente,
            idioma = idioma, categoria = categoria,
            publicadoEn = parseFechaRss(fecha),
            resumen = campo(cuerpo, "summary")
                .ifBlank { campo(cuerpo, "content") }.take(280),
            primaria = primaria, empresa = empresa, pais = pais
        )
    }.toList()
}

/**
 * Fase 96: sala de prensa oficial sin RSS (Anthropic,
 * JPMorganChase): se lee la pagina oficial de noticias y
 * se extraen solo enlaces de noticia con su titular y, si
 * la pagina la muestra junto al enlace, su fecha. Sin
 * titular real no se inventa nada; sin fecha queda SIN
 * HORA, no una fecha supuesta.
 */
fun parseOficialHtml96(
    html: String, base: String, rutaNoticia: String,
    fuente: String, empresa: String, pais: String,
    categoria: String
): List<NewsItem> {
    val patron = Regex(
        "<a[^>]+href=\"((?:https?://[^\"]*)?" +
            Regex.escape(rutaNoticia) + "[^\"#?]*)\"[^>]*>(.*?)</a>",
        RegexOption.DOT_MATCHES_ALL)
    val vistos = LinkedHashSet<String>()
    val salida = ArrayList<NewsItem>()
    for (m in patron.findAll(html)) {
        var enlace = desescapar(m.groupValues[1])
        if (enlace.startsWith("/")) enlace = base + enlace
        val titulo = desescapar(m.groupValues[2])
            .replace(Regex("^(Announcements|News|Research|Policy|" +
                "Press Release|Company)\\s+"), "")
            .replace(Regex("\\s+(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|" +
                "Sep|Oct|Nov|Dec)[a-z]* \\d{1,2}, \\d{4}.*$"), "")
            .trim()
        if (titulo.length < 15 || !vistos.add(enlace)) continue
        val alrededor = html.substring(
            maxOf(0, m.range.first - 600),
            minOf(html.length, m.range.last + 600))
        val fechaTexto = Regex(
            "(January|February|March|April|May|June|July|August|" +
                "September|October|November|December|Jan|Feb|Mar|" +
                "Apr|Jun|Jul|Aug|Sep|Sept|Oct|Nov|Dec)\\.? " +
                "\\d{1,2}, \\d{4}").find(alrededor)?.value ?: ""
        salida.add(NewsItem(
            titulo = titulo, enlace = enlace, fuente = fuente,
            idioma = "EN", categoria = categoria,
            publicadoEn = parseFechaRss(
                fechaTexto.replace("Sept", "Sep")),
            resumen = "", primaria = true,
            empresa = empresa, pais = pais))
        if (salida.size >= 20) break
    }
    return salida
}

/**
 * Fase 96: sala de prensa oficial de Netflix
 * (about.netflix.com, su API publica de articulos): solo
 * titulo, slug y fecha reales del JSON oficial.
 */
fun parseNetflixOficial96(json: String): List<NewsItem> {
    val vistos = LinkedHashSet<String>()
    val salida = ArrayList<NewsItem>()
    val patron = Regex(
        "\"title\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"" +
            "[^{}]{0,400}?\"slug\"\\s*:\\s*\"([^\"]+)\"")
    for (m in patron.findAll(json)) {
        val titulo = desescapar(m.groupValues[1]
            .replace("\\u0026", "&").replace("\\\\\"", "\""))
        val slug = m.groupValues[2]
        val enlace = "https://about.netflix.com/en/news/" + slug
        if (titulo.length < 10 || !vistos.add(enlace)) continue
        val alrededor = json.substring(m.range.first,
            minOf(json.length, m.range.last + 600))
        val fechaTexto = Regex(
            "\"(?:date|publishedDate|publishDate|createdAt)\"" +
                "\\s*:\\s*\"([^\"]+)\"")
            .find(alrededor)?.groupValues?.get(1) ?: ""
        salida.add(NewsItem(
            titulo = titulo, enlace = enlace,
            fuente = "Netflix oficial", idioma = "EN",
            categoria = "Oficial empresas",
            publicadoEn = parseFechaRss(fechaTexto.take(25)),
            resumen = "", primaria = true,
            empresa = "Netflix", pais = "Estados Unidos"))
        if (salida.size >= 20) break
    }
    return salida
}

// ---------- Gráfico de detalle (corrección 0.4.1) ----------

/** Punto con hora real para el gráfico grande del detalle de activo. */
data class PuntoGrafico(val tiempoEn: Long, val precio: Double)

/** OHLC de Kraken con hora de cada vela (cierre), ordenado y sin duplicados. */
fun parseKrakenOhlcPuntos(json: String): List<PuntoGrafico> {
    val result = JSONObject(json).getJSONObject("result")
    val clave = result.keys().asSequence().firstOrNull { it != "last" }
        ?: return emptyList()
    val velas = result.getJSONArray(clave)
    val porHora = LinkedHashMap<Long, Double>()
    for (i in 0 until velas.length()) {
        val vela = velas.getJSONArray(i)
        val cierre = vela.optString(4).toDoubleOrNull() ?: continue
        if (cierre <= 0) continue
        porHora[vela.optLong(0) * 1000L] = cierre
    }
    return porHora.entries.sortedBy { it.key }.map { PuntoGrafico(it.key, it.value) }
}

/** Chart de Yahoo con hora de cada punto; descarta nulos y precios <= 0. */
fun parseYahooPuntos(json: String): List<PuntoGrafico> {
    val resultado = JSONObject(json).getJSONObject("chart")
        .getJSONArray("result").getJSONObject(0)
    val tiempos = resultado.optJSONArray("timestamp") ?: return emptyList()
    val cierres = resultado.getJSONObject("indicators")
        .getJSONArray("quote").getJSONObject(0).getJSONArray("close")
    val porHora = LinkedHashMap<Long, Double>()
    for (i in 0 until minOf(tiempos.length(), cierres.length())) {
        if (cierres.isNull(i)) continue
        val cierre = cierres.optDouble(i, 0.0)
        if (cierre <= 0) continue
        porHora[tiempos.optLong(i) * 1000L] = cierre
    }
    return porHora.entries.sortedBy { it.key }.map { PuntoGrafico(it.key, it.value) }
}

/**
 * Reduce una serie a como mucho [maxPuntos] conservando primero, último
 * y extremos por tramo, para que el gráfico no se deforme ni pese.
 */
fun reducirPuntos(puntos: List<PuntoGrafico>, maxPuntos: Int = 240): List<PuntoGrafico> {
    if (puntos.size <= maxPuntos || maxPuntos < 4) return puntos
    val salida = ArrayList<PuntoGrafico>()
    val tramo = puntos.size.toDouble() / (maxPuntos / 2)
    var i = 0
    while (i < puntos.size) {
        val fin = minOf(puntos.size, i + tramo.toInt().coerceAtLeast(1))
        val bloque = puntos.subList(i, fin)
        val min = bloque.minByOrNull { it.precio }
        val max = bloque.maxByOrNull { it.precio }
        listOfNotNull(min, max).sortedBy { it.tiempoEn }
            .forEach { if (salida.lastOrNull()?.tiempoEn != it.tiempoEn) salida.add(it) }
        i = fin
    }
    if (salida.firstOrNull()?.tiempoEn != puntos.first().tiempoEn) salida.add(0, puntos.first())
    if (salida.lastOrNull()?.tiempoEn != puntos.last().tiempoEn) salida.add(puntos.last())
    return salida
}

/** Variación % entre el primer y el último punto; null si no hay serie. */
fun variacionSerie(puntos: List<PuntoGrafico>): Double? {
    if (puntos.size < 2) return null
    val primero = puntos.first().precio
    if (primero == 0.0) return null
    return (puntos.last().precio - primero) / abs(primero) * 100.0
}
