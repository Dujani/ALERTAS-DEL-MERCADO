// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.alertas

import com.dujani.fenxi.*
import com.dujani.fenxi.R

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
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
import kotlinx.coroutines.sync.withLock
import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

const val EXTRA_ALERTA_ID = "alerta_id"
const val EXTRA_EXPEDIENTE_ID = "expediente_id"
const val EXTRA_SECCION = "seccion"

object Notificaciones {
    private fun importancia(nivel: NivelAlerta): Int = when (nivel) {
        NivelAlerta.CRITICO, NivelAlerta.ALTO -> NotificationManager.IMPORTANCE_HIGH
        NivelAlerta.MODERADO -> NotificationManager.IMPORTANCE_DEFAULT
        NivelAlerta.BAJO, NivelAlerta.INFORMATIVO -> NotificationManager.IMPORTANCE_LOW
    }

    private fun idCanal(nivel: NivelAlerta, sonido: Boolean, vibracion: Boolean): String =
        "alertas_${nivel.name.lowercase(Locale.ROOT)}_s${if (sonido) 1 else 0}v${if (vibracion) 1 else 0}"

    fun crearCanales(context: Context, ajustes: Ajustes) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        for (nivel in NivelAlerta.entries) {
            val id = idCanal(nivel, ajustes.sonidoAlertas, ajustes.vibracionAlertas)
            if (manager.getNotificationChannel(id) != null) continue
            val canal = NotificationChannel(
                id, "Alertas nivel ${nivel.etiqueta}", importancia(nivel)
            ).apply {
                description = "Alertas de FĒNXĪ con puntuación de nivel ${nivel.etiqueta}"
                enableVibration(ajustes.vibracionAlertas)
                if (ajustes.vibracionAlertas) {
                    vibrationPattern = longArrayOf(0, 250, 120, 250)
                }
                if (ajustes.sonidoAlertas) {
                    setSound(
                        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                } else {
                    setSound(null, null)
                }
            }
            manager.createNotificationChannel(canal)
        }
    }

    fun permisoConcedido(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

    /** Fase 112: publica cada alerta sola, sin grupo ni resumen de grupo,
     * para abrirla una por una y elegir cual abrir. */
    fun publicar(context: Context, alertas: List<AlertaEntity>, ajustes: Ajustes) {
        if (alertas.isEmpty() || !permisoConcedido(context)) return
        crearCanales(context, ajustes)
        val manager = NotificationManagerCompat.from(context)
        val porGrupo = alertas.groupBy { claveGrupoNotificacion(it.assetId, it.disparadaEn) }
        for ((grupo, lista) in porGrupo) {
            for (alerta in lista) {
                val nivel = NivelAlerta.entries.firstOrNull { it.name == alerta.nivel }
                    ?: NivelAlerta.INFORMATIVO
                val def = ACTIVOS.firstOrNull { it.id == alerta.assetId }
                val intent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(EXTRA_ALERTA_ID, alerta.id)
                }
                val pendiente = PendingIntent.getActivity(
                    context, (10_000 + alerta.id).toInt(), intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val notificacion = Notificaciones111.aplicar(context, NotificationCompat.Builder(
                    context, idCanal(nivel, ajustes.sonidoAlertas, ajustes.vibracionAlertas)
                )
                    .setSmallIcon(android.R.drawable.ic_dialog_alert)
                    .setContentTitle(
                        "${def?.simbolo ?: alerta.assetId} · ${nivel.etiqueta} " +
                            "${alerta.puntuacion}/100"
                    )
                    .setContentText(alerta.descripcion)
                    .setStyle(
                        NotificationCompat.BigTextStyle().bigText(
                            alerta.descripcion + "\nPrecio " +
                                formatoPrecio(alerta.precio, def?.decimales ?: 2) + " " +
                                (def?.unidad ?: "") + " · 24 h " +
                                formatoVariacion(alerta.variacion24h) +
                                "\nToca para ver evidencias y desglose."
                        )
                    )
                    .setPriority(
                        when (nivel) {
                            NivelAlerta.CRITICO, NivelAlerta.ALTO ->
                                NotificationCompat.PRIORITY_HIGH
                            NivelAlerta.MODERADO -> NotificationCompat.PRIORITY_DEFAULT
                            else -> NotificationCompat.PRIORITY_LOW
                        }
                    )
                    .setAutoCancel(true)
                    .setContentIntent(pendiente)
                    ).build()
                try {
                    manager.notify((10_000 + alerta.id).toInt(), notificacion)
                } catch (_: SecurityException) {
                    // Sin permiso: la alerta queda guardada en la app.
                }
            }
        }
    }
}

object MotorAlertas {
    // Fase 23: evaluaciones concurrentes (periódica/manual/seguimiento)
    // leían el mismo enfriamiento y duplicaban la misma alerta.
    private val candado = kotlinx.coroutines.sync.Mutex()

