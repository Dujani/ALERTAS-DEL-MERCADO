// © 2026 Dujani. Todos los derechos reservados.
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
/**
 * Fase 72: radar rectangular (orden de Dujani 2026-12-21,
 * captura Radar en vivo).
 *
 * - Fuera el circulo gris (aro metalico) que rodeaba el radar.
 * - Todas las lineas y circulos abarcan todo el interior del
 *   rectangulo, lineas verticales incluidas; el barrido
 *   escanea todo el rectangulo y llega a todos los puntos al
 *   dar vueltas, sin quitar el color de fondo fuera del radar.
 * - Fuera los botones fijos laterales (PLATA, NVDA, NASDAQ,
 *   USD, XRP): unos 20 botones en total en movimiento, con el
 *   mismo diseno de los que ya se movian (icono oficial en
 *   placa industrial y punto verde/rojo segun la variacion
 *   real), de diferentes mercados aleatoriamente.
 * - Fuera los puntitos rojos y verdes sueltos que no son
 *   botones.
 * - En todos los radares (componente compartido PanelRadar51
 *   + Radar43: Radar en vivo, Contagio, Deteccion en vivo y
 *   Vigilancia).
 */
object RadarRectangularCore {
    /** Botones en movimiento dentro del radar. */
    const val botonesRadar72 = 20
    /** Rotan de mercado aleatoriamente cada 10 segundos. */
    const val rotacionBotonesRadarMs72 = 10_000L
    /** Sin botones fijos laterales ni puntitos sueltos. */
    const val botonesFijosRadar72 = 0
    const val puntitosSueltosRadar72 = 0
    /** Sin el circulo/aro gris que rodeaba el radar. */
    const val aroGrisRadar72 = false

    private fun hash72(n: Int): Float {
        var x = (n * 2654435761L) and 0xFFFFFFFFL
        x = x xor (x shr 13); x = (x * 1274126177L) and 0xFFFFFFFFL
        x = x xor (x shr 16)
        return (x and 0xFFFFFFL) / 16777216f
    }

    /**
     * Posicion normalizada (-1..1 en cada eje) de un boton del
     * radar rectangular en el tiempo t (segundos ya escalados
     * al 70 % de la fase 71): rebota aleatoriamente en bucle
     * sin detenerse por todo el rectangulo, sin el recorte al
     * disco circular anterior. Cada semilla tiene velocidades
     * y fases propias.
     */
    fun reboteRectangular72(semilla: Int, t: Float): Pair<Float, Float> {
        val v1 = 0.35f + hash72(semilla * 7 + 5) * 0.65f
        val v2 = 0.35f + hash72(semilla * 7 + 6) * 0.65f
        val p1 = hash72(semilla * 7 + 1) * 6.2832f
        val p2 = hash72(semilla * 7 + 2) * 6.2832f
        val x = 0.92f * RepositoriosIaExtra.triangular71(t * v1 + p1)
        val y = 0.92f * RepositoriosIaExtra.triangular71(t * v2 + p2)
        return x to y
    }

    /**
     * Radio del barrido para que la linea llegue a todos los
     * puntos del rectangulo al dar vueltas: la mitad de la
     * diagonal (esquinas incluidas).
     */
    fun radioBarrido72(ancho: Float, alto: Float): Float =
        kotlin.math.sqrt((ancho / 2f) * (ancho / 2f) +
            (alto / 2f) * (alto / 2f))

    /** Fracciones de los circulos (elipses) que abarcan todo
     *  el interior del rectangulo, de borde a borde. */
    val circulos72 = listOf(1f / 6f, 2f / 6f, 3f / 6f, 4f / 6f,
        5f / 6f, 1f)

    /** Fracciones de las lineas verticales y horizontales que
     *  cruzan todo el rectangulo. */
    val lineas72 = listOf(-2f / 3f, -1f / 3f, 0f, 1f / 3f, 2f / 3f)
}
