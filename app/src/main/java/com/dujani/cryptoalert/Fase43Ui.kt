package com.dujani.cryptoalert

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// Fase 43: primitivas cobre desde cero de las 48 imagenes.
// Placa octogonal remachada, borde cobre con luz superior,
// interior metal negro con resplandor ambar tenue.
val Verde43 = Fase47Core.verdeEstado
val Rojo43 = Fase47Core.rojoCritico
val Suave43 = Fase47Core.textoSecundario

@Composable
fun Placa43(modifier: Modifier = Modifier, acento: Color = Cobre41,
            alTocar: (() -> Unit)? = null, contenido: @Composable () -> Unit) {
    // Fase 48 TEMAS: contorno 0-100 aplicado de verdad al borde.
    val borde48 = Fase48Core.bordeDp(LocalTema48.current.contorno)
    var m = modifier.shadow(Fase47Core.elevacionPanel, forma42, spotColor = Color.Black.copy(alpha = .85f))
        .clip(forma42)
        .background(Brush.verticalGradient(listOf(Fase47Core.metalOscuro, Fase47Core.superficieElevada, Fase47Core.fondoSecundario)))
        .border(borde48, Brush.verticalGradient(listOf(Ambar41, Color(0xFFFF7A1A), Color(0xFF7A3E0E))), forma42) // Fase 59: tarjetas fondo gris, contorno naranja
    if (alTocar != null) m = m.clickable { alTocar() }
    Box(m) {
        TexturaMetal44()
        FondoShaderOmega(forma42, acento)
        MarcoMetal44()
        // Fase 68: ALTURA DE CONTORNOS manda en la altura de
        // cada placa/tarjeta/fila (relleno vertical), sin
        // tocar el ancho.
        Box(Modifier.padding(horizontal = 13.dp)
            .rellenoContorno69(11f)) { contenido() }
    }
}

