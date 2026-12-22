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

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.sqrt

class Fase53Test {
    @Test fun todosLosRadaresMismoDiseno() {
        assertEquals(listOf("002", "018", "020", "033"), RadaresUnificadosCore.radares)
        assertEquals(1.0f, RadaresUnificadosCore.anillos.last(), 0.001f)
        assertTrue(RadaresUnificadosCore.anillos.zipWithNext().all { it.first < it.second })
    }

    @Test fun lucesDentroDelContornoYSeMueven() {
        for (semilla in 1..24) {
            var anterior: Pair<Float, Float>? = null
            var seMovio = false
            var t = 0f
            while (t < 60f) {
                val (x, y, _) = RadaresUnificadosCore.luz53(semilla, t)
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
        for (semilla in 100 until 100 + RadaresUnificadosCore.luces) {
            var previo: Boolean? = null
            var t = 0f
            while (t < 120f) {
                val verde = RadaresUnificadosCore.luz53(semilla, t).third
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
