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
import androidx.compose.material3.Text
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
    FilterChip(
        selected = elegido, onClick = alPulsar,
        label = { Text(texto, fontSize = 12.sp) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Cian, selectedLabelColor = Fondo,
            containerColor = Tarjeta2, labelColor = TextoSuave
        )
    )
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
                Spacer(Modifier.height(8.dp))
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
                            selected = nodoSel == id,
                            onClick = { nodoSel = id; aristaSel = null },
                            label = { Text(simbolos[id] ?: id, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Cian,
                                selectedLabelColor = Fondo,
                                containerColor = Tarjeta2, labelColor = Texto
                            )
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                aristas.sortedByDescending { it.intensidad }.take(8).forEach { arista ->
                    Row(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (aristaSel == arista) Tarjeta2 else MotorDiseno.transparente
                            )
                            .clickable { aristaSel = arista; nodoSel = null }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(10.dp).clip(RoundedCornerShape(3.dp))
                                .background(colorArista(arista.tipo))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${simbolos[arista.desde] ?: arista.desde} ↔ " +
                                "${simbolos[arista.hasta] ?: arista.hasta} · " +
                                arista.tipo.etiqueta,
                            color = Texto, fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text("Ver detalle ›", color = Cian, fontSize = 12.sp)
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
                            "${formatoPrecio(q.precio, def.decimales)} ${def.unidad} · " +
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
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                aristaSel = arista; nodoSel = null
                            }.padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(9.dp).clip(RoundedCornerShape(3.dp))
                                    .background(colorArista(arista.tipo))
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "${simbolos[otro] ?: otro} · ${arista.tipo.etiqueta}",
                                color = Texto, fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text("›", color = Cian, fontSize = 14.sp)
                        }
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
                    Spacer(Modifier.height(6.dp))
                    Text(arista.evidencia, color = Texto, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Confianza: ${arista.confianza}\n" +
                            "Vigencia: ${arista.vigencia}\n" +
                            "Actualizada ${antigüedad(arista.actualizadaEn, ahora)}",
                        color = TextoSuave, fontSize = 12.sp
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
                Spacer(Modifier.height(8.dp))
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
                    Spacer(Modifier.height(6.dp))
                    val positivas = correlaciones.filter { it.coeficiente > 0 }
                        .sortedByDescending { it.coeficiente }.take(4)
                    val negativas = correlaciones.filter { it.coeficiente < 0 }
                        .sortedBy { it.coeficiente }.take(4)
                    (positivas + negativas).forEach { par ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${simbolos[par.a]} ↔ ${simbolos[par.b]}",
                                color = Texto, fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                formatoCoef(par.coeficiente),
                                color = colorCoef(par.coeficiente),
                                fontWeight = FontWeight.Bold, fontSize = 13.sp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                par.cambio?.let { "Δ ${formatoCoef(it)}" } ?: "Δ —",
                                color = TextoSuave, fontSize = 11.sp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "n=${par.muestras}",
                                color = TextoSuave, fontSize = 11.sp
                            )
                        }
                    }
                    Text(
                        "Δ = cambio frente a la ventana anterior de igual " +
                            "longitud; n = rendimientos diarios alineados.",
                        color = TextoSuave, fontSize = 11.sp
                    )
                }
            }
        }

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
                divergencias.forEach { d ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${simbolos[d.a]} ${formatoVariacion(d.variacionA)} ↔ " +
                                "${simbolos[d.b]} ${formatoVariacion(d.variacionB)}",
                            color = Texto, fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Chip("r30 ${formatoCoef(d.coeficiente30)}", Ambar)
                    }
                }
            }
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
                    Row(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (elegido) Tarjeta2 else MotorDiseno.transparente)
                            .clickable { expedienteSel = exp.id }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            exp.titulo, color = if (elegido) Texto else TextoSuave,
                            fontSize = 12.sp, modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(6.dp))
                        Chip(exp.estado.etiqueta, Cian)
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(9.dp).clip(RoundedCornerShape(3.dp))
                                    .background(colorArista(eslabon.arista.tipo))
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "${simbolos[eslabon.viaActivo]} → " +
                                    simbolos[eslabon.assetId],
                                color = Texto, fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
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
                Spacer(Modifier.height(8.dp))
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
                            containerColor = Cian, contentColor = Fondo
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Permitir notificaciones", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun GrafoCanvas(
    nodos: List<String>,
    etiquetas: Map<String, String>,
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
    BoxWithConstraints(Modifier.fillMaxWidth().height(340.dp)) {
        val anchoPx = constraints.maxWidth.toFloat()
        val altoPx = constraints.maxHeight.toFloat()
        val margenPx = with(densidad) { 42.dp.toPx() }
        val radioNodoPx = with(densidad) { 15.dp.toPx() }
        val radioToquePx = with(densidad) { 30.dp.toPx() }
        val toleranciaAristaPx = with(densidad) { 20.dp.toPx() }
        val textoPx = with(densidad) { 12.sp.toPx() }
        val posiciones = remember(nodos, anchoPx, altoPx) {
            val centro = Offset(anchoPx / 2, altoPx / 2)
            val radio = minOf(anchoPx, altoPx) / 2 - margenPx
            nodos.mapIndexed { i, id ->
                val angulo = 2 * PI * i / nodos.size - PI / 2
                id to Offset(
                    centro.x + (radio * cos(angulo)).toFloat(),
                    centro.y + (radio * sin(angulo)).toFloat()
                )
            }.toMap()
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
            for (arista in aristas) {
                val a = posiciones[arista.desde] ?: continue
                val b = posiciones[arista.hasta] ?: continue
                val elegida = aristaSel == arista
                drawLine(
                    color = colorArista(arista.tipo)
                        .copy(alpha = if (elegida) 0.95f else 0.18f + 0.45f * arista.intensidad.toFloat()),
                    start = a, end = b,
                    strokeWidth = if (elegida) 5f else 1f + 3f * arista.intensidad.toFloat()
                )
            }
            for ((id, pos) in posiciones) {
                val esActivo = id in etiquetas
                val elegido = nodoSel == id
                drawCircle(
                    color = if (elegido) Verde else if (esActivo) Cian else Ambar,
                    radius = if (elegido) radioNodoPx * 1.25f else radioNodoPx,
                    center = pos
                )
                drawCircle(color = Fondo, radius = radioNodoPx * 0.38f, center = pos)
                drawContext.canvas.nativeCanvas.drawText(
                    etiquetas[id] ?: id, pos.x, pos.y - radioNodoPx - 6f,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.rgb(230, 242, 255) /* MotorDiseno.textoMapa */
                        textSize = textoPx
                        textAlign = android.graphics.Paint.Align.CENTER
                        isFakeBoldText = elegido
                    }
                )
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
                                .border(1.dp, Borde, RoundedCornerShape(6.dp))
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
