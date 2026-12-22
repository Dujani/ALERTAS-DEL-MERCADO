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
import kotlin.math.abs

// ---------- Fase 9: evaluación y aprendizaje medido ----------
// Se evalúa SOLO contra precios reales posteriores ya guardados
// (seguimientos de alertas, cotización actual frente a escenarios e
// historial IA). Sin precio posterior no hay resultado: SIN_RESULTADO,
// nunca un acierto fingido. La precisión lleva siempre su denominador
// (aciertos/(aciertos+fallos)) y la calibración su n real por tramo.
// No es una señal de compra/venta ni promete rendimiento futuro.

enum class ResultadoCaso { ACIERTO, FALLO, SIN_RESULTADO }

data class CasoEvaluado(
    val origen: String,        // ALERTA / ESCENARIO / IA
    val assetId: String,
    val simbolo: String,
    val tipo: String,          // etiqueta visible del tipo
    val sesgo: String,         // ALCISTA / BAJISTA / NEUTRAL
    val confianza: Int,        // 0..100 declarada al generarse
    val precioInicial: Double,
    val precioPosterior: Double?,
    val variacionPct: Double?, // real, desde el precio inicial
    val resultado: ResultadoCaso,
    val creadoEn: Long,
    val evaluadoEn: Long?,
    val horizonte: String,
    val fuente: String
)

data class ResumenEvaluacion(
    val aciertos: Int, val fallos: Int, val sinResultado: Int
) {
    val cerrados: Int get() = aciertos + fallos
    val total: Int get() = cerrados + sinResultado
    /** Precisión 0..100 o null sin casos cerrados (denominador 0). */
    val precisionPct: Double?
        get() = if (cerrados == 0) null else aciertos * 100.0 / cerrados
}

fun resumirCasos(casos: List<CasoEvaluado>): ResumenEvaluacion = ResumenEvaluacion(
    aciertos = casos.count { it.resultado == ResultadoCaso.ACIERTO },
    fallos = casos.count { it.resultado == ResultadoCaso.FALLO },
    sinResultado = casos.count { it.resultado == ResultadoCaso.SIN_RESULTADO }
)

/** Casos creados dentro de los últimos [dias] días. */
fun casosEnPeriodo(
    casos: List<CasoEvaluado>, dias: Int, ahoraMs: Long
): List<CasoEvaluado> {
    val desde = ahoraMs - dias * 86_400_000L
    return casos.filter { it.creadoEn >= desde }
}

data class PrecisionTipo(
    val tipo: String, val resumen: ResumenEvaluacion
)

fun precisionPorTipo(casos: List<CasoEvaluado>): List<PrecisionTipo> =
    casos.groupBy { it.tipo }
        .map { (tipo, lista) -> PrecisionTipo(tipo, resumirCasos(lista)) }
        .sortedByDescending { it.resumen.total }

/**
 * Precisión acumulada en el tiempo (solo casos cerrados, en orden de
 * evaluación). Cada punto lleva su denominador implícito por posición.
 */
fun precisionEnElTiempo(casos: List<CasoEvaluado>): List<Double> {
    val cerrados = casos
        .filter { it.resultado != ResultadoCaso.SIN_RESULTADO }
        .sortedBy { it.evaluadoEn ?: it.creadoEn }
    var aciertos = 0
    return cerrados.mapIndexed { i, c ->
        if (c.resultado == ResultadoCaso.ACIERTO) aciertos++
        aciertos * 100.0 / (i + 1)
    }
}

private fun resultadoPorSesgo(sesgo: String, variacionPct: Double): ResultadoCaso =
    when (sesgo.uppercase()) {
        "ALCISTA" ->
            if (variacionPct > 0) ResultadoCaso.ACIERTO else ResultadoCaso.FALLO
        "BAJISTA" ->
            if (variacionPct < 0) ResultadoCaso.ACIERTO else ResultadoCaso.FALLO
        // NEUTRAL: acierto si el movimiento posterior fue pequeño (<1 %).
        else ->
            if (abs(variacionPct) < 1.0) ResultadoCaso.ACIERTO
            else ResultadoCaso.FALLO
    }

/**
 * Casos desde alertas reales y su seguimiento posterior guardado.
 * Sesgo declarado: dirección del movimiento 24 h al dispararse; se
 * evalúa con el seguimiento comprobado más largo (hasta +24 h).
 * Sin seguimiento comprobado: SIN_RESULTADO.
 */
