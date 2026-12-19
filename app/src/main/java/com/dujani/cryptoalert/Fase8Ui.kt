package com.dujani.cryptoalert

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.abs

// ---------- Fase 8 UI: clon de fase08-*.webp ----------
// Fase 22: filas densas badge/mini-velas, TrioStats22,
// Subtarjetas22 Evidencias|Invalidación, Rejilla22 de 3 col
// en Simulador/Informes y BarraSegmentada22 de niveles.
// Escenarios (ALCISTA/NEUTRAL/BAJISTA con PROBABILIDAD estimada,
// Evidencias, Invalidación y Objetivo), Oportunidades y Riesgos con
// SCORE/RIESGO y mini-velas, Simulador (Parámetros, Capital, Riesgo
// Conservador/Moderado/Agresivo, Horizonte, Resultado por escenario,
// Ejecutar simulación) e Informes y memoria histórica (DIARIO/
// SEMANAL/IA, Historial de escenarios, Investigación profunda,
// Iniciar investigación). Datos reales; la imagen es concepto.

private fun defsConPrecio(state: UiState): List<AssetDef> {
    val extra = state.ajustes.seguidosExtraDefs()
    return (ACTIVOS + extra).distinctBy { it.id }
        .filter { state.quotes.containsKey(it.id) }
}

private fun cierresDe(state: UiState, assetId: String): List<Double> =
    state.series.firstOrNull { it.assetId == assetId }
        ?.puntos?.sortedBy { it.diaEn }?.map { it.cierre } ?: emptyList()

private fun expedientesDe(state: UiState, def: AssetDef): List<Expediente> =
    state.expedientes.filter { e ->
        def.id in e.activos || def.simbolo in e.activos
    }

private fun puntuaciones(state: UiState): List<PuntuacionActivo> =
    defsConPrecio(state).mapNotNull { def ->
        val q = state.quotes[def.id] ?: return@mapNotNull null
        puntuarActivo(def, q, cierresDe(state, def.id), expedientesDe(state, def).size)
    }

