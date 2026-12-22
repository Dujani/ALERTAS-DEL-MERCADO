package com.dujani.cryptoalert.analisis

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

// ---------- Fase 8: escenarios, oportunidades/riesgos, simulador,
// informes, memoria histórica e investigación profunda ----------
// Todo se calcula en el teléfono desde datos reales ya cargados
// (precios, series diarias Kraken/Yahoo, expedientes, anomalías y
// calendario). Las probabilidades son una ESTIMACIÓN por reglas
// visibles que suman 100, no una probabilidad medida ni una señal de
// compra/venta. El simulador usa ventanas históricas reales: el
// pasado no garantiza el futuro y se declara en pantalla.

data class EscenarioF8(
    val nombre: String,               // ALCISTA / NEUTRAL / BAJISTA
    val descripcion: String,
    val probabilidadPct: Int,         // estimación, suma 100 entre los 3
    val evidencias: List<String>,
    val invalidacion: String,
    val rangoTexto: String,
    val principal: Boolean
)

data class ConjuntoEscenarios(
    val assetId: String,
    val simbolo: String,
    val precio: Double,
    val variacion24h: Double,
    val fuente: String,
    val datoEn: Long,
    val escenarios: List<EscenarioF8>,
    val confianza: Int,               // 0..100 estimación por cobertura
    val riesgos: List<String>,
    val generadoEn: Long
) {
    val principal: EscenarioF8 get() = escenarios.first { it.principal }
}

private fun fmt8(v: Double, dec: Int = 2): String =
    String.format(Locale.US, "%,.${dec}f", v)

fun horaMexico8(ms: Long): String {
    if (ms <= 0) return "sin hora"
    val f = SimpleDateFormat("dd MMM HH:mm", Locale("es", "MX"))
    f.timeZone = TimeZone.getTimeZone("America/Mexico_City")
    return f.format(Date(ms)) + " (México)"
}

/**
 * Tres escenarios por reglas visibles sobre indicadores reales.
 * Devuelve null si no hay serie diaria suficiente (>= 30 cierres):
 * sin historia no se inventa una probabilidad.
 */
