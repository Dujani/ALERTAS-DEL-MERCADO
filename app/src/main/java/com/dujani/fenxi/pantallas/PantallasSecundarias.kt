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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import android.content.Intent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable fun P025(state: UiState, vm: CryptoViewModel, nav: Nav43, def: AssetDef, cambiarDef: (AssetDef) -> Unit) {
    val ia = state.iaAnalisis?.takeIf { it.assetId == def.id }
    val q = state.quotes[def.id]
    val serie = cierres43(state, def.id)
    val evidencias: List<Triple<String, String, Int>> = ia?.evidencias?.map {
        Triple(it.titulo, it.detalle, if (it.aFavor == true) 80 else 35)
    } ?: listOfNotNull(
        q?.let { Triple("Variación 24 h " + formatoVariacion(it.variacion24h),
            if (it.variacion24h >= 0) "A favor" else "En contra",
            (50 + it.variacion24h * 6).toInt().coerceIn(5, 95)) },
        rsi(serie)?.let { Triple("RSI " + "%.1f".format(it),
            if (it in 45.0..70.0) "Zona sana" else "Extremo",
            if (it in 45.0..70.0) 72 else 38) },
        q?.volumenRatio?.let { Triple("Volumen x" + "%.2f".format(it),
            if (it >= 1) "Confirmado" else "Débil",
            (it * 55).toInt().coerceIn(5, 95)) }
    )
    Cuerpo43 {
        // Fase 71: el boton BTC/USD abre la lista de todos los
        // mercados y la IA analiza el elegido automaticamente.
        SelectorMercado71(state, vm, def, cambiarDef,
            "${evidencias.size} evidencias")
        // Fase 71: grafico PRECIO Y EVIDENCIAS debajo del boton.
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("PRECIO Y EVIDENCIAS")
            Grafico43(q?.serie ?: serie, velas = true, def = def, precioActual = q?.precio)
        } }
        if (ia != null) InfoAnalisis71(ia, state, def)
        if (evidencias.isEmpty()) SinDato43("SIN COTIZACIÓN NI ANÁLISIS: NO HAY EVIDENCIAS QUE MOSTRAR.")
        evidencias.forEach { (texto, estado, pct) ->
            Placa43(Modifier.fillMaxWidth()) { Column {
                Row { Text(texto, color = Crema42, fontSize = 16.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("$pct%", color = if (pct >= 50) Verde43 else Rojo43,
                        fontWeight = FontWeight.ExtraBold) }
                Barra43(pct / 100f, if (pct >= 50) Verde43 else Rojo43)
                Text(estado, color = Suave43, fontSize = 12.sp)
            } }
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Icon(Icons.Filled.Verified, null, tint = Verde43)
                Spacer(Modifier.width(8.dp)); Etiqueta43("FUENTES VERIFICADAS") }
            Text(state.estados.filter { it.ok }.joinToString(" · ") { it.nombre }
                .ifBlank { "Sin fuentes comprobadas en esta sesión" },
                color = Crema42, fontSize = 14.sp)
            if (ia != null) Text("INVALIDACIÓN: " + ia.invalidacion,
                color = Suave43, fontSize = 12.sp)
        } }
        Boton43("VER ANÁLISIS COMPLETO") { nav.ir("023") }
    }
}

@Composable fun P026(state: UiState, vm: CryptoViewModel, nav: Nav43, def: AssetDef, cambiarDef: (AssetDef) -> Unit) {
    val conjunto = generarEscenarios(def, state.quotes[def.id],
        cierres43(state, def.id),
        state.expedientes.count { def.id in it.activos },
        state.miedoCodicia?.valor, System.currentTimeMillis())
    Cuerpo43 {
        // Fase 71: el boton BTC/USD abre la lista de todos los
        // mercados y la IA analiza el elegido automaticamente.
        SelectorMercado71(state, vm, def, cambiarDef, "SUMAN 100%")
        // Fase 71: grafico PROYECCIÓN DE PRECIO debajo del boton.
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("PROYECCIÓN DE PRECIO")
            Grafico43(cierres43(state, def.id), velas = true, def = def, precioActual = state.quotes[def.id]?.precio)
            Text("PROBABILIDAD ESTIMADA POR REGLAS VISIBLES; NO ES UNA PROMESA DE RESULTADO.",
                color = Suave43, fontSize = 12.sp)
        } }
        state.iaAnalisis?.takeIf { it.assetId == def.id }
            ?.let { InfoAnalisis71(it, state, def) }
        if (conjunto == null)
            SinDato43("SERIE INSUFICIENTE (30 CIERRES REALES) PARA ESCENARIOS CON PROBABILIDAD POR REGLAS VISIBLES.")
        conjunto?.escenarios?.forEach { e ->
            val color = when (e.nombre) { "ALCISTA" -> Verde43; "BAJISTA" -> Rojo43
                else -> Ambar41 }
            Placa43(Modifier.fillMaxWidth()) { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(when (e.nombre) { "ALCISTA" -> Icons.Filled.TrendingUp
                        "BAJISTA" -> Icons.Filled.TrendingDown
                        else -> Icons.Filled.TrendingFlat }, null, tint = color)
                    Spacer(Modifier.width(9.dp))
                    Text(e.nombre.uppercase(), color = Crema42, fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    Text("${e.probabilidadPct}%", color = color, fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
                Barra43(e.probabilidadPct / 100f, color)
                Text(e.descripcion, color = Crema42, fontSize = 14.sp)
                Text(e.rangoTexto + " · Invalidación: " + e.invalidacion,
                    color = Suave43, fontSize = 12.sp)
            } }
        }
        Boton43("CREAR ALERTA DE ESCENARIO") { nav.crearAlerta(def) }
    }
}

@Composable fun P027(state: UiState, nav: Nav43) {
    // Sin TODAS/COMPRA/VENTA/ALTA: lista completa directa.
    // Todo el mercado: universo real de los diez mercados
    // mas los seguidos, senales para todos con cotizacion.
    // Fase 100 optimizacion extra: entrar con lo guardado sin
    // esperar fuentes, calcular en segundo plano y por activo
    // (solo recalcula el que cambio precio/variacion), pintar
    // primero lo visible y el resto por partes al bajar.
    val huella100 = state.quotes.entries
        .joinToString("|") { it.key + ":" + it.value.precio +
            ":" + it.value.variacion24h }
    val puntuaciones = calculoSegundoPlano92(
        "oportunidad100|" + huella100,
        CacheCalculo92.obtener<List<PuntuacionActivo>>(
            "oportunidad100-ultima") ?: emptyList()) {
        val lista = (SelectorMercadoCore.universo71()
        .map { it.second } + activos43(state))
        .distinctBy { it.id }.mapNotNull { def ->
        state.quotes[def.id]?.let { q ->
            val claveP = "punt100|" + def.id + "|" + q.precio +
                "|" + q.variacion24h
            CacheCalculo92.obtener<PuntuacionActivo>(claveP)
                ?: puntuarActivo(def, q, cierres43(state, def.id),
                    state.expedientes.count { def.id in it.activos })
                    .also { CacheCalculo92.guardar(claveP, it) } } }
        .sortedByDescending { it.oportunidad }
        CacheCalculo92.guardar("oportunidad100-ultima", lista)
        lista }
    val (visibles100, mas100) = listaPorPartes92(
        puntuaciones, "oportunidad100", 6)
    Cuerpo43 {
        if (puntuaciones.isEmpty())
            SinDato43("SIN COTIZACIONES PARA PUNTUAR OPORTUNIDADES.")
        visibles100.forEachIndexed { i, p ->
          key(p.def.id) {
            // Fase 100: simbolo, nombre e icono reales del
            // mercado de la tarjeta, nunca BTC fijo.
            val def = p.def
            val q = state.quotes[p.def.id]
            Placa43(Modifier.fillMaxWidth(), alTocar = { nav.abrirActivo(def) }) { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}", color = Ambar41, fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(9.dp)); IconoActivo43(def.simbolo, 48)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${def.simbolo}/USDT", color = Crema42, fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text(def.nombre, color = Suave43, fontSize = 12.sp,
                            maxLines = 1)
                        Text(precio43(def, q) + " · " +
                            (q?.let { formatoVariacion(it.variacion24h) } ?: "SIN DATO"),
                            color = Suave43, fontSize = 13.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        val alcistaBarra = senalIA39(def, q)?.alcista
                            ?: (p.oportunidad >= p.riesgo)
                        Text("${p.oportunidad}%",
                            color = if (alcistaBarra) Verde43 else Rojo43,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text("CONFIANZA", color = Suave43, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(7.dp))
                // OPORTUNIDAD centrado y alineado con su barra.
                Text("OPORTUNIDAD " + p.oportunidad + " %",
                    color = if ((senalIA39(def, q)?.alcista
                            ?: (p.oportunidad >= p.riesgo)))
                        Verde43 else Rojo43,
                    fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
                // Barra verde alcista, roja bajista.
                Barra43(p.oportunidad / 100f,
                    if ((senalIA39(def, q)?.alcista
                            ?: (p.oportunidad >= p.riesgo)))
                        Verde43 else Rojo43)
                Text("Riesgo ${p.riesgo}/100 · hipótesis con invalidación, no recomendación",
                    color = Suave43, fontSize = 11.sp)
                senalIA39(def, q)?.let { senal ->
                    Spacer(Modifier.height(7.dp))
                    // Boton compra/venta segun la senal real.
                    Chip43(if (senal.alcista) "↑ COMPRA / LARGO"
                        else "↓ VENTA / CORTO", elegido = false,
                        color = if (senal.alcista) Verde43 else Rojo43,
                        modifier = Modifier.fillMaxWidth()) {
                        nav.abrirActivo(def) }
                    Spacer(Modifier.height(7.dp))
                    // Entrada, objetivo y stop centrados.
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Dato43("ENTRADA",
                            formatoPrecio(senal.entrada,
                                MayusculasCore.decimales63(senal.entrada)),
                            Crema42, Modifier.weight(1f))
                        Dato43("OBJETIVO",
                            formatoPrecio(senal.objetivo,
                                MayusculasCore.decimales63(senal.objetivo)),
                            Verde43, Modifier.weight(1f))
                        Dato43("STOP",
                            formatoPrecio(senal.stopLoss,
                                MayusculasCore.decimales63(senal.stopLoss)),
                            Rojo43, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(7.dp))
                    // FUERZA centrada, alcista o bajista.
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
          }
        }
        if (visibles100.size < puntuaciones.size)
            Boton43("VER MÁS OPORTUNIDADES (" +
                visibles100.size + "/" + puntuaciones.size +
                ")") { mas100() }
        Boton43("ACTIVAR RADAR IA") { nav.ir("002") }
    }
}

@Composable fun P028(state: UiState, nav: Nav43, def: AssetDef) {
    val q = state.quotes[def.id]
    var capital by remember { mutableFloatStateOf(1000f) }
    var riesgo by remember { mutableFloatStateOf(2f) }
    var apalancamiento by remember { mutableFloatStateOf(1f) }
    var resultado by remember { mutableStateOf<ResultadoSimulacion?>(null) }
    val senal = senalIA39(def, q)
    Cuerpo43 {
        Placa43(Modifier.fillMaxWidth()) { Row(verticalAlignment = Alignment.CenterVertically) {
            IconoActivo43(def.simbolo, 52); Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text("${def.simbolo}/USDT", color = Crema42, fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text("SIMULACIÓN SIN DINERO REAL", color = Suave43, fontSize = 12.sp)
            }
            Text(precio43(def, q), color = Crema42, fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold)
        } }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("CAPITAL", "$${capital.toInt()}", Modifier.weight(1f))
            Dato43("ENTRADA", senal?.let { formatoPrecio(it.entrada, 0) } ?: "SIN DATO",
                Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("OBJETIVO", senal?.let { formatoPrecio(it.objetivo, 0) } ?: "SIN DATO",
                Verde43, Modifier.weight(1f))
            Dato43("STOP LOSS", senal?.let { formatoPrecio(it.stopLoss, 0) } ?: "SIN DATO",
                Rojo43, Modifier.weight(1f))
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Text("CAPITAL", color = Suave43, modifier = Modifier.weight(1f))
                Text("$${capital.toInt()}", color = Ambar41, fontWeight = FontWeight.ExtraBold) }
            Deslizador43(capital, 100f..10000f) { capital = it }
            Row { Text("RIESGO POR OPERACIÓN", color = Suave43, modifier = Modifier.weight(1f))
                Text("${"%.1f".format(riesgo)}%", color = Ambar41, fontWeight = FontWeight.ExtraBold) }
            Deslizador43(riesgo, 0.5f..5f) { riesgo = it }
            Row { Text("APALANCAMIENTO", color = Suave43, modifier = Modifier.weight(1f))
                Text("X${apalancamiento.toInt()}", color = Ambar41, fontWeight = FontWeight.ExtraBold) }
            Deslizador43(apalancamiento, 1f..10f) { apalancamiento = it }
        } }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("VENTANAS HISTÓRICAS REALES")
            Grafico43(cierres43(state, def.id), velas = true, def = def, precioActual = state.quotes[def.id]?.precio)
        } }
        resultado?.let { r ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Dato43("MEDIANA", formatoVariacion(r.retornoNeutralPct), Verde43, Modifier.weight(1f))
                Dato43("PEOR VENTANA", formatoVariacion(r.retornoBajistaPct), Rojo43, Modifier.weight(1f))
                Dato43("VENTANAS", "${r.ventanas}", Modifier.weight(1f))
            }
            SinDato43(r.aviso)
        }
        Boton43("SIMULAR OPERACIÓN") {
            resultado = simularHistorico(def.simbolo, cierres43(state, def.id),
                capital.toDouble(), RiesgoSimulador.MODERADO, 3,
                q?.fuente ?: "serie real")
        }
    }
}