@Composable
fun Etiqueta43(texto: String, color: Color = Cobre41, tam: Int = 11) {
    Text(Idioma57.t(texto).uppercase(), color = color, fontSize = tam.sp, fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
fun Chip43(texto: String, elegido: Boolean = false, color: Color = Ambar41,
           modifier: Modifier = Modifier, tamanoSp: Int = 13,
           familiaFuente: FontFamily? = null,
           alTocar: (() -> Unit)? = null) {
    var m = modifier.clip(forma42Chica)
        .background(if (elegido) Brush.verticalGradient(listOf(Fase47Core.metalOscuro, Fase47Core.fondoSecundario))
                    else Brush.verticalGradient(listOf(Fase47Core.superficieElevada, Fase47Core.fondoSecundario)))
        .border(Fase48Core.bordeDp(LocalTema48.current.contorno), Brush.verticalGradient(listOf(Ambar41, Color(0xFFFF7A1A), Color(0xFF7A3E0E))), forma42Chica) // Fase 61: solo contorno naranja
    if (alTocar != null) m = m.clickable { alTocar() }
    Box(m, contentAlignment = Alignment.Center) {
        // Fase 45: chip metalico con textura de su imagen y marco.
        TexturaMetal44(if (elegido) .35f else .65f)
        MarcoMetal44(forma42Chica)
        Text(Idioma57.t(texto).uppercase(), color = if (elegido) Ambar41 else color,
            fontSize = tamanoSp.sp, fontWeight = FontWeight.Bold, maxLines = 1,
            fontFamily = familiaFuente,
            modifier = Modifier.padding(
                horizontal = if (tamanoSp <= 11) 5.dp else 12.dp)
                .rellenoContorno69(7f))
    }
}

@Composable
fun Proximamente43(texto: String = "PRÓXIMAMENTE") {
    Box(Modifier.fillMaxWidth().clip(forma42Chica)
        .background(Brush.horizontalGradient(listOf(Color(0xFF3A0D08), Color(0xFF5E1408), Color(0xFF3A0D08))))
        .border(Fase48Core.bordeDp(LocalTema48.current.contorno), Rojo43, forma42Chica),
        contentAlignment = Alignment.Center) {
        TexturaMetal44(.45f)
        MarcoMetal44(forma42Chica)
        Text(Idioma57.t(texto).uppercase(), color = Color(0xFFFF6B57), fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp,
            modifier = Modifier.rellenoContorno69(9f))
    }
}

@Composable
// Fase 58: letra de botones igual en toda la app.
fun Boton43(texto: String, tamanoSp: Int = 16, alTocar: () -> Unit) =
    BotonAmbar42(texto, tamanoSp = tamanoSp) { alTocar() }

@Composable
fun Barra43(fraccion: Float, color: Color = Ambar41, alto: Int = 9,
            modifier: Modifier = Modifier) {
    val altoBarra = Fase68Core.altura68(alto.toFloat(),
        LocalTema48.current.alturaContornos).dp
    Box(modifier.fillMaxWidth().height(altoBarra).clip(CircleShape)
        .background(Fase47Core.fondo)
        .border(Fase48Core.bordeDp(LocalTema48.current.contorno),
            Brush.horizontalGradient(listOf(Ambar41, Color(0xFF7A3E0E))),
            CircleShape)) {
        Box(Modifier.fillMaxWidth(fraccion.coerceIn(0f, 1f)).fillMaxHeight()
            .clip(CircleShape)
            .background(Brush.horizontalGradient(listOf(color.copy(alpha=.65f), color, color.copy(alpha=.85f)))))
        // Fase 45: segmentos y especular, como las barras de las imagenes.
        Canvas(Modifier.matchParentSize()) {
            drawRect(Brush.verticalGradient(listOf(
                Color.White.copy(alpha = .35f), Color.Transparent,
                Color.Black.copy(alpha = .35f))))
            val paso = size.width / 24f
            for (i in 1 until 24) {
                drawLine(Color.Black.copy(alpha = .45f),
                    Offset(paso * i, 1f), Offset(paso * i, size.height - 1f), 1.6f)
            }
        }
    }
}

@Composable
fun IconoActivo43(simbolo: String, tam: Int = 48) {
    // Fase 50: marca oficial centrada; ya no se usan los bitmap
    // de moneda descentrados ni el brillo desplazado.
    IconoOficial50(simbolo, tam)
}

fun precio43(def: AssetDef, q: Quote?): String = when {
    q == null -> "SIN DATO"
    // Indices (pts) y par USD/MXN no son cifras en USD: sin convertir.
    def.unidad != "USD" -> formatoNumero(q.precio, def.decimales) + " " + def.unidad
    else -> formatoPrecio(q.precio, def.decimales.coerceAtMost(2))
}

fun hora43(ms: Long): String {
    if (ms <= 0) return "SIN HORA"
    val f = SimpleDateFormat("HH:mm", Locale("es", "MX"))
    f.timeZone = TimeZone.getTimeZone("America/Mexico_City")
    return f.format(Date(ms))
}

fun def43(state: UiState, id: String): AssetDef =
    universoSeguido(state.ajustes.activosActivos, state.ajustes.seguidosExtraDefs()).firstOrNull { it.id == id }
        ?: ACTIVOS.firstOrNull { it.id == id } ?: ACTIVOS[0]

fun activos43(state: UiState): List<AssetDef> = universoSeguido(state.ajustes.activosActivos, state.ajustes.seguidosExtraDefs())
fun cierres43(state: UiState, id: String): List<Double> =
    state.series.firstOrNull { it.assetId == id }?.puntos?.sortedBy { it.diaEn }?.map { it.cierre }
        ?: state.quotes[id]?.serie ?: emptyList()

/** Fase 69, Clonacion pro universal: mismo diseno de barras
 *  de la imagen de Dujani en tarjetas y al abrir un activo,
 *  completo, en todos los apartados con graficas: marco de
 *  cobre con tornillos, rejilla tenue, velas brillantes
 *  verdes/rojas con mecha, linea de media cobre y botones
 *  5M 15M 30M 1H 4H 1D 1S 1MES. La ultima barra es la del
 *  tiempo elegido en curso segun la hora real del mercado:
 *  crece con la fraccion transcurrida y cambia a la
 *  siguiente al completarse ese tiempo. */
@Composable
fun Grafico43(serie: List<Double>, modifier: Modifier = Modifier,
              color: Color = Ambar41, velas: Boolean = false,
              tiempoInicial: String = "15M",
              conTiempos: Boolean = true) {
    var tiempo by remember { mutableStateOf(tiempoInicial) }
    var ahora by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(tiempo) {
        while (true) {
            ahora = System.currentTimeMillis()
            delay(1000L)
        }
    }
    Box(modifier.fillMaxWidth().clip(forma42)
        .background(Brush.verticalGradient(listOf(
            Color(0xFF17120E), Color(0xFF0B0908), Color(0xFF050403))))
        .border(2.dp, Brush.verticalGradient(listOf(
            Color(0xFFB46A28), Color(0xFF7A3E0E), Color(0xFF4A2408))), forma42)
        .padding(horizontal = 9.dp).rellenoContorno69(9f)) {
        Column {
            if (conTiempos) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Fase69GrafCore.tiempos.forEach { t ->
                        Chip43(t, elegido = t == tiempo, tamanoSp = 11,
                            modifier = Modifier.weight(1f)) { tiempo = t }
                    }
                }
                Spacer(Modifier.height(7.dp))
            }
            Canvas(Modifier.fillMaxWidth().height(150.dp)) {
                for (i in 0..5) drawLine(
                    Color(0xFF8A5A2A).copy(alpha = .22f),
                    Offset(0f, size.height * i / 5f),
                    Offset(size.width, size.height * i / 5f), 1f)
                for (i in 0..7) drawLine(
                    Color(0xFF8A5A2A).copy(alpha = .16f),
                    Offset(size.width * i / 7f, 0f),
                    Offset(size.width * i / 7f, size.height), 1f)
                // Tornillos de esquina del marco de cobre.
                listOf(Offset(9f, 9f), Offset(size.width - 9f, 9f),
                    Offset(9f, size.height - 9f),
                    Offset(size.width - 9f, size.height - 9f)).forEach { c ->
                    drawCircle(Color(0xFF8A4A12), 6f, c)
                    drawCircle(Color(0xFFFFB35C), 3.4f, c)
                    drawLine(Color(0xFF3A1E06), Offset(c.x - 3f, c.y),
                        Offset(c.x + 3f, c.y), 1.6f)
                }
                if (serie.size < 2) {
                    drawCircle(Cobre41.copy(alpha = .5f), 4f, center)
                    return@Canvas
                }
                val min = serie.min(); val max = serie.max()
                val rango = if (max - min == 0.0) 1.0 else max - min
                fun yDe(v: Double): Float = size.height -
                    ((v - min) / rango).toFloat() * (size.height * .84f) -
                    size.height * .08f
                val visibles = minOf(serie.size, 36).coerceAtLeast(2)
                val paso = size.width / visibles
                val desde = serie.size - visibles
                // Linea de media cobre bajo las barras.
                val media = Path()
                for (i in desde until serie.size) {
                    val ventana = serie.subList(maxOf(0, i - 6), i + 1)
                    val x = paso * (i - desde) + paso / 2f
                    val y = yDe(ventana.average())
                    if (i == desde) media.moveTo(x, y) else media.lineTo(x, y)
                }
                drawPath(media, Color(0xFFD98A4A), style = Stroke(2.6f))
                val fraccion = Fase69GrafCore.fraccionBarra69(ahora, tiempo)
                for (i in maxOf(1, desde) until serie.size) {
                    val sube = serie[i] >= serie[i - 1]
                    val c = if (sube) Color(0xFF2ED573) else Color(0xFFE63B3B)
                    val x = paso * (i - desde) + paso / 2f
                    val y1 = yDe(serie[i - 1]); val y2 = yDe(serie[i])
                    val esUltima = i == serie.size - 1
                    // La ultima barra crece con el tiempo real
                    // transcurrido; al completarse cambia.
                    val ancho = paso * .62f *
                        if (esUltima) maxOf(.18f, fraccion) else 1f
                    drawLine(c, Offset(x, minOf(y1, y2) - 9f),
                        Offset(x, maxOf(y1, y2) + 9f), 2f)
                    drawRect(Brush.horizontalGradient(listOf(
                        c.copy(alpha = .55f), c,
                        Color.White.copy(alpha = .35f), c)),
                        Offset(x - ancho / 2f, minOf(y1, y2)),
                        Size(ancho, maxOf(4f, abs(y2 - y1))))
                    drawRect(c, Offset(x - ancho / 2f, minOf(y1, y2)),
                        Size(ancho, maxOf(4f, abs(y2 - y1))),
                        style = Stroke(1.4f))
                }
            }
        }
    }
}

