// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.alertas

import com.dujani.fenxi.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.trading.*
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

/**
 * Fase 154, punto cinco: ALERTAS DEL PLAN COMPLETAS en
 * Alertas, complementadas con la IA y con todos los
 * algoritmos. Desde la senal (o el plan de salida
 * elegible guardado de la fase 152 si Dujani lo eligio)
 * se crean juntas las tres alertas del plan: stop,
 * objetivo y cierre plano a la hora elegida, ademas de
 * la alerta por hora del dia, la campana de apertura,
 * el porcentaje desde el cierre anterior y la opcion de
 * que cada alerta suene una sola vez y no vuelva, cada
 * tipo con su interruptor como los demas en el catalogo
 * de Alertas101. Al sonar, cada alerta se complementa
 * con la IA y con todos los algoritmos mostrando que
 * cambio en el consenso completo, que algoritmos
 * cambiaron de voto, que noticia aparecio, que
 * indicador se movio y que riesgo nuevo se detecto,
 * comparando contra la foto guardada al crearla o al
 * sonar la vez anterior. Ninguna alerta suena como si
 * hubiera ocurrido algo que los datos reales no
 * confirman: sin precio real, sin cierre anterior real
 * o sin apertura real no suena y queda declarado. El
 * cierre plano automatico a la hora elegida es
 * unicamente sobre posiciones en papel, con precio
 * real; sin precio real no cierra nada.
 *
 * Honestidad: la campana de apertura solo existe en
 * bolsas con apertura real (acciones e indices 09:30
 * America/New_York en dia habil); en cripto 24/7 y
 * demas mercados es PRÓXIMAMENTE en rojo con el motivo.
 * El porcentaje sale del cierre anterior real de velas
 * diarias de la fuente, no de la serie horaria. En
 * segundo plano el complemento usa indicadores,
 * algoritmos y aprendizaje reales de las velas y
 * declara que noticias e IA reciente no estan cargados
 * ahi. Suena una sola vez es persistente en el
 * telefono: al sonar se desactiva y no vuelve aunque
 * se cierre la aplicacion.
 *
 * Atribucion: la idea de las alertas del plan se
 * inspira en Jakeschincariol/day-trader-skill (licencia
 * MIT, copyright 2026 Jake Schincariol), citado tambien
 * en las licencias de terceros dentro de la aplicacion.
 * El codigo es propio.
 */
enum class TipoAlerta154(val idCatalogo: String,
                         val nombre: String) {
    PLAN_STOP("plan-stop-154",
        "ALERTA DEL PLAN · STOP"),
    PLAN_OBJETIVO("plan-objetivo-154",
        "ALERTA DEL PLAN · OBJETIVO"),
    PLAN_CIERRE_PLANO("plan-cierre-plano-154",
        "ALERTA DEL PLAN · CIERRE PLANO"),
    HORA_DIA("hora-del-dia-154",
        "ALERTA POR HORA DEL DIA"),
    CAMPANA_APERTURA("campana-apertura-154",
        "CAMPANA DE APERTURA DE BOLSA"),
    PORCENTAJE_CIERRE_ANTERIOR(
        "porcentaje-cierre-anterior-154",
        "PORCENTAJE DESDE EL CIERRE ANTERIOR")
}

data class AlertaPlan154(
    val id: String,
    val activoId: String,
    val simbolo: String,
    val categoria: String,
    val tipo: TipoAlerta154,
    val alcista: Boolean = true,
    val nivel: Double? = null,
    val entrada: Double? = null,
    val objetivo: Double? = null,
    val stop: Double? = null,
    val horaTexto: String = "",
    val zona: String = "America/Mexico_City",
    val umbralPct: Double? = null,
    val direccionEncima: Boolean = true,
    val unaSolaVez: Boolean = false,
    val activa: Boolean = true,
    val enfriamientoMin: Int = 60,
    val fuentePlan: String = "",
    val creadaEn: Long = System.currentTimeMillis(),
    val ultimaDisparadaEn: Long? = null,
    val vecesDisparada: Int = 0,
    val ultimoTexto: String = ""
) {
    fun resumen154(): String = simbolo + " · " +
        tipo.nombre + when (tipo) {
            TipoAlerta154.PLAN_STOP,
            TipoAlerta154.PLAN_OBJETIVO ->
                " · NIVEL " + (nivel?.toString()
                    ?: "SIN DATO") + " · " +
                    if (alcista) "ALCISTA" else "BAJISTA"
            TipoAlerta154.PLAN_CIERRE_PLANO,
            TipoAlerta154.HORA_DIA ->
                " · " + horaTexto + " " + zona
            TipoAlerta154.CAMPANA_APERTURA ->
                " · 09:30 AMERICA/NEW_YORK DIA HABIL"
            TipoAlerta154.PORCENTAJE_CIERRE_ANTERIOR ->
                " · " + (if (direccionEncima) "+"
                    else "-") + (umbralPct?.toString()
                    ?: "SIN DATO") + " %"
        } + if (unaSolaVez) " · SUENA UNA SOLA VEZ"
            else " · PUEDE REPETIR CON ENFRIAMIENTO " +
                enfriamientoMin + " MIN"
}

/** Foto del complemento para comparar al sonar. */
data class Foto154(
    val activoId: String,
    val en: Long,
    val consenso: Double?,
    val votos: Map<String, Double>,
    val indicadores: Map<String, Double>,
    val noticiaTitulo: String,
    val noticiaEn: Long,
    val riesgos: List<String>,
    val iaTexto: String
)

