package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

// Fase 37: fase02 una por una desde cero, organizacion tal cual la
// imagen, modulo real integrado en su sitio, relieve/colores fase36.
private val Cian37 = Color(0xFFE88434)
private val Verde37 = Color(0xFF22F05E)
private val Rojo37 = Color(0xFFFF2E35)
private val Ambar37 = Color(0xFFFFC02E)
private val Naranja37 = Color(0xFFFF7A00)
private val Azul37 = Color(0xFFE88434)

fun colorNivel37(n: NivelAlerta): Color = when (n) {
    NivelAlerta.INFORMATIVO -> Azul37
    NivelAlerta.BAJO -> Verde37
    NivelAlerta.MODERADO -> Ambar37
    NivelAlerta.ALTO -> Naranja37
    NivelAlerta.CRITICO -> Rojo37
}

@Composable
fun Panel37(modifier: Modifier = Modifier, acento: Color = Cian37, contenido: @Composable () -> Unit) {
    val forma = forma42
    Box(
        modifier.fillMaxWidth()
            .shadow(22.dp, forma, ambientColor = Color.Black, spotColor = acento.copy(alpha = .8f))
            .hazeEffect(estadoHazeOmega) {
                blurRadius = 26.dp; noiseFactor = 0.10f
                backgroundColor = Color(0x8C1F1209)
                tints = listOf(HazeTint(acento.copy(alpha = 0.20f)), HazeTint(Verde37.copy(alpha = 0.08f)))
            }
            .relieve1000(acento, forma, elevacion = 30)
            .clip(forma)
            .background(Brush.linearGradient(listOf(Color(0xCC4F2721), Color(0xB31F1209), Color(0xE6160B04)), start = androidx.compose.ui.geometry.Offset(0f, 0f), end = androidx.compose.ui.geometry.Offset(900f, 900f)))
            .border(1.8.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = .85f), acento, Verde37.copy(alpha = .85f), acento.copy(alpha = .35f))), forma)
    ) {
        FondoShaderOmega(forma, acento)
        CapasRelieve1000(acento)
        Box(Modifier.matchParentSize().padding(3.dp).border(1.dp, acento.copy(alpha = .28f), forma42))
        Box(Modifier.align(Alignment.TopCenter).fillMaxWidth(.72f).height(2.dp)
            .background(Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = .9f), acento, Color.Transparent))))
        Box(Modifier.padding(horizontal = 11.dp, vertical = 8.dp)) { contenido() }
    }
}

@Composable
private fun Chip37(texto: String, color: Color) {
    Box(
        Modifier.shadow(8.dp, RoundedCornerShape(50), spotColor = color)
            .clip(RoundedCornerShape(50))
            .background(Brush.verticalGradient(listOf(color.copy(alpha = .34f), color.copy(alpha = .1f), Color(0xFF160B04))))
            .border(1.2.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = .6f), color)), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) { Text(texto, color = color, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1) }
}

