package com.dujani.cryptoalert.seguridad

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
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/** Fase 52: Huella/PIN/copia reales en el teléfono.
 *  PIN con PBKDF2+sal, huella del sistema Android y copia
 *  cifrada AES-256-GCM exportable con contraseña del usuario.
 *  Las claves API no se exportan en claro. */
object Seguridad52 {
    private const val PREFS = "seguridad52"
    var bloqueado by mutableStateOf(false)
    var ultimoDesbloqueo: Long = 0L
    var salioEn: Long = 0L

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    fun hayPin(ctx: Context): Boolean = prefs(ctx).contains("pin_hash")
    fun huellaActiva(ctx: Context): Boolean =
        prefs(ctx).getBoolean("huella", false)
    fun bloqueoActivo(ctx: Context): Boolean =
        prefs(ctx).getBoolean("bloqueo", false) && hayPin(ctx)
    fun timeoutMin(ctx: Context): Int = prefs(ctx).getInt("timeout", 5)

    fun guardarPin(ctx: Context, pin: String): Boolean {
        if (pin.length < 4 || !pin.all { it.isDigit() }) return false
        val sal = ByteArray(16).also { SecureRandom().nextBytes(it) }
        prefs(ctx).edit()
            .putString("pin_sal", Base64.encodeToString(sal, Base64.NO_WRAP))
            .putString("pin_hash", Base64.encodeToString(
                derivar(pin, sal), Base64.NO_WRAP))
            .putBoolean("bloqueo", true).apply()
        return true
    }

    fun verificarPin(ctx: Context, pin: String): Boolean {
        val sal = prefs(ctx).getString("pin_sal", null) ?: return false
        val hash = prefs(ctx).getString("pin_hash", null) ?: return false
        val calculado = derivar(pin, Base64.decode(sal, Base64.NO_WRAP))
        return MessageDigest.isEqual(calculado,
            Base64.decode(hash, Base64.NO_WRAP))
    }

    fun borrarPin(ctx: Context) {
        prefs(ctx).edit().remove("pin_hash").remove("pin_sal")
            .putBoolean("bloqueo", false).putBoolean("huella", false).apply()
        bloqueado = false
    }

    fun guardarHuella(ctx: Context, activa: Boolean) =
        prefs(ctx).edit().putBoolean("huella", activa).apply()
    fun guardarBloqueo(ctx: Context, activo: Boolean) =
        prefs(ctx).edit().putBoolean("bloqueo", activo).apply()
    fun guardarTimeout(ctx: Context, minutos: Int) =
        prefs(ctx).edit().putInt("timeout", minutos).apply()

    fun desbloquear() {
        bloqueado = false
        ultimoDesbloqueo = System.currentTimeMillis()
    }
    fun bloquearAhora(ctx: Context) {
        if (bloqueoActivo(ctx)) bloqueado = true
    }
    fun alSalir() { salioEn = System.currentTimeMillis() }
    fun alVolver(ctx: Context) {
        if (!bloqueoActivo(ctx) || salioEn == 0L) return
        val limite = timeoutMin(ctx) * 60_000L
        if (limite == 0L || System.currentTimeMillis() - salioEn >= limite)
            bloqueado = true
    }

    private fun derivar(clave: String, sal: ByteArray): ByteArray {
        val spec = PBEKeySpec(clave.toCharArray(), sal, 120_000, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec).encoded
    }

