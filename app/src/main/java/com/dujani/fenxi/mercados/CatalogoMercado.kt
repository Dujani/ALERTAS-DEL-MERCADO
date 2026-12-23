// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.mercados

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
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import org.json.JSONArray
import org.json.JSONObject

// ---------- Mercado completo sin preferencia (0.4.2) ----------
// Todo el mercado: catálogo/buscador de criptomonedas (CoinGecko) y de
// activos tradicionales (Yahoo Finance), listas ordenables por lotes y
// seguimiento de CUALQUIER activo. Son miles: la actualización es por
// lotes y bajo demanda; lo seguido por el usuario se actualiza con
// prioridad de sondeo, sin preferencia editorial por ningún activo.

data class ItemCatalogo(
    val id: String,
    val simbolo: String,
    val nombre: String,
    val precio: Double?,
    val variacion24h: Double?,
    val volumen24h: Double?,
    val capitalizacion: Double?,
    val puesto: Int?,
    val fuente: String,
    val claveFuente: String,
    val categoria: Categoria,
    val serie: List<Double> = emptyList()
) {
    fun aDef(): AssetDef = AssetDef(
        id, simbolo.uppercase(), nombre, categoria, fuente, claveFuente,
        decimales = when {
            precio == null -> 2
            precio < 0.01 -> 6
            precio < 1 -> 4
            else -> 2
        }
    )
}

enum class OrdenMercado(val etiqueta: String) {
    CAPITALIZACION("Capitalización"),
    SUBIDAS("Mayores subidas"),
    BAJADAS("Mayores bajadas"),
    VOLUMEN("Volumen")
}

fun ordenarCatalogo(items: List<ItemCatalogo>, orden: OrdenMercado): List<ItemCatalogo> =
    when (orden) {
        OrdenMercado.CAPITALIZACION ->
            items.sortedByDescending { it.capitalizacion ?: -1.0 }
        OrdenMercado.SUBIDAS ->
            items.sortedByDescending { it.variacion24h ?: Double.NEGATIVE_INFINITY }
        OrdenMercado.BAJADAS ->
            items.sortedBy { it.variacion24h ?: Double.POSITIVE_INFINITY }
        OrdenMercado.VOLUMEN ->
            items.sortedByDescending { it.volumen24h ?: -1.0 }
    }

/** Página siguiente del catálogo (carga por lotes, sin duplicados). */
fun fusionarPagina(
    actuales: List<ItemCatalogo>, nueva: List<ItemCatalogo>
): List<ItemCatalogo> {
    val vistos = actuales.map { it.id }.toMutableSet()
    return actuales + nueva.filter { vistos.add(it.id) }
}

// ---------- CoinGecko: mercados, buscador y precios por lotes ----------

fun parseCoinGeckoMarkets(json: String): List<ItemCatalogo> {
    val arr = JSONArray(json)
    return (0 until arr.length()).mapNotNull { i ->
        val c = arr.optJSONObject(i) ?: return@mapNotNull null
        val idCg = c.optString("id").ifBlank { return@mapNotNull null }
        val spark = c.optJSONObject("sparkline_in_7d")?.optJSONArray("price")
        ItemCatalogo(
            id = "cg:$idCg",
            simbolo = c.optString("symbol").uppercase(),
            nombre = c.optString("name"),
            precio = if (c.isNull("current_price")) null
            else c.optDouble("current_price"),
            variacion24h = if (c.isNull("price_change_percentage_24h")) null
            else c.optDouble("price_change_percentage_24h"),
            volumen24h = if (c.isNull("total_volume")) null
            else c.optDouble("total_volume"),
            capitalizacion = if (c.isNull("market_cap")) null
            else c.optDouble("market_cap"),
            puesto = if (c.isNull("market_cap_rank")) null
            else c.optInt("market_cap_rank"),
            fuente = "CoinGecko", claveFuente = idCg,
            categoria = Categoria.CRIPTO,
            serie = if (spark == null) emptyList()
            else (0 until spark.length()).map { spark.optDouble(it) }
                .filter { it > 0 }.takeLast(48)
        )
    }
}

