// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Fase 128: los indicadores visibles de la grafica (mapa de
 * calor, Bollinger, VWAP, Ichimoku, Fibonacci, volumen, RSI
 * y MACD) votando y complementandose con todo lo demas que
 * ya calcula la aplicacion: los 31 algoritmos de mercado,
 * el resto de algoritmos internos hasta 50 (incluidos los
 * de noticias), las noticias relevantes del activo, la IA
 * disponible reciente, los aprendizajes avanzados y el
 * miedo/codicia. Aplica a cualquier mercado que la
 * aplicacion siga (criptomonedas, acciones, forex, materias
 * primas, indices, bonos, ETF, derivados, REITs y mercado
 * monetario): el calculo solo depende de velas, serie,
 * noticias e IA reales de ese activo, no de su categoria.
 *
 * Sin duplicar lo mismo: VWAP, Ichimoku y Bollinger ya
 * votan como indicadores de la grafica, asi que sus
 * algoritmos equivalentes no vuelven a votar cuando el
 * indicador tiene dato real (se declara cuantos se
 * quitaron por duplicados). Lo que no tenga dato real no
 * vota y queda declarado en faltantes, nunca inventado.
 * El resultado es hipotesis con evidencia y confianza, no
 * recomendacion ni certeza: correlacion no es causa.
 */
object Complemento128 {
    data class Grupo(
        val nombre: String, val puntuacion: Double?,
        val conDato: Int, val total: Int, val peso: Double,
        val detalle: String)

    data class Resultado(
        val consenso: Double?,      // -100 venta .. +100 compra
        val confianza: Double?,     // 0..100 cobertura+acuerdo
        val grupos: List<Grupo>,
        val duplicadosQuitados: Int,
        val faltantes: List<String>,
        val evidencia: List<String>) {
        val decision: String get() = when {
            consenso == null ->
                "PRÓXIMAMENTE · SIN DATOS REALES SUFICIENTES"
            consenso >= 18 -> "HIPÓTESIS ALCISTA CONJUNTA"
            consenso <= -18 -> "HIPÓTESIS BAJISTA CONJUNTA"
            else -> "ESPERAR · SIN VENTAJA CLARA CONJUNTA"
        }
    }

    // Algoritmos equivalentes a un indicador de la grafica:
    // indice en Algoritmos31.nombres -> indicador que ya vota.
    // Fase 157 auditoria: indices reales en
    // Algoritmos31.nombres (antes corridos por uno:
    // 35 es OBV, 39 es Parabolic SAR).
    private val duplicados = mapOf(
        36 to "VWAP",       // VWAP desviacion
        37 to "ICHIMOKU",   // Ichimoku
        40 to "BOLLINGER")  // Bollinger %B

    private fun media(v: List<Double>): Double? =
        if (v.isEmpty()) null else v.average()