@Composable fun P029(state: UiState, nav: Nav43) {
    val casos = casos43(state)
    val resumen = resumirCasos(casos)
    val precision = resumen.precisionPct?.toInt() ?: 0
    Cuerpo43 {
        Placa43(Modifier.fillMaxWidth()) { Column(
            horizontalAlignment = Alignment.CenterHorizontally) {
            Etiqueta43("PUNTUACIÓN GENERAL")
            Anillo43(precision, "precisión medida")
            Text("${resumen.aciertos} aciertos de ${resumen.cerrados} casos cerrados" +
                if (resumen.cerrados == 0) " · sin casos todavía" else "",
                color = Suave43, fontSize = 13.sp)
        } }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("PRECISIÓN", resumen.precisionPct?.let { "${it.toInt()}%" } ?: "sin casos",
                Verde43, Modifier.weight(1f))
            Dato43("CASOS", "${resumen.total}", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("FALLOS", "${resumen.fallos}", Rojo43, Modifier.weight(1f))
            Dato43("SIN RESULTADO", "${resumen.sinResultado}", Modifier.weight(1f))
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("RENDIMIENTO POR PERIODO")
            val serie = precisionEnElTiempo(casos)
            if (serie.size < 2) Text("SIN CASOS CERRADOS SUFICIENTES PARA LA CURVA DE PRECISIÓN.",
                color = Suave43, fontSize = 13.sp)
            else Grafico43(serie)
        } }
        Fila43(Icons.Filled.Assessment, "Última evaluación",
            "Casos de alertas e IA contra precios reales posteriores",
            hora43(state.ultimaActualizacion), alTocar = { nav.ir("030") })
        Boton43("VER INFORME COMPLETO") { nav.ir("042") }
    }
}

@Composable fun P030(state: UiState, nav: Nav43) {
    val casos = casos43(state)
    val resumen = resumirCasos(casos)
    Cuerpo43 {
        Placa43(Modifier.fillMaxWidth()) { Row(verticalAlignment = Alignment.CenterVertically) {
            Anillo43(resumen.precisionPct?.toInt() ?: 0, "precisión total", 124)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row { Icon(Icons.Filled.CheckCircle, null, tint = Verde43)
                    Spacer(Modifier.width(8.dp))
                    Text("Aciertos ${resumen.aciertos}", color = Crema42,
                        fontWeight = FontWeight.Bold) }
                Row { Icon(Icons.Filled.Cancel, null, tint = Rojo43)
                    Spacer(Modifier.width(8.dp))
                    Text("Fallos ${resumen.fallos}", color = Crema42,
                        fontWeight = FontWeight.Bold) }
                Row { Icon(Icons.Filled.HourglassEmpty, null, tint = Ambar41)
                    Spacer(Modifier.width(8.dp))
                    Text("Sin resultado ${resumen.sinResultado}", color = Crema42,
                        fontWeight = FontWeight.Bold) }
            }
        } }
        if (casos.isEmpty())
            SinDato43("SIN CASOS CERRADOS: LA PRECISIÓN SE MIDE SOLO CONTRA PRECIOS REALES POSTERIORES.")
        Etiqueta43("ÚLTIMOS RESULTADOS", Ambar41, 13)
        casos.take(5).forEach { c ->
            Fila43(if (c.resultado == ResultadoCaso.ACIERTO) Icons.Filled.CheckCircle
                   else Icons.Filled.Cancel,
                "${c.simbolo} · ${c.tipo}",
                c.variacionPct?.let { formatoVariacion(it) } ?: "sin precio posterior",
                c.resultado.name,
                if (c.resultado == ResultadoCaso.ACIERTO) Verde43 else Rojo43)
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("PRECISIÓN EN EL TIEMPO")
            val serie = precisionEnElTiempo(casos)
            if (serie.size < 2) Text("CURVA DISPONIBLE AL CERRAR MÁS CASOS REALES.",
                color = Suave43, fontSize = 13.sp)
            else Grafico43(serie)
        } }
        Boton43("VER HISTORIAL COMPLETO") { nav.ir("029") }
    }
}

@Composable fun P031(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    val casos = casos43(state)
    val tramos = calibracionPorTramos(casos)
    val error = errorCalibracion(tramos)
    var umbral by remember { mutableFloatStateOf(state.ajustes.nivelMinimoNotificacion.toFloat()) }
    var sensibilidad by remember(state.ajustes.umbralZAnomalia) { mutableFloatStateOf(state.ajustes.umbralZAnomalia.toFloat()) }
    var guardado by remember { mutableStateOf(false) }
    Cuerpo43 {
        Placa43(Modifier.fillMaxWidth()) { Column(
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text("CONFIANZA CALIBRADA", color = Ambar41, fontSize = 13.sp,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth())
            Medidor43(error?.let { (100 - it).toInt().coerceIn(0, 100) } ?: 0,
                etiquetaFiabilidad(error, tramos.sumOf { it.n }))
            // Error medio real centrado, ademas del estado.
            Text(error?.let {
                    "ERROR MEDIO REAL ${"%.1f".format(it)} PUNTOS · ESTADO " +
                    etiquetaFiabilidad(error, tramos.sumOf { t -> t.n }) +
                    " · n=${tramos.sumOf { t -> t.n }} CASOS CERRADOS" }
                ?: "SIN CASOS CERRADOS: NO SE CALIBRA CON DATOS INVENTADOS · ESTADO SIN DATOS",
                color = if (error != null && error <= 10) Verde43 else Rojo43,
                fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        } }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Text("UMBRAL DE NOTIFICACIÓN", color = Suave43, modifier = Modifier.weight(1f))
                Text("${umbral.toInt()}", color = Ambar41, fontWeight = FontWeight.ExtraBold) }
            Deslizador43(umbral, 0f..100f) { umbral = it }
            Row { Text("SENSIBILIDAD DE ANOMALÍAS", color = Suave43, modifier = Modifier.weight(1f))
                Text("${"%.1f".format(state.ajustes.umbralZAnomalia)} · " +
                    nivelSensibilidad56(state.ajustes.umbralZAnomalia),
                    color = Ambar41, fontWeight = FontWeight.ExtraBold) }
            Deslizador43(state.ajustes.umbralZAnomalia.toFloat(), 1.5f..4f) {
                sensibilidad = it
                vm.guardarAjustes(state.ajustes.copy(
                    umbralZAnomalia = RadarAjustesCore.sensibilidad54(it.toDouble()))) }
        } }
        PanelAprendizajeProgresivo56(casos)
        Etiqueta43("PRECISIÓN POR CONFIANZA", Ambar41, 13)
        tramos.forEach { t ->
            Placa43(Modifier.fillMaxWidth()) { Column {
                Row { Text("${t.desde}–${t.hasta}% · n=${t.n}", color = Crema42,
                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text(t.realPct?.let { "real ${it.toInt()}%" } ?: "sin casos",
                        color = Ambar41, fontWeight = FontWeight.ExtraBold) }
                Barra43(((t.realPct ?: 0.0) / 100).toFloat(),
                    if ((t.errorPct ?: 0.0) <= 10) Verde43 else Rojo43)
            } }
        }
        if (guardado) Text("CALIBRACIÓN GUARDADA EN AJUSTES.", color = Verde43,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth())
        // CALIBRAR en rojo; CALIBRADO en verde al calibrar o si el
        // error medio real ya es bueno con muestra suficiente.
        val calibrado = guardado ||
            (error != null && error <= 10 && tramos.sumOf { it.n } >= 10)
        BotonColor56(if (calibrado) "CALIBRADO" else "CALIBRAR",
            if (calibrado) Verde43 else Rojo43) {
            vm.guardarAjustes(state.ajustes.copy(
                nivelMinimoNotificacion = umbral.toInt(),
                umbralZAnomalia = state.ajustes.umbralZAnomalia))
            guardado = true
        }
    }
}

