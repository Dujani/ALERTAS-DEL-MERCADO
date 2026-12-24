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
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Locale

/**
 * Fase 58: tres administradores independientes de IA en Ajustes,
 * debajo de Administrador de APIs Gratuitas, en este orden:
 * Administrador de APIs IA, Administrador de IA Gratuita y
 * Administrador de IA Local. Diseno industrial de la app:
 * placas, relieve y colores, sin genéricos.
 *
 * Infraestructura compartida: registro central de conexiones
 * (BovedaProveedores, cifrado individual AES-256-GCM con llave
 * propia en Android Keystore por conexion), catalogo normalizado
 * de modelos con procedencia y seleccion principal/respaldo
 * persistida. Ningun modelo se inventa: el catalogo sale de la
 * respuesta real del proveedor con la clave del usuario. Lo que
 * no se puede verificar queda PRÓXIMAMENTE en rojo con su causa.
 */
object AdministradoresIa {
    const val PREFS = "ia58_registro"

    enum class Estado58(val etiqueta: String) {
        DESCONECTADO("DESCONECTADO"), CONECTADO("CONECTADO"),
        EN_EJECUCION("EN EJECUCIÓN"), PAUSADO("PAUSADO"),
        DETENIDO("DETENIDO"), AUTENTICACION("AUTENTICACIÓN REQUERIDA"),
        SIN_MODELOS("SIN MODELOS DISPONIBLES"), ERROR("ERROR"),
        NO_COMPATIBLE("NO COMPATIBLE"), PROXIMAMENTE("PRÓXIMAMENTE")
    }

    data class Proveedor58(
        val id: String, val nombre: String, val base: String,
        val rutaModelos: String, val rutaChat: String,
        val tipoAuth: String, val docs: String, val nota: String
    ) {
        val conexionId: String get() = "ia-$id"
    }

    /** Proveedores de APIs IA reconocidos. La lista no limita la
     *  arquitectura: cualquier endpoint compatible con OpenAI se
     *  agrega como repositorio externo en IA Local. */
    val proveedoresApi: List<Proveedor58> = listOf(
        Proveedor58("openai", "OpenAI", "https://api.openai.com",
            "/v1/models", "/v1/chat/completions", "BEARER",
            "https://platform.openai.com/docs", "API oficial con tu clave"),
        Proveedor58("gemini", "Google Gemini",
            "https://generativelanguage.googleapis.com",
            "/v1beta/models", "", "X_GOOG",
            "https://ai.google.dev/gemini-api/docs",
            "Nivel gratuito con limites segun Google; clave tuya"),
        Proveedor58("anthropic", "Anthropic", "https://api.anthropic.com",
            "/v1/models", "/v1/messages", "X_API_KEY",
            "https://docs.anthropic.com",
            "Sonnet, Haiku u Opus solo si tu cuenta los devuelve"),
        Proveedor58("deepseek", "DeepSeek", "https://api.deepseek.com",
            "/v1/models", "/v1/chat/completions", "BEARER",
            "https://api-docs.deepseek.com", "Compatible con OpenAI"),
        Proveedor58("groq", "Groq", "https://api.groq.com/openai",
            "/v1/models", "/v1/chat/completions", "BEARER",
            "https://console.groq.com/docs", "Compatible con OpenAI"),
        Proveedor58("mistral", "Mistral AI", "https://api.mistral.ai",
            "/v1/models", "/v1/chat/completions", "BEARER",
            "https://docs.mistral.ai", "Compatible con OpenAI"),
        Proveedor58("xai", "xAI", "https://api.x.ai",
            "/v1/models", "/v1/chat/completions", "BEARER",
            "https://docs.x.ai", "Compatible con OpenAI"),
        Proveedor58("cohere", "Cohere", "https://api.cohere.com",
            "/v1/models", "/v2/chat", "BEARER",
            "https://docs.cohere.com", "API oficial con tu clave"),
        Proveedor58("together", "Together AI", "https://api.together.xyz",
            "/v1/models", "/v1/chat/completions", "BEARER",
            "https://docs.together.ai", "Compatible con OpenAI"),
        Proveedor58("fireworks", "Fireworks AI",
            "https://api.fireworks.ai/inference",
            "/v1/models", "/v1/chat/completions", "BEARER",
            "https://docs.fireworks.ai", "Compatible con OpenAI"),
        Proveedor58("huggingface-inference", "Hugging Face Inference Providers",
            "https://router.huggingface.co",
            "/v1/models", "/v1/chat/completions", "BEARER",
            "https://huggingface.co/docs/inference-providers",
            "Inferencia remota; el catalogo local vive en IA Local")
    )

    /** IA Gratuita: sin introducir API Keys manualmente y sin
     *  Hugging Face (pertenece a IA Local). Ningun proveedor de
     *  inferencia verificado ofrece hoy OAuth/Google/correo oficial
     *  para inferencia sin clave: se declara NO COMPATIBLE /
     *  PRÓXIMAMENTE en rojo en vez de simular una sesion. El boton
     *  de sesion abre la pagina oficial del proveedor. */
    data class Gratuito58(val id: String, val nombre: String,
        val modalidad: String, val urlOficial: String, val causa: String)

    val proveedoresGratuitos: List<Gratuito58> = listOf(
        Gratuito58("gemini-gratis", "Google Gemini (AI Studio)", "FREEMIUM",
            "https://aistudio.google.com/",
            "El nivel gratuito exige clave de AI Studio; Google no ofrece " +
            "OAuth de inferencia sin clave para esta app"),
        Gratuito58("groq-gratis", "Groq", "GRATUITO CON LÍMITES",
            "https://console.groq.com/",
            "El plan gratuito exige clave API; sin OAuth de inferencia"),
        Gratuito58("openrouter-gratis", "OpenRouter", "FREEMIUM",
            "https://openrouter.ai/",
            "Los modelos gratuitos exigen clave API; sin OAuth de inferencia"),
        Gratuito58("cerebras-gratis", "Cerebras", "GRATUITO CON LÍMITES",
            "https://cloud.cerebras.ai/",
            "El acceso gratuito exige clave API; sin OAuth de inferencia"),
        Gratuito58("mistral-gratis", "Mistral AI (La Plateforme)", "FREEMIUM",
            "https://console.mistral.ai/",
            "El nivel gratuito exige clave API; sin OAuth de inferencia"),
        Gratuito58("pollinations-gratis", "Pollinations", "FREEMIUM",
            "https://enter.pollinations.ai/",
            "La generacion ya exige clave; solo el catalogo es publico")
    )

    data class Modelo58(
        val id: String, val nombre: String, val proveedor: String,
        val origen: String, val modalidad: String, val en: Long
    )

    fun familiaDe(modelo: String): String {
        val m = modelo.lowercase(Locale.US)
        return when {
            "sonnet" in m -> "Sonnet"
            "haiku" in m -> "Haiku"
            "opus" in m -> "Opus"
            "gpt" in m -> "GPT"
            "gemini" in m -> "Gemini"
            "llama" in m -> "Llama"
            "qwen" in m -> "Qwen"
            "deepseek" in m -> "DeepSeek"
            "mistral" in m || "mixtral" in m -> "Mistral"
            "grok" in m -> "Grok"
            "command" in m -> "Command"
            else -> "Otra"
        }
    }

