// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias

import com.dujani.fenxi.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.nucleo.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.zip.GZIPInputStream
import java.util.zip.InflaterInputStream
import java.util.zip.ZipInputStream
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.math.abs

/**
 * Fase 155, punto seis: RESULTADOS OFICIALES DE LA SEC,
 * FORMULARIOS 8-K POR EMPRESA Y RASTREADOR DEL CONGRESO
 * en Noticias, ficha del activo y Ballenas,
 * complementados con la IA y con todos los algoritmos.
 *
 * SEC EDGAR (verificado en vivo el 2026-12-25 con la
 * identificacion dedicada de contacto, sin mostrarla):
 * company_tickers.json (ticker a CIK), submissions por
 * CIK (formularios 8-K con apartados), companyconcept
 * XBRL (ingresos, bruto, operativo, neto y beneficio
 * por accion) y documentos en Archives/edgar/data.
 * Limite SEC: maximo 10 peticiones por segundo; aqui
 * se usa mucho menos (una cada 250 ms como minimo,
 * cache en el telefono y un solo reintento ante
 * 429/503), con User-Agent de nombre y correo de
 * contacto dedicado.
 *
 * La identificacion dedicada NO va en el codigo
 * publico: el codigo solo lee un activo cifrado
 * opcional (assets/edgar155.bin) si existe; sin el,
 * PRÓXIMAMENTE en rojo con el motivo y las pruebas
 * pasan sin el. El activo se inyecta fuera del arbol
 * publico antes de zipalign/firmar, cifrado con clave
 * derivada de paquete mas certificado de firma y
 * ofuscacion. Honesto: la aplicacion debe descifrarlo
 * para enviarlo a la SEC como User-Agent, asi que una
 * copia alterada de la aplicacion podria extraerlo;
 * no es un secreto absoluto.
 *
 * Congreso: indice anual oficial de la House Clerk
 * (disclosures-clerk.house.gov, ZIP con XML de
 * informes PTR) y el PDF publico de cada informe; las
 * filas se parsean del texto real del PDF (fuentes
 * CID con mapa ToUnicode). Atraso de hasta 45 dias
 * declarado en cada fila: contexto, nunca senal al
 * instante ni informacion privilegiada.
 *
 * Atribucion: la idea se inspira en
 * Jakeschincariol/day-trader-skill (licencia MIT,
 * copyright 2026 Jake Schincariol), citado en las
 * licencias de terceros dentro de la aplicacion. El
 * codigo es propio. Sin ejecutor de ordenes reales.
 */

// ---------- 8-K: apartados e importancia declarada ----------

data class Apartado8K155(
    val codigo: String, val nombre: String,
    val importancia: Int, val explicacion: String)

object SecCongreso155 {
    val apartados8K: Map<String, Apartado8K155> = mapOf(
        "2.02" to Apartado8K155("2.02",
            "RESULTADOS DE OPERACIONES Y CONDICION FINANCIERA",
            9, "La empresa publica sus resultados del " +
                "periodo: es el aviso oficial que acompana " +
                "al comunicado de resultados."),
        "5.02" to Apartado8K155("5.02",
            "CAMBIO DE DIRECTIVO O CONSEJERO", 7,
            "Salida, llegada o cambio de sueldo de " +
                "directivos y consejeros: puede mover la " +
                "confianza en la direccion de la empresa."),
        "2.06" to Apartado8K155("2.06",
            "DETERIORO DE ACTIVOS", 8,
            "La empresa reconoce que un activo vale " +
                "menos de lo que decian sus libros y " +
                "registra el deterioro."),
        "3.01" to Apartado8K155("3.01",
            "AVISO DE EXCLUSION DE BOLSA", 9,
            "La bolsa avisa de que la empresa incumple " +
                "una regla de cotizacion y podria dejar " +
                "de cotizar si no lo corrige."),
        "4.02" to Apartado8K155("4.02",
            "CUENTAS ANTERIORES NO FIABLES", 10,
            "La empresa declara que sus estados " +
                "financieros anteriores ya no deben " +
                "creerse y tendra que rehacerlos."),
        "1.03" to Apartado8K155("1.03",
            "BANCARROTA O ADMINISTRACION JUDICIAL", 10,
            "La empresa entra en bancarrota o en " +
                "administracion judicial: el aviso mas " +
                "grave de todos."),
        "1.05" to Apartado8K155("1.05",
            "INCIDENTE CIBERNETICO IMPORTANTE", 8,
            "Incidente de ciberseguridad importante " +
                "declarado a la SEC: alcance y coste aun " +
                "pueden estar por conocerse.")
    )

    fun apartado155(codigo: String): Apartado8K155 =
        apartados8K[codigo.trim()] ?: Apartado8K155(
            codigo.trim(), "OTRO HECHO IMPORTANTE 8-K", 5,
            "Hecho importante declarado a la SEC en el " +
                "apartado " + codigo.trim() + "; su " +
                "importancia concreta se lee en el " +
                "documento oficial enlazado.")

    fun importancia8K155(items: List<String>): Int =
        items.maxOfOrNull { apartado155(it).importancia }
            ?: 5
}

data class Filing8K155(
    val ticker: String, val empresa: String,
    val fecha: String, val items: List<String>,
    val accession: String, val documento: String,
    val enlace: String, val importancia: Int,
    val nuevo: Boolean = false)

data class EmpresaSec155(val ticker: String,
    val cik: String, val nombre: String)

/** company_tickers.json oficial: ticker exacto a CIK. */
fun parseTickersSec155(json: String):
        Map<String, EmpresaSec155> {
    val raiz = JSONObject(json)
    val salida = HashMap<String, EmpresaSec155>()
    val claves = raiz.keys()
    while (claves.hasNext()) {
        val o = raiz.optJSONObject(claves.next())
            ?: continue
        val ticker = o.optString("ticker").uppercase()
        val cik = o.optLong("cik_str", 0L)
        if (ticker.isBlank() || cik <= 0L) continue
        salida[ticker] = EmpresaSec155(ticker,
            cik.toString().padStart(10, '0'),
            o.optString("title"))
    }
    return salida
}

/** submissions/CIK##########.json: 8-K recientes reales. */
fun parseSubmissions8K155(json: String, ticker: String,
        maximo: Int = 3): Pair<String, List<Filing8K155>> {
    val raiz = JSONObject(json)
    val empresa = raiz.optString("name")
    val cikInt = raiz.optString("cik").trimStart('0')
        .ifBlank { "0" }
    val recientes = raiz.optJSONObject("filings")
        ?.optJSONObject("recent")
        ?: return empresa to emptyList()
    val formas = recientes.optJSONArray("form")
        ?: return empresa to emptyList()
    val fechas = recientes.optJSONArray("filingDate")
    val itemsArr = recientes.optJSONArray("items")
    val accesos = recientes.optJSONArray("accessionNumber")
    val documentos = recientes.optJSONArray("primaryDocument")
    val salida = ArrayList<Filing8K155>()
    for (i in 0 until formas.length()) {
        if (formas.optString(i) != "8-K") continue
        val accession = accesos?.optString(i) ?: ""
        val documento = documentos?.optString(i) ?: ""
        if (accession.isBlank()) continue
        val items = (itemsArr?.optString(i) ?: "")
            .split(",").map { it.trim() }
            .filter { it.isNotBlank() }
        val enlace = "https://www.sec.gov/Archives/" +
            "edgar/data/" + cikInt + "/" +
            accession.replace("-", "") + "/" +
            documento.ifBlank {
                accession + "-index.htm" }
        salida += Filing8K155(ticker.uppercase(), empresa,
            fechas?.optString(i) ?: "", items, accession,
            documento, enlace,
            SecCongreso155.importancia8K155(items))
        if (salida.size >= maximo) break
    }
    return empresa to salida
}

// ---------- XBRL oficial trimestre a trimestre ----------

data class PuntoXbrl155(
    val inicio: String, val fin: String, val valor: Double,
    val forma: String, val anioFiscal: Int,
    val periodoFiscal: String, val accession: String,
    val presentado: String)

fun diasEntre155(desde: String, hasta: String): Long {
    val f = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    f.timeZone = TimeZone.getTimeZone("UTC")
    val a = runCatching { f.parse(desde)!!.time }
        .getOrNull() ?: return -1L
    val b = runCatching { f.parse(hasta)!!.time }
        .getOrNull() ?: return -1L
    return (b - a) / 86_400_000L
}

/** companyconcept XBRL: puntos reales de un concepto. */
fun parseConceptoXbrl155(json: String):
        List<PuntoXbrl155> {
    val unidades = JSONObject(json).optJSONObject("units")
        ?: return emptyList()
    val salida = ArrayList<PuntoXbrl155>()
    val claves = unidades.keys()
    while (claves.hasNext()) {
        val arr = unidades.optJSONArray(claves.next())
            ?: continue
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (!o.has("val") || o.isNull("val")) continue
            salida += PuntoXbrl155(
                o.optString("start"), o.optString("end"),
                o.optDouble("val"), o.optString("form"),
                o.optInt("fy"), o.optString("fp"),
                o.optString("accn"), o.optString("filed"))
        }
    }
    return salida
}

/**
 * Trimestres reales: duracion de unos tres meses en
 * 10-Q o 10-K, un punto por fecha de fin (el ultimo
 * presentado si la empresa rehizo cuentas), ordenados.
 */
fun trimestresXbrl155(puntos: List<PuntoXbrl155>):
        List<PuntoXbrl155> {
    val porFin = LinkedHashMap<String, PuntoXbrl155>()
    puntos.filter { p ->
        p.forma in setOf("10-Q", "10-K") &&
            p.inicio.isNotBlank() && p.fin.isNotBlank() &&
            diasEntre155(p.inicio, p.fin) in 60..120
    }.sortedBy { it.presentado }.forEach { p ->
        porFin[p.fin] = p }
    return porFin.values.sortedBy { it.fin }
}

data class FilaTrimestre155(
    val fin: String, val periodoFiscal: String,
    val ingresos: Double?, val margenBruto: Double?,
    val margenOperativo: Double?, val margenNeto: Double?,
    val eps: Double?, val ingresosYoY: Double?,
    val epsYoY: Double?, val accession: String)