@Composable fun P032(state: UiState, nav: Nav43) {
    val casos = casos43(state)
    val tramos = calibracionPorTramos(casos)
    val propuestas = propuestasAprendizaje(tramos)
    val nivel = (casos.size / 5 + 1).coerceAtMost(20)
    Cuerpo43 {
        Placa43(Modifier.fillMaxWidth()) { Column(
            horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(140.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    for (i in 1..3) drawCircle(Cobre41.copy(alpha=.45f),
                        size.minDimension / 2f * i / 3f, center, style = Stroke(2f))
                    for (i in 0 until 8) {
                        val ang = i * 45.0 * PI / 180.0
                        val p = Offset(center.x + (size.minDimension * .45f * cos(ang)).toFloat(),
                            center.y + (size.minDimension * .45f * sin(ang)).toFloat())
                        drawLine(Ambar41.copy(alpha=.5f), center, p, 1.6f)
                        drawCircle(Ambar41, 5f, p)
                    }
                }
                Icon(Icons.Filled.Psychology, null, tint = Ambar41,
                    modifier = Modifier.size(72.dp))
            }
            Text("Nivel $nivel", color = Crema42, fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold)
            Barra43((casos.size % 5) / 5f)
            Text("${casos.size} casos medidos · mejora solo con muestra real",
                color = Suave43, fontSize = 12.sp)
        } }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("SEÑALES", "${state.alertas.size}", Modifier.weight(1f))
            Dato43("PATRONES", "${propuestas.size}", Modifier.weight(1f))
            Dato43("PRECISIÓN", resumirCasos(casos).precisionPct
                ?.let { "${it.toInt()}%" } ?: "sin casos", Verde43, Modifier.weight(1f))
        }
        PanelAprendizajeProgresivo56(casos)
        Etiqueta43("LO QUE HA APRENDIDO", Ambar41, 13)
        if (propuestas.isEmpty())
            SinDato43("SIN PROPUESTAS: HACEN FALTA AL MENOS 10 CASOS CERRADOS POR TRAMO Y ERROR ≥10 PUNTOS.")
        propuestas.take(4).forEach { p ->
            Fila43(Icons.Filled.School, p.titulo, p.detalle, "propuesta")
        }
        Boton43("ACTUALIZAR APRENDIZAJE") { nav.ir("031") }
    }
}

@Composable fun P033(state: UiState, nav: Nav43, vm: CryptoViewModel? = null) {
    val servidor = state.servidor ?: EstadoServidor(false)
    Cuerpo43 {
        if (!servidor.conectado) Proximamente43()
        // Fase 53: mismo diseno de radar que Contagio.
        PanelRadar51(state, "ESTADO DE VIGILANCIA",
            if (servidor.conectado) "● CONECTADO" else "SIN SERVIDOR",
            if (servidor.conectado) Verde43 else Rojo43, vm = vm)
        Text(servidor.detalle.uppercase(), color = Suave43, fontSize = 13.sp)
        listOf(
            Triple(Icons.Filled.Cloud, "Vigilancia 24/7 con la app cerrada",
                if (servidor.conectado) "activa en tu servidor" else "requiere tu servidor Casa/Rentado"),
            Triple(Icons.Filled.Notifications, "Alertas push inmediatas",
                if ((state.servidor?.fcmConfigurado == true || state.fcmTokenRegistrado)) "Firebase configurado" else "requiere tu proyecto Firebase"),
            Triple(Icons.Filled.Sync, "Sincronización de reglas",
                if (servidor.conectado) "${servidor.reglasServidor} reglas en servidor"
                else "sin servidor que sincronizar")
        ).forEach { (icono, titulo, detalle) ->
            Fila43(icono, titulo, detalle,
                if (servidor.conectado) "ACTIVO" else "PRÓXIMAMENTE",
                if (servidor.conectado) Verde43 else Rojo43)
        }
        SinDato43("RESPALDO DECLARADO: WORKMANAGER REVISA CADA 15 MIN EN EL TELÉFONO; SIN SERVIDOR NO HAY 24/7 REAL CON LA APP CERRADA.")
        Boton43("CONECTAR SERVIDOR") { nav.ir("034") }
    }
}

@Composable fun P034(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    val s = state.servidor ?: EstadoServidor(false)
    var comprobando by remember { mutableStateOf(false) }
    Cuerpo43 {
        if (!s.conectado) Proximamente43()
        listOf(
            Triple(Icons.Filled.Dns, "Servidor", s.nombre.ifBlank { "sin conectar" }),
            Triple(Icons.Filled.Storage, "Base de datos",
                if (s.baseDatosOk) "operativa" else "sin comprobar"),
            Triple(Icons.Filled.PrecisionManufacturing, "Motor de reglas",
                if (s.conectado) "${s.reglasServidor} reglas" else "en espera"),
            Triple(Icons.Filled.Sync, "Sincronización",
                if (s.conectado) "latencia ${s.latenciaMs} ms" else "sin servidor")
        ).forEach { (icono, titulo, detalle) ->
            Fila43(icono, titulo, detalle, if (s.conectado) "OK" else "PRÓXIMAMENTE",
                if (s.conectado) Verde43 else Rojo43)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("API", if (s.conectado) "v${s.version}" else "sin servidor",
                Modifier.weight(1f))
            Dato43("HISTORIAL", "${state.alertas.size} alertas", Modifier.weight(1f))
            Dato43("USUARIOS", "solo tú", Modifier.weight(1f))
        }
        SinDato43("BACKEND FASTAPI + POSTGRESQL INCLUIDO EN EL REPOSITORIO (BACKEND/): SE DESPLIEGA EN TU CASA O RENTADO CON TU TOKEN Y HTTPS. SIN DESPLEGARLO NO HAY 24/7 REAL.")
        if (comprobando) Text("COMPROBANDO SERVIDOR…", color = Ambar41,
            fontWeight = FontWeight.Bold)
        Boton43("CONFIGURAR SERVIDOR") { comprobando = true; vm.comprobarServidor() }
    }
}

@Composable fun P035(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    var push by remember { mutableStateOf(state.ajustes.pushCriticasInmediatas) }
    var resumen by remember { mutableStateOf(state.ajustes.pushResumenDiario) }
    var silencio by remember { mutableStateOf(state.ajustes.pushSilencioNocturno) }
    Cuerpo43 {
        if (!(state.servidor?.fcmConfigurado == true || state.fcmTokenRegistrado)) Proximamente43()
        Placa43(Modifier.fillMaxWidth()) { Column(
            horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    for (i in 1..3) drawCircle(Cobre41.copy(alpha=.4f),
                        size.minDimension / 2f * i / 3f, center, style = Stroke(2f))
                }
                Icon(Icons.Filled.Notifications, null, tint = Ambar41,
                    modifier = Modifier.size(64.dp))
            }
            Text(if ((state.servidor?.fcmConfigurado == true || state.fcmTokenRegistrado)) "Firebase configurado"
                 else "Sin proyecto Firebase conectado",
                color = Crema42, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text("EL TOKEN PUSH SOLO EXISTE CON TU PROYECTO FIREBASE; NO SE INVENTA.",
                color = Suave43, fontSize = 12.sp)
        } }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("PUSH", if ((state.servidor?.fcmConfigurado == true || state.fcmTokenRegistrado)) "activo" else "PRÓXIMAMENTE",
                if ((state.servidor?.fcmConfigurado == true || state.fcmTokenRegistrado)) Verde43 else Rojo43, Modifier.weight(1f))
            Dato43("TOKEN", if (state.fcmTokenRegistrado) "registrado" else "sin token",
                Modifier.weight(1f))
            Dato43("PRUEBA", "local", Modifier.weight(1f))
        }
        Etiqueta43("TIPO DE AVISOS", Ambar41, 13)
        listOf(
            Triple("Críticas inmediatas", push, 0),
            Triple("Resumen diario", resumen, 1),
            Triple("Silencio nocturno", silencio, 2)
        ).forEach { (titulo, activo, indice) ->
            val cambiar: (Boolean) -> Unit = { v ->
                when (indice) { 0 -> push = v; 1 -> resumen = v; else -> silencio = v } }
            Placa43(Modifier.fillMaxWidth()) { Row(verticalAlignment = Alignment.CenterVertically) {
                Text(titulo, color = Crema42, fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Interruptor43(activo, cambiar)
            } }
        }
        Boton43("GUARDAR AVISOS") {
            vm.guardarAjustes(state.ajustes.copy(
                pushCriticasInmediatas = push, pushResumenDiario = resumen,
                pushSilencioNocturno = silencio))
            vm.refrescarTokenFcm()
        }
    }
}

