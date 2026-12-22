package com.dujani.cryptoalert.alertas

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.analisis.*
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
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

// ---------- Reglas de alerta (fase 2) ----------

enum class TipoRegla(val etiqueta: String, val unidad: String) {
    PRECIO("Precio", ""),
    VAR_1H("Variación 1 h", "%"),
    VAR_24H("Variación 24 h", "%"),
    VOLUMEN("Volumen inusual", "× media")
}

enum class Direccion(val etiqueta: String) {
    ENCIMA("Por encima de"),
    DEBAJO("Por debajo de")
}

data class Regla(
    val id: Long = 0,
    val assetId: String,
    val tipo: TipoRegla,
    val direccion: Direccion,
    val umbral: Double,
    val activa: Boolean = true,
    val enfriamientoMin: Int = 60,
    val creadaEn: Long = 0L,
    val ultimaDisparadaEn: Long? = null
) {
    fun descripcion(def: AssetDef): String {
        val valor = when (tipo) {
            TipoRegla.PRECIO -> formatoPrecio(umbral, def.decimales) + " " + def.unidad
            TipoRegla.VAR_1H, TipoRegla.VAR_24H ->
                String.format(Locale.US, "%+.2f %%", umbral)
            TipoRegla.VOLUMEN -> String.format(Locale.US, "%.2f× su media", umbral)
        }
        return "${def.simbolo}: ${tipo.etiqueta.lowercase(Locale.ROOT)} " +
            "${direccion.etiqueta.lowercase(Locale.ROOT)} $valor"
    }
}

data class ResultadoRegla(
    val dispara: Boolean,
    val valorObservado: Double?,
    val motivo: String
)

/**
 * Evalúa una regla contra una cotización recién obtenida en esta misma
 * evaluación. Sin cotización fresca no dispara: nunca se usan datos viejos
 * como si fueran actuales.
 */
fun evaluarRegla(regla: Regla, quote: Quote?, ahoraMs: Long): ResultadoRegla {
    if (!regla.activa) return ResultadoRegla(false, null, "Regla desactivada")
    if (quote == null) {
        return ResultadoRegla(false, null, "Sin dato fresco de la fuente en esta evaluación")
    }
    val observado: Double? = when (regla.tipo) {
        TipoRegla.PRECIO -> quote.precio
        TipoRegla.VAR_1H -> quote.variacion1h
        TipoRegla.VAR_24H -> quote.variacion24h
        TipoRegla.VOLUMEN -> quote.volumenRatio
    }
    if (observado == null) {
        return ResultadoRegla(
            false, null,
            "La fuente no da ${regla.tipo.etiqueta.lowercase(Locale.ROOT)} verificable para este activo ahora"
        )
    }
    val cumple = when (regla.direccion) {
        Direccion.ENCIMA -> observado >= regla.umbral
        Direccion.DEBAJO -> observado <= regla.umbral
    }
    if (!cumple) return ResultadoRegla(false, observado, "No alcanza el umbral")
    val ultima = regla.ultimaDisparadaEn
    if (ultima != null && ahoraMs - ultima < regla.enfriamientoMin * 60_000L) {
        val faltan = ((regla.enfriamientoMin * 60_000L - (ahoraMs - ultima)) / 60_000L) + 1
        return ResultadoRegla(false, observado, "En enfriamiento: faltan ~$faltan min para poder repetir")
    }
    return ResultadoRegla(true, observado, "Umbral alcanzado")
}

// ---------- Puntuación explicable 0–100 ----------

enum class NivelAlerta(val etiqueta: String, val minimo: Int) {
    INFORMATIVO("Informativo", 0),
    BAJO("Bajo", 25),
    MODERADO("Moderado", 45),
    ALTO("Alto", 65),
    CRITICO("Crítico", 85);

    companion object {
        fun de(puntuacion: Int): NivelAlerta = entries.last { puntuacion >= it.minimo }
    }
}