@Composable
private fun Encabezado37(fase: String, tituloA: String, tituloB: String, subtitulo: String, chip: String) {
    Column {
        Chip37("⬡ $fase", Cian37)
        Spacer(Modifier.height(8.dp))
        Text(tituloA, color = Texto, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        Text(tituloB, color = Cian37, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        Text(subtitulo, color = TextoSuave, fontSize = 13.sp)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.width(90.dp).height(2.dp).background(Brush.horizontalGradient(listOf(Cian37, Verde37))))
        Spacer(Modifier.height(6.dp))
        Chip37(chip, Verde37)
    }
}

@Composable
private fun Anillo37(puntuacion: Int, color: Color, tam: Int = 72) {
    Box(Modifier.size(tam.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val t = 7.dp.toPx()
            drawArc(color.copy(alpha = .18f), 135f, 270f, false, Offset(t / 2, t / 2), Size(size.width - t, size.height - t), style = Stroke(t, cap = StrokeCap.Round))
            drawArc(color, 135f, 270f * puntuacion.coerceIn(0, 100) / 100f, false, Offset(t / 2, t / 2), Size(size.width - t, size.height - t), style = Stroke(t, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$puntuacion", color = Texto, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text("PUNTUACIÓN", color = TextoSuave, fontSize = 7.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CentroAlertas37(state: UiState, alTocar: (AlertaEntity) -> Unit) {
    val hoy = state.alertas.count { System.currentTimeMillis() - it.disparadaEn < 24 * 3600_000L }
    val criticas = state.alertas.count { it.nivel == NivelAlerta.CRITICO.name }
    val alcistas = state.alertas.count { it.variacion24h >= 0 }
    val puntuacion = state.alertas.maxOfOrNull { it.puntuacion } ?: 0
    var filtro by remember { mutableStateOf<NivelAlerta?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Encabezado37("FASE 2 · ALERTAS", "Centro de", "Alertas",
            "Niveles, puntuación y alertas activas\nen tiempo real.", "● IA ACTIVA")
        Panel37 {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⬡ NIVELES DE ALERTA", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Chip37("5 NIVELES", Cian37)
                }
                Spacer(Modifier.height(6.dp))
                listOf(
                    Triple(NivelAlerta.INFORMATIVO, "ⓘ", "Solo información"),
                    Triple(NivelAlerta.BAJO, "∿", "Movimiento leve"),
                    Triple(NivelAlerta.MODERADO, "⚠", "Vigilar el activo"),
                    Triple(NivelAlerta.ALTO, "»", "Señal relevante"),
                    Triple(NivelAlerta.CRITICO, "⚠", "Acción inmediata")
                ).forEach { (nivel, icono, detalle) ->
                    val color = colorNivel37(nivel)
                    Row(
                        Modifier.fillMaxWidth().clickable { filtro = if (filtro == nivel) null else nivel }
                            .padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(color))
                        Spacer(Modifier.width(10.dp))
                        Text(icono, color = color, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.width(10.dp))
                        Text(nivel.etiqueta, color = color, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(detalle, color = TextoSuave, fontSize = 12.sp)
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Cian37.copy(alpha = .14f)))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1.15f)) {
                Panel37 {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(Modifier.fillMaxWidth()) {
                            Text("◔ PUNTUACIÓN DE ALERTA", color = Texto, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f), maxLines = 1)
                            Text("0 — 100", color = TextoSuave, fontSize = 10.sp)
                        }
                        Anillo37(puntuacion, colorNivel37(NivelAlerta.de(puntuacion)), 118)
                        Text("ACTUAL", color = TextoSuave, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("Mide la fuerza y probabilidad\nde la señal según IA.", color = TextoSuave, fontSize = 11.sp)
                    }
                }
            }
            Box(Modifier.weight(1f)) {
                Panel37 {
                    Column {
                        Text("▥ RESUMEN", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        Spacer(Modifier.height(10.dp))
                        Row {
                            DatoResumen37("🔔", "$hoy", "ALERTAS HOY", Cian37, Modifier.weight(1f))
                            DatoResumen37("⚠", "$criticas", "CRÍTICAS", Rojo37, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(12.dp))
                        Row {
                            DatoResumen37("↑", "$alcistas", "ALCISTAS", Verde37, Modifier.weight(1f))
                            DatoResumen37("↓", "${state.alertas.size - alcistas}", "BAJISTAS", Rojo37, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ALERTAS ACTIVAS", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(9.dp).clip(CircleShape).background(Verde37))
            Spacer(Modifier.weight(1f))
            Box(Modifier.clickable { filtro = null }) { Chip37("▽ ${filtro?.etiqueta ?: "Todas"}  ⌄", Cian37) }
        }
        val visibles = state.alertas.filter { filtro == null || it.nivel == filtro?.name }
        if (visibles.isEmpty()) {
            Panel37 { Text("NINGUNA ALERTA DISPARADA TODAVÍA CON ESTE FILTRO. LAS REGLAS SE EVALÚAN AL ABRIR Y CADA 15 MINUTOS CON CONEXIÓN.", color = TextoSuave, fontSize = 13.sp) }
        }
        visibles.forEach { alerta -> TarjetaAlerta37(state, alerta) { alTocar(alerta) } }
    }
}

@Composable
private fun DatoResumen37(icono: String, valor: String, etiqueta: String, color: Color, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icono, color = color, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        Text(valor, color = Texto, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text(etiqueta, color = TextoSuave, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
fun TarjetaAlerta37(state: UiState, alerta: AlertaEntity, alTocar: () -> Unit) {
    val nivel = NivelAlerta.entries.firstOrNull { it.name == alerta.nivel } ?: NivelAlerta.de(alerta.puntuacion)
    val color = colorNivel37(nivel)
    val def = (ACTIVOS + state.ajustes.seguidosExtraDefs()).firstOrNull { it.id == alerta.assetId }
    val quote = state.quotes[alerta.assetId]
    Panel37(Modifier.clickable { alTocar() }, acento = color) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoActivo37(def?.simbolo ?: alerta.assetId.uppercase())
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text((def?.simbolo ?: alerta.assetId.uppercase()) + "/USDT", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, maxLines = 1)
                    Text(def?.nombre ?: alerta.assetId, color = TextoSuave, fontSize = 11.sp, maxLines = 1)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(formatoPrecio(alerta.precio, def?.decimales ?: 2), color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, maxLines = 1)
                        Spacer(Modifier.width(6.dp))
                        Text(formatoVariacion(alerta.variacion24h) + if (alerta.variacion24h >= 0) " ▲" else " ▼",
                            color = if (alerta.variacion24h >= 0) Verde37 else Rojo37, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Chip37(nivel.etiqueta.uppercase(), color)
                    if (quote != null && quote.velas.size >= 2) MiniVelas(quote.velas, Modifier.width(96.dp).height(38.dp))
                }
                Spacer(Modifier.width(8.dp))
                Anillo37(alerta.puntuacion, color, 70)
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("⌁ " + alerta.descripcion, color = TextoSuave, fontSize = 12.sp, modifier = Modifier.weight(1f), maxLines = 1)
                Text("◷ " + antigüedad(alerta.disparadaEn, ahoraUi30()), color = TextoSuave, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun IconoActivo37(simbolo: String) {
    val (fondo, texto, ct) = when (simbolo) {
        "BTC" -> Triple(Color(0xFFF7931A), "₿", Color.White)
        "ETH" -> Triple(Color(0xFFE88434), "◆", Color.White)
        "SOL" -> Triple(Color(0xFF3E1A24), "≡", Verde37)
        "XRP" -> Triple(Color(0xFF101820), "✕", Color.White)
        "ORO" -> Triple(Color(0xFFB8860B), "▬", Color(0xFFFFE9A8))
        "NASDAQ" -> Triple(Color(0xFF4D1A19), "N", Color.White)
        else -> Triple(Color(0xFF48241E), simbolo.take(1), Texto)
    }
    Box(
        Modifier.size(44.dp).shadow(10.dp, CircleShape, spotColor = fondo).clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color.White.copy(alpha = .45f), fondo, fondo.copy(alpha = .45f))))
            .border(1.3.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = .7f), fondo)), CircleShape),
        contentAlignment = Alignment.Center
    ) { Text(texto, color = ct, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold) }
}

// ---------- fase02-reglas ----------
@Composable
fun Reglas37(state: UiState, vm: CryptoViewModel, nueva: () -> Unit, editar: (Regla) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Encabezado37("FASE 2", "REGLAS", "", "Configura las condiciones para generar\nalertas en cualquier activo.", "● ${state.reglas.count { it.activa }} ACTIVAS")
        val btc = state.quotes["btc"]
        Panel37 {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("BTC/USDT", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        val v = btc?.variacion24h
                        Text(if (v == null) "sin dato" else formatoVariacion(v), color = if ((v ?: 0.0) >= 0) Verde37 else Rojo37, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(btc?.let { formatoPrecio(it.precio, 0) } ?: "—", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Text("USDT", color = TextoSuave, fontSize = 10.sp)
                    }
                }
                if (btc != null && btc.velas.size >= 2) MiniVelas(btc.velas, Modifier.fillMaxWidth().height(72.dp))
            }
        }
        BloqueRegla37("🏷", "Reglas de precio", "Actúa cuando el precio alcance un nivel",
            state.reglas.filter { it.tipo == TipoRegla.PRECIO }, state, vm, editar)
        BloqueRegla37("↗", "Reglas de variación", "Alerta por movimiento en una ventana de tiempo",
            state.reglas.filter { it.tipo == TipoRegla.VAR_1H || it.tipo == TipoRegla.VAR_24H }, state, vm, editar)
        BloqueRegla37("▥", "Reglas de volumen", "Filtra por actividad del mercado",
            state.reglas.filter { it.tipo == TipoRegla.VOLUMEN }, state, vm, editar)
        Panel37 {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("◷", color = Cian37, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("ENFRIAMIENTO ENTRE ALERTAS", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text("EVITA ALERTAS REPETIDAS Y RUIDO", color = TextoSuave, fontSize = 12.sp)
                    }
                    Chip37("● ACTIVO", Verde37)
                }
                val enf = state.reglas.map { it.enfriamientoMin }
                Spacer(Modifier.height(8.dp))
                Text("Enfriamiento global: ${enf.minOrNull() ?: 15} min · Por activo: ${enf.maxOrNull() ?: 30} min", color = Texto, fontSize = 13.sp)
                Text("MISMA SEÑAL NO SE REPITE HASTA CUMPLIR EL TIEMPO", color = TextoSuave, fontSize = 11.sp)
            }
        }
        Box(
            Modifier.fillMaxWidth().clip(forma42)
                .background(Brush.horizontalGradient(listOf(Color(0xFF412416), Color(0xFF0B5C2E))))
                .border(1.4.dp, Verde37, forma42)
                .clickable { nueva() }.padding(vertical = 15.dp),
            contentAlignment = Alignment.Center
        ) { Text("🛡  GUARDAR REGLAS", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp) }
        Text("«GUARDAR REGLAS» CREA UNA REGLA NUEVA; CADA REGLA EXISTENTE SE ACTIVA, EDITA O BORRA EN SU BLOQUE.", color = TextoSuave, fontSize = 11.sp)
    }
}

@Composable
private fun BloqueRegla37(icono: String, titulo: String, subtitulo: String, reglas: List<Regla>, state: UiState, vm: CryptoViewModel, editar: (Regla) -> Unit) {
    var aEliminar59 by remember { mutableStateOf<Regla?>(null) }
    Panel37 {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(icono, color = Cian37, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(titulo, color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text(subtitulo, color = TextoSuave, fontSize = 12.sp)
                }
                Switch(checked = reglas.any { it.activa }, onCheckedChange = { v -> reglas.forEach { vm.guardarRegla(it.copy(activa = v)) } },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Verde37))
            }
            if (reglas.isEmpty()) {
                Text("SIN REGLAS DE ESTE TIPO TODAVÍA. CREA UNA CON «GUARDAR REGLAS».", color = TextoSuave, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
            }
            reglas.forEach { regla ->
                val def = (ACTIVOS + state.ajustes.seguidosExtraDefs()).firstOrNull { it.id == regla.assetId }
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (def != null) regla.descripcion(def) else regla.assetId, color = Texto, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Enfriamiento ${regla.enfriamientoMin} min" + (regla.ultimaDisparadaEn?.let { " · última ${formatoHora(it)}" } ?: " · nunca disparada"),
                            color = TextoSuave, fontSize = 11.sp)
                    }
                    Text("✎", color = Cian37, fontSize = 18.sp, modifier = Modifier.clickable { editar(regla) }.padding(8.dp))
                    Text("🗑", color = Rojo37, fontSize = 16.sp, modifier = Modifier.clickable { aEliminar59 = regla }.padding(8.dp))
                }
            }
        }
    }
    aEliminar59?.let { r ->
        val def = (ACTIVOS + state.ajustes.seguidosExtraDefs())
            .firstOrNull { it.id == r.assetId }
        ConfirmacionEliminar59(
            descripcion = if (def != null) r.descripcion(def) else r.assetId,
            alCancelar = { aEliminar59 = null },
            alConfirmar = { vm.borrarRegla(r.id); aEliminar59 = null })
    }
}

// ---------- fase02-detalle-alerta + seguimiento ----------
@Composable
fun DetalleAlerta37(state: UiState, alerta: AlertaEntity, alVolver: () -> Unit) {
    var seguimiento by remember { mutableStateOf(false) }
    if (seguimiento) { Seguimiento37(state, alerta) { seguimiento = false }; return }
    val def = (ACTIVOS + state.ajustes.seguidosExtraDefs()).firstOrNull { it.id == alerta.assetId }
    val quote = state.quotes[alerta.assetId]
    val desglose = Desglose.decodificar(alerta.desglose)
    val alcista = alerta.variacion24h >= 0
    LazyColumn(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("‹", color = Cian37, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.clickable { alVolver() }.padding(horizontal = 8.dp))
                Chip37("● FASE 2 · DETALLE DE ALERTA", Cian37)
            }
        }
        item {
            Panel37(acento = if (alcista) Verde37 else Rojo37) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoActivo37(def?.simbolo ?: alerta.assetId.uppercase())
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text((def?.simbolo ?: alerta.assetId.uppercase()) + "/USDT", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                                Spacer(Modifier.width(8.dp))
                                Chip37(if (alcista) "▲ ALCISTA" else "▼ BAJISTA", if (alcista) Verde37 else Rojo37)
                            }
                            Text((def?.nombre ?: alerta.assetId) + " · " + alerta.fuente, color = TextoSuave, fontSize = 12.sp)
                        }
                        Anillo37(alerta.puntuacion, Verde37, 92)
                    }
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(formatoPrecio(alerta.precio, def?.decimales ?: 2), color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp)
                        Text(" USD  ", color = TextoSuave, fontSize = 13.sp)
                        Text(formatoVariacion(alerta.variacion24h), color = if (alcista) Verde37 else Rojo37, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }
                    Text("◷ " + antigüedad(alerta.disparadaEn, ahoraUi30()) + " · " + formatoHora(alerta.disparadaEn), color = TextoSuave, fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Dato37("Entrada", formatoPrecio(alerta.precio, 2), Cian37)
                        Dato37("Objetivo 1", formatoPrecio(alerta.precio * if (alcista) 1.02 else 0.98, 2), Verde37)
                        Dato37("Objetivo 2", formatoPrecio(alerta.precio * if (alcista) 1.045 else 0.955, 2), Verde37)
                        Dato37("Stop Loss", formatoPrecio(alerta.precio * if (alcista) 0.97 else 1.03, 2), Rojo37)
                    }
                    Text("OBJETIVOS Y STOP CALCULADOS DESDE EL PRECIO DE LA ALERTA; NO SON RECOMENDACIÓN.", color = TextoSuave, fontSize = 10.sp)
                }
            }
        }
        item {
            Panel37 {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("▥ GRÁFICO", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                        Chip37("Velas · 15m ⌄", Cian37)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                        listOf("15m", "1H", "4H", "1D", "1S").forEachIndexed { i, t ->
                            if (i == 0) Chip37(t, Cian37) else Text(t, color = TextoSuave, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                    if (quote != null && quote.velas.size >= 2) {
                        MiniVelas(quote.velas, Modifier.fillMaxWidth().height(170.dp))
                        Text("VOLUMEN " + (quote.volumenRatio?.let { String.format(Locale.US, "%.2f× media", it) } ?: "sin dato"), color = TextoSuave, fontSize = 11.sp)
                    } else Text("SIN VELAS DE LA FUENTE TODAVÍA.", color = TextoSuave, fontSize = 12.sp)
                }
            }
        }
        item {
            Panel37 {
                Column {
                    Row {
                        Text("▤ EVIDENCIAS", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                        Text("VER TODAS ›", color = Cian37, fontSize = 12.sp)
                    }
                    val notas = desglose.notas.ifEmpty { listOf(alerta.descripcion) }
                    notas.forEachIndexed { i, nota ->
                        Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(listOf("▥", "∿", "◔", "🔗")[i % 4], color = Verde37, fontSize = 18.sp)
                            Spacer(Modifier.width(10.dp))
                            Text(nota, color = Texto, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Chip37("+${listOf(desglose.magnitud, desglose.volumen, desglose.amplitud, desglose.frescura).getOrElse(i) { 0.0 }.toInt()} pts", Verde37)
                        }
                    }
                }
            }
        }
        item {
            Panel37 {
                Column {
                    Row {
                        Text("◔ DESGLOSE DE PUNTUACIÓN", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                        Text("0 — 100", color = TextoSuave, fontSize = 11.sp)
                    }
                    Barra37("Tendencia", desglose.magnitud / 40 * 100)
                    Barra37("Volumen", desglose.volumen / 25 * 100)
                    Barra37("Momentum (RSI/MACD)", desglose.amplitud / 20 * 100)
                    Barra37("Frescura del dato", desglose.frescura / 15 * 100)
                    Spacer(Modifier.height(8.dp))
                    Box(Modifier.fillMaxWidth().clip(forma42Chica).background(Verde37.copy(alpha = .12f))
                        .border(1.dp, Verde37, forma42Chica).padding(10.dp), contentAlignment = Alignment.Center) {
                        Text("🛡 Señal válida · Puntuación ${alerta.puntuacion}%", color = Texto, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(Modifier.fillMaxWidth().clip(forma42)
                        .background(Brush.horizontalGradient(listOf(Color(0xFF412416), Color(0xFF0B5C2E))))
                        .border(1.2.dp, Cian37, forma42)
                        .clickable { seguimiento = true }.padding(vertical = 13.dp), contentAlignment = Alignment.Center) {
                        Text("VER SEGUIMIENTO ›", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun Dato37(etiqueta: String, valor: String, color: Color) {
    Column {
        Text(etiqueta, color = TextoSuave, fontSize = 11.sp)
        Text(valor, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, maxLines = 1)
    }
}

@Composable
private fun Barra37(etiqueta: String, valor: Double) {
    Row(Modifier.padding(top = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(etiqueta, color = TextoSuave, fontSize = 12.sp, modifier = Modifier.width(140.dp), maxLines = 1)
        Box(Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(50)).background(Color(0xFF48241E))) {
            Box(Modifier.fillMaxWidth((valor / 100).toFloat().coerceIn(0f, 1f)).height(7.dp).clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(Cian37, Verde37))))
        }
        Spacer(Modifier.width(8.dp))
        Text("${valor.toInt().coerceIn(0, 100)}/100", color = Texto, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun Seguimiento37(state: UiState, alerta: AlertaEntity, alVolver: () -> Unit) {
    val def = (ACTIVOS + state.ajustes.seguidosExtraDefs()).firstOrNull { it.id == alerta.assetId }
    val quote = state.quotes[alerta.assetId]
    val hitos = state.seguimientos.filter { it.alertaId == alerta.id }.sortedBy { it.minutosObjetivo }
    val ahora = ahoraUi30()
    val rentabilidad = quote?.let { (it.precio / alerta.precio - 1) * 100 }
    val maximo = hitos.mapNotNull { it.variacionDesdeAlerta }.maxOrNull()
    LazyColumn(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("‹", color = Cian37, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.clickable { alVolver() }.padding(horizontal = 8.dp))
                Chip37("PANTALLA 4", Cian37)
            }
            Spacer(Modifier.height(6.dp))
            Row {
                Text("FASE 2 · ", color = Texto, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Text("SEGUIMIENTO", color = Cian37, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text("RENDIMIENTO DE LA ALERTA TRAS SU EMISIÓN", color = TextoSuave, fontSize = 13.sp)
        }
        item {
            Panel37(acento = Verde37) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoActivo37(def?.simbolo ?: alerta.assetId.uppercase())
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text((def?.simbolo ?: alerta.assetId.uppercase()) + "/USDT", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                            Text("TEMPORALIDAD 15M · CRIPTO", color = TextoSuave, fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Chip37(if (alerta.variacion24h >= 0) "▲ LONG" else "▼ SHORT", if (alerta.variacion24h >= 0) Verde37 else Rojo37)
                            Text("Confianza ${alerta.puntuacion}%", color = TextoSuave, fontSize = 11.sp)
                        }
                    }
                    if (quote != null && quote.velas.size >= 2) MiniVelas(quote.velas, Modifier.fillMaxWidth().height(110.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Dato37("PRECIO ENTRADA", formatoPrecio(alerta.precio, 2), Texto)
                        Dato37("HORA SEÑAL", formatoHora(alerta.disparadaEn), Texto)
                        Dato37("ESTADO", "● EN SEGUIMIENTO", Verde37)
                    }
                }
            }
        }
        item {
            Panel37 {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Dato37("RENTABILIDAD ACTUAL", rentabilidad?.let { formatoVariacion(it) } ?: "sin dato", Verde37)
                    Dato37("MÁXIMO ALCANZADO", maximo?.let { formatoVariacion(it) } ?: "sin dato", Texto)
                    Dato37("ÚLTIMA ACTUALIZACIÓN", antigüedad(alerta.datoEn, ahora), Texto)
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("▎LÍNEA DE TIEMPO", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                Chip37("${hitos.size} HITOS", Cian37)
            }
        }
        if (hitos.isEmpty()) item { Panel37 { Text("SIN SEGUIMIENTO PROGRAMADO PARA ESTA ALERTA.", color = TextoSuave, fontSize = 13.sp) } }
        items(hitos) { hito ->
            val estado = estadoHito37(hito, ahora)
            val color = when (estado) { "COMPLETADO" -> Verde37; "EN CURSO" -> Cian37; else -> TextoSuave }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(34.dp).clip(CircleShape).background(color.copy(alpha = .15f)).border(1.4.dp, color, CircleShape),
                    contentAlignment = Alignment.Center) {
                    Text(if (estado == "COMPLETADO") "✓" else "◷", color = color, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    Panel37(acento = color) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(etiquetaHito37(hito.minutosObjetivo), color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                Text(SimpleDateFormat("HH:mm · d MMM", Locale("es")).format(Date(hito.programadaPara)), color = TextoSuave, fontSize = 11.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(hito.precio?.let { formatoPrecio(it, 2) } ?: "sin dato", color = Texto, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                Text(hito.variacionDesdeAlerta?.let { formatoVariacion(it) } ?: "—",
                                    color = if ((hito.variacionDesdeAlerta ?: 0.0) >= 0) Verde37 else Rojo37, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(8.dp))
                            Chip37(estado, color)
                        }
                    }
                }
            }
        }
        item {
            Panel37 {
                Text("Ⓘ LOS PRECIOS SE REGISTRAN AUTOMÁTICAMENTE AL CUMPLIRSE CADA HITO. SI AÚN NO HAY DATO, SE MOSTRARÁ «SIN DATO».",
                    color = TextoSuave, fontSize = 12.sp)
            }
        }
    }
}
