// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.alertas

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import androidx.core.app.NotificationCompat
import com.dujani.fenxi.R

/**
 * Fase 111: las notificaciones del celular dejan de salir en
 * texto plano (captura de Dujani: solo "FUERTES ... DÉBILES
 * ...") y llevan el diseño ordenado en sus tres formatos:
 * 1) ANÁLISIS IA · SENTIMIENTO (mercados afectados con
 *    Entrada, Objetivo y Stop),
 * 2) IMPACTO ALTO (noticia prioritaria),
 * 3) NOTICIA (titular tipo XRP con su mercado afectado).
 * Android no permite Compose dentro de una notificación: el
 * diseño industrial se dibuja como imagen (placa oscura,
 * contorno turquesa, cabecera naranja/roja según formato,
 * zorro del icono) y se adjunta con BigPictureStyle; el
 * texto completo queda en el resumen y en el título/cuerpo
 * colapsado, sin quitar información.
 */
object Notificaciones111 {
    enum class Formato(val cabecera: String, val color: Int) {
        SENTIMIENTO("ANÁLISIS IA · SENTIMIENTO", 0xFF19C8D8.toInt()),
        IMPACTO("IMPACTO ALTO", 0xFFE5484D.toInt()),
        NOTICIA("NOTICIA · MERCADO AFECTADO", 0xFFF18715.toInt())
    }

    /** Formato que corresponde a cada aviso real. */
    fun formatoPara(titulo: String, texto: String): Formato {
        val t = (titulo + " " + texto).uppercase()
        return when {
            t.contains("IMPACTO ALTO") -> Formato.IMPACTO
            t.contains("SENTIMIENTO") || t.contains("FUERTES") ||
                t.contains("ALERTA") || t.contains("OPORTUNIDAD") ->
                Formato.SENTIMIENTO
            else -> Formato.NOTICIA
        }
    }

    /** Líneas del diseño: cabecera, cuerpo partido y, si el
     *  aviso trae niveles, Entrada/Objetivo/Stop separados. */
    fun lineasDiseno(formato: Formato, titulo: String,
        texto: String): List<String> {
        val cuerpo = texto.lines().map { it.trim() }
            .filter { it.isNotBlank() }
            .filterNot { it.uppercase().startsWith("ANÁLISIS IA") }
        return listOf(formato.cabecera, titulo) + cuerpo
    }

    private fun envolver(texto: String, paint: Paint,
        ancho: Float): List<String> {
        val salida = ArrayList<String>()
        for (parrafo in texto.split("\n")) {
            var linea = ""
            for (palabra in parrafo.split(" ")) {
                val prueba = if (linea.isEmpty()) palabra
                    else "$linea $palabra"
                if (paint.measureText(prueba) > ancho &&
                    linea.isNotEmpty()) {
                    salida += linea; linea = palabra
                } else linea = prueba
            }
            if (linea.isNotEmpty()) salida += linea
        }
        return salida
    }

    /** Placa industrial del formato, dibujada con datos
     *  reales del aviso; nada inventado. */
    fun placa(ctx: Context, formato: Formato, titulo: String,
        texto: String): Bitmap {
        val w = 1080; val h = 720
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = 0xFF05090D.toInt(); c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        // Contorno turquesa de placa octogonal simplificada.
        p.style = Paint.Style.STROKE; p.strokeWidth = 10f
        p.color = 0xFF19C8D8.toInt()
        c.drawRoundRect(RectF(18f, 18f, w - 18f, h - 18f), 42f, 42f, p)
        p.style = Paint.Style.FILL
        // Cabecera del formato.
        p.color = formato.color
        c.drawRoundRect(RectF(18f, 18f, w - 18f, 118f), 42f, 42f, p)
        p.color = 0xFF05090D.toInt(); c.drawRect(18f, 76f, w - 18f, 118f, p)
        p.color = Color.WHITE; p.textSize = 46f
        p.isFakeBoldText = true
        c.drawText(formato.cabecera, 52f, 86f, p)
        // Zorro del icono a la derecha de la cabecera.
        runCatching {
            val zorro = BitmapFactory.decodeResource(
                ctx.resources, R.drawable.icono_zorro85)
            if (zorro != null) c.drawBitmap(zorro, null,
                RectF(w - 168f, 24f, w - 44f, 148f), p)
        }
        var y = 196f
        p.color = 0xFFF5F7FA.toInt(); p.textSize = 44f
        for (linea in envolver(titulo, p, w - 104f).take(2)) {
            c.drawText(linea, 52f, y, p); y += 56f
        }
        y += 14f
        p.isFakeBoldText = false; p.textSize = 38f
        p.color = 0xFFC7D3DE.toInt()
        val cuerpo = texto.lines().map { it.trim() }
            .filter { it.isNotBlank() }
            .filterNot { it.uppercase().startsWith("ANÁLISIS IA") }
            .joinToString("\n")
        for (linea in envolver(cuerpo, p, w - 104f)) {
            if (y > h - 108f) break
            val up = linea.uppercase()
            p.color = when {
                up.contains("ENTRADA") -> 0xFFF5F7FA.toInt()
                up.contains("OBJETIVO") -> 0xFF29E77E.toInt()
                up.contains("STOP") -> 0xFFE5484D.toInt()
                up.contains("FUERTES") -> 0xFF29E77E.toInt()
                up.contains("DÉBILES") || up.contains("DEBILES") ->
                    0xFFE5484D.toInt()
                else -> 0xFFC7D3DE.toInt()
            }
            p.isFakeBoldText = up.contains("ENTRADA") ||
                up.contains("MERCADOS AFECTADOS") ||
                up.contains("FUERTES")
            c.drawText(linea, 52f, y, p); y += 50f
        }
        p.isFakeBoldText = true; p.textSize = 34f
        p.color = 0xFFF18715.toInt()
        c.drawText("FĒNXĪ · SEÑALES INTELIGENTES", 52f, h - 44f, p)
        return bmp
    }

    /** Aplica el diseño a cualquier notificación existente
     *  sin quitar su información: icono zorro, color del
     *  formato, imagen de placa expandida y texto completo
     *  como resumen. */
    /** Lee título y texto ya puestos en el builder (extras
     *  de la notificación) para no perder información. */
    fun aplicar(ctx: Context,
        b: NotificationCompat.Builder): NotificationCompat.Builder {
        val previa = b.build()
        val titulo = previa.extras.getCharSequence(
            android.app.Notification.EXTRA_TITLE)?.toString()
            ?: "FĒNXĪ · ALERTA"
        val texto = previa.extras.getCharSequence(
            android.app.Notification.EXTRA_BIG_TEXT)?.toString()
            ?: previa.extras.getCharSequence(
                android.app.Notification.EXTRA_TEXT)?.toString()
            ?: titulo
        return aplicar(ctx, b, titulo, texto)
    }

    fun aplicar(ctx: Context, b: NotificationCompat.Builder,
        titulo: String, texto: String): NotificationCompat.Builder {
        val formato = formatoPara(titulo, texto)
        b.setSmallIcon(R.drawable.icono_zorro85)
            .setColor(formato.color)
            .setStyle(
                NotificationCompat.BigPictureStyle()
                    .bigPicture(placa(ctx, formato, titulo, texto))
                    .bigLargeIcon(null as Bitmap?)
                    .setSummaryText(texto)
            )
        runCatching {
            val zorro = BitmapFactory.decodeResource(
                ctx.resources, R.drawable.icono_zorro85)
            if (zorro != null) b.setLargeIcon(zorro)
        }
        return b
    }
}
