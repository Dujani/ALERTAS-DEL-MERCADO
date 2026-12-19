package com.dujani.cryptoalert

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

fun colorNivel(nivel: NivelAlerta): Color = when (nivel) {
    NivelAlerta.CRITICO -> Rojo
    NivelAlerta.ALTO -> MotorDiseno.naranjaAlto
    NivelAlerta.MODERADO -> Ambar
    NivelAlerta.BAJO -> Cian
    NivelAlerta.INFORMATIVO -> TextoSuave
}

@Composable
fun Medidor(puntuacion: Int, nivel: NivelAlerta, modifier: Modifier = Modifier) {
    val color = colorNivel(nivel)
    Box(modifier.size(72.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val trazo = 9.dp.toPx()
            drawArc(
                color = Borde, startAngle = 135f, sweepAngle = 270f, useCenter = false,
                topLeft = Offset(trazo / 2, trazo / 2),
                size = Size(size.width - trazo, size.height - trazo),
                style = Stroke(width = trazo, cap = StrokeCap.Round)
            )
            drawArc(
                color = color, startAngle = 135f,
                sweepAngle = 270f * (puntuacion.coerceIn(0, 100) / 100f),
                useCenter = false,
                topLeft = Offset(trazo / 2, trazo / 2),
                size = Size(size.width - trazo, size.height - trazo),
                style = Stroke(width = trazo, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$puntuacion", color = Texto, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text("/100", color = TextoSuave, fontSize = 10.sp)
        }
    }
}

private enum class PestanaAlertas(val etiqueta: String) {
    ALERTAS("Alertas"), REGLAS("Reglas"), HISTORIAL("Historial")
}

@Composable
fun PantallaAlertas(
    state: UiState,
    vm: CryptoViewModel,
    alertaInicialId: Long? = null,
    pestanaInicial: String = "Alertas",
    crearParaActivo: String? = null,
    alConsumirCrear: () -> Unit = {}
) {
    val context = LocalContext.current
    var pestana by remember {
        mutableStateOf(
            PestanaAlertas.entries.firstOrNull { it.etiqueta == pestanaInicial }
                ?: PestanaAlertas.ALERTAS
        )
    }
    var detalleId by remember { mutableStateOf<Long?>(null) }
    var editando by remember { mutableStateOf<Regla?>(null) }
    var creando by remember { mutableStateOf(false) }
    var filtroNivel by remember { mutableStateOf<NivelAlerta?>(null) }
    var permiso by remember { mutableStateOf(Notificaciones.permisoConcedido(context)) }
    val lanzadorPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido -> permiso = concedido }

    LaunchedEffect(crearParaActivo) {
        if (crearParaActivo != null) {
            creando = true
            pestana = PestanaAlertas.REGLAS
        }
    }
    LaunchedEffect(alertaInicialId) {
        if (alertaInicialId != null) {
            detalleId = alertaInicialId
            pestana = PestanaAlertas.ALERTAS
        }
    }

    val detalle = state.alertas.firstOrNull { it.id == detalleId }
    if (detalle != null) {
        DetalleAlerta(state, detalle) { detalleId = null }
        return
    }
    if (creando || editando != null) {
        key(editando?.id ?: -1L) {
            EditorRegla(
                state = state,
                existente = editando,
                assetInicial = crearParaActivo,
                alGuardar = { regla ->
                    vm.guardarRegla(regla)
                    creando = false
                    editando = null
                    alConsumirCrear()
                    pestana = PestanaAlertas.REGLAS
                    if (!permiso && Build.VERSION.SDK_INT >= 33) {
                        lanzadorPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                alCancelar = { creando = false; editando = null; alConsumirCrear() }
            )
        }
        return
    }

    val hoy = state.alertas.count {
        System.currentTimeMillis() - it.disparadaEn < 24 * 3600_000L
    }
    val criticas = state.alertas.count { it.nivel == NivelAlerta.CRITICO.name }
    val alcistas = state.alertas.count { it.variacion24h >= 0 }
    val bajistas = state.alertas.size - alcistas
    val puntuacionActual = state.alertas.maxOfOrNull { it.puntuacion } ?: 0
    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { TituloCuerpo21("Reglas y alertas", "Precio, variación y volumen reales") }
        item {
            EncabezadoReferencia(
                etiquetaFase = "FASE 2 · ALERTAS",
                tituloA = "Centro de",
                tituloB = "Alertas",
                subtitulo = "Niveles, puntuación y alertas activas en tiempo real.",
                chip = "● IA ACTIVA",
                icono = Icons.Filled.Notifications
            )
        }
        item {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "⬡ NIVELES DE ALERTA", color = Texto,
                        fontWeight = FontWeight.ExtraBold, fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    ChipRelieve("5 NIVELES", Cian)
                }
                Spacer(Modifier.height(8.dp))
                listOf(
                    Triple(NivelAlerta.INFORMATIVO, Cian, "Solo información"),
                    Triple(NivelAlerta.BAJO, Verde, "Movimiento leve"),
                    Triple(NivelAlerta.MODERADO, Ambar, "Vigilar el activo"),
                    Triple(NivelAlerta.ALTO, MotorDiseno.ambar, "Señal relevante"),
                    Triple(NivelAlerta.CRITICO, Rojo, "Acción inmediata")
                ).forEach { (nivel, color, detalle) ->
                    Row(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(color.copy(alpha = 0.07f))
                            .border(0.7.dp, color.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("●", color = color, fontSize = 13.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            nivel.etiqueta, color = color,
                            fontWeight = FontWeight.Bold, fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(detalle, color = TextoSuave, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(5.dp))
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1.15f)) {
                    Tarjeta {
                        Row {
                            Text(
                                "PUNTUACIÓN DE ALERTA", color = TextoSuave,
                                fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text("0 — 100", color = TextoSuave, fontSize = 11.sp)
                        }
                        Box(
                            Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            AnilloPuntuacion(
                                puntuacionActual,
                                colorNivel(
                                    NivelAlerta.entries.lastOrNull {
                                        puntuacionActual >= it.minimo
                                    } ?: NivelAlerta.INFORMATIVO
                                ),
                                118
                            )
                        }
                        Text(
                            "ACTUAL · Mide la fuerza y probabilidad de la señal según IA.",
                            color = TextoSuave, fontSize = 11.sp
                        )
                    }
                }
                Box(Modifier.weight(1f)) {
                    Tarjeta {
                        Text(
                            "▥ RESUMEN", color = Texto,
                            fontWeight = FontWeight.ExtraBold, fontSize = 13.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            EstadisticaReferencia(
                                Icons.Filled.Notifications, "$hoy",
                                "ALERTAS HOY", Cian, Modifier.weight(1f)
                            )
                            EstadisticaReferencia(
                                Icons.Filled.Notifications, "$criticas",
                                "CRÍTICAS", Rojo, Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            EstadisticaReferencia(
                                Icons.Filled.Notifications, "$alcistas",
                                "ALCISTAS", Verde, Modifier.weight(1f)
                            )
                            EstadisticaReferencia(
                                Icons.Filled.Notifications, "$bajistas",
                                "BAJISTAS", Rojo, Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
        item {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Notifications, "Alertas", tint = Cian)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Vigilancia en segundo plano", color = Texto,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Revisa cada 15 minutos con conexión (mínimo real de Android) y al abrir " +
                        "la app. El 24/7 real exige tu servidor y Firebase (fase 7). " +
                        "Sin conexión no se dispara nada con datos viejos.",
                    color = TextoSuave, fontSize = 12.sp
                )
                val ultima = state.evaluaciones.firstOrNull()
                if (ultima != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Última evaluación: ${formatoHora(ultima.evaluadaEn)} " +
                            "(${antigüedad(ultima.evaluadaEn, System.currentTimeMillis())}, " +
                            "${ultima.origen}) · ${ultima.detalle} · " +
                            "disparadas: ${ultima.disparadas}",
                        color = Cian, fontSize = 12.sp
                    )
                }
            }
        }
        if (!permiso && Build.VERSION.SDK_INT >= 33) {
            item {
                Tarjeta {
                    Text(
                        "Las notificaciones están sin permiso: las alertas se guardan en la app, " +
                            "pero el teléfono no avisará.",
                        color = Ambar, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    BotonNeon("Permitir notificaciones") {
                        lanzadorPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PestanaAlertas.entries.forEach { p ->
                    FilterChip(
                    modifier = Modifier.relieve1000(MotorDiseno.cian, RoundedCornerShape(12.dp), elevacion = 14),
                        selected = pestana == p,
                        onClick = { pestana = p },
                        label = {
                            Text(
                                when (p) {
                                    PestanaAlertas.ALERTAS -> "Alertas (${state.alertas.size})"
                                    PestanaAlertas.REGLAS -> "Reglas (${state.reglas.size})"
                                    PestanaAlertas.HISTORIAL -> "Historial"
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
        }

        when (pestana) {
            PestanaAlertas.ALERTAS -> {
                item {
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                    modifier = Modifier.relieve1000(MotorDiseno.cian, RoundedCornerShape(12.dp), elevacion = 14),
                            selected = filtroNivel == null,
                            onClick = { filtroNivel = null },
                            label = { Text("Todas") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Cian, selectedLabelColor = Fondo,
                                labelColor = TextoSuave
                            )
                        )
                        NivelAlerta.entries.reversed().forEach { nivel ->
                            val cuantas = state.alertas.count { it.nivel == nivel.name }
                            FilterChip(
                    modifier = Modifier.relieve1000(MotorDiseno.cian, RoundedCornerShape(12.dp), elevacion = 14),
                                selected = filtroNivel == nivel,
                                onClick = { filtroNivel = nivel },
                                label = { Text("${nivel.etiqueta} $cuantas") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colorNivel(nivel),
                                    selectedLabelColor = Fondo,
                                    labelColor = TextoSuave
                                )
                            )
                        }
                    }
                }
                val visibles = state.alertas.filter {
                    filtroNivel == null || it.nivel == filtroNivel?.name
                }
                if (visibles.isEmpty()) {
                    item {
                        Tarjeta {
                            Text(
                                if (state.reglas.isEmpty()) {
                                    "Todavía no hay reglas. Crea la primera en la pestaña Reglas: " +
                                        "precio, variación 1 h / 24 h o volumen inusual donde la " +
                                        "fuente dé volumen real."
                                } else {
                                    "Ninguna alerta disparada todavía con este filtro. " +
                                        "Las reglas se evalúan al abrir y cada 15 minutos con conexión."
                                },
                                color = TextoSuave, fontSize = 13.sp
                            )
                        }
                    }
                }
                items(visibles) { alerta ->
                    TarjetaAlerta(state, alerta) { detalleId = alerta.id }
                }
            }

            PestanaAlertas.REGLAS -> {
                item {
                    Button(
                        onClick = { creando = true },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Verde, contentColor = Fondo
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Add, "Nueva regla")
                        Spacer(Modifier.width(6.dp))
                        Text("Nueva regla de alerta", fontWeight = FontWeight.Bold)
                    }
                }
                if (state.reglas.isEmpty()) {
                    item {
                        Tarjeta {
                            Text(
                                "Sin reglas todavía. Los valores iniciales al crear una son solo " +
                                    "un punto de partida editable, no una recomendación financiera.",
                                color = TextoSuave, fontSize = 13.sp
                            )
                        }
                    }
                }
                items(state.reglas) { regla ->
                    val def = ACTIVOS.firstOrNull { it.id == regla.assetId }
                    Tarjeta {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (def != null) regla.descripcion(def) else regla.assetId,
                                    color = Texto, fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "Enfriamiento ${regla.enfriamientoMin} min" +
                                        (regla.ultimaDisparadaEn?.let {
                                            " · última vez ${formatoHora(it)}"
                                        } ?: " · nunca disparada"),
                                    color = TextoSuave, fontSize = 12.sp
                                )
                            }
                            Switch(
                                checked = regla.activa,
                                onCheckedChange = { vm.guardarRegla(regla.copy(activa = it)) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Fondo, checkedTrackColor = Verde
                                )
                            )
                        }
                        Row {
                            IconButton(onClick = { editando = regla }) {
                                Icon(Icons.Filled.Edit, "Editar regla", tint = Cian)
                            }
                            IconButton(onClick = { vm.borrarRegla(regla.id) }) {
                                Icon(Icons.Filled.Delete, "Borrar regla", tint = Rojo)
                            }
                        }
                    }
                }
            }

            PestanaAlertas.HISTORIAL -> {
                item {
                    Text(
                        "ALERTAS CON SU EVOLUCIÓN", color = TextoSuave,
                        fontSize = 12.sp, fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Cada alerta guarda precio y hora y se comprueba a +5, +15, +30 y " +
                            "+60 min, +4 h y +24 h con el precio real de ese momento. Si el " +
                            "teléfono estaba apagado o sin red, consta la hora real tardía o «sin dato».",
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
                if (state.alertas.isEmpty()) {
                    item {
                        Tarjeta {
                            Text("Sin alertas en el historial todavía.", color = TextoSuave)
                        }
                    }
                }
                items(state.alertas) { alerta ->
                    TarjetaAlerta(state, alerta) { detalleId = alerta.id }
                }
                item {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "REGISTRO DE EVALUACIONES", color = TextoSuave,
                        fontSize = 12.sp, fontWeight = FontWeight.Bold
                    )
                }
                items(state.evaluaciones) { evaluacion ->
                    Tarjeta {
                        Text(
                            "${formatoHora(evaluacion.evaluadaEn)} · ${evaluacion.origen}",
                            color = Texto, fontWeight = FontWeight.SemiBold, fontSize = 13.sp
                        )
                        Text(
                            "${evaluacion.detalle} · reglas ${evaluacion.reglasEvaluadas} · " +
                                "disparadas ${evaluacion.disparadas}",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaAlerta(state: UiState, alerta: AlertaEntity, alTocar: () -> Unit) {
    val nivel = NivelAlerta.entries.firstOrNull { it.name == alerta.nivel }
        ?: NivelAlerta.INFORMATIVO
    val def = (ACTIVOS + state.ajustes.seguidosExtraDefs())
        .firstOrNull { it.id == alerta.assetId }
    val quote = state.quotes[alerta.assetId]
    val seguimientos = state.seguimientos.filter { it.alertaId == alerta.id }
    val registrados = seguimientos.filter { it.estado.startsWith("REGISTRADA") }
    val ultimo = registrados.maxByOrNull { it.minutosObjetivo }
    val color = colorNivel(nivel)
    Box(
        Modifier.fillMaxWidth().glowCristal(18)
            .clip(RoundedCornerShape(18.dp))
            .background(gradienteCristal())
            .border(1.2.dp, color.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
            .clickable { alTocar() }
            .padding(14.dp)
    ) {
        // Franja luminosa izquierda del nivel, como la referencia.
        Box(
            Modifier.width(4.dp).height(92.dp).clip(RoundedCornerShape(3.dp))
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(color, color.copy(alpha = 0.25f))
                    )
                )
        )
        Column(Modifier.padding(start = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoActivoCircular(def?.simbolo ?: alerta.assetId.uppercase(), 46)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        (def?.simbolo ?: alerta.assetId.uppercase()) + "/USDT",
                        color = Texto, fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Text(def?.nombre ?: alerta.assetId, color = TextoSuave, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "$" + formatoPrecio(alerta.precio, def?.decimales ?: 2),
                            color = Texto, fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            formatoVariacion(alerta.variacion24h) +
                                if (alerta.variacion24h >= 0) " ▲" else " ▼",
                            color = if (alerta.variacion24h >= 0) Verde else Rojo,
                            fontWeight = FontWeight.Bold, fontSize = 13.sp
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    ChipRelieve(nivel.etiqueta.uppercase(), color)
                    Spacer(Modifier.height(4.dp))
                    if (quote != null && quote.velas.size >= 2) {
                        MiniVelas(quote.velas)
                    }
                }
                Spacer(Modifier.width(8.dp))
                AnilloPuntuacion(alerta.puntuacion, color, 70)
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "⌁ " + alerta.descripcion, color = TextoSuave,
                    fontSize = 12.sp, modifier = Modifier.weight(1f)
                )
                Text(
                    "◷ " + antigüedad(alerta.disparadaEn, System.currentTimeMillis()),
                    color = TextoSuave, fontSize = 12.sp
                )
            }
            val desglose = Desglose.decodificar(alerta.desglose)
            if (desglose.notas.isNotEmpty()) {
                Text(
                    desglose.notas.take(2).joinToString(" · "),
                    color = TextoSuave, fontSize = 11.sp
                )
            }
            Text(
                when {
                    seguimientos.isEmpty() -> "Sin seguimiento programado"
                    ultimo != null -> "Evolución ${etiquetaObjetivo(ultimo.minutosObjetivo)}: " +
                        (ultimo.variacionDesdeAlerta?.let { formatoVariacion(it) } ?: "sin dato") +
                        " · ${registrados.size}/${seguimientos.size} comprobaciones"
                    else -> "Seguimiento pendiente: ${seguimientos.size} comprobaciones programadas"
                } + " · Ver detalle y evidencias ›",
                color = Cian, fontSize = 12.sp
            )
        }
    }
}

@Composable
fun BarraComponente(etiqueta: String, valor: Double, maximo: Double, color: Color) {
    Column {
        Row {
            Text(etiqueta, color = TextoSuave, fontSize = 12.sp, modifier = Modifier.weight(1f))
            Text(
                "${String.format(Locale.US, "%.1f", valor)} / ${maximo.toInt()}",
                color = Texto, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier.fillMaxWidth().height(8.dp)
                .clip(RoundedCornerShape(4.dp)).background(Borde)
        ) {
            Box(
                Modifier.fillMaxWidth((valor / maximo).toFloat().coerceIn(0f, 1f))
                    .height(8.dp).clip(RoundedCornerShape(4.dp)).background(color)
            )
        }
    }
}

@Composable
fun DetalleAlerta(state: UiState, alerta: AlertaEntity, alVolver: () -> Unit) {
    val nivel = NivelAlerta.entries.firstOrNull { it.name == alerta.nivel }
        ?: NivelAlerta.INFORMATIVO
    val def = ACTIVOS.firstOrNull { it.id == alerta.assetId }
    val desglose = Desglose.decodificar(alerta.desglose)
    val seguimientos = state.seguimientos
        .filter { it.alertaId == alerta.id }
        .sortedBy { it.minutosObjetivo }

    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { TituloCuerpo21("Detalle de alerta", "Puntuación y evidencias") }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = alVolver) {
                    Icon(Icons.Filled.ArrowBack, "Volver a alertas", tint = Cian)
                }
                Text("Detalle de la alerta", color = Texto, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Medidor(alerta.puntuacion, nivel)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            alerta.descripcion, color = Texto,
                            fontWeight = FontWeight.Bold, fontSize = 16.sp
                        )
                        Text(
                            "Nivel ${nivel.etiqueta} · disparada ${formatoHora(alerta.disparadaEn)}",
                            color = colorNivel(nivel), fontSize = 12.sp
                        )
                        Text(
                            "Precio al dispararse: " +
                                "${formatoPrecio(alerta.precio, def?.decimales ?: 2)} ${def?.unidad ?: ""}",
                            color = TextoSuave, fontSize = 12.sp
                        )
                        Text(
                            "Variación 24 h ${formatoVariacion(alerta.variacion24h)}" +
                                (alerta.variacion1h?.let {
                                    " · 1 h ${formatoVariacion(it)}"
                                } ?: " · 1 h sin dato de la fuente"),
                            color = TextoSuave, fontSize = 12.sp
                        )
                        Text(
                            "Fuente ${alerta.fuente} · dato de ${formatoHora(alerta.datoEn)}",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                }
            }
        }
        item {
            Tarjeta {
                Text("DESGLOSE DE LA PUNTUACIÓN", color = TextoSuave,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                BarraComponente("Magnitud del movimiento", desglose.magnitud, 40.0, Verde)
                Spacer(Modifier.height(10.dp))
                BarraComponente("Volumen frente a su media", desglose.volumen, 25.0, Cian)
                Spacer(Modifier.height(10.dp))
                BarraComponente("Amplitud en relacionados", desglose.amplitud, 20.0, Ambar)
                Spacer(Modifier.height(10.dp))
                BarraComponente("Frescura del dato", desglose.frescura, 15.0, MotorDiseno.violeta)
                Spacer(Modifier.height(12.dp))
                Text("EVIDENCIAS", color = TextoSuave, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
                desglose.notas.forEach { nota ->
                    Text("• $nota", color = TextoSuave, fontSize = 12.sp)
                }
                Spacer(Modifier.height(10.dp))
                Text(FORMULA_PUNTUACION, color = TextoSuave, fontSize = 12.sp)
            }
        }
        item {
            Tarjeta {
                Text("RIESGOS E INCERTIDUMBRE", color = TextoSuave,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "La alerta dice que se alcanzó tu umbral con esos datos, no que el precio " +
                        "vaya a seguir en esa dirección. Puede ser ruido, un dato de una sola " +
                        "fuente (${alerta.fuente}) o un movimiento ya agotado. La verificación " +
                        "de noticias llega en la fase 3 y el análisis de escenarios en fases " +
                        "posteriores; hasta entonces, contrasta antes de decidir nada.",
                    color = TextoSuave, fontSize = 12.sp
                )
            }
        }
        item {
            Text("SEGUIMIENTO DE REACCIÓN", color = TextoSuave,
                fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        items(seguimientos) { seg ->
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            etiquetaObjetivo(seg.minutosObjetivo),
                            color = Texto, fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Programada ${formatoHora(seg.programadaPara)}" +
                                (seg.comprobadaEn?.let { " · comprobada ${formatoHora(it)}" } ?: ""),
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        when (seg.estado) {
                            "PENDIENTE" -> Text("Pendiente", color = Ambar, fontSize = 12.sp)
                            "SIN_DATO" -> Text("Sin dato", color = Rojo, fontSize = 12.sp)
                            else -> {
                                Text(
                                    seg.variacionDesdeAlerta?.let { formatoVariacion(it) }
                                        ?: "—",
                                    color = if ((seg.variacionDesdeAlerta ?: 0.0) >= 0) {
                                        Verde
                                    } else Rojo,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    (seg.precio?.let {
                                        formatoPrecio(it, def?.decimales ?: 2)
                                    } ?: "") +
                                        if (seg.estado == "REGISTRADA_TARDE") " · tarde" else "",
                                    color = TextoSuave, fontSize = 12.sp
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
fun EditorRegla(
    state: UiState,
    existente: Regla?,
    assetInicial: String? = null,
    alGuardar: (Regla) -> Unit,
    alCancelar: () -> Unit
) {
    var assetId by remember { mutableStateOf(existente?.assetId ?: assetInicial ?: "btc") }
    var tipo by remember { mutableStateOf(existente?.tipo ?: TipoRegla.PRECIO) }
    var direccion by remember { mutableStateOf(existente?.direccion ?: Direccion.ENCIMA) }
    var enfriamiento by remember {
        mutableStateOf(existente?.enfriamientoMin ?: state.ajustes.enfriamientoDefectoMin)
    }
    fun sugerencia(activo: String, t: TipoRegla, d: Direccion): String {
        val q = state.quotes[activo]
        return when (t) {
            TipoRegla.PRECIO -> q?.let {
                String.format(Locale.US, "%.${ACTIVOS.first { a -> a.id == activo }.decimales}f", it.precio)
            } ?: ""
            TipoRegla.VAR_1H -> if (d == Direccion.ENCIMA) "1.5" else "-1.5"
            TipoRegla.VAR_24H -> if (d == Direccion.ENCIMA) "3" else "-3"
            TipoRegla.VOLUMEN -> "2"
        }
    }
    var umbralTexto by remember {
        mutableStateOf(
            existente?.umbral?.let { String.format(Locale.US, "%g", it) }
                ?: sugerencia(assetId, tipo, direccion)
        )
    }
    var error by remember { mutableStateOf<String?>(null) }
    val def = ACTIVOS.first { it.id == assetId }
    val quote = state.quotes[assetId]
    val volumenDisponible = quote?.volumenRatio != null

    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { TituloCuerpo21("Seguimiento", "Reacción medida tras la alerta") }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = alCancelar) {
                    Icon(Icons.Filled.ArrowBack, "Cancelar", tint = Cian)
                }
                Text(
                    if (existente == null) "Nueva regla de alerta" else "Editar regla",
                    color = Texto, fontWeight = FontWeight.Bold, fontSize = 17.sp
                )
            }
            Text(
                "El valor inicial es solo un punto de partida editable, no una recomendación financiera.",
                color = Ambar, fontSize = 12.sp
            )
        }
        item {
            Text("ACTIVO", color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ACTIVOS.forEach { activo ->
                    FilterChip(
                    modifier = Modifier.relieve1000(MotorDiseno.cian, RoundedCornerShape(12.dp), elevacion = 14),
                        selected = assetId == activo.id,
                        onClick = {
                            assetId = activo.id
                            if (existente == null) {
                                umbralTexto = sugerencia(activo.id, tipo, direccion)
                            }
                        },
                        label = { Text(activo.simbolo) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Cian, selectedLabelColor = Fondo,
                            labelColor = TextoSuave
                        )
                    )
                }
            }
            if (quote != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "${def.nombre}: ${formatoPrecio(quote.precio, def.decimales)} ${def.unidad} · " +
                        "24 h ${formatoVariacion(quote.variacion24h)}" +
                        (quote.variacion1h?.let { " · 1 h ${formatoVariacion(it)}" } ?: "") +
                        (quote.volumenRatio?.let {
                            " · volumen ${String.format(Locale.US, "%.2f", it)}× media"
                        } ?: " · sin volumen verificable") +
                        " · ${quote.fuente}",
                    color = TextoSuave, fontSize = 12.sp
                )
            } else {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Sin cotización actual de ${def.simbolo}: actualiza para ver su precio " +
                        "antes de fijar el umbral.",
                    color = Ambar, fontSize = 12.sp
                )
            }
        }
        item {
            Text("TIPO DE REGLA", color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TipoRegla.entries.forEach { t ->
                    val disponible = t != TipoRegla.VOLUMEN || volumenDisponible
                    FilterChip(
                    modifier = Modifier.relieve1000(MotorDiseno.cian, RoundedCornerShape(12.dp), elevacion = 14),
                        selected = tipo == t,
                        enabled = disponible,
                        onClick = {
                            tipo = t
                            if (t == TipoRegla.VOLUMEN) direccion = Direccion.ENCIMA
                            if (existente == null) {
                                umbralTexto = sugerencia(assetId, t, direccion)
                            }
                        },
                        label = { Text(t.etiqueta) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Cian, selectedLabelColor = Fondo,
                            labelColor = TextoSuave,
                            disabledLabelColor = TextoSuave.copy(alpha = 0.4f)
                        )
                    )
                }
            }
            if (!volumenDisponible) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Volumen inusual no se ofrece para ${def.simbolo}: ${def.fuente} no da " +
                        "volumen real verificable para este activo ahora mismo.",
                    color = TextoSuave, fontSize = 12.sp
                )
            }
        }
        if (tipo != TipoRegla.VOLUMEN) {
            item {
                Text("DIRECCIÓN", color = TextoSuave, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Direccion.entries.forEach { d ->
                        FilterChip(
                    modifier = Modifier.relieve1000(MotorDiseno.cian, RoundedCornerShape(12.dp), elevacion = 14),
                            selected = direccion == d,
                            onClick = {
                                direccion = d
                                if (existente == null &&
                                    (tipo == TipoRegla.VAR_1H || tipo == TipoRegla.VAR_24H)
                                ) {
                                    umbralTexto = sugerencia(assetId, tipo, d)
                                }
                            },
                            label = { Text(d.etiqueta) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Cian, selectedLabelColor = Fondo,
                                labelColor = TextoSuave
                            )
                        )
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = umbralTexto,
                onValueChange = { umbralTexto = it; error = null },
                label = {
                    Text(
                        when (tipo) {
                            TipoRegla.PRECIO -> "Umbral de precio (${def.unidad})"
                            TipoRegla.VAR_1H -> "Umbral de variación 1 h (%)"
                            TipoRegla.VAR_24H -> "Umbral de variación 24 h (%)"
                            TipoRegla.VOLUMEN -> "Umbral de volumen (× su media)"
                        }
                    )
                },
                supportingText = {
                    Text(
                        when (tipo) {
                            TipoRegla.PRECIO ->
                                "Avisa cuando el precio esté ${direccion.etiqueta.lowercase(Locale.ROOT)} este valor."
                            TipoRegla.VAR_1H, TipoRegla.VAR_24H ->
                                "Con signo: por ejemplo -3 avisa en caídas del 3 % o más."
                            TipoRegla.VOLUMEN ->
                                "2 significa el doble del volumen medio de las horas previas."
                        }
                    )
                },
                isError = error != null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Ascii
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Texto, unfocusedTextColor = Texto,
                    focusedBorderColor = Cian, unfocusedBorderColor = Borde,
                    focusedLabelColor = Cian, unfocusedLabelColor = TextoSuave,
                    errorBorderColor = Rojo
                ),
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) {
                Text(error ?: "", color = Rojo, fontSize = 12.sp)
            }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = { umbralTexto = sugerencia(assetId, tipo, direccion) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Usar el valor actual como punto de partida", color = Cian) }
        }
        item {
            Text("ENFRIAMIENTO (anti-spam)", color = TextoSuave,
                fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(
                "Tiempo mínimo antes de que esta regla pueda volver a disparar.",
                color = TextoSuave, fontSize = 12.sp
            )
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(15, 30, 60, 240, 1440).forEach { min ->
                    FilterChip(
                    modifier = Modifier.relieve1000(MotorDiseno.cian, RoundedCornerShape(12.dp), elevacion = 14),
                        selected = enfriamiento == min,
                        onClick = { enfriamiento = min },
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
        }
        item {
            Button(
                onClick = {
                    val umbral = umbralTexto.replace(",", ".").toDoubleOrNull()
                    error = when {
                        umbral == null -> "Escribe un número válido como umbral."
                        tipo == TipoRegla.PRECIO && umbral <= 0 ->
                            "El umbral de precio debe ser mayor que cero."
                        tipo == TipoRegla.VOLUMEN && umbral <= 0 ->
                            "El umbral de volumen debe ser mayor que cero."
                        tipo == TipoRegla.VOLUMEN && !volumenDisponible ->
                            "Sin volumen verificable para este activo ahora."
                        else -> null
                    }
                    if (error == null && umbral != null) {
                        alGuardar(
                            Regla(
                                id = existente?.id ?: 0,
                                assetId = assetId, tipo = tipo, direccion = direccion,
                                umbral = umbral, activa = existente?.activa ?: true,
                                enfriamientoMin = enfriamiento,
                                creadaEn = existente?.creadaEn ?: System.currentTimeMillis(),
                                ultimaDisparadaEn = existente?.ultimaDisparadaEn
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Verde, contentColor = Fondo
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    if (existente == null) "Crear regla" else "Guardar cambios",
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = alCancelar,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Cancelar", color = TextoSuave) }
        }
    }
}
