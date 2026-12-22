// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.mercados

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
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

/** Fase 54: apartados faltantes y diez mercados completos con
 *  diseno industrial: Vulnerabilidades, Portafolio, Bonos,
 *  ETF, Derivados, REITs, Mercado monetario y modulos completos
 *  de Cripto, Acciones, Forex, Materias primas, Indices, Bonos,
 *  ETF, Derivados, REITs y Monetario. Precios reales Yahoo
 *  Finance por simbolo; sin respuesta se declara SIN DATO. */
data class Mercado54(val numero: String, val titulo: String,
    val subtitulo: String, val icono: ImageVector,
    val activos: List<AssetDef>)

private fun def54(mercado: String, simbolo: String, nombre: String,
                  clave: String = simbolo, decimales: Int = 2,
                  unidad: String = "USD") = AssetDef(
    "m54-" + mercado + "-" + simbolo.lowercase().replace(Regex("[^a-z0-9]"), ""),
    simbolo, nombre, Categoria.ACCIONES, "Yahoo Finance", clave,
    decimales, unidad)

object Mercados54 {
    val lista: List<Mercado54> = listOf(
        Mercado54("057", "CRIPTO", "Criptomonedas en vivo",
            Icons.Filled.Diamond, listOf(
                def54("cripto", "BTC", "Bitcoin", "BTC-USD"),
                def54("cripto", "ETH", "Ethereum", "ETH-USD"),
                def54("cripto", "SOL", "Solana", "SOL-USD"),
                def54("cripto", "XRP", "XRP", "XRP-USD", 4),
                def54("cripto", "ADA", "Cardano", "ADA-USD", 4),
                def54("cripto", "DOGE", "Dogecoin", "DOGE-USD", 4),
                def54("cripto", "LINK", "Chainlink", "LINK-USD"),
                def54("cripto", "AVAX", "Avalanche", "AVAX-USD"))),
        Mercado54("057", "ACCIONES", "Bolsa de Estados Unidos",
            Icons.Filled.TrendingUp, listOf(
                def54("acciones", "AAPL", "Apple"),
                def54("acciones", "MSFT", "Microsoft"),
                def54("acciones", "NVDA", "Nvidia"),
                def54("acciones", "AMZN", "Amazon"),
                def54("acciones", "GOOGL", "Alphabet"),
                def54("acciones", "META", "Meta"),
                def54("acciones", "TSLA", "Tesla"),
                def54("acciones", "JPM", "JPMorgan"),
                def54("acciones", "NFLX", "Netflix"),
                def54("acciones", "AVGO", "Broadcom"),
                def54("acciones", "BRK.B", "Berkshire Hathaway", "BRK-B"),
                def54("acciones", "LLY", "Eli Lilly"),
                def54("acciones", "V", "Visa"),
                def54("acciones", "MA", "Mastercard"),
                def54("acciones", "WMT", "Walmart"),
                def54("acciones", "XOM", "Exxon Mobil"),
                def54("acciones", "UNH", "UnitedHealth"),
                def54("acciones", "PG", "Procter & Gamble"),
                def54("acciones", "COST", "Costco"),
                def54("acciones", "HD", "Home Depot"),
                def54("acciones", "ORCL", "Oracle"),
                def54("acciones", "BAC", "Bank of America"),
                def54("acciones", "CVX", "Chevron"),
                def54("acciones", "KO", "Coca-Cola"),
                def54("acciones", "PEP", "PepsiCo"),
                def54("acciones", "ADBE", "Adobe"),
                def54("acciones", "CRM", "Salesforce"),
                def54("acciones", "AMD", "AMD"),
                def54("acciones", "INTC", "Intel"),
                def54("acciones", "CSCO", "Cisco"),
                def54("acciones", "QCOM", "Qualcomm"),
                def54("acciones", "TXN", "Texas Instruments"),
                def54("acciones", "AMGN", "Amgen"),
                def54("acciones", "HON", "Honeywell"),
                def54("acciones", "IBM", "IBM"),
                def54("acciones", "GE", "GE Aerospace"),
                def54("acciones", "CAT", "Caterpillar"),
                def54("acciones", "BA", "Boeing"),
                def54("acciones", "DIS", "Disney"),
                def54("acciones", "NKE", "Nike"),
                def54("acciones", "MCD", "McDonald's"),
                def54("acciones", "SBUX", "Starbucks"),
                def54("acciones", "PYPL", "PayPal"),
                def54("acciones", "UBER", "Uber"),
                def54("acciones", "ABNB", "Airbnb"),
                def54("acciones", "SHOP", "Shopify"),
                def54("acciones", "COIN", "Coinbase"),
                def54("acciones", "MSTR", "MicroStrategy"),
                def54("acciones", "PLTR", "Palantir"),
                def54("acciones", "BABA", "Alibaba"),
                def54("acciones", "TSM", "TSMC"),
                def54("acciones", "ASML", "ASML"),
                def54("acciones", "SAP", "SAP"),
                def54("acciones", "NVO", "Novo Nordisk"),
                def54("acciones", "AZN", "AstraZeneca"),
                def54("acciones", "SHEL", "Shell"),
                def54("acciones", "TM", "Toyota"),
                def54("acciones", "SONY", "Sony"),
                def54("acciones", "AMX", "America Movil"),
                def54("acciones", "WALMEX", "Walmart de Mexico", "WALMEX.MX"),
                def54("acciones", "FEMSA", "FEMSA", "FEMSAUBD.MX"),
                def54("acciones", "CEMEX", "Cemex", "CEMEXCPO.MX"),
                def54("acciones", "GFNORTE", "Banorte", "GFNORTEO.MX"))),
        Mercado54("057", "FOREX", "Divisas del mundo",
            Icons.Filled.CurrencyExchange, listOf(
                def54("forex", "EUR/USD", "Euro / dolar", "EURUSD=X", 4, ""),
                def54("forex", "GBP/USD", "Libra / dolar", "GBPUSD=X", 4, ""),
                def54("forex", "USD/JPY", "Dolar / yen", "USDJPY=X", 3, ""),
                def54("forex", "USD/MXN", "Dolar / peso", "MXN=X", 4, "MXN"),
                def54("forex", "USD/CAD", "Dolar / canadiense", "USDCAD=X", 4, ""),
                def54("forex", "AUD/USD", "Australiano / dolar", "AUDUSD=X", 4, ""),
                def54("forex", "USD/CHF", "Dolar / franco", "USDCHF=X", 4, ""),
                def54("forex", "EUR/GBP", "Euro / libra", "EURGBP=X", 4, ""))),
        Mercado54("057", "MATERIAS PRIMAS", "Metales, energia y granos",
            Icons.Filled.Diamond, listOf(
                def54("materias", "ORO", "Oro futuro", "GC=F"),
                def54("materias", "PLATA", "Plata futuro", "SI=F"),
                def54("materias", "WTI", "Petroleo WTI", "CL=F"),
                def54("materias", "GAS", "Gas natural", "NG=F", 3),
                def54("materias", "COBRE", "Cobre futuro", "HG=F", 3),
                def54("materias", "PLATINO", "Platino futuro", "PL=F"),
                def54("materias", "MAIZ", "Maiz futuro", "ZC=F"),
                def54("materias", "TRIGO", "Trigo futuro", "ZW=F"))),
        Mercado54("057", "INDICES", "Indices mundiales",
            Icons.Filled.ShowChart, listOf(
                def54("indices", "S&P 500", "S&P 500", "^GSPC", 2, "pts"),
                def54("indices", "NASDAQ", "Nasdaq Composite", "^IXIC", 2, "pts"),
                def54("indices", "DOW", "Dow Jones", "^DJI", 2, "pts"),
                def54("indices", "VIX", "Volatilidad VIX", "^VIX", 2, "pts"),
                def54("indices", "FTSE", "FTSE 100 Londres", "^FTSE", 2, "pts"),
                def54("indices", "NIKKEI", "Nikkei 225", "^N225", 2, "pts"),
                def54("indices", "HANG SENG", "Hang Seng", "^HSI", 2, "pts"),
                def54("indices", "IPC", "IPC Mexico", "^MXX", 2, "pts"))),
        Mercado54("052", "BONOS", "Rendimientos y bonos",
            Icons.Filled.AccountBalance, listOf(
                def54("bonos", "US10Y", "Tesoro EEUU 10 anos", "^TNX", 3, "%"),
                def54("bonos", "US5Y", "Tesoro EEUU 5 anos", "^FVX", 3, "%"),
                def54("bonos", "US30Y", "Tesoro EEUU 30 anos", "^TYX", 3, "%"),
                def54("bonos", "US3M", "Tesoro EEUU 3 meses", "^IRX", 3, "%"),
                def54("bonos", "TLT", "Bonos largos 20+ anos"),
                def54("bonos", "IEF", "Bonos 7-10 anos"),
                def54("bonos", "SHY", "Bonos 1-3 anos"),
                def54("bonos", "LQD", "Bonos corporativos"),
                def54("bonos", "HYG", "Bonos alto rendimiento"))),
        Mercado54("053", "ETF", "Fondos cotizados",
            Icons.Filled.PieChart, listOf(
                def54("etf", "SPY", "S&P 500 ETF"),
                def54("etf", "QQQ", "Nasdaq 100 ETF"),
                def54("etf", "DIA", "Dow Jones ETF"),
                def54("etf", "IWM", "Russell 2000 ETF"),
                def54("etf", "VTI", "Mercado total EEUU"),
                def54("etf", "GLD", "Oro ETF"),
                def54("etf", "IBIT", "Bitcoin ETF iShares"),
                def54("etf", "ETHA", "Ethereum ETF iShares"),
                def54("etf", "ARKK", "Innovacion ARK"))),
        Mercado54("054", "DERIVADOS", "Futuros e indices derivados",
            Icons.Filled.SwapHoriz, listOf(
                def54("derivados", "ES", "Futuro S&P 500", "ES=F", 2, "pts"),
                def54("derivados", "NQ", "Futuro Nasdaq 100", "NQ=F", 2, "pts"),
                def54("derivados", "YM", "Futuro Dow Jones", "YM=F", 2, "pts"),
                def54("derivados", "RTY", "Futuro Russell 2000", "RTY=F", 2, "pts"),
                def54("derivados", "CL", "Futuro petroleo WTI", "CL=F"),
                def54("derivados", "GC", "Futuro oro", "GC=F"),
                def54("derivados", "SI", "Futuro plata", "SI=F"),
                def54("derivados", "NG", "Futuro gas natural", "NG=F", 3))),
        Mercado54("055", "REITS", "Bienes raices cotizados",
            Icons.Filled.HomeWork, listOf(
                def54("reits", "VNQ", "REITs EEUU Vanguard"),
                def54("reits", "XLRE", "Sector inmobiliario"),
                def54("reits", "O", "Realty Income"),
                def54("reits", "AMT", "American Tower"),
                def54("reits", "PLD", "Prologis"),
                def54("reits", "EQIX", "Equinix"),
                def54("reits", "SPG", "Simon Property"),
                def54("reits", "PSA", "Public Storage"))),
        Mercado54("056", "MERCADO MONETARIO", "Liquidez y letras del tesoro",
            Icons.Filled.AccountBalance, listOf(
                def54("monetario", "BIL", "Letras tesoro 1-3 meses"),
                def54("monetario", "SGOV", "Tesoro corto plazo"),
                def54("monetario", "SHV", "Tesoro muy corto"),
                def54("monetario", "MINT", "Bonos ultracortos"),
                def54("monetario", "ICSH", "Liquidez ultracorta"),
                def54("monetario", "JPST", "Liquidez JPMorgan"),
                def54("monetario", "TFLO", "Tesoro flotante"),
                def54("monetario", "US3M", "Rendimiento 3 meses", "^IRX", 3, "%")))
    )
    fun porTitulo(t: String) = lista.first { it.titulo == t }
    val todos: List<AssetDef> get() = lista.flatMap { it.activos }
}

