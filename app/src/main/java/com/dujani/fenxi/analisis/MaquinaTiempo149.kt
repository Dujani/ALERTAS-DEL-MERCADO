// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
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
import com.dujani.fenxi.trading.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Fase 149: MAQUINA DEL TIEMPO que agarra la entrada, el
 * objetivo y el stop ya implementados para simular esos
 * tres, complementada con la IA y con todos los algoritmos.
 *
 * No inventa otros numeros ni simula solamente el stop:
 * agarra exactamente la entrada, el objetivo y el stop que
 * FENXI ya tiene implementados (senalIA39, los mismos que se
 * muestran en las tarjetas, en las notificaciones y en el
 * simulador) y con esos tres precios reales del plan
 * reconstruye el resto de la sesion miles de veces usando
 * las velas reales del propio activo a la misma hora en sus
 * sesiones anteriores, para decir con porcentajes claros
 * que probabilidad hay de que primero toque el objetivo,
 * que probabilidad hay de que primero toque el stop y que
 * probabilidad hay de que no toque ninguno de los dos y
 * quede abierta al cierre, ademas del historial real de esa
 * misma regla sesion por sesion, cuantas veces disparo,
 * cuantas tocaron objetivo, cuantas tocaron stop y cuantas
 * quedaron abiertas, con el R promedio y un veredicto en
 * palabras claras y honesto. Se muestra en el simulador, en
 * la tarjeta de Senales, en la grafica, en la notificacion
 * y en el apartado de Analisis IA, sincronizado con la
 * temporalidad elegida, y complementandose con la IA
 * disponible en modo local, online, nube o automatico
 * segun lo elegido y disponible en ese momento, los 31
 * algoritmos de mercado, los 50 algoritmos de noticias e
 * internos, los indicadores visibles con su voto interno,
 * el aprendizaje y las noticias relevantes, para explicar
 * si el resto del mercado acompana o contradice ese plan,
 * con evidencias, confianza, riesgos y faltantes, sin que
 * la IA invente la probabilidad, sin contar dos veces la
 * misma evidencia y declarando siempre que es una
 * simulacion construida con velas recientes, nunca una
 * prediccion ni una certeza de compra o venta.
 *
 * Como se reconstruye, sin fingir: las velas reales son las
 * de la temporalidad elegida ya descargadas (las de la
 * grafica; en las demas tarjetas las velas reales de la
 * cotizacion reagrupadas a esa temporalidad cuando la
 * fuente da resolucion suficiente, y si la resolucion real
 * es mas gruesa que la elegida se declara la resolucion
 * real usada, nunca se inventan velas mas finas). Las
 * sesiones anteriores se agrupan por dia real
 * (America/Mexico_City) cuando las marcas de tiempo lo
 * permiten y se toma el resto de cada sesion desde la
 * misma hora del dia que ahora; si el historico real es
 * corto para agrupar por dia se usan las ventanas reales
 * disponibles declarando cuantas sesiones o ventanas reales
 * entraron y cuantas repeticiones se hicieron de verdad.
 * El plan se traslada a cada sesion anterior en proporcion
 * (distancias entrada-objetivo y entrada-stop como
 * fraccion de la entrada), porque el precio de otra sesion
 * no es el de hoy; lo que se conserva exacto es el plan
 * real de hoy y su relacion objetivo/riesgo. La entrada
 * tiene que tocarse primero dentro de la sesion para que
 * la regla dispare; despues manda el primer toque entre
 * objetivo y stop recorriendo vela por vela, y si una misma
 * vela toca los dos, cuenta el stop primero (criterio
 * conservador declarado: dentro de la vela no se sabe el
 * orden real). Las repeticiones son remuestreo con semilla
 * fija repetible de las sesiones o ventanas reales (miles
 * solo porque el calculo va en segundo plano y no congela;
 * el numero real hecho se declara siempre). Sin velas
 * reales suficientes no hay porcentajes: SIN DATO /
 * PROXIMAMENTE en rojo pulsable con el motivo.
 *
 * Atribucion: la idea de simular el plan entrada/objetivo/
 * stop contra sesiones anteriores se inspira en
 * Jakeschincariol/day-trader-skill (licencia MIT, copyright
 * 2026 Jake Schincariol), citado tambien en las licencias
 * de terceros dentro de la aplicacion. El codigo es propio.
 */
object MaquinaTiempo149 {

    /** Repeticiones pedidas; las hechas de verdad se
     *  declaran en el resultado (miles, en segundo plano). */
    const val REPETICIONES149 = 3000
    /** Minimo de sesiones o ventanas reales para dar
     *  porcentajes; debajo se declara SIN DATO. */
    const val MINIMO_SESIONES149 = 8
    /** Minimo de velas reales en cada resto de sesion. */
    const val MINIMO_VELAS_RESTO149 = 4

    enum class Desenlace149 { OBJETIVO, STOP, ABIERTA,
        NO_DISPARO }

    /** Una sesion o ventana real ya evaluada con la regla. */
    data class Sesion149(
        val etiqueta: String,
        val desenlace: Desenlace149,
        /** Resultado en R (riesgo entrada-stop = 1R);
         *  null si la entrada nunca se toco. */
        val r: Double?,
        val velas: Int
    )

