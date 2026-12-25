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
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

/**
 * Fase 153: ESCANER DE LOS TRES SETUPS CON NOMBRE PROPIO
 * sobre todo el mercado por lotes en Mercado y Senales,
 * complementado con la IA y con todos los algoritmos.
 *
 * Se detectan con definicion cerrada y nombre propio la
 * ruptura del rango de apertura, la bandera alcista y el
 * rebote de sobreventa, ademas de los setups de premercado
 * donde la fuente de datos de premercado reales, adaptados
 * a todo el mercado que FENXI sigue sin excepcion y no
 * solamente a acciones de Estados Unidos, trabajando por
 * lotes y bajo demanda y declarando la cobertura real y
 * cuantos mercados tienen cotizacion real en ese momento,
 * con los filtros de precio minimo y volumen minimo
 * declarados en pantalla, mostrando la lista de candidatos
 * del dia en Mercado con cada candidato identificado por su
 * setup con nombre, su senal completa, el voto de los
 * treinta y un algoritmos de mercado, el voto de los
 * algoritmos internos y de noticias del total de cincuenta,
 * los indicadores visibles, el aprendizaje, las noticias
 * relevantes, la entrada, el objetivo y el stop ya
 * calculados, la probabilidad de la maquina del tiempo
 * cuando haya velas reales suficientes y el acceso directo
 * a su grafica con las mini ventanas, complementandose con
 * la IA disponible para explicar que apoya y que
 * contradice cada candidato, sin repetir la puntuacion
 * general que ya existe como si el setup y el consenso
 * fueran exactamente la misma informacion, y usando el
 * universo de acciones de los directorios publicos de
 * Nasdaq Trader como fuente nueva declarada sin clave y
 * verificada respondiendo antes de prometerla.
 *
 * Verificacion en vivo 2026-12-25 antes de prometerla:
 * https://www.nasdaqtrader.com/dynamic/SymDir/
 * nasdaqlisted.txt respondio 200 sin clave (346.608 bytes,
 * 5.588 lineas) y otherlisted.txt respondio 200 sin clave
 * (544.897 bytes, 7.720 lineas). Son directorios de
 * simbolos, no cotizaciones: el precio y las velas de cada
 * simbolo salen de las fuentes reales ya existentes
 * (Yahoo Finance para acciones) y si un simbolo no trae
 * velas reales se declara fallado con su motivo, nunca se
 * inventa su cotizacion. El tiempo real de pago de Nasdaq
 * Trader no se usa ni se promete.
 *
 * Premercado honesto: solo donde la fuente da premercado
 * real. Verificado en vivo 2026-12-25: Yahoo Finance
 * chart con includePrePost=true trae velas de premercado
 * reales (04:00-09:30 America/New_York) y declara
 * hasPrePostMarketData y el periodo pre en su respuesta;
 * sin ese dato real no hay setup de premercado y se
 * declara SIN DATO/PRÓXIMAMENTE con el motivo, sin fingir
 * premercado en cripto 24/7 ni en mercados sin premercado.
 *
 * Definiciones cerradas (del repositorio MIT ya
 * atribuido): ruptura del rango de apertura = primer
 * cierre completo de vela de cinco minutos sobre el
 * maximo del rango de quince minutos (sesion real o
 * ventana equivalente declarada como la fase 152);
 * bandera alcista = subida mayor que diez por ciento en
 * diez sesiones y luego cinco cierres dentro de un rango
 * de cinco por ciento; rebote de sobreventa = RSI de
 * catorce Wilder menor que treinta ayer y hoy cierre al
 * alza; premercado solo donde la fuente de premercado
 * real (ruptura del maximo cierre de veinte dias,
 * recuperacion de la media de veinte y sobreventa RSI
 * menor que treinta), declarándolo.
 *
 * Sin descargar miles al abrir: el escaner trabaja bajo
 * demanda, por lotes con progreso real y cobertura
 * declarada (escaneados sobre total, con cotizacion real,
 * filtrados, sin velas suficientes y fallados con su
 * motivo), con cache compartida entre Mercado y Senales y
 * sin congelar la pantalla. Un candidato sin velas reales
 * suficientes se declara; no se inventa setup ni
 * probabilidad. Sin ejecutor de ordenes reales: esto
 * detecta y explica, no compra ni vende nada.
 *
 * Atribucion: la idea de los setups con nombre propio y
 * definicion cerrada se inspira en
 * Jakeschincariol/day-trader-skill (licencia MIT,
 * copyright 2026 Jake Schincariol), citado tambien en las
 * licencias de terceros dentro de la aplicacion. El
 * codigo es propio.
 */
object Escaner153 {

    /** Setup con nombre propio y definicion cerrada. */
    enum class TipoSetup153(val nombre: String,
                            val definicion: String) {
        RUPTURA_RANGO_APERTURA(
            "RUPTURA DEL RANGO DE APERTURA",
            "primer cierre completo de vela de cinco " +
                "minutos sobre el maximo del rango de " +
                "quince minutos, sesion real de bolsa o " +
                "ventana equivalente declarada en mercados " +
                "24/7 o sin apertura diaria simple"),
        BANDERA_ALCISTA(
            "BANDERA ALCISTA",
            "subida mayor que diez por ciento en diez " +
                "sesiones y luego cinco cierres dentro de " +
                "un rango de cinco por ciento"),
        REBOTE_SOBREVENTA(
            "REBOTE DE SOBREVENTA",
            "RSI de catorce Wilder menor que treinta " +
                "ayer y hoy cierre al alza sobre el cierre " +
                "de ayer"),
        PREMERCADO_RUPTURA_MAXIMO_20(
            "PREMERCADO · RUPTURA DEL MAXIMO DE 20 DIAS",
            "precio real de premercado sobre el maximo " +
                "cierre de las veinte sesiones anteriores, " +
                "solo donde la fuente da premercado real"),
        PREMERCADO_RECUPERACION_MEDIA_20(
            "PREMERCADO · RECUPERACION DE LA MEDIA DE 20",
            "ayer cerro bajo la media de veinte sesiones " +
                "y el precio real de premercado ya esta " +
                "sobre esa media, solo donde la fuente da " +
                "premercado real"),
        PREMERCADO_SOBREVENTA_RSI30(
            "PREMERCADO · REBOTE DE SOBREVENTA RSI 30",
            "RSI de catorce Wilder menor que treinta en " +
                "la sesion anterior y precio real de " +
                "premercado sobre el cierre anterior, solo " +
                "donde la fuente da premercado real")
    }

    /** Premercado real de la fuente, nunca fingido. */
    data class Premetcado153(
        val precio: Double,
        val horaEn: Long,
        val velasPre: Int,
        val fuente: String)

    /**
     * Candidato del dia: setup con nombre propio separado
     * del consenso. La entrada, el objetivo en dos R
     * exactos y el stop salen de la definicion del setup
     * con velas reales; el voto de algoritmos, indicadores,
     * aprendizaje, noticias e IA complementa y explica que
     * apoya y que contradice, sin repetir la puntuacion
     * general como si fuera el setup.
     */
    data class Candidato153(
        val def: AssetDef,
        val setup: TipoSetup153,
        val precio: Double,
        val volumenSesion: Double?,
        val entrada: Double,
        val objetivo: Double,
        val stop: Double,
        val evidencia: List<String>,
        val vigente: Boolean = true,
        val senalTexto: String = "",
        val voto31Texto: String = "",
        val votoNoticiasTexto: String = "",
        val indicadoresTexto: String = "",
        val aprendizajeTexto: String = "",
        val noticiasTexto: String = "",
        val iaTexto: String = "",
        val maquinaTexto: String = "",
        val complementoLineas: List<String> = emptyList()
    ) {
        val riesgoR: Double get() = abs(entrada - stop)
        fun resumen153(): String =
            def.simbolo + " · " + setup.nombre + " · " +
                (if (vigente) "VIGENTE" else "INVALIDADO") +
                " · ENTRADA " +
                PlanSalida152.precio152(entrada) +
                " · OBJETIVO 2R EXACTO " +
                PlanSalida152.precio152(objetivo) +
                " · STOP " + PlanSalida152.precio152(stop)
    }

    /** Resultado de detectar en un activo del lote. */
    data class Deteccion153(
        val candidatos: List<Candidato153>,
        val estado: String,
        val motivo: String)

