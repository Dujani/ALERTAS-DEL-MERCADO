package com.dujani.cryptoalert

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipInputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Fase 54: fuentes descargables/subibles aplicadas a todas
 *  las letras. El archivo vive en filesDir/fuentes54 (solo en
 *  el telefono); Ajustes guarda nombre visible y archivo. */
object Fuentes54 {
    /** Typeface vigente para el texto dibujado en Canvas. */
    @Volatile var typefaceActual: Typeface? = null
    private var cacheClave = ""
    private var cacheFamilia: FontFamily? = null

    fun carpeta(ctx: Context): File =
        File(ctx.filesDir, "fuentes54").apply { mkdirs() }

    fun archivo(ctx: Context, nombreArchivo: String): File? {
        if (nombreArchivo.isBlank()) return null
        val f = File(carpeta(ctx), Fase54Core.nombreSeguro54(nombreArchivo))
        return f.takeIf { it.isFile && it.length() > 0 }
    }

    /** FontFamily de la fuente personalizada, o null si no hay. */
    fun familia(ctx: Context, nombreArchivo: String): FontFamily? {
        val f = archivo(ctx, nombreArchivo) ?: return null
        val clave = f.absolutePath + ":" + f.lastModified() + ":" + f.length()
        if (clave == cacheClave) return cacheFamilia
        val tf = runCatching { Typeface.createFromFile(f) }.getOrNull()
            ?: return null
        typefaceActual = tf
        cacheClave = clave
        cacheFamilia = FontFamily(tf)
        return cacheFamilia
    }

    /** Espejo en SharedPreferences para la puerta de seguridad
     *  (se compone antes de que el ViewModel cargue Ajustes). */
    fun espejo(ctx: Context, temaFuente: String, nombreArchivo: String) {
        ctx.getSharedPreferences("fuentes54", Context.MODE_PRIVATE).edit()
            .putString("tema_fuente", temaFuente)
            .putString("archivo", nombreArchivo).apply()
    }

    fun familiaEspejo(ctx: Context): FontFamily? {
        val p = ctx.getSharedPreferences("fuentes54", Context.MODE_PRIVATE)
        return if (p.getString("tema_fuente", "") == "PERSONALIZADA")
            familia(ctx, p.getString("archivo", "") ?: "") else null
    }

    private fun guardar(ctx: Context, nombreVisible: String,
                        nombreArchivo: String, bytes: ByteArray): File {
        require(Fase54Core.cabeceraFuente54(bytes)) {
            "EL ARCHIVO NO ES UNA FUENTE TTF/OTF VALIDA"
        }
        val destino = File(carpeta(ctx),
            Fase54Core.nombreSeguro54(nombreArchivo))
        destino.writeBytes(bytes)
        // Valida que Android la puede cargar antes de aplicarla.
        Typeface.createFromFile(destino)
        return destino
    }

    /** Descarga una fuente real de Google Fonts (TTF) y la guarda. */
    fun descargar(ctx: Context, nombre: String): Pair<String, String> {
        val css = leerUrl(Fase54Core.urlCss54(nombre))
            .toString(Charsets.UTF_8)
        val url = Fase54Core.urlFuente54(css)
            ?: error("GOOGLE FONTS NO DEVOLVIO LA FUENTE $nombre")
        val bytes = leerUrl(url)
        val archivo = Fase54Core.nombreSeguro54(
            nombre.replace(" ", "") + ".ttf")
        guardar(ctx, nombre, archivo, bytes)
        return nombre to archivo
    }

    private fun leerUrl(url: String): ByteArray {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15000; c.readTimeout = 30000
        // UA antiguo: Google Fonts sirve TTF (Android no lee woff2).
        c.setRequestProperty("User-Agent", "Mozilla/4.0")
        try {
            require(c.responseCode in 200..299) {
                "DESCARGA HTTP ${c.responseCode}"
            }
            val bytes = c.inputStream.use { it.readBytes() }
            require(bytes.size in 1..25_000_000) { "ARCHIVO DEMASIADO GRANDE" }
            return bytes
        } finally { c.disconnect() }
    }