    /** Extrae modelos reales de la respuesta del proveedor.
     *  Formatos: OpenAI-compatible data[].id, Gemini models[].name,
     *  Cohere models[].name, HF lista con id. Nada se inventa. */
    fun parsearModelos58(json: String, proveedor: String,
                         origen: String, modalidad: String,
                         en: Long = System.currentTimeMillis()): List<Modelo58> {
        val salida = mutableListOf<Modelo58>()
        runCatching {
            val raiz = JSONObject(json)
            val data = raiz.optJSONArray("data")
            if (data != null) for (i in 0 until data.length()) {
                val textoSuelto = data.optString(i)
                if (textoSuelto.isNotBlank() &&
                    data.optJSONObject(i) == null) {
                    salida += Modelo58(textoSuelto, textoSuelto,
                        proveedor, origen, modalidad, en)
                    continue
                }
                val o = data.optJSONObject(i) ?: continue
                val id = o.optString("id").ifBlank { o.optString("name") }
                if (id.isNotBlank()) salida += Modelo58(id,
                    o.optString("display_name").ifBlank { id },
                    proveedor, origen, modalidad, en)
            }
            val models = raiz.optJSONArray("models")
            if (models != null) for (i in 0 until models.length()) {
                val o = models.optJSONObject(i) ?: continue
                val crudo = o.optString("name").ifBlank { o.optString("id") }
                val id = crudo.removePrefix("models/")
                if (id.isNotBlank()) salida += Modelo58(id,
                    o.optString("displayName").ifBlank { id },
                    proveedor, origen, modalidad, en)
            }
        }
        if (salida.isEmpty()) runCatching {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("id").ifBlank { o.optString("name") }
                if (id.isNotBlank()) salida += Modelo58(id, id,
                    proveedor, origen, modalidad, en)
            }
        }
        return salida.distinctBy { it.proveedor + "|" + it.id }
            .sortedBy { it.id.lowercase(Locale.US) }
    }

    // ---- Registro central persistido (sin secretos) ----
    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun estado(ctx: Context, conexionId: String): String =
        prefs(ctx).getString("estado.$conexionId", Estado58.DESCONECTADO.name)
            ?: Estado58.DESCONECTADO.name

    fun fijarEstado(ctx: Context, conexionId: String, estado: Estado58) {
        prefs(ctx).edit().putString("estado.$conexionId", estado.name)
            .putLong("en.$conexionId", System.currentTimeMillis()).apply()
    }

    fun ultimaComprobacion(ctx: Context, conexionId: String): Long =
        prefs(ctx).getLong("en.$conexionId", 0L)

    /** Fase 69: ultima causa real de la conexion, visible bajo
     *  el estado (nunca un ERROR sin motivo). */
    fun fijarMensaje69(ctx: Context, conexionId: String, mensaje: String) {
        prefs(ctx).edit().putString("mensaje.$conexionId", mensaje).apply()
    }
    fun mensaje69(ctx: Context, conexionId: String): String {
        val guardado = prefs(ctx)
            .getString("mensaje.$conexionId", "") ?: ""
        // Fase 80: causas viejas del puerto 3001 pidiendo abrir
        // FreeLLMAPI ya no aplican (motor integrado 3002): se
        // limpian para no mostrar un puerto arriba y otro abajo.
        if ("3001" in guardado || "ABRELA" in guardado.uppercase()) {
            prefs(ctx).edit().remove("mensaje.$conexionId").apply()
            return ""
        }
        return guardado
    }

    fun guardarCatalogo(ctx: Context, conexionId: String,
                        modelos: List<Modelo58>) {
        val arr = JSONArray()
        modelos.forEach { m -> arr.put(JSONObject()
            .put("id", m.id).put("nombre", m.nombre)
            .put("proveedor", m.proveedor).put("origen", m.origen)
            .put("modalidad", m.modalidad).put("en", m.en)) }
        prefs(ctx).edit().putString("modelos.$conexionId", arr.toString())
            .apply()
    }

    fun catalogo(ctx: Context, conexionId: String): List<Modelo58> =
        runCatching {
            val arr = JSONArray(prefs(ctx)
                .getString("modelos.$conexionId", "[]") ?: "[]")
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Modelo58(o.getString("id"), o.optString("nombre", o.getString("id")),
                    o.optString("proveedor"), o.optString("origen"),
                    o.optString("modalidad", "REMOTO"), o.optLong("en"))
            }
        }.getOrDefault(emptyList())

    fun seleccionado(ctx: Context, conexionId: String): String =
        prefs(ctx).getString("sel.$conexionId", "") ?: ""

    fun seleccionar(ctx: Context, conexionId: String, modelo: String) {
        prefs(ctx).edit().putString("sel.$conexionId", modelo).apply()
    }

    // Fase 103: ELEGIR TODOS los modelos del repositorio;
    // quedan guardados todos y el primero como elegido.
    fun elegirTodos(ctx: Context, conexionId: String,
                    modelos: List<Modelo58>): Int {
        prefs(ctx).edit()
            .putString("selTodos.$conexionId",
                modelos.joinToString("\n") { it.id })
            .putString("sel.$conexionId",
                modelos.firstOrNull()?.id ?: "")
            .apply()
        return modelos.size
    }

    fun elegidosTodos(ctx: Context, conexionId: String): Set<String> =
        (prefs(ctx).getString("selTodos.$conexionId", "") ?: "")
            .lines().filter { it.isNotBlank() }.toSet()

    fun principal(ctx: Context): String =
        prefs(ctx).getString("principal", "") ?: ""

    fun respaldo(ctx: Context): String =
        prefs(ctx).getString("respaldo", "") ?: ""

    fun fijarPrincipal(ctx: Context, valor: String) {
        prefs(ctx).edit().putString("principal", valor).apply()
    }

    fun fijarRespaldo(ctx: Context, valor: String) {
        prefs(ctx).edit().putString("respaldo", valor).apply()
    }

    /** Enrutamiento: principal si su conexion no esta pausada ni
     *  detenida; si no, el respaldo en las mismas condiciones.
     *  Nunca usa una conexion pausada o sin verificar. */
    fun ruta58(ctx: Context): String {
        fun usable(v: String): Boolean {
            if (v.isBlank()) return false
            val conexion = v.substringBefore("|")
            val e = estado(ctx, conexion)
            return e != Estado58.PAUSADO.name && e != Estado58.DETENIDO.name &&
                e != Estado58.DESCONECTADO.name
        }
        return when {
            usable(principal(ctx)) -> principal(ctx)
            usable(respaldo(ctx)) -> respaldo(ctx)
            else -> ""
        }
    }

    fun totalModelos(ctx: Context): Int =
        (proveedoresApi.map { it.conexionId } + repositorios(ctx).map { it.id })
            .sumOf { catalogo(ctx, it).size }

    // ---- Red real ----
    data class Respuesta58(val codigo: Int, val cuerpo: String)

    fun http58(url: String, metodo: String = "GET", cuerpo: String? = null,
               cabeceras: Map<String, String> = emptyMap()): Respuesta58 {
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 12000; con.readTimeout = 30000
        con.requestMethod = metodo
        con.setRequestProperty("User-Agent", "FENXI")
        con.setRequestProperty("Accept", "application/json")
        cabeceras.forEach { (k, v) -> con.setRequestProperty(k, v) }
        if (cuerpo != null) {
            con.doOutput = true
            con.setRequestProperty("Content-Type", "application/json")
            con.outputStream.use { it.write(cuerpo.toByteArray(Charsets.UTF_8)) }
        }
        val codigo = con.responseCode
        val texto = runCatching {
            (if (codigo in 200..299) con.inputStream else con.errorStream)
                ?.bufferedReader()?.readText().orEmpty()
        }.getOrDefault("")
        con.disconnect()
        return Respuesta58(codigo, texto)
    }

    fun cabecerasAuth(p: Proveedor58, clave: String): Map<String, String> =
        when (p.tipoAuth) {
            "X_API_KEY" -> mapOf("x-api-key" to clave,
                "anthropic-version" to "2023-06-01")
            "X_GOOG" -> mapOf("x-goog-api-key" to clave)
            else -> if (clave.isBlank()) emptyMap()
                else mapOf("Authorization" to "Bearer $clave")
        }

    /** Verifica y actualiza el catalogo real del proveedor. */
    fun actualizarModelosApi(ctx: Context, p: Proveedor58): String {
        val clave = BovedaProveedores.leer(ctx, p.conexionId)
        if (clave.isNullOrBlank()) {
            fijarEstado(ctx, p.conexionId, Estado58.AUTENTICACION)
            return "PRÓXIMAMENTE · FALTA TU CLAVE API DE ${p.nombre.uppercase()}"
        }
        return try {
            val r = http58(p.base + p.rutaModelos,
                cabeceras = cabecerasAuth(p, clave))
            when {
                r.codigo in 200..299 -> {
                    val modelos = parsearModelos58(r.cuerpo, p.nombre,
                        "APIs IA", "REMOTO")
                    guardarCatalogo(ctx, p.conexionId, modelos)
                    fijarEstado(ctx, p.conexionId,
                        if (modelos.isEmpty()) Estado58.SIN_MODELOS
                        else Estado58.CONECTADO)
                    if (modelos.isEmpty())
                        "CONECTADO SIN MODELOS PARA TU CUENTA"
                    else "${modelos.size} MODELOS REALES DE TU CUENTA"
                }
                r.codigo == 401 || r.codigo == 403 -> {
                    fijarEstado(ctx, p.conexionId, Estado58.AUTENTICACION)
                    "ERROR ${r.codigo}: CLAVE NO ACEPTADA POR ${p.nombre.uppercase()}"
                }
                r.codigo == 429 -> {
                    fijarEstado(ctx, p.conexionId, Estado58.ERROR)
                    "CUOTA AGOTADA O LIMITE (HTTP 429)"
                }
                else -> {
                    fijarEstado(ctx, p.conexionId, Estado58.ERROR)
                    "ERROR HTTP ${r.codigo} DE ${p.nombre.uppercase()}"
                }
            }
        } catch (e: Exception) {
            fijarEstado(ctx, p.conexionId, Estado58.ERROR)
            "SIN ALCANCE: ${e.javaClass.simpleName}"
        }
    }

    /** Prueba real de inferencia con el modelo elegido. */
    fun probarModeloApi(ctx: Context, p: Proveedor58, modelo: String): String {
        if (estado(ctx, p.conexionId) == Estado58.PAUSADO.name)
            return "PAUSADO: REANUDA PARA PROBAR"
        if (estado(ctx, p.conexionId) == Estado58.DETENIDO.name)
            return "DETENIDO: INICIA PARA PROBAR"
        val clave = BovedaProveedores.leer(ctx, p.conexionId)
            ?: return "PRÓXIMAMENTE · FALTA TU CLAVE API"
        if (modelo.isBlank()) return "ELIGE UN MODELO DEL CATALOGO REAL"
        return try {
            val r = when (p.id) {
                "anthropic" -> http58(p.base + p.rutaChat, "POST",
                    JSONObject().put("model", modelo).put("max_tokens", 16)
                        .put("messages", JSONArray().put(JSONObject()
                            .put("role", "user").put("content", "Di OK")))
                        .toString(), cabecerasAuth(p, clave))
                "gemini" -> http58(
                    "${p.base}/v1beta/models/$modelo:generateContent", "POST",
                    JSONObject().put("contents", JSONArray().put(JSONObject()
                        .put("parts", JSONArray().put(JSONObject()
                            .put("text", "Di OK"))))).toString(),
                    cabecerasAuth(p, clave))
                "cohere" -> http58(p.base + p.rutaChat, "POST",
                    JSONObject().put("model", modelo)
                        .put("messages", JSONArray().put(JSONObject()
                            .put("role", "user").put("content", "Di OK")))
                        .toString(), cabecerasAuth(p, clave))
                else -> http58(p.base + p.rutaChat, "POST",
                    JSONObject().put("model", modelo).put("max_tokens", 16)
                        .put("messages", JSONArray().put(JSONObject()
                            .put("role", "user").put("content", "Di OK")))
                        .toString(), cabecerasAuth(p, clave))
            }
            if (r.codigo in 200..299) {
                fijarEstado(ctx, p.conexionId, Estado58.EN_EJECUCION)
                "MODELO RESPONDIO (HTTP ${r.codigo}) · ${extraerTexto58(r.cuerpo)}"
            } else "ERROR HTTP ${r.codigo} AL PROBAR EL MODELO"
        } catch (e: Exception) {
            "SIN ALCANCE: ${e.javaClass.simpleName}"
        }
    }

    fun extraerTexto58(json: String): String = runCatching {
        val o = JSONObject(json)
        o.optJSONArray("choices")?.optJSONObject(0)
            ?.optJSONObject("message")?.optString("content")
            ?.takeIf { it.isNotBlank() }
            ?: o.optJSONArray("content")?.optJSONObject(0)?.optString("text")
                ?.takeIf { it.isNotBlank() }
            ?: o.optJSONArray("candidates")?.optJSONObject(0)
                ?.optJSONObject("content")?.optJSONArray("parts")
                ?.optJSONObject(0)?.optString("text")
                ?.takeIf { it.isNotBlank() }
            ?: o.optJSONObject("message")?.optJSONArray("content")
                ?.optJSONObject(0)?.optString("text")
                ?.takeIf { it.isNotBlank() }
            ?: "RESPUESTA RECIBIDA"
    }.getOrDefault("RESPUESTA RECIBIDA").take(80).uppercase()

    // ---- IA Local: Hugging Face + repositorios externos ----
    data class ModeloLocal58(
        val repo: String, val autor: String, val descargas: Long,
        val licencia: String, val archivosGguf: List<String>,
        val gated: Boolean
    )

    fun parsearHf58(json: String): List<ModeloLocal58> = runCatching {
        val arr = JSONArray(json)
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val id = o.optString("id").ifBlank { o.optString("modelId") }
            if (id.isBlank()) return@mapNotNull null
            val hermanos = o.optJSONArray("siblings")
            val gguf = mutableListOf<String>()
            if (hermanos != null) for (j in 0 until hermanos.length()) {
                val nombre = hermanos.optJSONObject(j)
                    ?.optString("rfilename").orEmpty()
                if (nombre.endsWith(".gguf", true)) gguf += nombre
            }
            ModeloLocal58(id, o.optString("author", id.substringBefore("/")),
                o.optLong("downloads"),
                o.optJSONObject("cardData")?.optString("license")
                    ?.takeIf { it.isNotBlank() } ?: "NO DECLARADA",
                gguf, o.optBoolean("gated", false) ||
                    o.optString("gated") == "manual" ||
                    o.optString("gated") == "auto")
        }
    }.getOrDefault(emptyList())

    fun buscarHf58(busqueda: String, limite: Int = 20): List<ModeloLocal58> {
        val q = if (busqueda.isBlank()) ""
            else "&search=" + URLEncoder.encode(busqueda, "UTF-8")
        // Fase 70: sin full=true, que traia la ficha entera de
        // cada modelo y tardaba mucho; solo los campos usados.
        val url = "https://huggingface.co/api/models" +
            "?pipeline_tag=text-generation&sort=downloads&direction=-1" +
            "&limit=$limite&expand[]=siblings&expand[]=downloads" +
            "&expand[]=author&expand[]=cardData&expand[]=gated$q"
        val r = http58(url)
        if (r.codigo !in 200..299)
            throw IllegalStateException("HTTP ${r.codigo}")
        // Fase 62: los modelos sin archivo GGUF no aparecen en la
        // lista, porque esta app no ejecuta otros formatos en local.
        return InstalacionFreellmapiCore.soloConGguf62(parsearHf58(r.cuerpo))
    }

    fun carpetaModelos(ctx: Context): File =
        File(ctx.filesDir, "modelos-ia-local").apply { mkdirs() }

    fun descargados(ctx: Context): List<File> =
        // Fase 82: GGUF/ONNX/PTE con runtime integrado, en la
        // carpeta de modelos y en universal_ai/models.
        (carpetaModelos(ctx).listFiles()?.toList().orEmpty() +
            AdministradorUniversalIa.modelosInstalados71(ctx))
            .filter { it.isFile && listOf(".gguf", ".onnx", ".pte")
                .any { ext -> it.name.endsWith(ext, true) } }
            .distinctBy { it.absolutePath }
            .sortedBy { it.name }

    fun sha256(archivo: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        archivo.inputStream().use { entrada ->
            val buf = ByteArray(1024 * 1024)
            while (true) {
                val n = entrada.read(buf)
                if (n <= 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    data class Repositorio58(val id: String, val nombre: String,
                             val urlBase: String, val tipo: String)

    fun detectarRepositorio58(entrada: String): Repositorio58? {
        val texto = entrada.trim().trimEnd('/')
        if (texto.isBlank()) return null
        val conEsquema = if (texto.contains("://")) texto else "https://$texto"
        val host = runCatching { URL(conEsquema).host.lowercase(Locale.US) }
            .getOrDefault("")
        if (host.isBlank() || !host.contains(".")) return null
        val tipo = when {
            // Fase 79: el enlace GitHub de FreeLLMAPI apunta al
            // motor integrado en esta aplicacion (puerto 3002);
            // los modelos salen de su /v1/models de verdad.
            InstalacionFreellmapiCore.esFreeLlmApi62(texto) -> "FREELLMAPI"
            host == "github.com" -> "REPOSITORIO GITHUB"
            "freellmapi" in texto.lowercase(Locale.US) -> "FREELLMAPI"
            texto.endsWith("/v1") || "/v1/" in texto ->
                "COMPATIBLE CON OPENAI"
            else -> "SERVIDOR DE INFERENCIA"
        }
        val nombre = when (tipo) {
            "REPOSITORIO GITHUB" -> texto.substringAfter("github.com/")
                .ifBlank { host }
            "FREELLMAPI" -> "FreeLLMAPI (motor integrado)"
            else -> host
        }
        val id = if (tipo == "FREELLMAPI" && host == "github.com")
            "repo-" + texto.substringAfter("github.com/")
                .lowercase(Locale.US)
                .replace(Regex("[^a-z0-9]+"), "-").trim('-')
        else "repo-" + nombre.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "-").trim('-')
        if (id == "repo-") return null
        // Un enlace GitHub es codigo fuente, no un servidor activo:
        // se registra como tal y no se finge conexion.
        val base = when {
            tipo == "REPOSITORIO GITHUB" -> conEsquema
            // Enlace GitHub de FreeLLMAPI: motor integrado 3002.
            tipo == "FREELLMAPI" && host == "github.com" ->
                InstalacionFreellmapiCore.URL_FREELLMAPI_LOCAL
            else -> conEsquema.removeSuffix("/v1")
        }
        return Repositorio58(id, nombre, base, tipo)
    }

    fun repositorios(ctx: Context): List<Repositorio58> = runCatching {
        val arr = JSONArray(prefs(ctx).getString("repos", "[]") ?: "[]")
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val guardado = Repositorio58(o.getString("id"),
                o.optString("nombre"), o.optString("url"),
                o.optString("tipo"))
            // Fase 79: todo FreeLLMAPI guardado (GitHub o el
            // 127.0.0.1:3001 de la otra app) se convierte solo al
            // motor integrado 3002, conservando id y clave. Causa
            // del ERROR 0 modelos: la tarjeta seguia buscando el
            // 3001 y pidiendo abrir FreeLLMAPI.
            if ((InstalacionFreellmapiCore.esFreeLlmApi62(guardado.urlBase) &&
                guardado.tipo == "REPOSITORIO GITHUB") ||
                (guardado.tipo == "FREELLMAPI" &&
                "127.0.0.1" in guardado.urlBase))
                guardado.copy(nombre = "FreeLLMAPI (motor integrado)",
                    urlBase = InstalacionFreellmapiCore.URL_FREELLMAPI_LOCAL,
                    tipo = "FREELLMAPI")
            else guardado
        }
    }.getOrDefault(emptyList())

    fun guardarRepositorio(ctx: Context, repo: Repositorio58) {
        val actuales = repositorios(ctx).filter { it.id != repo.id } + repo
        val arr = JSONArray()
        actuales.forEach { r -> arr.put(JSONObject().put("id", r.id)
            .put("nombre", r.nombre).put("url", r.urlBase)
            .put("tipo", r.tipo)) }
        prefs(ctx).edit().putString("repos", arr.toString()).apply()
    }

    fun borrarRepositorio(ctx: Context, id: String) {
        val actuales = repositorios(ctx).filter { it.id != id }
        val arr = JSONArray()
        actuales.forEach { r -> arr.put(JSONObject().put("id", r.id)
            .put("nombre", r.nombre).put("url", r.urlBase)
            .put("tipo", r.tipo)) }
        prefs(ctx).edit().putString("repos", arr.toString()).apply()
        BovedaProveedores.borrar(ctx, id)
    }

    /** GET /v1/models real del servidor externo (FreeLLMAPI u otro
     *  compatible con OpenAI). GitHub no es servidor: se declara. */
    fun actualizarModelosRepo(ctx: Context, repo: Repositorio58): String {
        if (repo.tipo == "REPOSITORIO GITHUB") {
            fijarEstado(ctx, repo.id, Estado58.NO_COMPATIBLE)
            return "ES CODIGO FUENTE, NO UN SERVIDOR: DESPLIEGALO Y PEGA " +
                "LA URL REAL DEL SERVICIO (P. EJ. TU FREELLMAPI)"
        }
        // Fase 79: si es el motor integrado, se enciende aqui
        // mismo antes de pedir modelos; nunca se busca el 3001.
        val esIntegrado79 = repo.tipo == "FREELLMAPI" &&
            "127.0.0.1" in repo.urlBase
        if (esIntegrado79 && !MotorInterno.asegurar78(ctx)) {
            fijarEstado(ctx, repo.id, Estado58.ERROR)
            val causa = "MOTOR INTEGRADO NO RESPONDIO" +
                MotorInterno.ultimoError78.takeIf { it.isNotBlank() }
                    ?.let { ": $it" }.orEmpty() +
                " · TOCA INICIAR PARA REINTENTAR"
            fijarMensaje69(ctx, repo.id, causa)
            return causa
        }
        val base79 = if (esIntegrado79) MotorInterno.BASE78
            else repo.urlBase
        // Fase 81: el motor integrado exige autenticacion; la
        // clave unificada se obtiene sola (setup/login igual
        // que FreeLLMAPI), sin pedir pegarla a mano.
        val clave = if (esIntegrado79)
            MotorInterno.claveUnificada81(ctx, repo.id)
                ?: BovedaProveedores.leer(ctx, repo.id).orEmpty()
        else BovedaProveedores.leer(ctx, repo.id).orEmpty()
        return try {
            val r = http58(base79 + "/v1/models",
                cabeceras = if (clave.isBlank()) emptyMap()
                    else mapOf("Authorization" to "Bearer $clave"))
            when {
                r.codigo in 200..299 -> {
                    val modelos = parsearModelos58(r.cuerpo, repo.nombre,
                        "Repositorios externos", "REMOTO")
                    guardarCatalogo(ctx, repo.id, modelos)
                    fijarEstado(ctx, repo.id,
                        if (modelos.isEmpty()) Estado58.SIN_MODELOS
                        else Estado58.CONECTADO)
                    val ok = if (modelos.isEmpty())
                        "SERVIDOR SIN MODELOS EN /v1/models"
                        else "${modelos.size} MODELOS REALES DEL SERVIDOR"
                    fijarMensaje69(ctx, repo.id, ok); ok
                }
                r.codigo == 401 || r.codigo == 403 -> {
                    fijarEstado(ctx, repo.id, Estado58.AUTENTICACION)
                    val causa81 = "ERROR ${r.codigo}: EL SERVIDOR " +
                        "PIDE CLAVE VALIDA" +
                        MotorInterno.ultimoError78
                            .takeIf { esIntegrado79 && it.isNotBlank() }
                            ?.let { " · $it" }.orEmpty()
                    fijarMensaje69(ctx, repo.id, causa81); causa81
                }
                else -> {
                    fijarEstado(ctx, repo.id, Estado58.ERROR)
                    val causa = runCatching {
                        JSONObject(r.cuerpo).optJSONObject("error")
                            ?.optString("message").orEmpty()
                    }.getOrDefault("").take(120)
                    "ERROR HTTP ${r.codigo} EN /v1/models" +
                        if (causa.isNotBlank()) " · $causa" else ""
                }
            }
        } catch (e: Exception) {
            fijarEstado(ctx, repo.id, Estado58.ERROR)
            // Fase 79: el motor integrado ya se intento encender
            // arriba; si aun asi no responde se dice la causa real
            // sin pedir abrir otra aplicacion.
            val causa = when (e) {
                is java.net.ConnectException ->
                    "MOTOR INTEGRADO SIN RESPUESTA EN " +
                    "127.0.0.1:3002" +
                    MotorInterno.ultimoError78
                        .takeIf { it.isNotBlank() }
                        ?.let { ": $it" }.orEmpty() +
                    " · TOCA INICIAR PARA REINTENTAR"
                is java.net.SocketTimeoutException ->
                    "CAUSA: EL SERVIDOR TARDA DEMASIADO EN " +
                    "RESPONDER (MOTOR ARRANCANDO O SATURADO)"
                else -> "SIN ALCANCE: ${e.javaClass.simpleName}"
            }
            fijarMensaje69(ctx, repo.id, causa)
            causa
        }
    }

    /** Fase 62: detectar sesion IA Gratuita sin fingir. Comprueba
     *  de verdad que la pagina oficial responde, pero la sesion del
     *  navegador no se puede leer desde la app (no se extraen
     *  cookies) y ningun proveedor ofrece OAuth de inferencia sin
     *  clave: se declara NO COMPATIBLE con la causa, nunca CONECTADO. */
    fun detectarSesionGratuita62(ctx: Context, g: Gratuito58): String {
        val conexion = "gratis-${g.id}"
        return try {
            val r = http58(g.urlOficial)
            fijarEstado(ctx, conexion, Estado58.NO_COMPATIBLE)
            if (r.codigo in 200..399)
                "DETECCION ${g.nombre.uppercase()}: PAGINA OFICIAL " +
                "RESPONDE (HTTP ${r.codigo}), PERO TU SESION DEL " +
                "NAVEGADOR NO SE PUEDE LEER DESDE LA APP NI USAR " +
                "PARA INFERENCIA SIN CLAVE: SIGUE PRÓXIMAMENTE"
            else
                "DETECCION ${g.nombre.uppercase()}: HTTP ${r.codigo} " +
                "EN LA PAGINA OFICIAL; SIN SESION UTILIZABLE"
        } catch (e: Exception) {
            fijarEstado(ctx, conexion, Estado58.ERROR)
            "DETECCION ${g.nombre.uppercase()}: SIN ALCANCE " +
                "(${e.javaClass.simpleName})"
        }
    }

    /** Fase 62: INICIAR de verdad. Consulta /v1/models real y solo
     *  marca EN EJECUCION si el servidor responde con modelos; si no
     *  responde, el estado queda en ERROR con la causa, sin fingir. */
    fun activarRepo62(ctx: Context, repo: Repositorio58): String {
        val resultado = actualizarModelosRepo(ctx, repo)
        val modelos = catalogo(ctx, repo.id)
        return if (modelos.isNotEmpty()) {
            fijarEstado(ctx, repo.id, Estado58.EN_EJECUCION)
            "ACTIVADO · ${modelos.size} MODELOS REALES · $resultado"
        } else if (repo.tipo == "FREELLMAPI") {
            "$resultado · MOTOR INTEGRADO (PUERTO 3002): " +
                "TOCA INICIAR PARA REINTENTAR"
        } else resultado
    }

    fun probarModeloRepo(ctx: Context, repo: Repositorio58,
                         modelo: String): String {
        if (estado(ctx, repo.id) == Estado58.PAUSADO.name)
            return "PAUSADO: REANUDA PARA PROBAR"
        if (estado(ctx, repo.id) == Estado58.DETENIDO.name)
            return "DETENIDO: INICIA PARA PROBAR"
        if (modelo.isBlank()) return "ELIGE UN MODELO DEL CATALOGO REAL"
        val esIntegrado79 = repo.tipo == "FREELLMAPI" &&
            "127.0.0.1" in repo.urlBase
        if (esIntegrado79 && !MotorInterno.asegurar78(ctx))
            return "MOTOR INTEGRADO NO RESPONDIO: TOCA INICIAR"
        val base79 = if (esIntegrado79) MotorInterno.BASE78
            else repo.urlBase
        val clave = if (esIntegrado79)
            MotorInterno.claveUnificada81(ctx, repo.id)
                ?: BovedaProveedores.leer(ctx, repo.id).orEmpty()
        else BovedaProveedores.leer(ctx, repo.id).orEmpty()
        return try {
            val r = http58(base79 + "/v1/chat/completions", "POST",
                JSONObject().put("model", modelo).put("max_tokens", 16)
                    .put("messages", JSONArray().put(JSONObject()
                        .put("role", "user").put("content", "Di OK")))
                    .toString(),
                if (clave.isBlank()) emptyMap()
                else mapOf("Authorization" to "Bearer $clave"))
            if (r.codigo in 200..299) {
                fijarEstado(ctx, repo.id, Estado58.EN_EJECUCION)
                "MODELO RESPONDIO (HTTP ${r.codigo}) · ${extraerTexto58(r.cuerpo)}"
            } else "ERROR HTTP ${r.codigo} AL PROBAR EL MODELO"
        } catch (e: Exception) {
            "SIN ALCANCE: ${e.javaClass.simpleName}"
        }
    }

    fun memoriaGb(ctx: Context): Pair<Double, Double> {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE)
            as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        return (info.availMem / 1e9) to (info.totalMem / 1e9)
    }
}

