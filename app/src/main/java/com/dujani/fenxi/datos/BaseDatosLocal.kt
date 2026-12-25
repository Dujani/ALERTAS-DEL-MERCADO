// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.datos

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.diseno.*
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
    val serie: String, val fuente: String, val actualizadoEn: Long,
    /** Mini-velas serializadas hora:apertura:maximo:minimo:cierre (0.4.2). */
    val velas: String = ""
) {
    fun aQuote() = Quote(
        assetId, precio, variacion24h,
        serie.split(",").mapNotNull { it.toDoubleOrNull() }, fuente, actualizadoEn,
        velas = velas.split(",").mapNotNull { trozo ->
            val p = trozo.split(":")
            if (p.size != 5) null else {
                val t = p[0].toLongOrNull()
                val a = p[1].toDoubleOrNull(); val mx = p[2].toDoubleOrNull()
                val mn = p[3].toDoubleOrNull(); val c = p[4].toDoubleOrNull()
                if (t == null || a == null || mx == null || mn == null || c == null) {
                    null
                } else Vela(t, a, mx, mn, c)
            }
        }
    )
    companion object {
        fun de(q: Quote) = QuoteEntity(
            q.assetId, q.precio, q.variacion24h,
            q.serie.joinToString(","), q.fuente, q.actualizadoEn,
            q.velas.takeLast(48).joinToString(",") {
                "${it.tiempoEn}:${it.apertura}:${it.maximo}:${it.minimo}:${it.cierre}"
            }
        )
    }
}

@Entity(tableName = "miedo_codicia")
data class MiedoCodiciaEntity(
    @PrimaryKey val id: Int = 1, val valor: Int, val valorAyer: Int?,
    val datoEn: Long, val obtenidoEn: Long
) {
    fun aMiedoCodicia() = MiedoCodicia(
        valor, clasificacionMiedoCodicia(valor), valorAyer, datoEn, obtenidoEn
    )
    companion object {
        fun de(m: MiedoCodicia) = MiedoCodiciaEntity(
            1, m.valor, m.valorAyer, m.datoEn, m.obtenidoEn
        )
    }
}

@Entity(tableName = "news")
data class NewsEntity(
    @PrimaryKey val enlace: String, val titulo: String, val fuente: String,
    val idioma: String, val categoria: String, val publicadoEn: Long, val resumen: String,
    val primaria: Boolean = false, val primeraVistaEn: Long = 0L,
    // Fase 19: caché de traducción (original intacto en titulo/resumen).
    val tituloTraducido: String = "", val resumenTraducido: String = "",
    val idiomaDetectado: String = "",
    val estadoTraduccion: String = "SIN_PROCESAR",
    val motivoTraduccion: String = ""
) {
    fun aNews() = NewsItem(
        titulo, enlace, fuente, idioma, categoria, publicadoEn, resumen,
        primaria, primeraVistaEn, tituloTraducido, resumenTraducido,
        idiomaDetectado, estadoTraduccion, motivoTraduccion
    )
    companion object {
        fun de(n: NewsItem) = NewsEntity(
            n.enlace, n.titulo, n.fuente, n.idioma, n.categoria, n.publicadoEn,
            n.resumen, n.primaria, n.primeraVistaEn, n.tituloTraducido,
            n.resumenTraducido, n.idiomaDetectado, n.estadoTraduccion,
            n.motivoTraduccion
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

@Entity(tableName = "anomalias_historial")
data class AnomaliaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val assetId: String, val simbolo: String, val zRendimiento: Double?,
    val variacion24h: Double, val precio: Double, val sinNoticia: Boolean,
    val explicacion: String, val detectadaEn: Long
)

@Entity(tableName = "eventos_macro")
data class EventoMacroEntity(
    @PrimaryKey val id: String, val organismo: String, val titulo: String,
    val detalle: String, val instanteEn: Long, val zonaOrigen: String,
    val impacto: String, val enlace: String, val fuente: String,
    val guardadoEn: Long
) {
    fun aEvento() = EventoMacro(
        id, organismo, titulo, detalle, instanteEn, zonaOrigen,
        ImpactoMacro.entries.firstOrNull { it.name == impacto }
            ?: ImpactoMacro.MEDIO,
        enlace, fuente
    )
    companion object {
        fun de(e: EventoMacro, ahoraMs: Long) = EventoMacroEntity(
            e.id, e.organismo, e.titulo, e.detalle, e.instanteEn,
            e.zonaOrigen, e.impacto.name, e.enlace, e.fuente, ahoraMs
        )
    }
}

/** Caché genérica de la fase 5 (flujos) para pintar al instante. */
@Entity(tableName = "cache_fase5")
data class CacheFase5Entity(
    @PrimaryKey val clave: String, val texto: String, val obtenidoEn: Long
)


/** Memoria histórica fase 8: escenarios, informes, simulaciones e investigaciones. */
@Entity(tableName = "memoria_fase8")
data class MemoriaFase8Entity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipo: String,            // ESCENARIO / INFORME / SIMULACION / INVESTIGACION
    val assetId: String,
    val simbolo: String,
    val titulo: String,
    val detalle: String,         // texto completo exportable
    val sesgo: String,           // ALCISTA/NEUTRAL/BAJISTA o ""
    val probabilidad: Int,
    val precio: Double,
    val creadoEn: Long
)

/** Ajuste de aprendizaje medido (fase 9): declarado y reversible. */
@Entity(tableName = "ajustes_aprendizaje")
data class AjusteAprendizajeEntity(
    @PrimaryKey val clave: String,
    val titulo: String,
    val detalle: String,
    val deltaConfianza: Int,
    val n: Int,
    val estado: String,          // APLICADO / DESCARTADO / REVERTIDO
    val decididoEn: Long
)

/** Historial de análisis IA (fase 6), con modo y coste medidos. */
@Entity(tableName = "analisis_ia")
data class AnalisisIAEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val assetId: String, val simbolo: String, val nombre: String,
    val precio: Double, val variacion24h: Double, val sesgo: String,
    val puntuacion: Int, val confianza: Int, val resumen: String,
    /** Evidencias serializadas: titulo|detalle|aFavor|fuente|hora|enlace. */
    val evidencias: String, val riesgos: String, val invalidacion: String,
    val escenarios: String, val modoUsado: String, val proveedor: String,
    val modelo: String, val generadoEn: Long, val costeUsd: Double?,
    val tokensEntrada: Int, val tokensSalida: Int, val textoRemoto: String?
) {
    fun aAnalisis() = AnalisisIA(
        assetId, simbolo, nombre, precio, variacion24h, sesgo, puntuacion,
        confianza, resumen,
        evidencias.lines().filter { it.isNotBlank() }.map { linea ->
            val t = linea.split("\u0001")
            EvidenciaIA(
                t.getOrElse(0) { "" }, t.getOrElse(1) { "" },
                when (t.getOrElse(2) { "" }) {
                    "1" -> true; "0" -> false; else -> null
                },
                t.getOrElse(3) { "" }, t.getOrElse(4) { "0" }.toLongOrNull() ?: 0L,
                t.getOrElse(5) { "" }.ifBlank { null }
            )
        },
        riesgos.lines().filter { it.isNotBlank() },
        invalidacion,
        escenarios.lines().filter { it.isNotBlank() }.map { linea ->
            val t = linea.split("\u0001")
            EscenarioIA(
                t.getOrElse(0) { "" },
                t.getOrElse(1) { "0" }.toIntOrNull() ?: 0,
                t.getOrElse(2) { "" }
            )
        },
        modoUsado, proveedor, modelo, generadoEn, costeUsd,
        tokensEntrada, tokensSalida, textoRemoto
    )
    companion object {
        fun de(a: AnalisisIA) = AnalisisIAEntity(
            assetId = a.assetId, simbolo = a.simbolo, nombre = a.nombre,
            precio = a.precio, variacion24h = a.variacion24h,
            sesgo = a.sesgo, puntuacion = a.puntuacion,
            confianza = a.confianza, resumen = a.resumen,
            evidencias = a.evidencias.joinToString("\n") { e ->
                listOf(
                    e.titulo, e.detalle,
                    when (e.aFavor) { true -> "1"; false -> "0"; null -> "" },
                    e.fuente, e.horaEn.toString(), e.enlace ?: ""
                ).joinToString("\u0001") { it.replace("\n", " ") }
            },
            riesgos = a.riesgos.joinToString("\n") { it.replace("\n", " ") },
            invalidacion = a.invalidacion,
            escenarios = a.escenarios.joinToString("\n") { e ->
                listOf(e.nombre, e.probabilidadPct.toString(), e.descripcion)
                    .joinToString("\u0001") { it.replace("\n", " ") }
            },
            modoUsado = a.modoUsado, proveedor = a.proveedor,
            modelo = a.modelo, generadoEn = a.generadoEn,
            costeUsd = a.costeUsd, tokensEntrada = a.tokensEntrada,
            tokensSalida = a.tokensSalida, textoRemoto = a.textoRemoto
        )
    }
}

/** Autodiagnóstico de fuentes (fase 7): medición real guardada. */
@Entity(tableName = "diagnosticos")
data class DiagnosticoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fuente: String, val estado: String, val latenciaMs: Long?,
    val detalle: String, val comprobadoEn: Long
)

