package com.dujani.cryptoalert.ia

import com.dujani.cryptoalert.*
import com.dujani.cryptoalert.R

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
import com.dujani.cryptoalert.graficas.*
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
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.SecureRandom
import org.json.JSONObject

// Fase 78: mismo motor interno de FreeLLMAPI (Node ARM64 +
// server.mjs, MIT) adaptado dentro de esta aplicacion. INICIAR
// lo enciende aqui mismo, sin abrir FreeLLMAPI, en el puerto
// 3002 para no chocar con el 3001 de la otra app. Los modelos
// son los reales que el motor devuelve en /v1/models.
//
// Fase 81: comparacion con FreeLLMAPI Android. Alli el motor
// funciona porque, ademas de encender Node, la app hace la
// AUTENTICACION AUTOMATICA de primer uso (Api.java):
// /api/auth/status -> si needsSetup, crea la cuenta local con
// contrasena aleatoria guardada cifrada (/api/auth/setup);
// si ya esta configurado, /api/auth/login con esas
// credenciales; con el token pide la clave unificada en
// /api/settings/api-key y con ella /v1/models responde.
// Fenixi solo pedia /v1/models sin clave: el motor respondia
// 401 "Invalid API key" y la tarjeta quedaba en
// AUTENTICACION REQUERIDA - 0 MODELOS, con el mensaje rojo
// viejo del codigo 1 sin limpiar. Verificado ejecutando el
// mismo server.mjs: sin clave 401, con el flujo completo
// /v1/models devuelve los modelos reales.
class MotorInterno : Service() {
    companion object {
        const val PUERTO78 = 3002
        const val BASE78 = "http://127.0.0.1:3002"
        @Volatile var estado78 = "DETENIDO"
        @Volatile var ultimoError78 = ""
        @Volatile private var cancelado81 = false
        @Volatile private var claveUnificada81: String? = null
        private val cerrojo81 = Any()
        private const val EMAIL81 = "dujani@example.com"
        private const val ID_EMAIL81 = "motor81-email"
        private const val ID_PASS81 = "motor81-pass"

        fun iniciar78(ctx: Context) {
            cancelado81 = false
            val i = Intent(ctx, MotorInterno::class.java)
            if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i)
            else ctx.startService(i)
        }

        fun detener78(ctx: Context) {
            cancelado81 = true
            claveUnificada81 = null
            ctx.stopService(Intent(ctx, MotorInterno::class.java))
            estado78 = "DETENIDO"
        }