data class Desglose(
    val magnitud: Double,   // 0..40
    val volumen: Double,    // 0..25
    val amplitud: Double,   // 0..20
    val frescura: Double,   // 0..15
    val notas: List<String>
) {
    val total: Int
        get() = (magnitud + volumen + amplitud + frescura).roundToInt().coerceIn(0, 100)

    fun codificar(): String =
        listOf(magnitud, volumen, amplitud, frescura)
            .joinToString(";") { String.format(Locale.US, "%.1f", it) } +
            "|" + notas.joinToString("·")

    companion object {
        fun decodificar(s: String): Desglose {
            val partes = s.split("|", limit = 2)
            val nums = partes[0].split(";").mapNotNull { it.toDoubleOrNull() }
            val notas = if (partes.size > 1 && partes[1].isNotEmpty()) {
                partes[1].split("·")
            } else emptyList()
            return Desglose(
                nums.getOrElse(0) { 0.0 }, nums.getOrElse(1) { 0.0 },
                nums.getOrElse(2) { 0.0 }, nums.getOrElse(3) { 0.0 }, notas
            )
        }
    }
}

/**
 * Puntuación transparente con componentes reales. No es una señal de
 * compra o venta: resume magnitud, volumen, amplitud y frescura del dato.
 */
fun puntuarAlerta(
    regla: Regla,
    quote: Quote,
    valorObservado: Double,
    cotizaciones: Map<String, Quote>,
    ahoraMs: Long
): Desglose {
    val notas = ArrayList<String>()

    val magnitud = when (regla.tipo) {
        TipoRegla.PRECIO -> {
            val distancia = if (regla.umbral != 0.0) {
                abs(valorObservado - regla.umbral) / abs(regla.umbral) * 100.0
            } else 0.0
            notas += "Precio ${formatoVariacion(quote.variacion24h)} en 24 h; " +
                "distancia al umbral ${String.format(Locale.US, "%.2f", distancia)} %"
            (abs(quote.variacion24h) * 4.0 + distancia * 2.0).coerceIn(0.0, 40.0)
        }
        TipoRegla.VAR_1H -> {
            notas += "Variación 1 h ${formatoVariacion(valorObservado)}"
            (abs(valorObservado) * 10.0).coerceIn(0.0, 40.0)
        }
        TipoRegla.VAR_24H -> {
            notas += "Variación 24 h ${formatoVariacion(valorObservado)}"
            (abs(valorObservado) * 4.0).coerceIn(0.0, 40.0)
        }
        TipoRegla.VOLUMEN -> {
            notas += "Volumen ${String.format(Locale.US, "%.2f", valorObservado)}× su media"
            ((valorObservado - 1.0) * 20.0).coerceIn(0.0, 40.0)
        }
    }

    val ratio = quote.volumenRatio
    val volumen = if (ratio == null) {
        notas += "Sin volumen verificable en la fuente: componente 0"
        0.0
    } else {
        notas += "Volumen frente a su media: ${String.format(Locale.US, "%.2f", ratio)}×"
        ((ratio - 1.0) * 12.5).coerceIn(0.0, 25.0)
    }

    val def = ACTIVOS.firstOrNull { it.id == regla.assetId }
    val relacionados = cotizaciones.values.filter { it.assetId != regla.assetId }
        .filter { q ->
            val d = ACTIVOS.firstOrNull { it.id == q.assetId }
            def == null || d?.categoria == def.categoria
        }
        .ifEmpty { cotizaciones.values.filter { it.assetId != regla.assetId } }
    val amplitud = if (relacionados.isEmpty()) {
        notas += "Sin activos relacionados con dato: amplitud 0"
        0.0
    } else {
        val signo = if (quote.variacion24h >= 0) 1 else -1
        val mismaDireccion = relacionados.count {
            (if (it.variacion24h >= 0) 1 else -1) == signo
        }
        notas += "$mismaDireccion de ${relacionados.size} activos relacionados " +
            "se mueven en la misma dirección 24 h"
        mismaDireccion.toDouble() / relacionados.size * 20.0
    }

    val edadMin = ((ahoraMs - quote.datoEn) / 60_000L).coerceAtLeast(0)
    val frescura = when {
        edadMin <= 5 -> 15.0
        edadMin <= 30 -> 12.0
        edadMin <= 120 -> 8.0
        edadMin <= 1440 -> 4.0
        else -> 0.0
    }
    notas += "Dato de la fuente de hace $edadMin min (${quote.fuente})"

    return Desglose(magnitud, volumen, amplitud, frescura, notas)
}

        "no es una señal de compra o venta ni una predicción."

