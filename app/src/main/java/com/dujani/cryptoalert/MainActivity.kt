package com.dujani.cryptoalert

import android.app.Application
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Source
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

val Fondo = Color(0xFF040B14)
val Tarjeta = Color(0xFF0A1626)
val Tarjeta2 = Color(0xFF0E1E33)
val Borde = Color(0xFF1C3A55)
val Cian = Color(0xFF22D3EE)
val Verde = Color(0xFF4ADE80)
val Rojo = Color(0xFFF87171)
val Ambar = Color(0xFFFBBF24)
val Texto = Color(0xFFE6F2FF)
val TextoSuave = Color(0xFF93A9C4)

enum class Seccion(val titulo: String, val icono: ImageVector, val fase: Int, val descripcion: String) {
    INICIO("Inicio", Icons.Filled.Home, 1, "Centro de control con termómetro de mercado y activos clave."),
    RADAR("Radar mundial", Icons.Filled.Radar, 1, "Radar y mapa de calor desde variaciones reales de tus activos."),
    NOTICIAS("Noticias", Icons.Filled.Newspaper, 3, "Expedientes por acontecimiento con contraste entre fuentes y estado de verificación."),
    ALERTAS("Alertas", Icons.Filled.Notifications, 2, "Reglas por precio, porcentaje y volumen, con puntuación explicable y notificaciones."),
    OPORTUNIDADES("Oportunidades", Icons.Filled.TrendingUp, 8, "Hipótesis con evidencias a favor y en contra, confianza e invalidación."),
    RIESGOS("Riesgos", Icons.Filled.Shield, 5, "Mapa de calor, riesgos acumulados y contagio entre mercados."),
    INTERMERCADO("Intermercado", Icons.Filled.Hub, 4, "Grafo de relaciones con evidencia y correlaciones calculadas con datos reales."),
    IA("Análisis IA", Icons.Filled.Psychology, 6, "Escenarios alcista, bajista y neutral con IA Local, Online, Nube o Automática."),
    MERCADOS("Mercados", Icons.Filled.BarChart, 1, "Tabla real de precios con buscador, filtros y mini gráficos."),
    FLUJOS("Flujos de capital", Icons.Filled.SwapHoriz, 5, "Liquidez y flujo entre ETF, exchanges, stablecoins, oro y bonos donde haya dato público real."),
    CALENDARIO("Calendario económico", Icons.Filled.CalendarMonth, 5, "Eventos macro con expectativa, dato publicado y reacción del mercado."),
    SIMULADOR("Simulador", Icons.Filled.Science, 8, "Impacto histórico simulado sin sesgos, comparando activos y escenarios."),
    HISTORIAL("Historial", Icons.Filled.History, 2, "Alertas pasadas con aciertos, falsos positivos y precisión medida."),
    INFORMES("Informes", Icons.Filled.Article, 8, "Informe diario, semanal y mensual exportable."),
    FUENTES("Fuentes", Icons.Filled.Source, 1, "Estado medido de cada proveedor: latencia, cobertura y último error."),
    AJUSTES("Ajustes", Icons.Filled.Settings, 1, "Activos prioritarios, intervalo de actualización y modos de operación.")
}

data class UiState(
    val quotes: Map<String, Quote> = emptyMap(),
    val news: List<NewsItem> = emptyList(),
    val estados: List<ProviderStatus> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
    val ultimaActualizacion: Long = 0L,
    val desdeCache: Boolean = false,
    val ajustes: Ajustes = Ajustes(ACTIVOS.map { it.id }.toSet(), 15),
    val expedientes: List<Expediente> = emptyList(),
    val reglasNoticias: List<ReglaNoticia> = emptyList(),
    val reglas: List<Regla> = emptyList(),
    val alertas: List<AlertaEntity> = emptyList(),
    val seguimientos: List<SeguimientoEntity> = emptyList(),
    val evaluaciones: List<EvaluacionEntity> = emptyList(),
    val series: List<SerieActivo> = emptyList()
)

