// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ajustes

import com.dujani.fenxi.*
import com.dujani.fenxi.actualizacion.*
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
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Fase 104: INVITAME UNA CARINOSA en Ajustes, fiel a la imagen
 * de ejemplo aprobada (zorro de nueve colas recortado tal cual
 * de esa imagen, placas industriales, contorno turquesa y
 * naranja). Donativo voluntario: no quita ni bloquea ninguna
 * funcion a quien no done. Solo cripto (todo llega a Binance)
 * y PayPal, no Play Store.
 *
 * Sin inventar: la direccion/enlace de Binance y el enlace de
 * PayPal los configura Dujani en el propio apartado y quedan
 * guardados en el telefono; sin configurar, PRÓXIMAMENTE en
 * rojo con el motivo. La conversion usa tasas reales de
 * Moneda56 y precio real de la criptomoneda (cotizacion de la
 * app o CoinGecko); sin tasa o sin precio se declara. La meta
 * suma solo donativos confirmados registrados tras verlos en
 * Binance o PayPal; nunca se inventan donativos.
 */
object Carinosa104 {
    const val PREFS = "carinosa104"
    val montosRapidos = listOf(20, 50, 100, 200)

    /** monto en divisa -> cantidad de criptomoneda, o null sin datos. */
    fun convertir(monto: Double, tasaDivisaDesdeUsd: Double?,
                  precioCriptoUsd: Double?): Double? {
        if (monto <= 0 || tasaDivisaDesdeUsd == null ||
            tasaDivisaDesdeUsd <= 0 || precioCriptoUsd == null ||
            precioCriptoUsd <= 0) return null
        return (monto / tasaDivisaDesdeUsd) / precioCriptoUsd
    }

    /** Convierte entre divisas con tasas reales desde USD. */
    fun convertirDivisa(monto: Double, tasaOrigen: Double?,
                        tasaDestino: Double?): Double? {
        if (monto <= 0 || tasaOrigen == null || tasaOrigen <= 0 ||
            tasaDestino == null || tasaDestino <= 0) return null
        return monto / tasaOrigen * tasaDestino
    }

    fun metaPct(recibido: Double, meta: Double): Int =
        if (meta <= 0) 0 else
            (recibido / meta * 100).toInt().coerceIn(0, 100)

    /** Enlace PayPal con monto: enlace completo tal cual, o
     *  usuario de PayPal.Me con monto y divisa. */
    fun urlPayPal(configurado: String, monto: Double,
                  divisa: String): String? {
        val c = configurado.trim()
        if (c.isBlank() || monto <= 0) return null
        val m = "%.2f".format(Locale.US, monto)
        return when {
            c.startsWith("http") && c.contains("paypal.me/") ->
                c.trimEnd('/') + "/" + m + divisa.uppercase()
            c.startsWith("http") -> c
            else -> "https://www.paypal.me/" +
                c.removePrefix("@").trim('/') + "/" + m +
                divisa.uppercase()
        }
    }

    /** Destino cripto: enlace Binance Pay tal cual, o la
     *  direccion guardada para copiar/QR. */
    fun destinoBinance(configurado: String): String? =
        configurado.trim().ifBlank { null }

    /**
     * Fase 105: donaciones multi-cadena. Cada moneda y cada
     * red tiene SU direccion de Binance: TRX por Tron, BTC
     * por Bitcoin, XRP con su etiqueta/memo obligatorio.
     * Una sola direccion no sirve para todas; enviar otra
     * moneda u otra red a esa direccion se pierde. Binance
     * Pay si recibe varias monedas a la misma cuenta.
     */
    data class RedDonacion(val clave: String, val simbolo: String,
        val nombre: String, val red: String,
        val etiqueta: Boolean, val nota: String,
        val depositoActivo: Boolean = true)

    val redes = listOf(
        RedDonacion("btc-bitcoin", "BTC", "Bitcoin", "BITCOIN",
            false, "BTC solo por la red Bitcoin"),
        RedDonacion("eth-erc20", "ETH", "Ethereum", "ERC20",
            false, "ETH solo por la red Ethereum ERC20"),
        RedDonacion("trx-tron", "TRX", "Tron", "TRON TRC20",
            false, "TRX solo por la red Tron"),
        RedDonacion("xrp-ripple", "XRP", "Ripple", "RIPPLE",
            true, "XRP exige etiqueta/memo de Binance"),
        RedDonacion("sol-solana", "SOL", "Solana", "SOLANA",
            false, "SOL solo por la red Solana"),
        RedDonacion("bnb-bep20", "BNB", "BNB", "BEP20 BSC",
            false, "BNB solo por BNB Smart Chain BEP20"),
        RedDonacion("usdt-trc20", "USDT", "Tether", "TRON TRC20",
            false, "USDT solo por Tron TRC20 en esta direccion"),
        RedDonacion("usdt-erc20", "USDT", "Tether", "ERC20",
            false, "USDT solo por Ethereum ERC20 en esta direccion"),
        RedDonacion("usdt-bep20", "USDT", "Tether", "BEP20 BSC",
            false, "USDT solo por BNB Smart Chain en esta direccion"),
        RedDonacion("usdc-erc20", "USDC", "USD Coin", "ERC20",
            false, "USDC solo por Ethereum ERC20"),
        RedDonacion("doge-dogecoin", "DOGE", "Dogecoin", "DOGECOIN",
            false, "DOGE solo por la red Dogecoin"),
        RedDonacion("ltc-litecoin", "LTC", "Litecoin", "LITECOIN",
            false, "LTC solo por la red Litecoin"))

