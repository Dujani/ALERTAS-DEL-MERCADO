// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert.senales

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Fase 70: ENVIAR Y COPIAR SEÑALES dentro de AUTO TRADING,
 *  mismo diseño industrial de placas, relieve y colores.
 *  Ocho subapartados con navegación y persistencia propias.
 *  Ejecución solo Paper por el motor existente; dinero real
 *  bloqueado y declarado. */
@Composable
fun PantallaSenales70(state: UiState, trading: EstadoTrading52,
                      guardarTrading: () -> Unit) {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    val e = remember { AlmacenSenales.cargar(ctx).also { it.refrescarVencidas() } }
    var sub by remember { mutableIntStateOf(0) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var confirmacion by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var filtro by remember { mutableStateOf(Filtro70.TODAS) }

    // Formulario manual / importación
    var simbolo by remember { mutableStateOf(trading.simbolo) }
    var lado by remember { mutableStateOf(Lado52.LONG) }
    var mercado by remember { mutableStateOf(Mercado52.SPOT) }
    var exchange by remember { mutableStateOf(Exchange52.BINANCE) }
    var entrada by remember { mutableStateOf("") }
    var entradaHasta by remember { mutableStateOf("") }
    var stop by remember { mutableStateOf("") }
    var tp1 by remember { mutableStateOf("") }
    var tp2 by remember { mutableStateOf("") }
    var tp3 by remember { mutableStateOf("") }
    var temporalidad by remember { mutableStateOf("1h") }
    var apal by remember { mutableStateOf("1") }
    var riesgoTxt by remember { mutableStateOf("MEDIO") }
    var descripcion by remember { mutableStateOf("") }
    var importTexto by remember { mutableStateOf("") }
    var proveedorSel by remember { mutableStateOf("interna") }
    // Proveedores / destinos
    var provNombre by remember { mutableStateOf("") }
    var provTipo by remember { mutableStateOf("TELEGRAM") }
    var destNombre by remember { mutableStateOf("") }
    var destTipo by remember { mutableStateOf(TipoDestino70.WEBHOOK) }
    var destDestino by remember { mutableStateOf("") }
    var destSecreto by remember { mutableStateOf("") }
    // Configuración numérica
    var cfgCapital by remember { mutableStateOf(e.config.capitalAsignado.toInt().toString()) }
    var cfgTamano by remember { mutableStateOf(e.config.tamanoPosicionUsd.toInt().toString()) }
    var cfgApal by remember { mutableStateOf(e.config.apalancamientoMaximo.toString()) }
    var cfgRiesgo by remember { mutableStateOf(e.config.riesgoOperacionPct.toString()) }
    var cfgPerdida by remember { mutableStateOf(e.config.perdidaMaximaDiariaPct.toString()) }
    var cfgMaxSim by remember { mutableStateOf(e.config.maxSimultaneas.toString()) }

    fun actualizar(bloque: () -> Unit) {
        bloque(); AlmacenSenales.guardar(ctx, e); guardarTrading(); tick++
    }
    fun precioDe(sim: String): Double? {
        val def = activos43(state).firstOrNull {
            it.simbolo.equals(sim, true) } ?: ACTIVOS.firstOrNull {
            it.simbolo.equals(sim, true) }
        return def?.let { state.quotes[it.id]?.precio }
    }
    fun serieDe(sim: String): List<Double> {
        val def = activos43(state).firstOrNull {
            it.simbolo.equals(sim, true) } ?: return emptyList()
        return cierres43(state, def.id)
    }
    fun analizar(s: Senal70) {
        val ev = Motor70.evaluar(s, serieDe(s.simbolo), precioDe(s.simbolo))
        s.evaluacionIa = ev.texto; s.recomendacionIa = ev.recomendacion
        e.registrar("EVALUACIÓN IA", "${s.simbolo}: ${ev.recomendacion}", s.id)
    }
    fun publicar(s: Senal70) {
        val errores = Motor70.validar(s)
        if (errores.isNotEmpty()) {
            mensaje = "No se publica: " + errores.joinToString("; "); return
        }
        val activos = e.destinos.filter { it.activo }
        if (activos.isEmpty()) {
            mensaje = "PRÓXIMAMENTE: crea un destino (Telegram, webhook " +
                "HTTPS o API propia) para publicar de verdad"; return
        }
        mensaje = "Publicando en ${activos.size} destino(s)…"
        alcance.launch {
            var exitos = 0; val detalle = mutableListOf<String>()
            for (d in activos) {
                val espera = 10_000L -
                    (System.currentTimeMillis() - d.ultimoEnvioEn)
                if (d.ultimoEnvioEn > 0 && espera > 0) {
                    detalle += "${d.nombre}: límite de frecuencia, " +
                        "espera ${espera / 1000} s"; continue
                }
                val r = withContext(Dispatchers.IO) {
                    Red70.enviar(ctx, state.ajustes.urlServidor, d, s) }
                d.ultimoEnvioEn = System.currentTimeMillis()
                d.ultimoResultado = if (r.first in 200..299)
                    "ENTREGADA ${r.first}" else "ERROR ${r.first}: ${r.second}"
                if (r.first in 200..299) { exitos++
                    if (d.id !in s.destinosEnviados) s.destinosEnviados += d.id }
                detalle += "${d.nombre}: ${d.ultimoResultado}"
                e.registrar(if (r.first in 200..299) "PUBLICADA"
                    else "ERROR DISTRIBUCIÓN",
                    "${d.nombre} (${d.tipo.name}) ${r.first}", s.id)
            }
            if (exitos > 0) s.estado = EstadoSenal70.PUBLICADA
            AlmacenSenales.guardar(ctx, e); tick++
            mensaje = detalle.joinToString(" · ")
        }
    }
    fun copiar(s: Senal70, automatica: Boolean = false) {
        val r = Motor70.copiar(e, trading, s, precioDe(s.simbolo), automatica)
        actualizar { }
        mensaje = r
    }
    fun generarIa() {
        if (e.config.recepcionPausada) {
            mensaje = "Emergencia: recepción pausada"; return
        }
        var mejor: Senal70? = null; var mejorConf = -1
        for (def in activos43(state)) {
            val q = state.quotes[def.id] ?: continue
            val base = Motor52.senal(def.simbolo,
                cierres43(state, def.id), q.precio) ?: continue
            if (base.direccion == "NEUTRAL") continue
            if (base.confianza > mejorConf) {
                mejorConf = base.confianza
                mejor = Motor70.desdeIaCentral(def.simbolo,
                    cierres43(state, def.id), q.precio,
                    e.config.exchangeDestino,
                    if (base.direccion == "SHORT") Mercado52.FUTUROS
                    else Mercado52.SPOT)
            }
        }
        val s = mejor
        if (s == null) {
            mensaje = "Sin oportunidad válida con serie real: no se inventa"
            return
        }
        actualizar { Motor70.recibir(e, s); analizar(s) }
        mensaje = "Señal IA ${s.simbolo} ${s.lado.name} creada (hipótesis)"
        if (e.config.distribucionAutomatica ||
            e.config.modo == ModoSenales70.GENERAR_DISTRIBUIR) publicar(s)
        if (e.config.modo == ModoSenales70.GENERAR_EJECUTAR)
            copiar(s, automatica = true)
    }

    Cuerpo43 {
        key(tick) {
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.SwapHoriz, null, tint = Ambar41,
                    modifier = Modifier.size(42.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("ENVIAR Y COPIAR SEÑALES", color = Crema42,
                        fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                    Text("DENTRO DE AUTO TRADING · PAPER · DINERO REAL BLOQUEADO",
                        color = Rojo43, fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
                Chip43(e.config.modo.titulo.uppercase(),
                    elegido = !e.config.copiasDetenidas)
            }
            Text("Genera, publica, recibe, valida y administra señales. " +
                "La ejecución es del motor existente y manda el " +
                "administrador de riesgo. Nada se simula como conectado.",
                color = Suave43, fontSize = 12.sp)
        } }
        mensaje?.let { Text(it.uppercase(), color = Ambar41,
            fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        // Navegación interna: ocho subapartados
        Motor70.subapartados.chunked(2).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                fila.forEach { nombre ->
                    val idx = Motor70.subapartados.indexOf(nombre)
                    Chip43(nombre, elegido = sub == idx,
                        modifier = Modifier.weight(1f)) { sub = idx }
                }
            }
        }
        // Emergencia siempre visible
        Placa43(Modifier.fillMaxWidth(), acento = Rojo43) { Column {
            Text("BOTÓN DE EMERGENCIA", color = Rojo43, fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold)
            Text("Pausa recepción, detiene copias y ejecución y cancela " +
                "pendientes de señales. No cierra posiciones abiertas.",
                color = Suave43, fontSize = 12.sp)
            Botones52(listOf(
                "EMERGENCIA: DETENER SEÑALES" to {
                    confirmacion = "Detener recepción, copias y ejecución " +
                        "de señales. Las posiciones abiertas no se cierran." to {
                        var r = ""
                        actualizar { r = Motor70.emergencia(e, trading) }
                        mensaje = r } },
                "REACTIVAR SEÑALES" to { actualizar {
                    e.config.recepcionPausada = false
                    e.config.copiasDetenidas = false
                    e.config.ejecucionDesactivada = false
                    e.registrar("REACTIVADO", "Señales reactivadas por ti") }
                    mensaje = "Señales reactivadas" }
            ))
        } }

        when (sub) {
        0 -> { // Panel de señales
            Etiqueta43("PANEL DE SEÑALES", Ambar41, 13)
            val generadas = e.senales.count {
                it.origen == Origen70.IA_INTERNA || it.origen == Origen70.MANUAL }
            val enviadas = e.senales.count {
                it.estado == EstadoSenal70.PUBLICADA }
            val recibidas = e.senales.count { it.origen == Origen70.EXTERNA }
            val pendientes = e.senales.count {
                it.estado == EstadoSenal70.PENDIENTE }
            val copiadas = e.senales.count {
                it.estado == EstadoSenal70.COPIADA }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Dato52("GENERADAS", "$generadas", Modifier.weight(1f))
                Dato52("ENVIADAS", "$enviadas", Modifier.weight(1f))
                Dato52("RECIBIDAS", "$recibidas", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Dato52("PENDIENTES", "$pendientes", Modifier.weight(1f))
                Dato52("COPIADAS", "$copiadas", Modifier.weight(1f))
                Dato52("PROVEEDORES", "${e.proveedores.count { it.activo }}",
                    Modifier.weight(1f))
            }
            Placa43(Modifier.fillMaxWidth()) { Column {
                Text("ESTADO DEL SISTEMA", color = Crema42,
                    fontWeight = FontWeight.ExtraBold)
                Text("MOTOR IA CENTRAL: " + if (state.quotes.isEmpty())
                    "SIN COTIZACIONES CARGADAS" else
                    "CON ${state.quotes.size} COTIZACIONES REALES",
                    color = Suave43, fontSize = 12.sp)
                Text("RECEPCIÓN: " + if (e.config.recepcionPausada)
                    "PAUSADA (EMERGENCIA)" else "ACTIVA",
                    color = Suave43, fontSize = 12.sp)
                Text("DISTRIBUCIÓN: " + if (e.destinos.none { it.activo })
                    "SIN DESTINOS CONECTADOS (N/D)" else
                    "${e.destinos.count { it.activo }} DESTINO(S) ACTIVO(S)",
                    color = Suave43, fontSize = 12.sp)
                Text("OPERACIONES PAPER DE SEÑALES ABIERTAS: " +
                    "${trading.posiciones.size} · MODO: " +
                    e.config.modo.titulo.uppercase(),
                    color = Suave43, fontSize = 12.sp)
                val stats = Motor70.estadisticas(e.senales)
                Text("RENDIMIENTO PAPER: " + (stats.neto?.let {
                    dinero52(it) + " EN ${stats.conResultado} CERRADAS" }
                    ?: "N/D SIN RESULTADOS CERRADOS"),
                    color = Ambar41, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
            } }
            Botones52(listOf(
                "GENERAR SEÑAL CON IA" to { generarIa() },
                "IR A SEÑALES RECIBIDAS" to { sub = 3 }
            ))
        }
        1 -> { // Enviar señales
            Etiqueta43("ENVIAR SEÑALES · IA CENTRAL", Ambar41, 13)
            Placa43(Modifier.fillMaxWidth()) { Column {
                Text("La IA central analiza los mercados con cotización y " +
                    "serie reales (tendencia, momentum, volatilidad), " +
                    "propone entrada, Stop Loss, Take Profit y R/B, y " +
                    "explica evidencias y limitaciones. Sin serie " +
                    "suficiente no genera nada.",
                    color = Suave43, fontSize = 12.sp)
                Boton43("GENERAR SEÑAL CON IA") { generarIa() }
            } }
            Etiqueta43("CREACIÓN MANUAL", Ambar41, 13)
            Placa43(Modifier.fillMaxWidth()) { Column {
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("BTC", "ETH", "XRP", "XLM", "HBAR", "SOL")
                        .forEach { s -> Chip43(s, elegido = simbolo == s,
                            modifier = Modifier.weight(1f)) { simbolo = s } }
                }
                Campo52(simbolo, { simbolo = it.uppercase() },
                    "ACTIVO (CUALQUIER MERCADO)")
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Lado52.entries.forEach { l ->
                        Chip43(l.name, elegido = lado == l,
                            color = if (l == Lado52.LONG) Verde43 else Rojo43,
                            modifier = Modifier.weight(1f)) { lado = l } }
                    Mercado52.entries.forEach { m ->
                        Chip43(m.name, elegido = mercado == m,
                            modifier = Modifier.weight(1f)) { mercado = m } }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Exchange52.entries.forEach { ex ->
                        Chip43(ex.titulo.uppercase(), elegido = exchange == ex,
                            modifier = Modifier.weight(1f)) { exchange = ex } }
                }
                Campo52(entrada, { entrada = it }, "ENTRADA")
                Campo52(entradaHasta, { entradaHasta = it },
                    "ENTRADA HASTA (RANGO, OPCIONAL)")
                Campo52(stop, { stop = it }, "STOP LOSS")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) { Campo52(tp1, { tp1 = it },
                        "TAKE PROFIT 1") }
                    Box(Modifier.weight(1f)) { Campo52(tp2, { tp2 = it },
                        "TAKE PROFIT 2") }
                    Box(Modifier.weight(1f)) { Campo52(tp3, { tp3 = it },
                        "TAKE PROFIT 3") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Motor70.temporalidades.take(4).forEach { t ->
                        Chip43(t.uppercase(), elegido = temporalidad == t,
                            modifier = Modifier.weight(1f)) { temporalidad = t } }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Motor70.temporalidades.drop(4).forEach { t ->
                        Chip43(t.uppercase(), elegido = temporalidad == t,
                            modifier = Modifier.weight(1f)) { temporalidad = t } }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) { Campo52(apal, { apal = it },
                        "APALANCAMIENTO SUGERIDO") }
                    Box(Modifier.weight(1f)) { Campo52(riesgoTxt,
                        { riesgoTxt = it.uppercase() }, "NIVEL DE RIESGO") }
                }
                Campo52(descripcion, { descripcion = it },
                    "DESCRIPCIÓN Y JUSTIFICACIÓN")
                Botones52(listOf(
                    "USAR PRECIO REAL COMO ENTRADA" to {
                        precioDe(simbolo)?.let { entrada = it.toString() }
                            ?: run { mensaje =
                                "SIN DATO: sin precio real de $simbolo" } },
                    "CREAR SEÑAL MANUAL" to {
                        val s = Senal70(
                            id = "man70-${System.currentTimeMillis()}",
                            origen = Origen70.MANUAL, mercado = mercado,
                            exchange = exchange, simbolo = simbolo,
                            par = "$simbolo/USDT", lado = lado,
                            entrada = entrada.toDoubleOrNull() ?: 0.0,
                            entradaHasta = entradaHasta.toDoubleOrNull(),
                            stopLoss = stop.toDoubleOrNull() ?: 0.0,
                            takeProfit1 = tp1.toDoubleOrNull() ?: 0.0,
                            takeProfit2 = tp2.toDoubleOrNull(),
                            takeProfit3 = tp3.toDoubleOrNull(),
                            temporalidad = temporalidad,
                            apalancamientoSugerido =
                                apal.toIntOrNull() ?: 1,
                            riesgo = riesgoTxt, descripcion = descripcion,
                            justificacion = descripcion)
                        val errores = Motor70.validar(s)
                        if (errores.isNotEmpty())
                            mensaje = "No se crea: " +
                                errores.joinToString("; ")
                        else {
                            actualizar { Motor70.recibir(e, s); analizar(s) }
                            mensaje = "Señal manual ${s.simbolo} creada"
                            if (e.config.distribucionAutomatica) publicar(s)
                        } }
                ))
            } }
            Etiqueta43("DISTRIBUCIÓN Y DESTINOS", Ambar41, 13)
            if (e.destinos.isEmpty()) SinDato43(
                "SIN DESTINOS · TELEGRAM/WEBHOOK/API SIN CONECTAR")
            e.destinos.forEach { d ->
                Placa43(Modifier.fillMaxWidth()) { Column {
                    Text("${d.nombre.uppercase()} · ${d.tipo.name}",
                        color = Crema42, fontWeight = FontWeight.ExtraBold)
                    Text((if (d.destino.isBlank()) "SIN DESTINO"
                        else d.destino) + " · SECRETO " +
                        if (BovedaProveedores.leer(ctx, "senal70-${d.id}")
                            != null) "CIFRADO GUARDADO" else "SIN GUARDAR",
                        color = Suave43, fontSize = 11.sp)
                    Text("ÚLTIMA ENTREGA: " +
                        d.ultimoResultado.ifBlank { "N/D" },
                        color = Ambar41, fontSize = 11.sp)
                    Botones52(listOf(
                        (if (d.activo) "DESACTIVAR" else "ACTIVAR") to {
                            actualizar { d.activo = !d.activo } },
                        "PUBLICAR ÚLTIMA SEÑAL" to {
                            e.senales.firstOrNull {
                                it.estado != EstadoSenal70.RECHAZADA }
                                ?.let { publicar(it) }
                                ?: run { mensaje = "Sin señales que publicar" } },
                        "ELIMINAR DESTINO" to {
                            confirmacion = "Eliminar destino ${d.nombre} " +
                                "y su secreto cifrado." to { actualizar {
                                BovedaProveedores.borrar(ctx, "senal70-${d.id}")
                                e.destinos.remove(d)
                                e.registrar("DESTINO ELIMINADO", d.nombre) } } },
                        "CONSULTAR ENTREGA" to {
                            mensaje = "${d.nombre}: " +
                                d.ultimoResultado.ifBlank { "N/D sin envíos" } }
                    ))
                } }
            }
            Placa43(Modifier.fillMaxWidth()) { Column {
                Text("CREAR DESTINO", color = Crema42,
                    fontWeight = FontWeight.ExtraBold)
                Campo52(destNombre, { destNombre = it }, "NOMBRE")
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    TipoDestino70.entries.forEach { t ->
                        Chip43(t.name.replace("_", " "),
                            elegido = destTipo == t,
                            modifier = Modifier.weight(1f)) { destTipo = t } }
                }
                Campo52(destDestino, { destDestino = it },
                    when (destTipo) {
                        TipoDestino70.TELEGRAM -> "CHAT ID DE TELEGRAM"
                        TipoDestino70.WEBHOOK -> "URL WEBHOOK HTTPS"
                        TipoDestino70.API_PROPIA ->
                            "API PROPIA (USA TU BACKEND)" })
                Campo52(destSecreto, { destSecreto = it },
                    "SECRETO CIFRADO (TOKEN BOT / CLAVE WEBHOOK)",
                    secreto = true)
                Boton43("CREAR Y CONECTAR DESTINO") {
                    if (destNombre.isBlank()) {
                        mensaje = "Pon un nombre al destino"
                    } else {
                        val id = "dst70-${System.currentTimeMillis()}"
                        actualizar {
                            e.destinos.add(Destino70(id, destNombre,
                                destTipo, destDestino.trim()))
                            if (destSecreto.isNotBlank())
                                BovedaProveedores.guardar(ctx,
                                    "senal70-$id", destSecreto)
                            e.registrar("DESTINO CREADO",
                                "$destNombre (${destTipo.name})")
                        }
                        destSecreto = ""
                        mensaje = "Destino creado; se verifica al publicar, " +
                            "sin fingir conexión"
                    } }
            } }
        }
        2 -> { // Copiar señales
            Etiqueta43("COPIAR SEÑALES", Ambar41, 13)
            Placa43(Modifier.fillMaxWidth()) { Column {
                Text("Orígenes internos (IA/manual) y externos " +
                    "(proveedores, Telegram autorizado, webhooks, APIs " +
                    "documentadas, importación manual) pasan por " +
                    "normalización, validación, análisis IA y " +
                    "administrador de riesgo antes de copiarse en Paper. " +
                    "Nunca se ejecuta un mensaje externo sin validar.",
                    color = Suave43, fontSize = 12.sp)
                Text("MODO ACTUAL: ${e.config.modo.titulo.uppercase()} · " +
                    "CONFIRMACIÓN MANUAL: " +
                    if (e.config.confirmacionManual) "SÍ" else "NO",
                    color = Ambar41, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
            } }
            Etiqueta43("IMPORTAR SEÑAL EXTERNA", Ambar41, 13)
            Placa43(Modifier.fillMaxWidth()) { Column {
                Text("PROVEEDOR DE ORIGEN", color = Crema42,
                    fontWeight = FontWeight.Bold, fontSize = 12.sp)
                e.proveedores.chunked(2).forEach { fila ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        fila.forEach { p ->
                            Chip43(p.nombre.uppercase(),
                                elegido = proveedorSel == p.id,
                                modifier = Modifier.weight(1f)) {
                                proveedorSel = p.id } }
                        if (fila.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Campo52(importTexto, { importTexto = it },
                    "PEGAR SEÑAL (TEXTO O JSON)")
                Boton43("NORMALIZAR, VALIDAR Y RECIBIR") {
                    if (e.config.recepcionPausada) {
                        mensaje = "Emergencia: recepción pausada"
                    } else {
                        val prov = e.proveedor(proveedorSel)
                            ?: e.proveedores.first()
                        val (s, errores) = Motor70.normalizarExterna(
                            importTexto, prov)
                        if (s == null) mensaje = errores.joinToString("; ")
                        else {
                            actualizar { Motor70.recibir(e, s)
                                if (s.estado == EstadoSenal70.PENDIENTE)
                                    analizar(s) }
                            mensaje = when (s.estado) {
                                EstadoSenal70.RECHAZADA ->
                                    "Rechazada: ${s.evaluacionIa}"
                                EstadoSenal70.DUPLICADA -> "Duplicada detectada"
                                else -> "Recibida y validada: ${s.simbolo} " +
                                    s.lado.name }
                            if (s.estado == EstadoSenal70.PENDIENTE &&
                                (e.config.copiaAutomatica ||
                                 e.config.modo in listOf(
                                    ModoSenales70.COPIAR_AUTO,
                                    ModoSenales70.MIXTO)))
                                copiar(s, automatica = true)
                        }
                    } }
                Proximamente43("RECEPCIÓN TELEGRAM/WEBHOOK ENTRANTE")
                Text("La recepción automática entrante exige tu backend " +
                    "desplegado como receptor verificado; sin él queda " +
                    "PRÓXIMAMENTE en rojo y solo entra importación " +
                    "manual validada.", color = Suave43, fontSize = 11.sp)
            } }
            Etiqueta43("PENDIENTES DE COPIAR", Ambar41, 13)
            val pendientes = e.senales.filter {
                it.estado == EstadoSenal70.PENDIENTE ||
                it.estado == EstadoSenal70.APROBADA }
            if (pendientes.isEmpty()) SinDato43("SIN SEÑALES PENDIENTES")
            pendientes.take(10).forEach { s ->
                TarjetaSenal70(s, precioDe(s.simbolo),
                    alCopiar = {
                        if (e.config.confirmacionManual)
                            confirmacion = "Copiar en Paper ${s.simbolo} " +
                                "${s.lado.name}. Sin dinero real." to {
                                copiar(s) }
                        else copiar(s) },
                    alAnalizar = { actualizar { analizar(s) }
                        mensaje = s.evaluacionIa },
                    alAprobar = { actualizar {
                        s.estado = EstadoSenal70.APROBADA
                        e.registrar("APROBADA", s.simbolo, s.id) } },
                    alRechazar = { actualizar {
                        s.estado = EstadoSenal70.RECHAZADA
                        e.registrar("RECHAZADA POR TI", s.simbolo, s.id) } },
                    alPublicar = { publicar(s) },
                    alCancelar = { actualizar {
                        s.estado = EstadoSenal70.CANCELADA
                        e.registrar("CANCELADA", s.simbolo, s.id) } })
            }
        }
        3 -> { // Señales recibidas
            Etiqueta43("SEÑALES RECIBIDAS", Ambar41, 13)
            Filtro70.entries.chunked(3).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    fila.forEach { f ->
                        Chip43(f.name, elegido = filtro == f,
                            modifier = Modifier.weight(1f)) { filtro = f } }
                }
            }
            val lista = e.senales.filter { s -> when (filtro) {
                Filtro70.TODAS -> true
                Filtro70.INTERNAS -> s.origen != Origen70.EXTERNA
                Filtro70.EXTERNAS -> s.origen == Origen70.EXTERNA
                Filtro70.PENDIENTES -> s.estado == EstadoSenal70.PENDIENTE
                Filtro70.APROBADAS -> s.estado == EstadoSenal70.APROBADA
                Filtro70.RECHAZADAS -> s.estado == EstadoSenal70.RECHAZADA
                Filtro70.COPIADAS -> s.estado == EstadoSenal70.COPIADA
                Filtro70.VENCIDAS -> s.estado == EstadoSenal70.VENCIDA
                Filtro70.DUPLICADAS -> s.estado == EstadoSenal70.DUPLICADA
            } }
            if (lista.isEmpty()) SinDato43("SIN SEÑALES EN ESTE FILTRO")
            lista.take(30).forEach { s ->
                TarjetaSenal70(s, precioDe(s.simbolo),
                    alCopiar = {
                        confirmacion = "Copiar en Paper ${s.simbolo} " +
                            "${s.lado.name}. Sin dinero real." to { copiar(s) } },
                    alAnalizar = { actualizar { analizar(s) }
                        mensaje = s.evaluacionIa },
                    alAprobar = { actualizar {
                        s.estado = EstadoSenal70.APROBADA
                        e.registrar("APROBADA", s.simbolo, s.id) } },
                    alRechazar = { actualizar {
                        s.estado = EstadoSenal70.RECHAZADA
                        e.registrar("RECHAZADA POR TI", s.simbolo, s.id) } },
                    alPublicar = { publicar(s) },
                    alCancelar = { actualizar {
                        s.estado = EstadoSenal70.CANCELADA
                        e.registrar("CANCELADA", s.simbolo, s.id) }
                        if (s.destinosEnviados.isNotEmpty())
                            mensaje = "Cancelada localmente; avisa en tus " +
                                "canales (sin fingir envío)" },
                    extra = {
                        val pos = trading.posiciones.firstOrNull {
                            it.id == s.posicionId }
                        if (s.estado == EstadoSenal70.COPIADA &&
                            pos != null && precioDe(s.simbolo) != null)
                            Chip43("CERRAR PAPER Y REGISTRAR RESULTADO",
                                modifier = Modifier.fillMaxWidth()) {
                                confirmacion = "Cerrar Paper ${s.simbolo} " +
                                    "al precio real y registrar resultado." to {
                                    var r: Double? = null
                                    actualizar { r = Motor52.cerrarPosicion(
                                        trading, pos.id,
                                        precioDe(s.simbolo)!!)
                                        s.resultadoPaper = r
                                        e.registrar("RESULTADO PAPER",
                                            "${s.simbolo} ${r ?: 0.0}", s.id) }
                                    mensaje = "Resultado Paper registrado: " +
                                        (r?.let { dinero52(it) } ?: "N/D") } }
                        val prov = e.proveedor(s.proveedorId)
                        if (prov != null && prov.id != "interna" && prov.activo)
                            Chip43("DESACTIVAR PROVEEDOR",
                                modifier = Modifier.fillMaxWidth()) {
                                actualizar { prov.activo = false
                                    e.registrar("PROVEEDOR DESACTIVADO",
                                        prov.nombre) } }
                    })
            }
        }
        4 -> { // Proveedores
            Etiqueta43("PROVEEDORES DE SEÑALES", Ambar41, 13)
            Text("Ningún proveedor se asume confiable por su nombre o " +
                "rentabilidad declarada: solo cuentan resultados " +
                "verificables en tu historial.",
                color = Suave43, fontSize = 12.sp)
            e.proveedores.forEach { p ->
                val suyas = e.senales.filter { it.proveedorId == p.id }
                val stats = Motor70.estadisticas(suyas)
                Placa43(Modifier.fillMaxWidth(),
                    alTocar = { proveedorSel = p.id }) { Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(p.nombre.uppercase(), color = Crema42,
                                fontWeight = FontWeight.ExtraBold)
                            Text("${p.tipoConexion} · MERCADOS " +
                                "${p.mercadosAdmitidos} · LÍMITE " +
                                "${dinero52(p.limiteCapital)} · " +
                                "${p.limiteApalancamiento}x · RIESGO " +
                                "${p.limiteRiesgoPct} %",
                                color = Suave43, fontSize = 11.sp)
                            Text("SEÑALES ${suyas.size} · ACEPTADAS " +
                                "${suyas.count {
                                    it.estado == EstadoSenal70.COPIADA ||
                                    it.estado == EstadoSenal70.APROBADA }} · " +
                                "RECHAZADAS ${suyas.count {
                                    it.estado == EstadoSenal70.RECHAZADA }} · " +
                                "RENDIMIENTO VERIFICADO " +
                                (stats.neto?.let { dinero52(it) } ?: "N/D"),
                                color = Ambar41, fontSize = 11.sp)
                        }
                        Chip43(if (p.activo) "ACTIVO" else "INACTIVO",
                            elegido = p.activo)
                    }
                    if (proveedorSel == p.id) {
                        Botones52(listOf(
                            (if (p.activo) "DESACTIVAR" else "ACTIVAR") to {
                                actualizar { p.activo = !p.activo
                                    e.registrar("PROVEEDOR",
                                        "${p.nombre} activo=${p.activo}") } },
                            (if (p.copiaAutomaticaAutorizada)
                                "REVOCAR COPIA AUTO"
                             else "AUTORIZAR COPIA AUTO") to {
                                actualizar {
                                    p.copiaAutomaticaAutorizada =
                                        !p.copiaAutomaticaAutorizada
                                    e.registrar("PERMISO PROVEEDOR",
                                        "${p.nombre} copiaAuto=" +
                                        p.copiaAutomaticaAutorizada) } },
                            "ELIMINAR PROVEEDOR" to {
                                if (p.id == "interna")
                                    mensaje = "El proveedor interno no se elimina"
                                else confirmacion =
                                    "Eliminar proveedor ${p.nombre}." to {
                                    actualizar { e.proveedores.remove(p)
                                        e.registrar("PROVEEDOR ELIMINADO",
                                            p.nombre) } } },
                            "HISTORIAL DEL PROVEEDOR" to { sub = 6 }
                        ))
                        TextoSlider52("LÍMITE CAPITAL USD",
                            p.limiteCapital, 10f..10000f, "") { v ->
                            actualizar { p.limiteCapital = v.toDouble() } }
                        TextoSlider52("LÍMITE APALANCAMIENTO",
                            p.limiteApalancamiento.toDouble(), 1f..20f, "x") {
                            v -> actualizar {
                                p.limiteApalancamiento = v.toInt() } }
                        TextoSlider52("LÍMITE RIESGO %", p.limiteRiesgoPct,
                            0.1f..5f, "%") { v -> actualizar {
                                p.limiteRiesgoPct = v.toDouble() } }
                        TextoSlider52("MÁX. SIMULTÁNEAS",
                            p.maxSimultaneas.toDouble(), 1f..10f, "") { v ->
                            actualizar { p.maxSimultaneas = v.toInt() } }
                    }
                } }
            }
            Placa43(Modifier.fillMaxWidth()) { Column {
                Text("AGREGAR PROVEEDOR", color = Crema42,
                    fontWeight = FontWeight.ExtraBold)
                Campo52(provNombre, { provNombre = it }, "NOMBRE")
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("TELEGRAM", "WEBHOOK", "API", "MANUAL")
                        .forEach { t -> Chip43(t, elegido = provTipo == t,
                            modifier = Modifier.weight(1f)) { provTipo = t } }
                }
                Boton43("AGREGAR PROVEEDOR") {
                    if (provNombre.isBlank())
                        mensaje = "Pon un nombre al proveedor"
                    else actualizar {
                        val id = "prov70-${System.currentTimeMillis()}"
                        e.proveedores.add(Proveedor70(id, provNombre, provTipo))
                        proveedorSel = id
                        e.registrar("PROVEEDOR AGREGADO",
                            "$provNombre ($provTipo); copia auto sin autorizar")
                        mensaje = "Proveedor agregado sin copia automática"
                    } }
            } }
        }
        5 -> { // Rendimiento
            Etiqueta43("RENDIMIENTO DE SEÑALES", Ambar41, 13)
            val stats = Motor70.estadisticas(e.senales)
            Placa43(Modifier.fillMaxWidth()) { Column {
                Text("PAPER (SIMULADO CON PRECIOS REALES)", color = Crema42,
                    fontWeight = FontWeight.ExtraBold)
                Text("OPERACIONES COPIADAS ${stats.operaciones} · " +
                    "CERRADAS CON RESULTADO ${stats.conResultado}",
                    color = Suave43, fontSize = 12.sp)
                Text("NETO " + (stats.neto?.let { dinero52(it) } ?: "N/D") +
                    " · ACIERTO " + (stats.tasaAcierto?.let {
                        "%.1f %%".format(it) } ?: "N/D"),
                    color = Suave43, fontSize = 12.sp)
                Text("GANANCIA MEDIA " + (stats.gananciaMedia?.let {
                        dinero52(it) } ?: "N/D") + " · PÉRDIDA MEDIA " +
                    (stats.perdidaMedia?.let { dinero52(it) } ?: "N/D"),
                    color = Suave43, fontSize = 12.sp)
                Text("DRAWDOWN " + (stats.drawdown?.let { dinero52(it) }
                        ?: "N/D") + " · COMISIONES " +
                    dinero52(stats.comisiones) + " · DESLIZAMIENTO MEDIO " +
                    (stats.deslizamientoMedio?.let { "%.3f %%".format(it) }
                        ?: "N/D"), color = Suave43, fontSize = 12.sp)
            } }
            Placa43(Modifier.fillMaxWidth()) { Column {
                Text("REAL", color = Crema42, fontWeight = FontWeight.ExtraBold)
                Proximamente43("DINERO REAL BLOQUEADO · N/D")
                Text("ESTIMADO: el backtesting de Estrategias es " +
                    "estimación histórica separada; nunca se presenta " +
                    "como beneficio real.", color = Suave43, fontSize = 12.sp)
            } }
            Etiqueta43("POR PROVEEDOR", Ambar41, 13)
            e.proveedores.forEach { p ->
                val st = Motor70.estadisticas(
                    e.senales.filter { it.proveedorId == p.id })
                Fila43(Icons.Filled.Person, p.nombre,
                    "COPIADAS ${st.operaciones} · CERRADAS ${st.conResultado}",
                    st.neto?.let { dinero52(it) } ?: "N/D")
            }
            Etiqueta43("POR MERCADO Y TEMPORALIDAD", Ambar41, 13)
            Mercado52.entries.forEach { m ->
                val st = Motor70.estadisticas(
                    e.senales.filter { it.mercado == m })
                Fila43(Icons.Filled.ShowChart, m.name,
                    "COPIADAS ${st.operaciones}",
                    st.neto?.let { dinero52(it) } ?: "N/D")
            }
            Motor70.temporalidades.forEach { t ->
                val suyas = e.senales.filter { it.temporalidad == t }
                if (suyas.isNotEmpty()) {
                    val st = Motor70.estadisticas(suyas)
                    Fila43(Icons.Filled.Schedule, t.uppercase(),
                        "SEÑALES ${suyas.size} · COPIADAS ${st.operaciones}",
                        st.neto?.let { dinero52(it) } ?: "N/D")
                }
            }
        }
        6 -> { // Historial
            Etiqueta43("HISTORIAL DE SEÑALES", Ambar41, 13)
            Text("Trazabilidad completa: creada, publicada, recibida, " +
                "modificada, aprobada, rechazada, copiada, cancelada, " +
                "vencida, errores de distribución y órdenes asociadas.",
                color = Suave43, fontSize = 12.sp)
            if (e.historial.isEmpty()) SinDato43("SIN HISTORIAL TODAVÍA")
            e.historial.take(60).forEach { h ->
                Fila43(Icons.Filled.History, h.tipo,
                    h.detalle + if (h.senalId.isNotBlank())
                        " · ${h.senalId}" else "",
                    hora43(h.hora))
            }
        }
        else -> { // Configuración
            Etiqueta43("CONFIGURACIÓN DE SEÑALES", Ambar41, 13)
            Etiqueta43("MODO DE FUNCIONAMIENTO", Ambar41, 12)
            ModoSenales70.entries.chunked(2).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    fila.forEach { m ->
                        Chip43(m.titulo.uppercase(),
                            elegido = e.config.modo == m,
                            modifier = Modifier.weight(1f)) {
                            actualizar { e.config.modo = m
                                e.config.copiaAutomatica =
                                    m == ModoSenales70.COPIAR_AUTO ||
                                    m == ModoSenales70.MIXTO
                                e.config.confirmacionManual =
                                    m == ModoSenales70.COPIAR_MANUAL
                                e.registrar("MODO", m.titulo) } } }
                }
            }
            Placa43(Modifier.fillMaxWidth()) { Column {
                Interruptor70("ORIGEN INTERNO", e.config.origenInterno) {
                    v -> actualizar { e.config.origenInterno = v } }
                Interruptor70("ORIGEN EXTERNO", e.config.origenExterno) {
                    v -> actualizar { e.config.origenExterno = v } }
                Interruptor70("GENERACIÓN IA AUTOMÁTICA",
                    e.config.generacionIaAutomatica) { v -> actualizar {
                        e.config.generacionIaAutomatica = v } }
                Interruptor70("DISTRIBUCIÓN AUTOMÁTICA",
                    e.config.distribucionAutomatica) { v -> actualizar {
                        e.config.distribucionAutomatica = v } }
                Interruptor70("RECEPCIÓN AUTOMÁTICA",
                    e.config.recepcionAutomatica) { v -> actualizar {
                        e.config.recepcionAutomatica = v } }
                Interruptor70("COPIA AUTOMÁTICA",
                    e.config.copiaAutomatica) { v -> actualizar {
                        e.config.copiaAutomatica = v } }
                Interruptor70("CONFIRMACIÓN MANUAL",
                    e.config.confirmacionManual) { v -> actualizar {
                        e.config.confirmacionManual = v } }
                Interruptor70("NOTIFICACIONES",
                    e.config.notificaciones) { v -> actualizar {
                        e.config.notificaciones = v } }
                Text("La confirmación puede exigirse además por " +
                    "proveedor: sin su copia automática autorizada, " +
                    "nunca copia solo.", color = Suave43, fontSize = 11.sp)
            } }
            Etiqueta43("EXCHANGE Y MERCADOS DE DESTINO", Ambar41, 12)
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Exchange52.entries.forEach { ex ->
                    Chip43(ex.titulo.uppercase(),
                        elegido = e.config.exchangeDestino == ex,
                        modifier = Modifier.weight(1f)) { actualizar {
                            e.config.exchangeDestino = ex } } }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Mercado52.entries.forEach { m ->
                    val admitido = m.name in
                        e.config.mercadosAdmitidos.split(",")
                    Chip43(m.name, elegido = admitido,
                        modifier = Modifier.weight(1f)) { actualizar {
                            val set = e.config.mercadosAdmitidos
                                .split(",").filter { it.isNotBlank() }
                                .toMutableSet()
                            if (admitido) set.remove(m.name) else set.add(m.name)
                            e.config.mercadosAdmitidos = set.joinToString(",")
                        } } }
            }
            Placa43(Modifier.fillMaxWidth()) { Column {
                Campo52(cfgCapital, { cfgCapital = it },
                    "CAPITAL ASIGNADO USD")
                Campo52(cfgTamano, { cfgTamano = it },
                    "TAMAÑO DE POSICIÓN USD")
                Campo52(cfgApal, { cfgApal = it },
                    "APALANCAMIENTO MÁXIMO")
                Campo52(cfgRiesgo, { cfgRiesgo = it },
                    "RIESGO POR OPERACIÓN %")
                Campo52(cfgPerdida, { cfgPerdida = it },
                    "PÉRDIDA MÁXIMA DIARIA %")
                Campo52(cfgMaxSim, { cfgMaxSim = it },
                    "MÁX. OPERACIONES SIMULTÁNEAS")
                Boton43("GUARDAR CONFIGURACIÓN") {
                    actualizar {
                        e.config.capitalAsignado =
                            cfgCapital.toDoubleOrNull()?.coerceAtLeast(0.0)
                                ?: e.config.capitalAsignado
                        e.config.tamanoPosicionUsd =
                            cfgTamano.toDoubleOrNull()?.coerceAtLeast(0.0)
                                ?: e.config.tamanoPosicionUsd
                        e.config.apalancamientoMaximo =
                            (cfgApal.toIntOrNull() ?: 3).coerceIn(1, 100)
                        e.config.riesgoOperacionPct =
                            cfgRiesgo.toDoubleOrNull()?.coerceIn(0.0, 100.0)
                                ?: e.config.riesgoOperacionPct
                        e.config.perdidaMaximaDiariaPct =
                            cfgPerdida.toDoubleOrNull()?.coerceIn(0.0, 100.0)
                                ?: e.config.perdidaMaximaDiariaPct
                        e.config.maxSimultaneas =
                            (cfgMaxSim.toIntOrNull() ?: 3).coerceIn(1, 50)
                        trading.riesgo.maxSimultaneas =
                            e.config.maxSimultaneas
                        e.registrar("CONFIGURACIÓN", "Límites guardados")
                    }
                    mensaje = "Configuración guardada y aplicada al riesgo"
                }
                Text("Los límites del administrador de riesgo existente " +
                    "siguen mandando sobre cualquier señal o proveedor.",
                    color = Suave43, fontSize = 11.sp)
            } }
            Placa43(Modifier.fillMaxWidth(), acento = Rojo43) { Column {
                Text("CERRAR POSICIONES (ACCIÓN SEPARADA)", color = Rojo43,
                    fontWeight = FontWeight.ExtraBold)
                Text("Detener señales no cierra posiciones. Esto sí, " +
                    "solo Paper y con tu confirmación.",
                    color = Suave43, fontSize = 12.sp)
                Chip43("CERRAR POSICIONES PAPER", color = Rojo43,
                    modifier = Modifier.fillMaxWidth()) {
                    confirmacion = "Cerrar todas las posiciones Paper " +
                        "abiertas (${trading.posiciones.size}) al precio " +
                        "real cargado." to {
                        var cerradas = 0
                        actualizar {
                            trading.posiciones.toList().forEach { p ->
                                precioDe(p.simbolo)?.let { precio ->
                                    Motor52.cerrarPosicion(trading, p.id,
                                        precio); cerradas++ } }
                            e.registrar("CIERRE POSICIONES",
                                "$cerradas Paper cerradas por ti") }
                        mensaje = "$cerradas posiciones Paper cerradas" } }
            } }
        }
        }
        }
    }

    confirmacion?.let { (texto, accion) ->
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { confirmacion = null }) {
            Placa43(Modifier.fillMaxWidth()) { Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Etiqueta43("CONFIRMAR", Ambar41, 15)
                Text(texto, color = Crema42, fontSize = 15.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Chip43("CANCELAR", modifier = Modifier.weight(1f)) {
                        confirmacion = null }
                    Chip43("CONFIRMAR", modifier = Modifier.weight(1f)) {
                        confirmacion = null; accion() }
                }
            } }
        }
    }
}

