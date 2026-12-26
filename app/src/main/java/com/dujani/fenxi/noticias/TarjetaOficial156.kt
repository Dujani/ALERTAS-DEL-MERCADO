// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias

import com.dujani.fenxi.*
import com.dujani.fenxi.ajustes.MayusculasCore
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.ia.senalIA39
import com.dujani.fenxi.nucleo.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.abs

/**
 * Fase 156: tarjeta clasificada de noticia oficial con
 * EXACTAMENTE el mismo formato de TarjetaNoticiaImpacto92
 * (peso mexicano, China, impacto alto): contorno
 * industrial propio por tarjeta, punto y activo/hora,
 * impacto con decimales y barritas, icono oficial del
 * activo en su placa, titular, variacion y minigrafica
 * reales, PUBLICO/DECLARA, correlacion noticia-precio
 * con barra, tono y fuentes, ENTRADA/OBJETIVO/STOP ya
 * calculados y pie activo/hora/verificada. La usan el
 * rastreador del Congreso, los 8-K de SEC EDGAR y los
 * resultados XBRL, para que ninguna noticia nueva entre
 * con formato distinto. El detalle completo va dentro
 * de la tarjeta en renglones claros y el consenso se
 * despliega al tocar, sin pared repetida.
 */
@Composable
fun TarjetaOficial156(
    state: UiState,
    def: AssetDef?,
    simbolo: String,
    encabezado: String,
    titular: String,
    impacto: Double,
    publico: String,
    declara: String,
    tono: String,
    fuentes: String,
    verificada: String,
    color: Color,
    detalle: @Composable ColumnScope.() -> Unit,
    consenso: (@Composable () -> Unit)? = null,
    botones: @Composable () -> Unit = {}
) {
    val quote = def?.let { state.quotes[it.id] }
    val correlacion = NoticiasImpacto92.correlacion(
        null, quote?.variacion24h)
    var abierto by remember(encabezado + titular) {
        mutableStateOf(false) }
    Placa43(Modifier.fillMaxWidth(), acento = color) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape)
                    .background(color))
                Spacer(Modifier.width(6.dp))
                Text(encabezado.uppercase(), color = color,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f))
                BarraSemaforo92((impacto / 10).toFloat(), color,
                    Modifier.width(86.dp))
                Spacer(Modifier.width(6.dp))
                Text(String.format(Locale.US, "%.1f / 10",
                    impacto), color = Ambar41, fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, softWrap = false)
            }
            Spacer(Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.Top) {
                if (def != null) IconoActivo43(simbolo,
                    TAMANO_ICONO_MERCADO103)
                else IconoDiseno49(Icons.Filled.Newspaper,
                    TAMANO_ICONO_MERCADO103)
                Spacer(Modifier.width(10.dp))
                Text(titular.uppercase(), color = Crema42,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 19.sp,
                    modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Top) {
                Column(horizontalAlignment = Alignment.Start,
                    modifier = Modifier.width(132.dp)) {
                    if (quote != null) {
                        Text(formatoVariacion(quote.variacion24h),
                            color = if (quote.variacion24h >= 0)
                                Verde43 else Rojo43,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1, softWrap = false)
                        val serie = quote.serie.ifEmpty {
                            quote.velas.map { it.cierre } }
                        if (serie.size >= 2) Spark43(serie,
                            quote.variacion24h >= 0,
                            Modifier.fillMaxWidth(),
                            precioActual = quote.precio)
                        else Text("SIN SERIE REAL TODAVÍA",
                            color = Rojo43, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1, softWrap = false)
                    } else {
                        Text("SIN DATO", color = Rojo43,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1, softWrap = false)
                        Text("SIN SERIE REAL TODAVÍA",
                            color = Rojo43, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1, softWrap = false)
                    }
                    Text("$simbolo / USD · 24H", color = Suave43,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1, softWrap = false)
                }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End,
                    modifier = Modifier.width(140.dp)) {
                    Text("PUBLICÓ:", color = Ambar41,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End, maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.fillMaxWidth())
                    Text(publico.uppercase(), color = Ambar41,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth())
                    Text("DECLARA: " + declara.uppercase(),
                        color = Cobre41, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth())
                }
            }
            Spacer(Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("CORRELACIÓN NOTICIA-PRECIO: " +
                    (correlacion?.first ?: "SIN DATO REAL"),
                    color = Suave43, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f))
                BarraSemaforo92(correlacion?.second ?: 0f,
                    if (correlacion == null) Rojo43 else Ambar41,
                    Modifier.width(86.dp))
            }
            Text("TONO " + tono.uppercase() + " · " +
                fuentes.uppercase(), color = Suave43,
                fontSize = 10.sp)
            val senal = def?.let { senalIA39(it, quote) }
            Row(horizontalArrangement =
                Arrangement.spacedBy(7.dp)) {
                Dato43("ENTRADA", senal?.let {
                    formatoPrecio(it.entrada,
                        MayusculasCore.decimales63(it.entrada)) }
                    ?: "SIN DATO", Crema42, Modifier.weight(1f))
                Dato43("OBJETIVO", senal?.let {
                    formatoPrecio(it.objetivo,
                        MayusculasCore.decimales63(it.objetivo)) }
                    ?: "SIN DATO", Verde43, Modifier.weight(1f))
                Dato43("STOP", senal?.let {
                    formatoPrecio(it.stopLoss,
                        MayusculasCore.decimales63(it.stopLoss)) }
                    ?: "SIN DATO", Rojo43, Modifier.weight(1f))
            }
            Spacer(Modifier.height(5.dp))
            detalle()
            if (consenso != null) {
                Spacer(Modifier.height(5.dp))
                Chip43(if (abierto)
                    "OCULTAR CONSENSO IA Y ALGORITMOS"
                    else "VER CONSENSO IA Y ALGORITMOS",
                    elegido = abierto,
                    modifier = Modifier.fillMaxWidth()) {
                    abierto = !abierto }
                if (abierto) {
                    Spacer(Modifier.height(5.dp))
                    consenso()
                }
            }
            Spacer(Modifier.height(5.dp))
            botones()
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(9.dp).clip(CircleShape)
                    .background(color))
                Spacer(Modifier.width(6.dp))
                Text(encabezado.uppercase(), color = color,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f))
                Text(verificada.uppercase() + "  ›",
                    color = Verde43, fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, softWrap = false)
            }
        }
    }
}

