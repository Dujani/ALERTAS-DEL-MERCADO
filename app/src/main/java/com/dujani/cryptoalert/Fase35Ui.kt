package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// Fase 35: Inicio reconstruida DESDE CERO conforme a fase01-inicio.
// Codigo nuevo por componente; no reutiliza la distribucion anterior
// (InicioOmega queda fuera de Inicio). Datos reales; la maqueta de
// referencia solo entra por estadoEjemploCaptura en CI.

private val Cian35 = Color(0xFF22D8F5)
private val Verde35 = Color(0xFF2DFF6E)
private val Rojo35 = Color(0xFFFF3B47)
private val Panel35 = Color(0xFF020B18)

@Composable
private fun Panel35(
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    val forma = RoundedCornerShape(14.dp)
    Box(
        modifier.fillMaxWidth().clip(forma)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF04182B), Panel35, Color(0xFF01050F))
                )
            )
            .border(
                1.2.dp,
                Brush.linearGradient(
                    listOf(Cian35.copy(alpha = .85f), Verde35.copy(alpha = .45f), Cian35.copy(alpha = .25f))
                ),
                forma
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) { contenido() }
}

@Composable
private fun Chip35(texto: String, color: Color) {
    Box(
        Modifier.clip(RoundedCornerShape(50))
            .background(color.copy(alpha = .12f))
            .border(1.dp, color.copy(alpha = .75f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(texto, color = color, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
    }
}

@Composable
fun InicioFase01(
    state: UiState,
    activos: List<AssetDef>,
    abrirActivo: (AssetDef) -> Unit,
    irA: (Seccion) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BarraFase1Inicio35(state)
        RadarMercado35(state, activos) { irA(Seccion.RADAR) }
        MiedoCodicia35(state)
        IndicadoresActivos35(state, activos, abrirActivo) { irA(Seccion.MERCADOS) }
    }
}

@Composable
private fun BarraFase1Inicio35(state: UiState) {
    Panel35 {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(formaBiselada(9.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF0E3A55), Color(0xFF04101F))))
                    .border(1.2.dp, Cian35, formaBiselada(9.dp)),
                contentAlignment = Alignment.Center
            ) { Text("🚀", fontSize = 19.sp) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row {
                    Text("FASE 1 · ", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, maxLines = 1)
                    Text("INICIO", color = Cian35, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, maxLines = 1)
                }
                Text("Panel general del ecosistema", color = TextoSuave, fontSize = 11.5.sp, maxLines = 1)
            }
            Chip35(if (state.wsConectado) "● EN VIVO" else "● SONDEO", Verde35)
        }
    }
}

@Composable
private fun RadarMercado35(
    state: UiState,
    activos: List<AssetDef>,
    alTocar: () -> Unit
) {
    val conQuote = activos.mapNotNull { def -> state.quotes[def.id]?.let { def to it } }
    val (senales, alcistas, bajistas) =
        senalesRadar35(conQuote.map { it.second.variacion24h })
    Panel35(Modifier.clickable { alTocar() }) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Row {
                        Text("RADAR DE ", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, maxLines = 1)
                        Text("MERCADO", color = Cian35, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, maxLines = 1)
                    }
                    Text("Escaneo en tiempo real de activos", color = TextoSuave, fontSize = 11.sp, maxLines = 1)
                }
                Chip35("◎ ACTIVO", Cian35)
            }
            RadarCircular35(state, activos, Modifier.fillMaxWidth().height(300.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DatoRadar35("◎", "$senales", "SEÑALES", Cian35)
                Text("|", color = TextoSuave.copy(alpha = .5f))
                DatoRadar35("↗", "+$alcistas", "ALCISTAS", Verde35)
                Text("|", color = TextoSuave.copy(alpha = .5f))
                DatoRadar35("↘", "-$bajistas", "BAJISTAS", Rojo35)
            }
        }
    }
}

