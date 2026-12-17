package com.dujani.cryptoalert

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    val idioma: String, val categoria: String, val publicadoEn: Long, val resumen: String,
    val primaria: Boolean = false, val primeraVistaEn: Long = 0L
) {
    fun aNews() = NewsItem(
        titulo, enlace, fuente, idioma, categoria, publicadoEn, resumen,
        primaria, primeraVistaEn
    )
    companion object {
        fun de(n: NewsItem) = NewsEntity(
            n.enlace, n.titulo, n.fuente, n.idioma, n.categoria, n.publicadoEn,
            n.resumen, n.primaria, n.primeraVistaEn
        )
    }
}

@Entity(tableName = "reglas_noticias")
data class ReglaNoticiaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val texto: String, val esActivo: Boolean, val estadoMinimo: Int,
    val activa: Boolean, val enfriamientoMin: Int, val creadaEn: Long,
    val ultimaDisparadaEn: Long?, val ultimoExpedienteId: String?
) {
    fun aRegla() = ReglaNoticia(
        id, texto, esActivo, estadoMinimo, activa, enfriamientoMin,
        creadaEn, ultimaDisparadaEn, ultimoExpedienteId
    )
    companion object {
        fun de(r: ReglaNoticia) = ReglaNoticiaEntity(
            r.id, r.texto, r.esActivo, r.estadoMinimo, r.activa,
            r.enfriamientoMin, r.creadaEn, r.ultimaDisparadaEn, r.ultimoExpedienteId
        )
    }
}

@Entity(tableName = "reglas")
data class ReglaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val assetId: String, val tipo: String, val direccion: String,
    val umbral: Double, val activa: Boolean, val enfriamientoMin: Int,
    val creadaEn: Long, val ultimaDisparadaEn: Long?
) {
    fun aRegla() = Regla(
        id, assetId,
        TipoRegla.entries.firstOrNull { it.name == tipo } ?: TipoRegla.PRECIO,
        Direccion.entries.firstOrNull { it.name == direccion } ?: Direccion.ENCIMA,
        umbral, activa, enfriamientoMin, creadaEn, ultimaDisparadaEn
    )
    companion object {
        fun de(r: Regla) = ReglaEntity(
            r.id, r.assetId, r.tipo.name, r.direccion.name, r.umbral,
            r.activa, r.enfriamientoMin, r.creadaEn, r.ultimaDisparadaEn
        )
    }
}

@Entity(tableName = "alertas")
data class AlertaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reglaId: Long, val assetId: String, val descripcion: String,
    val precio: Double, val valorObservado: Double,
    val variacion1h: Double?, val variacion24h: Double,
    val puntuacion: Int, val nivel: String, val desglose: String,
    val fuente: String, val datoEn: Long, val disparadaEn: Long,
    val notificada: Boolean
)

@Entity(tableName = "seguimientos")
data class SeguimientoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val alertaId: Long, val minutosObjetivo: Int, val programadaPara: Long,
    val comprobadaEn: Long?, val precio: Double?,
    val variacionDesdeAlerta: Double?, val estado: String
) {
    fun aSeguimiento() = Seguimiento(
        id, alertaId, minutosObjetivo, programadaPara, comprobadaEn,
        precio, variacionDesdeAlerta, estado
    )
    companion object {
        fun de(s: Seguimiento) = SeguimientoEntity(
            s.id, s.alertaId, s.minutosObjetivo, s.programadaPara,
            s.comprobadaEn, s.precio, s.variacionDesdeAlerta, s.estado
        )
    }
}

@Entity(tableName = "evaluaciones")
data class EvaluacionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val evaluadaEn: Long, val origen: String, val detalle: String,
    val reglasEvaluadas: Int, val disparadas: Int
)

@Entity(tableName = "series")
data class SerieEntity(
    @PrimaryKey val assetId: String, val puntos: String,
    val fuente: String, val descargadaEn: Long
) {
    fun aSerie() = SerieActivo(
        assetId,
        puntos.split(",").mapNotNull { trozo ->
            val partes = trozo.split(":")
            if (partes.size != 2) null
            else {
                val dia = partes[0].toLongOrNull(); val cierre = partes[1].toDoubleOrNull()
                if (dia == null || cierre == null) null else PuntoSerie(dia, cierre)
            }
        },
        fuente, descargadaEn
    )
    companion object {
        fun de(s: SerieActivo) = SerieEntity(
            s.assetId,
            s.puntos.joinToString(",") { "${it.diaEn}:${it.cierre}" },
            s.fuente, s.descargadaEn
        )
    }
}