    fun red(clave: String): RedDonacion =
        redes.firstOrNull { it.clave == clave } ?: redes.first()

    fun claveRed(simbolo: String, red: String): String =
        (simbolo + "-" + red).lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "-").trim('-')

    /** Fase 106: TODA moneda y TODA red de deposito que
     *  Binance acepta, desde su lista publica sin clave
     *  getNetworkCoinAll (cientos de monedas, mas de mil
     *  pares moneda-red). Solo pares con deposito activo;
     *  sin respuesta se devuelve vacio y la pantalla lo
     *  declara, nunca se inventa una red. */
    fun cargarRedesBinance(): List<RedDonacion> {
        val json = get("https://www.binance.com/bapi/capital/" +
            "v1/public/capital/getNetworkCoinAll")
            ?: return emptyList()
        return parsearRedesBinance(json)
    }

    fun parsearRedesBinance(json: String): List<RedDonacion> {
        val raiz = runCatching { JSONObject(json) }.getOrNull()
            ?: return emptyList()
        val datos = raiz.optJSONArray("data") ?: return emptyList()
        val lista = mutableListOf<RedDonacion>()
        for (i in 0 until datos.length()) {
            val moneda = datos.optJSONObject(i) ?: continue
            val simbolo = moneda.optString("coin").uppercase()
            if (simbolo.isBlank()) continue
            val nombre = moneda.optString("name").ifBlank { simbolo }
            val redesJson = moneda.optJSONArray("networkList")
                ?: continue
            for (j in 0 until redesJson.length()) {
                val r = redesJson.optJSONObject(j) ?: continue
                if (!r.optBoolean("depositEnable", false)) continue
                val codigoRed = r.optString("network").uppercase()
                if (codigoRed.isBlank()) continue
                val nombreRed = r.optString("name")
                    .ifBlank { codigoRed }
                val memo = r.optString("memoRegex")
                val tips = r.optString("specialTips")
                val etiqueta = memo.isNotBlank() ||
                    tips.contains("memo", true) ||
                    tips.contains("tag", true)
                lista += RedDonacion(
                    claveRed(simbolo, codigoRed), simbolo, nombre,
                    nombreRed.uppercase(), etiqueta,
                    simbolo + " solo por " + nombreRed +
                        " en Binance", true)
            }
        }
        return lista.distinctBy { it.clave }
            .sortedWith(compareBy({ it.simbolo }, { it.red }))
    }

    fun filtrarRedes(catalogo: List<RedDonacion>,
                     consulta: String): List<RedDonacion> {
        val q = consulta.trim()
        if (q.isBlank()) return catalogo
        return catalogo.filter {
            it.simbolo.contains(q, true) ||
                it.nombre.contains(q, true) ||
                it.red.contains(q, true) }
    }

    fun claveDireccion(red: RedDonacion) = "dir_" + red.clave
    fun claveMemo(red: RedDonacion) = "memo_" + red.clave

    /** Direccion guardada para esa moneda/red, o null. */
    // Claves de la fase 105, para no perder direcciones ya
    // guardadas al pasar al catalogo completo de Binance.
    val alias105 = mapOf(
        "btc-btc" to "btc-bitcoin", "eth-eth" to "eth-erc20",
        "trx-trx" to "trx-tron", "xrp-xrp" to "xrp-ripple",
        "sol-sol" to "sol-solana", "bnb-bsc" to "bnb-bep20",
        "usdt-trx" to "usdt-trc20", "usdt-eth" to "usdt-erc20",
        "usdt-bsc" to "usdt-bep20", "usdc-eth" to "usdc-erc20",
        "doge-doge" to "doge-dogecoin",
        "ltc-ltc" to "ltc-litecoin")

    fun destinoRed(direcciones: Map<String, String>,
                   red: RedDonacion): String? =
        (direcciones[red.clave] ?: alias105[red.clave]
            ?.let { direcciones[it] })?.trim()?.ifBlank { null }

    fun avisoRed(red: RedDonacion): String =
        "ENVÍA SOLO " + red.simbolo + " POR LA RED " + red.red +
            "; OTRA MONEDA U OTRA RED A ESTA DIRECCIÓN SE PIERDE" +
            (if (red.etiqueta)
                ". LA ETIQUETA/MEMO ES OBLIGATORIA" else "")

    /** QR automatico: se regenera al elegir moneda, monto
     *  o cadena, con direccion, cantidad y etiqueta/memo. */
    fun qrDonacion(red: RedDonacion, direccion: String,
                   cantidad: Double?, memo: String?): String {
        val esquema = when (red.simbolo) {
            "BTC" -> "bitcoin"; "ETH" -> "ethereum"
            "TRX", "USDT" -> if (red.red.contains("TRON")) "tron"
                else red.simbolo.lowercase(Locale.US)
            "XRP" -> "ripple"; "SOL" -> "solana"
            "DOGE" -> "dogecoin"; "LTC" -> "litecoin"
            else -> red.simbolo.lowercase(Locale.US) }
        val params = mutableListOf<String>()
        if (cantidad != null && cantidad > 0) params +=
            "amount=" + "%.8f".format(Locale.US, cantidad)
        params += "chain=" + URLEncoder.encode(red.red, "UTF-8")
        if (!memo.isNullOrBlank()) params +=
            "memo=" + URLEncoder.encode(memo.trim(), "UTF-8")
        return esquema + ":" + direccion.trim() + "?" +
            params.joinToString("&")
    }

    fun esEnlace(texto: String): Boolean =
        texto.startsWith("http://") || texto.startsWith("https://")

    fun qr(texto: String, lado: Int = 512): Bitmap? = runCatching {
        val matriz = QRCodeWriter().encode(
            texto, BarcodeFormat.QR_CODE, lado, lado)
        val bmp = Bitmap.createBitmap(
            lado, lado, Bitmap.Config.ARGB_8888)
        for (x in 0 until lado) for (y in 0 until lado)
            bmp.setPixel(x, y, if (matriz[x, y])
                android.graphics.Color.BLACK
            else android.graphics.Color.WHITE)
        bmp
    }.getOrNull()

    data class Cripto(val simbolo: String, val nombre: String,
                      val precioUsd: Double, val fuente: String)

    private fun get(url: String): String? = runCatching {
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 10000; con.readTimeout = 10000
        con.setRequestProperty("User-Agent", "FENXI")
        if (con.responseCode != 200) { con.disconnect(); return null }
        val t = con.inputStream.bufferedReader().use { it.readText() }
        con.disconnect(); t
    }.getOrNull()

    /** Todas las criptomonedas: mercados CoinGecko (250) y
     *  buscador CoinGecko para cualquiera otra, precio real. */
    fun buscarCriptos(consulta: String): List<Cripto> {
        val q = consulta.trim()
        if (q.length >= 2) {
            val enc = URLEncoder.encode(q, "UTF-8")
            val json = get("https://api.coingecko.com/api/v3/" +
                "search?query=$enc") ?: return emptyList()
            val coins = JSONObject(json).optJSONArray("coins")
                ?: return emptyList()
            val ids = mutableListOf<Triple<String, String, String>>()
            for (i in 0 until minOf(coins.length(), 12)) {
                val o = coins.optJSONObject(i) ?: continue
                ids += Triple(o.optString("id"),
                    o.optString("symbol").uppercase(),
                    o.optString("name"))
            }
            if (ids.isEmpty()) return emptyList()
            val precios = get("https://api.coingecko.com/api/v3/" +
                "simple/price?ids=" + ids.joinToString(",") { it.first } +
                "&vs_currencies=usd") ?: return emptyList()
            val obj = JSONObject(precios)
            return ids.mapNotNull { (id, sim, nom) ->
                val p = obj.optJSONObject(id)?.optDouble("usd", 0.0)
                    ?: 0.0
                if (p > 0) Cripto(sim, nom, p, "CoinGecko") else null
            }
        }
        val json = get("https://api.coingecko.com/api/v3/coins/" +
            "markets?vs_currency=usd&order=market_cap_desc" +
            "&per_page=250&page=1") ?: return emptyList()
        val arr = JSONArray(json)
        val lista = mutableListOf<Cripto>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val p = o.optDouble("current_price", 0.0)
            if (p > 0) lista += Cripto(
                o.optString("symbol").uppercase(),
                o.optString("name"), p, "CoinGecko")
        }
        return lista
    }
}

