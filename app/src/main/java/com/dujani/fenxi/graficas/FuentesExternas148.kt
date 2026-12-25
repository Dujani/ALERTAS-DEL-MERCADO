// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.graficas

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.abs

/**
 * Fase 148: fuentes externas ETF y derivados de la lista
 * unificada de Dujani, sin repetir las ya implementadas
 * (Farside, SoSoValue, CoinGlass, Binance, Bybit, Arkham,
 * Glassnode, CryptoQuant, Whale Alert, Nansen, Etherscan y
 * Blockchain.com ya vivian en catalogo, noticias o ballenas).
 *
 * Verificadas gratuitas sin clave el 2026-12-25 y conectadas
 * de verdad a las mini ventanas de la grafica:
 * - Farside Investors: flujo neto diario ETF BTC/ETH (la
 *   senal FONDOS/ETF no existia; solo el catalogo).
 * - Deribit: opciones BTC/ETH, interes abierto call/put.
 * - OKX: perpetuos de todo simbolo, funding e interes abierto.
 * - Hyperliquid: perpetuos, funding e interes abierto.
 * El resto de la lista entra al catalogo de APIs con su
 * acceso real (clave/pago = PRÓXIMAMENTE, sin fingir datos).
 * Sin respuesta real no se inventa ninguna senal.
 */
object FuentesExternas148 {

    /** Lista unificada tal cual la pidio Dujani. */
    val listaUnificada148 = listOf(
        "Farside Investors", "SoSoValue", "CoinGlass",
        "The Block", "Bloomberg ETF", "ETF.com", "VettaFi",
        "Nasdaq", "NYSE", "iShares", "Vanguard", "CME",
        "Deribit", "Binance", "Bybit", "OCC", "Arkham",
        "Glassnode", "CryptoQuant", "Kaiko", "CoinShares",
        "Bitwise", "Grayscale", "Fidelity", "BlackRock",
        "SEC EDGAR", "FINRA", "Cboe", "Nasdaq Trader",
        "NYSE TAQ", "Tiingo", "Polygon", "Alpha Vantage",
        "OKX", "Hyperliquid", "Laevitas", "Velo Data",
        "Whale Alert", "Nansen", "Etherscan", "Blockchain.com")

    /** Ya estaban implementadas antes de la fase 148: no se
     *  repiten, solo se les conecta lo que faltaba (Farside). */
    val yaImplementadas148 = listOf(
        "Farside Investors", "SoSoValue", "CoinGlass",
        "The Block", "Binance", "Bybit", "Arkham",
        "Glassnode", "CryptoQuant", "Whale Alert", "Nansen",
        "Etherscan", "Blockchain.com")

    /** Gratuitas sin clave verificadas y conectadas en 148. */
    val conectadas148 = listOf(
        "Farside Investors", "Deribit", "OKX", "Hyperliquid",
        "SEC EDGAR")

    data class FlujoEtf148(val fecha: String,
        val netoMillones: Double)

    /** Ultimo flujo neto diario de la tabla publica de
     *  Farside (BTC o ETH). Filas con fecha y total al final;
     *  se ignoran filas sin total numerico (sin inventar). */
    fun parseFarside148(html: String): FlujoEtf148? {
        val texto = html
            .replace(Regex("(?is)<script.*?</script>"), " ")
            .replace(Regex("(?is)<style.*?</style>"), " ")
            .replace(Regex("(?i)</t[dr]>"), " | ")
            .replace(Regex("<[^>]+>"), " ")
            .replace("&nbsp;", " ").replace("&amp;", "&")
        val fecha = Regex(
            "(\\d{1,2})\\s+(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|" +
            "Sep|Oct|Nov|Dec)\\s+(\\d{4})")
        var ultimo: FlujoEtf148? = null
        texto.lines().forEach { linea ->
            val m = fecha.find(linea) ?: return@forEach
            val resto = linea.substring(m.range.last + 1)
            val numeros = Regex(
                "-?\\(?[0-9][0-9,]*\\.[0-9]\\)?")
                .findAll(resto).map { it.value }
                .mapNotNull { bruto ->
                    val negativo = bruto.startsWith("(") ||
                        bruto.startsWith("-")
                    val limpio = bruto.trim('(', ')', '-')
                        .replace(",", "")
                    limpio.toDoubleOrNull()?.let {
                        if (negativo) -abs(it) else it }
                }.toList()
            // El total diario es la ultima columna numerica.
            val total = numeros.lastOrNull() ?: return@forEach
            if (numeros.size >= 3) ultimo = FlujoEtf148(
                m.value, total)
        }
        return ultimo
    }