    data class Resultado149(
        val simbolo: String,
        val alcista: Boolean,
        val entrada: Double,
        val objetivo: Double,
        val stop: Double,
        val temporalidad: String,
        /** Resolucion real de las velas usadas, declarada
         *  cuando es mas gruesa que la temporalidad. */
        val resolucionReal: String,
        val porDiaReal: Boolean,
        val sesionesReales: Int,
        val repeticiones: Int,
        val pctObjetivo: Double,
        val pctStop: Double,
        val pctAbierta: Double,
        val pctNoDisparo: Double,
        val historial: List<Sesion149>,
        val disparos: Int,
        val tocaronObjetivo: Int,
        val tocaronStop: Int,
        val quedaronAbiertas: Int,
        val noDispararon: Int,
        val rPromedio: Double?,
        val rPromedioSimulado: Double?,
        val veredicto: String,
        val calculadoEn: Long
    ) {
        /** Linea corta para tarjeta, grafica y notificacion. */
        fun linea149(): String =
            "MÁQUINA DEL TIEMPO $temporalidad · OBJETIVO " +
                pct149(pctObjetivo) + " · STOP " +
                pct149(pctStop) + " · ABIERTA " +
                pct149(pctAbierta) + " · SIN DISPARO " +
                pct149(pctNoDisparo) + " · R PROMEDIO " +
                (rPromedio?.let { "%+.2fR".format(it) }
                    ?: "SIN DATO") + " · " + sesionesReales +
                (if (porDiaReal) " SESIONES REALES"
                 else " VENTANAS REALES") + " · " +
                repeticiones + " REPETICIONES"
    }

    fun pct149(v: Double): String =
        "%.0f %%".format(Locale.US, v)

    /** Plan real ya implementado: los tres precios exactos
     *  de senalIA39, sin recalcular otros numeros. */
    data class Plan149(val alcista: Boolean,
        val entrada: Double, val objetivo: Double,
        val stop: Double,
        /** Precio actual real al que la entrada, el
         *  objetivo y el stop estan referidos hoy; sirve
         *  para trasladar el plan en proporcion a cada
         *  sesion anterior sin inventar precios. */
        val precioReferencia: Double = entrada)

    fun plan149(senal: SenalIA39): Plan149 = Plan149(
        senal.alcista, senal.entrada, senal.objetivo,
        senal.stopLoss, senal.precioActual)

    private fun planValido149(p: Plan149): Boolean =
        p.entrada > 0 && p.objetivo > 0 && p.stop > 0 &&
            if (p.alcista) p.objetivo > p.entrada &&
                p.stop < p.entrada
            else p.objetivo < p.entrada && p.stop > p.entrada

    /**
     * Evalua la regla en un resto de sesion real: el plan
     * se traslada en proporcion sobre el precio de apertura
     * del resto a la misma hora (ese precio hace las veces
     * del precio actual de hoy, y la entrada, el objetivo
     * y el stop quedan a la misma distancia proporcional
     * que hoy). Primero tiene que tocarse la entrada para
     * que la regla dispare; despues manda el primer toque
     * entre objetivo y stop recorriendo vela por vela, y
     * si una misma vela toca los dos, cuenta el stop
     * primero (criterio conservador declarado: dentro de
     * la vela no se sabe el orden real). Si la entrada se
     * toca y no se toca ninguno, queda ABIERTA al cierre
     * con su R real de cierre; si la entrada nunca se
     * toca, NO_DISPARO y no cuenta en los porcentajes de
     * objetivo/stop/abierta, que suman 100 sobre los
     * disparos y se declaran asi.
     */
    fun evaluarSesion149(plan: Plan149,
        resto: List<Vela>): Sesion149 {
        val velas = resto.filter {
            it.apertura > 0 && it.maximo > 0 &&
                it.minimo > 0 && it.cierre > 0 }
            .sortedBy { it.tiempoEn }
        if (velas.isEmpty() || !planValido149(plan) ||
            plan.precioReferencia <= 0)
            return Sesion149("", Desenlace149.NO_DISPARO,
                null, 0)
        val base = velas.first().apertura
        val factor = base / plan.precioReferencia
        val entrada = plan.entrada * factor
        val objetivo = plan.objetivo * factor
        val stop = plan.stop * factor
        val riesgo = abs(entrada - stop)
        if (riesgo <= 0) return Sesion149("",
            Desenlace149.NO_DISPARO, null, velas.size)
        val dir = if (plan.alcista) 1.0 else -1.0
        val rObjetivo = dir * (objetivo - entrada) / riesgo
        var dentro = false
        for (v in velas) {
            val tocaObjetivo = if (plan.alcista)
                v.maximo >= objetivo else v.minimo <= objetivo
            val tocaStop = if (plan.alcista)
                v.minimo <= stop else v.maximo >= stop
            if (!dentro) {
                val tocaEntrada = if (plan.alcista)
                    v.maximo >= entrada
                    else v.minimo <= entrada
                if (!tocaEntrada) continue
                dentro = true
                // Entrada y stop en la misma vela: orden
                // real desconocido, cuenta el stop.
                if (tocaStop) return Sesion149("",
                    Desenlace149.STOP, -1.0, velas.size)
                // Para llegar al objetivo el precio pasa
                // por la entrada: mismo toque legitimo.
                if (tocaObjetivo) return Sesion149("",
                    Desenlace149.OBJETIVO, rObjetivo,
                    velas.size)
                continue
            }
            if (tocaStop) return Sesion149("",
                Desenlace149.STOP, -1.0, velas.size)
            if (tocaObjetivo) return Sesion149("",
                Desenlace149.OBJETIVO, rObjetivo, velas.size)
        }
        if (!dentro) return Sesion149("",
            Desenlace149.NO_DISPARO, null, velas.size)
        val cierre = velas.last().cierre
        return Sesion149("", Desenlace149.ABIERTA,
            dir * (cierre - entrada) / riesgo, velas.size)
    }

