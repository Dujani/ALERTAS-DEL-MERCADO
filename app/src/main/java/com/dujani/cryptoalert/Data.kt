package com.dujani.cryptoalert

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey val assetId: String, val precio: Double, val variacion24h: Double,
    val serie: String, val fuente: String, val actualizadoEn: Long
) {
    fun aQuote() = Quote(
        assetId, precio, variacion24h,
        serie.split(",").mapNotNull { it.toDoubleOrNull() }, fuente, actualizadoEn
    )
    companion object {
        fun de(q: Quote) = QuoteEntity(
            q.assetId, q.precio, q.variacion24h,
            q.serie.joinToString(","), q.fuente, q.actualizadoEn
        )
    }
}

@Entity(tableName = "news")
data class NewsEntity(
    @PrimaryKey val enlace: String, val titulo: String, val fuente: String,
    val idioma: String, val categoria: String, val publicadoEn: Long, val resumen: String
) {
    fun aNews() = NewsItem(titulo, enlace, fuente, idioma, categoria, publicadoEn, resumen)
    companion object {
        fun de(n: NewsItem) =
            NewsEntity(n.enlace, n.titulo, n.fuente, n.idioma, n.categoria, n.publicadoEn, n.resumen)
    }
}

@Dao
interface CryptoDao {
    @Query("SELECT * FROM quotes")
    suspend fun quotes(): List<QuoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarQuotes(q: List<QuoteEntity>)

    @Query("SELECT * FROM news ORDER BY publicadoEn DESC LIMIT 120")
    suspend fun news(): List<NewsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarNews(n: List<NewsEntity>)

    @Query("DELETE FROM news WHERE enlace NOT IN (SELECT enlace FROM news ORDER BY publicadoEn DESC LIMIT 120)")
    suspend fun podarNews()
}

@Database(entities = [QuoteEntity::class, NewsEntity::class], version = 1, exportSchema = false)
abstract class CryptoDb : RoomDatabase() {
    abstract fun dao(): CryptoDao
    companion object {
        @Volatile private var instancia: CryptoDb? = null
        fun get(context: Context): CryptoDb = instancia ?: synchronized(this) {
            instancia ?: Room.databaseBuilder(
                context.applicationContext, CryptoDb::class.java, "cryptoalert.db"
            ).build().also { instancia = it }
        }
    }
}

private val Context.dataStore by preferencesDataStore(name = "ajustes")

data class Ajustes(val activosActivos: Set<String>, val intervaloMin: Int)

class AjustesRepo(private val context: Context) {
    private val claveActivos = stringSetPreferencesKey("activos_activos")
    private val claveIntervalo = intPreferencesKey("intervalo_min")

    val flujo: Flow<Ajustes> = context.dataStore.data.map { p ->
        Ajustes(
            activosActivos = p[claveActivos] ?: ACTIVOS.map { it.id }.toSet(),
            intervaloMin = p[claveIntervalo] ?: 15
        )
    }

    suspend fun guardar(a: Ajustes) {
        context.dataStore.edit { p ->
            p[claveActivos] = a.activosActivos
            p[claveIntervalo] = a.intervaloMin
        }
    }

    suspend fun leer(): Ajustes = flujo.first()
}

data class ResultadoRed(val quotes: List<Quote>, val news: List<NewsItem>, val estados: List<ProviderStatus>)

object Red {
    private fun get(url: String): Pair<String, Long> {
        val inicio = System.currentTimeMillis()
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 12000
        con.readTimeout = 15000
        con.setRequestProperty("User-Agent", "CryptoAlertAI/0.1 (Android)")
        con.setRequestProperty("Accept", "application/json, application/rss+xml, text/xml")
        try {
            val codigo = con.responseCode
            val flujo = if (codigo in 200..299) con.inputStream else con.errorStream
            val texto = BufferedReader(InputStreamReader(flujo, Charsets.UTF_8)).use { it.readText() }
            if (codigo !in 200..299) throw IllegalStateException("HTTP $codigo")
            return texto to (System.currentTimeMillis() - inicio)
        } finally {
            con.disconnect()
        }
    }

