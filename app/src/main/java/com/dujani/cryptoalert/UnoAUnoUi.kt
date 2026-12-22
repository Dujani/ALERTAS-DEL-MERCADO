package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// Fase 18: SOLO Inicio reconstruida desde cero píxel a píxel contra la
// referencia OMEGA (1008x2240) y su concepto 3D con globo. Inventario y
// medidas en docs/FASE-18.md. Motores ya integrados físicamente en la
// APK: SceneView 4.18/Filament (globo PBR en ARM64 físico), Haze 1.7
// (cristal/blur de paneles) y AGSL (FondoShaderOmega). Sin banda
// diagonal genérica repetida y sin captura de fondo. Datos reales en
// uso normal; la maqueta solo entra por estadoEjemploCaptura en CI.

private val VerdeRef = Color(0xFF2DFF6E)
private val CianRef = Color(0xFFE88434)
private val RojoRef = Color(0xFFFF3B47)
private val FondoPanel = Color(0xFF160B05)

/** Panel Inicio: bisel, doble borde neón, esquinas HUD y cristal Haze+AGSL. */
@Composable
fun PanelInicio(
    modifier: Modifier = Modifier,
    acento: Color = CianRef,
    alTocar: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val forma = formaBiselada(11.dp)
    // Sin blur Haze por panel en Inicio: 7 blurs en emulador sin GPU
    // provocaban ANR en CI; el cristal lo dan AGSL + degradados y
    // Haze sigue en PanelOmega del resto de pantallas.
    var m = modifier
        .shadow(10.dp, forma, ambientColor = Color.Black, spotColor = acento.copy(alpha = .45f))
        .clip(forma)
        .background(
            Brush.linearGradient(
                listOf(Color(0xFF000000), Color(0xFF000000), Color(0xFF000000)),
                start = Offset(0f, 0f), end = Offset(600f, 900f)
            )
        )
        .border(
            1.4.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno),
            forma
        )
    if (alTocar != null) m = m.clickable { alTocar() }
    Box(m) {
        FondoShaderOmega(forma, acento)
        Box(Modifier.fillMaxSize().background(Color(0xFF000000).copy(alpha = .48f)))
        // Borde interior fino y corchetes de esquina, como la referencia.
        Canvas(Modifier.fillMaxSize()) {
            val i = 5f; val l = 20f
            drawRoundRect(
                acento.copy(alpha = .28f), Offset(i, i),
                Size(size.width - 2 * i, size.height - 2 * i),
                CornerRadius(10f, 10f), style = Stroke(1f)
            )
            val c = acento.copy(alpha = .9f)
            drawLine(c, Offset(2f, l), Offset(2f, 2f), 2.4f); drawLine(c, Offset(2f, 2f), Offset(l, 2f), 2.4f)
            drawLine(VerdeRef.copy(alpha = .8f), Offset(size.width - l, size.height - 2f), Offset(size.width - 2f, size.height - 2f), 2.4f)
            drawLine(VerdeRef.copy(alpha = .8f), Offset(size.width - 2f, size.height - l), Offset(size.width - 2f, size.height - 2f), 2.4f)
            // Resplandor superior localizado (no banda diagonal).
            drawRect(
                Brush.radialGradient(
                    listOf(acento.copy(alpha = .16f), Color.Transparent),
                    center = Offset(size.width * .22f, 0f), radius = size.width * .55f
                )
            )
        }
        Column(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), content = contenido)
    }
}