        /** Fase 81: reintento en bucle hasta que conecte, como
         *  pidio Dujani. Cada vuelta enciende el servicio y
         *  espera a que /api/ping responda de verdad; si el
         *  proceso termina (codigo 1 u otro) se vuelve a
         *  encender con espera creciente. Solo se detiene si
         *  el usuario pulsa PAUSAR/DETENER (cancelado81).
         *  Llamar fuera del hilo principal. */
        fun asegurar78(ctx: Context): Boolean {
            if (responde78()) return true
            cancelado81 = false
            var esperaMs = 2_000L
            while (!cancelado81) {
                runCatching { iniciar78(ctx) }
                val limite = System.currentTimeMillis() + 45_000
                while (!cancelado81 &&
                    System.currentTimeMillis() < limite) {
                    if (responde78()) {
                        ultimoError78 = ""
                        return true
                    }
                    Thread.sleep(1000)
                }
                if (responde78()) { ultimoError78 = ""; return true }
                if (cancelado81) break
                Thread.sleep(esperaMs)
                esperaMs = minOf(esperaMs * 2, 15_000L)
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
            val ok = c.responseCode == 200
            c.disconnect(); ok
        } catch (_: Exception) { false }

        // ---- Fase 81: autenticacion automatica, igual que
        // Api.java de FreeLLMAPI Android ----

        fun generarPassword81(): String {
            val mayus = "ABCDEFGHJKLMNPQRSTUVWXYZ"
            val minus = "abcdefghijkmnpqrstuvwxyz"
            val digitos = "23456789"
            val simbolos = "!#\$%&*+-=?"
            val todo = mayus + minus + digitos + simbolos
            val rnd = SecureRandom()
            val chars = CharArray(32)
            chars[0] = mayus[rnd.nextInt(mayus.length)]
            chars[1] = minus[rnd.nextInt(minus.length)]
            chars[2] = digitos[rnd.nextInt(digitos.length)]
            chars[3] = simbolos[rnd.nextInt(simbolos.length)]
            for (i in 4 until 32) chars[i] = todo[rnd.nextInt(todo.length)]
            for (i in 31 downTo 1) {
                val j = rnd.nextInt(i + 1)
                val t = chars[i]; chars[i] = chars[j]; chars[j] = t
            }
            return String(chars)
        }

        fun extraerToken81(cuerpo: String): String? {
            val o = runCatching { JSONObject(cuerpo) }.getOrNull()
                ?: return null
            for (clave in listOf("token", "sessionToken",
                "accessToken", "access_token", "authToken", "jwt")) {
                val v = o.optString(clave, "")
                if (v.isNotBlank()) return v
            }
            for (cont in listOf("data", "auth", "session")) {
                val hijo = o.optJSONObject(cont) ?: continue
                extraerToken81(hijo.toString())?.let { return it }
            }
            return null
        }

        fun extraerApiKey81(cuerpo: String): String? {
            val o = runCatching { JSONObject(cuerpo) }.getOrNull()
                ?: return null
            for (clave in listOf("apiKey", "api_key", "key")) {
                val v = o.optString(clave, "")
                if (v.isNotBlank()) return v
            }
            val data = o.optJSONObject("data")
            val v = data?.optString("apiKey", "").orEmpty()
            return v.takeIf { it.isNotBlank() }
        }

        private data class Resp81(val codigo: Int, val cuerpo: String)

        private fun http81(ruta: String, metodo: String = "GET",
                           cuerpo: String? = null,
                           bearer: String? = null): Resp81 {
            val con = URL(BASE78 + ruta).openConnection()
                as HttpURLConnection
            con.connectTimeout = 5000; con.readTimeout = 15000
            con.requestMethod = metodo
            con.setRequestProperty("Accept", "application/json")
            if (!bearer.isNullOrBlank())
                con.setRequestProperty("Authorization", "Bearer $bearer")
            if (cuerpo != null) {
                con.doOutput = true
                con.setRequestProperty("Content-Type",
                    "application/json; charset=utf-8")
                con.outputStream.use {
                    it.write(cuerpo.toByteArray(Charsets.UTF_8)) }
            }
            val codigo = con.responseCode
            val texto = runCatching {
                (if (codigo in 200..299) con.inputStream
                 else con.errorStream)?.bufferedReader()?.readText()
                    .orEmpty()
            }.getOrDefault("")
            con.disconnect()
            return Resp81(codigo, texto)
        }

        private fun login81(email: String, password: String): String? {
            val r = http81("/api/auth/login", "POST",
                JSONObject().put("email", email)
                    .put("password", password).toString())
            return if (r.codigo in 200..299) extraerToken81(r.cuerpo)
                else null
        }

        /** Token de sesion del motor: crea la cuenta local en el
         *  primer uso (guardando las credenciales cifradas en la
         *  boveda ANTES de crearla, como en FreeLLMAPI) o inicia
         *  sesion con las guardadas. Si el motor ya estaba
         *  configurado pero esta app no tiene credenciales (base
         *  de intentos anteriores), se aparta esa base como
         *  respaldo sin borrarla y se configura de nuevo: sin
         *  eso no habria forma de entrar nunca. */
        private fun sesion81(ctx: Context): String? {
            val estado = http81("/api/auth/status")
            if (estado.codigo !in 200..299) {
                ultimoError78 = "El motor no respondio al estado " +
                    "de autenticacion (HTTP ${estado.codigo})"
                return null
            }
            val needsSetup = runCatching {
                val o = JSONObject(estado.cuerpo)
                o.optBoolean("needsSetup",
                    o.optBoolean("needs_setup", false))
            }.getOrDefault(false)
            if (needsSetup) {
                val password = generarPassword81()
                BovedaProveedores.guardar(ctx, ID_EMAIL81, EMAIL81)
                BovedaProveedores.guardar(ctx, ID_PASS81, password)
                val r = http81("/api/auth/setup", "POST",
                    JSONObject().put("email", EMAIL81)
                        .put("password", password).toString())
                if (r.codigo !in 200..299) {
                    ultimoError78 = "No se pudo crear la cuenta " +
                        "local del motor (HTTP ${r.codigo})"
                    return null
                }
                return extraerToken81(r.cuerpo)
                    ?: login81(EMAIL81, password)
            }
            val email = BovedaProveedores.leer(ctx, ID_EMAIL81)
            val password = BovedaProveedores.leer(ctx, ID_PASS81)
            if (email.isNullOrBlank() || password.isNullOrBlank()) {
                apartarBase81(ctx)
                return if (asegurar78(ctx)) sesion81(ctx) else null
            }
            val token = login81(email, password)
            if (token == null) ultimoError78 =
                "El motor rechazo el inicio de sesion con las " +
                "credenciales guardadas"
            return token
        }

        private fun apartarBase81(ctx: Context) {
            detener78(ctx)
            val datos = File(ctx.filesDir, "motor78/data")
            listOf("freeapi.db", "freeapi.db-wal", "freeapi.db-shm")
                .forEach { nombre ->
                    val f = File(datos, nombre)
                    if (f.exists()) f.renameTo(
                        File(datos, "$nombre.respaldo81"))
                }
            Thread.sleep(1500)
        }

        /** Clave unificada real del motor integrado, con el
         *  flujo completo de FreeLLMAPI: encender en bucle,
         *  autenticarse y pedir /api/settings/api-key. Se
         *  guarda cifrada en la boveda del repositorio para
         *  que inferir/probar la reutilicen. Null si no se
         *  pudo, con la causa real en ultimoError78. */
        fun claveUnificada81(ctx: Context,
                             repoId: String? = null): String? {
            claveUnificada81?.let { return it }
            synchronized(cerrojo81) {
                claveUnificada81?.let { return it }
                if (!asegurar78(ctx)) return null
                val token = sesion81(ctx) ?: return null
                val r = http81("/api/settings/api-key",
                    bearer = token)
                val clave = if (r.codigo in 200..299)
                    extraerApiKey81(r.cuerpo) else null
                if (clave.isNullOrBlank()) {
                    ultimoError78 = "El motor no devolvio la clave " +
                        "unificada (HTTP ${r.codigo})"
                    return null
                }
                claveUnificada81 = clave
                if (!repoId.isNullOrBlank())
                    BovedaProveedores.guardar(ctx, repoId, clave)
                ultimoError78 = ""
                return clave
            }
        }
    }

