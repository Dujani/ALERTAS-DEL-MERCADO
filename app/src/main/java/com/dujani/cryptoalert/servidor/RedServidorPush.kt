package com.dujani.cryptoalert.servidor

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
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.trading.*
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.coroutines.resume

/** Token del servidor cifrado con Android Keystore, como la clave IA. */
object BovedaTokenServidor {
    private const val ALIAS = "cryptoalert_servidor_token"
    private const val PREFS = "boveda_servidor"
    private const val CAMPO = "token_cifrado"

    private fun llave(): SecretKey {
        val almacen = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (almacen.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.let {
            return it.secretKey
        }
        val generador = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore"
        )
        generador.init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generador.generateKey()
    }

    fun guardar(context: Context, token: String) {
        val cifrador = Cipher.getInstance("AES/GCM/NoPadding")
        cifrador.init(Cipher.ENCRYPT_MODE, llave())
        val cifrado = cifrador.doFinal(token.toByteArray(Charsets.UTF_8))
        val guardado = Base64.encodeToString(cifrador.iv, Base64.NO_WRAP) +
            ":" + Base64.encodeToString(cifrado, Base64.NO_WRAP)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(CAMPO, guardado).apply()
    }

    fun leer(context: Context): String? {
        val guardado = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(CAMPO, null) ?: return null
        return try {
            val partes = guardado.split(":")
            if (partes.size != 2) return null
            val descifrador = Cipher.getInstance("AES/GCM/NoPadding")
            descifrador.init(
                Cipher.DECRYPT_MODE, llave(),
                GCMParameterSpec(128, Base64.decode(partes[0], Base64.NO_WRAP))
            )
            String(
                descifrador.doFinal(Base64.decode(partes[1], Base64.NO_WRAP)),
                Charsets.UTF_8
            )
        } catch (_: Exception) {
            null
        }
    }

    fun borrar(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(CAMPO).apply()
    }
}

object RedServidor {
    private fun peticion(
        base: String, ruta: String, token: String,
        metodo: String = "GET", cuerpo: String? = null
    ): Pair<String, Long> {
        val inicio = System.currentTimeMillis()
        val con = URL(base.trim().trimEnd('/') + ruta)
            .openConnection() as HttpURLConnection
        con.connectTimeout = 8_000
        con.readTimeout = 20_000
        con.requestMethod = metodo
        con.setRequestProperty("Accept", "application/json")
        con.setRequestProperty(
            "User-Agent",
            "CryptoAlertAI/0.7 (Android; github.com/Dujani/CryptoAlertAI)"
        )
        if (token.isNotBlank()) {
            con.setRequestProperty("Authorization", "Bearer $token")
        }
        try {
            if (cuerpo != null) {
                con.doOutput = true
                con.setRequestProperty("Content-Type", "application/json")
                con.outputStream.use {
                    it.write(cuerpo.toByteArray(Charsets.UTF_8))
                }
            }
            val codigo = con.responseCode
            val texto = (if (codigo in 200..299) con.inputStream
            else con.errorStream)?.bufferedReader()?.readText().orEmpty()
            if (codigo == 401 || codigo == 403) {
                throw IllegalStateException(
                    "El servidor rechazó el token ($codigo). " +
                        "Revisa el token de tu servidor."
                )
            }
            if (codigo !in 200..299) {
                throw IllegalStateException("El servidor respondió $codigo.")
            }
            return texto to (System.currentTimeMillis() - inicio)
        } finally {
            con.disconnect()
        }
    }

    suspend fun estado(base: String, token: String): EstadoServidor =
        withContext(Dispatchers.IO) {
            val (json, ms) = peticion(base, "/v1/estado", token)
            val estado = parseEstadoServidor(
                json, ms, System.currentTimeMillis()
            )
            try {
                parseDiagnosticoServidor(
                    peticion(base, "/v1/diagnostico", token).first, estado
                )
            } catch (_: Exception) {
                estado
            }
        }

    suspend fun sincronizar(
        base: String, token: String, payload: JSONObject
    ): String = withContext(Dispatchers.IO) {
        val (json, _) = peticion(
            base, "/v1/sincronizar", token, "POST", payload.toString()
        )
        val conteos = JSONObject(json).optJSONObject("conteos")
            ?: JSONObject()
        "Sincronizadas ${conteos.optInt("reglas")} reglas y " +
            "${conteos.optInt("seguidos")} activos seguidos."
    }

