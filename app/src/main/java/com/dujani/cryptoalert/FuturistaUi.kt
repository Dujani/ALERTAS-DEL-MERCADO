package com.dujani.cryptoalert

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ---------- Diseño futurista compartido (0.4.2) ----------
// Neón cian/verde controlado, cristal con borde luminoso, rejilla
// hexagonal tenue y microanimaciones suaves. Respeta la escala de
// animación del sistema: si es 0, no se anima nada.

@Composable
fun animacionesPermitidas(): Boolean {
    val context = LocalContext.current
    return remember {
        try {
            android.provider.Settings.Global.getFloat(
                context.contentResolver,
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f
            ) > 0f
        } catch (_: Exception) { true }
    }
}

/** Fondo profundo clonado de las referencias (ver VisualClonUi). */
@Composable
fun FondoFuturista(modifier: Modifier = Modifier) {
    FondoProfundoClon(modifier)
}

/** Borde luminoso degradado para tarjetas cristal. */
fun Modifier.bordeNeon(): Modifier = this.border(
    1.2.dp, gradienteBordeNeon(), RoundedCornerShape(18.dp)
)

/** Icono hexagonal de activo con iniciales. */
@Composable
fun IconoHexagono(simbolo: String, color: Color = Cian) {
    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val hex = Path()
            val r = size.minDimension / 2 - 2f
            for (i in 0..5) {
                val ang = PI / 3 * i - PI / 2
                val px = size.width / 2 + (cos(ang) * r).toFloat()
                val py = size.height / 2 + (sin(ang) * r).toFloat()
                if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
            }
            hex.close()
            drawPath(hex, Tarjeta2)
            drawPath(hex, color.copy(alpha = 0.8f), style = Stroke(2f))
        }
        Text(
            simbolo.take(2), color = color,
            fontWeight = FontWeight.Bold, fontSize = 13.sp
        )
    }
}

// ---------- Velas verdes/rojas ----------

/** Mini-velas a la derecha de cada activo, en tiempo real. */
@Composable
fun MiniVelas(velas: List<Vela>, modifier: Modifier = Modifier) {
    if (velas.size < 2) return
    val visibles = velas.takeLast(18)
    Canvas(modifier.size(width = 92.dp, height = 38.dp)) {
        val max = visibles.maxOf { it.maximo }
        val min = visibles.minOf { it.minimo }
        val rango = if (max - min == 0.0) 1.0 else max - min
        fun y(v: Double) =
            size.height - 2f - ((v - min) / rango).toFloat() * (size.height - 4f)
        val paso = size.width / visibles.size
        val anchoCuerpo = maxOf(2.5f, paso * 0.62f)
        visibles.forEachIndexed { i, vela ->
            val color = if (vela.alcista) Verde else Rojo
            val x = paso * i + paso / 2
            drawLine(color, Offset(x, y(vela.maximo)), Offset(x, y(vela.minimo)), 1.6f)
            val arriba = y(maxOf(vela.apertura, vela.cierre))
            val abajo = y(minOf(vela.apertura, vela.cierre))
            drawRect(
                color,
                topLeft = Offset(x - anchoCuerpo / 2, arriba),
                size = Size(anchoCuerpo, maxOf(2f, abajo - arriba))
            )
        }
    }
}

/** Gráfico de velas OHLC del detalle: verdes alcistas, rojas bajistas. */
@Composable
fun GraficoVelas(velas: List<Vela>) {
    if (velas.size < 2) {
        Text("Sin velas suficientes de la fuente todavía.", color = Ambar, fontSize = 13.sp)
        return
    }
    Canvas(Modifier.fillMaxWidth().height(230.dp)) {
        val max = velas.maxOf { it.maximo }
        val min = velas.minOf { it.minimo }
        val rango = if (max - min == 0.0) 1.0 else max - min
        val margen = 12f
        fun y(v: Double) =
            size.height - margen - ((v - min) / rango).toFloat() *
                (size.height - margen * 2)
        for (f in 0..4) {
            val gy = margen + (size.height - margen * 2) * f / 4
            drawLine(Borde.copy(alpha = 0.5f), Offset(0f, gy), Offset(size.width, gy), 1f)
        }
        val paso = size.width / velas.size
        val anchoCuerpo = maxOf(2f, paso * 0.65f)
        velas.forEachIndexed { i, vela ->
            val color = if (vela.alcista) Verde else Rojo
            val x = paso * i + paso / 2
            drawLine(
                color.copy(alpha = 0.9f),
                Offset(x, y(vela.maximo)), Offset(x, y(vela.minimo)), 1.8f
            )
            val arriba = y(maxOf(vela.apertura, vela.cierre))
            val abajo = y(minOf(vela.apertura, vela.cierre))
            drawRect(
                color,
                topLeft = Offset(x - anchoCuerpo / 2, arriba),
                size = Size(anchoCuerpo, maxOf(2.5f, abajo - arriba))
            )
        }
        // Último cierre con brillo.
        val ultima = velas.last()
        val xUlt = paso * (velas.size - 1) + paso / 2
        drawCircle(
            if (ultima.alcista) Verde else Rojo,
            radius = 5f, center = Offset(xUlt, y(ultima.cierre))
        )
    }
}

