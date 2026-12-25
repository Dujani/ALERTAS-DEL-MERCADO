// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.graficas

import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.Future
import kotlin.math.abs
import kotlin.math.ln

/**
 * Fase 148 + correccion fase 151: fuentes externas ETF y
 * derivados de la lista unificada de Dujani, sin repetir.
 * Verificacion en vivo 2026-12-25 (fase 151): Farside
 * responde 403 (bloqueo Cloudflare) en /btc/, /eth/ y la
 * ruta de datos completa; su RSS responde pero no trae el
 * flujo diario completo. Ninguna fuente gratuita sin clave
 * de la lista unificada publica el flujo diario completo
 * BTC+ETH: iShares/BlackRock y demas emisores publican
 * tenencias de UN solo fondo (dato incompleto, no se
 * mezcla ni se vende como flujo total). SoSoValue publica
 * el flujo completo con clave gratuita verificada en su
 * documentacion oficial: plan Free 10.000 llamadas/mes y
 * 100/minuto, sin tarjeta, clave x-soso-api-key; sin clave
 * su API responde 401. Por eso FONDOS/ETF usa Farside si
 * responde, SoSoValue si Dujani guardo su clave gratuita
 * en el catalogo, y si no queda PRÓXIMAMENTE en rojo con
 * el motivo, sin inventar el flujo. Deribit, OKX y
 * Hyperliquid responden sin clave (Hyperliquid exige POST;
 * con GET responde 405, causa del falso no alcanzable).
 * SEC EDGAR ya no figura conectada: solo catalogo hasta
 * su fase con 8-K y resultados oficiales.
 */
object FuentesExternas148 {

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

    val yaImplementadas148 = listOf(
        "Farside Investors", "SoSoValue", "CoinGlass",
        "The Block", "Binance", "Bybit", "Arkham",
        "Glassnode", "CryptoQuant", "Whale Alert", "Nansen",
        "Etherscan", "Blockchain.com")

    /** Fase 151: solo las que entregan dato de verdad a las
     *  mini ventanas. SEC EDGAR fuera hasta conectarla. */
    val conectadas148 = listOf(
        "Farside Investors", "Deribit", "OKX", "Hyperliquid")

    /** Opcion con clave gratuita verificada, sin activar. */
    const val OPCION_CLAVE_ETF151 =
        "SoSoValue: clave gratuita oficial, plan Free " +
        "10.000 llamadas/mes y 100/minuto sin tarjeta; " +
        "guardala en Administracion de APIs y FONDOS/ETF " +
        "usara su flujo neto diario publicado. CoinGlass " +
        "y demas flujo ETF de la lista son de pago o con " +
        "registro: no se activa nada de pago sin tu orden."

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


    // ---------- Fase 151: clasificacion y evidencia ----------

    enum class Resultado151(val etiqueta: String) {
        RESPONDIO("RESPONDIO"),
        BLOQUEO("BLOQUEO"),
        LIMITE("LIMITE DE VELOCIDAD"),
        TIEMPO_AGOTADO("TIEMPO AGOTADO"),
        CLAVE_FALTANTE("PIDE CLAVE"),
        CAIDA("CAIDA"),
        VACIA("RESPUESTA VACIA"),
        FORMATO("CAMBIO DE FORMATO"),
        NEUTRO("RESPONDIO NEUTRO, SIN SUPERAR UMBRAL")
    }

    data class Evidencia151(
        val fuente: String, val resultado: Resultado151,
        val detalle: String, val valor: String = "",
        val umbral: String = "", val consultadoEn: Long = 0,
        val edadMs: Long = 0, val ms: Long = 0,
        val peticiones: Int = 0) {
        fun linea151(ahora: Long): String {
            val edad = if (consultadoEn > 0)
                maxOf(0L, ahora - consultadoEn) else edadMs
            val hora = if (consultadoEn > 0)
                SimpleDateFormat("dd/MM HH:mm:ss",
                    Locale("es", "MX")).format(Date(consultadoEn))
                else "sin hora"
            return "$fuente · ${resultado.etiqueta}" +
                (if (valor.isNotBlank()) " · $valor" else "") +
                (if (umbral.isNotBlank())
                    " · umbral $umbral" else "") +
                " · $detalle · consultado $hora" +
                " · antiguedad ${edad / 1000} s" +
                " · ${ms} ms · $peticiones peticion(es)" +
                " desde la red del telefono en ese momento"
        }
    }

