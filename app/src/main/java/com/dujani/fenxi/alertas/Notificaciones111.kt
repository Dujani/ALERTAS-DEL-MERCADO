// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.alertas

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.dujani.fenxi.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.min

/**
 * Fase 112: las notificaciones copian el mismo formato de
 * las tres imágenes de Dujani, elemento por elemento:
 * 1) NOTICIA tipo XRP: punto y activo con hora CDMX arriba,
 *    barras de impacto con su x/10, icono octogonal del
 *    activo, titular, variación grande con mini gráfica,
 *    PUBLICÓ/DECLARA a la derecha, correlación noticia-
 *    precio con barras, tono y fuentes, Entrada/Objetivo/
 *    Stop en tres columnas y pie con activo, hora y estado
 *    de verificación.
 * 2) IMPACTO ALTO tipo BTC: igual que la anterior con la
 *    pastilla roja IMPACTO ALTO, descripción, TAMBIÉN
 *    AFECTA e IMPACTO y CORRELACIÓN en dos columnas con
 *    sus barras de semáforo.
 * 3) ANÁLISIS IA · SENTIMIENTO: cabecera azul, tono, barra
 *    NEGATIVO/NEUTRAL/POSITIVO, MERCADOS AFECTADOS con
 *    icono, nombre, variación y Entrada/Objetivo/Stop de
 *    cada mercado, IA UNIVERSAL · 50 ALGORITMOS y barra
 *    de cálculo en segundo plano.
 * Android no permite Compose dentro de una notificación:
 * la tarjeta se dibuja como imagen con los datos reales
 * del aviso y se adjunta expandida (BigPictureStyle); el
 * texto completo queda en título, cuerpo y resumen, sin
 * quitar información. Sin dato real se declara SIN DATO,
 * nunca se inventa. Cada aviso va solo, sin grupo ni
 * resumen de grupo, para abrirse uno por uno y elegir
 * cuál abrir, como pidió Dujani en su video.
 */
object Notificaciones111 {
    enum class Formato(val cabecera: String, val color: Int) {
        SENTIMIENTO("ANÁLISIS IA · SENTIMIENTO", 0xFF3FA9D8.toInt()),
        IMPACTO("IMPACTO ALTO", 0xFFE5484D.toInt()),
        NOTICIA("NOTICIA · MERCADO AFECTADO", 0xFFF18715.toInt()),
        PERSISTENTE("NOTIFICACIÓN PERSISTENTE", 0xFF19C8D8.toInt())
    }

    /** Mercado afectado de la imagen de sentimiento. */
    data class Mercado112(
        val simbolo: String,
        val nombre: String = "",
        val variacion: String = "",
        val variacionPositiva: Boolean = true,
        val entrada: String = "SIN DATO",
        val objetivo: String = "SIN DATO",
        val stop: String = "SIN DATO"
    )

    /** Todos los campos de las tres tarjetas; vacío o
     *  SIN DATO cuando el aviso no trae ese dato real. */
    data class Datos112(
        val formato: Formato,
        val simbolo: String = "",
        val hora: String = "",
        val titular: String = "",
        val descripcion: String = "",
        val tambienAfecta: String = "",
        val oficial: String = "",
        val variacion: String = "",
        val variacionPositiva: Boolean = true,
        val serie: List<Double> = emptyList(),
        val par: String = "",
        val publico: String = "",
        val declara: String = "",
        val impacto: Double? = null,
        val correlacion: String = "",
        val correlacionFraccion: Float = 0f,
        val tono: String = "",
        val fuentes: Int = 0,
        val primaria: Boolean = false,
        val estado: String = "",
        val entrada: String = "SIN DATO",
        val objetivo: String = "SIN DATO",
        val stop: String = "SIN DATO",
        val tonoLinea: String = "",
        val mercados: List<Mercado112> = emptyList(),
        val detalle: String = ""
    )

    private val TURQUESA = 0xFF19C8D8.toInt()
    private val ROJO = 0xFFF04B4B.toInt()
    private val VERDE = 0xFF2EE66B.toInt()
    private val AMBAR = 0xFFF5A623.toInt()
    private val CREMA = 0xFFF5F7FA.toInt()
    private val GRIS = 0xFF9AA7B4.toInt()
    private val FONDO = 0xFF05080A.toInt()

    fun horaCdmx(ms: Long = System.currentTimeMillis()): String {
        val f = SimpleDateFormat("HH:mm", Locale("es", "MX"))
        f.timeZone = TimeZone.getTimeZone("America/Mexico_City")
        return f.format(Date(ms)) + " CDMX"
    }

