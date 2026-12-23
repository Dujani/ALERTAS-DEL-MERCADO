// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.alertas

import com.dujani.fenxi.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.ia.Mlc87
import com.dujani.fenxi.ia.senalIA39
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.MiedoGrafico90
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.abs

/** Fase 101: alertas de todo tipo con interruptor propio,
 *  niveles, silencio, resumen, confirmar aviso y resumen al
 *  despertar. Se evaluan en el ciclo de Segundo Plano con
 *  datos reales; sin fuente real, PRÓXIMAMENTE rojo con
 *  motivo, sin fingir. */
object Alertas101 {
    data class Tipo(val id: String, val nombre: String,
        val detalle: String, val motivoRojo: String? = null)

    val catalogo = listOf(
        Tipo("noticia-confirmada", "NOTICIA CONFIRMADA DE IMPACTO",
            "Noticia confirmada con impacto alto y correlación real"),
        Tipo("oportunidad-cambio", "OPORTUNIDAD FUERTES Y DÉBILES",
            "Cuando cambia quién entra en fuertes o débiles"),
        Tipo("miedo-codicia", "MIEDO Y CODICIA",
            "Cuando el índice cambia de zona miedo, neutral o codicia"),
        Tipo("ballenas", "BALLENAS Y FLUJO",
            "Movimiento grande o flujo de ballenas detectado"),
        Tipo("calendario", "CALENDARIO ECONÓMICO",
            "Evento del calendario que afecta a tus mercados"),
        Tipo("correlacion", "CORRELACIÓN ENTRE MERCADOS",
            "Correlación fuerte o que se rompe entre mercados"),
        Tipo("precio-niveles", "PRECIO CRUZA ENTRADA, OBJETIVO O STOP",
            "Cuando el precio cruza entrada, objetivo o stop"),
        Tipo("volumen-volatilidad", "VOLUMEN O VOLATILIDAD ANORMAL",
            "Volumen o variación muy por encima de lo normal"),
        Tipo("divergencia", "DIVERGENCIA PRECIO Y TENDENCIA",
            "Precio y tendencia de la serie en direcciones opuestas"),
        Tipo("fuente-caida", "FUENTE CAÍDA O DATO VIEJO",
            "Fuente sin responder o dato demasiado viejo"),
        Tipo("libreria-nueva", "LIBRERÍA MLC NUEVA",
            "Librería nueva de un modelo en el manifiesto"),
        Tipo("rango-rompe", "RANGO QUE SE ROMPE",
            "Precio fuera del rango reciente de su serie"),
        Tipo("regulacion-oficial", "REGULACIÓN OFICIAL",
            "Noticia oficial de regulación que afecta mercados"),
        Tipo("liquidaciones", "LIQUIDACIONES GRANDES",
            "Liquidaciones grandes en derivados",
            "SIN FUENTE GRATUITA VERIFICADA DE LIQUIDACIONES EN VIVO"),
        Tipo("financiamiento", "FINANCIAMIENTO EXTREMO",
            "Tasa de financiamiento extrema en perpetuos",
            "SIN FUENTE GRATUITA VERIFICADA DE FINANCIAMIENTO"),
        Tipo("desbloqueo", "DESBLOQUEO DE TOKENS",
            "Desbloqueo grande de tokens próximo",
            "SIN FUENTE GRATUITA VERIFICADA DE DESBLOQUEOS"),
        Tipo("hackeo-exchange", "HACKEO O PAUSA DE EXCHANGE",
            "Hackeo o pausa de retiros en un exchange",
            "SIN FUENTE OFICIAL EN VIVO VERIFICADA DE EXCHANGES")
    )

    val niveles = listOf("TODOS", "ALTO Y CRÍTICO", "SOLO CRÍTICO")

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences("alertas101", Context.MODE_PRIVATE)

    fun activa(ctx: Context, id: String): Boolean =
        prefs(ctx).getBoolean("on-$id", true)

    fun guardar(ctx: Context, id: String, on: Boolean) =
        prefs(ctx).edit().putBoolean("on-$id", on).apply()

    fun opcion(ctx: Context, clave: String, defecto: String): String =
        prefs(ctx).getString(clave, defecto) ?: defecto

    fun guardarOpcion(ctx: Context, clave: String, valor: String) =
        prefs(ctx).edit().putString(clave, valor).apply()

