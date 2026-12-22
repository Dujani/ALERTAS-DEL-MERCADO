package com.dujani.cryptoalert

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

// ---------- Fase 6: pantallas clon de fase06-*.webp ----------
// Fase 22: filas densas con badge/mini-velas, TrioStats22,
// Subtarjetas22 (A favor|En contra, Riesgos|Invalidación),
// Rejilla22 de modos y BarraSegmentada22 de niveles.
// Etiquetas tal cual las imágenes aprobadas; valores reales medidos.

@Composable
private fun ChipFase6(texto: String, seleccionado: Boolean, alTocar: () -> Unit) {
    Chip27(texto, Cian, elegido = seleccionado, alTocar = alTocar)  // Fase 27
}

@Composable
private fun EtiquetaFase6(texto: String, color: Color) {
    Etiqueta27(texto, color)  // Fase 27
}

private fun fmtUsd(v: Double): String =
    "$" + String.format(Locale.US, "%.4f", v).trimEnd('0').trimEnd('.')
        .ifEmpty { "0" }

@Composable
fun PantallaIA(
    state: UiState,
    vm: CryptoViewModel,
    abrirActivo: (AssetDef) -> Unit
) {
    var vista by remember { mutableStateOf("Análisis IA") }
    val vistas = listOf(
        "Análisis IA", "Modos de IA", "Clave y gasto", "Evidencias"
    )
    Column(Modifier.fillMaxSize().padding(14.dp)) {
        BarraFaseReferencia(
            etiquetaFase = "FASE 6 · ANÁLISIS IA",
            subtitulo = "Señales · Radar · IA",
            chip = "● IA ACTIVA"
        )
        Spacer(Modifier.height(10.dp))
        // Fase 31: tarjeta de analisis primero como la referencia;
        // pestanas Modos/Clave/Evidencias debajo, sin perderlas.
        Box(Modifier.weight(1f)) {
            when (vista) {
                "Modos de IA" -> VistaModosIA(state, vm)
                "Clave y gasto" -> VistaClaveGastoIA(state, vm)
                "Evidencias" -> VistaEvidenciasIA(state, vm, abrirActivo)
                else -> VistaAnalisisIA(state, vm, abrirActivo) { vista = it }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            vistas.forEach { v ->
                ChipFase6(v, vista == v) { vista = v }
            }
        }
    }
}

// ----- ANÁLISIS IA (clon fase06-analisis-ia) -----

@Composable
private fun VistaAnalisisIA(
    state: UiState,
    vm: CryptoViewModel,
    abrirActivo: (AssetDef) -> Unit,
    irA: (String) -> Unit
) {
    val alcance = rememberCoroutineScope()
    val seguidos = remember(state.ajustes) {
        val ids = state.ajustes.activosActivos
        ACTIVOS.filter { it.id in ids } + state.ajustes.seguidosExtraDefs()
    }
    var defSel by remember {
        mutableStateOf(seguidos.firstOrNull() ?: ACTIVOS.first())
    }
    var busqueda by remember { mutableStateOf("") }
    var resultados by remember { mutableStateOf<List<ItemCatalogo>>(emptyList()) }
    var buscando by remember { mutableStateOf(false) }
    var generando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var preparacion by remember {
        mutableStateOf<CryptoViewModel.PreparacionIA?>(null)
    }
    val analisis = state.iaAnalisis
    val quote = state.quotes[defSel.id]

    fun ejecutar(prep: CryptoViewModel.PreparacionIA) {
        generando = true
        error = null
        alcance.launch {
            try {
                vm.ejecutarIA(prep)
                preparacion = null
            } catch (e: Exception) {
                error = e.message ?: "No se pudo completar el análisis."
            } finally {
                generando = false
            }
        }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (resultados.isNotEmpty()) {
            item { CabeceraTabla22(listOf("ACTIVO", "CATEGORÍA", "GRÁFICO")) }
        }
        items(resultados.take(8)) { item ->
            val elegir = {
                defSel = item.aDef()
                resultados = emptyList()
                busqueda = ""
            }
            Tarjeta(alTocar = elegir) {
                FilaDensa22(
                    simbolo = item.simbolo.take(2),
                    nombre = "${item.simbolo} · ${item.nombre}",
                    subtitulo = "${item.categoria.etiqueta} · ${item.fuente}",
                    color = Cian, alTocar = elegir
                ) {
                    MiniVelas(
                        item.serie.zipWithNext { a, b ->
                            Vela(0L, a, maxOf(a, b), minOf(a, b), b)
                        }
                    )
                }
            }
        }
        item {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoHexagono(defSel.simbolo, Verde)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Análisis IA", color = Texto,
                            fontWeight = FontWeight.Bold, fontSize = 22.sp
                        )
                        Text(
                            "${defSel.simbolo} · ${defSel.nombre}",
                            color = TextoSuave, fontSize = 13.sp
                        )
                    }
                    val sesgo = analisis?.takeIf { it.assetId == defSel.id }
                        ?.sesgo
                    if (sesgo != null) {
                        EtiquetaFase6(
                            sesgo,
                            when {
                                sesgo.contains("ALCISTA") -> Verde
                                sesgo.contains("BAJISTA") -> Rojo
                                else -> Ambar
                            }
                        )
                    }
                }
                if (quote != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            formatoPrecio(quote.precio, defSel.decimales),
                            color = Texto, fontWeight = FontWeight.Bold,
                            fontSize = 26.sp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            formatoVariacion(quote.variacion24h),
                            color = if (quote.variacion24h >= 0) Verde else Rojo,
                            fontWeight = FontWeight.Bold, fontSize = 15.sp
                        )
                    }
                    Text(
                        "Actualización " + antigüedad(
                            quote.datoEn, System.currentTimeMillis()
                        ) + " · ${quote.fuente}",
                        color = TextoSuave, fontSize = 12.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        EtiquetaFase6("EMA 21", Cian)
                        Spacer(Modifier.width(6.dp))
                        EtiquetaFase6("VOLUMEN", Verde)
                    }
                    GraficoVelas(quote.velas.takeLast(60))
                    TrioStats22(
                        listOf(
                            Triple(
                                formatoPrecio(quote.precio, defSel.decimales),
                                "Precio · ${quote.fuente}", Texto
                            ),
                            Triple(
                                formatoVariacion(quote.variacion24h),
                                "Variación 24 h",
                                if (quote.variacion24h >= 0) Verde else Rojo
                            ),
                            Triple(
                                analisis?.takeIf { it.assetId == defSel.id }
                                    ?.let { "${it.confianza}%" } ?: "—",
                                "Confianza IA", Cian
                            )
                        )
                    )
                } else {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Sin precio guardado de este activo todavía; al " +
                            "generar se consultará su fuente real.",
                        color = Ambar, fontSize = 13.sp
                    )
                }
                if (analisis != null && analisis.assetId == defSel.id) {
                    Spacer(Modifier.height(10.dp))
                    Text("RESUMEN", color = Cian, fontWeight = FontWeight.Bold)
                    Text(analisis.resumen, color = Texto, fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Modo que respondió: ${analisis.modoUsado} · " +
                            "${analisis.proveedor} · ${analisis.modelo}" +
                            (analisis.costeUsd?.let {
                                " · coste medido ${fmtUsd(it)} USD"
                            } ?: " · coste desconocido (servidor propio)"),
                        color = TextoSuave, fontSize = 12.sp
                    )
                    state.iaDecision?.let {
                        Text(
                            "Automático: $it",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Evidencias", color = Texto,
                            fontWeight = FontWeight.Bold, fontSize = 16.sp
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "${analisis.evidencias.size} señales",
                            color = Cian, fontSize = 13.sp
                        )
                    }
                    CabeceraTabla22(listOf("EVIDENCIA", "FUENTE", "SENTIDO"))
                    analisis.evidencias.take(6).forEach { e ->
                        FilaDensa22(
                            simbolo = when (e.aFavor) {
                                true -> "✓"; false -> "✕"; null -> "•"
                            },
                            nombre = e.titulo,
                            subtitulo = "${e.fuente} · " + antigüedad(
                                e.horaEn, System.currentTimeMillis()
                            ),
                            badge = when (e.aFavor) {
                                true -> "A favor"
                                false -> "En contra"
                                null -> "Contexto"
                            },
                            badgePositivo = e.aFavor != false,
                            color = when (e.aFavor) {
                                true -> Verde; false -> Rojo; null -> Cian
                            }
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            "Confianza", color = Texto,
                            fontWeight = FontWeight.Bold, fontSize = 16.sp
                        )
                        Spacer(Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${analisis.confianza}%",
                                color = Verde, fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            )
                            Text(
                                nivelConfianza(analisis.confianza),
                                color = Verde, fontSize = 12.sp
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { analisis.confianza / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = Verde, trackColor = Tarjeta2,
                        strokeCap = StrokeCap.Round
                    )
                    BarraSegmentada22(analisis.confianza / 100f, Verde)
                    Row(Modifier.fillMaxWidth()) {
                        Text("0%", color = TextoSuave, fontSize = 11.sp)
                        Spacer(Modifier.weight(1f))
                        Text("100%", color = TextoSuave, fontSize = 11.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Subtarjetas22(
                        izquierda = {
                            Column {
                                Text(
                                    "⚠ Riesgos", color = Ambar,
                                    fontWeight = FontWeight.Bold, fontSize = 16.sp
                                )
                                BarraSegmentada22(
                                    (analisis.riesgos.size / 5f).coerceIn(0f, 1f),
                                    Ambar, 10
                                )
                                analisis.riesgos.forEach {
                                    Text("• $it", color = TextoSuave, fontSize = 13.sp)
                                }
                            }
                        },
                        derecha = {
                            Column {
                                Text(
                                    "Invalidación", color = Rojo,
                                    fontWeight = FontWeight.Bold, fontSize = 16.sp
                                )
                                Text(
                                    analisis.invalidacion,
                                    color = TextoSuave, fontSize = 13.sp
                                )
                            }
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = { irA("Evidencias") }) {
                        Text("VER EVIDENCIAS, CONFIANZA Y RIESGOS")
                    }
                }
            }
        }
        item {
            if (error != null) {
                Text(error!!, color = Rojo, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
            }
            Button(
                onClick = {
                    generando = true
                    error = null
                    alcance.launch {
                        try {
                            val prep = vm.prepararIA(defSel)
                            if (prep.modoResuelto == ModoIA.LOCAL) {
                                vm.ejecutarIA(prep)
                            } else {
                                preparacion = prep
                            }
                        } catch (e: Exception) {
                            error = e.message
                                ?: "No se pudo preparar el análisis."
                        } finally {
                            generando = false
                        }
                    }
                },
                enabled = !generando,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF000000), contentColor = Verde
                )
            ) {
                if (generando) {
                    CircularProgressIndicator(
                        color = Fondo, modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    "GENERAR ANÁLISIS",
                    fontWeight = FontWeight.Bold, fontSize = 17.sp
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Modo actual: " + (ModoIA.entries.firstOrNull {
                    it.name == state.ajustes.modoIA
                }?.etiqueta ?: "Automático") +
                    " · Sin conexión, Local y el historial siguen disponibles.",
                color = TextoSuave, fontSize = 12.sp
            )
        }
        item {
            Text(
                "Todo el mercado sin excepción: elige cualquier activo " +
                    "seguido o búscalo. Local no envía nada; Online y Nube " +
                    "muestran la vista previa exacta antes de enviar.",
                color = TextoSuave, fontSize = 13.sp
            )
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                seguidos.forEach { def ->
                    ChipFase6(def.simbolo, defSel.id == def.id) { defSel = def }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    label = { Text("BUSCAR EN TODO EL MERCADO") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        buscando = true
                        alcance.launch {
                            try {
                                resultados =
                                    vm.buscarCripto(busqueda) +
                                        vm.buscarTradicional(busqueda)
                            } catch (_: Exception) {
                                resultados = emptyList()
                            } finally {
                                buscando = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF000000), contentColor = Cian
                    )
                ) { Text("BUSCAR") }
            }
            if (buscando) {
                Spacer(Modifier.height(6.dp))
                CircularProgressIndicator(color = Cian, modifier = Modifier.size(20.dp))
            }
        }
        if (state.iaHistorial.isNotEmpty()) {
            item {
                Text(
                    "Historial de análisis",
                    color = Texto, fontWeight = FontWeight.Bold, fontSize = 16.sp
                )
            }
            item { CabeceraTabla22(listOf("ACTIVO", "CONFIANZA", "MODO")) }
            items(state.iaHistorial.take(10)) { a ->
                Tarjeta {
                    FilaDensa22(
                        simbolo = a.simbolo.take(2),
                        nombre = "${a.simbolo} · ${a.sesgo}",
                        subtitulo = "${a.modoUsado} · ${a.proveedor} · " +
                            antigüedad(a.generadoEn, System.currentTimeMillis()),
                        valor = "${a.confianza} %",
                        badge = a.modoUsado,
                        badgePositivo = a.modoUsado != "Local",
                        color = if (a.modoUsado == "Local") Cian else Verde
                    )
                    BarraSegmentada22(a.confianza / 100f, Cian)
                }
            }
        }
    }

    val prep = preparacion
    if (prep != null) {
        val consentido = !necesitaConsentimiento(
            prep.destino, state.ajustes.consentimientoIA
        )
        AlertDialog(
            onDismissRequest = { preparacion = null },
            containerColor = Color(0xFF000000),
            title = {
                Text("VISTA PREVIA EXACTA DEL ENVÍO", color = Texto)
            },
            text = {
                Column(
                    Modifier.height(420.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        "Destino: ${prep.destino}",
                        color = Cian, fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Coste estimado: " + (prep.costeEstimado?.let {
                            fmtUsd(it) + " USD"
                        } ?: "desconocido (servidor propio o compatible)") +
                            " · ~${prep.tokensEstimados} tokens de entrada, " +
                            "máximo $TOKENS_SALIDA_MAX de salida.",
                        color = TextoSuave, fontSize = 13.sp
                    )
                    if (!consentido) {
                        Text(
                            "Es la primera vez que se envía a este destino " +
                                "(o cambió): hace falta tu consentimiento.",
                            color = Ambar, fontSize = 13.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Esto es exactamente lo que se enviará, nada más:",
                        color = Texto, fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(prep.prompt, color = TextoSuave, fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!consentido) {
                            vm.guardarAjustes(
                                state.ajustes.copy(
                                    consentimientoIA = prep.destino
                                )
                            )
                        }
                        ejecutar(prep)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF000000), contentColor = Verde
                    )
                ) {
                    Text(
                        if (consentido) "Enviar y analizar"
                        else "Consiento y enviar"
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { preparacion = null }) {
                    Text("CANCELAR", color = TextoSuave)
                }
            }
        )
    }
}

