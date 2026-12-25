// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.graficas

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln

/**
 * Fase 146: mapa de calor preciso del libro real.
 *
 * El color ya no depende de estar arriba o abajo: cada
 * fila de precio se clasifica por la liquidez real que
 * hay en ese precio. Verde donde domina la compra, rojo
 * donde domina la venta y amarillo neutro donde compra
 * y venta estan equilibradas. Donde no hay liquidez del
 * libro no se pinta nada: el vacio no es neutro y no se
 * inventa calor sin fuente.
 *
 * Precision: la liquidez se agrupa por precio, la
 * intensidad es logaritmica frente a la fila mayor (un
 * muro enorme no apaga el resto), el desequilibrio total
 * se pondera por cercania al precio actual (los niveles
 * lejanos pesan menos que los que el precio puede tocar
 * ya), se detectan muros de liquidez frente al resto de
 * filas y, comparando con la foto anterior del mismo
 * libro, el cambio de cada nivel y la absorcion probable
 * cuando un nivel cercano se consume de golpe. Todo con
 * el libro real de la fuente declarada (Kraken Depth
 * publico sin clave donde el mercado tiene par); sin
 * libro, sin mapa y declarado en rojo, nunca inventado.
 */
object MapaCalor146 {

    enum class Tipo { COMPRA, VENTA, NEUTRO }

    /** Desequilibrio por debajo de esto = neutro amarillo
     *  (compra entre 41 % y 59 % de la fila). */
    const val UMBRAL_NEUTRO = 0.18

    data class Fila(
        val indice: Int,
        val precioCentro: Double,
        val compraUsd: Double,
        val ventaUsd: Double,
        /** -1 venta total .. +1 compra total. */
        val desequilibrio: Double,
        /** 0..1, logaritmica y atenuada por lejania. */
        val intensidad: Double,
        val tipo: Tipo,
        val muro: Boolean,
        /** Cambio del total frente a la foto anterior,
         *  null si no hay foto anterior comparable. */
        val cambioRelativo: Double?,
        /** Nivel cercano consumido de golpe entre fotos:
         *  absorcion probable, declarada probable. */
        val absorcionProbable: Boolean) {
        val totalUsd: Double get() = compraUsd + ventaUsd
    }

    data class Analisis(
        val filas: List<Fila>,
        val precioMedio: Double?,
        val spreadPct: Double?,
        /** Desequilibrio ponderado por cercania -1..+1. */
        val desequilibrioPonderado: Double?,
        val compraPctPonderado: Double?)

    /** Precio medio real del libro: mejor compra y mejor
     *  venta; null si falta un lado o viene cruzado. */
    fun precioMedio(
        libro: List<Indicadores121.NivelLibro>): Double? {
        val mejorCompra = libro.filter { it.compra }
            .maxOfOrNull { it.precio } ?: return null
        val mejorVenta = libro.filter { !it.compra }
            .minOfOrNull { it.precio } ?: return null
        if (mejorVenta < mejorCompra) return null
        return (mejorCompra + mejorVenta) / 2
    }

    /** Peso por cercania al precio: 1 pegado al precio y
     *  cae con la distancia relativa al rango visible. */
    fun pesoCercania(precio: Double, referencia: Double,
                     rangoVisible: Double): Double {
        if (precio <= 0 || referencia <= 0) return 0.0
        val escala = if (rangoVisible > 0) rangoVisible
            else referencia * 0.02
        val distancia = abs(precio - referencia) / escala
        return exp(-3.0 * distancia)
    }

    /** Desequilibrio del libro ponderado por cercania al
     *  precio actual: manda la liquidez que el precio
     *  puede tocar ya, no la lejana. Null sin libro. */
    fun desequilibrioPonderado(
        libro: List<Indicadores121.NivelLibro>,
        precioActual: Double? = null,
        rangoVisible: Double = 0.0): Double? {
        if (libro.isEmpty()) return null
        val referencia = precioActual?.takeIf { it > 0 }
            ?: precioMedio(libro)
            ?: libro.map { it.precio }.average()
        var compra = 0.0
        var venta = 0.0
        libro.forEach { nivel ->
            val peso = pesoCercania(nivel.precio,
                referencia, rangoVisible)
            if (nivel.compra) compra += nivel.valorUsd * peso
            else venta += nivel.valorUsd * peso
        }
        val total = compra + venta
        return if (total <= 0) null
            else ((compra - venta) / total).coerceIn(-1.0, 1.0)
    }

