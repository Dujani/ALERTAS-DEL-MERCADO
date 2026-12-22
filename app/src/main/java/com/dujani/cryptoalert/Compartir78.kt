package com.dujani.cryptoalert

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine

// Fase 78: compartir universal. Componente global reutilizable
// en la cabecera de todas las pantallas (sustituye la campanita
// de Alertas; la funcionalidad interna de alertas no se toca:
// sigue en la barra inferior y en su apartado). Al pulsar,
// captura la pantalla COMPLETA incluyendo lo que queda fuera
// del area visible: recorre el scroll por segmentos, captura
// cada uno a alta fidelidad (PixelCopy) y, si hace falta,
// comparte varias imagenes con el menu nativo de Android.
object Compartir78 {
    @Volatile var scroll: ScrollState? = null
    @Volatile var rectContenido: Rect? = null
}

private fun actividadDe(context: Context): Activity? {
    var c: Context? = context
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

private suspend fun capturar78(activity: Activity, rect: Rect): Bitmap? =
    suspendCancellableCoroutine { cont ->
        if (rect.width() <= 0 || rect.height() <= 0) {
            cont.resume(null); return@suspendCancellableCoroutine
        }
        val bmp = Bitmap.createBitmap(rect.width(), rect.height(),
            Bitmap.Config.ARGB_8888)
        try {
            PixelCopy.request(activity.window, rect, bmp, { resultado ->
                cont.resume(if (resultado == PixelCopy.SUCCESS) bmp else null)
            }, Handler(Looper.getMainLooper()))
        } catch (_: Exception) {
            cont.resume(null)
        }
    }

suspend fun compartirPantalla78(context: Context) {
    val activity = actividadDe(context) ?: return
    val decor = activity.window.decorView
    val rect = Compartir78.rectContenido
        ?: Rect(0, 0, decor.width, decor.height)
    val scroll = Compartir78.scroll
    val imagenes = ArrayList<Bitmap>()
    if (scroll != null && scroll.maxValue > 0) {
        val posicionOriginal = scroll.value
        val paso = maxOf(1, rect.height() - 40)
        var destino = 0
        while (true) {
            scroll.animateScrollTo(minOf(destino, scroll.maxValue))
            delay(380)
            capturar78(activity, rect)?.let { imagenes.add(it) }
            if (destino >= scroll.maxValue) break
            destino += paso
        }
        scroll.animateScrollTo(posicionOriginal)
    } else {
        capturar78(activity, Rect(0, 0, decor.width, decor.height))
            ?.let { imagenes.add(it) }
    }
    if (imagenes.isEmpty()) return
    val carpeta = File(context.cacheDir, "compartir78").apply { mkdirs() }
    val uris = ArrayList<android.net.Uri>()
    imagenes.forEachIndexed { i, bmp ->
        val archivo = File(carpeta,
            "alertas-del-mercado-${System.currentTimeMillis()}-$i.png")
        FileOutputStream(archivo).use {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        uris.add(FileProvider.getUriForFile(context,
            context.packageName + ".fileprovider", archivo))
    }
    val intent = if (uris.size == 1) {
        Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uris[0])
        }
    } else {
        Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "image/png"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
        }
    }
    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(Intent.createChooser(intent, "Compartir"))
}

/** Icono compartir obligatorio arriba a la derecha, mismo
 *  diseno industrial de la cabecera. Sin duplicados: vive una
 *  sola vez en CabeceraCobre42 y las futuras pantallas que
 *  usen la cabecera lo heredan. */
@Composable
fun UniversalShareAction(alertas: Int = 0) {
    val context = LocalContext.current
    val alcance = rememberCoroutineScope()
    Box(Modifier.width(64.dp).clip(forma42Chica)
        .background(Brush.verticalGradient(listOf(
            Fase47Core.metalOscuro, MetalOscuro42)))
        .border(Fase48Core.bordeDp(LocalTema48.current.contorno),
            Brush.verticalGradient(listOf(Ambar41,
                Color(0xFFFF7A1A), Color(0xFF000000))), forma42Chica)
        .clickable { alcance.launch { compartirPantalla78(context) } },
        contentAlignment = Alignment.Center) {
        TexturaMetal44(.7f)
        MarcoMetal44(forma42Chica)
        Column(Modifier.rellenoContorno69(4f),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(Icons.Filled.Share, "Compartir", tint = Ambar41,
                    modifier = Modifier.padding(4.dp))
                if (alertas > 0) Box(Modifier.width(8.dp)
                    .clip(CircleShape).background(Ambar41))
            }
            Text("COMPARTIR", color = Fase48Core.naranja, fontSize = 9.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}
