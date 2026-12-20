package com.dujani.cryptoalert

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun colorEstado(estado: EstadoVerificacion): Color = when (estado) {
    EstadoVerificacion.CONFIRMADA -> Verde
    EstadoVerificacion.PARCIAL -> Cian
    EstadoVerificacion.EN_DESARROLLO -> Ambar
    EstadoVerificacion.NO_VERIFICADA -> TextoSuave
    EstadoVerificacion.DESMENTIDA -> Rojo
}

private val CATEGORIAS_NOTICIAS = listOf(
    "Todas", "Cripto", "Mercados", "Macro", "Geopolítica", "Tecnología",
    "Regulación", "Español"
)

@Composable
fun PantallaNoticias(
    state: UiState,
    vm: CryptoViewModel,
    expedienteInicialId: String? = null
) {
    var detalleId by remember { mutableStateOf<String?>(null) }
    var verReglas by remember { mutableStateOf(false) }
    LaunchedEffect(expedienteInicialId) {
        if (expedienteInicialId != null) detalleId = expedienteInicialId
    }
    val detalle = state.expedientes.firstOrNull { it.id == detalleId }
    if (detalle != null) {
        DetalleExpediente(detalle, vm) { detalleId = null }
        return
    }
    if (verReglas) {
        PantallaReglasNoticias(state, vm) { verReglas = false }
        return
    }

    var busqueda by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("Todas") }
    var estadoFiltro by remember { mutableStateOf<EstadoVerificacion?>(null) }
    var activoFiltro by remember { mutableStateOf<String?>(null) }
    var actorFiltro by remember { mutableStateOf<TipoActor?>(null) }
    var acontecimientoFiltro by remember {
        mutableStateOf<TipoAcontecimiento?>(null)
    }
    var soloDeclaraciones by remember { mutableStateOf(false) }
    var ordenReaccion by remember { mutableStateOf(false) }
    // Fase 29: filtros secundarios plegados como la referencia
    // (buscador + Estado/Fuente/Activo + estados); se abren con
    // el boton Filtros sin perder ninguna opcion.
    var filtrosAbiertos by remember { mutableStateOf(false) }

    val filtrados = state.expedientes.filter { e ->
        (!soloDeclaraciones || esDeclaracionMercado(e)) &&
            (actorFiltro == null || e.clasificacion.actor == actorFiltro) &&
            (acontecimientoFiltro == null ||
                e.clasificacion.acontecimiento == acontecimientoFiltro) &&
        (categoria == "Todas" ||
            (categoria == "Español" && e.items.any { it.idioma == "ES" }) ||
            categoria in e.categorias) &&
            (estadoFiltro == null || e.estado == estadoFiltro) &&
            (activoFiltro == null || activoFiltro in e.activos) &&
            (busqueda.isBlank() || e.items.any {
                sinAcentos(busqueda.trim()) in sinAcentos(it.titulo + " " + it.resumen + " " + it.tituloTraducido + " " + it.resumenTraducido)
            })
    }
    val visibles = if (ordenReaccion) {
        filtrados.sortedByDescending {
            kotlin.math.abs(reaccionDeExpediente(state, it) ?: 0.0)
        }
    } else filtrados

    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (soloDeclaraciones) {
            item { PanelDeclaraciones25(state, visibles.size) }
        }
        item { AvisoError(state) }
        item {
            EncabezadoReferencia(
                etiquetaFase = "FASE 3",
                tituloA = "FASE 3 · ",
                tituloB = if (soloDeclaraciones) "DECLARACIONES" else "NOTICIAS",
                subtitulo = if (soloDeclaraciones) {
                    "Impacto medido en tiempo real, sin preferencia " +
                        "por ninguna empresa."
                } else {
                    "Expedientes por acontecimiento · Verificación " +
                        "en tiempo real"
                },
                icono = Icons.Filled.Newspaper,
                tituloEnLinea = true
            )
            // Fase 31 (referencia fase03): titulo -> buscador ->
            // Estado/Fuente/Activo -> estados -> acontecimientos.
            // Pestañas Todas/Declaraciones y Alertas pasan debajo
            // de las tarjetas, sin perder ninguna funcion.
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = busqueda, onValueChange = { busqueda = it },
                label = { Text("Buscar noticias, eventos o activos…") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChipFiltro(
                    "Estado: " + (estadoFiltro?.etiqueta ?: "Todos") + " ⌄",
                    estadoFiltro != null
                ) { filtrosAbiertos = !filtrosAbiertos }
                ChipFiltro("Fuente: Todas ⌄", filtrosAbiertos) {
                    filtrosAbiertos = !filtrosAbiertos
                }
                ChipFiltro(
                    "Activo: " + (activoFiltro?.uppercase() ?: "Todos") + " ⌄",
                    activoFiltro != null
                ) { filtrosAbiertos = !filtrosAbiertos }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChipFiltro("Todos", estadoFiltro == null) {
                    estadoFiltro = null
                }
                EstadoVerificacion.entries.forEach { estado ->
                    ChipFiltro(
                        "● " + estado.etiqueta, estadoFiltro == estado
                    ) { estadoFiltro = estado }
                }
            }
            if (filtrosAbiertos) {
            Spacer(Modifier.height(6.dp))
            FilaChips(CATEGORIAS_NOTICIAS, categoria) { categoria = it }
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChipFiltro("Todo estado", estadoFiltro == null) { estadoFiltro = null }
                EstadoVerificacion.entries.forEach { estado ->
                    val n = state.expedientes.count { it.estado == estado }
                    ChipFiltro("${estado.etiqueta} ($n)", estadoFiltro == estado) {
                        estadoFiltro = estado
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChipFiltro("Todo activo", activoFiltro == null) { activoFiltro = null }
                ACTIVOS.forEach { def ->
                    ChipFiltro(def.simbolo, activoFiltro == def.id) {
                        activoFiltro = def.id
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChipFiltro("Todo actor", actorFiltro == null) { actorFiltro = null }
                TipoActor.entries.forEach { actor ->
                    val n = state.expedientes.count {
                        it.clasificacion.actor == actor
                    }
                    ChipFiltro("${actor.etiqueta} ($n)", actorFiltro == actor) {
                        actorFiltro = actor
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChipFiltro("Todo acontecimiento", acontecimientoFiltro == null) {
                    acontecimientoFiltro = null
                }
                TipoAcontecimiento.entries.forEach { tipo ->
                    ChipFiltro(
                        tipo.etiqueta, acontecimientoFiltro == tipo
                    ) { acontecimientoFiltro = tipo }
                }
            }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "${visibles.size} expedientes · ${state.news.size} titulares de " +
                    "${state.news.map { it.fuente }.distinct().size} fuentes",
                color = TextoSuave, fontSize = 12.sp
            )
        }
        if (visibles.isEmpty()) {
            item {
                Tarjeta {
                    Text(
                        if (state.cargando) "Consultando fuentes reales…"
                        else "Sin expedientes para estos filtros. Actualiza con ↻ o cambia los filtros.",
                        color = Ambar
                    )
                }
            }
        }
        items(visibles.withIndex().toList(), key = { it.value.id }) { (indice, expediente) ->
            TarjetaExpediente(expediente, state, indice) {
                detalleId = expediente.id
            }
        }
        item {
            // Fase 31: funciones conservadas bajo las tarjetas.
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChipFiltro("Todas las noticias", !soloDeclaraciones) {
                    soloDeclaraciones = false
                }
                ChipFiltro(
                    "Declaraciones que mueven el mercado", soloDeclaraciones
                ) { soloDeclaraciones = true }
            }
            if (soloDeclaraciones) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipFiltro("Por hora", !ordenReaccion) {
                        ordenReaccion = false
                    }
                    ChipFiltro("Por magnitud de reacción", ordenReaccion) {
                        ordenReaccion = true
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { verReglas = true }) {
                Icon(Icons.Filled.Notifications, null, tint = Cian)
                Spacer(Modifier.width(4.dp))
                Text(
                    "Alertas (${state.reglasNoticias.count { it.activa }})",
                    color = Cian, fontSize = 13.sp
                )
            }
        }
        if (soloDeclaraciones) {
            item {
                NotaEjemplo(
                    "Impacto estimado según reacción de precio tras la " +
                        "declaración (ventana medida con la serie real del " +
                        "activo). Coincidir en el tiempo no prueba causalidad."
                )
            }
        }
    }
}

@Composable
private fun FilaChips(opciones: List<String>, elegida: String, alElegir: (String) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        opciones.forEach { opcion ->
            ChipFiltro(opcion, elegida == opcion) { alElegir(opcion) }
        }
    }
}

@Composable
private fun ChipFiltro(texto: String, elegido: Boolean, alPulsar: () -> Unit) {
    Chip27(texto, Cian, elegido = elegido, alTocar = alPulsar)  // Fase 27
}

@Composable
fun colorActor(actor: TipoActor): Color = when (actor) {
    TipoActor.PRESIDENTE_GOBIERNO -> Cian
    TipoActor.BANCO_CENTRAL -> Ambar
    TipoActor.CEO_EMPRESARIO -> MotorDiseno.moradoActor
    TipoActor.EMPRESA -> Verde
    TipoActor.REGULADOR -> MotorDiseno.coralActor
    TipoActor.ANALISTA -> TextoSuave
    TipoActor.RUMOR -> Rojo
    TipoActor.MEDIO -> TextoSuave
}

/** Reacción medida del primer activo enlazado con serie en caché. */
fun reaccionDeExpediente(state: UiState, e: Expediente): Double? {
    val noticiaEn = e.items.minOfOrNull {
        if (it.publicadoEn > 0) it.publicadoEn else it.primeraVistaEn
    } ?: return null
    for (assetId in e.activos) {
        val velas = state.quotes[assetId]?.velas ?: continue
        if (velas.size < 2) continue
        val serie = velas.map { PuntoGrafico(it.tiempoEn, it.cierre) }
        reaccionPrecio(serie, noticiaEn)?.let { return it }
    }
    return null
}

@Composable
private fun TarjetaExpediente(
    expediente: Expediente, state: UiState, indice: Int = 0,
    alPulsar: () -> Unit
) {
    // Fase 22 (lámina fase03): icono con volumen a la izquierda,
    // actor + estado arriba, titular, fila fuente/hora, chips de
    // activos abajo y mini-gráfico real a la derecha. Todos los
    // datos anteriores (quién declara, primaria, traducción,
    // reacción medida) se conservan.
    val reaccion = reaccionDeExpediente(state, expediente)
    val simbolo = expediente.activos.firstOrNull()?.let { id ->
        ACTIVOS.firstOrNull { it.id == id }?.simbolo
    } ?: ""
    val velas = expediente.activos.firstOrNull()
        ?.let { state.quotes[it]?.velas }
    val colorEstadoExp = colorEstado(expediente.estado)
    val fuenteHora = listOfNotNull(
        expediente.clasificacion.quien?.let { "Declara: $it" },
        expediente.fuentes.joinToString(" · ").ifBlank { null },
        if (expediente.hayPrimaria) "fuente primaria oficial" else null,
        if (expediente.ultimaPublicacionEn > 0) {
            antigüedad(
                expediente.ultimaPublicacionEn, System.currentTimeMillis()
            )
        } else null,
        // Fase 19: indicador obligatorio si el titular va traducido.
        expediente.items.firstOrNull { it.estaTraducido }
            ?.let { marcaTraduccion(it.idiomaDetectado) },
        if (expediente.items.any {
                it.estadoTraduccion == "SIN_TRADUCIR"
            }) "sin traducir · ver motivo en el expediente" else null
    ).joinToString(" · ")
    val tags = (expediente.activos.map { id ->
        ACTIVOS.firstOrNull { it.id == id }?.simbolo ?: id.uppercase()
    } + expediente.categorias).take(3)
    Tarjeta26(
        Modifier.fillMaxWidth(), acento = colorEstadoExp, alTocar = alPulsar
    ) {
        Row(verticalAlignment = Alignment.Top) {
            IconoVolumen22(
                simbolo.ifBlank {
                    expediente.clasificacion.actor.etiqueta.take(2)
                },
                colorActor(expediente.clasificacion.actor),
                espec22("NOTICIAS").iconoDp + 10
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "ACONTECIMIENTO " +
                            (indice + 1).toString().padStart(2, '0') +
                            " · " +
                            expediente.clasificacion.actor.etiqueta.uppercase(),
                        color = Cian, fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Badge22(
                        "● " + expediente.estado.etiqueta.uppercase(),
                        expediente.estado == EstadoVerificacion.CONFIRMADA ||
                            expediente.estado == EstadoVerificacion.PARCIAL
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    expediente.titulo, color = Texto, fontSize = 15.sp,
                    fontWeight = FontWeight.Bold, lineHeight = 19.sp,
                    maxLines = 3, overflow = TextOverflow.Ellipsis
                )
                expediente.items.firstOrNull()?.resumenMostrado
                    ?.takeIf { it.isNotBlank() }?.let { resumen ->
                        Spacer(Modifier.height(4.dp))
                        Text(
                            resumen, color = TextoSuave, fontSize = 12.sp,
                            lineHeight = 15.sp, maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                if (fuenteHora.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "◷ $fuenteHora", color = TextoSuave,
                        fontSize = 12.sp, lineHeight = 15.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                if (tags.isNotEmpty()) {
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tags.forEachIndexed { i, tag ->
                            Chip26(
                                tag,
                                if (i == 0) Ambar else Cian,
                                elegido = i == 0
                            )
                        }
                    }
                }
                if (reaccion != null) {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Badge22(formatoVariacion(reaccion), reaccion >= 0)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "coincidió con esa reacción" +
                                if (simbolo.isNotEmpty()) " en $simbolo" else "",
                            color = TextoSuave, fontSize = 11.5.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "${expediente.fuentes.size} " +
                        (if (expediente.fuentes.size == 1) "fuente" else "fuentes") +
                        " · Ver expediente ›",
                    color = Cian, fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (velas != null && velas.size >= 2) {
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    MiniVelas(velas)
                    if (simbolo.isNotEmpty()) {
                        Text(
                            simbolo, color = TextoSuave, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetalleExpediente(expediente: Expediente, vm: CryptoViewModel, volver: () -> Unit) {
    val context = LocalContext.current
    val color = colorEstado(expediente.estado)
    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { TituloCuerpo26("Expediente", "Evidencias y contraste de fuentes") }
        item { PanelExpediente25(expediente) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = volver) {
                    Icon(Icons.Filled.ArrowBack, "Volver a noticias", tint = Cian)
                }
                Text(
                    "EXPEDIENTE", color = TextoSuave,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
            }
            Tarjeta {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Chip(expediente.estado.etiqueta.uppercase(), color)
                    if (expediente.hayPrimaria) Chip("FUENTE OFICIAL", Verde)
                    if (expediente.republicada) Chip("REPUBLICADA", Ambar)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    expediente.titulo, color = Texto,
                    fontWeight = FontWeight.Bold, fontSize = 17.sp
                )
                Spacer(Modifier.height(8.dp))
                // Resumen breve propio, construido desde los datos del
                // expediente; no reproduce el texto de ningún medio.
                val activosTexto = expediente.activos.mapNotNull { id ->
                    ACTIVOS.firstOrNull { it.id == id }?.simbolo
                }
                Text(
                    "Resumen de la app: ${expediente.fuentes.size} " +
                        (if (expediente.fuentes.size == 1) "fuente cuenta" else "fuentes cuentan") +
                        " este acontecimiento (${expediente.fuentes.joinToString()}). " +
                        "Estado: ${expediente.estado.etiqueta.lowercase()}. " +
                        if (activosTexto.isNotEmpty()) {
                            "Activos mencionados: ${activosTexto.joinToString()}. "
                        } else {
                            "Sin activos prioritarios mencionados. "
                        } +
                        "Tono léxico ${expediente.tono.lowercase()} (orientativo, no es un hecho).",
                    color = TextoSuave, fontSize = 13.sp
                )
                Spacer(Modifier.height(10.dp))
                // Fase 22: clasificación y entidades en dos
                // sub-tarjetas lado a lado, como la lámina.
                Subtarjetas22(
                    izquierda = {
                        Column {
                            Text(
                                "CLASIFICACIÓN", color = TextoSuave,
                                fontSize = 11.sp, fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Chip(
                                    expediente.clasificacion.actor.etiqueta.uppercase(),
                                    colorActor(expediente.clasificacion.actor)
                                )
                                Chip(
                                    expediente.clasificacion.acontecimiento.etiqueta.uppercase(),
                                    Cian
                                )
                                expediente.clasificacion.clases.forEach {
                                    Chip(it, Verde)
                                }
                            }
                            expediente.clasificacion.quien?.let { quien ->
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Quién declara: $quien" +
                                        if (expediente.hayPrimaria) {
                                            " · fuente primaria oficial"
                                        } else " · según las fuentes del expediente",
                                    color = Texto, fontSize = 13.sp
                                )
                            }
                        }
                    },
                    derecha = {
                        Column {
                            Text(
                                "ENTIDADES Y ACTIVOS", color = TextoSuave,
                                fontSize = 11.sp, fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            if (activosTexto.isNotEmpty()) {
                                Row(
                                    Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    activosTexto.forEach { Chip26(it, Ambar) }
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                            Text(
                                if (expediente.entidades.isNotEmpty()) {
                                    "Entidades detectadas (diccionario local): " +
                                        expediente.entidades.joinToString()
                                } else {
                                    "Sin entidades detectadas con el diccionario local."
                                },
                                color = TextoSuave, fontSize = 12.sp
                            )
                        }
                    }
                )
            }
        }
        item {
            // Fase 22: evidencias del estado | evolución, lado a lado.
            Subtarjetas22(
                izquierda = {
                    Column {
                        Text(
                            "POR QUÉ ESTE ESTADO", color = Texto,
                            fontWeight = FontWeight.Bold, fontSize = 12.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            expediente.motivoEstado,
                            color = TextoSuave, fontSize = 13.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            expediente.estado.descripcion,
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                },
                derecha = {
                    Column {
                        Text(
                            "EVOLUCIÓN DEL ESTADO", color = Texto,
                            fontWeight = FontWeight.Bold, fontSize = 12.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        if (expediente.transiciones.size > 1) {
                            expediente.transiciones.forEach { (cuando, estado) ->
                                Text(
                                    "• ${estado.etiqueta}" +
                                        if (cuando > 0) {
                                            " · ${formatoHora(cuando)}"
                                        } else "",
                                    color = colorEstado(estado), fontSize = 12.sp
                                )
                            }
                        } else {
                            Text(
                                "Estado actual: ${expediente.estado.etiqueta}. " +
                                    "Sin cambios de estado registrados todavía.",
                                color = color, fontSize = 12.sp
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        BarraSegmentada22(
                            when (expediente.estado) {
                                EstadoVerificacion.CONFIRMADA -> 1f
                                EstadoVerificacion.PARCIAL -> 0.66f
                                EstadoVerificacion.EN_DESARROLLO -> 0.4f
                                EstadoVerificacion.NO_VERIFICADA -> 0.15f
                                EstadoVerificacion.DESMENTIDA -> 0.05f
                            },
                            color
                        )
                    }
                }
            )
        }
        item { PanelContradicciones25(expediente) }
        if (expediente.contradicciones.isNotEmpty()) {
            item {
                Tarjeta {
                    Text(
                        "Posibles contradicciones de cifras",
                        color = Rojo, fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    expediente.contradicciones.forEach { texto ->
                        Text("• $texto", color = TextoSuave, fontSize = 13.sp)
                    }
                    Text(
                        "La app muestra ambas cifras sin elegir cuál es la buena: " +
                            "abre los originales para comprobarlo.",
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
            }
        }
        item {
            Text(
                "FUENTES Y LÍNEA DE TIEMPO",
                color = TextoSuave, fontSize = 12.sp, fontWeight = FontWeight.Bold
            )
        }
        items(expediente.items, key = { it.enlace }) { item ->
            Tarjeta(alTocar = {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.enlace)))
                } catch (_: Exception) { /* sin navegador */ }
            }) {
                // Fase 22: fila densa fuente/hora con icono volumen.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoVolumen22(
                        item.fuente.take(2).uppercase(),
                        if (item.primaria) Verde else Cian, 32
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(
                        Modifier.weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Chip(item.fuente, Cian)
                        Chip(item.idioma, TextoSuave)
                        if (item.primaria) Chip("OFICIAL", Verde)
                        if (esRepublicada(item)) Chip("REPUBLICADA", Ambar)
                    }
                    if (item.publicadoEn > 0) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            antigüedad(
                                item.publicadoEn, System.currentTimeMillis()
                            ),
                            color = TextoSuave, fontSize = 11.sp, maxLines = 1
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                // Fase 19: español por defecto; original a un toque,
                // con fuente/enlace/fecha siempre visibles.
                var verOriginal by remember(item.enlace) {
                    mutableStateOf(false)
                }
                Text(
                    if (verOriginal) item.titulo else item.tituloMostrado,
                    color = Texto,
                    fontWeight = FontWeight.SemiBold, fontSize = 14.sp
                )
                val resumenVisible =
                    if (verOriginal) item.resumen else item.resumenMostrado
                if (resumenVisible.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(resumenVisible, color = TextoSuave, fontSize = 13.sp, maxLines = 4)
                }
                when {
                    item.estaTraducido -> Text(
                        if (verOriginal)
                            "Original (${item.idiomaDetectado.uppercase()}) · ver traducción"
                        else marcaTraduccion(item.idiomaDetectado),
                        color = Cian, fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { verOriginal = !verOriginal }
                            .padding(vertical = 6.dp)
                    )
                    item.estadoTraduccion == "SIN_TRADUCIR" -> {
                        Text(
                            "Sin traducir: ${item.motivoTraduccion}",
                            color = Ambar, fontSize = 12.sp
                        )
                        Text(
                            "Reintentar traducción",
                            color = Cian, fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { vm.reintentarTraduccion(item.enlace) }
                                .padding(vertical = 6.dp)
                        )
                    }
                    item.estadoTraduccion == "SIN_PROCESAR" -> Text(
                        "Traduciendo al español en segundo plano…",
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    (if (item.publicadoEn > 0) {
                        "Publicado ${formatoHora(item.publicadoEn)} " +
                            "(${antigüedad(item.publicadoEn, System.currentTimeMillis())})"
                    } else {
                        "Sin fecha en el RSS"
                    }) +
                        if (item.primeraVistaEn > 0) {
                            " · visto por la app ${formatoHora(item.primeraVistaEn)}"
                        } else "",
                    color = TextoSuave, fontSize = 12.sp
                )
                Text("Abrir original ›", color = Verde, fontSize = 13.sp)
            }
        }
        item {
            Tarjeta {
                Text("Qué significa cada estado", color = Texto, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                EstadoVerificacion.entries.forEach { estado ->
                    Text(
                        "${estado.etiqueta}: ${estado.descripcion}",
                        color = TextoSuave, fontSize = 12.sp
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Text(
                    "El contraste es entre titulares y resúmenes RSS con reglas locales " +
                        "visibles; no lee los artículos completos ni usa IA en esta fase.",
                    color = Ambar, fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun PantallaReglasNoticias(
    state: UiState,
    vm: CryptoViewModel,
    volver: () -> Unit
) {
    val context = LocalContext.current
    var permiso by remember { mutableStateOf(Notificaciones.permisoConcedido(context)) }
    val lanzadorPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido -> permiso = concedido }

    var creando by remember { mutableStateOf(false) }
    var esActivo by remember { mutableStateOf(true) }
    var activoElegido by remember { mutableStateOf("btc") }
    var palabraClave by remember { mutableStateOf("") }
    var estadoMinimo by remember { mutableStateOf(EstadoVerificacion.PARCIAL.rango) }
    var enfriamiento by remember { mutableStateOf(240) }

    LazyColumn(
        Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { TituloCuerpo26("Reglas de noticias", "Alertas por acontecimiento") }
        item { PanelReglas25(state) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = volver) {
                    Icon(Icons.Filled.ArrowBack, "Volver a noticias", tint = Cian)
                }
                Text(
                    "ALERTAS DE NOTICIAS", color = TextoSuave,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
            }
            Text(
                "Opcionales y desactivadas por defecto: solo avisan las reglas que crees. " +
                    "Se evalúan al actualizar noticias en la app y, si hay reglas activas, " +
                    "en la revisión de segundo plano cada 15 minutos con conexión.",
                color = TextoSuave, fontSize = 12.sp
            )
            if (!permiso && Build.VERSION.SDK_INT >= 33) {
                Spacer(Modifier.height(8.dp))
                Tarjeta {
                    Text(
                        "Las notificaciones están sin permiso: las alertas de noticias " +
                            "no podrán avisar fuera de la app.",
                        color = Ambar, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(onClick = {
                        lanzadorPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }) { Text("Dar permiso de notificaciones", color = Cian) }
                }
            }
        }
        if (state.reglasNoticias.isEmpty() && !creando) {
            item {
                Tarjeta {
                    Text(
                        "Sin reglas de noticias. Crea una por activo o palabra clave " +
                            "con el nivel mínimo de verificación que quieras.",
                        color = TextoSuave
                    )
                }
            }
        }
        items(state.reglasNoticias, key = { it.id }) { regla ->
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoVolumen22(
                        if (regla.esActivo) {
                            ACTIVOS.firstOrNull { it.id == regla.texto }
                                ?.simbolo ?: regla.texto.uppercase()
                        } else {
                            regla.texto.take(2).uppercase()
                        },
                        if (regla.activa) Verde else TextoSuave, 36
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            regla.descripcion(), color = Texto,
                            fontWeight = FontWeight.SemiBold, fontSize = 14.sp
                        )
                        Text(
                            "Enfriamiento ${regla.enfriamientoMin / 60} h" +
                                if (regla.ultimaDisparadaEn != null) {
                                    " · último aviso ${formatoHora(regla.ultimaDisparadaEn)}"
                                } else {
                                    " · aún sin avisar"
                                },
                            color = TextoSuave, fontSize = 12.sp
                        )
                        Badge22(
                            if (regla.activa) "ACTIVA" else "PAUSADA",
                            regla.activa
                        )
                    }
                    Switch(
                        checked = regla.activa,
                        onCheckedChange = { vm.guardarReglaNoticia(regla.copy(activa = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Fondo, checkedTrackColor = Verde
                        )
                    )
                    IconButton(onClick = { vm.borrarReglaNoticia(regla.id) }) {
                        Icon(Icons.Filled.Delete, "Borrar regla", tint = Rojo)
                    }
                }
            }
        }
        item {
            if (!creando) {
                Button(
                    onClick = { creando = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Cian, contentColor = Fondo
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Add, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Nueva alerta de noticias", fontWeight = FontWeight.Bold)
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth()
                        .relieve1000(Cian, RoundedCornerShape(16.dp), elevacion = 26).border(1.4.dp, Borde, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Nueva alerta", color = Texto, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ChipFiltro("Por activo", esActivo) { esActivo = true }
                            ChipFiltro("Por palabra clave", !esActivo) { esActivo = false }
                        }
                        Spacer(Modifier.height(8.dp))
                        if (esActivo) {
                            Row(
                                Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ACTIVOS.forEach { def ->
                                    ChipFiltro(def.simbolo, activoElegido == def.id) {
                                        activoElegido = def.id
                                    }
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = palabraClave,
                                onValueChange = { palabraClave = it },
                                label = { Text("Palabra clave (ej.: ETF, Banxico, hackeo)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Nivel mínimo de verificación",
                            color = Texto, fontSize = 13.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                EstadoVerificacion.NO_VERIFICADA,
                                EstadoVerificacion.EN_DESARROLLO,
                                EstadoVerificacion.PARCIAL,
                                EstadoVerificacion.CONFIRMADA
                            ).forEach { estado ->
                                ChipFiltro(
                                    estado.etiqueta,
                                    estadoMinimo == estado.rango
                                ) { estadoMinimo = estado.rango }
                            }
                        }
                        Text(
                            "Con «Confirmada» solo avisa cuando hay fuente oficial o " +
                                "dos fuentes que coinciden; con «No verificada» avisa " +
                                "también de rumores de una sola fuente.",
                            color = TextoSuave, fontSize = 12.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("Enfriamiento entre avisos", color = Texto, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(60 to "1 h", 240 to "4 h", 720 to "12 h", 1440 to "24 h")
                                .forEach { (min, etiqueta) ->
                                    ChipFiltro(etiqueta, enfriamiento == min) {
                                        enfriamiento = min
                                    }
                                }
                        }
                        Spacer(Modifier.height(12.dp))
                        val puedeGuardar = esActivo || palabraClave.isNotBlank()
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { creando = false },
                                modifier = Modifier.weight(1f)
                            ) { Text("Cancelar", color = TextoSuave) }
                            Button(
                                onClick = {
                                    vm.guardarReglaNoticia(
                                        ReglaNoticia(
                                            texto = if (esActivo) activoElegido
                                            else palabraClave.trim(),
                                            esActivo = esActivo,
                                            estadoMinimo = estadoMinimo,
                                            enfriamientoMin = enfriamiento,
                                            creadaEn = System.currentTimeMillis()
                                        )
                                    )
                                    if (!permiso && Build.VERSION.SDK_INT >= 33) {
                                        lanzadorPermiso.launch(
                                            Manifest.permission.POST_NOTIFICATIONS
                                        )
                                    }
                                    creando = false
                                    palabraClave = ""
                                },
                                enabled = puedeGuardar,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Verde, contentColor = Fondo
                                )
                            ) { Text("Guardar alerta", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(Ambar.copy(alpha = 0.10f))
                    .border(1.dp, Ambar.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Text(
                    "Nunca se avisa dos veces del mismo expediente por la misma regla. " +
                        "El estado puede subir cuando lleguen más fuentes; si entonces " +
                        "alcanza tu nivel y pasó el enfriamiento, avisará.",
                    color = TextoSuave, fontSize = 12.sp
                )
            }
        }
    }
}