@Composable
private fun Cabecera58(icono: ImageVector, titulo: String, detalle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconoIndustrial55(icono)
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, color = Crema42, fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold)
            Text(detalle, color = Suave43, fontSize = 10.sp)
        }
    }
}

@Composable
private fun Controles58(
    ctx: Context, conexionId: String, tick: Int,
    alCambiar: () -> Unit, extra: List<Pair<String, () -> Unit>> = emptyList(),
    alIniciarReal: (() -> Unit)? = null
) {
    Botones52(listOf(
        "INICIAR" to {
            // Fase 62: con inicio real (repositorios) INICIAR verifica
            // el servidor; sin el, solo cambia el estado del cliente.
            if (alIniciarReal != null) alIniciarReal()
            else {
                AdministradoresIa.fijarEstado(ctx, conexionId,
                    AdministradoresIa.Estado58.EN_EJECUCION)
                alCambiar()
            } },
        "PAUSAR" to {
            AdministradoresIa.fijarEstado(ctx, conexionId, AdministradoresIa.Estado58.PAUSADO)
            alCambiar() },
        "REANUDAR" to {
            if (alIniciarReal != null) alIniciarReal()
            else {
                AdministradoresIa.fijarEstado(ctx, conexionId,
                    AdministradoresIa.Estado58.EN_EJECUCION)
                alCambiar()
            } },
        "DETENER" to {
            AdministradoresIa.fijarEstado(ctx, conexionId, AdministradoresIa.Estado58.DETENIDO)
            alCambiar() }
    ) + extra)
}

