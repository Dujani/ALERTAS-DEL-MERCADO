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
import org.junit.Assert.fail
import org.junit.Test
import kotlin.math.abs

// Fase 6: indicadores con series conocidas, motor local, enrutado,
// gasto, consentimiento, enmascarado y parsers de proveedores con
// fixtures de la forma documentada oficialmente (sin claves reales).
class Fase6Test {

    private fun contextoAlcista(): ContextoIA {
        val cierres = (0 until 90).map { 100.0 + it * 0.8 }
        val def = ACTIVOS.first { it.id == "btc" }
        return ContextoIA(
            def = def,
            quote = Quote(
                "btc", cierres.last(), 2.4, cierres.takeLast(24),
                "Kraken", 1_700_000_000_000L, datoEn = 1_700_000_000_000L
            ),
            cierres = cierres, fuenteSerie = "Kraken histórico",
            serieEn = 1_700_000_000_000L, anomalia = null,
            correlaciones = emptyList(), simbolos = mapOf("btc" to "BTC"),
            expedientes = emptyList(), eventosProximos = emptyList(),
            miedoCodicia = null, ballenasResumen = null,
            ahoraMs = 1_700_000_000_000L
        )
    }

    @Test
    fun indicadoresSerieConocida() {
        val cierres = (1..60).map { it.toDouble() }
        assertEquals(55.5, mediaMovil(cierres, 10)!!, 0.001)
        assertNull(mediaMovil(cierres, 61))
        // Serie siempre creciente: RSI Wilder = 100.
        assertEquals(100.0, rsi(cierres)!!, 0.001)
        // Serie siempre decreciente: RSI = 0.
        assertEquals(0.0, rsi(cierres.reversed())!!, 0.001)
        val ema21 = ema(cierres, 21)
        assertNotNull(ema21)
        assertTrue(ema21!! in 40.0..60.0)
        val macdV = macd(cierres)
        assertNotNull(macdV)
        assertTrue(macdV!!.linea > 0)
        val sr = soporteResistencia(cierres)!!
        assertEquals(1.0, sr.first, 0.001)
        assertEquals(60.0, sr.second, 0.001)
        assertNull(rsi(listOf(1.0, 2.0, 3.0)))
    }

    @Test
    fun motorLocalAlcistaConEvidenciasYRiesgos() {
        val analisis = analizarLocal(contextoAlcista())
        assertEquals("Local", analisis.modoUsado)
        assertTrue(analisis.puntuacion > 0)
        assertTrue(analisis.evidencias.any { it.titulo.contains("RSI") })
        assertTrue(analisis.evidencias.any { it.titulo.contains("EMA 21") })
        assertTrue(analisis.riesgos.isNotEmpty())
        assertTrue(analisis.invalidacion.contains("soporte"))
        assertEquals(3, analisis.escenarios.size)
        assertTrue(analisis.confianza in 10..90)
        assertEquals(0.0, analisis.costeUsd!!, 0.0)
        // Sin certezas de compra/venta en el resumen.
        assertTrue(analisis.resumen.contains("no una recomendación"))
    }

    @Test
    fun motorLocalSinSerieNoInventa() {
        val ctx = contextoAlcista().copy(cierres = emptyList(), quote = null)
        val analisis = analizarLocal(ctx)
        assertEquals(0, analisis.puntuacion)
        assertTrue(analisis.riesgos.any { it.contains("Serie histórica corta") })
        assertTrue(analisis.invalidacion.contains("Sin serie suficiente"))
    }

    @Test
    fun promptExactoConEvidenciasYFuentes() {
        val ctx = contextoAlcista()
        val prompt = construirPrompt(ctx, analizarLocal(ctx))
        assertTrue(prompt.contains("BTC"))
        assertTrue(prompt.contains("Kraken"))
        assertTrue(prompt.contains("Correlación no es causalidad"))
        assertTrue(prompt.contains("INVALIDACIÓN"))
        assertTrue(estimarTokens(prompt) > 50)
    }

    @Test
    fun enrutadoAutomaticoReglasVisibles() {
        // Sin conexión: Local aunque haya clave.
        assertEquals(
            ModoIA.LOCAL,
            enrutarAutomatico(false, true, true, 0.0, 5.0, 0.01, true).modo
        )
        // Complejo con servidor propio: Nube.
        assertEquals(
            ModoIA.NUBE,
            enrutarAutomatico(true, true, true, 0.0, 5.0, 0.01, true).modo
        )
        // Con clave y presupuesto: Online.
        assertEquals(
            ModoIA.ONLINE,
            enrutarAutomatico(true, true, false, 1.0, 5.0, 0.01, false).modo
        )
        // Coste sobre el límite: Local para no gastar.
        assertEquals(
            ModoIA.LOCAL,
            enrutarAutomatico(true, true, false, 4.99, 5.0, 0.10, false).modo
        )
        // Sin clave ni servidor: Local.
        assertEquals(
            ModoIA.LOCAL,
            enrutarAutomatico(true, false, false, 0.0, 5.0, 0.01, false).modo
        )
        // Sin clave pero con servidor: Nube.
        assertEquals(
            ModoIA.NUBE,
            enrutarAutomatico(true, false, true, 0.0, 5.0, 0.01, false).modo
        )
    }

