// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.pantallas

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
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
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin
import kotlinx.coroutines.delay

class Nav43(val ir: (String) -> Unit, val abrirActivo: (AssetDef) -> Unit,
            val crearAlerta: (AssetDef) -> Unit, val verExpediente: (String) -> Unit,
            val verAlerta: (Long) -> Unit)

fun sol43() = AssetDef("sol", "SOL", "SOLANA", Categoria.CRIPTO, "Kraken", "SOL", 2, "USD")

/**
 * Fase 93: ENTRADA, OBJETIVO y STOP de la Senal Destacada
 * sin contorno, no parecen botones: solo letras con su
 * cantidad, mismo diseno, colores y acomodo, sin quitar
 * ninguna informacion.
 */
@Composable
fun DatoSinContorno93(etiqueta: String, valor: String,
                      color: Color, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Etiqueta43(etiqueta, Suave43, 15)
        Text(valor.uppercase(), color = color, fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold, maxLines = 1,
            softWrap = false, overflow = TextOverflow.Ellipsis)
    }
}

@Composable fun P001(state: UiState, nav: Nav43, vm: CryptoViewModel? = null) {
    // Fase 78: cotizaciones reales de todo el mercado para que
    // compitan las 10 senales mas fuertes, refresco cada minuto.
    LaunchedEffect(vm) {
        while (true) {
            vm?.cargarMercado54(Mercados54.lista.flatMap { it.activos })
            delay(60_000L)
        }
    }
    val miedo = state.miedoCodicia
    var verGraficoMiedo by remember { mutableStateOf(false) }
    // Fase 119: por defecto el ano completo, meses
    // enero a diciembre bajo la grafica de miedo/codicia.
    var temporalidadMiedo by remember { mutableStateOf("12MESES") }
    // Fase 120: deslizar izquierda/derecha alterna entre
    // alternative.me tal cual y el calculo propio FENXI,
    // mismo formato, declarado y sin mezclarlos. Fase 145:
    // su cadencia es la temporalidad de las graficas.
    var miedoPropio120 by remember { mutableStateOf(false) }
    val contexto120 = LocalContext.current
    val prefs120 = remember { contexto120.getSharedPreferences(
        "miedo_propio120", android.content.Context.MODE_PRIVATE) }
    var historialPropio120 by remember { mutableStateOf(
        MiedoPropio120.decodificarHistorial(
            prefs120.getString("historial", "") ?: "")) }
    var resultadoPropio120 by remember {
        mutableStateOf<MiedoPropio120.Resultado?>(null) }
    // Fase 145: el calculo propio se analiza con la
    // misma temporalidad que se le puso a las graficas
    // (eleccion unica y persistente de la fase 143, se
    // elige aqui o en la grafica y manda en los dos),
    // ya no fijo cada hora. Se recalcula al entrar en
    // cada cubeta de esa temporalidad; la primera vez
    // tambien al llegar las primeras cotizaciones y
    // expedientes reales, sin inventar.
    val temporalidad145 =
        TemporalidadPersistente143.actual
    var ahora145 by remember {
        mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(temporalidad145) {
        while (true) {
            ahora145 = System.currentTimeMillis()
            delay(CalculoPropio145.esperaMs(
                ahora145, temporalidad145))
        }
    }
    val cubeta145 = CalculoPropio145.claveCubeta(
        ahora145, temporalidad145)
    LaunchedEffect(cubeta145, temporalidad145,
        state.quotes.isNotEmpty(),
        state.expedientes.isNotEmpty()) {
        if (state.quotes.isEmpty()) return@LaunchedEffect
        val pesos = MiedoPropio120.decodificarPesos(
            prefs120.getString("pesos", "") ?: "")
        val dominancia = withContext(Dispatchers.IO) {
            MiedoPropio120.descargarDominanciaTodo147() }
        val tendencias = withContext(Dispatchers.IO) {
            MiedoPropio120.descargarTendencias() }
        val resultado = withContext(Dispatchers.Default) {
            MiedoPropio120.calcular(state, null,
                tendencias, pesos,
                temporalidad = temporalidad145,
                dominanciaTodo = dominancia) }
        resultadoPropio120 = resultado
        val valor = resultado.valor
        if (valor != null) {
            val anteriorCubeta = prefs120.getString(
                "cubeta145", "") ?: ""
            if (anteriorCubeta != cubeta145) {
                // Aprendizaje: peso segun acierto del voto
                // anterior frente al movimiento real de BTC.
                val precioAntes = prefs120.getFloat(
                    "btc_antes", 0f).toDouble()
                val precioAhora = state.quotes["btc"]?.precio ?: 0.0
                val componentesAntes = prefs120.getString(
                    "componentes", "") ?: ""
                if (precioAntes > 0 && precioAhora > 0 &&
                    componentesAntes.isNotBlank()) {
                    val previo = MiedoPropio120.Resultado(null, "",
                        0L, componentesAntes.split(";")
                            .mapNotNull { parte ->
                                val kv = parte.split("=")
                                if (kv.size != 2) null else
                                    kv[1].toDoubleOrNull()?.let {
                                        MiedoPropio120.Componente(
                                            kv[0], it, "") }
                            })
                    val nuevosPesos = MiedoPropio120.aprender(
                        pesos, previo, precioAntes, precioAhora)
                    prefs120.edit().putString("pesos",
                        MiedoPropio120.codificarPesos(nuevosPesos))
                        .apply()
                }
                val nuevoHistorial = (historialPropio120 +
                    (resultado.calculadoEn to valor))
                    .takeLast(24 * 366)
                historialPropio120 = nuevoHistorial
                prefs120.edit()
                    .putString("cubeta145", cubeta145)
                    .putFloat("btc_antes", precioAhora.toFloat())
                    .putString("componentes",
                        resultado.componentes
                            .filter { it.valor != null }
                            .joinToString(";") {
                                it.nombre + "=" + it.valor })
                    .putString("historial",
                        MiedoPropio120.codificarHistorial(
                            nuevoHistorial))
                    .apply()
            }
        }
    }
    Cuerpo43 {
        // Tocar alterna velocimetro / grafico, misma altura
        // (158) y misma informacion debajo.
        Placa43(Modifier.fillMaxWidth(),
            alTocar = { verGraficoMiedo = !verGraficoMiedo }) {
            Column(Modifier.pointerInput(Unit) {
                var arrastre = 0f
                detectHorizontalDragGestures(
                    onDragStart = { arrastre = 0f },
                    onHorizontalDrag = { cambio, delta ->
                        arrastre += delta; cambio.consume() },
                    onDragEnd = {
                        if (arrastre < -70f) miedoPropio120 = true
                        else if (arrastre > 70f)
                            miedoPropio120 = false
                    })
            }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Etiqueta43("MIEDO / CODICIA")
                Spacer(Modifier.weight(1f))
                if (!verGraficoMiedo) Text(
                    if (miedoPropio120)
                        "CÁLCULO PROPIO FĒNXĪ · DESLIZA"
                    else "ÍNDICE DE SENTIMIENTO · TOCA",
                    color = Suave43, fontSize = 11.sp)
            }
            Row(horizontalArrangement =
                Arrangement.spacedBy(4.dp)) {
                Chip43("ALTERNATIVE.ME",
                    elegido = !miedoPropio120,
                    modifier = Modifier.weight(1f),
                    tamanoSp = 10) { miedoPropio120 = false }
                Chip43("CÁLCULO PROPIO FĒNXĪ",
                    elegido = miedoPropio120,
                    modifier = Modifier.weight(1f),
                    tamanoSp = 10) { miedoPropio120 = true }
            }
            // Fase 147: temporalidad arriba, justo abajo
            // de ALTERNATIVE.ME / CALCULO PROPIO, botones
            // pequenos ajustados al tamano de su texto
            // (15S, 30S...) con la letra legible, no
            // botones grandes con numeros chiquitos.
            if (miedoPropio120) {
                GraficosVelas.temporalidades.chunked(6)
                    .forEach { fila ->
                        Row(horizontalArrangement =
                            Arrangement.spacedBy(4.dp,
                                Alignment.CenterHorizontally),
                            modifier = Modifier.fillMaxWidth()) {
                            fila.forEach { t ->
                                Chip43(t,
                                    elegido =
                                        temporalidad145 == t,
                                    tamanoSp = 12,
                                    altoDp147 = 28f) {
                                    TemporalidadPersistente143
                                        .elegir(contexto120, t) }
                            }
                        }
                    }
            }
            // Fase 96: botones de temporalidad de la imagen
            // en dos filas de cinco, mismo diseno industrial.
            if (verGraficoMiedo) {
                MiedoGrafico90.temporalidades.chunked(5)
                    .forEach { fila ->
                        Row(horizontalArrangement =
                            Arrangement.spacedBy(4.dp)) {
                            fila.forEach { t ->
                                Chip43(t,
                                    elegido =
                                        temporalidadMiedo == t,
                                    modifier =
                                        Modifier.weight(1f),
                                    tamanoSp = 10) {
                                    temporalidadMiedo = t }
                            }
                        }
                    }
            }
            // Alternar misma altura (158) y misma
            // informacion: numero, clasificacion (MIEDO
            // EXTREMO...), indice actualizado y ayer, en
            // velocimetro y en grafica de velas.
            if (!miedoPropio120) {
                // alternative.me tal cual, sin cambiarlo.
                if (verGraficoMiedo)
                    GraficoMiedo90(temporalidadMiedo, 158)
                else Medidor43(miedo?.valor ?: puntuacion43(state),
                    miedo?.clasificacion
                        ?: "SIN DATO DE ALTERNATIVE.ME", alto = 158)
                if (verGraficoMiedo) Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()) {
                    Text(miedo?.valor?.toString() ?: "SIN DATO",
                        color = if (miedo == null) Rojo43
                            else colorMiedo49(miedo.valor),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(10.dp))
                    Text((miedo?.clasificacion
                        ?: "SIN DATO DE ALTERNATIVE.ME").uppercase(),
                        color = if (miedo == null) Rojo43
                            else colorMiedo49(miedo.valor),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
                Row { Text(if (miedo != null) "ACTUALIZADO · DATO ${hora43(miedo.datoEn)} CDMX"
                     else "SIN DATO: NO SE INVENTA EL ÍNDICE",
                    color = Suave43, fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                    Text("ACTUALIZACIÓN DIARIA", color = Suave43, fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                    Text(if (miedo != null) "AYER ${miedo.valorAyer}" else "",
                        color = Ambar41, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            } else {
                // Calculo propio: mismo formato, declarado.
                val propio = resultadoPropio120
                if (verGraficoMiedo) GraficoMiedoPropio120(
                    historialPropio120, temporalidadMiedo, 158)
                else Medidor43(propio?.valor ?: 50,
                    propio?.clasificacion
                        ?: "CALCULANDO PROPIO…", alto = 158)
                if (verGraficoMiedo) Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()) {
                    Text(propio?.valor?.toString() ?: "SIN DATO",
                        color = if (propio?.valor == null) Rojo43
                            else colorMiedo49(propio.valor),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(10.dp))
                    Text((propio?.clasificacion
                        ?: "SIN DATO PROPIO").uppercase(),
                        color = if (propio?.valor == null) Rojo43
                            else colorMiedo49(propio.valor),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
                Row { Text(if (propio != null)
                        "CÁLCULO PROPIO FĒNXĪ · ${hora43(propio.calculadoEn)} CDMX"
                     else "CÁLCULO PROPIO FĒNXĪ · CALCULANDO…",
                    color = Suave43, fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                    Text(CalculoPropio145.etiqueta(temporalidad145),
                        color = Suave43, fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                    Text(historialPropio120.getOrNull(
                        historialPropio120.size - 2)?.let {
                            "ANTES ${it.second}" } ?: "",
                        color = Ambar41, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold) }
                // Fase 147: el selector de temporalidad
                // vive arriba, abajo de ALTERNATIVE.ME /
                // CALCULO PROPIO (ver arriba).
                // Fase 144: en lugar de las letras de la
                // derecha, barra de progreso con el mismo
                // diseno segmentado y grosor unificado de
                // las barras de colores bajo las graficas.
                propio?.componentes?.forEach { c ->
                    Row(verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                            .padding(vertical = 2.dp)) {
                        Text(c.nombre, color = Suave43,
                            fontSize = 11.sp,
                            modifier = Modifier.width(118.dp),
                            maxLines = 1)
                        // Fase 147: sin numeros a la derecha
                        // ni texto SIN DATO; la barra se
                        // mueve a la derecha ocupando todo
                        // el espacio y sin dato queda sin
                        // color, solo su contorno.
                        Box(Modifier.weight(1f)) {
                            Barra43(
                                ((c.valor ?: 0.0) / 100.0)
                                    .toFloat(),
                                if (c.valor == null)
                                    Color.Transparent
                                else colorMiedo49(
                                    c.valor.toInt()),
                                alto = GROSOR_BARRA103)
                        }
                    }
                }
            }
        } }
        // Fase 63: las tres tarjetas rotan cada 10 segundos por
        // todos los mercados seguidos con cotizacion real.
        val pool62 = (listOf(ACTIVOS[0], ACTIVOS[1], sol43()) +
            activos43(state)).distinctBy { it.id }
            .filter { state.quotes.containsKey(it.id) }
            .ifEmpty { listOf(ACTIVOS[0], ACTIVOS[1], sol43()) }
        // Fase 63: orden aleatorio por todo el mercado seguido
        // (S&P 500, NVDA, oro, divisas...), no solo cripto: se
        // baraja el pool y al agotarse se vuelve a barajar.
        var orden63 by remember(pool62.map { it.id }) {
            mutableStateOf(pool62.shuffled()) }
        var desplazamiento62 by remember { mutableIntStateOf(0) }
        LaunchedEffect(pool62.size) {
            while (pool62.size > 3) {
                delay(MayusculasCore.rotacionTarjetasMs)
                val siguiente = desplazamiento62 + 3
                if (siguiente >= pool62.size) {
                    orden63 = pool62.shuffled()
                    desplazamiento62 = 0
                } else desplazamiento62 = siguiente
            }
        }
        val tarjetas62 = (0 until 3).map {
            orden63[(desplazamiento62 + it) % orden63.size] }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            tarjetas62.forEach { def ->
                val q = state.quotes[def.id]
                // Fase 58: tarjetas iguales (misma altura) y
                // precio con letra menor para que no se corte.
                Placa43(Modifier.weight(1f).height(150.dp),
                    alTocar = { nav.abrirActivo(def) }) {
                    // Fase 85: icono pegado a la izquierda, fijo
                    // sin moverse en las 3 tarjetas y en cada
                    // rotacion; a la derecha, centrado en medio:
                    // palabra a la altura de la mitad del icono,
                    // subtitulo bajo la palabra, cantidad bajo el
                    // subtitulo y porcentaje bajo la cantidad.
                    // Uniforme en las 3.
                    Column(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth()) {
                        IconoActivo43(def.simbolo, 40)
                        Column(Modifier.weight(1f),
                            horizontalAlignment =
                                Alignment.CenterHorizontally) {
                            Spacer(Modifier.height(10.dp))
                            Text(def.simbolo, color = Crema42,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                textAlign = androidx.compose.ui.text
                                    .style.TextAlign.Center)
                            Text(def.nombre.uppercase(),
                                color = Suave43, fontSize = 10.sp,
                                maxLines = 1,
                                textAlign = androidx.compose.ui.text
                                    .style.TextAlign.Center)
                            Text(precio43(def, q), color = Crema42,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                textAlign = androidx.compose.ui.text
                                    .style.TextAlign.Center)
                            Text(q?.let {
                                    formatoVariacion(it.variacion24h) }
                                    ?: "SIN DATO",
                                color = if ((q?.variacion24h ?: 0.0)
                                    >= 0) Verde43 else Rojo43,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                textAlign = androidx.compose.ui.text
                                    .style.TextAlign.Center)
                        }
                    }
                    Spark43(q?.serie ?: emptyList(),
                        (q?.variacion24h ?: 0.0) >= 0,
                        Modifier.fillMaxWidth(),
                        precioActual = q?.precio)
                    }
                }
            }
        }
        // Fase 56: la destacada es la senal mas fuerte entre todos
        // los activos seguidos y cambia sola con los datos reales.
        // Fase 78: las 10 mas fuertes de todo el mercado con
        // cotizacion real rotan cada 10 segundos.
        // Fase 92: senales en segundo plano con cache; solo
        // recalcula cuando cambian las cotizaciones.
        val claveSenal92 = "senal|" + state.quotes.size + "|" +
            (state.quotes.values.maxOfOrNull { it.actualizadoEn } ?: 0L) +
            "|" + state.quotes.values.sumOf {
                (it.precio * 1000).toLong() }
        val top78 = calculoSegundoPlano92(claveSenal92,
            emptyList<Pair<AssetDef, SenalIA39>>()) {
            SenalDestacadaCore.top20_85(
                SelectorMercadoCore.universo71().map { it.second } +
                    activos43(state), state.quotes) }
        var paso78 by remember { mutableIntStateOf(0) }
        LaunchedEffect(top78.size) {
            while (top78.size > 1) {
                delay(SenalDestacadaCore.rotacionMs78); paso78++
            }
        }
        val destacada = top78.getOrNull(
            SenalDestacadaCore.indiceRotacion78(paso78, top78.size))
        val defSenal = destacada?.first ?: ACTIVOS[0]
        val senal = destacada?.second
        // Senal destacada: mismo diseno, informacion y
        // acomodo que la tarjeta de Oportunidad (P027).
        Placa43(Modifier.fillMaxWidth(), alTocar = { nav.abrirActivo(defSenal) }) { Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Psychology, null,
                    tint = Color(0xFF38BDF8))
                Spacer(Modifier.width(8.dp))
                Etiqueta43("SEÑAL DESTACADA IA",
                    Color(0xFF38BDF8), 15)
                Spacer(Modifier.weight(1f))
                Text("IA CALIBRADA", color = Color(0xFF38BDF8),
                    fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp)
            }
            if (senal == null) {
                Text("SIN COTIZACIONES PARA CALCULAR LA SEÑAL MÁS FUERTE",
                    color = Crema42, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            } else {
                val confianzaCal = confianzaCalibrada56(
                    senal.confianza, casos43(state))
                val riesgoSenal = (100 - senal.confianza)
                    .coerceIn(0, 100)
                val pos85 = SenalDestacadaCore
                    .indiceRotacion78(paso78, top78.size) / 2 + 1
                Spacer(Modifier.height(7.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("$pos85", color = Ambar41, fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(9.dp))
                    IconoActivo43(defSenal.simbolo, 48)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${defSenal.simbolo}/USDT", color = Crema42,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text(defSenal.nombre.uppercase() + " · " +
                            precio43(defSenal, state.quotes[defSenal.id]) +
                            " · " + formatoVariacion(senal.variacion24h),
                            color = Suave43, fontSize = 13.sp, maxLines = 1)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("$confianzaCal%",
                            color = if (senal.alcista) Verde43 else Rojo43,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text("CONFIANZA", color = Suave43, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(7.dp))
                Text("CONFIANZA $confianzaCal % · " +
                    if (senal.alcista) "▲ ALCISTA" else "▼ BAJISTA",
                    color = if (senal.alcista) Verde43 else Rojo43,
                    fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
                Barra43(confianzaCal / 100f,
                    if (senal.alcista) Verde43 else Rojo43)
                Text("Riesgo $riesgoSenal/100 · hipótesis con invalidación, no recomendación",
                    color = Suave43, fontSize = 11.sp)
                Text("$pos85 DE 10 " + if (senal.alcista)
                        "MÁS FUERTES" else "MÁS DÉBILES" +
                    " · ROTA CADA 10 S",
                    color = if (senal.alcista) Verde43 else Rojo43,
                    fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(7.dp))
                Chip43(if (senal.alcista) "↑ COMPRA / LARGO"
                    else "↓ VENTA / CORTO", elegido = false,
                    color = if (senal.alcista) Verde43 else Rojo43,
                    modifier = Modifier.fillMaxWidth()) {
                    nav.abrirActivo(defSenal) }
                Spacer(Modifier.height(7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    DatoSinContorno93("ENTRAR",
                        formatoPrecio(senal.entrada,
                            MayusculasCore.decimales63(senal.entrada)),
                        Crema42, Modifier.weight(1f))
                    DatoSinContorno93("COBRAR GANANCIA",
                        formatoPrecio(senal.objetivo,
                            MayusculasCore.decimales63(senal.objetivo)) +
                            " " + "%+.2f %%".format(
                                (senal.objetivo - senal.entrada) /
                                    senal.entrada * 100),
                        Verde43, Modifier.weight(1f))
                    DatoSinContorno93("CORTAR PÉRDIDA",
                        formatoPrecio(senal.stopLoss,
                            MayusculasCore.decimales63(senal.stopLoss)) +
                            " " + "%+.2f %%".format(
                                (senal.stopLoss - senal.entrada) /
                                    senal.entrada * 100),
                        Rojo43, Modifier.weight(1f))
                }
                Spacer(Modifier.height(7.dp))
                // Fase 149: maquina del tiempo en la tarjeta
                // de Senales, con el mismo plan de arriba y
                // la temporalidad elegida.
                PanelMaquinaTiempo149(state, defSenal,
                    completo = false)
                // Fase 159: sin panel Plan de salida y
                // temporizador separado en Inicio; eso
                // vive dentro de ANACRONIA arriba.
                Spacer(Modifier.height(7.dp))
                Text("FUERZA " + senal.fuerzaEtiqueta + " · " +
                    senal.fuerza + " % · " +
                    if (senal.alcista) "ALCISTA" else "BAJISTA",
                    color = if (senal.alcista) Verde43 else Rojo43,
                    fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
                Barra43(senal.fuerza / 100f,
                    if (senal.alcista) Verde43 else Rojo43)
            }
        } }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Etiqueta43("ALERTAS RECIENTES", Ambar41, 13)
            Spacer(Modifier.weight(1f))
            Text("VER TODAS ›", color = Suave43, fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(forma42Chica)
                    .background(Color.Transparent)
                    .clickable { nav.ir("006") }
                    .padding(horizontal = 8.dp, vertical = 4.dp))
        }
        if (state.alertas.isEmpty()) SinDato43("SIN ALERTAS DISPARADAS TODAVÍA. CREA UNA REGLA Y LA VIGILANCIA REAL LA EVALUARÁ.")
        state.alertas.distinctBy { it.descripcion + "|" + it.puntuacion }
            .take(3).forEach { a ->
            val def = def43(state, a.assetId)
            Fila43(Icons.Filled.NotificationsActive, "${def.simbolo} · ${a.descripcion}",
                hora43(a.disparadaEn) + " CDMX · " + a.nivel,
                "${a.puntuacion}/100", if (a.puntuacion >= 75) Rojo43 else Ambar41,
                alTocar = { nav.verAlerta(a.id) })
        }
        Boton43("VER RADAR") { nav.ir("002") }
            Submenu46("001", nav)
    }
}

@Composable fun P002(state: UiState, nav: Nav43, vm: CryptoViewModel? = null) {
    val conDato = activos43(state).mapNotNull { state.quotes[it.id] }
    val verdes = conDato.count { it.variacion24h >= 0 }
    Cuerpo43 {
        // Fase 53: mismo diseno de radar que Contagio.
        PanelRadar51(state, "RADAR EN VIVO",
            if (state.wsConectado) "● EN VIVO" else "○ SONDEO",
            if (state.wsConectado) Verde43 else Ambar41, vm = vm)
        // Fase 85 tarjetas radar: titulo en tamano de letra
        // principal y numero como descripcion debajo. Miedo en
        // rojo con cuantas en rojo arriba; Codicia solo cuantas
        // en verde. Volumen medio en porcentaje: poca fuerza en
        // rojo diagonal y fuerza arriba en verde.
        val rojos85 = conDato.count { it.variacion24h < 0 }
        val miedo85 = state.miedoCodicia?.valor
        val vol85 = conDato.mapNotNull { it.volumenRatio }
            .takeIf { it.isNotEmpty() }?.average()
        // Fase 93: tarjetas del radar solo con el numero:
        // sin MIEDO ni EN ROJO, sin EN VERDE (solo 11/14),
        // sin VOLUMEN MEDIO (solo SIN DATO o el porcentaje).
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Placa43(Modifier.weight(1f)) { Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()) {
                val esMiedo = (miedo85 ?: 50) < 50
                val esCodicia = (miedo85 ?: 50) > 50
                Text(miedo85?.toString() ?: "SIN DATO",
                    color = when { esMiedo -> Rojo43
                        esCodicia -> Verde43; else -> Crema42 },
                    fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, softWrap = false)
            } }
            Placa43(Modifier.weight(1f)) { Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()) {
                Text(if (conDato.isEmpty()) "SIN DATO"
                    else "$verdes/${conDato.size}", color = Verde43,
                    fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, softWrap = false)
            } }
            Placa43(Modifier.weight(1f)) { Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()) {
                Text(vol85?.let { "${(it * 100).toInt()}%" } ?: "SIN DATO",
                    color = when { vol85 == null -> Crema42
                        vol85 >= 1.0 -> Verde43; else -> Rojo43 },
                    fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, softWrap = false)
            } }
        }
        Etiqueta43("MOVIMIENTOS DETECTADOS", Ambar41, 13)
        val movs = activos43(state).filter { state.quotes[it.id] != null }
            .sortedByDescending { kotlin.math.abs(state.quotes[it.id]!!.variacion24h) }.take(4)
        if (movs.isEmpty()) SinDato43("SIN COTIZACIONES TODAVÍA: EL RADAR NO INVENTA MOVIMIENTOS.")
        movs.forEach { def -> FilaActivo43(def, state.quotes[def.id]) { nav.abrirActivo(def) } }
        Boton43("ACTIVAR RADAR") { nav.ir("020") }
    }
}

@Composable fun P003(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    var busqueda by remember { mutableStateOf("") }
    var todos by remember { mutableStateOf(false) }
    // Mercados: buscador funcional arriba, VER TODOS debajo
    // del buscador, sin Todos/Favoritos/Ganadores/Perdedores.
    // Lista fija solo 5 alcistas + 5 bajistas; al buscar se
    // filtra todo el universo y VER TODOS despliega todo.
    val universo = (SelectorMercadoCore.universo71()
        .map { it.second } + activos43(state)).distinctBy { it.simbolo.uppercase() }
    val resultados = remember(busqueda, universo.size) {
        if (busqueda.isBlank()) emptyList()
        else universo.filter { def ->
            def.simbolo.contains(busqueda, true) ||
                def.nombre.contains(busqueda, true)
        }
    }
    // Buscador universal: cualquier activo/par/simbolo que no
    // este en el catalogo local (ej. ZEC) se busca al momento
    // en Yahoo Finance y CoinGecko, sin inventar datos.
    var universales by remember { mutableStateOf<List<ItemCatalogo>>(emptyList()) }
    var buscandoUniversal by remember { mutableStateOf(false) }
    LaunchedEffect(busqueda) {
        if (busqueda.trim().length < 2) {
            universales = emptyList(); return@LaunchedEffect
        }
        // Fase 92: espera a que deje de teclear y la
        // busqueda anterior se cancela sola al cambiar el
        // texto; su resultado viejo nunca pisa el nuevo.
        kotlinx.coroutines.delay(500)
        buscandoUniversal = true
        universales = try {
            (vm.buscarTradicional(busqueda.trim()) +
                vm.buscarCripto(busqueda.trim()))
                .distinctBy { it.id }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) { emptyList() }
        buscandoUniversal = false
    }
    val externos = universales.filter { item ->
        resultados.none { it.claveFuente == item.claveFuente } }
    // Fase 92: cada resultado del buscador pide precio y
    // variacion reales con fuentes de respaldo en orden
    // (CoinGecko, Yahoo, CoinMarketCap, Binance, Kraken,
    // Twelve Data, Alpha Vantage); no tarjetas SIN DATO
    // sin haber intentado la siguiente fuente.
    var cargandoPrecios92 by remember { mutableStateOf(false) }
    val idsResultados92 = (resultados.map { it.id } +
        externos.map { it.id }).joinToString(",")
    LaunchedEffect(idsResultados92) {
        if (idsResultados92.isBlank()) return@LaunchedEffect
        val defs92 = resultados + externos.take(50).map { it.aDef() }
        val sinDato92 = defs92.filter {
            state.quotes[it.id] == null }
        if (sinDato92.isEmpty()) return@LaunchedEffect
        cargandoPrecios92 = true
        vm.cargarMercado54(sinDato92)
        kotlinx.coroutines.delay(15_000)
        cargandoPrecios92 = false
    }
    Cuerpo43 {
        Buscador43(busqueda, "Buscar activo, par o símbolo…") {
            busqueda = it }
        Boton43(if (todos) "VER SOLO 5 + 5"
            else "VER TODOS LOS MERCADOS") {
            todos = !todos }
        when {
            busqueda.isNotBlank() -> {
                if (buscandoUniversal) Text(
                    "BUSCANDO EN COINGECKO, YAHOO, BINANCE Y KRAKEN…",
                    color = Ambar41, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold)
                if (resultados.isEmpty() && externos.isEmpty() &&
                    !buscandoUniversal) SinDato43(
                    "NINGÚN ACTIVO COINCIDE CON LA BÚSQUEDA.")
                val (resultadosParte, masResultados) =
                    listaPorPartes92(resultados, "buscador|" + busqueda)
                resultadosParte.forEach { def ->
                    key(def.id) {
                        TarjetaMercado97(def, state.quotes[def.id],
                            cargando = cargandoPrecios92) {
                            nav.abrirActivo(def) } } }
                val (externosParte, masExternos) =
                    listaPorPartes92(externos.take(50),
                        "externos|" + busqueda)
                externosParte.forEach { item ->
                    val d = item.aDef()
                    key(d.id) {
                        TarjetaMercado97(d, state.quotes[d.id],
                            cargando = cargandoPrecios92) {
                            nav.abrirActivo(d) } } }
                if (resultadosParte.size < resultados.size)
                    Boton43("VER MÁS RESULTADOS") { masResultados() }
                if (externosParte.size < externos.take(50).size)
                    Boton43("VER MÁS RESULTADOS UNIVERSALES") {
                        masExternos() }
            }
            todos -> {
                val (universoParte, masUniverso) =
                    listaPorPartes92(universo, "todos-mercados", 20)
                universoParte.forEach { def ->
                    key(def.id) {
                        TarjetaMercado97(def, state.quotes[def.id]) {
                            nav.abrirActivo(def) } } }
                if (universoParte.size < universo.size)
                    Boton43("VER MÁS MERCADOS (" +
                        universoParte.size + "/" + universo.size +
                        ")") { masUniverso() }
            }
            else -> ListasAlcistasBajistas88(
                "TODOS LOS MERCADOS", universo,
                state.quotes) { nav.abrirActivo(it) }
        }
        // Fase 123: numero REAL de todos los mercados
        // seguidos (universo completo por lotes y bajo
        // demanda), no solo los 15 seguidos de cerca.
        // Fuentes: conteo por fuente distinta; si alguna
        // no responde se declara cual y por que abajo,
        // sin inventar que responde.
        val fuentes123 = state.estados
            .groupBy { it.nombre }
            .map { (_, lista) ->
                lista.firstOrNull { it.ok } ?: lista.last() }
        val fuentesCaidas123 = fuentes123.filter { !it.ok }
        val conCotizacion123 = universo.count {
            state.quotes[it.id] != null }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("MERCADOS SEGUIDOS", "${universo.size}",
                Modifier.weight(1f))
            Dato43("FUENTES ACTIVAS",
                "${fuentes123.count { it.ok }}/${fuentes123.size}",
                if (fuentesCaidas123.isEmpty()) Verde43
                else Rojo43, Modifier.weight(1f))
        }
        Text(conCotizacion123.toString() +
            " CON COTIZACIÓN REAL DE " + universo.size +
            " MERCADOS SEGUIDOS POR LOTES Y BAJO DEMANDA" +
            " (SEÑAL, NOTICIA, VOLUMEN Y LOS QUE BUSQUES" +
            " O MARQUES); " + activos43(state).size +
            " SEGUIDOS DE CERCA EN PANTALLA",
            color = Suave43, fontSize = 11.sp,
            fontWeight = FontWeight.Bold)
        if (fuentesCaidas123.isNotEmpty()) Text(
            "SIN RESPUESTA: " + fuentesCaidas123.joinToString(
                " · ") { it.nombre.removePrefix("RSS ") +
                " (" + it.detalle.removePrefix("Error: ") +
                ")" },
            color = Rojo43, fontSize = 11.sp,
            fontWeight = FontWeight.Bold)
        // Fase 153: escaner de los tres setups con
        // nombre propio sobre todo el mercado por lotes,
        // lista de candidatos del dia en Mercado con el
        // mismo estado compartido que en Senales.
        PanelEscaner153(state, nav)
        Submenu46("003", nav)
    }
}

@Composable fun P004(state: UiState, vm: CryptoViewModel, nav: Nav43, def: AssetDef, cambiar: (AssetDef) -> Unit) {
    val q = state.quotes[def.id]
    val serie = cierres43(state, def.id)
    val rsiValor = rsi(serie)
    // Fase 119: al cambiar de mercado en el detalle, el
    // desplazamiento vuelve arriba (selector y grafica
    // primero) y el panel Analisis IA/resumen noticia del
    // selector ya no se encima antes de la grafica: ese
    // analisis ya va debajo de la grafica en esta pantalla.
    key(def.id) { Cuerpo43 {
        SelectorMercado71(state, vm, def, cambiar, precio43(def, q), "/USDT", mostrarInfo = false)
        // Fase 83: fuera el apartado de en medio (simbolo/precio
        // repetido) entre el selector y la grafica; el selector
        // ya muestra simbolo, nombre y precio. Dentro del
        // contorno solamente el grafico.
        Placa43(Modifier.fillMaxWidth()) { Column {
            Grafico43(q?.serie?.takeIf { it.size >= 2 } ?: serie,
                velas = true, def = def, precioActual = q?.precio, estado = state)
        } }
        // Fase 82: Analisis IA debajo del grafico pero fuera
        // de su contorno, encima de Max/Min 24H.
        val senal = senalIA39(def, q)
        Placa43(Modifier.fillMaxWidth(), alTocar = { nav.ir("005") }) { Column {
            Row { Icon(Icons.Filled.Psychology, null, tint = Ambar41)
                Spacer(Modifier.width(8.dp)); Etiqueta43("ANÁLISIS IA") }
            Text(senal?.let { resumenSenal43(it) } ?: "Sin cotización para analizar este activo.",
                color = Crema42, fontSize = 15.sp)
            AnalisisIa10_95(state, def)
        } }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("MÁX 24 H", q?.velas?.maxOfOrNull { it.maximo }
                ?.let { formatoPrecio(it, 0) } ?: "SIN DATO", Modifier.weight(1f))
            Dato43("MÍN 24 H", q?.velas?.minOfOrNull { it.minimo }
                ?.let { formatoPrecio(it, 0) } ?: "SIN DATO", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("VOLUMEN", q?.volumenRatio?.let { "x${"%.2f".format(it)}" } ?: "SIN DATO",
                Modifier.weight(1f))
            Dato43("VARIACIÓN 1 H", q?.variacion1h?.let { formatoVariacion(it) }
                ?: "SIN DATO", Modifier.weight(1f))
        }
        PanelIndicadores56(state, def, serie)
        // Fase 158: el apartado Resultados oficiales
        // SEC XBRL completo se quito de Detalle de
        // Activo porque ya esta en Noticias como
        // tarjeta clasificada completa; aqui solo el
        // aviso corto, sin panel, boton ni consenso
        // repetido. El resumen breve SEC/8-K va dentro
        // de Analisis IA en palabras.
        Text("RESULTADOS OFICIALES SEC COMPLETOS EN " +
            "NOTICIAS · RESUMEN BREVE EN ANÁLISIS IA",
            color = Suave43, fontSize = 11.sp)
        Boton43("CREAR ALERTA DE PRECIO") { nav.crearAlerta(def) }
    } }
}

@Composable fun P005(state: UiState, vm: CryptoViewModel, nav: Nav43, def: AssetDef,
                   cambiar: (AssetDef) -> Unit) {
    // Fase 78: en el apartado rotan las 10 mas fuertes cada
    // 10 segundos; si Dujani elige a mano, se respeta su eleccion.
    var manual78 by remember { mutableStateOf(false) }
    LaunchedEffect(vm) {
        vm.cargarMercado54(Mercados54.lista.flatMap { it.activos })
    }
    val top78 = remember(state.quotes) {
        SenalDestacadaCore.top20_85(
            SelectorMercadoCore.universo71().map { it.second } +
                activos43(state), state.quotes) }
    var paso78 by remember { mutableIntStateOf(0) }
    LaunchedEffect(top78.map { it.first.id }, manual78) {
        while (!manual78 && top78.size > 1) {
            delay(SenalDestacadaCore.rotacionMs78); paso78++
            cambiar(top78[SenalDestacadaCore.indiceRotacion78(paso78, top78.size)].first)
        }
    }
    val q = state.quotes[def.id]
    val senal = senalIA39(def, q)
    Cuerpo43 {
        // Fase 119: sin panel encimado antes de la grafica.
        SelectorMercado71(state, vm, def, { manual78 = true; cambiar(it) }, precio43(def, q), "/USDT", mostrarInfo = false)
        // Fase 93: boton arriba en su contorno (selector)
        // y grafica debajo en contorno separado; el chip
        // alcista/bajista queda fuera de la grafica.
        Chip43(senal?.let { if (it.alcista) "ALCISTA" else "BAJISTA" } ?: "SIN DATOS", elegido = senal != null)
        Placa43(Modifier.fillMaxWidth()) { Column {
            Grafico43(q?.serie ?: cierres43(state, def.id), velas = true, def = def, precioActual = q?.precio, estado = state)
        } }
        if (senal == null) SinDato43("Sin cotización real de ${def.simbolo}: no se calcula entrada, objetivo ni stop.")
        else {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Dato43("ENTRADA", "${formatoPrecio(senal.entrada, MayusculasCore.decimales63(senal.entrada))}", Modifier.weight(1f))
                Dato43("OBJETIVO", "${formatoPrecio(senal.objetivo, MayusculasCore.decimales63(senal.objetivo))}", Verde43, Modifier.weight(1f))
                Dato43("STOP LOSS", "${formatoPrecio(senal.stopLoss, MayusculasCore.decimales63(senal.stopLoss))}", Rojo43, Modifier.weight(1f))
            }
            // Fase 149: maquina del tiempo completa en
            // Senales con entrada, objetivo y stop reales.
            PanelMaquinaTiempo149(state, def)
            // Fase 152: plan de salida elegible guardado
            // como un solo objeto y temporizador de
            // entrada esperando/disparado/expirado.
            PanelPlan152(state, def)
            // Fase 153: el mismo escaner de setups que
            // en Mercado, mismo estado y cache
            // compartida, tambien en Senales.
            PanelEscaner153(state, nav, enSenales = true)
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Placa43(Modifier.weight(1f)) { Column {
                    Etiqueta43("CONFIANZA IA", Suave43, 10)
                    Text("${senal.confianza}%", color = Crema42, fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Barra43(senal.confianza / 100f)
                } }
                val casos = casosDesdeAlertas(state.alertas, state.seguimientos) { id -> def43(state, id).simbolo }
                val resumen = resumirCasos(casos)
                Placa43(Modifier.weight(1f)) { Column {
                    Etiqueta43("PRECISIÓN MEDIDA", Suave43, 10)
                    Text(resumen.precisionPct?.let { "${it.toInt()}% (${resumen.aciertos}/${resumen.cerrados})" }
                        ?: "sin casos cerrados", color = Crema42, fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Barra43(((resumen.precisionPct ?: 0.0) / 100).toFloat(), Verde43)
                } }
            }
            Placa43(Modifier.fillMaxWidth()) { Column {
                Row { Icon(Icons.Filled.Psychology, null, tint = Ambar41)
                    Spacer(Modifier.width(8.dp)); Etiqueta43("ANÁLISIS") }
                Text(resumenSenal43(senal), color = Crema42, fontSize = 15.sp)
                Text("HIPÓTESIS CON INVALIDACIÓN EN EL STOP; NO ES RECOMENDACIÓN DE COMPRA O VENTA.",
                    color = Suave43, fontSize = 12.sp)
                AnalisisIa10_95(state, def)
            } }
        }
        Boton43("CREAR ALERTA") { nav.crearAlerta(def) }
            Submenu46("005", nav)
    }
}

@Composable fun P006(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    var filtro by remember { mutableStateOf("Todas") }
    var aEliminar59 by remember { mutableStateOf<Regla?>(null) }
    var eliminarTodas62 by remember { mutableStateOf(false) }
    var aEliminarDisparada63 by remember { mutableStateOf<AlertaEntity?>(null) }
    val hoy = state.alertas.count {
        System.currentTimeMillis() - it.disparadaEn < 86_400_000L }
    val reglas = state.reglas.filter { r -> when (filtro) {
        "Activas" -> r.activa; "Pausadas" -> !r.activa
        "Disparadas" -> state.alertas.any { it.reglaId == r.id }
        else -> true } }
    Cuerpo43 {
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("Todas", "Activas", "Disparadas", "Pausadas").forEach { f ->
                Chip43(f, elegido = filtro == f, modifier = Modifier.weight(1f)) { filtro = f }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("ACTIVAS", "${state.reglas.count { it.activa }}", Verde43, Modifier.weight(1f),
                Icons.Filled.NotificationsActive)
            Dato43("HOY", "$hoy", Modifier.weight(1f), Icons.Filled.Today)
            Dato43("CRÍTICAS", "${state.alertas.count { it.nivel == "CRITICO" }}",
                Rojo43, Modifier.weight(1f), Icons.Filled.Warning)
        }
        // Fase 51: la campana cuenta las disparadas; aqui se
        // ven y se tocan para abrir su detalle (008).
        if (RadarSinContornoCore.disparadasVisibles51(filtro) && state.alertas.isNotEmpty()) {
            Etiqueta43("ALERTAS DISPARADAS (${state.alertas.size})", Ambar41, 13)
            state.alertas.distinctBy { it.descripcion + "|" + it.puntuacion }
                .forEach { a ->
                val defA = def43(state, a.assetId)
                Column {
                Fila43(Icons.Filled.NotificationsActive,
                    "${defA.simbolo} · ${a.descripcion}",
                    hora43(a.disparadaEn) + " CDMX · " + a.nivel,
                    "${a.puntuacion}/100",
                    if (a.puntuacion >= 75) Rojo43 else Ambar41,
                    alTocar = { nav.verAlerta(a.id) })
                // Fase 63: ELIMINAR tambien en cada alerta
                // disparada (S&P 500 incluida), con la misma
                // confirmacion industrial que las reglas.
                Chip43("ELIMINAR", color = Rojo43,
                    modifier = Modifier.fillMaxWidth()) {
                    aEliminarDisparada63 = a }
                }
            }
        }
        if (reglas.isEmpty()) SinDato43("SIN REGLAS EN ESTE FILTRO. CREA LA PRIMERA CON NUEVA ALERTA.")
        reglas.forEach { r ->
            val def = def43(state, r.assetId)
            val q = state.quotes[r.assetId]
            Placa43(Modifier.fillMaxWidth()) { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                IconoActivo43(def.simbolo, 50); Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text("${def.simbolo} · ${descripcionRegla43(r)}", color = Crema42,
                        fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(precio43(def, q) + " · " + (q?.let { formatoVariacion(it.variacion24h) } ?: "SIN DATO"),
                        color = Suave43, fontSize = 13.sp)
                }
                Interruptor43(r.activa) { vm.guardarRegla(r.copy(activa = it)) }
                }
                Spacer(Modifier.height(9.dp))
                // Fase 59: boton Eliminar en cada alerta creada;
                // abre confirmacion industrial, no borra directo.
                Chip43("ELIMINAR", color = Rojo43,
                    modifier = Modifier.fillMaxWidth()) { aEliminar59 = r }
            } }
        }
        // Fase 62: eliminar todas las reglas con confirmacion
        // industrial; cancelar las conserva intactas.
        if (state.reglas.isNotEmpty()) Chip43(
            "ELIMINAR TODAS LAS REGLAS (${state.reglas.size})",
            color = Rojo43, modifier = Modifier.fillMaxWidth()) {
            eliminarTodas62 = true }
        Boton43("NUEVA ALERTA") { nav.crearAlerta(ACTIVOS[0]) }
        PanelAvisosExternos98()
        // Fase 111: NOTIFICACION PERSISTENTE visible justo
        // arriba de ALERTAS DE TODO TIPO, como pidio Dujani
        // con sus capturas; antes quedaba al principio y no
        // se veia al llegar a ese apartado.
        PanelSegundoPlano98()
        // Fase 152: planes y temporizadores guardados,
        // el mismo objeto que en Senales.
        PanelPlanesAlertas152(state)
        // Fase 154: alertas del plan completas.
        PanelAlertasPlan154(state)
        PanelAlertas101(state, vm)
        PanelRedes102()
            Submenu46("006", nav)
    }
    aEliminar59?.let { r ->
        val def = def43(state, r.assetId)
        ConfirmacionEliminar59(
            descripcion = "${def.simbolo} · ${descripcionRegla43(r)}",
            alCancelar = { aEliminar59 = null },
            alConfirmar = { vm.borrarRegla(r.id); aEliminar59 = null })
    }
    aEliminarDisparada63?.let { a ->
        val defA = def43(state, a.assetId)
        ConfirmacionEliminar59(
            descripcion = "${defA.simbolo} · ${a.descripcion}",
            alCancelar = { aEliminarDisparada63 = null },
            alConfirmar = {
                vm.borrarAlertaDisparada(a.descripcion, a.puntuacion)
                aEliminarDisparada63 = null })
    }
    if (eliminarTodas62) ConfirmacionEliminar59(
        descripcion = "TODAS LAS REGLAS (${state.reglas.size})",
        alCancelar = { eliminarTodas62 = false },
        alConfirmar = { vm.borrarTodasReglas(); eliminarTodas62 = false })
}

@Composable fun P007(state: UiState, vm: CryptoViewModel, nav: Nav43, def: AssetDef,
                   cambiar: (AssetDef) -> Unit) {
    val q = state.quotes[def.id]
    var condicion by remember(def.id) { mutableStateOf("supera") }
    var confirmacion by remember { mutableStateOf(true) }
    var confianza by remember { mutableFloatStateOf(70f) }
    var push by remember { mutableStateOf(true) }
    var sonido by remember { mutableStateOf(state.ajustes.sonidoAlertas) }
    var vibracion by remember { mutableStateOf(state.ajustes.vibracionAlertas) }
    var guardada by remember { mutableStateOf(false) }
    Cuerpo43 {
        SelectorMercado71(state, vm, def, cambiar, precio43(def, q), "/USDT", mostrarInfo = true)
        
        Etiqueta43("CONDICIÓN", Ambar41, 13)
        val precio = q?.precio ?: 0.0
        listOf(
            Triple("supera", "Precio supera", formatoPrecio(precio * 1.02, 0)),
            Triple("cae", "Precio cae por debajo", formatoPrecio(precio * 0.98, 0)),
            Triple("cambio", "Cambio en 1 h", "±3%")
        ).forEach { (clave, titulo, valor) ->
            Placa43(Modifier.fillMaxWidth(), alTocar = { condicion = clave }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.tamanoContorno69(24).clip(CircleShape)
                        .border(2.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), CircleShape), contentAlignment = Alignment.Center) {
                        if (condicion == clave) Box(Modifier.size(13.dp).clip(CircleShape)
                            .background(Ambar41))
                    }
                    Spacer(Modifier.width(11.dp))
                    Text(titulo, color = Crema42, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f))
                    Chip43(valor, elegido = condicion == clave)
                }
            }
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("CONFIRMACIÓN IA", color = Crema42, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("SOLO AVISA SI LA CONFIANZA SUPERA EL UMBRAL", color = Suave43, fontSize = 12.sp)
                }
                Interruptor43(confirmacion) { confirmacion = it }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("CONFIANZA MÍNIMA", color = Suave43, fontSize = 13.sp,
                    modifier = Modifier.weight(1f))
                Text("${confianza.toInt()}%", color = Ambar41, fontWeight = FontWeight.ExtraBold)
            }
            Deslizador43(confianza, 50f..95f) { confianza = it }
        } }
        Etiqueta43("TIPO DE AVISO", Ambar41, 13)
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            listOf(Triple("Push", push, Icons.Filled.Notifications),
                   Triple("Sonido", sonido, Icons.Filled.VolumeUp),
                   Triple("Vibración", vibracion, Icons.Filled.Vibration)).forEach { (t, activo, icono) ->
                Placa43(Modifier.weight(1f), alTocar = {
                    when (t) { "Push" -> push = !push; "Sonido" -> sonido = !sonido
                        else -> vibracion = !vibracion } }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()) {
                        Icon(icono, null, tint = if (activo) Ambar41 else Suave43)
                        Text(t, color = Crema42, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(if (activo) "ACTIVO" else "apagado",
                            color = if (activo) Verde43 else Suave43, fontSize = 11.sp,
                            fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("REPETIR CADA", "15 min", Modifier.weight(1f))
            Dato43("SILENCIO", "${state.ajustes.enfriamientoDefectoMin} min", Modifier.weight(1f))
        }
        if (guardada) Text("REGLA GUARDADA EN LA VIGILANCIA REAL.", color = Verde43,
            fontWeight = FontWeight.Bold)
        Boton43("GUARDAR REGLA") {
            val regla = when (condicion) {
                "supera" -> Regla(assetId = def.id, tipo = TipoRegla.PRECIO,
                    direccion = Direccion.ENCIMA, umbral = precio * 1.02,
                    enfriamientoMin = state.ajustes.enfriamientoDefectoMin)
                "cae" -> Regla(assetId = def.id, tipo = TipoRegla.PRECIO,
                    direccion = Direccion.DEBAJO, umbral = precio * 0.98,
                    enfriamientoMin = state.ajustes.enfriamientoDefectoMin)
                else -> Regla(assetId = def.id, tipo = TipoRegla.VAR_1H,
                    direccion = Direccion.ENCIMA, umbral = 3.0,
                    enfriamientoMin = state.ajustes.enfriamientoDefectoMin)
            }
            if (precio > 0 || condicion == "cambio") {
                vm.guardarRegla(regla)
                vm.guardarAjustes(state.ajustes.copy(sonidoAlertas = sonido, vibracionAlertas = vibracion))
                guardada = true
            }
        }
    }
}

@Composable fun P008(state: UiState, vm: CryptoViewModel, nav: Nav43, alertaId: Long) {
    val a = state.alertas.firstOrNull { it.id == alertaId } ?: state.alertas.firstOrNull()
    Cuerpo43 {
        if (a == null) {
            SinDato43("SIN ALERTAS DISPARADAS TODAVÍA: AQUÍ VERÁS LA EVIDENCIA CUANDO UNA REGLA SE DISPARE.")
            Boton43("VER SEÑAL") { nav.ir("005") }
            return@Cuerpo43
        }
        val def = def43(state, a.assetId)
        val q = state.quotes[a.assetId]
        val regla = state.reglas.firstOrNull { it.id == a.reglaId }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoActivo43(def.simbolo, 52); Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text("${def.simbolo}/USDT", color = Crema42, fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text(a.descripcion, color = Suave43, fontSize = 13.sp)
                }
                Chip43("DISPARADA", elegido = true, color = Rojo43)
            }
            Spacer(Modifier.height(8.dp))
            Row { Column(Modifier.weight(1f)) {
                    Etiqueta43("PRECIO ACTUAL", Suave43, 10)
                    Text(precio43(def, q), color = Crema42, fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold) }
                Column(horizontalAlignment = Alignment.End) {
                    Etiqueta43("PUNTUACIÓN", Suave43, 10)
                    Text("${a.puntuacion}/100", color = Ambar41, fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold) } }
        } }
        // Fase 93: grafica en contorno separado debajo.
        Placa43(Modifier.fillMaxWidth()) { Column {
            Grafico43(q?.serie ?: cierres43(state, a.assetId), velas = true, def = def, precioActual = q?.precio, estado = state)
            Text("Umbral de la regla marcado por la descripción; fuente ${a.fuente}",
                color = Suave43, fontSize = 11.sp)
        } }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("PRECIO AL DISPARAR", formatoPrecio(a.precio, 0), Modifier.weight(1f))
            Dato43("VARIACIÓN 24 H", formatoVariacion(a.variacion24h),
                if (a.variacion24h >= 0) Verde43 else Rojo43, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("NIVEL", a.nivel, if (a.nivel == "CRITICO") Rojo43 else Ambar41, Modifier.weight(1f))
            Dato43("REGLA", regla?.let { descripcionRegla43(it) } ?: "sin regla",
                Modifier.weight(1f))
        }
        Etiqueta43("HISTORIAL", Ambar41, 13)
        val segs = state.seguimientos.filter { it.alertaId == a.id }
        if (segs.isEmpty()) SinDato43("SEGUIMIENTO PROGRAMADO A +5/15/30/60 MIN, +4 H Y +24 H.")
        segs.take(4).forEach { s ->
            Fila43(Icons.Filled.History, "+${s.minutosObjetivo} min · ${s.estado}",
                s.variacionDesdeAlerta?.let { formatoVariacion(it) } ?: "pendiente",
                s.precio?.let { formatoPrecio(it, 0) } ?: "")
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Icon(Icons.Filled.Psychology, null, tint = Ambar41)
                Spacer(Modifier.width(8.dp)); Etiqueta43("ANÁLISIS IA") }
            Text("DESGLOSE DE PUNTUACIÓN: " + a.desglose.substringAfter("|", a.desglose),
                color = Crema42, fontSize = 14.sp)
            AnalisisIa10_95(state, def)
        } }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Box(Modifier.weight(1f)) { Boton43(if (regla?.activa == true) "Pausar alerta" else "Activar alerta") {
                if (regla != null) vm.guardarRegla(regla.copy(activa = !regla.activa)) } }
            Box(Modifier.weight(1f)) { Boton43("VER SEÑAL") { nav.ir("005") } }
        }
    }
}