/** 1) Administrador de APIs IA. */
@Composable
fun PanelApisIa58() {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var abierta by remember { mutableStateOf<String?>(null) }
    var clave by remember { mutableStateOf("") }
    var busqueda by remember { mutableStateOf("") }
    var ocupado by remember { mutableStateOf<String?>(null) }
    var mensaje by remember { mutableStateOf<String?>(null) }

    Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Cabecera58(Icons.Filled.Psychology, "ADMINISTRADOR DE APIs IA",
            "PROVEEDORES OFICIALES · MODELOS REALES DE TU CUENTA · " +
            "CIFRADO INDIVIDUAL")
        val ruta = remember(tick) { AdministradoresIa.ruta58(ctx) }
        Text("REGISTRO CENTRAL: ${AdministradoresIa.totalModelos(ctx)} MODELOS " +
            "NORMALIZADOS · PRINCIPAL: " +
            AdministradoresIa.principal(ctx).substringAfter("|").ifBlank { "SIN ELEGIR" } +
            " · RESPALDO: " +
            AdministradoresIa.respaldo(ctx).substringAfter("|").ifBlank { "SIN ELEGIR" } +
            " · RUTA ACTIVA: " +
            ruta.substringAfter("|").ifBlank { "NINGUNA VERIFICADA" },
            color = Ambar41, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text("EL CATALOGO SALE DEL PROVEEDOR CON TU CLAVE: SIN LISTAS " +
            "FIJAS NI MODELOS INVENTADOS. PAUSAR BLOQUEA NUEVAS PRUEBAS " +
            "Y LA RUTA; DETENER DESACTIVA EL CLIENTE.",
            color = Suave43, fontSize = 11.sp)
        mensaje?.let { Text(it, color = Ambar41, fontSize = 12.sp,
            fontWeight = FontWeight.Bold) }
    } }

    AdministradoresIa.proveedoresApi.forEach { p ->
        val guardada = remember(tick) {
            BovedaProveedores.enmascarada(ctx, p.conexionId) }
        val modelos = remember(tick) { AdministradoresIa.catalogo(ctx, p.conexionId) }
        val estado = remember(tick) { AdministradoresIa.estado(ctx, p.conexionId) }
        val elegido = remember(tick) { AdministradoresIa.seleccionado(ctx, p.conexionId) }
        Placa43(Modifier.fillMaxWidth()) { Column(
            verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoIndustrial55(Icons.Filled.Api, 46)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(p.nombre.uppercase(), color = Crema42, fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    Text(p.nota.uppercase(), color = Suave43, fontSize = 10.sp,
                        maxLines = 2)
                    Text(when {
                            guardada == null ->
                                "PRÓXIMAMENTE · FALTA TU CLAVE API"
                            else -> "CLAVE $guardada · CIFRADO INDIVIDUAL · " +
                                "${modelos.size} MODELOS · $estado" +
                                if (elegido.isNotBlank())
                                    " · ELEGIDO: $elegido" else ""
                        },
                        color = if (guardada == null) Rojo43 else Ambar41,
                        fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
                Chip43(if (abierta == p.id) "CERRAR" else "VER",
                    elegido = abierta == p.id) {
                    abierta = if (abierta == p.id) null else p.id; clave = "" }
            }
            if (abierta == p.id) {
                Campo52(clave, { clave = it },
                    "CLAVE API DE ${p.nombre.uppercase()}", secreto = true)
                Botones52(listOf(
                    "GUARDAR CLAVE" to {
                        if (clave.isNotBlank()) {
                            BovedaProveedores.guardar(ctx, p.conexionId, clave)
                            clave = ""; tick++
                            mensaje = "CLAVE GUARDADA CIFRADA (INDIVIDUAL)"
                        } else mensaje = "ESCRIBE LA CLAVE PRIMERO" },
                    "BORRAR CLAVE" to {
                        BovedaProveedores.borrar(ctx, p.conexionId)
                        AdministradoresIa.fijarEstado(ctx, p.conexionId,
                            AdministradoresIa.Estado58.DESCONECTADO)
                        tick++; mensaje = "CLAVE Y SU LLAVE BORRADAS" },
                    (if (ocupado == p.id) "VERIFICANDO…"
                     else "VERIFICAR / ACTUALIZAR MODELOS") to {
                        if (ocupado == null) {
                            ocupado = p.id
                            alcance.launch {
                                mensaje = withContext(Dispatchers.IO) {
                                    AdministradoresIa.actualizarModelosApi(ctx, p) }
                                ocupado = null; tick++
                            }
                        } },
                    "PROBAR MODELO" to {
                        if (ocupado == null) {
                            ocupado = p.id
                            alcance.launch {
                                mensaje = withContext(Dispatchers.IO) {
                                    AdministradoresIa.probarModeloApi(ctx, p, elegido) }
                                ocupado = null; tick++
                            }
                        } },
                    "DOCS OFICIALES" to {
                        runCatching { ctx.startActivity(Intent(
                            Intent.ACTION_VIEW, Uri.parse(p.docs))) } }
                ))
                Controles58(ctx, p.conexionId, tick, { tick++ })
                if (modelos.isNotEmpty()) {
                    Campo52(busqueda, { busqueda = it },
                        "BUSCAR MODELO O FAMILIA (SONNET, HAIKU, OPUS…)")
                    modelos.filter { busqueda.isBlank() ||
                        it.id.contains(busqueda, true) ||
                        AdministradoresIa.familiaDe(it.id).contains(busqueda, true) }
                        .take(40).forEach { m ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(m.id, color = Crema42, fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold, maxLines = 1)
                                Text("${AdministradoresIa.familiaDe(m.id).uppercase()} · " +
                                    "${m.proveedor.uppercase()} · REMOTO",
                                    color = Suave43, fontSize = 10.sp)
                            }
                            Chip43("ELEGIR", elegido = elegido == m.id) {
                                AdministradoresIa.seleccionar(ctx, p.conexionId, m.id)
                                tick++ }
                        }
                        if (elegido == m.id) Botones52(listOf(
                            "MODELO PRINCIPAL" to {
                                AdministradoresIa.fijarPrincipal(ctx,
                                    "${p.conexionId}|${m.id}"); tick++
                                mensaje = "PRINCIPAL: ${m.id}" },
                            "MODELO DE RESPALDO" to {
                                AdministradoresIa.fijarRespaldo(ctx,
                                    "${p.conexionId}|${m.id}"); tick++
                                mensaje = "RESPALDO: ${m.id}" }
                        ))
                    }
                } else Text(
                    "SIN CATALOGO TODAVIA: GUARDA TU CLAVE Y PULSA " +
                    "VERIFICAR / ACTUALIZAR MODELOS.",
                    color = Suave43, fontSize = 11.sp)
            }
        } }
    }
}

