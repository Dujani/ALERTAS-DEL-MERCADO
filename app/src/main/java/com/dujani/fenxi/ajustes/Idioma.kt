// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ajustes

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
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
import com.dujani.fenxi.trading.*
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Fase 57 (anadido): IDIOMA universal, cualquier idioma.
 * La fila Idioma de Ajustes abre la lista industrial completa:
 * todos los idiomas ISO con nombre nativo, nombre en espanol y
 * codigo, con busqueda. El elegido se guarda, manda en el
 * Locale de la app (formatos y fechas) y, en los idiomas que
 * ML Kit Translate soporta en el dispositivo, traduce los
 * textos de la interfaz (navegacion, titulos, filas, botones y
 * etiquetas) desde el espanol, con el modelo descargado una
 * vez y el diccionario cacheado en el telefono. Un idioma sin
 * modelo ML Kit se puede elegir igual para formatos, pero su
 * traduccion de interfaz queda PRÓXIMAMENTE en rojo, sin fingir.
 */
object Idioma57 {
    var codigo by mutableStateOf("es-MX")
        private set
    var diccionario by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    private const val PREFS = "idioma57"

    data class Idioma(val etiqueta: String, val nativo: String,
                      val espanol: String, val traduceUi: Boolean)

    @Volatile private var catalogoCache: List<Idioma>? = null

    /**
     * Todos los idiomas ISO, principales primero. Fase 108: se
     * calcula una sola vez y se cachea; el panel lo pide fuera
     * del hilo principal (antes abrir Idiomas congelaba la app
     * calculando cientos de locales y dibujando todas las
     * placas de golpe en una columna con scroll).
     */
    fun catalogo(): List<Idioma> {
        catalogoCache?.let { return it }
        val calculado = calcularCatalogo()
        catalogoCache = calculado
        return calculado
    }

    private fun calcularCatalogo(): List<Idioma> {
        val es = Locale("es", "MX")
        val principales = listOf("es", "en", "pt", "fr", "de", "it",
            "zh", "ja", "ko", "ar", "hi", "ru")
        val porCodigo = LinkedHashMap<String, Idioma>()
        // Variantes regionales reales del sistema (es-MX, en-US...).
        Locale.getAvailableLocales()
            .filter { it.language.isNotBlank() && it.country.isNotBlank() }
            .forEach { loc ->
                val tag = loc.toLanguageTag()
                porCodigo.putIfAbsent(tag, Idioma(tag,
                    loc.getDisplayName(loc), loc.getDisplayName(es),
                    TranslateLanguage.fromLanguageTag(loc.language) != null))
            }
        // Y cada idioma ISO aunque no tenga variante regional.
        Locale.getISOLanguages().forEach { cod ->
            val loc = Locale(cod)
            porCodigo.putIfAbsent(cod, Idioma(cod,
                loc.getDisplayLanguage(loc), loc.getDisplayLanguage(es),
                TranslateLanguage.fromLanguageTag(cod) != null))
        }
        return porCodigo.values.sortedWith(compareBy<Idioma> {
            principales.indexOf(it.etiqueta.substringBefore("-"))
                .let { i -> if (i < 0) 99 else i }
        }.thenBy { it.espanol.lowercase(es) }.thenBy { it.etiqueta })
    }

    fun nombreDe(etiqueta: String): String = runCatching {
        Locale.forLanguageTag(etiqueta)
            .getDisplayName(Locale("es", "MX"))
    }.getOrDefault(etiqueta)

    fun traduceUi(etiqueta: String): Boolean =
        TranslateLanguage.fromLanguageTag(
            etiqueta.substringBefore("-")) != null

