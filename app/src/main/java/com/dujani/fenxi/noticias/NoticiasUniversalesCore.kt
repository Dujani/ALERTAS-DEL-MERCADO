// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias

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
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
/** Fase 65: Noticias universales de todo el mercado.
 *  Detecta que mercado, divisa, criptomoneda, materia prima,
 *  indice o empresa afecta cada noticia, ordenado por peso de
 *  menciones (titular x3, resumen x1). Semaforo: ROJO el que
 *  mas afecta, AMARILLO los que afectan menos. Sin activo
 *  detectado no se manda a BTC ni a ningun expediente ajeno. */
data class Afectado65(
    val def: AssetDef?, val mercado: String, val simbolo: String,
    val nombre: String, val puntos: Int, val semaforo: String
)

object NoticiasUniversalesCore {
    val mercados: List<String> get() = Mercados54.lista.map { it.titulo }

    private fun defExtra(simbolo: String, nombre: String, clave: String) =
        AssetDef("m65-" + simbolo.lowercase(), simbolo, nombre,
            Categoria.ACCIONES, "Yahoo Finance", clave, 2, "USD")

    /** Alias sin acentos por simbolo: empresas y nombres comunes
     *  de todo el mercado, no solo cripto. */
    private val ALIAS: Map<String, List<String>> = mapOf(
        "BTC" to listOf("bitcoin", "btc", "satoshi"),
        "ETH" to listOf("ethereum", "ether", "eth", "vitalik"),
        "SOL" to listOf("solana", "sol"),
        "XRP" to listOf("xrp", "ripple"),
        "ADA" to listOf("cardano", "ada"),
        "DOGE" to listOf("dogecoin", "doge"),
        "LINK" to listOf("chainlink", "link"),
        "AVAX" to listOf("avalanche", "avax"),
        "HBAR" to listOf("hedera", "hbar"),
        // Fase 94: ZEC y resto cripto del catalogo.
        "ZEC" to listOf("zcash", "zec"),
        "BNB" to listOf("bnb", "binance coin"),
        "USDT" to listOf("tether", "usdt"),
        "USDC" to listOf("usdc", "usd coin"),
        "TON" to listOf("toncoin", "ton"),
        "TRX" to listOf("tron", "trx"),
        "DOT" to listOf("polkadot", "dot"),
        "LTC" to listOf("litecoin", "ltc"),
        "BCH" to listOf("bitcoin cash", "bch"),
        "NEAR" to listOf("near protocol", "near"),
        "UNI" to listOf("uniswap", "uni"),
        "APT" to listOf("aptos", "apt"),
        "ARB" to listOf("arbitrum", "arb"),
        "FIL" to listOf("filecoin", "fil"),
        "ATOM" to listOf("cosmos", "atom"),
        "SUI" to listOf("sui"),
        "INJ" to listOf("injective", "inj"),
        "PEPE" to listOf("pepe"),
        "SHIB" to listOf("shiba inu", "shib"),
        "POL" to listOf("polygon", "matic", "pol"),
        "XLM" to listOf("stellar", "xlm", "lumens"),
        "AAPL" to listOf("apple", "aapl", "iphone", "tim cook"),
        "MSFT" to listOf("microsoft", "msft", "satya nadella", "azure"),
        "NVDA" to listOf("nvidia", "nvda", "jensen huang"),
        "AMZN" to listOf("amazon", "amzn", "andy jassy"),
        "GOOGL" to listOf("google", "alphabet", "googl", "deepmind",
            "gemini", "sundar pichai", "youtube"),
        "META" to listOf("meta", "facebook", "instagram", "whatsapp",
            "zuckerberg"),
        "TSLA" to listOf("tesla", "tsla", "elon musk"),
        "JPM" to listOf("jpmorgan", "jp morgan", "jpm", "jamie dimon"),
        "COIN" to listOf("coinbase", "coin", "brian armstrong"),
        "MSTR" to listOf("strategy", "microstrategy", "michael saylor"),
        "EUR/USD" to listOf("euro", "eur/usd", "banco central europeo",
            "bce", "ecb", "lagarde"),
        "GBP/USD" to listOf("libra esterlina", "gbp/usd", "banco de inglaterra"),
        "USD/JPY" to listOf("yen", "usd/jpy", "banco de japon"),
        "USD/MXN" to listOf("peso mexicano", "usd/mxn", "banxico",
            "superpeso", "mexico", "mexicano", "mexicana"),
        "USD" to listOf("dolar", "dollar", "dxy", "reserva federal",
            "federal reserve", "fomc", "powell", "fed"),
        "ORO" to listOf("oro", "gold", "xau", "lingote"),
        "PLATA" to listOf("plata", "silver", "xag"),
        "WTI" to listOf("petroleo", "oil", "wti", "brent", "crude",
            "opep", "opec", "gasolina"),
        "GAS" to listOf("gas natural", "natural gas"),
        "COBRE" to listOf("cobre", "copper"),
        "PLATINO" to listOf("platino", "platinum"),
        "MAIZ" to listOf("maiz", "corn"),
        "TRIGO" to listOf("trigo", "wheat", "granos"),
        "S&P 500" to listOf("s&p 500", "s&p500", "sp500",
            "standard & poor", "wall street"),
        "NASDAQ" to listOf("nasdaq"),
        "DOW" to listOf("dow jones", "dow"),
        "VIX" to listOf("vix", "volatilidad"),
        "FTSE" to listOf("ftse", "londres"),
        "NIKKEI" to listOf("nikkei", "tokio"),
        "HANG SENG" to listOf("hang seng", "hong kong"),
        "IPC" to listOf("ipc", "bolsa mexicana", "bmv"),
        "US10Y" to listOf("bono del tesoro", "bonos del tesoro",
            "rendimiento del tesoro", "treasury", "us10y", "bonos"),
        "SPY" to listOf("spy", "etf del s&p"),
        "QQQ" to listOf("qqq", "etf del nasdaq"),
        "IBIT" to listOf("ibit", "etf de bitcoin", "bitcoin etf"),
        "ETHA" to listOf("etha", "etf de ethereum", "ethereum etf"),
        "VNQ" to listOf("reits", "bienes raices cotizados",
            "sector inmobiliario")
    )

