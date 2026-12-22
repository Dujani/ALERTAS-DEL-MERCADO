// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.actualizacion

import com.dujani.fenxi.*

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
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import java.util.Locale

/**
 * Fase 62: cierre al instalar, FreeLLMAPI real y lista GGUF.
 *
 * Causa raiz del cierre (registro revisado en codigo): desde la
 * fase 57 la APK descargada vive en filesDir/actualizaciones, pero
 * res/xml/file_paths.xml solo declaraba cache-path. Al tocar
 * INSTALAR, FileProvider.getUriForFile lanzaba
 * IllegalArgumentException ("Failed to find configured root") fuera
 * de cualquier runCatching y la app se cerraba. Correccion: raiz
 * files-path "actualizaciones/" declarada y getUriForFile protegido.
 */
object InstalacionFreellmapiCore {
    /** Carpeta de la descarga; debe coincidir con file_paths.xml. */
    const val CARPETA_ACTUALIZACIONES = "actualizaciones"

    /** Fase 79: motor FreeLLMAPI integrado en esta aplicacion
     *  (puerto 3002). Ya no se busca el 3001 de la otra app. */
    const val URL_FREELLMAPI_LOCAL = "http://127.0.0.1:3002"

    /** El enlace GitHub de FreeLLMAPI (o su nombre) identifica el
     *  servidor local de su app, no un repositorio sin modelos. */
    fun esFreeLlmApi62(entrada: String): Boolean {
        val t = entrada.lowercase(Locale.US)
        return "freellmapi" in t &&
            ("github.com" in t || t.trim() == "freellmapi")
    }

    /** Solo modelos con archivo GGUF: los demas formatos no se
     *  ejecutan en local y no aparecen en la lista. */
    fun soloConGguf62(
        modelos: List<AdministradoresIa.ModeloLocal58>
    ): List<AdministradoresIa.ModeloLocal58> =
        modelos.filter { it.archivosGguf.isNotEmpty() }

    /** Fase 62: estilos de fuente elegibles en la ventana FUENTES. */
    val ESTILOS_FUENTE = listOf("NORMAL", "BOLD", "ITÁLICA")

    fun estiloFuenteValido62(estilo: String): String =
        if (estilo.uppercase() in ESTILOS_FUENTE) estilo.uppercase()
        else "NORMAL"

    /** Fase 62: color de la confianza IA calibrada por nivel:
     *  verde alta, ambar media, rojo baja. */
    fun nivelConfianza62(confianza: Int): String = when {
        confianza >= 70 -> "VERDE"
        confianza >= 50 -> "AMBAR"
        else -> "ROJO"
    }

    /** Estado legible: EN_EJECUCION se muestra EN EJECUCIÓN. */
    fun etiquetaEstado62(estado: String): String =
        AdministradoresIa.Estado58.entries.firstOrNull { it.name == estado }
            ?.etiqueta ?: estado.replace('_', ' ')
}
