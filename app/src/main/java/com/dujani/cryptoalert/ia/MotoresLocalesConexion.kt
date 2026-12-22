// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert.ia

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
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import android.content.Context
import android.net.Uri
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.TensorInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import org.nehuatl.llamacpp.LlamaHelper
import org.pytorch.executorch.EValue
import org.pytorch.executorch.Module
import org.pytorch.executorch.Tensor
import java.io.File
import java.net.URL
import java.net.URLEncoder
import java.nio.FloatBuffer
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * Fase 82: motores locales reales dentro de la APK y conexion
 * automatica de cualquier repositorio que agregue Dujani.
 *
 * Integrado de verdad (codigo + librerias nativas ARM64 en la APK):
 * - llama.cpp (io.github.ljcamargo:llamacpp-kotlin 0.5.3, MIT):
 *   carga GGUF e infiere texto en el telefono.
 * - ONNX Runtime (com.microsoft.onnxruntime:onnxruntime-android
 *   1.32.0, oficial Microsoft): crea sesion .onnx y ejecuta forward
 *   real con las entradas que declare el modelo.
 * - ExecuTorch (org.pytorch:executorch-android 1.5.1, oficial
 *   PyTorch): carga .pte y ejecuta forward real.
 * - MLC LLM: no existe AAR oficial; su runtime se compila por
 *   modelo con TVM/NDK/Rust y cada modelo lleva su .so compilada
 *   para el chip. Sin eso no se finge: queda PRÓXIMAMENTE con el
 *   motivo exacto. Los modelos GGUF equivalentes si corren aqui
 *   con llama.cpp.
 *
 * Conexion automatica al agregar: detectar, autenticar solo
 * (flujo tipo FreeLLMAPI /api/auth/... en cualquier servidor que lo
 * ofrezca, credenciales generadas guardadas cifradas), conectar,
 * traer modelos y descargar el archivo de modelo compatible mas
 * ligero cuando el repositorio es de modelos (Hugging Face,
 * GitHub con assets, archivo directo), instalandolo dentro de la
 * app y probando su runtime. Reintenta antes de declarar error.
 * Un repositorio de codigo sin servidor ni modelo (p. ej. un
 * instalador Python para computadora) se declara NO COMPATIBLE
 * con la causa, sin inventar conexion.
 */
object Motores82 {

    fun formatoDe(nombre: String): String =
        nombre.substringAfterLast(".", "").uppercase()

    fun runtimePara(formato: String): String = when (formato) {
        "GGUF" -> "LLAMA.CPP"
        "ONNX" -> "ONNX RUNTIME"
        "PTE" -> "EXECUTORCH"
        else -> ""
    }

    /** Prueba real de carga + inferencia del archivo local segun
     *  su formato. Devuelve el resultado medido o la causa real. */
    fun probarLocal82(ctx: Context, archivo: File,
                      prompt: String = "Di OK"): String {
        if (!archivo.exists() || archivo.length() == 0L)
            return "ARCHIVO NO ENCONTRADO O VACIO: ${archivo.name}"
        val inicio = System.currentTimeMillis()
        return try {
            val texto = when (formatoDe(archivo.name)) {
                "GGUF" -> inferirGguf82(ctx, archivo, prompt)
                "ONNX" -> inferirOnnx82(archivo)
                "PTE" -> inferirPte82(archivo)
                else -> return "FORMATO ${formatoDe(archivo.name)} " +
                    "SIN RUNTIME LOCAL: GGUF=LLAMA.CPP, " +
                    "ONNX=ONNX RUNTIME, PTE=EXECUTORCH"
            }
            texto + " · " + (System.currentTimeMillis() - inicio) +
                " MS · INFERENCIA LOCAL REAL"
        } catch (e: Exception) {
            "ERROR DEL RUNTIME ${runtimePara(formatoDe(archivo.name))}" +
                " (${e.javaClass.simpleName}): " +
                (e.message ?: "sin detalle").take(200)
        }
    }