/** Importe maximo del rango declarado, o null sin dato. */
fun importeMaximo156(rango: String): Double? =
    Regex("\\$([\\d,]+)").findAll(rango)
        .mapNotNull { it.groupValues[1]
            .replace(",", "").toDoubleOrNull() }
        .maxOrNull()

/**
 * Impacto 0..10 con un decimal de una operacion del
 * Congreso, declarado: importe declarado, atraso en
 * declararlo, si toca un activo seguido y reaccion
 * real del activo. Sin inventar: sin importe legible
 * el importe no suma.
 */
fun impactoCongreso156(fila: FilaPtr155, seguido: Boolean,
        variacion24h: Double?): Double {
    var puntos = 20.0
    val importe = importeMaximo156(fila.rangoImporte)
    puntos += when {
        importe == null -> 0.0
        importe >= 500_000 -> 30.0
        importe >= 100_000 -> 24.0
        importe >= 50_000 -> 18.0
        importe >= 15_000 -> 12.0
        else -> 6.0
    }
    puntos += when {
        fila.diasAtraso == null -> 0.0
        fila.diasAtraso <= 7 -> 14.0
        fila.diasAtraso <= 20 -> 10.0
        fila.diasAtraso <= 35 -> 6.0
        else -> 3.0
    }
    if (seguido) puntos += 16.0
    if (fila.opciones.isNotBlank() ||
        fila.tipoActivo == "OP") puntos += 6.0
    if (variacion24h != null)
        puntos += minOf(abs(variacion24h), 10.0)
    return (puntos.coerceIn(5.0, 100.0) / 10.0)
}

/** Limpia el nombre del activo de una fila PTR: fuera
 *  fechas, importes, tipos y restos de filas vecinas. */
fun limpiarActivo156(activo: String): String {
    var limpio = activo
        .replace(Regex("\\d{2}/\\d{2}/\\d{4}"), " ")
        .replace(Regex("\\$[\\d,]+(\\s*-\\s*\\$[\\d,]+)?"), " ")
        .replace(Regex("(?i)\\(partial\\)"), " ")
        .replace(Regex("\\b(P|S|E)\\b(?=\\s|$)"), " ")
        .replace(Regex("\\s+"), " ").trim()
    // Ticker y tipo una sola vez al final.
    val ticker = Regex("\\(([A-Z][A-Z0-9.]{0,9})\\)")
        .find(limpio)?.value
    val tipo = Regex("\\[([A-Z]{2})\\]")
        .find(limpio)?.value
    limpio = limpio
        .replace(Regex("\\([A-Z][A-Z0-9.]{0,9}\\)"), " ")
        .replace(Regex("\\[[A-Z]{2}\\]"), " ")
        .replace(Regex("\\s+"), " ").trim()
        .trim('-', ' ')
    return listOf(limpio, ticker ?: "", tipo ?: "")
        .filter { it.isNotBlank() }
        .joinToString(" ").ifBlank { "SIN DATO" }
}
