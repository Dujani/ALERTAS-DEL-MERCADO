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
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.abs
import kotlin.math.max

/**
 * Fase 70 — ENVIAR Y COPIAR SEÑALES, apartado independiente
 * dentro de AUTO TRADING (mismo nivel que Panel general,
 * Estrategias IA, Ejecución automática y Administrador de
 * riesgo). Genera, publica, recibe, valida y administra
 * señales; la ejecución es SIEMPRE del motor existente
 * (Motor52, Paper) subordinada al administrador de riesgo
 * existente. Dinero real sigue bloqueado
 * (Motor52.EJECUCION_REAL_PERMITIDA = false): copiar una
 * señal nunca crea una orden real. Sin datos inventados:
 * sin fuente real se muestra N/D o PRÓXIMAMENTE en rojo.
 */
enum class ModoSenales70(val titulo: String) {
    SOLO_RECIBIR("Solo recibir señales"),
    RECIBIR_ANALIZAR("Recibir y analizar con IA"),
    COPIAR_MANUAL("Copiar con aprobación manual"),
    COPIAR_AUTO("Copiar automáticamente"),
    GENERAR_INTERNAS("Generar señales internas"),
    GENERAR_DISTRIBUIR("Generar y distribuir automáticamente"),
    GENERAR_EJECUTAR("Generar y ejecutar automáticamente (Paper)"),
    MIXTO("Mixto: internas y externas")
}

enum class EstadoSenal70 {
    BORRADOR, PENDIENTE, APROBADA, RECHAZADA, COPIADA,
    PUBLICADA, CANCELADA, VENCIDA, DUPLICADA, ERROR
}

enum class Origen70 { IA_INTERNA, MANUAL, INTERNA, EXTERNA }
enum class TipoDestino70 { TELEGRAM, WEBHOOK, API_PROPIA }
enum class Filtro70 { TODAS, INTERNAS, EXTERNAS, PENDIENTES,
    APROBADAS, RECHAZADAS, COPIADAS, VENCIDAS, DUPLICADAS }

data class Senal70(
    val id: String,
    var proveedorId: String = "interna",
    var proveedorNombre: String = "Interna",
    var origen: Origen70 = Origen70.MANUAL,
    var mercado: Mercado52 = Mercado52.SPOT,
    var exchange: Exchange52 = Exchange52.BINANCE,
    var simbolo: String = "BTC",
    var par: String = "BTC/USDT",
    var lado: Lado52 = Lado52.LONG,
    var entrada: Double = 0.0,
    var entradaHasta: Double? = null,
    var stopLoss: Double = 0.0,
    var takeProfit1: Double = 0.0,
    var takeProfit2: Double? = null,
    var takeProfit3: Double? = null,
    var temporalidad: String = "1h",
    var apalancamientoSugerido: Int = 1,
    var riesgo: String = "MEDIO",
    var descripcion: String = "",
    var justificacion: String = "",
    var estado: EstadoSenal70 = EstadoSenal70.PENDIENTE,
    var evaluacionIa: String = "",
    var recomendacionIa: String = "",
    var ordenId: String = "",
    var posicionId: String = "",
    var resultadoPaper: Double? = null,
    var comisionPaper: Double = 0.0,
    var deslizamientoPaper: Double = 0.0,
    var destinosEnviados: MutableList<String> = mutableListOf(),
    val creadaEn: Long = System.currentTimeMillis(),
    var venceEn: Long = System.currentTimeMillis() + 4 * 3600_000L
) {
    fun vencida(ahora: Long = System.currentTimeMillis()): Boolean =
        ahora > venceEn && estado != EstadoSenal70.COPIADA
    fun relacionRB(): Double {
        val riesgoDist = abs(entrada - stopLoss)
        if (riesgoDist <= 0) return 0.0
        return abs(takeProfit1 - entrada) / riesgoDist
    }
    fun huella(): String = listOf(proveedorId, simbolo.uppercase(),
        lado.name, "%.6f".format(entrada), "%.6f".format(stopLoss),
        "%.6f".format(takeProfit1)).joinToString("|")
}

data class Proveedor70(
    val id: String, var nombre: String,
    var tipoConexion: String = "MANUAL",
    var activo: Boolean = true,
    var copiaAutomaticaAutorizada: Boolean = false,
    var mercadosAdmitidos: String = "SPOT,FUTUROS,MARGEN",
    var limiteCapital: Double = 1000.0,
    var limiteApalancamiento: Int = 3,
    var limiteRiesgoPct: Double = 1.0,
    var maxSimultaneas: Int = 3
)

data class Destino70(
    val id: String, var nombre: String,
    var tipo: TipoDestino70 = TipoDestino70.WEBHOOK,
    /** URL webhook o chat id de Telegram. El secreto (token
     *  del bot / clave webhook) vive cifrado en
     *  BovedaProveedores con id "senal70-<id>", nunca aquí. */
    var destino: String = "",
    var activo: Boolean = true,
    var ultimoEnvioEn: Long = 0L,
    var ultimoResultado: String = ""
)

data class Evento70(val hora: Long, val tipo: String,
                    val detalle: String, val senalId: String = "")