    data class Informe151(
        val simbolo: String,
        val senales: List<BotonesFlotantes130.SenalExterna130>,
        val evidencias: List<Evidencia151>,
        val consultadoEn: Long, val peticiones: Int,
        val msTotal: Long, val fondosProximamente: String?,
        val puntuacionDerivados: Double?) {
        fun textoCompleto151(ahora: Long =
            System.currentTimeMillis()): String = buildString {
            append("EVIDENCIA FUENTES EXTERNAS $simbolo · ")
            append(peticiones).append(" peticiones en paralelo")
            append(" · ").append(msTotal).append(" ms total\n")
            evidencias.forEach {
                append(it.linea151(ahora)).append("\n") }
            if (puntuacionDerivados != null) append(
                "DERIVADOS puntuacion combinada " +
                "%.2f".format(Locale.US, puntuacionDerivados) +
                " (umbral |1,00|): presion " +
                (if (puntuacionDerivados > 0) "compradora"
                 else "vendedora") +
                " probable, no identidad real\n")
            if (fondosProximamente != null) append(
                "FONDOS/ETF PRÓXIMAMENTE: " +
                fondosProximamente + "\n" +
                OPCION_CLAVE_ETF151 + "\n")
        }
    }

    /** Clasificacion uniforme fase 151, compartida con el
     *  catalogo: bloqueo, limite, clave, caida o respondio. */
    fun clasificarHttp151(codigo: Int, cuerpo: String?):
        Resultado151 = when {
            codigo == 401 -> Resultado151.CLAVE_FALTANTE
            codigo == 403 || codigo == 451 ||
                codigo == 405 -> Resultado151.BLOQUEO
            codigo == 429 -> Resultado151.LIMITE
            codigo in 200..399 && cuerpo.isNullOrBlank() ->
                Resultado151.VACIA
            codigo in 200..399 -> Resultado151.RESPONDIO
            codigo >= 500 -> Resultado151.CAIDA
            else -> Resultado151.CAIDA
        }

    fun clasificarExcepcion151(e: Throwable): Resultado151 =
        when (e) {
            is SocketTimeoutException ->
                Resultado151.TIEMPO_AGOTADO
            is IOException -> Resultado151.CAIDA
            else -> Resultado151.CAIDA
        }

    /** Reintento corto con espera creciente en el mismo
     *  ciclo. No reintenta bloqueo ni clave faltante. */
    fun <T> reintentar151(
        intentos: Int = 3,
        dormir: (Long) -> Unit = { Thread.sleep(it) },
        bloque: (Int) -> Pair<Resultado151, T?>
    ): Triple<Resultado151, T?, Int> {
        var ultimo = Resultado151.CAIDA
        for (i in 1..intentos) {
            val (res, valor) = bloque(i)
            ultimo = res
            if (res == Resultado151.RESPONDIO && valor != null)
                return Triple(res, valor, i)
            if (res == Resultado151.BLOQUEO ||
                res == Resultado151.CLAVE_FALTANTE)
                return Triple(res, null, i)
            if (i < intentos) dormir(400L * i)
        }
        return Triple(ultimo, null, intentos)
    }

