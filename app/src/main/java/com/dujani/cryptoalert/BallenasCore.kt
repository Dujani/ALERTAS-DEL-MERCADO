package com.dujani.cryptoalert

import org.json.JSONObject
import java.time.Instant
import kotlin.math.abs

// ---------- Grandes movimientos / ballenas (0.4.2) ----------
// Solo datos públicos reales verificados. Nunca se afirma billetera
// fría/caliente ni «hacia exchange» sin dirección conocida con fuente:
// si no se conoce, se dice «destino no identificado».

enum class TipoMovimiento(val etiqueta: String) {
    COMPRA_GRANDE("Compra grande"),
    VENTA_GRANDE("Venta grande"),
    TRANSFERENCIA("Transferencia grande"),
    HACIA_EXCHANGE("Hacia exchange conocido"),
    DESDE_EXCHANGE("Desde exchange conocido"),
    DESEQUILIBRIO("Desequilibrio del libro"),
    INSIDER("Operación de insider (SEC)"),
    VOLUMEN_INUSUAL("Volumen inusual")
}

data class MovimientoGrande(
    val id: String,
    val assetId: String,
    val simbolo: String,
    val tipo: TipoMovimiento,
    val cantidad: Double,
    val valorUsd: Double?,
    val precioUsd: Double?,
    val horaEn: Long,
    val origen: String?,
    val destino: String?,
    val fuente: String,
    val enlace: String,
    val detalle: String
) {
    /** Interpretación prudente: presión potencial, nunca certeza. */
    val interpretacion: String
        get() = when (tipo) {
            TipoMovimiento.COMPRA_GRANDE ->
                "Compra grande ejecutada: presión compradora potencial; " +
                    "no garantiza subida."
            TipoMovimiento.VENTA_GRANDE ->
                "Venta grande ejecutada: presión vendedora potencial; " +
                    "no garantiza bajada."
            TipoMovimiento.HACIA_EXCHANGE ->
                "Fondos hacia un exchange conocido: podrían venderse, " +
                    "pero también puede ser custodia o garantía."
            TipoMovimiento.DESDE_EXCHANGE ->
                "Fondos saliendo de un exchange conocido: suele leerse " +
                    "como retirada, sin certeza de intención."
            TipoMovimiento.TRANSFERENCIA ->
                "Transferencia grande con destino no identificado: " +
                    "no se puede afirmar si es billetera fría, caliente " +
                    "o un exchange."
            TipoMovimiento.DESEQUILIBRIO ->
                "Libro de órdenes desequilibrado en este momento; " +
                    "puede cambiar en segundos."
            TipoMovimiento.INSIDER ->
                "Formulario 4 de la SEC: operación de un insider " +
                    "declarada con retraso; no es flujo en tiempo real."
            TipoMovimiento.VOLUMEN_INUSUAL ->
                "Volumen muy por encima de su media reciente; " +
                    "interés inusual, sin dirección garantizada."
        }
    val invalidacion: String
        get() = "Se invalida como señal si el precio no acompaña en las " +
            "siguientes horas o si aparecen movimientos contrarios de " +
            "tamaño similar."
}

/**
 * Direcciones conocidas con fuente verificable. Vacía a propósito en
 * 0.4.2: sin una lista pública fiable y comprobable no se etiqueta
 * ningún destino como exchange. El mecanismo queda probado.
 */
val DIRECCIONES_CONOCIDAS: Map<String, String> = emptyMap()

fun etiquetaDireccion(direccion: String?): String {
    if (direccion.isNullOrBlank()) return "no identificado"
    val conocida = DIRECCIONES_CONOCIDAS[direccion]
        ?: DIRECCIONES_CONOCIDAS[direccion.lowercase()]
    return conocida ?: "destino no identificado"
}

fun tipoTransferencia(origen: String?, destino: String?): TipoMovimiento {
    val destinoConocido = destino != null &&
        (DIRECCIONES_CONOCIDAS.containsKey(destino) ||
            DIRECCIONES_CONOCIDAS.containsKey(destino.lowercase()))
    val origenConocido = origen != null &&
        (DIRECCIONES_CONOCIDAS.containsKey(origen) ||
            DIRECCIONES_CONOCIDAS.containsKey(origen.lowercase()))
    return when {
        destinoConocido && !origenConocido -> TipoMovimiento.HACIA_EXCHANGE
        origenConocido && !destinoConocido -> TipoMovimiento.DESDE_EXCHANGE
        else -> TipoMovimiento.TRANSFERENCIA
    }
}

fun abreviarDireccion(d: String?): String? {
    if (d.isNullOrBlank()) return null
    return if (d.length <= 14) d else d.take(6) + "…" + d.takeLast(4)
}

