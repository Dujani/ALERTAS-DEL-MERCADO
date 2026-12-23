// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ia

import android.content.Context
import android.os.Build
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Fase 87: MLC LLM con deteccion prioritaria del chip y motor
 * actualizable para futuras versiones Snapdragon.
 *
 * Orden de seleccion, siempre: 1) libreria compilada para el
 * chip detectado en este telefono, 2) libreria generica Adreno
 * Snapdragon 8 en adelante, 3) PRÓXIMAMENTE honesto con el
 * motivo. Nunca se finge una respuesta.
 *
 * Motor actualizable: manifiesto publico en el repositorio
 * Dujani/FENXI (release mlc-motor). Si salen mas versiones
 * Snapdragon, se publica una libreria nueva por chip en el
 * manifiesto y la app la detecta aqui sin recompilar la app;
 * la descarga se verifica con SHA-256 antes de guardarla.
 * Android no permite cargar codigo nativo descargado en
 * caliente en apps modernas, asi que una libreria nueva se
 * activa con la siguiente actualizacion de la app que la
 * incluya; la app lo declara asi, sin fingir activacion.
 */
object Mlc87 {
    enum class Variante(val etiqueta: String) {
        ELITE("SNAPDRAGON 8 ELITE"),
        SNAPDRAGON8("SNAPDRAGON 8 / ADRENO GENERICA"),
        OTRO("OTRO CHIP")
    }

    data class Chip(
        val fabricante: String,
        val modelo: String,
        val hardware: String,
        val variante: Variante
    ) {
        val descripcion: String
            get() = listOf(fabricante, modelo, hardware)
                .filter { it.isNotBlank() }
                .joinToString(" · ").uppercase()
                .ifBlank { "CHIP NO IDENTIFICADO" }
    }

    /** Clasificacion pura, probada en Fase87Test. */
    fun clasificar(fabricante: String, modelo: String,
                   hardware: String): Variante {
        val t = "$fabricante $modelo $hardware".lowercase()
        val elite = listOf(
            "sm8750", "sm8850", "8 elite", "8elite", "sun",
            "pakala", "canoe"
        ).any { it in t }
        if (elite) return Variante.ELITE
        val snap8 = listOf(
            "sm8650", "sm8550", "sm8450", "sm8475", "sm8350",
            "snapdragon 8", "pineapple", "kalama", "taro",
            "cape", "lahaina", "qcom"
        ).any { it in t }
        return if (snap8) Variante.SNAPDRAGON8 else Variante.OTRO
    }

    fun detectarChip(): Chip {
        val fabricante = if (Build.VERSION.SDK_INT >= 31)
            Build.SOC_MANUFACTURER ?: "" else ""
        val modelo = if (Build.VERSION.SDK_INT >= 31)
            Build.SOC_MODEL ?: "" else ""
        val hardware = listOf(Build.HARDWARE ?: "", Build.BOARD ?: "")
            .filter { it.isNotBlank() }.joinToString("/")
        return Chip(fabricante, modelo, hardware,
            clasificar(fabricante, modelo, hardware))
    }

    /** Nombre de la libreria MLC que tocaria cargar primero. */
    fun libreriaPrioritaria(chip: Chip, modeloLib: String): List<String> =
        when (chip.variante) {
            Variante.ELITE -> listOf(
                "libmlc_${modeloLib}_elite.so",
                "libmlc_${modeloLib}_adreno.so",
                "libtvm4j_runtime_packed.so")
            Variante.SNAPDRAGON8 -> listOf(
                "libmlc_${modeloLib}_adreno.so",
                "libtvm4j_runtime_packed.so")
            Variante.OTRO -> listOf("libtvm4j_runtime_packed.so")
        }

    fun libreriaInstalada(ctx: Context, chip: Chip,
                          modeloLib: String): String? {
        val dir = File(ctx.applicationInfo.nativeLibraryDir)
        return libreriaPrioritaria(chip, modeloLib)
            .firstOrNull { File(dir, it).exists() }
    }

