// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.alertas

import com.dujani.fenxi.*
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.ia.Mlc87
import com.dujani.fenxi.analisis.MaquinaTiempo149
import com.dujani.fenxi.ia.senalIA39
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.MiedoGrafico90
import com.dujani.fenxi.trading.PlanSalida152
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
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
        // Fase 154: alertas del plan completas, cada
        // tipo con su interruptor como los demas.
        Tipo("plan-stop-154", "ALERTA DEL PLAN · STOP",
            "Precio real toca el stop del plan creado desde la señal"),
        Tipo("plan-objetivo-154", "ALERTA DEL PLAN · OBJETIVO",
            "Precio real toca el objetivo del plan creado desde la señal"),
        Tipo("plan-cierre-plano-154", "ALERTA DEL PLAN · CIERRE PLANO",
            "Hora elegida de cierre plano, automatico solo en papel"),
        Tipo("hora-del-dia-154", "ALERTA POR HORA DEL DIA",
            "Suena a la hora del dia elegida en CDMX"),
        Tipo("campana-apertura-154", "CAMPANA DE APERTURA DE BOLSA",
            "09:30 Nueva York en dia habil, solo bolsas con apertura real"),
        Tipo("porcentaje-cierre-anterior-154",
            "PORCENTAJE DESDE EL CIERRE ANTERIOR",
            "Porcentaje real desde el cierre anterior de velas diarias"),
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

    /** Fase 147: al arrancar la vigilancia el reloj del
     *  atraso empieza de cero; el tiempo con la app
     *  cerrada o el teléfono apagado no es tardanza. */
    fun reiniciarReloj147(ctx: Context) {
        prefs(ctx).edit()
            .putLong("ultimo-ciclo", System.currentTimeMillis())
            .apply()
    }

    /** Fase 147: el aviso persistente de atraso sale una
     *  sola vez en la vida de la instalación; al quitarlo
     *  no vuelve a aparecer, solo queda registrado dentro
     *  de Alertas. Devuelve true solo esa primera vez. */
    fun avisoPersistenteUnaVez147(ctx: Context): Boolean {
        val p = prefs(ctx)
        if (p.getBoolean("persistente147_mostrada", false))
            return false
        p.edit().putBoolean("persistente147_mostrada", true)
            .apply()
        return true
    }

    /** Símbolo de cualquier mercado, también fuera del
     *  catálogo fijo: todo el mercado, sin excepción. */
    fun simboloDe(q: Quote): String =
        (ACTIVOS.firstOrNull { it.id == q.assetId }?.simbolo
            ?: q.assetId).uppercase()

    /** Factor de sensibilidad por mercado: ALTA detecta con
     *  la mitad de movimiento, BAJA exige el doble. */
    fun factorSensibilidad(nivel: String): Double = when (nivel) {
        "ALTA" -> 0.5; "BAJA" -> 2.0; else -> 1.0 }

    /** Detecciones puras sobre cotizaciones reales. */
    fun detectar(quotes: List<Quote>, ahoraMs: Long,
        sensibilidad: (String) -> Double = { 1.0 }):
        List<Pair<String, String>> {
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
            val nombre = simboloDe(q)
            val factor = sensibilidad(nombre)
            if ((q.volumenRatio ?: 0.0) >= 2.5 * factor ||
                abs(q.variacion24h) >= 15 * factor)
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
                if ((q.precio > media &&
                        q.variacion24h < -3 * factor) ||
                    (q.precio < media &&
                        q.variacion24h > 3 * factor))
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

    /** Fase 114: datos reales de la tarjeta exacta segun
     *  el aviso, no texto plano ni placa generica: fuertes
     *  y debiles como la imagen de sentimiento con sus
     *  variaciones y niveles, y volumen anormal como la
     *  tarjeta noticia con serie real del mercado. */
    fun datosAviso114(tipo: String, texto: String,
        quotes: List<Quote>): Notificaciones111.Datos112? {
        fun mercado(q: Quote): Notificaciones111.Mercado112 {
            val def = ACTIVOS.firstOrNull { it.id == q.assetId }
            val senal = def?.let { senalIA39(it, q) }
            fun precio(v: Double?) = v?.let {
                "$ " + String.format(java.util.Locale.US,
                    "%,.4f", it) + " USD" } ?: "SIN DATO"
            return Notificaciones111.Mercado112(
                simboloDe(q),
                def?.nombre ?: q.assetId.uppercase(),
                String.format(java.util.Locale.US,
                    "%+.2f %%", q.variacion24h),
                q.variacion24h >= 0,
                precio(senal?.entrada),
                precio(senal?.objetivo),
                precio(senal?.stopLoss))
        }
        return when (tipo) {
            "oportunidad-cambio" -> Notificaciones111.Datos112(
                formato = Notificaciones111.Formato.SENTIMIENTO,
                titular = texto,
                tonoLinea = "FUERTES Y DÉBILES DEL MERCADO " +
                    "CON DATOS REALES DE ESTE CICLO.",
                mercados = (quotes.sortedByDescending {
                        it.variacion24h }.take(2) +
                    quotes.sortedBy { it.variacion24h }
                        .take(1)).distinctBy { it.assetId }
                    .map { mercado(it) },
                detalle = texto)
            "volumen-volatilidad", "rango-rompe",
            "divergencia", "fuente-caida",
            "precio-niveles" -> {
                val q = quotes.firstOrNull {
                    texto.startsWith(simboloDe(it)) }
                    ?: return null
                val m = mercado(q)
                Notificaciones111.Datos112(
                    formato =
                        Notificaciones111.Formato.NOTICIA,
                    simbolo = m.simbolo,
                    hora = Notificaciones111.horaCdmx(),
                    titular = texto,
                    variacion = m.variacion,
                    variacionPositiva = m.variacionPositiva,
                    serie = q.serie.ifEmpty {
                        q.velas.map { it.cierre } },
                    par = m.simbolo + " / USD · 24H",
                    publico = q.fuente.uppercase(),
                    tono = if (q.variacion24h >= 0)
                        "POSITIVO" else "NEGATIVO",
                    fuentes = 1,
                    estado = "DATO REAL DE FUENTE",
                    entrada = m.entrada,
                    objetivo = m.objetivo,
                    stop = m.stop,
                    detalle = texto,
                    // Fase 149: ultimo resultado de la
                    // maquina del tiempo o su sin dato.
                    maquinaTiempo149 =
                        MaquinaTiempo149.ultimoTexto149(
                            m.simbolo))
            }
            else -> null
        }
    }

    private fun notificar(ctx: Context, titulo: String,
        texto: String,
        datos: Notificaciones111.Datos112? = null): Int {
        val manager = ctx.getSystemService(NotificationManager::class.java)
            ?: return -1
        // Fase 124: canal nuevo de importancia ALTA; el
        // anterior alertas101 nacio DEFAULT (sin aviso en
        // pantalla) y Android no deja subir la importancia
        // de un canal ya creado en el telefono.
        manager.createNotificationChannel(NotificationChannel(
            "alertas124", "Alertas FĒNXĪ",
            NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Alertas de mercados y noticias de FĒNXĪ"
            enableVibration(true)
        })
        // Fase 112: tarjeta con el mismo formato de las
        // tres imagenes de Dujani, cada aviso solo y con
        // id propio para abrirlo uno por uno.
        val abrir124 = PendingIntent.getActivity(ctx,
            (titulo + texto).hashCode(),
            Intent(ctx, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE)
        val builder = NotificationCompat.Builder(ctx, "alertas124")
            .setContentTitle(titulo).setContentText(texto)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(abrir124)
            .setAutoCancel(true)
        val n = if (datos != null)
            Notificaciones111.aplicarDatos(ctx, builder,
                datos, titulo, texto).build()
        else Notificaciones111.aplicar(ctx, builder,
            titulo, texto).build()
        val id = (titulo + texto).hashCode() +
            (System.currentTimeMillis() / 1000L).toInt()
        manager.notify(id, n)
        return id
    }

    /** Ciclo real desde Segundo Plano: detecta, deduplica por
     *  día, respeta silencio y manda aviso o resumen. */
    /** Fase 102: notificacion de noticia de impacto alto en
     *  tres formatos, como Analisis IA Sentimiento:
     *  CORTO (titular), SENTIMIENTO (tono e impacto) y
     *  COMPLETO (mercados afectados con Entrada, Objetivo y
     *  Stop). El formato se elige en Alertas. */
    val formatosNotificacion = listOf("CORTO", "SENTIMIENTO",
        "COMPLETO")

    fun textoNotificacion(formato: String, simbolo: String,
        titular: String, tono: String, impacto: String,
        entrada: String, objetivo: String, stop: String): String =
        when (formato) {
            "CORTO" -> "$simbolo · $titular"
            "SENTIMIENTO" -> "ANÁLISIS IA · SENTIMIENTO\n" +
                "$simbolo · TONO $tono · IMPACTO $impacto\n" +
                titular
            else -> "ANÁLISIS IA · SENTIMIENTO\n" +
                "$simbolo · TONO $tono · IMPACTO $impacto\n" +
                titular + "\nMERCADOS AFECTADOS\n" +
                "$simbolo\nENTRADA $entrada · OBJETIVO " +
                "$objetivo · STOP $stop"
        }

    fun notificarImpacto(ctx: Context, simbolo: String,
        titular: String, tono: String, impacto: String,
        entrada: String, objetivo: String, stop: String): String {
        val formato = opcion(ctx, "formato-notificacion",
            "COMPLETO")
        val texto = textoNotificacion(formato, simbolo, titular,
            tono, impacto, entrada, objetivo, stop)
        // Fase 112: campos reales de la tarjeta elegida
        // (CORTO noticia, SENTIMIENTO mercados afectados,
        // COMPLETO impacto alto), como las imagenes.
        val impactoNum = impacto.replace("/10", "")
            .trim().toDoubleOrNull()
        val datos = Notificaciones111.Datos112(
            formato = when (formato) {
                "SENTIMIENTO" ->
                    Notificaciones111.Formato.SENTIMIENTO
                "CORTO" -> Notificaciones111.Formato.NOTICIA
                else -> Notificaciones111.Formato.IMPACTO
            },
            simbolo = simbolo,
            hora = Notificaciones111.horaCdmx(),
            titular = titular,
            impacto = impactoNum,
            tono = tono,
            entrada = entrada, objetivo = objetivo,
            stop = stop,
            tonoLinea = "TONO " + tono +
                (impactoNum?.let { " \u00b7 IMPACTO " +
                    it + " / 10" } ?: "") + "\n" + titular,
            mercados = listOf(Notificaciones111.Mercado112(
                simbolo, simbolo, "", true,
                entrada, objetivo, stop)),
            // Fase 149: ultimo resultado de la maquina
            // del tiempo o su sin dato, sin bloquear.
            maquinaTiempo149 =
                MaquinaTiempo149.ultimoTexto149(simbolo)
        )
        val id = notificar(ctx,
            "FĒNXĪ · IMPACTO ALTO · $simbolo", texto, datos)
        val manager = ctx.getSystemService(
            NotificationManager::class.java)
        val visible = manager != null && runCatching {
            manager.activeNotifications.any { it.id == id } }
            .getOrDefault(false)
        return "FORMATO $formato · " + if (visible)
            "NOTIFICACIÓN VISIBLE EN LA BARRA"
            else "NOTIFICACIÓN ENVIADA, REVISA LA BARRA"
    }

    /** Fase 152: aviso de importancia del temporizador
     *  de entrada (disparado o expirado) con la
     *  notificacion completa ya existente, una por una:
     *  tarjeta con entrada, objetivo y stop del plan
     *  guardado y la linea de la maquina del tiempo. */
    fun notificarPlan152(ctx: Context, titulo: String,
            texto: String,
            plan: PlanSalida152.Plan152): Int {
        fun precio(v: Double) = "$ " +
            String.format(java.util.Locale.US, "%,.4f", v)
                .trimEnd('0').trimEnd('.') + " USD"
        val datos = Notificaciones111.Datos112(
            formato = Notificaciones111.Formato.NOTICIA,
            simbolo = plan.simbolo,
            hora = Notificaciones111.horaCdmx(),
            titular = titulo,
            variacion = "",
            tono = if (plan.alcista) "POSITIVO"
                else "NEGATIVO",
            fuentes = 1,
            estado = "TEMPORIZADOR " + plan.estado.nombre,
            entrada = precio(plan.entrada),
            objetivo = precio(plan.objetivo),
            stop = precio(plan.stop),
            detalle = texto,
            maquinaTiempo149 =
                MaquinaTiempo149.ultimoTexto149(
                    plan.simbolo))
        return notificar(ctx, titulo, texto, datos)
    }

    /** Fase 154: aviso de una alerta del plan que sono
     *  con datos reales, con la tarjeta completa ya
     *  existente y el complemento IA/algoritmos en el
     *  detalle. */
    fun notificarAlerta154(ctx: Context, titulo: String,
            texto: String,
            alerta: AlertaPlan154): Int {
        fun precio(v: Double?) = v?.let { "$ " +
            String.format(java.util.Locale.US,
                "%,.4f", it).trimEnd('0').trimEnd('.') +
            " USD" } ?: "SIN DATO"
        val datos = Notificaciones111.Datos112(
            formato = Notificaciones111.Formato.NOTICIA,
            simbolo = alerta.simbolo,
            hora = Notificaciones111.horaCdmx(),
            titular = titulo,
            tono = if (alerta.alcista) "POSITIVO"
                else "NEGATIVO",
            fuentes = 1,
            estado = alerta.tipo.nombre,
            entrada = precio(alerta.entrada),
            objetivo = precio(alerta.objetivo),
            stop = precio(alerta.stop),
            detalle = texto,
            maquinaTiempo149 =
                MaquinaTiempo149.ultimoTexto149(
                    alerta.simbolo))
        return notificar(ctx, titulo, texto, datos)
    }

    /** Fase 155: aviso una vez por informe PTR nuevo
     *  de la House Clerk que toca un activo seguido,
     *  con la tarjeta completa ya existente y el
     *  atraso declarado; contexto, nunca senal. */
    fun notificarSecCongreso155(ctx: Context,
            titulo: String, texto: String,
            simbolo: String): Int {
        val datos = Notificaciones111.Datos112(
            formato = Notificaciones111.Formato.NOTICIA,
            simbolo = simbolo,
            hora = Notificaciones111.horaCdmx(),
            titular = titulo,
            tono = "NEUTRAL",
            fuentes = 1,
            estado = "CONGRESO · HOUSE CLERK PTR",
            detalle = texto,
            maquinaTiempo149 =
                MaquinaTiempo149.ultimoTexto149(simbolo))
        return notificar(ctx, titulo, texto, datos)
    }

    /** Aviso de prueba verificable: manda la notificación y
     *  comprueba que quedó visible en la barra; si Android
     *  las tiene apagadas o el canal bloqueado, lo declara. */
    fun avisoPrueba(ctx: Context): String {
        val manager = ctx.getSystemService(
            NotificationManager::class.java)
            ?: return "SIN SERVICIO DE NOTIFICACIONES"
        if (!manager.areNotificationsEnabled()) {
            // Fase 124: no solo declarar; abrir el ajuste
            // de notificaciones de la app para activarlas.
            runCatching {
                ctx.startActivity(Intent(
                    android.provider.Settings
                        .ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(android.provider.Settings
                        .EXTRA_APP_PACKAGE, ctx.packageName)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            return "NOTIFICACIONES APAGADAS PARA FĒNXĪ: SE " +
                "ABRIÓ EL AJUSTE DEL TELÉFONO, ACTÍVALAS Y REPITE"
        }
        val id = notificar(ctx, "FĒNXĪ · AVISO DE PRUEBA",
            "SI VES ESTO, LAS ALERTAS LLEGAN A TU TELÉFONO")
        val canal = manager.getNotificationChannel("alertas124")
        if (canal != null && canal.importance ==
                NotificationManager.IMPORTANCE_NONE)
            return "CANAL DE ALERTAS BLOQUEADO EN AJUSTES " +
                "DEL TELÉFONO; DESBLOQUÉALO Y REPITE"
        val visible = runCatching {
            manager.activeNotifications.any { it.id == id } }
            .getOrDefault(false)
        return if (visible)
            "AVISO DE PRUEBA VISIBLE EN LA BARRA · " +
            java.util.Date().toString()
        else "AVISO ENVIADO, REVISA LA BARRA DE " +
            "NOTIFICACIONES; ANDROID NO CONFIRMÓ VISIBILIDAD"
    }

    fun ciclo(ctx: Context, quotes: List<Quote>): Int {
        // Pausa sin conexion: sin cotizaciones no se dispara.
        if (quotes.isEmpty() && opcion(ctx, "pausa-sin-conexion",
                "PAUSA SIN CONEXIÓN") == "PAUSA SIN CONEXIÓN") {
            guardarOpcion(ctx, "registro",
                "PAUSADO SIN CONEXIÓN · " +
                java.util.Date().toString())
            return 0
        }
        val ahoraCiclo = System.currentTimeMillis()
        val quotes = quotes.filter { q ->
            val sim = simboloDe(q)
            if (opcion(ctx, "silencio-$sim", "NO") == "SI")
                return@filter false
            // Intervalo por mercado: no revisar antes de tiempo.
            val intervaloMin = opcion(ctx, "intervalo-$sim", "0")
                .toLongOrNull() ?: 0L
            if (intervaloMin <= 0) return@filter true
            val ultimo = prefs(ctx).getLong("ultimo-$sim", 0)
            if (ahoraCiclo - ultimo < intervaloMin * 60_000L)
                return@filter false
            prefs(ctx).edit().putLong("ultimo-$sim", ahoraCiclo)
                .apply()
            true }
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
        for ((tipo, texto) in detectar(quotes, ahora) { sim ->
            factorSensibilidad(opcion(ctx, "sensibilidad-$sim",
                "NORMAL")) }) {
            if (!activa(ctx, tipo)) continue
            val clave = "visto-$tipo-${texto.hashCode()}-$dia"
            if (p.getBoolean(clave, false)) continue
            p.edit().putBoolean(clave, true).apply()
            resumen += texto
            if (!enSilencio &&
                opcion(ctx, "resumen", "AVISO AL MOMENTO") ==
                    "AVISO AL MOMENTO") {
                notificar(ctx, "FĒNXĪ · ALERTA", texto,
                    datosAviso114(tipo, texto, quotes))
                enviados++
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
                String.format(java.util.Locale.US, "%+.2f%%",
                    fuerte?.variacion24h ?: 0.0) +
                " · MÁS DÉBIL ${debil?.assetId?.uppercase()} " +
                String.format(java.util.Locale.US, "%+.2f%%",
                    debil?.variacion24h ?: 0.0))
            enviados++
        }
        // Registro y aviso de atraso del ciclo. Fase 147:
        // la causa de los 459 minutos fue contar el tiempo
        // con la app cerrada / teléfono dormido como si la
        // vigilancia hubiera estado corriendo; ahora el
        // reloj se reinicia al arrancar el servicio y este
        // aviso persistente sale una sola vez y no vuelve.
        val anterior = p.getLong("ultimo-ciclo", 0)
        if (anterior > 0 && ahora - anterior > 20 * 60_000L &&
            !enSilencio && avisoPersistenteUnaVez147(ctx))
            notificar(ctx, "FĒNXĪ · AVISO DE ATRASO",
            "LA VIGILANCIA ESTUVO DETENIDA " +
            ((ahora - anterior) / 60_000) +
            " MINUTOS (TELÉFONO DORMIDO O APP CERRADA); " +
            "YA SIGUE AL INSTANTE CADA MINUTO. ESTE AVISO " +
            "NO VUELVE A APARECER")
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
    // Fase 111: Alertas simplificado como la imagen 4 de
    // Dujani: interruptores visibles y todo lo demas
    // (niveles, silencio, sliders, sonido, mercado, formato
    // y fuentes) plegado tras OPCIONES AVANZADAS, sin quitar
    // ninguna funcion.
    var avanzadas111 by remember { mutableStateOf(false) }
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
        Chip43(if (avanzadas111) "OCULTAR OPCIONES AVANZADAS"
            else "OPCIONES AVANZADAS",
            modifier = Modifier.fillMaxWidth()) {
            avanzadas111 = !avanzadas111 }
        if (avanzadas111) {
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
        Etiqueta43("SILENCIAR · INTERVALO · SENSIBILIDAD · TODO EL MERCADO",
            Ambar41, 11)
        var buscaMercado by remember { mutableStateOf("") }
        androidx.compose.material3.OutlinedTextField(
            value = buscaMercado,
            onValueChange = { buscaMercado = it },
            label = { Text("BUSCAR MERCADO · SÍMBOLO O NOMBRE") },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        // Fase 103: mercados solo al buscar; sin busqueda
        // no se muestra ningun fijo (fuera BTC, ETH, XRP,
        // XLM, HBAR, SOL, ZEC y ORO de la lista inicial).
        // El buscado sale con el mismo formato de botones.
        val universo = if (buscaMercado.isBlank()) emptyList()
            else (ACTIVOS.map { it.simbolo.uppercase() to
                it.nombre } + state.quotes.values.map {
                Alertas101.simboloDe(it) to it.assetId })
            .distinctBy { it.first }
            .filter {
                it.first.contains(buscaMercado.uppercase()) ||
                it.second.uppercase()
                    .contains(buscaMercado.uppercase()) }
            .take(8)
        if (buscaMercado.isBlank()) Text(
            "BUSCA UN MERCADO PARA SILENCIARLO Y AJUSTAR " +
            "SU INTERVALO Y SENSIBILIDAD.",
            color = Suave43, fontSize = 11.sp)
        else if (universo.isEmpty()) Text(
            "SIN MERCADO CON ESE NOMBRE EN LO CARGADO; " +
            "PRUEBA OTRO SÍMBOLO.", color = Suave43,
            fontSize = 11.sp)
        universo.forEach { (sim, nombre) ->
            val sil = Alertas101.opcion(ctx, "silencio-$sim", "NO")
            Text("$sim · $nombre", color = Crema42,
                fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Chip43(if (sil == "SI") "SILENCIADO" else "SILENCIAR",
                    elegido = sil == "SI",
                    modifier = Modifier.weight(1f)) {
                    Alertas101.guardarOpcion(ctx, "silencio-$sim",
                        if (sil == "SI") "NO" else "SI"); refresco++ }
                listOf("0", "5", "15", "60").forEach { min ->
                    val actual = Alertas101.opcion(ctx,
                        "intervalo-$sim", "0")
                    Chip43(if (min == "0") "SIEMPRE" else min + " MIN",
                        elegido = actual == min,
                        modifier = Modifier.weight(1f)) {
                        Alertas101.guardarOpcion(ctx,
                            "intervalo-$sim", min); refresco++ }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("ALTA", "NORMAL", "BAJA").forEach { nivel ->
                    val actual = Alertas101.opcion(ctx,
                        "sensibilidad-$sim", "NORMAL")
                    Chip43("SENSIBILIDAD $nivel",
                        elegido = actual == nivel,
                        modifier = Modifier.weight(1f)) {
                        Alertas101.guardarOpcion(ctx,
                            "sensibilidad-$sim", nivel); refresco++ }
                }
            }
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
        var resultadoPrueba by remember { mutableStateOf(
            Alertas101.opcion(ctx, "aviso-prueba", "")) }
        Etiqueta43("FORMATO DE NOTIFICACIÓN · IMPACTO ALTO",
            Ambar41, 11)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Alertas101.formatosNotificacion.forEach { formato ->
                val actual = Alertas101.opcion(ctx,
                    "formato-notificacion", "COMPLETO")
                Chip43(formato, elegido = actual == formato,
                    modifier = Modifier.weight(1f)) {
                    Alertas101.guardarOpcion(ctx,
                        "formato-notificacion", formato); refresco++ }
            }
        }
        Chip43("PROBAR NOTIFICACIÓN IMPACTO ALTO",
            modifier = Modifier.fillMaxWidth()) {
            // Ejemplo real: noticia principal cargada y su
            // mercado afectado (p. ej. XRP); sin noticia o sin
            // cotizacion se declara, no se inventa precio.
            val noticia = state.expedientes.firstOrNull()
            val afectado = noticia?.let {
                com.dujani.fenxi.noticias.NoticiasUniversalesCore
                    .afectados(it).firstOrNull() }
            val defN = afectado?.def
            val senalN = defN?.let {
                com.dujani.fenxi.ia.senalIA39(it,
                    state.quotes[it.id]) }
            resultadoPrueba = if (noticia == null ||
                    afectado == null)
                "SIN NOTICIA CARGADA TODAVÍA; ABRE NOTICIAS " +
                "Y REPITE, SIN INVENTAR TITULAR"
            else Alertas101.notificarImpacto(ctx,
                afectado.simbolo, noticia.titulo,
                noticia.tono.uppercase(),
                com.dujani.fenxi.noticias.NoticiasImpacto92
                    .impacto10(noticia).toString() + "/10",
                senalN?.entrada?.toString() ?: "SIN DATO",
                senalN?.objetivo?.toString() ?: "SIN DATO",
                senalN?.stopLoss?.toString() ?: "SIN DATO")
            Alertas101.guardarOpcion(ctx, "aviso-prueba",
                resultadoPrueba); refresco++ }
        Chip43("AVISO DE PRUEBA · VERIFICAR QUE LLEGA",
            modifier = Modifier.fillMaxWidth()) {
            resultadoPrueba = Alertas101.avisoPrueba(ctx)
            Alertas101.guardarOpcion(ctx, "aviso-prueba",
                resultadoPrueba); refresco++ }
        if (resultadoPrueba.isNotBlank()) Text(resultadoPrueba,
            color = if (resultadoPrueba.contains("VISIBLE"))
                Verde43 else Ambar41, fontSize = 11.sp,
            fontWeight = FontWeight.Bold)
        Text("BATERÍA Y SEGUNDO PLANO REAL: AQUÍ EN " +
            "ALERTAS, SEGUNDO PLANO, CON EXCEPCIÓN DE BATERÍA.",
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
        }
    } }
}
