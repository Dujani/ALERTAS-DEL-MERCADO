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
import androidx.compose.foundation.layout.*
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.min

/**
 * Fase 150: TAMANO EXACTO DE LA POSICION Y TICKET EN
 * PALABRAS CLARAS dentro de Auto Trading en papel,
 * complementado con la IA y con todos los algoritmos.
 *
 * Dentro del ticket de Auto Trading que ya existe, antes
 * de confirmar cualquier operacion en papel, se calcula
 * la cantidad exacta que cabe segun el presupuesto, la
 * perdida maxima por operacion en dolares, la entrada y
 * el stop del plan, respetando al mismo tiempo los
 * cuatro limites de perdida maxima, tope de posicion,
 * orden maxima y efectivo disponible despues de dejar el
 * colchon en caja, diciendo en palabras claras que
 * limite fue el que decidio el tamano, rechazando en
 * claro el plan si el stop esta demasiado lejos para la
 * perdida maxima permitida en vez de achicar la orden a
 * algo inutil, y mostrando el ticket completo en
 * palabras con la perdida maxima en dolares si el precio
 * toca el stop, guardando el si expreso por cada orden,
 * complementandose con la senal, la maquina del tiempo,
 * la IA y todos los algoritmos para mostrar por que ese
 * plan tiene esa entrada, ese objetivo y ese stop, cual
 * es su probabilidad calculada y que tan acompanado esta
 * por el mercado, las noticias, los indicadores y el
 * aprendizaje, pero sin que la IA ni ningun algoritmo
 * pueda saltarse un limite ni convertir un BLOQUEA en un
 * PASA, todo unicamente en papel, sin enviar ninguna
 * orden real a ningun exchange ni a Alpaca, porque el
 * trading real sigue bloqueado hasta que existan backend
 * desplegado, claves sin permiso de retiro, autorizacion
 * expresa por exchange y modalidad y pruebas criticas.
 *
 * Honestidad: el presupuesto reusa el capital total ya
 * existente y la perdida maxima reusa el riesgo por
 * operacion en porcentaje ya existente (perdida maxima
 * en dolares = presupuesto x ese porcentaje), sin
 * duplicar ajustes contradictorios; el tope de posicion,
 * la orden maxima, el colchon en caja y el monto minimo
 * util son campos nuevos editables por Dujani dentro de
 * la app con valores por defecto declarados (tope de
 * posicion 25 % del presupuesto, orden maxima 20 % del
 * presupuesto, colchon en caja 10 % del presupuesto y
 * monto minimo util 25 USD). La cantidad exacta va en
 * unidades del activo: fracciones donde el activo las
 * admite en papel (criptomonedas y divisas) y unidades
 * enteras donde no (acciones, indices, metales y energia
 * en esta app), declarandose en el ticket. Si falta
 * entrada, stop, objetivo o precio real no hay tamano
 * inventado: SIN DATO / PROXIMAMENTE en rojo con el
 * motivo y BLOQUEA. El si expreso por orden queda
 * guardado con el ticket (fecha, activo, cantidad,
 * entrada, stop, objetivo y perdida maxima) en el
 * registro paper existente. La IA y los algoritmos solo
 * explican: nunca alteran el tamano ni el PASA/BLOQUEA,
 * que salen solo de los cuatro limites y de los motivos
 * de riesgo ya existentes (Motor52.motivosRiesgo).
 *
 * Atribucion: la idea de calcular el tamano exacto de la
 * posicion desde el presupuesto, la perdida maxima y la
 * distancia al stop, con ticket en palabras claras, se
 * inspira en Jakeschincariol/day-trader-skill (licencia
 * MIT, copyright 2026 Jake Schincariol), citado tambien
 * en las licencias de terceros dentro de la aplicacion.
 * El codigo es propio.
 */
object TamanoTicket150 {

    /** Valores por defecto declarados de los campos
     *  nuevos; Dujani los edita dentro de la app. */
    const val TOPE_POSICION_PCT_DEFECTO150 = 25.0
    const val ORDEN_MAXIMA_PCT_DEFECTO150 = 20.0
    const val COLCHON_CAJA_PCT_DEFECTO150 = 10.0
    const val MONTO_MINIMO_UTIL_DEFECTO150 = 25.0

    /** Los cuatro limites que mandan sobre el tamano. */
    enum class Limite150(val titulo: String,
                         val enPalabras: String) {
        PERDIDA_MAXIMA("PÉRDIDA MÁXIMA POR OPERACIÓN",
            "la pérdida máxima por operación en dólares: " +
                "con la distancia de la entrada al stop, " +
                "esa pérdida solo permite esta cantidad"),
        TOPE_POSICION("TOPE DE POSICIÓN",
            "el tope de posición: ninguna posición en " +
                "papel puede pasar de ese monto"),
        ORDEN_MAXIMA("ORDEN MÁXIMA",
            "la orden máxima: ninguna orden en papel " +
                "puede pasar de ese monto"),
        EFECTIVO_TRAS_COLCHON(
            "EFECTIVO DISPONIBLE TRAS EL COLCHÓN",
            "el efectivo disponible después de dejar el " +
                "colchón en caja: ese colchón no se toca")
    }

    /** Plan y precio real que entran al calculo; null =
     *  sin dato real, nunca se inventa. */
    data class Datos150(
        val simbolo: String,
        val lado: Lado52,
        val precioReal: Double?,
        val entrada: Double?,
        val stop: Double?,
        val objetivo: Double?,
        val fraccionable: Boolean,
        val categoriaTexto: String,
        val fuentePlan: String
    )

