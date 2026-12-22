package com.dujani.cryptoalert.ajustes

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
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
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

// Fase 48: 12 puntos de Dujani (2026-12-20 18:34-18:42 CST).
// Nombre ALERTAS DEL MERCADO, icono impregnado, fuera PANTALLA NNN,
// campana a la derecha, Secciones al centro de la barra inferior,
// tarjetas sin azul, velocimetro sin fondo encima y con la info
// detras de la aguja, retroceso dentro de la app, contornos en
// Ajustes, tema COBRE INDUSTRIAL con fuente/contorno/altura 0-100
// y todas las letras en mayusculas.
object TemaAjustesCore {
    val nombreApp = "FĒNXĪ"
    val subtituloApp = "SEÑALES INTELIGENTES"
    // Barra inferior: Secciones en el centro, entre Senales y Alertas.
    val barraInferior = listOf("INICIO", "SEÑALES", "SECCIONES", "ALERTAS", "AJUSTES")
    val destinosBarra = listOf("001", "027", "043", "006", "038")
    // Mismo color naranja/negro-gris del resto de apartados.
    val naranja = Color(0xFFE88434)
    val grisMetal = IndustrialRetrofuturistaCore.metalOscuro
    val fuentes = listOf("SISTEMA", "SERIF", "MONO", "REDONDA")
    fun familiaFuente(nombre: String): FontFamily = when (nombre.uppercase()) {
        "SERIF" -> FontFamily.Serif
        "MONO" -> FontFamily.Monospace
        "REDONDA" -> FontFamily(android.graphics.Typeface.create(
            "sans-serif-rounded", android.graphics.Typeface.NORMAL))
        else -> FontFamily.Default
    }
    /** Contorno 0-100 -> ancho de borde real en dp (0 = sin borde). */
    fun bordeDp(contorno: Int) = Contornos.bordeDp(contorno)
    /** Fase 68: ALTURA DE CONTORNOS 0-100 -> escala vertical
     *  real (50 = altura actual). Solo altura, nunca ancho. */
    fun escalaAlturaContornos(valor: Int): Float =
        Contornos.escalaAltura(valor)
    /** Nombre anterior de la misma escala; se conserva para
     *  las pruebas de fases pasadas. */
    fun escalaControles(valor: Int): Float =
        escalaAlturaContornos(valor)
    /** Fase 78: brocha central de contorno (claro, color, oscuro)
     *  desde la variable de tema; textos/fondos/velas intactos. */
    fun brochaContorno78(colorInt: Int): androidx.compose.ui.graphics.Brush {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(colorInt, hsv)
        val claro = android.graphics.Color.HSVToColor(floatArrayOf(
            hsv[0], (hsv[1] * .65f).coerceIn(0f, 1f),
            (hsv[2] * 1.25f).coerceIn(0f, 1f)))
        val oscuro = android.graphics.Color.HSVToColor(floatArrayOf(
            hsv[0], hsv[1], (hsv[2] * .45f).coerceIn(0f, 1f)))
        return androidx.compose.ui.graphics.Brush.verticalGradient(
            listOf(Color(claro), Color(colorInt), Color(oscuro)))
    }
    fun hexContorno78(colorInt: Int): String =
        "#%06X".format(colorInt and 0xFFFFFF)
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
        "TEMAS: fuente, contorno 0-100 y altura de contornos 0-100",
        "todas las letras en mayusculas sin excepcion"
    )
}

/** Tema elegido en AJUSTES > TEMA, aplicado de verdad en la app. */
data class Tema48(
    val fuente: String = "SISTEMA",
    val contorno: Int = 60,
    /** Fase 68: ALTURA DE CONTORNOS (antes ancho de
     *  controles y contornos); mismo valor guardado. */
    val alturaContornos: Int = 50,
    /** Fase 67: barras 0-100 de tamano principal/descripcion. */
    val tamanoPrincipal: Int = 50,
    val tamanoDescripcion: Int = 50,
    /** Fase 78: color global de contornos 24 bits. */
    val colorContorno: Int = 0xFFFF7A1A.toInt()
)
val LocalTema48 = compositionLocalOf { Tema48() }