fun casosDesdeAlertas(
    alertas: List<AlertaEntity>,
    seguimientos: List<SeguimientoEntity>,
    simboloDe: (String) -> String
): List<CasoEvaluado> = alertas.map { a ->
    val seg = seguimientos
        .filter { it.alertaId == a.id && it.variacionDesdeAlerta != null }
        .maxByOrNull { it.minutosObjetivo }
    val sesgo = when {
        a.variacion24h > 0 -> "ALCISTA"
        a.variacion24h < 0 -> "BAJISTA"
        else -> "NEUTRAL"
    }
    val tipo = when {
        a.descripcion.contains("volumen", ignoreCase = true) -> "Volumen"
        a.descripcion.contains("noticia", ignoreCase = true) -> "Noticias"
        a.descripcion.contains("correlac", ignoreCase = true) -> "Intermercado"
        else -> "Precio"
    }
    CasoEvaluado(
        origen = "ALERTA", assetId = a.assetId, simbolo = simboloDe(a.assetId),
        tipo = tipo, sesgo = sesgo, confianza = a.puntuacion,
        precioInicial = a.precio, precioPosterior = seg?.precio,
        variacionPct = seg?.variacionDesdeAlerta,
        resultado = seg?.variacionDesdeAlerta
            ?.let { resultadoPorSesgo(sesgo, it) }
            ?: ResultadoCaso.SIN_RESULTADO,
        creadoEn = a.disparadaEn, evaluadoEn = seg?.comprobadaEn,
        horizonte = seg?.let { "+${it.minutosObjetivo} min" } ?: "sin seguimiento",
        fuente = a.fuente
    )
}

/**
 * Casos desde escenarios de la memoria fase 8: se evalúan solo si ya
 * pasaron 24 h y hay cotización real actual del activo.
 */
fun casosDesdeEscenarios(
    memoria: List<MemoriaFase8Entity>,
    quotes: Map<String, Quote>,
    ahoraMs: Long
): List<CasoEvaluado> = memoria
    .filter { it.tipo == "ESCENARIO" && it.sesgo.isNotBlank() && it.precio > 0 }
    .map { m ->
        val q = quotes[m.assetId]
        val vencido = ahoraMs - m.creadoEn >= 86_400_000L
        val variacion = if (vencido && q != null)
            (q.precio - m.precio) / m.precio * 100.0 else null
        CasoEvaluado(
            origen = "ESCENARIO", assetId = m.assetId, simbolo = m.simbolo,
            tipo = "Escenarios", sesgo = m.sesgo, confianza = m.probabilidad,
            precioInicial = m.precio,
            precioPosterior = if (variacion != null) q?.precio else null,
            variacionPct = variacion,
            resultado = variacion?.let { resultadoPorSesgo(m.sesgo, it) }
                ?: ResultadoCaso.SIN_RESULTADO,
            creadoEn = m.creadoEn,
            evaluadoEn = if (variacion != null) q?.actualizadoEn else null,
            horizonte = "24 h",
            fuente = q?.fuente ?: "sin cotización actual"
        )
    }

/** Casos desde el historial IA, misma regla de 24 h y precio real. */
fun casosDesdeIA(
    historial: List<AnalisisIA>,
    quotes: Map<String, Quote>,
    ahoraMs: Long
): List<CasoEvaluado> = historial
    .filter { it.precio > 0 && it.sesgo.isNotBlank() }
    .map { a ->
        val q = quotes[a.assetId]
        val vencido = ahoraMs - a.generadoEn >= 86_400_000L
        val variacion = if (vencido && q != null)
            (q.precio - a.precio) / a.precio * 100.0 else null
        CasoEvaluado(
            origen = "IA", assetId = a.assetId, simbolo = a.simbolo,
            tipo = "Análisis IA", sesgo = a.sesgo, confianza = a.confianza,
            precioInicial = a.precio,
            precioPosterior = if (variacion != null) q?.precio else null,
            variacionPct = variacion,
            resultado = variacion?.let { resultadoPorSesgo(a.sesgo, it) }
                ?: ResultadoCaso.SIN_RESULTADO,
            creadoEn = a.generadoEn,
            evaluadoEn = if (variacion != null) q?.actualizadoEn else null,
            horizonte = "24 h",
            fuente = q?.fuente ?: "sin cotización actual"
        )
    }

// ---------- Calibración de confianza ----------

data class TramoCalibracion(
    val desde: Int, val hasta: Int,
    val n: Int,                    // casos cerrados reales en el tramo
    val predichoMedioPct: Double?, // confianza media declarada
    val realPct: Double?           // % de aciertos real en el tramo
) {
    val errorPct: Double?
        get() = if (predichoMedioPct == null || realPct == null) null
        else abs(predichoMedioPct - realPct)
}

val TRAMOS_CONFIANZA = listOf(0 to 50, 50 to 60, 60 to 70, 70 to 80, 80 to 90, 90 to 101)