// ----- MODOS DE IA (clon fase06-modos-ia) -----

@Composable
private fun VistaModosIA(state: UiState, vm: CryptoViewModel) {
    val ajustes = state.ajustes
    val modoSel = ModoIA.entries.firstOrNull { it.name == ajustes.modoIA }
        ?: ModoIA.AUTOMATICO
    val proveedorSel = ProveedorIA.entries.firstOrNull {
        it.name == ajustes.proveedorIA
    } ?: ProveedorIA.OPENAI
    var endpointNube by remember(ajustes.endpointNube) {
        mutableStateOf(ajustes.endpointNube)
    }
    var modeloNube by remember(ajustes.modeloNube) {
        mutableStateOf(ajustes.modeloNube)
    }
    var modeloIA by remember(ajustes.modeloIA, proveedorSel) {
        mutableStateOf(ajustes.modeloIA)
    }
    var endpointCompatible by remember(ajustes.endpointCompatible) {
        mutableStateOf(ajustes.endpointCompatible)
    }

    data class TarjetaModo(
        val modo: ModoIA, val etiqueta: String, val descripcion: String,
        val chips: List<String>, val icono: String
    )
    val modos = listOf(
        TarjetaModo(
            ModoIA.LOCAL, "EN TU DISPOSITIVO",
            "Análisis 100% en tu teléfono. Sin enviar tus datos a " +
                "servidores. Ideal para máxima privacidad.",
            listOf("Privado", "Sin conexión", "Más batería"), "▣"
        ),
        TarjetaModo(
            ModoIA.ONLINE, "CONEXIÓN A INTERNET",
            "Análisis con datos en tiempo real desde internet. Mayor " +
                "velocidad de actualización y cobertura total.",
            listOf("Datos en vivo", "Rápido", "Actualización continua"), "◎"
        ),
        TarjetaModo(
            ModoIA.NUBE, "SERVIDORES IA",
            "Potencia de servidores en la nube para análisis avanzados y " +
                "mayor precisión en mercados volátiles.",
            listOf("Alta potencia", "Análisis profundo", "24/7"), "☁"
        ),
        TarjetaModo(
            ModoIA.AUTOMATICO, "RECOMENDADO",
            "La IA selecciona el mejor modo según tu conexión, batería " +
                "y tipo de análisis. Sin que tengas que pensar.",
            listOf(
                "Selección inteligente", "Optimizado", "Siempre activo"
            ), "AI"
        )
    )

    LazyColumn(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { PanelModosIA25(state) }
        item {
            Text(
                "FASE 6 · MODOS DE IA", color = Texto,
                fontWeight = FontWeight.Bold, fontSize = 26.sp
            )
            Text(
                "Elige cómo quieres que la IA analice el mercado.",
                color = TextoSuave, fontSize = 14.sp
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "MODO DE ANÁLISIS", color = Cian,
                    fontWeight = FontWeight.Bold, fontSize = 13.sp
                )
                Spacer(Modifier.weight(1f))
                EtiquetaFase6("4 MODOS DISPONIBLES", Cian)
            }
        }
        item {
            // Lámina: modos en rejilla de 2 columnas (espec22 IA).
            val bloquesModos: List<@Composable () -> Unit> = modos.map { tarjeta ->
                {
            val activo = modoSel == tarjeta.modo
            Tarjeta(alTocar = {
                vm.guardarAjustes(ajustes.copy(modoIA = tarjeta.modo.name))
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoHexagono(
                        tarjeta.icono, if (activo) Verde else Cian
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                tarjeta.modo.etiqueta, color = Texto,
                                fontWeight = FontWeight.Bold, fontSize = 19.sp
                            )
                            Spacer(Modifier.weight(1f))
                            EtiquetaFase6(
                                if (activo && tarjeta.modo == ModoIA.AUTOMATICO) {
                                    "ACTIVO · RECOMENDADO"
                                } else {
                                    tarjeta.etiqueta
                                },
                                if (activo) Verde else Cian
                            )
                        }
                        Text(
                            tarjeta.descripcion,
                            color = TextoSuave, fontSize = 13.sp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (activo) "✓" else "○",
                        color = if (activo) Verde else TextoSuave,
                        fontWeight = FontWeight.Bold, fontSize = 22.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tarjeta.chips.forEach { EtiquetaFase6(it, TextoSuave) }
                }
                if (tarjeta.modo == ModoIA.AUTOMATICO) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Reglas visibles: sin conexión o sin clave/servidor " +
                            "responde Local; análisis complejo con servidor " +
                            "propio responde Nube; con clave y presupuesto " +
                            "responde Online; si el coste supera tu límite, " +
                            "Local. El historial dice qué modo respondió.",
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
                if (tarjeta.modo == ModoIA.NUBE) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Servidor propio Casa/Rentado, compatible con " +
                            "OpenAI (chat/completions).",
                        color = TextoSuave, fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = endpointNube,
                        onValueChange = { endpointNube = it },
                        label = { Text("Endpoint Casa/Rentado (https://…)") },
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = modeloNube,
                        onValueChange = { modeloNube = it },
                        label = { Text("MODELO DEL SERVIDOR") },
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            vm.guardarAjustes(
                                ajustes.copy(
                                    endpointNube = endpointNube.trim(),
                                    modeloNube = modeloNube.trim()
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF000000), contentColor = Cian
                        )
                    ) { Text("GUARDAR SERVIDOR") }
                }
            }
                }
            }
            Rejilla22(espec22("IA").columnasRejilla, bloquesModos)
        }
        item {
            Tarjeta {
                Text(
                    "Proveedor Online", color = Texto,
                    fontWeight = FontWeight.Bold, fontSize = 17.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProveedorIA.entries.forEach { p ->
                        ChipFase6(p.nombre, proveedorSel == p) {
                            vm.guardarAjustes(
                                ajustes.copy(proveedorIA = p.name, modeloIA = "")
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (proveedorSel == ProveedorIA.COMPATIBLE) {
                        proveedorSel.notaCuota
                    } else {
                        "Modelo de partida: ${proveedorSel.modeloDefecto} · " +
                            "${fmtUsd(proveedorSel.precioEntradaMillon)} USD " +
                            "entrada / ${fmtUsd(proveedorSel.precioSalidaMillon)} " +
                            "USD salida por millón de tokens. " +
                            proveedorSel.notaCuota
                    },
                    color = TextoSuave, fontSize = 12.sp
                )
                OutlinedTextField(
                    value = modeloIA,
                    onValueChange = { modeloIA = it },
                    label = {
                        Text(
                            "Modelo (vacío = ${proveedorSel.modeloDefecto.ifBlank { "el tuyo" }})"
                        )
                    },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                if (proveedorSel == ProveedorIA.COMPATIBLE) {
                    OutlinedTextField(
                        value = endpointCompatible,
                        onValueChange = { endpointCompatible = it },
                        label = { Text("Endpoint compatible (https://…)") },
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                }
                Button(
                    onClick = {
                        vm.guardarAjustes(
                            ajustes.copy(
                                modeloIA = modeloIA.trim(),
                                endpointCompatible = endpointCompatible.trim()
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF000000), contentColor = Cian
                    )
                ) { Text("GUARDAR PROVEEDOR") }
                Spacer(Modifier.height(6.dp))
                Text(
                    if (state.iaHayClave) {
                        "Clave guardada: ${state.iaClaveEnmascarada}"
                    } else {
                        "Sin clave guardada: Online dirá qué falta y Local " +
                            "seguirá funcionando. Guárdala en Clave y gasto."
                    },
                    color = if (state.iaHayClave) Verde else Ambar,
                    fontSize = 13.sp
                )
            }
        }
        item {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("●", color = Verde, fontSize = 16.sp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "Modo actual: ${modoSel.etiqueta}",
                            color = Texto, fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Cambia según tu entorno en tiempo real.",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

// ----- CLAVE CIFRADA Y LÍMITE DE GASTO (clon fase06-clave-limite-gasto) -----

@Composable
private fun VistaClaveGastoIA(state: UiState, vm: CryptoViewModel) {
    val ajustes = state.ajustes
    var claveNueva by remember { mutableStateOf("") }
    var limite by remember(ajustes.limiteGastoIAUsd) {
        mutableStateOf(ajustes.limiteGastoIAUsd.toFloat())
    }
    var aviso by remember { mutableStateOf<String?>(null) }
    val gasto = gastoVigente(
        ajustes.gastoIAUsd, ajustes.gastoIAMes, System.currentTimeMillis()
    )
    val porcentaje = porcentajeGasto(gasto, ajustes.limiteGastoIAUsd)

    LazyColumn(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { PanelClaveGasto25(state) }
        item {
            EtiquetaFase6("FASE 6 · CLAVE CIFRADA Y LÍMITE DE GASTO", Cian)
            Spacer(Modifier.height(8.dp))
            Text(
                "Seguridad y control de tu gasto en alertas",
                color = Cian, fontSize = 14.sp
            )
        }
        item {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoHexagono("🔒", Cian)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Seguridad", color = Texto,
                            fontWeight = FontWeight.Bold, fontSize = 19.sp
                        )
                        Text(
                            "Protege tu conexión",
                            color = TextoSuave, fontSize = 13.sp
                        )
                    }
                    EtiquetaFase6(
                        if (state.iaHayClave) "● ACTIVA" else "○ SIN CLAVE",
                        if (state.iaHayClave) Verde else Ambar
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("CLAVE API", color = TextoSuave, fontSize = 13.sp)
                OutlinedTextField(
                    value = claveNueva,
                    onValueChange = { claveNueva = it },
                    placeholder = {
                        Text(
                            if (state.iaHayClave) state.iaClaveEnmascarada
                            else "Pega tu clave del proveedor"
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "🛡 Cifrada en el dispositivo",
                        color = Verde, fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "AES-256 · Solo en tu móvil",
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
                Subtarjetas22(
                    izquierda = {
                        Column {
                            Text("CIFRADO", color = TextoSuave, fontSize = 11.sp)
                            Text("AES-256-GCM", color = Verde, fontWeight = FontWeight.Bold)
                            BarraSegmentada22(1f, Verde, 10)
                        }
                    },
                    derecha = {
                        Column {
                            Text("UBICACIÓN", color = TextoSuave, fontSize = 11.sp)
                            Text("SOLO EN TU MÓVIL", color = Cian, fontWeight = FontWeight.Bold)
                            Text(
                                if (state.iaHayClave) "Clave activa" else "Sin clave",
                                color = if (state.iaHayClave) Verde else Ambar,
                                fontSize = 11.sp
                            )
                        }
                    }
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Nunca se comparte ni se envía a servidores externos, " +
                        "salvo en la cabecera de autenticación hacia el " +
                        "proveedor o servidor exacto que tú elijas y " +
                        "consientas. Nunca va en el código, el repositorio " +
                        "ni los registros, y en pantalla solo se muestra " +
                        "enmascarada.",
                    color = TextoSuave, fontSize = 12.sp
                )
                if (aviso != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(aviso!!, color = Verde, fontSize = 13.sp)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            if (claveNueva.isNotBlank()) {
                                vm.guardarClaveIA(claveNueva)
                                claveNueva = ""
                                aviso = "Clave guardada cifrada en el " +
                                    "dispositivo."
                            } else {
                                aviso = "Escribe primero la clave."
                            }
                        },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF000000), contentColor = Verde
                        )
                    ) { Text("✓ GUARDAR", fontWeight = FontWeight.Bold) }
                    OutlinedButton(
                        onClick = {
                            vm.borrarClaveIA()
                            claveNueva = ""
                            aviso = "Clave borrada del dispositivo. El " +
                                "modo Local sigue funcionando."
                        },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("CAMBIAR CLAVE", color = Texto) }
                }
            }
        }
        item {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoHexagono("▣", Cian)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Límite mensual", color = Texto,
                            fontWeight = FontWeight.Bold, fontSize = 19.sp
                        )
                        Text(
                            "Controla tu gasto en alertas IA",
                            color = TextoSuave, fontSize = 13.sp
                        )
                    }
                    EtiquetaFase6("↗ + Ajustable", Cian)
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        fmtUsd(limite.toDouble()),
                        color = Texto, fontWeight = FontWeight.Bold,
                        fontSize = 34.sp
                    )
                    Text(
                        " USD/mes", color = TextoSuave, fontSize = 15.sp
                    )
                }
                Slider(
                    value = limite,
                    onValueChange = { limite = it },
                    valueRange = 0f..50f,
                    steps = 99,
                    colors = SliderDefaults.colors(
                        thumbColor = Verde, activeTrackColor = Cian
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("GASTO USADO", color = TextoSuave, fontSize = 13.sp)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${fmtUsd(gasto)} de ${fmtUsd(ajustes.limiteGastoIAUsd)} USD",
                        color = Texto, fontSize = 13.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "$porcentaje%", color = Verde,
                        fontWeight = FontWeight.Bold, fontSize = 17.sp
                    )
                }
                LinearProgressIndicator(
                    progress = { porcentaje / 100f },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = Verde, trackColor = Tarjeta2,
                    strokeCap = StrokeCap.Round
                )
                BarraSegmentada22(porcentaje / 100f, if (porcentaje >= 80) Ambar else Verde)
                TrioStats22(
                    listOf(
                        Triple(fmtUsd(gasto), "Gasto usado USD", Texto),
                        Triple(fmtUsd(ajustes.limiteGastoIAUsd), "Límite USD/mes", Cian),
                        Triple("$porcentaje%", "Del límite", if (porcentaje >= 80) Ambar else Verde)
                    )
                )
                Row(Modifier.fillMaxWidth()) {
                    Text(
                        "Quedan ${fmtUsd(maxOf(0.0, ajustes.limiteGastoIAUsd - gasto))} USD ●",
                        color = TextoSuave, fontSize = 12.sp
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "Se reinicia el día 1 de cada mes.",
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Tokens este mes: ${ajustes.tokensIAEntradaMes} de " +
                        "entrada · ${ajustes.tokensIASalidaMes} de salida. " +
                        "Antes de cada envío se muestra el coste estimado; " +
                        "si supera el límite, no se envía.",
                    color = TextoSuave, fontSize = 12.sp
                )
                if (ajustes.avisoGastoIA && porcentaje >= 80) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "⚠ Has llegado al $porcentaje % de tu límite mensual.",
                        color = Ambar, fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Aviso antes de pagar", color = Texto,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Te avisaremos al llegar al 80% del límite",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = ajustes.avisoGastoIA,
                        onCheckedChange = {
                            vm.guardarAjustes(ajustes.copy(avisoGastoIA = it))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Fondo,
                            checkedTrackColor = Verde
                        )
                    )
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        vm.guardarAjustes(
                            ajustes.copy(
                                limiteGastoIAUsd =
                                    (limite * 2).roundToInt() / 2.0
                            )
                        )
                        aviso = "Límite mensual guardado."
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF000000), contentColor = Verde
                    )
                ) { Text("✓ GUARDAR LÍMITE", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// ----- EVIDENCIAS, CONFIANZA Y RIESGOS (clon fase06-evidencias) -----

@Composable
private fun VistaEvidenciasIA(
    state: UiState,
    vm: CryptoViewModel,
    abrirActivo: (AssetDef) -> Unit
) {
    val contexto = LocalContext.current
    val analisis = state.iaAnalisis
    LazyColumn(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { PanelEvidenciasIA25(state) }
        item {
            EtiquetaFase6("FASE 6 · EVIDENCIAS, CONFIANZA Y RIESGOS", Cian)
            Spacer(Modifier.height(8.dp))
        }
        if (analisis == null) {
            item {
                Tarjeta {
                    Text(
                        "Todavía no hay análisis. Genera uno en la pestaña " +
                            "Análisis IA; el historial guardado se verá " +
                            "aquí con su antigüedad, también sin conexión.",
                        color = TextoSuave, fontSize = 14.sp
                    )
                }
            }
            return@LazyColumn
        }
        item {
            Tarjeta {
                FilaDensa22(
                    simbolo = analisis.simbolo.take(2),
                    nombre = analisis.simbolo,
                    subtitulo = analisis.nombre + " · Actualizado " +
                        antigüedad(analisis.generadoEn, System.currentTimeMillis()),
                    valor = formatoPrecio(analisis.precio, 2),
                    badge = formatoVariacion(analisis.variacion24h),
                    badgePositivo = analisis.variacion24h >= 0,
                    color = if (analisis.variacion24h >= 0) Verde else Rojo
                ) {
                    MiniVelas(state.quotes[analisis.assetId]?.velas.orEmpty())
                }
                TrioStats22(
                    listOf(
                        Triple(
                            "${analisis.evidencias.count { it.aFavor == true }}",
                            "A favor", Verde
                        ),
                        Triple(
                            "${analisis.evidencias.count { it.aFavor == false }}",
                            "En contra", Rojo
                        ),
                        Triple("${analisis.confianza}%", "Confianza calibrada", Cian)
                    )
                )
            }
        }
        item {
            val aFavor = analisis.evidencias.filter { it.aFavor == true }
            val enContra = analisis.evidencias.filter { it.aFavor == false }
            Subtarjetas22(
                izquierda = {
                Column {
                    Column {
                        Text(
                            "✓ A favor", color = Verde,
                            fontWeight = FontWeight.Bold, fontSize = 17.sp
                        )
                        if (aFavor.isEmpty()) {
                            Text(
                                "Sin evidencias a favor medidas.",
                                color = TextoSuave, fontSize = 13.sp
                            )
                        }
                        aFavor.forEach { e ->
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "✓ ${e.titulo}", color = Texto,
                                fontSize = 13.sp, fontWeight = FontWeight.Bold
                            )
                            Text(
                                e.detalle, color = TextoSuave, fontSize = 12.sp
                            )
                            Text(
                                "${e.fuente} · " + antigüedad(
                                    e.horaEn, System.currentTimeMillis()
                                ),
                                color = Cian, fontSize = 11.sp,
                                modifier = if (e.enlace != null) {
                                    Modifier.clickable {
                                        contexto.startActivity(
                                            Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse(e.enlace)
                                            )
                                        )
                                    }
                                } else {
                                    Modifier
                                }
                            )
                        }
                    }
                }
                },
                derecha = {
                Column {
                    Column {
                        Text(
                            "✕ En contra", color = Rojo,
                            fontWeight = FontWeight.Bold, fontSize = 17.sp
                        )
                        if (enContra.isEmpty()) {
                            Text(
                                "Sin evidencias en contra medidas.",
                                color = TextoSuave, fontSize = 13.sp
                            )
                        }
                        enContra.forEach { e ->
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "✕ ${e.titulo}", color = Texto,
                                fontSize = 13.sp, fontWeight = FontWeight.Bold
                            )
                            Text(
                                e.detalle, color = TextoSuave, fontSize = 12.sp
                            )
                            Text(
                                "${e.fuente} · " + antigüedad(
                                    e.horaEn, System.currentTimeMillis()
                                ),
                                color = Cian, fontSize = 11.sp,
                                modifier = if (e.enlace != null) {
                                    Modifier.clickable {
                                        contexto.startActivity(
                                            Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse(e.enlace)
                                            )
                                        )
                                    }
                                } else {
                                    Modifier
                                }
                            )
                        }
                    }
                }
                }
            )
            val contextoEvidencias =
                analisis.evidencias.filter { it.aFavor == null }
            if (contextoEvidencias.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Tarjeta {
                    Text(
                        "Contexto medido", color = Cian,
                        fontWeight = FontWeight.Bold, fontSize = 16.sp
                    )
                    contextoEvidencias.forEach { e ->
                        FilaDensa22(
                            simbolo = "•", nombre = e.titulo,
                            subtitulo = "${e.fuente} · " + antigüedad(
                                e.horaEn, System.currentTimeMillis()
                            ),
                            badge = "Contexto", badgePositivo = true, color = Cian
                        )
                        Text(e.detalle, color = TextoSuave, fontSize = 12.sp)
                    }
                }
            }
        }
        item {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            val trazo = 14f
                            drawArc(
                                color = Tarjeta2, startAngle = 135f,
                                sweepAngle = 270f, useCenter = false,
                                topLeft = Offset(trazo, trazo),
                                size = Size(
                                    size.width - trazo * 2,
                                    size.height - trazo * 2
                                ),
                                style = Stroke(trazo, cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(Cian, Verde)
                                ),
                                startAngle = 135f,
                                sweepAngle = 270f * analisis.confianza / 100f,
                                useCenter = false,
                                topLeft = Offset(trazo, trazo),
                                size = Size(
                                    size.width - trazo * 2,
                                    size.height - trazo * 2
                                ),
                                style = Stroke(trazo, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Confianza\ncalibrada",
                                color = TextoSuave, fontSize = 11.sp
                            )
                            Text(
                                "${analisis.confianza}%",
                                color = Texto, fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Confianza calibrada ${analisis.confianza}%",
                            color = Texto, fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            "Probabilidad estimada según evidencias " +
                                "actuales. No es una recomendación.",
                            color = TextoSuave, fontSize = 13.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "● ${analisis.sesgo.lowercase()}   " +
                                "● Nivel ${nivelConfianza(analisis.confianza).lowercase()}   " +
                                "● Actualizado " + antigüedad(
                                    analisis.generadoEn,
                                    System.currentTimeMillis()
                                ),
                            color = Cian, fontSize = 12.sp
                        )
                        Text(
                            "Respondió: ${analisis.modoUsado} · " +
                                "${analisis.proveedor} · ${analisis.modelo}",
                            color = TextoSuave, fontSize = 12.sp
                        )
                    }
                }
            }
        }
        item {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "⚠ Riesgos", color = Ambar,
                        fontWeight = FontWeight.Bold, fontSize = 17.sp
                    )
                    Spacer(Modifier.weight(1f))
                    EtiquetaFase6(
                        when {
                            analisis.riesgos.size >= 3 -> "Nivel alto"
                            analisis.riesgos.size == 2 -> "Nivel medio"
                            else -> "Nivel bajo"
                        },
                        Ambar
                    )
                }
                BarraSegmentada22(
                    (analisis.riesgos.size / 5f).coerceIn(0f, 1f), Ambar
                )
                analisis.riesgos.forEach {
                    Spacer(Modifier.height(6.dp))
                    Text("• $it", color = TextoSuave, fontSize = 13.sp)
                }
            }
        }
        item {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "◎ Invalidación", color = Rojo,
                        fontWeight = FontWeight.Bold, fontSize = 17.sp
                    )
                    Spacer(Modifier.weight(1f))
                    EtiquetaFase6("CONDICIÓN CLARA", Rojo)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    analisis.invalidacion,
                    color = Texto, fontSize = 14.sp
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Escenarios (estimación, sin certeza)",
                    color = Texto, fontWeight = FontWeight.Bold
                )
                CabeceraTabla22(listOf("ESCENARIO", "PROBABILIDAD", "NIVEL"))
                analisis.escenarios.forEach { e ->
                    val colorEsc = when {
                        e.nombre.contains("alcista") -> Verde
                        e.nombre.contains("bajista") -> Rojo
                        else -> Cian
                    }
                    FilaDensa22(
                        simbolo = e.nombre.take(2), nombre = e.nombre,
                        valor = "${e.probabilidadPct}%",
                        badge = "${e.probabilidadPct}%",
                        badgePositivo = !e.nombre.contains("bajista"),
                        color = colorEsc
                    )
                    BarraSegmentada22(e.probabilidadPct / 100f, colorEsc)
                    Text(e.descripcion, color = TextoSuave, fontSize = 12.sp)
                }
                if (analisis.textoRemoto != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Texto íntegro del proveedor",
                        color = Cian, fontWeight = FontWeight.Bold
                    )
                    Text(
                        analisis.textoRemoto,
                        color = TextoSuave, fontSize = 13.sp
                    )
                }
            }
        }
    }
}