    /**
     * Evalúa las reglas activas solo con cotizaciones recién obtenidas en
     * esta evaluación. Devuelve las alertas disparadas (ya guardadas, con
     * seguimiento programado y notificación si alcanza el nivel mínimo).
     */
    suspend fun evaluar(
        context: Context,
        cotizacionesFrescas: List<Quote>,
        origen: String
    ): List<AlertaEntity> = candado.withLock { evaluarInterno(context, cotizacionesFrescas, origen) }

    private suspend fun evaluarInterno(
        context: Context,
        cotizacionesFrescas: List<Quote>,
        origen: String
    ): List<AlertaEntity> {
        val dao = CryptoDb.get(context).dao()
        val ajustes = AjustesRepo(context).leer()
        val ahora = System.currentTimeMillis()
        val reglas = dao.reglas().map { it.aRegla() }.filter { it.activa }
        val porActivo = cotizacionesFrescas.associateBy { it.assetId }
        val disparadas = ArrayList<AlertaEntity>()

        for (regla in reglas) {
            val quote = porActivo[regla.assetId]
            val resultado = evaluarRegla(regla, quote, ahora)
            if (!resultado.dispara || quote == null || resultado.valorObservado == null) continue
            val desglose = puntuarAlerta(regla, quote, resultado.valorObservado, porActivo, ahora)
            val nivel = NivelAlerta.de(desglose.total)
            val def = ACTIVOS.firstOrNull { it.id == regla.assetId }
            val alerta = AlertaEntity(
                reglaId = regla.id, assetId = regla.assetId,
                descripcion = if (def != null) regla.descripcion(def) else regla.assetId,
                precio = quote.precio, valorObservado = resultado.valorObservado,
                variacion1h = quote.variacion1h, variacion24h = quote.variacion24h,
                puntuacion = desglose.total, nivel = nivel.name,
                desglose = desglose.codificar(), fuente = quote.fuente,
                datoEn = quote.datoEn, disparadaEn = ahora,
                notificada = desglose.total >= ajustes.nivelMinimoNotificacion
            )
            // Fase 23: no guardar dos veces la misma huella (misma
            // regla/activo/precio/dato), aunque la regla se repita.
            val huella = huellaAlerta(alerta)
            if (dao.alertas().any { huellaAlerta(it) == huella } ||
                disparadas.any { huellaAlerta(it) == huella }) continue
            val alertaId = dao.insertarAlerta(alerta)
            val guardada = alerta.copy(id = alertaId)
            dao.marcarReglaDisparada(regla.id, ahora)
            val seguimientos = crearSeguimientos(alertaId, ahora)
            val ids = dao.insertarSeguimientos(seguimientos.map { SeguimientoEntity.de(it) })
            seguimientos.zip(ids).forEach { (seg, id) ->
                programarSeguimiento(context, id, seg.programadaPara)
            }
            disparadas += guardada
        }

        val detalle = when {
            reglas.isEmpty() -> "Sin reglas activas"
            cotizacionesFrescas.isEmpty() ->
                "Sin conexión o sin datos frescos: no se disparó nada con datos viejos"
            else -> "Evaluadas ${reglas.size} reglas con ${cotizacionesFrescas.size} activos frescos"
        }
        dao.insertarEvaluacion(
            EvaluacionEntity(
                evaluadaEn = ahora, origen = origen, detalle = detalle,
                reglasEvaluadas = reglas.size, disparadas = disparadas.size
            )
        )
        dao.podarEvaluaciones()

        val aNotificar = disparadas.filter { it.notificada }
        if (aNotificar.isNotEmpty()) {
            Notificaciones.publicar(context, aNotificar, ajustes)
            // Fase 98: Telegram/correo activos reciben la alerta.
            AvisosExternos98.enviarAlertas(context, aNotificar)
        }
        return disparadas
    }