    data class Cobertura153(
        val totalUniverso: Int = 0,
        val escaneados: Int = 0,
        val conCotizacionReal: Int = 0,
        val filtradosPrecio: Int = 0,
        val filtradosVolumen: Int = 0,
        val sinVelasSuficientes: Int = 0,
        val fallaron: Int = 0,
        val sinSetup: Int = 0,
        val motivosFallo: List<String> = emptyList(),
        val universoNasdaq: Int = 0,
        val universoSeguido: Int = 0,
        val nasdaqDescargadoEn: Long = 0L,
        val nasdaqMotivo: String = ""
    ) {
        fun texto153(): String =
            "COBERTURA REAL: " + escaneados + " ESCANEADOS " +
                "DE " + totalUniverso + " MERCADOS DEL " +
                "UNIVERSO (" + universoSeguido + " SEGUIDOS " +
                "DE TODOS LOS MERCADOS QUE FENXI SIGUE SIN " +
                "EXCEPCION + " + universoNasdaq + " DEL " +
                "DIRECTORIO PUBLICO NASDAQ TRADER SIN " +
                "CLAVE) · " + conCotizacionReal + " CON " +
                "COTIZACION REAL EN ESTE MOMENTO · " +
                filtradosPrecio + " FILTRADOS POR PRECIO " +
                "MINIMO · " + filtradosVolumen + " FILTRADOS " +
                "POR VOLUMEN MINIMO O SIN VOLUMEN REAL · " +
                sinVelasSuficientes + " SIN VELAS REALES " +
                "SUFICIENTES DECLARADOS · " + fallaron +
                " FALLARON · " + sinSetup + " SIN SETUP HOY"
    }

    fun pct153(v: Double): String =
        String.format(Locale.US, "%+.2f %%", v)

    /**
     * RSI de catorce Wilder sobre cierres diarios reales:
     * media inicial de ganancias y perdidas de los
     * primeros catorce cambios y suavizado de Wilder en
     * los siguientes. Sin quince cierres no hay RSI.
     */
    fun rsiWilder153(cierres: List<Double>,
                     periodo: Int = 14): Double? {
        val c = cierres.filter { it > 0 }
        if (c.size < periodo + 1) return null
        var ganancia = 0.0
        var perdida = 0.0
        for (i in 1..periodo) {
            val d = c[i] - c[i - 1]
            if (d > 0) ganancia += d else perdida -= d
        }
        ganancia /= periodo
        perdida /= periodo
        for (i in periodo + 1 until c.size) {
            val d = c[i] - c[i - 1]
            ganancia = (ganancia * (periodo - 1) +
                maxOf(d, 0.0)) / periodo
            perdida = (perdida * (periodo - 1) +
                maxOf(-d, 0.0)) / periodo
        }
        if (perdida == 0.0)
            return if (ganancia > 0) 100.0 else 50.0
        val rs = ganancia / perdida
        return 100.0 - 100.0 / (1.0 + rs)
    }

    private fun objetivo2R153(entrada: Double,
                              stop: Double): Double =
        entrada + 2.0 * (entrada - stop)