    @Test
    fun limiteGastoYContadorMensual() {
        assertTrue(puedeGastar(1.0, 5.0, 0.50))
        assertFalse(puedeGastar(4.90, 5.0, 0.50))
        assertTrue(puedeGastar(100.0, 0.0, 0.50)) // 0 = sin límite fijado
        assertTrue(puedeGastar(4.90, 5.0, null)) // coste desconocido
        assertEquals(62, porcentajeGasto(3.10, 5.0))
        val diciembre = 1_766_000_000_000L // 2025-12 aprox. UTC
        assertEquals(
            2.5, gastoVigente(2.5, claveMes(diciembre), diciembre), 0.0
        )
        assertEquals(
            0.0, gastoVigente(2.5, "2000-01", diciembre), 0.0
        )
        // Coste con precios verificados 2026-12-17.
        val coste = costeEstimadoUsd(ProveedorIA.OPENAI, 10_000, 700)!!
        assertEquals(10_000 * 0.10 / 1e6 + 700 * 0.50 / 1e6, coste, 1e-9)
        assertNull(costeEstimadoUsd(ProveedorIA.COMPATIBLE, 10_000))
    }

    @Test
    fun claveEnmascaradaYConsentimientoPorDestino() {
        val enmascarada = enmascararClave("sk-clave-de-prueba-1234")
        assertTrue(enmascarada.endsWith("1234"))
        assertFalse(enmascarada.contains("clave-de-prueba"))
        assertEquals("••••", enmascararClave("abc"))
        val destino = destinoEnvio(
            ModoIA.ONLINE, ProveedorIA.OPENAI, "gpt-6-luna", ""
        )
        assertTrue(necesitaConsentimiento(destino, ""))
        assertFalse(necesitaConsentimiento(destino, destino))
        val otroModelo = destinoEnvio(
            ModoIA.ONLINE, ProveedorIA.OPENAI, "otro-modelo", ""
        )
        assertTrue(necesitaConsentimiento(otroModelo, destino))
    }

    @Test
    fun parsersProveedoresConUsage() {
        val openai = parseRespuestaOpenAI(
            """{"choices":[{"message":{"content":"RESUMEN: sesgo alcista."}}],
               "usage":{"prompt_tokens":1200,"completion_tokens":300}}"""
        )
        assertEquals(1200, openai.tokensEntrada)
        assertEquals(300, openai.tokensSalida)
        assertTrue(openai.texto.contains("alcista"))

        val anthropic = parseRespuestaAnthropic(
            """{"type":"message","content":[{"type":"text",
               "text":"RESUMEN: neutral."}],
               "usage":{"input_tokens":900,"output_tokens":200}}"""
        )
        assertEquals(900, anthropic.tokensEntrada)
        assertEquals(200, anthropic.tokensSalida)

        val gemini = parseRespuestaGemini(
            """{"candidates":[{"content":{"parts":[{"text":"RESUMEN: bajista."}]}}],
               "usageMetadata":{"promptTokenCount":800,
               "candidatesTokenCount":150}}"""
        )
        assertEquals(800, gemini.tokensEntrada)
        assertEquals(150, gemini.tokensSalida)

        try {
            parseRespuestaOpenAI(
                """{"error":{"message":"clave no válida"}}"""
            )
            fail("debió lanzar")
        } catch (e: IllegalStateException) {
            assertTrue(e.message!!.contains("clave no válida"))
        }
    }

    @Test
    fun cuerposSinClaveYFusionRemota() {
        val prompt = "Analiza BTC con las evidencias."
        assertTrue(cuerpoOpenAI("gpt-6-luna", prompt).contains("gpt-6-luna"))
        assertTrue(
            cuerpoAnthropic("claude-haiku-5-5", prompt)
                .contains("claude-haiku-5-5")
        )
        assertTrue(cuerpoGemini(prompt).contains("Analiza BTC"))
        val local = analizarLocal(contextoAlcista())
        val fusion = fusionarRemoto(
            local, RespuestaIA("RESUMEN: impulso alcista medido.", 100, 50),
            ModoIA.ONLINE, "OpenAI", "gpt-6-luna", 0.001, 123L
        )
        assertEquals("Online", fusion.modoUsado)
        assertEquals(local.evidencias, fusion.evidencias)
        assertEquals(100, fusion.tokensEntrada)
        assertTrue(abs((fusion.costeUsd ?: 0.0) - 0.001) < 1e-9)
    }

    @Test
    fun historialSerializaEvidencias() {
        val analisis = analizarLocal(contextoAlcista())
        val recuperado = AnalisisIAEntity.de(analisis).aAnalisis()
        assertEquals(analisis.simbolo, recuperado.simbolo)
        assertEquals(analisis.evidencias.size, recuperado.evidencias.size)
        assertEquals(
            analisis.evidencias.first().titulo,
            recuperado.evidencias.first().titulo
        )
        assertEquals(analisis.escenarios.size, recuperado.escenarios.size)
    }
}
