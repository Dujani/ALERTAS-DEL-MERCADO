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
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// Paleta tal cual las láminas aprobadas (diseno-aprobado/01-05):
// negro azulado profundo, cian, verde fosforescente, rojo solo
// bajada/miedo y ámbar para avisos. Nada de colores inventados.
// Diccionario cromático central medido de píxeles de las 53 imágenes
// aprobadas (inventario y método en docs/CLONACION-DISENO.md).
val Fondo = MotorDiseno.fondo
val Tarjeta = MotorDiseno.tarjeta
val Tarjeta2 = MotorDiseno.tarjeta2
val Borde = MotorDiseno.borde
val Cian = MotorDiseno.cian
val Verde = MotorDiseno.verde
val Rojo = MotorDiseno.rojo
val Ambar = MotorDiseno.ambar
val Texto = MotorDiseno.texto
val TextoSuave = MotorDiseno.textoSuave

enum class Seccion(val titulo: String, val icono: ImageVector, val fase: Int, val descripcion: String, val subtitulo: String = "Inteligencia de mercado") {
    INICIO("Inicio", Icons.Filled.Home, 1, "Centro de control con termómetro de mercado y activos clave."),
    RADAR("Radar mundial", Icons.Filled.Radar, 1, "Radar y mapa de calor desde variaciones reales de tus activos."),
    NOTICIAS("Noticias", Icons.Filled.Newspaper, 3, "Expedientes por acontecimiento con contraste entre fuentes y estado de verificación."),
    ALERTAS("Alertas", Icons.Filled.Notifications, 2, "Reglas por precio, porcentaje y volumen, con puntuación explicable y notificaciones."),
    OPORTUNIDADES("Oportunidades", Icons.Filled.TrendingUp, 8, "Hipótesis con evidencias a favor y en contra, confianza e invalidación."),
    RIESGOS("Anomalías", Icons.Filled.Shield, 5, "Puntuación Z, volatilidad y movimiento sin noticia localizada en todo el mercado."),
    INTERMERCADO("Intermercado", Icons.Filled.Hub, 4, "Grafo de relaciones con evidencia y correlaciones calculadas con datos reales."),
    IA("Análisis IA", Icons.Filled.Psychology, 6, "Escenarios alcista, bajista y neutral con IA Local, Online, Nube o Automática."),
    MERCADOS("Mercados", Icons.Filled.BarChart, 1, "Tabla real de precios con buscador, filtros y mini gráficos."),
    FLUJOS("Flujos y liquidez", Icons.Filled.SwapHoriz, 5, "Liquidez del libro, stablecoins, interés abierto y ballenas con dato público real."),
    CALENDARIO("Calendario macro", Icons.Filled.CalendarMonth, 5, "Eventos macro oficiales Fed, BCE y BEA con hora de México y cuenta atrás."),
    SIMULADOR("Simulador", Icons.Filled.Science, 8, "Impacto histórico simulado sin sesgos, comparando activos y escenarios."),
    HISTORIAL("Historial", Icons.Filled.History, 2, "Alertas pasadas con aciertos, falsos positivos y precisión medida."),
    EVALUACION("Evaluación", Icons.Filled.FactCheck, 9, "Aciertos y fallos medidos, calibración de confianza y aprendizaje medido."),
    INFORMES("Informes", Icons.Filled.Article, 8, "Informe diario, semanal y mensual exportable."),
    FUENTES("Fuentes", Icons.Filled.Source, 1, "Estado medido de cada proveedor: latencia, cobertura y último error."),
    VIGILANCIA("Vigilancia 24/7", Icons.Filled.Shield, 7, "Backend propio, notificaciones push y autodiagnóstico de fuentes.", "Monitoreo continuo de mercado"),
    CONSOLIDACION("Consolidación", Icons.Filled.Verified, 10, "Versión final, seguridad y rendimiento, manual y actualización desde repositorio."),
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
    val series: List<SerieActivo> = emptyList(),
    val miedoCodicia: MiedoCodicia? = null,
    val miedoError: Boolean = false,
    val wsConectado: Boolean = false,
    val cargandoPrecios: Boolean = false,
    val cargandoNoticias: Boolean = false,
    val cargandoSeries: Boolean = false,
    // Fase 5
    val anomalias: List<Anomalia> = emptyList(),
    val anomaliasHistorial: List<AnomaliaEntity> = emptyList(),
    val eventosMacro: List<EventoMacro> = emptyList(),
    val calendarioEn: Long = 0L,
    val cargandoCalendario: Boolean = false,
    val flujos: Red.ResultadoFlujos? = null,
    val flujosDesdeCache: Boolean = false,
    val cargandoFlujos: Boolean = false,
    // Fase 6: IA híbrida
    val iaAnalisis: AnalisisIA? = null,
    val iaHistorial: List<AnalisisIA> = emptyList(),
    val iaCargando: Boolean = false,
    val iaError: String? = null,
    val iaDecision: String? = null,
    val iaHayClave: Boolean = false,
    val iaClaveEnmascarada: String = "",
    // Fase 7: backend 24/7, push y autodiagnóstico
    val servidor: EstadoServidor? = null,
    val servidorError: String? = null,
    val servidorCargando: Boolean = false,
    val servidorMensaje: String? = null,
    val hayTokenServidor: Boolean = false,
    val alertasServidor: List<AlertaServidor> = emptyList(),
    val diagnosticos: List<DiagnosticoFuente> = emptyList(),
    val diagnosticoEn: Long = 0L,
    val diagnosticoCargando: Boolean = false,
    val fcmTokenRegistrado: Boolean = false,
    val fcmError: String? = null,
    // Fase 8: memoria histórica (escenarios/informes/simulaciones/investigación)
    val memoriaFase8: List<MemoriaFase8Entity> = emptyList(),
    // Fase 9: ajustes de aprendizaje medido
    val ajustesAprendizaje: List<AjusteAprendizajeEntity> = emptyList()
)

/** Solo captura CI con datos de ejemplo: sin red ni WebSocket. */
object ModoCaptura { var activo: Boolean = false }