@Composable
fun Spark43(serie: List<Double>, positivo: Boolean,
            modifier: Modifier = Modifier, tiempo: String = "15M") {
    var ahora by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(tiempo) {
        while (true) {
            ahora = System.currentTimeMillis()
            delay(1000L)
        }
    }
    // Fase 69: mismo diseno de barras en las tarjetas, con
    // linea de media cobre y ultima barra sincronizada al
    // tiempo elegido segun la hora real del mercado.
    Canvas(modifier.height(Fase64Core.altoSparkDp.dp)) {
        if (serie.size < 2) return@Canvas
        val min = serie.min(); val max = serie.max()
        val rango = if (max - min == 0.0) 1.0 else max - min
        fun yDe(v: Double): Float =
            size.height - ((v - min) / rango).toFloat() *
                (size.height - 6f) - 3f
        val visibles = minOf(serie.size, 24).coerceAtLeast(2)
        val paso = size.width / visibles
        val desde = serie.size - visibles
        val media = Path()
        for (i in desde until serie.size) {
            val ventana = serie.subList(maxOf(0, i - 6), i + 1)
            val x = paso * (i - desde) + paso / 2f
            val y = yDe(ventana.average())
            if (i == desde) media.moveTo(x, y) else media.lineTo(x, y)
        }
        drawPath(media, Color(0xFFD98A4A), style = Stroke(1.8f))
        val fraccion = Fase69GrafCore.fraccionBarra69(ahora, tiempo)
        for (i in maxOf(1, desde) until serie.size) {
            val c = if (serie[i] >= serie[i - 1]) Color(0xFF2ED573)
                else Color(0xFFE63B3B)
            val x = paso * (i - desde) + paso / 2f
            val y1 = yDe(serie[i - 1]); val y2 = yDe(serie[i])
            val esUltima = i == serie.size - 1
            val ancho = paso * .62f *
                if (esUltima) maxOf(.18f, fraccion) else 1f
            drawLine(c, Offset(x, minOf(y1, y2) - 3f),
                Offset(x, maxOf(y1, y2) + 3f), 1.4f)
            drawRect(Brush.horizontalGradient(listOf(
                c.copy(alpha = .55f), c, Color.White.copy(alpha = .3f), c)),
                Offset(x - ancho / 2f, minOf(y1, y2)),
                Size(ancho, maxOf(2.5f, abs(y2 - y1))))
        }
    }
}

/** Velocimetro realista como 001: 50 segmentos con degradado
 *  rojo-naranja-ambar-lima-verde, glow, aros metalicos, marcas,
 *  aguja con volumen y buje tornillo. Valor real, no maqueta. */
