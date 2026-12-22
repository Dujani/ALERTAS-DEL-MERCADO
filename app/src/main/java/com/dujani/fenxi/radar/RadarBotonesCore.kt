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
/**
 * Fase 66: radares sin textos arriba y botones rotando.
 *
 * Orden de Dujani (2026-12-21, captura Radar en vivo):
 * - En todos los radares se quita la palabra RADAR EN VIVO en
 *   azul de arriba a la izquierda y SONDEO / EN VIVO de arriba
 *   a la derecha.
 * - EN VIVO va abajo, en el lugar de ALCANCE 360, sin quitar
 *   el contorno (la misma pastilla con borde verde).
 * - Los cinco botones del radar (BTC, XLM, ETH, XRP, HBAR)
 *   cambian cada 10 segundos de forma aleatoria por todo el
 *   mercado seguido con cotizacion real (divisas,
 *   criptomonedas, empresas, indices, materias primas...),
 *   como las tarjetas de Inicio de la fase 63.
 */
object RadarBotonesCore {
    const val rotacionChipsMs = 10_000L
    const val cantidadChips = 5
    const val textoPieRadar = "● EN VIVO"

    /** Ventana ciclica de [cantidad] elementos desde
     *  [desplazamiento]; si el pool es menor, devuelve el pool
     *  entero sin repetir. */
    fun <T> ventana(pool: List<T>, desplazamiento: Int,
                    cantidad: Int = cantidadChips): List<T> {
        if (pool.isEmpty()) return emptyList()
        if (pool.size <= cantidad) return pool
        val inicio = ((desplazamiento % pool.size) + pool.size) % pool.size
        return (0 until cantidad).map { pool[(inicio + it) % pool.size] }
    }

    /** Siguiente desplazamiento: avanza una ventana completa;
     *  al agotarse el pool vuelve a 0 (y se vuelve a barajar). */
    fun siguienteDesplazamiento(poolSize: Int, actual: Int,
                                cantidad: Int = cantidadChips): Int =
        if (actual + cantidad >= poolSize) 0 else actual + cantidad
}