/** Filtro por umbral editable en USD y en monedas (ambos si se fijan). */
fun superaUmbral(
    m: MovimientoGrande, umbralUsd: Double, umbralMonedas: Double
): Boolean {
    val porUsd = umbralUsd <= 0 || (m.valorUsd != null && m.valorUsd >= umbralUsd)
    val porMonedas = umbralMonedas <= 0 || m.cantidad >= umbralMonedas
    return porUsd && porMonedas
}

// ---------- Kraken: operaciones recientes y libro ----------

fun parseKrakenTrades(
    json: String, assetId: String, simbolo: String, umbralUsd: Double
): List<MovimientoGrande> {
    val result = JSONObject(json).optJSONObject("result") ?: return emptyList()
    val clave = result.keys().asSequence().firstOrNull { it != "last" }
        ?: return emptyList()
    val operaciones = result.optJSONArray(clave) ?: return emptyList()
    val salida = ArrayList<MovimientoGrande>()
    for (i in 0 until operaciones.length()) {
        val op = operaciones.optJSONArray(i) ?: continue
        val precio = op.optString(0).toDoubleOrNull() ?: continue
        val volumen = op.optString(1).toDoubleOrNull() ?: continue
        val valor = precio * volumen
        if (valor < umbralUsd) continue
        val lado = op.optString(3)
        salida += MovimientoGrande(
            id = "kraken-trade-$assetId-${op.optString(6)}",
            assetId = assetId, simbolo = simbolo,
            tipo = if (lado == "b") TipoMovimiento.COMPRA_GRANDE
            else TipoMovimiento.VENTA_GRANDE,
            cantidad = volumen, valorUsd = valor, precioUsd = precio,
            horaEn = (op.optDouble(2, 0.0) * 1000).toLong(),
            origen = null, destino = null,
            fuente = "Kraken (operaciones recientes)",
            enlace = "https://www.kraken.com/es-es/prices",
            detalle = "Operación ejecutada en Kraken, lado " +
                if (lado == "b") "comprador" else "vendedor"
        )
    }
    return salida.sortedByDescending { it.horaEn }
}

data class DesequilibrioLibro(
    val comprasUsd: Double, val ventasUsd: Double, val ratio: Double
)

fun parseKrakenDepth(json: String): DesequilibrioLibro? {
    val result = JSONObject(json).optJSONObject("result") ?: return null
    val clave = result.keys().asSequence().firstOrNull() ?: return null
    val libro = result.optJSONObject(clave) ?: return null
    fun sumaUsd(nombre: String): Double {
        val niveles = libro.optJSONArray(nombre) ?: return 0.0
        var total = 0.0
        for (i in 0 until niveles.length()) {
            val n = niveles.optJSONArray(i) ?: continue
            val precio = n.optString(0).toDoubleOrNull() ?: continue
            val volumen = n.optString(1).toDoubleOrNull() ?: continue
            total += precio * volumen
        }
        return total
    }
    val compras = sumaUsd("bids")
    val ventas = sumaUsd("asks")
    if (compras <= 0 || ventas <= 0) return null
    return DesequilibrioLibro(compras, ventas, compras / ventas)
}

// ---------- BTC: mempool.space ----------

fun parseMempoolRecientes(
    json: String, precioBtcUsd: Double?, umbralUsd: Double
): List<MovimientoGrande> {
    val arr = org.json.JSONArray(json)
    val salida = ArrayList<MovimientoGrande>()
    for (i in 0 until arr.length()) {
        val tx = arr.optJSONObject(i) ?: continue
        val btc = tx.optLong("value", 0L) / 100_000_000.0
        val valor = precioBtcUsd?.let { btc * it }
        if (valor != null && valor < umbralUsd) continue
        if (valor == null && btc < 10) continue
        val txid = tx.optString("txid")
        salida += MovimientoGrande(
            id = "mempool-$txid", assetId = "btc", simbolo = "BTC",
            tipo = TipoMovimiento.TRANSFERENCIA,
            cantidad = btc, valorUsd = valor, precioUsd = precioBtcUsd,
            horaEn = System.currentTimeMillis(),
            origen = null, destino = null,
            fuente = "mempool.space (mempool BTC, sin confirmar)",
            enlace = "https://mempool.space/es/tx/$txid",
            detalle = "Transacción grande en la mempool, aún sin confirmar; " +
                "origen y destino no identificados sin abrir el detalle."
        )
    }
    return salida.sortedByDescending { it.valorUsd ?: it.cantidad }
}

// ---------- ETH: Blockscout ----------

