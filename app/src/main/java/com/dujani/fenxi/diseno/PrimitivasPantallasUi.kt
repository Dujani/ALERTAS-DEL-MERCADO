// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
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
val Verde43 = IndustrialRetrofuturistaCore.verdeEstado
val Rojo43 = IndustrialRetrofuturistaCore.rojoCritico
val Suave43 = IndustrialRetrofuturistaCore.textoSecundario

@Composable
fun Placa43(modifier: Modifier = Modifier, acento: Color = Cobre41,
            alTocar: (() -> Unit)? = null, contenido: @Composable () -> Unit) {
    // Fase 48 TEMAS: contorno 0-100 aplicado de verdad al borde.
    val borde48 = TemaAjustesCore.bordeDp(LocalTema48.current.contorno)
    var m = modifier.shadow(IndustrialRetrofuturistaCore.elevacionPanel, forma42, spotColor = Color.Black.copy(alpha = .85f))
        .clip(forma42)
        .background(Brush.verticalGradient(listOf(IndustrialRetrofuturistaCore.metalOscuro, IndustrialRetrofuturistaCore.superficieElevada, IndustrialRetrofuturistaCore.fondoSecundario)))
        .border(borde48, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42) // Fase 59: tarjetas fondo gris, contorno naranja
    if (alTocar != null) m = m.clickable { alTocar() }
    // Fase 114: altura de contorno misma base para todas
    // las placas y adaptativa: crece con el texto o la
    // informacion, nunca corta ni deja huecos distintos.
    Box(m.heightIn(min = AlturaContornosCore.altura68(56f,
        LocalTema48.current.alturaContornos).dp)) {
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
    // Todos iguales: horizontal, informacion completa (la
    // letra se achica antes que partirse en vertical).
    Text(Idioma57.t(texto).uppercase(), color = color, fontSize = tam.sp, fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp, maxLines = 1, softWrap = false,
        autoSize = androidx.compose.foundation.text.TextAutoSize
            .StepBased(minFontSize = 7.sp, maxFontSize = tam.sp),
        overflow = TextOverflow.Ellipsis)
}

@Composable
fun Chip43(texto: String, elegido: Boolean = false, color: Color = Ambar41,
           modifier: Modifier = Modifier, tamanoSp: Int = 13,
           altoDp147: Float = 40f,
           familiaFuente: FontFamily? = null,
           colorTexto: Color? = null,
           alTocar: (() -> Unit)? = null) {
    var m = modifier.clip(forma42Chica)
        .background(if (elegido) Brush.verticalGradient(listOf(IndustrialRetrofuturistaCore.metalOscuro, IndustrialRetrofuturistaCore.fondoSecundario))
                    else Brush.verticalGradient(listOf(IndustrialRetrofuturistaCore.superficieElevada, IndustrialRetrofuturistaCore.fondoSecundario)))
        .border(TemaAjustesCore.bordeDp(LocalTema48.current.contorno), TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica) // Fase 61: solo contorno naranja
    if (alTocar != null) m = m.clickable { alTocar() }
    // Fase 89: todos los botones iguales, mismo alto minimo;
    // COMPRA/LARGO y VENTA/CORTO conservan tamano y color.
    Box(m.altoMinContorno69(altoDp147), contentAlignment = Alignment.Center) {
        // Fase 45: chip metalico con textura de su imagen y marco.
        TexturaMetal44()
        FondoShaderOmega(forma42Chica, color)
        MarcoMetal44(forma42Chica)
        Text(Idioma57.t(texto).uppercase(), color = colorTexto ?: if (elegido) Ambar41 else color,
            fontSize = tamanoSp.sp, fontWeight = FontWeight.Bold, maxLines = 1,
            softWrap = false,
            autoSize = androidx.compose.foundation.text.TextAutoSize
                .StepBased(minFontSize = 7.sp,
                    maxFontSize = tamanoSp.sp),
            fontFamily = familiaFuente,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            // Fase 99: sin fillMaxWidth el chip se ajusta a su
            // texto en una Row y no estrangula el texto vecino
            // con weight(1f) a letras verticales (Reglas de
            // Alerta y demas menus). Quien lo quiere ancho
            // completo pasa Modifier.fillMaxWidth()/weight.
            modifier = Modifier.padding(
                horizontal = if (tamanoSp <= 11) 5.dp else 12.dp)
                .rellenoContorno69(7f))
    }
}

@Composable
fun Proximamente43(texto: String = "PRÓXIMAMENTE") {
    Box(Modifier.fillMaxWidth().clip(forma42Chica)
        .background(Brush.horizontalGradient(listOf(Color(0xFF3A0D08), Color(0xFF5E1408), Color(0xFF3A0D08))))
        .border(TemaAjustesCore.bordeDp(LocalTema48.current.contorno), Rojo43, forma42Chica),
        contentAlignment = Alignment.Center) {
        TexturaMetal44(.45f)
        MarcoMetal44(forma42Chica)
        Text(Idioma57.t(texto).uppercase(), color = Color(0xFFFF6B57), fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp,
            maxLines = 1, softWrap = false,
            autoSize = androidx.compose.foundation.text.TextAutoSize
                .StepBased(minFontSize = 9.sp, maxFontSize = 22.sp),
            modifier = Modifier.rellenoContorno69(9f))
    }
}

@Composable
// Fase 58: letra de botones igual en toda la app.
fun Boton43(texto: String, tamanoSp: Int = 16, alTocar: () -> Unit) =
    BotonAmbar42(texto, tamanoSp = tamanoSp) { alTocar() }

const val GROSOR_BARRA103 = 10

@Composable
fun Barra43(fraccion: Float, color: Color = Ambar41, alto: Int = 9,
            modifier: Modifier = Modifier) {
    // Fase 103: grosor de barras unificado en toda la
    // aplicacion (EMA, SMA y demas) como Probabilidad
    // Final; funciones, colores y porcentaje intactos,
    // solo cambia el grosor pedido por cada pantalla.
    @Suppress("UNUSED_PARAMETER") val pedido = alto
    val altoBarra = AlturaContornosCore.altura68(
        GROSOR_BARRA103.toFloat(),
        LocalTema48.current.alturaContornos).dp
    Box(modifier.fillMaxWidth().height(altoBarra).clip(CircleShape)
        .background(IndustrialRetrofuturistaCore.fondo)
        .border(TemaAjustesCore.bordeDp(LocalTema48.current.contorno), TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno),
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
    // Fase 103: tamano unificado de icono de mercado en toda
    // la aplicacion (MXN, Noticias y demas apartados): un
    // solo tamano 48, el pedido por cada pantalla ya no
    // cambia el icono de un mercado a otro.
    @Suppress("UNUSED_PARAMETER") val pedido = tam
    IconoOficial50(simbolo, TAMANO_ICONO_MERCADO103)
}

const val TAMANO_ICONO_MERCADO103 = 48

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

fun horaSegundos129(ms: Long): String {
    val f = SimpleDateFormat("HH:mm:ss", Locale("es", "MX"))
    f.timeZone = TimeZone.getTimeZone("America/Mexico_City")
    return f.format(Date(ms))
}

fun def43(state: UiState, id: String): AssetDef =
    // Fase 100: buscar tambien en todo el mercado; antes un
    // activo no seguido caia a ACTIVOS[0] (BTC) y Oportunidad
    // mostraba BTC/USDT e icono BTC con precio de otro mercado.
    universoSeguido(state.ajustes.activosActivos, state.ajustes.seguidosExtraDefs()).firstOrNull { it.id == id }
        ?: SelectorMercadoCore.universo71().map { it.second }
            .firstOrNull { it.id == id }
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

/**
 * Fase 143: temporalidad de la grafica persistente.
 * Causa de la captura/reporte de Dujani: Grafico43
 * guardaba el tiempo solo en remember, asi que al salir
 * de la grafica y volver a entrar regresaba a 15M
 * aunque hubiera elegido 5M o 4H. Ahora la eleccion
 * vive en un estado unico de la aplicacion (todas las
 * graficas muestran la misma) y se guarda en el
 * telefono, asi persiste al salir y volver a la
 * grafica, al cambiar de pantalla y al cerrar y abrir
 * la aplicacion, hasta que elija otra.
 */
object TemporalidadPersistente143 {
    private const val PREFS143 = "fenxi143"
    private const val CLAVE143 = "temporalidad_grafica"
    var actual by mutableStateOf("15M")
        private set
    private var cargada143 = false

    fun valida143(t: String): String =
        t.uppercase().takeIf {
            it in GraficosVelasCore.tiempos } ?: "15M"

    fun cargar(ctx: android.content.Context,
               inicial: String = "15M") {
        if (cargada143) return
        cargada143 = true
        val guardada = ctx.getSharedPreferences(
            PREFS143, android.content.Context.MODE_PRIVATE)
            .getString(CLAVE143, null)
        actual = valida143(guardada ?: inicial)
    }

    fun elegir(ctx: android.content.Context, t: String) {
        actual = valida143(t)
        cargada143 = true
        ctx.getSharedPreferences(PREFS143,
            android.content.Context.MODE_PRIVATE)
            .edit().putString(CLAVE143, actual).apply()
    }
}

@Composable
fun Grafico43(serie: List<Double>, modifier: Modifier = Modifier,
              color: Color = Ambar41, velas: Boolean = false,
              tiempoInicial: String = "15M",
              conTiempos: Boolean = true,
              def: AssetDef? = null, precioActual: Double? = null,
              // Fase 136: estado real para sincronizar
              // noticias, ballenas, IA, algoritmos y
              // aprendizaje con cada vela.
              estado: UiState? = null) {
    val contexto143 = LocalContext.current
    LaunchedEffect(Unit) {
        TemporalidadPersistente143.cargar(contexto143,
            tiempoInicial) }
    // Fase 143: temporalidad persistente, no se quita
    // al salir de la grafica ni al volver a entrar.
    val tiempo = TemporalidadPersistente143.actual
    var ahora by remember { mutableLongStateOf(System.currentTimeMillis()) }
    // Fase 77: velas OHLC reales de la temporalidad elegida.
    // Al cambiarla se descarga y reconstruye TODA la grafica;
    // la vela activa se mueve con el precio real cada 3 s y
    // al terminar el intervalo se cierra y nace la siguiente.
    // Fase 129: las velas son de ESTA temporalidad; al
    // cambiarla se descargan las suyas, antes quedaban las
    // de la anterior y los indicadores no se movian.
    var velasReales by remember(def?.id, tiempo) {
        mutableStateOf<List<Vela>>(emptyList()) }
    var cargandoTF by remember { mutableStateOf(false) }
    // Fase 121: indicadores de la imagen, todos activados por
    // defecto y cada uno encendible/apagable sin perder su
    // calculo interno. Libro real para el mapa de calor.
    var indicadores121 by remember {
        mutableStateOf(Indicadores121.nombres.toSet()) }
    var libro121 by remember(def?.id) {
        mutableStateOf<List<Indicadores121.NivelLibro>>(
            emptyList()) }
    // Fase 146: foto anterior del mismo libro para el
    // cambio de niveles y la absorcion probable del
    // mapa de calor preciso.
    var libroAnterior146 by remember(def?.id) {
        mutableStateOf<List<Indicadores121.NivelLibro>>(
            emptyList()) }
    // Fase 148: fuentes externas ETF/derivados gratuitas
    // verificadas (Farside, Deribit, OKX, Hyperliquid) en
    // segundo plano, cache 5 min; sin dato no se inventa.
    var externas148 by remember(def?.id) {
        mutableStateOf<List<BotonesFlotantes130
            .SenalExterna130>>(emptyList()) }
    // Fase 151: informe con evidencia completa, descarga
    // solo donde las mini ventanas se dibujan (grafica con
    // velas visibles), compartida por simbolo y en
    // paralelo dentro de FuentesExternas148; sin velas no
    // se descarga nada, cuidando datos y bateria.
    var informe151 by remember(def?.id) {
        mutableStateOf<FuentesExternas148.Informe151?>(null) }
    var evidenciaAbierta151 by remember(def?.id) {
        mutableStateOf(false) }
    val hayVelas151 = serie.size >= 2 ||
        velasReales.isNotEmpty()
    LaunchedEffect(def?.id, hayVelas151) {
        if (def != null && hayVelas151) while (true) {
            val claveSoSo151 = BovedaProveedores
                .leer(contexto143, "sosovalue")
            val informe = withContext(Dispatchers.IO) {
                FuentesExternas148.informe151(
                    def.simbolo, 0, claveSoSo151) }
            informe151 = informe
            externas148 = informe.senales
            delay(5 * 60_000L)
        }
    }
    LaunchedEffect(def?.id) {
        if (def != null) while (true) {
            val nuevo = Red.mapaCalor121(def)
            if (nuevo.isNotEmpty() && nuevo != libro121) {
                libroAnterior146 = libro121
                libro121 = nuevo
            }
            // Fase 129: libro real cada 5 s, sincronizado
            // con las velas (antes 20 s, parecia quieto).
            delay(Sincronia129.refrescoLibroMs)
        }
    }
    LaunchedEffect(def?.id, tiempo) {
        if (def != null) {
            // Fase 119: si la fuente no responde a la
            // primera, reintentar cada 15 s hasta que la
            // grafica del detalle tenga velas reales, en
            // todos los activos; no quedarse vacia.
            // Fase 129: y seguir descargando las velas
            // reales de esta temporalidad cada 15 s,
            // fusionadas con la vela activa en vivo, para
            // que OHLC, volumen y TODOS los indicadores
            // (mapa de calor, Bollinger, VWAP, Ichimoku,
            // Fibonacci, volumen, RSI y MACD) se muevan
            // sincronizados con las velas, no solo la
            // ultima vela con el precio.
            while (true) {
                if (velasReales.isEmpty()) cargandoTF = true
                val nuevas = Red.velasTemporalidad(def, tiempo)
                if (nuevas.isNotEmpty())
                    velasReales = Sincronia129.fusionarVelas(
                        velasReales, nuevas)
                cargandoTF = false
                delay(Sincronia129.refrescoVelasMs)
            }
        }
    }
    LaunchedEffect(def?.id, tiempo) {
        while (true) {
            ahora = System.currentTimeMillis()
            if (def != null) {
                val q = Red.precioRapido(def)
                if (q != null && q.precio > 0) {
                    velasReales = GraficosVelas.actualizarEnCurso(
                        velasReales, q.precio,
                        System.currentTimeMillis(), tiempo)
                }
            }
            delay(Sincronia129.refrescoPrecioMs)
        }
    }
    LaunchedEffect(precioActual, tiempo) {
        val precio = precioActual ?: return@LaunchedEffect
        if (precio > 0 && velasReales.isNotEmpty()) {
            velasReales = GraficosVelas.actualizarEnCurso(
                velasReales, precio, System.currentTimeMillis(), tiempo)
        }
    }
    // Fase 83: sin contorno interior rectangular (el mas
    // cercano al centro); queda solo el contorno exterior de
    // la placa que contiene la grafica, en todos los apartados.
    // Fase 126: sin fondo negro en la grafica; el mismo
    // fondo que ya tiene la aplicacion en sus placas
    // (metal, textura, shader y marco), porque el fondo
    // negro limitaba la informacion y no se veia completa
    // de ancho izquierdo a derecho ni de altura arriba a
    // abajo. Relleno minimo para que llegue de contorno
    // a contorno.
    Box(modifier.fillMaxWidth().clip(forma42)
        .background(Brush.verticalGradient(listOf(
            IndustrialRetrofuturistaCore.metalOscuro,
            IndustrialRetrofuturistaCore.superficieElevada,
            IndustrialRetrofuturistaCore.fondoSecundario)))) {
        TexturaMetal44()
        FondoShaderOmega(forma42, Cobre41)
        // Fase 131: fuera el primer contorno, el del
        // centro (MarcoMetal44 dibujaba un segundo marco
        // insetado dentro de la placa); queda solo el
        // contorno exterior, el mas acercado a los
        // botones, y todo el contenido se ajusta a ese
        // contorno con relleno minimo.
        Column(Modifier.padding(horizontal = 1.dp)
            .rellenoContorno69(2f)) {
            if (conTiempos) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    GraficosVelasCore.tiempos.forEach { t ->
                        Chip43(t, elegido = t == tiempo, tamanoSp = 11,
                            modifier = Modifier.width(52.dp)) {
                            TemporalidadPersistente143
                                .elegir(contexto143, t) }
                    }
                }
                // Fase 138: ocultas las palabras de
                // temporalidad, numero de velas y
                // sincronizado/indicadores/algoritmos/
                // noticias con la vela activa; no son
                // necesarias para mostrar. La sincronizacion
                // sigue corriendo por dentro igual.
                Spacer(Modifier.height(7.dp))
            }
            // Fase 89: grafica visible en Detalle, mas alta y
            // con aviso horizontal si aun no llegan velas.
            if (serie.size < 2 && velasReales.isEmpty() && !cargandoTF)
                Text("SIN VELAS REALES TODAVIA · LA GRAFICA SE " +
                    "DIBUJA AL LLEGAR DATOS", color = Suave43,
                    fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, softWrap = false)
            // Fase 121: encender/apagar cada indicador; en el
            // grafico solo se ve lo activado y por dentro
            // todos siguen votando con dato real.
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.horizontalScroll(
                    rememberScrollState())) {
                Indicadores121.nombres.forEach { nombre ->
                    Chip43(nombre,
                        elegido = nombre in indicadores121,
                        color = colorIndicador121(nombre),
                        // Fase 132: MAPA DE CALOR en rojo
                        // unicamente si no esta disponible
                        // (sin libro real en este mercado).
                        colorTexto = if (nombre ==
                            "MAPA DE CALOR" && libro121.isEmpty())
                            Rojo43 else null,
                        tamanoSp = 10) {
                        indicadores121 = if (nombre in indicadores121)
                            indicadores121 - nombre
                        else indicadores121 + nombre
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            // Timeframe Controller: cambiar temporalidad
            // reconstruye TODA la grafica OHLC e indicadores
            // desde la serie real, no solo la ultima vela.
            val velasTF = if (velasReales.isNotEmpty())
                velasReales.map { VelaOHLCV(it.tiempoEn, it.apertura,
                    it.maximo, it.minimo, it.cierre,
                    // Fase 121: volumen real por vela, antes
                    // se descartaba al mapear a VelaOHLCV.
                    if (it.volumen > 0) it.volumen else null) }
            else when (val estadoTF = TimeframeController.cambiar(
                "grafico43", tiempo, cierres = serie,
                baseMs = 86_400_000L, ahoraMs = ahora)) {
                is ChartDataState.Datos -> estadoTF.velas
                is ChartDataState.Insuficiente -> estadoTF.velas
                else -> emptyList()
            }
            // Fase 136: sincronizado con todo. Noticias y
            // ballenas reales en la vela de su hora, IA
            // reciente en la activa, y algoritmos (31+50)
            // y aprendizaje calculados en segundo plano
            // con la vela activa, noticias e IA, sin
            // congelar la pantalla ni inventar direccion.
            val externasEstado136 = remember(estado, def,
                velasTF) {
                SincroniaVelas136.externasDesdeEstado(
                    estado, def, velasTF) }
            val clave136 = "velas136|" + (def?.id ?: "") +
                "|" + tiempo + "|" + velasTF.size + "|" +
                (velasTF.lastOrNull()?.tiempoEn ?: 0L) + "|" +
                (velasTF.lastOrNull()?.cierre?.times(1000)
                    ?.toLong() ?: 0L) + "|" +
                (estado?.ultimaActualizacion ?: 0L) + "|" +
                (estado?.expedientes?.maxOfOrNull {
                    it.ultimaPublicacionEn } ?: 0L) + "|" +
                (estado?.iaAnalisis?.generadoEn ?: 0L) + "|" +
                (estado?.miedoCodicia?.valor ?: -1)
            val externasAlg136 = calculoSegundoPlano92(
                clave136,
                emptyList<BotonesFlotantes130
                    .SenalExterna130>()) {
                if (estado == null || def == null ||
                    velasTF.isEmpty())
                    emptyList()
                else {
                    val serie136 = velasTF.map { it.cierre }
                    val velas136 = if (velasReales.isNotEmpty())
                        velasReales
                    else velasTF.map { it.aVela() }
                    val noticias136 = estado.expedientes
                        .filter { e -> def.id in e.activos ||
                            e.titulo.contains(def.simbolo, true) ||
                            e.titulo.contains(def.nombre, true) }
                    fun impacto136(soloVerificadas: Boolean):
                        Double? {
                        val lista = if (soloVerificadas)
                            noticias136.filter {
                                it.estado.name == "CONFIRMADA" ||
                                it.estado.name == "PARCIAL" ||
                                it.estado.name == "DESMENTIDA" }
                        else noticias136
                        if (lista.isEmpty()) return null
                        var suma = 0.0; var peso = 0.0
                        lista.forEach { e ->
                            val tono = when (e.tono) {
                                "Positivo" -> 1.0
                                "Negativo" -> -1.0
                                else -> 0.0 }
                            val w = when (e.estado.name) {
                                "CONFIRMADA" -> 2.0
                                "PARCIAL" -> 1.0
                                "DESMENTIDA" -> -1.0
                                else -> 0.5 }
                            suma += tono * w
                            peso += kotlin.math.abs(w)
                        }
                        return if (peso == 0.0) null
                        else suma / peso * 100
                    }
                    val algoritmos136 = Algoritmos31.calcular(
                        serie136, velas136,
                        estado.miedoCodicia?.valor,
                        estado.quotes.values
                            .filter { it.assetId != def.id }
                            .map { it.serie }
                            .filter { it.size >= 30 },
                        impacto136(false), impacto136(true))
                    val aprendizaje136 = listOf(
                        AprendizajeAvanzado91
                            .transformerProfundo(serie136),
                        AprendizajeAvanzado91
                            .refuerzoProfundo(serie136),
                        AprendizajeAvanzado91
                            .autosupervisado(serie136),
                        AprendizajeAvanzado91.federadoLocal(
                            algoritmos136.mapNotNull {
                                it.puntuacion }))
                    val ia136 = estado.iaAnalisis?.takeIf {
                        it.assetId == def.id &&
                            System.currentTimeMillis() -
                                it.generadoEn < 2L * 3600_000 }
                    val complemento136 = Complemento128
                        .calcular(
                            indicadores = Indicadores121
                                .voto(velasTF).componentes,
                            algoritmos = algoritmos136,
                            noticiasImpacto = impacto136(false),
                            noticiasDetalle =
                                noticias136.size.toString() +
                                    " NOTICIA(S) DEL ACTIVO",
                            iaPuntuacion = ia136?.puntuacion
                                ?.toDouble(),
                            iaDetalle = ia136?.let {
                                it.proveedor + " " + it.modelo }
                                ?: "",
                            aprendizaje = aprendizaje136,
                            miedoCodicia =
                                estado.miedoCodicia?.valor)
                    fun grupo136(nombre: String): Double? =
                        complemento136.grupos
                            .firstOrNull { it.nombre == nombre }
                            ?.puntuacion
                    val alg136 = listOfNotNull(
                        grupo136("31 ALGORITMOS DE MERCADO"),
                        grupo136(
                            "ALGORITMOS INTERNOS Y DE NOTICIAS"))
                        .takeIf { it.isNotEmpty() }
                        ?.average()
                    val apr136 = grupo136("APRENDIZAJE")
                    val senales136 = mutableListOf<
                        BotonesFlotantes130.SenalExterna130>()
                    when {
                        alg136 != null && alg136 >= 18 ->
                            senales136 += BotonesFlotantes130
                                .SenalExterna130(
                                BotonesFlotantes130.Tipo
                                    .ALGORITMOS_COMPRA,
                                velasTF.lastIndex,
                                "31+50 algoritmos sincronizados")
                        alg136 != null && alg136 <= -18 ->
                            senales136 += BotonesFlotantes130
                                .SenalExterna130(
                                BotonesFlotantes130.Tipo
                                    .ALGORITMOS_VENTA,
                                velasTF.lastIndex,
                                "31+50 algoritmos sincronizados")
                    }
                    when {
                        apr136 != null && apr136 >= 18 ->
                            senales136 += BotonesFlotantes130
                                .SenalExterna130(
                                BotonesFlotantes130.Tipo
                                    .APRENDIZAJE_COMPRA,
                                velasTF.lastIndex,
                                "aprendizaje sincronizado")
                        apr136 != null && apr136 <= -18 ->
                            senales136 += BotonesFlotantes130
                                .SenalExterna130(
                                BotonesFlotantes130.Tipo
                                    .APRENDIZAJE_VENTA,
                                velasTF.lastIndex,
                                "aprendizaje sincronizado")
                    }
                    senales136
                }
            }
            GraficoIndicadores121(velasTF, libro121,
                indicadores121,
                externasEstado136 + externasAlg136 +
                    externas148.map {
                        it.copy(indiceVela =
                            velasTF.lastIndex) },
                libroAnterior146)
            // Fase 151: evidencia completa tocable bajo la
            // grafica (fuentes combinadas, hora, edad,
            // umbral, ausentes con motivo y diagnostico de
            // peticiones/tiempos) y FONDOS/ETF
            // PRÓXIMAMENTE en rojo si no hay flujo real
            // completo, sin amontonar la grafica.
            informe151?.let { informe ->
                Spacer(Modifier.height(5.dp))
                Text(
                    (if (evidenciaAbierta151) "▾ " else "▸ ") +
                    "EVIDENCIA FONDOS/ETF Y DERIVADOS · " +
                    informe.peticiones + " PETICIONES · " +
                    informe.msTotal + " MS",
                    color = Ambar41, fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.fillMaxWidth()
                        .clickable {
                            evidenciaAbierta151 =
                                !evidenciaAbierta151 })
                informe.fondosProximamente?.let { motivo ->
                    Text("FONDOS/ETF PRÓXIMAMENTE · " +
                        motivo.uppercase() + " · " +
                        FuentesExternas148
                            .OPCION_CLAVE_ETF151.uppercase(),
                        color = Rojo43, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                            .clickable {
                                evidenciaAbierta151 = true })
                }
                if (evidenciaAbierta151) Text(
                    informe.textoCompleto151().uppercase(),
                    color = Crema42, fontSize = 11.sp,
                    modifier = Modifier.fillMaxWidth())
            }
            // Fase 149: maquina del tiempo tambien en la
            // grafica, con las velas reales de ESTA
            // temporalidad y el plan real del activo; al
            // cambiar la temporalidad se recalcula y se
            // declara la elegida.
            if (def != null && estado != null) {
                Spacer(Modifier.height(7.dp))
                PanelMaquinaTiempo149(estado, def,
                    velas = velasTF.map { it.aVela() },
                    resolucionReal = tiempo,
                    completo = false, compacto = true)
            }
            // Fase 132: ocultos el texto de botones
            // flotantes compra/venta y el de
            // PRÓXIMAMENTE mapa de calor sin dato; el
            // nombre MAPA DE CALOR en rojo arriba ya
            // declara cuando no esta disponible.
        }
    }
}

/** Fase 119: serie del mini grafico EN VIVO: el precio
 *  real actual entra como ultima vela, asi el mini grafico
 *  se mueve con cada cotizacion nueva en vez de quedarse
 *  con la serie guardada. Sin precio real no se inventa. */
fun serieEnVivo119(serie: List<Double>,
                   precioActual: Double?): List<Double> {
    if (precioActual == null || precioActual <= 0) return serie
    if (serie.isEmpty()) return listOf(precioActual)
    if (serie.last() == precioActual) return serie
    return serie + precioActual
}

@Composable
fun Spark43(serie: List<Double>, positivo: Boolean,
            modifier: Modifier = Modifier, tiempo: String = "15M",
            precioActual: Double? = null) {
    var ahora by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(tiempo) {
        while (true) {
            ahora = System.currentTimeMillis()
            // Fase 119: mini grafico en vivo, repinta cada
            // 3 s como la grafica grande y la ultima vela
            // sigue el precio real (precioActual).
            delay(3_000L)
        }
    }
    val serieViva = serieEnVivo119(serie, precioActual)
    @Suppress("UNUSED_EXPRESSION") ahora
    // Fase 69: mismo diseno de barras en las tarjetas, con
    // linea de media cobre y ultima barra sincronizada al
    // tiempo elegido segun la hora real del mercado.
    Canvas(modifier.height(RadarVerdeCore.altoSparkDp.dp)) {
        val serie = serieViva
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
        for (i in maxOf(1, desde) until serie.size) {
            val c = if (serie[i] >= serie[i - 1]) Color(0xFF2ED573)
                else Color(0xFFE63B3B)
            val x = paso * (i - desde) + paso / 2f
            val y1 = yDe(serie[i - 1]); val y2 = yDe(serie[i])
            val ancho = paso * .62f
            drawLine(c, Offset(x, minOf(y1, y2) - 3f),
                Offset(x, maxOf(y1, y2) + 3f), 1.4f)
            // Fase 78: velas solidas rojas y verdes.
            drawRect(c,
                Offset(x - ancho / 2f, minOf(y1, y2)),
                Size(ancho, maxOf(2.5f, abs(y2 - y1))))
        }
        // Fase 119: punto en vivo en la ultima vela, con el
        // precio real actual; late con el repintado de 3 s.
        val xVivo = paso * (serie.size - 1 - desde) + paso / 2f
        val yVivo = yDe(serie.last())
        val cVivo = if (serie.last() >= serie[serie.size - 2])
            Color(0xFF2ED573) else Color(0xFFE63B3B)
        val pulso = if ((ahora / 3000L) % 2L == 0L) 6.5f else 4.5f
        drawCircle(cVivo.copy(alpha = .30f), pulso,
            Offset(xVivo, yVivo))
        drawCircle(cVivo, 3f, Offset(xVivo, yVivo))
    }
}

/** Velocimetro realista como 001: 50 segmentos con degradado
 *  rojo-naranja-ambar-lima-verde, glow, aros metalicos, marcas,
 *  aguja con volumen y buje tornillo. Valor real, no maqueta. */
@Composable
fun Medidor43(valor: Int, etiqueta: String, modifier: Modifier = Modifier,
              alto: Int = 190) {
    val tema140p = LocalTema48.current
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
                val paradas = listOf(IndustrialRetrofuturistaCore.rojoCritico, Color(0xFFD96A5A),
                    IndustrialRetrofuturistaCore.ambarAdvertencia, Color(0xFFD8C25A), Color(0xFF8FCB6A),
                    IndustrialRetrofuturistaCore.verdeEstado)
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
                    typeface = Fuentes54.typefaceCanvas140(tema140p.fuente, tema140p.estiloFuente)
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

/** Radar rectangular (fases 72-73, orden de Dujani
 *  2026-12-21): sin el circulo gris que lo rodeaba; lineas y
 *  circulos abarcan todo el interior del rectangulo, lineas
 *  verticales incluidas, y el barrido escanea todo el
 *  rectangulo llegando a todos los puntos. Sin botones
 *  fijos laterales ni puntitos sueltos: 50 botones en
 *  movimiento dentro del rectangulo con el icono oficial de
 *  cada mercado y su punto verde alcista o rojo bajista
 *  segun la variacion real (gris honesto sin cotizacion),
 *  rotando aleatoriamente cada 10 segundos por todo el
 *  mercado y rebotando 50 % mas lento que en la fase 72.
 *  Fondo de puntitos verdes en la mitad izquierda y rojos
 *  en la mitad derecha dentro del rectangulo (textura, no
 *  puntitos sueltos) y EN VIVO al pie, como antes. */
@Composable
fun Radar43(state: UiState, modifier: Modifier = Modifier,
            margenChipsTop: Int = 12, vm: CryptoViewModel? = null) {
    // Fase 73: cotizaciones reales de los diez mercados para
    // los 50 botones (mismo mecanismo que Inteligencia IA).
    LaunchedEffect(vm) {
        vm?.cargarMercado54(Mercados54.lista.flatMap { it.activos })
    }
    // Pool: todo el mercado con cotizacion real, sin repetir
    // simbolo ni clave de fuente; si hay menos de 50 se
    // muestran los que hay, sin inventar.
    val pool73 = RadarPuntitosCore.poolRadar73(
        SelectorMercadoCore.universo71().map { it.second } +
            activos43(state), state.quotes.keys)
        .ifEmpty { activos43(state) }
    var orden73 by remember(pool73.map { it.id }) {
        mutableStateOf(pool73.shuffled()) }
    var desplazamiento73 by remember { mutableIntStateOf(0) }
    LaunchedEffect(pool73.size) {
        while (pool73.size > RadarPuntitosCore.botonesRadar73) {
            delay(RadarPuntitosCore.rotacionBotonesRadarMs73)
            val siguiente = RadarBotonesCore.siguienteDesplazamiento(
                pool73.size, desplazamiento73,
                RadarPuntitosCore.botonesRadar73)
            if (siguiente == 0) orden73 = pool73.shuffled()
            desplazamiento73 = siguiente
        }
    }
    val botones73 = RadarBotonesCore.ventana(orden73, desplazamiento73,
        RadarPuntitosCore.botonesRadar73)
    // Fase 73: rebote en bucle sin detenerse, 50 % mas lento
    // que la fase 72. Reloj de fotogramas acumulando segundos
    // reales: sin el salto al reiniciar un ciclo fijo.
    var tReal73 by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var ultimo73 = -1L
        while (true) {
            withFrameMillis { ahora73 ->
                if (ultimo73 >= 0L)
                    tReal73 += (ahora73 - ultimo73) / 1000f
                ultimo73 = ahora73
            }
        }
    }
    val tema140r = LocalTema48.current
    val verde64 = Color(RadarVerdeCore.verdeRadar)
    val verdeSuave64 = Color(0xFF2ECC71)
    Box(modifier.fillMaxWidth().heightIn(min = RadarAjustesCore.altoRadarMinDp.dp)
        .clip(forma42)
        .background(Brush.radialGradient(listOf(
            Color(0xFF0B120B), Color(0xFF050805), Color(0xFF020302)))),
        contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val centro = center
            // Fase 72: el barrido llega a las esquinas del
            // rectangulo (mitad de la diagonal).
            val radioBarrido = RadarRectangularCore.radioBarrido72(
                size.width, size.height)
            // Interior verde oscuro de todo el rectangulo.
            drawRect(Brush.radialGradient(listOf(
                Color(0xFF12351C), Color(0xFF081A0E), Color(0xFF020604)),
                center = centro, radius = radioBarrido), size = size)
            // Fase 73: fondo de puntitos dentro del rectangulo,
            // verdes en la mitad izquierda y rojos en la mitad
            // derecha. Va encima del interior (en la fase 72 se
            // dibujaba antes y el rectangulo opaco lo tapaba) y
            // debajo de los botones: es textura
            // de fondo, no puntitos sueltos.
            var fila = 0
            var y = 7f
            while (y < size.height) {
                var x = 7f + if (fila % 2 == 0) 0f else 7f
                var col = 0
                while (x < size.width) {
                    val semilla = (fila * 31 + col * 17) % 5
                    if (semilla != 0) {
                        val c = if (RadarPuntitosCore.puntitoVerde73(
                                x / size.width)) verdeSuave64
                            else Color(0xFFE02040)
                        drawCircle(c.copy(alpha =
                            RadarPuntitosCore.alfaPuntito73(semilla)),
                            RadarPuntitosCore.radioPuntito73, Offset(x, y))
                    }
                    x += RadarPuntitosCore.separacionPuntitos73; col++
                }
                y += RadarPuntitosCore.separacionPuntitos73; fila++
            }
            // Fase 72: sin puntitos sueltos y sin el aro gris
            // con remaches; los grados quedan en los bordes
            // del rectangulo.
            listOf("0°" to Offset(centro.x, 22f),
                "90°" to Offset(size.width - 34f, centro.y + 6f),
                "180°" to Offset(centro.x, size.height - 12f),
                "270°" to Offset(8f, centro.y + 6f)).forEach { (txt, p) ->
                drawContext.canvas.nativeCanvas.drawText(txt, p.x - 13f,
                    p.y, android.graphics.Paint().apply {
                        color = android.graphics.Color.argb(210, 190, 205, 190)
                        textSize = 20f
                        isAntiAlias = true
                        typeface = Fuentes54.typefaceCanvas140(
                            tema140r.fuente, tema140r.estiloFuente)
                    })
            }
        }
        // Fase 73: 50 botones en movimiento por todo el
        // rectangulo, mismo diseno que los que ya se movian:
        // icono oficial en placa industrial y punto verde
        // alcista o rojo bajista segun la variacion real (gris
        // honesto si aun no hay cotizacion).
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val densidad73 = LocalDensity.current
            val anchoPx = with(densidad73) { maxWidth.toPx() }
            val altoPx = with(densidad73) { maxHeight.toPx() }
            botones73.forEachIndexed { i, def ->
                val (lx, ly) = RadarPuntitosCore.rebote73(i + 1, tReal73)
                val variacion = state.quotes[def.id]?.variacion24h
                Row(
                    Modifier.offset {
                        IntOffset(
                            (anchoPx / 2 + lx * (anchoPx / 2 - 30f) - 22f)
                                .toInt(),
                            (altoPx / 2 + ly * (altoPx / 2 - 24f) - 17f)
                                .toInt())
                    }
                    .clip(forma42Chica)
                    .background(Color(0xFF000000).copy(alpha = .92f))
                    .border(1.2.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica)
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    IconoActivo43(def.simbolo, 22)
                    Spacer(Modifier.width(4.dp))
                    Box(Modifier.size(9.dp).clip(CircleShape)
                        .background(when {
                            variacion == null -> Color(0xFF8A948A)
                            variacion >= 0 -> verde64
                            else -> Color(0xFFFF3040)
                        })
                        .border(1.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno),
                            CircleShape))
                }
            }
        }
        // Fase 66: EN VIVO en el lugar de ALCANCE 360, con el
        // mismo contorno (pastilla con borde verde).
        Text(RadarBotonesCore.textoPieRadar, color = Color(0xFF8CFFA8), fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.BottomCenter)
                .clip(forma42Chica)
                .background(Color(0xFF000000).copy(alpha = .95f))
                .border(1.2.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica)
                .padding(horizontal = 14.dp).rellenoContorno69(5f))
    }
}

