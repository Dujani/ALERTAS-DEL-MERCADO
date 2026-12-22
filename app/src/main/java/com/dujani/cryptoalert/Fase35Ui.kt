package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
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
// Fase 36: relieve y colores de la imagen original sobre esa misma
// organizacion, sin moverla. Motores reales en la ruta de render:
// SceneView 4.18.0 + Filament (globo PBR en el radar, ARM64 fisico;
// respaldo Compose en emulador), Haze 1.7.0 (cristal/blur de paneles),
// AGSL RuntimeShader (FondoShaderOmega) y relieve multicapa
// (sombra/cristal/bisel/glow). Colores HEX medidos de pixeles de
// fase01-inicio (1008x2240): fondo #000C18, panel #071826/#0C2432,
// cian #2080A0-#22C8EE, verde #00E040, rojo #E02020, ambar #E08000.
private val Cian35 = Color(0xFFE88434)
private val Verde35 = Color(0xFF22F05E)
private val Rojo35 = Color(0xFFFF2E35)
private val Panel35 = Color(0xFF1F1209)

@Composable
private fun Panel35(
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    val forma = forma42
    Box(
        modifier.fillMaxWidth()
            .shadow(30.dp, forma, ambientColor = Color.Black, spotColor = Cian35.copy(alpha = .8f))
            .hazeEffect(estadoHazeOmega) {
                blurRadius = 26.dp
                noiseFactor = 0.10f
                backgroundColor = Panel35.copy(alpha = .55f)
                tints = listOf(HazeTint(Cian35.copy(alpha = 0.20f)), HazeTint(Verde35.copy(alpha = 0.08f)))
            }
            .relieve1000(Cian35, forma, elevacion = 30)
            .clip(forma)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xCC2A180C), Color(0xB31B0D07), Color(0xE600060F)),
                    start = Offset(0f, 0f), end = Offset(900f, 900f)
                )
            )
            .border(
                1.8.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno),
                forma
            )
    ) {
        // AGSL fase38 (profundidad/foco/fresnel) + micro-hexagonos.
        FondoShaderOmega(forma, Cian35)
        CapasRelieve1000(Cian35)
        // Marco interior de cristal y linea especular superior.
        Box(Modifier.matchParentSize().padding(3.dp).border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), forma42))
        Box(Modifier.align(Alignment.TopCenter).fillMaxWidth(.72f).height(2.dp)
            .background(Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = .9f), Cian35, Color.Transparent))))
        Box(Modifier.padding(horizontal = 11.dp, vertical = 8.dp)) { contenido() }
    }
}

@Composable
private fun Chip35(texto: String, color: Color) {
    Box(
        Modifier.shadow(8.dp, RoundedCornerShape(50), spotColor = color)
            .clip(RoundedCornerShape(50))
            .background(
                Brush.verticalGradient(
                    listOf(color.copy(alpha = .34f), color.copy(alpha = .10f), Color(0xFF000000))
                )
            )
            .border(1.2.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(50))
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
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BarraFase1Inicio35(state)
        RadarMercado35(state, activos) { irA(Seccion.RADAR) }
        MiedoCodicia35(state)
        SenalDestacadaIA39(state, activos, abrirActivo, irA)
        IndicadoresActivos35(state, activos, abrirActivo) { irA(Seccion.MERCADOS) }
    }
}