class CryptoViewModel(app: Application) : AndroidViewModel(app) {
    private val appRef = app
    private val dao = CryptoDb.get(app).dao()
    private val ajustesRepo = AjustesRepo(app)
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            ajustesRepo.flujo.collect { a -> _state.value = _state.value.copy(ajustes = a) }
        }
        viewModelScope.launch { recargarAlertas() }
        viewModelScope.launch {
            cargarCache()
            actualizar()
            while (true) {
                val min = _state.value.ajustes.intervaloMin
                delay((if (min <= 0) 15 else min) * 60_000L)
                if (_state.value.ajustes.intervaloMin > 0) actualizar()
            }
        }
    }

    private suspend fun cargarCache() {
        try {
            val q = dao.quotes().map { it.aQuote() }
            val n = dao.news().map { it.aNews() }
            val seriesCache = try {
                dao.series().map { it.aSerie() }
            } catch (_: Exception) { emptyList() }
            if (seriesCache.isNotEmpty()) {
                _state.value = _state.value.copy(series = seriesCache)
            }
            if (q.isNotEmpty() || n.isNotEmpty()) {
                _state.value = _state.value.copy(
                    quotes = q.associateBy { it.assetId }, news = n,
                    expedientes = agruparExpedientes(n, System.currentTimeMillis()),
                    ultimaActualizacion = q.maxOfOrNull { it.actualizadoEn } ?: 0L,
                    desdeCache = true, cargando = false
                )
            }
        } catch (_: Exception) { /* sin caché todavía */ }
    }

    fun actualizar() {
        if (_state.value.cargando && _state.value.quotes.isNotEmpty()) return
        _state.value = _state.value.copy(cargando = true, error = null)
        viewModelScope.launch {
            try {
                val r = Red.actualizar()
                val ahora = System.currentTimeMillis()
                val quotes = _state.value.quotes.toMutableMap()
                r.quotes.forEach { quotes[it.assetId] = it }
                dao.guardarQuotes(r.quotes.map { QuoteEntity.de(it) })
                var news = _state.value.news
                if (r.news.isNotEmpty()) {
                    val conocidas = dao.news().associateBy { it.enlace }
                    val fusionadas = r.news.map { n ->
                        n.copy(
                            primeraVistaEn = conocidas[n.enlace]?.primeraVistaEn
                                ?.takeIf { it > 0 } ?: ahora
                        )
                    }
                    dao.guardarNews(fusionadas.map { NewsEntity.de(it) })
                    dao.podarNews()
                    news = dao.news().map { it.aNews() }
                    MotorNoticias.evaluar(
                        appRef, agruparExpedientes(news, ahora)
                    )
                    recargarAlertas()
                }
                val expedientes = agruparExpedientes(news, ahora)
                if (r.quotes.isNotEmpty()) {
                    MotorAlertas.registrarSeguimientosVencidos(appRef, r.quotes)
                    MotorAlertas.evaluar(appRef, r.quotes, "app abierta")
                    recargarAlertas()
                }
                val (series, estadosSeries) =
                    MotorIntermercado.seriesVigentes(appRef)
                if (series.isNotEmpty()) {
                    MotorIntermercado.evaluarRupturas(
                        appRef, calcularCorrelaciones(series, 30, ahora)
                    )
                }
                val estadosTodos = r.estados + estadosSeries
                val fallos = estadosTodos.filter { !it.ok }
                _state.value = _state.value.copy(
                    quotes = quotes, news = news, expedientes = expedientes,
                    series = if (series.isNotEmpty()) series else _state.value.series,
                    estados = estadosTodos,
                    cargando = false, desdeCache = r.quotes.isEmpty(),
                    ultimaActualizacion = if (r.quotes.isNotEmpty()) ahora
                        else _state.value.ultimaActualizacion,
                    error = when {
                        r.quotes.isEmpty() && quotes.isEmpty() ->
                            "Sin conexión con las fuentes. Revisa tu internet y reintenta."
                        fallos.isNotEmpty() ->
                            "Algunas fuentes fallaron: ${fallos.joinToString { it.nombre }}. Se muestra lo demás y la caché."
                        else -> null
                    }
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    cargando = false, desdeCache = _state.value.quotes.isNotEmpty(),
                    error = "No se pudo actualizar: ${e.message ?: "error de red"}. " +
                        if (_state.value.quotes.isNotEmpty()) "Se muestra la última caché." else "Reintenta."
                )
            }
        }
    }

    fun guardarAjustes(a: Ajustes) {
        _state.value = _state.value.copy(ajustes = a)
        viewModelScope.launch { ajustesRepo.guardar(a) }
    }

    private suspend fun recargarAlertas() {
        try {
            _state.value = _state.value.copy(
                reglasNoticias = dao.reglasNoticias().map { it.aRegla() },
                reglas = dao.reglas().map { it.aRegla() },
                alertas = dao.alertas(),
                seguimientos = dao.seguimientos(),
                evaluaciones = dao.evaluaciones()
            )
        } catch (_: Exception) { /* base aún sin tablas de fase 2 */ }
    }

    fun guardarRegla(regla: Regla) {
        viewModelScope.launch {
            if (regla.id == 0L) {
                dao.insertarRegla(ReglaEntity.de(regla))
            } else {
                dao.guardarRegla(ReglaEntity.de(regla))
            }
            recargarAlertas()
            // Evaluar al momento con la última cotización fresca si la hay.
            val frescas = _state.value.quotes.values.filter {
                System.currentTimeMillis() - it.actualizadoEn < 20 * 60_000L
            }
            if (frescas.isNotEmpty()) {
                MotorAlertas.evaluar(appRef, frescas, "al guardar la regla")
                recargarAlertas()
            }
        }
    }

    fun borrarRegla(id: Long) {
        viewModelScope.launch {
            dao.borrarRegla(id)
            recargarAlertas()
        }
    }

    fun guardarReglaNoticia(regla: ReglaNoticia) {
        viewModelScope.launch {
            if (regla.id == 0L) {
                dao.insertarReglaNoticia(ReglaNoticiaEntity.de(regla))
            } else {
                dao.guardarReglaNoticia(ReglaNoticiaEntity.de(regla))
            }
            recargarAlertas()
            // Evaluar al momento contra los expedientes actuales.
            if (_state.value.expedientes.isNotEmpty()) {
                MotorNoticias.evaluar(appRef, _state.value.expedientes)
                recargarAlertas()
            }
        }
    }

    fun borrarReglaNoticia(id: Long) {
        viewModelScope.launch {
            dao.borrarReglaNoticia(id)
            recargarAlertas()
        }
    }
}

