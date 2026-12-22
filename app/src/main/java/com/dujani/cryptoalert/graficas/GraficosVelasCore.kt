// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert.graficas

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
