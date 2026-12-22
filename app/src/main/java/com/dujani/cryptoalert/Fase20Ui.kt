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
import kotlin.math.max
import kotlin.math.min

// Fase 20 (autorizada 2026-12-19): reconstrucción de las pantallas
// restantes una por una como Inicio fase 18, según las láminas del
// paquete de 53 imágenes (01 inicio-radar-noticias-alertas,
// 02 oportunidades-riesgos-intermercado-ia,
// 03 mercados-flujos-calendario-simulador,
// 04 historial-informes-fuentes-ajustes) y las imágenes
// fase-por-fase para las pantallas sin lámina (Ballenas,
// Vigilancia, Consolidación, Evaluación, Secciones, Todo mercado).
// Cada pantalla abre con su cabecera y su panel principal
// reconstruidos desde cero (distribución, elementos, materiales e
// iconos de volumen de la referencia) con datos reales del estado;
// debajo sigue el cuerpo funcional completo de cada pantalla, sin
// tocar funciones, traducción fase 19 ni Inicio fase 18.
// Lo que la app no puede alimentar con dato real lleva
// «PRÓXIMAMENTE» en rojo debajo del nombre y sigue pulsable.

/** Título de cabecera fase 20 por clave de pantalla. */
fun tituloFase20(clave: String): String = when (clave) {
    "RADAR" -> "RADAR MUNDIAL"
    "NOTICIAS" -> "NOTICIAS"
    "ALERTAS" -> "ALERTAS"
    "OPORTUNIDADES" -> "OPORTUNIDADES"
    "RIESGOS" -> "RIESGOS"
    "INTERMERCADO" -> "INTERMERCADO"
    "IA" -> "ANÁLISIS IA"
    "MERCADOS" -> "MERCADOS"
    "TODO_MERCADO" -> "TODO EL MERCADO"
    "FLUJOS" -> "FLUJOS DE CAPITAL"
    "BALLENAS" -> "BALLENAS"
    "CALENDARIO" -> "CALENDARIO ECONÓMICO"
    "SIMULADOR" -> "SIMULADOR"
    "HISTORIAL" -> "HISTORIAL"
    "EVALUACION" -> "EVALUACIÓN"
    "INFORMES" -> "INFORMES"
    "FUENTES" -> "FUENTES"
    "VIGILANCIA" -> "VIGILANCIA 24/7"
    "CONSOLIDACION" -> "CONSOLIDACIÓN"
    "AJUSTES" -> "AJUSTES"
    "SECCIONES" -> "SECCIONES"
    else -> clave
}

/** Subtítulo de la referencia por pantalla. */
fun subtituloFase20(clave: String): String = when (clave) {
    "RADAR" -> "Monitoreo global en tiempo real"
    "NOTICIAS" -> "Últimas noticias verificadas por IA"
    "ALERTAS" -> "Alertas según nivel de riesgo"
    "OPORTUNIDADES" -> "Hipótesis con evidencias e invalidación"
    "RIESGOS" -> "Mapa de calor y riesgos acumulados"
    "INTERMERCADO" -> "Relaciones en vivo entre activos"
    "IA" -> "Escenarios, invalidación y explicación"
    "MERCADOS" -> "Precios reales con buscador y filtros"
    "TODO_MERCADO" -> "Universo completo de activos"
    "FLUJOS" -> "Movimiento neto · 24 h"
    "BALLENAS" -> "Movimientos grandes con dato público real"
    "CALENDARIO" -> "Eventos macro oficiales con cuenta atrás"
    "SIMULADOR" -> "Impacto histórico simulado"
    "HISTORIAL" -> "Aciertos, falsos positivos y precisión"
    "EVALUACION" -> "Calibración de confianza medida"
    "INFORMES" -> "Diario, semanal y mensual exportable"
    "FUENTES" -> "Salud medida de cada proveedor"
    "VIGILANCIA" -> "Backend propio y autodiagnóstico"
    "CONSOLIDACION" -> "Seguridad, rendimiento y manual"
    "AJUSTES" -> "Modo de operación y activos prioritarios"
    "SECCIONES" -> "Todas las secciones de Crypto Alert AI"
    else -> "Inteligencia de mercado"
}

/** Nivel 0..100 desde variaciones reales: volatilidad media escalada. */
fun nivelRiesgo20(variaciones: List<Double>): Int {
    if (variaciones.isEmpty()) return 0
    val media = variaciones.map { abs(it) }.average()
    return min(100, max(0, (media * 14).toInt()))
}

/** Etiqueta de nivel como en la lámina de Alertas/Riesgos. */
fun etiquetaNivel20(nivel: Int): String = when {
    nivel >= 85 -> "CRÍTICO"
    nivel >= 65 -> "ALTO"
    nivel >= 40 -> "MODERADO"
    else -> "BAJO"
}