@Composable fun P009(state: UiState, nav: Nav43) {
    val comprobados = state.seguimientos.count { it.estado == "COMPROBADO" }
    Cuerpo43 {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("EN SEGUIMIENTO", "${state.alertas.size}", Modifier.weight(1f),
                Icons.Filled.Visibility)
            Dato43("COMPROBADOS", "$comprobados", Verde43, Modifier.weight(1f),
                Icons.Filled.CheckCircle)
            Dato43("REGLAS ACTIVAS", "${state.reglas.count { it.activa }}",
                Modifier.weight(1f), Icons.Filled.NotificationsActive)
        }
        if (state.alertas.isEmpty())
            SinDato43("SIN ALERTAS EN SEGUIMIENTO: AL DISPARARSE UNA REGLA SE MIDE LA REACCIÓN A +5/15/30/60 MIN, +4 H Y +24 H.")
        state.alertas.take(6).forEach { a ->
            val def = def43(state, a.assetId)
            val seg = state.seguimientos.filter { it.alertaId == a.id }
                .maxByOrNull { it.minutosObjetivo }
            val variacion = seg?.variacionDesdeAlerta ?: a.variacion24h
            Placa43(Modifier.fillMaxWidth(), alTocar = { nav.verAlerta(a.id) }) { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoActivo43(def.simbolo, 48); Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${def.simbolo}/USDT", color = Crema42, fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                        Text(a.descripcion, color = Suave43, fontSize = 12.sp, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                    }
                    Spark43(state.quotes[a.assetId]?.serie ?: emptyList(), variacion >= 0,
                        Modifier.width(RadarVerdeCore.anchoSparkFilaDp.dp),
                        precioActual = state.quotes[a.assetId]?.precio)
                    Column(horizontalAlignment = Alignment.End) {
                        Text(formatoVariacion(variacion),
                            color = if (variacion >= 0) Verde43 else Rojo43,
                            fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        Text("CONFIANZA ${a.puntuacion}%", color = Suave43, fontSize = 11.sp,
                            maxLines = 1)
                    }
                }
                Spacer(Modifier.height(7.dp))
                Barra43(a.puntuacion / 100f, if (variacion >= 0) Verde43 else Ambar41)
            } }
        }
        val proxima = state.reglas.filter { it.activa }.firstOrNull()
        Placa43(Modifier.fillMaxWidth()) { Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Schedule, null, tint = Ambar41); Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("PRÓXIMA COMPROBACIÓN", color = Crema42, fontWeight = FontWeight.Bold)
                Text(proxima?.let { descripcionRegla43(it) } ?: "Sin reglas activas",
                    color = Suave43, fontSize = 12.sp)
            }
            Text("SONDEO ${state.ajustes.sondeoSegundos} s", color = Ambar41, fontWeight = FontWeight.Bold)
        } }
        Boton43("AÑADIR A SEGUIMIENTO") { nav.crearAlerta(ACTIVOS[0]) }
    }
}

