package com.dujani.cryptoalert.diseno

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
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
/**
 * Fase 32: densidad de Noticias y Evaluación.
 *
 * Diagnóstico (capturas CI fase 31 frente a fase03-noticias y
 * fase09-evaluacion): el orden ya era el de la referencia, pero la
 * densidad no. En Noticias la referencia muestra ~4 tarjetas de
 * acontecimiento en pantalla (buscador y filtros compactos, los 5
 * estados en una fila, tarjeta con gráfico y caja de fuentes lado a
 * lado); la captura mostraba 1,3 (subtítulo en 2 líneas, buscador y
 * chips altos, estados cortados, línea de conteo y tarjeta alta con
 * chips grandes y reacción en fila propia). En Evaluación la
 * referencia muestra precisión, evaluadas/periodo, barras 7/30/90,
 * curva, por tipo y banner en una pantalla; la captura cortaba en
 * las barras (tarjeta de precisión alta con trío y puntos
 * duplicados, pestañas entre precisión y periodos, barras con
 * segmentada duplicada).
 *
 * Corrección solo de densidad: primitivas compactas, gráfico y
 * fuentes lado a lado, hexágono de precisión como la referencia y
 * duplicados retirados. Datos reales y funciones intactos: las
 * pestañas de Evaluación siguen al final de la pantalla y el conteo
 * de Noticias pasa bajo las tarjetas.
 */
val DENSIDAD_FASE32 = mapOf(
    "NOTICIAS" to listOf(
        "titulo", "buscador-compacto", "filtros-compactos",
        "estados-una-fila", "tarjeta-grafico-fuentes", "conteo",
        "declaraciones", "alertas"
    ),
    "EVALUACION" to listOf(
        "titulo", "precision-hexagono", "evaluadas-periodo",
        "barras-7-30-90", "tiempo", "tipo", "banner", "pestanas"
    )
)

/** Etiqueta corta de estado para que los 5 quepan en una fila. */
fun etiquetaEstadoCorta32(estado: EstadoVerificacion): String =
    when (estado) {
        EstadoVerificacion.CONFIRMADA -> "Confirmada"
        EstadoVerificacion.PARCIAL -> "Parcialmente confirmada"
        EstadoVerificacion.EN_DESARROLLO -> "En desarrollo"
        EstadoVerificacion.NO_VERIFICADA -> "No verificada"
        EstadoVerificacion.DESMENTIDA -> "Desmentida"
    }

/** Peso relativo de cada chip de estado en la fila única. */
fun pesoEstado32(estado: EstadoVerificacion): Float =
    when (estado) {
        EstadoVerificacion.PARCIAL -> 1.75f
        EstadoVerificacion.EN_DESARROLLO,
        EstadoVerificacion.NO_VERIFICADA -> 1.15f
        else -> 1f
    }
