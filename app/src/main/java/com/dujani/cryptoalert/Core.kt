package com.dujani.cryptoalert

import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs

enum class Categoria(val etiqueta: String) {
    CRIPTO("Cripto"), METALES("Metales"), ENERGIA("Energía"),
    INDICES("Índices"), DIVISAS("Divisas")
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
    AssetDef("oro", "ORO", "Oro (futuro COMEX)", Categoria.METALES, "Yahoo Finance", "GC=F"),
    AssetDef("plata", "PLATA", "Plata (futuro COMEX)", Categoria.METALES, "Yahoo Finance", "SI=F"),
    AssetDef("petroleo", "WTI", "Petróleo WTI (futuro)", Categoria.ENERGIA, "Yahoo Finance", "CL=F"),
    AssetDef("nasdaq", "NASDAQ", "Nasdaq Composite", Categoria.INDICES, "Yahoo Finance", "^IXIC", 2, "pts"),
    AssetDef("sp500", "S&P 500", "S&P 500", Categoria.INDICES, "Yahoo Finance", "^GSPC", 2, "pts"),
    AssetDef("usd", "USD", "Índice dólar (DXY)", Categoria.DIVISAS, "Yahoo Finance", "DX-Y.NYB", 3, "pts"),
    AssetDef("mxn", "USD/MXN", "Dólar / peso mexicano", Categoria.DIVISAS, "Yahoo Finance", "MXN=X", 4, "MXN")
)

data class Quote(
    val assetId: String, val precio: Double, val variacion24h: Double,
    val serie: List<Double>, val fuente: String, val actualizadoEn: Long
)

data class NewsItem(
    val titulo: String, val enlace: String, val fuente: String,
    val idioma: String, val categoria: String, val publicadoEn: Long,
    val resumen: String
)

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

fun formatoPrecio(v: Double, decimales: Int): String {
    val nf = NumberFormat.getNumberInstance(Locale("es", "MX"))
    nf.minimumFractionDigits = decimales
    nf.maximumFractionDigits = decimales
    return nf.format(v)
}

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

fun deduplicar(noticias: List<NewsItem>): List<NewsItem> {
    val vistos = HashSet<String>()
    return noticias.filter { n ->
        val clave = normalizarTitulo(n.titulo).take(90)
        clave.isNotEmpty() && vistos.add(clave)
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

fun parseKrakenOhlcCloses(json: String): List<Double> {
    val result = JSONObject(json).getJSONObject("result")
    val clave = result.keys().asSequence().firstOrNull { it != "last" } ?: return emptyList()
    val velas = result.getJSONArray(clave)
    val cierres = ArrayList<Double>()
    for (i in 0 until velas.length()) cierres.add(velas.getJSONArray(i).getString(4).toDouble())
    return cierres.takeLast(24)
}

fun parseYahooChart(json: String, def: AssetDef, ahoraMs: Long): Quote {
    val chart = JSONObject(json).getJSONObject("chart")
    val resultado = chart.getJSONArray("result").getJSONObject(0)
    val meta = resultado.getJSONObject("meta")
    val precio = meta.getDouble("regularMarketPrice")
    val cierresJson = resultado.getJSONObject("indicators").getJSONArray("quote")
        .getJSONObject(0).getJSONArray("close")
    val cierres = ArrayList<Double>()
    for (i in 0 until cierresJson.length()) {
        if (!cierresJson.isNull(i)) cierres.add(cierresJson.getDouble(i))
    }
    val previo = when {
        meta.has("chartPreviousClose") && !meta.isNull("chartPreviousClose") ->
            meta.getDouble("chartPreviousClose")
        cierres.size >= 2 -> cierres[cierres.size - 2]
        else -> precio
    }
    val variacion = if (previo != 0.0) (precio - previo) / abs(previo) * 100.0 else 0.0
    val serie = if (cierres.isNotEmpty() && cierres.last() != precio) cierres + precio else cierres
    return Quote(def.id, precio, variacion, serie, "Yahoo Finance", ahoraMs)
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
        "yyyy-MM-dd'T'HH:mm:ssZ", "yyyy-MM-dd'T'HH:mm:ss'Z'"
    )
    for (f in formatos) {
        try {
            val sdf = SimpleDateFormat(f, Locale.ENGLISH)
            return sdf.parse(texto.trim())?.time ?: continue
        } catch (_: Exception) { /* siguiente formato */ }
    }
    return 0L
}

fun parseRss(xml: String, fuente: String, idioma: String, categoria: String): List<NewsItem> {
    val items = Regex("<item>(.*?)</item>", RegexOption.DOT_MATCHES_ALL).findAll(xml)
    return items.mapNotNull { m ->
        val cuerpo = m.groupValues[1]
        val titulo = campo(cuerpo, "title")
        val enlace = campo(cuerpo, "link")
        if (titulo.isEmpty() || enlace.isEmpty()) return@mapNotNull null
        NewsItem(
            titulo = titulo, enlace = enlace, fuente = fuente, idioma = idioma,
            categoria = categoria,
            publicadoEn = parseFechaRss(campo(cuerpo, "pubDate")),
            resumen = campo(cuerpo, "description").take(280)
        )
    }.toList()
}
