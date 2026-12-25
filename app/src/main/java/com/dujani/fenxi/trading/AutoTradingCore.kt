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
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Fase 52 — AUTO TRADING integral.
 *
 * Paper Trading funciona en el teléfono con precios reales ya
 * cargados por la app. El trading real queda BLOQUEADO: sin
 * backend desplegado, credenciales validadas en servidor y
 * autorización expresa por exchange/modalidad no se envía
 * ninguna orden real. Nada de balances ni ejecuciones fingidas.
 */
enum class Exchange52(val titulo: String, val passphrase: Boolean,
                      val spot: Boolean, val futuros: Boolean,
                      val margen: Boolean, val apalMax: Int,
                      val docs: String) {
    BINANCE("Binance", false, true, true, true, 20,
        "https://developers.binance.com/docs"),
    BITGET("Bitget", true, true, true, true, 20,
        "https://www.bitget.com/api-doc/common/intro"),
    BYBIT("Bybit", false, true, true, true, 20,
        "https://bybit-exchange.github.io/docs/v5/intro"),
    BITSO("Bitso", false, true, false, false, 1,
        "https://docs.bitso.com")
}

enum class Mercado52 { SPOT, FUTUROS, MARGEN }
enum class Modo52 { MANUAL, SEMIAUTOMATICO, AUTOMATICO }
enum class Lado52 { LONG, SHORT }
enum class TipoOrden52 { MARKET, LIMIT, STOP_LOSS, TAKE_PROFIT,
    STOP_LIMIT, TRAILING_STOP, OCO }
enum class EstadoOrden52 { PENDIENTE, EJECUTADA, PARCIAL, CANCELADA, RECHAZADA }
enum class PoliticaKill52 { PROTEGER, CERRAR, MANUAL }

data class Riesgo52(
    var capitalTotal: Double = 10000.0,
    var riesgoOperacionPct: Double = 1.0,
    var perdidaDiariaPct: Double = 3.0,
    var perdidaSemanalPct: Double = 6.0,
    var perdidaMensualPct: Double = 10.0,
    var drawdownMaxPct: Double = 15.0,
    var maxSimultaneas: Int = 5,
    var maxPerdedorasSeguidas: Int = 3,
    var exposicionMaxPct: Double = 50.0,
    var perfil: String = "CONSERVADOR",
    // Fase 150: limites del ticket editables por Dujani
    // con valores por defecto declarados; el presupuesto
    // reusa capitalTotal y la perdida maxima reusa
    // riesgoOperacionPct, sin duplicar ajustes.
    var topePosicionPct: Double = 25.0,
    var ordenMaximaPct: Double = 20.0,
    var colchonCajaPct: Double = 10.0,
    var montoMinimoUtilUsd: Double = 25.0,
    // Fase 154: reglas de riesgo que faltan, editables
    // con defectos declarados (Riesgo154).
    var maxOperacionesDia154: Int = 5,
    var ventanaActiva154: Boolean = false,
    var ventanaInicio154: String = "09:35",
    var ventanaFin154: String = "15:30",
    var calendarioActiva154: Boolean = true,
    var bloqueados154: String = "",
    var recompensaRiesgoMin154: Double = 1.0,
    var guardaPdtActiva154: Boolean = true
)

data class Estrategia52(
    val id: String, var nombre: String, var descripcion: String,
    var activa: Boolean = false, var pausada: Boolean = false,
    var mercado: Mercado52 = Mercado52.SPOT,
    var temporalidad: String = "1h", var apalMax: Int = 3,
    var capitalAsignado: Double = 1000.0, var riesgoPct: Double = 1.0,
    var stopPct: Double = 2.0, var takePct: Double = 4.0,
    var ejecuciones: Int = 0, var resultado: Double = 0.0
)

