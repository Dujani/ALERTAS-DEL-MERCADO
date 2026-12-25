// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.pantallas

import com.dujani.fenxi.*
import com.dujani.fenxi.ajustes.Fuentes54
import com.dujani.fenxi.ajustes.LocalTema48
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Miedo/codicia: al tocar alterna velocimetro y grafico de
 *  velas con la misma altura e informacion. Temporalidades
 *  7D, 1M, 3M, 6M y 1A con historial real de alternative.me
 *  (limit=365, un valor diario). Velas por color segun el
 *  valor: miedo rojo, neutral ambar, codicia verde. Sin dato
 *  se declara, nunca se inventa. */
object MiedoGrafico90 {
    // Fase 101: botones 1 a 12 meses con velas reales del
    // historial diario de alternative.me; fuera intradia
    // y SEMANA.
    val temporalidades = (1..12).map {
        if (it == 1) "1MES" else "${it}MESES" }

    /** Intradia: el indice de alternative.me es diario;
     *  no hay velas intradia reales de la fuente. */
    fun esIntradia96(t: String): Boolean =
        t in listOf("15S", "30S", "1M", "5M", "15M", "30M")

    fun dias(temporalidad: String): Int {
        val meses = temporalidad.removeSuffix("MESES")
            .removeSuffix("MES").toIntOrNull() ?: return 365
        return (meses * 30).coerceIn(30, 365)
    }

    fun zona(valor: Int): String = when {
        valor < 45 -> "MIEDO"
        valor <= 55 -> "NEUTRAL"
        else -> "CODICIA"
    }

    data class Vela(val apertura: Int, val cierre: Int,
                    val maximo: Int, val minimo: Int)

    /** Historial cronologico (viejo a nuevo) de alternative.me. */
    fun parseHistorial(json: String): List<Int> {
        val datos = JSONObject(json).getJSONArray("data")
        val valores = (0 until datos.length()).mapNotNull {
            datos.getJSONObject(it).optString("value")
                .toIntOrNull()?.takeIf { v -> v in 0..100 }
        }
        return valores.reversed()
    }

    /** Agrupa valores diarios en velas OHLC por cubeta. */
    fun velas(valores: List<Int>, cubetas: Int = 30): List<Vela> {
        if (valores.isEmpty()) return emptyList()
        val porCubeta = maxOf(1, valores.size / cubetas)
        return valores.chunked(porCubeta).map { grupo ->
            Vela(grupo.first(), grupo.last(),
                grupo.max(), grupo.min())
        }
    }

    val meses119 = listOf("ENE", "FEB", "MAR", "ABR", "MAY",
        "JUN", "JUL", "AGO", "SEP", "OCT", "NOV", "DIC")

    /** Mes calendario (ENE a DIC) de una marca de tiempo. */
    fun mes119(marcaSegundos: Long): String {
        val cal = java.util.Calendar.getInstance(
            java.util.TimeZone.getTimeZone("America/Mexico_City"))
        cal.timeInMillis = marcaSegundos * 1000
        return meses119[cal.get(java.util.Calendar.MONTH)]
    }

    /** Historial con fecha real de cada valor diario. */
    fun parseHistorialFechas(json: String): List<Pair<Long, Int>> {
        val datos = JSONObject(json).getJSONArray("data")
        return (0 until datos.length()).mapNotNull {
            val o = datos.getJSONObject(it)
            val v = o.optString("value").toIntOrNull()
                ?.takeIf { x -> x in 0..100 } ?: return@mapNotNull null
            val t = o.optString("timestamp").toLongOrNull()
                ?: return@mapNotNull null
            t to v
        }.reversed()
    }

    fun descargarHistorialFechas(): List<Pair<Long, Int>> {
        val conn = URL("https://api.alternative.me/fng/?limit=365")
            .openConnection() as HttpURLConnection
        conn.connectTimeout = 15000; conn.readTimeout = 30000
        if (conn.responseCode !in 200..299) return emptyList()
        return parseHistorialFechas(
            conn.inputStream.bufferedReader().readText())
    }

    fun descargarHistorial(): List<Int> {
        val conn = URL("https://api.alternative.me/fng/?limit=365")
            .openConnection() as HttpURLConnection
        conn.connectTimeout = 15000; conn.readTimeout = 30000
        if (conn.responseCode !in 200..299) return emptyList()
        return parseHistorial(
            conn.inputStream.bufferedReader().readText())
    }
}