    /**
     * Registra los seguimientos vencidos con precios frescos. Si la fuente
     * no da el activo, queda SIN_DATO con la hora real de la comprobación.
     */
    suspend fun registrarSeguimientosVencidos(
        context: Context,
        cotizacionesFrescas: List<Quote>
    ): Int {
        val dao = CryptoDb.get(context).dao()
        val ahora = System.currentTimeMillis()
        val vencidos = dao.seguimientosVencidos(ahora)
        if (vencidos.isEmpty()) return 0
        val porActivo = cotizacionesFrescas.associateBy { it.assetId }
        var registrados = 0
        for (entidad in vencidos) {
            val alerta = dao.alerta(entidad.alertaId) ?: continue
            val precioActual = porActivo[alerta.assetId]?.precio
            val registrado = registrarSeguimiento(
                entidad.aSeguimiento(), alerta.precio, precioActual, ahora
            )
            dao.guardarSeguimiento(SeguimientoEntity.de(registrado))
            registrados++
        }
        return registrados
    }

    fun programarSeguimiento(context: Context, seguimientoId: Long, programadaPara: Long) {
        val retraso = (programadaPara - System.currentTimeMillis()).coerceAtLeast(0L)
        val peticion = OneTimeWorkRequestBuilder<AlertasWorker>()
            .setInitialDelay(retraso, TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .setInputData(workDataOf(AlertasWorker.CLAVE_MODO to AlertasWorker.MODO_SEGUIMIENTO))
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "seguimiento-$seguimientoId", ExistingWorkPolicy.REPLACE, peticion
        )
    }