    @Volatile private var proceso: Process? = null
    @Volatile private var stdinNode: OutputStream? = null
    @Volatile private var detener = false
    private var wakeLock: PowerManager.WakeLock? = null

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
            prefs.edit().putString("clave", clave).commit()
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
            // Copia atomica como en FreeLLMAPI: temporal, sync y
            // renombrar; nunca un server.mjs a medias.
            val salida = File(dir, nombre)
            val temporal = File(dir, "$nombre.tmp")
            assets.open(nombre).use { entrada ->
                FileOutputStream(temporal).use { out ->
                    entrada.copyTo(out); out.fd.sync() }
            }
            if (salida.exists()) salida.delete()
            check(temporal.renameTo(salida)) {
                "No se pudo guardar $nombre" }
            check(salida.length() > 0) { "$nombre quedo vacio" }
        }
        // Fase 81: verificar las 10 nativas como MotorService
        // de FreeLLMAPI; si falta alguna, causa clara.
        val faltan = listOf("libnode_exec.so", "libzfl.so",
            "libcares.so", "libsqlite3.so", "libcryptofl.so",
            "libsslfl.so", "libicui18nfl.so", "libicuucfl.so",
            "libicudatafl.so", "libc++_shared.so")
            .filter { !File(applicationInfo.nativeLibraryDir, it)
                .let { f -> f.isFile && f.length() > 0 } }
        check(faltan.isEmpty()) {
            "Faltan librerias nativas en la APK: " +
                faltan.joinToString() }
        return dir
    }

    private fun supervisar78() {
        try {
            estado78 = "INICIANDO"
            if (responde78()) {
                estado78 = "EN EJECUCION"; ultimoError78 = ""; return
            }
            val dir = preparar78()
            val node = File(applicationInfo.nativeLibraryDir,
                "libnode_exec.so")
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
                "FREEAPI_VERSION" to "0.16.77",
                "SSL_CERT_FILE" to File(dir, "cert.pem").absolutePath,
                "NODE_EXTRA_CA_CERTS" to
                    File(dir, "cert.pem").absolutePath,
                "PATH" to applicationInfo.nativeLibraryDir + ":/system/bin"
            ))
            // WakeLock parcial como en FreeLLMAPI: que Android no
            // duerma el proceso Node con la pantalla apagada.
            runCatching {
                val pm = getSystemService(POWER_SERVICE)
                    as PowerManager
                if (wakeLock == null) wakeLock = pm.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK,
                    "Fenxi:MotorInterno").apply {
                    setReferenceCounted(false) }
                if (wakeLock?.isHeld != true)
                    wakeLock?.acquire(12L * 60 * 60 * 1000)
            }
            val p = pb.start(); proceso = p
            // Mantener stdin abierto y referenciado, como en
            // FreeLLMAPI: un EOF en stdin no debe apagar Node.
            stdinNode = p.outputStream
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
                if (responde78()) {
                    estado78 = "EN EJECUCION"; ultimoError78 = ""; break
                }
                Thread.sleep(1000)
            }
            val codigo = p.waitFor()
            proceso = null
            runCatching { stdinNode?.close() }; stdinNode = null
            estado78 = if (detener) "DETENIDO" else "ERROR"
            if (!detener) ultimoError78 =
                "El motor interno terminó con código $codigo" +
                (salida80.lastOrNull { "error" in it.lowercase() ||
                    "expected" in it.lowercase() ||
                    "failed" in it.lowercase() }
                    ?: salida80.lastOrNull())
                    ?.let { ": $it" }.orEmpty()
        } catch (e: Exception) {
            estado78 = if (detener) "DETENIDO" else "ERROR"
            ultimoError78 = e.message ?: e.javaClass.simpleName
        }
        runCatching { if (wakeLock?.isHeld == true) wakeLock?.release() }
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    override fun onDestroy() {
        detener = true
        runCatching { proceso?.destroy() }
        runCatching { stdinNode?.close() }; stdinNode = null
        runCatching { if (wakeLock?.isHeld == true) wakeLock?.release() }
        estado78 = "DETENIDO"
        super.onDestroy()
    }
}
