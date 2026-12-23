// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias

import com.dujani.fenxi.*
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.nucleo.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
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
 * Fase 92: Noticias con el diseno de la imagen de impacto de
 * Dujani. La primera noticia es la de mayor impacto (no solo
 * la mas reciente), mas grande, con impacto sobre 10, barra
 * de semaforo segmentada y correlacion noticia-precio; las
 * demas van ordenadas de mayor a menor impacto con la misma
 * organizacion: activo/hora, titular, PUBLICO/DECLARA,
 * impacto/correlacion y abajo activo/hora/verificacion.
 * Colores de su imagen: verde positivo confirmado, amarillo
 * o naranja medio/atencion, rojo alto/riesgo/no verificada.
 * Sin dato real no se inventa: variacion y correlacion solo
 * aparecen con cotizacion o reaccion medida de la fuente.
 */
object NoticiasImpacto92 {
    /** Impacto 0..10 con un decimal, de afectados y fuentes reales. */
    fun impacto10(e: Expediente): Double {
        val af = NoticiasUniversalesCore.afectados(e)
        val puntos = af.maxOfOrNull { it.puntos } ?: 0
        val base = (puntos * 12) + e.fuentes.size * 8 +
            if (e.estado == EstadoVerificacion.CONFIRMADA) 20 else 0
        return (base.coerceIn(5, 100) / 10.0)
    }

    fun textoImpacto(e: Expediente): String =
        String.format(Locale.US, "%.1f / 10", impacto10(e))

    /** Semaforo de la imagen: VERDE, AMARILLO o ROJO. */
    fun semaforo(e: Expediente): String {
        val af = NoticiasUniversalesCore.afectados(e)
        return when {
            e.tono == "Positivo" &&
                e.estado == EstadoVerificacion.CONFIRMADA -> "VERDE"
            af.firstOrNull()?.semaforo == "ROJO" ||
                impacto10(e) >= 7.0 -> "ROJO"
            else -> "AMARILLO"
        }
    }

    /**
     * Correlacion noticia-precio por la reaccion medida tras
     * la noticia (o la variacion 24 h real si no hay serie
     * para medir reaccion). Sin dato: null, no se inventa.
     */
    fun correlacion(reaccion: Double?,
                    variacion24h: Double?): Pair<String, Float>? {
        val magnitud = abs(reaccion ?: variacion24h ?: return null)
        return when {
            magnitud >= 5.0 -> "ALTA" to 0.9f
            magnitud >= 2.0 -> "MEDIA-ALTA" to 0.65f
            magnitud >= 0.8 -> "MEDIA" to 0.45f
            magnitud >= 0.25 -> "BAJA" to 0.25f
            else -> "MUY BAJA" to 0.1f
        }
    }

    /** Mayor impacto primero; a igual impacto, mas reciente. */
    fun ordenadas(lista: List<Expediente>): List<Expediente> =
        lista.sortedWith(compareByDescending<Expediente> {
            impacto10(it)
        }.thenByDescending { it.ultimaPublicacionEn })
}

private fun colorSemaforo92(e: Expediente): Color =
    when (NoticiasImpacto92.semaforo(e)) {
        "VERDE" -> Verde43
        "ROJO" -> Rojo43
        else -> Ambar41
    }

/** Barra de semaforo segmentada de la imagen (10 segmentos). */
@Composable
fun BarraSemaforo92(fraccion: Float, color: Color,
                    modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        val encendidos = (fraccion.coerceIn(0f, 1f) * 10).toInt()
            .coerceIn(0, 10)
        repeat(10) { i ->
            Box(Modifier.weight(1f).height(9.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (i < encendidos) color
                    else color.copy(alpha = 0.18f))
                .border(0.5.dp, Color.Black.copy(alpha = 0.45f),
                    RoundedCornerShape(2.dp)))
        }
    }
}

@Composable
private fun PublicoDeclara92(e: Expediente) {
    // Ancho fijo suficiente: PUBLICO, fuente y DECLARA en
    // horizontal, nunca letra a letra en vertical.
    Column(horizontalAlignment = Alignment.End,
        modifier = Modifier.width(116.dp)) {
        Text("PUBLICÓ:", color = Ambar41, fontSize = 11.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.End,
            maxLines = 1, softWrap = false,
            modifier = Modifier.fillMaxWidth())
        Text(e.fuentes.joinToString(" · ").ifBlank { "SIN FUENTE" }
            .uppercase(), color = Ambar41, fontSize = 11.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth())
        e.clasificacion.quien?.takeIf { it.isNotBlank() }?.let { quien ->
            Text("DECLARA: " + quien.uppercase(), color = Cobre41,
                fontSize = 11.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth())
        }
    }
}

/**
 * Tarjeta de noticia fase 92, mismo diseno, informacion,
 * organizacion, colores y barras de semaforo de la imagen
 * de impacto. [destacada] es la primera, mas grande.
 */
