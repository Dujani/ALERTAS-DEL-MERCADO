package com.dujani.cryptoalert

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

// ---------- Fase 5: pantallas clon de fase05-*.webp ----------
// Fase 22: distribución interna según lámina (filas densas con
// badge/mini-velas, TrioStats22, Subtarjetas22, Rejilla22,
// BarraSegmentada22 y CabeceraTabla22); datos/callbacks intactos.
// Etiquetas tal cual las imágenes aprobadas; valores reales medidos.

@Composable
private fun EncabezadoFase5(
    fase: String, titulo: String, tituloCian: String, subtitulo: String
) {
    Text(fase, color = Cian, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    Row {
        Text(titulo, color = Texto, fontWeight = FontWeight.Bold, fontSize = 28.sp)
        if (tituloCian.isNotEmpty()) {
            Text(
                tituloCian, color = Cian,
                fontWeight = FontWeight.Bold, fontSize = 28.sp
            )
        }
    }
    Text(subtitulo, color = TextoSuave, fontSize = 13.sp)
}

@Composable
private fun ChipFase5(texto: String, seleccionado: Boolean, alTocar: () -> Unit) {
    Chip27(texto, Cian, elegido = seleccionado, alTocar = alTocar)  // Fase 27
}

private fun fmtZ(z: Double?): String =
    if (z == null) "—" else String.format(Locale.US, "%+.1f", z)
        .replace(".", ",")

private fun fmtUsdM(v: Double): String = when {
    abs(v) >= 1_000_000_000 -> String.format(
        Locale.US, "%s$%.1f mil M", if (v < 0) "-" else "", abs(v) / 1e9
    ).replace(".", ",")
    abs(v) >= 1_000_000 -> String.format(
        Locale.US, "%s$%.1f M", if (v < 0) "-" else "", abs(v) / 1e6
    ).replace(".", ",")
    else -> formatoUsdGrande(v)
}

// ----- ANOMALÍAS (clon fase05-anomalias) -----

@Composable
fun PantallaAnomalias(
    state: UiState,
    vm: CryptoViewModel,
    abrirActivo: (AssetDef) -> Unit,
    irA: (Seccion) -> Unit = {}
) {
    val ajustes = state.ajustes
    var filtro by remember { mutableStateOf("Todo el mercado") }
    var universo by remember { mutableStateOf<List<Anomalia>>(emptyList()) }
    var cargandoUniverso by remember { mutableStateOf(false) }
    var errorUniverso by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { vm.asegurarSeries() }
    LaunchedEffect(filtro, ajustes.umbralZAnomalia) {
        if (filtro == "Todo el mercado" && universo.isEmpty()) {
            cargandoUniverso = true
            try {
                // Universo por lotes: dos páginas de CoinGecko (200
                // activos) sin preferencia, Z transversal del lote.
                val lote = ArrayList<ItemCatalogo>()
                for (pagina in 1..2) {
                    lote += vm.mercadoCripto(pagina).first
                }
                universo = anomaliasUniverso(
                    lote, ajustes.umbralZAnomalia, System.currentTimeMillis()
                )
                errorUniverso = if (lote.isEmpty()) {
                    "CoinGecko no respondió; se muestran las anomalías " +
                        "de tus activos seguidos."
                } else null
            } catch (e: Exception) {
                errorUniverso = "No se pudo cargar el universo: ${e.message}"
            } finally {
                cargandoUniverso = false
            }
        }
    }

    val seguidas = state.anomalias
    val mostrar = when (filtro) {
        "Seguidos" -> seguidas
        "Sin noticia" -> (seguidas + universo).filter { it.sinNoticia }
            .distinctBy { it.assetId }
        else -> (seguidas + universo).distinctBy { it.assetId }
            .sortedByDescending { it.zAbs }
    }

    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            EncabezadoFase5(
                "FASE 5", "ANOMALÍAS", "",
                "Detecta movimientos extremos sin noticia localizada " +
                    "en todo el mercado."
            )
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Todo el mercado", "Seguidos", "Sin noticia").forEach {
                    ChipFase5(it, filtro == it) { filtro = it }
                }
                if (cargandoUniverso) Chip("CONSULTANDO…", Cian)
            }
            if (state.cargandoSeries) {
                Text(
                    "Descargando series históricas para calcular la Z…",
                    color = TextoSuave, fontSize = 12.sp
                )
            }
            errorUniverso?.let {
                Text(it, color = Ambar, fontSize = 12.sp)
            }
        }
        item {
            Tarjeta {
                Text(
                    "UMBRAL EDITABLE", color = Cian,
                    fontWeight = FontWeight.Bold, fontSize = 13.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("PUNTUACIÓN Z MÍNIMA", color = Texto)
                        Text("|Z| ≥", color = TextoSuave, fontSize = 12.sp)
                    }
                    Text(
                        String.format(Locale.US, "%.1f", ajustes.umbralZAnomalia)
                            .replace(".", ","),
                        color = Verde, fontWeight = FontWeight.Bold,
                        fontSize = 30.sp
                    )
                }
                Slider(
                    value = ajustes.umbralZAnomalia.toFloat(),
                    onValueChange = {
                        vm.guardarAjustes(
                            ajustes.copy(
                                umbralZAnomalia =
                                    (Math.round(it * 10) / 10.0)
                                        .coerceIn(1.5, 5.0)
                            )
                        )
                    },
                    valueRange = 1.5f..5.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = Verde, activeTrackColor = Cian
                    )
                )
                Row {
                    Text("1,5", color = TextoSuave, fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                    Text("3,0", color = TextoSuave, fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                    Text("5,0", color = TextoSuave, fontSize = 11.sp)
                }
                Text(
                    "Solo se muestran activos con |Z| igual o superior " +
                        "al umbral.",
                    color = TextoSuave, fontSize = 12.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Avisarme de anomalías",
                            color = Texto, fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Desactivado por defecto; enfriamiento de 6 horas.",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = ajustes.alertaAnomalias,
                        onCheckedChange = {
                            vm.guardarAjustes(ajustes.copy(alertaAnomalias = it))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Fondo, checkedTrackColor = Verde
                        )
                    )
                }
            }
        }
        item {
            Tarjeta {
                TrioStats22(
                    listOf(
                        Triple("${mostrar.size}", "Anomalías sobre el umbral", Verde),
                        Triple(
                            "${mostrar.count { it.sinNoticia }}",
                            "Sin noticia localizada", Ambar
                        ),
                        Triple(
                            String.format(Locale.US, "%.1f", ajustes.umbralZAnomalia)
                                .replace(".", ","),
                            "Umbral |Z| mínimo", Cian
                        )
                    )
                )
            }
            Spacer(Modifier.height(8.dp))
            // Lámina: tres conceptos en rejilla de 3 columnas.
            Rejilla22(
                3,
                listOf<@Composable () -> Unit>(
                    {
                        Subtarjeta22 {
                            Column {
                                IconoVolumen22("Σ", Cian, 30)
                                Spacer(Modifier.height(5.dp))
                                Text("PUNTUACIÓN DE ANOMALÍA", color = Texto, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("DESVIACIÓN RESPECTO AL COMPORTAMIENTO HABITUAL.", color = TextoSuave, fontSize = 11.sp)
                            }
                        }
                    },
                    {
                        Subtarjeta22 {
                            Column {
                                IconoVolumen22("≋", Verde, 30)
                                Spacer(Modifier.height(5.dp))
                                Text("VOLATILIDAD", color = Texto, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("EXPANSIÓN DEL RANGO Y VOLUMEN RECIENTE.", color = TextoSuave, fontSize = 11.sp)
                            }
                        }
                    },
                    {
                        Subtarjeta22 {
                            Column {
                                IconoVolumen22("⚠", Ambar, 30)
                                Spacer(Modifier.height(5.dp))
                                Text("MOVIMIENTO SIN NOTICIA", color = Ambar, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("SIN NOTICIA LOCALIZADA EN FUENTES RASTREADAS.", color = TextoSuave, fontSize = 11.sp)
                            }
                        }
                    }
                )
            )
        }
        if (mostrar.isNotEmpty()) {
            item { CabeceraTabla22(listOf("ACTIVO", "PRECIO", "24H", "PUNTUACIÓN DE ANOMALÍA")) }
        }
        if (mostrar.isEmpty()) {
            item {
                Tarjeta {
                    Text(
                        if (state.series.isEmpty()) {
                            "Todavía no hay series históricas descargadas. " +
                                "Entra en Intermercado o espera a que termine " +
                                "la descarga; sin serie no se inventa la Z."
                        } else {
                            "Ningún activo supera el umbral Z " +
                                "${ajustes.umbralZAnomalia} ahora mismo. " +
                                "Baja el umbral para ver movimientos menores."
                        },
                        color = TextoSuave, fontSize = 13.sp
                    )
                }
            }
        }
        items(mostrar, key = { it.assetId + it.simbolo }) { anomalia ->
            val abrir = {
                val def = (ACTIVOS + ajustes.seguidosExtraDefs())
                    .firstOrNull { it.id == anomalia.assetId }
                if (def != null) abrirActivo(def)
            }
            Tarjeta(alTocar = abrir) {
                // Lámina: icono|nombre|precio+badge|mini-velas en una fila.
                FilaDensa22(
                    simbolo = anomalia.simbolo.take(2),
                    nombre = anomalia.nombre,
                    subtitulo = "${anomalia.simbolo} / USDT",
                    valor = Moneda56.simbolo() + formatoPrecio(anomalia.precio, 2),
                    badge = formatoVariacion(anomalia.variacion24h) +
                        if (anomalia.variacion24h >= 0) " ▲" else " ▼",
                    badgePositivo = anomalia.variacion24h >= 0,
                    color = if (anomalia.variacion24h >= 0) Verde else Rojo,
                    alTocar = abrir
                ) {
                    if (anomalia.velas.isNotEmpty()) {
                        MiniVelas(anomalia.velas.takeLast(24))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Subtarjetas22(
                    izquierda = {
                        Column {
                            Text("VOLATILIDAD", color = TextoSuave, fontSize = 11.sp)
                            Text(
                                anomalia.volatilidadDeltaPct?.let {
                                    formatoVariacion(it)
                                } ?: "sin serie",
                                color = Cian, fontWeight = FontWeight.Bold
                            )
                            BarraSegmentada22(
                                ((anomalia.volatilidadDeltaPct ?: 0.0) / 200.0)
                                    .toFloat().coerceIn(0f, 1f),
                                Cian
                            )
                            if (anomalia.volumenRatio != null) {
                                Text(
                                    "Volumen " + String.format(
                                        Locale.US, "%.2f×", anomalia.volumenRatio
                                    ),
                                    color = TextoSuave, fontSize = 11.sp
                                )
                            }
                            if (anomalia.sinNoticia) {
                                Text(
                                    "⚠ Movimiento sin noticia localizada",
                                    color = Ambar, fontSize = 11.sp
                                )
                            }
                        }
                    },
                    derecha = {
                        Column {
                            Text("PUNTUACIÓN DE ANOMALÍA", color = TextoSuave, fontSize = 9.sp)
                            Text(
                                fmtZ(anomalia.zRendimiento),
                                color = Verde, fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            )
                            BarraSegmentada22(
                                (anomalia.zAbs / 5.0).toFloat().coerceIn(0f, 1f),
                                Verde
                            )
                        }
                    }
                )
                Spacer(Modifier.height(6.dp))
                Text(anomalia.explicacion, color = TextoSuave, fontSize = 12.sp)
                Text(
                    "Fuente: ${anomalia.fuente} · ${anomalia.muestras} muestras · " +
                        "dato de ${antigüedad(anomalia.datoEn, System.currentTimeMillis())}",
                    color = TextoSuave, fontSize = 11.sp
                )
            }
        }
        if (state.anomaliasHistorial.isNotEmpty()) {
            item {
                Text(
                    "HISTORIAL DE ANOMALÍAS", color = Cian,
                    fontWeight = FontWeight.Bold, fontSize = 13.sp
                )
            }
            item { CabeceraTabla22(listOf("ACTIVO", "Z", "24H", "CUÁNDO")) }
            items(state.anomaliasHistorial.take(20), key = { it.id }) { h ->
                Tarjeta {
                    FilaDensa22(
                        simbolo = h.simbolo.take(2),
                        nombre = h.simbolo,
                        subtitulo = antigüedad(h.detectadaEn, System.currentTimeMillis()),
                        valor = "Z ${fmtZ(h.zRendimiento)}",
                        badge = formatoVariacion(h.variacion24h),
                        badgePositivo = h.variacion24h >= 0,
                        color = if (h.variacion24h >= 0) Verde else Rojo
                    )
                    Text(h.explicacion, color = TextoSuave, fontSize = 12.sp)
                }
            }
        }
        // Fase 29: mapa de calor, riesgos acumulados y contagio al
        // final del cuerpo, sin perder la funcion.
        item { PanelRiesgos29(state, irA) }
    }
}

// ----- FLUJOS Y LIQUIDEZ (clon fase05-flujos-liquidez) -----

@Composable
fun PantallaFlujos(
    state: UiState,
    vm: CryptoViewModel,
    abrirBallenas: () -> Unit
) {
    val pares = listOf(
        "BTC/USDT" to "XBTUSD", "ETH/USDT" to "ETHUSD",
        "XRP/USDT" to "XRPUSD", "SOL/USDT" to "SOLUSD"
    )
    var par by remember { mutableStateOf(pares.first()) }
    var rango by remember { mutableStateOf("24H") }
    LaunchedEffect(par) { vm.cargarFlujos(par.second, par.first) }
    val flujos = state.flujos
    val prof = flujos?.profundidad
    val stable = flujos?.stablecoins

    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { TituloCuerpo26("Flujos de capital", "Liquidez y libro real") }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    EncabezadoFase5(
                        "FASE 5", "FASE 5 · ", "FLUJOS Y LIQUIDEZ",
                        "Liquidez, entradas y salidas en tiempo real"
                    )
                }
                if (state.cargandoFlujos) Chip("CONSULTANDO…", Cian)
            }
            Text(
                if (flujos != null) {
                    "Actualizado " +
                        antigüedad(flujos.obtenidoEn, System.currentTimeMillis()) +
                        if (state.flujosDesdeCache) " (caché)" else ""
                } else "Consultando fuentes reales…",
                color = TextoSuave, fontSize = 12.sp
            )
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pares.forEach { p ->
                    ChipFase5(p.first, par == p) { par = p }
                }
            }
        }
        item {
            // Lámina: LIQUIDEZ TOTAL | ENTRADAS | SALIDAS en un trío.
            Tarjeta {
                TrioStats22(
                    listOf(
                        Triple(
                            prof?.let { fmtUsdM(it.liquidezTotal) } ?: "—",
                            "LIQUIDEZ TOTAL · libro ±2 % · ${prof?.niveles ?: 0} niveles",
                            Cian
                        ),
                        Triple(
                            stable?.let { fmtUsdM(it.cambioDiaUsd) } ?: "—",
                            "ENTRADAS · stablecoins 24 h (emisión neta)",
                            Verde
                        ),
                        Triple(
                            stable?.let { fmtUsdM(-minOf(it.cambioDiaUsd, 0.0)) } ?: "—",
                            "SALIDAS · quema neta 24 h si es negativa",
                            Rojo
                        )
                    )
                )
            }
        }
        item {
            Tarjeta {
                Row {
                    Text(
                        "Gráfico de flujo", color = Texto,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "Flujo neto  ·  ● Entradas  ● Salidas",
                        color = TextoSuave, fontSize = 11.sp
                    )
                }
                CabeceraTabla22(listOf("PERIODO", "FLUJO", "NETO"))
                // Barras reales: cambio de stablecoins día/semana/mes y
                // desequilibrio del libro; sin serie inventada.
                val barras = listOf(
                    "Stablecoins 24 h" to (stable?.cambioDiaUsd ?: 0.0),
                    "Stablecoins 7 días" to (stable?.cambioSemanaUsd ?: 0.0),
                    "Stablecoins 30 días" to (stable?.cambioMesUsd ?: 0.0)
                )
                val maxAbs = barras.maxOfOrNull { abs(it.second) }
                    ?.takeIf { it > 0 } ?: 1.0
                barras.forEach { (etiqueta, valor) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            etiqueta, color = TextoSuave, fontSize = 11.sp,
                            modifier = Modifier.width(130.dp)
                        )
                        Box(Modifier.weight(1f).height(14.dp)) {
                            Canvas(Modifier.fillMaxSize()) {
                                val centro = size.width / 2
                                val ancho = (abs(valor) / maxAbs).toFloat() *
                                    (size.width / 2)
                                drawRect(
                                    if (valor >= 0) Verde else Rojo,
                                    topLeft = Offset(
                                        if (valor >= 0) centro else centro - ancho,
                                        2f
                                    ),
                                    size = Size(ancho, size.height - 4f)
                                )
                                drawLine(
                                    TextoSuave, Offset(centro, 0f),
                                    Offset(centro, size.height), 1f
                                )
                            }
                        }
                        Text(
                            fmtUsdM(valor),
                            color = if (valor >= 0) Verde else Rojo,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(90.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("1H", "4H", "24H", "7D").forEach { r ->
                        ChipFase5(r, rango == r) { rango = r }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        "Flujo neto stablecoins: " +
                            (stable?.let { fmtUsdM(it.cambioDiaUsd) } ?: "—"),
                        color = Verde, fontSize = 12.sp
                    )
                }
                Text(
                    "El rango solo cambia la etiqueta de lectura: DefiLlama " +
                        "publica circulación diaria/semanal/mensual, no " +
                        "flujo horario; no se inventa la serie.",
                    color = TextoSuave, fontSize = 11.sp
                )
            }
        }
        item {
            // Lámina: Profundidad del libro | Spread lado a lado.
            Subtarjetas22(
                izquierda = {
                Column {
                    Row {
                        Text(
                            "Profundidad del libro", color = Texto,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Chip(par.first, Cian)
                    }
                    if (prof == null) {
                        Text(
                            "Sin dato del libro de Kraken todavía.",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    } else {
                        listOf(
                            "±1 %" to (prof.compras1Pct to prof.ventas1Pct),
                            "±2 %" to (prof.compras2Pct to prof.ventas2Pct),
                            "±5 %" to (prof.compras5Pct to prof.ventas5Pct)
                        ).forEach { (etiqueta, valores) ->
                            val total = valores.first + valores.second
                            val pctCompras = if (total > 0) {
                                valores.first / total * 100
                            } else 0.0
                            Text(
                                "Compras $etiqueta · ${fmtUsdM(valores.first)} " +
                                    "(${String.format(Locale.US, "%.0f", pctCompras)} %)",
                                color = Verde, fontSize = 12.sp
                            )
                            Text(
                                "Ventas $etiqueta · ${fmtUsdM(valores.second)} " +
                                    "(${String.format(Locale.US, "%.0f", 100 - pctCompras)} %)",
                                color = Rojo, fontSize = 12.sp
                            )
                            BarraSegmentada22((pctCompras / 100.0).toFloat(), Verde, 10)
                            BarraSegmentada22(((100 - pctCompras) / 100.0).toFloat(), Rojo, 10)
                        }
                        Text(
                            "Desequilibrio compras/ventas ±2 %: " +
                                String.format(Locale.US, "%.2f×", prof.desequilibrio),
                            color = TextoSuave, fontSize = 11.sp
                        )
                    }
                }
                },
                derecha = {
                Column {
                    Row {
                        Text(
                            "Spread", color = Texto,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Chip(
                            when {
                                prof == null -> "—"
                                prof.spreadPct < 0.05 -> "Óptimo"
                                prof.spreadPct < 0.2 -> "Normal"
                                else -> "Amplio"
                            },
                            Verde
                        )
                    }
                    Text(
                        prof?.let {
                            String.format(Locale.US, "%.3f %%", it.spreadPct)
                                .replace(".", ",")
                        } ?: "—",
                        color = Texto, fontWeight = FontWeight.Bold,
                        fontSize = 28.sp
                    )
                    if (prof != null) {
                        Text(
                            "Bid ${formatoPrecio(prof.mejorCompra, 2)} · " +
                                "Ask ${formatoPrecio(prof.mejorVenta, 2)}",
                            color = TextoSuave, fontSize = 11.sp
                        )
                    }
                    val velasBtc = state.quotes["btc"]?.velas ?: emptyList()
                    if (velasBtc.isNotEmpty()) {
                        MiniVelas(
                            velasBtc.takeLast(32),
                            Modifier.fillMaxWidth().height(54.dp)
                        )
                    }
                }
                }
            )
        }
        item {
            Subtarjetas22(
                izquierda = {
                Column {
                    Text(
                        "Stablecoins en circulación", color = Texto,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        stable?.let { fmtUsdM(it.totalUsd) } ?: "—",
                        color = Cian, fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                    stable?.principales?.forEach { (simbolo, valor) ->
                        FilaDensa22(
                            simbolo = simbolo.take(2), nombre = simbolo,
                            valor = fmtUsdM(valor), color = Cian
                        )
                    }
                    Text(
                        "Fuente: DefiLlama. Emisión neta = liquidez " +
                            "potencial, no compra confirmada.",
                        color = TextoSuave, fontSize = 11.sp
                    )
                }
                },
                derecha = {
                Column {
                    Text(
                        "⚠ Métrica no disponible", color = Ambar,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Flujo por billeteras (Exchange Inflow/Outflow) y " +
                            "flujos ETF",
                        color = Texto, fontSize = 13.sp
                    )
                    Proximamente26("Flujos ETF y por billeteras: sin fuente gratuita verificada")
                    Text(
                        "No disponible: sin fuente gratuita verificada " +
                            "para este feed. Se mostrará cuando exista " +
                            "una fiable; no se estima como real.",
                        color = TextoSuave, fontSize = 11.sp
                    )
                    Chip("Sin datos por ahora", Ambar)
                }
                }
            )
        }
        if (!flujos?.interesAbierto.isNullOrEmpty()) {
            item {
                Tarjeta {
                    Text(
                        "Interés abierto · Kraken Futuros (perpetuos)",
                        color = Texto, fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Posiciones abiertas y funding reales de la API " +
                            "pública de Kraken.",
                        color = TextoSuave, fontSize = 11.sp
                    )
                    CabeceraTabla22(listOf("ACTIVO", "INTERÉS ABIERTO", "FUNDING"))
                    flujos!!.interesAbierto.take(8).forEach { oi ->
                        FilaDensa22(
                            simbolo = oi.simbolo.take(2),
                            nombre = oi.simbolo,
                            subtitulo = oi.fundingRate?.let {
                                "funding " + String.format(
                                    Locale.US, "%+.4f %%", it * 100
                                )
                            } ?: "funding —",
                            valor = fmtUsdM(oi.interesAbiertoUsd),
                            badge = oi.fundingRate?.let {
                                String.format(Locale.US, "%+.3f %%", it * 100)
                            } ?: "",
                            badgePositivo = (oi.fundingRate ?: 0.0) >= 0,
                            color = Cian
                        )
                    }
                }
            }
        }
        item {
            // Accesos en rejilla 2 col según espec22("FLUJOS").
            Rejilla22(
                espec22("FLUJOS").columnasRejilla,
                listOf<@Composable () -> Unit>(
                    {
                        AccesoRejilla22(
                            "🐋", "Ballenas · compras, ventas y transferencias grandes",
                            Verde, alTocar = abrirBallenas
                        )
                    },
                    {
                        AccesoRejilla22(
                            "ETF", "Flujos ETF", Ambar,
                            disponible = false,
                            motivo = "Sin fuente gratuita verificada",
                            alTocar = {}
                        )
                    }
                )
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Datos reales de Kraken y DefiLlama · No es asesoramiento " +
                    "financiero",
                color = TextoSuave, fontSize = 11.sp
            )
        }
    }
}

// ----- CALENDARIO MACRO (clon fase05-calendario-macro) -----

private fun fechaMexico(instanteEn: Long): String =
    SimpleDateFormat("EEE, d MMM · HH:mm 'h'", Locale("es", "MX")).apply {
        timeZone = TimeZone.getTimeZone("America/Mexico_City")
    }.format(Date(instanteEn))

@Composable
fun PantallaCalendarioMacro(
    state: UiState,
    vm: CryptoViewModel,
    abrirExpedientes: () -> Unit
) {
    val context = LocalContext.current
    var filtro by remember { mutableStateOf("Todos") }
    LaunchedEffect(Unit) { vm.cargarCalendario() }
    val ahora = System.currentTimeMillis()
    val futuros = state.eventosMacro.filter { it.instanteEn > ahora - 86_400_000L }
    val mostrar = futuros.filter {
        filtro == "Todos" || it.organismo == filtro ||
            (filtro == "CPI" && it.titulo.contains("PCE")) ||
            (filtro == "Empleo" && it.titulo.contains("Ingreso"))
    }.sortedBy { it.instanteEn }
    val proximo = mostrar.firstOrNull { it.instanteEn > ahora }

    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { TituloCuerpo26("Próximos eventos", "Calendario macro oficial") }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    EncabezadoFase5(
                        "FASE 5", "CALENDARIO ", "MACRO",
                        "Eventos que mueven el mercado cripto"
                    )
                }
                if (state.cargandoCalendario) Chip("CONSULTANDO…", Cian)
            }
            Text(
                "Hora de México (America/Mexico_City)" +
                    if (state.calendarioEn > 0) {
                        " · guardado " +
                            antigüedad(state.calendarioEn, ahora)
                    } else "",
                color = TextoSuave, fontSize = 12.sp
            )
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Todos", "FED", "BCE", "BEA", "CPI", "Empleo").forEach {
                    ChipFase5(it, filtro == it) { filtro = it }
                }
            }
        }
        item {
            Tarjeta {
                TrioStats22(
                    listOf(
                        Triple("${mostrar.size}", "Eventos en el filtro", Cian),
                        Triple(
                            "${mostrar.count { it.impacto == ImpactoMacro.ALTO }}",
                            "Impacto alto", Rojo
                        ),
                        Triple(
                            proximo?.organismo ?: "—",
                            "Próximo organismo", Verde
                        )
                    )
                )
            }
            Spacer(Modifier.height(8.dp))
            // Banxico/BLS/INEGI: nombre + PRÓXIMAMENTE rojo debajo, pulsable.
            Tarjeta(alTocar = {}) {
                NombreConEstado26(
                    "Banxico · BLS · INEGI", disponible = false,
                    motivo = "No ofrecen calendario legible por máquina " +
                        "(verificado 2026-12-17); no se inventan sus fechas."
                )
            }
        }
        if (proximo != null) {
            item {
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoHexagono(proximo.organismo.take(2), Cian)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                proximo.titulo, color = Texto,
                                fontWeight = FontWeight.Bold, fontSize = 20.sp
                            )
                            Text(
                                proximo.detalle, color = TextoSuave,
                                fontSize = 12.sp
                            )
                        }
                        Chip("● PRÓXIMO EVENTO", Verde)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "CUENTA ATRÁS", color = TextoSuave, fontSize = 11.sp
                    )
                    val restoSeg = ((proximo.instanteEn - ahora) / 1000)
                        .coerceAtLeast(0)
                    // Cuenta atrás en rejilla de 4 sub-tarjetas.
                    val bloquesCuenta: List<@Composable () -> Unit> = listOf(
                        "%02d".format(restoSeg / 86_400) to "DÍAS",
                        "%02d".format((restoSeg % 86_400) / 3600) to "HORAS",
                        "%02d".format((restoSeg % 3600) / 60) to "MIN",
                        "%02d".format(restoSeg % 60) to "SEG"
                    ).map { (valor, etiqueta) ->
                        {
                            Subtarjeta22 {
                                Column {
                                    Text(
                                        valor, color = Cian,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 26.sp
                                    )
                                    Text(
                                        etiqueta, color = TextoSuave,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                    Rejilla22(4, bloquesCuenta)
                    Spacer(Modifier.height(8.dp))
                    Row {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Hora de México", color = Cian, fontSize = 11.sp
                            )
                            Text(
                                fechaMexico(proximo.instanteEn), color = Texto,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column {
                            Text(
                                "IMPACTO", color = TextoSuave, fontSize = 10.sp
                            )
                            Text(
                                proximo.impacto.etiqueta,
                                color = if (proximo.impacto == ImpactoMacro.ALTO) {
                                    Rojo
                                } else Ambar,
                                fontWeight = FontWeight.Bold, fontSize = 18.sp
                            )
                        }
                    }
                    Text(
                        "Expectativa: " + (proximo.expectativa
                            ?: "la fuente oficial no publica expectativa") +
                            " · Anterior: " + (proximo.anterior ?: "sin dato"),
                        color = TextoSuave, fontSize = 11.sp
                    )
                    Text(
                        "Ver detalle ›", color = Cian, fontSize = 12.sp,
                        modifier = Modifier.clickable {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(proximo.enlace))
                            )
                        }.padding(vertical = 8.dp)
                    )
                }
            }
        }
        item {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Recordarme antes del evento",
                            color = Texto, fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Desactivado por defecto. Aviso " +
                                "${state.ajustes.recordatorioMacroHoras} h antes, " +
                                "comprobado al abrir y al actualizar.",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = state.ajustes.recordatorioMacro,
                        onCheckedChange = {
                            vm.guardarAjustes(
                                state.ajustes.copy(recordatorioMacro = it)
                            )
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Fondo, checkedTrackColor = Verde
                        )
                    )
                }
                if (state.ajustes.recordatorioMacro) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 6, 24, 72).forEach { horas ->
                            ChipFase5(
                                "${horas} h",
                                state.ajustes.recordatorioMacroHoras == horas
                            ) {
                                vm.guardarAjustes(
                                    state.ajustes.copy(
                                        recordatorioMacroHoras = horas
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
        if (mostrar.isEmpty()) {
            item {
                Tarjeta {
                    Text(
                        if (state.cargandoCalendario) {
                            "Consultando calendarios oficiales de la Fed, " +
                                "el BCE y la BEA…"
                        } else {
                            "Sin eventos guardados todavía. Revisa Fuentes: " +
                                "Banxico, BLS e INEGI no ofrecen calendario " +
                                "legible por máquina (verificado 2026-12-17) " +
                                "y no se inventan sus fechas."
                        },
                        color = TextoSuave, fontSize = 13.sp
                    )
                }
            }
        }
        if (mostrar.isNotEmpty()) {
            item { CabeceraTabla22(listOf("EVENTO", "HORA DE MÉXICO", "IMPACTO")) }
        }
        items(mostrar, key = { it.id }) { evento ->
            val relacionados = expedientesDelEvento(evento, state.expedientes)
            Tarjeta(alTocar = {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(evento.enlace))
                )
            }) {
                FilaDensa22(
                    simbolo = evento.organismo.take(2),
                    nombre = evento.tituloTraducido.ifBlank { evento.titulo },
                    subtitulo = evento.detalleTraducido.ifBlank { evento.detalle },
                    valor = fechaMexico(evento.instanteEn),
                    badge = evento.impacto.etiqueta,
                    badgePositivo = evento.impacto != ImpactoMacro.ALTO,
                    color = if (evento.impacto == ImpactoMacro.ALTO) Rojo else Ambar,
                    alTocar = {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(evento.enlace))
                        )
                    }
                )
                if (evento.tituloTraducido.isNotBlank()) {
                    Text(
                        marcaTraduccion(evento.idiomaDetectado),
                        color = Cian, fontSize = 11.sp
                    )
                }
                Text(
                    "Hora de México · ${fechaMexico(evento.instanteEn)} · " +
                        cuentaAtras(evento.instanteEn, ahora),
                    color = Cian, fontSize = 12.sp
                )
                Text(
                    "Fuente: ${evento.fuente} · toca para abrir el " +
                        "calendario oficial",
                    color = TextoSuave, fontSize = 11.sp
                )
                if (relacionados.isNotEmpty()) {
                    Text(
                        "Expedientes relacionados: " +
                            relacionados.joinToString { it.titulo },
                        color = Verde, fontSize = 12.sp,
                        modifier = Modifier.clickable { abrirExpedientes() }
                            .padding(vertical = 6.dp)
                    )
                }
            }
        }
        item {
            val velasBtc = state.quotes["btc"]?.velas ?: emptyList()
            Tarjeta {
                Text(
                    "Contexto BTC/USD", color = Texto,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Velas recientes · Antes de eventos macro",
                    color = TextoSuave, fontSize = 11.sp
                )
                if (velasBtc.isNotEmpty()) {
                    GraficoVelas(velasBtc.takeLast(48))
                } else {
                    Text(
                        "Sin velas de BTC guardadas todavía.",
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
                Text(
                    "● Alcista   ● Bajista · la reacción tras cada evento " +
                        "se mide en los expedientes, sin afirmar causalidad.",
                    color = TextoSuave, fontSize = 11.sp
                )
            }
        }
    }
}
