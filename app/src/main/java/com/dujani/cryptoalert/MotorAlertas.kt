package com.dujani.cryptoalert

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

fun formatoHora(ms: Long): String =
    SimpleDateFormat("dd/MM HH:mm", Locale("es", "MX")).format(Date(ms))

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
                description = "Alertas de Crypto Alert AI con puntuación de nivel ${nivel.etiqueta}"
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

    /** Publica las alertas de una evaluación, agrupadas por activo y ventana. */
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
                val notificacion = NotificationCompat.Builder(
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
                    .setGroup(grupo)
                    .setAutoCancel(true)
                    .setContentIntent(pendiente)
                    .build()
                try {
                    manager.notify((10_000 + alerta.id).toInt(), notificacion)
                } catch (_: SecurityException) {
                    // Sin permiso: la alerta queda guardada en la app.
                }
            }
            if (lista.size > 1) {
                val nivelMax = lista.maxByOrNull { it.puntuacion }
                val nivel = NivelAlerta.entries.firstOrNull { it.name == nivelMax?.nivel }
                    ?: NivelAlerta.MODERADO
                val resumen = NotificationCompat.Builder(
                    context, idCanal(nivel, ajustes.sonidoAlertas, ajustes.vibracionAlertas)
                )
                    .setSmallIcon(android.R.drawable.ic_dialog_alert)
                    .setContentTitle("${lista.size} alertas relacionadas")
                    .setContentText(lista.joinToString(" · ") { it.descripcion })
                    .setStyle(
                        NotificationCompat.InboxStyle().also { estilo ->
                            lista.forEach { estilo.addLine(it.descripcion) }
                        }
                    )
                    .setGroup(grupo)
                    .setGroupSummary(true)
                    .setAutoCancel(true)
                    .build()
                try {
                    manager.notify(grupo.hashCode(), resumen)
                } catch (_: SecurityException) {
                    // Sin permiso: quedan guardadas en la app.
                }
            }
        }
    }
}

object MotorAlertas {

    /**
     * Evalúa las reglas activas solo con cotizaciones recién obtenidas en
     * esta evaluación. Devuelve las alertas disparadas (ya guardadas, con
     * seguimiento programado y notificación si alcanza el nivel mínimo).
     */
    suspend fun evaluar(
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
        if (aNotificar.isNotEmpty()) Notificaciones.publicar(context, aNotificar, ajustes)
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
            publicarNoticia(context, regla, primero, ajustes)
            avisos++
        }
        return avisos
    }

    private fun publicarNoticia(
        context: Context,
        regla: ReglaNoticia,
        expediente: Expediente,
        ajustes: Ajustes
    ) {
        if (!Notificaciones.permisoConcedido(context)) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val idCanal = "noticias_s${if (ajustes.sonidoAlertas) 1 else 0}" +
                "v${if (ajustes.vibracionAlertas) 1 else 0}"
            if (manager != null && manager.getNotificationChannel(idCanal) == null) {
                val canal = NotificationChannel(
                    idCanal, "Alertas de noticias verificadas",
                    NotificationManager.IMPORTANCE_DEFAULT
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
            publicarConCanal(context, regla, expediente, idCanal)
        } else {
            publicarConCanal(context, regla, expediente, "noticias")
        }
    }

    private fun publicarConCanal(
        context: Context,
        regla: ReglaNoticia,
        expediente: Expediente,
        idCanal: String
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_EXPEDIENTE_ID, expediente.id)
        }
        val pendiente = PendingIntent.getActivity(
            context, expediente.id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notificacion = NotificationCompat.Builder(context, idCanal)
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentTitle(
                "Noticia ${expediente.estado.etiqueta.lowercase(Locale.ROOT)} · " +
                    expediente.fuentes.joinToString()
            )
            .setContentText(expediente.titulo)
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    expediente.titulo + "\n" + expediente.motivoEstado +
                        "\nToca para ver el expediente con evidencias."
                )
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendiente)
            .build()
        try {
            NotificationManagerCompat.from(context)
                .notify(expediente.id.hashCode(), notificacion)
        } catch (_: SecurityException) {
            // Sin permiso: el expediente queda visible en la app.
        }
    }
}
