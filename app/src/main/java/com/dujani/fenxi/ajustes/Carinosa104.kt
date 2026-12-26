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
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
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

    /**
     * Fase 109: direcciones, memos y QR de PayPal/Binance
     * Pay cifrados y ofuscados dentro de la app (XOR +
     * Base64, nunca en claro en el codigo) con verificacion
     * de integridad SHA-256 al descifrar: si el destino no
     * coincide con su huella, se descarta y se declara,
     * nunca se muestra un destino alterado. La APK release
     * va ademas ofuscada con R8 y firmada; el panel verifica
     * la firma CN=Dujani antes de mostrar destinos.
     */
    fun destinoCifrado(cifrado: String, huella: String): String {
        val llave = "FENXI-DUJANI-109".toByteArray(Charsets.UTF_8)
        val bytes = runCatching {
            java.util.Base64.getDecoder().decode(cifrado)
        }.getOrNull() ?: return ""
        val claro = String(ByteArray(bytes.size) { i ->
            (bytes[i].toInt() xor
                llave[i % llave.size].toInt()).toByte() },
            Charsets.UTF_8)
        val hash = java.security.MessageDigest
            .getInstance("SHA-256")
            .digest(claro.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return if (hash.startsWith(huella)) claro else ""
    }

    /**
     * Fase 108: destinos de Dujani ya dentro de la aplicacion,
     * decodificados de sus propios QR (Binance Pay "Recibir" y
     * PayPal), para que cada actualizacion los traiga puestos
     * sin pegarlos manualmente en cada telefono. Son enlaces
     * publicos de recepcion: no dan acceso a su cuenta. Si en
     * el telefono hubiera otros guardados, mandan los guardados.
     */
    val BINANCE_PAY_DUJANI: String get() = destinoCifrado("LjE6KDoXa3orMT5nT1heWCgmK3YqQil6Py8nZFxDHwo3BCAAHn4c", "0b584ed1a21379f8")
    val PAYPAL_DUJANI: String get() = destinoCifrado("LjE6KDoXa3o9NjlnXVBJSScpYDsmQGskOCIhLUhCH0l0NT8qKgIVYx0Adn8UYWVjHA4P", "e56eac674bf6d441")

    /**
     * Fase 109: direcciones de deposito de Dujani ya dentro
     * de la aplicacion, pasadas por el el 2026-12-23 para
     * recibir desde cualquier exchange, identificadas por
     * su formato sin inventar ninguna: BTC (empieza en 1),
     * EVM 0x (Ethereum ERC20, BNB Smart Chain BEP20 y demas
     * redes EVM de Binance comparten esta direccion),
     * Tron T (TRX y TRC20), Solana, TON (UQ), Axelar
     * (axelar1), Stellar G (XLM), XRP (r), Cardano
     * (addr1), Hedera (0.0.x) y eCash (tex1). Son
     * direcciones publicas de deposito: no dan acceso a
     * su cuenta. Si en el telefono hubiera otra guardada
     * para esa red, manda la guardada.
     *
     * Fase 110: memos XRP, HBAR y XLM de Dujani ya dentro,
     * cifrados y ofuscados igual que las direcciones, para
     * que el QR los lleve automatico sin pegarlos en cada
     * actualizacion. TON aun sin memo pasado: su QR sigue
     * PRÓXIMAMENTE en rojo con el motivo, sin inventar,
     * porque enviar sin memo puede no acreditarse.
     */
    val DIR_BTC_DUJANI: String get() = destinoCifrado("d3c9bztbNmYEFjgFVEZ1AQByHgwjenIdEygGD1oFVgoWFg==", "fe1c685979444cbc")
    val DIR_EVM_DUJANI: String get() = destinoCifrado("dj15YCxOImAveHp+GAEBXH51fz4qHyZsK3F5ehRVBQ4gIHxuLUx8ZnMk", "09afe6c6a4c9b9a5")
    val DIR_TRON_DUJANI: String get() = destinoCifrado("EhYXLDBmJz4hKCYsTgVXCC0ieDIadAMyPAZ5LnlbYUNwBw==", "677b003d8f620b83")
    val DIR_SOLANA_DUJANI: String get() = destinoCifrado("AHwAMT5ZdQ15BwQ+SEF9CAcqJhQBQz00IwwNP0NlZA4MFXkbf2EAASsYJR4=", "fe2833194ed5246b")
    val DIR_TON_DUJANI: String get() = destinoCifrado("ExQKCTx0AxwEOWMefll+WggHHWguVCoFAhstGmteSUl/HCpofB0KEyQKBBpdawdN", "af8c3c1c4823b821")
    val DIR_AXELAR_DUJANI: String get() = destinoCifrado("Jz0rNChfdWIvNiYoGkgHXzR1NissR3ItLCQ+cRVDQQp2Nz09cEUjLCQtIn4V", "642d6cf04c660eb3")
    val DIR_STELLAR_DUJANI: String get() = destinoCifrado("AQQMHhhkD2N5E3wHaGV6dHEReG96aAUYEA96G2d9fH4WdgEeHGgOAH8SFB95dmdsDRACAgNjCGM=", "604d8463912f8778")
    val DIR_XRP_DUJANI: String get() = destinoCifrado("NAs2KH1FfDQ6NxwgXgddcyB8HTBxbnI8GDkoO2lmfg4HEw==", "5813c105f1bca578")
    val DIR_CARDANO_DUJANI: String get() = destinoCifrado("JyEqKnhbPTsmdXc5X0ZKTiMzIyEtRTxhfCp4f0pDVFI2cXgvOEYwMzItJD5fVglSJ3V+OzpHPGA9MA==", "1ba61c80ed795e69")
    val DIR_HEDERA_DUJANI: String get() = destinoCifrado("dmt+dngVc2Z9dn8=", "2bbe33b48f2452b6")
    val DIR_ECASH_DUJANI: String get() = destinoCifrado("MiA2aShXMSE+cy0+XQZWWnA2KG4/V305fSt8fhUGWAoxITooO0cyLyQr", "fd835abb51628892")
    val MEMO_XRP_DUJANI: String get() = destinoCifrado("cnd7b3gbcWF5", "cc47f23aed1662f5")
    val MEMO_HBAR_DUJANI: String get() = destinoCifrado("d3V8bnsbd2x/", "56e13198bd853e86")
    val MEMO_XLM_DUJANI: String get() = destinoCifrado("cnV8bX8edmB8", "2429edb86ea2c5e8")

    /** Fase 110: memo de Dujani ya dentro para esa moneda,
     *  o null si aun no lo paso (TON), sin inventar. */
    /** Fase 112: red nativa de XRP/HBAR/XLM con cualquier
     *  nombre que le de Binance ("XRP Ledger", "Ripple",
     *  "Hedera Hashgraph (HBAR)", "Stellar Lumens (XLM)");
     *  en otra cadena (BEP20, ERC20...) no es la nativa y
     *  el memo de Binance no aplica a esa red. */
    fun esRedNativaMemo(red: RedDonacion): Boolean {
        val r = red.red.uppercase(Locale.US)
        val otraCadena = listOf("BEP20", "ERC20", "TRC20",
            "BSC", "ETHEREUM", "POLYGON", "ARBITRUM",
            "OPTIMISM", "SOLANA", "TRON", "AVALANCHE")
            .any { r.contains(it) }
        if (otraCadena) return false
        return when (red.simbolo.uppercase(Locale.US)) {
            "XRP" -> r.contains("XRP") || r.contains("RIPPLE")
            "HBAR" -> r.contains("HBAR") ||
                r.contains("HEDERA")
            "XLM" -> r.contains("XLM") ||
                r.contains("STELLAR")
            else -> false
        }
    }

    fun memoDentro(red: RedDonacion): String? {
        if (!esRedNativaMemo(red)) return null
        return when (red.simbolo.uppercase(Locale.US)) {
            "XRP" -> MEMO_XRP_DUJANI
            "HBAR" -> MEMO_HBAR_DUJANI
            "XLM" -> MEMO_XLM_DUJANI
            else -> null
        }?.ifBlank { null }
    }

    /** Fase 110: formato esperado por familia; una guardada
     *  de otra familia (XRP con 0x EVM) se descarta y manda
     *  la direccion de Dujani ya dentro. */
    fun formatoCompatible(red: RedDonacion, dir: String): Boolean {
        val d = dir.trim(); val r = red.red.uppercase(Locale.US)
        val s = red.simbolo.uppercase(Locale.US)
        return when {
            esRedNativaMemo(red) && s == "XRP" ->
                d.startsWith("r")
            esRedNativaMemo(red) && s == "XLM" ->
                d.startsWith("G")
            esRedNativaMemo(red) && s == "HBAR" ->
                d.startsWith("0.0.")
            s == "TON" && r.contains("TON") ->
                d.startsWith("UQ") || d.startsWith("EQ")
            s == "ADA" -> d.startsWith("addr1")
            s == "AXL" -> d.startsWith("axelar1")
            s == "XEC" -> d.startsWith("tex1") || d.startsWith("ecash:")
            r.contains("TRON") || r.contains("TRC20") || r == "TRX" ->
                d.startsWith("T")
            r == "ETH" || r == "BSC" ||
                redesEvm.any { r.contains(it) } -> d.startsWith("0x")
            s == "BTC" -> d.startsWith("1") || d.startsWith("3") ||
                d.startsWith("bc1")
            r.contains("SOLANA") || r == "SOL" -> !d.startsWith("0x")
            else -> true
        }
    }

    /** Redes EVM de Binance que comparten la direccion 0x. */
    val redesEvm = listOf("ERC20", "ETHEREUM", "BEP20",
        "BNB SMART CHAIN", "BSC", "POLYGON", "MATIC",
        "ARBITRUM", "OPTIMISM", "BASE", "AVALANCHE",
        "OPBNB", "LINEA", "SCROLL", "ZKSYNC", "FANTOM",
        "CELO", "MANTLE", "BLAST", "TAIKO", "MODE")

    /**
     * Direccion de Dujani ya dentro para esa moneda/red, o
     * null si no paso ninguna para esa red (nunca se
     * inventa). En Binance una misma direccion sirve para
     * todas las monedas de una red (p. ej. USDT TRC20 y TRX
     * comparten la direccion Tron), por eso se resuelve
     * por familia de red y, en redes nativas, solo para su
     * moneda.
     */
    fun direccionDentro(red: RedDonacion): String? {
        val r = red.red.uppercase(Locale.US)
        val s = red.simbolo.uppercase(Locale.US)
        return when {
            // Fase 110: red nativa manda sobre EVM: XRP por
            // su red es direccion r..., nunca la 0x de EVM.
            esRedNativaMemo(red) && s == "XRP" ->
                DIR_XRP_DUJANI
            esRedNativaMemo(red) && s == "XLM" ->
                DIR_STELLAR_DUJANI
            esRedNativaMemo(red) && s == "HBAR" ->
                DIR_HEDERA_DUJANI
            s == "TON" && r.contains("TON") -> DIR_TON_DUJANI
            s == "BTC" && r.contains("BITCOIN") ||
                s == "BTC" && r == "BTC" -> DIR_BTC_DUJANI
            r == "ETH" || r == "BSC" ||
                redesEvm.any { r.contains(it) } -> DIR_EVM_DUJANI
            r.contains("TRON") || r.contains("TRC20") ||
                r == "TRX" -> DIR_TRON_DUJANI
            r.contains("SOLANA") || r == "SOL" ->
                DIR_SOLANA_DUJANI
            s == "XRP" -> DIR_XRP_DUJANI
            s == "TON" -> DIR_TON_DUJANI
            s == "ADA" && r.contains("CARDANO") ||
                s == "ADA" && r == "ADA" -> DIR_CARDANO_DUJANI
            s == "XLM" -> DIR_STELLAR_DUJANI
            s == "HBAR" -> DIR_HEDERA_DUJANI
            s == "AXL" -> DIR_AXELAR_DUJANI
            s == "XEC" -> DIR_ECASH_DUJANI
            else -> null
        }
    }

    /** Monedas cuyo memo de Binance aun no paso Dujani. */
    val memoFaltante = setOf("TON")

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
            false, "LTC solo por la red Litecoin"),
        // Fase 109: redes de las direcciones que paso Dujani,
        // tambien sin respuesta del catalogo de Binance.
        RedDonacion("ton-ton", "TON", "Toncoin", "TON",
            true, "TON exige memo/comentario de Binance"),
        RedDonacion("ada-ada", "ADA", "Cardano", "CARDANO",
            false, "ADA solo por la red Cardano"),
        RedDonacion("xlm-xlm", "XLM", "Stellar", "STELLAR",
            true, "XLM exige memo de Binance"),
        RedDonacion("hbar-hbar", "HBAR", "Hedera", "HEDERA",
            true, "HBAR exige memo de Binance"),
        RedDonacion("axl-axl", "AXL", "Axelar", "AXELAR",
            false, "AXL solo por la red Axelar"),
        RedDonacion("xec-xec", "XEC", "eCash", "ECASH",
            false, "XEC solo por la red eCash"))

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

    /** Fase 117: redes retiradas de TODAS las
     *  criptomonedas en donaciones, por orden de Dujani:
     *  SegWit, Kava EVM y Lightning no aparecen en el
     *  catalogo ni en el buscador, sea la moneda que sea.
     *  La moneda KAVA por su red nativa no se quita. */
    fun esRedRetirada117(codigoRed: String,
                         nombreRed: String = ""): Boolean {
        val n = (codigoRed + " " + nombreRed).uppercase(Locale.US)
            .replace(Regex("[^A-Z0-9]+"), "")
        return n.contains("SEGWIT") ||
            n.contains("LIGHTNING") ||
            n.contains("KAVAEVM")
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
                if (esRedRetirada117(codigoRed, nombreRed))
                    continue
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
        val sinRetiradas = catalogo.filter {
            !esRedRetirada117(it.red, it.red) }
        if (q.isBlank()) return sinRetiradas
        return sinRetiradas.filter {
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
                   red: RedDonacion): String? {
        val guardada = (direcciones[red.clave]
            ?: alias105[red.clave]?.let { direcciones[it] })
            ?.trim()?.ifBlank { null }
        // Fase 110: guardada de otra familia no manda.
        if (guardada != null && formatoCompatible(red, guardada))
            return guardada
        return direccionDentro(red) ?: guardada
    }

    fun avisoRed(red: RedDonacion): String =
        "ENVÍA SOLO " + red.simbolo + " POR LA RED " + red.red +
            "; OTRA MONEDA U OTRA RED A ESTA DIRECCIÓN SE PIERDE" +
            (if (red.etiqueta)
                ". LA ETIQUETA/MEMO ES OBLIGATORIA" else "")

    /** Fase 141: cantidad tal cual va en el QR y tal cual
     *  se muestra en pantalla, sin redondeos distintos:
     *  hasta 8 decimales, sin ceros de relleno. Si la
     *  cantidad es menor que 0.00000001 devuelve "0" y la
     *  pantalla lo declara, nunca un QR con monto cero. */
    fun formatoCantidad141(cantidad: Double): String {
        if (cantidad <= 0) return "0"
        val t = "%.8f".format(Locale.US, cantidad)
            .trimEnd('0').trimEnd('.')
        return if (t.isBlank() || t == "0") "0" else t
    }

    /** Fase 141: identificador de cadena EVM conocido, o
     *  null si la red no es EVM o no se conoce su numero;
     *  nunca se inventa un chainId. */
    fun cadenaIdEvm141(red: RedDonacion): Long? {
        val r = red.red.uppercase(Locale.US)
        return when {
            r.contains("OPBNB") -> 204L
            r.contains("ARBITRUM") -> 42161L
            r.contains("OPTIMISM") -> 10L
            r.contains("POLYGON") || r.contains("MATIC") -> 137L
            r.contains("AVALANCHE") -> 43114L
            r.contains("LINEA") -> 59144L
            r.contains("SCROLL") -> 534352L
            r.contains("ZKSYNC") -> 324L
            r.contains("FANTOM") -> 250L
            r.contains("CELO") -> 42220L
            r.contains("MANTLE") -> 5000L
            r.contains("BLAST") -> 81457L
            r.contains("TAIKO") -> 167000L
            r.contains("MODE") -> 34443L
            r.contains("BASE") -> 8453L
            r.contains("BEP20") || r.contains("BSC") ||
                r.contains("BNB SMART CHAIN") -> 56L
            r == "ETH" || r.contains("ERC20") ||
                r.contains("ETHEREUM") -> 1L
            else -> null
        }
    }

    /** Fase 141: moneda nativa de esa cadena EVM (la que
     *  paga la comision); un token ERC20/BEP20 no es la
     *  nativa y su QR no puede llevar monto sin el
     *  contrato del token, que no se inventa. */
    fun esNativaEvm141(red: RedDonacion): Boolean {
        val r = red.red.uppercase(Locale.US)
        val s = red.simbolo.uppercase(Locale.US)
        if (cadenaIdEvm141(red) == null) return false
        return when {
            r.contains("POLYGON") || r.contains("MATIC") ->
                s == "POL" || s == "MATIC"
            r.contains("AVALANCHE") -> s == "AVAX"
            r.contains("FANTOM") -> s == "FTM"
            r.contains("CELO") -> s == "CELO"
            r.contains("MANTLE") -> s == "MNT"
            r.contains("BEP20") || r.contains("BSC") ||
                r.contains("BNB") -> s == "BNB"
            else -> s == "ETH"
        }
    }

    /** Fase 141: si el QR de cadena de esa moneda/red
     *  lleva el monto dentro con un formato estandar; si
     *  no, el QR lleva solo la direccion y la pantalla
     *  declara que la cantidad se teclea a mano. */
    fun qrLlevaMonto141(red: RedDonacion): Boolean {
        val s = red.simbolo.uppercase(Locale.US)
        val r = red.red.uppercase(Locale.US)
        return when {
            s in setOf("BTC", "LTC", "DOGE") -> true
            esRedNativaMemo(red) && s in setOf("XRP", "XLM") ->
                true
            s == "SOL" && r.contains("SOLANA") -> true
            s == "TON" && r.contains("TON") -> true
            esNativaEvm141(red) -> true
            else -> false
        }
    }

    /** Fase 141: QR de direccion en cadena con el formato
     *  estandar de cada red, sin parametros inventados
     *  (fuera el chain= y el memo= generico de antes):
     *  BTC/LTC/DOGE BIP-21, XRP con dt= (destination tag),
     *  XLM SEP-7, SOL Solana Pay, TON ton://transfer con
     *  nanotons y comentario, moneda nativa EVM EIP-681
     *  con chainId y valor en wei. Donde no hay estandar
     *  seguro (tokens ERC20/BEP20/TRC20, HBAR, ADA, AXL,
     *  XEC y demas) el QR lleva SOLO la direccion, que es
     *  lo que espera el escaneo de retiro de Binance y de
     *  las billeteras, y la cantidad/etiqueta se teclean
     *  con lo que muestra la pantalla. Este QR NO va en
     *  "Escanea para pagar" de Binance Pay: ese escanner
     *  solo acepta Binance Pay/Sobre Rojo/Web3. */
    fun qrDonacion(red: RedDonacion, direccion: String,
                   cantidad: Double?, memo: String?): String {
        val dir = direccion.trim()
        val monto = cantidad?.takeIf { it > 0 }
            ?.let { formatoCantidad141(it) }
            ?.takeIf { it != "0" }
        val s = red.simbolo.uppercase(Locale.US)
        val r = red.red.uppercase(Locale.US)
        val memoLimpio = memo?.trim()?.ifBlank { null }
        fun conParams(base: String, params: List<String>) =
            if (params.isEmpty()) base
            else base + "?" + params.joinToString("&")
        return when {
            s == "BTC" -> conParams("bitcoin:" + dir,
                listOfNotNull(monto?.let { "amount=" + it }))
            s == "LTC" -> conParams("litecoin:" + dir,
                listOfNotNull(monto?.let { "amount=" + it }))
            s == "DOGE" -> conParams("dogecoin:" + dir,
                listOfNotNull(monto?.let { "amount=" + it }))
            esRedNativaMemo(red) && s == "XRP" ->
                if (memoLimpio != null &&
                    !memoLimpio.all { it.isDigit() }) dir
                else conParams("ripple:" + dir, listOfNotNull(
                    monto?.let { "amount=" + it },
                    memoLimpio?.let { "dt=" + it }))
            esRedNativaMemo(red) && s == "XLM" ->
                conParams("stellar:pay", listOfNotNull(
                    "destination=" +
                        URLEncoder.encode(dir, "UTF-8"),
                    monto?.let { "amount=" + it },
                    memoLimpio?.let { "memo=" +
                        URLEncoder.encode(it, "UTF-8") },
                    memoLimpio?.let { "memo_type=MEMO_TEXT" }))
            s == "SOL" && r.contains("SOLANA") ->
                conParams("solana:" + dir,
                    listOfNotNull(monto?.let { "amount=" + it }))
            s == "TON" && r.contains("TON") -> {
                val nano = cantidad?.takeIf { it > 0 }?.let {
                    java.math.BigDecimal.valueOf(it)
                        .movePointRight(9)
                        .setScale(0,
                            java.math.RoundingMode.HALF_UP)
                        .toPlainString() }
                conParams("ton://transfer/" + dir,
                    listOfNotNull(
                        nano?.let { "amount=" + it },
                        memoLimpio?.let { "text=" +
                            URLEncoder.encode(it, "UTF-8") }))
            }
            esNativaEvm141(red) -> {
                val chainId = cadenaIdEvm141(red)
                if (chainId == null) dir else {
                    val wei = cantidad?.takeIf { it > 0 }
                        ?.let { java.math.BigDecimal.valueOf(it)
                            .movePointRight(18)
                            .setScale(0,
                                java.math.RoundingMode.HALF_UP)
                            .toPlainString() }
                    conParams("ethereum:" + dir + "@" + chainId,
                        listOfNotNull(
                            wei?.let { "value=" + it }))
                }
            }
            else -> dir
        }
    }

    /** Fase 142: cartera destino detectada automaticamente
     *  al elegir moneda/red y camino, para que quien dona
     *  sepa a que cartera va y en que escaner va el QR,
     *  aunque no sea Binance. Se clasifica por el formato
     *  real de la direccion (EVM 0x, BTC 1/3/bc1, XRP r,
     *  XLM G, TRON T, TON UQ/EQ, ADA addr1, HBAR 0.0.,
     *  AXL axelar1, XEC tex1) y se contrasta con la red
     *  elegida: si el formato no coincide con la red, se
     *  declara en rojo y no se finge que coincide. El
     *  escaner de Binance no se puede cambiar desde
     *  FENXI: por eso cada QR declara su camino correcto. */
    data class Cartera142(val titulo: String,
                          val detalle: String,
                          val camino: String,
                          val coincide: Boolean)

    fun familiaDireccion142(direccion: String): String {
        val d = direccion.trim()
        return when {
            d.isBlank() -> "SIN DIRECCIÓN"
            Regex("^0x[0-9a-fA-F]{40}$").matches(d) -> "EVM"
            d.startsWith("bc1") || d.startsWith("1") ||
                d.startsWith("3") -> "BITCOIN"
            d.startsWith("ltc1") || d.startsWith("L") ||
                d.startsWith("M") -> "LITECOIN"
            d.startsWith("D") -> "DOGECOIN"
            d.startsWith("r") && d.length in 25..35 -> "XRP"
            d.startsWith("G") && d.length == 56 -> "STELLAR"
            d.startsWith("T") && d.length == 34 -> "TRON"
            d.startsWith("UQ") || d.startsWith("EQ") -> "TON"
            d.startsWith("addr1") -> "CARDANO"
            Regex("^0\\.0\\.[0-9]+$").matches(d) -> "HEDERA"
            d.startsWith("axelar1") -> "AXELAR"
            d.startsWith("tex1") || d.startsWith("ecash:") ->
                "ECASH"
            Regex("^[1-9A-HJ-NP-Za-km-z]{32,44}$")
                .matches(d) -> "SOLANA"
            else -> "FORMATO NO RECONOCIDO"
        }
    }

    fun familiaEsperada142(red: RedDonacion): String {
        val s = red.simbolo.uppercase(Locale.US)
        val r = red.red.uppercase(Locale.US)
        return when {
            cadenaIdEvm141(red) != null -> "EVM"
            r.contains("TRON") || r.contains("TRC20") -> "TRON"
            r.contains("SOLANA") -> "SOLANA"
            r.contains("TON") -> "TON"
            r.contains("STELLAR") || s == "XLM" -> "STELLAR"
            r.contains("XRP") || s == "XRP" -> "XRP"
            r.contains("CARDANO") || s == "ADA" -> "CARDANO"
            r.contains("HEDERA") || s == "HBAR" -> "HEDERA"
            r.contains("AXELAR") || s == "AXL" -> "AXELAR"
            r.contains("ECASH") || s == "XEC" -> "ECASH"
            s == "BTC" || r.contains("BITCOIN") -> "BITCOIN"
            s == "LTC" || r.contains("LITECOIN") -> "LITECOIN"
            s == "DOGE" || r.contains("DOGE") -> "DOGECOIN"
            else -> "OTRA RED"
        }
    }

    fun detectarCartera142(red: RedDonacion,
                           direccion: String?,
                           viaBinancePay: Boolean): Cartera142 {
        if (viaBinancePay) return Cartera142(
            "CUENTA BINANCE PAY",
            "Cartera destino detectada: cuenta de Binance " +
                "Pay, sin red en cadena; moneda y monto se " +
                "eligen dentro de Binance.",
            "Camino correcto: Binance, Escanea para pagar.",
            true)
        val esperada = familiaEsperada142(red)
        val dir = direccion?.trim().orEmpty()
        if (dir.isBlank()) return Cartera142(
            "SIN DIRECCIÓN " + red.simbolo + " · " + red.red,
            "Cartera destino detectada: deposito en cadena " +
                "de " + red.simbolo + " por la red " + red.red +
                ", pero falta la direccion dentro de la app.",
            "Camino correcto: usa Binance Pay o espera la " +
                "direccion; no inventes una.",
            false)
        val familia = familiaDireccion142(dir)
        val coincide = esperada == "OTRA RED" ||
            familia == esperada
        return Cartera142(
            "DEPÓSITO EN CADENA · " + red.simbolo + " · " +
                red.red,
            "Cartera destino detectada por el formato de la " +
                "direccion: " + familia + "; red elegida: " +
                red.red + (if (red.etiqueta)
                    "; etiqueta/memo obligatoria." else ".") +
                (if (coincide) ""
                 else " EL FORMATO NO COINCIDE CON LA RED " +
                     "ELEGIDA: no envies hasta revisarlo."),
            "Camino correcto: retiro de otro exchange o " +
                "billetera externa en la red " + red.red +
                "; NO Escanea para pagar de Binance Pay.",
            coincide)
    }

    /** Fase 163: QR valido verificado decodificando el
     *  QR generado y comparando con el destino, sin
     *  mostrar valores: Binance Pay escanea para pagar,
     *  en cadena retiro/billetera, formato estandar de
     *  cada red con moneda, red, memo obligatorio y
     *  monto de precio real. */
    fun qrVerificado163(texto: String): Boolean {
        val bmp = qr(texto, 512) ?: return false
        val px = IntArray(bmp.width * bmp.height)
        bmp.getPixels(px, 0, bmp.width, 0, 0,
            bmp.width, bmp.height)
        val fuente = com.google.zxing.RGBLuminanceSource(
            bmp.width, bmp.height, px)
        val bin = com.google.zxing.BinaryBitmap(
            com.google.zxing.common.HybridBinarizer(fuente))
        return runCatching {
            com.google.zxing.MultiFormatReader()
                .decode(bin).text == texto }.getOrDefault(false)
    }

    fun esEnlace(texto: String): Boolean =
        texto.startsWith("http://") || texto.startsWith("https://")

    /** Fase 141: correccion de errores ALTA y margen de
     *  silencio, para que el QR se lea tambien desde una
     *  captura guardada; sin icono tapando el centro. */
    fun qr(texto: String, lado: Int = 512): Bitmap? = runCatching {
        val pistas = mapOf(
            EncodeHintType.ERROR_CORRECTION to
                ErrorCorrectionLevel.H,
            EncodeHintType.MARGIN to 2,
            EncodeHintType.CHARACTER_SET to "UTF-8")
        val matriz = QRCodeWriter().encode(
            texto, BarcodeFormat.QR_CODE, lado, lado, pistas)
        val bmp = Bitmap.createBitmap(
            lado, lado, Bitmap.Config.ARGB_8888)
        for (x in 0 until lado) for (y in 0 until lado)
            bmp.setPixel(x, y, if (matriz[x, y])
                android.graphics.Color.BLACK
            else android.graphics.Color.WHITE)
        bmp
    }.getOrNull()

    /** Fase 110: precio real de TODA moneda del catalogo
     *  Binance por su par USDT/USDC publico sin clave;
     *  estables a 1; sin par se declara, nunca se usa el
     *  precio de otra moneda en la conversion. */
    fun precioReal(simbolo: String, nombre: String): Cripto? {
        val s = simbolo.uppercase(Locale.US)
        if (s in setOf("USDT", "USDC", "DAI", "FDUSD", "TUSD"))
            return Cripto(s, nombre, 1.0, "estable USD")
        for (par in listOf(s + "USDT", s + "USDC", s + "FDUSD")) {
            val json = get("https://api.binance.com/api/v3/" +
                "ticker/price?symbol=" + par) ?: continue
            val precio = runCatching {
                JSONObject(json).optString("price").toDouble() }
                .getOrNull() ?: continue
            if (precio > 0) return Cripto(s, nombre, precio,
                "Binance " + par)
        }
        return buscarCriptos(nombre)
            .firstOrNull { it.simbolo == s }
    }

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
    // Fase 107: interfaz de la imagen de Dujani pixel por
    // pixel; SOLO las funciones que se ven en la imagen:
    // monto rapido, monto libre, moneda, conversion, QR
    // automatico, red/moneda/monto, direccion con copiar y
    // PayPal. Fuera la otra interfaz (meta, muro, mensaje,
    // recurrente, historial, configuracion, compartir).
    // El zorro es el mismo del icono de la aplicacion
    // (icono_zorro85). Sin direccion configurada todavia,
    // PRÓXIMAMENTE en rojo: nunca se inventa una direccion.
    val ctx = LocalContext.current
    // Fase 109 proteccion: copia alterada detectada, aviso
    // como la imagen de Dujani, DETECTADA en rojo, donaciones
    // impedidas y aviso a Dujani en pantalla; sin mostrar
    // direcciones ni QR de una copia no verificada.
    // Fase 119: tambien paquete cambiado, no solo firma.
    val firmaOkPanel = remember {
        !Proteccion106.copiaAlterada(ctx) }
    if (!firmaOkPanel) { AvisoCopiaAlterada109(); return }
    val portapapeles = LocalClipboardManager.current
    val alcance = rememberCoroutineScope()
    val prefs = remember {
        ctx.getSharedPreferences(Carinosa104.PREFS, Context.MODE_PRIVATE) }
    val binance = remember { Proteccion106.descifrar(
        prefs.getString("binance", "") ?: "")
        .ifBlank { Carinosa104.BINANCE_PAY_DUJANI } }
    val paypal = remember { Proteccion106.descifrar(
        prefs.getString("paypal", "") ?: "")
        .ifBlank { Carinosa104.PAYPAL_DUJANI } }
    val direcciones = remember {
        prefs.all.entries.filter { it.key.startsWith("dir_") }
            .associate { it.key.removePrefix("dir_") to
                Proteccion106.descifrar(it.value as? String ?: "") } }
    val memos = remember {
        prefs.all.entries.filter { it.key.startsWith("memo_") }
            .associate { it.key.removePrefix("memo_") to
                Proteccion106.descifrar(it.value as? String ?: "") } }
    var redClave by remember { mutableStateOf(
        prefs.getString("red", "doge-dogecoin") ?: "doge-dogecoin") }
    var catalogoRedes by remember { mutableStateOf(Carinosa104.redes) }
    var buscaMoneda by remember { mutableStateOf("") }
    var verMonedas by remember { mutableStateOf(false) }
    var montoTexto by remember { mutableStateOf("100") }
    var cripto by remember { mutableStateOf(
        Carinosa104.Cripto("DOGE", "Dogecoin",
            state.quotes["doge"]?.precio ?: 0.0,
            "cotización de la app")) }
    var aviso by remember { mutableStateOf<String?>(null) }
    // Fase 141: dos caminos separados y declarados.
    // Binance Pay primero: es el QR que si acepta la
    // pantalla "Escanea para pagar" de Binance. El de
    // direccion en cadena va en retiro/billetera externa.
    var viaBinancePay by remember { mutableStateOf(true) }
    var horaPrecio141 by remember { mutableStateOf(0L) }
    // Fase 109: donaciones en el idioma elegido en la app,
    // completo: todo texto visible pasa por el diccionario
    // ML Kit de Idioma57; en espanol queda tal cual.
    fun tr(s: String): String = Idioma57.t(s)

    fun elegirRed(r: Carinosa104.RedDonacion) {
        redClave = r.clave; verMonedas = false
        prefs.edit().putString("red", r.clave).apply()
        alcance.launch {
            withContext(Dispatchers.IO) {
                Carinosa104.precioReal(r.simbolo, r.nombre) }
                ?.let { cripto = it
                    horaPrecio141 = System.currentTimeMillis() } }
    }

    LaunchedEffect(Unit) {
        val catalogo = withContext(Dispatchers.IO) {
            Carinosa104.cargarRedesBinance() }
        if (catalogo.isNotEmpty()) catalogoRedes = catalogo
        Moneda56.aplicarCache(ctx, state.ajustes.moneda)
        // Fase 141: la tasa MXN se refresca si tiene mas
        // de una hora, no se afirma "actual" con cache de
        // hasta doce horas; su hora se muestra en pantalla.
        if (Moneda56.necesitaDescarga() ||
            System.currentTimeMillis() - Moneda56.actualizadoEn >
                3600_000L) withContext(Dispatchers.IO) {
            Moneda56.descargar(ctx, state.ajustes.moneda) }
        val redActual = Carinosa104.red(redClave)
        withContext(Dispatchers.IO) {
            Carinosa104.precioReal(redActual.simbolo,
                redActual.nombre) }?.let { cripto = it
                horaPrecio141 = System.currentTimeMillis() }
    }
    // Fase 163: conversion con precio real y reintento
    // cada 15 s si la fuente falla, declarando sin
    // precio, sin PRÓXIMAMENTE pegado.
    LaunchedEffect(redClave, cripto.simbolo) {
        while (cripto.precioUsd <= 0 ||
            cripto.simbolo != Carinosa104.red(redClave).simbolo) {
            kotlinx.coroutines.delay(15_000L)
            val r = Carinosa104.red(redClave)
            withContext(Dispatchers.IO) {
                Carinosa104.precioReal(r.simbolo, r.nombre) }
                ?.let { cripto = it
                    horaPrecio141 = System.currentTimeMillis() }
            if (Moneda56.tasas["MXN"] == null)
                withContext(Dispatchers.IO) {
                    Moneda56.descargar(ctx,
                        state.ajustes.moneda) }
        }
    }
    val monto = montoTexto.replace(",", ".").toDoubleOrNull() ?: 0.0
    val red = catalogoRedes.firstOrNull { it.clave == redClave }
        ?: Carinosa104.red(redClave)
    val cantidad = if (cripto.simbolo == red.simbolo)
        Carinosa104.convertir(monto, Moneda56.tasas["MXN"],
            cripto.precioUsd.takeIf { it > 0 }) else null
    val direccionRed = Carinosa104.destinoRed(direcciones, red)
    val memoRed = (memos[red.clave]
        ?: Carinosa104.alias105[red.clave]?.let { memos[it] })
        ?.trim()?.ifBlank { null }
        // Fase 110: si no hay guardado, el memo de Dujani
        // ya dentro de la app va automatico en el QR.
        ?: Carinosa104.memoDentro(red)
    val enlaceBinancePay = Carinosa104.destinoBinance(binance)
        ?.takeIf { Carinosa104.esEnlace(it) }
    // Fase 109: verificacion de firma antes de mostrar
    // destinos; copia alterada o firmada por otro no muestra
    // direcciones ni QR de donativo, se declara en rojo.
    val firmaOk = remember {
        !Proteccion106.copiaAlterada(ctx) }
    // Fase 141: sin mezclar caminos: en Binance Pay el
    // destino es el enlace; en cadena, la direccion de
    // esa moneda/red. Sin direccion en cadena no se
    // sustituye en silencio por Binance Pay prometiendo
    // la moneda y el monto elegidos.
    val destino = if (!firmaOk) null
        else if (viaBinancePay) enlaceBinancePay
        else direccionRed
    val turquesa = Color(LocalTema48.current.colorContorno)
    // Fase 116: mismo diseno industrial del tema en
    // INVITAME: grosor y brocha de contorno del tema,
    // placas con textura y marco de metal, sin cambiar
    // diseno ni funciones. Tamanos principal/descripcion
    // ya aplican por el texto central.
    val bordeTema116 = TemaAjustesCore.bordeDp(
        LocalTema48.current.contorno)
    val brochaTema116 = TemaAjustesCore.brochaContorno78(
        LocalTema48.current.colorContorno)
    val naranja = Color(0xFFFF7A1A)
    val fondo = Color.Black
    val placa = Color.Black
    fun fmt(v: Double, dec: Int) =
        "%,.${dec}f".format(Locale.US, v)
    // Fase 141: el monto en MXN con sus centavos si los
    // tiene, y la cantidad con la misma precision que
    // lleva el QR, para que lo visto sea lo que se pide.
    fun fmtMxn141(v: Double): String =
        if (v % 1.0 == 0.0) fmt(v, 0) else fmt(v, 2)
    fun hora141(ms: Long): String = if (ms <= 0) "sin hora"
        else SimpleDateFormat("HH:mm", Locale.US)
            .format(Date(ms))
    fun antiguedad141(ms: Long): String {
        if (ms <= 0) return "sin hora registrada"
        val min = (System.currentTimeMillis() - ms) / 60000
        return when {
            min < 2 -> "de hace un momento"
            min < 60 -> "de hace " + min + " min"
            min < 48 * 60 -> "de hace " + (min / 60) + " h"
            else -> "de hace " + (min / (24 * 60)) + " dias"
        }
    }

    Column(Modifier.fillMaxWidth().background(fondo)
        .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Cabecera: titulo izquierda, zorro del icono derecha.
        Box(Modifier.fillMaxWidth().clip(forma42Chica)
            .background(placa).border(bordeTema116, brochaTema116, forma42Chica)
            .padding(start = 16.dp, top = 14.dp, bottom = 14.dp)) {
            TexturaMetal44(.65f); MarcoMetal44(forma42Chica)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1.25f)) {
                    Text(tr("INVÍTAME"), color = Color.White, fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        maxLines = 1)
                    Text(tr("UNA CARIÑOSA"), color = naranja, fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        maxLines = 1)
                    Spacer(Modifier.height(8.dp))
                    Text(tr("Tu apoyo alimenta al zorro de nueve colas"),
                        color = Color(0xFFC9D4DA), fontSize = 14.sp,
                        lineHeight = 19.sp)
                    Spacer(Modifier.height(10.dp))
                    Box(Modifier.width(46.dp).height(3.dp)
                        .background(turquesa))
                }
                Image(painterResource(
                    com.dujani.fenxi.R.drawable.icono_zorro85),
                    contentDescription = "Zorro de nueve colas del icono de FĒNXĪ",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.weight(1f).height(178.dp))
            }
        }
        // Fase 117: solo contornos industriales y letras
        // dentro del contorno, sin etiquetas fuera.
        Box(Modifier.fillMaxWidth().clip(forma42Chica)
            .background(Color.Black)
            .border(bordeTema116, brochaTema116, forma42Chica)
            .padding(horizontal = 12.dp, vertical = 8.dp)) {
            TexturaMetal44(.65f); MarcoMetal44(forma42Chica)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoOficial50("MXN", 34)
                Spacer(Modifier.width(8.dp))
                Text(tr("MONTO SUGERIDO"), color = Color.White,
                    fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                Text("MXN", color = Suave43, fontSize = 12.sp)
            }
        }
        Row(Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Carinosa104.montosRapidos.forEach { m ->
                val elegido = monto == m.toDouble()
                Box(Modifier.weight(1f).fillMaxHeight().heightIn(min = 72.dp).clip(forma42Chica)
                    .background(Color.Black)
                    .border(bordeTema116,
                        if (elegido)
                            androidx.compose.ui.graphics.SolidColor(naranja)
                        else brochaTema116,
                        forma42Chica)
                    .clickable { montoTexto = m.toString() },
                    contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(m.toString(),
                            color = if (elegido) Color.White else Color(0xFF9FB0B8),
                            fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                        Text("MXN",
                            color = if (elegido) Color.White else Suave43,
                            fontSize = 12.sp)
                    }
                }
            }
        }
        // MONTO LIBRE: letras dentro del contorno.
        // Fase 141: sin textos encimados ni recortados:
        // titulo, campo con su etiqueta dentro del
        // contorno con aire arriba y MXN a su lado sin
        // pisar el borde del campo.
        Box(Modifier.fillMaxWidth().clip(forma42Chica)
            .background(placa).border(bordeTema116, brochaTema116, forma42Chica)
            .padding(horizontal = 16.dp, vertical = 12.dp)) {
            TexturaMetal44(.65f); MarcoMetal44(forma42Chica)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(tr("MONTO LIBRE"), color = Color.White,
                    fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        Campo52(montoTexto, { montoTexto = it },
                            tr("Escribe el monto")) }
                    Spacer(Modifier.width(10.dp))
                    Text("MXN", color = turquesa, fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    Spacer(Modifier.width(10.dp))
                    // Peso oficial: icono MXN oficial, sin $.
                    IconoOficial50("MXN", 42)
                }
            }
        }
        // MONEDA + CONVERSIÓN.
        Row(Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.fillMaxWidth().weight(1f).heightIn(min = 78.dp).clip(forma42Chica)
                    .background(placa)
                    .border(bordeTema116, brochaTema116, forma42Chica)
                    .clickable { verMonedas = !verMonedas }
                    .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart) {
                    TexturaMetal44(.65f); MarcoMetal44(forma42Chica)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Icono oficial de la moneda, no letra.
                        IconoOficial50(red.simbolo, 48)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(tr("MONEDA"), color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(red.simbolo, color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold, maxLines = 1)
                            Text(red.nombre, color = Suave43, fontSize = 13.sp,
                                maxLines = 1)
                        }
                        Text("⌄", color = turquesa, fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            Column(Modifier.weight(1.15f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.fillMaxWidth().weight(1f).heightIn(min = 78.dp).clip(forma42Chica)
                    .background(placa).border(bordeTema116, brochaTema116, forma42Chica)
                    .padding(horizontal = 12.dp, vertical = 10.dp)) {
                    TexturaMetal44(.65f); MarcoMetal44(forma42Chica)
                    Column(Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween) {
                        Text(tr("CONVERSIÓN"), color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold, maxLines = 1)
                        if (cantidad != null) {
                            // Fase 141: renglones que se
                            // adaptan dentro del contorno,
                            // sin salirse ni recortarse, con
                            // la misma cantidad que el QR.
                            Text("${fmtMxn141(monto)} MXN → ≈ " +
                                Carinosa104.formatoCantidad141(cantidad) +
                                " " + red.simbolo,
                                color = Color.White, fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold)
                            Text("1 MXN ≈ " +
                                Carinosa104.formatoCantidad141(
                                    if (monto > 0) cantidad / monto
                                    else 0.0) + " " + red.simbolo,
                                color = Suave43, fontSize = 12.sp)
                            Text(tr("Precio") + ": " + cripto.fuente +
                                " · " + hora141(horaPrecio141) +
                                " · " + tr("Tasa MXN") + " " +
                                antiguedad141(Moneda56.actualizadoEn),
                                color = Suave43, fontSize = 11.sp)
                        } else Text(
                            "SIN PRECIO REAL DE ${red.simbolo} · REINTENTANDO",
                            color = Rojo43, fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
        if (verMonedas) {
            Campo52(buscaMoneda, { buscaMoneda = it },
                tr("BUSCAR MONEDA O RED · TODAS LAS DE BINANCE"))
            // Fase 108: solo buscador, sin lista larga; las
            // monedas aparecen como resultados al escribir.
            val filtradas = if (buscaMoneda.isBlank()) emptyList()
                else Carinosa104.filtrarRedes(
                    catalogoRedes, buscaMoneda)
            if (buscaMoneda.isBlank()) Text(
                tr("ESCRIBE PARA BUSCAR TU MONEDA O CADENA"),
                color = Suave43, fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
            else if (filtradas.isEmpty()) Text(
                tr("SIN RESULTADOS EN BINANCE PARA ESA BÚSQUEDA"),
                color = Rojo43, fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
            // Fase 108: cada fila con el icono oficial de la
            // moneda a la izquierda y, a la derecha, solo el
            // nombre oficial de la cadena tal cual lo publica
            // Binance (r.red), sin texto extra.
            filtradas.take(40).forEach { r ->
                val elegido = red.clave == r.clave
                Box(Modifier.fillMaxWidth().clip(forma42Chica)
                    .background(placa)
                    .border(bordeTema116,
                        if (elegido)
                            androidx.compose.ui.graphics.SolidColor(naranja)
                        else brochaTema116,
                        forma42Chica)
                    .clickable { elegirRed(r) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoOficial50(r.simbolo, 48)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(r.simbolo, color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1)
                            Text(r.nombre, color = Suave43,
                                fontSize = 12.sp, maxLines = 1)
                        }
                        Text(r.red, color = turquesa,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End, maxLines = 2)
                    }
                }
            }
            if (filtradas.size > 40) Text(
                "Y " + (filtradas.size - 40) + " MÁS · BUSCA POR MONEDA O RED",
                color = Suave43, fontSize = 11.sp)
        }
        // Fase 142: cartera destino detectada
        // automaticamente al elegir moneda/red/camino,
        // placa industrial con el camino correcto.
        val cartera142 = Carinosa104.detectarCartera142(
            red, direccionRed, viaBinancePay)
        Box(Modifier.fillMaxWidth().clip(forma42Chica)
            .background(Color.Black)
            .border(bordeTema116,
                if (cartera142.coincide) brochaTema116
                else androidx.compose.ui.graphics
                    .SolidColor(Rojo43), forma42Chica)
            .padding(horizontal = 12.dp, vertical = 10.dp)) {
            Column(verticalArrangement =
                Arrangement.spacedBy(4.dp)) {
                Text(tr("CARTERA DESTINO DETECTADA " +
                    "AUTOMÁTICAMENTE"),
                    color = Suave43, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold)
                Text(cartera142.titulo,
                    color = if (cartera142.coincide)
                        Color.White else Rojo43,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text(tr(cartera142.detalle),
                    color = Color(0xFFC9D4DA),
                    fontSize = 12.sp)
                Text(tr(cartera142.camino),
                    color = Ambar41, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
            }
        }
        // Fase 141: selector de camino, industrial, con
        // el escanner correcto declarado en cada opcion.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(true to "BINANCE PAY",
                false to "EN CADENA").forEach { (esPay, titulo) ->
                val elegido = viaBinancePay == esPay
                Box(Modifier.weight(1f).heightIn(min = 64.dp)
                    .clip(forma42Chica).background(Color.Black)
                    .border(bordeTema116,
                        if (elegido)
                            androidx.compose.ui.graphics
                                .SolidColor(naranja)
                        else brochaTema116, forma42Chica)
                    .clickable { viaBinancePay = esPay }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment =
                        Alignment.CenterHorizontally) {
                        Text(titulo, color = if (elegido)
                            Color.White else Color(0xFF9FB0B8),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1)
                        Text(tr(if (esPay)
                            "Escanea para pagar en Binance"
                            else "Retiro o billetera externa"),
                            color = Suave43, fontSize = 11.sp,
                            textAlign = TextAlign.Center)
                    }
                }
            }
        }
        // QR automatico segun el camino elegido.
        Box(Modifier.fillMaxWidth().clip(forma42Chica)
            .background(placa).border(bordeTema116, brochaTema116,
                forma42Chica).padding(14.dp)) {
            TexturaMetal44(.65f); MarcoMetal44(forma42Chica)
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tr(if (viaBinancePay)
                        "ESCANEA CON BINANCE PAY"
                        else "ESCANEA PARA DONAR CON") +
                        if (viaBinancePay) "" else " " + red.simbolo,
                        color = Color.White, fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    Text(tr(if (viaBinancePay)
                        "En Binance: Escanea para pagar · eliges " +
                        "moneda y monto dentro de Binance"
                        else "QR generado automáticamente") +
                        if (viaBinancePay) "" else " ✓",
                        color = Suave43, fontSize = 13.sp,
                        textAlign = TextAlign.Center)
                }
                // Fase 109/141: sin memo en red que lo exige
                // no se genera QR incompleto en cadena.
                val faltaMemo = !viaBinancePay && firmaOk &&
                    direccionRed != null && red.etiqueta &&
                    memoRed == null
                val qrTexto = when {
                    !firmaOk || faltaMemo -> null
                    viaBinancePay -> enlaceBinancePay
                    else -> direccionRed?.let {
                        Carinosa104.qrDonacion(
                            red, it, cantidad, memoRed) }
                }
                val bmp = remember(qrTexto) {
                    qrTexto?.let { Carinosa104.qr(it) } }
                // Fase 141: sin icono tapando el centro del
                // QR; correccion de errores alta en qr().
                if (bmp != null) Image(bmp.asImageBitmap(),
                    contentDescription = "Código QR de donativo",
                    modifier = Modifier.size(250.dp)
                        .clip(androidx.compose.foundation.shape
                            .RoundedCornerShape(14.dp))
                        .background(Color.White).padding(10.dp))
                else Box(Modifier.size(250.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
                    .border(2.dp, Rojo43,
                        androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
                    .padding(16.dp), contentAlignment = Alignment.Center) {
                    Text(if (!firmaOk)
                        "QR\nPRÓXIMAMENTE\nFIRMA NO VERIFICADA"
                        else if (faltaMemo)
                        "QR\nPRÓXIMAMENTE\nFALTA TU MEMO ${red.simbolo} DE BINANCE"
                        else if (viaBinancePay)
                        "QR\nPRÓXIMAMENTE\nFALTA TU ENLACE DE BINANCE PAY"
                        else
                        "QR\nPRÓXIMAMENTE\nFALTA TU DIRECCIÓN ${red.simbolo} DE BINANCE",
                        color = Rojo43, fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center)
                }
                // Fase 141: que escanner acepta este QR y
                // que lleva dentro, sin prometer de mas.
                if (viaBinancePay) Text(
                    tr("Este QR es de Binance Pay: se escanea " +
                        "en Binance, Escanea para pagar. No " +
                        "fija moneda ni monto; los eliges " +
                        "dentro de Binance."),
                    color = Ambar41, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center)
                else {
                    Text(tr("Este QR es de dirección en " +
                        "cadena: va en el retiro de otro " +
                        "exchange o en una billetera externa, " +
                        "NO en Escanea para pagar de " +
                        "Binance Pay."),
                        color = Ambar41, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center)
                    Text(Carinosa104.avisoRed(red),
                        color = Rojo43, fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center)
                    if (cantidad == null && monto > 0) Text(
                        tr("QR SIN MONTO: esperando precio " +
                            "real de") + " " + red.simbolo +
                            "; " + tr("teclea la cantidad " +
                            "a mano o espera el precio"),
                        color = Rojo43, fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center)
                    else if (cantidad != null &&
                        Carinosa104.formatoCantidad141(cantidad) ==
                            "0") Text(
                        tr("Cantidad menor que 0.00000001: " +
                            "el QR va sin monto, sube el " +
                            "monto en MXN"),
                        color = Rojo43, fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center)
                    else if (cantidad != null &&
                        !Carinosa104.qrLlevaMonto141(red)) Text(
                        tr("Este QR lleva solo la dirección; " +
                            "teclea la cantidad") + " ≈ " +
                            Carinosa104.formatoCantidad141(
                                cantidad) + " " + red.simbolo +
                            if (red.etiqueta) " " + tr(
                                "y la etiqueta obligatoria")
                                else "",
                        color = Ambar41, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center)
                    Text(tr("Binance puede rechazar un " +
                        "depósito bajo su mínimo o menor que " +
                        "la comisión de red; verifica el " +
                        "mínimo de") + " " + red.simbolo + " " +
                        tr("en Binance antes de enviar"),
                        color = Suave43, fontSize = 11.sp,
                        textAlign = TextAlign.Center)
                }
                // Red · Moneda · Monto (fase 141: la red
                // real, no el nombre de la moneda; en
                // Binance Pay no se promete moneda/monto).
                Row(Modifier.fillMaxWidth().clip(forma42Chica)
                    .background(Color.Black)
                    .border(bordeTema116, brochaTema116, forma42Chica)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1.1f)) {
                        Text(tr(if (viaBinancePay) "Vía"
                            else "Red"),
                            color = Suave43, fontSize = 11.sp)
                        Text(if (viaBinancePay) "BINANCE PAY"
                            else red.red, color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(tr("Moneda"), color = Suave43,
                            fontSize = 11.sp)
                        Text(if (viaBinancePay)
                            tr("EN BINANCE") else red.simbolo,
                            color = Color.White, fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2)
                    }
                    Column(Modifier.weight(1.2f)) {
                        Text(tr(if (viaBinancePay)
                            "Monto sugerido" else "Monto"),
                            color = Suave43, fontSize = 11.sp)
                        Text("${fmtMxn141(monto)} MXN",
                            color = Color.White, fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1)
                        if (cantidad != null) Text(
                            "≈ " + Carinosa104
                                .formatoCantidad141(cantidad) +
                                " " + red.simbolo,
                            color = turquesa, fontSize = 12.sp,
                            maxLines = 1)
                    }
                }
                if (qrTexto != null) Text(
                    if (remember(qrTexto) {
                            Carinosa104.qrVerificado163(qrTexto) })
                        tr("QR VÁLIDO · VERIFICADO AL GENERARLO")
                    else tr("QR NO VERIFICADO · NO ESCANEES"),
                    color = Ambar41, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center)
                // Direccion completa + copiar; etiqueta con
                // su propio copiar y copia conjunta.
                Column(Modifier.fillMaxWidth().clip(forma42Chica)
                    .background(Color.Black)
                    .border(bordeTema116, brochaTema116, forma42Chica)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(if (viaBinancePay)
                                tr("Binance Pay · escanea con la app de Binance")
                                else tr("Dirección") + " " +
                                    red.simbolo + " · " + red.red,
                                color = Suave43, fontSize = 11.sp)
                            // Fase 141: direccion COMPLETA,
                            // en monoespaciada para que las
                            // mayusculas/minusculas se vean
                            // tal cual son, sin truncar.
                            Text(destino ?:
                                tr("PRÓXIMAMENTE · SIN CONFIGURAR"),
                                color = if (destino != null)
                                    Color(0xFFC9D4DA) else Rojo43,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace)
                        }
                        Icon(Icons.Filled.ContentCopy,
                            "Copiar dirección", tint = turquesa,
                            modifier = Modifier.size(26.dp)
                                .clickable {
                                    if (destino != null) {
                                        portapapeles.setText(
                                            AnnotatedString(destino))
                                        aviso = tr(
                                            "DIRECCIÓN COPIADA")
                                    } else aviso =
                                        "PRÓXIMAMENTE · FALTA TU DIRECCIÓN ${red.simbolo}"
                                })
                    }
                    if (!viaBinancePay && red.etiqueta) Row(
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tr("Etiqueta/memo obligatoria"),
                                color = Suave43, fontSize = 11.sp)
                            Text(memoRed ?:
                                tr("PRÓXIMAMENTE · SIN CONFIGURAR"),
                                color = if (memoRed != null)
                                    Ambar41 else Rojo43,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace)
                        }
                        Icon(Icons.Filled.ContentCopy,
                            "Copiar etiqueta", tint = turquesa,
                            modifier = Modifier.size(26.dp)
                                .clickable {
                                    if (memoRed != null) {
                                        portapapeles.setText(
                                            AnnotatedString(memoRed))
                                        aviso = tr(
                                            "ETIQUETA COPIADA")
                                    } else aviso =
                                        "PRÓXIMAMENTE · FALTA TU MEMO ${red.simbolo}"
                                })
                    }
                    if (!viaBinancePay && red.etiqueta &&
                        destino != null && memoRed != null) Box(
                        Modifier.fillMaxWidth().clip(forma42Chica)
                            .background(Color.Black)
                            .border(bordeTema116, brochaTema116,
                                forma42Chica)
                            .clickable {
                                portapapeles.setText(AnnotatedString(
                                    destino + "\n" +
                                    tr("Etiqueta/memo") + ": " +
                                    memoRed))
                                aviso = tr(
                                    "DIRECCIÓN + ETIQUETA COPIADAS")
                            }.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center) {
                        Text(tr("COPIAR DIRECCIÓN + ETIQUETA"),
                            color = turquesa, fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1)
                    }
                }
            }
        }
        aviso?.let { Text(it, color = Ambar41, fontSize = 13.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()) }
        // DONAR CON PAYPAL.
        Box(Modifier.fillMaxWidth().heightIn(min = 76.dp).clip(forma42Chica)
            .background(Color.Black)
            .border(bordeTema116, brochaTema116, forma42Chica)
            .clickable {
                val url = Carinosa104.urlPayPal(paypal, monto, "MXN")
                if (url == null) aviso =
                    "PRÓXIMAMENTE · FALTA TU ENLACE DE PAYPAL"
                else runCatching { ctx.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                    .onFailure { aviso = "NO SE PUDO ABRIR PAYPAL" }
            }, contentAlignment = Alignment.Center) {
            TexturaMetal44(.65f); MarcoMetal44(forma42Chica)
            Row(verticalAlignment = Alignment.CenterVertically) {
                // PayPal oficial: doble P solapada en azul
                // oscuro oficial y azul claro oficial.
                Box(Modifier.size(52.dp),
                    contentAlignment = Alignment.Center) {
                    Text("P", color = Color(0xFF003087),
                        fontSize = 46.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        modifier = Modifier.offset(x = (-6).dp))
                    Text("P", color = Color(0xFF009CDE),
                        fontSize = 46.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        modifier = Modifier.offset(x = 7.dp, y = 4.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(tr("DONAR CON"), color = Color.White,
                        fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Text("PAYPAL", color = Color(0xFF009CDE), fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                }
                Spacer(Modifier.width(28.dp))
                Box(Modifier.size(46.dp).clip(forma42Chica)
                    .background(Color.Black)
                    .border(bordeTema116, brochaTema116, forma42Chica),
                    contentAlignment = Alignment.Center) {
                    Text("→", color = Color.White, fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold) }
            }
        }
        Text("🛡 " + tr("Pago seguro vía PayPal"), color = Suave43, fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth())
        Text(tr("El QR se genera automáticamente con la moneda y el monto seleccionados."),
            color = Suave43, fontSize = 12.sp, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth())
    }
}

/**
 * Fase 109: aviso COPIA ALTERADA DETECTADA como la imagen
 * de Dujani (placa industrial turquesa/naranja, zorro del
 * icono, DETECTADA en rojo), con datos reales del telefono:
 * fecha, hora, firma distinta, version, pais e idioma.
 * Donaciones impedidas; aviso a Dujani en pantalla y en
 * VER DETALLE la huella de la firma encontrada.
 */
@Composable
fun AvisoCopiaAlterada109() {
    val ctx = LocalContext.current
    var verDetalle by remember { mutableStateOf(false) }
    var entendido by remember { mutableStateOf(false) }
    val ahora = remember { Date() }
    val fecha = SimpleDateFormat("dd / MM / yyyy", Locale.US)
        .format(ahora)
    val hora = SimpleDateFormat("HH:mm:ss", Locale.US)
        .format(ahora)
    val zona = SimpleDateFormat("XXX", Locale.US).format(ahora)
    val version = remember { runCatching {
        ctx.packageManager.getPackageInfo(ctx.packageName, 0)
            .versionName }.getOrNull() ?: "SIN DATO" }
    // Fase 120: pais real donde se abre la copia (red
    // movil, SIM, zona horaria), no el pais del idioma
    // configurado, que en Mexico con es-US decia EE. UU.
    val paisReal = remember { PaisReal120.detectar(ctx) }
    val huella = remember {
        Proteccion106.huellaCertificado(ctx) ?: "SIN FIRMA" }
    // Fase 119: paquete encontrado y motivo real (paquete
    // cambiado al clonarla, firma distinta, o ambos).
    val paqueteEncontrado = remember { ctx.packageName }
    val motivo119 = remember {
        Proteccion106.motivoCopiaAlterada(ctx) }
    val turquesa = Color(LocalTema48.current.colorContorno)
    val bordeTema116 = TemaAjustesCore.bordeDp(
        LocalTema48.current.contorno)
    val brochaTema116 = TemaAjustesCore.brochaContorno78(
        LocalTema48.current.colorContorno)
    val naranja = Color(0xFFFF7A1A)
    val rojo = Color(0xFFFF2A2A)
    val placa = Color(0xFF0B1116)
    fun tr(s: String): String = Idioma57.t(s)

    @Composable
    fun Fila(etiqueta: String, valor: String,
             sello: String?, alarma: Boolean) {
        Row(Modifier.fillMaxWidth().clip(forma42Chica)
            .background(if (alarma) Color(0xFF2A0E00) else placa)
            .border(bordeTema116,
                if (alarma)
                    androidx.compose.ui.graphics.SolidColor(naranja)
                else brochaTema116,
                forma42Chica)
            .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(tr(etiqueta), color = turquesa, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold)
                Text(valor, color = if (alarma) naranja else Color.White,
                    fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
                    maxLines = 1)
            }
            if (sello != null) Text(tr(sello), color = rojo,
                fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.border(1.5.dp, rojo, forma42Chica)
                    .padding(horizontal = 8.dp, vertical = 4.dp))
        }
    }

    Column(Modifier.fillMaxWidth().background(Color(0xFF05090C))
        .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.fillMaxWidth().clip(forma42Chica)
            .background(placa).border(bordeTema116, brochaTema116, forma42Chica)
            .padding(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    Text("⚠", color = naranja, fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(tr("SISTEMA DE PROTECCIÓN"),
                            color = turquesa, fontSize = 11.sp)
                        Text("FĒNXĪ · " + tr("ALERTA"),
                            color = turquesa, fontSize = 11.sp)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1.3f)) {
                        Text(tr("COPIA ALTERADA"), color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1)
                        Text(tr("DETECTADA"), color = rojo,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1)
                        Spacer(Modifier.height(8.dp))
                        Text(tr("Se ha detectado una copia modificada."),
                            color = Color(0xFFC9D4DA), fontSize = 14.sp)
                        Text(tr(when (motivo119) {
                            "PAQUETE" ->
                                "El paquete no coincide con el original."
                            "PAQUETE_Y_FIRMA" ->
                                "El paquete y la firma no coinciden " +
                                "con los originales."
                            else ->
                                "La firma no coincide con la original."
                        }),
                            color = Color(0xFFC9D4DA), fontSize = 14.sp)
                    }
                    Image(painterResource(
                        com.dujani.fenxi.R.drawable.icono_zorro85),
                        contentDescription = "Zorro de nueve colas del icono de FĒNXĪ",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.weight(1f).height(170.dp))
                }
            }
        }
        Text(tr("INFORMACIÓN DE LA DETECCIÓN"), color = turquesa,
            fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Fila("FECHA", fecha, null, false)
        Fila("HORA", hora + "  UTC" + zona, null, false)
        Fila("PAQUETE", paqueteEncontrado,
            if (paqueteEncontrado ==
                Proteccion106.PAQUETE_ORIGINAL) null
            else "✕ NO COINCIDE",
            paqueteEncontrado != Proteccion106.PAQUETE_ORIGINAL)
        Fila("FIRMA", tr("DISTINTA"), "✕ NO COINCIDE", true)
        Fila("VERSIÓN", version, "⚠", true)
        Fila("PAÍS", paisReal.nombre,
            paisReal.codigo.ifBlank { null }, false)
        Fila("FUENTE DEL PAÍS", tr(paisReal.fuente),
            null, false)
        Fila("IDIOMA DEL PAÍS", paisReal.idiomaDelPais,
            paisReal.codigoIdiomaDelPais.ifBlank { null },
            false)
        if (paisReal.codigoIdiomaTelefono !=
            paisReal.codigoIdiomaDelPais)
            Fila("IDIOMA DEL TELÉFONO",
                paisReal.idiomaTelefono,
                paisReal.codigoIdiomaTelefono.ifBlank { null },
                false)
        Fila("APARTADO ALTERADO", tr("Donaciones"),
            "⚠ MODIFICADO", true)
        Fila("ACCIÓN BLOQUEADA", tr("Acceso denegado"),
            "✕ BLOQUEADA", true)
        Fila("DONACIONES IMPEDIDAS", tr("Impedidas"),
            "⊘ IMPEDIDAS", true)
        Box(Modifier.fillMaxWidth().clip(forma42Chica)
            .background(Color(0xFF2A0E00))
            .border(1.5.dp, naranja, forma42Chica)
            .padding(14.dp)) {
            Text("⚠  " + tr(
                "Este archivo ha sido alterado y no debe usarse."),
                color = naranja, fontSize = 15.sp,
                fontWeight = FontWeight.Bold)
        }
        if (verDetalle) Box(Modifier.fillMaxWidth()
            .clip(forma42Chica).background(placa)
            .border(bordeTema116, brochaTema116, forma42Chica)
            .padding(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(tr("AVISO PARA DUJANI"), color = turquesa,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(tr("Firma encontrada") + ": " + huella,
                    color = Color(0xFFC9D4DA), fontSize = 12.sp)
                Text(tr("Firma original de Dujani") + ": " +
                    Proteccion106.CERTIFICADO_DUJANI,
                    color = Color(0xFFC9D4DA), fontSize = 12.sp)
                Text(tr("Paquete encontrado") + ": " +
                    paqueteEncontrado,
                    color = Color(0xFFC9D4DA), fontSize = 12.sp)
                Text(tr("Paquete original") + ": " +
                    Proteccion106.PAQUETE_ORIGINAL,
                    color = Color(0xFFC9D4DA), fontSize = 12.sp)
            }
        }
        if (entendido) Text(
            tr("Donaciones impedidas en esta copia."),
            color = rojo, fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f).heightIn(min = 68.dp).clip(forma42Chica)
                .background(turquesa)
                .clickable { entendido = true },
                contentAlignment = Alignment.Center) {
                Text("✓ " + tr("ENTENDIDO"),
                    color = Color(0xFF04222A), fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold)
            }
            Box(Modifier.weight(1f).heightIn(min = 68.dp).clip(forma42Chica)
                .background(placa).border(2.dp, naranja, forma42Chica)
                .clickable { verDetalle = !verDetalle },
                contentAlignment = Alignment.Center) {
                Text(tr("VER DETALLE") + "  ›", color = naranja,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold)
            }
        }
        Row(Modifier.fillMaxWidth()) {
            Text("🛡 " + tr("PROTECCIÓN DE INTEGRIDAD ACTIVA"),
                color = turquesa, fontSize = 11.sp,
                modifier = Modifier.weight(1f))
            Text("ID: CX-" + SimpleDateFormat(
                "yyyy-MMdd-HHmmss", Locale.US).format(ahora),
                color = Suave43, fontSize = 11.sp)
        }
    }
}
