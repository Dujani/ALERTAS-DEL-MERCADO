// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.apis

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Fase 55: Administracion de APIs universal en Ajustes.
 * Identificacion (id, categoria, host, tipo de acceso),
 * verificacion real por HTTP con latencia y codigo, seguridad
 * (claves cifradas AES-256-GCM + Keystore en BovedaProveedores,
 * solo enmascaradas, borrables) y monitoreo (estado, ultima
 * comprobacion y resumen). Diseno industrial de la app:
 * placas, relieve y colores. Sin clave donde la API la pide:
 * PRÓXIMAMENTE rojo, sin fingir verificacion de autenticacion.
 */
object CatalogoApis {
    data class Api55(
        val id: String, val nombre: String, val categoria: String,
        val urlVerificacion: String, val pideClave: Boolean,
        val docs: String, val aporta: String,
        // Fase 151: acceso real separado (publico sin
        // clave contra clave de cuenta/ordenes bloqueadas).
        val detalleAcceso151: String = ""
    ) {
        val host: String get() = runCatching { URL(urlVerificacion).host }
            .getOrDefault(urlVerificacion)
        val acceso: String get() = if (pideClave) "CON CLAVE API" else "PUBLICA"
    }

    val catalogo: List<Api55> = listOf(
        Api55("kraken", "Kraken", "Precios", "https://api.kraken.com/0/public/Time", false, "https://docs.kraken.com/rest/", "BTC ETH XRP XLM HBAR SOL"),
        Api55("yahoo", "Yahoo Finance", "Mercados", "https://query1.finance.yahoo.com/v8/finance/chart/%5EGSPC?range=1d&interval=1d", false, "https://finance.yahoo.com/", "Indices, oro, forex, acciones"),
        Api55("alternative", "Alternative.me", "Sentimiento", "https://api.alternative.me/fng/?limit=1", false, "https://alternative.me/crypto/fear-and-greed-index/", "Miedo / codicia 0-100"),
        Api55("coingecko", "CoinGecko", "Precios", "https://api.coingecko.com/api/v3/ping", false, "https://docs.coingecko.com/", "Precios y mercado global"),
        Api55("binance", "Binance", "Exchanges", "https://api.binance.com/api/v3/ping", false, "https://developers.binance.com/docs", "Datos publicos sin clave; clave solo para cuenta u ordenes, bloqueadas sin ejecutor real"),
        Api55("bitget", "Bitget", "Exchanges", "https://api.bitget.com/api/v2/public/time", true, "https://www.bitget.com/api-doc/common/intro", "Auto Trading y mercado"),
        Api55("bybit", "Bybit", "Exchanges", "https://api.bybit.com/v5/market/time", false, "https://bybit-exchange.github.io/docs/v5/intro", "Datos publicos sin clave; clave solo para cuenta u ordenes, bloqueadas sin ejecutor real"),
        Api55("bitso", "Bitso", "Exchanges", "https://api.bitso.com/v3/ticker/?book=btc_usd", true, "https://bitso.com/api_info", "Auto Trading Mexico"),
        Api55("arkham", "Arkham Intelligence", "Ballenas", "https://arkhamintelligence.com/", true, "https://arkhamintelligence.com/", "Entidades y billeteras"),
        Api55("nansen", "Nansen", "Ballenas", "https://nansen.ai/", true, "https://docs.nansen.ai/", "Smart money"),
        Api55("whalealert", "Whale Alert", "Ballenas", "https://whale-alert.io/", true, "https://docs.whale-alert.io/", "Transferencias grandes"),
        Api55("lookonchain", "Lookonchain", "Ballenas", "https://lookonchain.com/", true, "https://lookonchain.com/", "Movimientos on-chain"),
        Api55("glassnode", "Glassnode", "On-chain", "https://glassnode.com/", true, "https://docs.glassnode.com/", "Metricas on-chain y ETF"),
        Api55("cryptoquant", "CryptoQuant", "On-chain", "https://cryptoquant.com/", true, "https://cryptoquant.com/docs", "Flujos de exchanges"),
        Api55("santiment", "Santiment", "Sentimiento", "https://santiment.net/", true, "https://academy.santiment.net/sanapi/", "Sentimiento social"),
        Api55("coinglass", "CoinGlass", "Derivados", "https://coinglass.com/", true, "https://docs.coinglass.com/", "Derivados y flujo ETF"),
        Api55("dune", "Dune", "On-chain", "https://dune.com/", true, "https://docs.dune.com/", "Consultas on-chain"),
        Api55("bubblemaps", "Bubblemaps", "On-chain", "https://bubblemaps.io/", true, "https://bubblemaps.io/", "Mapa de holders"),
        Api55("defillama", "DefiLlama", "DeFi", "https://api.llama.fi/v2/chains", false, "https://defillama.com/docs/api", "TVL y cadenas"),
        Api55("etherscan", "Etherscan", "Exploradores", "https://etherscan.io/", true, "https://docs.etherscan.io/", "Ethereum"),
        Api55("solscan", "Solscan", "Exploradores", "https://solscan.io/", true, "https://solscan.io/apis", "Solana"),
        Api55("mempool", "mempool.space", "Exploradores", "https://mempool.space/api/blocks/tip/height", false, "https://mempool.space/docs/api/rest", "Bitcoin"),
        Api55("tronscan", "Tronscan", "Exploradores", "https://tronscan.org/", true, "https://docs.tronscan.org/", "Tron"),
        Api55("bscscan", "BscScan", "Exploradores", "https://bscscan.com/", true, "https://docs.bscscan.com/", "BNB Chain"),
        Api55("basescan", "Basescan", "Exploradores", "https://basescan.org/", true, "https://docs.basescan.org/", "Base"),
        Api55("arbiscan", "Arbiscan", "Exploradores", "https://arbiscan.io/", true, "https://docs.arbiscan.io/", "Arbitrum"),
        Api55("hypurrscan", "Hypurrscan", "Exploradores", "https://hypurrscan.io/", true, "https://hypurrscan.io/", "Hyperliquid"),
        Api55("sosovalue", "SoSoValue", "Flujo ETF", "https://openapi.sosovalue.com/openapi/v1/etfs/summary-history?symbol=BTC&country_code=US&limit=1", true, "https://sosovalue.com/developer/docs", "Flujo ETF neto diario; clave gratuita oficial plan Free 10.000 llamadas/mes sin tarjeta"),
        Api55("farside", "Farside Investors", "Flujo ETF", "https://farside.co.uk/btc/", false, "https://farside.co.uk/btc/", "ETF BTC y ETH; puede bloquear por Cloudflare (403 verificado 2026-12-25)"),
        // Fase 148: resto de la lista unificada de Dujani que
        // aun no estaba; sin repetir las ya implementadas.
        // Acceso real declarado: publica sin clave o con
        // clave/pago (PRÓXIMAMENTE, sin fingir datos).
        Api55("bloomberg-etf", "Bloomberg ETF", "Flujo ETF", "https://www.bloomberg.com/etfs", true, "https://www.bloomberg.com/professional/products/data/", "ETF institucional"),
        Api55("etfcom", "ETF.com", "Flujo ETF", "https://www.etf.com/", true, "https://www.etf.com/", "ETF y flujos"),
        Api55("vettafi", "VettaFi", "Flujo ETF", "https://vettafi.com/", true, "https://vettafi.com/", "ETF y flujos"),
        Api55("nasdaq", "Nasdaq", "Mercados", "https://api.nasdaq.com/api/quote/list-type/nasdaq100", true, "https://www.nasdaq.com/market-activity", "Acciones y ETF"),
        Api55("nyse", "NYSE", "Mercados", "https://www.nyse.com/", true, "https://www.nyse.com/data-insights", "Acciones y ETF"),
        Api55("ishares", "iShares", "Flujo ETF", "https://www.ishares.com/", false, "https://www.ishares.com/", "Tenencias ETF BlackRock"),
        Api55("vanguard", "Vanguard", "Flujo ETF", "https://investor.vanguard.com/", false, "https://investor.vanguard.com/", "Tenencias ETF Vanguard"),
        Api55("cme", "CME", "Derivados", "https://www.cmegroup.com/", true, "https://www.cmegroup.com/market-data.html", "Futuros y opciones"),
        Api55("deribit", "Deribit", "Derivados", "https://www.deribit.com/api/v2/public/get_time", false, "https://docs.deribit.com/", "Opciones BTC ETH OI"),
        Api55("occ", "OCC", "Derivados", "https://www.theocc.com/", true, "https://www.theocc.com/Market-Data", "Opciones bolsa"),
        Api55("kaiko", "Kaiko", "Precios", "https://www.kaiko.com/", true, "https://docs.kaiko.com/", "Datos institucionales"),
        Api55("coinshares", "CoinShares", "Flujo ETF", "https://coinshares.com/", false, "https://coinshares.com/insights/", "Flujos ETP cripto"),
        Api55("bitwise", "Bitwise", "Flujo ETF", "https://bitwiseinvestments.com/", false, "https://bitwiseinvestments.com/", "ETF BITB tenencias"),
        Api55("grayscale", "Grayscale", "Flujo ETF", "https://grayscale.com/", false, "https://grayscale.com/crypto-products/", "ETF GBTC tenencias"),
        Api55("fidelity", "Fidelity", "Flujo ETF", "https://www.fidelity.com/", false, "https://www.fidelity.com/etfs/overview", "ETF FBTC tenencias"),
        Api55("blackrock", "BlackRock", "Flujo ETF", "https://www.blackrock.com/", false, "https://www.blackrock.com/tools/hackathon/performance", "ETF IBIT tenencias"),
        Api55("sec-edgar", "SEC EDGAR", "Institucional", "https://data.sec.gov/submissions/CIK0000320193.json", false, "https://www.sec.gov/edgar/search/", "8-K y resultados XBRL oficiales en Noticias y ficha del activo desde la fase 155 con identificacion dedicada cifrada; no alimenta mini ventanas"),
        Api55("finra", "FINRA", "Institucional", "https://www.finra.org/", true, "https://www.finra.org/finra-data", "Volumen OTC y cortos"),
        Api55("cboe", "Cboe", "Derivados", "https://www.cboe.com/", true, "https://www.cboe.com/market_data_services/", "Opciones y VIX"),
        Api55("nasdaq-trader", "Nasdaq Trader", "Mercados", "https://www.nasdaqtrader.com/dynamic/SymDir/nasdaqlisted.txt", false, "https://www.nasdaqtrader.com/Trader.aspx?id=DailyMarketSummary", "Directorios publicos de simbolos nasdaqlisted.txt y otherlisted.txt sin clave verificados respondiendo 200 el 2026-12-25; universo de acciones del escaner de setups fase 153, cotizacion de las fuentes reales existentes; tiempo real de pago no usado", "Directorios publicos sin clave; el tiempo real de Nasdaq Trader es de pago y no se usa ni se promete"),
        Api55("nyse-taq", "NYSE TAQ", "Mercados", "https://www.nyse.com/market-data", true, "https://www.nyse.com/market-data", "Trades y quotes"),
        Api55("tiingo", "Tiingo", "Precios", "https://api.tiingo.com/", true, "https://www.tiingo.com/documentation/general/overview", "Precios y noticias"),
        Api55("polygon", "Polygon", "Precios", "https://api.polygon.io/", true, "https://polygon.io/docs", "Acciones opciones cripto"),
        Api55("alphavantage", "Alpha Vantage", "Precios", "https://www.alphavantage.co/", true, "https://www.alphavantage.co/documentation/", "Precios e indicadores"),
        Api55("okx", "OKX", "Derivados", "https://www.okx.com/api/v5/public/time", false, "https://www.okx.com/docs-v5/en/", "Perpetuos funding OI"),
        Api55("hyperliquid", "Hyperliquid", "Derivados", "https://api.hyperliquid.xyz/info", false, "https://hyperliquid.gitbook.io/hyperliquid-docs/for-developers/api/info-endpoint", "Perpetuos funding OI; verificacion por POST metaAndAssetCtxs, con GET responde 405"),
        Api55("laevitas", "Laevitas", "Derivados", "https://laevitas.ch/", true, "https://laevitas.ch/", "Opciones cripto"),
        Api55("velo", "Velo Data", "Derivados", "https://velo.xyz/", true, "https://velo.xyz/", "Derivados y flujos"),
        Api55("blockchaincom", "Blockchain.com", "Exploradores", "https://api.blockchain.info/stats", false, "https://www.blockchain.com/explorer/api", "Bitcoin bloques y stats"),
        Api55("firebase", "Firebase FCM", "Notificaciones", "https://fcm.googleapis.com/", true, "https://firebase.google.com/docs/cloud-messaging", "Push con app cerrada"),
        Api55("ia-online", "IA Online", "Inteligencia Artificial", "https://api.openai.com/v1/models", true, "https://platform.openai.com/docs", "Proveedor IA con tu clave"),
        Api55("servidor", "Servidor propio", "Servidor 24/7", "https://localhost/", true, "", "Backend Casa o Rentado")
    )