/** Modulo completo de un mercado: resumen, buscador, orden,
 *  filas reales, seguir y detalle. Diseno industrial. */
@Composable
fun ModuloMercado54(state: UiState, vm: CryptoViewModel, nav: Nav43,
                    mercado: Mercado54, conCuerpo: Boolean = true) {
    var busqueda by remember { mutableStateOf("") }
    var orden by remember { mutableStateOf("VARIACION") }
    LaunchedEffect(mercado.titulo) { vm.cargarMercado54(mercado.activos) }
    val conDato = mercado.activos.mapNotNull { d ->
        state.quotes[d.id]?.let { d to it } }
    val contenido: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("ACTIVOS", "${mercado.activos.size}", Modifier.weight(1f))
            Dato43("SUBEN", "${conDato.count { it.second.variacion24h >= 0 }}",
                Verde43, Modifier.weight(1f))
            Dato43("BAJAN", "${conDato.count { it.second.variacion24h < 0 }}",
                Rojo43, Modifier.weight(1f))
            Dato43("MEDIA", if (conDato.isEmpty()) "SIN DATO" else
                formatoVariacion(conDato.map { it.second.variacion24h }.average()),
                Modifier.weight(1f))
        }
        ListasAlcistasBajistas88(mercado.titulo, mercado.activos,
            state.quotes) { nav.abrirActivo(it) }
        Buscador43(busqueda, "BUSCAR EN " + mercado.titulo) { busqueda = it }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("VARIACION", "PRECIO", "NOMBRE").forEach { o ->
                Chip43(o, elegido = orden == o, modifier = Modifier.weight(1f)) {
                    orden = o } }
        }
        val filtrados = mercado.activos.filter {
            busqueda.isBlank() || it.simbolo.contains(busqueda, true) ||
                it.nombre.contains(busqueda, true) }
            .sortedWith(when (orden) {
                "PRECIO" -> compareByDescending {
                    state.quotes[it.id]?.precio ?: -1.0 }
                "NOMBRE" -> compareBy { it.nombre }
                else -> compareByDescending {
                    state.quotes[it.id]?.variacion24h ?: -999.0 }
            })
        if (conDato.isEmpty())
            SinDato43("CARGANDO PRECIOS REALES DE " + mercado.titulo +
                " DESDE YAHOO FINANCE. SI NO RESPONDE SE DECLARA SIN DATO.")
        filtrados.forEach { def ->
            val q = state.quotes[def.id]
            val seguido = state.ajustes.seguidosExtraDefs().any { it.id == def.id }
            Placa43(Modifier.fillMaxWidth(), alTocar = { nav.abrirActivo(def) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoActivo43(def.simbolo, 46)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(def.simbolo, color = Crema42, fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text(def.nombre.uppercase(), color = Suave43,
                            fontSize = 11.sp, maxLines = 1)
                        Text(q?.let { "SENAL IA " +
                            (senalIA39(def, q)?.let { s ->
                                (if (s.alcista) "ALCISTA " else "BAJISTA ") +
                                s.confianza + "%" } ?: "SIN DATO") }
                            ?: "SIN DATO", color = Ambar41, fontSize = 11.sp,
                            fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(q?.let { (if (def.unidad == "USD") "$" else "") +
                            formatoPrecio(it.precio, def.decimales) +
                            if (def.unidad.isNotBlank() && def.unidad != "USD")
                                " " + def.unidad else "" } ?: "SIN DATO",
                            color = Crema42, fontWeight = FontWeight.ExtraBold)
                        Text(q?.let { formatoVariacion(it.variacion24h) }
                            ?: "SIN DATO",
                            color = if ((q?.variacion24h ?: 0.0) >= 0)
                                Verde43 else Rojo43, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(8.dp))
                    Chip43(if (seguido) "★" else "☆", elegido = seguido) {
                        vm.alternarSeguido(def) }
                }
            }
        }
        Boton43("ACTUALIZAR " + mercado.titulo) {
            vm.cargarMercado54(mercado.activos) }
    }
    if (conCuerpo) Cuerpo43 { contenido() } else contenido()
}

