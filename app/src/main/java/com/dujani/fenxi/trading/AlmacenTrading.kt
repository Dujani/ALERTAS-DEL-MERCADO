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
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Persistencia local Paper/configuración. Las credenciales de
 *  exchange NO se guardan en el APK: van al backend por HTTPS. */
object AlmacenTrading {
    private const val PREFS = "auto_trading52"
    private const val CLAVE = "estado_json"

    fun cargar(ctx: Context): EstadoTrading52 {
        val texto = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(CLAVE, null) ?: return EstadoTrading52()
        return runCatching { desdeJson(JSONObject(texto)) }
            .getOrElse { EstadoTrading52() }
    }

    fun guardar(ctx: Context, e: EstadoTrading52) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(CLAVE, aJson(e).toString()).apply()
    }

    fun aJson(e: EstadoTrading52): JSONObject = JSONObject().apply {
        put("modo", e.modo.name); put("mercado", e.mercado.name)
        put("exchange", e.exchange.name); put("simbolo", e.simbolo)
        put("corriendo", e.corriendo); put("pausado", e.pausado)
        put("kill", e.killSwitch); put("politicaKill", e.politicaKill.name)
        put("paper", e.paperActivo); put("capitalVirtual", e.capitalVirtual)
        put("disponible", e.disponible); put("realizado", e.realizado)
        put("comisiones", e.comisiones); put("apal", e.apalancamiento)
        put("apalActivo", e.apalActivo); put("limiteApal", e.limiteApalGlobal)
        put("margenTipo", e.margenTipo); put("infraReal", e.infraReal)
        put("realAutorizado", e.realAutorizado); put("perdidaHoy", e.perdidaHoy)
        put("riesgo", JSONObject().apply {
            put("capital", e.riesgo.capitalTotal)
            put("riesgoOp", e.riesgo.riesgoOperacionPct)
            put("perdidaDia", e.riesgo.perdidaDiariaPct)
            put("perdidaSemana", e.riesgo.perdidaSemanalPct)
            put("perdidaMes", e.riesgo.perdidaMensualPct)
            put("drawdown", e.riesgo.drawdownMaxPct)
            put("maxSim", e.riesgo.maxSimultaneas)
            put("maxPerd", e.riesgo.maxPerdedorasSeguidas)
            put("exposicion", e.riesgo.exposicionMaxPct)
            put("perfil", e.riesgo.perfil)
            // Fase 150: limites del ticket editables.
            put("topePosicionPct", e.riesgo.topePosicionPct)
            put("ordenMaximaPct", e.riesgo.ordenMaximaPct)
            put("colchonCajaPct", e.riesgo.colchonCajaPct)
            put("montoMinimoUtilUsd",
                e.riesgo.montoMinimoUtilUsd)
            // Fase 154: reglas de riesgo que faltan.
            put("maxOperacionesDia154",
                e.riesgo.maxOperacionesDia154)
            put("ventanaActiva154",
                e.riesgo.ventanaActiva154)
            put("ventanaInicio154",
                e.riesgo.ventanaInicio154)
            put("ventanaFin154",
                e.riesgo.ventanaFin154)
            put("calendarioActiva154",
                e.riesgo.calendarioActiva154)
            put("bloqueados154",
                e.riesgo.bloqueados154)
            put("recompensaRiesgoMin154",
                e.riesgo.recompensaRiesgoMin154)
            put("guardaPdtActiva154",
                e.riesgo.guardaPdtActiva154)
        })
        put("estrategias", JSONArray(e.estrategias.map { s -> JSONObject().apply {
            put("id", s.id); put("nombre", s.nombre)
            put("descripcion", s.descripcion); put("activa", s.activa)
            put("pausada", s.pausada); put("mercado", s.mercado.name)
            put("temporalidad", s.temporalidad); put("apalMax", s.apalMax)
            put("capital", s.capitalAsignado); put("riesgo", s.riesgoPct)
            put("stop", s.stopPct); put("take", s.takePct)
            put("ejecuciones", s.ejecuciones); put("resultado", s.resultado)
        } }))
        put("posiciones", JSONArray(e.posiciones.map { p -> JSONObject().apply {
            put("id", p.id); put("exchange", p.exchange.name)
            put("mercado", p.mercado.name); put("simbolo", p.simbolo)
            put("lado", p.lado.name); put("entrada", p.precioEntrada)
            put("cantidad", p.cantidad); put("monto", p.montoUsd)
            put("apal", p.apalancamiento)
            p.stopLoss?.let { put("stop", it) }; p.takeProfit?.let { put("take", it) }
            p.trailingPct?.let { put("trailing", it) }
            put("mejor", p.mejorPrecio); put("abierta", p.abiertaEn)
        } }))
        put("ordenes", JSONArray(e.ordenes.take(200).map { o -> JSONObject().apply {
            put("id", o.id); put("client", o.clientOrderId)
            put("exchange", o.exchange.name); put("mercado", o.mercado.name)
            put("simbolo", o.simbolo); put("lado", o.lado.name)
            put("tipo", o.tipo.name); put("estado", o.estado.name)
            put("ref", o.precioReferencia)
            o.precioEjecucion?.let { put("ejecucion", it) }
            put("monto", o.montoUsd); put("ejecutado", o.ejecutadoUsd)
            put("comision", o.comision); put("deslizamiento", o.deslizamientoPct)
            o.stopLoss?.let { put("stop", it) }; o.takeProfit?.let { put("take", it) }
            put("motivo", o.motivo); put("creada", o.creadaEn)
        } }))
        put("resultados", JSONArray(e.resultados))
        // Fase 150: tickets con el si expreso guardado.
        put("tickets150", JSONArray(
            e.tickets150.take(200).map { t ->
                JSONObject().apply {
                    put("fecha", t.fechaEn)
                    put("simbolo", t.simbolo)
                    put("lado", t.lado)
                    put("cantidad", t.cantidad)
                    put("entrada", t.entrada)
                    put("stop", t.stop)
                    put("objetivo", t.objetivo)
                    put("perdidaMaxima",
                        t.perdidaMaximaUsd)
                    put("monto", t.montoUsd)
                    put("limiteDecisivo",
                        t.limiteDecisivo)
                    put("pasa", t.pasa)
                    put("siExpreso", t.siExpreso)
                } }))
        // Fase 154: cierres paper day trader.
        put("cierres154", JSONArray(
            e.cierres154.take(500).map { c ->
                JSONObject().apply {
                    put("simbolo", c.simbolo)
                    put("categoria", c.categoria)
                    put("abierta", c.abiertaEn)
                    put("cerrada", c.cerradaEn)
                } }))
        put("auditoria", JSONArray(e.auditoria.take(200).map { a ->
            JSONObject().apply { put("hora", a.hora); put("tipo", a.tipo)
                put("detalle", a.detalle) } }))
    }

    private fun desdeJson(j: JSONObject): EstadoTrading52 {
        val e = EstadoTrading52()
        e.modo = enumSeguro(j.optString("modo"), Modo52.MANUAL)
        e.mercado = enumSeguro(j.optString("mercado"), Mercado52.SPOT)
        e.exchange = enumSeguro(j.optString("exchange"), Exchange52.BINANCE)
        e.simbolo = j.optString("simbolo", "BTC")
        e.corriendo = j.optBoolean("corriendo"); e.pausado = j.optBoolean("pausado")
        e.killSwitch = j.optBoolean("kill")
        e.politicaKill = enumSeguro(j.optString("politicaKill"), PoliticaKill52.PROTEGER)
        e.paperActivo = j.optBoolean("paper", true)
        e.capitalVirtual = j.optDouble("capitalVirtual", 10000.0)
        e.disponible = j.optDouble("disponible", e.capitalVirtual)
        e.realizado = j.optDouble("realizado"); e.comisiones = j.optDouble("comisiones")
        e.apalancamiento = j.optInt("apal", 1); e.apalActivo = j.optBoolean("apalActivo")
        e.limiteApalGlobal = j.optInt("limiteApal", 3)
        e.margenTipo = j.optString("margenTipo", "ISOLATED")
        e.infraReal = j.optBoolean("infraReal")
        e.realAutorizado = j.optBoolean("realAutorizado")
        e.perdidaHoy = j.optDouble("perdidaHoy")
        j.optJSONObject("riesgo")?.let { r ->
            e.riesgo = Riesgo52(r.optDouble("capital", 10000.0),
                r.optDouble("riesgoOp", 1.0), r.optDouble("perdidaDia", 3.0),
                r.optDouble("perdidaSemana", 6.0), r.optDouble("perdidaMes", 10.0),
                r.optDouble("drawdown", 15.0), r.optInt("maxSim", 5),
                r.optInt("maxPerd", 3), r.optDouble("exposicion", 50.0),
                r.optString("perfil", "CONSERVADOR"))
            // Fase 150: limites del ticket; si el
            // guardado es anterior quedan los valores
            // por defecto declarados.
            e.riesgo.topePosicionPct =
                r.optDouble("topePosicionPct", 25.0)
            e.riesgo.ordenMaximaPct =
                r.optDouble("ordenMaximaPct", 20.0)
            e.riesgo.colchonCajaPct =
                r.optDouble("colchonCajaPct", 10.0)
            e.riesgo.montoMinimoUtilUsd =
                r.optDouble("montoMinimoUtilUsd", 25.0)
            // Fase 154: si el guardado es anterior
            // quedan los defectos declarados.
            e.riesgo.maxOperacionesDia154 =
                r.optInt("maxOperacionesDia154", 5)
            e.riesgo.ventanaActiva154 =
                r.optBoolean("ventanaActiva154", false)
            e.riesgo.ventanaInicio154 =
                r.optString("ventanaInicio154", "09:35")
            e.riesgo.ventanaFin154 =
                r.optString("ventanaFin154", "15:30")
            e.riesgo.calendarioActiva154 =
                r.optBoolean("calendarioActiva154", true)
            e.riesgo.bloqueados154 =
                r.optString("bloqueados154", "")
            e.riesgo.recompensaRiesgoMin154 =
                r.optDouble("recompensaRiesgoMin154", 1.0)
            e.riesgo.guardaPdtActiva154 =
                r.optBoolean("guardaPdtActiva154", true)
        }
        j.optJSONArray("estrategias")?.let { arr ->
            if (arr.length() > 0) e.estrategias = MutableList(arr.length()) { i ->
                val s = arr.getJSONObject(i)
                Estrategia52(s.optString("id"), s.optString("nombre"),
                    s.optString("descripcion"), s.optBoolean("activa"),
                    s.optBoolean("pausada"),
                    enumSeguro(s.optString("mercado"), Mercado52.SPOT),
                    s.optString("temporalidad", "1h"), s.optInt("apalMax", 3),
                    s.optDouble("capital", 1000.0), s.optDouble("riesgo", 1.0),
                    s.optDouble("stop", 2.0), s.optDouble("take", 4.0),
                    s.optInt("ejecuciones"), s.optDouble("resultado"))
            }
        }
        j.optJSONArray("posiciones")?.let { arr ->
            e.posiciones = MutableList(arr.length()) { i ->
                val p = arr.getJSONObject(i)
                Posicion52(p.optString("id"),
                    enumSeguro(p.optString("exchange"), Exchange52.BINANCE),
                    enumSeguro(p.optString("mercado"), Mercado52.SPOT),
                    p.optString("simbolo"),
                    enumSeguro(p.optString("lado"), Lado52.LONG),
                    p.optDouble("entrada"), p.optDouble("cantidad"),
                    p.optDouble("monto"), p.optInt("apal", 1),
                    if (p.has("stop")) p.optDouble("stop") else null,
                    if (p.has("take")) p.optDouble("take") else null,
                    if (p.has("trailing")) p.optDouble("trailing") else null,
                    p.optDouble("mejor", p.optDouble("entrada")),
                    p.optLong("abierta", System.currentTimeMillis()))
            }
        }
        j.optJSONArray("ordenes")?.let { arr ->
            e.ordenes = MutableList(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                Orden52(o.optString("id"), o.optString("client"),
                    enumSeguro(o.optString("exchange"), Exchange52.BINANCE),
                    enumSeguro(o.optString("mercado"), Mercado52.SPOT),
                    o.optString("simbolo"), enumSeguro(o.optString("lado"), Lado52.LONG),
                    enumSeguro(o.optString("tipo"), TipoOrden52.MARKET),
                    enumSeguro(o.optString("estado"), EstadoOrden52.PENDIENTE),
                    o.optDouble("ref"),
                    if (o.has("ejecucion")) o.optDouble("ejecucion") else null,
                    o.optDouble("monto"), o.optDouble("ejecutado"),
                    o.optDouble("comision"), o.optDouble("deslizamiento"),
                    if (o.has("stop")) o.optDouble("stop") else null,
                    if (o.has("take")) o.optDouble("take") else null,
                    o.optString("motivo"), o.optLong("creada"))
            }
        }
        j.optJSONArray("resultados")?.let { arr ->
            e.resultados = MutableList(arr.length()) { arr.optDouble(it) } }
        j.optJSONArray("tickets150")?.let { arr ->
            e.tickets150 = MutableList(arr.length()) { i ->
                val t = arr.getJSONObject(i)
                TicketGuardado150(
                    t.optLong("fecha"),
                    t.optString("simbolo"),
                    t.optString("lado"),
                    t.optDouble("cantidad"),
                    t.optDouble("entrada"),
                    t.optDouble("stop"),
                    t.optDouble("objetivo"),
                    t.optDouble("perdidaMaxima"),
                    t.optDouble("monto"),
                    t.optString("limiteDecisivo"),
                    t.optBoolean("pasa"),
                    t.optBoolean("siExpreso"))
            } }
        j.optJSONArray("cierres154")?.let { arr ->
            e.cierres154 = MutableList(arr.length()) { i ->
                val c = arr.getJSONObject(i)
                CierrePaper154(c.optString("simbolo"),
                    c.optString("categoria"),
                    c.optLong("abierta"),
                    c.optLong("cerrada"))
            } }
        j.optJSONArray("auditoria")?.let { arr ->
            e.auditoria = MutableList(arr.length()) { i ->
                val a = arr.getJSONObject(i)
                Evento52(a.optLong("hora"), a.optString("tipo"),
                    a.optString("detalle")) } }
        return e
    }

    private inline fun <reified T : Enum<T>> enumSeguro(nombre: String, defecto: T): T =
        runCatching { enumValueOf<T>(nombre) }.getOrDefault(defecto)
}

