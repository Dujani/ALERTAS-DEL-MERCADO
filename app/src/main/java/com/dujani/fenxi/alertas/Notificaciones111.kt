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
        val detalle: String = "",
        // Fase 149: linea de la maquina del tiempo con
        // el ultimo resultado ya calculado (objetivo,
        // stop y abierta en porcentaje, R promedio,
        // sesiones reales y repeticiones) o su
        // PROXIMAMENTE sin dato; nunca bloquea el envio.
        val maquinaTiempo149: String = ""
    )

    private val TURQUESA = 0xFF19C8D8.toInt()
    private val ROJO = 0xFFF04B4B.toInt()
    private val VERDE = 0xFF2EE66B.toInt()
    private val AMBAR = 0xFFF5A623.toInt()
    private val CREMA = 0xFFF5F7FA.toInt()
    private val GRIS = 0xFF9AA7B4.toInt()
    private val FONDO = 0xFF17202A.toInt()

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
            detalle = texto,
            maquinaTiempo149 = lineas.firstOrNull {
                it.uppercase().contains(
                    "MÁQUINA DEL TIEMPO") ||
                    it.uppercase().contains(
                        "MAQUINA DEL TIEMPO") }
                ?: if (niveles != null &&
                    simbolo.isNotBlank())
                    com.dujani.fenxi.analisis
                        .MaquinaTiempo149
                        .ultimoTexto149(simbolo)
                else ""
        )
    }

    // ---------- Fase 135: clonacion con el skill ----------
    // Forense de las imagenes ejemplo de Dujani
    // (1000517074 sentimiento 926x803, 1000517072 impacto
    // 926x913, 1000517073 noticia 926x655 y la lamina
    // apilada 1408x1760): fondo casi negro azulado
    // #0A0C0B, contorno octogonal turquesa fino al borde
    // con brillo interior, rejilla tenue, cabecera con
    // punto y activo/hora a la izquierda y pastilla o
    // barras a la derecha, icono octogonal del activo,
    // titular grande, fila media en tres columnas
    // (variacion+mini grafica, impacto, correlacion),
    // niveles Entrada/Objetivo/Stop en franja inferior
    // con separadores y pie con activo/hora y estado.
    // Lienzo 1440x1024: la misma proporcion que el area
    // real de la notificacion abierta (360x256dp), para
    // que fitXY no estire ni deforme la tarjeta; la
    // cerrada 1440x256 (360x64dp). Clase E, no 1:1;
    // la captura de Dujani manda.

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

    private fun fuente(p: Paint) {
        p.typeface = com.dujani.fenxi.ajustes.Fuentes54
            .typefaceActual?.let {
                android.graphics.Typeface.create(it,
                    android.graphics.Typeface.BOLD) }
            ?: android.graphics.Typeface.DEFAULT_BOLD
        p.letterSpacing = 0.02f
    }

    // Fase 139: informacion en toda la notificacion,
    // sin fondo negro y sin contorno azul arriba.
    // Captura 1000517662: el fondo negro ocupaba casi
    // toda la tarjeta y la franja azul superior se veia
    // como un contorno en medio. Correccion: placa
    // industrial grafito/cobre de borde a borde, sin
    // franja superior ni contorno negro, con un unico
    // contorno alrededor de la notificacion y la
    // informacion adaptada dentro ocupando todo el
    // ancho y todo el largo que Android entrega. El
    // marco, el icono pequeno y la hora los pone el
    // sistema; eso no lo quita la aplicacion.
    private fun placaBase(c: Canvas, w: Int, h: Int,
        acento: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, 0f, w.toFloat(),
            h.toFloat(),
            intArrayOf(0xFF26313D.toInt(), 0xFF17202A.toInt(),
                0xFF1E2A33.toInt()), null,
            Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        p.shader = null
        p.color = TURQUESA; p.alpha = 14
        p.strokeWidth = 1.5f; p.style = Paint.Style.STROKE
        var gx = 120f
        while (gx < w) {
            c.drawLine(gx, 0f, gx, h.toFloat(), p); gx += 120f
        }
        var gy = 120f
        while (gy < h) {
            c.drawLine(0f, gy, w.toFloat(), gy, p); gy += 120f
        }
        // Unico contorno: alrededor de la notificacion.
        p.alpha = 255; p.color = acento; p.strokeWidth = 5f
        c.drawRect(3f, 3f, w - 3f, h - 3f, p)
        p.color = 0xFFD98A4A.toInt(); p.alpha = 150
        p.strokeWidth = 2f
        c.drawRect(10f, 10f, w - 10f, h - 10f, p)
        p.alpha = 255; p.style = Paint.Style.FILL
    }

    /** Letra y numeros adaptados al ancho real dentro
     *  del contorno; se reduce hasta caber. */
    private fun textoAjustado(c: Canvas, p: Paint,
        s: String, x: Float, y: Float, anchoMax: Float,
        color: Int, tam: Float,
        alineacion: Paint.Align = Paint.Align.LEFT) {
        fuente(p)
        p.textSize = tam; p.isFakeBoldText = true
        val ancho = p.measureText(s)
        val tamFinal = if (ancho > anchoMax && ancho > 0f)
            tam * anchoMax / ancho else tam
        texto(c, p, s, x, y, color, tamFinal,
            alineacion = alineacion)
    }

    private fun barras(c: Canvas, x: Float, y: Float,
        ancho: Float, fraccion: Float, color: Int,
        alto: Float = 30f) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val seg = 10
        val hueco = 7f
        val sw = (ancho - hueco * (seg - 1)) / seg
        val encendidos = (fraccion.coerceIn(0f, 1f) * seg)
            .toInt().coerceIn(0, seg)
        for (i in 0 until seg) {
            p.color = color
            p.alpha = if (i < encendidos) 255 else 46
            val sx = x + i * (sw + hueco)
            c.drawRoundRect(RectF(sx, y, sx + sw, y + alto),
                5f, 5f, p)
        }
        p.alpha = 255
    }

    private fun iconoActivo(c: Canvas, simbolo: String,
        cx: Float, cy: Float, r: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.style = Paint.Style.FILL
        p.color = 0xFF05090C.toInt()
        c.drawPath(octogono(cx, cy, r), p)
        p.style = Paint.Style.STROKE; p.strokeWidth = 6f
        p.color = TURQUESA
        c.drawPath(octogono(cx, cy, r), p)
        p.strokeWidth = 2f; p.alpha = 140
        c.drawPath(octogono(cx, cy, r - 12f), p)
        p.alpha = 255; p.style = Paint.Style.FILL
        val (glifo, color) = when (simbolo.uppercase()) {
            "BTC" -> "₿" to 0xFFF7931A.toInt()
            "ETH" -> "Ξ" to 0xFF8FA8D8.toInt()
            "XRP" -> "X" to CREMA
            "SOL" -> "◎" to 0xFF9945FF.toInt()
            "DOGE" -> "Ð" to 0xFFC2A633.toInt()
            "ORO" -> "Au" to AMBAR
            else -> simbolo.uppercase().take(4) to AMBAR
        }
        fuente(p)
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
        fuente(p)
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
        fuente(p)
        p.textSize = tam; p.isFakeBoldText = negrita
        var yy = y
        for (linea in envolver(s, p, ancho).take(maxLineas)) {
            texto(c, p, linea, x, yy, color, tam, negrita)
            yy += salto
        }
        return yy
    }

    private fun bloqueDerecha(c: Canvas, p: Paint,
        s: String, xDerecha: Float, y: Float,
        ancho: Float, color: Int, tam: Float) {
        fuente(p)
        p.textSize = tam; p.isFakeBoldText = true
        var yy = y
        for (linea in envolver(s, p, ancho).take(2)) {
            texto(c, p, linea, xDerecha, yy, color, tam,
                alineacion = Paint.Align.RIGHT)
            yy += tam * 1.3f
        }
    }

    /** Franja Entrada/Objetivo/Stop como los ejemplos:
     *  etiqueta gris arriba, valor grande debajo y
     *  separadores verticales entre columnas. */
    private fun niveles(c: Canvas, p: Paint, w: Int,
        y: Float, entrada: String, objetivo: String,
        stop: String, tamEtiqueta: Float = 40f,
        tamValor: Float = 52f,
        saltoValor: Float = 66f): Float {
        val cols = listOf(
            Triple("ENTRADA", entrada, CREMA),
            Triple("OBJETIVO", objetivo, VERDE),
            Triple("STOP", stop, ROJO))
        p.color = TURQUESA; p.alpha = 60
        p.strokeWidth = 2f
        for (i in 1..2) {
            val sx = w * i / 3f
            c.drawLine(sx, y - tamEtiqueta - 6f, sx,
                y + saltoValor, p)
        }
        p.alpha = 255
        cols.forEachIndexed { i, (etiqueta, valor, color) ->
            val cx = w * (i + 0.5f) / 3f
            textoAjustado(c, p, etiqueta, cx, y,
                w / 3f - 64f, GRIS, tamEtiqueta,
                Paint.Align.CENTER)
            fuente(p)
            p.textSize = tamValor; p.isFakeBoldText = true
            val anchoValor = p.measureText(valor)
            // Margen de seguridad: el valor entra dentro
            // de su columna sin salirse por los lados.
            val maxColumna = (w / 3f - 64f) * 0.94f
            val tamFinal = if (anchoValor > maxColumna)
                tamValor * maxColumna / anchoValor
                else tamValor
            texto(c, p, valor, cx, y + saltoValor, color,
                tamFinal, alineacion = Paint.Align.CENTER)
        }
        return y + saltoValor
    }

    private fun spark(c: Canvas, serie: List<Double>,
        x: Float, y: Float, ancho: Float, alto: Float,
        positivo: Boolean) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        if (serie.size < 2) {
            texto(c, p, "SIN SERIE REAL TODAVÍA", x,
                y + alto * 0.62f, ROJO, 32f)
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

    /** Tarjetas noticia e impacto alto, tal cual las
     *  imagenes ejemplo: cabecera, icono+titular, fila
     *  media en tres columnas y franja de niveles. */
    private fun placaNoticia(d: Datos112): Bitmap {
        val w = 1440
        val h = 1024
        val bmp = Bitmap.createBitmap(w, h,
            Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val impactoAlto = d.formato == Formato.IMPACTO
        val acento = if ((d.impacto ?: 0.0) >= 7.0 ||
            impactoAlto) ROJO else AMBAR
        placaBase(c, w, h, acento)
        // Cabecera: punto, activo y hora; derecha
        // pastilla IMPACTO ALTO o barras con x/10.
        var y = 78f
        p.color = acento
        c.drawCircle(72f, y - 15f, 16f, p)
        textoAjustado(c, p,
            "${d.simbolo.ifBlank { "FĒNXĪ" }} · " +
                d.hora.ifBlank { horaCdmx() },
            108f, y, 700f, acento, 42f)
        if (impactoAlto) {
            p.color = ROJO
            c.drawRoundRect(RectF(w - 470f, y - 60f,
                w - 52f, y + 24f), 26f, 26f, p)
            texto(c, p, "🔥 IMPACTO ALTO", w - 261f, y - 2f,
                Color.WHITE, 42f,
                alineacion = Paint.Align.CENTER)
        } else if (d.impacto != null) {
            barras(c, w - 640f, y - 42f, 430f,
                (d.impacto / 10).toFloat(), ROJO)
            texto(c, p, String.format(Locale.US,
                "%.1f / 10", d.impacto), w - 52f, y, AMBAR,
                44f, alineacion = Paint.Align.RIGHT)
        }
        // Icono octogonal y titular (+descripcion y
        // tambien afecta en impacto alto).
        y = 130f
        iconoActivo(c, d.simbolo.ifBlank { "FĒNXĪ" },
            150f, y + 92f, 92f)
        var ty = bloque(c, p, d.titular.uppercase(), 286f,
            y + 58f, w - 286f - 56f, CREMA, 52f,
            maxLineas = 3, salto = 64f)
        if (impactoAlto && d.descripcion.isNotBlank())
            ty = bloque(c, p, d.descripcion.uppercase(),
                286f, ty + 8f, w - 286f - 56f, GRIS, 38f,
                negrita = false, maxLineas = 2, salto = 50f)
        if (d.tambienAfecta.isNotBlank())
            ty = bloque(c, p, "TAMBIÉN AFECTA: " +
                d.tambienAfecta.uppercase(), 286f, ty + 6f,
                w - 286f - 56f, AMBAR, 38f, maxLineas = 1)
        if (d.oficial.isNotBlank())
            ty = bloque(c, p, d.oficial.uppercase(), 286f,
                ty + 6f, w - 286f - 56f, VERDE, 36f,
                maxLineas = 1)
        // Fila media en tres columnas como el ejemplo
        // impacto: variacion+grafica, impacto, correlacion.
        val filaY = min(max(430f, ty + 30f), 486f)
        val colorVar = if (d.variacionPositiva) VERDE else ROJO
        textoAjustado(c, p,
            d.variacion.ifBlank { "SIN DATO" }, 60f,
            filaY + 20f, 420f,
            if (d.variacion.isBlank()) ROJO else colorVar,
            72f)
        spark(c, d.serie, 60f, filaY + 52f, 400f, 96f,
            d.variacionPositiva)
        textoAjustado(c, p, d.par.ifBlank {
            "${d.simbolo} / USD · 24H" }, 60f, filaY + 196f,
            420f, GRIS, 36f)
        if (impactoAlto) {
            texto(c, p, "IMPACTO", 540f, filaY - 28f,
                GRIS, 36f)
            texto(c, p, d.impacto?.let {
                String.format(Locale.US, "%.1f / 10", it)
            } ?: "SIN DATO", 540f, filaY + 40f, acento, 58f)
            barras(c, 540f, filaY + 66f, 380f,
                ((d.impacto ?: 0.0) / 10).toFloat(), acento)
            textoAjustado(c, p,
                "CORRELACIÓN NOTICIA-PRECIO", 980f,
                filaY - 28f, 404f, GRIS, 36f)
            textoAjustado(c, p, d.correlacion.ifBlank {
                "SIN DATO REAL DE PRECIO" }, 980f,
                filaY + 40f, 404f,
                if (d.correlacion.isBlank()) ROJO
                else VERDE, 54f)
            barras(c, 980f, filaY + 66f, 380f,
                d.correlacionFraccion,
                if (d.correlacion.isBlank()) ROJO else VERDE)
        }
        if (d.publico.isNotBlank()) {
            texto(c, p, "PUBLICÓ:", w - 60f, filaY - 96f,
                AMBAR, 36f, alineacion = Paint.Align.RIGHT)
            bloqueDerecha(c, p, d.publico.uppercase(),
                w - 60f, filaY - 44f, 440f, AMBAR, 40f)
        }
        if (d.declara.isNotBlank())
            bloqueDerecha(c, p,
                "DECLARA: " + d.declara.uppercase(),
                w - 60f, filaY + 128f, 440f,
                0xFF5B8DEF.toInt(), 38f)
        var yy = filaY + 250f
        if (!impactoAlto) {
            textoAjustado(c, p,
                "CORRELACIÓN NOTICIA-PRECIO: " +
                    d.correlacion.ifBlank { "SIN DATO REAL" },
                60f, yy, 820f, GRIS, 40f)
            barras(c, w - 470f, yy - 32f, 410f,
                d.correlacionFraccion, AMBAR)
            yy += 58f
        }
        if ((d.tono.isNotBlank() || d.fuentes > 0) &&
            yy < h - 300f)
            textoAjustado(c, p, "TONO " + d.tono.uppercase() +
                " · " + d.fuentes + " FUENTE(S)" +
                if (d.primaria) " · PRIMARIA OFICIAL" else "",
                60f, yy, w - 120f, GRIS, 36f)
        // Franja de niveles y pie, como los ejemplos.
        val nivelY = h - 196f
        p.color = TURQUESA; p.alpha = 60; p.strokeWidth = 2f
        c.drawLine(40f, nivelY - 66f, w - 40f,
            nivelY - 66f, p)
        p.alpha = 255
        niveles(c, p, w, nivelY, d.entrada, d.objetivo,
            d.stop)
        // Fase 149: maquina del tiempo bajo los niveles,
        // con el ultimo resultado calculado o su sin dato.
        if (d.maquinaTiempo149.isNotBlank())
            textoAjustado(c, p,
                d.maquinaTiempo149.uppercase(), w / 2f,
                h - 104f, w - 120f,
                if (d.maquinaTiempo149.uppercase()
                        .contains("PRÓXIMAMENTE")) ROJO
                    else AMBAR, 30f, Paint.Align.CENTER)
        val pieY = h - 56f
        p.color = acento
        c.drawCircle(72f, pieY - 15f, 15f, p)
        textoAjustado(c, p,
            "${d.simbolo.ifBlank { "FĒNXĪ" }} · " +
                d.hora.ifBlank { horaCdmx() },
            108f, pieY, 700f, acento, 40f)
        if (d.estado.isNotBlank())
            textoAjustado(c, p,
                d.estado.uppercase() + "  ›", w - 60f, pieY,
                560f,
                if (d.estado.uppercase()
                        .contains("NO VERIFICADA")) ROJO
                    else VERDE, 40f, Paint.Align.RIGHT)
        return bmp
    }

    /** Tarjeta sentimiento tal cual el ejemplo:
     *  cabecera con pastilla IA UNIVERSAL, tono, barra
     *  segmentada, mercados y pie con barra de calculo. */
    private fun placaSentimiento(d: Datos112): Bitmap {
        val w = 1440
        val h = 1024
        val todos = d.mercados
            .ifEmpty { listOf(Mercado112(
                d.simbolo.ifBlank { "FĒNXĪ" },
                d.titular)) }
        val mercados = todos.take(3)
        val restantes137 = todos.size - mercados.size
        val bmp = Bitmap.createBitmap(w, h,
            Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        placaBase(c, w, h, TURQUESA)
        var y = 78f
        texto(c, p, "⚙", 48f, y, AMBAR, 54f)
        textoAjustado(c, p, "ANÁLISIS IA · SENTIMIENTO",
            132f, y, 880f, 0xFF3FA9D8.toInt(), 50f)
        p.color = 0xFF0A1116.toInt()
        c.drawRoundRect(RectF(w - 372f, y - 50f, w - 44f,
            y + 14f), 32f, 32f, p)
        p.style = Paint.Style.STROKE; p.strokeWidth = 3f
        p.color = TURQUESA
        c.drawRoundRect(RectF(w - 372f, y - 50f, w - 44f,
            y + 14f), 32f, 32f, p)
        p.style = Paint.Style.FILL
        texto(c, p, "IA UNIVERSAL", w - 228f, y - 4f,
            AMBAR, 35f, alineacion = Paint.Align.CENTER)
        p.color = TURQUESA
        c.drawCircle(w - 78f, y - 18f, 11f, p)
        y += 54f
        y = bloque(c, p,
            d.tonoLinea.ifBlank { d.titular }.uppercase(),
            48f, y, w - 96f, CREMA, 42f,
            maxLineas = 2, salto = 52f) + 12f
        // Barra NEGATIVO / NEUTRAL / POSITIVO segmentada.
        val tonoUp = (d.tono + " " + d.tonoLinea).uppercase()
        val posicion = when {
            tonoUp.contains("POSITIVO") -> 0.82f
            tonoUp.contains("NEGATIVO") -> 0.18f
            else -> 0.5f
        }
        p.shader = LinearGradient(48f, 0f, w - 48f, 0f,
            intArrayOf(ROJO, AMBAR, VERDE), null,
            Shader.TileMode.CLAMP)
        c.drawRoundRect(RectF(48f, y, w - 48f, y + 30f),
            15f, 15f, p)
        p.shader = null
        p.style = Paint.Style.STROKE; p.strokeWidth = 3f
        p.color = TURQUESA
        c.drawRoundRect(RectF(48f, y, w - 48f, y + 30f),
            15f, 15f, p)
        p.strokeWidth = 2f; p.alpha = 90
        for (i in 1..19) {
            val sx = 48f + (w - 96f) * i / 20f
            c.drawLine(sx, y + 3f, sx, y + 27f, p)
        }
        p.alpha = 255; p.style = Paint.Style.FILL
        p.color = CREMA
        c.drawCircle(48f + (w - 96f) * posicion,
            y + 15f, 17f, p)
        y += 66f
        texto(c, p, "NEGATIVO", 48f, y, ROJO, 34f)
        texto(c, p, "NEUTRAL", w / 2f, y, GRIS, 34f,
            alineacion = Paint.Align.CENTER)
        texto(c, p, "POSITIVO", w - 48f, y, VERDE, 34f,
            alineacion = Paint.Align.RIGHT)
        y += 58f
        textoAjustado(c, p, "MERCADOS AFECTADOS" +
            if (restantes137 > 0)
                " · +" + restantes137 + " MERCADOS MÁS"
                else "",
            48f, y, w - 96f, AMBAR, 46f)
        y += 18f
        // Fase 149: si hay linea de maquina del tiempo se
        // reserva su franja sobre el pie sin pisar nada.
        // Alto real por mercado segun el espacio que
        // queda hasta el pie reservado: nombre, etiqueta
        // y valor caben dentro de su bloque sin pisar el
        // mercado siguiente ni el pie (causa de la
        // captura encimada de la fase 135).
        val pieY = if (d.maquinaTiempo149.isBlank())
            h - 104f else h - 168f
        val disponible = (pieY - 24f) - y
        val altoMercado = disponible / mercados.size
        val tamNombre = min(44f, altoMercado * 0.27f)
        val tamEtiqueta = min(34f, altoMercado * 0.21f)
        val tamValor = min(46f, altoMercado * 0.29f)
        for (m in mercados) {
            val rIcono = min(52f, altoMercado * 0.30f)
            iconoActivo(c, m.simbolo, 48f + rIcono,
                y + altoMercado * 0.30f, rIcono)
            bloque(c, p, (m.simbolo + if (m.nombre
                    .isNotBlank() &&
                    !m.nombre.equals(m.simbolo, true))
                " · " + m.nombre else "").uppercase(),
                48f + rIcono * 2 + 24f,
                y + altoMercado * 0.34f,
                w - (48f + rIcono * 2 + 24f) - 300f,
                CREMA, tamNombre, maxLineas = 1)
            if (m.variacion.isNotBlank())
                textoAjustado(c, p, m.variacion, w - 48f,
                    y + altoMercado * 0.34f, 272f,
                    if (m.variacionPositiva) VERDE else ROJO,
                    tamNombre, Paint.Align.RIGHT)
            niveles(c, p, w, y + altoMercado * 0.62f,
                m.entrada, m.objetivo, m.stop,
                tamEtiqueta = tamEtiqueta,
                tamValor = tamValor,
                saltoValor = altoMercado * 0.30f)
            y += altoMercado
        }
        // Pie reservado: nunca encima del ultimo mercado.
        textoAjustado(c, p, "IA UNIVERSAL · " +
            "50 ALGORITMOS · TODO EL MERCADO", 48f, pieY,
            800f, AMBAR, 40f)
        textoAjustado(c, p,
            "CALCULANDO EN SEGUNDO PLANO CON DATOS REALES...",
            w - 48f, pieY, 520f, GRIS, 29f,
            Paint.Align.RIGHT)
        barras(c, 48f, pieY + 24f, w - 96f, 0.45f, AMBAR,
            alto = 24f)
        if (d.maquinaTiempo149.isNotBlank())
            textoAjustado(c, p,
                d.maquinaTiempo149.uppercase(), w / 2f,
                h - 56f, w - 120f,
                if (d.maquinaTiempo149.uppercase()
                        .contains("PRÓXIMAMENTE")) ROJO
                    else AMBAR, 30f, Paint.Align.CENTER)
        return bmp
    }

    // Imagen del zorro muestreada y reutilizada; antes
    // decodificarla entera disparaba la memoria.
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

    /** Placa persistente: mismo diseno industrial. */
    private fun placaPersistente(ctx: Context,
        d: Datos112): Bitmap {
        val w = 1440; val h = 1024
        val bmp = Bitmap.createBitmap(w, h,
            Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        placaBase(c, w, h, TURQUESA)
        texto(c, p, "FĒNXĪ", 64f, 150f, AMBAR, 72f)
        bloque(c, p, "NOTIFICACIÓN PERSISTENTE", 64f, 246f,
            w - 128f, CREMA, 60f, maxLineas = 2, salto = 74f)
        var y = bloque(c, p,
            d.detalle.ifBlank { d.titular }, 64f, 440f,
            w - 128f, GRIS, 48f, negrita = false,
            maxLineas = 4, salto = 64f)
        textoAjustado(c, p,
            "VIGILANCIA ACTIVA EN SEGUNDO PLANO",
            64f, y + 50f, w - 128f, VERDE, 44f)
        texto(c, p, "FĒNXĪ · SEÑALES INTELIGENTES", 64f,
            h - 64f, AMBAR, 42f)
        return bmp
    }

    /** Vista cerrada y flotante con el mismo diseno
     *  industrial en su alto real. Fase 143: Android 12
     *  o superior recorta el contenido personalizado
     *  cerrado a 48dp; con 64dp la parte de abajo se
     *  cortaba y quedaban zonas grises. Lienzo
     *  1440x192 (360x48dp), misma proporcion real. */
    fun placaResumen133(d: Datos112): Bitmap {
        val w = 1440; val h = 192
        val bmp = Bitmap.createBitmap(w, h,
            Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        placaBase(c, w, h, d.formato.color)
        val acento = d.formato.color
        p.color = acento
        c.drawCircle(70f, 56f, 15f, p)
        textoAjustado(c, p, d.formato.cabecera +
            if (d.simbolo.isNotBlank())
                " · " + d.simbolo.uppercase() else "",
            104f, 70f, w - 104f - 330f, acento, 44f)
        if (d.variacion.isNotBlank())
            textoAjustado(c, p, d.variacion, w - 60f, 70f,
                300f, if (d.variacionPositiva) VERDE
                else ROJO, 44f, Paint.Align.RIGHT)
        bloque(c, p,
            d.titular.ifBlank { d.tonoLinea }.uppercase(),
            64f, 128f, w - 128f, CREMA, 40f,
            maxLineas = 1, salto = 46f)
        return bmp
    }

    fun placa(ctx: Context, d: Datos112): Bitmap {
        val completa = when (d.formato) {
            Formato.SENTIMIENTO -> placaSentimiento(d)
            Formato.PERSISTENTE -> placaPersistente(ctx, d)
            else -> placaNoticia(d)
        }
        // Fase 147: por que seguia con zonas grises pese a
        // la fase 143. La imagen grande del sistema tiene
        // un alto maximo: con la tarjeta 1440x1024 (casi
        // cuadrada) el sistema la encogia hasta ese alto y
        // sobraba gris a los lados, como en la captura de
        // Dujani. YouTube llena todo el ancho porque su
        // miniatura es 16:9. La tarjeta se entrega ahora
        // en 1440x810 (16:9) y ocupa todo el ancho y todo
        // el largo que el sistema da a la imagen, sin
        // zonas grises a los lados ni abajo. Queda solo
        // la cabecera del sistema (icono, nombre y hora),
        // que ninguna aplicacion puede quitar.
        return Bitmap.createScaledBitmap(
            completa, 1440, 810, true)
    }

    /** Compatibilidad fase 111. */
    fun placa(ctx: Context, formato: Formato, titulo: String,
        texto: String): Bitmap =
        placa(ctx, datosDesdeTexto(titulo, texto)
            .copy(formato = formato))

    /**
     * Aplica la tarjeta a la notificacion: imagen exacta
     * colapsada, expandida y flotante, texto completo
     * como resumen y sin grupo, una por una.
     */
    fun aplicarDatos(ctx: Context,
        b: NotificationCompat.Builder, d: Datos112,
        titulo: String, texto: String):
        NotificationCompat.Builder {
        val tarjeta = placa(ctx, d)
        val resumen = placaResumen133(d)
        val vista = RemoteViews(ctx.packageName,
            R.layout.notificacion_tarjeta131)
        vista.setImageViewBitmap(R.id.tarjeta114, resumen)
        val vistaFlotante = RemoteViews(ctx.packageName,
            R.layout.notificacion_tarjeta131)
        vistaFlotante.setImageViewBitmap(R.id.tarjeta114,
            resumen)
        b.setSmallIcon(R.drawable.icono_zorro85)
            // Fase 139: fondo industrial grafito en toda
            // el area que Android permite colorear, sin
            // fondo negro ni zonas grises fuera de la
            // tarjeta; donde el sistema no honre el
            // coloreado queda su marco, declarado.
            .setColorized(true)
            .setColor(FONDO)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setGroup("fenxi114-" + System.nanoTime())
            .setGroupSummary(false)
            .setCustomContentView(vista)
            .setCustomHeadsUpContentView(vistaFlotante)
            // Fase 143: la expandida ya no va como vista
            // personalizada. Desde Android 12 el sistema
            // mete esa vista en su plantilla estandar con
            // margenes grises a los lados y abajo y menos
            // largo del pedido (captura de Dujani: la
            // informacion estaba bien pero la tarjeta no
            // ocupaba todo el ancho ni todo el largo).
            // Como imagen grande de la plantilla del
            // sistema, igual que la miniatura de YouTube,
            // la tarjeta va de borde a borde a todo el
            // ancho y con todo su largo (256dp), sin
            // zonas grises a los lados. Titulo y resumen
            // expandidos vacios para que no ocupen largo
            // encima de la tarjeta; el texto completo
            // sigue en titulo/cuerpo para accesibilidad.
            // Queda solo la cabecera del sistema con
            // icono pequeno, nombre y hora, que ninguna
            // aplicacion puede quitar.
            .setStyle(NotificationCompat.BigPictureStyle()
                .bigPicture(tarjeta)
                .bigLargeIcon(null as Bitmap?)
                .setBigContentTitle("")
                .setSummaryText(""))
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