    /** Textos de interfaz que se traducen al elegir idioma. */
    fun textosUi(): List<String> {
        val base = listOf(
            "INICIO", "SEÑALES", "SECCIONES", "ALERTAS", "AJUSTES",
            "FĒNXĪ", "SEÑALES INTELIGENTES",
            "ACTUALIZANDO…", "PRÓXIMAMENTE", "SIN DATO", "SIN HORA",
            "NOTIFICACIONES", "SONIDO", "VIBRACIÓN", "IDIOMA",
            "MONEDA", "TEMA", "ACTUALIZACIÓN", "SEGURIDAD",
            "ACERCA DE", "ADMINISTRACIÓN DE APIS",
            "ADMINISTRADOR DE APIS GRATUITAS", "GUARDAR AJUSTES",
            "AJUSTES GUARDADOS.", "FUNCIONES DE AJUSTES",
            "INTERVALO DE REVISIÓN", "SENSIBILIDAD IA / ANOMALÍAS",
            "COMPROBAR ACTUALIZACIÓN", "AHORA NO", "DESCARGAR",
            "AVISARME DE NUEVAS VERSIONES", "INSTALADA", "NUEVA",
            "TAMAÑO", "PROGRESO DE DESCARGA", "MANUAL",
            "GUÍA DE USO", "AUTO TRADING", "MERCADO", "BALLENAS",
            "NOTICIAS", "ELEGIDA", "ABIERTO", "INFO", "UNIVERSAL",
            "GRATUITAS", "VERDE", "ROJO", "ACTIVA", "DESACTIVADA",
            "ACTIVO", "DESACTIVADO", "CREAR", "GUARDAR", "ELIMINAR",
            "EDITAR", "BUSCAR", "TODO", "TODOS", "VER TODAS",
            "MIEDO", "CODICIA", "NEUTRAL", "ENTRADA", "OBJETIVO",
            "STOP", "CONFIANZA IA", "SEÑAL DESTACADA IA",
            "VENTA / CORTO", "COMPRA / LARGO", "BAJISTA", "ALCISTA",
            "CALIBRAR", "CALIBRADO", "ERROR MEDIO DE CALIBRACIÓN",
            "IDIOMA · CUALQUIER IDIOMA",
            "LA LISTA COMPLETA, CON BUSCADOR",
            "TODOS LOS IDIOMAS · TOCA UNO PARA APLICARLO",
            "TRADUCE LA INTERFAZ EN EL TELÉFONO",
            "SIN MODELO DE TRADUCCIÓN EN EL TELÉFONO",
            "INVÍTAME", "UNA", "CARIÑOSA",
            "TU APOYO IMPULSA EL PROYECTO FĒNXĪ",
            "DONATIVO VOLUNTARIO · NO BLOQUEA NINGUNA FUNCIÓN",
            "DONAR CON", "CRIPTO", "MONTO RÁPIDO",
            "CUÁNTO QUIERES DONAR", "CRIPTO A RECIBIR",
            "META DEL MES", "GRACIAS POR TU APOYO",
            "CADA DONACIÓN MANTIENE VIVO A FĒNXĪ", "TODO LLEGA A",
            // Fase 109: donaciones completas en el idioma de
            // la app, todo el panel Invitame una carinosa.
            "UNA CARIÑOSA",
            "TU APOYO ALIMENTA AL ZORRO DE NUEVE COLAS",
            "MONTO LIBRE", "CONVERSIÓN", "TASA ACTUAL",
            "BUSCAR MONEDA O RED · TODAS LAS DE BINANCE",
            "ESCRIBE PARA BUSCAR TU MONEDA O CADENA",
            "SIN RESULTADOS EN BINANCE PARA ESA BÚSQUEDA",
            "ESCANEA PARA DONAR CON",
            "QR GENERADO AUTOMÁTICAMENTE", "RED", "MONTO",
            "DIRECCIÓN",
            "BINANCE PAY · ESCANEA CON LA APP DE BINANCE",
            "PRÓXIMAMENTE · SIN CONFIGURAR",
            "ETIQUETA/MEMO OBLIGATORIA", "DIRECCIÓN COPIADA",
            "PAGO SEGURO VÍA PAYPAL",
            "EL QR SE GENERA AUTOMÁTICAMENTE CON LA MONEDA Y EL MONTO SELECCIONADOS.",
            // Fase 109: aviso copia alterada detectada.
            "SISTEMA DE PROTECCIÓN", "ALERTA", "COPIA ALTERADA",
            "DETECTADA",
            "SE HA DETECTADO UNA COPIA MODIFICADA.",
            "LA FIRMA NO COINCIDE CON LA ORIGINAL.",
            "INFORMACIÓN DE LA DETECCIÓN", "FECHA", "HORA",
            "FIRMA", "DISTINTA", "VERSIÓN", "PAÍS",
            "APARTADO ALTERADO", "DONACIONES",
            "ACCIÓN BLOQUEADA", "ACCESO DENEGADO",
            "DONACIONES IMPEDIDAS", "IMPEDIDAS",
            "ESTE ARCHIVO HA SIDO ALTERADO Y NO DEBE USARSE.",
            "AVISO PARA DUJANI", "FIRMA ENCONTRADA",
            "FIRMA ORIGINAL DE DUJANI",
            "DONACIONES IMPEDIDAS EN ESTA COPIA.",
            "ENTENDIDO", "VER DETALLE",
            "PROTECCIÓN DE INTEGRIDAD ACTIVA")
        val pantallas = InventarioPantallasCore.pantallas.flatMap {
            listOf(it.titulo, it.subtitulo, it.cta, it.nav) }
        val apartados = ApartadosCore.apartados.flatMap { a ->
            listOf(a.titulo, a.subtitulo) +
                a.funciones.flatMap { listOf(it.nombre, it.detalle) } }
        return (base + pantallas + apartados)
            .map { it.trim() }.filter { it.isNotBlank() }
            .distinctBy { it.uppercase() }
    }