data class Posicion52(
    val id: String, val exchange: Exchange52, val mercado: Mercado52,
    val simbolo: String, val lado: Lado52, val precioEntrada: Double,
    var cantidad: Double, var montoUsd: Double, val apalancamiento: Int,
    var stopLoss: Double?, var takeProfit: Double?,
    var trailingPct: Double? = null, var mejorPrecio: Double = precioEntrada,
    val abiertaEn: Long = System.currentTimeMillis(), val paper: Boolean = true
) {
    fun pnl(precio: Double): Double {
        val dir = if (lado == Lado52.LONG) 1.0 else -1.0
        return cantidad * (precio - precioEntrada) * dir
    }
    fun precioLiquidacion(): Double? {
        if (apalancamiento <= 1) return null
        val margen = 1.0 / apalancamiento
        return if (lado == Lado52.LONG) precioEntrada * (1 - margen * 0.9)
               else precioEntrada * (1 + margen * 0.9)
    }
}

data class Orden52(
    val id: String, val clientOrderId: String, val exchange: Exchange52,
    val mercado: Mercado52, val simbolo: String, val lado: Lado52,
    val tipo: TipoOrden52, var estado: EstadoOrden52,
    val precioReferencia: Double, var precioEjecucion: Double? = null,
    val montoUsd: Double, var ejecutadoUsd: Double = 0.0,
    var comision: Double = 0.0, var deslizamientoPct: Double = 0.0,
    var stopLoss: Double? = null, var takeProfit: Double? = null,
    var motivo: String = "", val creadaEn: Long = System.currentTimeMillis(),
    val paper: Boolean = true
)

data class Evento52(val hora: Long, val tipo: String, val detalle: String)

data class Senal52(
    val simbolo: String, val direccion: String, val precio: Double,
    val entrada: Double, val stopLoss: Double, val takeProfit: Double,
    val confianza: Int, val riesgoBeneficio: Double,
    val favorables: List<String>, val contrarias: List<String>,
    val invalidacion: String, val caducaMin: Int = 60
)

data class Backtest52(
    val operaciones: Int, val winRate: Double, val profitFactor: Double,
    val expectativa: Double, val beneficioNeto: Double,
    val drawdownMax: Double, val ratioRiesgoBeneficio: Double,
    val nota: String
)

class EstadoTrading52 {
    var modo: Modo52 = Modo52.MANUAL
    var mercado: Mercado52 = Mercado52.SPOT
    var exchange: Exchange52 = Exchange52.BINANCE
    var simbolo: String = "BTC"
    var corriendo: Boolean = false
    var pausado: Boolean = false
    var killSwitch: Boolean = false
    var politicaKill: PoliticaKill52 = PoliticaKill52.PROTEGER
    var paperActivo: Boolean = true
    var capitalVirtual: Double = 10000.0
    var disponible: Double = 10000.0
    var realizado: Double = 0.0
    var comisiones: Double = 0.0
    var apalancamiento: Int = 1
    var apalActivo: Boolean = false
    var limiteApalGlobal: Int = 3
    var margenTipo: String = "ISOLATED"
    var infraReal: Boolean = false
    var realAutorizado: Boolean = false
    var riesgo: Riesgo52 = Riesgo52()
    var estrategias: MutableList<Estrategia52> = estrategiasBase52()
    var posiciones: MutableList<Posicion52> = mutableListOf()
    var ordenes: MutableList<Orden52> = mutableListOf()
    var resultados: MutableList<Double> = mutableListOf()
    var auditoria: MutableList<Evento52> = mutableListOf()
    // Fase 150: tickets con el si expreso guardado por
    // cada orden en papel confirmada.
    var tickets150: MutableList<TicketGuardado150> =
        mutableListOf()
    // Fase 154: cierres paper para la guarda day trader.
    var cierres154: MutableList<CierrePaper154> =
        mutableListOf()
    var perdidaHoy: Double = 0.0

    fun registrar(tipo: String, detalle: String) {
        auditoria.add(0, Evento52(System.currentTimeMillis(), tipo, detalle))
        while (auditoria.size > 200) auditoria.removeAt(auditoria.lastIndex)
    }
    fun exposicion(): Double = posiciones.sumOf { it.montoUsd }
    fun margenUsado(): Double = posiciones.sumOf {
        it.montoUsd / max(1, it.apalancamiento) }
    fun pnlNoRealizado(precios: Map<String, Double>): Double =
        posiciones.sumOf { p -> precios[p.simbolo]?.let { p.pnl(it) } ?: 0.0 }
}

