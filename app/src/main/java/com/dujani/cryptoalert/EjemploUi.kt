package com.dujani.cryptoalert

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

// Fase 12: el ejemplo HTML/CSS/JS que Dujani ordenó implementar
// (Crypto_Alert_AI_integrado: index.html + tokens.css + components.css
// + app.js + charts.js), reconstruido en Compose nativo. Sin WebView,
// sin captura como fondo y sin datos ficticios: cada componente recibe
// datos reales de la app; el ejemplo solo aporta tokens, distribución,
// componentes y comportamiento.

/** .panel del ejemplo: gradiente 145°, borde cian 34 %, radio 14, glow. */
@Composable
fun PanelEjemplo(
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    Box(
        modifier
            .clip(RoundedCornerShape(MotorDiseno.radioTarjeta))
            .background(
                Brush.linearGradient(
                    listOf(MotorDiseno.cristalClaro, MotorDiseno.cristalOscuro)
                )
            )
            .border(
                1.dp, MotorDiseno.cian.copy(alpha = 0.34f),
                RoundedCornerShape(MotorDiseno.radioTarjeta)
            )
            .padding(17.dp)
    ) { Column { contenido() } }
}

/** .panelhead + .eyebrow del ejemplo. */
@Composable
fun CabeceraPanelEjemplo(titulo: String, nota: String = "") {
    Row(
        Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            titulo.uppercase(), color = MotorDiseno.texto,
            fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
            modifier = Modifier.weight(1f), maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (nota.isNotEmpty()) {
            Text(nota, color = MotorDiseno.textoSuave, fontSize = 10.sp)
        }
    }
    Spacer(Modifier.height(12.dp))
}