@Composable fun P010(state: UiState, nav: Nav43) {
    // Fase 65: Noticias universales de todo el mercado. Los
    // botones son la lista de Mercados (diez mercados), mismo
    // diseno Chip43, en lugar de TODO/BTC/ETH/REGULAC/ETF.
    var filtro by remember { mutableStateOf<String?>(null) }
    var verFiltro93 by remember { mutableStateOf(false) }
    // Fase 92: Noticias ordenadas por impacto, calculado en
    // segundo plano con cache; solo recalcula con noticia
    // nueva o al cambiar el filtro de mercado.
    // Fase 162: impacto vivo cada 15 s con datos ya
    // descargados; noticias nuevas cada 60 s por la
    // clave de expedientes; el orden aplicado se
    // congela mientras lee y se reordena al abrir,
    // refrescar o llegar noticia nueva, sin saltos.
    val claveNoticias92 = "noticias162|" +
        (filtro ?: "todo") + "|" +
        (System.currentTimeMillis() / 15_000L) + "|" +
        state.expedientes.size + "|" +
        state.expedientes.joinToString(",") { it.id }
            .hashCode() + "|" +
        (state.expedientes.maxOfOrNull {
            it.ultimaPublicacionEn } ?: 0L) + "|" +
        state.quotes.values.sumOf {
            kotlin.math.abs(it.variacion24h) }.toInt()
    val lista = calculoSegundoPlano92(claveNoticias92,
        state.expedientes) {
        // Fase 94: impacto propio de la noticia primero;
        // la variacion real solo confirma, no es requisito.
        NoticiasImpacto92.ordenadas(state.expedientes.filter { e ->
            filtro == null ||
                NoticiasUniversalesCore.perteneceAMercado(e, filtro!!) },
            state.quotes.mapValues { it.value.variacion24h }) }
    Cuerpo43 {
        // Fase 92: cabecera de la imagen de impacto.
        Row(Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically) {
            Text("▂▄▆ ORDENADO POR IMPACTO ▆▄▂", color = Verde43,
                fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp, maxLines = 1, softWrap = false)
        }
        // Fase 93: un solo boton FILTRO; dentro CRIPTO,
        // ACCIONES, FOREX, MATERIAS PRIMAS, INDICES,
        // BONOS, ETF, DERIVADOS, REITS y MERCADO
        // MONETARIO, todos con el mismo tamano de letra
        // (12 sp, dos columnas para que MERCADO MONETARIO
        // no se vea mas pequeno que ACCIONES/CRIPTO/FOREX).
        // Fase 96: publicaciones oficiales de las empresas
        // (Anthropic, OpenAI, Google, Microsoft, Apple,
        // NVIDIA, Netflix, JPMorganChase y las que tengan
        // sala de prensa oficial verificada) entran como
        // primarias; la empresa sin fuente oficial
        // verificada se declara asi, no se inventa.
        Text("OFICIALES DE EMPRESAS: ANTHROPIC · OPENAI · " +
            "GOOGLE · MICROSOFT · APPLE · NVIDIA · NETFLIX · " +
            "JPMORGANCHASE · SIN FUENTE OFICIAL VERIFICADA " +
            "SE DECLARA, NO SE INVENTA",
            color = Suave43, fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style
                .TextAlign.Center,
            modifier = Modifier.fillMaxWidth())
        Chip43(if (filtro == null) "FILTRO"
            else "FILTRO · " + filtro!!,
            elegido = filtro != null,
            modifier = Modifier.fillMaxWidth(), tamanoSp = 13) {
            verFiltro93 = !verFiltro93 }
        if (verFiltro93) {
            NoticiasUniversalesCore.mercados.chunked(2)
                .forEach { fila ->
                    Row(horizontalArrangement =
                        Arrangement.spacedBy(7.dp)) {
                        fila.forEach { m ->
                            Chip43(m, elegido = filtro == m,
                                modifier = Modifier.weight(1f),
                                tamanoSp = 12) {
                                filtro = if (filtro == m) null else m
                                verFiltro93 = false }
                        }
                        repeat(2 - fila.size) {
                            Spacer(Modifier.weight(1f)) }
                    }
                }
        }
        // Fase 162: fuera medidor SENTIMIENTO DEL
        // MERCADO y boton ACTIVAR ALERTAS DE NOTICIAS
        // de Noticias; miedo/codicia y alertas siguen
        // donde ya viven, sin quitar funciones.
        // Fase 160: Congreso y EDGAR no fijados arriba
        // como bloque permanente; van mezclados despues
        // de las noticias ordenadas por impacto.
        val principal56 = lista.firstOrNull()
        principal56?.let { p56 -> Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Icon(Icons.Filled.Psychology, null, tint = Ambar41)
                Spacer(Modifier.width(8.dp)); Etiqueta43("ANÁLISIS IA · SENTIMIENTO") }
            Text("Tono ${p56.tono.lowercase()} · ${p56.motivoEstado}",
                color = Crema42, fontSize = 14.sp)
            Barra43(puntuacion43(state) / 100f)
            Row { Text("NEGATIVO", color = Rojo43, fontSize = 11.sp)
                Spacer(Modifier.weight(1f)); Text("NEUTRAL", color = Suave43, fontSize = 11.sp)
                Spacer(Modifier.weight(1f)); Text("POSITIVO", color = Verde43, fontSize = 11.sp) }
            // Fase 101: debajo de NEUTRAL, mercados afectados;
            // Entrada/Objetivo/Stop DEBAJO de la linea del
            // mercado afectado (BTC · Bitcoin · Cripto), no
            // arriba; palabras y numeros al mismo tamano que
            // MERCADOS AFECTADOS (13), sin contorno, solo letras.
            Etiqueta43("MERCADOS AFECTADOS", Ambar41, 13)
            NoticiasUniversalesCore.afectados(p56).forEach { af100 ->
                val d100 = af100.def
                val q100 = d100?.let { state.quotes[it.id] }
                val senal100 = d100?.let { senalIA39(it, q100) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (d100 != null) IconoActivo43(d100.simbolo, 36)
                    Spacer(Modifier.width(8.dp))
                    Text(af100.simbolo + " · " + af100.nombre +
                        " · " + af100.mercado, color = Crema42,
                        fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f))
                    Text(q100?.let { formatoVariacion(it.variacion24h) }
                        ?: "SIN DATO", color = Suave43, fontSize = 13.sp,
                        fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Dato43("ENTRADA", senal100?.let { formatoPrecio(it.entrada,
                        MayusculasCore.decimales63(it.entrada)) } ?: "SIN DATO",
                        Crema42, Modifier.weight(1f), null, 13, 13)
                    Dato43("OBJETIVO", senal100?.let { formatoPrecio(it.objetivo,
                        MayusculasCore.decimales63(it.objetivo)) } ?: "SIN DATO",
                        Verde43, Modifier.weight(1f), null, 13, 13)
                    Dato43("STOP", senal100?.let { formatoPrecio(it.stopLoss,
                        MayusculasCore.decimales63(it.stopLoss)) } ?: "SIN DATO",
                        Rojo43, Modifier.weight(1f), null, 13, 13)
                }
            }
            // Fase 103: sin Analisis IA resumen de 10
            // algoritmos en Noticias; queda solo en
            // Expediente (P011) y demas apartados.
        } } }
        val principal = lista.firstOrNull()
        if (principal == null) SinDato43("SIN TITULARES DE ESTE MERCADO TODAVÍA: LAS NOTICIAS SON DE TODO EL MERCADO Y APARECEN AL LLEGAR DE LAS FUENTES REALES.")
        else {
            // Fase 92: primera noticia destacada por impacto,
            // mas grande, mismo diseno de la imagen.
            TarjetaNoticiaImpacto92(principal, state,
                destacada = true) {
                val def160 = NoticiasUniversalesCore
                    .afectados(principal).firstOrNull()?.def
                if (def160 != null) nav.abrirActivo(def160)
                else nav.verExpediente(principal.id) }
        }
        val (noticiasParte, masNoticias) = listaPorPartes92(
            lista.drop(1), "noticias|" + (filtro ?: "todo"), 12)
        noticiasParte.forEach { e ->
            key(e.id) {
                TarjetaNoticiaImpacto92(e, state,
                    destacada = false) {
                    val def160 = NoticiasUniversalesCore
                        .afectados(e).firstOrNull()?.def
                    if (def160 != null)
                        nav.abrirActivo(def160)
                    else nav.verExpediente(e.id) } }
        }
        if (noticiasParte.size < lista.drop(1).size)
            Boton43("VER MÁS NOTICIAS POR IMPACTO") { masNoticias() }
        // Fase 160: tarjetas oficiales Congreso/EDGAR
        // mezcladas con las demas noticias por impacto,
        // no bloque fijo arriba; tap en su tarjeta
        // tambien abre la ficha del activo.
        PanelSecNoticias155(state, { nav.abrirActivo(it) }, mezclado166 = true)
        PanelCongreso155(state, { nav.abrirActivo(it) }, mezclado166 = true)
            Submenu46("010", nav)
    }
}