    private const val PREFS = "apis55_monitor"
    private const val PREFS_CUSTOM = "apis55_personalizadas"

    fun esHttpsValida(url: String): Boolean =
        runCatching { val u = URL(url.trim()); u.protocol == "https" && u.host.isNotBlank() }
            .getOrDefault(false)

    fun personalizadas(ctx: Context): List<Api55> {
        val texto = ctx.getSharedPreferences(PREFS_CUSTOM, Context.MODE_PRIVATE)
            .getString("lista", "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(texto)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                Api55(o.getString("id"), o.getString("nombre"), "Personalizadas",
                    o.getString("url"), o.optBoolean("pideClave", true),
                    o.optString("url"), "API agregada por ti")
            }
        }.getOrDefault(emptyList())
    }

    fun agregarPersonalizada(ctx: Context, nombre: String, url: String): String? {
        if (nombre.isBlank()) return "Escribe el nombre de la API"
        if (!esHttpsValida(url)) return "La URL debe ser https valida"
        val id = "custom-" + nombre.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "-").trim('-')
        if (id == "custom-") return "Nombre no valido"
        val actuales = personalizadas(ctx).filter { it.id != id } +
            Api55(id, nombre.trim(), "Personalizadas", url.trim(), true, url.trim(), "")
        val arr = JSONArray()
        actuales.forEach { a -> arr.put(JSONObject()
            .put("id", a.id).put("nombre", a.nombre).put("url", a.urlVerificacion)
            .put("pideClave", a.pideClave)) }
        ctx.getSharedPreferences(PREFS_CUSTOM, Context.MODE_PRIVATE)
            .edit().putString("lista", arr.toString()).apply()
        return null
    }

    fun borrarPersonalizada(ctx: Context, id: String) {
        val restantes = personalizadas(ctx).filter { it.id != id }
        val arr = JSONArray()
        restantes.forEach { a -> arr.put(JSONObject()
            .put("id", a.id).put("nombre", a.nombre).put("url", a.urlVerificacion)
            .put("pideClave", a.pideClave)) }
        ctx.getSharedPreferences(PREFS_CUSTOM, Context.MODE_PRIVATE)
            .edit().putString("lista", arr.toString()).apply()
        BovedaProveedores.borrar(ctx, id)
    }

    data class Estado55(val ok: Boolean, val codigo: Int, val ms: Long,
                        val en: Long, val detalle: String)

    fun estadoGuardado(ctx: Context, id: String): Estado55? {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!p.contains("$id.en")) return null
        return Estado55(p.getBoolean("$id.ok", false), p.getInt("$id.codigo", 0),
            p.getLong("$id.ms", 0), p.getLong("$id.en", 0),
            p.getString("$id.detalle", "") ?: "")
    }

    /** Fase 151: verificacion con la clase de peticion
     *  que cada fuente exige de verdad (Hyperliquid POST
     *  metaAndAssetCtxs; con GET daba 405 y falso no
     *  alcanzable), clasificacion uniforme (respondio,
     *  bloqueo, limite, tiempo agotado, pide clave o
     *  caida), reintento corto antes de declarar no
     *  alcanzable una fuente publica y resultado desde la
     *  red del telefono en ese momento. No afirma que la
     *  clave sea valida. */
    fun verificar(ctx: Context, api: Api55): Estado55 {
        val inicio = System.currentTimeMillis()
        val clave = BovedaProveedores.leer(ctx, api.id)
        val (resultado, codigo, intentos) =
            FuentesExternas148.reintentar151 { _ ->
                try {
                    val con = URL(api.urlVerificacion)
                        .openConnection() as HttpURLConnection
                    con.connectTimeout = 8000
                    con.readTimeout = 8000
                    con.setRequestProperty("User-Agent",
                        "FENXI/1.5.5 (Android)")
                    if (api.id == "hyperliquid") {
                        con.requestMethod = "POST"
                        con.doOutput = true
                        con.setRequestProperty("Content-Type",
                            "application/json")
                        con.outputStream.use { it.write(
                            "{\"type\":\"metaAndAssetCtxs\"}"
                                .toByteArray()) }
                    } else con.requestMethod = "GET"
                    if (api.id == "sosovalue" &&
                        !clave.isNullOrBlank())
                        con.setRequestProperty(
                            "x-soso-api-key", clave)
                    if (api.id == "sec-edgar")
                        con.setRequestProperty("User-Agent",
                            "FENXI contacto en repositorio " +
                            "Dujani/FENXI")
                    val cod = con.responseCode
                    val cuerpo = runCatching {
                        (if (cod in 200..399) con.inputStream
                         else con.errorStream)
                            ?.bufferedReader()
                            ?.use { it.readText() } }
                        .getOrNull()
                    con.disconnect()
                    FuentesExternas148.clasificarHttp151(
                        cod, cuerpo) to cod
                } catch (e: Exception) {
                    FuentesExternas148
                        .clasificarExcepcion151(e) to 0
                }
            }
        val ok = resultado ==
            FuentesExternas148.Resultado151.RESPONDIO
        val detalle = resultado.etiqueta +
            " · $intentos intento(s) · desde la red del " +
            "telefono en ese momento" +
            if (api.id == "hyperliquid")
                " · POST metaAndAssetCtxs" else ""
        val estado = Estado55(ok, codigo ?: 0,
            System.currentTimeMillis() - inicio,
            System.currentTimeMillis(), detalle)
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("${api.id}.ok", estado.ok)
            .putInt("${api.id}.codigo", estado.codigo)
            .putLong("${api.id}.ms", estado.ms)
            .putLong("${api.id}.en", estado.en)
            .putString("${api.id}.detalle", estado.detalle)
            .apply()
        return estado
    }

    data class Deteccion55(
        val api: Api55?, val confianza: Int, val metodo: String,
        val detalle: String, val hostDetectado: String = ""
    )

    /** Deteccion universal local, compartida por ambos administradores
     *  (sin tercer modulo): reconoce por host oficial, por nombre y,
     *  con confianza baja declarada, por prefijo conocido de clave.
     *  Nunca envia la clave a ningun servicio ni la guarda: detectar
     *  no almacena nada. Lo no reconocido queda proveedor desconocido. */
    fun detectarUniversal(entrada: String,
                          extras: List<Api55> = emptyList()): Deteccion55 {
        val texto = entrada.trim()
        if (texto.isBlank())
            return Deteccion55(null, 0, "SIN ENTRADA", "Pega una URL, un nombre o una clave")
        val todas = catalogo + extras
        val host = runCatching {
            val conEsquema = if (texto.contains("://")) texto else "https://$texto"
            URL(conEsquema).host.lowercase(Locale.US)
        }.getOrDefault("")
        fun hostDe(url: String) = runCatching {
            URL(url).host.lowercase(Locale.US) }.getOrDefault("")
        if (host.isNotBlank() && host.contains(".")) {
            val porHost = todas.firstOrNull { api ->
                listOf(api.host, hostDe(api.docs)).any { h ->
                    h.isNotBlank() && (host == h || host.endsWith(".$h") ||
                        h.endsWith(".$host")) } }
            if (porHost != null) return Deteccion55(porHost, 95, "HOST OFICIAL",
                "${porHost.categoria} · ${porHost.acceso} · ${porHost.aporta}", host)
        }
        val porNombre = todas.firstOrNull { api ->
            texto.equals(api.nombre, true) || texto.equals(api.id, true) ||
                api.nombre.contains(texto, true) && texto.length >= 4 }
        if (porNombre != null) return Deteccion55(porNombre, 85, "NOMBRE",
            "${porNombre.categoria} · ${porNombre.host} · ${porNombre.acceso}", host)
        val prefijos = listOf(
            "sk-" to "ia-online", "AIza" to "firebase")
        prefijos.firstOrNull { texto.startsWith(it.first) }?.let { (_, id) ->
            val api = todas.firstOrNull { it.id == id }
            if (api != null) return Deteccion55(api, 40, "PREFIJO DE CLAVE",
                "Solo por el formato: confianza baja, confirma el proveedor " +
                "antes de guardar. La clave no se envio ni se guardo.", host)
        }
        return if (host.isNotBlank() && host.contains("."))
            Deteccion55(null, 20, "PROVEEDOR DESCONOCIDO",
                "Host $host no esta en el catalogo: puedes agregarlo como " +
                "API personalizada HTTPS con cifrado individual.", host)
        else Deteccion55(null, 0, "PROVEEDOR DESCONOCIDO",
            "No se reconoce: pais y proveedor no verificados, sin inventar.")
    }

    fun hora(en: Long): String =
        SimpleDateFormat("dd/MM HH:mm", Locale("es", "MX")).format(Date(en))
}