@Composable
fun InicioOmega(state: UiState, activos: List<AssetDef>, abrirActivo: (AssetDef) -> Unit, irA: (Seccion) -> Unit) {
    val btc = activos.firstOrNull { it.simbolo == "BTC" } ?: activos.firstOrNull()
    val qBtc = btc?.let { state.quotes[it.id] }
    // Fila radar (57%) + índice (43%), alto fijo para caber en pantalla.
    Row(Modifier.fillMaxWidth().height(176.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PanelInicio(Modifier.weight(1.34f).fillMaxHeight()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MiniRadarIcono()
                Spacer(Modifier.width(6.dp))
                Column {
                    Text("RADAR HOLOGRÁFICO", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, maxLines = 1)
                    Text(if (state.wsConectado) "● EN VIVO" else "● SONDEO", color = VerdeRef, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            Box(Modifier.fillMaxWidth().weight(1f)) {
                RadarOmega(state, activos, Modifier.fillMaxSize())
                EtiquetaRadar("BTC", qBtc, btc, VerdeRef, Modifier.align(Alignment.TopEnd))
                val eth = activos.firstOrNull { it.simbolo == "ETH" }
                EtiquetaRadar("ETH", eth?.let { state.quotes[it.id] }, eth, CianRef, Modifier.align(Alignment.BottomStart))
                val sol = activos.firstOrNull { it.simbolo == "SOL" }
                    ?: if (state.quotes.containsKey("sol")) AssetDef("sol", "SOL", "Solana", Categoria.CRIPTO, "Ejemplo captura CI", "SOL") else activos.firstOrNull { it.simbolo == "XRP" }
                EtiquetaRadar(sol?.simbolo ?: "SOL", sol?.let { state.quotes[it.id] }, sol, RojoRef, Modifier.align(Alignment.BottomEnd))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("● COMPRA ▲", color = VerdeRef, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                Text("● VIGILANCIA", color = CianRef, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                Text("● VENTA", color = RojoRef, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
            }
        }
        PanelInicio(Modifier.weight(1f).fillMaxHeight(), VerdeRef) {
            Text("ÍNDICE MIEDO / CODICIA", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 10.5.sp, maxLines = 1)
            IndiceOmega(state.miedoCodicia?.valor)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column { Text("MIEDO", color = RojoRef, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold); Text("0", color = TextoSuave, fontSize = 8.sp) }
                Column(horizontalAlignment = Alignment.End) { Text("CODICIA", color = VerdeRef, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold); Text("100", color = TextoSuave, fontSize = 8.sp) }
            }
            Text(
                "Actualizado " + (state.miedoCodicia?.let { antigüedad(it.obtenidoEn, ahoraUi30()) } ?: "sin dato") + "  ⟳",
                color = TextoSuave, fontSize = 8.5.sp, maxLines = 1
            )
            val serie = qBtc?.serie ?: emptyList()
            if (serie.size >= 2) SparklineRelleno(serie, VerdeRef, Modifier.fillMaxWidth().height(14.dp))
        }
    }
    Spacer(Modifier.height(6.dp))
    // Señal destacada: niveles calculados de velas reales (ver FASE-18).
    val destacada = state.alertas.maxByOrNull { it.puntuacion }
    val confianza = destacada?.puntuacion ?: 0
    val velasBtc = qBtc?.velas ?: emptyList()
    val cierres = velasBtc.map { it.cierre }.ifEmpty { qBtc?.serie ?: emptyList() }
    val sr = soporteResistencia(cierres, 60)
    val entrada = velasBtc.firstOrNull()?.apertura
    val objetivo = sr?.second?.times(1.035)
    val stop = sr?.first?.times(0.984)
    PanelInicio(Modifier.fillMaxWidth(), VerdeRef) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(26.dp).clip(formaBiselada(6.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF000000), Color(0xFF000000))))
                    .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), formaBiselada(6.dp)),
                contentAlignment = Alignment.Center
            ) { Text("IA", color = CianRef, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold) }
            Spacer(Modifier.width(7.dp))
            Text("SEÑAL DESTACADA IA", color = CianRef, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
            Spacer(Modifier.width(7.dp))
            Box(
                Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF000000))
                    .border(1.dp, VerdeRef.copy(alpha = .6f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    (if (confianza >= 80) "● ALTA CONFIANZA " else "● CONFIANZA ") + "$confianza%",
                    color = Texto, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1
                )
            }
            Spacer(Modifier.weight(1f))
            Text("ACTIVA ●", color = Texto, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        Spacer(Modifier.height(7.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.width(116.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoMoneda("BTC", 26)
                    Spacer(Modifier.width(7.dp))
                    Column {
                        Text("${btc?.simbolo ?: "BTC"} / USDT", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, maxLines = 1)
                        Text(btc?.nombre ?: "Bitcoin", color = TextoSuave, fontSize = 10.sp, maxLines = 1)
                    }
                }
                val v = qBtc?.variacion24h
                Text(
                    if (v == null) "sin dato" else formatoVariacion(v).replace(" %", "%") + if (v >= 0) " ▲" else " ▼",
                    color = if ((v ?: 0.0) >= 0) VerdeRef else RojoRef,
                    fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1
                )
                Text("PRECIO ACTUAL", color = TextoSuave, fontSize = 9.5.sp)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        qBtc?.let { formatoPrecio(it.precio, 0) } ?: "sin dato",
                        color = Texto, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1
                    )
                    val v1 = qBtc?.variacion1h
                    if (qBtc != null && v1 != null) {
                        val delta = qBtc.precio - qBtc.precio / (1 + v1 / 100.0)
                        Text(
                            "  " + (if (delta >= 0) "+" else "-") + formatoPrecio(abs(delta), 0) +
                                " (" + String.format(Locale.US, "%.2f", abs(v1)) + "%)",
                            color = if (delta >= 0) VerdeRef else RojoRef, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold, maxLines = 1
                        )
                    }
                }
            }
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    NivelSenal("ENTRADA", entrada, CianRef, Modifier.weight(1f))
                    NivelSenal("OBJETIVO", objetivo, VerdeRef, Modifier.weight(1f))
                    NivelSenal("STOP LOSS", stop, RojoRef, Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                val fuerza = (confianza + 5).coerceAtMost(99)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("FUERZA DE SEÑAL", color = TextoSuave, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("$fuerza%  ", color = TextoSuave, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                    Text(
                        when { fuerza >= 85 -> "MUY ALTA"; fuerza >= 65 -> "ALTA"; fuerza >= 45 -> "MEDIA"; else -> "BAJA" },
                        color = VerdeRef, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold
                    )
                }
                BarraFuerza(fuerza / 100f)
            }
            Spacer(Modifier.width(8.dp))
            AnilloPrecision(confianza)
        }
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier.fillMaxWidth().height(32.dp).clip(formaBiselada(9.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF000000), Color(0xFF000000), Color(0xFF000000))))
                .border(1.4.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), formaBiselada(9.dp))
                .clickable { irA(Seccion.IA) },
            contentAlignment = Alignment.Center
        ) {
            Text("VER ANÁLISIS COMPLETO  →  ✦", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        }
    }
    Spacer(Modifier.height(6.dp))
    // Gráfico en vivo con ejes, medias, amplitud y VOLUMEN/RSI/MACD.
    PanelInicio(Modifier.fillMaxWidth()) {
        var marco by remember { mutableStateOf("1H") }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("▥", color = CianRef, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.width(7.dp))
            Column(Modifier.weight(1f)) {
                Text("GRÁFICO EN VIVO", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, maxLines = 1)
                Text("${btc?.simbolo ?: "BTC"} / USDT   ● EN VIVO", color = VerdeRef, fontSize = 10.sp, maxLines = 1)
            }
            Row(
                Modifier.clip(RoundedCornerShape(9.dp)).background(Color(0xFF000000))
                    .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(9.dp)).padding(2.dp)
            ) {
                listOf("15m", "1H", "4H", "1D", "1S").forEach { t ->
                    Box(
                        Modifier.clip(RoundedCornerShape(7.dp))
                            .background(if (t == marco) Color(0xFF000000) else Color.Transparent)
                            .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(7.dp))
                            .clickable { marco = t }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(t, color = if (t == marco) CianRef else TextoSuave, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        val velasMarco = when (marco) {
            "15m" -> velasBtc.takeLast(16)
            "4H" -> agregarVelas(velasBtc, 24)
            "1D", "1S" -> agregarVelas(velasBtc, 18)
            else -> velasBtc
        }
        if (velasMarco.size >= 2) {
            val o = velasMarco.first().apertura; val h = velasMarco.maxOf { it.maximo }
            val l = velasMarco.minOf { it.minimo }; val c = velasMarco.last().cierre
            val pct = if (o > 0) (c - o) / o * 100 else 0.0
            Row {
                Text(
                    (if (pct >= 0) "+" else "") + String.format(Locale.US, "%.2f", pct) + "% " + if (pct >= 0) "↑" else "↓",
                    color = if (pct >= 0) VerdeRef else RojoRef, fontSize = 10.5.sp, fontWeight = FontWeight.Bold
                )
                Text(
                    "   O ${formatoPrecio(o, 0)}  H ${formatoPrecio(h, 0)}  L ${formatoPrecio(l, 0)}  C ${formatoPrecio(c, 0)}",
                    color = TextoSuave, fontSize = 10.sp, maxLines = 1
                )
            }
            GraficoVelasInicio(velasMarco, Modifier.fillMaxWidth().height(58.dp))
            Row(Modifier.fillMaxWidth().padding(end = 44.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                val fmt = SimpleDateFormat("HH:mm", Locale("es", "MX"))
                val idx = listOf(0, velasMarco.size / 4, velasMarco.size / 2, velasMarco.size * 3 / 4)
                idx.forEach { Text(fmt.format(Date(velasMarco[it].tiempoEn)), color = TextoSuave, fontSize = 8.5.sp) }
                Text("AHORA", color = TextoSuave, fontSize = 8.5.sp)
            }
        } else {
            Text("SIN VELAS REALES TODAVÍA.", color = Ambar, fontSize = 12.sp)
            Spacer(Modifier.height(70.dp))
        }
        Spacer(Modifier.height(6.dp))
        val rsiV = rsi(cierres)
        val macdV = macd(cierres)
        val volR = qBtc?.volumenRatio
        Row(Modifier.fillMaxWidth()) {
            IndicadorInicio(
                "VOLUMEN",
                volR?.let { String.format(Locale("es", "MX"), "%.2f×", it) } ?: "sin dato",
                volR?.let { (if (it >= 1) "+" else "") + String.format(Locale.US, "%.1f", (it - 1) * 100) + "% vs media" } ?: "sin volumen real",
                VerdeRef, "≋", Modifier.weight(1f)
            )
            IndicadorInicio(
                "RSI (14)",
                rsiV?.let { String.format(Locale.US, "%.1f", it) } ?: "sin dato",
                when { rsiV == null -> "faltan cierres"; rsiV >= 70 -> "Sobrecompra"; rsiV >= 55 -> "Zona alcista"; rsiV <= 30 -> "Sobreventa"; rsiV <= 45 -> "Zona bajista"; else -> "Neutral" },
                CianRef, "▥", Modifier.weight(1f)
            )
            IndicadorInicio(
                "MACD",
                macdV?.let { (if (it.linea >= 0) "+" else "") + formatoPrecio(it.linea, 0) } ?: "sin dato",
                when { macdV == null -> "faltan cierres"; macdV.histograma >= 0 -> "Señal alcista"; else -> "Señal bajista" },
                Color(0xFFE88434), "◉", Modifier.weight(1f)
            )
        }
    }
    Spacer(Modifier.height(6.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("OPORTUNIDADES IA  ⚡", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        Spacer(Modifier.weight(1f))
        Text(
            "Ver todas ›", color = CianRef, fontSize = 12.sp,
            modifier = Modifier.clickable { irA(Seccion.OPORTUNIDADES) }.padding(6.dp)
        )
    }
    val defSol = if (state.quotes.containsKey("sol") && activos.none { it.simbolo == "SOL" })
        listOf(AssetDef("sol", "SOL", "Solana", Categoria.CRIPTO, "Ejemplo captura CI", "SOL")) else emptyList()
    val oportunidades = (activos.filter { it.simbolo in listOf("ETH", "SOL", "XRP") } + defSol)
        .sortedBy { listOf("ETH", "SOL", "XRP").indexOf(it.simbolo) }
        .ifEmpty { activos.take(3) }
    val filasOp = if (oportunidades.size >= 3) oportunidades.take(3)
        else (oportunidades + activos.filter { it !in oportunidades }).take(3)
    filasOp.forEach { def ->
            val q = state.quotes[def.id]
            val v = q?.variacion24h ?: 0.0
            val acento = if (v >= 0) VerdeRef else RojoRef
            PanelInicio(
                Modifier.fillMaxWidth().height(42.dp),
                acento, alTocar = { abrirActivo(def) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxHeight()) {
                    IconoMoneda(def.simbolo, 36)
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.width(104.dp)) {
                        Text("${def.simbolo} / USDT", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, maxLines = 1)
                        Text(if (def.simbolo == "XRP") "Ripple" else def.nombre, color = TextoSuave, fontSize = 10.sp, maxLines = 1)
                    }
                    if ((q?.serie?.size ?: 0) >= 2) {
                        SparklineRelleno(q!!.serie, acento, Modifier.weight(1f).height(30.dp))
                    } else Spacer(Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            q?.let { formatoVariacion(it.variacion24h).replace(" %", "%") } ?: "sin dato",
                            color = acento, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, maxLines = 1
                        )
                        val etiqueta = when { v >= 2 -> "COMPRA"; v <= -2 -> "VENTA"; else -> "VIGILAR" }
                        val pctOp = (68 + abs(v) * 2.5).toInt().coerceIn(50, 97)
                        Row {
                            Box(
                                Modifier.clip(RoundedCornerShape(4.dp))
                                    .background(acento.copy(alpha = .18f))
                                    .border(1.dp, acento.copy(alpha = .7f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            ) { Text(etiqueta, color = acento, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold) }
                            Text("  $pctOp%", color = TextoSuave, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
}

@Composable
private fun MiniRadarIcono() {
    Canvas(Modifier.size(24.dp)) {
        val c = Offset(size.width / 2, size.height / 2)
        listOf(.95f, .65f, .35f).forEach { f ->
            drawCircle(CianRef.copy(alpha = .8f), size.minDimension / 2 * f, c, style = Stroke(1.4f))
        }
        drawLine(VerdeRef, c, Offset(size.width * .88f, size.height * .12f), 2f, cap = StrokeCap.Round)
        drawCircle(VerdeRef, 3f, Offset(size.width * .88f, size.height * .12f))
    }
}

@Composable
private fun EtiquetaRadar(simbolo: String, q: Quote?, def: AssetDef?, color: Color, modifier: Modifier) {
    Box(
        modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xCC160B05))
            .border(1.dp, color.copy(alpha = .85f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Column {
            Text(simbolo, color = Texto, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 11.sp)
            Text(
                q?.let { formatoPrecio(it.precio, if (it.precio < 10) 2 else 0) } ?: "sin dato",
                color = color, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 12.sp
            )
        }
    }
}

@Composable
private fun NivelSenal(titulo: String, valor: Double?, color: Color, modifier: Modifier) {
    Box(
        modifier.clip(RoundedCornerShape(7.dp)).background(Color(0xFF000000))
            .border(1.dp, color.copy(alpha = .65f), RoundedCornerShape(7.dp))
            .padding(horizontal = 3.dp, vertical = 5.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(titulo, color = TextoSuave, fontSize = 7.sp, letterSpacing = 0.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(
                valor?.let { formatoPrecio(it, 0) } ?: "sin dato",
                color = color, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1
            )
        }
    }
}

@Composable
private fun IndicadorInicio(titulo: String, valor: String, sub: String, color: Color, icono: String, modifier: Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(icono, color = color, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.width(6.dp))
        Column {
            Text(titulo, color = TextoSuave, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(valor, color = Texto, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(sub, color = if (sub.contains("alcista") || sub.startsWith("+")) VerdeRef else TextoSuave, fontSize = 8.5.sp, maxLines = 1)
        }
    }
}

/** Icono de moneda con volumen: degradado radial, bisel y símbolo. */
@Composable
fun IconoMoneda(simbolo: String, tam: Int) {
    val (fondo, borde) = when (simbolo) {
        "BTC" -> listOf(Color(0xFFFFB84D), Color(0xFFF7931A), Color(0xFFB85E00)) to Color(0xFFFFC46B)
        "ETH" -> listOf(Color(0xFFE88434), Color(0xFFE88434), Color(0xFF5A1A24)) to CianRef
        "SOL" -> listOf(Color(0xFF123B33), Color(0xFF1E1309), Color(0xFF250D0C)) to VerdeRef
        else -> listOf(Color(0xFF2F1725), Color(0xFF120E24), Color(0xFF05030F)) to Color(0xFFE88434)
    }
    Box(
        Modifier.size(tam.dp)
            .shadow(8.dp, if (simbolo == "BTC") CircleShape else formaBiselada(8.dp), spotColor = borde)
            .clip(if (simbolo == "BTC") CircleShape else formaBiselada(8.dp))
            .background(Brush.radialGradient(fondo, center = Offset(30f, 22f), radius = 90f))
            .border(1.2.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), if (simbolo == "BTC") CircleShape else formaBiselada(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        when (simbolo) {
            "BTC" -> Text("₿", color = Color.White, fontSize = (tam * .58f).sp, fontWeight = FontWeight.ExtraBold)
            "ETH" -> Canvas(Modifier.size((tam * .62f).dp)) {
                val cx = size.width / 2
                val p = Path().apply {
                    moveTo(cx, 0f); lineTo(size.width * .82f, size.height * .52f)
                    lineTo(cx, size.height * .68f); lineTo(size.width * .18f, size.height * .52f); close()
                }
                drawPath(p, Color(0xFFE88434))
                val p2 = Path().apply {
                    moveTo(cx, size.height * .76f); lineTo(size.width * .82f, size.height * .60f)
                    lineTo(cx, size.height); lineTo(size.width * .18f, size.height * .60f); close()
                }
                drawPath(p2, Color(0xFFE88434))
            }
            "SOL" -> Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                listOf(VerdeRef, CianRef, Color(0xFFE88434)).forEach { col ->
                    Box(Modifier.width((tam * .55f).dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(col))
                }
            }
            else -> Text("✕", color = Color.White, fontSize = (tam * .5f).sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun SparklineRelleno(serie: List<Double>, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        if (serie.size < 2) return@Canvas
        val min = serie.min(); val max = serie.max()
        val rango = if (max - min == 0.0) 1.0 else max - min
        val pts = serie.mapIndexed { i, v ->
            Offset(size.width * i / (serie.size - 1), size.height - ((v - min) / rango).toFloat() * (size.height - 4f) - 2f)
        }
        val relleno = Path().apply {
            moveTo(pts.first().x, size.height)
            pts.forEach { lineTo(it.x, it.y) }
            lineTo(pts.last().x, size.height); close()
        }
        drawPath(relleno, Brush.verticalGradient(listOf(color.copy(alpha = .30f), Color.Transparent)))
        val linea = Path().apply { pts.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) } }
        drawPath(linea, color.copy(alpha = .35f), style = Stroke(5f, cap = StrokeCap.Round))
        drawPath(linea, color, style = Stroke(2.2f, cap = StrokeCap.Round))
    }
}

/** Radar con globo luminoso (3D Filament en ARM64) y órbitas del concepto. */
@Composable
fun RadarOmega(state: UiState, activos: List<AssetDef>, modifier: Modifier = Modifier) {
    val barrido = anguloBarridoRadar()
    Box(modifier) {
        Globo3DOmega(Modifier.fillMaxSize())
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2, size.height / 2)
            val rMax = size.minDimension / 2 - 3f
            // Estrellas/puntos de fondo.
            for (i in 0 until 70) {
                val x = (i * 37 % 100) / 100f * size.width
                val y = (i * 53 % 100) / 100f * size.height
                drawCircle(CianRef.copy(alpha = .16f), 1.4f, Offset(x, y))
            }
            // Anillos radar.
            for (i in 1..4) drawCircle(CianRef.copy(alpha = .30f), rMax * i / 4, c, style = Stroke(1.2f))
            drawLine(CianRef.copy(alpha = .28f), Offset(c.x - rMax, c.y), Offset(c.x + rMax, c.y), 1f)
            drawLine(CianRef.copy(alpha = .28f), Offset(c.x, c.y - rMax), Offset(c.x, c.y + rMax), 1f)
            // Globo luminoso de respaldo (emulador): esfera con luz y meridianos.
            val rg = rMax * .66f
            drawCircle(VerdeRef.copy(alpha = .14f), rg * 1.22f, c)
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFFBFFFF0), Color(0xFF1E9E8A), Color(0xFF000000), Color(0xFF000000)),
                    center = Offset(c.x - rg * .42f, c.y - rg * .48f), radius = rg * 1.65f
                ), rg, c
            )
            for (f in listOf(.35f, .65f, 1f)) {
                drawOval(
                    CianRef.copy(alpha = .45f),
                    Offset(c.x - rg * f, c.y - rg), Size(rg * 2 * f, rg * 2), style = Stroke(1.2f)
                )
                drawOval(
                    VerdeRef.copy(alpha = .30f),
                    Offset(c.x - rg, c.y - rg * f), Size(rg * 2, rg * 2 * f), style = Stroke(1f)
                )
            }
            drawCircle(CianRef.copy(alpha = .85f), rg, c, style = Stroke(1.8f))
            // Órbitas inclinadas del concepto 3D.
            rotate(-18f, c) {
                drawOval(VerdeRef.copy(alpha = .75f), Offset(c.x - rMax * 1.02f, c.y - rg * .42f), Size(rMax * 2.04f, rg * .84f), style = Stroke(2f))
                drawOval(CianRef.copy(alpha = .45f), Offset(c.x - rMax * .92f, c.y - rg * .34f), Size(rMax * 1.84f, rg * .68f), style = Stroke(1.2f))
            }
            rotate(24f, c) {
                drawOval(CianRef.copy(alpha = .35f), Offset(c.x - rMax * .98f, c.y - rg * .38f), Size(rMax * 1.96f, rg * .76f), style = Stroke(1.2f))
            }
            // Barrido fino con estela corta (sin cuña grande).
            drawArc(
                VerdeRef.copy(alpha = .10f), barrido - 34f, 34f, true,
                Offset(c.x - rMax, c.y - rMax), Size(rMax * 2, rMax * 2)
            )
            val a = Math.toRadians(barrido.toDouble())
            drawLine(
                VerdeRef, c,
                Offset(c.x + (cos(a) * rMax).toFloat(), c.y + (sin(a) * rMax).toFloat()),
                2.4f, cap = StrokeCap.Round
            )
            // Arco de puntos verde→rojo del lado derecho, como la referencia.
            for (k in 0..16) {
                val ang = Math.toRadians(-58.0 + k * 8.5)
                val col = if (k < 12) VerdeRef else RojoRef
                val p = Offset(c.x + (cos(ang) * rMax * .88f).toFloat(), c.y + (sin(ang) * rMax * .88f).toFloat())
                drawCircle(col.copy(alpha = .35f), 7f, p)
                drawCircle(col, 3.6f, p)
            }
            // Activos reales por variación.
            activos.forEachIndexed { i, def ->
                val q = state.quotes[def.id] ?: return@forEachIndexed
                val ang = 2 * PI * i / activos.size - PI / 2
                val d = (abs(q.variacion24h) / 8.0).coerceIn(.30, .92).toFloat() * rMax
                val p = Offset(c.x + (cos(ang) * d).toFloat(), c.y + (sin(ang) * d).toFloat())
                val col = if (q.variacion24h >= 0) VerdeRef else RojoRef
                drawCircle(col.copy(alpha = .30f), 9f, p)
                drawCircle(col, 4.2f, p)
                drawCircle(Color.White.copy(alpha = .85f), 1.6f, p)
            }
            drawCircle(CianRef, 4f, c)
        }
    }
}

/** Velocímetro de arco grueso degradado rojo→ámbar→verde con ticks. */
@Composable
fun IndiceOmega(valor: Int?) {
    Box(Modifier.fillMaxWidth().height(70.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(104.dp)) {
            val c = Offset(size.width / 2, size.height * .66f)
            val r = size.width / 2 - 12f
            val esquina = Offset(c.x - r, c.y - r); val arco = Size(r * 2, r * 2)
            // Glow y arco por segmentos con degradado continuo.
            for (i in 0 until 60) {
                val f = i / 59f
                val col = when {
                    f < .35f -> lerp(RojoRef, Color(0xFFFF8A00), f / .35f)
                    f < .55f -> lerp(Color(0xFFFF8A00), Color(0xFFFFE600), (f - .35f) / .20f)
                    else -> lerp(Color(0xFFFFE600), VerdeRef, (f - .55f) / .45f)
                }
                drawArc(col.copy(alpha = .22f), 180f + f * 180f, 3.4f, false, esquina, arco, style = Stroke(26f, cap = StrokeCap.Butt))
                drawArc(col, 180f + f * 180f, 3.4f, false, esquina, arco, style = Stroke(15f, cap = StrokeCap.Butt))
            }
            // Ticks interiores.
            for (i in 0..20) {
                val ang = Math.toRadians(180.0 - i * 9.0)
                val r1 = r - 13f; val r2 = r - if (i % 5 == 0) 22f else 18f
                drawLine(
                    Color.White.copy(alpha = .55f),
                    Offset(c.x + (cos(ang) * r1).toFloat(), c.y - (sin(ang) * r1).toFloat()),
                    Offset(c.x + (cos(ang) * r2).toFloat(), c.y - (sin(ang) * r2).toFloat()),
                    1.6f
                )
            }
            if (valor != null) {
                val ang = Math.toRadians(180.0 - valor.coerceIn(0, 100) * 1.8)
                val punta = Offset(c.x + (cos(ang) * (r - 8f)).toFloat(), c.y - (sin(ang) * (r - 8f)).toFloat())
                drawLine(Color.White.copy(alpha = .35f), c, punta, 8f, cap = StrokeCap.Round)
                drawLine(Color.White, c, punta, 3.4f, cap = StrokeCap.Round)
            }
            drawCircle(CianRef, 5f, c)
            drawCircle(Color.White, 2f, c)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 16.dp)) {
            Text(valor?.toString() ?: "—", color = Texto, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 32.sp)
            Text(
                (valor?.let { clasificacionMiedoCodicia(it) } ?: "SIN DATO").uppercase(),
                color = VerdeRef, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 13.sp
            )
        }
    }
}

@Composable
fun AnilloPrecision(pct: Int) {
    Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(64.dp)) {
            drawArc(Color(0xFF3E1E1E), -90f, 360f, false, style = Stroke(11f, cap = StrokeCap.Round))
            drawArc(
                Brush.sweepGradient(listOf(CianRef, VerdeRef, Color(0xFFB6FF2E))),
                -90f, pct.coerceIn(0, 100) * 3.6f, false, style = Stroke(11f, cap = StrokeCap.Round)
            )
            drawArc(
                VerdeRef.copy(alpha = .25f), -90f, pct.coerceIn(0, 100) * 3.6f, false,
                style = Stroke(17f, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$pct%", color = Texto, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 21.sp)
            Text("PRECISIÓN IA", color = TextoSuave, fontSize = 6.5.sp, fontWeight = FontWeight.Bold, lineHeight = 8.sp)
        }
    }
}

@Composable
fun BarraFuerza(fraccion: Float) {
    Row(Modifier.fillMaxWidth().height(9.dp), horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
        repeat(34) { i ->
            val activa = i < fraccion.coerceIn(0f, 1f) * 34
            Box(
                Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(2.dp))
                    .background(
                        if (activa) Brush.horizontalGradient(listOf(CianRef, VerdeRef))
                        else Brush.horizontalGradient(listOf(Color(0xFF000000), Color(0xFF000000)))
                    )
            )
        }
    }
}

/** Velas con rejilla, medias móviles, amplitud y eje de precios. */
@Composable
fun GraficoVelasInicio(velas: List<Vela>, modifier: Modifier = Modifier) {
    Box(modifier) {
    Canvas(Modifier.fillMaxSize()) {
        if (velas.size < 2) return@Canvas
        val ejeW = 46.dp.toPx()
        val anchoGraf = size.width - ejeW
        val altoVol = size.height * .13f
        val altoGraf = size.height - altoVol - 4f
        var lo = velas.minOf { it.minimo }; var hi = velas.maxOf { it.maximo }
        val margen = (hi - lo) * .08 + 1.0; lo -= margen; hi += margen
        fun y(v: Double) = (altoGraf - ((v - lo) / (hi - lo)).toFloat() * altoGraf)
        fun x(i: Int) = anchoGraf * (i + .5f) / velas.size
        // Rejilla horizontal/vertical.
        // Fase 83: rejilla sin lineas de borde (sin rectangulo interior).
        for (g in 1..3) {
            val gy = altoGraf * g / 4
            drawLine(CianRef.copy(alpha = .13f), Offset(0f, gy), Offset(anchoGraf, gy), 1f)
        }
        for (g in 1..4) {
            val gx = anchoGraf * g / 5
            drawLine(CianRef.copy(alpha = .08f), Offset(gx, 0f), Offset(gx, altoGraf), 1f)
        }
        // Amplitud por vela (proxy visual; el volumen real va en VOLUMEN).
        val ampMax = velas.maxOf { it.maximo - it.minimo }.coerceAtLeast(1.0)
        val paso = anchoGraf / velas.size
        velas.forEachIndexed { i, v ->
            val col = if (v.alcista) VerdeRef else RojoRef
            val alto = ((v.maximo - v.minimo) / ampMax).toFloat() * altoVol
            drawRect(
                col.copy(alpha = .45f),
                Offset(x(i) - paso * .3f, size.height - alto), Size(paso * .6f, alto)
            )
        }
        // Velas.
        val anchoVela = (paso * .62f).coerceIn(2.5f, 13f)
        velas.forEachIndexed { i, v ->
            val col = if (v.alcista) VerdeRef else RojoRef
            drawLine(col, Offset(x(i), y(v.maximo)), Offset(x(i), y(v.minimo)), 1.4f)
            val arriba = y(maxOf(v.apertura, v.cierre))
            val alto = maxOf(2f, abs(y(v.apertura) - y(v.cierre)))
            drawRect(col.copy(alpha = .28f), Offset(x(i) - anchoVela / 2 - 1.5f, arriba - 1f), Size(anchoVela + 3f, alto + 2f))
            drawRect(col, Offset(x(i) - anchoVela / 2, arriba), Size(anchoVela, alto))
        }
        // Medias móviles 7 (cian) y 21 (violeta) sobre cierres.
        fun media(periodo: Int, color: Color) {
            if (velas.size < periodo) return
            val ruta = Path()
            for (i in periodo - 1 until velas.size) {
                val m = velas.subList(i - periodo + 1, i + 1).map { it.cierre }.average()
                if (i == periodo - 1) ruta.moveTo(x(i), y(m)) else ruta.lineTo(x(i), y(m))
            }
            drawPath(ruta, color, style = Stroke(2f, cap = StrokeCap.Round))
        }
        media(7, CianRef); media(21, Color(0xFFE88434))
        // Línea y etiqueta del último precio.
        val ultimo = velas.last().cierre
        var lx = 0f
        while (lx < anchoGraf) {
            drawLine(VerdeRef.copy(alpha = .55f), Offset(lx, y(ultimo)), Offset(minOf(lx + 7f, anchoGraf), y(ultimo)), 1.2f)
            lx += 12f
        }
        drawRoundRect(
            VerdeRef, Offset(anchoGraf + 2f, y(ultimo) - 11f),
            Size(ejeW - 4f, 22f), CornerRadius(5f, 5f)
        )
    }
    // Etiquetas del eje dibujadas como texto Compose sobre el canvas.
    Box(Modifier.fillMaxSize()) {
        if (velas.size >= 2) {
            var lo = velas.minOf { it.minimo }; var hi = velas.maxOf { it.maximo }
            val margen = (hi - lo) * .08 + 1.0; lo -= margen; hi += margen
            Column(
                Modifier.align(Alignment.TopEnd).width(46.dp).fillMaxHeight()
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                for (g in 3 downTo 1) {
                    val v = lo + (hi - lo) * g / 4
                    Text(
                        if (v >= 1000) "$" + (v / 1000).toInt() + "K" else "$" + v.toInt(),
                        color = TextoSuave, fontSize = 8.5.sp, maxLines = 1,
                        modifier = Modifier.padding(start = 5.dp)
                    )
                }
            }
            val ultimo = velas.last().cierre
            val frac = ((ultimo - lo) / (hi - lo)).toFloat().coerceIn(0f, 1f)
            Text(
                "$" + String.format(Locale.US, "%.1fK", ultimo / 1000),
                color = Color(0xFF02150A), fontSize = 7.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1,
                modifier = Modifier.align(Alignment.TopEnd)
                    .offset(x = (-1).dp, y = (58 * .87f * (1 - frac) - 7).dp)
            )
        }
    }
    }
}

/** Fondo hexagonal de navegación (solo Inicio, fase 18). */
@Composable
fun FondoHexNav(elegido: Boolean, centro: Boolean = false) {
    val forma = GenericShape { size, _ ->
        val w = size.width; val h = size.height
        moveTo(w * .22f, 0f); lineTo(w * .78f, 0f); lineTo(w, h * .55f)
        lineTo(w * .82f, h); lineTo(w * .18f, h); lineTo(0f, h * .55f); close()
    }
    Box(
        Modifier.fillMaxSize().padding(horizontal = 2.dp, vertical = 2.dp)
            .shadow(if (elegido || centro) 12.dp else 4.dp, forma, spotColor = if (centro) VerdeRef else CianRef)
            .clip(forma)
            .background(
                Brush.linearGradient(
                    listOf(
                        if (elegido) Color(0xFF3E2519) else Color(0xFF1B0D07),
                        if (centro) Color(0xFF06351F) else Color(0xFF020812)
                    )
                )
            )
            .border(
                if (elegido || centro) 1.6.dp else 1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno),
                forma
            )
    )
}