class MainActivity : ComponentActivity() {
    private var alertaInicialId by mutableStateOf<Long?>(null)
    private var expedienteInicialId by mutableStateOf<String?>(null)
    private var seccionInicial by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        alertaInicialId = intent?.getLongExtra(EXTRA_ALERTA_ID, -1L)?.takeIf { it > 0 }
        expedienteInicialId = intent?.getStringExtra(EXTRA_EXPEDIENTE_ID)
        seccionInicial = intent?.getStringExtra(EXTRA_SECCION)
        MotorAlertas.programarPeriodico(this)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Cian, secondary = Verde, background = Fondo,
                    surface = Tarjeta, onBackground = Texto, onSurface = Texto
                )
            ) {
                App(
                    alertaInicialId = alertaInicialId,
                    expedienteInicialId = expedienteInicialId,
                    seccionInicial = seccionInicial
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        alertaInicialId = intent.getLongExtra(EXTRA_ALERTA_ID, -1L).takeIf { it > 0 }
        expedienteInicialId = intent.getStringExtra(EXTRA_EXPEDIENTE_ID)
        seccionInicial = intent.getStringExtra(EXTRA_SECCION)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(
    vm: CryptoViewModel = viewModel(),
    alertaInicialId: Long? = null,
    expedienteInicialId: String? = null,
    seccionInicial: String? = null
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var seccion by remember { mutableStateOf(Seccion.INICIO) }
    LaunchedEffect(alertaInicialId) {
        if (alertaInicialId != null) seccion = Seccion.ALERTAS
    }
    LaunchedEffect(expedienteInicialId) {
        if (expedienteInicialId != null) seccion = Seccion.NOTICIAS
    }
    LaunchedEffect(seccionInicial) {
        Seccion.entries.firstOrNull { it.name == seccionInicial }
            ?.let { seccion = it }
    }
    var expedientePedido by remember { mutableStateOf<String?>(null) }
    var verTodas by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Fondo,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Fondo),
                title = {
                    Column {
                        Text(
                            if (verTodas) "TODAS LAS SECCIONES" else seccion.titulo.uppercase(),
                            fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Texto
                        )
                        Text(
                            "Crypto Alert AI · Fase 4" +
                                if (state.ultimaActualizacion > 0)
                                    " · datos de ${antigüedad(state.ultimaActualizacion, System.currentTimeMillis())}" +
                                        if (state.desdeCache) " (caché)" else ""
                                else "",
                            fontSize = 12.sp, color = TextoSuave
                        )
                    }
                },
                actions = {
                    if (state.cargando) CircularProgressIndicator(
                        modifier = Modifier.size(22.dp), color = Cian, strokeWidth = 2.dp
                    )
                    IconButton(onClick = { vm.actualizar() }) {
                        Icon(Icons.Filled.Refresh, "Actualizar ahora", tint = Cian)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Tarjeta) {
                val principales = listOf(
                    Seccion.INICIO, Seccion.RADAR, Seccion.ALERTAS, Seccion.MERCADOS
                )
                principales.forEach { s ->
                    NavigationBarItem(
                        selected = !verTodas && seccion == s,
                        onClick = { seccion = s; verTodas = false },
                        icon = { Icon(s.icono, s.titulo) },
                        label = { Text(s.titulo.substringBefore(" "), fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Cian, selectedTextColor = Cian,
                            unselectedIconColor = TextoSuave, unselectedTextColor = TextoSuave,
                            indicatorColor = Tarjeta2
                        )
                    )
                }
                NavigationBarItem(
                    selected = verTodas,
                    onClick = { verTodas = true },
                    icon = { Icon(Icons.Filled.Menu, "Todas las secciones") },
                    label = { Text("Secciones", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Cian, selectedTextColor = Cian,
                        unselectedIconColor = TextoSuave, unselectedTextColor = TextoSuave,
                        indicatorColor = Tarjeta2
                    )
                )
            }
        }
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding)
                .background(Brush.verticalGradient(listOf(Fondo, Color(0xFF06121F), Fondo)))
        ) {
            when {
                verTodas -> PantallaSecciones { s -> seccion = s; verTodas = false }
                seccion == Seccion.INICIO -> PantallaInicio(state) { seccion = it }
                seccion == Seccion.RADAR -> PantallaRadar(state)
                seccion == Seccion.NOTICIAS ->
                    PantallaNoticias(
                        state, vm, expedientePedido ?: expedienteInicialId
                    )
                seccion == Seccion.INTERMERCADO ->
                    PantallaIntermercado(state, vm) { id ->
                        expedientePedido = id
                        seccion = Seccion.NOTICIAS
                    }
                seccion == Seccion.ALERTAS ->
                    PantallaAlertas(state, vm, alertaInicialId = alertaInicialId)
                seccion == Seccion.HISTORIAL ->
                    PantallaAlertas(state, vm, pestanaInicial = "Historial")
                seccion == Seccion.MERCADOS -> PantallaMercados(state)
                seccion == Seccion.FUENTES -> PantallaFuentes(state)
                seccion == Seccion.AJUSTES -> PantallaAjustes(state, vm)
                else -> PantallaFase(seccion) { seccion = Seccion.INICIO }
            }
        }
    }
}

