// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.alertas

import com.dujani.fenxi.diseno.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/** Fase 102: redes sociales como alerta temprana.
 *  Telegram (vista publica de canales oficiales) y YouTube
 *  (RSS oficial del canal) responden sin clave, verificado.
 *  Reddit se intenta por RSS publico; si bloquea (403) se
 *  declara. X y Discord no dan acceso gratuito sin clave o
 *  bot: PRÓXIMAMENTE rojo con motivo, sin fingir. Todo aviso
 *  de red va NO VERIFICADA hasta confirmar en pagina oficial. */
object Redes102 {
    data class Aviso(val red: String, val titulo: String,
        val tipo: String)

    val palabras = listOf(
        "HAKEO O SEGURIDAD" to listOf("hack", "exploit", "breach",
            "stolen", "security incident", "vulnerability"),
        "PAUSA O RETIROS" to listOf("pause", "paused", "suspend",
            "withdrawal", "maintenance", "halt"),
        "DESBLOQUEO DE TOKENS" to listOf("unlock", "vesting",
            "token release", "cliff"),
        "FINANCIAMIENTO" to listOf("funding rate", "financing"),
        "LIQUIDACIONES" to listOf("liquidation", "liquidated"))

    fun clasificar(texto: String): String {
        val t = texto.lowercase()
        return palabras.firstOrNull { (_, ps) ->
            ps.any { it in t } }?.first ?: "AVISO DE RED"
    }

    fun limpiar(html: String): String = html
        .replace(Regex("<[^>]+>"), " ")
        .replace("&amp;", "&").replace("&#036;", "$")
        .replace("&quot;", "\"").replace("&#39;", "'")
        .replace(Regex("\\s+"), " ").trim()

    fun parseTelegram(html: String, canal: String): List<Aviso> =
        Regex("tgme_widget_message_text[^\"]*\"[^>]*>(.*?)</div>",
            RegexOption.DOT_MATCHES_ALL).findAll(html)
            .map { limpiar(it.groupValues[1]) }
            .filter { it.length > 15 }.toList().takeLast(5)
            .map { Aviso("TELEGRAM · $canal", it.take(220),
                clasificar(it)) }

    fun parseAtom(xml: String, red: String): List<Aviso> =
        Regex("<entry>(.*?)</entry>", RegexOption.DOT_MATCHES_ALL)
            .findAll(xml).mapNotNull { e ->
                Regex("<title>(.*?)</title>",
                    RegexOption.DOT_MATCHES_ALL)
                    .find(e.groupValues[1])?.groupValues?.get(1)
            }.map { limpiar(it) }.filter { it.isNotBlank() }
            .take(5).map { Aviso(red, it.take(220), clasificar(it)) }
            .toList()

    private fun bajar(url: String): Pair<Int, String> {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 12000; c.readTimeout = 12000
        c.setRequestProperty("User-Agent", "Mozilla/5.0 FENXI")
        val codigo = c.responseCode
        val cuerpo = runCatching {
            (if (codigo in 200..299) c.inputStream
             else c.errorStream)?.bufferedReader()
                ?.readText().orEmpty() }.getOrDefault("")
        c.disconnect()
        return codigo to cuerpo
    }

