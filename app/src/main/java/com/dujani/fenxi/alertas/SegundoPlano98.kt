// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.alertas

import com.dujani.fenxi.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.trading.PlanSalida152
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.*

/** Fase 98/139: segundo plano sin detenerse mientras el
 *  teléfono esté encendido: servicio que revisa mercados
 *  y reglas cada minuto (fase 147: al instante, sin
 *  detenerse, con wakelock parcial y arranque al
 *  encender el teléfono) y manda solo los avisos de
 *  importancia (mercados, noticias, movimientos y
 *  compras de ballenas, por ejemplo). La vigilancia en
 *  segundo plano queda oculta/minimizada y silenciosa,
 *  sin tarjeta de notificación persistente apareciendo
 *  a cada rato; Android exige un aviso mínimo para un
 *  servicio en primer plano y ese aviso va en el canal
 *  de importancia mínima, sin actualizarse en cada
 *  ciclo. Sin servidor no vigila con el teléfono
 *  apagado ni si Android mata el proceso; la excepción
 *  de batería reduce ese riesgo. */
object SegundoPlano98 {
    private const val PREFS = "segundo_plano_98"
    const val CANAL = "vigilancia_oculta139"
    const val NOTIF_ID = 9801
    @Volatile var corriendo = false

    fun deseado(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("deseado", false)
    fun ultimoCiclo(ctx: Context): Long =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong("ultimoCiclo", 0L)
    fun ultimoDetalle(ctx: Context): String =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("ultimoDetalle", "") ?: ""
    fun registrarCiclo(ctx: Context, detalle: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putLong("ultimoCiclo", System.currentTimeMillis())
            .putString("ultimoDetalle", detalle).apply()
    }
    fun sinRestriccionBateria(ctx: Context): Boolean {
        val pm = ctx.getSystemService(PowerManager::class.java)
        return pm?.isIgnoringBatteryOptimizations(ctx.packageName) == true
    }
    fun arrancar(ctx: Context) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean("deseado", true).apply()
        ContextCompat.startForegroundService(
            ctx, Intent(ctx, ServicioVigilancia98::class.java))
    }
    fun detener(ctx: Context) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean("deseado", false).apply()
        registrarDetencion(ctx, "detenido por el usuario")
        ctx.stopService(Intent(ctx, ServicioVigilancia98::class.java))
    }
    /** Causa de la ultima detencion del servicio, registrada. */
    fun registrarDetencion(ctx: Context, causa: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("ultimaDetencion", causa)
            .putLong("ultimaDetencionEn",
                System.currentTimeMillis()).apply()
    }
    fun ultimaDetencion(ctx: Context): String =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("ultimaDetencion", "") ?: ""
    /** Al abrir la app: si quedó encendido, vuelve a arrancar. */
    fun reanudarSiDeseado(ctx: Context) {
        if (deseado(ctx) && !corriendo) runCatching { arrancar(ctx) }
    }
    fun pedirExcepcionBateria(ctx: Context) {
        val intent = Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:${ctx.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { ctx.startActivity(intent) }.onFailure {
            runCatching { ctx.startActivity(Intent(
                Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
    }
    fun notificacion(ctx: Context, detalle: String): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = ctx.getSystemService(NotificationManager::class.java)
            // Canal viejo de la tarjeta persistente fuera.
            runCatching {
                manager?.deleteNotificationChannel(
                    "vigilancia_segundo_plano") }
            if (manager?.getNotificationChannel(CANAL) == null) {
                manager?.createNotificationChannel(NotificationChannel(
                    CANAL, "Vigilancia en segundo plano",
                    NotificationManager.IMPORTANCE_MIN).apply {
                    description = "Vigilancia oculta de FĒNXĪ; " +
                        "solo avisan mercados, noticias y ballenas"
                    setShowBadge(false)
                    setSound(null, null)
                    enableVibration(false)
                    lockscreenVisibility =
                        Notification.VISIBILITY_SECRET
                })
            }
        }
        val abrir = PendingIntent.getActivity(ctx, NOTIF_ID,
            Intent(ctx, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_SECCION, "006")
            },
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE)
        // Sin tarjeta persistente ni aviso expandido: el
        // detalle de cada ciclo se guarda y se ve dentro
        // de Alertas, no como notificación a cada rato.
        return NotificationCompat.Builder(ctx, CANAL)
            .setSmallIcon(com.dujani.fenxi.R.drawable.icono_zorro85)
            .setContentTitle("FĒNXĪ")
            .setContentText("Vigilancia en segundo plano")
            .setOngoing(true).setOnlyAlertOnce(true)
            .setSilent(true).setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(NotificationCompat.VISIBILITY_SECRET)
            .setForegroundServiceBehavior(
                NotificationCompat.FOREGROUND_SERVICE_DEFERRED)
            .setContentIntent(abrir).build()
    }
}

class ServicioVigilancia98 : Service() {
    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var trabajo: Job? = null
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int,
                                startId: Int): Int {
        SegundoPlano98.corriendo = true
        val notif = SegundoPlano98.notificacion(this,
            "Revisando mercados y tus reglas cada minuto")
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(SegundoPlano98.NOTIF_ID, notif,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else startForeground(SegundoPlano98.NOTIF_ID, notif)
        // Fase 147: al arrancar se reinicia el reloj del
        // aviso de atraso: el tiempo con la app cerrada o
        // el telefono apagado no cuenta como tardanza de
        // la vigilancia (causa del aviso de 459 minutos).
        Alertas101.reiniciarReloj147(this)
        if (trabajo?.isActive != true) {
            trabajo = alcance.launch {
                while (isActive) {
                    mantenerDespierto147()
                    val detalle = runCatching { ciclo() }
                        .getOrElse { "Sin datos frescos en este ciclo: " +
                            (it.message ?: it.javaClass.simpleName) }
                    SegundoPlano98.registrarCiclo(
                        this@ServicioVigilancia98, detalle)
                    // Fase 139: no se renotifica la
                    // vigilancia en cada ciclo; solo los
                    // avisos de importancia salen como
                    // notificación.
                    delay(60_000L) // Fase 147: al instante, cada minuto
                }
            }
        }
        return START_STICKY
    }

    private var bloqueo147: PowerManager.WakeLock? = null
    /** Wakelock parcial renovado cada ciclo: Android no
     *  duerme la vigilancia entre revisiones. */
    private fun mantenerDespierto147() {
        runCatching {
            val pm = getSystemService(PowerManager::class.java)
            if (bloqueo147 == null) bloqueo147 = pm?.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "fenxi:vigilancia147")?.apply {
                setReferenceCounted(false) }
            bloqueo147?.acquire(2 * 60_000L)
        }
    }

    private suspend fun ciclo(): String {
        val hayNoticias = runCatching {
            CryptoDb.get(this).dao().reglasNoticias().any { it.activa }
        }.getOrDefault(false)
        val resultado = Red.actualizar(incluirNoticias = hayNoticias)
        if (resultado.quotes.isEmpty()) {
            // Fase 154: hora del dia y campana no
            // necesitan precio; stop/objetivo/cierre
            // plano sin precio real no suenan ni cierran.
            val plan154 = runCatching {
                AlertasPlan154.ciclo154(this, emptyList())
            }.getOrDefault(0)
            return "Sin datos frescos: no se disparó nada con datos viejos" +
                " · $plan154 alertas del plan por hora/campana"
        }
        val dao = CryptoDb.get(this).dao()
        dao.guardarQuotes(resultado.quotes.map { QuoteEntity.de(it) })
        MotorAlertas.registrarSeguimientosVencidos(this, resultado.quotes)
        val disparadas = MotorAlertas.evaluar(
            this, resultado.quotes, "segundo plano continuo")
        // Fase 101: alertas de todo tipo en el mismo ciclo.
        runCatching { Alertas101.ciclo(this, resultado.quotes) }
        // Fase 152: temporizadores de entrada guardados,
        // vigilados en este mismo ciclo cada minuto sin
        // duplicar servicios; avisa solo disparado o
        // expirado con la notificacion completa.
        val planes152 = runCatching {
            PlanSalida152.cicloSegundoPlano152(
                this, resultado.quotes) }.getOrDefault(0)
        // Fase 154: alertas del plan completas en el
        // mismo ciclo cada minuto; cierre plano solo
        // papel con precio real.
        val plan154 = runCatching {
            AlertasPlan154.ciclo154(
                this, resultado.quotes) }.getOrDefault(0)
        return "Última revisión: ${resultado.quotes.size} mercados, " +
            "${disparadas.size} alertas disparadas, " +
            "$planes152 temporizadores de entrada avisados, " +
            "$plan154 alertas del plan sonaron"
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        // Quitar la app de recientes no detiene la vigilancia
        // deseada: el servicio en primer plano sigue.
        SegundoPlano98.registrarDetencion(this,
            "app quitada de recientes, vigilancia sigue")
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        SegundoPlano98.corriendo = false
        if (SegundoPlano98.deseado(this))
            SegundoPlano98.registrarDetencion(this,
                "sistema detuvo el servicio estando encendido")
        runCatching { if (bloqueo147?.isHeld == true)
            bloqueo147?.release() }
        trabajo?.cancel(); alcance.cancel()
        super.onDestroy()
    }
}