@Dao
interface CryptoDao {
    @Query("SELECT * FROM quotes")
    suspend fun quotes(): List<QuoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarQuotes(q: List<QuoteEntity>)

    @Query("SELECT * FROM news ORDER BY publicadoEn DESC LIMIT 300")
    suspend fun news(): List<NewsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarNews(n: List<NewsEntity>)

    @Query("DELETE FROM news WHERE enlace NOT IN (SELECT enlace FROM news ORDER BY publicadoEn DESC LIMIT 300)")
    suspend fun podarNews()

    // ----- Fase 2: reglas, alertas, seguimiento y evaluaciones -----
    @Query("SELECT * FROM reglas ORDER BY creadaEn DESC")
    suspend fun reglas(): List<ReglaEntity>

    @Insert
    suspend fun insertarRegla(r: ReglaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarRegla(r: ReglaEntity)

    @Query("DELETE FROM reglas WHERE id = :id")
    suspend fun borrarRegla(id: Long)

    @Query("UPDATE reglas SET ultimaDisparadaEn = :cuando WHERE id = :id")
    suspend fun marcarReglaDisparada(id: Long, cuando: Long)

    @Query("SELECT * FROM alertas ORDER BY disparadaEn DESC LIMIT 200")
    suspend fun alertas(): List<AlertaEntity>

    @Query("SELECT * FROM alertas WHERE id = :id")
    suspend fun alerta(id: Long): AlertaEntity?

    @Insert
    suspend fun insertarAlerta(a: AlertaEntity): Long

    @Query("SELECT * FROM seguimientos ORDER BY programadaPara ASC")
    suspend fun seguimientos(): List<SeguimientoEntity>

    @Insert
    suspend fun insertarSeguimientos(s: List<SeguimientoEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarSeguimiento(s: SeguimientoEntity)

    @Query("SELECT * FROM seguimientos WHERE estado = 'PENDIENTE' AND programadaPara <= :ahora ORDER BY programadaPara ASC")
    suspend fun seguimientosVencidos(ahora: Long): List<SeguimientoEntity>

    @Insert
    suspend fun insertarEvaluacion(e: EvaluacionEntity)

    @Query("SELECT * FROM evaluaciones ORDER BY evaluadaEn DESC LIMIT 30")
    suspend fun evaluaciones(): List<EvaluacionEntity>

    @Query("DELETE FROM evaluaciones WHERE id NOT IN (SELECT id FROM evaluaciones ORDER BY evaluadaEn DESC LIMIT 100)")
    suspend fun podarEvaluaciones()

    // ----- Fase 3: reglas de alertas de noticias -----
    @Query("SELECT * FROM reglas_noticias ORDER BY creadaEn DESC")
    suspend fun reglasNoticias(): List<ReglaNoticiaEntity>

    @Insert
    suspend fun insertarReglaNoticia(r: ReglaNoticiaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarReglaNoticia(r: ReglaNoticiaEntity)

    @Query("DELETE FROM reglas_noticias WHERE id = :id")
    suspend fun borrarReglaNoticia(id: Long)

    // ----- Fase 4: series históricas para correlaciones -----
    @Query("SELECT * FROM series")
    suspend fun series(): List<SerieEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarSeries(s: List<SerieEntity>)
}

@Database(
    entities = [
        QuoteEntity::class, NewsEntity::class, ReglaEntity::class,
        AlertaEntity::class, SeguimientoEntity::class, EvaluacionEntity::class,
        ReglaNoticiaEntity::class, SerieEntity::class
    ],
    version = 4, exportSchema = false
)
abstract class CryptoDb : RoomDatabase() {
    abstract fun dao(): CryptoDao
    companion object {
        @Volatile private var instancia: CryptoDb? = null

        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `reglas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`assetId` TEXT NOT NULL, `tipo` TEXT NOT NULL, `direccion` TEXT NOT NULL, " +
                        "`umbral` REAL NOT NULL, `activa` INTEGER NOT NULL, `enfriamientoMin` INTEGER NOT NULL, " +
                        "`creadaEn` INTEGER NOT NULL, `ultimaDisparadaEn` INTEGER)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `alertas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`reglaId` INTEGER NOT NULL, `assetId` TEXT NOT NULL, `descripcion` TEXT NOT NULL, " +
                        "`precio` REAL NOT NULL, `valorObservado` REAL NOT NULL, `variacion1h` REAL, " +
                        "`variacion24h` REAL NOT NULL, `puntuacion` INTEGER NOT NULL, `nivel` TEXT NOT NULL, " +
                        "`desglose` TEXT NOT NULL, `fuente` TEXT NOT NULL, `datoEn` INTEGER NOT NULL, " +
                        "`disparadaEn` INTEGER NOT NULL, `notificada` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `seguimientos` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`alertaId` INTEGER NOT NULL, `minutosObjetivo` INTEGER NOT NULL, " +
                        "`programadaPara` INTEGER NOT NULL, `comprobadaEn` INTEGER, `precio` REAL, " +
                        "`variacionDesdeAlerta` REAL, `estado` TEXT NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `evaluaciones` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`evaluadaEn` INTEGER NOT NULL, `origen` TEXT NOT NULL, `detalle` TEXT NOT NULL, " +
                        "`reglasEvaluadas` INTEGER NOT NULL, `disparadas` INTEGER NOT NULL)"
                )
            }
        }

        private val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `news` ADD COLUMN `primaria` INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE `news` ADD COLUMN `primeraVistaEn` INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `reglas_noticias` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`texto` TEXT NOT NULL, `esActivo` INTEGER NOT NULL, " +
                        "`estadoMinimo` INTEGER NOT NULL, `activa` INTEGER NOT NULL, " +
                        "`enfriamientoMin` INTEGER NOT NULL, `creadaEn` INTEGER NOT NULL, " +
                        "`ultimaDisparadaEn` INTEGER, `ultimoExpedienteId` TEXT)"
                )
            }
        }

        private val MIGRACION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `series` (`assetId` TEXT NOT NULL, " +
                        "`puntos` TEXT NOT NULL, `fuente` TEXT NOT NULL, " +
                        "`descargadaEn` INTEGER NOT NULL, PRIMARY KEY(`assetId`))"
                )
            }
        }

        fun get(context: Context): CryptoDb = instancia ?: synchronized(this) {
            instancia ?: Room.databaseBuilder(
                context.applicationContext, CryptoDb::class.java, "cryptoalert.db"
            ).addMigrations(MIGRACION_1_2, MIGRACION_2_3, MIGRACION_3_4).build().also { instancia = it }
        }
    }
}

