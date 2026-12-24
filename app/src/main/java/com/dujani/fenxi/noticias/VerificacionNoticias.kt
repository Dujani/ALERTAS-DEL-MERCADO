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
import java.text.Normalizer
import java.util.Locale
import kotlin.math.abs

// ---------- Verificación de noticias (fase 3) ----------
// Todo el análisis de esta fase es local y determinista: diccionarios y
// reglas visibles. No es IA y no se presenta como tal (la IA llega en la
// fase 6). Los estados describen cuánto contraste hay entre fuentes,
// nunca certifican que un hecho sea verdad absoluta.

enum class EstadoVerificacion(val etiqueta: String, val descripcion: String) {
    CONFIRMADA(
        "Confirmada",
        "Fuente primaria oficial, o dos o más fuentes independientes que " +
            "coinciden en lo esencial sin cifras contradictorias."
    ),
    PARCIAL(
        "Parcialmente confirmada",
        "Hay contraste entre fuentes, pero con cifras que difieren o una " +
            "coincidencia solo parcial: falta cerrar el detalle."
    ),
    EN_DESARROLLO(
        "En desarrollo",
        "Noticia reciente marcada como última hora por su fuente y todavía " +
            "sin contraste suficiente de otras fuentes."
    ),
    NO_VERIFICADA(
        "No verificada",
        "Una sola fuente por ahora. Puede ser cierta, pero la app aún no " +
            "tiene con qué contrastarla."
    ),
    DESMENTIDA(
        "Desmentida",
        "Una fuente del expediente niega explícitamente el hecho. " +
            "Nunca se marca así solo por falta de confirmación."
    );

    /** Orden para el nivel mínimo de las alertas de noticias. */
    val rango: Int
        get() = when (this) {
            NO_VERIFICADA -> 0
            EN_DESARROLLO -> 1
            PARCIAL -> 2
            CONFIRMADA -> 3
            DESMENTIDA -> -1
        }
}

data class Expediente(
    val id: String,
    val titulo: String,
    val items: List<NewsItem>,
    val estado: EstadoVerificacion,
    val motivoEstado: String,
    val activos: List<String>,
    val entidades: List<String>,
    val tono: String,
    val contradicciones: List<String>,
    val republicada: Boolean,
    val categorias: List<String>,
    val primeraVistaEn: Long,
    val ultimaPublicacionEn: Long,
    val transiciones: List<Pair<Long, EstadoVerificacion>>,
    /** Clasificación por actor y acontecimiento (0.4.2). */
    val clasificacion: ClasificacionNoticia = ClasificacionNoticia()
) {
    val fuentes: List<String> get() = items.map { it.fuente }.distinct()
    val hayPrimaria: Boolean get() = items.any { it.primaria }
}

