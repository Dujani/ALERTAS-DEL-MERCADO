// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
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
import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Source
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.sin

// Paleta tal cual las láminas aprobadas (diseno-aprobado/01-05):
// negro azulado profundo, cian, verde fosforescente, rojo solo
// bajada/miedo y ámbar para avisos. Nada de colores inventados.
// Diccionario cromático central medido de píxeles de las 53 imágenes
// aprobadas (inventario y método en docs/CLONACION-DISENO.md).
val Fondo = MotorDiseno.fondo
val Tarjeta = MotorDiseno.tarjeta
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
    val ajustesAprendizaje: List<AjusteAprendizajeEntity> = emptyList(),
    // Fase 136: movimientos grandes reales ya cargados,
    // para sincronizar ballenas/exchange/cartera fria con
    // la vela de su hora en la grafica.
    val movimientosBallenas: List<MovimientoGrande> = emptyList()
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
        // Fase 88: tema espejo sincrono: al abrir, el contorno
        // ya sale con su color elegido, sin segundos del color
        // anterior mientras DataStore carga.
        runCatching {
            val p = app.getSharedPreferences("tema88",
                android.content.Context.MODE_PRIVATE)
            if (p.contains("color")) _state.update { st ->
                st.copy(ajustes = st.ajustes.copy(
                    colorContorno = p.getInt("color",
                        st.ajustes.colorContorno),
                    temaContorno = p.getInt("contorno",
                        st.ajustes.temaContorno),
                    temaAnchoControles = p.getInt("altura",
                        st.ajustes.temaAnchoControles),
                    temaFuente = p.getString("fuente",
                        st.ajustes.temaFuente)
                        ?: st.ajustes.temaFuente,
                    estiloFuente = p.getString("estilo",
                        st.ajustes.estiloFuente)
                        ?: st.ajustes.estiloFuente,
                    fuentePersonalizadaArchivo =
                        p.getString("archivo",
                            st.ajustes.fuentePersonalizadaArchivo)
                            ?: st.ajustes.fuentePersonalizadaArchivo))
            }
        }
        viewModelScope.launch {
            ajustesRepo.flujo.collect { a ->
                // Fase 56: si hay un guardado mas nuevo en curso, la
                // emision intermedia de DataStore no revierte la UI
                // (eso desincronizaba el ancho al arrastrar).
                if (ajustesPorGuardar56 == null)
                    _state.update { it.copy(ajustes = a) }
                appRef.getSharedPreferences("tema88",
                    android.content.Context.MODE_PRIVATE).edit()
                    .putInt("color", a.colorContorno)
                    .putInt("contorno", a.temaContorno)
                    .putInt("altura", a.temaAnchoControles)
                    .putString("fuente", a.temaFuente)
                    .putString("estilo", a.estiloFuente)
                    .putString("archivo",
                        a.fuentePersonalizadaArchivo).apply()
                Moneda56.aplicarCache(appRef, a.moneda)
                Idioma57.aplicar(appRef, a.idioma)
                if (!ModoCaptura.activo && Moneda56.necesitaDescarga())
                    viewModelScope.launch(Dispatchers.IO) {
                        Moneda56.descargar(appRef, a.moneda) }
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
            // Fase 54: el intervalo nuevo manda al momento, sin
            // esperar a que termine la espera anterior.
            var ultimaRevision54 = System.currentTimeMillis()
            while (true) {
                delay(5_000L)
                val min = _state.value.ajustes.intervaloMin
                val espera = (if (min <= 0) 15 else min) * 60_000L
                if (System.currentTimeMillis() - ultimaRevision54 >= espera) {
                    ultimaRevision54 = System.currentTimeMillis()
                    if (min > 0) actualizar()
                }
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
                // Fase 114: guardadas primero, por lotes en
                // segundo plano. El primer lote se pinta ya;
                // el resto entra sin bloquear ni cerrar.
                val primerLote = n.take(60)
                val expedientes = withContext(Dispatchers.Default) {
                    agruparExpedientes(primerLote,
                        System.currentTimeMillis())
                }
                _state.update {
                    it.copy(news = n, expedientes = expedientes,
                        cargando = false)
                }
                if (n.size > primerLote.size) {
                    viewModelScope.launch(Dispatchers.Default) {
                        try {
                            val todos = agruparExpedientes(n,
                                System.currentTimeMillis())
                            // Fase 116: prefetch en fondo de
                            // afectados e impacto para que al
                            // entrar a Noticias ya este listo.
                            NoticiasImpacto92.ordenadas(todos)
                            _state.update {
                                if (it.news === n || it.news.size == n.size)
                                    it.copy(expedientes = todos)
                                else it
                            }
                        } catch (_: Exception) { }
                    }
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
                    alRecibirNoticias = { itemsLote, estado ->
                        estados.add(estado)
                        _state.update { it.copy(estados = estados.toList()) }
                        // Fase 114: cada fuente que llega se
                        // pinta por lote en segundo plano; una
                        // fuente lenta no retrasa a las demas
                        // ni cierra la app.
                        if (itemsLote.isNotEmpty()) {
                            viewModelScope.launch(Dispatchers.Default) {
                                try {
                                    val previas = _state.value.news
                                    val enlaces = previas.map { it.enlace }.toSet()
                                    // Fase 116: duplicadas fuera
                                    // por enlace y titular antes
                                    // de agrupar el lote nuevo.
                                    val titulos = previas.map {
                                        normalizarTitulo(it.titulo) }
                                        .toHashSet()
                                    val nuevas = itemsLote.filter {
                                        it.enlace !in enlaces &&
                                            titulos.add(
                                                normalizarTitulo(
                                                    it.titulo)) }
                                    if (nuevas.isNotEmpty()) {
                                        val fusion = (nuevas + previas)
                                            .sortedByDescending {
                                                it.publicadoEn }
                                            .take(300)
                                        val exp = agruparExpedientes(
                                            fusion,
                                            System.currentTimeMillis())
                                        _state.update {
                                            it.copy(news = fusion,
                                                expedientes = exp,
                                                cargandoNoticias = false)
                                        }
                                    }
                                } catch (_: Exception) { }
                            }
                        }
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
                            // Fase 124: el ciclo de alertas de
                            // todo tipo tambien con la app
                            // abierta; antes solo corria en el
                            // servicio de Segundo Plano (apagado
                            // por defecto) y no llegaba nada.
                            runCatching {
                                Alertas101.ciclo(appRef, r.quotes)
                            }
                            // Fase 154: alertas del plan
                            // tambien con la app abierta.
                            runCatching {
                                AlertasPlan154.ciclo154(
                                    appRef, r.quotes)
                            }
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
                    val traducido = MotorTraduccion.traducir(item,
                        _state.value.ajustes.idioma)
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
                    val t = MotorTraduccion.traducirSuelto(evento.titulo,
                        destino = _state.value.ajustes.idioma)
                    if (t == null) evento else evento.copy(
                        tituloTraducido = t.first,
                        detalleTraducido = MotorTraduccion
                            .traducirSuelto(evento.detalle,
                                destino = _state.value.ajustes.idioma)
                                ?.first ?: "",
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
                // Fase 117: al cambiar el idioma elegido las
                // noticias visibles se retraducen a ese idioma
                // al momento (antes se limpiaba la cache sin
                // pintar ni volver a traducir).
                _state.update {
                    it.copy(news = news, expedientes = expedientes,
                        eventosMacro = it.eventosMacro.map { ev ->
                            ev.copy(tituloTraducido = "",
                                detalleTraducido = "",
                                idiomaDetectado = "") })
                }
                traducirPendientes()
                traducirCalendario()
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
                } + resultado.estados,
                movimientosBallenas = resultado.movimientos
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

    /** Fase 54: precios reales de un modulo de mercado completo.
     *  Fase 73: se aplican conforme llegan (los 50 botones del
     *  radar no esperan al lote completo de los diez mercados). */
    fun cargarMercado54(defs: List<AssetDef>) {
        if (ModoCaptura.activo || defs.isEmpty()) return
        // Fase 92: claves guardadas por Dujani para las
        // fuentes complemento con clave; sin clave no se
        // llaman y no se inventa su dato.
        Red.clavesPrecio92 = listOf(
            "coinmarketcap", "twelvedata", "alphavantage")
            .mapNotNull { id ->
                BovedaProveedores.leer(appRef, id)
                    ?.takeIf { it.isNotBlank() }?.let { id to it }
            }.toMap()
        fun aplicar73(quotes: List<Quote>) {
            if (quotes.isEmpty()) return
            _state.update { st ->
                val mapa = st.quotes.toMutableMap()
                quotes.forEach { mapa[it.assetId] = it }
                st.copy(quotes = mapa)
            }
        }
        viewModelScope.launch {
            try {
                val (quotes, _) = Red.quotesSeguidos(
                    defs, System.currentTimeMillis()) { parcial, _ ->
                    aplicar73(parcial)
                }
                aplicar73(quotes)
            } catch (_: Exception) { }
        }
    }

    private val mutexAjustes54 = kotlinx.coroutines.sync.Mutex()
    @Volatile private var ajustesPorGuardar56: Ajustes? = null
    fun guardarAjustes(a: Ajustes) {
        // Fase 103: al cambiar el idioma elegido, las
        // noticias se vuelven a traducir a ese idioma.
        val idiomaAnterior = _state.value.ajustes.idioma
        // Fase 54: aplicacion inmediata en la UI. Fase 56: guardado
        // coalescido en sincronia: al arrastrar un deslizador solo
        // se persiste el ultimo valor, sin cola de valores viejos
        // que luego reviertan el ancho aplicado.
        _state.update { it.copy(ajustes = a) }
        if (a.idioma != idiomaAnterior) vaciarCacheTraduccion()
        Fuentes54.espejo(appRef, a.temaFuente,
            a.fuentePersonalizadaArchivo)
        appRef.getSharedPreferences("tema88",
            android.content.Context.MODE_PRIVATE).edit()
            .putInt("color", a.colorContorno)
            .putInt("contorno", a.temaContorno)
            .putInt("altura", a.temaAnchoControles)
            .putString("fuente", a.temaFuente)
            .putString("estilo", a.estiloFuente)
            .putString("archivo", a.fuentePersonalizadaArchivo)
            .apply()
        val yaGuardando = ajustesPorGuardar56 != null
        ajustesPorGuardar56 = a
        if (yaGuardando) return
        viewModelScope.launch {
            mutexAjustes54.lock()
            try {
                while (true) {
                    val pendiente = ajustesPorGuardar56 ?: break
                    ajustesRepo.guardar(pendiente)
                    if (ajustesPorGuardar56 == pendiente)
                        ajustesPorGuardar56 = null
                }
            } finally { mutexAjustes54.unlock() }
        }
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

    /** Fase 63: eliminar una alerta disparada (tras
     *  confirmacion industrial); la lista se recarga sin ella. */
    fun borrarAlertaDisparada(descripcion: String, puntuacion: Int) {
        viewModelScope.launch {
            dao.borrarAlertaDisparada(descripcion, puntuacion)
            recargarAlertas()
        }
    }

    /** Fase 62: eliminar todas las reglas (tras confirmacion). */
    fun borrarTodasReglas() {
        viewModelScope.launch {
            dao.borrarTodasReglas()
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
        com.dujani.fenxi.seguridad.RegistroCierre113.instalar(this)
        pantallaCompleta()
        alertaInicialId = intent?.getLongExtra(EXTRA_ALERTA_ID, -1L)?.takeIf { it > 0 }
        expedienteInicialId = intent?.getStringExtra(EXTRA_EXPEDIENTE_ID)
        seccionInicial = intent?.getStringExtra(EXTRA_SECCION)
        pestanaInicial = intent?.getStringExtra("pestana")
        ejemploInicial = intent?.getBooleanExtra("ejemplo", false) == true
        ModoCaptura.activo = ejemploInicial
        // Fase 143: temporalidad de la grafica persistente
        // cargada antes de dibujar, para que al volver a
        // la grafica o reabrir la aplicacion siga la
        // elegida (5M, 4H o la que sea) y no 15M.
        com.dujani.fenxi.diseno.TemporalidadPersistente143
            .cargar(this)
        // Fase 119: copia clonada (paquete cambiado o firma
        // distinta) se detecta AL ABRIR: no arranca la
        // vigilancia ni la app, solo el cuadro COPIA
        // ALTERADA DETECTADA con donaciones impedidas.
        // Hasta la fase 117 solo se miraba la firma dentro
        // de donaciones y el clon abria normal.
        val copiaAlterada119 =
            com.dujani.fenxi.seguridad.Proteccion106
                .copiaAlterada(this)
        if (!copiaAlterada119) {
            // Fase 124: causa de que no llegara ninguna
            // notificacion: el permiso POST_NOTIFICATIONS
            // (Android 13+) nunca se pedia en tiempo de
            // ejecucion y Android descartaba todos los
            // avisos en silencio. Se pide al abrir; si ya
            // esta concedido no se muestra nada.
            if (!ejemploInicial &&
                Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    12401)
            }
            MotorAlertas.programarPeriodico(this)
            SegundoPlano98.reanudarSiDeseado(this)
        }
        setContent {
            MaterialTheme(
                // Fase 73: toda la aplicacion industrial. Esquema
                // completo y formas de placa octogonal en el tema
                // raiz: apartados, menus, submenus, dialogos,
                // botones, listas y controles existentes dejan el
                // morado/gris y la esquina redonda genericos de
                // Material. Solo capa visual, sin funciones nuevas.
                colorScheme = IndustrialGlobalUi.esquemaIndustrial73(),
                shapes = IndustrialGlobalUi.formasIndustriales73()
            ) {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.material3.LocalTextStyle provides
                        androidx.compose.material3.LocalTextStyle.current.copy(
                            // Fase 112: sin tamano declarado,
                            // descripcion; nada escapa del central.
                            fontSize = 13.sp,
                            fontFamily = Fuentes54.familiaEspejo(this@MainActivity)
                                ?: androidx.compose.ui.text.font.FontFamily.Default)) {
                if (copiaAlterada119) {
                    androidx.compose.foundation.layout.Column(
                        Modifier.fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        com.dujani.fenxi.ajustes
                            .AvisoCopiaAlterada109()
                    }
                } else PuertaSeguridad52 { App(
                    alertaInicialId = alertaInicialId,
                    expedienteInicialId = expedienteInicialId,
                    seccionInicial = seccionInicial,
                    pestanaInicial = pestanaInicial,
                    ejemploInicial = ejemploInicial
                ) } }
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

    override fun onStop() { super.onStop(); Seguridad52.alSalir() }
    override fun onStart() { super.onStart(); Seguridad52.alVolver(this) }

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
        val precioBase = when (activo.simbolo) { "BTC" -> 97842.0; "ETH" -> 3428.16; "ORO" -> 2914.30; "NASDAQ" -> 21376.85; "SOL" -> 214.0; "XRP" -> 2.41; else -> 100.0 * (idx + 1) }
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
            activo.id, precioBase, when (activo.simbolo) { "BTC" -> 2.84; "ETH" -> 1.67; "ORO" -> 0.42; "NASDAQ" -> -0.73; "SOL" -> -3.18; "XRP" -> 5.67; else -> if (idx % 3 == 0) -1.8 else 2.4 },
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
    // Fase 37: alertas de la imagen fase02-alertas, solo CI.
    val alertas = listOf(
        Triple("btc", 92, "CRITICO"), Triple("eth", 78, "ALTO"),
        Triple("sol", 64, "MODERADO"), Triple("xrp", 41, "BAJO")
    ).mapIndexed { i, (assetId, puntos, nivel) ->
        AlertaEntity(
            id = i + 1L, reglaId = i + 1L, assetId = assetId,
            descripcion = listOf(
                "Ruptura de resistencia + volumen elevado",
                "Caída bajo soporte clave",
                "Patrón alcista confirmado por IA",
                "Aumento de actividad en el mercado"
            )[i],
            precio = when (assetId) { "btc" -> 97384.20; "eth" -> 3482.16; "sol" -> 214.37; else -> 2.41 },
            valorObservado = 2.84, variacion1h = 0.6,
            variacion24h = listOf(2.84, -1.92, 4.16, 1.27)[i],
            puntuacion = puntos, nivel = nivel,
            desglose = "36.0;22.0;18.0;16.0|Patrón alcista·Aumento de volumen·RSI en zona positiva·Flujo en exchanges",
            fuente = "Ejemplo captura CI", datoEn = ahora,
            disparadaEn = ahora - listOf(2, 8, 15, 21)[i] * 60_000L,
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
            68, clasificacionMiedoCodicia(68), 62, ahora - 12_000, ahora - 12_000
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

    // Fase 43: reconstruccion desde cero cobre 001-048. El cuerpo
    // anterior (HeroFase24 + pantallas fases 1-42) ya no se compone.
    var pantalla43 by remember {
        mutableStateOf(
            seccionInicial?.removePrefix("PANTALLA_")?.takeIf { it.length == 3 }
                ?: InventarioPantallasCore.numeroInicial(
                    seccionInicial28(seccionInicial),
                    seccionInicial == "BALLENAS", seccionInicial == "SECCIONES",
                    seccionInicial == "TODO_MERCADO", false
                )
        )
    }
    // Fase 48: historial para retroceder dentro de la app.
    val historial48 = remember { mutableStateListOf<String>() }
    fun ir48(destino: String) {
        if (destino != pantalla43) {
            val nuevo = FormatoActualizacionCore.registrarHistorial57(
                historial48.toList(), pantalla43, destino)
            historial48.clear(); historial48.addAll(nuevo)
            pantalla43 = destino
        }
    }
    // Fase 57: boton atras y gesto de retroceso (predictive
    // back activado en el manifiesto) vuelven al momento
    // anterior exacto, sin salir de la app ni ir al menu
    // principal salvo que no haya historial.
    BackHandler {
        val destino = FormatoActualizacionCore.destinoAtras57(pantalla43, historial48.toList())
        if (historial48.isNotEmpty())
            historial48.removeAt(historial48.lastIndex)
        pantalla43 = destino
    }
    var def43Sel by remember { mutableStateOf(ACTIVOS[0]) }
    var alertaSel43 by remember { mutableStateOf(alertaInicialId ?: 0L) }
    var expedienteSel43 by remember { mutableStateOf(expedienteInicialId ?: "") }
    LaunchedEffect(pantalla43) {
        if (pantalla43 in listOf("015", "016", "017", "018", "026", "027", "028", "042")) {
            vm.asegurarSeries()
        }
        if (pantalla43 == "022" || pantalla43 == "047") vm.cargarCalendario()
        if (pantalla43 == "021") vm.cargarFlujos("XXBTZUSD", "BTC/USD")
    }
    val nav43 = Nav43(
        ir = { ir48(it) },
        abrirActivo = { def43Sel = it; ir48("004") },
        crearAlerta = { def43Sel = it; ir48("007") },
        verExpediente = { expedienteSel43 = it; ir48("011") },
        verAlerta = { alertaSel43 = it; ir48("008") }
    )
    // Fase 45: cada pantalla usa la piel exacta de su imagen 001-048.
    val tema48 = Tema48(state.ajustes.temaFuente,
        state.ajustes.temaContorno, state.ajustes.temaAnchoControles,
        state.ajustes.tamanoFuentePrincipal,
        state.ajustes.tamanoFuenteDescripcion,
        state.ajustes.colorContorno, state.ajustes.estiloFuente)
    // Fase 54: fuente personalizada descargada/subida aplicada
    // a todas las letras (LocalTextStyle + tipografia Material).
    val ctx54 = androidx.compose.ui.platform.LocalContext.current
    val familia54 = if (tema48.fuente == "PERSONALIZADA")
        Fuentes54.familia(ctx54, state.ajustes.fuentePersonalizadaArchivo)
            ?: TemaAjustesCore.familiaFuente("SISTEMA")
        else TemaAjustesCore.familiaFuente(tema48.fuente)
    if (tema48.fuente != "PERSONALIZADA") Fuentes54.typefaceActual = null
    val tipografia54 = androidx.compose.material3.Typography().let { t ->
        t.copy(
            displayLarge = t.displayLarge.copy(fontFamily = familia54, fontWeight = if (state.ajustes.estiloFuente == "BOLD") FontWeight.Bold else FontWeight.Normal, fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal),
            displayMedium = t.displayMedium.copy(fontFamily = familia54, fontWeight = if (state.ajustes.estiloFuente == "BOLD") FontWeight.Bold else FontWeight.Normal, fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal),
            displaySmall = t.displaySmall.copy(fontFamily = familia54, fontWeight = if (state.ajustes.estiloFuente == "BOLD") FontWeight.Bold else FontWeight.Normal, fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal),
            headlineLarge = t.headlineLarge.copy(fontFamily = familia54, fontWeight = if (state.ajustes.estiloFuente == "BOLD") FontWeight.Bold else FontWeight.Normal, fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal),
            headlineMedium = t.headlineMedium.copy(fontFamily = familia54, fontWeight = if (state.ajustes.estiloFuente == "BOLD") FontWeight.Bold else FontWeight.Normal, fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal),
            headlineSmall = t.headlineSmall.copy(fontFamily = familia54, fontWeight = if (state.ajustes.estiloFuente == "BOLD") FontWeight.Bold else FontWeight.Normal, fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal),
            titleLarge = t.titleLarge.copy(fontFamily = familia54, fontWeight = if (state.ajustes.estiloFuente == "BOLD") FontWeight.Bold else FontWeight.Normal, fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal),
            titleMedium = t.titleMedium.copy(fontFamily = familia54, fontWeight = if (state.ajustes.estiloFuente == "BOLD") FontWeight.Bold else FontWeight.Normal, fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal),
            titleSmall = t.titleSmall.copy(fontFamily = familia54, fontWeight = if (state.ajustes.estiloFuente == "BOLD") FontWeight.Bold else FontWeight.Normal, fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal),
            bodyLarge = t.bodyLarge.copy(fontFamily = familia54, fontWeight = if (state.ajustes.estiloFuente == "BOLD") FontWeight.Bold else FontWeight.Normal, fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal),
            bodyMedium = t.bodyMedium.copy(fontFamily = familia54, fontWeight = if (state.ajustes.estiloFuente == "BOLD") FontWeight.Bold else FontWeight.Normal, fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal),
            bodySmall = t.bodySmall.copy(fontFamily = familia54, fontWeight = if (state.ajustes.estiloFuente == "BOLD") FontWeight.Bold else FontWeight.Normal, fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal),
            labelLarge = t.labelLarge.copy(fontFamily = familia54, fontWeight = if (state.ajustes.estiloFuente == "BOLD") FontWeight.Bold else FontWeight.Normal, fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal),
            labelMedium = t.labelMedium.copy(fontFamily = familia54, fontWeight = if (state.ajustes.estiloFuente == "BOLD") FontWeight.Bold else FontWeight.Normal, fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal),
            labelSmall = t.labelSmall.copy(fontFamily = familia54, fontWeight = if (state.ajustes.estiloFuente == "BOLD") FontWeight.Bold else FontWeight.Normal, fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA") androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal))
    }
    CompositionLocalProvider(LocalPiel45 provides PielPantallasCore.porNumero(pantalla43),
        LocalTema48 provides tema48,
        androidx.compose.material3.LocalTextStyle provides
            androidx.compose.material3.LocalTextStyle.current.copy(
                // Fase 116: descripcion y campos de escritura
                // (monto libre de INVITAME incluido) con la
                // barra de descripcion, al momento.
                fontSize = Tamanos110.aplicado(
                    Tamanos110.DESCRIPCION, "", null,
                    tema48.tamanoPrincipal,
                    tema48.tamanoDescripcion).sp,
                fontFamily = familia54,
                // Fase 62: estilo de fuente elegido en FUENTES.
                fontWeight = if (state.ajustes.estiloFuente == "BOLD")
                    FontWeight.Bold else FontWeight.Normal,
                fontStyle = if (state.ajustes.estiloFuente == "ITÁLICA")
                    androidx.compose.ui.text.font.FontStyle.Italic
                else androidx.compose.ui.text.font.FontStyle.Normal)) {
    MaterialTheme(colorScheme =
        IndustrialGlobalUi.esquemaIndustrial73(tema48.colorContorno),
        typography = tipografia54,
        shapes = IndustrialGlobalUi.formasIndustriales73()) {
    Scaffold(
        containerColor = Color(0xFF000000),
        topBar = {
            CabeceraCobre42(
                numero = pantalla43,
                alertas = state.alertas.size, cargando = state.cargando,
                alActualizar = { vm.actualizar() },
                irAlertas = { ir48("006") }
            )
        },
        bottomBar = {
            // Navegacion exacta por imagen cobre: 001 Inicio/Radar/
            // Mercados/Alertas/Ajustes; 002 Radar; 003-004 Mercados;
            // resto Inicio/Senales/Alertas/Ajustes.
            Box(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)
                    .clip(forma42)
                    .background(Brush.verticalGradient(listOf(
                        IndustrialRetrofuturistaCore.metalOscuro,
                        IndustrialRetrofuturistaCore.fondoSecundario)))
                    .border(DisenoBarraSecciones52.contornoDp.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42)
                    .padding(horizontal = 6.dp).rellenoContorno69(6f)
            ) {
                TexturaMetal44(DisenoBarraSecciones52.texturaAlpha)
                MarcoMetal44()
                Row(Modifier.fillMaxWidth()) {
                    // Fase 103: NOTICIAS en la barra inferior
                    // en el lugar de OPORTUNIDAD; Oportunidad
                    // pasa a Secciones en orden alfabetico.
                    val navActual = when (pantalla43) {
                        "001" -> "INICIO"; "010" -> "NOTICIAS"
                        "003" -> "MERCADO"; "043" -> "SECCIONES"
                        "038" -> "AJUSTES"
                        else -> InventarioPantallasCore.porNumero(pantalla43).nav.uppercase()
                            .let { when (it) {
                                "SEÑALES" -> "SECCIONES"
                                "MERCADO" -> "MERCADO"
                                "OPORTUNIDADES" -> "SECCIONES"
                                "NOTICIAS" -> "NOTICIAS"
                                in TemaAjustesCore.barraInferior -> it
                                else -> "SECCIONES" } }
                    }
                    val apartados = listOf(
                        Triple("INICIO", Icons.Filled.Home, "001"),
                        Triple("NOTICIAS", Icons.Filled.Newspaper, "010"),
                        Triple("MERCADO", Icons.Filled.BarChart, "003"),
                        Triple("SECCIONES", Icons.Filled.GridView, "043"),
                        Triple("AJUSTES", Icons.Filled.Settings, "038")
                    )
                    apartados.forEach { (titulo, icono, destino) ->
                        val elegido = navActual == titulo
                        Box(
                            // Fase 68: ALTURA DE CONTORNOS
                            // tambien en la barra inferior.
                            Modifier.weight(1f).height(
                                AlturaContornosCore.altura68(56f,
                                    LocalTema48.current.alturaContornos).dp)
                                .clickable { ir48(destino) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (elegido) Box(
                                Modifier.matchParentSize().clip(forma42Chica)
                                    .background(Brush.verticalGradient(listOf(
                                        IndustrialRetrofuturistaCore.metalOscuro,
                                        IndustrialRetrofuturistaCore.superficieElevada)))
                                    .border(1.4.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica)
                            ) {
                                TexturaAcero47(.8f)
                                MarcoMetal44(forma42Chica)
                            }
                            // Fase 93: icono y palabra
                            // centrados y alineados a la misma
                            // altura que INICIO, MERCADO,
                            // SECCIONES y AJUSTES; OPORTUNIDAD
                            // en singular cabe en su contorno.
                            Column(Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
                                Box(contentAlignment = Alignment.TopEnd) {
                                    // Fase 79: campana como Inicio,
                                    // Senales, Secciones y Ajustes,
                                    // sin contorno extra.
                                    Icon(icono, titulo,
                                        tint = if (elegido) Ambar41 else TextoSuave,
                                        modifier = Modifier.size(25.dp))
                                }
                                Text(Idioma57.t(titulo),
                                    color = if (elegido) Ambar41 else TextoSuave,
                                    fontSize = 10.sp, maxLines = 1,
                                    softWrap = false,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                    fontWeight = if (elegido) FontWeight.ExtraBold
                                        else FontWeight.Normal)
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            FondoCobre41()
            Column(Modifier.fillMaxSize()) {
                val p43 = InventarioPantallasCore.porNumero(pantalla43)
                TituloPantalla42(if (pantalla43 == "049")
                    Pantalla42("049", "AUTO TRADING",
                        "Paper primero · dinero real bloqueado")
                    else Pantalla42(p43.numero, p43.titulo, p43.subtitulo))
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    PantallaCobre43(
                        numero = pantalla43, state = state, vm = vm, nav = nav43,
                        def = def43Sel, cambiarDef = { def43Sel = it },
                        alertaId = alertaSel43, expedienteId = expedienteSel43
                    )
                }
            }
        }
    }
    }
    // Fase 15: aviso de actualización encima de todo, como MicMask.
    AvisoActualizacion(pantalla43) { pantalla43 = "039" }
    }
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
fun Chip(texto: String, color: Color) {
    ChipRelieve(texto, color)
}

// ---------- Detalle de activo con gráfico (corrección 0.4.1) ----------