@Composable fun P011(state: UiState, nav: Nav43, expedienteId: String) {
    // Fase 65: al abrir la noticia manda directo al mercado,
    // divisa, criptomoneda, materia prima o empresa que mas
    // afecte; si son varias se ven los apartados de cada una.
    // Sin afectado detectado ya no cae en el expediente BTC.
    val e = state.expedientes.firstOrNull { it.id == expedienteId }
        ?: state.expedientes.firstOrNull()
    val afectados65 = e?.let { NoticiasUniversalesCore.afectados(it) } ?: emptyList()
    val principal65 = afectados65.firstOrNull()
    val def = principal65?.def
    val q = def?.let { state.quotes[it.id] }
    Cuerpo43 {
        // Fase 106: tarjeta del mercado arriba de la grafica,
        // informacion sin alterar. Fase 93: boton del activo
        // arriba en su propio
        // contorno, texto horizontal (simbolo y nombre con
        // ancho flexible, precio y mas afecta a la derecha
        // sin aplastarlo), y grafica debajo en contorno
        // separado, igual que Detalle de activo. El boton
        // queda fuera del contorno de la grafica.
        Placa43(Modifier.fillMaxWidth(),
            alTocar = { if (def != null) nav.abrirActivo(def) }) { Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (def != null) IconoActivo43(def.simbolo, 52)
                else Icon(Icons.Filled.Newspaper, null, tint = Ambar41,
                    modifier = Modifier.size(52.dp))
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(def?.let { it.simbolo + " · " + it.nombre }
                        ?: "NOTICIA · MERCADO POR IDENTIFICAR",
                        color = Crema42, fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, softWrap = false,
                        overflow = TextOverflow.Ellipsis)
                    if (def != null) Text(
                        def.nombre + " · " + precio43(def, q) +
                            " · TOCA PARA ABRIR",
                        color = Suave43, fontSize = 12.sp,
                        maxLines = 1, softWrap = false,
                        overflow = TextOverflow.Ellipsis)
                    Text(e?.titulo ?: "Expediente sin titulares todavía",
                        color = Suave43, fontSize = 13.sp, maxLines = 3,
                        overflow = TextOverflow.Ellipsis)
                }
                Column(horizontalAlignment = Alignment.End,
                    modifier = Modifier.widthIn(max = 150.dp)) {
                    if (def != null) Text(precio43(def, q), color = Crema42,
                        fontSize = 19.sp, fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, softWrap = false)
                    Chip43(if (principal65 != null)
                        "🔴 MÁS AFECTA · " + principal65.mercado
                        else "🟡 SIN MERCADO CLARO",
                        elegido = true,
                        color = if (principal65 != null) Rojo43 else Ambar41)
                }
            }
            if (def != null && afectados65.size <= 1) {
                val senalP100 = senalIA39(def, q)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Dato43("ENTRADA", senalP100?.let { formatoPrecio(it.entrada,
                        MayusculasCore.decimales63(it.entrada)) } ?: "SIN DATO",
                        Crema42, Modifier.weight(1f))
                    Dato43("OBJETIVO", senalP100?.let { formatoPrecio(it.objetivo,
                        MayusculasCore.decimales63(it.objetivo)) } ?: "SIN DATO",
                        Verde43, Modifier.weight(1f))
                    Dato43("STOP", senalP100?.let { formatoPrecio(it.stopLoss,
                        MayusculasCore.decimales63(it.stopLoss)) } ?: "SIN DATO",
                        Rojo43, Modifier.weight(1f))
                }
            }
        } }
        // Fase 106: grafica debajo de la tarjeta completa
        // del mercado (ETH y todos), sin alterar su
        // informacion; fuera el boton Abrir repetido.
        if (def != null) {
            Placa43(Modifier.fillMaxWidth()) { Column {
                Grafico43(q?.serie ?: cierres43(state, def.id), velas = true, def = def, precioActual = q?.precio, estado = state)
            } }
        }
        if (afectados65.size > 1) {
            Etiqueta43("APARTADOS DE CADA MERCADO AFECTADO", Ambar41, 13)
            afectados65.forEach { af ->
                val d = af.def
                val qq = d?.let { state.quotes[it.id] }
                Placa43(Modifier.fillMaxWidth(),
                    alTocar = { if (d != null) nav.abrirActivo(d) }) { Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (d != null) IconoActivo43(d.simbolo, 44)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(af.simbolo + " · " + af.nombre,
                                color = Crema42, fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold)
                            Text(af.mercado, color = Suave43, fontSize = 12.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(if (d != null) precio43(d, qq) else "SIN DATO",
                                color = Crema42, fontWeight = FontWeight.ExtraBold)
                            Text(qq?.let { formatoVariacion(it.variacion24h) }
                                ?: "SIN DATO",
                                color = if ((qq?.variacion24h ?: 0.0) >= 0)
                                    Verde43 else Rojo43,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                    Chip43(if (af.semaforo == "ROJO")
                        "🔴 ES EL QUE MÁS AFECTA"
                        else "🟡 AFECTA MENOS",
                        elegido = true,
                        color = if (af.semaforo == "ROJO") Rojo43 else Ambar41)
                    // Fase 100 correccion: en cada mercado
                    // afectado, debajo de su mercado
                    // (indices/forex/etc), Entrada/Objetivo/
                    // Stop SIN contorno, solo letras.
                    val senalAf100 = d?.let { senalIA39(it, qq) }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Dato43("ENTRADA", senalAf100?.let { formatoPrecio(it.entrada,
                            MayusculasCore.decimales63(it.entrada)) } ?: "SIN DATO",
                            Crema42, Modifier.weight(1f))
                        Dato43("OBJETIVO", senalAf100?.let { formatoPrecio(it.objetivo,
                            MayusculasCore.decimales63(it.objetivo)) } ?: "SIN DATO",
                            Verde43, Modifier.weight(1f))
                        Dato43("STOP", senalAf100?.let { formatoPrecio(it.stopLoss,
                            MayusculasCore.decimales63(it.stopLoss)) } ?: "SIN DATO",
                            Rojo43, Modifier.weight(1f))
                    }
                } }
            }
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Icon(Icons.Filled.Psychology, null, tint = Ambar41)
                Spacer(Modifier.width(8.dp)); Etiqueta43("RESUMEN IA EXTENSO")
                Spacer(Modifier.weight(1f))
                Text(e?.estado?.etiqueta ?: "SIN DATO", color = Verde43,
                    fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            // Fase 93: espacio entre parrafos uniforme y
            // mas pequeno, sin quitar ni resumir ninguno.
            val resumen93 = e?.let {
                NoticiasUniversalesCore.resumenExtenso(it) }
                ?: "Sin expediente: no se inventa un resumen."
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                resumen93.split("\n\n").forEach { parrafo93 ->
                    Text(parrafo93.trim(), color = Crema42,
                        fontSize = 15.sp, lineHeight = 19.sp)
                }
            }
            Spacer(Modifier.height(6.dp))
            Chip43(e?.let { NoticiasUniversalesCore.quienPublico(it) }
                ?: "PUBLICÓ: SIN FUENTE", elegido = true)
        } }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Icon(Icons.Filled.Psychology, null, tint = Ambar41)
                Spacer(Modifier.width(8.dp)); Etiqueta43("ANÁLISIS IA") }
            AnalisisIa10_95(state, def)
        } }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("CAPITALIZACIÓN", "sin fuente", Modifier.weight(1f))
            Dato43("VOLUMEN", q?.volumenRatio?.let { "x${"%.2f".format(it)}" } ?: "SIN DATO",
                Modifier.weight(1f))
            Dato43("MIEDO/CODICIA", state.miedoCodicia?.valor?.toString() ?: "SIN DATO",
                Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("MÁX 24 H", q?.velas?.maxOfOrNull { it.maximo }
                ?.let { formatoPrecio(it, 0) } ?: "SIN DATO", Modifier.weight(1f))
            Dato43("MÍN 24 H", q?.velas?.minOfOrNull { it.minimo }
                ?.let { formatoPrecio(it, 0) } ?: "SIN DATO", Modifier.weight(1f))
        }
        Etiqueta43("REGISTROS DEL EXPEDIENTE", Ambar41, 13)
        if (e == null || e.items.isEmpty()) SinDato43("SIN REGISTROS: EL EXPEDIENTE SE LLENA CON TITULARES REALES VERIFICADOS.")
        e?.items?.take(5)?.forEach { item ->
            Fila43(Icons.Filled.Article, item.tituloTraducido.ifBlank { item.titulo },
                "PUBLICÓ: " + item.fuente + " · " + hora43(item.publicadoEn) + " CDMX",
                if (item.primaria) "PRIMARIA" else "", Verde43)
        }
        Boton43("VOLVER A NOTICIAS") { nav.ir("010") }
    }
}