fun parseCoinGeckoSearch(json: String): List<ItemCatalogo> {
    val coins = JSONObject(json).optJSONArray("coins") ?: return emptyList()
    return (0 until coins.length()).mapNotNull { i ->
        val c = coins.optJSONObject(i) ?: return@mapNotNull null
        val idCg = c.optString("id").ifBlank { return@mapNotNull null }
        ItemCatalogo(
            id = "cg:$idCg",
            simbolo = c.optString("symbol").uppercase(),
            nombre = c.optString("name"),
            precio = null, variacion24h = null, volumen24h = null,
            capitalizacion = null,
            puesto = if (c.isNull("market_cap_rank")) null
            else c.optInt("market_cap_rank"),
            fuente = "CoinGecko", claveFuente = idCg,
            categoria = Categoria.CRIPTO
        )
    }
}

/** Precios por lotes de criptomonedas seguidas (simple/price). */
fun parseCoinGeckoPrecios(
    json: String, defs: List<AssetDef>, ahoraMs: Long
): List<Quote> {
    val raiz = JSONObject(json)
    return defs.mapNotNull { def ->
        val d = raiz.optJSONObject(def.claveFuente) ?: return@mapNotNull null
        val precio = d.optDouble("usd", 0.0)
        if (precio <= 0) return@mapNotNull null
        Quote(
            assetId = def.id, precio = precio,
            variacion24h = d.optDouble("usd_24h_change", 0.0),
            serie = emptyList(), fuente = "CoinGecko",
            actualizadoEn = ahoraMs,
            datoEn = (d.optLong("last_updated_at", 0L) * 1000L)
                .takeIf { it > 0 } ?: ahoraMs
        )
    }
}

/**
 * Fase 93: cotizaciones CoinGecko desde coins/markets con
 * sparkline real de 7 dias, para que TODOS los botones de
 * Mercados (ZEC, ZCHF, ZCAT, ZCL, ZC, ZCN y los demas)
 * muestren su mini grafica igual que ZECX y ZCLN.TO, sin
 * quitar precio, variacion ni fuente. simple/price no trae
 * serie y por eso esos botones salian sin mini grafica.
 */
fun parseCoinGeckoMarketsQuotes(
    json: String, defs: List<AssetDef>, ahoraMs: Long
): List<Quote> {
    val porClave = parseCoinGeckoMarkets(json)
        .associateBy { it.claveFuente }
    return defs.mapNotNull { def ->
        val item = porClave[def.claveFuente] ?: return@mapNotNull null
        val precio = item.precio?.takeIf { it > 0 }
            ?: return@mapNotNull null
        Quote(
            assetId = def.id, precio = precio,
            variacion24h = item.variacion24h ?: 0.0,
            serie = item.serie, fuente = "CoinGecko",
            actualizadoEn = ahoraMs)
    }
}

/** Fase 93: cierres reales Binance klines para la mini grafica. */
fun parseBinanceKlines93(json: String): List<Double> {
    val arr = JSONArray(json)
    return (0 until arr.length()).mapNotNull { i ->
        arr.optJSONArray(i)?.optString(4)?.toDoubleOrNull()
            ?.takeIf { it > 0 }
    }.takeLast(48)
}

/** Fase 93: cierres reales Kraken OHLC para la mini grafica. */
fun parseKrakenOhlcSerie93(json: String): List<Double> {
    val raiz = JSONObject(json)
    val errores = raiz.optJSONArray("error")
    if (errores != null && errores.length() > 0) return emptyList()
    val result = raiz.optJSONObject("result") ?: return emptyList()
    val velas = result.keys().asSequence()
        .filter { it != "last" }
        .mapNotNull { result.optJSONArray(it) }.firstOrNull()
        ?: return emptyList()
    return (0 until velas.length()).mapNotNull { i ->
        velas.optJSONArray(i)?.optString(4)?.toDoubleOrNull()
            ?.takeIf { it > 0 }
    }.takeLast(48)
}

/** Velas desde la serie de precios de CoinGecko (agrupando puntos reales). */
fun velasDesdePrecios(puntos: List<PuntoGrafico>, maxVelas: Int = 90): List<Vela> {
    if (puntos.size < 2) return emptyList()
    val porVela = maxOf(1, (puntos.size + maxVelas - 1) / maxVelas)
    return puntos.chunked(porVela).map { tramo ->
        Vela(
            tiempoEn = tramo.first().tiempoEn,
            apertura = tramo.first().precio,
            maximo = tramo.maxOf { it.precio },
            minimo = tramo.minOf { it.precio },
            cierre = tramo.last().precio
        )
    }
}

