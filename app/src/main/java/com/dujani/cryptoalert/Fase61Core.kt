package com.dujani.cryptoalert

// Fase 61: fondo gris/negro como antes y solo el contorno naranja.
// Causa raiz: el shader AGSL compartido sumaba el acento naranja
// (fresnel, banda, foco, bordes superior/inferior) sobre toda la
// superficie de cada placa, tiñendo el interior de naranja/cobre
// aunque la base ya era grafito (captura de Dujani 2026-12-21).
// Correccion: shader con luz neutra gris azulada, sin ningun
// termino de acento; el naranja queda solo en el borde Compose
// de las primitivas compartidas (Placa42/43/47, cabecera, boton
// y chip), con el ancho del ajuste Contorno de Temas.
object Fase61Core {
    // Interior: grafito neutro (canales casi iguales, sin naranja).
    val fondoOscuro = 0xFF0D1117L
    val fondoElevado = 0xFF151B22L
    val metalOscuro = 0xFF202832L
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
        return r > 180 && g in 60..200 && b < 90 && r > g && g > b
    }
}