// ---------- Seguimiento de reacción ----------

val OBJETIVOS_SEGUIMIENTO_MIN: List<Int> = listOf(5, 15, 30, 60, 240, 1440)

fun etiquetaObjetivo(minutos: Int): String = when {
    minutos < 60 -> "+$minutos min"
    minutos < 1440 -> "+${minutos / 60} h"
    else -> "+24 h"
}

data class Seguimiento(
    val id: Long = 0,
    val alertaId: Long,
    val minutosObjetivo: Int,
    val programadaPara: Long,
    val comprobadaEn: Long? = null,
    val precio: Double? = null,
    val variacionDesdeAlerta: Double? = null,
    val estado: String = "PENDIENTE" // PENDIENTE | REGISTRADA | REGISTRADA_TARDE | SIN_DATO
)

fun crearSeguimientos(alertaId: Long, disparadaEn: Long): List<Seguimiento> =
    OBJETIVOS_SEGUIMIENTO_MIN.map { min ->
        Seguimiento(
            alertaId = alertaId,
            minutosObjetivo = min,
            programadaPara = disparadaEn + min * 60_000L
        )
    }

/**
 * Registra una comprobación con la hora real en que se hizo. Si no hay
 * precio real, queda SIN_DATO: nunca se finge el valor de la hora exacta.
 */
fun registrarSeguimiento(
    seguimiento: Seguimiento,
    precioAlerta: Double,
    precioActual: Double?,
    ahoraMs: Long
): Seguimiento {
    if (precioActual == null) {
        return seguimiento.copy(
            comprobadaEn = ahoraMs, precio = null,
            variacionDesdeAlerta = null, estado = "SIN_DATO"
        )
    }
    val graciaMs = if (seguimiento.minutosObjetivo <= 60) 10 * 60_000L else 60 * 60_000L
    val tarde = ahoraMs > seguimiento.programadaPara + graciaMs
    val variacion = if (precioAlerta != 0.0) {
        (precioActual - precioAlerta) / abs(precioAlerta) * 100.0
    } else null
    return seguimiento.copy(
        comprobadaEn = ahoraMs, precio = precioActual,
        variacionDesdeAlerta = variacion,
        estado = if (tarde) "REGISTRADA_TARDE" else "REGISTRADA"
    )
}

/** Clave de agrupación de notificaciones relacionadas de una misma evaluación. */
fun claveGrupoNotificacion(assetId: String, ahoraMs: Long): String =
    "cryptoalert-$assetId-${ahoraMs / 900_000L}"

/** Fase 23: huella de una alerta disparada. Tres tarjetas idénticas
 * S&P 500 en la captura de Dujani eran la misma alerta repetida
 * (misma regla/activo/descripción/precio/dato): se muestra una. */
fun huellaAlerta(a: AlertaEntity): String =
    listOf(a.reglaId.toString(), a.assetId, a.descripcion,
        a.precio.toString(), a.valorObservado.toString(),
        a.datoEn.toString()).joinToString("|")

/** Conserva la más reciente de cada huella, orden intacto. */
fun deduplicarAlertas(alertas: List<AlertaEntity>): List<AlertaEntity> =
    alertas.distinctBy { huellaAlerta(it) }