/** Panel Segundo plano en Alertas (006), movido de
 * Ajustes en fase 103 sin perder funciones, estado real. */
@Composable
fun PanelSegundoPlano98() {
    val ctx = LocalContext.current
    var deseado by remember { mutableStateOf(SegundoPlano98.deseado(ctx)) }
    var refresco by remember { mutableIntStateOf(0) }
    val corriendo = SegundoPlano98.corriendo
    val bateria = SegundoPlano98.sinRestriccionBateria(ctx)
    val ultimo = SegundoPlano98.ultimoCiclo(ctx)
    Etiqueta43("NOTIFICACIÓN PERSISTENTE · SEGUNDO PLANO", TemaAjustesCore.naranja, 13)
    Placa43(Modifier.fillMaxWidth()) { Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.NotificationsActive,
                "Notificación persistente de segundo plano",
                tint = TemaAjustesCore.naranja,
                modifier = Modifier.size(34.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("VIGILANCIA SIN DETENERSE", color = Crema42,
                    fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("SERVICIO CON NOTIFICACIÓN VISIBLE QUE REVISA " +
                    "MERCADOS Y REGLAS CADA MINUTO, AL INSTANTE Y SIN " +
                    "DETENERSE, Y MANDA LOS " +
                    "AVISOS AUNQUE SALGAS DE LA APLICACIÓN",
                    color = Suave43, fontSize = 12.sp)
            }
            Interruptor43(deseado) { v ->
                deseado = v
                if (v) SegundoPlano98.arrancar(ctx)
                else SegundoPlano98.detener(ctx)
                refresco++
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("ESTADO: " + when {
                corriendo -> "VIGILANDO EN SEGUNDO PLANO ✓"
                deseado -> "ENCENDIDO, ARRANCANDO…"
                else -> "DETENIDO"
            },
            color = if (corriendo) Verde43 else Ambar41,
            fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
        if (ultimo > 0) Text(
            "ÚLTIMA REVISIÓN HACE " +
                antigüedad(ultimo, System.currentTimeMillis()) +
                " · " + SegundoPlano98.ultimoDetalle(ctx).uppercase(),
            color = Suave43, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("EXCEPCIÓN DE BATERÍA", color = Crema42,
                    fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(if (bateria)
                        "SIN RESTRICCIÓN: ANDROID NO LA DUERME ✓"
                    else "RESTRINGIDA: ANDROID PUEDE DORMIRLA Y " +
                        "CORTAR LA VIGILANCIA",
                    color = if (bateria) Verde43 else Rojo43,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            if (!bateria) Chip43("PERMITIR") {
                SegundoPlano98.pedirExcepcionBateria(ctx); refresco++ }
        }
        Spacer(Modifier.height(6.dp))
        Text("LÍMITE HONESTO: SIN SERVIDOR VIGILA MIENTRAS EL " +
            "TELÉFONO ESTÉ ENCENDIDO; SI ANDROID MATA EL PROCESO " +
            "O APAGAS EL TELÉFONO, SIGUE AL VOLVER A ABRIRLA. " +
            "EL SERVIDOR 24/7 ES LO QUE VIGILA CON LA APLICACIÓN " +
            "CERRADA DEL TODO.",
            color = Suave43, fontSize = 12.sp)
        Chip43("ACTUALIZAR ESTADO", modifier = Modifier.fillMaxWidth()) {
            refresco++ }
        @Suppress("UNUSED_EXPRESSION") refresco
    } }
}

/** Fase 147: al encender el teléfono, si la vigilancia
 *  quedó encendida, vuelve sola sin abrir la app. */
class ArranqueVigilancia147 : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED)
            SegundoPlano98.reanudarSiDeseado(ctx)
    }
}
