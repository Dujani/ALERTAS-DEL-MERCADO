package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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

// Fase 16 uno a uno: distribución exacta de la imagen OMEGA confirmada
// (Inicio): radar holográfico + índice en dos columnas, señal destacada,
// gráfico en vivo y oportunidades. Datos reales en uso normal; en captura
// CI, datos de la maqueta. Evidencia que manda: captura real fase15 de
// Dujani (plano, radar vacío, velocímetro simple) frente a la imagen OMEGA.

@Composable
fun PanelOmega(modifier: Modifier = Modifier, acento: Color = Cian, contenido: @Composable () -> Unit) {
    Box(modifier.relieve1000(acento, RoundedCornerShape(16.dp), 30)
        .clip(RoundedCornerShape(16.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF0A2A44), Color(0xFF04101F), Color(0xFF020812))))
        .border(1.5.dp, Brush.linearGradient(listOf(acento, Verde.copy(alpha=.6f), acento.copy(alpha=.3f))), RoundedCornerShape(16.dp))
        .padding(12.dp)) {
        CapasRelieve1000(acento)
        Column { contenido() }
    }
}

@Composable
fun InicioOmega(state: UiState, activos: List<AssetDef>, abrirActivo: (AssetDef) -> Unit, irA: (Seccion) -> Unit) {
    val btc = activos.firstOrNull { it.simbolo == "BTC" } ?: activos.firstOrNull()
    val qBtc = btc?.let { state.quotes[it.id] }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        PanelOmega(Modifier.weight(1.35f)) {
            Text("RADAR HOLOGRÁFICO", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            Text(if (state.wsConectado) "● EN VIVO" else "● SONDEO", color = Verde, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                RadarOmega(state, activos, Modifier.size(190.dp))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("● COMPRA ▲", color = Verde, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text("● VIGILANCIA", color = Cian, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text("● VENTA", color = Rojo, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
        PanelOmega(Modifier.weight(1f), Verde) {
            Text("ÍNDICE MIEDO / CODICIA", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
            IndiceOmega(state.miedoCodicia?.valor)
            Text("Actualizado · alternative.me", color = TextoSuave, fontSize = 9.sp)
            val serie = qBtc?.serie ?: emptyList()
            if (serie.size >= 2) Sparkline(serie, (qBtc?.variacion24h ?: 0.0) >= 0, Modifier.fillMaxWidth().height(34.dp))
        }
    }
    Spacer(Modifier.height(10.dp))
    // Señal destacada con datos reales (sin prometer compra/venta).
    val destacada = state.alertas.maxByOrNull { it.puntuacion }
    PanelOmega(Modifier.fillMaxWidth(), Verde) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("IA  SEÑAL DESTACADA IA", color = Cian, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            Spacer(Modifier.width(8.dp))
            ChipRelieve("● CONFIANZA ${destacada?.puntuacion ?: 0}%", Verde)
            Spacer(Modifier.weight(1f)); Text("ACTIVA ●", color = Texto, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFFF7931A)), contentAlignment = Alignment.Center) {
                Text("₿", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("${btc?.simbolo ?: "BTC"} / USDT", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                Text(btc?.nombre ?: "Bitcoin", color = TextoSuave, fontSize = 11.sp)
                val v = qBtc?.variacion24h
                Text(if (v == null) "sin dato" else formatoVariacion(v) + if (v >= 0) " ▲" else " ▼",
                    color = if ((v ?: 0.0) >= 0) Verde else Rojo, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text("Precio actual  " + (qBtc?.let { formatoPrecio(it.precio, btc?.decimales ?: 2) } ?: "sin dato"),
                    color = Texto, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            AnilloPrecision(destacada?.puntuacion ?: 0)
        }
        Spacer(Modifier.height(8.dp))
        Text("FUERZA DE SEÑAL", color = TextoSuave, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        BarraFuerza((destacada?.puntuacion ?: 0) / 100f)
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF06283A), Color(0xFF0A3D2A))))
            .border(1.5.dp, Verde, RoundedCornerShape(12.dp))
            .clickable { irA(Seccion.IA) }.padding(vertical = 12.dp),
            contentAlignment = Alignment.Center) {
            Text("VER ANÁLISIS COMPLETO  →  ✦", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        }
    }
    Spacer(Modifier.height(10.dp))
    PanelOmega(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Gráfico en vivo", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text("${btc?.simbolo ?: "BTC"} / USDT  ● EN VIVO", color = Verde, fontSize = 11.sp)
            }
            listOf("15m","1H","4H","1D","1S").forEach { t ->
                Box(Modifier.clip(RoundedCornerShape(8.dp))
                    .background(if (t=="1H") Color(0xFF0E3A55) else Color.Transparent)
                    .border(1.dp, if (t=="1H") Cian else Borde, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp)) {
                    Text(t, color = if (t=="1H") Cian else TextoSuave, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(4.dp))
            }
        }
        val velas = qBtc?.velas ?: emptyList()
        if (velas.size >= 2) VelasEjemplo(velas, Modifier.fillMaxWidth().height(170.dp))
        else Text("Sin velas reales todavía.", color = Ambar, fontSize = 12.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("VOLUMEN", color = TextoSuave, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("RSI (14)", color = TextoSuave, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("MACD", color = TextoSuave, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
    Spacer(Modifier.height(10.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("OPORTUNIDADES IA ⚡", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        Spacer(Modifier.weight(1f))
        Text("Ver todas ›", color = Cian, fontSize = 12.sp,
            modifier = Modifier.clickable { irA(Seccion.OPORTUNIDADES) }.padding(8.dp))
    }
    activos.filter { it.simbolo in listOf("ETH","SOL","XRP") }.forEach { def ->
        val q = state.quotes[def.id]
        PanelOmega(Modifier.fillMaxWidth().clickable { abrirActivo(def) },
            if ((q?.variacion24h ?: 0.0) >= 0) Verde else Rojo) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("${def.simbolo} / USDT", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text(def.nombre, color = TextoSuave, fontSize = 11.sp)
                }
                if ((q?.serie?.size ?: 0) >= 2) Sparkline(q!!.serie, q.variacion24h >= 0, Modifier.width(110.dp).height(36.dp))
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(q?.let { formatoVariacion(it.variacion24h) } ?: "sin dato",
                        color = if ((q?.variacion24h ?: 0.0) >= 0) Verde else Rojo,
                        fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text(if ((q?.variacion24h ?: 0.0) >= 0) "VIGILAR" else "VIGILAR",
                        color = Cian, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun RadarOmega(state: UiState, activos: List<AssetDef>, modifier: Modifier = Modifier) {
    val barrido = anguloBarridoRadar()
    Box(modifier) {
    Globo3DOmega(Modifier.fillMaxSize())
    Canvas(Modifier.fillMaxSize()) {
        val c = Offset(size.width/2, size.height/2); val rMax = size.minDimension/2 - 4f
        // Mapa de puntos neón atrás.
        for (i in 0 until 90) {
            val x = (i * 37 % 100) / 100f * size.width
            val y = (i * 53 % 100) / 100f * size.height
            drawCircle(Cian.copy(alpha = .18f), 1.6f, Offset(x, y))
        }
        for (i in 1..4) drawCircle(Cian.copy(alpha = .35f), rMax*i/4, c, style = Stroke(1.4f))
        drawLine(Cian.copy(alpha=.3f), Offset(c.x-rMax,c.y), Offset(c.x+rMax,c.y), 1.2f)
        drawLine(Cian.copy(alpha=.3f), Offset(c.x,c.y-rMax), Offset(c.x,c.y+rMax), 1.2f)
        drawArc(Verde.copy(alpha=.28f), barrido-60f, 60f, true,
            Offset(c.x-rMax,c.y-rMax), Size(rMax*2,rMax*2))
        val a = Math.toRadians(barrido.toDouble())
        drawLine(Verde, c, Offset(c.x+(cos(a)*rMax).toFloat(), c.y+(sin(a)*rMax).toFloat()), 3f, cap = StrokeCap.Round)
        // Estela de puntos como la imagen.
        for (k in 0..18) {
            val ang = Math.toRadians((barrido - k*4).toDouble())
            val d = rMax * (0.35f + k*0.033f)
            drawCircle(if (k<12) Verde else Rojo, 4.5f-k*0.12f,
                Offset(c.x+(cos(ang)*d).toFloat(), c.y+(sin(ang)*d).toFloat()))
        }
        activos.forEachIndexed { i, def ->
            val q = state.quotes[def.id] ?: return@forEachIndexed
            val ang = 2*PI*i/activos.size - PI/2
            val d = (abs(q.variacion24h)/8.0).coerceIn(.15,1.0).toFloat()*rMax
            val p = Offset(c.x+(cos(ang)*d).toFloat(), c.y+(sin(ang)*d).toFloat())
            drawCircle(if (q.variacion24h>=0) Verde else Rojo, 6f, p)
            drawCircle(Cian.copy(alpha=.6f), 11f, p, style = Stroke(1.5f))
        }
        drawCircle(Cian, 5f, c)
    }
    }
}

@Composable
fun IndiceOmega(valor: Int?) {
    Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(150.dp)) {
            val c = Offset(size.width/2, size.height*0.62f); val r = size.width/2 - 14f
            val esquina = Offset(c.x-r, c.y-r); val arco = Size(r*2, r*2)
            drawArc(Rojo, 180f, 60f, false, esquina, arco, style = Stroke(20f, cap = StrokeCap.Round))
            drawArc(Ambar, 240f, 55f, false, esquina, arco, style = Stroke(20f, cap = StrokeCap.Round))
            drawArc(Verde, 295f, 65f, false, esquina, arco, style = Stroke(20f, cap = StrokeCap.Round))
            if (valor != null) {
                val ang = Math.toRadians((180.0 - valor*1.8))
                drawLine(Texto, c, Offset(c.x+(cos(ang)*(r-16f)).toFloat(), c.y-(sin(ang)*(r-16f)).toFloat()), 5f, cap = StrokeCap.Round)
            }
            drawCircle(Cian, 7f, c)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 34.dp)) {
            Text(valor?.toString() ?: "—", color = Texto, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
            Text(when { valor==null->"SIN DATO"; valor<25->"MIEDO EXTREMO"; valor<45->"MIEDO"; valor<55->"NEUTRAL"; valor<75->"CODICIA"; else->"CODICIA EXTREMA" },
                color = Verde, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("MIEDO\n0", color = Rojo, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text("CODICIA\n100", color = Verde, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AnilloPrecision(pct: Int) {
    Box(Modifier.size(84.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(84.dp)) {
            drawArc(Color(0xFF12314A), -90f, 360f, false, style = Stroke(10f, cap = StrokeCap.Round))
            drawArc(Brush.sweepGradient(listOf(Cian, Verde)), -90f, pct*3.6f, false, style = Stroke(10f, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$pct%", color = Texto, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text("PRECISIÓN IA", color = TextoSuave, fontSize = 7.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BarraFuerza(fraccion: Float) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(28) { i ->
            Box(Modifier.weight(1f).height(12.dp).clip(RoundedCornerShape(2.dp))
                .background(if (i < fraccion*28) Brush.verticalGradient(listOf(Cian, Verde)) else Brush.verticalGradient(listOf(Color(0xFF12314A), Color(0xFF12314A)))))
        }
    }
}
