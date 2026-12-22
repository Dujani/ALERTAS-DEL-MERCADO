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
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

/**
 * Fase 56 (anadido): calibracion IA con aprendizaje progresivo real.
 * Cada caso cerrado real (alerta con seguimiento o analisis IA
 * evaluado a las 24 h contra precio real) actualiza la correccion
 * de confianza de su tramo con contraccion bayesiana n/(n+10):
 * con pocos casos corrige poco, con muchos corrige casi todo el
 * error medido. La confianza calibrada se aplica de verdad en la
 * senal destacada. Sin casos cerrados no se corrige nada y se
 * declara. Brier antes/despues sobre los mismos casos cerrados,
 * declarado como medicion en muestra, no promesa futura.
 */
data class CorreccionTramo56(
    val desde: Int, val hasta: Int, val n: Int,
    val correccionPuntos: Double
)

data class AprendizajeProgresivo56(
    val casosCerrados: Int,
    val correcciones: List<CorreccionTramo56>,
    val brierAntes: Double?,
    val brierDespues: Double?
) {
    fun correccionPara(confianza: Int): Double =
        correcciones.firstOrNull { confianza in it.desde until it.hasta }
            ?.correccionPuntos ?: 0.0
    fun calibrar(confianza: Int): Int =
        (confianza + correccionPara(confianza)).toInt().coerceIn(1, 99)
}

fun aprendizajeProgresivo56(casos: List<CasoEvaluado>): AprendizajeProgresivo56 {
    val cerrados = casos.filter { it.resultado != ResultadoCaso.SIN_RESULTADO }
    val tramos = calibracionPorTramos(cerrados)
    val correcciones = tramos.map { t ->
        val error = (t.realPct ?: 0.0) - (t.predichoMedioPct ?: 0.0)
        val peso = if (t.n == 0) 0.0 else t.n.toDouble() / (t.n + 10.0)
        CorreccionTramo56(t.desde, t.hasta, t.n, error * peso)
    }
    fun brier(calibrada: Boolean): Double? {
        if (cerrados.isEmpty()) return null
        return cerrados.sumOf { c ->
            val p = (if (calibrada)
                c.confianza + (correcciones.firstOrNull {
                    c.confianza in it.desde until it.hasta }
                    ?.correccionPuntos ?: 0.0)
            else c.confianza.toDouble()) / 100.0
            val y = if (c.resultado == ResultadoCaso.ACIERTO) 1.0 else 0.0
            (p - y) * (p - y)
        } / cerrados.size
    }
    return AprendizajeProgresivo56(cerrados.size, correcciones,
        brier(false), brier(true))
}

/** Confianza de la senal ya calibrada con el aprendizaje real. */
fun confianzaCalibrada56(confianza: Int, casos: List<CasoEvaluado>): Int =
    aprendizajeProgresivo56(casos).calibrar(confianza)

@Composable
fun PanelAprendizajeProgresivo56(casos: List<CasoEvaluado>) {
    val ap = aprendizajeProgresivo56(casos)
    Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Etiqueta43("APRENDIZAJE PROGRESIVO REAL", Ambar41, 13)
        Text(
            if (ap.casosCerrados == 0)
                "SIN CASOS CERRADOS TODAVIA: NO SE CORRIGE NADA. CADA " +
                "ALERTA CON SEGUIMIENTO Y CADA ANALISIS IA EVALUADO A " +
                "LAS 24 H CONTRA PRECIO REAL ALIMENTA LA CALIBRACION."
            else
                "${ap.casosCerrados} CASOS CERRADOS REALES ALIMENTAN LA " +
                "CORRECCION. CON POCOS CASOS CORRIGE POCO; CON MUCHOS, " +
                "CASI TODO EL ERROR MEDIDO. SE APLICA EN LA CONFIANZA " +
                "DE LA SENAL DESTACADA.",
            color = Suave43, fontSize = 11.sp)
        ap.correcciones.filter { it.n > 0 }.forEach { c ->
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("CONFIANZA ${c.desde}–${c.hasta} % · n=${c.n}",
                        color = Crema42, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text((if (c.correccionPuntos >= 0) "+" else "") +
                        "%.1f".format(c.correccionPuntos) + " PUNTOS",
                        color = if (abs(c.correccionPuntos) < 2) Verde43 else Ambar41,
                        fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.height(3.dp))
                Barra43((abs(c.correccionPuntos) / 25).toFloat(),
                    if (c.correccionPuntos >= 0) Verde43 else Rojo43, alto = 12)
            }
        }
        if (ap.brierAntes != null && ap.brierDespues != null)
            Text("ERROR BRIER EN MUESTRA: ${"%.3f".format(ap.brierAntes)} → " +
                "${"%.3f".format(ap.brierDespues)} TRAS CALIBRAR " +
                "(MENOR ES MEJOR; MEDICION SOBRE LOS MISMOS CASOS, " +
                "NO PROMESA FUTURA)",
                color = Suave43, fontSize = 11.sp)
    } }
}

/** Boton industrial de color con texto centrado (CALIBRAR rojo /
 *  CALIBRADO verde), placas, relieve y colores de la app. */
@Composable
fun BotonColor56(texto: String, color: Color, alTocar: () -> Unit) {
    Placa43(Modifier.fillMaxWidth(), acento = color, alTocar = alTocar) {
        Text(texto, color = color, fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth())
    }
}
