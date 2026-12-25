// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.trading

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

/**
 * Fase 152: PLAN DE SALIDA ELEGIBLE Y TEMPORIZADOR DE
 * ENTRADA esperando, disparado o expirado en Senales y
 * Alertas, complementado con la IA y con todos los
 * algoritmos.
 *
 * En la tarjeta de la senal el plan queda guardado como
 * un solo objeto completo que luego usan la maquina del
 * tiempo, el tamano, el riesgo y las alertas, con el stop
 * elegible con nombre propio entre punto medio del rango
 * de apertura, minimo del rango, precio propio, porcentaje
 * bajo la entrada o multiplo del ATR de catorce velas, con
 * el objetivo en uno o dos R exactos medidos desde la
 * entrada real del plan, con los rechazos explicados en
 * palabras cuando el stop quede del lado equivocado, el
 * objetivo quede por debajo o el stop quede demasiado
 * pegado para sobrevivir al diferencial entre compra y
 * venta, y con la hora de cierre plano elegible, y el
 * temporizador de entrada vigila ese mismo setup vela a
 * vela diciendo esperando y a que distancia esta el
 * ultimo cierre del nivel, disparado con la hora y el
 * precio del primer cierre completo de vela que supere el
 * rango de apertura de quince minutos o el nivel elegido,
 * con comprobacion opcional de volumen, o expirado, sin
 * contar nunca una mecha que pinche el nivel sin cerrar
 * encima, sincronizado con la temporalidad elegida y
 * persistente, complementandose en ese mismo momento con
 * la IA, los treinta y un algoritmos de mercado, los
 * cincuenta algoritmos de noticias, los indicadores, el
 * aprendizaje y las noticias relevantes para decir si el
 * volumen acompana, si hay una noticia que pueda mover el
 * activo y si el consenso completo apoya, contradice o
 * todavia no tiene datos suficientes, avisando con la
 * notificacion completa ya existente una por una y solo
 * con avisos de importancia, sin convertir una mecha, una
 * noticia o una opinion de la IA en una confirmacion
 * inventada.
 *
 * Honestidad: el rango de apertura de quince minutos solo
 * se llama apertura donde la sesion o el mercado tiene
 * apertura real declarada (bolsas de Estados Unidos,
 * 09:30 a 09:45 America/New_York); en cripto 24/7 y en
 * los demas mercados sin apertura diaria simple declarada
 * en la aplicacion se usa la ventana equivalente declarada
 * 00:00 a 00:15 UTC sin fingir que es una apertura. El
 * ATR de catorce velas sale de velas reales completas de
 * la temporalidad elegida (media simple del rango
 * verdadero de las ultimas catorce). Sin velas o sin
 * diferencial real: SIN DATO / PROXIMAMENTE en rojo con el
 * motivo, nunca un numero inventado. En bajista el minimo
 * del rango y el porcentaje bajo la entrada se espejan
 * declarados (maximo del rango y porcentaje sobre la
 * entrada), porque un stop bajista va arriba; si Dujani
 * escribe un precio propio del lado equivocado el plan se
 * rechaza en palabras. El temporizador es persistente en
 * el telefono y lo vigila tambien el segundo plano ya
 * existente cada minuto, sin duplicar servicios. Sin
 * ejecutor de ordenes reales: esto vigila y avisa, no
 * compra ni vende nada.
 *
 * Atribucion: la idea del plan de salida elegible y del
 * temporizador de entrada por cierre de vela se inspira
 * en Jakeschincariol/day-trader-skill (licencia MIT,
 * copyright 2026 Jake Schincariol), citado tambien en las
 * licencias de terceros dentro de la aplicacion. El
 * codigo es propio.
 */
object PlanSalida152 {

    /** Stop elegible con nombre propio. */
    enum class TipoStop152(val nombre: String,
                           val descripcion: String) {
        PUNTO_MEDIO_RANGO(
            "PUNTO MEDIO DEL RANGO DE APERTURA",
            "el stop queda en el punto medio entre el " +
                "maximo y el minimo del rango de quince " +
                "minutos"),
        MINIMO_RANGO(
            "MÍNIMO DEL RANGO DE APERTURA",
            "el stop queda en el minimo del rango de " +
                "quince minutos (en bajista, espejo " +
                "declarado: el maximo del rango)"),
        PRECIO_PROPIO(
            "PRECIO PROPIO QUE TÚ ESCRIBES",
            "el stop queda exactamente en el precio " +
                "que tu escribes"),
        PORCENTAJE_ENTRADA(
            "PORCENTAJE BAJO LA ENTRADA",
            "el stop queda ese porcentaje bajo la " +
                "entrada real del plan (en bajista, " +
                "espejo declarado: sobre la entrada)"),
        MULTIPLO_ATR14(
            "MÚLTIPLO DEL ATR DE CATORCE VELAS",
            "el stop queda a ese multiplo del ATR de " +
                "catorce velas reales de la temporalidad " +
                "elegida, medido desde la entrada")
    }

    enum class Estado152(val nombre: String) {
        ESPERANDO("ESPERANDO"),
        DISPARADO("DISPARADO"),
        EXPIRADO("EXPIRADO")
    }

    /** Ventana de quince minutos declarada por mercado. */
    data class Ventana152(
        val inicioEn: Long, val finEn: Long,
        val etiqueta: String, val aperturaReal: Boolean,
        val zona: String)

    data class Rango152(
        val maximo: Double, val minimo: Double,
        val ventana: Ventana152, val velasUsadas: Int) {
        val puntoMedio: Double get() = (maximo + minimo) / 2.0
    }

    /**
     * El plan guardado como un solo objeto completo: lo
     * usan la maquina del tiempo, el tamano, el riesgo y
     * las alertas cuando Dujani lo elige, sin duplicar
     * planes contradictorios.
     */
    data class Plan152(
        val activoId: String,
        val simbolo: String,
        val categoria: String,
        val alcista: Boolean,
        /** Entrada real del plan = nivel de disparo. */
        val entrada: Double,
        val fuenteNivel: String,
        val rangoMaximo: Double?,
        val rangoMinimo: Double?,
        val ventanaEtiqueta: String,
        val tipoStop: TipoStop152,
        val stop: Double,
        /** Objetivo en R exactos: 1.0 o 2.0. */
        val objetivoR: Double,
        val objetivo: Double,
        val horaCierrePlano: String,
        val zonaCierrePlano: String,
        val temporalidad: String,
        val comprobacionVolumen: Boolean,
        val volumenRatioMinimo: Double,
        val atr14: Double?,
        val diferencialReal: Double?,
        val creadoEn: Long,
        val expiraEn: Long,
        val estado: Estado152 = Estado152.ESPERANDO,
        val disparadoEn: Long? = null,
        val precioDisparo: Double? = null,
        val expiradoEn: Long? = null,
        val ultimoCierre: Double? = null,
        val ultimoCierreEn: Long? = null,
        val motivoEspera: String = "",
        /** Dujani eligio usar este plan guardado en la
         *  maquina del tiempo, el tamano, el riesgo y
         *  las alertas en vez del plan de senalIA39. */
        val elegidoParaUso: Boolean = true,
        val notificadoEstado: String = ""
    ) {
        val riesgoR: Double get() = abs(entrada - stop)
        fun resumen152(): String =
            simbolo + " · " +
                (if (alcista) "ALCISTA" else "BAJISTA") +
                " · ENTRADA/NIVEL " + precio152(entrada) +
                " · STOP " + tipoStop.nombre + " " +
                precio152(stop) + " · OBJETIVO " +
                objetivoR.toInt() + "R EXACTO " +
                precio152(objetivo) + " · CIERRE PLANO " +
                horaCierrePlano + " " + zonaCierrePlano +
                " · TEMPORALIDAD " + temporalidad +
                " · ESTADO " + estado.nombre
    }

    data class Resultado152(
        val plan: Plan152?,
        val rechazos: List<String>,
        val advertencias: List<String>,
        val lineas: List<String>)

    data class Evaluacion152(
        val plan: Plan152,
        val texto: String,
        val distancia: Double?,
        val distanciaPct: Double?,
        val volumenAcompana: Boolean?,
        val volumenTexto: String,
        val mechaSinCierre: Boolean)

    fun precio152(v: Double): String =
        "$ " + String.format(Locale.US, "%,.4f", v)
            .trimEnd('0').trimEnd('.') + " USD"

    fun hora152(ms: Long, zona: String =
        "America/Mexico_City"): String {
        val f = SimpleDateFormat("yyyy-MM-dd HH:mm",
            Locale.US)
        f.timeZone = TimeZone.getTimeZone(zona)
        return f.format(Date(ms)) + " " +
            if (zona == "America/Mexico_City") "CDMX"
            else zona
    }

    /** Zona declarada del cierre plano por categoria. */
    fun zona152(categoria: Categoria): String = when (
        categoria) {
        Categoria.ACCIONES, Categoria.INDICES ->
            "America/New_York"
        else -> "America/Mexico_City"
    }

