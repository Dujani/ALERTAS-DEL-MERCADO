package com.dujani.cryptoalert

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
    val transiciones: List<Pair<Long, EstadoVerificacion>>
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
    "oro" to listOf("oro", "gold", "xau", "lingote"),
    "plata" to listOf("plata", "silver", "xag"),
    "petroleo" to listOf(
        "petroleo", "oil", "wti", "brent", "crude", "opep", "opec"
    ),
    "nasdaq" to listOf("nasdaq"),
    "sp500" to listOf("s&p 500", "s&p500", "sp500", "standard & poor"),
    "usd" to listOf("dolar", "dollar", "dxy", "billete verde"),
    "mxn" to listOf("peso mexicano", "mxn", "usd/mxn", "banxico", "superpeso")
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
            mejorSimilitud >= 0.30 -> EstadoVerificacion.CONFIRMADA to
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
 * similitud de Jaccard de títulos >= 0,45, o >= 0,28 compartiendo al
 * menos 3 palabras significativas, una entidad conocida y una palabra
 * poco común; siempre dentro de una ventana de 72 horas.
 */
fun mismoAcontecimiento(a: NewsItem, b: NewsItem): Boolean {
    if (a.enlace == b.enlace) return true
    if (normalizarTitulo(a.titulo) == normalizarTitulo(b.titulo) &&
        a.titulo.isNotBlank()
    ) return true
    if (a.publicadoEn > 0 && b.publicadoEn > 0 &&
        abs(a.publicadoEn - b.publicadoEn) > 72 * 3_600_000L
    ) return false
    val similitud = similitudTitulos(a.titulo, b.titulo)
    if (similitud >= 0.45) return true
    if (similitud < 0.28) return false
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
        titulo = representante.titulo,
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
        transiciones = transiciones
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
    val unicos = items.filter { item ->
        val claveTitulo = item.fuente + "|" + normalizarTitulo(item.titulo)
        vistosEnlace.add(item.enlace) && vistosTituloFuente.add(claveTitulo)
    }
    val grupos = ArrayList<MutableList<NewsItem>>()
    val ordenados = unicos.sortedByDescending {
        if (it.publicadoEn > 0) it.publicadoEn else it.primeraVistaEn
    }
    for (item in ordenados) {
        val grupo = grupos.firstOrNull { g -> g.any { mismoAcontecimiento(it, item) } }
        if (grupo != null) grupo += item else grupos += mutableListOf(item)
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
