// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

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
        val top = Fase78Core.top10_78(defs, quotes)
        assertEquals(10, top.size)
        assertEquals("a14", top[0].first.id)
        assertEquals("a5", top[9].first.id)
    }

    @Test fun sinCotizacionNoEntraYNoSeRepite() {
        val defs = listOf(def(1), def(1), def(2))
        val top = Fase78Core.top10_78(defs, mapOf("a1" to q(1, 3.0)))
        assertEquals(1, top.size)
        assertTrue(top[0].second.alcista)
    }

    @Test fun rotacionCada10Segundos() {
        assertEquals(10_000L, Fase78Core.rotacionMs78)
        assertEquals(0, Fase78Core.indiceRotacion78(10, 10))
        assertEquals(3, Fase78Core.indiceRotacion78(13, 10))
        assertEquals(0, Fase78Core.indiceRotacion78(5, 0))
    }
}