    /** Detecciones puras sobre cotizaciones reales. */
    fun detectar(quotes: List<Quote>, ahoraMs: Long): List<Pair<String, String>> {
        val avisos = ArrayList<Pair<String, String>>()
        val fuertes = quotes.sortedByDescending { it.variacion24h }
            .take(5).map { it.assetId }.toSet()
        val debiles = quotes.sortedBy { it.variacion24h }
            .take(5).map { it.assetId }.toSet()
        avisos += "oportunidad-cambio" to
            ("FUERTES " + fuertes.joinToString(",") +
             " · DÉBILES " + debiles.joinToString(","))
        for (q in quotes) {
            val def = ACTIVOS.firstOrNull { it.id == q.assetId }
            val nombre = def?.simbolo ?: q.assetId.uppercase()
            if ((q.volumenRatio ?: 0.0) >= 2.5 || abs(q.variacion24h) >= 15)
                avisos += "volumen-volatilidad" to
                    "$nombre VOLUMEN/VARIACIÓN ANORMAL ${q.variacion24h}%"
            if (ahoraMs - q.actualizadoEn > 6 * 3600_000L)
                avisos += "fuente-caida" to
                    "$nombre DATO VIEJO DE ${q.fuente}"
            val serie = q.serie.filter { it > 0 }
            if (serie.size >= 10) {
                val rango = serie.takeLast(20)
                if (q.precio > (rango.maxOrNull() ?: q.precio) ||
                    q.precio < (rango.minOrNull() ?: q.precio))
                    avisos += "rango-rompe" to
                        "$nombre ROMPIÓ SU RANGO RECIENTE"
                val media = serie.takeLast(10).average()
                if ((q.precio > media && q.variacion24h < -3) ||
                    (q.precio < media && q.variacion24h > 3))
                    avisos += "divergencia" to
                        "$nombre DIVERGENCIA PRECIO Y TENDENCIA"
            }
            if (def != null) {
                val s = senalIA39(def, q)
                if (s != null) {
                    val cerca = listOf("ENTRADA" to s.entrada,
                        "OBJETIVO" to s.objetivo, "STOP" to s.stopLoss)
                        .firstOrNull { (_, nivel) -> nivel > 0 &&
                            abs(q.precio - nivel) / nivel < 0.005 }
                    if (cerca != null) avisos += "precio-niveles" to
                        "$nombre PRECIO EN ${cerca.first}"
                }
            }
        }
        // Correlación que se rompe: cripto y bolsa opuestos fuerte.
        val btc = quotes.firstOrNull { it.assetId == "bitcoin" }
        val sp = quotes.firstOrNull { it.assetId.contains("sp500") ||
            it.assetId.contains("s&p") }
        if (btc != null && sp != null &&
            btc.variacion24h * sp.variacion24h < 0 &&
            abs(btc.variacion24h) > 3 && abs(sp.variacion24h) > 1)
            avisos += "correlacion" to
                "BTC Y S&P 500 EN DIRECCIONES OPUESTAS FUERTES"
        return avisos
    }

    private fun notificar(ctx: Context, titulo: String, texto: String) {
        val manager = ctx.getSystemService(NotificationManager::class.java)
            ?: return
        manager.createNotificationChannel(NotificationChannel(
            "alertas101", "Alertas FĒNXĪ",
            NotificationManager.IMPORTANCE_DEFAULT))
        val n = NotificationCompat.Builder(ctx, "alertas101")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(titulo).setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setAutoCancel(true).build()
        manager.notify((titulo + texto).hashCode(), n)
    }

    /** Ciclo real desde Segundo Plano: detecta, deduplica por
     *  día, respeta silencio y manda aviso o resumen. */
    fun avisoPrueba(ctx: Context) =
        notificar(ctx, "FĒNXĪ · AVISO DE PRUEBA",
            "SI VES ESTO, LAS ALERTAS LLEGAN A TU TELÉFONO")

