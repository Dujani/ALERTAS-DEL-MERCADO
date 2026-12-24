// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.alertas

import com.dujani.fenxi.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.trading.*
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Base64
import javax.net.ssl.SSLSocketFactory

/** Fase 98: avisos externos de mercado. Telegram y correo
 *  envían de verdad con los datos que Dujani guarda cifrados
 *  (AES-256-GCM Keystore, BovedaProveedores). WhatsApp, SMS
 *  y llamada cobran por aviso: quedan PRÓXIMAMENTE en rojo
 *  con motivo hasta contratar el servicio, sin fingir envío. */
enum class Canal98(val titulo: String, val pago: Boolean,
                   val motivo: String, val pideDestino: String,
                   val pideExtra: String, val pideSecreto: String) {
    TELEGRAM("Telegram", false, "",
        "CHAT ID DE TELEGRAM", "", "TOKEN DEL BOT (CIFRADO)"),
    CORREO("Correo electrónico", false, "",
        "CORREO DESTINO", "SERVIDOR SMTP:PUERTO|USUARIO",
        "CONTRASEÑA DE APLICACIÓN (CIFRADA)"),
    WHATSAPP("WhatsApp", true,
        "PRÓXIMAMENTE: WhatsApp cobra por conversación con su " +
            "plataforma oficial de negocios; sin contratarla no " +
            "se manda nada ni se arriesga el número",
        "NÚMERO WHATSAPP", "ID DEL NÚMERO DE NEGOCIOS",
        "TOKEN DE META (CIFRADO)"),
    SMS("SMS normal", true,
        "PRÓXIMAMENTE: cada SMS cobra con un servicio de " +
            "mensajes; sin contratarlo no se manda nada",
        "NÚMERO PARA SMS", "CUENTA DEL SERVICIO SMS",
        "CLAVE DEL SERVICIO (CIFRADA)"),
    LLAMADA("Llamada", true,
        "PRÓXIMAMENTE: cada llamada cobra con un servicio de " +
            "llamadas con voz; sin contratarlo no se marca nada",
        "NÚMERO PARA LLAMADA", "CUENTA DEL SERVICIO DE LLAMADAS",
        "CLAVE DEL SERVICIO (CIFRADA)")
}

object AvisosExternos98 {
    private const val PREFS = "avisos_externos_98"
    fun idDestino(c: Canal98) = "aviso98-${c.name.lowercase()}-destino"
    fun idExtra(c: Canal98) = "aviso98-${c.name.lowercase()}-extra"
    fun idSecreto(c: Canal98) = "aviso98-${c.name.lowercase()}-secreto"