@Composable
fun FilaActivo43(def: AssetDef, q: Quote?, cargando: Boolean = false, alTocar: () -> Unit) {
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
                Modifier.width(RadarVerdeCore.anchoSparkFilaDp.dp),
                precioActual = q?.precio)
            Spacer(Modifier.width(9.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(precio43(def, q), color = Crema42, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(q?.let { formatoVariacion(it.variacion24h) }
                    ?: if (cargando) "CARGANDO PRECIO…" else "SIN DATO",
                    color = if ((q?.variacion24h ?: 0.0) >= 0) Verde43 else Rojo43,
                    fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                // Fase 92: fuente que dio el precio, declarada.
                Text(q?.fuente?.uppercase()
                    ?: if (cargando) "BUSCANDO FUENTE…"
                        else "NINGUNA FUENTE RESPONDIÓ",
                    color = Suave43, fontSize = 9.sp, maxLines = 1)
            }
        }
    }
}

/**
 * Fase 97: tarjeta de Mercados con el diseno de la tarjeta
 * Oportunidad/Senal: icono, simbolo, nombre, precio, variacion,
 * confianza con barra, riesgo, COMPRA/LARGO o VENTA/CORTO,
 * ENTRADA/OBJETIVO/STOP sin contorno y fuerza con barra verde
 * alcista o roja bajista. Mini grafica y fuente conservadas.
 * Sin cotizacion real se declara, no se inventa senal.
 */