data class Config70(
    var modo: ModoSenales70 = ModoSenales70.COPIAR_MANUAL,
    var origenInterno: Boolean = true,
    var origenExterno: Boolean = true,
    var generacionIaAutomatica: Boolean = false,
    var distribucionAutomatica: Boolean = false,
    var recepcionAutomatica: Boolean = false,
    var copiaAutomatica: Boolean = false,
    var confirmacionManual: Boolean = true,
    var exchangeDestino: Exchange52 = Exchange52.BINANCE,
    var mercadosAdmitidos: String = "SPOT,FUTUROS,MARGEN",
    var capitalAsignado: Double = 1000.0,
    var tamanoPosicionUsd: Double = 100.0,
    var apalancamientoMaximo: Int = 3,
    var riesgoOperacionPct: Double = 1.0,
    var perdidaMaximaDiariaPct: Double = 3.0,
    var maxSimultaneas: Int = 3,
    var notificaciones: Boolean = true,
    var recepcionPausada: Boolean = false,
    var copiasDetenidas: Boolean = false,
    var ejecucionDesactivada: Boolean = false
)

class EstadoSenales70 {
    var config: Config70 = Config70()
    var senales: MutableList<Senal70> = mutableListOf()
    var proveedores: MutableList<Proveedor70> = mutableListOf(
        Proveedor70("interna", "Interna (IA/manual)", "INTERNA",
            copiaAutomaticaAutorizada = false))
    var destinos: MutableList<Destino70> = mutableListOf()
    var historial: MutableList<Evento70> = mutableListOf()

    fun registrar(tipo: String, detalle: String, senalId: String = "") {
        historial.add(0, Evento70(System.currentTimeMillis(), tipo,
            detalle, senalId))
        while (historial.size > 500) historial.removeAt(historial.lastIndex)
    }
    fun proveedor(id: String): Proveedor70? =
        proveedores.firstOrNull { it.id == id }
    fun refrescarVencidas(ahora: Long = System.currentTimeMillis()) {
        senales.filter { it.vencida(ahora) &&
            it.estado in listOf(EstadoSenal70.PENDIENTE,
                EstadoSenal70.APROBADA, EstadoSenal70.BORRADOR) }
            .forEach { it.estado = EstadoSenal70.VENCIDA
                registrar("VENCIDA", "${it.simbolo} ${it.lado.name}", it.id) }
    }
}

data class Evaluacion70(val recomendacion: String, val texto: String,
                        val evidencias: List<String>,
                        val limitaciones: List<String>)

data class Estadisticas70(
    val operaciones: Int, val conResultado: Int,
    val neto: Double?, val tasaAcierto: Double?,
    val gananciaMedia: Double?, val perdidaMedia: Double?,
    val drawdown: Double?, val comisiones: Double,
    val deslizamientoMedio: Double?
)

object Motor70 {
    val temporalidades = listOf("5m", "15m", "30m", "1h", "4h",
        "1d", "1s", "1mes")
    val apartadosAutoTrading = listOf("PANEL GENERAL",
        "ESTRATEGIAS IA", "EJECUCIÓN AUTOMÁTICA",
        "ENVIAR Y COPIAR SEÑALES", "ADMINISTRADOR DE RIESGO",
        "CONEXIONES DE EXCHANGES", "ESTADÍSTICAS Y RENDIMIENTO",
        "HISTORIAL DE OPERACIONES", "CONFIGURACIÓN")
    val subapartados = listOf("PANEL DE SEÑALES", "ENVIAR SEÑALES",
        "COPIAR SEÑALES", "SEÑALES RECIBIDAS",
        "PROVEEDORES DE SEÑALES", "RENDIMIENTO DE SEÑALES",
        "HISTORIAL DE SEÑALES", "CONFIGURACIÓN DE SEÑALES")

    /** Validación determinista: ninguna señal incompleta o
     *  inválida se publica ni se copia. */
    fun validar(s: Senal70, ahora: Long = System.currentTimeMillis()):
            List<String> {
        val e = mutableListOf<String>()
        if (s.simbolo.isBlank()) e += "Falta el activo"
        if (s.entrada <= 0) e += "Entrada no válida"
        if (s.stopLoss <= 0) e += "Falta Stop Loss válido"
        if (s.takeProfit1 <= 0) e += "Falta Take Profit 1 válido"
        if (s.entrada > 0 && s.stopLoss > 0 && s.takeProfit1 > 0) {
            if (s.lado == Lado52.LONG) {
                if (s.stopLoss >= s.entrada)
                    e += "LONG: el Stop Loss debe ir bajo la entrada"
                if (s.takeProfit1 <= s.entrada)
                    e += "LONG: el Take Profit debe ir sobre la entrada"
                listOfNotNull(s.takeProfit2, s.takeProfit3).forEach {
                    if (it <= s.takeProfit1)
                        e += "LONG: TP2/TP3 deben superar TP1" }
            } else {
                if (s.stopLoss <= s.entrada)
                    e += "SHORT: el Stop Loss debe ir sobre la entrada"
                if (s.takeProfit1 >= s.entrada)
                    e += "SHORT: el Take Profit debe ir bajo la entrada"
                listOfNotNull(s.takeProfit2, s.takeProfit3).forEach {
                    if (it >= s.takeProfit1)
                        e += "SHORT: TP2/TP3 deben ir bajo TP1" }
            }
        }
        s.entradaHasta?.let { if (it <= 0) e += "Rango de entrada no válido" }
        if (s.venceEn <= ahora) e += "Señal vencida"
        if (s.apalancamientoSugerido !in 1..100)
            e += "Apalancamiento sugerido fuera de 1-100"
        if (s.temporalidad.lowercase() !in temporalidades)
            e += "Temporalidad no admitida: ${s.temporalidad}"
        if (s.mercado == Mercado52.FUTUROS && !s.exchange.futuros)
            e += "${s.exchange.titulo} no declara futuros en este conector"
        if (s.mercado == Mercado52.MARGEN && !s.exchange.margen)
            e += "${s.exchange.titulo} no declara margen en este conector"
        if (s.mercado == Mercado52.SPOT && s.lado == Lado52.SHORT)
            e += "Spot no admite SHORT sin margen"
        if (s.apalancamientoSugerido > s.exchange.apalMax &&
            s.mercado != Mercado52.SPOT)
            e += "Apalancamiento supera el máximo declarado de " +
                s.exchange.titulo
        return e
    }