    /**
     * Deteccion con definicion cerrada sobre velas reales:
     * diarias para bandera, rebote y bases de premercado;
     * de cinco minutos para la ruptura del rango de quince
     * minutos de la fase 152; premercado real solo si la
     * fuente lo dio. Filtros de precio minimo y volumen
     * minimo declarados: quien no los pasa se declara
     * filtrado, no desaparece en silencio. Sin velas
     * suficientes se declara y no se inventa setup.
     */
    fun detectar153(def: AssetDef,
                    velasDiarias: List<Vela>,
                    velas5: List<Vela>,
                    premercado: Premetcado153?,
                    premercadoMotivo: String,
                    precioMinimo: Double,
                    volumenMinimo: Double,
                    ahoraMs: Long): Deteccion153 {
        val diarias = velasDiarias.filter {
            it.apertura > 0 && it.maximo > 0 &&
                it.minimo > 0 && it.cierre > 0 }
            .sortedBy { it.tiempoEn }
            .distinctBy { it.tiempoEn }
        if (diarias.isEmpty())
            return Deteccion153(emptyList(), "FALLO",
                "SIN VELAS DIARIAS REALES DE LA FUENTE " +
                    "PARA " + def.simbolo)
        val hoy = diarias.last()
        val precio = premercado?.precio ?: hoy.cierre
        val volumenSesion = hoy.volumen.takeIf { it > 0 }
            ?: diarias.dropLast(1).lastOrNull()
                ?.volumen?.takeIf { it > 0 }
        if (precio < precioMinimo)
            return Deteccion153(emptyList(),
                "FILTRADO_PRECIO",
                def.simbolo + " PRECIO " +
                    PlanSalida152.precio152(precio) +
                    " BAJO EL PRECIO MINIMO DECLARADO " +
                    PlanSalida152.precio152(precioMinimo))
        if (volumenMinimo > 0 &&
            (volumenSesion == null ||
                volumenSesion < volumenMinimo))
            return Deteccion153(emptyList(),
                "FILTRADO_VOLUMEN",
                def.simbolo + " VOLUMEN DE SESION " +
                    (volumenSesion?.let {
                        String.format(Locale.US, "%,.0f", it)
                    } ?: "SIN VOLUMEN REAL EN LA FUENTE") +
                    " BAJO EL VOLUMEN MINIMO DECLARADO " +
                    String.format(Locale.US, "%,.0f",
                        volumenMinimo))
        val candidatos = mutableListOf<Candidato153>()
        val faltantes = mutableListOf<String>()
        val cierres = diarias.map { it.cierre }

        // 1) Ruptura del rango de apertura: primer cierre
        // completo de vela de cinco minutos sobre el
        // maximo del rango de quince minutos.
        val rango = PlanSalida152.rango152(def.categoria,
            velas5, ahoraMs)
        if (rango == null) faltantes +=
            "RUPTURA DEL RANGO DE APERTURA SIN DATO: NO " +
                "HAY VELAS REALES DE CINCO MINUTOS DENTRO " +
                "DE LA VENTANA DECLARADA DE QUINCE MINUTOS"
        else {
            val completas5 = velas5.filter {
                it.cierre > 0 &&
                    it.tiempoEn + 300_000L <= ahoraMs }
                .sortedBy { it.tiempoEn }
            val trasVentana = completas5.filter {
                it.tiempoEn >= rango.ventana.finEn &&
                    it.tiempoEn <
                        rango.ventana.inicioEn + 86_400_000L }
            val ruptura = trasVentana.firstOrNull {
                it.cierre > rango.maximo }
            if (ruptura != null) {
                val ultimo = trasVentana.lastOrNull()
                val vigente = ultimo != null &&
                    ultimo.cierre > rango.maximo
                val entrada = ruptura.cierre
                val stop = rango.puntoMedio
                if (stop < entrada) candidatos +=
                    Candidato153(
                        def = def,
                        setup = TipoSetup153
                            .RUPTURA_RANGO_APERTURA,
                        precio = precio,
                        volumenSesion = volumenSesion,
                        entrada = entrada,
                        objetivo = objetivo2R153(entrada,
                            stop),
                        stop = stop,
                        vigente = vigente,
                        evidencia = listOf(
                            "RANGO DE QUINCE MINUTOS: " +
                                "MAXIMO " +
                                PlanSalida152.precio152(
                                    rango.maximo) +
                                " · MINIMO " +
                                PlanSalida152.precio152(
                                    rango.minimo) + " · " +
                                rango.velasUsadas +
                                " VELAS REALES DENTRO · " +
                                rango.ventana.etiqueta,
                            "PRIMER CIERRE COMPLETO DE " +
                                "VELA DE CINCO MINUTOS " +
                                "SOBRE EL MAXIMO: " +
                                PlanSalida152.precio152(
                                    ruptura.cierre) +
                                " A LAS " +
                                PlanSalida152.hora152(
                                    ruptura.tiempoEn +
                                        300_000L),
                            "ULTIMO CIERRE COMPLETO DE " +
                                "CINCO MINUTOS: " +
                                (ultimo?.let {
                                    PlanSalida152
                                        .precio152(it.cierre)
                                } ?: "SIN DATO") +
                                if (vigente)
                                    " SIGUE SOBRE EL MAXIMO " +
                                        "DEL RANGO: SETUP " +
                                        "VIGENTE"
                                else " VOLVIO BAJO EL " +
                                    "MAXIMO DEL RANGO: " +
                                    "SETUP INVALIDADO, SE " +
                                    "DECLARA Y NO SE VENDE " +
                                    "COMO VIGENTE",
                            "STOP EN EL PUNTO MEDIO DEL " +
                                "RANGO COMO EL PLAN DE LA " +
                                "FASE 152 Y OBJETIVO EN " +
                                "DOS R EXACTOS DESDE LA " +
                                "ENTRADA DE LA RUPTURA"))
            }
        }

        // 2) Bandera alcista: subida mayor que diez por
        // ciento en diez sesiones y luego cinco cierres
        // dentro de un rango de cinco por ciento.
        if (cierres.size < 16) faltantes +=
            "BANDERA ALCISTA SIN VELAS SUFICIENTES: " +
                cierres.size + " SESIONES DIARIAS REALES " +
                "Y HACEN FALTA DIECISEIS"
        else {
            val baseMastil = cierres[cierres.size - 16]
            val finMastil = cierres[cierres.size - 6]
            val subida = if (baseMastil > 0)
                (finMastil / baseMastil - 1.0) * 100.0
                else 0.0
            val bandera = cierres.takeLast(5)
            val rangoBandera = if (bandera.min() > 0)
                (bandera.max() - bandera.min()) /
                    bandera.average() * 100.0 else 999.0
            if (subida > 10.0 && rangoBandera <= 5.0) {
                val entrada = hoy.cierre
                val stop = diarias.takeLast(5)
                    .minOf { it.minimo }
                if (stop < entrada) candidatos +=
                    Candidato153(
                        def = def,
                        setup = TipoSetup153.BANDERA_ALCISTA,
                        precio = precio,
                        volumenSesion = volumenSesion,
                        entrada = entrada,
                        objetivo = objetivo2R153(entrada,
                            stop),
                        stop = stop,
                        evidencia = listOf(
                            "MASTIL: SUBIDA DE " +
                                pct153(subida) + " EN " +
                                "DIEZ SESIONES, DE " +
                                PlanSalida152.precio152(
                                    baseMastil) + " A " +
                                PlanSalida152.precio152(
                                    finMastil),
                            "BANDERA: CINCO CIERRES " +
                                "DENTRO DE UN RANGO DE " +
                                String.format(Locale.US,
                                    "%.2f %%", rangoBandera) +
                                " (MAXIMO " +
                                PlanSalida152.precio152(
                                    bandera.max()) +
                                " · MINIMO " +
                                PlanSalida152.precio152(
                                    bandera.min()) + ")",
                            "STOP EN EL MINIMO REAL DE " +
                                "LAS CINCO VELAS DE LA " +
                                "BANDERA Y OBJETIVO EN " +
                                "DOS R EXACTOS DESDE EL " +
                                "CIERRE DE HOY"))
            }
        }

        // 3) Rebote de sobreventa: RSI de catorce Wilder
        // menor que treinta ayer y hoy cierre al alza.
        if (cierres.size < 16) faltantes +=
            "REBOTE DE SOBREVENTA SIN VELAS SUFICIENTES: " +
                cierres.size + " SESIONES DIARIAS REALES " +
                "Y HACEN FALTA DIECISEIS PARA EL RSI DE " +
                "CATORCE WILDER DE AYER"
        else {
            val rsiAyer = rsiWilder153(cierres.dropLast(1))
            val rsiHoy = rsiWilder153(cierres)
            val cierreAyer = cierres[cierres.size - 2]
            if (rsiAyer != null && rsiAyer < 30.0 &&
                hoy.cierre > cierreAyer) {
                val entrada = hoy.cierre
                val stop = minOf(hoy.minimo,
                    diarias[diarias.size - 2].minimo)
                if (stop < entrada) candidatos +=
                    Candidato153(
                        def = def,
                        setup = TipoSetup153
                            .REBOTE_SOBREVENTA,
                        precio = precio,
                        volumenSesion = volumenSesion,
                        entrada = entrada,
                        objetivo = objetivo2R153(entrada,
                            stop),
                        stop = stop,
                        evidencia = listOf(
                            "RSI DE CATORCE WILDER AYER: " +
                                String.format(Locale.US,
                                    "%.1f", rsiAyer) +
                                " MENOR QUE TREINTA",
                            "HOY CIERRE AL ALZA: " +
                                PlanSalida152.precio152(
                                    hoy.cierre) +
                                " SOBRE EL CIERRE DE AYER " +
                                PlanSalida152.precio152(
                                    cierreAyer) + " (" +
                                pct153((hoy.cierre /
                                    cierreAyer - 1.0) *
                                    100.0) + ") · RSI HOY " +
                                (rsiHoy?.let {
                                    String.format(Locale.US,
                                        "%.1f", it)
                                } ?: "SIN DATO"),
                            "STOP EN EL MINIMO REAL " +
                                "ENTRE HOY Y AYER Y " +
                                "OBJETIVO EN DOS R " +
                                "EXACTOS DESDE EL CIERRE " +
                                "DE HOY"))
            }
        }

        // 4) Premetcado solo donde la fuente da
        // premercado real; sin ese dato se declara.
        if (premercado == null) faltantes +=
            "SETUPS DE PREMERCADO SIN DATO: " +
                premercadoMotivo
        else {
            val previas = diarias.dropLast(1)
            val cierresPrevios = previas.map { it.cierre }
            if (cierresPrevios.size < 20) faltantes +=
                "PREMERCADO SIN VELAS SUFICIENTES: " +
                    cierresPrevios.size + " SESIONES " +
                    "ANTERIORES REALES Y HACEN FALTA " +
                    "VEINTE"
            else {
                val ultimas20 = cierresPrevios.takeLast(20)
                val maximo20 = ultimas20.max()
                val media20 = ultimas20.average()
                val cierrePrevio = cierresPrevios.last()
                val rsiPrevio = rsiWilder153(cierresPrevios)
                val basePre = listOf(
                    "PREMERCADO REAL DE " +
                        premercado.fuente + ": " +
                        PlanSalida152.precio152(
                            premercado.precio) + " A LAS " +
                        PlanSalida152.hora152(
                            premercado.horaEn,
                            "America/New_York") + " · " +
                        premercado.velasPre +
                        " VELAS REALES DE PREMERCADO DE " +
                        "CINCO MINUTOS COMPLETAS")
                if (premercado.precio > maximo20 &&
                    maximo20 < premercado.precio)
                    candidatos += Candidato153(
                        def = def,
                        setup = TipoSetup153
                            .PREMERCADO_RUPTURA_MAXIMO_20,
                        precio = precio,
                        volumenSesion = volumenSesion,
                        entrada = premercado.precio,
                        objetivo = objetivo2R153(
                            premercado.precio, maximo20),
                        stop = maximo20,
                        evidencia = basePre + listOf(
                            "MAXIMO CIERRE DE LAS " +
                                "VEINTE SESIONES " +
                                "ANTERIORES: " +
                                PlanSalida152.precio152(
                                    maximo20) +
                                " Y EL PREMERCADO YA " +
                                "ESTA SOBRE EL",
                            "STOP EN EL MAXIMO DE " +
                                "VEINTE DIAS ROTO Y " +
                                "OBJETIVO EN DOS R " +
                                "EXACTOS DESDE EL PRECIO " +
                                "REAL DE PREMERCADO"))
                if (cierrePrevio < media20 &&
                    premercado.precio > media20)
                    candidatos += Candidato153(
                        def = def,
                        setup = TipoSetup153
                            .PREMERCADO_RECUPERACION_MEDIA_20,
                        precio = precio,
                        volumenSesion = volumenSesion,
                        entrada = premercado.precio,
                        objetivo = objetivo2R153(
                            premercado.precio, media20),
                        stop = media20,
                        evidencia = basePre + listOf(
                            "MEDIA DE VEINTE SESIONES: " +
                                PlanSalida152.precio152(
                                    media20) +
                                " · AYER CERRO BAJO ELLA " +
                                "EN " +
                                PlanSalida152.precio152(
                                    cierrePrevio) +
                                " Y EL PREMERCADO LA " +
                                "RECUPERA",
                            "STOP EN LA MEDIA DE " +
                                "VEINTE RECUPERADA Y " +
                                "OBJETIVO EN DOS R " +
                                "EXACTOS DESDE EL PRECIO " +
                                "REAL DE PREMERCADO"))
                if (rsiPrevio != null && rsiPrevio < 30.0 &&
                    premercado.precio > cierrePrevio) {
                    val stop = previas.takeLast(5)
                        .minOf { it.minimo }
                    if (stop < premercado.precio)
                        candidatos += Candidato153(
                            def = def,
                            setup = TipoSetup153
                                .PREMERCADO_SOBREVENTA_RSI30,
                            precio = precio,
                            volumenSesion = volumenSesion,
                            entrada = premercado.precio,
                            objetivo = objetivo2R153(
                                premercado.precio, stop),
                            stop = stop,
                            evidencia = basePre + listOf(
                                "RSI DE CATORCE WILDER " +
                                    "DE LA SESION " +
                                    "ANTERIOR: " +
                                    String.format(
                                        Locale.US, "%.1f",
                                        rsiPrevio) +
                                    " MENOR QUE TREINTA",
                                "PREMERCADO SOBRE EL " +
                                    "CIERRE ANTERIOR " +
                                    PlanSalida152
                                        .precio152(
                                            cierrePrevio) +
                                    " (" + pct153(
                                        (premercado.precio /
                                            cierrePrevio -
                                            1.0) * 100.0) +
                                    ")",
                                "STOP EN EL MINIMO " +
                                    "REAL DE LAS CINCO " +
                                    "SESIONES ANTERIORES " +
                                    "Y OBJETIVO EN DOS R " +
                                    "EXACTOS DESDE EL " +
                                    "PRECIO REAL DE " +
                                    "PREMERCADO"))
                }
            }
        }

        return when {
            candidatos.isNotEmpty() -> Deteccion153(
                candidatos, "CANDIDATO",
                candidatos.joinToString(" · ") {
                    it.setup.nombre })
            faltantes.isNotEmpty() &&
                cierres.size < 16 -> Deteccion153(
                emptyList(), "SIN_VELAS_SUFICIENTES",
                faltantes.joinToString(" · "))
            else -> Deteccion153(emptyList(), "SIN_SETUP",
                if (faltantes.isEmpty())
                    "SIN SETUP HOY CON LA DEFINICION " +
                        "CERRADA EN " + def.simbolo
                else faltantes.joinToString(" · "))
        }
    }