    suspend fun alertas(base: String, token: String): List<AlertaServidor> =
        withContext(Dispatchers.IO) {
            parseAlertasServidor(peticion(base, "/v1/alertas", token).first)
        }

    suspend fun confirmarAlerta(base: String, token: String, id: String) {
        withContext(Dispatchers.IO) {
            peticion(base, "/v1/alertas/$id/confirmar", token, "POST", "{}")
        }
    }

    suspend fun ejecutarTarea(
        base: String, token: String, nombre: String
    ): String = withContext(Dispatchers.IO) {
        val (json, _) = peticion(
            base, "/v1/tareas/$nombre/ejecutar", token, "POST", "{}"
        )
        val raiz = JSONObject(json)
        if (raiz.optBoolean("ok")) {
            "Tarea ${raiz.optString("nombre")} ejecutada en tu servidor."
        } else {
            "La tarea falló en tu servidor: " +
                raiz.optString("error", "error sin detalle")
        }
    }
}

/**
 * FCM preparado: recepción y registro de token. Sin el
 * google-services.json del proyecto Firebase de Dujani, Firebase no se
 * inicializa y el token no existe; la app lo declara y sigue con
 * WorkManager. Nunca se finge push real sin ese proyecto.
 */
object PushFcm {
    suspend fun tokenActual(): String? = try {
        suspendCancellableCoroutine { cont ->
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { cont.resume(it) }
                .addOnFailureListener { cont.resume(null) }
        }
    } catch (_: Exception) {
        null
    }

    fun guardarTokenLocal(context: Context, token: String) {
        context.getSharedPreferences("push_fcm", Context.MODE_PRIVATE)
            .edit().putString("token", token)
            .putLong("en", System.currentTimeMillis()).apply()
    }

    fun tokenLocal(context: Context): String? =
        context.getSharedPreferences("push_fcm", Context.MODE_PRIVATE)
            .getString("token", null)
}

class ServicioPushFcm : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        PushFcm.guardarTokenLocal(this, token)
    }

    override fun onMessageReceived(mensaje: RemoteMessage) {
        val datos = mensaje.data
        val titulo = mensaje.notification?.title
            ?: datos["titulo"] ?: "Alertas del mercado"
        val cuerpo = mensaje.notification?.body
            ?: datos["detalle"] ?: "Nueva alerta del servidor"
        val nivel = datos["nivel"] ?: "MODERADO"
        val ajustes = try {
            // Preferencias push guardadas por la pantalla de fase 7.
            val prefs = getSharedPreferences("push_prefs", MODE_PRIVATE)
            Triple(
                prefs.getBoolean("criticas", true),
                prefs.getBoolean("silencio", false),
                prefs.getString("prioridades", "CRITICA,ALTA,MEDIA")
                    ?: "CRITICA,ALTA,MEDIA"
            )
        } catch (_: Exception) {
            Triple(true, false, "CRITICA,ALTA,MEDIA")
        }
        val activas = ajustes.third.split(",")
            .mapNotNull { nombre ->
                PrioridadPush.entries.firstOrNull { it.name == nombre.trim() }
            }.toSet()
        if (!debeNotificarPush(
                prioridadDeNivel(nivel), activas, ajustes.second,
                horaLocalMexico(System.currentTimeMillis()), 22, 8,
                ajustes.first
            )
        ) {
            return
        }
        val manager = getSystemService(NotificationManager::class.java)
        val canal = "servidor_push"
        if (manager.getNotificationChannel(canal) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    canal, "Alertas del servidor 24/7",
                    NotificationManager.IMPORTANCE_HIGH
                )
            )
        }
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra(EXTRA_SECCION, Seccion.VIGILANCIA.name)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendiente = PendingIntent.getActivity(
            this, 77_700, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notificacion = NotificationCompat.Builder(this, canal)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(titulo)
            .setContentText(cuerpo)
            .setStyle(NotificationCompat.BigTextStyle().bigText(cuerpo))
            .setContentIntent(pendiente)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(this).notify(
                (System.currentTimeMillis() % 100_000).toInt(), notificacion
            )
        } catch (_: SecurityException) {
            // Sin permiso de notificaciones: queda en la app.
        }
    }
}
