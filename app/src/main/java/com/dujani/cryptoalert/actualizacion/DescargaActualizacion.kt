package com.dujani.cryptoalert.actualizacion

import com.dujani.cryptoalert.*
import com.dujani.cryptoalert.R

import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Fase 57: la descarga de la actualizacion corre en un
 * servicio en primer plano con notificacion de progreso,
 * no en la pantalla. Retroceder, salir de la aplicacion o
 * bloquear la pantalla ya no la cancela. El archivo parcial
 * vive en filesDir y se reanuda con Range tras un corte o
 * tras reiniciar el proceso; el estado persiste y al abrir
 * la app se retoma sola si quedo a medias.
 */
object Descarga57 {
    const val PREFS = "descarga57"
    const val CANAL = "actualizacion_descarga"
    const val NOTIF_ID = 5701

    fun carpeta(ctx: Context) =
        File(ctx.filesDir, InstalacionFreellmapiCore.CARPETA_ACTUALIZACIONES).apply { mkdirs() }
    fun parcial(ctx: Context, etiqueta: String) =
        File(carpeta(ctx), "actualizacion-$etiqueta.apk.part")
    fun destino(ctx: Context, etiqueta: String) =
        File(carpeta(ctx), "actualizacion-$etiqueta.apk")

    fun guardarEstado(ctx: Context, progreso: Int, mensaje: String?,
                      descargando: Boolean) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("progreso", progreso)
            .putString("mensaje", mensaje)
            .putBoolean("descargando", descargando)
            .apply()
        Actualizacion51.progreso = progreso
        if (mensaje != null) Actualizacion51.mensaje = mensaje
    }

    /** Inicia (o retoma) la descarga en segundo plano. */
    fun iniciar(ctx: Context, rel: ReleaseRepo) {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        p.edit()
            .putString("etiqueta", rel.etiqueta)
            .putString("nombre", rel.nombre)
            .putString("url", rel.urlApk)
            .putLong("tamano", rel.tamanoBytes)
            .putString("sha", rel.digestSha256)
            .putBoolean("descargando", true)
            .apply()
        if (destino(ctx, rel.etiqueta).exists()) {
            // Ya descargada y verificada: al 100 % toca INSTALAR.
            guardarEstado(ctx, 100,
                "DESCARGADA Y VERIFICADA. TOCA INSTALAR PARA CONFIRMAR LA INSTALACION.",
                false)
            return
        }
        guardarEstado(ctx,
            FormatoActualizacionCore.progreso57(parcial(ctx, rel.etiqueta).length(),
                rel.tamanoBytes),
            "DESCARGANDO EN SEGUNDO PLANO: PUEDES RETROCEDER O SALIR, NO SE CANCELA.",
            true)
        val intent = Intent(ctx, ServicioDescarga::class.java)
        ContextCompat.startForegroundService(ctx, intent)
    }

    /** Al abrir la app: restaura progreso y retoma si quedo a medias. */
    fun restaurar(ctx: Context) {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        Actualizacion51.progreso = p.getInt("progreso", -1)
        Actualizacion51.mensaje = p.getString("mensaje", null)
        val etiqueta = p.getString("etiqueta", null) ?: return
        val url = p.getString("url", null) ?: return
        if (destino(ctx, etiqueta).exists()) {
            // Descargada en una sesion anterior: INSTALAR listo.
            Actualizacion51.progreso = 100
            return
        }
        if (p.getBoolean("descargando", false) &&
            !destino(ctx, etiqueta).exists()) {
            iniciar(ctx, ReleaseRepo(etiqueta, p.getString("nombre", "") ?: "",
                "", url, "", p.getLong("tamano", 0L),
                p.getString("sha", null), ""))
        }
    }

    fun abrirInstalador(ctx: Context, etiqueta: String): Boolean {
        val archivo = destino(ctx, etiqueta)
        if (!archivo.exists()) return false
        // Fase 62: getUriForFile tambien dentro de runCatching; si la
        // ruta no estuviera declarada en file_paths la app ya no se
        // cierra, devuelve false y la pantalla lo dice.
        return runCatching {
            val uri = FileProvider.getUriForFile(ctx,
                "${ctx.packageName}.fileprovider", archivo)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(intent)
        }.isSuccess
    }

    fun notificacion(ctx: Context, titulo: String, texto: String,
                     progreso: Int, instalador: Intent? = null): Notification {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CANAL,
            "Descarga de actualización", NotificationManager.IMPORTANCE_LOW))
        val abrirApp = PendingIntent.getActivity(ctx, 57,
            Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = NotificationCompat.Builder(ctx, CANAL)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setOngoing(progreso in 0..99)
            .setOnlyAlertOnce(true)
            .setContentIntent(
                if (instalador != null) PendingIntent.getActivity(ctx, 58,
                    instalador, PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE)
                else abrirApp)
        if (progreso in 0..100) builder.setProgress(100, progreso, false)
        return builder.build()
    }
}

