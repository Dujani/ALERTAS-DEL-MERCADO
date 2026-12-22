package com.dujani.cryptoalert.ia

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

// ---------- Fase 6: IA híbrida Local/Online/Nube/Automático ----------
// Local es un motor determinista en el teléfono: indicadores calculados
// de series reales con fórmula visible y reglas de puntuación abiertas.
// Online usa la clave del propio usuario contra el proveedor que elija;
// Nube, un servidor suyo (Casa/Rentado) compatible con OpenAI. Ningún
// modo da señales de compra/venta como certezas: sesgo estimado,
// evidencias a favor/en contra, confianza como estimación, riesgos e
// invalidación siempre. Correlación nunca se presenta como causalidad.

enum class ModoIA(val etiqueta: String) {
    LOCAL("Local"), ONLINE("Online"), NUBE("Nube"), AUTOMATICO("Automático")
}

/**
 * Proveedores Online verificados en su documentación oficial el
 * 2026-12-17 (docs/FASE-6.md): precios USD por millón de tokens.
 * El modelo es editable por el usuario; estos son los de partida, los
 * más baratos de cada proveedor en esa fecha.
 */
enum class ProveedorIA(
    val nombre: String,
    val modeloDefecto: String,
    val endpoint: String,
    val precioEntradaMillon: Double,
    val precioSalidaMillon: Double,
    val notaCuota: String
) {
    OPENAI(
        "OpenAI", "gpt-6-luna", "https://api.openai.com/v1/chat/completions",
        0.10, 0.50,
        "Sin nivel gratuito de API; créditos prepagados. Precio verificado " +
            "2026-12-17 en developers.openai.com/api/docs/pricing."
    ),
    ANTHROPIC(
        "Anthropic (Claude)", "claude-haiku-5-5",
        "https://api.anthropic.com/v1/messages",
        0.10, 0.50,
        "Sin nivel gratuito de API; créditos prepagados. Haiku 5.5 a ese " +
            "precio en prompts de hasta 100 000 tokens (encima, 0,50/2,50). " +
            "Verificado 2026-12-17 en platform.claude.com/docs."
    ),
    GEMINI(
        "Google Gemini", "gemini-3.8-flash",
        "https://generativelanguage.googleapis.com/v1beta/models",
        0.75, 3.75,
        "Tiene nivel gratuito con límites (en ese nivel Google puede usar " +
            "el contenido para mejorar sus productos); precio de pago " +
            "verificado 2026-12-17, sube a 1,50/7,50 el 2027-01-01."
    ),
    COMPATIBLE(
        "Compatible con OpenAI", "", "",
        0.0, 0.0,
        "Endpoint y modelo tuyos; el precio por token no se conoce, así " +
            "que el coste se declara desconocido y no se inventa."
    )
}

// ---------- Indicadores locales (fórmula visible) ----------

/** Media móvil simple de los últimos [periodo] cierres. */
fun mediaMovil(cierres: List<Double>, periodo: Int): Double? =
    if (cierres.size < periodo || periodo <= 0) null
    else cierres.takeLast(periodo).average()

/** Serie EMA completa: k = 2/(periodo+1), semilla = SMA del periodo. */
fun serieEma(cierres: List<Double>, periodo: Int): List<Double> {
    if (cierres.size < periodo || periodo <= 0) return emptyList()
    val k = 2.0 / (periodo + 1)
    var ema = cierres.take(periodo).average()
    val salida = ArrayList<Double>(cierres.size - periodo + 1)
    salida += ema
    for (i in periodo until cierres.size) {
        ema = cierres[i] * k + ema * (1 - k)
        salida += ema
    }
    return salida
}

fun ema(cierres: List<Double>, periodo: Int): Double? =
    serieEma(cierres, periodo).lastOrNull()