    /** Busca de verdad en cada red; devuelve avisos y estado
     *  real por red (codigo o motivo), sin inventar. */
    fun buscar(): Pair<List<Aviso>, List<String>> {
        val avisos = mutableListOf<Aviso>()
        val estados = mutableListOf<String>()
        // Telegram: canales oficiales, vista publica sin clave.
        listOf("binance_announcements").forEach { canal ->
            runCatching { bajar("https://t.me/s/$canal") }
                .onSuccess { (cod, cuerpo) ->
                    if (cod == 200) {
                        val a = parseTelegram(cuerpo, canal.uppercase())
                        avisos += a
                        estados += "TELEGRAM $canal · OPERATIVO · " +
                            a.size + " AVISOS"
                    } else estados += "TELEGRAM $canal · HTTP $cod"
                }.onFailure {
                    estados += "TELEGRAM $canal · SIN CONEXIÓN" }
        }
        // YouTube: RSS oficial del canal, sin clave.
        runCatching { bajar("https://www.youtube.com/feeds/" +
            "videos.xml?channel_id=UCqK_GSMbpiV8spgD3ZGloSw") }
            .onSuccess { (cod, cuerpo) ->
                if (cod == 200) {
                    val a = parseAtom(cuerpo, "YOUTUBE · COIN BUREAU")
                    avisos += a
                    estados += "YOUTUBE · OPERATIVO · " + a.size +
                        " AVISOS"
                } else estados += "YOUTUBE · HTTP $cod"
            }.onFailure { estados += "YOUTUBE · SIN CONEXIÓN" }
        // Reddit: RSS publico; suele bloquear sin clave (403).
        runCatching { bajar(
            "https://www.reddit.com/r/CryptoCurrency/new/.rss") }
            .onSuccess { (cod, cuerpo) ->
                if (cod == 200) {
                    val a = parseAtom(cuerpo, "REDDIT · r/CryptoCurrency")
                    avisos += a
                    estados += "REDDIT · OPERATIVO · " + a.size +
                        " AVISOS"
                } else estados += "REDDIT · BLOQUEADO HTTP $cod " +
                    "SIN CLAVE, SE DECLARA SIN FINGIR"
            }.onFailure { estados += "REDDIT · SIN CONEXIÓN" }
        // X y Discord: sin acceso gratuito real.
        estados += "X · PRÓXIMAMENTE · SU API ES DE PAGO Y " +
            "SIN CLAVE NO SE LEE, SIN FINGIR"
        estados += "DISCORD · PRÓXIMAMENTE · EXIGE BOT Y TOKEN " +
            "DEL SERVIDOR, SIN FINGIR"
        // Primero los de tipo critico, luego el resto.
        val orden = avisos.sortedBy {
            if (it.tipo == "AVISO DE RED") 1 else 0 }
        return orden to estados
    }
}

@Composable
fun PanelRedes102() {
    var buscando by remember { mutableStateOf(false) }
    var avisos by remember { mutableStateOf<List<Redes102.Aviso>>(
        emptyList()) }
    var estados by remember { mutableStateOf<List<String>>(
        emptyList()) }
    val alcance = rememberCoroutineScope()
    Etiqueta43("REDES SOCIALES · ALERTA TEMPRANA", Ambar41, 13)
    Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("X, REDDIT, TELEGRAM, DISCORD Y YOUTUBE COMO " +
            "AVISO TEMPRANO DE HACKEO, PAUSA, DESBLOQUEO, " +
            "FINANCIAMIENTO Y LIQUIDACIONES. TODO AVISO DE RED " +
            "VA NO VERIFICADA HASTA CONFIRMAR EN LA PÁGINA " +
            "OFICIAL; SIN ACCESO REAL, PRÓXIMAMENTE EN ROJO " +
            "CON EL MOTIVO.", color = Suave43, fontSize = 12.sp)
        Chip43(if (buscando) "BUSCANDO EN REDES…"
            else "BUSCAR AHORA EN REDES",
            modifier = Modifier.fillMaxWidth()) {
            if (!buscando) {
                buscando = true
                alcance.launch {
                    val (a, e) = withContext(Dispatchers.IO) {
                        Redes102.buscar() }
                    avisos = a; estados = e; buscando = false
                }
            }
        }
        estados.forEach { e ->
            Text(e, color = if (e.contains("PRÓXIMAMENTE") ||
                e.contains("BLOQUEADO")) Rojo43 else Verde43,
                fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        avisos.forEach { a ->
            Text(a.tipo + " · " + a.red + " · NO VERIFICADA",
                color = Ambar41, fontSize = 11.sp,
                fontWeight = FontWeight.Bold)
            Text(a.titulo, color = Crema42, fontSize = 12.sp)
        }
        if (estados.isNotEmpty() && avisos.isEmpty())
            Text("SIN AVISOS DE RED EN ESTA BÚSQUEDA.",
                color = Suave43, fontSize = 11.sp)
    } }
}
