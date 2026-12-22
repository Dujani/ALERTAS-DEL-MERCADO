package com.dujani.cryptoalert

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
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Fase 7: URL del servidor, payload de sincronización (contrato
// backend/), parsers de estado/alertas/diagnóstico, push con silencio
// nocturno y clasificación del autodiagnóstico.
class Fase7Test {

    @Test
    fun urlHttpsSiempreValida() {
        assertNull(validarUrlServidor("https://servidor.ejemplo.com"))
        assertNull(validarUrlServidor("https://100.101.102.103:8443"))
    }

    @Test
    fun urlHttpSoloRedLocal() {
        assertNull(validarUrlServidor("http://192.168.1.50:8000"))
        assertNull(validarUrlServidor("http://10.0.0.5:8000"))
        assertNull(validarUrlServidor("http://172.20.0.5:8000"))
        assertNull(validarUrlServidor("http://localhost:8000"))
        assertNull(validarUrlServidor("http://casa.local:8000"))
        assertNull(validarUrlServidor("http://equipo.ts.net:8000"))
        assertNotNull(validarUrlServidor("http://servidor.ejemplo.com"))
        assertNotNull(validarUrlServidor("http://8.8.8.8:8000"))
        assertNotNull(validarUrlServidor(""))
        assertNotNull(validarUrlServidor("no es url"))
    }

    @Test
    fun payloadContratoBackendSinSecretos() {
        val reglas = listOf(
            Regla(
                id = 7, assetId = "btc", tipo = TipoRegla.PRECIO,
                direccion = Direccion.ENCIMA, umbral = 100000.0,
                activa = true, enfriamientoMin = 30
            ),
            Regla(
                id = 8, assetId = "eth", tipo = TipoRegla.VOLUMEN,
                direccion = Direccion.ENCIMA, umbral = 2.0,
                activa = true, enfriamientoMin = 60
            )
        )
        val seguidos = listOf(ACTIVOS.first { it.id == "btc" })
        val payload = payloadSincronizacion(
            reglas, seguidos, "redmagic-dujani", "token-fcm-de-prueba"
        )
        val texto = payload.toString()
        assertTrue(texto.contains("\"cliente_id\":\"regla-7\""))
        assertTrue(texto.contains("\"tipo\":\"precio_mayor\""))
        assertTrue(texto.contains("\"simbolo\":\"BTC\""))
        assertTrue(texto.contains("\"push_token\":\"token-fcm-de-prueba\""))
        // La regla de volumen viaja desactivada: el servidor no la evalúa.
        val reglasJson = payload.getJSONArray("reglas")
        assertFalse(reglasJson.getJSONObject(1).getBoolean("activa"))
        assertTrue(resumenPayload(payload).contains("2 reglas"))
        assertTrue(resumenPayload(payload).contains("con token FCM"))
        val sinFcm = payloadSincronizacion(
            reglas, seguidos, "redmagic-dujani", null
        )
        assertTrue(resumenPayload(sinFcm).contains("sin token FCM"))
    }

    @Test
    fun parseEstadoContratoBackend() {
        val json = """
            {"version":"0.7.0","fcm_configurado":false,
             "fcm_detalle":"Sin credenciales Firebase",
             "alertas_en_cola":3,
             "conteos":{"reglas":5,"seguidos":12,
                        "alertas_pendientes":2},
             "ultima_ejecucion":{"nombre":"precios","ok":true,
                "inicio_en":"2026-12-17T20:00:00+00:00",
                "latencia_ms":450}}
        """.trimIndent()
        val e = parseEstadoServidor(json, 120, 1_700_000_000_000L)
        assertTrue(e.conectado)
        assertEquals("0.7.0", e.version)
        assertEquals(5, e.reglasServidor)
        assertEquals(12, e.seguidosServidor)
        assertEquals(2, e.alertasPendientes)
        assertEquals(3, e.alertasEnCola)
        assertFalse(e.fcmConfigurado)
        assertTrue(e.baseDatosOk)
        assertEquals(1, e.tareas.size)
        assertEquals("precios", e.tareas[0].nombre)
        assertTrue(e.tareas[0].ultimaEn > 0)
    }

    @Test
    fun parseDiagnosticoServidor() {
        val base = EstadoServidor(conectado = true)
        val json = """
            {"fcm_configurado":true,
             "fuentes":[{"fuente":"Kraken","ok":true,
                "detalle":"ticker","latencia_ms":200,
                "ultimo_intento_en":"2026-12-17T20:00:00+00:00"}],
             "ejecuciones":[
                {"nombre":"precios","ok":true,"error":null,
                 "inicio_en":"2026-12-17T20:00:00+00:00",
                 "latencia_ms":300},
                {"nombre":"precios","ok":false,"error":"timeout",
                 "inicio_en":"2026-12-17T19:00:00+00:00",
                 "latencia_ms":9000},
                {"nombre":"rss","ok":true,"error":null,
                 "inicio_en":"2026-12-17T20:00:00+00:00",
                 "latencia_ms":800}]}
        """.trimIndent()
        val e = parseDiagnosticoServidor(json, base)
        assertEquals(2, e.tareas.size)
        assertTrue(e.tareas.first { it.nombre == "precios" }.ok)
        assertEquals(1, e.fuentes.size)
        assertEquals("Kraken", e.fuentes[0].nombre)
    }

    @Test
    fun parseAlertasContratoBackend() {
        val json = """
            {"alertas":[{"id":42,"simbolo":"BTC","tipo":"precio_mayor",
              "titulo":"BTC supera tu umbral","mensaje":"Precio 101000",
              "valor":101000.0,"estado":"pendiente",
              "creada_en":"2026-12-17T20:00:00+00:00"}]}
        """.trimIndent()
        val alertas = parseAlertasServidor(json)
        assertEquals(1, alertas.size)
        assertEquals("42", alertas[0].id)
        assertEquals("btc", alertas[0].assetId)
        assertEquals("BTC", alertas[0].simbolo)
        assertEquals("ALTO", alertas[0].nivel)
        assertFalse(alertas[0].confirmada)
        assertTrue(alertas[0].creadaEn > 0)
    }

    @Test
    fun pushPrioridadesYSilencio() {
        val todas = PrioridadPush.entries.toSet()
        assertTrue(
            debeNotificarPush(
                PrioridadPush.MEDIA, todas, false, 3, 22, 8, true
            )
        )
        // Silencio nocturno: media no, crítica sí si está activada.
        assertFalse(
            debeNotificarPush(
                PrioridadPush.MEDIA, todas, true, 3, 22, 8, true
            )
        )
        assertTrue(
            debeNotificarPush(
                PrioridadPush.CRITICA, todas, true, 3, 22, 8, true
            )
        )
        // Prioridad desactivada nunca notifica.
        assertFalse(
            debeNotificarPush(
                PrioridadPush.ALTA, setOf(PrioridadPush.CRITICA),
                false, 12, 22, 8, true
            )
        )
        assertEquals(PrioridadPush.CRITICA, prioridadDeNivel("CRITICO"))
        assertEquals(PrioridadPush.MEDIA, prioridadDeNivel("MODERADO"))
    }

    @Test
    fun diagnosticoClasificacionYSalud() {
        val ahora = 1_700_000_000_000L
        val ok = ProviderStatus("Kraken", true, 200, "bien", ahora, "cripto")
        val lenta = ProviderStatus(
            "Yahoo", true, 4000, "lenta", ahora, "índices"
        )
        val mala = ProviderStatus("RSS", false, 0, "error 500", ahora, "news")
        assertEquals("OPERATIVA", clasificarFuente(ok, ahora).estado)
        assertEquals("DEGRADADA", clasificarFuente(lenta, ahora).estado)
        assertEquals("CON ERRORES", clasificarFuente(mala, ahora).estado)
        assertEquals(
            "SIN COMPROBAR", clasificarFuente(null, ahora).estado
        )
        assertNull(saludGeneral(emptyList(), ahora))
        val salud = saludGeneral(listOf(ok, lenta, mala), ahora)
        assertNotNull(salud)
        assertEquals(51, salud)
    }

    @Test
    fun reintentosBackoff() {
        assertEquals(4, esperaReintentoSegundos(1))
        assertEquals(60, esperaReintentoSegundos(10))
    }
}