    /**
     * @param indicadores componentes -1..+1 de Indicadores121.
     * @param algoritmos resultados -100..+100 de Algoritmos31
     *  (31 de mercado + resto hasta 50 con noticias).
     * @param noticiasImpacto -100..+100 tono/impacto real de
     *  las noticias relevantes del activo, o null sin dato.
     * @param iaPuntuacion -100..+100 de la IA disponible
     *  reciente para este activo, o null si no hay.
     * @param aprendizaje -100..+100 de los aprendizajes
     *  avanzados internos, o null sin serie suficiente.
     * @param miedoCodicia 0..100 real, o null sin dato.
     */
    fun calcular(
        indicadores: Map<String, Double?>,
        algoritmos: List<Algoritmos31.Resultado>,
        noticiasImpacto: Double? = null,
        noticiasDetalle: String = "",
        iaPuntuacion: Double? = null,
        iaDetalle: String = "",
        aprendizaje: List<Double?> = emptyList(),
        miedoCodicia: Int? = null
    ): Resultado {
        val grupos = mutableListOf<Grupo>()
        val evidencia = mutableListOf<String>()

        // 1) Indicadores visibles de la grafica (8).
        val indConDato = indicadores.values.filterNotNull()
        val indPuntuacion = media(indConDato)?.times(100)
        grupos += Grupo(
            "INDICADORES DE LA GRÁFICA", indPuntuacion,
            indConDato.size, indicadores.size.coerceAtLeast(8),
            1.4,
            indicadores.entries.joinToString(" · ") { (n, v) ->
                n + " " + (v?.let { "%+.0f".format(it * 100) }
                    ?: "SIN DATO") })
        if (indPuntuacion != null) evidencia +=
            "Indicadores gráfica ${indConDato.size}/8 con dato " +
                "real: %+.0f".format(indPuntuacion)

        // 2) 31 algoritmos de mercado, sin duplicar los que
        //    ya votan como indicador con dato real.
        var quitados = 0
        fun sinDuplicar(indices: IntRange): List<Double> =
            indices.mapNotNull { i ->
                val equivalente = duplicados[i]
                if (equivalente != null &&
                    indicadores[equivalente] != null) {
                    if (algoritmos.getOrNull(i)
                            ?.puntuacion != null) quitados++
                    null
                } else algoritmos.getOrNull(i)?.puntuacion
            }
        val mercado = sinDuplicar(0..30)
        val mercadoPuntuacion = media(mercado)
        grupos += Grupo(
            "31 ALGORITMOS DE MERCADO", mercadoPuntuacion,
            mercado.size, 31, 1.3,
            "31 algoritmos de mercado sobre serie y velas " +
                "reales, sin duplicar indicadores")
        if (mercadoPuntuacion != null) evidencia +=
            "31 algoritmos de mercado ${mercado.size}/31 con " +
                "dato real: %+.0f".format(mercadoPuntuacion)

        // 3) Resto de algoritmos internos hasta 50, incluidos
        //    los de noticias (impacto y verificadas).
        val resto = sinDuplicar(31..49)
        val restoPuntuacion = media(resto)
        grupos += Grupo(
            "ALGORITMOS INTERNOS Y DE NOTICIAS",
            restoPuntuacion, resto.size, 19, 1.1,
            "Algoritmos internos restantes hasta 50, " +
                "incluidos noticias impacto y verificadas")
        if (restoPuntuacion != null) evidencia +=
            "Algoritmos internos/noticias ${resto.size}/19 " +
                "con dato real: %+.0f".format(restoPuntuacion)

        // 4) Noticias relevantes del activo (impacto y tono
        //    reales de expedientes), sin inventar relacion.
        grupos += Grupo(
            "NOTICIAS RELEVANTES", noticiasImpacto,
            if (noticiasImpacto == null) 0 else 1, 1, 1.2,
            noticiasDetalle.ifBlank {
                "SIN NOTICIAS RELEVANTES DEL ACTIVO" })
        if (noticiasImpacto != null) evidencia +=
            "Noticias relevantes: %+.0f".format(noticiasImpacto) +
                (if (noticiasDetalle.isBlank()) ""
                 else " · $noticiasDetalle")

        // 5) IA disponible reciente de este activo.
        grupos += Grupo(
            "IA DISPONIBLE", iaPuntuacion,
            if (iaPuntuacion == null) 0 else 1, 1, 1.0,
            iaDetalle.ifBlank {
                "SIN ANÁLISIS IA RECIENTE DE ESTE ACTIVO" })
        if (iaPuntuacion != null) evidencia +=
            "IA disponible: %+.0f".format(iaPuntuacion) +
                (if (iaDetalle.isBlank()) "" else " · $iaDetalle")

        // 6) Aprendizajes avanzados internos.
        val aprConDato = aprendizaje.filterNotNull()
        val aprPuntuacion = media(aprConDato)
        grupos += Grupo(
            "APRENDIZAJE", aprPuntuacion,
            aprConDato.size, aprendizaje.size.coerceAtLeast(1),
            0.9,
            "Modelos ligeros entrenados en el teléfono con " +
                "la serie real del activo")
        if (aprPuntuacion != null) evidencia +=
            "Aprendizaje ${aprConDato.size}/" +
                "${aprendizaje.size} con dato real: " +
                "%+.0f".format(aprPuntuacion)

        // 7) Miedo/codicia real como contexto de mercado.
        val miedoPuntuacion = miedoCodicia?.let {
            (it - 50) * 2.0 }
        grupos += Grupo(
            "MIEDO/CODICIA", miedoPuntuacion,
            if (miedoPuntuacion == null) 0 else 1, 1, 0.6,
            miedoCodicia?.let { "ÍNDICE REAL $it/100" }
                ?: "SIN DATO DE MIEDO/CODICIA")
        if (miedoPuntuacion != null) evidencia +=
            "Miedo/codicia real $miedoCodicia/100"

        val conDato = grupos.filter { it.puntuacion != null }
        val consenso = if (conDato.isEmpty()) null else {
            val suma = conDato.sumOf {
                it.puntuacion!! * it.peso *
                    (0.35 + 0.65 * it.conDato.toDouble() /
                        it.total.coerceAtLeast(1)) }
            val pesos = conDato.sumOf {
                it.peso * (0.35 + 0.65 * it.conDato.toDouble() /
                    it.total.coerceAtLeast(1)) }
            (suma / pesos).coerceIn(-100.0, 100.0)
        }
        // Confianza: cobertura de grupos con dato y acuerdo
        // entre ellos (dispersion baja = mas acuerdo). Sin
        // datos no hay confianza inventada.
        val confianza = if (consenso == null) null else {
            val cobertura = conDato.size.toDouble() / grupos.size
            val dispersion = sqrt(conDato.map {
                val d = it.puntuacion!! - consenso; d * d
            }.average())
            val acuerdo = (1 - (dispersion / 100)
                .coerceIn(0.0, 1.0))
            (cobertura * 55 + acuerdo * 45)
                .coerceIn(0.0, 100.0)
        }
        val faltantes = grupos.filter { it.puntuacion == null }
            .map { it.nombre + ": " + it.detalle }
        if (quitados > 0) evidencia +=
            "$quitados algoritmo(s) equivalente(s) a " +
                "indicadores no votaron dos veces"
        return Resultado(consenso, confianza, grupos, quitados,
            faltantes, evidencia)
    }