    private fun diaCdmx149(ms: Long): String {
        val c = Calendar.getInstance(
            TimeZone.getTimeZone("America/Mexico_City"))
        c.timeInMillis = ms
        return "%04d-%02d-%02d".format(Locale.US,
            c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1,
            c.get(Calendar.DAY_OF_MONTH))
    }

    private fun minutoDelDia149(ms: Long): Int {
        val c = Calendar.getInstance(
            TimeZone.getTimeZone("America/Mexico_City"))
        c.timeInMillis = ms
        return c.get(Calendar.HOUR_OF_DAY) * 60 +
            c.get(Calendar.MINUTE)
    }

    /**
     * Restos de sesion reales: por dia real desde la misma
     * hora de ahora cuando hay dias suficientes; si no,
     * ventanas reales del mismo largo que el resto de hoy
     * (o de 24 velas si el resto de hoy no se conoce),
     * declarando que son ventanas y no dias. Nunca se
     * mezclan los dos criterios en un mismo resultado.
     */
    fun restosReales149(velas: List<Vela>,
        ahoraMs: Long): Pair<List<Pair<String, List<Vela>>>,
        Boolean> {
        val limpias = velas.filter {
            it.tiempoEn > 0 && it.apertura > 0 &&
                it.maximo > 0 && it.minimo > 0 &&
                it.cierre > 0 }
            .sortedBy { it.tiempoEn }
            .distinctBy { it.tiempoEn }
        if (limpias.size < MINIMO_VELAS_RESTO149)
            return emptyList<Pair<String, List<Vela>>>() to
                false
        val hoy = diaCdmx149(ahoraMs)
        val minutoAhora = minutoDelDia149(ahoraMs)
        val porDia = limpias.groupBy { diaCdmx149(it.tiempoEn) }
            .toSortedMap()
        val sesionesDia = porDia.entries
            .filter { it.key < hoy }
            .mapNotNull { (dia, vs) ->
                val resto = vs.filter {
                    minutoDelDia149(it.tiempoEn) >=
                        minutoAhora }
                if (resto.size >= MINIMO_VELAS_RESTO149)
                    dia to resto else null
            }
        if (sesionesDia.size >= MINIMO_SESIONES149)
            return sesionesDia to true
        // Ventanas reales: largo del resto de hoy si ya hay
        // velas de hoy; si no, el largo mediano de un dia
        // real disponible; minimo el minimo de velas.
        val restoHoy = porDia[hoy]?.count {
            minutoDelDia149(it.tiempoEn) >= minutoAhora }
            ?: 0
        val largoDia = porDia.values.map { it.size }
            .sorted().let {
                if (it.isEmpty()) 0 else it[it.size / 2] }
        // Resto de sesion esperado a esta hora: la parte
        // del dia que aun falta por la fraccion de velas
        // de un dia real completo.
        val restoEsperado = if (largoDia > 0)
            (largoDia * (1440 - minutoAhora) / 1440)
            else 0
        val largo = when {
            restoHoy >= MINIMO_VELAS_RESTO149 &&
                restoHoy >= restoEsperado -> restoHoy
            restoEsperado >= MINIMO_VELAS_RESTO149 ->
                restoEsperado
            largoDia >= MINIMO_VELAS_RESTO149 -> largoDia
            else -> 24
        }.coerceAtLeast(MINIMO_VELAS_RESTO149)
        // Ventanas sin solapar del historico real, sin la
        // ventana en curso (la ultima, incompleta).
        val ventanas = limpias.chunked(largo)
            .filter { it.size == largo }
            .dropLast(1)
            .mapIndexed { i, vs ->
                "VENTANA " + (i + 1) + " · " +
                    diaCdmx149(vs.first().tiempoEn) to vs }
        return ventanas to false
    }

    /** Veredicto honesto en palabras claras. */
    fun veredicto149(pctObjetivo: Double, pctStop: Double,
        pctAbierta: Double, rPromedio: Double?,
        sesiones: Int): String {
        val ventaja = pctObjetivo - pctStop
        val base = when {
            sesiones < 15 ->
                "MUESTRA CORTA: SOLO $sesiones SESIONES O " +
                    "VENTANAS REALES, EL PORCENTAJE SE MUEVE " +
                    "MUCHO CON CADA SESION NUEVA"
            abs(ventaja) < 8 ->
                "CASI UN VOLADO: OBJETIVO Y STOP SALEN " +
                    "PAREJOS EN LAS SESIONES REALES"
            ventaja >= 25 ->
                "EL OBJETIVO SE TOCA PRIMERO MUCHO MAS " +
                    "SEGUIDO QUE EL STOP EN LAS SESIONES " +
                    "REALES"
            ventaja > 0 ->
                "EL OBJETIVO SE TOCA PRIMERO ALGO MAS " +
                    "SEGUIDO QUE EL STOP EN LAS SESIONES " +
                    "REALES"
            ventaja <= -25 ->
                "EL STOP SE TOCA PRIMERO MUCHO MAS SEGUIDO " +
                    "QUE EL OBJETIVO EN LAS SESIONES REALES: " +
                    "ESTE PLAN, TAL CUAL, SALIO MAL PARADO"
            else ->
                "EL STOP SE TOCA PRIMERO ALGO MAS SEGUIDO " +
                    "QUE EL OBJETIVO EN LAS SESIONES REALES"
        }
        val r = when {
            rPromedio == null -> ""
            rPromedio > 0.15 ->
                " Y EL R PROMEDIO HISTORICO ES POSITIVO"
            rPromedio < -0.15 ->
                " Y EL R PROMEDIO HISTORICO ES NEGATIVO"
            else -> " Y EL R PROMEDIO HISTORICO QUEDA " +
                "CERCA DE CERO"
        }
        val abierta = if (pctAbierta >= 40)
            ". OJO: EN MUCHAS SESIONES NO TOCA NINGUNO Y " +
                "QUEDA ABIERTA AL CIERRE" else ""
        return base + r + abierta +
            ". SIMULACION CON VELAS RECIENTES, NO " +
            "PREDICCION NI CERTEZA DE COMPRA O VENTA"
    }

