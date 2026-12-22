// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ia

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
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import android.content.Context
import android.os.Build
import android.os.StatFs
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Locale

/**
 * Fase 71: Administrador universal de repositorios externos de IA,
 * exclusivamente dentro de Ajustes -> Administrador de IA Local ->
 * Repositorios externos de IA (PanelIaLocal58). No hay otro
 * administrador ni duplicados: este objeto es el motor central
 * (AdministradorUniversalIa) y la pantalla existente lo consume.
 * Alertas del Mercado solo consume modelos mediante
 * MarketAlertsAIProvider; no tiene instalador propio.
 *
 * Honestidad de runtimes: la APK no integra todavia binarios
 * nativos de llama.cpp, ExecuTorch, MLC LLM ni ONNX Runtime, asi
 * que esos adaptadores quedan PRÓXIMAMENTE en rojo con el motivo
 * y nunca se marca ejecutable un modelo local sin prueba real de
 * inferencia. Lo que si funciona de verdad: deteccion universal
 * (GitHub, Hugging Face, Ollama, OpenAI-compatible, FreeLLMAPI),
 * instalacion de archivos de modelo dentro de la app en
 * files/universal_ai con reanudacion, SHA-256, cancelacion y
 * manifiestos, e inferencia real contra servidores compatibles
 * (FreeLLMAPI de este telefono, Ollama u OpenAI-compatible).
 */
object AdministradorUniversalIa {

    enum class Tecnologia71(val etiqueta: String) {
        FREELLMAPI("FreeLLMAPI"),
        OPENAI_COMPATIBLE("OpenAI-compatible API"),
        OLLAMA("Ollama"),
        LLAMA_CPP("llama.cpp"),
        HUGGING_FACE("Hugging Face"),
        EXECUTORCH("ExecuTorch"),
        MLC_LLM("MLC LLM"),
        ONNX_RUNTIME("ONNX Runtime"),
        GITHUB_CODIGO("Codigo fuente GitHub"),
        DESCONOCIDA("Desconocida")
    }

    /** Estados reales de la especificacion; derivan de operaciones
     *  reales, nunca se simulan. */
    enum class Estado71(val etiqueta: String) {
        SIN_INSTALAR("SIN INSTALAR"),
        REPOSITORIO_AGREGADO("REPOSITORIO AGREGADO"),
        VERIFICANDO("VERIFICANDO"),
        COMPATIBLE("COMPATIBLE"),
        COMPATIBILIDAD_PARCIAL("COMPATIBILIDAD PARCIAL"),
        NO_COMPATIBLE("NO COMPATIBLE"),
        DESCARGANDO("DESCARGANDO"),
        INSTALANDO_RUNTIME("INSTALANDO RUNTIME"),
        DESCARGANDO_MODELO("DESCARGANDO MODELO"),
        INSTALANDO_MODELO("INSTALANDO MODELO"),
        MODELO_INSTALADO("MODELO INSTALADO"),
        CARGANDO("CARGANDO"),
        EN_EJECUCION("EN EJECUCION"),
        EN_PAUSA("EN PAUSA"),
        DETENIDO("DETENIDO"),
        ERROR("ERROR"),
        PROXIMAMENTE("PRÓXIMAMENTE")
    }

    data class Adaptador71(
        val tecnologia: Tecnologia71,
        val runtimeEnApk: Boolean,
        val formatos: List<String>,
        val capacidades: List<String>,
        val motivoProximamente: String
    )

    /** Registro de adaptadores con capacidades reales. Agregar una
     *  tecnologia nueva es agregar una entrada aqui, sin reconstruir
     *  el administrador. */
    val adaptadores: List<Adaptador71> = listOf(
        Adaptador71(Tecnologia71.FREELLMAPI, true, listOf("API"),
            listOf("DETECTAR", "MODELOS", "INFERENCIA"),
            ""),
        Adaptador71(Tecnologia71.OPENAI_COMPATIBLE, true, listOf("API"),
            listOf("DETECTAR", "MODELOS", "INFERENCIA"),
            ""),
        Adaptador71(Tecnologia71.OLLAMA, true, listOf("API"),
            listOf("DETECTAR", "MODELOS", "INFERENCIA"),
            ""),
        Adaptador71(Tecnologia71.HUGGING_FACE, true,
            listOf("GGUF", "ONNX", "PTE", "SAFETENSORS"),
            listOf("DETECTAR", "DESCARGAR MODELO", "INSTALAR MODELO"),
            ""),
        // Fase 82: runtimes nativos reales integrados en la APK.
        Adaptador71(Tecnologia71.LLAMA_CPP, true, listOf("GGUF"),
            listOf("DETECTAR", "DESCARGAR MODELO", "INFERENCIA"),
            ""),
        Adaptador71(Tecnologia71.EXECUTORCH, true, listOf("PTE"),
            listOf("DETECTAR", "DESCARGAR MODELO", "INFERENCIA"),
            ""),
        Adaptador71(Tecnologia71.MLC_LLM, false, listOf("MLC"),
            listOf("DETECTAR"),
            "MLC LLM NO PUBLICA RUNTIME ANDROID LISTO: SE COMPILA " +
            "POR MODELO CON TVM/NDK/RUST Y CADA MODELO LLEVA SU " +
            "LIBRERIA COMPILADA PARA EL CHIP; SIN ESO NO SE FINGE. " +
            "EL MISMO MODELO EN GGUF SI CORRE AQUI CON LLAMA.CPP"),
        Adaptador71(Tecnologia71.ONNX_RUNTIME, true, listOf("ONNX"),
            listOf("DETECTAR", "DESCARGAR MODELO", "INFERENCIA"),
            "")
    )