data class ResumenXbrl155(
    val filas: List<FilaTrimestre155>,
    val ingresosLtm: Double?, val netoLtm: Double?,
    val epsLtm: Double?, val enlaceComunicado: String?)

private fun buscarMismoFin155(
    puntos: List<PuntoXbrl155>, fin: String): Double? =
    puntos.firstOrNull { it.fin == fin }?.valor

private fun variacionYoY155(
    trimestres: List<PuntoXbrl155>,
    actual: PuntoXbrl155): Double? {
    val anterior = trimestres.filter { p ->
        diasEntre155(p.fin, actual.fin) in 330..400
    }.maxByOrNull { it.fin } ?: return null
    if (anterior.valor == 0.0) return null
    return (actual.valor - anterior.valor) /
        abs(anterior.valor) * 100.0
}

/**
 * Ingresos, margenes bruto/operativo/neto y beneficio
 * por accion trimestre a trimestre, contra el mismo
 * trimestre del ano anterior y ultimos doce meses
 * (suma de los cuatro ultimos trimestres reales; sin
 * cuatro trimestres, SIN DATO, no se inventa).
 */
fun resumenXbrl155(cik: String,
        ingresos: List<PuntoXbrl155>,
        bruto: List<PuntoXbrl155>,
        operativo: List<PuntoXbrl155>,
        neto: List<PuntoXbrl155>,
        eps: List<PuntoXbrl155>): ResumenXbrl155 {
    val ingT = trimestresXbrl155(ingresos)
    val brutoT = trimestresXbrl155(bruto)
    val operT = trimestresXbrl155(operativo)
    val netoT = trimestresXbrl155(neto)
    val epsT = trimestresXbrl155(eps)
    val filas = ingT.takeLast(5).map { ing ->
        fun margen(puntos: List<PuntoXbrl155>): Double? {
            val v = buscarMismoFin155(puntos, ing.fin)
                ?: return null
            if (ing.valor == 0.0) return null
            return v / ing.valor * 100.0
        }
        val epsActual = epsT.firstOrNull { it.fin == ing.fin }
        FilaTrimestre155(
            fin = ing.fin,
            periodoFiscal = ing.periodoFiscal +
                " " + ing.anioFiscal,
            ingresos = ing.valor,
            margenBruto = margen(brutoT),
            margenOperativo = margen(operT),
            margenNeto = margen(netoT),
            eps = epsActual?.valor,
            ingresosYoY = variacionYoY155(ingT, ing),
            epsYoY = epsActual?.let {
                variacionYoY155(epsT, it) },
            accession = ing.accession)
    }.reversed()
    fun ltm(puntos: List<PuntoXbrl155>): Double? {
        val ultimos = puntos.takeLast(4)
        if (ultimos.size < 4) return null
        // Cuatro trimestres seguidos de verdad: del
        // primero al ultimo no mas de unos 400 dias.
        if (diasEntre155(ultimos.first().fin,
                ultimos.last().fin) > 400) return null
        return ultimos.sumOf { it.valor }
    }
    val ultimo = ingT.lastOrNull()
    val enlace = ultimo?.takeIf {
        it.accession.isNotBlank() }?.let {
        "https://www.sec.gov/Archives/edgar/data/" +
            cik.trimStart('0').ifBlank { "0" } + "/" +
            it.accession.replace("-", "") + "/" +
            it.accession + "-index.htm" }
    return ResumenXbrl155(filas, ltm(ingT), ltm(netoT),
        ltm(epsT), enlace)
}

val conceptosIngresos155 = listOf(
    "RevenueFromContractWithCustomerExcludingAssessedTax",
    "Revenues", "SalesRevenueNet",
    "RevenueFromContractWithCustomerIncludingAssessedTax")
val conceptosBruto155 = listOf("GrossProfit")
val conceptosOperativo155 = listOf("OperatingIncomeLoss")
val conceptosNeto155 = listOf("NetIncomeLoss", "ProfitLoss")
val conceptosEps155 = listOf(
    "EarningsPerShareDiluted", "EarningsPerShareBasic")

/**
 * El concepto bueno es el que trae el trimestre mas
 * reciente (una empresa puede cambiar de concepto con
 * los anos y el viejo queda congelado).
 */
fun elegirConcepto155(
        candidatos: List<List<PuntoXbrl155>>):
        List<PuntoXbrl155> =
    candidatos.maxByOrNull { puntos ->
        trimestresXbrl155(puntos).lastOrNull()?.fin ?: ""
    } ?: emptyList()

// ---------- Movimiento fuerte y titular Yahoo ----------

/** MOVING: movimiento fuerte desde el cierre anterior. */
fun movimientoFuerte155(precio: Double?,
        cierreAnterior: Double?,
        umbralPct: Double = 3.0): Double? {
    if (precio == null || cierreAnterior == null ||
        cierreAnterior <= 0.0) return null
    val pct = (precio - cierreAnterior) /
        cierreAnterior * 100.0
    return if (abs(pct) >= umbralPct) pct else null
}

data class TitularYahoo155(val titulo: String,
    val enlace: String, val publicado: String)

/**
 * Titular Yahoo atado al ticker exacto: el RSS por
 * simbolo de Yahoo Finance (s=TICKER), fuente
 * declarada. Sin titular, null y se declara.
 */
fun parseTitularYahoo155(rss: String):
        TitularYahoo155? {
    val item = Regex("<item>(.*?)</item>",
        RegexOption.DOT_MATCHES_ALL)
        .find(rss)?.groupValues?.get(1) ?: return null
    fun campo(nombre: String): String =
        Regex("<$nombre>(.*?)</$nombre>",
            RegexOption.DOT_MATCHES_ALL)
            .find(item)?.groupValues?.get(1)
            ?.replace("<![CDATA[", "")?.replace("]]>", "")
            ?.replace("&amp;", "&")?.replace("&quot;", "\"")
            ?.replace("&#39;", "'")?.trim() ?: ""
    val titulo = campo("title")
    if (titulo.isBlank()) return null
    return TitularYahoo155(titulo, campo("link"),
        campo("pubDate"))
}

// ---------- Rastreador del Congreso (House Clerk) ----------

data class InformePtr155(
    val docId: String, val nombre: String,
    val distrito: String, val fechaPresentacion: String,
    val anio: Int, val enlacePdf: String)

data class FilaPtr155(
    val quien: String, val titular: String,
    val activo: String, val ticker: String,
    val tipoActivo: String, val compraVenta: String,
    val opciones: String, val strike: String,
    val vencimiento: String, val fechaOperacion: String,
    val fechaNotificacion: String, val rangoImporte: String,
    val diasAtraso: Int?, val docId: String,
    val enlacePdf: String, val fechaPresentacion: String)

/**
 * Indice anual oficial de la House Clerk: solo
 * informes PTR (FilingType P), con su PDF publico.
 */
fun parseIndiceHouse155(xml: String, anio: Int):
        List<InformePtr155> {
    val salida = ArrayList<InformePtr155>()
    Regex("<Member>(.*?)</Member>",
        RegexOption.DOT_MATCHES_ALL)
        .findAll(xml).forEach { m ->
            val cuerpo = m.groupValues[1]
            fun campo(nombre: String): String =
                Regex("<$nombre>(.*?)</$nombre>",
                    RegexOption.DOT_MATCHES_ALL)
                    .find(cuerpo)?.groupValues?.get(1)
                    ?.trim() ?: ""
            if (campo("FilingType") != "P") return@forEach
            val docId = campo("DocID")
            if (docId.isBlank()) return@forEach
            val nombre = listOf(campo("Prefix"),
                campo("First"), campo("Last"),
                campo("Suffix"))
                .filter { it.isNotBlank() }
                .joinToString(" ")
            salida += InformePtr155(docId, nombre,
                campo("StateDst"), campo("FilingDate"),
                anio,
                "https://disclosures-clerk.house.gov/" +
                    "public_disc/ptr-pdfs/" + anio + "/" +
                    docId + ".pdf")
        }
    return salida
}

fun fechaUsa155(texto: String): Long? {
    val f = SimpleDateFormat("MM/dd/yyyy", Locale.US)
    f.timeZone = TimeZone.getTimeZone("UTC")
    return runCatching { f.parse(texto.trim())!!.time }
        .getOrNull()
}

fun diasAtraso155(fechaOperacion: String,
        fechaNotificacion: String): Int? {
    val a = fechaUsa155(fechaOperacion) ?: return null
    val b = fechaUsa155(fechaNotificacion) ?: return null
    return ((b - a) / 86_400_000L).toInt()
}

/**
 * Texto real de un PDF PTR de la House Clerk: fuentes
 * CID Type0 con mapa ToUnicode (bfchar y bfrange),
 * fragmentos BT/Tm/Tj agrupados por linea (misma Y,
 * ordenados por X). Sin texto extraible, lista vacia
 * y se declara; nunca se inventan filas.
 */