    fun esDuplicada(e: EstadoSenales70, s: Senal70): Boolean =
        e.senales.any { it.id != s.id && it.huella() == s.huella() &&
            it.estado != EstadoSenal70.RECHAZADA &&
            it.estado != EstadoSenal70.CANCELADA }

    /** Alta con normalización ya hecha: valida, marca
     *  duplicadas y registra trazabilidad. */
    fun recibir(e: EstadoSenales70, s: Senal70): Senal70 {
        val errores = validar(s)
        when {
            errores.isNotEmpty() -> {
                s.estado = EstadoSenal70.RECHAZADA
                s.evaluacionIa = errores.joinToString("; ")
                e.registrar("RECHAZADA", errores.joinToString("; "), s.id)
            }
            esDuplicada(e, s) -> {
                s.estado = EstadoSenal70.DUPLICADA
                e.registrar("DUPLICADA", s.huella(), s.id)
            }
            else -> e.registrar(
                if (s.origen == Origen70.EXTERNA) "RECIBIDA" else "CREADA",
                "${s.simbolo} ${s.lado.name} de ${s.proveedorNombre}", s.id)
        }
        e.senales.add(0, s)
        return s
    }

    /** Señal interna desde el motor central existente
     *  (Motor52.senal sobre serie real). Sin serie suficiente
     *  devuelve null: no se inventa oportunidad. */
    fun desdeIaCentral(simbolo: String, serie: List<Double>,
                       precio: Double, exchange: Exchange52,
                       mercado: Mercado52, temporalidad: String = "1h",
                       ahora: Long = System.currentTimeMillis()): Senal70? {
        val base = Motor52.senal(simbolo, serie, precio) ?: return null
        if (base.direccion == "NEUTRAL") return null
        val lado = if (base.direccion == "LONG") Lado52.LONG else Lado52.SHORT
        return Senal70(
            id = "ia70-$ahora-$simbolo", proveedorId = "interna",
            proveedorNombre = "IA central", origen = Origen70.IA_INTERNA,
            mercado = mercado, exchange = exchange, simbolo = simbolo,
            par = "$simbolo/USDT", lado = lado, entrada = base.entrada,
            stopLoss = base.stopLoss, takeProfit1 = base.takeProfit,
            temporalidad = temporalidad,
            descripcion = "Generada por el motor central de IA con serie real",
            justificacion = (base.favorables + base.contrarias)
                .joinToString(" · ") + " · " + base.invalidacion,
            venceEn = ahora + base.caducaMin * 60_000L)
    }

    /** Evaluación IA honesta: coherencia, alineación con la
     *  serie real y distancia al precio. No es probabilidad. */
    fun evaluar(s: Senal70, serie: List<Double>, precio: Double?,
                edadDatoMs: Long? = null): Evaluacion70 {
        val evidencias = mutableListOf<String>()
        val limitaciones = mutableListOf(
            "La evaluación no es probabilidad de beneficio ni certeza")
        val errores = validar(s)
        if (errores.isNotEmpty()) return Evaluacion70("RECHAZAR",
            errores.joinToString("; "), evidencias, limitaciones)
        evidencias += "Relación riesgo/beneficio TP1 " +
            "%.2f".format(s.relacionRB())
        if (s.relacionRB() < 1.0)
            evidencias += "R/B menor que 1: el riesgo supera el objetivo"
        if (precio != null && precio > 0) {
            val dist = abs(precio - s.entrada) / s.entrada * 100
            evidencias += "Precio actual a %.2f %% de la entrada".format(dist)
            if (dist > 5) limitaciones +=
                "La entrada está lejos del precio actual"
        } else limitaciones += "Sin precio real cargado para contrastar"
        edadDatoMs?.let { if (it > 5 * 60_000)
            limitaciones += "Dato de mercado con más de 5 minutos" }
        val base = precio?.let { Motor52.senal(s.simbolo, serie, it) }
        if (base == null) limitaciones +=
            "Serie real insuficiente para el motor central"
        else {
            evidencias += "Motor central: ${base.direccion} · " +
                base.favorables.joinToString(" · ")
            evidencias += "En contra: " + base.contrarias.joinToString(" · ")
        }
        val alineada = base != null &&
            ((base.direccion == "LONG" && s.lado == Lado52.LONG) ||
             (base.direccion == "SHORT" && s.lado == Lado52.SHORT))
        val recomendacion = when {
            s.relacionRB() < 0.8 -> "RECHAZAR"
            alineada && s.relacionRB() >= 1.5 -> "ACEPTAR"
            else -> "REVISAR"
        }
        return Evaluacion70(recomendacion,
            "Recomendación IA: $recomendacion. " +
            evidencias.joinToString(". "), evidencias, limitaciones)
    }

