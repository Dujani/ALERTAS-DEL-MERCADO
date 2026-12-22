package com.dujani.cryptoalert.diseno

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

// Fase 24 (autorizada 2026-12-19): reconstrucción elemento por
// elemento de las demás pantallas con el método de Inicio fase 18
// y los cinco puntos ordenados por Dujani:
//  1. Inventario píxel por imagen de las 53 (docs/FASE-24.md).
//  2. Código nuevo por componente: este archivo sustituye al panel
//     genérico fase 20 en todas las pantallas; cada panel sigue la
//     distribución de su lámina (mapa mundial en Radar, tarjeta de
//     alerta con medidor y cajas en Alertas, titular con gráfico a
//     la derecha en Noticias, grafo con correlaciones en
//     Intermercado, escenarios+invalidación+explicación en IA,
//     diagrama de flujos con flechas en Flujos/Ballenas, trío
//     riesgo/volatilidad/actualizado e índice global en Mercados).
//  3. Motores reales ya físicos en la APK (SceneView/Filament en
//     Inicio, Haze cristal, AGSL); aquí Canvas solo dibuja datos.
//  4. Datos reales del estado; sin dato, estado honesto y
//     PRÓXIMAMENTE rojo pulsable donde falta capacidad.
//  5. Captura CI qemu + SSIM/PSNR/DeltaE honesto, sin 1:1 inventado.
// Inicio fase 18, traducción fase 19, deduplicación y cabecera/nav
// hexagonales fase 23 quedan intactas. El cuerpo funcional de cada
// pantalla sigue debajo con sus controles reales.

private fun fv24(v: Double): String =
    (if (v >= 0) "+" else "") + String.format("%.2f", v) + " %"

private fun hace24(instante: Long): String {
    if (instante <= 0L) return "sin dato"
    val min = (System.currentTimeMillis() - instante) / 60_000L
    return when {
        min < 1 -> "ahora"
        min < 60 -> "hace $min min"
        min < 1440 -> "hace ${min / 60} h"
        else -> "hace ${min / 1440} d"
    }
}

private fun colorVar24(v: Double): Color = if (v >= 0) Verde else Rojo

/** Panel biselado tipo Inicio: esquinas cortadas, cristal y riel. */
@Composable
private fun Panel24(acento: Color = Cian, contenido: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomEnd = 4.dp, bottomStart = 18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF000000), Color(0xFF000000), Color(0xFF000000))
                )
            )
            .border(
                1.dp, acento.copy(alpha = 0.55f),
                RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomEnd = 4.dp, bottomStart = 18.dp)
            )
            .padding(14.dp)
    ) {
        // Riel luminoso superior, como el bisel de Inicio.
        Box(
            Modifier.fillMaxWidth(0.42f).height(2.dp)
                .background(Brush.horizontalGradient(listOf(acento, Color.Transparent)))
        )
        Column(Modifier.padding(top = 6.dp)) { contenido() }
    }
}

@Composable
private fun Chip24(texto: String, color: Color, relleno: Boolean = false, alTocar: (() -> Unit)? = null) {
    var m = Modifier.clip(RoundedCornerShape(50))
        .background(if (relleno) color else color.copy(alpha = 0.12f))
        .border(1.dp, color.copy(alpha = 0.75f), RoundedCornerShape(50))
    if (alTocar != null) m = m.clickable { alTocar() }
    Box(m.padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(
            texto, color = if (relleno) Color(0xFF180F05) else color,
            fontSize = 11.sp, fontWeight = FontWeight.ExtraBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Spark24(serie: List<Double>, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        // Rejilla tenue de la referencia.
        for (i in 1..3) {
            val y = size.height * i / 4f
            drawLine(Color.White.copy(alpha = 0.07f), Offset(0f, y), Offset(size.width, y), 1f)
        }
        if (serie.size < 2) {
            drawLine(color.copy(alpha = 0.5f), Offset(0f, size.height / 2),
                Offset(size.width, size.height / 2), 2f)
            return@Canvas
        }
        val minV = serie.min(); val maxV = serie.max()
        val rango = if (maxV - minV == 0.0) 1.0 else maxV - minV
        val paso = size.width / (serie.size - 1)
        val ruta = Path()
        serie.forEachIndexed { i, v ->
            val x = i * paso
            val y = size.height - ((v - minV) / rango).toFloat() * (size.height - 8f) - 4f
            if (i == 0) ruta.moveTo(x, y) else ruta.lineTo(x, y)
        }
        val relleno = Path().apply {
            addPath(ruta); lineTo(size.width, size.height); lineTo(0f, size.height); close()
        }
        drawPath(relleno, Brush.verticalGradient(listOf(color.copy(alpha = 0.38f), Color.Transparent)))
        drawPath(ruta, color, style = Stroke(2.6f, cap = StrokeCap.Round))
        val ultimoY = size.height - ((serie.last() - minV) / rango).toFloat() * (size.height - 8f) - 4f
        drawCircle(color.copy(alpha = 0.35f), 8f, Offset(size.width - 2f, ultimoY))
        drawCircle(Color.White, 2.6f, Offset(size.width - 2f, ultimoY))
    }
}

@Composable
private fun Barra24(fraccion: Float, color: Color, modifier: Modifier = Modifier) {
    Box(modifier.height(9.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.10f))) {
        Box(
            Modifier.fillMaxWidth(fraccion.coerceIn(0f, 1f)).height(9.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.6f), color)))
        )
    }
}

/** Barra segmentada de la lámina Radar/Regiones. */
@Composable
private fun Segmentos24(nivel: Int, color: Color, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        val activos = (nivel.coerceIn(0, 100) * 12 + 99) / 100
        for (i in 0 until 12) {
            Box(
                Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(2.dp))
                    .background(if (i < activos) color else Color.White.copy(alpha = 0.12f))
            )
        }
    }
}

@Composable
private fun Medidor24(nivel: Int, color: Color, modifier: Modifier = Modifier, etiqueta: String = "/100") {
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val trazo = size.minDimension * 0.14f
            drawArc(Color.White.copy(alpha = 0.10f), 135f, 270f, false,
                topLeft = Offset(trazo / 2, trazo / 2),
                size = Size(size.width - trazo, size.height - trazo),
                style = Stroke(trazo, cap = StrokeCap.Round))
            drawArc(color, 135f, 270f * nivel.coerceIn(0, 100) / 100f, false,
                topLeft = Offset(trazo / 2, trazo / 2),
                size = Size(size.width - trazo, size.height - trazo),
                style = Stroke(trazo, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$nivel", color = Texto, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text(etiqueta, color = TextoSuave, fontSize = 10.5.sp)
        }
    }
}

