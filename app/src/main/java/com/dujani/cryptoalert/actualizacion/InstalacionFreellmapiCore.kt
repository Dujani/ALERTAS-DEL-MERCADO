package com.dujani.cryptoalert.actualizacion

import com.dujani.cryptoalert.*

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
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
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
