// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase66Test {
    @Test fun rotacionCadaDiezSegundosCincoBotones() {
        assertEquals(10_000L, Fase66Core.rotacionChipsMs)
        assertEquals(5, Fase66Core.cantidadChips)
    }

    @Test fun enVivoReemplazaAlcance360() {
        assertEquals("● EN VIVO", Fase66Core.textoPieRadar)
        assertTrue(!Fase66Core.textoPieRadar.contains("ALCANCE"))
    }

    @Test fun ventanaCincoSinRepetirYciclica() {
        val pool = (1..13).map { "A$it" }
        val v0 = Fase66Core.ventana(pool, 0)
        assertEquals(5, v0.size)
        assertEquals(5, v0.distinct().size)
        val v1 = Fase66Core.ventana(pool, 5)
        assertTrue(v1.none { it in v0 })
        // Al final del pool la ventana sigue ciclica sin repetir.
        val v2 = Fase66Core.ventana(pool, 10)
        assertEquals(5, v2.distinct().size)
    }

    @Test fun poolPequenoNoRepite() {
        assertEquals(listOf("BTC", "ETH"),
            Fase66Core.ventana(listOf("BTC", "ETH"), 0))
        assertTrue(Fase66Core.ventana(emptyList<String>(), 0).isEmpty())
    }

    @Test fun desplazamientoAvanzaYReiniciaAlAgotarse() {
        assertEquals(5, Fase66Core.siguienteDesplazamiento(13, 0))
        assertEquals(10, Fase66Core.siguienteDesplazamiento(13, 5))
        assertEquals(0, Fase66Core.siguienteDesplazamiento(13, 10))
        assertEquals(0, Fase66Core.siguienteDesplazamiento(5, 0))
    }
}