/** Mercados públicos reales + cliente del backend propio.
 *  Sin backend configurado no se finge conexión de cuenta. */
object RedTrading52 {
    fun precioPublico(exchange: Exchange52, simbolo: String): Pair<Double, String>? {
        val s = simbolo.uppercase().replace("/", "")
        val par = if (s.endsWith("USDT") || s.endsWith("MXN")) s else s + "USDT"
        val url = when (exchange) {
            Exchange52.BINANCE ->
                "https://api.binance.com/api/v3/ticker/price?symbol=$par"
            Exchange52.BYBIT ->
                "https://api.bybit.com/v5/market/tickers?category=spot&symbol=$par"
            Exchange52.BITGET ->
                "https://api.bitget.com/api/v2/spot/market/tickers?symbol=$par"
            Exchange52.BITSO -> {
                val libro = simbolo.lowercase() + "_mxn"
                "https://api.bitso.com/v3/ticker/?book=$libro"
            }
        }
        val texto = get(url) ?: return null
        return runCatching {
            val j = JSONObject(texto)
            val precio = when (exchange) {
                Exchange52.BINANCE -> j.getString("price").toDouble()
                Exchange52.BYBIT -> j.getJSONObject("result")
                    .getJSONArray("list").getJSONObject(0)
                    .getString("lastPrice").toDouble()
                Exchange52.BITGET -> j.getJSONArray("data").getJSONObject(0)
                    .getString("lastPr").toDouble()
                Exchange52.BITSO -> j.getJSONObject("payload")
                    .getString("last").toDouble()
            }
            precio to url
        }.getOrNull()
    }

