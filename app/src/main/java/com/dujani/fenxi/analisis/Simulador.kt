// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Fase 69: Simulador completo.
 * Elegir cualquier activo de todos los mercados en lista con
 * el diseno de la aplicacion; CAPITAL, ENTRADA, OBJETIVO y
 * STOP principales y cantidades descripciones; moneda
 * detectada (la elegida en Ajustes, USD o MXN) en todo el
 * simulador; riesgo 0-100 y apalancamiento 0-100; grafico de
 * velas con marco de cobre como la imagen de Dujani; iniciar
 * muestra SIMULACIÓN INICIADA y DETENER SIMULACIÓN debajo.
 */
object SimuladorCore {
    val tiempos69 = listOf("5M", "15M", "30M", "1H", "4H", "1D", "1S", "1MES")
    const val tamanoPrincipal69 = 15
    const val tamanoDescripcion69 = 12
    val titulos69 = listOf("CAPITAL", "ENTRADA", "OBJETIVO", "STOP")

    /** Riesgo 0-100 -> exposicion real de la simulacion. */
    fun exposicion69(riesgo: Int): RiesgoSimulador = when {
        riesgo <= 33 -> RiesgoSimulador.CONSERVADOR
        riesgo <= 66 -> RiesgoSimulador.MODERADO
        else -> RiesgoSimulador.AGRESIVO
    }

    /** Valor final con apalancamiento, sin perder mas del
     *  capital simulado. */
    fun valorConApalancamiento69(capital: Double, retornoPct: Double,
                                  apalancamiento: Int): Double {
        val factor = 1.0 + retornoPct / 100.0 * apalancamiento
        return capital * factor.coerceAtLeast(0.0)
    }
}