    /** Limites en dolares ya resueltos desde los ajustes
     *  editables; el presupuesto y la perdida maxima
     *  reusan capital y riesgo por operacion existentes. */
    data class Limites150(
        val presupuestoUsd: Double,
        val perdidaMaximaUsd: Double,
        val topePosicionUsd: Double,
        val ordenMaximaUsd: Double,
        val colchonCajaUsd: Double,
        val efectivoDisponibleUsd: Double,
        val montoMinimoUtilUsd: Double,
        val apalancamiento: Int = 1
    ) {
        /** Efectivo que de verdad se puede usar sin tocar
         *  el colchon en caja; con apalancamiento limita
         *  el margen y el monto puede ser ese efectivo
         *  por el multiplicador efectivo, declarandose. */
        val efectivoTrasColchonUsd: Double
            get() = (efectivoDisponibleUsd -
                colchonCajaUsd).coerceAtLeast(0.0)
        val montoPorEfectivoUsd: Double
            get() = efectivoTrasColchonUsd *
                apalancamiento.coerceAtLeast(1)
    }

    data class Resultado150(
        val pasa: Boolean,
        val motivosBloqueo: List<String>,
        val cantidad: Double,
        val montoUsd: Double,
        val limiteDecisivo: Limite150?,
        val limitesEmpatados: List<Limite150>,
        val montoPorLimite: Map<Limite150, Double>,
        val distanciaStop: Double,
        val distanciaStopPct: Double,
        val perdidaSiStopUsd: Double,
        val comisionEstimadaUsd: Double,
        val gananciaSiObjetivoUsd: Double?,
        val relacionR: Double?,
        val lineasTicket: List<String>
    ) {
        val veredicto: String
            get() = if (pasa) "PASA" else "BLOQUEA"
    }

    fun limitesDesde150(e: EstadoTrading52): Limites150 {
        val presupuesto = e.riesgo.capitalTotal
        return Limites150(
            presupuestoUsd = presupuesto,
            perdidaMaximaUsd = presupuesto *
                e.riesgo.riesgoOperacionPct / 100.0,
            topePosicionUsd = presupuesto *
                e.riesgo.topePosicionPct / 100.0,
            ordenMaximaUsd = presupuesto *
                e.riesgo.ordenMaximaPct / 100.0,
            colchonCajaUsd = presupuesto *
                e.riesgo.colchonCajaPct / 100.0,
            efectivoDisponibleUsd = e.disponible,
            montoMinimoUtilUsd =
                e.riesgo.montoMinimoUtilUsd,
            apalancamiento = Motor52.apalEfectivo(e))
    }

    /** Fracciones donde el activo las admite en papel,
     *  enteras donde no, declarandose: criptomonedas y
     *  divisas admiten fraccion de unidad en papel;
     *  acciones, indices, metales y energia van en
     *  unidades enteras en esta app. */
    fun fraccionable150(def: AssetDef): Boolean =
        def.categoria == Categoria.CRIPTO ||
            def.categoria == Categoria.DIVISAS

    fun usd150(v: Double): String =
        (if (v < 0) "-" else "") +
            formatoPrecio(abs(v), 2) + " USD"

    fun cantidadTexto150(cantidad: Double,
                         fraccionable: Boolean): String =
        if (fraccionable)
            "%.8f".format(Locale.US, cantidad)
                .trimEnd('0').trimEnd('.')
                .ifBlank { "0" }
        else "%.0f".format(Locale.US, cantidad)

