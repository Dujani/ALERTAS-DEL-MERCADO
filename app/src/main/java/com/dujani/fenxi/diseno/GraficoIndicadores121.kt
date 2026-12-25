// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno

import com.dujani.fenxi.ajustes.Fuentes54
import com.dujani.fenxi.ajustes.LocalTema48
import com.dujani.fenxi.graficas.BotonesFlotantes130
import com.dujani.fenxi.graficas.Indicadores121
import com.dujani.fenxi.graficas.MapaCalor146
import com.dujani.fenxi.graficas.Sincronia129
import com.dujani.fenxi.graficas.VelaOHLCV
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.ln

/** Color que identifica a cada indicador, como en la imagen
 *  de Dujani: mapa de calor tres colores, Bollinger azul,
 *  VWAP morado, Ichimoku verde/rojo, Fibonacci naranja,
 *  volumen verde/rojo, RSI morado y MACD azul/naranja. */
fun colorIndicador121(nombre: String): Color = when (nombre) {
    "BOLLINGER" -> Color(0xFF3FA9F5)
    "VWAP" -> Color(0xFFB04DF0)
    "ICHIMOKU" -> Color(0xFF7ED957)
    "FIBONACCI" -> Color(0xFFF59A23)
    "RSI" -> Color(0xFFB04DF0)
    "MACD" -> Color(0xFF3FA9F5)
    else -> Color(0xFF2ED573)
}

/**
 * Fase 121: grafico de velas con indicadores en el mismo
 * formato, informacion, estilo y colores de la imagen de
 * Dujani. Nombres a la izquierda con su color, mapa de calor
 * real detras de las velas, Bollinger azul, VWAP morado,
 * nube Ichimoku translucida, Fibonacci dorado con
 * porcentajes y abajo, dentro del mismo contorno, volumen,
 * RSI morado y MACD. Solo se dibuja lo activado; lo que no
 * tiene dato real no se dibuja inventado.
 */