@Composable
fun PanelApis55() {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var filtro by remember { mutableStateOf("TODAS") }
    var busqueda by remember { mutableStateOf("") }
    var abierta by remember { mutableStateOf<String?>(null) }
    var clave by remember { mutableStateOf("") }
    var verificando by remember { mutableStateOf<String?>(null) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var nombreNueva by remember { mutableStateOf("") }
    var urlNueva by remember { mutableStateOf("") }

    val todas = remember(tick) { CatalogoApis.catalogo + CatalogoApis.personalizadas(ctx) }
    val categorias = listOf("TODAS") + todas.map { it.categoria }.distinct()
    val visibles = todas.filter {
        (filtro == "TODAS" || it.categoria == filtro) &&
            (busqueda.isBlank() || it.nombre.contains(busqueda, true) ||
                it.categoria.contains(busqueda, true) || it.host.contains(busqueda, true))
    }
    val conClave = todas.count { BovedaProveedores.leer(ctx, it.id) != null }
    val verificadas = todas.count { CatalogoApis.estadoGuardado(ctx, it.id)?.ok == true }
    val conError = todas.count {
        CatalogoApis.estadoGuardado(ctx, it.id)?.let { e -> !e.ok } == true }

    Placa43(Modifier.fillMaxWidth()) { Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoIndustrial55(Icons.Filled.Api)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text("ADMINISTRACIÓN DE APIs", color = Crema42, fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text("UNIVERSAL · IDENTIFICACIÓN · VERIFICACIÓN · SEGURIDAD · MONITOREO",
                    color = Suave43, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Chip43("${todas.size} APIs", elegido = true, modifier = Modifier.weight(1f))
            Chip43("$conClave CON CLAVE", modifier = Modifier.weight(1f))
            Chip43("$verificadas OK", modifier = Modifier.weight(1f))
            Chip43("$conError ERROR", color = Rojo43, modifier = Modifier.weight(1f))
        }
        Text("CIFRADO INDIVIDUAL POR API: AES-256-GCM CON LLAVE PROPIA EN KEYSTORE, " +
            "ENMASCARADAS. LA VERIFICACIÓN MIDE ALCANCE HTTP, LATENCIA Y CÓDIGO; " +
            "NO AFIRMA QUE UNA CLAVE SEA VÁLIDA. CADA FUENTE SE VERIFICA CON SU PETICION REAL (HYPERLIQUID POST) Y EL RESULTADO ES DESDE LA RED DE TU TELEFONO EN ESE MOMENTO: RESPONDIO, BLOQUEO, LIMITE, TIEMPO AGOTADO, PIDE CLAVE O CAIDA.",
            color = Suave43, fontSize = 11.sp)
        Boton43(if (verificando == "TODAS") "VERIFICANDO…" else "VERIFICAR TODAS") {
            if (verificando == null) {
                verificando = "TODAS"
                alcance.launch {
                    withContext(Dispatchers.IO) {
                        todas.forEach { CatalogoApis.verificar(ctx, it) } }
                    verificando = null; tick++
                    mensaje = "Verificacion terminada"
                }
            }
        }
        mensaje?.let { Text(it.uppercase(), color = Ambar41,
            fontWeight = FontWeight.Bold, fontSize = 12.sp) }
    } }

    DeteccionUniversalApis55(todas) { d ->
        if (d.api != null) { abierta = d.api.id; filtro = "TODAS"; busqueda = "" }
        else if (d.hostDetectado.isNotBlank()) {
            nombreNueva = d.hostDetectado
            urlNueva = "https://" + d.hostDetectado + "/"
            mensaje = "Completa y agrega la API personalizada"
        }
    }
    Campo52(busqueda, { busqueda = it }, "BUSCAR API, CATEGORÍA U HOST")
    categorias.chunked(3).forEach { fila ->
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            fila.forEach { c ->
                Chip43(c.uppercase(), elegido = filtro == c,
                    modifier = Modifier.weight(1f)) { filtro = c }
            }
            repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
        }
    }

    visibles.forEach { api ->
        val guardada = BovedaProveedores.enmascarada(ctx, api.id)
        val estado = CatalogoApis.estadoGuardado(ctx, api.id)
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoIndustrial55(Icons.Filled.Api, 46)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(api.nombre.uppercase(), color = Crema42, fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    Text("${api.categoria.uppercase()} · ${api.host} · ${api.acceso}",
                        color = Suave43, fontSize = 10.sp, maxLines = 2)
                    Text(when {
                            api.pideClave && guardada == null ->
                                "PRÓXIMAMENTE · FALTA TU CLAVE API"
                            guardada != null -> "CLAVE GUARDADA $guardada · CIFRADO " +
                                if (BovedaProveedores.tieneCifradoIndividual(api.id))
                                    "INDIVIDUAL" else "ANTERIOR, SE MIGRA AL GUARDAR"
                            else -> "SIN CLAVE · API PUBLICA"
                        },
                        color = if (api.pideClave && guardada == null) Rojo43 else Ambar41,
                        fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    Text(if (estado == null) "MONITOREO: SIN VERIFICAR TODAVIA"
                        else "MONITOREO: ${estado.detalle} · HTTP ${estado.codigo} · " +
                            "${estado.ms} MS · ${CatalogoApis.hora(estado.en)}",
                        color = if (estado?.ok == true) Verde43
                            else if (estado == null) Suave43 else Rojo43,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Chip43(if (abierta == api.id) "CERRAR" else "VER",
                    elegido = abierta == api.id) {
                    abierta = if (abierta == api.id) null else api.id; clave = "" }
            }
            if (abierta == api.id) {
                Spacer(Modifier.height(8.dp))
                Text("IDENTIFICACIÓN: ${api.id} · ${api.aporta}".uppercase(),
                    color = Suave43, fontSize = 11.sp)
                Text(api.urlVerificacion, color = Suave43, fontSize = 10.sp)
                if (api.pideClave) {
                    Campo52(clave, { clave = it },
                        "CLAVE API DE ${api.nombre.uppercase()}", secreto = true)
                }
                Botones52(listOf(
                    (if (verificando == api.id) "VERIFICANDO…" else "VERIFICAR") to {
                        if (verificando == null) {
                            verificando = api.id
                            alcance.launch {
                                withContext(Dispatchers.IO) {
                                    CatalogoApis.verificar(ctx, api) }
                                verificando = null; tick++
                            }
                        } },
                    "DOCS / LINK" to {
                        if (api.docs.isNotBlank()) runCatching {
                            ctx.startActivity(Intent(Intent.ACTION_VIEW,
                                Uri.parse(api.docs))) } },
                    "GUARDAR CLAVE" to {
                        if (clave.isNotBlank()) {
                            BovedaProveedores.guardar(ctx, api.id, clave)
                            clave = ""; tick++; mensaje = "Clave guardada cifrada"
                        } else mensaje = "Escribe la clave primero" },
                    "BORRAR CLAVE" to {
                        BovedaProveedores.borrar(ctx, api.id); tick++
                        mensaje = "Clave borrada" }
                ))
                if (api.categoria == "Personalizadas") {
                    Chip43("ELIMINAR API PERSONALIZADA", color = Rojo43,
                        modifier = Modifier.fillMaxWidth()) {
                        CatalogoApis.borrarPersonalizada(ctx, api.id)
                        abierta = null; tick++ }
                }
            }
        } }
    }
    if (visibles.isEmpty())
        Text("NINGUNA API COINCIDE CON EL FILTRO.", color = Rojo43,
            fontWeight = FontWeight.Bold)

    Placa43(Modifier.fillMaxWidth()) { Column {
        Text("AGREGAR API PERSONALIZADA", color = Crema42,
            fontWeight = FontWeight.ExtraBold)
        Text("UNIVERSAL: CUALQUIER API HTTPS, CON CLAVE CIFRADA Y MONITOREO.",
            color = Suave43, fontSize = 11.sp)
        Campo52(nombreNueva, { nombreNueva = it }, "NOMBRE DE LA API")
        Campo52(urlNueva, { urlNueva = it }, "URL HTTPS DE VERIFICACIÓN")
        Boton43("AGREGAR API") {
            val error = CatalogoApis.agregarPersonalizada(ctx, nombreNueva, urlNueva)
            mensaje = error ?: "API agregada"
            if (error == null) { nombreNueva = ""; urlNueva = ""; tick++ }
        }
    } }
}


