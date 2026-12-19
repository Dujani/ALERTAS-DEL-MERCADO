package com.dujani.cryptoalert

import com.google.android.gms.tasks.Tasks
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

// Fase 19: traducción automática al español de titulares, resúmenes,
// declaraciones y expedientes. Motor: ML Kit Translate + Language ID
// en el dispositivo (gratuito, sin clave; el modelo de cada idioma se
// descarga una vez ~30 MB y luego traduce sin red). Ningún titular se
// envía a un servidor de traducción. El original, la fuente, el enlace
// y la fecha se conservan siempre; si algo falla se muestra el
// original marcado «sin traducir» con el motivo y opción de reintento.

/** Decisión pura (probada): qué hacer con un texto según su idioma. */
enum class DecisionTraduccion { YA_ESPANOL, TRADUCIR, SIN_TRADUCIR }

/**
 * [detectado] es el código ML Kit ("es", "en", "und"…); [idiomaFeed]
 * es el idioma declarado del RSS ("ES"/"EN"). Español no se traduce.
 * Si la detección duda ("und"), manda el idioma declarado del feed.
 */
fun decisionTraduccion(detectado: String, idiomaFeed: String): DecisionTraduccion {
    val d = detectado.lowercase().substringBefore("-")
    return when {
        d == "es" -> DecisionTraduccion.YA_ESPANOL
        d.isNotBlank() && d != "und" -> DecisionTraduccion.TRADUCIR
        idiomaFeed.equals("ES", ignoreCase = true) -> DecisionTraduccion.YA_ESPANOL
        idiomaFeed.isNotBlank() -> DecisionTraduccion.TRADUCIR
        else -> DecisionTraduccion.SIN_TRADUCIR
    }
}

/** Idioma origen efectivo para ML Kit tras la detección. */
fun idiomaOrigenTraduccion(detectado: String, idiomaFeed: String): String {
    val d = detectado.lowercase().substringBefore("-")
    return if (d.isNotBlank() && d != "und") d
    else idiomaFeed.lowercase().substringBefore("-").ifBlank { "en" }
}

/** ¿Este ítem aún necesita pasar por el traductor? */
fun necesitaTraduccion(item: NewsItem): Boolean =
    item.estadoTraduccion == "SIN_PROCESAR" ||
        item.estadoTraduccion == "SIN_TRADUCIR"

/** Texto del indicador obligatorio bajo lo traducido. */
const val INDICADOR_TRADUCIDO = "Traducido automáticamente · ver original"

/**
 * Motor ML Kit con caché de traductores por idioma y de resultados por
 * texto (titulares repetidos entre fuentes no se retraducen). Todo el
 * trabajo es bloqueante: llamar solo desde Dispatchers.IO/Default.
 */
object MotorTraduccion {
    private val traductores = ConcurrentHashMap<String, Translator>()
    private val modelosListos = ConcurrentHashMap.newKeySet<String>()
    private val cacheTextos = ConcurrentHashMap<String, String>()
    // Perezoso: las pruebas unitarias JVM no deben tocar ML Kit.
    private val identificador by lazy { LanguageIdentification.getClient() }

    /** Detecta el idioma de título+resumen; "und" si no está seguro. */
    fun detectarIdioma(texto: String): String = try {
        Tasks.await(identificador.identifyLanguage(texto.take(500)), 15, TimeUnit.SECONDS)
            ?: "und"
    } catch (_: Exception) {
        "und"
    }

    private fun traductor(origen: String): Translator =
        traductores.getOrPut(origen) {
            Translation.getClient(
                TranslatorOptions.Builder()
                    .setSourceLanguage(
                        TranslateLanguage.fromLanguageTag(origen)
                            ?: TranslateLanguage.ENGLISH
                    )
                    .setTargetLanguage(TranslateLanguage.SPANISH)
                    .build()
            )
        }

    /** Descarga el modelo del idioma una sola vez (con red). */
    private fun asegurarModelo(origen: String) {
        if (origen in modelosListos) return
        Tasks.await(
            traductor(origen).downloadModelIfNeeded(
                DownloadConditions.Builder().build()
            ),
            120, TimeUnit.SECONDS
        )
        modelosListos += origen
    }

    private fun traducirTexto(texto: String, origen: String): String {
        if (texto.isBlank()) return ""
        val clave = origen + "|" + texto
        cacheTextos[clave]?.let { return it }
        asegurarModelo(origen)
        val resultado = Tasks.await(
            traductor(origen).translate(texto), 30, TimeUnit.SECONDS
        ) ?: throw IllegalStateException("ML Kit devolvió vacío")
        if (cacheTextos.size > 2000) cacheTextos.clear()
        cacheTextos[clave] = resultado
        return resultado
    }

    /**
     * Traduce un ítem conservando original/fuente/enlace/fecha. Nunca
     * lanza: cualquier fallo vuelve como SIN_TRADUCIR con motivo.
     */
    fun traducir(item: NewsItem): NewsItem {
        val detectado = detectarIdioma(item.titulo + ". " + item.resumen)
        return when (decisionTraduccion(detectado, item.idioma)) {
            DecisionTraduccion.YA_ESPANOL -> item.copy(
                idiomaDetectado = if (detectado == "und") "es" else detectado,
                estadoTraduccion = "ESPANOL", motivoTraduccion = "",
                tituloTraducido = "", resumenTraducido = ""
            )
            DecisionTraduccion.SIN_TRADUCIR -> item.copy(
                idiomaDetectado = detectado,
                estadoTraduccion = "SIN_TRADUCIR",
                motivoTraduccion = "No se pudo detectar el idioma del titular."
            )
            DecisionTraduccion.TRADUCIR -> {
                val origen = idiomaOrigenTraduccion(detectado, item.idioma)
                try {
                    val titulo = traducirTexto(item.titulo, origen)
                    val resumen = traducirTexto(item.resumen, origen)
                    item.copy(
                        tituloTraducido = titulo,
                        resumenTraducido = resumen,
                        idiomaDetectado = origen,
                        estadoTraduccion = "TRADUCIDO",
                        motivoTraduccion = ""
                    )
                } catch (e: Exception) {
                    item.copy(
                        idiomaDetectado = origen,
                        estadoTraduccion = "SIN_TRADUCIR",
                        motivoTraduccion = motivoTraduccionLegible(e)
                    )
                }
            }
        }
    }

}

/** Motivo en español llano, sin jerga ni datos del usuario. */
fun motivoTraduccionLegible(e: Exception): String {
        val m = (e.message ?: e.javaClass.simpleName).take(140)
        return when {
            "network" in m.lowercase() || "connection" in m.lowercase() ||
                "timeout" in m.lowercase() || "timed out" in m.lowercase() ->
                "Sin conexión para descargar el modelo de traducción. " +
                    "Se muestra el original; reintenta con red."
            "model" in m.lowercase() ->
                "El modelo de traducción aún no está descargado en el " +
                    "teléfono. Se muestra el original; reintenta."
            else -> "La traducción automática falló ($m). " +
                "Se muestra el original; reintenta."
        }
}