@Composable
fun Interruptor70(etiqueta: String, activo: Boolean,
                  alCambiar: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(etiqueta, color = Crema42, fontWeight = FontWeight.Bold,
            fontSize = 13.sp, modifier = Modifier.weight(1f))
        Interruptor43(activo, alCambiar)
    }
}

@Composable
fun TarjetaSenal70(s: Senal70, precio: Double?,
                   alCopiar: () -> Unit, alAnalizar: () -> Unit,
                   alAprobar: () -> Unit, alRechazar: () -> Unit,
                   alPublicar: () -> Unit, alCancelar: () -> Unit,
                   extra: @Composable () -> Unit = {}) {
    Placa43(Modifier.fillMaxWidth()) { Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${s.par} ${s.lado.name}", color = Crema42,
                    fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Text("${s.proveedorNombre.uppercase()} · ${s.origen.name} · " +
                    "${s.mercado.name} · ${s.exchange.titulo.uppercase()} · " +
                    s.temporalidad.uppercase(),
                    color = Suave43, fontSize = 11.sp)
            }
            Chip43(s.estado.name,
                color = when (s.estado) {
                    EstadoSenal70.COPIADA, EstadoSenal70.PUBLICADA,
                    EstadoSenal70.APROBADA -> Verde43
                    EstadoSenal70.RECHAZADA, EstadoSenal70.VENCIDA,
                    EstadoSenal70.DUPLICADA -> Rojo43
                    else -> Ambar41 },
                elegido = s.estado == EstadoSenal70.COPIADA)
        }
        Text("ENTRADA ${dinero52(s.entrada)}" +
            (s.entradaHasta?.let { " - ${dinero52(it)}" } ?: "") +
            " · STOP ${dinero52(s.stopLoss)} · TP1 " +
            "${dinero52(s.takeProfit1)}" +
            (s.takeProfit2?.let { " · TP2 ${dinero52(it)}" } ?: "") +
            (s.takeProfit3?.let { " · TP3 ${dinero52(it)}" } ?: ""),
            color = Suave43, fontSize = 12.sp,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Text("PRECIO REAL " + (precio?.let { dinero52(it) } ?: "N/D") +
            " · R/B ${"%.2f".format(s.relacionRB())} · " +
            "${s.apalancamientoSugerido}x · RIESGO ${s.riesgo} · " +
            "RECIBIDA ${hora43(s.creadaEn)}",
            color = Suave43, fontSize = 11.sp)
        if (s.descripcion.isNotBlank())
            Text(s.descripcion.uppercase(), color = Suave43, fontSize = 11.sp)
        if (s.evaluacionIa.isNotBlank())
            Text("IA ${s.recomendacionIa}: ${s.evaluacionIa}".uppercase(),
                color = Ambar41, fontSize = 11.sp)
        if (s.ordenId.isNotBlank())
            Text("ORDEN PAPER ASOCIADA: ${s.ordenId}".uppercase(),
                color = Verde43, fontSize = 11.sp)
        s.resultadoPaper?.let {
            Text("RESULTADO PAPER: ${dinero52(it)}", color = Verde43,
                fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        Botones52(listOf(
            "COPIAR EN PAPER" to alCopiar,
            "ANALIZAR CON IA" to alAnalizar,
            "APROBAR" to alAprobar,
            "RECHAZAR" to alRechazar,
            "PUBLICAR / ENVIAR" to alPublicar,
            "CANCELAR SEÑAL" to alCancelar
        ))
        extra()
    } }
}

/** Apartados de AUTO TRADING al mismo nivel (fase 70):
 *  Enviar y copiar señales es independiente, no un cajón
 *  dentro de Ejecución automática ni de Riesgo. */
@Composable
fun MenuApartadosAutoTrading70(seleccionado: Int, alElegir: (Int) -> Unit) {
    Etiqueta43("APARTADOS DE AUTO TRADING", Ambar41, 13)
    Motor70.apartadosAutoTrading.chunked(3).forEach { fila ->
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            fila.forEach { nombre ->
                val idx = Motor70.apartadosAutoTrading.indexOf(nombre)
                Chip43(nombre, elegido = seleccionado == idx,
                    modifier = Modifier.weight(1f), tamanoSp = 11) {
                    alElegir(idx) }
            }
        }
    }
}
