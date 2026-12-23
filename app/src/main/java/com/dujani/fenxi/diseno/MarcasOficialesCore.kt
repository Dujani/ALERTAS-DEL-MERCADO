// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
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
import java.util.Locale

/** Fase 50: causa exacta del cierre en AJUSTES y catalogo de
 *  marcas oficiales por activo detectado o agregado. */
object MarcasOficialesCore {
    val puntos = listOf(
        "CORREGIR CIERRE DE AJUSTES POR FORMATO INVALIDO",
        "AUDITAR FORMATOS ROTOS POR MAYUSCULAS",
        "ICONOS OFICIALES DE EMPRESA CRIPTO E INDICE",
        "ICONO OFICIAL CENTRADO DENTRO DEL CIRCULO",
        "ICONO DE ESCRITORIO MAS PEQUENO ADAPTABLE SIN PERDER CALIDAD",
        "RADAR CON TEXTURA LINEA RECORRIENDO PUNTOS ROJO BAJISTA VERDE ALCISTA"
    )

    // El registro de Android mostro UnknownFormatConversionException:
    // Conversion = 'F'. Java acepta %.1f, no %.1F. Estos son los
    // formatos numericos usados por las pantallas corregidas.
    val formatosAuditados = listOf("%.1f", "%+.2f", "%+.2f%% %s")

    fun sensibilidadTexto50(valor: Float): String =
        String.format(Locale.US, "%.1f", valor)

    fun coeficienteTexto50(valor: Double): String =
        String.format(Locale.US, "%+.2f", valor)
}

enum class TipoMarca50 {
    GLIFO, ETHEREUM, SOLANA, NVIDIA, NASDAQ, SP500, PETROLEO,
    APPLE, MICROSOFT, META, STELLAR, XRP, DOLAR_PESO, HEDERA
}

data class MarcaOficial50(
    val clave: String,
    val glifo: String,
    val colorArgb: Long,
    val tipo: TipoMarca50 = TipoMarca50.GLIFO,
    val oficial: Boolean = true
)

private fun marca50(clave: String, glifo: String, color: Long,
                    tipo: TipoMarca50 = TipoMarca50.GLIFO) =
    MarcaOficial50(clave, glifo, color, tipo)

