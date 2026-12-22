package com.dujani.cryptoalert.compartir

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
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
// del area visible y la envia en UNA sola imagen sin recortes
// ni repeticiones (fase 79), con el menu nativo de Android.
object CompartirUniversal {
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

/** Fase 79: posiciones de captura sin solape. Causa del fallo:
 *  antes se enviaban varias imagenes de pantalla completa con
 *  40 px de solape: se repetia contenido y cada imagen cortaba
 *  la informacion. Ahora los segmentos se unen en UNA sola
 *  imagen completa, sin repeticiones ni recortes. */
object CompartirImagenCompletaCore {
    fun posiciones79(maxScroll: Int, altoVisible: Int): List<Int> {
        if (maxScroll <= 0 || altoVisible <= 0) return listOf(0)
        val lista = ArrayList<Int>()
        var pos = 0
        while (pos < maxScroll) { lista.add(pos); pos += altoVisible }
        lista.add(maxScroll)
        return lista.distinct()
    }
    fun altoTotal79(maxScroll: Int, altoVisible: Int): Int =
        altoVisible + maxOf(0, maxScroll)
}

suspend fun compartirPantalla78(context: Context) {
    val activity = actividadDe(context) ?: return
    val decor = activity.window.decorView
    val rect = CompartirUniversal.rectContenido
        ?: Rect(0, 0, decor.width, decor.height)
    val scroll = CompartirUniversal.scroll
    var imagen: Bitmap? = null
    if (scroll != null && scroll.maxValue > 0 &&
        rect.width() > 0 && rect.height() > 0) {
        val posicionOriginal = scroll.value
        val altoTotal = CompartirImagenCompletaCore.altoTotal79(
            scroll.maxValue, rect.height())
        // Una sola imagen: si es muy larga se escala entera,
        // nunca se parte ni se recorta.
        val escala = if (altoTotal > 24000)
            24000f / altoTotal else 1f
        val lienzo = Bitmap.createBitmap(
            maxOf(1, (rect.width() * escala).toInt()),
            maxOf(1, (altoTotal * escala).toInt()),
            Bitmap.Config.ARGB_8888)
        val canvas = Canvas(lienzo)
        canvas.scale(escala, escala)
        var anterior: Int? = null
        for (destino in CompartirImagenCompletaCore.posiciones79(
                scroll.maxValue, rect.height())) {
            scroll.animateScrollTo(destino)
            delay(380)
            val actual = scroll.value
            val segmento = capturar78(activity, rect) ?: continue
            val prev = anterior
            if (prev == null) {
                canvas.drawBitmap(segmento, 0f, 0f, null)
            } else {
                // Solo las filas nuevas de abajo: sin repetir lo
                // ya capturado y sin cortar nada entre segmentos.
                val delta = (actual - prev).coerceIn(0, rect.height())
                if (delta > 0) canvas.drawBitmap(segmento,
                    Rect(0, rect.height() - delta,
                        rect.width(), rect.height()),
                    Rect(0, prev + rect.height(),
                        rect.width(), prev + rect.height() + delta),
                    null)
            }
            anterior = actual
            segmento.recycle()
        }
        scroll.animateScrollTo(posicionOriginal)
        imagen = lienzo
    } else {
        imagen = capturar78(activity,
            Rect(0, 0, decor.width, decor.height))
    }
    val capturada = imagen ?: return
    // Fase 82: Full HD alta resolucion en TODAS las imagenes
    // compartidas: ancho minimo 1080 px (Full HD vertical),
    // escalado con filtro de alta calidad, sin recortar nada.
    val bmp = CompartirFullHdCore.aFullHd82(capturada)
    val carpeta = File(context.cacheDir, "compartir78").apply { mkdirs() }
    val archivo = File(carpeta,
        "fenxi-${System.currentTimeMillis()}.png")
    FileOutputStream(archivo).use {
        bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
    }
    val uri = FileProvider.getUriForFile(context,
        context.packageName + ".fileprovider", archivo)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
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
            IndustrialRetrofuturistaCore.metalOscuro, MetalOscuro42)))
        .border(TemaAjustesCore.bordeDp(LocalTema48.current.contorno),
            TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica)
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
            Text("COMPARTIR", color = TemaAjustesCore.naranja, fontSize = 9.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}

/** Fase 82: Full HD (1920x1080; en vertical, ancho 1080 px)
 *  para toda imagen compartida con el boton compartir. */
object CompartirFullHdCore {
    const val ANCHO_FULL_HD82 = 1080
    fun escalaFullHd82(ancho: Int, alto: Int): Float {
        if (ancho <= 0 || alto <= 0) return 1f
        val paraAncho = ANCHO_FULL_HD82.toFloat() / ancho
        // Tope de memoria: alto maximo 32000 px.
        val topeAlto = 32000f / alto
        return minOf(maxOf(paraAncho, 1f), maxOf(topeAlto, 0.1f))
    }
    fun aFullHd82(bmp: Bitmap): Bitmap {
        val escala = escalaFullHd82(bmp.width, bmp.height)
        if (escala == 1f) return bmp
        val nuevo = Bitmap.createScaledBitmap(bmp,
            maxOf(1, (bmp.width * escala).toInt()),
            maxOf(1, (bmp.height * escala).toInt()), true)
        if (nuevo !== bmp) bmp.recycle()
        return nuevo
    }
}