    /** Adaptador de importación externa: JSON o texto libre
     *  tipo "BTC/USDT LONG entrada 100 stop 95 tp 110".
     *  Nunca ejecuta: solo normaliza para validar después. */
    fun normalizarExterna(texto: String, proveedor: Proveedor70,
                          ahora: Long = System.currentTimeMillis()):
            Pair<Senal70?, List<String>> {
        val t = texto.trim()
        if (t.isEmpty()) return null to listOf("Texto vacío")
        if (t.startsWith("{")) {
            return runCatching {
                val j = JSONObject(t)
                val s = Senal70(
                    id = "ext70-$ahora",
                    proveedorId = proveedor.id,
                    proveedorNombre = proveedor.nombre,
                    origen = Origen70.EXTERNA,
                    mercado = runCatching { Mercado52.valueOf(
                        j.optString("mercado", "SPOT").uppercase()) }
                        .getOrDefault(Mercado52.SPOT),
                    exchange = runCatching { Exchange52.valueOf(
                        j.optString("exchange", "BINANCE").uppercase()) }
                        .getOrDefault(Exchange52.BINANCE),
                    simbolo = j.optString("simbolo",
                        j.optString("symbol", "")).uppercase()
                        .substringBefore("/"),
                    par = j.optString("par", j.optString("symbol", "")),
                    lado = if (j.optString("lado",
                            j.optString("side", "LONG")).uppercase()
                            .startsWith("S")) Lado52.SHORT else Lado52.LONG,
                    entrada = j.optDouble("entrada",
                        j.optDouble("entry", 0.0)),
                    stopLoss = j.optDouble("stopLoss",
                        j.optDouble("stop", j.optDouble("sl", 0.0))),
                    takeProfit1 = j.optDouble("takeProfit1",
                        j.optDouble("takeProfit",
                            j.optDouble("tp", j.optDouble("tp1", 0.0)))),
                    takeProfit2 = if (j.has("tp2")) j.optDouble("tp2")
                        else null,
                    takeProfit3 = if (j.has("tp3")) j.optDouble("tp3")
                        else null,
                    temporalidad = j.optString("temporalidad",
                        j.optString("timeframe", "1h")),
                    apalancamientoSugerido = j.optInt("apalancamiento",
                        j.optInt("leverage", 1)),
                    descripcion = j.optString("descripcion", ""),
                    venceEn = j.optLong("venceEn", ahora + 4 * 3600_000L))
                if (s.par.isBlank()) s.par = "${s.simbolo}/USDT"
                s to validar(s, ahora)
            }.getOrElse { null to listOf("JSON no válido: ${it.message}") }
        }
        fun numero(patrones: List<String>): Double? {
            for (p in patrones) {
                val m = Regex("(?i)$p\\D{0,12}([0-9]+(?:[.,][0-9]+)?)")
                    .find(t) ?: continue
                return m.groupValues[1].replace(",", ".").toDoubleOrNull()
            }
            return null
        }
        val simbolo = Regex("(?i)\\b([A-Z]{2,10})\\s*/\\s*(USDT|USD|MXN)\\b")
            .find(t)?.groupValues?.get(1)?.uppercase()
            ?: Regex("(?i)\\b(BTC|ETH|XRP|XLM|HBAR|SOL|NVDA|ORO|NASDAQ)\\b")
                .find(t)?.groupValues?.get(1)?.uppercase() ?: ""
        val lado = if (Regex("(?i)\\b(SHORT|VENTA|CORTO|SELL)\\b")
                .containsMatchIn(t)) Lado52.SHORT else Lado52.LONG
        val s = Senal70(id = "ext70-$ahora", proveedorId = proveedor.id,
            proveedorNombre = proveedor.nombre, origen = Origen70.EXTERNA,
            simbolo = simbolo, par = if (simbolo.isBlank()) ""
                else "$simbolo/USDT", lado = lado,
            entrada = numero(listOf("entrada", "entry", "precio")) ?: 0.0,
            stopLoss = numero(listOf("stop\\s*loss", "stop", "sl")) ?: 0.0,
            takeProfit1 = numero(listOf("take\\s*profit\\s*1",
                "take\\s*profit", "objetivo", "tp1", "tp")) ?: 0.0,
            descripcion = t.take(300), venceEn = ahora + 4 * 3600_000L)
        return s to validar(s, ahora)
    }

    fun montoCopia(cfg: Config70, prov: Proveedor70?, s: Senal70): Double {
        val capital = minOf(cfg.capitalAsignado,
            prov?.limiteCapital ?: cfg.capitalAsignado)
        val riesgoPct = minOf(cfg.riesgoOperacionPct,
            prov?.limiteRiesgoPct ?: cfg.riesgoOperacionPct)
        val dist = if (s.entrada > 0) abs(s.entrada - s.stopLoss) / s.entrada
            else 0.0
        val porRiesgo = if (dist > 0) capital * riesgoPct / 100 / dist
            else cfg.tamanoPosicionUsd
        return minOf(cfg.tamanoPosicionUsd, capital, porRiesgo)
            .coerceAtLeast(0.0)
    }