@Composable fun P052(state: UiState, vm: CryptoViewModel, nav: Nav43) =
    ModuloMercado54(state, vm, nav, Mercados54.porTitulo("BONOS"))
@Composable fun P053(state: UiState, vm: CryptoViewModel, nav: Nav43) =
    ModuloMercado54(state, vm, nav, Mercados54.porTitulo("ETF"))
@Composable fun P054(state: UiState, vm: CryptoViewModel, nav: Nav43) =
    ModuloMercado54(state, vm, nav, Mercados54.porTitulo("DERIVADOS"))
@Composable fun P055(state: UiState, vm: CryptoViewModel, nav: Nav43) =
    ModuloMercado54(state, vm, nav, Mercados54.porTitulo("REITS"))
@Composable fun P056(state: UiState, vm: CryptoViewModel, nav: Nav43) =
    ModuloMercado54(state, vm, nav, Mercados54.porTitulo("MERCADO MONETARIO"))

/** Diez mercados completos en un apartado con selector. */
@Composable fun P057(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    var elegido by remember { mutableStateOf(Mercados54.lista[0].titulo) }
    Cuerpo43 {
        Etiqueta43("DIEZ MERCADOS COMPLETOS", TemaAjustesCore.naranja, 13)
        Mercados54.lista.chunked(2).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                fila.forEach { m ->
                    Chip43(m.titulo, elegido = elegido == m.titulo,
                        modifier = Modifier.weight(1f).altoMinContorno69(56f)) { elegido = m.titulo } }
            }
        }
        val mercado = Mercados54.porTitulo(elegido)
        Etiqueta43(mercado.titulo + " · " + mercado.subtitulo, Ambar41, 12)
        ModuloMercado54(state, vm, nav, mercado, conCuerpo = false)
    }
}