    fun huellaDisponible(ctx: Context): String {
        val manager = ctx.getSystemService(BiometricManager::class.java)
            ?: return "Sin servicio biométrico"
        val resultado = if (Build.VERSION.SDK_INT >= 30)
            manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL)
        else manager.canAuthenticate()
        return when (resultado) {
            BiometricManager.BIOMETRIC_SUCCESS -> "Disponible"
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> "Sin hardware"
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                "Sin huella registrada en Android"
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                "Hardware no disponible ahora"
            else -> "No disponible (código $resultado)"
        }
    }

    fun pedirHuella(ctx: Context, alOk: () -> Unit, alError: (String) -> Unit) {
        val executor = ctx.mainExecutor
        val prompt = BiometricPrompt.Builder(ctx)
            .setTitle("ALERTAS DEL MERCADO")
            .setSubtitle("Confirma tu huella o credencial del teléfono")
            .apply {
                if (Build.VERSION.SDK_INT >= 30)
                    setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_WEAK or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                else @Suppress("DEPRECATION") setDeviceCredentialAllowed(true)
            }
            .build()
        prompt.authenticate(CancellationSignal(), executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult) { alOk() }
                override fun onAuthenticationError(code: Int, mensaje: CharSequence) {
                    alError(mensaje.toString()) }
                override fun onAuthenticationFailed() {
                    alError("Huella no reconocida") }
            })
    }

    // ---- Copia cifrada exportable ----
    private val prefsExportables = listOf(
        "auto_trading52", "actualizacion51", "push_prefs", PREFS)

    fun exportar(ctx: Context, contrasena: String): String {
        require(contrasena.length >= 8) {
            "La contraseña de copia necesita 8 caracteres o más" }
        val raiz = JSONObject()
        raiz.put("app", "ALERTAS DEL MERCADO"); raiz.put("version", 52)
        raiz.put("creadaEn", System.currentTimeMillis())
        val prefsJson = JSONObject()
        prefsExportables.forEach { nombre ->
            val mapa = ctx.getSharedPreferences(nombre, Context.MODE_PRIVATE).all
            val obj = JSONObject()
            mapa.forEach { (k, v) ->
                obj.put(k, JSONObject().put("tipo", when (v) {
                    is Boolean -> "boolean"; is Int -> "int"; is Long -> "long"
                    is Float -> "float"; else -> "string" })
                    .put("valor", v.toString()))
            }
            prefsJson.put(nombre, obj)
        }
        raiz.put("prefs", prefsJson)
        val datastore = File(ctx.filesDir, "datastore/ajustes.preferences_pb")
        if (datastore.exists()) raiz.put("datastoreAjustes",
            Base64.encodeToString(datastore.readBytes(), Base64.NO_WRAP))
        val sal = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val cifrador = Cipher.getInstance("AES/GCM/NoPadding")
        cifrador.init(Cipher.ENCRYPT_MODE,
            SecretKeySpec(derivar(contrasena, sal), "AES"))
        val cifrado = cifrador.doFinal(raiz.toString().toByteArray(Charsets.UTF_8))
        return JSONObject()
            .put("formato", "alertas-del-mercado-copia-cifrada-v1")
            .put("sal", Base64.encodeToString(sal, Base64.NO_WRAP))
            .put("iv", Base64.encodeToString(cifrador.iv, Base64.NO_WRAP))
            .put("datos", Base64.encodeToString(cifrado, Base64.NO_WRAP))
            .toString(2)
    }

    fun importar(ctx: Context, texto: String, contrasena: String): String {
        val envoltorio = JSONObject(texto)
        require(envoltorio.optString("formato") ==
            "alertas-del-mercado-copia-cifrada-v1") { "Formato no reconocido" }
        val sal = Base64.decode(envoltorio.getString("sal"), Base64.NO_WRAP)
        val iv = Base64.decode(envoltorio.getString("iv"), Base64.NO_WRAP)
        val datos = Base64.decode(envoltorio.getString("datos"), Base64.NO_WRAP)
        val descifrador = Cipher.getInstance("AES/GCM/NoPadding")
        descifrador.init(Cipher.DECRYPT_MODE,
            SecretKeySpec(derivar(contrasena, sal), "AES"),
            GCMParameterSpec(128, iv))
        val raiz = JSONObject(String(descifrador.doFinal(datos), Charsets.UTF_8))
        val prefsJson = raiz.optJSONObject("prefs") ?: JSONObject()
        prefsExportables.forEach { nombre ->
            val obj = prefsJson.optJSONObject(nombre) ?: return@forEach
            val editor = ctx.getSharedPreferences(nombre, Context.MODE_PRIVATE)
                .edit().clear()
            obj.keys().forEach { clave ->
                val entrada = obj.getJSONObject(clave)
                val valor = entrada.optString("valor")
                when (entrada.optString("tipo")) {
                    "boolean" -> editor.putBoolean(clave, valor.toBoolean())
                    "int" -> editor.putInt(clave, valor.toIntOrNull() ?: 0)
                    "long" -> editor.putLong(clave, valor.toLongOrNull() ?: 0L)
                    "float" -> editor.putFloat(clave, valor.toFloatOrNull() ?: 0f)
                    else -> editor.putString(clave, valor)
                }
            }
            editor.apply()
        }
        raiz.optString("datastoreAjustes").takeIf { it.isNotBlank() }?.let {
            val destino = File(ctx.filesDir, "datastore/ajustes.preferences_pb")
            destino.parentFile?.mkdirs()
            destino.writeBytes(Base64.decode(it, Base64.NO_WRAP))
        }
        return "Copia restaurada. Reinicia la app para aplicar todos los ajustes."
    }
}