fun extraerTextoPdf155(pdf: ByteArray): List<String> {
    val texto = String(pdf, Charsets.ISO_8859_1)
    val objetos = HashMap<Int, String>()
    Regex("(\\d+) 0 obj(.*?)endobj",
        RegexOption.DOT_MATCHES_ALL)
        .findAll(texto).forEach { m ->
            objetos[m.groupValues[1].toInt()] =
                m.groupValues[2] }
    fun flujo(objeto: String): String? {
        val m = Regex("stream\r?\n(.*?)endstream",
            RegexOption.DOT_MATCHES_ALL)
            .find(objeto) ?: return null
        val crudo = m.groupValues[1]
            .toByteArray(Charsets.ISO_8859_1)
        return runCatching {
            InflaterInputStream(
                ByteArrayInputStream(crudo))
                .readBytes().toString(Charsets.ISO_8859_1)
        }.getOrNull()
    }
    // Fuente (objeto) a mapa ToUnicode.
    val mapaFuente = HashMap<Int, Map<Int, String>>()
    objetos.forEach { (numero, objeto) ->
        val tu = Regex("/ToUnicode\\s+(\\d+) 0 R")
            .find(objeto) ?: return@forEach
        val destino = objetos[tu.groupValues[1].toInt()]
            ?: return@forEach
        val cmap = flujo(destino) ?: return@forEach
        val mapa = HashMap<Int, String>()
        Regex("beginbfchar(.*?)endbfchar",
            RegexOption.DOT_MATCHES_ALL)
            .findAll(cmap).forEach { seccion ->
                Regex("<([0-9A-Fa-f]{4})>\\s*" +
                    "<([0-9A-Fa-f]+)>")
                    .findAll(seccion.groupValues[1])
                    .forEach { par ->
                        val valor =
                            par.groupValues[2].toInt(16)
                        if (valor != 0) mapa[
                            par.groupValues[1].toInt(16)] =
                            valor.toChar().toString() } }
        Regex("beginbfrange(.*?)endbfrange",
            RegexOption.DOT_MATCHES_ALL)
            .findAll(cmap).forEach { seccion ->
                Regex("<([0-9A-Fa-f]{4})>\\s*" +
                    "<([0-9A-Fa-f]{4})>\\s*" +
                    "<([0-9A-Fa-f]{4})>")
                    .findAll(seccion.groupValues[1])
                    .forEach { rango ->
                        val desde =
                            rango.groupValues[1].toInt(16)
                        val hasta =
                            rango.groupValues[2].toInt(16)
                        val base =
                            rango.groupValues[3].toInt(16)
                        for (i in 0..(hasta - desde))
                            mapa[desde + i] =
                                (base + i).toChar()
                                    .toString() } }
        mapaFuente[numero] = mapa
    }
    // Nombre de recurso /F5, /F6... a su mapa.
    val recursoMapa = HashMap<String, Map<Int, String>>()
    objetos.values.forEach { objeto ->
        Regex("/(F\\d+)\\s+(\\d+) 0 R")
            .findAll(objeto).forEach { m ->
                mapaFuente[m.groupValues[2].toInt()]
                    ?.let { recursoMapa[m.groupValues[1]] =
                        it } }
    }
    if (recursoMapa.isEmpty()) return emptyList()
    val lineas = ArrayList<String>()
    objetos.keys.sorted().forEach { numero ->
        val contenido = flujo(objetos[numero] ?: "")
            ?: return@forEach
        if (!contenido.contains(" Tj")) return@forEach
        data class Fragmento(val y: Double, val x: Double,
            val texto: String)
        val fragmentos = ArrayList<Fragmento>()
        Regex("BT(.*?)ET", RegexOption.DOT_MATCHES_ALL)
            .findAll(contenido).forEach { bt ->
                val cuerpo = bt.groupValues[1]
                val fuente = Regex(
                    "/(F\\d+)\\s+[\\d.]+\\s+Tf")
                    .find(cuerpo)?.groupValues?.get(1)
                    ?: return@forEach
                val tm = Regex(
                    "1 0 0 -1 ([\\d.]+) ([\\d.]+) Tm")
                    .find(cuerpo) ?: return@forEach
                val mapa = recursoMapa[fuente]
                    ?: return@forEach
                val sb = StringBuilder()
                Regex("<([0-9A-Fa-f]+)>\\s*Tj")
                    .findAll(cuerpo).forEach { hex ->
                        val h = hex.groupValues[1]
                        var i = 0
                        while (i + 4 <= h.length) {
                            val codigo = h.substring(i, i + 4)
                                .toIntOrNull(16)
                            if (codigo != null)
                                sb.append(mapa[codigo] ?: "")
                            i += 4 } }
                val t = sb.toString()
                if (t.isNotBlank()) fragmentos += Fragmento(
                    tm.groupValues[2].toDouble(),
                    tm.groupValues[1].toDouble(), t)
            }
        fragmentos.sortWith(compareBy({ it.y }, { it.x }))
        var yActual: Double? = null
        var fila = ArrayList<Fragmento>()
        fun cerrar() {
            if (fila.isNotEmpty()) lineas += fila
                .sortedBy { it.x }
                .joinToString(" | ") { it.texto }
            fila = ArrayList() }
        fragmentos.forEach { f ->
            val y = yActual
            if (y == null || abs(f.y - y) > 3.0) {
                cerrar(); yActual = f.y }
            fila += f }
        cerrar()
    }
    return lineas
}

/**
 * Filas reales de un informe PTR desde su texto: quien
 * opero, titular (owner), activo, ticker, compra o
 * venta, opciones con strike y vencimiento, fecha de
 * la operacion, rango de importe tal como se declara
 * y dias que tardo en declararlo.
 */
fun parseFilasPtr155(lineas: List<String>,
        informe: InformePtr155): List<FilaPtr155> {
    val salida = ArrayList<FilaPtr155>()
    val fechaRegex = Regex("\\d{2}/\\d{2}/\\d{4}")
    var i = 0
    while (i < lineas.size) {
        val linea = lineas[i]
        val fechas = fechaRegex.findAll(linea)
            .map { it.value }.toList()
        // Fila de operacion: dos fechas (operacion y
        // notificacion) y tipo P/S/E en su columna.
        val tipo = Regex("\\|\\s*(P|S|E)(\\s*\\(partial\\))?" +
            "\\s*\\|").find(linea)
        if (fechas.size < 2 || tipo == null) { i++; continue }
        val partes = linea.split("|").map { it.trim() }
        val indiceTipo = partes.indexOfFirst {
            it == "P" || it == "S" || it == "E" ||
                it.startsWith("S (partial)") ||
                it.startsWith("P (partial)") }
        var titular = ""
        var activo = ""
        if (indiceTipo > 0) {
            val antes = partes.subList(0, indiceTipo)
                .filter { it.isNotBlank() }
            // Titular corto (JT, SP, DC...) si viene.
            if (antes.size >= 2 &&
                antes.first().length <= 3 &&
                antes.first().all { it.isUpperCase() }) {
                titular = antes.first()
                activo = antes.drop(1).joinToString(" ")
            } else activo = antes.joinToString(" ")
        }
        var rango = partes.lastOrNull {
            it.contains("$") } ?: ""
        var tipoActivo = ""
        // Continuacion: ticker/tipo y resto del rango
        // pueden bajar a la linea siguiente.
        var j = i + 1
        var opciones = ""
        var strike = ""
        var vencimiento = ""
        while (j < lineas.size && j <= i + 6) {
            val sig = lineas[j]
            val fechasSig = fechaRegex.findAll(sig)
                .map { it.value }.toList()
            // Fase 156: la fila siguiente tambien corta
            // la continuacion si es parcial (S (partial))
            // o trae dos fechas: antes no cortaba y su
            // activo, fechas e importe se pegaban a la
            // fila anterior (capturas de Dujani).
            val tipoSig = Regex(
                "\\|\\s*(P|S|E)(\\s*\\(partial\\))?" +
                    "\\s*\\|").containsMatchIn(sig)
            if (fechasSig.size >= 2 &&
                (tipoSig || sig.contains("|"))) break
            if (sig.startsWith("D:") ||
                sig.contains("options", true) ||
                sig.contains("Strike", true)) {
                val detalle = sig.substringAfter("|")
                    .trim().ifBlank { sig }
                if (detalle.contains("option", true))
                    opciones = detalle
                strike = Regex(
                    "[Ss]trike price\\s*\\$?([\\d,.]+)")
                    .find(sig)?.groupValues?.get(1)
                    ?.let { "$" + it } ?: strike
                vencimiento = Regex(
                    "[Ee]xpires?\\s*(\\d{1,2}/\\d{1,2}/\\d{4})")
                    .find(sig)?.groupValues?.get(1)
                    ?: vencimiento
            } else if (!sig.startsWith("F S") &&
                !sig.startsWith("S O") &&
                !sig.startsWith("C:") &&
                !sig.startsWith("ID |") &&
                !sig.startsWith("Type |")) {
                val limpio = sig.replace("|", " ")
                    .replace(Regex("\\s+"), " ").trim()
                val restoRango = Regex(
                    "\\$[\\d,]+").find(limpio)?.value
                if (rango.endsWith("-") &&
                    restoRango != null) {
                    rango = rango + " " + restoRango
                }
                // Fase 156: solo baja el ticker/tipo de
                // ESTA fila; una linea con fechas o con
                // importe es de otra operacion y no se
                // pega al activo.
                if ((limpio.contains("(") ||
                    limpio.contains("[")) &&
                    fechasSig.isEmpty()) {
                    // El resto del rango de ESTA fila
                    // ("Stock (MSFT) [ST] $100,000") no
                    // entra al activo; solo su nombre,
                    // ticker y tipo.
                    val sinImporte = limpio
                        .replace(Regex(
                            "\\$[\\d,]+"), " ")
                        .replace(Regex("\\s+"), " ")
                        .trim()
                    activo = (activo + " " + sinImporte)
                        .replace(Regex("\\s+"), " ").trim()
                }
            }
            j++
        }
        val ticker = Regex("\\(([A-Z][A-Z0-9.]{0,9})\\)")
            .find(activo)?.groupValues?.get(1) ?: ""
        tipoActivo = Regex("\\[([A-Z]{2})\\]")
            .find(activo)?.groupValues?.get(1) ?: ""
        if (tipoActivo == "OP" && opciones.isBlank())
            opciones = "Opciones declaradas [OP] sin " +
                "detalle legible en el informe"
        val compraVenta = when (tipo.groupValues[1]) {
            "P" -> "COMPRA"
            "S" -> "VENTA"
            else -> "INTERCAMBIO"
        } + if (linea.contains("(partial)", true))
            " PARCIAL" else ""
        salida += FilaPtr155(
            quien = informe.nombre,
            titular = titular.ifBlank { "SIN TITULAR " +
                "DECLARADO (EL PROPIO MIEMBRO)" },
            activo = limpiarActivo156(activo),
            ticker = ticker, tipoActivo = tipoActivo,
            compraVenta = compraVenta,
            opciones = opciones, strike = strike,
            vencimiento = vencimiento,
            fechaOperacion = fechas[0],
            fechaNotificacion = fechas[1],
            rangoImporte = rango.ifBlank { "SIN DATO" },
            diasAtraso = diasAtraso155(fechas[0], fechas[1]),
            docId = informe.docId,
            enlacePdf = informe.enlacePdf,
            fechaPresentacion = informe.fechaPresentacion)
        i++
    }
    return salida
}