    fun adaptadorDe(t: Tecnologia71): Adaptador71? =
        adaptadores.firstOrNull { it.tecnologia == t }

    data class Deteccion71(
        val proveedor: String,
        val tecnologia: Tecnologia71,
        val nombre: String,
        val tipoRecurso: String,
        val formatos: List<String>,
        val runtimeNecesario: String,
        val licencia: String,
        val instalableEnApp: Boolean,
        val motivo: String
    )

    /** Detector universal por URL (sin red): clasifica proveedor,
     *  tecnologia, tipo de recurso y runtime necesario. No clasifica
     *  cualquier repositorio como motor ejecutable. */
    fun detectar71(entrada: String): Deteccion71? {
        val texto = entrada.trim().trimEnd('/')
        if (texto.isBlank()) return null
        val conEsquema = if (texto.contains("://")) texto else "https://$texto"
        val url = runCatching { URL(conEsquema) }.getOrNull() ?: return null
        val host = url.host.lowercase(Locale.US)
        if (host.isBlank() || !host.contains(".")) return null
        val bajo = texto.lowercase(Locale.US)
        val ruta = url.path.lowercase(Locale.US)
        return when {
            InstalacionFreellmapiCore.esFreeLlmApi62(texto) ||
                "freellmapi" in bajo ||
                (host == "127.0.0.1" && url.port in listOf(3001, 3002)) ->
                Deteccion71(
                "FreeLLMAPI", Tecnologia71.FREELLMAPI,
                "FreeLLMAPI (motor integrado)", "SERVIDOR DE IA",
                listOf("API"), "MOTOR INTEGRADO PUERTO 3002",
                "MIT (verificar en el repositorio)", true,
                "MOTOR INTEGRADO EN ESTA APLICACION: INICIAR LO " +
                "ENCIENDE AQUI MISMO, SIN ABRIR FREELLMAPI")
            host == "huggingface.co" || host.endsWith(".huggingface.co") ->
                Deteccion71("Hugging Face", Tecnologia71.HUGGING_FACE,
                    ruta.trim('/').ifBlank { host },
                    "REPOSITORIO DE MODELOS",
                    listOf("GGUF", "ONNX", "PTE", "SAFETENSORS"),
                    "SEGUN FORMATO: GGUF=LLAMA.CPP, ONNX=ONNX RUNTIME, " +
                    "PTE=EXECUTORCH",
                    "SEGUN FICHA DEL MODELO", true,
                    "LOS ARCHIVOS DE MODELO SE INSTALAN DENTRO DE LA " +
                    "APP; LA EJECUCION LOCAL DEPENDE DEL RUNTIME")
            host == "github.com" -> {
                val repo = ruta.trim('/')
                val tec = when {
                    "llama.cpp" in bajo || "llamacpp" in bajo ->
                        Tecnologia71.LLAMA_CPP
                    "executorch" in bajo -> Tecnologia71.EXECUTORCH
                    "mlc-llm" in bajo || "mlc_llm" in bajo ->
                        Tecnologia71.MLC_LLM
                    "onnxruntime" in bajo || "onnx-runtime" in bajo ->
                        Tecnologia71.ONNX_RUNTIME
                    "ollama" in bajo -> Tecnologia71.OLLAMA
                    else -> Tecnologia71.GITHUB_CODIGO
                }
                Deteccion71("GitHub", tec, repo.ifBlank { host },
                    "PROYECTO DE CODIGO FUENTE", emptyList(),
                    if (tec == Tecnologia71.GITHUB_CODIGO)
                        "POR DETERMINAR TRAS ANALIZAR EL REPOSITORIO"
                    else tec.etiqueta.uppercase(),
                    "SEGUN REPOSITORIO", false,
                    "ES CODIGO FUENTE, NO UN MOTOR INSTALADO: NO SE " +
                    "EJECUTAN SCRIPTS NI BINARIOS REMOTOS; SE ANALIZA " +
                    "Y SE DECLARA QUE RUNTIME NECESITA")
            }
            url.port == 11434 || "ollama" in bajo -> Deteccion71(
                "Ollama", Tecnologia71.OLLAMA, host, "SERVIDOR DE IA",
                listOf("API"), "SERVIDOR OLLAMA", "MIT", true,
                "SE CONSULTA /API/TAGS Y SE INFIERE POR /API/GENERATE")
            ruta.endsWith("/v1") || "/v1/" in ruta ||
                host.startsWith("api.") -> Deteccion71(
                "OpenAI-compatible", Tecnologia71.OPENAI_COMPATIBLE,
                host, "API DE INFERENCIA", listOf("API"),
                "SERVIDOR COMPATIBLE CON OPENAI", "SEGUN PROVEEDOR",
                true, "SE CONSULTA /V1/MODELS Y SE INFIERE POR " +
                "/V1/CHAT/COMPLETIONS")
            ruta.endsWith(".gguf") -> Deteccion71(
                "Archivo de modelo", Tecnologia71.LLAMA_CPP,
                ruta.substringAfterLast("/"), "MODELO GGUF",
                listOf("GGUF"), "LLAMA.CPP", "SEGUN ORIGEN", true,
                "SE DESCARGA SOLO, SE INSTALA DENTRO DE LA APP Y " +
                "LLAMA.CPP LO EJECUTA EN EL TELEFONO")
            ruta.endsWith(".onnx") -> Deteccion71(
                "Archivo de modelo", Tecnologia71.ONNX_RUNTIME,
                ruta.substringAfterLast("/"), "MODELO ONNX",
                listOf("ONNX"), "ONNX RUNTIME", "SEGUN ORIGEN", true,
                "SE DESCARGA SOLO, SE INSTALA DENTRO DE LA APP Y " +
                "ONNX RUNTIME LO EJECUTA EN EL TELEFONO")
            ruta.endsWith(".pte") -> Deteccion71(
                "Archivo de modelo", Tecnologia71.EXECUTORCH,
                ruta.substringAfterLast("/"), "MODELO EXECUTORCH",
                listOf("PTE"), "EXECUTORCH", "SEGUN ORIGEN", true,
                "SE DESCARGA SOLO, SE INSTALA DENTRO DE LA APP Y " +
                "EXECUTORCH LO EJECUTA EN EL TELEFONO")
            else -> Deteccion71(host, Tecnologia71.DESCONOCIDA, host,
                "RECURSO POR IDENTIFICAR", emptyList(),
                "POR DETERMINAR", "NO DECLARADA", false,
                "NO SE CLASIFICA COMO MOTOR EJECUTABLE SIN ANALIZARLO: " +
                "VERIFICAR PROBARA OLLAMA Y OPENAI-COMPATIBLE DE VERDAD")
        }
    }

