package com.dujani.cryptoalert.servidor

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.trading.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.util.Calendar
import java.util.TimeZone

// ---------- Fase 7: backend 24/7, push y autodiagnóstico ----------
// Sin servidor de Dujani ni proyecto Firebase no hay 24/7 real: la app
// lo dice y usa WorkManager como respaldo declarado.

data class EstadoServidor(
    val conectado: Boolean,
    val nombre: String = "",
    val version: String = "",
    val latenciaMs: Long = 0,
    val comprobadoEn: Long = 0,
    val detalle: String = "Sin servidor conectado",
    val tareas: List<TareaServidor> = emptyList(),
    val fuentes: List<ProviderStatus> = emptyList(),
    val alertasPendientes: Int = 0,
    val fcmConfigurado: Boolean = false,
    val baseDatosOk: Boolean = false,
    val uptimeSegundos: Long = 0,
    val reglasServidor: Int = 0,
    val seguidosServidor: Int = 0,
    val alertasEnCola: Int = 0
)

data class TareaServidor(
    val nombre: String,
    val ok: Boolean,
    val ultimaEn: Long,
    val detalle: String,
    val latenciaMs: Long = 0
)

data class AlertaServidor(
    val id: String,
    val assetId: String,
    val simbolo: String = "",
    val puntuacion: Int = 0,
    val titulo: String,
    val detalle: String,
    val nivel: String,
    val precio: Double?,
    val creadaEn: Long,
    val confirmada: Boolean = false
)

/** HTTPS exigido; HTTP solo red local declarada (Casa). */
fun validarUrlServidor(url: String): String? {
    val limpia = url.trim().trimEnd('/')
    if (limpia.isBlank()) return "Falta la URL de tu servidor Casa/Rentado."
    val uri = try {
        URI(limpia)
    } catch (_: Exception) {
        return "La URL no es válida."
    }
    val host = uri.host?.lowercase() ?: return "La URL no tiene servidor."
    if (uri.scheme == "https") return null
    if (uri.scheme == "http" && esRedLocal(host)) return null
    return "Se exige HTTPS. HTTP solo se acepta en red local declarada " +
        "(192.168.x.x, 10.x.x.x, 172.16-31.x.x, localhost o .local)."
}

fun esRedLocal(host: String): Boolean {
    val h = host.lowercase()
    if (h == "localhost" || h.endsWith(".local") || h.endsWith(".ts.net")) {
        return true
    }
    val partes = h.split(".").mapNotNull { it.toIntOrNull() }
    if (partes.size != 4) return false
    return partes[0] == 10 ||
        (partes[0] == 192 && partes[1] == 168) ||
        (partes[0] == 172 && partes[1] in 16..31) ||
        partes[0] == 127 ||
        (partes[0] == 100 && partes[1] in 64..127)
}

    "$tipo · ${url.trim().trimEnd('/')}"

/**
 * Payload exacto que se enviará al servidor (contrato backend/).
 * La vista previa lo muestra antes del consentimiento; nunca incluye
 * el token del servidor ni claves IA.
 */
fun payloadSincronizacion(
    reglas: List<Regla>,
    seguidos: List<AssetDef>,
    dispositivo: String,
    fcmToken: String?
): JSONObject {
    val reglasJson = JSONArray()
    reglas.forEach { r ->
        val def = ACTIVOS.firstOrNull { it.id == r.assetId }
        val tipo = when (r.tipo) {
            TipoRegla.PRECIO ->
                if (r.direccion == Direccion.ENCIMA) "precio_mayor"
                else "precio_menor"
            TipoRegla.VAR_1H, TipoRegla.VAR_24H ->
                if (r.direccion == Direccion.ENCIMA) "variacion_pct_mayor"
                else "variacion_pct_menor"
            // Volumen: el servidor no lo evalúa aún; viaja como variación
            // desactivada para no fingir vigilancia que no existe.
            TipoRegla.VOLUMEN -> "variacion_pct_mayor"
        }
        reglasJson.put(
            JSONObject()
                .put("cliente_id", "regla-${r.id}")
                .put("simbolo", def?.simbolo ?: r.assetId.uppercase())
                .put("tipo", tipo)
                .put("umbral", r.umbral)
                .put("activa", r.activa && r.tipo != TipoRegla.VOLUMEN)
                .put("enfriamiento_minutos", r.enfriamientoMin)
        )
    }
    val seguidosJson = JSONArray()
    seguidos.forEach { d ->
        seguidosJson.put(
            JSONObject().put("simbolo", d.simbolo).put("nombre", d.nombre)
        )
    }
    val disp = JSONObject()
        .put("cliente_id", dispositivo)
        .put("nombre", "Crypto Alert AI Android")
        .put("plataforma", "android")
    if (fcmToken != null) disp.put("push_token", fcmToken)
    return JSONObject()
        .put("dispositivo", disp)
        .put("reglas", reglasJson)
        .put("seguidos", seguidosJson)
}