/** Vulnerabilidades del mercado medidas con datos reales. */
@Composable fun P050(state: UiState, nav: Nav43) {
    val quotes = state.quotes.values.toList()
    val variaciones = quotes.map { it.variacion24h }
    val dispersion = if (variaciones.size > 1) {
        val m = variaciones.average()
        kotlin.math.sqrt(variaciones.sumOf { (it - m) * (it - m) } /
            variaciones.size) } else 0.0
    val miedo = state.miedoCodicia?.valor ?: 50
    val bajistas = variaciones.count { it < 0 }
    val criticas = state.alertas.count { it.puntuacion >= 75 }
    data class Vul(val nombre: String, val nivel: Int, val evidencia: String,
                   val mitigacion: String, val destino: String)
    val vuls = listOf(
        Vul("MIEDO DEL MERCADO", 100 - miedo,
            "Indice miedo/codicia $miedo/100",
            "Reducir exposicion y revisar stop loss", "019"),
        Vul("DISPERSION / VOLATILIDAD", (dispersion * 18).toInt().coerceIn(0, 100),
            "Desviacion de variaciones 24 h: " +
                String.format(java.util.Locale.US, "%.2f", dispersion) + " %",
            "Diversificar entre los diez mercados", "057"),
        Vul("AMPLITUD BAJISTA",
            if (variaciones.isEmpty()) 0 else bajistas * 100 / variaciones.size,
            "$bajistas de ${variaciones.size} activos en rojo 24 h",
            "Esperar confirmacion o cubrir con bonos/monetario", "052"),
        Vul("ALERTAS CRITICAS", (criticas * 25).coerceIn(0, 100),
            "$criticas alertas criticas disparadas",
            "Revisar evidencias antes de operar", "006"),
        Vul("CONCENTRACION CRIPTO", 65,
            "El seguimiento principal es cripto; hay diez mercados",
            "Repartir en acciones, bonos, ETF y monetario", "051"),
        Vul("LIQUIDEZ Y APALANCAMIENTO", 50,
            "Derivados y futuros amplifican movimientos",
            "Apalancamiento inicial 3x y Kill Switch en Auto Trading", "049")
    ).sortedByDescending { it.nivel }
    val global = if (vuls.isEmpty()) 0 else vuls.map { it.nivel }.average().toInt()
    Cuerpo43 {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("VULNERABILIDAD", "$global/100",
                if (global >= 65) Rojo43 else Ambar41, Modifier.weight(1f))
            Dato43("ACTIVOS MEDIDOS", "${quotes.size}", Modifier.weight(1f))
            Dato43("CRITICAS", "$criticas", Rojo43, Modifier.weight(1f))
        }
        vuls.forEach { v ->
            Placa43(Modifier.fillMaxWidth(), alTocar = { nav.ir(v.destino) }) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoDiseno49(Icons.Filled.BugReport, 44)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(v.nombre, color = Crema42, fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold)
                            Text(v.evidencia.uppercase(), color = Suave43,
                                fontSize = 11.sp)
                        }
                        Text("${v.nivel}", color = if (v.nivel >= 65) Rojo43
                            else Ambar41, fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Barra43(v.nivel / 100f,
                        if (v.nivel >= 65) Rojo43 else Ambar41)
                    Text("MITIGACION: " + v.mitigacion.uppercase(),
                        color = Verde43, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold)
                }
            }
        }
        Boton43("VER RIESGOS") { nav.ir("019") }
        Submenu46("050", nav)
    }
}