    /**
     * Calculo exacto del tamano. La cantidad que cabe
     * por perdida maxima es perdida maxima en dolares
     * entre la distancia entrada-stop; el monto de esa
     * cantidad compite contra el tope de posicion, la
     * orden maxima y el efectivo tras el colchon, y el
     * menor de los cuatro decide el tamano, diciendo en
     * palabras cual fue. Si el stop esta demasiado lejos
     * para la perdida maxima permitida (el monto que
     * cabria queda bajo el monto minimo util declarado)
     * el plan se rechaza en claro en vez de achicar la
     * orden a algo inutil. Los motivos extra son los de
     * riesgo ya existentes; la IA y los algoritmos no
     * entran aqui y no pueden cambiar nada de esto.
     */
    fun calcular150(datos: Datos150, limites: Limites150,
        motivosExtra: List<String> = emptyList()):
            Resultado150 {
        val motivos = mutableListOf<String>()
        val precio = datos.precioReal
        val entrada = datos.entrada
        val stop = datos.stop
        val objetivo = datos.objetivo
        if (precio == null || precio <= 0) motivos +=
            "SIN DATO · PRÓXIMAMENTE: FALTA EL PRECIO " +
                "REAL DE " + datos.simbolo +
                " TODAVÍA; SIN PRECIO REAL NO HAY TAMAÑO " +
                "QUE CALCULAR Y NO SE INVENTA"
        if (entrada == null || entrada <= 0) motivos +=
            "SIN DATO · PRÓXIMAMENTE: FALTA LA ENTRADA " +
                "DEL PLAN; SIN ENTRADA NO HAY TAMAÑO QUE " +
                "CALCULAR Y NO SE INVENTA"
        if (stop == null || stop <= 0) motivos +=
            "SIN DATO · PRÓXIMAMENTE: FALTA EL STOP DEL " +
                "PLAN; SIN STOP NO SE SABE CUÁNTO SE " +
                "PIERDE Y NO SE INVENTA UN TAMAÑO"
        if (objetivo == null || objetivo <= 0) motivos +=
            "SIN DATO · PRÓXIMAMENTE: FALTA EL OBJETIVO " +
                "DEL PLAN; EL TICKET COMPLETO NECESITA " +
                "ENTRADA, OBJETIVO Y STOP"
        if (limites.presupuestoUsd <= 0) motivos +=
            "EL PRESUPUESTO ES CERO O MENOS: SUBE EL " +
                "CAPITAL VIRTUAL EN CAPITAL, RIESGO Y " +
                "APALANCAMIENTO PARA PODER CALCULAR"
        if (limites.perdidaMaximaUsd <= 0) motivos +=
            "LA PÉRDIDA MÁXIMA POR OPERACIÓN ES CERO O " +
                "MENOS: SUBE EL RIESGO POR OPERACIÓN " +
                "PARA PODER CALCULAR"
        val distancia = if (entrada != null && stop != null)
            abs(entrada - stop) else 0.0
        if (entrada != null && entrada > 0 &&
            stop != null && stop > 0) {
            val stopBien = if (datos.lado == Lado52.LONG)
                stop < entrada else stop > entrada
            if (!stopBien) motivos +=
                "EL STOP ESTÁ DEL LADO EQUIVOCADO: EN " +
                    datos.lado.name + " EL STOP TIENE QUE " +
                    "QUEDAR " + (if (datos.lado == Lado52.LONG)
                        "DEBAJO" else "ENCIMA") +
                    " DE LA ENTRADA; UN PLAN ASÍ SE " +
                    "RECHAZA, NO SE ARREGLA SOLO"
            if (distancia <= 0) motivos +=
                "EL STOP ESTÁ PEGADO A LA ENTRADA " +
                    "(DISTANCIA CERO): NO SE PUEDE " +
                    "DIVIDIR LA PÉRDIDA MÁXIMA ENTRE CERO"
        }
        if (entrada != null && entrada > 0 &&
            objetivo != null && objetivo > 0) {
            val objetivoBien =
                if (datos.lado == Lado52.LONG)
                    objetivo > entrada
                else objetivo < entrada
            if (!objetivoBien) motivos +=
                "EL OBJETIVO ESTÁ DEL LADO EQUIVOCADO: " +
                    "EN " + datos.lado.name +
                    " EL OBJETIVO TIENE QUE QUEDAR " +
                    (if (datos.lado == Lado52.LONG)
                        "ENCIMA" else "DEBAJO") +
                    " DE LA ENTRADA; UN PLAN ASÍ SE " +
                    "RECHAZA, NO SE ARREGLA SOLO"
        }
        val distanciaPct = if (entrada != null &&
            entrada > 0) distancia / entrada * 100.0
            else 0.0
        val sinPlan = motivos.isNotEmpty()
        // Cantidad exacta por perdida maxima y monto que
        // esa cantidad representa a la entrada del plan.
        val cantidadPorPerdida = if (!sinPlan &&
            distancia > 0)
            limites.perdidaMaximaUsd / distancia else 0.0
        val montoPorPerdida = cantidadPorPerdida *
            (entrada ?: 0.0)
        val montoPorLimite = linkedMapOf(
            Limite150.PERDIDA_MAXIMA to montoPorPerdida,
            Limite150.TOPE_POSICION to
                limites.topePosicionUsd,
            Limite150.ORDEN_MAXIMA to
                limites.ordenMaximaUsd,
            Limite150.EFECTIVO_TRAS_COLCHON to
                limites.montoPorEfectivoUsd)
        var montoExacto = 0.0
        var decisivo: Limite150? = null
        var empatados = emptyList<Limite150>()
        if (!sinPlan) {
            montoExacto = montoPorLimite.values.min()
            empatados = montoPorLimite.entries
                .filter { abs(it.value - montoExacto) <
                    0.005 }.map { it.key }
            decisivo = empatados.firstOrNull()
            // Stop demasiado lejos: en vez de achicar la
            // orden a algo inutil, se rechaza en claro.
            if (montoPorPerdida <
                limites.montoMinimoUtilUsd) motivos +=
                "STOP DEMASIADO LEJOS PARA LA PÉRDIDA " +
                    "MÁXIMA PERMITIDA: LA DISTANCIA DE " +
                    "LA ENTRADA AL STOP ES " +
                    usd150(distancia) + " POR UNIDAD (" +
                    "%.2f".format(Locale.US,
                        distanciaPct) +
                    " % DE LA ENTRADA) Y CON UNA " +
                    "PÉRDIDA MÁXIMA DE " +
                    usd150(limites.perdidaMaximaUsd) +
                    " SOLO CABRÍA UNA ORDEN DE " +
                    usd150(montoPorPerdida) +
                    ", POR DEBAJO DEL MONTO MÍNIMO ÚTIL " +
                    "DE " +
                    usd150(limites.montoMinimoUtilUsd) +
                    " QUE TÚ DECLARASTE; EL PLAN SE " +
                    "RECHAZA EN CLARO EN VEZ DE ACHICAR " +
                    "LA ORDEN A ALGO INÚTIL. ACERCA EL " +
                    "STOP, SUBE TU PÉRDIDA MÁXIMA O BAJA " +
                    "TU MONTO MÍNIMO ÚTIL: ES TU DECISIÓN"
            else if (montoExacto <
                limites.montoMinimoUtilUsd) motivos +=
                "EL TAMAÑO QUE CABE QUEDA INÚTIL: " +
                    (decisivo?.let {
                        "DECIDIÓ " + it.titulo + " Y " }
                        ?: "") +
                    "SOLO CABEN " + usd150(montoExacto) +
                    ", POR DEBAJO DEL MONTO MÍNIMO ÚTIL " +
                    "DE " +
                    usd150(limites.montoMinimoUtilUsd) +
                    " QUE TÚ DECLARASTE; NO SE CONFIRMA " +
                    "UNA ORDEN INÚTIL"
            if (limites.efectivoTrasColchonUsd <= 0)
                motivos +=
                    "SIN EFECTIVO TRAS EL COLCHÓN: EL " +
                        "EFECTIVO DISPONIBLE ES " +
                        usd150(
                            limites.efectivoDisponibleUsd) +
                        " Y EL COLCHÓN EN CAJA QUE NO SE " +
                        "TOCA ES " +
                        usd150(limites.colchonCajaUsd) +
                        "; NO QUEDA NADA PARA OPERAR SIN " +
                        "TOCAR EL COLCHÓN"
        }
        // Cantidad exacta en unidades del activo:
        // fracciones donde las admite en papel, enteras
        // donde no (redondeando hacia abajo para no
        // pasarse de ningun limite).
        var cantidad = if (!sinPlan && entrada != null &&
            entrada > 0) montoExacto / entrada else 0.0
        if (!datos.fraccionable && cantidad > 0) {
            cantidad = floor(cantidad)
            if (cantidad < 1.0) motivos +=
                "NO CABE NI UNA UNIDAD ENTERA DE " +
                    datos.simbolo + ": ESTE ACTIVO VA EN " +
                    "UNIDADES ENTERAS EN PAPEL (" +
                    datos.categoriaTexto +
                    ") Y EL TAMAÑO QUE CABE ES MENOS " +
                    "QUE UNA UNIDAD; NO SE REDONDEA HACIA " +
                    "ARRIBA PORQUE ESO SE PASARÍA DE UN " +
                    "LÍMITE"
        }
        val monto = if (entrada != null)
            cantidad * entrada else 0.0
        val perdidaSiStop = cantidad * distancia
        val comision = monto * Motor52.COMISION_PAPER * 2
        val ganancia = if (objetivo != null &&
            entrada != null)
            cantidad * abs(objetivo - entrada) else null
        val relacionR = if (perdidaSiStop > 0 &&
            ganancia != null)
            ganancia / perdidaSiStop else null
        motivos += motivosExtra
        val pasa = motivos.isEmpty() && cantidad > 0 &&
            monto > 0
        val lineas = lineasTicket150(datos, limites,
            pasa, motivos, cantidad, monto, decisivo,
            empatados, montoPorLimite, distancia,
            distanciaPct, perdidaSiStop, comision,
            ganancia, relacionR)
        return Resultado150(pasa, motivos, cantidad,
            monto, decisivo, empatados, montoPorLimite,
            distancia, distanciaPct, perdidaSiStop,
            comision, ganancia, relacionR, lineas)
    }