@Composable
private fun DatoRadar35(icono: String, valor: String, etiqueta: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(icono, color = color, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.width(6.dp))
        Column {
            Text(valor, color = color, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(etiqueta, color = TextoSuave, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun RadarCircular35(state: UiState, activos: List<AssetDef>, modifier: Modifier) {
    val barrido = anguloBarridoRadar()
    Box(modifier) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2, size.height / 2)
            val r = size.minDimension / 2 - 8f
            // Anillos concentricos y ejes, como la referencia.
            for (i in 1..5) {
                drawCircle(
                    Cian35.copy(alpha = if (i == 5) .85f else .30f),
                    radius = r * i / 5, center = c,
                    style = Stroke(if (i == 5) 2.2f else 1.2f)
                )
            }
            drawLine(Cian35.copy(alpha = .35f), Offset(c.x - r, c.y), Offset(c.x + r, c.y), 1.2f)
            drawLine(Cian35.copy(alpha = .35f), Offset(c.x, c.y - r), Offset(c.x, c.y + r), 1.2f)
            // Marcas de grado en el borde.
            for (g in 0 until 72) {
                val a = 2 * PI * g / 72
                val r1 = r - if (g % 6 == 0) 12f else 6f
                drawLine(
                    Cian35.copy(alpha = .55f),
                    Offset(c.x + (cos(a) * r1).toFloat(), c.y + (sin(a) * r1).toFloat()),
                    Offset(c.x + (cos(a) * r).toFloat(), c.y + (sin(a) * r).toFloat()),
                    1.4f
                )
            }
            // Barrido luminoso con estela.
            drawArc(
                Brush.sweepGradient(
                    listOf(Color.Transparent, Verde35.copy(alpha = .28f), Color.Transparent),
                    center = c
                ),
                startAngle = barrido - 60f, sweepAngle = 60f, useCenter = true,
                topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2, r * 2)
            )
            val ab = Math.toRadians(barrido.toDouble())
            drawLine(
                Cian35, c,
                Offset(c.x + (cos(ab) * r).toFloat(), c.y + (sin(ab) * r).toFloat()),
                3f, cap = StrokeCap.Round
            )
            // Puntos reales: angulo por activo, distancia por |variacion|.
            activos.forEachIndexed { i, def ->
                val q = state.quotes[def.id] ?: return@forEachIndexed
                val ang = 2 * PI * i / activos.size - PI / 2
                val dist = (0.25 + (abs(q.variacion24h) / 12.0).coerceIn(0.0, 0.72)).toFloat() * r
                val p = Offset(
                    c.x + (cos(ang) * dist).toFloat(),
                    c.y + (sin(ang) * dist).toFloat()
                )
                val col = when {
                    q.variacion24h >= 1 -> Verde35
                    q.variacion24h <= -1 -> Rojo35
                    else -> Color(0xFFFF9F2E)
                }
                drawCircle(col.copy(alpha = .30f), radius = 13f, center = p)
                drawCircle(col, radius = 5.5f, center = p)
                drawCircle(Color.White, radius = 2.2f, center = p)
            }
            drawCircle(Cian35, radius = 4f, center = c)
        }
        // Etiqueta BTC junto a su punto, como la referencia.
        val btc = activos.firstOrNull { it.simbolo == "BTC" }
        if (btc != null && state.quotes.containsKey(btc.id)) {
            Text(
                "BTC", color = Texto, fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 26.dp, end = 34.dp)
            )
        }
    }
}

