package com.dujani.cryptoalert.ia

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
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import kotlin.math.abs

// Fase 78: Senal destacada IA. Causa de que no cambiara en todo
// el dia: solo competian los activos seguidos y la fuerza se
// topaba en 96, asi que un indice con variacion grande (NASDAQ
// +7,33 %) quedaba fijo como el mas fuerte sin que otra senal
// pudiera superarlo en la comparacion. Ahora compite todo el
// mercado con cotizacion real, el orden usa el impulso real sin
// tope y las 10 mas fuertes rotan cada 10 segundos.
object SenalDestacadaCore {
    const val rotacionMs78 = 10_000L
    const val maximas78 = 10

    /** Impulso real sin tope para ordenar (la fuerza visible
     *  sigue 0..100). Mismo calculo que senalIA39. */
    fun impulso78(q: Quote): Double {
        val serie = q.serie.filter { it > 0 }
        val corta = if (serie.size >= 4) serie.takeLast(4).average() else q.precio
        val larga = if (serie.isNotEmpty()) serie.average() else q.precio
        val tendencia = if (larga > 0) (corta - larga) / larga * 100 else 0.0
        return tendencia * 2 + q.variacion24h
    }

    /** Las 10 senales mas fuertes de todo el mercado con
     *  cotizacion real, sin repetir activo. */
    fun top10_78(defs: List<AssetDef>,
                 quotes: Map<String, Quote>): List<Pair<AssetDef, SenalIA39>> =
        defs.distinctBy { it.id }
            .mapNotNull { def ->
                val q = quotes[def.id] ?: return@mapNotNull null
                senalIA39(def, q)?.let { Triple(def, it, abs(impulso78(q))) }
            }
            .sortedWith(compareByDescending<Triple<AssetDef, SenalIA39, Double>> { it.third }
                .thenByDescending { it.second.confianza })
            .take(maximas78)
            .map { it.first to it.second }

    fun indiceRotacion78(paso: Int, total: Int): Int =
        if (total <= 0) 0 else ((paso % total) + total) % total
}