    /** llama.cpp real: carga el GGUF y genera texto. Bloqueante;
     *  llamar fuera del hilo principal. */
    fun inferirGguf82(ctx: Context, archivo: File,
                      prompt: String): String {
        val alcance = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val flujo = MutableSharedFlow<LlamaHelper.LLMEvent>(
            extraBufferCapacity = 256)
        val ayudante = LlamaHelper(ctx.contentResolver, alcance, flujo)
        val resultado = AtomicReference<String?>(null)
        val cerrojo = CountDownLatch(1)
        val acumulado = StringBuilder()
        alcance.launch {
            flujo.collect { evento ->
                when (evento) {
                    is LlamaHelper.LLMEvent.Ongoing ->
                        acumulado.append(evento.word)
                    is LlamaHelper.LLMEvent.Done -> {
                        resultado.set(evento.fullText.ifBlank {
                            acumulado.toString() })
                        cerrojo.countDown()
                    }
                    is LlamaHelper.LLMEvent.Error -> {
                        resultado.set("ERROR LLAMA.CPP: " +
                            evento.message.take(200))
                        cerrojo.countDown()
                    }
                    else -> Unit
                }
            }
        }
        val cargado = CountDownLatch(1)
        val falloCarga = AtomicReference<String?>(null)
        ayudante.load(
            path = Uri.fromFile(archivo).toString(),
            contextLength = 2048,
            loaded = { cargado.countDown() },
            failed = { motivo ->
                falloCarga.set(motivo); cargado.countDown() })
        if (!cargado.await(180, TimeUnit.SECONDS)) {
            ayudante.release()
            return "LLAMA.CPP TARDO DEMASIADO CARGANDO EL GGUF"
        }
        falloCarga.get()?.let {
            ayudante.release()
            return "ERROR LLAMA.CPP AL CARGAR: " + it.take(200)
        }
        ayudante.predict(prompt)
        val termino = cerrojo.await(300, TimeUnit.SECONDS)
        ayudante.release()
        if (!termino) return "LLAMA.CPP SIN TERMINAR EN 300 S" +
            acumulado.toString().take(200)
                .let { if (it.isBlank()) "" else " · PARCIAL: $it" }
        val texto = resultado.get().orEmpty().trim()
        return if (texto.isBlank())
            "LLAMA.CPP CARGO EL GGUF Y GENERO SIN TEXTO UTILIZABLE"
        else texto
    }

    /** ONNX Runtime real: sesion + forward con entradas en cero de
     *  la forma que declare el modelo (dimensiones dinamicas = 1).
     *  Un .onnx generico no es un chat: se reporta la salida real
     *  medida, sin fingir respuesta de texto. */
    fun inferirOnnx82(archivo: File): String {
        val entorno = OrtEnvironment.getEnvironment()
        entorno.createSession(archivo.absolutePath).use { sesion ->
            val entradas = mutableMapOf<String, OnnxTensor>()
            try {
                for ((nombre, info) in sesion.inputInfo) {
                    val tensorInfo = info.info as? TensorInfo
                        ?: continue
                    val forma = tensorInfo.shape.map {
                        if (it <= 0) 1L else it }.toLongArray()
                    val total = forma.fold(1L) { a, b -> a * b }
                        .coerceAtMost(4_000_000L).toInt()
                    entradas[nombre] = OnnxTensor.createTensor(
                        entorno,
                        FloatBuffer.wrap(FloatArray(total)),
                        forma)
                }
                if (entradas.isEmpty())
                    return "ONNX RUNTIME CARGO EL MODELO PERO NO " +
                        "DECLARA ENTRADAS DE TENSOR UTILIZABLES"
                sesion.run(entradas).use { salida ->
                    val resumen = salida.joinToString(" · ") { e ->
                        val valor = runCatching { e.value.value }
                            .getOrNull()
                        e.key + "=" + resumirSalida82(valor)
                    }
                    return "ONNX RUNTIME EJECUTO FORWARD REAL · " +
                        resumen.take(300)
                }
            } finally {
                entradas.values.forEach { runCatching { it.close() } }
            }
        }
    }

    private fun resumirSalida82(valor: Any?): String = when (valor) {
        is FloatArray -> "float[${valor.size}] " +
            valor.take(4).joinToString(",") { "%.4f".format(it) }
        is Array<*> -> "array[${valor.size}] " +
            resumirSalida82(valor.firstOrNull())
        is LongArray -> "long[${valor.size}] " +
            valor.take(4).joinToString(",")
        null -> "sin valor"
        else -> valor.toString().take(80)
    }