private val Context.dataStore by preferencesDataStore(name = "ajustes")

data class Ajustes(
    val activosActivos: Set<String>,
    val intervaloMin: Int,
    /** Puntuación mínima para notificar (0, 25, 45, 65 u 85). */
    val nivelMinimoNotificacion: Int = 45,
    val sonidoAlertas: Boolean = true,
    val vibracionAlertas: Boolean = true,
    val enfriamientoDefectoMin: Int = 60,
    /** Umbral % editable del detector de divergencias (fase 4). */
    val umbralDivergenciaPct: Double = 1.0,
    /** Alerta opcional de ruptura de correlación (fase 4, apagada). */
    val rupturaActiva: Boolean = false,
    val rupturaUmbral: Double = 0.35,
    val rupturaUltimaEn: Long = 0L,
    val rupturaUltimoPar: String = ""
)

class AjustesRepo(private val context: Context) {
    private val claveActivos = stringSetPreferencesKey("activos_activos")
    private val claveIntervalo = intPreferencesKey("intervalo_min")
    private val claveNivelMinimo = intPreferencesKey("nivel_minimo_notificacion")
    private val claveSonido = booleanPreferencesKey("sonido_alertas")
    private val claveVibracion = booleanPreferencesKey("vibracion_alertas")
    private val claveEnfriamiento = intPreferencesKey("enfriamiento_defecto_min")
    private val claveUmbralDivergencia = doublePreferencesKey("umbral_divergencia_pct")
    private val claveRupturaActiva = booleanPreferencesKey("ruptura_activa")
    private val claveRupturaUmbral = doublePreferencesKey("ruptura_umbral")
    private val claveRupturaUltima = longPreferencesKey("ruptura_ultima_en")
    private val claveRupturaPar = stringPreferencesKey("ruptura_ultimo_par")