/** Portafolio manual real: posiciones guardadas en el telefono,
 *  valoradas con precios reales de los diez mercados. */
data class Posicion54(val simbolo: String, val cantidad: Double,
                      val precioMedio: Double)

object Portafolio54 {
    fun leer(ctx: Context): List<Posicion54> =
        ctx.getSharedPreferences("portafolio54", Context.MODE_PRIVATE)
            .getString("posiciones", "")!!.split(";")
            .mapNotNull { trozo ->
                val p = trozo.split("|")
                if (p.size == 3) Posicion54(p[0],
                    p[1].toDoubleOrNull() ?: return@mapNotNull null,
                    p[2].toDoubleOrNull() ?: return@mapNotNull null)
                else null }
    fun guardar(ctx: Context, lista: List<Posicion54>) {
        ctx.getSharedPreferences("portafolio54", Context.MODE_PRIVATE).edit()
            .putString("posiciones", lista.joinToString(";") {
                it.simbolo + "|" + it.cantidad + "|" + it.precioMedio })
            .apply()
    }
    fun defDe(simbolo: String): AssetDef =
        Mercados54.todos.firstOrNull {
            it.simbolo.equals(simbolo, true) } ?: def54(
            "portafolio", simbolo.uppercase(), simbolo.uppercase(),
            simbolo.uppercase())
    fun valor(pos: Posicion54, precio: Double?) =
        if (precio == null) null else pos.cantidad * precio
    fun pnl(pos: Posicion54, precio: Double?) =
        if (precio == null) null else pos.cantidad * (precio - pos.precioMedio)
}

