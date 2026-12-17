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
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.zip.GZIPInputStream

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
    val rupturaUltimoPar: String = "",
    /** Sondeo del precio en el detalle abierto, segundos (0 = apagado). */
    val sondeoSegundos: Int = 5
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
    private val claveSondeo = intPreferencesKey("sondeo_segundos")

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
            rupturaUltimoPar = p[claveRupturaPar] ?: "",
            sondeoSegundos = p[claveSondeo] ?: 5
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
            p[claveSondeo] = a.sondeoSegundos
        }
    }

    suspend fun leer(): Ajustes = flujo.first()
}

data class ResultadoRed(val quotes: List<Quote>, val news: List<NewsItem>, val estados: List<ProviderStatus>)

object Red {
    // Corrección 0.4.1: antes todo era secuencial (30 peticiones de
    // precios+noticias y 12 de series, una tras otra, y la pantalla no
    // pintaba hasta terminar la última). Ahora cada fuente va en
    // paralelo con timeout corto y avisa en cuanto responde para que
    // la interfaz pinte por partes sobre la caché.
    private fun get(url: String): Pair<String, Long> {
        val inicio = System.currentTimeMillis()
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 6000
        con.readTimeout = 8000
        con.setRequestProperty("User-Agent", "CryptoAlertAI/0.4 (Android)")
        con.setRequestProperty("Accept", "application/json, application/rss+xml, text/xml")
        con.setRequestProperty("Accept-Encoding", "gzip")
        try {
            val codigo = con.responseCode
            val crudo = if (codigo in 200..299) con.inputStream else con.errorStream
            val flujo = if (con.contentEncoding?.contains("gzip", true) == true) {
                GZIPInputStream(crudo)
            } else crudo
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
        Feed("Cointelegraph", "https://cointelegraph.com/rss", "EN", "Cripto"),
        Feed("Decrypt", "https://decrypt.co/feed", "EN", "Cripto"),
        Feed("The Block", "https://www.theblock.co/rss.xml", "EN", "Cripto"),
        Feed("CoinDesk", "https://www.coindesk.com/arc/outboundfeeds/rss/", "EN", "Cripto"),
        Feed("BBC Mundo", "https://feeds.bbci.co.uk/mundo/rss.xml", "ES", "Mercados"),
        Feed("El Economista", "https://www.eleconomista.com.mx/rss/ultimas-noticias", "ES", "Mercados"),
        Feed(
            "El País Economía",
            "https://feeds.elpais.com/mrss-s/pages/ep/site/elpais.com/section/economia/portada",
            "ES", "Mercados"
        ),
        Feed("Investing.com", "https://www.investing.com/rss/news.rss", "EN", "Mercados"),
        Feed("BBC Business", "https://feeds.bbci.co.uk/news/business/rss.xml", "EN", "Mercados"),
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
        Feed("BBC World", "https://feeds.bbci.co.uk/news/world/rss.xml", "EN", "Geopolítica"),
        Feed("The Guardian", "https://www.theguardian.com/world/rss", "EN", "Geopolítica"),
        Feed("TechCrunch", "https://techcrunch.com/feed/", "EN", "Tecnología"),
        Feed("Ars Technica", "https://feeds.arstechnica.com/arstechnica/index", "EN", "Tecnología")
    )

    private val paresKraken = mapOf(
        "btc" to "XBTUSD", "eth" to "ETHUSD", "xrp" to "XRPUSD",
        "xlm" to "XLMUSD", "hbar" to "HBARUSD"
    )

    private suspend fun krakenQuotes(ahora: Long): Pair<List<Quote>, ProviderStatus> =
        coroutineScope {
            try {
                val (json, ms) = get(
                    "https://api.kraken.com/0/public/Ticker?pair=XBTUSD,ETHUSD,XRPUSD,XLMUSD,HBARUSD"
                )
                val base = parseKrakenTicker(json, ahora)
                val conSerie = base.map { q ->
                    async {
                        val par = paresKraken[q.assetId] ?: return@async q
                        try {
                            val (ohlc, _) = withTimeoutOrNull(8000) {
                                get("https://api.kraken.com/0/public/OHLC?pair=$par&interval=60")
                            } ?: return@async q
                            val serie = parseKrakenOhlc(ohlc)
                            q.copy(
                                serie = serie.cierres, variacion1h = serie.variacion1h,
                                volumenRatio = serie.volumenRatio
                            )
                        } catch (_: Exception) { q }
                    }
                }.awaitAll()
                conSerie to ProviderStatus(
                    "Kraken", true, ms, "Precios y serie horaria de 5 criptomonedas",
                    ahora, "${conSerie.size}/5 activos"
                )
            } catch (e: Exception) {
                emptyList<Quote>() to ProviderStatus(
                    "Kraken", false, 0, "Error: ${e.message}", ahora, "0/5 activos"
                )
            }
        }

    private suspend fun yahooQuotes(ahora: Long): Pair<List<Quote>, ProviderStatus> =
        coroutineScope {
            val defs = ACTIVOS.filter { it.fuente == "Yahoo Finance" }
            val resultados = defs.map { def ->
                async {
                    try {
                        val simbolo = URLEncoder.encode(def.claveFuente, "UTF-8")
                        val (json, ms) = get(
                            "https://query1.finance.yahoo.com/v8/finance/chart/$simbolo?range=5d&interval=60m"
                        )
                        parseYahooChart(json, def, ahora) to ms
                    } catch (_: Exception) { null }
                }
            }.awaitAll()
            val quotes = resultados.mapNotNull { it?.first }
            val ok = quotes.size
            val msMedio = if (ok > 0) resultados.mapNotNull { it?.second }.average().toLong() else 0
            quotes to ProviderStatus(
                "Yahoo Finance", ok > 0, msMedio,
                if (ok == defs.size) "Metales, petróleo, índices y divisas (futuros e índices)"
                else "Parcial: $ok de ${defs.size} activos respondieron",
                ahora, "$ok/${defs.size} activos"
            )
        }

    /**
     * Actualización en paralelo e incremental: [alRecibirPrecios] se
     * llama en cuanto responde Kraken y en cuanto responde Yahoo, y
     * [alRecibirNoticias] con cada feed RSS que llega, para pintar sin
     * esperar a la fuente más lenta. Devuelve el total al terminar.
     */
    suspend fun actualizar(
        incluirNoticias: Boolean = true,
        alRecibirPrecios: ((List<Quote>, ProviderStatus) -> Unit)? = null,
        alRecibirNoticias: ((List<NewsItem>, ProviderStatus) -> Unit)? = null
    ): ResultadoRed = withContext(Dispatchers.IO) {
        val ahora = System.currentTimeMillis()
        coroutineScope {
            val kraken = async {
                krakenQuotes(ahora).also { alRecibirPrecios?.invoke(it.first, it.second) }
            }
            val yahoo = async {
                yahooQuotes(ahora).also { alRecibirPrecios?.invoke(it.first, it.second) }
            }
            val semaforo = Semaphore(8)
            val rss = (if (incluirNoticias) feeds else emptyList()).map { feed ->
                async {
                    semaforo.withPermit {
                        val resultado = try {
                            val (xml, ms) = get(feed.url)
                            val items = parseRss(
                                xml, feed.nombre, feed.idioma, feed.categoria, feed.primaria
                            ).take(20)
                            items to ProviderStatus(
                                "RSS ${feed.nombre}", items.isNotEmpty(), ms,
                                "Titulares con enlace al original", ahora,
                                "${items.size} titulares"
                            )
                        } catch (e: Exception) {
                            emptyList<NewsItem>() to ProviderStatus(
                                "RSS ${feed.nombre}", false, 0,
                                "Error: ${e.message}", ahora, "0 titulares"
                            )
                        }
                        alRecibirNoticias?.invoke(resultado.first, resultado.second)
                        resultado
                    }
                }
            }
            val (qKraken, eKraken) = kraken.await()
            val (qYahoo, eYahoo) = yahoo.await()
            val rssResultados = rss.awaitAll()
            ResultadoRed(
                qKraken + qYahoo,
                deduplicar(
                    rssResultados.flatMap { it.first }
                        .sortedByDescending { it.publicadoEn }
                ).take(300),
                listOf(eKraken, eYahoo) + rssResultados.map { it.second }
            )
        }
    }

    /** Precio rápido de un solo activo para el detalle abierto (sondeo). */
    suspend fun precioRapido(def: AssetDef): Quote? = withContext(Dispatchers.IO) {
        val ahora = System.currentTimeMillis()
        try {
            if (def.fuente == "Kraken") {
                val par = paresKraken[def.id] ?: return@withContext null
                val (json, _) = get("https://api.kraken.com/0/public/Ticker?pair=$par")
                parseKrakenTicker(json, ahora).firstOrNull { it.assetId == def.id }
            } else {
                val simbolo = URLEncoder.encode(def.claveFuente, "UTF-8")
                val (json, _) = get(
                    "https://query1.finance.yahoo.com/v8/finance/chart/$simbolo?range=1d&interval=1m"
                )
                parseYahooChart(json, def, ahora)
            }
        } catch (_: Exception) { null }
    }

    /**
     * Serie real para el gráfico grande del detalle, por rango.
     * Kraken OHLC por intervalo; Yahoo chart rango/intervalo. Se recorta
     * a la ventana pedida y se reduce a 240 puntos conservando extremos.
     */
    suspend fun serieDetalle(def: AssetDef, rango: String): List<PuntoGrafico> =
        withContext(Dispatchers.IO) {
            val ventanaMs = when (rango) {
                "1H" -> 3_600_000L
                "24H" -> 86_400_000L
                "7D" -> 7 * 86_400_000L
                "30D" -> 30 * 86_400_000L
                "6M" -> 182 * 86_400_000L
                else -> 365 * 86_400_000L
            }
            val puntos = try {
                if (def.fuente == "Kraken") {
                    val par = paresKraken[def.id] ?: return@withContext emptyList()
                    val intervalo = when (rango) {
                        "1H" -> 1; "24H" -> 15; "7D" -> 60
                        "30D" -> 240; else -> 1440
                    }
                    val (json, _) = get(
                        "https://api.kraken.com/0/public/OHLC?pair=$par&interval=$intervalo"
                    )
                    parseKrakenOhlcPuntos(json)
                } else {
                    val simbolo = URLEncoder.encode(def.claveFuente, "UTF-8")
                    val (r, i) = when (rango) {
                        "1H" -> "1d" to "1m"
                        "24H" -> "1d" to "5m"
                        "7D" -> "1mo" to "60m"
                        "30D" -> "3mo" to "1d"
                        "6M" -> "6mo" to "1d"
                        else -> "1y" to "1d"
                    }
                    val (json, _) = get(
                        "https://query1.finance.yahoo.com/v8/finance/chart/$simbolo?range=$r&interval=$i"
                    )
                    parseYahooPuntos(json)
                }
            } catch (_: Exception) { emptyList() }
            val desde = System.currentTimeMillis() - ventanaMs
            reducirPuntos(puntos.filter { it.tiempoEn >= desde })
        }

    /**
     * Series históricas diarias reales (fase 4), ahora en paralelo:
     * Kraken OHLC diario y Yahoo chart 6 meses/1 día.
     */
    suspend fun descargarSeries(): Pair<List<SerieActivo>, List<ProviderStatus>> =
        withContext(Dispatchers.IO) {
            val ahora = System.currentTimeMillis()
            coroutineScope {
                val kraken = paresKraken.map { (assetId, par) ->
                    async {
                        try {
                            val (json, _) = get(
                                "https://api.kraken.com/0/public/OHLC?pair=$par&interval=1440"
                            )
                            val puntos = parseKrakenOhlcDiario(json)
                            if (puntos.isEmpty()) null
                            else SerieActivo(assetId, puntos, "Kraken OHLC diario", ahora)
                        } catch (_: Exception) { null }
                    }
                }
                val yahooDefs = ACTIVOS.filter { it.fuente == "Yahoo Finance" }
                val yahoo = yahooDefs.map { def ->
                    async {
                        try {
                            val simbolo = URLEncoder.encode(def.claveFuente, "UTF-8")
                            val (json, _) = get(
                                "https://query1.finance.yahoo.com/v8/finance/chart/" +
                                    "$simbolo?range=6mo&interval=1d"
                            )
                            val puntos = parseYahooHistorico(json)
                            if (puntos.isEmpty()) null
                            else SerieActivo(def.id, puntos, "Yahoo Finance diario", ahora)
                        } catch (_: Exception) { null }
                    }
                }
                val seriesKraken = kraken.awaitAll().filterNotNull()
                val seriesYahoo = yahoo.awaitAll().filterNotNull()
                val estados = listOf(
                    ProviderStatus(
                        "Kraken histórico", seriesKraken.isNotEmpty(), 0,
                        if (seriesKraken.size == paresKraken.size)
                            "Serie diaria de 5 criptomonedas"
                        else "Parcial: ${seriesKraken.size} de ${paresKraken.size} series",
                        ahora, "${seriesKraken.size}/${paresKraken.size} series"
                    ),
                    ProviderStatus(
                        "Yahoo histórico", seriesYahoo.isNotEmpty(), 0,
                        if (seriesYahoo.size == yahooDefs.size)
                            "Serie diaria 6 meses: metales, petróleo, índices y divisas"
                        else "Parcial: ${seriesYahoo.size} de ${yahooDefs.size} series",
                        ahora, "${seriesYahoo.size}/${yahooDefs.size} series"
                    )
                )
                (seriesKraken + seriesYahoo) to estados
            }
        }
}
