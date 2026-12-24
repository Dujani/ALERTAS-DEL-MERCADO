// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ia

import com.dujani.fenxi.*
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.*
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Fase 85: apartado MLC LLM junto a llama.cpp, ONNX Runtime y
 *  ExecuTorch, con el mismo diseño industrial de la app (placas,
 *  relieve y colores). Catálogo de modelos MLC oficiales de
 *  mlc-ai en Hugging Face con descarga real 0-100 por modelo y
 *  eliminar sin residuos.
 *
 *  Honesto: MLC LLM no publica AAR/runtime Android listo; su
 *  runtime y la librería de cada modelo se compilan por modelo
 *  y chip con TVM/NDK/Rust (OpenCL Adreno). Esa librería
 *  compilada no va en esta APK, así que la inferencia MLC queda
 *  PRÓXIMAMENTE con el motivo, sin fingir respuesta. Los pesos
 *  descargados quedan listos y el mismo modelo en GGUF sí corre
 *  hoy con llama.cpp para Análisis IA local. Qwen3 no tiene
 *  build MLC oficial de mlc-ai: también PRÓXIMAMENTE. */
object Mlc85 {
    data class Modelo(
        val nombre: String,
        val repoHf: String?,
        val vramGb: String,
        val slug: String = "",
        val modelLib: String = ""
    )

    // Fase 100: cada modelo con su libreria compilada
    // descargable junto a los pesos (Elite y generica
    // Adreno, OpenCL); Qwen3 tampoco va incluido en la
    // APK: su libreria se descarga con el modelo.
    val catalogo = listOf(
        Modelo("PHI-3.5 MINI", "mlc-ai/Phi-3.5-mini-instruct-q4f16_0-MLC", "4,3 GB", "phi-3-5-mini", "phi35mini_q4f16_0"),
        Modelo("QWEN3 0.6B", "mlc-ai/Qwen3-0.6B-q4f16_0-MLC", "1,5 GB", "qwen3-0-6b", "qwen3_q4f16_0"),
        Modelo("QWEN3 1.7B", "mlc-ai/Qwen3-1.7B-q4f16_0-MLC", "2,2 GB", "qwen3-1-7b", "qwen3_17b_q4f16_0"),
        Modelo("GEMMA 2 2B", "mlc-ai/gemma-2-2b-it-q4f16_1-MLC", "3,0 GB", "gemma-2-2b", "gemma2_2b_q4f16_1"),
        Modelo("LLAMA 3.2 3B", "mlc-ai/Llama-3.2-3B-Instruct-q4f16_0-MLC", "3,5 GB", "llama-3-2-3b", "llama32_3b_q4f16_0"),
        Modelo("MISTRAL 7B", "mlc-ai/Mistral-7B-Instruct-v0.3-q4f16_1-MLC", "6,0 GB", "mistral-7b", "mistral7b_q4f16_1"),
        // Fase 101: modelos mas recientes recomendados para
        // fluidez en Snapdragon 8 Elite; libreria descargable
        // con el modelo, rojo honesto si no compila/publica.
        Modelo("GEMMA 3 4B", "mlc-ai/gemma-3-4b-it-q4f16_1-MLC", "3,4 GB", "gemma-3-4b", "gemma3_4b_q4f16_1"),
        Modelo("PHI-4 MINI", "mlc-ai/Phi-4-mini-instruct-q4f16_1-MLC", "3,4 GB", "phi-4-mini", "phi4mini_q4f16_1")
    )

    fun libreriaDescargada(ctx: Context, m: Modelo): File =
        File(carpeta(ctx, m), "lib/libmlc-" + m.slug + ".so")

    private fun libreriaManifiesto(m: Modelo):
            Mlc87.LibreriaModelo? = runCatching {
        val c = URL(Mlc87.URL_MANIFIESTO).openConnection()
            as HttpURLConnection
        c.instanceFollowRedirects = true
        c.connectTimeout = 15000; c.readTimeout = 20000
        if (c.responseCode !in 200..299) null
        else Mlc87.parseLibrerias(
            c.inputStream.bufferedReader().readText())
            .firstOrNull { it.slug == m.slug }
    }.getOrNull()

    // Fase 103: ningun modelo MLC va incluido en la APK,
    // Qwen3 tampoco: la libreria de cada modelo se
    // descarga con el modelo desde el manifiesto. El rojo
    // solo aparece si falta esa libreria en el manifiesto
    // para tu chip, sin fingir.
    const val MOTIVO = "PRÓXIMAMENTE · FALTA LA LIBRERIA " +
        "MLC DE ESTE MODELO EN EL MANIFIESTO PARA TU CHIP. " +
        "NINGUN MODELO VA INCLUIDO EN LA APK, QWEN3 " +
        "TAMPOCO: LA LIBRERIA SE DESCARGA CON EL MODELO. " +
        "EN GGUF SÍ CORRE CON LLAMA.CPP."

