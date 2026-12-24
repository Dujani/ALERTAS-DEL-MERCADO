// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ballenas

import org.json.JSONArray
import org.json.JSONObject

// ---------- Fase 117: Ballenas con lo público sin clave ----------
// Capturas de Dujani (Ballenas y Proveedores): Blockchain.com y
// Blockstream dicen «API PUBLICA SIN CLAVE» pero Entradas,
// Salidas, Flujo Neto y Últimos Movimientos seguían en
// PRÓXIMAMENTE / «sin proveedor». Verificado en vivo el
// 2026-12-24 sin clave (HTTP 200):
//  - Blockstream Esplora: GET blockstream.info/api/mempool/recent
//  - Blockchain.com: GET blockchain.info/unconfirmed-transactions?format=json
// Ambos dan transacciones BTC grandes reales sin etiquetar:
// destino no identificado declarado, nunca «hacia exchange»
// sin dirección conocida con fuente. Los proveedores que piden
// clave siguen enlistados en Proveedores (P014) con su motivo;
// no se quita ninguno.

/** Blockstream Esplora: mempool reciente BTC, sin clave. */
fun parseBlockstreamRecientes117(
    json: String, precioBtcUsd: Double?, umbralUsd: Double,
    ahoraMs: Long = System.currentTimeMillis()
): List<MovimientoGrande> {
    val arr = JSONArray(json)
    val salida = ArrayList<MovimientoGrande>()
    for (i in 0 until arr.length()) {
        val tx = arr.optJSONObject(i) ?: continue
        val btc = tx.optLong("value", 0L) / 100_000_000.0
        val valor = precioBtcUsd?.let { btc * it }
        if (valor != null && valor < umbralUsd) continue
        if (valor == null && btc < 10) continue
        val txid = tx.optString("txid")
        if (txid.isBlank()) continue
        salida += MovimientoGrande(
            id = "btc-tx-$txid", assetId = "btc", simbolo = "BTC",
            tipo = TipoMovimiento.TRANSFERENCIA,
            cantidad = btc, valorUsd = valor, precioUsd = precioBtcUsd,
            horaEn = ahoraMs, origen = null, destino = null,
            fuente = "Blockstream Esplora (mempool BTC, sin clave)",
            enlace = "https://blockstream.info/tx/$txid",
            detalle = "Transacción grande en la mempool, aún sin " +
                "confirmar; destino no identificado."
        )
    }
    return salida.sortedByDescending { it.valorUsd ?: it.cantidad }
}

/**
 * Blockchain.com: transacciones BTC sin confirmar, sin clave.
 * Cantidad = mayor salida (el resto puede ser cambio); origen y
 * destino se muestran abreviados y sin etiquetar si no constan
 * en direcciones conocidas con fuente.
 */
fun parseBlockchainCom117(
    json: String, precioBtcUsd: Double?, umbralUsd: Double
): List<MovimientoGrande> {
    val txs = JSONObject(json).optJSONArray("txs") ?: return emptyList()
    val salida = ArrayList<MovimientoGrande>()
    for (i in 0 until txs.length()) {
        val tx = txs.optJSONObject(i) ?: continue
        val hash = tx.optString("hash")
        if (hash.isBlank()) continue
        var mayorSalida = 0L
        var destino: String? = null
        val outs = tx.optJSONArray("out")
        if (outs != null) for (j in 0 until outs.length()) {
            val o = outs.optJSONObject(j) ?: continue
            val v = o.optLong("value", 0L)
            if (v > mayorSalida) {
                mayorSalida = v
                destino = o.optString("addr").ifBlank { null }
            }
        }
        if (mayorSalida <= 0) continue
        val btc = mayorSalida / 100_000_000.0
        val valor = precioBtcUsd?.let { btc * it }
        if (valor != null && valor < umbralUsd) continue
        if (valor == null && btc < 10) continue
        var origen: String? = null
        val inputs = tx.optJSONArray("inputs")
        if (inputs != null && inputs.length() > 0) {
            origen = inputs.optJSONObject(0)
                ?.optJSONObject("prev_out")?.optString("addr")
                ?.ifBlank { null }
        }
        salida += MovimientoGrande(
            id = "btc-tx-$hash", assetId = "btc", simbolo = "BTC",
            tipo = tipoTransferencia(origen, destino),
            cantidad = btc, valorUsd = valor, precioUsd = precioBtcUsd,
            horaEn = tx.optLong("time", 0L) * 1000L,
            origen = abreviarDireccion(origen),
            destino = abreviarDireccion(destino),
            fuente = "Blockchain.com (sin confirmar, sin clave)",
            enlace = "https://www.blockchain.com/explorer/" +
                "transactions/btc/$hash",
            detalle = "Mayor salida de una transacción grande sin " +
                "confirmar; " + etiquetaDireccion(destino) + "."
        )
    }
    return salida.sortedByDescending { it.horaEn }
}

/**
 * Resumen honesto de flujo con lo público real:
 * entradas = compras grandes ejecutadas + hacia exchange
 * conocido; salidas = ventas grandes + desde exchange
 * conocido; neto = entradas − salidas. Lo sin etiquetar
 * (transferencias con destino no identificado) se suma
 * aparte y se declara, sin fingir entrada ni salida.
 */
data class ResumenFlujo117(
    val entradasUsd: Double,
    val salidasUsd: Double,
    val netoUsd: Double,
    val sinEtiquetarUsd: Double,
    val movimientos: Int
)

fun resumenFlujo117(movimientos: List<MovimientoGrande>): ResumenFlujo117 {
    var entradas = 0.0
    var salidas = 0.0
    var sinEtiquetar = 0.0
    for (m in movimientos) {
        val v = m.valorUsd ?: continue
        when (m.tipo) {
            TipoMovimiento.COMPRA_GRANDE,
            TipoMovimiento.HACIA_EXCHANGE -> entradas += v
            TipoMovimiento.VENTA_GRANDE,
            TipoMovimiento.DESDE_EXCHANGE -> salidas += v
            else -> sinEtiquetar += v
        }
    }
    return ResumenFlujo117(
        entradas, salidas, entradas - salidas,
        sinEtiquetar, movimientos.size
    )
}