@Composable
fun TarjetaMercado97(def: AssetDef, q: Quote?,
                     cargando: Boolean = false, alTocar: () -> Unit) {
    // Fase 97: guardar lo calculado, recalcular solo si
    // cambian precio, variacion o serie del activo visible.
    val senal = remember(def.id, q?.precio, q?.variacion24h,
        q?.serie?.size, q?.serie?.lastOrNull()) { senalIA39(def, q) }
    Placa43(Modifier.fillMaxWidth(), alTocar = alTocar) { Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoActivo43(def.simbolo, 48)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(def.simbolo + "/USDT", color = Crema42,
                    fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, softWrap = false)
                Text(def.nombre.uppercase() + " · " + precio43(def, q) +
                    " · " + (q?.let { formatoVariacion(it.variacion24h) }
                        ?: if (cargando) "CARGANDO PRECIO…" else "SIN DATO"),
                    color = Suave43, fontSize = 12.sp, maxLines = 1,
                    softWrap = false,
                    autoSize = androidx.compose.foundation.text.TextAutoSize
                        .StepBased(minFontSize = 8.sp, maxFontSize = 12.sp))
                Text(q?.fuente?.uppercase()
                    ?: if (cargando) "BUSCANDO FUENTE…"
                        else "NINGUNA FUENTE RESPONDIÓ",
                    color = Suave43, fontSize = 9.sp, maxLines = 1)
            }
            Spark43(q?.serie ?: emptyList(),
                (q?.variacion24h ?: 0.0) >= 0, Modifier.width(72.dp),
                precioActual = q?.precio)
            if (senal != null) {
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(senal.confianza.toString() + "%",
                        color = if (senal.alcista) Verde43 else Rojo43,
                        fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("CONFIANZA", color = Suave43, fontSize = 10.sp)
                }
            }
        }
        if (senal == null) {
            Text(if (cargando) "CARGANDO COTIZACIÓN REAL…"
                else "SIN COTIZACIÓN REAL PARA CONFIANZA, RIESGO Y FUERZA",
                color = Rojo43, fontSize = 11.sp,
                fontWeight = FontWeight.Bold)
        } else {
            Spacer(Modifier.height(6.dp))
            Text("CONFIANZA " + senal.confianza + " % · " +
                if (senal.alcista) "▲ ALCISTA" else "▼ BAJISTA",
                color = if (senal.alcista) Verde43 else Rojo43,
                fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth())
            Barra43(senal.confianza / 100f,
                if (senal.alcista) Verde43 else Rojo43)
            Text("RIESGO " + (100 - senal.confianza) +
                "/100 · HIPÓTESIS CON INVALIDACIÓN, NO RECOMENDACIÓN",
                color = Suave43, fontSize = 10.sp, maxLines = 1,
                softWrap = false,
                autoSize = androidx.compose.foundation.text.TextAutoSize
                    .StepBased(minFontSize = 7.sp, maxFontSize = 10.sp))
            Spacer(Modifier.height(6.dp))
            Chip43(if (senal.alcista) "↑ COMPRA / LARGO"
                else "↓ VENTA / CORTO", elegido = false,
                color = if (senal.alcista) Verde43 else Rojo43,
                modifier = Modifier.fillMaxWidth()) { alTocar() }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Dato43("ENTRADA", formatoPrecio(senal.entrada,
                    MayusculasCore.decimales63(senal.entrada)),
                    Crema42, Modifier.weight(1f))
                Dato43("OBJETIVO", formatoPrecio(senal.objetivo,
                    MayusculasCore.decimales63(senal.objetivo)),
                    Verde43, Modifier.weight(1f))
                Dato43("STOP", formatoPrecio(senal.stopLoss,
                    MayusculasCore.decimales63(senal.stopLoss)),
                    Rojo43, Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            Text("FUERZA " + senal.fuerzaEtiqueta + " · " +
                senal.fuerza + " % · " +
                if (senal.alcista) "ALCISTA" else "BAJISTA",
                color = if (senal.alcista) Verde43 else Rojo43,
                fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth())
            Barra43(senal.fuerza / 100f,
                if (senal.alcista) Verde43 else Rojo43)
        }
    } }
}

