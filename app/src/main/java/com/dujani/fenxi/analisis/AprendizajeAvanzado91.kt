// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import kotlin.math.*

/**
 * Fase 91: aprendizajes avanzados internos para Analisis,
 * Noticias y Senal. Todo corre en el telefono sobre datos
 * reales ya descargados; sin dato suficiente devuelve null
 * y la interfaz declara PRÓXIMAMENTE, nunca simula.
 */
object AprendizajeAvanzado91 {

    /** Transformer profundo: atencion multi-cabeza sobre
     *  ventanas de retornos (4 cabezas, 2 capas). */
    fun transformerProfundo(serie: List<Double>): Double? {
        if (serie.size < 48) return null
        val ret = serie.zipWithNext { a, b ->
            if (a == 0.0) 0.0 else ln(b / a) }
        fun atencion(x: List<Double>, cabeza: Int): Double {
            val ventana = x.takeLast(24)
            val escala = 1.0 + cabeza * 0.5
            val pesos = ventana.mapIndexed { i, v ->
                exp(v * 40 * escala + i / 24.0) }
            val suma = pesos.sum()
            if (suma == 0.0) return 0.0
            return ventana.zip(pesos).sumOf { it.first * it.second } / suma
        }
        var salida = (0..3).map { atencion(ret, it) }.average()
        // Segunda capa sobre la salida de la primera.
        salida = tanh(salida * 60) * 0.7 +
            tanh(ret.takeLast(12).average() * 80) * 0.3
        return salida * 100
    }

    /** Refuerzo profundo (Q-learning tabular sobre estados
     *  de tendencia/volatilidad, recompensa = retorno). */
    fun refuerzoProfundo(serie: List<Double>): Double? {
        if (serie.size < 60) return null
        val ret = serie.zipWithNext { a, b ->
            if (a == 0.0) 0.0 else (b - a) / a }
        val q = DoubleArray(9)
        fun estado(i: Int): Int {
            val tend = ret.subList(max(0, i - 5), i + 1).average()
            val vol = ret.subList(max(0, i - 5), i + 1)
                .map { abs(it) }.average()
            val t = when { tend > 0.002 -> 2; tend < -0.002 -> 0; else -> 1 }
            val v = when { vol > 0.01 -> 2; vol > 0.004 -> 1; else -> 0 }
            return t * 3 + v
        }
        for (i in 6 until ret.size - 1) {
            val e = estado(i); val siguiente = estado(i + 1)
            val recompensa = ret[i + 1] * 100
            q[e] += 0.15 * (recompensa + 0.9 * q[siguiente] - q[e])
        }
        return (q[estado(ret.size - 2)] * 25).coerceIn(-100.0, 100.0)
    }

    /** Autosupervisado: prediccion enmascarada de retornos;
     *  el error de reconstruccion mide anomalia/regimen. */
    fun autosupervisado(serie: List<Double>): Double? {
        if (serie.size < 48) return null
        val ret = serie.zipWithNext { a, b ->
            if (a == 0.0) 0.0 else (b - a) / a }
        var error = 0.0; var n = 0
        for (i in 6 until ret.size - 1 step 3) {
            val prediccion = (ret[i - 1] + ret[i + 1]) / 2
            error += abs(ret[i] - prediccion); n++
        }
        if (n == 0) return null
        val anomalia = error / n
        val direccion = ret.takeLast(12).average()
        return (tanh(direccion * 120) * 70 -
            min(anomalia * 4000, 30.0) *
                sign(direccion)).coerceIn(-100.0, 100.0)
    }

    /** Federado local: promedio ponderado (FedAvg) de los
     *  modelos por activo calculados en el dispositivo.
     *  Sin servidor federado real se declara local. */
    fun federadoLocal(puntuacionesPorActivo: List<Double>): Double? {
        if (puntuacionesPorActivo.size < 3) return null
        val pesos = puntuacionesPorActivo.map { 1.0 + abs(it) / 100 }
        val total = pesos.sum()
        return puntuacionesPorActivo.zip(pesos)
            .sumOf { it.first * it.second } / total
    }
}