fun estrategiasBase52(): MutableList<Estrategia52> = mutableListOf(
    Estrategia52("tendencia", "Seguimiento de tendencias",
        "Medias móviles y estructura de máximos/mínimos"),
    Estrategia52("ruptura", "Rupturas", "Salida de rango con volumen"),
    Estrategia52("reversion", "Reversión a la media",
        "Desviación frente a media con confirmación"),
    Estrategia52("momentum", "Momentum", "Impulso y aceleración del precio"),
    Estrategia52("scalping", "Scalping", "Temporalidades cortas, riesgo mínimo"),
    Estrategia52("swing", "Swing Trading", "Movimientos de días con tendencia"),
    Estrategia52("volatilidad", "Volatilidad", "Expansión/contracción de rango"),
    Estrategia52("macro", "Eventos macroeconómicos",
        "Calendario y declaraciones verificadas"),
    Estrategia52("flujos", "Flujos de capital", "ETF, exchanges y liquidez"),
    Estrategia52("ballenas", "Movimientos de ballenas",
        "Grandes transferencias etiquetadas con honestidad"),
    Estrategia52("ia-hibrida", "Híbrida IA",
        "Evidencias de los motores de la app; el riesgo manda")
)

object Motor52 {
    /** El dinero real nunca se ejecuta desde esta fase sin
     *  backend desplegado + claves validadas + autorización. */
    const val EJECUCION_REAL_PERMITIDA = false
    const val COMISION_PAPER = 0.001

    fun apalEfectivo(e: EstadoTrading52, estrategia: Estrategia52? = null): Int {
        if (!e.apalActivo || e.mercado == Mercado52.SPOT) return 1
        return minOf(e.apalancamiento, e.limiteApalGlobal,
            e.exchange.apalMax, estrategia?.apalMax ?: Int.MAX_VALUE)
            .coerceAtLeast(1)
    }

    fun motivosRiesgo(e: EstadoTrading52, montoUsd: Double, precio: Double,
                      stopLoss: Double?, edadDatoMs: Long,
                      liquidezUsd: Double?,
                      objetivo154: Double? = null,
                      simbolo154: String = e.simbolo,
                      categoria154: Categoria? = null,
                      ahora154: Long =
                          System.currentTimeMillis()):
            List<String> {
        val m = mutableListOf<String>()
        if (e.killSwitch) m += "Kill Switch activo"
        if (!e.corriendo || e.pausado) m += "Trading detenido o pausado"
        if (precio <= 0) m += "Precio no válido"
        if (montoUsd <= 0) m += "Monto no válido"
        if (edadDatoMs > 5 * 60_000) m += "Datos obsoletos"
        val apal = apalEfectivo(e)
        if (apal > 1 && stopLoss == null)
            m += "Stop-Loss obligatorio con apalancamiento"
        val margen = montoUsd / apal
        if (margen > e.disponible) m += "Saldo/margen insuficiente"
        val riesgoUsd = if (stopLoss != null && precio > 0)
            montoUsd * abs(precio - stopLoss) / precio else montoUsd * 0.02
        if (riesgoUsd > e.riesgo.capitalTotal * e.riesgo.riesgoOperacionPct / 100)
            m += "Supera el riesgo máximo por operación"
        if (e.posiciones.size >= e.riesgo.maxSimultaneas)
            m += "Máximo de operaciones simultáneas"
        if (e.exposicion() + montoUsd >
            e.riesgo.capitalTotal * e.riesgo.exposicionMaxPct / 100)
            m += "Supera la exposición máxima"
        if (e.perdidaHoy >= e.riesgo.capitalTotal * e.riesgo.perdidaDiariaPct / 100)
            m += "Límite de pérdida diaria alcanzado"
        val seguidas = e.resultados.takeLastWhile { it < 0 }.size
        if (seguidas >= e.riesgo.maxPerdedorasSeguidas)
            m += "Máximo de perdedoras consecutivas"
        if (liquidezUsd != null && liquidezUsd > 0 && montoUsd > liquidezUsd * 0.25)
            m += "Liquidez insuficiente para el tamaño"
        if (e.mercado == Mercado52.FUTUROS && !e.exchange.futuros)
            m += "${e.exchange.titulo} no declara futuros en este conector"
        if (e.mercado == Mercado52.MARGEN && !e.exchange.margen)
            m += "${e.exchange.titulo} no declara margen en este conector"
        // Fase 154: reglas concretas que faltan, con el
        // motivo escrito; la IA y los algoritmos solo
        // explican, nunca convierten BLOQUEA en PASA.
        val categoria = categoria154 ?: ACTIVOS
            .firstOrNull {
                it.simbolo.equals(simbolo154, true) }
            ?.categoria
        m += Riesgo154.motivos154(e, simbolo154,
            categoria, precio, stopLoss, objetivo154,
            ahora154)
        return m
    }

