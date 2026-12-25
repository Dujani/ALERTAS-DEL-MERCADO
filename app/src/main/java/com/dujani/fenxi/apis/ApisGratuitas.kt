// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.apis

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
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
import com.dujani.fenxi.trading.*
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Fase 56: ADMINISTRADOR DE APIs GRATUITAS, apartado independiente
 * en Ajustes, coexistiendo con Administracion de APIs (fase 55) sin
 * duplicar credenciales: usa el mismo catalogo y la misma boveda
 * cifrada. Descubrimiento, clasificacion de gratuidad, comparador,
 * detector de cambios de tarifas (huella de la pagina oficial),
 * optimizacion (cache/deduplicacion persistidos), calculadora de
 * ahorro potencial (estimacion, nunca ahorro realizado) e historial.
 * Diseno industrial: placas, relieve y colores. Lo no verificable
 * se declara; sin equivalencia suficiente no se sustituye nada.
 */
object ApisGratuitasCore {
    enum class Gratuidad(val etiqueta: String) {
        SIN_CLAVE("GRATUITO SIN API KEY"),
        CON_REGISTRO("GRATUITO CON REGISTRO"),
        CON_LIMITES("GRATUITO CON LÍMITES"),
        FREEMIUM("FREEMIUM"),
        PAGO("SUSCRIPCIÓN DE PAGO"),
        DESCONOCIDO("DESCONOCIDO")
    }