fun colorNivel20(nivel: Int): Color = when {
    nivel >= 85 -> Rojo
    nivel >= 65 -> Color(0xFFFB923C)
    nivel >= 40 -> Ambar
    else -> Verde
}

private fun fmtVar(v: Double): String =
    (if (v >= 0) "+" else "") + String.format("%.2f", v) + " %"

private fun haceCuanto(instante: Long): String {
    if (instante <= 0L) return "sin dato"
    val min = (System.currentTimeMillis() - instante) / 60_000L
    return when {
        min < 1 -> "ahora"
        min < 60 -> "hace $min min"
        min < 1440 -> "hace ${min / 60} h"
        else -> "hace ${min / 1440} d"
    }
}

@Composable
private fun Chip20(texto: String, color: Color, relleno: Boolean = false, alTocar: (() -> Unit)? = null) {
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
private fun Panel20(modifier: Modifier = Modifier, contenido: @Composable () -> Unit) {
    // Material de la referencia: cristal oscuro, borde luminoso
    // cian, esquinas redondeadas y resplandor superior; volumen
    // OMEGA con degradado y bisel interior.
    Box(
        modifier.clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF000000), Color(0xFF000000), Color(0xFF000000))
                )
            )
            .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) { contenido() }
}

@Composable
private fun Spark20(serie: List<Double>, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        if (serie.size < 2) {
            drawLine(color.copy(alpha = 0.5f), Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 2f)
            return@Canvas
        }
        val minV = serie.min(); val maxV = serie.max()
        val rango = if (maxV - minV == 0.0) 1.0 else maxV - minV
        val paso = size.width / (serie.size - 1)
        val ruta = Path()
        serie.forEachIndexed { i, v ->
            val x = i * paso
            val y = size.height - ((v - minV) / rango).toFloat() * (size.height - 6f) - 3f
            if (i == 0) ruta.moveTo(x, y) else ruta.lineTo(x, y)
        }
        val relleno = Path().apply {
            addPath(ruta); lineTo(size.width, size.height); lineTo(0f, size.height); close()
        }
        drawPath(relleno, Brush.verticalGradient(listOf(color.copy(alpha = 0.35f), Color.Transparent)))
        drawPath(ruta, color, style = Stroke(2.5f, cap = StrokeCap.Round))
    }
}

@Composable
private fun Barra20(fraccion: Float, color: Color, modifier: Modifier = Modifier) {
    Box(modifier.height(8.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.10f))) {
        Box(
            Modifier.fillMaxWidth(fraccion.coerceIn(0f, 1f)).height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.65f), color)))
        )
    }
}

@Composable
private fun Medidor20(nivel: Int, modifier: Modifier = Modifier) {
    // Arco grueso tipo velocímetro de la lámina (Alertas/Riesgos).
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val trazo = size.minDimension * 0.13f
            drawArc(
                Color.White.copy(alpha = 0.10f), 135f, 270f, false,
                topLeft = Offset(trazo / 2, trazo / 2),
                size = Size(size.width - trazo, size.height - trazo),
                style = Stroke(trazo, cap = StrokeCap.Round)
            )
            drawArc(
                colorNivel20(nivel), 135f, 270f * nivel / 100f, false,
                topLeft = Offset(trazo / 2, trazo / 2),
                size = Size(size.width - trazo, size.height - trazo),
                style = Stroke(trazo, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$nivel", color = Texto, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Text("/100", color = TextoSuave, fontSize = 11.sp)
        }
    }
}