/** .stat del ejemplo: etiqueta, valor display y pie. */
@Composable
fun EstadisticaEjemplo(
    etiqueta: String, valor: String, pie: String,
    acento: Color = MotorDiseno.texto, modifier: Modifier = Modifier
) {
    PanelEjemplo(modifier) {
        Text(
            etiqueta.uppercase(), color = MotorDiseno.textoSuave,
            fontSize = 10.sp, letterSpacing = 1.sp, maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            valor, color = acento, fontWeight = FontWeight.Bold,
            fontSize = 25.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Text(
            pie, color = MotorDiseno.textoSuave, fontSize = 11.sp,
            maxLines = 2, overflow = TextOverflow.Ellipsis
        )
    }
}

/** .pill / .tag del ejemplo. */
@Composable
fun PillEjemplo(texto: String, acento: Color = MotorDiseno.cianSuave) {
    Box(
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .border(1.dp, MotorDiseno.cian.copy(alpha = 0.34f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 4.dp)
    ) {
        Text(texto, color = acento, fontSize = 10.sp, maxLines = 1)
    }
}

/** .status del ejemplo: punto verde con glow + texto. */
@Composable
fun EstadoEjemplo(texto: String, activo: Boolean) {
    val color = if (activo) MotorDiseno.verde else MotorDiseno.ambar
    Row(
        Modifier
            .clip(RoundedCornerShape(MotorDiseno.radioChip))
            .background(color.copy(alpha = 0.07f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(MotorDiseno.radioChip))
            .padding(horizontal = 11.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(7.dp))
        Text(texto, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

/** .barline del ejemplo: pista y relleno cian→verde. */
@Composable
fun BarraEjemplo(fraccion: Float, modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxWidth().height(7.dp)
            .clip(RoundedCornerShape(10.dp)).background(MotorDiseno.pistaBarra)
    ) {
        Box(
            Modifier.fillMaxWidth(fraccion.coerceIn(0f, 1f)).height(7.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.horizontalGradient(listOf(MotorDiseno.cian, MotorDiseno.verde)))
        )
    }
}

/** .feeditem del ejemplo: icono, título, texto y hora. */
@Composable
fun FeedEjemplo(
    icono: String, titulo: String, texto: String, hora: String,
    alTocar: (() -> Unit)? = null
) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MotorDiseno.cristalIcono2)
            .border(1.dp, MotorDiseno.cian.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
            .then(if (alTocar != null) Modifier.clickable { alTocar() } else Modifier)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier.size(32.dp).clip(RoundedCornerShape(MotorDiseno.radioChip))
                .background(MotorDiseno.cristalIcono),
            contentAlignment = Alignment.Center
        ) { Text(icono, color = MotorDiseno.cian, fontSize = 15.sp) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                titulo, color = MotorDiseno.texto, fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                texto, color = MotorDiseno.textoSuave, fontSize = 11.sp,
                maxLines = 3, overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(hora, color = MotorDiseno.textoSuave, fontSize = 10.sp)
    }
}

/** charts.js spark(): línea con área degradada y punto final, serie real. */
@Composable
fun SparkEjemplo(
    serie: List<Double>, modifier: Modifier = Modifier,
    color: Color? = null
) {
    if (serie.size < 2) {
        Text("Sin serie real", color = MotorDiseno.textoSuave, fontSize = 10.sp)
        return
    }
    val sube = serie.last() >= serie.first()
    val col = color ?: if (sube) MotorDiseno.verde else MotorDiseno.rojo
    Canvas(modifier.fillMaxWidth().height(64.dp)) {
        val lo = serie.min(); val hi = serie.max()
        val rango = if (hi - lo == 0.0) 1.0 else hi - lo
        fun x(i: Int) = size.width * i / (serie.size - 1)
        fun y(v: Double) = (size.height - 3f -
            ((v - lo) / rango).toFloat() * (size.height - 6f))
        val linea = Path().apply {
            moveTo(x(0), y(serie[0]))
            serie.forEachIndexed { i, v -> if (i > 0) lineTo(x(i), y(v)) }
        }
        val area = Path().apply {
            addPath(linea); lineTo(size.width, size.height)
            lineTo(0f, size.height); close()
        }
        drawPath(
            area,
            Brush.verticalGradient(
                listOf(col.copy(alpha = 0.30f), col.copy(alpha = 0f))
            )
        )
        drawPath(linea, col, style = Stroke(width = 1.6f))
        drawCircle(col, radius = 3f, center = Offset(size.width - 2f, y(serie.last())))
    }
}

/** charts.js candles(): velas OHLC reales con mecha, cuerpo y guía. */
@Composable
fun VelasEjemplo(velas: List<Vela>, modifier: Modifier = Modifier) {
    if (velas.isEmpty()) {
        Text("Sin velas reales", color = MotorDiseno.textoSuave, fontSize = 10.sp)
        return
    }
    Canvas(modifier.fillMaxWidth().height(96.dp)) {
        val lo = velas.minOf { it.minimo }; val hi = velas.maxOf { it.maximo }
        val rango = if (hi - lo == 0.0) 1.0 else hi - lo
        fun y(v: Double) = (size.height - 2f -
            ((v - lo) / rango).toFloat() * (size.height - 4f))
        val paso = size.width / velas.size
        val ancho = min(paso * 0.6f, 14f).coerceAtLeast(2.4f)
        velas.forEachIndexed { i, v ->
            val col = if (v.cierre >= v.apertura) MotorDiseno.verde else MotorDiseno.rojo
            val cx = (i + 0.5f) * paso
            drawLine(col, Offset(cx, y(v.maximo)), Offset(cx, y(v.minimo)), 1f)
            val arriba = y(maxOf(v.apertura, v.cierre))
            val alto = maxOf(1.5f, kotlin.math.abs(y(v.apertura) - y(v.cierre)))
            drawRect(col, Offset(cx - ancho / 2, arriba), Size(ancho, alto))
        }
    }
}

/**
 * .radarbox del ejemplo: anillos concéntricos, barrido cónico girando
 * (7 s por vuelta) y núcleo; etiquetas reales en las esquinas.
 */
@Composable
fun RadarEjemplo(
    etiquetas: List<String>, nucleo: String,
    modifier: Modifier = Modifier
) {
    val transicion = rememberInfiniteTransition(label = "radarEjemplo")
    val giro by transicion.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(7000, easing = LinearEasing), RepeatMode.Restart
        ),
        label = "giroRadarEjemplo"
    )
    Box(
        modifier.fillMaxWidth().height(245.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.radialGradient(
                    listOf(
                        MotorDiseno.cristalIcono, MotorDiseno.cristalOscuro,
                        MotorDiseno.cristalProfundo
                    )
                )
            )
            .border(1.dp, MotorDiseno.cian.copy(alpha = 0.27f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(210.dp)) {
            val c = Offset(size.width / 2, size.height / 2)
            listOf(1f, 0.69f, 0.38f).forEach { f ->
                drawCircle(
                    MotorDiseno.cian.copy(alpha = 0.27f),
                    radius = size.minDimension / 2 * f, center = c,
                    style = Stroke(width = 1f)
                )
            }
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(
                        MotorDiseno.transparente,
                        MotorDiseno.cian.copy(alpha = 0.33f),
                        MotorDiseno.transparente
                    ), center = c
                ),
                startAngle = giro, sweepAngle = 90f, useCenter = true,
                topLeft = Offset(c.x - size.minDimension / 2, c.y - size.minDimension / 2),
                size = Size(size.minDimension, size.minDimension)
            )
        }
        Box(
            Modifier.size(72.dp).clip(CircleShape)
                .border(1.dp, MotorDiseno.cian, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                nucleo, color = MotorDiseno.cian, fontWeight = FontWeight.Bold,
                fontSize = 20.sp, maxLines = 1
            )
        }
        val posiciones = listOf(
            Alignment.TopStart, Alignment.TopEnd,
            Alignment.BottomStart, Alignment.BottomEnd
        )
        etiquetas.take(4).forEachIndexed { i, texto ->
            Text(
                texto, color = MotorDiseno.texto2, fontSize = 11.sp,
                modifier = Modifier.align(posiciones[i]).padding(14.dp),
                maxLines = 1
            )
        }
    }
}

