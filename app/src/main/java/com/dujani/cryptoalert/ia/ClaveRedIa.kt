package com.dujani.cryptoalert.ia

import com.dujani.cryptoalert.*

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
import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// ---------- Fase 6: clave cifrada y red de proveedores ----------
// La clave del usuario se cifra con AES-256-GCM y una llave que vive en
// Android Keystore (nunca sale del dispositivo). En disco solo queda el
// texto cifrado. La clave nunca va en código, repositorio ni logs, y en
// pantalla solo se muestra enmascarada.

object BovedaClaveIA {
    private const val ALIAS = "cryptoalert_ia_clave"
    private const val PREFS = "boveda_ia"
    private const val CAMPO = "clave_cifrada"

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

    fun guardar(context: Context, clave: String) {
        val cifrador = Cipher.getInstance("AES/GCM/NoPadding")
        cifrador.init(Cipher.ENCRYPT_MODE, llave())
        val cifrado = cifrador.doFinal(clave.toByteArray(Charsets.UTF_8))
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

    fun hayClave(context: Context): Boolean = leer(context) != null
}

object RedIA {

    private fun post(
        url: String, cuerpo: String, cabeceras: Map<String, String>
    ): String {
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 10_000
        con.readTimeout = 60_000
        con.requestMethod = "POST"
        con.doOutput = true
        con.setRequestProperty("Content-Type", "application/json")
        con.setRequestProperty(
            "User-Agent",
            "CryptoAlertAI/0.6 (Android; github.com/Dujani/CryptoAlertAI)"
        )
        cabeceras.forEach { (k, v) -> con.setRequestProperty(k, v) }
        try {
            con.outputStream.use { it.write(cuerpo.toByteArray(Charsets.UTF_8)) }
            val codigo = con.responseCode
            val texto = (if (codigo in 200..299) con.inputStream
            else con.errorStream)?.bufferedReader()?.readText().orEmpty()
            if (codigo !in 200..299) {
                // El cuerpo de error puede traer el mensaje del proveedor;
                // nunca contiene la clave (va en cabecera).
                val detalle = try {
                    org.json.JSONObject(texto).optJSONObject("error")
                        ?.optString("message")?.takeIf { it.isNotBlank() }
                } catch (_: Exception) {
                    null
                }
                throw IllegalStateException(
                    "El proveedor respondió $codigo" +
                        (detalle?.let { ": $it" } ?: ".")
                )
            }
            return texto
        } finally {
            con.disconnect()
        }
    }

    /**
     * Llama al proveedor elegido con la clave del usuario. La clave solo
     * viaja en la cabecera de autenticación hacia ese destino exacto.
     */
    suspend fun analizarOnline(
        proveedor: ProveedorIA, modelo: String, endpointCompatible: String,
        clave: String, prompt: String
    ): RespuestaIA = withContext(Dispatchers.IO) {
        when (proveedor) {
            ProveedorIA.OPENAI -> parseRespuestaOpenAI(
                post(
                    proveedor.endpoint, cuerpoOpenAI(modelo, prompt),
                    mapOf("Authorization" to "Bearer $clave")
                )
            )
            ProveedorIA.ANTHROPIC -> parseRespuestaAnthropic(
                post(
                    proveedor.endpoint, cuerpoAnthropic(modelo, prompt),
                    mapOf(
                        "x-api-key" to clave,
                        "anthropic-version" to "2023-06-01"
                    )
                )
            )
            ProveedorIA.GEMINI -> parseRespuestaGemini(
                post(
                    "${proveedor.endpoint}/$modelo:generateContent",
                    cuerpoGemini(prompt),
                    mapOf("x-goog-api-key" to clave)
                )
            )
            ProveedorIA.COMPATIBLE -> parseRespuestaOpenAI(
                post(
                    endpointCompatible, cuerpoOpenAI(modelo, prompt),
                    if (clave.isBlank()) emptyMap()
                    else mapOf("Authorization" to "Bearer $clave")
                )
            )
        }
    }

    /** Servidor propio Casa/Rentado: endpoint compatible con OpenAI. */
    suspend fun analizarNube(
        endpoint: String, modelo: String, clave: String, prompt: String
    ): RespuestaIA = withContext(Dispatchers.IO) {
        parseRespuestaOpenAI(
            post(
                endpoint, cuerpoOpenAI(modelo, prompt),
                if (clave.isBlank()) emptyMap()
                else mapOf("Authorization" to "Bearer $clave")
            )
        )
    }
}
