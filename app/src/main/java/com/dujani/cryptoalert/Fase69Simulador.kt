// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
object Fase69SimCore {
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
                fontSize = Fase69SimCore.tamanoPrincipal69.sp,
                fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(cantidad, color = color,
                fontSize = Fase69SimCore.tamanoDescripcion69.sp,
                fontWeight = FontWeight.Bold, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Grafico de velas con marco de cobre, rejilla, velas
 *  verdes/rojas con mecha y linea de media cobre, como la
 *  segunda imagen de Dujani. Datos reales del activo. */
@Composable
private fun GraficoVelasCobre69(velas: List<Vela>, tiempo: String,
                                alCambiarTiempo: (String) -> Unit) {
    Box(Modifier.fillMaxWidth().clip(forma42)
        .background(Brush.verticalGradient(listOf(
            Color(0xFF000000), Color(0xFF000000), Color(0xFF000000))))
        .border(2.dp, Brush.verticalGradient(listOf(
            Color(0xFFB46A28), Color(0xFF000000), Color(0xFF000000))), forma42)
        .padding(horizontal = 10.dp).rellenoContorno69(10f)) {
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Fase69SimCore.tiempos69.forEach { t ->
                    Chip43(t, elegido = t == tiempo, tamanoSp = 11,
                        modifier = Modifier.weight(1f)) { alCambiarTiempo(t) }
                }
            }
            Spacer(Modifier.height(8.dp))
            if (velas.size < 2) {
                Text("SIN VELAS REALES TODAVÍA PARA ESTE ACTIVO",
                    color = Suave43, fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 30.dp))
            } else {
                Canvas(Modifier.fillMaxWidth().height(210.dp)) {
                    val datos = velas.takeLast(36)
                    val maximo = datos.maxOf { it.maximo }
                    val minimo = datos.minOf { it.minimo }
                    val rango = (maximo - minimo).takeIf { it > 0 } ?: 1.0
                    fun y(v: Double) =
                        (size.height - ((v - minimo) / rango * size.height).toFloat())
                    // Rejilla tenue como la imagen.
                    for (i in 0..5) drawLine(Color(0xFF8A5A2A).copy(alpha = .22f),
                        Offset(0f, size.height * i / 5f),
                        Offset(size.width, size.height * i / 5f), 1f)
                    for (i in 0..7) drawLine(Color(0xFF8A5A2A).copy(alpha = .16f),
                        Offset(size.width * i / 7f, 0f),
                        Offset(size.width * i / 7f, size.height), 1f)
                    val paso = size.width / datos.size
                    val ancho = paso * 0.58f
                    // Linea de media cobre bajo las velas.
                    val media = Path()
                    datos.forEachIndexed { i, v ->
                        val ventana = datos.subList(maxOf(0, i - 6), i + 1)
                        val m = ventana.map { it.cierre }.average()
                        val x = paso * i + paso / 2f
                        if (i == 0) media.moveTo(x, y(m)) else media.lineTo(x, y(m))
                    }
                    drawPath(media, Color(0xFFD98A4A),
                        style = Stroke(width = 2.6f))
                    datos.forEachIndexed { i, v ->
                        val alcista = v.cierre >= v.apertura
                        val color = if (alcista) Color(0xFF2ED573)
                            else Color(0xFFE63B3B)
                        val cx = paso * i + paso / 2f
                        drawLine(color, Offset(cx, y(v.maximo)),
                            Offset(cx, y(v.minimo)), 2f)
                        val arriba = y(maxOf(v.apertura, v.cierre))
                        val abajo = y(minOf(v.apertura, v.cierre))
                        drawRect(Brush.horizontalGradient(listOf(
                            color.copy(alpha = .55f), color,
                            Color.White.copy(alpha = .35f), color)),
                            topLeft = Offset(cx - ancho / 2f, arriba),
                            size = Size(ancho, maxOf(3f, abajo - arriba)))
                        drawRect(color, topLeft = Offset(cx - ancho / 2f, arriba),
                            size = Size(ancho, maxOf(3f, abajo - arriba)),
                            style = Stroke(width = 1.4f))
                    }
                }
            }
        }
    }
}