fun parseCoinGeckoChart(json: String): List<PuntoGrafico> {
    val precios = JSONObject(json).optJSONArray("prices") ?: return emptyList()
    return (0 until precios.length()).mapNotNull { i ->
        val p = precios.optJSONArray(i) ?: return@mapNotNull null
        val precio = p.optDouble(1, 0.0)
        if (precio <= 0) null else PuntoGrafico(p.optLong(0), precio)
    }
}

// ---------- Yahoo Finance: buscador y screener tradicional ----------

fun categoriaYahoo(tipo: String, simbolo: String): Categoria = when {
    tipo == "CRYPTOCURRENCY" -> Categoria.CRIPTO
    tipo == "CURRENCY" -> Categoria.DIVISAS
    tipo == "INDEX" -> Categoria.INDICES
    tipo == "FUTURE" || simbolo.endsWith("=F") -> Categoria.ENERGIA
    else -> Categoria.ACCIONES
}

fun parseYahooSearch(json: String): List<ItemCatalogo> {
    val quotes = JSONObject(json).optJSONArray("quotes") ?: return emptyList()
    return (0 until quotes.length()).mapNotNull { i ->
        val q = quotes.optJSONObject(i) ?: return@mapNotNull null
        val simbolo = q.optString("symbol").ifBlank { return@mapNotNull null }
        val tipo = q.optString("quoteType")
        ItemCatalogo(
            id = "yf:$simbolo",
            simbolo = simbolo,
            nombre = q.optString("longname").ifBlank { q.optString("shortname") }
                .ifBlank { simbolo },
            precio = null, variacion24h = null, volumen24h = null,
            capitalizacion = null, puesto = null,
            fuente = "Yahoo Finance", claveFuente = simbolo,
            categoria = categoriaYahoo(tipo, simbolo)
        )
    }
}

fun parseYahooScreener(json: String): List<ItemCatalogo> {
    val resultado = JSONObject(json).optJSONObject("finance")
        ?.optJSONArray("result")?.optJSONObject(0) ?: return emptyList()
    val quotes = resultado.optJSONArray("quotes") ?: return emptyList()
    return (0 until quotes.length()).mapNotNull { i ->
        val q = quotes.optJSONObject(i) ?: return@mapNotNull null
        val simbolo = q.optString("symbol").ifBlank { return@mapNotNull null }
        ItemCatalogo(
            id = "yf:$simbolo",
            simbolo = simbolo,
            nombre = q.optString("shortName").ifBlank { simbolo },
            precio = if (q.isNull("regularMarketPrice")) null
            else q.optDouble("regularMarketPrice"),
            variacion24h = if (q.isNull("regularMarketChangePercent")) null
            else q.optDouble("regularMarketChangePercent"),
            volumen24h = if (q.isNull("regularMarketVolume")) null
            else q.optDouble("regularMarketVolume"),
            capitalizacion = if (q.isNull("marketCap")) null
            else q.optDouble("marketCap"),
            puesto = null,
            fuente = "Yahoo Finance", claveFuente = simbolo,
            categoria = categoriaYahoo(q.optString("quoteType"), simbolo)
        )
    }
}

// ---------- Activos seguidos fuera de la lista inicial ----------

/** Serializa un activo seguido para guardarlo en ajustes. */
fun codificarSeguido(def: AssetDef): String =
    listOf(def.id, def.simbolo, def.nombre, def.categoria.name,
        def.fuente, def.claveFuente, def.decimales.toString(), def.unidad)
        .joinToString("|") { it.replace("|", " ") }

fun decodificarSeguido(texto: String): AssetDef? {
    val p = texto.split("|")
    if (p.size < 6) return null
    return AssetDef(
        id = p[0], simbolo = p[1], nombre = p[2],
        categoria = Categoria.entries.firstOrNull { it.name == p[3] }
            ?: Categoria.CRIPTO,
        fuente = p[4], claveFuente = p[5],
        decimales = p.getOrNull(6)?.toIntOrNull() ?: 2,
        unidad = p.getOrNull(7) ?: "USD"
    )
}