    /** ExecuTorch real: carga el .pte y ejecuta forward. Si el
     *  modelo exige entradas concretas, el error real del runtime
     *  se muestra tal cual. */
    fun inferirPte82(archivo: File): String {
        val modulo = Module.load(archivo.absolutePath)
        try {
            val entrada = EValue.from(
                Tensor.fromBlob(floatArrayOf(0f), longArrayOf(1)))
            val salida = modulo.forward(entrada)
            val resumen = salida.joinToString(" · ") { e ->
                runCatching {
                    if (e.isTensor) {
                        val datos = e.toTensor().dataAsFloatArray
                        "float[${datos.size}] " + datos.take(4)
                            .joinToString(",") { "%.4f".format(it) }
                    } else e.toString().take(80)
                }.getOrDefault("salida no legible")
            }
            return "EXECUTORCH EJECUTO FORWARD REAL · " +
                resumen.take(300)
        } finally {
            runCatching { modulo.destroy() }
        }
    }
}

/** Conexion automatica de cualquier repositorio agregado. */
object Conexion82 {

    /** Al agregar (o verificar) un repositorio: autentica solo,
     *  conecta, trae modelos y descarga lo necesario. Reintenta
     *  la conexion de servidores antes de declarar error. */
    fun conectarAutomatico82(ctx: Context,
                             repo: AdministradoresIa.Repositorio58): String {
        val det = AdministradorUniversalIa.detectar71(repo.urlBase)
        val tecnologia = det?.tecnologia
        return try {
            when (tecnologia) {
                AdministradorUniversalIa.Tecnologia71.HUGGING_FACE ->
                    conectarHuggingFace82(ctx, repo)
                AdministradorUniversalIa.Tecnologia71.GITHUB_CODIGO,
                AdministradorUniversalIa.Tecnologia71.LLAMA_CPP,
                AdministradorUniversalIa.Tecnologia71.EXECUTORCH,
                AdministradorUniversalIa.Tecnologia71.MLC_LLM,
                AdministradorUniversalIa.Tecnologia71.ONNX_RUNTIME ->
                    if (esArchivoModelo82(repo.urlBase))
                        descargarYProbar82(ctx, repo, repo.urlBase,
                            repo.urlBase.substringAfterLast("/"))
                    else conectarGitHub82(ctx, repo)
                AdministradorUniversalIa.Tecnologia71.OLLAMA ->
                    conectarServidor82(ctx, repo, esOllama = true)
                else -> conectarServidor82(ctx, repo, esOllama = false)
            }
        } catch (e: Exception) {
            AdministradoresIa.fijarEstado(ctx, repo.id, AdministradoresIa.Estado58.ERROR)
            "CONEXION AUTOMATICA SIN ALCANCE " +
                "(${e.javaClass.simpleName}): " +
                (e.message ?: "").take(160)
        }
    }

    fun esArchivoModelo82(url: String): Boolean {
        val ruta = runCatching { URL(url).path.lowercase() }
            .getOrDefault(url.lowercase())
        return listOf(".gguf", ".onnx", ".pte").any { ruta.endsWith(it) }
    }

    /** Servidor (FreeLLMAPI integrado o externo, OpenAI-compatible,
     *  Ollama o desconocido): prueba, si pide autenticacion intenta
     *  el flujo automatico tipo FreeLLMAPI, y reintenta. */
    private fun conectarServidor82(ctx: Context,
                                   repo: AdministradoresIa.Repositorio58,
                                   esOllama: Boolean): String {
        var ultimo = ""
        repeat(3) { intento ->
            ultimo = if (esOllama)
                AdministradorUniversalIa.analizarRemoto71(ctx, repo)
            else AdministradoresIa.activarRepo62(ctx, repo)
            if (AdministradoresIa.catalogo(ctx, repo.id).isNotEmpty())
                return "CONECTADO AUTOMATICAMENTE · $ultimo"
            // Autenticacion automatica en cualquier servidor que
            // ofrezca el flujo /api/auth/... (como FreeLLMAPI).
            val clave = autenticacionAutomatica82(ctx, repo)
            if (clave != null) {
                BovedaProveedores.guardar(ctx, repo.id, clave)
                ultimo = AdministradoresIa.activarRepo62(ctx, repo)
                if (AdministradoresIa.catalogo(ctx, repo.id).isNotEmpty())
                    return "AUTENTICADO Y CONECTADO " +
                        "AUTOMATICAMENTE · $ultimo"
            }
            if (intento < 2) Thread.sleep(2000L * (intento + 1))
        }
        // Ultimo recurso honesto: quiza es Ollama sin declarar.
        if (!esOllama) {
            val ollama = AdministradorUniversalIa.analizarRemoto71(ctx,
                repo.copy(urlBase = repo.urlBase.trimEnd('/')))
            if ("OLLAMA REAL" in ollama) return ollama
        }
        return ultimo.ifBlank { "SIN CONEXION TRAS REINTENTAR" }
    }

