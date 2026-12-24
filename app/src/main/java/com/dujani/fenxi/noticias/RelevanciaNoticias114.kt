// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias

import com.dujani.fenxi.nucleo.MotorRust115
import com.dujani.fenxi.nucleo.NewsItem

/**
 * Fase 114: solo noticias que afectan al mercado.
 * Fuera futbol, deportes, bienestar, entretenimiento y
 * demas temas sin efecto de mercado, aunque vengan de
 * fuentes generales (BBC Mundo, El Pais, The Guardian).
 * Una noticia de esos temas solo se queda si trae senal
 * fuerte de mercado: empresa que cotiza, acciones,
 * resultados, contrato o patrocinio con cifras, ETF,
 * regulacion o activo afectado. Sin inventar: es filtro
 * local transparente por palabras, declarado aqui.
 */
object RelevanciaNoticias114 {
    private val IRRELEVANTES = listOf(
        // Futbol y deportes
        "futbol", "football", "soccer", "liga mx", "champions",
        "mundial de futbol", "world cup", "gol", "goles",
        "delantero", "portero", "entrenador del", "fichaje",
        "deporte", "deportes", "sports", "olimpiadas",
        "olympics", "tenis", "tennis", "boxeo", "boxing",
        "formula 1", "formula one", "nba", "nfl", "beisbol",
        "baseball", "atleta", "maraton", "ciclismo",
        // Bienestar y salud sin mercado
        "bienestar", "wellness", "yoga", "meditacion",
        "mindfulness", "dieta", "nutricion", "receta",
        "recetas", "cocina", "horoscopo", "astrologia",
        "sueno", "dormir mejor", "ejercicio en casa",
        "salud mental", "autoayuda",
        // Entretenimiento y sociedad
        "celebridad", "celebrity", "famoso", "famosa",
        "reality show", "concierto", "cantante", "actor",
        "actriz", "pelicula", "serie de television",
        "videojuego", "gaming", "streamer", "influencer",
        "moda", "fashion", "belleza", "turismo", "viajes",
        "clima de hoy", "pronostico del tiempo", "weather forecast"
    )

    private val SENAL_MERCADO = listOf(
        "bitcoin", "btc", "ethereum", "cripto", "crypto",
        "bolsa", "mercado", "mercados", "market", "acciones",
        "stock", "stocks", "shares", "precio", "price",
        "inversion", "inversores", "investors", "trading",
        "etf", "banco", "bank", "inflacion", "inflation",
        "tasas", "interest rate", "reserva federal",
        "federal reserve", "banxico", "banco central",
        "central bank", "regulacion", "regulation", "sec",
        "cftc", "demanda", "lawsuit", "resultados",
        "earnings", "ingresos", "revenue", "ganancias",
        "perdidas", "contrato", "contract", "patrocinio",
        "sponsorship", "acuerdo", "deal", "fusion",
        "adquisicion", "acquisition", "quiebra", "bankruptcy",
        "arancel", "tariff", "petroleo", "oil", "oro",
        "gold", "dolar", "dollar", "peso mexicano",
        "nasdaq", "s&p", "dow jones", "indice bursatil",
        "empresa", "company", "companies", "cotiza", "wall street",
        "ipo", "tokenize", "tokeniza", "salida a bolsa",
        "economia", "economy", "pib", "gdp", "empleo",
        "jobs report", "desempleo", "recesion", "recession",
        "inteligencia artificial", "artificial intelligence",
        "semiconductor", "chip", "nvidia", "apple",
        "microsoft", "google", "amazon", "tesla", "meta",
        "netflix", "openai", "anthropic", "coinbase",
        "binance", "blackrock", "hack", "hackeo",
        "ballena", "whale", "flujos", "inflows", "outflows"
    )

    // Fase 115 punto 3: filtrado de noticias en Rust.
    private fun contiene(texto: String, palabras: List<String>) =
        MotorRust115.contienePalabra(texto, palabras)

    /** True solo si la noticia afecta al mercado. */
    fun afectaMercado(item: NewsItem): Boolean {
        if (item.primaria || item.empresa.isNotBlank())
            return true
        val texto = sinAcentos(item.titulo + " " +
            item.tituloTraducido + " " + item.resumen + " " +
            item.resumenTraducido)
        val mercado = contiene(texto, SENAL_MERCADO) ||
            activosEnTexto(texto).isNotEmpty()
        if (contiene(texto, IRRELEVANTES)) {
            // Deporte/bienestar solo entra con senal fuerte
            // de empresa o cifras de mercado, no por nombrar
            // una marca de paso.
            val fuerte = contiene(texto, listOf(
                "acciones", "shares", "stock", "resultados",
                "earnings", "contrato", "contract",
                "patrocinio", "sponsorship", "millones de dolares",
                "million dollars", "cotiza", "bolsa",
                "inversion de", "investment"))
            return fuerte && mercado
        }
        return mercado
    }

    fun filtrar(items: List<NewsItem>): List<NewsItem> =
        items.filter { afectaMercado(it) }
}