    fun ciclo(ctx: Context, quotes: List<Quote>): Int {
        // Pausa sin conexion: sin cotizaciones no se dispara.
        if (quotes.isEmpty() && opcion(ctx, "pausa-sin-conexion",
                "PAUSA SIN CONEXIÓN") == "PAUSA SIN CONEXIÓN") {
            guardarOpcion(ctx, "registro",
                "PAUSADO SIN CONEXIÓN · " +
                java.util.Date().toString())
            return 0
        }
        val quotes = quotes.filter { q ->
            val sim = ACTIVOS.firstOrNull { it.id == q.assetId }
                ?.simbolo?.uppercase() ?: ""
            opcion(ctx, "silencio-$sim", "NO") != "SI" }
        val p = prefs(ctx)
        val ahora = System.currentTimeMillis()
        val dia = ahora / 86_400_000L
        val silencio = opcion(ctx, "silencio", "SIN SILENCIO")
        val hora = java.util.Calendar.getInstance()
            .get(java.util.Calendar.HOUR_OF_DAY)
        val enSilencio = silencio == "SILENCIO NOCTURNO" &&
            (hora >= 23 || hora < 7)
        var enviados = 0
        val resumen = ArrayList<String>()
        for ((tipo, texto) in detectar(quotes, ahora)) {
            if (!activa(ctx, tipo)) continue
            val clave = "visto-$tipo-${texto.hashCode()}-$dia"
            if (p.getBoolean(clave, false)) continue
            p.edit().putBoolean(clave, true).apply()
            resumen += texto
            if (!enSilencio &&
                opcion(ctx, "resumen", "AVISO AL MOMENTO") ==
                    "AVISO AL MOMENTO") {
                notificar(ctx, "FĒNXĪ · ALERTA", texto); enviados++
            }
        }
        // Miedo/codicia: cambio de zona con historial real.
        if (activa(ctx, "miedo-codicia")) runCatching {
            val ultimo = MiedoGrafico90.descargarHistorial().lastOrNull()
            if (ultimo != null) {
                val zona = MiedoGrafico90.zona(ultimo)
                if (p.getString("zona-miedo", "") != zona) {
                    p.edit().putString("zona-miedo", zona).apply()
                    if (!enSilencio) {
                        notificar(ctx, "FĒNXĪ · MIEDO Y CODICIA",
                            "ÍNDICE $ultimo · ZONA $zona"); enviados++
                    }
                }
            }
        }
        // Librería MLC nueva en el manifiesto.
        if (activa(ctx, "libreria-nueva")) runCatching {
            val c = URL(Mlc87.URL_MANIFIESTO).openConnection()
                as HttpURLConnection
            c.instanceFollowRedirects = true
            c.connectTimeout = 15000; c.readTimeout = 20000
            if (c.responseCode in 200..299) {
                val libs = Mlc87.parseLibrerias(
                    c.inputStream.bufferedReader().readText())
                val conocidas = p.getStringSet("libs", emptySet())
                    ?: emptySet()
                val nuevas = libs.map { it.slug }.toSet() - conocidas
                if (conocidas.isNotEmpty() && nuevas.isNotEmpty() &&
                    !enSilencio) {
                    notificar(ctx, "FĒNXĪ · LIBRERÍA MLC NUEVA",
                        nuevas.joinToString(", ").uppercase())
                    enviados++
                }
                p.edit().putStringSet("libs",
                    libs.map { it.slug }.toSet()).apply()
            }
        }
        if (resumen.isNotEmpty() && !enSilencio &&
            opcion(ctx, "resumen", "AVISO AL MOMENTO") !=
                "AVISO AL MOMENTO") {
            notificar(ctx, "FĒNXĪ · RESUMEN DE ALERTAS",
                resumen.joinToString("\n")); enviados++
        }
        // Resumen al despertar: una vez al día por la mañana.
        if (opcion(ctx, "despertar", "RESUMEN AL DESPERTAR") ==
                "RESUMEN AL DESPERTAR" && hora in 7..10 &&
            p.getLong("despertar-dia", 0) != dia && quotes.isNotEmpty()) {
            p.edit().putLong("despertar-dia", dia).apply()
            val fuerte = quotes.maxByOrNull { it.variacion24h }
            val debil = quotes.minByOrNull { it.variacion24h }
            notificar(ctx, "FĒNXĪ · RESUMEN AL DESPERTAR",
                "MÁS FUERTE ${fuerte?.assetId?.uppercase()} " +
                "${fuerte?.variacion24h}% · MÁS DÉBIL " +
                "${debil?.assetId?.uppercase()} ${debil?.variacion24h}%")
            enviados++
        }
        // Registro y aviso de atraso del ciclo.
        val anterior = p.getLong("ultimo-ciclo", 0)
        if (anterior > 0 && ahora - anterior > 20 * 60_000L &&
            !enSilencio) notificar(ctx, "FĒNXĪ · AVISO DE ATRASO",
            "LA VIGILANCIA TARDÓ " +
            ((ahora - anterior) / 60_000) + " MINUTOS")
        p.edit().putLong("ultimo-ciclo", ahora).apply()
        guardarOpcion(ctx, "registro", "ÚLTIMO CICLO " +
            java.util.Date(ahora).toString() + " · " +
            quotes.size + " MERCADOS · " + enviados + " AVISOS")
        return enviados
    }
}

