package com.dujani.cryptoalert.ballenas

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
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
import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.math.abs

// ---------- Ballenas integral (fase 24, imagen FASE 5 · BALLENAS) ----------
// Dos motores:
//  1. Monitoreo total: fuentes públicas reales ya integradas
//     (Kraken trades/libro, mempool.space, Blockscout, Horizon,
//     Hedera, XRPL, Yahoo volumen, SEC Form 4) + conectores de
//     proveedores con clave del usuario cuando existan.
//  2. Inteligencia AI: clasificación 23, confianza con evidencias,
//     deduplicación entre fuentes y alertas con enfriamiento.
// Reglas duras: sin clave del proveedor = PRÓXIMAMENTE rojo con
// motivo; claves cifradas AES-256-GCM + Android Keystore, nunca en
// código/APK/repositorio/logs; sin scraping contra TOS ni
// endpoints inventados; destino «no identificado» si no hay
// dirección conocida con fuente; interpretación prudente siempre.

/** Clasificación integral: 23 categorías de movimiento. */
enum class ClaseBallena(val etiqueta: String) {
    COMPRA_MASIVA("Compra masiva"),
    VENTA_MASIVA("Venta masiva"),
    HACIA_EXCHANGE("Hacia exchange"),
    DESDE_EXCHANGE("Desde exchange"),
    ENTRE_EXCHANGES("Entre exchanges"),
    ACUMULACION("Acumulación"),
    DISTRIBUCION("Distribución"),
    BILLETERA_FRIA("Posible billetera fría"),
    BILLETERA_CALIENTE("Posible billetera caliente"),
    STABLECOIN_ENTRADA("Stablecoin: entrada"),
    STABLECOIN_SALIDA("Stablecoin: salida"),
    MINERO("Minero / validador"),
    ETF_FLUJO("Flujo ETF"),
    DEFI_DEPOSITO("Depósito DeFi"),
    DEFI_RETIRO("Retiro DeFi"),
    PUENTE("Puente entre redes"),
    OTC_PROBABLE("OTC probable"),
    INSIDER("Insider declarado (SEC)"),
    VOLUMEN_INUSUAL("Volumen inusual"),
    DESEQUILIBRIO_LIBRO("Desequilibrio del libro"),
    DORMIDA_ACTIVADA("Billetera dormida activada"),
    SMART_MONEY("Smart money (proveedor)"),
    NO_IDENTIFICADA("No identificada")
}

/** Modelo unificado: cualquier fuente entra con esta forma. */
data class MovimientoUnificado(
    val hash: String,
    val assetId: String,
    val simbolo: String,
    val clase: ClaseBallena,
    val cantidad: Double,
    val valorUsd: Double?,
    val horaEn: Long,
    val origen: String?,
    val destino: String?,
    val red: String,
    val fuentes: List<String>,
    val enlace: String,
    val confianza: Int,
    val evidencias: List<String>
) {
    val interpretacion: String
        get() = "Interpretación prudente: no confirma intención. " +
            "Un movimiento grande no implica compra o venta futura; " +
            "úsalo como contexto, no como orden."
}

/** Huella de deduplicación entre fuentes del mismo movimiento. */
fun huellaMovimiento(
    assetId: String, cantidad: Double, horaEn: Long, hash: String
): String {
    val hashLimpio = hash.trim().lowercase()
    if (hashLimpio.length >= 16 && !hashLimpio.startsWith("kraken-")) {
        return "tx:$hashLimpio"
    }
    // Sin hash on-chain: activo + cantidad redondeada + ventana 10 min.
    val ventana = horaEn / 600_000L
    return "m:$assetId:${String.format("%.4f", cantidad)}:$ventana"
}

/**
 * Deduplica movimientos de varias fuentes: mismo hash o misma
 * huella = un solo movimiento con todas las fuentes y la mayor
 * confianza. Nunca duplica tarjetas como las 3 S&P de fase 22.
 */