    fun senal(simbolo: String, serie: List<Double>, precio: Double): Senal52? {
        val s = serie.filter { it > 0 }
        if (s.size < 20 || precio <= 0) return null
        val corta = s.takeLast(7).average()
        val larga = s.takeLast(20).average()
        val momentum = (s.last() - s[s.size - 8]) / s[s.size - 8] * 100
        val desv = sqrt(s.takeLast(20).map { (it - larga) * (it - larga) }
            .average()) / larga * 100
        val alcista = corta > larga && momentum > 0
        val bajista = corta < larga && momentum < 0
        val direccion = when { alcista -> "LONG"; bajista -> "SHORT"; else -> "NEUTRAL" }
        val distancia = max(precio * 0.01, precio * desv / 100)
        val stop = if (direccion == "SHORT") precio + distancia else precio - distancia
        val take = if (direccion == "SHORT") precio - distancia * 2 else precio + distancia * 2
        val confianza = (45 + min(25.0, abs(momentum) * 4) +
            if (direccion != "NEUTRAL") 15 else 0).toInt().coerceIn(5, 90)
        return Senal52(simbolo, direccion, precio, precio, stop, take,
            confianza, 2.0,
            listOf("Media corta ${if (corta > larga) "sobre" else "bajo"} la larga",
                "Momentum 7 periodos ${"%.2f".format(momentum)} %"),
            listOf("Volatilidad 20 periodos ${"%.2f".format(desv)} %",
                "La confianza informativa no es probabilidad de beneficio"),
            "Se invalida si el precio cruza el Stop-Loss o el dato caduca")
    }

    fun ejecutarPaper(e: EstadoTrading52, lado: Lado52, tipo: TipoOrden52,
                      precioReal: Double, montoUsd: Double,
                      stopLoss: Double?, takeProfit: Double?,
                      clientOrderId: String, edadDatoMs: Long = 0,
                      liquidezUsd: Double? = null): Orden52 {
        e.ordenes.firstOrNull { it.clientOrderId == clientOrderId }?.let {
            e.registrar("IDEMPOTENCIA", "Orden duplicada evitada: $clientOrderId")
            return it
        }
        val id = "paper-${System.currentTimeMillis()}-${e.ordenes.size + 1}"
        if (e.mercado == Mercado52.SPOT && lado == Lado52.SHORT) {
            return registrarRechazo(e, id, clientOrderId, lado, tipo,
                precioReal, montoUsd, "Spot no admite SHORT sin margen")
        }
        val motivos = motivosRiesgo(e, montoUsd, precioReal, stopLoss,
            edadDatoMs, liquidezUsd, objetivo154 = takeProfit)
        if (motivos.isNotEmpty()) {
            return registrarRechazo(e, id, clientOrderId, lado, tipo,
                precioReal, montoUsd, motivos.joinToString("; "))
        }
        if (tipo != TipoOrden52.MARKET) {
            val orden = Orden52(id, clientOrderId, e.exchange, e.mercado,
                e.simbolo, lado, tipo, EstadoOrden52.PENDIENTE, precioReal,
                null, montoUsd, stopLoss = stopLoss, takeProfit = takeProfit,
                motivo = "Pendiente de activación al precio indicado")
            e.ordenes.add(0, orden)
            e.registrar("ORDEN PAPER", "${tipo.name} ${e.simbolo} pendiente")
            return orden
        }
        return ejecutarMercado(e, id, clientOrderId, lado, tipo, precioReal,
            montoUsd, stopLoss, takeProfit, liquidezUsd)
    }

