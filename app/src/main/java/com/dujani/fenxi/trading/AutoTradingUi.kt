// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.trading

import com.dujani.fenxi.*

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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Fase 52: panel AUTO TRADING con el mismo diseño industrial
 *  de placas, relieve y colores. Paper real con precios de la
 *  app; dinero real bloqueado y declarado, nunca fingido. */
@Composable
fun PantallaAutoTrading52(state: UiState, nav: Nav43) {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    val e = remember { AlmacenTrading.cargar(ctx) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var confirmacion by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var monto by remember { mutableStateOf("100") }
    var tipoOrden by remember { mutableStateOf(TipoOrden52.MARKET) }
    var precioOrden by remember { mutableStateOf("") }
    var stopTexto by remember { mutableStateOf("") }
    var takeTexto by remember { mutableStateOf("") }
    var apiKey by remember { mutableStateOf("") }
    var apiSecret by remember { mutableStateOf("") }
    var passphrase by remember { mutableStateOf("") }
    var estrategiaSel by remember { mutableStateOf(e.estrategias.firstOrNull()?.id ?: "") }
    var backtest by remember { mutableStateOf<Backtest52?>(null) }
    var capitalTexto by remember { mutableStateOf(e.capitalVirtual.toInt().toString()) }
    var apartado52 by remember { mutableIntStateOf(0) }
    // Fase 150: lado del ticket en palabras claras.
    var ladoTicket150 by remember {
        mutableStateOf(Lado52.LONG) }
    var verSimbolos88 by remember { mutableStateOf(false) }

    fun actualizar(bloque: () -> Unit) {
        bloque(); AlmacenTrading.guardar(ctx, e); tick++
    }
    fun precios(): Map<String, Double> = ACTIVOS.mapNotNull { def ->
        state.quotes[def.id]?.let { def.simbolo to it.precio } }.toMap()
    val precioActual = precios()[e.simbolo]
    val defActual = ACTIVOS.firstOrNull { it.simbolo == e.simbolo } ?: ACTIVOS[0]
    val serie = cierres43(state, defActual.id)
    val senal = precioActual?.let { Motor52.senal(e.simbolo, serie, it) }

    LaunchedEffect(precioActual, e.simbolo) {
        precioActual?.let { p ->
            val antes = e.posiciones.size + e.ordenes.count {
                it.estado == EstadoOrden52.PENDIENTE }
            Motor52.procesarPrecio(e, e.simbolo, p)
            val despues = e.posiciones.size + e.ordenes.count {
                it.estado == EstadoOrden52.PENDIENTE }
            if (antes != despues) { AlmacenTrading.guardar(ctx, e); tick++ }
        }
    }

    fun backend(ruta: String, metodo: String = "GET", cuerpo: JSONObject? = null,
                alTerminar: (Pair<Int, String>) -> Unit = {}) {
        mensaje = "Consultando tu backend…"
        alcance.launch {
            val r = withContext(Dispatchers.IO) {
                RedTrading52.backend(ctx, state.ajustes.urlServidor, ruta, metodo, cuerpo)
            }
            mensaje = if (r.first == 0) r.second
                else "Backend ${r.first}: ${r.second.take(500)}"
            alTerminar(r)
        }
    }

    // Fase 150: datos del plan para el ticket. La
    // entrada, el objetivo y el stop salen de los campos
    // que Dujani escribio o, si estan vacios y el lado
    // coincide con la senal, del plan ya implementado de
    // senalIA39 (el mismo de tarjetas, notificaciones y
    // simulador), declarandose la fuente. Si falta
    // entrada, stop u objetivo no se inventa nada: el
    // ticket dice SIN DATO / PROXIMAMENTE en rojo y
    // BLOQUEA.
    fun datosTicket150(lado: Lado52):
            TamanoTicket150.Datos150 {
        val senalPlan = senalIA39(defActual,
            state.quotes[defActual.id])
        // Fase 152: el plan de salida elegible guardado
        // como un solo objeto manda en el tamano y el
        // riesgo cuando Dujani lo eligio y el lado
        // coincide; si difiere del de senalIA39 se
        // declara en la fuente del ticket.
        val planGuardado152 = PlanSalida152
            .elegido152(ctx, defActual.id)
        val ladoSenal = senalPlan?.let {
            if (it.alcista) Lado52.LONG else Lado52.SHORT }
        val entradaCampo = precioOrden.toDoubleOrNull()
        val stopCampo = stopTexto.toDoubleOrNull()
        val objetivoCampo = takeTexto.toDoubleOrNull()
        val usaSenal = ladoSenal == lado
        val usaPlan152 = planGuardado152 != null &&
            (if (planGuardado152.alcista) Lado52.LONG
             else Lado52.SHORT) == lado
        val entrada = entradaCampo
            ?: if (usaPlan152) planGuardado152?.entrada
               else if (usaSenal) senalPlan?.entrada
               else precioActual
        val stop = stopCampo
            ?: if (usaPlan152) planGuardado152?.stop
               else if (usaSenal) senalPlan?.stopLoss
               else null
        val objetivo = objetivoCampo
            ?: if (usaPlan152) planGuardado152?.objetivo
               else if (usaSenal) senalPlan?.objetivo
               else null
        val fuente = when {
            stopCampo != null || objetivoCampo != null ||
                entradaCampo != null ->
                "LOS CAMPOS QUE TÚ ESCRIBISTE EN " +
                    "OPERACIONES PAPER"
            usaPlan152 && planGuardado152 != null ->
                "EL PLAN DE SALIDA ELEGIBLE GUARDADO " +
                    "COMO UN SOLO OBJETO (STOP " +
                    planGuardado152.tipoStop.nombre +
                    ", OBJETIVO " +
                    planGuardado152.objetivoR.toInt() +
                    "R EXACTO, CIERRE PLANO " +
                    planGuardado152.horaCierrePlano +
                    "); " + PlanSalida152
                        .difiereDeSenal152(
                            planGuardado152, senalPlan)
            usaSenal && senalPlan != null ->
                "LA SEÑAL IA YA IMPLEMENTADA " +
                    "(senalIA39), LA MISMA DE LAS " +
                    "TARJETAS, LAS NOTIFICACIONES Y " +
                    "EL SIMULADOR"
            else -> "SIN PLAN COMPLETO TODAVÍA"
        }
        return TamanoTicket150.Datos150(
            simbolo = e.simbolo, lado = lado,
            precioReal = precioActual,
            entrada = entrada, stop = stop,
            objetivo = objetivo,
            fraccionable = TamanoTicket150
                .fraccionable150(defActual),
            categoriaTexto = defActual.categoria.etiqueta
                .uppercase(),
            fuentePlan = fuente)
    }

    fun resultadoTicket150(lado: Lado52):
            TamanoTicket150.Resultado150 {
        val edad = state.quotes[defActual.id]?.let {
            System.currentTimeMillis() - it.actualizadoEn }
            ?: 0L
        return TamanoTicket150.evaluar150(e,
            datosTicket150(lado), edad)
    }

    fun ordenar(lado: Lado52) {
        ladoTicket150 = lado
        val precio = precioActual
        if (precio == null) {
            mensaje = "SIN DATO · PRÓXIMAMENTE: espera " +
                "el precio real de ${e.simbolo}"; return
        }
        // Fase 150: antes de confirmar cualquier
        // operacion en papel se calcula la cantidad
        // exacta que cabe con los cuatro limites y se
        // muestra el ticket completo en palabras; un
        // BLOQUEA no se confirma y la IA ni ningun
        // algoritmo puede convertirlo en PASA.
        val datos = datosTicket150(lado)
        val r = resultadoTicket150(lado)
        if (!r.pasa) {
            mensaje = "BLOQUEA: " +
                r.motivosBloqueo.joinToString(" · ")
            return
        }
        val referencia = if (tipoOrden ==
            TipoOrden52.MARKET) precio
            else datos.entrada ?: precio
        val textoTicket = r.lineasTicket
            .joinToString("\n") +
            "\nPROBABILIDAD CALCULADA DEL PLAN: " +
            MaquinaTiempo149.ultimoTexto149(e.simbolo) +
            "\nAL CONFIRMAR, TU SÍ EXPRESO QUEDA " +
            "GUARDADO CON ESTE TICKET (FECHA, " +
            "ACTIVO, CANTIDAD, ENTRADA, STOP, " +
            "OBJETIVO Y PÉRDIDA MÁXIMA) EN EL " +
            "REGISTRO PAPER."
        confirmacion = textoTicket to {
            var orden: Orden52? = null
            actualizar {
                TamanoTicket150.guardarSiExpreso150(
                    e, datos, r)
                orden = Motor52.ejecutarPaper(e, lado,
                    tipoOrden, referencia, r.montoUsd,
                    datos.stop, datos.objetivo,
                    "ui-${System.currentTimeMillis()}-" +
                        lado.name)
            }
            mensaje = orden?.let {
                "${it.estado.name}: ${it.motivo}" }
                ?: "Sin resultado"
        }
    }

    // Fase 70: ENVIAR Y COPIAR SEÑALES, apartado independiente
    // al mismo nivel que Panel general, Estrategias IA,
    // Ejecución automática y Administrador de riesgo.
    if (apartado52 == 3) {
        Column(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MenuApartadosAutoTrading70(apartado52) { apartado52 = it }
            Box(Modifier.weight(1f)) {
                PantallaSenales70(state, e) { AlmacenTrading.guardar(ctx, e) }
            }
        }
        return
    }

    Cuerpo43 {
        key(tick) {
        MenuApartadosAutoTrading70(apartado52) { apartado52 = it }
        if (apartado52 != 0) Text(
            "APARTADO " + Motor70.apartadosAutoTrading[apartado52] +
            " DENTRO DEL PANEL GENERAL DE AUTO TRADING",
            color = Ambar41, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        // Resumen
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.SmartToy, null, tint = Ambar41,
                    modifier = Modifier.size(42.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("AUTO TRADING", color = Crema42, fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text("PAPER PRIMERO · DINERO REAL BLOQUEADO",
                        color = Rojo43, fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
                Chip43(if (e.killSwitch) "DETENIDO" else if (e.corriendo && !e.pausado)
                    "ACTIVO" else "PAUSADO", elegido = e.corriendo && !e.killSwitch)
            }
            Spacer(Modifier.height(8.dp))
            // Fase 97: 2 por fila, texto horizontal ancho completo,
            // nunca letra por letra en vertical.
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Dato52("CAPITAL VIRTUAL", dinero52(e.capitalVirtual), Modifier.weight(1f))
                Dato52("DISPONIBLE", dinero52(e.disponible), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Dato52("EXPOSICIÓN", dinero52(e.exposicion()), Modifier.weight(1f))
                Dato52("P/L REALIZADO", dinero52(e.realizado), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Dato52("P/L ABIERTO", dinero52(e.pnlNoRealizado(precios())),
                    Modifier.weight(1f))
                Dato52("COMISIONES", dinero52(e.comisiones), Modifier.weight(1f))
            }
            Text("Datos reales: N/D sin backend conectado. Lo simulado se " +
                "etiqueta PAPER y nunca se presenta como ejecución real.",
                color = Suave43, fontSize = 12.sp)
        } }
        mensaje?.let { Text(it.uppercase(), color = Ambar41,
            fontWeight = FontWeight.Bold, fontSize = 13.sp) }

        // Controles principales
        Etiqueta43("CONTROL PRINCIPAL", Ambar41, 13)
        Botones52(listOf(
            "INICIAR TRADING" to { actualizar {
                e.corriendo = true; e.pausado = false; e.killSwitch = false
                e.registrar("INICIO", "Paper ${e.modo.name}") }
                mensaje = "Paper iniciado en modo ${e.modo.name}" },
            "PAUSAR" to { actualizar { e.pausado = true
                e.registrar("PAUSA", "Trading pausado") } },
            "REANUDAR" to { actualizar { e.corriendo = true; e.pausado = false
                e.killSwitch = false; e.registrar("REANUDAR", "Paper") } },
            "DETENER" to { actualizar { e.corriendo = false; e.pausado = true
                e.registrar("DETENER", "Sin nuevas operaciones") } },
            "MODO MANUAL" to { actualizar { e.modo = Modo52.MANUAL } },
            "SEMIAUTOMÁTICO" to { actualizar { e.modo = Modo52.SEMIAUTOMATICO } },
            "AUTOMÁTICO" to { actualizar { e.modo = Modo52.AUTOMATICO
                e.registrar("MODO", "Automático solo Paper en esta fase") }
                mensaje = "Automático Paper: el riesgo puede rechazar todo" },
            "PAPER TRADING" to { actualizar { e.paperActivo = true }
                mensaje = "Paper activo con precios reales" }
        ))
        Placa43(Modifier.fillMaxWidth(), acento = Rojo43) { Column {
            Text("KILL SWITCH · DETENER TODO", color = Rojo43, fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold)
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                PoliticaKill52.entries.forEach { p ->
                    Chip43(p.name, elegido = e.politicaKill == p,
                        modifier = Modifier.weight(1f)) {
                        actualizar { e.politicaKill = p } }
                }
            }
            Chip43("DETENER TODO AHORA", color = Rojo43, modifier = Modifier.fillMaxWidth()) {
                confirmacion = "Kill Switch: bloquea nuevas operaciones, " +
                    "cancela pendientes y aplica ${e.politicaKill.name}." to {
                    actualizar { Motor52.killSwitch(e, precios()) }
                    mensaje = "Kill Switch activo"
                }
            }
        } }

        // Mercados y señal
        Etiqueta43("MERCADO Y SEÑAL IA", Ambar41, 13)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Mercado52.entries.forEach { m ->
                Chip43(m.name, elegido = e.mercado == m,
                    modifier = Modifier.weight(1f)) {
                    actualizar { e.mercado = m } }
            }
        }
        // Fase 88: fuera botones BTC/ETH/XRP/XLM/HBAR; la
        // funcion de elegir simbolo queda en un solo boton
        // con todos los simbolos disponibles.
        Chip43("SÍMBOLO: " + e.simbolo + "  ▾", elegido = true,
            modifier = Modifier.fillMaxWidth()) {
            verSimbolos88 = true }
        if (verSimbolos88) androidx.compose.ui.window.Dialog(
            onDismissRequest = { verSimbolos88 = false }) {
            Placa43(Modifier.fillMaxWidth()) { Column {
                Etiqueta43("ELEGIR SÍMBOLO", Ambar41, 13)
                Spacer(Modifier.height(8.dp))
                ACTIVOS.map { it.simbolo }.distinct()
                    .chunked(3).forEach { fila ->
                    Row(horizontalArrangement =
                        Arrangement.spacedBy(7.dp)) {
                        fila.forEach { s ->
                            Chip43(s, elegido = e.simbolo == s,
                                modifier = Modifier.weight(1f)) {
                                actualizar { e.simbolo = s }
                                verSimbolos88 = false }
                        }
                        repeat(3 - fila.size) {
                            Spacer(Modifier.weight(1f)) }
                    }
                    Spacer(Modifier.height(7.dp))
                }
            } }
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Text("${e.simbolo} · ${precioActual?.let { dinero52(it) } ?: "SIN DATO"}",
                color = Crema42, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            if (senal == null) Text("SIN SERIE SUFICIENTE PARA SEÑAL",
                color = Rojo43, fontWeight = FontWeight.Bold)
            else {
                Text("DIRECCIÓN ${senal.direccion} · CONFIANZA INFORMATIVA " +
                    "${senal.confianza} % · R/B ${senal.riesgoBeneficio}",
                    color = if (senal.direccion == "LONG") Verde43 else Ambar41,
                    fontWeight = FontWeight.ExtraBold)
                Text("ENTRADA ${dinero52(senal.entrada)} · STOP " +
                    "${dinero52(senal.stopLoss)} · OBJETIVO ${dinero52(senal.takeProfit)}",
                    color = Suave43, fontSize = 12.sp)
                senal.favorables.forEach { Text("A FAVOR: $it",
                    color = Verde43, fontSize = 12.sp) }
                senal.contrarias.forEach { Text("EN CONTRA: $it",
                    color = Rojo43, fontSize = 12.sp) }
                Text(senal.invalidacion.uppercase(), color = Suave43, fontSize = 11.sp)
            }
            Botones52(listOf(
                "USAR STOP/OBJETIVO IA" to {
                    senal?.let { stopTexto = it.stopLoss.toString()
                        takeTexto = it.takeProfit.toString() } },
                "SEMI: PREPARAR ORDEN" to {
                    senal?.let {
                        stopTexto = it.stopLoss.toString()
                        takeTexto = it.takeProfit.toString()
                        mensaje = "Orden preparada con el " +
                            "ticket de tamaño exacto; " +
                            "falta tu sí expreso"
                    } },
                "AUTO PAPER: EVALUAR" to {
                    if (e.modo != Modo52.AUTOMATICO)
                        mensaje = "Activa AUTOMÁTICO para evaluar sin tocar"
                    else if (senal == null || senal.direccion == "NEUTRAL")
                        mensaje = "Sin oportunidad válida: no se opera"
                    else ordenar(if (senal.direccion == "LONG")
                        Lado52.LONG else Lado52.SHORT)
                }
            ))
        } }

        // Exchanges
        Etiqueta43("EXCHANGES CONECTADOS", Ambar41, 13)
        Exchange52.entries.forEach { ex ->
            Placa43(Modifier.fillMaxWidth(),
                alTocar = { actualizar { e.exchange = ex } }) { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(ex.titulo.uppercase(), color = Crema42, fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text("SPOT ${si52(ex.spot)} · FUTUROS ${si52(ex.futuros)} · " +
                            "MARGEN ${si52(ex.margen)} · APAL. MÁX. ${ex.apalMax}x",
                            color = Suave43, fontSize = 11.sp)
                        Text(if (state.ajustes.urlServidor.isBlank())
                            "PRÓXIMAMENTE · FALTA TU BACKEND PARA CUENTA REAL"
                            else "BACKEND CONFIGURADO · VALIDAR EN SERVIDOR",
                            color = if (state.ajustes.urlServidor.isBlank())
                                Rojo43 else Ambar41,
                            fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Chip43(if (e.exchange == ex) "ELEGIDO" else "ELEGIR",
                        elegido = e.exchange == ex)
                }
            } }
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Text("CREDENCIALES ${e.exchange.titulo.uppercase()}",
                color = Crema42, fontWeight = FontWeight.ExtraBold)
            Text("Se envían solo a tu backend por HTTPS y se cifran allí. " +
                "Nunca se guardan en el APK. Sin permiso de retiro.",
                color = Suave43, fontSize = 12.sp)
            Campo52(apiKey, { apiKey = it }, "API KEY", secreto = true)
            Campo52(apiSecret, { apiSecret = it }, "API SECRET", secreto = true)
            if (e.exchange.passphrase)
                Campo52(passphrase, { passphrase = it }, "PASSPHRASE", secreto = true)
            Botones52(listOf(
                "CONECTAR EXCHANGE" to {
                    if (apiKey.isBlank() || apiSecret.isBlank())
                        mensaje = "Pega API Key y Secret para conectar en tu backend"
                    else backend("/api/v1/trading/exchanges/connect", "POST",
                        JSONObject().put("exchange", e.exchange.name.lowercase())
                            .put("api_key", apiKey).put("api_secret", apiSecret)
                            .put("passphrase", passphrase)
                            .put("sin_retiro_confirmado", true)) {
                        apiKey = ""; apiSecret = ""; passphrase = "" }
                },
                "VALIDAR API" to { backend(
                    "/api/v1/trading/exchanges/validate", "POST",
                    JSONObject().put("exchange", e.exchange.name.lowercase())) },
                "CONSULTAR BALANCES" to { backend(
                    "/api/v1/trading/balances?exchange=" +
                        e.exchange.name.lowercase()) },
                "CONSULTAR PERMISOS" to { backend(
                    "/api/v1/trading/exchanges/capabilities?exchange=" +
                        e.exchange.name.lowercase()) },
                "SINCRONIZAR CUENTA" to { backend(
                    "/api/v1/trading/exchanges/validate", "POST",
                    JSONObject().put("exchange", e.exchange.name.lowercase())) },
                "DESCONECTAR / REVOCAR" to {
                    confirmacion = "Revocar credenciales de ${e.exchange.titulo} " +
                        "en tu backend." to {
                        backend("/api/v1/trading/exchanges/" +
                            e.exchange.name.lowercase(), "DELETE") } },
                "MERCADO PÚBLICO REAL" to {
                    mensaje = "Consultando ${e.exchange.titulo}…"
                    alcance.launch {
                        val r = withContext(Dispatchers.IO) {
                            RedTrading52.precioPublico(e.exchange, e.simbolo) }
                        mensaje = r?.let { "${e.exchange.titulo} ${e.simbolo}: " +
                            dinero52(it.first) } ?: "Sin respuesta pública del exchange"
                    } },
                "DOCS API OFICIAL" to {
                    runCatching { ctx.startActivity(android.content.Intent(
                        android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse(e.exchange.docs))) } }
            ))
        } }

        // Operaciones Paper
        Etiqueta43("OPERACIONES PAPER", Ambar41, 13)
        Placa43(Modifier.fillMaxWidth()) { Column {
            Campo52(monto, { monto = it },
                "MONTO USD MANUAL (SOLO REFERENCIA: " +
                    "EL TICKET CALCULA EL EXACTO)")
            Campo52(precioOrden, { precioOrden = it },
                "PRECIO LÍMITE / ACTIVACIÓN (SI APLICA)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { Campo52(stopTexto,
                    { stopTexto = it }, "STOP-LOSS") }
                Box(Modifier.weight(1f)) { Campo52(takeTexto,
                    { takeTexto = it }, "TAKE-PROFIT") }
            }
            TipoOrden52.entries.chunked(4).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    fila.forEach { t ->
                        Chip43(t.name.replace("_", " "), elegido = tipoOrden == t,
                            modifier = Modifier.weight(1f)) { tipoOrden = t }
                    }
                }
            }
            // Fase 150: tamano exacto y ticket en
            // palabras claras antes de confirmar
            // cualquier operacion en papel.
            Row(horizontalArrangement =
                Arrangement.spacedBy(7.dp)) {
                Lado52.entries.forEach { lado ->
                    Chip43("TICKET " + lado.name,
                        elegido = ladoTicket150 == lado,
                        modifier = Modifier.weight(1f)) {
                        ladoTicket150 = lado }
                }
            }
            PanelTicket150(state, defActual, e,
                datosTicket150(ladoTicket150),
                resultadoTicket150(ladoTicket150)) {
                actualizar { } }
            // Fase 154: reglas de riesgo que faltan,
            // con PASA/BLOQUEA por regla y complemento
            // IA/algoritmos que solo explica.
            PanelRiesgo154(state, defActual, e,
                datosTicket150(ladoTicket150)) {
                actualizar { } }
            Botones52(listOf(
                "COMPRAR / LONG" to { ordenar(Lado52.LONG) },
                "VENDER / SHORT" to {
                    val abierta = e.posiciones.firstOrNull { it.simbolo == e.simbolo }
                    if (e.mercado == Mercado52.SPOT && abierta != null &&
                        precioActual != null) {
                        confirmacion = "Cerrar Paper ${abierta.simbolo}." to {
                            actualizar { Motor52.cerrarPosicion(e, abierta.id,
                                precioActual) } }
                    } else ordenar(Lado52.SHORT)
                },
                "ABRIR POSICIÓN" to { ordenar(Lado52.LONG) },
                "CERRAR POSICIÓN" to {
                    val p = e.posiciones.firstOrNull()
                    if (p == null || precios()[p.simbolo] == null)
                        mensaje = "Sin posición Paper o sin precio real"
                    else confirmacion = "Cerrar ${p.simbolo} Paper." to {
                        actualizar { Motor52.cerrarPosicion(e, p.id,
                            precios().getValue(p.simbolo)) } }
                },
                "CERRAR PARCIAL 50 %" to {
                    val p = e.posiciones.firstOrNull()
                    if (p == null || precios()[p.simbolo] == null)
                        mensaje = "Sin posición Paper o sin precio real"
                    else actualizar { Motor52.cerrarPosicion(e, p.id,
                        precios().getValue(p.simbolo), 0.5) }
                },
                "CANCELAR PENDIENTES" to { actualizar {
                    e.ordenes.filter { it.estado == EstadoOrden52.PENDIENTE }
                        .forEach { Motor52.cancelarOrden(e, it.id) } } },
                "CONFIGURAR STOP/TAKE" to { actualizar {
                    e.posiciones.firstOrNull()?.let { p ->
                        stopTexto.toDoubleOrNull()?.let { p.stopLoss = it }
                        takeTexto.toDoubleOrNull()?.let { p.takeProfit = it }
                        e.registrar("PROTECCIÓN", "SL/TP actualizado en ${p.simbolo}")
                    } ?: run { mensaje = "Sin posición abierta" } } },
                "TRAILING STOP 2 %" to { actualizar {
                    e.posiciones.firstOrNull()?.let { p ->
                        p.trailingPct = 2.0
                        e.registrar("TRAILING", "${p.simbolo} 2 %")
                    } ?: run { mensaje = "Sin posición abierta" } } }
            ))
        } }

        // Posiciones, órdenes e historial
        Etiqueta43("POSICIONES ABIERTAS (${e.posiciones.size})", Ambar41, 13)
        if (e.posiciones.isEmpty()) SinDato43("SIN POSICIONES PAPER ABIERTAS")
        e.posiciones.forEach { p ->
            val precio = precios()[p.simbolo]
            Placa43(Modifier.fillMaxWidth()) { Column {
                Text("${p.simbolo} ${p.lado.name} · ${p.mercado.name} · " +
                    "${p.exchange.titulo.uppercase()}",
                    color = Crema42, fontWeight = FontWeight.ExtraBold)
                Text("ENTRADA ${dinero52(p.precioEntrada)} · MONTO " +
                    "${dinero52(p.montoUsd)} · ${p.apalancamiento}x · P/L " +
                    (precio?.let { dinero52(p.pnl(it)) } ?: "N/D"),
                    color = Suave43, fontSize = 12.sp)
                Text("SL ${p.stopLoss?.let { dinero52(it) } ?: "SIN STOP"} · TP " +
                    "${p.takeProfit?.let { dinero52(it) } ?: "SIN OBJETIVO"} · " +
                    "LIQUIDACIÓN EST. ${p.precioLiquidacion()?.let { dinero52(it) } ?: "N/D"}",
                    color = Suave43, fontSize = 12.sp)
                if (precio != null) Botones52(listOf(
                    "CERRAR" to { actualizar {
                        Motor52.cerrarPosicion(e, p.id, precio) } },
                    "CERRAR 50 %" to { actualizar {
                        Motor52.cerrarPosicion(e, p.id, precio, 0.5) } }
                ))
            } }
        }
        Etiqueta43("ÓRDENES E HISTORIAL", Ambar41, 13)
        if (e.ordenes.isEmpty()) SinDato43("SIN ÓRDENES TODAVÍA")
        e.ordenes.take(20).forEach { o ->
            Placa43(Modifier.fillMaxWidth()) { Column {
                Text("${o.simbolo} ${o.tipo.name} ${o.lado.name} · ${o.estado.name}",
                    color = Crema42, fontWeight = FontWeight.Bold)
                Text("${dinero52(o.montoUsd)} · EJECUTADO ${dinero52(o.ejecutadoUsd)} · " +
                    "COMISIÓN ${dinero52(o.comision)} · DESLIZ. " +
                    "${"%.3f".format(o.deslizamientoPct)} %",
                    color = Suave43, fontSize = 12.sp)
                if (o.motivo.isNotBlank()) Text(o.motivo.uppercase(),
                    color = if (o.estado == EstadoOrden52.RECHAZADA) Rojo43
                        else Suave43, fontSize = 11.sp)
                if (o.estado == EstadoOrden52.PENDIENTE)
                    Chip43("CANCELAR ORDEN", modifier = Modifier.fillMaxWidth()) {
                        actualizar { Motor52.cancelarOrden(e, o.id) } }
            } }
        }

        // Estrategias
        Etiqueta43("ESTRATEGIAS", Ambar41, 13)
        e.estrategias.forEach { s ->
            Placa43(Modifier.fillMaxWidth(),
                alTocar = { estrategiaSel = s.id }) { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(s.nombre.uppercase(), color = Crema42,
                            fontWeight = FontWeight.ExtraBold)
                        Text(s.descripcion.uppercase(), color = Suave43, fontSize = 11.sp)
                        Text("${s.mercado.name} · ${s.temporalidad} · CAPITAL " +
                            "${dinero52(s.capitalAsignado)} · RIESGO ${s.riesgoPct} %",
                            color = Suave43, fontSize = 11.sp)
                    }
                    Chip43(when { s.activa && !s.pausada -> "ACTIVA"
                        s.pausada -> "PAUSADA"; else -> "INACTIVA" },
                        elegido = s.activa && !s.pausada)
                }
            } }
        }
        val estrategia = e.estrategias.firstOrNull { it.id == estrategiaSel }
        if (estrategia != null) Botones52(listOf(
            "CREAR ESTRATEGIA" to { actualizar {
                val id = "custom-${System.currentTimeMillis()}"
                e.estrategias.add(Estrategia52(id, "Personalizada ${e.estrategias.size + 1}",
                    "Creada por ti; inactiva hasta autorizarla"))
                estrategiaSel = id } },
            "DUPLICAR" to { actualizar {
                val id = "copia-${System.currentTimeMillis()}"
                e.estrategias.add(estrategia.copy(id = id,
                    nombre = estrategia.nombre + " copia", activa = false))
                estrategiaSel = id } },
            "ACTIVAR" to { confirmacion =
                "Activar ${estrategia.nombre} solo en Paper." to {
                    actualizar { estrategia.activa = true; estrategia.pausada = false
                        e.registrar("ESTRATEGIA", estrategia.nombre + " activa Paper") } } },
            "PAUSAR ESTRATEGIA" to { actualizar { estrategia.pausada = true } },
            "DETENER ESTRATEGIA" to { actualizar {
                estrategia.activa = false; estrategia.pausada = false } },
            "ELIMINAR" to { confirmacion =
                "Eliminar ${estrategia.nombre}." to { actualizar {
                    e.estrategias.remove(estrategia)
                    estrategiaSel = e.estrategias.firstOrNull()?.id ?: "" } } },
            "PROBAR / BACKTEST" to {
                backtest = Motor52.backtest(serie, e.capitalVirtual,
                    estrategia.riesgoPct)
                actualizar { estrategia.ejecuciones++
                    e.registrar("BACKTEST", estrategia.nombre) } },
            "EDITAR CAPITAL +100" to { actualizar {
                estrategia.capitalAsignado += 100 } }
        ))
        backtest?.let { b ->
            Placa43(Modifier.fillMaxWidth()) { Column {
                Text("BACKTESTING · SERIE REAL CARGADA", color = Crema42,
                    fontWeight = FontWeight.ExtraBold)
                Text("OPERACIONES ${b.operaciones} · WIN RATE " +
                    "${"%.1f".format(b.winRate)} % · PROFIT FACTOR " +
                    "${"%.2f".format(b.profitFactor)}",
                    color = Suave43, fontSize = 12.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
                Text("NETO ${dinero52(b.beneficioNeto)} · EXPECTATIVA " +
                    "${dinero52(b.expectativa)} · DRAWDOWN " +
                    "${"%.1f".format(b.drawdownMax)} % · R/B " +
                    "${"%.2f".format(b.ratioRiesgoBeneficio)}",
                    color = Suave43, fontSize = 12.sp)
                Text(b.nota.uppercase(), color = Ambar41, fontSize = 11.sp)
            } }
        }

        // Capital, riesgo y apalancamiento
        Etiqueta43("CAPITAL, RIESGO Y APALANCAMIENTO", Ambar41, 13)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("CONSERVADOR", "MODERADO", "AGRESIVO", "PERSONALIZADO")
                .forEach { p -> Chip43(p, elegido = e.riesgo.perfil == p,
                    modifier = Modifier.weight(1f)) {
                    actualizar { Motor52.aplicarPerfil(e, p) } } }
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Campo52(capitalTexto, { capitalTexto = it }, "CAPITAL VIRTUAL USD")
            Botones52(listOf(
                "GUARDAR CAPITAL" to { actualizar {
                    val c = capitalTexto.toDoubleOrNull()?.coerceAtLeast(0.0)
                        ?: e.capitalVirtual
                    e.disponible += c - e.capitalVirtual
                    e.capitalVirtual = c; e.riesgo.capitalTotal = c } },
                "REINICIAR PAPER" to { confirmacion =
                    "Reiniciar Paper: borra posiciones, órdenes e historial local." to {
                        actualizar {
                            e.posiciones.clear(); e.ordenes.clear()
                            e.tickets150.clear()
                            e.resultados.clear(); e.realizado = 0.0
                            e.comisiones = 0.0; e.perdidaHoy = 0.0
                            e.disponible = e.capitalVirtual
                            e.registrar("PAPER", "Reiniciado") } } },
                "RESTAURAR RIESGO" to { actualizar {
                    Motor52.aplicarPerfil(e, "CONSERVADOR") } }
            ))
            TextoSlider52("RIESGO POR OPERACIÓN", e.riesgo.riesgoOperacionPct,
                0.1f..5f, "%") { v -> actualizar {
                    e.riesgo.riesgoOperacionPct = v.toDouble()
                    e.riesgo.perfil = "PERSONALIZADO" } }
            TextoSlider52("PÉRDIDA DIARIA MÁXIMA", e.riesgo.perdidaDiariaPct,
                0.5f..20f, "%") { v -> actualizar {
                    e.riesgo.perdidaDiariaPct = v.toDouble() } }
            TextoSlider52("EXPOSICIÓN MÁXIMA", e.riesgo.exposicionMaxPct,
                5f..100f, "%") { v -> actualizar {
                    e.riesgo.exposicionMaxPct = v.toDouble() } }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("APALANCAMIENTO", color = Crema42,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Interruptor43(e.apalActivo) { v -> actualizar { e.apalActivo = v } }
            }
            TextoSlider52("MULTIPLICADOR", e.apalancamiento.toDouble(),
                1f..20f, "x") { v -> actualizar {
                    e.apalancamiento = v.toInt().coerceAtLeast(1) } }
            TextoSlider52("LÍMITE GLOBAL AUTORIZADO",
                e.limiteApalGlobal.toDouble(), 1f..20f, "x") { v -> actualizar {
                    e.limiteApalGlobal = v.toInt().coerceAtLeast(1)
                    if (e.limiteApalGlobal > 3) e.registrar("APALANCAMIENTO",
                        "Límite mayor de 3x autorizado por el usuario") } }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("ISOLATED", "CROSS").forEach { tipo ->
                    Chip43(tipo, elegido = e.margenTipo == tipo,
                        modifier = Modifier.weight(1f)) {
                        actualizar { e.margenTipo = tipo } } }
            }
            Text("EFECTIVO ${Motor52.apalEfectivo(e)}x · MARGEN USADO " +
                "${dinero52(e.margenUsado())} · SPOT SIEMPRE 1x",
                color = Ambar41, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        } }

        // Estadísticas y real bloqueado
        Etiqueta43("ESTADÍSTICAS Y DINERO REAL", Ambar41, 13)
        val ganadas = e.resultados.count { it > 0 }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Text("CERRADAS ${e.resultados.size} · WIN RATE " +
                if (e.resultados.isEmpty()) "N/D"
                else "${ganadas * 100 / e.resultados.size} %",
                color = Crema42, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text("RENDIMIENTO PAPER " +
                if (e.capitalVirtual > 0)
                    "${"%.2f".format(e.realizado / e.capitalVirtual * 100)} %"
                else "N/D", color = Suave43, fontSize = 12.sp)
            Proximamente43("DINERO REAL BLOQUEADO")
            Text("Infraestructura ${if (e.infraReal) "activada" else "desactivada"} · " +
                "autorización ${if (e.realAutorizado) "registrada" else "no dada"}. " +
                "Aun así no se ejecuta real sin backend desplegado, claves " +
                "validadas sin retiro y pruebas críticas aprobadas.",
                color = Suave43, fontSize = 12.sp)
            Botones52(listOf(
                "ACTIVAR INFRA REAL" to { actualizar { e.infraReal = true
                    e.registrar("REAL", "Infraestructura marcada; ejecución bloqueada") } },
                "AUTORIZAR REAL" to { confirmacion =
                    "Registrar autorización expresa. La ejecución seguirá " +
                    "bloqueada hasta backend + claves + pruebas." to {
                        actualizar { e.realAutorizado = true
                            e.registrar("REAL", "Autorización registrada; bloqueado") } } },
                "REVOCAR AUTORIZACIÓN" to { actualizar {
                    e.realAutorizado = false; e.infraReal = false
                    e.registrar("REAL", "Autorización revocada") } },
                "ORDEN REAL" to { mensaje =
                    "PRÓXIMAMENTE: dinero real bloqueado por seguridad" }
            ))
        } }

        Etiqueta43("REGISTRO DE ACTIVIDAD", Ambar41, 13)
        if (e.auditoria.isEmpty()) SinDato43("SIN ACTIVIDAD REGISTRADA")
        e.auditoria.take(25).forEach { a ->
            Fila43(Icons.Filled.History, a.tipo, a.detalle)
        }
        Boton43("SEGURIDAD · HUELLA / PIN / COPIA") { nav.ir("040") }
        }
    }

    confirmacion?.let { (texto, accion) ->
        // Fase 69: ventana industrial con contorno (Placa43),
        // sin dialogo generico; su altura sigue la barra
        // ALTURA DE CONTORNOS como todos los contornos.
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { confirmacion = null }) {
            Placa43(Modifier.fillMaxWidth()) { Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Etiqueta43("CONFIRMAR", Ambar41, 15)
                // Fase 150: el ticket completo en
                // palabras se lee desplazando, sin
                // recortar ninguna linea.
                Column(Modifier.heightIn(max = 420.dp)
                    .verticalScroll(
                        rememberScrollState())) {
                    Text(texto, color = Crema42,
                        fontSize = 12.sp)
                }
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
fun Dato52(etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    Placa43(modifier) { Column(Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(etiqueta, color = Suave43, fontSize = 10.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            maxLines = 1, softWrap = false,
            autoSize = androidx.compose.foundation.text.TextAutoSize
                .StepBased(minFontSize = 7.sp, maxFontSize = 10.sp),
            modifier = Modifier.fillMaxWidth())
        Text(valor, color = Crema42, fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center,
            maxLines = 1, softWrap = false,
            autoSize = androidx.compose.foundation.text.TextAutoSize
                .StepBased(minFontSize = 8.sp, maxFontSize = 15.sp),
            modifier = Modifier.fillMaxWidth())
    } }
}

@Composable
fun Botones52(botones: List<Pair<String, () -> Unit>>) {
    // Fase 110: dos columnas uniformes sin huecos; si
    // sobra uno ocupa todo el ancho, misma altura por fila
    // adaptativa al texto mas alto.
    botones.chunked(2).forEach { fila ->
        Row(Modifier.height(
            androidx.compose.foundation.layout.IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            fila.forEach { (texto, accion) ->
                Chip43(texto, modifier = Modifier.weight(1f)
                    .fillMaxHeight()) { accion() }
            }
        }
    }
}

@Composable
fun Campo52(valor: String, alCambiar: (String) -> Unit, etiqueta: String,
            secreto: Boolean = false) {
    OutlinedTextField(value = valor, onValueChange = alCambiar,
        label = { Text(etiqueta) }, singleLine = true,
        visualTransformation = if (secreto) PasswordVisualTransformation()
            else androidx.compose.ui.text.input.VisualTransformation.None,
        modifier = Modifier.fillMaxWidth().altoMinContorno69(56f))
}

@Composable
fun TextoSlider52(etiqueta: String, valor: Double,
                  rango: ClosedFloatingPointRange<Float>, unidad: String,
                  alCambiar: (Float) -> Unit) {
    Text("$etiqueta: ${"%.1f".format(valor)}$unidad", color = Crema42,
        fontWeight = FontWeight.Bold, fontSize = 13.sp)
    Slider(value = valor.toFloat().coerceIn(rango.start, rango.endInclusive),
        onValueChange = alCambiar, valueRange = rango,
        modifier = Modifier.fillMaxWidth().altoMinContorno69(48f))
}

fun dinero52(v: Double): String =
    (if (v < 0) "-" else "") + formatoPrecio(kotlin.math.abs(v), 2)
fun si52(v: Boolean): String = if (v) "SÍ" else "NO"