    /** Vigilancia periódica: mínimo real de Android, 15 minutos, con red. */
    fun programarPeriodico(context: Context) {
        val peticion = PeriodicWorkRequestBuilder<AlertasWorker>(15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .setInputData(workDataOf(AlertasWorker.CLAVE_MODO to AlertasWorker.MODO_EVALUAR))
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "vigilancia-alertas", ExistingPeriodicWorkPolicy.KEEP, peticion
        )
    }
}

class AlertasWorker(
    context: Context,
    parametros: WorkerParameters
) : CoroutineWorker(context, parametros) {

    override suspend fun doWork(): Result {
        val modo = inputData.getString(CLAVE_MODO) ?: MODO_EVALUAR
        return try {
            val hayReglasNoticias = try {
                CryptoDb.get(applicationContext).dao().reglasNoticias()
                    .any { it.activa }
            } catch (_: Exception) { false }
            val resultado = Red.actualizar(incluirNoticias = hayReglasNoticias)
            if (resultado.quotes.isEmpty() && resultado.news.isEmpty()) {
                // Sin datos frescos no se dispara nada; se reintenta luego
                // y el seguimiento quedará registrado tarde con su hora real.
                if (modo == MODO_EVALUAR) {
                    MotorAlertas.evaluar(applicationContext, emptyList(), "segundo plano")
                }
                return Result.retry()
            }
            val dao = CryptoDb.get(applicationContext).dao()
            dao.guardarQuotes(resultado.quotes.map { QuoteEntity.de(it) })
            if (resultado.news.isNotEmpty()) {
                val ahora = System.currentTimeMillis()
                val conocidas = dao.news().associateBy { it.enlace }
                val fusionadas = resultado.news.map { n ->
                    n.copy(
                        primeraVistaEn = conocidas[n.enlace]?.primeraVistaEn
                            ?.takeIf { it > 0 } ?: ahora
                    )
                }
                dao.guardarNews(fusionadas.map { NewsEntity.de(it) })
                dao.podarNews()
                MotorNoticias.evaluar(
                    applicationContext,
                    agruparExpedientes(dao.news().map { it.aNews() }, ahora)
                )
            }
            if (resultado.quotes.isNotEmpty()) {
                MotorAlertas.registrarSeguimientosVencidos(
                    applicationContext, resultado.quotes
                )
            }
            if (modo == MODO_EVALUAR && resultado.quotes.isNotEmpty()) {
                MotorAlertas.evaluar(applicationContext, resultado.quotes, "segundo plano")
                // Fase 154: alertas del plan en el
                // worker tambien, sin duplicar sonido
                // por enfriamiento y una sola vez.
                runCatching {
                    AlertasPlan154.ciclo154(
                        applicationContext, resultado.quotes)
                }
            }
            if (modo == MODO_EVALUAR &&
                AjustesRepo(applicationContext).leer().rupturaActiva
            ) {
                val (series, _) = MotorIntermercado.seriesVigentes(applicationContext)
                if (series.isNotEmpty()) {
                    MotorIntermercado.evaluarRupturas(
                        applicationContext,
                        calcularCorrelaciones(
                            series, 30, System.currentTimeMillis()
                        )
                    )
                }
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val CLAVE_MODO = "modo"
        const val MODO_EVALUAR = "evaluar"
        const val MODO_SEGUIMIENTO = "seguimiento"
    }
}

// ---------- Alertas de noticias (fase 3, opcionales) ----------

object MotorNoticias {

    /**
     * Evalúa las reglas de noticias activas contra los expedientes
     * actuales. Avisa una vez por expediente y regla, con enfriamiento.
     * Sin reglas creadas por el usuario no avisa de nada.
     */
    suspend fun evaluar(context: Context, expedientes: List<Expediente>): Int {
        val dao = CryptoDb.get(context).dao()
        val ajustes = AjustesRepo(context).leer()
        val ahora = System.currentTimeMillis()
        val reglas = dao.reglasNoticias().map { it.aRegla() }.filter { it.activa }
        var avisos = 0
        for (regla in reglas) {
            val disparan = expedientesQueDisparan(regla, expedientes, ahora)
            val primero = disparan.firstOrNull() ?: continue
            dao.guardarReglaNoticia(
                ReglaNoticiaEntity.de(
                    regla.copy(
                        ultimaDisparadaEn = ahora,
                        ultimoExpedienteId = primero.id
                    )
                )
            )
            val quotes112 = runCatching {
                dao.quotes().associate { it.assetId to it.aQuote() }
            }.getOrDefault(emptyMap())
            publicarNoticia(context, regla, primero, ajustes, quotes112)
            avisos++
        }
        // Fase 124: noticia de impacto alto automatica,
        // sin exigir regla creada por el usuario (antes
        // solo existia el boton de prueba y no llegaba
        // ninguna). Una vez por expediente y dia, maximo
        // 3 por ciclo, solo si el interruptor NOTICIA
        // CONFIRMADA DE IMPACTO esta encendido y con el
        // diseno de tarjeta impacto/noticia de las
        // imagenes de Dujani, una por una.
        if (Alertas101.activa(context, "noticia-confirmada") &&
            Notificaciones.permisoConcedido(context)) {
            val prefs124 = context.getSharedPreferences(
                "noticias_impacto_124", Context.MODE_PRIVATE)
            val dia124 = ahora / 86_400_000L
            val quotes124 = runCatching {
                dao.quotes().associate { it.assetId to it.aQuote() }
            }.getOrDefault(emptyMap())
            var auto124 = 0
            for (e in expedientes.sortedByDescending {
                    NoticiasImpacto92.impacto10(it) }) {
                if (auto124 >= 3) break
                if (NoticiasImpacto92.impacto10(e) < 7.0) continue
                val clave124 = "visto-${e.id}-$dia124"
                if (prefs124.getBoolean(clave124, false)) continue
                prefs124.edit().putBoolean(clave124, true).apply()
                publicarNoticia(context, null, e, ajustes, quotes124)
                auto124++; avisos++
            }
        }
        return avisos
    }

    private fun publicarNoticia(
        context: Context,
        regla: ReglaNoticia?,
        expediente: Expediente,
        ajustes: Ajustes,
        quotes: Map<String, Quote> = emptyMap()
    ) {
        if (!Notificaciones.permisoConcedido(context)) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val idCanal = "noticias124_s${if (ajustes.sonidoAlertas) 1 else 0}" +
                "v${if (ajustes.vibracionAlertas) 1 else 0}"
            if (manager != null && manager.getNotificationChannel(idCanal) == null) {
                val canal = NotificationChannel(
                    idCanal, "Alertas de noticias verificadas",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Expedientes de noticias que alcanzan el estado " +
                        "de verificación que elegiste"
                    enableVibration(ajustes.vibracionAlertas)
                    if (ajustes.vibracionAlertas) {
                        vibrationPattern = longArrayOf(0, 200, 100, 200)
                    }
                    if (ajustes.sonidoAlertas) {
                        setSound(
                            RingtoneManager.getDefaultUri(
                                RingtoneManager.TYPE_NOTIFICATION
                            ),
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                    } else {
                        setSound(null, null)
                    }
                }
                manager.createNotificationChannel(canal)
            }
            publicarConCanal(context, expediente, idCanal, quotes)
        } else {
            publicarConCanal(context, expediente, "noticias124", quotes)
        }
    }

    private fun publicarConCanal(
        context: Context,
        expediente: Expediente,
        idCanal: String,
        quotes: Map<String, Quote> = emptyMap()
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_EXPEDIENTE_ID, expediente.id)
        }
        val pendiente = PendingIntent.getActivity(
            context, expediente.id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Fase 112: tarjeta igual a las imagenes 1 y 2 de
        // Dujani con los datos reales del expediente y la
        // cotizacion guardada del mercado afectado.
        val afectados112 = NoticiasUniversalesCore.afectados(expediente)
        val principal112 = afectados112.firstOrNull()
        val simbolo112 = principal112?.simbolo ?: "SIN MERCADO CLARO"
        val quote112 = principal112?.def?.let { quotes[it.id] }
        val impacto112 = NoticiasImpacto92.impacto10(
            expediente, quote112?.variacion24h)
        val correlacion112 = NoticiasImpacto92.correlacion(
            null, quote112?.variacion24h)
        val senal112 = principal112?.def?.let {
            senalIA39(it, quote112) }
        val titulo112 = "$simbolo112 \u00b7 " +
            Notificaciones111.horaCdmx(expediente.ultimaPublicacionEn) +
            if (impacto112 >= 7.0) " \u00b7 IMPACTO ALTO" else ""
        val texto112 = expediente.titulo + "\n" +
            expediente.motivoEstado +
            (if (senal112 != null) "\n" +
                MaquinaTiempo149.ultimoTexto149(simbolo112)
             else "") +
            "\nToca para ver el expediente con evidencias."
        val datos112 = Notificaciones111.Datos112(
            formato = if (impacto112 >= 7.0)
                Notificaciones111.Formato.IMPACTO
                else Notificaciones111.Formato.NOTICIA,
            simbolo = simbolo112,
            hora = Notificaciones111.horaCdmx(
                expediente.ultimaPublicacionEn),
            titular = expediente.titulo,
            descripcion = expediente.items.firstOrNull()
                ?.resumenMostrado ?: "",
            tambienAfecta = afectados112.drop(1)
                .joinToString(", ") { it.simbolo },
            oficial = expediente.items.firstOrNull {
                it.empresa.isNotBlank() }?.let { of ->
                "OFICIAL \u00b7 " + of.empresa +
                    if (of.pais.isNotBlank())
                        " \u00b7 " + of.pais else "" } ?: "",
            variacion = quote112?.let {
                formatoVariacion(it.variacion24h) } ?: "",
            variacionPositiva =
                (quote112?.variacion24h ?: 0.0) >= 0,
            serie = quote112?.serie?.ifEmpty {
                quote112.velas.map { it.cierre } }
                ?: emptyList(),
            par = "$simbolo112 / USD \u00b7 24H",
            publico = expediente.fuentes.joinToString(" \u00b7 "),
            declara = expediente.clasificacion.quien ?: "",
            impacto = impacto112,
            correlacion = correlacion112?.first ?: "",
            correlacionFraccion = correlacion112?.second ?: 0f,
            tono = expediente.tono,
            fuentes = expediente.fuentes.size,
            primaria = expediente.hayPrimaria,
            estado = expediente.estado.etiqueta,
            entrada = senal112?.let {
                formatoPrecio(it.entrada, 4) } ?: "SIN DATO",
            objetivo = senal112?.let {
                formatoPrecio(it.objetivo, 4) } ?: "SIN DATO",
            stop = senal112?.let {
                formatoPrecio(it.stopLoss, 4) } ?: "SIN DATO",
            // Fase 149: ultimo resultado de la maquina
            // del tiempo ya calculado o su sin dato, sin
            // bloquear el envio de la notificacion.
            maquinaTiempo149 = if (senal112 != null)
                MaquinaTiempo149.ultimoTexto149(simbolo112)
                else ""
        )
        val notificacion = Notificaciones111.aplicarDatos(
            context, NotificationCompat.Builder(context, idCanal)
            .setContentTitle(titulo112)
            .setContentText(expediente.titulo)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(pendiente),
            datos112, titulo112, texto112
            ).build()
        try {
            NotificationManagerCompat.from(context)
                .notify(expediente.id.hashCode(), notificacion)
        } catch (_: SecurityException) {
            // Sin permiso: el expediente queda visible en la app.
        }
    }
}

// ---------- Ruptura de correlación (fase 4, opcional) ----------

object MotorIntermercado {

    /**
     * Descarga las series históricas si no hay o tienen más de 6 horas,
     * las guarda en Room y devuelve las vigentes con sus estados. Sin
     * conexión devuelve la caché guardada, con su antigüedad visible.
     */
    suspend fun seriesVigentes(
        context: Context
    ): Pair<List<SerieActivo>, List<ProviderStatus>> {
        val dao = CryptoDb.get(context).dao()
        val guardadas = try {
            dao.series().map { it.aSerie() }
        } catch (_: Exception) { emptyList() }
        val ahora = System.currentTimeMillis()
        val masReciente = guardadas.maxOfOrNull { it.descargadaEn } ?: 0L
        if (guardadas.size >= 10 && ahora - masReciente < 6 * 3_600_000L) {
            return guardadas to emptyList()
        }
        val (descargadas, estados) = Red.descargarSeries()
        if (descargadas.isEmpty()) return guardadas to estados
        dao.guardarSeries(descargadas.map { SerieEntity.de(it) })
        val fusion = guardadas.associateBy { it.assetId }.toMutableMap()
        descargadas.forEach { fusion[it.assetId] = it }
        return fusion.values.toList() to estados
    }

    /**
     * Avisa si algún par rompió su correlación de 30 días frente a la
     * ventana anterior más que el umbral elegido. Apagada por defecto,
     * con enfriamiento de 24 h por par. Devuelve cuántos avisos envió.
     */
    suspend fun evaluarRupturas(
        context: Context, correlaciones30: List<CorrelacionPar>
    ): Int {
        val repo = AjustesRepo(context)
        val ajustes = repo.leer()
        if (!ajustes.rupturaActiva) return 0
        val ahora = System.currentTimeMillis()
        val rupturas = rupturasCorrelacion(correlaciones30, ajustes.rupturaUmbral)
            .sortedByDescending { kotlin.math.abs(it.cambio ?: 0.0) }
        var avisos = 0
        var ultimoEn = ajustes.rupturaUltimaEn
        var ultimoPar = ajustes.rupturaUltimoPar
        for (ruptura in rupturas) {
            val par = "${ruptura.a}-${ruptura.b}"
            if (par == ultimoPar && ahora - ultimoEn < 24 * 3_600_000L) continue
            publicarRuptura(context, ruptura, ajustes)
            ultimoEn = ahora
            ultimoPar = par
            avisos++
            break // un aviso por evaluación: sin avalancha
        }
        if (avisos > 0) {
            repo.guardar(
                ajustes.copy(
                    rupturaUltimaEn = ultimoEn, rupturaUltimoPar = ultimoPar
                )
            )
        }
        return avisos
    }

    private fun publicarRuptura(
        context: Context, ruptura: CorrelacionPar, ajustes: Ajustes
    ) {
        if (!Notificaciones.permisoConcedido(context)) return
        val simbolos = ACTIVOS.associate { it.id to it.simbolo }
        val nombreA = simbolos[ruptura.a] ?: ruptura.a
        val nombreB = simbolos[ruptura.b] ?: ruptura.b
        val idCanal = "intermercado_s${if (ajustes.sonidoAlertas) 1 else 0}" +
            "v${if (ajustes.vibracionAlertas) 1 else 0}"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            if (manager != null && manager.getNotificationChannel(idCanal) == null) {
                val canal = NotificationChannel(
                    idCanal, "Ruptura de correlación",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Pares de activos cuya correlación cambió " +
                        "más que el umbral que elegiste"
                    enableVibration(ajustes.vibracionAlertas)
                    if (ajustes.vibracionAlertas) {
                        vibrationPattern = longArrayOf(0, 200, 100, 200)
                    }
                    if (ajustes.sonidoAlertas) {
                        setSound(
                            RingtoneManager.getDefaultUri(
                                RingtoneManager.TYPE_NOTIFICATION
                            ),
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                    } else {
                        setSound(null, null)
                    }
                }
                manager.createNotificationChannel(canal)
            }
        }
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_SECCION, "INTERMERCADO")
        }
        val pendiente = PendingIntent.getActivity(
            context, ("ruptura-" + ruptura.a + ruptura.b).hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val anterior = ruptura.coeficienteAnterior ?: 0.0
        val notificacion = Notificaciones111.aplicar(context, NotificationCompat.Builder(context, idCanal)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Correlación $nombreA ↔ $nombreB cambió")
            .setContentText(
                "De ${formatoCoef(anterior)} a ${formatoCoef(ruptura.coeficiente)} " +
                    "en 30 días (${ruptura.muestras} muestras)"
            )
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "La correlación de 30 días entre $nombreA y $nombreB pasó de " +
                        "${formatoCoef(anterior)} a ${formatoCoef(ruptura.coeficiente)} " +
                        "(${ruptura.muestras} rendimientos diarios). Correlación no " +
                        "es causalidad: toca para ver el grafo y las evidencias."
                )
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendiente)
            ).build()
        try {
            NotificationManagerCompat.from(context)
                .notify(("ruptura-" + ruptura.a + ruptura.b).hashCode(), notificacion)
        } catch (_: SecurityException) {
            // Sin permiso: la ruptura queda visible en Intermercado.
        }
    }
}