@Composable fun P012(state: UiState, nav: Nav43) {
    val declaraciones = state.expedientes.filter {
        !it.clasificacion.quien.isNullOrBlank() || it.clasificacion.actor != TipoActor.MEDIO ||
        listOf("FED", "SEC", "Tesoro", "Powell", "Banxico").any { k ->
            it.titulo.contains(k, true) } }
    Cuerpo43 {
        if (declaraciones.isEmpty())
            SinDato43("SIN DECLARACIONES LOCALIZADAS EN LOS TITULARES REALES DE ESTA SESIÓN; NO SE INVENTAN CITAS.")
        declaraciones.take(4).forEach { e ->
            val def = e.activos.firstOrNull()?.let { def43(state, it) } ?: ACTIVOS[0]
            val q = state.quotes[def.id]
            Placa43(Modifier.fillMaxWidth(), alTocar = { nav.verExpediente(e.id) }) { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.tamanoContorno69(48).clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFF000000), Color(0xFF000000))))
                        .border(1.3.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Campaign, null, tint = Ambar41) }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text(e.clasificacion.quien?.takeIf { it.isNotBlank() }
                            ?: e.clasificacion.actor.etiqueta,
                            color = Crema42, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        Text(hora43(e.ultimaPublicacionEn) + " CDMX · " + e.estado.etiqueta,
                            color = Suave43, fontSize = 12.sp)
                    }
                    Chip43("IMPACTO " + if (e.hayPrimaria) "ALTO" else "MEDIO", elegido = true)
                }
                Spacer(Modifier.height(7.dp))
                Text("“" + e.titulo + "”", color = Crema42, fontSize = 16.sp,
                    fontWeight = FontWeight.Bold)
                Row { Text("Reacción ${def.simbolo} 24 h", color = Suave43, fontSize = 13.sp,
                        modifier = Modifier.weight(1f))
                    Text(q?.let { formatoVariacion(it.variacion24h) } ?: "SIN DATO",
                        color = if ((q?.variacion24h ?: 0.0) >= 0) Verde43 else Rojo43,
                        fontWeight = FontWeight.ExtraBold) }
                Text("REACCIÓN MEDIDA, NO CAUSALIDAD DEMOSTRADA.",
                    color = Suave43, fontSize = 11.sp)
            } }
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("SENTIMIENTO TRAS DECLARACIONES")
            Medidor43(puntuacion43(state), "puntuación global calculada", alto = 140)
        } }
        Boton43("CREAR ALERTA DE DECLARACIONES") { nav.ir("006") }
    }
}