    /**
     * Evaluacion completa contra el estado paper real:
     * primero el tamano exacto con los cuatro limites y
     * despues los motivos de riesgo ya existentes con
     * ese monto. La IA y los algoritmos no entran aqui.
     */
    fun evaluar150(e: EstadoTrading52, datos: Datos150,
        edadDatoMs: Long = 0,
        liquidezUsd: Double? = null): Resultado150 {
        val limites = limitesDesde150(e)
        val primero = calcular150(datos, limites)
        if (primero.montoUsd <= 0) return primero
        // Fase 154: el ticket tambien pasa por las
        // reglas nuevas (dia, ventana, calendario,
        // bloqueados, recompensa minima, day trader)
        // con el simbolo y la categoria del plan.
        val categoria154 = Categoria.entries
            .firstOrNull {
                it.name == datos.categoriaTexto ||
                    it.etiqueta.uppercase() ==
                        datos.categoriaTexto }
        val extra = Motor52.motivosRiesgo(e,
            primero.montoUsd, datos.entrada ?: 0.0,
            datos.stop, edadDatoMs, liquidezUsd,
            objetivo154 = datos.objetivo,
            simbolo154 = datos.simbolo,
            categoria154 = categoria154)
        return if (extra.isEmpty()) primero
            else calcular150(datos, limites, extra)
    }

    /** Ticket completo en palabras claras. */
    fun lineasTicket150(datos: Datos150,
        limites: Limites150, pasa: Boolean,
        motivos: List<String>, cantidad: Double,
        monto: Double, decisivo: Limite150?,
        empatados: List<Limite150>,
        montoPorLimite: Map<Limite150, Double>,
        distancia: Double, distanciaPct: Double,
        perdidaSiStop: Double, comision: Double,
        ganancia: Double?, relacionR: Double?):
            List<String> {
        val l = mutableListOf<String>()
        l += (if (pasa) "PASA" else "BLOQUEA") +
            " · TICKET EN PAPEL " + datos.lado.name +
            " " + datos.simbolo +
            " · SIN DINERO REAL, SIN ORDEN A NINGÚN " +
            "EXCHANGE NI A ALPACA"
        l += "PRECIO REAL AHORA: " +
            (datos.precioReal?.let { usd150(it) }
                ?: "SIN DATO · PRÓXIMAMENTE")
        l += "EL PLAN (" + datos.fuentePlan + "): " +
            "ENTRADA " + (datos.entrada?.let { usd150(it) }
                ?: "SIN DATO") + ", OBJETIVO " +
            (datos.objetivo?.let { usd150(it) }
                ?: "SIN DATO") + ", STOP " +
            (datos.stop?.let { usd150(it) }
                ?: "SIN DATO")
        if (distancia > 0) l +=
            "DISTANCIA DE LA ENTRADA AL STOP: " +
                usd150(distancia) + " POR UNIDAD (" +
                "%.2f".format(Locale.US, distanciaPct) +
                " % DE LA ENTRADA); ESA DISTANCIA ES LA " +
                "QUE MANDA CUÁNTO CABE"
        l += "TU PRESUPUESTO EN PAPEL: " +
            usd150(limites.presupuestoUsd) +
            " · TU PÉRDIDA MÁXIMA POR OPERACIÓN: " +
            usd150(limites.perdidaMaximaUsd) +
            " · TU TOPE DE POSICIÓN: " +
            usd150(limites.topePosicionUsd) +
            " · TU ORDEN MÁXIMA: " +
            usd150(limites.ordenMaximaUsd) +
            " · TU COLCHÓN EN CAJA QUE NO SE TOCA: " +
            usd150(limites.colchonCajaUsd) +
            " · EFECTIVO DISPONIBLE: " +
            usd150(limites.efectivoDisponibleUsd) +
            " · EFECTIVO TRAS EL COLCHÓN: " +
            usd150(limites.efectivoTrasColchonUsd) +
            (if (limites.apalancamiento > 1)
                " · CON APALANCAMIENTO EFECTIVO " +
                    limites.apalancamiento +
                    "x EL EFECTIVO LIMITA EL MARGEN Y " +
                    "EL MONTO PUEDE LLEGAR A " +
                    usd150(limites.montoPorEfectivoUsd)
             else "")
        montoPorLimite.forEach { (limite, montoLimite) ->
            l += "POR " + limite.titulo + " CABRÍAN " +
                usd150(montoLimite) +
                if (limite == decisivo)
                    " ← ESTE LÍMITE DECIDIÓ EL TAMAÑO"
                else ""
        }
        if (decisivo != null) l +=
            "EL LÍMITE QUE DECIDIÓ EL TAMAÑO FUE " +
                decisivo.titulo + ": " +
                decisivo.enPalabras +
                (if (empatados.size > 1)
                    ". EMPATÓ CON " + empatados
                        .filter { it != decisivo }
                        .joinToString(" Y ") { it.titulo } +
                        " EN EL MISMO MONTO"
                 else "") +
                ". NINGÚN OTRO LÍMITE SE PASÓ"
        l += "CANTIDAD EXACTA QUE CABE: " +
            cantidadTexto150(cantidad,
                datos.fraccionable) + " " + datos.simbolo +
            " (" + (if (datos.fraccionable)
                "ESTE ACTIVO ADMITE FRACCIONES DE " +
                    "UNIDAD EN PAPEL"
                else "ESTE ACTIVO VA EN UNIDADES " +
                    "ENTERAS EN PAPEL, REDONDEADO HACIA " +
                    "ABAJO PARA NO PASARSE DE NINGÚN " +
                    "LÍMITE") + " · " +
            datos.categoriaTexto + ") POR " +
            usd150(monto)
        l += "SI EL PRECIO TOCA EL STOP, LA PÉRDIDA " +
            "MÁXIMA DE ESTA ORDEN EN PAPEL ES " +
            usd150(perdidaSiStop) +
            " (MÁS LA COMISIÓN PAPER ESTIMADA DE " +
            "ENTRADA Y SALIDA, " + usd150(comision) +
            "); NUNCA MÁS QUE TU PÉRDIDA MÁXIMA DE " +
            usd150(limites.perdidaMaximaUsd) +
            " POR EL TAMAÑO CALCULADO"
        if (ganancia != null) l +=
            "SI EL PRECIO TOCA EL OBJETIVO, LA " +
                "GANANCIA EN PAPEL SERÍA " +
                usd150(ganancia) +
                (relacionR?.let {
                    " (" + "%.2f".format(Locale.US, it) +
                        " VECES LO QUE SE ARRIESGA, " +
                        "RELACIÓN OBJETIVO/RIESGO)"
                } ?: "") +
                "; NO ES UNA PROMESA, ES LA CUENTA " +
                "DEL PLAN"
        motivos.forEach { l += "BLOQUEA: $it" }
        l += "LA IA Y TODOS LOS ALGORITMOS SOLO " +
            "EXPLICAN ESTE PLAN ABAJO: NO PUEDEN " +
            "SALTARSE NINGÚN LÍMITE NI CONVERTIR UN " +
            "BLOQUEA EN UN PASA. EL TAMAÑO Y EL " +
            "PASA/BLOQUEA SALEN SOLO DE LOS CUATRO " +
            "LÍMITES Y DE LOS MOTIVOS DE RIESGO"
        l += "TODO ÚNICAMENTE EN PAPEL: NO SE ENVÍA " +
            "NINGUNA ORDEN REAL A NINGÚN EXCHANGE NI A " +
            "ALPACA. EL TRADING REAL SIGUE BLOQUEADO " +
            "HASTA QUE EXISTAN BACKEND DESPLEGADO, " +
            "CLAVES SIN PERMISO DE RETIRO, " +
            "AUTORIZACIÓN EXPRESA POR EXCHANGE Y " +
            "MODALIDAD Y PRUEBAS CRÍTICAS"
        return l
    }

