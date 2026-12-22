// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase78Test {
    private fun def(i: Int) = AssetDef("a$i", "A$i", "Activo $i",
        Categoria.CRIPTO, "Kraken", "A$i")
    private fun q(i: Int, variacion: Double) = Quote("a$i", 100.0,
        variacion, listOf(100.0, 100.0, 100.0, 100.0), "Kraken", 0L)

    @Test fun top10OrdenadoPorImpulsoRealSinTope() {
        val defs = (0 until 15).map { def(it) }
        val quotes = (0 until 15).associate { "a$it" to q(it, it.toDouble()) }
        val top = SenalDestacadaCore.top10_78(defs, quotes)
        assertEquals(10, top.size)
        assertEquals("a14", top[0].first.id)
        assertEquals("a5", top[9].first.id)
    }

    @Test fun sinCotizacionNoEntraYNoSeRepite() {
        val defs = listOf(def(1), def(1), def(2))
        val top = SenalDestacadaCore.top10_78(defs, mapOf("a1" to q(1, 3.0)))
        assertEquals(1, top.size)
        assertTrue(top[0].second.alcista)
    }

    @Test fun rotacionCada10Segundos() {
        assertEquals(10_000L, SenalDestacadaCore.rotacionMs78)
        assertEquals(0, SenalDestacadaCore.indiceRotacion78(10, 10))
        assertEquals(3, SenalDestacadaCore.indiceRotacion78(13, 10))
        assertEquals(0, SenalDestacadaCore.indiceRotacion78(5, 0))
    }
}