@Composable fun P013(state: UiState, nav: Nav43,
                      vm: CryptoViewModel? = null) {
    // Fase 117: Ballenas con lo publico sin clave de verdad.
    // Blockchain.com y Blockstream (y Kraken, mempool.space,
    // Blockscout, Horizon, Hedera, XRPL) alimentan Ultimos
    // Movimientos; ya no es marcador fijo «sin proveedor».
    // Entradas = compras grandes + hacia exchange conocido;
    // salidas = ventas grandes + desde exchange conocido;
    // neto = entradas - salidas. Lo sin etiquetar se declara
    // aparte, sin fingir destino. Proveedores con clave
    // siguen enlistados en P014, no se quita ninguno.
    var movimientos by remember {
        mutableStateOf<List<MovimientoGrande>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var fuentesOk by remember { mutableStateOf(0) }
    LaunchedEffect(vm) {
        if (vm != null) {
            cargando = true
            try {
                val precios = state.quotes.mapValues { it.value.precio }
                val r = vm.cargarBallenas(
                    precios, state.ajustes.umbralBallenasUsd)
                movimientos = r.movimientos
                fuentesOk = r.estados.count { it.ok }
            } catch (_: Exception) {
                movimientos = emptyList()
            } finally { cargando = false }
        } else cargando = false
    }
    val resumen = resumenFlujo117(movimientos)
    Cuerpo43 {
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("MOVIMIENTOS GRANDES VERIFICADOS · UMBRAL DEL MERCADO · PÚBLICO SIN CLAVE")
            Grafico43(state.quotes["btc"]?.serie ?: emptyList(), color = Cobre41, def = def43(state, "btc"), precioActual = state.quotes["btc"]?.precio, estado = state)
            Text(when {
                cargando -> "CARGANDO MOVIMIENTOS GRANDES REALES DE BLOCKCHAIN.COM, BLOCKSTREAM Y DEMÁS FUENTES PÚBLICAS SIN CLAVE…"
                movimientos.isEmpty() -> "SIN MOVIMIENTOS SOBRE EL UMBRAL EN ESTA CONSULTA A LAS FUENTES PÚBLICAS; NO SE INVENTAN MOVIMIENTOS."
                else -> "${movimientos.size} MOVIMIENTOS GRANDES REALES · $fuentesOk FUENTES PÚBLICAS RESPONDIERON SIN CLAVE · SIN ETIQUETAR: " +
                    formatoUsdGrande(resumen.sinEtiquetarUsd) +
                    " CON DESTINO NO IDENTIFICADO DECLARADO."
            }, color = Suave43, fontSize = 13.sp)
        } }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("ENTRADAS RECIENTES",
                if (cargando) "CARGANDO" else formatoUsdGrande(resumen.entradasUsd),
                Modifier.weight(1f), Icons.Filled.ArrowDownward)
            Dato43("SALIDAS RECIENTES",
                if (cargando) "CARGANDO" else formatoUsdGrande(resumen.salidasUsd),
                Modifier.weight(1f), Icons.Filled.ArrowUpward)
            Dato43("FLUJO NETO",
                if (cargando) "CARGANDO" else formatoUsdGrande(resumen.netoUsd),
                Modifier.weight(1f), Icons.Filled.SwapHoriz)
        }
        Etiqueta43("ÚLTIMOS MOVIMIENTOS", Ambar41, 13)
        if (!cargando && movimientos.isEmpty())
            SinDato43("SIN MOVIMIENTOS GRANDES SOBRE EL UMBRAL AHORA; PULSA CONECTAR PROVEEDOR PARA VER LOS QUE PIDEN TU CLAVE.")
        movimientos.take(12).forEach { m ->
            FilaActivo43(m.simbolo,
                m.simbolo + " · " + m.tipo.etiqueta,
                formatoUsdGrande(m.valorUsd) + " · " +
                    "%.4f".format(m.cantidad) + " " + m.simbolo +
                    " · " + m.fuente + " · " +
                    if (m.horaEn > 0) hora43(m.horaEn) + " CDMX"
                    else "SIN HORA",
                etiquetaDireccion(m.destino).uppercase(),
                if (m.tipo == TipoMovimiento.COMPRA_GRANDE ||
                    m.tipo == TipoMovimiento.HACIA_EXCHANGE) Verde43
                else if (m.tipo == TipoMovimiento.VENTA_GRANDE ||
                    m.tipo == TipoMovimiento.DESDE_EXCHANGE) Rojo43
                else Ambar41)
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Icon(Icons.Filled.Info, null, tint = Ambar41)
                Spacer(Modifier.width(8.dp)); Etiqueta43("ETIQUETADO HONESTO") }
            Text("UN MOVIMIENTO GRANDE NO DICE POR SÍ SOLO SI ES COMPRA, VENTA O TRASPASO INTERNO. ENTRADAS Y SALIDAS SON COMPRAS Y VENTAS GRANDES PÚBLICAS Y FLUJO HACIA O DESDE EXCHANGE SOLO CUANDO LA DIRECCIÓN CONSTA CON FUENTE; LO DEMÁS SE DECLARA DESTINO NO IDENTIFICADO. EL ETIQUETADO COMPLETO DE BALLENAS Y EXCHANGES QUEDA PRÓXIMAMENTE SOLO DONDE FALTA TU CLAVE API.",
                color = Crema42, fontSize = 14.sp)
        } }
        // Fase 167: Congreso NVDA de 1,001 a 15,000
        // dólares es información de Noticias por
        // impacto, no ballena: fuera de Ballenas.
        // Ballenas solo movimientos grandes verificados
        // con monto, origen, destino, hora, fuente y
        // umbral del mercado declarado arriba; Congreso
        // solo excepcional si supera ese umbral, sin
        // repetirlo aquí.
        Boton43("CONECTAR PROVEEDOR") { nav.ir("014") }
            Submenu46("013", nav)
    }
}

