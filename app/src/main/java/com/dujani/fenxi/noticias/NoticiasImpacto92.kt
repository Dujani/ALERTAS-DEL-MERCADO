// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias

import com.dujani.fenxi.*
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.ia.senalIA39
import com.dujani.fenxi.ajustes.MayusculasCore
import com.dujani.fenxi.nucleo.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Newspaper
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
    // Fase 94: temas que mueven mercado. Cada grupo que
    // aparece en titular o resumen suma impacto propio de
    // la noticia, aunque el precio aun no se haya movido:
    // la noticia prioritaria no espera a la explosion.
    private val TEMAS_MUEVEN_MERCADO: List<List<String>> = listOf(
        // Regulacion / gobierno / legal
        listOf("regulacion", "regulation", "sec", "cftc",
            "demanda", "lawsuit", "sancion", "multa", "ley",
            "congreso", "senado", "gobierno", "government",
            "arancel", "tariff", "decreto", "prohibicion", "ban"),
        // Adopcion / uso real
        listOf("adopcion", "adoption", "adopta", "adopt",
            "acepta", "accepts", "pagos", "payments",
            "integracion", "integration", "alianza",
            "partnership", "acuerdo", "deal"),
        // ETF / flujos / institucional
        listOf("etf", "flujos", "inflows", "outflows",
            "blackrock", "fidelity", "institucional",
            "institutional", "tesoreria", "treasury",
            "reserva estrategica", "strategic reserve"),
        // Ballenas / movimientos grandes
        listOf("ballena", "ballenas", "whale", "whales",
            "millones", "million", "billion", "mil millones"),
        // Seguridad / hack / quiebra
        listOf("hack", "hackeo", "exploit", "robo", "stolen",
            "vulneracion", "breach", "quiebra", "bankruptcy",
            "fraude", "fraud", "ataque", "attack"),
        // Empresas grandes / tecnologia que afecta al activo
        listOf("anthropic", "claude", "openai", "chatgpt",
            "nvidia", "apple", "microsoft", "google",
            "alphabet", "meta", "tesla", "amazon", "coinbase",
            "binance", "kraken", "microstrategy", "strategy",
            "inteligencia artificial", "artificial intelligence",
            "post-quantum", "post quantum", "postcuantico",
            "cuantico", "quantum", "chip", "semiconductor"),
        // Macro / bancos centrales
        listOf("reserva federal", "federal reserve", "fomc",
            "banxico", "banco central", "central bank",
            "inflacion", "inflation", "tasas de interes",
            "interest rate", "empleo", "jobs", "pib", "gdp",
            "recesion", "recession"),
        // Hecho nuevo del activo: lanzamiento, actualizacion,
        // listado, resultados
        listOf("lanza", "lanzamiento", "launch", "launches",
            "actualizacion", "upgrade", "mainnet", "listado",
            "listing", "resultados", "earnings", "ingresos",
            "revenue", "guia", "guidance", "anuncia",
            "announces", "publica", "publishes", "presenta")
    )

    private val FUENTES_CONOCIDAS = listOf(
        "the block", "coindesk", "cointelegraph", "decrypt",
        "reuters", "bloomberg", "bbc", "el economista",
        "el pais", "investing", "the guardian", "techcrunch",
        "ars technica", "reserva federal", "bce", "sec",
        "cftc", "anthropic oficial", "openai oficial",
        "google oficial", "microsoft oficial", "apple oficial",
        "nvidia oficial", "netflix oficial",
        "jpmorganchase oficial")

    /**
     * Impacto 0..10 con un decimal, fase 94: impacto PROPIO
     * de la noticia primero (activo afectado, importancia
     * del hecho, fuente, quien declara, novedad,
     * confirmacion de varias fuentes y temas que mueven
     * mercado: regulacion, adopcion, ETF, ballenas,
     * seguridad, empresas grandes y tecnologia). La
     * reaccion del precio solo CONFIRMA y suma; nunca es
     * requisito ni baja una noticia importante porque el
     * precio aun no se movio en ese instante.
     */
    // Fase 116: resultados de impacto reutilizados con
    // cache acotada; la clave incluye hora para que la
    // novedad se recalcule al pasar el tiempo.
    private val cacheImpacto116 =
        java.util.concurrent.ConcurrentHashMap<String, Double>()

    fun impacto10(e: Expediente,
                  variacionConfirmacion: Double? = null): Double {
        val clave = e.id + "|" + e.items.size + "|" +
            e.ultimaPublicacionEn + "|" + e.estado + "|" +
            (variacionConfirmacion?.let {
                kotlin.math.round(it * 10) } ?: "sin") + "|" +
            (System.currentTimeMillis() / 3_600_000L)
        cacheImpacto116[clave]?.let { return it }
        val resultado = impacto10SinCache116(
            e, variacionConfirmacion)
        if (cacheImpacto116.size > 300) cacheImpacto116.clear()
        cacheImpacto116[clave] = resultado
        return resultado
    }

    private fun impacto10SinCache116(
        e: Expediente,
        variacionConfirmacion: Double? = null): Double {
        val af = NoticiasUniversalesCore.afectados(e)
        val puntos = af.maxOfOrNull { it.puntos } ?: 0
        var base = minOf(puntos, 8) * 4
        val texto = sinAcentos(e.titulo + " " +
            e.items.joinToString(" ") {
                it.tituloMostrado + " " + it.resumenMostrado })
        val temas = TEMAS_MUEVEN_MERCADO.count { grupo ->
            // Fase 116: temas sin compilar patron por palabra.
            Patrones116.contieneAlguna(texto, grupo) }
        base += minOf(temas, 4) * 6
        base += when (e.clasificacion.acontecimiento) {
            TipoAcontecimiento.HACK_SEGURIDAD -> 14
            TipoAcontecimiento.REGULACION -> 14
            TipoAcontecimiento.ETF_FLUJOS -> 12
            TipoAcontecimiento.MACRO -> 12
            TipoAcontecimiento.RESULTADOS_GUIA -> 10
            TipoAcontecimiento.COMUNICADO -> 8
            TipoAcontecimiento.DECLARACION -> 6
            TipoAcontecimiento.OTRO -> 0
        }
        base += when (e.clasificacion.actor) {
            TipoActor.BANCO_CENTRAL, TipoActor.REGULADOR,
            TipoActor.PRESIDENTE_GOBIERNO -> 10
            TipoActor.EMPRESA, TipoActor.CEO_EMPRESARIO -> 7
            TipoActor.ANALISTA -> 3
            else -> 0
        }
        if (!e.clasificacion.quien.isNullOrBlank()) base += 5
        if (e.hayPrimaria) base += 10
        base += when {
            e.fuentes.size >= 3 -> 12
            e.fuentes.size == 2 -> 8
            e.fuentes.size == 1 -> 4
            else -> 0
        }
        if (e.fuentes.any { f ->
                FUENTES_CONOCIDAS.any {
                    sinAcentos(f).contains(it) } }) base += 6
        base += when (e.estado) {
            EstadoVerificacion.CONFIRMADA -> 12
            EstadoVerificacion.PARCIAL -> 7
            EstadoVerificacion.EN_DESARROLLO -> 4
            EstadoVerificacion.NO_VERIFICADA -> 0
            EstadoVerificacion.DESMENTIDA -> -20
        }
        // Novedad: hecho reciente y no republicado sube;
        // republicada baja, sin esconderla.
        val edadMs = System.currentTimeMillis() -
            e.ultimaPublicacionEn
        base += when {
            e.republicada -> -10
            edadMs in 0..(2 * 3_600_000L) -> 8
            edadMs in 0..(6 * 3_600_000L) -> 5
            edadMs in 0..(24 * 3_600_000L) -> 2
            else -> 0
        }
        // Precio como confirmacion: solo suma (hasta +10),
        // nunca resta ni es requisito para priorizar.
        if (variacionConfirmacion != null) {
            base += (minOf(abs(variacionConfirmacion), 25.0) /
                25.0 * 10).toInt()
        }
        return (base.coerceIn(5, 100) / 10.0)
    }

    fun textoImpacto(e: Expediente,
                     variacionConfirmacion: Double? = null): String =
        String.format(Locale.US, "%.1f / 10",
            impacto10(e, variacionConfirmacion))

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

    /**
     * Mayor impacto primero; a igual impacto, mas reciente.
     * [variaciones] es variacion 24 h real por id de activo
     * y solo confirma: una noticia importante sin movimiento
     * de precio todavia no baja por eso.
     */
    fun ordenadas(lista: List<Expediente>,
                  variaciones: Map<String, Double> =
                      emptyMap()): List<Expediente> {
        // Fase 100 tiempo real: confirmadas con correlacion
        // primero, escalonadas de mayor a menor impacto;
        // no confirmadas sin correlacion debajo, sin
        // revolverlas con las confirmadas. Al llegar una
        // noticia nueva la clave de la pantalla cambia y
        // se reordena al momento.
        // Fase 116: grupo e impacto se calculan una sola
        // vez por expediente antes de ordenar; antes se
        // recalculaban en cada comparacion del orden,
        // gastando memoria y tiempo con muchas noticias.
        data class Clave(val grupo: Int, val impacto: Double)
        fun clave(e: Expediente): Clave {
            val principal = NoticiasUniversalesCore
                .afectados(e).firstOrNull()
            val variacion = principal?.def?.id
                ?.let { variaciones[it] }
            val impacto = impacto10(e, variacion)
            val grupo = when {
                e.estado == EstadoVerificacion.DESMENTIDA -> 3
                // Confirmada con correlacion suma extra, no
                // es requisito: no verificada de impacto alto
                // sube junto a las confirmadas, marcada
                // NO VERIFICADA en su tarjeta.
                (e.estado == EstadoVerificacion.CONFIRMADA &&
                    variacion != null) || impacto >= 6.0 -> 0
                e.estado == EstadoVerificacion.CONFIRMADA ||
                    e.estado == EstadoVerificacion.PARCIAL -> 1
                else -> 2
            }
            return Clave(grupo, impacto +
                if (e.estado ==
                    EstadoVerificacion.CONFIRMADA) 0.5 else 0.0)
        }
        return lista.map { it to clave(it) }
            .sortedWith(compareBy<Pair<Expediente, Clave>> {
                it.second.grupo }
                .thenByDescending { it.second.impacto }
                .thenByDescending {
                    it.first.ultimaPublicacionEn })
            .map { it.first }
    }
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
    val quote = principal?.def?.let { state.quotes[it.id] }
    // Fase 94: impacto propio primero; la variacion real
    // del activo principal solo confirma y suma.
    val impacto = NoticiasImpacto92.impacto10(e,
        quote?.variacion24h)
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
                            NoticiasImpacto92.textoImpacto(e, quote?.variacion24h),
                        color = Color.White, fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, softWrap = false)
                }
            } else {
                BarraSemaforo92((impacto / 10).toFloat(), color,
                    Modifier.width(86.dp))
                Spacer(Modifier.width(6.dp))
                Text(NoticiasImpacto92.textoImpacto(e, quote?.variacion24h),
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
                    TAMANO_ICONO_MERCADO103)
            } else {
                IconoDiseno49(Icons.Filled.Newspaper,
                    TAMANO_ICONO_MERCADO103)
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
        // Fase 96: publicacion oficial de la empresa:
        // empresa, pais y activo que mas afecta.
        e.items.firstOrNull { it.empresa.isNotBlank() }?.let { of ->
            Text("OFICIAL · " + of.empresa.uppercase() +
                if (of.pais.isNotBlank())
                    " · " + of.pais.uppercase() else "",
                color = Verde43, fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold, maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Top) {
            // Fase 96: mini grafica de velas reales con su
            // variacion en TODAS las tarjetas, igual que la
            // primera, mismo lugar y tamano, sin quitar
            // impacto, correlacion, publico, declara, tono
            // ni fuentes. Sin serie real se declara, no se
            // inventan velas.
            Column(horizontalAlignment = Alignment.Start,
                modifier = Modifier.width(132.dp)) {
                if (quote != null) {
                    Text(formatoVariacion(quote.variacion24h),
                        color = if (quote.variacion24h >= 0)
                            Verde43 else Rojo43,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, softWrap = false)
                    val serie96 = quote.serie.ifEmpty {
                        quote.velas.map { it.cierre } }
                    if (serie96.size >= 2) {
                        Spark43(serie96, quote.variacion24h >= 0,
                            Modifier.fillMaxWidth(),
                            precioActual = quote.precio)
                    } else {
                        Text("SIN SERIE REAL TODAVÍA",
                            color = Rojo43, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1, softWrap = false)
                    }
                    Text("$simbolo / USD · 24H", color = Suave43,
                        fontSize = 10.sp, fontWeight = FontWeight.Bold,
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
                    Text(NoticiasImpacto92.textoImpacto(e, quote?.variacion24h),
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
        // Fase 100: debajo del tono, Entrada/Objetivo/Stop
        // sin contorno, solo letras con cantidad (Dato43),
        // sin modificar lo existente; sin senal se declara.
        val senal100 = principal?.def?.let { senalIA39(it, quote) }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Dato43("ENTRADA", senal100?.let { formatoPrecio(it.entrada,
                MayusculasCore.decimales63(it.entrada)) } ?: "SIN DATO",
                Crema42, Modifier.weight(1f))
            Dato43("OBJETIVO", senal100?.let { formatoPrecio(it.objetivo,
                MayusculasCore.decimales63(it.objetivo)) } ?: "SIN DATO",
                Verde43, Modifier.weight(1f))
            Dato43("STOP", senal100?.let { formatoPrecio(it.stopLoss,
                MayusculasCore.decimales63(it.stopLoss)) } ?: "SIN DATO",
                Rojo43, Modifier.weight(1f))
        }
        Spacer(Modifier.height(5.dp))
        // Fase 160: Abrir titular con nombre de quien
        // lo publico en todas; Abrir documento oficial
        // a la izquierda solo si hay fuente primaria
        // oficial con enlace real, titular a la derecha;
        // sin documento, solo titular en medio. Sin
        // inventar documento ni titular.
        val ctx160 = androidx.compose.ui.platform
            .LocalContext.current
        val oficial160 = e.items.firstOrNull {
            it.primaria && it.enlace.isNotBlank() }
        val titular160 = e.items.firstOrNull {
            it.enlace.isNotBlank() && it !== oficial160 }
            ?: e.items.firstOrNull {
                it.enlace.isNotBlank() }
        if (oficial160 != null && titular160 != null &&
            oficial160.enlace != titular160.enlace) {
            Row(horizontalArrangement =
                Arrangement.spacedBy(7.dp)) {
                Chip43("ABRIR DOCUMENTO OFICIAL",
                    modifier = Modifier.weight(1f)) {
                    abrirEnlace155(ctx160,
                        oficial160.enlace) }
                Chip43("ABRIR TITULAR " +
                    titular160.fuente.uppercase(),
                    modifier = Modifier.weight(1f)) {
                    abrirEnlace155(ctx160,
                        titular160.enlace) }
            }
        } else if (titular160 != null) {
            Chip43("ABRIR TITULAR " +
                titular160.fuente.uppercase(),
                modifier = Modifier.fillMaxWidth()) {
                abrirEnlace155(ctx160, titular160.enlace) }
        }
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