@Composable
fun GraficoIndicadores121(
    velas: List<VelaOHLCV>,
    libro: List<Indicadores121.NivelLibro>,
    activos: Set<String>,
    // Fase 136: noticias, ballenas, IA, algoritmos y
    // aprendizaje sincronizados con su vela.
    externas136: List<BotonesFlotantes130.SenalExterna130> =
        emptyList(),
    // Fase 146: foto anterior del mismo libro real para
    // el cambio de niveles y la absorcion probable.
    libroAnterior146: List<Indicadores121.NivelLibro> =
        emptyList()) {
    val subpaneles = listOf("VOLUMEN", "RSI", "MACD")
        .count { it in activos }
    val alto = when (subpaneles) {
        0 -> 230; 1 -> 285; 2 -> 335; else -> 385
    }
    // Fase 130: mini botones flotantes compra/venta sobre
    // la vela detectada; aparecen con la deteccion nueva y
    // desaparecen solos en unos segundos.
    // Fase 134: detecciones en TODAS las velas visibles,
    // tambien las pasadas, sincronizadas con la
    // temporalidad elegida (15M, 30M, 1H y todas, porque
    // se calculan de las velas de esa temporalidad). Ya no
    // se recorta a los ultimos 6 botones.
    val botones130 = remember(velas, libro, externas136) {
        BotonesFlotantes130.detectar(velas, libro, externas136)
            .filter { it.indiceVela >= velas.size - 36 }
    }
    // Fase 139: ciclo por reloj, no reiniciado por cada
    // deteccion, para que los tercios roten de verdad:
    // primero el tercio derecho, luego el de en medio y
    // luego el izquierdo, visibles 6 segundos y ocultos
    // 4 en cada vuelta de 10. La vela activa es la unica
    // intermitente sin regla de tercios y aparece en
    // cada ciclo con su compra o venta detectada de la
    // temporalidad elegida.
    var ahora139 by remember {
        mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(250L)
            ahora139 = System.currentTimeMillis()
        }
    }
    val edad130 = ahora139 % 10_000L
    // Fase 140: letras, numeros y porcentajes dentro de
    // la grafica con la fuente actual elegida; al cambiar
    // el tipo de fuente se redibuja con la nueva.
    val tema140 = LocalTema48.current
    val typeface140 = Fuentes54.typefaceCanvas140(
        tema140.fuente, tema140.estiloFuente)
    val ciclo134 = ahora139 / 10_000L
    Canvas(Modifier.fillMaxWidth().height(alto.dp)) {
        if (velas.isEmpty()) {
            drawCircle(Cobre41.copy(alpha = .5f), 4f, center)
            return@Canvas
        }
        val visibles = velas.takeLast(36)
        val desde = velas.size - visibles.size
        val bollinger = Indicadores121.bollinger(velas)
        // VWAP anclado al tramo visible: sigue al precio como en
        // la imagen, no queda abajo por acumular desde antes.
        val vwap = Indicadores121.vwap(visibles)
        val ichimoku = Indicadores121.ichimoku(velas)
        val rsi = Indicadores121.rsi(velas)
        val macd = Indicadores121.macd(velas)
        val fibonacci = Indicadores121.fibonacci(visibles)

        // Rejilla tenue y tornillos, como el marco de cobre.
        for (i in 1..4) drawLine(
            Color(0xFF8A5A2A).copy(alpha = .20f),
            Offset(0f, size.height * i / 5f),
            Offset(size.width, size.height * i / 5f), 1f)
        for (i in 1..6) drawLine(
            Color(0xFF8A5A2A).copy(alpha = .14f),
            Offset(size.width * i / 7f, 0f),
            Offset(size.width * i / 7f, size.height), 1f)
        listOf(Offset(9f, 9f), Offset(size.width - 9f, 9f),
            Offset(9f, size.height - 9f),
            Offset(size.width - 9f, size.height - 9f)).forEach { c ->
            drawCircle(Color(0xFF8A4A12), 6f, c)
            drawCircle(Color(0xFFFFB35C), 3.4f, c)
            drawLine(Color(0xFF3A1E06), Offset(c.x - 3f, c.y),
                Offset(c.x + 3f, c.y), 1.6f)
        }

        // Fase 122: la grafica llega de contorno izquierdo a
        // contorno derecho sin cortarse; los nombres a la
        // izquierda van encima con fondo tenue legible y los
        // porcentajes/niveles dentro del borde derecho.
        val x0 = 2f
        val x1 = size.width - 2f
        val anchoGrafico = x1 - x0
        val paso = anchoGrafico / visibles.size
        fun xDe(i: Int) = x0 + paso * i + paso / 2f

        // Zonas: velas arriba y subpaneles abajo, todo dentro
        // del mismo contorno industrial.
        // Fase 132: VOLUMEN y RSI con el mismo ancho/alto,
        // un 5 por ciento menos que el mayor de la fase
        // 131 (0.63 x 0.95), y MACD ajustado a ese mismo
        // ancho para que los tres sean uniformes,
        // completos dentro del contorno sin cortar
        // informacion; el espacio liberado lo ganan velas.
        val pesoUniforme132 = 0.63f * 0.95f
        val pesos = mutableListOf("VELAS" to 5.2f)
        if ("VOLUMEN" in activos) pesos += "VOLUMEN" to pesoUniforme132
        if ("RSI" in activos) pesos += "RSI" to pesoUniforme132
        if ("MACD" in activos) pesos += "MACD" to pesoUniforme132
        val pesoTotal = pesos.sumOf { it.second.toDouble() }
            .toFloat()
        val zonas = mutableMapOf<String, Pair<Float, Float>>()
        var yCursor = 0f
        pesos.forEach { (nombre, peso) ->
            val h = size.height * peso / pesoTotal
            zonas[nombre] = yCursor to (yCursor + h)
            yCursor += h
        }
        val (mainTop, mainBottom) = zonas.getValue("VELAS")
        val mainH = mainBottom - mainTop

        // Escala por las velas visibles con un pequeno margen:
        // Bollinger/Ichimoku/VWAP se recortan en el contorno y
        // no encogen las velas ni forman masas solidas fuera.
        var min = visibles.minOf { it.minimo }
        var max = visibles.maxOf { it.maximo }
        val margenPrecio = (max - min).takeIf { it > 0 }
            ?.times(.08) ?: 1.0
        min -= margenPrecio; max += margenPrecio
        val rango = if (max - min == 0.0) 1.0 else max - min
        fun yDe(v: Double): Float = mainBottom -
            ((v - min) / rango).toFloat() * (mainH * .86f) -
            mainH * .07f

        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            typeface = typeface140
            textSize = (size.width * .021f).coerceIn(17f, 27f)
        }
        fun etiqueta(nombre: String, y: Float,
                     valor: String = "") {
            // Fase 126: sin fondo negro tras el nombre; el
            // nombre va sobre el mismo fondo de la aplicacion
            // con sombra tenue para leerse, sin tapar ni
            // limitar la informacion de contorno a contorno.
            paint.setShadowLayer(6f, 0f, 0f,
                android.graphics.Color.argb(200, 0, 0, 0))
            // Marcador con el color del indicador a la izquierda.
            val yM = y - paint.textSize * .34f
            when (nombre) {
                "MAPA DE CALOR", "VOLUMEN" -> {
                    // Fase 146: verde compra, amarillo
                    // neutro y rojo venta, como el mapa.
                    listOf(Color(0xFF2ED573), Color(0xFFF5C542),
                        Color(0xFFE63B3B)).forEachIndexed { i, c ->
                        drawRect(c, Offset(8f + i * 9f, yM - 7f),
                            Size(9f, 14f))
                    }
                }
                "ICHIMOKU" -> {
                    drawRect(Color(0xFF7ED957),
                        Offset(8f, yM - 7f), Size(13f, 14f))
                    drawRect(Color(0xFFE63B3B),
                        Offset(21f, yM - 7f), Size(13f, 14f))
                }
                "MACD" -> {
                    drawRect(Color(0xFF3FA9F5),
                        Offset(8f, yM - 2f), Size(13f, 4f))
                    drawRect(Color(0xFFF59A23),
                        Offset(21f, yM - 2f), Size(13f, 4f))
                }
                else -> drawRect(colorIndicador121(nombre),
                    Offset(8f, yM - 2f), Size(26f, 4f))
            }
            // Fase 132: si el mapa de calor no esta
            // disponible (sin libro real), unicamente su
            // nombre va en rojo; disponible va normal.
            paint.color = if (nombre == "MAPA DE CALOR" &&
                libro.isEmpty())
                android.graphics.Color.rgb(230, 59, 59)
            else android.graphics.Color.rgb(225, 232, 238)
            // Fase 129: junto al nombre, su valor real de
            // ahora, para verlo moverse sincronizado con
            // la vela activa en cada refresco.
            drawContext.canvas.nativeCanvas.drawText(
                if (valor.isBlank()) nombre
                else "$nombre $valor", 42f, y, paint)
            paint.clearShadowLayer()
        }

        // 1. Mapa de calor preciso detras de las velas
        // (fase 146): el color depende de la liquidez
        // real de cada precio, no de estar arriba o
        // abajo. Verde donde domina la compra, rojo
        // donde domina la venta y amarillo neutro donde
        // estan equilibradas, con resplandor difuminado
        // sin tapar las velas, para que se distingan
        // claramente encima. Donde no hay liquidez del
        // libro no se pinta: el vacio no es neutro. Sin
        // libro real no hay mapa y el nombre va en rojo.
        if ("MAPA DE CALOR" in activos && libro.isNotEmpty()) {
            val filas = 36
            val altoFila = mainH / filas
            val analisis146 = MapaCalor146.analizar(
                libro, min, max, filas, libroAnterior146,
                visibles.lastOrNull()?.cierre)
            analisis146.filas.forEach { fila ->
                val base = when (fila.tipo) {
                    MapaCalor146.Tipo.COMPRA ->
                        Color(0xFF16C784)
                    MapaCalor146.Tipo.VENTA ->
                        Color(0xFFEA3943)
                    MapaCalor146.Tipo.NEUTRO ->
                        Color(0xFFF5C542)
                }
                val yCentro = mainTop +
                    altoFila * (fila.indice + .5f)
                val intensidad = fila.intensidad.toFloat()
                // Resplandor: halo radial ancho y tenue mas
                // degradado vertical de cinco filas con
                // pico segun la liquidez de ese precio.
                val altoDifuso = altoFila * 5.0f
                val alfaPico = .02f + .13f * intensidad
                drawRect(
                    Brush.radialGradient(
                        listOf(base.copy(
                            alpha = alfaPico * .55f),
                            Color.Transparent),
                        center = Offset(size.width * .5f,
                            yCentro),
                        radius = size.width * .55f),
                    Offset(0f, yCentro - altoDifuso / 2f),
                    Size(size.width, altoDifuso))
                drawRect(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        .30f to base.copy(
                            alpha = alfaPico * .35f),
                        .50f to base.copy(alpha = alfaPico),
                        .70f to base.copy(
                            alpha = alfaPico * .35f),
                        1f to Color.Transparent,
                        startY = yCentro - altoDifuso / 2f,
                        endY = yCentro + altoDifuso / 2f),
                    Offset(0f, yCentro - altoDifuso / 2f),
                    Size(size.width, altoDifuso))
                // Muro de liquidez: nucleo brillante en su
                // precio exacto, para distinguirlo del
                // resplandor comun.
                if (fila.muro) drawLine(
                    base.copy(alpha = .55f),
                    Offset(0f, yCentro),
                    Offset(size.width, yCentro), 3.2f)
                // Absorcion probable: nivel cercano que se
                // consumio entre fotos; rombo amarillo a la
                // derecha, declarado probable.
                if (fila.absorcionProbable) {
                    val cx = size.width - 18f
                    val rombo = Path().apply {
                        moveTo(cx, yCentro - 8f)
                        lineTo(cx + 8f, yCentro)
                        lineTo(cx, yCentro + 8f)
                        lineTo(cx - 8f, yCentro)
                        close()
                    }
                    drawPath(rombo, Color(0xFFF5C542)
                        .copy(alpha = .9f))
                }
            }
        }

        clipRect(0f, mainTop, size.width, mainBottom) {
        // 4. Nube Ichimoku translucida verde/roja.
        if ("ICHIMOKU" in activos) {
            for (i in 0 until visibles.size - 1) {
                val a = ichimoku[desde + i] ?: continue
                val b = ichimoku[desde + i + 1] ?: continue
                val colorNube = if (a.first >= a.second)
                    Color(0xFF7ED957) else Color(0xFFE63B3B)
                val nube = Path().apply {
                    moveTo(xDe(i), yDe(a.first))
                    lineTo(xDe(i + 1), yDe(b.first))
                    lineTo(xDe(i + 1), yDe(b.second))
                    lineTo(xDe(i), yDe(a.second))
                    close()
                }
                drawPath(nube, colorNube.copy(alpha = .13f))
            }
        }

        // 2. Bandas de Bollinger azul claro con relleno tenue.
        if ("BOLLINGER" in activos) {
            for (i in 0 until visibles.size - 1) {
                val a = bollinger[desde + i] ?: continue
                val b = bollinger[desde + i + 1] ?: continue
                val relleno = Path().apply {
                    moveTo(xDe(i), yDe(a.first))
                    lineTo(xDe(i + 1), yDe(b.first))
                    lineTo(xDe(i + 1), yDe(b.second))
                    lineTo(xDe(i), yDe(a.second))
                    close()
                }
                drawPath(relleno,
                    Color(0xFF3FA9F5).copy(alpha = .08f))
            }
            listOf(true, false).forEach { superior ->
                val linea = Path(); var iniciado = false
                visibles.indices.forEach { i ->
                    val banda = bollinger[desde + i]
                        ?: return@forEach
                    val y = yDe(if (superior) banda.first
                        else banda.second)
                    if (!iniciado) {
                        linea.moveTo(xDe(i), y); iniciado = true
                    } else linea.lineTo(xDe(i), y)
                }
                if (iniciado) drawPath(linea,
                    Color(0xFF3FA9F5), style = Stroke(2.4f))
            }
        }

        // 5. Fibonacci dorado discontinuo con porcentajes.
        if ("FIBONACCI" in activos) {
            val dash = PathEffect.dashPathEffect(
                floatArrayOf(9f, 8f), 0f)
            fibonacci.forEach { (pct, precio) ->
                val y = yDe(precio)
                drawLine(Color(0xFFF5C542).copy(alpha = .75f),
                    Offset(x0, y), Offset(x1, y), 1.6f,
                    pathEffect = dash)
                paint.color =
                    android.graphics.Color.rgb(245, 197, 66)
                val texto = if (pct % 1.0 == 0.0)
                    "${pct.toInt()}%" else "$pct%"
                drawContext.canvas.nativeCanvas.drawText(
                    texto, x1 - paint.measureText(texto) - 8f,
                    y + paint.textSize * .34f, paint)
            }
        }

        // 3. VWAP morado solo con volumen real.
        if ("VWAP" in activos) {
            val linea = Path(); var iniciado = false
            visibles.indices.forEach { i ->
                val v = vwap[i] ?: return@forEach
                if (!iniciado) {
                    linea.moveTo(xDe(i), yDe(v)); iniciado = true
                } else linea.lineTo(xDe(i), yDe(v))
            }
            if (iniciado) drawPath(linea, Color(0xFFB04DF0),
                style = Stroke(2.8f))
        }

        // Linea de media cobre que ya tenia el grafico.
        val media = Path()
        visibles.forEachIndexed { i, v ->
            val ventana = visibles.subList(maxOf(0, i - 6), i + 1)
            val y = yDe(ventana.map { it.cierre }.average())
            if (i == 0) media.moveTo(xDe(i), y)
            else media.lineTo(xDe(i), y)
        }
        drawPath(media, Color(0xFFD98A4A), style = Stroke(2.4f))

        // Velas solidas neon verdes/rojas encima de todo.
        visibles.forEachIndexed { i, v ->
            val c = if (v.alcista) Color(0xFF2ED573)
                else Color(0xFFE63B3B)
            val x = xDe(i); val ancho = paso * .62f
            drawLine(c, Offset(x, yDe(v.maximo)),
                Offset(x, yDe(v.minimo)), 2.2f)
            val yA = yDe(v.apertura); val yC = yDe(v.cierre)
            drawRect(c, Offset(x - ancho / 2f, minOf(yA, yC)),
                Size(ancho, maxOf(4f, abs(yC - yA))))
            // Contorno oscuro tenue: la vela se distingue
            // claramente sobre el mapa de calor difuminado.
            drawRect(Color.Black.copy(alpha = .35f),
                Offset(x - ancho / 2f, minOf(yA, yC)),
                Size(ancho, maxOf(4f, abs(yC - yA))),
                style = Stroke(1f))
        }

        }
        // Fase 130: mini botoncitos flotantes industriales
        // verdes compra / rojos venta encima de su vela,
        // dentro del contorno, sin tapar indicadores; se
        // apagan solos a los seis segundos de detectarse.
        if (edad130 < 6_000L && botones130.isNotEmpty()) {
            val alfa130 = if (edad130 < 4_500L) 1f
                else 1f - (edad130 - 4_500L) / 1_500f
            val paint130 = android.graphics.Paint().apply {
                isAntiAlias = true
                typeface = typeface140
                // Fase 138: letra 40% mas pequena para
                // ventanas aun mas pequenas y distinguir
                // a que vela pertenece cada una.
                textSize = (size.width * .018f * .60f)
                    .coerceIn(9f, 13.8f)
                color = android.graphics.Color.WHITE
            }
            // Fase 139: TODAS las velas, pasadas y
            // principal, dispersas uniformemente sin
            // amontonar ni encimar, verdes arriba y rojas
            // abajo, por tercios derecho, medio e
            // izquierdo intercalando; la vela activa de
            // la derecha intermitente sin tercios. Cada
            // mini ventana lleva una linea senalando la
            // vela a la que pertenece, con punto en su
            // mecha, y las lineas van detras de todas las
            // ventanas para no cruzar encima de ninguna.
            // Fase 151: con segunda linea de evidencia
            // la mini ventana crece en alto, sin amontonar
            // (organizar136 reparte con ese alto).
            val altoB = if (botones130.any {
                    it.segundaLinea151.isNotBlank() })
                paint130.textSize * 2f + 14f
                else paint130.textSize + 10.8f
            val colocaciones136 = BotonesFlotantes130
                .organizar136(
                    botones = botones130,
                    centroX = { indice ->
                        xDe((indice - desde).coerceIn(
                            0, visibles.lastIndex)) },
                    anclaY = { boton ->
                        val v = visibles[(boton.indiceVela -
                            desde).coerceIn(
                            0, visibles.lastIndex)]
                        if (boton.tipo.compra) yDe(v.maximo)
                        else yDe(v.minimo) },
                    anchoDe = { boton ->
                        // Fase 151: la segunda linea de
                        // evidencia manda en el ancho.
                        maxOf(paint130.measureText(
                            boton.tipo.etiqueta),
                            paint130.measureText(
                                boton.segundaLinea151)) +
                            15.6f },
                    alto = altoB, anchoGrafico = size.width,
                    arriba = mainTop, abajo = mainBottom,
                    indiceSiempre = velas.lastIndex)
            val totalTandas136 = ((colocaciones136
                .maxOfOrNull { it.tanda } ?: 0) + 1)
                .coerceAtLeast(1)
            val tanda136 = (ciclo134 % totalTandas136).toInt()
            val visibles136 = colocaciones136.filter {
                it.tanda == tanda136 || it.activa139 }
            // Primero todas las lineas, detras: ninguna
            // linea roja cruza encima de una ventana
            // verde ni una verde encima de una roja.
            visibles136.forEach { colocacion ->
                val boton = colocacion.boton
                val anchoB = colocacion.ancho
                val xB = colocacion.x
                val yB = colocacion.y
                val fondo = if (boton.tipo.compra)
                    Color(0xFF0E7A3E) else Color(0xFFB01E28)
                // Linea senalando su vela, del borde de la
                // mini ventana al punto de la mecha.
                val bordeX = colocacion.anclaX.coerceIn(
                    xB + 10f, xB + anchoB - 10f)
                val bordeY = if (colocacion.anclaY >=
                    yB + altoB) yB + altoB else yB
                drawLine(fondo.copy(alpha = .95f * alfa130),
                    Offset(bordeX, bordeY),
                    Offset(colocacion.anclaX,
                        colocacion.anclaY),
                    if (colocacion.activa139) 3.2f else 2.4f)
                drawCircle(Color(0xFFD98A4A)
                    .copy(alpha = alfa130), 4.5f,
                    Offset(colocacion.anclaX,
                        colocacion.anclaY))
            }
            visibles136.forEach { colocacion ->
                val boton = colocacion.boton
                val texto = boton.tipo.etiqueta
                val anchoB = colocacion.ancho
                val xB = colocacion.x
                val yB = colocacion.y
                val fondo = if (boton.tipo.compra)
                    Color(0xFF0E7A3E) else Color(0xFFB01E28)
                drawRoundRect(fondo.copy(alpha = .92f * alfa130),
                    Offset(xB, yB), Size(anchoB, altoB),
                    CornerRadius(6f, 6f))
                drawRoundRect(Color(0xFFD98A4A)
                    .copy(alpha = alfa130),
                    Offset(xB, yB), Size(anchoB, altoB),
                    CornerRadius(6f, 6f),
                    style = Stroke(
                        if (colocacion.activa139) 2.8f
                        else 1.6f))
                paint130.alpha = (255 * alfa130).toInt()
                if (boton.segundaLinea151.isBlank()) {
                    drawContext.canvas.nativeCanvas.drawText(
                        texto, xB + 7.8f,
                        yB + altoB / 2f +
                            paint130.textSize * .35f,
                        paint130)
                } else {
                    // Fase 151: etiqueta + segunda linea
                    // con fuente, dato real y antiguedad,
                    // misma fuente y tamano elegidos.
                    drawContext.canvas.nativeCanvas.drawText(
                        texto, xB + 7.8f,
                        yB + paint130.textSize + 4f,
                        paint130)
                    drawContext.canvas.nativeCanvas.drawText(
                        boton.segundaLinea151, xB + 7.8f,
                        yB + paint130.textSize * 2f + 8f,
                        paint130)
                }
            }
        }

        // Nombres a la izquierda de los indicadores de velas.
        val nombresVelas = listOf("MAPA DE CALOR", "BOLLINGER",
            "VWAP", "ICHIMOKU", "FIBONACCI")
            .filter { it in activos }
        val precioAhora129 = visibles.lastOrNull()?.cierre
        fun valor129(nombre: String): String = when (nombre) {
            // Fase 146: porcentaje ponderado por
            // cercania al precio, no el total lejano.
            "MAPA DE CALOR" -> MapaCalor146.analizar(
                libro, min, max, 36, libroAnterior146,
                precioAhora129).compraPctPonderado?.let {
                    "COMPRA %.0f%%".format(it) } ?: ""
            "BOLLINGER" -> bollinger.lastOrNull { it != null }
                ?.let { banda ->
                    if (precioAhora129 == null ||
                        banda.first <= banda.second) ""
                    else "%%B %.0f%%".format(
                        (precioAhora129 - banda.second) /
                            (banda.first - banda.second) * 100) }
                ?: ""
            "VWAP" -> Sincronia129.formatoValor(
                vwap.lastOrNull { it != null })
            "ICHIMOKU" -> ichimoku.lastOrNull { it != null }
                ?.let { nube ->
                    if (precioAhora129 == null) ""
                    else if (precioAhora129 >
                        maxOf(nube.first, nube.second))
                        "SOBRE LA NUBE"
                    else if (precioAhora129 <
                        minOf(nube.first, nube.second))
                        "BAJO LA NUBE" else "EN LA NUBE" }
                ?: ""
            "FIBONACCI" -> if (precioAhora129 == null) ""
                else fibonacci.minByOrNull {
                    abs(it.second - precioAhora129) }
                    ?.let { "CERCA %.1f%%".format(it.first) }
                    ?: ""
            else -> ""
        }
        nombresVelas.forEachIndexed { i, nombre ->
            etiqueta(nombre,
                mainTop + paint.textSize * 1.35f * (i + 1),
                valor129(nombre))
        }

        // Separadores de subpaneles dentro del contorno.
        zonas.values.drop(1).forEach { (top, _) ->
            drawLine(Color(0xFF1F6F5B).copy(alpha = .8f),
                Offset(0f, top), Offset(size.width, top), 1.6f)
        }

        // 6. Volumen real abajo, barras verdes/rojas.
        zonas["VOLUMEN"]?.let { (top, bottom) ->
            etiqueta("VOLUMEN", top + paint.textSize * 1.2f,
                Sincronia129.formatoValor(
                    visibles.lastOrNull()?.volumen))
            val volumenes = visibles.map { it.volumen ?: 0.0 }
            val maxVol = volumenes.maxOrNull() ?: 0.0
            if (maxVol > 0) visibles.forEachIndexed { i, v ->
                val h = ((volumenes[i] / maxVol).toFloat() *
                    (bottom - top) * .82f)
                val c = if (v.alcista) Color(0xFF2ED573)
                    else Color(0xFFE63B3B)
                drawRect(c.copy(alpha = .9f),
                    Offset(xDe(i) - paso * .31f, bottom - h),
                    Size(paso * .62f, h))
            }
        }

        // 7. RSI morado entre 30 y 70 con fondo tenue.
        zonas["RSI"]?.let { (top, bottom) ->
            etiqueta("RSI", top + paint.textSize * 1.2f,
                Sincronia129.formatoValor(
                    rsi.lastOrNull { it != null }))
            drawRect(Color(0xFFB04DF0).copy(alpha = .07f),
                Offset(0f, top), Size(size.width, bottom - top))
            fun yRsi(v: Double) = bottom -
                (v / 100f).toFloat() * (bottom - top)
            val dash = PathEffect.dashPathEffect(
                floatArrayOf(8f, 8f), 0f)
            listOf(70.0, 50.0, 30.0).forEach { nivel ->
                drawLine(Color.White.copy(alpha = .35f),
                    Offset(x0, yRsi(nivel)),
                    Offset(x1, yRsi(nivel)), 1.2f,
                    pathEffect = dash)
                paint.color =
                    android.graphics.Color.rgb(225, 232, 238)
                val txtNivel = nivel.toInt().toString()
                drawContext.canvas.nativeCanvas.drawText(
                    txtNivel,
                    x1 - paint.measureText(txtNivel) - 8f,
                    yRsi(nivel) + paint.textSize * .34f, paint)
            }
            val linea = Path(); var iniciado = false
            visibles.indices.forEach { i ->
                val v = rsi[desde + i] ?: return@forEach
                if (!iniciado) {
                    linea.moveTo(xDe(i), yRsi(v)); iniciado = true
                } else linea.lineTo(xDe(i), yRsi(v))
            }
            if (iniciado) drawPath(linea, Color(0xFFB04DF0),
                style = Stroke(2.6f))
        }

        // 8. MACD: histograma verde/rojo, linea azul y senal
        // naranja, alineado con las velas.
        zonas["MACD"]?.let { (top, bottom) ->
            etiqueta("MACD", top + paint.textSize * 1.2f,
                Sincronia129.formatoValor(
                    macd.histograma.lastOrNull { it != null }))
            val valores = visibles.indices.flatMap { i ->
                listOfNotNull(macd.macd[desde + i],
                    macd.senal[desde + i],
                    macd.histograma[desde + i])
            }
            val maxAbs = valores.maxOfOrNull { abs(it) } ?: 0.0
            if (maxAbs > 0) {
                val cero = (top + bottom) / 2f
                fun yMacd(v: Double) = cero -
                    (v / maxAbs).toFloat() * (bottom - top) * .42f
                drawLine(Color.White.copy(alpha = .25f),
                    Offset(x0, cero), Offset(x1, cero), 1.2f)
                visibles.indices.forEach { i ->
                    val h = macd.histograma[desde + i]
                        ?: return@forEach
                    val c = if (h >= 0) Color(0xFF2ED573)
                        else Color(0xFFE63B3B)
                    drawRect(c.copy(alpha = .9f),
                        Offset(xDe(i) - paso * .31f,
                            minOf(cero, yMacd(h))),
                        Size(paso * .62f,
                            maxOf(2f, abs(yMacd(h) - cero))))
                }
                listOf(macd.macd to Color(0xFF3FA9F5),
                    macd.senal to Color(0xFFF59A23))
                    .forEach { (serie, colorLinea) ->
                        val linea = Path(); var iniciado = false
                        visibles.indices.forEach { i ->
                            val v = serie[desde + i]
                                ?: return@forEach
                            if (!iniciado) {
                                linea.moveTo(xDe(i), yMacd(v))
                                iniciado = true
                            } else linea.lineTo(xDe(i), yMacd(v))
                        }
                        if (iniciado) drawPath(linea, colorLinea,
                            style = Stroke(2.4f))
                    }
            }
        }
    }
}
