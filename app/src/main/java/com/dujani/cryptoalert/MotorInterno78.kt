package com.dujani.cryptoalert

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.SecureRandom

// Fase 78: mismo motor interno de FreeLLMAPI (Node ARM64 +
// server.mjs, MIT) adaptado dentro de esta aplicacion. INICIAR
// lo enciende aqui mismo, sin abrir FreeLLMAPI, en el puerto
// 3002 para no chocar con el 3001 de la otra app. Los modelos
// son los reales que el motor devuelve en /v1/models.
class MotorInterno78 : Service() {
    companion object {
        const val PUERTO78 = 3002
        const val BASE78 = "http://127.0.0.1:3002"
        @Volatile var estado78 = "DETENIDO"
        @Volatile var ultimoError78 = ""

        fun iniciar78(ctx: Context) {
            val i = Intent(ctx, MotorInterno78::class.java)
            if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i)
            else ctx.startService(i)
        }

        fun detener78(ctx: Context) {
            ctx.stopService(Intent(ctx, MotorInterno78::class.java))
            estado78 = "DETENIDO"
        }

        /** Fase 79: enciende el motor integrado si hace falta y
         *  espera a que responda de verdad. Llamar fuera del hilo
         *  principal. Sin abrir FreeLLMAPI ni buscar el 3001. */
        fun asegurar78(ctx: Context): Boolean {
            if (responde78()) return true
            iniciar78(ctx)
            val limite = System.currentTimeMillis() + 90_000
            while (System.currentTimeMillis() < limite) {
                if (responde78()) return true
                Thread.sleep(1000)
            }
            return responde78()
        }

        /** Fase 80: el servidor exige ENCRYPTION_KEY de 64
         *  caracteres hex (32 bytes). La fase 78 generaba
         *  Base64 de 44 y el motor se cerraba al arrancar:
         *  causa raiz del ERROR 0 modelos en el RedMagic. */
        fun claveHex80(bytes: ByteArray): String =
            bytes.joinToString("") { "%02x".format(it) }

        fun claveValida80(clave: String?): Boolean =
            clave != null && clave.length == 64 &&
                clave.all { it in '0'..'9' || it in 'a'..'f' }

        fun responde78(): Boolean = try {
            val c = URL("$BASE78/api/ping").openConnection()
                as HttpURLConnection
            c.connectTimeout = 1500; c.readTimeout = 1500
            val ok = c.responseCode in 200..499
            c.disconnect(); ok
        } catch (_: Exception) { false }
    }

    @Volatile private var proceso: Process? = null
    @Volatile private var detener = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int,
                                startId: Int): Int {
        val canal = NotificationChannel("motor78", "Motor IA interno",
            NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(canal)
        val notif = Notification.Builder(this, "motor78")
            .setContentTitle("Fēnxī · Motor FreeLLMAPI interno")
            .setContentText("Servidor IA dentro de la aplicación")
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .build()
        if (Build.VERSION.SDK_INT >= 29) startForeground(3002, notif,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        else startForeground(3002, notif)
        if (proceso?.isAlive != true) {
            detener = false
            Thread({ supervisar78() }, "motor78").start()
        }
        return START_NOT_STICKY
    }

    private fun claveCifrado78(): String {
        val prefs = getSharedPreferences("motor78", MODE_PRIVATE)
        var clave = prefs.getString("clave", null)
        if (!claveValida80(clave)) {
            // Clave vieja en Base64: el motor nunca arranco con
            // ella. Se genera hex valida y cualquier base creada
            // a medias se aparta como respaldo, sin borrarla.
            val bytes = ByteArray(32); SecureRandom().nextBytes(bytes)
            clave = claveHex80(bytes)
            prefs.edit().putString("clave", clave).apply()
            val datos = File(filesDir, "motor78/data")
            listOf("freeapi.db", "freeapi.db-wal", "freeapi.db-shm")
                .forEach { nombre ->
                    val f = File(datos, nombre)
                    if (f.exists()) f.renameTo(
                        File(datos, "$nombre.respaldo80"))
                }
        }
        return clave!!
    }

    private fun preparar78(): File {
        val dir = File(filesDir, "motor78")
        File(dir, "data").mkdirs()
        File(cacheDir, "motor78-tmp").mkdirs()
        for (nombre in listOf("server.mjs", "cert.pem")) {
            val salida = File(dir, nombre)
            assets.open(nombre).use { entrada ->
                FileOutputStream(salida).use { entrada.copyTo(it) }
            }
        }
        return dir
    }

    private fun supervisar78() {
        try {
            estado78 = "INICIANDO"
            if (responde78()) { estado78 = "EN EJECUCION"; return }
            val dir = preparar78()
            val node = File(applicationInfo.nativeLibraryDir,
                "libnode_exec.so")
            if (!node.isFile) throw IllegalStateException(
                "Falta libnode_exec.so en la APK")
            val pb = ProcessBuilder(node.absolutePath,
                File(dir, "server.mjs").absolutePath)
            pb.directory(dir); pb.redirectErrorStream(true)
            pb.environment().putAll(mapOf(
                "LD_LIBRARY_PATH" to applicationInfo.nativeLibraryDir,
                "HOME" to dir.absolutePath,
                "TMPDIR" to File(cacheDir, "motor78-tmp").absolutePath,
                "HOST" to "127.0.0.1",
                "PORT" to PUERTO78.toString(),
                "NODE_ENV" to "production",
                "ENCRYPTION_KEY" to claveCifrado78(),
                "FREEAPI_DB_PATH" to
                    File(dir, "data/freeapi.db").absolutePath,
                "FREEAPI_ENV_PATH" to File(dir, "no.env").absolutePath,
                "IMAGE_NORMALIZE" to "off",
                "SSL_CERT_FILE" to File(dir, "cert.pem").absolutePath,
                "NODE_EXTRA_CA_CERTS" to
                    File(dir, "cert.pem").absolutePath,
                "PATH" to applicationInfo.nativeLibraryDir + ":/system/bin"
            ))
            val p = pb.start(); proceso = p
            val salida80 = java.util.Collections.synchronizedList(
                mutableListOf<String>())
            Thread {
                runCatching {
                    p.inputStream.bufferedReader().forEachLine { linea ->
                        if (linea.isNotBlank()) {
                            salida80.add(linea.take(200))
                            while (salida80.size > 8) salida80.removeAt(0)
                        }
                    }
                }
            }.start()
            // Espera a que responda de verdad antes de declarar activo.
            val limite = System.currentTimeMillis() + 90_000
            while (System.currentTimeMillis() < limite && p.isAlive) {
                if (responde78()) { estado78 = "EN EJECUCION"; break }
                Thread.sleep(1000)
            }
            val codigo = p.waitFor()
            proceso = null
            estado78 = if (detener) "DETENIDO" else "ERROR"
            if (!detener) ultimoError78 =
                "El motor interno terminó con código $codigo" +
                salida80.lastOrNull { "error" in it.lowercase() ||
                    "expected" in it.lowercase() }
                    ?.let { ": $it" }.orEmpty()
        } catch (e: Exception) {
            estado78 = if (detener) "DETENIDO" else "ERROR"
            ultimoError78 = e.message ?: e.javaClass.simpleName
        }
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    override fun onDestroy() {
        detener = true
        runCatching { proceso?.destroy() }
        estado78 = "DETENIDO"
        super.onDestroy()
    }
}