/**
 * Universo seguido por el usuario: la lista inicial editable más todo
 * lo que añada del mercado completo. Ninguno tiene preferencia.
 */
fun universoSeguido(
    activosActivos: Set<String>, seguidosExtra: List<AssetDef>
): List<AssetDef> {
    val inicial = ACTIVOS.filter { it.id in activosActivos }
    val ids = inicial.map { it.id }.toSet()
    return inicial + seguidosExtra.filter { it.id !in ids }
}

fun buscarEnUniverso(defs: List<AssetDef>, texto: String): List<AssetDef> {
    val t = sinAcentos(texto.trim())
    if (t.isEmpty()) return defs
    return defs.filter {
        sinAcentos(it.simbolo).contains(t) || sinAcentos(it.nombre).contains(t)
    }
}

/** Fase 92: Binance publico 24 h (sin clave), respaldo cripto. */
fun parseBinance24h(json: String, def: AssetDef,
                    ahoraMs: Long): Quote? {
    val o = JSONObject(json)
    val precio = o.optString("lastPrice").toDoubleOrNull()
        ?: return null
    if (precio <= 0) return null
    return Quote(def.id, precio,
        o.optString("priceChangePercent").toDoubleOrNull() ?: 0.0,
        emptyList(), "Binance", ahoraMs)
}

/** Fase 92: Kraken publico para cualquier par, respaldo cripto. */
fun parseKrakenTickerDef(json: String, def: AssetDef,
                         ahoraMs: Long): Quote? {
    val raiz = JSONObject(json)
    val errores = raiz.optJSONArray("error")
    if (errores != null && errores.length() > 0) return null
    val result = raiz.optJSONObject("result") ?: return null
    val nodo = result.keys().asSequence()
        .mapNotNull { result.optJSONObject(it) }.firstOrNull()
        ?: return null
    val precio = nodo.optJSONArray("c")?.optString(0)
        ?.toDoubleOrNull() ?: return null
    val apertura = nodo.optString("o").toDoubleOrNull() ?: 0.0
    if (precio <= 0) return null
    return Quote(def.id, precio,
        if (apertura != 0.0) (precio - apertura) / apertura * 100
        else 0.0, emptyList(), "Kraken", ahoraMs)
}

/** Fase 92: CoinMarketCap con clave de Dujani, complemento. */
fun parseCoinMarketCap92(json: String, def: AssetDef,
                         ahoraMs: Long): Quote? {
    val datos = JSONObject(json).optJSONObject("data")
        ?: return null
    val nodo = datos.keys().asSequence()
        .mapNotNull { datos.optJSONArray(it)?.optJSONObject(0) }
        .firstOrNull() ?: return null
    val usd = nodo.optJSONObject("quote")?.optJSONObject("USD")
        ?: return null
    val precio = usd.optDouble("price", 0.0)
    if (precio <= 0) return null
    return Quote(def.id, precio,
        usd.optDouble("percent_change_24h", 0.0),
        emptyList(), "CoinMarketCap", ahoraMs)
}

/** Fase 92: Twelve Data con clave de Dujani, complemento. */
fun parseTwelveData92(json: String, def: AssetDef,
                      ahoraMs: Long): Quote? {
    val o = JSONObject(json)
    val precio = o.optString("close").toDoubleOrNull()
        ?: o.optString("price").toDoubleOrNull() ?: return null
    if (precio <= 0) return null
    return Quote(def.id, precio,
        o.optString("percent_change").toDoubleOrNull() ?: 0.0,
        emptyList(), "Twelve Data", ahoraMs)
}

/** Fase 92: Alpha Vantage con clave de Dujani, complemento. */
fun parseAlphaVantage92(json: String, def: AssetDef,
                        ahoraMs: Long): Quote? {
    val o = JSONObject(json).optJSONObject("Global Quote")
        ?: return null
    val precio = o.optString("05. price").toDoubleOrNull()
        ?: return null
    if (precio <= 0) return null
    return Quote(def.id, precio,
        o.optString("10. change percent").removeSuffix("%")
            .toDoubleOrNull() ?: 0.0,
        emptyList(), "Alpha Vantage", ahoraMs)
}