/** Aviso una vez por informe nuevo que toca un seguido. */
fun informesNuevosQueTocan155(
        informes: List<InformePtr155>,
        filasPorInforme: Map<String, List<FilaPtr155>>,
        tickersSeguidos: Set<String>,
        yaAvisados: Set<String>): List<InformePtr155> =
    informes.filter { informe ->
        informe.docId !in yaAvisados &&
            (filasPorInforme[informe.docId] ?: emptyList())
                .any { it.ticker in tickersSeguidos } }

// ---------- Identificacion dedicada cifrada opcional ----------

/**
 * Clave derivada de paquete mas certificado de firma.
 * El script de inyeccion fuera del arbol publico usa
 * la misma derivacion; sin activo inyectado no hay
 * identificacion y se declara PRÓXIMAMENTE.
 */
fun claveEdgar155(paquete: String,
        certificadoSha256: String): ByteArray =
    MessageDigest.getInstance("SHA-256").digest(
        ("FENXI155|" + paquete + "|" +
            certificadoSha256.lowercase())
            .toByteArray(Charsets.UTF_8))

fun descifrarEdgar155(datos: ByteArray, paquete: String,
        certificadoSha256: String): String? {
    // Formato: "F155" + IV 12 + AES-GCM(ofuscado).
    if (datos.size < 4 + 12 + 16) return null
    if (String(datos, 0, 4, Charsets.US_ASCII) != "F155")
        return null
    val clave = claveEdgar155(paquete, certificadoSha256)
    val iv = datos.copyOfRange(4, 16)
    val cifrado = datos.copyOfRange(16, datos.size)
    val plano = runCatching {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE,
            SecretKeySpec(clave, "AES"),
            GCMParameterSpec(128, iv))
        cipher.doFinal(cifrado)
    }.getOrNull() ?: return null
    // Ofuscacion previa al cifrado: XOR con la clave.
    val correo = String(ByteArray(plano.size) { i ->
        (plano[i].toInt() xor
            clave[i % clave.size].toInt()).toByte() },
        Charsets.UTF_8).trim()
    return correo.takeIf {
        it.contains("@") && !it.contains(" ") &&
            it.length in 5..120 }
}