fun generarEscenarios(
    def: AssetDef,
    quote: Quote?,
    cierres: List<Double>,
    expedientesActivo: Int,
    miedoCodicia: Int?,
    ahoraMs: Long
): ConjuntoEscenarios? {
    if (quote == null || cierres.size < 30) return null
    val precio = quote.precio
    val ema20 = ema(cierres, 20)
    val ema50 = ema(cierres, 50)
    val rsiV = rsi(cierres)
    val macdV = macd(cierres)
    val sr = soporteResistencia(cierres, 60)
    val vol = volatilidadPct(cierres, 30)

    var alcista = 34.0
    var bajista = 33.0
    var neutral = 33.0
    val evAlcista = mutableListOf<String>()
    val evBajista = mutableListOf<String>()
    val evNeutral = mutableListOf<String>()

    if (ema20 != null && ema50 != null) {
        if (ema20 > ema50) {
            alcista += 10; bajista -= 6; neutral -= 4
            evAlcista += "EMA 20 (${fmt8(ema20, def.decimales)}) por encima de EMA 50 (${fmt8(ema50, def.decimales)})"
        } else {
            bajista += 10; alcista -= 6; neutral -= 4
            evBajista += "EMA 20 (${fmt8(ema20, def.decimales)}) por debajo de EMA 50 (${fmt8(ema50, def.decimales)})"
        }
    }
    if (ema20 != null) {
        if (precio > ema20) {
            alcista += 6; bajista -= 4; neutral -= 2
            evAlcista += "Precio por encima de la EMA 20"
        } else {
            bajista += 6; alcista -= 4; neutral -= 2
            evBajista += "Precio por debajo de la EMA 20"
        }
    }
    if (rsiV != null) {
        when {
            rsiV in 50.0..68.0 -> {
                alcista += 7; neutral -= 3; bajista -= 4
                evAlcista += "RSI ${rsiV.toInt()} en zona de impulso sin sobrecompra"
            }
            rsiV > 72.0 -> {
                bajista += 7; alcista -= 5; neutral -= 2
                evBajista += "RSI ${rsiV.toInt()} en sobrecompra: riesgo de corrección"
            }
            rsiV in 32.0..50.0 -> {
                bajista += 5; neutral += 2; alcista -= 7
                evBajista += "RSI ${rsiV.toInt()} débil, por debajo de 50"
            }
            rsiV < 30.0 -> {
                alcista += 5; bajista -= 3; neutral -= 2
                evAlcista += "RSI ${rsiV.toInt()} en sobreventa: posible rebote, no garantizado"
            }
            else -> {
                neutral += 6; alcista -= 3; bajista -= 3
                evNeutral += "RSI ${rsiV.toInt()} en zona media"
            }
        }
    }
    if (macdV != null) {
        if (macdV.histograma > 0) {
            alcista += 6; bajista -= 4; neutral -= 2
            evAlcista += "MACD positivo (histograma ${fmt8(macdV.histograma, 4)})"
        } else {
            bajista += 6; alcista -= 4; neutral -= 2
            evBajista += "MACD negativo (histograma ${fmt8(macdV.histograma, 4)})"
        }
    }
    val var24 = quote.variacion24h
    when {
        var24 >= 2.0 -> { alcista += 5; bajista -= 3; neutral -= 2
            evAlcista += "Variación 24 h ${formatoVariacion(var24)}" }
        var24 <= -2.0 -> { bajista += 5; alcista -= 3; neutral -= 2
            evBajista += "Variación 24 h ${formatoVariacion(var24)}" }
        abs(var24) < 0.7 -> { neutral += 5; alcista -= 2; bajista -= 3
            evNeutral += "Variación 24 h pequeña (${formatoVariacion(var24)}): rango" }
    }
    quote.volumenRatio?.let { vr ->
        if (vr >= 1.4) {
            if (var24 >= 0) { alcista += 4; evAlcista += "Volumen ${fmt8(vr, 1)}× su media acompañando la subida" }
            else { bajista += 4; evBajista += "Volumen ${fmt8(vr, 1)}× su media acompañando la bajada" }
        } else if (vr < 0.7) {
            neutral += 3; evNeutral += "Volumen bajo (${fmt8(vr, 1)}× su media), sin ruptura"
        }
    }
    if (sr != null) {
        val (soporte, resistencia) = sr
        val rango = resistencia - soporte
        if (rango > 0) {
            val pos = (precio - soporte) / rango
            when {
                pos > 0.85 -> { bajista += 4; alcista -= 2; neutral -= 2
                    evBajista += "Precio junto a la resistencia de 60 días (${fmt8(resistencia, def.decimales)})" }
                pos < 0.15 -> { alcista += 4; bajista -= 2; neutral -= 2
                    evAlcista += "Precio junto al soporte de 60 días (${fmt8(soporte, def.decimales)})" }
                pos in 0.4..0.6 -> { neutral += 4; alcista -= 2; bajista -= 2
                    evNeutral += "Precio en mitad del rango de 60 días" }
            }
        }
    }
    if (miedoCodicia != null) {
        when {
            miedoCodicia <= 20 -> { alcista += 3; bajista -= 2; neutral -= 1
                evAlcista += "Miedo y codicia en $miedoCodicia (miedo extremo): contexto contrario, no señal" }
            miedoCodicia >= 80 -> { bajista += 3; alcista -= 2; neutral -= 1
                evBajista += "Miedo y codicia en $miedoCodicia (codicia extrema): contexto de euforia" }
        }
    }
    if (expedientesActivo > 0) {
        evNeutral += "$expedientesActivo expediente(s) de noticias mencionan este activo: revisar antes de concluir"
    }

    // Normalizar a 100 con mínimo 5 por escenario (incertidumbre real).
    val bruto = listOf(alcista, neutral, bajista).map { max(5.0, it) }
    val total = bruto.sum()
    var probs = bruto.map { (it / total * 100).toInt() }.toMutableList()
    var resto = 100 - probs.sum()
    val orden = probs.indices.sortedByDescending { probs[it] }
    var i = 0
    while (resto != 0 && orden.isNotEmpty()) {
        val idx = orden[i % orden.size]
        if (resto > 0) { probs[idx]++; resto-- }
        else if (probs[idx] > 5) { probs[idx]--; resto++ }
        i++
        if (i > 300) break
    }
    val maxProb = probs.max()
    val soporte = sr?.first
    val resistencia = sr?.second
    fun rango(a: Double?, b: Double?): String =
        if (a != null && b != null) "${fmt8(a, def.decimales)} – ${fmt8(b, def.decimales)} ${def.unidad}"
        else "sin rango medido (serie corta)"

    val escenarios = listOf(
        EscenarioF8(
            "ALCISTA", "Ruptura y continuidad al alza", probs[0],
            evAlcista.ifEmpty { listOf("Sin evidencias alcistas medidas ahora") },
            if (soporte != null) "Cierre diario por debajo del soporte ${fmt8(soporte, def.decimales)}"
            else "Cierre diario por debajo de la EMA 20",
            "Objetivo estimado: " + rango(
                resistencia,
                resistencia?.let { it + (vol ?: 2.0) / 100.0 * precio * 2 }
            ),
            probs[0] == maxProb
        ),
        EscenarioF8(
            "NEUTRAL", "Rango lateral y consolidación", probs[1],
            evNeutral.ifEmpty { listOf("Sin evidencias de rango medidas ahora") },
            "Ruptura del rango de 60 días con volumen fuera de lo habitual",
            "Rango probable: " + rango(soporte, resistencia),
            probs[1] == maxProb && probs[0] != maxProb
        ),
        EscenarioF8(
            "BAJISTA", "Pérdida de soporte y corrección", probs[2],
            evBajista.ifEmpty { listOf("Sin evidencias bajistas medidas ahora") },
            if (resistencia != null) "Recuperación y cierre diario sobre ${fmt8(resistencia, def.decimales)}"
            else "Recuperación y cierre diario sobre la EMA 20",
            "Objetivo estimado: " + rango(
                soporte?.let { it - (vol ?: 2.0) / 100.0 * precio * 2 },
                soporte
            ),
            probs[2] == maxProb && probs[0] != maxProb && probs[1] != maxProb
        )
    )
    val cobertura = listOf(ema20, ema50, rsiV, macdV, sr, vol, quote.volumenRatio)
        .count { it != null }
    val confianza = (35 + cobertura * 8 + min(15, cierres.size / 12))
        .coerceIn(20, 90)
    val riesgos = mutableListOf(
        "Probabilidades estimadas por reglas visibles, no medidas: pueden fallar.",
        "Un acontecimiento externo (macro, regulación, ballenas) invalida el escenario sin aviso."
    )
    if (vol != null && vol > 3.0) riesgos +=
        "Volatilidad diaria alta (${fmt8(vol, 1)} %): rangos amplios y saltos bruscos."
    if (expedientesActivo == 0) riesgos +=
        "Sin expedientes recientes del activo: el contexto de noticias puede estar incompleto."
    return ConjuntoEscenarios(
        def.id, def.simbolo, precio, var24, quote.fuente, quote.datoEn,
        escenarios, confianza, riesgos, ahoraMs
    )
}