    /** Traduccion de un texto de interfaz; sin diccionario, el
     *  original en espanol, nunca un texto inventado. */
    fun t(texto: String): String {
        if (codigo.substringBefore("-") == "es" || texto.isBlank())
            return texto
        return diccionario[texto.uppercase()] ?: texto
    }

    /** Aplica el idioma guardado y su diccionario cacheado. */
    fun aplicar(ctx: Context, etiqueta: String) {
        codigo = etiqueta.ifBlank { "es-MX" }
        runCatching { Locale.setDefault(Locale.forLanguageTag(codigo)) }
        diccionario = if (codigo.substringBefore("-") == "es")
            emptyMap() else leerCache(ctx, codigo)
    }

    private fun leerCache(ctx: Context, etiqueta: String):
            Map<String, String> = runCatching {
        val crudo = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("dic_$etiqueta", "") ?: ""
        if (crudo.isBlank()) emptyMap() else {
            val json = JSONObject(crudo)
            json.keys().asSequence().associateWith { json.optString(it) }
                .filterValues { it.isNotBlank() }
        }
    }.getOrDefault(emptyMap())

    /**
     * Descarga el modelo ML Kit del idioma y traduce los textos
     * de la interfaz en el telefono. Devuelve cuantos textos
     * quedaron traducidos; null si el idioma no tiene modelo o
     * la descarga falla (se declara, no se finge).
     */
    fun traducirUi(ctx: Context, etiqueta: String): Int? {
        val destino = TranslateLanguage.fromLanguageTag(
            etiqueta.substringBefore("-")) ?: return null
        if (destino == TranslateLanguage.SPANISH) {
            aplicar(ctx, etiqueta); return 0
        }
        return runCatching {
            val traductor = Translation.getClient(
                TranslatorOptions.Builder()
                    .setSourceLanguage(TranslateLanguage.SPANISH)
                    .setTargetLanguage(destino).build())
            Tasks.await(traductor.downloadModelIfNeeded(
                DownloadConditions.Builder().build()),
                180, TimeUnit.SECONDS)
            val mapa = LinkedHashMap<String, String>()
            textosUi().forEach { original ->
                val traducido = runCatching {
                    Tasks.await(traductor.translate(original),
                        30, TimeUnit.SECONDS)
                }.getOrNull()
                if (!traducido.isNullOrBlank())
                    mapa[original.uppercase()] = traducido
            }
            traductor.close()
            if (mapa.isEmpty()) return null
            val json = JSONObject()
            mapa.forEach { (k, v) -> json.put(k, v) }
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString("dic_$etiqueta", json.toString())
                .apply()
            codigo = etiqueta
            runCatching {
                Locale.setDefault(Locale.forLanguageTag(etiqueta)) }
            diccionario = mapa
            mapa.size
        }.getOrNull()
    }
}