class CryptoViewModel(app: Application) : AndroidViewModel(app) {
    private val appRef = app
    private val dao = CryptoDb.get(app).dao()
    private val ajustesRepo = AjustesRepo(app)
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            ajustesRepo.flujo.collect { a ->
                _state.update { it.copy(ajustes = a) }
            }
        }
        if (!ModoCaptura.activo) {
            iniciarWebSocket()
            refrescarTokenServidor()
            refrescarTokenFcm()
        }
        viewModelScope.launch {
            if (ModoCaptura.activo) return@launch
            try {
                _state.update {
                    it.copy(
                        alertasServidor = dao.alertasServidor()
                            .map { e -> e.aAlerta() }
                    )
                }
            } catch (_: Exception) {
            }
        }
        viewModelScope.launch { if (!ModoCaptura.activo) recargarAlertas() }
        viewModelScope.launch {
            if (!ModoCaptura.activo) cargarCache()
            if (!ModoCaptura.activo) actualizar()
            while (true) {
                val min = _state.value.ajustes.intervaloMin
                delay((if (min <= 0) 15 else min) * 60_000L)
                if (_state.value.ajustes.intervaloMin > 0) actualizar()
            }
        }
        // Las series históricas ya no bloquean el arranque: solo se
        // cargan de caché aquí y se descargan al abrir Intermercado.
        viewModelScope.launch {
            if (ModoCaptura.activo) return@launch
            try {
                val seriesCache = dao.series().map { it.aSerie() }
                if (seriesCache.isNotEmpty()) {
                    _state.update { it.copy(series = seriesCache) }
                }
            } catch (_: Exception) { /* sin caché de series */ }
        }
    }

    // WebSocket público de Kraken: tickers y velas de 1 min en tiempo
    // real para las 5 cripto iniciales; respaldo a sondeo si se cae.
    private var krakenWs: KrakenWs? = null
    private var ultimaPersistenciaWs = 0L

    private fun iniciarWebSocket() {
        krakenWs = KrakenWs(
            alTick = { tick ->
                _state.update { st ->
                    val anterior = st.quotes[tick.assetId] ?: return@update st
                    val velas = actualizarVelaEnCurso(
                        anterior.velas, tick.precio, tick.datoEn
                    )
                    st.copy(
                        quotes = st.quotes + (tick.assetId to anterior.copy(
                            precio = tick.precio,
                            variacion24h = tick.variacion24h,
                            serie = (anterior.serie + tick.precio).takeLast(96),
                            actualizadoEn = tick.datoEn,
                            datoEn = tick.datoEn,
                            velas = velas
                        )),
                        ultimaActualizacion = tick.datoEn,
                        desdeCache = false
                    )
                }
                persistirWsConFreno()
            },
            alVela = { assetId, vela ->
                _state.update { st ->
                    val anterior = st.quotes[assetId] ?: return@update st
                    st.copy(
                        quotes = st.quotes + (assetId to anterior.copy(
                            velas = fusionarVelaWs(anterior.velas, vela)
                        ))
                    )
                }
            },
            alEstado = { conectado ->
                _state.update { it.copy(wsConectado = conectado) }
            }
        ).also { it.iniciar() }
    }

    /** Guarda la caché WS como mucho cada 30 s (pintado instantáneo). */
    private fun persistirWsConFreno() {
        val ahora = System.currentTimeMillis()
        if (ahora - ultimaPersistenciaWs < 30_000L) return
        ultimaPersistenciaWs = ahora
        val quotes = _state.value.quotes.values.toList()
        viewModelScope.launch {
            try {
                dao.guardarQuotes(quotes.map { QuoteEntity.de(it) })
            } catch (_: Exception) { }
        }
    }

    override fun onCleared() {
        krakenWs?.detener()
        super.onCleared()
    }

    private suspend fun cargarCache() {
        // Primera pantalla desde caché de inmediato; la agrupación de
        // expedientes (pesada) va fuera del hilo principal.
        try {
            val q = dao.quotes().map { it.aQuote() }
            if (q.isNotEmpty()) {
                _state.update {
                    it.copy(
                        quotes = q.associateBy { x -> x.assetId },
                        ultimaActualizacion = q.maxOfOrNull { x -> x.actualizadoEn } ?: 0L,
                        desdeCache = true, cargando = false
                    )
                }
            }
            dao.miedoCodicia()?.let { guardado ->
                _state.update {
                    it.copy(miedoCodicia = guardado.aMiedoCodicia(), cargando = false)
                }
            }
            val eventosEnt = dao.eventosMacro()
            if (eventosEnt.isNotEmpty()) {
                _state.update {
                    it.copy(
                        eventosMacro = eventosEnt.map { e -> e.aEvento() },
                        calendarioEn = eventosEnt.maxOfOrNull { e ->
                            e.guardadoEn
                        } ?: 0L
                    )
                }
            }
            val historial = dao.anomaliasHistorial()
            if (historial.isNotEmpty()) {
                _state.update { it.copy(anomaliasHistorial = historial) }
            }
            val memoria8 = dao.memoriaFase8()
            if (memoria8.isNotEmpty()) {
                _state.update { it.copy(memoriaFase8 = memoria8) }
            }
            val ajustes9 = dao.ajustesAprendizaje()
            if (ajustes9.isNotEmpty()) {
                _state.update { it.copy(ajustesAprendizaje = ajustes9) }
            }
            val historialIA = dao.analisisIA().map { it.aAnalisis() }
            if (historialIA.isNotEmpty()) {
                _state.update {
                    it.copy(
                        iaHistorial = historialIA,
                        iaAnalisis = historialIA.first()
                    )
                }
            }
            refrescarEstadoClaveIA()
            dao.cacheFase5("flujos")?.let { cache ->
                decodificarFlujos(cache.texto, cache.obtenidoEn)?.let { flujos ->
                    _state.update {
                        it.copy(flujos = flujos, flujosDesdeCache = true)
                    }
                }
            }
            val n = dao.news().map { it.aNews() }
            if (n.isNotEmpty()) {
                val expedientes = withContext(Dispatchers.Default) {
                    agruparExpedientes(n, System.currentTimeMillis())
                }
                _state.update {
                    it.copy(news = n, expedientes = expedientes, cargando = false)
                }
                traducirPendientes()
            }
        } catch (_: Exception) { /* sin caché todavía */ }
    }

    private var actualizando = false

    fun actualizar() {
        if (ModoCaptura.activo || actualizando) return
        actualizando = true
        _state.update {
            it.copy(cargando = true, cargandoPrecios = true, cargandoNoticias = true, error = null)
        }
        viewModelScope.launch {
            try {
                val estados = java.util.Collections.synchronizedList(ArrayList<ProviderStatus>())
                val quotesFrescas = java.util.Collections.synchronizedList(ArrayList<Quote>())
                val r = Red.actualizar(
                    incluirNoticias = true,
                    seguidos = _state.value.ajustes.seguidosExtraDefs(),
                    alRecibirPrecios = { quotes, estado ->
                        // Pintar en cuanto responde cada fuente de precios.
                        estados.add(estado)
                        if (quotes.isNotEmpty()) {
                            quotesFrescas.addAll(quotes)
                            val ahora = System.currentTimeMillis()
                            _state.update { st ->
                                val mapa = st.quotes.toMutableMap()
                                quotes.forEach { mapa[it.assetId] = it }
                                st.copy(
                                    quotes = mapa,
                                    estados = estados.toList(),
                                    ultimaActualizacion = ahora,
                                    desdeCache = false
                                )
                            }
                            viewModelScope.launch {
                                try {
                                    dao.guardarQuotes(quotes.map { QuoteEntity.de(it) })
                                } catch (_: Exception) { }
                            }
                        } else {
                            _state.update { it.copy(estados = estados.toList()) }
                        }
                    },
                    alRecibirNoticias = { _, estado ->
                        estados.add(estado)
                        _state.update { it.copy(estados = estados.toList()) }
                    },
                    alRecibirMiedoCodicia = { indice, estado ->
                        estados.add(estado)
                        if (indice != null) {
                            _state.update {
                                it.copy(
                                    miedoCodicia = indice, miedoError = false,
                                    estados = estados.toList()
                                )
                            }
                            viewModelScope.launch {
                                try {
                                    dao.guardarMiedoCodicia(
                                        MiedoCodiciaEntity.de(indice)
                                    )
                                } catch (_: Exception) { }
                            }
                        } else {
                            _state.update {
                                it.copy(
                                    miedoError = true,
                                    estados = estados.toList()
                                )
                            }
                        }
                    }
                )
                _state.update { it.copy(cargandoPrecios = false, cargandoNoticias = false) }
                val ahora = System.currentTimeMillis()
                var news = _state.value.news
                if (r.news.isNotEmpty()) {
                    val conocidas = dao.news().associateBy { it.enlace }
                    val fusionadas = r.news.map { n ->
                        val previa = conocidas[n.enlace]
                        n.copy(
                            primeraVistaEn = previa?.primeraVistaEn
                                ?.takeIf { it > 0 } ?: ahora,
                            // Caché fase 19: si el titular no cambió,
                            // la traducción guardada se conserva.
                            tituloTraducido = if (previa?.titulo == n.titulo)
                                previa.tituloTraducido else "",
                            resumenTraducido = if (previa?.titulo == n.titulo)
                                previa.resumenTraducido else "",
                            idiomaDetectado = if (previa?.titulo == n.titulo)
                                previa.idiomaDetectado else "",
                            estadoTraduccion = when {
                                previa?.titulo != n.titulo -> "SIN_PROCESAR"
                                // Reintento en cada actualización.
                                previa.estadoTraduccion == "SIN_TRADUCIR" ->
                                    "SIN_PROCESAR"
                                else -> previa.estadoTraduccion
                            },
                            motivoTraduccion = if (previa?.titulo == n.titulo)
                                previa.motivoTraduccion else ""
                        )
                    }
                    dao.guardarNews(fusionadas.map { NewsEntity.de(it) })
                    dao.podarNews()
                    news = dao.news().map { it.aNews() }
                }
                val expedientes = withContext(Dispatchers.Default) {
                    agruparExpedientes(news, ahora)
                }
                val fallos = r.estados.filter { !it.ok }
                _state.update { st ->
                    st.copy(
                        news = news, expedientes = expedientes,
                        estados = r.estados + st.estados.filter { e ->
                            e.nombre.endsWith("histórico")
                        },
                        cargando = false,
                        desdeCache = r.quotes.isEmpty() && st.quotes.isNotEmpty(),
                        error = when {
                            r.quotes.isEmpty() && st.quotes.isEmpty() ->
                                "Sin conexión con las fuentes. Revisa tu internet y reintenta."
                            fallos.isNotEmpty() ->
                                "Algunas fuentes fallaron: ${fallos.joinToString { it.nombre }}. Se muestra lo demás y la caché."
                            else -> null
                        }
                    )
                }
                traducirPendientes()
                // Motores en segundo plano, ya con la pantalla pintada.
                launch(Dispatchers.Default) {
                    try {
                        if (r.news.isNotEmpty()) {
                            MotorNoticias.evaluar(appRef, expedientes)
                        }
                        if (r.quotes.isNotEmpty()) {
                            MotorAlertas.registrarSeguimientosVencidos(appRef, r.quotes)
                            MotorAlertas.evaluar(appRef, r.quotes, "app abierta")
                        }
                        recargarAlertas()
                        evaluarFase5()
                    } catch (_: Exception) { }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        cargando = false, cargandoPrecios = false, cargandoNoticias = false,
                        desdeCache = it.quotes.isNotEmpty(),
                        error = "No se pudo actualizar: ${e.message ?: "error de red"}. " +
                            if (it.quotes.isNotEmpty()) "Se muestra la última caché." else "Reintenta."
                    )
                }
            } finally {
                actualizando = false
            }
        }
    }

    // Fase 19: traducción automática en segundo plano. No bloquea la
    // pantalla: pinta el original y sustituye por el español en cuanto
    // ML Kit termina cada lote; la caché queda en Room.
    private var traduciendo = false

    fun traducirPendientes() {
        if (ModoCaptura.activo || traduciendo) return
        if (_state.value.news.none { it.estadoTraduccion == "SIN_PROCESAR" }) return
        traduciendo = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                var lote = 0
                while (true) {
                    // Solo SIN_PROCESAR: un SIN_TRADUCIR no se
                    // reintenta en bucle; espera al reintento manual
                    // o a la próxima actualización de noticias.
                    val pendientes = _state.value.news
                        .filter { it.estadoTraduccion == "SIN_PROCESAR" }
                    if (pendientes.isEmpty()) break
                    // Recientes primero; el resto sigue en el mismo pase.
                    val item = pendientes.first()
                    val traducido = MotorTraduccion.traducir(item)
                    try {
                        dao.guardarNews(listOf(NewsEntity.de(traducido)))
                    } catch (_: Exception) { }
                    val news = _state.value.news.map {
                        if (it.enlace == traducido.enlace) traducido else it
                    }
                    lote++
                    if (lote % 8 == 0 || pendientes.size == 1) {
                        val expedientes = withContext(Dispatchers.Default) {
                            agruparExpedientes(news, System.currentTimeMillis())
                        }
                        _state.update {
                            it.copy(news = news, expedientes = expedientes)
                        }
                    } else {
                        _state.update { it.copy(news = news) }
                    }
                }
            } catch (_: Exception) {
            } finally {
                traduciendo = false
            }
        }
    }

    /** Calendario macro traducido en segundo plano (fase 19). */
    private fun traducirCalendario() {
        if (ModoCaptura.activo) return
        viewModelScope.launch(Dispatchers.IO) {
            val traducidos = _state.value.eventosMacro.map { evento ->
                if (evento.tituloTraducido.isNotBlank()) evento else {
                    val t = MotorTraduccion.traducirSuelto(evento.titulo)
                    if (t == null) evento else evento.copy(
                        tituloTraducido = t.first,
                        detalleTraducido = MotorTraduccion
                            .traducirSuelto(evento.detalle)?.first ?: "",
                        idiomaDetectado = t.second
                    )
                }
            }
            _state.update { it.copy(eventosMacro = traducidos) }
        }
    }

    /** Vacía la caché de traducción (Ajustes) y vuelve a traducir. */
    fun vaciarCacheTraduccion() {
        MotorTraduccion.vaciarCache()
        viewModelScope.launch {
            try {
                val limpias = dao.news().map {
                    it.copy(tituloTraducido = "", resumenTraducido = "",
                        idiomaDetectado = "", estadoTraduccion = "SIN_PROCESAR",
                        motivoTraduccion = "")
                }
                dao.guardarNews(limpias)
                val news = limpias.map { it.aNews() }
                val expedientes = withContext(Dispatchers.Default) {
                    agruparExpedientes(news, System.currentTimeMillis())
                }
                _state.update { it.copy(news = news, expedientes = expedientes) }
                traducirPendientes()
            } catch (_: Exception) { }
        }
    }

    /** Reintento manual de un titular que quedó sin traducir. */
    fun reintentarTraduccion(enlace: String) {
        _state.update { st ->
            st.copy(news = st.news.map {
                if (it.enlace == enlace)
                    it.copy(estadoTraduccion = "SIN_PROCESAR", motivoTraduccion = "")
                else it
            })
        }
        traducirPendientes()
    }

    /** Series históricas solo cuando Intermercado las necesita. */
    /** Guarda en memoria histórica fase 8 y refresca el estado. */
    fun guardarMemoriaFase8(m: MemoriaFase8Entity) {
        viewModelScope.launch {
            try {
                dao.insertarMemoriaFase8(m)
                dao.podarMemoriaFase8()
                _state.update { it.copy(memoriaFase8 = dao.memoriaFase8()) }
            } catch (_: Exception) { }
        }
    }

    /** Fase 9: aplicar/descartar/revertir un ajuste declarado. */
    fun decidirAjusteAprendizaje(a: AjusteAprendizajeEntity) {
        viewModelScope.launch {
            try {
                dao.guardarAjusteAprendizaje(a)
                _state.update { it.copy(ajustesAprendizaje = dao.ajustesAprendizaje()) }
            } catch (_: Exception) { }
        }
    }

    fun asegurarSeries() {
        if (ModoCaptura.activo || _state.value.cargandoSeries) return
        val descargada = _state.value.series.maxOfOrNull { it.descargadaEn } ?: 0L
        if (_state.value.series.size >= ACTIVOS.size &&
            System.currentTimeMillis() - descargada < 6 * 3_600_000L
        ) return
        _state.update { it.copy(cargandoSeries = true) }
        viewModelScope.launch {
            try {
                val (series, estadosSeries) = MotorIntermercado.seriesVigentes(appRef)
                if (series.isNotEmpty()) {
                    _state.update { st ->
                        st.copy(
                            series = series,
                            estados = st.estados.filter { e ->
                                !e.nombre.endsWith("histórico")
                            } + estadosSeries
                        )
                    }
                    evaluarFase5()
                    launch(Dispatchers.Default) {
                        try {
                            val correlaciones = calcularCorrelaciones(
                                series, 30, System.currentTimeMillis()
                            )
                            MotorIntermercado.evaluarRupturas(appRef, correlaciones)
                        } catch (_: Exception) { }
                    }
                }
            } catch (_: Exception) { } finally {
                _state.update { it.copy(cargandoSeries = false) }
            }
        }
    }

    /** Sondeo de precio del activo abierto; actualiza también la lista. */
    suspend fun precioRapido(def: AssetDef): Quote? {
        val q = Red.precioRapido(def) ?: return null
        _state.update { st ->
            val anterior = st.quotes[def.id]
            val fusionada = q.copy(
                serie = if (q.serie.size >= 2) q.serie
                    else (anterior?.serie ?: emptyList()) + q.precio,
                variacion1h = q.variacion1h ?: anterior?.variacion1h,
                volumenRatio = q.volumenRatio ?: anterior?.volumenRatio,
                velas = actualizarVelaEnCurso(
                    if (q.velas.isNotEmpty()) q.velas
                    else anterior?.velas ?: emptyList(),
                    q.precio, System.currentTimeMillis()
                )
            )
            st.copy(
                quotes = st.quotes + (def.id to fusionada),
                ultimaActualizacion = System.currentTimeMillis(),
                desdeCache = false
            )
        }
        return _state.value.quotes[def.id]
    }

    suspend fun serieDetalle(def: AssetDef, rango: String): List<PuntoGrafico> =
        Red.serieDetalle(def, rango)

    suspend fun velasDetalle(def: AssetDef, rango: String): List<Vela> =
        Red.velasDetalle(def, rango)

    // ----- Mercado completo y ballenas (bajo demanda) -----
    suspend fun mercadoCripto(pagina: Int) = Red.mercadoCripto(pagina)
    suspend fun buscarCripto(texto: String) = Red.buscarCripto(texto)
    suspend fun mercadoTradicional(lista: String) = Red.mercadoTradicional(lista)
    suspend fun buscarTradicional(texto: String) = Red.buscarTradicional(texto)

    suspend fun preciosRapidos(defs: List<AssetDef>): Map<String, Quote> =
        Red.quotesSeguidos(defs, System.currentTimeMillis()).first
            .associateBy { it.assetId }

    // ----- Fase 5: anomalías, flujos y calendario -----
    private var evaluandoFase5 = false

    /** Recalcula anomalías con lo ya descargado y revisa recordatorios. */
    fun evaluarFase5() {
        if (evaluandoFase5) return
        evaluandoFase5 = true
        viewModelScope.launch {
            try {
                val st = _state.value
                if (st.series.isEmpty()) {
                    // Series de caché o descarga en segundo plano sin
                    // bloquear: la pantalla pinta lo guardado al instante.
                    val cache = try {
                        dao.series().map { it.aSerie() }
                    } catch (_: Exception) { emptyList() }
                    if (cache.isNotEmpty()) {
                        _state.update { it.copy(series = cache) }
                    } else {
                        asegurarSeries()
                    }
                }
                val ahora = System.currentTimeMillis()
                val anomalias = withContext(Dispatchers.Default) {
                    calcularAnomalias(
                        _state.value.series, _state.value.quotes,
                        _state.value.expedientes,
                        _state.value.ajustes.umbralZAnomalia, ahora,
                        ACTIVOS + _state.value.ajustes.seguidosExtraDefs()
                    )
                }
                _state.update { it.copy(anomalias = anomalias) }
                if (anomalias.isNotEmpty()) {
                    val ultima = dao.anomaliasHistorial()
                        .maxOfOrNull { it.detectadaEn } ?: 0L
                    if (ahora - ultima > 3_600_000L) {
                        dao.insertarAnomalias(anomalias.map { a ->
                            AnomaliaEntity(
                                assetId = a.assetId, simbolo = a.simbolo,
                                zRendimiento = a.zRendimiento,
                                variacion24h = a.variacion24h,
                                precio = a.precio, sinNoticia = a.sinNoticia,
                                explicacion = a.explicacion, detectadaEn = ahora
                            )
                        })
                        dao.podarAnomalias()
                        _state.update {
                            it.copy(anomaliasHistorial = dao.anomaliasHistorial())
                        }
                    }
                    val ajustes = _state.value.ajustes
                    if (ajustes.alertaAnomalias &&
                        ahora - ajustes.alertaAnomaliasUltimaEn > 6 * 3_600_000L
                    ) {
                        MotorFase5.notificarAnomalia(appRef, anomalias.first())
                        guardarAjustes(
                            ajustes.copy(alertaAnomaliasUltimaEn = ahora)
                        )
                    }
                }
                revisarRecordatoriosMacro()
            } catch (_: Exception) { } finally {
                evaluandoFase5 = false
            }
        }
    }

    private suspend fun revisarRecordatoriosMacro() {
        val ajustes = _state.value.ajustes
        if (!ajustes.recordatorioMacro) return
        var eventos = _state.value.eventosMacro
        if (eventos.isEmpty()) {
            cargarCalendario()
            eventos = _state.value.eventosMacro
        }
        val pendientes = eventosParaRecordar(
            eventos, System.currentTimeMillis(),
            ajustes.recordatorioMacroHoras, ajustes.macroAvisados
        )
        if (pendientes.isNotEmpty()) {
            MotorFase5.notificarEventoMacro(appRef, pendientes.first())
            guardarAjustes(
                ajustes.copy(
                    macroAvisados = (ajustes.macroAvisados +
                        pendientes.map { it.id }).toList().takeLast(50).toSet()
                )
            )
        }
    }

    fun cargarFlujos(parKraken: String, etiquetaPar: String) {
        if (_state.value.cargandoFlujos) return
        _state.update { it.copy(cargandoFlujos = true) }
        viewModelScope.launch {
            try {
                val resultado = Red.flujos(parKraken, etiquetaPar)
                if (resultado.profundidad != null ||
                    resultado.stablecoins != null
                ) {
                    _state.update { st ->
                        st.copy(
                            flujos = resultado, flujosDesdeCache = false,
                            estados = st.estados.filter { e ->
                                resultado.estados.none { it.nombre == e.nombre }
                            } + resultado.estados
                        )
                    }
                    try {
                        dao.guardarCacheFase5(
                            CacheFase5Entity(
                                "flujos", codificarFlujos(resultado),
                                resultado.obtenidoEn
                            )
                        )
                    } catch (_: Exception) { }
                } else {
                    _state.update { st ->
                        st.copy(
                            estados = st.estados.filter { e ->
                                resultado.estados.none { it.nombre == e.nombre }
                            } + resultado.estados
                        )
                    }
                }
            } catch (_: Exception) { } finally {
                _state.update { it.copy(cargandoFlujos = false) }
            }
        }
    }

    fun cargarCalendario() {
        if (ModoCaptura.activo || _state.value.cargandoCalendario) return
        val guardado = _state.value.calendarioEn
        if (_state.value.eventosMacro.isNotEmpty() &&
            System.currentTimeMillis() - guardado < 12 * 3_600_000L
        ) return
        _state.update { it.copy(cargandoCalendario = true) }
        viewModelScope.launch {
            try {
                val resultado = Red.calendarioMacro()
                if (resultado.eventos.isNotEmpty()) {
                    val ahora = System.currentTimeMillis()
                    dao.guardarEventosMacro(
                        resultado.eventos.map { EventoMacroEntity.de(it, ahora) }
                    )
                    _state.update { st ->
                        st.copy(
                            eventosMacro = dao.eventosMacro().map { it.aEvento() },
                            calendarioEn = ahora,
                            estados = st.estados.filter { e ->
                                resultado.estados.none { it.nombre == e.nombre }
                            } + resultado.estados
                        )
                    }
                    revisarRecordatoriosMacro()
                    traducirCalendario()
                } else {
                    _state.update { st ->
                        st.copy(
                            estados = st.estados.filter { e ->
                                resultado.estados.none { it.nombre == e.nombre }
                            } + resultado.estados
                        )
                    }
                }
            } catch (_: Exception) { } finally {
                _state.update { it.copy(cargandoCalendario = false) }
            }
        }
    }

    suspend fun cargarBallenas(
        precios: Map<String, Double>, umbralUsd: Double
    ): Red.ResultadoBallenas {
        val resultado = Red.ballenas(precios, umbralUsd)
        _state.update { st ->
            st.copy(
                estados = st.estados.filter { e ->
                    resultado.estados.none { it.nombre == e.nombre }
                } + resultado.estados
            )
        }
        // Alerta opcional con enfriamiento de 1 hora, apagada por defecto.
        val ajustes = _state.value.ajustes
        val ahora = System.currentTimeMillis()
        if (ajustes.alertaBallenas &&
            ahora - ajustes.alertaBallenasUltimaEn > 3_600_000L
        ) {
            val grande = resultado.movimientos.firstOrNull {
                superaUmbral(it, ajustes.umbralBallenasUsd,
                    ajustes.umbralMonedasDe(it.assetId))
            }
            if (grande != null) {
                MotorBallenas.notificar(appRef, grande)
                guardarAjustes(ajustes.copy(alertaBallenasUltimaEn = ahora))
            }
        }
        return resultado
    }

    /** Seguir/dejar de seguir cualquier activo del mercado completo. */
    fun alternarSeguido(def: AssetDef) {
        val ajustes = _state.value.ajustes
        val codificado = codificarSeguido(def)
        val yaSeguido = ajustes.seguidosExtraDefs().any { it.id == def.id }
        val nuevos = if (yaSeguido) {
            ajustes.seguidosExtra.filter {
                decodificarSeguido(it)?.id != def.id
            }.toSet()
        } else {
            ajustes.seguidosExtra + codificado
        }
        guardarAjustes(ajustes.copy(seguidosExtra = nuevos))
        if (!yaSeguido) {
            // Precio inmediato del recién seguido, sin esperar al ciclo.
            viewModelScope.launch {
                try {
                    val (quotes, _) = Red.quotesSeguidos(
                        listOf(def), System.currentTimeMillis()
                    ) { qs, _ ->
                        _state.update { st ->
                            val mapa = st.quotes.toMutableMap()
                            qs.forEach { mapa[it.assetId] = it }
                            st.copy(quotes = mapa)
                        }
                    }
                    if (quotes.isNotEmpty()) {
                        dao.guardarQuotes(quotes.map { QuoteEntity.de(it) })
                    }
                } catch (_: Exception) { }
            }
        }
    }

    // ----- Fase 6: IA híbrida Local/Online/Nube/Automático -----

    fun refrescarEstadoClaveIA() {
        val clave = try {
            BovedaClaveIA.leer(appRef)
        } catch (_: Exception) {
            null
        }
        _state.update {
            it.copy(
                iaHayClave = clave != null,
                iaClaveEnmascarada = clave?.let { c -> enmascararClave(c) } ?: ""
            )
        }
    }

    fun guardarClaveIA(clave: String) {
        BovedaClaveIA.guardar(appRef, clave.trim())
        refrescarEstadoClaveIA()
    }

    fun borrarClaveIA() {
        BovedaClaveIA.borrar(appRef)
        refrescarEstadoClaveIA()
    }

    private fun hayConexion(): Boolean = try {
        val cm = appRef.getSystemService(
            android.content.Context.CONNECTIVITY_SERVICE
        ) as android.net.ConnectivityManager
        cm.getNetworkCapabilities(cm.activeNetwork)
            ?.hasCapability(
                android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET
            ) == true
    } catch (_: Exception) {
        false
    }

    /** Reúne el contexto real del activo; nada se inventa. */
    suspend fun contextoIA(def: AssetDef): ContextoIA {
        val ahora = System.currentTimeMillis()
        val st = _state.value
        var quote = st.quotes[def.id]
        if (quote == null || ahora - quote.datoEn > 5 * 60_000L) {
            quote = try {
                precioRapido(def) ?: quote
            } catch (_: Exception) {
                quote
            }
        }
        val serieGuardada = st.series.firstOrNull { it.assetId == def.id }
        var cierres = serieGuardada?.puntos?.map { it.cierre }.orEmpty()
        var fuenteSerie = serieGuardada?.fuente ?: def.fuente
        var serieEn = serieGuardada?.descargadaEn ?: 0L
        if (cierres.size < 60) {
            val velas = try {
                velasDetalle(def, "1A")
            } catch (_: Exception) {
                emptyList()
            }
            if (velas.size > cierres.size) {
                cierres = velas.map { it.cierre }
                fuenteSerie = def.fuente + " (velas)"
                serieEn = velas.lastOrNull()?.tiempoEn ?: ahora
            }
        }
        if (cierres.isEmpty() && quote != null && quote.serie.isNotEmpty()) {
            cierres = quote.serie
            fuenteSerie = quote.fuente
            serieEn = quote.datoEn
        }
        val correlaciones = if (st.series.size >= 2) {
            try {
                withContext(Dispatchers.Default) {
                    calcularCorrelaciones(st.series, 30, ahora)
                        .filter { it.a == def.id || it.b == def.id }
                }
            } catch (_: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
        val ballenasResumen = if (def.categoria == Categoria.CRIPTO) {
            try {
                val precios = _state.value.quotes.mapValues { it.value.precio }
                val resultado = cargarBallenas(
                    precios, _state.value.ajustes.umbralBallenasUsd
                )
                val delActivo = resultado.movimientos
                    .filter { it.assetId == def.id }.take(3)
                if (delActivo.isEmpty()) {
                    "Sin movimientos sobre el umbral en la última " +
                        "consulta a las fuentes públicas."
                } else {
                    delActivo.joinToString(" ") { m ->
                        "${m.tipo.etiqueta}: ${m.cantidad} ${def.simbolo} " +
                            "(${formatoUsdGrande(m.valorUsd)}), " +
                            antigüedad(m.horaEn, ahora) + "."
                    }
                }
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
        val simbolos = (ACTIVOS + st.ajustes.seguidosExtraDefs())
            .associate { it.id to it.simbolo }
        return ContextoIA(
            def = def, quote = quote, cierres = cierres,
            fuenteSerie = fuenteSerie, serieEn = serieEn,
            anomalia = st.anomalias.firstOrNull { it.assetId == def.id },
            correlaciones = correlaciones, simbolos = simbolos,
            expedientes = st.expedientes,
            eventosProximos = st.eventosMacro,
            miedoCodicia = st.miedoCodicia,
            ballenasResumen = ballenasResumen, ahoraMs = ahora
        )
    }

    data class PreparacionIA(
        val contexto: ContextoIA,
        val local: AnalisisIA,
        val modoResuelto: ModoIA,
        val decision: String?,
        val prompt: String,
        val destino: String,
        val costeEstimado: Double?,
        val tokensEstimados: Int
    )

    /**
     * Prepara el análisis sin enviar nada: contexto, motor local, modo
     * resuelto, prompt exacto, destino y coste estimado para la vista
     * previa y el consentimiento.
     */
    suspend fun prepararIA(def: AssetDef): PreparacionIA {
        val ctx = contextoIA(def)
        val local = withContext(Dispatchers.Default) { analizarLocal(ctx) }
        val ajustes = _state.value.ajustes
        val modoElegido = ModoIA.entries.firstOrNull {
            it.name == ajustes.modoIA
        } ?: ModoIA.AUTOMATICO
        val proveedor = ProveedorIA.entries.firstOrNull {
            it.name == ajustes.proveedorIA
        } ?: ProveedorIA.OPENAI
        val modelo = ajustes.modeloIA.ifBlank { proveedor.modeloDefecto }
        val prompt = construirPrompt(ctx, local)
        val tokens = estimarTokens(prompt)
        val estimado = costeEstimadoUsd(proveedor, tokens)
        val gasto = gastoVigente(
            ajustes.gastoIAUsd, ajustes.gastoIAMes, ctx.ahoraMs
        )
        var decision: String? = null
        val modoResuelto = if (modoElegido == ModoIA.AUTOMATICO) {
            val d = enrutarAutomatico(
                hayConexion = hayConexion(),
                tieneClaveOnline = _state.value.iaHayClave,
                tieneServidorNube = ajustes.endpointNube.isNotBlank(),
                gastoMes = gasto, limiteGasto = ajustes.limiteGastoIAUsd,
                costeEstimado = estimado,
                complejidadAlta = ctx.expedientes.count {
                    def.id in it.activos
                } >= 4 || ctx.anomalia != null
            )
            decision = d.motivo
            d.modo
        } else {
            modoElegido
        }
        val destino = destinoEnvio(
            modoResuelto, proveedor,
            if (modoResuelto == ModoIA.NUBE) {
                ajustes.modeloNube.ifBlank { "modelo del servidor" }
            } else {
                modelo
            },
            if (modoResuelto == ModoIA.NUBE) ajustes.endpointNube
            else ajustes.endpointCompatible
        )
        return PreparacionIA(
            ctx, local, modoResuelto, decision, prompt, destino,
            if (modoResuelto == ModoIA.NUBE) null else estimado, tokens
        )
    }

    /**
     * Ejecuta la preparación ya consentida. Local no envía nada. Online
     * y Nube exigen clave/servidor y respetan el límite de gasto.
     */
    suspend fun ejecutarIA(prep: PreparacionIA): AnalisisIA {
        val ajustes = _state.value.ajustes
        val ahora = System.currentTimeMillis()
        val resultado = when (prep.modoResuelto) {
            ModoIA.LOCAL, ModoIA.AUTOMATICO -> prep.local
            ModoIA.ONLINE -> {
                val proveedor = ProveedorIA.entries.firstOrNull {
                    it.name == ajustes.proveedorIA
                } ?: ProveedorIA.OPENAI
                val modelo = ajustes.modeloIA.ifBlank {
                    proveedor.modeloDefecto
                }
                if (modelo.isBlank()) {
                    throw IllegalStateException(
                        "Falta el modelo del proveedor compatible."
                    )
                }
                if (proveedor == ProveedorIA.COMPATIBLE &&
                    ajustes.endpointCompatible.isBlank()
                ) {
                    throw IllegalStateException(
                        "Falta el endpoint del proveedor compatible."
                    )
                }
                val clave = BovedaClaveIA.leer(appRef)
                    ?: throw IllegalStateException(
                        "No hay clave guardada. El modo Local sigue " +
                            "funcionando sin clave."
                    )
                val gasto = gastoVigente(
                    ajustes.gastoIAUsd, ajustes.gastoIAMes, ahora
                )
                if (!puedeGastar(
                        gasto, ajustes.limiteGastoIAUsd, prep.costeEstimado
                    )
                ) {
                    throw IllegalStateException(
                        "El coste estimado supera tu límite mensual de " +
                            "gasto IA. Sube el límite o usa el modo Local."
                    )
                }
                val respuesta = RedIA.analizarOnline(
                    proveedor, modelo, ajustes.endpointCompatible,
                    clave, prep.prompt
                )
                val coste = costeRealUsd(
                    proveedor, respuesta.tokensEntrada,
                    respuesta.tokensSalida
                )
                registrarGastoIA(
                    coste ?: 0.0, respuesta.tokensEntrada,
                    respuesta.tokensSalida, ahora
                )
                fusionarRemoto(
                    prep.local, respuesta, ModoIA.ONLINE,
                    proveedor.nombre, modelo, coste, ahora
                )
            }
            ModoIA.NUBE -> {
                if (ajustes.endpointNube.isBlank()) {
                    throw IllegalStateException(
                        "Falta el endpoint de tu servidor Casa/Rentado."
                    )
                }
                val modelo = ajustes.modeloNube.ifBlank { "default" }
                val clave = BovedaClaveIA.leer(appRef) ?: ""
                val respuesta = RedIA.analizarNube(
                    ajustes.endpointNube, modelo, clave, prep.prompt
                )
                registrarGastoIA(
                    0.0, respuesta.tokensEntrada, respuesta.tokensSalida,
                    ahora
                )
                fusionarRemoto(
                    prep.local, respuesta, ModoIA.NUBE,
                    "Servidor propio (Casa/Rentado)", modelo, null, ahora
                )
            }
        }
        try {
            dao.insertarAnalisisIA(AnalisisIAEntity.de(resultado))
            dao.podarAnalisisIA()
        } catch (_: Exception) { }
        _state.update { st ->
            st.copy(
                iaAnalisis = resultado,
                iaHistorial = (listOf(resultado) + st.iaHistorial).take(50),
                iaDecision = prep.decision, iaError = null
            )
        }
        return resultado
    }

    private fun registrarGastoIA(
        coste: Double, tokensEntrada: Int, tokensSalida: Int, ahora: Long
    ) {
        val ajustes = _state.value.ajustes
        val mismoMes = ajustes.gastoIAMes == claveMes(ahora)
        guardarAjustes(
            ajustes.copy(
                gastoIAUsd = (if (mismoMes) ajustes.gastoIAUsd else 0.0) +
                    coste,
                gastoIAMes = claveMes(ahora),
                tokensIAEntradaMes =
                    (if (mismoMes) ajustes.tokensIAEntradaMes else 0) +
                        tokensEntrada,
                tokensIASalidaMes =
                    (if (mismoMes) ajustes.tokensIASalidaMes else 0) +
                        tokensSalida
            )
        )
    }

    // ----- Fase 7: backend 24/7, push y autodiagnóstico -----

    fun refrescarTokenServidor() {
        val hay = try {
            BovedaTokenServidor.leer(appRef) != null
        } catch (_: Exception) {
            false
        }
        _state.update { it.copy(hayTokenServidor = hay) }
    }

    fun guardarTokenServidor(token: String) {
        if (token.isNotBlank()) BovedaTokenServidor.guardar(appRef, token.trim())
        refrescarTokenServidor()
    }

    fun borrarTokenServidor() {
        BovedaTokenServidor.borrar(appRef)
        refrescarTokenServidor()
    }

    private fun tokenServidor(): String =
        try {
            BovedaTokenServidor.leer(appRef) ?: ""
        } catch (_: Exception) {
            ""
        }

    fun comprobarServidor() {
        val url = _state.value.ajustes.urlServidor.trim()
        val errorUrl = validarUrlServidor(url)
        if (errorUrl != null) {
            _state.update {
                it.copy(servidorError = errorUrl, servidor = null)
            }
            return
        }
        _state.update { it.copy(servidorCargando = true, servidorError = null) }
        viewModelScope.launch {
            try {
                val estado = RedServidor.estado(url, tokenServidor())
                val alertas = try {
                    RedServidor.alertas(url, tokenServidor())
                } catch (_: Exception) {
                    _state.value.alertasServidor
                }
                dao.guardarAlertasServidor(alertas.map {
                    AlertaServidorEntity.de(it)
                })
                _state.update {
                    it.copy(
                        servidor = estado, servidorCargando = false,
                        alertasServidor = alertas
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        servidorCargando = false, servidor = null,
                        servidorError = "Sin conexión con tu servidor: " +
                            (e.message ?: "error de red")
                    )
                }
            }
        }
    }

    /** Vista previa exacta de lo que se enviaría al sincronizar. */
    fun vistaPreviaSincronizacion(): String {
        val st = _state.value
        val payload = payloadSincronizacion(
            st.reglas, st.ajustes.seguidosExtraDefs(),
            "redmagic-dujani", PushFcm.tokenLocal(appRef)
        )
        return resumenPayload(payload)
    }

    fun sincronizarServidor() {
        val st = _state.value
        val url = st.ajustes.urlServidor.trim()
        val errorUrl = validarUrlServidor(url)
        if (errorUrl != null) {
            _state.update { it.copy(servidorError = errorUrl) }
            return
        }
        if (st.ajustes.consentimientoServidor != url) {
            _state.update {
                it.copy(
                    servidorError = "Primero revisa la vista previa y " +
                        "autoriza el envío a esta URL exacta."
                )
            }
            return
        }
        _state.update { it.copy(servidorCargando = true, servidorError = null) }
        viewModelScope.launch {
            try {
                val tokenFcm = PushFcm.tokenActual() ?: PushFcm.tokenLocal(appRef)
                val payload = payloadSincronizacion(
                    st.reglas, st.ajustes.seguidosExtraDefs(),
                    "redmagic-dujani", tokenFcm
                )
                val mensaje = RedServidor.sincronizar(
                    url, tokenServidor(), payload
                )
                guardarAjustes(
                    _state.value.ajustes.copy(
                        ultimaSincronizacionEn = System.currentTimeMillis(),
                        vigilanciaServidorActiva = true
                    )
                )
                _state.update {
                    it.copy(servidorCargando = false, servidorMensaje = mensaje)
                }
                comprobarServidor()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        servidorCargando = false,
                        servidorError = e.message ?: "Error al sincronizar"
                    )
                }
            }
        }
    }

    fun confirmarAlertaServidor(id: String) {
        val url = _state.value.ajustes.urlServidor.trim()
        viewModelScope.launch {
            try {
                RedServidor.confirmarAlerta(url, tokenServidor(), id)
            } catch (_: Exception) {
                // Queda confirmada localmente; el servidor se entera al
                // sincronizar de nuevo.
            }
            val nuevas = _state.value.alertasServidor.map {
                if (it.id == id) it.copy(confirmada = true) else it
            }
            dao.guardarAlertasServidor(nuevas.map {
                AlertaServidorEntity.de(it)
            })
            _state.update { it.copy(alertasServidor = nuevas) }
        }
    }

    fun ejecutarTareaServidor(nombre: String) {
        val url = _state.value.ajustes.urlServidor.trim()
        if (validarUrlServidor(url) != null) return
        _state.update { it.copy(servidorCargando = true) }
        viewModelScope.launch {
            try {
                val detalle = RedServidor.ejecutarTarea(
                    url, tokenServidor(), nombre
                )
                _state.update {
                    it.copy(servidorCargando = false, servidorMensaje = detalle)
                }
                comprobarServidor()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        servidorCargando = false,
                        servidorError = e.message ?: "Error en la tarea"
                    )
                }
            }
        }
    }

    fun refrescarTokenFcm() {
        viewModelScope.launch {
            val token = PushFcm.tokenActual()
            if (token != null) {
                PushFcm.guardarTokenLocal(appRef, token)
                _state.update {
                    it.copy(fcmTokenRegistrado = true, fcmError = null)
                }
            } else {
                _state.update {
                    it.copy(
                        fcmTokenRegistrado =
                            PushFcm.tokenLocal(appRef) != null,
                        fcmError = "Sin token FCM: falta el proyecto " +
                            "Firebase de Dujani (google-services.json). " +
                            "El push real no está activo; se usa " +
                            "WorkManager local."
                    )
                }
            }
        }
    }

    /** Mide cada fuente de verdad: latencia, éxito o error real. */
    fun ejecutarDiagnostico() {
        if (_state.value.diagnosticoCargando) return
        _state.update { it.copy(diagnosticoCargando = true) }
        viewModelScope.launch {
            val ahora = System.currentTimeMillis()
            val lista = mutableListOf<DiagnosticoFuente>()
            // Fuentes de la última actualización real.
            _state.value.estados.forEach { e ->
                lista += clasificarFuente(e, ahora)
            }
            // Servidor propio, si está configurado.
            val url = _state.value.ajustes.urlServidor.trim()
            if (url.isNotBlank() && validarUrlServidor(url) == null) {
                try {
                    val estado = RedServidor.estado(url, tokenServidor())
                    lista += DiagnosticoFuente(
                        "Servidor propio (Casa/Rentado)",
                        "Backend ${estado.version}, base de datos " +
                            if (estado.baseDatosOk) "correcta"
                            else "con error",
                        if (estado.latenciaMs > 1500) "DEGRADADA"
                        else "OPERATIVA",
                        estado.latenciaMs,
                        System.currentTimeMillis(), null
                    )
                    estado.fuentes.forEach { f ->
                        lista += clasificarFuente(
                            f, System.currentTimeMillis()
                        ).copy(nombre = "Servidor · ${f.nombre}")
                    }
                } catch (e: Exception) {
                    lista += DiagnosticoFuente(
                        "Servidor propio (Casa/Rentado)",
                        e.message ?: "sin conexión", "CON ERRORES", 0,
                        System.currentTimeMillis(),
                        e.message ?: "sin conexión"
                    )
                }
            } else {
                lista += DiagnosticoFuente(
                    "Servidor propio (Casa/Rentado)",
                    "Sin servidor conectado: no hay vigilancia 24/7 " +
                        "real con la app cerrada.",
                    "SIN COMPROBAR", 0, ahora, null
                )
            }
            // Base de datos local: consulta real cronometrada.
            val inicioDb = System.currentTimeMillis()
            val filasDb = try {
                dao.alertas().size + dao.reglas().size
            } catch (_: Exception) {
                -1
            }
            val msDb = System.currentTimeMillis() - inicioDb
            lista += DiagnosticoFuente(
                "Base de datos local (Room)",
                if (filasDb >= 0) "Consulta correcta ($filasDb filas " +
                    "de reglas y alertas)" else "Error al consultar",
                if (filasDb >= 0) "OPERATIVA" else "CON ERRORES",
                msDb, System.currentTimeMillis(),
                if (filasDb >= 0) null else "Error al consultar"
            )
            val notifOk = androidx.core.app.NotificationManagerCompat
                .from(appRef).areNotificationsEnabled()
            lista += DiagnosticoFuente(
                "Notificaciones",
                if (notifOk) "Permiso concedido"
                else "Permiso denegado: las alertas no se verán " +
                    "fuera de la app",
                if (notifOk) "OPERATIVA" else "DEGRADADA",
                0, ahora, if (notifOk) null else "Permiso denegado"
            )
            val pm = appRef.getSystemService(
                android.content.Context.POWER_SERVICE
            ) as android.os.PowerManager
            val sinRestriccion = pm.isIgnoringBatteryOptimizations(
                appRef.packageName
            )
            lista += DiagnosticoFuente(
                "Batería (segundo plano)",
                if (sinRestriccion) "Sin restricción de batería"
                else "El sistema puede retrasar WorkManager",
                if (sinRestriccion) "OPERATIVA" else "DEGRADADA",
                0, ahora,
                if (sinRestriccion) null else "Optimización activa"
            )
            lista += DiagnosticoFuente(
                "Conexión a Internet",
                if (hayConexion()) "Red disponible" else "Sin red",
                if (hayConexion()) "OPERATIVA" else "CON ERRORES",
                0, ahora, if (hayConexion()) null else "Sin red"
            )
            try {
                dao.insertarDiagnosticos(lista.map {
                    DiagnosticoEntity(
                        fuente = it.nombre, estado = it.estado,
                        latenciaMs = it.latenciaMs, detalle = it.detalle,
                        comprobadoEn = it.comprobadoEn
                    )
                })
                dao.podarDiagnosticos()
            } catch (_: Exception) {
            }
            _state.update {
                it.copy(
                    diagnosticos = lista,
                    diagnosticoEn = System.currentTimeMillis(),
                    diagnosticoCargando = false
                )
            }
        }
    }

    fun guardarAjustes(a: Ajustes) {
        _state.update { it.copy(ajustes = a) }
        viewModelScope.launch { ajustesRepo.guardar(a) }
    }

    private suspend fun recargarAlertas() {
        try {
            _state.update { st -> st.copy(
                reglasNoticias = dao.reglasNoticias().map { it.aRegla() },
                reglas = dao.reglas().map { it.aRegla() },
                alertas = deduplicarAlertas(dao.alertas()),
                seguimientos = dao.seguimientos(),
                evaluaciones = dao.evaluaciones()
            ) }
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
    private var pestanaInicial by mutableStateOf<String?>(null)
    private var ejemploInicial by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pantallaCompleta()
        alertaInicialId = intent?.getLongExtra(EXTRA_ALERTA_ID, -1L)?.takeIf { it > 0 }
        expedienteInicialId = intent?.getStringExtra(EXTRA_EXPEDIENTE_ID)
        seccionInicial = intent?.getStringExtra(EXTRA_SECCION)
        pestanaInicial = intent?.getStringExtra("pestana")
        ejemploInicial = intent?.getBooleanExtra("ejemplo", false) == true
        ModoCaptura.activo = ejemploInicial
        MotorAlertas.programarPeriodico(this)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Cian, secondary = Verde, background = Fondo,
                    surface = Tarjeta, onBackground = Texto, onSurface = Texto,
                    surfaceVariant = Tarjeta2, outline = Borde,
                    error = Rojo, tertiary = Ambar
                ),
                shapes = androidx.compose.material3.Shapes(
                    small = RoundedCornerShape(10.dp),
                    medium = RoundedCornerShape(14.dp),
                    large = RoundedCornerShape(18.dp)
                )
            ) {
                App(
                    alertaInicialId = alertaInicialId,
                    expedienteInicialId = expedienteInicialId,
                    seccionInicial = seccionInicial,
                    pestanaInicial = pestanaInicial,
                    ejemploInicial = ejemploInicial
                )
            }
        }
    }

    /** Pantalla completa: oculta barras del sistema; deslizar desde
     *  el borde las muestra un momento (comportamiento transitorio). */
    private fun pantallaCompleta() {
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
        val controlador = androidx.core.view.WindowInsetsControllerCompat(
            window, window.decorView
        )
        controlador.hide(
            androidx.core.view.WindowInsetsCompat.Type.systemBars()
        )
        controlador.systemBarsBehavior =
            androidx.core.view.WindowInsetsControllerCompat
                .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) pantallaCompleta()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        alertaInicialId = intent.getLongExtra(EXTRA_ALERTA_ID, -1L).takeIf { it > 0 }
        expedienteInicialId = intent.getStringExtra(EXTRA_EXPEDIENTE_ID)
        seccionInicial = intent.getStringExtra(EXTRA_SECCION)
            ?: intent.getStringExtra("seccion")
        pestanaInicial = intent.getStringExtra("pestana")
        ejemploInicial = intent.getBooleanExtra("ejemplo", false)
        ModoCaptura.activo = ejemploInicial
    }
}

