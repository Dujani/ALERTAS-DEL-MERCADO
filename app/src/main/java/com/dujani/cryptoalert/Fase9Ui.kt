package com.dujani.cryptoalert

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

// ---------- Fase 9 UI: clon de fase09-*.webp ----------
// Fase 22: TrioStats22, Subtarjetas22, filas densas con badge,
// CabeceraTabla22 y BarraSegmentada22 según lámina.
// Evaluación (Precisión medida, EN VIVO, aciertos/fallos, Alertas
// evaluadas, Periodo últimos 90 días, Precisión 7/30/90 días,
// Precisión en el tiempo, Por tipo de alerta, Medido con resultados
// reales, sin maquillar), Aciertos y fallos (Aciertos/Fallos/Sin
// resultado, Rendimiento, Total evaluadas, Últimos casos, Ver todos,
// Sin maquillar), Calibración de confianza (Gráfico de calibración,
// Probabilidad predicha vs. frecuencia real, Diagonal ideal, Error de
// calibración, Fiable, Tabla por tramos, Predicho → Real) y
// Aprendizaje medido (Aprendizaje sin fingir resultados, Datos reales,
// Sin relleno, Mejora medida, Ajustes aplicados/descartados,
// Evolución de precisión, Registro completo, Mejora continua).
// Las cifras de la imagen son de ejemplo: aquí solo datos reales.

private fun pct9(v: Double?): String =
    if (v == null) "—" else String.format(Locale("es", "MX"), "%.1f %%", v)

@Composable
private fun Tarjeta9(
    borde: Color = Borde,
    contenido: @Composable () -> Unit
) {
    Tarjeta27(acento = borde, contenido = contenido)  // Fase 27
}

@Composable
private fun LineaPrecision(puntos: List<Double>) {
    Canvas(Modifier.fillMaxWidth().height(82.dp)) {
        if (puntos.size < 2) return@Canvas
        val pasoX = size.width / (puntos.size - 1)
        val camino = Path()
        puntos.forEachIndexed { i, v ->
            val x = i * pasoX
            val y = size.height - (v / 100.0 * size.height).toFloat()
            if (i == 0) camino.moveTo(x, y) else camino.lineTo(x, y)
        }
        drawPath(camino, Verde, style = Stroke(3f))
        val ultimo = puntos.last()
        drawCircle(
            Verde, 6f,
            Offset(size.width, size.height - (ultimo / 100.0 * size.height).toFloat())
        )
    }
}

@Composable
private fun GraficoCalibracion(tramos: List<TramoCalibracion>) {
    Canvas(Modifier.fillMaxWidth().height(190.dp)) {
        // Diagonal ideal
        drawLine(
            Cian.copy(alpha = 0.6f), Offset(0f, size.height),
            Offset(size.width, 0f), strokeWidth = 2f
        )
        val conDatos = tramos.filter { it.n > 0 && it.realPct != null }
        var anterior: Offset? = null
        conDatos.forEach { t ->
            val x = ((t.predichoMedioPct ?: 0.0) / 100.0 * size.width).toFloat()
            val y = size.height - ((t.realPct ?: 0.0) / 100.0 * size.height).toFloat()
            anterior?.let { drawLine(Verde, it, Offset(x, y), strokeWidth = 3f) }
            drawCircle(Verde, 7f, Offset(x, y))
            anterior = Offset(x, y)
        }
    }
}