@Composable
fun PuertaSeguridad52(contenido: @Composable () -> Unit) {
    val ctx = LocalContext.current
    var pin by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        if (Seguridad52.bloqueoActivo(ctx) &&
            Seguridad52.ultimoDesbloqueo == 0L)
            Seguridad52.bloqueado = true
    }
    // Fase 55: huella automatica al abrir la app (y cada vez que
    // se bloquea), sin tocar boton; PIN queda como respaldo.
    var huellaPedida by remember { mutableStateOf(false) }
    LaunchedEffect(Seguridad52.bloqueado) {
        if (Seguridad52.bloqueado && Seguridad52.huellaActiva(ctx) &&
            !huellaPedida) {
            huellaPedida = true
            Seguridad52.pedirHuella(ctx,
                { Seguridad52.desbloquear() },
                { mensaje = it })
        }
        if (!Seguridad52.bloqueado) huellaPedida = false
    }
    if (!Seguridad52.bloqueado) { contenido(); return }
    Cuerpo43 {
        Placa43(Modifier.fillMaxWidth()) { Column(
            horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.Lock, null, tint = Ambar41,
                modifier = Modifier.size(72.dp))
            Text("ALERTAS DEL MERCADO", color = Crema42, fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold)
            Text("INTRODUCE TU PIN O USA TU HUELLA", color = Suave43,
                fontSize = 13.sp)
            Campo52(pin, { pin = it.filter { c -> c.isDigit() }.take(12) },
                "PIN", secreto = true)
            mensaje?.let { Text(it.uppercase(), color = Rojo43,
                fontWeight = FontWeight.Bold) }
            Botones52(listOf(
                "DESBLOQUEAR CON PIN" to {
                    if (Seguridad52.verificarPin(ctx, pin)) {
                        pin = ""; Seguridad52.desbloquear()
                    } else mensaje = "PIN incorrecto" },
                "USAR HUELLA" to {
                    Seguridad52.pedirHuella(ctx,
                        { Seguridad52.desbloquear() },
                        { mensaje = it }) }
            ))
        } }
    }
}