    private fun registrarRechazo(e: EstadoTrading52, id: String, clientId: String,
        lado: Lado52, tipo: TipoOrden52, precio: Double, monto: Double,
        motivo: String): Orden52 {
        val orden = Orden52(id, clientId, e.exchange, e.mercado, e.simbolo,
            lado, tipo, EstadoOrden52.RECHAZADA, precio, null, monto,
            motivo = motivo)
        e.ordenes.add(0, orden)
        e.registrar("RECHAZO RIESGO", motivo)
        return orden
    }

    private fun ejecutarMercado(e: EstadoTrading52, id: String, clientId: String,
        lado: Lado52, tipo: TipoOrden52, precioReal: Double, montoUsd: Double,
        stopLoss: Double?, takeProfit: Double?, liquidezUsd: Double?): Orden52 {
        val ratioLiquidez = if (liquidezUsd != null && liquidezUsd > 0)
            montoUsd / liquidezUsd else 0.001
        val deslizamiento = min(0.005, 0.0002 + ratioLiquidez * 0.01)
        val dir = if (lado == Lado52.LONG) 1.0 else -1.0
        val precioEjecucion = precioReal * (1 + dir * deslizamiento)
        val fraccion = if (liquidezUsd != null && montoUsd > liquidezUsd)
            (liquidezUsd / montoUsd).coerceIn(0.05, 1.0) else 1.0
        val ejecutado = montoUsd * fraccion
        val comision = ejecutado * COMISION_PAPER
        val apal = apalEfectivo(e)
        val margen = ejecutado / apal
        if (margen + comision > e.disponible) {
            return registrarRechazo(e, id, clientId, lado, tipo, precioReal,
                montoUsd, "Saldo/margen insuficiente tras comisión")
        }
        e.disponible -= margen + comision
        e.comisiones += comision
        val posicion = Posicion52("pos-$id", e.exchange, e.mercado, e.simbolo,
            lado, precioEjecucion, ejecutado / precioEjecucion, ejecutado,
            apal, stopLoss, takeProfit)
        e.posiciones.add(0, posicion)
        val orden = Orden52(id, clientId, e.exchange, e.mercado, e.simbolo,
            lado, tipo,
            if (fraccion < 1) EstadoOrden52.PARCIAL else EstadoOrden52.EJECUTADA,
            precioReal, precioEjecucion, montoUsd, ejecutado, comision,
            deslizamiento * 100, stopLoss, takeProfit,
            if (fraccion < 1) "Ejecución parcial simulada por liquidez"
            else "Paper ejecutada con precio real y coste estimado")
        e.ordenes.add(0, orden)
        e.registrar("PAPER EJECUTADA",
            "${lado.name} ${e.simbolo} ${"%.2f".format(ejecutado)} USD")
        return orden
    }

    fun cerrarPosicion(e: EstadoTrading52, posicionId: String,
                       precio: Double, fraccion: Double = 1.0): Double? {
        val p = e.posiciones.firstOrNull { it.id == posicionId } ?: return null
        if (precio <= 0) return null
        val f = fraccion.coerceIn(0.01, 1.0)
        val pnl = p.pnl(precio) * f
        val comision = p.montoUsd * f * COMISION_PAPER
        val margenDevuelto = p.montoUsd * f / max(1, p.apalancamiento)
        e.disponible += margenDevuelto + pnl - comision
        e.realizado += pnl - comision
        e.comisiones += comision
        if (pnl - comision < 0) e.perdidaHoy += abs(pnl - comision)
        e.resultados.add(pnl - comision)
        if (f >= 0.999) {
            e.posiciones.remove(p)
            // Fase 154: cierre paper registrado para la
            // guarda day trader (solo acciones EE.UU.).
            val categoria = ACTIVOS.firstOrNull {
                it.simbolo.equals(p.simbolo, true) }
                ?.categoria?.name ?: "DESCONOCIDA"
            e.cierres154.add(0, CierrePaper154(p.simbolo,
                categoria, p.abiertaEn,
                System.currentTimeMillis()))
            while (e.cierres154.size > 500)
                e.cierres154.removeAt(
                    e.cierres154.lastIndex)
        } else {
            p.cantidad *= (1 - f); p.montoUsd *= (1 - f)
        }
        e.registrar("PAPER CIERRE",
            "${p.simbolo} resultado ${"%.2f".format(pnl - comision)} USD")
        return pnl - comision
    }