    /** Clasificacion honesta por proveedor conocido. Lo no catalogado
     *  queda DESCONOCIDO hasta verificarlo; nunca se inventa. */
    private val clasificacion: Map<String, Pair<Gratuidad, String>> = mapOf(
        "kraken" to (Gratuidad.SIN_CLAVE to "Datos publicos sin clave; operar exige clave"),
        "yahoo" to (Gratuidad.SIN_CLAVE to "Consulta publica sin clave oficial de API"),
        "alternative" to (Gratuidad.SIN_CLAVE to "Indice miedo/codicia publico"),
        "coingecko" to (Gratuidad.CON_LIMITES to "Plan demo gratuito con limites; clave demo opcional"),
        "binance" to (Gratuidad.SIN_CLAVE to "Datos publicos sin clave; clave solo para cuenta u ordenes, bloqueadas sin ejecutor real"),
        "bitget" to (Gratuidad.CON_REGISTRO to "Mercado publico; cuenta y clave para operar"),
        "bybit" to (Gratuidad.SIN_CLAVE to "Datos publicos sin clave; clave solo para cuenta u ordenes, bloqueadas sin ejecutor real"),
        "bitso" to (Gratuidad.CON_REGISTRO to "Ticker publico; cuenta y clave para operar"),
        "defillama" to (Gratuidad.SIN_CLAVE to "API publica gratuita"),
        "mempool" to (Gratuidad.SIN_CLAVE to "API publica gratuita de Bitcoin"),
        "farside" to (Gratuidad.SIN_CLAVE to "Pagina publica de flujo ETF; bloqueo Cloudflare 403 verificado 2026-12-25"),
        "etherscan" to (Gratuidad.FREEMIUM to "Clave gratuita con limites; planes de pago"),
        "bscscan" to (Gratuidad.FREEMIUM to "Clave gratuita con limites; planes de pago"),
        "basescan" to (Gratuidad.FREEMIUM to "Clave gratuita con limites; planes de pago"),
        "arbiscan" to (Gratuidad.FREEMIUM to "Clave gratuita con limites; planes de pago"),
        "solscan" to (Gratuidad.FREEMIUM to "Nivel gratuito limitado; planes de pago"),
        "tronscan" to (Gratuidad.FREEMIUM to "Nivel gratuito limitado; planes de pago"),
        "dune" to (Gratuidad.FREEMIUM to "Nivel gratuito limitado; planes de pago"),
        "firebase" to (Gratuidad.FREEMIUM to "FCM gratuito; otros servicios con cuota"),
        "arkham" to (Gratuidad.PAGO to "API de pago / acceso restringido"),
        "nansen" to (Gratuidad.PAGO to "Suscripcion de pago"),
        "whalealert" to (Gratuidad.FREEMIUM to "Nivel gratuito muy limitado; planes de pago"),
        "glassnode" to (Gratuidad.FREEMIUM to "Nivel gratuito limitado; planes de pago"),
        "cryptoquant" to (Gratuidad.FREEMIUM to "Nivel gratuito limitado; planes de pago"),
        "santiment" to (Gratuidad.FREEMIUM to "Nivel gratuito limitado; planes de pago"),
        "coinglass" to (Gratuidad.FREEMIUM to "Nivel gratuito limitado; planes de pago"),
        "bubblemaps" to (Gratuidad.FREEMIUM to "Nivel gratuito limitado; planes de pago"),
        "lookonchain" to (Gratuidad.DESCONOCIDO to "Sin API publica verificada"),
        "hypurrscan" to (Gratuidad.DESCONOCIDO to "Gratuidad no verificada"),
        "sosovalue" to (Gratuidad.CON_REGISTRO to "Clave gratuita oficial plan Free 10.000 llamadas/mes y 100/minuto sin tarjeta; sin clave responde 401"),
        // Fase 148: clasificacion honesta de la lista unificada.
        "deribit" to (Gratuidad.SIN_CLAVE to "Opciones publicas sin clave, OI con retraso 8h"),
        "okx" to (Gratuidad.SIN_CLAVE to "Perpetuos publicos sin clave; operar exige clave"),
        "hyperliquid" to (Gratuidad.SIN_CLAVE to "Info publica sin clave"),
        "sec-edgar" to (Gratuidad.SIN_CLAVE to "Filings publicos sin clave; solo catalogo, aun no conectada a mini ventanas"),
        "ishares" to (Gratuidad.SIN_CLAVE to "Tenencias publicas del emisor"),
        "vanguard" to (Gratuidad.SIN_CLAVE to "Tenencias publicas del emisor"),
        "coinshares" to (Gratuidad.SIN_CLAVE to "Informe semanal publico de flujos"),
        "bitwise" to (Gratuidad.SIN_CLAVE to "Tenencias publicas del emisor"),
        "grayscale" to (Gratuidad.SIN_CLAVE to "Tenencias publicas del emisor"),
        "fidelity" to (Gratuidad.SIN_CLAVE to "Tenencias publicas del emisor"),
        "blackrock" to (Gratuidad.SIN_CLAVE to "Tenencias publicas del emisor"),
        "blockchaincom" to (Gratuidad.SIN_CLAVE to "Stats y explorador publicos"),
        "bloomberg-etf" to (Gratuidad.PAGO to "Terminal y datos de pago"),
        "etfcom" to (Gratuidad.FREEMIUM to "Web gratuita, datos con registro/pago"),
        "vettafi" to (Gratuidad.FREEMIUM to "Web gratuita, datos con registro/pago"),
        "nasdaq" to (Gratuidad.FREEMIUM to "Web publica, API oficial con clave"),
        "nyse" to (Gratuidad.PAGO to "Datos de mercado de pago"),
        "cme" to (Gratuidad.PAGO to "Datos CME de pago, retrasados en web"),
        "occ" to (Gratuidad.FREEMIUM to "Resumenes publicos, datos completos de pago"),
        "kaiko" to (Gratuidad.PAGO to "Datos institucionales de pago"),
        "finra" to (Gratuidad.FREEMIUM to "Datos publicos con registro, API con clave"),
        "cboe" to (Gratuidad.PAGO to "Datos de opciones de pago"),
        "nasdaq-trader" to (Gratuidad.SIN_CLAVE to "Directorios publicos de simbolos sin clave verificados 200 el 2026-12-25; tiempo real de pago no usado"),
        "nyse-taq" to (Gratuidad.PAGO to "TAQ de pago"),
        "tiingo" to (Gratuidad.FREEMIUM to "Clave gratuita con limites; planes de pago"),
        "polygon" to (Gratuidad.FREEMIUM to "Clave gratuita con limites; planes de pago"),
        "alphavantage" to (Gratuidad.FREEMIUM to "Clave gratuita con limites; planes de pago"),
        "laevitas" to (Gratuidad.PAGO to "Suscripcion de pago"),
        "velo" to (Gratuidad.FREEMIUM to "Nivel gratuito limitado; planes de pago"),
        "ia-online" to (Gratuidad.PAGO to "IA online con tu clave y tu saldo"),
        "servidor" to (Gratuidad.DESCONOCIDO to "Tu servidor: costo segun donde lo alojes")
    )