/** Alertas traídas del servidor propio (fase 7). */
@Entity(tableName = "alertas_servidor")
data class AlertaServidorEntity(
    @PrimaryKey val id: String, val assetId: String, val simbolo: String,
    val titulo: String, val detalle: String, val nivel: String,
    val puntuacion: Int, val precio: Double?, val creadaEn: Long,
    val confirmada: Boolean
) {
    fun aAlerta() = AlertaServidor(
        id, assetId, simbolo, puntuacion, titulo, detalle, nivel,
        precio, creadaEn, confirmada
    )
    companion object {
        fun de(a: AlertaServidor) = AlertaServidorEntity(
            a.id, a.assetId, a.simbolo, a.titulo, a.detalle, a.nivel,
            a.puntuacion, a.precio, a.creadaEn, a.confirmada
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

    /** Fase 62: eliminar todas las reglas de una vez. */
    @Query("DELETE FROM reglas")
    suspend fun borrarTodasReglas()

    @Query("UPDATE reglas SET ultimaDisparadaEn = :cuando WHERE id = :id")
    suspend fun marcarReglaDisparada(id: Long, cuando: Long)

    @Query("SELECT * FROM alertas ORDER BY disparadaEn DESC LIMIT 200")
    suspend fun alertas(): List<AlertaEntity>

    @Query("SELECT * FROM alertas WHERE id = :id")
    suspend fun alerta(id: Long): AlertaEntity?

    @Insert
    suspend fun insertarAlerta(a: AlertaEntity): Long

    /** Fase 63: eliminar una alerta disparada (p. ej. la de
     *  S&P 500 que quedaba permanente sin boton). Se borra el
     *  grupo visible completo (misma descripcion y puntuacion)
     *  para que no reaparezca su duplicada. */
    @Query("DELETE FROM alertas WHERE descripcion = :descripcion AND puntuacion = :puntuacion")
    suspend fun borrarAlertaDisparada(descripcion: String, puntuacion: Int)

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

    // ----- 0.4.2: miedo y codicia guardado para pintar al instante -----
    @Query("SELECT * FROM miedo_codicia WHERE id = 1")
    suspend fun miedoCodicia(): MiedoCodiciaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarMiedoCodicia(m: MiedoCodiciaEntity)

    // ----- Fase 5: anomalías, calendario macro y caché de flujos -----
    @Query("SELECT * FROM anomalias_historial ORDER BY detectadaEn DESC LIMIT 100")
    suspend fun anomaliasHistorial(): List<AnomaliaEntity>

    @Insert
    suspend fun insertarAnomalias(a: List<AnomaliaEntity>)

    @Query("DELETE FROM anomalias_historial WHERE id NOT IN " +
        "(SELECT id FROM anomalias_historial ORDER BY detectadaEn DESC LIMIT 300)")
    suspend fun podarAnomalias()

    @Query("SELECT * FROM eventos_macro ORDER BY instanteEn ASC")
    suspend fun eventosMacro(): List<EventoMacroEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarEventosMacro(e: List<EventoMacroEntity>)

    @Query("SELECT * FROM cache_fase5 WHERE clave = :clave")
    suspend fun cacheFase5(clave: String): CacheFase5Entity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarCacheFase5(c: CacheFase5Entity)

    // ----- Fase 6: historial de análisis IA -----
    @Query("SELECT * FROM analisis_ia ORDER BY generadoEn DESC LIMIT 50")
    suspend fun analisisIA(): List<AnalisisIAEntity>

    @Insert
    suspend fun insertarAnalisisIA(a: AnalisisIAEntity): Long

    @Query("DELETE FROM analisis_ia WHERE id NOT IN " +
        "(SELECT id FROM analisis_ia ORDER BY generadoEn DESC LIMIT 100)")
    suspend fun podarAnalisisIA()

    // ----- Fase 7: autodiagnóstico y alertas del servidor -----
    @Insert
    suspend fun insertarDiagnosticos(d: List<DiagnosticoEntity>)

    @Query("DELETE FROM diagnosticos WHERE id NOT IN " +
        "(SELECT id FROM diagnosticos ORDER BY comprobadoEn DESC LIMIT 300)")
    suspend fun podarDiagnosticos()

    @Query("SELECT * FROM diagnosticos ORDER BY comprobadoEn DESC LIMIT 60")
    suspend fun diagnosticos(): List<DiagnosticoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarAlertasServidor(a: List<AlertaServidorEntity>)

    @Query("SELECT * FROM alertas_servidor ORDER BY creadaEn DESC LIMIT 100")
    suspend fun alertasServidor(): List<AlertaServidorEntity>

    // ----- Fase 8: memoria histórica -----
    @Insert
    suspend fun insertarMemoriaFase8(m: MemoriaFase8Entity): Long

    @Query("SELECT * FROM memoria_fase8 ORDER BY creadoEn DESC LIMIT 100")
    suspend fun memoriaFase8(): List<MemoriaFase8Entity>

    @Query("DELETE FROM memoria_fase8 WHERE id NOT IN " +
        "(SELECT id FROM memoria_fase8 ORDER BY creadoEn DESC LIMIT 300)")
    suspend fun podarMemoriaFase8()

    // ----- Fase 9: aprendizaje medido -----
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarAjusteAprendizaje(a: AjusteAprendizajeEntity)

    @Query("SELECT * FROM ajustes_aprendizaje ORDER BY decididoEn DESC")
    suspend fun ajustesAprendizaje(): List<AjusteAprendizajeEntity>
}

@Database(
    entities = [
        QuoteEntity::class, NewsEntity::class, ReglaEntity::class,
        AlertaEntity::class, SeguimientoEntity::class, EvaluacionEntity::class,
        ReglaNoticiaEntity::class, SerieEntity::class, MiedoCodiciaEntity::class,
        AnomaliaEntity::class, EventoMacroEntity::class, CacheFase5Entity::class,
        AnalisisIAEntity::class, DiagnosticoEntity::class,
        AlertaServidorEntity::class, MemoriaFase8Entity::class,
        AjusteAprendizajeEntity::class
    ],
    version = 11, exportSchema = false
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

        private val MIGRACION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `quotes` ADD COLUMN `velas` TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `miedo_codicia` (" +
                        "`id` INTEGER NOT NULL, `valor` INTEGER NOT NULL, " +
                        "`valorAyer` INTEGER, `datoEn` INTEGER NOT NULL, " +
                        "`obtenidoEn` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }

        private val MIGRACION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `anomalias_historial` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`assetId` TEXT NOT NULL, `simbolo` TEXT NOT NULL, " +
                        "`zRendimiento` REAL, `variacion24h` REAL NOT NULL, " +
                        "`precio` REAL NOT NULL, `sinNoticia` INTEGER NOT NULL, " +
                        "`explicacion` TEXT NOT NULL, `detectadaEn` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `eventos_macro` (" +
                        "`id` TEXT NOT NULL, `organismo` TEXT NOT NULL, " +
                        "`titulo` TEXT NOT NULL, `detalle` TEXT NOT NULL, " +
                        "`instanteEn` INTEGER NOT NULL, `zonaOrigen` TEXT NOT NULL, " +
                        "`impacto` TEXT NOT NULL, `enlace` TEXT NOT NULL, " +
                        "`fuente` TEXT NOT NULL, `guardadoEn` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `cache_fase5` (" +
                        "`clave` TEXT NOT NULL, `texto` TEXT NOT NULL, " +
                        "`obtenidoEn` INTEGER NOT NULL, PRIMARY KEY(`clave`))"
                )
            }
        }

        private val MIGRACION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `analisis_ia` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`assetId` TEXT NOT NULL, `simbolo` TEXT NOT NULL, " +
                        "`nombre` TEXT NOT NULL, `precio` REAL NOT NULL, " +
                        "`variacion24h` REAL NOT NULL, `sesgo` TEXT NOT NULL, " +
                        "`puntuacion` INTEGER NOT NULL, " +
                        "`confianza` INTEGER NOT NULL, `resumen` TEXT NOT NULL, " +
                        "`evidencias` TEXT NOT NULL, `riesgos` TEXT NOT NULL, " +
                        "`invalidacion` TEXT NOT NULL, " +
                        "`escenarios` TEXT NOT NULL, `modoUsado` TEXT NOT NULL, " +
                        "`proveedor` TEXT NOT NULL, `modelo` TEXT NOT NULL, " +
                        "`generadoEn` INTEGER NOT NULL, `costeUsd` REAL, " +
                        "`tokensEntrada` INTEGER NOT NULL, " +
                        "`tokensSalida` INTEGER NOT NULL, `textoRemoto` TEXT)"
                )
            }
        }

        private val MIGRACION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `diagnosticos` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`fuente` TEXT NOT NULL, `estado` TEXT NOT NULL, " +
                        "`latenciaMs` INTEGER, `detalle` TEXT NOT NULL, " +
                        "`comprobadoEn` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `alertas_servidor` (" +
                        "`id` TEXT NOT NULL, `assetId` TEXT NOT NULL, " +
                        "`simbolo` TEXT NOT NULL, `titulo` TEXT NOT NULL, " +
                        "`detalle` TEXT NOT NULL, `nivel` TEXT NOT NULL, " +
                        "`puntuacion` INTEGER NOT NULL, `precio` REAL, " +
                        "`creadaEn` INTEGER NOT NULL, " +
                        "`confirmada` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }

        private val MIGRACION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `memoria_fase8` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`tipo` TEXT NOT NULL, `assetId` TEXT NOT NULL, " +
                        "`simbolo` TEXT NOT NULL, `titulo` TEXT NOT NULL, " +
                        "`detalle` TEXT NOT NULL, `sesgo` TEXT NOT NULL, " +
                        "`probabilidad` INTEGER NOT NULL, " +
                        "`precio` REAL NOT NULL, `creadoEn` INTEGER NOT NULL)"
                )
            }
        }

        private val MIGRACION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `ajustes_aprendizaje` (" +
                        "`clave` TEXT NOT NULL, `titulo` TEXT NOT NULL, " +
                        "`detalle` TEXT NOT NULL, `deltaConfianza` INTEGER NOT NULL, " +
                        "`n` INTEGER NOT NULL, `estado` TEXT NOT NULL, " +
                        "`decididoEn` INTEGER NOT NULL, PRIMARY KEY(`clave`))"
                )
            }
        }

        private val MIGRACION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Fase 19: caché de traducción junto al original.
                db.execSQL("ALTER TABLE `news` ADD COLUMN `tituloTraducido` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `news` ADD COLUMN `resumenTraducido` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `news` ADD COLUMN `idiomaDetectado` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `news` ADD COLUMN `estadoTraduccion` TEXT NOT NULL DEFAULT 'SIN_PROCESAR'")
                db.execSQL("ALTER TABLE `news` ADD COLUMN `motivoTraduccion` TEXT NOT NULL DEFAULT ''")
            }
        }

        fun get(context: Context): CryptoDb = instancia ?: synchronized(this) {
            instancia ?: Room.databaseBuilder(
                context.applicationContext, CryptoDb::class.java, "cryptoalert.db"
            ).addMigrations(
                MIGRACION_1_2, MIGRACION_2_3, MIGRACION_3_4, MIGRACION_4_5, MIGRACION_5_6,
                MIGRACION_6_7, MIGRACION_7_8, MIGRACION_8_9, MIGRACION_9_10, MIGRACION_10_11
            ).build().also { instancia = it }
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
    val sondeoSegundos: Int = 5,
    /** Umbral editable de grandes movimientos, en USD (0.4.2). */
    val umbralBallenasUsd: Double = 250_000.0,
    /** Umbrales en monedas por activo: "btc:10,eth:100" (0.4.2). */
    val umbralMonedas: String = "",
    /** Alerta opcional de ballenas, desactivada por defecto (0.4.2). */
    val alertaBallenas: Boolean = false,
    val alertaBallenasUltimaEn: Long = 0L,
    /** Activos seguidos del mercado completo, codificados (0.4.2). */
    val seguidosExtra: Set<String> = emptySet(),
    /** Umbral Z editable del detector de anomalías (fase 5). */
    val umbralZAnomalia: Double = 2.5,
    /** Alerta opcional de anomalías, desactivada por defecto (fase 5). */
    val alertaAnomalias: Boolean = false,
    val alertaAnomaliasUltimaEn: Long = 0L,
    /** Recordatorio opcional de eventos macro (fase 5). */
    val recordatorioMacro: Boolean = false,
    val recordatorioMacroHoras: Int = 24,
    val macroAvisados: Set<String> = emptySet(),
    /** Fase 6: modo IA elegido (LOCAL/ONLINE/NUBE/AUTOMATICO). */
    val modoIA: String = "AUTOMATICO",
    val proveedorIA: String = "OPENAI",
    val modeloIA: String = "",
    val endpointCompatible: String = "",
    /** Servidor propio Casa/Rentado compatible con OpenAI (fase 6). */
    val endpointNube: String = "",
    val modeloNube: String = "",
    /** Límite de gasto mensual IA en USD (0 = sin límite fijado). */
    val limiteGastoIAUsd: Double = 5.0,
    val gastoIAUsd: Double = 0.0,
    val gastoIAMes: String = "",
    val tokensIAEntradaMes: Int = 0,
    val tokensIASalidaMes: Int = 0,
    val avisoGastoIA: Boolean = true,
    /** Destino exacto consentido para enviar el contexto (fase 6). */
    val consentimientoIA: String = "",
    /** Fase 7: servidor propio Casa/Rentado (URL sin token). */
    val urlServidor: String = "",
    val tipoServidor: String = "CASA",
    val vigilanciaServidorActiva: Boolean = false,
    /** URL exacta consentida para sincronizar reglas/seguimiento. */
    val consentimientoServidor: String = "",
    val ultimaSincronizacionEn: Long = 0L,
    val pushCriticasInmediatas: Boolean = true,
    val pushResumenDiario: Boolean = false,
    val pushResumenHora: Int = 8,
    val pushSilencioNocturno: Boolean = false,
    /** Prioridades push activas: "CRITICA,ALTA,MEDIA". */
    val pushPrioridades: String = "CRITICA,ALTA,MEDIA",
    /** Fase 48/68 TEMAS: fuente, contorno 0-100 y ALTURA DE
     *  CONTORNOS 0-100 (misma clave guardada de antes). */
    val temaFuente: String = "SISTEMA",
    val temaContorno: Int = 60,
    val temaAnchoControles: Int = 50,
    /** Fase 78: color de contornos 24 bits (ARGB), predeterminado naranja. */
    val colorContorno: Int = 0xFFFF7A1A.toInt(),
    /** Fase 54: fuente descargada/subida (nombre y archivo). */
    val fuentePersonalizada: String = "",
    val fuentePersonalizadaArchivo: String = "",
    /** Fase 56: divisa elegida que convierte las cifras. */
    val moneda: String = "USD",
    /** Fase 57: idioma elegido (etiqueta BCP 47, cualquier idioma). */
    val idioma: String = "es-MX",
    /** Fase 62: estilo de fuente NORMAL, BOLD o ITÁLICA. */
    val estiloFuente: String = "NORMAL",
    /** Fase 67: tamano de fuente principal y de descripcion,
     *  barras 0-100 aplicadas a toda la aplicacion. */
    val tamanoFuentePrincipal: Int = 50,
    val tamanoFuenteDescripcion: Int = 50
) {
    fun seguidosExtraDefs(): List<AssetDef> =
        seguidosExtra.mapNotNull { decodificarSeguido(it) }
    fun umbralMonedasDe(assetId: String): Double =
        umbralMonedas.split(",").firstNotNullOfOrNull { trozo ->
            val partes = trozo.split(":")
            if (partes.size == 2 && partes[0] == assetId) {
                partes[1].toDoubleOrNull()
            } else null
        } ?: 0.0
}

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
    private val claveUmbralBallenas = doublePreferencesKey("umbral_ballenas_usd")
    private val claveUmbralMonedas = stringPreferencesKey("umbral_monedas")
    private val claveAlertaBallenas = booleanPreferencesKey("alerta_ballenas")
    private val claveAlertaBallenasUltima = longPreferencesKey("alerta_ballenas_ultima")
    private val claveSeguidos = stringSetPreferencesKey("seguidos_extra")
    private val claveUmbralZ = doublePreferencesKey("umbral_z_anomalia")
    private val claveAlertaAnomalias = booleanPreferencesKey("alerta_anomalias")
    private val claveAlertaAnomaliasUltima = longPreferencesKey("alerta_anomalias_ultima")
    private val claveRecordatorioMacro = booleanPreferencesKey("recordatorio_macro")
    private val claveRecordatorioHoras = intPreferencesKey("recordatorio_macro_horas")
    private val claveMacroAvisados = stringSetPreferencesKey("macro_avisados")
    private val claveModoIA = stringPreferencesKey("modo_ia")
    private val claveProveedorIA = stringPreferencesKey("proveedor_ia")
    private val claveModeloIA = stringPreferencesKey("modelo_ia")
    private val claveEndpointCompatible = stringPreferencesKey("endpoint_compatible_ia")
    private val claveEndpointNube = stringPreferencesKey("endpoint_nube_ia")
    private val claveModeloNube = stringPreferencesKey("modelo_nube_ia")
    private val claveLimiteGastoIA = doublePreferencesKey("limite_gasto_ia_usd")
    private val claveGastoIA = doublePreferencesKey("gasto_ia_usd")
    private val claveGastoIAMes = stringPreferencesKey("gasto_ia_mes")
    private val claveTokensIAEntrada = intPreferencesKey("tokens_ia_entrada_mes")
    private val claveTokensIASalida = intPreferencesKey("tokens_ia_salida_mes")
    private val claveAvisoGastoIA = booleanPreferencesKey("aviso_gasto_ia")
    private val claveConsentimientoIA = stringPreferencesKey("consentimiento_ia")
    private val claveUrlServidor = stringPreferencesKey("url_servidor")
    private val claveTipoServidor = stringPreferencesKey("tipo_servidor")
    private val claveVigilanciaServidor = booleanPreferencesKey("vigilancia_servidor")
    private val claveConsentimientoServidor = stringPreferencesKey("consentimiento_servidor")
    private val claveUltimaSincronizacion = longPreferencesKey("ultima_sincronizacion")
    private val clavePushCriticas = booleanPreferencesKey("push_criticas")
    private val clavePushResumen = booleanPreferencesKey("push_resumen_diario")
    private val clavePushResumenHora = intPreferencesKey("push_resumen_hora")
    private val clavePushSilencio = booleanPreferencesKey("push_silencio_nocturno")
    private val clavePushPrioridades = stringPreferencesKey("push_prioridades")
    private val claveTemaFuente = stringPreferencesKey("tema_fuente48")
    private val claveTemaContorno = intPreferencesKey("tema_contorno48")
    private val claveTemaAncho = intPreferencesKey("tema_ancho48")
    private val claveColorContorno78 = intPreferencesKey("color_contorno_78")
    private val claveFuentePers = stringPreferencesKey("fuente_pers54")
    private val claveFuentePersArchivo = stringPreferencesKey("fuente_pers_archivo54")
    private val claveMoneda56 = stringPreferencesKey("moneda56")
    private val claveIdioma57 = stringPreferencesKey("idioma57")
    private val claveEstiloFuente62 =
        stringPreferencesKey("estilo_fuente62")
    private val claveTamanoPrincipal67 =
        intPreferencesKey("tamano_fuente_principal67")
    private val claveTamanoDescripcion67 =
        intPreferencesKey("tamano_fuente_descripcion67")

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
            sondeoSegundos = p[claveSondeo] ?: 5,
            umbralBallenasUsd = p[claveUmbralBallenas] ?: 250_000.0,
            umbralMonedas = p[claveUmbralMonedas] ?: "",
            alertaBallenas = p[claveAlertaBallenas] ?: false,
            alertaBallenasUltimaEn = p[claveAlertaBallenasUltima] ?: 0L,
            seguidosExtra = p[claveSeguidos] ?: emptySet(),
            umbralZAnomalia = p[claveUmbralZ] ?: 2.5,
            alertaAnomalias = p[claveAlertaAnomalias] ?: false,
            alertaAnomaliasUltimaEn = p[claveAlertaAnomaliasUltima] ?: 0L,
            recordatorioMacro = p[claveRecordatorioMacro] ?: false,
            recordatorioMacroHoras = p[claveRecordatorioHoras] ?: 24,
            macroAvisados = p[claveMacroAvisados] ?: emptySet(),
            modoIA = p[claveModoIA] ?: "AUTOMATICO",
            proveedorIA = p[claveProveedorIA] ?: "OPENAI",
            modeloIA = p[claveModeloIA] ?: "",
            endpointCompatible = p[claveEndpointCompatible] ?: "",
            endpointNube = p[claveEndpointNube] ?: "",
            modeloNube = p[claveModeloNube] ?: "",
            limiteGastoIAUsd = p[claveLimiteGastoIA] ?: 5.0,
            gastoIAUsd = p[claveGastoIA] ?: 0.0,
            gastoIAMes = p[claveGastoIAMes] ?: "",
            tokensIAEntradaMes = p[claveTokensIAEntrada] ?: 0,
            tokensIASalidaMes = p[claveTokensIASalida] ?: 0,
            avisoGastoIA = p[claveAvisoGastoIA] ?: true,
            consentimientoIA = p[claveConsentimientoIA] ?: "",
            urlServidor = p[claveUrlServidor] ?: "",
            tipoServidor = p[claveTipoServidor] ?: "CASA",
            vigilanciaServidorActiva = p[claveVigilanciaServidor] ?: false,
            consentimientoServidor = p[claveConsentimientoServidor] ?: "",
            ultimaSincronizacionEn = p[claveUltimaSincronizacion] ?: 0L,
            pushCriticasInmediatas = p[clavePushCriticas] ?: true,
            pushResumenDiario = p[clavePushResumen] ?: false,
            pushResumenHora = p[clavePushResumenHora] ?: 8,
            pushSilencioNocturno = p[clavePushSilencio] ?: false,
            pushPrioridades = p[clavePushPrioridades] ?: "CRITICA,ALTA,MEDIA",
            temaFuente = p[claveTemaFuente] ?: "SISTEMA",
            temaContorno = p[claveTemaContorno] ?: 60,
            temaAnchoControles = p[claveTemaAncho] ?: 50,
            colorContorno = p[claveColorContorno78] ?: 0xFFFF7A1A.toInt(),
            fuentePersonalizada = p[claveFuentePers] ?: "",
            fuentePersonalizadaArchivo = p[claveFuentePersArchivo] ?: "",
            moneda = p[claveMoneda56] ?: "USD",
            idioma = p[claveIdioma57] ?: "es-MX",
            estiloFuente = InstalacionFreellmapiCore.estiloFuenteValido62(
                p[claveEstiloFuente62] ?: "NORMAL"),
            tamanoFuentePrincipal =
                (p[claveTamanoPrincipal67] ?: 50).coerceIn(0, 100),
            tamanoFuenteDescripcion =
                (p[claveTamanoDescripcion67] ?: 50).coerceIn(0, 100)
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
            p[claveUmbralBallenas] = a.umbralBallenasUsd
            p[claveUmbralMonedas] = a.umbralMonedas
            p[claveAlertaBallenas] = a.alertaBallenas
            p[claveAlertaBallenasUltima] = a.alertaBallenasUltimaEn
            p[claveSeguidos] = a.seguidosExtra
            p[claveUmbralZ] = a.umbralZAnomalia
            p[claveAlertaAnomalias] = a.alertaAnomalias
            p[claveAlertaAnomaliasUltima] = a.alertaAnomaliasUltimaEn
            p[claveRecordatorioMacro] = a.recordatorioMacro
            p[claveRecordatorioHoras] = a.recordatorioMacroHoras
            p[claveMacroAvisados] = a.macroAvisados
            p[claveModoIA] = a.modoIA
            p[claveProveedorIA] = a.proveedorIA
            p[claveModeloIA] = a.modeloIA
            p[claveEndpointCompatible] = a.endpointCompatible
            p[claveEndpointNube] = a.endpointNube
            p[claveModeloNube] = a.modeloNube
            p[claveLimiteGastoIA] = a.limiteGastoIAUsd
            p[claveGastoIA] = a.gastoIAUsd
            p[claveGastoIAMes] = a.gastoIAMes
            p[claveTokensIAEntrada] = a.tokensIAEntradaMes
            p[claveTokensIASalida] = a.tokensIASalidaMes
            p[claveAvisoGastoIA] = a.avisoGastoIA
            p[claveConsentimientoIA] = a.consentimientoIA
            p[claveUrlServidor] = a.urlServidor
            p[claveTipoServidor] = a.tipoServidor
            p[claveVigilanciaServidor] = a.vigilanciaServidorActiva
            p[claveConsentimientoServidor] = a.consentimientoServidor
            p[claveUltimaSincronizacion] = a.ultimaSincronizacionEn
            p[clavePushCriticas] = a.pushCriticasInmediatas
            p[clavePushResumen] = a.pushResumenDiario
            p[clavePushResumenHora] = a.pushResumenHora
            p[clavePushSilencio] = a.pushSilencioNocturno
            p[clavePushPrioridades] = a.pushPrioridades
            p[claveTemaFuente] = a.temaFuente
            p[claveTemaContorno] = a.temaContorno.coerceIn(0, 100)
            p[claveTemaAncho] = a.temaAnchoControles.coerceIn(0, 100)
            p[claveColorContorno78] = a.colorContorno
            p[claveFuentePers] = a.fuentePersonalizada
            p[claveFuentePersArchivo] = a.fuentePersonalizadaArchivo
            p[claveMoneda56] = a.moneda.uppercase()
            p[claveIdioma57] = a.idioma
            p[claveEstiloFuente62] =
                InstalacionFreellmapiCore.estiloFuenteValido62(a.estiloFuente)
            p[claveTamanoPrincipal67] =
                a.tamanoFuentePrincipal.coerceIn(0, 100)
            p[claveTamanoDescripcion67] =
                a.tamanoFuenteDescripcion.coerceIn(0, 100)
        }
    }

    suspend fun leer(): Ajustes = flujo.first()
}

