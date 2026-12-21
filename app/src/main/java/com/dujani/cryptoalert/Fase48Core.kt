package com.dujani.cryptoalert

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

// Fase 48: 12 puntos de Dujani (2026-12-20 18:34-18:42 CST).
// Nombre ALERTAS DEL MERCADO, icono impregnado, fuera PANTALLA NNN,
// campana a la derecha, Secciones al centro de la barra inferior,
// tarjetas sin azul, velocimetro sin fondo encima y con la info
// detras de la aguja, retroceso dentro de la app, contornos en
// Ajustes, tema COBRE INDUSTRIAL con fuente/contorno/ancho 0-100
// y todas las letras en mayusculas.
object Fase48Core {
    val nombreApp = "ALERTAS DEL MERCADO"
    val subtituloApp = "SEÑALES INTELIGENTES"
    // Barra inferior: Secciones en el centro, entre Senales y Alertas.
    val barraInferior = listOf("INICIO", "SEÑALES", "SECCIONES", "ALERTAS", "AJUSTES")
    val destinosBarra = listOf("001", "027", "043", "006", "038")
    // Mismo color naranja/negro-gris del resto de apartados.
    val naranja = Color(0xFFE88434)
    val grisMetal = Fase47Core.metalOscuro
    val fuentes = listOf("SISTEMA", "SERIF", "MONO", "REDONDA")
    fun familiaFuente(nombre: String): FontFamily = when (nombre.uppercase()) {
        "SERIF" -> FontFamily.Serif
        "MONO" -> FontFamily.Monospace
        "REDONDA" -> FontFamily(android.graphics.Typeface.create(
            "sans-serif-rounded", android.graphics.Typeface.NORMAL))
        else -> FontFamily.Default
    }
    /** Contorno 0-100 -> ancho de borde real en dp (0 = sin borde). */
    fun bordeDp(contorno: Int) = (contorno.coerceIn(0, 100) / 40f).dp
    /** Ancho de controles 0-100 -> escala real 0.7-1.3. */
    fun escalaControles(ancho: Int): Float =
        0.65f + ancho.coerceIn(0, 100) / 100f * 0.7f
    val puntos = listOf(
        "ALERTAS DEL MERCADO conservando SEÑALES INTELIGENTES",
        "icono mas pequeno completo impregnado en el relieve",
        "fuera icono PANTALLA NNN arriba a la derecha",
        "campana a la derecha con letra centrada debajo",
        "SECCIONES al centro entre SEÑALES y ALERTAS, movida de AJUSTES",
        "tarjetas de SECCIONES naranja/negro gris sin azul",
        "velocimetro: info detras de la aguja sin fondo negro encima",
        "retroceder dentro de la app sin salir",
        "NOTIFICACIONES/SONIDO/VIBRACION con contorno de IDIOMA/MONEDA/TEMA",
        "tema solo COBRE INDUSTRIAL sin 001-048",
        "TEMAS: fuente, contorno 0-100 y ancho de controles 0-100",
        "todas las letras en mayusculas sin excepcion"
    )
}

/** Tema elegido en AJUSTES > TEMA, aplicado de verdad en la app. */
data class Tema48(
    val fuente: String = "SISTEMA",
    val contorno: Int = 60,
    val anchoControles: Int = 50,
    /** Fase 67: barras 0-100 de tamano principal/descripcion. */
    val tamanoPrincipal: Int = 50,
    val tamanoDescripcion: Int = 50
)
val LocalTema48 = compositionLocalOf { Tema48() }