    private data class Feed(val nombre: String, val url: String, val idioma: String, val categoria: String)

    private val feeds = listOf(
        Feed("Cointelegraph", "https://cointelegraph.com/rss", "EN", "Cripto"),
        Feed("BBC Mundo", "https://feeds.bbci.co.uk/mundo/rss.xml", "ES", "Mercados"),
        Feed("El Economista", "https://www.eleconomista.com.mx/rss/ultimas-noticias", "ES", "Mercados"),
        Feed("Investing.com", "https://www.investing.com/rss/news.rss", "EN", "Mercados")
    )

    suspend fun actualizar(): ResultadoRed = withContext(Dispatchers.IO) {
        val ahora = System.currentTimeMillis()
        val quotes = ArrayList<Quote>()
        val news = ArrayList<NewsItem>()
        val estados = ArrayList<ProviderStatus>()

        // Kraken: 5 cripto + serie horaria
        try {
            val (json, ms) = get(
                "https://api.kraken.com/0/public/Ticker?pair=XBTUSD,ETHUSD,XRPUSD,XLMUSD,HBARUSD"
            )
            val base = parseKrakenTicker(json, ahora)
            val conSerie = base.map { q ->
                val def = ACTIVOS.first { it.id == q.assetId }
                val par = mapOf(
                    "btc" to "XBTUSD", "eth" to "ETHUSD", "xrp" to "XRPUSD",
                    "xlm" to "XLMUSD", "hbar" to "HBARUSD"
                )[def.id] ?: def.claveFuente
                try {
                    val (ohlc, _) = get("https://api.kraken.com/0/public/OHLC?pair=$par&interval=60")
                    q.copy(serie = parseKrakenOhlcCloses(ohlc))
                } catch (_: Exception) { q }
            }
            quotes += conSerie
            estados += ProviderStatus(
                "Kraken", true, ms, "Precios y serie horaria de 5 criptomonedas",
                ahora, "${conSerie.size}/5 activos"
            )
        } catch (e: Exception) {
            estados += ProviderStatus("Kraken", false, 0, "Error: ${e.message}", ahora, "0/5 activos")
        }

        // Yahoo Finance: metales, petróleo, índices y divisas
        val yahooDefs = ACTIVOS.filter { it.fuente == "Yahoo Finance" }
        var yahooOk = 0
        var yahooMs = 0L
        var yahooError = ""
        for (def in yahooDefs) {
            try {
                val simbolo = URLEncoder.encode(def.claveFuente, "UTF-8")
                val (json, ms) = get(
                    "https://query1.finance.yahoo.com/v8/finance/chart/$simbolo?range=5d&interval=1d"
                )
                quotes += parseYahooChart(json, def, ahora)
                yahooOk++; yahooMs += ms
            } catch (e: Exception) {
                yahooError = e.message ?: "error"
            }
        }
        estados += ProviderStatus(
            "Yahoo Finance", yahooOk > 0, if (yahooOk > 0) yahooMs / yahooOk else 0,
            if (yahooOk == yahooDefs.size) "Metales, petróleo, índices y divisas (futuros e índices)"
            else "Parcial: $yahooOk de ${yahooDefs.size}. Último error: $yahooError",
            ahora, "$yahooOk/${yahooDefs.size} activos"
        )

        // RSS de noticias
        for (feed in feeds) {
            try {
                val (xml, ms) = get(feed.url)
                val items = parseRss(xml, feed.nombre, feed.idioma, feed.categoria)
                news += items
                estados += ProviderStatus(
                    "RSS ${feed.nombre}", items.isNotEmpty(), ms,
                    "Titulares con enlace al original", ahora, "${items.size} titulares"
                )
            } catch (e: Exception) {
                estados += ProviderStatus(
                    "RSS ${feed.nombre}", false, 0, "Error: ${e.message}", ahora, "0 titulares"
                )
            }
        }

        ResultadoRed(
            quotes,
            deduplicar(news.sortedByDescending { it.publicadoEn }).take(120),
            estados
        )
    }
}