/** 2) Administrador de IA Gratuita (sin Hugging Face, sin claves
 *  manuales; honesto donde no hay OAuth oficial de inferencia). */
@Composable
fun PanelIaGratuita58() {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Cabecera58(Icons.Filled.Cloud, "ADMINISTRADOR DE IA GRATUITA",
            "CUENTAS GRATUITAS · SIN INTRODUCIR API KEYS · " +
            "HUGGING FACE VIVE EN IA LOCAL")
        Text("SOLO AUTENTICACION OFICIAL COMPATIBLE (GOOGLE, CORREO, " +
            "OAUTH). NO SE EXTRAEN COOKIES NI SESIONES DEL NAVEGADOR " +
            "NI SE SIMULA NINGUN INICIO DE SESION.",
            color = Suave43, fontSize = 11.sp)
        mensaje?.let { Text(it, color = Ambar41, fontSize = 12.sp,
            fontWeight = FontWeight.Bold) }
    } }
    AdministradoresIa.proveedoresGratuitos.forEach { g ->
        val conexion = "gratis-${g.id}"
        val estado = remember(tick) { AdministradoresIa.estado(ctx, conexion) }
        Placa43(Modifier.fillMaxWidth()) { Column(
            verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoIndustrial55(Icons.Filled.SmartToy, 46)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(g.nombre.uppercase(), color = Crema42, fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    Text(g.modalidad, color = Suave43, fontSize = 10.sp)
                    Text("PRÓXIMAMENTE · NO COMPATIBLE CON ESTA MODALIDAD",
                        color = Rojo43, fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text(g.causa.uppercase(), color = Suave43, fontSize = 11.sp)
                    Text("ESTADO: " +
                        InstalacionFreellmapiCore.etiquetaEstado62(estado),
                        color = Suave43, fontSize = 10.sp)
                }
            }
            Botones52(listOf(
                "INICIAR SESIÓN OFICIAL" to {
                    runCatching { ctx.startActivity(Intent(
                        Intent.ACTION_VIEW, Uri.parse(g.urlOficial))) }
                    mensaje = "SESION EN LA PAGINA OFICIAL DE " +
                        g.nombre.uppercase() + "; LA INFERENCIA SIN CLAVE " +
                        "SIGUE PRÓXIMAMENTE" },
                "DETECTAR SESIÓN" to {
                    mensaje = "DETECTANDO SESION DE " +
                        g.nombre.uppercase() + "…"
                    alcance.launch {
                        mensaje = withContext(Dispatchers.IO) {
                            AdministradoresIa.detectarSesionGratuita62(ctx, g) }
                        tick++
                    } },
                "VERIFICAR" to {
                    AdministradoresIa.fijarEstado(ctx, conexion,
                        AdministradoresIa.Estado58.NO_COMPATIBLE)
                    tick++
                    mensaje = g.nombre.uppercase() +
                        ": SIN OAUTH OFICIAL DE INFERENCIA VERIFICADO" },
                "CERRAR SESIÓN" to {
                    AdministradoresIa.fijarEstado(ctx, conexion,
                        AdministradoresIa.Estado58.DESCONECTADO)
                    tick++; mensaje = "SIN SESION GUARDADA QUE CERRAR" }
            ))
        } }
    }
}