object AlertasPlan154 {
    private const val PREFS = "alertas_plan154"
    @Volatile private var enCurso154 = false

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS,
            Context.MODE_PRIVATE)

    fun cargar154(ctx: Context): List<AlertaPlan154> {
        val texto = prefs(ctx).getString("alertas", null)
            ?: return emptyList()
        return runCatching {
            val arr = JSONArray(texto)
            List(arr.length()) { i ->
                val j = arr.getJSONObject(i)
                AlertaPlan154(
                    id = j.optString("id"),
                    activoId = j.optString("activoId"),
                    simbolo = j.optString("simbolo"),
                    categoria = j.optString("categoria"),
                    tipo = TipoAlerta154.entries
                        .firstOrNull {
                            it.name == j.optString("tipo") }
                        ?: TipoAlerta154.HORA_DIA,
                    alcista = j.optBoolean("alcista", true),
                    nivel = if (j.has("nivel"))
                        j.optDouble("nivel") else null,
                    entrada = if (j.has("entrada"))
                        j.optDouble("entrada") else null,
                    objetivo = if (j.has("objetivo"))
                        j.optDouble("objetivo") else null,
                    stop = if (j.has("stop"))
                        j.optDouble("stop") else null,
                    horaTexto = j.optString("horaTexto"),
                    zona = j.optString("zona",
                        "America/Mexico_City"),
                    umbralPct = if (j.has("umbralPct"))
                        j.optDouble("umbralPct") else null,
                    direccionEncima = j.optBoolean(
                        "direccionEncima", true),
                    unaSolaVez = j.optBoolean("unaSolaVez"),
                    activa = j.optBoolean("activa", true),
                    enfriamientoMin = j.optInt(
                        "enfriamientoMin", 60),
                    fuentePlan = j.optString("fuentePlan"),
                    creadaEn = j.optLong("creadaEn"),
                    ultimaDisparadaEn =
                        if (j.has("ultima"))
                            j.optLong("ultima") else null,
                    vecesDisparada = j.optInt("veces"),
                    ultimoTexto = j.optString("ultimoTexto"))
            }
        }.getOrDefault(emptyList())
    }

    fun guardar154(ctx: Context,
                   alertas: List<AlertaPlan154>) {
        val arr = JSONArray(alertas.map { a ->
            JSONObject().apply {
                put("id", a.id)
                put("activoId", a.activoId)
                put("simbolo", a.simbolo)
                put("categoria", a.categoria)
                put("tipo", a.tipo.name)
                put("alcista", a.alcista)
                a.nivel?.let { put("nivel", it) }
                a.entrada?.let { put("entrada", it) }
                a.objetivo?.let { put("objetivo", it) }
                a.stop?.let { put("stop", it) }
                put("horaTexto", a.horaTexto)
                put("zona", a.zona)
                a.umbralPct?.let { put("umbralPct", it) }
                put("direccionEncima", a.direccionEncima)
                put("unaSolaVez", a.unaSolaVez)
                put("activa", a.activa)
                put("enfriamientoMin", a.enfriamientoMin)
                put("fuentePlan", a.fuentePlan)
                put("creadaEn", a.creadaEn)
                a.ultimaDisparadaEn?.let {
                    put("ultima", it) }
                put("veces", a.vecesDisparada)
                put("ultimoTexto", a.ultimoTexto)
            }
        })
        prefs(ctx).edit().putString("alertas",
            arr.toString()).apply()
    }

    /**
     * Crea o sustituye una alerta por activo y tipo:
     * nunca duplicadas contradictorias del mismo plan.
     */
    fun crearUna154(ctx: Context,
                    alerta: AlertaPlan154):
            List<AlertaPlan154> {
        val nuevas = cargar154(ctx).filterNot {
            it.activoId == alerta.activoId &&
                it.tipo == alerta.tipo } + alerta
        guardar154(ctx, nuevas)
        return nuevas
    }

    /**
     * Las tres alertas del plan juntas desde la senal o
     * el plan guardado: stop, objetivo y cierre plano a
     * la hora elegida, de una sola vez.
     */
    fun crearTresDelPlan154(
        ctx: Context, def: AssetDef, alcista: Boolean,
        entrada: Double, stop: Double, objetivo: Double,
        horaCierrePlano: String, zonaCierrePlano: String,
        unaSolaVez: Boolean, fuentePlan: String,
        ahoraMs: Long = System.currentTimeMillis()):
            List<AlertaPlan154> {
        fun base(tipo: TipoAlerta154) = AlertaPlan154(
            id = def.id + "-" + tipo.name + "-" + ahoraMs,
            activoId = def.id, simbolo = def.simbolo,
            categoria = def.categoria.name, tipo = tipo,
            alcista = alcista, entrada = entrada,
            objetivo = objetivo, stop = stop,
            unaSolaVez = unaSolaVez,
            fuentePlan = fuentePlan, creadaEn = ahoraMs)
        var lista = cargar154(ctx)
        lista = lista.filterNot {
            it.activoId == def.id && it.tipo in listOf(
                TipoAlerta154.PLAN_STOP,
                TipoAlerta154.PLAN_OBJETIVO,
                TipoAlerta154.PLAN_CIERRE_PLANO) }
        lista = lista + listOf(
            base(TipoAlerta154.PLAN_STOP)
                .copy(nivel = stop),
            base(TipoAlerta154.PLAN_OBJETIVO)
                .copy(nivel = objetivo),
            base(TipoAlerta154.PLAN_CIERRE_PLANO).copy(
                horaTexto = horaCierrePlano,
                zona = zonaCierrePlano))
        guardar154(ctx, lista)
        return lista
    }

    fun borrar154(ctx: Context, id: String) {
        guardar154(ctx,
            cargar154(ctx).filterNot { it.id == id })
    }

    fun defDe154(activoId: String): AssetDef? =
        ACTIVOS.firstOrNull { it.id == activoId }
            ?: SelectorMercadoCore.universo71()
                .map { it.second }
                .firstOrNull { it.id == activoId }

    data class Resultado154(val dispara: Boolean,
                            val motivo: String,
                            val valor: Double? = null)

    private fun mismoDia154(a: Long, b: Long,
                            zona: String): Boolean =
        Riesgo154.fecha154(Riesgo154
            .calendarioEnZona154(a, zona)) ==
            Riesgo154.fecha154(Riesgo154
                .calendarioEnZona154(b, zona))

    /**
     * Evaluacion pura contra datos reales de este
     * momento. Sin dato real no dispara: ninguna alerta
     * suena como si hubiera ocurrido algo no confirmado.
     */
    fun evaluar154(alerta: AlertaPlan154,
                   precioReal: Double?,
                   cierreAnterior: Double?,
                   ahoraMs: Long): Resultado154 {
        if (!alerta.activa) return Resultado154(false,
            "ALERTA DESACTIVADA POR SU INTERRUPTOR")
        if (alerta.unaSolaVez &&
            alerta.vecesDisparada > 0)
            return Resultado154(false,
                "YA SONO UNA SOLA VEZ Y NO VUELVE")
        val ultima = alerta.ultimaDisparadaEn
        when (alerta.tipo) {
            TipoAlerta154.PLAN_STOP,
            TipoAlerta154.PLAN_OBJETIVO,
            TipoAlerta154.PORCENTAJE_CIERRE_ANTERIOR ->
                if (ultima != null && ahoraMs - ultima <
                    alerta.enfriamientoMin * 60_000L)
                    return Resultado154(false,
                        "EN ENFRIAMIENTO DE " +
                            alerta.enfriamientoMin +
                            " MIN TRAS SONAR")
            else -> if (ultima != null &&
                mismoDia154(ultima, ahoraMs, alerta.zona))
                return Resultado154(false,
                    "YA SONO HOY; VUELVE MANANA SI " +
                        "SIGUE ACTIVA")
        }
        return when (alerta.tipo) {
            TipoAlerta154.PLAN_STOP -> {
                val nivel = alerta.nivel
                if (precioReal == null || nivel == null)
                    Resultado154(false,
                        "SIN PRECIO REAL O SIN NIVEL " +
                            "DE STOP: NO SUENA")
                else {
                    val toca = if (alerta.alcista)
                        precioReal <= nivel
                    else precioReal >= nivel
                    Resultado154(toca,
                        if (toca) "EL PRECIO REAL " +
                            precioReal + " TOCO EL " +
                            "STOP DEL PLAN " + nivel
                        else "PRECIO REAL " + precioReal +
                            " AUN SIN TOCAR EL STOP " +
                            nivel, precioReal)
                }
            }
            TipoAlerta154.PLAN_OBJETIVO -> {
                val nivel = alerta.nivel
                if (precioReal == null || nivel == null)
                    Resultado154(false,
                        "SIN PRECIO REAL O SIN NIVEL " +
                            "DE OBJETIVO: NO SUENA")
                else {
                    val toca = if (alerta.alcista)
                        precioReal >= nivel
                    else precioReal <= nivel
                    Resultado154(toca,
                        if (toca) "EL PRECIO REAL " +
                            precioReal + " TOCO EL " +
                            "OBJETIVO DEL PLAN " + nivel
                        else "PRECIO REAL " + precioReal +
                            " AUN SIN TOCAR EL " +
                            "OBJETIVO " + nivel,
                        precioReal)
                }
            }
            TipoAlerta154.PLAN_CIERRE_PLANO,
            TipoAlerta154.HORA_DIA -> {
                val hora = Riesgo154.parseHora154(
                    alerta.horaTexto)
                    ?: return Resultado154(false,
                        "HORA MAL ESCRITA (" +
                            alerta.horaTexto +
                            "): NO SUENA")
                val ahoraMin = Riesgo154
                    .minutosDelDia154(Riesgo154
                        .calendarioEnZona154(ahoraMs,
                            alerta.zona))
                val enVentana = ahoraMin >= hora &&
                    ahoraMin < hora + 120
                if (!enVentana) Resultado154(false,
                    "AUN NO ES LA HORA ELEGIDA " +
                        alerta.horaTexto + " " +
                        alerta.zona + " (VENTANA DE " +
                        "2 HORAS DESDE ESA HORA)")
                else if (alerta.tipo ==
                    TipoAlerta154.PLAN_CIERRE_PLANO &&
                    precioReal == null)
                    Resultado154(false,
                        "HORA DE CIERRE PLANO SIN " +
                            "PRECIO REAL: NO SE CIERRA " +
                            "NADA EN PAPEL SIN PRECIO")
                else Resultado154(true,
                    "LLEGO LA HORA ELEGIDA " +
                        alerta.horaTexto + " " +
                        alerta.zona, precioReal)
            }
            TipoAlerta154.CAMPANA_APERTURA -> {
                val categoria = Categoria.entries
                    .firstOrNull {
                        it.name == alerta.categoria }
                if (categoria != Categoria.ACCIONES &&
                    categoria != Categoria.INDICES)
                    Resultado154(false,
                        "PRÓXIMAMENTE · SIN APERTURA " +
                            "REAL DE BOLSA EN ESTE " +
                            "MERCADO (24/7 O SIN " +
                            "APERTURA DIARIA): LA " +
                            "CAMPANA NO SUENA")
                else {
                    val c = Riesgo154
                        .calendarioEnZona154(ahoraMs,
                            "America/New_York")
                    val fecha = Riesgo154.fecha154(c)
                    val habil = Riesgo154.diaHabil154(
                        fecha,
                        c.get(Calendar.DAY_OF_WEEK))
                    val minutos = Riesgo154
                        .minutosDelDia154(c)
                    when {
                        !habil -> Resultado154(false,
                            "BOLSA CERRADA HOY (" +
                                fecha + "): SIN CAMPANA")
                        minutos in 570 until 585 ->
                            Resultado154(true,
                                "CAMPANA DE APERTURA: " +
                                    "BOLSA ABIERTA " +
                                    "09:30 " +
                                    "AMERICA/NEW_YORK",
                                precioReal)
                        else -> Resultado154(false,
                            "FUERA DE LA VENTANA DE " +
                                "APERTURA 09:30-09:45 " +
                                "AMERICA/NEW_YORK")
                    }
                }
            }
            TipoAlerta154.PORCENTAJE_CIERRE_ANTERIOR -> {
                val umbral = alerta.umbralPct
                if (precioReal == null ||
                    cierreAnterior == null ||
                    cierreAnterior <= 0 ||
                    umbral == null)
                    Resultado154(false,
                        "SIN PRECIO REAL O SIN CIERRE " +
                            "ANTERIOR REAL DE VELAS " +
                            "DIARIAS: NO SUENA")
                else {
                    val pct = (precioReal -
                        cierreAnterior) /
                        cierreAnterior * 100
                    val toca = if (alerta
                            .direccionEncima)
                        pct >= umbral else pct <= -umbral
                    Resultado154(toca,
                        "DESDE EL CIERRE ANTERIOR " +
                            "REAL " + cierreAnterior +
                            " VA " + String.format(
                                Locale.US, "%+.2f %%",
                                pct) + " (UMBRAL " +
                            (if (alerta.direccionEncima)
                                "+" else "-") +
                            umbral + " %)", pct)
                }
            }
        }
    }

    /**
     * Cierre anterior real: cierre de la ultima vela
     * diaria que empezo antes de hoy en su zona. Sin
     * velas diarias reales, null y no suena.
     */
    fun cierreAnterior154(velasDiarias: List<Vela>,
                          ahoraMs: Long,
                          zona: String): Double? {
        val hoy = Riesgo154.calendarioEnZona154(
            ahoraMs, zona)
        hoy.set(Calendar.HOUR_OF_DAY, 0)
        hoy.set(Calendar.MINUTE, 0)
        hoy.set(Calendar.SECOND, 0)
        hoy.set(Calendar.MILLISECOND, 0)
        return velasDiarias
            .filter { it.tiempoEn < hoy.timeInMillis &&
                it.cierre > 0 }
            .maxByOrNull { it.tiempoEn }?.cierre
    }

    fun fotoDesde154(
        activoId: String,
        resultados: List<Algoritmos31.Resultado>,
        componentes: Map<String, Double?>,
        complemento: Complemento128.Resultado?,
        noticiaTitulo: String, noticiaEn: Long,
        riesgos: List<String>, iaTexto: String,
        ahoraMs: Long = System.currentTimeMillis()):
            Foto154 = Foto154(
        activoId, ahoraMs, complemento?.consenso,
        resultados.mapNotNull { r ->
            r.puntuacion?.let { r.nombre to it } }
            .toMap(),
        componentes.mapNotNull { (n, v) ->
            v?.let { n to it } }.toMap(),
        noticiaTitulo, noticiaEn, riesgos, iaTexto)

    fun guardarFoto154(ctx: Context, foto: Foto154) {
        val j = JSONObject().apply {
            put("en", foto.en)
            foto.consenso?.let { put("consenso", it) }
            put("votos", JSONObject(foto.votos))
            put("indicadores",
                JSONObject(foto.indicadores))
            put("noticiaTitulo", foto.noticiaTitulo)
            put("noticiaEn", foto.noticiaEn)
            put("riesgos", JSONArray(foto.riesgos))
            put("iaTexto", foto.iaTexto)
        }
        prefs(ctx).edit().putString(
            "foto-" + foto.activoId, j.toString())
            .apply()
    }

    fun cargarFoto154(ctx: Context,
                      activoId: String): Foto154? {
        val texto = prefs(ctx).getString(
            "foto-" + activoId, null) ?: return null
        return runCatching {
            val j = JSONObject(texto)
            fun mapa(clave: String): Map<String, Double> {
                val o = j.optJSONObject(clave)
                    ?: return emptyMap()
                return o.keys().asSequence()
                    .associateWith { o.optDouble(it) }
            }
            val riesgos = j.optJSONArray("riesgos")
            Foto154(activoId, j.optLong("en"),
                if (j.has("consenso"))
                    j.optDouble("consenso") else null,
                mapa("votos"), mapa("indicadores"),
                j.optString("noticiaTitulo"),
                j.optLong("noticiaEn"),
                if (riesgos == null) emptyList()
                else List(riesgos.length()) {
                    riesgos.optString(it) },
                j.optString("iaTexto"))
        }.getOrNull()
    }

    private fun votoTexto154(v: Double): String = when {
        v > 10 -> "ALCISTA"
        v < -10 -> "BAJISTA"
        else -> "NEUTRAL"
    }

    /**
     * Que cambio desde la foto anterior: consenso
     * completo, algoritmos que cambiaron de voto,
     * noticia aparecida, indicador que se movio y
     * riesgo nuevo. Sin foto anterior o sin dato se
     * declara, nunca se inventa el cambio.
     */
    fun compararFoto154(antes: Foto154?,
                        ahora: Foto154): List<String> {
        val l = mutableListOf<String>()
        if (antes == null) {
            l += "SIN FOTO ANTERIOR GUARDADA DE ESTE " +
                "ACTIVO: EL CONSENSO COMPLETO AHORA ES " +
                (ahora.consenso?.let {
                    String.format(Locale.US, "%+.0f", it) }
                    ?: "SIN DATOS REALES SUFICIENTES") +
                "; DESDE ESTE SONIDO QUEDA LA FOTO " +
                "PARA COMPARAR EL SIGUIENTE"
        } else {
            l += "CONSENSO COMPLETO: " +
                (antes.consenso?.let {
                    String.format(Locale.US, "%+.0f", it) }
                    ?: "SIN DATO") + " ANTES → " +
                (ahora.consenso?.let {
                    String.format(Locale.US, "%+.0f", it) }
                    ?: "SIN DATO") + " AHORA" +
                if (antes.consenso != null &&
                    ahora.consenso != null)
                    " (CAMBIO " + String.format(
                        Locale.US, "%+.0f",
                        ahora.consenso -
                            antes.consenso) + ")"
                else ""
            val cambiados = ahora.votos.entries
                .mapNotNull { (nombre, v) ->
                    val a = antes.votos[nombre]
                        ?: return@mapNotNull null
                    if (votoTexto154(a) ==
                        votoTexto154(v)) null
                    else nombre + " " +
                        votoTexto154(a) + "→" +
                        votoTexto154(v)
                }
            l += if (cambiados.isEmpty())
                "NINGUN ALGORITMO CAMBIO DE VOTO " +
                    "DESDE LA FOTO ANTERIOR (" +
                    ahora.votos.size +
                    " CON DATO REAL AHORA)"
            else "ALGORITMOS QUE CAMBIARON DE VOTO (" +
                cambiados.size + "): " +
                cambiados.take(8)
                    .joinToString(" · ") +
                if (cambiados.size > 8)
                    " · Y " + (cambiados.size - 8) +
                        " MAS" else ""
            val movimiento = ahora.indicadores.entries
                .mapNotNull { (nombre, v) ->
                    val a = antes.indicadores[nombre]
                        ?: return@mapNotNull null
                    Triple(nombre, a, v)
                }.maxByOrNull { abs(it.third - it.second) }
            l += if (movimiento == null)
                "SIN INDICADORES COMPARABLES CON DATO " +
                    "REAL EN LAS DOS FOTOS"
            else "INDICADOR QUE MAS SE MOVIO: " +
                movimiento.first + " " +
                String.format(Locale.US, "%+.2f",
                    movimiento.second) + " → " +
                String.format(Locale.US, "%+.2f",
                    movimiento.third)
            l += when {
                ahora.noticiaTitulo.isBlank() ->
                    "NOTICIA: EN SEGUNDO PLANO NO " +
                        "ESTAN CARGADOS LOS " +
                        "EXPEDIENTES DE NOTICIAS; NO " +
                        "SE AFIRMA QUE APARECIERA UNA"
                antes.noticiaTitulo.isBlank() ||
                    antes.noticiaTitulo !=
                        ahora.noticiaTitulo ->
                    "NOTICIA QUE APARECIÓ: «" +
                        ahora.noticiaTitulo + "»"
                else -> "SIN NOTICIA NUEVA DESDE LA " +
                    "FOTO ANTERIOR; SIGUE «" +
                    ahora.noticiaTitulo + "»"
            }
            val nuevos = ahora.riesgos.filter {
                it !in antes.riesgos }
            l += if (nuevos.isEmpty())
                "SIN RIESGO NUEVO DETECTADO DESDE LA " +
                    "FOTO ANTERIOR" +
                    if (ahora.riesgos.isEmpty()) ""
                    else "; SIGUEN: " + ahora.riesgos
                        .joinToString(" · ")
            else "RIESGO NUEVO DETECTADO: " +
                nuevos.joinToString(" · ")
        }
        l += "IA: " + ahora.iaTexto.ifBlank {
            "SIN ANALISIS IA RECIENTE CARGADO EN " +
                "ESTE MOMENTO; LA IA EXPLICA, NO " +
                "INVENTA EL SONIDO" }
        l += "LA ALERTA SONO SOLO PORQUE LOS DATOS " +
            "REALES LO CONFIRMARON; NI LA IA NI " +
            "NINGUN ALGORITMO PUEDE HACERLA SONAR " +
            "COMO SI HUBIERA OCURRIDO ALGO NO " +
            "CONFIRMADO NI CONVERTIR UN BLOQUEA " +
            "EN UN PASA"
        return l
    }

    /** Foto real de ahora desde cotizacion y velas. */
    fun fotoAhora154(ctx: Context, alerta: AlertaPlan154,
                     quote: Quote?,
                     quotes: List<Quote>,
                     estado: EstadoTrading52):
            Foto154 {
        val def = defDe154(alerta.activoId)
        val serie = quote?.serie?.filter { it > 0 }
            ?: emptyList()
        val velas = quote?.velas ?: emptyList()
        val resultados = runCatching {
            Algoritmos31.calcular(serie, velas, null,
                quotes.filter {
                    it.assetId != alerta.activoId }
                    .map { it.serie }
                    .filter { it.size >= 30 },
                null, null)
        }.getOrDefault(emptyList())
        val voto = runCatching {
            Indicadores121.voto(velas.map {
                VelaOHLCV(it.tiempoEn, it.apertura,
                    it.maximo, it.minimo, it.cierre,
                    if (it.volumen > 0) it.volumen
                    else null) })
        }.getOrNull()
        val complemento = runCatching {
            Complemento128.calcular(
                indicadores = voto?.componentes
                    ?: emptyMap(),
                algoritmos = resultados,
                noticiasDetalle = "EN SEGUNDO " +
                    "PLANO NO ESTAN CARGADOS LOS " +
                    "EXPEDIENTES DE NOTICIAS",
                iaDetalle = "EN SEGUNDO PLANO NO " +
                    "HAY ANALISIS IA RECIENTE CARGADO",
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
        val categoria = def?.categoria
            ?: Categoria.entries.firstOrNull {
                it.name == alerta.categoria }
        val riesgos = Riesgo154.motivos154(estado,
            alerta.simbolo, categoria,
            quote?.precio ?: alerta.entrada,
            alerta.stop, alerta.objetivo)
        return fotoDesde154(alerta.activoId, resultados,
            voto?.componentes ?: emptyMap(), complemento,
            "", 0L, riesgos, "")
    }

    /**
     * Ciclo real: segundo plano cada minuto, app
     * abierta y worker. Evalua con cotizaciones reales,
     * cierra plano solo posiciones paper con precio
     * real y notifica una por una con el complemento.
     */
    suspend fun ciclo154(ctx: Context,
                         quotes: List<Quote>,
                         ahoraMs: Long =
                             System.currentTimeMillis()):
            Int {
        if (enCurso154) return 0
        enCurso154 = true
        try {
            val alertas = cargar154(ctx)
            if (alertas.isEmpty()) return 0
            val estado = AlmacenTrading.cargar(ctx)
            var estadoCambio = false
            var disparadas = 0
            val velasDiarias = mutableMapOf<String,
                List<Vela>>()
            val actualizadas = alertas.map { alerta ->
                if (!alerta.activa || !Alertas101
                        .activa(ctx,
                            alerta.tipo.idCatalogo))
                    return@map alerta
                val quote = quotes.firstOrNull {
                    it.assetId == alerta.activoId }
                var cierreAnterior: Double? = null
                if (alerta.tipo == TipoAlerta154
                        .PORCENTAJE_CIERRE_ANTERIOR) {
                    val def = defDe154(alerta.activoId)
                    if (def != null) {
                        val velas = velasDiarias
                            .getOrPut(alerta.activoId) {
                                runCatching {
                                    Red.velasTemporalidad(
                                        def, "1D", 30)
                                }.getOrDefault(
                                    emptyList()) }
                        cierreAnterior =
                            cierreAnterior154(velas,
                                ahoraMs,
                                Riesgo154.zona154(
                                    def.categoria))
                    }
                }
                val r = evaluar154(alerta, quote?.precio,
                    cierreAnterior, ahoraMs)
                if (!r.dispara) return@map alerta
                var detalleCierre = ""
                if (alerta.tipo == TipoAlerta154
                        .PLAN_CIERRE_PLANO) {
                    // Cierre plano automatico unicamente
                    // sobre posiciones en papel.
                    val precio = quote?.precio
                    val posiciones = estado.posiciones
                        .filter { it.paper &&
                            it.simbolo.equals(
                                alerta.simbolo, true) }
                    detalleCierre = when {
                        precio == null ->
                            "SIN PRECIO REAL: NO SE " +
                                "CERRO NADA"
                        posiciones.isEmpty() ->
                            "SIN POSICIONES EN PAPEL " +
                                "ABIERTAS DE " +
                                alerta.simbolo +
                                ": NADA QUE CERRAR"
                        else -> {
                            var total = 0.0
                            posiciones.toList().forEach { p ->
                                Motor52.cerrarPosicion(
                                    estado, p.id, precio)
                                    ?.let { total += it }
                            }
                            estado.registrar(
                                "CIERRE PLANO 154",
                                alerta.simbolo + " " +
                                    posiciones.size +
                                    " POSICIONES PAPER " +
                                    "CERRADAS A " + precio)
                            estadoCambio = true
                            "CIERRE PLANO AUTOMATICO " +
                                "SOLO PAPEL: " +
                                posiciones.size +
                                " POSICION(ES) DE " +
                                alerta.simbolo +
                                " CERRADAS A PRECIO " +
                                "REAL " + precio +
                                " · RESULTADO " +
                                String.format(Locale.US,
                                    "%+.2f USD", total)
                        }
                    }
                }
                val fotoAntes = cargarFoto154(ctx,
                    alerta.activoId)
                val fotoAhora = fotoAhora154(ctx, alerta,
                    quote, quotes, estado)
                val complemento = compararFoto154(
                    fotoAntes, fotoAhora)
                guardarFoto154(ctx, fotoAhora)
                val texto = r.motivo +
                    if (detalleCierre.isNotBlank())
                        "\n" + detalleCierre else "" +
                    "\n" + complemento
                        .joinToString("\n")
                Alertas101.notificarAlerta154(ctx,
                    "FĒNXĪ · " + alerta.tipo.nombre +
                        " · " + alerta.simbolo,
                    texto, alerta)
                disparadas++
                alerta.copy(
                    activa = if (alerta.unaSolaVez)
                        false else alerta.activa,
                    ultimaDisparadaEn = ahoraMs,
                    vecesDisparada =
                        alerta.vecesDisparada + 1,
                    ultimoTexto = texto)
            }
            if (actualizadas != alertas)
                guardar154(ctx, actualizadas)
            if (estadoCambio)
                AlmacenTrading.guardar(ctx, estado)
            return disparadas
        } finally {
            enCurso154 = false
        }
    }
}

/**
 * Panel industrial de las alertas del plan en Alertas:
 * placas con relieve y colores existentes, titulos 15
 * y descripciones/numeros 12. Crear las tres juntas
 * desde la senal o el plan guardado, hora del dia,
 * campana de apertura, porcentaje desde el cierre
 * anterior y suena una sola vez, cada tipo con su
 * interruptor como los demas.
 */
@Composable
fun PanelAlertasPlan154(state: UiState) {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    var refresco by remember { mutableIntStateOf(0) }
    var activoId by remember {
        mutableStateOf(ACTIVOS.firstOrNull {
            state.quotes[it.id] != null }?.id
            ?: ACTIVOS[0].id) }
    val def = ACTIVOS.firstOrNull { it.id == activoId }
        ?: ACTIVOS[0]
    var horaCierre by remember(def.id) {
        mutableStateOf("") }
    var horaDia by remember(def.id) {
        mutableStateOf("09:30") }
    var umbralTexto by remember(def.id) {
        mutableStateOf("3") }
    var encima by remember(def.id) {
        mutableStateOf(true) }
    var unaSolaVez by remember(def.id) {
        mutableStateOf(false) }
    var mensaje154 by remember(def.id) {
        mutableStateOf("") }
    val planGuardado = remember(def.id, refresco) {
        PlanSalida152.elegido152(ctx, def.id) }
    val senal = senalIA39(def, state.quotes[def.id])
    val alcista = planGuardado?.alcista
        ?: senal?.alcista ?: true
    val entrada = planGuardado?.entrada ?: senal?.entrada
    val stop = planGuardado?.stop ?: senal?.stopLoss
    val objetivo = planGuardado?.objetivo
        ?: senal?.objetivo
    val fuentePlan = when {
        planGuardado != null ->
            "EL PLAN DE SALIDA ELEGIBLE GUARDADO " +
                "COMO UN SOLO OBJETO (FASE 152)"
        senal != null ->
            "LA SEÑAL IA YA IMPLEMENTADA (senalIA39)"
        else -> "SIN PLAN NI SEÑAL CON DATO REAL"
    }
    val horaCierreEfectiva = horaCierre.ifBlank {
        planGuardado?.horaCierrePlano ?: "15:30" }
    val zonaCierre = planGuardado?.zonaCierrePlano
        ?: Riesgo154.zona154(def.categoria)
    val alertas = remember(refresco) {
        AlertasPlan154.cargar154(ctx) }
    fun guardarFotoCreacion154() {
        // Foto de partida con noticias e IA cargadas
        // en primer plano para comparar al sonar.
        alcance.launch(Dispatchers.Default) {
            runCatching {
                val q = state.quotes[def.id]
                val serie = cierres43(state, def.id)
                val velas = q?.velas ?: emptyList()
                val noticiasActivo =
                    state.expedientes.filter { ex ->
                        def.id in ex.activos ||
                            ex.titulo.contains(
                                def.simbolo, true) ||
                            ex.titulo.contains(
                                def.nombre, true) }
                val reciente = noticiasActivo
                    .maxByOrNull {
                        it.ultimaPublicacionEn }
                val resultados = Algoritmos31.calcular(
                    serie, velas,
                    state.miedoCodicia?.valor,
                    state.quotes.values
                        .filter { it.assetId != def.id }
                        .map { it.serie }
                        .filter { it.size >= 30 },
                    null, null)
                val voto = Indicadores121.voto(
                    velas.map { VelaOHLCV(it.tiempoEn,
                        it.apertura, it.maximo,
                        it.minimo, it.cierre,
                        if (it.volumen > 0) it.volumen
                        else null) })
                val ia = state.iaAnalisis?.takeIf {
                    it.assetId == def.id &&
                        System.currentTimeMillis() -
                            it.generadoEn <
                            2L * 3600_000 }
                val complemento = Complemento128
                    .calcular(
                        indicadores = voto.componentes,
                        algoritmos = resultados,
                        iaPuntuacion = ia?.puntuacion
                            ?.toDouble(),
                        iaDetalle = ia?.let {
                            it.proveedor + " · " +
                                it.modelo + " · " +
                                it.sesgo } ?: "",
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
                                        it.puntuacion })),
                        miedoCodicia = state
                            .miedoCodicia?.valor)
                val estado = AlmacenTrading.cargar(ctx)
                val riesgos = Riesgo154.motivos154(
                    estado, def.simbolo, def.categoria,
                    entrada, stop, objetivo)
                AlertasPlan154.guardarFoto154(ctx,
                    AlertasPlan154.fotoDesde154(def.id,
                        resultados, voto.componentes,
                        complemento,
                        reciente?.titulo ?: "",
                        reciente?.ultimaPublicacionEn
                            ?: 0L, riesgos,
                        ia?.let { it.proveedor +
                            " · " + it.modelo + " · " +
                            it.sesgo + " · " +
                            it.puntuacion } ?: ""))
            }
        }
    }
    Etiqueta43("ALERTAS DEL PLAN COMPLETAS", Ambar41, 13)
    Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement =
            Arrangement.spacedBy(6.dp)) {
        Text("LAS TRES ALERTAS DEL PLAN JUNTAS Y " +
            "LAS DEMAS NUEVAS", color = Ambar41,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold)
        Text("DESDE LA SEÑAL SE CREAN JUNTAS STOP, " +
            "OBJETIVO Y CIERRE PLANO A LA HORA " +
            "ELEGIDA, ADEMAS DE HORA DEL DIA, " +
            "CAMPANA DE APERTURA Y PORCENTAJE DESDE " +
            "EL CIERRE ANTERIOR. CADA TIPO CON SU " +
            "INTERRUPTOR. AL SONAR MUESTRAN QUE " +
            "CAMBIO EN EL CONSENSO, LOS VOTOS, LA " +
            "NOTICIA, EL INDICADOR Y EL RIESGO. EL " +
            "CIERRE PLANO AUTOMATICO ES SOLO SOBRE " +
            "POSICIONES EN PAPEL.",
            color = Suave43, fontSize = 12.sp)
        TipoAlerta154.entries.forEach { tipo ->
            Row(verticalAlignment =
                Alignment.CenterVertically) {
                Text(tipo.nombre, color = Crema42,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                Interruptor43(Alertas101.activa(ctx,
                    tipo.idCatalogo)) { v ->
                    Alertas101.guardar(ctx,
                        tipo.idCatalogo, v); refresco++ }
            }
        }
        Text("ACTIVO", color = Crema42, fontSize = 15.sp,
            fontWeight = FontWeight.Bold)
        ACTIVOS.chunked(5).forEach { fila ->
            Row(horizontalArrangement =
                Arrangement.spacedBy(6.dp)) {
                fila.forEach { a ->
                    Chip43(a.simbolo,
                        elegido = a.id == def.id,
                        modifier = Modifier.weight(1f)) {
                        activoId = a.id; refresco++ }
                }
            }
        }
        Text(def.simbolo + " · " +
            def.categoria.etiqueta.uppercase() +
            " · FUENTE DEL PLAN: " + fuentePlan,
            color = Crema42, fontSize = 12.sp,
            fontWeight = FontWeight.Bold)
        if (entrada == null || stop == null ||
            objetivo == null) Text(
            "PRÓXIMAMENTE · SIN PLAN NI SEÑAL CON " +
                "DATO REAL DE " + def.simbolo +
                " AHORA: NO SE CREAN LAS TRES " +
                "ALERTAS INVENTADAS; ESPERA LA " +
                "COTIZACION O GUARDA EL PLAN EN " +
                "SEÑALES", color = Rojo43,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold)
        else Text("PLAN " +
            (if (alcista) "ALCISTA" else "BAJISTA") +
            " · ENTRADA " + entrada + " · STOP " +
            stop + " · OBJETIVO " + objetivo +
            " · CIERRE PLANO " + horaCierreEfectiva +
            " " + zonaCierre,
            color = Suave43, fontSize = 12.sp)
        Row(verticalAlignment =
            Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("SUENA UNA SOLA VEZ Y NO VUELVE",
                    color = Crema42, fontSize = 15.sp,
                    fontWeight = FontWeight.Bold)
                Text("AL SONAR SE DESACTIVA Y QUEDA " +
                    "GUARDADO EN EL TELEFONO AUNQUE " +
                    "CIERRES LA APLICACION",
                    color = Suave43, fontSize = 12.sp)
            }
            Interruptor43(unaSolaVez) {
                unaSolaVez = it }
        }
        Campo154(horaCierre, { horaCierre = it },
            "HORA CIERRE PLANO HH:MM (VACIO = " +
                horaCierreEfectiva + " " + zonaCierre +
                ")")
        Chip43("CREAR LAS TRES ALERTAS DEL PLAN " +
            "JUNTAS · STOP, OBJETIVO Y CIERRE PLANO",
            modifier = Modifier.fillMaxWidth()) {
            mensaje154 = when {
                entrada == null || stop == null ||
                    objetivo == null ->
                    "PRÓXIMAMENTE · SIN PLAN REAL: " +
                        "NO SE CREO NADA INVENTADO"
                Riesgo154.parseHora154(
                    horaCierreEfectiva) == null ->
                    "HORA DE CIERRE PLANO MAL " +
                        "ESCRITA: NO SE CREO NADA"
                else -> {
                    AlertasPlan154
                        .crearTresDelPlan154(ctx, def,
                            alcista, entrada, stop,
                            objetivo,
                            horaCierreEfectiva,
                            zonaCierre, unaSolaVez,
                            fuentePlan)
                    guardarFotoCreacion154()
                    "CREADAS JUNTAS LAS TRES DE " +
                        def.simbolo + ": STOP " +
                        stop + ", OBJETIVO " +
                        objetivo + " Y CIERRE " +
                        "PLANO " + horaCierreEfectiva +
                        " " + zonaCierre +
                        if (unaSolaVez)
                            " · SUENAN UNA SOLA VEZ"
                        else ""
                }
            }
            refresco++ }
        Campo154(horaDia, { horaDia = it },
            "ALERTA POR HORA DEL DIA HH:MM " +
                "AMERICA/MEXICO_CITY")
        Chip43("CREAR ALERTA POR HORA DEL DIA",
            modifier = Modifier.fillMaxWidth()) {
            mensaje154 = if (Riesgo154
                    .parseHora154(horaDia) == null)
                "HORA MAL ESCRITA: NO SE CREO NADA"
            else {
                AlertasPlan154.crearUna154(ctx,
                    AlertaPlan154(
                        id = def.id + "-HORA-" +
                            System.currentTimeMillis(),
                        activoId = def.id,
                        simbolo = def.simbolo,
                        categoria = def.categoria.name,
                        tipo = TipoAlerta154.HORA_DIA,
                        horaTexto = horaDia,
                        zona = "America/Mexico_City",
                        unaSolaVez = unaSolaVez,
                        fuentePlan = fuentePlan))
                guardarFotoCreacion154()
                "CREADA HORA DEL DIA " + horaDia +
                    " CDMX PARA " + def.simbolo
            }
            refresco++ }
        if (def.categoria == Categoria.ACCIONES ||
            def.categoria == Categoria.INDICES)
            Chip43("CREAR CAMPANA DE APERTURA " +
                "09:30 NUEVA YORK",
                modifier = Modifier.fillMaxWidth()) {
                AlertasPlan154.crearUna154(ctx,
                    AlertaPlan154(
                        id = def.id + "-CAMPANA-" +
                            System.currentTimeMillis(),
                        activoId = def.id,
                        simbolo = def.simbolo,
                        categoria = def.categoria.name,
                        tipo = TipoAlerta154
                            .CAMPANA_APERTURA,
                        zona = "America/New_York",
                        unaSolaVez = unaSolaVez,
                        fuentePlan = fuentePlan))
                guardarFotoCreacion154()
                mensaje154 = "CREADA CAMPANA DE " +
                    "APERTURA DE " + def.simbolo +
                    ": SUENA 09:30-09:45 " +
                    "AMERICA/NEW_YORK EN DIA HABIL"
                refresco++ }
        else Text("PRÓXIMAMENTE · CAMPANA DE " +
            "APERTURA SOLO EN BOLSAS CON APERTURA " +
            "REAL: " + def.simbolo + " ES " +
            def.categoria.etiqueta.uppercase() +
            " SIN APERTURA DIARIA DE BOLSA, NO SE " +
            "FINGE UNA CAMPANA", color = Rojo43,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold)
        Campo154(umbralTexto, { umbralTexto = it },
            "PORCENTAJE DESDE CIERRE ANTERIOR %")
        Row(horizontalArrangement =
            Arrangement.spacedBy(7.dp)) {
            Chip43("POR ENCIMA +", elegido = encima,
                modifier = Modifier.weight(1f)) {
                encima = true }
            Chip43("POR DEBAJO -", elegido = !encima,
                modifier = Modifier.weight(1f)) {
                encima = false }
        }
        Chip43("CREAR PORCENTAJE DESDE EL CIERRE " +
            "ANTERIOR", modifier =
            Modifier.fillMaxWidth()) {
            val umbral = umbralTexto.replace(",", ".")
                .toDoubleOrNull()
            mensaje154 = if (umbral == null ||
                    umbral <= 0)
                "PORCENTAJE NO VALIDO: NO SE CREO NADA"
            else {
                AlertasPlan154.crearUna154(ctx,
                    AlertaPlan154(
                        id = def.id + "-PCT-" +
                            System.currentTimeMillis(),
                        activoId = def.id,
                        simbolo = def.simbolo,
                        categoria = def.categoria.name,
                        tipo = TipoAlerta154
                            .PORCENTAJE_CIERRE_ANTERIOR,
                        umbralPct = umbral,
                        direccionEncima = encima,
                        unaSolaVez = unaSolaVez,
                        fuentePlan = fuentePlan))
                guardarFotoCreacion154()
                "CREADO PORCENTAJE " +
                    (if (encima) "+" else "-") +
                    umbral + " % DESDE EL CIERRE " +
                    "ANTERIOR REAL DE " + def.simbolo
            }
            refresco++ }
        Chip43("REVISAR AHORA CON DATOS REALES",
            modifier = Modifier.fillMaxWidth()) {
            mensaje154 = "REVISANDO CON LAS " +
                "COTIZACIONES REALES CARGADAS…"
            alcance.launch {
                val n = withContext(Dispatchers.IO) {
                    AlertasPlan154.ciclo154(ctx,
                        state.quotes.values.toList()) }
                mensaje154 = "REVISION TERMINADA: " +
                    n + " ALERTA(S) DEL PLAN " +
                    "SONARON CON DATOS REALES; SIN " +
                    "DATO REAL NINGUNA SUENA"
                refresco++ } }
        if (mensaje154.isNotBlank()) Text(mensaje154,
            color = Ambar41, fontSize = 12.sp,
            fontWeight = FontWeight.Bold)
        Text("ALERTAS DEL PLAN CREADAS (" +
            alertas.size + ")", color = Crema42,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold)
        if (alertas.isEmpty()) Text(
            "SIN ALERTAS DEL PLAN TODAVIA; CREA LAS " +
                "TRES JUNTAS DESDE LA SEÑAL",
            color = Suave43, fontSize = 12.sp)
        alertas.forEach { alerta ->
            Row(verticalAlignment =
                Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(alerta.resumen154(),
                        color = Crema42, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold)
                    Text("FUENTE: " + alerta.fuentePlan +
                        " · SONO " +
                        alerta.vecesDisparada +
                        " VEZ/VECES" +
                        if (alerta.unaSolaVez &&
                            alerta.vecesDisparada > 0)
                            " · YA SONO UNA VEZ, NO VUELVE"
                        else "",
                        color = Suave43, fontSize = 12.sp)
                    if (alerta.ultimoTexto.isNotBlank())
                        Text(alerta.ultimoTexto,
                            color = Suave43,
                            fontSize = 12.sp)
                }
                Interruptor43(alerta.activa) { v ->
                    AlertasPlan154.guardar154(ctx,
                        AlertasPlan154.cargar154(ctx)
                            .map {
                                if (it.id == alerta.id)
                                    it.copy(activa = v)
                                else it })
                    refresco++ }
            }
            Chip43("ELIMINAR " + alerta.tipo.nombre +
                " " + alerta.simbolo, color = Rojo43,
                modifier = Modifier.fillMaxWidth()) {
                AlertasPlan154.borrar154(ctx, alerta.id)
                refresco++ }
        }
    } }
}