    fun gratuidad(api: CatalogoApis.Api55): Pair<Gratuidad, String> =
        clasificacion[api.id] ?: (Gratuidad.DESCONOCIDO to
            "Proveedor agregado por ti: gratuidad sin verificar")

    fun esGratuita(api: CatalogoApis.Api55): Boolean =
        gratuidad(api).first in setOf(Gratuidad.SIN_CLAVE, Gratuidad.CON_REGISTRO,
            Gratuidad.CON_LIMITES, Gratuidad.FREEMIUM)

    /** Calculadora de ahorro POTENCIAL (estimacion con tus cifras). */
    data class Ahorro(val mensual: Double, val anual: Double, val equivalencia: Int)

    fun ahorro(costoPagoMes: Double, equivalenciaPct: Int): Ahorro {
        val eq = equivalenciaPct.coerceIn(0, 100)
        val mensual = costoPagoMes.coerceAtLeast(0.0) * eq / 100.0
        return Ahorro(mensual, mensual * 12, eq)
    }

    private const val PREFS = "apis56_gratuitas"

    fun incorporadas(ctx: Context): Set<String> =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet("incorporadas", emptySet()) ?: emptySet()

    fun incorporar(ctx: Context, api: CatalogoApis.Api55) {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        p.edit().putStringSet("incorporadas", incorporadas(ctx) + api.id).apply()
        registrar(ctx, "INCORPORADA ${api.nombre} (${gratuidad(api).first.etiqueta})")
    }

    fun retirar(ctx: Context, api: CatalogoApis.Api55) {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        p.edit().putStringSet("incorporadas", incorporadas(ctx) - api.id).apply()
        registrar(ctx, "RETIRADA ${api.nombre}")
    }

    fun historial(ctx: Context): List<String> =
        (ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("historial", "") ?: "")
            .split("\n").filter { it.isNotBlank() }

    fun registrar(ctx: Context, evento: String) {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val nuevo = (listOf("${CatalogoApis.hora(System.currentTimeMillis())} · $evento") +
            historial(ctx)).take(40)
        p.edit().putString("historial", nuevo.joinToString("\n")).apply()
    }

    // Optimizacion persistida: cache, deduplicacion, reintentos.
    fun cacheMin(ctx: Context): Int =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("cacheMin", 5)
    fun guardarCacheMin(ctx: Context, min: Int) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("cacheMin", min.coerceIn(0, 120)).apply()
    fun deduplicar(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("deduplicar", true)
    fun guardarDeduplicar(ctx: Context, v: Boolean) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("deduplicar", v).apply()

    /** Detector de cambios: huella SHA-256 de la pagina oficial de
     *  docs/precios. Si cambia frente a la guardada, se avisa y se
     *  registra; no se afirma que cambio el precio sin leerlo. */
    fun huellaPagina(url: String): String? = runCatching {
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 8000; con.readTimeout = 8000
        con.setRequestProperty("User-Agent", "FENXI")
        if (con.responseCode !in 200..399) { con.disconnect(); return null }
        val bytes = con.inputStream.use { it.readBytes() }
        con.disconnect()
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }.take(16)
    }.getOrNull()