/** RSI de Wilder (periodo 14 por defecto); 0..100. */
fun rsi(cierres: List<Double>, periodo: Int = 14): Double? {
    if (cierres.size < periodo + 1) return null
    var ganancia = 0.0
    var perdida = 0.0
    for (i in 1..periodo) {
        val cambio = cierres[i] - cierres[i - 1]
        if (cambio >= 0) ganancia += cambio else perdida -= cambio
    }
    ganancia /= periodo
    perdida /= periodo
    for (i in periodo + 1 until cierres.size) {
        val cambio = cierres[i] - cierres[i - 1]
        ganancia = (ganancia * (periodo - 1) + max(cambio, 0.0)) / periodo
        perdida = (perdida * (periodo - 1) + max(-cambio, 0.0)) / periodo
    }
    if (perdida == 0.0) return if (ganancia == 0.0) 50.0 else 100.0
    val rs = ganancia / perdida
    return 100.0 - 100.0 / (1.0 + rs)
}

data class Macd(val linea: Double, val senal: Double, val histograma: Double)

/** MACD 12/26/9 sobre cierres diarios. */
fun macd(cierres: List<Double>): Macd? {
    val rapida = serieEma(cierres, 12)
    val lenta = serieEma(cierres, 26)
    if (rapida.isEmpty() || lenta.isEmpty()) return null
    val desfase = rapida.size - lenta.size
    val lineaSerie = lenta.indices.map { rapida[it + desfase] - lenta[it] }
    val senal = serieEma(lineaSerie, 9).lastOrNull() ?: return null
    val linea = lineaSerie.last()
    return Macd(linea, senal, linea - senal)
}

/** Volatilidad: desviación de rendimientos diarios en % (ventana). */
fun volatilidadPct(cierres: List<Double>, ventana: Int = 30): Double? {
    val rend = rendimientosDiarios(cierres).takeLast(ventana)
    return volatilidadRealizada(rend)
}

/** Soporte = mínimo y resistencia = máximo de la ventana de cierres. */
fun soporteResistencia(
    cierres: List<Double>, ventana: Int = 60
): Pair<Double, Double>? {
    val tramo = cierres.takeLast(ventana)
    if (tramo.size < 10) return null
    return (tramo.minOrNull() ?: return null) to (tramo.maxOrNull() ?: return null)
}

// ---------- Contexto y evidencias ----------

data class EvidenciaIA(
    val titulo: String,
    val detalle: String,
    /** true = a favor del sesgo, false = en contra, null = contexto. */
    val aFavor: Boolean?,
    val fuente: String,
    val horaEn: Long,
    val enlace: String? = null
)

data class EscenarioIA(
    val nombre: String, val probabilidadPct: Int, val descripcion: String
)

data class AnalisisIA(
    val assetId: String,
    val simbolo: String,
    val nombre: String,
    val precio: Double,
    val variacion24h: Double,
    val sesgo: String,
    /** Puntuación -100 (bajista) .. +100 (alcista), estimada. */
    val puntuacion: Int,
    /** Confianza 0..100 como estimación, no probabilidad medida. */
    val confianza: Int,
    val resumen: String,
    val evidencias: List<EvidenciaIA>,
    val riesgos: List<String>,
    val invalidacion: String,
    val escenarios: List<EscenarioIA>,
    val modoUsado: String,
    val proveedor: String,
    val modelo: String,
    val generadoEn: Long,
    val costeUsd: Double?,
    val tokensEntrada: Int,
    val tokensSalida: Int,
    /** Texto íntegro del proveedor remoto, si lo hubo. */
    val textoRemoto: String? = null
)

/** Todo lo real que se reúne antes de analizar; nada se inventa. */
data class ContextoIA(
    val def: AssetDef,
    val quote: Quote?,
    /** Cierres diarios reales (serie histórica o velas diarias). */
    val cierres: List<Double>,
    val fuenteSerie: String,
    val serieEn: Long,
    val anomalia: Anomalia?,
    /** Correlaciones 30 días del activo, ya calculadas (fase 4). */
    val correlaciones: List<CorrelacionPar>,
    val simbolos: Map<String, String>,
    val expedientes: List<Expediente>,
    val eventosProximos: List<EventoMacro>,
    val miedoCodicia: MiedoCodicia?,
    /** Resumen de ballenas ya medido, si se cargó; null si no. */
    val ballenasResumen: String?,
    val ahoraMs: Long
)

private fun fmt(v: Double, dec: Int = 2): String =
    String.format(Locale.US, "%,.${dec}f", v)

private fun horaTexto(ms: Long): String {
    if (ms <= 0) return "sin hora"
    val f = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale("es", "MX"))
    f.timeZone = TimeZone.getTimeZone("America/Mexico_City")
    return f.format(Date(ms)) + " (hora de México)"
}