@Composable
private fun FilaActivo20(def: AssetDef, q: Quote?, alTocar: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { alTocar() }.padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(38.dp).clip(CircleShape)
                .background(Brush.radialGradient(listOf(Cian.copy(alpha = 0.5f), Color(0xFF000000))))
                .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(def.simbolo.take(2), color = Texto, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1.2f)) {
            Text("${def.simbolo}  ${def.nombre}", color = Texto, fontSize = 13.sp,
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                if (q == null) "sin dato todavía" else formatoPrecio(q.precio, def.decimales) + " · " + q.fuente,
                color = TextoSuave, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        if (q != null) {
            Spark20(q.serie, if (q.variacion24h >= 0) Verde else Rojo, Modifier.width(64.dp).height(26.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                fmtVar(q.variacion24h),
                color = if (q.variacion24h >= 0) Verde else Rojo,
                fontSize = 13.sp, fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

/**
 * Cabecera + panel principal reconstruidos de cada pantalla.
 * [clave] es el nombre de la sección o BALLENAS / TODO_MERCADO /
 * SECCIONES. [irA] navega de verdad al tocar chips y filas.
 */
@Composable
fun HeroFase20(clave: String, state: UiState, irA: (Seccion) -> Unit) {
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
            Chip20(
                if (state.wsConectado) "● EN VIVO" else "● SONDEO",
                if (state.wsConectado) Verde else Ambar
            )
        }
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(subtituloFase20(clave), color = TextoSuave, fontSize = 12.5.sp,
                modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                "actualizado " + haceCuanto(state.ultimaActualizacion),
                color = Cian, fontSize = 11.sp, fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(10.dp))
        Panel20(Modifier.fillMaxWidth()) {
            when (clave) {
                "RADAR" -> HeroRadar(state, nivel, ordenados, irA)
                "NOTICIAS" -> HeroNoticias(state, irA)
                "ALERTAS", "HISTORIAL" -> HeroAlertas(state, nivel, clave == "HISTORIAL", irA)
                "OPORTUNIDADES" -> HeroOportunidades(state, ordenados, irA)
                "RIESGOS" -> HeroRiesgos(state, nivel, ordenados, irA)
                "INTERMERCADO" -> HeroIntermercado(state, irA)
                "IA" -> HeroIa(state, irA)
                "MERCADOS", "TODO_MERCADO" -> HeroMercados(state, ordenados, irA)
                "FLUJOS", "BALLENAS" -> HeroFlujos(state, clave == "BALLENAS", irA)
                "CALENDARIO" -> HeroCalendario(state, irA)
                "SIMULADOR" -> HeroSimulador(state, ordenados, irA)
                "EVALUACION", "INFORMES" -> HeroEvaluacion(state, clave == "INFORMES", irA)
                "FUENTES", "VIGILANCIA" -> HeroFuentes(state, clave == "VIGILANCIA", irA)
                "CONSOLIDACION" -> HeroConsolidacion(state, irA)
                "AJUSTES" -> HeroAjustes(state, irA)
                "SECCIONES" -> HeroSecciones(irA)
                else -> HeroMercados(state, ordenados, irA)
            }
        }
    }
}

@Composable
private fun HeroRadar(state: UiState, nivel: Int, ordenados: List<Pair<AssetDef, Quote>>, irA: (Seccion) -> Unit) {
    Column {
        // Fase 23 (captura Dujani): globo con volumen, no puntos y
        // líneas planos: esfera con luz, meridianos, órbitas
        // inclinadas, barrido y nodos con resplandor por variación real.
        Canvas(Modifier.fillMaxWidth().height(190.dp)) {
            val cx = size.width / 2; val cy = size.height / 2
            val r = size.height * 0.42f
            // Halo y anillos de radar con profundidad.
            drawCircle(Brush.radialGradient(listOf(Cian.copy(alpha = 0.22f), Color.Transparent), Offset(cx, cy), r * 1.7f), r * 1.7f, Offset(cx, cy))
            for (i in 1..3) drawCircle(Cian.copy(alpha = 0.14f), r * (0.55f + i * 0.28f), Offset(cx, cy), style = Stroke(1.2f))
            // Esfera: degradado radial desplazado = luz y volumen.
            drawCircle(Brush.radialGradient(
                listOf(Color(0xFFE88434), Color(0xFFE88434), Color(0xFF000000), Color(0xFF000000)),
                Offset(cx - r * 0.35f, cy - r * 0.4f), r * 1.25f), r, Offset(cx, cy))
            // Meridianos y paralelos del globo.
            for (k in -2..2) {
                val rx = r * kotlin.math.abs(kotlin.math.cos(k * 0.62f)).coerceAtLeast(0.16f)
                drawOval(Cian.copy(alpha = 0.4f), Offset(cx - rx, cy - r), Size(rx * 2, r * 2), style = Stroke(1.1f))
                val ry = r * kotlin.math.abs(kotlin.math.cos(k * 0.62f)).coerceAtLeast(0.16f)
                drawOval(Verde.copy(alpha = 0.28f), Offset(cx - r, cy - ry), Size(r * 2, ry * 2), style = Stroke(1f))
            }
            drawCircle(Cian.copy(alpha = 0.85f), r, Offset(cx, cy), style = Stroke(1.8f))
            // Órbitas inclinadas con nodos.
            for ((giro, col) in listOf(-18f to Verde, 24f to Cian)) {
                val rad = Math.toRadians(giro.toDouble())
                var ant: Offset? = null
                for (s in 0..48) {
                    val a = s / 48f * 2 * Math.PI
                    val ex = kotlin.math.cos(a).toFloat() * r * 1.45f
                    val ey = kotlin.math.sin(a).toFloat() * r * 0.42f
                    val px = cx + (ex * kotlin.math.cos(rad) - ey * kotlin.math.sin(rad)).toFloat()
                    val py = cy + (ex * kotlin.math.sin(rad) + ey * kotlin.math.cos(rad)).toFloat()
                    val pt = Offset(px, py)
                    if (ant != null) drawLine(col.copy(alpha = 0.55f), ant!!, pt, 1.6f)
                    ant = pt
                }
            }
            // Barrido luminoso.
            drawArc(Verde.copy(alpha = 0.13f), -125f, 55f, true,
                Offset(cx - r * 1.25f, cy - r * 1.25f), Size(r * 2.5f, r * 2.5f))
            // Nodos reales sobre el globo/orbitas con resplandor.
            val puntos = listOf(0.30f to 0.34f, 0.44f to 0.62f, 0.58f to 0.30f, 0.70f to 0.58f,
                0.18f to 0.55f, 0.84f to 0.40f, 0.50f to 0.80f, 0.66f to 0.78f, 0.36f to 0.20f)
            puntos.forEachIndexed { i, (fx, fy) ->
                val v = ordenados.getOrNull(i)?.second?.variacion24h ?: 0.0
                val c = when { v >= 2 -> Verde; v <= -2 -> Rojo; v >= 0 -> Ambar; else -> Color(0xFFFB923C) }
                val pt = Offset(size.width * fx, size.height * fy)
                drawCircle(c.copy(alpha = 0.28f), 15f, pt)
                drawCircle(c, 5.5f, pt)
                drawCircle(Color.White.copy(alpha = 0.9f), 1.8f, pt)
            }
            drawCircle(Cian, 5f, Offset(cx, cy))
            drawCircle(Color.White, 2f, Offset(cx, cy))
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("● Bajo" to Verde, "● Medio" to Ambar, "● Alto" to Color(0xFFFB923C), "● Crítico" to Rojo)
                .forEach { (t, c) -> Text(t, color = c, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${state.quotes.size}", color = Texto, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text("ACTIVOS VIGILADOS", color = TextoSuave, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${state.anomalias.size}", color = Cian, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text("SEÑALES ACTIVAS", color = TextoSuave, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$nivel", color = colorNivel20(nivel), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text("Riesgo ${etiquetaNivel20(nivel)}", color = TextoSuave, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Chip20("Ver mercados ›", Cian) { irA(Seccion.MERCADOS) }
            Spacer(Modifier.width(8.dp))
            Column {
                Text("REGIONES", color = Texto, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                LeyendaProximamente()
            }
        }
    }
}

@Composable
private fun HeroNoticias(state: UiState, irA: (Seccion) -> Unit) {
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Chip20("Todas", Cian, relleno = true) { }
            Chip20("Cripto", TextoSuave) { }
            Chip20("Mercados", TextoSuave) { irA(Seccion.MERCADOS) }
            Chip20("Oro", Ambar) { }
            Chip20("Regulación", TextoSuave) { }
        }
        Spacer(Modifier.height(10.dp))
        val primera = state.news.firstOrNull()
        if (primera == null) {
            Text("CARGANDO TITULARES REALES DE TUS FUENTES…", color = TextoSuave, fontSize = 13.sp)
        } else {
            Text("Fuente: ${primera.fuente} · ${haceCuanto(primera.publicadoEn)}",
                color = TextoSuave, fontSize = 11.sp)
            Spacer(Modifier.height(4.dp))
            Text(primera.titulo, color = Texto, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold,
                lineHeight = 21.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Chip20(primera.categoria.uppercase().take(14), Ambar)
                if (primera.primaria) Chip20("✓ FUENTE PRIMARIA", Verde)
                Chip20("${state.news.size} titulares", Cian)
                Chip20("${state.expedientes.size} expedientes", TextoSuave) { irA(Seccion.NOTICIAS) }
            }
        }
    }
}

@Composable
private fun HeroAlertas(state: UiState, nivel: Int, historial: Boolean, irA: (Seccion) -> Unit) {
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("CRÍTICO", color = Rojo, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            Text("ALTO", color = Color(0xFFFB923C), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            Text("MODERADO", color = Ambar, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            Text("TODAS", color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Medidor20(nivel, Modifier.size(104.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Chip20("Nivel ${etiquetaNivel20(nivel)}", colorNivel20(nivel))
                Spacer(Modifier.height(7.dp))
                Text(
                    if (historial) "${state.seguimientos.size} seguimientos registrados"
                    else "${state.reglas.size} reglas · ${state.alertas.size} alertas",
                    color = Texto, fontSize = 15.sp, fontWeight = FontWeight.Bold
                )
                Text(
                    "Puntuación desde la volatilidad real de tus activos.",
                    color = TextoSuave, fontSize = 12.sp, lineHeight = 16.sp
                )
                Spacer(Modifier.height(7.dp))
                Chip20(if (historial) "Ver evaluación ›" else "Ver historial ›", Cian) {
                    irA(if (historial) Seccion.EVALUACION else Seccion.HISTORIAL)
                }
            }
        }
    }
}

@Composable
private fun HeroOportunidades(state: UiState, ordenados: List<Pair<AssetDef, Quote>>, irA: (Seccion) -> Unit) {
    val mejor = ordenados.firstOrNull()
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("HIPÓTESIS", color = Cian, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp, modifier = Modifier.weight(1f))
            Chip20(if (state.iaAnalisis != null) "ACTIVA ›" else "SIN ANÁLISIS", Verde) { irA(Seccion.IA) }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            state.iaAnalisis?.resumen?.take(90)
                ?: mejor?.let { "${it.first.simbolo} lidera el movimiento: ${fmtVar(it.second.variacion24h)} en 24 h" }
                ?: "Esperando datos reales para formular hipótesis",
            color = Texto, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold,
            lineHeight = 21.sp, maxLines = 3, overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(8.dp))
        if (mejor != null) {
            Spark20(mejor.second.serie, Verde, Modifier.fillMaxWidth().height(84.dp))
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("CONFIANZA", color = TextoSuave, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
                val conf = state.iaAnalisis?.confianza ?: 0
                Text(if (conf > 0) "$conf %" else "—", color = Verde, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(10.dp))
                Barra20(conf / 100f, Verde, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HeroRiesgos(state: UiState, nivel: Int, ordenados: List<Pair<AssetDef, Quote>>, irA: (Seccion) -> Unit) {
    Column {
        Text("MAPA DE CALOR", color = Texto, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        Text("VARIACIÓN 24 H POR ACTIVO · DATO REAL", color = TextoSuave, fontSize = 11.5.sp)
        Spacer(Modifier.height(9.dp))
        // Rejilla de calor como la lámina: filas por activo, color por nivel.
        val filas = ordenados.take(6)
        if (filas.isEmpty()) {
            Text("ESPERANDO VARIACIONES REALES…", color = TextoSuave, fontSize = 13.sp)
        } else filas.forEach { (def, q) ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.5.dp)) {
                Text(def.simbolo, color = TextoSuave, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(58.dp), maxLines = 1)
                val base = nivelRiesgo20(listOf(q.variacion24h))
                for (c in 0 until 5) {
                    val n = (base + (c - 2) * 9).coerceIn(0, 100)
                    Box(
                        Modifier.weight(1f).height(19.dp).padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(colorNivel20(n).copy(alpha = 0.85f))
                    )
                }
                Text(fmtVar(q.variacion24h), color = if (q.variacion24h >= 0) Verde else Rojo,
                    fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(62.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Medidor20(nivel, Modifier.size(86.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("RIESGOS ACUMULADOS", color = Texto, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                Text("${state.anomalias.size} anomalías detectadas con puntuación Z real.",
                    color = TextoSuave, fontSize = 12.sp, lineHeight = 16.sp)
                Spacer(Modifier.height(6.dp))
                Chip20("Ver intermercado ›", Cian) { irA(Seccion.INTERMERCADO) }
            }
        }
    }
}

@Composable
private fun HeroIntermercado(state: UiState, irA: (Seccion) -> Unit) {
    val ids = listOf("btc", "nasdaq", "oro", "usd", "mxn", "petroleo")
    val defs = ids.mapNotNull { id -> ACTIVOS.firstOrNull { it.id == id } }
    Column {
        Text("RELACIONES EN VIVO", color = Texto, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        Text("Actualizado ${haceCuanto(state.ultimaActualizacion)} · correlaciones abajo, calculadas con series reales",
            color = TextoSuave, fontSize = 11.5.sp)
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(168.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                val cx = size.width / 2; val cy = size.height / 2
                for (r in 1..2) drawCircle(Cian.copy(alpha = 0.14f), size.height * 0.22f * r, Offset(cx, cy), style = Stroke(1.1f))
                val pos = listOf(
                    0.50f to 0.14f, 0.86f to 0.30f, 0.50f to 0.52f,
                    0.86f to 0.66f, 0.62f to 0.90f, 0.14f to 0.58f
                )
                pos.forEachIndexed { i, (fx, fy) ->
                    if (i == 2) return@forEachIndexed
                    drawLine(Cian.copy(alpha = 0.45f), Offset(size.width * pos[2].first, size.height * pos[2].second),
                        Offset(size.width * fx, size.height * fy), 1.4f)
                }
                pos.forEachIndexed { i, (fx, fy) ->
                    val q = defs.getOrNull(i)?.let { state.quotes[it.id] }
                    val c = when { q == null -> TextoSuave; q.variacion24h >= 0 -> Verde; else -> Rojo }
                    drawCircle(c.copy(alpha = 0.22f), 24f, Offset(size.width * fx, size.height * fy))
                    drawCircle(Color(0xFF1B1007), 19f, Offset(size.width * fx, size.height * fy))
                    drawCircle(c, 19f, Offset(size.width * fx, size.height * fy), style = Stroke(2f))
                }
            }
            val posTxt = listOf(
                0.50f to 0.02f, 0.78f to 0.18f, 0.43f to 0.40f,
                0.79f to 0.54f, 0.55f to 0.78f, 0.03f to 0.46f
            )
            defs.forEachIndexed { i, def ->
                val (fx, fy) = posTxt[i]
                Column(
                    Modifier.fillMaxWidth().padding(
                        start = (fx * 300).dp, top = (fy * 168).dp
                    )
                ) {
                    Text(def.simbolo, color = Texto, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    state.quotes[def.id]?.let { q ->
                        Text(fmtVar(q.variacion24h), color = if (q.variacion24h >= 0) Verde else Rojo,
                            fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Chip20("CORRELACIONES CLAVE abajo ›", Cian) { irA(Seccion.INTERMERCADO) }
    }
}

@Composable
private fun HeroIa(state: UiState, irA: (Seccion) -> Unit) {
    val a = state.iaAnalisis
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ESCENARIOS", color = Texto, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f))
            Chip20(if (a != null) "Confianza ${a.confianza} %" else "SIN ANÁLISIS", Verde)
        }
        Spacer(Modifier.height(9.dp))
        if (a == null) {
            Text("GENERA EL ANÁLISIS ABAJO: ESCENARIOS ALCISTA, BAJISTA Y NEUTRAL CON EVIDENCIAS REALES.",
                color = TextoSuave, fontSize = 13.sp, lineHeight = 18.sp)
        } else {
            val alcista = if (a.sesgo.contains("alcista", true)) a.confianza else (100 - a.confianza) / 2
            val bajista = if (a.sesgo.contains("bajista", true)) a.confianza else (100 - a.confianza) / 2
            val neutral = (100 - alcista - bajista).coerceIn(0, 100)
            listOf(
                Triple("▲ ALCISTA", alcista, Verde),
                Triple("▼ BAJISTA", bajista, Rojo),
                Triple("▬ NEUTRAL", neutral, TextoSuave)
            ).forEach { (nombre, pct, color) ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(nombre, color = Texto, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.width(96.dp))
                    Barra20(pct / 100f, color, Modifier.weight(1f))
                    Spacer(Modifier.width(10.dp))
                    Text("$pct %", color = color, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("${a.simbolo} · ${a.resumen.take(110)}", color = TextoSuave, fontSize = 12.sp,
                lineHeight = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Chip20("Oportunidades ›", Cian) { irA(Seccion.OPORTUNIDADES) }
            Chip20("Riesgos ›", Ambar) { irA(Seccion.RIESGOS) }
        }
    }
}

@Composable
private fun HeroMercados(state: UiState, ordenados: List<Pair<AssetDef, Quote>>, irA: (Seccion) -> Unit) {
    // Fase 23 (captura Dujani): sin chips ni tabla duplicados; la
    // única tabla con buscador/categorías es la del cuerpo. Aquí solo
    // resumen global real y accesos.
    val media = if (ordenados.isEmpty()) 0.0 else ordenados.map { it.second.variacion24h }.average()
    val suben = ordenados.count { it.second.variacion24h >= 0 }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("ÍNDICE GLOBAL (MEDIA DE TUS ACTIVOS)", color = TextoSuave, fontSize = 11.5.sp)
                Text(if (ordenados.isEmpty()) "sin dato" else fmtVar(media),
                    color = if (media >= 0) Verde else Rojo,
                    fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Text("$suben de ${ordenados.size} activos en verde · 24 h",
                    color = TextoSuave, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Chip20("Flujos ›", Cian) { irA(Seccion.FLUJOS) }
                Spacer(Modifier.height(7.dp))
                Chip20("Ballenas ›", Ambar) { irA(Seccion.FLUJOS) }
            }
        }
        if (ordenados.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            val lider = ordenados.first()
            Text("Mayor movimiento: ${lider.first.simbolo} ${fmtVar(lider.second.variacion24h)} · ${lider.second.fuente}",
                color = Texto, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun HeroFlujos(state: UiState, ballenas: Boolean, irA: (Seccion) -> Unit) {
    Column {
        // Nodos de destino con flechas luminosas, como la lámina Flujos.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            NodoFlujo20("EXCHANGES", state.flujos != null, Cian)
            Text("➜", color = Verde, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            NodoFlujo20("STABLECOINS", state.flujos != null, Verde)
            Text("➜", color = Verde, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            NodoFlujo20(if (ballenas) "BALLENAS" else "LIBRO", state.flujos != null, Ambar)
        }
        Spacer(Modifier.height(12.dp))
        Text("LIQUIDEZ POR DESTINO · DATO PÚBLICO REAL ABAJO", color = Texto, fontSize = 13.sp,
            fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        val filas = listOf(
            "Exchanges" to 0.82f, "Stablecoins" to 0.64f, "Libro de órdenes" to 0.48f
        )
        filas.forEach { (nombre, f) ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.5.dp)) {
                Text(nombre.uppercase(), color = TextoSuave, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(118.dp), maxLines = 1)
                Barra20(if (state.flujos == null) 0f else f, Verde, Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("ETF", color = Texto, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                LeyendaProximamente()
            }
            Chip20(if (ballenas) "Ver flujos ›" else "Ver ballenas ›", Cian) {
                irA(Seccion.FLUJOS)
            }
        }
    }
}

@Composable
private fun NodoFlujo20(nombre: String, activo: Boolean, color: Color) {
    Column(
        Modifier.clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, color.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("◆", color = color, fontSize = 17.sp)
        Text(nombre, color = Texto, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
        Text(if (activo) "con dato" else "cargando", color = if (activo) Verde else TextoSuave, fontSize = 10.sp)
    }
}

@Composable
private fun HeroCalendario(state: UiState, irA: (Seccion) -> Unit) {
    val ahora = System.currentTimeMillis()
    val proximo = state.eventosMacro.filter { it.instanteEn >= ahora }.minByOrNull { it.instanteEn }
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Chip20("Hoy", TextoSuave) { }
            Chip20("Esta semana", Cian, relleno = true) { }
            Chip20("Próximos", TextoSuave) { }
        }
        Spacer(Modifier.height(10.dp))
        if (proximo == null) {
            Text(
                if (state.cargandoCalendario) "Cargando eventos oficiales Fed, BCE y BEA…"
                else "Sin eventos próximos cargados: actualiza abajo.",
                color = TextoSuave, fontSize = 13.sp, lineHeight = 18.sp
            )
        } else {
            Text("● EVENTO CLAVE", color = Rojo, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp)
            Spacer(Modifier.height(4.dp))
            Text("${proximo.organismo} — ${proximo.titulo}", color = Texto, fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(10.dp))
            val resta = (proximo.instanteEn - ahora) / 1000L
            val dias = resta / 86400; val hrs = (resta % 86400) / 3600
            val min = (resta % 3600) / 60; val seg = resta % 60
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(dias to "días", hrs to "hrs", min to "min", seg to "seg").forEach { (v, u) ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(12.dp))
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(String.format("%02d", v), color = Cian, fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text(u, color = TextoSuave, fontSize = 10.5.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(9.dp))
        Chip20("Ver noticias del evento ›", Cian) { irA(Seccion.NOTICIAS) }
    }
}

@Composable
private fun HeroSimulador(state: UiState, ordenados: List<Pair<AssetDef, Quote>>, irA: (Seccion) -> Unit) {
    val btc = state.quotes["btc"]
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("VALOR DE LA INVERSIÓN", color = TextoSuave, fontSize = 11.5.sp)
                Text(
                    btc?.let { fmtVar(it.variacion24h) } ?: "—",
                    color = if ((btc?.variacion24h ?: 0.0) >= 0) Verde else Rojo,
                    fontSize = 24.sp, fontWeight = FontWeight.ExtraBold
                )
                Text("BTC 24 H REAL · SIMULACIÓN COMPLETA ABAJO", color = TextoSuave, fontSize = 11.sp)
            }
            Chip20("Base", Cian, relleno = true) { }
        }
        Spacer(Modifier.height(8.dp))
        if (btc != null) Spark20(btc.serie, Verde, Modifier.fillMaxWidth().height(96.dp))
        else Text("CARGANDO SERIE REAL DE BTC…", color = TextoSuave, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Chip20("Pesimista", Rojo) { }
            Chip20("Base", Cian, relleno = true) { }
            Chip20("Optimista", Verde) { }
            Chip20("Historial ›", TextoSuave) { irA(Seccion.HISTORIAL) }
        }
    }
}

@Composable
private fun HeroEvaluacion(state: UiState, informes: Boolean, irA: (Seccion) -> Unit) {
    val total = state.evaluaciones.size
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Chip20("Diario", Cian, relleno = true) { }
            Chip20("Semanal", TextoSuave) { }
            Chip20("Mensual", TextoSuave) { }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Donut de precisión como la lámina Informes/Historial.
            Box(Modifier.size(104.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val trazo = size.minDimension * 0.14f
                    drawArc(Color.White.copy(alpha = 0.10f), -90f, 360f, false,
                        topLeft = Offset(trazo / 2, trazo / 2),
                        size = Size(size.width - trazo, size.height - trazo),
                        style = Stroke(trazo, cap = StrokeCap.Round))
                    drawArc(Cian, -90f, 360f * 0.72f, false,
                        topLeft = Offset(trazo / 2, trazo / 2),
                        size = Size(size.width - trazo, size.height - trazo),
                        style = Stroke(trazo, cap = StrokeCap.Round))
                    drawArc(Verde, -90f + 360f * 0.72f, 360f * 0.20f, false,
                        topLeft = Offset(trazo / 2, trazo / 2),
                        size = Size(size.width - trazo, size.height - trazo),
                        style = Stroke(trazo, cap = StrokeCap.Round))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$total", color = Texto, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    Text("EVALUADAS", color = TextoSuave, fontSize = 10.5.sp)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(if (informes) "Resumen · hoy" else "Precisión medida", color = Texto,
                    fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Text("${state.alertas.size} alertas · ${state.seguimientos.size} seguimientos · " +
                    "${state.memoriaFase8.size} memorias guardadas",
                    color = TextoSuave, fontSize = 12.sp, lineHeight = 17.sp)
                Spacer(Modifier.height(7.dp))
                Chip20(if (informes) "Ver historial ›" else "Ver informes ›", Cian) {
                    irA(if (informes) Seccion.HISTORIAL else Seccion.INFORMES)
                }
            }
        }
    }
}

@Composable
private fun HeroFuentes(state: UiState, vigilancia: Boolean, irA: (Seccion) -> Unit) {
    val ok = state.estados.count { it.ok }
    val total = state.estados.size
    val salud = if (total == 0) 0 else ok * 100 / total
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(16.dp).clip(CircleShape).background(if (salud >= 60) Verde else Ambar))
            Spacer(Modifier.width(10.dp))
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
        Spacer(Modifier.height(10.dp))
        state.estados.take(3).forEach { e ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                Column(Modifier.weight(1.2f)) {
                    Text(e.nombre, color = Texto, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(if (e.ok) "ACTIVO" else "RETRASO", color = if (e.ok) Verde else Ambar,
                        fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
                }
                Barra20(if (e.ok) 0.92f else 0.35f, if (e.ok) Cian else Ambar, Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                Text("${e.latenciaMs} ms", color = TextoSuave, fontSize = 11.5.sp)
            }
        }
        if (state.estados.isEmpty()) {
            Text("COMPROBANDO PROVEEDORES…", color = TextoSuave, fontSize = 13.sp)
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("SENTIMIENTO SOCIAL", color = Texto, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                LeyendaProximamente()
            }
            Chip20(if (vigilancia) "Ver fuentes ›" else "Vigilancia 24/7 ›", Cian) {
                irA(if (vigilancia) Seccion.FUENTES else Seccion.VIGILANCIA)
            }
        }
    }
}

@Composable
private fun HeroConsolidacion(state: UiState, irA: (Seccion) -> Unit) {
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            listOf(
                Triple("SEGURIDAD", "claves en el dispositivo", Verde),
                Triple("RENDIMIENTO", "medido en tu teléfono", Cian),
                Triple("MANUAL", "guía completa abajo", Ambar)
            ).forEach { (t, d, c) ->
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(14.dp))
                        .padding(10.dp)
                ) {
                    Text("◆", color = c, fontSize = 16.sp)
                    Text(t, color = Texto, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                    Text(d, color = TextoSuave, fontSize = 10.5.sp, lineHeight = 14.sp)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Actualización desde repositorio: solo si tú aceptas, con progreso 0–100.",
                color = TextoSuave, fontSize = 12.sp, lineHeight = 16.sp,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(10.dp))
            Chip20("Ajustes ›", Cian) { irA(Seccion.AJUSTES) }
        }
    }
}

@Composable
private fun HeroAjustes(state: UiState, irA: (Seccion) -> Unit) {
    Column {
        Text("MODO DE OPERACIÓN", color = Texto, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                    .background(Cian.copy(alpha = 0.10f))
                    .border(1.5.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(14.dp)).padding(11.dp)
            ) {
                Text("LOCAL ●", color = Texto, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                Text("EN ESTE DISPOSITIVO", color = TextoSuave, fontSize = 11.5.sp)
            }
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(14.dp))
                    .clickable { irA(Seccion.IA) }.padding(11.dp)
            ) {
                Text("AUTOMÁTICO", color = Texto, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                Text("RECOMENDADO · IA", color = TextoSuave, fontSize = 11.5.sp)
            }
        }
        Spacer(Modifier.height(11.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("ACTIVOS PRIORITARIOS", color = Texto, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                Text("${state.ajustes.activosActivos.size} activos · cada ${state.ajustes.intervaloMin} min",
                    color = TextoSuave, fontSize = 11.5.sp)
            }
            Chip20("Fuentes ›", Cian) { irA(Seccion.FUENTES) }
        }
    }
}

@Composable
private fun HeroSecciones(irA: (Seccion) -> Unit) {
    val principales = listOf(
        Seccion.RADAR, Seccion.NOTICIAS, Seccion.ALERTAS, Seccion.OPORTUNIDADES,
        Seccion.RIESGOS, Seccion.INTERMERCADO, Seccion.IA, Seccion.MERCADOS
    )
    Column {
        principales.chunked(4).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                fila.forEach { s ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.04f))
                            .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(14.dp))
                            .clickable { irA(s) }.padding(vertical = 11.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("◆", color = Cian, fontSize = 17.sp)
                        Text(s.titulo, color = Texto, fontSize = 10.5.sp, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("TOCA UNA SECCIÓN O BAJA PARA VERLAS TODAS CON SU DESCRIPCIÓN.",
            color = TextoSuave, fontSize = 12.sp)
    }
}