@Composable
fun Medidor43(valor: Int, etiqueta: String, modifier: Modifier = Modifier,
              alto: Int = 190) {
    Box(modifier.fillMaxWidth().height(alto.dp), contentAlignment = Alignment.Center) {
        // Fase 48: informacion en el fondo, DETRAS de la aguja,
        // sin fondo negro transparente encima del velocimetro.
        Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 17.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            val color49 = colorMiedo49(valor)
            Text("$valor", style = TextStyle(color = color49,
                    shadow = Shadow(color49.copy(alpha = .9f),
                        Offset(0f, 0f), 22f)),
                fontSize = 42.sp, fontWeight = FontWeight.ExtraBold)
            Text(etiqueta.uppercase(), color = color49,
                fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Canvas(Modifier.fillMaxSize()) {
            val centro = Offset(size.width / 2f, size.height * .92f)
            // Fase 45: deja sitio a MIEDO/CODICIA sin recortarlas,
            // como la captura de Dujani frente a la imagen 001.
            val radio = minOf(size.width * .29f, size.height * .82f)
            val grosor = radio * .21f
            fun colorSeg(f: Float): Color {
                val paradas = listOf(Fase47Core.rojoCritico, Color(0xFFD96A5A),
                    Fase47Core.ambarAdvertencia, Color(0xFFD8C25A), Color(0xFF8FCB6A),
                    Fase47Core.verdeEstado)
                val pos = f.coerceIn(0f, .999f) * (paradas.size - 1)
                val i = pos.toInt(); val frac = pos - i
                val a = paradas[i]; val b = paradas[i + 1]
                return Color(a.red + (b.red - a.red) * frac,
                    a.green + (b.green - a.green) * frac,
                    a.blue + (b.blue - a.blue) * frac)
            }
            // Aro exterior metalico con luz.
            drawArc(Brush.linearGradient(listOf(Color(0xFFFFD9A0),
                Color(0xFF8A4A12), Color(0xFFFFB35C))),
                180f, 180f, false, Offset(centro.x - radio - grosor * .62f,
                centro.y - radio - grosor * .62f),
                Size((radio + grosor * .62f) * 2, (radio + grosor * .62f) * 2),
                style = Stroke(4f))
            // Glow bajo los segmentos.
            for (i in 0 until 50) {
                val c = colorSeg(i / 49f)
                drawArc(c.copy(alpha = .28f), 180f + i * 3.6f + .7f, 2.2f, false,
                    Offset(centro.x - radio, centro.y - radio),
                    Size(radio * 2, radio * 2), style = Stroke(grosor * 1.5f))
            }
            // Segmentos con bisel: base oscura, cuerpo, luz superior.
            for (i in 0 until 50) {
                val c = colorSeg(i / 49f)
                val ini = 180f + i * 3.6f + .7f
                drawArc(Color.Black.copy(alpha = .65f), ini, 2.2f, false,
                    Offset(centro.x - radio, centro.y - radio + 3f),
                    Size(radio * 2, radio * 2), style = Stroke(grosor))
                drawArc(c, ini, 2.2f, false,
                    Offset(centro.x - radio, centro.y - radio),
                    Size(radio * 2, radio * 2), style = Stroke(grosor))
                drawArc(Color.White.copy(alpha = .32f), ini, 2.2f, false,
                    Offset(centro.x - radio, centro.y - radio),
                    Size(radio * 2, radio * 2),
                    style = Stroke(grosor * .34f))
            }
            // Aro interior y marcas 0/50/100.
            drawArc(CobreClaro44.copy(alpha = .75f), 180f, 180f, false,
                Offset(centro.x - radio + grosor * .62f,
                    centro.y - radio + grosor * .62f),
                Size((radio - grosor * .62f) * 2, (radio - grosor * .62f) * 2),
                style = Stroke(2.5f))
            for (v in 0..100 step 10) {
                val ang = (180.0 - v * 1.8) * PI / 180.0
                val r1 = radio + grosor * .72f; val r2 = r1 + 9f
                drawLine(CobreClaro44.copy(alpha = .8f),
                    Offset(centro.x + (r1 * cos(ang)).toFloat(),
                        centro.y - (r1 * sin(ang)).toFloat()),
                    Offset(centro.x + (r2 * cos(ang)).toFloat(),
                        centro.y - (r2 * sin(ang)).toFloat()), 2.4f)
            }
            // Etiquetas MIEDO / CODICIA (sin NEUTRAL, orden fase 49) y escala 0-50-100
            // como la imagen, sin salir de la placa.
            with(drawContext.canvas.nativeCanvas) {
                val paint = android.graphics.Paint().apply {
                    isAntiAlias = true; textSize = 29f
                    typeface = Fuentes54.typefaceActual?.let { android.graphics.Typeface.create(it, android.graphics.Typeface.BOLD) } ?: android.graphics.Typeface.DEFAULT_BOLD
                }
                paint.color = android.graphics.Color.rgb(240, 90, 60)
                drawText("MIEDO", 4f, centro.y - radio * .42f, paint)
                paint.color = android.graphics.Color.rgb(80, 220, 90)
                val anchoCodicia = paint.measureText("CODICIA")
                drawText("CODICIA", size.width - anchoCodicia - 4f,
                    centro.y - radio * .42f, paint)
                paint.color = android.graphics.Color.rgb(201, 184, 166)
                paint.textSize = 22f
                drawText("0", centro.x - radio - 8f, size.height - 4f, paint)
                val ancho50 = paint.measureText("50")
                drawText("50", centro.x - ancho50 / 2f, size.height - 4f, paint)
                val ancho100 = paint.measureText("100")
                drawText("100", centro.x + radio - ancho100 + 8f,
                    size.height - 4f, paint)
            }
            // Aguja con volumen: sombra, cuerpo ambar, filo blanco.
            val ang = (180.0 - valor.coerceIn(0, 100) * 1.8) * PI / 180.0
            val punta = Offset(centro.x + (radio * .88f * cos(ang)).toFloat(),
                centro.y - (radio * .88f * sin(ang)).toFloat())
            val perp = Offset((-sin(ang)).toFloat(), (-cos(ang)).toFloat())
            val aguja = Path().apply {
                moveTo(punta.x, punta.y)
                lineTo(centro.x + perp.x * 9f, centro.y + perp.y * 9f)
                lineTo(centro.x - perp.x * 9f, centro.y - perp.y * 9f)
                close()
            }
            drawPath(aguja, Color.Black.copy(alpha = .6f))
            drawLine(Brush.linearGradient(listOf(Color(0xFF8A4A12),
                Color(0xFFFFC65C), Color(0xFFFFE2B8))),
                centro, punta, 7f, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = .85f), centro, punta, 2f,
                cap = StrokeCap.Round)
            tornillo44(centro, 16f)
        }
    }
}
@Composable
fun Anillo43(porcentaje: Int, texto: String, tam: Int = 132) {
    Box(Modifier.size(tam.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            // Fase 45: aro metalico segmentado con glow, como 029-031.
            drawCircle(Brush.radialGradient(listOf(
                Color(0xFF3A2410), Color(0xFF120D09))), size.minDimension * .48f, center)
            for (i in 0 until 48) {
                val ang = i * 7.5 * PI / 180.0
                val r1 = size.minDimension * .43f; val r2 = size.minDimension * .485f
                drawLine(Cobre41.copy(alpha = .55f),
                    Offset(center.x + (r1 * cos(ang)).toFloat(),
                        center.y + (r1 * sin(ang)).toFloat()),
                    Offset(center.x + (r2 * cos(ang)).toFloat(),
                        center.y + (r2 * sin(ang)).toFloat()), 2f)
            }
            drawArc(Ambar41.copy(alpha = .28f), -90f,
                360f * porcentaje.coerceIn(0, 100) / 100f, false,
                Offset(10f, 10f), Size(size.width - 20f, size.height - 20f),
                style = Stroke(27f, cap = StrokeCap.Round))
            drawArc(Color(0xFF332619), -90f, 360f, false,
                Offset(10f, 10f), Size(size.width - 20f, size.height - 20f),
                style = Stroke(17f, cap = StrokeCap.Round))
            drawArc(Brush.sweepGradient(listOf(Cobre41, Ambar41, Color(0xFFFFC65C))),
                -90f, 360f * porcentaje.coerceIn(0, 100) / 100f, false,
                Offset(10f, 10f), Size(size.width - 20f, size.height - 20f),
                style = Stroke(17f, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$porcentaje%", color = Crema42, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Text(texto.uppercase(), color = Suave43, fontSize = 10.sp, textAlign = TextAlign.Center)
        }
    }
}

/** Radar clonado de la tercera imagen de Dujani (fase 64,
 *  Clonacion pro universal): disco circular verde con aro
 *  metalico y remaches, anillos y radios verdes, sector de
 *  barrido verde brillante, puntos rojos/verdes con etiqueta,
 *  fondo de matriz de puntos verdes a la izquierda y rojos a
 *  la derecha, chips BTC/ETH/XRP/XLM/HBAR en las esquinas y
 *  ALCANCE 360 al pie. Datos reales en chips y puntos. */
@Composable
fun Radar43(state: UiState, modifier: Modifier = Modifier, margenChipsTop: Int = 12) {
    val transicion = rememberInfiniteTransition(label = "radar64")
    val giro by transicion.animateFloat(0f, 360f,
        infiniteRepeatable(tween(Fase54Core.rotacionRadarMs, easing = LinearEasing), RepeatMode.Restart),
        label = "barrido64")
    val activos = activos43(state).take(8)
    // Fase 66: los cinco botones del radar cambian cada 10
    // segundos de forma aleatoria por todo el mercado seguido
    // con cotizacion real (divisas, criptomonedas, empresas,
    // indices, materias primas...), como Inicio fase 63: se
    // baraja el pool y al agotarse se vuelve a barajar.
    val pool66 = activos43(state)
        .filter { state.quotes.containsKey(it.id) }
        .ifEmpty { activos43(state) }
    var orden66 by remember(pool66.map { it.id }) {
        mutableStateOf(pool66.shuffled()) }
    var desplazamiento66 by remember { mutableIntStateOf(0) }
    LaunchedEffect(pool66.size) {
        while (pool66.size > Fase66Core.cantidadChips) {
            delay(Fase66Core.rotacionChipsMs)
            val siguiente = Fase66Core.siguienteDesplazamiento(
                pool66.size, desplazamiento66)
            if (siguiente == 0) orden66 = pool66.shuffled()
            desplazamiento66 = siguiente
        }
    }
    val chips66 = Fase66Core.ventana(orden66, desplazamiento66)
    // Fase 71: puntos verdes/rojos rebotando aleatoriamente en
    // bucle sin detenerse, 30 % mas lento que antes (reloj
    // propio de 60 s; el tiempo de las luces avanza al 70 %).
    val ciclo71 by transicion.animateFloat(0f, 1f,
        infiniteRepeatable(tween(60_000, easing = LinearEasing),
            RepeatMode.Restart), label = "rebote71")
    val t71 = ciclo71 * 60f * Fase71Extra.factorVelocidadRadar71
    // Fase 71: en lugar de T-02/T-07, el icono oficial de cada
    // mercado, rotando aleatoriamente cada 10 segundos por
    // todo el mercado con cotizacion real.
    var ordenIconos71 by remember(pool66.map { it.id }) {
        mutableStateOf(pool66.shuffled()) }
    var desplazamientoIconos71 by remember { mutableIntStateOf(0) }
    LaunchedEffect(pool66.size) {
        while (pool66.size > Fase71Extra.iconosRadar71) {
            delay(Fase71Extra.rotacionIconosRadarMs71)
            val siguiente = desplazamientoIconos71 +
                Fase71Extra.iconosRadar71
            if (siguiente >= pool66.size) {
                ordenIconos71 = pool66.shuffled()
                desplazamientoIconos71 = 0
            } else desplazamientoIconos71 = siguiente
        }
    }
    val iconos71 = (0 until Fase71Extra.iconosRadar71).mapNotNull {
        ordenIconos71.getOrNull(
            (desplazamientoIconos71 + it) % ordenIconos71.size
                .coerceAtLeast(1)) }
    val verde64 = Color(Fase64Core.verdeRadar)
    val verdeSuave64 = Color(0xFF2ECC71)
    Box(modifier.fillMaxWidth().heightIn(min = Fase54Core.altoRadarMinDp.dp)
        .clip(forma42)
        .background(Brush.radialGradient(listOf(
            Color(0xFF0B120B), Color(0xFF050805), Color(0xFF020302)))),
        contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val centro = center
            val radio = minOf(size.width, size.height) * .415f
            // Fondo: matriz de puntos, verdes a la izquierda y
            // rojos a la derecha, como la tercera imagen.
            var fila = 0
            var y = 7f
            while (y < size.height) {
                var x = 7f + if (fila % 2 == 0) 0f else 7f
                var col = 0
                while (x < size.width) {
                    val semilla = (fila * 31 + col * 17) % 5
                    if (semilla != 0) {
                        val frac = x / size.width
                        val c = when {
                            frac < .45f -> verdeSuave64
                            frac > .62f -> Color(0xFFE02040)
                            else -> if ((fila + col) % 2 == 0) verdeSuave64
                                else Color(0xFFE02040)
                        }
                        drawCircle(c.copy(alpha = .10f + .07f * semilla),
                            1.9f, Offset(x, y))
                    }
                    x += 14f; col++
                }
                y += 14f; fila++
            }
            // Disco interior verde oscuro.
            drawCircle(Brush.radialGradient(listOf(
                Color(0xFF12351C), Color(0xFF081A0E), Color(0xFF020604)),
                center = centro, radius = radio), radio, centro)
            // Anillos concentricos verdes.
            for (i in 1..6) {
                drawCircle(verdeSuave64.copy(alpha = if (i == 6) .75f else .38f),
                    radio * i / 6f, centro, style = Stroke(1.4f))
            }
            // Radios cada 30 grados.
            for (i in 0 until 12) {
                val ang = i * 30.0 * PI / 180.0
                drawLine(verdeSuave64.copy(alpha = .30f), centro,
                    Offset(centro.x + (radio * cos(ang)).toFloat(),
                        centro.y + (radio * sin(ang)).toFloat()), 1.1f)
            }
            // Sector de barrido verde con estela.
            for (k in 5 downTo 1) {
                drawArc(verde64.copy(alpha = .05f + .045f * (6 - k)),
                    startAngle = giro - 11f * k, sweepAngle = 11f,
                    useCenter = true,
                    topLeft = Offset(centro.x - radio, centro.y - radio),
                    size = Size(radio * 2, radio * 2))
            }
            val angHaz = giro * PI / 180.0
            val punta = Offset(centro.x + (radio * cos(angHaz)).toFloat(),
                centro.y + (radio * sin(angHaz)).toFloat())
            drawLine(verde64.copy(alpha = .35f), centro, punta, 9f,
                cap = StrokeCap.Round)
            drawLine(verde64, centro, punta, 3.2f, cap = StrokeCap.Round)
            drawLine(Color(0xFFD8FFE2), centro, punta, 1.2f,
                cap = StrokeCap.Round)
            // Fase 71: los puntos con icono se dibujan como
            // composables encima (icono oficial + punto verde
            // alcista o rojo bajista); aqui solo las luces
            // adicionales pequenas rojas/verdes rebotando.
            for (i in 0 until Fase53Core.luces) {
                val (lx, ly) = Fase71Extra.rebote71(100 + i, t71)
                val verde = Fase53Core.luz53(100 + i, t71).third
                val p = Offset(centro.x + lx * radio * .88f,
                    centro.y + ly * radio * .88f)
                val c = if (verde) verde64 else Color(0xFFFF3040)
                drawCircle(c.copy(alpha = .28f), 9f, p)
                drawCircle(c, 3.8f, p)
                drawCircle(Color.White.copy(alpha = .9f), 1.4f, p)
            }
            // Aro metalico exterior con relieve y remaches.
            drawCircle(Color(0xFF11150F), radio + 17f, centro,
                style = Stroke(17f))
            drawCircle(Brush.sweepGradient(listOf(
                Color(0xFF9AA39A), Color(0xFF2A2E28), Color(0xFFC8D2C4),
                Color(0xFF22261F), Color(0xFF8A948A), Color(0xFF2A2E28),
                Color(0xFF9AA39A)), center = centro),
                radio + 14f, centro, style = Stroke(10f))
            drawCircle(Color(0xFF050705), radio + 6f, centro,
                style = Stroke(3f))
            drawCircle(verdeSuave64.copy(alpha = .8f), radio + 2f, centro,
                style = Stroke(1.8f))
            for (i in 0 until 12) {
                val ang = i * 30.0 * PI / 180.0
                val p = Offset(centro.x + ((radio + 14f) * cos(ang)).toFloat(),
                    centro.y + ((radio + 14f) * sin(ang)).toFloat())
                drawCircle(Color(0xFF0A0C09), 5.2f, p)
                drawCircle(Color(0xFFB9C4B4), 3.6f, p)
                drawCircle(Color.White.copy(alpha = .75f), 1.3f,
                    Offset(p.x - 1.2f, p.y - 1.2f))
            }
            // Grados del aro: 0, 90, 180, 270.
            listOf("0°" to -90.0, "90°" to 0.0, "180°" to 90.0,
                "270°" to 180.0).forEach { (txt, grados) ->
                val ang = grados * PI / 180.0
                val p = Offset(centro.x + ((radio + 30f) * cos(ang)).toFloat(),
                    centro.y + ((radio + 30f) * sin(ang)).toFloat())
                drawContext.canvas.nativeCanvas.drawText(txt, p.x - 13f,
                    p.y + 6f, android.graphics.Paint().apply {
                        color = android.graphics.Color.argb(210, 190, 205, 190)
                        textSize = 20f
                        isAntiAlias = true
                    })
            }
            // Centro del radar.
            drawCircle(verde64.copy(alpha = .5f), 11f, centro,
                style = Stroke(1.8f))
            drawCircle(Color(0xFFD8FFE2), 4f, centro)
        }
        // Fase 71: icono oficial de cada mercado en placa
        // industrial, rebotando con su punto verde alcista o
        // rojo bajista al lado, segun la variacion real.
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val densidad71 = LocalDensity.current
            val anchoPx = with(densidad71) { maxWidth.toPx() }
            val altoPx = with(densidad71) { maxHeight.toPx() }
            val radioPx = minOf(anchoPx, altoPx) * .415f
            iconos71.forEachIndexed { i, def ->
                val (lx, ly) = Fase71Extra.rebote71(i + 1, t71)
                val alcista = (state.quotes[def.id]?.variacion24h
                    ?: 0.0) >= 0
                Row(
                    Modifier.offset {
                        IntOffset(
                            (anchoPx / 2 + lx * radioPx * .84f - 17f)
                                .toInt(),
                            (altoPx / 2 + ly * radioPx * .84f - 17f)
                                .toInt())
                    }
                    .clip(forma42Chica)
                    .background(Color(0xFF0B100C).copy(alpha = .92f))
                    .border(1.2.dp, Color(0xFF4A7A5C), forma42Chica)
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    IconoActivo43(def.simbolo, 24)
                    Spacer(Modifier.width(4.dp))
                    Box(Modifier.size(9.dp).clip(CircleShape)
                        .background(if (alcista) verde64
                            else Color(0xFFFF3040))
                        .border(1.dp, Color.White.copy(alpha = .8f),
                            CircleShape))
                }
            }
        }
        // Chips como la imagen: BTC arriba izquierda, ETH arriba
        // derecha, XRP centro derecha, XLM abajo izquierda,
        // HBAR abajo derecha, con el dato real de cada activo.
        val posiciones = listOf(
            Alignment.TopStart, Alignment.TopEnd, Alignment.CenterEnd,
            Alignment.BottomStart, Alignment.BottomEnd)
        chips66.forEachIndexed { i, def ->
            val q = state.quotes[def.id]
            Row(
                Modifier.align(posiciones[i]).padding(
                    horizontal = 8.dp,
                    vertical = if (i == 2) 0.dp else margenChipsTop.dp)
                    .clip(forma42Chica)
                    .background(Color(0xFF0B100C).copy(alpha = .94f))
                    .border(1.2.dp, Color(0xFF4A7A5C), forma42Chica)
                    .padding(horizontal = 8.dp).rellenoContorno69(6f),
                verticalAlignment = Alignment.CenterVertically) {
                IconoActivo43(def.simbolo, 26)
                Spacer(Modifier.width(7.dp))
                Column {
                    Text(def.simbolo, color = Color.White, fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    Text(q?.let { formatoVariacion(it.variacion24h) } ?: "SIN DATO",
                        color = if ((q?.variacion24h ?: 0.0) >= 0)
                            VerdeGrafica49 else RojoGrafica49,
                        fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1)
                }
            }
        }
        // Fase 66: EN VIVO en el lugar de ALCANCE 360, con el
        // mismo contorno (pastilla con borde verde).
        Text(Fase66Core.textoPieRadar, color = Color(0xFF8CFFA8), fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.BottomCenter)
                .clip(forma42Chica)
                .background(Color(0xFF0E1A10).copy(alpha = .95f))
                .border(1.2.dp, Color(0xFF4A7A5C), forma42Chica)
                .padding(horizontal = 14.dp).rellenoContorno69(5f))
    }
}

