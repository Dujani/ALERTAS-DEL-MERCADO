// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.trading

import com.dujani.fenxi.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.nucleo.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

/**
 * Fase 154, punto cinco: REGLAS DE RIESGO QUE FALTAN en
 * Auto Trading, complementadas con la IA y con todos los
 * algoritmos. Al motor de riesgo que ya bloquea con el
 * motivo escrito (Motor52.motivosRiesgo) se le suman el
 * limite de operaciones por dia contando las ya colocadas
 * hoy en papel, la ventana horaria de entrada con las
 * horas antes y despues de las cuales no se entra, el
 * calendario de mercado cerrado con feriados y cierres
 * tempranos de la bolsa de Nueva York, la lista de
 * activos bloqueados por Dujani, la relacion recompensa
 * y riesgo minima como bloqueo y la guarda de patron day
 * trader declarada solamente para acciones de Estados
 * Unidos. La IA puede explicar el bloqueo y los
 * algoritmos pueden aportar evidencia, pero ninguno
 * puede convertir un BLOQUEA en un PASA. Sin ejecutor de
 * ordenes reales: todo es papel.
 *
 * Honestidad: el calendario NYSE 2026-2027 sale del
 * calendario oficial de feriados y cierres tempranos de
 * NYSE Group (nyse.com/markets/hours-calendars, anuncio
 * NYSE Group 2026-2028 verificado el 2026-12-25); fuera
 * de 2026-2027 los feriados quedan PRÓXIMAMENTE sin
 * verificar y no se inventan, y de las demas bolsas que
 * la aplicacion sigue no hay calendario verificado
 * propio (indices y futuros tienen horarios distintos),
 * asi que el calendario solo bloquea acciones de Estados
 * Unidos y lo declara. Ventana, limites, bloqueados y
 * recompensa minima son editables con valores por
 * defecto declarados: maximo 5 operaciones paper por
 * dia, ventana 09:35-15:30 apagada por defecto hasta que
 * Dujani la encienda (cripto opera 24/7 y no se le
 * impone un horario sin su orden), recompensa/riesgo
 * minima 1.0 a 1 (0 la apaga), lista de bloqueados vacia
 * y guarda day trader encendida solo para acciones de
 * Estados Unidos contando operaciones del mismo dia en
 * papel de los ultimos 5 dias habiles de bolsa.
 *
 * Atribucion: la idea de las reglas de riesgo concretas
 * y las alertas del plan se inspira en
 * Jakeschincariol/day-trader-skill (licencia MIT,
 * copyright 2026 Jake Schincariol), citado tambien en
 * las licencias de terceros dentro de la aplicacion. El
 * codigo es propio.
 */

/** Cierre paper registrado para la guarda day trader. */
data class CierrePaper154(
    val simbolo: String,
    val categoria: String,
    val abiertaEn: Long,
    val cerradaEn: Long
)

object Riesgo154 {

    const val MAX_OPERACIONES_DIA_DEFECTO154 = 5
    const val VENTANA_INICIO_DEFECTO154 = "09:35"
    const val VENTANA_FIN_DEFECTO154 = "15:30"
    const val RECOMPENSA_RIESGO_MIN_DEFECTO154 = 1.0
    const val FUENTE_CALENDARIO154 =
        "CALENDARIO OFICIAL NYSE GROUP DE FERIADOS Y " +
            "CIERRES TEMPRANOS (NYSE.COM/MARKETS/" +
            "HOURS-CALENDARS), VERIFICADO EL 2026-12-25"

    /** Feriados NYSE 2026-2027: fecha a nombre. */
    val feriadosNyse154: Map<String, String> = mapOf(
        "2026-01-01" to "AÑO NUEVO",
        "2026-01-19" to "MARTIN LUTHER KING JR.",
        "2026-02-16" to "WASHINGTON / PRESIDENTES",
        "2026-04-03" to "VIERNES SANTO",
        "2026-05-25" to "MEMORIAL DAY",
        "2026-06-19" to "JUNETEENTH",
        "2026-07-03" to "INDEPENDENCIA (OBSERVADO)",
        "2026-09-07" to "LABOR DAY",
        "2026-11-26" to "ACCION DE GRACIAS",
        "2026-12-25" to "NAVIDAD",
        "2027-01-01" to "AÑO NUEVO",
        "2027-01-18" to "MARTIN LUTHER KING JR.",
        "2027-02-15" to "WASHINGTON / PRESIDENTES",
        "2027-03-26" to "VIERNES SANTO",
        "2027-05-31" to "MEMORIAL DAY",
        "2027-06-18" to "JUNETEENTH (OBSERVADO)",
        "2027-07-05" to "INDEPENDENCIA (OBSERVADO)",
        "2027-09-06" to "LABOR DAY",
        "2027-11-25" to "ACCION DE GRACIAS",
        "2027-12-24" to "NAVIDAD (OBSERVADO)"
    )