    /** Texto de evidencia completo, sin relleno. */
    fun resumen(r: Resultado): String {
        // Fase 129: el retorno va en la misma linea; con
        // salto tras return Kotlin devolvia Unit y no
        // compilaba.
        val consenso = r.consenso ?: return "PRÓXIMAMENTE · " +
            "SIN DATOS REALES SUFICIENTES PARA EL " +
            "COMPLEMENTO CONJUNTO"
        return "CONSENSO CONJUNTO %+.0f · CONFIANZA %.0f %% · "
            .format(consenso, r.confianza ?: 0.0) +
            r.decision + " · " +
            r.evidencia.joinToString(" · ") +
            (if (r.faltantes.isEmpty()) ""
             else " · FALTA: " + r.faltantes.joinToString("; ")) +
            " · HIPÓTESIS CON EVIDENCIA, CORRELACIÓN NO ES " +
            "CAUSA, NO RECOMENDACIÓN DE COMPRA NI VENTA"
    }

    /** Acuerdo alcista/bajista entre grupos con dato. */
    fun acuerdo(r: Resultado): Pair<Int, Int> {
        val conDato = r.grupos.mapNotNull { it.puntuacion }
        return conDato.count { it > 10 } to
            conDato.count { it < -10 }
    }

    fun esAlcista(r: Resultado): Boolean? =
        r.consenso?.let { abs(it) >= 18 && it > 0 }
}