    fun backend(ctx: Context, base: String, ruta: String, metodo: String = "GET",
                cuerpo: JSONObject? = null): Pair<Int, String> {
        if (base.isBlank()) return 0 to
            "PRÓXIMAMENTE: configura tu backend Casa/Rentado en Vigilancia"
        if (!base.startsWith("https://") &&
            !base.contains("192.168.") && !base.contains("10.0.") &&
            !base.contains("100."))
            return 0 to "El backend debe ir por HTTPS (o red local declarada)"
        return try {
            val con = URL(base.trim().trimEnd('/') + ruta)
                .openConnection() as HttpURLConnection
            con.connectTimeout = 8000; con.readTimeout = 20000
            con.requestMethod = metodo
            con.setRequestProperty("Accept", "application/json")
            BovedaTokenServidor.leer(ctx)?.takeIf { it.isNotBlank() }?.let {
                con.setRequestProperty("Authorization", "Bearer $it") }
            if (cuerpo != null) {
                con.doOutput = true
                con.setRequestProperty("Content-Type", "application/json")
                con.outputStream.use { it.write(cuerpo.toString()
                    .toByteArray(Charsets.UTF_8)) }
            }
            val codigo = con.responseCode
            val texto = (if (codigo in 200..299) con.inputStream
                         else con.errorStream)?.bufferedReader()?.readText() ?: ""
            codigo to texto.take(2000)
        } catch (ex: Exception) {
            0 to "Sin conexión con tu backend: ${ex.message ?: ex.javaClass.simpleName}"
        }
    }

    private fun get(url: String): String? = try {
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 8000; con.readTimeout = 15000
        con.setRequestProperty("Accept", "application/json")
        if (con.responseCode in 200..299)
            con.inputStream.bufferedReader().readText() else null
    } catch (_: Exception) { null }
}