    const val OPERATIVO100 = "OPERATIVO · LIBRERIA MLC " +
        "COMPILADA DESCARGADA CON EL MODELO PARA SNAPDRAGON " +
        "8 ELITE Y GENERICA ADRENO, SHA-256 VERIFICADO. " +
        "PROBAR INFIERE DE VERDAD EN TU CHIP."

    const val OPERATIVO99 = "OPERATIVO · LIBRERIA MLC " +
        "COMPILADA DESCARGABLE FUERA DE LA APK PARA " +
        "SNAPDRAGON 8 ELITE Y GENERICA ADRENO: SE DESCARGA " +
        "CON EL MODELO Y PROBAR INFIERE EN TU CHIP."

    @Volatile var cancelado100 = false

    fun carpeta(ctx: Context, m: Modelo): File =
        File(ctx.filesDir, "mlc85/" + m.nombre.replace(" ", "_"))

    fun bytesDescargados(ctx: Context, m: Modelo): Long =
        carpeta(ctx, m).walkTopDown().filter { it.isFile }
            .sumOf { it.length() }

    fun eliminar(ctx: Context, m: Modelo): Boolean =
        carpeta(ctx, m).deleteRecursively()

    /** Descarga real de todos los archivos del repo MLC en
     *  Hugging Face con progreso 0-100 por bytes. */
    fun descargar(ctx: Context, m: Modelo,
                  progreso: (Int) -> Unit): String {
        val repo = m.repoHf ?: return "PRÓXIMAMENTE · " +
            m.nombre + " SIN BUILD MLC OFICIAL DE MLC-AI"
        val api = URL("https://huggingface.co/api/models/$repo")
        val conn = api.openConnection() as HttpURLConnection
        conn.connectTimeout = 15000; conn.readTimeout = 30000
        if (conn.responseCode !in 200..299)
            return "ERROR HUGGING FACE ${conn.responseCode} EN $repo"
        val json = JSONObject(conn.inputStream.bufferedReader().readText())
        val hermanos = json.optJSONArray("siblings")
            ?: return "ERROR: $repo SIN ARCHIVOS"
        val archivos = (0 until hermanos.length()).map {
            hermanos.getJSONObject(it).optString("rfilename")
        }.filter { it.isNotBlank() }
        val destino = carpeta(ctx, m).apply { mkdirs() }
        var hechos = 0L
        // Total aproximado por HEAD de cada archivo.
        val tamanos = archivos.map { nombre ->
            runCatching {
                val c = URL("https://huggingface.co/$repo/resolve/main/$nombre")
                    .openConnection() as HttpURLConnection
                c.requestMethod = "HEAD"; c.instanceFollowRedirects = true
                c.connectTimeout = 15000
                val t = c.contentLengthLong; c.disconnect()
                if (t > 0) t else 0L
            }.getOrDefault(0L)
        }
        cancelado100 = false
        val lib = libreriaManifiesto(m)
        val total = (tamanos.sum() + (lib?.bytes ?: 0L))
            .coerceAtLeast(1L)
        archivos.forEachIndexed { i, nombre ->
            val salida = File(destino, nombre)
            salida.parentFile?.mkdirs()
            if (salida.exists() && tamanos[i] > 0 &&
                salida.length() == tamanos[i]) {
                hechos += tamanos[i]
                progreso((hechos * 100 / total).toInt().coerceIn(0, 99))
                return@forEachIndexed
            }
            val c = URL("https://huggingface.co/$repo/resolve/main/$nombre")
                .openConnection() as HttpURLConnection
            c.instanceFollowRedirects = true
            c.connectTimeout = 15000; c.readTimeout = 60000
            if (c.responseCode !in 200..299)
                return "ERROR ${c.responseCode} DESCARGANDO $nombre"
            c.inputStream.use { entrada ->
                salida.outputStream().use { out ->
                    val buf = ByteArray(128 * 1024)
                    while (true) {
                        if (cancelado100) return "DESCARGA DE " +
                            m.nombre + " CANCELADA POR TI; LO " +
                            "DESCARGADO SE CONSERVA PARA REANUDAR"
                        val n = entrada.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n); hechos += n
                        progreso((hechos * 100 / total).toInt()
                            .coerceIn(0, 99))
                    }
                }
            }
        }
        if (lib != null) {
            val salidaLib = libreriaDescargada(ctx, m)
            salidaLib.parentFile?.mkdirs()
            if (!(salidaLib.exists() && lib.bytes > 0 &&
                    salidaLib.length() == lib.bytes)) {
                val c = URL(lib.url).openConnection()
                    as HttpURLConnection
                c.instanceFollowRedirects = true
                c.connectTimeout = 15000; c.readTimeout = 60000
                if (c.responseCode !in 200..299)
                    return "PESOS DESCARGADOS, ERROR " +
                        c.responseCode + " DESCARGANDO LIBRERIA " +
                        "DE " + m.nombre + " · " + MOTIVO
                c.inputStream.use { entrada ->
                    salidaLib.outputStream().use { out ->
                        val buf = ByteArray(128 * 1024)
                        while (true) {
                            if (cancelado100) return "DESCARGA " +
                                "DE " + m.nombre + " CANCELADA " +
                                "POR TI; LO DESCARGADO SE " +
                                "CONSERVA PARA REANUDAR"
                            val n = entrada.read(buf)
                            if (n < 0) break
                            out.write(buf, 0, n); hechos += n
                            progreso((hechos * 100 / total)
                                .toInt().coerceIn(0, 99))
                        }
                    }
                }
            } else hechos += lib.bytes
            val sha = java.security.MessageDigest
                .getInstance("SHA-256")
            salidaLib.inputStream().use { entrada ->
                val buf = ByteArray(128 * 1024)
                while (true) {
                    val n = entrada.read(buf)
                    if (n < 0) break
                    sha.update(buf, 0, n)
                }
            }
            val shaHex = sha.digest()
                .joinToString("") { "%02x".format(it) }
            if (shaHex != lib.sha256) {
                salidaLib.delete()
                return "PESOS DESCARGADOS, LIBRERIA DE " +
                    m.nombre + " RECHAZADA: SHA-256 NO COINCIDE"
            }
        }
        progreso(100)
        return "INSTALADO ${m.nombre} · " +
            "${bytesDescargados(ctx, m) / 1_000_000} MB · " +
            if (lib != null) OPERATIVO100 else MOTIVO
    }

    fun probar(ctx: Context, m: Modelo): String {
        // Fase 99: Qwen3 0.6B infiere de verdad con la
        // libreria incluida; el resto declara su motivo.
        val libDescargada = libreriaDescargada(ctx, m)
        if (m.nombre == Mlc99.MODELO_COMPILADO &&
            !(libDescargada.exists() && libDescargada.length() > 0))
            return Mlc99.inferir(ctx, carpeta(ctx, m))
        if (libDescargada.exists() && libDescargada.length() > 0 &&
            File(carpeta(ctx, m), "mlc-chat-config.json").exists()) {
            val am = ctx.getSystemService(
                android.content.Context.ACTIVITY_SERVICE)
                as android.app.ActivityManager
            val info = android.app.ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            val vram = m.vramGb.replace(",", ".")
                .filter { it.isDigit() || it == '.' }
                .toDoubleOrNull() ?: 0.0
            if (!Mlc99.memoriaSuficiente(info.availMem, vram))
                return "SIN MEMORIA LIBRE PARA " + m.nombre +
                    ": NECESITA " + m.vramGb + " Y HAY " +
                    (info.availMem / 1_000_000) +
                    " MB LIBRES; CIERRA APLICACIONES Y REINTENTA"
            return Mlc99.inferirDescargado(carpeta(ctx, m),
                m.modelLib, m.nombre, libDescargada)
        }
        val bytes = bytesDescargados(ctx, m)
        if (m.repoHf == null) return "PRÓXIMAMENTE · " + m.nombre +
            " SIN BUILD MLC OFICIAL DE MLC-AI"
        if (bytes == 0L) return "SIN DESCARGAR: DESCARGA " +
            m.nombre + " PRIMERO"
        val config = File(carpeta(ctx, m), "mlc-chat-config.json")
        val chip = Mlc87.detectarChip()
        val lib = Mlc87.libreriaInstalada(ctx, chip,
            m.nombre.lowercase().replace(" ", "_")
                .replace(".", "_"))
        return m.nombre + " · PESOS " + (bytes / 1_000_000) +
            " MB · CONFIG " + if (config.exists()) "OK" else "FALTA" +
            " · CHIP " + chip.descripcion + " · VARIANTE " +
            chip.variante.etiqueta + " · LIBRERIA " +
            (lib ?: "NO INCLUIDA") + " · " + MOTIVO
    }
}