fun certificadoSha256155(ctx: Context): String =
    runCatching {
        val info = ctx.packageManager.getPackageInfo(
            ctx.packageName,
            PackageManager.GET_SIGNING_CERTIFICATES)
        val firma = info.signingInfo
            ?.apkContentsSigners?.firstOrNull()
            ?: return@runCatching ""
        MessageDigest.getInstance("SHA-256")
            .digest(firma.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }.getOrDefault("")

/** User-Agent dedicado o null si no va inyectado. */
fun userAgentEdgar155(ctx: Context): String? {
    val datos = runCatching {
        ctx.assets.open("edgar155.bin").readBytes()
    }.getOrNull() ?: return null
    val correo = descifrarEdgar155(datos, ctx.packageName,
        certificadoSha256155(ctx)) ?: return null
    return "FENXI " + correo
}

// ---------- Red con cache y limites SEC ----------

object RedSec155 {
    private var ultimaPeticionSec = 0L

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences("sec155",
            Context.MODE_PRIVATE)

    fun cacheLeer(ctx: Context, clave: String,
            ttlMs: Long): String? {
        val p = prefs(ctx)
        val en = p.getLong(clave + "-en", 0L)
        if (System.currentTimeMillis() - en > ttlMs)
            return null
        return p.getString(clave, null)
    }

    fun cacheGuardar(ctx: Context, clave: String,
            texto: String) {
        if (texto.length > 1_500_000) return
        prefs(ctx).edit().putString(clave, texto)
            .putLong(clave + "-en",
                System.currentTimeMillis()).apply()
    }

    fun vistos(ctx: Context, clave: String): Set<String> =
        prefs(ctx).getStringSet(clave, emptySet())
            ?: emptySet()

    fun marcarVistos(ctx: Context, clave: String,
            nuevos: Set<String>) {
        prefs(ctx).edit().putStringSet(clave,
            vistos(ctx, clave) + nuevos).apply()
    }

    fun bandera(ctx: Context, clave: String): Boolean =
        prefs(ctx).getBoolean(clave, false)

    fun ponerBandera(ctx: Context, clave: String) {
        prefs(ctx).edit().putBoolean(clave, true).apply()
    }

    private fun leerRespuesta(con: HttpURLConnection):
            ByteArray {
        val codigo = con.responseCode
        val crudo = if (codigo in 200..299) con.inputStream
            else con.errorStream
            ?: throw IllegalStateException("HTTP $codigo")
        val flujo = if (con.contentEncoding
                ?.contains("gzip", true) == true)
            GZIPInputStream(crudo) else crudo
        val salida = ByteArrayOutputStream()
        val bufer = ByteArray(16384)
        while (salida.size() < 8_000_000) {
            val leidos = flujo.read(bufer)
            if (leidos < 0) break
            salida.write(bufer, 0, leidos)
        }
        if (codigo !in 200..299)
            throw IllegalStateException("HTTP $codigo")
        return salida.toByteArray()
    }

    /**
     * GET a la SEC respetando su limite (maximo 10 por
     * segundo; aqui una cada 250 ms como minimo, mucho
     * menos), con un solo reintento ante 429/503.
     */
    @Synchronized
    fun getSec(url: String, userAgent: String): String {
        var intento = 0
        while (true) {
            val espera = 250L - (System.currentTimeMillis() -
                ultimaPeticionSec)
            if (espera > 0) Thread.sleep(espera)
            ultimaPeticionSec = System.currentTimeMillis()
            val con = URL(url).openConnection()
                as HttpURLConnection
            con.connectTimeout = 8000
            con.readTimeout = 15000
            con.setRequestProperty("User-Agent", userAgent)
            con.setRequestProperty("Accept",
                "application/json")
            con.setRequestProperty("Accept-Encoding", "gzip")
            try {
                return leerRespuesta(con)
                    .toString(Charsets.UTF_8)
            } catch (e: Exception) {
                val mensaje = e.message ?: ""
                if (intento == 0 &&
                    (mensaje.contains("429") ||
                        mensaje.contains("503"))) {
                    intento++
                    Thread.sleep(2000)
                    continue
                }
                throw e
            } finally { con.disconnect() }
        }
    }

    fun getPublico(url: String): ByteArray {
        val con = URL(url).openConnection()
            as HttpURLConnection
        con.connectTimeout = 8000
        con.readTimeout = 20000
        con.setRequestProperty("User-Agent",
            "FENXI/1.5.9 (Android; github.com/Dujani/FENXI)")
        con.setRequestProperty("Accept-Encoding", "gzip")
        try {
            return leerRespuesta(con)
        } finally { con.disconnect() }
    }
}

// ---------- Cargadores con resultado honesto ----------

data class ResultadoNoticiasSec155(
    val filings: List<Filing8K155>,
    val titulares: Map<String, TitularYahoo155?>,
    val noReportan: List<String>,
    val errores: List<String>,
    val sinIdentificacion: Boolean)

fun empresasSeguidas155(state: UiState): List<AssetDef> =
    activos43(state).filter {
        it.categoria == Categoria.ACCIONES &&
            it.simbolo.matches(
                Regex("[A-Z][A-Z0-9.]{0,9}")) }
        .distinctBy { it.simbolo }.take(8)

fun cargarNoticiasSec155(ctx: Context,
        state: UiState): ResultadoNoticiasSec155 {
    val seguidas = empresasSeguidas155(state)
    val titulares = HashMap<String, TitularYahoo155?>()
    // Titular Yahoo por ticker exacto, con o sin SEC.
    seguidas.forEach { def ->
        val clave = "yahoo-" + def.simbolo
        val rss = RedSec155.cacheLeer(ctx, clave,
            30 * 60_000L) ?: runCatching {
            RedSec155.getPublico(
                "https://feeds.finance.yahoo.com/rss/2.0/" +
                    "headline?s=" + def.simbolo +
                    "&region=US&lang=en-US")
                .toString(Charsets.UTF_8).also {
                    RedSec155.cacheGuardar(ctx, clave, it) }
        }.getOrNull()
        titulares[def.simbolo] = rss?.let {
            runCatching { parseTitularYahoo155(it) }
                .getOrNull() }
    }
    val ua = userAgentEdgar155(ctx)
        ?: return ResultadoNoticiasSec155(emptyList(),
            titulares, emptyList(), emptyList(), true)
    val errores = ArrayList<String>()
    val noReportan = ArrayList<String>()
    val tickersJson = RedSec155.cacheLeer(ctx, "tickers",
        7 * 24 * 3600_000L) ?: runCatching {
        RedSec155.getSec(
            "https://www.sec.gov/files/company_tickers.json",
            ua).also {
            RedSec155.cacheGuardar(ctx, "tickers", it) }
    }.getOrElse {
        errores += "SEC EDGAR company_tickers.json: " +
            (it.message ?: "sin respuesta")
        return ResultadoNoticiasSec155(emptyList(),
            titulares, noReportan, errores, false) }
    val mapa = runCatching {
        parseTickersSec155(tickersJson) }
        .getOrElse {
            errores += "SEC EDGAR tickers no legible: " +
                (it.message ?: "")
            return ResultadoNoticiasSec155(emptyList(),
                titulares, noReportan, errores, false) }
    val vistosAntes = RedSec155.vistos(ctx, "vistos-8k")
    val filings = ArrayList<Filing8K155>()
    seguidas.forEach { def ->
        val empresa = mapa[def.simbolo]
        if (empresa == null) {
            noReportan += def.simbolo
            return@forEach }
        val clave = "sub-" + empresa.cik
        val json = RedSec155.cacheLeer(ctx, clave,
            6 * 3600_000L) ?: runCatching {
            RedSec155.getSec(
                "https://data.sec.gov/submissions/CIK" +
                    empresa.cik + ".json", ua).also {
                RedSec155.cacheGuardar(ctx, clave, it) }
        }.getOrElse {
            errores += "SEC EDGAR " + def.simbolo + ": " +
                (it.message ?: "sin respuesta")
            null }
        if (json != null) runCatching {
            parseSubmissions8K155(json, def.simbolo, 3)
                .second
        }.onSuccess { lista ->
            filings += lista.map {
                it.copy(nuevo =
                    it.accession !in vistosAntes) }
        }.onFailure {
            errores += "SEC EDGAR " + def.simbolo +
                " no legible: " + (it.message ?: "") }
    }
    // Sin repetir lo ya visto: queda marcado en el
    // telefono y la proxima vez ya no sale como nuevo.
    RedSec155.marcarVistos(ctx, "vistos-8k",
        filings.map { it.accession }.toSet())
    val ordenados = filings.distinctBy { it.accession }
        .sortedWith(compareByDescending<Filing8K155> {
            it.fecha }.thenByDescending { it.importancia })
        .take(12)
    return ResultadoNoticiasSec155(ordenados, titulares,
        noReportan, errores, false)
}

data class ResultadoFichaSec155(
    val empresa: String?, val cik: String?,
    val resumen: ResumenXbrl155?, val error: String?,
    val sinIdentificacion: Boolean, val noReporta: Boolean)

fun cargarFichaSec155(ctx: Context,
        def: AssetDef): ResultadoFichaSec155 {
    if (def.categoria != Categoria.ACCIONES)
        return ResultadoFichaSec155(null, null, null,
            null, false, true)
    val ua = userAgentEdgar155(ctx)
        ?: return ResultadoFichaSec155(null, null, null,
            null, true, false)
    return runCatching {
        val tickersJson = RedSec155.cacheLeer(ctx,
            "tickers", 7 * 24 * 3600_000L)
            ?: RedSec155.getSec(
                "https://www.sec.gov/files/" +
                    "company_tickers.json", ua).also {
                RedSec155.cacheGuardar(ctx, "tickers", it) }
        val empresa = parseTickersSec155(tickersJson)[
            def.simbolo.uppercase()]
            ?: return ResultadoFichaSec155(null, null,
                null, null, false, true)
        fun conceptos(nombres: List<String>):
                List<PuntoXbrl155> {
            val candidatos =
                ArrayList<List<PuntoXbrl155>>()
            nombres.forEach { nombre ->
                val clave = "xbrl-" + empresa.cik + "-" +
                    nombre
                val json = RedSec155.cacheLeer(ctx, clave,
                    24 * 3600_000L) ?: runCatching {
                    RedSec155.getSec(
                        "https://data.sec.gov/api/xbrl/" +
                            "companyconcept/CIK" +
                            empresa.cik + "/us-gaap/" +
                            nombre + ".json", ua).also {
                        RedSec155.cacheGuardar(ctx, clave,
                            it) }
                }.getOrNull()
                if (json != null) runCatching {
                    parseConceptoXbrl155(json)
                }.onSuccess { candidatos += it }
            }
            return elegirConcepto155(candidatos)
        }
        val resumen = resumenXbrl155(empresa.cik,
            conceptos(conceptosIngresos155),
            conceptos(conceptosBruto155),
            conceptos(conceptosOperativo155),
            conceptos(conceptosNeto155),
            conceptos(conceptosEps155))
        ResultadoFichaSec155(empresa.nombre, empresa.cik,
            resumen, null, false, false)
    }.getOrElse {
        ResultadoFichaSec155(null, null, null,
            "SEC EDGAR " + def.simbolo + ": " +
                (it.message ?: "sin respuesta"),
            false, false) }
}

data class ResultadoCongreso155(
    val filas: List<FilaPtr155>,
    val errores: List<String>,
    val avisadosAhora: Int, val informesLeidos: Int)

fun cargarCongreso155(ctx: Context,
        state: UiState): ResultadoCongreso155 {
    val errores = ArrayList<String>()
    val tickersSeguidos = empresasSeguidas155(state)
        .map { it.simbolo }.toSet()
    val anioActual = Calendar.getInstance()
        .get(Calendar.YEAR)
    var informes = emptyList<InformePtr155>()
    for (anio in listOf(anioActual, anioActual - 1)) {
        val clave = "house-indice-" + anio
        val xml = RedSec155.cacheLeer(ctx, clave,
            12 * 3600_000L) ?: runCatching {
            val zip = RedSec155.getPublico(
                "https://disclosures-clerk.house.gov/" +
                    "public_disc/financial-pdfs/" + anio +
                    "FD.zip")
            var textoXml: String? = null
            ZipInputStream(ByteArrayInputStream(zip))
                .use { entrada ->
                    var e = entrada.nextEntry
                    while (e != null) {
                        if (e.name.lowercase()
                                .endsWith(".xml"))
                            textoXml = entrada.readBytes()
                                .toString(Charsets.UTF_8)
                        e = entrada.nextEntry } }
            textoXml?.also {
                RedSec155.cacheGuardar(ctx, clave, it) }
        }.getOrElse {
            errores += "House Clerk indice " + anio +
                ": " + (it.message ?: "sin respuesta")
            null }
        if (xml != null) {
            informes = runCatching {
                parseIndiceHouse155(xml, anio) }
                .getOrDefault(emptyList())
            if (informes.isNotEmpty()) break
        }
    }
    if (informes.isEmpty()) return ResultadoCongreso155(
        emptyList(), errores, 0, 0)
    val recientes = informes.sortedByDescending {
        fechaUsa155(it.fechaPresentacion) ?: 0L }
        .take(12)
    val filasPorInforme =
        LinkedHashMap<String, List<FilaPtr155>>()
    recientes.forEach { informe ->
        val clave = "house-ptr-" + informe.docId
        val guardadas = RedSec155.cacheLeer(ctx, clave,
            30 * 24 * 3600_000L)
        val filas = if (guardadas != null) runCatching {
            parseFilasPtr155(guardadas.split("\n"), informe)
        }.getOrDefault(emptyList())
        else runCatching {
            val pdf = RedSec155.getPublico(
                informe.enlacePdf)
            val lineas = extraerTextoPdf155(pdf)
            if (lineas.isNotEmpty())
                RedSec155.cacheGuardar(ctx, clave,
                    lineas.joinToString("\n"))
            parseFilasPtr155(lineas, informe)
        }.getOrElse {
            errores += "House Clerk informe " +
                informe.docId + ": " +
                (it.message ?: "sin respuesta")
            emptyList() }
        filasPorInforme[informe.docId] = filas
    }
    // Aviso una vez por informe nuevo solo si toca un
    // activo seguido, persistente sin repetir. La
    // primera vez solo avisan los de los ultimos 7
    // dias; los anteriores quedan como base vista.
    val yaAvisados = RedSec155.vistos(ctx, "avisados-ptr")
    val primeraVez = !RedSec155.bandera(ctx, "ptr-base")
    val ahora = System.currentTimeMillis()
    val candidatos = informesNuevosQueTocan155(recientes,
        filasPorInforme, tickersSeguidos, yaAvisados)
        .filter { informe ->
            !primeraVez || (fechaUsa155(
                informe.fechaPresentacion)?.let {
                ahora - it < 7 * 24 * 3600_000L } == true) }
    var avisados = 0
    candidatos.forEach { informe ->
        val filas = filasPorInforme[informe.docId]
            ?: emptyList()
        val tocadas = filas.filter {
            it.ticker in tickersSeguidos }
        val texto = tocadas.joinToString("\n") { f ->
            f.quien + " · " + f.compraVenta + " " +
                f.ticker + " · " + f.rangoImporte +
                " · opero " + f.fechaOperacion +
                ", declarado " + f.fechaNotificacion +
                " (" + (f.diasAtraso?.toString()
                    ?: "SIN DATO") +
                " dias de atraso, hasta 45). Contexto, " +
                "nunca senal al instante." }
        runCatching {
            Alertas101.notificarSecCongreso155(ctx,
                "FĒNXĪ · CONGRESO · " +
                    tocadas.first().ticker, texto,
                tocadas.first().ticker)
            avisados++ }
    }
    RedSec155.marcarVistos(ctx, "avisados-ptr",
        recientes.map { it.docId }.toSet())
    RedSec155.ponerBandera(ctx, "ptr-base")
    val todas = filasPorInforme.values.flatten()
        .sortedWith(compareByDescending<FilaPtr155> {
            it.ticker in tickersSeguidos }
            .thenByDescending {
                fechaUsa155(it.fechaPresentacion) ?: 0L })
        .take(20)
    return ResultadoCongreso155(todas, errores, avisados,
        recientes.size)
}

// ---------- Complemento IA y todos los algoritmos ----------

/**
 * El complemento conjunto ya existente (indicadores de
 * la grafica, 31 algoritmos de mercado, internos y de
 * noticias hasta 50, noticias, IA, aprendizaje y
 * miedo/codicia) para medir el impacto real y
 * explicarlo; nunca convierte un dato oficial en
 * senal ni inventa reaccion.
 */
@Composable
fun complemento155(state: UiState, def: AssetDef):
        Complemento128.Resultado? {
    val q = state.quotes[def.id]
    val serie = cierres43(state, def.id)
    val velas = q?.velas ?: emptyList()
    val noticiasActivo = state.expedientes.filter { ex ->
        def.id in ex.activos ||
            ex.titulo.contains(def.simbolo, true) ||
            ex.titulo.contains(def.nombre, true) }
    fun impacto(): Double? {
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
            suma += tono * w; peso += abs(w) }
        return if (peso == 0.0) null else suma / peso * 100
    }
    val clave = "sec155|" + def.id + "|" + serie.size +
        "|" + velas.size + "|" +
        state.miedoCodicia?.valor + "|" +
        noticiasActivo.size + "|" + (q?.actualizadoEn ?: 0L)
    return calculoSegundoPlano92(clave,
        null as Complemento128.Resultado?) {
        val resultados = Algoritmos31.calcular(serie,
            velas, state.miedoCodicia?.valor,
            state.quotes.values
                .filter { it.assetId != def.id }
                .map { it.serie }
                .filter { it.size >= 30 },
            impacto(), null)
        val voto = Indicadores121.voto(
            velas.map { VelaOHLCV(it.tiempoEn,
                it.apertura, it.maximo, it.minimo,
                it.cierre,
                if (it.volumen > 0) it.volumen else null) })
        val ia = state.iaAnalisis?.takeIf {
            it.assetId == def.id &&
                System.currentTimeMillis() - it.generadoEn <
                    2L * 3600_000 }
        Complemento128.calcular(
            indicadores = voto.componentes,
            algoritmos = resultados,
            noticiasImpacto = impacto(),
            noticiasDetalle = if (noticiasActivo.isEmpty())
                "SIN NOTICIAS RELEVANTES DE " + def.simbolo
            else noticiasActivo.size.toString() +
                " NOTICIA(S) DEL ACTIVO",
            iaPuntuacion = ia?.puntuacion?.toDouble(),
            iaDetalle = ia?.let {
                it.proveedor + " · " + it.modelo + " · " +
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
                        .mapNotNull { it.puntuacion })),
            miedoCodicia = state.miedoCodicia?.valor)
    }
}

