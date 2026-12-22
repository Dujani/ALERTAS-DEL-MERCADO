// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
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
// Fase 61: fondo gris/negro como antes y solo el contorno naranja.
// Causa raiz: el shader AGSL compartido sumaba el acento naranja
// (fresnel, banda, foco, bordes superior/inferior) sobre toda la
// superficie de cada placa, tiñendo el interior de naranja/cobre
// aunque la base ya era grafito (captura de Dujani 2026-12-21).
// Correccion: shader con luz neutra gris azulada, sin ningun
// termino de acento; el naranja queda solo en el borde Compose
// de las primitivas compartidas (Placa42/43/47, cabecera, boton
// y chip), con el ancho del ajuste Contorno de Temas.
object ContornoNaranjaCore {
    // Interior: grafito neutro (canales casi iguales, sin naranja).
    val fondoOscuro = 0xFF000000L
    val fondoElevado = 0xFF000000L
    val metalOscuro = 0xFF000000L
    // Contorno: naranja (rojo dominante, como el boton Idioma).
    val contornoClaro = 0xFFF2B84BL
    val contornoNaranja = 0xFFFF7A1AL
    val contornoOscuro = 0xFF7A3E0EL

    fun esNeutro(argb: Long): Boolean {
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        return maxOf(r, g, b) - minOf(r, g, b) <= 24
    }

    fun esNaranja(argb: Long): Boolean {
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        return r > 90 && g in 40..200 && b < 90 && r > g && g > b
    }
}
