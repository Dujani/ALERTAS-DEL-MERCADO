package com.dujani.cryptoalert.diseno

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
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