data class ResultadoRed(
    val quotes: List<Quote>, val news: List<NewsItem>,
    val estados: List<ProviderStatus>,
    val miedoCodicia: MiedoCodicia? = null
)

object Red {
    /** Fase 92: claves de Dujani (boveda) para CoinMarketCap,
     *  Twelve Data y Alpha Vantage. Sin clave guardada esas
     *  fuentes no se llaman y no se inventa su dato. */
    @Volatile var clavesPrecio92: Map<String, String> = emptyMap()

    // Corrección 0.4.1: antes todo era secuencial (30 peticiones de
    // precios+noticias y 12 de series, una tras otra, y la pantalla no
    // pintaba hasta terminar la última). Ahora cada fuente va en
    // paralelo con timeout corto y avisa en cuanto responde para que
    // la interfaz pinte por partes sobre la caché.
    internal fun getPublico(url: String): Pair<String, Long> = get(url)

    internal fun postPublico(url: String, cuerpoJson: String): Pair<String, Long> {
        val inicio = System.currentTimeMillis()
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 6000
        con.readTimeout = 12000
        con.requestMethod = "POST"
        con.doOutput = true
        con.setRequestProperty("User-Agent", "FENXI/0.4 (Android; github.com/Dujani/FENXI)")
        con.setRequestProperty("Content-Type", "application/json")
        con.setRequestProperty("Accept-Encoding", "gzip")
        try {
            con.outputStream.use { it.write(cuerpoJson.toByteArray(Charsets.UTF_8)) }
            val codigo = con.responseCode
            val crudo = if (codigo in 200..299) con.inputStream else con.errorStream
            val flujo = if (con.contentEncoding?.contains("gzip", true) == true) {
                GZIPInputStream(crudo)
            } else crudo
            val texto = BufferedReader(InputStreamReader(flujo, Charsets.UTF_8))
                .use { it.readText() }
            if (codigo !in 200..299) throw IllegalStateException("HTTP $codigo")
            return texto to (System.currentTimeMillis() - inicio)
        } finally {
            con.disconnect()
        }
    }