    /** Formato que corresponde a cada aviso real. */
    fun formatoPara(titulo: String, texto: String): Formato {
        val t = (titulo + " " + texto).uppercase()
        return when {
            t.contains("NOTIFICACIÓN PERSISTENTE") ||
                t.contains("NOTIFICACION PERSISTENTE") ||
                t.contains("AVISO DE ATRASO") ||
                t.contains("AVISO DE PRUEBA") ||
                t.contains("LIBRERÍA MLC") ||
                t.contains("LIBRERIA MLC") ->
                Formato.PERSISTENTE
            t.contains("IMPACTO ALTO") -> Formato.IMPACTO
            t.contains("SENTIMIENTO") || t.contains("FUERTES") ||
                t.contains("OPORTUNIDAD") ||
                t.contains("RESUMEN") ||
                t.contains("MIEDO Y CODICIA") ->
                Formato.SENTIMIENTO
            // Alerta de un mercado (volumen, rango, niveles):
            // tarjeta NOTICIA de la imagen 1 con ese activo,
            // nunca placa generica vacia (captura fase 114).
            t.contains("VOLUMEN") || t.contains("ALERTA") ->
                Formato.NOTICIA
            else -> Formato.NOTICIA
        }
    }

    /** Líneas del diseño (compatibilidad fase 111). */
    fun lineasDiseno(formato: Formato, titulo: String,
        texto: String): List<String> {
        val cuerpo = texto.lines().map { it.trim() }
            .filter { it.isNotBlank() }
            .filterNot { it.uppercase().startsWith("ANÁLISIS IA") }
        return listOf(formato.cabecera, titulo) + cuerpo
    }

    /**
     * Arma los campos de la tarjeta desde el título y el
     * texto de un aviso genérico, sin perder información:
     * símbolo, impacto x/10, variación %, niveles y, si el
     * aviso trae FUERTES/DÉBILES, los mercados afectados.
     */
    fun datosDesdeTexto(titulo: String, texto: String): Datos112 {
        val formato = formatoPara(titulo, texto)
        val todo = titulo + "\n" + texto
        val impacto = Regex("""(\d+(?:[.,]\d+)?)\s*/\s*10""")
            .find(todo)?.groupValues?.get(1)
            ?.replace(',', '.')?.toDoubleOrNull()
            ?: Regex("""(\d+(?:[.,]\d+)?)\s*/\s*100""")
                .find(todo)?.groupValues?.get(1)
                ?.replace(',', '.')?.toDoubleOrNull()
                ?.div(10.0)
        val niveles = Regex(
            """ENTRADA\s+(\S+).*?OBJETIVO\s+(\S+).*?STOP\s+(\S+)""",
            RegexOption.IGNORE_CASE)
            .find(todo.replace("\n", " "))
        // Variacion firmada primero: el titular puede
        // traer otro porcentaje sin signo (FALLS 19%).
        val variacion = (Regex("""([+-]\d+(?:[.,]\d+)?)\s*%""")
            .find(texto) ?: Regex(
            """([+-]?\d+(?:[.,]\d+)?)\s*%""").find(texto))
            ?.groupValues?.get(1)
        val simboloTitulo = Regex("""·\s*([A-Z0-9&/]{2,10})\s*$""")
            .find(titulo.trim())?.groupValues?.get(1)
        val simboloTexto = Regex("""^([A-Z][A-Z0-9&/]{1,9})\b""")
            .find(texto.trim())?.groupValues?.get(1)
        val simbolo = listOf(simboloTitulo, simboloTexto)
            .firstOrNull { it != null && it !in setOf(
                "FĒNXĪ", "ALERTA", "ANÁLISIS", "FUERTES",
                "NOTICIA") } ?: ""
        val mercados = ArrayList<Mercado112>()
        Regex("""FUERTES\s+([^·\n]+)""").find(texto)
            ?.groupValues?.get(1)?.split(",")
            ?.map { it.trim().uppercase() }
            ?.filter { it.isNotBlank() }?.take(2)
            ?.forEach { mercados += Mercado112(it, it) }
        Regex("""DÉBILES\s+([^·\n]+)|DEBILES\s+([^·\n]+)""")
            .find(texto)?.let { m ->
                (m.groupValues[1].ifBlank { m.groupValues[2] })
                    .split(",").map { it.trim().uppercase() }
                    .filter { it.isNotBlank() }.take(2)
                    .forEach {
                        mercados += Mercado112(it, it,
                            variacionPositiva = false)
                    }
            }
        if (mercados.isEmpty())
            Regex("""MÁS (FUERTE|DÉBIL)\s+([A-Z0-9&/]+)\s+([+-]?\d+(?:[.,]\d+)?)%""")
                .findAll(texto.uppercase()).forEach { m ->
                    val v = m.groupValues[3].replace(',', '.')
                        .toDoubleOrNull() ?: 0.0
                    mercados += Mercado112(m.groupValues[2],
                        m.groupValues[2],
                        String.format(Locale.US, "%+.2f %%", v),
                        v >= 0)
                }
        if (mercados.isEmpty() && simbolo.isNotBlank())
            mercados += Mercado112(simbolo, simbolo,
                variacion?.let { "$it %" } ?: "",
                !(variacion?.startsWith("-") ?: false),
                niveles?.groupValues?.get(1) ?: "SIN DATO",
                niveles?.groupValues?.get(2) ?: "SIN DATO",
                niveles?.groupValues?.get(3) ?: "SIN DATO")
        val lineas = texto.lines().map { it.trim() }
            .filter { it.isNotBlank() }
            .filterNot { it.uppercase()
                .startsWith("ANÁLISIS IA") }
            .filterNot { it.uppercase()
                .startsWith("MERCADOS AFECTADOS") }
        return Datos112(
            formato = formato,
            simbolo = simbolo,
            hora = horaCdmx(),
            titular = lineas.firstOrNull() ?: titulo,
            descripcion = lineas.drop(1).joinToString("\n"),
            variacion = variacion?.let {
                val v = it.replace(',', '.').toDoubleOrNull()
                if (v == null) "" else String.format(
                    Locale.US, "%+.2f %%", v)
            } ?: "",
            variacionPositiva =
                !(variacion?.startsWith("-") ?: false),
            par = if (simbolo.isNotBlank())
                "$simbolo / USD · 24H" else "",
            impacto = impacto,
            tono = Regex("""TONO\s+([A-ZÁÉÍÓÚ]+)""")
                .find(todo.uppercase())?.groupValues?.get(1)
                ?: "",
            entrada = niveles?.groupValues?.get(1)
                ?: "SIN DATO",
            objetivo = niveles?.groupValues?.get(2)
                ?: "SIN DATO",
            stop = niveles?.groupValues?.get(3) ?: "SIN DATO",
            tonoLinea = lineas.firstOrNull() ?: titulo,
            mercados = mercados,
            detalle = texto
        )
    }