fun reaccionTexto155(state: UiState, def: AssetDef):
        String {
    val q = state.quotes[def.id]
        ?: return "REACCION: SIN COTIZACION REAL DE " +
            def.simbolo + " TODAVIA"
    val cierreAnterior = AlertasPlan154
        .cierreAnterior154(q.velas,
            System.currentTimeMillis(), "America/New_York")
    val fuerte = movimientoFuerte155(q.precio,
        cierreAnterior)
    val volumen = q.volumenRatio?.let {
        "VOLUMEN x" + String.format(Locale.US, "%.2f", it) +
            " FRENTE A SU MEDIA"
    } ?: "VOLUMEN SIN DATO REAL"
    return "REACCION MEDIDA: " +
        formatoVariacion(q.variacion24h) + " EN 24 H · " +
        volumen + if (fuerte != null)
            " · MOVING " + String.format(Locale.US,
                "%+.2f %%", fuerte) +
                " DESDE EL CIERRE ANTERIOR (UMBRAL 3 %)"
        else if (cierreAnterior != null)
            " · SIN MOVIMIENTO FUERTE DEL 3 % DESDE " +
                "EL CIERRE ANTERIOR"
        else " · SIN CIERRE ANTERIOR REAL PARA MEDIR " +
            "EL MOVIMIENTO FUERTE"
}

@Composable
private fun Titulo155(texto: String, estado: String,
        colorEstado: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(texto, color = Ambar41, fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f))
        Text(estado, color = colorEstado, fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun Texto155(texto: String,
        color: androidx.compose.ui.graphics.Color =
            Crema42) {
    Text(texto, color = color, fontSize = 12.sp)
}

fun abrirEnlace155(ctx: Context, url: String) {
    runCatching {
        ctx.startActivity(Intent(Intent.ACTION_VIEW,
            Uri.parse(url))) }
}

private const val HONESTO_EDGAR155 =
    "IDENTIFICACION DEDICADA DE CONTACTO PARA LA SEC " +
    "CIFRADA DENTRO DE LA APLICACION, NUNCA EN CLARO " +
    "EN EL REPOSITORIO PUBLICO. HONESTO: LA APLICACION " +
    "DEBE DESCIFRARLA PARA ENVIARLA A LA SEC COMO " +
    "USER-AGENT, ASI QUE UNA COPIA ALTERADA PODRIA " +
    "EXTRAERLA; NO ES UN SECRETO ABSOLUTO. LIMITES " +
    "SEC RESPETADOS: MUCHO MENOS DE 10 PETICIONES " +
    "POR SEGUNDO, CON CACHE Y SIN ABUSO."

/** Panel SEC 8-K en Noticias. Fase 156: cada 8-K como
 *  tarjeta clasificada igual a las demas noticias. */
@Composable
fun PanelSecNoticias155(state: UiState,
    abrirFicha: ((AssetDef) -> Unit)? = null,
    mezclado166: Boolean = false) {
    val ctx = LocalContext.current
    val seguidas = empresasSeguidas155(state)
    var resultado by remember(
        seguidas.map { it.simbolo }) {
        mutableStateOf<ResultadoNoticiasSec155?>(null) }
    LaunchedEffect(seguidas.map { it.simbolo }) {
        resultado = withContext(Dispatchers.IO) {
            runCatching {
                cargarNoticiasSec155(ctx, state) }
                .getOrElse {
                    ResultadoNoticiasSec155(emptyList(),
                        emptyMap(), emptyList(),
                        listOf("SEC EDGAR: " +
                            (it.message ?:
                                "sin respuesta")), false) } }
    }
    val r = resultado
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
    // Fase 166: en Noticias sin bloque SEC, tarjetas
    // mezcladas por impacto, sin título ni explicación.
    if (!mezclado166) Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Titulo155("SEC EDGAR · FORMULARIOS 8-K",
            when {
                r == null -> "CARGANDO"
                r.sinIdentificacion -> "PRÓXIMAMENTE"
                r.filings.isNotEmpty() -> ""
                else -> "SIN DATO" },
            when {
                r == null -> Ambar41
                r.sinIdentificacion -> Rojo43
                r.filings.isNotEmpty() -> Verde43
                else -> Ambar41 })
        Texto155("AVISO OFICIAL 8-K DE CADA EMPRESA " +
            "SEGUIDA CON SU CODIGO DE APARTADO E " +
            "IMPORTANCIA DECLARADA (RESULTADOS 2.02, " +
            "CAMBIO DE DIRECTIVO 5.02, DETERIORO 2.06, " +
            "EXCLUSION DE BOLSA 3.01, CUENTAS NO " +
            "FIABLES 4.02, BANCARROTA 1.03 E INCIDENTE " +
            "CIBERNETICO 1.05), TITULAR YAHOO ATADO AL " +
            "TICKER EXACTO COMO FUENTE DECLARADA, SIN " +
            "REPETIR LO YA VISTO Y MARCANDO MOVING CON " +
            "MOVIMIENTO FUERTE DEL 3 % O MAS DESDE EL " +
            "CIERRE ANTERIOR AUNQUE NO HAYA TITULAR. " +
            "COMPLEMENTADO CON LA IA Y CON TODOS LOS " +
            "ALGORITMOS DE NOTICIAS PARA MEDIR EL " +
            "IMPACTO REAL, RELACIONARLO CON EL ACTIVO " +
            "CORRECTO Y EXPLICAR QUE CAMBIO.",
            Suave43)
        Texto155(HONESTO_EDGAR155, Suave43)
        if (seguidas.isEmpty()) Texto155(
            "SIN EMPRESAS SEGUIDAS: SIGUE UNA ACCION " +
                "DEL MERCADO COMPLETO Y SU 8-K APARECERA " +
                "AQUI. NO SE INVENTA NINGUNA EMPRESA.",
            Ambar41)
        if (r == null && seguidas.isNotEmpty())
            Texto155("CONSULTANDO SEC EDGAR Y YAHOO " +
                "POR TICKER EXACTO…", Ambar41)
        if (r?.sinIdentificacion == true) Texto155(
            "PRÓXIMAMENTE · LA IDENTIFICACION DEDICADA " +
                "DE CONTACTO PARA LA SEC NO VA INYECTADA " +
                "EN ESTA COPIA DE LA APLICACION; SIN ELLA " +
                "NO SE CONSULTA EDGAR NI SE FINGEN " +
                "DOCUMENTOS. EL TITULAR YAHOO Y EL " +
                "MOVING DE ABAJO SI SON REALES.", Rojo43)
        r?.errores?.forEach { Texto155(it, Rojo43) }
        r?.noReportan?.forEach { simbolo ->
            Texto155(simbolo + ": SIN ESA FUENTE, NO " +
                "CONSTA EN EL REGISTRO OFICIAL DE " +
                "EMPRESAS QUE REPORTAN A LA SEC; NO SE " +
                "INVENTAN CIFRAS NI DOCUMENTOS.", Ambar41) }
        seguidas.forEach { def ->
            val q = state.quotes[def.id]
            val cierreAnterior = q?.let {
                AlertasPlan154.cierreAnterior154(it.velas,
                    System.currentTimeMillis(),
                    "America/New_York") }
            val fuerte = movimientoFuerte155(q?.precio,
                cierreAnterior)
            if (fuerte != null) Texto155(
                "MOVING · " + def.simbolo + " " +
                    String.format(Locale.US, "%+.2f %%",
                        fuerte) + " DESDE EL CIERRE " +
                    "ANTERIOR, MOVIMIENTO FUERTE MARCADO " +
                    "AUNQUE NO HAYA TITULAR.", Ambar41)
        }
        if (r != null && !r.sinIdentificacion &&
            r.filings.isEmpty() && r.errores.isEmpty() &&
            seguidas.isNotEmpty()) Texto155(
            "SIN 8-K RECIENTES DE LAS EMPRESAS " +
                "SEGUIDAS EN EL REGISTRO OFICIAL; NO SE " +
                "INVENTA NINGUN AVISO.", Ambar41)
    } }
    // Fase 156: una tarjeta clasificada por 8-K, mismo
    // formato que peso mexicano, China e impacto alto.
    r?.filings?.forEach { filing ->
        val def = seguidas.firstOrNull {
            it.simbolo == filing.ticker }
        val titular = r.titulares[filing.ticker]
        TarjetaOficial156(
            state = state, def = def,
            abrirFicha = abrirFicha,
            simbolo = filing.ticker,
            encabezado = filing.ticker + " · 8-K · " +
                filing.fecha +
                if (filing.nuevo) " · NUEVO" else "",
            titular = filing.empresa + " declara " +
                filing.items.joinToString("; ") {
                    SecCongreso155.apartado155(it).nombre }
                    .ifBlank { "hecho importante 8-K" },
            impacto = filing.importancia.toDouble(),
            publico = "SEC EDGAR",
            declara = filing.empresa,
            tono = "OFICIAL",
            fuentes = "1 FUENTE(S) · PRIMARIA OFICIAL",
            verificada = "VERIFICADA",
            color = if (filing.importancia >= 8) Rojo43
                else Ambar41,
            detalle = {
                if (filing.items.isEmpty()) Texto155(
                    "APARTADO SIN CODIGO DECLARADO EN EL " +
                        "REGISTRO; SE LEE EN EL DOCUMENTO " +
                        "OFICIAL ENLAZADO.", Ambar41)
                filing.items.forEach { codigo ->
                    val apartado =
                        SecCongreso155.apartado155(codigo)
                    Texto155("APARTADO " + apartado.codigo +
                        " · " + apartado.nombre +
                        " · IMPORTANCIA " +
                        apartado.importancia + "/10. " +
                        apartado.explicacion)
                }
                if (titular != null) Texto155(
                    "TITULAR YAHOO (" + filing.ticker +
                        " EXACTO, FUENTE DECLARADA YAHOO " +
                        "FINANCE): " + titular.titulo)
                else Texto155("SIN TITULAR YAHOO PARA " +
                    filing.ticker + " EN ESTA CONSULTA; " +
                    "EL MOVIMIENTO FUERTE SE MARCA IGUAL " +
                    "SI LO HAY.", Ambar41)
                if (def != null) Texto155(
                    reaccionTexto155(state, def), Suave43)
            },
            consenso = if (def == null) null else {
                {
                    val complemento =
                        complemento155(state, def)
                    val senal = senalIA39(def,
                        state.quotes[def.id])
                    Texto155("IA Y TODOS LOS ALGORITMOS: " +
                        (complemento?.let {
                            Complemento128.resumen(it) }
                            ?: "CALCULANDO EN SEGUNDO " +
                                "PLANO") +
                        (senal?.let {
                            " · SENAL IA " +
                                if (it.alcista) "ALCISTA"
                                else "BAJISTA" +
                                " CONFIANZA " +
                                it.confianza + " %" }
                            ?: " · SIN SENAL IA SIN " +
                                "COTIZACION REAL") +
                        ". QUE CAMBIO: " +
                        filing.items.joinToString("; ") {
                            SecCongreso155.apartado155(it)
                                .nombre } +
                        " DECLARADO OFICIALMENTE EL " +
                        filing.fecha + "; LA REACCION DE " +
                        "PRECIO Y VOLUMEN DE ARRIBA ES " +
                        "MEDIDA, NO CAUSALIDAD DEMOSTRADA.",
                        Suave43)
                }
            },
            botones = {
                Row(horizontalArrangement =
                    Arrangement.spacedBy(7.dp)) {
                    Chip43("ABRIR DOCUMENTO OFICIAL SEC",
                        modifier = Modifier.weight(1f)) {
                        abrirEnlace155(ctx, filing.enlace) }
                    if (titular != null &&
                        titular.enlace.isNotBlank())
                        Chip43("ABRIR TITULAR YAHOO",
                            modifier = Modifier.weight(1f)) {
                            abrirEnlace155(ctx,
                                titular.enlace) }
                }
            })
    }
    // Fase 158: resultados oficiales SEC XBRL
    // completos solo en Noticias, una tarjeta
    // clasificada por trimestre de cada empresa
    // seguida, con ultimos doce meses y boton al
    // comunicado oficial. Fuera de Detalle de Activo
    // para no repetirlo; vota una sola vez en la
    // familia noticias/oficiales sin repetir consenso.
    seguidas.forEach { def ->
        PanelSecFicha155(state, def, abrirFicha) }
    }
}