    private fun get(url: String): Pair<String, Long> {
        val inicio = System.currentTimeMillis()
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 6000
        con.readTimeout = 8000
        con.setRequestProperty("User-Agent", "FENXI/0.4 (Android; github.com/Dujani/FENXI)")
        con.setRequestProperty("Accept", "application/json, application/rss+xml, text/xml")
        con.setRequestProperty("Accept-Encoding", "gzip")
        try {
            val codigo = con.responseCode
            val crudo = if (codigo in 200..299) con.inputStream else con.errorStream
            val flujo = if (con.contentEncoding?.contains("gzip", true) == true) {
                GZIPInputStream(crudo)
            } else crudo
            // Fase 114: tope de lectura. Una fuente lenta o
            // gigante ya no llena la memoria ni cierra la app.
            val texto = BufferedReader(InputStreamReader(flujo, Charsets.UTF_8)).use { lector ->
                val sb = StringBuilder()
                val bufer = CharArray(8192)
                while (sb.length < 2_000_000) {
                    val leidos = lector.read(bufer)
                    if (leidos < 0) break
                    sb.append(bufer, 0, leidos)
                }
                sb.toString()
            }
            if (codigo !in 200..299) throw IllegalStateException("HTTP $codigo")
            return texto to (System.currentTimeMillis() - inicio)
        } finally {
            con.disconnect()
        }
    }

    /** Yahoo: query1 y, si falla (429 visto en vivo), query2. */
    internal fun getYahoo(ruta: String): Pair<String, Long> {
        return try {
            get("https://query1.finance.yahoo.com$ruta")
        } catch (e: Exception) {
            get("https://query2.finance.yahoo.com$ruta")
        }
    }

    private data class Feed(
        val nombre: String, val url: String, val idioma: String,
        val categoria: String, val primaria: Boolean = false,
        // Fase 96: publicacion oficial de la propia empresa:
        // empresa, pais y tipo de sala de prensa. Sin lista
        // fija cerrada: cada empresa de Mercados con fuente
        // oficial verificada entra aqui; la que no la tenga
        // se declara sin fuente oficial, no se inventa.
        val empresa: String = "", val pais: String = "",
        val tipo96: String = "RSS", val ruta96: String = ""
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
        Feed("Ars Technica", "https://feeds.arstechnica.com/arstechnica/index", "EN", "Tecnología"),
        // Fase 96: publicaciones oficiales de las propias
        // empresas (sala de prensa / sitio oficial), todas
        // primarias: suben por impacto propio aunque el
        // precio aun no se haya movido; el precio confirma.
        // IA: Anthropic no tiene RSS oficial, se lee su
        // pagina oficial de noticias; OpenAI si publica RSS.
        Feed("Anthropic oficial", "https://www.anthropic.com/news",
            "EN", "Oficial empresas", primaria = true,
            empresa = "Anthropic", pais = "Estados Unidos",
            tipo96 = "HTML", ruta96 = "/news/"),
        Feed("OpenAI oficial", "https://openai.com/news/rss.xml",
            "EN", "Oficial empresas", primaria = true,
            empresa = "OpenAI", pais = "Estados Unidos"),
        Feed("Google oficial", "https://blog.google/rss/",
            "EN", "Oficial empresas", primaria = true,
            empresa = "Google (Alphabet)",
            pais = "Estados Unidos"),
        Feed("Microsoft oficial",
            "https://blogs.microsoft.com/feed/",
            "EN", "Oficial empresas", primaria = true,
            empresa = "Microsoft", pais = "Estados Unidos"),
        Feed("Apple oficial",
            "https://www.apple.com/newsroom/rss-feed.rss",
            "EN", "Oficial empresas", primaria = true,
            empresa = "Apple", pais = "Estados Unidos"),
        Feed("NVIDIA oficial", "https://blogs.nvidia.com/feed/",
            "EN", "Oficial empresas", primaria = true,
            empresa = "NVIDIA", pais = "Estados Unidos"),
        Feed("Netflix oficial",
            "https://about.netflix.com/api/data/articles",
            "EN", "Oficial empresas", primaria = true,
            empresa = "Netflix", pais = "Estados Unidos",
            tipo96 = "NETFLIX"),
        Feed("JPMorganChase oficial",
            "https://www.jpmorganchase.com/ir/news",
            "EN", "Oficial empresas", primaria = true,
            empresa = "JPMorganChase", pais = "Estados Unidos",
            tipo96 = "HTML", ruta96 = "/ir/news/")
    )

    private val paresKraken = mapOf(
        "btc" to "XBTUSD", "eth" to "ETHUSD", "xrp" to "XRPUSD",
        "xlm" to "XLMUSD", "hbar" to "HBARUSD", "sol" to "SOLUSD",
        "zec" to "ZECUSD"
    )

    private suspend fun krakenQuotes(
        ahora: Long,
        alRecibir: ((List<Quote>, ProviderStatus) -> Unit)? = null
    ): Pair<List<Quote>, ProviderStatus> =
        coroutineScope {
            try {
                val (json, ms) = get(
                    "https://api.kraken.com/0/public/Ticker?pair=" + paresKraken.values.joinToString(",")
                )
                val base = parseKrakenTicker(json, ahora)
                // 0.4.2: pintar precios YA con el ticker; las velas OHLC
                // llegan después y enriquecen sin bloquear la pantalla.
                alRecibir?.invoke(
                    base,
                    ProviderStatus(
                        "Kraken", true, ms, "Precios de 6 criptomonedas",
                        ahora, "${base.size}/6 activos"
                    )
                )
                val conSerie = base.map { q ->
                    async {
                        val par = paresKraken[q.assetId] ?: return@async q
                        try {
                            val (ohlc, _) = withTimeoutOrNull(8000) {
                                get("https://api.kraken.com/0/public/OHLC?pair=$par&interval=60")
                            } ?: return@async q
                            val serie = parseKrakenOhlc(ohlc)
                            // Fase 96: variacion 24 h REAL
                            // contra el cierre de hace 24 h de
                            // la serie horaria, no contra la
                            // apertura del dia UTC: ZEC subio
                            // de tarde y al cambiar el dia UTC
                            // su variacion se veia chica y la
                            // Senal Destacada no lo detectaba.
                            val cierre24h = serie.cierres
                                .getOrNull(serie.cierres.size - 25)
                            val variacionReal96 =
                                if (cierre24h != null && cierre24h > 0)
                                    (q.precio - cierre24h) /
                                        cierre24h * 100.0
                                else q.variacion24h
                            val enriquecida = q.copy(
                                variacion24h = variacionReal96,
                                serie = serie.cierres, variacion1h = serie.variacion1h,
                                volumenRatio = serie.volumenRatio,
                                velas = parseKrakenVelas(ohlc).takeLast(120) // Fase 99: 24 dejaba ADX/Ichimoku/ATR/Aroon sin velas
                            )
                            alRecibir?.invoke(
                                listOf(enriquecida),
                                ProviderStatus(
                                    "Kraken", true, ms,
                                    "Precios y velas de 6 criptomonedas",
                                    ahora, "${base.size}/6 activos"
                                )
                            )
                            enriquecida
                        } catch (_: Exception) { q }
                    }
                }.awaitAll()
                conSerie to ProviderStatus(
                    "Kraken", true, ms, "Precios y serie horaria de 6 criptomonedas",
                    ahora, "${conSerie.size}/6 activos"
                )
            } catch (e: Exception) {
                emptyList<Quote>() to ProviderStatus(
                    "Kraken", false, 0, "Error: ${e.message}", ahora, "0/6 activos"
                )
            }
        }