fun deduplicarMovimientos(
    movimientos: List<MovimientoUnificado>
): List<MovimientoUnificado> {
    val porHuella = LinkedHashMap<String, MovimientoUnificado>()
    for (m in movimientos) {
        val huella = huellaMovimiento(m.assetId, m.cantidad, m.horaEn, m.hash)
        val previo = porHuella[huella]
        porHuella[huella] = if (previo == null) m else previo.copy(
            fuentes = (previo.fuentes + m.fuentes).distinct(),
            confianza = maxOf(previo.confianza, m.confianza),
            evidencias = (previo.evidencias + m.evidencias).distinct(),
            valorUsd = previo.valorUsd ?: m.valorUsd,
            origen = previo.origen ?: m.origen,
            destino = previo.destino ?: m.destino
        )
    }
    return porHuella.values.sortedByDescending { it.horaEn }
}

/** Clasifica un movimiento público real en las 23 categorías. */
fun clasificarMovimiento(m: MovimientoGrande): ClaseBallena {
    val simbolo = m.simbolo.uppercase()
    val esStable = simbolo in setOf("USDT", "USDC", "DAI", "FDUSD")
    return when (m.tipo) {
        TipoMovimiento.COMPRA_GRANDE ->
            if (esStable) ClaseBallena.STABLECOIN_ENTRADA else ClaseBallena.COMPRA_MASIVA
        TipoMovimiento.VENTA_GRANDE ->
            if (esStable) ClaseBallena.STABLECOIN_SALIDA else ClaseBallena.VENTA_MASIVA
        TipoMovimiento.HACIA_EXCHANGE -> ClaseBallena.HACIA_EXCHANGE
        TipoMovimiento.DESDE_EXCHANGE -> ClaseBallena.DESDE_EXCHANGE
        TipoMovimiento.DESEQUILIBRIO -> ClaseBallena.DESEQUILIBRIO_LIBRO
        TipoMovimiento.INSIDER -> ClaseBallena.INSIDER
        TipoMovimiento.VOLUMEN_INUSUAL -> ClaseBallena.VOLUMEN_INUSUAL
        TipoMovimiento.TRANSFERENCIA -> when {
            esStable -> ClaseBallena.STABLECOIN_ENTRADA
            // Sin dirección conocida con fuente no se afirma fría/
            // caliente/exchange: queda no identificada, honesto.
            else -> ClaseBallena.NO_IDENTIFICADA
        }
    }
}

/** Confianza 0..100 con evidencias visibles, nunca inventada. */
fun confianzaMovimiento(m: MovimientoGrande): Pair<Int, List<String>> {
    var puntos = 40
    val evidencias = mutableListOf("Fuente pública real: ${m.fuente}")
    if (m.valorUsd != null) { puntos += 20; evidencias += "Valor USD calculado con precio real" }
    if (m.origen != null || m.destino != null) {
        puntos += 15; evidencias += "Direcciones on-chain visibles"
    }
    if (etiquetaDireccion(m.destino) != "destino no identificado" &&
        etiquetaDireccion(m.destino) != "no identificado") {
        puntos += 20; evidencias += "Destino conocido con fuente"
    }
    if (abs(m.cantidad) > 0) puntos += 5
    return puntos.coerceIn(0, 100) to evidencias
}

fun MovimientoGrande.aUnificado(red: String = ""): MovimientoUnificado {
    val (confianza, evidencias) = confianzaMovimiento(this)
    return MovimientoUnificado(
        hash = id, assetId = assetId, simbolo = simbolo,
        clase = clasificarMovimiento(this), cantidad = cantidad,
        valorUsd = valorUsd, horaEn = horaEn, origen = origen,
        destino = destino, red = red, fuentes = listOf(fuente),
        enlace = enlace, confianza = confianza, evidencias = evidencias
    )
}

// ---------- Catálogo de proveedores (verificado en docs oficiales) ----------

enum class EstadoProveedor {
    /** API oficial con clave del usuario; sin clave no se consulta. */
    CON_CLAVE_USUARIO,
    /** Sin API pública oficial verificada para este uso. */
    SIN_API_VERIFICADA
}