// ---------- Oportunidades y riesgos puntuados ----------

data class PuntuacionActivo(
    val def: AssetDef,
    val quote: Quote,
    val oportunidad: Int,          // 0..100
    val riesgo: Int,               // 0..100
    val desgloseOportunidad: List<String>,
    val desgloseRiesgo: List<String>,
    val rsi: Double?,
    val cobertura: String          // qué datos reales entraron
)

/**
 * Puntúa oportunidad y riesgo por separado con desglose visible.
 * Sin serie diaria la puntuación usa solo precio/variación/volumen y
 * la cobertura lo declara: ningún activo recibe preferencia.
 */
fun puntuarActivo(
    def: AssetDef,
    quote: Quote,
    cierres: List<Double>,
    expedientesActivo: Int
): PuntuacionActivo {
    var op = 50.0
    var ri = 50.0
    val dOp = mutableListOf<String>()
    val dRi = mutableListOf<String>()
    val var24 = quote.variacion24h
    val impulso = (var24 * 4).coerceIn(-20.0, 20.0)
    op += impulso; ri -= impulso
    dOp += "Impulso 24 h ${formatoVariacion(var24)}: ${if (impulso >= 0) "+" else ""}${impulso.toInt()}"
    dRi += "Impulso 24 h contrario al riesgo: ${if (-impulso >= 0) "+" else ""}${(-impulso).toInt()}"

    val ema20 = ema(cierres, 20)
    val ema50 = ema(cierres, 50)
    if (ema20 != null && ema50 != null) {
        if (ema20 > ema50) { op += 12; ri -= 8; dOp += "Tendencia EMA 20 > EMA 50: +12"; dRi += "Tendencia alcista reduce riesgo: -8" }
        else { ri += 12; op -= 8; dRi += "Tendencia EMA 20 < EMA 50: +12"; dOp += "Tendencia bajista resta oportunidad: -8" }
    }
    val rsiV = rsi(cierres)
    if (rsiV != null) {
        when {
            rsiV in 50.0..68.0 -> { op += 10; dOp += "RSI ${rsiV.toInt()} zona sana: +10" }
            rsiV > 72.0 -> { ri += 12; op -= 6; dRi += "RSI ${rsiV.toInt()} sobrecompra: +12"; dOp += "Sobrecompra resta: -6" }
            rsiV < 30.0 -> { ri += 8; op += 4; dRi += "RSI ${rsiV.toInt()} sobreventa (caída fuerte): +8"; dOp += "Sobreventa, posible rebote: +4" }
            rsiV < 45.0 -> { ri += 8; dRi += "RSI ${rsiV.toInt()} débil: +8" }
            else -> { dOp += "RSI ${rsiV.toInt()} neutral: +0" }
        }
    }
    val macdV = macd(cierres)
    if (macdV != null) {
        if (macdV.histograma > 0) { op += 8; dOp += "MACD positivo: +8" }
        else { ri += 8; dRi += "MACD negativo: +8" }
    }
    quote.volumenRatio?.let { vr ->
        if (vr >= 1.4 && var24 >= 0) { op += 8; dOp += "Volumen ${fmt8(vr, 1)}× con subida: +8" }
        if (vr >= 1.4 && var24 < 0) { ri += 8; dRi += "Volumen ${fmt8(vr, 1)}× con bajada: +8" }
    }
    val vol = volatilidadPct(cierres, 30)
    if (vol != null && vol > 3.0) { ri += 8; dRi += "Volatilidad ${fmt8(vol, 1)} % diaria: +8" }
    if (expedientesActivo > 0) {
        dOp += "$expedientesActivo expediente(s) recientes: contexto a revisar, +0"
        dRi += "$expedientesActivo expediente(s) recientes: incertidumbre de noticias, +0"
    }
    val cobertura = when {
        cierres.size >= 50 -> "Serie diaria real de ${cierres.size} cierres + precio ${quote.fuente}"
        cierres.isNotEmpty() -> "Serie corta (${cierres.size} cierres) + precio ${quote.fuente}"
        else -> "Solo precio/variación/volumen de ${quote.fuente}; sin serie diaria cargada"
    }
    return PuntuacionActivo(
        def, quote,
        op.toInt().coerceIn(0, 100), ri.toInt().coerceIn(0, 100),
        dOp, dRi, rsiV, cobertura
    )
}

