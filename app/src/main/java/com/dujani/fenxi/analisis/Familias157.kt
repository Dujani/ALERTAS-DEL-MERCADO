// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

/**
 * Fase 157: auditoria y unificacion de algoritmos.
 * Cada algoritmo implementado en la app, contado una
 * sola vez, agrupado en nueve familias complementarias
 * con una barra principal por familia y el detalle
 * completo desplegable al tocar. Ninguno se quita ni
 * se esconde: sin dato real queda PRÓXIMAMENTE en rojo
 * con su motivo. Los equivalentes (VWAP, Ichimoku y
 * Bollinger de la grafica frente a sus algoritmos,
 * Transformer frente a Transformer profundo,
 * Reinforcement frente a Refuerzo profundo, noticias
 * impacto frente a noticias relevantes y sentimiento
 * frente a miedo/codicia) no votan dos veces.
 */
object Familias157 {
    data class Entrada(
        val nombre: String, val familia: String,
        val origen: String, val repetidoEn: String = "")

    val familias = listOf(
        "TENDENCIA Y PRECIO",
        "MOMENTO Y OSCILADORES",
        "VOLATILIDAD Y RIESGO",
        "VOLUMEN Y LIQUIDEZ",
        "BALLENAS E INTERMERCADO",
        "ESTADÍSTICA Y SERIES",
        "APRENDIZAJE AUTOMÁTICO E IA",
        "NOTICIAS, SENTIMIENTO Y OFICIALES",
        "APRENDIZAJE Y MEMORIA")

    /** Indice en Algoritmos31.nombres -> familia. */
    val familiaDe50: Map<Int, String> = mapOf(
        0 to familias[0], 2 to familias[0],
        36 to familias[0], 37 to familias[0],
        38 to familias[0], 39 to familias[0],
        40 to familias[0], 45 to familias[0],
        46 to familias[0], 47 to familias[0],
        31 to familias[1], 32 to familias[1],
        33 to familias[1], 34 to familias[1],
        42 to familias[1], 43 to familias[1],
        5 to familias[2], 10 to familias[2],
        18 to familias[2], 19 to familias[2],
        41 to familias[2],
        16 to familias[3], 17 to familias[3],
        35 to familias[3], 44 to familias[3],
        4 to familias[4], 7 to familias[4],
        3 to familias[5], 9 to familias[5],
        11 to familias[5], 12 to familias[5],
        13 to familias[5], 14 to familias[5],
        15 to familias[5], 25 to familias[5],
        26 to familias[5], 27 to familias[5],
        1 to familias[6], 8 to familias[6],
        20 to familias[6], 21 to familias[6],
        22 to familias[6], 23 to familias[6],
        24 to familias[6], 28 to familias[6],
        29 to familias[6], 30 to familias[6],
        6 to familias[7], 48 to familias[7],
        49 to familias[7])

    /** Extras fuera de los 50, contados una sola vez. */
    val extras = listOf(
        Entrada("Mapa de calor del libro", familias[3],
            "Indicadores de la gráfica"),
        Entrada("Fibonacci", familias[0],
            "Indicadores de la gráfica"),
        Entrada("Volumen de la gráfica", familias[3],
            "Indicadores de la gráfica"),
        Entrada("RSI", familias[1],
            "Indicadores de la gráfica"),
        Entrada("MACD", familias[0],
            "Indicadores de la gráfica"),
        Entrada("Transformer profundo", familias[6],
            "Aprendizajes avanzados internos",
            "Transformer de los 50: misma familia, " +
                "no vota dos veces en el consenso"),
        Entrada("Refuerzo profundo Q", familias[6],
            "Aprendizajes avanzados internos",
            "Reinforcement (paper) de los 50: misma " +
                "familia, no vota dos veces"),
        Entrada("Autosupervisado", familias[6],
            "Aprendizajes avanzados internos"),
        Entrada("Federado local FedAvg", familias[6],
            "Aprendizajes avanzados internos"),
        Entrada("IA local/online/nube/automático",
            familias[6], "IA disponible reciente"),
        Entrada("Noticias relevantes del activo",
            familias[7], "Expedientes verificados",
            "Noticias impacto de los 50: misma " +
                "evidencia, no cuenta dos veces"),
        Entrada("SEC EDGAR 8-K y resultados XBRL",
            familias[7], "Noticias oficiales SEC"),
        Entrada("Rastreador del Congreso House Clerk",
            familias[7], "Noticias oficiales Congreso"),
        Entrada("Aprendizaje de pesos y calibración",
            familias[8], "Evaluación y aprendizaje"),
        Entrada("Casos parecidos", familias[8],
            "Apartados del análisis"),
        Entrada("Máquina del tiempo entrada/objetivo/stop",
            familias[8], "Sesiones reales anteriores"),
        Entrada("Historial real de la regla",
            familias[8], "Máquina del tiempo"),
        Entrada("Aprendizaje por temporalidad",
            familias[8], "Miedo/codicia propio"))

