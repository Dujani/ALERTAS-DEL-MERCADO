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
/** Fase 54 (orden Dujani 2026-12-21): radar 30 % menos
 *  ancho/alto, Ajustes que si se aplican (fuente, contorno,
 *  ancho, intervalo y sensibilidad) y boton MODIFICAR FUENTES
 *  para descargar o subir fuentes TTF/OTF/ZIP y aplicarlas a
 *  todas las letras de la aplicacion. */
object RadarAjustesCore {
    /** Fase 58: radares con el ancho de los botones (todo el
     *  ancho del apartado) y rotacion lenta continua de 5 s. */
    const val escalaRadar = 1.0f
    const val rotacionRadarMs = 5000
    const val altoRadarDp = 259          // 370 * 0.70
    const val altoRadarMinDp = 231       // 330 * 0.70
    const val margenChipsRadarDp = 34    // 48 * 0.70

    /** Catalogo descargable de Google Fonts (TTF real). */
    val catalogo = listOf(
        "Orbitron", "Rajdhani", "Exo 2", "Oswald", "Montserrat",
        "Roboto", "Open Sans", "Lato", "Playfair Display",
        "JetBrains Mono"
    )

    fun urlCss54(nombre: String): String =
        "https://fonts.googleapis.com/css?family=" +
            nombre.trim().replace(" ", "+")

    /** Extrae la primera URL de fuente del CSS de Google Fonts. */
    fun urlFuente54(css: String): String? =
        Regex("""url\((https://[^)]+)\)""").find(css)?.groupValues?.get(1)

    fun esFuente54(nombre: String): Boolean {
        val n = nombre.lowercase()
        return n.endsWith(".ttf") || n.endsWith(".otf") ||
            n.endsWith(".ttc")
    }

    fun esZip54(nombre: String, bytes: ByteArray): Boolean =
        nombre.lowercase().endsWith(".zip") ||
            (bytes.size > 2 && bytes[0] == 'P'.code.toByte() &&
                bytes[1] == 'K'.code.toByte())

    /** Cabecera real de fuente: TTF, OTF (OTTO) o TTC (ttcf). */
    fun cabeceraFuente54(b: ByteArray): Boolean {
        if (b.size < 4) return false
        val t = String(b.copyOfRange(0, 4), Charsets.US_ASCII)
        return t == "OTTO" || t == "ttcf" || t == "true" ||
            (b[0].toInt() == 0 && b[1].toInt() == 1 &&
                b[2].toInt() == 0 && b[3].toInt() == 0)
    }

    /** Nombre de archivo seguro dentro de filesDir/fuentes54. */
    fun nombreSeguro54(nombre: String): String {
        val limpio = nombre.substringAfterLast('/')
            .substringAfterLast('\\')
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .trim('.', '_')
        return limpio.ifBlank { "fuente.ttf" }
    }

    /** Elige la fuente del ZIP: prefiere Regular, luego la mayor. */
    fun elegirEnZip54(candidatas: List<Pair<String, Int>>): String? =
        candidatas.filter { esFuente54(it.first) }
            .sortedWith(compareByDescending<Pair<String, Int>> {
                it.first.lowercase().contains("regular")
            }.thenByDescending { it.second })
            .firstOrNull()?.first

    fun intervalo54(min: Int): Int = min.coerceIn(1, 60)
    fun sensibilidad54(z: Double): Double = z.coerceIn(1.5, 4.0)
    fun contorno54(v: Int): Int = v.coerceIn(0, 100)
    fun ancho54(v: Int): Int = v.coerceIn(0, 100)

    val puntos = listOf(
        "RADAR 30 POR CIENTO MENOS ANCHO Y ALTO",
        "AJUSTES FUENTE CONTORNO ANCHO INTERVALO SENSIBILIDAD SE APLICAN AL MOMENTO",
        "BOTON MODIFICAR FUENTES DEBAJO DE LOS BOTONES DE FUENTES",
        "DESCARGAR FUENTES O SUBIR TTF OTF ZIP Y APLICAR A TODAS LAS LETRAS"
    )
}