/** 3) Administrador de IA Local: catalogo Hugging Face real con
 *  descarga GGUF y repositorios externos de IA. */
@Composable
fun PanelIaLocal58() {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var busqueda by remember { mutableStateOf("") }
    var resultados by remember { mutableStateOf<List<AdministradoresIa.ModeloLocal58>>(emptyList()) }
    var buscando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var progreso by remember { mutableStateOf<Pair<String, Int>?>(null) }
    var descargaJob by remember { mutableStateOf<Job?>(null) }
    var controlDescarga by remember { mutableStateOf<ControlDescarga58?>(null) }
    var urlRepo by remember { mutableStateOf("") }
    var claveRepo by remember { mutableStateOf("") }
    var repoAbierto by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf<String?>(null) }

    val (libre, total) = remember(tick) { AdministradoresIa.memoriaGb(ctx) }
    val descargados = remember(tick) { AdministradoresIa.descargados(ctx) }
    val repos = remember(tick) { AdministradoresIa.repositorios(ctx) }
    // Fase 79: al abrir el apartado se enciende y verifica el
    // motor FreeLLMAPI integrado (127.0.0.1:3002), sin abrir
    // otra aplicacion; modelos solo cuando responde de verdad.
    LaunchedEffect(Unit) {
        val repo = AdministradoresIa.repositorios(ctx)
            .firstOrNull { it.tipo == "FREELLMAPI" } ?: return@LaunchedEffect
        if (ocupado != null) return@LaunchedEffect
        ocupado = repo.id
        mensaje = "ENCENDIENDO MOTOR INTEGRADO…"
        var intento = 0
        var resultado = ""
        while (intento < 3) {
            resultado = withContext(Dispatchers.IO) {
                AdministradoresIa.activarRepo62(ctx, repo) }
            if (AdministradoresIa.catalogo(ctx, repo.id).isNotEmpty()) break
            intento++
            if (intento < 3) delay(4000L)
        }
        mensaje = resultado
        ocupado = null; tick++
    }

    Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Cabecera58(Icons.Filled.Memory, "ADMINISTRADOR DE IA LOCAL",
            "HUGGING FACE · DESCARGA GGUF · REPOSITORIOS EXTERNOS")
        Text("MEMORIA DEL TELEFONO: %.1f GB LIBRES DE %.1f GB · ".format(libre, total) +
            "${descargados.size} MODELOS DESCARGADOS EN PRIVADO",
            color = Ambar41, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text("ADMINISTRADOR UNIVERSAL: DETECTA, INSTALA DENTRO DE " +
            "LA APP Y ADMINISTRA REPOSITORIOS, RUNTIMES Y MODELOS. " +
            "UN MODELO DESCARGADO NO SE MARCA EJECUTABLE SIN PRUEBA " +
            "REAL DE INFERENCIA: LOS RUNTIMES LOCALES AUN NO " +
            "INTEGRADOS QUEDAN PRÓXIMAMENTE EN ROJO, SIN FINGIR.",
            color = Suave43, fontSize = 11.sp)
        Text(remember(tick) { AdministradorUniversalIa.diagnostico71(ctx) },
            color = Suave43, fontSize = 10.sp)
        mensaje?.let { Text(it, color = Ambar41, fontSize = 12.sp,
            fontWeight = FontWeight.Bold) }
        progreso?.let { (nombre, pct) ->
            Text("DESCARGANDO $nombre · $pct %", color = Crema42,
                fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Barra43(pct / 100f, Verde43, alto = 14)
            Chip43("CANCELAR DESCARGA", color = Rojo43,
                modifier = Modifier.fillMaxWidth()) {
                // Fase 70: cancelar de verdad. Antes solo se
                // cancelaba la corrutina, pero la lectura de red
                // bloqueante seguia descargando hasta terminar.
                // Ahora se marca y se desconecta la conexion.
                controlDescarga?.cancelar()
                descargaJob?.cancel()
                mensaje = "CANCELANDO DESCARGA…"
            }
        }
    } }

    Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("CATÁLOGO DE MODELOS HUGGING FACE", color = Crema42,
            fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        Campo52(busqueda, { busqueda = it },
            "BUSCAR MODELO, ORGANIZACIÓN O FAMILIA")
        Boton43(if (buscando) "BUSCANDO…" else "BUSCAR EN HUGGING FACE") {
            if (!buscando) {
                buscando = true
                alcance.launch {
                    try {
                        resultados = withContext(Dispatchers.IO) {
                            AdministradoresIa.buscarHf58(busqueda) }
                        mensaje = "${resultados.size} MODELOS CON GGUF " +
                            "DESCARGABLE DE HUGGING FACE (SIN GGUF NO " +
                            "APARECEN)"
                    } catch (e: Exception) {
                        mensaje = "ERROR AL CONSULTAR HUGGING FACE: " +
                            e.javaClass.simpleName
                    }
                    buscando = false
                }
            }
        }
    } }

    resultados.forEach { m ->
        Placa43(Modifier.fillMaxWidth()) { Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(m.repo, color = Crema42, fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold, maxLines = 2)
            Text("AUTOR ${m.autor.uppercase()} · ${m.descargas} DESCARGAS · " +
                "LICENCIA ${m.licencia.uppercase()}" +
                if (m.gated) " · REQUIERE ACEPTAR CONDICIONES" else "",
                color = Suave43, fontSize = 10.sp)
            m.archivosGguf.take(4).forEach { archivo ->
                val destino = File(AdministradoresIa.carpetaModelos(ctx),
                    m.repo.replace("/", "__") + "__" +
                        archivo.substringAfterLast("/"))
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Fase 62: el nombre lleva el mismo diseno de boton
                    // industrial que DESCARGAR, no texto simple.
                    Chip43(archivo.substringAfterLast("/"),
                        modifier = Modifier.weight(1f), tamanoSp = 11)
                    if (destino.exists()) Chip43("INSTALADO ✓",
                        elegido = true, color = Verde43)
                    else Chip43("DESCARGAR") {
                        if (descargaJob?.isActive != true) {
                            val control = ControlDescarga58()
                            controlDescarga = control
                            progreso = archivo.substringAfterLast("/") to 0
                            descargaJob = alcance.launch {
                                var ultimoPct = -1
                                val resultado = withContext(Dispatchers.IO) {
                                    descargarGguf58(m.repo, archivo, destino,
                                        control) { pct ->
                                        // Solo al cambiar el %: antes
                                        // cada bloque recomponia todo
                                        // el panel y frenaba la descarga.
                                        if (pct != ultimoPct) {
                                            ultimoPct = pct
                                            progreso = archivo
                                                .substringAfterLast("/") to pct
                                        }
                                    }
                                }
                                mensaje = resultado
                                progreso = null; controlDescarga = null
                                tick++
                            }
                        }
                    }
                }
            }
        } }
    }

    if (descargados.isNotEmpty()) Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text("MODELOS DESCARGADOS", color = Crema42, fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold)
        descargados.forEach { f ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Column(Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Chip43(f.name, modifier = Modifier.fillMaxWidth(),
                        tamanoSp = 11)
                    Text("%.2f GB · PRIVADO".format(f.length() / 1e9),
                        color = Suave43, fontSize = 10.sp)
                    Text("OPERATIVO · " +
                        Motores82.runtimePara(
                            Motores82.formatoDe(f.name)) +
                        " INTEGRADO EN LA APK",
                        color = Verde43, fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
                // Fase 103: INSTALADO en todos los modelos
                // y Probar y Eliminar centrados, mismo ancho.
                Row(Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center) {
                Chip43("INSTALADO ✓", elegido = true,
                    color = Verde43, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Chip43("PROBAR", modifier = Modifier.weight(1f)) {
                    if (ocupado == null) {
                        ocupado = f.name
                        mensaje = "PROBANDO ${f.name.uppercase()}…"
                        alcance.launch {
                            mensaje = withContext(Dispatchers.IO) {
                                Motores82.probarLocal82(ctx, f) }
                            ocupado = null; tick++
                        }
                    } }
                Spacer(Modifier.width(8.dp))
                Chip43("ELIMINAR", color = Rojo43,
                    modifier = Modifier.weight(1f)) {
                    f.delete(); tick++; mensaje = "MODELO ELIMINADO" }
                }
            }
        }
    } }

    Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("REPOSITORIOS EXTERNOS DE IA", color = Crema42,
            fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        Text("PEGA CUALQUIER URL: GITHUB, HUGGING FACE, OLLAMA, " +
            "OPENAI-COMPATIBLE O FREELLMAPI. EL DETECTOR UNIVERSAL " +
            "IDENTIFICA PROVEEDOR, TECNOLOGIA, FORMATOS Y RUNTIME; " +
            "AL AGREGARLO SE AUTENTICA SOLO, SE CONECTA SOLO Y " +
            "DESCARGA LO NECESARIO SOLO. LLAMA.CPP, ONNX RUNTIME " +
            "Y EXECUTORCH EJECUTAN MODELOS DENTRO DE LA APP; " +
            "MLC LLM TIENE SU APARTADO DEBAJO.",
            color = Suave43, fontSize = 11.sp)
        AdministradorUniversalIa.adaptadores.forEach { a ->
            if (a.runtimeEnApk) Text(
                a.tecnologia.etiqueta.uppercase() + " · OPERATIVO · " +
                a.capacidades.joinToString(),
                color = Verde43, fontSize = 10.sp,
                fontWeight = FontWeight.Bold)
            else Text(
                "PRÓXIMAMENTE · " + a.tecnologia.etiqueta.uppercase() +
                " · " + a.motivoProximamente,
                color = Rojo43, fontSize = 10.sp,
                fontWeight = FontWeight.Bold)
        }
        PanelMlc85()
        Campo52(urlRepo, { urlRepo = it },
            "URL DEL SERVIDOR O REPOSITORIO")
        Boton43("DETECTAR Y AGREGAR REPOSITORIO") {
            val repo = AdministradoresIa.detectarRepositorio58(urlRepo)
            if (repo == null) mensaje = "URL NO RECONOCIDA"
            else {
                AdministradoresIa.guardarRepositorio(ctx, repo)
                urlRepo = ""; repoAbierto = repo.id; tick++
                val det71 = AdministradorUniversalIa.detectar71(repo.urlBase)
                mensaje = "DETECTADO: ${repo.tipo} · " +
                    "${repo.nombre.uppercase()}" +
                    (det71?.let { " · " + it.tipoRecurso +
                        " · RUNTIME: " + it.runtimeNecesario } ?: "") +
                    " · ACTIVANDO…"
                // Fase 82: al agregarlo se autentica solo, se
                // conecta solo y descarga lo necesario solo.
                if (ocupado == null) {
                    ocupado = repo.id
                    alcance.launch {
                        mensaje = withContext(Dispatchers.IO) {
                            Conexion82.conectarAutomatico82(ctx, repo) }
                        ocupado = null; tick++
                    }
                }
            }
        }
    } }

    repos.forEach { repo ->
        val modelos = remember(tick) { AdministradoresIa.catalogo(ctx, repo.id) }
        val estado = remember(tick) { AdministradoresIa.estado(ctx, repo.id) }
        val elegido = remember(tick) { AdministradoresIa.seleccionado(ctx, repo.id) }
        val guardada = remember(tick) {
            BovedaProveedores.enmascarada(ctx, repo.id) }
        Placa43(Modifier.fillMaxWidth()) { Column(
            verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoIndustrial55(Icons.Filled.SmartToy, 46)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(repo.nombre.uppercase(), color = Crema42,
                        fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
                        maxLines = 1)
                    Text("${repo.tipo} · ${repo.urlBase}", color = Suave43,
                        fontSize = 10.sp, maxLines = 2)
                    Text("${InstalacionFreellmapiCore.etiquetaEstado62(estado)} · " +
                        "${modelos.size} MODELOS" +
                        if (elegido.isNotBlank()) " · ELEGIDO: $elegido" else "",
                        color = Ambar41, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold)
                    val det71 = remember(tick) {
                        AdministradorUniversalIa.detectar71(repo.urlBase) }
                    det71?.let { d ->
                        Text(d.proveedor.uppercase() + " · " +
                            d.tecnologia.etiqueta.uppercase() + " · " +
                            d.tipoRecurso,
                            color = Suave43, fontSize = 10.sp)
                        Text("RUNTIME: " + d.runtimeNecesario +
                            " · LICENCIA: " + d.licencia.uppercase(),
                            color = Suave43, fontSize = 10.sp)
                        val ad = AdministradorUniversalIa.adaptadorDe(d.tecnologia)
                        if (ad != null && !ad.runtimeEnApk) Text(
                            "PRÓXIMAMENTE · " + ad.motivoProximamente,
                            color = Rojo43, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold)
                    }
                    val causa69 = remember(tick) {
                        AdministradoresIa.mensaje69(ctx, repo.id) }
                    if (causa69.isNotBlank()) Text(causa69,
                        color = if (modelos.isEmpty()) Rojo43 else Verde43,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Chip43(if (repoAbierto == repo.id) "CERRAR" else "VER",
                    elegido = repoAbierto == repo.id) {
                    repoAbierto = if (repoAbierto == repo.id) null else repo.id
                    claveRepo = "" }
            }
            if (repoAbierto == repo.id) {
                Campo52(claveRepo, { claveRepo = it },
                    "CLAVE DEL SERVIDOR (SI LA PIDE)", secreto = true)
                // Fase 103: orden de botones del repositorio:
                // Iniciar, Pausar, Reanudar, Detener, Guardar;
                // Guardar Clave, Probar, Verificar, Elegir
                // Todos, Eliminar.
                Botones52(listOf(
                    "INICIAR" to {
                        if (ocupado == null) {
                            ocupado = repo.id
                            mensaje = "INICIANDO ${repo.nombre.uppercase()}…"
                            alcance.launch {
                                mensaje = withContext(Dispatchers.IO) {
                                    AdministradorUniversalIa.controlarRuntime71(
                                        ctx, repo, "INICIAR") }
                                ocupado = null; tick++
                            }
                        } },
                    "PAUSAR" to {
                        mensaje = AdministradorUniversalIa.controlarRuntime71(
                            ctx, repo, "PAUSAR"); tick++ },
                    "REANUDAR" to {
                        if (ocupado == null) {
                            ocupado = repo.id
                            alcance.launch {
                                mensaje = withContext(Dispatchers.IO) {
                                    AdministradorUniversalIa.controlarRuntime71(
                                        ctx, repo, "REANUDAR") }
                                ocupado = null; tick++
                            }
                        } },
                    "DETENER" to {
                        mensaje = AdministradorUniversalIa.controlarRuntime71(
                            ctx, repo, "DETENER"); tick++ },
                    "GUARDAR" to {
                        AdministradoresIa.guardarRepositorio(ctx, repo)
                        AdministradorUniversalIa.guardarManifiesto71(ctx, repo.id,
                            org.json.JSONObject()
                                .put("repoId", repo.id)
                                .put("nombre", repo.nombre)
                                .put("url", repo.urlBase)
                                .put("tipo", repo.tipo)
                                .put("modeloElegido", elegido)
                                .put("estado", estado))
                        tick++
                        mensaje = "GUARDADO: REPOSITORIO, MODELO " +
                            "ELEGIDO Y CONFIGURACION PERSISTIDOS" }
                ))
                Botones52(listOf(
                    "GUARDAR CLAVE" to {
                        if (claveRepo.isNotBlank()) {
                            BovedaProveedores.guardar(ctx, repo.id, claveRepo)
                            claveRepo = ""; tick++
                            mensaje = "CLAVE GUARDADA CIFRADA (INDIVIDUAL)"
                        } else mensaje = "ESCRIBE LA CLAVE PRIMERO" },
                    "PROBAR MODELO" to {
                        if (ocupado == null) {
                            ocupado = repo.id
                            alcance.launch {
                                mensaje = withContext(Dispatchers.IO) {
                                    AdministradoresIa.probarModeloRepo(ctx, repo, elegido) }
                                ocupado = null; tick++
                            }
                        } },
                    (if (ocupado == repo.id) "VERIFICANDO…"
                     else "VERIFICAR / ACTUALIZAR MODELOS") to {
                        if (ocupado == null) {
                            ocupado = repo.id
                            alcance.launch {
                                mensaje = withContext(Dispatchers.IO) {
                                    Conexion82.conectarAutomatico82(ctx, repo) }
                                ocupado = null; tick++
                            }
                        } },
                    "ELEGIR TODOS" to {
                        val n = AdministradoresIa.elegirTodos(
                            ctx, repo.id, modelos)
                        tick++
                        val verificados = AdministradoresIa
                            .elegidosTodos(ctx, repo.id).size
                        mensaje = if (n > 0 && verificados == n)
                            "ELEGIDOS TODOS: $verificados DE $n " +
                                "MODELOS SELECCIONADOS Y VERIFICADOS"
                        else "SIN MODELOS TODAVIA: VERIFICA " +
                            "PRIMERO PARA TRAER EL CATALOGO" },
                    "ELIMINAR REPOSITORIO" to {
                        AdministradoresIa.borrarRepositorio(ctx, repo.id)
                        AdministradorUniversalIa.borrarManifiesto71(ctx, repo.id)
                        repoAbierto = null; tick++
                        mensaje = "REPOSITORIO ELIMINADO; LOS MODELOS " +
                            "INSTALADOS NO SE BORRAN SIN TU ORDEN" }
                ))
                // Fase 112: ELEGIDO visible con conteo y
                // nombre dentro de su propio contorno, siempre
                // a la vista encima de la rejilla de modelos.
                val elegidosSet = AdministradoresIa
                    .elegidosTodos(ctx, repo.id)
                val conteoElegidos = maxOf(elegidosSet.size,
                    if (elegido.isNotBlank()) 1 else 0)
                Placa43(Modifier.fillMaxWidth()) { Column(
                    verticalArrangement =
                        Arrangement.spacedBy(3.dp)) {
                    Text("ELEGIDOS: $conteoElegidos DE " +
                        "${modelos.size} MODELOS",
                        color = Verde43, fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text(if (elegido.isNotBlank())
                        "ELEGIDO: $elegido"
                        else "ELEGIDO: SIN ELEGIR TODAVIA",
                        color = Crema42, fontSize = 13.sp,
                        fontWeight = FontWeight.Bold, maxLines = 2)
                } }
                // Fase 110: modelos en tres columnas uniformes
                // con su boton ELEGIR, sin huecos. Fase 112:
                // cada modelo en su contorno con su numero,
                // su nombre y ELEGIDO visible si esta elegido;
                // el boton ELEGIR lleva su propio contorno y
                // va al 80% del ancho de la celda, mas chico.
                // Fase 116: limitar lo visible por partes.
                // Componer los 369 modelos a la vez cerraba
                // la app y disparaba la memoria; se pintan
                // 30 y se cargan mas por partes, con la
                // seleccion guardada intacta.
                var visiblesModelos116 by remember(repo.id) {
                    mutableStateOf(30) }
                val modelosVisibles116 =
                    modelos.take(visiblesModelos116)
                modelosVisibles116.chunked(3).forEach { fila ->
                    Row(Modifier.height(
                        androidx.compose.foundation.layout.IntrinsicSize.Max),
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)) {
                        fila.forEach { m ->
                            val esElegido = elegido == m.id ||
                                m.id in elegidosSet
                            Placa43(Modifier.weight(1f)
                                .fillMaxHeight()) { Column(
                                Modifier.fillMaxHeight(),
                                verticalArrangement =
                                    Arrangement.SpaceBetween,
                                horizontalAlignment =
                                    Alignment.CenterHorizontally) {
                                Text("${modelosVisibles116
                                    .indexOf(m) + 1} DE " +
                                    "${modelos.size}",
                                    color = Suave43,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold)
                                Text(m.id, color = Crema42,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2)
                                if (esElegido) Text("ELEGIDO ✓",
                                    color = Verde43,
                                    fontSize = 11.sp,
                                    fontWeight =
                                        FontWeight.ExtraBold)
                                Chip43("ELEGIR",
                                    elegido = esElegido,
                                    modifier = Modifier
                                        .fillMaxWidth(0.8f)) {
                                    AdministradoresIa.seleccionar(
                                        ctx, repo.id, m.id); tick++ }
                            } }
                        }
                        repeat(3 - fila.size) {
                            Spacer(Modifier.weight(1f)) }
                    }
                }
                if (modelosVisibles116.size < modelos.size)
                    Boton43("VER MÁS MODELOS (" +
                        modelosVisibles116.size + " DE " +
                        modelos.size + ")") {
                        visiblesModelos116 += 30 }
                else if (modelos.size > 30)
                    Boton43("MOSTRAR MENOS MODELOS") {
                        visiblesModelos116 = 30 }
                modelos.forEach { m ->
                    if (elegido == m.id) Botones52(listOf(
                        "MODELO PRINCIPAL" to {
                            AdministradoresIa.fijarPrincipal(ctx, "${repo.id}|${m.id}")
                            tick++; mensaje = "PRINCIPAL: ${m.id}" },
                        "MODELO DE RESPALDO" to {
                            AdministradoresIa.fijarRespaldo(ctx, "${repo.id}|${m.id}")
                            tick++; mensaje = "RESPALDO: ${m.id}" }
                    ))
                }
                if (guardada != null) Text("CLAVE GUARDADA $guardada",
                    color = Suave43, fontSize = 10.sp)
            }
        } }
    }
}