// ---------- Simulador con ventanas históricas reales ----------

enum class RiesgoSimulador(val etiqueta: String, val exposicion: Double) {
    CONSERVADOR("Conservador", 0.30),
    MODERADO("Moderado", 0.60),
    AGRESIVO("Agresivo", 1.00)
}

data class ResultadoSimulacion(
    val simbolo: String,
    val capital: Double,
    val riesgo: RiesgoSimulador,
    val horizonteMeses: Int,
    val diasVentana: Int,
    val ventanas: Int,
    val retornoBajistaPct: Double,    // percentil 25 histórico
    val retornoNeutralPct: Double,    // mediana histórica
    val retornoAlcistaPct: Double,    // percentil 75 histórico
    val valorBajista: Double,
    val valorNeutral: Double,
    val valorAlcista: Double,
    val peorVentanaPct: Double,
    val mejorVentanaPct: Double,
    val maxCaidaPct: Double,          // peor caída dentro de una ventana
    val fuente: String,
    val aviso: String
)

private fun percentil(ordenados: List<Double>, p: Double): Double {
    if (ordenados.isEmpty()) return 0.0
    val idx = (p * (ordenados.size - 1)).toInt().coerceIn(0, ordenados.lastIndex)
    return ordenados[idx]
}

/**
 * Simula mantener el activo (exposición según riesgo, resto en
 * efectivo sin rendimiento) en todas las ventanas históricas reales
 * del horizonte pedido. No proyecta: resume lo que pasó.
 */