/**
 * Motor Local determinista: puntúa evidencias reales con reglas visibles.
 * Sin serie suficiente lo dice y baja la confianza; nunca rellena.
 */
fun analizarLocal(ctx: ContextoIA): AnalisisIA {
    val q = ctx.quote
    val precio = q?.precio ?: ctx.cierres.lastOrNull() ?: 0.0
    val cierres = ctx.cierres
    val evidencias = ArrayList<EvidenciaIA>()
    var puntos = 0.0
    var pesoTotal = 0.0
    fun sumar(p: Double, peso: Double) {
        puntos += p * peso
        pesoTotal += peso
    }

    val rsiV = rsi(cierres)
    if (rsiV != null) {
        val lectura = when {
            rsiV >= 70 -> "sobrecompra"
            rsiV >= 55 -> "zona alcista sin sobrecompra"
            rsiV > 45 -> "zona neutral"
            rsiV > 30 -> "zona bajista sin sobreventa"
            else -> "sobreventa"
        }
        val aporte = when {
            rsiV >= 70 -> -0.5
            rsiV >= 55 -> 0.7
            rsiV > 45 -> 0.0
            rsiV > 30 -> -0.7
            else -> 0.5
        }
        sumar(aporte, 2.0)
        evidencias += EvidenciaIA(
            "RSI ${fmt(rsiV, 1)} · $lectura",
            "RSI de Wilder (14) sobre ${cierres.size} cierres diarios. " +
                "Fórmula: 100 − 100/(1 + ganancia media/pérdida media).",
            if (aporte == 0.0) null else aporte > 0,
            ctx.fuenteSerie, ctx.serieEn
        )
    }
    val ema21 = ema(cierres, 21)
    if (ema21 != null && precio > 0) {
        val sobre = precio >= ema21
        val distancia = (precio / ema21 - 1) * 100
        sumar(if (sobre) 0.8 else -0.8, 2.0)
        evidencias += EvidenciaIA(
            if (sobre) "Precio sobre la EMA 21" else "Precio bajo la EMA 21",
            "EMA 21 diaria en ${fmt(ema21, ctx.def.decimales)}; el precio " +
                "está ${fmt(abs(distancia), 2)} % ${if (sobre) "por encima" else "por debajo"}.",
            sobre, ctx.fuenteSerie, ctx.serieEn
        )
    }
    val sma50 = mediaMovil(cierres, 50)
    if (sma50 != null && precio > 0) {
        val sobre = precio >= sma50
        sumar(if (sobre) 0.6 else -0.6, 1.5)
        evidencias += EvidenciaIA(
            if (sobre) "Precio sobre la media de 50 días"
            else "Precio bajo la media de 50 días",
            "Media móvil simple de 50 cierres diarios en " +
                "${fmt(sma50, ctx.def.decimales)}.",
            sobre, ctx.fuenteSerie, ctx.serieEn
        )
    }
    val macdV = macd(cierres)
    if (macdV != null) {
        val positivo = macdV.histograma >= 0
        sumar(if (positivo) 0.6 else -0.6, 1.5)
        evidencias += EvidenciaIA(
            "MACD ${if (positivo) "positivo" else "negativo"}",
            "MACD 12/26/9: línea ${fmt(macdV.linea, 4)}, señal " +
                "${fmt(macdV.senal, 4)}, histograma ${fmt(macdV.histograma, 4)}.",
            positivo, ctx.fuenteSerie, ctx.serieEn
        )
    }
    val volatilidad = volatilidadPct(cierres)
    if (volatilidad != null) {
        evidencias += EvidenciaIA(
            "Volatilidad diaria ${fmt(volatilidad, 2)} %",
            "Desviación de los rendimientos diarios de los últimos " +
                "30 días. Mide cuánto se mueve, no hacia dónde.",
            null, ctx.fuenteSerie, ctx.serieEn
        )
    }
    if (q != null) {
        val v = q.variacion24h
        sumar((v / 5.0).coerceIn(-1.0, 1.0), 1.0)
        evidencias += EvidenciaIA(
            "Variación 24 h ${formatoVariacion(v)}",
            "Precio ${fmt(q.precio, ctx.def.decimales)} ${ctx.def.unidad} " +
                "según ${q.fuente}, dato de ${horaTexto(q.datoEn)}.",
            if (v == 0.0) null else v > 0, q.fuente, q.datoEn
        )
        q.volumenRatio?.let { ratio ->
            val pct = (ratio - 1) * 100
            evidencias += EvidenciaIA(
                "Volumen ${if (pct >= 0) "+" else ""}${fmt(pct, 0)} % vs media",
                "Volumen de la última hora completa frente a la media de " +
                    "horas previas, según ${q.fuente}.",
                null, q.fuente, q.datoEn
            )
        }
    }
    ctx.anomalia?.let { a ->
        evidencias += EvidenciaIA(
            "Anomalía detectada (fase 5)",
            a.explicacion +
                if (a.sinNoticia) " Movimiento sin noticia localizada." else "",
            null, a.fuente, a.datoEn
        )
    }
    ctx.correlaciones.sortedByDescending { abs(it.coeficiente) }.take(3)
        .forEach { c ->
            val otro = if (c.a == ctx.def.id) c.b else c.a
            evidencias += EvidenciaIA(
                "Correlación con ${ctx.simbolos[otro] ?: otro}: " +
                    fmt(c.coeficiente, 2),
                "Pearson de rendimientos diarios, ventana " +
                    "${c.ventanaDias} días, ${c.muestras} muestras. " +
                    "Correlación no es causalidad.",
                null, "Cálculo local (fase 4)", c.calculadaEn
            )
        }
    val expedientesActivo = ctx.expedientes
        .filter { ctx.def.id in it.activos }
        .sortedByDescending { it.ultimaPublicacionEn }.take(4)
    expedientesActivo.forEach { e ->
        val tonoPuntos = when {
            e.tono.contains("positivo", true) -> 0.4
            e.tono.contains("negativo", true) -> -0.4
            else -> 0.0
        }
        if (tonoPuntos != 0.0) sumar(tonoPuntos, 0.8)
        val quien = e.clasificacion.quien?.let { " · $it" } ?: ""
        evidencias += EvidenciaIA(
            e.titulo,
            "${e.estado.etiqueta} · ${e.fuentes.size} fuente(s)$quien · " +
                "tono orientativo: ${e.tono}. ${e.motivoEstado}",
            if (tonoPuntos == 0.0) null else tonoPuntos > 0,
            e.fuentes.joinToString(", "),
            e.ultimaPublicacionEn,
            e.items.firstOrNull()?.enlace
        )
    }
    ctx.miedoCodicia?.let { m ->
        evidencias += EvidenciaIA(
            "Miedo y codicia: ${m.valor} de 100",
            "Índice de alternative.me, dato de ${horaTexto(m.datoEn)}. " +
                "Describe el ánimo del mercado cripto; no predice.",
            null, "alternative.me", m.datoEn
        )
    }
    ctx.ballenasResumen?.let { resumen ->
        evidencias += EvidenciaIA(
            "Ballenas y grandes movimientos", resumen, null,
            "Fuentes públicas (0.4.2)", ctx.ahoraMs
        )
    }
    ctx.eventosProximos
        .filter { it.instanteEn >= ctx.ahoraMs }
        .sortedBy { it.instanteEn }.take(2).forEach { e ->
            evidencias += EvidenciaIA(
                "Evento macro próximo: ${e.titulo}",
                "${e.organismo} · impacto ${e.impacto.etiqueta} · " +
                    horaTexto(e.instanteEn) + ". Puede mover el mercado " +
                    "en cualquier dirección.",
                null, e.fuente, e.instanteEn, e.enlace
            )
        }

    val puntuacion = if (pesoTotal == 0.0) 0
    else ((puntos / pesoTotal) * 100).toInt().coerceIn(-100, 100)
    val sesgo = when {
        puntuacion >= 25 -> "SESGO ALCISTA"
        puntuacion <= -25 -> "SESGO BAJISTA"
        else -> "SESGO NEUTRAL"
    }
    val conDireccion = evidencias.count { it.aFavor != null }
    val acuerdo = if (conDireccion == 0) 0.0 else {
        val aFavor = evidencias.count { it.aFavor == true }
        max(aFavor, conDireccion - aFavor).toDouble() / conDireccion
    }
    val confianza = when {
        pesoTotal == 0.0 -> 10
        else -> (25 + acuerdo * 45 + min(pesoTotal, 8.0) * 3)
            .toInt().coerceIn(10, 90)
    }
    val sr = soporteResistencia(cierres)
    val riesgos = ArrayList<String>()
    if (volatilidad != null && volatilidad >= 3.0) {
        riesgos += "Volatilidad diaria alta (${fmt(volatilidad, 2)} %): " +
            "movimientos bruscos en minutos son posibles."
    }
    if (rsiV != null && rsiV >= 70) {
        riesgos += "RSI en sobrecompra: el impulso puede agotarse."
    }
    if (rsiV != null && rsiV <= 30) {
        riesgos += "RSI en sobreventa: puede seguir cayendo antes de girar."
    }
    if (ctx.anomalia?.sinNoticia == true) {
        riesgos += "Movimiento sin noticia localizada: causa desconocida."
    }
    if (expedientesActivo.any {
            it.estado == EstadoVerificacion.NO_VERIFICADA ||
                it.estado == EstadoVerificacion.DESMENTIDA
        }
    ) {
        riesgos += "Hay noticias sin verificar o desmentidas sobre el activo."
    }
    if (ctx.eventosProximos.any {
            it.instanteEn in ctx.ahoraMs..(ctx.ahoraMs + 48 * 3_600_000L) &&
                it.impacto == ImpactoMacro.ALTO
        }
    ) {
        riesgos += "Evento macro de impacto alto en las próximas 48 horas."
    }
    if (cierres.size < 40) {
        riesgos += "Serie histórica corta (${cierres.size} cierres): " +
            "los indicadores son menos fiables."
    }
    if (riesgos.isEmpty()) {
        riesgos += "Sin riesgos destacados medidos; el mercado puede " +
            "moverse por causas no visibles en estas evidencias."
    }
    val invalidacion = when {
        sr == null ->
            "Sin serie suficiente para fijar un nivel de invalidación medido."
        puntuacion >= 0 ->
            "Cierre diario por debajo del soporte de " +
                "${fmt(sr.first, ctx.def.decimales)} ${ctx.def.unidad} " +
                "(mínimo de 60 días) invalidaría el sesgo actual."
        else ->
            "Cierre diario por encima de la resistencia de " +
                "${fmt(sr.second, ctx.def.decimales)} ${ctx.def.unidad} " +
                "(máximo de 60 días) invalidaría el sesgo actual."
    }
    val probAlcista = (50 + puntuacion / 2).coerceIn(5, 95)
    val probBajista = (50 - puntuacion / 2).coerceIn(5, 95)
    val probNeutral = (100 - probAlcista - probBajista).coerceAtLeast(0)
    val escenarios = listOf(
        EscenarioIA(
            "Escenario alcista", probAlcista,
            "Si las evidencias a favor se mantienen y el precio respeta " +
                "los niveles medidos. Estimación, no certeza."
        ),
        EscenarioIA(
            "Escenario neutral", probNeutral,
            "Movimiento lateral mientras las evidencias sigan mezcladas."
        ),
        EscenarioIA(
            "Escenario bajista", probBajista,
            "Si dominan las evidencias en contra o se rompe la invalidación."
        )
    )
    val resumen = buildString {
        append(
            when (sesgo) {
                "SESGO ALCISTA" ->
                    "Las evidencias medidas se inclinan al alza"
                "SESGO BAJISTA" ->
                    "Las evidencias medidas se inclinan a la baja"
                else -> "Las evidencias medidas están mezcladas"
            }
        )
        append(
            " (puntuación $puntuacion de -100 a +100, confianza estimada " +
                "$confianza %). "
        )
        if (rsiV != null) append("RSI ${fmt(rsiV, 1)}. ")
        if (ema21 != null && precio > 0) {
            append(
                "Precio ${if (precio >= ema21) "sobre" else "bajo"} la EMA 21. "
            )
        }
        append(
            "Es una estimación con las evidencias de abajo, no una " +
                "recomendación de compra o venta."
        )
    }
    return AnalisisIA(
        assetId = ctx.def.id, simbolo = ctx.def.simbolo,
        nombre = ctx.def.nombre, precio = precio,
        variacion24h = q?.variacion24h ?: 0.0,
        sesgo = sesgo, puntuacion = puntuacion, confianza = confianza,
        resumen = resumen, evidencias = evidencias, riesgos = riesgos,
        invalidacion = invalidacion, escenarios = escenarios,
        modoUsado = "Local", proveedor = "Motor local determinista",
        modelo = "Reglas visibles en el teléfono",
        generadoEn = ctx.ahoraMs, costeUsd = 0.0,
        tokensEntrada = 0, tokensSalida = 0
    )
}

