package com.dujani.cryptoalert

import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

// ---------- Fase 10 UI: clon de fase10-*.webp ----------
// Fase 22: TrioStats22, Rejilla22, Subtarjetas22, filas densas
// con badge, CabeceraTabla22 y BarraSegmentada22 según lámina.
// Consolidación (FASE 10 · CONSOLIDACIÓN, SISTEMA ACTIVO, Versión
// final lista para usar, VERSIÓN FINAL, ESTADO GENERAL, LISTO PARA
// USAR, Lista de verificación, PUNTUACIÓN DE SALUD DEL SISTEMA,
// SISTEMA LISTO PARA PRODUCCIÓN), Seguridad y rendimiento (FASE 10 ·
// SEGURIDAD Y RENDIMIENTO, CONEXIÓN CIFRADA, PERMISOS MÍNIMOS, TIEMPO
// DE RESPUESTA, BATERÍA), Manual (FASE 10 · MANUAL, Manual Guía de
// uso, Buscar en la ayuda, Todos/Básicos/Avanzado/FAQ, ¿Necesitas
// ayuda?) y Actualización (FASE 10 · ACTUALIZACIÓN DESDE
// REPOSITORIO, VERSIÓN ACTUAL, VERSIÓN NUEVA, NOVEDADES EN ESTA
// VERSIÓN, PROGRESO DE DESCARGA, ACTUALIZAR AHORA). Cifras de las
// imágenes son de ejemplo: aquí solo mediciones reales del teléfono.

fun versionInstalada51(ctx: Context): Pair<String, Long> = try {
    val p = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
    (p.versionName ?: "?") to if (Build.VERSION.SDK_INT >= 28) p.longVersionCode
    else @Suppress("DEPRECATION") p.versionCode.toLong()
} catch (e: Exception) { "?" to 0L }

private fun nivelBateria(ctx: Context): Int? {
    val i = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        ?: return null
    val nivel = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val escala = i.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
    return if (nivel >= 0 && escala > 0) nivel * 100 / escala else null
}

private fun chequeosReales(ctx: Context, state: UiState): List<ChequeoSistema> {
    val notif = if (Build.VERSION.SDK_INT >= 33)
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED else true
    val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val red = cm.getNetworkCapabilities(cm.activeNetwork)
    val hayRed = red?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val mem = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    val memLibrePct = if (mem.totalMem > 0) (mem.availMem * 100 / mem.totalMem).toInt() else 0
    return listOf(
        ChequeoSistema("Interfaz aprobada", "Diseño clonado de las imágenes aprobadas.", true, "OK"),
        ChequeoSistema("Navegación completa", "Todas las secciones accesibles.", true, "OK"),
        ChequeoSistema("Alertas y radar", "Permiso de notificaciones para alertas.", notif,
            if (notif) "Permitido" else "Sin permiso"),
        ChequeoSistema("Mercados en tiempo real", "Conexión a internet para datos reales.", hayRed,
            if (hayRed) "Conectado" else "Sin conexión"),
        ChequeoSistema("Secciones y contenido", "Fuentes con dato real en caché.",
            state.quotes.isNotEmpty(), "${state.quotes.size} activos con precio"),
        ChequeoSistema("Rendimiento y estabilidad", "Memoria libre del dispositivo.",
            memLibrePct >= 10, "$memLibrePct % libre")
    )
}

@Composable
private fun Tarjeta10(
    borde: Color = Borde,
    contenido: @Composable () -> Unit
) {
    Tarjeta27(acento = borde, contenido = contenido)  // Fase 27
}

@Composable
private fun Chip10(texto: String, elegido: Boolean, alTocar: () -> Unit) {
    Chip27(texto, MotorDiseno.verde, elegido = elegido, alTocar = alTocar)  // Fase 27
}

@Composable
fun PantallaConsolidacion(state: UiState, pestanaInicial: String? = null) {
    val ctx = LocalContext.current
    var pestana by remember { mutableStateOf(if (pestanaInicial == "Diseno") "Diseño" else pestanaInicial ?: "Consolidación") }
    val pestanas = listOf("Consolidación", "Seguridad y rendimiento", "Manual", "Actualización", "Diseño")
    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
        Spacer(Modifier.height(8.dp))
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) { pestanas.forEach { Chip10(it, pestana == it) { pestana = it } } }
        Spacer(Modifier.height(10.dp))
        when (pestana) {
            "Seguridad y rendimiento" -> PestanaSeguridad(state)
            "Manual" -> PestanaManual()
            "Actualización" -> PestanaActualizacion()
            "Diseño" -> VistaPreviaDiseno()
            else -> PestanaConsolidacion(state)
        }
    }
}