@Composable fun P036(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    val salud = saludGeneral(state.estados, System.currentTimeMillis())
    Cuerpo43 {
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("ESTADO GENERAL")
            Medidor43(salud ?: 0, if (salud == null) "sin comprobar" else "salud del sistema")
            Text("${state.estados.count { it.ok }}/${state.estados.size} fuentes operativas · latencia real medida",
                color = Suave43, fontSize = 12.sp)
        } }
        if (state.diagnosticos.isEmpty())
            SinDato43("EJECUTA EL DIAGNÓSTICO PARA MEDIR CADA FUENTE CON SU LATENCIA REAL.")
        state.diagnosticos.take(6).forEach { d ->
            Fila43(Icons.Filled.MonitorHeart, d.nombre, d.detalle,
                d.estado, when (d.estado) { "OPERATIVA" -> Verde43
                    "DEGRADADA" -> Ambar41 else -> Rojo43 })
        }
        listOf(
            Triple(Icons.Filled.Wifi, "Conexión",
                if (state.wsConectado) "WebSocket Kraken en vivo" else "sondeo HTTP"),
            Triple(Icons.Filled.Psychology, "IA",
                "modo " + state.ajustes.modoIA.lowercase()),
            Triple(Icons.Filled.Notifications, "Notificaciones",
                if ((state.servidor?.fcmConfigurado == true || state.fcmTokenRegistrado)) "push configurado" else "locales; push PRÓXIMAMENTE"),
            Triple(Icons.Filled.SystemUpdate, "Actualizaciones",
                "solo con release real publicada")
        ).forEach { (icono, titulo, detalle) -> Fila43(icono, titulo, detalle) }
        Boton43("EJECUTAR DIAGNÓSTICO") { vm.ejecutarDiagnostico() }
    }
}

@Composable fun P037(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    val latenciaMedia = state.estados.filter { it.ok }.map { it.latenciaMs }
        .takeIf { it.isNotEmpty() }?.average()?.toLong()
    Cuerpo43 {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("FUENTES ACTIVAS", "${state.estados.count { it.ok }}/${state.estados.size}",
                Verde43, Modifier.weight(1f))
            Dato43("LATENCIA MEDIA", latenciaMedia?.let { "$it ms" } ?: "sin medir",
                Modifier.weight(1f))
            Dato43("ACTUALIZADO", hora43(state.ultimaActualizacion), Modifier.weight(1f))
        }
        if (state.estados.isEmpty())
            SinDato43("SIN FUENTES COMPROBADAS EN ESTA SESIÓN: PULSA PROBAR CONEXIÓN.")
        state.estados.forEach { e ->
            Placa43(Modifier.fillMaxWidth()) { Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.tamanoContorno69(50).clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFF000000), Color(0xFF000000))))
                    .border(1.3.dp, if (e.ok) Verde43 else Rojo43, CircleShape),
                    contentAlignment = Alignment.Center) {
                    Text(e.nombre.take(1), color = Ambar41, fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold) }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(e.nombre.uppercase(), color = Crema42, fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text(e.cobertura.ifBlank { e.detalle }, color = Suave43,
                        fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(if (e.ok) "${e.latenciaMs} ms" else "error",
                        color = if (e.ok) Verde43 else Rojo43, fontWeight = FontWeight.ExtraBold)
                    Interruptor43(e.ok) { vm.actualizar() }
                }
            } }
        }
        Boton43("PROBAR CONEXIÓN") { vm.actualizar() }
    }
}