@Composable
fun FilaActivo43(def: AssetDef, q: Quote?, alTocar: () -> Unit) {
    Placa43(Modifier.fillMaxWidth(), alTocar = alTocar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoActivo43(def.simbolo, 50)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1.1f)) {
                Text(def.simbolo, color = Crema42, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(def.nombre.uppercase(), color = Suave43, fontSize = 12.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis)
            }
            Spark43(q?.serie ?: emptyList(), (q?.variacion24h ?: 0.0) >= 0,
                Modifier.width(Fase64Core.anchoSparkFilaDp.dp))
            Spacer(Modifier.width(9.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(precio43(def, q), color = Crema42, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(q?.let { formatoVariacion(it.variacion24h) } ?: "SIN DATO",
                    color = if ((q?.variacion24h ?: 0.0) >= 0) Verde43 else Rojo43,
                    fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

@Composable
fun Dato43(etiqueta: String, valor: String, color: Color = Crema42,
           modifier: Modifier = Modifier, icono: ImageVector? = null,
           tamanoValorSp: Int = 20, tamanoEtiquetaSp: Int = 10) {
    Placa43(modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()) {
            if (icono != null) IconoDiseno49(icono, 34)
            Etiqueta43(etiqueta, Suave43, tamanoEtiquetaSp)
            Text(Idioma57.t(valor).uppercase(), color = color, fontSize = tamanoValorSp.sp, fontWeight = FontWeight.ExtraBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun Dato43(etiqueta: String, valor: String, modifier: Modifier,
           icono: androidx.compose.ui.graphics.vector.ImageVector? = null,
           tamanoValorSp: Int = 20, tamanoEtiquetaSp: Int = 10) {
    Dato43(etiqueta, valor, Crema42, modifier, icono, tamanoValorSp,
        tamanoEtiquetaSp)
}

/** Icono de diseno de la app (fase 49): moneda metalica
 *  oscura con aro cobre y brillo, mismo estilo que BTC/ETH/SOL,
 *  para filas, datos y apartados de toda la aplicacion. */
@Composable
fun IconoDiseno49(icono: ImageVector, tam: Int = 46) {
    // Fase 54: las campanas con el diseño industrial de la app.
    if (icono == androidx.compose.material.icons.Icons.Filled.Notifications ||
        icono == androidx.compose.material.icons.Icons.Filled.NotificationsActive) {
        CampanaIndustrial54(tam); return
    }
    Box(Modifier.tamanoContorno69(tam).shadow(8.dp, forma42Chica,
            spotColor = Ambar41.copy(alpha = .55f)).clip(forma42Chica)
        .background(Brush.radialGradient(listOf(
            Color(0xFF3A2A18), Color(0xFF16100A))))
        .border(1.6.dp, Brush.verticalGradient(
            listOf(Color(0xFFFFD9A0), Color(0xFF8A4A12))), forma42Chica),
        contentAlignment = Alignment.Center) {
        TexturaMetal44(.65f)
        MarcoMetal44(forma42Chica)
        Canvas(Modifier.matchParentSize()) {
            drawCircle(Color.White.copy(alpha = .28f),
                size.minDimension * .16f,
                Offset(size.width * .32f, size.height * .24f))
            drawCircle(Color.Black.copy(alpha = .35f),
                size.minDimension * .46f, center, style = Stroke(2f))
        }
        Icon(icono, null, tint = Color(0xFFFFB35C),
            modifier = Modifier.size((tam * .52f).dp))
    }
}

@Composable
fun Fila43(icono: ImageVector, titulo: String, detalle: String,
           valor: String = "", colorValor: Color = Ambar41,
           alTocar: (() -> Unit)? = null, extra: @Composable (() -> Unit)? = null) {
    Placa43(Modifier.fillMaxWidth(), alTocar = alTocar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoDiseno49(icono, 46)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(Idioma57.t(titulo).uppercase(), color = Crema42, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (detalle.isNotBlank()) Text(Idioma57.t(detalle).uppercase(), color = Suave43, fontSize = 12.sp,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (valor.isNotBlank()) Text(Idioma57.t(valor).uppercase(), color = colorValor, fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold)
            if (extra != null) extra()
            if (alTocar != null) Text("  ›", color = Ambar41, fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold)
        }
    }
}

/** Fila con el icono original del activo (fase 49), en vez
 *  del icono generico de barritas. */
@Composable
fun FilaActivo43(simbolo: String, titulo: String, detalle: String,
                 valor: String = "", colorValor: Color = Ambar41,
                 alTocar: (() -> Unit)? = null) {
    Placa43(Modifier.fillMaxWidth(), alTocar = alTocar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoActivo43(simbolo, 46)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(Idioma57.t(titulo).uppercase(), color = Crema42, fontSize = 17.sp,
                    fontWeight = FontWeight.Bold, maxLines = 2,
                    overflow = TextOverflow.Ellipsis)
                if (detalle.isNotBlank()) Text(detalle.uppercase(),
                    color = Suave43, fontSize = 12.sp, maxLines = 2,
                    overflow = TextOverflow.Ellipsis)
            }
            if (valor.isNotBlank()) Text(Idioma57.t(valor).uppercase(), color = colorValor,
                fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            if (alTocar != null) Text("  ›", color = Ambar41, fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun Interruptor43(activo: Boolean, alCambiar: (Boolean) -> Unit) {
    // Fase 68: ALTURA DE CONTORNOS solo en vertical; el
    // interruptor ya no se ensancha, solo mas alto o bajo.
    Switch(checked = activo, onCheckedChange = alCambiar,
        modifier = Modifier.scale(scaleX = 1f,
            scaleY = Fase68Core.escalaAltura68(
                LocalTema48.current.alturaContornos)),
        colors = SwitchDefaults.colors(
            checkedThumbColor = Fase47Core.fondo, checkedTrackColor = Ambar41,
            uncheckedThumbColor = Suave43, uncheckedTrackColor = Fase47Core.metalOscuro,
            uncheckedBorderColor = Fase47Core.bordeMetalico))
}

@Composable
fun Deslizador43(valor: Float, rango: ClosedFloatingPointRange<Float>,
                 alCambiar: (Float) -> Unit) {
    // Fase 56/68: sincronia de la ALTURA DE CONTORNOS. La
    // altura es real (layout) y los pasos son enteros: el
    // pulgar, el numero mostrado y la altura aplicada coinciden.
    val pasos = (rango.endInclusive - rango.start).toInt() - 1
    Slider(value = valor, onValueChange = alCambiar, valueRange = rango,
        steps = if (pasos in 9..200) pasos else 0,
        modifier = Modifier.fillMaxWidth().height(
            Fase68Core.altura68(48f,
                LocalTema48.current.alturaContornos).dp),
        colors = SliderDefaults.colors(thumbColor = Ambar41,
            activeTrackColor = Ambar41, inactiveTrackColor = Fase47Core.metalOscuro))
}

@Composable
fun Buscador43(texto: String, pista: String, alCambiar: (String) -> Unit) {
    Box(Modifier.fillMaxWidth().heightIn(min = Fase68Core.altura68(56f,
            LocalTema48.current.alturaContornos).dp)
        .shadow(Fase47Core.elevacionControl, forma42Chica,
            spotColor = Color.Black.copy(alpha = .85f)).clip(forma42Chica)
        .background(Fase47Core.fondoSecundario)
        .border(Fase48Core.bordeDp(LocalTema48.current.contorno), Fase47Core.bordeMetalico, forma42Chica)) {
        TexturaMetal44(.65f)
        MarcoMetal44(forma42Chica)
        TextField(value = texto, onValueChange = alCambiar, singleLine = true,
            placeholder = { Text(pista.uppercase(), color = Suave43) },
            leadingIcon = { Icon(Icons.Filled.Search, null, tint = Ambar41) },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedTextColor = Crema42, unfocusedTextColor = Crema42,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = Ambar41))
    }
}

/** Contenedor de cuerpo: scroll con separacion de placa de imagen. */
@Composable
fun Cuerpo43(contenido: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp), content = contenido)
}

@Composable
fun SinDato43(texto: String) {
    Placa43(Modifier.fillMaxWidth()) {
        Text(texto.uppercase(), color = Suave43, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

fun puntuacion43(state: UiState): Int =
    puntuacionGlobal(state.quotes.values.map { it.variacion24h }) ?: 50

fun descripcionRegla43(r: Regla): String = when (r.tipo) {
    TipoRegla.PRECIO -> "Precio " + (if (r.direccion == Direccion.ENCIMA) "supera" else "cae bajo") +
        " " + formatoPrecio(r.umbral, 0)
    TipoRegla.VAR_1H -> "Cambio 1 h " + (if (r.direccion == Direccion.ENCIMA) ">" else "<") +
        " " + formatoVariacion(r.umbral)
    TipoRegla.VAR_24H -> "Cambio 24 h " + (if (r.direccion == Direccion.ENCIMA) ">" else "<") +
        " " + formatoVariacion(r.umbral)
    TipoRegla.VOLUMEN -> "Volumen x" + "%.2f".format(r.umbral)
}

fun resumenSenal43(s: SenalIA39): String =
    "Sesgo " + (if (s.alcista) "alcista" else "bajista") + " calculado de precio, " +
    "variación 24 h y tendencia de la serie real. Fuerza " + s.fuerzaEtiqueta.lowercase() +
    "; invalidación en el stop loss. Hipótesis, no recomendación."

fun casos43(state: UiState): List<CasoEvaluado> =
    casosDesdeAlertas(state.alertas, state.seguimientos) { id -> def43(state, id).simbolo } +
    casosDesdeIA(state.iaHistorial, state.quotes, System.currentTimeMillis())