@Composable fun P051(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    val ctx = LocalContext.current
    var posiciones by remember { mutableStateOf(Portafolio54.leer(ctx)) }
    var simbolo by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var precioMedio by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    LaunchedEffect(posiciones) {
        if (posiciones.isNotEmpty())
            vm.cargarMercado54(posiciones.map { Portafolio54.defDe(it.simbolo) })
    }
    val filas = posiciones.map { pos ->
        val def = Portafolio54.defDe(pos.simbolo)
        Triple(pos, def, state.quotes[def.id]?.precio) }
    val valorTotal = filas.sumOf { Portafolio54.valor(it.first, it.third) ?: 0.0 }
    val costeTotal = posiciones.sumOf { it.cantidad * it.precioMedio }
    val pnlTotal = filas.sumOf { Portafolio54.pnl(it.first, it.third) ?: 0.0 }
    Cuerpo43 {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("VALOR", formatoPrecio(valorTotal, 2), Modifier.weight(1f))
            Dato43("COSTE", formatoPrecio(costeTotal, 2), Modifier.weight(1f))
            Dato43("P/L", (if (pnlTotal >= 0) "+$" else "-$") +
                formatoPrecio(abs(pnlTotal), 2),
                if (pnlTotal >= 0) Verde43 else Rojo43, Modifier.weight(1f))
        }
        if (posiciones.isEmpty())
            SinDato43("SIN POSICIONES. AGREGA TU PRIMERA POSICION ABAJO " +
                "CON SIMBOLO DE CUALQUIERA DE LOS DIEZ MERCADOS.")
        filas.forEach { (pos, def, precio) ->
            val valor = Portafolio54.valor(pos, precio)
            val pnl = Portafolio54.pnl(pos, precio)
            Placa43(Modifier.fillMaxWidth(), alTocar = { nav.abrirActivo(def) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoActivo43(def.simbolo, 46)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(def.simbolo, color = Crema42, fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text("${pos.cantidad} A $" +
                            formatoPrecio(pos.precioMedio, 2) + " · AHORA " +
                            (precio?.let { formatoPrecio(it, 2) }
                                ?: "SIN DATO"),
                            color = Suave43, fontSize = 11.sp)
                        if (valorTotal > 0 && valor != null) {
                            Spacer(Modifier.height(4.dp))
                            Barra43((valor / valorTotal).toFloat(), Ambar41)
                            Text("PESO " + String.format(java.util.Locale.US,
                                "%.1f", valor * 100 / valorTotal) + " %",
                                color = Suave43, fontSize = 11.sp)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(valor?.let { formatoPrecio(it, 2) }
                            ?: "SIN DATO", color = Crema42,
                            fontWeight = FontWeight.ExtraBold)
                        Text(pnl?.let { (if (it >= 0) "+$" else "-$") +
                            formatoPrecio(abs(it), 2) } ?: "SIN DATO",
                            color = if ((pnl ?: 0.0) >= 0) Verde43 else Rojo43,
                            fontWeight = FontWeight.Bold)
                        Chip43("QUITAR") {
                            posiciones = posiciones - pos
                            Portafolio54.guardar(ctx, posiciones) }
                    }
                }
            }
        }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Etiqueta43("AGREGAR POSICION", TemaAjustesCore.naranja, 13)
            OutlinedTextField(simbolo, { simbolo = it.uppercase() },
                label = { Text("SIMBOLO (BTC, AAPL, SPY, TLT...)") },
                singleLine = true, modifier = Modifier.fillMaxWidth().altoMinContorno69(56f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(cantidad, { cantidad = it },
                    label = { Text("CANTIDAD") }, singleLine = true,
                    modifier = Modifier.weight(1f).altoMinContorno69(56f))
                OutlinedTextField(precioMedio, { precioMedio = it },
                    label = { Text("PRECIO MEDIO $") }, singleLine = true,
                    modifier = Modifier.weight(1f).altoMinContorno69(56f))
            }
            Spacer(Modifier.height(8.dp))
            Chip43("AGREGAR AL PORTAFOLIO", modifier = Modifier.fillMaxWidth()) {
                val c = cantidad.toDoubleOrNull()
                val p = precioMedio.toDoubleOrNull()
                if (simbolo.isBlank() || c == null || c <= 0 ||
                    p == null || p <= 0) {
                    mensaje = "COMPLETA SIMBOLO, CANTIDAD Y PRECIO MEDIO VALIDOS."
                } else {
                    posiciones = posiciones + Posicion54(simbolo.trim(), c, p)
                    Portafolio54.guardar(ctx, posiciones)
                    simbolo = ""; cantidad = ""; precioMedio = ""
                    mensaje = "POSICION AGREGADA Y GUARDADA EN EL TELEFONO."
                }
            }
            if (mensaje.isNotBlank()) Text(mensaje, color = Verde43,
                fontSize = 12.sp, fontWeight = FontWeight.Bold)
        } }
        Boton43("VER DIEZ MERCADOS") { nav.ir("057") }
        Submenu46("051", nav)
    }
}