    /** Cierres tempranos NYSE 13:00 America/New_York. */
    val cierresTempranosNyse154: Map<String, String> =
        mapOf(
            "2026-11-27" to
                "DIA DESPUES DE ACCION DE GRACIAS",
            "2026-12-24" to "VISPERA DE NAVIDAD",
            "2027-11-26" to
                "DIA DESPUES DE ACCION DE GRACIAS"
        )

    fun calendarioEnZona154(ahoraMs: Long,
                            zona: String): Calendar {
        val c = Calendar.getInstance(
            TimeZone.getTimeZone(zona))
        c.timeInMillis = ahoraMs
        return c
    }

    fun fecha154(c: Calendar): String = String.format(
        Locale.US, "%04d-%02d-%02d",
        c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1,
        c.get(Calendar.DAY_OF_MONTH))

    fun minutosDelDia154(c: Calendar): Int =
        c.get(Calendar.HOUR_OF_DAY) * 60 +
            c.get(Calendar.MINUTE)

    /** "HH:mm" a minutos del dia, null si no es valido. */
    fun parseHora154(texto: String): Int? {
        val p = texto.trim().split(":")
        if (p.size != 2) return null
        val h = p[0].trim().toIntOrNull() ?: return null
        val m = p[1].trim().toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    fun zona154(categoria: Categoria?): String =
        if (categoria == Categoria.ACCIONES ||
            categoria == Categoria.INDICES)
            "America/New_York" else "America/Mexico_City"

    /**
     * Estado del calendario de bolsa de Nueva York en
     * este momento, en palabras: abierto, feriado con su
     * nombre, fin de semana, antes de abrir, despues de
     * cerrar o cierre temprano 13:00. Solo acciones de
     * Estados Unidos; otra categoria devuelve la
     * declaracion honesta de sin calendario verificado.
     */
    fun estadoCalendario154(categoria: Categoria?,
                            ahoraMs: Long): String {
        if (categoria != Categoria.ACCIONES) return
            "SIN CALENDARIO VERIFICADO PROPIO PARA ESTA " +
                "CATEGORIA EN LA APLICACION (INDICES, " +
                "FUTUROS Y DEMAS BOLSAS TIENEN HORARIOS " +
                "DISTINTOS): EL CALENDARIO NYSE NO " +
                "BLOQUEA AQUI Y NO SE INVENTA OTRO"
        val c = calendarioEnZona154(ahoraMs,
            "America/New_York")
        val fecha = fecha154(c)
        val anio = c.get(Calendar.YEAR)
        val diaSemana = c.get(Calendar.DAY_OF_WEEK)
        if (diaSemana == Calendar.SATURDAY ||
            diaSemana == Calendar.SUNDAY)
            return "BOLSA DE NUEVA YORK CERRADA: FIN " +
                "DE SEMANA (" + fecha + ")"
        feriadosNyse154[fecha]?.let { return
            "BOLSA DE NUEVA YORK CERRADA: FERIADO " +
                it + " (" + fecha + ") · " +
                FUENTE_CALENDARIO154 }
        val minutos = minutosDelDia154(c)
        val temprano = cierresTempranosNyse154[fecha]
        val cierre = if (temprano != null) 13 * 60
            else 16 * 60
        val notaAnio = if (anio !in 2026..2027)
            " · FERIADOS DE " + anio +
                " PRÓXIMAMENTE SIN VERIFICAR: SOLO SE " +
                "APLICAN FIN DE SEMANA Y HORARIO REGULAR"
            else ""
        return when {
            minutos < 9 * 60 + 30 ->
                "BOLSA DE NUEVA YORK AUN SIN ABRIR: " +
                    "SESION REGULAR 09:30-16:00 " +
                    "AMERICA/NEW_YORK" + notaAnio
            minutos >= cierre ->
                if (temprano != null)
                    "BOLSA DE NUEVA YORK CERRADA: " +
                        "CIERRE TEMPRANO 13:00 POR " +
                        temprano + " (" + fecha + ") · " +
                        FUENTE_CALENDARIO154
                else "BOLSA DE NUEVA YORK CERRADA: " +
                    "SESION REGULAR TERMINO 16:00 " +
                    "AMERICA/NEW_YORK" + notaAnio
            temprano != null ->
                "BOLSA DE NUEVA YORK ABIERTA CON " +
                    "CIERRE TEMPRANO HOY 13:00 POR " +
                    temprano + " (" + fecha + ")"
            else -> "BOLSA DE NUEVA YORK ABIERTA: " +
                "SESION REGULAR 09:30-16:00 " +
                "AMERICA/NEW_YORK" + notaAnio
        }
    }

    fun bolsaAbierta154(categoria: Categoria?,
                        ahoraMs: Long): Boolean =
        estadoCalendario154(categoria, ahoraMs)
            .startsWith("BOLSA DE NUEVA YORK ABIERTA")

    /** Operaciones paper ya colocadas hoy (dia CDMX):
     *  ejecutadas, parciales y pendientes cuentan;
     *  rechazadas y canceladas no se colocaron. */
    fun operacionesHoy154(e: EstadoTrading52,
                          ahoraMs: Long): Int {
        val hoy = fecha154(calendarioEnZona154(ahoraMs,
            "America/Mexico_City"))
        return e.ordenes.count { o ->
            o.paper && o.estado !=
                EstadoOrden52.RECHAZADA &&
                o.estado != EstadoOrden52.CANCELADA &&
                fecha154(calendarioEnZona154(o.creadaEn,
                    "America/Mexico_City")) == hoy
        }
    }

    fun bloqueados154(e: EstadoTrading52): List<String> =
        e.riesgo.bloqueados154.split(",")
            .map { it.trim().uppercase() }
            .filter { it.isNotEmpty() }

    /** Relacion recompensa/riesgo del plan, null sin
     *  entrada, stop u objetivo reales. */
    fun relacion154(entrada: Double?, stop: Double?,
                    objetivo: Double?): Double? {
        if (entrada == null || stop == null ||
            objetivo == null) return null
        val riesgo = abs(entrada - stop)
        if (riesgo <= 0 || entrada <= 0) return null
        return abs(objetivo - entrada) / riesgo
    }

    /** Dia habil de bolsa: lunes a viernes sin feriado
     *  NYSE conocido (fuera de 2026-2027 solo semana). */
    fun diaHabil154(fecha: String,
                    diaSemana: Int): Boolean =
        diaSemana != Calendar.SATURDAY &&
            diaSemana != Calendar.SUNDAY &&
            fecha !in feriadosNyse154

    /**
     * Operaciones del mismo dia en papel de acciones de
     * Estados Unidos en los ultimos 5 dias habiles de
     * bolsa incluyendo hoy: posicion abierta y cerrada
     * el mismo dia de bolsa (America/New_York).
     */
    fun dayTrades154(e: EstadoTrading52,
                     ahoraMs: Long): Int {
        // Fechas de los ultimos 5 dias habiles.
        val habiles = mutableSetOf<String>()
        val c = calendarioEnZona154(ahoraMs,
            "America/New_York")
        var intentos = 0
        while (habiles.size < 5 && intentos < 30) {
            val f = fecha154(c)
            if (diaHabil154(f,
                    c.get(Calendar.DAY_OF_WEEK)))
                habiles += f
            c.add(Calendar.DAY_OF_YEAR, -1)
            intentos++
        }
        return e.cierres154.count { cierre ->
            if (cierre.categoria !=
                Categoria.ACCIONES.name) false
            else {
                val abierta = fecha154(
                    calendarioEnZona154(cierre.abiertaEn,
                        "America/New_York"))
                val cerrada = fecha154(
                    calendarioEnZona154(cierre.cerradaEn,
                        "America/New_York"))
                abierta == cerrada && cerrada in habiles
            }
        }
    }

    /**
     * Motivos de bloqueo de las reglas nuevas, con el
     * motivo escrito. Lista vacia = estas reglas pasan;
     * los motivos anteriores de Motor52 se suman aparte.
     * Ninguna IA ni algoritmo entra aqui: solo reglas.
     */
    fun motivos154(e: EstadoTrading52, simbolo: String,
                   categoria: Categoria?,
                   entrada: Double?, stop: Double?,
                   objetivo: Double?,
                   ahoraMs: Long =
                       System.currentTimeMillis()):
            List<String> {
        val m = mutableListOf<String>()
        val sim = simbolo.trim().uppercase()
        // Lista de activos bloqueados por Dujani.
        if (sim in bloqueados154(e)) m +=
            "BLOQUEA · " + sim + " ESTA EN TU LISTA " +
                "DE ACTIVOS BLOQUEADOS; QUITALO DE LA " +
                "LISTA EN REGLAS DE RIESGO SI QUIERES " +
                "OPERARLO EN PAPEL"
        // Limite de operaciones por dia en papel.
        val maxDia = e.riesgo.maxOperacionesDia154
        if (maxDia > 0) {
            val hoy = operacionesHoy154(e, ahoraMs)
            if (hoy >= maxDia) m +=
                "BLOQUEA · LIMITE DE OPERACIONES POR " +
                    "DIA ALCANZADO: YA COLOCASTE " + hoy +
                    " OPERACIONES EN PAPEL HOY Y TU " +
                    "MAXIMO ES " + maxDia + " POR DIA"
        }
        // Ventana horaria de entrada.
        if (e.riesgo.ventanaActiva154) {
            val inicio = parseHora154(
                e.riesgo.ventanaInicio154)
            val fin = parseHora154(
                e.riesgo.ventanaFin154)
            val zona = zona154(categoria)
            if (inicio == null || fin == null ||
                inicio >= fin) m +=
                "BLOQUEA · VENTANA HORARIA MAL " +
                    "ESCRITA (" +
                    e.riesgo.ventanaInicio154 + "-" +
                    e.riesgo.ventanaFin154 + "): " +
                    "ESCRIBELA HH:MM CON EL INICIO " +
                    "ANTES QUE EL FIN"
            else {
                val ahoraMin = minutosDelDia154(
                    calendarioEnZona154(ahoraMs, zona))
                if (ahoraMin < inicio || ahoraMin >= fin)
                    m += "BLOQUEA · FUERA DE TU " +
                        "VENTANA HORARIA DE ENTRADA " +
                        e.riesgo.ventanaInicio154 +
                        "-" + e.riesgo.ventanaFin154 +
                        " " + zona.uppercase() +
                        ": ANTES Y DESPUES DE ESAS " +
                        "HORAS NO SE ENTRA"
            }
        }
        // Calendario de mercado cerrado NYSE.
        if (e.riesgo.calendarioActiva154 &&
            categoria == Categoria.ACCIONES &&
            !bolsaAbierta154(categoria, ahoraMs)) m +=
            "BLOQUEA · " +
                estadoCalendario154(categoria, ahoraMs)
        // Recompensa/riesgo minima como bloqueo.
        val minRr = e.riesgo.recompensaRiesgoMin154
        if (minRr > 0) {
            val rr = relacion154(entrada, stop, objetivo)
            if (rr == null) m +=
                "BLOQUEA · SIN DATO PARA COMPROBAR LA " +
                    "RECOMPENSA/RIESGO MINIMA DE " +
                    String.format(Locale.US, "%.2f",
                        minRr) + " A 1: FALTA ENTRADA, " +
                    "STOP U OBJETIVO REAL DEL PLAN"
            else if (rr < minRr) m +=
                "BLOQUEA · RECOMPENSA/RIESGO DE " +
                    String.format(Locale.US, "%.2f", rr) +
                    " A 1 POR DEBAJO DE TU MINIMA DE " +
                    String.format(Locale.US, "%.2f",
                        minRr) + " A 1"
        }
        // Guarda patron day trader, solo acciones EE.UU.
        if (e.riesgo.guardaPdtActiva154 &&
            categoria == Categoria.ACCIONES) {
            val dt = dayTrades154(e, ahoraMs)
            if (dt >= 3) m +=
                "BLOQUEA · GUARDA PATRON DAY TRADER " +
                    "(SOLO ACCIONES DE ESTADOS UNIDOS): " +
                    "YA LLEVAS " + dt + " OPERACIONES " +
                    "DEL MISMO DIA EN PAPEL EN LOS " +
                    "ULTIMOS 5 DIAS HABILES DE BOLSA; " +
                    "LA CUARTA MARCARIA PATRON DAY " +
                    "TRADER EN UNA CUENTA DE MARGEN " +
                    "REAL MENOR DE 25,000 USD. PUEDES " +
                    "APAGAR LA GUARDA EN REGLAS DE " +
                    "RIESGO, QUEDA DECLARADO"
        }
        return m
    }

    /** Cada regla con su PASA/BLOQUEA en palabras. */
    fun lineas154(e: EstadoTrading52, simbolo: String,
                  categoria: Categoria?,
                  entrada: Double?, stop: Double?,
                  objetivo: Double?,
                  ahoraMs: Long =
                      System.currentTimeMillis()):
            List<Pair<String, Boolean>> {
        val motivos = motivos154(e, simbolo, categoria,
            entrada, stop, objetivo, ahoraMs)
        fun pasa(clave: String) =
            motivos.none { it.contains(clave) }
        val hoy = operacionesHoy154(e, ahoraMs)
        val rr = relacion154(entrada, stop, objetivo)
        val dt = dayTrades154(e, ahoraMs)
        return listOf(
            ("OPERACIONES POR DIA EN PAPEL: " + hoy +
                " COLOCADAS HOY DE MAXIMO " +
                e.riesgo.maxOperacionesDia154 +
                if (e.riesgo.maxOperacionesDia154 <= 0)
                    " (LIMITE APAGADO EN 0)" else "")
                to pasa("LIMITE DE OPERACIONES"),
            ("VENTANA HORARIA DE ENTRADA " +
                e.riesgo.ventanaInicio154 + "-" +
                e.riesgo.ventanaFin154 + " " +
                zona154(categoria).uppercase() +
                if (e.riesgo.ventanaActiva154)
                    " ENCENDIDA"
                else " APAGADA POR DEFECTO HASTA QUE " +
                    "LA ENCIENDAS") to
                pasa("VENTANA HORARIA"),
            ("CALENDARIO BOLSA DE NUEVA YORK: " +
                estadoCalendario154(categoria, ahoraMs) +
                if (e.riesgo.calendarioActiva154) ""
                else " (CALENDARIO APAGADO POR TI)") to
                pasa("BOLSA DE NUEVA YORK CERRADA") &&
                pasa("AUN SIN ABRIR"),
            ("ACTIVOS BLOQUEADOS POR TI: " +
                bloqueados154(e).ifEmpty {
                    listOf("NINGUNO") }
                    .joinToString(", ")) to
                pasa("LISTA DE ACTIVOS BLOQUEADOS"),
            ("RECOMPENSA/RIESGO DEL PLAN: " +
                (rr?.let { String.format(Locale.US,
                    "%.2f A 1", it) }
                    ?: "SIN DATO") + " · TU MINIMA " +
                String.format(Locale.US, "%.2f A 1",
                    e.riesgo.recompensaRiesgoMin154) +
                if (e.riesgo.recompensaRiesgoMin154 <= 0)
                    " (APAGADA EN 0)" else "") to
                pasa("RECOMPENSA/RIESGO"),
            ("GUARDA PATRON DAY TRADER SOLO ACCIONES " +
                "DE ESTADOS UNIDOS: " + dt +
                " OPERACIONES DEL MISMO DIA EN PAPEL " +
                "EN 5 DIAS HABILES" +
                if (e.riesgo.guardaPdtActiva154)
                    " · ENCENDIDA, BLOQUEA DESDE LA " +
                        "CUARTA"
                else " · APAGADA POR TI, DECLARADO") to
                pasa("PATRON DAY TRADER")
        )
    }
}

/**
 * Panel industrial de las reglas de riesgo que faltan
 * dentro de Auto Trading: placas con relieve y colores
 * existentes, titulos 15 y descripciones/numeros 12.
 * Cada regla con su PASA/BLOQUEA y su motivo, campos
 * editables con defectos declarados y el complemento
 * con la IA y todos los algoritmos explicando el
 * bloqueo sin poder convertirlo en PASA.
 */
@Composable
fun PanelRiesgo154(state: UiState, def: AssetDef,
                   e: EstadoTrading52,
                   datos: TamanoTicket150.Datos150,
                   alGuardar: () -> Unit) {
    var maxDiaTexto by remember(def.id) {
        mutableStateOf("") }
    var inicioTexto by remember(def.id) {
        mutableStateOf("") }
    var finTexto by remember(def.id) {
        mutableStateOf("") }
    var bloqueadosTexto by remember(def.id) {
        mutableStateOf("") }
    var rrTexto by remember(def.id) {
        mutableStateOf("") }
    var mensaje154 by remember(def.id) {
        mutableStateOf("") }
    val ahora = System.currentTimeMillis()
    val lineas = Riesgo154.lineas154(e, def.simbolo,
        def.categoria, datos.entrada, datos.stop,
        datos.objetivo, ahora)
    val motivos = Riesgo154.motivos154(e, def.simbolo,
        def.categoria, datos.entrada, datos.stop,
        datos.objetivo, ahora)
    // Complemento conjunto ya existente en segundo
    // plano: indicadores, 31 algoritmos de mercado,
    // internos y de noticias hasta 50, noticias, IA,
    // aprendizaje y miedo/codicia. Solo explica.
    val q = state.quotes[def.id]
    val serie = cierres43(state, def.id)
    val velas = q?.velas ?: emptyList()
    val noticiasActivo = state.expedientes.filter { ex ->
        def.id in ex.activos ||
            ex.titulo.contains(def.simbolo, true) ||
            ex.titulo.contains(def.nombre, true) }
    fun impacto154(): Double? {
        if (noticiasActivo.isEmpty()) return null
        var suma = 0.0; var peso = 0.0
        noticiasActivo.forEach { ex ->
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
    val clave154 = "riesgo154|" + def.id + "|" +
        serie.size + "|" +
        (serie.lastOrNull()?.times(1000)?.toLong() ?: 0L) +
        "|" + velas.size + "|" +
        state.miedoCodicia?.valor + "|" +
        noticiasActivo.size + "|" +
        (q?.actualizadoEn ?: 0L)
    val complemento = calculoSegundoPlano92(clave154,
        null as Complemento128.Resultado?) {
        val resultados = Algoritmos31.calcular(serie,
            velas, state.miedoCodicia?.valor,
            state.quotes.values
                .filter { it.assetId != def.id }
                .map { it.serie }
                .filter { it.size >= 30 },
            impacto154(), null)
        val voto = Indicadores121.voto(
            velas.map { VelaOHLCV(it.tiempoEn,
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
            noticiasImpacto = impacto154(),
            noticiasDetalle =
                if (noticiasActivo.isEmpty())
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
    val senal = senalIA39(def, q)
    Placa43(Modifier.fillMaxWidth(),
        acento = if (motivos.isEmpty()) Verde43
            else Rojo43) { Column(
        verticalArrangement =
            Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment =
            Alignment.CenterVertically) {
            Text("REGLAS DE RIESGO QUE FALTAN",
                color = Ambar41, fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f))
            Text(if (motivos.isEmpty()) "PASA"
                else "BLOQUEA",
                color = if (motivos.isEmpty()) Verde43
                    else Rojo43,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold)
        }
        Text("LIMITES CONCRETOS SUMADOS AL MOTOR QUE " +
            "YA BLOQUEA CON EL MOTIVO ESCRITO: " +
            "OPERACIONES POR DIA EN PAPEL, VENTANA " +
            "HORARIA, CALENDARIO DE BOLSA CERRADA, " +
            "ACTIVOS BLOQUEADOS, RECOMPENSA/RIESGO " +
            "MINIMA Y GUARDA DAY TRADER SOLO ACCIONES " +
            "DE ESTADOS UNIDOS. SOLO PAPEL, SIN ORDEN " +
            "REAL.", color = Suave43, fontSize = 12.sp)
        lineas.forEach { (texto, pasa) ->
            Row(verticalAlignment =
                Alignment.CenterVertically) {
                Text(if (pasa) "PASA" else "BLOQUEA",
                    color = if (pasa) Verde43
                        else Rojo43,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(8.dp))
                Text(texto, color = Crema42,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f))
            }
        }
        motivos.forEach { motivo ->
            Text(motivo, color = Rojo43,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
        }
        // Complemento IA + algoritmos: explica, no pasa.
        Text("COMPLEMENTO CON LA IA Y TODOS LOS " +
            "ALGORITMOS", color = Ambar41,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold)
        Text(complemento?.let {
                Complemento128.resumen(it) }
            ?: "CONSENSO COMPLETO CALCULANDOSE EN " +
                "SEGUNDO PLANO CON DATOS REALES; SIN " +
                "DATO NO SE INVENTA",
            color = Suave43, fontSize = 12.sp)
        Text("SEÑAL IA: " + (senal?.let {
                (if (it.alcista) "ALCISTA"
                 else "BAJISTA") + " CONFIANZA " +
                    it.confianza + " · ENTRADA " +
                    it.entrada + " · OBJETIVO " +
                    it.objetivo + " · STOP " +
                    it.stopLoss }
            ?: "SIN SEÑAL IA CON DATO REAL AHORA") +
            " · MAQUINA DEL TIEMPO: " +
            MaquinaTiempo149.ultimoTexto149(
                def.simbolo),
            color = Suave43, fontSize = 12.sp)
        Text(if (motivos.isEmpty())
                "LA IA Y LOS ALGORITMOS APORTAN " +
                    "EVIDENCIA A FAVOR O EN CONTRA; " +
                    "EL PASA SALE SOLO DE LAS REGLAS"
            else "LA IA PUEDE EXPLICAR ESTE BLOQUEO " +
                "Y LOS ALGORITMOS APORTAR EVIDENCIA, " +
                "PERO NINGUNO PUEDE CONVERTIR UN " +
                "BLOQUEA EN UN PASA: LAS REGLAS DE " +
                "BLOQUEO CON SU MOTIVO MANDAN",
            color = if (motivos.isEmpty()) Verde43
                else Rojo43,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold)
        // Interruptores de ventana, calendario y guarda.
        Row(verticalAlignment =
            Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("VENTANA HORARIA DE ENTRADA",
                    color = Crema42, fontSize = 15.sp,
                    fontWeight = FontWeight.Bold)
                Text("APAGADA POR DEFECTO; AL " +
                    "ENCENDERLA NO SE ENTRA ANTES NI " +
                    "DESPUES DE TUS HORAS",
                    color = Suave43, fontSize = 12.sp)
            }
            Interruptor43(
                e.riesgo.ventanaActiva154) { v ->
                e.riesgo.ventanaActiva154 = v
                alGuardar() }
        }
        Row(verticalAlignment =
            Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("CALENDARIO BOLSA DE NUEVA YORK",
                    color = Crema42, fontSize = 15.sp,
                    fontWeight = FontWeight.Bold)
                Text("FERIADOS Y CIERRES TEMPRANOS " +
                    "2026-2027 OFICIALES; SOLO " +
                    "ACCIONES DE ESTADOS UNIDOS",
                    color = Suave43, fontSize = 12.sp)
            }
            Interruptor43(
                e.riesgo.calendarioActiva154) { v ->
                e.riesgo.calendarioActiva154 = v
                alGuardar() }
        }
        Row(verticalAlignment =
            Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("GUARDA PATRON DAY TRADER",
                    color = Crema42, fontSize = 15.sp,
                    fontWeight = FontWeight.Bold)
                Text("SOLO ACCIONES DE ESTADOS " +
                    "UNIDOS; APAGABLE, QUEDA " +
                    "DECLARADO SI LA APAGAS",
                    color = Suave43, fontSize = 12.sp)
            }
            Interruptor43(
                e.riesgo.guardaPdtActiva154) { v ->
                e.riesgo.guardaPdtActiva154 = v
                alGuardar() }
        }
        // Campos editables con defectos declarados.
        Campo154(maxDiaTexto, { maxDiaTexto = it },
            "MAXIMO OPERACIONES DIA (HOY " +
                e.riesgo.maxOperacionesDia154 +
                ", DEFECTO 5, 0 APAGA)")
        Row(horizontalArrangement =
            Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) {
                Campo154(inicioTexto,
                    { inicioTexto = it },
                    "VENTANA DESDE HH:MM (HOY " +
                        e.riesgo.ventanaInicio154 +
                        ", DEFECTO 09:35)") }
            Box(Modifier.weight(1f)) {
                Campo154(finTexto, { finTexto = it },
                    "VENTANA HASTA HH:MM (HOY " +
                        e.riesgo.ventanaFin154 +
                        ", DEFECTO 15:30)") }
        }
        Campo154(bloqueadosTexto,
            { bloqueadosTexto = it },
            "ACTIVOS BLOQUEADOS POR COMAS (HOY " +
                e.riesgo.bloqueados154.ifBlank {
                    "NINGUNO" } + ")")
        Campo154(rrTexto, { rrTexto = it },
            "RECOMPENSA/RIESGO MINIMA (HOY " +
                e.riesgo.recompensaRiesgoMin154 +
                ", DEFECTO 1.0, 0 APAGA)")
        Chip43("GUARDAR REGLAS DE RIESGO",
            modifier = Modifier.fillMaxWidth()) {
            val errores = mutableListOf<String>()
            maxDiaTexto.trim().takeIf {
                it.isNotEmpty() }?.let {
                val v = it.toIntOrNull()
                if (v == null || v < 0) errores +=
                    "MAXIMO POR DIA NO VALIDO"
                else e.riesgo.maxOperacionesDia154 = v }
            inicioTexto.trim().takeIf {
                it.isNotEmpty() }?.let {
                if (Riesgo154.parseHora154(it) == null)
                    errores += "HORA DESDE NO VALIDA"
                else e.riesgo.ventanaInicio154 = it }
            finTexto.trim().takeIf {
                it.isNotEmpty() }?.let {
                if (Riesgo154.parseHora154(it) == null)
                    errores += "HORA HASTA NO VALIDA"
                else e.riesgo.ventanaFin154 = it }
            if (bloqueadosTexto.isNotBlank() ||
                bloqueadosTexto.trim() == "-")
                e.riesgo.bloqueados154 =
                    if (bloqueadosTexto.trim() == "-")
                        "" else bloqueadosTexto.trim()
                        .uppercase()
            rrTexto.trim().takeIf {
                it.isNotEmpty() }?.let {
                val v = it.replace(",", ".")
                    .toDoubleOrNull()
                if (v == null || v < 0) errores +=
                    "RECOMPENSA MINIMA NO VALIDA"
                else e.riesgo
                    .recompensaRiesgoMin154 = v }
            mensaje154 = if (errores.isEmpty())
                "REGLAS GUARDADAS: MAXIMO " +
                    e.riesgo.maxOperacionesDia154 +
                    "/DIA · VENTANA " +
                    e.riesgo.ventanaInicio154 + "-" +
                    e.riesgo.ventanaFin154 + " · " +
                    "BLOQUEADOS " +
                    e.riesgo.bloqueados154.ifBlank {
                        "NINGUNO" } +
                    " · RECOMPENSA MINIMA " +
                    e.riesgo.recompensaRiesgoMin154 +
                    " (ESCRIBE - EN BLOQUEADOS PARA " +
                    "VACIAR LA LISTA)"
            else "NO SE GUARDO TODO: " +
                errores.joinToString(" · ")
            alGuardar() }
        if (mensaje154.isNotBlank()) Text(mensaje154,
            color = Ambar41, fontSize = 12.sp,
            fontWeight = FontWeight.Bold)
        Text(Riesgo154.FUENTE_CALENDARIO154 +
            ". FUERA DE 2026-2027 LOS FERIADOS " +
            "QUEDAN PRÓXIMAMENTE SIN VERIFICAR Y DE " +
            "LAS DEMAS BOLSAS NO HAY CALENDARIO " +
            "VERIFICADO PROPIO: NO SE INVENTA.",
            color = Suave43, fontSize = 12.sp)
    } }
}

@Composable
fun Campo154(valor: String, alCambiar: (String) -> Unit,
             etiqueta: String) {
    OutlinedTextField(value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) }, singleLine = true,
        modifier = Modifier.fillMaxWidth()
            .altoMinContorno69(56f))
}
