package com.dujani.cryptoalert.ajustes

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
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
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material3.OutlinedTextField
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
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Currency
import java.util.Locale

/**
 * Fase 56 (anadido): MONEDA con todas las divisas.
 * La fila Moneda de Ajustes abre la lista industrial completa
 * (ISO 4217, nombre en espanol, simbolo y tasa real frente a USD)
 * y la divisa elegida convierte las cifras monetarias de toda la
 * app: formatoPrecio es el formateador monetario central y aplica
 * la tasa; las cantidades de monedas usan formatoNumero, sin
 * convertir, y los indices/puntos y el par USD/MXN tampoco se
 * convierten. Tasas reales gratuitas sin clave de
 * open.er-api.com (ExchangeRate-API), cacheadas en el telefono;
 * sin tasa verificada se sigue en USD y se declara, nunca se
 * inventa una conversion.
 */
object Moneda56 {
    var codigo by mutableStateOf("USD")
        private set
    var tasaDesdeUsd by mutableStateOf(1.0)
        private set
    var actualizadoEn by mutableStateOf(0L)
        private set
    var tasas by mutableStateOf<Map<String, Double>>(mapOf("USD" to 1.0))
        private set

    private const val PREFS = "moneda56"
    const val URL_TASAS = "https://open.er-api.com/v6/latest/USD"

    data class Divisa(val codigo: String, val nombre: String, val simbolo: String)

    /** Todas las divisas ISO 4217 con nombre en espanol. */
    fun catalogo(): List<Divisa> {
        val es = Locale("es", "MX")
        val principales = listOf("USD", "MXN", "EUR", "GBP", "JPY", "CAD", "AUD", "CHF", "CNY", "BRL")
        return Currency.getAvailableCurrencies()
            .filter { it.defaultFractionDigits >= 0 }
            .map { Divisa(it.currencyCode, it.getDisplayName(es), it.getSymbol(es)) }
            .sortedWith(compareBy<Divisa> {
                principales.indexOf(it.codigo).let { i -> if (i < 0) 99 else i }
            }.thenBy { it.nombre.lowercase(es) })
    }

    fun nombreDe(cod: String): String = runCatching {
        Currency.getInstance(cod).getDisplayName(Locale("es", "MX"))
    }.getOrDefault(cod)

    fun simboloDe(cod: String = codigo): String = runCatching {
        Currency.getInstance(cod).getSymbol(Locale("es", "MX"))
    }.getOrDefault(cod)

    /** Fase 71: USD usa $; el peso mexicano va solo como MXN,
     *  sin $MXN. */
    fun simbolo(): String = when (codigo.uppercase()) {
        "MXN" -> ""
        "USD" -> "$"
        else -> simboloDe(codigo).takeIf { it != codigo } ?: "$"
    }

    /** Fase 57: "$ 1,486.29 USD" completo, signo + cantidad + divisa. */
    fun formatoDinero(v: Double, decimales: Int): String =
        FormatoActualizacionCore.formatoDinero57(simbolo(),
            formatoNumero(convertirUsd(v), decimales), codigo)

    fun formatoAbreviado(v: Double, decimales: Int, sufijo: String): String =
        (if (simbolo().isBlank()) "" else simbolo() + " ") +
            formatoNumero(convertirUsd(v), decimales) +
            " " + sufijo + " " + codigo

    /** Convierte una cifra en USD a la divisa elegida. */
    fun convertirUsd(v: Double): Double = v * tasaDesdeUsd

    fun fijar(cod: String, tasa: Double) {
        if (tasa > 0) { codigo = cod.uppercase(); tasaDesdeUsd = tasa }
    }

    /** Aplica la cache guardada (sin red) para la divisa elegida. */
    fun aplicarCache(ctx: Context, cod: String) {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        actualizadoEn = p.getLong("actualizadoEn", 0L)
        val guardadas = (p.getString("tasas", "") ?: "").split(",")
            .mapNotNull { trozo ->
                val partes = trozo.split("=")
                if (partes.size == 2) partes[1].toDoubleOrNull()?.let { partes[0] to it } else null
            }.toMap()
        if (guardadas.isNotEmpty()) tasas = guardadas + ("USD" to 1.0)
        val c = cod.uppercase()
        val t = tasas[c]
        if (c == "USD") fijar("USD", 1.0)
        else if (t != null) fijar(c, t)
        // Sin tasa verificada no se finge: se queda en USD hasta descargar.
    }

    fun necesitaDescarga(): Boolean =
        tasas.size < 50 || System.currentTimeMillis() - actualizadoEn > 12 * 3600_000L

    /** Descarga tasas reales; devuelve cuantas divisas o null si falla. */
    fun descargar(ctx: Context, codElegida: String): Int? = runCatching {
        val con = URL(URL_TASAS).openConnection() as HttpURLConnection
        con.connectTimeout = 10000; con.readTimeout = 10000
        con.setRequestProperty("User-Agent", "ALERTAS-DEL-MERCADO")
        if (con.responseCode != 200) { con.disconnect(); return null }
        val texto = con.inputStream.bufferedReader().use { it.readText() }
        con.disconnect()
        val rates = JSONObject(texto).getJSONObject("rates")
        val mapa = mutableMapOf<String, Double>()
        val claves = rates.keys()
        while (claves.hasNext()) {
            val k = claves.next()
            val v = rates.optDouble(k, 0.0)
            if (v > 0) mapa[k] = v
        }
        if (mapa.size < 50) return null
        tasas = mapa + ("USD" to 1.0)
        actualizadoEn = System.currentTimeMillis()
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putLong("actualizadoEn", actualizadoEn)
            .putString("tasas", tasas.entries.joinToString(",") { "${it.key}=${it.value}" })
            .apply()
        aplicarCache(ctx, codElegida)
        tasas.size
    }.getOrNull()