@Composable fun P038(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    var notificaciones by remember { mutableStateOf(state.ajustes.pushCriticasInmediatas) }
    var sonido by remember { mutableStateOf(state.ajustes.sonidoAlertas) }
    var vibracion by remember { mutableStateOf(state.ajustes.vibracionAlertas) }
    var intervalo by remember(state.ajustes.intervaloMin) { mutableFloatStateOf(state.ajustes.intervaloMin.toFloat()) }
    var sensibilidad by remember(state.ajustes.umbralZAnomalia) { mutableFloatStateOf(state.ajustes.umbralZAnomalia.toFloat()) }
    var guardado by remember { mutableStateOf(false) }
    var verTemas by remember { mutableStateOf(false) }
    var temaFuente by remember(state.ajustes.temaFuente) { mutableStateOf(state.ajustes.temaFuente) }
    var temaContorno by remember(state.ajustes.temaContorno) { mutableFloatStateOf(state.ajustes.temaContorno.toFloat()) }
    var temaAncho by remember(state.ajustes.temaAnchoControles) { mutableFloatStateOf(state.ajustes.temaAnchoControles.toFloat()) }
    var verModificarFuentes by remember { mutableStateOf(false) }
    var verApis by remember { mutableStateOf(false) }
    var verApisGratuitas by remember { mutableStateOf(false) }
    var verApisIa by remember { mutableStateOf(false) }
    var verIaGratuita by remember { mutableStateOf(false) }
    var verIaLocal by remember { mutableStateOf(false) }
    var verMonedas by remember { mutableStateOf(false) }
    var verIdiomas by remember { mutableStateOf(false) }
    var verAcercaDe by remember { mutableStateOf(false) }
    // Fase 57: retroceder (boton o gesto) cierra primero la
    // ultima opcion abierta y vuelve al momento anterior,
    // sin salir de Ajustes ni saltar al menu principal.
    val ordenOpciones57 = remember { mutableStateListOf<String>() }
    fun alternar57(nombre: String, actual: Boolean, fijar: (Boolean) -> Unit) {
        fijar(!actual)
        if (!actual) { ordenOpciones57.remove(nombre); ordenOpciones57.add(nombre) }
        else ordenOpciones57.remove(nombre)
    }
    androidx.activity.compose.BackHandler(
        enabled = ordenOpciones57.isNotEmpty()) {
        when (ordenOpciones57.removeAt(ordenOpciones57.lastIndex)) {
            "monedas" -> verMonedas = false
            "idiomas" -> verIdiomas = false
            "temas" -> { verTemas = false; verModificarFuentes = false }
            "fuentes" -> verModificarFuentes = false
            "acerca" -> verAcercaDe = false
            "apis" -> verApis = false
            "apisGratuitas" -> verApisGratuitas = false
            "apisIa" -> verApisIa = false
            "iaGratuita" -> verIaGratuita = false
            "iaLocal" -> verIaLocal = false
        }
    }
    Cuerpo43 {
        listOf(
            Triple(Icons.Filled.Notifications, "Notificaciones", notificaciones),
            Triple(Icons.Filled.VolumeUp, "Sonido", sonido),
            Triple(Icons.Filled.Vibration, "Vibración", vibracion)
        ).forEach { (icono, titulo, activo) ->
            val cambiar: (Boolean) -> Unit = { v ->
                when (titulo) { "Notificaciones" -> notificaciones = v
                    "Sonido" -> sonido = v; else -> vibracion = v } }
            Placa43(Modifier.fillMaxWidth()) { Row(verticalAlignment = Alignment.CenterVertically) {
                // Fase 48: mismo contorno que IDIOMA/MONEDA/TEMA.
                Box(Modifier.tamanoContorno69(46).shadow(7.dp, forma42Chica,
                        spotColor = Color.Black.copy(alpha = .85f)).clip(forma42Chica)
                    .background(Brush.verticalGradient(listOf(IndustrialRetrofuturistaCore.metalOscuro, IndustrialRetrofuturistaCore.fondoSecundario)))
                    .border(1.1.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica),
                    contentAlignment = Alignment.Center) {
                    TexturaMetal44(.65f); MarcoMetal44(forma42Chica)
                    if (titulo == "Notificaciones") CampanaIndustrial54(34, activo)
                    else Icon(icono, null, tint = Ambar41, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(11.dp))
                Text(titulo.uppercase(), color = Crema42, fontSize = 17.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Interruptor43(activo, cambiar)
            } }
        }
        // Fase 57: Idioma universal, cualquier idioma, lista
        // industrial completa con busqueda.
        Fila43(Icons.Filled.Language, "Idioma",
            Idioma57.nombreDe(state.ajustes.idioma) +
                " · cualquier idioma",
            state.ajustes.idioma.uppercase(),
            alTocar = { alternar57("idiomas", verIdiomas) { verIdiomas = it } })
        if (verIdiomas) PanelIdiomas57(state, vm)
        Fila43(Icons.Filled.AttachMoney, "Moneda",
            Moneda56.nombreDe(state.ajustes.moneda) + " · convierte todas las cifras",
            state.ajustes.moneda.uppercase(),
            alTocar = { alternar57("monedas", verMonedas) { verMonedas = it } })
        if (verMonedas) PanelMonedas56(state, vm)
        Fila43(Icons.Filled.Palette, "TEMA", "COBRE INDUSTRIAL", "COBRE",
            alTocar = { alternar57("temas", verTemas) { verTemas = it } })
        if (verTemas) Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("TEMAS · COBRE INDUSTRIAL", TemaAjustesCore.naranja, 13)
            Spacer(Modifier.height(8.dp))
            // Fase 62: TIPO DE FUENTE con SISTEMA/SERIF/MONO/REDONDA
            // va dentro del boton FUENTES, en su ventana, no fuera.
            Chip43("FUENTES", elegido = verModificarFuentes, modifier = Modifier.fillMaxWidth()) {
                alternar57("fuentes", verModificarFuentes) { verModificarFuentes = it } }
            if (verModificarFuentes) {
                Spacer(Modifier.height(10.dp))
                // Fase 67: debajo del boton FUENTES, tamano
                // principal y tamano de descripcion con barras
                // 0-100, aplicados a toda la aplicacion.
                Row { Text("TAMAÑO PRINCIPAL", color = Suave43,
                        modifier = Modifier.weight(1f))
                    Text("${state.ajustes.tamanoFuentePrincipal} / 100",
                        color = Ambar41, fontWeight = FontWeight.ExtraBold) }
                Deslizador43(state.ajustes.tamanoFuentePrincipal
                    .toFloat(), 0f..100f) {
                    vm.guardarAjustes(state.ajustes.copy(
                        tamanoFuentePrincipal = it.toInt()
                            .coerceIn(0, 100))) }
                Row { Text("TAMAÑO DE DESCRIPCIÓN", color = Suave43,
                        modifier = Modifier.weight(1f))
                    Text("${state.ajustes.tamanoFuenteDescripcion} / 100",
                        color = Ambar41, fontWeight = FontWeight.ExtraBold) }
                Deslizador43(state.ajustes.tamanoFuenteDescripcion
                    .toFloat(), 0f..100f) {
                    vm.guardarAjustes(state.ajustes.copy(
                        tamanoFuenteDescripcion = it.toInt()
                            .coerceIn(0, 100))) }
                Text("EL TAMAÑO PRINCIPAL CAMBIA TÍTULOS Y BOTONES; " +
                    "EL DE DESCRIPCIÓN, LOS TEXTOS DE APOYO. SE " +
                    "APLICA AL MOMENTO EN TODA LA APLICACIÓN.",
                    color = Suave43, fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                Etiqueta43("TIPO DE FUENTE", Ambar41, 12)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    TemaAjustesCore.fuentes.forEach { f ->
                        Chip43(f, elegido = temaFuente == f,
                            modifier = Modifier.weight(1f)) {
                            temaFuente = f
                            vm.guardarAjustes(state.ajustes.copy(temaFuente = f))
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Etiqueta43("ESTILO DE FUENTE", Ambar41, 12)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    InstalacionFreellmapiCore.ESTILOS_FUENTE.forEach { estilo ->
                        Chip43(estilo,
                            elegido = state.ajustes.estiloFuente == estilo,
                            modifier = Modifier.weight(1f)) {
                            vm.guardarAjustes(state.ajustes.copy(
                                estiloFuente = estilo))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                PanelModificarFuentes54(state, vm)
            }
            Spacer(Modifier.height(10.dp))
            // Fase 56/68: sincronia total. El deslizador lee de
            // state.ajustes (unica fuente de verdad) y cada paso
            // entero se aplica y persiste al momento: pulgar,
            // numero y altura real de los contornos coinciden,
            // sin estado local que salte al recomponer.
            Row { Text("CONTORNO", color = Suave43, modifier = Modifier.weight(1f))
                Text("${state.ajustes.temaContorno} / 100", color = Ambar41,
                    fontWeight = FontWeight.ExtraBold) }
            Deslizador43(state.ajustes.temaContorno.toFloat(), 0f..100f) {
                temaContorno = it
                vm.guardarAjustes(state.ajustes.copy(
                    temaContorno = RadarAjustesCore.contorno54(it.toInt()))) }
            Row { Text(AlturaContornosCore.etiqueta68, color = Suave43,
                    modifier = Modifier.weight(1f))
                Text("${state.ajustes.temaAnchoControles} / 100", color = Ambar41,
                    fontWeight = FontWeight.ExtraBold) }
            Deslizador43(state.ajustes.temaAnchoControles.toFloat(), 0f..100f) {
                temaAncho = it
                vm.guardarAjustes(state.ajustes.copy(
                    temaAnchoControles = RadarAjustesCore.ancho54(it.toInt()))) }
            // Fase 78: COLOR DE CONTORNOS debajo de Altura,
            // en Temas, sin apartado independiente.
            Spacer(Modifier.height(10.dp))
            val color78 = state.ajustes.colorContorno
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("COLOR DE CONTORNOS", color = Suave43,
                    modifier = Modifier.weight(1f))
                Box(Modifier.size(34.dp).clip(forma42Chica)
                    .background(Color(color78))
                    .border(2.dp, Color(color78), forma42Chica))
                Spacer(Modifier.width(8.dp))
                Text(TemaAjustesCore.hexContorno78(color78), color = Ambar41,
                    fontWeight = FontWeight.ExtraBold)
            }
            val paleta78 = listOf(0xFFFF7A1A, 0xFFFF2D55, 0xFFFFCC00,
                0xFF2ED573, 0xFF00C2FF, 0xFF7A5CFF, 0xFFFF00E5,
                0xFFFFFFFF).map { it.toInt() }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                paleta78.forEach { c78 ->
                    Box(Modifier.weight(1f).height(38.dp).clip(forma42Chica)
                        .background(Color(c78))
                        .border(if (c78 == color78) 3.dp else 1.dp,
                            Color(c78), forma42Chica)
                        .clickable {
                            vm.guardarAjustes(state.ajustes.copy(
                                colorContorno = c78)) })
                }
            }
            val r78 = android.graphics.Color.red(color78)
            val g78 = android.graphics.Color.green(color78)
            val b78 = android.graphics.Color.blue(color78)
            listOf(Triple("ROJO RGB", r78, 0), Triple("VERDE RGB", g78, 1),
                Triple("AZUL RGB", b78, 2)).forEach { (et, valor, canal) ->
                Row { Text(et, color = Suave43, modifier = Modifier.weight(1f))
                    Text("$valor / 255", color = Ambar41,
                        fontWeight = FontWeight.ExtraBold) }
                Deslizador43(valor.toFloat(), 0f..255f) { v ->
                    val nv = v.toInt().coerceIn(0, 255)
                    val nuevo = android.graphics.Color.rgb(
                        if (canal == 0) nv else r78,
                        if (canal == 1) nv else g78,
                        if (canal == 2) nv else b78)
                    vm.guardarAjustes(state.ajustes.copy(
                        colorContorno = nuevo)) }
            }
            val hsv78 = FloatArray(3).also {
                android.graphics.Color.colorToHSV(color78, it) }
            listOf(Triple("TONO HSV", hsv78[0], 360f),
                Triple("SATURACIÓN HSV", hsv78[1] * 100, 100f),
                Triple("BRILLO HSV", hsv78[2] * 100, 100f)
            ).forEachIndexed { idx, (et, valor, maximo) ->
                Row { Text(et, color = Suave43, modifier = Modifier.weight(1f))
                    Text("${valor.toInt()}", color = Ambar41,
                        fontWeight = FontWeight.ExtraBold) }
                Deslizador43(valor, 0f..maximo) { v ->
                    val h = hsv78.copyOf()
                    h[idx] = if (idx == 0) v else v / 100f
                    vm.guardarAjustes(state.ajustes.copy(
                        colorContorno =
                            android.graphics.Color.HSVToColor(h))) }
            }
            var hex78 by remember(color78) {
                mutableStateOf(TemaAjustesCore.hexContorno78(color78)) }
            Campo52(hex78, { hex78 = it }, "CÓDIGO HEX #RRGGBB")
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Chip43("APLICAR HEX", modifier = Modifier.weight(1f)) {
                    val limpio = hex78.trim().removePrefix("#")
                    limpio.toIntOrNull(16)?.let { rgb ->
                        if (limpio.length == 6) vm.guardarAjustes(
                            state.ajustes.copy(colorContorno =
                                (0xFF000000L or rgb.toLong()).toInt())) }
                }
                Chip43("RESTABLECER", modifier = Modifier.weight(1f)) {
                    vm.guardarAjustes(state.ajustes.copy(
                        colorContorno = 0xFFFF7A1A.toInt())) }
            }
            Text("COLOR GLOBAL DE TODOS LOS CONTORNOS, 24 BITS, " +
                "INDEPENDIENTE DE LA ALTURA. NO CAMBIA TEXTOS, " +
                "FONDOS NI VELAS.",
                color = Suave43, fontSize = 11.sp)
            Text("SE APLICA AL MOMENTO Y PERSISTE AL REABRIR.",
                color = Suave43, fontSize = 11.sp)
        } }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Text("INTERVALO DE REVISIÓN", color = Suave43, modifier = Modifier.weight(1f))
                Text("${intervalo.toInt()} min", color = Ambar41, fontWeight = FontWeight.ExtraBold) }
            Deslizador43(intervalo, 1f..60f) {
                intervalo = it
                vm.guardarAjustes(state.ajustes.copy(
                    intervaloMin = RadarAjustesCore.intervalo54(it.toInt()))) }
            Row { Text("SENSIBILIDAD IA / ANOMALÍAS", color = Suave43,
                    modifier = Modifier.weight(1f))
                Text("${"%.1f".format(state.ajustes.umbralZAnomalia)} · " +
                    nivelSensibilidad56(state.ajustes.umbralZAnomalia),
                    color = Ambar41, fontWeight = FontWeight.ExtraBold) }
            Deslizador43(state.ajustes.umbralZAnomalia.toFloat(), 1.5f..4f) {
                sensibilidad = it
                vm.guardarAjustes(state.ajustes.copy(
                    umbralZAnomalia = RadarAjustesCore.sensibilidad54(it.toDouble()))) }
        } }
        // Fase 55: Administracion de APIs universal en Ajustes.
        Fila43(Icons.Filled.Api, "Administración de APIs",
            "Identificación · verificación · seguridad · monitoreo",
            if (verApis) "ABIERTO" else "UNIVERSAL",
            alTocar = { alternar57("apis", verApis) { verApis = it } })
        if (verApis) PanelApis55()
        // Fase 56: Administrador de APIs Gratuitas, independiente.
        Fila43(Icons.Filled.Api, "Administrador de APIs Gratuitas",
            "Descubrir · clasificar · comparar · optimizar · ahorrar",
            if (verApisGratuitas) "ABIERTO" else "GRATUITAS",
            alTocar = { alternar57("apisGratuitas", verApisGratuitas) { verApisGratuitas = it } })
        if (verApisGratuitas) PanelApisGratuitas56()
        // Fase 58: tres administradores independientes de IA,
        // inmediatamente debajo de APIs Gratuitas, en orden.
        Fila43(Icons.Filled.Psychology, "Administrador de APIs IA",
            "Proveedores oficiales · modelos reales de tu cuenta",
            if (verApisIa) "ABIERTO" else "IA",
            alTocar = { alternar57("apisIa", verApisIa) { verApisIa = it } })
        if (verApisIa) PanelApisIa58()
        Fila43(Icons.Filled.Cloud, "Administrador de IA Gratuita",
            "Cuentas gratuitas · sin introducir API Keys",
            if (verIaGratuita) "ABIERTO" else "GRATIS",
            alTocar = { alternar57("iaGratuita", verIaGratuita) { verIaGratuita = it } })
        if (verIaGratuita) PanelIaGratuita58()
        Fila43(Icons.Filled.Memory, "Administrador de IA Local",
            "Hugging Face · modelos descargables · repositorios",
            if (verIaLocal) "ABIERTO" else "LOCAL",
            alTocar = { alternar57("iaLocal", verIaLocal) { verIaLocal = it } })
        if (verIaLocal) PanelIaLocal58()
        if (guardado) Text("AJUSTES GUARDADOS.", color = Verde43, fontWeight = FontWeight.Bold)
        Boton43("GUARDAR AJUSTES") {
            vm.guardarAjustes(state.ajustes.copy(
                pushCriticasInmediatas = notificaciones, sonidoAlertas = sonido,
                vibracionAlertas = vibracion, intervaloMin = intervalo.toInt(),
                umbralZAnomalia = sensibilidad.toDouble(),
                temaFuente = temaFuente, temaContorno = temaContorno.toInt(),
                temaAnchoControles = temaAncho.toInt()))
            guardado = true
        }
        PanelSegundoPlano98()
            Submenu46("038", nav)
        // Fase 62: orden final consecutivo en Ajustes:
        // Seguridad, Actualizacion y Acerca de al final.
        Fila43(Icons.Filled.Security, "Seguridad", "Claves cifradas en el teléfono",
            alTocar = { nav.ir("040") })
        Fila43(Icons.Filled.SystemUpdate, "Actualización", "Solo con release real",
            alTocar = { nav.ir("039") })
        Fila43(Icons.Filled.Info, "Acerca de",
            "Versión y licencias justificadas",
            if (verAcercaDe) "ABIERTO" else "INFO",
            alTocar = { alternar57("acerca", verAcercaDe) { verAcercaDe = it } })
        if (verAcercaDe) PanelAcercaDe56()
    }
}