    // ---- Almacenamiento interno files/universal_ai ----
    fun carpetaUniversal(ctx: Context): File =
        File(ctx.filesDir, "universal_ai").apply {
            listOf("runtimes", "repositories", "models",
                "configurations", "downloads", "cache", "logs",
                "manifests").forEach { File(this, it).mkdirs() }
        }

    /** Nombre seguro contra path traversal. */
    fun nombreSeguro71(nombre: String): String =
        nombre.substringAfterLast("/").substringAfterLast("\\")
            .replace(Regex("[^A-Za-z0-9._-]+"), "_")
            .trim('.', '_').ifBlank { "archivo" }

    fun guardarManifiesto71(ctx: Context, repoId: String,
                            datos: JSONObject) {
        val destino = File(File(carpetaUniversal(ctx), "manifests"),
            nombreSeguro71(repoId) + ".json")
        destino.writeText(datos.put("actualizadoMs",
            System.currentTimeMillis()).toString())
    }

    fun manifiesto71(ctx: Context, repoId: String): JSONObject? =
        runCatching {
            val f = File(File(carpetaUniversal(ctx), "manifests"),
                nombreSeguro71(repoId) + ".json")
            if (f.exists()) JSONObject(f.readText()) else null
        }.getOrNull()

    fun borrarManifiesto71(ctx: Context, repoId: String) {
        File(File(carpetaUniversal(ctx), "manifests"),
            nombreSeguro71(repoId) + ".json").delete()
    }

    fun modelosInstalados71(ctx: Context): List<File> =
        File(carpetaUniversal(ctx), "models").listFiles()
            ?.filter { it.isFile && !it.name.endsWith(".parcial") }
            ?.sortedBy { it.name } ?: emptyList()

    fun espacioLibreBytes(ctx: Context): Long = runCatching {
        StatFs(ctx.filesDir.absolutePath).availableBytes
    }.getOrDefault(0L)

    data class Compatibilidad71(val estado: Estado71,
                                val detalle: String)