data class ProveedorBallenas(
    val id: String,
    val nombre: String,
    val aporta: String,
    val estado: EstadoProveedor,
    val docsUrl: String,
    val plan: String,
    val motivoProximamente: String
)

// Catálogo rellenado solo con lo verificado en documentación y
// precios oficiales (docs/FASE-24.md). Sin clave guardada, cada
// proveedor se muestra PRÓXIMAMENTE rojo con su motivo y sigue
// pulsable para guardar la clave cifrada en el dispositivo.
val PROVEEDORES_BALLENAS: List<ProveedorBallenas> = listOf(
    ProveedorBallenas(
        "arkham", "Arkham",
        "Etiquetas de entidades y wallets, flujos entre entidades",
        EstadoProveedor.CON_CLAVE_USUARIO,
        "https://arkm.com/api/docs",
        "Trial 100.000 créditos; suscripción custom desde $100/mes (oficial)",
        "Falta tu clave API de Arkham"
    ),
    ProveedorBallenas(
        "whalealert", "Whale Alert",
        "Alertas de transferencias grandes multi-red",
        EstadoProveedor.CON_CLAVE_USUARIO,
        "https://developer.whale-alert.io/api-account/documentation",
        "Sin API gratuita; trial 7 días; Alerts API $29.95/mes personal (oficial)",
        "Falta tu clave API de Whale Alert"
    ),
    ProveedorBallenas(
        "lookonchain", "Lookonchain",
        "Smart money y wallets seguidas por analistas",
        EstadoProveedor.SIN_API_VERIFICADA,
        "https://www.lookonchain.com/",
        "Sin API pública oficial verificada (2026-12-19)",
        "Sin API pública oficial verificada; no se hace scraping"
    ),
    ProveedorBallenas(
        "nansen", "Nansen",
        "Etiquetas smart money, flujos por wallet/token",
        EstadoProveedor.CON_CLAVE_USUARIO,
        "https://docs.nansen.ai/",
        "Free 100 créditos + refill 10/día; Pro $49/mes anual o $69 mensual (oficial)",
        "Falta tu clave API de Nansen"
    ),
    ProveedorBallenas(
        "coinglass", "CoinGlass",
        "Derivados, liquidaciones y flujos de exchanges",
        EstadoProveedor.CON_CLAVE_USUARIO,
        "https://docs.coinglass.com/",
        "Sin tier gratuito; Hobbyist $35/mes, whale-transfer desde Startup $95/mes (oficial)",
        "Falta tu clave API de CoinGlass"
    ),
    ProveedorBallenas(
        "cryptoquant", "CryptoQuant",
        "Flujos exchange, reservas y métricas on-chain",
        EstadoProveedor.CON_CLAVE_USUARIO,
        "https://docs.cryptoquant.com/guides/plans-and-limits",
        "Basic gratis solo market data; on-chain desde Professional $109/mes (oficial)",
        "Falta tu clave API de CryptoQuant"
    ),
    ProveedorBallenas(
        "santiment", "Santiment",
        "Actividad de ballenas, sentimiento y métricas sociales",
        EstadoProveedor.CON_CLAVE_USUARIO,
        "https://academy.santiment.net/sanapi/accessing-the-api/",
        "Free 1.000 llamadas/mes con lag 30 días en restringidas; Pro $49/mes (oficial)",
        "Falta tu clave API de Santiment"
    ),
    ProveedorBallenas(
        "dexcheck", "DexCheck",
        "Wallets DEX, smart money y rastreo on-chain",
        EstadoProveedor.SIN_API_VERIFICADA,
        "https://dexcheck.readme.io/docs/dexcheck-api-overview",
        "Docs 2025-10-22: Free 20.000/mes, Startup $49/mes; operatividad no verificada",
        "Operatividad API no verificada en fuente oficial actual; no se hace scraping"
    )
)

