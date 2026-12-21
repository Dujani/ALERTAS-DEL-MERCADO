// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Fase 72: radar rectangular sin aro gris, sin botones
 *  fijos ni puntitos sueltos, unos 20 botones en movimiento
 *  por todo el rectangulo en todos los radares. */
class Fase72Test {

    @Test fun sinAroGrisNiFijosNiPuntitos() {
        assertFalse(Fase72Core.aroGrisRadar72)
        assertEquals(0, Fase72Core.botonesFijosRadar72)
        assertEquals(0, Fase72Core.puntitosSueltosRadar72)
        assertEquals(20, Fase72Core.botonesRadar72)
        assertEquals(10_000L, Fase72Core.rotacionBotonesRadarMs72)
    }

    @Test fun barridoLlegaATodosLosPuntosDelRectangulo() {
        // Mitad de la diagonal: alcanza las esquinas.
        val r = Fase72Core.radioBarrido72(800f, 600f)
        assertEquals(500f, r, 0.01f)
        assertTrue(r > 400f && r > 300f)
        // Circulos y lineas abarcan de borde a borde.
        assertEquals(1f, Fase72Core.circulos72.last())
        assertTrue(Fase72Core.lineas72.contains(0f))
        assertEquals(-2f / 3f, Fase72Core.lineas72.first())
        assertEquals(2f / 3f, Fase72Core.lineas72.last())
    }

    @Test fun reboteRectangularSinDetenersePorTodoElRectangulo() {
        var alcanzoEsquina = false
        for (semilla in 1..20) {
            var anterior = Fase72Core.reboteRectangular72(semilla, 0f)
            var cambios = 0
            var signoAnterior = 0
            var t = 0f
            while (t < 60f) {
                t += 0.25f
                val p = Fase72Core.reboteRectangular72(semilla, t)
                assertTrue(kotlin.math.abs(p.first) <= 0.92f)
                assertTrue(kotlin.math.abs(p.second) <= 0.92f)
                // Sin recorte al disco: puede estar cerca de una
                // esquina del rectangulo a la vez en x e y.
                if (kotlin.math.abs(p.first) > 0.7f &&
                    kotlin.math.abs(p.second) > 0.7f)
                    alcanzoEsquina = true
                val dx = p.first - anterior.first
                val signo = when { dx > 0.001f -> 1
                    dx < -0.001f -> -1; else -> 0 }
                if (signo != 0 && signoAnterior != 0 &&
                    signo != signoAnterior) cambios++
                if (signo != 0) signoAnterior = signo
                anterior = p
            }
            assertTrue(cambios >= 2)
        }
        assertTrue(alcanzoEsquina)
    }

    @Test fun ventanaDe20BotonesSinRepetir() {
        val pool = (1..57).toList()
        val v0 = Fase66Core.ventana(pool, 0, Fase72Core.botonesRadar72)
        assertEquals(20, v0.size)
        assertEquals(20, v0.distinct().size)
        val v1 = Fase66Core.ventana(pool, 20, Fase72Core.botonesRadar72)
        assertEquals(20, v1.size)
        assertTrue(v1.none { it in v0 })
        assertEquals(40, Fase66Core.siguienteDesplazamiento(
            57, 20, Fase72Core.botonesRadar72))
        assertEquals(0, Fase66Core.siguienteDesplazamiento(
            57, 40, Fase72Core.botonesRadar72))
        // Pool menor que 20: se muestran los que hay, sin
        // repetir ni inventar mercados.
        assertEquals(13, Fase66Core.ventana((1..13).toList(), 0,
            Fase72Core.botonesRadar72).size)
    }
}
