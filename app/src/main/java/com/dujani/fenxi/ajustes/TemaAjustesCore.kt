// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ajustes

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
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
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

// Fase 48: 12 puntos de Dujani (2026-12-20 18:34-18:42 CST).
// Nombre FĒNXĪ, icono impregnado, fuera PANTALLA NNN,
// campana a la derecha, Secciones al centro de la barra inferior,
// tarjetas sin azul, velocimetro sin fondo encima y con la info
// detras de la aguja, retroceso dentro de la app, contornos en
// Ajustes, tema COBRE INDUSTRIAL con fuente/contorno/altura 0-100
// y todas las letras en mayusculas.
object TemaAjustesCore {
    val nombreApp = "FĒNXĪ"
    val subtituloApp = "SEÑALES INTELIGENTES"
    // Barra inferior fase 86: Oportunidades en vez de Senales,
    // Mercado en el medio (izquierda de Secciones) en vez de Alertas.
    val barraInferior = listOf("INICIO", "OPORTUNIDADES", "MERCADO", "SECCIONES", "AJUSTES")
    val destinosBarra = listOf("001", "027", "003", "043", "038")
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
        "FĒNXĪ conservando SEÑALES INTELIGENTES",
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
    val colorContorno: Int = 0xFFFF7A1A.toInt(),
    /** Fase 88: estilo NORMAL/BOLD/ITALICA aplicado a todas
     *  las fuentes de la app sin excepcion. */
    val estiloFuente: String = "NORMAL"
)
val LocalTema48 = compositionLocalOf { Tema48() }