/** Fase 70: control de cancelacion real de la descarga.
 *  Cancelar marca la bandera y desconecta la conexion, para
 *  que la lectura bloqueante se corte al momento y no siga
 *  descargando en segundo plano como antes. */
class ControlDescarga58 {
    @Volatile var cancelada: Boolean = false
        private set
    @Volatile var conexion: HttpURLConnection? = null
    fun cancelar() {
        cancelada = true
        runCatching { conexion?.disconnect() }
    }
}

/** Descarga GGUF real con reanudacion Range, progreso,
 *  SHA-256 calculado en el flujo (sin releer gigas al final
 *  cuando empieza de cero) y cancelacion de verdad.
 *  Cancelar conserva el parcial para reanudar al reintentar. */
fun descargarGguf58(repo: String, archivo: String, destino: File,
                    control: ControlDescarga58 = ControlDescarga58(),
                    alProgreso: (Int) -> Unit): String {
    val parcial = File(destino.parentFile, destino.name + ".parcial")
    val url = "https://huggingface.co/$repo/resolve/main/" +
        archivo.split("/").joinToString("/") {
            URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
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
        if (control.cancelada) return "DESCARGA CANCELADA; " +
            "EL PARCIAL SE REANUDA AL REINTENTAR"
        if (codigo !in 200..299) {
            return "ERROR HTTP $codigo AL DESCARGAR (¿MODELO CON CONDICIONES?)"
        }
        val reanuda = codigo == 206 && ya > 0
        val total = (if (reanuda) ya else 0L) +
            con.contentLengthLong.coerceAtLeast(0L)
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
        if (control.cancelada) return "DESCARGA CANCELADA; " +
            "EL PARCIAL SE REANUDA AL REINTENTAR"
        if (total > 0 && hecho < total)
            return "DESCARGA INCOMPLETA: REINTENTA Y SE REANUDA"
        if (destino.exists()) destino.delete()
        if (!parcial.renameTo(destino))
            return "NO SE PUDO GUARDAR EL MODELO"
        val sha = digest?.digest()
            ?.joinToString("") { "%02x".format(it) }
            ?: AdministradoresIa.sha256(destino)
        "MODELO DESCARGADO · SHA-256 " + sha.take(16) + "… · " +
            "EJECUCION PRÓXIMAMENTE (MOTOR LOCAL)"
    } catch (e: Exception) {
        if (control.cancelada) "DESCARGA CANCELADA; " +
            "EL PARCIAL SE REANUDA AL REINTENTAR"
        else "DESCARGA INTERRUMPIDA (${e.javaClass.simpleName}): " +
            "REINTENTA Y SE REANUDA"
    } finally {
        runCatching { con?.disconnect() }
        control.conexion = null
    }
}