    /**
     * Calculo completo. Null honesto si no hay plan valido
     * o no hay sesiones/ventanas reales suficientes; el
     * motivo lo declara quien pinta con motivoSinDato149.
     * Semilla fija repetible: misma entrada, mismo
     * resultado, para poder comprobarlo.
     */
    fun calcular149(simbolo: String, plan: Plan149,
        velas: List<Vela>, temporalidad: String,
        resolucionReal: String = temporalidad,
        ahoraMs: Long = System.currentTimeMillis(),
        repeticiones: Int = REPETICIONES149):
        Resultado149? {
        if (!planValido149(plan)) return null
        val (restos, porDia) = restosReales149(velas, ahoraMs)
        if (restos.size < MINIMO_SESIONES149) return null
        val historial = restos.map { (etiqueta, resto) ->
            evaluarSesion149(plan, resto)
                .copy(etiqueta = etiqueta) }
        val disparos = historial.count {
            it.desenlace != Desenlace149.NO_DISPARO }
        if (disparos == 0) return null
        // Miles de repeticiones remuestreando las sesiones
        // reales con semilla fija; cada repeticion es una
        // sesion real elegida al azar, no una vela inventada.
        val semilla = (simbolo + "|" + temporalidad + "|" +
            (plan.entrada * 10000).roundToInt() + "|" +
            (plan.objetivo * 10000).roundToInt() + "|" +
            (plan.stop * 10000).roundToInt() + "|" +
            historial.size).hashCode().toLong()
        val azar = Random(semilla)
        var obj = 0; var stp = 0; var abi = 0; var noD = 0
        var sumaR = 0.0; var conR = 0
        repeat(repeticiones.coerceAtLeast(1)) {
            val s = historial[azar.nextInt(historial.size)]
            when (s.desenlace) {
                Desenlace149.OBJETIVO -> obj++
                Desenlace149.STOP -> stp++
                Desenlace149.ABIERTA -> abi++
                Desenlace149.NO_DISPARO -> noD++
            }
            s.r?.let { sumaR += it; conR++ }
        }
        val total = repeticiones.coerceAtLeast(1).toDouble()
        // Objetivo + stop + abierta suman 100 sobre las
        // repeticiones donde la entrada se toco; el no
        // disparo se declara aparte con su porcentaje
        // sobre todas las repeticiones.
        val disparadas = (obj + stp + abi).toDouble()
        if (disparadas == 0.0) return null
        val pctO = obj / disparadas * 100
        val pctS = stp / disparadas * 100
        val pctA = abi / disparadas * 100
        val pctN = noD / total * 100
        val rHist = historial.mapNotNull { it.r }
            .takeIf { it.isNotEmpty() }?.average()
        return Resultado149(
            simbolo = simbolo, alcista = plan.alcista,
            entrada = plan.entrada, objetivo = plan.objetivo,
            stop = plan.stop, temporalidad = temporalidad,
            resolucionReal = resolucionReal,
            porDiaReal = porDia,
            sesionesReales = historial.size,
            repeticiones = repeticiones.coerceAtLeast(1),
            pctObjetivo = pctO, pctStop = pctS,
            pctAbierta = pctA, pctNoDisparo = pctN,
            historial = historial, disparos = disparos,
            tocaronObjetivo = historial.count {
                it.desenlace == Desenlace149.OBJETIVO },
            tocaronStop = historial.count {
                it.desenlace == Desenlace149.STOP },
            quedaronAbiertas = historial.count {
                it.desenlace == Desenlace149.ABIERTA },
            noDispararon = historial.count {
                it.desenlace == Desenlace149.NO_DISPARO },
            rPromedio = rHist,
            rPromedioSimulado = if (conR > 0)
                sumaR / conR else null,
            veredicto = veredicto149(pctO, pctS, pctA,
                rHist, historial.size),
            calculadoEn = ahoraMs)
    }

    /** Motivo honesto cuando no hay resultado. */
    fun motivoSinDato149(plan: Plan149?,
        velas: List<Vela>, ahoraMs: Long =
            System.currentTimeMillis()): String = when {
        plan == null ->
            "PRÓXIMAMENTE · SIN COTIZACION REAL TODAVIA: " +
                "NO HAY ENTRADA, OBJETIVO NI STOP QUE SIMULAR"
        !planValido149(plan) ->
            "PRÓXIMAMENTE · EL PLAN ACTUAL NO TIENE " +
                "OBJETIVO Y STOP A LADOS OPUESTOS DE LA " +
                "ENTRADA, NO SE SIMULA UN PLAN ROTO"
        velas.size < MINIMO_VELAS_RESTO149 ->
            "PRÓXIMAMENTE · SIN VELAS REALES SUFICIENTES " +
                "DE ESTE ACTIVO TODAVIA (" + velas.size +
                " VELAS); NO SE INVENTAN PORCENTAJES"
        else -> {
            val (restos, _) = restosReales149(velas, ahoraMs)
            // Fase 164: con velas suficientes no es un
            // PRÓXIMAMENTE genérico: se declara el dato
            // exacto que falta traer, histórico de
            // sesiones anteriores a la misma hora.
            "FALTA TRAER HISTÓRICO: " + restos.size +
                " DE " + MINIMO_SESIONES149 +
                " SESIONES O VENTANAS REALES A LA MISMA " +
                "HORA CON " + velas.size + " VELAS " +
                "CARGADAS; AL TRAERLO SE CALCULA CON LA " +
                "MUESTRA DECLARADA, SIN INVENTAR"
        }
    }

