// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.graficas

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
import org.json.JSONObject

/**
 * Fase 77: causa raiz de "la temporalidad solo engruesa la
 * vela". Grafico43 recibia cierres DIARIOS y los trataba como
 * horarios: para temporalidades menores de 1H el agrupador
 * devolvia las mismas velas y lo unico que cambiaba era el
 * ancho de la ultima vela segun la fraccion transcurrida.
 * Correccion: descargar OHLCV real de la temporalidad elegida
 * (Kraken OHLC / operaciones reales para 15S-30S, Yahoo chart,
 * CoinGecko) y mover la vela activa con el precio real.
 */
object TemporalidadVelasCore {
    /** Fase 119: grafica del detalle para TODOS los
     *  activos (ETH, XRP, CSCO y demas). Antes una sola
     *  fuente segun def.fuente y si fallaba o el id no
     *  estaba en paresKraken, la grafica quedaba vacia.
     *  Ahora candidatos reales en orden, sin inventar. */
    fun parKraken119(simbolo: String): String? =
        when (simbolo.uppercase()) {
            "BTC" -> "XBTUSD"; "ETH" -> "ETHUSD"
            "XRP" -> "XRPUSD"; "XLM" -> "XLMUSD"
            "HBAR" -> "HBARUSD"; "SOL" -> "SOLUSD"
            "ZEC" -> "ZECUSD"; "ADA" -> "ADAUSD"
            "DOGE" -> "DOGEUSD"; "LINK" -> "LINKUSD"
            "AVAX" -> "AVAXUSD"; "LTC" -> "LTCUSD"
            "DOT" -> "DOTUSD"; "UNI" -> "UNIUSD"
            "ATOM" -> "ATOMUSD"; "NEAR" -> "NEARUSD"
            else -> null
        }

    /** Simbolos Yahoo a probar para el mismo activo:
     *  clave de la fuente, simbolo tal cual (CSCO) y
     *  cripto con -USD (ETH-USD, XRP-USD). */
    fun simbolosYahoo119(simbolo: String,
                         claveFuente: String): List<String> {
        val s = simbolo.uppercase().trim()
        val lista = mutableListOf<String>()
        fun agregar(x: String) {
            val v = x.trim()
            if (v.isNotBlank() && v !in lista) lista += v
        }
        agregar(claveFuente)
        agregar(s)
        if (parKraken119(s) != null) agregar("$s-USD")
        return lista
    }

    /** Intervalo Kraken OHLC en minutos; null = desde operaciones. */
    fun intervaloKraken77(t: String): Int? = when (t.uppercase()) {
        "15S", "30S" -> null
        "1M" -> 1; "5M" -> 5; "15M" -> 15; "30M" -> 30
        "1H" -> 60; "4H" -> 240; "12H" -> 720
        else -> 1440 // 1D directo; 1S/1MES reagrupan el diario
    }

    /** Rango e intervalo Yahoo; null = sin historico de segundos. */
    fun yahoo77(t: String): Pair<String, String>? = when (t.uppercase()) {
        "15S", "30S" -> null
        "1M" -> "1d" to "1m"
        "5M" -> "5d" to "5m"
        "15M" -> "1mo" to "15m"
        "30M" -> "1mo" to "30m"
        "1H" -> "3mo" to "60m"
        "4H" -> "3mo" to "60m"   // reagrupa a 4H
        "12H" -> "6mo" to "60m"  // reagrupa a 12H
        "1D" -> "1y" to "1d"
        "1S" -> "2y" to "1wk"
        else -> "5y" to "1mo"
    }

    fun diasCoinGecko77(t: String): Int = when (t.uppercase()) {
        "15S", "30S", "1M", "5M", "15M", "30M", "1H" -> 1
        "4H", "12H" -> 7
        "1D" -> 90
        "1S" -> 365
        else -> 365
    }

    /** Velas reales desde operaciones Kraken [precio, volumen, hora...]. */
    fun velasDesdeOperacionesKraken(json: String, t: String): List<Vela> {
        val result = JSONObject(json).optJSONObject("result")
            ?: return emptyList()
        val clave = result.keys().asSequence()
            .firstOrNull { it != "last" } ?: return emptyList()
        val ops = result.optJSONArray(clave) ?: return emptyList()
        val puntos = mutableListOf<PuntoGrafico>()
        for (i in 0 until ops.length()) {
            val op = ops.optJSONArray(i) ?: continue
            val precio = op.optString(0).toDoubleOrNull() ?: continue
            val hora = op.optDouble(2, 0.0)
            if (precio > 0 && hora > 0)
                puntos += PuntoGrafico((hora * 1000).toLong(), precio)
        }
        return GraficosVelas.velasDesdePuntos(puntos, t)
    }

    /** Reagrupa si la fuente da una resolucion mas fina. */
    fun ajustarResolucion77(velas: List<Vela>, t: String): List<Vela> =
        when (t.uppercase()) {
            "4H", "12H", "1S", "1MES" -> GraficosVelas.reagrupar(velas, t)
            else -> velas
        }
}