    private fun totalesPorFila(
        libro: List<Indicadores121.NivelLibro>,
        min: Double, max: Double, filas: Int):
            Pair<DoubleArray, DoubleArray> {
        val compra = DoubleArray(filas)
        val venta = DoubleArray(filas)
        val rango = max - min
        if (rango <= 0) return compra to venta
        libro.forEach { nivel ->
            if (nivel.precio < min || nivel.precio > max)
                return@forEach
            val fila = (((max - nivel.precio) / rango) *
                filas).toInt().coerceIn(0, filas - 1)
            if (nivel.compra) compra[fila] += nivel.valorUsd
            else venta[fila] += nivel.valorUsd
        }
        return compra to venta
    }

    /**
     * Analiza el libro en filas de precio del tramo
     * visible. [anterior] es la foto previa del mismo
     * libro (refresco sincronizado cada 5 s) para el
     * cambio de niveles y la absorcion probable; sin
     * foto anterior esos campos quedan null/false, sin
     * inventar. La temporalidad de las velas manda en el
     * tramo visible (min/max), asi el mapa sigue a la
     * temporalidad elegida en las graficas.
     */
    fun analizar(
        libro: List<Indicadores121.NivelLibro>,
        min: Double, max: Double, filas: Int = 36,
        anterior: List<Indicadores121.NivelLibro> =
            emptyList(),
        precioActual: Double? = null): Analisis {
        val medio = precioMedio(libro)
        val mejorCompra = libro.filter { it.compra }
            .maxOfOrNull { it.precio }
        val mejorVenta = libro.filter { !it.compra }
            .minOfOrNull { it.precio }
        val spread = if (medio != null && mejorCompra != null &&
            mejorVenta != null && medio > 0)
            (mejorVenta - mejorCompra) / medio * 100 else null
        val deseq = desequilibrioPonderado(libro,
            precioActual, max - min)
        if (libro.isEmpty() || max <= min || filas <= 0)
            return Analisis(emptyList(), medio, spread,
                deseq, deseq?.let { (it + 1) / 2 * 100 })
        val (compraFila, ventaFila) =
            totalesPorFila(libro, min, max, filas)
        val (compraAntes, ventaAntes) = if (anterior.isEmpty())
            DoubleArray(filas) to DoubleArray(filas)
        else totalesPorFila(anterior, min, max, filas)
        val hayAnterior = anterior.isNotEmpty()
        val totales = (0 until filas).map {
            compraFila[it] + ventaFila[it] }
        val maxTotal = totales.maxOrNull() ?: 0.0
        if (maxTotal <= 0) return Analisis(emptyList(),
            medio, spread, deseq,
            deseq?.let { (it + 1) / 2 * 100 })
        val conLiquidez = totales.filter { it > 0 }.sorted()
        val p75 = conLiquidez.getOrNull(
            (conLiquidez.size * 3 / 4)
                .coerceIn(0, conLiquidez.size - 1)) ?: maxTotal
        val referencia = precioActual?.takeIf { it > 0 }
            ?: medio ?: (min + max) / 2
        val altoPrecio = (max - min) / filas
        val resultado = (0 until filas).mapNotNull { fila ->
            val total = totales[fila]
            if (total <= 0) return@mapNotNull null
            val centro = max - altoPrecio * (fila + .5)
            val desequilibrio =
                (compraFila[fila] - ventaFila[fila]) / total
            val cercania = pesoCercania(centro, referencia,
                max - min)
            val intensidad = (ln(1 + total) /
                ln(1 + maxTotal)) * (.35 + .65 * cercania)
            val tipo = when {
                abs(desequilibrio) <= UMBRAL_NEUTRO ->
                    Tipo.NEUTRO
                desequilibrio > 0 -> Tipo.COMPRA
                else -> Tipo.VENTA
            }
            val muro = total >= 2.2 * p75 &&
                intensidad >= .55
            val totalAntes = compraAntes[fila] +
                ventaAntes[fila]
            val cambio = if (!hayAnterior || totalAntes <= 0)
                null else (total - totalAntes) / totalAntes
            // Absorcion probable: nivel cercano al precio
            // que entre una foto y otra pierde la mitad o
            // mas de su liquidez (se lo comieron o lo
            // retiraron; se declara probable, no seguro).
            val absorcion = hayAnterior &&
                totalAntes > 0 && total <= .5 * totalAntes &&
                cercania >= .45
            Fila(fila, centro, compraFila[fila],
                ventaFila[fila], desequilibrio,
                intensidad.coerceIn(0.0, 1.0), tipo, muro,
                cambio, absorcion)
        }
        return Analisis(resultado, medio, spread, deseq,
            deseq?.let { (it + 1) / 2 * 100 })
    }
}