    /**
     * Copia una señal al motor de ejecución EXISTENTE
     * (Paper). Controles deterministas que la IA no puede
     * anular: emergencia, modo, proveedor autorizado/activo,
     * límites del proveedor, vencimiento, duplicada y el
     * administrador de riesgo de Motor52. Devuelve el motivo
     * legible; nunca dinero real.
     */
    fun copiar(e70: EstadoSenales70, trading: EstadoTrading52, s: Senal70,
               precioReal: Double?, automatica: Boolean,
               ahora: Long = System.currentTimeMillis()): String {
        fun bloquear(motivo: String): String {
            e70.registrar("COPIA BLOQUEADA", motivo, s.id); return motivo
        }
        if (e70.config.copiasDetenidas || e70.config.ejecucionDesactivada)
            return bloquear("Emergencia activa: copias/ejecución detenidas")
        if (automatica && e70.config.modo !in listOf(
                ModoSenales70.COPIAR_AUTO, ModoSenales70.GENERAR_EJECUTAR,
                ModoSenales70.MIXTO) && !e70.config.copiaAutomatica)
            return bloquear("El modo ${e70.config.modo.titulo} no copia solo")
        if (s.vencida(ahora)) {
            s.estado = EstadoSenal70.VENCIDA
            return bloquear("Señal vencida: no se ejecuta")
        }
        val errores = validar(s, ahora)
        if (errores.isNotEmpty()) return bloquear(errores.joinToString("; "))
        if (s.estado == EstadoSenal70.COPIADA && s.ordenId.isNotBlank())
            return bloquear("Ya copiada (idempotencia): orden ${s.ordenId}")
        val prov = e70.proveedor(s.proveedorId)
        if (s.origen == Origen70.EXTERNA) {
            if (prov == null || !prov.activo)
                return bloquear("Proveedor no autorizado o desactivado")
            if (automatica && !prov.copiaAutomaticaAutorizada)
                return bloquear("Proveedor sin copia automática autorizada")
            if (s.mercado.name !in prov.mercadosAdmitidos.split(","))
                return bloquear("Mercado no admitido para este proveedor")
            val activasProv = e70.senales.count {
                it.proveedorId == prov.id &&
                it.estado == EstadoSenal70.COPIADA &&
                it.resultadoPaper == null }
            if (activasProv >= prov.maxSimultaneas)
                return bloquear("Límite de simultáneas del proveedor")
        }
        if (s.mercado.name !in e70.config.mercadosAdmitidos.split(","))
            return bloquear("Mercado no admitido en tu configuración")
        val precio = precioReal ?: return bloquear(
            "SIN DATO: espera el precio real de ${s.simbolo}")
        // El motor existente manda: se le pasa el contexto de
        // la señal y su riesgo puede rechazarlo todo.
        trading.simbolo = s.simbolo; trading.exchange = s.exchange
        trading.mercado = s.mercado
        val apalProv = prov?.limiteApalancamiento ?: Int.MAX_VALUE
        val apalPermitido = minOf(e70.config.apalancamientoMaximo,
            apalProv, s.apalancamientoSugerido, trading.limiteApalGlobal)
        if (s.mercado != Mercado52.SPOT && apalPermitido >= 1) {
            trading.apalActivo = apalPermitido > 1
            trading.apalancamiento = max(1, apalPermitido)
        }
        val monto = montoCopia(e70.config, prov, s)
        if (monto <= 0) return bloquear("Tamaño de posición cero por límites")
        val orden = Motor52.ejecutarPaper(trading, s.lado,
            TipoOrden52.MARKET, precio, monto, s.stopLoss,
            s.takeProfit1, "senal70-${s.id}")
        s.ordenId = orden.id
        s.comisionPaper = orden.comision
        s.deslizamientoPaper = orden.deslizamientoPct
        return if (orden.estado == EstadoOrden52.RECHAZADA) {
            e70.registrar("RECHAZO RIESGO", orden.motivo, s.id)
            "Rechazada por riesgo: ${orden.motivo}"
        } else {
            s.estado = EstadoSenal70.COPIADA
            s.posicionId = trading.posiciones.firstOrNull {
                it.id == "pos-${orden.id}" }?.id ?: ""
            e70.registrar("COPIADA PAPER",
                "${s.simbolo} ${s.lado.name} orden ${orden.id} " +
                "(${orden.estado.name}); dinero real bloqueado", s.id)
            "Copiada en Paper: ${orden.estado.name}. ${orden.motivo}"
        }
    }

    /** Botón de emergencia: pausa recepción, detiene copias
     *  y ejecución y cancela pendientes de señales. NO cierra
     *  posiciones: eso es acción separada y confirmada. */
    fun emergencia(e70: EstadoSenales70, trading: EstadoTrading52): String {
        e70.config.recepcionPausada = true
        e70.config.copiasDetenidas = true
        e70.config.ejecucionDesactivada = true
        var canceladas = 0
        e70.senales.filter { it.estado == EstadoSenal70.COPIADA }
            .forEach { s ->
                trading.ordenes.firstOrNull { it.id == s.ordenId &&
                    it.estado == EstadoOrden52.PENDIENTE }?.let {
                    if (Motor52.cancelarOrden(trading, it.id)) canceladas++ }
            }
        e70.registrar("EMERGENCIA",
            "Recepción/copias/ejecución detenidas; $canceladas " +
            "pendientes canceladas; posiciones abiertas intactas " +
            "(${trading.posiciones.size})")
        return "Emergencia activa. Posiciones abiertas sin cerrar: " +
            "${trading.posiciones.size}"
    }