    // ---------- Dibujo de la tarjeta, como las imágenes ----------

    private fun envolver(texto: String, paint: Paint,
        ancho: Float): List<String> {
        val salida = ArrayList<String>()
        for (parrafo in texto.split("\n")) {
            var linea = ""
            for (palabra in parrafo.split(" ")) {
                if (palabra.isBlank()) continue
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

    private fun octogono(cx: Float, cy: Float, r: Float): Path {
        val p = Path()
        val corte = r * 0.42f
        val pts = listOf(
            cx - r + corte to cy - r, cx + r - corte to cy - r,
            cx + r to cy - r + corte, cx + r to cy + r - corte,
            cx + r - corte to cy + r, cx - r + corte to cy + r,
            cx - r to cy + r - corte, cx - r to cy - r + corte)
        p.moveTo(pts[0].first, pts[0].second)
        pts.drop(1).forEach { p.lineTo(it.first, it.second) }
        p.close()
        return p
    }

    private fun placaBase(c: Canvas, w: Int, h: Int,
        acento: Int) {
        // Fase 133 (capturas de Dujani): fiel a sus
        // imagenes ejemplo, diseno industrial mismo
        // grosor y altura: placa oscura azulada con
        // degradado y rejilla tenue cubriendo todo el
        // rectangulo de la notificacion, contorno
        // octogonal turquesa doble al borde, sin zonas
        // grises ni negras fuera del contorno.
        val corte = 44f
        fun marcoDe(inset: Float, corteI: Float) = Path().apply {
            moveTo(inset + corteI, inset)
            lineTo(w - inset - corteI, inset)
            lineTo(w - inset, inset + corteI)
            lineTo(w - inset, h - inset - corteI)
            lineTo(w - inset - corteI, h - inset)
            lineTo(inset + corteI, h - inset)
            lineTo(inset, h - inset - corteI)
            lineTo(inset, inset + corteI); close()
        }
        val marco = marcoDe(4f, corte)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, 0f, 0f, h.toFloat(),
            intArrayOf(0xFF0B1620.toInt(), FONDO,
                0xFF020507.toInt()), null,
            Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        p.shader = null
        p.color = TURQUESA; p.alpha = 14
        p.strokeWidth = 1.5f; p.style = Paint.Style.STROKE
        var gx = 90f
        while (gx < w) {
            c.drawLine(gx, 0f, gx, h.toFloat(), p); gx += 90f
        }
        var gy = 90f
        while (gy < h) {
            c.drawLine(0f, gy, w.toFloat(), gy, p); gy += 90f
        }
        p.alpha = 255; p.color = TURQUESA; p.strokeWidth = 7f
        c.drawPath(marco, p)
        p.strokeWidth = 2.5f; p.alpha = 170
        c.drawPath(marcoDe(16f, corte - 10f), p)
        p.alpha = 90; p.color = acento; p.strokeWidth = 2f
        c.drawPath(marcoDe(24f, corte - 16f), p)
        p.alpha = 255; p.style = Paint.Style.FILL
        p.color = 0xFF2A3944.toInt()
        listOf(42f to 42f, w - 42f to 42f,
            42f to h - 42f, w - 42f to h - 42f)
            .forEach { (x, y) -> c.drawCircle(x, y, 9f, p) }
    }

    /** Fase 133: letra y numeros adaptados al ancho
     *  real de la notificacion; si no cabe a su
     *  tamano se reduce hasta caber dentro del
     *  contorno, sin salirse ni encimarse. */
    private fun textoAjustado(c: Canvas, p: Paint,
        s: String, x: Float, y: Float, anchoMax: Float,
        color: Int, tam: Float,
        alineacion: Paint.Align = Paint.Align.LEFT) {
        p.textSize = tam; p.isFakeBoldText = true
        val ancho = p.measureText(s)
        val tamFinal = if (ancho > anchoMax && ancho > 0f)
            tam * anchoMax / ancho else tam
        texto(c, p, s, x, y, color, tamFinal,
            alineacion = alineacion)
    }

    private fun barras(c: Canvas, x: Float, y: Float,
        ancho: Float, fraccion: Float, color: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val seg = 10
        val hueco = 6f
        val sw = (ancho - hueco * (seg - 1)) / seg
        val encendidos = (fraccion.coerceIn(0f, 1f) * seg)
            .toInt().coerceIn(0, seg)
        for (i in 0 until seg) {
            p.color = color
            p.alpha = if (i < encendidos) 255 else 46
            val sx = x + i * (sw + hueco)
            c.drawRoundRect(RectF(sx, y, sx + sw, y + 26f),
                5f, 5f, p)
        }
        p.alpha = 255
    }

    private fun iconoActivo(c: Canvas, simbolo: String,
        cx: Float, cy: Float, r: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.style = Paint.Style.STROKE; p.strokeWidth = 6f
        p.color = TURQUESA
        c.drawPath(octogono(cx, cy, r), p)
        p.style = Paint.Style.FILL
        p.color = 0xFF0A1116.toInt()
        c.drawPath(octogono(cx, cy, r - 7f), p)
        val (glifo, color) = when (simbolo.uppercase()) {
            "BTC" -> "₿" to 0xFFF7931A.toInt()
            "ETH" -> "Ξ" to 0xFF8FA8D8.toInt()
            "XRP" -> "X" to CREMA
            "SOL" -> "◎" to 0xFF9945FF.toInt()
            "DOGE" -> "Ð" to 0xFFC2A633.toInt()
            "ORO" -> "Au" to AMBAR
            else -> simbolo.uppercase().take(4) to AMBAR
        }
        p.color = color; p.isFakeBoldText = true
        p.textAlign = Paint.Align.CENTER
        p.textSize = if (glifo.length > 2) r * 0.62f
            else r * 1.05f
        c.drawText(glifo, cx,
            cy + p.textSize * 0.36f, p)
        p.textAlign = Paint.Align.LEFT
    }

    private fun texto(c: Canvas, p: Paint, s: String,
        x: Float, y: Float, color: Int, tam: Float,
        negrita: Boolean = true,
        alineacion: Paint.Align = Paint.Align.LEFT): Float {
        p.color = color; p.textSize = tam
        p.isFakeBoldText = negrita; p.textAlign = alineacion
        c.drawText(s, x, y, p)
        p.textAlign = Paint.Align.LEFT
        return y
    }

    private fun bloque(c: Canvas, p: Paint, s: String,
        x: Float, y: Float, ancho: Float, color: Int,
        tam: Float, negrita: Boolean = true,
        maxLineas: Int = 6, salto: Float = tam * 1.32f): Float {
        p.textSize = tam; p.isFakeBoldText = negrita
        var yy = y
        for (linea in envolver(s, p, ancho).take(maxLineas)) {
            texto(c, p, linea, x, yy, color, tam, negrita)
            yy += salto
        }
        return yy
    }

    private fun niveles(c: Canvas, p: Paint, w: Int,
        y: Float, entrada: String, objetivo: String,
        stop: String): Float {
        val cols = listOf(
            Triple("ENTRADA", entrada, CREMA),
            Triple("OBJETIVO", objetivo, VERDE),
            Triple("STOP", stop, ROJO))
        cols.forEachIndexed { i, (etiqueta, valor, color) ->
            val cx = w * (i + 0.5f) / 3f
            textoAjustado(c, p, etiqueta, cx, y,
                w / 3f - 28f, GRIS, 40f,
                Paint.Align.CENTER)
            // Fase 131: el valor se ajusta a su columna;
            // antes valores largos como
            // $ 25,376.0929 USD se salian del contorno y
            // se encimaban con la columna vecina.
            p.textSize = 42f; p.isFakeBoldText = true
            val anchoValor = p.measureText(valor)
            val maxColumna = w / 3f - 28f
            val tamValor = if (anchoValor > maxColumna)
                42f * maxColumna / anchoValor else 42f
            texto(c, p, valor, cx, y + 58f, color, tamValor,
                alineacion = Paint.Align.CENTER)
        }
        return y + 58f
    }

    private fun spark(c: Canvas, serie: List<Double>,
        x: Float, y: Float, ancho: Float, alto: Float,
        positivo: Boolean) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        if (serie.size < 2) {
            texto(c, p, "SIN SERIE REAL TODAVÍA", x,
                y + alto * 0.62f, ROJO, 30f)
            return
        }
        val minV = serie.min(); val maxV = serie.max()
        val rango = max(maxV - minV, 1e-9)
        val camino = Path()
        serie.forEachIndexed { i, v ->
            val px = x + ancho * i / (serie.size - 1)
            val py = y + alto -
                ((v - minV) / rango * alto).toFloat()
            if (i == 0) camino.moveTo(px, py)
            else camino.lineTo(px, py)
        }
        p.style = Paint.Style.STROKE; p.strokeWidth = 5f
        p.color = if (positivo) VERDE else ROJO
        c.drawPath(camino, p)
        p.style = Paint.Style.FILL
    }

    /** Tarjeta noticia/impacto, imágenes 1 y 2. */
    private fun placaNoticia(d: Datos112): Bitmap {
        val w = 1080
        // Fase 133: alto adaptado al area real de la
        // notificacion abierta para abarcar todo el
        // ancho y todo el largo sin aplastarse.
        val h = if (d.formato == Formato.IMPACTO) 1040 else 960
        val bmp = Bitmap.createBitmap(w, h,
            Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val acento = if ((d.impacto ?: 0.0) >= 7.0 ||
            d.formato == Formato.IMPACTO) ROJO else AMBAR
        placaBase(c, w, h, acento)
        var y = 84f
        // Arriba: punto, activo y hora; derecha impacto.
        p.color = acento
        c.drawCircle(76f, y - 14f, 17f, p)
        texto(c, p, "${d.simbolo.ifBlank { "FĒNXĪ" }} · " +
            d.hora.ifBlank { horaCdmx() }, 112f, y, acento, 40f)
        if (d.formato == Formato.IMPACTO) {
            p.color = ROJO
            c.drawRoundRect(RectF(w - 430f, y - 58f,
                w - 56f, y + 22f), 22f, 22f, p)
            texto(c, p, "🔥 IMPACTO ALTO", w - 243f, y - 4f,
                Color.WHITE, 40f,
                alineacion = Paint.Align.CENTER)
        } else if (d.impacto != null) {
            barras(c, w - 470f, y - 40f, 300f,
                (d.impacto / 10).toFloat(), ROJO)
            texto(c, p, String.format(Locale.US,
                "%.1f / 10", d.impacto), w - 56f, y, AMBAR,
                42f, alineacion = Paint.Align.RIGHT)
        }
        y += 56f
        // Icono octogonal y titular (y descripción impacto).
        iconoActivo(c, d.simbolo.ifBlank { "FĒNXĪ" },
            140f, y + 78f, 82f)
        var ty = bloque(c, p, d.titular.uppercase(), 258f,
            y + 52f, w - 258f - 56f, CREMA, 47f,
            maxLineas = 4, salto = 60f)
        if (d.formato == Formato.IMPACTO &&
            d.descripcion.isNotBlank())
            ty = bloque(c, p, d.descripcion.uppercase(),
                258f, ty + 6f, w - 258f - 56f, GRIS, 36f,
                negrita = false, maxLineas = 3, salto = 48f)
        if (d.tambienAfecta.isNotBlank())
            ty = bloque(c, p, "TAMBIÉN AFECTA: " +
                d.tambienAfecta.uppercase(), 258f, ty + 4f,
                w - 258f - 56f, AMBAR, 36f, maxLineas = 2)
        if (d.oficial.isNotBlank())
            ty = bloque(c, p, d.oficial.uppercase(), 258f,
                ty + 4f, w - 258f - 56f, VERDE, 34f,
                maxLineas = 2)
        y = max(y + 176f, ty + 8f)
        // Variación y mini gráfica; PUBLICÓ/DECLARA derecha.
        val colorVar = if (d.variacionPositiva) VERDE else ROJO
        texto(c, p, d.variacion.ifBlank { "SIN DATO" }, 64f,
            y + 58f, if (d.variacion.isBlank()) ROJO
            else colorVar, 64f)
        spark(c, d.serie, 64f, y + 84f, 400f, 92f,
            d.variacionPositiva)
        texto(c, p, d.par.ifBlank {
            "${d.simbolo} / USD · 24H" }, 64f, y + 228f,
            GRIS, 34f)
        if (d.publico.isNotBlank()) {
            texto(c, p, "PUBLICÓ:", w - 64f, y + 20f, AMBAR,
                36f, alineacion = Paint.Align.RIGHT)
            bloqueDerecha(c, p, d.publico.uppercase(),
                w - 64f, y + 72f, 430f, AMBAR, 38f)
        }
        if (d.declara.isNotBlank())
            bloqueDerecha(c, p,
                "DECLARA: " + d.declara.uppercase(),
                w - 64f, y + 150f, 430f,
                0xFF5B8DEF.toInt(), 36f)
        y += 244f
        // Impacto y correlación con barras de semáforo.
        if (d.formato == Formato.IMPACTO) {
            texto(c, p, "IMPACTO", 64f, y, GRIS, 34f)
            textoAjustado(c, p,
                "CORRELACIÓN NOTICIA-PRECIO",
                w / 2f + 24f, y, w / 2f - 88f, GRIS, 34f)
            texto(c, p, d.impacto?.let {
                String.format(Locale.US, "%.1f / 10", it)
            } ?: "SIN DATO", 64f, y + 64f, acento, 54f)
            textoAjustado(c, p, d.correlacion.ifBlank {
                "SIN DATO REAL DE PRECIO" }, w / 2f + 24f,
                y + 64f, w / 2f - 88f,
                if (d.correlacion.isBlank()) ROJO
                else VERDE, 50f)
            barras(c, 64f, y + 88f, w / 2f - 110f,
                ((d.impacto ?: 0.0) / 10).toFloat(), acento)
            barras(c, w / 2f + 24f, y + 88f, w / 2f - 110f,
                d.correlacionFraccion,
                if (d.correlacion.isBlank()) ROJO else VERDE)
            y += 150f
        } else {
            texto(c, p, "CORRELACIÓN NOTICIA-PRECIO: " +
                d.correlacion.ifBlank { "SIN DATO REAL" },
                64f, y + 30f, GRIS, 38f)
            barras(c, w - 400f, y, 336f,
                d.correlacionFraccion, AMBAR)
            y += 76f
        }
        if (d.tono.isNotBlank() || d.fuentes > 0)
            texto(c, p, "TONO " + d.tono.uppercase() +
                " · " + d.fuentes + " FUENTE(S)" +
                if (d.primaria) " · PRIMARIA OFICIAL" else "",
                64f, y + 24f, GRIS, 34f)
        y += 84f
        y = niveles(c, p, w, y, d.entrada, d.objetivo,
            d.stop) + 78f
        // Pie: activo y hora; derecha verificación.
        p.color = acento
        c.drawCircle(76f, y - 14f, 16f, p)
        texto(c, p, "${d.simbolo.ifBlank { "FĒNXĪ" }} · " +
            d.hora.ifBlank { horaCdmx() }, 112f, y, acento,
            40f)
        if (d.estado.isNotBlank())
            texto(c, p, d.estado.uppercase() + "  ›",
                w - 64f, y,
                if (d.estado.uppercase()
                        .contains("NO VERIFICADA")) ROJO
                    else VERDE, 40f,
                alineacion = Paint.Align.RIGHT)
        return bmp
    }

    private fun bloqueDerecha(c: Canvas, p: Paint,
        s: String, xDerecha: Float, y: Float,
        ancho: Float, color: Int, tam: Float) {
        p.textSize = tam; p.isFakeBoldText = true
        var yy = y
        for (linea in envolver(s, p, ancho).take(2)) {
            texto(c, p, linea, xDerecha, yy, color, tam,
                alineacion = Paint.Align.RIGHT)
            yy += tam * 1.3f
        }
    }

    /** Tarjeta sentimiento, imagen 3. */
    private fun placaSentimiento(d: Datos112): Bitmap {
        val w = 1080
        val mercados = d.mercados.take(3)
            .ifEmpty { listOf(Mercado112(
                d.simbolo.ifBlank { "FĒNXĪ" },
                d.titular)) }
        // Fase 131: altura calculada con el avance real
        // de cada mercado; antes 560 + 210 por mercado
        // recortaba el ultimo mercado y la barra de
        // calculo se encimaba sobre sus niveles.
        val h = 640 + mercados.size * 204
        val bmp = Bitmap.createBitmap(w, h,
            Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        placaBase(c, w, h, TURQUESA)
        var y = 92f
        texto(c, p, "⚙", 70f, y, AMBAR, 58f)
        textoAjustado(c, p, "ANÁLISIS IA · SENTIMIENTO",
            148f, y, w - 148f - 56f,
            0xFF3FA9D8.toInt(), 48f)
        y += 58f
        y = bloque(c, p,
            d.tonoLinea.ifBlank { d.titular }.uppercase(),
            64f, y, w - 128f, CREMA, 42f,
            maxLineas = 2, salto = 52f) + 12f
        // Barra NEGATIVO / NEUTRAL / POSITIVO.
        val tonoUp = (d.tono + " " + d.tonoLinea).uppercase()
        val posicion = when {
            tonoUp.contains("POSITIVO") -> 0.82f
            tonoUp.contains("NEGATIVO") -> 0.18f
            else -> 0.5f
        }
        p.shader = LinearGradient(64f, 0f, w - 64f, 0f,
            intArrayOf(ROJO, AMBAR, VERDE), null,
            Shader.TileMode.CLAMP)
        c.drawRoundRect(RectF(64f, y, w - 64f, y + 30f),
            15f, 15f, p)
        p.shader = null
        p.style = Paint.Style.STROKE; p.strokeWidth = 4f
        p.color = TURQUESA
        c.drawRoundRect(RectF(64f, y, w - 64f, y + 30f),
            15f, 15f, p)
        p.style = Paint.Style.FILL; p.color = CREMA
        val mx = 64f + (w - 128f) * posicion
        c.drawCircle(mx, y + 15f, 17f, p)
        y += 68f
        texto(c, p, "NEGATIVO", 64f, y, ROJO, 34f)
        texto(c, p, "NEUTRAL", w / 2f, y, GRIS, 34f,
            alineacion = Paint.Align.CENTER)
        texto(c, p, "POSITIVO", w - 64f, y, VERDE, 34f,
            alineacion = Paint.Align.RIGHT)
        y += 64f
        textoAjustado(c, p, "MERCADOS AFECTADOS",
            64f, y, w - 128f, AMBAR, 46f)
        y += 26f
        for (m in mercados) {
            iconoActivo(c, m.simbolo, 128f, y + 62f, 62f)
            bloque(c, p, (m.simbolo + if (m.nombre
                    .isNotBlank() &&
                    !m.nombre.equals(m.simbolo, true))
                " · " + m.nombre else "").uppercase(),
                224f, y + 58f, w - 224f - 240f, CREMA, 40f,
                maxLineas = 2, salto = 50f)
            if (m.variacion.isNotBlank())
                texto(c, p, m.variacion, w - 64f, y + 58f,
                    if (m.variacionPositiva) VERDE else ROJO,
                    40f, alineacion = Paint.Align.RIGHT)
            y = niveles(c, p, w, y + 122f, m.entrada,
                m.objetivo, m.stop) + 24f
        }
        textoAjustado(c, p, "IA UNIVERSAL · " +
            "50 ALGORITMOS · TODO EL MERCADO", 64f,
            y + 34f, w - 128f, AMBAR, 42f)
        y += 88f
        y = bloque(c, p, "CALCULANDO EN SEGUNDO PLANO " +
            "CON DATOS REALES.. LA PANTALLA SIGUE " +
            "RESPONDIENDO", 64f, y, w - 128f, GRIS, 34f,
            negrita = false, maxLineas = 2, salto = 46f)
        // Barra de cálculo segmentada ámbar.
        barras(c, 64f, min(y + 16f, h - 84f), w - 128f,
            0.45f, AMBAR)
        return bmp
    }

    // Fase 116: imagen del zorro decodificada una sola
    // vez y muestreada a su tamano visible (256), guardada
    // para reutilizar; decodificarla entera en cada
    // notificacion disparaba la memoria.
    @Volatile private var zorroCache116:
        android.graphics.Bitmap? = null
    private fun zorro116(ctx: Context):
        android.graphics.Bitmap? {
        zorroCache116?.let { return it }
        val opciones = BitmapFactory.Options().apply {
            inSampleSize = 2 }
        val bmp = BitmapFactory.decodeResource(
            ctx.resources, R.drawable.icono_zorro85, opciones)
        zorroCache116 = bmp
        return bmp
    }

    /** Placa persistente: mismo diseño industrial, sin
     *  fingir que es una tarjeta de sentimiento. */
    private fun placaPersistente(ctx: Context,
        d: Datos112): Bitmap {
        val w = 1080; val h = 600
        val bmp = Bitmap.createBitmap(w, h,
            Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        placaBase(c, w, h, TURQUESA)
        runCatching {
            val zorro = zorro116(ctx)
            if (zorro != null) c.drawBitmap(zorro, null,
                RectF(w - 300f, 56f, w - 70f, 286f), p)
        }
        texto(c, p, "FĒNXĪ", 64f, 130f, AMBAR, 62f)
        bloque(c, p, "NOTIFICACIÓN PERSISTENTE", 64f, 208f,
            w - 400f, CREMA, 52f, maxLineas = 2, salto = 64f)
        var y = bloque(c, p,
            d.detalle.ifBlank { d.titular }, 64f, 356f,
            w - 128f, GRIS, 42f, negrita = false,
            maxLineas = 3, salto = 56f)
        texto(c, p, "VIGILANCIA ACTIVA EN SEGUNDO PLANO",
            64f, y + 36f, VERDE, 38f)
        texto(c, p, "FĒNXĪ · SEÑALES INTELIGENTES", 64f,
            h - 64f, AMBAR, 38f)
        return bmp
    }

    /** Fase 133: vista cerrada y flotante con su
     *  propio diseno industrial adaptado a su alto
     *  real (64dp), todo el ancho y todo el largo
     *  sin aplastar la tarjeta completa. */
    fun placaResumen133(d: Datos112): Bitmap {
        val w = 1080; val h = 192
        val bmp = Bitmap.createBitmap(w, h,
            Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        placaBase(c, w, h, d.formato.color)
        val acento = d.formato.color
        p.color = acento
        c.drawCircle(64f, 62f, 15f, p)
        textoAjustado(c, p, d.formato.cabecera +
            if (d.simbolo.isNotBlank())
                " · " + d.simbolo.uppercase() else "",
            96f, 78f, w - 96f - 250f, acento, 42f)
        if (d.variacion.isNotBlank())
            textoAjustado(c, p, d.variacion, w - 56f, 78f,
                230f, if (d.variacionPositiva) VERDE
                else ROJO, 42f, Paint.Align.RIGHT)
        textoAjustado(c, p,
            d.titular.ifBlank { d.tonoLinea }.uppercase(),
            64f, 142f, w - 128f, CREMA, 40f)
        return bmp
    }

    fun placa(ctx: Context, d: Datos112): Bitmap =
        when (d.formato) {
            Formato.SENTIMIENTO -> placaSentimiento(d)
            Formato.PERSISTENTE -> placaPersistente(ctx, d)
            else -> placaNoticia(d)
        }

    /** Compatibilidad fase 111. */
    fun placa(ctx: Context, formato: Formato, titulo: String,
        texto: String): Bitmap =
        placa(ctx, datosDesdeTexto(titulo, texto)
            .copy(formato = formato))

    /**
     * Aplica la tarjeta a la notificación: imagen expandida
     * con el formato de las imágenes, texto completo como
     * resumen y sin grupo, para abrirse una por una.
     */
    fun aplicarDatos(ctx: Context,
        b: NotificationCompat.Builder, d: Datos112,
        titulo: String, texto: String):
        NotificationCompat.Builder {
        // Fase 114 (captura 1000517131): BigPictureStyle
        // colapsado solo muestra texto plano y Android
        // agrupa todas en un bloque. Vista personalizada
        // con la tarjeta exacta colapsada y expandida, y
        // grupo unico por aviso para que no se agrupen y
        // se abra una por una eligiendo cual abrir.
        val tarjeta = placa(ctx, d)
        // Fase 131: alturas fijas de la vista cerrada,
        // abierta y flotante con fitXY; antes
        // match_parent dejaba que Android midiera la
        // tarjeta cuadrada por su aspecto y recortaba
        // la parte de abajo. Asi se ve completa, todo
        // el ancho y todo el largo de la notificacion,
        // sin zorro a la derecha ni negro fuera del
        // contorno azul.
        val resumen = placaResumen133(d)
        val vista = RemoteViews(ctx.packageName,
            R.layout.notificacion_tarjeta131)
        vista.setImageViewBitmap(R.id.tarjeta114, resumen)
        val vistaGrande = RemoteViews(ctx.packageName,
            R.layout.notificacion_tarjeta114)
        vistaGrande.setImageViewBitmap(R.id.tarjeta114,
            tarjeta)
        val vistaFlotante = RemoteViews(ctx.packageName,
            R.layout.notificacion_tarjeta131)
        vistaFlotante.setImageViewBitmap(R.id.tarjeta114,
            resumen)
        b.setSmallIcon(R.drawable.icono_zorro85)
            .setColor(d.formato.color)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setGroup("fenxi114-" + System.nanoTime())
            .setGroupSummary(false)
            .setCustomContentView(vista)
            .setCustomBigContentView(vistaGrande)
            .setCustomHeadsUpContentView(vistaFlotante)
        // Fase 127: sin icono grande a la derecha y sin
        // cabecera decorada; todo lo que este fuera del
        // contorno se quita y la tarjeta abarca todo el
        // largo, abierta y cerrada. Solo queda el icono
        // pequeno de la izquierda que pone el sistema.
        return b
    }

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
        titulo: String, texto: String): NotificationCompat.Builder =
        aplicarDatos(ctx, b, datosDesdeTexto(titulo, texto),
            titulo, texto)
}