// ---------- Prompt exacto (vista previa y consentimiento) ----------

/**
 * Texto íntegro que se enviaría al proveedor remoto. La vista previa
 * muestra exactamente esto; no se envía nada más.
 */
fun construirPrompt(ctx: ContextoIA, local: AnalisisIA): String {
    val sb = StringBuilder()
    sb.appendLine(
        "Eres un analista financiero prudente. Analiza el activo con SOLO " +
            "las evidencias siguientes, en español. No inventes datos ni " +
            "fuentes. No des señales de compra o venta como certezas. " +
            "Correlación no es causalidad. Responde con estas secciones " +
            "exactas: RESUMEN, SESGO, CONFIANZA, A FAVOR, EN CONTRA, " +
            "RIESGOS, INVALIDACIÓN, ESCENARIOS."
    )
    sb.appendLine()
    sb.appendLine(
        "Activo: ${ctx.def.simbolo} · ${ctx.def.nombre} " +
            "(${ctx.def.categoria.etiqueta})"
    )
    sb.appendLine(
        "Precio: ${fmt(local.precio, ctx.def.decimales)} ${ctx.def.unidad}, " +
            "variación 24 h ${formatoVariacion(local.variacion24h)}"
    )
    sb.appendLine(
        "Análisis local previo: ${local.sesgo}, puntuación " +
            "${local.puntuacion}, confianza estimada ${local.confianza} %."
    )
    sb.appendLine()
    sb.appendLine("Evidencias medidas (fuente y hora de cada una):")
    local.evidencias.forEach { e ->
        sb.appendLine(
            "- ${e.titulo}: ${e.detalle} [${e.fuente}, ${horaTexto(e.horaEn)}]"
        )
    }
    sb.appendLine()
    sb.appendLine("Riesgos medidos:")
    local.riesgos.forEach { sb.appendLine("- $it") }
    sb.appendLine()
    sb.appendLine("Invalidación local: ${local.invalidacion}")
    return sb.toString().trim()
}