@Composable
fun PantallaEvaluacion(state: UiState, vm: CryptoViewModel) {
    val ahora = System.currentTimeMillis()
    val casos = remember(
        state.alertas, state.seguimientos, state.memoriaFase8,
        state.iaHistorial, state.quotes
    ) {
        val simboloDe = { id: String ->
            (ACTIVOS + state.ajustes.seguidosExtraDefs())
                .firstOrNull { it.id == id }?.simbolo ?: id.uppercase()
        }
        (casosDesdeAlertas(state.alertas, state.seguimientos, simboloDe) +
            casosDesdeEscenarios(state.memoriaFase8, state.quotes, ahora) +
            casosDesdeIA(state.iaHistorial, state.quotes, ahora))
            .sortedByDescending { it.creadoEn }
    }
    var pestana by remember { mutableStateOf("Evaluación") }
    val resumen = resumirCasos(casos)
    val tramos = calibracionPorTramos(casos)
    val errorCal = errorCalibracion(tramos)
    val propuestas = propuestasAprendizaje(tramos)
    val ajustes = state.ajustesAprendizaje
    var mejoraContinua by remember { mutableStateOf(true) }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            // Fase 32 densidad: EN VIVO pasa dentro de la tarjeta
            // de precisión, como la referencia fase09.
            EncabezadoReferencia(
                "FASE 9 · EVALUACIÓN", "FASE 9 · ", "EVALUACIÓN",
                "Rendimiento real de las alertas",
                icono = Icons.Filled.Shield, tituloEnLinea = true,
                denso = true
            )
        }
        when (pestana) {
            "Evaluación" -> {
                item {
                    // Fase 32 densidad: precisión con hexágono de la
                    // referencia, aciertos/fallos en dos columnas y
                    // sin trío ni segmentada duplicados.
                    TarjetaDensa32(Modifier.fillMaxWidth(), acento = Verde) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconoHex32("✓", Cian, 30)
                                    Spacer(Modifier.width(7.dp))
                                    Column {
                                        Text(
                                            "Precisión medida", color = Texto,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp, maxLines = 1
                                        )
                                        Text(
                                            "Resultados reales verificados",
                                            color = TextoSuave, fontSize = 10.5.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                                Text(
                                    pct9(resumen.precisionPct), color = Texto,
                                    fontSize = 40.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = 42.sp, maxLines = 1
                                )
                                Row {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            "✓ ${resumen.aciertos}", color = Verde,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            "aciertos", color = TextoSuave,
                                            fontSize = 10.5.sp
                                        )
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            "✕ ${resumen.fallos}", color = Rojo,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            "fallos", color = TextoSuave,
                                            fontSize = 10.5.sp
                                        )
                                    }
                                }
                                Text(
                                    "Denominador: ${resumen.cerrados} cerrados " +
                                        "de ${resumen.total} evaluados",
                                    color = TextoSuave, fontSize = 10.sp,
                                    maxLines = 1
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.End
                            ) {
                                Tag32("● EN VIVO", Verde, destacada = true)
                                HexagonoPrecision32(resumen.precisionPct, 116)
                            }
                        }
                        if (resumen.cerrados == 0) {
                            Text(
                                "Aún no hay casos cerrados con precio real " +
                                    "posterior: la precisión aparecerá cuando " +
                                    "los seguimientos y escenarios cumplan " +
                                    "su horizonte.",
                                color = Ambar, fontSize = 11.sp
                            )
                        }
                    }
                }
        // Fase 32: pestañas solo al final, como densidad de la
        // referencia; navegación conservada abajo.

                item {
                    Subtarjetas22(
                        izquierda = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconoHex32("▥", Cian, 32)
                                Spacer(Modifier.width(7.dp))
                                Column {
                                    Text(
                                        "Alertas evaluadas", color = TextoSuave,
                                        fontSize = 11.sp, maxLines = 1
                                    )
                                    Text(
                                        "${resumen.total}", color = Texto,
                                        fontSize = 24.sp, lineHeight = 26.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        "Todas las señales", color = Verde,
                                        fontSize = 11.sp, maxLines = 1
                                    )
                                }
                            }
                        },
                        derecha = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconoHex32("▦", Cian, 32)
                                Spacer(Modifier.width(7.dp))
                                Column {
                                    Text(
                                        "Periodo:", color = TextoSuave,
                                        fontSize = 11.sp, maxLines = 1
                                    )
                                    Text(
                                        "últimos 90 días", color = Texto,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold, maxLines = 1
                                    )
                                    Text(
                                        "Casos reales en este teléfono",
                                        color = TextoSuave, fontSize = 10.sp,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    )
                }
                item {
                    TarjetaDensa32(Modifier.fillMaxWidth()) {
                        Text(
                            "Precisión 7 días / 30 días / 90 días",
                            color = Texto, fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        listOf(7, 30, 90).forEach { dias ->
                            val r = resumirCasos(casosEnPeriodo(casos, dias, ahora))
                            FilaBarra32(
                                "$dias días",
                                ((r.precisionPct ?: 0.0) / 100.0).toFloat(),
                                "${pct9(r.precisionPct)} (${r.aciertos}/${r.cerrados})"
                            )
                        }
                    }
                }
                item {
                    TarjetaDensa32(Modifier.fillMaxWidth()) {
                        var periodoGrafico by remember { mutableStateOf(90) }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Precisión en el tiempo", color = Texto,
                                fontWeight = FontWeight.Bold, fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            listOf(90, 30, 7).forEach { dias ->
                                ChipDenso32(
                                    "${dias}D", Modifier.width(44.dp),
                                    elegido = periodoGrafico == dias
                                ) { periodoGrafico = dias }
                                Spacer(Modifier.width(4.dp))
                            }
                        }
                        val casosGrafico = casosEnPeriodo(
                            casos, periodoGrafico, ahora
                        )
                        val puntos = precisionEnElTiempo(casosGrafico)
                        if (puntos.size < 2) {
                            Text(
                                "Sin suficientes casos cerrados para la curva " +
                                    "en $periodoGrafico días " +
                                    "(n=${resumirCasos(casosGrafico).cerrados}).",
                                color = TextoSuave, fontSize = 11.sp
                            )
                        } else {
                            LineaPrecision(puntos)
                            Text(
                                "Acumulada en $periodoGrafico días · " +
                                    "último valor ${pct9(puntos.last())}",
                                color = TextoSuave, fontSize = 10.5.sp
                            )
                        }
                    }
                }
                item {
                    TarjetaDensa32(Modifier.fillMaxWidth()) {
                        Text(
                            "Por tipo de alerta", color = Texto,
                            fontWeight = FontWeight.Bold, fontSize = 13.sp
                        )
                        precisionPorTipo(casos).forEach { pt ->
                            Row(
                                Modifier.fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconoHex32(
                                    pt.tipo.take(2).uppercase(), Cian, 26
                                )
                                Spacer(Modifier.width(6.dp))
                                Column(Modifier.width(86.dp)) {
                                    Text(
                                        pt.tipo, color = Texto, fontSize = 11.5.sp,
                                        maxLines = 1
                                    )
                                    Text(
                                        "${pt.resumen.total} casos",
                                        color = TextoSuave, fontSize = 10.sp
                                    )
                                }
                                Box(Modifier.weight(1f)) {
                                    BarraNeon(
                                        ((pt.resumen.precisionPct ?: 0.0) / 100.0)
                                            .toFloat(),
                                        Cian, alto = 7
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    pct9(pt.resumen.precisionPct), color = Texto,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (casos.isEmpty()) {
                            Text(
                                "Sin casos todavía.", color = TextoSuave,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
                item {
                    TarjetaDensa32(Modifier.fillMaxWidth(), acento = Verde) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoHex32("✓", Verde, 34)
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Medido con resultados reales, sin maquillar",
                                    color = Verde, fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                                Text(
                                    "Cada alerta se evalúa al cierre, sin " +
                                        "edición posterior. Acierto si el precio " +
                                        "posterior real se movió en la dirección " +
                                        "declarada (neutral: |movimiento| < 1 %).",
                                    color = TextoSuave, fontSize = 10.5.sp,
                                    lineHeight = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            "Aciertos y fallos" -> {
                item { PanelAciertos25(resumen) }
                item {
                    Text(
                        "Transparencia total: cada alerta se evalúa " +
                            "y se publica, acierte o falle.",
                        color = TextoSuave, fontSize = 13.sp
                    )
                }
                item {
                    Tarjeta9 {
                        TrioStats22(
                            listOf(
                                Triple(
                                    "${resumen.aciertos}",
                                    "Aciertos · " + if (resumen.total == 0) "—"
                                    else pct9(resumen.aciertos * 100.0 / resumen.total),
                                    Verde
                                ),
                                Triple(
                                    "${resumen.fallos}",
                                    "Fallos · " + if (resumen.total == 0) "—"
                                    else pct9(resumen.fallos * 100.0 / resumen.total),
                                    Rojo
                                ),
                                Triple(
                                    "${resumen.sinResultado}",
                                    "Sin resultado · " + if (resumen.total == 0) "—"
                                    else pct9(resumen.sinResultado * 100.0 / resumen.total),
                                    Cian
                                )
                            )
                        )
                    }
                }
                item {
                    Tarjeta9 {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Rendimiento", color = Texto,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f))
                            ChipRelieve("Total evaluadas: ${resumen.total}", Cian)
                        }
                        Spacer(Modifier.height(10.dp))
                        if (resumen.cerrados > 0) {
                            Row(Modifier.fillMaxWidth().height(34.dp)
                                .clip(RoundedCornerShape(10.dp))) {
                                Box(
                                    Modifier.weight(resumen.aciertos.toFloat().coerceAtLeast(0.01f))
                                        .fillMaxSize()
                                        .background(Brush.horizontalGradient(listOf(Verde, Cian))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Aciertos ${pct9(resumen.precisionPct)}",
                                        color = Fondo, fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold)
                                }
                                Box(
                                    Modifier.weight(resumen.fallos.toFloat().coerceAtLeast(0.01f))
                                        .fillMaxSize()
                                        .background(Brush.horizontalGradient(listOf(Rojo, Ambar))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Fallos ${pct9(100.0 - (resumen.precisionPct ?: 0.0))}",
                                        color = Texto, fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Text(
                            "Precisión sobre resultados cerrados · " +
                                "${pct9(resumen.precisionPct)} " +
                                "(${resumen.aciertos}/${resumen.cerrados})",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Últimos casos", color = Texto, fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f))
                        Text("Ver todos ›", color = Cian, fontSize = 13.sp)
                    }
                }
                if (casos.isEmpty()) {
                    item {
                        Tarjeta9 {
                            Text(
                                "Sin casos evaluables todavía: se crean al dispararse " +
                                    "alertas, guardarse escenarios o generarse análisis IA.",
                                color = TextoSuave, fontSize = 12.sp
                            )
                        }
                    }
                }
                if (casos.isNotEmpty()) {
                    item { CabeceraTabla22(listOf("ACTIVO", "VARIACIÓN", "RESULTADO")) }
                }
                items(casos.take(30)) { c ->
                    val (etiqueta, color) = when (c.resultado) {
                        ResultadoCaso.ACIERTO -> "✓ Acierto" to Verde
                        ResultadoCaso.FALLO -> "✕ Fallo" to Rojo
                        ResultadoCaso.SIN_RESULTADO -> "? Sin resultado" to Cian
                    }
                    Tarjeta9(color) {
                        FilaDensa22(
                            simbolo = c.simbolo.take(2),
                            nombre = "${c.simbolo} · ${c.tipo}",
                            subtitulo = "${c.origen} ${c.sesgo.lowercase()} · confianza " +
                                "${c.confianza} % · horizonte ${c.horizonte}",
                            valor = c.variacionPct?.let {
                                String.format(Locale.US, "%+.2f %%", it)
                            } ?: "—",
                            badge = etiqueta,
                            badgePositivo = c.resultado == ResultadoCaso.ACIERTO,
                            color = color
                        )
                        Text(
                            "Precio ${c.precioInicial} → " +
                                (c.precioPosterior?.toString() ?: "sin dato") +
                                " · fuente ${c.fuente}",
                            color = TextoSuave, fontSize = 11.sp
                        )
                        BarraSegmentada22(c.confianza / 100f, color)
                    }
                }
                item {
                    Tarjeta9(Verde) {
                        Text("Sin maquillar: se muestran también los fallos",
                            color = Verde, fontWeight = FontWeight.Bold)
                        Text("Transparencia real. Sin resultados ocultos.",
                            color = TextoSuave, fontSize = 12.sp)
                    }
                }
            }

            "Calibración de confianza" -> {
                item { PanelCalibracion25(tramos, errorCal, resumen) }
                item {
                    Text(
                        "¿Cuando la IA dice 70%, realmente acierta cerca del 70%?",
                        color = TextoSuave, fontSize = 13.sp
                    )
                }
                item {
                    Tarjeta9 {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Gráfico de calibración", color = Texto,
                                    fontWeight = FontWeight.Bold)
                                Text("Probabilidad predicha vs. frecuencia real",
                                    color = TextoSuave, fontSize = 12.sp)
                            }
                            Column {
                                Text("┄ Ideal", color = Cian, fontSize = 11.sp)
                                Text("— Real (IA)", color = Verde, fontSize = 11.sp)
                            }
                        }
                        if (tramos.all { it.n == 0 }) {
                            Text(
                                "Sin casos cerrados: no hay curva que dibujar sin inventarla.",
                                color = Ambar, fontSize = 12.sp
                            )
                        } else {
                            GraficoCalibracion(tramos)
                            Text("Diagonal ideal · Frecuencia real ↑ / " +
                                "Probabilidad predicha →",
                                color = TextoSuave, fontSize = 11.sp)
                        }
                    }
                }
                item {
                    Subtarjetas22(
                        izquierda = {
                            Column {
                                Text("Error de calibración", color = TextoSuave,
                                    fontSize = 12.sp)
                                Text(pct9(errorCal), color = Verde, fontSize = 34.sp,
                                    fontWeight = FontWeight.ExtraBold)
                                ChipRelieve(
                                    etiquetaFiabilidad(errorCal, resumen.cerrados), Verde
                                )
                                Text(
                                    "Desviación media entre predicción y resultado " +
                                        "real (n=${resumen.cerrados}).",
                                    color = TextoSuave, fontSize = 11.sp
                                )
                            }
                        },
                        derecha = {
                            Column {
                                IconoHexagonoDetalle(Icons.Filled.Shield, Cian, 44)
                                Text("Fiable", color = Texto,
                                    fontWeight = FontWeight.Bold)
                                Text(
                                    if (resumen.cerrados < 10)
                                        "Muestra aún pequeña para afirmar fiabilidad."
                                    else "La IA no exagera su confianza si el " +
                                        "error se mantiene bajo.",
                                    color = TextoSuave, fontSize = 12.sp
                                )
                            }
                        }
                    )
                }
                item {
                    Tarjeta9 {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Tabla por tramos", color = Texto,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f))
                            ChipRelieve("Predicho → Real", Cian)
                        }
                        CabeceraTabla22(listOf("TRAMO PREDICHO", "REAL", "N"))
                        tramos.forEach { t ->
                            FilaDensa22(
                                simbolo = "${t.desde}",
                                nombre = "${t.desde}–${t.hasta} % predicho",
                                subtitulo = "n=${t.n}",
                                valor = pct9(t.realPct),
                                badge = "→ ${pct9(t.realPct)} real",
                                badgePositivo = (t.realPct ?: 0.0) >= t.desde,
                                color = Cian
                            )
                            BarraSegmentada22(
                                ((t.realPct ?: 0.0) / 100.0).toFloat(), Verde
                            )
                        }
                    }
                }
                item {
                    Tarjeta9(Verde) {
                        Text("Si dice 70 %, debe acertar cerca del 70 %.",
                            color = Texto, fontWeight = FontWeight.Bold)
                        Text("Así la confianza es real, no inflada.",
                            color = TextoSuave, fontSize = 12.sp)
                    }
                }
            }

            else -> { // Aprendizaje medido
                item { PanelAprendizaje25(propuestas, ajustes, resumen) }
                item {
                    Tarjeta9 {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Aprendizaje", color = Texto, fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold)
                                Text("sin fingir resultados", color = Cian,
                                    fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    "Solo cuentan los cambios que mejoran en datos reales.",
                                    color = TextoSuave, fontSize = 12.sp
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ChipRelieve("Datos reales", Verde)
                                    ChipRelieve("Sin relleno", Cian)
                                }
                            }
                            IconoHexagonoDetalle(Icons.Filled.Psychology, Cian, 76)
                        }
                    }
                }
                item {
                    val aplicados = ajustes.count { it.estado == "APLICADO" }
                    val descartados = ajustes.count {
                        it.estado == "DESCARTADO" || it.estado == "REVERTIDO"
                    }
                    val mejoras = ajustes.filter { it.estado == "APLICADO" }
                        .mapNotNull { mejoraMedidaAjuste(casos, it.decididoEn) }
                    Tarjeta9 {
                        TrioStats22(
                            listOf(
                                Triple(
                                    if (mejoras.isEmpty()) "—"
                                    else String.format(Locale.US, "%+.1f %%", mejoras.average()),
                                    "Mejora medida · " + if (mejoras.isEmpty())
                                        "sin muestra antes/después suficiente"
                                    else "antes frente a después, n real",
                                    Verde
                                ),
                                Triple(
                                    "$aplicados",
                                    "Ajustes aplicados · declarados y reversibles",
                                    Texto
                                ),
                                Triple(
                                    "$descartados",
                                    "Ajustes descartados · no aportaron mejora",
                                    Rojo
                                )
                            )
                        )
                    }
                }
                item {
                    Tarjeta9 {
                        Text("Evolución de precisión", color = Texto,
                            fontWeight = FontWeight.Bold)
                        Text("Precisión de alertas · 90 días",
                            color = TextoSuave, fontSize = 12.sp)
                        val puntos = precisionEnElTiempo(
                            casosEnPeriodo(casos, 90, ahora)
                        )
                        if (puntos.size < 2) {
                            Text("Sin curva sin casos cerrados suficientes.",
                                color = TextoSuave, fontSize = 12.sp)
                        } else LineaPrecision(puntos)
                    }
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Registro completo", color = Texto, fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f))
                        Text("Ver todo ›", color = Cian, fontSize = 13.sp)
                    }
                }
                if (propuestas.isEmpty() && ajustes.isEmpty()) {
                    item {
                        Tarjeta9 {
                            Text(
                                "Sin propuestas todavía: hacen falta al menos 10 casos " +
                                    "cerrados en un tramo de confianza con error de " +
                                    "calibración de 10 puntos o más. Nada se ajusta solo.",
                                color = TextoSuave, fontSize = 12.sp
                            )
                        }
                    }
                }
                item { CabeceraTabla22(listOf("AJUSTE", "ESTADO", "ACCIÓN")) }
                items(
                    if (!mejoraContinua) emptyList()
                    else propuestas.filter { p ->
                        ajustes.none { it.clave == p.clave && it.estado != "REVERTIDO" }
                    }
                ) { p ->
                    Tarjeta9(Ambar) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoHexagonoDetalle(
                                if (p.deltaConfianza < 0) Icons.Filled.TrendingDown
                                else Icons.Filled.TrendingUp,
                                Ambar, 46
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.titulo, color = Texto,
                                    fontWeight = FontWeight.Bold)
                                Text(p.detalle, color = TextoSuave, fontSize = 11.sp)
                            }
                        }
                        Spacer(Modifier.height(9.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            BotonNeon("Aplicar ajuste", Modifier.weight(1f)) {
                                vm.decidirAjusteAprendizaje(
                                    AjusteAprendizajeEntity(
                                        p.clave, p.titulo, p.detalle,
                                        p.deltaConfianza, p.n, "APLICADO",
                                        System.currentTimeMillis()
                                    )
                                )
                            }
                            BotonCristal("Descartar", Modifier.weight(1f), Rojo) {
                                vm.decidirAjusteAprendizaje(
                                    AjusteAprendizajeEntity(
                                        p.clave, p.titulo, p.detalle,
                                        p.deltaConfianza, p.n, "DESCARTADO",
                                        System.currentTimeMillis()
                                    )
                                )
                            }
                        }
                    }
                }
                items(ajustes) { a ->
                    val color = when (a.estado) {
                        "APLICADO" -> Verde
                        "DESCARTADO" -> Rojo
                        else -> Cian
                    }
                    Tarjeta9(color) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoHexagonoDetalle(
                                Icons.Filled.CheckCircle, color, 46
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(a.titulo, color = Texto,
                                    fontWeight = FontWeight.Bold)
                                Text(a.detalle, color = TextoSuave, fontSize = 11.sp)
                                val mejora = if (a.estado == "APLICADO")
                                    mejoraMedidaAjuste(casos, a.decididoEn) else null
                                Text(
                                    "Mejora medida: " + (mejora?.let {
                                        String.format(Locale.US, "%+.1f %%", it)
                                    } ?: "sin muestra suficiente todavía"),
                                    color = TextoSuave, fontSize = 11.sp
                                )
                            }
                            ChipRelieve(a.estado, color)
                        }
                        if (a.estado == "APLICADO") {
                            Spacer(Modifier.height(8.dp))
                            BotonCristal("Revertir ajuste", Modifier.fillMaxWidth(), Rojo) {
                                vm.decidirAjusteAprendizaje(
                                    a.copy(
                                        estado = "REVERTIDO",
                                        decididoEn = System.currentTimeMillis()
                                    )
                                )
                            }
                        }
                    }
                }
                item {
                    Tarjeta9(Verde) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Mejora continua", color = Texto,
                                    fontWeight = FontWeight.Bold)
                                Text(
                                    "Cada cambio se mide antes de quedarse. " +
                                        "El interruptor solo muestra u oculta " +
                                        "propuestas nuevas; nunca aplica solo.",
                                    color = TextoSuave, fontSize = 12.sp
                                )
                            }
                            Switch(
                                checked = mejoraContinua,
                                onCheckedChange = { mejoraContinua = it }
                            )
                        }
                        if (!mejoraContinua) {
                            Text(
                                "Propuestas en pausa por tu decisión.",
                                color = Ambar, fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Evaluación", "Aciertos y fallos",
                    "Calibración de confianza", "Aprendizaje medido"
                ).forEach { p ->
                    val activa = p == pestana
                    Box(
                        Modifier.clip(RoundedCornerShape(50))
                            .background(
                                if (activa) Brush.linearGradient(listOf(Cian, Verde))
                                else Brush.linearGradient(
                                    listOf(Cian.copy(alpha = 0.14f), Cian.copy(alpha = 0.05f))
                                )
                            )
                            .border(1.dp, if (activa) Verde else Borde, RoundedCornerShape(50))
                            .clickable { pestana = p }
                            .padding(horizontal = 13.dp, vertical = 7.dp)
                    ) {
                        Text(
                            p, color = if (activa) Fondo else Texto,
                            fontSize = 12.sp, fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(18.dp)) }
    }
}