@Composable fun P039(state: UiState, nav: Nav43) {
    // Fase 51: apartado Actualizacion real. Detecta Alpha,
    // Beta, Release y Estable sin excepcion desde el repo
    // FENXI; NUEVA y TAMANO son los reales de
    // la release. Avisarme desactivado: no avisa hasta que
    // se comprueba aqui a mano.
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val alcance = rememberCoroutineScope()
    Actualizacion51.cargar(ctx)
    val (instalada, _) = remember { versionInstalada51(ctx) }
    val rel = Actualizacion51.release
    fun comprobar() {
        if (Actualizacion51.comprobando) return
        Actualizacion51.comprobando = true
        alcance.launch {
            val r = withContext(kotlinx.coroutines.Dispatchers.IO) {
                consultarActualizacion(instalada)
            }
            Actualizacion51.comprobando = false
            Actualizacion51.mensaje = when (r) {
                is ResultadoActualizacion.Nueva -> {
                    Actualizacion51.release = r.release
                    "NUEVA VERSION ${r.release.etiqueta} · " +
                        RadarSinContornoCore.canal51(r.release.etiqueta, r.release.nombre, r.release.notas) +
                        " · " + RadarSinContornoCore.tamano51(r.release.tamanoBytes)
                }
                is ResultadoActualizacion.AlDia ->
                    "AL DIA: LA INSTALADA ES LA MAS RECIENTE DEL REPOSITORIO."
                is ResultadoActualizacion.SinRelease -> r.motivo.uppercase()
                is ResultadoActualizacion.Error -> r.motivo.uppercase()
            }
        }
    }
    LaunchedEffect(Unit) { if (rel == null) comprobar() }
    Cuerpo43 {
        Placa43(Modifier.fillMaxWidth()) { Column(
            horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.SystemUpdate, null, tint = Ambar41,
                modifier = Modifier.size(72.dp))
            Text("ACTUALIZACIÓN", color = Crema42, fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold)
            Text("ALPHA, BETA, RELEASE Y ESTABLE SIN EXCEPCIÓN DESDE FENXI; SIN RELEASE REAL NO SE INVENTA NINGUNA VERSIÓN.",
                color = Suave43, fontSize = 13.sp)
        } }
        // Fase 57: el valor bajo INSTALADA, NUEVA y TAMANO
        // con el mismo tamano de letra en los tres.
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("INSTALADA", instalada.uppercase(), Modifier.weight(1f),
                tamanoValorSp = FormatoActualizacionCore.TAMANO_VALOR_ACTUALIZACION_SP)
            Dato43("NUEVA", when {
                rel != null -> (rel.etiqueta + " " +
                    RadarSinContornoCore.canal51(rel.etiqueta, rel.nombre, rel.notas)).uppercase()
                Actualizacion51.comprobando -> "COMPROBANDO"
                else -> "SIN RELEASE"
            }, Modifier.weight(1f),
                tamanoValorSp = FormatoActualizacionCore.TAMANO_VALOR_ACTUALIZACION_SP)
            Dato43("TAMAÑO", if (rel != null)
                RadarSinContornoCore.tamano51(rel.tamanoBytes) else "—",
                Modifier.weight(1f),
                tamanoValorSp = FormatoActualizacionCore.TAMANO_VALOR_ACTUALIZACION_SP)
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("NOVEDADES DE LA VERSIÓN NUEVA")
            Text(if (rel != null && rel.notas.isNotBlank())
                    rel.notas.take(600).uppercase()
                 else "CUANDO HAYA UNA RELEASE NUEVA, AQUI VAN SUS NOVEDADES REALES DEL REPOSITORIO.",
                color = Crema42, fontSize = 14.sp)
        } }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Text("PROGRESO DE DESCARGA", color = Suave43, modifier = Modifier.weight(1f))
                Text("${Actualizacion51.progreso.coerceAtLeast(0)}%",
                    color = Ambar41, fontWeight = FontWeight.ExtraBold) }
            Barra43(Actualizacion51.progreso.coerceAtLeast(0) / 100f)
            Text("LA DESCARGA 0–100 CORRE EN SEGUNDO PLANO: RETROCEDER O SALIR NO LA CANCELA Y SE REANUDA SI SE CORTA.",
                color = Suave43, fontSize = 12.sp)
        } }
        Placa43(Modifier.fillMaxWidth()) { Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("AVISARME DE NUEVAS VERSIONES", color = Crema42,
                    fontSize = FormatoActualizacionCore.TAMANO_AVISARME_SP.sp,
                    fontWeight = FontWeight.Bold)
                Text("DESACTIVADO NO AVISA HASTA COMPROBAR AQUI.",
                    color = Suave43, fontSize = 12.sp)
            }
            Interruptor43(Actualizacion51.avisarme) {
                Actualizacion51.guardarAvisarme(ctx, it)
            }
        } }
        Actualizacion51.mensaje?.let {
            Text(it, color = Ambar41, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        // Fase 57: botones con el mismo tamano que AVISARME
        // y descarga en servicio de segundo plano: retroceder
        // o salir de la app ya no la cancela.
        if (rel != null) Boton43(
            // Fase 60: al 100 % con archivo verificado el
            // boton dice INSTALAR, no DESCARGAR E INSTALAR.
            when (DescargaEnVentanaCore.accion60(Actualizacion51.progreso,
                Descarga57.destino(ctx, rel.etiqueta).exists())) {
                DescargaEnVentanaCore.Accion60.INSTALAR ->
                    "INSTALAR ${rel.etiqueta.uppercase()} · " +
                        RadarSinContornoCore.tamano51(rel.tamanoBytes)
                DescargaEnVentanaCore.Accion60.DESCARGANDO ->
                    "DESCARGANDO… ${Actualizacion51.progreso} %"
                DescargaEnVentanaCore.Accion60.DESCARGAR ->
                    "DESCARGAR E INSTALAR ${rel.etiqueta.uppercase()} · " +
                        RadarSinContornoCore.tamano51(rel.tamanoBytes)
            },
            tamanoSp = FormatoActualizacionCore.TAMANO_BOTON_ACTUALIZACION_SP) {
            if (Actualizacion51.progreso >= 100 &&
                Descarga57.destino(ctx, rel.etiqueta).exists()) {
                if (!Descarga57.abrirInstalador(ctx, rel.etiqueta))
                    Actualizacion51.mensaje =
                        "DESCARGADA: ANDROID NO ABRIO EL INSTALADOR, TOCA LA NOTIFICACION."
            } else if (Actualizacion51.progreso !in 0..99) {
                Descarga57.iniciar(ctx, rel)
            }
        }
        Boton43(if (Actualizacion51.comprobando) "COMPROBANDO…" else
            "COMPROBAR ACTUALIZACIÓN",
            tamanoSp = FormatoActualizacionCore.TAMANO_BOTON_ACTUALIZACION_SP) { comprobar() }
        Chip43("AHORA NO", modifier = Modifier.fillMaxWidth()) { nav.ir("038") }
    }
}

@Composable fun P040(state: UiState, nav: Nav43) {
    Cuerpo43 { Seguridad52Panel(nav) }
}