/** Estimación gruesa y declarada: ~4 caracteres por token. */
fun estimarTokens(texto: String): Int =
    ceil(texto.length / 4.0).toInt().coerceAtLeast(1)

const val TOKENS_SALIDA_MAX = 700

/** Coste estimado en USD; null si el proveedor no publica precio. */
fun costeEstimadoUsd(
    proveedor: ProveedorIA, tokensEntrada: Int,
    tokensSalida: Int = TOKENS_SALIDA_MAX
): Double? {
    if (proveedor == ProveedorIA.COMPATIBLE) return null
    return tokensEntrada * proveedor.precioEntradaMillon / 1_000_000.0 +
        tokensSalida * proveedor.precioSalidaMillon / 1_000_000.0
}

fun costeRealUsd(
    proveedor: ProveedorIA, tokensEntrada: Int, tokensSalida: Int
): Double? = costeEstimadoUsd(proveedor, tokensEntrada, tokensSalida)

// ---------- Límite de gasto ----------

fun claveMes(ahoraMs: Long): String {
    val f = SimpleDateFormat("yyyy-MM", Locale.US)
    f.timeZone = TimeZone.getTimeZone("America/Mexico_City")
    return f.format(Date(ahoraMs))
}

/** Gasto del mes vigente; si cambió el mes, el contador vuelve a cero. */
fun gastoVigente(gastoGuardado: Double, mesGuardado: String, ahoraMs: Long): Double =
    if (mesGuardado == claveMes(ahoraMs)) gastoGuardado else 0.0