    /** Compatibilidad real del dispositivo: ARM64, RAM libre y
     *  espacio. GPU/NPU no se asumen disponibles para ningun
     *  runtime; CPU es la alternativa declarada. */
    fun compatibilidad71(ctx: Context, formato: String,
                         tamanoBytes: Long): Compatibilidad71 {
        val arm64 = Build.SUPPORTED_ABIS.any { it.contains("arm64") }
        if (!arm64) return Compatibilidad71(Estado71.NO_COMPATIBLE,
            "ESTE DISPOSITIVO NO ES ARM64 (${Build.SUPPORTED_ABIS.joinToString()})")
        val libre = espacioLibreBytes(ctx)
        if (tamanoBytes > 0 && tamanoBytes > libre)
            return Compatibilidad71(Estado71.NO_COMPATIBLE,
                "SIN ESPACIO: EL ARCHIVO PESA ${tamanoBytes / 1_000_000} MB " +
                "Y QUEDAN ${libre / 1_000_000} MB LIBRES")
        val (ramLibre, ramTotal) = AdministradoresIa.memoriaGb(ctx)
        val adaptador = adaptadores.firstOrNull {
            formato.uppercase() in it.formatos }
        return when {
            adaptador == null -> Compatibilidad71(
                Estado71.COMPATIBILIDAD_PARCIAL,
                "FORMATO $formato SIN ADAPTADOR REGISTRADO; ARM64 SI, " +
                "RAM LIBRE %.1f DE %.1f GB".format(ramLibre, ramTotal))
            !adaptador.runtimeEnApk -> Compatibilidad71(
                Estado71.COMPATIBILIDAD_PARCIAL,
                "SE INSTALA DENTRO DE LA APP, PERO ${adaptador.tecnologia.etiqueta.uppercase()} " +
                "QUEDA PRÓXIMAMENTE: ${adaptador.motivoProximamente}")
            else -> Compatibilidad71(Estado71.COMPATIBLE,
                "ARM64, RAM LIBRE %.1f DE %.1f GB, ESPACIO %d MB LIBRES"
                    .format(ramLibre, ramTotal, libre / 1_000_000))
        }
    }

    fun diagnostico71(ctx: Context): String {
        val (ramLibre, ramTotal) = AdministradoresIa.memoriaGb(ctx)
        return "ANDROID ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) · " +
            "${Build.SUPPORTED_ABIS.joinToString()} · RAM LIBRE " +
            "%.1f/%.1f GB · ESPACIO %d MB · MODELOS INSTALADOS %d"
                .format(ramLibre, ramTotal,
                    espacioLibreBytes(ctx) / 1_000_000,
                    modelosInstalados71(ctx).size)
    }

    /** Analisis remoto real segun tecnologia: GitHub API, Hugging
     *  Face API, Ollama /api/tags o OpenAI /v1/models. Devuelve el
     *  texto honesto para la pantalla y guarda el manifiesto. */
    fun analizarRemoto71(ctx: Context,
                         repo: AdministradoresIa.Repositorio58): String {
        val det = detectar71(repo.urlBase)
            ?: return "URL NO RECONOCIDA POR EL DETECTOR UNIVERSAL"
        val clave = BovedaProveedores.leer(ctx, repo.id).orEmpty()
        val auth = if (clave.isBlank()) emptyMap()
            else mapOf("Authorization" to "Bearer $clave")
        val manifiesto = JSONObject()
            .put("repoId", repo.id).put("nombre", repo.nombre)
            .put("url", repo.urlBase)
            .put("proveedor", det.proveedor)
            .put("tecnologia", det.tecnologia.name)
            .put("tipoRecurso", det.tipoRecurso)
            .put("runtimeNecesario", det.runtimeNecesario)
        val texto = try {
            when (det.tecnologia) {
                Tecnologia71.GITHUB_CODIGO, Tecnologia71.LLAMA_CPP,
                Tecnologia71.EXECUTORCH, Tecnologia71.MLC_LLM,
                Tecnologia71.ONNX_RUNTIME -> {
                    val ruta = URL(repo.urlBase).path.trim('/')
                    if (URL(repo.urlBase).host == "github.com" &&
                        ruta.contains("/")) {
                        val r = AdministradoresIa.http58(
                            "https://api.github.com/repos/$ruta")
                        if (r.codigo in 200..299) {
                            val o = JSONObject(r.cuerpo)
                            val licencia = o.optJSONObject("license")
                                ?.optString("spdx_id") ?: "NO DECLARADA"
                            manifiesto.put("licencia", licencia)
                                .put("lenguaje", o.optString("language"))
                                .put("estado", Estado71.COMPATIBILIDAD_PARCIAL.name)
                            "GITHUB ANALIZADO: ${o.optString("full_name")} · " +
                            "LENGUAJE ${o.optString("language").ifBlank { "N/D" }} · " +
                            "LICENCIA $licencia · ${det.motivo}"
                        } else "GITHUB RESPONDIO HTTP ${r.codigo}; " +
                            det.motivo
                    } else det.motivo
                }
                Tecnologia71.HUGGING_FACE -> {
                    val id = URL(repo.urlBase).path.trim('/')
                    val r = AdministradoresIa.http58(
                        "https://huggingface.co/api/models/" +
                        id.split("/").joinToString("/") {
                            URLEncoder.encode(it, "UTF-8") } +
                        "?expand[]=siblings&expand[]=cardData&expand[]=downloads")
                    if (r.codigo in 200..299) {
                        val o = JSONObject(r.cuerpo)
                        val hermanos = o.optJSONArray("siblings")
                        val formatos = mutableSetOf<String>()
                        if (hermanos != null) for (i in 0 until hermanos.length()) {
                            val n = hermanos.optJSONObject(i)
                                ?.optString("rfilename").orEmpty()
                            listOf("gguf", "onnx", "pte", "safetensors")
                                .firstOrNull { n.endsWith(".$it", true) }
                                ?.let { formatos += it.uppercase() }
                        }
                        val licencia = o.optJSONObject("cardData")
                            ?.optString("license") ?: "NO DECLARADA"
                        manifiesto.put("licencia", licencia)
                            .put("formatos", JSONArray(formatos.toList()))
                            .put("estado", Estado71.COMPATIBLE.name)
                        "HUGGING FACE ANALIZADO: $id · FORMATOS " +
                        (formatos.joinToString().ifBlank { "SIN MODELO DESCARGABLE" }) +
                        " · LICENCIA $licencia · ${det.motivo}"
                    } else "HUGGING FACE RESPONDIO HTTP ${r.codigo}"
                }
                Tecnologia71.OLLAMA -> {
                    val r = AdministradoresIa.http58(repo.urlBase + "/api/tags",
                        cabeceras = auth)
                    if (r.codigo in 200..299) {
                        val modelos = JSONObject(r.cuerpo)
                            .optJSONArray("models")?.length() ?: 0
                        manifiesto.put("modelos", modelos)
                            .put("estado", Estado71.COMPATIBLE.name)
                        "OLLAMA REAL: $modelos MODELOS EN /API/TAGS"
                    } else "OLLAMA RESPONDIO HTTP ${r.codigo} EN /API/TAGS"
                }
                else -> {
                    // FreeLLMAPI / OpenAI-compatible / desconocida:
                    // la verificacion real existente trae los modelos.
                    val resultado = AdministradoresIa.actualizarModelosRepo(ctx, repo)
                    manifiesto.put("modelos",
                        AdministradoresIa.catalogo(ctx, repo.id).size)
                        .put("estado", AdministradoresIa.estado(ctx, repo.id))
                    resultado
                }
            }
        } catch (e: Exception) {
            manifiesto.put("estado", Estado71.ERROR.name)
            "ANALISIS SIN ALCANCE (${e.javaClass.simpleName}): ${det.motivo}"
        }
        guardarManifiesto71(ctx, repo.id, manifiesto)
        return texto
    }