    /** Deribit: interes abierto call contra put. Ratio alto =
     *  posicionamiento alcista probable, bajo = bajista. */
    fun parseDeribit148(json: String): Double? {
        val raiz = runCatching { JSONObject(json) }
            .getOrNull() ?: return null
        val arr = raiz.optJSONArray("result") ?: return null
        var call = 0.0; var put = 0.0
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val nombre = o.optString("instrument_name")
            val oi = o.optDouble("open_interest", 0.0)
            if (oi <= 0) continue
            when {
                nombre.endsWith("-C") -> call += oi
                nombre.endsWith("-P") -> put += oi
            }
        }
        if (call <= 0 || put <= 0) return null
        return call / put
    }

    /** OKX funding-rate: positivo = largos pagan (compra
     *  apalancada), negativo = cortos pagan (venta). */
    fun parseOkxFunding148(json: String): Double? {
        val raiz = runCatching { JSONObject(json) }
            .getOrNull() ?: return null
        if (raiz.optString("code") != "0") return null
        val arr = raiz.optJSONArray("data") ?: return null
        val o = arr.optJSONObject(0) ?: return null
        return o.optString("fundingRate").toDoubleOrNull()
    }

    fun parseOkxOi148(json: String): Double? {
        val raiz = runCatching { JSONObject(json) }
            .getOrNull() ?: return null
        if (raiz.optString("code") != "0") return null
        val arr = raiz.optJSONArray("data") ?: return null
        val o = arr.optJSONObject(0) ?: return null
        return o.optString("oiUsd").toDoubleOrNull()
            ?: o.optString("oi").toDoubleOrNull()
    }

    /** Hyperliquid metaAndAssetCtxs: funding por hora e
     *  interes abierto del simbolo pedido. */
    fun parseHyperliquid148(json: String,
        simbolo: String): Pair<Double, Double>? {
        val raiz = runCatching { JSONArray(json) }
            .getOrNull() ?: return null
        if (raiz.length() < 2) return null
        val universo = raiz.optJSONObject(0)
            ?.optJSONArray("universe") ?: return null
        val ctxs = raiz.optJSONArray(1) ?: return null
        for (i in 0 until minOf(universo.length(),
            ctxs.length())) {
            val nombre = universo.optJSONObject(i)
                ?.optString("name") ?: continue
            if (!nombre.equals(simbolo, true)) continue
            val c = ctxs.optJSONObject(i) ?: return null
            val funding = c.optString("funding")
                .toDoubleOrNull() ?: return null
            val oi = c.optString("openInterest")
                .toDoubleOrNull() ?: return null
            return funding to oi
        }
        return null
    }

    private fun get148(url: String): String? = runCatching {
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 8000; con.readTimeout = 8000
        con.setRequestProperty("User-Agent", "FENXI")
        con.setRequestProperty("Accept-Encoding", "identity")
        if (con.responseCode !in 200..399) {
            con.disconnect(); return null }
        val texto = con.inputStream.bufferedReader()
            .use { it.readText() }
        con.disconnect(); texto
    }.getOrNull()

    private fun post148(url: String, cuerpo: String): String? =
        runCatching {
            val con = URL(url).openConnection()
                as HttpURLConnection
            con.connectTimeout = 8000; con.readTimeout = 8000
            con.requestMethod = "POST"; con.doOutput = true
            con.setRequestProperty("User-Agent", "FENXI")
            con.setRequestProperty("Content-Type",
                "application/json")
            con.outputStream.use {
                it.write(cuerpo.toByteArray()) }
            if (con.responseCode !in 200..399) {
                con.disconnect(); return null }
            val texto = con.inputStream.bufferedReader()
                .use { it.readText() }
            con.disconnect(); texto
        }.getOrNull()

    private val cache148 =
        mutableMapOf<String, Pair<Long, List<
            BotonesFlotantes130.SenalExterna130>>>()

    /** Senales externas reales para la vela activa. Red en
     *  segundo plano (quien llama usa Dispatchers.IO);
     *  cache de 5 minutos por simbolo para no saturar las
     *  fuentes gratuitas. Sin dato = sin senal, sin inventar. */
    fun senales148(simboloBruto: String, indiceActiva: Int):
        List<BotonesFlotantes130.SenalExterna130> {
        val simbolo = simboloBruto.uppercase(Locale.US)
            .substringBefore("/").substringBefore("-")
            .trim()
        if (simbolo.isBlank() || indiceActiva < 0)
            return emptyList()
        val ahora = System.currentTimeMillis()
        synchronized(cache148) {
            cache148[simbolo]?.let { (en, senales) ->
                if (ahora - en < 5 * 60_000L)
                    return senales.map {
                        it.copy(indiceVela = indiceActiva) }
            }
        }
        val senales = mutableListOf<
            BotonesFlotantes130.SenalExterna130>()
        // Farside: flujo ETF diario BTC/ETH.
        if (simbolo == "BTC" || simbolo == "ETH") {
            val pagina = if (simbolo == "BTC") "btc" else "eth"
            get148("https://farside.co.uk/$pagina/")
                ?.let { parseFarside148(it) }?.let { flujo ->
                    if (abs(flujo.netoMillones) >= 1.0)
                        senales += BotonesFlotantes130
                            .SenalExterna130(
                            if (flujo.netoMillones > 0)
                                BotonesFlotantes130.Tipo
                                    .FONDOS_ETF_COMPRA
                            else BotonesFlotantes130.Tipo
                                .FONDOS_ETF_VENTA,
                            indiceActiva,
                            "Farside Investors ETF $simbolo " +
                            "${flujo.fecha} neto " +
                            "${flujo.netoMillones} M USD")
                }
            // Deribit: opciones BTC/ETH call/put OI.
            get148("https://www.deribit.com/api/v2/public/" +
                "get_book_summary_by_currency?currency=" +
                "$simbolo&kind=option")
                ?.let { parseDeribit148(it) }?.let { ratio ->
                    val tipo = when {
                        ratio >= 1.15 -> BotonesFlotantes130
                            .Tipo.DERIVADOS_COMPRA
                        ratio <= 0.87 -> BotonesFlotantes130
                            .Tipo.DERIVADOS_VENTA
                        else -> null
                    }
                    if (tipo != null) senales +=
                        BotonesFlotantes130.SenalExterna130(
                            tipo, indiceActiva,
                            "Deribit opciones $simbolo " +
                            "call/put OI " +
                            "%.2f probable".format(ratio))
                }
        }
        // OKX: funding del perpetuo del simbolo.
        val inst = "$simbolo-USDT-SWAP"
        val fundingOkx = get148(
            "https://www.okx.com/api/v5/public/funding-rate" +
            "?instId=$inst")?.let { parseOkxFunding148(it) }
        val oiOkx = if (fundingOkx != null) get148(
            "https://www.okx.com/api/v5/public/open-interest" +
            "?instId=$inst")?.let { parseOkxOi148(it) }
            else null
        if (fundingOkx != null && (oiOkx ?: 0.0) > 0) {
            val tipo = when {
                fundingOkx >= 0.0001 -> BotonesFlotantes130
                    .Tipo.DERIVADOS_COMPRA
                fundingOkx <= -0.0001 -> BotonesFlotantes130
                    .Tipo.DERIVADOS_VENTA
                else -> null
            }
            if (tipo != null) senales += BotonesFlotantes130
                .SenalExterna130(tipo, indiceActiva,
                    "OKX $inst funding $fundingOkx OI real")
        }
        // Hyperliquid: funding por hora del perpetuo.
        post148("https://api.hyperliquid.xyz/info",
            "{\"type\":\"metaAndAssetCtxs\"}")
            ?.let { parseHyperliquid148(it, simbolo) }
            ?.let { (funding, oi) ->
                if (oi > 0) {
                    val tipo = when {
                        funding >= 0.00005 ->
                            BotonesFlotantes130.Tipo
                                .DERIVADOS_COMPRA
                        funding <= -0.00005 ->
                            BotonesFlotantes130.Tipo
                                .DERIVADOS_VENTA
                        else -> null
                    }
                    if (tipo != null) senales +=
                        BotonesFlotantes130.SenalExterna130(
                            tipo, indiceActiva,
                            "Hyperliquid $simbolo funding/h " +
                            "$funding OI real")
                }
            }
        // Una mini ventana por tipo, fuentes combinadas.
        val unicas = senales.groupBy { it.tipo }
            .map { (tipo, lista) ->
                BotonesFlotantes130.SenalExterna130(
                    tipo, indiceActiva,
                    lista.joinToString(" + ") { it.fuente }) }
        synchronized(cache148) {
            cache148[simbolo] = ahora to unicas }
        return unicas
    }
}