/** Fila de .mkt-table del ejemplo: moneda, precio, variación y pill. */
@Composable
fun FilaTablaEjemplo(
    simbolo: String, nombre: String, precio: String,
    variacion: Double?, alTocar: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().clickable { alTocar() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(26.dp).clip(CircleShape)
                .background(MotorDiseno.cristalMedio),
            contentAlignment = Alignment.Center
        ) {
            Text(
                simbolo.take(1), color = MotorDiseno.texto,
                fontWeight = FontWeight.Bold, fontSize = 12.sp
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                simbolo, color = MotorDiseno.texto, fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1
            )
            Text(
                nombre, color = MotorDiseno.textoSuave, fontSize = 10.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Text(precio, color = MotorDiseno.texto2, fontSize = 12.sp)
        Spacer(Modifier.width(10.dp))
        if (variacion == null) {
            PillEjemplo("sin dato")
        } else {
            Text(
                (if (variacion >= 0) "+" else "") +
                    String.format(java.util.Locale.US, "%.2f %%", variacion),
                color = if (variacion >= 0) MotorDiseno.verde else MotorDiseno.rojo,
                fontSize = 12.sp, fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Centro de inteligencia del ejemplo en Inicio, con datos reales:
 * estadísticas, radar con etiquetas reales, spark y velas del primer
 * activo con serie real, y tabla de activos seguidos.
 */
@Composable
fun CentroInteligenciaEjemplo(
    state: UiState, activos: List<AssetDef>,
    abrirActivo: (AssetDef) -> Unit
) {
    val variaciones = activos.mapNotNull { state.quotes[it.id]?.variacion24h }
    val alcistas = variaciones.count { it >= 0 }
    val conSerie = activos.firstOrNull {
        (state.quotes[it.id]?.serie?.size ?: 0) >= 2
    }
    val conVelas = activos.firstOrNull {
        state.quotes[it.id]?.velas?.isNotEmpty() == true
    }
    Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(15.dp)) {
            EstadisticaEjemplo(
                "Activos seguidos", "${activos.size}",
                "Todo el mercado, sin preferencia",
                modifier = Modifier.weight(1f)
            )
            EstadisticaEjemplo(
                "Alcistas 24 h", "$alcistas",
                "de ${variaciones.size} con dato real",
                MotorDiseno.verde, Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(15.dp)) {
            EstadisticaEjemplo(
                "Bajistas 24 h", "${variaciones.size - alcistas}",
                "de ${variaciones.size} con dato real",
                MotorDiseno.rojo, Modifier.weight(1f)
            )
            EstadisticaEjemplo(
                "Reglas activas",
                "${state.reglas.count { it.activa }}",
                "de ${state.reglas.size} reglas",
                MotorDiseno.cian, Modifier.weight(1f)
            )
        }
        PanelEjemplo(Modifier.fillMaxWidth()) {
            CabeceraPanelEjemplo(
                "Radar de mercado",
                if (state.wsConectado) "EN VIVO" else "SONDEO"
            )
            RadarEjemplo(
                etiquetas = activos.take(4).map { it.simbolo },
                nucleo = "CA"
            )
            Spacer(Modifier.height(10.dp))
            BarraEjemplo(
                if (variaciones.isEmpty()) 0f
                else alcistas.toFloat() / variaciones.size
            )
            Text(
                "Proporción alcista real: $alcistas de ${variaciones.size}",
                color = MotorDiseno.textoSuave, fontSize = 11.sp
            )
        }
        if (conSerie != null || conVelas != null) {
            PanelEjemplo(Modifier.fillMaxWidth()) {
                CabeceraPanelEjemplo(
                    "Gráficos del ejemplo, datos reales",
                    conSerie?.simbolo ?: conVelas?.simbolo ?: ""
                )
                if (conSerie != null) {
                    Text(
                        "Línea · ${conSerie.simbolo} · " +
                            (state.quotes[conSerie.id]?.fuente ?: ""),
                        color = MotorDiseno.textoSuave, fontSize = 11.sp
                    )
                    SparkEjemplo(state.quotes[conSerie.id]?.serie ?: emptyList())
                }
                if (conVelas != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Velas · ${conVelas.simbolo} · " +
                            (state.quotes[conVelas.id]?.fuente ?: ""),
                        color = MotorDiseno.textoSuave, fontSize = 11.sp
                    )
                    VelasEjemplo(state.quotes[conVelas.id]?.velas ?: emptyList())
                }
            }
        }
        PanelEjemplo(Modifier.fillMaxWidth()) {
            CabeceraPanelEjemplo("Mercados seguidos", "toca un activo")
            activos.take(6).forEach { def ->
                val q = state.quotes[def.id]
                FilaTablaEjemplo(
                    simbolo = def.simbolo, nombre = def.nombre,
                    precio = if (q == null) "sin dato"
                    else String.format(java.util.Locale.US, "%,.2f", q.precio),
                    variacion = q?.variacion24h
                ) { abrirActivo(def) }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EstadoEjemplo(
                    if (state.wsConectado) "SISTEMA EN VIVO" else "SISTEMA LOCAL",
                    state.wsConectado
                )
                PillEjemplo("datos reales, no del ejemplo")
            }
        }
    }
}