class ServicioDescarga : Service() {
    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var trabajo: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (trabajo?.isActive == true) return START_STICKY
        val p = getSharedPreferences(Descarga57.PREFS, MODE_PRIVATE)
        val etiqueta = p.getString("etiqueta", null)
        val url = p.getString("url", null)
        if (etiqueta == null || url == null) { stopSelf(); return START_NOT_STICKY }
        val total = p.getLong("tamano", 0L)
        val shaEsperado = p.getString("sha", null)
        val progresoInicial = FormatoActualizacionCore.progreso57(
            Descarga57.parcial(this, etiqueta).length(), total)
        val notif = Descarga57.notificacion(this,
            "Descargando actualización $etiqueta",
            "En segundo plano · $progresoInicial %", progresoInicial)
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(Descarga57.NOTIF_ID, notif,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else startForeground(Descarga57.NOTIF_ID, notif)

        trabajo = alcance.launch {
            var intento = 0
            var ultimoProgreso = -1
            while (intento < 6) {
                intento++
                try {
                    val parcial = Descarga57.parcial(this@ServicioDescarga, etiqueta)
                    var bajados = if (parcial.exists()) parcial.length() else 0L
                    val con = (URL(url).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 15_000; readTimeout = 30_000
                        setRequestProperty("User-Agent", "ALERTAS-DEL-MERCADO")
                        FormatoActualizacionCore.rangoReanudar57(bajados)?.let {
                            setRequestProperty("Range", it) }
                    }
                    try {
                        if (con.responseCode == 416 && total > 0 && bajados >= total) {
                            // Ya estaba completa en el parcial.
                        } else if (con.responseCode == 200) {
                            bajados = 0L // El servidor ignoro Range: desde cero.
                            descargarCuerpo(con, parcial, false, bajados, total) { pct ->
                                if (pct != ultimoProgreso) {
                                    ultimoProgreso = pct
                                    publicar(etiqueta, pct)
                                }
                            }
                        } else if (con.responseCode == 206) {
                            descargarCuerpo(con, parcial, true, bajados, total) { pct ->
                                if (pct != ultimoProgreso) {
                                    ultimoProgreso = pct
                                    publicar(etiqueta, pct)
                                }
                            }
                        } else throw IllegalStateException(
                            "Descarga rechazada (${con.responseCode})")
                    } finally { con.disconnect() }

                    // Verificacion SHA-256 del archivo completo.
                    if (shaEsperado != null) {
                        val sha = sha256(parcial)
                        if (!sha.equals(shaEsperado, true)) {
                            parcial.delete()
                            Descarga57.guardarEstado(this@ServicioDescarga, -1,
                                "SHA-256 NO COINCIDE CON LA RELEASE: NO SE INSTALA.",
                                false)
                            terminar(etiqueta, "Descarga no verificada",
                                "SHA-256 no coincide: no se instala.")
                            return@launch
                        }
                    }
                    val destino = Descarga57.destino(this@ServicioDescarga, etiqueta)
                    if (destino.exists()) destino.delete()
                    if (!parcial.renameTo(destino)) {
                        parcial.copyTo(destino, overwrite = true); parcial.delete()
                    }
                    Descarga57.guardarEstado(this@ServicioDescarga, 100,
                        "DESCARGADA Y VERIFICADA. TOCA INSTALAR PARA CONFIRMAR LA INSTALACION.",
                        false)
                    val instalador = runCatching {
                        val uri = FileProvider.getUriForFile(
                            this@ServicioDescarga,
                            "$packageName.fileprovider", destino)
                        Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(uri,
                                "application/vnd.android.package-archive")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    }.getOrNull()
                    terminar(etiqueta, "Actualización descargada",
                        "Toca para instalar $etiqueta.", instalador)
                    return@launch
                } catch (e: Exception) {
                    if (intento >= 6) {
                        Descarga57.guardarEstado(this@ServicioDescarga,
                            Actualizacion51.progreso.coerceAtLeast(0),
                            "DESCARGA PAUSADA POR RED: SE REANUDA SOLA AL ABRIR LA APP O TOCAR DESCARGAR.",
                            false)
                        terminar(etiqueta, "Descarga pausada",
                            "Se reanuda desde donde iba, sin empezar de cero.")
                        return@launch
                    }
                    delay(3_000L * intento)
                }
            }
        }
        return START_STICKY
    }

    private fun descargarCuerpo(con: HttpURLConnection, parcial: File,
                                anexar: Boolean, yaBajados: Long, total: Long,
                                alProgreso: (Int) -> Unit) {
        var bajados = yaBajados
        con.inputStream.use { entrada ->
            FileOutputStream(parcial, anexar).use { salida ->
                val buf = ByteArray(64 * 1024)
                while (true) {
                    val n = entrada.read(buf); if (n < 0) break
                    salida.write(buf, 0, n); bajados += n
                    alProgreso(FormatoActualizacionCore.progreso57(bajados,
                        if (total > 0) total else con.contentLengthLong + yaBajados))
                }
                salida.flush()
            }
        }
        if (total > 0 && bajados < total)
            throw IllegalStateException("Descarga incompleta: $bajados de $total")
    }

    private fun publicar(etiqueta: String, pct: Int) {
        Descarga57.guardarEstado(this, pct, null, true)
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(Descarga57.NOTIF_ID, Descarga57.notificacion(this,
            "Descargando actualización $etiqueta",
            "En segundo plano · $pct %", pct))
    }

    private fun terminar(etiqueta: String, titulo: String, texto: String,
                         instalador: Intent? = null) {
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(Descarga57.NOTIF_ID, Descarga57.notificacion(
            this, titulo, texto, Actualizacion51.progreso, instalador))
        stopForeground(STOP_FOREGROUND_DETACH)
        stopSelf()
    }

    private fun sha256(archivo: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        archivo.inputStream().use { entrada ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = entrada.read(buf); if (n < 0) break
                digest.update(buf, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    override fun onDestroy() {
        alcance.cancel()
        super.onDestroy()
    }
}