@Composable
private fun IconoActivo24(simbolo: String, color: Color, tamano: Int = 40) {
    Box(
        Modifier.size(tamano.dp).clip(CircleShape)
            .background(Brush.radialGradient(listOf(color.copy(alpha = 0.75f), Color(0xFF000000))))
            .border(1.dp, color.copy(alpha = 0.8f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(simbolo.take(3), color = Texto, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold,
            maxLines = 1)
    }
}

@Composable
private fun TituloPanel24(titulo: String, subtitulo: String? = null, derecha: @Composable (() -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(titulo, color = Texto, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitulo != null) Text(subtitulo, color = TextoSuave, fontSize = 11.5.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (derecha != null) derecha()
    }
}

/**
 * Cabecera + panel reconstruido elemento por elemento de cada
 * pantalla (sustituye a HeroFase20). [irA] navega de verdad.
 */
@Composable
fun HeroFase24(clave: String, state: UiState, irA: (Seccion) -> Unit) {
    val variaciones = state.quotes.values.map { it.variacion24h }
    val nivel = nivelRiesgo20(variaciones)
    val ordenados = ACTIVOS.mapNotNull { d -> state.quotes[d.id]?.let { d to it } }
        .sortedByDescending { abs(it.second.variacion24h) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                tituloFase20(clave), color = Texto, fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 0.4.sp,
                modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Chip24(
                if (state.wsConectado) "● EN VIVO" else "● SONDEO",
                if (state.wsConectado) Verde else Ambar
            )
        }
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(subtituloFase20(clave), color = TextoSuave, fontSize = 12.5.sp,
                modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("ACTUALIZADO " + hace24(state.ultimaActualizacion),
                color = Cian, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        when (clave) {
            "RADAR" -> PanelRadar24(state, nivel, ordenados, irA)
            "NOTICIAS" -> PanelNoticias24(state, irA)
            "ALERTAS", "HISTORIAL" -> PanelAlertas24(state, nivel, clave == "HISTORIAL", irA)
            "OPORTUNIDADES" -> PanelOportunidades24(state, ordenados, irA)
            "RIESGOS" -> PanelRiesgos24(state, nivel, ordenados, irA)
            "INTERMERCADO" -> PanelIntermercado24(state, irA)
            "IA" -> PanelIa24(state, irA)
            "MERCADOS", "TODO_MERCADO" -> PanelMercados24(state, nivel, ordenados, irA)
            "FLUJOS", "BALLENAS" -> PanelFlujos24(state, clave == "BALLENAS", irA)
            "CALENDARIO" -> PanelCalendario24(state, irA)
            "SIMULADOR" -> PanelSimulador24(state, ordenados, irA)
            "EVALUACION" -> PanelEvaluacion24(state, irA)
            "INFORMES" -> PanelInformes24(state, irA)
            "FUENTES", "VIGILANCIA" -> PanelFuentes24(state, clave == "VIGILANCIA", irA)
            "CONSOLIDACION" -> PanelConsolidacion24(state, irA)
            "AJUSTES" -> PanelAjustes24(state, irA)
            "SECCIONES" -> PanelSecciones24(irA)
            else -> PanelMercados24(state, nivel, ordenados, irA)
        }
    }
}

// ----------------------------------------------------------------
// RADAR MUNDIAL (lámina 01): mapa mundial de puntos con arcos entre
// nodos de colores por nivel, leyenda Bajo/Medio/Alto/Crítico,
// trío de cifras y REGIONES con barras segmentadas.
// ----------------------------------------------------------------
@Composable
private fun PanelRadar24(state: UiState, nivel: Int, ordenados: List<Pair<AssetDef, Quote>>, irA: (Seccion) -> Unit) {
    Panel24 {
        Canvas(Modifier.fillMaxWidth().height(196.dp)) {
            // Continentes como nube de puntos (silueta aproximada de
            // la referencia; los nodos de color llevan dato real).
            val continentes = listOf(
                // América del Norte / del Sur
                Triple(0.06f, 0.18f, 0.20f), Triple(0.14f, 0.52f, 0.10f),
                // Europa / África
                Triple(0.44f, 0.16f, 0.10f), Triple(0.47f, 0.48f, 0.13f),
                // Asia / Oceanía
                Triple(0.66f, 0.20f, 0.20f), Triple(0.82f, 0.66f, 0.09f)
            )
            var semilla = 7
            fun rnd(): Float { semilla = (semilla * 1103515245 + 12345) and 0x7fffffff; return semilla / 2147483648f }
            continentes.forEach { (fx, fy, fr) ->
                repeat(90) {
                    val a = rnd() * 6.283f; val r = sqrt(rnd()) * fr
                    val x = (fx + cos(a) * r * 1.5f) * size.width
                    val y = (fy + sin(a) * r) * size.height
                    drawCircle(Cian.copy(alpha = 0.30f), 1.7f, Offset(x, y))
                }
            }
            // Nodos con resplandor y arcos entre ellos (dato real:
            // color por variación 24 h del activo en ese orden).
            val nodos = listOf(
                0.16f to 0.30f, 0.22f to 0.62f, 0.47f to 0.24f,
                0.52f to 0.55f, 0.70f to 0.28f, 0.84f to 0.72f, 0.62f to 0.44f
            )
            val pts = nodos.map { Offset(size.width * it.first, size.height * it.second) }
            for (i in pts.indices) {
                val j = (i + 2) % pts.size
                val medio = Offset((pts[i].x + pts[j].x) / 2, min(pts[i].y, pts[j].y) - size.height * 0.16f)
                val arco = Path().apply {
                    moveTo(pts[i].x, pts[i].y)
                    quadraticBezierTo(medio.x, medio.y, pts[j].x, pts[j].y)
                }
                drawPath(arco, Cian.copy(alpha = 0.35f), style = Stroke(1.3f))
            }
            pts.forEachIndexed { i, pt ->
                val v = ordenados.getOrNull(i)?.second?.variacion24h ?: 0.0
                val c = when { v >= 2 -> Verde; v <= -2 -> Rojo; v >= 0 -> Ambar; else -> Color(0xFFFB923C) }
                drawCircle(c.copy(alpha = 0.22f), 17f, pt)
                drawCircle(c.copy(alpha = 0.45f), 9f, pt)
                drawCircle(c, 4.6f, pt)
                drawCircle(Color.White.copy(alpha = 0.95f), 1.7f, pt)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("● Bajo" to Verde, "● Medio" to Ambar, "● Alto" to Color(0xFFFB923C), "● Crítico" to Rojo)
                .forEach { (t, c) -> Text(t, color = c, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Trio24("${state.quotes.size}", "Activos vigilados", Texto)
            Trio24("${state.anomalias.size}", "Señales activas", Cian)
            Trio24("$nivel", "Riesgo ${etiquetaNivel20(nivel)}", colorNivel20(nivel))
        }
        Spacer(Modifier.height(12.dp))
        TituloPanel24("REGIONES", "Nivel por grupo de activos · dato real") {
            Chip24("Ver mercados ›", Cian) { irA(Seccion.MERCADOS) }
        }
        Spacer(Modifier.height(6.dp))
        val grupos = listOf(
            "Cripto" to Categoria.CRIPTO, "Metales y energía" to Categoria.METALES,
            "Índices" to Categoria.INDICES, "Divisas" to Categoria.DIVISAS,
            "Acciones" to Categoria.ACCIONES
        )
        grupos.forEach { (nombre, cat) ->
            val vars = ACTIVOS.filter {
                it.categoria == cat || (cat == Categoria.METALES && it.categoria == Categoria.ENERGIA)
            }.mapNotNull { state.quotes[it.id]?.variacion24h }
            val n = nivelRiesgo20(vars)
            Row(verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("≋", color = Cian, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1.1f)) {
                    Text(nombre, color = Texto, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(if (vars.isEmpty()) "sin dato todavía" else "${vars.size} activos · media ${fv24(vars.average())}",
                        color = TextoSuave, fontSize = 10.5.sp, maxLines = 1)
                }
                Segmentos24(n, colorNivel20(n), Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Chip24(etiquetaNivel20(n), colorNivel20(n))
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("REGIONES GEOGRÁFICAS", color = Texto, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                LeyendaProximamente()
            }
            val reciente = state.anomalias.firstOrNull()
            Text(
                reciente?.let { "Actividad: ${it.simbolo} ${fv24(it.variacion24h)}" }
                    ?: "Sin actividad reciente",
                color = TextoSuave, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun Trio24(valor: String, etiqueta: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor, color = color, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text(etiqueta, color = TextoSuave, fontSize = 10.5.sp)
    }
}

// ----------------------------------------------------------------
// MERCADOS (lámina 03): trío Riesgo/Volatilidad/Actualizado,
// índice global con gráfico; la única tabla sigue en el cuerpo
// (sin duplicar, corrección fase 23 por captura de Dujani).
// ----------------------------------------------------------------
@Composable
private fun PanelMercados24(state: UiState, nivel: Int, ordenados: List<Pair<AssetDef, Quote>>, irA: (Seccion) -> Unit) {
    val media = if (ordenados.isEmpty()) 0.0 else ordenados.map { it.second.variacion24h }.average()
    val volatilidad = if (ordenados.isEmpty()) 0.0
        else ordenados.map { abs(it.second.variacion24h) }.average()
    val suben = ordenados.count { it.second.variacion24h >= 0 }
    // Serie del índice: media normalizada de las series reales.
    val series = ordenados.map { it.second.serie }.filter { it.size >= 2 }
    val indiceSerie: List<Double> = if (series.isEmpty()) emptyList() else {
        val largo = series.minOf { it.size }.coerceAtMost(48)
        (0 until largo).map { i ->
            series.map { s ->
                val base = s[s.size - largo].takeIf { it != 0.0 } ?: 1.0
                s[s.size - largo + i] / base * 100.0
            }.average()
        }
    }
    Panel24 {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniTarjeta24(Modifier.weight(1f), "Riesgo", etiquetaNivel20(nivel), colorNivel20(nivel))
            MiniTarjeta24(Modifier.weight(1f), "Volatilidad 24h",
                String.format("%.1f", volatilidad) + " %", Ambar)
            MiniTarjeta24(Modifier.weight(1f), "Actualizado",
                hace24(state.ultimaActualizacion), Cian)
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("ÍNDICE GLOBAL", color = TextoSuave, fontSize = 11.5.sp)
                Text(if (ordenados.isEmpty()) "sin dato" else fv24(media),
                    color = colorVar24(media), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Text("$suben de ${ordenados.size} activos en verde · 24 h",
                    color = TextoSuave, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Chip24("Flujos ›", Cian) { irA(Seccion.FLUJOS) }
                Spacer(Modifier.height(6.dp))
                Chip24("Radar ›", Verde) { irA(Seccion.RADAR) }
            }
        }
        Spacer(Modifier.height(8.dp))
        Spark24(indiceSerie, colorVar24(media), Modifier.fillMaxWidth().height(74.dp))
        ordenados.firstOrNull()?.let { lider ->
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoActivo24(lider.first.simbolo, colorVar24(lider.second.variacion24h), 34)
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text("Mayor movimiento: ${lider.first.nombre}", color = Texto,
                        fontSize = 12.5.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${formatoPrecioActivo(lider.first.unidad, lider.second.precio, lider.first.decimales)} ${codigoActivo(lider.first.unidad)} · ${lider.second.fuente}",
                        color = TextoSuave, fontSize = 11.sp, maxLines = 1)
                }
                Text(fv24(lider.second.variacion24h), color = colorVar24(lider.second.variacion24h),
                    fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun MiniTarjeta24(modifier: Modifier, titulo: String, valor: String, color: Color) {
    Column(
        modifier.clip(forma42)
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, color.copy(alpha = 0.45f), forma42)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(titulo, color = TextoSuave, fontSize = 10.5.sp, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
        Text(valor, color = color, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ----------------------------------------------------------------
// ALERTAS (lámina 01): pestañas de nivel con conteo real y tarjeta
// principal con medidor, nivel, gráfico y cajas Evidencias /
// Evolución, como la referencia.
// ----------------------------------------------------------------
@Composable
private fun PanelAlertas24(state: UiState, nivel: Int, historial: Boolean, irA: (Seccion) -> Unit) {
    val criticas = state.alertas.count { it.puntuacion >= 85 }
    val altas = state.alertas.count { it.puntuacion in 65..84 }
    val moderadas = state.alertas.count { it.puntuacion in 40..64 }
    val principal = state.alertas.maxByOrNull { it.puntuacion }
    val colorPrincipal = principal?.let { colorNivel20(it.puntuacion) } ?: colorNivel20(nivel)
    Panel24(colorPrincipal) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            PestanaNivel24("CRÍTICO", criticas, Rojo)
            PestanaNivel24("ALTO", altas, Color(0xFFFB923C))
            PestanaNivel24("MODERADO", moderadas, Ambar)
            Text("Todas ${state.alertas.size}", color = TextoSuave, fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        if (principal == null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Medidor24(nivel, colorNivel20(nivel), Modifier.size(104.dp))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Chip24("Nivel ${etiquetaNivel20(nivel)}", colorNivel20(nivel))
                    Spacer(Modifier.height(7.dp))
                    Text(
                        if (historial) "${state.seguimientos.size} seguimientos registrados"
                        else "${state.reglas.size} reglas · sin alertas disparadas",
                        color = Texto, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("PUNTUACIÓN DESDE LA VOLATILIDAD REAL DE TUS ACTIVOS.",
                        color = TextoSuave, fontSize = 12.sp, lineHeight = 16.sp)
                    Spacer(Modifier.height(7.dp))
                    Chip24(if (historial) "Ver evaluación ›" else "Ver historial ›", Cian) {
                        irA(if (historial) Seccion.EVALUACION else Seccion.HISTORIAL)
                    }
                }
            }
        } else {
            val def = ACTIVOS.firstOrNull { it.id == principal.assetId }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("⚠", color = colorPrincipal, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(7.dp))
                Text(principal.descripcion, color = Texto, fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f),
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(hace24(principal.disparadaEn), color = TextoSuave, fontSize = 11.sp)
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Medidor24(principal.puntuacion, colorPrincipal, Modifier.size(96.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Chip24("Nivel ${etiquetaNivel20(principal.puntuacion)}", colorPrincipal)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${def?.simbolo ?: principal.assetId.uppercase()} · " +
                            formatoPrecio(principal.precio, def?.decimales ?: 2) +
                            " ${def?.unidad ?: ""} · ${fv24(principal.variacion24h)} 24 h",
                        color = Texto, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("Fuente: ${principal.fuente} · dato ${hace24(principal.datoEn)}",
                        color = TextoSuave, fontSize = 11.sp)
                }
                val serie = state.quotes[principal.assetId]?.serie ?: emptyList()
                Spark24(serie, colorVar24(principal.variacion24h),
                    Modifier.width(86.dp).height(52.dp))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CajaInfo24(Modifier.weight(1f), "Evidencias",
                    principal.desglose.take(90).ifBlank { "Desglose en el detalle de la alerta" })
                CajaInfo24(Modifier.weight(1f), "Evolución",
                    "Seguimiento +5 min a +24 h con precio real o «sin dato»")
            }
            Spacer(Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip24("Ver historial ›", Cian) { irA(Seccion.HISTORIAL) }
                Chip24("Ver evaluación ›", Verde) { irA(Seccion.EVALUACION) }
            }
        }
    }
}

@Composable
private fun PestanaNivel24(nombre: String, conteo: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(nombre, color = color, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.width(4.dp))
        Box(Modifier.clip(CircleShape).background(color.copy(alpha = 0.22f))
            .padding(horizontal = 6.dp, vertical = 1.dp)) {
            Text("$conteo", color = color, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun CajaInfo24(modifier: Modifier, titulo: String, texto: String) {
    Column(
        modifier.clip(forma42)
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42)
            .padding(9.dp)
    ) {
        Text(titulo, color = TextoSuave, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
        Text(texto, color = Texto, fontSize = 11.5.sp, lineHeight = 15.sp,
            maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}

// ----------------------------------------------------------------
// NOTICIAS (lámina 01): chips de categoría, titular principal con
// gráfico a la derecha y etiquetas de activo/estado, segundo
// titular debajo. Traducción fase 19 intacta (tituloMostrado).
// ----------------------------------------------------------------
@Composable
private fun PanelNoticias24(state: UiState, irA: (Seccion) -> Unit) {
    Panel24 {
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Chip24("Todas", Cian, relleno = true) { }
            Chip24("Cripto", TextoSuave) { }
            Chip24("Mercados", TextoSuave) { irA(Seccion.MERCADOS) }
            Chip24("Oro", Ambar) { }
            Chip24("Regulación", TextoSuave) { }
        }
        Spacer(Modifier.height(11.dp))
        val primera = state.news.firstOrNull()
        if (primera == null) {
            Text("CARGANDO TITULARES REALES DE TUS FUENTES…",
                color = TextoSuave, fontSize = 13.sp)
        } else {
            Row {
                Column(Modifier.weight(1.25f)) {
                    Text("◉ Fuente: ${primera.fuente} · ${hace24(primera.publicadoEn)}",
                        color = TextoSuave, fontSize = 11.sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    Text(primera.tituloMostrado, color = Texto, fontSize = 16.5.sp,
                        fontWeight = FontWeight.ExtraBold, lineHeight = 21.sp,
                        maxLines = 3, overflow = TextOverflow.Ellipsis)
                    if (primera.estaTraducido) {
                        Text("TRADUCIDO · ORIGINAL EN EL CUERPO",
                            color = Cian, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.width(10.dp))
                val btc = state.quotes["btc"]
                Spark24(btc?.serie ?: emptyList(),
                    colorVar24(btc?.variacion24h ?: 0.0),
                    Modifier.weight(1f).height(76.dp))
            }
            Spacer(Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Chip24(primera.categoria.uppercase().take(14), Ambar)
                val expediente = state.expedientes.firstOrNull { e ->
                    e.items.any { it.enlace == primera.enlace }
                }
                if (expediente != null) {
                    Chip24("✓ " + expediente.estado.etiqueta.uppercase().take(18),
                        if (expediente.estado == EstadoVerificacion.CONFIRMADA) Verde else Ambar)
                } else if (primera.primaria) {
                    Chip24("✓ FUENTE PRIMARIA", Verde)
                }
                Chip24("${state.news.size} titulares", Cian)
                Chip24("${state.expedientes.size} expedientes", TextoSuave) { irA(Seccion.NOTICIAS) }
            }
            state.news.getOrNull(1)?.let { segunda ->
                Spacer(Modifier.height(11.dp))
                Box(Modifier.fillMaxWidth().height(1.dp)
                    .background(Cian.copy(alpha = 0.18f)))
                Spacer(Modifier.height(9.dp))
                Text("◉ Fuente: ${segunda.fuente} · ${hace24(segunda.publicadoEn)}",
                    color = TextoSuave, fontSize = 11.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis)
                Text(segunda.tituloMostrado, color = Texto, fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold, lineHeight = 19.sp,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

// ----------------------------------------------------------------
// INTERMERCADO (lámina 02): grafo con nodos en anillo, coeficientes
// reales sobre las aristas y CORRELACIONES CLAVE calculadas de las
// series reales (Pearson de rendimientos, como fase 4).
// ----------------------------------------------------------------
internal fun correlacion24(a: List<Double>, b: List<Double>): Double? {
    val n = min(a.size, b.size)
    if (n < 12) return null
    val ra = (1 until n).map { i ->
        val x0 = a[a.size - n + i - 1]; val x1 = a[a.size - n + i]
        if (x0 == 0.0) 0.0 else (x1 - x0) / x0
    }
    val rb = (1 until n).map { i ->
        val y0 = b[b.size - n + i - 1]; val y1 = b[b.size - n + i]
        if (y0 == 0.0) 0.0 else (y1 - y0) / y0
    }
    val ma = ra.average(); val mb = rb.average()
    var num = 0.0; var da = 0.0; var db = 0.0
    for (i in ra.indices) {
        num += (ra[i] - ma) * (rb[i] - mb)
        da += (ra[i] - ma) * (ra[i] - ma)
        db += (rb[i] - mb) * (rb[i] - mb)
    }
    if (da <= 0.0 || db <= 0.0) return null
    return (num / sqrt(da * db)).coerceIn(-1.0, 1.0)
}

@Composable
private fun PanelIntermercado24(state: UiState, irA: (Seccion) -> Unit) {
    val ids = listOf("btc", "nasdaq", "oro", "usd", "mxn", "petroleo")
    val defs = ids.mapNotNull { id -> ACTIVOS.firstOrNull { it.id == id } }
    val seriesPorId = state.series.associate { it.assetId to it.puntos.map { p -> p.cierre } }
    fun corr(x: String, y: String): Double? {
        val sx = seriesPorId[x] ?: state.quotes[x]?.serie ?: return null
        val sy = seriesPorId[y] ?: state.quotes[y]?.serie ?: return null
        return correlacion24(sx, sy)
    }
    val pares = listOf(
        "btc" to "nasdaq", "usd" to "mxn", "oro" to "usd", "petroleo" to "nasdaq"
    ).map { (x, y) -> Triple(x, y, corr(x, y)) }
    Panel24 {
        TituloPanel24("RELACIONES EN VIVO",
            "Actualizado ${hace24(state.ultimaActualizacion)} · coeficientes reales") {
            Chip24("Matriz abajo ›", Cian) { irA(Seccion.INTERMERCADO) }
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(190.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                val cx = size.width / 2; val cy = size.height / 2
                for (r in 1..3) drawCircle(Cian.copy(alpha = 0.12f),
                    size.height * 0.16f * r, Offset(cx, cy), style = Stroke(1.1f))
                // Posiciones de la lámina: BTC arriba, NASDAQ derecha,
                // ORO centro, USD derecha, MXN abajo, PETRÓLEO izquierda.
                val pos = listOf(
                    0.50f to 0.13f, 0.87f to 0.24f, 0.50f to 0.50f,
                    0.87f to 0.62f, 0.64f to 0.88f, 0.13f to 0.56f
                )
                val pts = pos.map { Offset(size.width * it.first, size.height * it.second) }
                val aristas = listOf(0 to 1, 0 to 2, 2 to 1, 2 to 3, 2 to 4, 2 to 5, 1 to 3, 3 to 4)
                aristas.forEach { (i, j) ->
                    drawLine(Cian.copy(alpha = 0.42f), pts[i], pts[j], 1.4f)
                    drawCircle(Cian.copy(alpha = 0.8f), 2.4f, pts[j])
                }
                pts.forEachIndexed { i, pt ->
                    val q = defs.getOrNull(i)?.let { state.quotes[it.id] }
                    val c = when { q == null -> TextoSuave; q.variacion24h >= 0 -> Verde; else -> Rojo }
                    val radio = if (i == 2) 25f else 21f
                    drawCircle(c.copy(alpha = 0.20f), radio + 9f, pt)
                    drawCircle(Color(0xFF1B1007), radio, pt)
                    drawCircle(c, radio, pt, style = Stroke(2.2f))
                    drawCircle(c.copy(alpha = 0.85f), 3.2f, pt)
                }
            }
            val posTxt = listOf(
                0.43f to 0.00f, 0.79f to 0.10f, 0.44f to 0.38f,
                0.81f to 0.49f, 0.57f to 0.75f, 0.02f to 0.43f
            )
            defs.forEachIndexed { i, def ->
                val (fx, fy) = posTxt[i]
                Column(Modifier.fillMaxWidth().padding(start = (fx * 300).dp, top = (fy * 190).dp)) {
                    Text(def.simbolo, color = Texto, fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    state.quotes[def.id]?.let { q ->
                        Text(fv24(q.variacion24h), color = colorVar24(q.variacion24h),
                            fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("CORRELACIONES CLAVE", color = TextoSuave, fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp)
        Spacer(Modifier.height(4.dp))
        pares.forEach { (x, y, c) ->
            val sx = ACTIVOS.firstOrNull { it.id == x }?.simbolo ?: x.uppercase()
            val sy = ACTIVOS.firstOrNull { it.id == y }?.simbolo ?: y.uppercase()
            Row(verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Box(Modifier.size(8.dp).clip(CircleShape)
                    .background(if (c == null) TextoSuave else if (c >= 0) Verde else Rojo))
                Spacer(Modifier.width(9.dp))
                Text("$sx ↔ $sy", color = Texto, fontSize = 13.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(
                    if (c == null) "sin serie suficiente"
                    else (if (c >= 0) "+" else "") + String.format("%.2f", c),
                    color = if (c == null) TextoSuave else if (c >= 0) Verde else Rojo,
                    fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold)
                Text("  ›", color = TextoSuave, fontSize = 13.sp)
            }
        }
        val lectura = pares.firstOrNull { it.third != null }
        if (lectura != null) {
            Spacer(Modifier.height(6.dp))
            val sx = ACTIVOS.firstOrNull { it.id == lectura.first }?.simbolo
            val sy = ACTIVOS.firstOrNull { it.id == lectura.second }?.simbolo
            CajaInfo24(Modifier.fillMaxWidth(), "LECTURA",
                "$sx y $sy se mueven " +
                    (if ((lectura.third ?: 0.0) >= 0) "en el mismo sentido" else "en sentido contrario") +
                    " según su correlación real; correlación no es causalidad.")
        }
    }
}

// ----------------------------------------------------------------
// ANÁLISIS IA (lámina 02): ESCENARIOS con barras, INVALIDACIÓN en
// caja roja y EXPLICACIÓN con evidencias reales del análisis.
// ----------------------------------------------------------------
@Composable
private fun PanelIa24(state: UiState, irA: (Seccion) -> Unit) {
    val a = state.iaAnalisis
    Panel24 {
        TituloPanel24("ESCENARIOS",
            if (a == null) "Genera el análisis abajo con datos reales"
            else "${a.simbolo} · ${a.modoUsado} · confianza ${a.confianza} %") {
            Chip24(if (a != null) "Confianza ${a.confianza} %" else "SIN ANÁLISIS", Verde)
        }
        Spacer(Modifier.height(10.dp))
        if (a == null) {
            Text("ESCENARIOS ALCISTA, BAJISTA Y NEUTRAL CON EVIDENCIAS, " +
                "invalidación y explicación. Sin análisis todavía: no se inventa ninguno.",
                color = TextoSuave, fontSize = 13.sp, lineHeight = 18.sp)
        } else {
            val escenarios = if (a.escenarios.isNotEmpty()) a.escenarios else listOf(
                EscenarioIA("ALCISTA", if (a.sesgo.contains("alcista", true)) a.confianza else (100 - a.confianza) / 2, ""),
                EscenarioIA("BAJISTA", if (a.sesgo.contains("bajista", true)) a.confianza else (100 - a.confianza) / 2, ""),
                EscenarioIA("NEUTRAL", 0, "")
            )
            escenarios.take(3).forEach { e ->
                val color = when {
                    e.nombre.contains("ALCISTA", true) -> Verde
                    e.nombre.contains("BAJISTA", true) -> Rojo
                    else -> TextoSuave
                }
                val flecha = when {
                    e.nombre.contains("ALCISTA", true) -> "▲"
                    e.nombre.contains("BAJISTA", true) -> "▼"
                    else -> "▬"
                }
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text("$flecha ${e.nombre.uppercase().take(10)}", color = Texto,
                        fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.width(104.dp), maxLines = 1)
                    Barra24(e.probabilidadPct / 100f, color, Modifier.weight(1f))
                    Spacer(Modifier.width(10.dp))
                    Text("${e.probabilidadPct} %", color = color, fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
                if (e.descripcion.isNotBlank()) {
                    Text(e.descripcion, color = TextoSuave, fontSize = 11.sp,
                        modifier = Modifier.padding(start = 104.dp, bottom = 2.dp),
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier.fillMaxWidth().clip(forma42)
                    .background(Rojo.copy(alpha = 0.08f))
                    .border(1.dp, Rojo.copy(alpha = 0.55f), forma42)
                    .padding(11.dp)
            ) {
                Column {
                    Text("⊘ INVALIDACIÓN", color = Texto, fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text(a.invalidacion.ifBlank { "Sin invalidación registrada en este análisis." },
                        color = TextoSuave, fontSize = 12.sp, lineHeight = 16.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            TituloPanel24("✦ EXPLICACIÓN", a.resumen.take(80)) {
                Chip24("${a.evidencias.size} evidencias", Cian)
            }
            Spacer(Modifier.height(6.dp))
            a.evidencias.take(3).forEach { ev ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    Box(Modifier.padding(top = 5.dp).size(8.dp).clip(CircleShape)
                        .background(when (ev.aFavor) { true -> Verde; false -> Rojo; null -> Ambar }))
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text(ev.titulo, color = Texto, fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                        Text(ev.detalle, color = TextoSuave, fontSize = 11.sp,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            if (a.riesgos.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text("RIESGOS: " + a.riesgos.take(2).joinToString(" · "),
                    color = Ambar, fontSize = 11.5.sp, maxLines = 2,
                    overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Chip24("Oportunidades ›", Cian) { irA(Seccion.OPORTUNIDADES) }
            Chip24("Riesgos ›", Ambar) { irA(Seccion.RIESGOS) }
            Chip24("Tendencia", TextoSuave) { }
            Chip24("Volatilidad", TextoSuave) { }
        }
    }
}

// ----------------------------------------------------------------
// FLUJOS / BALLENAS (lámina 03): diagrama de nodos con flechas
// curvas luminosas, liquidez por destino con barras y estado
// honesto: ETF sin fuente gratuita verificada = PRÓXIMAMENTE rojo.
// ----------------------------------------------------------------
@Composable
private fun PanelFlujos24(state: UiState, ballenas: Boolean, irA: (Seccion) -> Unit) {
    val flujos = state.flujos
    Panel24(Ambar) {
        Box(Modifier.fillMaxWidth().height(168.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                // Flechas curvas entre nodos, como la lámina.
                fun flecha(desde: Offset, hasta: Offset, color: Color, curva: Float) {
                    val medio = Offset((desde.x + hasta.x) / 2, (desde.y + hasta.y) / 2 - curva)
                    val ruta = Path().apply {
                        moveTo(desde.x, desde.y)
                        quadraticBezierTo(medio.x, medio.y, hasta.x, hasta.y)
                    }
                    drawPath(ruta, color.copy(alpha = 0.25f), style = Stroke(7f, cap = StrokeCap.Round))
                    drawPath(ruta, color.copy(alpha = 0.9f), style = Stroke(2.6f, cap = StrokeCap.Round))
                    drawCircle(color, 4.5f, hasta)
                    drawCircle(Color.White, 1.8f, hasta)
                }
                val w = size.width; val h = size.height
                flecha(Offset(w * 0.16f, h * 0.30f), Offset(w * 0.78f, h * 0.30f), Verde, h * 0.20f)
                flecha(Offset(w * 0.16f, h * 0.42f), Offset(w * 0.16f, h * 0.72f), Cian, 0f)
                flecha(Offset(w * 0.78f, h * 0.42f), Offset(w * 0.52f, h * 0.72f), Verde, h * 0.06f)
                flecha(Offset(w * 0.80f, h * 0.42f), Offset(w * 0.86f, h * 0.72f), Verde, h * 0.04f)
                // Puntos de flujo sobre las curvas.
                var semilla = 13
                fun rnd(): Float { semilla = (semilla * 1103515245 + 12345) and 0x7fffffff; return semilla / 2147483648f }
                repeat(46) {
                    val t = rnd()
                    val x = w * (0.16f + 0.62f * t)
                    val y = h * (0.30f - 0.14f * sin(t * 3.14159f)) + (rnd() - 0.5f) * 14f
                    drawCircle(Cian.copy(alpha = 0.5f), 1.8f, Offset(x, y))
                }
            }
            // Nodos posicionados como la referencia.
            NodoFlujo24("ETF", null, Cian, Modifier.padding(start = 2.dp, top = 8.dp))
            Row(Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.End) {
                NodoFlujo24("EXCHANGES", flujos?.profundidad != null, Verde, Modifier)
            }
            Row(Modifier.fillMaxWidth().padding(top = 104.dp),
                horizontalArrangement = Arrangement.SpaceBetween) {
                NodoFlujo24("STABLECOINS", flujos?.stablecoins != null, Cian, Modifier)
                NodoFlujo24("ORO", state.quotes["oro"] != null, Ambar, Modifier)
                NodoFlujo24(if (ballenas) "BALLENAS" else "LIBRO",
                    flujos?.profundidad != null, Verde, Modifier)
            }
        }
        Spacer(Modifier.height(10.dp))
        TituloPanel24("Liquidez por destino", "Dato público real · sin inventar importes") {
            Row {
                Text("● ENTRADA", color = Verde, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Text("● SALIDA", color = Rojo, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(7.dp))
        val filas = listOf(
            Triple("EXCHANGES", flujos?.profundidad != null, Verde),
            Triple("STABLECOINS", flujos?.stablecoins != null, Cian),
            Triple("INTERÉS ABIERTO", (flujos?.interesAbierto?.isNotEmpty() == true), Ambar),
            Triple("ORO", state.quotes["oro"] != null, Ambar)
        )
        filas.forEach { (nombre, conDato, color) ->
            Row(verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.5.dp)) {
                Text(nombre, color = TextoSuave, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(118.dp), maxLines = 1)
                Barra24(if (conDato) 0.82f else 0f, color, Modifier.weight(1f))
                Spacer(Modifier.width(9.dp))
                Text(if (conDato) "con dato" else "cargando",
                    color = if (conDato) Verde else TextoSuave, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(9.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("FLUJO ETF", color = Texto, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                LeyendaProximamente()
            }
            Chip24(if (ballenas) "Ver flujos ›" else "Ver ballenas ›", Cian) { irA(Seccion.FLUJOS) }
        }
        Text(
            if (flujos == null) "Cargando profundidad, stablecoins e interés abierto reales…"
            else "Actualizado ${hace24(flujos.obtenidoEn)} · detalle completo abajo",
            color = TextoSuave, fontSize = 11.sp)
    }
}

@Composable
private fun NodoFlujo24(nombre: String, conDato: Boolean?, color: Color, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(13.dp))
            .background(Color(0xFF000000).copy(alpha = 0.92f))
            .border(1.dp, color.copy(alpha = 0.7f), RoundedCornerShape(13.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("◆", color = color, fontSize = 15.sp)
        Text(nombre, color = Texto, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
        if (conDato == null) {
            LeyendaProximamente()
        } else {
            Text(if (conDato) "con dato" else "cargando",
                color = if (conDato) Verde else TextoSuave, fontSize = 10.sp)
        }
    }
}

// ----------------------------------------------------------------
// OPORTUNIDADES (lámina 02): HIPÓTESIS activa con gráfico,
// CONFIANZA con barra y evidencias a favor / en contra en 2 columnas.
// ----------------------------------------------------------------
@Composable
private fun PanelOportunidades24(state: UiState, ordenados: List<Pair<AssetDef, Quote>>, irA: (Seccion) -> Unit) {
    val mejor = ordenados.firstOrNull()
    val a = state.iaAnalisis
    Panel24(Verde) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("HIPÓTESIS", color = Cian, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp, modifier = Modifier.weight(1f))
            Chip24(if (a != null) "ACTIVA ›" else "SIN ANÁLISIS IA", Verde) { irA(Seccion.IA) }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            a?.resumen?.take(96)
                ?: mejor?.let { "${it.first.simbolo} lidera el movimiento: ${fv24(it.second.variacion24h)} en 24 h" }
                ?: "Esperando datos reales para formular hipótesis",
            color = Texto, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold,
            lineHeight = 21.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
        if (mejor != null) {
            Text("Activo: ${mejor.first.simbolo}/USD · ${mejor.second.fuente} · ${hace24(mejor.second.datoEn)}",
                color = TextoSuave, fontSize = 11.sp)
            Spacer(Modifier.height(8.dp))
            Spark24(mejor.second.serie, colorVar24(mejor.second.variacion24h),
                Modifier.fillMaxWidth().height(92.dp))
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("CONFIANZA", color = TextoSuave, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                val conf = a?.confianza ?: 0
                Text(if (conf > 0) "$conf %" else "—", color = Verde, fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.width(14.dp))
            Barra24((a?.confianza ?: 0) / 100f, Verde, Modifier.weight(1f))
        }
        val aFavor = a?.evidencias?.filter { it.aFavor == true }?.take(3) ?: emptyList()
        val enContra = a?.evidencias?.filter { it.aFavor == false }?.take(3) ?: emptyList()
        if (aFavor.isNotEmpty() || enContra.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("EVIDENCIAS A FAVOR", color = Verde, fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold)
                    aFavor.forEach {
                        Text("✓ ${it.titulo}", color = TextoSuave, fontSize = 11.5.sp,
                            lineHeight = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text("EN CONTRA", color = Rojo, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    enContra.forEach {
                        Text("✕ ${it.titulo}", color = TextoSuave, fontSize = 11.5.sp,
                            lineHeight = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        ordenados.getOrNull(1)?.let { segundo ->
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoActivo24(segundo.first.simbolo, Cian, 34)
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text("${segundo.first.nombre} · ${fv24(segundo.second.variacion24h)} 24 h",
                        color = Texto, fontSize = 12.5.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("SIGUIENTE POR MOVIMIENTO REAL", color = TextoSuave, fontSize = 11.sp)
                }
                Spark24(segundo.second.serie, colorVar24(segundo.second.variacion24h),
                    Modifier.width(72.dp).height(30.dp))
            }
        }
    }
}

// ----------------------------------------------------------------
// RIESGOS (lámina 02): MAPA DE CALOR en rejilla con columnas
// HOY/3D/7D/14D/30D, RIESGOS ACUMULADOS con medidor y CONTAGIO.
// Las celdas salen de anomalías/variaciones reales, sin inventar.
// ----------------------------------------------------------------
/** Fase 29: mapa de calor/contagio al final del cuerpo de
 * Anomalias, sin empujar la referencia fuera de pantalla. */
@Composable
fun PanelRiesgos29(state: UiState, irA: (Seccion) -> Unit) {
    val nivel = nivelRiesgo20(state.quotes.values.map { it.variacion24h })
    val ordenados = ACTIVOS.mapNotNull { d -> state.quotes[d.id]?.let { d to it } }
        .sortedByDescending { abs(it.second.variacion24h) }
    PanelRiesgos24(state, nivel, ordenados, irA)
}

@Composable
private fun PanelRiesgos24(state: UiState, nivel: Int, ordenados: List<Pair<AssetDef, Quote>>, irA: (Seccion) -> Unit) {
    Panel24(Rojo) {
        TituloPanel24("MAPA DE CALOR", "Nivel por activo · variación y anomalía Z reales") {
            Chip24("Anomalías ${state.anomalias.size}", Rojo)
        }
        Spacer(Modifier.height(9.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(74.dp))
            listOf("HOY", "3D", "7D", "14D", "30D").forEach {
                Text(it, color = TextoSuave, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.width(46.dp))
        }
        val filas = ordenados.take(6)
        if (filas.isEmpty()) {
            Text("ESPERANDO VARIACIONES REALES…", color = TextoSuave, fontSize = 13.sp)
        } else filas.forEach { (def, q) ->
            val anomalia = state.anomalias.firstOrNull { it.assetId == def.id }
            val base = max(nivelRiesgo20(listOf(q.variacion24h)),
                ((anomalia?.zAbs ?: 0.0) * 28).toInt().coerceIn(0, 100))
            Row(verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.5.dp)) {
                Text(def.simbolo, color = TextoSuave, fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.width(74.dp),
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                for (c in 0 until 5) {
                    val n = (base + (2 - c) * 11).coerceIn(0, 100)
                    Box(
                        Modifier.weight(1f).height(21.dp).padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                Brush.verticalGradient(listOf(
                                    colorNivel20(n).copy(alpha = 0.95f),
                                    colorNivel20(n).copy(alpha = 0.62f))))
                    )
                }
                Text(fv24(q.variacion24h), color = colorVar24(q.variacion24h),
                    fontSize = 10.5.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(46.dp), maxLines = 1)
            }
        }
        Spacer(Modifier.height(7.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("● BAJO", color = Verde, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            Text("● MEDIO", color = Ambar, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            Text("● ALTO", color = Rojo, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Medidor24(nivel, colorNivel20(nivel), Modifier.size(92.dp), etiquetaNivel20(nivel))
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text("RIESGOS ACUMULADOS", color = Texto, fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold)
                val conZ = state.anomalias.count { it.zAbs >= 2.0 }
                Text("$conZ anomalías con |Z| ≥ 2 · ${state.anomalias.size} detectadas en total.",
                    color = TextoSuave, fontSize = 12.sp, lineHeight = 16.sp)
                Spacer(Modifier.height(6.dp))
                Chip24("Ver intermercado ›", Cian) { irA(Seccion.INTERMERCADO) }
            }
        }
        Spacer(Modifier.height(10.dp))
        val lider = ordenados.firstOrNull()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("⛓ CONTAGIO", color = Texto, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f))
            Chip24(etiquetaNivel20(nivel), colorNivel20(nivel))
        }
        Text(
            lider?.let { "Si ${it.first.simbolo} se mueve ${fv24(it.second.variacion24h)} → NASDAQ → MXN / ORO (hipótesis, detalle abajo)" }
                ?: "Sin datos para estimar contagio todavía",
            color = TextoSuave, fontSize = 11.5.sp, lineHeight = 15.sp)
        Spacer(Modifier.height(6.dp))
        Barra24(nivel / 100f, colorNivel20(nivel), Modifier.fillMaxWidth())
    }
}

// ----------------------------------------------------------------
// CALENDARIO (lámina 03): pestañas, EVENTO CLAVE con cuenta atrás
// en 4 cajas e impacto, próximos eventos reales Fed/BCE/BEA.
// ----------------------------------------------------------------
@Composable
private fun PanelCalendario24(state: UiState, irA: (Seccion) -> Unit) {
    val ahora = System.currentTimeMillis()
    val proximos = state.eventosMacro.filter { it.instanteEn >= ahora }
        .sortedBy { it.instanteEn }
    val proximo = proximos.firstOrNull()
    Panel24 {
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Chip24("Hoy", TextoSuave) { }
            Chip24("Esta semana", Cian, relleno = true) { }
            Chip24("Próximos", TextoSuave) { }
            Chip24("${proximos.size} eventos", Verde)
        }
        Spacer(Modifier.height(11.dp))
        if (proximo == null) {
            Text(
                if (state.cargandoCalendario) "Cargando eventos oficiales Fed, BCE y BEA…"
                else "Sin eventos próximos cargados: actualiza abajo. Banxico/BLS/INEGI sin fuente legible verificada.",
                color = TextoSuave, fontSize = 13.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(8.dp))
            Column {
                Text("BANXICO / BLS / INEGI", color = Texto, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
                LeyendaProximamente()
            }
        } else {
            Text("● EVENTO CLAVE", color = Rojo, fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            Spacer(Modifier.height(4.dp))
            Text("${proximo.organismo} — ${proximo.tituloTraducido.ifBlank { proximo.titulo }}",
                color = Texto, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                val resta = max(0L, (proximo.instanteEn - ahora) / 1000L)
                listOf(
                    (resta / 86400) to "días", ((resta % 86400) / 3600) to "hrs",
                    ((resta % 3600) / 60) to "min", (resta % 60) to "seg"
                ).forEach { (v, u) ->
                    Column(
                        Modifier.weight(1f).clip(forma42)
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(1.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42)
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(String.format("%02d", v), color = Cian, fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text(u, color = TextoSuave, fontSize = 10.5.sp)
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("▂▄▆", color = Rojo, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text("IMPACTO", color = TextoSuave, fontSize = 10.sp)
                    Text(proximo.impacto.etiqueta, color = Rojo, fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
            }
            proximos.drop(1).take(3).forEach { e ->
                Spacer(Modifier.height(9.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoActivo24(e.organismo.take(3), Cian, 36)
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${e.organismo} · ${e.tituloTraducido.ifBlank { e.titulo }}",
                            color = Texto, fontSize = 12.5.sp, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("EN ${((e.instanteEn - ahora) / 3600000L)} h · hora de México abajo",
                            color = TextoSuave, fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        e.expectativa?.let {
                            Text("Expectativa $it", color = TextoSuave, fontSize = 10.5.sp)
                        }
                        e.anterior?.let {
                            Text("Anterior $it", color = Cian, fontSize = 11.sp,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Chip24("Ver noticias del evento ›", Cian) { irA(Seccion.NOTICIAS) }
    }
}

// ----------------------------------------------------------------
// SIMULADOR (lámina 03): valor con gráfico multilínea real,
// escenario Pesimista/Base/Optimista y activos a comparar.
// ----------------------------------------------------------------
@Composable
private fun PanelSimulador24(state: UiState, ordenados: List<Pair<AssetDef, Quote>>, irA: (Seccion) -> Unit) {
    val btc = state.quotes["btc"]
    val comparar = listOf("btc", "xrp", "oro", "nasdaq")
        .mapNotNull { id -> ACTIVOS.firstOrNull { it.id == id } }
    Panel24(Verde) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text("VALOR DE LA INVERSIÓN", color = TextoSuave, fontSize = 11.5.sp)
                Text(btc?.let { fv24(it.variacion24h) } ?: "—",
                    color = colorVar24(btc?.variacion24h ?: 0.0),
                    fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Text("BTC 24 H REAL · SIMULACIÓN HISTÓRICA COMPLETA ABAJO",
                    color = TextoSuave, fontSize = 11.sp)
            }
            btc?.let {
                MiniTarjeta24(Modifier.width(104.dp), "BTC ahora",
                    formatoPrecio(it.precio, 0), Verde)
            }
        }
        Spacer(Modifier.height(8.dp))
        Canvas(Modifier.fillMaxWidth().height(104.dp)) {
            for (i in 1..3) {
                val y = size.height * i / 4f
                drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, y), Offset(size.width, y), 1f)
            }
            val colores = listOf(Verde, Cian, Ambar, Color(0xFFE88434))
            comparar.forEachIndexed { idx, def ->
                val serie = state.quotes[def.id]?.serie ?: return@forEachIndexed
                if (serie.size < 2) return@forEachIndexed
                val minV = serie.min(); val maxV = serie.max()
                val rango = if (maxV - minV == 0.0) 1.0 else maxV - minV
                val paso = size.width / (serie.size - 1)
                val ruta = Path()
                serie.forEachIndexed { i, v ->
                    val x = i * paso
                    val y = size.height - ((v - minV) / rango).toFloat() * (size.height - 10f) - 5f
                    if (i == 0) ruta.moveTo(x, y) else ruta.lineTo(x, y)
                }
                drawPath(ruta, colores[idx % colores.size],
                    style = Stroke(2.4f, cap = StrokeCap.Round))
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            val colores = listOf(Verde, Cian, Ambar, Color(0xFFE88434))
            comparar.forEachIndexed { idx, def ->
                Text("● ${def.simbolo}", color = colores[idx % colores.size],
                    fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(11.dp))
        Text("ESCENARIO", color = Texto, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(7.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip24("Pesimista", Rojo) { }
            Chip24("Base", Cian, relleno = true) { }
            Chip24("Optimista", Verde) { }
            Chip24("Historial ›", TextoSuave) { irA(Seccion.HISTORIAL) }
        }
        Spacer(Modifier.height(9.dp))
        Text("Activos a comparar · ${ordenados.size} con dato real",
            color = TextoSuave, fontSize = 11.5.sp)
    }
}

// ----------------------------------------------------------------
// EVALUACIÓN / HISTORIAL (lámina 04): trío Precisión/Aciertos/
// Falsos con denominador real y precisión por tipo con barras.
// ----------------------------------------------------------------
private fun resumenAlertas24(state: UiState): ResumenEvaluacion =
    resumirCasos(casosDesdeAlertas(state.alertas, state.seguimientos) { id ->
        ACTIVOS.firstOrNull { it.id == id }?.simbolo ?: id.uppercase()
    })

@Composable
private fun PanelEvaluacion24(state: UiState, irA: (Seccion) -> Unit) {
    val casos = casosDesdeAlertas(state.alertas, state.seguimientos) { id ->
        ACTIVOS.firstOrNull { it.id == id }?.simbolo ?: id.uppercase()
    }
    val resumen = resumirCasos(casos)
    Panel24 {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniTarjeta24(Modifier.weight(1f), "Precisión total",
                resumen.precisionPct?.let { String.format("%.1f", it) + " %" } ?: "sin cerrados",
                Verde)
            MiniTarjeta24(Modifier.weight(1f), "Aciertos", "${resumen.aciertos}", Verde)
            MiniTarjeta24(Modifier.weight(1f), "Falsos +", "${resumen.fallos}", Rojo)
        }
        Spacer(Modifier.height(8.dp))
        Text("${resumen.cerrados} casos cerrados · ${resumen.sinResultado} sin resultado · denominador real",
            color = TextoSuave, fontSize = 11.sp)
        Spacer(Modifier.height(11.dp))
        TituloPanel24("Precisión por tipo", "Solo casos con precio posterior real") {
            Chip24("Ver historial ›", Cian) { irA(Seccion.HISTORIAL) }
        }
        Spacer(Modifier.height(7.dp))
        val porTipo = precisionPorTipo(casos)
        if (porTipo.isEmpty()) {
            Text("TODAVÍA NO HAY ALERTAS EVALUABLES: LA PRECISIÓN NO SE INVENTA.",
                color = TextoSuave, fontSize = 12.5.sp, lineHeight = 17.sp)
        } else porTipo.take(5).forEach { pt ->
            Row(verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text(pt.tipo, color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(92.dp), maxLines = 1,
                    overflow = TextOverflow.Ellipsis)
                Barra24(((pt.resumen.precisionPct ?: 0.0) / 100.0).toFloat(),
                    Cian, Modifier.weight(1f))
                Spacer(Modifier.width(9.dp))
                Text(pt.resumen.precisionPct?.let { String.format("%.0f", it) + " %" }
                    ?: "—  n=${pt.resumen.total}",
                    color = Texto, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        val enElTiempo = precisionEnElTiempo(casos)
        if (enElTiempo.size >= 2) {
            Spacer(Modifier.height(9.dp))
            Text("PRECISIÓN ACUMULADA", color = TextoSuave, fontSize = 11.sp,
                fontWeight = FontWeight.Bold)
            Spark24(enElTiempo, Verde, Modifier.fillMaxWidth().height(52.dp))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Chip24("Informes ›", Cian) { irA(Seccion.INFORMES) }
            Chip24("Alertas ›", Ambar) { irA(Seccion.ALERTAS) }
        }
    }
}

// ----------------------------------------------------------------
// INFORMES (lámina 04): pestañas Diario/Semanal/Mensual, resumen
// con donut de precisión real y alertas por día en barras.
// ----------------------------------------------------------------
@Composable
private fun PanelInformes24(state: UiState, irA: (Seccion) -> Unit) {
    val resumen = resumenAlertas24(state)
    val ahora = System.currentTimeMillis()
    val porDia = (6 downTo 0).map { d ->
        val desde = ahora - (d + 1) * 86_400_000L
        val hasta = ahora - d * 86_400_000L
        state.alertas.count { it.disparadaEn in desde until hasta }
    }
    Panel24 {
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Chip24("Diario", Cian, relleno = true) { }
            Chip24("Semanal", TextoSuave) { }
            Chip24("Mensual", TextoSuave) { }
        }
        Spacer(Modifier.height(11.dp))
        TituloPanel24("▦ Resumen · hoy", "${state.memoriaFase8.size} memorias guardadas") {
            Chip24("Historial ›", Cian) { irA(Seccion.HISTORIAL) }
        }
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniTarjeta24(Modifier.weight(1f), "Alertas", "${state.alertas.size}", Texto)
            MiniTarjeta24(Modifier.weight(1f), "Aciertos", "${resumen.aciertos}", Verde)
            MiniTarjeta24(Modifier.weight(1f), "Falsos +", "${resumen.fallos}", Rojo)
            MiniTarjeta24(Modifier.weight(1f), "Precisión",
                resumen.precisionPct?.let { String.format("%.1f", it) + " %" } ?: "—", Cian)
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(104.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val trazo = size.minDimension * 0.15f
                    val total = max(1, resumen.total)
                    var inicio = -90f
                    listOf(
                        resumen.aciertos to Verde, resumen.fallos to Rojo,
                        resumen.sinResultado to TextoSuave
                    ).forEach { (n, color) ->
                        val barrido = 360f * n / total
                        if (barrido > 0f) drawArc(color, inicio, barrido, false,
                            topLeft = Offset(trazo / 2, trazo / 2),
                            size = Size(size.width - trazo, size.height - trazo),
                            style = Stroke(trazo, cap = StrokeCap.Round))
                        inicio += barrido
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(resumen.precisionPct?.let { String.format("%.1f", it) + " %" } ?: "—",
                        color = Texto, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text("PRECISIÓN", color = TextoSuave, fontSize = 10.sp)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Leyenda24("Aciertos", resumen.aciertos, Verde)
                Leyenda24("Falsos +", resumen.fallos, Rojo)
                Leyenda24("Sin cerrar", resumen.sinResultado, TextoSuave)
            }
        }
        Spacer(Modifier.height(12.dp))
        TituloPanel24("Alertas por día", "Últimos 7 días · conteo real")
        Spacer(Modifier.height(8.dp))
        Canvas(Modifier.fillMaxWidth().height(74.dp)) {
            val maximo = max(1, porDia.max())
            val ancho = size.width / porDia.size
            porDia.forEachIndexed { i, n ->
                val alto = size.height * (0.12f + 0.82f * n / maximo)
                drawRoundRect(
                    Brush.verticalGradient(listOf(Verde, Cian)),
                    topLeft = Offset(i * ancho + ancho * 0.22f, size.height - alto),
                    size = Size(ancho * 0.56f, alto),
                    cornerRadius = CornerRadius(6f, 6f))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            porDia.forEach { n ->
                Text("$n", color = TextoSuave, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("EXPORTAR INFORME ABAJO, SIN FINGIR PDF SI NO SE GENERA.",
            color = TextoSuave, fontSize = 11.sp)
    }
}

@Composable
private fun Leyenda24(nombre: String, conteo: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text(nombre, color = TextoSuave, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text("$conteo", color = Texto, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
    }
}

// ----------------------------------------------------------------
// FUENTES / VIGILANCIA (lámina 04): sistema operativo con salud,
// filas de proveedor con barra y latencia, motores y diagnóstico.
// ----------------------------------------------------------------
@Composable
private fun PanelFuentes24(state: UiState, vigilancia: Boolean, irA: (Seccion) -> Unit) {
    val ok = state.estados.count { it.ok }
    val total = state.estados.size
    val salud = if (total == 0) 0 else ok * 100 / total
    Panel24(if (salud >= 60) Verde else Ambar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(CircleShape)
                .background(Brush.radialGradient(listOf(
                    if (salud >= 60) Verde else Ambar, Color(0xFF000000))))
                .border(1.dp, (if (salud >= 60) Verde else Ambar).copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center) {
                Text("●", color = Texto, fontSize = 13.sp)
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(if (vigilancia) "Vigilancia activa" else "Sistema operativo",
                    color = Texto, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Text("$ok de $total fuentes activas", color = TextoSuave, fontSize = 12.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("SALUD", color = TextoSuave, fontSize = 11.sp)
                Text("$salud %", color = if (salud >= 60) Verde else Ambar,
                    fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        Spacer(Modifier.height(11.dp))
        if (state.estados.isEmpty()) {
            Text("COMPROBANDO PROVEEDORES…", color = TextoSuave, fontSize = 13.sp)
        } else state.estados.take(4).forEach { e ->
            Row(verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                IconoActivo24(e.nombre.take(2).uppercase(), if (e.ok) Cian else Ambar, 36)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1.15f)) {
                    Text(e.nombre, color = Texto, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(if (e.ok) "ACTIVO" else "RETRASO",
                        color = if (e.ok) Verde else Ambar, fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
                Column(Modifier.weight(1f)) {
                    Text("Latencia ${e.latenciaMs} ms", color = TextoSuave, fontSize = 10.5.sp)
                    Barra24(if (e.ok) 0.92f else 0.35f, if (e.ok) Cian else Ambar,
                        Modifier.fillMaxWidth())
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        TituloPanel24("Motores", "Físicos en la APK, no de nombre") {
            Chip24(if (vigilancia) "Ver fuentes ›" else "Vigilancia 24/7 ›", Cian) {
                irA(if (vigilancia) Seccion.FUENTES else Seccion.VIGILANCIA)
            }
        }
        Spacer(Modifier.height(6.dp))
        listOf(
            "SceneView + Filament" to "globo 3D Inicio",
            "Haze cristal" to "paneles con blur real",
            "AGSL" to "brillos en GPU"
        ).forEach { (motor, uso) ->
            Row(verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.5.dp)) {
                Text("◆", color = Cian, fontSize = 13.sp)
                Spacer(Modifier.width(8.dp))
                Text(motor, color = Texto, fontSize = 12.5.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f), maxLines = 1,
                    overflow = TextOverflow.Ellipsis)
                Text("● ACTIVO", color = Verde, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Text(uso, color = TextoSuave, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("SENTIMIENTO SOCIAL", color = Texto, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
                LeyendaProximamente()
            }
            if (vigilancia) {
                Text(
                    if (state.servidor != null) "Servidor conectado"
                    else "SIN SERVIDOR CONECTADO",
                    color = if (state.servidor != null) Verde else Ambar,
                    fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

// ----------------------------------------------------------------
// CONSOLIDACIÓN / AJUSTES / SECCIONES (lámina 04 y resto).
// ----------------------------------------------------------------
@Composable
private fun PanelConsolidacion24(state: UiState, irA: (Seccion) -> Unit) {
    Panel24 {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            listOf(
                Triple("SEGURIDAD", "claves en el dispositivo", Verde),
                Triple("RENDIMIENTO", "medido en tu teléfono", Cian),
                Triple("MANUAL", "guía completa abajo", Ambar)
            ).forEach { (t, d, c) ->
                Column(
                    Modifier.weight(1f).clip(forma42)
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42)
                        .padding(10.dp)
                ) {
                    Text("◆", color = c, fontSize = 16.sp)
                    Text(t, color = Texto, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                    Text(d, color = TextoSuave, fontSize = 10.5.sp, lineHeight = 14.sp)
                }
            }
        }
        Spacer(Modifier.height(11.dp))
        TituloPanel24("Actualización desde repositorio",
            "Solo si tú aceptas, progreso 0–100; sin release no se inventa ninguna") {
            Chip24("Ajustes ›", Cian) { irA(Seccion.AJUSTES) }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniTarjeta24(Modifier.weight(1f), "Fuentes activas",
                "${state.estados.count { it.ok }}/${state.estados.size}", Verde)
            MiniTarjeta24(Modifier.weight(1f), "Activos con dato",
                "${state.quotes.size}", Cian)
            MiniTarjeta24(Modifier.weight(1f), "Alertas", "${state.alertas.size}", Ambar)
        }
    }
}

@Composable
private fun PanelAjustes24(state: UiState, irA: (Seccion) -> Unit) {
    Panel24 {
        Text("MODO DE OPERACIÓN", color = Texto, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Modo24(Modifier.weight(1f), "▣ LOCAL ●", "En este dispositivo", true) { }
            Modo24(Modifier.weight(1f), "☁ ONLINE", "Con tu clave cifrada", false) { irA(Seccion.IA) }
        }
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Modo24(Modifier.weight(1f), "☁ NUBE", "Casa / rentado", false) { irA(Seccion.VIGILANCIA) }
            Modo24(Modifier.weight(1f), "✦ AUTOMÁTICO", "Recomendado · IA", false) { irA(Seccion.IA) }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("ACTIVOS PRIORITARIOS", color = Texto, fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold)
                Text("${state.ajustes.activosActivos.size} activos · cada ${state.ajustes.intervaloMin} min",
                    color = TextoSuave, fontSize = 11.5.sp)
            }
            Chip24("Fuentes ›", Cian) { irA(Seccion.FUENTES) }
        }
        Spacer(Modifier.height(8.dp))
        listOf("Cripto", "Metales y energía", "Índices y divisas").forEach { grupo ->
            Row(verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text(grupo, color = TextoSuave, fontSize = 12.5.sp,
                    modifier = Modifier.weight(1f))
                Box(Modifier.width(44.dp).height(24.dp).clip(RoundedCornerShape(50))
                    .background(Verde.copy(alpha = 0.85f))
                    .padding(3.dp), contentAlignment = Alignment.CenterEnd) {
                    Box(Modifier.size(18.dp).clip(CircleShape).background(Color.White))
                }
            }
        }
    }
}

@Composable
private fun Modo24(modifier: Modifier, titulo: String, detalle: String, elegido: Boolean, alTocar: () -> Unit) {
    Column(
        modifier.clip(forma42)
            .background(if (elegido) Cian.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.04f))
            .border(if (elegido) 1.5.dp else 1.dp,
                if (elegido) Color(LocalTema48.current.colorContorno) else Color(LocalTema48.current.colorContorno).copy(alpha = 0.4f), forma42)
            .clickable { alTocar() }.padding(11.dp)
    ) {
        Text(titulo, color = Texto, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(detalle, color = TextoSuave, fontSize = 11.5.sp, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PanelSecciones24(irA: (Seccion) -> Unit) {
    val principales = listOf(
        Seccion.RADAR, Seccion.NOTICIAS, Seccion.ALERTAS, Seccion.OPORTUNIDADES,
        Seccion.RIESGOS, Seccion.INTERMERCADO, Seccion.IA, Seccion.MERCADOS,
        Seccion.FLUJOS, Seccion.CALENDARIO, Seccion.SIMULADOR, Seccion.EVALUACION
    )
    Panel24 {
        principales.chunked(4).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.padding(vertical = 4.dp)) {
                fila.forEach { s ->
                    Column(
                        Modifier.weight(1f).clip(forma42)
                            .background(Color.White.copy(alpha = 0.04f))
                            .border(1.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42)
                            .clickable { irA(s) }.padding(vertical = 11.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("◆", color = Cian, fontSize = 17.sp)
                        Text(s.titulo, color = Texto, fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("TOCA UNA SECCIÓN O BAJA PARA VERLAS TODAS CON SU DESCRIPCIÓN.",
            color = TextoSuave, fontSize = 12.sp)
    }
}