    /** Instalador interno de archivos de modelo: descarga
     *  reanudable Range a files/universal_ai/downloads, verifica
     *  SHA-256 si hay hash fiable, comprueba espacio, cancela de
     *  verdad y mueve a models solo al completar. Nunca ejecuta
     *  el archivo descargado. */
    fun instalarArchivoModelo71(ctx: Context, url: String,
                                nombre: String,
                                shaEsperado: String = "",
                                control: ControlDescarga58 =
                                    ControlDescarga58(),
                                alProgreso: (Int) -> Unit = {}): String {
        val seguro = nombreSeguro71(nombre)
        val formato = seguro.substringAfterLast(".", "").uppercase()
        val compat = compatibilidad71(ctx, formato, 0)
        if (compat.estado == Estado71.NO_COMPATIBLE)
            return "NO COMPATIBLE: ${compat.detalle}"
        val carpetaDescargas = File(carpetaUniversal(ctx), "downloads")
        val parcial = File(carpetaDescargas, "$seguro.parcial")
        val destino = File(File(carpetaUniversal(ctx), "models"), seguro)
        var con: HttpURLConnection? = null
        return try {
            val ya = if (parcial.exists()) parcial.length() else 0L
            con = URL(url).openConnection() as HttpURLConnection
            control.conexion = con
            con.connectTimeout = 15000; con.readTimeout = 60000
            con.instanceFollowRedirects = true
            con.setRequestProperty("User-Agent", "FENXI")
            con.setRequestProperty("Accept-Encoding", "identity")
            if (ya > 0) con.setRequestProperty("Range", "bytes=$ya-")
            val codigo = con.responseCode
            if (control.cancelada) return "INSTALACION CANCELADA; " +
                "EL PARCIAL SE REANUDA AL REINTENTAR"
            if (codigo !in 200..299)
                return "ERROR HTTP $codigo AL DESCARGAR EL MODELO"
            val reanuda = codigo == 206 && ya > 0
            val total = (if (reanuda) ya else 0L) +
                con.contentLengthLong.coerceAtLeast(0L)
            if (total > 0 && total > espacioLibreBytes(ctx))
                return "SIN ESPACIO PARA INSTALAR: PESA " +
                    "${total / 1_000_000} MB Y QUEDAN " +
                    "${espacioLibreBytes(ctx) / 1_000_000} MB"
            var hecho = if (reanuda) ya else 0L
            val digest = if (reanuda) null
                else MessageDigest.getInstance("SHA-256")
            con.inputStream.use { entrada ->
                java.io.BufferedOutputStream(
                    java.io.FileOutputStream(parcial, reanuda),
                    1024 * 1024).use { salida ->
                    val buf = ByteArray(1024 * 1024)
                    while (true) {
                        if (control.cancelada) break
                        val n = entrada.read(buf)
                        if (n <= 0) break
                        salida.write(buf, 0, n)
                        digest?.update(buf, 0, n)
                        hecho += n
                        if (total > 0) alProgreso(
                            ((hecho * 100) / total).toInt().coerceIn(0, 100))
                    }
                }
            }
            if (control.cancelada) return "INSTALACION CANCELADA; " +
                "EL PARCIAL SE REANUDA AL REINTENTAR"
            if (total > 0 && hecho < total)
                return "DESCARGA INCOMPLETA: REINTENTA Y SE REANUDA"
            val sha = digest?.digest()
                ?.joinToString("") { "%02x".format(it) }
                ?: AdministradoresIa.sha256(parcial)
            if (shaEsperado.isNotBlank() &&
                !sha.equals(shaEsperado, true)) {
                parcial.delete()
                return "INTEGRIDAD RECHAZADA: SHA-256 NO COINCIDE; " +
                    "ARCHIVO ELIMINADO, NO INSTALADO"
            }
            if (destino.exists()) destino.delete()
            if (!parcial.renameTo(destino))
                return "NO SE PUDO INSTALAR EL MODELO EN LA APP"
            guardarManifiesto71(ctx, "modelo-$seguro", JSONObject()
                .put("archivo", seguro).put("formato", formato)
                .put("sha256", sha).put("bytes", destino.length())
                .put("estado", Estado71.MODELO_INSTALADO.name))
            "MODELO INSTALADO DENTRO DE LA APP · SHA-256 " +
                sha.take(16) + "… · " + compat.detalle
        } catch (e: Exception) {
            if (control.cancelada) "INSTALACION CANCELADA; " +
                "EL PARCIAL SE REANUDA AL REINTENTAR"
            else "INSTALACION INTERRUMPIDA (${e.javaClass.simpleName}): " +
                "REINTENTA Y SE REANUDA"
        } finally {
            runCatching { con?.disconnect() }
            control.conexion = null
        }
    }