fun calibracionPorTramos(casos: List<CasoEvaluado>): List<TramoCalibracion> {
    val cerrados = casos.filter { it.resultado != ResultadoCaso.SIN_RESULTADO }
    return TRAMOS_CONFIANZA.map { (desde, hasta) ->
        val enTramo = cerrados.filter { it.confianza in desde until hasta }
        TramoCalibracion(
            desde = desde, hasta = minOf(hasta, 100), n = enTramo.size,
            predichoMedioPct = enTramo.takeIf { it.isNotEmpty() }
                ?.map { it.confianza.toDouble() }?.average(),
            realPct = enTramo.takeIf { it.isNotEmpty() }
                ?.let { it.count { c -> c.resultado == ResultadoCaso.ACIERTO } * 100.0 / it.size }
        )
    }
}

/** Error de calibración esperado (ECE), ponderado por n; null sin casos. */
fun errorCalibracion(tramos: List<TramoCalibracion>): Double? {
    val total = tramos.sumOf { it.n }
    if (total == 0) return null
    return tramos.sumOf { (it.errorPct ?: 0.0) * it.n } / total
}

fun etiquetaFiabilidad(errorPct: Double?, n: Int): String = when {
    errorPct == null || n == 0 -> "SIN DATOS"
    n < 10 -> "MUESTRA PEQUEÑA"
    errorPct <= 5 -> "EXCELENTE"
    errorPct <= 10 -> "BUENA"
    errorPct <= 20 -> "REGULAR"
    else -> "A REVISAR"
}

// ---------- Aprendizaje medido: ajustes declarados y reversibles ----------

data class PropuestaAjuste(
    val clave: String,
    val titulo: String,
    val detalle: String,
    val deltaConfianza: Int,   // ajuste a la confianza mostrada
    val n: Int                 // muestra real que lo respalda
)

/**
 * Propuestas SOLO con muestra real suficiente (n >= 10 por tramo) y
 * error de calibración claro (>= 10 puntos). Nada se aplica solo:
 * Dujani aplica, descarta o revierte cada ajuste y queda registrado.
 */
fun propuestasAprendizaje(tramos: List<TramoCalibracion>): List<PropuestaAjuste> =
    tramos.filter { it.n >= 10 && (it.errorPct ?: 0.0) >= 10.0 }
        .map { t ->
            val sobreconfianza = (t.predichoMedioPct ?: 0.0) > (t.realPct ?: 0.0)
            val delta = ((t.realPct ?: 0.0) - (t.predichoMedioPct ?: 0.0))
                .toInt().coerceIn(-25, 25)
            PropuestaAjuste(
                clave = "tramo-${t.desde}-${t.hasta}",
                titulo = if (sobreconfianza)
                    "Reducir confianza ${t.desde}–${t.hasta} % en ${abs(delta)} puntos"
                else
                    "Subir confianza ${t.desde}–${t.hasta} % en $delta puntos",
                detalle = "Predicho medio ${"%.0f".format(t.predichoMedioPct ?: 0.0)} % " +
                    "frente a ${"%.0f".format(t.realPct ?: 0.0)} % real " +
                    "con n=${t.n} casos cerrados.",
                deltaConfianza = delta, n = t.n
            )
        }

/**
 * Mejora medida de un ajuste aplicado: precisión de casos cerrados
 * creados antes frente a después de aplicarlo. Null si falta muestra
 * (n < 5 en algún lado): no se finge una mejora.
 */
fun mejoraMedidaAjuste(
    casos: List<CasoEvaluado>, aplicadoEn: Long
): Double? {
    val antes = resumirCasos(casos.filter { it.creadoEn < aplicadoEn })
    val despues = resumirCasos(casos.filter { it.creadoEn >= aplicadoEn })
    if (antes.cerrados < 5 || despues.cerrados < 5) return null
    val pAntes = antes.precisionPct ?: return null
    val pDespues = despues.precisionPct ?: return null
    return pDespues - pAntes
}

/** Confianza mostrada con los ajustes aplicados de su tramo. */
fun confianzaAjustada(confianza: Int, ajustesAplicados: List<AjusteAprendizajeEntity>): Int {
    val delta = ajustesAplicados
        .filter { it.estado == "APLICADO" }
        .filter { a ->
            val partes = a.clave.removePrefix("tramo-").split("-")
            val desde = partes.getOrNull(0)?.toIntOrNull() ?: return@filter false
            val hasta = partes.getOrNull(1)?.toIntOrNull() ?: return@filter false
            confianza in desde until if (hasta >= 100) 101 else hasta
        }
        .sumOf { it.deltaConfianza }
    return (confianza + delta).coerceIn(0, 100)
}