    /**
     * Explicacion complementaria con la senal, la
     * maquina del tiempo ya calculada, la IA y todos los
     * algoritmos (consenso por grupos de Complemento128
     * sin contar dos veces la misma evidencia). Solo
     * explica por que el plan tiene esa entrada, ese
     * objetivo y ese stop, cual es su probabilidad
     * calculada y que tan acompanado esta; nunca altera
     * el tamano ni el PASA/BLOQUEA ya calculados.
     */
    fun explicar150(datos: Datos150,
        senal: SenalIA39?,
        probabilidadMaquinaTiempo: String,
        complemento: Complemento128.Resultado?,
        modoIAElegido: String,
        iaDetalle: String): List<String> {
        val l = mutableListOf<String>()
        if (senal != null) l +=
            "POR QUÉ ESA ENTRADA, ESE OBJETIVO Y ESE " +
                "STOP: SALEN DE LA SEÑAL IA YA " +
                "IMPLEMENTADA (senalIA39), LA MISMA DE " +
                "LAS TARJETAS, LAS NOTIFICACIONES Y EL " +
                "SIMULADOR: DIRECCIÓN " +
                (if (senal.alcista) "ALCISTA"
                 else "BAJISTA") +
                ", CONFIANZA INFORMATIVA " +
                senal.confianza + " %, FUERZA " +
                senal.fuerza + " (" +
                senal.fuerzaEtiqueta +
                "), VARIACIÓN 24 H " +
                "%+.2f".format(Locale.US,
                    senal.variacion24h) +
                " %; LA ENTRADA QUEDA CERCA DEL " +
                "PRECIO REAL, EL OBJETIVO A DOS VECES " +
                "LA DISTANCIA AL STOP EN LA DIRECCIÓN " +
                "DE LA SEÑAL Y EL STOP A LA DISTANCIA " +
                "QUE MARCA LA VOLATILIDAD REAL DE LA " +
                "SERIE. NO ES RECOMENDACIÓN DE COMPRA " +
                "NI VENTA"
        else l +=
            "SIN DATO · PRÓXIMAMENTE: TODAVÍA NO HAY " +
                "SEÑAL IA DE " + datos.simbolo +
                " CON COTIZACIÓN REAL PARA EXPLICAR LA " +
                "ENTRADA, EL OBJETIVO Y EL STOP; NO SE " +
                "INVENTA UNA EXPLICACIÓN"
        l += "PROBABILIDAD CALCULADA DEL PLAN: " +
            probabilidadMaquinaTiempo +
            " (MÁQUINA DEL TIEMPO DE LA FASE 149, YA " +
            "CALCULADA CONTRA SESIONES ANTERIORES " +
            "REALES; AQUÍ NO SE RECALCULA OTRA COSA " +
            "NI LA IA INVENTA LA PROBABILIDAD)"
        val plan = if (datos.entrada != null &&
            datos.objetivo != null && datos.stop != null)
            MaquinaTiempo149.Plan149(
                datos.lado == Lado52.LONG,
                datos.entrada, datos.objetivo,
                datos.stop,
                datos.precioReal ?: datos.entrada)
            else null
        if (plan != null) {
            val comp = MaquinaTiempo149.complementar149(
                plan, complemento, modoIAElegido,
                iaDetalle)
            l += "QUÉ TAN ACOMPAÑADO ESTÁ EL PLAN: " +
                comp.texto
            comp.confianza?.let { l +=
                "CONFIANZA DEL COMPLEMENTO CONJUNTO " +
                    "%.0f".format(Locale.US, it) +
                    " % (COBERTURA Y ACUERDO DE " +
                    "GRUPOS, NO PROBABILIDAD DE GANAR)" }
            comp.evidencias.forEach {
                l += "EVIDENCIA · $it" }
            comp.riesgos.forEach {
                l += "RIESGO · $it" }
            comp.faltantes.forEach {
                l += "FALTA · $it" }
        } else l +=
            "SIN DATO · PRÓXIMAMENTE: SIN ENTRADA, " +
                "OBJETIVO Y STOP COMPLETOS NO SE PUEDE " +
                "DECIR QUÉ TAN ACOMPAÑADO ESTÁ EL PLAN"
        l += "ESTA EXPLICACIÓN NO CAMBIA EL TAMAÑO NI " +
            "EL PASA/BLOQUEA: AUNQUE LA IA Y TODOS " +
            "LOS ALGORITMOS ACOMPAÑEN, UN BLOQUEA " +
            "SIGUE BLOQUEANDO, Y AUNQUE CONTRADIGAN, " +
            "EL TAMAÑO CALCULADO NO SE ACHICA NI SE " +
            "AGRANDA POR ESO"
        return l
    }