    /** Controlador de runtime honesto: servidor compatible se
     *  verifica de verdad; runtime local sin binario en la APK no
     *  simula pausa ni ejecucion. */
    fun controlarRuntime71(ctx: Context, repo: AdministradoresIa.Repositorio58,
                           accion: String): String {
        val det = detectar71(repo.urlBase)
        val adaptador = det?.let { adaptadorDe(it.tecnologia) }
        if (adaptador != null && !adaptador.runtimeEnApk &&
            det.tecnologia != Tecnologia71.HUGGING_FACE) {
            AdministradoresIa.fijarEstado(ctx, repo.id,
                AdministradoresIa.Estado58.PROXIMAMENTE)
            return "PRÓXIMAMENTE · ${adaptador.motivoProximamente}"
        }
        // Fase 78: FreeLLMAPI se enciende dentro de esta app
        // (motor interno puerto 3002), sin abrir FreeLLMAPI.
        val esFree78 = repo.tipo == "FREELLMAPI" ||
            repo.urlBase.contains("3001") ||
            repo.nombre.contains("freellmapi", true)
        if (esFree78 && accion in listOf("INICIAR", "REANUDAR")) {
            if (!MotorInterno.asegurar78(ctx)) {
                AdministradoresIa.fijarEstado(ctx, repo.id,
                    AdministradoresIa.Estado58.ERROR)
                return "ERROR · MOTOR INTERNO NO RESPONDIO: " +
                    MotorInterno.ultimoError78
            }
            val interno = repo.copy(urlBase = MotorInterno.BASE78)
            AdministradoresIa.guardarRepositorio(ctx, interno)
            return "MOTOR INTERNO ENCENDIDO DENTRO DE LA APP · " +
                AdministradoresIa.activarRepo62(ctx, interno)
        }
        if (esFree78 && accion == "PAUSAR") {
            MotorInterno.detener78(ctx)
            AdministradoresIa.fijarEstado(ctx, repo.id,
                AdministradoresIa.Estado58.PAUSADO)
            return "PAUSADO: MOTOR INTEGRADO DETENIDO; " +
                "REANUDAR LO VUELVE A ENCENDER"
        }
        if (esFree78 && accion == "DETENER") {
            MotorInterno.detener78(ctx)
            AdministradoresIa.fijarEstado(ctx, repo.id,
                AdministradoresIa.Estado58.DETENIDO)
            return "DETENIDO: MOTOR INTERNO APAGADO"
        }
        return when (accion) {
            // Fase 82: iniciar = autenticar, conectar y descargar
            // lo necesario automaticamente, sin desconexion.
            "INICIAR", "REANUDAR" ->
                Conexion82.conectarAutomatico82(ctx, repo)
            "PAUSAR" -> {
                AdministradoresIa.fijarEstado(ctx, repo.id,
                    AdministradoresIa.Estado58.PAUSADO)
                "PAUSADO EN ESTA APP: NO SE ENVIAN SOLICITUDES; EL " +
                "SERVIDOR EXTERNO NO SE SUSPENDE DESDE AQUI"
            }
            "DETENER" -> {
                AdministradoresIa.fijarEstado(ctx, repo.id,
                    AdministradoresIa.Estado58.DETENIDO)
                "DETENIDO EN ESTA APP: SIN SOLICITUDES HASTA INICIAR"
            }
            else -> "ACCION NO RECONOCIDA"
        }
    }
}

