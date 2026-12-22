// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Fase 72: radar rectangular sin aro gris, sin botones
 *  fijos ni puntitos sueltos, unos 20 botones en movimiento
 *  por todo el rectangulo en todos los radares. */
class Fase72Test {

    @Test fun sinAroGrisNiFijosNiPuntitos() {
        assertFalse(RadarRectangularCore.aroGrisRadar72)
        assertEquals(0, RadarRectangularCore.botonesFijosRadar72)
        assertEquals(0, RadarRectangularCore.puntitosSueltosRadar72)
        assertEquals(20, RadarRectangularCore.botonesRadar72)
        assertEquals(10_000L, RadarRectangularCore.rotacionBotonesRadarMs72)
    }

    @Test fun barridoLlegaATodosLosPuntosDelRectangulo() {
        // Mitad de la diagonal: alcanza las esquinas.
        val r = RadarRectangularCore.radioBarrido72(800f, 600f)
        assertEquals(500f, r, 0.01f)
        assertTrue(r > 400f && r > 300f)
        // Circulos y lineas abarcan de borde a borde.
        assertEquals(1f, RadarRectangularCore.circulos72.last())
        assertTrue(RadarRectangularCore.lineas72.contains(0f))
        assertEquals(-2f / 3f, RadarRectangularCore.lineas72.first())
        assertEquals(2f / 3f, RadarRectangularCore.lineas72.last())
    }

    @Test fun reboteRectangularSinDetenersePorTodoElRectangulo() {
        var alcanzoEsquina = false
        for (semilla in 1..20) {
            var anterior = RadarRectangularCore.reboteRectangular72(semilla, 0f)
            var cambios = 0
            var signoAnterior = 0
            var t = 0f
            while (t < 60f) {
                t += 0.25f
                val p = RadarRectangularCore.reboteRectangular72(semilla, t)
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
        val v0 = RadarBotonesCore.ventana(pool, 0, RadarRectangularCore.botonesRadar72)
        assertEquals(20, v0.size)
        assertEquals(20, v0.distinct().size)
        val v1 = RadarBotonesCore.ventana(pool, 20, RadarRectangularCore.botonesRadar72)
        assertEquals(20, v1.size)
        assertTrue(v1.none { it in v0 })
        assertEquals(40, RadarBotonesCore.siguienteDesplazamiento(
            57, 20, RadarRectangularCore.botonesRadar72))
        assertEquals(0, RadarBotonesCore.siguienteDesplazamiento(
            57, 40, RadarRectangularCore.botonesRadar72))
        // Pool menor que 20: se muestran los que hay, sin
        // repetir ni inventar mercados.
        assertEquals(13, RadarBotonesCore.ventana((1..13).toList(), 0,
            RadarRectangularCore.botonesRadar72).size)
    }
}
