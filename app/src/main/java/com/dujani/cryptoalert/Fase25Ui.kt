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

// Fase 25 (autorizada 2026-12-19): reconstrucción elemento por
// elemento (cinco puntos) de las SUBPANTALLAS que la fase 24 dejó
// como pendiente exacto, más el detalle de activo. Método del
// skill de clonación de diseño:
//  1. Inventario: cada subpantalla mapea a su lámina de
//     docs/referencias/ en ESPEC25 (docs/FASE-25.md).
//  2. Código nuevo por componente: primitivas propias 25 (Panel24
//     es private) con el mismo bisel/cristal/riel de Inicio y de
//     Fase24Ui, reutilizando Cian/Verde/Rojo/Ambar/Texto/TextoSuave.
//     Cada panel se engancha al INICIO del cuerpo de su subpantalla
//     existente sin tocar sus controles, que siguen debajo.
//  3. Motores reales ya físicos en la APK (SceneView/Filament en
//     Inicio, Haze cristal, AGSL); aquí Canvas solo dibuja datos.
//  4. Datos REALES del UiState/entidades pasadas; sin dato, estado
//     honesto y PRÓXIMAMENTE rojo pulsable con motivo (push sin
//     Firebase, backend sin servidor). Ninguna cifra inventada.
//  5. Captura CI qemu + SSIM/PSNR/DeltaE honesto; sin medición no
//     se declara 1:1 ni 100 % (clase E en fases anteriores).

/** Especificación de una subpantalla fase 25 y su lámina. */
data class Espec25(
    val clave: String,
    val referencia: String,
    val titulo: String,
    val subtitulo: String
)

val ESPEC25: List<Espec25> = listOf(
    Espec25("DETALLE_ALERTA", "fase02-detalle-alerta.webp",
        "DETALLE DE ALERTA", "Puntuación, nivel y evidencias"),
    Espec25("REGLAS", "fase02-reglas.webp",
        "REGLAS DE ALERTA", "Umbrales que vigilan por ti"),
    Espec25("SEGUIMIENTO", "fase02-seguimiento.webp",
        "SEGUIMIENTO", "Reacción medida tras la alerta"),
    Espec25("EXPEDIENTE", "fase03-expediente.webp",
        "EXPEDIENTE", "Evidencias y contraste de fuentes"),
    Espec25("CONTRADICCIONES", "fase03-contradicciones.webp",
        "CONTRADICCIONES", "Cifras que no coinciden entre fuentes"),
    Espec25("DECLARACIONES", "fase03-declaraciones.webp",
        "DECLARACIONES", "Impacto medido, sin preferencia"),
    Espec25("MATRIZ", "fase04-matriz-correlaciones.webp",
        "MATRIZ DE CORRELACIONES", "Pearson real, nunca causalidad"),
    Espec25("CONTAGIO", "fase04-cadena-contagio.webp",
        "CADENA DE CONTAGIO", "Activos conectados con evidencia"),
    Espec25("DIVERGENCIAS", "fase04-divergencias.webp",
        "DIVERGENCIAS DE HOY", "Contra lo esperado: a investigar"),
    Espec25("MODOS_IA", "fase06-modos-ia.webp",
        "MODOS DE IA", "Local, Online, Nube o Automático"),
    Espec25("CLAVE_GASTO", "fase06-clave-limite-gasto.webp",
        "CLAVE Y LÍMITE DE GASTO", "Seguridad y control de tu gasto"),
    Espec25("EVIDENCIAS_IA", "fase06-evidencias-confianza-riesgos.webp",
        "EVIDENCIAS, CONFIANZA Y RIESGOS", "A favor, en contra y contexto"),
    Espec25("BACKEND", "fase07-backend.webp",
        "BACKEND 24/7", "Tu servidor Casa o Rentado"),
    Espec25("PUSH", "fase07-notificaciones-push.webp",
        "NOTIFICACIONES PUSH", "Prioridades y silencio nocturno"),
    Espec25("AUTODIAGNOSTICO", "fase07-autodiagnostico-fuentes.webp",
        "AUTODIAGNÓSTICO DE FUENTES", "Latencia y último error reales"),
    Espec25("ESCENARIOS", "fase08-escenarios.webp",
        "ESCENARIOS", "Tres caminos, probabilidad estimada"),
    Espec25("CALIBRACION", "fase09-calibracion-confianza.webp",
        "CALIBRACIÓN DE CONFIANZA", "Predicho frente a frecuencia real"),
    Espec25("APRENDIZAJE", "fase09-aprendizaje-medido.webp",
        "APRENDIZAJE MEDIDO", "Sin fingir resultados"),
    Espec25("ACIERTOS", "fase09-aciertos-fallos.webp",
        "ACIERTOS Y FALLOS", "Transparencia total, sin maquillar"),
    Espec25("MANUAL", "fase10-manual.webp",
        "MANUAL", "Guía de uso por apartados"),
    Espec25("SEGURIDAD", "fase10-seguridad-rendimiento.webp",
        "SEGURIDAD Y RENDIMIENTO", "Protección y privacidad"),
    Espec25("ACTUALIZACION", "fase10-actualizacion-repositorio.webp",
        "ACTUALIZACIÓN", "Desde el repositorio, solo si aceptas"),
    // Sin lámina propia en docs/referencias/: patrón de panel de
    // Mercados fase 24, declarado como tal, no como clon 1:1.
    Espec25("DETALLE_ACTIVO", "(sin lámina propia; patrón fase 24)",
        "DETALLE DE ACTIVO", "Precio, variación y fuente reales")
)

fun espec25(clave: String): Espec25 =
    ESPEC25.firstOrNull { it.clave == clave }
        ?: Espec25(clave, "(sin referencia)", clave, "")

/** Fracción 0..1 honesta: sin denominador, 0 (no se inventa). */
fun fraccion25(parte: Int, total: Int): Float =
    if (total <= 0) 0f else (parte.toFloat() / total).coerceIn(0f, 1f)

/** Porcentaje entero o null sin denominador real. */
fun pct25(parte: Int, total: Int): Int? =
    if (total <= 0) null else (parte * 100 / total).coerceIn(0, 100)