/** Fase 158: resumen breve de lo mas importante de la
 *  SEC y del 8-K dentro de Analisis IA, solo texto:
 *  empresa y ticker, ultimo trimestre ingresos,
 *  margen y beneficio por accion contra el ano
 *  anterior y reaccion medida, con aviso a la tarjeta
 *  completa en Noticias. Sin repetir el panel XBRL
 *  completo ni el consenso; sin inventar si no
 *  reporta a la SEC. */
@Composable
fun ResumenSecBreve158(state: UiState, def: AssetDef) {
    val ctx = LocalContext.current
    var resultado by remember(def.id) {
        mutableStateOf<ResultadoFichaSec155?>(null) }
    LaunchedEffect(def.id) {
        resultado = withContext(Dispatchers.IO) {
            runCatching { cargarFichaSec155(ctx, def) }
                .getOrNull() } }
    val r = resultado
    Etiqueta43("RESUMEN SEC Y 8-K · LO MÁS IMPORTANTE",
        Ambar41, 12)
    when {
        r == null -> Texto155("CONSULTANDO LA SEC DE " +
            def.simbolo + "…", Ambar41)
        r.sinIdentificacion -> Texto155(
            "PRÓXIMAMENTE · SIN IDENTIFICACION DEDICADA " +
                "DE CONTACTO PARA LA SEC EN ESTA COPIA; " +
                "NO SE FINGEN DOCUMENTOS NI CIFRAS.",
            Rojo43)
        r.noReporta -> Texto155(def.simbolo + " (" +
            def.nombre + "): SIN ESA FUENTE, NO REPORTA " +
            "A LA SEC EN EL REGISTRO OFICIAL; NO SE " +
            "INVENTA RESUMEN SEC NI 8-K.", Ambar41)
        r.error != null -> Texto155(r.error, Rojo43)
        else -> {
            val fila = r.resumen?.filas?.firstOrNull()
            Texto155((r.empresa ?: def.nombre) + " · " +
                def.simbolo + " · ULTIMO TRIMESTRE " +
                (fila?.fin ?: "SIN DATO") + ": INGRESOS " +
                (fila?.ingresos?.let {
                    formatoUsdGrande(it) } ?: "SIN DATO") +
                " (" + (fila?.ingresosYoY?.let {
                    String.format(Locale.US, "%+.1f %% " +
                        "CONTRA EL ANO ANTERIOR", it) }
                    ?: "SIN COMPARACION") + ") · MARGEN " +
                "NETO " + (fila?.margenNeto?.let {
                    String.format(Locale.US, "%.1f %%", it) }
                    ?: "SIN DATO") + " · BENEFICIO POR " +
                "ACCION " + (fila?.eps?.let {
                    String.format(Locale.US, "%.2f", it) }
                    ?: "SIN DATO") + " (" +
                (fila?.epsYoY?.let {
                    String.format(Locale.US, "%+.1f %%", it) }
                    ?: "SIN COMPARACION") + "). " +
                reaccionTexto155(state, def) +
                " EL 8-K Y LOS TRIMESTRES COMPLETOS " +
                "ESTAN EN NOTICIAS COMO TARJETA " +
                "CLASIFICADA OFICIAL.", Crema42)
        }
    }
}

/** Panel de resultados XBRL completo en Noticias
 *  (fase 158; antes en la ficha del activo).
 *  Fase 156: cada trimestre como tarjeta clasificada. */
@Composable
fun PanelSecFicha155(state: UiState, def: AssetDef,
    abrirFicha: ((AssetDef) -> Unit)? = null) {
    val ctx = LocalContext.current
    var resultado by remember(def.id) {
        mutableStateOf<ResultadoFichaSec155?>(null) }
    LaunchedEffect(def.id) {
        resultado = withContext(Dispatchers.IO) {
            runCatching { cargarFichaSec155(ctx, def) }
                .getOrElse {
                    ResultadoFichaSec155(null, null, null,
                        "SEC EDGAR: " + (it.message ?:
                            "sin respuesta"), false,
                        false) } }
    }
    val r = resultado
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
    Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Titulo155("RESULTADOS OFICIALES SEC · XBRL",
            when {
                r == null -> "CARGANDO"
                r.sinIdentificacion -> "PRÓXIMAMENTE"
                r.noReporta -> "SIN ESA FUENTE"
                r.resumen?.filas?.isNotEmpty() == true ->
                    ""
                else -> "SIN DATO" },
            when {
                r == null -> Ambar41
                r.sinIdentificacion -> Rojo43
                r.noReporta -> Ambar41
                r.resumen?.filas?.isNotEmpty() == true ->
                    Verde43
                else -> Ambar41 })
        Texto155("RESULTADOS OFICIALES XBRL TRIMESTRE " +
            "A TRIMESTRE DE LA EMPRESA QUE REPORTA A " +
            "LA SEC: INGRESOS, MARGENES BRUTO, " +
            "OPERATIVO Y NETO Y BENEFICIO POR ACCION " +
            "CONTRA EL MISMO TRIMESTRE DEL ANO " +
            "ANTERIOR Y LOS ULTIMOS DOCE MESES, CON EL " +
            "COMUNICADO OFICIAL ENLAZADO. COMPLEMENTADO " +
            "CON LA IA Y CON TODOS LOS ALGORITMOS DE " +
            "NOTICIAS PARA MEDIR EL IMPACTO REAL DE " +
            "CADA PUBLICACION Y EXPLICAR QUE CAMBIO.",
            Suave43)
        Texto155(HONESTO_EDGAR155, Suave43)
        when {
            r == null -> Texto155("CONSULTANDO XBRL " +
                "OFICIAL DE " + def.simbolo + "…",
                Ambar41)
            r.sinIdentificacion -> Texto155(
                "PRÓXIMAMENTE · LA IDENTIFICACION " +
                    "DEDICADA DE CONTACTO PARA LA SEC " +
                    "NO VA INYECTADA EN ESTA COPIA; SIN " +
                    "ELLA NO SE CONSULTA EDGAR NI SE " +
                    "FINGEN RESULTADOS.", Rojo43)
            r.noReporta -> Texto155(def.simbolo +
                ": SIN ESA FUENTE, ESTA EMPRESA O ACTIVO " +
                "NO REPORTA A LA SEC EN EL REGISTRO " +
                "OFICIAL DE TICKERS; NO SE INVENTAN " +
                "CIFRAS.", Ambar41)
            r.error != null -> Texto155(r.error, Rojo43)
            else -> {
                Texto155((r.empresa ?: def.nombre) +
                    " · CIK " + (r.cik ?: "SIN DATO") +
                    " · FUENTE SEC EDGAR XBRL OFICIAL",
                    Suave43)
                if (r.resumen == null ||
                    r.resumen.filas.isEmpty()) Texto155(
                    "SIN TRIMESTRES XBRL LEGIBLES DE " +
                        def.simbolo + " EN ESTA " +
                        "CONSULTA; NO SE INVENTAN " +
                        "CIFRAS.", Ambar41)
            }
        }
    } }
    val resumen = r?.resumen
    resumen?.filas?.forEach { fila ->
        fun dinero(v: Double?): String =
            v?.let { formatoUsdGrande(it) } ?: "SIN DATO"
        fun pct(v: Double?): String = v?.let {
            String.format(Locale.US, "%.1f %%", it) }
            ?: "SIN DATO"
        fun variacion(v: Double?): String = v?.let {
            String.format(Locale.US, "%+.1f %%", it) }
            ?: "SIN DATO"
        TarjetaOficial156(
            state = state, def = def,
            abrirFicha = abrirFicha,
            simbolo = def.simbolo,
            encabezado = def.simbolo + " · XBRL · " +
                fila.fin,
            titular = (r.empresa ?: def.nombre) +
                " resultados trimestre hasta " + fila.fin +
                " " + fila.periodoFiscal,
            impacto = 9.0,
            publico = "SEC EDGAR",
            declara = r.empresa ?: def.nombre,
            tono = "OFICIAL",
            fuentes = "1 FUENTE(S) · PRIMARIA OFICIAL",
            verificada = "VERIFICADA",
            color = Ambar41,
            detalle = {
                Texto155("INGRESOS " + dinero(fila.ingresos) +
                    " · CONTRA EL MISMO TRIMESTRE DEL " +
                    "ANO ANTERIOR " +
                    variacion(fila.ingresosYoY))
                Texto155("MARGEN BRUTO " +
                    pct(fila.margenBruto) +
                    " · OPERATIVO " +
                    pct(fila.margenOperativo) +
                    " · NETO " + pct(fila.margenNeto))
                Texto155("BENEFICIO POR ACCION " +
                    (fila.eps?.let {
                        String.format(Locale.US, "%.2f", it) }
                        ?: "SIN DATO") +
                    " · CONTRA EL MISMO TRIMESTRE DEL " +
                    "ANO ANTERIOR " + variacion(fila.epsYoY))
                Texto155(reaccionTexto155(state, def),
                    Suave43)
            },
            consenso = {
                val complemento = complemento155(state, def)
                val senal = senalIA39(def,
                    state.quotes[def.id])
                Texto155("IA Y TODOS LOS ALGORITMOS: " +
                    (complemento?.let {
                        Complemento128.resumen(it) }
                        ?: "CALCULANDO EN SEGUNDO PLANO") +
                    (senal?.let {
                        " · SENAL IA " +
                            if (it.alcista) "ALCISTA"
                            else "BAJISTA" + " CONFIANZA " +
                            it.confianza + " %" }
                        ?: " · SIN SENAL IA SIN " +
                            "COTIZACION REAL") +
                    ". QUE CAMBIO SE LEE ARRIBA TRIMESTRE " +
                    "A TRIMESTRE CONTRA EL ANO ANTERIOR; " +
                    "LA REACCION ES MEDIDA, NO " +
                    "CAUSALIDAD DEMOSTRADA.", Suave43)
            },
            botones = {
                resumen.enlaceComunicado?.let { enlace ->
                    Chip43("ABRIR COMUNICADO OFICIAL SEC",
                        modifier = Modifier.fillMaxWidth()) {
                        abrirEnlace155(ctx, enlace) } }
            })
    }
    if (resumen != null && resumen.filas.isNotEmpty())
        Placa43(Modifier.fillMaxWidth()) { Column(
            verticalArrangement =
                Arrangement.spacedBy(6.dp)) {
            Texto155("ULTIMOS DOCE MESES (SUMA DE LOS " +
                "CUATRO ULTIMOS TRIMESTRES REALES): " +
                "INGRESOS " +
                (resumen.ingresosLtm?.let {
                    formatoUsdGrande(it) } ?: "SIN DATO") +
                " · BENEFICIO NETO " +
                (resumen.netoLtm?.let {
                    formatoUsdGrande(it) } ?: "SIN DATO") +
                " · BENEFICIO POR ACCION " +
                (resumen.epsLtm?.let {
                    String.format(Locale.US, "%.2f", it) }
                    ?: "SIN DATO") + ".")
        } }
    }
}