    // Fase 116: catalogo y alias se construyen una sola
    // vez y se reutilizan en cada noticia; antes se
    // reconstruia entero por expediente.
    private data class EntradaCatalogo116(
        val def: AssetDef, val mercado: String,
        val alias: List<String>)
    private val catalogo116: List<EntradaCatalogo116> by lazy {
        catalogo().map { (def, mercado) ->
            EntradaCatalogo116(def, mercado,
                ALIAS[def.simbolo.uppercase()]
                    ?: listOf(sinAcentos(def.nombre),
                        def.simbolo.lowercase()))
        }
    }

    private fun catalogo(): List<Pair<AssetDef, String>> {
        val deMercados = Mercados54.lista.flatMap { m ->
            m.activos.map { it to m.titulo } }
        val principales = ACTIVOS.map { d ->
            d to when (d.categoria) {
                Categoria.CRIPTO -> "CRIPTO"
                Categoria.METALES, Categoria.ENERGIA -> "MATERIAS PRIMAS"
                Categoria.INDICES -> "INDICES"
                Categoria.DIVISAS -> "FOREX"
                Categoria.ACCIONES -> "ACCIONES"
            }
        }
        val extras = listOf(
            defExtra("COIN", "Coinbase", "COIN") to "ACCIONES",
            defExtra("MSTR", "Strategy", "MSTR") to "ACCIONES")
        // Un simbolo una sola vez: manda el activo principal
        // (BTC de Kraken) sobre el duplicado de Mercados54.
        val vistos = HashSet<String>()
        return (principales + extras + deMercados).filter {
            vistos.add(it.first.simbolo.uppercase()) }
    }

    private fun contiene(texto: String, alias: String): Boolean =
        // Fase 116: sin compilar patron por alias.
        Patrones116.contienePalabra(texto, alias)

    // Fase 92: cache de afectados; detectar el mercado de
    // cada noticia con expresiones regulares sobre todo el
    // catalogo en cada pintado congelaba Noticias. Se
    // reutiliza mientras la noticia no cambie.
    private val cacheAfectados =
        java.util.concurrent.ConcurrentHashMap<String, List<Afectado65>>()

    /** Afectados ordenados: el primero es el que mas afecta. */
    fun afectados(e: Expediente): List<Afectado65> {
        val claveCache = e.id + "|" + e.titulo.hashCode() + "|" +
            e.items.size + "|" + e.ultimaPublicacionEn
        cacheAfectados[claveCache]?.let { return it }
        val resultado = afectadosSinCache(e)
        if (cacheAfectados.size > 200) cacheAfectados.clear()
        cacheAfectados[claveCache] = resultado
        return resultado
    }

    private fun afectadosSinCache(e: Expediente): List<Afectado65> {
        val titulo = sinAcentos(e.titulo + " " +
            e.items.joinToString(" ") { it.tituloMostrado })
        val resumen = sinAcentos(e.items.joinToString(" ") {
            it.resumenMostrado })
        val titular = sinAcentos(e.titulo)
        val crudos = catalogo116.mapNotNull { entrada ->
            val def = entrada.def
            val mercado = entrada.mercado
            val alias = entrada.alias
            var puntos = 0
            alias.forEach { a ->
                if (contiene(titulo, a)) puntos += 3
                if (contiene(resumen, a)) puntos += 1
            }
            // Fase 117: en noticia regulatoria el activo
            // enlazado por el feed no inventa mercado: solo
            // cuenta si el activo aparece en titular/resumen.
            val esRegulatoria117 =
                e.clasificacion.actor == TipoActor.REGULADOR ||
                    e.clasificacion.acontecimiento ==
                        TipoAcontecimiento.REGULACION
            if (def.id in e.activos &&
                (!esRegulatoria117 || puntos > 0)) puntos += 2
            // Fase 94: a igual puntos manda el activo que
            // aparece primero en el titular, el sujeto de la
            // noticia (Zcash antes que bitcoin en el titular
            // de Anthropic), no el orden del catalogo.
            val posicion = alias.map { a ->
                Patrones116.posicionPalabra(titular, a)
                    .takeIf { it >= 0 } ?: Int.MAX_VALUE
            }.minOrNull() ?: Int.MAX_VALUE
            if (puntos <= 0) null
            else Afectado65(def, mercado, def.simbolo, def.nombre,
                puntos, "AMARILLO") to posicion
        }.sortedWith(compareByDescending<Pair<Afectado65, Int>> {
            it.first.puntos }.thenBy { it.second })
            .map { it.first }
        val maximo = crudos.firstOrNull()?.puntos ?: return emptyList()
        return crudos.map {
            if (it.puntos == maximo) it.copy(semaforo = "ROJO") else it }
    }

