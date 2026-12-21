package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

internal val Cian39 = Color(0xFFE88434)
internal val Verde39 = Color(0xFF22F05E)
internal val Rojo39 = Color(0xFFFF2E35)
internal val Ambar39 = Color(0xFFFF9F1A)

private fun dinero39(v: Double, dec: Int): String {
    val f = NumberFormat.getCurrencyInstance(Locale("es", "MX"))
    runCatching { f.currency = java.util.Currency.getInstance(Moneda56.codigo) }
    f.maximumFractionDigits = if (v >= 100) 0 else dec
    f.minimumFractionDigits = if (v >= 100) 0 else dec
    return f.format(Moneda56.convertirUsd(v))
}

// SEÑAL DESTACADA IA tal cual la captura de Dujani, para cada
// criptomoneda: selector, entrada/objetivo/stop loss, confianza,
// anillo de precisión, fuerza segmentada y VER ANÁLISIS COMPLETO.
@Composable
fun SenalDestacadaIA39(
    state: UiState,
    activos: List<AssetDef>,
    abrirActivo: (AssetDef) -> Unit,
    irA: (Seccion) -> Unit
) {
    val criptos = activos.filter { it.categoria == Categoria.CRIPTO }
    if (criptos.isEmpty()) return
    // Fase 56: sin seleccion manual, la destacada es la mas fuerte
    // y cambia sola; tocar una criptomoneda la fija y AUTO vuelve.
    var selId by remember { mutableStateOf<String?>(null) }
    val masFuerte = senalMasFuerte56(criptos, state.quotes)?.first
    val def = criptos.firstOrNull { it.id == selId } ?: masFuerte ?: criptos.first()
    val senal = senalIA39(def, state.quotes[def.id])
    val forma = forma42
    Column(
        Modifier.fillMaxWidth()
            .shadow(18.dp, forma, spotColor = Verde39.copy(alpha = .55f))
            .clip(forma)
            .background(Brush.linearGradient(
                listOf(Color(0xF22A180C), Color(0xF21B0D07), Color(0xF200060F)),
                start = Offset(0f, 0f), end = Offset(900f, 700f)))
            .border(1.2.dp, Brush.linearGradient(
                listOf(Cian39, Verde39.copy(alpha = .8f), Cian39.copy(alpha = .3f))), forma)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF2A180C)).border(1.2.dp, Cian39, RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center) {
                Text("IA", color = Cian39, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.width(9.dp))
            Text("SEÑAL DESTACADA IA", color = Cian39, fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Spacer(Modifier.width(9.dp))
            if (senal != null) {
                Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF06281A))
                    .border(1.2.dp, Verde39, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("● CONFIANZA ${senal.confianza}%", color = Verde39,
                        fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }
            }
            Spacer(Modifier.weight(1f))
            Text(if (senal != null) "ACTIVA ●" else "SIN DATO", color = Texto,
                fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
        // Selector: cada criptomoneda.
        Row(Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Box(Modifier.clip(RoundedCornerShape(50))
                .background(if (selId == null) Color(0xFF48231B) else Color(0xFF1B0D07))
                .border(1.2.dp, if (selId == null) Cian39 else Cian39.copy(alpha = .35f), RoundedCornerShape(50))
                .clickable { selId = null }
                .padding(horizontal = 12.dp, vertical = 5.dp)) {
                Text("AUTO · MÁS FUERTE", color = if (selId == null) Cian39 else TextoSuave,
                    fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
            criptos.forEach { c ->
                val sel = c.id == def.id
                Box(Modifier.clip(RoundedCornerShape(50))
                    .background(if (sel) Color(0xFF48231B) else Color(0xFF1B0D07))
                    .border(1.2.dp, if (sel) Cian39 else Cian39.copy(alpha = .35f), RoundedCornerShape(50))
                    .clickable { selId = c.id }
                    .padding(horizontal = 12.dp, vertical = 5.dp)) {
                    Text(c.simbolo, color = if (sel) Cian39 else TextoSuave,
                        fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        if (senal == null) {
            Text("Sin cotización real de ${def.simbolo} todavía; la señal se calcula al llegar el dato, no se inventa.",
                color = TextoSuave, fontSize = 12.sp)
            return@Column
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.width(118.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).shadow(10.dp, CircleShape, spotColor = Ambar39)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFFFFC46B), Ambar39, Color(0xFF8A4B00)))),
                        contentAlignment = Alignment.Center) {
                        Text(def.simbolo.take(1), color = Color.White, fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("${def.simbolo} / USDT", color = Texto, fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        Text(def.nombre, color = TextoSuave, fontSize = 11.sp, maxLines = 1)
                    }
                }
                Spacer(Modifier.height(7.dp))
                val colVar = if (senal.variacion24h >= 0) Verde39 else Rojo39
                Text("%+.2f%% %s".format(senal.variacion24h, if (senal.variacion24h >= 0) "▲" else "▼"),
                    color = colVar, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Text("PRECIO ACTUAL", color = TextoSuave, fontSize = 11.sp)
                Text(dinero39(senal.precioActual, def.decimales), color = Texto,
                    fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    CajaNivel39("ENTRADA", dinero39(senal.entrada, def.decimales), Cian39, Modifier.weight(1f))
                    CajaNivel39("OBJETIVO", dinero39(senal.objetivo, def.decimales), Verde39, Modifier.weight(1f))
                    CajaNivel39("STOP LOSS", dinero39(senal.stopLoss, def.decimales), Rojo39, Modifier.weight(1f))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("FUERZA DE SEÑAL", color = TextoSuave, fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.weight(1f))
                    Text("${senal.fuerza}% ", color = TextoSuave, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    Text(senal.fuerzaEtiqueta, color = Verde39, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(28) { i ->
                        val activa = i < senal.fuerza * 28 / 100
                        Box(Modifier.weight(1f).height(13.dp).clip(RoundedCornerShape(3.dp))
                            .background(if (activa)
                                Brush.verticalGradient(listOf(Color(0xFF7DFFD4), Color(0xFF00C853)))
                                else Brush.verticalGradient(listOf(Color(0xFF3E1F20), Color(0xFF25150C)))))
                    }
                }
            }
            Spacer(Modifier.width(9.dp))
            Box(Modifier.size(86.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val grosor = 11.dp.toPx()
                    drawArc(Color(0xFF3E1F20), 0f, 360f, false,
                        topLeft = Offset(grosor / 2, grosor / 2),
                        size = Size(size.width - grosor, size.height - grosor),
                        style = Stroke(grosor, cap = StrokeCap.Round))
                    drawArc(Brush.sweepGradient(listOf(Verde39, Cian39, Verde39)),
                        -90f, 360f * senal.confianza / 100f, false,
                        topLeft = Offset(grosor / 2, grosor / 2),
                        size = Size(size.width - grosor, size.height - grosor),
                        style = Stroke(grosor, cap = StrokeCap.Round))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${senal.confianza}%", color = Texto, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("PRECISIÓN IA", color = TextoSuave, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(46.dp)
            .shadow(12.dp, formaBiselada(8.dp), spotColor = Verde39)
            .clip(formaBiselada(8.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF3E1F16), Color(0xFF065F46), Color(0xFF3E1F16))))
            .border(1.4.dp, Brush.horizontalGradient(listOf(Cian39, Verde39)), formaBiselada(8.dp))
            .clickable { abrirActivo(def) },
            contentAlignment = Alignment.Center) {
            Text("VER ANÁLISIS COMPLETO  →  ✦", color = Texto, fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold)
        }
        Text("NIVELES CALCULADOS DESDE PRECIO, TENDENCIA Y VOLATILIDAD REALES; NO ES RECOMENDACIÓN DE COMPRA O VENTA.",
            color = TextoSuave, fontSize = 10.sp)
    }
}

@Composable
private fun CajaNivel39(etiqueta: String, valor: String, color: Color, modifier: Modifier) {
    Column(modifier.clip(forma42Chica).background(Color(0xFF1B0D07))
        .border(1.2.dp, color.copy(alpha = .8f), forma42Chica)
        .padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(etiqueta, color = TextoSuave, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        Spacer(Modifier.height(5.dp))
        Text(valor, color = color, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
    }
}