private val CATALOGO_MARCAS_50: Map<String, MarcaOficial50> = listOf(
    // Cripto y monedas digitales: simbolo oficial de cada red.
    marca50("BTC", "₿", 0xFFF7931A),
    marca50("ETH", "", 0xFF8A9CFF, TipoMarca50.ETHEREUM),
    marca50("SOL", "", 0xFF14F195, TipoMarca50.SOLANA),
    marca50("XRP", "", 0xFFE7EDF3, TipoMarca50.XRP),
    marca50("XLM", "", 0xFFFFFFFF, TipoMarca50.STELLAR),
    marca50("HBAR", "", 0xFFFFFFFF, TipoMarca50.HEDERA),
    marca50("ZEC", "ⓩ", 0xFFF4B728),
    marca50("USDT", "₮", 0xFF26A17B),
    marca50("USDC", "$", 0xFF2775CA),
    marca50("ADA", "✳", 0xFF3468D1),
    marca50("DOGE", "Ð", 0xFFC2A633),
    marca50("LTC", "Ł", 0xFFA6B9D0),
    marca50("BNB", "◆", 0xFFF0B90B),
    marca50("DOT", "●", 0xFFE6007A),
    marca50("LINK", "⬡", 0xFF2A5ADA),
    marca50("AVAX", "▲", 0xFFE84142),
    marca50("ATOM", "⚛", 0xFF6F7390),
    marca50("UNI", "🦄", 0xFFFF007A),
    marca50("NEAR", "N", 0xFF00EC97),
    marca50("ARB", "A", 0xFF28A0F0),
    marca50("OP", "OP", 0xFFFF0420),
    marca50("SUI", "S", 0xFF4DA2FF),
    marca50("INJ", "INJ", 0xFF00B4D8),
    marca50("POL", "⬟", 0xFF8247E5),
    marca50("MATIC", "⬟", 0xFF8247E5),
    marca50("TRX", "T", 0xFFEB0029),
    marca50("TON", "✈", 0xFF0098EA),
    marca50("SHIB", "S", 0xFFFFA409),
    marca50("PEPE", "P", 0xFF3D8130),
    // Metales, energia, indices y divisas del universo.
    marca50("ORO", "Au", 0xFFF2B84B),
    marca50("PLATA", "Ag", 0xFFC0C8D4),
    marca50("WTI", "", 0xFFF2B84B, TipoMarca50.PETROLEO),
    marca50("NASDAQ", "", 0xFF0096D6, TipoMarca50.NASDAQ),
    marca50("SP500", "S&P", 0xFFFFFFFF, TipoMarca50.SP500),
    marca50("DXY", "$", 0xFF36D17A),
    marca50("USD", "$", 0xFF36D17A),
    // Fase 71: icono del peso mexicano solo MXN, sin $MXN.
    marca50("MXN", "MXN", 0xFF36D17A),
    marca50("USD/MXN", "", 0xFF36D17A, TipoMarca50.DOLAR_PESO),
    // Empresas: marca o monograma oficial reconocible.
    marca50("NVDA", "", 0xFF76B900, TipoMarca50.NVIDIA),
    marca50("AAPL", "", 0xFFE7EDF3, TipoMarca50.APPLE),
    marca50("MSFT", "", 0xFF00A4EF, TipoMarca50.MICROSOFT),
    marca50("META", "", 0xFF0082FB, TipoMarca50.META),
    marca50("TSLA", "T", 0xFFE82127),
    marca50("AMZN", "a", 0xFFFF9900),
    marca50("GOOGL", "G", 0xFF4285F4),
    marca50("GOOG", "G", 0xFF4285F4),
    marca50("AMD", "AMD", 0xFFED1C24),
    marca50("INTC", "intel", 0xFF0068B5),
    marca50("NFLX", "N", 0xFFE50914),
    marca50("DIS", "D", 0xFF113CCF),
    marca50("JPM", "JPM", 0xFF8A6D3B),
    marca50("V", "V", 0xFF1A1F71),
    marca50("MA", "●●", 0xFFEB001B),
    marca50("PYPL", "P", 0xFF003087),
    marca50("CRM", "☁", 0xFF00A1E0),
    marca50("ORCL", "ORACLE", 0xFFC74634),
    marca50("IBM", "IBM", 0xFF0530AD),
    marca50("QCOM", "Q", 0xFF3253DC),
    marca50("AVGO", "A", 0xFFCC092F),
    marca50("COST", "C", 0xFFE31837),
    marca50("WMT", "✳", 0xFFFFC220),
    marca50("HD", "HD", 0xFFF96302),
    marca50("XOM", "X", 0xFFFE000C),
    marca50("CVX", "V", 0xFF009DDC),
    marca50("KO", "Coca", 0xFFF40009),
    marca50("PEP", "●", 0xFF004B93),
    marca50("MCD", "M", 0xFFFFC72C),
    marca50("NKE", "✓", 0xFFFFFFFF),
    marca50("SBUX", "★", 0xFF00704A),
    marca50("UBER", "Uber", 0xFFFFFFFF),
    marca50("ABNB", "A", 0xFFFF5A5F),
    marca50("PLTR", "P", 0xFFFFFFFF),
    marca50("COIN", "C", 0xFF0052FF),
    marca50("MSTR", "M", 0xFFFB4C02),
    marca50("BA", "B", 0xFF0039A6),
    marca50("GE", "GE", 0xFF0870D8),
    marca50("F", "F", 0xFF00274D),
    marca50("GM", "gm", 0xFF017DB7),
    // Fase 54: todos los mercados, sin excepcion.
    marca50("EUR/USD", "€$", 0xFF2E5AAC), marca50("GBP/USD", "£$", 0xFF6A4C93),
    marca50("USD/JPY", "¥$", 0xFFBC002D), marca50("USD/CAD", "C$", 0xFFD80621),
    marca50("AUD/USD", "A$", 0xFF00843D), marca50("USD/CHF", "F$", 0xFFDA291C),
    marca50("EUR/GBP", "€£", 0xFF2E5AAC),
    marca50("GAS", "NG", 0xFF4FA3E0), marca50("COBRE", "Cu", 0xFFB87333),
    marca50("PLATINO", "Pt", 0xFFD6D9DE), marca50("MAIZ", "ZC", 0xFFF2C230),
    marca50("TRIGO", "ZW", 0xFFC89B3C),
    marca50("DOW", "DOW", 0xFF0057B8), marca50("VIX", "VIX", 0xFFF05B61),
    marca50("FTSE", "FTSE", 0xFF012169), marca50("NIKKEI", "日経", 0xFFBC002D),
    marca50("HANG SENG", "恒生", 0xFFC8102E), marca50("IPC", "IPC", 0xFF006341),
    marca50("US10Y", "10Y", 0xFF2E7D32), marca50("US5Y", "5Y", 0xFF43A047),
    marca50("US30Y", "30Y", 0xFF1B5E20), marca50("US3M", "3M", 0xFF66BB6A),
    marca50("TLT", "TLT", 0xFF2E7D32), marca50("IEF", "IEF", 0xFF43A047),
    marca50("SHY", "SHY", 0xFF66BB6A), marca50("LQD", "LQD", 0xFF00838F),
    marca50("HYG", "HYG", 0xFFF9A825),
    marca50("SPY", "SPY", 0xFF0057B8), marca50("QQQ", "QQQ", 0xFF0096D6),
    marca50("DIA", "DIA", 0xFF0057B8), marca50("IWM", "IWM", 0xFF6A4C93),
    marca50("VTI", "VTI", 0xFF96151D), marca50("GLD", "GLD", 0xFFF2B84B),
    marca50("IBIT", "IBIT", 0xFFF7931A), marca50("ETHA", "ETHA", 0xFF627EEA),
    marca50("ARKK", "ARK", 0xFF00A9CE),
    marca50("ES", "ES", 0xFF0057B8), marca50("NQ", "NQ", 0xFF0096D6),
    marca50("YM", "YM", 0xFF0057B8), marca50("RTY", "RTY", 0xFF6A4C93),
    marca50("CL", "CL", 0xFFF2B84B), marca50("GC", "GC", 0xFFF2B84B),
    marca50("SI", "SI", 0xFFC0C8D4), marca50("NG", "NG", 0xFF4FA3E0),
    marca50("VNQ", "VNQ", 0xFF96151D), marca50("XLRE", "XLRE", 0xFF8E6B3F),
    marca50("O", "O", 0xFFC8102E), marca50("AMT", "AMT", 0xFF0057B8),
    marca50("PLD", "PLD", 0xFF003087), marca50("EQIX", "EQIX", 0xFFED1C24),
    marca50("SPG", "SPG", 0xFF8A6D3B), marca50("PSA", "PSA", 0xFFF96302),
    marca50("BIL", "BIL", 0xFF2E7D32), marca50("SGOV", "SGOV", 0xFF43A047),
    marca50("SHV", "SHV", 0xFF66BB6A), marca50("MINT", "MINT", 0xFF00838F),
    marca50("ICSH", "ICSH", 0xFF0057B8), marca50("JPST", "JPST", 0xFF8A6D3B),
    marca50("TFLO", "TFLO", 0xFF2E7D32),
    // Fase 88: empresas de la lista amplia.
    marca50("BRK.B", "B", 0xFF0039A6), marca50("LLY", "Lilly", 0xFFD52B1E),
    marca50("UNH", "U", 0xFF002677), marca50("PG", "P&G", 0xFF003DA5),
    marca50("BAC", "BofA", 0xFF012169), marca50("ADBE", "A", 0xFFED1C24),
    marca50("CSCO", "Cisco", 0xFF1BA0D7), marca50("TXN", "TI", 0xFFCC0000),
    marca50("AMGN", "Amgen", 0xFF0063A3), marca50("HON", "Honeywell", 0xFFEE3124),
    marca50("CAT", "CAT", 0xFFFFCD11), marca50("SHOP", "S", 0xFF96BF48),
    marca50("BABA", "Alibaba", 0xFFFF6A00), marca50("TSM", "TSMC", 0xFFC8102E),
    marca50("ASML", "ASML", 0xFF0F238C), marca50("SAP", "SAP", 0xFF008FD3),
    marca50("NVO", "Novo", 0xFF001965), marca50("AZN", "AstraZeneca", 0xFF830051),
    marca50("SHEL", "Shell", 0xFFFFD500), marca50("TM", "Toyota", 0xFFEB0A1E),
    marca50("SONY", "SONY", 0xFFFFFFFF), marca50("AMX", "AMX", 0xFF00B0F0),
    marca50("WALMEX", "W", 0xFF0071DC), marca50("FEMSA", "FEMSA", 0xFFE31837),
    marca50("CEMEX", "CEMEX", 0xFF003DA5), marca50("GFNORTE", "Banorte", 0xFFEB0029),
).associateBy { it.clave }