/**
 * Interfaz central que consume Alertas del Mercado. Solo consulta
 * modelos ya registrados/instalados y pide inferencia al motor
 * principal configurado; no instala nada ni duplica el
 * administrador. Sin modelo disponible devuelve el motivo, sin
 * inventar datos financieros.
 */
object MarketAlertsAIProvider {

    fun modelosDisponibles(ctx: Context): List<String> =
        AdministradoresIa.repositorios(ctx).flatMap { repo ->
            AdministradoresIa.catalogo(ctx, repo.id).map { "${repo.id}|${it.id}" }
        } + AdministradorUniversalIa.modelosInstalados71(ctx)
            .map { "local|${it.name}" }

    fun principal(ctx: Context): String = AdministradoresIa.principal(ctx)
    fun alternativo(ctx: Context): String = AdministradoresIa.respaldo(ctx)

    /** Inferencia real cancelable contra el repositorio principal
     *  (FreeLLMAPI, Ollama u OpenAI-compatible). Un modelo local
     *  instalado sin runtime en la APK devuelve PRÓXIMAMENTE con
     *  el motivo, nunca una respuesta fingida. */
    fun inferir(ctx: Context, mercado: String, prompt: String,
                control: ControlDescarga58 = ControlDescarga58()): String {
        val elegido = principal(ctx).ifBlank { alternativo(ctx) }
        if (elegido.isBlank())
            return "SIN MODELO PRINCIPAL: ELIGE UNO EN AJUSTES -> " +
                "ADMINISTRADOR DE IA LOCAL -> REPOSITORIOS EXTERNOS"
        val repoId = elegido.substringBefore("|")
        val modelo = elegido.substringAfter("|", "")
        if (repoId == "local") {
            // Fase 82: inferencia local real con el runtime
            // integrado segun formato (llama.cpp/ONNX/ExecuTorch).
            val archivo = AdministradorUniversalIa.modelosInstalados71(ctx)
                .firstOrNull { it.name == modelo }
                ?: AdministradoresIa.descargados(ctx)
                    .firstOrNull { it.name == modelo }
                ?: return "MODELO LOCAL YA NO ESTA INSTALADO: $modelo"
            return Motores82.probarLocal82(ctx, archivo,
                "Mercado: $mercado. $prompt " +
                "No inventes datos; declara limitaciones.") +
                "\n[" + modelo + " · LOCAL · ESTIMACION IA, " +
                "NO DATO REAL]"
        }
        val repo = AdministradoresIa.repositorios(ctx)
            .firstOrNull { it.id == repoId }
            ?: return "REPOSITORIO PRINCIPAL YA NO EXISTE: ELIGE OTRO"
        if (AdministradoresIa.estado(ctx, repo.id) ==
            AdministradoresIa.Estado58.PAUSADO.name)
            return "PAUSADO: REANUDA EL REPOSITORIO PARA INFERIR"
        if (AdministradoresIa.estado(ctx, repo.id) ==
            AdministradoresIa.Estado58.DETENIDO.name)
            return "DETENIDO: INICIA EL REPOSITORIO PARA INFERIR"
        // Fase 79: inferir con el motor integrado lo enciende
        // aqui mismo si estaba apagado, sin abrir FreeLLMAPI.
        val esIntegrado81 = repo.tipo == "FREELLMAPI" &&
            "127.0.0.1" in repo.urlBase
        if (esIntegrado81 && !MotorInterno.asegurar78(ctx))
            return "MOTOR INTEGRADO NO RESPONDIO: TOCA INICIAR EN " +
                "ADMINISTRADOR DE IA LOCAL"
        // Fase 81: clave unificada automatica del motor
        // integrado (autenticacion igual que FreeLLMAPI).
        val clave = if (esIntegrado81)
            MotorInterno.claveUnificada81(ctx, repo.id)
                ?: BovedaProveedores.leer(ctx, repo.id).orEmpty()
        else BovedaProveedores.leer(ctx, repo.id).orEmpty()
        val det = AdministradorUniversalIa.detectar71(repo.urlBase)
        val inicio = System.currentTimeMillis()
        return try {
            val (url, cuerpo) = if (det?.tecnologia ==
                AdministradorUniversalIa.Tecnologia71.OLLAMA) {
                (repo.urlBase + "/api/generate") to JSONObject()
                    .put("model", modelo).put("stream", false)
                    .put("prompt", "Mercado: $mercado. $prompt " +
                        "No inventes datos; declara limitaciones.")
                    .toString()
            } else {
                (repo.urlBase + "/v1/chat/completions") to JSONObject()
                    .put("model", modelo).put("max_tokens", 512)
                    .put("messages", JSONArray().put(JSONObject()
                        .put("role", "user")
                        .put("content", "Mercado: $mercado. $prompt " +
                            "No inventes datos; declara limitaciones.")))
                    .toString()
            }
            val con = URL(url).openConnection() as HttpURLConnection
            control.conexion = con
            con.requestMethod = "POST"
            con.connectTimeout = 15000; con.readTimeout = 120000
            con.doOutput = true
            con.setRequestProperty("Content-Type", "application/json")
            if (clave.isNotBlank())
                con.setRequestProperty("Authorization", "Bearer $clave")
            con.outputStream.use { it.write(cuerpo.toByteArray()) }
            val codigo = con.responseCode
            val texto = (if (codigo in 200..299) con.inputStream
                else con.errorStream)?.bufferedReader()?.readText().orEmpty()
            con.disconnect(); control.conexion = null
            if (control.cancelada) return "INFERENCIA CANCELADA"
            if (codigo !in 200..299)
                return "ERROR HTTP $codigo DEL MOTOR PRINCIPAL"
            val respuesta = if (det?.tecnologia ==
                AdministradorUniversalIa.Tecnologia71.OLLAMA)
                runCatching { JSONObject(texto).optString("response") }
                    .getOrDefault("")
            else AdministradoresIa.extraerTexto58(texto)
            if (respuesta.isBlank())
                "EL MOTOR RESPONDIO SIN TEXTO UTILIZABLE"
            else respuesta + "\n[" + modelo + " · " +
                (System.currentTimeMillis() - inicio) + " MS · " +
                "ESTIMACION IA, NO DATO REAL]"
        } catch (e: Exception) {
            if (control.cancelada) "INFERENCIA CANCELADA"
            else "SIN ALCANCE AL MOTOR PRINCIPAL " +
                "(${e.javaClass.simpleName}): VERIFICA QUE ESTE " +
                "ENCENDIDO EN REPOSITORIOS EXTERNOS"
        }
    }
}

