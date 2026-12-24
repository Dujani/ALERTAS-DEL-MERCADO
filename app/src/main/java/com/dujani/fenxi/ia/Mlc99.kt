// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ia

import ai.mlc.mlcllm.JSONFFIEngine
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Fase 99: motor MLC real dentro de la APK.
 *
 * La libreria compilada en la fase 97 (mlc-llm v0.20.0 + TVM
 * emparejados, Qwen3 0.6B q4f16_0, OpenCL Adreno para
 * Snapdragon 8 Elite SM8750 y generica Snapdragon 8) va en
 * jniLibs/arm64-v8a/libtvm4j_runtime_packed.so; CI la baja
 * del artefacto verificado y la mete en la APK (127 MB, no
 * cabe en git). El manifiesto publico mlc-motor.json vive en
 * la release mlc-motor del repositorio.
 *
 * Solo Qwen3 0.6B tiene libreria compilada: ese modelo infiere
 * de verdad con sus pesos descargados. Los demas modelos del
 * catalogo siguen PRÓXIMAMENTE rojo con motivo, porque cada
 * modelo lleva su libreria compilada. Nada se finge: si la
 * libreria no carga o faltan pesos, se declara el error real.
 */
object Mlc99 {
    const val MODELO_COMPILADO = "QWEN3 0.6B"
    const val MODEL_LIB = "qwen3_q4f16_0"
    const val LIBRERIA = "libtvm4j_runtime_packed.so"

    @Volatile private var motor: JSONFFIEngine? = null
    @Volatile private var cargada = false
    @Volatile private var errorCarga: String? = null
    private val candado = Any()
    @Volatile private var respuesta = StringBuilder()
    @Volatile private var fin: CountDownLatch? = null

    fun libreriaEnApk(ctx: Context): Boolean =
        File(ctx.applicationInfo.nativeLibraryDir, LIBRERIA).exists()

    /** Carga la libreria nativa; true solo si cargo de verdad. */
    fun cargar(): Boolean {
        if (cargada) return true
        synchronized(candado) {
            if (cargada) return true
            return try {
                System.loadLibrary("tvm4j_runtime_packed")
                cargada = true
                errorCarga = null
                true
            } catch (e: Throwable) {
                errorCarga = e.javaClass.simpleName + ": " +
                    (e.message ?: "").take(160)
                false
            }
        }
    }

    fun errorCarga(): String? = errorCarga

    private fun motor(): JSONFFIEngine {
        motor?.let { return it }
        synchronized(candado) {
            motor?.let { return it }
            val m = JSONFFIEngine()
            m.initBackgroundEngine { resultado ->
                if (resultado != null) {
                    runCatching {
                        val raiz = JSONObject(resultado)
                        val choices = raiz.optJSONArray("choices")
                        if (choices != null) {
                            for (i in 0 until choices.length()) {
                                val delta = choices.getJSONObject(i)
                                    .optJSONObject("delta")
                                val texto = delta?.optString("content")
                                if (!texto.isNullOrEmpty())
                                    respuesta.append(texto)
                            }
                        }
                        if (!raiz.isNull("usage")) fin?.countDown()
                    }
                }
            }
            Thread { runCatching { m.runBackgroundLoop() } }
                .apply { isDaemon = true; start() }
            Thread { runCatching { m.runBackgroundStreamBackLoop() } }
                .apply { isDaemon = true; start() }
            motor = m
            return m
        }
    }

    /**
     * Inferencia real MLC: recarga el modelo descargado y pide
     * una respuesta corta. Devuelve el texto generado o el
     * error real declarado, nunca una respuesta fingida.
     */
    fun inferir(ctx: Context, carpetaModelo: File,
                prompt: String = "Responde en una frase: " +
                    "¿qué es una criptomoneda?"): String {
        if (!libreriaEnApk(ctx))
            return "PRÓXIMAMENTE · LIBRERIA MLC NO INCLUIDA EN " +
                "ESTA APK TODAVIA"
        if (!cargar())
            return "ERROR CARGANDO LIBRERIA MLC: " +
                (errorCarga ?: "desconocido")
        return inferirCon(carpetaModelo, MODEL_LIB,
            "Qwen3-0.6B-q4f16_0-MLC", "QWEN3 0.6B", prompt)
    }

    /** Fase 100: libreria descargada junto al modelo. Se
     *  intenta cargar de verdad; si Android bloquea codigo
     *  nativo descargado, se declara el error real. */
    /** Fase 113: memoria libre real antes de inferir; un
     *  modelo grande sin memoria cierra la aplicacion por
     *  OOM nativo, asi que se declara en vez de cerrar. */
    fun memoriaSuficiente(disponibleBytes: Long,
                          vramGb: Double): Boolean =
        vramGb <= 0.0 ||
            disponibleBytes >= (vramGb * 1_000_000_000.0).toLong()

    fun inferirDescargado(carpetaModelo: File, modelLib: String,
                          nombre: String, libreria: File,
                          prompt: String = "Responde en una frase: " +
                              "¿qué es una criptomoneda?"): String {
        if (!libreria.exists() || libreria.length() == 0L)
            return "PRÓXIMAMENTE · LIBRERIA DE " + nombre +
                " AUN NO DESCARGADA CON EL MODELO"
        try {
            System.load(libreria.absolutePath)
        } catch (e: Throwable) {
            return "ERROR REAL CARGANDO LIBRERIA DESCARGADA DE " +
                nombre + ": " + e.javaClass.simpleName + ": " +
                (e.message ?: "").take(200)
        }
        return inferirCon(carpetaModelo, modelLib, nombre,
            nombre, prompt)
    }

    private fun inferirCon(carpetaModelo: File, modelLib: String,
                           modelId: String, nombre: String,
                           prompt: String): String {
        val config = File(carpetaModelo, "mlc-chat-config.json")
        if (!config.exists())
            return "SIN PESOS: DESCARGA " + nombre + " PRIMERO " +
                "(FALTA mlc-chat-config.json)"
        return try {
            val m = motor()
            val cfg = JSONObject()
                .put("model", carpetaModelo.absolutePath)
                .put("model_lib", "system://" + modelLib)
                .put("mode", "interactive")
            m.reload(cfg.toString())
            respuesta = StringBuilder()
            val latch = CountDownLatch(1)
            fin = latch
            val peticion = JSONObject()
                .put("messages", JSONArray().put(
                    JSONObject().put("role", "user")
                        .put("content", prompt)))
                .put("model", modelId)
                .put("stream", true)
                .put("stream_options",
                    JSONObject().put("include_usage", true))
                .put("max_tokens", 64)
                .put("temperature", 0.7)
            m.chatCompletion(peticion.toString(),
                UUID.randomUUID().toString())
            val completo = latch.await(180, TimeUnit.SECONDS)
            val texto = respuesta.toString().trim()
            when {
                texto.isNotBlank() ->
                    "MLC OPERATIVO · " + nombre + " EN TU CHIP · " +
                        "RESPUESTA REAL: " + texto.take(400)
                completo ->
                    "ERROR MLC: EL MOTOR TERMINO SIN TEXTO"
                else ->
                    "ERROR MLC: SIN RESPUESTA EN 180 S " +
                        "(primera carga en tu chip)"
            }
        } catch (e: Throwable) {
            "ERROR MLC REAL: " + e.javaClass.simpleName + ": " +
                (e.message ?: "").take(200)
        }
    }
}