    /**
     * Complemento del candidato con la IA disponible y
     * todos los algoritmos, reusando el consenso por
     * grupos de Complemento128 sin contar dos veces la
     * misma evidencia. El setup con nombre y el consenso
     * no son la misma informacion y asi se declara: no se
     * repite la puntuacion general como si fuera el setup.
     */
    fun complementar153(candidato: Candidato153,
                        complemento: Complemento128.Resultado?,
                        modoIA: String,
                        iaDetalle: String,
                        noticiaTexto: String,
                        senalTexto: String,
                        maquinaTexto: String):
            Candidato153 {
        val plan = MaquinaTiempo149.Plan149(true,
            candidato.entrada, candidato.objetivo,
            candidato.stop, candidato.precio)
        val comp = MaquinaTiempo149.complementar149(plan,
            complemento, modoIA, iaDetalle)
        fun grupo(nombre: String): String {
            val g = complemento?.grupos?.firstOrNull {
                it.nombre == nombre }
                ?: return nombre + ": SIN CALCULO TODAVIA"
            val p = g.puntuacion
                ?: return nombre + " " + g.conDato + "/" +
                    g.total + " CON DATO REAL: SIN DATO · " +
                    g.detalle
            return nombre + " " + g.conDato + "/" + g.total +
                " CON DATO REAL: " +
                String.format(Locale.US, "%+.0f", p) +
                " · " + g.detalle
        }
        val lineas = mutableListOf<String>()
        lineas += "EL SETUP " + candidato.setup.nombre +
            " SALE SOLO DE SU DEFINICION CERRADA CON " +
            "VELAS REALES; EL CONSENSO DE ABAJO ES EL " +
            "VOTO CONJUNTO DE ALGORITMOS, INDICADORES, " +
            "APRENDIZAJE, NOTICIAS E IA. NO SON LA MISMA " +
            "INFORMACION Y NO SE REPITE LA PUNTUACION " +
            "GENERAL COMO SI FUERA EL SETUP"
        lineas += when (comp.acompana) {
            true -> "LA IA Y TODOS LOS ALGORITMOS APOYAN " +
                "ESTE CANDIDATO: " + comp.texto
            false -> "LA IA Y TODOS LOS ALGORITMOS " +
                "CONTRADICEN ESTE CANDIDATO: " + comp.texto
            null -> "LA IA Y TODOS LOS ALGORITMOS TODAVIA " +
                "NO APOYAN NI CONTRADICEN CON DATOS " +
                "SUFICIENTES O ESTAN PAREJOS: " + comp.texto
        }
        comp.evidencias.forEach { lineas += "APOYA · $it" }
        comp.riesgos.forEach {
            lineas += "CONTRADICE · $it" }
        comp.faltantes.forEach { lineas += "FALTA · $it" }
        lineas += noticiaTexto
        return candidato.copy(
            senalTexto = senalTexto,
            voto31Texto = grupo(
                "31 ALGORITMOS DE MERCADO"),
            votoNoticiasTexto = grupo(
                "ALGORITMOS INTERNOS Y DE NOTICIAS") +
                " · DEL TOTAL DE CINCUENTA ALGORITMOS, " +
                "LOS DIECINUEVE RESTANTES INCLUIDOS " +
                "NOTICIAS IMPACTO Y NOTICIAS VERIFICADAS",
            indicadoresTexto = grupo(
                "INDICADORES DE LA GRÁFICA"),
            aprendizajeTexto = grupo("APRENDIZAJE"),
            noticiasTexto = grupo("NOTICIAS RELEVANTES") +
                " · " + noticiaTexto,
            iaTexto = grupo("IA DISPONIBLE") + " · MODO " +
                modoIA.uppercase() + " · " +
                iaDetalle.ifBlank {
                    "SIN ANALISIS IA RECIENTE DE ESTE " +
                        "ACTIVO; LA IA NO INVENTA EL " +
                        "SETUP NI LA PROBABILIDAD" },
            maquinaTexto = maquinaTexto,
            complementoLineas = lineas)
    }

    // ---------- Directorios publicos Nasdaq Trader ------
    // Verificados en vivo 2026-12-25 respondiendo 200 sin
    // clave. Solo simbolos y nombres; la cotizacion sale
    // de las fuentes reales ya existentes.

    const val URL_NASDAQ_LISTED153 =
        "https://www.nasdaqtrader.com/dynamic/SymDir/" +
            "nasdaqlisted.txt"
    const val URL_OTHER_LISTED153 =
        "https://www.nasdaqtrader.com/dynamic/SymDir/" +
            "otherlisted.txt"

    /** Simbolo Nasdaq Trader al simbolo que Yahoo cotiza:
     *  clases con punto o barra pasan a guion, declarado. */
    fun simboloYahoo153(simbolo: String): String =
        simbolo.trim().uppercase()
            .replace(".", "-").replace("/", "-")
            .replace("$", "-P")

    /**
     * Parser de nasdaqlisted.txt: Symbol|Security Name|
     * Market Category|Test Issue|Financial Status|Round
     * Lot Size|ETF|NextShares. Fuera cabecera, pie con la
     * hora de creacion y emisiones de prueba.
     */
    fun parseNasdaqListed153(texto: String):
            List<AssetDef> =
        texto.lineSequence().drop(1).mapNotNull { linea ->
            val p = linea.split("|")
            if (p.size < 7) return@mapNotNull null
            val simbolo = p[0].trim()
            if (simbolo.isBlank() ||
                simbolo.startsWith("File Creation"))
                return@mapNotNull null
            if (p[3].trim() == "Y") return@mapNotNull null
            AssetDef("nt:" + simbolo.uppercase(),
                simbolo.uppercase(), p[1].trim(),
                Categoria.ACCIONES,
                "Nasdaq Trader / Yahoo Finance",
                simboloYahoo153(simbolo))
        }.toList()

    /**
     * Parser de otherlisted.txt: ACT Symbol|Security
     * Name|Exchange|CQS Symbol|ETF|Round Lot Size|Test
     * Issue|NASDAQ Symbol. Mismas exclusiones declaradas.
     */
    fun parseOtherListed153(texto: String):
            List<AssetDef> =
        texto.lineSequence().drop(1).mapNotNull { linea ->
            val p = linea.split("|")
            if (p.size < 8) return@mapNotNull null
            val simbolo = p[0].trim()
            if (simbolo.isBlank() ||
                simbolo.startsWith("File Creation"))
                return@mapNotNull null
            if (p[6].trim() == "Y") return@mapNotNull null
            AssetDef("nt:" + simbolo.uppercase(),
                simbolo.uppercase(), p[1].trim(),
                Categoria.ACCIONES,
                "Nasdaq Trader / Yahoo Finance",
                simboloYahoo153(simbolo))
        }.toList()

    fun universoNasdaq153(nasdaq: String,
                          other: String): List<AssetDef> =
        (parseNasdaqListed153(nasdaq) +
            parseOtherListed153(other))
            .distinctBy { it.simbolo.uppercase() }

    /**
     * Premetcado real desde la respuesta Yahoo chart con
     * includePrePost=true: solo si la propia fuente
     * declara hasPrePostMarketData y trae velas completas
     * dentro del periodo pre de hoy. Sin eso, null y el
     * motivo se declara; nunca se finge premercado.
     */
    fun parsePremetcado153(json: String,
                           ahoraMs: Long):
            Pair<List<Vela>, Premetcado153?> {
        val velas = runCatching { parseYahooVelas(json) }
            .getOrDefault(emptyList())
        val meta = runCatching {
            JSONObject(json).getJSONObject("chart")
                .getJSONArray("result").getJSONObject(0)
                .optJSONObject("meta")
        }.getOrNull() ?: return velas to null
        if (!meta.optBoolean("hasPrePostMarketData",
                false)) return velas to null
        val pre = meta.optJSONObject("currentTradingPeriod")
            ?.optJSONObject("pre") ?: return velas to null
        val inicioPre = pre.optLong("start", 0L) * 1000L
        val finPre = pre.optLong("end", 0L) * 1000L
        if (inicioPre <= 0 || finPre <= inicioPre)
            return velas to null
        val velasPre = velas.filter {
            it.tiempoEn >= inicioPre &&
                it.tiempoEn < finPre && it.cierre > 0 &&
                it.tiempoEn + 300_000L <= ahoraMs }
            .sortedBy { it.tiempoEn }
        val ultima = velasPre.lastOrNull()
            ?: return velas to null
        return velas to Premetcado153(
            precio = ultima.cierre,
            horaEn = ultima.tiempoEn + 300_000L,
            velasPre = velasPre.size,
            fuente = "YAHOO FINANCE INCLUDEPREPOST " +
                "DECLARADO POR LA PROPIA FUENTE")
    }
}