/** Fase 71 (agregados de Dujani 2026-12-21): radares, peso y
 *  fuentes. */
object RepositoriosIaExtra {
    /** Puntos del radar 30 % mas lentos que antes: el tiempo de
     *  las luces avanza a 0.7 del ritmo anterior. */
    const val factorVelocidadRadar71 = 0.7f
    /** Iconos oficiales del radar rotan cada 10 segundos. */
    const val rotacionIconosRadarMs71 = 10_000L
    const val iconosRadar71 = 8
    /** Descargar fuentes: 500 en total. */
    const val totalFuentes71 = 1000

    private fun hash71(n: Int): Float {
        var x = (n * 2654435761L) and 0xFFFFFFFFL
        x = x xor (x shr 13); x = (x * 1274126177L) and 0xFFFFFFFFL
        x = x xor (x shr 16)
        return (x and 0xFFFFFFL) / 16777216f
    }

    /** Onda triangular -1..1: velocidad constante y rebote en
     *  los extremos, sin detenerse nunca. */
    fun triangular71(fase: Float): Float {
        val s = kotlin.math.sin(fase)
        return (2f / Math.PI.toFloat()) *
            kotlin.math.asin(s.coerceIn(-1f, 1f))
    }

    /** Posicion normalizada (-1..1) de un punto del radar en el
     *  tiempo t (segundos ya escalados al 70 %): rebota
     *  aleatoriamente en bucle sin detenerse, siempre dentro
     *  del disco. Cada semilla tiene velocidades y fases
     *  propias, asi el rebote no es uniforme. */
    fun rebote71(semilla: Int, t: Float): Pair<Float, Float> {
        val v1 = 0.35f + hash71(semilla * 7 + 5) * 0.65f
        val v2 = 0.35f + hash71(semilla * 7 + 6) * 0.65f
        val p1 = hash71(semilla * 7 + 1) * 6.2832f
        val p2 = hash71(semilla * 7 + 2) * 6.2832f
        var x = 0.84f * triangular71(t * v1 + p1)
        var y = 0.84f * triangular71(t * v2 + p2)
        val m = kotlin.math.sqrt(x * x + y * y)
        if (m > 0.92f) { x *= 0.92f / m; y *= 0.92f / m }
        return x to y
    }

    /** Catalogo de 1000 fuentes: mismas reglas que las
     *  primeras 500 (las 100 de la fase 67 primero y el resto
     *  del catalogo real de Google Fonts) y de la 501 a la
     *  1000 en orden alfabetico, sin duplicados. */
    fun catalogo500_71(metadataJson: String): List<String> {
        val base = EtiquetadoNoticiasCore.catalogoFuentes67
        val vistas = base.map { it.lowercase() }.toMutableSet()
        val resto = Regex("\"family\"\\s*:\\s*\"([^\"]+)\"")
            .findAll(metadataJson).map { it.groupValues[1].trim() }
            .filter { it.isNotBlank() && vistas.add(it.lowercase()) }
            .toList()
        val primeras500 = (base + resto).take(500)
        val vistas500 = primeras500.map { it.lowercase() }.toSet()
        val restoAlfabetico = resto
            .filter { it.lowercase() !in vistas500 }
            .sortedBy { it.lowercase() }
        return (primeras500 + restoAlfabetico)
            .take(totalFuentes71)
    }
}