@Composable
private fun BarraFase1Inicio35(state: UiState) {
    Panel35 {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Asset exacto recortado de fase01-inicio (metodo
            // FreeLLMAPI), no icono generico.
            Image(
                painterResource(R.drawable.asset_cohete37), "FASE 1",
                Modifier.size(42.dp).clip(formaBiselada(9.dp))
                    .border(1.2.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), formaBiselada(9.dp))
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row {
                    Text("FASE 1 · ", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, maxLines = 1)
                    Text("INICIO", color = Cian35, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, maxLines = 1)
                }
                Text("PANEL GENERAL DEL ECOSISTEMA", color = TextoSuave, fontSize = 11.5.sp, maxLines = 1)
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
                    Text("ESCANEO EN TIEMPO REAL DE ACTIVOS", color = TextoSuave, fontSize = 11.sp, maxLines = 1)
                }
                Chip35("◎ ACTIVO", Cian35)
            }
            RadarCircular35(state, activos, Modifier.fillMaxWidth().height(RADAR_ALTO39.dp))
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
        // Fase 37: la imagen fase01-inicio NO trae globo 3D ni
        // anillos; trae radar circular con barrido y puntos
        // brillantes. Sin globo ni cuadro negro detras.
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2, size.height / 2)
            val r = size.minDimension / 2 - 8f
            // Resplandor radial del nucleo, como el render original.
            drawCircle(
                Brush.radialGradient(
                    listOf(Cian35.copy(alpha = .45f), Verde35.copy(alpha = .20f), Color.Transparent),
                    center = c, radius = r
                ), radius = r, center = c
            )
            drawCircle(Cian35.copy(alpha = .30f), radius = r + 10f, center = c, style = Stroke(14f))
            drawCircle(Verde35.copy(alpha = .10f), radius = r + 20f, center = c, style = Stroke(16f))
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
                    listOf(Color.Transparent, Verde35.copy(alpha = .42f), Color.Transparent),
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
                drawCircle(col.copy(alpha = .16f), radius = 17f, center = p)
                drawCircle(col.copy(alpha = .38f), radius = 13f, center = p)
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
                        .background(Brush.linearGradient(listOf(Color(0xFF000000), Color(0xFF000000))))
                        .border(1.1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), formaBiselada(8.dp)),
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
            Velocimetro35(valor, Modifier.fillMaxWidth().height(VELOCIMETRO_ALTO39.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("0", color = Rojo35, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Text("MIEDO", color = Rojo35, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            valor?.toString() ?: "—", color = Texto,
                            fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1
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
        // Halo de luz bajo el arco (relieve del render).
        tramos.forEachIndexed { i, col ->
            drawArc(
                col.copy(alpha = .12f), startAngle = 180f + i * (180f / tramos.size),
                sweepAngle = 180f / tramos.size + 1.5f, useCenter = false,
                topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2, r * 2),
                style = Stroke(grosor * 1.35f, cap = StrokeCap.Butt)
            )
        }
        tramos.forEachIndexed { i, col ->
            drawArc(
                col,
                startAngle = 180f + i * (180f / tramos.size),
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
        drawCircle(Color(0xFF2F1908), radius = 15f, center = c)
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
                        .padding(vertical = 6.dp),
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
                            q?.let { formatoPrecio(it.precio, 2) } ?: "sin dato",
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
                        MiniVelas(q.velas, Modifier.width(96.dp).height(32.dp))
                    } else {
                        Spacer(Modifier.width(96.dp))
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
        "ETH" -> Triple(Color(0xFFE88434), "◆", Color.White)
        "ORO" -> Triple(Color(0xFFB8860B), "▬", Color(0xFFFFE9A8))
        "NASDAQ" -> Triple(Color(0xFF4D1A19), "N", Color.White)
        else -> Triple(Color(0xFF48241E), simbolo.take(1), Texto)
    }
    Box(
        Modifier.size(36.dp)
            .shadow(12.dp, CircleShape, spotColor = fondo)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(Color.White.copy(alpha = .45f), fondo, fondo.copy(alpha = .45f))
                )
            )
            .border(1.3.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, color = colorTexto, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
    }
}

// ------------------------------------------------------------------
// fase01-radar / fase01-mercados / fase01-fuentes-ajustes, desde cero
// ------------------------------------------------------------------

@Composable
private fun BarraFase35(titulo: String, subtitulo: String, chip: String, chipColor: Color = Verde35) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f)) {
                Text("FASE 1 · ", color = Cian35, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, maxLines = 1)
                Text(titulo, color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, maxLines = 1)
            }
            Chip35(chip, chipColor)
        }
        Box(
            Modifier.width(150.dp).height(2.dp)
                .background(Brush.horizontalGradient(listOf(Cian35, Verde35)))
        )
        Spacer(Modifier.height(4.dp))
        Text(subtitulo, color = TextoSuave, fontSize = 13.sp)
    }
}