    // Ultimo resultado calculado por simbolo, para la
    // notificacion: usa el ultimo ya calculado o declara
    // sin dato, sin bloquear el envio ni recalcular ahi.
    private val ultimo149 =
        ConcurrentHashMap<String, Resultado149>()

    fun guardarUltimo149(r: Resultado149) {
        ultimo149[r.simbolo.uppercase()] = r
    }

    fun ultimoTexto149(simbolo: String): String =
        ultimo149[simbolo.uppercase()]?.linea149()
            ?: ("MÁQUINA DEL TIEMPO · PRÓXIMAMENTE · SIN " +
                "RESULTADO CALCULADO TODAVIA PARA " +
                simbolo.uppercase() +
                "; ABRE SENALES O ANALISIS IA PARA " +
                "CALCULARLO CON VELAS REALES")

    /**
     * Complemento con IA y todos los algoritmos sin contar
     * dos veces la misma evidencia: reusa el consenso por
     * grupos de Complemento128 (indicadores visibles con
     * voto interno, 31 algoritmos de mercado, algoritmos
     * internos y de noticias hasta 50, noticias relevantes,
     * IA disponible, aprendizaje y miedo/codicia, ya sin
     * duplicar VWAP/Ichimoku/Bollinger) y lo contrasta con
     * la direccion del plan. La IA no inventa la
     * probabilidad: la probabilidad sale solo de las
     * sesiones reales; esto solo explica si el resto del
     * mercado acompana o contradice el plan.
     */
    data class Complemento149(
        val acompana: Boolean?,
        val texto: String,
        val evidencias: List<String>,
        val riesgos: List<String>,
        val faltantes: List<String>,
        val confianza: Double?
    )

    fun complementar149(plan: Plan149,
        complemento: Complemento128.Resultado?,
        modoIAElegido: String,
        iaDetalle: String): Complemento149 {
        val dir = if (plan.alcista) 1 else -1
        val evidencias = mutableListOf<String>()
        val riesgos = mutableListOf<String>()
        val faltantes = mutableListOf<String>()
        var aFavor = 0; var enContra = 0
        complemento?.grupos?.forEach { g ->
            val p = g.puntuacion
            if (p == null) {
                faltantes += g.nombre + ": " + g.detalle
            } else {
                val favor = (p > 10 && dir > 0) ||
                    (p < -10 && dir < 0)
                val contra = (p < -10 && dir > 0) ||
                    (p > 10 && dir < 0)
                when {
                    favor -> { aFavor++; evidencias +=
                        g.nombre + " " + g.conDato + "/" +
                            g.total + " CON DATO REAL: " +
                            "%+.0f".format(p) +
                            " ACOMPANA EL PLAN" }
                    contra -> { enContra++; riesgos +=
                        g.nombre + " " + g.conDato + "/" +
                            g.total + " CON DATO REAL: " +
                            "%+.0f".format(p) +
                            " CONTRADICE EL PLAN" }
                    else -> evidencias += g.nombre + " " +
                        g.conDato + "/" + g.total +
                        " CON DATO REAL: " +
                        "%+.0f".format(p) +
                        " NEUTRO FRENTE AL PLAN"
                }
            }
        }
        if (complemento == null) faltantes +=
            "COMPLEMENTO CONJUNTO: SIN CALCULO TODAVIA"
        if ((complemento?.duplicadosQuitados ?: 0) > 0)
            evidencias += complemento!!.duplicadosQuitados
                .toString() + " ALGORITMO(S) EQUIVALENTE(S) " +
                "A INDICADORES NO VOTARON DOS VECES"
        val modo = modoIAElegido.uppercase()
            .replace("Á", "A").ifBlank { "AUTOMATICO" }
        evidencias += "IA EN MODO " + modo + ": " +
            iaDetalle.ifBlank {
                "SIN ANALISIS IA RECIENTE DE ESTE ACTIVO; " +
                    "LA PROBABILIDAD NO LA INVENTA LA IA, " +
                    "SALE SOLO DE LAS SESIONES REALES" }
        val consenso = complemento?.consenso
        val acompana = when {
            consenso == null -> null
            abs(consenso) < 18 -> null
            (consenso > 0) == plan.alcista -> true
            else -> false
        }
        val texto = when (acompana) {
            true -> "EL RESTO DEL MERCADO ACOMPANA ESTE " +
                "PLAN: CONSENSO CONJUNTO " +
                "%+.0f".format(consenso ?: 0.0) +
                " EN LA MISMA DIRECCION (" + aFavor +
                " GRUPOS A FAVOR, " + enContra +
                " EN CONTRA)"
            false -> "EL RESTO DEL MERCADO CONTRADICE " +
                "ESTE PLAN: CONSENSO CONJUNTO " +
                "%+.0f".format(consenso ?: 0.0) +
                " EN DIRECCION CONTRARIA (" + aFavor +
                " GRUPOS A FAVOR, " + enContra +
                " EN CONTRA); LA SIMULACION DE SESIONES " +
                "NO CAMBIA POR ESO, PERO EL RIESGO SUBE"
            null -> if (consenso == null)
                "PRÓXIMAMENTE · SIN CONSENSO CONJUNTO CON " +
                    "DATOS REALES TODAVIA PARA DECIR SI EL " +
                    "MERCADO ACOMPANA O CONTRADICE EL PLAN"
            else "EL RESTO DEL MERCADO ESTA PAREJO " +
                "FRENTE A ESTE PLAN: CONSENSO CONJUNTO " +
                "%+.0f".format(consenso) + " SIN VENTAJA " +
                "CLARA (" + aFavor + " GRUPOS A FAVOR, " +
                enContra + " EN CONTRA)"
        }
        return Complemento149(acompana, texto, evidencias,
            riesgos, faltantes, complemento?.confianza)
    }
}