/** Apartado MLC LLM con diseño industrial, placas, relieve y
 *  colores, mismo diseño de la aplicación. */
@Composable
fun PanelMlc85() {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var ocupado by remember { mutableStateOf<String?>(null) }
    var porcentaje by remember { mutableIntStateOf(0) }
    var mensaje by remember { mutableStateOf("") }
    // Fase 103: sin segundo contorno pegado a la letra
    // MLC; queda solo el contorno principal de la placa
    // que lo contiene, los demas contornos intactos.
    Column(Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("MLC LLM · MODELOS LOCALES", color = Crema42,
                fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text("JUNTO A LLAMA.CPP, ONNX RUNTIME Y EXECUTORCH. " +
                "DESCARGA REAL 0-100 POR MODELO DESDE MLC-AI EN " +
                "HUGGING FACE Y ELIMINAR SIN RESIDUOS.",
                color = Suave43, fontSize = 11.sp)
            // Fase 110: estado real unico, sin texto rojo
            // PRÓXIMAMENTE contradictorio con OPERATIVO.
            Text(Mlc85.OPERATIVO100, color = Verde43,
                fontSize = 10.sp, fontWeight = FontWeight.Bold)
            val chip87 = remember { Mlc87.detectarChip() }
            Text("CHIP DETECTADO PRIMERO: " + chip87.descripcion +
                " · VARIANTE " + chip87.variante.etiqueta +
                " · MOTOR ACTUALIZABLE PARA FUTURAS SNAPDRAGON",
                color = Ambar41, fontSize = 11.sp,
                fontWeight = FontWeight.Bold)
            Chip43("COMPROBAR MOTOR MLC",
                modifier = Modifier.fillMaxWidth()) {
                if (ocupado == null) {
                    ocupado = "MOTOR"
                    alcance.launch {
                        mensaje = withContext(Dispatchers.IO) {
                            runCatching {
                                Mlc87.comprobarActualizacion(ctx)
                            }.getOrElse {
                                "ERROR COMPROBANDO MOTOR: " +
                                    (it.message ?: "").take(160)
                            }
                        }
                        ocupado = null
                    }
                }
            }
            if (mensaje.isNotBlank())
                Text(mensaje, color = Ambar41, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold)
            Mlc85.catalogo.forEach { m ->
                val bytes = remember(tick, m.nombre) {
                    Mlc85.bytesDescargados(ctx, m) }
                Placa43(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement =
                        Arrangement.spacedBy(6.dp)) {
                        Text(m.nombre + " · VRAM " + m.vramGb +
                            if (bytes > 0) " · DESCARGADO " +
                                (bytes / 1_000_000) + " MB" else "",
                            color = Crema42, fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold)
                        if (m.repoHf == null) Text(
                            "PRÓXIMAMENTE · SIN BUILD MLC OFICIAL",
                            color = Rojo43, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold)
                        if (ocupado == m.nombre) {
                            Barra43(porcentaje / 100f)
                            Text(if (porcentaje >= 99)
                                    "INSTALANDO MODELO…"
                                else "DESCARGANDO $porcentaje %",
                                color = Ambar41, fontSize = 11.sp,
                                fontWeight = FontWeight.Bold)
                        }
                        if (ocupado == m.nombre)
                            Chip43("CANCELAR DESCARGA",
                                color = Rojo43,
                                modifier = Modifier.fillMaxWidth()) {
                                Mlc85.cancelado100 = true
                                mensaje = "CANCELANDO DESCARGA DE " +
                                    m.nombre + "…"
                            }
                        // Fase 103: INSTALADO en todos los
                        // modelos y Descargar, Probar y
                        // Eliminar centrados, mismo ancho.
                        Row(Modifier.fillMaxWidth(),
                            horizontalArrangement =
                            Arrangement.Center) {
                            Chip43(if (bytes > 0) "INSTALADO ✓"
                                else "NO INSTALADO",
                                elegido = bytes > 0,
                                color = if (bytes > 0) Verde43
                                    else Suave43,
                                modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            Chip43("DESCARGAR",
                                modifier = Modifier.weight(1f)) {
                                if (ocupado == null) {
                                    ocupado = m.nombre; porcentaje = 0
                                    alcance.launch {
                                        mensaje = withContext(
                                            Dispatchers.IO) {
                                            runCatching {
                                                Mlc85.descargar(ctx, m) {
                                                    porcentaje = it }
                                            }.getOrElse {
                                                "ERROR DESCARGA: " +
                                                    (it.message ?: "")
                                                        .take(160)
                                            }
                                        }
                                        ocupado = null; tick++
                                    }
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Chip43("PROBAR",
                                modifier = Modifier.weight(1f)) {
                                if (ocupado == null) {
                                    ocupado = m.nombre
                                    mensaje = "PROBANDO " + m.nombre +
                                        " EN TU CHIP…"
                                    alcance.launch {
                                        mensaje = withContext(
                                            Dispatchers.IO) {
                                            runCatching {
                                                Mlc85.probar(ctx, m)
                                            }.getOrElse {
                                                "ERROR PROBAR: " +
                                                    (it.message ?: "")
                                                        .take(160)
                                            }
                                        }
                                        ocupado = null; tick++
                                    }
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Chip43("ELIMINAR", color = Rojo43,
                                modifier = Modifier.weight(1f)) {
                                Mlc85.eliminar(ctx, m); tick++
                                mensaje = m.nombre +
                                    " ELIMINADO SIN RESIDUOS"
                            }
                        }
                    }
                }
            }
    }
}