// ---------- Velocímetro de miedo y codicia ----------

@Composable
fun VelocimetroMiedoCodicia(
    indice: MiedoCodicia?,
    cargando: Boolean,
    errorFuente: Boolean,
    reintentar: () -> Unit
) {
    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "MIEDO Y CODICIA", color = TextoSuave,
                fontSize = 12.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            Chip(
                if (indice != null && !errorFuente) "ACTUALIZADO AHORA"
                else "alternative.me",
                if (indice != null && !errorFuente) Verde else Cian
            )
        }
        if (indice == null) {
            Spacer(Modifier.height(10.dp))
            Text(
                if (cargando) "Consultando el índice real…"
                else "Sin dato de la fuente todavía.",
                color = Ambar, fontSize = 14.sp
            )
            if (!cargando) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = reintentar,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Cian, contentColor = Fondo
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Reintentar", fontWeight = FontWeight.Bold) }
            }
            return@Tarjeta
        }
        val animar = animacionesPermitidas()
        val aguja = remember { Animatable(anguloAguja(50)) }
        LaunchedEffect(indice.valor, animar) {
            if (animar) {
                aguja.animateTo(
                    anguloAguja(indice.valor),
                    tween(durationMillis = 900, easing = LinearEasing)
                )
            } else {
                aguja.snapTo(anguloAguja(indice.valor))
            }
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(width = 310.dp, height = 185.dp)) {
                val centro = Offset(size.width / 2, size.height - 18f)
                val radio = size.width / 2 - 22f
                val grosor = 46f
                val arco = Size(radio * 2, radio * 2)
                val esquina = Offset(centro.x - radio, centro.y - radio)
                // Glow exterior del arco, como la referencia.
                drawArc(
                    Cian.copy(alpha = 0.18f), 180f, 180f, false, esquina, arco,
                    style = Stroke(grosor * 1.9f, cap = StrokeCap.Butt)
                )
                // Zonas: miedo rojo, neutral ámbar, codicia verde.
                drawArc(
                    Rojo, 180f, 72f, false, esquina, arco,
                    style = Stroke(grosor, cap = StrokeCap.Butt)
                )
                drawArc(
                    Color(0xFFF18715), 252f, 36f, false, esquina, arco,
                    style = Stroke(grosor, cap = StrokeCap.Butt)
                )
                drawArc(
                    Ambar, 288f, 18f, false, esquina, arco,
                    style = Stroke(grosor, cap = StrokeCap.Butt)
                )
                drawArc(
                    Color(0xFF29E77E), 306f, 27f, false, esquina, arco,
                    style = Stroke(grosor, cap = StrokeCap.Butt)
                )
                drawArc(
                    Verde, 333f, 27f, false, esquina, arco,
                    style = Stroke(grosor, cap = StrokeCap.Butt)
                )
                // Marcas cada 10 puntos.
                for (v in 0..100 step 10) {
                    val ang = Math.toRadians(anguloAguja(v).toDouble())
                    val r1 = radio + grosor / 2 + 4f
                    val r2 = radio + grosor / 2 + 12f
                    drawLine(
                        TextoSuave,
                        Offset(
                            centro.x + (cos(ang) * r1).toFloat(),
                            centro.y - (sin(ang) * r1).toFloat()
                        ),
                        Offset(
                            centro.x + (cos(ang) * r2).toFloat(),
                            centro.y - (sin(ang) * r2).toFloat()
                        ),
                        2f
                    )
                }
                // Aguja neón.
                val ang = Math.toRadians(aguja.value.toDouble())
                val punta = Offset(
                    centro.x + (cos(ang) * (radio - 8f)).toFloat(),
                    centro.y - (sin(ang) * (radio - 8f)).toFloat()
                )
                drawLine(Cian.copy(alpha = 0.45f), centro, punta, 16f, cap = StrokeCap.Round)
                drawLine(Verde.copy(alpha = 0.35f), centro, punta, 9f, cap = StrokeCap.Round)
                drawLine(Texto, centro, punta, 4f, cap = StrokeCap.Round)
                drawCircle(Tarjeta2, 13f, centro)
                drawCircle(Cian, 13f, centro, style = Stroke(3f))
                drawCircle(Cian, 4f, centro)
            }
            Column(
                Modifier.padding(top = 62.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "${indice.valor}",
                    color = when {
                        indice.valor < 25 -> Rojo
                        indice.valor < 45 -> Color(0xFFF18715)
                        indice.valor <= 55 -> Ambar
                        indice.valor < 75 -> Color(0xFF29E77E)
                        else -> Verde
                    },
                    fontSize = 52.sp, fontWeight = FontWeight.Bold
                )
                Text("de 100 puntos", color = TextoSuave, fontSize = 12.sp)
            }
        }
        Row(Modifier.fillMaxWidth()) {
            Text("0 · MIEDO", color = Rojo, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(
                indice.clasificacion.uppercase(), color = Texto,
                fontSize = 15.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            Text("CODICIA · 100", color = Verde, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        val ahora = System.currentTimeMillis()
        Text(
            "Índice de miedo y codicia cripto de alternative.me · dato de " +
                (if (indice.datoEn > 0) antigüedad(indice.datoEn, ahora) else "hora no dada") +
                (indice.valorAyer?.let {
                    " · ${if (indice.valor >= it) "▲" else "▼"} " +
                        "${kotlin.math.abs(indice.valor - it)} vs ayer ($it)"
                } ?: "") +
                if (miedoCodiciaCaducado(indice.datoEn, ahora)) {
                    " · ⚠ dato caducado, se muestra el último guardado"
                } else if (errorFuente) {
                    " · ⚠ la fuente falló, se muestra el último guardado"
                } else "",
            color = if (errorFuente || miedoCodiciaCaducado(indice.datoEn, ahora)) {
                Ambar
            } else TextoSuave,
            fontSize = 12.sp
        )
    }
}

/** Barrido de radar animado suave; quieto si el sistema reduce movimiento. */
@Composable
fun anguloBarridoRadar(): Float {
    if (!animacionesPermitidas()) return -70f
    val transicion = rememberInfiniteTransition(label = "radar")
    val angulo by transicion.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(durationMillis = 6000, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "barrido"
    )
    return angulo
}

// ---------- Ballenas / grandes movimientos ----------

@Composable
fun PantallaBallenas(
    state: UiState,
    vm: CryptoViewModel,
    volver: () -> Unit,
    abrirActivo: (AssetDef) -> Unit
) {
    val context = LocalContext.current
    var resultado by remember { mutableStateOf<Red.ResultadoBallenas?>(null) }
    var cargando by remember { mutableStateOf(false) }
    var filtroActivo by remember { mutableStateOf<String?>(null) }
    var filtroTipo by remember { mutableStateOf<TipoMovimiento?>(null) }
    var reintento by remember { mutableStateOf(0) }
    val ajustes = state.ajustes

    LaunchedEffect(ajustes.umbralBallenasUsd, reintento) {
        cargando = true
        val precios = state.quotes.mapValues { it.value.precio }
        resultado = vm.cargarBallenas(precios, ajustes.umbralBallenasUsd)
        cargando = false
    }

    val movimientos = (resultado?.movimientos ?: emptyList()).filter { m ->
        (filtroActivo == null || m.assetId == filtroActivo) &&
            (filtroTipo == null || m.tipo == filtroTipo) &&
            superaUmbral(m, ajustes.umbralBallenasUsd, ajustes.umbralMonedasDe(m.assetId))
    }
    val volumenes = ACTIVOS.mapNotNull { def ->
        state.quotes[def.id]?.let { movimientoVolumenInusual(def, it) }
    }

    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "‹ Volver", color = Cian, fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.clickable { volver() }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                )
                Spacer(Modifier.weight(1f))
                if (cargando) ChipRelieve("CONSULTANDO…", Cian)
                else ChipRelieve("● EN VIVO", Verde)
            }
            EncabezadoReferencia(
                etiquetaFase = "FASE 5 · BALLENAS",
                tituloA = "Movimientos",
                tituloB = "grandes",
                subtitulo = "Movimientos grandes detectados en tiempo real. " +
                    "Solo se etiqueta «hacia/desde exchange» si la dirección " +
                    "es conocida con fuente; si no, destino no identificado.",
                chip = "CONCEPTO FIEL · DATOS DE EJEMPLO",
                chipColor = Cian,
                icono = Icons.Filled.Radar
            )
        }
        item {
            val compras = movimientos.filter {
                it.tipo == TipoMovimiento.COMPRA_GRANDE
            }
            val ventas = movimientos.filter {
                it.tipo == TipoMovimiento.VENTA_GRANDE
            }
            val transferencias = movimientos.filter {
                it.tipo == TipoMovimiento.TRANSFERENCIA ||
                    it.tipo == TipoMovimiento.HACIA_EXCHANGE ||
                    it.tipo == TipoMovimiento.DESDE_EXCHANGE
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EstadisticaReferencia(
                    Icons.Filled.TrendingUp, "${compras.size}",
                    "COMPRAS · " + formatoUsdGrande(
                        compras.sumOf { it.valorUsd ?: 0.0 }
                    ), Verde, Modifier.weight(1f)
                )
                EstadisticaReferencia(
                    Icons.Filled.TrendingUp, "${ventas.size}",
                    "VENTAS · " + formatoUsdGrande(
                        ventas.sumOf { it.valorUsd ?: 0.0 }
                    ), Rojo, Modifier.weight(1f)
                )
                EstadisticaReferencia(
                    Icons.Filled.SwapHoriz, "${transferencias.size}",
                    "TRANSFERENCIAS · " + formatoUsdGrande(
                        transferencias.sumOf { it.valorUsd ?: 0.0 }
                    ), Cian, Modifier.weight(1f)
                )
            }
        }
        item {
            Tarjeta {
                Text(
                    "Umbral mínimo: ${formatoUsdGrande(ajustes.umbralBallenasUsd)}",
                    color = Texto, fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(50_000.0, 100_000.0, 250_000.0, 500_000.0, 1_000_000.0)
                        .forEach { umbral ->
                            FilterChip(
                                selected = ajustes.umbralBallenasUsd == umbral,
                                onClick = {
                                    vm.guardarAjustes(
                                        ajustes.copy(umbralBallenasUsd = umbral)
                                    )
                                },
                                label = { Text(formatoUsdGrande(umbral), fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Cian,
                                    selectedLabelColor = Fondo,
                                    labelColor = TextoSuave
                                )
                            )
                        }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Avisarme de movimientos grandes",
                            color = Texto, fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Desactivado por defecto; con enfriamiento de 1 hora. " +
                                "Se comprueba al abrir Ballenas y al actualizar.",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = ajustes.alertaBallenas,
                        onCheckedChange = {
                            vm.guardarAjustes(ajustes.copy(alertaBallenas = it))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Fondo, checkedTrackColor = Verde
                        )
                    )
                }
            }
        }
        resultado?.desequilibrios?.takeIf { it.isNotEmpty() }?.let { libros ->
            item {
                Tarjeta {
                    Text(
                        "Desequilibrio del libro de Kraken (100 niveles)",
                        color = Texto, fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    libros.entries.sortedBy { it.key }.forEach { (id, d) ->
                        val def = ACTIVOS.firstOrNull { it.id == id }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                def?.simbolo ?: id.uppercase(), color = Texto,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.width(64.dp)
                            )
                            val fraccion = (d.comprasUsd /
                                (d.comprasUsd + d.ventasUsd)).toFloat()
                            Box(
                                Modifier.weight(1f).height(12.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Rojo.copy(alpha = 0.55f))
                            ) {
                                Box(
                                    Modifier.fillMaxWidth(fraccion).height(12.dp)
                                        .background(Verde.copy(alpha = 0.8f))
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                String.format("%.2f×", d.ratio),
                                color = if (d.ratio >= 1) Verde else Rojo,
                                fontWeight = FontWeight.Bold, fontSize = 13.sp
                            )
                        }
                        Text(
                            "Compras ${formatoUsdGrande(d.comprasUsd)} · " +
                                "Ventas ${formatoUsdGrande(d.ventasUsd)}",
                            color = TextoSuave, fontSize = 11.sp
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    Text(
                        "Foto del libro en este momento; puede cambiar en segundos.",
                        color = TextoSuave, fontSize = 11.sp
                    )
                }
            }
        }
        item {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filtroActivo == null,
                    onClick = { filtroActivo = null },
                    label = { Text("Todo activo", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Cian, selectedLabelColor = Fondo,
                        labelColor = TextoSuave
                    )
                )
                ACTIVOS.filter { it.categoria == Categoria.CRIPTO }.forEach { def ->
                    FilterChip(
                        selected = filtroActivo == def.id,
                        onClick = { filtroActivo = def.id },
                        label = { Text(def.simbolo, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Cian, selectedLabelColor = Fondo,
                            labelColor = TextoSuave
                        )
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filtroTipo == null,
                    onClick = { filtroTipo = null },
                    label = { Text("Todo tipo", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Verde, selectedLabelColor = Fondo,
                        labelColor = TextoSuave
                    )
                )
                listOf(
                    TipoMovimiento.COMPRA_GRANDE, TipoMovimiento.VENTA_GRANDE,
                    TipoMovimiento.TRANSFERENCIA, TipoMovimiento.HACIA_EXCHANGE,
                    TipoMovimiento.DESDE_EXCHANGE
                ).forEach { tipo ->
                    val etiquetaLammina = when (tipo) {
                        TipoMovimiento.COMPRA_GRANDE -> "↗ Compras masivas"
                        TipoMovimiento.VENTA_GRANDE -> "↘ Ventas masivas"
                        TipoMovimiento.TRANSFERENCIA -> "⇄ Transferencias"
                        TipoMovimiento.HACIA_EXCHANGE -> "Hacia exchange"
                        else -> "Desde exchange"
                    }
                    FilterChip(
                        selected = filtroTipo == tipo,
                        onClick = { filtroTipo = tipo },
                        label = { Text(etiquetaLammina, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Verde, selectedLabelColor = Fondo,
                            labelColor = TextoSuave
                        )
                    )
                }
            }
        }
        if (cargando && resultado == null) {
            item {
                Tarjeta {
                    Text(
                        "Consultando mempool.space, Blockscout, Horizon, Hedera, " +
                            "XRPL y Kraken…",
                        color = Cian
                    )
                }
            }
        }
        if (!cargando && movimientos.isEmpty()) {
            item {
                Tarjeta {
                    Text(
                        "Sin movimientos por encima del umbral en este momento, " +
                            "o alguna fuente no respondió (míralo en Fuentes). " +
                            "Baja el umbral o reintenta.",
                        color = Ambar
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { reintento++ },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Cian, contentColor = Fondo
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Reintentar", fontWeight = FontWeight.Bold) }
                }
            }
        }
        items(movimientos, key = { it.id }) { m ->
            val color = when (m.tipo) {
                TipoMovimiento.COMPRA_GRANDE, TipoMovimiento.DESDE_EXCHANGE -> Verde
                TipoMovimiento.VENTA_GRANDE, TipoMovimiento.HACIA_EXCHANGE -> Rojo
                else -> Cian
            }
            Tarjeta(alTocar = {
                ACTIVOS.firstOrNull { it.id == m.assetId }?.let(abrirActivo)
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoActivoCircular(m.simbolo, 50)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            when (m.tipo) {
                                TipoMovimiento.COMPRA_GRANDE -> "COMPRA MASIVA"
                                TipoMovimiento.VENTA_GRANDE -> "VENTA MASIVA"
                                TipoMovimiento.TRANSFERENCIA ->
                                    "TRANSFERENCIA GRANDE"
                                TipoMovimiento.HACIA_EXCHANGE -> "HACIA EXCHANGE"
                                TipoMovimiento.DESDE_EXCHANGE ->
                                    "DESDE EXCHANGE"
                                else -> m.tipo.etiqueta.uppercase()
                            },
                            color = color, fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            "${m.simbolo} · ${formatoPrecio(m.cantidad, 4)} ${m.simbolo}",
                            color = Texto, fontSize = 13.sp
                        )
                        Text(
                            "${formatoPrecio(m.cantidad, 4)} ${m.simbolo} · " +
                                formatoUsdGrande(m.valorUsd) +
                                (m.precioUsd?.let {
                                    " a ${formatoPrecio(it, 2)} USD"
                                } ?: ""),
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                    Chip(
                        if (m.horaEn > 0) {
                            antigüedad(m.horaEn, System.currentTimeMillis())
                        } else "sin hora",
                        TextoSuave
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(m.detalle, color = TextoSuave, fontSize = 12.sp)
                if (m.origen != null || m.destino != null) {
                    Text(
                        "Origen ${m.origen ?: "no identificado"} → " +
                            "destino ${m.destino ?: "no identificado"}",
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
                Text(
                    "Interpretación: ${m.interpretacion}",
                    color = Texto, fontSize = 12.sp
                )
                Text(m.invalidacion, color = TextoSuave, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Fuente: ${m.fuente}", color = TextoSuave, fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "Ver en explorador ›", color = Verde, fontSize = 13.sp,
                        modifier = Modifier.clickable {
                            try {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(m.enlace))
                                )
                            } catch (_: Exception) { }
                        }.padding(horizontal = 8.dp, vertical = 8.dp)
                    )
                }
            }
        }
        item {
            val compras = movimientos
                .filter { it.tipo == TipoMovimiento.COMPRA_GRANDE }
                .sumOf { it.valorUsd ?: 0.0 }
            val ventas = movimientos
                .filter { it.tipo == TipoMovimiento.VENTA_GRANDE }
                .sumOf { it.valorUsd ?: 0.0 }
            Tarjeta {
                Text(
                    "INTERPRETACIÓN", color = Texto,
                    fontWeight = FontWeight.Bold, fontSize = 14.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Flujo neto compras−ventas grandes (Kraken, ventana " +
                        "consultada): " +
                        (if (compras - ventas >= 0) "+" else "−") +
                        formatoUsdGrande(kotlin.math.abs(compras - ventas)),
                    color = if (compras >= ventas) Verde else Rojo,
                    fontWeight = FontWeight.Bold, fontSize = 14.sp
                )
                Text(
                    when {
                        compras > ventas * 1.2 ->
                            "Predomina la compra grande en esta ventana. " +
                                "Posible presión compradora, sin señal concluyente."
                        ventas > compras * 1.2 ->
                            "Predomina la venta grande en esta ventana. " +
                                "Posible presión vendedora, sin señal concluyente."
                        else ->
                            "Compras y ventas grandes equilibradas en esta " +
                                "ventana: sin señal concluyente."
                    },
                    color = TextoSuave, fontSize = 12.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "⚠ No es recomendación de inversión.",
                    color = Ambar, fontSize = 12.sp
                )
            }
        }
        item {
            Text(
                "ACCIONES Y ACTIVOS TRADICIONALES",
                color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Volumen inusual desde Yahoo Finance y operaciones de insiders " +
                    "declaradas en la SEC (Form 4, con su retraso). No hay flujo " +
                    "institucional en tiempo real gratuito verificado: no se inventa.",
                color = TextoSuave, fontSize = 12.sp
            )
        }
        if (volumenes.isEmpty()) {
            item {
                Tarjeta {
                    Text(
                        "Sin volumen inusual (2× su media) en tus activos tradicionales ahora.",
                        color = TextoSuave, fontSize = 13.sp
                    )
                }
            }
        }
        items(volumenes, key = { it.id }) { m ->
            Tarjeta(alTocar = {
                ACTIVOS.firstOrNull { it.id == m.assetId }?.let(abrirActivo)
            }) {
                Text(
                    "${m.simbolo} · Volumen inusual " +
                        String.format("%.1f×", m.cantidad),
                    color = Ambar, fontWeight = FontWeight.Bold
                )
                Text(m.detalle, color = TextoSuave, fontSize = 12.sp)
                Text(m.interpretacion, color = Texto, fontSize = 12.sp)
            }
        }
        val filings = resultado?.filings ?: emptyList()
        if (filings.isNotEmpty()) {
            item {
                Text(
                    "INSIDERS · SEC FORM 4 (CON RETRASO)",
                    color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
            }
            items(filings.take(15), key = { it.enlace }) { f ->
                Tarjeta(alTocar = {
                    try {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(f.enlace))
                        )
                    } catch (_: Exception) { }
                }) {
                    Text(f.titulo, color = Texto, fontSize = 13.sp)
                    Text(
                        "Presentado " +
                            if (f.presentadoEn > 0) {
                                antigüedad(f.presentadoEn, System.currentTimeMillis())
                            } else "sin fecha" +
                            " · SEC EDGAR · abre el original para el importe",
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
            }
        }
        resultado?.estados?.filter { !it.ok }?.takeIf { it.isNotEmpty() }?.let { fallos ->
            item {
                Tarjeta {
                    Text(
                        "Fuentes que no respondieron: " +
                            fallos.joinToString { it.nombre } +
                            ". Se muestra lo demás; reintenta en un momento.",
                        color = Ambar, fontSize = 12.sp
                    )
                }
            }
        }
    }
}

// ---------- Mercado completo sin preferencia ----------

@Composable
fun PantallaMercadoCompleto(
    state: UiState,
    vm: CryptoViewModel,
    volver: () -> Unit,
    abrirActivo: (AssetDef) -> Unit
) {
    var pestana by remember { mutableStateOf("Criptomonedas") }
    var orden by remember { mutableStateOf(OrdenMercado.CAPITALIZACION) }
    var listaTradicional by remember { mutableStateOf("most_actives") }
    var busqueda by remember { mutableStateOf("") }
    var items by remember { mutableStateOf<List<ItemCatalogo>>(emptyList()) }
    var resultadosBusqueda by remember { mutableStateOf<List<ItemCatalogo>>(emptyList()) }
    var pagina by remember { mutableStateOf(1) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val alcance = rememberCoroutineScope()
    val seguidosIds = state.ajustes.seguidosExtraDefs().map { it.id }.toSet()

    fun cargarPrimera() {
        alcance.launch {
            cargando = true
            error = null
            pagina = 1
            val (nuevos, estado) = when (pestana) {
                "Criptomonedas" -> vm.mercadoCripto(1)
                "Acciones" -> vm.mercadoTradicional(listaTradicional)
                else -> {
                    // Materias primas y divisas: símbolos reales de Yahoo,
                    // precios medidos al momento, sin preferencia.
                    val simbolos = if (pestana == "Materias primas") {
                        listOf(
                            "GC=F" to "Oro (futuro)", "SI=F" to "Plata (futuro)",
                            "CL=F" to "Petróleo WTI (futuro)",
                            "BZ=F" to "Petróleo Brent (futuro)",
                            "NG=F" to "Gas natural (futuro)",
                            "HG=F" to "Cobre (futuro)",
                            "ZC=F" to "Maíz (futuro)", "ZW=F" to "Trigo (futuro)",
                            "KC=F" to "Café (futuro)", "PL=F" to "Platino (futuro)"
                        )
                    } else {
                        listOf(
                            "EURUSD=X" to "Euro / Dólar",
                            "GBPUSD=X" to "Libra / Dólar",
                            "USDJPY=X" to "Dólar / Yen",
                            "MXN=X" to "Dólar / Peso mexicano",
                            "USDCAD=X" to "Dólar / Dólar canadiense",
                            "AUDUSD=X" to "Dólar australiano / Dólar",
                            "USDCHF=X" to "Dólar / Franco suizo",
                            "USDCNY=X" to "Dólar / Yuan",
                            "DX-Y.NYB" to "Índice dólar (DXY)"
                        )
                    }
                    val defs = simbolos.map { (simbolo, nombre) ->
                        AssetDef(
                            "yf:$simbolo", simbolo.substringBefore("="),
                            nombre,
                            if (pestana == "Materias primas") {
                                Categoria.ENERGIA
                            } else Categoria.DIVISAS,
                            "Yahoo Finance", simbolo, 4
                        )
                    }
                    val precios = vm.preciosRapidos(defs)
                    defs.map { def ->
                        val q = precios[def.id]
                        ItemCatalogo(
                            id = def.id, simbolo = def.simbolo,
                            nombre = def.nombre, precio = q?.precio,
                            variacion24h = q?.variacion24h,
                            volumen24h = null, capitalizacion = null,
                            puesto = null, fuente = "Yahoo Finance",
                            claveFuente = def.claveFuente,
                            categoria = def.categoria,
                            serie = q?.serie ?: emptyList()
                        )
                    } to ProviderStatus(
                        "Yahoo Finance", precios.isNotEmpty(), 0,
                        pestana, System.currentTimeMillis(),
                        "${precios.size}/${defs.size} activos"
                    )
                }
            }
            items = nuevos
            if (!estado.ok) {
                error = "La fuente no respondió (${estado.detalle}). Reintenta."
            }
            cargando = false
        }
    }

    LaunchedEffect(pestana, listaTradicional) { cargarPrimera() }

    val visibles = if (busqueda.isNotBlank()) resultadosBusqueda
    else ordenarCatalogo(items, orden)

    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "‹ Volver", color = Cian, fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.clickable { volver() }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                )
                Spacer(Modifier.weight(1f))
                if (cargando) Chip("CARGANDO…", Cian)
            }
            Text(
                "MERCADOS", color = Texto,
                fontWeight = FontWeight.Bold, fontSize = 24.sp
            )
            Text(
                "TODO EL MERCADO", color = Cian,
                fontWeight = FontWeight.Bold, fontSize = 13.sp
            )
            Text(
                "Todo el mercado sin excepción y sin preferencia: busca cualquier " +
                    "criptomoneda o activo tradicional, síguelo y crea alertas igual " +
                    "que con los demás. Son miles de activos: se cargan por lotes y " +
                    "bajo demanda, no todos tick a tick en tiempo real gratis. Lo que " +
                    "sigues se actualiza con prioridad de sondeo.",
                color = TextoSuave, fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "Criptomonedas", "Acciones", "Materias primas", "Divisas"
                ).forEach { t ->
                    FilterChip(
                        selected = pestana == t,
                        onClick = { pestana = t; busqueda = ""; resultadosBusqueda = emptyList() },
                        label = { Text(t) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Cian, selectedLabelColor = Fondo,
                            labelColor = TextoSuave
                        )
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = busqueda, onValueChange = { busqueda = it },
                    label = {
                        Text(
                            "Buscar activo…"
                        )
                    },
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        alcance.launch {
                            cargando = true
                            resultadosBusqueda = if (pestana == "Criptomonedas") {
                                vm.buscarCripto(busqueda.trim())
                            } else {
                                vm.buscarTradicional(busqueda.trim())
                            }
                            cargando = false
                        }
                    },
                    enabled = busqueda.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Cian, contentColor = Fondo
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Buscar", fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(8.dp))
            if (pestana == "Acciones" && busqueda.isBlank()) {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "most_actives" to "Más activas",
                        "day_gainers" to "↗ Subidas",
                        "day_losers" to "↘ Bajadas",
                        "most_shorted_stocks" to "Más en corto"
                    ).forEach { (id, etiqueta) ->
                        FilterChip(
                            selected = listaTradicional == id,
                            onClick = { listaTradicional = id },
                            label = { Text(etiqueta, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Verde,
                                selectedLabelColor = Fondo,
                                labelColor = TextoSuave
                            )
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OrdenMercado.entries.forEach { o ->
                    FilterChip(
                        selected = orden == o,
                        onClick = { orden = o },
                        label = {
                            Text(
                                when (o) {
                                    OrdenMercado.SUBIDAS -> "↗ Subidas"
                                    OrdenMercado.BAJADAS -> "↘ Bajadas"
                                    OrdenMercado.VOLUMEN -> "▥ Volumen"
                                    OrdenMercado.CAPITALIZACION ->
                                        "Capitalización"
                                },
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Cian, selectedLabelColor = Fondo,
                            labelColor = TextoSuave
                        )
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                when {
                    error != null -> error!!
                    busqueda.isNotBlank() ->
                        "${visibles.size} resultados para «$busqueda» en " +
                            if (pestana == "Criptomonedas") {
                                "CoinGecko"
                            } else "Yahoo Finance"
                    pestana == "Criptomonedas" ->
                        "${items.size} criptomonedas cargadas (página $pagina de " +
                            "CoinGecko, por capitalización) · orden: ${orden.etiqueta}"
                    else ->
                        "${items.size} activos de Yahoo Finance · orden: ${orden.etiqueta}"
                },
                color = if (error != null) Ambar else TextoSuave, fontSize = 12.sp
            )
        }
        if (!cargando && visibles.isEmpty()) {
            item {
                Tarjeta {
                    Text(
                        if (busqueda.isNotBlank()) {
                            "Sin resultados para «$busqueda»."
                        } else {
                            "Sin datos todavía. Reintenta en un momento."
                        },
                        color = Ambar
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { cargarPrimera() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Cian, contentColor = Fondo
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Reintentar", fontWeight = FontWeight.Bold) }
                }
            }
        }
        if (visibles.isNotEmpty()) {
            item {
                Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp)) {
                    Text(
                        "ACTIVO", color = TextoSuave, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)
                    )
                    Text(
                        "PRECIO", color = TextoSuave, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(52.dp))
                    Text(
                        "24H", color = TextoSuave, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(64.dp))
                    Text(
                        "GRÁFICO", color = TextoSuave, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(44.dp))
                }
            }
        }
        items(visibles, key = { it.id }) { item ->
            val def = item.aDef()
            val seguido = item.id in seguidosIds ||
                ACTIVOS.any { it.id == item.id }
            Tarjeta(alTocar = { abrirActivo(def) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoHexagono(item.simbolo)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${item.simbolo} · ${item.nombre}" +
                                (item.puesto?.let { "  #$it" } ?: ""),
                            color = Texto, fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp, maxLines = 1
                        )
                        Text(
                            when {
                                item.precio != null ->
                                    "${formatoPrecio(item.precio, def.decimales)} USD" +
                                        (item.capitalizacion?.let {
                                            " · cap. ${formatoUsdGrande(it)}"
                                        } ?: "") +
                                        (item.volumen24h?.let {
                                            " · vol. ${formatoUsdGrande(it)}"
                                        } ?: "")
                                else -> "Toca para ver precio y velas · ${item.fuente}"
                            },
                            color = TextoSuave, fontSize = 12.sp, maxLines = 1
                        )
                    }
                    if (item.serie.size >= 2) {
                        Sparkline(item.serie, (item.variacion24h ?: 0.0) >= 0)
                        Spacer(Modifier.width(6.dp))
                    }
                    item.variacion24h?.let { v ->
                        Text(
                            formatoVariacion(v),
                            color = if (v >= 0) Verde else Rojo,
                            fontWeight = FontWeight.Bold, fontSize = 13.sp
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        if (seguido) "★" else "☆",
                        color = if (seguido) Ambar else TextoSuave,
                        fontSize = 22.sp,
                        modifier = Modifier.clickable {
                            vm.alternarSeguido(def)
                        }.padding(horizontal = 10.dp, vertical = 10.dp)
                    )
                }
            }
        }
        if (pestana == "Criptomonedas" && busqueda.isBlank() &&
            items.isNotEmpty()
        ) {
            item {
                Button(
                    onClick = {
                        alcance.launch {
                            cargando = true
                            val siguiente = pagina + 1
                            val (nuevos, estado) = vm.mercadoCripto(siguiente)
                            if (estado.ok && nuevos.isNotEmpty()) {
                                items = fusionarPagina(items, nuevos)
                                pagina = siguiente
                            } else {
                                error = "No se pudo cargar la página $siguiente."
                            }
                            cargando = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Tarjeta2, contentColor = Cian
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        "Cargar siguientes 100 criptomonedas",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