@Composable
fun TarjetaNoticiaImpacto92(e: Expediente, state: UiState,
                            destacada: Boolean,
                            alTocar: () -> Unit) {
    val af = NoticiasUniversalesCore.afectados(e)
    val principal = af.firstOrNull()
    val simbolo = principal?.simbolo ?: "SIN MERCADO CLARO"
    val color = colorSemaforo92(e)
    val impacto = NoticiasImpacto92.impacto10(e)
    val quote = principal?.def?.let { state.quotes[it.id] }
    val reaccion = reaccionDeExpediente(state, e)
    val correlacion = NoticiasImpacto92.correlacion(
        reaccion, quote?.variacion24h)
    val hora = hora43(e.ultimaPublicacionEn) + " CDMX"
    Placa43(Modifier.fillMaxWidth(), acento = color,
        alTocar = alTocar) { Column {
        // Arriba: punto, activo y hora; derecha impacto.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape)
                .background(color))
            Spacer(Modifier.width(6.dp))
            Text("$simbolo · $hora", color = color,
                fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
                maxLines = 1, softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f))
            if (destacada) {
                Box(Modifier.clip(RoundedCornerShape(6.dp))
                    .background(if (impacto >= 7.0) Rojo43
                        else Ambar41)
                    .padding(horizontal = 8.dp, vertical = 3.dp)) {
                    Text(if (impacto >= 7.0) "🔥 IMPACTO ALTO"
                        else "IMPACTO " +
                            NoticiasImpacto92.textoImpacto(e),
                        color = Color.White, fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, softWrap = false)
                }
            } else {
                BarraSemaforo92((impacto / 10).toFloat(), color,
                    Modifier.width(86.dp))
                Spacer(Modifier.width(6.dp))
                Text(NoticiasImpacto92.textoImpacto(e),
                    color = Ambar41, fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, softWrap = false)
            }
        }
        Spacer(Modifier.height(7.dp))
        // Fase 93: titular y descripcion en horizontal con
        // ancho completo (antes icono + titular + variacion
        // + PUBLICO en una fila apretaban el titular y el
        // texto bajaba palabra por palabra en vertical).
        // Icono y titular arriba; debajo variacion, mini
        // grafica y PUBLICO/DECLARA, sin quitar informacion.
        Row(verticalAlignment = Alignment.Top) {
            if (principal != null) {
                IconoActivo43(principal.simbolo,
                    if (destacada) 62 else 46)
            } else {
                IconoDiseno49(Icons.Filled.Newspaper,
                    if (destacada) 62 else 46)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(e.titulo.uppercase(), color = Crema42,
                    fontSize = if (destacada) 17.sp else 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = if (destacada) 21.sp else 19.sp,
                    modifier = Modifier.fillMaxWidth())
                if (destacada) {
                    e.items.firstOrNull()?.resumenMostrado
                        ?.takeIf { it.isNotBlank() }?.let { resumen ->
                            Text(resumen, color = Suave43,
                                fontSize = 12.sp, maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth())
                        }
                    if (af.size > 1) Text("TAMBIÉN AFECTA: " +
                        af.drop(1).joinToString(", ") { it.simbolo },
                        color = Ambar41, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Top) {
            if (destacada && quote != null) {
                Column(horizontalAlignment = Alignment.Start,
                    modifier = Modifier.width(132.dp)) {
                    Text(formatoVariacion(quote.variacion24h),
                        color = if (quote.variacion24h >= 0)
                            Verde43 else Rojo43,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, softWrap = false)
                    Spark43(quote.serie, quote.variacion24h >= 0,
                        Modifier.fillMaxWidth())
                    Text("$simbolo / USD · 24H", color = Suave43,
                        fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, softWrap = false)
                }
            }
            Spacer(Modifier.weight(1f))
            PublicoDeclara92(e)
        }
        Spacer(Modifier.height(7.dp))
        // Impacto y correlacion con barras de semaforo.
        if (destacada) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("IMPACTO", color = Suave43, fontSize = 10.sp,
                        fontWeight = FontWeight.Bold)
                    Text(NoticiasImpacto92.textoImpacto(e),
                        color = color, fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold)
                    BarraSemaforo92((impacto / 10).toFloat(), color,
                        Modifier.fillMaxWidth())
                }
                Column(Modifier.weight(1f)) {
                    Text("CORRELACIÓN NOTICIA-PRECIO",
                        color = Suave43, fontSize = 10.sp,
                        fontWeight = FontWeight.Bold, maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis)
                    Text(correlacion?.first
                        ?: "SIN DATO REAL DE PRECIO",
                        color = if (correlacion == null) Rojo43
                            else Verde43,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, softWrap = false,
                        overflow = TextOverflow.Ellipsis)
                    BarraSemaforo92(correlacion?.second ?: 0f,
                        if (correlacion == null) Rojo43 else Verde43,
                        Modifier.fillMaxWidth())
                }
            }
        } else {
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
        }
        Text("TONO " + e.tono.uppercase() + " · " +
            e.fuentes.size + " FUENTE(S)" +
            if (e.hayPrimaria) " · PRIMARIA OFICIAL" else "",
            color = Suave43, fontSize = 10.sp)
        Spacer(Modifier.height(5.dp))
        // Abajo: activo y hora; derecha verificacion.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(9.dp).clip(CircleShape)
                .background(color))
            Spacer(Modifier.width(6.dp))
            Text("$simbolo · $hora", color = color,
                fontSize = 12.sp, fontWeight = FontWeight.Bold,
                maxLines = 1, softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f))
            val noVerificada = e.estado ==
                EstadoVerificacion.NO_VERIFICADA
            Text(e.estado.etiqueta.uppercase() + "  ›",
                color = if (noVerificada) Rojo43 else Verde43,
                fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
                maxLines = 1, softWrap = false)
        }
    } }
}
