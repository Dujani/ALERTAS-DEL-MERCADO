// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert.noticias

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
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
/** Fase 67 (orden Dujani 2026-12-21):
 *  1. Noticias: sentimiento y ACTIVAR ALERTAS debajo de los
 *     botones de mercados; botones en columnas de 4 dentro del
 *     contorno; etiqueta de quien publico en la esquina
 *     superior derecha dentro del contorno y verificada/no
 *     verificada en la inferior derecha, mismo tamano de letra,
 *     sin tapar el titulo completo.
 *  2. Inteligencia IA: diseno de la primera imagen (dorado,
 *     circuitos, chip con grafica, velocimetro miedo/codicia y
 *     BTC/ETH/SOL abajo) reemplazando la lupa de la segunda,
 *     con Clonacion pro universal.
 *  3. Fuentes: tamano principal y tamano de descripcion con
 *     barras 0-100 debajo del boton FUENTES, aplicadas a toda
 *     la app; DESCARGAR FUENTES como boton que abre ventana con
 *     scroll, dos columnas y unas 100 fuentes. */
object EtiquetadoNoticiasCore {
    /** Columnas de los botones de mercados en Noticias. */
    const val columnasMercados67 = 4

    /** Tamano de letra de las dos etiquetas de cada noticia:
     *  quien publico y verificada/no verificada, el mismo. */
    const val tamanoEtiquetaNoticia67 = 12

    /** Escala real de las barras de tamano 0-100: 50 = tamano
     *  actual (1.0), 0 = 0.6 y 100 = 1.4. */
    fun escalaFuente67(valor: Int): Float =
        0.6f + valor.coerceIn(0, 100) / 100f * 0.8f

    /** Principal = titulos, botones y cifras (14 sp o mas);
     *  descripcion = textos de apoyo (menos de 14 sp). */
    fun esPrincipal67(fontSizeSp: Float): Boolean = fontSizeSp >= 14f

    fun tamanoEscalado67(fontSizeSp: Float, principal: Int,
                         descripcion: Int): Float =
        fontSizeSp * escalaFuente67(
            if (esPrincipal67(fontSizeSp)) principal else descripcion)

    /** Catalogo descargable: 100 fuentes reales de Google Fonts. */
    val catalogoFuentes67 = listOf(
        "Orbitron", "Rajdhani", "Exo 2", "Oswald", "Montserrat",
        "Roboto", "Open Sans", "Lato", "Playfair Display",
        "JetBrains Mono", "Inter", "Poppins", "Raleway", "Nunito",
        "Work Sans", "Rubik", "Kanit", "Barlow", "Mulish", "Manrope",
        "Archivo", "Heebo", "Karla", "Fira Sans", "PT Sans",
        "Source Sans 3", "Noto Sans", "Ubuntu", "Titillium Web",
        "Chakra Petch", "Saira", "Michroma", "Audiowide", "Syncopate",
        "Electrolize", "Share Tech Mono", "Space Grotesk",
        "Space Mono", "IBM Plex Sans", "IBM Plex Mono", "Cabin",
        "Hind", "Signika", "Asap", "Cairo", "Tajawal", "Almarai",
        "Varela Round", "Quicksand", "Comfortaa", "Jost", "Outfit",
        "Sora", "Bricolage Grotesque", "Fraunces", "Lora",
        "Merriweather", "PT Serif", "Bitter", "Arvo", "Zilla Slab",
        "Roboto Slab", "Slabo 27px", "Crimson Text", "EB Garamond",
        "Cormorant Garamond", "Libre Baskerville", "Cinzel",
        "Marcellus", "Cormorant", "Spectral", "Vollkorn", "Domine",
        "Bebas Neue", "Anton", "Archivo Black", "Alfa Slab One",
        "Righteous", "Bungee", "Monoton", "Faster One", "Wallpoet",
        "Black Ops One", "Stardos Stencil", "Saira Stencil One",
        "Keania One", "Khand", "Pathway Gothic One", "Fjalla One",
        "Yanone Kaffeesatz", "Economica", "Cuprum", "Armata",
        "Jura", "Aldrich", "Quantico", "Changa",
        "El Messiri", "Marvel", "Text Me One"
    ).distinct()

    val puntos = listOf(
        "NOTICIAS SENTIMIENTO Y ACTIVAR DEBAJO DE BOTONES MERCADOS",
        "BOTONES MERCADOS EN COLUMNAS DE 4 DENTRO DEL CONTORNO",
        "QUIEN PUBLICO ARRIBA DERECHA Y VERIFICADA ABAJO DERECHA",
        "INTELIGENCIA IA DISENO DORADO PRIMERA IMAGEN",
        "TAMANO PRINCIPAL Y DESCRIPCION BARRAS 0 A 100",
        "DESCARGAR FUENTES VENTANA SCROLL DOS COLUMNAS 100 FUENTES"
    )
}