fun parseBlockscout(
    json: String, precioEthUsd: Double?, umbralUsd: Double
): List<MovimientoGrande> {
    val items = JSONObject(json).optJSONArray("items") ?: return emptyList()
    val salida = ArrayList<MovimientoGrande>()
    for (i in 0 until items.length()) {
        val tx = items.optJSONObject(i) ?: continue
        val wei = tx.optString("value").toDoubleOrNull() ?: continue
        val eth = wei / 1e18
        val valor = precioEthUsd?.let { eth * it }
        if (valor != null && valor < umbralUsd) continue
        if (valor == null && eth < 100) continue
        val origen = tx.optJSONObject("from")?.optString("hash")
        val destino = tx.optJSONObject("to")?.optString("hash")
        val hash = tx.optString("hash")
        salida += MovimientoGrande(
            id = "blockscout-$hash", assetId = "eth", simbolo = "ETH",
            tipo = tipoTransferencia(origen, destino),
            cantidad = eth, valorUsd = valor, precioUsd = precioEthUsd,
            horaEn = try {
                Instant.parse(tx.optString("timestamp")).toEpochMilli()
            } catch (_: Exception) { 0L },
            origen = abreviarDireccion(origen),
            destino = abreviarDireccion(destino),
            fuente = "Blockscout (explorador ETH)",
            enlace = "https://eth.blockscout.com/tx/$hash",
            detalle = "Transferencia ETH confirmada; " +
                etiquetaDireccion(destino) + "."
        )
    }
    return salida.sortedByDescending { it.horaEn }
}

// ---------- XLM: Horizon ----------

fun parseHorizon(
    json: String, precioXlmUsd: Double?, umbralUsd: Double
): List<MovimientoGrande> {
    val records = JSONObject(json).optJSONObject("_embedded")
        ?.optJSONArray("records") ?: return emptyList()
    val salida = ArrayList<MovimientoGrande>()
    for (i in 0 until records.length()) {
        val r = records.optJSONObject(i) ?: continue
        if (r.optString("type") != "payment") continue
        if (r.optString("asset_type") != "native") continue
        val cantidad = r.optString("amount").toDoubleOrNull() ?: continue
        val valor = precioXlmUsd?.let { cantidad * it }
        if (valor != null && valor < umbralUsd) continue
        if (valor == null && cantidad < 1_000_000) continue
        val origen = r.optString("from")
        val destino = r.optString("to")
        val hash = r.optString("transaction_hash")
        salida += MovimientoGrande(
            id = "horizon-$hash-$i", assetId = "xlm", simbolo = "XLM",
            tipo = tipoTransferencia(origen, destino),
            cantidad = cantidad, valorUsd = valor, precioUsd = precioXlmUsd,
            horaEn = try {
                Instant.parse(r.optString("created_at")).toEpochMilli()
            } catch (_: Exception) { 0L },
            origen = abreviarDireccion(origen),
            destino = abreviarDireccion(destino),
            fuente = "Horizon (Stellar)",
            enlace = "https://stellar.expert/explorer/public/tx/$hash",
            detalle = "Pago XLM nativo confirmado; " +
                etiquetaDireccion(destino) + "."
        )
    }
    return salida.sortedByDescending { it.horaEn }
}

// ---------- HBAR: mirror node ----------

fun parseHedera(
    json: String, precioHbarUsd: Double?, umbralUsd: Double
): List<MovimientoGrande> {
    val txs = JSONObject(json).optJSONArray("transactions") ?: return emptyList()
    val salida = ArrayList<MovimientoGrande>()
    for (i in 0 until txs.length()) {
        val tx = txs.optJSONObject(i) ?: continue
        if (tx.optString("name") != "CRYPTOTRANSFER") continue
        val transfers = tx.optJSONArray("transfers") ?: continue
        // Mayor receptor positivo = cantidad movida (tinybars -> HBAR).
        var receptor: String? = null
        var mayor = 0L
        var emisor: String? = null
        var menor = 0L
        for (j in 0 until transfers.length()) {
            val t = transfers.optJSONObject(j) ?: continue
            val cuenta = t.optString("account")
            // 0.0.98/800/801/802 son cuentas de red/comisiones.
            if (cuenta in setOf("0.0.98", "0.0.800", "0.0.801", "0.0.802")) continue
            val importe = t.optLong("amount", 0L)
            if (importe > mayor) { mayor = importe; receptor = cuenta }
            if (importe < menor) { menor = importe; emisor = cuenta }
        }
        if (mayor <= 0) continue
        val cantidad = mayor / 100_000_000.0
        val valor = precioHbarUsd?.let { cantidad * it }
        if (valor != null && valor < umbralUsd) continue
        if (valor == null && cantidad < 1_000_000) continue
        val idTx = tx.optString("transaction_id")
        salida += MovimientoGrande(
            id = "hedera-$idTx", assetId = "hbar", simbolo = "HBAR",
            tipo = tipoTransferencia(emisor, receptor),
            cantidad = cantidad, valorUsd = valor, precioUsd = precioHbarUsd,
            horaEn = (tx.optString("consensus_timestamp")
                .toDoubleOrNull()?.times(1000))?.toLong() ?: 0L,
            origen = emisor, destino = receptor,
            fuente = "Hedera mirror node",
            enlace = "https://hashscan.io/mainnet/transaction/$idTx",
            detalle = "Transferencia HBAR confirmada; " +
                etiquetaDireccion(receptor) + "."
        )
    }
    return salida.sortedByDescending { it.horaEn }
}