@Composable
private fun DatoSim69(titulo: String, cantidad: String,
                      color: Color = Crema42, modifier: Modifier = Modifier) {
    Placa43(modifier) {
        Column(Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(titulo, color = Ambar41,
                fontSize = SimuladorCore.tamanoPrincipal69.sp,
                fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(cantidad, color = color,
                fontSize = SimuladorCore.tamanoDescripcion69.sp,
                fontWeight = FontWeight.Bold, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun Simulador69(state: UiState, vm: CryptoViewModel, nav: Nav43,
                defInicial: AssetDef) {
    var elegido by remember { mutableStateOf(defInicial) }
    var capital by remember { mutableFloatStateOf(1000f) }
    var riesgo by remember { mutableFloatStateOf(25f) }
    var apalancamiento by remember { mutableFloatStateOf(1f) }
    var tiempo by remember { mutableStateOf("15M") }
    var iniciada by remember { mutableStateOf(false) }
    var resultado by remember { mutableStateOf<ResultadoSimulacion?>(null) }
    var aviso by remember { mutableStateOf("") }
    val def = elegido
    val q = state.quotes[def.id]
    val senal = senalIA39(def, q)
    // Moneda detectada: la elegida en Ajustes (USD, MXN...).
    val moneda = state.ajustes.moneda.uppercase()
    LaunchedEffect(def.id) { vm.cargarMercado54(listOf(def)) }
    Cuerpo43 {
        // Fase 86: mismo boton BTC/USDT que en Detalle, Senal,
        // Reglas, Evidencias, Escenarios y Consolidacion: misma
        // funcion, mismas opciones, mismo diseno y mismo
        // buscador de todos los mercados (SelectorMercado71).
        SelectorMercado71(state, vm, def, { d ->
            elegido = d; iniciada = false; resultado = null; aviso = ""
        }, precio43(def, q), "/USDT", mostrarInfo = true)
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            DatoSim69("CAPITAL", Moneda56.formatoDinero(capital.toDouble(), 2),
                modifier = Modifier.weight(1f))
            DatoSim69("ENTRADA", senal?.let {
                Moneda56.formatoDinero(it.entrada, MayusculasCore.decimales63(it.entrada))
            } ?: "SIN DATO", modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            DatoSim69("OBJETIVO", senal?.let {
                Moneda56.formatoDinero(it.objetivo, MayusculasCore.decimales63(it.objetivo))
            } ?: "SIN DATO", Verde43, Modifier.weight(1f))
            DatoSim69("STOP", senal?.let {
                Moneda56.formatoDinero(it.stopLoss, MayusculasCore.decimales63(it.stopLoss))
            } ?: "SIN DATO", Rojo43, Modifier.weight(1f))
        }
        // Fase 149: maquina del tiempo con la entrada, el
        // objetivo y el stop reales de arriba, sincronizada
        // con la temporalidad elegida en la grafica.
        PanelMaquinaTiempo149(state, def)
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Text("CAPITAL", color = Ambar41, fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f))
                Text(Moneda56.formatoDinero(capital.toDouble(), 2),
                    color = Crema42, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold) }
            Deslizador43(capital, 100f..10000f) { capital = it }
            Row { Text("RIESGO", color = Ambar41, fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f))
                Text("${riesgo.toInt()} / 100", color = Crema42,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            Deslizador43(riesgo, 0f..100f) { riesgo = it }
            Row { Text("APALANCAMIENTO", color = Ambar41, fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f))
                Text("X${apalancamiento.toInt()} / 100", color = Crema42,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            Deslizador43(apalancamiento, 0f..100f) { apalancamiento = it }
            Text("RIESGO Y APALANCAMIENTO DE 0 A 100 · MONEDA $moneda",
                color = Suave43, fontSize = 11.sp)
        } }
        val velas = q?.velas?.takeIf { it.size >= 2 }
            ?: cierres43(state, def.id).zipWithNext { a, b ->
                Vela(0L, a, maxOf(a, b), minOf(a, b), b) }
        // Fase 93: grafica en su contorno separado debajo
        // del boton del activo.
        Placa43(Modifier.fillMaxWidth()) { Column {
            Grafico43(cierres43(state, def.id), velas = true, def = def, precioActual = q?.precio, estado = state)
        } }
        if (aviso.isNotBlank()) SinDato43(aviso)
        resultado?.let { r ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                DatoSim69("MEDIANA", Moneda56.formatoDinero(
                    SimuladorCore.valorConApalancamiento69(
                        capital.toDouble(), r.retornoNeutralPct,
                        apalancamiento.toInt()), 2),
                    Verde43, Modifier.weight(1f))
                DatoSim69("PEOR VENTANA", Moneda56.formatoDinero(
                    SimuladorCore.valorConApalancamiento69(
                        capital.toDouble(), r.retornoBajistaPct,
                        apalancamiento.toInt()), 2),
                    Rojo43, Modifier.weight(1f))
                DatoSim69("VENTANAS", "${r.ventanas}",
                    modifier = Modifier.weight(1f))
            }
            SinDato43(r.aviso + " MONEDA " + moneda + ".")
        }
        if (!iniciada) {
            Boton43("INICIAR SIMULACIÓN") {
                val r = simularHistorico(def.simbolo,
                    cierres43(state, def.id), capital.toDouble(),
                    SimuladorCore.exposicion69(riesgo.toInt()), 3,
                    q?.fuente ?: "serie real")
                if (r == null) {
                    aviso = "SIN SERIE HISTÓRICA REAL SUFICIENTE DE " +
                        def.simbolo + " TODAVÍA; NO SE INVENTA EL RESULTADO."
                    resultado = null
                } else {
                    resultado = r; aviso = ""; iniciada = true
                }
            }
        } else {
            Placa43(Modifier.fillMaxWidth()) {
                Text("SIMULACIÓN INICIADA", color = Verde43, fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
                Text(def.simbolo + " · RIESGO " + riesgo.toInt() +
                    " · APALANCAMIENTO X" + apalancamiento.toInt() +
                    " · " + moneda, color = Suave43, fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
            }
            Boton43("DETENER SIMULACIÓN") {
                iniciada = false; resultado = null; aviso = ""
            }
        }
    }
}