@Composable
fun GraficoMiedo90(temporalidad: String, alto: Int = 158) {
    val tema140m = LocalTema48.current
    var historial by remember {
        mutableStateOf<List<Pair<Long, Int>>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        historial = withContext(Dispatchers.IO) {
            runCatching {
                MiedoGrafico90.descargarHistorialFechas() }
                .getOrDefault(emptyList())
        }
        cargando = false
    }
    val dias = MiedoGrafico90.dias(temporalidad)
    val conFecha = historial.takeLast(dias)
    val valores = conFecha.map { it.second }
    val velas = MiedoGrafico90.velas(valores)
    // Fase 119: meses enero a diciembre bajo la grafica,
    // segun la fecha real de cada valor mostrado.
    val etiquetasMes = if (conFecha.isEmpty()) emptyList()
        else {
            val porCubeta = maxOf(1, conFecha.size / 30)
            conFecha.chunked(porCubeta).map {
                MiedoGrafico90.mes119(it.first().first) }
        }
    Box(Modifier.fillMaxWidth().height(alto.dp),
        contentAlignment = Alignment.Center) {
        if (MiedoGrafico90.esIntradia96(temporalidad)) {
            // Fase 96: PRÓXIMAMENTE rojo con motivo, sin
            // inventar velas intradia de un indice diario.
            Column(horizontalAlignment =
                Alignment.CenterHorizontally) {
                Text("PRÓXIMAMENTE", color = Rojo43,
                    fontSize = 16.sp,
                    fontWeight = androidx.compose.ui.text
                        .font.FontWeight.ExtraBold)
                Text("EL ÍNDICE DE ALTERNATIVE.ME ES DIARIO: " +
                    "SIN VELAS INTRADÍA REALES EN " +
                    temporalidad + ", NO SE INVENTAN",
                    color = Rojo43, fontSize = 11.sp,
                    textAlign = androidx.compose.ui.text
                        .style.TextAlign.Center)
            }
        } else if (velas.isEmpty()) {
            Text(if (cargando) "CARGANDO HISTORIAL REAL…"
                else "SIN HISTORIAL: NO SE INVENTA EL GRAFICO",
                color = Suave43, fontSize = 11.sp)
        } else {
            Canvas(Modifier.fillMaxSize()) {
                val ancho = size.width / velas.size
                fun y(v: Int) = size.height -
                    (v.coerceIn(0, 100) / 100f) * size.height
                // Zonas miedo / neutral / codicia de fondo.
                drawRect(Color(0xFF3A0D08),
                    topLeft = Offset(0f, y(45)),
                    size = androidx.compose.ui.geometry.Size(
                        size.width, size.height - y(45)))
                drawRect(Color(0xFF2A2008),
                    topLeft = Offset(0f, y(55)),
                    size = androidx.compose.ui.geometry.Size(
                        size.width, y(45) - y(55)))
                drawRect(Color(0xFF0A2A14),
                    topLeft = Offset(0f, 0f),
                    size = androidx.compose.ui.geometry.Size(
                        size.width, y(55)))
                velas.forEachIndexed { i, vela ->
                    val color = when (MiedoGrafico90.zona(vela.cierre)) {
                        "MIEDO" -> Rojo43
                        "NEUTRAL" -> Ambar41
                        else -> Verde43
                    }
                    val x = ancho * i + ancho / 2
                    drawLine(color, Offset(x, y(vela.maximo)),
                        Offset(x, y(vela.minimo)), strokeWidth = 2f)
                    val arriba = y(maxOf(vela.apertura, vela.cierre))
                    val abajo = y(minOf(vela.apertura, vela.cierre))
                    drawRect(color,
                        topLeft = Offset(x - ancho * 0.32f, arriba),
                        size = androidx.compose.ui.geometry.Size(
                            ancho * 0.64f,
                            maxOf(3f, abajo - arriba)))
                }
                // Meses ENE a DIC bajo las velas, solo al
                // cambiar de mes para no encimarse.
                val pintura = android.graphics.Paint().apply {
                    color = android.graphics.Color.rgb(214, 196, 168)
                    textSize = 26f
                    typeface = Fuentes54.typefaceCanvas140(
                        tema140m.fuente, tema140m.estiloFuente)
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                var mesAnterior = ""
                etiquetasMes.forEachIndexed { i, mes ->
                    if (mes != mesAnterior) {
                        mesAnterior = mes
                        drawContext.canvas.nativeCanvas.drawText(
                            mes, ancho * i + ancho / 2,
                            size.height - 4f, pintura)
                    }
                }
            }
        }
    }
}