/** Fase 68: analisis completo de TODO el mercado sin
 *  excepcion. Los botones de activos se reemplazan por
 *  botones con los nombres de los Mercados (mismo diseno
 *  Chip43 de Noticias) acomodados en cuatro columnas.
 *  La tarjeta (antes BTC BAJISTA fija) cambia cada 10
 *  segundos aleatoriamente por todo el mercado con toda su
 *  informacion; tocar un mercado acota la rotacion a ese
 *  mercado y tocarlo otra vez vuelve a todo el mercado. */
@Composable
fun CompletarIA54(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    val todos68 = (Mercados54.lista.flatMap { m ->
        m.activos.map { it to m.titulo } } +
        activos43(state).map { it to "SEGUIDOS" })
        .distinctBy { it.first.simbolo }
    // Cotizaciones reales de los diez mercados sin excepcion.
    LaunchedEffect(Unit) {
        vm.cargarMercado54(Mercados54.lista.flatMap { it.activos })
    }
    var mercado68 by remember { mutableStateOf<String?>(null) }
    val pool68 = todos68
        .filter { mercado68 == null || it.second == mercado68 }
        .filter { state.quotes.containsKey(it.first.id) }
    var orden68 by remember(pool68.map { it.first.id }) {
        mutableStateOf(pool68.shuffled()) }
    var indice68 by remember { mutableStateOf(0) }
    LaunchedEffect(pool68.size, mercado68) {
        while (pool68.size > 1) {
            kotlinx.coroutines.delay(MayusculasCore.rotacionTarjetasMs)
            val siguiente = indice68 + 1
            if (siguiente >= pool68.size) {
                orden68 = pool68.shuffled(); indice68 = 0
            } else indice68 = siguiente
        }
    }
    val actual68 = orden68.getOrNull(
        if (orden68.isEmpty()) 0 else indice68 % orden68.size)
    Etiqueta43("ANALISIS DE SENALES IA COMPLETO", TemaAjustesCore.naranja, 13)
    Text("TODO EL MERCADO SIN EXCEPCION: " + pool68.size +
        " ACTIVOS CON COTIZACION REAL DE " + todos68.size +
        " EN LOS DIEZ MERCADOS" +
        (mercado68?.let { " · SOLO " + it } ?: ""),
        color = Suave43, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    Mercados54.lista.chunked(AlturaContornosCore.columnasMercados68)
        .forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                fila.forEach { m ->
                    Chip43(m.titulo, elegido = mercado68 == m.titulo,
                        modifier = Modifier.weight(1f), tamanoSp = 11) {
                        mercado68 =
                            if (mercado68 == m.titulo) null else m.titulo
                        indice68 = 0
                    } }
                repeat(AlturaContornosCore.columnasMercados68 - fila.size) {
                    Spacer(Modifier.weight(1f)) }
            }
        }
    val def = actual68?.first
    if (def != null) {
        val q = state.quotes[def.id]
        val senal = senalIA39(def, q)
        Placa43(Modifier.fillMaxWidth(),
            alTocar = { nav.abrirActivo(def) }) { Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoActivo43(def.simbolo, 48)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(def.simbolo + " · " + (senal?.let {
                        if (it.alcista) "ALCISTA" else "BAJISTA" }
                        ?: "SIN DATO"), color = Crema42, fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text(def.nombre.uppercase() + " · " +
                        (actual68?.second ?: "") + " · " +
                        precio43(def, q) + " · " +
                        (q?.let { formatoVariacion(it.variacion24h) }
                            ?: "SIN DATO"), color = Suave43, fontSize = 12.sp)
                }
                Text(senal?.let { it.confianza.toString() + "%" } ?: "N/D",
                    color = Ambar41, fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold)
            }
            if (senal != null) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Dato43("ENTRADA", formatoPrecio(senal.entrada, MayusculasCore.decimales63(senal.entrada)),
                        Modifier.weight(1f))
                    Dato43("OBJETIVO", formatoPrecio(senal.objetivo, MayusculasCore.decimales63(senal.objetivo)),
                        Verde43, Modifier.weight(1f))
                    Dato43("STOP LOSS", formatoPrecio(senal.stopLoss, MayusculasCore.decimales63(senal.stopLoss)),
                        Rojo43, Modifier.weight(1f))
                }
                Text("FUERZA " + senal.fuerzaEtiqueta + " " + senal.fuerza +
                    "/100 · INVALIDACION: CIERRE CONTRA EL STOP LOSS. " +
                    "HIPOTESIS CON EVIDENCIAS, NO RECOMENDACION.",
                    color = Suave43, fontSize = 11.sp)
                val noticias = state.expedientes.count { def.id in it.activos }
                Text("EVIDENCIAS: VARIACION 24 H " +
                    formatoVariacion(senal.variacion24h) + ", TENDENCIA DE " +
                    "LA SERIE REAL Y $noticias EXPEDIENTES DE NOTICIAS " +
                    "RELACIONADOS.",
                    color = Crema42, fontSize = 12.sp)
            } else SinDato43("SIN COTIZACION REAL PARA ANALIZAR " + def.simbolo)
        } }
    } else SinDato43("CARGANDO COTIZACIONES REALES DE TODO EL " +
        "MERCADO. SI NO RESPONDEN SE DECLARA SIN DATO.")
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        Chip43("ESCENARIOS", modifier = Modifier.weight(1f)) { nav.ir("026") }
        Chip43("OPORTUNIDADES", modifier = Modifier.weight(1f)) { nav.ir("027") }
        Chip43("EVIDENCIAS", modifier = Modifier.weight(1f)) { nav.ir("025") }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        Chip43("PORTAFOLIO", modifier = Modifier.weight(1f)) { nav.ir("051") }
        Chip43("VULNERABILIDADES", modifier = Modifier.weight(1f)) { nav.ir("050") }
        Chip43("DIEZ MERCADOS", modifier = Modifier.weight(1f)) { nav.ir("057") }
    }
}