fun simularHistorico(
    simbolo: String,
    cierres: List<Double>,
    capital: Double,
    riesgo: RiesgoSimulador,
    horizonteMeses: Int,
    fuente: String
): ResultadoSimulacion? {
    if (cierres.size < 40 || capital <= 0) return null
    val diasPedidos = horizonteMeses.coerceIn(1, 24) * 21
    val dias = min(diasPedidos, cierres.size - 6) // al menos 5 ventanas reales
    if (dias < 10) return null
    val retornos = mutableListOf<Double>()
    var peorCaida = 0.0
    for (inicio in 0..cierres.size - 1 - dias) {
        val ini = cierres[inicio]
        val fin = cierres[inicio + dias]
        if (ini <= 0) continue
        retornos += (fin / ini - 1.0) * 100.0 * riesgo.exposicion
        var pico = ini
        for (j in inicio..inicio + dias) {
            pico = max(pico, cierres[j])
            if (pico > 0) peorCaida = min(peorCaida, (cierres[j] / pico - 1.0) * 100.0)
        }
    }
    if (retornos.size < 5) return null
    val ordenados = retornos.sorted()
    val p25 = percentil(ordenados, 0.25)
    val p50 = percentil(ordenados, 0.50)
    val p75 = percentil(ordenados, 0.75)
    fun valor(retornoPct: Double) = capital * (1.0 + retornoPct / 100.0)
    val aviso = buildString {
        append("Ventanas históricas reales de $dias días (${retornos.size} ventanas, ")
        append("exposición ${(riesgo.exposicion * 100).toInt()} %, resto en efectivo). ")
        if (dias < diasPedidos) append(
            "La serie cargada no alcanza $horizonteMeses meses: se usó el máximo real disponible. "
        )
        append("El pasado no garantiza el futuro; sin comisiones, impuestos ni deslizamiento.")
    }
    return ResultadoSimulacion(
        simbolo, capital, riesgo, horizonteMeses, dias, retornos.size,
        p25, p50, p75, valor(p25), valor(p50), valor(p75),
        ordenados.first(), ordenados.last(),
        peorCaida * riesgo.exposicion, fuente, aviso
    )
}

// ---------- Informes e investigación (texto exportable) ----------