@Composable
private fun MiedoCodicia35(state: UiState) {
    val m = state.miedoCodicia
    val valor = m?.valor
    Panel35 {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(34.dp).clip(formaBiselada(8.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF0E3A55), Color(0xFF04101F))))
                        .border(1.1.dp, Cian35.copy(alpha = .8f), formaBiselada(8.dp)),
                    contentAlignment = Alignment.Center
                ) { Text("⬡", color = Cian35, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold) }
                Spacer(Modifier.width(9.dp))
                Text(
                    "MIEDO Y CODICIA", color = Texto,
                    fontWeight = FontWeight.ExtraBold, fontSize = 15.sp,
                    modifier = Modifier.weight(1f), maxLines = 1
                )
                Chip35(valor?.let { chipMiedo35(it) } ?: "SIN DATO", Verde35)
            }
            Velocimetro35(valor, Modifier.fillMaxWidth().height(168.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("0", color = Rojo35, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Text("MIEDO", color = Rojo35, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("MIEDO", color = Rojo35.copy(alpha = .6f), fontSize = 8.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            valor?.toString() ?: "—", color = Texto,
                            fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1
                        )
                        val delta = if (m?.valorAyer != null && valor != null) valor - m.valorAyer else null
                        if (delta != null) {
                            Text(
                                "  " + if (delta >= 0) "▲ +$delta" else "▼ $delta",
                                color = if (delta >= 0) Verde35 else Rojo35,
                                fontSize = 13.sp, fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    val (etiqueta, sub) = valor?.let { etiquetaMiedo35(it) }
                        ?: ("SIN DATO DE LA FUENTE" to "")
                    Text(etiqueta, color = Cian35, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    if (sub.isNotEmpty()) {
                        Text(sub, color = Color(0xFFFFC02E), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("100", color = Verde35, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Text("CODICIA", color = Verde35, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("CODICIA", color = Verde35.copy(alpha = .6f), fontSize = 8.sp)
                }
            }
            if (m != null) {
                Text(
                    "alternative.me · actualizado " + antigüedad(m.obtenidoEn, ahoraUi30()),
                    color = TextoSuave, fontSize = 9.5.sp, maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun Velocimetro35(valor: Int?, modifier: Modifier) {
    Canvas(modifier) {
        val c = Offset(size.width / 2, size.height * .96f)
        val r = minOf(size.width / 2 - 16f, size.height * .92f)
        val grosor = r * .20f
        // Arco grueso rojo -> naranja -> amarillo -> verde.
        val tramos = listOf(
            Color(0xFFFF2E2E), Color(0xFFFF6A00), Color(0xFFFFA500),
            Color(0xFFFFC02E), Color(0xFFD8E021), Color(0xFF7CFC00),
            Color(0xFF2DFF6E)
        )
        tramos.forEachIndexed { i, col ->
            drawArc(
                col, startAngle = 180f + i * (180f / tramos.size),
                sweepAngle = 180f / tramos.size + 1.5f, useCenter = false,
                topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2, r * 2),
                style = Stroke(grosor, cap = StrokeCap.Butt)
            )
        }
        // Marcas cada 10 puntos.
        for (v in 0..100 step 10) {
            val a = Math.toRadians((180 - v * 1.8).toDouble())
            val r1 = r + grosor / 2 + 4f
            val r2 = r1 + 9f
            drawLine(
                TextoSuave.copy(alpha = .8f),
                Offset(c.x + (cos(a) * r1).toFloat(), c.y - (sin(a) * r1).toFloat()),
                Offset(c.x + (cos(a) * r2).toFloat(), c.y - (sin(a) * r2).toFloat()),
                2f
            )
        }
        if (valor != null) {
            val a = Math.toRadians(anguloAguja(valor).toDouble())
            val punta = Offset(
                c.x + (cos(a) * (r - grosor * .15f)).toFloat(),
                c.y - (sin(a) * (r - grosor * .15f)).toFloat()
            )
            drawLine(Color.White.copy(alpha = .35f), c, punta, 9f, cap = StrokeCap.Round)
            drawLine(Color.White, c, punta, 4.5f, cap = StrokeCap.Round)
        }
        drawCircle(Color(0xFF06263F), radius = 15f, center = c)
        drawCircle(Cian35, radius = 15f, center = c, style = Stroke(3f))
        drawCircle(Cian35, radius = 5f, center = c)
    }
}

@Composable
private fun IndicadoresActivos35(
    state: UiState,
    activos: List<AssetDef>,
    abrirActivo: (AssetDef) -> Unit,
    verTodos: () -> Unit
) {
    val filas = INICIO35_ACTIVOS.mapNotNull { simbolo ->
        activos.firstOrNull { it.simbolo == simbolo }
            ?: ACTIVOS.firstOrNull { it.simbolo == simbolo }
    }
    Panel35 {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "INDICADORES DE ACTIVOS", color = Texto,
                    fontWeight = FontWeight.ExtraBold, fontSize = 13.sp,
                    modifier = Modifier.weight(1f), maxLines = 1
                )
                Text(
                    "VER TODOS  ›", color = Cian35, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { verTodos() }.padding(6.dp)
                )
            }
            filas.forEachIndexed { i, def ->
                val q = state.quotes[def.id]
                Row(
                    Modifier.fillMaxWidth().clickable { abrirActivo(def) }
                        .padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconoActivo35(def.simbolo)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.width(92.dp)) {
                        Text(def.simbolo, color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, maxLines = 1)
                        Text(
                            when (def.simbolo) {
                                "ORO" -> "Oro · XAU/USD"
                                "NASDAQ" -> "Nasdaq 100"
                                else -> def.nombre
                            },
                            color = TextoSuave, fontSize = 10.5.sp, maxLines = 1
                        )
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text(
                            q?.let { "$" + formatoPrecio(it.precio, 2) } ?: "sin dato",
                            color = Texto, fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp, maxLines = 1
                        )
                        val v = q?.variacion24h
                        Text(
                            if (v == null) "" else formatoVariacion(v).replace(" %", "%") +
                                if (v >= 0) " ▲" else " ▼",
                            color = if ((v ?: 0.0) >= 0) Verde35 else Rojo35,
                            fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    if (q != null && q.velas.size >= 2) {
                        MiniVelas(q.velas, Modifier.width(104.dp).height(40.dp))
                    } else {
                        Spacer(Modifier.width(104.dp))
                    }
                }
                if (i < filas.lastIndex) {
                    Box(
                        Modifier.fillMaxWidth().height(1.dp)
                            .background(Cian35.copy(alpha = .18f))
                    )
                }
            }
        }
    }
}

@Composable
private fun IconoActivo35(simbolo: String) {
    val (fondo, texto, colorTexto) = when (simbolo) {
        "BTC" -> Triple(Color(0xFFF7931A), "₿", Color.White)
        "ETH" -> Triple(Color(0xFF4A63D8), "◆", Color.White)
        "ORO" -> Triple(Color(0xFF8A6D1F), "▬", Color(0xFFFFD76B))
        "NASDAQ" -> Triple(Color(0xFF0B2A5B), "N", Cian35)
        else -> Triple(Color(0xFF123B55), simbolo.take(1), Texto)
    }
    Box(
        Modifier.size(42.dp).clip(CircleShape)
            .background(Brush.radialGradient(listOf(fondo, fondo.copy(alpha = .55f))))
            .border(1.1.dp, fondo.copy(alpha = .9f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, color = colorTexto, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
    }
}