fun puedeGastar(gastoMes: Double, limite: Double, estimado: Double?): Boolean =
    limite <= 0 || estimado == null || gastoMes + estimado <= limite

fun porcentajeGasto(gastoMes: Double, limite: Double): Int =
    if (limite <= 0) 0
    else ((gastoMes / limite) * 100).toInt().coerceIn(0, 100)

// ---------- Clave: enmascarado y consentimiento ----------

/** Nunca se muestra la clave completa: solo los últimos 4 caracteres. */
fun enmascararClave(clave: String): String =
    if (clave.length <= 4) "••••"
    else "••••••••" + clave.takeLast(4)

/** Destino exacto al que se enviaría; si cambia, hay que consentir otra vez. */
fun destinoEnvio(
    modo: ModoIA, proveedor: ProveedorIA, modelo: String, endpoint: String
): String = when (modo) {
    ModoIA.ONLINE -> "Online · ${proveedor.nombre} · $modelo · ${proveedor.endpoint}"
    ModoIA.NUBE -> "Nube · $modelo · $endpoint"
    else -> modo.etiqueta
}

fun necesitaConsentimiento(destino: String, consentido: String): Boolean =
    destino != consentido

// ---------- Enrutado Automático (reglas visibles) ----------

data class DecisionAutomatica(val modo: ModoIA, val motivo: String)