    /** Flujo FreeLLMAPI generalizado a cualquier servidor:
     *  /api/auth/status -> setup (primer uso, credenciales
     *  generadas y guardadas cifradas ANTES de crear la cuenta)
     *  o login -> /api/settings/api-key. Null si el servidor no
     *  ofrece ese flujo; nunca se inventa una clave. */
    fun autenticacionAutomatica82(ctx: Context,
                                  repo: AdministradoresIa.Repositorio58): String? {
        val base = if (repo.tipo == "FREELLMAPI" &&
            "127.0.0.1" in repo.urlBase) MotorInterno.BASE78
            else repo.urlBase.trimEnd('/')
        val estado = runCatching {
            AdministradoresIa.http58("$base/api/auth/status") }.getOrNull()
            ?: return null
        if (estado.codigo !in 200..299) return null
        val needsSetup = runCatching {
            JSONObject(estado.cuerpo).optBoolean("needsSetup", false)
        }.getOrDefault(false)
        val idEmail = repo.id + "-auth-email"
        val idPass = repo.id + "-auth-pass"
        var email = BovedaProveedores.leer(ctx, idEmail).orEmpty()
        var pass = BovedaProveedores.leer(ctx, idPass).orEmpty()
        if (email.isBlank() || pass.isBlank()) {
            if (!needsSetup) return null
            email = "dujani@example.com"
            pass = MotorInterno.generarPassword81()
            BovedaProveedores.guardar(ctx, idEmail, email)
            BovedaProveedores.guardar(ctx, idPass, pass)
        }
        val cuerpo = JSONObject().put("email", email)
            .put("password", pass).toString()
        val ruta = if (needsSetup) "/api/auth/setup"
            else "/api/auth/login"
        val auth = runCatching {
            AdministradoresIa.http58(base + ruta, "POST", cuerpo) }
            .getOrNull() ?: return null
        if (auth.codigo !in 200..299) return null
        val token = MotorInterno.extraerToken81(auth.cuerpo)
            ?: return null
        val clave = runCatching {
            AdministradoresIa.http58("$base/api/settings/api-key",
                cabeceras = mapOf("Authorization" to "Bearer $token"))
        }.getOrNull() ?: return null
        if (clave.codigo !in 200..299) return null
        return MotorInterno.extraerApiKey81(clave.cuerpo)
    }

    /** Hugging Face: analiza y descarga automaticamente el
     *  archivo de modelo compatible mas ligero, lo instala dentro
     *  de la app y prueba su runtime local. */
    private fun conectarHuggingFace82(ctx: Context,
                                      repo: AdministradoresIa.Repositorio58): String {
        val analisis = AdministradorUniversalIa.analizarRemoto71(ctx, repo)
        val id = URL(repo.urlBase).path.trim('/')
        val r = AdministradoresIa.http58(
            "https://huggingface.co/api/models/" +
            id.split("/").joinToString("/") {
                URLEncoder.encode(it, "UTF-8") } + "?blobs=true")
        if (r.codigo !in 200..299)
            return "$analisis · SIN LISTA DE ARCHIVOS (HTTP ${r.codigo})"
        val hermanos = JSONObject(r.cuerpo).optJSONArray("siblings")
            ?: return "$analisis · SIN ARCHIVOS"
        val candidatos = mutableListOf<Pair<String, Long>>()
        for (i in 0 until hermanos.length()) {
            val h = hermanos.optJSONObject(i) ?: continue
            val nombre = h.optString("rfilename")
            if (esArchivoModelo82(nombre))
                candidatos += nombre to h.optLong("size", Long.MAX_VALUE)
        }
        val elegido = elegirMasLigero82(candidatos)
            ?: return "$analisis · SIN ARCHIVO GGUF/ONNX/PTE " +
                "DESCARGABLE EN ESTE REPOSITORIO"
        val url = "https://huggingface.co/$id/resolve/main/" +
            elegido.first.split("/").joinToString("/") {
                URLEncoder.encode(it, "UTF-8") }
        return analisis + " · " + descargarYProbar82(ctx, repo, url,
            elegido.first.substringAfterLast("/"))
    }