private val ALIAS_MARCA_50 = mapOf(
    "BITCOIN" to "BTC", "ETHEREUM" to "ETH", "SOLANA" to "SOL",
    "STELLAR" to "XLM", "HEDERA" to "HBAR", "ZCASH" to "ZEC", "TETHER" to "USDT",
    "CARDANO" to "ADA", "DOGECOIN" to "DOGE", "LITECOIN" to "LTC",
    "POLKADOT" to "DOT", "CHAINLINK" to "LINK", "AVALANCHE" to "AVAX",
    "COSMOS" to "ATOM", "UNISWAP" to "UNI", "TRON" to "TRX",
    "GOLD" to "ORO", "XAU" to "ORO", "GC=F" to "ORO",
    "SILVER" to "PLATA", "XAG" to "PLATA", "SI=F" to "PLATA",
    "PETROLEO" to "WTI", "OIL" to "WTI", "CL=F" to "WTI",
    "NDX" to "NASDAQ", "^IXIC" to "NASDAQ", "NASDAQ COMPOSITE" to "NASDAQ",
    "S&P 500" to "SP500", "S&P500" to "SP500", "SP 500" to "SP500", "SPX" to "SP500", "^GSPC" to "SP500",
    "INDICE DOLAR" to "DXY", "DX-Y.NYB" to "DXY",
    "DOLAR / PESO MEXICANO" to "USD/MXN", "MXN=X" to "USD/MXN",
    "NVIDIA" to "NVDA", "APPLE" to "AAPL", "MICROSOFT" to "MSFT",
    "TESLA" to "TSLA", "AMAZON" to "AMZN", "GOOGLE" to "GOOGL",
    "ALPHABET" to "GOOGL", "NETFLIX" to "NFLX", "DISNEY" to "DIS",
    "PAYPAL" to "PYPL", "SALESFORCE" to "CRM", "ORACLE" to "ORCL",
    "QUALCOMM" to "QCOM", "BROADCOM" to "AVGO", "COSTCO" to "COST",
    "WALMART" to "WMT", "HOME DEPOT" to "HD", "EXXON" to "XOM",
    "CHEVRON" to "CVX", "COCA-COLA" to "KO", "PEPSICO" to "PEP",
    "MCDONALD" to "MCD", "NIKE" to "NKE", "STARBUCKS" to "SBUX",
    "AIRBNB" to "ABNB", "PALANTIR" to "PLTR", "COINBASE" to "COIN",
    "MICROSTRATEGY" to "MSTR", "BOEING" to "BA", "FORD" to "F"
)