fun resumenPayload(payload: JSONObject): String {
    val reglas = payload.optJSONArray("reglas")?.length() ?: 0
    val seguidos = payload.optJSONArray("seguidos")?.length() ?: 0
    val fcm = payload.optJSONObject("dispositivo")
        ?.has("push_token") == true
    return "$reglas reglas y $seguidos activos seguidos" +
        if (fcm) ", con token FCM de este teléfono." else ", sin token FCM."
}

fun parseEstadoServidor(
    json: String, latenciaMs: Long, ahoraMs: Long
): EstadoServidor {
    val raiz = JSONObject(json)
    val conteos = raiz.optJSONObject("conteos") ?: JSONObject()
    val tareas = ArrayList<TareaServidor>()
    raiz.optJSONObject("ultima_ejecucion")?.let { u ->
        tareas += TareaServidor(
            nombre = u.optString("nombre"),
            ok = u.optBoolean("ok"),
            ultimaEn = parseIsoMs(u.optString("inicio_en")),
            detalle = "Última ejecución registrada en el servidor",
            latenciaMs = u.optLong("latencia_ms")
        )
    }
    return EstadoServidor(
        conectado = true,
        nombre = "Servidor propio",
        version = raiz.optString("version"),
        latenciaMs = latenciaMs,
        comprobadoEn = ahoraMs,
        detalle = raiz.optString("fcm_detalle", "En línea"),
        tareas = tareas,
        alertasPendientes = conteos.optInt("alertas_pendientes"),
        fcmConfigurado = raiz.optBoolean("fcm_configurado"),
        // Si /v1/estado responde con conteos, PostgreSQL respondió.
        baseDatosOk = raiz.has("conteos"),
        reglasServidor = conteos.optInt("reglas"),
        seguidosServidor = conteos.optInt("seguidos"),
        alertasEnCola = raiz.optInt("alertas_en_cola")
    )
}

/** Diagnóstico del servidor: tareas y fuentes reales registradas. */
fun parseDiagnosticoServidor(
    json: String, base: EstadoServidor
): EstadoServidor {
    val raiz = JSONObject(json)
    val tareas = ArrayList<TareaServidor>()
    val ejecuciones = raiz.optJSONArray("ejecuciones") ?: JSONArray()
    val vistas = HashSet<String>()
    for (i in 0 until ejecuciones.length()) {
        val e = ejecuciones.optJSONObject(i) ?: continue
        val nombre = e.optString("nombre")
        if (!vistas.add(nombre)) continue
        tareas += TareaServidor(
            nombre = nombre,
            ok = e.optBoolean("ok"),
            ultimaEn = parseIsoMs(e.optString("inicio_en")),
            detalle = e.optString("error").ifBlank { "Correcta" },
            latenciaMs = e.optLong("latencia_ms")
        )
    }
    val fuentes = ArrayList<ProviderStatus>()
    val arrFuentes = raiz.optJSONArray("fuentes") ?: JSONArray()
    for (i in 0 until arrFuentes.length()) {
        val f = arrFuentes.optJSONObject(i) ?: continue
        fuentes += ProviderStatus(
            nombre = f.optString("fuente"),
            ok = f.optBoolean("ok"),
            latenciaMs = f.optLong("latencia_ms"),
            detalle = f.optString("detalle"),
            comprobadoEn = parseIsoMs(f.optString("ultimo_intento_en")),
            cobertura = "Servidor"
        )
    }
    return base.copy(
        tareas = if (tareas.isNotEmpty()) tareas else base.tareas,
        fuentes = fuentes
    )
}

fun parseIsoMs(iso: String): Long {
    if (iso.isBlank()) return 0L
    return try {
        java.time.Instant.parse(
            if (iso.endsWith("Z") || iso.contains("+")) iso else iso + "Z"
        ).toEpochMilli()
    } catch (_: Exception) {
        0L
    }
}