/**
 * Velas reales de la cotizacion reagrupadas a la
 * temporalidad elegida cuando la resolucion real lo
 * permite; si las velas reales son mas gruesas que la
 * temporalidad se usan tal cual y se declara su
 * resolucion real estimada, nunca se inventan velas
 * mas finas. Devuelve velas y resolucion declarada.
 */
fun velasParaMaquina149(q: Quote?,
    temporalidad: String): Pair<List<Vela>, String> =
    velasParaMaquina149(q?.velas ?: emptyList(),
        temporalidad)

fun velasParaMaquina149(velasBase: List<Vela>,
    temporalidad: String): Pair<List<Vela>, String> {
    val base = velasBase.filter {
        it.tiempoEn > 0 && it.cierre > 0 }
        .sortedBy { it.tiempoEn }
    if (base.size < 2) return base to temporalidad
    val duracion = GraficosVelas.duracionMs(temporalidad)
    val pasoReal = base.zipWithNext { a, b ->
        b.tiempoEn - a.tiempoEn }.filter { it > 0 }
        .sorted().let {
            if (it.isEmpty()) duracion else it[it.size / 2] }
    if (pasoReal <= duracion) {
        val reagrupadas = OHLCVAggregator.desdeVelas(
            base.map { VelaOHLCV(it.tiempoEn, it.apertura,
                it.maximo, it.minimo, it.cierre,
                if (it.volumen > 0) it.volumen else null) },
            temporalidad).map { it.aVela() }
        return reagrupadas to temporalidad
    }
    val resolucion = when {
        pasoReal >= 86_400_000L -> "1D"
        pasoReal >= 14_400_000L -> "4H"
        pasoReal >= 3_600_000L -> "1H"
        pasoReal >= 1_800_000L -> "30M"
        pasoReal >= 900_000L -> "15M"
        pasoReal >= 300_000L -> "5M"
        pasoReal >= 30_000L -> "30S"
        else -> "15S"
    }
    return base to resolucion
}

/**
 * Panel industrial de la maquina del tiempo. Calcula en
 * segundo plano con cache por activo + temporalidad +
 * plan (calculoSegundoPlano92, Dispatchers.Default), asi
 * no congela Senales, la grafica ni el simulador y se
 * recalcula al cambiar la temporalidad elegida o el plan.
 * [completo] muestra historial sesion por sesion y el
 * complemento; la version compacta es para la tarjeta de
 * Senales y la grafica. Sin dato: PROXIMAMENTE rojo
 * pulsable con el motivo, sin porcentajes inventados.
 */