    /** Sube TTF/OTF/TTC directo o un ZIP/comprimido con fuentes. */
    fun importar(ctx: Context, uri: Uri): Pair<String, String> {
        val nombreUri = uri.lastPathSegment ?: "fuente.ttf"
        val bytes = ctx.contentResolver.openInputStream(uri)?.use {
            it.readBytes()
        } ?: error("NO SE PUDO LEER EL ARCHIVO")
        require(bytes.size in 1..25_000_000) { "ARCHIVO DEMASIADO GRANDE" }
        if (Fase54Core.esZip54(nombreUri, bytes)) {
            val entradas = mutableListOf<Pair<String, ByteArray>>()
            ZipInputStream(bytes.inputStream()).use { zip ->
                var e = zip.nextEntry
                var total = 0
                while (e != null && total < 60) {
                    if (!e.isDirectory && Fase54Core.esFuente54(e.name)) {
                        val b = zip.readBytes()
                        if (b.size in 1..20_000_000) entradas += e.name to b
                    }
                    total++; e = zip.nextEntry
                }
            }
            val elegida = Fase54Core.elegirEnZip54(
                entradas.map { it.first to it.second.size })
                ?: error("EL COMPRIMIDO NO TRAE NINGUNA FUENTE TTF/OTF")
            val (nombreEntrada, datos) = entradas.first { it.first == elegida }
            val archivo = Fase54Core.nombreSeguro54(nombreEntrada)
            guardar(ctx, archivo.substringBeforeLast('.'), archivo, datos)
            return archivo.substringBeforeLast('.') to archivo
        }
        require(Fase54Core.esFuente54(nombreUri) ||
            Fase54Core.cabeceraFuente54(bytes)) {
            "SUBE UN ARCHIVO TTF, OTF O UN ZIP CON FUENTES"
        }
        val archivo = Fase54Core.nombreSeguro54(
            if (Fase54Core.esFuente54(nombreUri)) nombreUri
            else "fuente-subida.ttf")
        guardar(ctx, archivo.substringBeforeLast('.'), archivo, bytes)
        return archivo.substringBeforeLast('.') to archivo
    }

    fun borrar(ctx: Context, nombreArchivo: String) {
        archivo(ctx, nombreArchivo)?.delete()
        cacheClave = ""; cacheFamilia = null; typefaceActual = null
    }
}

/** Panel MODIFICAR FUENTES: descargar del catalogo o subir
 *  TTF/OTF/ZIP; al aplicar, cambia todas las letras al momento. */