/** Lista industrial de todos los idiomas con busqueda. */
@Composable
fun PanelIdiomas57(state: UiState, vm: CryptoViewModel) {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    var busqueda by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }
    val elegido = state.ajustes.idioma
    // Fase 108: el catalogo completo se calcula fuera del hilo
    // principal; abrir Idiomas ya no congela la aplicacion.
    var catalogo by remember {
        mutableStateOf<List<Idioma57.Idioma>?>(null) }
    LaunchedEffect(Unit) {
        catalogo = withContext(Dispatchers.Default) {
            Idioma57.catalogo() }
    }
    // Fase 108: solo buscador, sin lista larga; los idiomas
    // aparecen como resultados al escribir.
    val filtrados = remember(busqueda, catalogo) {
        if (busqueda.isBlank()) emptyList()
        else (catalogo ?: emptyList()).filter {
            it.etiqueta.contains(busqueda, true) ||
                it.nativo.contains(busqueda, true) ||
                it.espanol.contains(busqueda, true)
        }
    }
    Placa43(Modifier.fillMaxWidth()) { Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoIndustrial55(Icons.Filled.Language)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(Idioma57.t("IDIOMA · CUALQUIER IDIOMA"),
                    color = Crema42, fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text(Idioma57.t("LA LISTA COMPLETA, CON BUSCADOR"),
                    color = Suave43, fontSize = 10.sp)
            }
            Chip43(elegido.uppercase(), elegido = true)
        }
        Spacer(Modifier.height(8.dp))
        Text("${Idioma57.nombreDe(elegido).uppercase()} ($elegido) · " +
            (catalogo?.let { "${it.size} IDIOMAS" }
                ?: "CARGANDO IDIOMAS…"),
            color = Suave43, fontSize = 11.sp)
        if (cargando) Text("DESCARGANDO MODELO Y TRADUCIENDO LA " +
            "INTERFAZ EN EL TELÉFONO…", color = Ambar41,
            fontWeight = FontWeight.Bold, fontSize = 12.sp)
        mensaje?.let { Text(it, color = Ambar41,
            fontWeight = FontWeight.Bold, fontSize = 12.sp) }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = busqueda, onValueChange = { busqueda = it },
            label = { Text("BUSCAR IDIOMA (ENGLISH, FRANÇAIS, 日本語…)") },
            singleLine = true, modifier = Modifier.fillMaxWidth().altoMinContorno69(56f))
        Spacer(Modifier.height(8.dp))
        Text(if (busqueda.isBlank())
            "ESCRIBE PARA BUSCAR TU IDIOMA"
            else Idioma57.t("TODOS LOS IDIOMAS · TOCA UNO PARA APLICARLO"),
            color = Suave43, fontSize = 11.sp)
        // Fase 108: lista perezosa, solo se dibujan las placas
        // visibles; todos los idiomas siguen en la lista y en
        // el buscador, sin quitar ninguno.
        LazyColumn(Modifier.height(if (filtrados.isEmpty()) 0.dp else 420.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)) {
            items(filtrados, key = { it.etiqueta }) { idioma ->
                Placa43(Modifier.fillMaxWidth(),
                    acento = if (idioma.etiqueta == elegido) Verde43
                        else Cobre41,
                    alTocar = {
                        vm.guardarAjustes(state.ajustes.copy(
                            idioma = idioma.etiqueta))
                        if (idioma.etiqueta.substringBefore("-") == "es") {
                            Idioma57.aplicar(ctx, idioma.etiqueta)
                            mensaje = "IDIOMA: ${idioma.espanol.uppercase()}"
                        } else if (idioma.traduceUi) {
                            cargando = true
                            alcance.launch {
                                val n = withContext(Dispatchers.IO) {
                                    Idioma57.traducirUi(ctx, idioma.etiqueta) }
                                cargando = false
                                mensaje = if (n != null)
                                    "IDIOMA APLICADO: ${idioma.nativo.uppercase()} · $n TEXTOS TRADUCIDOS EN EL TELÉFONO"
                                else "SIN MODELO DESCARGADO: SE GUARDO EL IDIOMA Y LA INTERFAZ SIGUE EN ESPAÑOL"
                                if (n == null)
                                    Idioma57.aplicar(ctx, idioma.etiqueta)
                            }
                        } else {
                            Idioma57.aplicar(ctx, idioma.etiqueta)
                            mensaje = "IDIOMA GUARDADO PARA FORMATOS; " +
                                "TRADUCCION DE INTERFAZ PRÓXIMAMENTE"
                        }
                    }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(46.dp),
                            contentAlignment = Alignment.Center) {
                            Text(idioma.etiqueta.substringBefore("-")
                                .uppercase(), color = Ambar41,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1)
                        }
                        Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f)) {
                            Text("${idioma.nativo.uppercase()} · " +
                                idioma.etiqueta.uppercase(),
                                color = Crema42, fontSize = 15.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(idioma.espanol.uppercase(),
                                color = Suave43, fontSize = 11.sp,
                                maxLines = 1)
                        }
                        when {
                            idioma.etiqueta == elegido -> Text(
                                Idioma57.t("ELEGIDA"), color = Verde43,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp)
                            idioma.traduceUi -> Text(
                                Idioma57.t(
                                    "TRADUCE LA INTERFAZ EN EL TELÉFONO"),
                                color = Suave43, fontSize = 10.sp)
                            else -> Text("PRÓXIMAMENTE", color = Rojo43,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    } }
}