// ---------- Alerta opcional de ballenas (0.4.2, apagada por defecto) ----------

object MotorBallenas {
    fun notificar(context: Context, m: MovimientoGrande) {
        if (!Notificaciones.permisoConcedido(context)) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            if (manager?.getNotificationChannel("ballenas") == null) {
                manager?.createNotificationChannel(
                    NotificationChannel(
                        "ballenas", "Grandes movimientos",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "Ballenas y grandes movimientos de FĒNXĪ"
                    }
                )
            }
        }
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_SECCION, Seccion.FLUJOS.name)
        }
        val pendiente = PendingIntent.getActivity(
            context, 77_001, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notificacion = Notificaciones111.aplicar(context, NotificationCompat.Builder(context, "ballenas")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("${m.simbolo} · ${m.tipo.etiqueta}")
            .setContentText(
                "${formatoNumero(m.cantidad, 4)} ${m.simbolo} · " +
                    formatoUsdGrande(m.valorUsd)
            )
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "${formatoNumero(m.cantidad, 4)} ${m.simbolo} · " +
                        formatoUsdGrande(m.valorUsd) + "\n" + m.interpretacion +
                        "\nFuente: ${m.fuente}"
                )
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendiente)
            ).build()
        try {
            NotificationManagerCompat.from(context).notify(77_001 + (m.simbolo + m.cantidad).hashCode() % 900, notificacion)
        } catch (_: SecurityException) { }
    }
}