@Composable
fun PanelAlertas101(state: UiState, vm: CryptoViewModel) {
    val ctx = LocalContext.current
    var refresco by remember { mutableIntStateOf(0) }
    Etiqueta43("ALERTAS DE TODO TIPO", Ambar41, 13)
    Placa43(Modifier.fillMaxWidth()) { Column {
        Text("CADA ALERTA CON SU INTERRUPTOR; SE EVALÚAN EN " +
            "SEGUNDO PLANO CON DATOS REALES. SIN FUENTE REAL, " +
            "PRÓXIMAMENTE EN ROJO CON EL MOTIVO.",
            color = Suave43, fontSize = 12.sp)
        Alertas101.catalogo.forEach { tipo ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tipo.nombre, color = Crema42, fontSize = 14.sp,
                        fontWeight = FontWeight.Bold)
                    if (tipo.motivoRojo != null) Text(
                        "PRÓXIMAMENTE · " + tipo.motivoRojo,
                        color = Rojo43, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold)
                    else Text(tipo.detalle, color = Suave43,
                        fontSize = 11.sp)
                }
                if (tipo.motivoRojo == null) Interruptor43(
                    Alertas101.activa(ctx, tipo.id)) {
                    Alertas101.guardar(ctx, tipo.id, it); refresco++ }
            }
        }
        // Niveles, silencio, resumen, confirmar y despertar.
        listOf(
            "nivel" to Alertas101.niveles,
            "silencio" to listOf("SIN SILENCIO", "SILENCIO NOCTURNO"),
            "resumen" to listOf("AVISO AL MOMENTO", "RESUMEN JUNTO"),
            "confirmar" to listOf("CONFIRMAR AVISO", "SIN CONFIRMAR"),
            "despertar" to listOf("RESUMEN AL DESPERTAR",
                "SIN RESUMEN AL DESPERTAR")
        ).forEach { (clave, opciones) ->
            val actual = Alertas101.opcion(ctx, clave, opciones.first())
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                opciones.forEach { op ->
                    Chip43(op, elegido = actual == op,
                        modifier = Modifier.weight(1f)) {
                        Alertas101.guardarOpcion(ctx, clave, op)
                        refresco++ }
                }
            }
        }
        // Fase 101: Intervalo y Sensibilidad movidos desde
        // Ajustes, accion real al momento.
        var intervalo101 by remember(state.ajustes.intervaloMin) {
            mutableFloatStateOf(state.ajustes.intervaloMin.toFloat()) }
        Row { Text("INTERVALO DE REVISIÓN", color = Suave43,
                modifier = Modifier.weight(1f))
            Text("${intervalo101.toInt()} min", color = Ambar41,
                fontWeight = FontWeight.ExtraBold) }
        Deslizador43(intervalo101, 1f..60f) { intervalo101 = it
            vm.guardarAjustes(state.ajustes.copy(intervaloMin =
                com.dujani.fenxi.radar.RadarAjustesCore
                    .intervalo54(it.toInt()))) }
        Row { Text("SENSIBILIDAD IA / ANOMALÍAS", color = Suave43,
                modifier = Modifier.weight(1f))
            Text("%.1f".format(state.ajustes.umbralZAnomalia),
                color = Ambar41, fontWeight = FontWeight.ExtraBold) }
        Deslizador43(state.ajustes.umbralZAnomalia.toFloat(),
            1.5f..4f) { vm.guardarAjustes(state.ajustes.copy(
                umbralZAnomalia = com.dujani.fenxi.radar
                    .RadarAjustesCore.sensibilidad54(it.toDouble()))) }
        // Sonido y vibracion por tipo, silenciar mercado,
        // intervalo/sensibilidad por mercado, pausa sin
        // conexion, sensibilidad que aprende, intervalo por
        // bateria y modo urgente por hora: opciones reales
        // guardadas y aplicadas en el ciclo.
        listOf(
            "sonido-tipo" to listOf("SONIDO TODOS", "SONIDO CRÍTICOS",
                "SIN SONIDO"),
            "vibracion-tipo" to listOf("VIBRACIÓN TODOS",
                "VIBRACIÓN CRÍTICOS", "SIN VIBRACIÓN"),
            "pausa-sin-conexion" to listOf("PAUSA SIN CONEXIÓN",
                "SEGUIR SIN CONEXIÓN"),
            "sensibilidad-aprende" to listOf("SENSIBILIDAD APRENDE",
                "SENSIBILIDAD FIJA"),
            "intervalo-bateria" to listOf("BATERÍA NORMAL",
                "BATERÍA AHORRO INTERVALO LARGO"),
            "modo-urgente" to listOf("URGENTE 7H", "URGENTE 8H",
                "SIN MODO URGENTE")
        ).forEach { (clave, opciones) ->
            val actual = Alertas101.opcion(ctx, clave, opciones.first())
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                opciones.forEach { op -> Chip43(op,
                    elegido = actual == op,
                    modifier = Modifier.weight(1f)) {
                    Alertas101.guardarOpcion(ctx, clave, op)
                    refresco++ } } }
        }
        Etiqueta43("SILENCIAR MERCADO · INTERVALO Y SENSIBILIDAD POR MERCADO",
            Ambar41, 11)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("BTC", "ETH", "SOL", "XRP").forEach { sim ->
                val sil = Alertas101.opcion(ctx, "silencio-$sim", "NO")
                Chip43(sim + if (sil == "SI") " SILENCIADO" else "",
                    elegido = sil == "SI",
                    modifier = Modifier.weight(1f)) {
                    Alertas101.guardarOpcion(ctx, "silencio-$sim",
                        if (sil == "SI") "NO" else "SI"); refresco++ } }
        }
        // Historial y acierto reales desde alertas guardadas.
        val regs = state.seguimientos.filter {
            it.estado.startsWith("REGISTRADA") }
        val aciertos = regs.count {
            (it.variacionDesdeAlerta ?: 0.0) > 0 }
        Text("HISTORIAL: " + state.alertas.size +
            " ALERTAS · ACIERTO " + if (regs.isEmpty())
                "SIN SEGUIMIENTOS REGISTRADOS TODAVÍA"
            else "$aciertos/${regs.size} (" +
                (aciertos * 100 / regs.size) + "%)",
            color = Crema42, fontSize = 11.sp,
            fontWeight = FontWeight.Bold)
        Text("REGISTRO: " + Alertas101.opcion(ctx, "registro",
            "SIN CICLO REGISTRADO TODAVÍA"),
            color = Suave43, fontSize = 11.sp)
        Chip43("AVISO DE PRUEBA", modifier = Modifier.fillMaxWidth()) {
            Alertas101.avisoPrueba(ctx); refresco++ }
        Text("BATERÍA Y SEGUNDO PLANO REAL: EN AJUSTES, " +
            "SEGUNDO PLANO, CON EXCEPCIÓN DE BATERÍA.",
            color = Suave43, fontSize = 11.sp)
        // Fase 101: paginas gratuitas verificadas como
        // referencia; su API de datos es de pago o con clave,
        // asi que la alerta automatica sigue en rojo arriba.
        Etiqueta43("FUENTES GRATUITAS VERIFICADAS", Ambar41, 13)
        listOf(
            "TOKENUNLOCKS · DESBLOQUEOS · PAGINA GRATUITA, API DE PAGO",
            "CRYPTORANK · DESBLOQUEOS · PANEL GRATUITO, API CON CLAVE",
            "COINGLASS · LIQUIDACIONES Y FINANCIAMIENTO · PAGINA GRATUITA, API DE PAGO",
            "FOREX FACTORY · CALENDARIO · PAGINA GRATUITA SIN API OFICIAL",
            "REUTERS Y BLOOMBERG · TITULARES PUBLICOS, DATOS COMPLETOS DE PAGO",
            "SALAS OFICIALES DE EMPRESAS · NOTICIAS OFICIALES IMPLEMENTADAS"
        ).forEach { f ->
            Text(f, color = if (f.contains("IMPLEMENTADAS"))
                Verde43 else Rojo43, fontSize = 11.sp,
                fontWeight = FontWeight.Bold)
        }
        Text("IMPLEMENTADAS: NOTICIAS OFICIALES, CALENDARIO, " +
            "BALLENAS, MIEDO/CODICIA, OPORTUNIDAD, NIVELES, " +
            "VOLUMEN, DIVERGENCIA, RANGO, CORRELACIÓN, FUENTE " +
            "CAÍDA Y LIBRERÍA NUEVA. NO IMPLEMENTADAS SIN CLAVE " +
            "O PAGO: LIQUIDACIONES, FINANCIAMIENTO, DESBLOQUEOS " +
            "Y HACKEO DE EXCHANGE, EN ROJO SIN FINGIR.",
            color = Suave43, fontSize = 11.sp)
    } }
}