    /**
     * Ventana de quince minutos: apertura real declarada
     * en bolsas (09:30-09:45 Nueva York, la sesion de hoy
     * o la ultima ya empezada) y ventana equivalente
     * declarada 00:00-00:15 UTC en cripto 24/7 y demas
     * mercados sin apertura diaria simple, sin fingir
     * apertura. Si la ventana de hoy aun no empieza se
     * usa la de ayer y se declara en la etiqueta.
     */
    fun ventana152(categoria: Categoria,
                   ahoraMs: Long): Ventana152 {
        val bolsa = categoria == Categoria.ACCIONES ||
            categoria == Categoria.INDICES
        val zona = if (bolsa) "America/New_York" else "UTC"
        val cal = Calendar.getInstance(
            TimeZone.getTimeZone(zona))
        cal.timeInMillis = ahoraMs
        cal.set(Calendar.HOUR_OF_DAY, if (bolsa) 9 else 0)
        cal.set(Calendar.MINUTE, if (bolsa) 30 else 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        var inicio = cal.timeInMillis
        var deAyer = false
        if (inicio > ahoraMs) {
            inicio -= 86_400_000L; deAyer = true
        }
        val etiqueta = if (bolsa)
            "APERTURA REAL DE BOLSA 09:30-09:45 " +
                "AMERICA/NEW_YORK" +
                (if (deAyer) " (SESION ANTERIOR, LA DE " +
                    "HOY AUN NO ABRE)" else " (SESION DE HOY)")
        else "VENTANA EQUIVALENTE DECLARADA " +
            "00:00-00:15 UTC (MERCADO 24/7 O SIN APERTURA " +
            "DIARIA SIMPLE: NO ES UNA APERTURA, ES LA " +
            "VENTANA EQUIVALENTE)" +
            (if (deAyer) " DEL DIA ANTERIOR" else " DE HOY")
        return Ventana152(inicio, inicio + 15 * 60_000L,
            etiqueta, bolsa, zona)
    }

    /**
     * Rango de la ventana desde velas reales finas (5M o
     * mas finas) que caen dentro de la ventana. Sin velas
     * reales dentro no hay rango: null, nunca inventado.
     */
    fun rango152(categoria: Categoria, velas: List<Vela>,
                 ahoraMs: Long): Rango152? {
        val ventana = ventana152(categoria, ahoraMs)
        val dentro = velas.filter {
            it.tiempoEn >= ventana.inicioEn &&
                it.tiempoEn < ventana.finEn &&
                it.maximo > 0 && it.minimo > 0 }
            .sortedBy { it.tiempoEn }
        if (dentro.isEmpty()) return null
        return Rango152(dentro.maxOf { it.maximo },
            dentro.minOf { it.minimo }, ventana,
            dentro.size)
    }

    /** Velas completas de la temporalidad: la que aun no
     *  cierra no cuenta para ATR ni para disparar. */
    fun velasCompletas152(velas: List<Vela>,
                          temporalidad: String,
                          ahoraMs: Long): List<Vela> {
        val dur = GraficosVelas.duracionMs(temporalidad)
        return velas.filter {
            it.apertura > 0 && it.maximo > 0 &&
                it.minimo > 0 && it.cierre > 0 &&
                it.tiempoEn + dur <= ahoraMs }
            .sortedBy { it.tiempoEn }
    }

    /**
     * ATR de catorce velas reales completas de la
     * temporalidad elegida: media simple del rango
     * verdadero de las ultimas catorce. Sin quince velas
     * completas no hay ATR: null.
     */
    fun atr14_152(velas: List<Vela>,
                  temporalidad: String,
                  ahoraMs: Long): Double? {
        val completas = velasCompletas152(velas,
            temporalidad, ahoraMs)
        if (completas.size < 15) return null
        val trs = completas.zipWithNext { a, b ->
            maxOf(b.maximo - b.minimo,
                abs(b.maximo - a.cierre),
                abs(b.minimo - a.cierre)) }
        if (trs.size < 14) return null
        return trs.takeLast(14).average()
            .takeIf { it > 0 }
    }

    /** Diferencial real compra/venta del libro real. */
    fun diferencial152(
        libro: List<Indicadores121.NivelLibro>): Double? {
        val compra = libro.filter { it.compra }
            .maxOfOrNull { it.precio } ?: return null
        val venta = libro.filter { !it.compra }
            .minOfOrNull { it.precio } ?: return null
        return (venta - compra).takeIf { it > 0 }
    }

    /**
     * Rechazos explicados en palabras: stop del lado
     * equivocado, objetivo por debajo (o del lado
     * equivocado) y stop demasiado pegado para sobrevivir
     * al diferencial real entre compra y venta. Sin
     * diferencial real se declara SIN DATO, no se finge
     * que el stop sobrevive.
     */
    fun validar152(alcista: Boolean, entrada: Double,
                   stop: Double, objetivo: Double,
                   diferencial: Double?):
            Pair<List<String>, List<String>> {
        val rechazos = mutableListOf<String>()
        val advertencias = mutableListOf<String>()
        if (entrada <= 0 || stop <= 0 || objetivo <= 0)
            rechazos += "RECHAZADO: FALTA UN PRECIO REAL " +
                "DEL PLAN (ENTRADA, STOP U OBJETIVO EN " +
                "CERO); SIN DATO NO SE GUARDA UN PLAN " +
                "INVENTADO"
        if (alcista && stop >= entrada) rechazos +=
            "RECHAZADO: EL STOP " + precio152(stop) +
                " QUEDA DEL LADO EQUIVOCADO, POR ENCIMA " +
                "O IGUAL QUE LA ENTRADA " +
                precio152(entrada) + " EN UN PLAN " +
                "ALCISTA; EL STOP ALCISTA VA DEBAJO DE " +
                "LA ENTRADA, ELIGE OTRO TIPO DE STOP O " +
                "OTRO PRECIO"
        if (!alcista && stop <= entrada) rechazos +=
            "RECHAZADO: EL STOP " + precio152(stop) +
                " QUEDA DEL LADO EQUIVOCADO, POR DEBAJO " +
                "O IGUAL QUE LA ENTRADA " +
                precio152(entrada) + " EN UN PLAN " +
                "BAJISTA; EL STOP BAJISTA VA ENCIMA DE " +
                "LA ENTRADA, ELIGE OTRO TIPO DE STOP O " +
                "OTRO PRECIO"
        if (alcista && objetivo <= entrada) rechazos +=
            "RECHAZADO: EL OBJETIVO " +
                precio152(objetivo) + " QUEDA POR DEBAJO " +
                "O IGUAL QUE LA ENTRADA " +
                precio152(entrada) + " EN UN PLAN " +
                "ALCISTA; EL OBJETIVO VA ENCIMA, EN UNO " +
                "O DOS R EXACTOS DESDE LA ENTRADA"
        if (!alcista && objetivo >= entrada) rechazos +=
            "RECHAZADO: EL OBJETIVO " +
                precio152(objetivo) + " QUEDA POR ENCIMA " +
                "O IGUAL QUE LA ENTRADA " +
                precio152(entrada) + " EN UN PLAN " +
                "BAJISTA; EL OBJETIVO VA DEBAJO, EN UNO " +
                "O DOS R EXACTOS DESDE LA ENTRADA"
        val distancia = abs(entrada - stop)
        if (diferencial == null) advertencias +=
            "SIN DATO DE DIFERENCIAL REAL ENTRE COMPRA " +
                "Y VENTA PARA ESTE ACTIVO AHORA: NO SE " +
                "PUEDE COMPROBAR QUE EL STOP SOBREVIVA " +
                "AL DIFERENCIAL; PRÓXIMAMENTE CUANDO LA " +
                "FUENTE DE LIBRO REAL LO DE, Y MIENTRAS " +
                "TANTO QUEDA DECLARADO SIN COMPROBAR"
        else if (distancia <= diferencial) rechazos +=
            "RECHAZADO: EL STOP QUEDA DEMASIADO PEGADO " +
                "A LA ENTRADA PARA SOBREVIVIR AL " +
                "DIFERENCIAL ENTRE COMPRA Y VENTA: LA " +
                "DISTANCIA AL STOP ES " +
                precio152(distancia) + " Y EL " +
                "DIFERENCIAL REAL DEL LIBRO ES " +
                precio152(diferencial) + "; AL ENTRAR " +
                "YA ESTARIAS TOCANDO EL STOP, ALEJA EL " +
                "STOP O ELIGE OTRO TIPO"
        else if (distancia < diferencial * 2)
            advertencias += "AVISO: LA DISTANCIA AL STOP " +
                precio152(distancia) + " ES MENOS DEL " +
                "DOBLE DEL DIFERENCIAL REAL " +
                precio152(diferencial) + "; SOBREVIVE " +
                "AL DIFERENCIAL PERO QUEDA PEGADO"
        return rechazos to advertencias
    }

    /** Proxima hora de cierre plano elegida (hoy o
     *  manana si ya paso), en su zona declarada. */
    fun proximoCierrePlano152(categoria: Categoria,
                              horaTexto: String,
                              ahoraMs: Long): Long? {
        val partes = horaTexto.trim().split(":")
        val h = partes.getOrNull(0)?.toIntOrNull()
            ?: return null
        val m = partes.getOrNull(1)?.toIntOrNull() ?: 0
        if (h !in 0..23 || m !in 0..59) return null
        val cal = Calendar.getInstance(
            TimeZone.getTimeZone(zona152(categoria)))
        cal.timeInMillis = ahoraMs
        cal.set(Calendar.HOUR_OF_DAY, h)
        cal.set(Calendar.MINUTE, m)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        var t = cal.timeInMillis
        if (t <= ahoraMs) t += 86_400_000L
        return t
    }

    /**
     * Construye el plan elegible completo o lo rechaza en
     * palabras. La entrada real es el nivel elegido por
     * Dujani o, si no escribe nivel, el extremo del rango
     * de quince minutos en la direccion del plan. El
     * objetivo sale en uno o dos R exactos desde esa
     * entrada real: entrada mas direccion por R por la
     * distancia entrada-stop.
     */
    fun construir152(
        def: AssetDef, alcista: Boolean,
        rango: Rango152?, nivelPropio: Double?,
        tipoStop: TipoStop152, stopPropio: Double?,
        porcentajeStop: Double, multiploAtr: Double,
        atr14: Double?, objetivoR: Double,
        horaCierrePlano: String, temporalidad: String,
        comprobacionVolumen: Boolean,
        volumenRatioMinimo: Double,
        diferencial: Double?, ahoraMs: Long,
        elegidoParaUso: Boolean = true): Resultado152 {
        val rechazos = mutableListOf<String>()
        val advertencias = mutableListOf<String>()
        val dir = if (alcista) 1.0 else -1.0
        val entrada: Double?
        val fuenteNivel: String
        if (nivelPropio != null && nivelPropio > 0) {
            entrada = nivelPropio
            fuenteNivel = "NIVEL ELEGIDO POR TI"
        } else if (rango != null) {
            entrada = if (alcista) rango.maximo
                else rango.minimo
            fuenteNivel = if (rango.ventana.aperturaReal)
                "RANGO DE APERTURA DE QUINCE MINUTOS"
            else "VENTANA EQUIVALENTE DECLARADA DE " +
                "QUINCE MINUTOS (NO ES APERTURA)"
        } else {
            entrada = null
            fuenteNivel = "SIN NIVEL"
            rechazos += "RECHAZADO: SIN DATO DEL RANGO " +
                "DE QUINCE MINUTOS (NO HAY VELAS REALES " +
                "DENTRO DE LA VENTANA DECLARADA) Y SIN " +
                "NIVEL ELEGIDO POR TI; PRÓXIMAMENTE " +
                "CUANDO LA FUENTE DE ESAS VELAS, O " +
                "ESCRIBE TU NIVEL"
        }
        val stop: Double? = when (tipoStop) {
            TipoStop152.PUNTO_MEDIO_RANGO ->
                rango?.puntoMedio ?: run {
                    rechazos += "RECHAZADO: EL STOP " +
                        tipoStop.nombre + " NECESITA EL " +
                        "RANGO DE QUINCE MINUTOS Y NO HAY " +
                        "VELAS REALES DENTRO DE LA " +
                        "VENTANA; SIN DATO, PRÓXIMAMENTE " +
                        "O ELIGE OTRO STOP"
                    null }
            TipoStop152.MINIMO_RANGO ->
                rango?.let {
                    if (alcista) it.minimo else it.maximo
                } ?: run {
                    rechazos += "RECHAZADO: EL STOP " +
                        tipoStop.nombre + " NECESITA EL " +
                        "RANGO DE QUINCE MINUTOS Y NO HAY " +
                        "VELAS REALES DENTRO DE LA " +
                        "VENTANA; SIN DATO, PRÓXIMAMENTE " +
                        "O ELIGE OTRO STOP"
                    null }
            TipoStop152.PRECIO_PROPIO ->
                stopPropio?.takeIf { it > 0 } ?: run {
                    rechazos += "RECHAZADO: EL STOP " +
                        tipoStop.nombre + " NECESITA QUE " +
                        "ESCRIBAS TU PRECIO DE STOP"
                    null }
            TipoStop152.PORCENTAJE_ENTRADA ->
                if (entrada != null &&
                    porcentajeStop > 0)
                    entrada * (1 - dir *
                        porcentajeStop / 100.0)
                else run {
                    rechazos += "RECHAZADO: EL STOP " +
                        tipoStop.nombre + " NECESITA UN " +
                        "PORCENTAJE MAYOR QUE CERO Y UNA " +
                        "ENTRADA REAL"
                    null }
            TipoStop152.MULTIPLO_ATR14 ->
                if (entrada != null && atr14 != null &&
                    multiploAtr > 0)
                    entrada - dir * multiploAtr * atr14
                else run {
                    rechazos += "RECHAZADO: EL STOP " +
                        tipoStop.nombre + " NECESITA EL " +
                        "ATR DE CATORCE VELAS REALES " +
                        "COMPLETAS DE LA TEMPORALIDAD " +
                        temporalidad + " Y TODAVIA NO HAY " +
                        "QUINCE VELAS COMPLETAS; SIN " +
                        "DATO, PRÓXIMAMENTE O ELIGE OTRO " +
                        "STOP"
                    null }
        }
        val r = if (objetivoR >= 1.5) 2.0 else 1.0
        val objetivo = if (entrada != null && stop != null)
            entrada + dir * r * abs(entrada - stop)
            else null
        if (entrada != null && stop != null &&
            objetivo != null) {
            val (rec, adv) = validar152(alcista, entrada,
                stop, objetivo, diferencial)
            rechazos += rec; advertencias += adv
        }
        val expira = proximoCierrePlano152(def.categoria,
            horaCierrePlano, ahoraMs)
        if (expira == null) rechazos +=
            "RECHAZADO: LA HORA DE CIERRE PLANO " +
                horaCierrePlano + " NO ES UNA HORA VALIDA " +
                "HH:MM"
        val plan = if (rechazos.isEmpty() &&
            entrada != null && stop != null &&
            objetivo != null && expira != null)
            Plan152(
                activoId = def.id, simbolo = def.simbolo,
                categoria = def.categoria.name,
                alcista = alcista, entrada = entrada,
                fuenteNivel = fuenteNivel,
                rangoMaximo = rango?.maximo,
                rangoMinimo = rango?.minimo,
                ventanaEtiqueta = rango?.ventana?.etiqueta
                    ?: "NIVEL ELEGIDO SIN RANGO",
                tipoStop = tipoStop, stop = stop,
                objetivoR = r, objetivo = objetivo,
                horaCierrePlano = horaCierrePlano,
                zonaCierrePlano = zona152(def.categoria),
                temporalidad = temporalidad,
                comprobacionVolumen =
                    comprobacionVolumen,
                volumenRatioMinimo = volumenRatioMinimo
                    .coerceAtLeast(0.0),
                atr14 = atr14,
                diferencialReal = diferencial,
                creadoEn = ahoraMs, expiraEn = expira,
                elegidoParaUso = elegidoParaUso)
            else null
        val lineas = mutableListOf<String>()
        if (rango != null) lineas +=
            "RANGO DE QUINCE MINUTOS: MAXIMO " +
                precio152(rango.maximo) + " · MINIMO " +
                precio152(rango.minimo) +
                " · PUNTO MEDIO " +
                precio152(rango.puntoMedio) + " · " +
                rango.velasUsadas + " VELAS REALES " +
                "DENTRO · " + rango.ventana.etiqueta
        else lineas += "SIN DATO DEL RANGO DE QUINCE " +
            "MINUTOS: NO HAY VELAS REALES DENTRO DE LA " +
            "VENTANA DECLARADA; PRÓXIMAMENTE CUANDO LA " +
            "FUENTE LAS DE"
        lineas += "ATR DE CATORCE VELAS " + temporalidad +
            ": " + (atr14?.let { precio152(it) }
                ?: "SIN DATO (FALTAN VELAS COMPLETAS " +
                    "REALES DE ESA TEMPORALIDAD)")
        lineas += "DIFERENCIAL REAL COMPRA/VENTA: " +
            (diferencial?.let { precio152(it) }
                ?: "SIN DATO PARA ESTE ACTIVO AHORA")
        if (plan != null) {
            lineas += "PLAN GUARDABLE COMO UN SOLO " +
                "OBJETO: " + plan.resumen152()
            lineas += "OBJETIVO EN " + r.toInt() +
                "R EXACTO MEDIDO DESDE LA ENTRADA REAL " +
                precio152(entrada!!) + ": " +
                precio152(objetivo!!) + " (RIESGO 1R = " +
                precio152(abs(entrada - stop!!)) + ")"
            lineas += "TEMPORIZADOR: ESPERANDO EL PRIMER " +
                "CIERRE COMPLETO DE VELA " + temporalidad +
                " QUE " + (if (alcista) "SUPERE"
                    else "CAIGA BAJO") + " " +
                precio152(entrada) +
                (if (comprobacionVolumen)
                    " CON COMPROBACION DE VOLUMEN (AL " +
                        "MENOS " + volumenRatioMinimo +
                        " VECES LA MEDIA DE LAS VELAS " +
                        "COMPLETAS PREVIAS)"
                 else " SIN COMPROBACION DE VOLUMEN") +
                "; UNA MECHA QUE PINCHE EL NIVEL SIN " +
                "CERRAR " + (if (alcista) "ENCIMA"
                    else "DEBAJO") + " NO CUENTA NUNCA"
            lineas += "EXPIRA EN EL CIERRE PLANO " +
                horaCierrePlano + " " +
                zona152(def.categoria) + " (" +
                hora152(expira!!) + ") SI ANTES NO " +
                "DISPARA"
        }
        lineas += rechazos.map { it }
        lineas += advertencias.map { it }
        return Resultado152(plan, rechazos, advertencias,
            lineas)
    }

    /**
     * Temporizador vela a vela sobre el mismo setup: solo
     * cuentan cierres completos de vela de la
     * temporalidad elegida posteriores a guardar el plan.
     * Esperando dice a que distancia esta el ultimo cierre
     * completo del nivel; disparado guarda hora y precio
     * del primer cierre completo que supera el nivel (con
     * comprobacion opcional de volumen real); expirado al
     * llegar el cierre plano sin disparo. Una mecha que
     * pincha el nivel sin cerrar encima nunca dispara y
     * se declara.
     */
    fun evaluar152(plan: Plan152, velas: List<Vela>,
                   ahoraMs: Long): Evaluacion152 {
        if (plan.estado != Estado152.ESPERANDO) {
            val texto = when (plan.estado) {
                Estado152.DISPARADO ->
                    "DISPARADO: PRIMER CIERRE COMPLETO " +
                        "DE VELA " + plan.temporalidad +
                        " QUE SUPERO EL NIVEL " +
                        precio152(plan.entrada) +
                        " CERRO EN " +
                        precio152(plan.precioDisparo
                            ?: plan.entrada) + " A LAS " +
                        hora152(plan.disparadoEn
                            ?: plan.creadoEn)
                else -> "EXPIRADO: LLEGO EL CIERRE PLANO " +
                    plan.horaCierrePlano + " " +
                    plan.zonaCierrePlano + " SIN UN " +
                    "CIERRE COMPLETO QUE SUPERARA EL " +
                    "NIVEL " + precio152(plan.entrada)
            }
            return Evaluacion152(plan, texto, null, null,
                null, "", false)
        }
        val dur = GraficosVelas.duracionMs(
            plan.temporalidad)
        val completas = velasCompletas152(velas,
            plan.temporalidad, ahoraMs)
        val vigiladas = completas.filter {
            it.tiempoEn + dur > plan.creadoEn &&
                it.tiempoEn + dur <= plan.expiraEn }
        var mecha = false
        var motivoVolumen = ""
        var volumenAcompana: Boolean? = null
        var volumenTexto = "SIN COMPROBACION DE VOLUMEN " +
            "ELEGIDA"
        for (v in vigiladas) {
            val pincha = if (plan.alcista)
                v.maximo > plan.entrada
                else v.minimo < plan.entrada
            val cierra = if (plan.alcista)
                v.cierre > plan.entrada
                else v.cierre < plan.entrada
            if (pincha && !cierra) mecha = true
            if (!cierra) continue
            // Cierre completo que supera el nivel.
            if (plan.comprobacionVolumen) {
                val previas = completas.filter {
                    it.tiempoEn < v.tiempoEn &&
                        it.volumen > 0 }.takeLast(20)
                val media = if (previas.size >= 5)
                    previas.map { it.volumen }.average()
                    else null
                volumenAcompana = when {
                    v.volumen <= 0 || media == null ||
                        media <= 0 -> null
                    else -> v.volumen >=
                        plan.volumenRatioMinimo * media
                }
                volumenTexto = when (volumenAcompana) {
                    true -> "EL VOLUMEN ACOMPANA: LA " +
                        "VELA QUE CERRO SOBRE EL NIVEL " +
                        "TRAJO " + v.volumen +
                        " DE VOLUMEN REAL, AL MENOS " +
                        plan.volumenRatioMinimo +
                        " VECES LA MEDIA " + media +
                        " DE LAS " + previas.size +
                        " VELAS COMPLETAS PREVIAS"
                    false -> "EL VOLUMEN NO ACOMPANA: LA " +
                        "VELA CERRO SOBRE EL NIVEL CON " +
                        v.volumen + " DE VOLUMEN REAL, " +
                        "MENOS DE " +
                        plan.volumenRatioMinimo +
                        " VECES LA MEDIA " + media +
                        "; NO DISPARA Y SIGUE ESPERANDO"
                    null -> "SIN DATO DE VOLUMEN REAL " +
                        "SUFICIENTE PARA COMPROBAR (VELA " +
                        "SIN VOLUMEN O MENOS DE CINCO " +
                        "VELAS PREVIAS CON VOLUMEN): NO " +
                        "SE INVENTA LA CONFIRMACION Y " +
                        "SIGUE ESPERANDO"
                }
                if (volumenAcompana != true) {
                    motivoVolumen = volumenTexto
                    continue
                }
            } else {
                val previas = completas.filter {
                    it.tiempoEn < v.tiempoEn &&
                        it.volumen > 0 }.takeLast(20)
                val media = if (previas.size >= 5)
                    previas.map { it.volumen }.average()
                    else null
                volumenAcompana = if (v.volumen > 0 &&
                    media != null && media > 0)
                    v.volumen >= media else null
                volumenTexto = when (volumenAcompana) {
                    true -> "EL VOLUMEN ACOMPANA: " +
                        v.volumen + " FRENTE A LA MEDIA " +
                        media + " DE LAS VELAS PREVIAS"
                    false -> "EL VOLUMEN NO ACOMPANA: " +
                        v.volumen + " FRENTE A LA MEDIA " +
                        media + " DE LAS VELAS PREVIAS " +
                        "(SIN COMPROBACION ELEGIDA, EL " +
                        "DISPARO ES SOLO POR CIERRE)"
                    null -> "SIN DATO DE VOLUMEN REAL " +
                        "PARA DECIR SI ACOMPANA"
                }
            }
            val disparado = plan.copy(
                estado = Estado152.DISPARADO,
                disparadoEn = v.tiempoEn + dur,
                precioDisparo = v.cierre,
                ultimoCierre = v.cierre,
                ultimoCierreEn = v.tiempoEn + dur,
                motivoEspera = "")
            return Evaluacion152(disparado,
                "DISPARADO: PRIMER CIERRE COMPLETO DE " +
                    "VELA " + plan.temporalidad +
                    " QUE SUPERO EL NIVEL " +
                    precio152(plan.entrada) +
                    " (" + plan.fuenteNivel + ") CERRO EN " +
                    precio152(v.cierre) + " A LAS " +
                    hora152(v.tiempoEn + dur) +
                    "; NO FUE UNA MECHA, FUE EL CIERRE " +
                    "COMPLETO",
                0.0, 0.0, volumenAcompana, volumenTexto,
                mecha)
        }
        val ultimo = completas.lastOrNull()
        val distancia = ultimo?.let {
            if (plan.alcista) plan.entrada - it.cierre
            else it.cierre - plan.entrada }
        val distanciaPct = if (ultimo != null &&
            distancia != null && plan.entrada > 0)
            distancia / plan.entrada * 100.0 else null
        if (ahoraMs >= plan.expiraEn) {
            val expirado = plan.copy(
                estado = Estado152.EXPIRADO,
                expiradoEn = plan.expiraEn,
                ultimoCierre = ultimo?.cierre
                    ?: plan.ultimoCierre,
                ultimoCierreEn = ultimo?.let {
                    it.tiempoEn + dur }
                    ?: plan.ultimoCierreEn,
                motivoEspera = motivoVolumen)
            return Evaluacion152(expirado,
                "EXPIRADO: LLEGO EL CIERRE PLANO " +
                    plan.horaCierrePlano + " " +
                    plan.zonaCierrePlano + " (" +
                    hora152(plan.expiraEn) + ") SIN UN " +
                    "CIERRE COMPLETO DE VELA " +
                    plan.temporalidad + " QUE SUPERARA " +
                    "EL NIVEL " + precio152(plan.entrada) +
                    (if (mecha) "; HUBO MECHA QUE PINCHO " +
                        "EL NIVEL SIN CERRAR ENCIMA Y NO " +
                        "CONTO NUNCA" else "") +
                    (if (motivoVolumen.isNotBlank())
                        "; " + motivoVolumen else ""),
                distancia, distanciaPct, volumenAcompana,
                volumenTexto, mecha)
        }
        val esperando = plan.copy(
            ultimoCierre = ultimo?.cierre
                ?: plan.ultimoCierre,
            ultimoCierreEn = ultimo?.let { it.tiempoEn + dur }
                ?: plan.ultimoCierreEn,
            motivoEspera = motivoVolumen)
        val texto = if (ultimo == null)
            "ESPERANDO: TODAVIA NO HAY UN CIERRE " +
                "COMPLETO DE VELA " + plan.temporalidad +
                " DESDE QUE GUARDASTE EL PLAN; SIN DATO " +
                "NO SE INVENTA LA DISTANCIA AL NIVEL " +
                precio152(plan.entrada)
        else "ESPERANDO: EL ULTIMO CIERRE COMPLETO DE " +
            "VELA " + plan.temporalidad + " CERRO EN " +
            precio152(ultimo.cierre) + " A LAS " +
            hora152(ultimo.tiempoEn + dur) + ", A " +
            precio152(abs(distancia ?: 0.0)) + " (" +
            String.format(Locale.US, "%.3f",
                abs(distanciaPct ?: 0.0)) +
            " %) DEL NIVEL " + precio152(plan.entrada) +
            (if ((distancia ?: 0.0) > 0)
                " TODAVIA SIN SUPERARLO"
             else " YA DEL OTRO LADO PERO ESE CIERRE " +
                "FUE ANTES DE GUARDAR EL PLAN O SIN EL " +
                "VOLUMEN ELEGIDO") +
            (if (mecha) "; UNA MECHA PINCHO EL NIVEL " +
                "SIN CERRAR ENCIMA Y NO CUENTA NUNCA"
             else "") +
            (if (motivoVolumen.isNotBlank())
                "; " + motivoVolumen else "") +
            "; EXPIRA EN EL CIERRE PLANO " +
            plan.horaCierrePlano + " " +
            plan.zonaCierrePlano
        return Evaluacion152(esperando, texto, distancia,
            distanciaPct, volumenAcompana, volumenTexto,
            mecha)
    }

    // ---------- Persistencia en el telefono ----------
    private const val PREFS152 = "fenxi152_planes"
    private const val CLAVE152 = "planes_json"

    fun aJson152(plan: Plan152): JSONObject =
        JSONObject().apply {
            put("activoId", plan.activoId)
            put("simbolo", plan.simbolo)
            put("categoria", plan.categoria)
            put("alcista", plan.alcista)
            put("entrada", plan.entrada)
            put("fuenteNivel", plan.fuenteNivel)
            plan.rangoMaximo?.let { put("rangoMaximo", it) }
            plan.rangoMinimo?.let { put("rangoMinimo", it) }
            put("ventana", plan.ventanaEtiqueta)
            put("tipoStop", plan.tipoStop.name)
            put("stop", plan.stop)
            put("objetivoR", plan.objetivoR)
            put("objetivo", plan.objetivo)
            put("cierrePlano", plan.horaCierrePlano)
            put("zonaCierrePlano", plan.zonaCierrePlano)
            put("temporalidad", plan.temporalidad)
            put("comprobacionVolumen",
                plan.comprobacionVolumen)
            put("volumenRatio", plan.volumenRatioMinimo)
            plan.atr14?.let { put("atr14", it) }
            plan.diferencialReal?.let {
                put("diferencial", it) }
            put("creadoEn", plan.creadoEn)
            put("expiraEn", plan.expiraEn)
            put("estado", plan.estado.name)
            plan.disparadoEn?.let { put("disparadoEn", it) }
            plan.precioDisparo?.let {
                put("precioDisparo", it) }
            plan.expiradoEn?.let { put("expiradoEn", it) }
            plan.ultimoCierre?.let {
                put("ultimoCierre", it) }
            plan.ultimoCierreEn?.let {
                put("ultimoCierreEn", it) }
            put("motivoEspera", plan.motivoEspera)
            put("elegidoParaUso", plan.elegidoParaUso)
            put("notificadoEstado", plan.notificadoEstado)
        }

    fun desdeJson152(j: JSONObject): Plan152? =
        runCatching {
            Plan152(
                activoId = j.getString("activoId"),
                simbolo = j.optString("simbolo"),
                categoria = j.optString("categoria"),
                alcista = j.optBoolean("alcista", true),
                entrada = j.getDouble("entrada"),
                fuenteNivel = j.optString("fuenteNivel"),
                rangoMaximo = if (j.has("rangoMaximo"))
                    j.optDouble("rangoMaximo") else null,
                rangoMinimo = if (j.has("rangoMinimo"))
                    j.optDouble("rangoMinimo") else null,
                ventanaEtiqueta = j.optString("ventana"),
                tipoStop = runCatching {
                    TipoStop152.valueOf(
                        j.optString("tipoStop"))
                }.getOrDefault(
                    TipoStop152.PUNTO_MEDIO_RANGO),
                stop = j.getDouble("stop"),
                objetivoR = j.optDouble("objetivoR", 1.0),
                objetivo = j.getDouble("objetivo"),
                horaCierrePlano =
                    j.optString("cierrePlano", "15:55"),
                zonaCierrePlano =
                    j.optString("zonaCierrePlano"),
                temporalidad =
                    j.optString("temporalidad", "15M"),
                comprobacionVolumen =
                    j.optBoolean("comprobacionVolumen"),
                volumenRatioMinimo =
                    j.optDouble("volumenRatio", 1.0),
                atr14 = if (j.has("atr14"))
                    j.optDouble("atr14") else null,
                diferencialReal = if (j.has("diferencial"))
                    j.optDouble("diferencial") else null,
                creadoEn = j.optLong("creadoEn"),
                expiraEn = j.optLong("expiraEn"),
                estado = runCatching {
                    Estado152.valueOf(j.optString("estado"))
                }.getOrDefault(Estado152.ESPERANDO),
                disparadoEn = if (j.has("disparadoEn"))
                    j.optLong("disparadoEn") else null,
                precioDisparo = if (j.has("precioDisparo"))
                    j.optDouble("precioDisparo") else null,
                expiradoEn = if (j.has("expiradoEn"))
                    j.optLong("expiradoEn") else null,
                ultimoCierre = if (j.has("ultimoCierre"))
                    j.optDouble("ultimoCierre") else null,
                ultimoCierreEn = if (j.has("ultimoCierreEn"))
                    j.optLong("ultimoCierreEn") else null,
                motivoEspera = j.optString("motivoEspera"),
                elegidoParaUso =
                    j.optBoolean("elegidoParaUso", true),
                notificadoEstado =
                    j.optString("notificadoEstado"))
        }.getOrNull()

    fun cargarTodos152(ctx: Context): List<Plan152> {
        val texto = ctx.getSharedPreferences(PREFS152,
            Context.MODE_PRIVATE).getString(CLAVE152, null)
            ?: return emptyList()
        return runCatching {
            val arr = JSONArray(texto)
            (0 until arr.length()).mapNotNull {
                desdeJson152(arr.getJSONObject(it)) }
        }.getOrDefault(emptyList())
    }

    fun guardarTodos152(ctx: Context,
                        planes: List<Plan152>) {
        ctx.getSharedPreferences(PREFS152,
            Context.MODE_PRIVATE).edit().putString(
            CLAVE152, JSONArray(planes.map {
                aJson152(it) }).toString()).apply()
    }

    /** Guarda el plan como un solo objeto por activo:
     *  reemplaza el anterior de ese activo, sin duplicar
     *  planes contradictorios. */
    fun guardar152(ctx: Context, plan: Plan152) {
        guardarTodos152(ctx, cargarTodos152(ctx)
            .filter { it.activoId != plan.activoId } +
            plan)
    }

    fun borrar152(ctx: Context, activoId: String) {
        guardarTodos152(ctx, cargarTodos152(ctx)
            .filter { it.activoId != activoId })
    }

    fun planDe152(ctx: Context,
                  activoId: String): Plan152? =
        cargarTodos152(ctx)
            .firstOrNull { it.activoId == activoId }

    /** Plan guardado que Dujani eligio usar en la
     *  maquina del tiempo, el tamano, el riesgo y las
     *  alertas; null si no hay o no lo eligio. */
    fun elegido152(ctx: Context,
                   activoId: String): Plan152? =
        planDe152(ctx, activoId)
            ?.takeIf { it.elegidoParaUso }

    /** El mismo plan guardado en el formato que ya usa
     *  la maquina del tiempo, sin recalcular numeros. */
    fun plan149De152(plan: Plan152,
                     precioReferencia: Double):
            MaquinaTiempo149.Plan149 =
        MaquinaTiempo149.Plan149(plan.alcista,
            plan.entrada, plan.objetivo, plan.stop,
            if (precioReferencia > 0) precioReferencia
            else plan.entrada)

    /** Declara si el plan elegible difiere del plan ya
     *  implementado de senalIA39. */
    fun difiereDeSenal152(plan: Plan152,
                          senal: SenalIA39?): String {
        if (senal == null) return "SIN SENAL IA39 CON " +
            "DATO REAL AHORA PARA COMPARAR; EL PLAN " +
            "GUARDADO MANDA EN MAQUINA DEL TIEMPO, " +
            "TAMANO, RIESGO Y ALERTAS PORQUE TU LO " +
            "ELEGISTE"
        val difiere = plan.alcista != senal.alcista ||
            abs(plan.entrada - senal.entrada) >
                plan.entrada * 0.0005 ||
            abs(plan.stop - senal.stopLoss) >
                plan.stop * 0.0005 ||
            abs(plan.objetivo - senal.objetivo) >
                plan.objetivo * 0.0005
        return if (difiere)
            "EL PLAN ELEGIBLE GUARDADO DIFIERE DEL PLAN " +
                "DE LA SENAL IA39 (ENTRADA " +
                precio152(senal.entrada) + ", OBJETIVO " +
                precio152(senal.objetivo) + ", STOP " +
                precio152(senal.stopLoss) + "); COMO TU " +
                "LO ELEGISTE, LA MAQUINA DEL TIEMPO, EL " +
                "TAMANO, EL RIESGO Y LAS ALERTAS USAN EL " +
                "PLAN GUARDADO, UN SOLO OBJETO, SIN " +
                "DUPLICAR PLANES CONTRADICTORIOS"
        else "EL PLAN ELEGIBLE GUARDADO COINCIDE CON EL " +
            "PLAN DE LA SENAL IA39; ES EL MISMO PLAN EN " +
            "LA TARJETA, LA MAQUINA DEL TIEMPO, EL " +
            "TAMANO, EL RIESGO Y LAS ALERTAS"
    }

    /**
     * Complemento en ese mismo momento con la IA, los 31
     * algoritmos de mercado, los 50 de noticias e
     * internos, los indicadores, el aprendizaje y las
     * noticias relevantes, reusando el consenso por
     * grupos de Complemento128 sin contar dos veces la
     * misma evidencia: dice si el consenso completo apoya,
     * contradice o todavia no tiene datos suficientes, si
     * el volumen acompana y si hay una noticia que pueda
     * mover el activo. Ni una mecha, ni una noticia, ni
     * una opinion de la IA se convierte en confirmacion:
     * el disparo sale solo del cierre completo de vela.
     */
    fun complemento152(plan: Plan152,
                       complemento: Complemento128.Resultado?,
                       modoIA: String, iaDetalle: String,
                       volumenTexto: String,
                       noticiaTexto: String): List<String> {
        val comp = MaquinaTiempo149.complementar149(
            plan149De152(plan, plan.entrada), complemento,
            modoIA, iaDetalle)
        val lineas = mutableListOf<String>()
        lineas += when (comp.acompana) {
            true -> "EL CONSENSO COMPLETO APOYA EL " +
                "PLAN: " + comp.texto
            false -> "EL CONSENSO COMPLETO CONTRADICE " +
                "EL PLAN: " + comp.texto
            null -> "EL CONSENSO COMPLETO TODAVIA NO " +
                "TIENE DATOS SUFICIENTES O ESTA PAREJO: " +
                comp.texto
        }
        lineas += volumenTexto
        lineas += noticiaTexto
        comp.evidencias.forEach { lineas += "EVIDENCIA · $it" }
        comp.riesgos.forEach { lineas += "RIESGO · $it" }
        comp.faltantes.forEach { lineas += "FALTA · $it" }
        lineas += "NI UNA MECHA, NI UNA NOTICIA, NI UNA " +
            "OPINION DE LA IA ES UNA CONFIRMACION: EL " +
            "DISPARO SALE SOLO DEL PRIMER CIERRE " +
            "COMPLETO DE VELA QUE SUPERE EL NIVEL" +
            (if (plan.comprobacionVolumen)
                " CON EL VOLUMEN REAL ELEGIDO" else "")
        return lineas
    }

    /** Texto de noticia que puede mover el activo desde
     *  los expedientes reales ya cargados. */
    fun noticia152(state: UiState, def: AssetDef): String {
        val noticias = state.expedientes.filter { ex ->
            def.id in ex.activos ||
                ex.titulo.contains(def.simbolo, true) ||
                ex.titulo.contains(def.nombre, true) }
        if (noticias.isEmpty()) return
            "SIN NOTICIA RELEVANTE DE " + def.simbolo +
                " EN LOS EXPEDIENTES REALES CARGADOS " +
                "AHORA; NINGUNA NOTICIA MUEVE ESTE PLAN " +
                "SEGUN LO QUE HAY, Y NO SE INVENTA UNA"
        val reciente = noticias.maxByOrNull {
            it.ultimaPublicacionEn }!!
        val horas = (System.currentTimeMillis() -
            reciente.ultimaPublicacionEn) / 3600_000L
        return "HAY " + noticias.size + " NOTICIA(S) " +
            "RELEVANTE(S) DE " + def.simbolo +
            " QUE PUEDEN MOVER EL ACTIVO; LA MAS " +
            "RECIENTE HACE " + horas + " H: «" +
            reciente.titulo + "» · TONO " +
            reciente.tono.uppercase() + " · ESTADO " +
            reciente.estado.name + "; LA NOTICIA AVISA " +
            "DEL RIESGO, NUNCA CONFIRMA EL DISPARO"
    }

    /**
     * Vigilancia en el segundo plano ya existente (cada
     * minuto, sin duplicar servicios): evalua cada plan
     * esperando con velas reales de su temporalidad,
     * guarda la transicion y avisa una por una con la
     * notificacion completa ya existente solo cuando el
     * aviso es de importancia (disparado o expirado;
     * esperando no notifica). En segundo plano el
     * complemento usa indicadores, algoritmos y
     * aprendizaje reales de las velas y declara que
     * noticias e IA reciente no estan cargadas ahi.
     */
    suspend fun cicloSegundoPlano152(ctx: Context,
            quotes: List<Quote>): Int {
        val planes = cargarTodos152(ctx)
        if (planes.none {
                it.estado == Estado152.ESPERANDO }) return 0
        var avisos = 0
        val actualizados = planes.map { plan ->
            if (plan.estado != Estado152.ESPERANDO)
                return@map plan
            val def = ACTIVOS.firstOrNull {
                it.id == plan.activoId }
                ?: return@map plan
            val velas = runCatching {
                Red.velasTemporalidad(def,
                    plan.temporalidad) }
                .getOrDefault(emptyList())
            if (velas.isEmpty() &&
                System.currentTimeMillis() < plan.expiraEn)
                return@map plan
            val ev = evaluar152(plan, velas,
                System.currentTimeMillis())
            var nuevo = ev.plan
            if (nuevo.estado != Estado152.ESPERANDO &&
                nuevo.notificadoEstado !=
                    nuevo.estado.name) {
                val q = quotes.firstOrNull {
                    it.assetId == plan.activoId }
                val serie = q?.serie?.filter { it > 0 }
                    ?: velas.map { it.cierre }
                val complemento = runCatching {
                    val resultados = Algoritmos31.calcular(
                        serie, velas, null,
                        quotes.filter {
                            it.assetId != plan.activoId }
                            .map { it.serie }
                            .filter { it.size >= 30 },
                        null, null)
                    val voto = Indicadores121.voto(
                        velas.map { VelaOHLCV(it.tiempoEn,
                            it.apertura, it.maximo,
                            it.minimo, it.cierre,
                            if (it.volumen > 0)
                                it.volumen else null) })
                    Complemento128.calcular(
                        indicadores = voto.componentes,
                        algoritmos = resultados,
                        noticiasDetalle = "EN SEGUNDO " +
                            "PLANO NO ESTAN CARGADOS LOS " +
                            "EXPEDIENTES DE NOTICIAS",
                        iaDetalle = "EN SEGUNDO PLANO NO " +
                            "HAY ANALISIS IA RECIENTE " +
                            "CARGADO",
                        aprendizaje = listOf(
                            AprendizajeAvanzado91
                                .transformerProfundo(serie),
                            AprendizajeAvanzado91
                                .refuerzoProfundo(serie),
                            AprendizajeAvanzado91
                                .autosupervisado(serie),
                            AprendizajeAvanzado91
                                .federadoLocal(resultados
                                    .mapNotNull {
                                        it.puntuacion })))
                }.getOrNull()
                val texto = ev.texto + "\n" +
                    complemento152(nuevo, complemento,
                        "AUTOMATICO", "", ev.volumenTexto,
                        "SIN EXPEDIENTES DE NOTICIAS " +
                            "CARGADOS EN SEGUNDO PLANO; " +
                            "REVISA NOTICIAS AL ABRIR LA " +
                            "APLICACION")
                        .joinToString("\n")
                Alertas101.notificarPlan152(ctx,
                    "FĒNXĪ · TEMPORIZADOR " +
                        nuevo.estado.nombre + " · " +
                        nuevo.simbolo,
                    texto, nuevo)
                avisos++
                nuevo = nuevo.copy(
                    notificadoEstado = nuevo.estado.name)
            }
            nuevo
        }
        if (actualizados != planes)
            guardarTodos152(ctx, actualizados)
        return avisos
    }
}

/** Def real de un plan guardado, del universo seguido. */
fun defDePlan152(plan: PlanSalida152.Plan152): AssetDef? =
    ACTIVOS.firstOrNull { it.id == plan.activoId }
        ?: SelectorMercadoCore.universo71()
            .map { it.second }
            .firstOrNull { it.id == plan.activoId }

/**
 * Panel industrial del plan de salida elegible y el
 * temporizador de entrada en la tarjeta de Senales (y
 * compacto en Alertas): placas con relieve y colores
 * existentes, titulos 15 y descripciones/numeros 12.
 * Descarga velas reales de cinco minutos para el rango
 * de quince, velas reales de la temporalidad elegida
 * para el ATR y el temporizador, y el libro real para el
 * diferencial; sin dato lo declara en rojo, no inventa.
 */
@Composable
fun PanelPlan152(state: UiState, def: AssetDef,
                 compacto: Boolean = false) {
    val ctx = LocalContext.current
    val temporalidad = TemporalidadPersistente143.actual
    var refresco by remember(def.id) {
        mutableIntStateOf(0) }
    var velas5 by remember(def.id) {
        mutableStateOf<List<Vela>>(emptyList()) }
    var velasTf by remember(def.id, temporalidad) {
        mutableStateOf<List<Vela>>(emptyList()) }
    var libro by remember(def.id) {
        mutableStateOf<List<Indicadores121.NivelLibro>>(
            emptyList()) }
    var cargando by remember(def.id) {
        mutableStateOf(true) }
    LaunchedEffect(def.id, temporalidad) {
        cargando = true
        velas5 = withContext(Dispatchers.IO) {
            runCatching { Red.velasTemporalidad(def, "5M") }
                .getOrDefault(emptyList()) }
        velasTf = withContext(Dispatchers.IO) {
            runCatching {
                Red.velasTemporalidad(def, temporalidad) }
                .getOrDefault(emptyList()) }
        libro = withContext(Dispatchers.IO) {
            runCatching { Red.mapaCalor121(def) }
                .getOrDefault(emptyList()) }
        cargando = false
        // Temporizador vivo mientras miras la tarjeta:
        // reevalua cada minuto con velas frescas, igual
        // que el segundo plano ya existente.
        while (true) {
            delay(60_000L)
            velasTf = withContext(Dispatchers.IO) {
                runCatching {
                    Red.velasTemporalidad(def,
                        temporalidad) }
                    .getOrDefault(velasTf) }
            refresco++
        }
    }
    val q = state.quotes[def.id]
    val senal = senalIA39(def, q)
    val guardado = remember(def.id, refresco) {
        PlanSalida152.planDe152(ctx, def.id) }
    // Evaluacion del temporizador con las velas reales
    // de la temporalidad guardada en el plan; la
    // transicion se persiste y se avisa una por una solo
    // si es de importancia (disparado o expirado).
    val evaluacion = remember(guardado, velasTf,
        refresco) {
        guardado?.let { plan ->
            val velasPlan = if (plan.temporalidad ==
                temporalidad) velasTf
                else velasParaMaquina149(q,
                    plan.temporalidad).first
            if (velasPlan.isEmpty() &&
                System.currentTimeMillis() < plan.expiraEn)
                null
            else PlanSalida152.evaluar152(plan, velasPlan,
                System.currentTimeMillis())
        }
    }
    LaunchedEffect(evaluacion?.plan) {
        val ev = evaluacion ?: return@LaunchedEffect
        val antes = PlanSalida152.planDe152(ctx, def.id)
        if (antes != null && ev.plan != antes) {
            var nuevo = ev.plan
            if (nuevo.estado !=
                    PlanSalida152.Estado152.ESPERANDO &&
                nuevo.notificadoEstado !=
                    nuevo.estado.name) {
                Alertas101.notificarPlan152(ctx,
                    "FĒNXĪ · TEMPORIZADOR " +
                        nuevo.estado.nombre + " · " +
                        nuevo.simbolo,
                    ev.texto + "\n" + ev.volumenTexto +
                        "\n" + PlanSalida152.noticia152(
                            state, def),
                    nuevo)
                nuevo = nuevo.copy(
                    notificadoEstado = nuevo.estado.name)
            }
            PlanSalida152.guardar152(ctx, nuevo)
        }
    }
    // Complemento conjunto ya existente en segundo plano.
    val serie = cierres43(state, def.id)
    val velasComp = if (velasTf.isNotEmpty()) velasTf
        else q?.velas ?: emptyList()
    val noticiasActivo = state.expedientes.filter { ex ->
        def.id in ex.activos ||
            ex.titulo.contains(def.simbolo, true) ||
            ex.titulo.contains(def.nombre, true) }
    fun impacto152(soloVerificadas: Boolean): Double? {
        val lista = if (soloVerificadas)
            noticiasActivo.filter {
                it.estado.name == "CONFIRMADA" ||
                    it.estado.name == "PARCIAL" ||
                    it.estado.name == "DESMENTIDA" }
            else noticiasActivo
        if (lista.isEmpty()) return null
        var suma = 0.0; var peso = 0.0
        lista.forEach { ex ->
            val tono = when (ex.tono) {
                "Positivo" -> 1.0
                "Negativo" -> -1.0
                else -> 0.0 }
            val w = when (ex.estado.name) {
                "CONFIRMADA" -> 2.0
                "PARCIAL" -> 1.0
                "DESMENTIDA" -> -1.0
                else -> 0.5 }
            suma += tono * w; peso += abs(w)
        }
        return if (peso == 0.0) null
            else suma / peso * 100
    }
    val clave152 = "plan152|" + def.id + "|" +
        serie.size + "|" +
        (serie.lastOrNull()?.times(1000)?.toLong() ?: 0L) +
        "|" + velasComp.size + "|" +
        state.miedoCodicia?.valor + "|" +
        noticiasActivo.size + "|" +
        (q?.actualizadoEn ?: 0L)
    val complemento = calculoSegundoPlano92(clave152,
        null as Complemento128.Resultado?) {
        val resultados = Algoritmos31.calcular(serie,
            velasComp, state.miedoCodicia?.valor,
            state.quotes.values
                .filter { it.assetId != def.id }
                .map { it.serie }
                .filter { it.size >= 30 },
            impacto152(false), impacto152(true))
        val voto = Indicadores121.voto(
            velasComp.map { VelaOHLCV(it.tiempoEn,
                it.apertura, it.maximo, it.minimo,
                it.cierre,
                if (it.volumen > 0) it.volumen
                else null) })
        val ia = state.iaAnalisis?.takeIf {
            it.assetId == def.id &&
                System.currentTimeMillis() -
                    it.generadoEn < 2L * 3600_000 }
        Complemento128.calcular(
            indicadores = voto.componentes,
            algoritmos = resultados,
            noticiasImpacto = impacto152(false),
            noticiasDetalle = if (noticiasActivo.isEmpty())
                "SIN NOTICIAS RELEVANTES DE " +
                    def.simbolo
            else noticiasActivo.size.toString() +
                " NOTICIA(S) DEL ACTIVO",
            iaPuntuacion = ia?.puntuacion?.toDouble(),
            iaDetalle = ia?.let {
                it.proveedor + " · " + it.modelo +
                    " · " + it.sesgo } ?: "",
            aprendizaje = listOf(
                AprendizajeAvanzado91
                    .transformerProfundo(serie),
                AprendizajeAvanzado91
                    .refuerzoProfundo(serie),
                AprendizajeAvanzado91
                    .autosupervisado(serie),
                AprendizajeAvanzado91
                    .federadoLocal(resultados
                        .mapNotNull { it.puntuacion })),
            miedoCodicia = state.miedoCodicia?.valor)
    }
    val ia = state.iaAnalisis?.takeIf {
        it.assetId == def.id &&
            System.currentTimeMillis() - it.generadoEn <
                2L * 3600_000 }
    val ahora = System.currentTimeMillis()
    val rango = PlanSalida152.rango152(def.categoria,
        velas5, ahora)
    val atr = PlanSalida152.atr14_152(velasTf,
        temporalidad, ahora)
    val diferencial = PlanSalida152.diferencial152(libro)

    // Editables con valores por defecto declarados; si ya
    // hay plan guardado arrancan de ese mismo objeto.
    var alcista by remember(def.id, guardado?.creadoEn) {
        mutableStateOf(guardado?.alcista
            ?: senal?.alcista ?: true) }
    var tipoStop by remember(def.id, guardado?.creadoEn) {
        mutableStateOf(guardado?.tipoStop
            ?: PlanSalida152.TipoStop152
                .PUNTO_MEDIO_RANGO) }
    var objetivoR by remember(def.id, guardado?.creadoEn) {
        mutableStateOf(guardado?.objetivoR ?: 1.0) }
    var nivelTexto by remember(def.id,
        guardado?.creadoEn) { mutableStateOf("") }
    var stopTexto by remember(def.id,
        guardado?.creadoEn) { mutableStateOf("") }
    var porcentajeTexto by remember(def.id) {
        mutableStateOf("1.0") }
    var multiploTexto by remember(def.id) {
        mutableStateOf("1.0") }
    var cierreTexto by remember(def.id,
        guardado?.creadoEn) {
        mutableStateOf(guardado?.horaCierrePlano
            ?: if (def.categoria == Categoria.ACCIONES ||
                def.categoria == Categoria.INDICES)
                "15:55" else "14:55") }
    var conVolumen by remember(def.id,
        guardado?.creadoEn) {
        mutableStateOf(guardado?.comprobacionVolumen
            ?: false) }
    var ratioTexto by remember(def.id,
        guardado?.creadoEn) {
        mutableStateOf((guardado?.volumenRatioMinimo
            ?: 1.0).toString()) }
    var elegido by remember(def.id, guardado?.creadoEn) {
        mutableStateOf(guardado?.elegidoParaUso ?: true) }
    var mensaje by remember(def.id) {
        mutableStateOf<String?>(null) }
    var motivoAbierto by remember(def.id) {
        mutableStateOf(false) }

    val previo = PlanSalida152.construir152(
        def = def, alcista = alcista, rango = rango,
        nivelPropio = nivelTexto.toDoubleOrNull(),
        tipoStop = tipoStop,
        stopPropio = stopTexto.toDoubleOrNull(),
        porcentajeStop = porcentajeTexto.toDoubleOrNull()
            ?: 0.0,
        multiploAtr = multiploTexto.toDoubleOrNull() ?: 0.0,
        atr14 = atr, objetivoR = objetivoR,
        horaCierrePlano = cierreTexto,
        temporalidad = temporalidad,
        comprobacionVolumen = conVolumen,
        volumenRatioMinimo = ratioTexto.toDoubleOrNull()
            ?: 1.0,
        diferencial = diferencial, ahoraMs = ahora,
        elegidoParaUso = elegido)

    Placa43(Modifier.fillMaxWidth(),
        acento = when (guardado?.estado) {
            PlanSalida152.Estado152.DISPARADO -> Verde43
            PlanSalida152.Estado152.EXPIRADO -> Rojo43
            else -> Ambar41 }) { Column(
        verticalArrangement =
            Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment =
            Alignment.CenterVertically) {
            Text("PLAN DE SALIDA Y TEMPORIZADOR",
                color = Ambar41, fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f))
            Text((guardado?.estado?.nombre
                ?: "SIN PLAN") + " · " + temporalidad,
                color = when (guardado?.estado) {
                    PlanSalida152.Estado152.DISPARADO ->
                        Verde43
                    PlanSalida152.Estado152.EXPIRADO ->
                        Rojo43
                    else -> Suave43 },
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold)
        }
        Text("EL PLAN QUEDA GUARDADO COMO UN SOLO " +
            "OBJETO COMPLETO Y LO USAN LA MAQUINA DEL " +
            "TIEMPO, EL TAMANO, EL RIESGO Y LAS ALERTAS " +
            "CUANDO TU LO ELIGES. EL TEMPORIZADOR VIGILA " +
            "VELA A VELA EN LA TEMPORALIDAD ELEGIDA " +
            temporalidad + ", PERSISTENTE Y TAMBIEN EN " +
            "SEGUNDO PLANO CADA MINUTO; SOLO CUENTA EL " +
            "CIERRE COMPLETO DE VELA, NUNCA UNA MECHA.",
            color = Suave43, fontSize = 12.sp)
        if (cargando) Text("CARGANDO VELAS REALES DE " +
            "CINCO MINUTOS PARA EL RANGO, VELAS " +
            temporalidad + " PARA EL ATR Y EL " +
            "TEMPORIZADOR, Y EL LIBRO REAL PARA EL " +
            "DIFERENCIAL…", color = Ambar41,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold)
        if (guardado != null) {
            Row(horizontalArrangement =
                Arrangement.spacedBy(9.dp)) {
                Dato43("ENTRADA / NIVEL",
                    PlanSalida152.precio152(
                        guardado.entrada),
                    Modifier.weight(1f))
                Dato43("STOP " + guardado.tipoStop.name
                    .replace("_", " "),
                    PlanSalida152.precio152(guardado.stop),
                    Rojo43, Modifier.weight(1f))
                Dato43("OBJETIVO " +
                    guardado.objetivoR.toInt() + "R",
                    PlanSalida152.precio152(
                        guardado.objetivo),
                    Verde43, Modifier.weight(1f))
            }
            Text(guardado.resumen152() + " · " +
                guardado.fuenteNivel + " · " +
                guardado.ventanaEtiqueta,
                color = Crema42, fontSize = 12.sp)
            Text(PlanSalida152.difiereDeSenal152(
                guardado, senal),
                color = Suave43, fontSize = 12.sp)
            if (guardado.temporalidad != temporalidad)
                Text("EL PLAN GUARDADO VIGILA EN " +
                    guardado.temporalidad + " Y TU " +
                    "TEMPORALIDAD ELEGIDA AHORA ES " +
                    temporalidad + "; VUELVE A GUARDAR " +
                    "EL PLAN PARA CAMBIARLO DE " +
                    "TEMPORALIDAD, NO SE CAMBIA SOLO",
                    color = Ambar41, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
            val ev = evaluacion
            if (ev == null) {
                Chip43("PRÓXIMAMENTE · SIN VELAS REALES " +
                    guardado.temporalidad + " TODAVIA",
                    color = Rojo43,
                    modifier = Modifier.fillMaxWidth()) {
                    motivoAbierto = !motivoAbierto }
                if (motivoAbierto) Text(
                    "SIN DATO: LA FUENTE NO DIO VELAS " +
                        "REALES DE ESA TEMPORALIDAD EN " +
                        "ESTE MOMENTO; EL TEMPORIZADOR " +
                        "SIGUE GUARDADO Y EL SEGUNDO " +
                        "PLANO LO REINTENTA CADA MINUTO",
                    color = Rojo43, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
            } else {
                Text(ev.texto, color = when (
                    ev.plan.estado) {
                    PlanSalida152.Estado152.DISPARADO ->
                        Verde43
                    PlanSalida152.Estado152.EXPIRADO ->
                        Rojo43
                    else -> Crema42 },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
                PlanSalida152.complemento152(ev.plan,
                    complemento, state.ajustes.modoIA,
                    ia?.let {
                        it.proveedor + " · " + it.modelo +
                            " · " + it.modoUsado + " · " +
                            it.sesgo + " · CONFIANZA IA " +
                            it.confianza + " %"
                    } ?: "", ev.volumenTexto,
                    PlanSalida152.noticia152(state, def))
                    .forEach { linea ->
                        Text(linea, color = when {
                            linea.startsWith("RIESGO") ->
                                Rojo43
                            linea.startsWith("FALTA") ->
                                Rojo43
                            linea.contains("APOYA") ->
                                Verde43
                            linea.contains("CONTRADICE") ->
                                Rojo43
                            else -> Suave43 },
                            fontSize = 12.sp) }
            }
            if (compacto) return@Column
            Chip43("BORRAR EL PLAN GUARDADO DE " +
                def.simbolo, color = Rojo43,
                modifier = Modifier.fillMaxWidth()) {
                PlanSalida152.borrar152(ctx, def.id)
                mensaje = "PLAN BORRADO; LA MAQUINA " +
                    "DEL TIEMPO, EL TAMANO, EL RIESGO Y " +
                    "LAS ALERTAS VUELVEN AL PLAN DE LA " +
                    "SENAL IA39"
                refresco++
            }
        } else if (compacto) {
            Text("SIN PLAN GUARDADO PARA " + def.simbolo +
                ": GUARDALO EN SENALES Y EL TEMPORIZADOR " +
                "LO VIGILA AQUI Y EN SEGUNDO PLANO",
                color = Suave43, fontSize = 12.sp)
            return@Column
        }
        // Editores del plan elegible.
        Text("EDITAR EL PLAN ELEGIBLE",
            color = Ambar41, fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold)
        Text("VALORES POR DEFECTO DECLARADOS: STOP EN " +
            "EL PUNTO MEDIO DEL RANGO, OBJETIVO 1R, " +
            "PORCENTAJE 1.0 %, MULTIPLO ATR 1.0, CIERRE " +
            "PLANO " + cierreTexto + " " +
            PlanSalida152.zona152(def.categoria) +
            ", SIN COMPROBACION DE VOLUMEN Y PLAN " +
            "ELEGIDO PARA USARSE EN TODO. CAMBIALOS " +
            "ANTES DE GUARDAR.",
            color = Suave43, fontSize = 12.sp)
        Row(horizontalArrangement =
            Arrangement.spacedBy(7.dp)) {
            Chip43("ALCISTA", elegido = alcista,
                color = Verde43,
                modifier = Modifier.weight(1f)) {
                alcista = true }
            Chip43("BAJISTA", elegido = !alcista,
                color = Rojo43,
                modifier = Modifier.weight(1f)) {
                alcista = false }
            Chip43("OBJETIVO 1R", elegido =
                objetivoR < 1.5,
                modifier = Modifier.weight(1f)) {
                objetivoR = 1.0 }
            Chip43("OBJETIVO 2R", elegido =
                objetivoR >= 1.5,
                modifier = Modifier.weight(1f)) {
                objetivoR = 2.0 }
        }
        PlanSalida152.TipoStop152.entries.forEach { t ->
            Chip43("STOP: " + t.nombre,
                elegido = tipoStop == t,
                modifier = Modifier.fillMaxWidth()) {
                tipoStop = t }
            if (tipoStop == t) Text(t.descripcion
                .uppercase(), color = Suave43,
                fontSize = 12.sp)
        }
        Campo152(nivelTexto, { nivelTexto = it },
            "NIVEL / ENTRADA ELEGIDA POR TI (VACIO = " +
                "EXTREMO DEL RANGO DE 15 MINUTOS)")
        if (tipoStop == PlanSalida152.TipoStop152
                .PRECIO_PROPIO)
            Campo152(stopTexto, { stopTexto = it },
                "TU PRECIO PROPIO DE STOP")
        if (tipoStop == PlanSalida152.TipoStop152
                .PORCENTAJE_ENTRADA)
            Campo152(porcentajeTexto,
                { porcentajeTexto = it },
                "PORCENTAJE BAJO LA ENTRADA (SOBRE EN " +
                    "BAJISTA)")
        if (tipoStop == PlanSalida152.TipoStop152
                .MULTIPLO_ATR14)
            Campo152(multiploTexto,
                { multiploTexto = it },
                "MULTIPLO DEL ATR DE CATORCE VELAS")
        Campo152(cierreTexto, { cierreTexto = it },
            "HORA DE CIERRE PLANO HH:MM " +
                PlanSalida152.zona152(def.categoria))
        Row(verticalAlignment =
            Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("COMPROBACION DE VOLUMEN",
                    color = Crema42, fontSize = 15.sp,
                    fontWeight = FontWeight.Bold)
                Text("SOLO DISPARA SI EL VOLUMEN REAL " +
                    "DE LA VELA QUE CIERRA SOBRE EL " +
                    "NIVEL ACOMPANA", color = Suave43,
                    fontSize = 12.sp)
            }
            Interruptor43(conVolumen) { conVolumen = it }
        }
        if (conVolumen) Campo152(ratioTexto,
            { ratioTexto = it },
            "VOLUMEN MINIMO EN VECES LA MEDIA PREVIA")
        Row(verticalAlignment =
            Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("USAR ESTE PLAN EN TODO",
                    color = Crema42, fontSize = 15.sp,
                    fontWeight = FontWeight.Bold)
                Text("MAQUINA DEL TIEMPO, TAMANO, " +
                    "RIESGO Y ALERTAS USAN ESTE OBJETO " +
                    "GUARDADO", color = Suave43,
                    fontSize = 12.sp)
            }
            Interruptor43(elegido) { elegido = it }
        }
        previo.lineas.forEach { linea ->
            Text(linea, color = when {
                linea.startsWith("RECHAZADO") -> Rojo43
                linea.startsWith("SIN DATO") -> Rojo43
                linea.startsWith("AVISO") -> Ambar41
                else -> Suave43 },
                fontSize = 12.sp,
                fontWeight = if (linea.startsWith(
                        "RECHAZADO"))
                    FontWeight.Bold else FontWeight.Normal)
        }
        if (previo.plan == null) Chip43(
            "PRÓXIMAMENTE · PLAN RECHAZADO, TOCA PARA " +
                "VER EL MOTIVO", color = Rojo43,
            modifier = Modifier.fillMaxWidth()) {
            motivoAbierto = !motivoAbierto }
        if (motivoAbierto && previo.plan == null)
            previo.rechazos.forEach {
                Text(it, color = Rojo43, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold) }
        Boton43("GUARDAR EL PLAN Y ARRANCAR EL " +
            "TEMPORIZADOR") {
            val plan = previo.plan
            if (plan == null) {
                mensaje = "NO SE GUARDO: " +
                    previo.rechazos.joinToString(" · ")
                motivoAbierto = true
            } else {
                PlanSalida152.guardar152(ctx, plan)
                mensaje = "PLAN GUARDADO COMO UN SOLO " +
                    "OBJETO Y TEMPORIZADOR ESPERANDO EN " +
                    plan.temporalidad + ": " +
                    plan.resumen152()
                refresco++
            }
        }
        mensaje?.let {
            Text(it, color = Ambar41, fontSize = 12.sp,
                fontWeight = FontWeight.Bold) }
    } }
}