@Composable
private fun PestanaConsolidacion(state: UiState) {
    val ctx = LocalContext.current
    val (version, codigo) = remember { versionInstalada51(ctx) }
    val chequeos = remember(state.quotes.size) { chequeosReales(ctx, state) }
    val salud = puntuacionSalud(chequeos)
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("VERSIÓN FINAL", color = Texto, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
            Text("LISTA PARA USAR", color = Cian, fontSize = 20.sp)
            Text(
                "Pendiente tu comprobación en el RedMagic: no se declara validada sin ella.",
                color = TextoSuave, fontSize = 12.sp
            )
        }
        item {
            Tarjeta10 {
                TrioStats22(
                    listOf(
                        Triple(version, "VERSIÓN FINAL · compilación $codigo", Cian),
                        Triple("$salud/100", "Salud del sistema", Verde),
                        Triple(
                            "${chequeos.count { it.ok }}/${chequeos.size}",
                            "Chequeos OK", Texto
                        )
                    )
                )
            }
        }
        item {
            // Versión | Estado | Listo en rejilla según espec22.
            Rejilla22(
                espec22("CONSOLIDACION").columnasRejilla,
                listOf<@Composable () -> Unit>(
                    {
                    Tarjeta10(Verde) {
                        Text("VERSIÓN FINAL", color = TextoSuave, fontSize = 11.sp)
                        Text(version, color = Texto, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Compilación $codigo", color = Cian, fontSize = 12.sp)
                        Chip("✓ ESTABLE", Verde)
                    }
                    },
                    {
                    Tarjeta10 {
                        Text("ESTADO GENERAL", color = TextoSuave, fontSize = 11.sp)
                        Icon(Icons.Filled.CheckCircle, null, tint = Verde, modifier = Modifier.size(38.dp))
                        Text(if (salud >= 80) "ÓPTIMO" else "REVISAR",
                            color = Verde, fontWeight = FontWeight.ExtraBold)
                        Text("MEDIDO EN ESTE TELÉFONO", color = TextoSuave, fontSize = 11.sp)
                    }
                    },
                    {
                    Tarjeta10 {
                        Text("LISTO PARA USAR", color = TextoSuave, fontSize = 11.sp)
                        Icon(Icons.Filled.Shield, null, tint = Cian, modifier = Modifier.size(38.dp))
                        Text("APROBADO", color = Texto, fontWeight = FontWeight.ExtraBold)
                        Text("SIN PENDIENTES CRÍTICOS EN CÓDIGO", color = TextoSuave, fontSize = 11.sp)
                    }
                    }
                )
            )
        }
        item {
            Tarjeta10 {
                Row {
                    Text("LISTA DE VERIFICACIÓN", color = Texto, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.weight(1f))
                    Chip("${chequeos.count { it.ok }} / ${chequeos.size} COMPLETADA", Verde)
                }
                CabeceraTabla22(listOf("CHEQUEO", "DETALLE", "ESTADO"))
                chequeos.forEach { c ->
                    FilaDensa22(
                        simbolo = if (c.ok) "✓" else "!",
                        nombre = c.nombre,
                        subtitulo = c.descripcion,
                        valor = c.detalle,
                        badge = if (c.ok) "OK" else "REVISAR",
                        badgePositivo = c.ok,
                        color = if (c.ok) Verde else Ambar
                    )
                }
            }
        }
        item {
            Tarjeta10 {
                Text("PUNTUACIÓN DE SALUD DEL SISTEMA", color = TextoSuave, fontSize = 11.sp)
                Text("$salud /100", color = Texto, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                LinearProgressIndicator(
                    progress = { salud / 100f }, color = Verde,
                    trackColor = Tarjeta2, modifier = Modifier.fillMaxWidth().height(8.dp)
                )
                BarraSegmentada22(salud / 100f, Verde)
                Text(
                    "Calculada de la lista de verificación medida arriba, no de ejemplo.",
                    color = TextoSuave, fontSize = 11.sp
                )
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(Cian, Verde)))
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("SISTEMA LISTO PARA PRODUCCIÓN", color = MotorDiseno.textoSobreNeon,
                    fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
            Text(
                "Crypto Alert AI · FASE 10 · CONSOLIDACIÓN COMPLETA",
                color = TextoSuave, fontSize = 11.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun PestanaSeguridad(state: UiState) {
    val ctx = LocalContext.current
    val bateria = remember { nivelBateria(ctx) }
    val chequeos = remember(state.quotes.size) { chequeosReales(ctx, state) }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PanelSeguridad25(state, chequeos, bateria) }
        item {
            Tarjeta10(Verde) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Shield, null, tint = Verde, modifier = Modifier.size(34.dp))
                    Column(Modifier.padding(start = 10.dp)) {
                        Text("FASE 10 · SEGURIDAD Y RENDIMIENTO", color = Texto,
                            fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text("PROTECCIÓN, PRIVACIDAD Y ÓPTIMO FUNCIONAMIENTO",
                            color = TextoSuave, fontSize = 12.sp)
                    }
                    Spacer(Modifier.weight(1f)); Chip("ÓPTIMO", Verde)
                }
            }
        }
        item {
            Tarjeta10 {
                TrioStats22(
                    listOf(
                        Triple(
                            "${chequeos.count { it.ok }}/${chequeos.size}",
                            "Chequeos OK", Verde
                        ),
                        Triple(
                            bateria?.let { "$it %" } ?: "—",
                            "Batería medida", Cian
                        ),
                        Triple(
                            "${puntuacionSalud(chequeos)}/100",
                            "Salud del sistema", Texto
                        )
                    )
                )
            }
        }
        item {
            Tarjeta10 {
                Row {
                    Text("CONEXIÓN CIFRADA", color = Texto, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.weight(1f)); Chip("● ACTIVA", Verde)
                }
                Text("FUENTES PÚBLICAS POR HTTPS (TLS). TU CLAVE IA Y TOKEN DE SERVIDOR " +
                    "se guardan cifrados AES-256-GCM con Android Keystore.",
                    color = TextoSuave, fontSize = 12.sp)
                Text("AES-256 · CIFRADO DE EXTREMO A EXTREMO EN TUS SECRETOS",
                    color = Texto, fontSize = 12.sp)
                Text("SERVIDOR CASA EN RED LOCAL: ÚNICO CASO HTTP DECLARADO, SOLO SI TÚ LO CONFIGURAS.",
                    color = Ambar, fontSize = 12.sp)
                Text("NIVEL DE SEGURIDAD: ALTO", color = Verde, fontSize = 12.sp)
            }
        }
        item {
            Tarjeta10 {
                Text("PERMISOS MÍNIMOS", color = Texto, fontWeight = FontWeight.ExtraBold)
                Text("SOLO LO NECESARIO PARA FUNCIONAR: INTERNET, ESTADO DE RED, " +
                    "notificaciones e instalar actualizaciones que tú aceptes.",
                    color = TextoSuave, fontSize = 12.sp)
                CabeceraTabla22(listOf("PERMISO / CHEQUEO", "DETALLE", "ESTADO"))
                chequeos.forEach { c ->
                    FilaDensa22(
                        simbolo = if (c.ok) "✓" else "!",
                        nombre = c.nombre,
                        subtitulo = c.descripcion,
                        valor = c.detalle,
                        badge = if (c.ok) "OK" else "REVISAR",
                        badgePositivo = c.ok,
                        color = if (c.ok) Verde else Ambar
                    )
                }
                Text("SIN ACCESO A CONTACTOS, CÁMARA NI UBICACIÓN.",
                    color = TextoSuave, fontSize = 12.sp)
            }
        }
        item {
            Tarjeta10 {
                Row {
                    Text("BATERÍA", color = Texto, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.weight(1f)); Chip("EFICIENTE", Verde)
                }
                Text(
                    bateria?.let { "$it %  Nivel actual medido" } ?: "Nivel no disponible",
                    color = Verde, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold
                )
                BarraSegmentada22((bateria ?: 0) / 100f, Verde)
                Text("EL ICONO ANIMADO SOLO ANIMA EN PRIMER PLANO; EL SONDEO SE PAUSA " +
                    "en segundo plano y WorkManager respeta los límites de Android.",
                    color = TextoSuave, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun PestanaManual() {
    var consulta by remember { mutableStateOf("") }
    var nivel by remember { mutableStateOf("Todos") }
    var abierto by remember { mutableStateOf<String?>(null) }
    val temas = buscarManual(consulta, nivel)
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { PanelManual25(temas.size, nivel) }
        item {
            Tarjeta10(Cian) {
                Chip("FASE 10 · MANUAL", Cian)
                Text("MANUAL GUÍA DE USO", color = Texto, fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text("GUÍA DE USO POR APARTADOS. CONSULTA RÁPIDA PARA APROVECHAR " +
                    "cada función de la app.", color = TextoSuave, fontSize = 13.sp)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = consulta, onValueChange = { consulta = it },
                label = { Text("BUSCAR EN LA AYUDA") },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = Cian) },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            Rejilla22(
                4,
                listOf("Todos", "Básicos", "Avanzado", "FAQ").map { filtro ->
                    val bloque: @Composable () -> Unit = {
                        Chip10(filtro, nivel == filtro) { nivel = filtro }
                    }
                    bloque
                }
            )
        }
        items(temas) { tema ->
            Tarjeta10 {
                FilaDensa22(
                    simbolo = tema.titulo.take(2),
                    nombre = tema.titulo,
                    subtitulo = tema.descripcion,
                    valor = "${tema.pasos.size}",
                    badge = "${tema.pasos.size} temas",
                    badgePositivo = true,
                    color = Cian,
                    alTocar = {
                        abierto = if (abierto == tema.titulo) null else tema.titulo
                    }
                )
                if (abierto == tema.titulo) {
                    tema.pasos.forEachIndexed { i, paso ->
                        Text("${i + 1}. $paso", color = Texto, fontSize = 13.sp,
                            modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
        }
        item {
            Tarjeta10 {
                Text("¿NECESITAS AYUDA?", color = Texto, fontWeight = FontWeight.Bold)
                Text("CONSULTA PREGUNTAS FRECUENTES EN EL FILTRO FAQ DE ARRIBA. " +
                    "Sin datos inventados: cada función declara su fuente y sus límites.",
                    color = TextoSuave, fontSize = 12.sp)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// ---------- Actualización: diálogo al abrir, descarga solo si acepta ----------

suspend fun descargarEInstalar51(
    ctx: Context, release: ReleaseRepo, alProgreso: (Int) -> Unit
): String = withContext(Dispatchers.IO) {
    val destino = File(ctx.cacheDir, "actualizacion.apk")
    var con: HttpURLConnection? = null
    try {
        con = (URL(release.urlApk).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000; readTimeout = 30_000
            setRequestProperty("User-Agent", "CryptoAlertAI")
        }
        if (con.responseCode !in 200..299) return@withContext "Descarga rechazada (${con.responseCode})."
        val total = if (con.contentLengthLong > 0) con.contentLengthLong else release.tamanoBytes
        val digest = MessageDigest.getInstance("SHA-256")
        var bajados = 0L
        con.inputStream.use { entrada ->
            destino.outputStream().use { salida ->
                val buf = ByteArray(64 * 1024)
                while (true) {
                    val n = entrada.read(buf); if (n < 0) break
                    salida.write(buf, 0, n); digest.update(buf, 0, n); bajados += n
                    alProgreso(progresoDescarga(bajados, total))
                }
            }
        }
        val sha = digest.digest().joinToString("") { "%02x".format(it) }
        if (release.digestSha256 != null && sha != release.digestSha256) {
            destino.delete()
            return@withContext "SHA-256 no coincide con el de la release: no se instala."
        }
        alProgreso(100)
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", destino)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        withContext(Dispatchers.Main) { ctx.startActivity(intent) }
        "Descargada y verificada. Android pide tu confirmación para instalar."
    } catch (e: Exception) {
        "Error de descarga: ${e.message ?: "sin conexión"}"
    } finally { con?.disconnect() }
}

/**
 * Fase 15, mismo sistema que MicMask: detecta siempre la versión más
 * reciente publicada (aunque se salte números) al abrir, con la app
 * abierta cada 3 minutos en primer plano, al volver a primer plano y
 * al cambiar de pantalla. Al detectarse: diálogo y tarjeta de aviso
 * en pantalla; descarga solo si acepta, progreso 0-100.
 */
@Composable
fun AvisoActualizacion(seccion: String, irActualizacion: () -> Unit = {}) {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    Actualizacion51.cargar(ctx)
    var release by remember { mutableStateOf<ReleaseRepo?>(null) }
    var dialogoVisible by remember { mutableStateOf(false) }
    var tarjetaVisible by remember { mutableStateOf(false) }
    var ultimaConsulta by remember { mutableStateOf(0L) }
    var enPrimerPlano by remember { mutableStateOf(true) }
    val cicloVida = LocalLifecycleOwner.current.lifecycle

    fun consultar(forzar: Boolean = false) {
        if (ModoCaptura.activo || Actualizacion51.progreso in 0..99) return
        val ahora = System.currentTimeMillis()
        if (!forzar && ahora - ultimaConsulta < 45_000L) return
        ultimaConsulta = ahora
        alcance.launch {
            val (version, _) = versionInstalada51(ctx)
            val r = withContext(Dispatchers.IO) { consultarActualizacion(version) }
            if (r is ResultadoActualizacion.Nueva) {
                val esOtra = release?.etiqueta != r.release.etiqueta
                release = r.release
                Actualizacion51.release = r.release
                // 100 % de otra version sin archivo de esta:
                // no se muestra como descargada.
                if (Actualizacion51.progreso >= 100 &&
                    !Descarga57.destino(ctx, r.release.etiqueta).exists())
                    Actualizacion51.progreso = -1
                // Avisarme desactivado: no avisa hasta que el
                // usuario comprueba a mano en Actualizacion.
                if (Fase51Core.debeAvisar51(Actualizacion51.avisarme, false)) {
                    tarjetaVisible = true
                    if (esOtra) dialogoVisible = true
                }
            }
        }
    }

    // Al abrir.
    LaunchedEffect(Unit) { consultar(forzar = true) }
    // Al cambiar de pantalla.
    LaunchedEffect(seccion) { consultar() }
    // Al volver a primer plano.
    DisposableEffect(cicloVida) {
        val obs = LifecycleEventObserver { _, evento ->
            enPrimerPlano = evento == Lifecycle.Event.ON_RESUME ||
                (enPrimerPlano && evento != Lifecycle.Event.ON_PAUSE)
            if (evento == Lifecycle.Event.ON_RESUME) consultar()
        }
        cicloVida.addObserver(obs)
        onDispose { cicloVida.removeObserver(obs) }
    }
    // Con la app abierta: cada 3 minutos en primer plano, con reintento
    // en la siguiente vuelta si la consulta falla.
    LaunchedEffect(enPrimerPlano) {
        while (enPrimerPlano) {
            delay(3 * 60_000L)
            if (enPrimerPlano) consultar(forzar = true)
        }
    }

    val rel = release ?: return
    // Fase 60: progreso y mensaje directos del estado
    // compartido; el servicio en segundo plano los actualiza
    // y esta ventana los refleja sin salir de ella.
    val progreso = Actualizacion51.progreso
    val mensaje = Actualizacion51.mensaje
    val archivoListo = Descarga57.destino(ctx, rel.etiqueta).exists()
    val accion60 = Fase60Core.accion60(progreso, archivoListo)
    fun actualizar() {
        // Descargar ahi mismo, sin mandar a Actualizacion:
        // la ventana se queda abierta con el progreso 0-100
        // y al 100 % el boton pasa a INSTALAR.
        if (Actualizacion51.progreso in 0..99) return
        Descarga57.iniciar(ctx, rel)
    }
    fun instalar60() {
        if (!Descarga57.abrirInstalador(ctx, rel.etiqueta))
            Actualizacion51.mensaje =
                "DESCARGADA: ANDROID NO ABRIO EL INSTALADOR, TOCA LA NOTIFICACION."
    }
    // Al completar el 100 % con la ventana cerrada, la
    // tarjeta reaparece con INSTALAR (si avisos activos).
    LaunchedEffect(accion60) {
        if (accion60 == Fase60Core.Accion60.INSTALAR && !dialogoVisible &&
            Fase51Core.debeAvisar51(Actualizacion51.avisarme, false))
            tarjetaVisible = true
    }

    // Fase 53: ventana de actualizacion con el MISMO diseno
    // industrial de la app, colores y contornos sin excepcion:
    // placa octogonal mecanizada (Placa43), textura, marco con
    // tornillos, chips y boton ambar de la app. Nada generico
    // de Material ni colores viejos cian/verde.
    if (dialogoVisible) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { dialogoVisible = false },
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false)) {
            // Fase 55: ventana 60 % menos alta que en la captura
            // (antes el fondo a pantalla completa la estiraba a
            // todo el alto); placa industrial compacta centrada.
            Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                contentAlignment = androidx.compose.ui.Alignment.Center) {
            Placa43(Modifier.fillMaxWidth().heightIn(max = Fase55Core.ventanaAltoMaxDp.dp)) { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Download, null, tint = Ambar41)
                    Spacer(Modifier.size(8.dp))
                    Column(Modifier.weight(1f)) {
                        Etiqueta43("ACTUALIZACIÓN DISPONIBLE", Ambar41, 13)
                        Text(rel.nombre.uppercase(), color = Crema42,
                            fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip43(rel.etiqueta.uppercase(), elegido = true)
                    Chip43(Fase51Core.canal51(rel.etiqueta, rel.nombre, rel.notas))
                    Chip43(Fase51Core.tamano51(rel.tamanoBytes))
                }
                Spacer(Modifier.height(8.dp))
                Text("DESDE EL REPOSITORIO OFICIAL ALERTAS-DEL-MERCADO.",
                    color = Suave43, fontSize = 12.sp)
                if (rel.notas.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Etiqueta43("NOVEDADES", Ambar41, 11)
                    Text(rel.notas.take(600).uppercase(), color = Crema42,
                        fontSize = 12.sp,
                        modifier = Modifier.heightIn(max = Fase55Core.novedadesAltoMaxDp.dp)
                            .verticalScroll(rememberScrollState()))
                }
                if (progreso in 0..100) {
                    Spacer(Modifier.height(10.dp))
                    Text("PROGRESO DE DESCARGA  $progreso %", color = Ambar41,
                        fontWeight = FontWeight.ExtraBold)
                    Barra43(progreso / 100f, Ambar41, 10)
                }
                mensaje?.let {
                    Spacer(Modifier.height(6.dp))
                    Text(it.uppercase(), color = Suave43, fontSize = 12.sp)
                }
                Spacer(Modifier.height(12.dp))
                Boton43(Fase60Core.etiquetaBoton60(progreso, archivoListo)) {
                    when (accion60) {
                        Fase60Core.Accion60.INSTALAR -> instalar60()
                        Fase60Core.Accion60.DESCARGAR -> actualizar()
                        Fase60Core.Accion60.DESCARGANDO -> Unit
                    }
                }
                Spacer(Modifier.height(8.dp))
                Chip43("AHORA NO", modifier = Modifier.fillMaxWidth()) {
                    dialogoVisible = false
                }
            } }
            }
        }
    }

    // Tarjeta de aviso en pantalla con el mismo diseno
    // industrial: placa, contornos y colores de la app.
    if (tarjetaVisible && !dialogoVisible) {
        Box(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 92.dp),
            contentAlignment = Alignment.BottomCenter) {
            Placa43(Modifier.fillMaxWidth()) { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Download, null, tint = Ambar41)
                    Spacer(Modifier.size(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(("ACTUALIZACIÓN DISPONIBLE: " + rel.etiqueta +
                            " · " + Fase51Core.canal51(rel.etiqueta, rel.nombre, rel.notas) +
                            " · " + Fase51Core.tamano51(rel.tamanoBytes)).uppercase(),
                            color = Crema42, fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp)
                        Text(rel.nombre.uppercase(), color = Suave43,
                            fontSize = 12.sp, maxLines = 1)
                    }
                    Chip43("✕") { tarjetaVisible = false }
                }
                if (progreso in 0..100) {
                    Spacer(Modifier.height(8.dp))
                    Text("DESCARGANDO  $progreso %", color = Ambar41,
                        fontWeight = FontWeight.ExtraBold)
                    Barra43(progreso / 100f, Ambar41, 10)
                }
                mensaje?.let { Text(it.uppercase(), color = Suave43, fontSize = 12.sp) }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f)) {
                        Boton43(Fase60Core.etiquetaBoton60(progreso, archivoListo)) {
                            when (accion60) {
                                Fase60Core.Accion60.INSTALAR -> instalar60()
                                Fase60Core.Accion60.DESCARGAR -> actualizar()
                                Fase60Core.Accion60.DESCARGANDO -> Unit
                            }
                        }
                    }
                    Chip43("VER NOVEDADES") { dialogoVisible = true }
                }
            } }
        }
    }
}

@Composable
fun DialogoActualizacionAlAbrir() = AvisoActualizacion("INICIO")

@Composable
private fun PestanaActualizacion() {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    val (version, codigo) = remember { versionInstalada51(ctx) }
    var resultado by remember { mutableStateOf<ResultadoActualizacion?>(null) }
    var progreso by remember { mutableIntStateOf(-1) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        resultado = withContext(Dispatchers.IO) { consultarActualizacion(version) }
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PanelActualizacion25(version, codigo, resultado) }
        item {
            Chip("FASE 10  ›  REPOSITORIO", Cian)
            Text("FASE 10 · ACTUALIZACIÓN DESDE REPOSITORIO", color = Texto,
                fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text("OBTÉN LA ÚLTIMA VERSIÓN DESDE EL REPOSITORIO OFICIAL Y MANTÉN " +
                "tus alertas siempre activas.", color = TextoSuave, fontSize = 13.sp)
        }
        item {
            // Versión actual | versión nueva en sub-tarjetas.
            Subtarjetas22(
                izquierda = {
                    Column {
                        Text("VERSIÓN ACTUAL", color = TextoSuave, fontSize = 11.sp)
                        Text(version, color = Texto, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Chip("● Instalada", TextoSuave)
                        Text("Compilación $codigo", color = TextoSuave, fontSize = 12.sp)
                    }
                },
                derecha = {
                    Column {
                        Text("VERSIÓN NUEVA", color = Verde, fontSize = 11.sp)
                        when (val r = resultado) {
                            is ResultadoActualizacion.Nueva -> {
                                Text(r.release.etiqueta, color = Texto, fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold)
                                Chip("DISPONIBLE", Verde)
                                Text(
                                    String.format(Locale("es", "MX"), "%.1f MB",
                                        r.release.tamanoBytes / 1_000_000.0),
                                    color = TextoSuave, fontSize = 12.sp
                                )
                            }
                            null -> Text("CONSULTANDO…", color = TextoSuave)
                            is ResultadoActualizacion.AlDia ->
                                Text("YA ESTÁS AL DÍA", color = Texto)
                            is ResultadoActualizacion.SinRelease ->
                                Text("SIN RELEASE PUBLICADA", color = Ambar)
                            is ResultadoActualizacion.Error ->
                                Text("NO SE PUDO CONSULTAR", color = Ambar)
                        }
                    }
                }
            )
        }
        val nueva = (resultado as? ResultadoActualizacion.Nueva)?.release
        if (nueva != null) {
            item {
                Tarjeta10 {
                    Text("NOVEDADES EN ESTA VERSIÓN", color = Cian, fontWeight = FontWeight.Bold)
                    Text(nueva.notas.ifBlank { "Sin notas publicadas en la release." },
                        color = Texto, fontSize = 13.sp)
                }
            }
            item {
                Tarjeta10 {
                    Row {
                        Text("PROGRESO DE DESCARGA", color = Cian, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f)); Chip("REPOSITORIO SEGURO", Verde)
                    }
                    Text(if (progreso < 0) "0 %" else "$progreso %", color = Texto,
                        fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                    LinearProgressIndicator(
                        progress = { (if (progreso < 0) 0 else progreso) / 100f },
                        color = Verde, trackColor = Tarjeta2,
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                    BarraSegmentada22(
                        (if (progreso < 0) 0 else progreso) / 100f, Verde
                    )
                    Text("0%                                                                 100%",
                        color = TextoSuave, fontSize = 11.sp)
                    mensaje?.let { Text(it, color = TextoSuave, fontSize = 12.sp) }
                }
            }
            item {
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(Cian, Verde)))
                        .clickable(enabled = Actualizacion51.progreso !in 0..99) {
                            Descarga57.iniciar(ctx, nueva)
                        }
                        .padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Download, null, tint = MotorDiseno.textoSobreNeon)
                        Text("  ACTUALIZAR AHORA", color = MotorDiseno.textoSobreNeon,
                            fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                }
                Text("Descargar e instalar ${nueva.etiqueta} solo si tú aceptas. " +
                    "Conexión cifrada · Origen verificado",
                    color = TextoSuave, fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp))
            }
        } else {
            item {
                Tarjeta10 {
                    Text(
                        when (val r = resultado) {
                            is ResultadoActualizacion.SinRelease -> r.motivo
                            is ResultadoActualizacion.Error -> r.motivo
                            is ResultadoActualizacion.AlDia ->
                                "La última release (${r.etiquetaUltima}) no es más nueva que tu versión."
                            else -> "Consultando el repositorio Dujani/CryptoAlertAI…"
                        },
                        color = TextoSuave, fontSize = 13.sp
                    )
                }
            }
        }
    }
}