/** Deteccion universal industrial, la misma en Administracion de
 *  APIs y en Administrador de APIs Gratuitas: sin tercer modulo. */
@Composable
fun DeteccionUniversalApis55(
    extras: List<CatalogoApis.Api55>,
    alElegir: (CatalogoApis.Deteccion55) -> Unit
) {
    var entrada by remember { mutableStateOf("") }
    var deteccion by remember { mutableStateOf<CatalogoApis.Deteccion55?>(null) }
    Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoIndustrial55(Icons.Filled.Api, 46)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("DETECCIÓN UNIVERSAL", color = Crema42, fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text("URL, NOMBRE O CLAVE · LOCAL, SIN ENVIAR NI GUARDAR LA CLAVE",
                    color = Suave43, fontSize = 10.sp)
            }
        }
        Campo52(entrada, { entrada = it },
            "PEGA URL, NOMBRE DEL PROVEEDOR O CLAVE", secreto = false)
        Boton43("DETECTAR PROVEEDOR") {
            deteccion = CatalogoApis.detectarUniversal(entrada, extras)
            entrada = ""
        }
        deteccion?.let { d ->
            val api = d.api
            Text(
                if (api != null) "${api.nombre.uppercase()} · ${d.metodo}"
                else d.metodo,
                color = if (api != null) Verde43 else Rojo43,
                fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            Text(d.detalle.uppercase(), color = Suave43, fontSize = 11.sp)
            if (api != null) Text(
                "GRATUIDAD: ${ApisGratuitasCore.gratuidad(api).first.etiqueta} · " +
                "CIFRADO INDIVIDUAL AES-256-GCM CON LLAVE PROPIA EN KEYSTORE",
                color = Ambar41, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("CONFIANZA ${d.confianza} %", color = Suave43, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }
            Barra43(d.confianza / 100f,
                if (d.confianza >= 80) Verde43
                else if (d.confianza >= 40) Ambar41 else Rojo43, alto = 14)
            Boton43(if (api != null) "ABRIR EN EL ADMINISTRADOR"
                    else "AGREGAR COMO PERSONALIZADA") { alElegir(d) }
        }
    } }
}