@Composable
fun PanelCarinosa104(state: UiState) {
    val ctx = LocalContext.current
    val portapapeles = LocalClipboardManager.current
    val alcance = rememberCoroutineScope()
    val prefs = remember {
        ctx.getSharedPreferences(Carinosa104.PREFS, Context.MODE_PRIVATE) }
    var binance by remember { mutableStateOf(Proteccion106.descifrar(prefs.getString("binance", "") ?: "")) }
    var redClave by remember { mutableStateOf(
        prefs.getString("red", "btc-bitcoin") ?: "btc-bitcoin") }
    var direcciones by remember { mutableStateOf(
        prefs.all.entries.filter { it.key.startsWith("dir_") }
            .associate { it.key.removePrefix("dir_") to
                Proteccion106.descifrar(it.value as? String ?: "") }) }
    var memos by remember { mutableStateOf(
        prefs.all.entries.filter { it.key.startsWith("memo_") }
            .associate { it.key.removePrefix("memo_") to
                Proteccion106.descifrar(it.value as? String ?: "") }) }
    var catalogoRedes by remember { mutableStateOf(
        Carinosa104.redes) }
    var buscaRed by remember { mutableStateOf("") }
    var cargandoRedes by remember { mutableStateOf(true) }
    var redesBinanceOk by remember { mutableStateOf(false) }
    var paypal by remember { mutableStateOf(Proteccion106.descifrar(prefs.getString("paypal", "") ?: "")) }
    var metaTexto by remember { mutableStateOf(prefs.getString("meta", "3000") ?: "3000") }
    var montoTexto by remember { mutableStateOf("100") }
    var divisa by remember { mutableStateOf("MXN") }
    var verDivisas by remember { mutableStateOf(false) }
    var buscaDivisa by remember { mutableStateOf("") }
    var cripto by remember { mutableStateOf(
        Carinosa104.Cripto("BTC", "Bitcoin",
            state.quotes["btc"]?.precio ?: 0.0, "cotización de la app")) }
    var verCriptos by remember { mutableStateOf(false) }
    var buscaCripto by remember { mutableStateOf("") }
    var criptos by remember { mutableStateOf<List<Carinosa104.Cripto>>(emptyList()) }
    var cargandoCriptos by remember { mutableStateOf(false) }
    var mensajeDonante by remember { mutableStateOf("") }
    var nombreMuro by remember { mutableStateOf("") }
    var permisoMuro by remember { mutableStateOf(false) }
    var recurrente by remember { mutableStateOf(false) }
    var gracias by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var muro by remember { mutableStateOf(
        (prefs.getString("muro", "") ?: "").split("\n")
            .filter { it.isNotBlank() }) }
    var historial by remember { mutableStateOf(
        (prefs.getString("historial", "") ?: "").split("\n")
            .filter { it.isNotBlank() }) }
    var regMonto by remember { mutableStateOf("") }
    var regMedio by remember { mutableStateOf("BINANCE") }

    LaunchedEffect(Unit) {
        val catalogo = withContext(Dispatchers.IO) {
            Carinosa104.cargarRedesBinance() }
        if (catalogo.isNotEmpty()) {
            catalogoRedes = catalogo; redesBinanceOk = true }
        cargandoRedes = false
        Moneda56.aplicarCache(ctx, state.ajustes.moneda)
        if (Moneda56.necesitaDescarga()) withContext(Dispatchers.IO) {
            Moneda56.descargar(ctx, state.ajustes.moneda) }
        if (cripto.precioUsd <= 0) {
            val lista = withContext(Dispatchers.IO) {
                Carinosa104.buscarCriptos("bitcoin") }
            lista.firstOrNull { it.simbolo == "BTC" }
                ?.let { cripto = it }
        }
    }
    val monto = montoTexto.replace(",", ".").toDoubleOrNull() ?: 0.0
    val tasa = Moneda56.tasas[divisa]
    val cantidad = Carinosa104.convertir(monto, tasa,
        cripto.precioUsd.takeIf { it > 0 })
    val red = catalogoRedes.firstOrNull { it.clave == redClave }
        ?: Carinosa104.red(redClave)
    val direccionRed = Carinosa104.destinoRed(direcciones, red)
    val memoRed = (memos[red.clave]
        ?: Carinosa104.alias105[red.clave]?.let { memos[it] })
        ?.trim()?.ifBlank { null }
    val enlaceBinancePay = Carinosa104.destinoBinance(binance)
        ?.takeIf { Carinosa104.esEnlace(it) }
    // Destino de la moneda/red elegida; Binance Pay universal
    // solo como enlace, nunca una direccion de otra red.
    val destino = direccionRed ?: enlaceBinancePay
    val meta = metaTexto.replace(",", ".").toDoubleOrNull() ?: 0.0
    val mesActual = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
    val recibidoMes = historial.sumOf { linea ->
        val p = linea.split("|")
        if (p.size >= 3 && p[0].startsWith(mesActual))
            p[1].toDoubleOrNull() ?: 0.0 else 0.0 }
    val pctMeta = Carinosa104.metaPct(recibidoMes, meta)
    val turquesa = Color(0xFF19E3E3)
    val naranja = Color(0xFFFF7A1A)

    fun abrir(url: String) {
        runCatching { ctx.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            .onFailure { aviso = "NO SE PUDO ABRIR: " + url }
    }
    fun compartir(texto: String) {
        runCatching { ctx.startActivity(Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, texto) },
            "INVÍTAME UNA CARIÑOSA")) }
    }
    fun guardarConfig() {
        val editor = prefs.edit().putString("binance", Proteccion106.cifrar(binance.trim()))
            .putString("paypal", Proteccion106.cifrar(paypal.trim()))
            .putString("meta", metaTexto.trim())
            .putString("red", redClave)
        direcciones.forEach { (clave, valor) ->
            editor.putString("dir_" + clave, Proteccion106.cifrar(valor.trim())) }
        memos.forEach { (clave, valor) ->
            editor.putString("memo_" + clave, Proteccion106.cifrar(valor.trim())) }
        editor.apply()
        aviso = "CONFIGURACIÓN GUARDADA EN ESTE TELÉFONO"
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Cabecera fiel a la imagen: titulo izquierda, zorro
        // de nueve colas derecha, placa industrial.
        Placa43(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1.15f)) {
                    Text(Idioma57.t("INVÍTAME"), color = Crema42,
                        fontSize = 30.sp, fontWeight = FontWeight.ExtraBold,
                        maxLines = 1)
                    Text(Idioma57.t("UNA"), color = naranja,
                        fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
                        maxLines = 1)
                    Text(Idioma57.t("CARIÑOSA"), color = naranja,
                        fontSize = 34.sp, fontWeight = FontWeight.ExtraBold,
                        maxLines = 1)
                    Spacer(Modifier.height(6.dp))
                    Text(Idioma57.t("TU APOYO IMPULSA EL PROYECTO FĒNXĪ"),
                        color = Crema42, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold)
                    Text(Idioma57.t("DONATIVO VOLUNTARIO · NO BLOQUEA NINGUNA FUNCIÓN"),
                        color = Suave43, fontSize = 10.sp)
                }
                Image(painterResource(com.dujani.fenxi.R.drawable.zorro_carinosa104),
                    contentDescription = "Zorro de nueve colas",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.weight(1f).height(190.dp)
                        .clip(forma42Chica)
                        .border(1.dp, turquesa, forma42Chica))
            }
        }
        // Donar con cripto / PayPal, como la imagen.
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Placa43(Modifier.weight(1f), alTocar = {
                if (destino == null) aviso =
                    "PRÓXIMAMENTE · FALTA TU DIRECCIÓN " + red.simbolo +
                        " RED " + red.red + " O TU ENLACE BINANCE PAY"
                else if (Carinosa104.esEnlace(destino)) {
                    abrir(destino)
                    gracias = "GRACIAS POR TU APOYO · CONFIRMA EL ENVÍO EN BINANCE"
                } else {
                    portapapeles.setText(AnnotatedString(destino))
                    aviso = "DIRECCIÓN " + red.simbolo + " " + red.red +
                        " COPIADA · " + Carinosa104.avisoRed(red)
                    gracias = "GRACIAS POR TU APOYO · CONFIRMA EL ENVÍO EN BINANCE"
                }
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(52.dp).clip(
                        androidx.compose.foundation.shape.CircleShape)
                        .border(2.dp, naranja,
                            androidx.compose.foundation.shape.CircleShape),
                        contentAlignment = Alignment.Center) {
                        Text("₿", color = naranja, fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold) }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(Idioma57.t("DONAR CON"), color = Crema42,
                            fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(Idioma57.t("CRIPTO"), color = turquesa,
                            fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            Placa43(Modifier.weight(1f), alTocar = {
                val url = Carinosa104.urlPayPal(paypal, monto, divisa)
                if (url == null) aviso =
                    "PRÓXIMAMENTE · FALTA TU ENLACE O USUARIO DE PAYPAL EN CONFIGURACIÓN"
                else {
                    abrir(url)
                    gracias = "GRACIAS POR TU APOYO · CONFIRMA EN PAYPAL" +
                        if (recurrente)
                            " · ELIGE DONATIVO MENSUAL EN PAYPAL, CANCELABLE AHÍ"
                        else ""
                }
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("P", color = Color(0xFF2E9BFF), fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(Idioma57.t("DONAR CON"), color = Crema42,
                            fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("PAYPAL", color = Crema42, fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
        if (destino == null || paypal.isBlank())
            Proximamente43("PRÓXIMAMENTE · CONFIGURA TU BINANCE Y TU PAYPAL ABAJO")
        // Monto rapido 20/50/100/200 MXN.
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row {
                Etiqueta43("PASO 1 · MONTO", turquesa, 13)
                Spacer(Modifier.weight(1f))
                Text("MXN", color = Suave43, fontSize = 12.sp) }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Carinosa104.montosRapidos.forEach { m ->
                    Chip43("$m MXN",
                        elegido = divisa == "MXN" && monto == m.toDouble(),
                        modifier = Modifier.weight(1f)) {
                        divisa = "MXN"; montoTexto = m.toString() }
                }
            }
            Spacer(Modifier.height(10.dp))
            Etiqueta43("CUÁNTO QUIERES DONAR", turquesa, 12)
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1.4f)) {
                    Campo52(montoTexto, { montoTexto = it },
                        "MONTO LIBRE") }
                Chip43("$divisa ▾", elegido = verDivisas,
                    modifier = Modifier.weight(1f)) {
                    verDivisas = !verDivisas }
            }
            if (verDivisas) {
                Campo52(buscaDivisa, { buscaDivisa = it },
                    "BUSCAR DIVISA · TODAS")
                Moneda56.catalogo().filter {
                    buscaDivisa.isBlank() ||
                        it.codigo.contains(buscaDivisa, true) ||
                        it.nombre.contains(buscaDivisa, true)
                }.take(30).forEach { d ->
                    Chip43("${d.codigo} · ${d.nombre}",
                        elegido = divisa == d.codigo,
                        modifier = Modifier.fillMaxWidth()) {
                        divisa = d.codigo; verDivisas = false }
                    Spacer(Modifier.height(5.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("LA MONEDA SE ELIGE EN EL PASO 2, CON SU RED " +
                "DE BINANCE. SIN DUPLICADOS.", color = Suave43,
                fontSize = 11.sp)
            Spacer(Modifier.height(8.dp))
            // Conversion visible antes de donar.
            Placa43(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(if (cantidad != null)
                        "${formatoNumero(monto, 2)} $divisa ="
                        else "SIN CONVERSIÓN",
                        color = if (cantidad != null) turquesa
                            else Rojo43,
                        fontSize = 15.sp, lineHeight = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        softWrap = true,
                        modifier = Modifier.fillMaxWidth())
                    Text(if (cantidad != null)
                        "${"%.8f".format(Locale.US, cantidad)} " +
                            cripto.simbolo
                        else "FALTA TASA REAL DE $divisa O PRECIO " +
                            "REAL DE ${cripto.simbolo}, NO SE INVENTA",
                        color = if (cantidad != null) turquesa
                            else Rojo43,
                        fontSize = 15.sp, lineHeight = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        softWrap = true,
                        modifier = Modifier.fillMaxWidth())
                }
                val enUsd = Carinosa104.convertirDivisa(monto, tasa, 1.0)
                if (enUsd != null) Text(
                    "≈ ${formatoNumero(enUsd, 2)} USD · PAYPAL COBRA " +
                        "${formatoNumero(monto, 2)} $divisa" +
                        if (recurrente) " CADA MES" else "",
                    color = Suave43, fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
            }
        } }
        // Fase 105: moneda y red a recibir, cada una con su
        // direccion de Binance; XRP con etiqueta obligatoria.
        Placa43(Modifier.fillMaxWidth()) { Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Etiqueta43("PASO 2 · MONEDA Y RED · CADA UNA SU DIRECCIÓN BINANCE",
                turquesa, 12)
            Text(if (cargandoRedes)
                    "CARGANDO TODAS LAS MONEDAS Y REDES DE BINANCE…"
                else if (redesBinanceOk)
                    catalogoRedes.map { it.simbolo }.toSet().size
                        .toString() + " MONEDAS · " +
                        catalogoRedes.size +
                        " PARES MONEDA-RED CON DEPÓSITO ACTIVO EN BINANCE"
                else "PRÓXIMAMENTE · BINANCE NO RESPONDIÓ; " +
                    "SE MUESTRAN LAS REDES PRINCIPALES",
                color = if (redesBinanceOk) turquesa else Rojo43,
                fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Campo52(buscaRed, { buscaRed = it },
                "BUSCAR MONEDA O RED · TODAS LAS DE BINANCE")
            val filtradas = Carinosa104.filtrarRedes(
                catalogoRedes, buscaRed)
            if (filtradas.isEmpty() && !cargandoRedes) Text(
                "SIN RESULTADOS EN BINANCE PARA ESA BÚSQUEDA",
                color = Rojo43, fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
            filtradas.take(60).forEach { r ->
                Chip43(r.simbolo + " · " + r.nombre + " · " + r.red,
                    elegido = red.clave == r.clave,
                    modifier = Modifier.fillMaxWidth()) {
                    redClave = r.clave
                    prefs.edit().putString("red", r.clave).apply()
                    alcance.launch {
                        val lista = withContext(Dispatchers.IO) {
                            Carinosa104.buscarCriptos(r.nombre) }
                        lista.firstOrNull {
                            it.simbolo == r.simbolo }
                            ?.let { cripto = it } } }
            }
            if (filtradas.size > 60) Text(
                "Y " + (filtradas.size - 60) +
                    " MÁS · BUSCA POR MONEDA O RED PARA VERLAS",
                color = Suave43, fontSize = 11.sp)
            Text(Carinosa104.avisoRed(red), color = Ambar41,
                fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(red.nota.uppercase() +
                " · BINANCE PAY RECIBE VARIAS MONEDAS A TU MISMA CUENTA",
                color = Suave43, fontSize = 11.sp)
        } }
        // QR, direccion, copiar y compartir.
        Placa43(Modifier.fillMaxWidth()) { Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Etiqueta43("PASO 3 · ESCANEA EL QR CON BINANCE PAY " +
                "U OTRA CARTERA", turquesa, 12)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val qrTexto = (direccionRed?.let {
                            Carinosa104.qrDonacion(red, it,
                                cantidad, memoRed) }
                        ?: destino) ?: paypal.trim()
                        .takeIf { it.isNotBlank() }
                        ?.let { Carinosa104.urlPayPal(it, monto, divisa) }
                    val bmp = remember(qrTexto) {
                        qrTexto?.let { Carinosa104.qr(it) } }
                    if (bmp != null) Box(
                        contentAlignment = Alignment.Center) {
                        Image(bmp.asImageBitmap(),
                            contentDescription = "Código QR de donativo",
                            modifier = Modifier.size(148.dp)
                                .clip(forma42Chica)
                                .background(Color.White)
                                .border(2.dp, turquesa, forma42Chica))
                        Image(painterResource(
                            com.dujani.fenxi.R.drawable.zorro_carinosa104),
                            contentDescription = "Firma zorro FĒNXĪ",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(30.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(Color.White)
                                .border(2.dp, Color.White,
                                    androidx.compose.foundation.shape.CircleShape))
                    }
                    else Box(Modifier.size(132.dp).clip(forma42Chica)
                        .border(2.dp, Rojo43, forma42Chica),
                        contentAlignment = Alignment.Center) {
                        Text("QR\nPRÓXIMAMENTE", color = Rojo43,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center) }
                    Text("QR AUTOMÁTICO · " + red.simbolo +
                        " · " + red.red, color = Suave43,
                        fontSize = 10.sp, textAlign = TextAlign.Center)
                    Text("© 2026 DUJANI · FĒNXĪ", color = naranja,
                        fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center)
                    if (cantidad != null) Text(
                        "%.8f".format(Locale.US, cantidad) +
                            " " + cripto.simbolo,
                        color = turquesa, fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center)
                }
                Column(Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Etiqueta43("DIRECCIÓN " + red.simbolo +
                        " · RED " + red.red + " · BINANCE", turquesa, 11)
                    Text(direccionRed ?: enlaceBinancePay
                        ?: "SIN CONFIGURAR TODAVÍA",
                        color = if (destino != null) Crema42 else Rojo43,
                        fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    if (red.etiqueta) {
                        Text("ETIQUETA/MEMO " + red.simbolo +
                            " OBLIGATORIA: " +
                            (memoRed ?: "SIN CONFIGURAR TODAVÍA"),
                            color = if (memoRed != null) Ambar41
                                else Rojo43,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Chip43("COPIAR ETIQUETA/MEMO",
                            modifier = Modifier.fillMaxWidth()) {
                            if (memoRed != null) {
                                portapapeles.setText(
                                    AnnotatedString(memoRed))
                                aviso = "ETIQUETA/MEMO COPIADA · " +
                                    "SIN ELLA EL " + red.simbolo +
                                    " NO LLEGA A TU CUENTA"
                            } else aviso =
                                "PRÓXIMAMENTE · FALTA TU ETIQUETA/MEMO " +
                                    red.simbolo + " DE BINANCE" }
                    }
                    Chip43("COPIAR DIRECCIÓN",
                        modifier = Modifier.fillMaxWidth()) {
                        if (destino != null) {
                            portapapeles.setText(AnnotatedString(destino))
                            aviso = "DIRECCIÓN COPIADA EN UN TOQUE"
                        } else aviso =
                            "PRÓXIMAMENTE · FALTA TU DIRECCIÓN " +
                                red.simbolo + " RED " + red.red }
                    Chip43("COMPARTIR", modifier = Modifier.fillMaxWidth()) {
                        val enlace = destino?.takeIf {
                            Carinosa104.esEnlace(it) }
                            ?: Carinosa104.urlPayPal(paypal, monto, divisa)
                        compartir("INVÍTAME UNA CARIÑOSA · FĒNXĪ\n" +
                            (enlace ?: destino ?: "Configura tu enlace") +
                            if (mensajeDonante.isNotBlank())
                                "\n" + mensajeDonante else "") }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ContentCopy, null, tint = turquesa,
                            modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Filled.Share, null, tint = turquesa,
                            modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("ESCANEA DESDE OTRO TELÉFONO",
                            color = Suave43, fontSize = 10.sp) }
                }
            }
        } }
        // Meta del mes con barra real.
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row {
                Text(Idioma57.t("META DEL MES"), color = Crema42,
                    fontSize = 17.sp, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text("$pctMeta%", color = turquesa, fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text("DE ${formatoNumero(meta, 2)} MXN CONFIRMADOS",
                        color = Suave43, fontSize = 11.sp) } }
            Barra43(pctMeta / 100f, naranja)
            Row {
                Text("${formatoNumero(recibidoMes, 2)} MXN",
                    color = Crema42, fontSize = 12.sp,
                    modifier = Modifier.weight(1f))
                Text("FALTAN ${formatoNumero(
                    (meta - recibidoMes).coerceAtLeast(0.0), 2)} MXN",
                    color = Suave43, fontSize = 12.sp) }
            Text("SOLO SUMAN DONATIVOS CONFIRMADOS EN BINANCE O " +
                "PAYPAL; SIN CONFIRMAR NO SE INVENTA NADA.",
                color = Suave43, fontSize = 10.sp)
        } }
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Favorite, null, tint = naranja,
                modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(Idioma57.t("GRACIAS POR TU APOYO"), color = Crema42,
                fontWeight = FontWeight.ExtraBold, fontSize = 16.sp) }
        Text(Idioma57.t("CADA DONACIÓN MANTIENE VIVO A FĒNXĪ"),
            color = turquesa, fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth())
        gracias?.let { Text(it, color = Verde43,
            fontWeight = FontWeight.ExtraBold, fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()) }
        aviso?.let { Text(it, color = Ambar41,
            fontWeight = FontWeight.Bold, fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()) }
        // Mensaje, recurrente y muro con permiso.
        Placa43(Modifier.fillMaxWidth()) { Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Etiqueta43("MENSAJE DEL DONANTE · OPCIONAL", turquesa, 12)
            Campo52(mensajeDonante, { mensajeDonante = it },
                "TU MENSAJE JUNTO AL DONATIVO")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("DONATIVO RECURRENTE CADA MES POR PAYPAL",
                    color = Crema42, fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                Interruptor43(recurrente) { recurrente = it } }
            Text("CANCELABLE EN PAYPAL CUANDO QUIERAS.",
                color = Suave43, fontSize = 11.sp)
            Etiqueta43("MURO DE AGRADECIMIENTOS · SOLO CON PERMISO",
                turquesa, 12)
            if (muro.isEmpty()) Text(
                "TODAVÍA NADIE EN EL MURO; NADIE APARECE SIN SU PERMISO.",
                color = Suave43, fontSize = 12.sp)
            muro.forEach { Text("♥ $it", color = Crema42,
                fontSize = 14.sp, fontWeight = FontWeight.Bold) }
            Campo52(nombreMuro, { nombreMuro = it },
                "NOMBRE O APODO PARA EL MURO")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("DOY PERMISO DE APARECER EN EL MURO",
                    color = Crema42, fontSize = 12.sp,
                    modifier = Modifier.weight(1f))
                Interruptor43(permisoMuro) { permisoMuro = it } }
            Chip43("AÑADIRME AL MURO", modifier = Modifier.fillMaxWidth()) {
                if (nombreMuro.isBlank() || !permisoMuro) aviso =
                    "ESCRIBE TU NOMBRE O APODO Y DA PERMISO PARA EL MURO"
                else {
                    muro = muro + nombreMuro.trim()
                    prefs.edit().putString("muro",
                        muro.joinToString("\n")).apply()
                    nombreMuro = ""; permisoMuro = false
                    aviso = "GRACIAS · YA ESTÁS EN EL MURO" } }
        } }
        // Configuracion de Dujani e historial confirmado.
        Placa43(Modifier.fillMaxWidth()) { Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Etiqueta43("CONFIGURACIÓN · TUS DATOS DE COBRO", turquesa, 12)
            Text(if (Proteccion106.firmaVerificada(ctx))
                    "PROTECCIÓN · FIRMA DE DUJANI VERIFICADA · " +
                        "DATOS CIFRADOS AES-256 EN ESTE TELÉFONO"
                else "PROTECCIÓN · LA FIRMA NO COINCIDE CON LA " +
                    "DE DUJANI · DATOS CIFRADOS AES-256",
                color = if (Proteccion106.firmaVerificada(ctx))
                    Verde43 else Rojo43,
                fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("SE GUARDAN SOLO EN ESTE TELÉFONO. CADA MONEDA " +
                "Y RED LLEVA SU DIRECCIÓN DE BINANCE: ELIGE ARRIBA " +
                "BTC, TRX, XRP O LA QUE SEA Y PEGA AQUÍ LA SUYA. " +
                "BINANCE PAY ES EL ENLACE UNIVERSAL OPCIONAL.",
                color = Suave43, fontSize = 11.sp)
            Campo52(direcciones[red.clave] ?: "",
                { direcciones = direcciones + (red.clave to it) },
                "DIRECCIÓN " + red.simbolo + " · RED " + red.red +
                    " · BINANCE")
            if (red.etiqueta) Campo52(memos[red.clave] ?: "",
                { memos = memos + (red.clave to it) },
                "ETIQUETA/MEMO " + red.simbolo + " · BINANCE")
            Campo52(binance, { binance = it },
                "ENLACE BINANCE PAY · UNIVERSAL OPCIONAL")
            Campo52(paypal, { paypal = it },
                "ENLACE O USUARIO PAYPAL")
            Campo52(metaTexto, { metaTexto = it },
                "META DEL MES EN MXN · OPCIONAL")
            Boton43("GUARDAR CONFIGURACIÓN") { guardarConfig() }
            Etiqueta43("HISTORIAL PARA TI · SOLO CONFIRMADOS",
                turquesa, 12)
            if (historial.isEmpty()) Text(
                "SIN DONATIVOS CONFIRMADOS REGISTRADOS TODAVÍA.",
                color = Suave43, fontSize = 12.sp)
            historial.takeLast(20).reversed().forEach { linea ->
                val p = linea.split("|")
                if (p.size >= 3) Text(
                    "${p[0]} · ${p[1]} MXN · ${p[2]}",
                    color = Crema42, fontSize = 13.sp) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) {
                    Campo52(regMonto, { regMonto = it },
                        "MONTO MXN CONFIRMADO") }
                Chip43(regMedio) {
                    regMedio = if (regMedio == "BINANCE")
                        "PAYPAL" else "BINANCE" } }
            Chip43("REGISTRAR CONFIRMADO EN BINANCE / PAYPAL",
                modifier = Modifier.fillMaxWidth()) {
                val m = regMonto.replace(",", ".").toDoubleOrNull()
                if (m == null || m <= 0) aviso =
                    "ESCRIBE EL MONTO QUE BINANCE O PAYPAL TE CONFIRMÓ"
                else {
                    val hoy = SimpleDateFormat("yyyy-MM-dd",
                        Locale.US).format(Date())
                    historial = historial + "$hoy|$m|$regMedio"
                    prefs.edit().putString("historial",
                        historial.joinToString("\n")).apply()
                    regMonto = ""
                    aviso = "DONATIVO CONFIRMADO REGISTRADO · GRACIAS" } }
        } }
        // Pie Binance como la imagen.
        Placa43(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center) {
                Text("◆ BINANCE", color = Color(0xFFF0B90B),
                    fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(Idioma57.t("TODO LLEGA A"), color = Crema42,
                        fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("BINANCE", color = turquesa, fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold) } }
        }
        Text("IDIOMA: ${Idioma57.nombreDe(state.ajustes.idioma).uppercase()} · " +
            "DIVISA DE QUIEN DONA: $divisa CON CONVERSIÓN VISIBLE",
            color = Suave43, fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth())
    }
}