@Composable
fun Campo152(valor: String, alCambiar: (String) -> Unit,
             etiqueta: String) {
    OutlinedTextField(value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) }, singleLine = true,
        modifier = Modifier.fillMaxWidth()
            .altoMinContorno69(56f))
}

/**
 * Temporizadores guardados en Alertas: el mismo objeto
 * y el mismo estado que en Senales, uno por activo,
 * vigilados tambien en segundo plano cada minuto.
 */
@Composable
fun PanelPlanesAlertas152(state: UiState) {
    val ctx = LocalContext.current
    var refresco by remember { mutableIntStateOf(0) }
    val planes = remember(refresco) {
        PlanSalida152.cargarTodos152(ctx) }
    Etiqueta43("PLANES Y TEMPORIZADORES DE ENTRADA",
        Ambar41, 13)
    if (planes.isEmpty()) {
        Placa43(Modifier.fillMaxWidth()) { Column(
            verticalArrangement =
                Arrangement.spacedBy(6.dp)) {
            Text("SIN PLANES GUARDADOS TODAVIA",
                color = Ambar41, fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold)
            Text("GUARDA EL PLAN DE SALIDA ELEGIBLE EN " +
                "LA TARJETA DE SENALES Y AQUI VERAS SU " +
                "TEMPORIZADOR ESPERANDO, DISPARADO O " +
                "EXPIRADO, VIGILADO TAMBIEN EN SEGUNDO " +
                "PLANO CADA MINUTO CON LA NOTIFICACION " +
                "COMPLETA SOLO EN AVISOS DE IMPORTANCIA",
                color = Suave43, fontSize = 12.sp)
        } }
        return
    }
    planes.forEach { plan ->
        val def = defDePlan152(plan)
        if (def == null) Placa43(
            Modifier.fillMaxWidth()) { Column {
            Text(plan.resumen152(), color = Crema42,
                fontSize = 12.sp)
            Text("SIN DATO DEL ACTIVO EN EL UNIVERSO " +
                "SEGUIDO AHORA; EL PLAN SIGUE GUARDADO",
                color = Rojo43, fontSize = 12.sp)
        } }
        else PanelPlan152(state, def, compacto = true)
    }
    Chip43("ACTUALIZAR TEMPORIZADORES",
        modifier = Modifier.fillMaxWidth()) { refresco++ }
}