    val flujo: Flow<Ajustes> = context.dataStore.data.map { p ->
        Ajustes(
            activosActivos = p[claveActivos] ?: ACTIVOS.map { it.id }.toSet(),
            intervaloMin = p[claveIntervalo] ?: 15,
            nivelMinimoNotificacion = p[claveNivelMinimo] ?: 45,
            sonidoAlertas = p[claveSonido] ?: true,
            vibracionAlertas = p[claveVibracion] ?: true,
            enfriamientoDefectoMin = p[claveEnfriamiento] ?: 60,
            umbralDivergenciaPct = p[claveUmbralDivergencia] ?: 1.0,
            rupturaActiva = p[claveRupturaActiva] ?: false,
            rupturaUmbral = p[claveRupturaUmbral] ?: 0.35,
            rupturaUltimaEn = p[claveRupturaUltima] ?: 0L,
            rupturaUltimoPar = p[claveRupturaPar] ?: ""
        )
    }

    suspend fun guardar(a: Ajustes) {
        context.dataStore.edit { p ->
            p[claveActivos] = a.activosActivos
            p[claveIntervalo] = a.intervaloMin
            p[claveNivelMinimo] = a.nivelMinimoNotificacion
            p[claveSonido] = a.sonidoAlertas
            p[claveVibracion] = a.vibracionAlertas
            p[claveEnfriamiento] = a.enfriamientoDefectoMin
            p[claveUmbralDivergencia] = a.umbralDivergenciaPct
            p[claveRupturaActiva] = a.rupturaActiva
            p[claveRupturaUmbral] = a.rupturaUmbral
            p[claveRupturaUltima] = a.rupturaUltimaEn
            p[claveRupturaPar] = a.rupturaUltimoPar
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
        con.setRequestProperty("User-Agent", "CryptoAlertAI/0.4 (Android)")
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

    private data class Feed(
        val nombre: String, val url: String, val idioma: String,
        val categoria: String, val primaria: Boolean = false
    )

    // Verificados en vivo el 2026-12-17 (docs/FUENTES.md). Solo RSS
    // públicos gratuitos sin clave; el contenido es de cada medio.
    private val feeds = listOf(
        // Cripto (EN)
        Feed("Cointelegraph", "https://cointelegraph.com/rss", "EN", "Cripto"),
        Feed("Decrypt", "https://decrypt.co/feed", "EN", "Cripto"),
        Feed("The Block", "https://www.theblock.co/rss.xml", "EN", "Cripto"),
        Feed("CoinDesk", "https://www.coindesk.com/arc/outboundfeeds/rss/", "EN", "Cripto"),
        // Mercados (ES y EN)
        Feed("BBC Mundo", "https://feeds.bbci.co.uk/mundo/rss.xml", "ES", "Mercados"),
        Feed("El Economista", "https://www.eleconomista.com.mx/rss/ultimas-noticias", "ES", "Mercados"),
        Feed(
            "El País Economía",
            "https://feeds.elpais.com/mrss-s/pages/ep/site/elpais.com/section/economia/portada",
            "ES", "Mercados"
        ),
        Feed("Investing.com", "https://www.investing.com/rss/news.rss", "EN", "Mercados"),
        Feed("BBC Business", "https://feeds.bbci.co.uk/news/business/rss.xml", "EN", "Mercados"),
        // Macro y regulación: fuentes primarias oficiales
        Feed(
            "Reserva Federal", "https://www.federalreserve.gov/feeds/press_monetary.xml",
            "EN", "Macro", primaria = true
        ),
        Feed(
            "BCE", "https://www.ecb.europa.eu/rss/press.html",
            "EN", "Macro", primaria = true
        ),
        Feed(
            "SEC", "https://www.sec.gov/news/pressreleases.rss",
            "EN", "Regulación", primaria = true
        ),
        Feed(
            "CFTC", "https://www.cftc.gov/RSS/RSSGP/rssgp.xml",
            "EN", "Regulación", primaria = true
        ),
        // Geopolítica
        Feed("BBC World", "https://feeds.bbci.co.uk/news/world/rss.xml", "EN", "Geopolítica"),
        Feed("The Guardian", "https://www.theguardian.com/world/rss", "EN", "Geopolítica"),
        // Tecnología
        Feed("TechCrunch", "https://techcrunch.com/feed/", "EN", "Tecnología"),
        Feed("Ars Technica", "https://feeds.arstechnica.com/arstechnica/index", "EN", "Tecnología")
    )

    suspend fun actualizar(incluirNoticias: Boolean = true): ResultadoRed = withContext(Dispatchers.IO) {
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
                    val serie = parseKrakenOhlc(ohlc)
                    q.copy(
                        serie = serie.cierres, variacion1h = serie.variacion1h,
                        volumenRatio = serie.volumenRatio
                    )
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
                    "https://query1.finance.yahoo.com/v8/finance/chart/$simbolo?range=5d&interval=60m"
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

        // RSS de noticias (el trabajo en segundo plano no las descarga)
        for (feed in if (incluirNoticias) feeds else emptyList()) {
            try {
                val (xml, ms) = get(feed.url)
                val items = parseRss(
                    xml, feed.nombre, feed.idioma, feed.categoria, feed.primaria
                ).take(20)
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
            deduplicar(news.sortedByDescending { it.publicadoEn }).take(300),
            estados
        )
    }

    /**
     * Series históricas diarias reales (fase 4): Kraken OHLC diario para
     * las 5 cripto y Yahoo chart 6 meses/1 día para el resto. Verificado
     * en vivo el 2026-12-17. Lo que falle se dice en el estado; no se
     * rellena con datos inventados.
     */
    suspend fun descargarSeries(): Pair<List<SerieActivo>, List<ProviderStatus>> =
        withContext(Dispatchers.IO) {
            val ahora = System.currentTimeMillis()
            val series = ArrayList<SerieActivo>()
            val estados = ArrayList<ProviderStatus>()
            val paresKraken = mapOf(
                "btc" to "XBTUSD", "eth" to "ETHUSD", "xrp" to "XRPUSD",
                "xlm" to "XLMUSD", "hbar" to "HBARUSD"
            )
            var krakenOk = 0
            var krakenError = ""
            for ((assetId, par) in paresKraken) {
                try {
                    val (json, _) = get(
                        "https://api.kraken.com/0/public/OHLC?pair=$par&interval=1440"
                    )
                    val puntos = parseKrakenOhlcDiario(json)
                    if (puntos.isNotEmpty()) {
                        series += SerieActivo(assetId, puntos, "Kraken OHLC diario", ahora)
                        krakenOk++
                    }
                } catch (e: Exception) {
                    krakenError = e.message ?: "error"
                }
            }
            estados += ProviderStatus(
                "Kraken histórico", krakenOk > 0, 0,
                if (krakenOk == paresKraken.size) "Serie diaria de 5 criptomonedas"
                else "Parcial: $krakenOk de ${paresKraken.size}. Último error: $krakenError",
                ahora, "$krakenOk/${paresKraken.size} series"
            )
            val yahooDefs = ACTIVOS.filter { it.fuente == "Yahoo Finance" }
            var yahooOk = 0
            var yahooError = ""
            for (def in yahooDefs) {
                try {
                    val simbolo = URLEncoder.encode(def.claveFuente, "UTF-8")
                    val (json, _) = get(
                        "https://query1.finance.yahoo.com/v8/finance/chart/" +
                            "$simbolo?range=6mo&interval=1d"
                    )
                    val puntos = parseYahooHistorico(json)
                    if (puntos.isNotEmpty()) {
                        series += SerieActivo(def.id, puntos, "Yahoo Finance diario", ahora)
                        yahooOk++
                    }
                } catch (e: Exception) {
                    yahooError = e.message ?: "error"
                }
            }
            estados += ProviderStatus(
                "Yahoo histórico", yahooOk > 0, 0,
                if (yahooOk == yahooDefs.size) "Serie diaria 6 meses: metales, petróleo, índices y divisas"
                else "Parcial: $yahooOk de ${yahooDefs.size}. Último error: $yahooError",
                ahora, "$yahooOk/${yahooDefs.size} series"
            )
            series to estados
        }
}