/** Panel del rastreador del Congreso. Fase 156: cada
 *  operacion como tarjeta clasificada igual a las
 *  demas noticias, sin pared repetida. */
@Composable
fun PanelCongreso155(state: UiState,
    abrirFicha: ((AssetDef) -> Unit)? = null,
    mezclado166: Boolean = false) {
    val ctx = LocalContext.current
    val seguidas = empresasSeguidas155(state)
    var resultado by remember(
        seguidas.map { it.simbolo }) {
        mutableStateOf<ResultadoCongreso155?>(null) }
    LaunchedEffect(seguidas.map { it.simbolo }) {
        resultado = withContext(Dispatchers.IO) {
            runCatching { cargarCongreso155(ctx, state) }
                .getOrElse {
                    ResultadoCongreso155(emptyList(),
                        listOf("House Clerk: " +
                            (it.message ?:
                                "sin respuesta")), 0, 0) } }
    }
    val r = resultado
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
    // Fase 166: en Noticias sin bloque Rastreador del
    // Congreso, operaciones mezcladas por impacto.
    if (!mezclado166) Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Titulo155("RASTREADOR DEL CONGRESO · HOUSE CLERK",
            when {
                r == null -> "CARGANDO"
                r.filas.isNotEmpty() -> ""
                else -> "SIN DATO" },
            when {
                r == null -> Ambar41
                r.filas.isNotEmpty() -> Verde43
                else -> Ambar41 })
        Texto155("INFORMES PUBLICOS PTR DE LA HOUSE " +
            "CLERK: QUIEN OPERO, LA ACCION, EL TICKER, " +
            "COMPRA O VENTA, OPCIONES CON STRIKE Y " +
            "VENCIMIENTO, FECHA DE LA OPERACION, RANGO " +
            "DE IMPORTE TAL COMO SE DECLARA Y CUANTOS " +
            "DIAS TARDO EN DECLARARLO. AVISO UNA VEZ " +
            "POR INFORME NUEVO SOLAMENTE SI TOCA UN " +
            "ACTIVO SEGUIDO. COMPLEMENTADO CON LA IA Y " +
            "LOS ALGORITMOS DE NOTICIAS PARA MEDIR SU " +
            "IMPACTO REAL. ATRASO DE HASTA CUARENTA Y " +
            "CINCO DIAS EN CADA FILA: CONTEXTO, NUNCA " +
            "SENAL AL INSTANTE NI INFORMACION " +
            "PRIVILEGIADA.", Suave43)
        if (r == null) Texto155("LEYENDO EL INDICE " +
            "OFICIAL Y LOS PDF PTR RECIENTES DE LA " +
            "HOUSE CLERK…", Ambar41)
        r?.errores?.forEach { Texto155(it, Rojo43) }
        if (r != null && r.avisadosAhora > 0) Texto155(
            "AVISADO AHORA: " + r.avisadosAhora +
                " INFORME(S) NUEVO(S) QUE TOCAN ACTIVOS " +
                "SEGUIDOS, UNA SOLA VEZ CADA UNO.",
            Verde43)
        if (r != null && r.filas.isEmpty() &&
            r.errores.isEmpty()) Texto155(
            "SIN FILAS PTR LEGIBLES EN LOS INFORMES " +
                "RECIENTES (" + r.informesLeidos +
                " LEIDOS); NO SE INVENTAN OPERACIONES.",
            Ambar41)
    } }
    r?.filas?.forEach { fila ->
        val def = seguidas.firstOrNull {
            it.simbolo == fila.ticker }
        val seguido = def != null
        TarjetaOficial156(
            state = state, def = def,
            abrirFicha = abrirFicha,
            simbolo = fila.ticker.ifBlank { "SIN TICKER" },
            encabezado = fila.ticker.ifBlank {
                "SIN TICKER" } + " · CONGRESO · " +
                fila.fechaPresentacion +
                if (seguido) " · SEGUIDO" else " · CONTEXTO",
            titular = fila.quien + " · " +
                fila.compraVenta + " " +
                fila.ticker.ifBlank { "sin ticker" } +
                " " + fila.rangoImporte,
            impacto = impactoCongreso156(fila, seguido,
                def?.let {
                    state.quotes[it.id]?.variacion24h }),
            publico = "HOUSE CLERK",
            declara = fila.quien,
            tono = if (fila.compraVenta
                    .startsWith("COMPRA")) "POSITIVO"
                else if (fila.compraVenta
                    .startsWith("VENTA")) "NEGATIVO"
                else "NEUTRO",
            fuentes = "1 FUENTE(S) · PRIMARIA OFICIAL",
            verificada = "VERIFICADA",
            color = if (seguido) Verde43 else Ambar41,
            detalle = {
                Texto155("ACTIVO: " + fila.activo +
                    if (fila.tipoActivo.isNotBlank() &&
                        !fila.activo.contains(
                            "[" + fila.tipoActivo + "]"))
                        " [" + fila.tipoActivo + "]"
                    else "")
                Texto155("TITULAR: " + fila.titular +
                    " · IMPORTE DECLARADO: " +
                    fila.rangoImporte)
                if (fila.opciones.isNotBlank() ||
                    fila.strike.isNotBlank() ||
                    fila.vencimiento.isNotBlank())
                    Texto155("OPCIONES: " +
                        fila.opciones.ifBlank {
                            "DECLARADAS" } +
                        " · STRIKE " +
                        fila.strike.ifBlank { "SIN DATO" } +
                        " · VENCIMIENTO " +
                        fila.vencimiento.ifBlank {
                            "SIN DATO" })
                Texto155("OPERACION " +
                    fila.fechaOperacion +
                    " · DECLARADO " +
                    fila.fechaNotificacion + " · " +
                    (fila.diasAtraso?.toString()
                        ?: "SIN DATO") +
                    " DIAS DE ATRASO (HASTA 45, " +
                    "CONTEXTO Y NUNCA SENAL AL " +
                    "INSTANTE) · INFORME " + fila.docId +
                    " PRESENTADO " +
                    fila.fechaPresentacion, Suave43)
                if (def != null) Texto155(
                    reaccionTexto155(state, def), Suave43)
            },
            consenso = if (def == null) null else {
                {
                    val complemento =
                        complemento155(state, def)
                    Texto155("IA Y ALGORITMOS DE " +
                        "NOTICIAS: " +
                        (complemento?.let {
                            Complemento128.resumen(it) }
                            ?: "CALCULANDO EN SEGUNDO " +
                                "PLANO") +
                        ". IMPACTO REAL MEDIDO CON LA " +
                        "REACCION DE ARRIBA; LA OPERACION " +
                        "SE DECLARO CON ATRASO, NO ES " +
                        "INFORMACION PRIVILEGIADA.",
                        Suave43)
                }
            },
            botones = {
                Chip43("ABRIR INFORME OFICIAL HOUSE CLERK",
                    modifier = Modifier.fillMaxWidth()) {
                    abrirEnlace155(ctx, fila.enlacePdf) }
            })
    }
    }
}