    /** SoSoValue summary-history: flujo neto diario
     *  publicado, fecha y monto completos o nada. */
    fun parseSoSoValue151(json: String): FlujoEtf148? {
        val raiz = runCatching { JSONObject(json) }
            .getOrNull() ?: return null
        if (raiz.optInt("code", -1) != 0) return null
        val arr = raiz.optJSONArray("data") ?: return null
        var ultimo: FlujoEtf148? = null
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val fecha = o.optString("date")
            if (fecha.isBlank() ||
                !o.has("total_net_inflow")) continue
            val monto = o.optDouble("total_net_inflow",
                Double.NaN)
            if (monto.isNaN()) continue
            ultimo = FlujoEtf148(fecha, monto / 1_000_000.0)
        }
        return ultimo
    }

    /** Puntuacion DERIVADOS fase 151: cada fuente aporta
     *  en escala declarada, tope +-2 por fuente; el cambio
     *  de OI entre consultas reales refuerza o debilita el
     *  signo del funding, nunca crea direccion solo. */
    data class Aporte151(val fuente: String,
        val puntos: Double, val detalle: String)

    fun aporteFunding151(fuente: String, funding: Double,
        umbral: Double, oi: Double?,
        oiAnterior: Double?): Aporte151 {
        var puntos = (funding / umbral).coerceIn(-2.0, 2.0)
        var extra = ""
        if (oi != null && oiAnterior != null &&
            oiAnterior > 0) {
            val cambio = (oi - oiAnterior) / oiAnterior
            val factor = when {
                cambio >= 0.02 -> 1.25
                cambio <= -0.02 -> 0.75
                else -> 1.0 }
            puntos = (puntos * factor).coerceIn(-2.0, 2.0)
            extra = " OI cambio " +
                "%.1f%%".format(Locale.US, cambio * 100) +
                " entre consultas reales x$factor"
        }
        return Aporte151(fuente, puntos,
            "funding $funding umbral $umbral$extra")
    }

    fun aporteDeribit151(ratio: Double): Aporte151 =
        Aporte151("Deribit",
            (ln(ratio) / ln(1.15)).coerceIn(-2.0, 2.0),
            "call/put OI %.2f umbral 1,15/0,87 (OI con " +
            "retraso 8 h declarado por Deribit)"
                .format(Locale.US, ratio))

    /** Significativa solo si la combinacion supera |1|;
     *  una fuente sola necesita el doble de su umbral. */
    fun puntuacionDerivados151(aportes: List<Aporte151>):
        Double? {
        if (aportes.isEmpty()) return null
        return aportes.sumOf { it.puntos } /
            maxOf(1, aportes.size - 1).toDouble()
    }

    // Cache solo de respuestas reales completas por fuente,
    // con su hora. Fallos nunca se guardan.
    private data class Entrada151(val en: Long,
        val cuerpo: String)
    private val cache151 = mutableMapOf<String, Entrada151>()
    private val oiAnterior151 = mutableMapOf<String, Double>()
    private val enCurso151 =
        mutableMapOf<String, Future<Informe151>>()
    @Volatile var ultimoInforme151: Informe151? = null
        private set
    private val diagnostico151 = mutableListOf<String>()

    fun diagnostico151(): List<String> =
        synchronized(diagnostico151) { diagnostico151.toList() }

    fun limpiarCache151ParaPruebas() {
        synchronized(cache151) { cache151.clear() }
        synchronized(oiAnterior151) { oiAnterior151.clear() }
    }

    private data class Respuesta151(
        val resultado: Resultado151, val cuerpo: String?,
        val ms: Long, val peticiones: Int,
        val consultadoEn: Long, val deCache: Boolean)

    private fun pedir151(claveCache: String, url: String,
        cuerpoPost: String? = null,
        cabeceras: Map<String, String> = emptyMap(),
        valida: (String) -> Boolean): Respuesta151 {
        val ahora = System.currentTimeMillis()
        synchronized(cache151) {
            cache151[claveCache]?.let { e ->
                if (ahora - e.en < 5 * 60_000L)
                    return Respuesta151(
                        Resultado151.RESPONDIO, e.cuerpo, 0, 0,
                        e.en, true)
            }
        }
        val inicio = System.currentTimeMillis()
        var ultimoCodigo = 0
        val (resultado, cuerpo, intentos) = reintentar151 {
            try {
                val con = URL(url).openConnection()
                    as HttpURLConnection
                con.connectTimeout = 8000
                con.readTimeout = 8000
                con.setRequestProperty("User-Agent",
                    "FENXI/1.5.5 (Android; contacto en repo)")
                con.setRequestProperty("Accept",
                    "application/json,text/html")
                cabeceras.forEach { (k, v) ->
                    con.setRequestProperty(k, v) }
                if (cuerpoPost != null) {
                    con.requestMethod = "POST"
                    con.doOutput = true
                    con.setRequestProperty("Content-Type",
                        "application/json")
                    con.outputStream.use {
                        it.write(cuerpoPost.toByteArray()) }
                }
                ultimoCodigo = con.responseCode
                val texto = runCatching {
                    (if (ultimoCodigo in 200..399)
                        con.inputStream else con.errorStream)
                        ?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                con.disconnect()
                val clase = clasificarHttp151(ultimoCodigo,
                    texto)
                when {
                    clase != Resultado151.RESPONDIO ->
                        clase to null
                    texto != null && valida(texto) ->
                        Resultado151.RESPONDIO to texto
                    texto.isNullOrBlank() ->
                        Resultado151.VACIA to null
                    else -> Resultado151.FORMATO to null
                }
            } catch (e: Exception) {
                clasificarExcepcion151(e) to null
            }
        }
        val ms = System.currentTimeMillis() - inicio
        if (resultado == Resultado151.RESPONDIO &&
            cuerpo != null) {
            synchronized(cache151) {
                cache151[claveCache] = Entrada151(
                    System.currentTimeMillis(), cuerpo) }
        }
        return Respuesta151(resultado, cuerpo, ms, intentos,
            System.currentTimeMillis(), false)
    }

    private fun evidenciaDe151(fuente: String,
        r: Respuesta151, detalleOk: String,
        valor: String = "", umbral: String = "",
        neutro: Boolean = false): Evidencia151 =
        Evidencia151(fuente,
            if (neutro && r.resultado ==
                Resultado151.RESPONDIO)
                Resultado151.NEUTRO else r.resultado,
            if (r.resultado == Resultado151.RESPONDIO)
                detalleOk + if (r.deCache)
                    " (cache de respuesta real completa)"
                    else ""
            else "sin dato real: no se inventa senal",
            valor, umbral, r.consultadoEn,
            maxOf(0L, System.currentTimeMillis() -
                r.consultadoEn), r.ms, r.peticiones)

    /**
     * Informe completo fase 151. Fuentes en paralelo en
     * segundo plano, mismo simbolo compartido entre
     * graficas (una sola descarga en curso), fallos sin
     * cachear y con motivo visible. claveSoSo es la clave
     * gratuita que Dujani guardo en el catalogo, si la hay;
     * nunca se guarda ni se muestra aqui.
     */
    fun informe151(simboloBruto: String, indiceActiva: Int,
        claveSoSo: String? = null): Informe151 {
        val simbolo = simboloBruto.uppercase(Locale.US)
            .substringBefore("/").substringBefore("-").trim()
        val claveCurso = simbolo + "|" +
            if (claveSoSo.isNullOrBlank()) "sinclave"
            else "conclave"
        val futuro: Future<Informe151>
        synchronized(enCurso151) {
            val existente = enCurso151[claveCurso]
            if (existente != null && !existente.isDone)
                futuro = existente
            else {
                val pool = Executors.newSingleThreadExecutor()
                futuro = pool.submit(Callable {
                    try { construirInforme151(simbolo,
                        indiceActiva, claveSoSo) }
                    finally { pool.shutdown() }
                })
                enCurso151[claveCurso] = futuro
            }
        }
        val informe = runCatching { futuro.get() }
            .getOrElse {
                Informe151(simbolo, emptyList(),
                    listOf(Evidencia151("Fuentes externas",
                        Resultado151.CAIDA,
                        "error interno declarado: " +
                        it.javaClass.simpleName)),
                    System.currentTimeMillis(), 0, 0,
                    "sin respuesta real completa", null) }
        // Reapuntar a la vela activa de ESTA grafica.
        val reapuntado = informe.copy(senales =
            informe.senales.map {
                it.copy(indiceVela = indiceActiva) })
        ultimoInforme151 = reapuntado
        synchronized(diagnostico151) {
            diagnostico151.clear()
            diagnostico151 += reapuntado
                .textoCompleto151().lines()
                .filter { it.isNotBlank() }
        }
        return reapuntado
    }

    private fun construirInforme151(simbolo: String,
        indiceActiva: Int, claveSoSo: String?): Informe151 {
        val inicio = System.currentTimeMillis()
        if (simbolo.isBlank() || indiceActiva < 0)
            return Informe151(simbolo, emptyList(),
                emptyList(), inicio, 0, 0, null, null)
        val pool = Executors.newFixedThreadPool(4)
        try {
            val esEtf = simbolo == "BTC" || simbolo == "ETH"
            val fFarside = if (esEtf) pool.submit(Callable {
                pedir151("farside-$simbolo",
                    "https://farside.co.uk/" +
                    simbolo.lowercase(Locale.US) + "/",
                    valida = { parseFarside148(it) != null })
            }) else null
            val fSoSo = if (esEtf &&
                !claveSoSo.isNullOrBlank())
                pool.submit(Callable {
                    pedir151("sosovalue-$simbolo",
                        "https://openapi.sosovalue.com/" +
                        "openapi/v1/etfs/summary-history" +
                        "?symbol=$simbolo&country_code=US" +
                        "&limit=5",
                        cabeceras = mapOf(
                            "x-soso-api-key" to claveSoSo),
                        valida = {
                            parseSoSoValue151(it) != null })
                }) else null
            val fDeribit = if (esEtf) pool.submit(Callable {
                pedir151("deribit-$simbolo",
                    "https://www.deribit.com/api/v2/public/" +
                    "get_book_summary_by_currency?currency=" +
                    "$simbolo&kind=option",
                    valida = { parseDeribit148(it) != null })
            }) else null
            val inst = "$simbolo-USDT-SWAP"
            val fOkxF = pool.submit(Callable {
                pedir151("okx-funding-$simbolo",
                    "https://www.okx.com/api/v5/public/" +
                    "funding-rate?instId=$inst",
                    valida = {
                        parseOkxFunding148(it) != null }) })
            val fOkxOi = pool.submit(Callable {
                pedir151("okx-oi-$simbolo",
                    "https://www.okx.com/api/v5/public/" +
                    "open-interest?instId=$inst",
                    valida = { parseOkxOi148(it) != null }) })
            val fHl = pool.submit(Callable {
                pedir151("hyperliquid",
                    "https://api.hyperliquid.xyz/info",
                    cuerpoPost =
                        "{\"type\":\"metaAndAssetCtxs\"}",
                    valida = {
                        parseHyperliquid148(it, simbolo) !=
                            null }) })

            val evidencias = mutableListOf<Evidencia151>()
            val senales = mutableListOf<
                BotonesFlotantes130.SenalExterna130>()
            var peticiones = 0
            fun contar(r: Respuesta151) {
                peticiones += r.peticiones }

            // FONDOS/ETF: Farside o SoSoValue con clave.
            var fondosProximamente: String? = null
            if (esEtf) {
                val rF = fFarside!!.get(); contar(rF)
                val flujoF = rF.cuerpo?.let {
                    parseFarside148(it) }
                var flujo = flujoF
                var fuenteFlujo = "Farside Investors"
                var rFlujo = rF
                if (flujo == null && fSoSo != null) {
                    val rS = fSoSo.get(); contar(rS)
                    flujo = rS.cuerpo?.let {
                        parseSoSoValue151(it) }
                    if (flujo != null) {
                        fuenteFlujo = "SoSoValue"
                        rFlujo = rS
                    } else evidencias += evidenciaDe151(
                        "SoSoValue", rS,
                        "flujo neto diario publicado")
                } else if (fSoSo != null) {
                    contar(fSoSo.get())
                }
                if (flujo != null &&
                    abs(flujo.netoMillones) >= 1.0) {
                    val compra = flujo.netoMillones > 0
                    val segunda = "$fuenteFlujo " +
                        "${flujo.fecha} neto " +
                        "%.1f M USD".format(Locale.US,
                            flujo.netoMillones) +
                        " · hace " +
                        "${maxOf(0L, (System
                            .currentTimeMillis() -
                            rFlujo.consultadoEn) / 1000)} s"
                    senales += BotonesFlotantes130
                        .SenalExterna130(
                        if (compra) BotonesFlotantes130.Tipo
                            .FONDOS_ETF_COMPRA
                        else BotonesFlotantes130.Tipo
                            .FONDOS_ETF_VENTA,
                        indiceActiva,
                        "$fuenteFlujo flujo neto diario " +
                        "publicado ETF $simbolo " +
                        "${flujo.fecha} " +
                        "${flujo.netoMillones} M USD " +
                        "(no calculado desde tenencias)",
                        segunda)
                    evidencias += evidenciaDe151(
                        fuenteFlujo, rFlujo,
                        "flujo neto diario publicado completo",
                        "${flujo.fecha} neto " +
                        "${flujo.netoMillones} M USD",
                        "|1 M USD|")
                    if (fuenteFlujo != "Farside Investors")
                        evidencias += evidenciaDe151(
                            "Farside Investors", rF,
                            "flujo ETF")
                } else {
                    evidencias += evidenciaDe151(
                        "Farside Investors", rF,
                        "flujo ETF diario",
                        flujo?.let { "${it.fecha} neto " +
                            "${it.netoMillones} M USD" }
                            ?: "", "|1 M USD|",
                        neutro = flujo != null)
                    fondosProximamente =
                        "Farside " + rF.resultado.etiqueta +
                        " y ninguna fuente gratuita sin " +
                        "clave de la lista unificada publica " +
                        "el flujo diario completo BTC/ETH; " +
                        "las tenencias de un solo emisor " +
                        "(iShares, Bitwise, Grayscale, " +
                        "Fidelity) son dato incompleto y no " +
                        "se mezclan como flujo total"
                }
            }

            // DERIVADOS combinados con puntuacion declarada.
            val aportes = mutableListOf<Aporte151>()
            val detallesDeriv = mutableListOf<String>()
            if (esEtf) {
                val rD = fDeribit!!.get(); contar(rD)
                val ratio = rD.cuerpo?.let {
                    parseDeribit148(it) }
                if (ratio != null) {
                    val a = aporteDeribit151(ratio)
                    aportes += a; detallesDeriv +=
                        "Deribit ${a.detalle} puntos " +
                        "%.2f".format(Locale.US, a.puntos)
                    evidencias += evidenciaDe151("Deribit",
                        rD, "opciones call/put OI",
                        "ratio %.2f".format(Locale.US, ratio),
                        "1,15 / 0,87",
                        neutro = abs(a.puntos) < 1.0)
                } else evidencias += evidenciaDe151(
                    "Deribit", rD, "opciones call/put OI")
            }
            val rOkxF = fOkxF.get(); contar(rOkxF)
            val rOkxOi = fOkxOi.get(); contar(rOkxOi)
            val fundingOkx = rOkxF.cuerpo?.let {
                parseOkxFunding148(it) }
            val oiOkx = rOkxOi.cuerpo?.let {
                parseOkxOi148(it) }
            if (fundingOkx != null && (oiOkx ?: 0.0) > 0) {
                val anterior = synchronized(oiAnterior151) {
                    val a = oiAnterior151["okx-$simbolo"]
                    oiAnterior151["okx-$simbolo"] = oiOkx!!
                    a }
                val a = aporteFunding151("OKX", fundingOkx,
                    0.0001, oiOkx, anterior)
                aportes += a; detallesDeriv +=
                    "OKX ${a.detalle} OI USD $oiOkx puntos " +
                    "%.2f".format(Locale.US, a.puntos)
                evidencias += evidenciaDe151("OKX", rOkxF,
                    "perpetuo funding + OI real",
                    "funding $fundingOkx OI USD $oiOkx",
                    "|0,0001|", neutro = abs(a.puntos) < 1.0)
            } else {
                evidencias += evidenciaDe151("OKX", rOkxF,
                    "perpetuo funding")
                if (rOkxOi.resultado !=
                    Resultado151.RESPONDIO)
                    evidencias += evidenciaDe151("OKX OI",
                        rOkxOi, "interes abierto")
            }
            val rHl = fHl.get(); contar(rHl)
            val hl = rHl.cuerpo?.let {
                parseHyperliquid148(it, simbolo) }
            if (hl != null && hl.second > 0) {
                val anterior = synchronized(oiAnterior151) {
                    val a = oiAnterior151["hl-$simbolo"]
                    oiAnterior151["hl-$simbolo"] = hl.second
                    a }
                val a = aporteFunding151("Hyperliquid",
                    hl.first, 0.00005, hl.second, anterior)
                aportes += a; detallesDeriv +=
                    "Hyperliquid ${a.detalle} OI ${hl.second}" +
                    " puntos %.2f".format(Locale.US, a.puntos)
                evidencias += evidenciaDe151("Hyperliquid",
                    rHl, "perpetuo POST metaAndAssetCtxs " +
                    "funding/h + OI real",
                    "funding/h ${hl.first} OI ${hl.second}",
                    "|0,00005|/h",
                    neutro = abs(a.puntos) < 1.0)
            } else evidencias += evidenciaDe151(
                "Hyperliquid", rHl,
                "perpetuo POST metaAndAssetCtxs")

            val puntuacion = puntuacionDerivados151(aportes)
            if (puntuacion != null &&
                abs(puntuacion) >= 1.0) {
                val compra = puntuacion > 0
                val fuentes = aportes.joinToString("+") {
                    it.fuente }
                senales += BotonesFlotantes130
                    .SenalExterna130(
                    if (compra) BotonesFlotantes130.Tipo
                        .DERIVADOS_COMPRA
                    else BotonesFlotantes130.Tipo
                        .DERIVADOS_VENTA,
                    indiceActiva,
                    "presion " + (if (compra) "compradora"
                        else "vendedora") +
                        " probable puntuacion " +
                        "%.2f".format(Locale.US, puntuacion) +
                        " umbral |1,00|: " +
                        detallesDeriv.joinToString(" + "),
                    "$fuentes puntuacion " +
                        "%.2f".format(Locale.US, puntuacion) +
                        " probable · hace 0 s")
            }
            return Informe151(simbolo, senales, evidencias,
                inicio, peticiones,
                System.currentTimeMillis() - inicio,
                fondosProximamente, puntuacion)
        } finally { pool.shutdown() }
    }

    /** Compatibilidad fase 148: solo senales. */
    fun senales148(simboloBruto: String, indiceActiva: Int):
        List<BotonesFlotantes130.SenalExterna130> =
        informe151(simboloBruto, indiceActiva).senales
}
