// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.graficas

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
/**
 * Fase 69, graficos con Clonacion pro universal desde la
 * primera imagen de Dujani (marco de cobre con tornillos,
 * rejilla tenue, velas brillantes verdes/rojas con mecha,
 * linea de media cobre y botones 5M 15M 30M 1H 4H 1D 1S
 * 1MES). Mismo diseno de barras en tarjetas y al abrir un
 * activo, completo, en todos los apartados con graficas.
 *
 * Sincronizacion: la ultima barra es la del tiempo elegido
 * en curso segun la hora real del mercado; crece con la
 * fraccion transcurrida de ese tiempo y cambia a la
 * siguiente barra al completarse (5M a los 5 minutos, 15M a
 * los 15, y asi con cada tiempo; 1MES = 30 dias).
 */
object GraficosVelasCore {
    val tiempos = GraficosVelas.temporalidades

    fun duracionMs69(tiempo: String): Long = GraficosVelas.duracionMs(tiempo)

    /** Inicio de la barra en curso, alineado a la hora real. */
    fun inicioBarra69(ahoraMs: Long, tiempo: String): Long {
        val d = duracionMs69(tiempo)
        return ahoraMs - Math.floorMod(ahoraMs, d)
    }

    /** Fraccion 0-1 transcurrida de la barra en curso. */
    fun fraccionBarra69(ahoraMs: Long, tiempo: String): Float {
        val d = duracionMs69(tiempo)
        return (Math.floorMod(ahoraMs, d).toFloat() / d).coerceIn(0f, 1f)
    }

    /** Milisegundos para que la barra se complete y cambie. */
    fun restanteMs69(ahoraMs: Long, tiempo: String): Long =
        duracionMs69(tiempo) - Math.floorMod(ahoraMs, duracionMs69(tiempo))
}