    /** Si expreso guardado con el ticket en el registro
     *  paper existente, por cada orden confirmada. */
    fun guardarSiExpreso150(e: EstadoTrading52,
        datos: Datos150, r: Resultado150,
        ahoraMs: Long = System.currentTimeMillis()):
            TicketGuardado150 {
        val ticket = TicketGuardado150(
            fechaEn = ahoraMs,
            simbolo = datos.simbolo,
            lado = datos.lado.name,
            cantidad = r.cantidad,
            entrada = datos.entrada ?: 0.0,
            stop = datos.stop ?: 0.0,
            objetivo = datos.objetivo ?: 0.0,
            perdidaMaximaUsd = r.perdidaSiStopUsd,
            montoUsd = r.montoUsd,
            limiteDecisivo = r.limiteDecisivo?.titulo
                ?: "SIN LÍMITE DECISIVO",
            pasa = r.pasa,
            siExpreso = true)
        e.tickets150.add(0, ticket)
        while (e.tickets150.size > 200)
            e.tickets150.removeAt(
                e.tickets150.lastIndex)
        e.registrar("TICKET PAPER SÍ EXPRESO",
            ticket.resumen150())
        return ticket
    }
}

/** Ticket guardado con el si expreso de Dujani por cada
 *  orden en papel confirmada. */
data class TicketGuardado150(
    val fechaEn: Long,
    val simbolo: String,
    val lado: String,
    val cantidad: Double,
    val entrada: Double,
    val stop: Double,
    val objetivo: Double,
    val perdidaMaximaUsd: Double,
    val montoUsd: Double,
    val limiteDecisivo: String,
    val pasa: Boolean,
    val siExpreso: Boolean
) {
    fun resumen150(): String {
        val fecha = SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss", Locale.US)
            .format(Date(fechaEn))
        return fecha + " · SÍ EXPRESO " +
            (if (siExpreso) "DADO" else "NO DADO") +
            " · " + lado + " " + simbolo + " · CANTIDAD " +
            "%.8f".format(Locale.US, cantidad)
                .trimEnd('0').trimEnd('.') +
            " · ENTRADA " +
            TamanoTicket150.usd150(entrada) +
            " · STOP " + TamanoTicket150.usd150(stop) +
            " · OBJETIVO " +
            TamanoTicket150.usd150(objetivo) +
            " · PÉRDIDA MÁXIMA SI TOCA EL STOP " +
            TamanoTicket150.usd150(perdidaMaximaUsd) +
            " · MONTO " +
            TamanoTicket150.usd150(montoUsd) +
            " · DECIDIÓ " + limiteDecisivo +
            " · " + (if (pasa) "PASA" else "BLOQUEA") +
            " · SOLO PAPEL"
    }
}

/**
 * Panel del ticket dentro de Operaciones Paper: tamano
 * exacto con los cuatro limites editables, ticket
 * completo en palabras claras, explicacion con la senal,
 * la maquina del tiempo ya calculada, la IA y todos los
 * algoritmos, y el registro de tickets con si expreso.
 * Mismo diseno industrial de placas con relieve y
 * colores existentes, titulos 15 y
 * descripciones/numeros 12.
 */
