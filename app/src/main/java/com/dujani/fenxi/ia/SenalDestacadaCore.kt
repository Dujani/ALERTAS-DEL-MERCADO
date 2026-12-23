// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ia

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
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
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
        // Fase 96: ventana comparable entre fuentes. Antes
        // la media larga era toda la serie: Kraken 720 velas
        // horarias (30 dias), Yahoo 5 dias, CoinGecko 7
        // dias, y el impulso no era comparable; ZEC alcista
        // con la noticia de Anthropic no salia en la Senal
        // Destacada y PLTR quedaba 1 de 10. Ahora corta =
        // ultimas 4 y larga = ultimas 48 en todas.
        val serie = q.serie.filter { it > 0 }
        val corta = if (serie.size >= 4) serie.takeLast(4).average() else q.precio
        val larga = if (serie.isNotEmpty())
            serie.takeLast(48).average() else q.precio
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

    /** Fase 85: 10 mas fuertes compra/alcista + 10 mas debiles
     *  venta/bajista = 20 rotando cada 10 s, alternando. */
    fun top20_85(defs: List<AssetDef>,
                 quotes: Map<String, Quote>): List<Pair<AssetDef, SenalIA39>> {
        val todas = defs.distinctBy { it.id }
            .mapNotNull { def ->
                val q = quotes[def.id] ?: return@mapNotNull null
                senalIA39(def, q)?.let { Triple(def, it, impulso78(q)) }
            }
        val alcistas = todas.filter { it.second.alcista }
            .sortedByDescending { it.third }.take(10)
        val bajistas = todas.filter { !it.second.alcista }
            .sortedBy { it.third }.take(10)
        val salida = mutableListOf<Pair<AssetDef, SenalIA39>>()
        for (i in 0 until maxOf(alcistas.size, bajistas.size)) {
            alcistas.getOrNull(i)?.let { salida.add(it.first to it.second) }
            bajistas.getOrNull(i)?.let { salida.add(it.first to it.second) }
        }
        return salida
    }

    fun indiceRotacion78(paso: Int, total: Int): Int =
        if (total <= 0) 0 else ((paso % total) + total) % total
}