/** Salud 0..100 de fuentes por estado; null sin comprobaciones. */
fun salud25(estados: List<String>): Int? {
    if (estados.isEmpty()) return null
    val puntos = estados.sumOf {
        when (it) {
            "OPERATIVA" -> 100
            "DEGRADADA" -> 55
            else -> 0
        }
    }
    return (puntos / estados.size).coerceIn(0, 100)
}

private fun fv25(v: Double): String =
    (if (v >= 0) "+" else "") + String.format("%.2f", v) + " %"

private fun hace25(instante: Long): String {
    if (instante <= 0L) return "sin dato"
    val min = (System.currentTimeMillis() - instante) / 60_000L
    return when {
        min < 1 -> "ahora"
        min < 60 -> "hace $min min"
        min < 1440 -> "hace ${min / 60} h"
        else -> "hace ${min / 1440} d"
    }
}

private fun colorVar25(v: Double): Color = if (v >= 0) Verde else Rojo

/** Panel biselado tipo Inicio/Fase24: esquinas cortadas y riel. */
@Composable
private fun Panel25(acento: Color = Cian, contenido: @Composable () -> Unit) {
    val forma = RoundedCornerShape(
        topStart = 4.dp, topEnd = 18.dp, bottomEnd = 4.dp, bottomStart = 18.dp
    )
    Box(
        Modifier.fillMaxWidth().clip(forma)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF072634), Color(0xFF03141F), Color(0xFF010A13))
                )
            )
            .border(1.dp, acento.copy(alpha = 0.55f), forma)
            .padding(14.dp)
    ) {
        Box(
            Modifier.fillMaxWidth(0.42f).height(2.dp)
                .background(Brush.horizontalGradient(listOf(acento, Color.Transparent)))
        )
        Column(Modifier.padding(top = 6.dp)) { contenido() }
    }
}

@Composable
private fun Chip25(texto: String, color: Color, relleno: Boolean = false) {
    Box(
        Modifier.clip(RoundedCornerShape(50))
            .background(if (relleno) color else color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.75f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            texto, color = if (relleno) Color(0xFF02131A) else color,
            fontSize = 11.sp, fontWeight = FontWeight.ExtraBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Titulo25(clave: String, derecha: String? = null, colorDerecha: Color = Cian) {
    val espec = espec25(clave)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                espec.titulo, color = Texto, fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                espec.subtitulo, color = TextoSuave, fontSize = 11.5.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        if (derecha != null) Chip25(derecha, colorDerecha)
    }
    Spacer(Modifier.height(10.dp))
}

/** Trío de cifras de la lámina: valor grande + etiqueta. */
@Composable
private fun Trio25(cifras: List<Triple<String, String, Color>>) {
    Row(
        Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        cifras.forEach { (valor, etiqueta, color) ->
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 7.dp)
            ) {
                Text(
                    valor, color = color, fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    etiqueta, color = TextoSuave, fontSize = 10.sp,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun Barra25(fraccion: Float, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier.height(9.dp).clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.10f))
    ) {
        Box(
            Modifier.fillMaxWidth(fraccion.coerceIn(0f, 1f)).height(9.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.6f), color)))
        )
    }
}