/**
 * Estado compartido del escaner entre Mercado y Senales:
 * misma lista de candidatos del dia, misma cobertura y
 * misma cache de velas, sin escanear dos veces lo mismo
 * ni descargar miles al abrir. Solo se trabaja bajo
 * demanda al pulsar escanear el siguiente lote.
 */
object EstadoEscaner153 {
    var version by mutableIntStateOf(0)
    var escaneando: Boolean = false
    var candidatos: List<Escaner153.Candidato153> =
        emptyList()
    var cobertura: Escaner153.Cobertura153 =
        Escaner153.Cobertura153()
    var progresoLote: Int = 0
    var tamanoLoteActual: Int = 0
    var indiceSiguiente: Int = 0
    var mensaje: String = ""
    var precioMinimoTexto: String = "1"
    var volumenMinimoTexto: String = "10000"
    var tamanoLote: Int = 25
    var universoNasdaq: List<AssetDef> = emptyList()
    var nasdaqDescargadoEn: Long = 0L
    var nasdaqMotivo: String = ""
    val cacheVelas153 =
        ConcurrentHashMap<String, Pair<Long, List<Vela>>>()
    val cachePre153 =
        ConcurrentHashMap<String,
            Pair<Long, Escaner153.Premetcado153?>>()

    fun tocar153() { version++ }

    fun velasCache153(clave: String): List<Vela>? {
        val e = cacheVelas153[clave] ?: return null
        return if (System.currentTimeMillis() - e.first <
            300_000L) e.second else null
    }
}

private fun impactoNoticias153(state: UiState,
                               def: AssetDef,
                               soloVerificadas: Boolean):
        Double? {
    val noticias = state.expedientes.filter { ex ->
        def.id in ex.activos ||
            ex.titulo.contains(def.simbolo, true) ||
            ex.titulo.contains(def.nombre, true) }
    val lista = if (soloVerificadas)
        noticias.filter {
            it.estado.name == "CONFIRMADA" ||
                it.estado.name == "PARCIAL" ||
                it.estado.name == "DESMENTIDA" }
        else noticias
    if (lista.isEmpty()) return null
    var suma = 0.0
    var peso = 0.0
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
        suma += tono * w
        peso += abs(w)
    }
    return if (peso == 0.0) null else suma / peso * 100.0
}

private suspend fun velasDiarias153(def: AssetDef):
        List<Vela> {
    val clave = def.id + "|1D"
    EstadoEscaner153.velasCache153(clave)?.let {
        return it }
    val velas = runCatching {
        Red.velasTemporalidad(def, "1D", 160)
    }.getOrDefault(emptyList())
    if (velas.isNotEmpty())
        EstadoEscaner153.cacheVelas153[clave] =
            System.currentTimeMillis() to velas
    return velas
}

private suspend fun velas5YPre153(def: AssetDef,
                                  ahoraMs: Long):
        Triple<List<Vela>, Escaner153.Premetcado153?,
            String> {
    val clave = def.id + "|5M"
    val enCache = EstadoEscaner153.velasCache153(clave)
    val preCache = EstadoEscaner153.cachePre153[def.id]
        ?.takeIf {
            System.currentTimeMillis() - it.first <
                300_000L }
    if (enCache != null && preCache != null)
        return Triple(enCache, preCache.second,
            if (preCache.second == null)
                "LA FUENTE NO DIO PREMERCADO REAL DE " +
                    def.simbolo + " EN ESTE MOMENTO"
            else "")
    if (def.categoria == Categoria.ACCIONES ||
        def.categoria == Categoria.INDICES) {
        for (simboloY in TemporalidadVelasCore
            .simbolosYahoo119(def.simbolo,
                def.claveFuente)) {
            val r = runCatching {
                val cod = URLEncoder.encode(simboloY,
                    "UTF-8")
                val (json, _) = Red.getYahoo(
                    "/v8/finance/chart/$cod?range=5d" +
                        "&interval=5m" +
                        "&includePrePost=true")
                Escaner153.parsePremetcado153(json,
                    ahoraMs)
            }.getOrNull()
            if (r != null && r.first.size >= 2) {
                EstadoEscaner153.cacheVelas153[clave] =
                    System.currentTimeMillis() to r.first
                EstadoEscaner153.cachePre153[def.id] =
                    System.currentTimeMillis() to r.second
                return Triple(r.first, r.second,
                    if (r.second == null)
                        "YAHOO FINANCE NO DECLARA " +
                            "PREMERCADO REAL PARA " +
                            def.simbolo + " HOY O AUN " +
                            "NO HAY VELAS COMPLETAS DE " +
                            "PREMERCADO; NO SE FINGE"
                    else "")
            }
        }
    }
    val velas = runCatching {
        Red.velasTemporalidad(def, "5M")
    }.getOrDefault(emptyList())
    if (velas.isNotEmpty())
        EstadoEscaner153.cacheVelas153[clave] =
            System.currentTimeMillis() to velas
    EstadoEscaner153.cachePre153[def.id] =
        System.currentTimeMillis() to null
    return Triple(velas, null,
        "SIN PREMERCADO REAL EN LA FUENTE PARA " +
            def.simbolo + " (" + def.categoria.etiqueta +
            "): EL PREMERCADO SOLO SE DETECTA DONDE " +
            "YAHOO FINANCE LO DECLARA Y TRAE SUS VELAS")
}