/**
 * Datos de ejemplo deterministas SOLO para la captura de comparación
 * en CI (extra "ejemplo"=true). En uso real nunca se activa: la app
 * muestra datos reales o aviso honesto.
 */
fun estadoEjemploCaptura(base: UiState = UiState()): UiState {
    // Fase 30: reloj fijo de maqueta, solo captura CI.
    val ahora = AHORA_CAPTURA_30
    val quotes = ACTIVOS.mapIndexed { idx, activo ->
        val precioBase = when (activo.simbolo) { "BTC" -> 97842.0; "ETH" -> 3842.0; "SOL" -> 214.0; "XRP" -> 2.41; else -> 100.0 * (idx + 1) }
        // Fase 18: trayectoria de la maqueta terminando en el precio
        // exacto de la referencia (BTC 97.842, ETH 3.842, SOL 214).
        val deriva = when (activo.simbolo) {
            "BTC" -> 0.976; "ETH" -> 0.955; "SOL" -> 1.035; "XRP" -> 0.960
            else -> 0.99
        }
        val serie = (0 until 36).map { i ->
            val f = i / 35.0
            val base = deriva + (1.0 - deriva) * f
            val onda = 1 + 0.011 * kotlin.math.sin(i / 2.4 + idx) * (1 - f)
            if (i == 35) precioBase else precioBase * base * onda
        }
        val velas = (0 until 35).map { i ->
            val apertura = serie[i]
            val cierre = serie[i + 1]
            Vela(ahora - (35 - i) * 1_800_000L, apertura,
                maxOf(apertura, cierre) * 1.0022,
                minOf(apertura, cierre) * 0.9978, cierre)
        }
        activo.id to Quote(
            activo.id, precioBase, when (activo.simbolo) { "BTC" -> 12.47; "ETH" -> 8.32; "SOL" -> -3.18; "XRP" -> 5.67; else -> if (idx % 3 == 0) -1.8 else 2.4 },
            serie, "Ejemplo captura CI", ahora,
            variacion1h = if (activo.simbolo == "BTC") 1.33 else 0.6,
            volumenRatio = 1.186, velas = velas
        )
    }.toMap()
    val series = ACTIVOS.mapIndexed { idx, activo ->
        val basePrecio = 100.0 * (idx + 1)
        SerieActivo(
            activo.id,
            (0 until 90).map { d ->
                PuntoSerie(
                    ahora - (89 - d) * 86_400_000L,
                    basePrecio * (1 + 0.0015 * d +
                        0.02 * kotlin.math.sin(d / 5.0 + idx))
                )
            },
            "Ejemplo captura CI", ahora
        )
    }
    val expedientes = listOf(
        Triple("SEC aprueba nuevas solicitudes de ETF de Ethereum al contado",
            EstadoVerificacion.CONFIRMADA, "eth"),
        Triple("Ballena transfiere 12.400 BTC a exchange: posible presión vendedora",
            EstadoVerificacion.PARCIAL, "btc"),
        Triple("Posible hack en puente cross-chain de Solana: retiros pausados",
            EstadoVerificacion.EN_DESARROLLO, "btc"),
        Triple("Rumores de listamiento de XRP en Coinbase Japón",
            EstadoVerificacion.NO_VERIFICADA, "xrp")
    ).mapIndexed { i, (titulo, estado, activoId) ->
        Expediente(
            id = "ejemplo-$i", titulo = titulo,
            items = listOf(
                NewsItem(
                    // Fase 19: ejemplo CI de traducción (i=1) y de
                    // fallo honesto (i=2); en uso real, ML Kit.
                    if (i == 1) "Whale moves 12,400 BTC to exchange"
                    else titulo,
                    "https://ejemplo.invalid/$i",
                    if (i == 0) "SEC" else "Ejemplo captura CI",
                    if (i == 1 || i == 2) "EN" else "ES",
                    "Cripto", ahora - (i + 1) * 3_600_000L,
                    // Fase 31: resumenes de la referencia, solo CI.
                    listOf(
                        "La SEC autoriza la cotización y negociación " +
                            "en exchanges regulados de EE. UU. Confirmado " +
                            "en comunicado oficial y en listados de " +
                            "NYSE y Nasdaq.",
                        "Movimiento detectado en cadena. Dos de tres " +
                            "fuentes confirman el destino; falta " +
                            "confirmación del exchange receptor.",
                        "Varios reportes en X y Telegram. El equipo del " +
                            "protocolo indica investigación activa. Aún " +
                            "sin confirmación oficial de pérdidas.",
                        "Publicación sin fuente oficial. Sin anuncio en " +
                            "canales de Coinbase. Se mantiene en observación."
                    )[i],
                    primaria = i == 0, primeraVistaEn = ahora,
                    tituloTraducido = if (i == 1) titulo else "",
                    resumenTraducido = if (i == 1)
                        "Movimiento detectado en cadena. Dos de tres " +
                            "fuentes confirman el destino; falta " +
                            "confirmación del exchange receptor." else "",
                    idiomaDetectado = if (i == 1 || i == 2) "en" else "es",
                    estadoTraduccion = when (i) {
                        1 -> "TRADUCIDO"; 2 -> "SIN_TRADUCIR"; else -> "ESPANOL"
                    },
                    motivoTraduccion = if (i == 2)
                        "Ejemplo CI: modelo aún no descargado." else ""
                )
            ),
            estado = estado, motivoEstado = "Ejemplo captura CI",
            activos = listOf(activoId), entidades = emptyList(),
            tono = "Neutral", contradicciones = emptyList(),
            republicada = false, categorias = listOf("Cripto"),
            primeraVistaEn = ahora,
            ultimaPublicacionEn = ahora - (i + 1) * 3_600_000L,
            transiciones = listOf(ahora to estado)
        )
    }
    val reglas = ACTIVOS.take(4).mapIndexed { i, activo ->
        Regla(
            id = i + 1L, assetId = activo.id, tipo = TipoRegla.VAR_24H,
            direccion = Direccion.ENCIMA, umbral = 2.0 + i,
            creadaEn = ahora
        )
    }
    val alertas = ACTIVOS.take(4).mapIndexed { i, activo ->
        AlertaEntity(
            id = i + 1L, reglaId = i + 1L, assetId = activo.id,
            descripcion = "Ruptura de resistencia + volumen elevado",
            precio = quotes[activo.id]?.precio ?: 0.0,
            valorObservado = 2.84, variacion1h = 0.6,
            variacion24h = if (i % 2 == 0) 2.84 else -1.92,
            puntuacion = 94 - i * 14,
            nivel = listOf("Crítico", "Alto", "Moderado", "Bajo")[i],
            desglose = "Ejemplo captura CI",
            fuente = "Ejemplo captura CI", datoEn = ahora,
            disparadaEn = ahora - (i + 1) * 600_000L,
            notificada = true
        )
    }
    val anomalias = ACTIVOS.take(5).mapIndexed { i, activo ->
        Anomalia(
            assetId = activo.id, simbolo = activo.simbolo,
            nombre = activo.nombre,
            precio = quotes[activo.id]?.precio ?: 0.0,
            variacion24h = 4.8 - i * 0.7,
            zRendimiento = 3.2 - i * 0.25, volumenRatio = 1.8,
            volatilidadDeltaPct = 182.0 - i * 30,
            rangoDeltaPct = 40.0, huecoPct = null,
            sinNoticia = true, muestras = 90,
            fuente = "Ejemplo captura CI", datoEn = ahora,
            explicacion = "Movimiento sin noticia localizada",
            velas = quotes[activo.id]?.velas ?: emptyList()
        )
    }
    val serieSol = (0 until 36).map { i ->
        val f = i / 35.0
        if (i == 35) 214.0 else 214.0 * (1.035 - 0.035 * f) *
            (1 + 0.006 * kotlin.math.sin(i / 2.4) * (1 - f))
    }
    val quotesConSol = quotes + ("sol" to Quote(
        "sol", 214.0, -3.18, serieSol, "Ejemplo captura CI", ahora,
        variacion1h = -0.4, volumenRatio = 1.1,
        velas = (0 until 35).map { i ->
            Vela(ahora - (35 - i) * 1_800_000L, serieSol[i],
                maxOf(serieSol[i], serieSol[i + 1]) * 1.0022,
                minOf(serieSol[i], serieSol[i + 1]) * 0.9978, serieSol[i + 1])
        }
    ))
    // Fase 31: analisis IA de la referencia, solo captura CI;
    // en uso real lo genera el motor con datos reales.
    val analisisEjemplo = AnalisisIA(
        assetId = "btc", simbolo = "BTC", nombre = "Bitcoin",
        precio = 97842.0, variacion24h = 2.84,
        sesgo = "SESGO ALCISTA", puntuacion = 62,
        confianza = 72,
        resumen = "El momentum sigue alcista en temporalidad 4H. " +
            "El precio se mantiene sobre la EMA 21 y el volumen " +
            "confirma la ruptura. Autonomía de la señal en aumento.",
        evidencias = listOf(
            EvidenciaIA(
                "Ruptura de resistencia en 96.4K", "Confirmada",
                true, "Ejemplo captura CI", ahora
            ),
            EvidenciaIA(
                "RSI 62.4 en zona sana", "Alcista",
                true, "Ejemplo captura CI", ahora
            ),
            EvidenciaIA(
                "Volumen +38% vs media 20", "Confirmado",
                true, "Ejemplo captura CI", ahora
            )
        ),
        riesgos = listOf(
            "Volatilidad elevada cerca de máximos. Posible rechazo " +
                "en 98.5K si no hay confirmación de volumen."
        ),
        invalidacion = "Cierre 4H por debajo de $94,650",
        escenarios = emptyList(), modoUsado = "Local",
        proveedor = "Ejemplo captura CI", modelo = "maqueta",
        generadoEn = ahora, costeUsd = null,
        tokensEntrada = 0, tokensSalida = 0
    )
    // Fase 31: seguimientos cerrados de ejemplo solo CI para que
    // Evaluacion mida precision como su referencia (3/4).
    val seguimientosEjemplo = alertas.mapIndexed { i, a ->
        SeguimientoEntity(
            id = i + 1L, alertaId = a.id, minutosObjetivo = 1440,
            programadaPara = ahora, comprobadaEn = ahora,
            precio = a.precio * if (i == 3) 0.98 else 1.03,
            variacionDesdeAlerta = if (i == 3) -2.0 else 3.0,
            estado = "COMPROBADO"
        )
    }
    return base.copy(
        iaAnalisis = analisisEjemplo,
        seguimientos = seguimientosEjemplo,
        quotes = quotesConSol, cargando = false, cargandoPrecios = false,
        cargandoNoticias = false, cargandoSeries = false,
        ultimaActualizacion = ahora, series = series,
        expedientes = expedientes, reglas = reglas, alertas = alertas,
        anomalias = anomalias, wsConectado = true,
        miedoCodicia = MiedoCodicia(
            72, clasificacionMiedoCodicia(72), 62, ahora - 12_000, ahora - 12_000
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(
    vm: CryptoViewModel = viewModel(),
    alertaInicialId: Long? = null,
    expedienteInicialId: String? = null,
    seccionInicial: String? = null,
    pestanaInicial: String? = null,
    ejemploInicial: Boolean = false
) {
    val estadoReal by vm.state.collectAsStateWithLifecycle()
    // Maqueta CI cacheada: regenerarla en cada recomposicion (animaciones)
    // saturaba el hilo principal y causaba ANR en el emulador CI.
    // Fase 30: maqueta determinista desde UiState() por defecto;
    // antes heredaba el estado real y se regeneraba al emitir
    // ajustes, y la captura variaba entre corridas CI.
    val estadoEjemplo = remember(ejemploInicial) {
        if (ejemploInicial) estadoEjemploCaptura() else estadoReal
    }
    val state = if (ejemploInicial) estadoEjemplo else estadoReal
    // Fase 28: seccion inicial sincrona; aplicarla en LaunchedEffect
    // componia Inicio primero y VIGILANCIA/ESTADOS capturaban Inicio.
    var seccion by remember { mutableStateOf(seccionInicial28(seccionInicial)) }
    LaunchedEffect(alertaInicialId) {
        if (alertaInicialId != null) seccion = Seccion.ALERTAS
    }
    LaunchedEffect(expedienteInicialId) {
        if (expedienteInicialId != null) seccion = Seccion.NOTICIAS
    }
    var verBallenas by remember { mutableStateOf(seccionInicial == "BALLENAS") }
    LaunchedEffect(seccionInicial) {
        if (seccionInicial == "BALLENAS") verBallenas = true
        Seccion.entries.firstOrNull { it.name == seccionInicial }
            ?.let { seccion = it }
    }
    var expedientePedido by remember { mutableStateOf<String?>(null) }
    var verTodas by remember { mutableStateOf(seccionInicial == "SECCIONES") }
    var activoSel by remember { mutableStateOf<AssetDef?>(null) }
    var verMercadoCompleto by remember { mutableStateOf(seccionInicial == "TODO_MERCADO") }
    var crearAlertaPara by remember { mutableStateOf<String?>(null) }
    // Fase 19 scroll CI: subsecciones alcanzables por extra.
    LaunchedEffect(seccionInicial) {
        when (seccionInicial) {
            "SECCIONES" -> verTodas = true
            "TODO_MERCADO" -> verMercadoCompleto = true
            "BALLENAS" -> verBallenas = true
            else -> { verTodas = false; verMercadoCompleto = false }
        }
    }
    LaunchedEffect(seccion) {
        if (seccion == Seccion.INTERMERCADO ||
            seccion == Seccion.RIESGOS ||
            seccion == Seccion.OPORTUNIDADES ||
            seccion == Seccion.SIMULADOR ||
            seccion == Seccion.INFORMES ||
            seccion == Seccion.EVALUACION
        ) vm.asegurarSeries()
        if (seccion == Seccion.CALENDARIO) vm.cargarCalendario()
    }

    Scaffold(
        containerColor = Fondo,
        topBar = {
            // Fase 14 OMEGA 300: consola superior, icono animado a la izquierda,
            // tonos, subtítulo de sección, chip IA ACTIVA y campana.
            Box(
                Modifier.fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(MotorDiseno.cristalProfundo, Fondo.copy(alpha = 0.92f))
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                val esInicio18 = true // Fase 23: cabecera unificada en todas las pantallas (capturas Dujani)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.clickable { vm.actualizar() }) {
                        IconoAnimadoRadar(if (esInicio18) 42 else 48)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        if (esInicio18) Text(
                            "CRYPTO ALERT", color = Texto,
                            fontWeight = FontWeight.Bold, fontSize = 11.sp,
                            letterSpacing = 2.sp, maxLines = 1
                        )
                        Row {
                            // Marca de las imágenes OMEGA 300 confirmadas.
                            Text(
                                "AI OMEGA ", color = Texto,
                                fontWeight = FontWeight.ExtraBold, fontSize = 19.sp
                            )
                            Text(
                                "300%", color = Verde,
                                fontWeight = FontWeight.ExtraBold, fontSize = 19.sp
                            )
                        }
                        Text(
                            when {
                                activoSel != null ->
                                    "${activoSel!!.simbolo} · ${activoSel!!.nombre}".uppercase()
                                verBallenas -> "SEÑALES · BALLENAS · MERCADO"
                                verMercadoCompleto -> "TODO EL MERCADO · SIN PREFERENCIA"
                                verTodas -> "TODAS LAS SECCIONES"
                                seccion == Seccion.INICIO && activoSel == null && !verTodas && !verBallenas && !verMercadoCompleto -> "INTELIGENCIA • SEÑALES • OPORTUNIDADES"
                                else -> seccion.subtitulo.uppercase()
                            } + if (seccion != Seccion.INICIO && state.ultimaActualizacion > 0) {
                                " · " + antigüedad(
                                    state.ultimaActualizacion,
                                    System.currentTimeMillis()
                                ) + if (state.desdeCache) " (caché)" else ""
                            } else "",
                            fontSize = 10.sp, color = Cian, maxLines = 1
                        )
                    }
                    if (esInicio18) {
                        // Fase 18: campana y perfil hexagonales de la
                        // referencia; actualizar tocando el icono aprobado.
                        if (state.cargando) CircularProgressIndicator(
                            modifier = Modifier.size(20.dp), color = Cian, strokeWidth = 2.dp
                        )
                        Box(
                            Modifier.size(46.dp).clickable {
                                seccion = Seccion.ALERTAS; verTodas = false
                            },
                            contentAlignment = Alignment.Center
                        ) {
                            IconoHexagonoDetalle(Icons.Filled.Notifications, Cian, 46)
                            if (state.alertas.isNotEmpty()) Box(
                                Modifier.align(Alignment.TopEnd).size(17.dp)
                                    .clip(CircleShape).background(Rojo),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${state.alertas.size.coerceAtMost(9)}",
                                    color = MotorDiseno.blanco, fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        Box(
                            Modifier.size(46.dp).clickable {
                                seccion = Seccion.AJUSTES; verTodas = false
                            },
                            contentAlignment = Alignment.Center
                        ) {
                            IconoHexagonoDetalle(Icons.Filled.Person, Cian, 46)
                            Box(
                                Modifier.align(Alignment.BottomEnd).size(11.dp)
                                    .clip(CircleShape).background(Verde)
                                    .border(1.5.dp, Fondo, CircleShape)
                            )
                        }
                    } else {
                        ChipRelieve("OMEGA 300", Verde)
                        Spacer(Modifier.width(8.dp))
                        if (state.cargando) CircularProgressIndicator(
                            modifier = Modifier.size(22.dp), color = Cian, strokeWidth = 2.dp
                        )
                        Box(
                            Modifier.size(44.dp).clickable { vm.actualizar() },
                            contentAlignment = Alignment.Center
                        ) {
                            IconoHexagonoDetalle(Icons.Filled.Refresh, Cian, 44)
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Fase 14 OMEGA 300: navegación de consola biselada y
            // selección hexagonal luminosa como la referencia.
            Box(
                Modifier.fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(MotorDiseno.tarjeta, MotorDiseno.navegacion)
                        )
                    )
                    .border(1.dp, gradienteBordeNeon(), RoundedCornerShape(0.dp))
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                Row(Modifier.fillMaxWidth()) {
                    val principales = listOf(
                        Seccion.INICIO, Seccion.RADAR,
                        Seccion.ALERTAS, Seccion.MERCADOS
                    )
                    // Activo según la lámina de cada sección:
                    // Intermercado marca Radar; Vigilancia y
                    // Consolidación marcan Inicio; el resto,
                    // Secciones.
                    val activoNav = when (seccion) {
                        Seccion.INTERMERCADO -> Seccion.RADAR
                        Seccion.VIGILANCIA, Seccion.CONSOLIDACION ->
                            Seccion.INICIO
                        else -> seccion
                    }
                    principales.forEach { s ->
                        val elegido = !verTodas && activoNav == s
                        Box(
                            Modifier.weight(1f).height(56.dp)
                                .clickable {
                                    seccion = s; verTodas = false; activoSel = null
                                    verBallenas = false; verMercadoCompleto = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            FondoHexNav(elegido, s == Seccion.ALERTAS)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(contentAlignment = Alignment.TopEnd) {
                                    Icon(
                                        s.icono, s.titulo,
                                        tint = if (elegido) Cian else TextoSuave,
                                        modifier = Modifier.size(25.dp)
                                    )
                                    if (s == Seccion.ALERTAS &&
                                        state.alertas.isNotEmpty()
                                    ) {
                                        Box(
                                            Modifier.size(16.dp).clip(CircleShape)
                                                .background(Rojo),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                "${state.alertas.size.coerceAtMost(9)}",
                                                color = MotorDiseno.blanco, fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Text(
                                    s.titulo.substringBefore(" "),
                                    color = if (elegido) Cian else TextoSuave,
                                    fontSize = 11.sp,
                                    fontWeight = if (elegido) {
                                        FontWeight.ExtraBold
                                    } else FontWeight.Normal
                                )
                            }
                        }
                    }
                    val seccionesElegido = verTodas ||
                        activoNav !in principales
                    Box(
                        Modifier.weight(1f).height(56.dp)
                            .clickable { verTodas = true; activoSel = null },
                        contentAlignment = Alignment.Center
                    ) {
                        FondoHexNav(seccionesElegido)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Filled.Menu, "Todas las secciones",
                                tint = if (seccionesElegido) Cian else TextoSuave,
                                modifier = Modifier.size(25.dp)
                            )
                            Text(
                                "Secciones",
                                color = if (seccionesElegido) Cian else TextoSuave,
                                fontSize = 11.sp,
                                fontWeight = if (seccionesElegido) {
                                    FontWeight.ExtraBold
                                } else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            FondoFuturista()
            if (seccion == Seccion.INICIO && activoSel == null && !verTodas) {
                Box(Modifier.fillMaxSize().background(Color(0xFF00030A).copy(alpha = 0.55f)))
            }
            Column(Modifier.fillMaxSize()) {
            val detalle = activoSel
            // Fase 24: panel reconstruido elemento por elemento de
            // cada pantalla restante (Inicio fase 18 intacta); el
            // cuerpo funcional completo sigue debajo.
            // Fase 28: sin panel generico donde el cuerpo ya trae su
            // cabecera FASE propia (NOTICIAS/IA/VIGILANCIA/CONSOLIDACION):
            // duplicaba cabecera y empujaba el contenido de la referencia.
            if (detalle == null && (verBallenas || verMercadoCompleto || verTodas ||
                    (seccion != Seccion.INICIO && mostrarPanelDuplicado28(seccion)))) {
                HeroFase24(
                    clave = when {
                        verBallenas -> "BALLENAS"
                        verMercadoCompleto -> "TODO_MERCADO"
                        verTodas -> "SECCIONES"
                        else -> seccion.name
                    },
                    state = state,
                    irA = { destino ->
                        seccion = destino
                        verTodas = false
                        verBallenas = false
                        verMercadoCompleto = false
                    }
                )
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                detalle != null -> PantallaDetalleActivo(
                    state = state, vm = vm, def = detalle,
                    volver = { activoSel = null },
                    crearAlerta = {
                        crearAlertaPara = detalle.id
                        activoSel = null
                        seccion = Seccion.ALERTAS
                        verTodas = false
                    }
                )
                verBallenas -> PantallaBallenas(
                    state, vm, volver = { verBallenas = false }
                ) { activoSel = it }
                verMercadoCompleto -> PantallaMercadoCompleto(
                    state, vm, volver = { verMercadoCompleto = false }
                ) { activoSel = it }
                verTodas -> PantallaSecciones { s -> seccion = s; verTodas = false }
                seccion == Seccion.INICIO -> PantallaInicio(
                    state, vm, irA = { seccion = it },
                    abrirActivo = { activoSel = it },
                    abrirBallenas = { verBallenas = true },
                    abrirMercadoCompleto = { verMercadoCompleto = true }
                )
                seccion == Seccion.RADAR -> PantallaRadar(
                    state, abrirBallenas = { verBallenas = true }
                ) { activoSel = it }
                seccion == Seccion.RIESGOS -> PantallaAnomalias(
                    state, vm, abrirActivo = { activoSel = it },
                    irA = { seccion = it }
                )
                seccion == Seccion.FLUJOS -> PantallaFlujos(
                    state, vm, abrirBallenas = { verBallenas = true }
                )
                seccion == Seccion.CALENDARIO -> PantallaCalendarioMacro(
                    state, vm, abrirExpedientes = { seccion = Seccion.NOTICIAS }
                )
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
                    PantallaAlertas(
                        state, vm, alertaInicialId = alertaInicialId,
                        crearParaActivo = crearAlertaPara,
                        alConsumirCrear = { crearAlertaPara = null }
                    )
                seccion == Seccion.HISTORIAL ->
                    PantallaAlertas(state, vm, pestanaInicial = "Historial")
                seccion == Seccion.MERCADOS -> PantallaMercados(
                    state, abrirMercadoCompleto = { verMercadoCompleto = true }
                ) { activoSel = it }
                seccion == Seccion.IA -> PantallaIA(
                    state, vm, abrirActivo = { activoSel = it }
                )
                seccion == Seccion.OPORTUNIDADES ->
                    PantallaOportunidades(state, vm) { activoSel = it }
                seccion == Seccion.SIMULADOR -> PantallaSimulador(state, vm)
                seccion == Seccion.INFORMES -> PantallaInformes(state, vm)
                seccion == Seccion.EVALUACION -> PantallaEvaluacion(state, vm)
                seccion == Seccion.VIGILANCIA -> PantallaFase7(state, vm)
                seccion == Seccion.FUENTES -> PantallaFuentes(state)
                seccion == Seccion.CONSOLIDACION -> PantallaConsolidacion(state, pestanaInicial)
                seccion == Seccion.AJUSTES -> PantallaAjustes(state, vm)
                else -> PantallaFase(seccion) { seccion = Seccion.INICIO }
            }
            }
            }
        }
    }
    // Fase 15: aviso de actualización encima de todo, como MicMask.
    AvisoActualizacion(seccion.name)
}

@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    alTocar: (() -> Unit)? = null,
    contenido: @Composable () -> Unit
) {
    // Fase 21: cuerpo reconstruido; la tarjeta anterior del
    // ejemplo queda sustituida en las 21 pantallas y subpantallas.
    Tarjeta27(modifier = modifier, alTocar = alTocar, contenido = contenido)  // Fase 27
}

@Composable
fun AvisoError(state: UiState) {
    if (state.error != null) {
        Tarjeta {
            Text("⚠ ${state.error}", color = Ambar, fontSize = 13.sp)
        }
        Spacer(Modifier.height(10.dp))
    }
    if (state.cargando && state.quotes.isNotEmpty()) {
        Text(
            "Actualizando en segundo plano… se muestra lo último guardado.",
            color = Cian, fontSize = 12.sp
        )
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
fun FilaActivo(
    def: AssetDef,
    quote: Quote?,
    cargando: Boolean = false,
    fuenteFallo: Boolean = false,
    alTocar: (() -> Unit)? = null
) {
    // Fila clonada: icono circular, símbolo/nombre, precio y variación
    // a la derecha y mini-velas, como fase01-inicio.
    Tarjeta(alTocar = alTocar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoActivoCircular(def.simbolo, 54)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    def.simbolo, color = Texto,
                    fontWeight = FontWeight.ExtraBold, fontSize = 16.sp
                )
                Text(def.nombre, color = TextoSuave, fontSize = 12.sp)
                when {
                    quote != null -> Text(
                        quote.fuente + " · " + antigüedad(
                            quote.datoEn, System.currentTimeMillis()
                        ),
                        color = TextoSuave, fontSize = 10.sp
                    )
                    cargando -> Text(
                        "Cargando precio…", color = Cian, fontSize = 12.sp
                    )
                    fuenteFallo -> Text(
                        "La fuente no respondió · toca ↻ para reintentar",
                        color = Ambar, fontSize = 12.sp
                    )
                    else -> Text(
                        "Sin dato todavía · toca ↻ para actualizar",
                        color = Ambar, fontSize = 12.sp
                    )
                }
            }
            if (quote != null) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        (if (def.unidad == "USD") "$" else "") +
                            formatoPrecio(quote.precio, def.decimales),
                        color = Texto, fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Text(
                        formatoVariacion(quote.variacion24h) +
                            if (quote.variacion24h >= 0) " ▲" else " ▼",
                        color = if (quote.variacion24h >= 0) Verde else Rojo,
                        fontWeight = FontWeight.Bold, fontSize = 13.sp
                    )
                    // Fase 19: icono de volumen solo con ratio real
                    // de la fuente (sin volumen real no se inventa).
                    quote.volumenRatio?.let { ratio ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.BarChart, "Volumen",
                                tint = if (ratio >= 1.5) Ambar else TextoSuave,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                "vol ×" + String.format(
                                    java.util.Locale.US, "%.2f", ratio
                                ),
                                color = if (ratio >= 1.5) Ambar else TextoSuave,
                                fontSize = 10.sp, fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                if (quote.velas.size >= 2) {
                    MiniVelas(quote.velas)
                } else {
                    Sparkline(quote.serie, quote.variacion24h >= 0)
                }
            }
            if (alTocar != null) {
                Spacer(Modifier.width(2.dp))
                Text("›", color = Cian, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun fuenteFallo(state: UiState, def: AssetDef): Boolean =
    state.estados.any { it.nombre == def.fuente && !it.ok }

/** Fase 23: indicador compacto 2 columnas (icono, símbolo, precio,
 * variación y mini-velas) para la captura de Inicio de Dujani. */
@Composable
fun IndicadorCompacto23(def: AssetDef, q: Quote?, modifier: Modifier = Modifier, alTocar: () -> Unit) {
    Tarjeta(modifier = modifier, alTocar = alTocar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoActivoCircular(def.simbolo, 36)
            Spacer(Modifier.width(7.dp))
            Column(Modifier.weight(1f)) {
                Text(def.simbolo, color = Texto, fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp, maxLines = 1)
                Text(def.nombre, color = TextoSuave, fontSize = 10.sp, maxLines = 1)
            }
            Text("›", color = Cian, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        if (q == null) {
            Text("sin dato todavía", color = Ambar, fontSize = 11.sp, maxLines = 1)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text((if (def.unidad == "USD") "$" else "") +
                        formatoPrecio(q.precio, def.decimales),
                        color = Texto, fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp, maxLines = 1)
                    Text(formatoVariacion(q.variacion24h) +
                        if (q.variacion24h >= 0) " ▲" else " ▼",
                        color = if (q.variacion24h >= 0) Verde else Rojo,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                if (q.velas.size >= 2) MiniVelas(q.velas)
                else Sparkline(q.serie, q.variacion24h >= 0)
            }
            Text(q.fuente + " · " + antigüedad(q.datoEn, System.currentTimeMillis()) +
                (q.volumenRatio?.let { " · vol ×" + String.format(java.util.Locale.US, "%.2f", it) } ?: ""),
                color = TextoSuave, fontSize = 9.5.sp, maxLines = 1)
        }
    }
}

@Composable
fun PantallaInicio(
    state: UiState, vm: CryptoViewModel, irA: (Seccion) -> Unit,
    abrirActivo: (AssetDef) -> Unit = {},
    abrirBallenas: () -> Unit = {},
    abrirMercadoCompleto: () -> Unit = {}
) {
    val activos = universoSeguido(
        state.ajustes.activosActivos, state.ajustes.seguidosExtraDefs()
    )
    val variaciones = activos.mapNotNull { state.quotes[it.id]?.variacion24h }
    val positivos = variaciones.count { it >= 0 }
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { AvisoError(state) }
        item { InicioOmega(state, activos, abrirActivo, irA) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonCristal("🐋 Ballenas", Modifier.weight(1f), Cian, abrirBallenas)
                BotonNeon("Todo el mercado", Modifier.weight(1f)) {
                    abrirMercadoCompleto()
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "INDICADORES DE ACTIVOS", color = TextoSuave,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(8.dp))
                Chip(
                    if (state.wsConectado) "● EN VIVO · Kraken WS"
                    else "● SONDEO",
                    if (state.wsConectado) Verde else Ambar
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "Ver mercados ›", color = Cian, fontSize = 13.sp,
                    modifier = Modifier.clickable { irA(Seccion.MERCADOS) }.padding(horizontal = 10.dp, vertical = 10.dp)
                )
            }
        }
        // Fase 23 (captura Dujani): indicadores en rejilla compacta
        // de 2 columnas, no tarjetas grandes repetidas una por activo.
        items(activos.chunked(2)) { pareja ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pareja.forEach { def ->
                    IndicadorCompacto23(
                        def, state.quotes[def.id],
                        Modifier.weight(1f)
                    ) { abrirActivo(def) }
                }
                if (pareja.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        item {
            // Fase 19: botones OMEGA con relieve (antes planos).
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonNeon("Ver radar →", Modifier.weight(1f), Cian, Cian) {
                    irA(Seccion.RADAR)
                }
                BotonNeon(
                    "Alertas (${state.reglas.count { it.activa }} reglas) →",
                    Modifier.weight(1f), Verde, Verde
                ) { irA(Seccion.ALERTAS) }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Fase 19 (1.1.5): noticias traducidas al español automáticamente, " +
                    "todo el mercado sin preferencia. Toca cualquier activo para ver su gráfico. " +
                    "Con la app cerrada revisa cada 15 minutos " +
                    "con conexión; el 24/7 real exige tu servidor y Firebase (Secciones → Vigilancia 24/7).",
                color = TextoSuave, fontSize = 12.sp
            )
        }
    }
}

@Composable
fun RadarCanvas(state: UiState, modifier: Modifier = Modifier) {
    val activos = universoSeguido(
        state.ajustes.activosActivos, state.ajustes.seguidosExtraDefs()
    )
    val barrido = anguloBarridoRadar()
    Canvas(modifier) {
        val centro = Offset(size.width / 2, size.height / 2)
        val radioMax = size.minDimension / 2 - 6f
        for (i in 1..3) {
            drawCircle(Borde, radius = radioMax * i / 3, center = centro, style = Stroke(1.5f))
        }
        drawLine(Borde, Offset(centro.x - radioMax, centro.y), Offset(centro.x + radioMax, centro.y), 1.5f)
        drawLine(Borde, Offset(centro.x, centro.y - radioMax), Offset(centro.x, centro.y + radioMax), 1.5f)
        // Barrido de radar animado, tal cual la lámina (verde fosforescente).
        drawArc(
            color = Verde.copy(alpha = 0.20f), startAngle = barrido - 55f,
            sweepAngle = 55f,
            useCenter = true, topLeft = Offset(centro.x - radioMax, centro.y - radioMax),
            size = Size(radioMax * 2, radioMax * 2)
        )
        val angBarrido = Math.toRadians(barrido.toDouble())
        drawLine(
            Verde,
            centro,
            Offset(
                centro.x + (cos(angBarrido) * radioMax).toFloat(),
                centro.y + (sin(angBarrido) * radioMax).toFloat()
            ),
            2.5f, cap = StrokeCap.Round
        )
        // Hexágono central IA de la lámina.
        val hex = Path()
        val rHex = radioMax * 0.22f
        for (i in 0..5) {
            val ang = PI / 3 * i - PI / 2
            val px = centro.x + (cos(ang) * rHex).toFloat()
            val py = centro.y + (sin(ang) * rHex).toFloat()
            if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
        }
        hex.close()
        drawPath(hex, Cian.copy(alpha = 0.75f), style = Stroke(2f))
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
fun PantallaRadar(
    state: UiState, abrirBallenas: () -> Unit = {},
    abrirActivo: (AssetDef) -> Unit = {}
) {
    val conDatos = universoSeguido(
        state.ajustes.activosActivos, state.ajustes.seguidosExtraDefs()
    )
        .mapNotNull { def -> state.quotes[def.id]?.let { def to it } }
        .sortedByDescending { abs(it.second.variacion24h) }
    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AvisoError(state) }
        // Fase 23: sin segundo radar duplicado; el panel principal
        // (globo con volumen) es el único radar, abajo la tabla real.
        item {
            Boton26(
                "🐋 Ballenas y grandes movimientos",
                Modifier.fillMaxWidth(), principal = false
            ) { abrirBallenas() }
        }
        item {
            TituloCuerpo26("Activos en el radar", "Mapa de calor · variación 24 h")
        }
        if (conDatos.isEmpty()) {
            item { Tarjeta { Text("Sin datos todavía. Actualiza con el botón ↻.", color = Ambar) } }
        }
        if (conDatos.isNotEmpty()) {
            item {
                // Fase 22: filas densas icono|nombre|precio+badge|
                // mini-velas dentro de una sola tarjeta, con la barra
                // segmentada de nivel (intensidad de la variación 24 h,
                // misma escala /8 de antes) bajo cada fila.
                Tarjeta {
                    CabeceraTabla22(listOf("ACTIVO", "PRECIO", "24H", "GRÁFICO"))
                    conDatos.forEach { (def, q) ->
                        val intensidad = (abs(q.variacion24h) / 8.0)
                            .coerceIn(0.08, 1.0).toFloat()
                        val color = if (q.variacion24h >= 0) Verde else Rojo
                        Column {
                            FilaDensa22(
                                simbolo = def.simbolo,
                                nombre = "${def.simbolo} · ${def.nombre} ›",
                                subtitulo = q.fuente,
                                valor = "${formatoPrecio(q.precio, def.decimales)} ${def.unidad}",
                                badge = formatoVariacion(q.variacion24h),
                                badgePositivo = q.variacion24h >= 0,
                                color = color,
                                alTocar = { abrirActivo(def) },
                                miniGrafico = {
                                    if (q.velas.size >= 2) MiniVelas(q.velas)
                                }
                            )
                            Row(
                                Modifier.fillMaxWidth()
                                    .padding(start = 42.dp, top = 2.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BarraSegmentada22(intensidad, color)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "nivel 24 h", color = TextoSuave,
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Chip(texto: String, color: Color) {
    ChipRelieve(texto, color)
}

@Composable
fun PantallaMercados(
    state: UiState, abrirMercadoCompleto: () -> Unit = {},
    abrirActivo: (AssetDef) -> Unit = {}
) {
    var busqueda by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf<Categoria?>(null) }
    val universo = universoSeguido(
        state.ajustes.activosActivos, state.ajustes.seguidosExtraDefs()
    )
    val visibles = universo.filter { def ->
        (categoria == null || def.categoria == categoria) &&
            (busqueda.isBlank() || def.simbolo.contains(busqueda, true) ||
                def.nombre.contains(busqueda, true))
    }
    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AvisoError(state) }
        item { TituloCuerpo26("Categorías", "Busca y filtra tus activos seguidos") }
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
                Chip26("Todos", elegido = categoria == null) { categoria = null }
                Categoria.entries.forEach { c ->
                    Chip26(c.etiqueta, elegido = categoria == c) { categoria = c }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Variación: cripto frente a apertura 24 h de Kraken; resto frente al cierre anterior. " +
                    "Oro, plata y petróleo son futuros, no precio spot.",
                color = TextoSuave, fontSize = 12.sp
            )
            Spacer(Modifier.height(8.dp))
            Boton26(
                "TODO EL MERCADO · buscar y seguir cualquiera",
                Modifier.fillMaxWidth()
            ) { abrirMercadoCompleto() }
        }
        if (visibles.isEmpty()) {
            item {
                Tarjeta {
                    Text(
                        "Ningún activo seguido coincide con «$busqueda». " +
                            "Búscalo en Todo el mercado y síguelo con ★.",
                        color = Ambar
                    )
                }
            }
        }
        if (visibles.isNotEmpty()) {
            item {
                // Fase 22: tabla de la lámina en una sola tarjeta:
                // cabecera ACTIVO|PRECIO|24H|GRÁFICO y filas densas
                // con el mini-gráfico real (mini-velas o sparkline de
                // la serie, como antes en FilaActivo, que sigue en
                // Inicio sin tocar). Mismos datos y mismo toque.
                Tarjeta {
                    CabeceraTabla22(listOf("ACTIVO", "PRECIO", "24H", "GRÁFICO"))
                    visibles.forEach { def ->
                        val q = state.quotes[def.id]
                        val estado = when {
                            q != null -> q.fuente + " · " + antigüedad(
                                q.datoEn, System.currentTimeMillis()
                            )
                            state.cargandoPrecios -> "Cargando precio…"
                            fuenteFallo(state, def) ->
                                "La fuente no respondió · toca ↻ para reintentar"
                            else -> "Sin dato todavía · toca ↻ para actualizar"
                        }
                        val volumen = q?.volumenRatio?.let { ratio ->
                            " · vol ×" + String.format(
                                java.util.Locale.US, "%.2f", ratio
                            )
                        } ?: ""
                        FilaDensa22(
                            simbolo = def.simbolo,
                            nombre = def.simbolo,
                            subtitulo = def.nombre + " · " + estado + volumen,
                            valor = if (q != null) {
                                (if (def.unidad == "USD") "$" else "") +
                                    formatoPrecio(q.precio, def.decimales)
                            } else "",
                            badge = if (q != null) {
                                formatoVariacion(q.variacion24h) +
                                    (if (q.variacion24h >= 0) " ▲" else " ▼")
                            } else "",
                            badgePositivo = (q?.variacion24h ?: 0.0) >= 0,
                            color = if ((q?.variacion24h ?: 0.0) >= 0) Verde else Rojo,
                            alTocar = { abrirActivo(def) },
                            miniGrafico = {
                                if (q != null) {
                                    if (q.velas.size >= 2) {
                                        MiniVelas(q.velas)
                                    } else {
                                        Sparkline(q.serie, q.variacion24h >= 0)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaFuentes(state: UiState) {
    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AvisoError(state) }
        item { TituloCuerpo26("Proveedores", "Salud medida de cada fuente real") }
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
        if (state.estados.isNotEmpty()) {
            item {
                // Fase 22: una sola tarjeta con trío de resumen medido,
                // cabecera de tabla y filas densas punto de estado|
                // icono|nombre+detalle+cobertura|latencia+badge, como
                // la lámina de fuentes. Mismos datos medidos.
                val conLatencia = state.estados.filter { it.latenciaMs > 0 }
                Tarjeta {
                    TrioStats22(
                        listOf(
                            Triple(
                                "${state.estados.count { it.ok }}",
                                "fuentes activas", Verde
                            ),
                            Triple(
                                "${state.estados.count { !it.ok }}",
                                "con error", Rojo
                            ),
                            Triple(
                                if (conLatencia.isEmpty()) "—" else
                                    "${conLatencia.sumOf { it.latenciaMs } / conLatencia.size} ms",
                                "latencia media", Cian
                            )
                        )
                    )
                    CabeceraTabla22(listOf("FUENTE", "ESTADO", "LATENCIA"))
                    state.estados.forEach { e ->
                        val colorEstado = if (e.ok) Verde else Rojo
                        Column {
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PuntoEstado26(colorEstado)
                                Spacer(Modifier.width(8.dp))
                                IconoVolumen22(
                                    e.nombre.take(2).uppercase(), colorEstado, 32
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        e.nombre, color = Texto,
                                        fontWeight = FontWeight.Bold, fontSize = 14.sp
                                    )
                                    Text(e.detalle, color = TextoSuave, fontSize = 12.sp)
                                    Text(
                                        "Cobertura: ${e.cobertura}" +
                                            (if (e.latenciaMs > 0) {
                                                " · latencia ${e.latenciaMs} ms"
                                            } else "") +
                                            " · comprobado " + antigüedad(
                                                e.comprobadoEn,
                                                System.currentTimeMillis()
                                            ),
                                        color = TextoSuave, fontSize = 12.sp
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    if (e.latenciaMs > 0) {
                                        Text(
                                            "${e.latenciaMs} ms", color = Texto,
                                            fontWeight = FontWeight.Bold, fontSize = 13.5.sp
                                        )
                                        Spacer(Modifier.height(3.dp))
                                    }
                                    Badge22(
                                        if (e.ok) "ACTIVO" else "ERROR", e.ok
                                    )
                                }
                            }
                            Box(
                                Modifier.fillMaxWidth().height(1.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Cian.copy(alpha = 0.28f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        }
        item { TituloCuerpo26("Atribución y límites", "Cobertura real y fuentes descartadas") }
        item {
            Tarjeta {
                Text("Atribución y límites", color = Texto, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "• Kraken: API pública sin clave, precios, velas y WebSocket " +
                        "de BTC, ETH, XRP, XLM y HBAR; operaciones y libro para ballenas.\n" +
                        "• alternative.me: índice de miedo y codicia cripto 0-100, " +
                        "actualización diaria.\n" +
                        "• CoinGecko: mercado cripto completo y buscador, por lotes " +
                        "bajo demanda.\n" +
                        "• mempool.space, Blockscout, Horizon (Stellar), Hedera " +
                        "mirror node y XRPL: grandes movimientos on-chain.\n" +
                        "• SEC EDGAR: formularios 4 de insiders, con retraso.\n" +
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
        item { TituloCuerpo26("Traducción", "Noticias en español en el teléfono") }
        item {
            Tarjeta {
                Text("Traducción automática de noticias", color = Texto,
                    fontWeight = FontWeight.Bold)
                Text(
                    "Titulares y resúmenes en otro idioma se traducen " +
                        "al español en el teléfono (modelo por idioma, " +
                        "descargado una sola vez). Original a un toque.",
                    color = TextoSuave, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                BotonCristal("Vaciar caché de traducción", Modifier.fillMaxWidth()) {
                    vm.vaciarCacheTraduccion()
                }
            }
        }
        item {
            Text("MODO DE OPERACIÓN", color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            val modos = listOf(
                "LOCAL" to "En este dispositivo · activo en fase 3",
                "ONLINE" to "Proveedores API con tu clave · fase 6",
                "NUBE" to "Casa / Rentado · fases 6–7",
                "AUTOMÁTICO" to "Elige y muestra el motivo · fase 6"
            )
            // Fase 22: rejilla de 2 columnas de la lámina de ajustes;
            // los modos sin capacidad real llevan PRÓXIMAMENTE rojo
            // debajo del nombre (antes solo lo decía el texto ámbar).
            Rejilla22(
                espec22("AJUSTES").columnasRejilla,
                modos.map { (nombre, desc) ->
                    {
                        val activo = nombre == "LOCAL"
                        Tarjeta26(
                            Modifier.fillMaxWidth(),
                            acento = if (activo) Cian else Borde
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconoVolumen22(
                                    nombre.take(2), if (activo) Verde else Cian, 30
                                )
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(nombre, color = if (activo) Cian else TextoSuave,
                                            fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        if (activo) {
                                            Spacer(Modifier.width(6.dp))
                                            Text("●", color = Verde, fontSize = 12.sp)
                                        }
                                    }
                                    if (!activo) Proximamente26()
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(desc, color = TextoSuave, fontSize = 12.sp)
                        }
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Online, Nube y Automático se muestran como llegarán, pero no funcionan todavía: " +
                    "no se finge ninguna conexión.",
                color = Ambar, fontSize = 12.sp
            )
        }
        item {
            Text("ACTIVOS SEGUIDOS · SIN PREFERENCIA", color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(
                "Seguimiento inicial editable: ningún activo tiene preferencia. " +
                    "En Mercados → Todo el mercado puedes seguir cualquier " +
                    "criptomoneda o acción igual que estos.",
                color = TextoSuave, fontSize = 12.sp
            )
        }
        item {
            // Fase 22: filas densas icono|nombre|interruptor dentro de
            // una sola tarjeta, como la lámina; mismo Switch y mismo
            // guardado de ajustes que antes.
            Tarjeta {
                CabeceraTabla22(listOf("ACTIVO", "SEGUIR"))
                ACTIVOS.forEach { def ->
                    val seguido = def.id in ajustes.activosActivos
                    Column {
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconoVolumen22(
                                def.simbolo, if (seguido) Verde else Cian, 32
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "${def.simbolo} · ${def.nombre}", color = Texto,
                                    fontWeight = FontWeight.Bold, fontSize = 14.sp
                                )
                                Text(
                                    def.categoria.etiqueta + " · " + def.fuente,
                                    color = TextoSuave, fontSize = 12.sp
                                )
                            }
                            Switch(
                                checked = seguido,
                                onCheckedChange = { encendido ->
                                    val nuevos = if (encendido) {
                                        ajustes.activosActivos + def.id
                                    } else {
                                        ajustes.activosActivos - def.id
                                    }
                                    vm.guardarAjustes(
                                        ajustes.copy(activosActivos = nuevos)
                                    )
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Fondo,
                                    checkedTrackColor = Verde
                                )
                            )
                        }
                        Box(
                            Modifier.fillMaxWidth().height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color.Transparent,
                                            Cian.copy(alpha = 0.28f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                }
            }
        }
        item {
            Text("ALERTAS", color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Nivel mínimo que notifica", color = Texto, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            Rejilla22(
                2,
                NivelAlerta.entries.map { nivel ->
                    {
                        FilterChip(
                            modifier = Modifier.fillMaxWidth().relieve1000(MotorDiseno.cian, RoundedCornerShape(12.dp), elevacion = 14),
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
            )
            Text(
                "Las alertas por debajo de ese nivel se guardan en la app sin avisar.",
                color = TextoSuave, fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))
            Tarjeta {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconoVolumen22("♪", Cian, 32)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Sonido de alertas", color = Texto, fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
                Box(
                    Modifier.fillMaxWidth().height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent, Cian.copy(alpha = 0.28f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconoVolumen22("≋", Cian, 32)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Vibración de alertas", color = Texto, fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
            Rejilla22(
                2,
                listOf(15, 30, 60, 240, 1440).map { min ->
                    {
                        FilterChip(
                            modifier = Modifier.fillMaxWidth().relieve1000(MotorDiseno.cian, RoundedCornerShape(12.dp), elevacion = 14),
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
            )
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
            Rejilla22(
                2,
                listOf(
                    0 to "Manual", 5 to "5 min", 15 to "15 min",
                    30 to "30 min", 60 to "60 min"
                ).map { (min, etiqueta) ->
                    {
                        FilterChip(
                            modifier = Modifier.fillMaxWidth().relieve1000(MotorDiseno.cian, RoundedCornerShape(12.dp), elevacion = 14),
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
            )
            Spacer(Modifier.height(8.dp))
            Spacer(Modifier.height(10.dp))
            Text("PRECIO EN TIEMPO REAL (DETALLE ABIERTO)", color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Rejilla22(
                2,
                listOf(
                    0 to "Apagado", 3 to "3 s", 5 to "5 s",
                    10 to "10 s", 30 to "30 s"
                ).map { (seg, etiqueta) ->
                    {
                        FilterChip(
                            modifier = Modifier.fillMaxWidth().relieve1000(MotorDiseno.cian, RoundedCornerShape(12.dp), elevacion = 14),
                            selected = ajustes.sondeoSegundos == seg,
                            onClick = { vm.guardarAjustes(ajustes.copy(sondeoSegundos = seg)) },
                            label = { Text(etiqueta) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Cian, selectedLabelColor = Fondo,
                                labelColor = TextoSuave
                            )
                        )
                    }
                }
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Las 5 cripto iniciales van por WebSocket público de Kraken " +
                    "(ticker y velas de 1 min); el resto por sondeo cada pocos " +
                    "segundos solo mientras miras el activo. En segundo plano " +
                    "se pausa para no gastar batería ni datos.",
                color = TextoSuave, fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))
            Tarjeta {
                Text(
                    "Ballenas y grandes movimientos",
                    color = Texto, fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Umbral actual ${formatoUsdGrande(ajustes.umbralBallenasUsd)} " +
                        "(editable en Ballenas). Alerta opcional " +
                        if (ajustes.alertaBallenas) "activada" else "desactivada" +
                        ", con enfriamiento de 1 hora.",
                    color = TextoSuave, fontSize = 12.sp
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "El intervalo actúa con la app abierta. Con la app cerrada, la vigilancia de " +
                    "alertas revisa cada 15 minutos con conexión. Al abrir, siempre se actualiza.",
                color = TextoSuave, fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))
            Tarjeta {
                Text("Versión 0.5.0-fase5", color = Texto, fontWeight = FontWeight.SemiBold)
                Text(
                    "Fase 5 de 10 (0.5.0): anomalías, flujos/liquidez, calendario macro, " +
                        "ballenas, declaraciones y todo el mercado sin preferencia. " +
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
        item { TituloCuerpo26("Todas las secciones", "Accesos principales y lista completa") }
        item {
            Text(
                "Las secciones de la especificación. Las de las fases 1 a 7 ya funcionan con datos reales; " +
                    "las demás dicen en qué fase llegan, sin datos simulados.",
                color = TextoSuave, fontSize = 12.sp
            )
        }
        item {
            // Fase 22: rejilla de 3 columnas de accesos con icono con
            // volumen, como la lámina; las secciones sin capacidad
            // real (fase > 7, mismo criterio de antes) llevan
            // PRÓXIMAMENTE rojo debajo del nombre con su fase, y
            // todas siguen pulsables con el mismo irA. Debajo de cada
            // acceso se conserva su icono y su estado de fase.
            Rejilla22(
                espec22("SECCIONES").columnasRejilla,
                Seccion.entries.map { s ->
                    {
                        Column {
                            AccesoRejilla22(
                                simbolo = s.titulo.split(" ")
                                    .filter { it.isNotBlank() }
                                    .map { it.first() }
                                    .joinToString("").take(2).uppercase(),
                                nombre = s.titulo,
                                color = if (s.fase <= 7) Verde else Cian,
                                disponible = s.fase <= 7,
                                motivo = if (s.fase <= 7) "" else {
                                    "Llega en fase ${s.fase}"
                                },
                                alTocar = { irA(s) }
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    s.icono, s.titulo,
                                    tint = if (s.fase <= 7) Verde else Cian,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (s.fase <= 7) {
                                        "Funciona en fase ${s.fase}"
                                    } else {
                                        "Llega en fase ${s.fase}"
                                    },
                                    color = if (s.fase <= 7) Verde else Ambar,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            )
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
                LeyendaProximamente()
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
            Boton26("Volver a Inicio", Modifier.fillMaxWidth()) { irInicio() }
        }
    }
}

// ---------- Detalle de activo con gráfico (corrección 0.4.1) ----------

@Composable
fun GraficoGrande(puntos: List<PuntoGrafico>, positivo: Boolean) {
    if (puntos.size < 2) {
        Text(
            "Sin serie suficiente para dibujar el gráfico todavía.",
            color = Ambar, fontSize = 13.sp
        )
        return
    }
    val color = if (positivo) Verde else Rojo
    val min = puntos.minOf { it.precio }
    val max = puntos.maxOf { it.precio }
    Canvas(Modifier.fillMaxWidth().height(220.dp)) {
        val margenY = 14f
        val rango = if (max - min == 0.0) 1.0 else max - min
        fun x(i: Int) = size.width * i / (puntos.size - 1)
        fun y(v: Double) =
            size.height - margenY - ((v - min) / rango).toFloat() *
                (size.height - margenY * 2)
        // Rejilla horizontal suave (cuartiles del rango visible)
        for (f in 0..4) {
            val gy = margenY + (size.height - margenY * 2) * f / 4
            drawLine(
                Borde.copy(alpha = 0.55f),
                Offset(0f, gy), Offset(size.width, gy), 1f
            )
        }
        val linea = Path()
        val area = Path()
        puntos.forEachIndexed { i, p ->
            if (i == 0) {
                linea.moveTo(x(i), y(p.precio))
                area.moveTo(x(i), size.height)
                area.lineTo(x(i), y(p.precio))
            } else {
                linea.lineTo(x(i), y(p.precio))
                area.lineTo(x(i), y(p.precio))
            }
        }
        area.lineTo(size.width, size.height)
        area.close()
        drawPath(area, color.copy(alpha = 0.16f))
        drawPath(linea, color, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        val ultimo = puntos.last()
        drawCircle(color, radius = 7f, center = Offset(x(puntos.size - 1), y(ultimo.precio)))
        drawCircle(Fondo, radius = 3f, center = Offset(x(puntos.size - 1), y(ultimo.precio)))
    }
}

@Composable
fun PantallaDetalleActivo(
    state: UiState,
    vm: CryptoViewModel,
    def: AssetDef,
    volver: () -> Unit,
    crearAlerta: () -> Unit
) {
    var rango by remember(def.id) { mutableStateOf("24H") }
    var puntos by remember(def.id) { mutableStateOf<List<PuntoGrafico>>(emptyList()) }
    var velas by remember(def.id) { mutableStateOf<List<Vela>>(emptyList()) }
    var verVelas by remember(def.id) { mutableStateOf(true) }
    var cargandoSerie by remember(def.id) { mutableStateOf(true) }
    var errorSerie by remember(def.id) { mutableStateOf<String?>(null) }
    var ultimoSondeoEn by remember(def.id) { mutableStateOf(0L) }
    var reintento by remember(def.id) { mutableStateOf(0) }
    val quote = state.quotes[def.id]
    val sondeo = state.ajustes.sondeoSegundos

    // Pausa en segundo plano: el sondeo solo corre con la app visible.
    val lifecycleOwner = LocalLifecycleOwner.current
    var enPrimerPlano by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observador = LifecycleEventObserver { _, evento ->
            enPrimerPlano = evento == Lifecycle.Event.ON_RESUME ||
                evento == Lifecycle.Event.ON_START
            if (evento == Lifecycle.Event.ON_PAUSE ||
                evento == Lifecycle.Event.ON_STOP
            ) enPrimerPlano = false
        }
        lifecycleOwner.lifecycle.addObserver(observador)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observador) }
    }

    LaunchedEffect(def.id, rango, reintento) {
        cargandoSerie = true
        errorSerie = null
        velas = vm.velasDetalle(def, rango)
        val serie = vm.serieDetalle(def, rango)
        if (serie.size >= 2) {
            puntos = serie
        } else if (puntos.isEmpty()) {
            errorSerie = "La fuente no devolvió serie para este rango."
        }
        cargandoSerie = false
    }

    // Sondeo en tiempo real del activo abierto (honesto: sondeo, no streaming).
    LaunchedEffect(def.id, sondeo, enPrimerPlano) {
        if (sondeo <= 0 || !enPrimerPlano) return@LaunchedEffect
        while (true) {
            val q = vm.precioRapido(def)
            if (q != null) {
                ultimoSondeoEn = System.currentTimeMillis()
                puntos = (puntos + PuntoGrafico(ultimoSondeoEn, q.precio))
                    .distinctBy { it.tiempoEn }
                    .sortedBy { it.tiempoEn }
                    .takeLast(400)
            }
            delay(sondeo * 1000L)
        }
    }

    val variacionRango = variacionSerie(puntos)
    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { PanelDetalleActivo25(state, def, quote) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "‹ Volver", color = Cian, fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.clickable { volver() }.padding(horizontal = 12.dp, vertical = 12.dp)
                )
                Spacer(Modifier.weight(1f))
                when {
                    def.fuente == "Kraken" && state.wsConectado ->
                        Chip("● EN VIVO · WebSocket Kraken", Verde)
                    sondeo > 0 -> Chip(
                        if (enPrimerPlano) {
                            "● EN VIVO · sondeo cada $sondeo s"
                        } else "⏸ Pausado",
                        if (enPrimerPlano) Verde else Ambar
                    )
                    else -> Chip("Sondeo apagado", TextoSuave)
                }
            }
        }
        item {
            Tarjeta {
                // Fase 22: cabecera del activo como la lámina: icono con
                // volumen | nombre+categoría, precio con badge 24 h y
                // trío de estadísticas reales (1 h, rango elegido y
                // volumen frente a su media; «—» si la fuente no lo da).
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoVolumen22(
                        def.simbolo,
                        if ((quote?.variacion24h ?: 0.0) >= 0) Verde else Rojo,
                        44
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${def.simbolo} · ${def.nombre}",
                            color = Texto, fontWeight = FontWeight.Bold, fontSize = 18.sp
                        )
                        Text(
                            def.categoria.etiqueta + " · " + def.fuente,
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (quote == null) {
                    Text(
                        if (state.cargandoPrecios) "Cargando precio…"
                        else "Sin precio todavía. Toca ↻ arriba para reintentar.",
                        color = Ambar, fontSize = 14.sp
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${formatoPrecio(quote.precio, def.decimales)} ${def.unidad}",
                            color = Texto, fontWeight = FontWeight.Bold, fontSize = 34.sp
                        )
                        Spacer(Modifier.width(10.dp))
                        Badge22(
                            "24 h ${formatoVariacion(quote.variacion24h)}",
                            quote.variacion24h >= 0
                        )
                    }
                    TrioStats22(
                        listOf(
                            Triple(
                                quote.variacion1h?.let { formatoVariacion(it) } ?: "—",
                                "variación 1 h",
                                if ((quote.variacion1h ?: 0.0) >= 0) Verde else Rojo
                            ),
                            Triple(
                                variacionRango?.let { formatoVariacion(it) } ?: "—",
                                "variación $rango",
                                if ((variacionRango ?: 0.0) >= 0) Verde else Rojo
                            ),
                            Triple(
                                quote.volumenRatio?.let { ratio ->
                                    "×" + String.format(
                                        java.util.Locale.US, "%.2f", ratio
                                    )
                                } ?: "—",
                                "volumen × media",
                                if ((quote.volumenRatio ?: 0.0) >= 1.5) Ambar else Cian
                            )
                        )
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Fuente: ${quote.fuente} · dato de " +
                            antigüedad(quote.datoEn, System.currentTimeMillis()) +
                            if (ultimoSondeoEn > 0) {
                                " · último sondeo " +
                                    antigüedad(ultimoSondeoEn, System.currentTimeMillis())
                            } else "",
                        color = TextoSuave, fontSize = 12.sp
                    )
                    if (def.categoria == Categoria.METALES ||
                        def.categoria == Categoria.ENERGIA
                    ) {
                        Text(
                            "Precio de futuro, no spot.",
                            color = Ambar, fontSize = 12.sp
                        )
                    }
                }
            }
        }
        item { TituloCuerpo26("Gráfico", "Velas y línea con serie real") }
        item {
            Tarjeta {
                // Fase 22: rangos en rejilla de 3 columnas (2 filas),
                // sin scroll lateral; mismo estado rango de antes.
                Rejilla22(
                    3,
                    listOf("1H", "24H", "7D", "30D", "6M", "1A").map { r ->
                        {
                            FilterChip(
                                modifier = Modifier.fillMaxWidth()
                                    .relieve1000(MotorDiseno.cian, RoundedCornerShape(12.dp), elevacion = 14),
                                selected = rango == r,
                                onClick = { rango = r },
                                label = { Text(r) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Cian,
                                    selectedLabelColor = Fondo,
                                    labelColor = TextoSuave
                                )
                            )
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
                when {
                    cargandoSerie && puntos.isEmpty() -> Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = Cian, modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Cargando gráfico…", color = TextoSuave)
                    }
                    errorSerie != null && puntos.isEmpty() -> Column {
                        Text(errorSerie!!, color = Ambar, fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { reintento++ },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Cian, contentColor = Fondo
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Reintentar", fontWeight = FontWeight.Bold) }
                    }
                    else -> {
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                    modifier = Modifier.relieve1000(MotorDiseno.cian, RoundedCornerShape(12.dp), elevacion = 14),
                                selected = verVelas,
                                onClick = { verVelas = true },
                                label = { Text("Velas") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Verde,
                                    selectedLabelColor = Fondo,
                                    labelColor = TextoSuave
                                )
                            )
                            FilterChip(
                    modifier = Modifier.relieve1000(MotorDiseno.cian, RoundedCornerShape(12.dp), elevacion = 14),
                                selected = !verVelas,
                                onClick = { verVelas = false },
                                label = { Text("Línea") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Cian,
                                    selectedLabelColor = Fondo,
                                    labelColor = TextoSuave
                                )
                            )
                            Chip("Verde alcista · Roja bajista", TextoSuave)
                        }
                        Spacer(Modifier.height(8.dp))
                        // Última vela viva con el precio actual (WS/sondeo).
                        val velasVivas = if (quote != null && velas.isNotEmpty()) {
                            actualizarVelaEnCurso(
                                velas, quote.precio, System.currentTimeMillis()
                            )
                        } else velas
                        if (verVelas && velasVivas.size >= 2) {
                            GraficoVelas(velasVivas)
                        } else {
                            GraficoGrande(
                                puntos,
                                (variacionRango ?: quote?.variacion24h ?: 0.0) >= 0
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth()) {
                            Text(
                                "Mín ${formatoPrecio(puntos.minOf { it.precio }, def.decimales)}",
                                color = TextoSuave, fontSize = 12.sp
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                if (verVelas) "${velas.size} velas · $rango"
                                else "${puntos.size} puntos · $rango",
                                color = TextoSuave, fontSize = 12.sp
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                "Máx ${formatoPrecio(puntos.maxOf { it.precio }, def.decimales)}",
                                color = TextoSuave, fontSize = 12.sp
                            )
                        }
                        if (cargandoSerie) {
                            Text(
                                "Actualizando gráfico…",
                                color = Cian, fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
        item {
            // Fase 22: sub-tarjetas Evidencia | Evolución de la lámina,
            // solo con datos reales ya cargados en esta pantalla.
            Subtarjetas22(
                izquierda = {
                    Column {
                        Text(
                            "EVIDENCIA", color = Cian, fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        FilaDato26("Fuente", quote?.fuente ?: def.fuente)
                        FilaDato26("Categoría", def.categoria.etiqueta)
                        FilaDato26("Unidad", def.unidad)
                        FilaDato26(
                            "Dato",
                            quote?.let {
                                antigüedad(it.datoEn, System.currentTimeMillis())
                            } ?: "sin dato"
                        )
                    }
                },
                derecha = {
                    Column {
                        Text(
                            "EVOLUCIÓN · $rango", color = Cian, fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        FilaDato26(
                            "Variación",
                            variacionRango?.let { formatoVariacion(it) } ?: "—",
                            if ((variacionRango ?: 0.0) >= 0) Verde else Rojo
                        )
                        FilaDato26(
                            "Mínimo",
                            if (puntos.isEmpty()) "—" else formatoPrecio(
                                puntos.minOf { it.precio }, def.decimales
                            )
                        )
                        FilaDato26(
                            "Máximo",
                            if (puntos.isEmpty()) "—" else formatoPrecio(
                                puntos.maxOf { it.precio }, def.decimales
                            )
                        )
                        FilaDato26(
                            if (verVelas) "Velas" else "Puntos",
                            if (verVelas) "${velas.size}" else "${puntos.size}"
                        )
                    }
                }
            )
        }
        item {
            Button(
                onClick = crearAlerta,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Verde, contentColor = Fondo
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    "🔔 Crear alerta de ${def.simbolo}",
                    fontWeight = FontWeight.Bold, fontSize = 15.sp
                )
            }
            Spacer(Modifier.height(6.dp))
            Spacer(Modifier.height(8.dp))
            val seguido = state.ajustes.seguidosExtraDefs().any { it.id == def.id } ||
                def.id in state.ajustes.activosActivos
            Button(
                onClick = {
                    if (def.id in state.ajustes.activosActivos &&
                        state.ajustes.seguidosExtraDefs().none { it.id == def.id }
                    ) {
                        vm.guardarAjustes(
                            state.ajustes.copy(
                                activosActivos =
                                    state.ajustes.activosActivos - def.id
                            )
                        )
                    } else if (!seguido) {
                        vm.alternarSeguido(def)
                    } else {
                        vm.alternarSeguido(def)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Tarjeta2,
                    contentColor = if (seguido) Ambar else Cian
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    if (seguido) "★ Siguiendo · tocar para dejar de seguir"
                    else "☆ Seguir este activo",
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                if (def.fuente == "Kraken") {
                    "Precio y vela en vivo por WebSocket público de Kraken " +
                        "con la app visible; si se desconecta, sondeo cada " +
                        "$sondeo s. En segundo plano se pausa."
                } else {
                    "El precio se consulta por sondeo cada $sondeo s solo " +
                        "mientras miras este activo (ajustable en Ajustes); " +
                        "no es streaming tick a tick y se pausa en segundo plano."
                },
                color = TextoSuave, fontSize = 12.sp
            )
        }
    }
}