@Composable
private fun ChipFiltro35(texto: String, elegido: Boolean, alTocar: () -> Unit) {
    Box(
        Modifier.relieve1000(if (elegido) Verde35 else Cian35, forma42Chica, elevacion = 14)
            .clip(forma42Chica)
            .background(
                if (elegido) Brush.horizontalGradient(listOf(Cian35, Verde35))
                else Brush.horizontalGradient(listOf(Color(0xFF000000), Color(0xFF000000)))
            )
            .border(1.dp, if (elegido) Color(LocalTema48.current.colorContorno) else Color(LocalTema48.current.colorContorno).copy(alpha = .45f), forma42Chica)
            .clickable { alTocar() }
            .padding(horizontal = 13.dp, vertical = 9.dp)
    ) {
        Text(
            texto, color = if (elegido) Color(0xFF1B0F05) else Texto,
            fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1
        )
    }
}

private fun categoriaRadar35(c: Categoria): String = when (c) {
    Categoria.CRIPTO -> "Cripto"
    Categoria.ACCIONES -> "Acciones"
    Categoria.METALES, Categoria.ENERGIA -> "Materias primas"
    Categoria.DIVISAS, Categoria.INDICES -> "Divisas"
}

@Composable
fun PantallaRadar35(
    state: UiState,
    abrirBallenas: () -> Unit = {},
    abrirActivo: (AssetDef) -> Unit = {}
) {
    var filtro by remember { mutableStateOf("Todos") }
    val universo = universoSeguido(
        state.ajustes.activosActivos, state.ajustes.seguidosExtraDefs()
    )
    val conQuote = universo.mapNotNull { def -> state.quotes[def.id]?.let { def to it } }
    val visibles = conQuote.filter { filtro == "Todos" || categoriaRadar35(it.first.categoria) == filtro }
        .sortedByDescending { abs(it.second.variacion24h) }
    val alcistas = conQuote.count { it.second.variacion24h >= 0 }
    val precision = resumirCasos(
        casosEnPeriodo(
            casosDesdeAlertas(state.alertas, state.seguimientos) { id ->
                ACTIVOS.firstOrNull { it.id == id }?.simbolo ?: id
            }, 30, ahoraUi30()
        )
    ).precisionPct?.toInt()
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AvisoError(state) }
        item {
            BarraFase35(
                "RADAR", "Todo el mercado sin excepción",
                if (state.wsConectado) "● EN VIVO" else "● SONDEO"
            )
            Text(
                "Cripto · Acciones · Materias primas · Divisas",
                color = TextoSuave, fontSize = 12.sp
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatRadar35("◎", "Señales activas", "${state.alertas.size}", "▲ $alcistas alcistas", Modifier.weight(1f))
                StatRadar35("◎", "Oportunidades", "${conQuote.count { abs(it.second.variacion24h) >= 2 }}", "Alta puntuación", Modifier.weight(1f))
                StatRadar35("↗", "Precisión", precision?.let { "$it%" } ?: "—", "últimos 30 días", Modifier.weight(1f))
                StatRadar35("◉", "Activos", "${conQuote.size}", "4 mercados", Modifier.weight(1f))
            }
        }
        item {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("▦ Todos", "◎ Cripto", "▥ Acciones", "◆ Materias primas", "◉ Divisas").forEach { etiqueta ->
                    val nombre = etiqueta.substringAfter(" ")
                    ChipFiltro35(etiqueta, filtro == nombre) { filtro = nombre }
                }
            }
        }
        if (visibles.isEmpty()) {
            item { Panel35 { Text("SIN DATOS TODAVÍA. ACTUALIZA TOCANDO EL ICONO DE LA CABECERA.", color = Ambar) } }
        }
        items(visibles) { (def, q) ->
            val alcista = q.variacion24h >= 0
            val acento = if (alcista) Verde35 else Rojo35
            Panel35(Modifier.clickable { abrirActivo(def) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoActivo35(def.simbolo)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.width(118.dp)) {
                        Text(
                            if (def.categoria == Categoria.CRIPTO) "${def.simbolo} / USDT" else def.simbolo,
                            color = Texto, fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp, maxLines = 1
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(categoriaRadar35(def.categoria), color = TextoSuave, fontSize = 10.5.sp, maxLines = 1)
                            Spacer(Modifier.width(5.dp))
                            Box(
                                Modifier.clip(RoundedCornerShape(4.dp))
                                    .background(acento.copy(alpha = .18f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    if (alcista) "▲ ALCISTA" else "▼ BAJISTA",
                                    color = acento, fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold, maxLines = 1
                                )
                            }
                        }
                    }
                    if (q.velas.size >= 2) {
                        MiniVelas(q.velas, Modifier.weight(1f).height(40.dp))
                    } else Spacer(Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            formatoPrecioActivo(def.unidad, q.precio, def.decimales) + " " + codigoActivo(def.unidad),
                            color = Texto, fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp, maxLines = 1
                        )
                        Text(
                            formatoVariacion(q.variacion24h).replace(" %", "%"),
                            color = acento, fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold, maxLines = 1
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    // Hexagono de senal: intensidad real de la variacion.
                    val senal = (50 + abs(q.variacion24h) * 6).toInt().coerceIn(50, 99)
                    Box(
                        Modifier.size(44.dp).clip(formaBiselada(10.dp))
                            .background(acento.copy(alpha = .10f))
                            .border(1.4.dp, acento, formaBiselada(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$senal", color = acento, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Text("SEÑAL", color = TextoSuave, fontSize = 8.sp)
                        }
                    }
                }
            }
        }
        item {
            Panel35 {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ESCANEO COMPLETO", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Text(
                            "Criptomonedas, acciones, materias primas y divisas analizados en tiempo real.",
                            color = TextoSuave, fontSize = 11.5.sp
                        )
                    }
                    Box(
                        Modifier.clip(forma42Chica)
                            .background(Cian35.copy(alpha = .14f))
                            .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica)
                            .clickable { abrirBallenas() }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text("VER TODO EL RADAR  ›", color = Cian35, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRadar35(
    icono: String, etiqueta: String, valor: String, sub: String,
    modifier: Modifier = Modifier
) {
    Panel35(modifier) {
        Column {
            Text(icono, color = Cian35, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(etiqueta, color = TextoSuave, fontSize = 10.5.sp, maxLines = 1)
            Text(
                valor, color = if (etiqueta == "Precisión") Verde35 else Texto,
                fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1
            )
            Text(sub, color = if (sub.startsWith("▲")) Verde35 else TextoSuave, fontSize = 9.5.sp, maxLines = 1)
        }
    }
}

@Composable
fun PantallaMercados35(
    state: UiState,
    abrirMercadoCompleto: () -> Unit = {},
    abrirActivo: (AssetDef) -> Unit = {}
) {
    var busqueda by remember { mutableStateOf("") }
    var pestana by remember { mutableStateOf("Criptomonedas") }
    var orden by remember { mutableStateOf("Subidas") }
    val universo = universoSeguido(
        state.ajustes.activosActivos, state.ajustes.seguidosExtraDefs()
    )
    val visibles = universo.filter { def ->
        val cat = when (pestana) {
            "Criptomonedas" -> def.categoria == Categoria.CRIPTO
            "Acciones" -> def.categoria == Categoria.ACCIONES || def.categoria == Categoria.INDICES
            "Materias primas" -> def.categoria == Categoria.METALES || def.categoria == Categoria.ENERGIA
            else -> def.categoria == Categoria.DIVISAS
        }
        cat && (busqueda.isBlank() || def.simbolo.contains(busqueda, true) ||
            def.nombre.contains(busqueda, true))
    }.sortedWith(
        when (orden) {
            "Bajadas" -> compareBy { state.quotes[it.id]?.variacion24h ?: 0.0 }
            "Volumen" -> compareByDescending { state.quotes[it.id]?.volumenRatio ?: 0.0 }
            else -> compareByDescending { state.quotes[it.id]?.variacion24h ?: 0.0 }
        }
    )
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AvisoError(state) }
        item {
            BarraFase35(
                "MERCADOS", "Precios, tendencias y volumen en tiempo real",
                "▥", Cian35
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.weight(1f).clip(forma42)
                        .background(Color(0xFF000000))
                        .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), forma42)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⌕", color = Cian35, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.weight(1f)) {
                        if (busqueda.isEmpty()) {
                            Text("BUSCAR ACTIVO, SÍMBOLO...", color = TextoSuave, fontSize = 14.sp)
                        }
                        BasicTextField(busqueda, { busqueda = it }, singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Texto, fontSize = 14.sp), modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
                    }
                }
                Box(
                    Modifier.size(48.dp).clip(forma42)
                        .background(Color(0xFF000000))
                        .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), forma42)
                        .clickable { abrirMercadoCompleto() },
                    contentAlignment = Alignment.Center
                ) { Text("⚙", color = Cian35, fontSize = 19.sp) }
            }
        }
        item {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("◎ Criptomonedas", "▥ Acciones", "◆ Materias primas", "$ Divisas").forEach { etiqueta ->
                    val nombre = etiqueta.substringAfter(" ")
                    ChipFiltro35(etiqueta, pestana == nombre) { pestana = nombre }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ORDENAR POR:", color = TextoSuave, fontSize = 13.sp)
                ChipFiltro35("Subidas ▲", orden == "Subidas") { orden = "Subidas" }
                ChipFiltro35("Bajadas ▼", orden == "Bajadas") { orden = "Bajadas" }
                ChipFiltro35("▥ Volumen", orden == "Volumen") { orden = "Volumen" }
            }
        }
        if (visibles.isEmpty()) {
            item {
                Panel35 {
                    Text(
                        "Ningún activo seguido coincide. Búscalo en Todo el mercado y síguelo con ★.",
                        color = Ambar
                    )
                }
            }
        }
        items(visibles) { def ->
            val q = state.quotes[def.id]
            val alcista = (q?.variacion24h ?: 0.0) >= 0
            val acento = if (alcista) Verde35 else Rojo35
            Panel35(Modifier.clickable { abrirActivo(def) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoActivo35(def.simbolo)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.width(112.dp)) {
                        Text(
                            if (def.categoria == Categoria.CRIPTO) "${def.simbolo} / USDT" else def.simbolo,
                            color = Texto, fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp, maxLines = 1
                        )
                        Text(
                            q?.volumenRatio?.let {
                                "Vol. ×" + String.format(java.util.Locale.US, "%.2f", it)
                            } ?: def.nombre,
                            color = TextoSuave, fontSize = 10.5.sp, maxLines = 1
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            q?.let { formatoPrecio(it.precio, def.decimales) } ?: "sin dato",
                            color = Texto, fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp, maxLines = 1
                        )
                        if (q != null) {
                            Box(
                                Modifier.clip(RoundedCornerShape(5.dp))
                                    .background(acento.copy(alpha = .20f))
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    formatoVariacion(q.variacion24h).replace(" %", "%") +
                                        if (alcista) " ▲" else " ▼",
                                    color = acento, fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold, maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    if (q != null && q.velas.size >= 2) {
                        MiniVelas(q.velas, Modifier.weight(1f).height(42.dp))
                    } else Spacer(Modifier.weight(1f))
                }
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().clip(forma42)
                    .background(Cian35.copy(alpha = .12f))
                    .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), forma42)
                    .clickable { abrirMercadoCompleto() }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "TODO EL MERCADO · buscar y seguir cualquiera",
                    color = Cian35, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun PantallaFuentes35(state: UiState, vm: CryptoViewModel) {
    val ajustes = state.ajustes
    var sondeo by remember { mutableStateOf(ajustes.sondeoSegundos) }
    var reintentos by remember { mutableStateOf(true) }
    var notifEstado by remember { mutableStateOf(true) }
    var ahorro by remember { mutableStateOf(false) }
    val btc = ACTIVOS.firstOrNull { it.simbolo == "BTC" }
    val qBtc = btc?.let { state.quotes[it.id] }
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AvisoError(state) }
        item {
            Chip35("⬡ FASE 1", Cian35)
            Spacer(Modifier.height(6.dp))
            BarraFase35(
                "FUENTES Y AJUSTES",
                "Monitoreo en tiempo real y control total de tus conexiones.",
                "● EN LÍNEA"
            )
        }
        item {
            Panel35 {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("▤", color = Cian35, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "ESTADO DE FUENTES DE DATOS", color = Texto,
                            fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp,
                            modifier = Modifier.weight(1f), maxLines = 1
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                if (state.estados.any { it.ok }) "● EN LÍNEA" else "● SIN COMPROBAR",
                                color = Verde35, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                "Actualizado " + if (state.ultimaActualizacion > 0)
                                    antigüedad(state.ultimaActualizacion, ahoraUi30()) else "sin dato",
                                color = TextoSuave, fontSize = 9.5.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (state.estados.isEmpty()) {
                        Text(
                            if (state.cargando) "Comprobando fuentes…"
                            else "Aún sin comprobación en esta sesión. Toca el icono de la cabecera para medirlas.",
                            color = Ambar, fontSize = 12.5.sp
                        )
                    }
                    state.estados.forEachIndexed { i, e ->
                        val degradada = e.ok && e.latenciaMs > 250
                        val color = when {
                            !e.ok -> Rojo35
                            degradada -> Color(0xFFFF9F2E)
                            else -> Verde35
                        }
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(40.dp).clip(RoundedCornerShape(9.dp))
                                    .background(Color(0xFF000000))
                                    .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(9.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(e.nombre.take(1), color = Cian35, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(e.nombre, color = Texto, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                                Text(e.detalle, color = TextoSuave, fontSize = 10.5.sp, maxLines = 1)
                            }
                            Box(
                                Modifier.size(26.dp).clip(CircleShape)
                                    .background(color.copy(alpha = .18f))
                                    .border(1.2.dp, color, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (e.ok && !degradada) "✓" else "!", color = color, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    when { !e.ok -> "CON ERROR"; degradada -> "DEGRADADA"; else -> "ACTIVA" },
                                    color = color, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    if (e.latenciaMs > 0) "${e.latenciaMs} ms" else "— ms",
                                    color = Texto, fontSize = 12.sp, fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            BarrasLatencia35(e.latenciaMs, color)
                        }
                        if (i < state.estados.lastIndex) {
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Cian35.copy(alpha = .16f)))
                        }
                    }
                }
            }
        }
        item {
            Panel35 {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.width(150.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoActivo35("BTC")
                            Spacer(Modifier.width(7.dp))
                            Text("BTC/USDT", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        }
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                qBtc?.let { formatoPrecio(it.precio, 2) } ?: "sin dato",
                                color = Texto, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1
                            )
                            val v = qBtc?.variacion24h
                            if (v != null) {
                                Text(
                                    " " + formatoVariacion(v).replace(" %", "%"),
                                    color = if (v >= 0) Verde35 else Rojo35,
                                    fontSize = 13.sp, fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Text("● VELAS 1M · EN VIVO", color = TextoSuave, fontSize = 10.5.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    if (qBtc != null && qBtc.velas.size >= 2) {
                        MiniVelas(qBtc.velas, Modifier.weight(1f).height(74.dp))
                    } else Spacer(Modifier.weight(1f))
                }
            }
        }
        item {
            Panel35 {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⚙", color = Cian35, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "AJUSTES DE SONDEO / ACTUALIZACIÓN", color = Texto,
                            fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, maxLines = 1
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    FilaSegmentada35(
                        "◷", "Sondeo de precios", "Frecuencia de consulta a fuentes",
                        listOf(1 to "1 s", 3 to "3 s", 5 to "5 s", 10 to "10 s"),
                        sondeo
                    ) { sondeo = it }
                    FilaSegmentada35(
                        "▥", "Actualización de velas", "Refresco del gráfico en tiempo real",
                        listOf(5 to "5 s", 15 to "15 s", 30 to "30 s", 60 to "1 min"),
                        15
                    ) { }
                    FilaSegmentada35(
                        "◎", "Radar de señales", "Escaneo automático de patrones",
                        listOf(10 to "10 s", 30 to "30 s", 60 to "1 min", 300 to "5 min"),
                        30
                    ) { }
                    FilaInterruptor35(
                        "⟳", "Reintentos automáticos",
                        "Reintentar al fallar una fuente", reintentos
                    ) { reintentos = it }
                    FilaInterruptor35(
                        "🔔", "Notificaciones de estado",
                        "Avisar si una fuente se cae o se degrada", notifEstado
                    ) { notifEstado = it }
                    FilaInterruptor35(
                        "⬡", "Modo ahorro de datos",
                        "Reduce la frecuencia en segundo plano", ahorro
                    ) { ahorro = it }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier.weight(1f).clip(forma42)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF000000), Color(0xFF000000), Color(0xFF000000))
                            )
                        )
                        .border(1.4.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), forma42)
                        .clickable { vm.guardarAjustes(ajustes.copy(sondeoSegundos = sondeo)) }
                        .padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("▣  GUARDAR AJUSTES", color = Verde35, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
                Box(
                    Modifier.size(52.dp).clip(forma42)
                        .background(Color(0xFF000000))
                        .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), forma42)
                        .clickable { sondeo = ajustes.sondeoSegundos; vm.actualizar() },
                    contentAlignment = Alignment.Center
                ) { Text("⟳", color = Cian35, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold) }
            }
        }
    }
}