@Composable
fun Tarjeta(modifier: Modifier = Modifier, contenido: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth().border(1.dp, Borde, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Tarjeta)
    ) { Column(Modifier.padding(14.dp)) { contenido() } }
}

@Composable
fun AvisoError(state: UiState) {
    if (state.error != null) {
        Tarjeta {
            Text("⚠ ${state.error}", color = Ambar, fontSize = 13.sp)
        }
        Spacer(Modifier.height(10.dp))
    }
    if (state.cargando && state.quotes.isEmpty() && state.news.isEmpty()) {
        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(color = Cian, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text("Consultando fuentes reales…", color = TextoSuave)
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun Sparkline(serie: List<Double>, positivo: Boolean, modifier: Modifier = Modifier) {
    if (serie.size < 2) {
        Text("sin serie", color = TextoSuave, fontSize = 11.sp, modifier = modifier)
        return
    }
    val color = if (positivo) Verde else Rojo
    Canvas(modifier.size(width = 84.dp, height = 34.dp)) {
        val min = serie.min(); val max = serie.max()
        val rango = if (max - min == 0.0) 1.0 else max - min
        val path = Path()
        serie.forEachIndexed { i, v ->
            val x = size.width * i / (serie.size - 1)
            val y = size.height - ((v - min) / rango).toFloat() * (size.height - 4f) - 2f
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color, style = Stroke(width = 2.5f, cap = StrokeCap.Round))
    }
}

@Composable
fun FilaActivo(def: AssetDef, quote: Quote?) {
    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(CircleShape).background(Tarjeta2)
                    .border(1.dp, Borde, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(def.simbolo.take(2), color = Cian, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("${def.simbolo} · ${def.nombre}", color = Texto, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                if (quote == null) {
                    Text("Sin fuente verificada en este momento", color = Ambar, fontSize = 12.sp)
                } else {
                    Text(
                        "${formatoPrecio(quote.precio, def.decimales)} ${def.unidad}  ·  ${quote.fuente}",
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
            }
            if (quote != null) {
                Sparkline(quote.serie, quote.variacion24h >= 0)
                Spacer(Modifier.width(8.dp))
                Text(
                    formatoVariacion(quote.variacion24h),
                    color = if (quote.variacion24h >= 0) Verde else Rojo,
                    fontWeight = FontWeight.Bold, fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun PantallaInicio(state: UiState, irA: (Seccion) -> Unit) {
    val activos = ACTIVOS.filter { it.id in state.ajustes.activosActivos }
    val variaciones = activos.mapNotNull { state.quotes[it.id]?.variacion24h }
    val puntuacion = puntuacionGlobal(variaciones)
    val positivos = variaciones.count { it >= 0 }
    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AvisoError(state) }
        item {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Dashboard, null, tint = Cian)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Crypto Alert AI", color = Texto, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("Centro de control · datos reales, sin predicciones", color = TextoSuave, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadarCanvas(state, Modifier.size(128.dp))
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Termómetro de mercado", color = TextoSuave, fontSize = 12.sp)
                        if (puntuacion == null) {
                            Text("—", color = Texto, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                            Text("Esperando datos reales de las fuentes", color = Ambar, fontSize = 12.sp)
                        } else {
                            Text("$puntuacion/100", color = Texto, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                            Text(etiquetaPuntuacion(puntuacion), color = Verde, fontWeight = FontWeight.SemiBold)
                            Text(
                                "$positivos de ${variaciones.size} activos en verde (24 h)",
                                color = TextoSuave, fontSize = 12.sp
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Fórmula visible: 50 + media de la variación 24 h de tus activos × 4, " +
                        "limitado a 0–100. Describe el momento; no predice ni recomienda comprar o vender.",
                    color = TextoSuave, fontSize = 12.sp
                )
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("ACTIVOS CLAVE", color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text(
                    "Ver mercados ›", color = Cian, fontSize = 13.sp,
                    modifier = Modifier.clickable { irA(Seccion.MERCADOS) }.padding(4.dp)
                )
            }
        }
        items(activos) { def -> FilaActivo(def, state.quotes[def.id]) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { irA(Seccion.RADAR) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cian, contentColor = Fondo),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Ver radar →", fontWeight = FontWeight.Bold) }
                Button(
                    onClick = { irA(Seccion.ALERTAS) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Verde, contentColor = Fondo),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        "Alertas (${state.reglas.count { it.activa }} reglas) →",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Fase 4: intermercado y grafo con correlaciones calculadas. " +
                    "Con la app cerrada revisa cada 15 minutos " +
                    "con conexión; sin servidor todavía no hay vigilancia 24/7 (fase 7).",
                color = TextoSuave, fontSize = 12.sp
            )
        }
    }
}

@Composable
fun RadarCanvas(state: UiState, modifier: Modifier = Modifier) {
    val activos = ACTIVOS.filter { it.id in state.ajustes.activosActivos }
    Canvas(modifier) {
        val centro = Offset(size.width / 2, size.height / 2)
        val radioMax = size.minDimension / 2 - 6f
        for (i in 1..3) {
            drawCircle(Borde, radius = radioMax * i / 3, center = centro, style = Stroke(1.5f))
        }
        drawLine(Borde, Offset(centro.x - radioMax, centro.y), Offset(centro.x + radioMax, centro.y), 1.5f)
        drawLine(Borde, Offset(centro.x, centro.y - radioMax), Offset(centro.x, centro.y + radioMax), 1.5f)
        drawArc(
            color = Verde.copy(alpha = 0.20f), startAngle = -70f, sweepAngle = 55f,
            useCenter = true, topLeft = Offset(centro.x - radioMax, centro.y - radioMax),
            size = Size(radioMax * 2, radioMax * 2)
        )
        activos.forEachIndexed { i, def ->
            val q = state.quotes[def.id] ?: return@forEachIndexed
            val angulo = 2 * PI * i / activos.size - PI / 2
            val distancia = (abs(q.variacion24h) / 8.0).coerceIn(0.12, 1.0).toFloat() * radioMax
            val punto = Offset(
                centro.x + (cos(angulo) * distancia).toFloat(),
                centro.y + (sin(angulo) * distancia).toFloat()
            )
            drawCircle(if (q.variacion24h >= 0) Verde else Rojo, radius = 6f, center = punto)
            drawCircle(Cian.copy(alpha = 0.5f), radius = 10f, center = punto, style = Stroke(1.5f))
        }
        drawCircle(Cian, radius = 4f, center = centro)
    }
}

@Composable
fun PantallaRadar(state: UiState) {
    val conDatos = ACTIVOS.filter { it.id in state.ajustes.activosActivos }
        .mapNotNull { def -> state.quotes[def.id]?.let { def to it } }
        .sortedByDescending { abs(it.second.variacion24h) }
    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AvisoError(state) }
        item {
            Tarjeta {
                Text("Radar de activos", color = Texto, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    "Cada punto es un activo tuyo: distancia al centro = tamaño de su variación 24 h, " +
                        "verde sube y rojo baja. Sin regiones inventadas: solo dato real.",
                    color = TextoSuave, fontSize = 12.sp
                )
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    RadarCanvas(state, Modifier.size(250.dp))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Text("● Sube", color = Verde, fontSize = 12.sp)
                    Text("● Baja", color = Rojo, fontSize = 12.sp)
                    Text("${conDatos.size} activos con dato", color = TextoSuave, fontSize = 12.sp)
                }
            }
        }
        item {
            Text("MAPA DE CALOR · VARIACIÓN 24 H", color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        if (conDatos.isEmpty()) {
            item { Tarjeta { Text("Sin datos todavía. Actualiza con el botón ↻.", color = Ambar) } }
        }
        items(conDatos) { (def, q) ->
            val intensidad = (abs(q.variacion24h) / 8.0).coerceIn(0.08, 1.0).toFloat()
            val color = if (q.variacion24h >= 0) Verde else Rojo
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${def.simbolo} · ${def.nombre}", color = Texto, fontWeight = FontWeight.SemiBold)
                        Text("${formatoPrecio(q.precio, def.decimales)} ${def.unidad} · ${q.fuente}",
                            color = TextoSuave, fontSize = 12.sp)
                    }
                    Box(
                        Modifier.width(90.dp).height(12.dp).clip(RoundedCornerShape(6.dp))
                            .background(Tarjeta2)
                    ) {
                        Box(
                            Modifier.fillMaxWidth(intensidad).height(12.dp)
                                .background(color.copy(alpha = 0.35f + 0.65f * intensidad))
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(formatoVariacion(q.variacion24h), color = color, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun Chip(texto: String, color: Color) {
    Box(
        Modifier.clip(RoundedCornerShape(8.dp)).background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) { Text(texto, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun PantallaMercados(state: UiState) {
    var busqueda by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf<Categoria?>(null) }
    val visibles = ACTIVOS.filter { def ->
        (categoria == null || def.categoria == categoria) &&
            (busqueda.isBlank() || def.simbolo.contains(busqueda, true) ||
                def.nombre.contains(busqueda, true))
    }
    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AvisoError(state) }
        item {
            OutlinedTextField(
                value = busqueda, onValueChange = { busqueda = it },
                label = { Text("Buscar activo…") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = categoria == null, onClick = { categoria = null },
                    label = { Text("Todos") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Cian, selectedLabelColor = Fondo, labelColor = TextoSuave
                    )
                )
                Categoria.entries.forEach { c ->
                    FilterChip(
                        selected = categoria == c, onClick = { categoria = c },
                        label = { Text(c.etiqueta) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Cian, selectedLabelColor = Fondo, labelColor = TextoSuave
                        )
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Variación: cripto frente a apertura 24 h de Kraken; resto frente al cierre anterior. " +
                    "Oro, plata y petróleo son futuros, no precio spot.",
                color = TextoSuave, fontSize = 12.sp
            )
        }
        if (visibles.isEmpty()) {
            item { Tarjeta { Text("Ningún activo coincide con «$busqueda».", color = Ambar) } }
        }
        items(visibles) { def -> FilaActivo(def, state.quotes[def.id]) }
    }
}

@Composable
fun PantallaFuentes(state: UiState) {
    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AvisoError(state) }
        item {
            Text(
                "Estado medido en la última actualización de esta sesión. " +
                    "Sin claves API: solo endpoints públicos gratuitos verificados el 2026-12-17.",
                color = TextoSuave, fontSize = 12.sp
            )
        }
        if (state.estados.isEmpty()) {
            item {
                Tarjeta {
                    Text(
                        if (state.cargando) "Comprobando fuentes…"
                        else "Aún sin comprobación en esta sesión. Pulsa ↻ para medirlas.",
                        color = Ambar
                    )
                }
            }
        }
        items(state.estados) { e ->
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (e.ok) "●" else "●", color = if (e.ok) Verde else Rojo, fontSize = 18.sp)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(e.nombre, color = Texto, fontWeight = FontWeight.SemiBold)
                        Text(e.detalle, color = TextoSuave, fontSize = 12.sp)
                        Text(
                            "Cobertura: ${e.cobertura}" +
                                if (e.latenciaMs > 0) " · latencia ${e.latenciaMs} ms" else "" +
                                " · comprobado ${antigüedad(e.comprobadoEn, System.currentTimeMillis())}",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                    Chip(if (e.ok) "ACTIVO" else "ERROR", if (e.ok) Verde else Rojo)
                }
            }
        }
        item {
            Tarjeta {
                Text("Atribución y límites", color = Texto, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "• Kraken: API pública sin clave, precios y velas horarias de BTC, ETH, XRP, XLM y HBAR.\n" +
                        "• Yahoo Finance: endpoint público de gráficos sin clave; puede limitar peticiones (HTTP 429). " +
                        "Oro, plata y petróleo son futuros COMEX/NYMEX.\n" +
                        "• RSS de medios (Cointelegraph, Decrypt, The Block, CoinDesk, BBC, " +
                        "El Economista, El País, Investing.com, The Guardian, TechCrunch, " +
                        "Ars Technica): titulares y resumen breve con enlace al original; " +
                        "el contenido pertenece a cada medio.\n" +
                        "• Fuentes primarias oficiales: Reserva Federal, BCE, SEC y CFTC " +
                        "(comunicados públicos).\n" +
                        "• Descartados en la verificación del 2026-12-17: Binance (451), " +
                        "Stooq (404), Banxico (404), FMI (403), Yahoo RSS (404) y Forbes (404).",
                    color = TextoSuave, fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun PantallaAjustes(state: UiState, vm: CryptoViewModel) {
    val ajustes = state.ajustes
    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("MODO DE OPERACIÓN", color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            val modos = listOf(
                "LOCAL" to "En este dispositivo · activo en fase 3",
                "ONLINE" to "Proveedores API con tu clave · fase 6",
                "NUBE" to "Casa / Rentado · fases 6–7",
                "AUTOMÁTICO" to "Elige y muestra el motivo · fase 6"
            )
            modos.chunked(2).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    fila.forEach { (nombre, desc) ->
                        val activo = nombre == "LOCAL"
                        Card(
                            modifier = Modifier.weight(1f)
                                .border(1.dp, if (activo) Cian else Borde, RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Tarjeta)
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(nombre, color = if (activo) Cian else TextoSuave,
                                        fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    if (activo) {
                                        Spacer(Modifier.width(6.dp))
                                        Text("●", color = Verde, fontSize = 12.sp)
                                    }
                                }
                                Text(desc, color = TextoSuave, fontSize = 12.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            Text(
                "Online, Nube y Automático se muestran como llegarán, pero no funcionan todavía: " +
                    "no se finge ninguna conexión.",
                color = Ambar, fontSize = 12.sp
            )
        }
        item {
            Text("ACTIVOS PRIORITARIOS", color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("Se guardan en el teléfono y mandan en Inicio y Radar.", color = TextoSuave, fontSize = 12.sp)
        }
        items(ACTIVOS) { def ->
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${def.simbolo} · ${def.nombre}", color = Texto, fontWeight = FontWeight.SemiBold)
                        Text(def.categoria.etiqueta + " · " + def.fuente, color = TextoSuave, fontSize = 12.sp)
                    }
                    Switch(
                        checked = def.id in ajustes.activosActivos,
                        onCheckedChange = { encendido ->
                            val nuevos = if (encendido) ajustes.activosActivos + def.id
                                else ajustes.activosActivos - def.id
                            vm.guardarAjustes(ajustes.copy(activosActivos = nuevos))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Fondo, checkedTrackColor = Verde
                        )
                    )
                }
            }
        }
        item {
            Text("ALERTAS", color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Nivel mínimo que notifica", color = Texto, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NivelAlerta.entries.forEach { nivel ->
                    FilterChip(
                        selected = ajustes.nivelMinimoNotificacion == nivel.minimo,
                        onClick = {
                            vm.guardarAjustes(
                                ajustes.copy(nivelMinimoNotificacion = nivel.minimo)
                            )
                        },
                        label = { Text("${nivel.etiqueta} ${nivel.minimo}+") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Cian, selectedLabelColor = Fondo,
                            labelColor = TextoSuave
                        )
                    )
                }
            }
            Text(
                "Las alertas por debajo de ese nivel se guardan en la app sin avisar.",
                color = TextoSuave, fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Sonido de alertas", color = Texto, fontWeight = FontWeight.SemiBold)
                        Text("Tono de notificación del sistema por nivel", color = TextoSuave, fontSize = 12.sp)
                    }
                    Switch(
                        checked = ajustes.sonidoAlertas,
                        onCheckedChange = { vm.guardarAjustes(ajustes.copy(sonidoAlertas = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Fondo, checkedTrackColor = Verde
                        )
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Vibración de alertas", color = Texto, fontWeight = FontWeight.SemiBold)
                        Text("Patrón de vibración al notificar", color = TextoSuave, fontSize = 12.sp)
                    }
                    Switch(
                        checked = ajustes.vibracionAlertas,
                        onCheckedChange = { vm.guardarAjustes(ajustes.copy(vibracionAlertas = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Fondo, checkedTrackColor = Verde
                        )
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Enfriamiento por defecto de reglas nuevas", color = Texto, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(15, 30, 60, 240, 1440).forEach { min ->
                    FilterChip(
                        selected = ajustes.enfriamientoDefectoMin == min,
                        onClick = {
                            vm.guardarAjustes(ajustes.copy(enfriamientoDefectoMin = min))
                        },
                        label = {
                            Text(
                                when {
                                    min < 60 -> "$min min"
                                    min < 1440 -> "${min / 60} h"
                                    else -> "24 h"
                                }
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Cian, selectedLabelColor = Fondo,
                            labelColor = TextoSuave
                        )
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Tarjeta {
                Text("Vigilancia en segundo plano", color = Texto, fontWeight = FontWeight.SemiBold)
                Text(
                    "Con la app cerrada revisa cada 15 minutos si hay conexión (mínimo real " +
                        "de Android, sin despertar exacto). No es tiempo real ni 24/7: eso " +
                        "exige el servidor de la fase 7. Sin conexión no se dispara nada con " +
                        "datos viejos y el fallo queda registrado en Alertas → Historial.",
                    color = TextoSuave, fontSize = 12.sp
                )
            }
        }
        item {
            Text("INTERVALO DE ACTUALIZACIÓN", color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0 to "Manual", 5 to "5 min", 15 to "15 min", 30 to "30 min", 60 to "60 min")
                    .forEach { (min, etiqueta) ->
                        FilterChip(
                            selected = ajustes.intervaloMin == min,
                            onClick = { vm.guardarAjustes(ajustes.copy(intervaloMin = min)) },
                            label = { Text(etiqueta) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Cian, selectedLabelColor = Fondo,
                                labelColor = TextoSuave
                            )
                        )
                    }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "El intervalo actúa con la app abierta. Con la app cerrada, la vigilancia de " +
                    "alertas revisa cada 15 minutos con conexión. Al abrir, siempre se actualiza.",
                color = TextoSuave, fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))
            Tarjeta {
                Text("Versión 0.4.0-fase4", color = Texto, fontWeight = FontWeight.SemiBold)
                Text(
                    "Fase 4 de 10: intermercado y grafo con correlaciones " +
                        "calculadas y relaciones con evidencia. " +
                        "Sin datos de ejemplo, sin señales de compra o venta y sin claves guardadas.",
                    color = TextoSuave, fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun PantallaSecciones(irA: (Seccion) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "Las 16 secciones de la especificación. Las de las fases 1 a 4 ya funcionan con datos reales; " +
                    "las demás dicen en qué fase llegan, sin datos simulados.",
                color = TextoSuave, fontSize = 12.sp
            )
        }
        items(Seccion.entries.chunked(2)) { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                fila.forEach { s ->
                    Card(
                        modifier = Modifier.weight(1f).clickable { irA(s) }
                            .border(1.dp, Borde, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Tarjeta)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Icon(s.icono, s.titulo, tint = if (s.fase <= 2) Verde else Cian)
                            Spacer(Modifier.height(6.dp))
                            Text(s.titulo, color = Texto, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(
                                if (s.fase <= 2) "Funciona en fase ${s.fase}" else "Llega en fase ${s.fase}",
                                color = if (s.fase <= 2) Verde else Ambar, fontSize = 12.sp
                            )
                        }
                    }
                }
                if (fila.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun PantallaFase(seccion: Seccion, irInicio: () -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Tarjeta {
                Icon(seccion.icono, seccion.titulo, tint = Cian, modifier = Modifier.size(40.dp))
                Spacer(Modifier.height(10.dp))
                Text(seccion.titulo, color = Texto, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(Modifier.height(6.dp))
                Chip("LLEGA EN LA FASE ${seccion.fase}", Ambar)
                Spacer(Modifier.height(10.dp))
                Text(seccion.descripcion, color = TextoSuave, fontSize = 14.sp)
                Spacer(Modifier.height(10.dp))
                Text(
                    "Todavía no funciona y no se simula: sin datos de ejemplo ni botones decorativos. " +
                        "Cuando llegue su fase se construirá con datos reales y pruebas, como la fase 1.",
                    color = TextoSuave, fontSize = 13.sp
                )
            }
        }
        item {
            Button(
                onClick = irInicio,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Cian, contentColor = Fondo),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Volver a Inicio", fontWeight = FontWeight.Bold) }
        }
    }
}
