package com.dujani.cryptoalert

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Hub

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private fun colorCoef(v: Double): Color = when {
    v >= 0.7 -> Verde
    v >= 0.4 -> MotorDiseno.turquesa
    v >= 0.2 -> Cian
    v > -0.2 -> TextoSuave
    v > -0.4 -> Ambar
    v > -0.7 -> MotorDiseno.naranjaAlto
    else -> Rojo
}

private fun colorArista(tipo: TipoArista): Color = when (tipo) {
    TipoArista.CORRELACION -> Verde
    TipoArista.COMENCION -> Cian
    TipoArista.ESTRUCTURAL -> Ambar
}

@Composable
private fun ChipVentana(texto: String, elegido: Boolean, alPulsar: () -> Unit) {
    Chip27(texto, Cian, elegido = elegido, alTocar = alPulsar)  // Fase 27
}

@Composable
fun PantallaIntermercado(
    state: UiState,
    vm: CryptoViewModel,
    abrirExpediente: (String) -> Unit
) {
    val context = LocalContext.current
    var ventana by remember { mutableStateOf(30) }
    var nodoSel by remember { mutableStateOf<String?>(null) }
    var aristaSel by remember { mutableStateOf<AristaGrafo?>(null) }
    var expedienteSel by remember { mutableStateOf<String?>(null) }
    var permiso by remember { mutableStateOf(Notificaciones.permisoConcedido(context)) }
    val lanzadorPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido -> permiso = concedido }

    val ahora = System.currentTimeMillis()
    val series = state.series
    val correlaciones = remember(series, ventana) {
        calcularCorrelaciones(series, ventana, ahora)
    }
    val correlaciones30 = remember(series) {
        calcularCorrelaciones(series, 30, ahora)
    }
    val aristas = remember(correlaciones30, state.expedientes) {
        construirAristas(correlaciones30, state.expedientes, ahora)
    }
    val simbolos = ACTIVOS.associate { it.id to it.simbolo }
    val variaciones = state.quotes.mapValues { it.value.variacion24h }
    val divergencias = remember(correlaciones30, variaciones, state.ajustes.umbralDivergenciaPct) {
        detectarDivergencias(correlaciones30, variaciones, state.ajustes.umbralDivergenciaPct)
    }
    val sinSerie = ACTIVOS.filter { def ->
        series.firstOrNull { it.assetId == def.id }?.suficiente != true
    }
    val entidadesTop = aristas
        .filter { it.desde !in simbolos }
        .groupBy { it.desde }
        .entries.sortedByDescending { it.value.size }
        .take(6).map { it.key }
    val nodos = ACTIVOS.map { it.id } + entidadesTop
    val expedientesConActivos = state.expedientes
        .filter { it.activos.isNotEmpty() }.take(6)
    val expedienteContagio = expedientesConActivos
        .firstOrNull { it.id == expedienteSel } ?: expedientesConActivos.firstOrNull()

    val estadoLista = rememberLazyListState()
    val alcance = rememberCoroutineScope()
    LaunchedEffect(nodoSel, aristaSel) {
        // El detalle va justo tras el grafo: llevarlo a la vista para
        // que tocar un círculo nunca parezca que no hace nada.
        if (nodoSel != null || aristaSel != null) {
            estadoLista.animateScrollToItem(3)
        }
    }
    LazyColumn(
        state = estadoLista,
        modifier = Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { TituloCuerpo26("Grafo y correlaciones", "Relaciones calculadas, no causalidad") }
        item { AvisoError(state) }
        item {
            EncabezadoReferencia(
                etiquetaFase = "FASE 4",
                tituloA = "INTER",
                tituloB = "MERCADO",
                subtitulo = "Mapa de relaciones entre activos y entidades",
                icono = Icons.Filled.Hub,
                tituloEnLinea = true
            )
        }
        item {
            Tarjeta {
                Text(
                    "RELACIONES CON EVIDENCIA",
                    color = Texto, fontWeight = FontWeight.Bold, fontSize = 14.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Correlación con rendimientos diarios reales " +
                        "(Kraken y Yahoo Finance). Correlación no es " +
                        "causalidad. Toca un nodo o una línea del grafo.",
                    color = TextoSuave, fontSize = 12.sp
                )
                Spacer(Modifier.height(8.dp))
                val descargada = series.maxOfOrNull { it.descargadaEn } ?: 0L
                Text(
                    if (series.isEmpty()) {
                        "Descargando series históricas… si no hay conexión, " +
                            "se dirá aquí sin inventar coeficientes."
                    } else {
                        "${series.size}/12 series diarias · descargadas " +
                            "${antigüedad(descargada, ahora)}" +
                            if (state.desdeCache) " (caché guardada)" else ""
                    },
                    color = if (series.isEmpty()) Ambar else Cian, fontSize = 12.sp
                )
                if (sinSerie.isNotEmpty() && series.isNotEmpty()) {
                    Text(
                        "Sin serie suficiente todavía: " +
                            sinSerie.joinToString { it.simbolo } +
                            ". Esos pares no muestran coeficiente.",
                        color = Ambar, fontSize = 12.sp
                    )
                }
                // Fase 22: trío con divisores, cifras reales del grafo.
                TrioStats22(
                    listOf(
                        Triple("${nodos.size}", "NODOS", Cian),
                        Triple("${aristas.size}", "RELACIONES", Verde),
                        Triple("${series.size}/12", "SERIES DIARIAS", Ambar)
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(7, 30, 90).forEach { v ->
                        ChipVentana("$v días", ventana == v) { ventana = v }
                    }
                }
            }
        }

        // ---------- Grafo ----------
        item {
            Tarjeta {
                Text(
                    "GRAFO INTERMERCADO",
                    color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TipoArista.entries.forEach { tipo ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(10.dp).clip(RoundedCornerShape(3.dp))
                                    .background(colorArista(tipo))
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(tipo.etiqueta, color = TextoSuave, fontSize = 10.sp)
                        }
                    }
                }
                GrafoCanvas(
                    nodos = nodos,
                    etiquetas = simbolos,
                    variaciones = variaciones,
                    precios = state.quotes.mapValues { it.value.precio },
                    aristas = aristas,
                    nodoSel = nodoSel,
                    aristaSel = aristaSel,
                    alTocarNodo = { nodoSel = it; aristaSel = null },
                    alTocarArista = { aristaSel = it; nodoSel = null }
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "O toca aquí, sin acertar en el círculo:",
                    color = TextoSuave, fontSize = 11.sp
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    nodos.forEach { id ->
                        FilterChip(
                    modifier = Modifier.relieve1000(MotorDiseno.cian, RoundedCornerShape(12.dp), elevacion = 14),
                            selected = nodoSel == id,
                            onClick = { nodoSel = id; aristaSel = null },
                            label = { Text(simbolos[id] ?: id, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Cian,
                                selectedLabelColor = Fondo,
                                containerColor = Color(0xFF000000), labelColor = Texto
                            )
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                aristas.sortedByDescending { it.intensidad }.take(8).forEach { arista ->
                    // Fase 22: fila densa de relación con intensidad real.
                    Box(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (aristaSel == arista) Tarjeta2
                                else MotorDiseno.transparente
                            )
                            .padding(horizontal = 6.dp)
                    ) {
                        FilaDensa22(
                            simbolo = simbolos[arista.desde] ?: arista.desde,
                            nombre = "${simbolos[arista.desde] ?: arista.desde} ↔ " +
                                (simbolos[arista.hasta] ?: arista.hasta),
                            subtitulo = arista.tipo.etiqueta +
                                " · Ver detalle ›",
                            valor = "${(arista.intensidad * 100).toInt()} %",
                            badge = "intensidad",
                            badgePositivo = true,
                            color = colorArista(arista.tipo),
                            alTocar = { aristaSel = arista; nodoSel = null },
                            miniGrafico = {
                                BarraSegmentada22(
                                    arista.intensidad.toFloat(),
                                    colorArista(arista.tipo), segmentos = 6
                                )
                            }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Verde: correlación 30 días |r| ≥ 0,35 · Cian: " +
                        "co-mención en expedientes · Ámbar: relación " +
                        "estructural conocida. Entidades: las más citadas " +
                        "con tus activos en las noticias actuales.",
                    color = TextoSuave, fontSize = 11.sp
                )
            }
        }

        // ---------- Detalle nodo / arista ----------
        if (nodoSel != null) {
            item {
                val id = nodoSel!!
                val def = ACTIVOS.firstOrNull { it.id == id }
                Tarjeta {
                    Text(
                        def?.let { "${it.simbolo} · ${it.nombre}" } ?: id,
                        color = Texto, fontWeight = FontWeight.Bold, fontSize = 15.sp
                    )
                    val q = state.quotes[id]
                    if (q != null && def != null) {
                        Text(
                            "${formatoPrecioActivo(def.unidad, q.precio, def.decimales)} ${codigoActivo(def.unidad)} · " +
                                formatoVariacion(q.variacion24h) + " (24 h)",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                    val serie = series.firstOrNull { it.assetId == id }
                    if (def != null) {
                        Text(
                            if (serie == null) "Sin serie histórica descargada todavía."
                            else "Serie: ${serie.puntos.size} días · ${serie.fuente} · " +
                                "descargada ${antigüedad(serie.descargadaEn, ahora)}",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    val relaciones = aristas
                        .filter { it.desde == id || it.hasta == id }
                        .sortedByDescending { it.intensidad }
                    if (relaciones.isEmpty()) {
                        Text(
                            "Sin relaciones apreciables con la evidencia actual.",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                    relaciones.take(10).forEach { arista ->
                        val otro = if (arista.desde == id) arista.hasta else arista.desde
                        FilaDensa22(
                            simbolo = simbolos[otro] ?: otro,
                            nombre = simbolos[otro] ?: otro,
                            subtitulo = arista.tipo.etiqueta + " · Ver detalle ›",
                            valor = "${(arista.intensidad * 100).toInt()} %",
                            badge = "intensidad",
                            badgePositivo = true,
                            color = colorArista(arista.tipo),
                            alTocar = { aristaSel = arista; nodoSel = null },
                            miniGrafico = {
                                BarraSegmentada22(
                                    arista.intensidad.toFloat(),
                                    colorArista(arista.tipo), segmentos = 6
                                )
                            }
                        )
                    }
                }
            }
        }
        if (aristaSel != null) {
            item {
                val arista = aristaSel!!
                Tarjeta {
                    Text(
                        "${simbolos[arista.desde] ?: arista.desde} ↔ " +
                            (simbolos[arista.hasta] ?: arista.hasta),
                        color = Texto, fontWeight = FontWeight.Bold, fontSize = 15.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Chip(arista.tipo.etiqueta, colorArista(arista.tipo))
                    Spacer(Modifier.height(8.dp))
                    // Fase 22: evidencia | confianza lado a lado.
                    Subtarjetas22(
                        izquierda = {
                            Column {
                                Text(
                                    "EVIDENCIA", color = TextoSuave,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    arista.evidencia, color = Texto,
                                    fontSize = 13.sp
                                )
                                Spacer(Modifier.height(6.dp))
                                BarraSegmentada22(
                                    arista.intensidad.toFloat(),
                                    colorArista(arista.tipo), segmentos = 10
                                )
                            }
                        },
                        derecha = {
                            Column {
                                Text(
                                    "CONFIANZA Y VIGENCIA",
                                    color = TextoSuave, fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Confianza: ${arista.confianza}\n" +
                                        "Vigencia: ${arista.vigencia}\n" +
                                        "Actualizada " +
                                        antigüedad(arista.actualizadaEn, ahora),
                                    color = TextoSuave, fontSize = 12.sp
                                )
                            }
                        }
                    )
                    val exps = state.expedientes.filter { it.id in arista.expedienteIds }
                    exps.take(4).forEach { exp ->
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "📰 ${exp.titulo} (${exp.estado.etiqueta}) ›",
                            color = Cian, fontSize = 12.sp,
                            modifier = Modifier.clickable { abrirExpediente(exp.id) }
                                .padding(vertical = 10.dp)
                        )
                    }
                }
            }
        }

        item { PanelMatriz25(correlaciones, ventana) }
        // ---------- Matriz de calor ----------
        item {
            Tarjeta {
                Text(
                    "MATRIZ DE CORRELACIONES · $ventana DÍAS",
                    color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Toca una celda para ver el par. «—» = sin muestras " +
                        "suficientes en esta ventana (mínimo " +
                        "${muestrasMinimas(ventana)} rendimientos alineados).",
                    color = TextoSuave, fontSize = 11.sp
                )
                TrioStats22(
                    listOf(
                        Triple("${correlaciones.size}", "PARES CON r", Cian),
                        Triple("$ventana", "DÍAS DE VENTANA", Verde),
                        Triple(
                            "${muestrasMinimas(ventana)}",
                            "MUESTRAS MÍNIMAS", Ambar
                        )
                    )
                )
                if (correlaciones.isEmpty()) {
                    Text(
                        "Todavía no hay pares con muestras suficientes en " +
                            "$ventana días. Prueba una ventana mayor o espera " +
                            "a que se descarguen las series.",
                        color = Ambar, fontSize = 12.sp
                    )
                } else {
                    MatrizCorrelaciones(correlaciones) { par ->
                        aristaSel = AristaGrafo(
                            desde = par.a, hasta = par.b,
                            tipo = TipoArista.CORRELACION,
                            intensidad = abs(par.coeficiente),
                            evidencia = "r = ${formatoCoef(par.coeficiente)} en " +
                                "${par.ventanaDias} días con ${par.muestras} " +
                                "rendimientos diarios alineados (${par.fuerza})." +
                                (par.cambio?.let {
                                    " Frente a la ventana anterior cambió " +
                                        formatoCoef(it) + "."
                                } ?: " Sin ventana anterior suficiente para comparar."),
                            confianza = if (par.muestras >= 20)
                                "Alta (muestras suficientes)" else "Media (muestras justas)",
                            vigencia = "Ventana de ${par.ventanaDias} días hasta hoy",
                            actualizadaEn = par.calculadaEn
                        )
                        nodoSel = null
                    }
                }
            }
        }

        // ---------- Más fuertes ----------
        if (correlaciones.isNotEmpty()) {
            item {
                Tarjeta {
                    Text(
                        "RELACIONES MÁS FUERTES · $ventana DÍAS",
                        color = TextoSuave, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    CabeceraTabla22(
                        listOf("PAR", "r", "Δ ANTERIOR", "|r|")
                    )
                    val positivas = correlaciones.filter { it.coeficiente > 0 }
                        .sortedByDescending { it.coeficiente }.take(4)
                    val negativas = correlaciones.filter { it.coeficiente < 0 }
                        .sortedBy { it.coeficiente }.take(4)
                    (positivas + negativas).forEach { par ->
                        // Fase 22: fila densa con barra segmentada de |r|.
                        FilaDensa22(
                            simbolo = simbolos[par.a] ?: par.a,
                            nombre = "${simbolos[par.a]} ↔ ${simbolos[par.b]}",
                            subtitulo = "${par.fuerza} · n=${par.muestras} " +
                                "rendimientos alineados",
                            valor = formatoCoef(par.coeficiente),
                            badge = par.cambio?.let {
                                "Δ ${formatoCoef(it)}"
                            } ?: "Δ —",
                            badgePositivo = (par.cambio ?: 0.0) >= 0,
                            color = colorCoef(par.coeficiente),
                            miniGrafico = {
                                BarraSegmentada22(
                                    abs(par.coeficiente).toFloat(),
                                    colorCoef(par.coeficiente), segmentos = 6
                                )
                            }
                        )
                    }
                    Text(
                        "Δ = cambio frente a la ventana anterior de igual " +
                            "longitud; n = rendimientos diarios alineados.",
                        color = TextoSuave, fontSize = 11.sp
                    )
                }
            }
        }

        item { PanelDivergencias25(divergencias, state.ajustes.umbralDivergenciaPct) }
        // ---------- Divergencias ----------
        item {
            Tarjeta {
                Text(
                    "DIVERGENCIAS DE HOY",
                    color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Pares con correlación de 30 días |r| ≥ 0,50 que hoy se " +
                        "mueven contra lo esperado, con ambos movimientos " +
                        "sobre tu umbral. A investigar: no es una " +
                        "oportunidad confirmada.",
                    color = TextoSuave, fontSize = 12.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.5, 1.0, 1.5, 2.0, 3.0).forEach { u ->
                        ChipVentana(
                            "${formatoCoef(u).removePrefix("+")} %",
                            state.ajustes.umbralDivergenciaPct == u
                        ) {
                            vm.guardarAjustes(
                                state.ajustes.copy(umbralDivergenciaPct = u)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (divergencias.isEmpty()) {
                    Text(
                        "Sin divergencias sobre el umbral con los datos actuales.",
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
                if (divergencias.isNotEmpty()) {
                    // Fase 22: rejilla de 2 columnas según la lámina.
                    val bloquesDiv: List<@Composable () -> Unit> =
                        divergencias.map { d ->
                            {
                                Subtarjeta22 {
                                    Column {
                                        Row(
                                            verticalAlignment =
                                                Alignment.CenterVertically
                                        ) {
                                            IconoVolumen22(
                                                simbolos[d.a] ?: d.a, Ambar,
                                                espec22("INTERMERCADO").iconoDp
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text(
                                                    "${simbolos[d.a]} ↔ " +
                                                        "${simbolos[d.b]}",
                                                    color = Texto,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    maxLines = 1,
                                                    overflow =
                                                        TextOverflow.Ellipsis
                                                )
                                                Badge22(
                                                    "r30 " +
                                                        formatoCoef(d.coeficiente30),
                                                    d.coeficiente30 >= 0
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            "${simbolos[d.a]} " +
                                                formatoVariacion(d.variacionA),
                                            color = if (d.variacionA >= 0) {
                                                Verde
                                            } else Rojo,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            "${simbolos[d.b]} " +
                                                formatoVariacion(d.variacionB),
                                            color = if (d.variacionB >= 0) {
                                                Verde
                                            } else Rojo,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        BarraSegmentada22(
                                            abs(d.coeficiente30).toFloat(),
                                            Ambar, segmentos = 10
                                        )
                                    }
                                }
                            }
                        }
                    Rejilla22(espec22("INTERMERCADO").columnasRejilla, bloquesDiv)
                }
            }
        }

        item {
            PanelContagio25(
                expedientesConActivos.size, aristas.size, expedienteContagio
            )
        }
        // ---------- Contagio desde un expediente ----------
        item {
            Tarjeta {
                Text(
                    "CADENA DE CONTAGIO DESDE UNA NOTICIA",
                    color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Elige un expediente reciente: se muestran los activos " +
                        "conectados por aristas con evidencia. La dirección " +
                        "potencial es solo una hipótesis con invalidación, " +
                        "nunca una señal de compra o venta.",
                    color = TextoSuave, fontSize = 12.sp
                )
                Spacer(Modifier.height(8.dp))
                if (expedientesConActivos.isEmpty()) {
                    Text(
                        "Sin expedientes con activos todavía; actualiza Noticias.",
                        color = Ambar, fontSize = 12.sp
                    )
                }
                expedientesConActivos.forEach { exp ->
                    val elegido = expedienteContagio?.id == exp.id
                    // Fila densa con el titular íntegro (sin truncar).
                    Row(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (elegido) Tarjeta2
                                else MotorDiseno.transparente
                            )
                            .clickable { expedienteSel = exp.id }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        IconoVolumen22(
                            exp.activos.firstOrNull()
                                ?.let { simbolos[it] ?: it } ?: "EXP",
                            if (elegido) Verde else Cian, 34
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                exp.titulo,
                                color = if (elegido) Texto else TextoSuave,
                                fontSize = 12.sp
                            )
                            Text(
                                exp.activos.joinToString {
                                    simbolos[it] ?: it
                                } + if (elegido) " · elegido" else "",
                                color = TextoSuave, fontSize = 11.sp
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Chip(exp.estado.etiqueta, Cian)
                            Spacer(Modifier.height(4.dp))
                            Badge22("${exp.fuentes.size} fuentes", elegido)
                        }
                    }
                }
                val exp = expedienteContagio
                if (exp != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Activos directos: " +
                            exp.activos.joinToString { simbolos[it] ?: it } +
                            " · tono ${exp.tono.lowercase()} (orientativo)",
                        color = TextoSuave, fontSize = 12.sp
                    )
                    val cadena = cadenaContagio(exp, aristas, simbolos)
                    if (cadena.isEmpty()) {
                        Text(
                            "Sin activos conectados con evidencia suficiente.",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                    cadena.take(6).forEach { eslabon ->
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Top) {
                            IconoVolumen22(
                                simbolos[eslabon.assetId] ?: eslabon.assetId,
                                colorArista(eslabon.arista.tipo), 34
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${simbolos[eslabon.viaActivo]} → " +
                                            simbolos[eslabon.assetId],
                                        color = Texto,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Badge22(
                                        eslabon.arista.tipo.etiqueta, true
                                    )
                                }
                                Text(
                                    eslabon.hipotesis,
                                    color = TextoSuave, fontSize = 12.sp
                                )
                                Text(
                                    "Evidencia: ${eslabon.arista.evidencia}",
                                    color = TextoSuave, fontSize = 11.sp
                                )
                                Spacer(Modifier.height(4.dp))
                                BarraSegmentada22(
                                    eslabon.arista.intensidad.toFloat(),
                                    colorArista(eslabon.arista.tipo),
                                    segmentos = 10
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Ver expediente completo ›",
                        color = Cian, fontSize = 12.sp,
                        modifier = Modifier.clickable { abrirExpediente(exp.id) }
                                .padding(vertical = 10.dp)
                    )
                }
            }
        }

        // ---------- Alerta de ruptura ----------
        item {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Alerta de ruptura de correlación",
                            color = Texto, fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            "Avisa si un par cambia su correlación de 30 " +
                                "días frente a la ventana anterior más que " +
                                "el umbral. Enfriamiento de 24 h por par.",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = state.ajustes.rupturaActiva,
                        onCheckedChange = { activa ->
                            vm.guardarAjustes(
                                state.ajustes.copy(rupturaActiva = activa)
                            )
                            if (activa && !permiso && Build.VERSION.SDK_INT >= 33) {
                                lanzadorPermiso.launch(
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Fondo, checkedTrackColor = Verde,
                            uncheckedThumbColor = TextoSuave,
                            uncheckedTrackColor = Tarjeta2
                        )
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.25, 0.35, 0.5).forEach { u ->
                        ChipVentana(
                            "Δ ≥ ${formatoCoef(u).removePrefix("+")}",
                            state.ajustes.rupturaUmbral == u
                        ) {
                            vm.guardarAjustes(state.ajustes.copy(rupturaUmbral = u))
                        }
                    }
                }
                val rupturasAhora = rupturasCorrelacion(
                    correlaciones30, state.ajustes.rupturaUmbral
                )
                TrioStats22(
                    listOf(
                        Triple(
                            "${rupturasAhora.size}", "PARES SOBRE UMBRAL",
                            if (rupturasAhora.isEmpty()) Verde else Ambar
                        ),
                        Triple(
                            "Δ " + formatoCoef(state.ajustes.rupturaUmbral)
                                .removePrefix("+"),
                            "UMBRAL ELEGIDO", Cian
                        ),
                        Triple("24 h", "ENFRIAMIENTO POR PAR", Texto)
                    )
                )
                Text(
                    if (rupturasAhora.isEmpty()) {
                        "Ahora mismo ningún par supera ese cambio."
                    } else {
                        "Ahora superarían el umbral: " + rupturasAhora.joinToString {
                            "${simbolos[it.a]}↔${simbolos[it.b]} " +
                                "Δ${formatoCoef(it.cambio ?: 0.0)}"
                        }
                    },
                    color = TextoSuave, fontSize = 12.sp
                )
                if (state.ajustes.rupturaActiva && !permiso) {
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= 33) {
                                lanzadorPermiso.launch(
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF000000), contentColor = Cian
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("PERMITIR NOTIFICACIONES", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun GrafoCanvas(
    nodos: List<String>,
    etiquetas: Map<String, String>,
    variaciones: Map<String, Double> = emptyMap(),
    precios: Map<String, Double> = emptyMap(),
    aristas: List<AristaGrafo>,
    nodoSel: String?,
    aristaSel: AristaGrafo?,
    alTocarNodo: (String) -> Unit,
    alTocarArista: (AristaGrafo) -> Unit
) {
    // Corrección 0.4.1: antes radio y toque iban en píxeles crudos
    // (nodo de 13 px y acierto de 44 px: en un RedMagic denso eso es
    // un círculo de ~4 dp imposible de tocar). Ahora todo en dp.
    val densidad = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxWidth().height(430.dp)) {
        val anchoPx = constraints.maxWidth.toFloat()
        val altoPx = constraints.maxHeight.toFloat()
        val margenPx = with(densidad) { 42.dp.toPx() }
        val radioNodoPx = with(densidad) { 23.dp.toPx() }
        val radioToquePx = with(densidad) { 30.dp.toPx() }
        val toleranciaAristaPx = with(densidad) { 20.dp.toPx() }
        val textoPx = with(densidad) { 12.sp.toPx() }
        val posiciones = remember(nodos, anchoPx, altoPx) {
            // Tal cual la imagen OMEGA: BTC grande en el centro y los
            // demás nodos en círculo alrededor, con diseño en círculos.
            val centro = Offset(anchoPx / 2, altoPx / 2)
            val central = nodos.firstOrNull { etiquetas[it] == "BTC" || it == "btc" }
                ?: nodos.firstOrNull()
            val resto = nodos.filter { it != central }
            val rx = anchoPx / 2 - margenPx
            val ry = altoPx / 2 - margenPx * 0.7f
            buildMap {
                if (central != null) put(central, centro)
                resto.forEachIndexed { i, id ->
                    val angulo = 2 * PI * i / resto.size.coerceAtLeast(1) - PI / 2
                    put(id, Offset(
                        centro.x + (rx * cos(angulo)).toFloat(),
                        centro.y + (ry * sin(angulo)).toFloat()
                    ))
                }
            }
        }
        val posicionesPar = remember(posiciones) {
            posiciones.mapValues { it.value.x to it.value.y }
        }
        Canvas(
            Modifier.fillMaxSize().pointerInput(nodos, aristas, posiciones) {
                detectTapGestures { toque ->
                    val nodo = nodoEnToque(
                        posicionesPar, toque.x, toque.y, radioToquePx
                    )
                    if (nodo != null) {
                        alTocarNodo(nodo)
                        return@detectTapGestures
                    }
                    val arista = aristaEnToque(
                        aristas, posicionesPar, toque.x, toque.y,
                        toleranciaAristaPx
                    )
                    if (arista != null) alTocarArista(arista)
                }
            }
        ) {
            // Mapa mundial de puntos neón atrás, como la imagen:
            // continentes aproximados con puntos luminosos.
            val continentes = listOf(
                Triple(0.16f, 0.30f, 0.13f), Triple(0.24f, 0.62f, 0.08f),
                Triple(0.50f, 0.28f, 0.10f), Triple(0.53f, 0.55f, 0.11f),
                Triple(0.72f, 0.32f, 0.16f), Triple(0.84f, 0.66f, 0.07f)
            )
            var semillaMapa = 41
            for ((cx, cy, rr) in continentes) {
                repeat(260) {
                    semillaMapa = (semillaMapa * 1103515245 + 12345) and 0x7fffffff
                    val u = (semillaMapa % 1000) / 1000f
                    semillaMapa = (semillaMapa * 1103515245 + 12345) and 0x7fffffff
                    val v = (semillaMapa % 1000) / 1000f
                    val dx = (u - 0.5f) * 2f; val dy = (v - 0.5f) * 2f
                    if (dx * dx + dy * dy * 1.8f < 1f) {
                        drawCircle(
                            if (it % 4 == 0) MotorDiseno.verde.copy(alpha = 0.5f)
                            else MotorDiseno.cian.copy(alpha = 0.42f),
                            radius = 1.9f,
                            center = Offset(
                                size.width * (cx + dx * rr),
                                size.height * (cy + dy * rr * 0.8f)
                            )
                        )
                    }
                }
            }
            // Fondo realista OMEGA: hexágonos, anillos orbitales y glow.
            val centroG = Offset(size.width / 2, size.height / 2)
            for (f in listOf(0.98f, 0.78f, 0.58f, 0.38f)) {
                drawCircle(MotorDiseno.cian.copy(alpha = 0.10f), size.minDimension / 2 * f, centroG,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(1.6f))
            }
            fun hexG(c: Offset, r: Float, color: Color, g: Float) {
                val ruta = androidx.compose.ui.graphics.Path()
                for (i in 0..5) {
                    val a = PI / 3 * i - PI / 2
                    val x = c.x + (cos(a) * r).toFloat(); val y = c.y + (sin(a) * r).toFloat()
                    if (i == 0) ruta.moveTo(x, y) else ruta.lineTo(x, y)
                }
                ruta.close(); drawPath(ruta, color, style = androidx.compose.ui.graphics.drawscope.Stroke(g))
            }
            hexG(centroG, size.minDimension * 0.46f, MotorDiseno.cian.copy(alpha = 0.16f), 2.2f)
            hexG(centroG, size.minDimension * 0.36f, MotorDiseno.verde.copy(alpha = 0.12f), 1.8f)
            hexG(Offset(size.width * 0.08f, size.height * 0.12f), 34f, MotorDiseno.cian.copy(alpha = 0.18f), 1.6f)
            hexG(Offset(size.width * 0.93f, size.height * 0.88f), 40f, MotorDiseno.verde.copy(alpha = 0.14f), 1.6f)
            drawCircle(
                androidx.compose.ui.graphics.Brush.radialGradient(
                    listOf(MotorDiseno.cian.copy(alpha = 0.14f), Color.Transparent),
                    center = centroG, radius = size.minDimension * 0.55f
                ), size.minDimension * 0.55f, centroG
            )
            for (arista in aristas) {
                val a = posiciones[arista.desde] ?: continue
                val b = posiciones[arista.hasta] ?: continue
                val elegida = aristaSel == arista
                // Arista con glow acumulado: halo ancho, núcleo y brillo.
                val colA = colorArista(arista.tipo)
                val alfaA = if (elegida) 0.95f else 0.25f + 0.55f * arista.intensidad.toFloat()
                val anchoA = if (elegida) 6f else 1.6f + 3.6f * arista.intensidad.toFloat()
                drawLine(colA.copy(alpha = alfaA * 0.22f), a, b, strokeWidth = anchoA * 4.2f)
                drawLine(colA.copy(alpha = alfaA * 0.45f), a, b, strokeWidth = anchoA * 2.1f)
                drawLine(colA.copy(alpha = alfaA), a, b, strokeWidth = anchoA)
                drawLine(MotorDiseno.blanco.copy(alpha = alfaA * 0.55f), a, b, strokeWidth = anchoA * 0.35f)
                // Signo y coeficiente sobre la línea, como la imagen.
                val coef = Regex("r = ([+-]?[0-9]+[.,][0-9]+)").find(arista.evidencia)?.groupValues?.get(1)
                if (coef != null) {
                    val medio = Offset((a.x + b.x) / 2, (a.y + b.y) / 2)
                    drawContext.canvas.nativeCanvas.drawText(
                        coef, medio.x, medio.y - 6f,
                        android.graphics.Paint().apply { typeface = Fuentes54.typefaceActual
                            color = if (coef.startsWith("-")) android.graphics.Color.rgb(255, 90, 110)
                                else android.graphics.Color.rgb(80, 255, 170)
                            textSize = textoPx * 0.85f
                            textAlign = android.graphics.Paint.Align.CENTER
                            isFakeBoldText = true
                            setShadowLayer(6f, 0f, 0f, color)
                        }
                    )
                }
            }
            for ((id, pos) in posiciones) {
                val esActivo = id in etiquetas
                val elegido = nodoSel == id
                // Nodo esfera cristal/metal realista: sombra, glow,
                // degradado radial, bisel, anillo y reflejo especular.
                val colN = if (elegido) Verde else if (esActivo) Cian else Ambar
                val rN = when { etiquetas[id] == "BTC" || id == "btc" -> radioNodoPx * 1.65f; elegido -> radioNodoPx * 1.18f; else -> radioNodoPx }
                drawCircle(MotorDiseno.negro.copy(alpha = 0.65f), rN * 1.05f, Offset(pos.x, pos.y + rN * 0.35f))
                drawCircle(colN.copy(alpha = 0.10f), rN * 1.55f, pos)
                drawCircle(colN.copy(alpha = 0.16f), rN * 1.28f, pos)
                drawCircle(
                    androidx.compose.ui.graphics.Brush.radialGradient(
                        listOf(colN.copy(alpha = 0.55f), MotorDiseno.cristalOscuro, MotorDiseno.negro),
                        center = Offset(pos.x - rN * 0.35f, pos.y - rN * 0.4f),
                        radius = rN * 1.5f
                    ), rN, pos
                )
                drawCircle(colN.copy(alpha = 0.9f), rN, pos,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(2.4f))
                drawCircle(MotorDiseno.blanco.copy(alpha = 0.5f), rN * 0.82f, pos,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(1.2f))
                drawCircle(MotorDiseno.blanco.copy(alpha = 0.75f), rN * 0.13f,
                    Offset(pos.x - rN * 0.38f, pos.y - rN * 0.42f))
                drawCircle(color = Fondo, radius = radioNodoPx * 0.30f, center = pos)
                drawCircle(colN, radius = radioNodoPx * 0.16f, center = pos)
                val esCentral = (etiquetas[id] == "BTC" || id == "btc")
                val pintura = android.graphics.Paint().apply { typeface = Fuentes54.typefaceActual
                    color = android.graphics.Color.rgb(240, 252, 255)
                    textAlign = android.graphics.Paint.Align.CENTER
                    isFakeBoldText = true
                    setShadowLayer(7f, 0f, 0f, android.graphics.Color.rgb(30, 216, 255))
                }
                pintura.textSize = textoPx * if (esCentral) 1.35f else 0.95f
                drawContext.canvas.nativeCanvas.drawText(
                    etiquetas[id] ?: id, pos.x,
                    pos.y - if (esCentral) rN * 0.28f else rN * 0.08f, pintura
                )
                val precioN = precios[id]
                if (esCentral && precioN != null) {
                    pintura.textSize = textoPx * 1.05f
                    drawContext.canvas.nativeCanvas.drawText(
                        "$" + "%,.0f".format(precioN), pos.x, pos.y + rN * 0.22f, pintura
                    )
                }
                val varN = variaciones[id]
                if (varN != null) {
                    pintura.color = if (varN >= 0) android.graphics.Color.rgb(60, 255, 150)
                        else android.graphics.Color.rgb(255, 90, 110)
                    pintura.textSize = textoPx * 0.85f
                    drawContext.canvas.nativeCanvas.drawText(
                        (if (varN >= 0) "+" else "") + "%.2f%%".format(varN),
                        pos.x, pos.y + rN * (if (esCentral) 0.58f else 0.42f), pintura
                    )
                }
            }
        }
    }
}

@Composable
private fun MatrizCorrelaciones(
    correlaciones: List<CorrelacionPar>,
    alTocar: (CorrelacionPar) -> Unit
) {
    val porPar = correlaciones.associateBy { setOf(it.a, it.b) }
    Column(Modifier.horizontalScroll(rememberScrollState())) {
        Row {
            Box(Modifier.width(72.dp))
            ACTIVOS.forEach { def ->
                Text(
                    def.simbolo.take(6), color = TextoSuave, fontSize = 9.sp,
                    modifier = Modifier.width(54.dp).padding(2.dp)
                )
            }
        }
        ACTIVOS.forEach { fila ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    fila.simbolo.take(6), color = TextoSuave, fontSize = 9.sp,
                    modifier = Modifier.width(72.dp).padding(2.dp)
                )
                ACTIVOS.forEach { columna ->
                    if (fila.id == columna.id) {
                        Box(
                            Modifier.width(54.dp).height(42.dp).padding(1.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Tarjeta2),
                            contentAlignment = Alignment.Center
                        ) { Text("1,00", color = TextoSuave, fontSize = 10.sp) }
                    } else {
                        val par = porPar[setOf(fila.id, columna.id)]
                        Box(
                            Modifier.width(54.dp).height(42.dp).padding(1.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    par?.let {
                                        colorCoef(it.coeficiente)
                                            .copy(alpha = 0.16f + 0.5f * abs(it.coeficiente).toFloat())
                                    } ?: MotorDiseno.transparente
                                )
                                .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(6.dp))
                                .clickable(enabled = par != null) {
                                    if (par != null) alTocar(par)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                par?.let {
                                    formatoCoef(it.coeficiente).replace(".", ",")
                                } ?: "—",
                                color = if (par != null) Texto else TextoSuave,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