@Composable
fun PanelModificarFuentes54(state: UiState, vm: CryptoViewModel) {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    var ocupado by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    fun aplicar(nombreVisible: String, archivo: String) {
        vm.guardarAjustes(state.ajustes.copy(
            temaFuente = "PERSONALIZADA",
            fuentePersonalizada = nombreVisible,
            fuentePersonalizadaArchivo = archivo))
        mensaje = "FUENTE APLICADA A TODAS LAS LETRAS: " +
            nombreVisible.uppercase()
    }
    val subir = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        ocupado = "SUBIENDO"
        alcance.launch {
            val r = withContext(Dispatchers.IO) {
                runCatching { Fuentes54.importar(ctx, uri) }
            }
            ocupado = ""
            r.onSuccess { (n, a) -> aplicar(n, a) }
                .onFailure { mensaje = "ERROR: " +
                    (it.message ?: "NO SE PUDO SUBIR LA FUENTE").uppercase() }
        }
    }
    Column {
        Spacer(Modifier.height(10.dp))
        Etiqueta43("FUENTES", Fase48Core.naranja, 13)
        Text("DESCARGA UNA FUENTE O SUBE TU ARCHIVO TTF, OTF O " +
            "ZIP CON FUENTES. SE APLICA A TODAS LAS LETRAS.",
            color = Suave43, fontSize = 11.sp)
        if (state.ajustes.fuentePersonalizada.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text("PERSONALIZADA: " +
                state.ajustes.fuentePersonalizada.uppercase() +
                if (state.ajustes.temaFuente == "PERSONALIZADA")
                    " · APLICADA" else " · GUARDADA",
                color = Ambar41, fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold)
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Chip43("APLICAR PERSONALIZADA", modifier = Modifier.weight(1f)) {
                    aplicar(state.ajustes.fuentePersonalizada,
                        state.ajustes.fuentePersonalizadaArchivo)
                }
                Chip43("QUITAR", modifier = Modifier.weight(1f)) {
                    Fuentes54.borrar(ctx,
                        state.ajustes.fuentePersonalizadaArchivo)
                    vm.guardarAjustes(state.ajustes.copy(
                        temaFuente = "SISTEMA", fuentePersonalizada = "",
                        fuentePersonalizadaArchivo = ""))
                    mensaje = "FUENTE PERSONALIZADA QUITADA."
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Chip43(if (ocupado == "SUBIENDO") "SUBIENDO..." else
            "SUBIR FUENTE TTF / OTF / ZIP",
            modifier = Modifier.fillMaxWidth()) {
            if (ocupado.isEmpty()) subir.launch(arrayOf("*/*"))
        }
        Spacer(Modifier.height(8.dp))
        // Fase 67: DESCARGAR FUENTES es un boton; al apretarlo
        // se abre la ventana con scroll y las 100 fuentes en
        // dos columnas, mismo diseno de botones de antes.
        var verDescargar67 by remember { mutableStateOf(false) }
        Chip43("DESCARGAR FUENTES", elegido = verDescargar67,
            modifier = Modifier.fillMaxWidth()) {
            verDescargar67 = true }
        if (verDescargar67) Dialog(
            onDismissRequest = { verDescargar67 = false }) {
            Placa43(Modifier.fillMaxWidth()) { Column {
                Row {
                    Etiqueta43("DESCARGAR FUENTES", Ambar41, 13)
                    Spacer(Modifier.weight(1f))
                    Chip43("CERRAR") { verDescargar67 = false }
                }
                Text("100 FUENTES PARA DESCARGAR Y APLICAR A " +
                    "TODAS LAS LETRAS.", color = Suave43,
                    fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                Column(Modifier.heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())) {
                    Fase67Core.catalogoFuentes67.chunked(2)
                        .forEach { fila ->
                        Row(horizontalArrangement =
                            Arrangement.spacedBy(7.dp)) {
                            fila.forEach { nombre ->
                                Chip43(
                                    if (ocupado == nombre)
                                        "DESCARGANDO..."
                                    else nombre.uppercase(),
                                    elegido =
                                        state.ajustes.temaFuente ==
                                            "PERSONALIZADA" &&
                                        state.ajustes
                                            .fuentePersonalizada ==
                                            nombre,
                                    modifier = Modifier.weight(1f)) {
                                    if (ocupado.isEmpty()) {
                                        ocupado = nombre
                                        alcance.launch {
                                            val r = withContext(
                                                Dispatchers.IO) {
                                                runCatching {
                                                    Fuentes54.descargar(
                                                        ctx, nombre) }
                                            }
                                            ocupado = ""
                                            r.onSuccess { (n, a) ->
                                                aplicar(n, a)
                                                verDescargar67 = false }
                                                .onFailure {
                                                    mensaje = "ERROR: " +
                                                    (it.message ?:
                                                        "DESCARGA FALLIDA")
                                                        .uppercase() }
                                        }
                                    }
                                }
                            }
                            if (fila.size == 1)
                                Spacer(Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(7.dp))
                    }
                }
            } }
        }
        if (mensaje.isNotBlank())
            Text(mensaje, color = Verde43, fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
    }
}