/**
 * Reglas visibles de Automático: sin conexión o sin clave/servidor,
 * Local; análisis complejo con servidor propio, Nube; con clave y
 * presupuesto, Online; en cualquier otro caso, Local.
 */
fun enrutarAutomatico(
    hayConexion: Boolean,
    tieneClaveOnline: Boolean,
    tieneServidorNube: Boolean,
    gastoMes: Double,
    limiteGasto: Double,
    costeEstimado: Double?,
    complejidadAlta: Boolean
): DecisionAutomatica = when {
    !hayConexion -> DecisionAutomatica(
        ModoIA.LOCAL, "Sin conexión: responde el motor Local."
    )
    complejidadAlta && tieneServidorNube -> DecisionAutomatica(
        ModoIA.NUBE,
        "Análisis complejo y servidor propio configurado: responde Nube."
    )
    tieneClaveOnline && puedeGastar(gastoMes, limiteGasto, costeEstimado) ->
        DecisionAutomatica(
            ModoIA.ONLINE,
            "Con conexión, clave guardada y presupuesto disponible: " +
                "responde Online."
        )
    tieneClaveOnline -> DecisionAutomatica(
        ModoIA.LOCAL,
        "El coste estimado supera el límite mensual: responde Local " +
            "para no gastar."
    )
    tieneServidorNube -> DecisionAutomatica(
        ModoIA.NUBE,
        "Sin clave Online pero con servidor propio: responde Nube."
    )
    else -> DecisionAutomatica(
        ModoIA.LOCAL,
        "Sin clave Online ni servidor Nube: responde el motor Local."
    )
}

// ---------- Cuerpos y parsers de proveedores ----------

fun cuerpoOpenAI(modelo: String, prompt: String): String =
    JSONObject()
        .put("model", modelo)
        .put(
            "messages", JSONArray()
                .put(
                    JSONObject().put("role", "system").put(
                        "content",
                        "Analista financiero prudente. Español. Sin certezas."
                    )
                )
                .put(JSONObject().put("role", "user").put("content", prompt))
        )
        .put("max_tokens", TOKENS_SALIDA_MAX)
        .toString()

fun cuerpoAnthropic(modelo: String, prompt: String): String =
    JSONObject()
        .put("model", modelo)
        .put("max_tokens", TOKENS_SALIDA_MAX)
        .put(
            "system",
            "Analista financiero prudente. Español. Sin certezas."
        )
        .put(
            "messages", JSONArray().put(
                JSONObject().put("role", "user").put("content", prompt)
            )
        )
        .toString()

fun cuerpoGemini(prompt: String): String =
    JSONObject()
        .put(
            "contents", JSONArray().put(
                JSONObject().put(
                    "parts", JSONArray().put(
                        JSONObject().put("text", prompt)
                    )
                )
            )
        )
        .put(
            "generationConfig",
            JSONObject().put("maxOutputTokens", TOKENS_SALIDA_MAX)
        )
        .toString()