    /** Activa órdenes pendientes y SL/TP/trailing con precio real. */
    fun procesarPrecio(e: EstadoTrading52, simbolo: String, precio: Double) {
        if (precio <= 0) return
        e.posiciones.filter { it.simbolo == simbolo }.toList().forEach { p ->
            if (p.lado == Lado52.LONG) p.mejorPrecio = max(p.mejorPrecio, precio)
            else p.mejorPrecio = min(p.mejorPrecio, precio)
            val trailing = p.trailingPct?.let { pct ->
                if (p.lado == Lado52.LONG) p.mejorPrecio * (1 - pct / 100)
                else p.mejorPrecio * (1 + pct / 100)
            }
            val tocaStop = p.stopLoss?.let {
                if (p.lado == Lado52.LONG) precio <= it else precio >= it } == true
            val tocaTake = p.takeProfit?.let {
                if (p.lado == Lado52.LONG) precio >= it else precio <= it } == true
            val tocaTrailing = trailing?.let {
                if (p.lado == Lado52.LONG) precio <= it else precio >= it } == true
            if (tocaStop || tocaTake || tocaTrailing) {
                cerrarPosicion(e, p.id, precio)
                e.registrar("PROTECCIÓN PAPER",
                    "${p.simbolo} ${when { tocaTake -> "Take-Profit"
                        tocaTrailing -> "Trailing Stop"; else -> "Stop-Loss" }}")
            }
        }
        e.ordenes.filter { it.estado == EstadoOrden52.PENDIENTE &&
            it.simbolo == simbolo }.toList().forEach { o ->
            val activa = when (o.tipo) {
                TipoOrden52.LIMIT, TipoOrden52.OCO ->
                    if (o.lado == Lado52.LONG) precio <= o.precioReferencia
                    else precio >= o.precioReferencia
                TipoOrden52.STOP_LOSS, TipoOrden52.STOP_LIMIT,
                TipoOrden52.TRAILING_STOP, TipoOrden52.TAKE_PROFIT ->
                    if (o.lado == Lado52.LONG) precio >= o.precioReferencia
                    else precio <= o.precioReferencia
                TipoOrden52.MARKET -> true
            }
            if (activa && e.corriendo && !e.killSwitch) {
                o.estado = EstadoOrden52.CANCELADA
                o.motivo = "Activada; sustituida por ejecución Paper"
                ejecutarMercado(e, o.id + "-fill", o.clientOrderId + "-fill",
                    o.lado, o.tipo, precio, o.montoUsd, o.stopLoss,
                    o.takeProfit, null)
            }
        }
    }

    fun cancelarOrden(e: EstadoTrading52, id: String): Boolean {
        val o = e.ordenes.firstOrNull { it.id == id } ?: return false
        if (o.estado != EstadoOrden52.PENDIENTE) return false
        o.estado = EstadoOrden52.CANCELADA; o.motivo = "Cancelada por el usuario"
        e.registrar("ORDEN CANCELADA", "${o.simbolo} ${o.tipo.name}")
        return true
    }

    fun killSwitch(e: EstadoTrading52, precios: Map<String, Double>) {
        e.killSwitch = true; e.corriendo = false; e.pausado = true
        e.ordenes.filter { it.estado == EstadoOrden52.PENDIENTE }.forEach {
            it.estado = EstadoOrden52.CANCELADA
            it.motivo = "Cancelada por Kill Switch"
        }
        if (e.politicaKill == PoliticaKill52.CERRAR) {
            e.posiciones.toList().forEach { p ->
                precios[p.simbolo]?.let { cerrarPosicion(e, p.id, it) }
            }
        }
        e.registrar("KILL SWITCH",
            "Nuevas operaciones bloqueadas; política ${e.politicaKill.name}")
    }

    fun backtest(serie: List<Double>, capital: Double = 10000.0,
                 riesgoPct: Double = 1.0, comisionPct: Double = 0.1,
                 deslizamientoPct: Double = 0.02,
                 fundingPct: Double = 0.0): Backtest52 {
        val s = serie.filter { it > 0 }
        if (s.size < 30) return Backtest52(0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0,
            "Serie insuficiente: no se inventan métricas")
        var equity = capital; var pico = capital; var dd = 0.0
        var dentro = false; var entrada = 0.0; var monto = 0.0
        val pnls = mutableListOf<Double>()
        for (i in 20 until s.size) {
            val corta = s.subList(i - 7, i).average()
            val larga = s.subList(i - 20, i).average()
            if (!dentro && corta > larga) {
                dentro = true; entrada = s[i] * (1 + deslizamientoPct / 100)
                monto = equity * riesgoPct.coerceIn(0.1, 10.0) / 100 * 10
            } else if (dentro && (corta < larga || i == s.lastIndex)) {
                val salida = s[i] * (1 - deslizamientoPct / 100)
                val bruto = monto * (salida - entrada) / entrada
                val costes = monto * (comisionPct * 2 + fundingPct) / 100
                val pnl = bruto - costes
                pnls += pnl; equity += pnl; dentro = false
                pico = max(pico, equity)
                if (pico > 0) dd = max(dd, (pico - equity) / pico * 100)
            }
        }
        val ganancias = pnls.filter { it > 0 }; val perdidas = pnls.filter { it < 0 }
        return Backtest52(
            pnls.size,
            if (pnls.isEmpty()) 0.0 else ganancias.size * 100.0 / pnls.size,
            if (perdidas.isEmpty()) if (ganancias.isEmpty()) 0.0 else 999.0
            else ganancias.sum() / abs(perdidas.sum()),
            if (pnls.isEmpty()) 0.0 else pnls.average(),
            pnls.sum(), dd,
            if (perdidas.isEmpty() || ganancias.isEmpty()) 0.0
            else ganancias.average() / abs(perdidas.average()),
            "Histórico con comisiones/deslizamiento/funding; no garantiza futuro")
    }

    fun aplicarPerfil(e: EstadoTrading52, perfil: String) {
        e.riesgo.perfil = perfil
        when (perfil) {
            "CONSERVADOR" -> { e.riesgo.riesgoOperacionPct = 0.5
                e.riesgo.perdidaDiariaPct = 2.0; e.riesgo.exposicionMaxPct = 30.0
                e.limiteApalGlobal = 2 }
            "MODERADO" -> { e.riesgo.riesgoOperacionPct = 1.0
                e.riesgo.perdidaDiariaPct = 3.0; e.riesgo.exposicionMaxPct = 50.0
                e.limiteApalGlobal = 3 }
            "AGRESIVO" -> { e.riesgo.riesgoOperacionPct = 2.0
                e.riesgo.perdidaDiariaPct = 5.0; e.riesgo.exposicionMaxPct = 75.0
                e.limiteApalGlobal = 5 }
        }
        e.registrar("PERFIL RIESGO", perfil)
    }
}

/**
 * Diseño compartido barra inferior = botones de Secciones
 * (orden Dujani): mismo contorno, misma textura y mismo fondo
 * degradado metalOscuro -> fondoSecundario de IndustrialRetrofuturistaCore, con
 * marco mecanizado (relieve) en ambos. Una sola fuente de
 * valores para que no se desincronicen.
 */
object DisenoBarraSecciones52 {
    const val contornoDp = 1.4
    const val texturaAlpha = .7f
    const val botonesSecciones = 8
}