@Composable fun P014(state: UiState, nav: Nav43) {
    // Fase 51: 19 links de proveedores y exploradores con
    // API publica. Donde la API pide clave, campo para
    // guardarla cifrada solo en el telefono; sin clave no
    // se consulta ningun proveedor ni se inventan datos.
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var abierto by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf("") }
    fun abrir(url: String) {
        runCatching {
            ctx.startActivity(android.content.Intent(
                android.content.Intent.ACTION_VIEW,
                android.net.Uri.parse(url)))
        }.onFailure { aviso = "NO SE PUDO ABRIR EL LINK EN ESTE TELEFONO." }
    }
    Cuerpo43 {
        Etiqueta43("19 LINKS · PROVEEDORES Y EXPLORADORES · API PUBLICA", Ambar41, 13)
        if (aviso.isNotBlank()) Text(aviso, color = Ambar41,
            fontWeight = FontWeight.Bold, fontSize = 13.sp)
        RadarSinContornoCore.enlaces19.forEach { e ->
            val guardada = remember(abierto, aviso) {
                if (e.pideClave) BovedaProveedores.leer(ctx, e.id) else null
            }
            Placa43(Modifier.fillMaxWidth()) { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.tamanoContorno69(50).clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFF000000), Color(0xFF000000))))
                        .border(1.3.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), CircleShape), contentAlignment = Alignment.Center) {
                        Text(e.nombre.take(1), color = Ambar41, fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold) }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text(e.nombre.uppercase(), color = Crema42, fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text((e.tipo + " · " + e.aporta).uppercase(),
                            color = Suave43, fontSize = 11.sp)
                        Text(when {
                                !e.pideClave -> "API PUBLICA SIN CLAVE"
                                guardada != null -> "CLAVE GUARDADA ····" + guardada.takeLast(4)
                                else -> "PRÓXIMAMENTE · FALTA TU CLAVE API"
                            },
                            color = if (e.pideClave && guardada == null) Rojo43 else Verde43,
                            fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Chip43("VER", elegido = abierto == e.id) {
                        abierto = if (abierto == e.id) "" else e.id; clave = "" }
                }
                if (abierto == e.id) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip43("ABRIR LINK", modifier = Modifier.weight(1f)) { abrir(e.link) }
                        Chip43("API / DOCS", modifier = Modifier.weight(1f)) { abrir(e.api) }
                    }
                    Text(e.link, color = Suave43, fontSize = 11.sp)
                    if (e.pideClave) {
                        Spacer(Modifier.height(8.dp))
                        androidx.compose.material3.OutlinedTextField(
                            value = clave, onValueChange = { clave = it },
                            label = { Text("CLAVE API DE " + e.nombre.uppercase()) },
                            singleLine = true,
                            visualTransformation =
                                androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth().altoMinContorno69(56f))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Chip43("GUARDAR CLAVE", modifier = Modifier.weight(1f)) {
                                if (clave.isBlank()) {
                                    aviso = "PEGA PRIMERO TU CLAVE DE " + e.nombre.uppercase()
                                } else {
                                    BovedaProveedores.guardar(ctx, e.id, clave)
                                    clave = ""
                                    aviso = "CLAVE DE " + e.nombre.uppercase() +
                                        " GUARDADA CIFRADA SOLO EN TU TELEFONO."
                                }
                            }
                            if (guardada != null) Chip43("BORRAR", modifier = Modifier.weight(1f)) {
                                BovedaProveedores.borrar(ctx, e.id)
                                aviso = "CLAVE DE " + e.nombre.uppercase() + " BORRADA."
                            }
                        }
                    }
                }
            } }
        }
        Placa43(Modifier.fillMaxWidth()) { Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Lock, null, tint = Ambar41); Spacer(Modifier.width(10.dp))
            Text("NO SE INVENTAN DATOS: SIN TU CLAVE, NINGUN PROVEEDOR QUE LA PIDA SE CONSULTA. LAS CLAVES NUNCA SE SUBEN A NINGUN REPOSITORIO.",
                color = Crema42, fontSize = 14.sp)
        } }
    }
}

@Composable fun P015(state: UiState, nav: Nav43) {
    val correlaciones = calcularCorrelaciones(state.series, 30, System.currentTimeMillis())
        .sortedByDescending { kotlin.math.abs(it.coeficiente) }.take(5)
    Cuerpo43 {
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("BTC · ORO · DÓLAR · NASDAQ · 30 DÍAS")
            Grafico43(cierres43(state, "btc"), def = def43(state, "btc"), precioActual = state.quotes["btc"]?.precio, estado = state)
            Text("SERIE REAL DE BTC; LAS CORRELACIONES DE ABAJO SE CALCULAN CON LAS SERIES DESCARGADAS.",
                color = Suave43, fontSize = 12.sp)
        } }
        if (correlaciones.isEmpty())
            SinDato43("SERIES INSUFICIENTES PARA CORRELACIONAR: SE NECESITAN CIERRES REALES DE AMBOS ACTIVOS.")
        correlaciones.forEach { c ->
            val a = def43(state, c.a); val b = def43(state, c.b)
            Placa43(Modifier.fillMaxWidth(), alTocar = { nav.ir("016") }) { Column {
                Row { Text("${a.simbolo} / ${b.simbolo}", color = Crema42, fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    Text("%+.2f".format(c.coeficiente),
                        color = if (c.coeficiente >= 0) Verde43 else Rojo43,
                        fontSize = 18.sp, fontWeight = FontWeight.ExtraBold) }
                Barra43(((c.coeficiente + 1) / 2).toFloat(),
                    if (c.coeficiente >= 0) Verde43 else Rojo43)
                Text("${c.muestras} muestras · correlación no es causalidad",
                    color = Suave43, fontSize = 12.sp)
            } }
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Icon(Icons.Filled.Psychology, null, tint = Ambar41)
                Spacer(Modifier.width(8.dp)); Etiqueta43("LECTURA INTERMERCADO") }
            Text(correlaciones.firstOrNull()?.let {
                "La relación más fuerte medida es ${def43(state, it.a).simbolo}/${def43(state, it.b).simbolo} con coeficiente ${"%.2f".format(it.coeficiente)} en 30 días."
            } ?: "Sin correlaciones calculables todavía.", color = Crema42, fontSize = 14.sp)
        } }
        Boton43("VER MATRIZ COMPLETA") { nav.ir("016") }
    }
}

@Composable fun P016(state: UiState, nav: Nav43) {
    var ventana by remember { mutableIntStateOf(30) }
    val activos = ACTIVOS.take(6)
    val mapa = calcularCorrelaciones(state.series, ventana, System.currentTimeMillis())
        .associateBy { setOf(it.a, it.b) }
    Cuerpo43 {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(7, 30, 90).forEach { v ->
                Chip43("$v días", elegido = ventana == v, modifier = Modifier.weight(1f)) { ventana = v }
            }
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row {
                Text("", modifier = Modifier.weight(1f))
                activos.forEach { Text(it.simbolo, color = Ambar41, fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f)) }
            }
            activos.forEach { fila ->
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 3.dp)) {
                    Text(fila.simbolo, color = Ambar41, fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    activos.forEach { col ->
                        val coef = if (fila.id == col.id) 1.0
                            else mapa[setOf(fila.id, col.id)]?.coeficiente
                        Box(Modifier.weight(1f).padding(2.dp).clip(forma42Chica)
                            .background(when {
                                coef == null -> Color(0xFF241C15)
                                coef >= .5 -> Color(0xFF14532D)
                                coef >= 0 -> Color(0xFF5E3A10)
                                coef >= -.5 -> Color(0xFF6B3410)
                                else -> Color(0xFF5E1408) })
                            .border(.7.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica)
                            .rellenoContorno69(9f), contentAlignment = Alignment.Center) {
                            Text(coef?.let { "%.2f".format(it) } ?: "—",
                                color = Crema42, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Barra43(.5f, Verde43)
            Row { Text("-1 INVERSA", color = Rojo43, fontSize = 11.sp)
                Spacer(Modifier.weight(1f)); Text("0 SIN RELACIÓN", color = Suave43, fontSize = 11.sp)
                Spacer(Modifier.weight(1f)); Text("+1 DIRECTA", color = Verde43, fontSize = 11.sp) }
        } }
        SinDato43("Coeficientes Pearson de cierres reales en $ventana días. «—» significa muestras insuficientes, no cero.")
        Boton43("VER DIVERGENCIAS") { nav.ir("017") }
    }
}

@Composable fun P017(state: UiState, nav: Nav43) {
    val divergencias = detectarDivergencias(calcularCorrelaciones(state.series, 30, System.currentTimeMillis()), state.quotes.mapValues { it.value.variacion24h }, state.ajustes.umbralDivergenciaPct)
    val def = divergencias.firstOrNull()?.let { def43(state, it.a) } ?: ACTIVOS[0]
    val serie = cierres43(state, def.id)
    val rsiValor = rsi(serie); val macdValor = macd(serie)
    Cuerpo43 {
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoActivo43(def.simbolo, 52); Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text("${def.simbolo}/USDT", color = Crema42, fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text(divergencias.firstOrNull()?.let { "Correlación ${"%.2f".format(it.coeficiente30)} con ${def43(state, it.b).simbolo}; hoy se mueven en contra" }
                        ?: "Sin divergencia sobre el umbral en esta sesión",
                        color = Suave43, fontSize = 12.sp, maxLines = 2,
                        overflow = TextOverflow.Ellipsis)
                }
                Chip43(if (divergencias.isEmpty()) "SIN DIVERGENCIA" else "DIVERGENCIA",
                    elegido = divergencias.isNotEmpty())
            }
        } }
        // Fase 93: grafica en contorno separado debajo.
        Placa43(Modifier.fillMaxWidth()) { Column {
            Grafico43(serie, velas = true, def = def, precioActual = state.quotes[def.id]?.precio, estado = state)
            Text("PRECIO CONTRA INDICADORES CALCULADOS DE LA SERIE REAL.",
                color = Suave43, fontSize = 11.sp)
        } }
        PanelIndicadores56(state, def, serie)
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Placa43(Modifier.weight(1f)) { Column {
                Etiqueta43("FUERZA", Suave43, 10)
                Text(divergencias.firstOrNull()?.let { "%.2f".format(kotlin.math.abs(it.coeficiente30)) } ?: "—",
                    color = Crema42, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Barra43(kotlin.math.abs(divergencias.firstOrNull()?.coeficiente30 ?: 0.0).toFloat())
            } }
            Placa43(Modifier.weight(1f)) { Column {
                Etiqueta43("CONFIANZA", Suave43, 10)
                Text(if (divergencias.isEmpty()) "—" else "${(kotlin.math.abs(divergencias.first().coeficiente30) * 100).toInt()}%",
                    color = Crema42, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Barra43(kotlin.math.abs(divergencias.firstOrNull()?.coeficiente30 ?: 0.0).toFloat(), Verde43)
            } }
        }
        Etiqueta43("OTRAS DIVERGENCIAS", Ambar41, 13)
        if (divergencias.size <= 1) SinDato43("SIN MÁS DIVERGENCIAS SOBRE EL UMBRAL CONFIGURADO.")
        divergencias.drop(1).take(3).forEach { d ->
            FilaActivo43(def43(state, d.a).simbolo, def43(state, d.a).simbolo + " / " + def43(state, d.b).simbolo,
                "Correlación ${"%.2f".format(d.coeficiente30)}; movimientos contrarios hoy", "${(kotlin.math.abs(d.coeficiente30) * 100).toInt()}%")
        }
        Boton43("CREAR ALERTA DE DIVERGENCIA") { nav.crearAlerta(def) }
    }
}

@Composable fun P018(state: UiState, nav: Nav43, vm: CryptoViewModel? = null) {
    val aristas = construirAristas(calcularCorrelaciones(state.series, 30, System.currentTimeMillis()), state.expedientes, System.currentTimeMillis())
    val media = aristas.map { it.intensidad }
        .takeIf { it.isNotEmpty() }?.average() ?: 0.0
    val riesgo = (media * 100).toInt().coerceIn(0, 100)
    Cuerpo43 {
        PanelRadar51(state, "MAPA DE CONTAGIO · CORRELACIONES", "30 DÍAS", vm = vm)
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Placa43(Modifier.weight(1f)) { Column {
                Etiqueta43("RIESGO DE CONTAGIO", Suave43, 10)
                Text("$riesgo/100", color = if (riesgo >= 60) Rojo43 else Ambar41,
                    fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Barra43(riesgo / 100f, if (riesgo >= 60) Rojo43 else Ambar41)
            } }
            Dato43("CORRELACIÓN MEDIA", "%.2f".format(media), Modifier.weight(1f))
            Dato43("ARISTAS", "${aristas.size}", Modifier.weight(1f))
        }
        Etiqueta43("RUTAS DE CONTAGIO", Ambar41, 13)
        if (aristas.isEmpty()) SinDato43("SIN ARISTAS CALCULABLES: FALTAN SERIES REALES SUFICIENTES.")
        aristas.sortedByDescending { it.intensidad }.take(4).forEach { a ->
            Fila43(Icons.Filled.Hub,
                def43(state, a.desde).simbolo + " → " + def43(state, a.hasta).simbolo,
                a.evidencia,
                "%.2f".format(a.intensidad), Verde43)
        }
        Boton43("ACTIVAR ALERTA DE CONTAGIO") { nav.ir("006") }
    }
}

@Composable fun P019(state: UiState, nav: Nav43) {
    val riesgo = (100 - puntuacion43(state)).coerceIn(0, 100)
    val volatilidad = volatilidadPct(cierres43(state, "btc"))
    val anomalia = state.anomalias.maxByOrNull { kotlin.math.abs(it.zRendimiento ?: 0.0) }
    Cuerpo43 {
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("RIESGO GLOBAL")
            Medidor43(riesgo, when { riesgo >= 70 -> "ELEVADO"; riesgo >= 45 -> "MODERADO"
                else -> "BAJO" })
            Text("CALCULADO DE LA PUNTUACIÓN GLOBAL MEDIDA, NO DE UNA CIFRA INVENTADA.",
                color = Suave43, fontSize = 12.sp)
        } }
        val filas = listOf(
            Triple("Volatilidad BTC", volatilidad?.let { "%.1f%%".format(it) } ?: "SIN DATO",
                ((volatilidad ?: 0.0) / 10).toFloat()),
            Triple("Liquidez (libro)", state.flujos?.profundidad?.desequilibrio
                ?.let { "x${"%.2f".format(it)}" } ?: "SIN DATO",
                ((state.flujos?.profundidad?.desequilibrio ?: 0.0) / 2).toFloat()),
            Triple("Apalancamiento", state.flujos?.interesAbierto?.firstOrNull()
                ?.let { it.simbolo } ?: "SIN DATO", .5f),
            Triple("Anomalías activas", "${state.anomalias.size}",
                (state.anomalias.size / 10f)),
            Triple("Miedo / codicia", state.miedoCodicia?.valor?.toString() ?: "SIN DATO",
                (state.miedoCodicia?.valor ?: 0) / 100f),
            Triple("Correlación media", "%.2f".format(
                construirAristas(calcularCorrelaciones(state.series, 30, System.currentTimeMillis()), state.expedientes, System.currentTimeMillis())
                    .map { it.intensidad }
                    .takeIf { it.isNotEmpty() }?.average() ?: 0.0), .6f)
        )
        filas.chunked(2).forEach { par ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                par.forEach { (titulo, valor, fraccion) ->
                    Placa43(Modifier.weight(1f)) { Column {
                        Etiqueta43(titulo.uppercase(), Suave43, 10)
                        Text(valor, color = Crema42, fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Barra43(fraccion, if (fraccion > .7f) Rojo43 else Ambar41)
                    } }
                }
            }
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Icon(Icons.Filled.Warning, null, tint = Rojo43)
                Spacer(Modifier.width(8.dp)); Etiqueta43("RIESGO PRINCIPAL", Rojo43) }
            Text(anomalia?.let { "${it.simbolo}: ${it.explicacion} (Z ${"%.2f".format(it.zRendimiento ?: 0.0)})" }
                ?: "Sin anomalía dominante en esta sesión.", color = Crema42, fontSize = 15.sp)
        } }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Icon(Icons.Filled.Psychology, null, tint = Ambar41)
                Spacer(Modifier.width(8.dp)); Etiqueta43("RECOMENDACIÓN IA") }
            Text(state.iaAnalisis?.riesgos?.firstOrNull()
                ?: "Sin análisis IA generado: ejecútalo en Inteligencia IA con datos reales.",
                color = Crema42, fontSize = 14.sp)
        } }
        Boton43("CREAR ALERTA DE RIESGO") { nav.crearAlerta(ACTIVOS[0]) }
    }
}