    /** Catalogo auditado completo, sin contar dos veces:
     *  50 algoritmos + 18 extras = 68 unicos. VWAP,
     *  Ichimoku y Bollinger de la grafica son los mismos
     *  que sus algoritmos de los 50 y miedo/codicia es
     *  el sentimiento de los 50: no se cuentan aparte. */
    fun catalogo(): List<Entrada> =
        Algoritmos31.nombres.mapIndexed { i, nombre ->
            Entrada(nombre,
                familiaDe50[i] ?: familias[5],
                if (i < 31) "31 algoritmos de mercado"
                else "Algoritmos internos y de noticias",
                when (i) {
                    36 -> "Indicador VWAP de la gráfica: " +
                        "mismo voto, no dos veces"
                    37 -> "Indicador Ichimoku de la " +
                        "gráfica: mismo voto"
                    40 -> "Indicador Bollinger de la " +
                        "gráfica: mismo voto"
                    6 -> "Miedo/codicia del complemento: " +
                        "mismo dato"
                    48 -> "Noticias relevantes: misma " +
                        "evidencia"
                    else -> ""
                })
        } + extras

    fun conteoPorFamilia(): Map<String, Int> =
        catalogo().groupingBy { it.familia }.eachCount()

    data class VotoFamilia(
        val familia: String, val puntuacion: Double?,
        val conDato: Int, val total: Int,
        val motivo: String,
        val detalle: List<Triple<String, Double?, String>>)

    fun votar(
        resultados: List<Algoritmos31.Resultado>,
        indicadores: Map<String, Double?>,
        avanzados: List<Pair<String, Double?>>,
        ia: Double?, noticias: Double?,
        miedo: Int?
    ): List<VotoFamilia> {
        fun detalleDe(indices: List<Int>) =
            indices.map { i ->
                val r = resultados.getOrNull(i)
                Triple(r?.nombre ?: Algoritmos31.nombres[i],
                    r?.puntuacion,
                    r?.motivoSinDato ?: "FALTAN VELAS") }
        fun extra(nombre: String, valor: Double?,
                  motivo: String) =
            Triple(nombre, valor, motivo)
        val porFamilia = LinkedHashMap<String,
            MutableList<Triple<String, Double?, String>>>()
        familias.forEach { porFamilia[it] = mutableListOf() }
        familiaDe50.forEach { (i, familia) ->
            // Equivalentes de la grafica con dato: vota el
            // indicador una sola vez, no el algoritmo.
            val equivalente = when (i) {
                36 -> "VWAP"; 37 -> "ICHIMOKU"
                40 -> "BOLLINGER"; else -> null }
            if (equivalente != null &&
                indicadores[equivalente] != null) {
                porFamilia[familia]!! += extra(
                    Algoritmos31.nombres[i] + " (gráfica)",
                    indicadores[equivalente]?.times(100),
                    "SIN DATO REAL")
            } else porFamilia[familia]!! +=
                detalleDe(listOf(i))
        }
        porFamilia[familias[3]]!! += extra(
            "Mapa de calor del libro",
            indicadores["MAPA DE CALOR"]?.times(100),
            "SIN LIBRO REAL EN ESTE MERCADO")
        porFamilia[familias[0]]!! += extra("Fibonacci",
            indicadores["FIBONACCI"]?.times(100),
            "FALTAN VELAS")
        porFamilia[familias[3]]!! += extra(
            "Volumen de la gráfica",
            indicadores["VOLUMEN"]?.times(100),
            "SIN VOLUMEN REAL")
        porFamilia[familias[1]]!! += extra("RSI",
            indicadores["RSI"]?.times(100), "FALTAN VELAS")
        porFamilia[familias[0]]!! += extra("MACD",
            indicadores["MACD"]?.times(100),
            "FALTAN VELAS")
        avanzados.forEach { (nombre, valor) ->
            porFamilia[familias[6]]!! += extra(nombre,
                valor, "SIN SERIE SUFICIENTE") }
        porFamilia[familias[6]]!! += extra(
            "IA local/online/nube/automático", ia,
            "SIN ANÁLISIS IA RECIENTE DE ESTE ACTIVO")
        porFamilia[familias[7]]!! += extra(
            "Noticias relevantes del activo (misma " +
                "evidencia, no cuenta dos veces)",
            null, "YA VOTA EN NOTICIAS IMPACTO")
        porFamilia[familias[7]]!! += extra(
            "SEC EDGAR 8-K y resultados XBRL", null,
            "VOTA EN NOTICIAS COMO TARJETA OFICIAL; " +
                "AQUÍ NO SE REPITE SU CONSENSO")
        porFamilia[familias[7]]!! += extra(
            "Rastreador del Congreso House Clerk", null,
            "VOTA EN NOTICIAS COMO TARJETA OFICIAL; " +
                "AQUÍ NO SE REPITE SU CONSENSO")
        porFamilia[familias[8]]!! += extra(
            "Aprendizaje de pesos y calibración", null,
            "SE MIDE EN EVALUACIÓN CON CASOS REALES")
        porFamilia[familias[8]]!! += extra(
            "Casos parecidos", null,
            "EN LA TARJETA DE CONSENSO DE ARRIBA")
        porFamilia[familias[8]]!! += extra(
            "Máquina del tiempo entrada/objetivo/stop",
            null, "PANEL PROPIO DEBAJO CON SESIONES " +
                "REALES; NO VOTA DOS VECES")
        porFamilia[familias[8]]!! += extra(
            "Historial real de la regla", null,
            "EN EL PANEL DE LA MÁQUINA DEL TIEMPO")
        porFamilia[familias[8]]!! += extra(
            "Aprendizaje por temporalidad", null,
            "EN MIEDO/CODICIA PROPIO POR TEMPORALIDAD")
        return familias.map { familia ->
            val detalle = porFamilia[familia]!!
            val conDato = detalle.mapNotNull { it.second }
            val puntuacion = if (conDato.isEmpty()) null
                else conDato.average()
            val principal = detalle
                .filter { it.second != null }
                .maxByOrNull { abs(it.second ?: 0.0) }
            VotoFamilia(familia, puntuacion, conDato.size,
                detalle.size,
                principal?.let {
                    it.first.uppercase() + " " +
                        "%+.0f".format(it.second) }
                    ?: "PRÓXIMAMENTE · SIN DATO REAL",
                detalle)
        }
    }
}

