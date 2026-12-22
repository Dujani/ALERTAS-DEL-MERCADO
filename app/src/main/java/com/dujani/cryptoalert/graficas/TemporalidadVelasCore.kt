// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert.graficas

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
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