    /** GitHub: si el repositorio publica un archivo de modelo
     *  (release asset o archivo en el arbol) se descarga e instala
     *  solo; si es codigo/instalador sin servidor ni modelo, se
     *  declara NO COMPATIBLE con la causa real. */
    private fun conectarGitHub82(ctx: Context,
                                 repo: AdministradoresIa.Repositorio58): String {
        val analisis = AdministradorUniversalIa.analizarRemoto71(ctx, repo)
        val ruta = URL(repo.urlBase).path.trim('/')
        val candidatos = mutableListOf<Pair<String, Long>>()
        val urls = mutableMapOf<String, String>()
        // Assets de releases.
        runCatching {
            val r = AdministradoresIa.http58(
                "https://api.github.com/repos/$ruta/releases?per_page=5")
            if (r.codigo in 200..299) {
                val releases = JSONArray(r.cuerpo)
                for (i in 0 until releases.length()) {
                    val assets = releases.optJSONObject(i)
                        ?.optJSONArray("assets") ?: continue
                    for (j in 0 until assets.length()) {
                        val a = assets.optJSONObject(j) ?: continue
                        val nombre = a.optString("name")
                        if (esArchivoModelo82(nombre)) {
                            candidatos += nombre to
                                a.optLong("size", Long.MAX_VALUE)
                            urls[nombre] =
                                a.optString("browser_download_url")
                        }
                    }
                }
            }
        }
        // Archivos del arbol principal.
        if (candidatos.isEmpty()) runCatching {
            val r = AdministradoresIa.http58(
                "https://api.github.com/repos/$ruta/git/trees/HEAD" +
                "?recursive=1")
            if (r.codigo in 200..299) {
                val arbol = JSONObject(r.cuerpo).optJSONArray("tree")
                if (arbol != null) for (i in 0 until arbol.length()) {
                    val n = arbol.optJSONObject(i) ?: continue
                    val nombre = n.optString("path")
                    if (esArchivoModelo82(nombre)) {
                        val base = nombre.substringAfterLast("/")
                        candidatos += base to
                            n.optLong("size", Long.MAX_VALUE)
                        urls[base] = "https://raw.githubusercontent.com/" +
                            "$ruta/HEAD/$nombre"
                    }
                }
            }
        }
        val elegido = elegirMasLigero82(candidatos)
        if (elegido == null) {
            AdministradoresIa.fijarEstado(ctx, repo.id,
                AdministradoresIa.Estado58.NO_COMPATIBLE)
            val causa = "NO COMPATIBLE: ES CODIGO FUENTE SIN " +
                "SERVIDOR DE IA NI ARCHIVO DE MODELO " +
                "(GGUF/ONNX/PTE) QUE DESCARGAR; NO SE EJECUTAN " +
                "SCRIPTS REMOTOS. SI ES UN INSTALADOR PARA " +
                "COMPUTADORA (P. EJ. PYTHON + OLLAMA), EN EL " +
                "TELEFONO NO HAY SERVIDOR AL QUE CONECTARSE"
            AdministradoresIa.fijarMensaje69(ctx, repo.id, causa)
            return "$analisis · $causa"
        }
        return analisis + " · " + descargarYProbar82(ctx, repo,
            urls[elegido.first].orEmpty(), elegido.first)
    }

    /** El compatible mas ligero que quepa; null si ninguno. */
    fun elegirMasLigero82(
        candidatos: List<Pair<String, Long>>): Pair<String, Long>? =
        candidatos.filter { esArchivoModelo82(it.first) }
            .minByOrNull { it.second }

    private fun descargarYProbar82(ctx: Context,
                                   repo: AdministradoresIa.Repositorio58,
                                   url: String, nombre: String): String {
        if (url.isBlank()) return "SIN URL DE DESCARGA DEL MODELO"
        val seguro = AdministradorUniversalIa.nombreSeguro71(nombre)
        val destino = File(File(
            AdministradorUniversalIa.carpetaUniversal(ctx), "models"), seguro)
        val instalacion = if (destino.exists() && destino.length() > 0)
            "MODELO YA INSTALADO DENTRO DE LA APP"
        else AdministradorUniversalIa.instalarArchivoModelo71(ctx, url, nombre)
        if (!destino.exists())
            return "DESCARGA AUTOMATICA: $instalacion"
        AdministradoresIa.fijarEstado(ctx, repo.id, AdministradoresIa.Estado58.CONECTADO)
        val prueba = Motores82.probarLocal82(ctx, destino)
        val texto = "$instalacion · $prueba"
        AdministradoresIa.fijarMensaje69(ctx, repo.id, texto)
        return texto
    }
}