@Composable
fun Seguridad52Panel(nav: Nav43) {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var pinNuevo by remember { mutableStateOf("") }
    var pinConfirmar by remember { mutableStateOf("") }
    var contrasenaCopia by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf<String?>(null) }

    val exportador = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) alcance.launch {
            mensaje = withContext(Dispatchers.IO) {
                runCatching {
                    val texto = Seguridad52.exportar(ctx, contrasenaCopia)
                    ctx.contentResolver.openOutputStream(uri)?.use {
                        it.write(texto.toByteArray(Charsets.UTF_8)) }
                        ?: error("No se pudo abrir el destino")
                    "Copia cifrada exportada"
                }.getOrElse { it.message ?: "Error al exportar" }
            }
        }
    }
    val importador = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) alcance.launch {
            mensaje = withContext(Dispatchers.IO) {
                runCatching {
                    val texto = ctx.contentResolver.openInputStream(uri)
                        ?.bufferedReader()?.readText()
                        ?: error("No se pudo leer la copia")
                    Seguridad52.importar(ctx, texto, contrasenaCopia)
                }.getOrElse { "No se restauró: contraseña o archivo no válidos" }
            }
            tick++
        }
    }

    key(tick) {
    Placa43(Modifier.fillMaxWidth()) { Column(
        horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Filled.Shield, null, tint = Ambar41,
            modifier = Modifier.size(72.dp))
        Text("PROTECCIÓN ACTIVA", color = Crema42, fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold)
        Text("HUELLA · PIN · COPIA CIFRADA · CLAVES KEYSTORE",
            color = Suave43, fontSize = 13.sp)
    } }
    mensaje?.let { Text(it.uppercase(), color = Ambar41,
        fontWeight = FontWeight.Bold, fontSize = 13.sp) }
    Fila43(Icons.Filled.Fingerprint, "Huella digital",
        Seguridad52.huellaDisponible(ctx),
        if (Seguridad52.huellaActiva(ctx)) "ACTIVA" else "DESACTIVADA",
        if (Seguridad52.huellaActiva(ctx)) Verde43 else Ambar41)
    Fila43(Icons.Filled.Pin, "PIN de acceso",
        if (Seguridad52.hayPin(ctx)) "Guardado con PBKDF2 y sal"
        else "Sin PIN todavía",
        if (Seguridad52.hayPin(ctx)) "ACTIVO" else "CREAR",
        if (Seguridad52.hayPin(ctx)) Verde43 else Ambar41)
    Fila43(Icons.Filled.Lock, "Bloqueo automático",
        "Tras ${Seguridad52.timeoutMin(ctx)} min fuera de la app",
        if (Seguridad52.bloqueoActivo(ctx)) "ACTIVO" else "DESACTIVADO",
        if (Seguridad52.bloqueoActivo(ctx)) Verde43 else Ambar41)
    Fila43(Icons.Filled.Key, "Claves API",
        "Cifradas en el teléfono; exchange solo en tu backend", "KEYSTORE", Verde43)
    Fila43(Icons.Filled.Backup, "Copia de seguridad",
        "Exportable cifrada AES-256-GCM con tu contraseña", "LISTA", Verde43)

    Placa43(Modifier.fillMaxWidth()) { Column {
        Text("PIN Y HUELLA", color = Crema42, fontWeight = FontWeight.ExtraBold)
        Campo52(pinNuevo, { pinNuevo = it.filter { c -> c.isDigit() }.take(12) },
            "PIN NUEVO (4-12 DÍGITOS)", secreto = true)
        Campo52(pinConfirmar,
            { pinConfirmar = it.filter { c -> c.isDigit() }.take(12) },
            "CONFIRMA EL PIN", secreto = true)
        Botones52(listOf(
            "GUARDAR PIN" to {
                mensaje = when {
                    pinNuevo != pinConfirmar -> "Los PIN no coinciden"
                    Seguridad52.guardarPin(ctx, pinNuevo) -> {
                        pinNuevo = ""; pinConfirmar = ""; tick++
                        "PIN guardado y bloqueo activado" }
                    else -> "PIN no válido: 4-12 dígitos" } },
            "BORRAR PIN" to { Seguridad52.borrarPin(ctx); tick++
                mensaje = "PIN y bloqueo eliminados" },
            "ACTIVAR HUELLA" to {
                Seguridad52.pedirHuella(ctx, {
                    Seguridad52.guardarHuella(ctx, true); tick++
                    mensaje = "Huella activada" }, { mensaje = it }) },
            "DESACTIVAR HUELLA" to {
                Seguridad52.guardarHuella(ctx, false); tick++ },
            "BLOQUEAR AHORA" to { Seguridad52.bloquearAhora(ctx)
                if (!Seguridad52.bloqueoActivo(ctx))
                    mensaje = "Primero crea un PIN" },
            "PROBAR HUELLA" to { Seguridad52.pedirHuella(ctx,
                { mensaje = "Huella correcta" }, { mensaje = it }) }
        ))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("BLOQUEO AUTOMÁTICO", color = Crema42,
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Interruptor43(Seguridad52.bloqueoActivo(ctx)) { v ->
                if (Seguridad52.hayPin(ctx)) {
                    Seguridad52.guardarBloqueo(ctx, v); tick++
                } else mensaje = "Primero crea un PIN" }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf(0, 1, 5, 15).forEach { min ->
                Chip43(if (min == 0) "AL SALIR" else "$min MIN",
                    elegido = Seguridad52.timeoutMin(ctx) == min,
                    modifier = Modifier.weight(1f)) {
                    Seguridad52.guardarTimeout(ctx, min); tick++ } }
        }
    } }

    Placa43(Modifier.fillMaxWidth()) { Column {
        Text("COPIA DE SEGURIDAD CIFRADA", color = Crema42,
            fontWeight = FontWeight.ExtraBold)
        Text("Incluye ajustes, Auto Trading Paper y seguridad. No incluye " +
            "claves API en claro. Sin tu contraseña no se puede abrir.",
            color = Suave43, fontSize = 12.sp)
        Campo52(contrasenaCopia, { contrasenaCopia = it },
            "CONTRASEÑA DE COPIA (8+)", secreto = true)
        Botones52(listOf(
            "EXPORTAR COPIA" to {
                if (contrasenaCopia.length < 8)
                    mensaje = "Contraseña de copia: 8 caracteres o más"
                else exportador.launch("alertas-del-mercado-copia.json") },
            "IMPORTAR COPIA" to {
                if (contrasenaCopia.length < 8)
                    mensaje = "Escribe la contraseña de la copia"
                else importador.launch(arrayOf("application/json", "*/*")) }
        ))
    } }
    SinDato43("TUS CLAVES NUNCA SALEN DEL TELÉFONO NI SE SUBEN A NINGÚN " +
        "REPOSITORIO. LAS DE EXCHANGE VAN SOLO A TU BACKEND CIFRADAS.")
    Botones52(listOf(
        "AUTO TRADING" to { nav.ir("049") },
        "REVISAR SEGURIDAD" to { nav.ir("036") }
    ))
    }
}