    /** Parsea tasas de un JSON (para pruebas sin red). */
    fun parsearTasas(json: String): Map<String, Double> = runCatching {
        val rates = JSONObject(json).getJSONObject("rates")
        val mapa = mutableMapOf<String, Double>()
        val claves = rates.keys()
        while (claves.hasNext()) {
            val k = claves.next(); val v = rates.optDouble(k, 0.0)
            if (v > 0) mapa[k] = v
        }
        mapa
    }.getOrDefault(emptyMap())
}

/** Lista industrial de todas las divisas con busqueda y tasa real. */
@Composable
fun PanelMonedas56(state: UiState, vm: CryptoViewModel) {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    var busqueda by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }
    val elegida = state.ajustes.moneda.uppercase()
    val catalogo = remember { Moneda56.catalogo() }
    val filtradas = catalogo.filter {
        busqueda.isBlank() || it.codigo.contains(busqueda, true) ||
            it.nombre.contains(busqueda, true)
    }
    LaunchedEffect(Unit) {
        Moneda56.aplicarCache(ctx, elegida)
        if (Moneda56.necesitaDescarga()) {
            cargando = true
            val n = withContext(Dispatchers.IO) { Moneda56.descargar(ctx, elegida) }
            cargando = false
            mensaje = if (n != null) "TASAS REALES ACTUALIZADAS: $n DIVISAS"
                else "SIN ALCANCE A LAS TASAS: SE SIGUE EN USD, SIN INVENTAR"
        }
    }
    Placa43(Modifier.fillMaxWidth()) { Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoIndustrial55(Icons.Filled.AttachMoney)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text("MONEDA · TODAS LAS DIVISAS", color = Crema42,
                    fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Text("LA ELEGIDA CONVIERTE LAS CIFRAS DE TODA LA APP",
                    color = Suave43, fontSize = 10.sp)
            }
            Chip43(elegida, elegido = true)
        }
        Spacer(Modifier.height(8.dp))
        Text("ELEGIDA: ${Moneda56.nombreDe(elegida).uppercase()} ($elegida) · " +
            "1 USD = ${formatoNumero(Moneda56.tasaDesdeUsd, 4)} $elegida" +
            if (Moneda56.actualizadoEn > 0)
                " · TASAS ${hora43(Moneda56.actualizadoEn)} CDMX · EXCHANGE RATE-API"
            else " · TASAS SIN DESCARGAR TODAVIA",
            color = Suave43, fontSize = 11.sp)
        if (cargando) Text("DESCARGANDO TASAS REALES…", color = Ambar41,
            fontWeight = FontWeight.Bold, fontSize = 12.sp)
        mensaje?.let { Text(it, color = Ambar41, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = busqueda, onValueChange = { busqueda = it },
            label = { Text("BUSCAR DIVISA (MXN, EURO, PESO…)") },
            singleLine = true, modifier = Modifier.fillMaxWidth().altoMinContorno69(56f))
        Spacer(Modifier.height(8.dp))
        Text("${filtradas.size} DIVISAS · TOCA UNA PARA CONVERTIR TODAS LAS CIFRAS",
            color = Suave43, fontSize = 11.sp)
        Column(Modifier.height(420.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(7.dp)) {
            filtradas.forEach { d ->
                val tasa = Moneda56.tasas[d.codigo]
                Placa43(Modifier.fillMaxWidth(),
                    acento = if (d.codigo == elegida) Verde43 else Cobre41,
                    alTocar = {
                        if (tasa == null && d.codigo != "USD") {
                            cargando = true
                            alcance.launch {
                                val n = withContext(Dispatchers.IO) {
                                    Moneda56.descargar(ctx, d.codigo) }
                                cargando = false
                                if (n != null && Moneda56.tasas[d.codigo] != null) {
                                    Moneda56.fijar(d.codigo, Moneda56.tasas.getValue(d.codigo))
                                    vm.guardarAjustes(state.ajustes.copy(moneda = d.codigo))
                                    mensaje = "MONEDA: ${d.nombre.uppercase()} (${d.codigo})"
                                } else mensaje = "SIN TASA VERIFICADA PARA ${d.codigo}: NO SE APLICA"
                            }
                        } else {
                            Moneda56.fijar(d.codigo, tasa ?: 1.0)
                            vm.guardarAjustes(state.ajustes.copy(moneda = d.codigo))
                            mensaje = "MONEDA: ${d.nombre.uppercase()} (${d.codigo})"
                        }
                    }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                            Text(d.simbolo, color = Ambar41, fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        }
                        Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f)) {
                            Text("${d.codigo} · ${d.nombre.uppercase()}", color = Crema42,
                                fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(if (tasa != null)
                                    "1 USD = ${formatoNumero(tasa, 4)} ${d.codigo}"
                                else "TASA SIN DESCARGAR",
                                color = Suave43, fontSize = 11.sp)
                        }
                        if (d.codigo == elegida)
                            Text("ELEGIDA", color = Verde43, fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Boton43("ACTUALIZAR TASAS REALES") {
            cargando = true
            alcance.launch {
                val n = withContext(Dispatchers.IO) { Moneda56.descargar(ctx, elegida) }
                cargando = false
                mensaje = if (n != null) "TASAS REALES ACTUALIZADAS: $n DIVISAS"
                    else "SIN ALCANCE A LAS TASAS: SIN CAMBIOS"
            }
        }
    } }
}