    fun activo(ctx: Context, c: Canal98): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("activo-${c.name}", false)
    fun fijarActivo(ctx: Context, c: Canal98, v: Boolean) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean("activo-${c.name}", v).apply()
    }
    fun ultimoResultado(ctx: Context, c: Canal98): String =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("resultado-${c.name}", "") ?: ""
    private fun guardarResultado(ctx: Context, c: Canal98, r: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("resultado-${c.name}", r).apply()
    }

    /** Validación honesta antes de enviar: motivo exacto o null. */
    fun motivoNoEnvia(c: Canal98, destino: String, extra: String,
                      secreto: String): String? = when {
        c.pago -> c.motivo
        destino.isBlank() -> "Falta ${c.pideDestino.lowercase()}"
        secreto.isBlank() -> "Falta ${c.pideSecreto.lowercase()}"
        c == Canal98.CORREO && !destino.contains("@") ->
            "El correo destino no parece un correo"
        c == Canal98.CORREO && extraSmtp(extra) == null ->
            "Escribe servidor:puerto|usuario, por ejemplo " +
                "smtp.gmail.com:465|tu-correo"
        else -> null
    }

    /** "smtp.gmail.com:465|usuario" -> (servidor, puerto, usuario). */
    fun extraSmtp(extra: String): Triple<String, Int, String>? {
        val partes = extra.trim().split("|")
        if (partes.size != 2) return null
        val hostPuerto = partes[0].trim().split(":")
        if (hostPuerto.size != 2) return null
        val puerto = hostPuerto[1].trim().toIntOrNull() ?: return null
        if (hostPuerto[0].isBlank() || partes[1].isBlank()) return null
        return Triple(hostPuerto[0].trim(), puerto, partes[1].trim())
    }

    fun textoAviso(a: AlertaEntity): String {
        val def = ACTIVOS.firstOrNull { it.id == a.assetId }
        val simbolo = def?.simbolo ?: a.assetId.uppercase()
        return "FĒNXĪ · ALERTA $simbolo\n${a.descripcion}\n" +
            "Precio ${formatoPrecio(a.precio, def?.decimales ?: 2)} " +
            "${def?.unidad ?: ""} · 24 h ${formatoVariacion(a.variacion24h)}\n" +
            "Puntuación ${a.puntuacion}/100 · Nivel ${a.nivel}\n" +
            "Fuente ${a.fuente}. Hipótesis con evidencias, no certeza."
    }
    val textoPrueba = "FĒNXĪ · AVISO DE PRUEBA\nSi lees esto, " +
        "este canal quedó conectado para tus alertas de mercado."

    /** Envía por un canal. Devuelve el resultado real, sin fingir. */
    suspend fun enviar(ctx: Context, c: Canal98, texto: String): String =
        withContext(Dispatchers.IO) {
            val destino = BovedaProveedores.leer(ctx, idDestino(c)) ?: ""
            val extra = BovedaProveedores.leer(ctx, idExtra(c)) ?: ""
            val secreto = BovedaProveedores.leer(ctx, idSecreto(c)) ?: ""
            val motivo = motivoNoEnvia(c, destino, extra, secreto)
            val r = if (motivo != null) motivo else try {
                when (c) {
                    Canal98.TELEGRAM -> enviarTelegram(destino, secreto, texto)
                    Canal98.CORREO -> enviarCorreo(destino, extra, secreto, texto)
                    else -> c.motivo
                }
            } catch (e: Exception) {
                "Sin conexión o rechazado: ${e.message ?: e.javaClass.simpleName}"
            }
            guardarResultado(ctx, c, r)
            r
        }

    private fun enviarTelegram(chatId: String, token: String,
                               texto: String): String {
        val con = URL("https://api.telegram.org/bot$token/sendMessage")
            .openConnection() as HttpURLConnection
        con.connectTimeout = 8000; con.readTimeout = 15000
        con.requestMethod = "POST"; con.doOutput = true
        con.setRequestProperty("Content-Type", "application/json")
        con.outputStream.use { it.write(JSONObject()
            .put("chat_id", chatId).put("text", texto)
            .toString().toByteArray(Charsets.UTF_8)) }
        val codigo = con.responseCode
        val cuerpo = (if (codigo in 200..299) con.inputStream
            else con.errorStream)?.bufferedReader()?.readText() ?: ""
        return if (codigo in 200..299) "Enviado por Telegram ✓"
            else "Telegram rechazó ($codigo): ${cuerpo.take(180)}"
    }

    /** SMTP con TLS directo (465) y AUTH LOGIN, sin librerías. */
    private fun enviarCorreo(destino: String, extra: String,
                             clave: String, texto: String): String {
        val (host, puerto, usuario) = extraSmtp(extra)
            ?: return "Falta servidor:puerto|usuario"
        val socket = (SSLSocketFactory.getDefault()
            .createSocket(host, puerto) as javax.net.ssl.SSLSocket)
        socket.soTimeout = 20000
        socket.use { s ->
            val lector = BufferedReader(InputStreamReader(
                s.inputStream, Charsets.UTF_8))
            val escritor = s.outputStream
            fun leer(): String {
                var linea = lector.readLine() ?: return ""
                while (linea.length > 3 && linea[3] == '-') {
                    linea = lector.readLine() ?: break
                }
                return linea
            }
            fun mandar(cmd: String): String {
                escritor.write((cmd + "\r\n").toByteArray(Charsets.UTF_8))
                escritor.flush(); return leer()
            }
            fun ok(r: String) = r.startsWith("2") || r.startsWith("3")
            if (!ok(leer())) return "El servidor de correo no saludó"
            if (!ok(mandar("EHLO fenxi"))) return "EHLO rechazado"
            if (!ok(mandar("AUTH LOGIN"))) return "AUTH LOGIN rechazado"
            val b64 = Base64.getEncoder()
            if (!ok(mandar(b64.encodeToString(
                    usuario.toByteArray(Charsets.UTF_8)))))
                return "Usuario de correo rechazado"
            val rClave = mandar(b64.encodeToString(
                clave.toByteArray(Charsets.UTF_8)))
            if (!rClave.startsWith("235"))
                return "Contraseña de correo rechazada: ${rClave.take(120)}"
            if (!ok(mandar("MAIL FROM:<$usuario>")))
                return "Remitente rechazado"
            if (!ok(mandar("RCPT TO:<$destino>")))
                return "Destino rechazado"
            if (!ok(mandar("DATA"))) return "DATA rechazado"
            val asunto = texto.lineSequence().firstOrNull() ?: "FĒNXĪ"
            val mensaje = "From: FĒNXĪ <$usuario>\r\nTo: <$destino>\r\n" +
                "Subject: =?UTF-8?B?" + b64.encodeToString(
                    asunto.toByteArray(Charsets.UTF_8)) + "?=\r\n" +
                "Content-Type: text/plain; charset=UTF-8\r\n\r\n" +
                texto.replace("\n", "\r\n") + "\r\n.\r\n"
            escritor.write(mensaje.toByteArray(Charsets.UTF_8))
            escritor.flush()
            val rFinal = leer()
            mandar("QUIT")
            return if (rFinal.startsWith("250")) "Enviado por correo ✓"
                else "El servidor no aceptó el correo: ${rFinal.take(120)}"
        }
    }

    /** Al dispararse alertas: aviso a cada canal activo sin pago. */
    suspend fun enviarAlertas(ctx: Context, alertas: List<AlertaEntity>) {
        for (c in Canal98.entries) {
            if (c.pago || !activo(ctx, c)) continue
            for (a in alertas) enviar(ctx, c, textoAviso(a))
        }
    }
}