@Composable
fun PanelTicket150(state: UiState, def: AssetDef,
    e: EstadoTrading52, datos: TamanoTicket150.Datos150,
    resultado: TamanoTicket150.Resultado150,
    alGuardar: () -> Unit) {
    var motivoAbierto by remember(def.id) {
        mutableStateOf(false) }
    var perdidaTexto by remember(def.id) {
        mutableStateOf("") }
    var topeTexto by remember(def.id) {
        mutableStateOf("") }
    var ordenTexto by remember(def.id) {
        mutableStateOf("") }
    var colchonTexto by remember(def.id) {
        mutableStateOf("") }
    var minimoTexto by remember(def.id) {
        mutableStateOf("") }
    val limites = TamanoTicket150.limitesDesde150(e)
    // Complemento conjunto ya existente (indicadores
    // visibles con voto interno, 31 algoritmos de
    // mercado, internos y de noticias hasta 50, noticias
    // relevantes, IA disponible, aprendizaje y
    // miedo/codicia) en segundo plano, sin duplicar la
    // misma evidencia; solo explica, no decide el tamano.
    val q = state.quotes[def.id]
    val serie = cierres43(state, def.id)
    val velas = q?.velas ?: emptyList()
    val noticiasActivo = state.expedientes.filter { ex ->
        def.id in ex.activos ||
            ex.titulo.contains(def.simbolo, true) ||
            ex.titulo.contains(def.nombre, true) }
    fun impacto150(soloVerificadas: Boolean): Double? {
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
    val clave150 = "ticket150|" + def.id + "|" +
        serie.size + "|" +
        (serie.lastOrNull()?.times(1000)?.toLong() ?: 0L) +
        "|" + velas.size + "|" +
        state.miedoCodicia?.valor + "|" +
        noticiasActivo.size + "|" +
        (q?.actualizadoEn ?: 0L)
    val complemento = calculoSegundoPlano92(clave150,
        null as Complemento128.Resultado?) {
        val resultados = Algoritmos31.calcular(serie,
            velas, state.miedoCodicia?.valor,
            state.quotes.values
                .filter { it.assetId != def.id }
                .map { it.serie }
                .filter { it.size >= 30 },
            impacto150(false), impacto150(true))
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
            noticiasImpacto = impacto150(false),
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
    val senal = senalIA39(def, q)
    val ia = state.iaAnalisis?.takeIf {
        it.assetId == def.id &&
            System.currentTimeMillis() - it.generadoEn <
                2L * 3600_000 }
    Placa43(Modifier.fillMaxWidth(),
        acento = if (resultado.pasa) Verde43
            else Rojo43) { Column(
        verticalArrangement =
            Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment =
            Alignment.CenterVertically) {
            Text("TAMAÑO EXACTO Y TICKET EN PALABRAS",
                color = Ambar41, fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f))
            Text(resultado.veredicto,
                color = if (resultado.pasa) Verde43
                    else Rojo43,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold)
        }
        Text("ANTES DE CONFIRMAR CUALQUIER OPERACIÓN " +
            "EN PAPEL SE CALCULA LA CANTIDAD EXACTA " +
            "QUE CABE SEGÚN TU PRESUPUESTO, TU " +
            "PÉRDIDA MÁXIMA POR OPERACIÓN EN " +
            "DÓLARES, LA ENTRADA Y EL STOP DEL PLAN, " +
            "RESPETANDO LOS CUATRO LÍMITES. SOLO " +
            "PAPEL: NINGUNA ORDEN REAL A NINGÚN " +
            "EXCHANGE NI A ALPACA.",
            color = Suave43, fontSize = 12.sp)
        Row(horizontalArrangement =
            Arrangement.spacedBy(9.dp)) {
            Dato43("CANTIDAD EXACTA",
                TamanoTicket150.cantidadTexto150(
                    resultado.cantidad,
                    datos.fraccionable) + " " +
                    datos.simbolo,
                if (resultado.pasa) Verde43 else Rojo43,
                Modifier.weight(1f))
            Dato43("MONTO EN PAPEL",
                TamanoTicket150.usd150(
                    resultado.montoUsd),
                Crema42, Modifier.weight(1f))
        }
        Row(horizontalArrangement =
            Arrangement.spacedBy(9.dp)) {
            Dato43("PÉRDIDA MÁXIMA SI TOCA EL STOP",
                TamanoTicket150.usd150(
                    resultado.perdidaSiStopUsd),
                Rojo43, Modifier.weight(1f))
            Dato43("DECIDIÓ EL TAMAÑO",
                resultado.limiteDecisivo?.titulo
                    ?: "SIN DATO",
                Ambar41, Modifier.weight(1f))
        }
        if (!resultado.pasa) {
            Chip43("PRÓXIMAMENTE · BLOQUEA · TOCA " +
                "PARA VER EL MOTIVO",
                color = Rojo43,
                modifier = Modifier.fillMaxWidth()) {
                motivoAbierto = !motivoAbierto }
            if (motivoAbierto)
                resultado.motivosBloqueo.forEach {
                    Text(it, color = Rojo43,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold) }
        }
        resultado.lineasTicket.forEach { linea ->
            Text(linea, color = when {
                linea.startsWith("BLOQUEA:") -> Rojo43
                linea.startsWith("PASA") -> Verde43
                else -> Suave43 },
                fontSize = 12.sp,
                fontWeight = if (linea.startsWith(
                        "PASA") ||
                    linea.startsWith("BLOQUEA"))
                    FontWeight.ExtraBold
                    else FontWeight.Normal)
        }
        // Limites editables por Dujani dentro de la app,
        // con valores por defecto declarados; el
        // presupuesto y la perdida maxima reusan capital
        // y riesgo por operacion ya existentes.
        Text("TUS LÍMITES EDITABLES",
            color = Ambar41, fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold)
        Text("PRESUPUESTO " +
            TamanoTicket150.usd150(
                limites.presupuestoUsd) +
            " (ES TU CAPITAL VIRTUAL YA EXISTENTE, " +
            "EDITABLE EN CAPITAL, RIESGO Y " +
            "APALANCAMIENTO) · PÉRDIDA MÁXIMA " +
            TamanoTicket150.usd150(
                limites.perdidaMaximaUsd) +
            " (ES TU RIESGO POR OPERACIÓN YA " +
            "EXISTENTE, " +
            "%.2f".format(Locale.US,
                e.riesgo.riesgoOperacionPct) +
            " % DEL PRESUPUESTO) · TOPE DE POSICIÓN " +
            TamanoTicket150.usd150(
                limites.topePosicionUsd) + " (" +
            "%.1f".format(Locale.US,
                e.riesgo.topePosicionPct) +
            " % DEL PRESUPUESTO, POR DEFECTO " +
            TamanoTicket150
                .TOPE_POSICION_PCT_DEFECTO150
                .toInt() +
            " %) · ORDEN MÁXIMA " +
            TamanoTicket150.usd150(
                limites.ordenMaximaUsd) + " (" +
            "%.1f".format(Locale.US,
                e.riesgo.ordenMaximaPct) +
            " % DEL PRESUPUESTO, POR DEFECTO " +
            TamanoTicket150
                .ORDEN_MAXIMA_PCT_DEFECTO150
                .toInt() +
            " %) · COLCHÓN EN CAJA " +
            TamanoTicket150.usd150(
                limites.colchonCajaUsd) + " (" +
            "%.1f".format(Locale.US,
                e.riesgo.colchonCajaPct) +
            " % DEL PRESUPUESTO, POR DEFECTO " +
            TamanoTicket150
                .COLCHON_CAJA_PCT_DEFECTO150
                .toInt() +
            " %) · MONTO MÍNIMO ÚTIL " +
            TamanoTicket150.usd150(
                limites.montoMinimoUtilUsd) +
            " (POR DEFECTO " +
            TamanoTicket150
                .MONTO_MINIMO_UTIL_DEFECTO150
                .toInt() + " USD)",
            color = Suave43, fontSize = 12.sp)
        Campo150(perdidaTexto, { perdidaTexto = it },
            "PÉRDIDA MÁXIMA POR OPERACIÓN EN USD")
        Campo150(topeTexto, { topeTexto = it },
            "TOPE DE POSICIÓN EN USD")
        Campo150(ordenTexto, { ordenTexto = it },
            "ORDEN MÁXIMA EN USD")
        Campo150(colchonTexto, { colchonTexto = it },
            "COLCHÓN EN CAJA EN USD")
        Campo150(minimoTexto, { minimoTexto = it },
            "MONTO MÍNIMO ÚTIL EN USD")
        Chip43("GUARDAR MIS LÍMITES DEL TICKET",
            modifier = Modifier.fillMaxWidth()) {
            val presupuesto =
                e.riesgo.capitalTotal.coerceAtLeast(1.0)
            perdidaTexto.toDoubleOrNull()
                ?.takeIf { it > 0 }?.let {
                    e.riesgo.riesgoOperacionPct =
                        (it / presupuesto * 100.0)
                            .coerceIn(0.01, 100.0)
                    e.riesgo.perfil = "PERSONALIZADO" }
            topeTexto.toDoubleOrNull()
                ?.takeIf { it > 0 }?.let {
                    e.riesgo.topePosicionPct =
                        (it / presupuesto * 100.0)
                            .coerceIn(0.01, 1000.0) }
            ordenTexto.toDoubleOrNull()
                ?.takeIf { it > 0 }?.let {
                    e.riesgo.ordenMaximaPct =
                        (it / presupuesto * 100.0)
                            .coerceIn(0.01, 1000.0) }
            colchonTexto.toDoubleOrNull()
                ?.takeIf { it >= 0 }?.let {
                    e.riesgo.colchonCajaPct =
                        (it / presupuesto * 100.0)
                            .coerceIn(0.0, 1000.0) }
            minimoTexto.toDoubleOrNull()
                ?.takeIf { it >= 0 }?.let {
                    e.riesgo.montoMinimoUtilUsd = it }
            e.registrar("LÍMITES TICKET",
                "Pérdida máxima, tope, orden máxima, " +
                    "colchón y mínimo útil editados")
            perdidaTexto = ""; topeTexto = ""
            ordenTexto = ""; colchonTexto = ""
            minimoTexto = ""
            alGuardar()
        }
        // Explicacion con senal, maquina del tiempo ya
        // calculada, IA y todos los algoritmos; solo
        // explica, nunca altera tamano ni PASA/BLOQUEA.
        Text("POR QUÉ ESTE PLAN Y QUÉ TAN " +
            "ACOMPAÑADO ESTÁ",
            color = Ambar41, fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold)
        TamanoTicket150.explicar150(datos, senal,
            MaquinaTiempo149.ultimoTexto149(
                datos.simbolo),
            complemento, state.ajustes.modoIA,
            ia?.let {
                it.proveedor + " · " + it.modelo +
                    " · " + it.modoUsado + " · " +
                    it.sesgo + " · CONFIANZA IA " +
                    it.confianza + " % (ESTIMACIÓN " +
                    "DE LA IA, NO LA PROBABILIDAD " +
                    "DE LA SIMULACIÓN)" } ?: "")
            .forEach { linea ->
                Text(linea, color = when {
                    linea.startsWith("RIESGO") ->
                        Rojo43
                    linea.startsWith("FALTA") ->
                        Rojo43
                    else -> Suave43 },
                    fontSize = 12.sp) }
        // Maquina del tiempo completa ya implementada
        // (probabilidades ya calculadas contra sesiones
        // reales, sin recalcular otra cosa aqui) con el
        // mismo complemento conjunto.
        PanelMaquinaTiempo149(state, def,
            complemento = complemento)
        // Registro paper existente: tickets con el si
        // expreso guardado por cada orden confirmada.
        Text("TICKETS CON TU SÍ EXPRESO GUARDADO (" +
            e.tickets150.size + ")",
            color = Ambar41, fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold)
        if (e.tickets150.isEmpty()) Text(
            "SIN TICKETS CONFIRMADOS TODAVÍA: AL " +
                "CONFIRMAR UNA ORDEN EN PAPEL TU SÍ " +
                "EXPRESO QUEDA GUARDADO AQUÍ CON " +
                "FECHA, ACTIVO, CANTIDAD, ENTRADA, " +
                "STOP, OBJETIVO Y PÉRDIDA MÁXIMA",
            color = Suave43, fontSize = 12.sp)
        e.tickets150.take(10).forEach { t ->
            Text(t.resumen150(), color = Crema42,
                fontSize = 12.sp)
        }
    } }
}

@Composable
fun Campo150(valor: String, alCambiar: (String) -> Unit,
             etiqueta: String) {
    OutlinedTextField(value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) }, singleLine = true,
        modifier = Modifier.fillMaxWidth()
            .altoMinContorno69(56f))
}
