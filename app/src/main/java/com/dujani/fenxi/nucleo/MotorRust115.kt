// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.nucleo

import kotlin.math.sqrt

/**
 * Fase 115: nucleo Rust por dentro, puntos 1 a 4 aprobados por
 * Dujani (algoritmos, calculos/senales/riesgo, filtrado de
 * noticias y vigilancia/alertas), sin cambiar pantalla, diseno,
 * apartados ni informacion. La libreria nativa libfenxi_rust.so
 * se compila en CI desde rust/fenxi-core para ARM64 y x86_64.
 * Si la libreria no carga (pruebas en JVM, arquitectura sin
 * .so), se usa el respaldo Kotlin con la misma matematica y
 * las mismas reglas: sin dato suficiente, null declarado,
 * nunca un numero inventado.
 */
object MotorRust115 {
    val rustActivo: Boolean = try {
        System.loadLibrary("fenxi_rust")
        true
    } catch (_: Throwable) {
        false
    }

    private external fun mediaDesviacionRust(
        valores: DoubleArray): DoubleArray
    private external fun correlacionRust(
        a: DoubleArray, b: DoubleArray): Double
    private external fun serieEmaRust(
        cierres: DoubleArray, periodo: Int): DoubleArray
    private external fun rsiRust(
        cierres: DoubleArray, periodo: Int): Double
    private external fun puntuacionZRust(
        historial: DoubleArray, actual: Double): Double
    private external fun contienePalabraRust(
        texto: String, palabrasUnidas: String): Boolean
    private external fun sinAcentosRust(texto: String): String

    /** Punto 1: media y desviacion poblacional de una serie. */
    fun mediaDesviacion(valores: List<Double>): Pair<Double, Double> {
        if (rustActivo) {
            val r = mediaDesviacionRust(valores.toDoubleArray())
            return r[0] to r[1]
        }
        if (valores.isEmpty()) return 0.0 to 0.0
        val media = valores.average()
        if (valores.size < 2) return media to 0.0
        val desv = sqrt(valores.sumOf {
            (it - media) * (it - media) } / valores.size)
        return media to desv
    }

    fun media(valores: List<Double>): Double =
        mediaDesviacion(valores).first

    fun desviacion(valores: List<Double>): Double =
        mediaDesviacion(valores).second

    /** Punto 2: correlacion Pearson, null sin dato suficiente. */
    fun correlacion(a: List<Double>, b: List<Double>): Double? {
        if (rustActivo) {
            val r = correlacionRust(
                a.toDoubleArray(), b.toDoubleArray())
            return if (r.isNaN()) null else r
        }
        val n = minOf(a.size, b.size)
        if (n < 20) return null
        val x = a.takeLast(n); val y = b.takeLast(n)
        val mx = x.average(); val my = y.average()
        val num = x.indices.sumOf { (x[it] - mx) * (y[it] - my) }
        val den = sqrt(x.sumOf { (it - mx) * (it - mx) } *
            y.sumOf { (it - my) * (it - my) })
        return if (den == 0.0) null else num / den
    }

    /** Punto 2: serie EMA completa, semilla SMA del periodo. */
    fun serieEma(cierres: List<Double>, periodo: Int): List<Double> {
        if (rustActivo) return serieEmaRust(
            cierres.toDoubleArray(), periodo).toList()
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

    /** Punto 2: RSI de Wilder, null sin muestras suficientes. */
    fun rsi(cierres: List<Double>, periodo: Int = 14): Double? {
        if (rustActivo) {
            val r = rsiRust(cierres.toDoubleArray(), periodo)
            return if (r.isNaN()) null else r
        }
        if (cierres.size < periodo + 1 || periodo <= 0) return null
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
            ganancia = (ganancia * (periodo - 1) +
                maxOf(cambio, 0.0)) / periodo
            perdida = (perdida * (periodo - 1) +
                maxOf(-cambio, 0.0)) / periodo
        }
        if (perdida == 0.0)
            return if (ganancia == 0.0) 50.0 else 100.0
        val rs = ganancia / perdida
        return 100.0 - 100.0 / (1.0 + rs)
    }

    /** Punto 4: puntuacion Z de vigilancia, null sin historial. */
    fun puntuacionZ(historial: List<Double>, actual: Double): Double? {
        if (rustActivo) {
            val r = puntuacionZRust(historial.toDoubleArray(), actual)
            return if (r.isNaN()) null else r
        }
        if (historial.size < 5) return null
        val media = historial.average()
        val desv = sqrt(historial.sumOf {
            (it - media) * (it - media) } / historial.size)
        if (desv <= 0.0 || desv.isNaN()) return null
        return (actual - media) / desv
    }

    /**
     * Punto 3: palabra con frontera [a-z0-9] en texto ya
     * normalizado, igual que el regex anterior de relevancia.
     */
    fun contienePalabra(texto: String, palabras: List<String>): Boolean {
        if (rustActivo) return contienePalabraRust(
            texto, palabras.joinToString("\n"))
        return palabras.any { p ->
            Regex("(?<![a-z0-9])" + Regex.escape(p) +
                "(?![a-z0-9])").containsMatchIn(texto)
        }
    }

    /** Punto 3: minusculas sin acentos para noticias, en Rust. */
    fun sinAcentos(texto: String): String {
        if (rustActivo) return sinAcentosRust(texto)
        return java.text.Normalizer.normalize(
            texto.lowercase(java.util.Locale.ROOT),
            java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
    }
}

