package com.dujani.cryptoalert

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.sqrt

class Fase53Test {
    @Test fun todosLosRadaresMismoDiseno() {
        assertEquals(listOf("002", "018", "020", "033"), Fase53Core.radares)
        assertEquals(1.0f, Fase53Core.anillos.last(), 0.001f)
        assertTrue(Fase53Core.anillos.zipWithNext().all { it.first < it.second })
    }

    @Test fun lucesDentroDelContornoYSeMueven() {
        for (semilla in 1..24) {
            var anterior: Pair<Float, Float>? = null
            var seMovio = false
            var t = 0f
            while (t < 60f) {
                val (x, y, _) = Fase53Core.luz53(semilla, t)
                assertTrue("fuera del contorno", sqrt(x * x + y * y) <= 0.921f)
                anterior?.let {
                    if (kotlin.math.abs(it.first - x) + kotlin.math.abs(it.second - y) > 0.05f)
                        seMovio = true
                }
                anterior = x to y
                t += 0.5f
            }
            assertTrue("la luz $semilla no se mueve", seMovio)
        }
    }

    @Test fun lucesCambianDeColorAleatoriamente() {
        var verdes = 0; var rojas = 0; var cambios = 0
        for (semilla in 100 until 100 + Fase53Core.luces) {
            var previo: Boolean? = null
            var t = 0f
            while (t < 120f) {
                val verde = Fase53Core.luz53(semilla, t).third
                if (verde) verdes++ else rojas++
                if (previo != null && previo != verde) cambios++
                previo = verde
                t += 0.25f
            }
        }
        assertTrue(verdes > 0 && rojas > 0)
        assertTrue("sin cambios de color", cambios > 20)
    }
}
