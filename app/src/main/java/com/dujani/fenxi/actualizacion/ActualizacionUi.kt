// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.actualizacion

import com.dujani.fenxi.*

import com.dujani.fenxi.ajustes.*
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
import android.os.Build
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

// ---------- Actualización: diálogo al abrir, descarga solo si acepta ----------

/**
 * Fase 15, mismo sistema que MicMask: detecta siempre la versión más
 * reciente publicada (aunque se salte números) al abrir, con la app
 * abierta cada 3 minutos en primer plano, al volver a primer plano y
 * al cambiar de pantalla. Al detectarse: diálogo y tarjeta de aviso
 * en pantalla; descarga solo si acepta, progreso 0-100.
 */

/** Fase 147: tamaño real instalado de la app actual
 *  (APK + librerías extraídas + datos + caché, medido
 *  por Android), para no confundirlo con el tamaño de
 *  descarga. Sin medición se declara sin dato. */
fun tamanoInstalado147(ctx: Context): Long = runCatching {
    val sm = ctx.getSystemService(
        android.app.usage.StorageStatsManager::class.java)
    val uuid = android.os.storage.StorageManager.UUID_DEFAULT
    val stats = sm.queryStatsForUid(uuid,
        android.os.Process.myUid())
    stats.appBytes + stats.dataBytes + stats.cacheBytes
}.getOrElse {
    runCatching {
        val info = ctx.applicationInfo
        var total = java.io.File(info.sourceDir).length()
        info.splitSourceDirs?.forEach {
            total += java.io.File(it).length() }
        total
    }.getOrDefault(0L)
}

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
            // Fase 161: diagnostico guardado de la
            // ultima revision (hora, instalada, encontrada
            // y motivo) para saber por que no detecta.
            runCatching {
                ctx.getSharedPreferences(
                    "actualizacion161", Context.MODE_PRIVATE)
                    .edit()
                    .putLong("ultimaRevision",
                        System.currentTimeMillis())
                    .putString("instalada", version)
                    .putString("resultado", when (r) {
                        is ResultadoActualizacion.Nueva ->
                            "NUEVA " + r.release.etiqueta
                        is ResultadoActualizacion.AlDia ->
                            "AL DIA " +
                                (r.etiquetaUltima ?: "")
                        is ResultadoActualizacion.SinRelease ->
                            "SIN RELEASE: " + r.motivo
                        is ResultadoActualizacion.Error ->
                            "ERROR: " + r.motivo })
                    .apply() }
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
                if (RadarSinContornoCore.debeAvisar51(Actualizacion51.avisarme, false)) {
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
            delay(60_000L)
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
    val accion60 = DescargaEnVentanaCore.accion60(progreso, archivoListo)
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
        if (accion60 == DescargaEnVentanaCore.Accion60.INSTALAR && !dialogoVisible &&
            RadarSinContornoCore.debeAvisar51(Actualizacion51.avisarme, false))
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
            Placa43(Modifier.fillMaxWidth().heightIn(max = VentanaActualizacionCore.ventanaAltoMaxDp.dp)) { Column {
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
                    Chip43(RadarSinContornoCore.canal51(rel.etiqueta, rel.nombre, rel.notas))
                    Chip43(RadarSinContornoCore.tamano51(rel.tamanoBytes))
                }
                Spacer(Modifier.height(8.dp))
                Text("DESCARGA " +
                    RadarSinContornoCore.tamano51(rel.tamanoBytes) +
                    " · INSTALADA AHORA " +
                    RadarSinContornoCore.tamano51(
                        tamanoInstalado147(
                            androidx.compose.ui.platform
                                .LocalContext.current)) +
                    " (CON LIBRERÍAS Y DATOS)",
                    color = Suave43, fontSize = 12.sp)
                Text("DESDE EL REPOSITORIO OFICIAL FENXI.",
                    color = Suave43, fontSize = 12.sp)
                if (rel.notas.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Etiqueta43("NOVEDADES", Ambar41, 11)
                    Text(rel.notas.take(600).uppercase(), color = Crema42,
                        fontSize = 12.sp,
                        modifier = Modifier.heightIn(max = VentanaActualizacionCore.novedadesAltoMaxDp.dp)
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
                Boton43(DescargaEnVentanaCore.etiquetaBoton60(progreso, archivoListo)) {
                    when (accion60) {
                        DescargaEnVentanaCore.Accion60.INSTALAR -> instalar60()
                        DescargaEnVentanaCore.Accion60.DESCARGAR -> actualizar()
                        DescargaEnVentanaCore.Accion60.DESCARGANDO -> Unit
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
                            " · " + RadarSinContornoCore.canal51(rel.etiqueta, rel.nombre, rel.notas) +
                            " · " + RadarSinContornoCore.tamano51(rel.tamanoBytes)).uppercase(),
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
                        Boton43(DescargaEnVentanaCore.etiquetaBoton60(progreso, archivoListo)) {
                            when (accion60) {
                                DescargaEnVentanaCore.Accion60.INSTALAR -> instalar60()
                                DescargaEnVentanaCore.Accion60.DESCARGAR -> actualizar()
                                DescargaEnVentanaCore.Accion60.DESCARGANDO -> Unit
                            }
                        }
                    }
                    Chip43("VER NOVEDADES", modifier = Modifier.fillMaxWidth()) { dialogoVisible = true }
                }
            } }
        }
    }
}