fun generarInformeTexto(
    tipo: String,
    ahoraMs: Long,
    puntuaciones: List<PuntuacionActivo>,
    miedoCodicia: MiedoCodicia?,
    expedientes: List<Expediente>,
    anomalias: List<Anomalia>,
    eventosProximos: List<EventoMacro>
): String {
    val sb = StringBuilder()
    sb.appendLine("# Crypto Alert AI — Informe $tipo")
    sb.appendLine("Generado: ${horaMexico8(ahoraMs)} · Datos reales de las fuentes de la app; sin datos inventados.")
    sb.appendLine()
    if (miedoCodicia != null) {
        sb.appendLine("## Miedo y codicia")
        sb.appendLine("- ${miedoCodicia.valor}/100 (${miedoCodicia.clasificacion}), dato de ${horaMexico8(miedoCodicia.datoEn)} (alternative.me).")
        sb.appendLine()
    }
    sb.appendLine("## Oportunidades (puntuación estimada con desglose en la app)")
    puntuaciones.sortedByDescending { it.oportunidad }.take(5).forEach {
        sb.appendLine("- ${it.def.simbolo}: oportunidad ${it.oportunidad}/100, riesgo ${it.riesgo}/100, " +
            "${fmt8(it.quote.precio, it.def.decimales)} ${it.def.unidad} (${formatoVariacion(it.quote.variacion24h)} 24 h, ${it.quote.fuente}).")
    }
    sb.appendLine()
    sb.appendLine("## Riesgos")
    puntuaciones.sortedByDescending { it.riesgo }.take(5).forEach {
        sb.appendLine("- ${it.def.simbolo}: riesgo ${it.riesgo}/100, oportunidad ${it.oportunidad}/100, " +
            "${fmt8(it.quote.precio, it.def.decimales)} ${it.def.unidad} (${formatoVariacion(it.quote.variacion24h)} 24 h, ${it.quote.fuente}).")
    }
    sb.appendLine()
    if (anomalias.isNotEmpty()) {
        sb.appendLine("## Anomalías recientes")
        anomalias.take(5).forEach {
            sb.appendLine("- ${it.simbolo}: ${it.explicacion}")
        }
        sb.appendLine()
    }
    if (expedientes.isNotEmpty()) {
        sb.appendLine("## Expedientes de noticias (contraste, no certificación de verdad)")
        expedientes.take(8).forEach { e ->
            sb.appendLine("- [${e.estado.etiqueta}] ${e.titulo} — fuentes: ${e.fuentes.joinToString(", ")}")
            e.items.firstOrNull()?.let { sb.appendLine("  ${it.enlace}") }
        }
        sb.appendLine()
    }
    if (eventosProximos.isNotEmpty()) {
        sb.appendLine("## Calendario macro próximo")
        eventosProximos.take(5).forEach {
            sb.appendLine("- ${it.organismo}: ${it.titulo} — ${horaMexico8(it.instanteEn)} (${it.fuente}) ${it.enlace}")
        }
        sb.appendLine()
    }
    sb.appendLine("## Límites")
    sb.appendLine("- Puntuaciones y escenarios son estimaciones por reglas visibles, no señales de compra/venta ni certezas.")
    sb.appendLine("- Correlación no es causalidad. Verifica siempre en la fuente enlazada.")
    return sb.toString()
}