private fun icono98(c: Canal98): ImageVector = when (c) {
    Canal98.TELEGRAM -> Icons.Filled.Send
    Canal98.CORREO -> Icons.Filled.Email
    Canal98.WHATSAPP -> Icons.Filled.Chat
    Canal98.SMS -> Icons.Filled.Sms
    Canal98.LLAMADA -> Icons.Filled.Call
}

/** Subapartado Avisos externos dentro de Alertas (006). */
@Composable
fun PanelAvisosExternos98() {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    Etiqueta43("AVISOS EXTERNOS", TemaAjustesCore.naranja, 13)
    Text("TELEGRAM Y CORREO MANDAN DE VERDAD CON TUS DATOS " +
        "GUARDADOS CIFRADOS EN EL TELÉFONO. WHATSAPP, SMS Y " +
        "LLAMADA COBRAN POR AVISO Y QUEDAN PRÓXIMAMENTE EN " +
        "ROJO HASTA CONTRATAR EL SERVICIO.",
        color = Suave43, fontSize = 12.sp)
    Canal98.entries.forEach { c ->
        var activo by remember(c) {
            mutableStateOf(AvisosExternos98.activo(ctx, c)) }
        var destino by remember(c) { mutableStateOf(
            BovedaProveedores.leer(ctx, AvisosExternos98.idDestino(c)) ?: "") }
        var extra by remember(c) { mutableStateOf(
            BovedaProveedores.leer(ctx, AvisosExternos98.idExtra(c)) ?: "") }
        var secreto by remember(c) { mutableStateOf(
            BovedaProveedores.leer(ctx, AvisosExternos98.idSecreto(c)) ?: "") }
        var resultado by remember(c) {
            mutableStateOf(AvisosExternos98.ultimoResultado(ctx, c)) }
        var enviando by remember(c) { mutableStateOf(false) }
        // Fase 111: simplificado, formulario plegado.
        var configurar111 by remember(c) { mutableStateOf(false) }
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icono98(c), null, tint = Ambar41,
                    modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(c.titulo.uppercase(), color = Crema42,
                        fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(if (c.pago) "COBRA POR AVISO · SIN CONTRATAR"
                        else "SIN COSTO POR AVISO",
                        color = if (c.pago) Rojo43 else Verde43,
                        fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Interruptor43(activo) {
                    activo = it; AvisosExternos98.fijarActivo(ctx, c, it) }
            }
            if (c.pago) {
                Spacer(Modifier.height(8.dp))
                Proximamente43()
                Text(c.motivo, color = Rojo43, fontSize = 12.sp)
            }
            Chip43(if (configurar111) "OCULTAR CONFIGURACIÓN"
                else "CONFIGURAR",
                modifier = Modifier.fillMaxWidth()) {
                configurar111 = !configurar111 }
            if (configurar111) {
            Spacer(Modifier.height(8.dp))
            Campo52(destino, { destino = it }, c.pideDestino)
            if (c.pideExtra.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Campo52(extra, { extra = it }, c.pideExtra)
            }
            Spacer(Modifier.height(6.dp))
            Campo52(secreto, { secreto = it }, c.pideSecreto, secreto = true)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip43("GUARDAR CIFRADO", modifier = Modifier.weight(1f)) {
                    BovedaProveedores.guardar(ctx,
                        AvisosExternos98.idDestino(c), destino)
                    if (c.pideExtra.isNotEmpty()) BovedaProveedores.guardar(
                        ctx, AvisosExternos98.idExtra(c), extra)
                    BovedaProveedores.guardar(ctx,
                        AvisosExternos98.idSecreto(c), secreto)
                    resultado = "Guardado cifrado en el teléfono ✓"
                }
                Chip43(if (enviando) "ENVIANDO…" else "PROBAR AVISO",
                    modifier = Modifier.weight(1f)) {
                    if (!enviando) {
                        BovedaProveedores.guardar(ctx,
                            AvisosExternos98.idDestino(c), destino)
                        if (c.pideExtra.isNotEmpty())
                            BovedaProveedores.guardar(ctx,
                                AvisosExternos98.idExtra(c), extra)
                        BovedaProveedores.guardar(ctx,
                            AvisosExternos98.idSecreto(c), secreto)
                        enviando = true
                        alcance.launch {
                            resultado = AvisosExternos98.enviar(
                                ctx, c, AvisosExternos98.textoPrueba)
                            enviando = false
                        }
                    }
                }
            }
            if (resultado.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(resultado,
                    color = if (resultado.startsWith("PRÓXIMAMENTE") ||
                        resultado.contains("rechaz")) Rojo43 else Verde43,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            }
        } }
    }
}
