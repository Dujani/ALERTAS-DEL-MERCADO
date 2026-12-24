// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.nucleo

/**
 * Fase 116, solucion de patrones: compilar una vez y
 * reutilizar, memoria estable.
 *
 * Causa de los cierres registrada en el RedMagic: el
 * camino de noticias compilaba un patron nuevo por cada
 * alias, entidad y comparacion (contieneAlias,
 * entidadesEnTexto, afectados, impacto y sinAcentos),
 * hasta agotar la memoria nativa (U_MEMORY_ALLOCATION_
 * ERROR en ICU) y Android mataba el proceso.
 *
 * Aqui los patrones fijos se compilan una sola vez al
 * cargar el objeto y la busqueda de palabras/entidades
 * con frontera [a-z0-9] se hace con indexOf sin compilar
 * ningun patron: misma regla que el regex anterior
 * (?<![a-z0-9])alias(?![a-z0-9]), sin memoria nueva por
 * busqueda. El texto ya viene normalizado sin acentos.
 */
object Patrones116 {
    /** Patrones fijos, compilados una sola vez. */
    val noAlfanumerico = Regex("[^a-z0-9 ]")
    val espacios = Regex("\\s+")
    val marcasMn = Regex("\\p{Mn}+")
    val porcentaje = Regex(
        """(\d+(?:[.,]\d+)?)\s*(%|por ciento|percent)""")
    val dinero = Regex(
        """(?:\$|usd|dolares?)\s*(\d+(?:[.,]\d+)?)\s*""" +
            """(mil millones|millones|billion|million|bn|m)?\b""")
    val etiquetaHtml = Regex("<[^>]+>")
    val tituloNormalizado = Regex("[^a-z0-9áéíóúñ ]")
    val itemRss = Regex("<item>(.*?)</item>",
        RegexOption.DOT_MATCHES_ALL)
    val entradaAtom = Regex("<entry>(.*?)</entry>",
        RegexOption.DOT_MATCHES_ALL)
    val enlaceAtom = Regex("<link[^>]*href=\"([^\"]+)\"")

    val prefijoOficial = Regex(
        "^(Announcements|News|Research|Policy|" +
            "Press Release|Company)\\s+")
    val fechaCortaOficial = Regex(
        "\\s+(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|" +
            "Sep|Oct|Nov|Dec)[a-z]* \\d{1,2}, \\d{4}.*$")
    val fechaLargaOficial = Regex(
        "(January|February|March|April|May|June|July|August|" +
            "September|October|November|December|Jan|Feb|Mar|" +
            "Apr|Jun|Jul|Aug|Sep|Sept|Oct|Nov|Dec)\\.? " +
            "\\d{1,2}, \\d{4}")
    val tituloSlugNetflix = Regex(
        "\"title\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"" +
            "[^{}]{0,400}?\"slug\"\\s*:\\s*\"([^\"]+)\"")
    val fechaNetflix = Regex(
        "\"(?:date|publishedDate|publishDate|createdAt)\"" +
            "\\s*:\\s*\"([^\"]+)\"")

    private val rutas = java.util.concurrent
        .ConcurrentHashMap<String, Regex>()

    /** Enlace oficial por ruta, compilado una vez. */
    fun enlaceOficial(rutaNoticia: String): Regex {
        rutas[rutaNoticia]?.let { return it }
        if (rutas.size > 64) rutas.clear()
        val patron = Regex(
            "<a[^>]+href=\"((?:https?://[^\"]*)?" +
                Regex.escape(rutaNoticia) +
                "[^\"#?]*)\"[^>]*>(.*?)</a>",
            RegexOption.DOT_MATCHES_ALL)
        rutas[rutaNoticia] = patron
        return patron
    }

    private val campos = java.util.concurrent
        .ConcurrentHashMap<String, Regex>()

    /** Patron de campo RSS/Atom por etiqueta, una vez. */
    fun campo(etiqueta: String): Regex {
        campos[etiqueta]?.let { return it }
        if (campos.size > 64) campos.clear()
        val patron = Regex("<$etiqueta[^>]*>(.*?)</$etiqueta>",
            RegexOption.DOT_MATCHES_ALL)
        campos[etiqueta] = patron
        return patron
    }

    private fun esAlfanumerico(c: Char): Boolean =
        c in 'a'..'z' || c in '0'..'9'

    /**
     * Posicion de [palabra] en [texto] con frontera
     * [a-z0-9] a ambos lados, o -1. Sin compilar patrones:
     * buscar entidades ya no gasta memoria por alias.
     */
    fun posicionPalabra(texto: String, palabra: String): Int {
        if (palabra.isEmpty() || texto.length < palabra.length)
            return -1
        var desde = 0
        while (true) {
            val i = texto.indexOf(palabra, desde)
            if (i < 0) return -1
            val antesOk = i == 0 || !esAlfanumerico(texto[i - 1])
            val fin = i + palabra.length
            val despuesOk = fin >= texto.length ||
                !esAlfanumerico(texto[fin])
            if (antesOk && despuesOk) return i
            desde = i + 1
        }
    }

    fun contienePalabra(texto: String, palabra: String): Boolean =
        posicionPalabra(texto, palabra) >= 0

    fun contieneAlguna(texto: String,
                       palabras: List<String>): Boolean =
        palabras.any { contienePalabra(texto, it) }
}