fun generarInvestigacionTexto(
    def: AssetDef,
    conjunto: ConjuntoEscenarios?,
    puntuacion: PuntuacionActivo?,
    cierres: List<Double>,
    fuenteSerie: String,
    expedientes: List<Expediente>,
    correlacionesTexto: List<String>,
    ahoraMs: Long
): String {
    val sb = StringBuilder()
    sb.appendLine("# Investigación profunda — ${def.simbolo} (${def.nombre})")
    sb.appendLine("Generada: ${horaMexico8(ahoraMs)} · Serie: $fuenteSerie (${cierres.size} cierres diarios reales).")
    sb.appendLine()
    if (puntuacion != null) {
        sb.appendLine("## Precio y puntuación")
        sb.appendLine("- ${fmt8(puntuacion.quote.precio, def.decimales)} ${def.unidad} " +
            "(${formatoVariacion(puntuacion.quote.variacion24h)} 24 h, ${puntuacion.quote.fuente}, ${horaMexico8(puntuacion.quote.datoEn)}).")
        sb.appendLine("- Oportunidad ${puntuacion.oportunidad}/100 · Riesgo ${puntuacion.riesgo}/100 · ${puntuacion.cobertura}.")
        sb.appendLine("- Desglose oportunidad: ${puntuacion.desgloseOportunidad.joinToString("; ")}")
        sb.appendLine("- Desglose riesgo: ${puntuacion.desgloseRiesgo.joinToString("; ")}")
        sb.appendLine()
    }
    val rsiV = rsi(cierres)
    val ema20 = ema(cierres, 20)
    val ema50 = ema(cierres, 50)
    val vol = volatilidadPct(cierres, 30)
    val sr = soporteResistencia(cierres, 60)
    sb.appendLine("## Indicadores locales (fórmula visible en la app)")
    sb.appendLine("- RSI 14: ${rsiV?.let { fmt8(it, 1) } ?: "sin serie suficiente"}")
    sb.appendLine("- EMA 20: ${ema20?.let { fmt8(it, def.decimales) } ?: "—"} · EMA 50: ${ema50?.let { fmt8(it, def.decimales) } ?: "—"}")
    sb.appendLine("- Volatilidad diaria 30 días: ${vol?.let { fmt8(it, 2) + " %" } ?: "—"}")
    sb.appendLine("- Soporte/resistencia 60 días: ${sr?.let { fmt8(it.first, def.decimales) + " / " + fmt8(it.second, def.decimales) } ?: "—"}")
    sb.appendLine()
    if (conjunto != null) {
        sb.appendLine("## Escenarios (probabilidad estimada, suma 100)")
        conjunto.escenarios.forEach { e ->
            sb.appendLine("- ${e.nombre} ${e.probabilidadPct} %: ${e.descripcion}. ${e.rangoTexto}.")
            sb.appendLine("  Evidencias: ${e.evidencias.joinToString("; ")}")
            sb.appendLine("  Invalidación: ${e.invalidacion}")
        }
        sb.appendLine("- Confianza estimada: ${conjunto.confianza}/100.")
        conjunto.riesgos.forEach { sb.appendLine("- Riesgo: $it") }
        sb.appendLine()
    } else {
        sb.appendLine("## Escenarios")
        sb.appendLine("- Sin serie diaria suficiente cargada: no se inventa una probabilidad. Abre Intermercado para descargar series reales.")
        sb.appendLine()
    }
    if (correlacionesTexto.isNotEmpty()) {
        sb.appendLine("## Correlaciones 30 días (no implican causalidad)")
        correlacionesTexto.forEach { sb.appendLine("- $it") }
        sb.appendLine()
    }
    if (expedientes.isNotEmpty()) {
        sb.appendLine("## Expedientes enlazados")
        expedientes.take(8).forEach { e ->
            sb.appendLine("- [${e.estado.etiqueta}] ${e.titulo} — ${e.fuentes.joinToString(", ")}")
            e.items.forEach { sb.appendLine("  ${it.fuente}: ${it.enlace}") }
        }
        sb.appendLine()
    } else {
        sb.appendLine("## Expedientes enlazados")
        sb.appendLine("- Ningún expediente reciente menciona este activo en las fuentes cargadas.")
        sb.appendLine()
    }
    sb.appendLine("## Límites")
    sb.appendLine("- Estimaciones por reglas visibles; no es asesoría financiera ni señal de compra/venta.")
    return sb.toString()
}

/** Estado medido de un escenario guardado en memoria histórica. */
fun estadoEscenarioGuardado(
    sesgo: String,
    precioEntonces: Double,
    precioAhora: Double?,
    creadoEn: Long,
    ahoraMs: Long
): String {
    if (precioAhora == null || precioEntonces <= 0) return "SIN DATO"
    if (ahoraMs - creadoEn < 24 * 3600_000L) return "EN CURSO"
    val cambio = (precioAhora / precioEntonces - 1.0) * 100.0
    return when (sesgo.uppercase()) {
        "ALCISTA" -> if (cambio > 0.5) "ACIERTO" else if (cambio < -0.5) "NO SE CUMPLIÓ" else "EN CURSO"
        "BAJISTA" -> if (cambio < -0.5) "ACIERTO" else if (cambio > 0.5) "NO SE CUMPLIÓ" else "EN CURSO"
        else -> if (abs(cambio) <= 2.0) "ACIERTO" else "NO SE CUMPLIÓ"
    }
}