/** Barra segmentada de 12 como la lámina Radar/Regiones. */
@Composable
private fun Segmentos25(nivel: Int, color: Color, modifier: Modifier = Modifier) {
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
private fun Medidor25(nivel: Int, color: Color, modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val trazo = size.minDimension * 0.14f
            drawArc(
                Color.White.copy(alpha = 0.10f), 135f, 270f, false,
                topLeft = Offset(trazo / 2, trazo / 2),
                size = Size(size.width - trazo, size.height - trazo),
                style = Stroke(trazo, cap = StrokeCap.Round)
            )
            drawArc(
                color, 135f, 270f * nivel.coerceIn(0, 100) / 100f, false,
                topLeft = Offset(trazo / 2, trazo / 2),
                size = Size(size.width - trazo, size.height - trazo),
                style = Stroke(trazo, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$nivel", color = Texto, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text("/100", color = TextoSuave, fontSize = 10.sp)
        }
    }
}

@Composable
private fun Spark25(serie: List<Double>, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        for (i in 1..3) {
            val y = size.height * i / 4f
            drawLine(Color.White.copy(alpha = 0.07f), Offset(0f, y), Offset(size.width, y), 1f)
        }
        if (serie.size < 2) {
            drawLine(
                color.copy(alpha = 0.5f), Offset(0f, size.height / 2),
                Offset(size.width, size.height / 2), 2f
            )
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
    }
}

/** Fila densa: icono circular | nombre+detalle | valor. */
@Composable
private fun Fila25(
    simbolo: String, nombre: String, detalle: String,
    valor: String, color: Color
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(34.dp).clip(CircleShape)
                .background(Brush.radialGradient(listOf(color.copy(alpha = 0.75f), Color(0xFF04141F))))
                .border(1.dp, color.copy(alpha = 0.8f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                simbolo.take(3), color = Texto, fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold, maxLines = 1
            )
        }
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(
                nombre, color = Texto, fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold, maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (detalle.isNotBlank()) Text(
                detalle, color = TextoSuave, fontSize = 11.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
        }
        if (valor.isNotBlank()) Text(
            valor, color = color, fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold, maxLines = 1
        )
    }
}

@Composable
private fun Nota25(texto: String, color: Color = TextoSuave) {
    Spacer(Modifier.height(8.dp))
    Text(texto, color = color, fontSize = 11.5.sp)
}

/** PRÓXIMAMENTE rojo pulsable: al tocar despliega el motivo. */
@Composable
private fun Proximamente25(nombre: String, motivo: String) {
    var abierto by remember(nombre) { mutableStateOf(false) }
    Spacer(Modifier.height(8.dp))
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(Rojo.copy(alpha = 0.08f))
            .border(1.dp, Rojo.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .clickable { abierto = !abierto }
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(nombre, color = Texto, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
        Text(
            "PRÓXIMAMENTE", color = Rojo, fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold, letterSpacing = 0.6.sp
        )
        if (abierto) Text(motivo, color = TextoSuave, fontSize = 11.5.sp)
    }
}

// ----------------------------------------------------------------
// FASE 2 · DETALLE DE ALERTA / REGLAS / SEGUIMIENTO
// ----------------------------------------------------------------
@Composable
fun PanelDetalleAlerta25(state: UiState, alerta: AlertaEntity) {
    val nivel = NivelAlerta.entries.firstOrNull { it.name == alerta.nivel }
        ?: NivelAlerta.INFORMATIVO
    val def = ACTIVOS.firstOrNull { it.id == alerta.assetId }
    val color = when (nivel) {
        NivelAlerta.CRITICO, NivelAlerta.ALTO -> Rojo
        NivelAlerta.MODERADO -> Ambar
        else -> Cian
    }
    val seguimientos = state.seguimientos.filter { it.alertaId == alerta.id }
    val registrados = seguimientos.count { it.estado.startsWith("REGISTRADA") }
    Panel25(color) {
        Titulo25("DETALLE_ALERTA", nivel.etiqueta.uppercase(), color)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Medidor25(alerta.puntuacion, color, Modifier.size(86.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    alerta.descripcion, color = Texto, fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${def?.simbolo ?: alerta.assetId.uppercase()} · " +
                        "disparada ${hace25(alerta.disparadaEn)} · ${alerta.fuente}",
                    color = TextoSuave, fontSize = 11.5.sp
                )
                Spacer(Modifier.height(6.dp))
                Segmentos25(alerta.puntuacion, color, Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.height(10.dp))
        Trio25(
            listOf(
                Triple(
                    formatoPrecio(alerta.precio, def?.decimales ?: 2),
                    "Precio al dispararse (${def?.unidad ?: "USD"})", Cian
                ),
                Triple(fv25(alerta.variacion24h), "Variación 24 h al dispararse",
                    colorVar25(alerta.variacion24h)),
                Triple(
                    "$registrados/${seguimientos.size}",
                    "Comprobaciones de seguimiento registradas", Verde
                )
            )
        )
        Nota25(
            if (alerta.notificada) "Notificación enviada al dispararse."
            else "Sin notificación enviada (nivel bajo tu mínimo o sin permiso). " +
                "El desglose completo sigue debajo."
        )
    }
}

@Composable
fun PanelReglas25(state: UiState) {
    val activas = state.reglas.count { it.activa }
    val noticiasActivas = state.reglasNoticias.count { it.activa }
    Panel25(Cian) {
        Titulo25("REGLAS", "$activas ACTIVAS", if (activas > 0) Verde else Ambar)
        Trio25(
            listOf(
                Triple("$activas/${state.reglas.size}", "Reglas de precio activas", Cian),
                Triple(
                    "$noticiasActivas/${state.reglasNoticias.size}",
                    "Reglas de noticias activas", Verde
                ),
                Triple(
                    "${state.ajustes.enfriamientoDefectoMin} min",
                    "Enfriamiento por defecto", Ambar
                )
            )
        )
        state.reglas.take(3).forEach { regla ->
            val def = ACTIVOS.firstOrNull { it.id == regla.assetId }
            Fila25(
                def?.simbolo ?: regla.assetId.uppercase(),
                def?.let { regla.descripcion(it) } ?: regla.assetId,
                if (regla.activa) "Activa · enfriamiento ${regla.enfriamientoMin} min"
                else "Desactivada",
                if (regla.activa) "ON" else "OFF",
                if (regla.activa) Verde else TextoSuave
            )
        }
        if (state.reglas.isEmpty()) Nota25(
            "Sin reglas todavía: crea la primera debajo. Sin regla no hay " +
                "alerta que inventar.", Ambar
        )
    }
}

@Composable
fun PanelSeguimiento25(state: UiState, alerta: AlertaEntity) {
    val seguimientos = state.seguimientos
        .filter { it.alertaId == alerta.id }
        .sortedBy { it.minutosObjetivo }
    val registrados = seguimientos.filter { it.estado.startsWith("REGISTRADA") }
    val pendientes = seguimientos.count { it.estado == "PENDIENTE" }
    val sinDato = seguimientos.count { it.estado == "SIN_DATO" }
    Panel25(Verde) {
        Titulo25(
            "SEGUIMIENTO",
            if (seguimientos.isEmpty()) "SIN PROGRAMAR" else "${registrados.size}/${seguimientos.size}",
            if (registrados.isNotEmpty()) Verde else Ambar
        )
        Trio25(
            listOf(
                Triple("${registrados.size}", "Comprobaciones registradas", Verde),
                Triple("$pendientes", "Pendientes de su hora", Cian),
                Triple("$sinDato", "Sin dato de fuente", Ambar)
            )
        )
        Spacer(Modifier.height(8.dp))
        Barra25(fraccion25(registrados.size, seguimientos.size), Verde, Modifier.fillMaxWidth())
        seguimientos.take(4).forEach { seg ->
            Fila25(
                "+${seg.minutosObjetivo}",
                "Objetivo +${seg.minutosObjetivo} min",
                seg.estado.lowercase().replace('_', ' '),
                seg.variacionDesdeAlerta?.let { fv25(it) } ?: "—",
                seg.variacionDesdeAlerta?.let { colorVar25(it) } ?: TextoSuave
            )
        }
        if (seguimientos.isEmpty()) Nota25(
            "Sin seguimiento programado para esta alerta.", Ambar
        )
    }
}

// ----------------------------------------------------------------
// FASE 3 · EXPEDIENTE / CONTRADICCIONES / DECLARACIONES
// ----------------------------------------------------------------
@Composable
fun PanelExpediente25(expediente: Expediente) {
    val color = when (expediente.estado) {
        EstadoVerificacion.CONFIRMADA -> Verde
        EstadoVerificacion.DESMENTIDA -> Rojo
        EstadoVerificacion.NO_VERIFICADA -> Ambar
        else -> Cian
    }
    Panel25(color) {
        Titulo25("EXPEDIENTE", expediente.estado.etiqueta.uppercase(), color)
        Text(
            expediente.titulo, color = Texto, fontSize = 14.sp,
            fontWeight = FontWeight.Bold, maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(10.dp))
        Trio25(
            listOf(
                Triple("${expediente.fuentes.size}", "Fuentes distintas", Cian),
                Triple("${expediente.items.size}", "Piezas agrupadas", Verde),
                Triple(
                    "${expediente.contradicciones.size}",
                    "Contradicciones de cifras",
                    if (expediente.contradicciones.isEmpty()) Verde else Rojo
                )
            )
        )
        expediente.fuentes.take(3).forEach { fuente ->
            val primaria = expediente.items.any { it.fuente == fuente && it.primaria }
            Fila25(
                fuente.take(2).uppercase(), fuente,
                if (primaria) "Fuente primaria oficial" else "Fuente secundaria",
                if (primaria) "OFICIAL" else "",
                if (primaria) Verde else Cian
            )
        }
        Nota25(
            "Tono ${expediente.tono.lowercase()} (orientativo) · última " +
                "publicación ${hace25(expediente.ultimaPublicacionEn)} · " +
                expediente.motivoEstado
        )
    }
}

@Composable
fun PanelContradicciones25(expediente: Expediente) {
    val n = expediente.contradicciones.size
    Panel25(if (n == 0) Verde else Rojo) {
        Titulo25(
            "CONTRADICCIONES",
            if (n == 0) "SIN CONFLICTO" else "$n DETECTADAS",
            if (n == 0) Verde else Rojo
        )
        Trio25(
            listOf(
                Triple("$n", "Cifras en conflicto", if (n == 0) Verde else Rojo),
                Triple("${expediente.fuentes.size}", "Fuentes contrastadas", Cian),
                Triple(
                    expediente.estado.etiqueta, "Estado de verificación",
                    if (n == 0) Verde else Ambar
                )
            )
        )
        expediente.contradicciones.take(3).forEach { texto ->
            Fila25("≠", texto, "Ambas cifras se muestran sin elegir", "", Rojo)
        }
        Nota25(
            if (n == 0) "Ninguna cifra contradictoria detectada entre las " +
                "fuentes de este expediente."
            else "La app no elige cuál cifra es la buena: abre los " +
                "originales debajo para comprobarlo."
        )
    }
}

@Composable
fun PanelDeclaraciones25(state: UiState, visibles: Int) {
    val declaraciones = state.expedientes.filter { esDeclaracionMercado(it) }
    val conPrimaria = declaraciones.count { it.hayPrimaria }
    Panel25(Ambar) {
        Titulo25("DECLARACIONES", "$visibles VISIBLES", Ambar)
        Trio25(
            listOf(
                Triple("${declaraciones.size}", "Declaraciones detectadas", Ambar),
                Triple("$conPrimaria", "Con fuente oficial", Verde),
                Triple("${state.expedientes.size}", "Expedientes totales", Cian)
            )
        )
        declaraciones.take(3).forEach { exp ->
            Fila25(
                exp.activos.firstOrNull()?.uppercase() ?: "DEC",
                exp.titulo,
                "${exp.fuentes.size} fuentes · ${exp.estado.etiqueta}",
                hace25(exp.ultimaPublicacionEn),
                Cian
            )
        }
        if (declaraciones.isEmpty()) Nota25(
            "Sin declaraciones detectadas en las fuentes actuales; no se " +
                "inventa ninguna.", Ambar
        )
    }
}

// ----------------------------------------------------------------
// FASE 4 · MATRIZ / CONTAGIO / DIVERGENCIAS
// ----------------------------------------------------------------
@Composable
fun PanelMatriz25(correlaciones: List<CorrelacionPar>, ventanaDias: Int) {
    val fuertes = correlaciones.count { abs(it.coeficiente) >= 0.7 }
    val maxMuestras = correlaciones.maxOfOrNull { it.muestras } ?: 0
    Panel25(Cian) {
        Titulo25("MATRIZ", "$ventanaDias DÍAS", Cian)
        Trio25(
            listOf(
                Triple("${correlaciones.size}", "Pares con r calculado", Cian),
                Triple("$fuertes", "Pares fuertes |r| ≥ 0,70", Verde),
                Triple("$maxMuestras", "Máx. rendimientos alineados", Ambar)
            )
        )
        correlaciones.sortedByDescending { abs(it.coeficiente) }.take(3).forEach { par ->
            val a = ACTIVOS.firstOrNull { it.id == par.a }?.simbolo ?: par.a.uppercase()
            val b = ACTIVOS.firstOrNull { it.id == par.b }?.simbolo ?: par.b.uppercase()
            Fila25(
                a, "$a ↔ $b",
                "${par.fuerza} · n=${par.muestras} rendimientos alineados",
                formatoCoef(par.coeficiente),
                if (par.coeficiente >= 0) Verde else Rojo
            )
        }
        if (correlaciones.isEmpty()) Nota25(
            "Sin pares con muestras suficientes en esta ventana: la " +
                "matriz de debajo muestra «—», no coeficientes inventados.", Ambar
        ) else Nota25("Correlación no es causalidad: co-movimiento medido, nada más.")
    }
}

@Composable
fun PanelContagio25(
    expedientesConActivos: Int,
    aristas: Int,
    expediente: Expediente?
) {
    Panel25(Ambar) {
        Titulo25("CONTAGIO", "$aristas ARISTAS", Ambar)
        Trio25(
            listOf(
                Triple("$expedientesConActivos", "Expedientes con activos", Cian),
                Triple("$aristas", "Aristas con evidencia", Verde),
                Triple(
                    "${expediente?.activos?.size ?: 0}",
                    "Activos directos del elegido", Ambar
                )
            )
        )
        if (expediente != null) Fila25(
            expediente.activos.firstOrNull()?.uppercase() ?: "EXP",
            expediente.titulo,
            "Tono ${expediente.tono.lowercase()} (orientativo) · " +
                expediente.estado.etiqueta,
            "${expediente.fuentes.size} fuentes",
            Cian
        )
        Nota25(
            "La dirección potencial es hipótesis con invalidación, nunca " +
                "señal de compra o venta. Elige expediente debajo."
        )
    }
}

@Composable
fun PanelDivergencias25(divergencias: List<Divergencia>, umbralPct: Double) {
    Panel25(if (divergencias.isEmpty()) Verde else Rojo) {
        Titulo25(
            "DIVERGENCIAS",
            if (divergencias.isEmpty()) "NINGUNA" else "${divergencias.size} HOY",
            if (divergencias.isEmpty()) Verde else Rojo
        )
        Trio25(
            listOf(
                Triple("${divergencias.size}", "Divergencias sobre el umbral",
                    if (divergencias.isEmpty()) Verde else Rojo),
                Triple(
                    String.format("%.1f %%", umbralPct),
                    "Tu umbral de movimiento", Cian
                ),
                Triple("|r| ≥ 0,50", "Correlación 30 días exigida", Ambar)
            )
        )
        divergencias.take(3).forEach { d ->
            val a = ACTIVOS.firstOrNull { it.id == d.a }?.simbolo ?: d.a.uppercase()
            val b = ACTIVOS.firstOrNull { it.id == d.b }?.simbolo ?: d.b.uppercase()
            Fila25(
                a, "$a ↔ $b",
                "$a ${fv25(d.variacionA)} · $b ${fv25(d.variacionB)}",
                formatoCoef(d.coeficiente30),
                Rojo
            )
        }
        Nota25(
            if (divergencias.isEmpty()) "Sin divergencias sobre tu umbral " +
                "con los datos actuales."
            else "A investigar: no es una oportunidad confirmada."
        )
    }
}

// ----------------------------------------------------------------
// FASE 6 · MODOS IA / CLAVE Y GASTO / EVIDENCIAS
// ----------------------------------------------------------------
@Composable
fun PanelModosIA25(state: UiState) {
    val modo = ModoIA.entries.firstOrNull { it.name == state.ajustes.modoIA }
        ?: ModoIA.AUTOMATICO
    Panel25(Cian) {
        Titulo25("MODOS_IA", modo.etiqueta.uppercase(), Verde)
        Trio25(
            listOf(
                Triple(modo.etiqueta, "Modo elegido", Verde),
                Triple(
                    if (state.iaHayClave) "Con clave" else "Sin clave",
                    "Clave Online cifrada",
                    if (state.iaHayClave) Verde else Ambar
                ),
                Triple(
                    if (state.ajustes.endpointNube.isNotBlank()) "Configurado"
                    else "Sin servidor",
                    "Servidor Nube Casa/Rentado",
                    if (state.ajustes.endpointNube.isNotBlank()) Verde else Ambar
                )
            )
        )
        ModoIA.entries.forEach { m ->
            Fila25(
                m.etiqueta.take(2).uppercase(), m.etiqueta,
                when (m) {
                    ModoIA.LOCAL -> "En tu dispositivo, sin enviar datos"
                    ModoIA.ONLINE -> "Proveedor con tu clave cifrada"
                    ModoIA.NUBE -> "Tu servidor Casa/Rentado"
                    ModoIA.AUTOMATICO -> "Elige según conexión, clave y gasto"
                },
                if (m == modo) "ACTIVO" else "",
                if (m == modo) Verde else Cian
            )
        }
        if (state.ajustes.endpointNube.isBlank()) Proximamente25(
            "Modo Nube con servidor propio",
            "Falta tu servidor Casa/Rentado encendido con endpoint " +
                "compatible con OpenAI; sin él, Nube no responde y " +
                "Automático cae a Local. Configúralo debajo."
        )
    }
}

@Composable
fun PanelClaveGasto25(state: UiState) {
    val ajustes = state.ajustes
    val gasto = gastoVigente(
        ajustes.gastoIAUsd, ajustes.gastoIAMes, System.currentTimeMillis()
    )
    val porcentaje = porcentajeGasto(gasto, ajustes.limiteGastoIAUsd)
    Panel25(if (porcentaje >= 90) Rojo else Cian) {
        Titulo25(
            "CLAVE_GASTO",
            if (state.iaHayClave) "CLAVE ACTIVA" else "SIN CLAVE",
            if (state.iaHayClave) Verde else Ambar
        )
        Trio25(
            listOf(
                Triple(
                    String.format("$%.2f", gasto), "Gasto del mes medido",
                    if (porcentaje >= 90) Rojo else Verde
                ),
                Triple(
                    if (ajustes.limiteGastoIAUsd > 0)
                        String.format("$%.2f", ajustes.limiteGastoIAUsd)
                    else "Sin límite",
                    "Tu límite mensual", Cian
                ),
                Triple("$porcentaje %", "Del límite consumido",
                    if (porcentaje >= 90) Rojo else Ambar)
            )
        )
        Spacer(Modifier.height(8.dp))
        Barra25(porcentaje / 100f, if (porcentaje >= 90) Rojo else Verde, Modifier.fillMaxWidth())
        Fila25(
            "IA", ajustes.proveedorIA,
            if (state.iaHayClave) "Clave ${state.iaClaveEnmascarada} cifrada con Keystore"
            else "Sin clave: Online no puede responder",
            "${ajustes.tokensIAEntradaMes + ajustes.tokensIASalidaMes} tokens",
            Cian
        )
        Nota25(
            "Al alcanzar tu límite, las llamadas Online se bloquean y " +
                "Automático responde Local. La clave nunca va en código ni registros."
        )
    }
}

@Composable
fun PanelEvidenciasIA25(state: UiState) {
    val analisis = state.iaAnalisis
    Panel25(Cian) {
        Titulo25(
            "EVIDENCIAS_IA",
            analisis?.let { "CONFIANZA ${it.confianza}%" } ?: "SIN ANÁLISIS",
            if (analisis != null) Verde else Ambar
        )
        if (analisis == null) {
            Nota25(
                "Todavía no hay análisis: genera uno en Análisis IA. Sin " +
                    "análisis no se inventan evidencias.", Ambar
            )
            return@Panel25
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Medidor25(analisis.confianza, Cian, Modifier.size(86.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "${analisis.simbolo} · ${analisis.sesgo}",
                    color = Texto, fontSize = 14.sp, fontWeight = FontWeight.Bold
                )
                Text(
                    "${analisis.modoUsado} · ${analisis.proveedor} · " +
                        hace25(analisis.generadoEn),
                    color = TextoSuave, fontSize = 11.5.sp
                )
                Spacer(Modifier.height(6.dp))
                Segmentos25(analisis.confianza, Cian, Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.height(10.dp))
        Trio25(
            listOf(
                Triple(
                    "${analisis.evidencias.count { it.aFavor == true }}",
                    "Evidencias a favor", Verde
                ),
                Triple(
                    "${analisis.evidencias.count { it.aFavor == false }}",
                    "Evidencias en contra", Rojo
                ),
                Triple("${analisis.riesgos.size}", "Riesgos declarados", Ambar)
            )
        )
        analisis.evidencias.take(3).forEach { e ->
            Fila25(
                when (e.aFavor) { true -> "✓"; false -> "✕"; else -> "•" },
                e.titulo, e.fuente,
                when (e.aFavor) { true -> "A FAVOR"; false -> "EN CONTRA"; else -> "CONTEXTO" },
                when (e.aFavor) { true -> Verde; false -> Rojo; else -> Cian }
            )
        }
        Nota25("Invalidación: ${analisis.invalidacion}")
    }
}

// ----------------------------------------------------------------
// FASE 7 · BACKEND / PUSH / AUTODIAGNÓSTICO
// ----------------------------------------------------------------
@Composable
fun PanelBackend25(state: UiState) {
    val servidor = state.servidor
    Panel25(if (servidor != null) Verde else Ambar) {
        Titulo25(
            "BACKEND",
            if (servidor != null) "SERVIDOR ACTIVO" else "SIN SERVIDOR",
            if (servidor != null) Verde else Ambar
        )
        if (servidor == null) {
            Trio25(
                listOf(
                    Triple(state.ajustes.tipoServidor, "Tipo elegido", Cian),
                    Triple(
                        if (state.ajustes.urlServidor.isBlank()) "Sin URL"
                        else "URL guardada",
                        "Dirección del servidor", Ambar
                    ),
                    Triple(
                        if (state.hayTokenServidor) "Con token" else "Sin token",
                        "Token cifrado",
                        if (state.hayTokenServidor) Verde else Ambar
                    )
                )
            )
            Proximamente25(
                "Vigilancia 24/7 con la app cerrada",
                "Falta tu servidor Casa/Rentado encendido con el backend " +
                    "(carpeta backend/ del repositorio). Sin servidor no " +
                    "hay 24/7 real: se declara, no se finge."
            )
        } else {
            Trio25(
                listOf(
                    Triple("${servidor.latenciaMs} ms", "Latencia medida", Cian),
                    Triple(servidor.version.ifBlank { "—" }, "Versión backend", Verde),
                    Triple(
                        if (servidor.baseDatosOk) "OK" else "ERROR",
                        "Base de datos",
                        if (servidor.baseDatosOk) Verde else Rojo
                    )
                )
            )
            servidor.tareas.take(3).forEach { t ->
                Fila25(
                    t.nombre.take(2).uppercase(), t.nombre, t.detalle,
                    "${t.latenciaMs} ms", if (t.ok) Verde else Rojo
                )
            }
            Nota25(
                "Comprobado ${hace25(servidor.comprobadoEn)} · alertas " +
                    "pendientes ${servidor.alertasPendientes} · en cola " +
                    "push ${servidor.alertasEnCola}"
            )
        }
    }
}

@Composable
fun PanelPush25(state: UiState) {
    val ajustes = state.ajustes
    val prioridades = ajustes.pushPrioridades.split(",").filter { it.isNotBlank() }
    Panel25(if (state.fcmTokenRegistrado) Verde else Ambar) {
        Titulo25(
            "PUSH",
            if (state.fcmTokenRegistrado) "TOKEN REGISTRADO" else "SIN FIREBASE",
            if (state.fcmTokenRegistrado) Verde else Ambar
        )
        Trio25(
            listOf(
                Triple("${prioridades.size}", "Prioridades activas", Cian),
                Triple(
                    if (ajustes.pushCriticasInmediatas) "Inmediatas" else "Agrupadas",
                    "Críticas", Verde
                ),
                Triple(
                    if (ajustes.pushSilencioNocturno) "Activo" else "Apagado",
                    "Silencio nocturno", Ambar
                )
            )
        )
        Fila25(
            "PUSH", "Prioridades",
            prioridades.joinToString(" · ").ifBlank { "Ninguna" },
            if (ajustes.pushResumenDiario) "Resumen ${ajustes.pushResumenHora}:00"
            else "Sin resumen",
            Cian
        )
        if (!state.fcmTokenRegistrado) Proximamente25(
            "Push real con la app cerrada",
            "Falta tu proyecto Firebase (google-services.json) y el " +
                "servidor con credenciales FCM. Las preferencias de " +
                "debajo se guardan, pero sin Firebase no llega push."
        )
        state.fcmError?.let { Nota25(it, Rojo) }
    }
}

@Composable
fun PanelAutodiagnostico25(state: UiState) {
    val diagnosticos = state.diagnosticos
    val salud = salud25(diagnosticos.map { it.estado })
    val operativas = diagnosticos.count { it.estado == "OPERATIVA" }
    val conError = diagnosticos.count { it.estado == "CON ERRORES" }
    Panel25(
        when {
            salud == null -> Ambar
            salud >= 80 -> Verde
            salud >= 50 -> Ambar
            else -> Rojo
        }
    ) {
        Titulo25(
            "AUTODIAGNOSTICO",
            salud?.let { "SALUD $it/100" } ?: "SIN COMPROBAR",
            when {
                salud == null -> Ambar
                salud >= 80 -> Verde
                salud >= 50 -> Ambar
                else -> Rojo
            }
        )
        Trio25(
            listOf(
                Triple("$operativas/${diagnosticos.size}", "Fuentes operativas", Verde),
                Triple("$conError", "Fuentes con errores",
                    if (conError == 0) Verde else Rojo),
                Triple(
                    if (state.diagnosticoEn > 0) hace25(state.diagnosticoEn)
                    else "Nunca",
                    "Última comprobación", Cian
                )
            )
        )
        diagnosticos.take(3).forEach { d ->
            Fila25(
                d.nombre.take(2).uppercase(), d.nombre, d.detalle,
                if (d.latenciaMs > 0) "${d.latenciaMs} ms" else d.estado,
                when (d.estado) {
                    "OPERATIVA" -> Verde
                    "DEGRADADA" -> Ambar
                    "CON ERRORES" -> Rojo
                    else -> TextoSuave
                }
            )
        }
        if (diagnosticos.isEmpty()) Nota25(
            "Sin comprobación en esta sesión: ejecuta el autodiagnóstico " +
                "debajo para medir cada fuente.", Ambar
        )
    }
}

// ----------------------------------------------------------------
// FASE 8 · ESCENARIOS
// ----------------------------------------------------------------
@Composable
fun PanelEscenarios25(conjunto: ConjuntoEscenarios?) {
    Panel25(Cian) {
        Titulo25(
            "ESCENARIOS",
            conjunto?.let { "CONFIANZA ${it.confianza}/100" } ?: "SIN DATOS",
            if (conjunto != null) Verde else Ambar
        )
        if (conjunto == null) {
            Nota25(
                "Sin serie diaria suficiente no se inventa ninguna " +
                    "probabilidad. Espera precios reales.", Ambar
            )
            return@Panel25
        }
        Trio25(
            conjunto.escenarios.take(3).map { e ->
                Triple(
                    "${e.probabilidadPct} %", e.nombre,
                    when (e.nombre) {
                        "ALCISTA" -> Verde
                        "BAJISTA" -> Rojo
                        else -> Cian
                    }
                )
            }
        )
        Spacer(Modifier.height(8.dp))
        conjunto.escenarios.forEach { e ->
            val color = when (e.nombre) {
                "ALCISTA" -> Verde
                "BAJISTA" -> Rojo
                else -> Cian
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    e.nombre, color = color, fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.width(72.dp)
                )
                Barra25(e.probabilidadPct / 100f, color, Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Text(
                    "${e.probabilidadPct} %", color = color, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
        }
        Nota25(
            "${conjunto.simbolo} · ${conjunto.fuente} · dato " +
                "${hace25(conjunto.datoEn)}. Probabilidad estimada por " +
                "reglas visibles, no certeza. Detalle e invalidación debajo."
        )
    }
}

// ----------------------------------------------------------------
// FASE 9 · CALIBRACIÓN / APRENDIZAJE / ACIERTOS
// ----------------------------------------------------------------
@Composable
fun PanelCalibracion25(
    tramos: List<TramoCalibracion>,
    errorCal: Double?,
    resumen: ResumenEvaluacion
) {
    val conMuestra = tramos.count { it.n > 0 }
    Panel25(Cian) {
        Titulo25(
            "CALIBRACION",
            errorCal?.let { "ERROR ${String.format("%.1f", it)} PTS" } ?: "SIN CASOS",
            if (errorCal != null) Verde else Ambar
        )
        Trio25(
            listOf(
                Triple("${resumen.cerrados}", "Casos cerrados reales", Cian),
                Triple("$conMuestra/${tramos.size}", "Tramos con muestra", Verde),
                Triple(
                    resumen.precisionPct?.let { String.format("%.1f %%", it) } ?: "—",
                    "Precisión medida", Ambar
                )
            )
        )
        tramos.filter { it.n > 0 }.take(3).forEach { t ->
            Fila25(
                "${t.desde}", "Confianza ${t.desde}–${t.hasta} %",
                "n=${t.n} casos cerrados",
                "real ${t.realPct?.let { String.format("%.0f %%", it) } ?: "—"}",
                Cian
            )
        }
        if (resumen.cerrados == 0) Nota25(
            "Sin casos cerrados no hay curva que dibujar sin inventarla.", Ambar
        ) else Nota25("Diagonal ideal frente a frecuencia real, con n visible debajo.")
    }
}

@Composable
fun PanelAprendizaje25(
    propuestas: List<PropuestaAjuste>,
    ajustes: List<AjusteAprendizajeEntity>,
    resumen: ResumenEvaluacion
) {
    val aplicados = ajustes.count { it.estado == "APLICADO" }
    val descartados = ajustes.count { it.estado == "DESCARTADO" || it.estado == "REVERTIDO" }
    Panel25(Verde) {
        Titulo25(
            "APRENDIZAJE",
            if (propuestas.isEmpty()) "SIN PROPUESTAS" else "${propuestas.size} PROPUESTAS",
            if (propuestas.isEmpty()) Cian else Ambar
        )
        Trio25(
            listOf(
                Triple("${propuestas.size}", "Propuestas con muestra real", Ambar),
                Triple("$aplicados", "Ajustes aplicados por ti", Verde),
                Triple("$descartados", "Descartados o revertidos", Rojo)
            )
        )
        propuestas.take(3).forEach { p ->
            Fila25(
                "±${abs(p.deltaConfianza)}", p.titulo,
                "Muestra real n=${p.n}", "${p.deltaConfianza} pts", Cian
            )
        }
        Nota25(
            "Solo se propone con n ≥ 10 por tramo y error claro; nada se " +
                "aplica solo. Casos cerrados que lo respaldan: ${resumen.cerrados}."
        )
    }
}

@Composable
fun PanelAciertos25(resumen: ResumenEvaluacion) {
    Panel25(Verde) {
        Titulo25(
            "ACIERTOS",
            resumen.precisionPct?.let { String.format("%.1f %%", it) } ?: "SIN DENOMINADOR",
            if (resumen.cerrados > 0) Verde else Ambar
        )
        Trio25(
            listOf(
                Triple("${resumen.aciertos}", "Aciertos", Verde),
                Triple("${resumen.fallos}", "Fallos", Rojo),
                Triple("${resumen.sinResultado}", "Sin resultado", Cian)
            )
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth()) {
            if (resumen.total > 0) {
                Box(
                    Modifier.weight(fraccion25(resumen.aciertos, resumen.total).coerceAtLeast(0.01f))
                        .height(10.dp).clip(RoundedCornerShape(50)).background(Verde)
                )
                Spacer(Modifier.width(3.dp))
                Box(
                    Modifier.weight(fraccion25(resumen.fallos, resumen.total).coerceAtLeast(0.01f))
                        .height(10.dp).clip(RoundedCornerShape(50)).background(Rojo)
                )
                Spacer(Modifier.width(3.dp))
                Box(
                    Modifier.weight(fraccion25(resumen.sinResultado, resumen.total).coerceAtLeast(0.01f))
                        .height(10.dp).clip(RoundedCornerShape(50)).background(Cian)
                )
            }
        }
        Nota25(
            "Denominador: ${resumen.cerrados} casos cerrados de " +
                "${resumen.total} evaluados. Se publican también los fallos."
        )
    }
}

// ----------------------------------------------------------------
// FASE 10 · MANUAL / SEGURIDAD / ACTUALIZACIÓN
// ----------------------------------------------------------------
@Composable
fun PanelManual25(temasVisibles: Int, nivel: String) {
    val porNivel = MANUAL_FASE10.groupingBy { it.nivel }.eachCount()
    Panel25(Cian) {
        Titulo25("MANUAL", "$temasVisibles TEMAS", Cian)
        Trio25(
            listOf(
                Triple("${porNivel["Básicos"] ?: 0}", "Temas básicos", Verde),
                Triple("${porNivel["Avanzado"] ?: 0}", "Temas avanzados", Cian),
                Triple("${porNivel["FAQ"] ?: 0}", "Preguntas frecuentes", Ambar)
            )
        )
        MANUAL_FASE10.take(3).forEach { tema ->
            Fila25(
                tema.seccion.take(2).uppercase(), tema.titulo,
                tema.descripcion, tema.nivel, Cian
            )
        }
        Nota25("Filtro actual: $nivel. Busca y abre cada tema debajo.")
    }
}

@Composable
fun PanelSeguridad25(state: UiState, chequeos: List<ChequeoSistema>, bateria: Int?) {
    val salud = puntuacionSalud(chequeos)
    val ok = chequeos.count { it.ok }
    Panel25(if (salud >= 80) Verde else Ambar) {
        Titulo25(
            "SEGURIDAD", "SALUD $salud/100",
            if (salud >= 80) Verde else Ambar
        )
        Trio25(
            listOf(
                Triple("$ok/${chequeos.size}", "Chequeos correctos", Verde),
                Triple(
                    bateria?.let { "$it %" } ?: "—", "Batería del teléfono", Cian
                ),
                Triple(
                    if (state.iaHayClave) "Cifrada" else "Sin clave",
                    "Clave IA (Keystore)",
                    if (state.iaHayClave) Verde else Ambar
                )
            )
        )
        Spacer(Modifier.height(8.dp))
        Segmentos25(salud, if (salud >= 80) Verde else Ambar, Modifier.fillMaxWidth())
        chequeos.take(3).forEach { c ->
            Fila25(
                if (c.ok) "✓" else "!",
                c.nombre, c.detalle,
                if (c.ok) "OK" else "REVISAR",
                if (c.ok) Verde else Rojo
            )
        }
        Nota25("Chequeos medidos en este teléfono, no declarados.")
    }
}

@Composable
fun PanelActualizacion25(
    version: String,
    codigo: Long,
    resultado: ResultadoActualizacion?
) {
    val estado = when (resultado) {
        is ResultadoActualizacion.Nueva -> "NUEVA DISPONIBLE" to Verde
        is ResultadoActualizacion.AlDia -> "AL DÍA" to Verde
        is ResultadoActualizacion.SinRelease -> "SIN RELEASE" to Ambar
        is ResultadoActualizacion.Error -> "SIN CONEXIÓN" to Rojo
        null -> "COMPROBANDO" to Cian
    }
    Panel25(estado.second) {
        Titulo25("ACTUALIZACION", estado.first, estado.second)
        Trio25(
            listOf(
                Triple(version, "Versión instalada", Cian),
                Triple("$codigo", "Compilación instalada", Verde),
                Triple(
                    when (resultado) {
                        is ResultadoActualizacion.Nueva -> resultado.release.etiqueta
                        is ResultadoActualizacion.AlDia ->
                            resultado.etiquetaUltima ?: "—"
                        else -> "—"
                    },
                    "Última en el repositorio", Ambar
                )
            )
        )
        Nota25(
            when (resultado) {
                is ResultadoActualizacion.Nueva ->
                    "Hay versión nueva: nada se descarga ni instala sin tu " +
                        "aceptación, con progreso 0–100 debajo."
                is ResultadoActualizacion.AlDia ->
                    "Ya tienes la última versión publicada."
                is ResultadoActualizacion.SinRelease -> resultado.motivo
                is ResultadoActualizacion.Error -> resultado.motivo
                null -> "Consultando el repositorio…"
            }
        )
    }
}

// ----------------------------------------------------------------
// DETALLE DE ACTIVO (sin lámina propia; patrón fase 24)
// ----------------------------------------------------------------
@Composable
fun PanelDetalleActivo25(state: UiState, def: AssetDef, quote: Quote?) {
    val color = quote?.let { colorVar25(it.variacion24h) } ?: Ambar
    Panel25(color) {
        Titulo25(
            "DETALLE_ACTIVO",
            when {
                quote == null -> "SIN PRECIO"
                state.wsConectado -> "EN VIVO"
                else -> "SONDEO"
            },
            if (quote == null) Ambar else Verde
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(CircleShape)
                    .background(Brush.radialGradient(listOf(color.copy(alpha = 0.75f), Color(0xFF04141F))))
                    .border(1.dp, color.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    def.simbolo.take(3), color = Texto, fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold, maxLines = 1
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "${def.simbolo} · ${def.nombre}", color = Texto,
                    fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${def.categoria.etiqueta} · ${quote?.fuente ?: def.fuente}",
                    color = TextoSuave, fontSize = 11.5.sp
                )
            }
            if (quote != null) Column(horizontalAlignment = Alignment.End) {
                Text(
                    formatoPrecio(quote.precio, def.decimales), color = Texto,
                    fontSize = 18.sp, fontWeight = FontWeight.ExtraBold
                )
                Text(
                    fv25(quote.variacion24h) + " 24 h", color = color,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
            }
        }
        if (quote != null && quote.serie.size >= 2) {
            Spacer(Modifier.height(8.dp))
            Spark25(quote.serie, color, Modifier.fillMaxWidth().height(54.dp))
        }
        Spacer(Modifier.height(10.dp))
        Trio25(
            listOf(
                Triple(
                    quote?.variacion1h?.let { fv25(it) } ?: "—",
                    "Variación 1 h real",
                    quote?.variacion1h?.let { colorVar25(it) } ?: TextoSuave
                ),
                Triple(
                    quote?.volumenRatio?.let { String.format("%.2f×", it) } ?: "—",
                    "Volumen frente a su media", Cian
                ),
                Triple(
                    quote?.let { hace25(it.datoEn) } ?: "sin dato",
                    "Hora del dato en fuente", Ambar
                )
            )
        )
        if (quote == null) Nota25(
            "Esperando precio real de ${def.fuente}; no se inventa ninguno.", Ambar
        )
    }
}