private fun enriquecer153(state: UiState,
                          candidato:
                              Escaner153.Candidato153,
                          velasDiarias: List<Vela>,
                          velas5: List<Vela>,
                          ahoraMs: Long):
        Escaner153.Candidato153 {
    val def = candidato.def
    val serie = velasDiarias.map { it.cierre }
        .filter { it > 0 }
    val q = state.quotes[def.id] ?: Quote(
        assetId = def.id, precio = candidato.precio,
        variacion24h = if (serie.size >= 2 &&
            serie[serie.size - 2] > 0)
            (serie.last() / serie[serie.size - 2] - 1.0) *
                100.0 else 0.0,
        serie = serie, fuente = def.fuente,
        actualizadoEn = ahoraMs, velas = velasDiarias)
    val senal = senalIA39(def, q)
    val senalTexto = senal?.let {
        "SENAL COMPLETA IA39: " +
            (if (it.alcista) "COMPRA / LARGO ALCISTA"
             else "VENTA / CORTO BAJISTA") +
            " · CONFIANZA " + it.confianza + " % · " +
            "FUERZA " + it.fuerzaEtiqueta + " " +
            it.fuerza + " % · ENTRADA " +
            PlanSalida152.precio152(it.entrada) +
            " · OBJETIVO " +
            PlanSalida152.precio152(it.objetivo) +
            " · STOP " +
            PlanSalida152.precio152(it.stopLoss) +
            " · PRECIO " +
            PlanSalida152.precio152(it.precioActual) +
            " · VARIACION " +
            Escaner153.pct153(it.variacion24h) +
            " · LA SENAL GENERAL Y EL SETUP CON " +
            "NOMBRE SE DECLARAN POR SEPARADO"
    } ?: "SENAL COMPLETA IA39 SIN DATO: SIN " +
        "COTIZACION REAL NO SE INVENTA LA SENAL"
    val velasComp = if (velasDiarias.isNotEmpty())
        velasDiarias else velas5
    val complemento = runCatching {
        val resultados = Algoritmos31.calcular(serie,
            velasComp, state.miedoCodicia?.valor,
            state.quotes.values
                .filter { it.assetId != def.id }
                .map { it.serie }
                .filter { it.size >= 30 }.take(10),
            impactoNoticias153(state, def, false),
            impactoNoticias153(state, def, true))
        val voto = Indicadores121.voto(
            velasComp.map { VelaOHLCV(it.tiempoEn,
                it.apertura, it.maximo, it.minimo,
                it.cierre,
                if (it.volumen > 0) it.volumen
                else null) })
        val ia = state.iaAnalisis?.takeIf {
            (it.assetId == def.id ||
                it.simbolo.equals(def.simbolo, true)) &&
                ahoraMs - it.generadoEn < 2L * 3600_000 }
        Complemento128.calcular(
            indicadores = voto.componentes,
            algoritmos = resultados,
            noticiasImpacto =
                impactoNoticias153(state, def, false),
            noticiasDetalle =
                PlanSalida152.noticia152(state, def),
            iaPuntuacion = ia?.puntuacion?.toDouble(),
            iaDetalle = ia?.let {
                it.proveedor + " · " + it.modelo + " · " +
                    it.modoUsado + " · " + it.sesgo
            } ?: "",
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
    }.getOrNull()
    val ia = state.iaAnalisis?.takeIf {
        (it.assetId == def.id ||
            it.simbolo.equals(def.simbolo, true)) &&
            ahoraMs - it.generadoEn < 2L * 3600_000 }
    val plan149 = MaquinaTiempo149.Plan149(true,
        candidato.entrada, candidato.objetivo,
        candidato.stop, candidato.precio)
    val velasMaquina = if (velas5.size >= 40) velas5
        else velasDiarias
    val temporalidadMaquina = if (velas5.size >= 40)
        "5M" else "1D"
    val maquina = runCatching {
        MaquinaTiempo149.calcular149(def.simbolo, plan149,
            velasMaquina, temporalidadMaquina,
            temporalidadMaquina, ahoraMs)
    }.getOrNull()
    val maquinaTexto = maquina?.let {
        it.linea149() + " · " + it.veredicto
    } ?: MaquinaTiempo149.motivoSinDato149(plan149,
        velasMaquina, ahoraMs) +
        " · SIN VELAS REALES SUFICIENTES NO SE INVENTA " +
        "LA PROBABILIDAD DEL CANDIDATO"
    if (maquina != null)
        MaquinaTiempo149.guardarUltimo149(maquina)
    return Escaner153.complementar153(candidato,
        complemento, state.ajustes.modoIA,
        ia?.let {
            it.proveedor + " · " + it.modelo + " · " +
                it.modoUsado + " · " + it.sesgo +
                " · CONFIANZA IA " + it.confianza +
                " % · " + it.resumen
        } ?: "",
        PlanSalida152.noticia152(state, def),
        senalTexto, maquinaTexto)
}

private suspend fun descargarNasdaq153(ctx: Context) {
    if (EstadoEscaner153.universoNasdaq.isNotEmpty() &&
        System.currentTimeMillis() -
            EstadoEscaner153.nasdaqDescargadoEn <
            86_400_000L) return
    val archivo = File(ctx.cacheDir,
        "nasdaq-trader-153.txt")
    // Cache en el telefono de un dia, declarada: no se
    // descargan los directorios en cada lote.
    if (archivo.exists() &&
        System.currentTimeMillis() -
            archivo.lastModified() < 86_400_000L) {
        val partes = runCatching {
            archivo.readText().split("\n==OTHER153==\n",
                limit = 2)
        }.getOrDefault(emptyList())
        if (partes.size == 2) {
            val universo = Escaner153.universoNasdaq153(
                partes[0], partes[1])
            if (universo.isNotEmpty()) {
                EstadoEscaner153.universoNasdaq = universo
                EstadoEscaner153.nasdaqDescargadoEn =
                    archivo.lastModified()
                EstadoEscaner153.nasdaqMotivo = ""
                return
            }
        }
    }
    try {
        val (nasdaq, _) = withContext(Dispatchers.IO) {
            Red.getPublico(
                Escaner153.URL_NASDAQ_LISTED153) }
        val (other, _) = withContext(Dispatchers.IO) {
            Red.getPublico(
                Escaner153.URL_OTHER_LISTED153) }
        val universo = Escaner153.universoNasdaq153(
            nasdaq, other)
        if (universo.isEmpty()) throw
            IllegalStateException(
                "DIRECTORIOS SIN SIMBOLOS VALIDOS")
        EstadoEscaner153.universoNasdaq = universo
        EstadoEscaner153.nasdaqDescargadoEn =
            System.currentTimeMillis()
        EstadoEscaner153.nasdaqMotivo = ""
        runCatching {
            archivo.writeText(
                nasdaq + "\n==OTHER153==\n" + other) }
    } catch (e: Exception) {
        EstadoEscaner153.nasdaqMotivo =
            "PRÓXIMAMENTE · LOS DIRECTORIOS PUBLICOS DE " +
                "NASDAQ TRADER NO RESPONDIERON DESDE LA " +
                "RED DEL TELEFONO EN ESTE MOMENTO (" +
                (e.message ?: "SIN DETALLE") +
                "); EL ESCANER SIGUE SOBRE EL UNIVERSO " +
                "REAL SEGUIDO DECLARANDO ESA COBERTURA, " +
                "SIN INVENTAR SIMBOLOS"
    }
}

private suspend fun escanearLote153(ctx: Context,
                                    state: UiState) {
    if (EstadoEscaner153.escaneando) return
    EstadoEscaner153.escaneando = true
    EstadoEscaner153.mensaje =
        "DESCARGANDO BAJO DEMANDA LOS DIRECTORIOS " +
            "PUBLICOS DE NASDAQ TRADER SIN CLAVE Y " +
            "PREPARANDO EL LOTE…"
    EstadoEscaner153.tocar153()
    try {
        descargarNasdaq153(ctx)
        val seguido = (SelectorMercadoCore.universo71()
            .map { it.second } + activos43(state))
            .distinctBy { it.simbolo.uppercase() }
        val universo = (seguido +
            EstadoEscaner153.universoNasdaq)
            .distinctBy { it.simbolo.uppercase() }
        if (EstadoEscaner153.indiceSiguiente >=
            universo.size) {
            EstadoEscaner153.indiceSiguiente = 0
            EstadoEscaner153.candidatos = emptyList()
            EstadoEscaner153.cobertura =
                Escaner153.Cobertura153()
            EstadoEscaner153.mensaje =
                "VUELTA COMPLETA AL UNIVERSO: SE " +
                    "REINICIA LA COBERTURA Y LA LISTA " +
                    "DE CANDIDATOS DEL DIA PARA " +
                    "ESCANEAR DE NUEVO DESDE EL " +
                    "PRINCIPIO"
        }
        val lote = universo.drop(
            EstadoEscaner153.indiceSiguiente)
            .take(EstadoEscaner153.tamanoLote)
        EstadoEscaner153.tamanoLoteActual = lote.size
        EstadoEscaner153.progresoLote = 0
        val precioMinimo =
            EstadoEscaner153.precioMinimoTexto
                .toDoubleOrNull() ?: 0.0
        val volumenMinimo =
            EstadoEscaner153.volumenMinimoTexto
                .toDoubleOrNull() ?: 0.0
        EstadoEscaner153.mensaje =
            "ESCANEANDO LOTE DE " + lote.size +
                " MERCADOS POR LOTES Y BAJO DEMANDA, " +
                "CUATRO A LA VEZ EN SEGUNDO PLANO SIN " +
                "CONGELAR LA PANTALLA…"
        EstadoEscaner153.tocar153()
        val ahora = System.currentTimeMillis()
        val semaforo = Semaphore(4)
        val resultados = coroutineScope {
            lote.map { def ->
                async(Dispatchers.IO) {
                    semaforo.withPermit {
                        val r = try {
                            val diarias =
                                velasDiarias153(def)
                            if (diarias.isEmpty())
                                Escaner153.Deteccion153(
                                    emptyList(), "FALLO",
                                    "SIN VELAS DIARIAS " +
                                        "REALES DE LA " +
                                        "FUENTE PARA " +
                                        def.simbolo)
                            else {
                                val (velas5, pre,
                                    motivoPre) =
                                    velas5YPre153(def,
                                        ahora)
                                val deteccion =
                                    Escaner153
                                        .detectar153(def,
                                            diarias,
                                            velas5, pre,
                                            motivoPre,
                                            precioMinimo,
                                            volumenMinimo,
                                            ahora)
                                if (deteccion.candidatos
                                        .isEmpty())
                                    deteccion
                                else deteccion.copy(
                                    candidatos =
                                        deteccion
                                            .candidatos
                                            .map { c ->
                                                withContext(
                                                    Dispatchers
                                                        .Default) {
                                                    enriquecer153(
                                                        state,
                                                        c,
                                                        diarias,
                                                        velas5,
                                                        ahora)
                                                }
                                            })
                            }
                        } catch (e: Exception) {
                            Escaner153.Deteccion153(
                                emptyList(), "FALLO",
                                def.simbolo + ": " +
                                    (e.message
                                        ?: "FALLO DE RED"))
                        }
                        synchronized(EstadoEscaner153) {
                            EstadoEscaner153
                                .progresoLote++
                        }
                        EstadoEscaner153.tocar153()
                        def to r
                    }
                }
            }.awaitAll()
        }
        val anterior = EstadoEscaner153.cobertura
        val motivos = (anterior.motivosFallo +
            resultados.filter {
                it.second.estado == "FALLO" }
                .map { it.second.motivo })
            .distinct().takeLast(12)
        EstadoEscaner153.cobertura =
            Escaner153.Cobertura153(
                totalUniverso = universo.size,
                escaneados = anterior.escaneados +
                    resultados.size,
                conCotizacionReal =
                    anterior.conCotizacionReal +
                        resultados.count {
                            it.second.estado !=
                                "FALLO" },
                filtradosPrecio =
                    anterior.filtradosPrecio +
                        resultados.count {
                            it.second.estado ==
                                "FILTRADO_PRECIO" },
                filtradosVolumen =
                    anterior.filtradosVolumen +
                        resultados.count {
                            it.second.estado ==
                                "FILTRADO_VOLUMEN" },
                sinVelasSuficientes =
                    anterior.sinVelasSuficientes +
                        resultados.count {
                            it.second.estado ==
                                "SIN_VELAS_SUFICIENTES" },
                fallaron = anterior.fallaron +
                    resultados.count {
                        it.second.estado == "FALLO" },
                sinSetup = anterior.sinSetup +
                    resultados.count {
                        it.second.estado ==
                            "SIN_SETUP" },
                motivosFallo = motivos,
                universoNasdaq =
                    EstadoEscaner153.universoNasdaq.size,
                universoSeguido = seguido.size,
                nasdaqDescargadoEn =
                    EstadoEscaner153.nasdaqDescargadoEn,
                nasdaqMotivo =
                    EstadoEscaner153.nasdaqMotivo)
        val nuevos = resultados.flatMap {
            it.second.candidatos }
        EstadoEscaner153.candidatos =
            (EstadoEscaner153.candidatos + nuevos)
                .distinctBy {
                    it.def.id + "|" + it.setup.name }
                .sortedWith(compareByDescending<
                    Escaner153.Candidato153> {
                    it.vigente }
                    .thenBy { it.def.simbolo })
        EstadoEscaner153.indiceSiguiente += lote.size
        EstadoEscaner153.mensaje =
            "LOTE TERMINADO: " + lote.size +
                " MERCADOS ESCANEADOS, " + nuevos.size +
                " CANDIDATO(S) NUEVO(S) DEL DIA. " +
                EstadoEscaner153.cobertura.texto153() +
                if (EstadoEscaner153.indiceSiguiente >=
                    universo.size)
                    " · UNIVERSO COMPLETO ESCANEADO " +
                        "POR LOTES"
                else " · PULSA ESCANEAR SIGUIENTE " +
                    "LOTE PARA SEGUIR SOBRE TODO EL " +
                    "MERCADO SIN DESCARGAR MILES DE " +
                    "GOLPE"
    } catch (e: Exception) {
        EstadoEscaner153.mensaje =
            "PRÓXIMAMENTE · EL LOTE NO PUDO " +
                "COMPLETARSE (" + (e.message
                ?: "SIN DETALLE") + "); LA COBERTURA " +
                "DECLARADA SIGUE SIENDO LA REAL Y NO " +
                "SE INVENTAN CANDIDATOS"
    } finally {
        EstadoEscaner153.escaneando = false
        EstadoEscaner153.tocar153()
    }
}

/**
 * Panel industrial del escaner en Mercado (lista de
 * candidatos del dia) y en Senales (mismo estado
 * compartido): placas con relieve y colores existentes,
 * titulos 15 y descripciones/numeros 12. Cada candidato
 * lleva acceso directo a su grafica con las mini ventanas
 * tocando su placa o su boton.
 */
@Composable
fun PanelEscaner153(state: UiState, nav: Nav43,
                    enSenales: Boolean = false) {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    @Suppress("UNUSED_EXPRESSION")
    EstadoEscaner153.version
    var motivoAbierto by remember {
        mutableStateOf(false) }
    var detalleAbierto by remember {
        mutableStateOf<String?>(null) }
    val cobertura = EstadoEscaner153.cobertura
    Placa43(Modifier.fillMaxWidth(),
        acento = if (EstadoEscaner153.candidatos
                .any { it.vigente }) Verde43 else Ambar41) {
        Column(verticalArrangement =
            Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment =
                androidx.compose.ui.Alignment
                    .CenterVertically) {
                Text("ESCANER DE SETUPS DEL DIA",
                    color = Ambar41, fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f))
                Text(if (EstadoEscaner153.escaneando)
                        "ESCANEANDO " +
                            EstadoEscaner153
                                .progresoLote + "/" +
                            EstadoEscaner153
                                .tamanoLoteActual
                    else EstadoEscaner153.candidatos.size
                        .toString() + " CANDIDATO(S)",
                    color = if (EstadoEscaner153
                            .candidatos.any { it.vigente })
                        Verde43 else Suave43,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold)
            }
            Text("TRES SETUPS CON NOMBRE PROPIO Y " +
                "DEFINICION CERRADA SOBRE TODO EL " +
                "MERCADO QUE FENXI SIGUE SIN EXCEPCION, " +
                "NO SOLAMENTE ACCIONES DE ESTADOS " +
                "UNIDOS: RUPTURA DEL RANGO DE APERTURA " +
                "(PRIMER CIERRE COMPLETO DE CINCO " +
                "MINUTOS SOBRE EL MAXIMO DEL RANGO DE " +
                "QUINCE MINUTOS, SESION REAL O VENTANA " +
                "EQUIVALENTE DECLARADA), BANDERA " +
                "ALCISTA (SUBIDA MAYOR QUE DIEZ POR " +
                "CIENTO EN DIEZ SESIONES Y LUEGO CINCO " +
                "CIERRES EN RANGO DE CINCO POR CIENTO) " +
                "Y REBOTE DE SOBREVENTA (RSI CATORCE " +
                "WILDER MENOR QUE TREINTA AYER Y HOY " +
                "CIERRE AL ALZA), ADEMAS DE PREMERCADO " +
                "SOLO DONDE LA FUENTE DA PREMERCADO " +
                "REAL (RUPTURA DEL MAXIMO DE VEINTE " +
                "DIAS, RECUPERACION DE LA MEDIA DE " +
                "VEINTE Y SOBREVENTA RSI MENOR QUE " +
                "TREINTA). POR LOTES Y BAJO DEMANDA, " +
                "SIN DESCARGAR MILES AL ABRIR Y SIN " +
                "ORDENES REALES.",
                color = Suave43, fontSize = 12.sp)
            Text("UNIVERSO DE ACCIONES DE LOS " +
                "DIRECTORIOS PUBLICOS DE NASDAQ " +
                "TRADER SIN CLAVE, VERIFICADOS " +
                "RESPONDIENDO 200 EL 2026-12-25 " +
                "(NASDAQLISTED.TXT Y OTHERLISTED.TXT): " +
                "SOLO SIMBOLOS Y NOMBRES; PRECIO Y " +
                "VELAS SALEN DE LAS FUENTES REALES YA " +
                "EXISTENTES Y QUIEN NO TRAIGA VELAS SE " +
                "DECLARA FALLADO CON SU MOTIVO. " +
                "PREMERCADO REAL SOLO DONDE YAHOO " +
                "FINANCE LO DECLARA CON SUS VELAS " +
                "INCLUDEPREPOST; SIN ESE DATO SE " +
                "DECLARA SIN DATO, SIN FINGIRLO.",
                color = Suave43, fontSize = 12.sp)
            Campo152(EstadoEscaner153.precioMinimoTexto,
                { EstadoEscaner153.precioMinimoTexto = it
                    EstadoEscaner153.tocar153() },
                "FILTRO DECLARADO · PRECIO MINIMO EN " +
                    "DOLARES (POR DEFECTO 1)")
            Campo152(EstadoEscaner153.volumenMinimoTexto,
                { EstadoEscaner153.volumenMinimoTexto = it
                    EstadoEscaner153.tocar153() },
                "FILTRO DECLARADO · VOLUMEN MINIMO DE " +
                    "SESION EN UNIDADES DE LA FUENTE " +
                    "(POR DEFECTO 10000)")
            Row(horizontalArrangement =
                Arrangement.spacedBy(7.dp)) {
                listOf(10, 25, 50).forEach { n ->
                    Chip43("LOTE DE $n",
                        elegido = EstadoEscaner153
                            .tamanoLote == n,
                        modifier = Modifier.weight(1f)) {
                        EstadoEscaner153.tamanoLote = n
                        EstadoEscaner153.tocar153()
                    }
                }
            }
            if (EstadoEscaner153.escaneando) {
                val fraccion = if (EstadoEscaner153
                        .tamanoLoteActual > 0)
                    EstadoEscaner153.progresoLote
                        .toFloat() /
                        EstadoEscaner153
                            .tamanoLoteActual
                    else 0f
                Barra43(fraccion.coerceIn(0f, 1f),
                    Verde43)
                Text("PROGRESO REAL DEL LOTE: " +
                    EstadoEscaner153.progresoLote + "/" +
                    EstadoEscaner153.tamanoLoteActual +
                    " MERCADOS PROCESADOS (" +
                    (fraccion * 100).toInt() + " %)",
                    color = Ambar41, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
            }
            Boton43(if (EstadoEscaner153.escaneando)
                    "ESCANEANDO EL LOTE…"
                else if (cobertura.escaneados == 0)
                    "ESCANEAR PRIMER LOTE DE SETUPS"
                else "ESCANEAR SIGUIENTE LOTE DE " +
                    "SETUPS") {
                if (!EstadoEscaner153.escaneando)
                    alcance.launch {
                        escanearLote153(ctx, state) }
            }
            if (EstadoEscaner153.mensaje.isNotBlank())
                Text(EstadoEscaner153.mensaje,
                    color = Crema42, fontSize = 12.sp)
            if (cobertura.totalUniverso > 0) {
                Row(horizontalArrangement =
                    Arrangement.spacedBy(9.dp)) {
                    Dato43("ESCANEADOS",
                        cobertura.escaneados.toString() +
                            "/" + cobertura.totalUniverso,
                        Modifier.weight(1f))
                    Dato43("CON COTIZACION REAL",
                        cobertura.conCotizacionReal
                            .toString(),
                        Verde43, Modifier.weight(1f))
                    Dato43("FALLARON",
                        cobertura.fallaron.toString(),
                        if (cobertura.fallaron > 0)
                            Rojo43 else Verde43,
                        Modifier.weight(1f))
                }
                Text(cobertura.texto153(),
                    color = Suave43, fontSize = 12.sp)
                if (cobertura.nasdaqDescargadoEn > 0)
                    Text("DIRECTORIO NASDAQ TRADER " +
                        "DESCARGADO EL " +
                        PlanSalida152.hora152(
                            cobertura
                                .nasdaqDescargadoEn) +
                        " · CACHE COMPARTIDA DE UN DIA " +
                        "ENTRE MERCADO Y SENALES",
                        color = Suave43, fontSize = 12.sp)
            }
            if (cobertura.nasdaqMotivo.isNotBlank()) {
                Chip43("PRÓXIMAMENTE · DIRECTORIO " +
                    "NASDAQ TRADER, TOCA PARA VER EL " +
                    "MOTIVO", color = Rojo43,
                    modifier = Modifier.fillMaxWidth()) {
                    motivoAbierto = !motivoAbierto }
                if (motivoAbierto) Text(
                    cobertura.nasdaqMotivo,
                    color = Rojo43, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
            }
            if (cobertura.motivosFallo.isNotEmpty()) {
                Chip43("MERCADOS QUE FALLARON Y SU " +
                    "MOTIVO (" + cobertura.fallaron +
                    ")", color = Rojo43,
                    modifier = Modifier.fillMaxWidth()) {
                    motivoAbierto = !motivoAbierto }
                if (motivoAbierto)
                    cobertura.motivosFallo.forEach {
                        Text(it, color = Rojo43,
                            fontSize = 12.sp) }
            }
            Text(if (enSenales)
                    "LA MISMA LISTA DE CANDIDATOS DEL " +
                        "DIA QUE EN MERCADO, CON EL " +
                        "MISMO ESTADO Y LA MISMA CACHE " +
                        "COMPARTIDA; ESCANEAR AQUI SIGUE " +
                        "EL MISMO LOTE SIN REPETIR LO " +
                        "YA ESCANEADO"
                else "LISTA DE CANDIDATOS DEL DIA EN " +
                    "MERCADO; LA MISMA LISTA VIVE EN " +
                    "SENALES CON EL MISMO ESTADO " +
                    "COMPARTIDO",
                color = Suave43, fontSize = 12.sp)
            if (EstadoEscaner153.candidatos.isEmpty())
                Text(if (cobertura.escaneados == 0)
                        "SIN CANDIDATOS TODAVIA: PULSA " +
                            "ESCANEAR Y EL PRIMER LOTE " +
                            "BUSCA LOS TRES SETUPS Y EL " +
                            "PREMERCADO REAL SOBRE TODO " +
                            "EL MERCADO POR LOTES"
                    else "SIN CANDIDATOS EN LO YA " +
                        "ESCANEADO CON LA DEFINICION " +
                        "CERRADA Y LOS FILTROS " +
                        "DECLARADOS; SIGUE CON EL " +
                        "SIGUIENTE LOTE O AJUSTA LOS " +
                        "FILTROS, SIN INVENTAR SETUPS",
                    color = Ambar41, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
            EstadoEscaner153.candidatos.forEach { c ->
                val claveDetalle = c.def.id + "|" +
                    c.setup.name
                Placa43(Modifier.fillMaxWidth(),
                    acento = if (c.vigente) Verde43
                        else Rojo43,
                    alTocar = { nav.abrirActivo(c.def) }) {
                    Column(verticalArrangement =
                        Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment =
                            androidx.compose.ui.Alignment
                                .CenterVertically) {
                            Text(c.def.simbolo + " · " +
                                c.setup.nombre,
                                color = if (c.vigente)
                                    Verde43 else Rojo43,
                                fontSize = 15.sp,
                                fontWeight =
                                    FontWeight.ExtraBold,
                                modifier =
                                    Modifier.weight(1f))
                            Text(if (c.vigente) "VIGENTE"
                                else "INVALIDADO",
                                color = if (c.vigente)
                                    Verde43 else Rojo43,
                                fontSize = 12.sp,
                                fontWeight =
                                    FontWeight.ExtraBold)
                        }
                        Text(c.def.nombre.uppercase() +
                            " · " +
                            c.def.categoria.etiqueta
                                .uppercase() + " · " +
                            c.def.fuente.uppercase() +
                            " · PRECIO " +
                            PlanSalida152.precio152(
                                c.precio) +
                            " · VOLUMEN DE SESION " +
                            (c.volumenSesion?.let {
                                String.format(Locale.US,
                                    "%,.0f", it)
                            } ?: "SIN VOLUMEN REAL"),
                            color = Suave43,
                            fontSize = 12.sp)
                        Text("DEFINICION CERRADA: " +
                            c.setup.definicion
                                .uppercase(),
                            color = Suave43,
                            fontSize = 12.sp)
                        Row(horizontalArrangement =
                            Arrangement.spacedBy(9.dp)) {
                            Dato43("ENTRADA",
                                PlanSalida152.precio152(
                                    c.entrada),
                                Modifier.weight(1f))
                            Dato43("OBJETIVO 2R",
                                PlanSalida152.precio152(
                                    c.objetivo),
                                Verde43,
                                Modifier.weight(1f))
                            Dato43("STOP",
                                PlanSalida152.precio152(
                                    c.stop),
                                Rojo43,
                                Modifier.weight(1f))
                        }
                        c.evidencia.forEach { linea ->
                            Text(linea, color = Crema42,
                                fontSize = 12.sp) }
                        if (c.senalTexto.isNotBlank())
                            Text(c.senalTexto,
                                color = Crema42,
                                fontSize = 12.sp)
                        if (c.voto31Texto.isNotBlank())
                            Text(c.voto31Texto,
                                color = Suave43,
                                fontSize = 12.sp)
                        if (c.votoNoticiasTexto
                                .isNotBlank())
                            Text(c.votoNoticiasTexto,
                                color = Suave43,
                                fontSize = 12.sp)
                        if (c.indicadoresTexto
                                .isNotBlank())
                            Text(c.indicadoresTexto,
                                color = Suave43,
                                fontSize = 12.sp)
                        if (c.aprendizajeTexto
                                .isNotBlank())
                            Text(c.aprendizajeTexto,
                                color = Suave43,
                                fontSize = 12.sp)
                        if (c.noticiasTexto.isNotBlank())
                            Text(c.noticiasTexto,
                                color = Suave43,
                                fontSize = 12.sp)
                        if (c.iaTexto.isNotBlank())
                            Text(c.iaTexto,
                                color = Suave43,
                                fontSize = 12.sp)
                        if (c.maquinaTexto.isNotBlank())
                            Text(c.maquinaTexto,
                                color = if (c.maquinaTexto
                                        .startsWith(
                                            "PRÓXIMAMENTE"))
                                    Rojo43 else Crema42,
                                fontSize = 12.sp)
                        Chip43(if (detalleAbierto ==
                                claveDetalle)
                                "OCULTAR QUE APOYA Y " +
                                    "QUE CONTRADICE"
                            else "VER QUE APOYA Y QUE " +
                                "CONTRADICE CON LA IA " +
                                "Y TODOS LOS ALGORITMOS",
                            modifier =
                                Modifier.fillMaxWidth()) {
                            detalleAbierto =
                                if (detalleAbierto ==
                                    claveDetalle) null
                                else claveDetalle
                        }
                        if (detalleAbierto ==
                                claveDetalle)
                            c.complementoLineas
                                .forEach { linea ->
                                    Text(linea,
                                        color = when {
                                            linea.startsWith(
                                                "CONTRADICE") ||
                                                linea
                                                    .startsWith(
                                                        "FALTA") ->
                                                Rojo43
                                            linea.startsWith(
                                                "APOYA") ->
                                                Verde43
                                            else -> Suave43 },
                                        fontSize = 12.sp) }
                        Boton43("ABRIR SU GRAFICA CON " +
                            "LAS MINI VENTANAS") {
                            nav.abrirActivo(c.def) }
                    }
                }
            }
        }
    }
}