// ---------- XRP: XRPL (último ledger validado) ----------

fun parseXrplLedger(
    json: String, precioXrpUsd: Double?, umbralUsd: Double, ahoraMs: Long
): List<MovimientoGrande> {
    val ledger = JSONObject(json).optJSONObject("result")
        ?.optJSONObject("ledger") ?: return emptyList()
    val txs = ledger.optJSONArray("transactions") ?: return emptyList()
    val salida = ArrayList<MovimientoGrande>()
    for (i in 0 until txs.length()) {
        val tx = txs.optJSONObject(i) ?: continue
        if (tx.optString("TransactionType") != "Payment") continue
        // Amount en drops (string) solo si es XRP nativo.
        val drops = tx.optString("Amount").toLongOrNull() ?: continue
        val cantidad = drops / 1_000_000.0
        val valor = precioXrpUsd?.let { cantidad * it }
        if (valor != null && valor < umbralUsd) continue
        if (valor == null && cantidad < 1_000_000) continue
        val origen = tx.optString("Account")
        val destino = tx.optString("Destination")
        val hash = tx.optString("hash")
        salida += MovimientoGrande(
            id = "xrpl-$hash", assetId = "xrp", simbolo = "XRP",
            tipo = tipoTransferencia(origen, destino),
            cantidad = cantidad, valorUsd = valor, precioUsd = precioXrpUsd,
            horaEn = ahoraMs,
            origen = abreviarDireccion(origen),
            destino = abreviarDireccion(destino),
            fuente = "XRPL (último ledger validado)",
            enlace = "https://xrpscan.com/tx/$hash",
            detalle = "Pago XRP del último ledger validado; " +
                etiquetaDireccion(destino) + "."
        )
    }
    return salida.sortedByDescending { it.valorUsd ?: it.cantidad }
}

// ---------- Acciones: SEC EDGAR Form 4 (insiders, con retraso) ----------

data class FilingInsider(
    val titulo: String, val enlace: String, val presentadoEn: Long
)

fun parseSecForm4(atom: String): List<FilingInsider> {
    val entradas = Regex("<entry>(.*?)</entry>", RegexOption.DOT_MATCHES_ALL)
        .findAll(atom)
    return entradas.mapNotNull { m ->
        val cuerpo = m.groupValues[1]
        val titulo = Regex("<title>(.*?)</title>", RegexOption.DOT_MATCHES_ALL)
            .find(cuerpo)?.groupValues?.get(1)?.trim() ?: return@mapNotNull null
        val enlace = Regex("""<link[^>]*href="([^"]+)"""")
            .find(cuerpo)?.groupValues?.get(1) ?: return@mapNotNull null
        val actualizado = Regex("<updated>(.*?)</updated>")
            .find(cuerpo)?.groupValues?.get(1)?.trim() ?: ""
        val hora = try {
            java.time.OffsetDateTime.parse(actualizado).toInstant().toEpochMilli()
        } catch (_: Exception) { 0L }
        FilingInsider(titulo, enlace, hora)
    }.toList()
}

/** Volumen inusual tradicional desde la cotización ya verificada. */
fun movimientoVolumenInusual(
    def: AssetDef, quote: Quote, umbralRatio: Double = 2.0
): MovimientoGrande? {
    val ratio = quote.volumenRatio ?: return null
    if (ratio < umbralRatio) return null
    return MovimientoGrande(
        id = "volumen-${def.id}-${quote.actualizadoEn}",
        assetId = def.id, simbolo = def.simbolo,
        tipo = TipoMovimiento.VOLUMEN_INUSUAL,
        cantidad = ratio, valorUsd = null, precioUsd = quote.precio,
        horaEn = quote.datoEn, origen = null, destino = null,
        fuente = quote.fuente,
        enlace = "https://finance.yahoo.com/quote/${def.claveFuente}",
        detalle = "Volumen ${String.format("%.1f", ratio)}× su media reciente " +
            "según ${quote.fuente}. Sin flujo institucional en tiempo " +
            "real gratuito verificado: no se inventa."
    )
}

fun formatoUsdGrande(v: Double?): String {
    if (v == null) return "valor sin precio"
    val c = Moneda56.convertirUsd(v)
    return when {
        abs(c) >= 1_000_000 -> String.format("%.2f M %s", c / 1_000_000, Moneda56.codigo)
        abs(c) >= 1_000 -> String.format("%.1f mil %s", c / 1_000, Moneda56.codigo)
        else -> String.format("%.0f %s", c, Moneda56.codigo)
    }
}