@Composable fun P041(state: UiState, nav: Nav43) {
    var busqueda by remember { mutableStateOf("") }
    val temas = listOf(
        Triple(Icons.Filled.PlayCircle, "Primeros pasos",
            "Activos seguidos, fuentes reales y puntuación global"),
        Triple(Icons.Filled.NotificationsActive, "Crear alertas",
            "Reglas de precio, variación y volumen con puntuación"),
        Triple(Icons.Filled.Psychology, "Interpretar señales IA",
            "Sesgo, confianza, evidencias e invalidación"),
        Triple(Icons.Filled.Warning, "Riesgo y anomalías",
            "Z, volatilidad y correlación sin causalidad fingida")
    ).filter { busqueda.isBlank() || it.second.contains(busqueda, true) }
    Cuerpo43 {
        Buscador43(busqueda, "Buscar en el manual…") { busqueda = it }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Icon(Icons.Filled.MenuBook, null, tint = Ambar41)
                Spacer(Modifier.width(9.dp)); Etiqueta43("GUÍA DE USO") }
            Text("CRYPTO ALERT AI VIGILA EL MERCADO CON DATOS REALES, EXPLICA CADA ALERTA Y DECLARA PRÓXIMAMENTE LO QUE FALTA.",
                color = Crema42, fontSize = 15.sp)
        } }
        if (temas.isEmpty()) SinDato43("NINGÚN TEMA COINCIDE CON LA BÚSQUEDA.")
        temas.forEach { (icono, titulo, detalle) ->
            Fila43(icono, titulo, detalle, alTocar = { nav.ir(when (titulo) {
                "Crear alertas" -> "007"; "Interpretar señales IA" -> "005"
                "Riesgo y anomalías" -> "019"; else -> "001" }) })
        }
        Etiqueta43("CÓMO FUNCIONA", Ambar41, 13)
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            listOf("1 · Datos reales", "2 · Puntuación", "3 · Alerta explicada")
                .forEach { paso ->
                    Placa43(Modifier.weight(1f)) { Text(paso, color = Crema42,
                        fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                }
        }
        Boton43("VER GUÍA COMPLETA") { nav.ir("001") }
    }
}

@Composable fun P042(state: UiState, vm: CryptoViewModel, nav: Nav43, def: AssetDef, cambiar: (AssetDef) -> Unit) {
    val serie = cierres43(state, def.id)
    val volatilidad = volatilidadPct(serie)
    val rango = if (serie.size >= 20) {
        val ultimos = serie.takeLast(20)
        (ultimos.max() - ultimos.min()) / ultimos.average() * 100
    } else null
    Cuerpo43 {
        SelectorMercado71(state, vm, def, cambiar,
            precio43(def, state.quotes[def.id]), "/USDT", mostrarInfo = true)
        // Fase 93: boton arriba en su contorno (selector)
        // y grafica debajo en contorno separado; el chip
        // de rango queda fuera de la grafica.
        Chip43(if ((rango ?: 99.0) < 4) "RANGO ACTIVO" else "SIN RANGO",
            elegido = (rango ?: 99.0) < 4)
        Placa43(Modifier.fillMaxWidth()) { Column {
            Grafico43(serie, velas = true, def = def, precioActual = state.quotes[def.id]?.precio)
        } }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("VOLATILIDAD", volatilidad?.let { "%.1f%%".format(it) } ?: "SIN DATO",
                Modifier.weight(1f))
            Dato43("RANGO 20 DÍAS", rango?.let { "%.1f%%".format(it) } ?: "SIN DATO",
                Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("COMPRESIÓN", rango?.let { if (it < 4) "alta" else "baja" } ?: "SIN DATO",
                Ambar41, Modifier.weight(1f))
            Dato43("RUPTURA PROBABLE", if ((rango ?: 99.0) < 4) "vigilar" else "sin señal",
                Modifier.weight(1f))
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Icon(Icons.Filled.Psychology, null, tint = Ambar41)
                Spacer(Modifier.width(8.dp)); Etiqueta43("ANÁLISIS IA") }
            Text(state.iaAnalisis?.resumen
                ?: "Consolidación medida del rango real de 20 días; sin compresión no se anuncia ruptura.",
                color = Crema42, fontSize = 14.sp)
            AnalisisIa10_95(state, def)
        } }
        Boton43("CREAR ALERTA DE RUPTURA") { nav.crearAlerta(def) }
    }
}

@Composable fun P043(state: UiState, nav: Nav43) {
    Secciones46(nav)
}

@Composable fun P044(state: UiState, nav: Nav43) {
    val configurada = state.ajustes.endpointNube.isNotBlank()
    Cuerpo43 {
        if (!configurada) Proximamente43()
        Placa43(Modifier.fillMaxWidth()) { Column(
            horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(150.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    for (i in 1..3) drawCircle(Cobre41.copy(alpha=.4f),
                        size.minDimension / 2f * i / 3f, center, style = Stroke(2f))
                    for (i in 0 until 8) {
                        val ang = i * 45.0 * PI / 180.0
                        val p = Offset(center.x + (size.minDimension * .45f * cos(ang)).toFloat(),
                            center.y + (size.minDimension * .45f * sin(ang)).toFloat())
                        drawCircle(Ambar41, 5f, p)
                    }
                }
                Icon(Icons.Filled.Cloud, null, tint = Ambar41,
                    modifier = Modifier.size(80.dp))
            }
            Text(if (configurada) "Endpoint propio configurado"
                 else "IA en la nube en preparación",
                color = Crema42, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text("SIN TU SERVIDOR CASA/RENTADO NO SE PROMETE ANÁLISIS EN LA NUBE.",
                color = Suave43, fontSize = 13.sp)
        } }
        listOf(
            Triple(Icons.Filled.Schedule, "Análisis 24/7", "con tu servidor"),
            Triple(Icons.Filled.ModelTraining, "Modelos grandes", "en tu endpoint"),
            Triple(Icons.Filled.Sync, "Sincronización", "reglas e historial"),
            Triple(Icons.Filled.BatterySaver, "Sin carga local", "el teléfono descansa")
        ).forEach { (icono, titulo, detalle) ->
            Fila43(icono, titulo, detalle,
                if (configurada) "ACTIVO" else "PRÓXIMAMENTE",
                if (configurada) Verde43 else Rojo43)
        }
        Boton43(if (configurada) "Configurar nube" else "Disponible próximamente") {
            nav.ir("024") }
    }
}

@Composable fun P045(state: UiState, nav: Nav43) {
    Cuerpo43 {
        Proximamente43()
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            listOf(ACTIVOS[0], ACTIVOS[1]).forEach { def ->
                Placa43(Modifier.weight(1f), alTocar = { nav.abrirActivo(def) }) { Column {
                    Row { IconoActivo43(def.simbolo, 40); Spacer(Modifier.width(8.dp))
                        Text(def.simbolo + " ETF", color = Crema42, fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold) }
                    Text(precio43(def, state.quotes[def.id]), color = Suave43, fontSize = 13.sp)
                    Barra43(0f, Rojo43); Barra43(0f, Verde43)
                    Text("SIN FUENTE VERIFICADA", color = Rojo43, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold)
                } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("ENTRADAS", "sin fuente", Modifier.weight(1f), Icons.Filled.ArrowDownward)
            Dato43("SALIDAS", "sin fuente", Modifier.weight(1f), Icons.Filled.ArrowUpward)
            Dato43("FLUJO NETO", "sin fuente", Modifier.weight(1f), Icons.Filled.SwapHoriz)
        }
        Fila43(Icons.Filled.AccountBalance, "Billeteras institucionales",
            "Sin proveedor verificado no se etiquetan billeteras", "PRÓXIMAMENTE", Rojo43)
        SinDato43("EL FLUJO ETF NO SE INVENTA: SE ACTIVARÁ CON UNA FUENTE VERIFICADA Y SU COSTE PRESENTADO ANTES.")
        // Fase 51: fuentes ETF pedidas, link + API/docs y
        // clave cifrada donde la API la pide.
        Etiqueta43("FUENTES DE FLUJO ETF", Ambar41, 13)
        RadarSinContornoCore.fuentesEtf51.forEach { e ->
            val ctxEtf = androidx.compose.ui.platform.LocalContext.current
            var abiertoEtf by remember { mutableStateOf(false) }
            var claveEtf by remember { mutableStateOf("") }
            val guardadaEtf = if (e.pideClave)
                BovedaProveedores.leer(ctxEtf, e.id.removeSuffix("-etf")) else null
            Placa43(Modifier.fillMaxWidth()) { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(e.nombre.uppercase(), color = Crema42, fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text(e.aporta.uppercase(), color = Suave43, fontSize = 11.sp)
                        Text(when {
                                !e.pideClave -> "LINK PUBLICO · SIN API VERIFICADA EN APP"
                                guardadaEtf != null -> "CLAVE GUARDADA ····" + guardadaEtf.takeLast(4)
                                else -> "PRÓXIMAMENTE · FALTA TU CLAVE API"
                            },
                            color = if (e.pideClave && guardadaEtf == null) Rojo43 else Ambar41,
                            fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Chip43("VER", elegido = abiertoEtf) { abiertoEtf = !abiertoEtf }
                }
                if (abiertoEtf) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip43("ABRIR LINK", modifier = Modifier.weight(1f)) {
                            runCatching { ctxEtf.startActivity(android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse(e.link))) }
                        }
                        Chip43("API / DOCS", modifier = Modifier.weight(1f)) {
                            runCatching { ctxEtf.startActivity(android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse(e.api))) }
                        }
                    }
                    if (e.pideClave) {
                        Spacer(Modifier.height(8.dp))
                        androidx.compose.material3.OutlinedTextField(
                            value = claveEtf, onValueChange = { claveEtf = it },
                            label = { Text("CLAVE API DE " + e.nombre.uppercase()) },
                            singleLine = true,
                            visualTransformation =
                                androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth().altoMinContorno69(56f))
                        Chip43("GUARDAR CLAVE", modifier = Modifier.fillMaxWidth()) {
                            if (claveEtf.isNotBlank()) {
                                BovedaProveedores.guardar(ctxEtf,
                                    e.id.removeSuffix("-etf"), claveEtf)
                                claveEtf = ""; abiertoEtf = false
                            }
                        }
                    }
                }
            } }
        }
        Boton43("AVÍSAME AL ACTIVARSE") { nav.ir("006") }
    }
}

