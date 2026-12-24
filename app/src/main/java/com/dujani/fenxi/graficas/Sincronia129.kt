// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.graficas

import kotlin.math.abs

/**
 * Fase 129: sincronizacion de los indicadores con las velas.
 *
 * Causa de que solo se moviera la vela: las velas reales se
 * descargaban una sola vez (al cambiar de temporalidad ni
 * siquiera se recargaban, porque el bucle solo corria con la
 * lista vacia), el libro de ordenes se refrescaba cada 20 s y
 * el volumen de la vela activa nunca se actualizaba desde la
 * fuente. Los indicadores se calculaban de esa foto fija, asi
 * que Bollinger, VWAP, Ichimoku, Fibonacci, volumen, RSI y
 * MACD parecian quietos mientras la ultima vela si se movia
 * con el precio cada 3 s.
 *
 * Ahora las velas reales de la temporalidad elegida se
 * vuelven a descargar cada 15 s y se fusionan con la vela
 * activa en vivo sin perder su precio mas reciente; el libro
 * se refresca cada 5 s; y todos los indicadores se recalculan
 * de la misma lista de velas en el mismo dibujo, moviendose
 * juntos con la grafica. Nada se inventa: sin dato real de la
 * fuente no se fabrica vela, volumen ni calor.
 */
object Sincronia129 {
    /** Cada cuanto se vuelven a descargar las velas reales. */
    const val refrescoVelasMs = 15_000L
    /** Cada cuanto se refresca el libro de ordenes real. */
    const val refrescoLibroMs = 5_000L
    /** Cada cuanto entra el precio real en la vela activa. */
    const val refrescoPrecioMs = 3_000L

    /**
     * Fusiona las velas recien descargadas de la fuente con
     * las que ya se estan viendo: por hora de vela manda la
     * fuente (OHLC y volumen reales actualizados), pero la
     * vela activa conserva el cierre en vivo si es mas
     * reciente que el de la descarga, y el maximo/minimo
     * abarcan ambos. Sin velas nuevas se conserva lo visto;
     * sin nada visto se toma la descarga tal cual.
     */
    fun fusionarVelas(actuales: List<Vela>,
                      nuevas: List<Vela>): List<Vela> {
        if (nuevas.isEmpty()) return actuales
        if (actuales.isEmpty()) return nuevas
            .sortedBy { it.tiempoEn }.takeLast(240)
        val porHora = nuevas.associateBy { it.tiempoEn }
            .toMutableMap()
        val ultimaVista = actuales.maxByOrNull { it.tiempoEn }
        if (ultimaVista != null) {
            val deFuente = porHora[ultimaVista.tiempoEn]
            porHora[ultimaVista.tiempoEn] = if (deFuente == null)
                ultimaVista
            else deFuente.copy(
                maximo = maxOf(deFuente.maximo,
                    ultimaVista.maximo),
                minimo = minOf(deFuente.minimo,
                    ultimaVista.minimo),
                cierre = ultimaVista.cierre,
                volumen = maxOf(deFuente.volumen,
                    ultimaVista.volumen))
        }
        return porHora.values.sortedBy { it.tiempoEn }
            .takeLast(240)
    }

    /** Porcentaje de compra del libro real, o null sin libro. */
    fun porcentajeCompraLibro(
        libro: List<Indicadores121.NivelLibro>): Double? {
        val compra = libro.filter { it.compra }
            .sumOf { it.valorUsd }
        val venta = libro.filter { !it.compra }
            .sumOf { it.valorUsd }
        val total = compra + venta
        return if (total <= 0) null else compra / total * 100
    }

    /** Valor corto y legible junto al nombre del indicador. */
    fun formatoValor(v: Double?): String = when {
        v == null -> ""
        abs(v) >= 100_000 -> "%,.0f".format(v)
        abs(v) >= 100 -> "%,.1f".format(v)
        abs(v) >= 1 -> "%.2f".format(v)
        else -> "%.4f".format(v)
    }
}