@Composable
fun Simulador69(state: UiState, vm: CryptoViewModel, nav: Nav43,
                defInicial: AssetDef) {
    var elegido by remember { mutableStateOf(defInicial) }
    var verLista by remember { mutableStateOf(false) }
    var busqueda by remember { mutableStateOf("") }
    var mercadoFiltro by remember { mutableStateOf("") }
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
    val universo = remember {
        (Mercados54.lista.flatMap { m -> m.activos.map { m.titulo to it } } +
            ACTIVOS.map { it.categoria.name to it })
            .distinctBy { it.second.id }
    }
    Cuerpo43 {
        Placa43(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoActivo43(def.simbolo, 52); Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(def.simbolo + " · " + def.nombre, color = Crema42,
                        fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("SIMULACIÓN SIN DINERO REAL · MONEDA $moneda",
                        color = Suave43, fontSize = 12.sp)
                }
                Text(precio43(def, q), color = Crema42, fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold)
            }
        }
        Chip43(if (verLista) "CERRAR LISTA DE ACTIVOS"
               else "ELEGIR ACTIVO DE TODOS LOS MERCADOS",
            elegido = verLista, modifier = Modifier.fillMaxWidth()) {
            verLista = !verLista }
        if (verLista) {
            Buscador43(busqueda, "BUSCAR ACTIVO, EMPRESA, DIVISA…") {
                busqueda = it }
            Mercados54.lista.map { it.titulo }.chunked(4).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    fila.forEach { titulo ->
                        Chip43(titulo, elegido = mercadoFiltro == titulo,
                            tamanoSp = 10, modifier = Modifier.weight(1f)) {
                            mercadoFiltro =
                                if (mercadoFiltro == titulo) "" else titulo }
                    }
                    repeat(4 - fila.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            val filtrados = universo.filter { (mercado, d) ->
                (mercadoFiltro.isEmpty() || mercado == mercadoFiltro) &&
                (busqueda.isBlank() ||
                    d.simbolo.contains(busqueda, true) ||
                    d.nombre.contains(busqueda, true) ||
                    mercado.contains(busqueda, true))
            }
            Text("${filtrados.size} ACTIVOS DE TODOS LOS MERCADOS",
                color = Suave43, fontSize = 11.sp)
            Column(Modifier.heightIn(max = 430.dp)
                .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(7.dp)) {
                filtrados.forEach { (mercado, d) ->
                    Placa43(Modifier.fillMaxWidth(), alTocar = {
                        elegido = d; verLista = false; iniciada = false
                        resultado = null; aviso = ""
                        vm.cargarMercado54(listOf(d))
                    }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoActivo43(d.simbolo, 42)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(d.simbolo + " · " + d.nombre,
                                    color = Crema42, fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                                Text(mercado, color = Suave43, fontSize = 11.sp)
                            }
                            Text(precio43(d, state.quotes[d.id]),
                                color = Crema42, fontSize = 13.sp,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            DatoSim69("CAPITAL", Moneda56.formatoDinero(capital.toDouble(), 2),
                modifier = Modifier.weight(1f))
            DatoSim69("ENTRADA", senal?.let {
                Moneda56.formatoDinero(it.entrada, Fase63Core.decimales63(it.entrada))
            } ?: "SIN DATO", modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            DatoSim69("OBJETIVO", senal?.let {
                Moneda56.formatoDinero(it.objetivo, Fase63Core.decimales63(it.objetivo))
            } ?: "SIN DATO", Verde43, Modifier.weight(1f))
            DatoSim69("STOP", senal?.let {
                Moneda56.formatoDinero(it.stopLoss, Fase63Core.decimales63(it.stopLoss))
            } ?: "SIN DATO", Rojo43, Modifier.weight(1f))
        }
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
        Grafico43(cierres43(state, def.id), velas = true, def = def, precioActual = q?.precio)
        if (aviso.isNotBlank()) SinDato43(aviso)
        resultado?.let { r ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                DatoSim69("MEDIANA", Moneda56.formatoDinero(
                    Fase69SimCore.valorConApalancamiento69(
                        capital.toDouble(), r.retornoNeutralPct,
                        apalancamiento.toInt()), 2),
                    Verde43, Modifier.weight(1f))
                DatoSim69("PEOR VENTANA", Moneda56.formatoDinero(
                    Fase69SimCore.valorConApalancamiento69(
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
                    Fase69SimCore.exposicion69(riesgo.toInt()), 3,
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