@Composable fun P046(state: UiState, nav: Nav43) {
    Cuerpo43 {
        Proximamente43()
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("MAPA MUNDIAL DE SENTIMIENTO")
            Box(Modifier.fillMaxWidth().height(210.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(Cobre41.copy(alpha=.5f), size.minDimension * .42f,
                        center, style = Stroke(2.4f))
                    for (i in 1..3) drawOval(Cobre41.copy(alpha=.35f),
                        Offset(center.x - size.minDimension * .42f * i / 3f,
                            center.y - size.minDimension * .42f),
                        androidx.compose.ui.geometry.Size(
                            size.minDimension * .84f * i / 3f, size.minDimension * .84f),
                        style = Stroke(1.4f))
                    for (i in -2..2) drawLine(Cobre41.copy(alpha=.3f),
                        Offset(center.x - size.minDimension * .42f,
                            center.y + i * size.minDimension * .16f),
                        Offset(center.x + size.minDimension * .42f,
                            center.y + i * size.minDimension * .16f), 1.2f)
                }
                Icon(Icons.Filled.Public, null, tint = Ambar41,
                    modifier = Modifier.size(90.dp))
            }
        } }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            listOf("América", "Europa", "Asia").forEach { region ->
                Dato43(region.uppercase(), "PRÓXIMAMENTE", Rojo43, Modifier.weight(1f))
            }
        }
        Fila43(Icons.Filled.Forum, "Sentimiento social",
            "Sin fuente social verificada no se mide sentimiento", "PRÓXIMAMENTE", Rojo43)
        Etiqueta43("29 LINKS · FUENTES MUNDIALES POR REGION", Ambar41, 13)
        Enlaces51(RadarSinContornoCore.enlacesRegiones29)
        Boton43("AVÍSAME AL ACTIVARSE") { nav.ir("006") }
    }
}

@Composable fun P047(state: UiState, nav: Nav43) {
    Cuerpo43 {
        Proximamente43()
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row { Text("CALENDARIO ECONÓMICO", color = Crema42, fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                Chip43("HORA CDMX", elegido = true) }
            Spacer(Modifier.height(8.dp))
            (0 until 5).forEach { semana ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(vertical = 3.dp)) {
                    (1..7).forEach { dia ->
                        val n = semana * 7 + dia
                        Box(Modifier.weight(1f).clip(forma42Chica)
                            .background(if (n == 15) Color(0xFF5E3410) else Color(0xFF1C1917))
                            .border(.8.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica)
                            .rellenoContorno69(9f), contentAlignment = Alignment.Center) {
                            Text(if (n <= 31) "$n" else "", color = Crema42,
                                fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } }
        // Fase 88: fuera Banxico/BLS/INEGI fijos arriba, sin
        // quitar funciones: sus links oficiales siguen en los
        // 42 links de abajo y el calendario real en 022.
        SinDato43("EL CALENDARIO FED/BCE/BEA REAL ESTÁ EN CALENDARIO 022.")
        Etiqueta43("42 LINKS · MEXICO · EEUU · INTERNACIONALES · COMPLEMENTARIOS", Ambar41, 13)
        Enlaces51(RadarSinContornoCore.enlacesCalendario42)
        Boton43("AVÍSAME AL ACTIVARSE") { nav.ir("022") }
    }
}

@Composable fun P048(state: UiState, nav: Nav43) {
    // Fase 84: compartir/copiar/favoritos eran PRÓXIMAMENTE pero
    // la capacidad real existe: se implementan de verdad. Widget
    // y acceso rápido siguen PRÓXIMAMENTE con motivo (exigen
    // AppWidgetProvider y atajos del lanzador, no presentes).
    val contexto84 = LocalContext.current
    val portapapeles84 = LocalClipboardManager.current
    var aviso84 by remember { mutableStateOf("") }
    val resumen84 = buildString {
        append("FĒNXĪ · SEÑALES INTELIGENTES\n")
        val conPrecio = ACTIVOS.mapNotNull { a ->
            state.quotes[a.id]?.let { a to it } }
        if (conPrecio.isEmpty()) append("SIN COTIZACIÓN EN ESTA SESIÓN")
        else conPrecio.take(8).forEach { (a, q) ->
            append(a.simbolo).append(": ")
                .append(formatoPrecioActivo(a.unidad, q.precio, a.decimales)).append(" (")
                .append(formatoVariacion(q.variacion24h))
                .append(" 24 H)\n") }
        append("Datos reales de la aplicación; no es recomendación.")
    }
    Cuerpo43 {
        Placa43(Modifier.fillMaxWidth()) { Column(
            horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(110.dp).clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFF000000), Color(0xFF000000))))
                .border(2.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Radar, null, tint = Ambar41,
                    modifier = Modifier.size(62.dp))
            }
            Text("CRYPTO ALERT AI", color = Crema42, fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold)
            Text("SEÑALES INTELIGENTES", color = Cobre41, fontSize = 12.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                listOf("Principal", "Ámbar", "Oscuro").forEach { variante ->
                    Chip43(variante, elegido = variante == "Principal")
                }
            }
        } }
        if (aviso84.isNotBlank()) SinDato43(aviso84)
        listOf(
            Triple(Icons.Filled.Share, "Compartir señal", "compartir ahora"),
            Triple(Icons.Filled.Favorite, "Favoritos", "en Mercados ★"),
            Triple(Icons.Filled.ContentCopy, "Copiar señal", "copiar ahora"),
            Triple(Icons.Filled.FileDownload, "Exportar informe", "en Consolidación"),
            Triple(Icons.Filled.Widgets, "Widget", "PRÓXIMAMENTE"),
            Triple(Icons.Filled.Bolt, "Acceso rápido", "PRÓXIMAMENTE")
        ).chunked(2).forEach { par ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                par.forEach { (icono, titulo, estado) ->
                    Placa43(Modifier.weight(1f), alTocar = {
                        when (titulo) {
                            "Compartir señal" -> {
                                val enviar = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, resumen84)
                                }
                                contexto84.startActivity(
                                    Intent.createChooser(enviar,
                                        "Compartir señal"))
                                aviso84 = "MENÚ DE COMPARTIR ABIERTO."
                            }
                            "Copiar señal" -> {
                                portapapeles84.setText(
                                    AnnotatedString(resumen84))
                                aviso84 = "SEÑAL COPIADA AL PORTAPAPELES."
                            }
                            "Favoritos" -> nav.ir("003")
                            "Exportar informe" -> nav.ir("042")
                            else -> aviso84 = "PRÓXIMAMENTE: " +
                                if (titulo == "Widget")
                                    "FALTA EL PROVEEDOR DE WIDGET DE ANDROID."
                                else "FALTAN LOS ATAJOS DEL LANZADOR."
                        }
                    }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()) {
                            Icon(icono, null, tint = Ambar41, modifier = Modifier.size(34.dp))
                            Text(titulo, color = Crema42, fontSize = 14.sp,
                                fontWeight = FontWeight.Bold)
                            Text(estado, color = if (estado == "PRÓXIMAMENTE") Rojo43 else Verde43,
                                fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
        Boton43("VER ALERTAS") { nav.ir("006") }
    }
}

/** Despachador fase 43: cuerpo nuevo desde cero por imagen. */
@Composable
fun PantallaCobre43(numero: String, state: UiState, vm: CryptoViewModel,
                    nav: Nav43, def: AssetDef, cambiarDef: (AssetDef) -> Unit,
                    alertaId: Long, expedienteId: String) {
    when (numero) {
        "001" -> P001(state, nav, vm); "002" -> P002(state, nav, vm)
        "003" -> P003(state, vm, nav); "004" -> P004(state, vm, nav, def, cambiarDef)
        "005" -> P005(state, vm, nav, def, cambiarDef)
        "006" -> P006(state, vm, nav)
        "007" -> P007(state, vm, nav, def, cambiarDef)
        "008" -> P008(state, vm, nav, alertaId)
        "009" -> P009(state, nav); "010" -> P010(state, nav)
        "011" -> P011(state, nav, expedienteId)
        "012" -> P012(state, nav); "013" -> P013(state, nav)
        "014" -> P014(state, nav); "015" -> P015(state, nav)
        "016" -> P016(state, nav); "017" -> P017(state, nav)
        "018" -> P018(state, nav, vm); "019" -> P019(state, nav)
        "020" -> P020(state, nav, vm); "021" -> P021(state, vm, nav)
        "022" -> P022(state, vm, nav); "023" -> P023(state, vm, nav)
        "024" -> P024(state, vm, nav); "025" -> P025(state, vm, nav, def, cambiarDef)
        "026" -> P026(state, vm, nav, def, cambiarDef); "027" -> P027(state, nav)
        "028" -> Simulador69(state, vm, nav, def); "029" -> P029(state, nav)
        "030" -> P030(state, nav); "031" -> P031(state, vm, nav)
        "032" -> P032(state, nav); "033" -> P033(state, nav, vm)
        "034" -> P034(state, vm, nav); "035" -> P035(state, vm, nav)
        "036" -> P036(state, vm, nav); "037" -> P037(state, vm, nav)
        "038" -> P038(state, vm, nav); "039" -> P039(state, nav)
        "040" -> P040(state, nav); "041" -> P041(state, nav)
        "042" -> P042(state, vm, nav, def, cambiarDef); "043" -> P043(state, nav)
        "044" -> P044(state, nav); "045" -> P045(state, nav)
        "046" -> P046(state, nav); "047" -> P047(state, nav); "048" -> P048(state, nav)
        "049" -> PantallaAutoTrading52(state, nav)
        "050" -> P050(state, nav); "051" -> P051(state, vm, nav)
        "052" -> P052(state, vm, nav); "053" -> P053(state, vm, nav)
        "054" -> P054(state, vm, nav); "055" -> P055(state, vm, nav)
        "056" -> P056(state, vm, nav); "057" -> P057(state, vm, nav)
        else -> PantallaAutoTrading52(state, nav)
    }
}
