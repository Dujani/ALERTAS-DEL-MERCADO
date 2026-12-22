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
        Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                tituloEnLinea = true, denso = true
            )
            // Fase 31 (referencia fase03): titulo -> buscador ->
            // Estado/Fuente/Activo -> estados -> acontecimientos.
            // Pestañas Todas/Declaraciones y Alertas pasan debajo
            // de las tarjetas, sin perder ninguna funcion.
            // Fase 32 densidad: buscador compacto, filtros de una
            // fila y los 5 estados visibles en una fila, como la
            // referencia fase03.
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = busqueda, onValueChange = { busqueda = it },
                placeholder = {
                    Text(
                        "Buscar noticias, eventos o activos…",
                        fontSize = 13.sp
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().height(44.dp)
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ChipDenso32(
                    "Estado: " + (estadoFiltro?.etiqueta ?: "Todos") + " ⌄",
                    Modifier.weight(1.15f),
                    elegido = estadoFiltro != null
                ) { filtrosAbiertos = !filtrosAbiertos }
                ChipDenso32(
                    "Fuente: Todas ⌄", Modifier.weight(1f),
                    elegido = filtrosAbiertos
                ) { filtrosAbiertos = !filtrosAbiertos }
                ChipDenso32(
                    "Activo: " + (activoFiltro?.uppercase() ?: "Todos") + " ⌄",
                    Modifier.weight(1.1f),
                    elegido = activoFiltro != null
                ) { filtrosAbiertos = !filtrosAbiertos }
                ChipDenso32("⚙", Modifier.width(36.dp), elegido = filtrosAbiertos) {
                    filtrosAbiertos = !filtrosAbiertos
                }
            }
            Spacer(Modifier.height(5.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                ChipDenso32(
                    "Todos", Modifier.weight(0.85f),
                    elegido = estadoFiltro == null, fontSize = 9f
                ) { estadoFiltro = null }
                EstadoVerificacion.entries
                    .filter { it != EstadoVerificacion.DESMENTIDA }
                    .forEach { estado ->
                        ChipDenso32(
                            "● " + etiquetaEstadoCorta32(estado),
                            Modifier.weight(pesoEstado32(estado)),
                            color = colorEstado(estado),
                            elegido = estadoFiltro == estado, fontSize = 9f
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
            // Fase 32: conteo conservado bajo las tarjetas.
            Text(
                "${visibles.size} expedientes · ${state.news.size} titulares de " +
                    "${state.news.map { it.fuente }.distinct().size} fuentes",
                color = TextoSuave, fontSize = 11.sp
            )
            Spacer(Modifier.height(6.dp))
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
    // Fase 32 densidad (lámina fase03): icono hexagonal, ACONTECI-
    // MIENTO + estado, hora a la derecha, titular, resumen, tags y
    // fila dividida gráfico real | caja de fuentes, con pie
    // expediente/Ver expediente. Datos anteriores conservados:
    // quién declara, primaria, traducción y reacción medida van en
    // la caja de fuentes y el pie, sin filas extra.
    val reaccion = reaccionDeExpediente(state, expediente)
    val simbolo = expediente.activos.firstOrNull()?.let { id ->
        ACTIVOS.firstOrNull { it.id == id }?.simbolo
    } ?: ""
    val velas = expediente.activos.firstOrNull()
        ?.let { state.quotes[it]?.velas }
    val colorEstadoExp = colorEstado(expediente.estado)
    val hora = if (expediente.ultimaPublicacionEn > 0) {
        antigüedad(
            expediente.ultimaPublicacionEn, System.currentTimeMillis()
        )
    } else ""
    val detalleFuente = listOfNotNull(
        expediente.clasificacion.quien?.let { "Declara: $it" },
        expediente.items.firstOrNull { it.estaTraducido }
            ?.let { marcaTraduccion(it.idiomaDetectado) },
        if (expediente.items.any {
                it.estadoTraduccion == "SIN_TRADUCIR"
            }) "sin traducir · ver motivo en el expediente" else null
    ).joinToString(" · ")
    val tags = (expediente.activos.map { id ->
        ACTIVOS.firstOrNull { it.id == id }?.simbolo ?: id.uppercase()
    } + expediente.categorias).take(3)
    TarjetaDensa32(
        Modifier.fillMaxWidth(), acento = colorEstadoExp, alTocar = alPulsar
    ) {
        Row(verticalAlignment = Alignment.Top) {
            IconoHex32(
                simbolo.ifBlank {
                    expediente.clasificacion.actor.etiqueta.take(2)
                },
                colorEstadoExp, 38
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "ACONTECIMIENTO " +
                            (indice + 1).toString().padStart(2, '0'),
                        color = Cian, fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp, maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Tag32(
                        "● " + expediente.estado.etiqueta.uppercase(),
                        colorEstadoExp, destacada = true
                    )
                }
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        expediente.titulo, color = Texto, fontSize = 14.sp,
                        fontWeight = FontWeight.Bold, lineHeight = 17.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (hora.isNotBlank()) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "◷ $hora", color = TextoSuave, fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                }
                expediente.items.firstOrNull()?.resumenMostrado
                    ?.takeIf { it.isNotBlank() }?.let { resumen ->
                        Text(
                            resumen, color = TextoSuave, fontSize = 11.5.sp,
                            lineHeight = 14.sp, maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                if (tags.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        tags.forEachIndexed { i, tag ->
                            Tag32(tag, if (i == 0) Ambar else Cian, i == 0)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(Modifier.weight(1.05f)) {
                if (velas != null && velas.size >= 2) {
                    VelasDensas32(velas)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            simbolo, color = TextoSuave, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (reaccion != null) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                formatoVariacion(reaccion),
                                color = if (reaccion >= 0) Verde else Rojo,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Tag32("1H", Cian)
                    }
                } else if (reaccion != null) {
                    Text(
                        formatoVariacion(reaccion) +
                            " coincidió con esa reacción" +
                            if (simbolo.isNotEmpty()) " en $simbolo" else "",
                        color = if (reaccion >= 0) Verde else Rojo,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column(
                Modifier.weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Cian.copy(alpha = 0.06f))
                    .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(9.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    expediente.fuentes.joinToString(" → ")
                        .ifBlank { "Sin fuente identificada" },
                    color = Texto, fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Text(
                    when {
                        expediente.fuentes.size > 1 ->
                            "✓ ${expediente.fuentes.size} fuentes" +
                                if (expediente.hayPrimaria) {
                                    " · primaria oficial"
                                } else ""
                        expediente.fuentes.size == 1 ->
                            "1 fuente" +
                                if (expediente.hayPrimaria) {
                                    " · primaria oficial"
                                } else " · sin confirmar"
                        else -> "Sin confirmación"
                    },
                    color = if (expediente.fuentes.size > 1) Verde
                    else TextoSuave,
                    fontSize = 10.5.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (detalleFuente.isNotBlank()) {
                    Text(
                        detalleFuente, color = TextoSuave, fontSize = 10.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "🛡 Expediente · ${expediente.fuentes.size}/" +
                    "${expediente.items.size} fuentes · " +
                    expediente.clasificacion.actor.etiqueta,
                color = TextoSuave, fontSize = 10.5.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                "Ver expediente ›", color = Cian, fontSize = 11.sp,
                fontWeight = FontWeight.Bold, maxLines = 1
            )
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
                Text("ABRIR ORIGINAL ›", color = Verde, fontSize = 13.sp)
            }
        }
        item {
            Tarjeta {
                Text("QUÉ SIGNIFICA CADA ESTADO", color = Texto, fontWeight = FontWeight.Bold)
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
    var aEliminar59 by remember { mutableStateOf<ReglaNoticia?>(null) }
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
                    }) { Text("DAR PERMISO DE NOTIFICACIONES", color = Cian) }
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
                    IconButton(onClick = { aEliminar59 = regla }) {
                        Icon(Icons.Filled.Delete, "Borrar regla", tint = Rojo)
                    }
                }
            }
        }
        item {
            if (!creando) {
                Button(
                    onClick = { creando = true },
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF000000), contentColor = Cian
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Add, null)
                    Spacer(Modifier.width(6.dp))
                    Text("NUEVA ALERTA DE NOTICIAS", fontWeight = FontWeight.Bold)
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth()
                        .relieve1000(Cian, RoundedCornerShape(16.dp), elevacion = 26).border(1.4.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("NUEVA ALERTA", color = Texto, fontWeight = FontWeight.Bold)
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
                                label = { Text("PALABRA CLAVE (EJ.: ETF, BANXICO, HACKEO)") },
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
                        Text("ENFRIAMIENTO ENTRE AVISOS", color = Texto, fontSize = 13.sp)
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
                            ) { Text("CANCELAR", color = TextoSuave) }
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
                                    containerColor = Color(0xFF000000), contentColor = Verde
                                )
                            ) { Text("GUARDAR ALERTA", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(Ambar.copy(alpha = 0.10f))
                    .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(12.dp))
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
    aEliminar59?.let { r ->
        ConfirmacionEliminar59(
            descripcion = r.descripcion(),
            alCancelar = { aEliminar59 = null },
            alConfirmar = { vm.borrarReglaNoticia(r.id); aEliminar59 = null })
    }
}