@Composable fun P020(state: UiState, nav: Nav43, vm: CryptoViewModel? = null) {
    Cuerpo43 {
        PanelRadar51(state, "DETECCIÓN EN VIVO",
            "UMBRAL DE ANOMALÍA ≥ ${"%.1f".format(state.ajustes.umbralZAnomalia)} · " +
                nivelSensibilidad56(state.ajustes.umbralZAnomalia), vm = vm)
        if (state.anomalias.isEmpty())
            SinDato43("SIN ANOMALÍAS SOBRE EL UMBRAL Z EN ESTA SESIÓN; EL DETECTOR SIGUE EVALUANDO CON DATOS REALES.")
        state.anomalias.take(4).forEach { a ->
            val severidad = when { kotlin.math.abs(a.zRendimiento ?: 0.0) >= 3 -> "CRÍTICA" to Rojo43
                kotlin.math.abs(a.zRendimiento ?: 0.0) >= 2 -> "ALTA" to Ambar41
                else -> "MEDIA" to Verde43 }
            Placa43(Modifier.fillMaxWidth(), alTocar = { nav.abrirActivo(def43(state, a.assetId)) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoActivo43(a.simbolo, 50); Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${a.simbolo} · ${a.explicacion}", color = Crema42,
                            fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 2,
                            overflow = TextOverflow.Ellipsis)
                        Text("Z ${"%.2f".format(a.zRendimiento)} · volumen x${"%.2f".format(a.volumenRatio)}",
                            color = Suave43, fontSize = 12.sp)
                    }
                    Chip43(severidad.first, elegido = true, color = severidad.second)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("ANOMALÍAS", "${state.anomalias.size}", Modifier.weight(1f))
            Dato43("CRÍTICAS", "${state.anomalias.count { kotlin.math.abs(it.zRendimiento ?: 0.0) >= 3 }}",
                Rojo43, Modifier.weight(1f))
            Dato43("RIESGO MERCADO", "${100 - puntuacion43(state)}/100",
                Modifier.weight(1f))
        }
        Boton43("CREAR ALERTA DE ANOMALÍA") { nav.crearAlerta(ACTIVOS[0]) }
    }
}

@Composable fun P021(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    LaunchedEffect(Unit) { vm.cargarFlujos("XXBTZUSD", "BTC/USD") }
    val flujos = state.flujos
    val stable = flujos?.stablecoins
    Cuerpo43 {
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("FLUJO NETO STABLECOINS · 24 H")
            Text(stable?.let { (if (it.cambioDiaUsd >= 0) "+" else "") +
                Moneda56.formatoAbreviado(it.cambioDiaUsd / 1_000_000, 0, "M") }
                ?: "SIN DATO", color = if ((stable?.cambioDiaUsd ?: 0.0) >= 0) Verde43 else Rojo43,
                fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
            Text("DEFILLAMA · TOTAL EN CIRCULACIÓN " +
                (stable?.let { Moneda56.formatoAbreviado(it.totalUsd / 1_000_000_000, 1, "mil M") }
                    ?: "SIN DATO"), color = Suave43, fontSize = 12.sp)
            Grafico43(state.quotes["btc"]?.serie ?: emptyList(), def = def43(state, "btc"), precioActual = state.quotes["btc"]?.precio, estado = state)
        } }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("SEMANA", stable?.let { formatoVariacion(it.cambioSemanaUsd / 1_000_000) + " M" }
                ?: "SIN DATO", Modifier.weight(1f), Icons.Filled.ArrowDownward)
            Dato43("MES", stable?.let { formatoVariacion(it.cambioMesUsd / 1_000_000) + " M" }
                ?: "SIN DATO", Modifier.weight(1f), Icons.Filled.ArrowUpward)
            Dato43("FLUJO ETF", "PRÓXIMAMENTE", Rojo43, Modifier.weight(1f),
                Icons.Filled.AccountBalance)
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("LIBRO KRAKEN · PROFUNDIDAD")
            val p = flujos?.profundidad
            if (p == null) Text("SIN PROFUNDIDAD DESCARGADA TODAVÍA; PULSA VER FLUJOS EN VIVO.",
                color = Suave43, fontSize = 13.sp)
            else {
                Row { Text("COMPRAS ±2%", color = Suave43, modifier = Modifier.weight(1f))
                    Text(Moneda56.formatoAbreviado(p.compras2Pct / 1_000_000, 1, "M"),
                        color = Verde43, fontWeight = FontWeight.Bold) }
                Barra43((p.compras2Pct / p.liquidezTotal.coerceAtLeast(1.0)).toFloat(), Verde43)
                Row { Text("VENTAS ±2%", color = Suave43, modifier = Modifier.weight(1f))
                    Text(Moneda56.formatoAbreviado(p.ventas2Pct / 1_000_000, 1, "M"),
                        color = Rojo43, fontWeight = FontWeight.Bold) }
                Barra43((p.ventas2Pct / p.liquidezTotal.coerceAtLeast(1.0)).toFloat(), Rojo43)
                Text("${p.par} · spread ${"%.3f".format(p.spreadPct)}% · ${p.niveles} niveles",
                    color = Suave43, fontSize = 12.sp)
            }
        } }
        Etiqueta43("INTERÉS ABIERTO · KRAKEN FUTUROS", Ambar41, 13)
        if (flujos?.interesAbierto.isNullOrEmpty())
            SinDato43("SIN INTERÉS ABIERTO DESCARGADO TODAVÍA.")
        flujos?.interesAbierto?.take(3)?.forEach { oi ->
            FilaActivo43(oi.simbolo, oi.simbolo,
                "Interés abierto " + Moneda56.formatoAbreviado(oi.interesAbiertoUsd / 1_000_000, 0, "M"),
                oi.fundingRate?.let { "%.4f%%".format(it * 100) } ?: "")
        }
        Boton43("VER FLUJOS EN VIVO") { vm.cargarFlujos("XXBTZUSD", "BTC/USD") }
    }
}

@Composable fun P022(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    LaunchedEffect(Unit) { vm.cargarCalendario() }
    val eventos = state.eventosMacro.sortedBy { it.instanteEn }
    val proximo = eventos.firstOrNull { it.instanteEn > System.currentTimeMillis() }
    Cuerpo43 {
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom").forEachIndexed { i, d ->
                Chip43(d, elegido = i == 2, modifier = Modifier.weight(1f))
            }
        }
        if (eventos.isEmpty())
            SinDato43("SIN EVENTOS MACRO DESCARGADOS TODAVÍA (FED, BCE, BEA EN HORA DE MÉXICO).")
        eventos.take(5).forEach { e ->
            Placa43(Modifier.fillMaxWidth()) { Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.tamanoContorno69(52).clip(forma42Chica)
                    .background(Brush.verticalGradient(listOf(Color(0xFF000000), Color(0xFF000000))))
                    .border(1.1.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Event, null, tint = Ambar41) }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(e.titulo, color = Crema42, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(e.fuente + " · " + hora43(e.instanteEn) + " CDMX",
                        color = Suave43, fontSize = 12.sp)
                }
                Chip43(e.impacto.etiqueta, elegido = e.impacto == ImpactoMacro.ALTO,
                    color = if (e.impacto == ImpactoMacro.ALTO) Rojo43 else Ambar41)
            } }
        }
        Placa43(Modifier.fillMaxWidth()) { Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Schedule, null, tint = Ambar41); Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("PRÓXIMO EVENTO", color = Crema42, fontWeight = FontWeight.Bold)
                Text(proximo?.titulo ?: "Sin evento próximo confirmado",
                    color = Suave43, fontSize = 12.sp)
            }
            Text(proximo?.let {
                val horas = (it.instanteEn - System.currentTimeMillis()) / 3_600_000L
                if (horas >= 24) "${horas / 24} d ${horas % 24} h" else "$horas h"
            } ?: "—", color = Ambar41, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        } }
        Boton43("ACTIVAR RECORDATORIO") {
            vm.guardarAjustes(state.ajustes.copy(recordatorioMacro = true)); nav.ir("006") }
    }
}

@Composable fun P023(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    val ia = state.iaAnalisis
    val senal = senalIA39(ACTIVOS[0], state.quotes["btc"])
    Cuerpo43 {
        // Fase 68: fuera el diseno dorado de la primera imagen
        // que la fase 67 puso sobre la segunda; Inteligencia IA
        // vuelve a las placas industriales de la aplicacion.
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("SESGO", ia?.sesgo ?: senal?.let { if (it.alcista) "ALCISTA" else "BAJISTA" } ?: "sin análisis",
                Verde43, Modifier.weight(1f))
            Dato43("CONFIANZA", "${ia?.confianza ?: senal?.confianza ?: 0}%",
                Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Local", "Online", "Automático").forEach { modo ->
                Chip43(modo, elegido = state.ajustes.modoIA == modo.uppercase().replace("Á", "A"),
                    modifier = Modifier.weight(1f)) { nav.ir("024") }
            }
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("ANÁLISIS IA")
            Text(ia?.resumen ?: senal?.let { resumenSenal43(it) }
                ?: "Sin análisis generado: la IA local calcula con datos reales, sin clave.",
                color = Crema42, fontSize = 15.sp)
            AnalisisIa10_95(state, ACTIVOS[0])
        } }
        val casos = casosDesdeAlertas(state.alertas, state.seguimientos) { id -> def43(state, id).simbolo }
        val resumen = resumirCasos(casos)
        // Fase 68: PRECISIÓN, SEÑALES y ACIERTOS son titulos
        // principales (14 sp, barra principal) y SIN CASOS, 0 y
        // 0/0 son descripciones (12 sp, barra de descripcion)
        // para el tamano de fuente de FUENTES.
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("PRECISIÓN", resumen.precisionPct?.let { "${it.toInt()}%" }
                ?: "sin casos", Modifier.weight(1f),
                tamanoValorSp = 12, tamanoEtiquetaSp = 14)
            Dato43("SEÑALES", "${state.alertas.size}", Modifier.weight(1f),
                tamanoValorSp = 12, tamanoEtiquetaSp = 14)
            Dato43("ACIERTOS", "${resumen.aciertos}/${resumen.total}", Verde43,
                Modifier.weight(1f),
                tamanoValorSp = 12, tamanoEtiquetaSp = 14)
        }
        CompletarIA54(state, vm, nav)
        Boton43("PREGUNTAR A LA IA") { nav.ir("025") }
    }
}

@Composable fun P024(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    var modo by remember { mutableStateOf(when (state.ajustes.modoIA) { "LOCAL" -> "Local"; "ONLINE" -> "Online"; "NUBE" -> "Nube"; else -> "Automático" }) }
    var guardado by remember { mutableStateOf(false) }
    Cuerpo43 {
        listOf(
            Triple("Local", "En tu teléfono, sin clave y sin coste", "ACTIVO"),
            Triple("Online", "Proveedor con tu clave cifrada", "DISPONIBLE"),
            Triple("Nube", "Tu servidor Casa o Rentado", "CONFIGURAR"),
            Triple("Automático", "Elige según conexión y coste", "RECOMENDADO")
        ).forEach { (nombre, detalle, estado) ->
            Placa43(Modifier.fillMaxWidth(), alTocar = { modo = nombre }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.tamanoContorno69(52).clip(forma42Chica)
                        .background(Brush.verticalGradient(listOf(Color(0xFF000000), Color(0xFF000000))))
                        .border(1.1.dp, if (modo == nombre) Color(LocalTema48.current.colorContorno) else Color(LocalTema48.current.colorContorno).copy(alpha = .55f), forma42Chica),
                        contentAlignment = Alignment.Center) {
                        Icon(when (nombre) { "Local" -> Icons.Filled.PhoneAndroid
                            "Online" -> Icons.Filled.Cloud; "Nube" -> Icons.Filled.CloudUpload
                            else -> Icons.Filled.AutoMode }, null, tint = Ambar41) }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text(nombre, color = Crema42, fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold, maxLines = 1,
                            softWrap = false, modifier = Modifier.fillMaxWidth())
                        Text(detalle, color = Suave43, fontSize = 12.sp,
                            modifier = Modifier.fillMaxWidth())
                    }
                    Chip43(if (modo == nombre) "ACTIVO" else estado, elegido = modo == nombre, modifier = Modifier.widthIn(max = 130.dp))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("MODO ACTUAL", modo, Modifier.weight(1f))
            Dato43("VELOCIDAD", if (modo == "Local") "instantánea" else "red",
                Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("PRIVACIDAD", if (modo == "Local") "total" else "con consentimiento",
                Verde43, Modifier.weight(1f))
            Dato43("COSTE", if (modo == "Local") "$0" else "con límite",
                Modifier.weight(1f))
        }
        if (guardado) Text("Modo guardado: $modo.", color = Verde43, fontWeight = FontWeight.Bold)
        Boton43("GUARDAR MODO") {
            vm.guardarAjustes(state.ajustes.copy(modoIA = modo.uppercase().replace("Á", "A"))); guardado = true }
    }
}