@Composable
fun Dato43(etiqueta: String, valor: String, color: Color = Crema42,
           modifier: Modifier = Modifier, icono: ImageVector? = null,
           tamanoValorSp: Int = 13, tamanoEtiquetaSp: Int = 15) {
    // Fase 97: ENTRADA, OBJETIVO y STOP sin contorno en toda
    // la app: solo letras con su cantidad, sin quitar nada.
    if (etiqueta in listOf("ENTRADA", "OBJETIVO", "STOP",
            "STOP LOSS")) {
        // Fase 102: tamano unificado en TODOS los apartados,
        // como Analisis IA Sentimiento: etiqueta y numero a
        // 13, sin importar el tamano que pase cada pantalla.
        Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
            Etiqueta43(etiqueta, Suave43, 15)
            Text(Idioma57.t(valor).uppercase(), color = color,
                fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
                maxLines = 1, softWrap = false,
                autoSize = androidx.compose.foundation.text.TextAutoSize
                    .StepBased(minFontSize = 7.sp, maxFontSize = 13.sp),
                overflow = TextOverflow.Ellipsis)
        }
        return
    }
    Placa43(modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()) {
            if (icono != null) IconoDiseno49(icono, 34)
            Etiqueta43(etiqueta, Suave43, tamanoEtiquetaSp)
            Text(Idioma57.t(valor).uppercase(), color = color, fontSize = tamanoValorSp.sp, fontWeight = FontWeight.ExtraBold,
                maxLines = 1, softWrap = false,
                autoSize = androidx.compose.foundation.text.TextAutoSize
                    .StepBased(minFontSize = 7.sp,
                        maxFontSize = tamanoValorSp.sp),
                overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun Dato43(etiqueta: String, valor: String, modifier: Modifier,
           icono: androidx.compose.ui.graphics.vector.ImageVector? = null,
           tamanoValorSp: Int = 13, tamanoEtiquetaSp: Int = 15) {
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
        .border(1.6.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica),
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
                fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false,
                autoSize = androidx.compose.foundation.text.TextAutoSize
                    .StepBased(minFontSize = 8.sp, maxFontSize = 15.sp),
                modifier = Modifier.widthIn(max = 110.dp))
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
                fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
                maxLines = 1, softWrap = false,
                autoSize = androidx.compose.foundation.text.TextAutoSize
                    .StepBased(minFontSize = 8.sp, maxFontSize = 15.sp),
                modifier = Modifier.widthIn(max = 110.dp))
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
            scaleY = AlturaContornosCore.escalaAltura68(
                LocalTema48.current.alturaContornos)),
        colors = SwitchDefaults.colors(
            checkedThumbColor = IndustrialRetrofuturistaCore.fondo, checkedTrackColor = Ambar41,
            uncheckedThumbColor = Suave43, uncheckedTrackColor = IndustrialRetrofuturistaCore.metalOscuro,
            uncheckedBorderColor = Color(LocalTema48.current.colorContorno)))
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
            AlturaContornosCore.altura68(48f,
                LocalTema48.current.alturaContornos).dp),
        colors = SliderDefaults.colors(thumbColor = Ambar41,
            activeTrackColor = Ambar41, inactiveTrackColor = IndustrialRetrofuturistaCore.metalOscuro))
}

@Composable
fun Buscador43(texto: String, pista: String, alCambiar: (String) -> Unit) {
    Box(Modifier.fillMaxWidth().heightIn(min = AlturaContornosCore.altura68(56f,
            LocalTema48.current.alturaContornos).dp)
        .shadow(IndustrialRetrofuturistaCore.elevacionControl, forma42Chica,
            spotColor = Color.Black.copy(alpha = .85f)).clip(forma42Chica)
        .background(IndustrialRetrofuturistaCore.fondoSecundario)
        .border(TemaAjustesCore.bordeDp(LocalTema48.current.contorno), TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica)) {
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
    val scroll78 = rememberScrollState()
    // Fase 78: registro para la captura completa al compartir.
    androidx.compose.runtime.SideEffect { CompartirUniversal.scroll = scroll78 }
    Column(Modifier.fillMaxSize()
        .onGloballyPositioned { c ->
            val pos = c.positionInWindow()
            CompartirUniversal.rectContenido = android.graphics.Rect(
                pos.x.toInt(), pos.y.toInt(),
                (pos.x + c.size.width).toInt(),
                (pos.y + c.size.height).toInt())
        }
        .verticalScroll(scroll78)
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
