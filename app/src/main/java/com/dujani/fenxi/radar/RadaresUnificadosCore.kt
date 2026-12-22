// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.radar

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
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

/** Fase 53: todos los radares de la app con el mismo diseno
 *  que Contagio (imagen 2 de Dujani): circulos/anillos en
 *  todo el interior del contorno del panel y luces rojas y
 *  verdes que se mueven de manera aleatoria por todo el
 *  radar cambiando de color verde/rojo aleatoriamente.
 *  Las luces son el adorno del radar pedido; los chips de
 *  las esquinas siguen mostrando la variacion real. */
object RadaresUnificadosCore {
    /** Pantallas con radar: Radar en vivo, Contagio,
     *  Anomalias (deteccion en vivo) y Vigilancia. Todas
     *  usan el mismo PanelRadar51 + Radar43. */
    val radares = listOf("002", "018", "020", "033")

    /** Fracciones de los anillos: el mayor llega a todo el
     *  contorno interior del panel (sin aro exterior). */
    val anillos = listOf(0.18f, 0.36f, 0.54f, 0.72f, 0.90f, 1.0f)

    const val luces = 16

    private fun hash53(n: Int): Float {
        var x = (n * 2654435761L) and 0xFFFFFFFFL
        x = x xor (x shr 13); x = (x * 1274126177L) and 0xFFFFFFFFL
        x = x xor (x shr 16)
        return (x and 0xFFFFFFL) / 16777216f
    }

    /** Posicion normalizada (-1..1) y color de una luz en el
     *  tiempo t (segundos): trayectoria aleatoria suave por
     *  todo el radar, siempre dentro del contorno eliptico,
     *  y cambio de color rojo/verde en intervalos aleatorios
     *  propios de cada luz. Devuelve (x, y, esVerde). */
    fun luz53(semilla: Int, t: Float): Triple<Float, Float, Boolean> {
        val p1 = hash53(semilla * 7 + 1) * 6.2832f
        val p2 = hash53(semilla * 7 + 2) * 6.2832f
        val p3 = hash53(semilla * 7 + 3) * 6.2832f
        val p4 = hash53(semilla * 7 + 4) * 6.2832f
        val v1 = 0.35f + hash53(semilla * 7 + 5) * 0.65f
        val v2 = 0.35f + hash53(semilla * 7 + 6) * 0.65f
        var x = 0.62f * sin(t * v1 + p1) + 0.30f * sin(t * v2 * 1.7f + p2)
        var y = 0.62f * cos(t * v2 + p3) + 0.30f * cos(t * v1 * 1.3f + p4)
        val m = sqrt(x * x + y * y)
        if (m > 0.92f) { x *= 0.92f / m; y *= 0.92f / m }
        val periodo = 1.6f + hash53(semilla * 7 + 7) * 2.8f
        val tramo = floor(t / periodo + hash53(semilla * 13 + 3) * 10f).toInt()
        val esVerde = hash53(semilla * 31 + tramo * 17) >= 0.5f
        return Triple(x, y, esVerde)
    }
}