/** Nueve barras de familia, detalle desplegable. */
@Composable
fun PanelFamilias157(votos: List<Familias157.VotoFamilia>) {
    Etiqueta43("ALGORITMOS UNIFICADOS POR FAMILIAS · " +
        Familias157.catalogo().size +
        " ÚNICOS AUDITADOS", Ambar41, 13)
    votos.forEach { voto ->
        var abierto by remember(voto.familia) {
            mutableStateOf(false) }
        Placa43(Modifier.fillMaxWidth(),
            alTocar = { abierto = !abierto }) {
            Column(verticalArrangement =
                Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment =
                    Alignment.CenterVertically) {
                    Text((if (abierto) "▾ " else "▸ ") +
                        voto.familia + " " + voto.conDato +
                        "/" + voto.total + " CON DATO",
                        color = Crema42, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f))
                    Text(voto.puntuacion?.let {
                            "%+.0f".format(it) }
                        ?: "PRÓXIMAMENTE · SIN DATO REAL",
                        color = when {
                            voto.puntuacion == null -> Rojo43
                            voto.puntuacion >= 0 -> Verde43
                            else -> Rojo43 },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
                BarraUnificada101(
                    (((voto.puntuacion ?: 0.0) + 100) / 200)
                        .toFloat(),
                    voto.puntuacion?.let { it >= 0 })
                Text("MOTIVO PRINCIPAL: " + voto.motivo +
                    " · SIN DATO: " +
                    (voto.total - voto.conDato) +
                    " · TOCA PARA VER CADA ALGORITMO",
                    color = Suave43, fontSize = 11.sp)
                if (abierto) voto.detalle.forEach {
                        (nombre, valor, motivo) ->
                    Row(verticalAlignment =
                        Alignment.CenterVertically) {
                        Text(nombre, color = Crema42,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f))
                        Text(valor?.let {
                                "%+.0f · %.0f %%".format(it,
                                    (it + 100) / 2) }
                            ?: "PRÓXIMAMENTE · $motivo",
                            color = when {
                                valor == null -> Rojo43
                                valor >= 0 -> Verde43
                                else -> Rojo43 },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