/** Quita acentos y pasa a minúsculas para comparar textos ES/EN. */
fun sinAcentos(t: String): String =
    Normalizer.normalize(t.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")

private val PALABRAS_VACIAS = setOf(
    // Español
    "de", "la", "el", "en", "y", "a", "los", "del", "las", "un", "una", "por",
    "con", "no", "se", "su", "al", "es", "lo", "como", "mas", "pero", "sus",
    "le", "ya", "o", "este", "esta", "esto", "que", "para", "tras", "ante",
    "sobre", "entre", "desde", "hasta", "sin", "son", "fue", "han", "ser",
    // Inglés
    "the", "of", "to", "and", "in", "is", "for", "on", "with", "as", "by",
    "at", "from", "an", "be", "this", "that", "it", "are", "was", "were",
    "will", "has", "have", "its", "after", "over", "amid", "says", "say",
    "new", "more", "than", "into", "out", "up", "down", "about"
)

/** Palabras demasiado comunes en titulares financieros para agrupar solas. */
private val PALABRAS_COMUNES = setOf(
    "bitcoin", "btc", "ethereum", "eth", "crypto", "cripto", "criptomoneda",
    "criptomonedas", "market", "mercado", "mercados", "price", "precio",
    "prices", "precios", "stock", "stocks", "acciones", "dollar", "dolar",
    "gold", "oro", "oil", "petroleo", "fed", "bank", "banco", "rate",
    "rates", "tasas", "tasa", "inflation", "inflacion", "trading",
    "investors", "inversores", "wall", "street", "global", "world",
    "mundo", "economia", "economy", "financial", "financiero", "news",
    "noticias", "hoy", "today", "week", "semana", "year", "ano", "2026",
    "2025", "million", "millones", "billion", "record", "high", "low",
    "rises", "falls", "sube", "baja", "cae", "gana", "pierde"
)

fun tokensSignificativos(texto: String): Set<String> =
    sinAcentos(texto).replace(Regex("[^a-z0-9 ]"), " ")
        .split(Regex("\\s+"))
        .filter { it.length >= 3 && it !in PALABRAS_VACIAS }
        .toSet()

/** Similitud de Jaccard entre los tokens significativos de dos títulos. */
fun similitudTitulos(a: String, b: String): Double {
    val ta = tokensSignificativos(a)
    val tb = tokensSignificativos(b)
    if (ta.isEmpty() || tb.isEmpty()) return 0.0
    val union = (ta union tb).size
    return if (union == 0) 0.0 else (ta intersect tb).size.toDouble() / union
}

// ---------- Diccionario local de entidades y activos ----------

/** Alias (sin acentos) -> id de activo prioritario. */
private val ALIAS_ACTIVOS: Map<String, List<String>> = mapOf(
    "btc" to listOf("bitcoin", "btc", "satoshi"),
    "eth" to listOf("ethereum", "ether", "eth", "vitalik"),
    "xrp" to listOf("xrp", "ripple"),
    "xlm" to listOf("stellar", "xlm", "lumens"),
    "hbar" to listOf("hedera", "hbar"),
    // Fase 94: ZEC/Zcash y el resto de criptomonedas del
    // catalogo en los alias, para que el activo principal
    // sea el del titular (la noticia de Zcash de Anthropic
    // se encabezaba BTC porque ZEC no estaba aqui).
    "zec" to listOf("zcash", "zec"),
    "sol" to listOf("solana", "sol"),
    "ada" to listOf("cardano", "ada"),
    "doge" to listOf("dogecoin", "doge"),
    "link" to listOf("chainlink", "link"),
    "avax" to listOf("avalanche", "avax"),
    "bnb" to listOf("bnb", "binance coin"),
    "usdt" to listOf("tether", "usdt"),
    "usdc" to listOf("usdc", "usd coin"),
    "ton" to listOf("toncoin", "ton"),
    "trx" to listOf("tron", "trx"),
    "dot" to listOf("polkadot", "dot"),
    "ltc" to listOf("litecoin", "ltc"),
    "bch" to listOf("bitcoin cash", "bch"),
    "near" to listOf("near protocol", "near"),
    "uni" to listOf("uniswap", "uni"),
    "apt" to listOf("aptos", "apt"),
    "arb" to listOf("arbitrum", "arb"),
    "op" to listOf("optimism", "op"),
    "fil" to listOf("filecoin", "fil"),
    "atom" to listOf("cosmos", "atom"),
    "sui" to listOf("sui"),
    "inj" to listOf("injective", "inj"),
    "pepe" to listOf("pepe"),
    "shib" to listOf("shiba inu", "shib"),
    "pol" to listOf("polygon", "matic", "pol"),
    "oro" to listOf("oro", "gold", "xau", "lingote"),
    "plata" to listOf("plata", "silver", "xag"),
    "petroleo" to listOf(
        "petroleo", "oil", "wti", "brent", "crude", "opep", "opec"
    ),
    "nasdaq" to listOf("nasdaq"),
    "sp500" to listOf("s&p 500", "s&p500", "sp500", "standard & poor"),
    "usd" to listOf("dolar", "dollar", "dxy", "billete verde"),
    "mxn" to listOf("peso mexicano", "mxn", "usd/mxn", "banxico", "superpeso"),
    "nvda" to listOf("nvidia", "nvda", "jensen huang")
)

/** Entidades conocidas: empresas, organismos y países relevantes. */
private val ENTIDADES_CONOCIDAS: List<Pair<String, List<String>>> = listOf(
    "Kraken" to listOf("kraken", "payward"),
    "Coinbase" to listOf("coinbase"),
    "Binance" to listOf("binance"),
    "BlackRock" to listOf("blackrock"),
    "Strategy" to listOf("microstrategy", "michael saylor"),
    "Tesla" to listOf("tesla", "elon musk"),
    "Nvidia" to listOf("nvidia"),
    "Apple" to listOf("apple"),
    "Microsoft" to listOf("microsoft"),
    "OpenAI" to listOf("openai", "chatgpt"),
    "Anthropic" to listOf("anthropic", "claude"),
    "Reserva Federal" to listOf("reserva federal", "federal reserve", "fomc", "powell"),
    "BCE" to listOf("banco central europeo", "european central bank", "ecb", "lagarde"),
    "Banxico" to listOf("banxico", "banco de mexico"),
    "SEC" to listOf("sec", "securities and exchange commission"),
    "CFTC" to listOf("cftc"),
    "FMI" to listOf("fmi", "imf", "fondo monetario"),
    "OPEP" to listOf("opep", "opec"),
    "Trump" to listOf("trump"),
    "China" to listOf("china", "pekin", "beijing"),
    "Rusia" to listOf("rusia", "russia", "moscu", "moscow", "putin"),
    "Ucrania" to listOf("ucrania", "ukraine", "kiev", "kyiv"),
    "Irán" to listOf("iran", "teheran", "tehran"),
    "Israel" to listOf("israel", "gaza"),
    "México" to listOf("mexico", "mexicano", "mexicana"),
    "EE. UU." to listOf("estados unidos", "united states", "washington", "eeuu"),
    "Unión Europea" to listOf("union europea", "european union", "bruselas", "brussels"),
    "Ethereum Foundation" to listOf("ethereum foundation"),
    "ARK" to listOf("ark invest", "cathie wood")
)

private fun contieneAlias(textoSinAcentos: String, alias: String): Boolean {
    val patron = Regex("(?<![a-z0-9])" + Regex.escape(alias) + "(?![a-z0-9])")
    return patron.containsMatchIn(textoSinAcentos)
}

/** Activos prioritarios mencionados en título+resumen (diccionario local). */
fun activosEnTexto(texto: String): List<String> {
    val t = sinAcentos(texto)
    return ALIAS_ACTIVOS.entries
        .filter { (_, alias) -> alias.any { contieneAlias(t, it) } }
        .map { it.key }
}

/** Entidades conocidas mencionadas en título+resumen (diccionario local). */
fun entidadesEnTexto(texto: String): List<String> {
    val t = sinAcentos(texto)
    return ENTIDADES_CONOCIDAS
        .filter { (_, alias) -> alias.any { contieneAlias(t, it) } }
        .map { it.first }
}

// ---------- Tono orientativo por léxico ----------

private val TONO_POSITIVO = setOf(
    "sube", "suben", "subida", "gana", "ganan", "avanza", "avanzan",
    "rebota", "repunta", "maximo", "record", "alcista", "optimismo",
    "crece", "crecimiento", "supera", "impulsa", "rally", "rises", "rise",
    "gains", "gain", "surges", "surge", "soars", "jumps", "rebounds",
    "bullish", "record", "growth", "beats", "strong", "rally", "boost"
)
private val TONO_NEGATIVO = setOf(
    "cae", "caen", "caida", "baja", "bajan", "pierde", "pierden",
    "desploma", "desplome", "minimo", "bajista", "miedo", "temor",
    "crisis", "riesgo", "amenaza", "ataque", "hackeo", "robo", "fraude",
    "falls", "fall", "drops", "drop", "slides", "plunges", "bearish",
    "fear", "crash", "hack", "attack", "risk", "threat", "weak", "losses"
)

/** Tono léxico orientativo: no es un hecho ni una predicción. */
fun tonoOrientativo(texto: String): String {
    val tokens = tokensSignificativos(texto)
    val pos = tokens.count { it in TONO_POSITIVO }
    val neg = tokens.count { it in TONO_NEGATIVO }
    return when {
        pos > 0 && neg > 0 && abs(pos - neg) <= 1 -> "Mixto"
        pos > neg -> "Positivo"
        neg > pos -> "Negativo"
        else -> "Neutro"
    }
}

// ---------- Contradicciones de cifras ----------

private data class Cifra(val tipo: String, val valor: Double, val texto: String)

private fun cifrasEn(texto: String): List<Cifra> {
    val t = sinAcentos(texto)
    val cifras = ArrayList<Cifra>()
    Regex("""(\d+(?:[.,]\d+)?)\s*(%|por ciento|percent)""").findAll(t).forEach { m ->
        m.groupValues[1].replace(",", ".").toDoubleOrNull()?.let { v ->
            cifras += Cifra("porcentaje", v, "${m.groupValues[1]} %")
        }
    }
    Regex("""(?:\$|usd|dolares?)\s*(\d+(?:[.,]\d+)?)\s*(mil millones|millones|billion|million|bn|m)?\b""")
        .findAll(t).forEach { m ->
            val base = m.groupValues[1].replace(",", ".").toDoubleOrNull() ?: return@forEach
            val factor = when (m.groupValues[2]) {
                "mil millones", "billion", "bn" -> 1_000_000_000.0
                "millones", "million", "m" -> 1_000_000.0
                else -> 1.0
            }
            cifras += Cifra("dinero", base * factor, m.value.trim())
        }
    return cifras
}

/**
 * Posibles contradicciones: dos fuentes del mismo expediente citan cifras
 * del mismo tipo que difieren de forma clara. Se muestran ambas sin
 * elegir cuál es la buena.
 */
fun contradiccionesEntre(items: List<NewsItem>): List<String> {
    val resultado = ArrayList<String>()
    for (i in items.indices) {
        for (j in i + 1 until items.size) {
            val a = items[i]
            val b = items[j]
            if (a.fuente == b.fuente) continue
            val cifrasA = cifrasEn(a.titulo + " " + a.resumen)
            val cifrasB = cifrasEn(b.titulo + " " + b.resumen)
            for (ca in cifrasA) {
                for (cb in cifrasB) {
                    if (ca.tipo != cb.tipo) continue
                    val difieren = when (ca.tipo) {
                        "porcentaje" -> abs(ca.valor - cb.valor) > 2.0
                        else -> {
                            val mayor = maxOf(abs(ca.valor), abs(cb.valor))
                            mayor > 0 && abs(ca.valor - cb.valor) / mayor > 0.25
                        }
                    }
                    if (difieren) {
                        val texto = "${a.fuente} cita «${ca.texto}» y ${b.fuente} cita " +
                            "«${cb.texto}» (${ca.tipo}): verificar cuál corresponde."
                        if (texto !in resultado) resultado += texto
                    }
                }
            }
        }
    }
    return resultado.take(4)
}

// ---------- Estado de verificación ----------

private val FRASES_DESMENTIDO = listOf(
    "desmiente", "desmintio", "niega", "negaron", "es falso", "rumor falso",
    "no es cierto", "fake news", "denies", "denied", "debunks", "debunked",
    "false claim", "not true", "hoax"
)

private val FRASES_ULTIMA_HORA = listOf(
    "ultima hora", "breaking", "en desarrollo", "developing", "urgente",
    "just in", "live updates", "en directo"
)

fun contieneDesmentido(item: NewsItem): Boolean {
    val t = sinAcentos(item.titulo + " " + item.resumen)
    return FRASES_DESMENTIDO.any { it in t }
}

private fun esUltimaHora(item: NewsItem): Boolean {
    val t = sinAcentos(item.titulo)
    return FRASES_ULTIMA_HORA.any { it in t }
}

/** Estado y motivo a partir de los ítems conocidos hasta ese momento. */
fun evaluarEstado(items: List<NewsItem>, ahoraMs: Long): Pair<EstadoVerificacion, String> {
    if (items.isEmpty()) return EstadoVerificacion.NO_VERIFICADA to "Sin fuentes todavía."
    val desmentido = items.firstOrNull { contieneDesmentido(it) }
    if (desmentido != null && (items.size > 1 || desmentido.primaria)) {
        return EstadoVerificacion.DESMENTIDA to
            "${desmentido.fuente} niega explícitamente el hecho en su titular o resumen."
    }
    val primaria = items.firstOrNull { it.primaria }
    if (primaria != null) {
        return EstadoVerificacion.CONFIRMADA to
            "Lo publica la fuente primaria oficial ${primaria.fuente}."
    }
    val fuentes = items.map { it.fuente }.distinct()
    if (fuentes.size >= 2) {
        val contradicciones = contradiccionesEntre(items)
        // Coincidencia en lo esencial: algún par de titulares se parece mucho.
        var mejorSimilitud = 0.0
        for (i in items.indices) for (j in i + 1 until items.size) {
            if (items[i].fuente != items[j].fuente) {
                mejorSimilitud = maxOf(
                    mejorSimilitud, similitudTitulos(items[i].titulo, items[j].titulo)
                )
            }
        }
        return when {
            contradicciones.isNotEmpty() -> EstadoVerificacion.PARCIAL to
                "${fuentes.size} fuentes (${fuentes.joinToString()}) cuentan el hecho, " +
                    "pero con cifras que difieren."
            mejorSimilitud >= 0.25 -> EstadoVerificacion.CONFIRMADA to
                "${fuentes.size} fuentes independientes (${fuentes.joinToString()}) " +
                    "coinciden en lo esencial."
            else -> EstadoVerificacion.PARCIAL to
                "${fuentes.size} fuentes (${fuentes.joinToString()}) hablan del mismo " +
                    "acontecimiento, pero sus titulares coinciden solo en parte."
        }
    }
    val unico = items.first()
    val edadHoras = if (unico.publicadoEn > 0) {
        (ahoraMs - unico.publicadoEn) / 3_600_000L
    } else Long.MAX_VALUE
    return if (esUltimaHora(unico) && edadHoras <= 12) {
        EstadoVerificacion.EN_DESARROLLO to
            "${unico.fuente} lo marca como última hora y aún no hay otra fuente que lo contraste."
    } else {
        EstadoVerificacion.NO_VERIFICADA to
            "Por ahora solo lo cuenta ${unico.fuente}; falta contraste de otra fuente."
    }
}

// ---------- Agrupación en expedientes ----------

/**
 * ¿Cuentan dos ítems el mismo acontecimiento? Umbral transparente:
 * similitud de Jaccard de títulos >= 0,45, o >= 0,25 compartiendo al
 * menos 3 palabras significativas, una entidad conocida y una palabra
 * poco común; siempre dentro de una ventana de 72 horas.
 */
fun mismoAcontecimiento(a: NewsItem, b: NewsItem): Boolean {
    if (a.enlace == b.enlace) return true
    if (a.publicadoEn > 0 && b.publicadoEn > 0 &&
        abs(a.publicadoEn - b.publicadoEn) > 72 * 3_600_000L
    ) return false
    if (normalizarTitulo(a.titulo) == normalizarTitulo(b.titulo) &&
        a.titulo.isNotBlank()
    ) return true
    val similitud = similitudTitulos(a.titulo, b.titulo)
    if (similitud >= 0.45) return true
    if (similitud < 0.25) return false
    val compartidos = tokensSignificativos(a.titulo) intersect tokensSignificativos(b.titulo)
    if (compartidos.size < 3) return false
    if (compartidos.all { it in PALABRAS_COMUNES }) return false
    val entidadesA = entidadesEnTexto(a.titulo + " " + a.resumen).toSet()
    val entidadesB = entidadesEnTexto(b.titulo + " " + b.resumen).toSet()
    val activosA = activosEnTexto(a.titulo).toSet()
    val activosB = activosEnTexto(b.titulo).toSet()
    return (entidadesA intersect entidadesB).isNotEmpty() ||
        (activosA intersect activosB).isNotEmpty()
}

/** Republicada: se vio por primera vez mucho después de publicarse. */
fun esRepublicada(item: NewsItem): Boolean =
    item.publicadoEn > 0 && item.primeraVistaEn > 0 &&
        item.primeraVistaEn - item.publicadoEn > 36 * 3_600_000L

private fun construirExpediente(items: List<NewsItem>, ahoraMs: Long): Expediente {
    val ordenados = items.sortedByDescending {
        if (it.publicadoEn > 0) it.publicadoEn else it.primeraVistaEn
    }
    val representante = ordenados.firstOrNull { it.primaria } ?: ordenados.first()
    val (estado, motivo) = evaluarEstado(ordenados, ahoraMs)
    val textoCompleto = ordenados.joinToString(" ") { it.titulo + " " + it.resumen }
    // Línea de tiempo: estado recalculado al llegar cada fuente.
    val porLlegada = items.sortedBy {
        if (it.primeraVistaEn > 0) it.primeraVistaEn else it.publicadoEn
    }
    val transiciones = ArrayList<Pair<Long, EstadoVerificacion>>()
    val acumulados = ArrayList<NewsItem>()
    for (item in porLlegada) {
        acumulados += item
        val estadoParcial = evaluarEstado(acumulados, ahoraMs).first
        val cuando = if (item.primeraVistaEn > 0) item.primeraVistaEn else item.publicadoEn
        if (transiciones.lastOrNull()?.second != estadoParcial) {
            transiciones += cuando to estadoParcial
        }
    }
    return Expediente(
        id = normalizarTitulo(representante.titulo).take(90)
            .ifEmpty { representante.enlace },
        titulo = representante.tituloMostrado,
        items = ordenados,
        estado = estado,
        motivoEstado = motivo,
        activos = activosEnTexto(textoCompleto),
        entidades = entidadesEnTexto(textoCompleto),
        tono = tonoOrientativo(representante.titulo + " " + representante.resumen),
        contradicciones = contradiccionesEntre(ordenados),
        republicada = ordenados.any { esRepublicada(it) },
        categorias = ordenados.map { it.categoria }.distinct(),
        primeraVistaEn = items.map { it.primeraVistaEn }.filter { it > 0 }
            .minOrNull() ?: 0L,
        ultimaPublicacionEn = items.map { it.publicadoEn }.maxOrNull() ?: 0L,
        transiciones = transiciones,
        clasificacion = clasificarExpediente(ordenados)
    )
}

/**
 * Agrupa ítems en expedientes por acontecimiento. Primero deduplica por
 * enlace exacto y por título idéntico de la misma fuente; el mismo hecho
 * contado por fuentes distintas se conserva para poder contrastarlo.
 */
fun agruparExpedientes(items: List<NewsItem>, ahoraMs: Long): List<Expediente> {
    val vistosEnlace = HashSet<String>()
    val vistosTituloFuente = HashSet<String>()
    // Fase 114: fuera irrelevantes (futbol, bienestar...)
    // sin efecto de mercado, antes de agrupar.
    val relevantes = RelevanciaNoticias114.filtrar(items)
    val unicos = relevantes.filter { item ->
        val claveTitulo = item.fuente + "|" + normalizarTitulo(item.titulo)
        vistosEnlace.add(item.enlace) && vistosTituloFuente.add(claveTitulo)
    }
    val grupos = ArrayList<MutableList<NewsItem>>()
    val ordenados = unicos.sortedByDescending {
        if (it.publicadoEn > 0) it.publicadoEn else it.primeraVistaEn
    }
    // Fase 114: indice por token. Antes cada noticia se
    // comparaba contra todas las anteriores (cuadratico,
    // con regex en cada comparacion): con 300 guardadas
    // tardaba y podia cerrar por memoria/ANR. Ahora solo
    // se compara contra grupos que comparten un token.
    val indice114 = HashMap<String, MutableList<Int>>()
    for (item in ordenados) {
        val tokens = tokensSignificativos(item.titulo)
        val candidatos = tokens.flatMap { indice114[it].orEmpty() }
            .distinct().sorted()
        var destino: Int? = null
        for (gi in candidatos) {
            if (grupos[gi].any { mismoAcontecimiento(it, item) }) {
                destino = gi; break
            }
        }
        if (destino != null) grupos[destino] += item
        else {
            grupos += mutableListOf(item)
            destino = grupos.lastIndex
        }
        tokens.forEach { t ->
            val lista = indice114.getOrPut(t) { mutableListOf() }
            if (destino !in lista) lista += destino
        }
    }
    return grupos.map { construirExpediente(it, ahoraMs) }
        .sortedWith(
            compareByDescending<Expediente> { it.ultimaPublicacionEn }
                .thenByDescending { it.primeraVistaEn }
        )
}

// ---------- Alertas de noticias (opcionales, desactivadas por defecto) ----------

data class ReglaNoticia(
    val id: Long = 0,
    /** Palabra clave libre o id de activo si [esActivo]. */
    val texto: String,
    val esActivo: Boolean = false,
    /** Rango mínimo de EstadoVerificacion para avisar. */
    val estadoMinimo: Int = EstadoVerificacion.PARCIAL.rango,
    val activa: Boolean = true,
    val enfriamientoMin: Int = 240,
    val creadaEn: Long = 0L,
    val ultimaDisparadaEn: Long? = null,
    val ultimoExpedienteId: String? = null
) {
    fun descripcion(): String {
        val objetivo = if (esActivo) {
            ACTIVOS.firstOrNull { it.id == texto }?.simbolo ?: texto
        } else "«$texto»"
        val estado = EstadoVerificacion.entries
            .firstOrNull { it.rango == estadoMinimo }?.etiqueta ?: "Parcialmente confirmada"
        return "Noticias de $objetivo con estado $estado o mejor"
    }
}

fun expedienteCoincide(regla: ReglaNoticia, expediente: Expediente): Boolean {
    if (expediente.estado.rango < regla.estadoMinimo) return false
    if (expediente.id == regla.ultimoExpedienteId) return false
    return if (regla.esActivo) {
        regla.texto in expediente.activos
    } else {
        val buscado = sinAcentos(regla.texto.trim())
        buscado.isNotEmpty() && expediente.items.any {
            buscado in sinAcentos(it.titulo + " " + it.resumen)
        }
    }
}

/**
 * Expedientes que disparan una regla ahora: coinciden, la regla está
 * activa y no está en enfriamiento. Nunca avisa dos veces del mismo
 * expediente por la misma regla.
 */
fun expedientesQueDisparan(
    regla: ReglaNoticia,
    expedientes: List<Expediente>,
    ahoraMs: Long
): List<Expediente> {
    if (!regla.activa) return emptyList()
    val ultima = regla.ultimaDisparadaEn
    if (ultima != null && ahoraMs - ultima < regla.enfriamientoMin * 60_000L) {
        return emptyList()
    }
    return expedientes.filter { expedienteCoincide(regla, it) }
}

// ---------- Clasificación por actor y acontecimiento (0.4.2) ----------
// Declaraciones de presidentes, gobiernos, bancos centrales, CEO y
// empresarios, empresas, reguladores, analistas y rumores, para todo
// el mercado sin preferencia por ninguna empresa: cualquier persona o
// empresa detectada en las noticias entra igual. Reglas locales
// visibles; la reacción de precio se mide, nunca se afirma causalidad.

enum class TipoActor(val etiqueta: String) {
    PRESIDENTE_GOBIERNO("Presidente / gobierno"),
    BANCO_CENTRAL("Banco central"),
    CEO_EMPRESARIO("CEO / empresario"),
    EMPRESA("Empresa / proyecto"),
    REGULADOR("Regulador"),
    ANALISTA("Analista / banco"),
    RUMOR("Rumor sin confirmar"),
    MEDIO("Medio / sin actor claro")
}

enum class TipoAcontecimiento(val etiqueta: String) {
    DECLARACION("Declaración"),
    COMUNICADO("Comunicado oficial"),
    RESULTADOS_GUIA("Resultados y guía"),
    REGULACION("Regulación / gobierno"),
    HACK_SEGURIDAD("Hack / seguridad"),
    ETF_FLUJOS("ETF / flujos"),
    MACRO("Macroeconomía"),
    OTRO("Otro acontecimiento")
}

data class ClasificacionNoticia(
    val actor: TipoActor = TipoActor.MEDIO,
    val acontecimiento: TipoAcontecimiento = TipoAcontecimiento.OTRO,
    /** Persona o empresa que declara, si se detecta en el texto. */
    val quien: String? = null,
    /** Clases de activos afectadas según los activos enlazados. */
    val clases: List<String> = emptyList()
)

/** Personas conocidas solo para nombrar quién declara; no es preferencia. */
private val PERSONAS: List<Pair<String, TipoActor>> = listOf(
    "Donald Trump" to TipoActor.PRESIDENTE_GOBIERNO,
    "Joe Biden" to TipoActor.PRESIDENTE_GOBIERNO,
    "Claudia Sheinbaum" to TipoActor.PRESIDENTE_GOBIERNO,
    "Xi Jinping" to TipoActor.PRESIDENTE_GOBIERNO,
    "Vladimir Putin" to TipoActor.PRESIDENTE_GOBIERNO,
    "Jerome Powell" to TipoActor.BANCO_CENTRAL,
    "Christine Lagarde" to TipoActor.BANCO_CENTRAL,
    "Victoria Rodríguez Ceja" to TipoActor.BANCO_CENTRAL,
    "Jensen Huang" to TipoActor.CEO_EMPRESARIO,
    "Elon Musk" to TipoActor.CEO_EMPRESARIO,
    "Tim Cook" to TipoActor.CEO_EMPRESARIO,
    "Satya Nadella" to TipoActor.CEO_EMPRESARIO,
    "Mark Zuckerberg" to TipoActor.CEO_EMPRESARIO,
    "Sundar Pichai" to TipoActor.CEO_EMPRESARIO,
    "Andy Jassy" to TipoActor.CEO_EMPRESARIO,
    "Michael Saylor" to TipoActor.CEO_EMPRESARIO,
    "Brian Armstrong" to TipoActor.CEO_EMPRESARIO,
    "Sam Altman" to TipoActor.CEO_EMPRESARIO,
    "Changpeng Zhao" to TipoActor.CEO_EMPRESARIO,
    "Vitalik Buterin" to TipoActor.CEO_EMPRESARIO
)

private val PALABRAS_PRESIDENTE = listOf(
    "presidente", "president", "presidenta", "casa blanca", "white house",
    "gobierno", "government", "primer ministro", "prime minister",
    "canciller", "secretario del tesoro", "treasury secretary", "arancel",
    "tariff", "decreto", "executive order"
)
private val PALABRAS_BANCO_CENTRAL = listOf(
    "banco central", "central bank", "reserva federal", "federal reserve",
    "fomc", "banxico", "banco de mexico", "bce", "ecb",
    "banco central europeo", "european central bank", "powell", "lagarde"
)
private val PALABRAS_CEO = listOf(
    "ceo", "consejero delegado", "director ejecutivo", "chief executive",
    "fundador", "founder", "empresario", "directivo", "presidente ejecutivo"
)
private val PALABRAS_REGULADOR = listOf(
    "sec", "cftc", "regulador", "regulator", "comision de bolsa",
    "fiscalia", "demanda", "lawsuit", "sancion", "multa", "fine"
)
private val PALABRAS_ANALISTA = listOf(
    "analista", "analyst", "precio objetivo", "price target", "upgrade",
    "downgrade", "goldman", "morgan stanley", "jpmorgan", "jp morgan",
    "citi", "ubs", "barclays", "bank of america", "wells fargo"
)
private val PALABRAS_RUMOR = listOf(
    "rumor", "rumores", "reportedly", "segun fuentes", "fuentes cercanas",
    "sin confirmar", "unconfirmed", "especulacion", "speculation",
    "podria anunciar", "estaria preparando"
)
private val PALABRAS_DECLARACION = listOf(
    "dice", "dijo", "declara", "declaraciones", "afirma", "asegura",
    "says", "said", "warns", "advierte", "anuncia que", "promete",
    "amenaza", "threatens", "entrevista", "interview"
)
private val PALABRAS_COMUNICADO = listOf(
    "comunicado", "press release", "nota de prensa", "anuncia oficialmente",
    "informa que", "presenta oficialmente"
)
private val PALABRAS_RESULTADOS = listOf(
    "resultados", "earnings", "ingresos", "revenue", "beneficio neto",
    "guia", "guidance", "previsiones", "forecast", "outlook", "dividendo"
)
private val PALABRAS_HACK = listOf(
    "hack", "hackeo", "exploit", "robo", "vulneracion", "breach",
    "ataque informatico", "fondos robados", "stolen"
)
private val PALABRAS_ETF = listOf(
    "etf", "flujos", "inflows", "outflows", "entradas netas",
    "salidas netas", "fondo cotizado"
)
private val PALABRAS_MACRO = listOf(
    "inflacion", "inflation", "ipc", "cpi", "empleo", "jobs", "pib",
    "gdp", "tipos de interes", "tasas de interes", "interest rate",
    "recesion", "recession", "deficit"
)

private fun contieneAlguna(texto: String, palabras: List<String>): Boolean =
    palabras.any { contieneAlias(texto, it) || texto.contains(it) }

/** Clases de activos afectadas a partir de los activos enlazados. */
fun clasesDeActivos(assetIds: List<String>): List<String> {
    val clases = LinkedHashSet<String>()
    assetIds.forEach { id ->
        val def = ACTIVOS.firstOrNull { it.id == id }
        val clase = when {
            def != null -> when (def.categoria) {
                Categoria.CRIPTO -> "Cripto"
                Categoria.ACCIONES -> "Acciones"
                Categoria.METALES, Categoria.ENERGIA -> "Materias primas"
                Categoria.DIVISAS -> "Divisas"
                Categoria.INDICES -> "Índices"
            }
            id.startsWith("cg:") -> "Cripto"
            id.startsWith("yf:") -> "Acciones / tradicional"
            else -> null
        }
        if (clase != null) clases += clase
    }
    return clases.toList()
}

fun clasificarExpediente(items: List<NewsItem>): ClasificacionNoticia {
    val texto = sinAcentos(items.joinToString(" ") { it.titulo + " " + it.resumen })
    val persona = PERSONAS.firstOrNull { (nombre, _) ->
        contieneAlias(texto, sinAcentos(nombre)) ||
            contieneAlias(texto, sinAcentos(nombre.substringAfterLast(" ")))
    }
    val esRumor = contieneAlguna(texto, PALABRAS_RUMOR)
    val primariaRegulador = items.any {
        it.primaria && it.fuente in setOf("SEC", "CFTC")
    }
    val primariaBancoCentral = items.any {
        it.primaria && it.fuente in setOf("Reserva Federal", "BCE")
    }
    val actor = when {
        persona != null -> persona.second
        primariaBancoCentral || contieneAlguna(texto, PALABRAS_BANCO_CENTRAL) ->
            TipoActor.BANCO_CENTRAL
        primariaRegulador || contieneAlguna(texto, PALABRAS_REGULADOR) ->
            TipoActor.REGULADOR
        contieneAlguna(texto, PALABRAS_PRESIDENTE) ->
            TipoActor.PRESIDENTE_GOBIERNO
        contieneAlguna(texto, PALABRAS_CEO) -> TipoActor.CEO_EMPRESARIO
        contieneAlguna(texto, PALABRAS_ANALISTA) -> TipoActor.ANALISTA
        contieneAlguna(texto, PALABRAS_COMUNICADO) -> TipoActor.EMPRESA
        esRumor -> TipoActor.RUMOR
        else -> TipoActor.MEDIO
    }
    val acontecimiento = when {
        contieneAlguna(texto, PALABRAS_HACK) -> TipoAcontecimiento.HACK_SEGURIDAD
        contieneAlguna(texto, PALABRAS_RESULTADOS) ->
            TipoAcontecimiento.RESULTADOS_GUIA
        contieneAlguna(texto, PALABRAS_ETF) -> TipoAcontecimiento.ETF_FLUJOS
        contieneAlguna(texto, PALABRAS_MACRO) -> TipoAcontecimiento.MACRO
        actor == TipoActor.REGULADOR ||
            actor == TipoActor.PRESIDENTE_GOBIERNO ->
            TipoAcontecimiento.REGULACION
        contieneAlguna(texto, PALABRAS_COMUNICADO) ->
            TipoAcontecimiento.COMUNICADO
        contieneAlguna(texto, PALABRAS_DECLARACION) ||
            actor == TipoActor.CEO_EMPRESARIO ||
            actor == TipoActor.BANCO_CENTRAL -> TipoAcontecimiento.DECLARACION
        else -> TipoAcontecimiento.OTRO
    }
    val quien = persona?.first
        ?: entidadesEnTexto(items.joinToString(" ") { it.titulo + " " + it.resumen })
            .firstOrNull()
    val activos = activosEnTexto(items.joinToString(" ") { it.titulo + " " + it.resumen })
    return ClasificacionNoticia(actor, acontecimiento, quien, clasesDeActivos(activos))
}

/**
 * Reacción de precio medida tras la noticia: variación entre el último
 * precio anterior y el posterior dentro de la ventana. Se presenta como
 * «coincidió con», nunca como causalidad. Null si no hay serie.
 */
fun reaccionPrecio(
    serie: List<PuntoGrafico>, noticiaEn: Long, ventanaMs: Long = 4 * 3_600_000L
): Double? {
    if (serie.size < 2 || noticiaEn <= 0) return null
    val antes = serie.filter { it.tiempoEn <= noticiaEn }.maxByOrNull { it.tiempoEn }
        ?: return null
    val despues = serie.filter {
        it.tiempoEn > noticiaEn && it.tiempoEn <= noticiaEn + ventanaMs
    }.maxByOrNull { it.tiempoEn } ?: return null
    return variacionEntre(antes.precio, despues.precio)
}