    const val URL_MANIFIESTO =
        "https://github.com/Dujani/FENXI/releases/download/" +
            "mlc-motor/mlc-motor.json"

    data class MotorRemoto(
        val version: String,
        val chip: String,
        val url: String,
        val sha256: String
    )

    fun parseManifiesto(json: String): List<MotorRemoto> {
        val arr = JSONObject(json).optJSONArray("motores")
            ?: return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val version = o.optString("version")
            val chip = o.optString("chip")
            val url = o.optString("url")
            val sha = o.optString("sha256")
            if (version.isBlank() || chip.isBlank() ||
                !url.startsWith("https://") || sha.length != 64)
                null
            else MotorRemoto(version, chip, url, sha.lowercase())
        }
    }

    /** Elige del manifiesto la libreria del chip detectado
     *  primero; si no hay, la generica Adreno. */
    fun elegirMotor(motores: List<MotorRemoto>,
                    chip: Chip): MotorRemoto? {
        val claves = when (chip.variante) {
            Variante.ELITE -> listOf("elite", "adreno", "generica")
            Variante.SNAPDRAGON8 -> listOf("adreno", "generica")
            Variante.OTRO -> listOf("generica")
        }
        for (clave in claves) {
            motores.firstOrNull { clave in it.chip.lowercase() }
                ?.let { return it }
        }
        return null
    }

    /** Comprueba si hay motor nuevo para este chip. Real:
     *  descarga el manifiesto; sin manifiesto publicado se
     *  declara, sin inventar version. */
    fun comprobarActualizacion(ctx: Context): String {
        val chip = detectarChip()
        val conn = URL(URL_MANIFIESTO).openConnection()
            as HttpURLConnection
        conn.instanceFollowRedirects = true
        conn.connectTimeout = 15000; conn.readTimeout = 20000
        if (conn.responseCode !in 200..299)
            return "MOTOR MLC ACTUALIZABLE · CHIP " +
                chip.descripcion + " · VARIANTE " +
                chip.variante.etiqueta + " · SIN MANIFIESTO " +
                "PUBLICADO TODAVIA (HTTP " + conn.responseCode +
                "): CUANDO SALGA UNA LIBRERIA PARA TU CHIP SE " +
                "PUBLICARA EN EL REPOSITORIO Y ESTA COMPROBACION " +
                "LA DETECTARA."
        val texto = conn.inputStream.bufferedReader().readText()
        val motores = parseManifiesto(texto)
        val librerias = parseLibrerias(texto)
        val elegido = elegirMotor(motores, chip)
        val nombres = librerias.joinToString(", ") {
            it.slug.uppercase() }
        return "MOTOR MLC COMPROBADO DE VERDAD · CHIP " +
            chip.descripcion + " · VARIANTE " +
            chip.variante.etiqueta + " · MANIFIESTO LEIDO: " +
            motores.size + " MOTOR(ES)" +
            (if (elegido != null) " · VERSION " + elegido.version
                else " · SIN MOTOR PARA TU CHIP TODAVIA") +
            " · " + librerias.size +
            " LIBRERIA(S) DE MODELO DESCARGABLES" +
            (if (nombres.isNotBlank()) ": " + nombres else
                " TODAVIA NINGUNA PUBLICADA") +
            ". SE DESCARGAN CON CADA MODELO, FUERA DE LA APK."
    }

    // Fase 100: librerias por modelo en el manifiesto.
    data class LibreriaModelo(
        val modelo: String, val slug: String,
        val modelLib: String, val chip: String,
        val url: String, val sha256: String, val bytes: Long
    )

    fun parseLibrerias(json: String): List<LibreriaModelo> {
        val arr = JSONObject(json).optJSONArray("modelos")
            ?: return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val url = o.optString("url")
            val sha = o.optString("sha256")
            val slug = o.optString("slug")
            if (slug.isBlank() || !url.startsWith("https://") ||
                sha.length != 64) null
            else LibreriaModelo(o.optString("modelo"), slug,
                o.optString("model_lib"), o.optString("chip"),
                url, sha.lowercase(), o.optLong("bytes"))
        }
    }

    fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }
}