    private suspend fun yahooQuotes(
        ahora: Long,
        alRecibir: ((List<Quote>, ProviderStatus) -> Unit)? = null
    ): Pair<List<Quote>, ProviderStatus> =
        coroutineScope {
            val defs = ACTIVOS.filter { it.fuente == "Yahoo Finance" }
            val resultados = defs.map { def ->
                async {
                    try {
                        val simbolo = URLEncoder.encode(def.claveFuente, "UTF-8")
                        val (json, ms) = getYahoo(
                            "/v8/finance/chart/$simbolo?range=1mo&interval=60m"
                        )
                        val quote = parseYahooChart(json, def, ahora)
                        // 0.4.2: cada activo pinta en cuanto responde,
                        // sin esperar a los otros seis.
                        alRecibir?.invoke(
                            listOf(quote),
                            ProviderStatus(
                                "Yahoo Finance", true, ms,
                                "Metales, petróleo, índices y divisas (futuros e índices)",
                                ahora, "1/${defs.size} activos"
                            )
                        )
                        quote to ms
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
    /** Miedo y codicia de alternative.me (verificado en vivo 2026-12-17). */
    suspend fun miedoCodicia(): Pair<MiedoCodicia?, ProviderStatus> =
        withContext(Dispatchers.IO) {
            val ahora = System.currentTimeMillis()
            try {
                val (json, ms) = get("https://api.alternative.me/fng/?limit=2")
                val indice = parseMiedoCodicia(json, ahora)
                indice to ProviderStatus(
                    "alternative.me", true, ms,
                    "Índice de miedo y codicia cripto, actualización diaria",
                    ahora, "${indice.valor}/100"
                )
            } catch (e: Exception) {
                null to ProviderStatus(
                    "alternative.me", false, 0,
                    "Error: ${e.message}", ahora, "sin dato"
                )
            }
        }

    suspend fun actualizar(
        incluirNoticias: Boolean = true,
        seguidos: List<AssetDef> = emptyList(),
        alRecibirPrecios: ((List<Quote>, ProviderStatus) -> Unit)? = null,
        alRecibirNoticias: ((List<NewsItem>, ProviderStatus) -> Unit)? = null,
        alRecibirMiedoCodicia: ((MiedoCodicia?, ProviderStatus) -> Unit)? = null
    ): ResultadoRed = withContext(Dispatchers.IO) {
        val ahora = System.currentTimeMillis()
        coroutineScope {
            // 0.4.2: precios y miedo/codicia primero; los 17 RSS ya no
            // compiten por la red ni retrasan Inicio/Mercados.
            val kraken = async { krakenQuotes(ahora, alRecibirPrecios) }
            val yahoo = async { yahooQuotes(ahora, alRecibirPrecios) }
            val miedo = async {
                miedoCodicia().also {
                    alRecibirMiedoCodicia?.invoke(it.first, it.second)
                }
            }
            val seguidosAsync = async {
                quotesSeguidos(seguidos, ahora, alRecibirPrecios)
            }
            val (qKraken, eKraken) = kraken.await()
            val (qYahoo, eYahoo) = yahoo.await()
            val (indice, eMiedo) = miedo.await()
            val (qSeguidos, eSeguidos) = seguidosAsync.await()
            val semaforo = Semaphore(8)
            val rss = (if (incluirNoticias) feeds else emptyList()).map { feed ->
                async {
                    semaforo.withPermit {
                        val resultado = try {
                            // Fase 123: una fuente que falla
                            // una vez (429/timeout transitorio,
                            // verificado CoinDesk 429) se
                            // reintenta una vez antes de
                            // declararla sin respuesta; si
                            // sigue fallando se declara cual
                            // y por que, sin inventar.
                            val (xml, ms) = try { get(feed.url) }
                            catch (e1: Exception) {
                                Thread.sleep(1500)
                                get(feed.url) }
                            val items = when (feed.tipo96) {
                                "HTML" -> parseOficialHtml96(xml,
                                    feed.url.substringBefore("/", "https://") +
                                        "//" + feed.url.removePrefix("https://")
                                            .substringBefore("/"),
                                    feed.ruta96, feed.nombre,
                                    feed.empresa, feed.pais,
                                    feed.categoria)
                                "NETFLIX" -> parseNetflixOficial96(xml)
                                else -> parseRss(
                                    xml, feed.nombre, feed.idioma,
                                    feed.categoria, feed.primaria,
                                    feed.empresa, feed.pais)
                            }.take(20)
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
            val rssResultados = rss.awaitAll()
            ResultadoRed(
                qKraken + qYahoo + qSeguidos,
                deduplicar(
                    rssResultados.flatMap { it.first }
                        .sortedByDescending { it.publicadoEn }
                ).take(300),
                listOf(eKraken, eYahoo, eMiedo) + eSeguidos +
                    rssResultados.map { it.second },
                miedoCodicia = indice
            )
        }
    }

    /** Precio rápido de un solo activo para el detalle abierto
     *  (sondeo), fase 92 con fuentes de respaldo en orden. */
    suspend fun precioRapido(def: AssetDef): Quote? =
        withContext(Dispatchers.IO) {
            cotizacionConRespaldo92(def, System.currentTimeMillis())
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
                if (def.fuente == "CoinGecko") {
                    val dias = when (rango) {
                        "1H", "24H" -> 1; "7D" -> 7; "30D" -> 30
                        "6M" -> 180; else -> 365
                    }
                    val (json, _) = get(
                        "https://api.coingecko.com/api/v3/coins/${def.claveFuente}" +
                            "/market_chart?vs_currency=usd&days=$dias"
                    )
                    parseCoinGeckoChart(json)
                } else if (def.fuente == "Kraken") {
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
                    val (json, _) = getYahoo(
                        "/v8/finance/chart/$simbolo?range=$r&interval=$i"
                    )
                    parseYahooPuntos(json)
                }
            } catch (_: Exception) { emptyList() }
            val desde = System.currentTimeMillis() - ventanaMs
            reducirPuntos(puntos.filter { it.tiempoEn >= desde })
        }


    /** Velas OHLC reales del detalle por rango (0.4.2). */
    suspend fun velasDetalle(def: AssetDef, rango: String): List<Vela> =
        withContext(Dispatchers.IO) {
            val ventanaMs = when (rango) {
                "1H" -> 3_600_000L
                "24H" -> 86_400_000L
                "7D" -> 7 * 86_400_000L
                "30D" -> 30 * 86_400_000L
                "6M" -> 182 * 86_400_000L
                else -> 365 * 86_400_000L
            }
            val velas = try {
                if (def.fuente == "CoinGecko") {
                    val dias = when (rango) {
                        "1H", "24H" -> 1; "7D" -> 7; "30D" -> 30
                        "6M" -> 180; else -> 365
                    }
                    val (json, _) = get(
                        "https://api.coingecko.com/api/v3/coins/${def.claveFuente}" +
                            "/market_chart?vs_currency=usd&days=$dias"
                    )
                    velasDesdePrecios(parseCoinGeckoChart(json), 110)
                } else if (def.fuente == "Kraken") {
                    val par = paresKraken[def.id] ?: return@withContext emptyList()
                    val intervalo = when (rango) {
                        "1H" -> 1; "24H" -> 15; "7D" -> 60
                        "30D" -> 240; else -> 1440
                    }
                    val (json, _) = get(
                        "https://api.kraken.com/0/public/OHLC?pair=$par&interval=$intervalo"
                    )
                    parseKrakenVelas(json)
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
                    val (json, _) = getYahoo(
                        "/v8/finance/chart/$simbolo?range=$r&interval=$i"
                    )
                    parseYahooVelas(json)
                }
            } catch (_: Exception) { emptyList() }
            val desde = System.currentTimeMillis() - ventanaMs
            agregarVelas(velas.filter { it.tiempoEn >= desde }, 110)
        }

    /**
     * Fase 77: OHLC real de la temporalidad elegida. Kraken OHLC
     * por intervalo exacto (15S/30S desde operaciones reales),
     * Yahoo chart rango/intervalo, CoinGecko puntos reales.
     * Sin resolucion en la fuente devuelve vacio, nunca inventa.
     */
    suspend fun velasTemporalidad(def: AssetDef, tiempo: String,
        limite: Int = 240): List<Vela> =
        withContext(Dispatchers.IO) {
            // Fase 119: grafica del detalle para todos los
            // activos (ETH, XRP, CSCO...): cadena de fuentes
            // reales en orden y la primera que trae velas
            // manda; si una falla se prueba la siguiente en
            // vez de dejar la grafica vacia. Sin inventar.
            suspend fun deKraken(par: String): List<Vela> {
                val intervalo =
                    TemporalidadVelasCore.intervaloKraken77(tiempo)
                return if (intervalo == null) {
                    val (json, _) = get(
                        "https://api.kraken.com/0/public/Trades?pair=$par")
                    TemporalidadVelasCore
                        .velasDesdeOperacionesKraken(json, tiempo)
                } else {
                    val (json, _) = get(
                        "https://api.kraken.com/0/public/OHLC?pair=$par&interval=$intervalo")
                    TemporalidadVelasCore.ajustarResolucion77(
                        parseKrakenVelas(json), tiempo)
                }
            }
            suspend fun deYahoo(simboloY: String): List<Vela> {
                val ri = TemporalidadVelasCore.yahoo77(tiempo)
                    ?: return emptyList()
                val simbolo = URLEncoder.encode(simboloY, "UTF-8")
                val (json, _) = getYahoo(
                    "/v8/finance/chart/$simbolo?range=${ri.first}&interval=${ri.second}")
                return TemporalidadVelasCore.ajustarResolucion77(
                    parseYahooVelas(json), tiempo)
            }
            suspend fun deCoinGecko(): List<Vela> {
                val dias =
                    TemporalidadVelasCore.diasCoinGecko77(tiempo)
                val (json, _) = get(
                    "https://api.coingecko.com/api/v3/coins/${def.claveFuente}" +
                        "/market_chart?vs_currency=usd&days=$dias")
                return GraficosVelas.velasDesdePuntos(
                    parseCoinGeckoChart(json), tiempo)
            }
            val intentos = mutableListOf<suspend () -> List<Vela>>()
            val par = paresKraken[def.id]
                ?: TemporalidadVelasCore.parKraken119(def.simbolo)
            if (def.fuente == "Kraken" && par != null)
                intentos += { deKraken(par) }
            if (def.fuente == "CoinGecko")
                intentos += { deCoinGecko() }
            for (simboloY in TemporalidadVelasCore
                .simbolosYahoo119(def.simbolo, def.claveFuente))
                intentos += { deYahoo(simboloY) }
            if (def.fuente != "Kraken" && par != null)
                intentos += { deKraken(par) }
            if (def.fuente != "CoinGecko" && par != null)
                intentos += { deCoinGecko() }
            for (intento in intentos) {
                val velas = runCatching { intento() }
                    .getOrDefault(emptyList())
                if (velas.size >= 2)
                    return@withContext velas
                        .sortedBy { it.tiempoEn }
                        .takeLast(limite)
            }
            emptyList()
        }

    /**
     * Fase 149: historico real largo de la temporalidad
     * elegida para la maquina del tiempo. La grafica se
     * queda con 240 velas; aqui hacen falta sesiones
     * anteriores completas a la misma hora, asi que se
     * pide el rango largo real de Yahoo (15M un mes, 1H
     * tres meses y asi, el mismo rango ya probado de la
     * fase 77) sin truncar a 240, y si Yahoo no trae
     * suficiente se usa la cadena normal de fuentes con
     * limite amplio. Sin historico real devuelve lo que
     * haya o vacio; nunca se inventan velas.
     */
    suspend fun velasMaquina149(def: AssetDef,
        tiempo: String): List<Vela> =
        withContext(Dispatchers.IO) {
            val ri = TemporalidadVelasCore.yahoo77(tiempo)
            if (ri != null) {
                for (simboloY in TemporalidadVelasCore
                    .simbolosYahoo119(def.simbolo,
                        def.claveFuente)) {
                    val velas = runCatching {
                        val simbolo = URLEncoder.encode(
                            simboloY, "UTF-8")
                        val (json, _) = getYahoo(
                            "/v8/finance/chart/$simbolo" +
                                "?range=${ri.first}" +
                                "&interval=${ri.second}")
                        TemporalidadVelasCore
                            .ajustarResolucion77(
                                parseYahooVelas(json), tiempo)
                    }.getOrDefault(emptyList())
                    if (velas.size >= 100)
                        return@withContext velas
                            .sortedBy { it.tiempoEn }
                            .takeLast(4000)
                }
            }
            velasTemporalidad(def, tiempo, 4000)
        }

    /** Fase 121: mapa de calor con el libro de ordenes real
     *  (Kraken Depth publico sin clave) donde el activo tiene
     *  par en Kraken. Sin libro en la fuente devuelve vacio y
     *  el grafico declara SIN DATO, nunca calor inventado. */
    suspend fun mapaCalor121(def: AssetDef):
            List<Indicadores121.NivelLibro> =
        withContext(Dispatchers.IO) {
            val par = paresKraken[def.id]
                ?: TemporalidadVelasCore.parKraken119(def.simbolo)
                ?: return@withContext emptyList()
            runCatching {
                val (json, _) = get(
                    "https://api.kraken.com/0/public/Depth" +
                        "?pair=$par&count=100")
                Indicadores121.parseLibroKraken(json)
            }.getOrDefault(emptyList())
        }

    /** Fase 83: VWAP automatico para cualquier mercado: se
     *  prueban en orden las fuentes equivalentes con volumen
     *  real (propio simbolo negociable, futuro ICE DX=F y
     *  ETF UUP para DXY, etc.) y se devuelve el VWAP con la
     *  fuente que respondio, para declararla en pantalla.
     *  Null honesto si ninguna trae volumen. */
    suspend fun vwapAutomatico83(
        def: AssetDef): Pair<Double, FuenteVwap83>? =
        withContext(Dispatchers.IO) {
            for (fuente in fuentesVwap83(def)) {
                val vwap = try {
                    val cod = URLEncoder.encode(fuente.simbolo, "UTF-8")
                    val (json, _) = getYahoo(
                        "/v8/finance/chart/$cod?range=5d&interval=15m")
                    vwap82(parseYahooVelas(json))
                } catch (_: Exception) { null }
                if (vwap != null) return@withContext vwap to fuente
            }
            null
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
                            val (json, _) = getYahoo(
                                "/v8/finance/chart/$simbolo?range=6mo&interval=1d"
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
                            "Serie diaria de 6 criptomonedas"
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


    private fun getCabecera92(url: String, cabecera: String,
                              valor: String): String {
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 6000; con.readTimeout = 8000
        con.setRequestProperty("User-Agent",
            "FENXI/0.4 (Android; github.com/Dujani/FENXI)")
        con.setRequestProperty(cabecera, valor)
        con.setRequestProperty("Accept", "application/json")
        try {
            val codigo = con.responseCode
            val flujo = if (codigo in 200..299) con.inputStream
                else con.errorStream
            val texto = BufferedReader(InputStreamReader(
                flujo, Charsets.UTF_8)).use { it.readText() }
            if (codigo !in 200..299)
                throw IllegalStateException("HTTP $codigo")
            return texto
        } finally { con.disconnect() }
    }

    /**
     * Fase 92: precio y variacion reales con fuentes de
     * respaldo en orden, declarando la fuente que respondio.
     * Cripto: CoinGecko principal, CoinMarketCap complemento,
     * Binance y Kraken pares reales, Yahoo al final.
     * Tradicional: Yahoo, Twelve Data y Alpha Vantage
     * complemento. Si ninguna responde, null y SIN DATO
     * honesto, sin inventar.
     */
    /**
     * Fase 93: si la fuente que dio el precio no trae serie
     * (CoinMarketCap, Binance ticker, Kraken ticker, Twelve,
     * Alpha), se pide la serie real de cierres a Binance
     * klines, Kraken OHLC o Yahoo chart, en ese orden, para
     * que el boton muestre su mini grafica sin inventarla.
     * La fuente del precio se conserva declarada tal cual.
     */
    private fun conSerieReal93(def: AssetDef, q: Quote?): Quote? {
        // Fase 99: tambien velas OHLC reales (120) para que
        // ADX, Ichimoku, ATR y Aroon no queden en rojo por
        // falta de velas cuando Binance, Kraken, CoinGecko o
        // Yahoo si las dan. Sin velas en ninguna fuente se
        // declara, sin inventar.
        if (q == null) return q
        if (q.serie.size >= 2 && q.velas.size >= 52) return q
        val simbolo = def.simbolo.uppercase()
            .substringBefore("/").substringBefore(" ")
        fun intento(bloque: () -> List<Double>): List<Double> =
            try { bloque() } catch (_: Exception) { emptyList() }
        var serie = emptyList<Double>()
        if (def.categoria == Categoria.CRIPTO) {
            serie = intento {
                parseBinanceKlines93(get(
                    "https://api.binance.com/api/v3/klines" +
                        "?symbol=${simbolo}USDT&interval=1h&limit=48").first)
            }
            if (serie.size < 2) serie = intento {
                val par = if (simbolo == "BTC") "XBTUSD"
                    else simbolo + "USD"
                parseKrakenOhlcSerie93(get(
                    "https://api.kraken.com/0/public/OHLC" +
                        "?pair=$par&interval=60").first)
            }
        }
        if (serie.size < 2) serie = intento {
            val sim = URLEncoder.encode(
                if (def.categoria == Categoria.CRIPTO)
                    "$simbolo-USD" else def.claveFuente, "UTF-8")
            parseYahooChart(getYahoo(
                "/v8/finance/chart/$sim?range=1mo&interval=60m").first,
                def, q.actualizadoEn).serie
        }
        var velas99 = q.velas
        fun intentoVelas(bloque: () -> List<Vela>): List<Vela> =
            try { bloque() } catch (_: Exception) { emptyList() }
        if (velas99.size < 52) {
            if (def.categoria == Categoria.CRIPTO) {
                velas99 = intentoVelas {
                    parseBinanceVelas99(get(
                        "https://api.binance.com/api/v3/klines" +
                            "?symbol=${simbolo}USDT&interval=1h&limit=120").first)
                }
                if (velas99.size < 52) velas99 = intentoVelas {
                    val par = if (simbolo == "BTC") "XBTUSD"
                        else simbolo + "USD"
                    parseKrakenVelas(get(
                        "https://api.kraken.com/0/public/OHLC" +
                            "?pair=$par&interval=60").first).takeLast(120)
                }
                if (velas99.size < 52 && def.fuente == "CoinGecko")
                    velas99 = intentoVelas {
                        parseCoinGeckoVelas99(get(
                            "https://api.coingecko.com/api/v3/coins/" +
                                def.claveFuente +
                                "/ohlc?vs_currency=usd&days=30").first)
                    }
            }
            if (velas99.size < 52) velas99 = intentoVelas {
                val sim = URLEncoder.encode(
                    if (def.categoria == Categoria.CRIPTO)
                        "$simbolo-USD" else def.claveFuente, "UTF-8")
                parseYahooVelas(getYahoo(
                    "/v8/finance/chart/$sim?range=1mo&interval=60m").first)
                    .takeLast(120)
            }
            if (velas99.size < q.velas.size) velas99 = q.velas
        }
        val serieFinal = if (serie.size >= 2) serie
            else if (q.serie.size >= 2) q.serie
            else velas99.map { it.cierre }.takeLast(48)
        return q.copy(serie = serieFinal, velas = velas99)
    }

    fun cotizacionConRespaldo92(def: AssetDef, ahora: Long): Quote? {
        val simbolo = def.simbolo.uppercase()
            .substringBefore("/").substringBefore(" ")
        fun intento(bloque: () -> Quote?): Quote? =
            try { bloque() } catch (_: Exception) { null }
        if (def.categoria == Categoria.CRIPTO) {
            // 1. CoinGecko principal (id conocido o buscado).
            intento {
                val idCg = if (def.fuente == "CoinGecko")
                    def.claveFuente else null
                val id = idCg ?: run {
                    val q = URLEncoder.encode(simbolo, "UTF-8")
                    val (json, _) = get(
                        "https://api.coingecko.com/api/v3/search?query=$q")
                    parseCoinGeckoSearch(json).firstOrNull {
                        it.simbolo.equals(simbolo, true) }?.claveFuente
                } ?: return@intento null
                // Fase 93: coins/markets con sparkline real
                // para la mini grafica de todos los botones.
                val defCg = def.copy(claveFuente = id)
                val (json, _) = get(
                    "https://api.coingecko.com/api/v3/coins/markets" +
                        "?vs_currency=usd&ids=$id&sparkline=true" +
                        "&price_change_percentage=24h")
                parseCoinGeckoMarketsQuotes(json, listOf(defCg), ahora)
                    .firstOrNull() ?: run {
                        val (json2, _) = get(
                            "https://api.coingecko.com/api/v3/simple/price" +
                                "?ids=$id&vs_currencies=usd" +
                                "&include_24hr_change=true" +
                                "&include_last_updated_at=true")
                        parseCoinGeckoPrecios(json2, listOf(defCg), ahora)
                            .firstOrNull()
                    }
            }?.let { return conSerieReal93(def, it) }
            // 2. CoinMarketCap complemento con clave de Dujani.
            clavesPrecio92["coinmarketcap"]?.let { clave ->
                intento {
                    parseCoinMarketCap92(getCabecera92(
                        "https://pro-api.coinmarketcap.com/v1/" +
                            "cryptocurrency/quotes/latest?symbol=" +
                            URLEncoder.encode(simbolo, "UTF-8"),
                        "X-CMC_PRO_API_KEY", clave), def, ahora)
                }?.let { return conSerieReal93(def, it) }
            }
            // 3. Binance par real publico.
            intento {
                val (json, _) = get(
                    "https://api.binance.com/api/v3/ticker/24hr" +
                        "?symbol=${simbolo}USDT")
                parseBinance24h(json, def, ahora)
            }?.let { return conSerieReal93(def, it) }
            // 4. Kraken par real publico.
            intento {
                val par = if (simbolo == "BTC") "XBTUSD"
                    else simbolo + "USD"
                val (json, _) = get(
                    "https://api.kraken.com/0/public/Ticker?pair=$par")
                parseKrakenTickerDef(json, def, ahora)
            }?.let { return conSerieReal93(def, it) }
            // 5. Yahoo cripto.
            return conSerieReal93(def, intento {
                val sim = URLEncoder.encode("$simbolo-USD", "UTF-8")
                val (json, _) = getYahoo(
                    "/v8/finance/chart/$sim?range=1mo&interval=60m")
                parseYahooChart(json, def, ahora)
                    .copy(fuente = "Yahoo Finance")
            })
        }
        // Tradicional: Yahoo principal (futuros ZC=F incluidos).
        intento {
            val sim = URLEncoder.encode(def.claveFuente, "UTF-8")
            val (json, _) = getYahoo(
                "/v8/finance/chart/$sim?range=1mo&interval=60m")
            parseYahooChart(json, def, ahora)
        }?.let { return conSerieReal93(def, it) }
        // Twelve Data complemento con clave de Dujani.
        clavesPrecio92["twelvedata"]?.let { clave ->
            intento {
                val sim = URLEncoder.encode(def.claveFuente, "UTF-8")
                val (json, _) = get(
                    "https://api.twelvedata.com/quote?symbol=$sim" +
                        "&apikey=$clave")
                parseTwelveData92(json, def, ahora)
            }?.let { return conSerieReal93(def, it) }
        }
        // Alpha Vantage complemento con clave de Dujani.
        clavesPrecio92["alphavantage"]?.let { clave ->
            intento {
                val sim = URLEncoder.encode(def.claveFuente, "UTF-8")
                val (json, _) = get(
                    "https://www.alphavantage.co/query" +
                        "?function=GLOBAL_QUOTE&symbol=$sim" +
                        "&apikey=$clave")
                parseAlphaVantage92(json, def, ahora)
            }?.let { return conSerieReal93(def, it) }
        }
        return null
    }

    /** Cotizaciones de activos seguidos del mercado completo, por lotes. */
    suspend fun quotesSeguidos(
        seguidos: List<AssetDef>, ahora: Long,
        alRecibir: ((List<Quote>, ProviderStatus) -> Unit)? = null
    ): Pair<List<Quote>, List<ProviderStatus>> = withContext(Dispatchers.IO) {
        if (seguidos.isEmpty()) return@withContext emptyList<Quote>() to emptyList()
        coroutineScope {
            val cripto = seguidos.filter { it.fuente == "CoinGecko" }
            val tradicional = seguidos.filter { it.fuente == "Yahoo Finance" }
            val estados = ArrayList<ProviderStatus>()
            val quotes = ArrayList<Quote>()
            val loteCripto = async {
                if (cripto.isEmpty()) return@async emptyList<Quote>()
                try {
                    // CoinGecko admite muchos ids por petición: un lote.
                    val ids = cripto.joinToString(",") { it.claveFuente }
                    // Fase 93: markets con sparkline para que
                    // todos los botones tengan mini grafica.
                    val (json, ms) = get(
                        "https://api.coingecko.com/api/v3/coins/markets" +
                            "?vs_currency=usd&ids=$ids&sparkline=true" +
                            "&price_change_percentage=24h&per_page=250"
                    )
                    var qs = parseCoinGeckoMarketsQuotes(
                        json, cripto, ahora)
                    if (qs.isEmpty()) {
                        val (json2, _) = get(
                            "https://api.coingecko.com/api/v3/simple/price?ids=$ids" +
                                "&vs_currencies=usd&include_24hr_change=true" +
                                "&include_last_updated_at=true")
                        qs = parseCoinGeckoPrecios(json2, cripto, ahora)
                    }
                    val estado = ProviderStatus(
                        "CoinGecko", qs.isNotEmpty(), ms,
                        "Criptomonedas seguidas del mercado completo",
                        ahora, "${qs.size}/${cripto.size} activos"
                    )
                    alRecibir?.invoke(qs, estado)
                    synchronized(estados) { estados += estado }
                    qs
                } catch (e: Exception) {
                    synchronized(estados) {
                        estados += ProviderStatus(
                            "CoinGecko", false, 0, "Error: ${e.message}",
                            ahora, "0/${cripto.size} activos"
                        )
                    }
                    emptyList()
                }
            }
            // Fase 73: maximo 16 peticiones Yahoo a la vez; los
            // diez mercados son 82 simbolos y lanzarlos todos a
            // la vez dejaba cotizaciones sin cargar.
            val semaforoYahoo73 = Semaphore(16)
            val loteTradicional = tradicional.map { def ->
                async {
                  semaforoYahoo73.withPermit {
                    try {
                        val simbolo = URLEncoder.encode(def.claveFuente, "UTF-8")
                        val (json, ms) = getYahoo(
                            "/v8/finance/chart/$simbolo?range=1mo&interval=60m"
                        )
                        val q = parseYahooChart(json, def, ahora)
                        alRecibir?.invoke(
                            listOf(q),
                            ProviderStatus(
                                "Yahoo Finance", true, ms,
                                "Activos tradicionales seguidos", ahora,
                                "1/${tradicional.size} activos"
                            )
                        )
                        q
                    } catch (_: Exception) { null }
                  }
                }
            }
            quotes += loteCripto.await()
            quotes += loteTradicional.awaitAll().filterNotNull()
            // Fase 92: todo activo sin cotizacion (Kraken del
            // catalogo, buscador universal, fuente que fallo)
            // intenta la siguiente fuente antes de SIN DATO.
            val conDato92 = quotes.map { it.assetId }.toSet()
            val faltantes92 = seguidos.filter {
                it.id !in conDato92 }.distinctBy { it.id }
            if (faltantes92.isNotEmpty()) {
                val semaforo92 = Semaphore(8)
                val respaldo92 = faltantes92.map { def ->
                    async {
                        semaforo92.withPermit {
                            val q = cotizacionConRespaldo92(def, ahora)
                            if (q != null) alRecibir?.invoke(
                                listOf(q), ProviderStatus(
                                    q.fuente, true, 0,
                                    "Respaldo fase 92: " + def.simbolo,
                                    ahora, "1 activo"))
                            q
                        }
                    }
                }.awaitAll().filterNotNull()
                quotes += respaldo92
                synchronized(estados) {
                    estados += ProviderStatus(
                        "Respaldo CoinGecko/Yahoo/Binance/Kraken",
                        respaldo92.isNotEmpty(), 0,
                        "Siguiente fuente si la primera no responde",
                        ahora,
                        "${respaldo92.size}/${faltantes92.size} activos")
                }
            }
            quotes.toList() to estados.toList()
        }
    }

    // ---------- Mercado completo (bajo demanda, por lotes) ----------

    suspend fun mercadoCripto(pagina: Int): Pair<List<ItemCatalogo>, ProviderStatus> =
        withContext(Dispatchers.IO) {
            val ahora = System.currentTimeMillis()
            try {
                val (json, ms) = get(
                    "https://api.coingecko.com/api/v3/coins/markets" +
                        "?vs_currency=usd&order=market_cap_desc&per_page=100" +
                        "&page=$pagina&sparkline=true&price_change_percentage=24h"
                )
                val items = parseCoinGeckoMarkets(json)
                items to ProviderStatus(
                    "CoinGecko", items.isNotEmpty(), ms,
                    "Mercado cripto completo por capitalización, página $pagina",
                    ahora, "${items.size} criptomonedas"
                )
            } catch (e: Exception) {
                emptyList<ItemCatalogo>() to ProviderStatus(
                    "CoinGecko", false, 0, "Error: ${e.message}", ahora, "sin datos"
                )
            }
        }

    suspend fun buscarCripto(texto: String): List<ItemCatalogo> =
        withContext(Dispatchers.IO) {
            try {
                val q = URLEncoder.encode(texto, "UTF-8")
                val (json, _) = get(
                    "https://api.coingecko.com/api/v3/search?query=$q"
                )
                parseCoinGeckoSearch(json)
            } catch (_: Exception) { emptyList() }
        }

    suspend fun mercadoTradicional(
        lista: String
    ): Pair<List<ItemCatalogo>, ProviderStatus> = withContext(Dispatchers.IO) {
        val ahora = System.currentTimeMillis()
        try {
            val (json, ms) = getYahoo(
                "/v1/finance/screener/predefined/saved?scrIds=$lista&count=100"
            )
            val items = parseYahooScreener(json)
            items to ProviderStatus(
                "Yahoo Finance", items.isNotEmpty(), ms,
                "Mercado tradicional: $lista", ahora, "${items.size} activos"
            )
        } catch (e: Exception) {
            emptyList<ItemCatalogo>() to ProviderStatus(
                "Yahoo Finance", false, 0, "Error: ${e.message}", ahora, "sin datos"
            )
        }
    }

    suspend fun buscarTradicional(texto: String): List<ItemCatalogo> =
        withContext(Dispatchers.IO) {
            try {
                val q = URLEncoder.encode(texto, "UTF-8")
                val (json, _) = getYahoo(
                    "/v1/finance/search?q=$q&quotesCount=50&newsCount=0"
                )
                parseYahooSearch(json)
            } catch (_: Exception) { emptyList() }
        }

    // ---------- Grandes movimientos / ballenas (bajo demanda) ----------

    data class ResultadoBallenas(
        val movimientos: List<MovimientoGrande>,
        val desequilibrios: Map<String, DesequilibrioLibro>,
        val filings: List<FilingInsider>,
        val estados: List<ProviderStatus>
    )

    /**
     * Fuentes públicas verificadas en vivo el 2026-12-17. Solo se llama
     * al abrir Ballenas: XRPL (~1 MB) y Blockscout no cargan al arranque.
     */
    suspend fun ballenas(
        precios: Map<String, Double>, umbralUsd: Double
    ): ResultadoBallenas = withContext(Dispatchers.IO) {
        val ahora = System.currentTimeMillis()
        coroutineScope {
            val estados = java.util.Collections.synchronizedList(
                ArrayList<ProviderStatus>()
            )
            suspend fun <T> fuente(
                nombre: String, cobertura: String, bloque: () -> T
            ): T? {
                val inicio = System.currentTimeMillis()
                return try {
                    val r = bloque()
                    estados += ProviderStatus(
                        nombre, true, System.currentTimeMillis() - inicio,
                        cobertura, ahora, "ok"
                    )
                    r
                } catch (e: Exception) {
                    estados += ProviderStatus(
                        nombre, false, 0, "Error: ${e.message}", ahora, "sin datos"
                    )
                    null
                }
            }
            val pares = mapOf(
                "btc" to ("BTC" to "XBTUSD"), "eth" to ("ETH" to "ETHUSD"),
                "xrp" to ("XRP" to "XRPUSD"), "xlm" to ("XLM" to "XLMUSD"),
                "hbar" to ("HBAR" to "HBARUSD")
            )
            val trades = pares.map { (id, par) ->
                async {
                    fuente("Kraken operaciones", "Compras/ventas grandes ${par.first}") {
                        val (json, _) = get(
                            "https://api.kraken.com/0/public/Trades?pair=${par.second}"
                        )
                        parseKrakenTrades(json, id, par.first, umbralUsd)
                    } ?: emptyList()
                }
            }
            val libros = pares.map { (id, par) ->
                async {
                    val d = fuente("Kraken libro", "Desequilibrio ${par.first}") {
                        val (json, _) = get(
                            "https://api.kraken.com/0/public/Depth?pair=${par.second}&count=100"
                        )
                        parseKrakenDepth(json)
                    }
                    if (d == null) null else id to d
                }
            }
            val btc = async {
                fuente("mempool.space", "Transferencias BTC grandes sin confirmar") {
                    val (json, _) = get("https://mempool.space/api/mempool/recent")
                    parseMempoolRecientes(json, precios["btc"], umbralUsd)
                } ?: emptyList()
            }
            // Fase 117: Blockchain.com y Blockstream publicos
            // sin clave alimentan de verdad Ultimos Movimientos
            // (verificado en vivo 2026-12-24, HTTP 200 sin clave).
            val blockstream = async {
                fuente("Blockstream", "Transferencias BTC grandes sin clave") {
                    val (json, _) = get(
                        "https://blockstream.info/api/mempool/recent"
                    )
                    parseBlockstreamRecientes117(
                        json, precios["btc"], umbralUsd, ahora)
                } ?: emptyList()
            }
            val blockchainCom = async {
                fuente("Blockchain.com", "BTC sin confirmar sin clave") {
                    val (json, _) = get(
                        "https://blockchain.info/" +
                            "unconfirmed-transactions?format=json"
                    )
                    parseBlockchainCom117(json, precios["btc"], umbralUsd)
                } ?: emptyList()
            }
            val eth = async {
                fuente("Blockscout", "Transferencias ETH grandes") {
                    val (json, _) = get(
                        "https://eth.blockscout.com/api/v2/transactions?filter=validated"
                    )
                    parseBlockscout(json, precios["eth"], umbralUsd)
                } ?: emptyList()
            }
            val xlm = async {
                fuente("Horizon", "Pagos XLM grandes") {
                    val (json, _) = get(
                        "https://horizon.stellar.org/payments?limit=200&order=desc"
                    )
                    parseHorizon(json, precios["xlm"], umbralUsd)
                } ?: emptyList()
            }
            val hbar = async {
                fuente("Hedera mirror", "Transferencias HBAR grandes") {
                    val (json, _) = get(
                        "https://mainnet-public.mirrornode.hedera.com" +
                            "/api/v1/transactions?limit=100&order=desc" +
                            "&transactiontype=CRYPTOTRANSFER"
                    )
                    parseHedera(json, precios["hbar"], umbralUsd)
                } ?: emptyList()
            }
            val xrp = async {
                fuente("XRPL", "Pagos XRP grandes del último ledger") {
                    val (json, _) = postPublico(
                        "https://xrplcluster.com",
                        """{"method":"ledger","params":[{"ledger_index":"validated","transactions":true,"expand":true}]}"""
                    )
                    parseXrplLedger(json, precios["xrp"], umbralUsd, ahora)
                } ?: emptyList()
            }
            val sec = async {
                fuente("SEC EDGAR", "Formularios 4 de insiders, con retraso") {
                    val (json, _) = get(
                        "https://www.sec.gov/cgi-bin/browse-edgar" +
                            "?action=getcurrent&type=4&output=atom"
                    )
                    parseSecForm4(json)
                } ?: emptyList()
            }
            val movimientos = (
                trades.awaitAll().flatten() + btc.await() +
                    blockstream.await() + blockchainCom.await() +
                    eth.await() +
                    xlm.await() + hbar.await() + xrp.await()
                ).distinctBy { it.id }
                .sortedByDescending { it.horaEn }
            ResultadoBallenas(
                movimientos = movimientos,
                desequilibrios = libros.awaitAll().filterNotNull().toMap(),
                filings = sec.await(),
                estados = estados.toList()
            )
        }
    }

    // ----- Fase 5: flujos/liquidez y calendario macro -----
    // Fuentes gratuitas verificadas en vivo el 2026-12-17: libro de
    // Kraken, stablecoins de DefiLlama, futuros de Kraken, calendarios
    // oficiales de la Fed, el BCE y la BEA. Banxico, BLS e INEGI no
    // ofrecen calendario legible por máquina (verificado: páginas con
    // JavaScript o 403); se declaran no disponibles, sin inventar fechas.

    data class ResultadoFlujos(
        val profundidad: ProfundidadLibro?,
        val stablecoins: Stablecoins?,
        val interesAbierto: List<InteresAbierto>,
        val estados: List<ProviderStatus>,
        val obtenidoEn: Long
    )

    suspend fun flujos(parKraken: String, etiquetaPar: String): ResultadoFlujos =
        withContext(Dispatchers.IO) {
            val ahora = System.currentTimeMillis()
            coroutineScope {
                val estados = java.util.Collections.synchronizedList(
                    ArrayList<ProviderStatus>()
                )
                suspend fun <T> fuente(
                    nombre: String, cobertura: String, bloque: () -> T
                ): T? {
                    val inicio = System.currentTimeMillis()
                    return try {
                        val r = bloque()
                        estados += ProviderStatus(
                            nombre, true, System.currentTimeMillis() - inicio,
                            cobertura, ahora, "ok"
                        )
                        r
                    } catch (e: Exception) {
                        estados += ProviderStatus(
                            nombre, false, 0, "Error: ${e.message}", ahora,
                            "sin datos"
                        )
                        null
                    }
                }
                val profundidad = async {
                    fuente("Kraken libro", "Profundidad y spread $etiquetaPar") {
                        val (json, _) = get(
                            "https://api.kraken.com/0/public/Depth" +
                                "?pair=$parKraken&count=500"
                        )
                        parseKrakenProfundidad(json, etiquetaPar)
                    }
                }
                val stable = async {
                    fuente("DefiLlama", "Stablecoins en circulación") {
                        val (json, _) = get(
                            "https://stablecoins.llama.fi/stablecoins" +
                                "?includePrices=false"
                        )
                        parseDefiLlamaStablecoins(json)
                    }
                }
                val oi = async {
                    fuente("Kraken futuros", "Interés abierto y funding") {
                        val (json, _) = get(
                            "https://futures.kraken.com/derivatives/api/v3/tickers"
                        )
                        parseKrakenFuturos(json)
                    }
                }
                ResultadoFlujos(
                    profundidad = profundidad.await(),
                    stablecoins = stable.await(),
                    interesAbierto = oi.await() ?: emptyList(),
                    estados = estados.toList(),
                    obtenidoEn = ahora
                )
            }
        }

    data class ResultadoCalendario(
        val eventos: List<EventoMacro>,
        val estados: List<ProviderStatus>
    )

    suspend fun calendarioMacro(): ResultadoCalendario =
        withContext(Dispatchers.IO) {
            val ahora = System.currentTimeMillis()
            coroutineScope {
                val estados = java.util.Collections.synchronizedList(
                    ArrayList<ProviderStatus>()
                )
                suspend fun fuente(
                    nombre: String, cobertura: String,
                    bloque: () -> List<EventoMacro>
                ): List<EventoMacro> {
                    val inicio = System.currentTimeMillis()
                    return try {
                        val r = bloque()
                        estados += ProviderStatus(
                            nombre, r.isNotEmpty(),
                            System.currentTimeMillis() - inicio,
                            if (r.isEmpty()) "Sin eventos legibles" else cobertura,
                            ahora, if (r.isEmpty()) "sin datos" else "ok"
                        )
                        r
                    } catch (e: Exception) {
                        estados += ProviderStatus(
                            nombre, false, 0, "Error: ${e.message}", ahora,
                            "sin datos"
                        )
                        emptyList()
                    }
                }
                val fed = async {
                    fuente("Reserva Federal", "Calendario oficial del FOMC") {
                        parseCalendarioFomc(
                            get(
                                "https://www.federalreserve.gov/monetarypolicy/" +
                                    "fomccalendars.htm"
                            ).first
                        )
                    }
                }
                val bce = async {
                    fuente("Banco Central Europeo", "Calendario oficial del BCE") {
                        parseCalendarioBce(
                            get(
                                "https://www.ecb.europa.eu/press/calendars/" +
                                    "mgcgc/html/index.en.html"
                            ).first
                        )
                    }
                }
                val bea = async {
                    fuente("BEA", "Calendario oficial PIB/PCE") {
                        parseCalendarioBea(
                            get("https://www.bea.gov/news/schedule").first
                        )
                    }
                }
                val eventos = (fed.await() + bce.await() + bea.await())
                    .distinctBy { it.id }
                    .sortedBy { it.instanteEn }
                // Organismos sin calendario legible por máquina,
                // verificado en vivo el 2026-12-17: se declara, no se
                // inventan fechas.
                estados += ProviderStatus(
                    "Banxico", false, 0,
                    "Sin calendario legible por máquina (sitio con " +
                        "JavaScript); verificado 2026-12-17",
                    ahora, "no disponible"
                )
                estados += ProviderStatus(
                    "BLS", false, 0,
                    "Calendario CPI/empleo bloqueado (403) al acceso " +
                        "automático; verificado 2026-12-17",
                    ahora, "no disponible"
                )
                estados += ProviderStatus(
                    "INEGI", false, 0,
                    "Calendario bloqueado (403) al acceso automático; " +
                        "verificado 2026-12-17",
                    ahora, "no disponible"
                )
                ResultadoCalendario(eventos, estados.toList())
            }
        }
}