data class RespuestaIA(
    val texto: String, val tokensEntrada: Int, val tokensSalida: Int
)

/** OpenAI y compatibles: choices[0].message.content + usage. */
fun parseRespuestaOpenAI(json: String): RespuestaIA {
    val raiz = JSONObject(json)
    raiz.optJSONObject("error")?.let { error ->
        throw IllegalStateException(
            error.optString("message", "El proveedor devolvió un error.")
        )
    }
    val texto = raiz.optJSONArray("choices")
        ?.optJSONObject(0)?.optJSONObject("message")
        ?.optString("content")?.trim().orEmpty()
    if (texto.isEmpty()) {
        throw IllegalStateException("Respuesta vacía del proveedor.")
    }
    val usage = raiz.optJSONObject("usage")
    return RespuestaIA(
        texto,
        usage?.optInt("prompt_tokens", 0) ?: 0,
        usage?.optInt("completion_tokens", 0) ?: 0
    )
}

/** Anthropic Messages: content[].text + usage input/output_tokens. */
fun parseRespuestaAnthropic(json: String): RespuestaIA {
    val raiz = JSONObject(json)
    if (raiz.optString("type") == "error") {
        throw IllegalStateException(
            raiz.optJSONObject("error")?.optString("message")
                ?: "Anthropic devolvió un error."
        )
    }
    val bloques = raiz.optJSONArray("content")
    val texto = buildString {
        if (bloques != null) {
            for (i in 0 until bloques.length()) {
                val b = bloques.optJSONObject(i) ?: continue
                if (b.optString("type") == "text") append(b.optString("text"))
            }
        }
    }.trim()
    if (texto.isEmpty()) {
        throw IllegalStateException("Respuesta vacía de Anthropic.")
    }
    val usage = raiz.optJSONObject("usage")
    return RespuestaIA(
        texto,
        usage?.optInt("input_tokens", 0) ?: 0,
        usage?.optInt("output_tokens", 0) ?: 0
    )
}

/** Gemini generateContent: candidates[0].content.parts[].text + usageMetadata. */
fun parseRespuestaGemini(json: String): RespuestaIA {
    val raiz = JSONObject(json)
    raiz.optJSONObject("error")?.let { error ->
        throw IllegalStateException(
            error.optString("message", "Gemini devolvió un error.")
        )
    }
    val partes = raiz.optJSONArray("candidates")
        ?.optJSONObject(0)?.optJSONObject("content")
        ?.optJSONArray("parts")
    val texto = buildString {
        if (partes != null) {
            for (i in 0 until partes.length()) {
                append(partes.optJSONObject(i)?.optString("text").orEmpty())
            }
        }
    }.trim()
    if (texto.isEmpty()) {
        throw IllegalStateException("Respuesta vacía de Gemini.")
    }
    val usage = raiz.optJSONObject("usageMetadata")
    return RespuestaIA(
        texto,
        usage?.optInt("promptTokenCount", 0) ?: 0,
        usage?.optInt("candidatesTokenCount", 0) ?: 0
    )
}

/**
 * Fusiona la respuesta remota con el análisis local: las evidencias y
 * cifras medidas no se sustituyen por texto del modelo; el resumen
 * remoto se muestra como tal y el texto íntegro queda guardado.
 */
fun fusionarRemoto(
    local: AnalisisIA, respuesta: RespuestaIA, modo: ModoIA,
    proveedorNombre: String, modelo: String, costeUsd: Double?,
    ahoraMs: Long
): AnalisisIA {
    val primeraLinea = respuesta.texto.lineSequence()
        .map { it.trim().trim('#', '*', ' ') }
        .firstOrNull { it.length > 20 }
    return local.copy(
        resumen = (primeraLinea ?: local.resumen) +
            " (Resumen de $proveedorNombre sobre las evidencias medidas; " +
            "estimación, no recomendación.)",
        modoUsado = modo.etiqueta,
        proveedor = proveedorNombre,
        modelo = modelo,
        generadoEn = ahoraMs,
        costeUsd = costeUsd,
        tokensEntrada = respuesta.tokensEntrada,
        tokensSalida = respuesta.tokensSalida,
        textoRemoto = respuesta.texto
    )
}