    fun revisarCambio(ctx: Context, api: CatalogoApis.Api55): String {
        if (api.docs.isBlank()) return "SIN PAGINA OFICIAL QUE VIGILAR"
        val huella = huellaPagina(api.docs) ?: return "SIN ALCANCE A LA PAGINA OFICIAL"
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val anterior = p.getString("huella.${api.id}", null)
        p.edit().putString("huella.${api.id}", huella).apply()
        return when {
            anterior == null -> { registrar(ctx, "HUELLA INICIAL ${api.nombre}")
                "HUELLA INICIAL GUARDADA · SIN CAMBIO QUE COMPARAR" }
            anterior == huella -> "SIN CAMBIOS EN LA PAGINA OFICIAL"
            else -> { registrar(ctx, "CAMBIO DETECTADO EN PAGINA OFICIAL DE ${api.nombre}")
                "CAMBIO DETECTADO EN LA PAGINA OFICIAL: REVISA PRECIOS/LIMITES" }
        }
    }
}

@Composable
fun PanelApisGratuitas56() {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var pestana by remember { mutableStateOf("RESUMEN") }
    var busqueda by remember { mutableStateOf("") }
    var filtroGratuidad by remember { mutableStateOf("TODAS") }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var trabajando by remember { mutableStateOf<String?>(null) }
    var comparadaA by remember { mutableStateOf<String?>(null) }
    var comparadaB by remember { mutableStateOf<String?>(null) }
    var costoPago by remember { mutableStateOf("") }
    var equivalencia by remember { mutableStateOf("80") }
    var nombreNueva by remember { mutableStateOf("") }
    var urlNueva by remember { mutableStateOf("") }

    val todas = remember(tick) { CatalogoApis.catalogo + CatalogoApis.personalizadas(ctx) }
    val gratuitas = todas.filter { ApisGratuitasCore.esGratuita(it) }
    val sinClave = todas.count {
        ApisGratuitasCore.gratuidad(it).first == ApisGratuitasCore.Gratuidad.SIN_CLAVE }
    val incorporadas = remember(tick) { ApisGratuitasCore.incorporadas(ctx) }

    Placa43(Modifier.fillMaxWidth()) { Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoIndustrial55(Icons.Filled.Api)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text("ADMINISTRADOR DE APIs GRATUITAS", color = Crema42,
                    fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Text("DESCUBRIR · CLASIFICAR · COMPARAR · OPTIMIZAR · AHORRAR",
                    color = Suave43, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Chip43("${gratuitas.size} GRATUITAS", elegido = true, modifier = Modifier.weight(1f))
            Chip43("$sinClave SIN CLAVE", modifier = Modifier.weight(1f))
            Chip43("${incorporadas.size} INCORPORADAS", modifier = Modifier.weight(1f))
        }
        Text("COEXISTE CON ADMINISTRACIÓN DE APIs: MISMO CATÁLOGO, DETECCIÓN " +
            "UNIVERSAL COMPARTIDA Y CIFRADO INDIVIDUAL POR API, SIN TERCER " +
            "MÓDULO NI DUPLICAR CREDENCIALES. NADA SE ACTIVA SIN TU APROBACIÓN.",
            color = Suave43, fontSize = 11.sp)
        mensaje?.let { Text(it.uppercase(), color = Ambar41,
            fontWeight = FontWeight.Bold, fontSize = 12.sp) }
    } }

    DeteccionUniversalApis55(todas) { d ->
        if (d.api != null) { pestana = "CATÁLOGO"; busqueda = d.api.nombre }
        else if (d.hostDetectado.isNotBlank()) {
            pestana = "DESCUBRIMIENTO"; nombreNueva = d.hostDetectado
            urlNueva = "https://" + d.hostDetectado + "/"
            mensaje = "Proveedor desconocido: agregalo como personalizada"
        }
    }
    listOf("RESUMEN", "DESCUBRIMIENTO", "CATÁLOGO", "COMPARADOR",
        "CAMBIOS", "OPTIMIZACIÓN", "AHORRO", "HISTORIAL").chunked(4).forEach { fila ->
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            fila.forEach { p ->
                Chip43(p, elegido = pestana == p, modifier = Modifier.weight(1f)) {
                    pestana = p }
            }
        }
    }

    when (pestana) {
        "RESUMEN" -> Placa43(Modifier.fillMaxWidth()) { Column {
            ApisGratuitasCore.Gratuidad.entries.forEach { g ->
                val n = todas.count { ApisGratuitasCore.gratuidad(it).first == g }
                Row { Text(g.etiqueta, color = Suave43, fontSize = 12.sp,
                        modifier = Modifier.weight(1f))
                    Text("$n", color = Ambar41, fontWeight = FontWeight.ExtraBold) }
            }
            Text("LA CLASIFICACIÓN ES DEL CATÁLOGO VERIFICADO; LO NO " +
                "VERIFICADO SE MUESTRA DESCONOCIDO, SIN INVENTAR PRECIOS NI LÍMITES.",
                color = Suave43, fontSize = 11.sp)
        } }

        "DESCUBRIMIENTO", "CATÁLOGO" -> {
            Campo52(busqueda, { busqueda = it }, "BUSCAR PROVEEDOR, CATEGORÍA U HOST")
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("TODAS", "SIN CLAVE", "FREEMIUM", "PAGO").forEach { f ->
                    Chip43(f, elegido = filtroGratuidad == f,
                        modifier = Modifier.weight(1f)) { filtroGratuidad = f }
                }
            }
            val visibles = todas.filter { api ->
                val g = ApisGratuitasCore.gratuidad(api).first
                (pestana == "CATÁLOGO" || ApisGratuitasCore.esGratuita(api)) &&
                when (filtroGratuidad) {
                    "SIN CLAVE" -> g == ApisGratuitasCore.Gratuidad.SIN_CLAVE
                    "FREEMIUM" -> g == ApisGratuitasCore.Gratuidad.FREEMIUM
                    "PAGO" -> g == ApisGratuitasCore.Gratuidad.PAGO
                    else -> true
                } && (busqueda.isBlank() || api.nombre.contains(busqueda, true) ||
                    api.categoria.contains(busqueda, true) ||
                    api.host.contains(busqueda, true))
            }
            if (visibles.isEmpty())
                Text("NINGÚN PROVEEDOR COINCIDE.", color = Rojo43,
                    fontWeight = FontWeight.Bold)
            visibles.forEach { api ->
                val (g, nota) = ApisGratuitasCore.gratuidad(api)
                val estado = CatalogoApis.estadoGuardado(ctx, api.id)
                Placa43(Modifier.fillMaxWidth()) { Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoIndustrial55(Icons.Filled.Api, 46)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(api.nombre.uppercase(), color = Crema42,
                                fontSize = 16.sp, fontWeight = FontWeight.ExtraBold,
                                maxLines = 1)
                            Text("${api.categoria.uppercase()} · ${api.host}",
                                color = Suave43, fontSize = 10.sp, maxLines = 1)
                            Text(g.etiqueta, fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = when (g) {
                                    ApisGratuitasCore.Gratuidad.SIN_CLAVE -> Verde43
                                    ApisGratuitasCore.Gratuidad.PAGO -> Rojo43
                                    ApisGratuitasCore.Gratuidad.DESCONOCIDO -> Rojo43
                                    else -> Ambar41 })
                            Text(nota.uppercase(), color = Suave43, fontSize = 10.sp)
                            Text(if (estado == null) "SIN PRUEBA DE CONEXIÓN TODAVÍA"
                                else "${estado.detalle} · HTTP ${estado.codigo} · " +
                                    "${estado.ms} MS · ${CatalogoApis.hora(estado.en)}",
                                color = if (estado?.ok == true) Verde43 else Suave43,
                                fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Botones52(listOf(
                        (if (trabajando == api.id) "PROBANDO…" else "PROBAR CONEXIÓN") to {
                            if (trabajando == null) {
                                trabajando = api.id
                                alcance.launch {
                                    withContext(Dispatchers.IO) {
                                        CatalogoApis.verificar(ctx, api) }
                                    trabajando = null; tick++
                                }
                            } },
                        "DOCS OFICIALES" to {
                            if (api.docs.isNotBlank()) runCatching {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW,
                                    Uri.parse(api.docs))) } },
                        (if (api.id in incorporadas) "RETIRAR" else "INCORPORAR") to {
                            if (api.id in incorporadas) ApisGratuitasCore.retirar(ctx, api)
                            else ApisGratuitasCore.incorporar(ctx, api)
                            mensaje = if (api.id in incorporadas)
                                "${api.nombre} retirada"
                            else "${api.nombre} incorporada al administrador universal"
                            tick++ }
                    ))
                } }
            }
            Placa43(Modifier.fillMaxWidth()) { Column {
                Text("DESCUBRIR PROVEEDOR NUEVO", color = Crema42,
                    fontWeight = FontWeight.ExtraBold)
                Text("SOLO HTTPS VALIDADA. QUEDA DESCONOCIDO HASTA VERIFICAR " +
                    "SU DOCUMENTACIÓN OFICIAL; NO SE ACTIVA SOLO.",
                    color = Suave43, fontSize = 11.sp)
                Campo52(nombreNueva, { nombreNueva = it }, "NOMBRE DEL PROVEEDOR")
                Campo52(urlNueva, { urlNueva = it }, "URL HTTPS OFICIAL / ENDPOINT")
                Boton43("REGISTRAR PARA EVALUAR") {
                    val error = CatalogoApis.agregarPersonalizada(ctx, nombreNueva, urlNueva)
                    mensaje = error ?: "Registrado como desconocido para evaluar"
                    if (error == null) {
                        ApisGratuitasCore.registrar(ctx, "DESCUBIERTO $nombreNueva (sin verificar)")
                        nombreNueva = ""; urlNueva = ""; tick++ }
                }
            } }
        }

        "COMPARADOR" -> {
            Text("TOCA A Y B PARA COMPARAR DOS PROVEEDORES EQUIVALENTES. " +
                "SIN EQUIVALENCIA SUFICIENTE NO SE SUSTITUYE NADA.",
                color = Suave43, fontSize = 11.sp)
            todas.chunked(3).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    fila.forEach { api ->
                        Chip43(api.nombre.uppercase(),
                            elegido = comparadaA == api.id || comparadaB == api.id,
                            modifier = Modifier.weight(1f)) {
                            when {
                                comparadaA == api.id -> comparadaA = null
                                comparadaB == api.id -> comparadaB = null
                                comparadaA == null -> comparadaA = api.id
                                comparadaB == null -> comparadaB = api.id
                                else -> comparadaB = api.id
                            }
                        }
                    }
                    repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            listOf(comparadaA, comparadaB).forEach { id ->
                val api = todas.firstOrNull { it.id == id } ?: return@forEach
                val (g, nota) = ApisGratuitasCore.gratuidad(api)
                val estado = CatalogoApis.estadoGuardado(ctx, api.id)
                Placa43(Modifier.fillMaxWidth()) { Column {
                    Text(api.nombre.uppercase(), color = Crema42,
                        fontWeight = FontWeight.ExtraBold)
                    Text("GRATUIDAD: ${g.etiqueta} · $nota".uppercase(),
                        color = Suave43, fontSize = 11.sp)
                    Text("COBERTURA: ${api.aporta} · CATEGORÍA ${api.categoria}".uppercase(),
                        color = Suave43, fontSize = 11.sp)
                    Text("ACCESO: ${api.acceso} · LATENCIA MEDIDA: " +
                        (estado?.let { "${it.ms} MS (HTTP ${it.codigo})" }
                            ?: "SIN MEDIR, PRUEBA LA CONEXIÓN"),
                        color = Suave43, fontSize = 11.sp)
                    Text("LÍMITES/COSTO EXACTOS: SOLO LOS DE SU DOC OFICIAL, " +
                        "SIN INVENTAR.", color = Suave43, fontSize = 11.sp)
                } }
            }
        }

        "CAMBIOS" -> {
            Text("VIGILA LA HUELLA DE LA PÁGINA OFICIAL DE CADA PROVEEDOR. " +
                "SI CAMBIA, AVISA PARA QUE REVISES PRECIOS, CUOTAS Y LÍMITES.",
                color = Suave43, fontSize = 11.sp)
            Boton43(if (trabajando == "CAMBIOS") "REVISANDO…" else
                "REVISAR CAMBIOS DE TARIFAS") {
                if (trabajando == null) {
                    trabajando = "CAMBIOS"
                    alcance.launch {
                        val cambios = withContext(Dispatchers.IO) {
                            gratuitas.count {
                                ApisGratuitasCore.revisarCambio(ctx, it)
                                    .startsWith("CAMBIO DETECTADO") } }
                        trabajando = null; tick++
                        mensaje = if (cambios == 0)
                            "Sin cambios detectados en paginas oficiales"
                        else "$cambios paginas oficiales cambiaron: revisa tarifas"
                    }
                }
            }
        }

        "OPTIMIZACIÓN" -> Placa43(Modifier.fillMaxWidth()) { Column {
            Text("OPTIMIZACIÓN DE SOLICITUDES", color = Crema42,
                fontWeight = FontWeight.ExtraBold)
            Text("CACHÉ INTELIGENTE: ${ApisGratuitasCore.cacheMin(ctx)} MIN",
                color = Suave43, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf(0, 1, 5, 15, 60).forEach { min ->
                    Chip43("$min MIN", elegido = ApisGratuitasCore.cacheMin(ctx) == min,
                        modifier = Modifier.weight(1f)) {
                        ApisGratuitasCore.guardarCacheMin(ctx, min); tick++ }
                }
            }
            Chip43("ELIMINAR CONSULTAS DUPLICADAS: " +
                if (ApisGratuitasCore.deduplicar(ctx)) "SÍ" else "NO",
                elegido = ApisGratuitasCore.deduplicar(ctx),
                modifier = Modifier.fillMaxWidth()) {
                ApisGratuitasCore.guardarDeduplicar(ctx, !ApisGratuitasCore.deduplicar(ctx)); tick++ }
            Text("REINTENTOS CONTROLADOS Y ALTERNATIVAS COMPATIBLES: AL FALLAR " +
                "UNA API SE USA OTRA EQUIVALENTE INCORPORADA, SIN COMBINAR " +
                "DATOS INCOMPATIBLES NI ELUDIR LÍMITES.",
                color = Suave43, fontSize = 11.sp)
        } }

        "AHORRO" -> Placa43(Modifier.fillMaxWidth()) { Column {
            Text("CALCULADORA DE AHORRO POTENCIAL", color = Crema42,
                fontWeight = FontWeight.ExtraBold)
            Campo52(costoPago, { costoPago = it.filter { c -> c.isDigit() || c == '.' } },
                "COSTO MENSUAL DEL PROVEEDOR DE PAGO (USD)")
            Campo52(equivalencia, { equivalencia = it.filter { c -> c.isDigit() } },
                "EQUIVALENCIA DE COBERTURA GRATUITA % (0-100)")
            val ahorro = ApisGratuitasCore.ahorro(
                costoPago.toDoubleOrNull() ?: 0.0, equivalencia.toIntOrNull() ?: 0)
            Text("ALTERNATIVA GRATUITA: $0 · EQUIVALENCIA ${ahorro.equivalencia}%",
                color = Suave43, fontSize = 12.sp)
            Text("AHORRO POTENCIAL: $${"%.2f".format(ahorro.mensual)}/MES · " +
                "$${"%.2f".format(ahorro.anual)}/AÑO",
                color = Verde43, fontWeight = FontWeight.ExtraBold)
            Text("ESTIMACIÓN CON TUS CIFRAS, NO AHORRO REALIZADO. LA " +
                "ALTERNATIVA GRATUITA PUEDE TENER LÍMITES Y MENOR COBERTURA.",
                color = Suave43, fontSize = 11.sp)
        } }

        "HISTORIAL" -> {
            val eventos = remember(tick) { ApisGratuitasCore.historial(ctx) }
            if (eventos.isEmpty())
                Text("SIN INCORPORACIONES NI CAMBIOS REGISTRADOS TODAVÍA.",
                    color = Suave43, fontWeight = FontWeight.Bold)
            eventos.forEach { e ->
                Placa43(Modifier.fillMaxWidth()) {
                    Text(e.uppercase(), color = Suave43, fontSize = 12.sp) }
            }
        }
    }
}
