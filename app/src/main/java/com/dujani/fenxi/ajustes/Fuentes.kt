// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ajustes

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.LaunchedEffect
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

    /** Fase 140: familia Canvas que corresponde a la
     *  fuente elegida en Ajustes, para que las letras,
     *  numeros y porcentajes dibujados dentro de la
     *  grafica cambien al cambiar el tipo de fuente. */
    fun familiaCanvas140(nombre: String): String =
        when (nombre.uppercase()) {
            "PERSONALIZADA" -> "PERSONALIZADA"
            "SERIF" -> "SERIF"
            "MONO" -> "MONO"
            "REDONDA" -> "REDONDA"
            else -> "SISTEMA"
        }

    /** Typeface de la fuente actual para Canvas (grafica,
     *  radar, velocimetro, meses): personalizada descargada
     *  o subida, o la familia elegida; nunca queda fija en
     *  la del sistema si el usuario eligio otra. */
    fun typefaceCanvas140(nombre: String,
                          estilo: String = "NORMAL"): Typeface {
        val base = when (familiaCanvas140(nombre)) {
            "PERSONALIZADA" -> typefaceActual
                ?: Typeface.DEFAULT
            "SERIF" -> Typeface.SERIF
            "MONO" -> Typeface.MONOSPACE
            "REDONDA" -> Typeface.create(
                "sans-serif-rounded", Typeface.NORMAL)
            else -> Typeface.DEFAULT
        }
        val flags = when (estilo.uppercase()) {
            "ITÁLICA", "ITALICA" -> Typeface.BOLD_ITALIC
            else -> Typeface.BOLD
        }
        return Typeface.create(base, flags)
    }
    private var cacheClave = ""
    private var cacheFamilia: FontFamily? = null

    fun carpeta(ctx: Context): File =
        File(ctx.filesDir, "fuentes54").apply { mkdirs() }

    fun archivo(ctx: Context, nombreArchivo: String): File? {
        if (nombreArchivo.isBlank()) return null
        val f = File(carpeta(ctx), RadarAjustesCore.nombreSeguro54(nombreArchivo))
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
        require(RadarAjustesCore.cabeceraFuente54(bytes)) {
            "EL ARCHIVO NO ES UNA FUENTE TTF/OTF VALIDA"
        }
        val destino = File(carpeta(ctx),
            RadarAjustesCore.nombreSeguro54(nombreArchivo))
        destino.writeBytes(bytes)
        // Valida que Android la puede cargar antes de aplicarla.
        Typeface.createFromFile(destino)
        return destino
    }

    /** Descarga una fuente real de Google Fonts (TTF) y la guarda. */
    fun descargar(ctx: Context, nombre: String): Pair<String, String> {
        val css = leerUrl(RadarAjustesCore.urlCss54(nombre))
            .toString(Charsets.UTF_8)
        val url = RadarAjustesCore.urlFuente54(css)
            ?: error("GOOGLE FONTS NO DEVOLVIO LA FUENTE $nombre")
        val bytes = leerUrl(url)
        val archivo = RadarAjustesCore.nombreSeguro54(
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
        if (RadarAjustesCore.esZip54(nombreUri, bytes)) {
            val entradas = mutableListOf<Pair<String, ByteArray>>()
            ZipInputStream(bytes.inputStream()).use { zip ->
                var e = zip.nextEntry
                var total = 0
                while (e != null && total < 60) {
                    if (!e.isDirectory && RadarAjustesCore.esFuente54(e.name)) {
                        val b = zip.readBytes()
                        if (b.size in 1..20_000_000) entradas += e.name to b
                    }
                    total++; e = zip.nextEntry
                }
            }
            val elegida = RadarAjustesCore.elegirEnZip54(
                entradas.map { it.first to it.second.size })
                ?: error("EL COMPRIMIDO NO TRAE NINGUNA FUENTE TTF/OTF")
            val (nombreEntrada, datos) = entradas.first { it.first == elegida }
            val archivo = RadarAjustesCore.nombreSeguro54(nombreEntrada)
            guardar(ctx, archivo.substringBeforeLast('.'), archivo, datos)
            return archivo.substringBeforeLast('.') to archivo
        }
        require(RadarAjustesCore.esFuente54(nombreUri) ||
            RadarAjustesCore.cabeceraFuente54(bytes)) {
            "SUBE UN ARCHIVO TTF, OTF O UN ZIP CON FUENTES"
        }
        val archivo = RadarAjustesCore.nombreSeguro54(
            if (RadarAjustesCore.esFuente54(nombreUri)) nombreUri
            else "fuente-subida.ttf")
        guardar(ctx, archivo.substringBeforeLast('.'), archivo, bytes)
        return archivo.substringBeforeLast('.') to archivo
    }

    /** Fase 71: catalogo real de 1000 fuentes de Google Fonts.
     *  Se lee el metadata oficial y se cachea en el telefono;
     *  sin red se usa la cache y, si no hay, las 100 de la
     *  fase 67 declarandolo en la ventana. */
    /** Fase 116: orden alfabetico A-Z sin duplicados,
     *  aplicado al catalogo en red, a la cache guardada
     *  y al respaldo sin red. */
    fun ordenAlfabetico116(lista: List<String>): List<String> =
        lista.filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }

    fun catalogo500(ctx: Context): List<String> {
        val cache = File(carpeta(ctx), "catalogo1000.txt")
        runCatching {
            val json = leerUrl("https://fonts.google.com/metadata/fonts")
                .toString(Charsets.UTF_8)
            val lista = RepositoriosIaExtra.catalogo500_71(json)
            if (lista.size >= RepositoriosIaExtra.totalFuentes71)
                cache.writeText(lista.joinToString("\n"))
            return ordenAlfabetico116(lista)
        }
        if (cache.isFile) {
            val lista = cache.readLines().filter { it.isNotBlank() }
            if (lista.isNotEmpty())
                return ordenAlfabetico116(lista)
        }
        return ordenAlfabetico116(
            EtiquetadoNoticiasCore.catalogoFuentes67)
    }

    private val cachePreview = mutableMapOf<String, FontFamily?>()

    /** Fase 71: vista previa con la propia fuente: descarga su
     *  TTF real a cache (sin aplicarla) para que el nombre se
     *  vea como es la fuente antes de descargarla. */
    fun familiaPreview(ctx: Context, nombre: String): FontFamily? {
        synchronized(cachePreview) {
            if (cachePreview.containsKey(nombre))
                return cachePreview[nombre]
        }
        val familia = runCatching {
            val dir = File(carpeta(ctx), "preview").apply { mkdirs() }
            val archivo = File(dir, RadarAjustesCore.nombreSeguro54(
                nombre.replace(" ", "") + ".ttf"))
            if (!archivo.isFile || archivo.length() == 0L) {
                val css = leerUrl(RadarAjustesCore.urlCss54(nombre))
                    .toString(Charsets.UTF_8)
                val url = RadarAjustesCore.urlFuente54(css)
                    ?: error("SIN FUENTE")
                archivo.writeBytes(leerUrl(url))
            }
            FontFamily(Typeface.createFromFile(archivo))
        }.getOrNull()
        synchronized(cachePreview) { cachePreview[nombre] = familia }
        return familia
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
        Etiqueta43("FUENTES", TemaAjustesCore.naranja, 13)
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
        // Fase 71: DESCARGAR FUENTES abre ventana con scroll,
        // dos columnas y 1000 fuentes con el mismo diseno; cada
        // nombre se ve con su propia fuente. Al descargar una
        // fuente la ventana NO se cierra: solo se cierra al
        // retroceder con boton o gesto de pantalla.
        var verDescargar67 by remember { mutableStateOf(false) }
        var catalogo71 by remember { mutableStateOf<List<String>>(
            emptyList()) }
        var cargandoCatalogo71 by remember { mutableStateOf(false) }
        Chip43("DESCARGAR FUENTES", elegido = verDescargar67, modifier = Modifier.fillMaxWidth()) {
            verDescargar67 = true
            if (catalogo71.isEmpty() && !cargandoCatalogo71) {
                cargandoCatalogo71 = true
                alcance.launch {
                    catalogo71 = withContext(Dispatchers.IO) {
                        Fuentes54.catalogo500(ctx) }
                    cargandoCatalogo71 = false
                }
            }
        }
        if (verDescargar67) Dialog(
            onDismissRequest = { verDescargar67 = false },
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = false)) {
            Placa43(Modifier.fillMaxWidth()) { Column {
                Etiqueta43("DESCARGAR FUENTES", Ambar41, 13)
                Text(when {
                    cargandoCatalogo71 ->
                        "CARGANDO CATALOGO DE GOOGLE FONTS..."
                    catalogo71.size >= RepositoriosIaExtra.totalFuentes71 ->
                        "1000 FUENTES PARA DESCARGAR Y APLICAR A " +
                            "TODAS LAS LETRAS. CADA NOMBRE SE VE " +
                            "CON SU PROPIA FUENTE."
                    else -> catalogo71.size.toString() +
                        " FUENTES (SIN RED PARA EL CATALOGO " +
                        "COMPLETO DE 1000)."
                }, color = Suave43, fontSize = 11.sp)
                if (mensaje.isNotBlank())
                    Text(mensaje, color = Verde43, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.height(520.dp)) {
                    items(Fuentes54.ordenAlfabetico116(catalogo71)
                        .chunked(2)) { fila ->
                        Row(horizontalArrangement =
                            Arrangement.spacedBy(7.dp)) {
                            fila.forEach { nombre ->
                                BotonFuente71(nombre,
                                    ocupado = ocupado == nombre,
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
                                            // Fase 71: no se
                                            // cierra la ventana.
                                            r.onSuccess { (n, a) ->
                                                aplicar(n, a) }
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

/** Fase 71: boton de fuente con el nombre dibujado en su
 *  propia fuente (vista previa real descargada a cache). */
@Composable
fun BotonFuente71(nombre: String, ocupado: Boolean,
                  elegido: Boolean, modifier: Modifier = Modifier,
                  alTocar: () -> Unit) {
    val ctx = LocalContext.current
    var familia by remember(nombre) {
        mutableStateOf<FontFamily?>(null) }
    LaunchedEffect(nombre) {
        familia = withContext(Dispatchers.IO) {
            Fuentes54.familiaPreview(ctx, nombre) }
    }
    Chip43(if (ocupado) "DESCARGANDO..." else nombre.uppercase(),
        elegido = elegido, modifier = modifier,
        familiaFuente = familia, alTocar = alTocar)
}