    /** Mercado (de la lista Mercados) al que pertenece la noticia:
     *  el del afectado principal; sin afectado, null. */
    fun mercadoDe(e: Expediente): String? = afectados(e).firstOrNull()?.mercado

    fun perteneceAMercado(e: Expediente, mercado: String): Boolean =
        afectados(e).any { it.mercado == mercado }

    /** Etiqueta de quien publico: fuente(s) y quien declara. */
    fun quienPublico(e: Expediente): String {
        val fuentes = e.fuentes.joinToString(" · ")
            .ifBlank { "SIN FUENTE IDENTIFICADA" }
        val quien = e.clasificacion.quien?.takeIf { it.isNotBlank() }
        return if (quien != null) "PUBLICO: $fuentes · DECLARA: $quien"
        else "PUBLICO: $fuentes"
    }

    /** Resumen extenso y especifico construido solo con los datos
     *  reales del expediente: titular, resumenes de las fuentes,
     *  afectados con semaforo, estado, tono y clasificacion.
     *  No inventa hechos ni reproduce articulos completos. */
    fun resumenExtenso(e: Expediente): String {
        val af = afectados(e)
        val partes = ArrayList<String>()
        partes += "QUE PASO: " + e.titulo.trim().trimEnd('.') + "."
        val resumenes = e.items.map { it.resumenMostrado.trim() }
            .filter { it.length > 40 }.distinct().take(3)
        if (resumenes.isNotEmpty())
            partes += "DETALLE DE LAS FUENTES: " +
                resumenes.joinToString(" ") {
                    it.trim().trimEnd('.') + "." }
        if (af.isNotEmpty()) {
            val principal = af.first()
            partes += "MERCADO QUE MAS AFECTA (ROJO): " +
                principal.simbolo + " · " + principal.nombre +
                " · " + principal.mercado + "."
            val resto = af.drop(1)
            if (resto.isNotEmpty())
                partes += "TAMBIEN AFECTA (AMARILLO): " +
                    resto.joinToString(", ") {
                        it.simbolo + " (" + it.mercado + ")" } + "."
        } else {
            partes += "MERCADO AFECTADO: aun sin activo concreto " +
                "detectado en el titular ni en el resumen; no se " +
                "asigna a BTC ni a ningun mercado al azar."
        }
        // Fase 117: analisis regulatorio solo con datos del
        // expediente, sin mercado inventado ni causalidad.
        if (e.clasificacion.actor == TipoActor.REGULADOR ||
            e.clasificacion.acontecimiento ==
                TipoAcontecimiento.REGULACION) {
            partes += "ANALISIS REGULATORIO: actor " +
                e.clasificacion.actor.etiqueta +
                (e.clasificacion.quien?.let { " ($it)" } ?: "") +
                ", acontecimiento " +
                e.clasificacion.acontecimiento.etiqueta +
                ", verificacion " + e.estado.etiqueta + ". " +
                if (af.isEmpty())
                    "Sin mercado concreto detectado en el " +
                        "titular ni en el resumen: no se asigna " +
                        "ningun mercado ni activo al azar; es " +
                        "contexto regulatorio, no una senal de " +
                        "compra o venta."
                else
                    "Mercado solo el detectado en el texto: " +
                        af.joinToString(", ") {
                            it.simbolo + " (" + it.mercado + ")" } +
                        ". La reaccion de precio se mide, no " +
                        "se afirma causalidad."
        }
        partes += "QUIEN LO PUBLICO: " + e.fuentes.joinToString(", ") +
            (e.clasificacion.quien?.let { "; declara $it" } ?: "") +
            ". Actor: " + e.clasificacion.actor.etiqueta +
            ". Acontecimiento: " +
            e.clasificacion.acontecimiento.etiqueta + "."
        partes += "VERIFICACION: " + e.estado.etiqueta + ". " +
            e.motivoEstado
        partes += "TONO: " + e.tono + " (orientativo, no es un " +
            "hecho ni una prediccion; coincidir en el tiempo no " +
            "prueba causalidad)."
        if (e.contradicciones.isNotEmpty())
            partes += "CIFRAS EN CONTRASTE: " +
                e.contradicciones.joinToString(" ")
        return partes.joinToString("\n\n")
    }
}