private fun normalizarMarca50(texto: String): String = texto.uppercase()
    .replace("Á", "A").replace("É", "E").replace("Í", "I")
    .replace("Ó", "O").replace("Ú", "U").trim()

/** Detecta la marca por simbolo, par, clave de fuente o nombre.
 *  Para un activo nuevo aun no catalogado devuelve su monograma
 *  centrado y oficial=false, sin fingir que es el logo oficial. */
// Fase 92: iconos/marcas guardados y reutilizados; se
// resuelven una vez por simbolo y no se recalculan ni se
// descargan cada vez que la fila vuelve a pintarse.
private val cacheMarcas92 =
    java.util.concurrent.ConcurrentHashMap<String, MarcaOficial50>()

fun marcaOficial50(simboloONombre: String): MarcaOficial50 {
    cacheMarcas92[simboloONombre]?.let { return it }
    val marca = marcaOficial50SinCache(simboloONombre)
    if (cacheMarcas92.size > 400) cacheMarcas92.clear()
    cacheMarcas92[simboloONombre] = marca
    return marca
}

private fun marcaOficial50SinCache(
    simboloONombre: String): MarcaOficial50 {
    val original = normalizarMarca50(simboloONombre)
    CATALOGO_MARCAS_50[original]?.let { return it }
    val limpio = original
        .removeSuffix("/USDT").removeSuffix("/USD")
        .removeSuffix("-USDT").removeSuffix("-USD").trim()
    val clave = ALIAS_MARCA_50[limpio]
        ?: ALIAS_MARCA_50[limpio.substringBefore("·").trim()]
        ?: limpio.substringBefore(" ").substringBefore("·").trim()
    return CATALOGO_MARCAS_50[limpio] ?: CATALOGO_MARCAS_50[clave]
        ?: MarcaOficial50(clave, clave.take(2).ifBlank { "?" },
            0xFFF2B84B, oficial = false)
}


/** Color del punto del radar: verde alcista, rojo bajista.
 *  El halo y la linea que recorre los puntos son naranja. */
fun colorPuntoRadar50(variacion24h: Double?): Long =
    if ((variacion24h ?: 0.0) >= 0.0) 0xFF36D17A else 0xFFF05B61