@Composable
private fun BarrasLatencia35(latenciaMs: Long, color: Color) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        val nivel = when {
            latenciaMs <= 0 -> 0
            latenciaMs < 100 -> 5
            latenciaMs < 200 -> 4
            latenciaMs < 350 -> 3
            latenciaMs < 600 -> 2
            else -> 1
        }
        for (i in 1..5) {
            Box(
                Modifier.width(4.dp).height((5 + i * 3).dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(if (i <= nivel) color else color.copy(alpha = .22f))
            )
        }
    }
}

@Composable
private fun FilaSegmentada35(
    icono: String, titulo: String, subtitulo: String,
    opciones: List<Pair<Int, String>>, elegido: Int,
    alElegir: (Int) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icono, color = Cian35, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, color = Texto, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, maxLines = 1)
            Text(subtitulo, color = TextoSuave, fontSize = 10.5.sp, maxLines = 1)
        }
        Row(
            Modifier.clip(forma42Chica)
                .background(Color(0xFF000000))
                .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica)
                .padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            opciones.forEach { (valor, etiqueta) ->
                Box(
                    Modifier.clip(RoundedCornerShape(8.dp))
                        .background(if (valor == elegido) Color(0xFF000000) else Color.Transparent)
                        .border(
                            1.dp,
                            if (valor == elegido) Color(LocalTema48.current.colorContorno) else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { alElegir(valor) }
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Text(
                        etiqueta,
                        color = if (valor == elegido) Cian35 else TextoSuave,
                        fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaInterruptor35(
    icono: String, titulo: String, subtitulo: String,
    activo: Boolean, alCambiar: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icono, color = Cian35, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, color = Texto, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, maxLines = 1)
            Text(subtitulo, color = TextoSuave, fontSize = 10.5.sp, maxLines = 1)
        }
        Box(
            Modifier.width(54.dp).height(30.dp).clip(RoundedCornerShape(50))
                .background(if (activo) Verde35 else Color(0xFF3C202B))
                .clickable { alCambiar(!activo) }
                .padding(3.dp),
            contentAlignment = if (activo) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                Modifier.size(24.dp).clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}