// ---------- Fase 5: alerta de anomalías y recordatorio macro ----------
// Ambas opcionales y apagadas por defecto; enfriamiento en Ajustes.

object MotorFase5 {
    private fun canal(context: Context, id: String, nombre: String, desc: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            if (manager?.getNotificationChannel(id) == null) {
                manager?.createNotificationChannel(
                    NotificationChannel(
                        id, nombre, NotificationManager.IMPORTANCE_DEFAULT
                    ).apply { description = desc }
                )
            }
        }
    }

    private fun pendiente(context: Context, seccion: Seccion, codigo: Int) =
        PendingIntent.getActivity(
            context, codigo,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_SECCION, seccion.name)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    fun notificarAnomalia(context: Context, a: Anomalia) {
        if (!Notificaciones.permisoConcedido(context)) return
        canal(
            context, "anomalias", "Anomalías",
            "Movimientos inusuales detectados por FĒNXĪ"
        )
        val z = a.zRendimiento?.let {
            String.format(Locale.US, "%+.2f", it)
        } ?: "—"
        val notificacion = Notificaciones111.aplicar(context, NotificationCompat.Builder(context, "anomalias")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("${a.simbolo} · Anomalía Z $z")
            .setContentText(
                "${formatoVariacion(a.variacion24h)} en 24 h" +
                    if (a.sinNoticia) " · sin noticia localizada" else ""
            )
            .setStyle(NotificationCompat.BigTextStyle().bigText(a.explicacion))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendiente(context, Seccion.RIESGOS, 77_501))
            ).build()
        try {
            NotificationManagerCompat.from(context).notify(77_501 + (a.simbolo + a.variacion24h).hashCode() % 400, notificacion)
        } catch (_: SecurityException) { }
    }

    fun notificarEventoMacro(context: Context, e: EventoMacro) {
        if (!Notificaciones.permisoConcedido(context)) return
        canal(
            context, "calendario_macro", "Calendario macro",
            "Recordatorios de eventos macroeconómicos oficiales"
        )
        val cuando = SimpleDateFormat(
            "EEE d MMM · HH:mm", Locale("es", "MX")
        ).apply {
            timeZone = java.util.TimeZone.getTimeZone("America/Mexico_City")
        }.format(Date(e.instanteEn))
        val notificacion = Notificaciones111.aplicar(context, NotificationCompat.Builder(context, "calendario_macro")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("${e.organismo} · ${e.titulo}")
            .setContentText("$cuando hora de México · impacto ${e.impacto.etiqueta}")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "${e.detalle}\n$cuando hora de México " +
                        "(${cuentaAtras(e.instanteEn, System.currentTimeMillis())}).\n" +
                        "Fuente: ${e.fuente}"
                )
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendiente(context, Seccion.CALENDARIO, 77_502))
            ).build()
        try {
            NotificationManagerCompat.from(context).notify(77_502 + (e.organismo + e.titulo).hashCode() % 400, notificacion)
        } catch (_: SecurityException) { }
    }
}
