package com.dujani.cryptoalert.radar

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
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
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