/**
 * Bóveda de claves de proveedores: cifrado individual AES-256-GCM
 * con una llave propia en Android Keystore por cada API. La clave
 * nunca va en código, APK, repositorio ni logs; en pantalla solo
 * se muestra enmascarada (últimos 4).
 */
object BovedaProveedores {
    private const val ALIAS_LEGADO = "cryptoalert_proveedores_claves"
    private const val PREFS = "boveda_proveedores"

    /** Cifrado individual: una llave AES-256-GCM propia en Keystore
     *  por cada API/proveedor, con su id como dato autenticado (AAD).
     *  Borrar una clave borra tambien su llave individual. Las claves
     *  guardadas antes con la llave comun se siguen leyendo y al
     *  volver a guardarlas migran a su llave individual. */
    fun aliasIndividual(proveedorId: String): String =
        "cryptoalert_api_" + proveedorId.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_").trim('_')

    private fun llave(alias: String, crear: Boolean): SecretKey? {
        val almacen = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (almacen.getEntry(alias, null) as? KeyStore.SecretKeyEntry)?.let {
            return it.secretKey
        }
        if (!crear) return null
        val generador = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generador.init(
            KeyGenParameterSpec.Builder(alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build())
        return generador.generateKey()
    }

    fun tieneCifradoIndividual(proveedorId: String): Boolean = runCatching {
        llave(aliasIndividual(proveedorId), crear = false) != null
    }.getOrDefault(false)

    fun guardar(context: Context, proveedorId: String, clave: String) {
        val llave = llave(aliasIndividual(proveedorId), crear = true) ?: return
        val cifrador = Cipher.getInstance("AES/GCM/NoPadding")
        cifrador.init(Cipher.ENCRYPT_MODE, llave)
        cifrador.updateAAD(proveedorId.toByteArray(Charsets.UTF_8))
        val cifrado = cifrador.doFinal(clave.trim().toByteArray(Charsets.UTF_8))
        val guardado = "v2:" +
            Base64.encodeToString(cifrador.iv, Base64.NO_WRAP) + ":" +
            Base64.encodeToString(cifrado, Base64.NO_WRAP)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(proveedorId, guardado).apply()
    }

    fun leer(context: Context, proveedorId: String): String? {
        val guardado = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(proveedorId, null) ?: return null
        return try {
            if (guardado.startsWith("v2:")) {
                val partes = guardado.removePrefix("v2:").split(":")
                if (partes.size != 2) return null
                val llave = llave(aliasIndividual(proveedorId), crear = false)
                    ?: return null
                val descifrador = Cipher.getInstance("AES/GCM/NoPadding")
                descifrador.init(Cipher.DECRYPT_MODE, llave,
                    GCMParameterSpec(128, Base64.decode(partes[0], Base64.NO_WRAP)))
                descifrador.updateAAD(proveedorId.toByteArray(Charsets.UTF_8))
                String(descifrador.doFinal(
                    Base64.decode(partes[1], Base64.NO_WRAP)), Charsets.UTF_8)
            } else {
                // Formato anterior con llave comun: solo lectura.
                val partes = guardado.split(":")
                if (partes.size != 2) return null
                val llave = llave(ALIAS_LEGADO, crear = false) ?: return null
                val descifrador = Cipher.getInstance("AES/GCM/NoPadding")
                descifrador.init(Cipher.DECRYPT_MODE, llave,
                    GCMParameterSpec(128, Base64.decode(partes[0], Base64.NO_WRAP)))
                String(descifrador.doFinal(
                    Base64.decode(partes[1], Base64.NO_WRAP)), Charsets.UTF_8)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun borrar(context: Context, proveedorId: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(proveedorId).apply()
        runCatching {
            KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
                .deleteEntry(aliasIndividual(proveedorId))
        }
    }

    fun enmascarada(context: Context, proveedorId: String): String? =
        leer(context, proveedorId)?.let { c ->
            if (c.length <= 4) "••••" else "••••" + c.takeLast(4)
        }
}