    fun estadisticas(senales: List<Senal70>): Estadisticas70 {
        val con = senales.filter { it.resultadoPaper != null }
        val resultados = con.map { it.resultadoPaper!! }
        val gan = resultados.filter { it > 0 }
        val per = resultados.filter { it < 0 }
        var acum = 0.0; var pico = 0.0; var dd = 0.0
        resultados.reversed().forEach { acum += it
            pico = max(pico, acum); dd = max(dd, pico - acum) }
        return Estadisticas70(
            operaciones = senales.count {
                it.estado == EstadoSenal70.COPIADA },
            conResultado = con.size,
            neto = if (con.isEmpty()) null else resultados.sum(),
            tasaAcierto = if (con.isEmpty()) null
                else gan.size * 100.0 / con.size,
            gananciaMedia = if (gan.isEmpty()) null else gan.average(),
            perdidaMedia = if (per.isEmpty()) null else per.average(),
            drawdown = if (con.isEmpty()) null else dd,
            comisiones = senales.sumOf { it.comisionPaper },
            deslizamientoMedio = senales.filter {
                it.estado == EstadoSenal70.COPIADA }
                .takeIf { it.isNotEmpty() }
                ?.map { it.deslizamientoPaper }?.average())
    }

    fun textoDistribucion(s: Senal70): String =
        "SEÑAL ${s.par} ${s.lado.name}\n" +
        "Entrada: ${s.entrada}\nStop Loss: ${s.stopLoss}\n" +
        "Take Profit 1: ${s.takeProfit1}" +
        (s.takeProfit2?.let { "\nTake Profit 2: $it" } ?: "") +
        (s.takeProfit3?.let { "\nTake Profit 3: $it" } ?: "") +
        "\nTemporalidad: ${s.temporalidad} · Mercado: ${s.mercado.name}" +
        " · Exchange: ${s.exchange.titulo}\n" +
        "Riesgo: ${s.riesgo} · R/B: ${"%.2f".format(s.relacionRB())}\n" +
        (if (s.descripcion.isNotBlank()) s.descripcion + "\n" else "") +
        "Hipótesis con evidencias, no recomendación ni certeza. " +
        "Id: ${s.id}"

    fun jsonDistribucion(s: Senal70): JSONObject = JSONObject().apply {
        put("id", s.id); put("simbolo", s.simbolo); put("par", s.par)
        put("lado", s.lado.name); put("mercado", s.mercado.name)
        put("exchange", s.exchange.name); put("entrada", s.entrada)
        put("stopLoss", s.stopLoss); put("takeProfit1", s.takeProfit1)
        s.takeProfit2?.let { put("takeProfit2", it) }
        s.takeProfit3?.let { put("takeProfit3", it) }
        put("temporalidad", s.temporalidad)
        put("apalancamientoSugerido", s.apalancamientoSugerido)
        put("riesgo", s.riesgo); put("descripcion", s.descripcion)
        put("creadaEn", s.creadaEn); put("venceEn", s.venceEn)
        put("aviso", "Hipótesis, no recomendación ni certeza")
    }
}

/** Persistencia local con la infraestructura existente de
 *  Auto Trading (JSON local). Secretos de destinos cifrados
 *  aparte en BovedaProveedores (AES-256-GCM + Keystore). */
object AlmacenSenales {
    private const val PREFS = "senales70"
    private const val CLAVE = "estado_json"