fun parseAlertasServidor(json: String): List<AlertaServidor> {
    val raiz = JSONObject(json)
    val arr = raiz.optJSONArray("alertas") ?: JSONArray()
    val salida = ArrayList<AlertaServidor>()
    for (i in 0 until arr.length()) {
        val a = arr.optJSONObject(i) ?: continue
        val simbolo = a.optString("simbolo")
        val def = ACTIVOS.firstOrNull {
            it.simbolo.equals(simbolo, ignoreCase = true)
        }
        salida += AlertaServidor(
            id = a.opt("id")?.toString() ?: "",
            assetId = def?.id ?: simbolo.lowercase(),
            simbolo = simbolo,
            puntuacion = when (a.optString("tipo")) {
                "precio_mayor", "precio_menor" -> 85
                else -> 65
            },
            titulo = a.optString("titulo"),
            detalle = a.optString("mensaje"),
            nivel = when (a.optString("tipo")) {
                "precio_mayor", "precio_menor" -> "ALTO"
                else -> "MODERADO"
            },
            precio = if (a.isNull("valor")) null else a.optDouble("valor"),
            creadaEn = parseIsoMs(a.optString("creada_en")),
            confirmada = a.optString("estado") == "confirmada"
        )
    }
    return salida
}

// ---------- Push: prioridades y silencio nocturno ----------

enum class PrioridadPush(val etiqueta: String, val detalle: String) {
    CRITICA("Crítica", "Entrada / salida inmediata, ruptura de nivel clave"),
    ALTA("Alta", "Señal fuerte o cambio de tendencia"),
    MEDIA("Media", "Movimientos relevantes del mercado"),
    BAJA("Baja", "Resumen y noticias generales")
}

fun prioridadDeNivel(nivel: String): PrioridadPush = when (nivel.uppercase()) {
    "CRITICO", "CRÍTICO", "CRITICA" -> PrioridadPush.CRITICA
    "ALTO", "ALTA" -> PrioridadPush.ALTA
    "MODERADO", "MEDIA", "MEDIO" -> PrioridadPush.MEDIA
    else -> PrioridadPush.BAJA
}

/** ¿Debe sonar ahora según prioridades activas y silencio nocturno? */
fun debeNotificarPush(
    prioridad: PrioridadPush,
    activas: Set<PrioridadPush>,
    silencioActivo: Boolean,
    horaLocal: Int,
    silencioInicio: Int,
    silencioFin: Int,
    criticasInmediatas: Boolean
): Boolean {
    if (prioridad !in activas) return false
    if (prioridad == PrioridadPush.CRITICA && criticasInmediatas) return true
    if (!silencioActivo) return true
    val enSilencio = if (silencioInicio <= silencioFin) {
        horaLocal in silencioInicio until silencioFin
    } else {
        horaLocal >= silencioInicio || horaLocal < silencioFin
    }
    // Durante el silencio solo pasan las críticas.
    return !enSilencio || prioridad == PrioridadPush.CRITICA
}

fun horaLocalMexico(ahoraMs: Long): Int {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("America/Mexico_City"))
    cal.timeInMillis = ahoraMs
    return cal.get(Calendar.HOUR_OF_DAY)
}

// ---------- Autodiagnóstico ----------

data class DiagnosticoFuente(
    val nombre: String,
    val detalle: String,
    val estado: String, // OPERATIVA / DEGRADADA / CON ERRORES / SIN COMPROBAR
    val latenciaMs: Long,
    val comprobadoEn: Long,
    val ultimoError: String?
)

fun clasificarFuente(estado: ProviderStatus?, ahoraMs: Long): DiagnosticoFuente {
    if (estado == null) {
        return DiagnosticoFuente(
            "Sin comprobar", "Aún sin medición en esta sesión",
            "SIN COMPROBAR", 0, 0, null
        )
    }
    val edadMin = (ahoraMs - estado.comprobadoEn) / 60_000L
    val clasificacion = when {
        !estado.ok -> "CON ERRORES"
        estado.latenciaMs > 1500 || edadMin > 30 -> "DEGRADADA"
        else -> "OPERATIVA"
    }
    return DiagnosticoFuente(
        nombre = estado.nombre,
        detalle = estado.cobertura.ifBlank { estado.detalle },
        estado = clasificacion,
        latenciaMs = estado.latenciaMs,
        comprobadoEn = estado.comprobadoEn,
        ultimoError = if (estado.ok) null else estado.detalle
    )
}

/** Salud general 0-100 desde estados medidos; null sin mediciones. */
fun saludGeneral(estados: List<ProviderStatus>, ahoraMs: Long): Int? {
    if (estados.isEmpty()) return null
    var puntos = 0.0
    estados.forEach { e ->
        puntos += when (clasificarFuente(e, ahoraMs).estado) {
            "OPERATIVA" -> 100.0
            "DEGRADADA" -> 55.0
            else -> 0.0
        }
    }
    return (puntos / estados.size).toInt().coerceIn(0, 100)
}

/** Backoff exponencial de reintentos: 2 s → 4 s → 8 s… tope 60 s. */
fun esperaReintentoSegundos(intento: Int): Int {
    var espera = 2
    repeat(intento.coerceIn(0, 5)) { espera *= 2 }
    return espera.coerceAtMost(60)
}