@Composable
private fun SelectorActivo8(
    defs: List<AssetDef>, elegido: AssetDef?, alElegir: (AssetDef) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        defs.forEach { def ->
            val activo = def.id == elegido?.id
            Box(
                Modifier.clip(RoundedCornerShape(50))
                    .background(
                        if (activo) Brush.linearGradient(listOf(Cian, Verde))
                        else Brush.linearGradient(
                            listOf(Cian.copy(alpha = 0.14f), Cian.copy(alpha = 0.05f))
                        )
                    )
                    .border(1.dp, if (activo) Verde else Borde, RoundedCornerShape(50))
                    .clickable { alElegir(def) }
                    .padding(horizontal = 13.dp, vertical = 7.dp)
            ) {
                Text(
                    def.simbolo,
                    color = if (activo) Fondo else Texto,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun TarjetaEscenario(e: EscenarioF8) {
    val color = when (e.nombre) {
        "ALCISTA" -> Verde
        "BAJISTA" -> Rojo
        else -> Cian
    }
    val icono = when (e.nombre) {
        "ALCISTA" -> Icons.Filled.TrendingUp
        "BAJISTA" -> Icons.Filled.TrendingDown
        else -> Icons.Filled.CandlestickChart
    }
    Box(
        Modifier.fillMaxWidth().glowCristal(18)
            .clip(RoundedCornerShape(18.dp))
            .background(gradienteCristal())
            .border(1.4.dp, color.copy(alpha = 0.75f), RoundedCornerShape(18.dp))
            .padding(15.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoHexagonoDetalle(icono, color, 52)
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(e.nombre, color = color, fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text(e.descripcion, color = TextoSuave, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${e.probabilidadPct}%", color = color, fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text("PROBABILIDAD", color = TextoSuave, fontSize = 9.sp)
                    Text("estimada", color = TextoSuave, fontSize = 9.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            BarraNeon(e.probabilidadPct / 100f, color, 10)
            BarraSegmentada22(e.probabilidadPct / 100f, color)
            Row(Modifier.fillMaxWidth()) {
                Text("${e.probabilidadPct}%", color = color, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(
                    if (e.principal) "Escenario principal" else "Escenario alternativo",
                    color = TextoSuave, fontSize = 11.sp
                )
            }
            Spacer(Modifier.height(10.dp))
            // Lámina: Evidencias | Invalidación en sub-tarjetas.
            Subtarjetas22(
                izquierda = {
                    Column {
                        Text("✓ Evidencias", color = Texto, fontSize = 13.sp,
                            fontWeight = FontWeight.Bold)
                        e.evidencias.forEach {
                            Text("✓ $it", color = TextoSuave, fontSize = 11.sp)
                        }
                    }
                },
                derecha = {
                    Column {
                        Text("⊘ Invalidación", color = Texto, fontSize = 13.sp,
                            fontWeight = FontWeight.Bold)
                        Text(e.invalidacion, color = TextoSuave, fontSize = 11.sp)
                        Spacer(Modifier.height(6.dp))
                        ChipRelieve("↗ ${e.rangoTexto}", color)
                    }
                }
            )
        }
    }
}

@Composable
private fun FilaPuntuacion(
    p: PuntuacionActivo, esRiesgo: Boolean, abrirActivo: (AssetDef) -> Unit
) {
    val puntos = if (esRiesgo) p.riesgo else p.oportunidad
    val color = if (esRiesgo) Rojo else Verde
    var verDesglose by remember(p.def.id, esRiesgo) { mutableStateOf(false) }
    Tarjeta(alTocar = { verDesglose = !verDesglose }) {
        // Lámina: icono|activo|precio+badge 24h|mini-velas.
        FilaDensa22(
            simbolo = p.def.simbolo.take(2),
            nombre = p.def.simbolo,
            subtitulo = "${formatoPrecio(p.quote.precio, p.def.decimales)} ${p.def.unidad} · ${p.quote.fuente}",
            valor = formatoPrecio(p.quote.precio, p.def.decimales),
            badge = formatoVariacion(p.quote.variacion24h) + " 24 h",
            badgePositivo = p.quote.variacion24h >= 0,
            color = color,
            alTocar = { verDesglose = !verDesglose }
        ) {
            if (p.quote.velas.isNotEmpty()) {
                MiniVelas(p.quote.velas)
            }
        }
        Subtarjetas22(
            izquierda = {
                Column {
                    Text(
                        if (esRiesgo) "RIESGO" else "SCORE",
                        color = TextoSuave, fontSize = 10.sp
                    )
                    Text("$puntos/100", color = color, fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold)
                    BarraSegmentada22(puntos / 100f, color, 10)
                    ChipRelieve(if (esRiesgo) "BAJISTA" else "ALCISTA", color)
                }
            },
            derecha = {
                Column {
                    p.quote.volumenRatio?.let {
                        Text("Volumen ${String.format(Locale.US, "%.1f", it)}× media",
                            color = TextoSuave, fontSize = 11.sp)
                    }
                    p.rsi?.let {
                        Text("RSI ${it.toInt()}", color = TextoSuave, fontSize = 11.sp)
                        BarraSegmentada22((it / 100.0).toFloat(), Cian, 10)
                    }
                    Text(p.cobertura, color = TextoSuave, fontSize = 10.sp)
                }
            }
        )
        if (verDesglose) {
            Spacer(Modifier.height(8.dp))
            Text("Desglose ${if (esRiesgo) "RIESGO" else "SCORE"} $puntos/100",
                color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            (if (esRiesgo) p.desgloseRiesgo else p.desgloseOportunidad).forEach {
                Text("• $it", color = TextoSuave, fontSize = 11.sp)
            }
            Spacer(Modifier.height(6.dp))
            BotonCristal("Abrir activo", Modifier.fillMaxWidth()) {
                abrirActivo(p.def)
            }
        }
    }
}

@Composable
fun PantallaOportunidades(
    state: UiState, vm: CryptoViewModel, abrirActivo: (AssetDef) -> Unit
) {
    val defs = defsConPrecio(state)
    var elegido by remember(defs.map { it.id }) {
        mutableStateOf(defs.firstOrNull { it.id == "btc" } ?: defs.firstOrNull())
    }
    val def = elegido ?: defs.firstOrNull()
    val puntos = remember(state.quotes, state.series, state.expedientes) {
        puntuaciones(state)
    }
    val conjunto = remember(def?.id, state.quotes, state.series) {
        def?.let {
            generarEscenarios(
                it, state.quotes[it.id], cierresDe(state, it.id),
                expedientesDe(state, it).size, state.miedoCodicia?.valor,
                System.currentTimeMillis()
            )
        }
    }
    var guardado by remember(def?.id, conjunto?.generadoEn) { mutableStateOf(false) }
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { TituloCuerpo21("Hipótesis", "Oportunidades con evidencias") }
        item { PanelEscenarios25(conjunto) }
        item {
            EncabezadoReferencia(
                "ANÁLISIS DE ESCENARIOS", "FASE 8 · ", "ESCENARIOS",
                "Tres caminos posibles según el contexto actual. " +
                    "Probabilidades estimadas por reglas visibles, no certezas.",
                chip = "TODO EL MERCADO", icono = Icons.Filled.CandlestickChart,
                tituloEnLinea = true
            )
        }
        if (defs.isEmpty()) {
            item {
                Tarjeta {
                    Text("Esperando precios reales…", color = Texto,
                        fontWeight = FontWeight.Bold)
                    Text("Sin precio de fuente no se inventa ningún escenario.",
                        color = TextoSuave, fontSize = 12.sp)
                }
            }
        } else {
            item { SelectorActivo8(defs, def) { elegido = it } }
        }
        if (def != null) {
            val q = state.quotes[def.id]
            item {
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoActivoCircular(def.simbolo, 48)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(def.simbolo, color = Texto, fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold)
                            Text("${def.nombre} · ${q?.fuente ?: "sin fuente"}",
                                color = TextoSuave, fontSize = 11.sp)
                        }
                        if (q != null) Column(horizontalAlignment = Alignment.End) {
                            Text(formatoPrecio(q.precio, def.decimales),
                                color = Texto, fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold)
                            Text(formatoVariacion(q.variacion24h) + " 24 h",
                                color = if (q.variacion24h >= 0) Verde else Rojo,
                                fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (q != null && q.velas.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        GraficoVelas(q.velas)
                        Text("Velas reales de ${q.fuente} · dato ${horaMexico8(q.datoEn)}",
                            color = TextoSuave, fontSize = 10.sp)
                    }
                }
            }
        }
        if (conjunto != null) {
            items(conjunto.escenarios) { e -> TarjetaEscenario(e) }
            item {
                Tarjeta {
                    Text("Confianza estimada ${conjunto.confianza}/100",
                        color = Cian, fontWeight = FontWeight.Bold)
                    conjunto.riesgos.forEach {
                        Text("• $it", color = TextoSuave, fontSize = 11.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    BotonNeon(
                        if (guardado) "Guardado en memoria histórica ✓"
                        else "Guardar escenario en memoria histórica",
                        Modifier.fillMaxWidth()
                    ) {
                        if (!guardado) {
                            val pr = conjunto.principal
                            vm.guardarMemoriaFase8(
                                MemoriaFase8Entity(
                                    tipo = "ESCENARIO", assetId = conjunto.assetId,
                                    simbolo = conjunto.simbolo,
                                    titulo = "Escenario ${pr.nombre.lowercase()} ${conjunto.simbolo}",
                                    detalle = conjunto.escenarios.joinToString("\n") {
                                        "${it.nombre} ${it.probabilidadPct} % · ${it.rangoTexto} · Invalidación: ${it.invalidacion}"
                                    },
                                    sesgo = pr.nombre,
                                    probabilidad = pr.probabilidadPct,
                                    precio = conjunto.precio,
                                    creadoEn = System.currentTimeMillis()
                                )
                            )
                            guardado = true
                        }
                    }
                }
            }
        } else if (def != null) {
            item {
                Tarjeta {
                    Text("Sin serie diaria suficiente para ${def.simbolo}",
                        color = Ambar, fontWeight = FontWeight.Bold)
                    Text(
                        "Los escenarios necesitan 30+ cierres diarios reales. " +
                            "Se están cargando desde caché/fuente; sin historia no " +
                            "se inventa una probabilidad.",
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
            }
        }
        item {
            EncabezadoReferencia(
                "FASE 8", "OPORTUNIDADES", "Y RIESGOS",
                "Análisis de todo el mercado seguido, sin preferencia. " +
                    "Toca una fila para ver el desglose.",
                chip = "TODO EL MERCADO", icono = Icons.Filled.TrendingUp
            )
        }
        val oportunidades = puntos.filter { it.oportunidad >= 55 }
            .sortedByDescending { it.oportunidad }.take(6)
        val riesgos = puntos.filter { it.riesgo >= 55 }
            .sortedByDescending { it.riesgo }.take(6)
        item {
            Tarjeta {
                TrioStats22(
                    listOf(
                        Triple("${oportunidades.size}", "Oportunidades ≥55", Verde),
                        Triple("${riesgos.size}", "Riesgos ≥55", Rojo),
                        Triple("${puntos.size}", "Activos analizados", Cian)
                    )
                )
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoHexagonoDetalle(Icons.Filled.TrendingUp, Verde, 46)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("OPORTUNIDADES", color = Verde, fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text("Mayor probabilidad alcista estimada",
                        color = TextoSuave, fontSize = 11.sp)
                }
                ChipRelieve("${oportunidades.size} DETECTADAS ↗", Verde)
            }
        }
        if (oportunidades.isEmpty()) item {
            Tarjeta { Text("Ningún activo seguido supera 55/100 de oportunidad ahora. Sin rellenar con ejemplos.",
                color = TextoSuave, fontSize = 12.sp) }
        }
        if (oportunidades.isNotEmpty()) {
            item { CabeceraTabla22(listOf("ACTIVO", "PRECIO", "24H", "GRÁFICO")) }
        }
        items(oportunidades) { p -> FilaPuntuacion(p, false, abrirActivo) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoHexagonoDetalle(Icons.Filled.Shield, Rojo, 46)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("RIESGOS", color = Rojo, fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text("Mayor probabilidad bajista estimada",
                        color = TextoSuave, fontSize = 11.sp)
                }
                ChipRelieve("${riesgos.size} ACTIVOS", Rojo)
            }
        }
        if (riesgos.isEmpty()) item {
            Tarjeta { Text("Ningún activo seguido supera 55/100 de riesgo ahora.",
                color = TextoSuave, fontSize = 12.sp) }
        }
        if (riesgos.isNotEmpty()) {
            item { CabeceraTabla22(listOf("ACTIVO", "PRECIO", "24H", "GRÁFICO")) }
        }
        items(riesgos) { p -> FilaPuntuacion(p, true, abrirActivo) }
        item {
            Tarjeta {
                val sesgo = if (puntos.isEmpty()) "SIN DATO" else {
                    val media = puntos.map { it.oportunidad - it.riesgo }.average()
                    when {
                        media > 12 -> "ALCISTA"
                        media > 3 -> "NEUTRAL-ALCISTA"
                        media < -12 -> "BAJISTA"
                        media < -3 -> "NEUTRAL-BAJISTA"
                        else -> "NEUTRAL"
                    }
                }
                Text("Cobertura: ${puntos.size} activos analizados",
                    color = Texto, fontSize = 12.sp)
                Text("Sesgo general: $sesgo", color = Verde, fontSize = 13.sp,
                    fontWeight = FontWeight.Bold)
                Text(
                    "Puntuaciones estimadas con desglose; no son señales de " +
                        "compra/venta. Sigue cualquier activo en Mercados para " +
                        "incluirlo aquí igual que los demás.",
                    color = TextoSuave, fontSize = 11.sp
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ---------- Simulador ----------

@Composable
fun PantallaSimulador(state: UiState, vm: CryptoViewModel) {
    val defs = defsConPrecio(state)
    var elegido by remember(defs.map { it.id }) {
        mutableStateOf(defs.firstOrNull { it.id == "btc" } ?: defs.firstOrNull())
    }
    val def = elegido ?: defs.firstOrNull()
    var capital by remember { mutableStateOf(1000f) }
    var riesgo by remember { mutableStateOf(RiesgoSimulador.MODERADO) }
    var horizonte by remember { mutableStateOf(6f) }
    var resultado by remember { mutableStateOf<ResultadoSimulacion?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { TituloCuerpo21("Parámetros", "Simulación con ventanas históricas reales") }
        item {
            EncabezadoReferencia(
                "FASE 8", "· SIMULADOR", "",
                "Simulador de cartera con ventanas históricas reales. " +
                    "El pasado no garantiza el futuro.",
                chip = "Ajusta y simula", icono = Icons.Filled.Science
            )
        }
        if (defs.isNotEmpty()) item { SelectorActivo8(defs, def) { elegido = it } }
        item {
            Tarjeta {
                Text("Parámetros", color = Texto, fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold)
                TrioStats22(
                    listOf(
                        Triple(
                            formatoPrecio(capital.toDouble(), 0),
                            "Capital USD", Cian
                        ),
                        Triple(riesgo.etiqueta, "Riesgo", Verde),
                        Triple("${horizonte.toInt()}", "Horizonte (meses)", Texto)
                    )
                )
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth()) {
                    Text("Capital", color = Texto, modifier = Modifier.weight(1f))
                    Text("${formatoPrecio(capital.toDouble(), 0)} USD",
                        color = Texto, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text("Mín. 100 USD · Máx. 50.000 USD", color = TextoSuave, fontSize = 11.sp)
                Slider(
                    value = capital, onValueChange = { capital = it },
                    valueRange = 100f..50000f,
                    colors = SliderDefaults.colors(
                        thumbColor = Cian, activeTrackColor = Cian,
                        inactiveTrackColor = Borde
                    )
                )
                Row(Modifier.fillMaxWidth()) {
                    Text("100 USD", color = TextoSuave, fontSize = 10.sp,
                        modifier = Modifier.weight(1f))
                    Text("50.000 USD", color = TextoSuave, fontSize = 10.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text("Riesgo", color = Texto, fontWeight = FontWeight.Bold)
                // Riesgo en rejilla de 3 columnas (espec22 SIMULADOR).
                val bloquesRiesgo: List<@Composable () -> Unit> =
                    RiesgoSimulador.entries.map { r ->
                        {
                            val activo = r == riesgo
                            AccesoRejilla22(
                                simbolo = r.etiqueta.take(2),
                                nombre = r.etiqueta,
                                color = if (activo) Verde else Cian,
                                alTocar = { riesgo = r }
                            )
                        }
                    }
                Rejilla22(espec22("SIMULADOR").columnasRejilla, bloquesRiesgo)
                BarraSegmentada22(riesgo.exposicion.toFloat(), Verde)
                Text(
                    "Nivel actual: ${riesgo.etiqueta} · exposición " +
                        "${(riesgo.exposicion * 100).toInt()} % al activo, resto en efectivo",
                    color = Cian, fontSize = 11.sp
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth()) {
                    Text("Horizonte", color = Texto, modifier = Modifier.weight(1f))
                    Text("${horizonte.toInt()} meses", color = Texto, fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
                Text("1 a 24 meses (limitado a la serie real cargada)",
                    color = TextoSuave, fontSize = 11.sp)
                Slider(
                    value = horizonte, onValueChange = { horizonte = it },
                    valueRange = 1f..24f, steps = 22,
                    colors = SliderDefaults.colors(
                        thumbColor = Cian, activeTrackColor = Cian,
                        inactiveTrackColor = Borde
                    )
                )
                Row(Modifier.fillMaxWidth()) {
                    Text("1 mes", color = TextoSuave, fontSize = 10.sp,
                        modifier = Modifier.weight(1f))
                    Text("24 meses", color = TextoSuave, fontSize = 10.sp)
                }
            }
        }
        if (def != null) {
            val q = state.quotes[def.id]
            item {
                Tarjeta {
                    Text("Histórico ${def.simbolo}", color = Texto, fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text(
                        "Velas reales · ${cierresDe(state, def.id).size} cierres diarios · " +
                            (state.series.firstOrNull { it.assetId == def.id }?.fuente
                                ?: "serie aún sin cargar"),
                        color = TextoSuave, fontSize = 11.sp
                    )
                    if (q != null && q.velas.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        GraficoVelas(q.velas)
                        Row {
                            Text("● Alcista", color = Verde, fontSize = 11.sp)
                            Spacer(Modifier.width(14.dp))
                            Text("● Bajista", color = Rojo, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        item {
            BotonNeon("▷ Ejecutar simulación", Modifier.fillMaxWidth()) {
                if (def == null) {
                    error = "Sin activo con precio real todavía."
                } else {
                    val serie = state.series.firstOrNull { it.assetId == def.id }
                    val r = simularHistorico(
                        def.simbolo, cierresDe(state, def.id),
                        capital.toDouble(), riesgo, horizonte.toInt(),
                        serie?.fuente ?: "sin serie"
                    )
                    if (r == null) {
                        error = "Serie diaria insuficiente para simular ${def.simbolo} " +
                            "(${cierresDe(state, def.id).size} cierres). Abre " +
                            "Intermercado para descargar series reales; no se " +
                            "simula con datos inventados."
                        resultado = null
                    } else {
                        error = null
                        resultado = r
                        vm.guardarMemoriaFase8(
                            MemoriaFase8Entity(
                                tipo = "SIMULACION", assetId = def.id,
                                simbolo = def.simbolo,
                                titulo = "Simulación ${def.simbolo} ${r.horizonteMeses} meses",
                                detalle = "Capital ${formatoPrecio(r.capital, 0)} USD · " +
                                    "${r.riesgo.etiqueta} · ventanas ${r.ventanas} de " +
                                    "${r.diasVentana} días · bajista " +
                                    "${formatoVariacion(r.retornoBajistaPct)} · neutral " +
                                    "${formatoVariacion(r.retornoNeutralPct)} · alcista " +
                                    "${formatoVariacion(r.retornoAlcistaPct)} · peor caída " +
                                    "${formatoVariacion(r.maxCaidaPct)}. ${r.aviso}",
                                sesgo = "", probabilidad = 0,
                                precio = state.quotes[def.id]?.precio ?: 0.0,
                                creadoEn = System.currentTimeMillis()
                            )
                        )
                    }
                }
            }
        }
        error?.let { e ->
            item {
                Tarjeta { Text(e, color = Ambar, fontSize = 12.sp) }
            }
        }
        resultado?.let { r ->
            item {
                Tarjeta {
                    Row(Modifier.fillMaxWidth()) {
                        Text("Resultado por escenario", color = Texto, fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f))
                        ChipRelieve("Capital: ${formatoPrecio(r.capital, 0)} USD", Cian)
                    }
                    Text(
                        "Percentiles de ${r.ventanas} ventanas históricas reales " +
                            "de ${r.diasVentana} días (${r.fuente}).",
                        color = TextoSuave, fontSize = 11.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    // Resultado por escenario en rejilla de 3 columnas.
                    val escenariosSim = listOf(
                        Triple("Alcista", "Mercado favorable (percentil 75)", r.retornoAlcistaPct to r.valorAlcista),
                        Triple("Neutral", "Mercado lateral (mediana)", r.retornoNeutralPct to r.valorNeutral),
                        Triple("Bajista", "Corrección del mercado (percentil 25)", r.retornoBajistaPct to r.valorBajista)
                    )
                    val bloquesEscenario: List<@Composable () -> Unit> =
                        escenariosSim.map { (nombre, detalle, valores) ->
                            {
                                val color = when (nombre) {
                                    "Alcista" -> Verde; "Bajista" -> Rojo; else -> Cian
                                }
                                Subtarjeta22 {
                                    Column {
                                        IconoVolumen22(nombre.take(2), color, 34)
                                        Spacer(Modifier.height(5.dp))
                                        Text(nombre, color = Texto, fontWeight = FontWeight.Bold)
                                        Text(detalle, color = TextoSuave, fontSize = 11.sp)
                                        Text(
                                            (if (valores.first >= 0) "+" else "") +
                                                formatoPrecio(r.capital * valores.first / 100.0, 0) + " USD",
                                            color = color, fontWeight = FontWeight.ExtraBold
                                        )
                                        Badge22(
                                            formatoVariacion(valores.first),
                                            valores.first >= 0
                                        )
                                        BarraSegmentada22(
                                            (abs(valores.first) / 100.0).toFloat()
                                                .coerceIn(0f, 1f),
                                            color, 8
                                        )
                                    }
                                }
                            }
                        }
                    Rejilla22(espec22("SIMULADOR").columnasRejilla, bloquesEscenario)
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(Verde.copy(alpha = 0.13f))
                            .border(1.dp, Verde.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Row(Modifier.fillMaxWidth()) {
                            Text("Valor estimado a ${r.horizonteMeses} meses",
                                color = Texto, modifier = Modifier.weight(1f))
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${formatoPrecio(r.valorNeutral, 0)} USD",
                                    color = Verde, fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold)
                                Text("Escenario neutral (mediana histórica)",
                                    color = TextoSuave, fontSize = 10.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Peor ventana ${formatoVariacion(r.peorVentanaPct)} · " +
                            "mejor ${formatoVariacion(r.mejorVentanaPct)} · " +
                            "peor caída dentro de ventana ${formatoVariacion(r.maxCaidaPct)}.",
                        color = TextoSuave, fontSize = 11.sp
                    )
                    Text(r.aviso, color = Ambar, fontSize = 11.sp)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

// ---------- Informes, memoria e investigación ----------

@Composable
fun PantallaInformes(state: UiState, vm: CryptoViewModel) {
    val contexto = LocalContext.current
    val defs = defsConPrecio(state)
    var elegido by remember(defs.map { it.id }) {
        mutableStateOf(defs.firstOrNull { it.id == "btc" } ?: defs.firstOrNull())
    }
    val def = elegido ?: defs.firstOrNull()
    var textoVisible by remember { mutableStateOf<Pair<String, String>?>(null) }
    val puntos = remember(state.quotes, state.series, state.expedientes) {
        puntuaciones(state)
    }

    fun compartir(titulo: String, texto: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, titulo)
            putExtra(Intent.EXTRA_TEXT, texto)
        }
        contexto.startActivity(Intent.createChooser(intent, titulo))
    }

    fun generarInforme(tipo: String) {
        val ahora = System.currentTimeMillis()
        val texto = generarInformeTexto(
            tipo, ahora, puntos, state.miedoCodicia, state.expedientes,
            state.anomalias,
            state.eventosMacro.filter { it.instanteEn >= ahora }
                .sortedBy { it.instanteEn }
        )
        vm.guardarMemoriaFase8(
            MemoriaFase8Entity(
                tipo = "INFORME", assetId = "", simbolo = "",
                titulo = "Informe $tipo del mercado", detalle = texto,
                sesgo = "", probabilidad = 0, precio = 0.0, creadoEn = ahora
            )
        )
        textoVisible = "Informe $tipo" to texto
    }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { TituloCuerpo21("Resumen", "Informes y memoria histórica") }
        item {
            EncabezadoReferencia(
                "FASE 8", "INFORMES Y", "MEMORIA HISTÓRICA",
                "Consulta, genera y guarda el conocimiento de cada análisis. " +
                    "Tu memoria de mercado, siempre disponible.",
                chip = "Exportable", icono = Icons.Filled.Article
            )
        }
        item {
            Text("Informes", color = Texto, fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold)
        }
        val tiposInforme = listOf(
            Triple("DIARIO", "Informe diario del mercado", "Sesgo, volatilidad y puntuaciones de hoy"),
            Triple("SEMANAL", "Resumen semanal", "Rendimiento, riesgos y escenarios clave"),
            Triple("IA", "Informe de volatilidad", "Análisis con indicadores locales y rangos")
        )
        item {
            // Informes en rejilla de 3 columnas (espec22 INFORMES).
            val bloquesInforme: List<@Composable () -> Unit> =
                tiposInforme.map { (chip, titulo, detalle) ->
                    {
                        Tarjeta {
                            Column {
                                IconoVolumen22(
                                    chip.take(2),
                                    if (chip == "DIARIO") Verde else Cian, 38
                                )
                                Spacer(Modifier.height(6.dp))
                                ChipRelieve(chip, if (chip == "DIARIO") Verde else Cian)
                                Text(titulo, color = Texto, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(detalle, color = TextoSuave, fontSize = 11.sp)
                                Text("Texto exportable · se guarda en memoria",
                                    color = TextoSuave, fontSize = 10.sp)
                                Spacer(Modifier.height(8.dp))
                                BotonNeon("Ver informe", Modifier.fillMaxWidth()) {
                                    generarInforme(chip.lowercase())
                                }
                            }
                        }
                    }
                }
            Rejilla22(espec22("INFORMES").columnasRejilla, bloquesInforme)
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoHexagonoDetalle(Icons.Filled.History, Cian, 42)
                Spacer(Modifier.width(10.dp))
                Text("Historial de escenarios", color = Texto, fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                ChipRelieve("${state.memoriaFase8.size} guardados", Cian)
            }
        }
        if (state.memoriaFase8.isEmpty()) {
            item {
                Tarjeta {
                    Text(
                        "Memoria vacía todavía. Guarda un escenario en " +
                            "Oportunidades, ejecuta una simulación o genera un " +
                            "informe: quedará aquí con su hora y precio real.",
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
            }
        }
        item {
            Tarjeta {
                TrioStats22(
                    listOf(
                        Triple("${state.memoriaFase8.size}", "Guardados", Cian),
                        Triple(
                            "${state.memoriaFase8.count { it.tipo == "ESCENARIO" }}",
                            "Escenarios", Verde
                        ),
                        Triple(
                            "${state.memoriaFase8.count { it.tipo == "INFORME" }}",
                            "Informes", Texto
                        )
                    )
                )
            }
        }
        if (state.memoriaFase8.isNotEmpty()) {
            item { CabeceraTabla22(listOf("ESCENARIO / INFORME", "FECHA", "ESTADO")) }
        }
        items(state.memoriaFase8.take(30)) { m ->
            val estado = if (m.tipo == "ESCENARIO") {
                estadoEscenarioGuardado(
                    m.sesgo, m.precio, state.quotes[m.assetId]?.precio,
                    m.creadoEn, System.currentTimeMillis()
                )
            } else m.tipo
            val colorEstado = when (estado) {
                "ACIERTO" -> Verde
                "NO SE CUMPLIÓ" -> Rojo
                "EN CURSO" -> Cian
                else -> TextoSuave
            }
            Tarjeta(alTocar = { textoVisible = m.titulo to m.detalle }) {
                FilaDensa22(
                    simbolo = m.simbolo.ifBlank { m.tipo }.take(2),
                    nombre = m.titulo,
                    subtitulo = horaMexico8(m.creadoEn) +
                        if (m.probabilidad > 0) " · Prob. estimada ${m.probabilidad}%" else "",
                    valor = if (m.precio > 0) formatoPrecio(m.precio, 4) else "",
                    badge = estado,
                    badgePositivo = estado != "NO SE CUMPLIÓ",
                    color = colorEstado,
                    alTocar = { textoVisible = m.titulo to m.detalle }
                )
                if (m.precio > 0) Text(
                    "Precio al guardar: ${formatoPrecio(m.precio, 4)}",
                    color = TextoSuave, fontSize = 11.sp
                )
                if (m.probabilidad > 0) {
                    BarraSegmentada22(m.probabilidad / 100f, colorEstado)
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoHexagonoDetalle(Icons.Filled.Search, Verde, 42)
                Spacer(Modifier.width(10.dp))
                Text("Investigación profunda", color = Texto, fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                ChipRelieve("IA AVANZADA", Verde)
            }
        }
        if (defs.isNotEmpty()) item { SelectorActivo8(defs, def) { elegido = it } }
        item {
            Tarjeta {
                Text("Análisis a demanda", color = Texto, fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text(
                    "Genera un informe completo con datos históricos, " +
                        "indicadores, escenarios y fuentes enlazadas del " +
                        "activo elegido. Todo el mercado, sin preferencia.",
                    color = TextoSuave, fontSize = 12.sp
                )
                Spacer(Modifier.height(8.dp))
                Rejilla22(
                    3,
                    listOf<@Composable () -> Unit>(
                        { ChipRelieve("Histórico", Cian) },
                        { ChipRelieve("Patrones", Cian) },
                        { ChipRelieve("Escenarios", Verde) }
                    )
                )
                Spacer(Modifier.height(10.dp))
                BotonNeon("✦ Iniciar investigación", Modifier.fillMaxWidth()) {
                    if (def != null) {
                        val ahora = System.currentTimeMillis()
                        val cierres = cierresDe(state, def.id)
                        val conjunto = generarEscenarios(
                            def, state.quotes[def.id], cierres,
                            expedientesDe(state, def).size,
                            state.miedoCodicia?.valor, ahora
                        )
                        val correlaciones = calcularCorrelaciones(
                            state.series, 30, ahora
                        ).filter { it.a == def.id || it.b == def.id }
                            .sortedByDescending { abs(it.coeficiente) }
                            .take(5)
                            .map { c ->
                                val otro = if (c.a == def.id) c.b else c.a
                                val simboloOtro = (ACTIVOS + state.ajustes.seguidosExtraDefs())
                                    .firstOrNull { it.id == otro }?.simbolo ?: otro
                                "${def.simbolo}–$simboloOtro: r=${String.format(Locale.US, "%.2f", c.coeficiente)} " +
                                    "(${c.muestras} muestras, 30 días)"
                            }
                        val texto = generarInvestigacionTexto(
                            def, conjunto,
                            puntos.firstOrNull { it.def.id == def.id },
                            cierres,
                            state.series.firstOrNull { it.assetId == def.id }?.fuente
                                ?: "sin serie cargada",
                            expedientesDe(state, def), correlaciones, ahora
                        )
                        vm.guardarMemoriaFase8(
                            MemoriaFase8Entity(
                                tipo = "INVESTIGACION", assetId = def.id,
                                simbolo = def.simbolo,
                                titulo = "Investigación ${def.simbolo}",
                                detalle = texto,
                                sesgo = conjunto?.principal?.nombre ?: "",
                                probabilidad = conjunto?.principal?.probabilidadPct ?: 0,
                                precio = state.quotes[def.id]?.precio ?: 0.0,
                                creadoEn = ahora
                            )
                        )
                        textoVisible = "Investigación ${def.simbolo}" to texto
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    textoVisible?.let { (titulo, texto) ->
        AlertDialog(
            onDismissRequest = { textoVisible = null },
            containerColor = Tarjeta,
            title = { Text(titulo, color = Texto, fontWeight = FontWeight.ExtraBold) },
            text = {
                LazyColumn(Modifier.height(420.dp)) {
                    item {
                        Text(texto, color = TextoSuave, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { compartir(titulo, texto) }) {
                    Text("Exportar / compartir", color = Verde,
                        fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { textoVisible = null }) {
                    Text("Cerrar", color = Cian)
                }
            }
        )
    }
}