    fun cargar(ctx: Context): EstadoSenales70 {
        val texto = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(CLAVE, null) ?: return EstadoSenales70()
        return runCatching { desdeJson(JSONObject(texto)) }
            .getOrElse { EstadoSenales70() }
    }
    fun guardar(ctx: Context, e: EstadoSenales70) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(CLAVE, aJson(e).toString()).apply()
    }
    fun aJson(e: EstadoSenales70): JSONObject = JSONObject().apply {
        put("config", JSONObject().apply {
            val c = e.config
            put("modo", c.modo.name); put("origenInterno", c.origenInterno)
            put("origenExterno", c.origenExterno)
            put("genIa", c.generacionIaAutomatica)
            put("distAuto", c.distribucionAutomatica)
            put("recepAuto", c.recepcionAutomatica)
            put("copiaAuto", c.copiaAutomatica)
            put("confirmacion", c.confirmacionManual)
            put("exchangeDestino", c.exchangeDestino.name)
            put("mercados", c.mercadosAdmitidos)
            put("capital", c.capitalAsignado)
            put("tamano", c.tamanoPosicionUsd)
            put("apalMax", c.apalancamientoMaximo)
            put("riesgoPct", c.riesgoOperacionPct)
            put("perdidaDia", c.perdidaMaximaDiariaPct)
            put("maxSim", c.maxSimultaneas)
            put("notificaciones", c.notificaciones)
            put("recepPausada", c.recepcionPausada)
            put("copiasDetenidas", c.copiasDetenidas)
            put("ejecucionOff", c.ejecucionDesactivada)
        })
        put("senales", JSONArray(e.senales.take(300).map { s ->
            JSONObject().apply {
                put("id", s.id); put("prov", s.proveedorId)
                put("provNombre", s.proveedorNombre)
                put("origen", s.origen.name); put("mercado", s.mercado.name)
                put("exchange", s.exchange.name); put("simbolo", s.simbolo)
                put("par", s.par); put("lado", s.lado.name)
                put("entrada", s.entrada)
                s.entradaHasta?.let { put("entradaHasta", it) }
                put("stop", s.stopLoss); put("tp1", s.takeProfit1)
                s.takeProfit2?.let { put("tp2", it) }
                s.takeProfit3?.let { put("tp3", it) }
                put("temporalidad", s.temporalidad)
                put("apal", s.apalancamientoSugerido)
                put("riesgo", s.riesgo); put("descripcion", s.descripcion)
                put("justificacion", s.justificacion)
                put("estado", s.estado.name)
                put("evalIa", s.evaluacionIa)
                put("recoIa", s.recomendacionIa)
                put("ordenId", s.ordenId); put("posicionId", s.posicionId)
                s.resultadoPaper?.let { put("resultado", it) }
                put("comision", s.comisionPaper)
                put("deslizamiento", s.deslizamientoPaper)
                put("destinos", JSONArray(s.destinosEnviados))
                put("creada", s.creadaEn); put("vence", s.venceEn)
            } }))
        put("proveedores", JSONArray(e.proveedores.map { p ->
            JSONObject().apply {
                put("id", p.id); put("nombre", p.nombre)
                put("tipo", p.tipoConexion); put("activo", p.activo)
                put("copiaAuto", p.copiaAutomaticaAutorizada)
                put("mercados", p.mercadosAdmitidos)
                put("limCapital", p.limiteCapital)
                put("limApal", p.limiteApalancamiento)
                put("limRiesgo", p.limiteRiesgoPct)
                put("maxSim", p.maxSimultaneas)
            } }))
        put("destinos", JSONArray(e.destinos.map { d ->
            JSONObject().apply {
                put("id", d.id); put("nombre", d.nombre)
                put("tipo", d.tipo.name); put("destino", d.destino)
                put("activo", d.activo); put("ultimoEnvio", d.ultimoEnvioEn)
                put("ultimoResultado", d.ultimoResultado)
            } }))
        put("historial", JSONArray(e.historial.take(500).map { h ->
            JSONObject().apply { put("hora", h.hora); put("tipo", h.tipo)
                put("detalle", h.detalle); put("senalId", h.senalId) } }))
    }
    private fun desdeJson(j: JSONObject): EstadoSenales70 {
        val e = EstadoSenales70()
        j.optJSONObject("config")?.let { c ->
            e.config = Config70(
                modo = enum70(c.optString("modo"),
                    ModoSenales70.COPIAR_MANUAL),
                origenInterno = c.optBoolean("origenInterno", true),
                origenExterno = c.optBoolean("origenExterno", true),
                generacionIaAutomatica = c.optBoolean("genIa"),
                distribucionAutomatica = c.optBoolean("distAuto"),
                recepcionAutomatica = c.optBoolean("recepAuto"),
                copiaAutomatica = c.optBoolean("copiaAuto"),
                confirmacionManual = c.optBoolean("confirmacion", true),
                exchangeDestino = enum70(c.optString("exchangeDestino"),
                    Exchange52.BINANCE),
                mercadosAdmitidos = c.optString("mercados",
                    "SPOT,FUTUROS,MARGEN"),
                capitalAsignado = c.optDouble("capital", 1000.0),
                tamanoPosicionUsd = c.optDouble("tamano", 100.0),
                apalancamientoMaximo = c.optInt("apalMax", 3),
                riesgoOperacionPct = c.optDouble("riesgoPct", 1.0),
                perdidaMaximaDiariaPct = c.optDouble("perdidaDia", 3.0),
                maxSimultaneas = c.optInt("maxSim", 3),
                notificaciones = c.optBoolean("notificaciones", true),
                recepcionPausada = c.optBoolean("recepPausada"),
                copiasDetenidas = c.optBoolean("copiasDetenidas"),
                ejecucionDesactivada = c.optBoolean("ejecucionOff"))
        }
        j.optJSONArray("senales")?.let { arr ->
            e.senales = MutableList(arr.length()) { i ->
                val s = arr.getJSONObject(i)
                Senal70(s.optString("id"), s.optString("prov", "interna"),
                    s.optString("provNombre", "Interna"),
                    enum70(s.optString("origen"), Origen70.MANUAL),
                    enum70(s.optString("mercado"), Mercado52.SPOT),
                    enum70(s.optString("exchange"), Exchange52.BINANCE),
                    s.optString("simbolo"), s.optString("par"),
                    enum70(s.optString("lado"), Lado52.LONG),
                    s.optDouble("entrada"),
                    if (s.has("entradaHasta")) s.optDouble("entradaHasta")
                        else null,
                    s.optDouble("stop"), s.optDouble("tp1"),
                    if (s.has("tp2")) s.optDouble("tp2") else null,
                    if (s.has("tp3")) s.optDouble("tp3") else null,
                    s.optString("temporalidad", "1h"), s.optInt("apal", 1),
                    s.optString("riesgo", "MEDIO"),
                    s.optString("descripcion"), s.optString("justificacion"),
                    enum70(s.optString("estado"), EstadoSenal70.PENDIENTE),
                    s.optString("evalIa"), s.optString("recoIa"),
                    s.optString("ordenId"), s.optString("posicionId"),
                    if (s.has("resultado")) s.optDouble("resultado")
                        else null,
                    s.optDouble("comision"), s.optDouble("deslizamiento"),
                    s.optJSONArray("destinos")?.let { d ->
                        MutableList(d.length()) { d.optString(it) } }
                        ?: mutableListOf(),
                    s.optLong("creada"), s.optLong("vence"))
            } }
        j.optJSONArray("proveedores")?.let { arr ->
            if (arr.length() > 0) e.proveedores =
                MutableList(arr.length()) { i ->
                    val p = arr.getJSONObject(i)
                    Proveedor70(p.optString("id"), p.optString("nombre"),
                        p.optString("tipo", "MANUAL"),
                        p.optBoolean("activo", true),
                        p.optBoolean("copiaAuto"),
                        p.optString("mercados", "SPOT,FUTUROS,MARGEN"),
                        p.optDouble("limCapital", 1000.0),
                        p.optInt("limApal", 3),
                        p.optDouble("limRiesgo", 1.0),
                        p.optInt("maxSim", 3)) } }
        j.optJSONArray("destinos")?.let { arr ->
            e.destinos = MutableList(arr.length()) { i ->
                val d = arr.getJSONObject(i)
                Destino70(d.optString("id"), d.optString("nombre"),
                    enum70(d.optString("tipo"), TipoDestino70.WEBHOOK),
                    d.optString("destino"), d.optBoolean("activo", true),
                    d.optLong("ultimoEnvio"), d.optString("ultimoResultado"))
            } }
        j.optJSONArray("historial")?.let { arr ->
            e.historial = MutableList(arr.length()) { i ->
                val h = arr.getJSONObject(i)
                Evento70(h.optLong("hora"), h.optString("tipo"),
                    h.optString("detalle"), h.optString("senalId")) } }
        return e
    }
    private inline fun <reified T : Enum<T>> enum70(
            nombre: String, defecto: T): T =
        runCatching { enumValueOf<T>(nombre) }.getOrDefault(defecto)
}