@Composable
fun PanelMaquinaTiempo149(state: UiState, def: AssetDef,
    velas: List<Vela>? = null,
    resolucionReal: String? = null,
    complemento: Complemento128.Resultado? = null,
    completo: Boolean = true,
    compacto: Boolean = false,
    velasCrudas: List<Vela>? = null) {
    val temporalidad = TemporalidadPersistente143.actual
    val q = state.quotes[def.id]
    // Fase 149: historico real largo de esta
    // temporalidad en segundo plano, con cache de 5
    // minutos por activo y temporalidad, para tener
    // sesiones anteriores completas a la misma hora sin
    // descargar en cada recomposicion ni congelar.
    var historico149 by remember(def.id, temporalidad) {
        mutableStateOf<List<Vela>>(emptyList()) }
    LaunchedEffect(def.id, temporalidad) {
        val claveHist = def.id + "|" + temporalidad
        val guardado = CacheHistorico149.mapa[claveHist]
        if (guardado != null &&
            System.currentTimeMillis() - guardado.first <
                5 * 60_000L) {
            historico149 = guardado.second
        } else {
            val traidas = withContext(Dispatchers.IO) {
                runCatching {
                    Red.velasMaquina149(def, temporalidad)
                }.getOrDefault(emptyList()) }
            if (traidas.isNotEmpty()) {
                CacheHistorico149.mapa[claveHist] =
                    System.currentTimeMillis() to traidas
                historico149 = traidas
            }
        }
    }
    val senal = senalIA39(def, q)
    // Fase 152: si Dujani eligio el plan de salida
    // guardado como un solo objeto, la maquina del
    // tiempo usa ese plan (entrada, objetivo y stop
    // elegibles) y declara si difiere del de senalIA39;
    // sin plan elegido manda senalIA39 como antes.
    val ctx152 = androidx.compose.ui.platform
        .LocalContext.current
    val planGuardado152 = remember(def.id) {
        PlanSalida152.elegido152(ctx152, def.id) }
    val plan = planGuardado152?.let {
        PlanSalida152.plan149De152(it,
            q?.precio ?: it.entrada) }
        ?: senal?.let { MaquinaTiempo149.plan149(it) }
    val (velasBase149, resolucionBase149) = when {
        velas != null -> velas to
            (resolucionReal ?: temporalidad)
        velasCrudas != null ->
            velasParaMaquina149(velasCrudas, temporalidad)
        else -> velasParaMaquina149(q, temporalidad)
    }
    // El historico largo real manda cuando trae mas
    // sesiones que las velas ya descargadas.
    val (velasUsadas, resolucion) =
        if (historico149.size > velasBase149.size)
            historico149 to temporalidad
        else velasBase149 to resolucionBase149
    var motivoAbierto by remember(def.id, temporalidad) {
        mutableStateOf(false) }
    val clave = "mt149|" + def.id + "|" + temporalidad +
        "|" + resolucion + "|" + velasUsadas.size + "|" +
        (velasUsadas.lastOrNull()?.tiempoEn ?: 0L) + "|" +
        (velasUsadas.lastOrNull()?.cierre?.times(1000)
            ?.toLong() ?: 0L) + "|" +
        (plan?.entrada?.times(10000)?.toLong() ?: 0L) +
        "|" + (plan?.objetivo?.times(10000)?.toLong()
            ?: 0L) + "|" +
        (plan?.stop?.times(10000)?.toLong() ?: 0L)
    val resultado = calculoSegundoPlano92(clave,
        null as MaquinaTiempo149.Resultado149?) {
        plan?.let {
            MaquinaTiempo149.calcular149(def.simbolo, it,
                velasUsadas, temporalidad, resolucion)
        }?.also { MaquinaTiempo149.guardarUltimo149(it) }
    }
    // Fase 159 ANACRONIA tal cual la imagen aprobada:
    // debajo de la tarjeta de senal (Entrar, Cobrar
    // ganancia y Cortar perdida una sola vez arriba),
    // sin tarjeta Maquina del Tiempo separada
    // repitiendo precios y sin apartado como sales.
    var detalle159 by remember(def.id, temporalidad) {
        mutableStateOf(false) }
    // Fase 165: sin contorno exterior ANACRONÍA, título
    // y botones directos; altura de botones adaptada a
    // la letra y fuente sin placas grandes ni cortada.
    Column(Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ANACRONÍA", color = Ambar41,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f))
            Text(temporalidad + " · " + def.simbolo,
                color = Suave43, fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
        }
        val r = resultado
        if (plan == null || r == null) {
            Chip43("PRÓXIMAMENTE · SIN DATO SUFICIENTE",
                color = Rojo43,
                modifier = Modifier.fillMaxWidth()) {
                motivoAbierto = !motivoAbierto }
            if (motivoAbierto) Text(
                MaquinaTiempo149.motivoSinDato149(plan,
                    velasUsadas),
                color = Rojo43, fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
            else Text("TOCA PARA VER EL MOTIVO · " +
                "TEMPORALIDAD " + temporalidad + " · " +
                velasUsadas.size + " VELAS REALES",
                color = Suave43, fontSize = 12.sp)
            return@Column
        }
        // (cierre columna fase 165 al final)
        val unidad = when (def.categoria.name) {
            "ACCIONES" -> "POR CADA ACCIÓN"
            "CRIPTOMONEDAS" -> "POR CADA MONEDA"
            else -> "POR CADA CONTRATO" }
        val ganancia = abs(plan.objetivo - plan.entrada)
        val perdida = abs(plan.entrada - plan.stop)
        // Fase 168: ANACRONÍA en medio, arriesgas,
        // historial, análisis, operación y cerrar sin
        // contornos ni botones, solo texto; tocar el
        // renglón sigue abriendo el detalle.
        @Composable fun fila159(nombre: String,
                               valor: String, color: Color) {
            Row(Modifier.fillMaxWidth()
                .clickable { detalle159 = !detalle159 }
                .padding(vertical = 3.dp),
                verticalAlignment =
                    Alignment.CenterVertically) {
                    Text(nombre, color = Crema42,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f))
                    Text(valor, color = color,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
        }
        fila159("ARRIESGAS: GANAS",
            formatoPrecio(ganancia,
                MayusculasCore.decimales63(ganancia)) +
                " " + unidad, Verde43)
        fila159("ARRIESGAS: PIERDES",
            formatoPrecio(perdida,
                MayusculasCore.decimales63(perdida)) +
                " " + unidad, Rojo43)
        fila159("HISTORIAL: " + r.disparos +
            " VECES TOCÓ EL PRECIO PARA ENTRAR",
            r.sesionesReales.toString() + " SESIONES",
            Crema42)
        fila159("HISTORIAL: " + r.noDispararon +
            " VECES NO TOCÓ EL PRECIO PARA ENTRAR",
            r.sesionesReales.toString() + " SESIONES",
            Crema42)
        fila159("ANÁLISIS: GANADORA",
            MaquinaTiempo149.pct149(r.pctObjetivo),
            Verde43)
        fila159("ANÁLISIS: PERDEDORA",
            MaquinaTiempo149.pct149(r.pctStop), Rojo43)
        val minutos159 = when (temporalidad.uppercase()) {
            "1M" -> 1L; "5M" -> 5L; "15M" -> 15L
            "30M" -> 30L; "1H" -> 60L; "4H" -> 240L
            "1D" -> 1440L; "1S", "1W" -> 10080L
            else -> 60L }
        val operacion159 = when {
            minutos159 < 60 -> "MINUTOS"
            minutos159 < 1440 -> "HORAS"
            minutos159 < 10080 -> "DÍAS"
            minutos159 < 43200 -> "SEMANAS"
            else -> "MESES" }
        fila159("OPERACIÓN RECOMENDADA:", operacion159,
            Ambar41)
        val cerrar159 = System.currentTimeMillis() +
            minutos159 * 4 * 60_000L
        val fecha159 = java.text.SimpleDateFormat(
            "EEEE dd 'DE' MMMM HH:mm",
            Locale("es", "MX")).format(
            java.util.Date(cerrar159)).uppercase()
        fila159("CERRAR OPERACIÓN:",
            fecha159 + " TU HORA", Ambar41)
        val ultimaVela159 = velasUsadas.lastOrNull()
        val precio159 = q?.precio ?: 0.0
        val falta159 = if (precio159 > 0)
            (plan.entrada - precio159) / precio159 * 100
            else 0.0
        val confirmado159 = ultimaVela159 != null &&
            ((plan.alcista &&
                ultimaVela159.cierre >= plan.entrada) ||
             (!plan.alcista &&
                ultimaVela159.cierre <= plan.entrada))
        Text(if (confirmado159)
                "ENTRAR CONFIRMADO: LA VELA CERRÓ " +
                    "COMPLETA " +
                    (if (plan.alcista) "ENCIMA" else "DEBAJO") +
                    " DE ENTRAR · " +
                    java.text.SimpleDateFormat(
                        "dd/MM HH:mm", Locale("es", "MX"))
                        .format(java.util.Date(
                            ultimaVela159!!.tiempoEn)) +
                    " · CIERRE " +
                    formatoPrecio(ultimaVela159.cierre,
                        MayusculasCore.decimales63(
                            ultimaVela159.cierre))
            else "CONFIRMACIÓN DE ENTRADA: FALTA " +
                (if (falta159 >= 0) "SUBIR " else "BAJAR ") +
                "%.1f %%".format(abs(falta159)) +
                (if (plan.alcista) " PARA COMPRAR/LARGO ALCISTA" else
                    " PARA VENDER/CORTO BAJISTA") +
                " · VELA COMPLETA EN " +
                formatoPrecio(plan.entrada,
                    MayusculasCore.decimales63(plan.entrada)),
            color = Crema42, fontSize = 12.sp,
            fontWeight = FontWeight.Bold)
        // Fase 165: botón igual que arriesgas: NO ENTRAR
        // amarillo sin confirmar; COMPRAR solo verde
        // alcista confirmado; VENDER solo rojo bajista
        // confirmado, con vela real completa.
        fila159(when {
                !confirmado159 -> "NO ENTRAR"
                plan.alcista -> "COMPRAR"
                else -> "VENDER" },
            if (confirmado159) "VELA CONFIRMÓ"
            else "FALTA " +
                (if (falta159 >= 0) "SUBIR " else "BAJAR ") +
                "%.1f %%".format(abs(falta159)),
            when {
                !confirmado159 -> Ambar41
                plan.alcista -> Verde43
                else -> Rojo43 })
        if (planGuardado152 != null) Text(
            PlanSalida152.difiereDeSenal152(
                planGuardado152, senal),
            color = Ambar41, fontSize = 12.sp,
            fontWeight = FontWeight.Bold)
        if (detalle159) {
            Text("DE LAS ACTIVADAS: COBRÓ GANANCIA " +
                r.tocaronObjetivo + " · CORTÓ PÉRDIDA " +
                r.tocaronStop + " · QUEDÓ ABIERTA " +
                r.quedaronAbiertas + " · NO LLEGÓ A " +
                "NINGUNO " +
                MaquinaTiempo149.pct149(r.pctAbierta) +
                " · VENTAJA PROMEDIO POR UNIDAD " +
                formatoPrecio(ganancia,
                    MayusculasCore.decimales63(ganancia)) +
                " CONTRA DESVENTAJA PROMEDIO " +
                formatoPrecio(perdida,
                    MayusculasCore.decimales63(perdida)) +
                " · CONCLUSIÓN: " + r.veredicto,
                color = Crema42, fontSize = 12.sp)
            r.historial.takeLast(14).forEach { sesion ->
                Row(verticalAlignment =
                    Alignment.CenterVertically) {
                    Text(sesion.etiqueta, color = Suave43,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f))
                    Text(when (sesion.desenlace) {
                        MaquinaTiempo149.Desenlace149
                            .OBJETIVO -> "COBRÓ GANANCIA"
                        MaquinaTiempo149.Desenlace149
                            .STOP -> "CORTÓ PÉRDIDA"
                        MaquinaTiempo149.Desenlace149
                            .ABIERTA -> "QUEDÓ ABIERTA"
                        else -> "NO TOCÓ ENTRAR" },
                        color = Crema42, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold)
                } }
            val ia = state.iaAnalisis?.takeIf {
                it.assetId == def.id &&
                    System.currentTimeMillis() -
                        it.generadoEn < 2L * 3600_000 }
            val comp = MaquinaTiempo149.complementar149(
                plan, complemento, state.ajustes.modoIA,
                ia?.let { it.proveedor + " · " + it.modelo +
                    " · " + it.sesgo } ?: "")
            Text(comp.texto, color = Crema42,
                fontSize = 12.sp)
            comp.evidencias.forEach {
                Text("EVIDENCIA · $it", color = Suave43,
                    fontSize = 12.sp) }
            comp.faltantes.forEach {
                Text("FALTA · $it", color = Rojo43,
                    fontSize = 12.sp) }
            Text("SIMULACIÓN CON SESIONES REALES " +
                "ANTERIORES, NUNCA CERTEZA DE COMPRA O " +
                "VENTA. TOCA CUALQUIER RENGLÓN PARA " +
                "CERRAR EL DETALLE.",
                color = Suave43, fontSize = 12.sp)
        }
    }
}


/** Cache del historico largo real de la fase 149 por
 *  activo y temporalidad, 5 minutos. */
object CacheHistorico149 {
    val mapa = ConcurrentHashMap<String,
        Pair<Long, List<Vela>>>()
}