/** Distribución real: Telegram Bot API, webhook HTTPS y API
 *  propia (backend). Sin destino/secretos configurados no se
 *  simula ningún envío: se devuelve el motivo exacto. */
object Red70 {
    fun enviar(ctx: Context, baseBackend: String, d: Destino70,
               s: Senal70): Pair<Int, String> {
        if (!d.activo) return 0 to "Destino desactivado"
        val secreto = BovedaProveedores.leer(ctx, "senal70-${d.id}")
        return when (d.tipo) {
            TipoDestino70.TELEGRAM -> {
                if (secreto.isNullOrBlank() || d.destino.isBlank())
                    return 0 to "PRÓXIMAMENTE: falta token del bot " +
                        "(cifrado) o chat id de Telegram"
                postJson("https://api.telegram.org/bot$secreto/sendMessage",
                    JSONObject().put("chat_id", d.destino)
                        .put("text", Motor70.textoDistribucion(s)), null)
            }
            TipoDestino70.WEBHOOK -> {
                if (!d.destino.startsWith("https://"))
                    return 0 to "El webhook debe ser HTTPS"
                postJson(d.destino, Motor70.jsonDistribucion(s), secreto)
            }
            TipoDestino70.API_PROPIA -> {
                // API propia del backend: crear validado e
                // idempotente; el proveedor debe existir y
                // estar autorizado en el servidor, si no el
                // backend lo rechaza y se muestra el motivo.
                val cuerpo = Motor70.jsonDistribucion(s).apply {
                    put("clave_idempotencia", "senal70-${s.id}-${d.id}")
                    put("proveedor_id", s.proveedorId)
                    put("direccion", s.lado.name)
                    put("mercado", s.mercado.name.lowercase())
                    put("exchange", s.exchange.name.lowercase())
                    put("apalancamiento",
                        s.apalancamientoSugerido.coerceIn(1, 20))
                    put("stop_loss", s.stopLoss)
                    put("take_profits", JSONArray(listOfNotNull(
                        s.takeProfit1, s.takeProfit2, s.takeProfit3)))
                    put("vigencia_minutos", ((s.venceEn -
                        System.currentTimeMillis()) / 60000)
                        .coerceIn(1, 43200))
                }
                RedTrading52.backend(ctx, baseBackend,
                    "/api/v1/trading/signals/crear", "POST", cuerpo)
            }
        }
    }
    private fun postJson(url: String, cuerpo: JSONObject,
                         secreto: String?): Pair<Int, String> = try {
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 8000; con.readTimeout = 20000
        con.requestMethod = "POST"; con.doOutput = true
        con.setRequestProperty("Content-Type", "application/json")
        con.setRequestProperty("Accept", "application/json")
        if (!secreto.isNullOrBlank())
            con.setRequestProperty("X-Senal-Secreto", secreto)
        con.outputStream.use { it.write(cuerpo.toString()
            .toByteArray(Charsets.UTF_8)) }
        val codigo = con.responseCode
        val texto = (if (codigo in 200..299) con.inputStream
                     else con.errorStream)?.bufferedReader()?.readText() ?: ""
        codigo to texto.take(500)
    } catch (ex: Exception) {
        0 to "Sin conexión: ${ex.message ?: ex.javaClass.simpleName}"
    }
}

/** Fase 70, repetidos en Señales: SECCIONES (043) ya está en
 *  el centro de la barra inferior y MARCA Y BOTONES EXTRA
 *  (048) pasa al apartado Ajustes. Ninguna función se
 *  elimina: 043 se abre desde la barra y 048 desde Ajustes. */
object EnviarCopiarSenalesCore {
    val repetidasEnSenales70 = setOf("043", "048")
    fun mostrarEnSubmenu70(apartadoNumero: String,
                           funcionNumero: String): Boolean =
        !(apartadoNumero == "005" && funcionNumero in repetidasEnSenales70)
}
