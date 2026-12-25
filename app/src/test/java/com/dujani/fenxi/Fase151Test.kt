// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.apis.ApisGratuitasCore
import com.dujani.fenxi.apis.CatalogoApis
import com.dujani.fenxi.graficas.FuentesExternas148
import com.dujani.fenxi.graficas.FuentesExternas148.Resultado151
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.net.SocketTimeoutException

class Fase151Test {
    // Respuestas reales grabadas y limpiadas el 2026-12-25
    // (OKX, Hyperliquid y Deribit en vivo; Farside 403 y
    // SoSoValue 401 sin clave medidos el mismo dia).
    @Test fun respuestasRealesGrabadas151() {
        assertEquals(0.0000190719522179,
            FuentesExternas148.parseOkxFunding148(
            """{"code":"0","data":[{"fundingRate":""" +
            """"0.0000190719522179","instId":"BTC-USDT-SWAP"}]}""")!!,
            1e-15)
        assertEquals(1727044567.9238495,
            FuentesExternas148.parseOkxOi148(
            """{"code":"0","data":[{"oiUsd":""" +
            """"1727044567.92384950573442"}]}""")!!, 0.001)
        val hl = FuentesExternas148.parseHyperliquid148(
            """[{"universe":[{"name":"BTC","maxLeverage":40}]},""" +
            """[{"funding":"0.0000125","openInterest":"49228.91546"}]]""",
            "BTC")
        assertNotNull(hl)
        assertEquals(0.0000125, hl!!.first, 1e-12)
        val deribit = FuentesExternas148.parseDeribit148(
            """{"result":[{"instrument_name":""" +
            """"BTC-29JAN27-36000-P","open_interest":616.4},""" +
            """{"instrument_name":"BTC-27MAR27-60000-C",""" +
            """"open_interest":800.0}]}""")
        assertEquals(800.0 / 616.4, deribit!!, 0.001)
        // SoSoValue formato oficial documentado.
        val soso = FuentesExternas148.parseSoSoValue151(
            """{"code":0,"data":[{"date":"2026-12-24",""" +
            """"total_net_inflow":281700000.0}]}""")
        assertNotNull(soso)
        assertEquals(281.7, soso!!.netoMillones, 0.001)
        assertEquals("2026-12-24", soso.fecha)
    }

    @Test fun clasificacionYReintento151() {
        assertEquals(Resultado151.BLOQUEO,
            FuentesExternas148.clasificarHttp151(403, "cf"))
        assertEquals(Resultado151.BLOQUEO,
            FuentesExternas148.clasificarHttp151(405, ""))
        assertEquals(Resultado151.LIMITE,
            FuentesExternas148.clasificarHttp151(429, ""))
        assertEquals(Resultado151.CLAVE_FALTANTE,
            FuentesExternas148.clasificarHttp151(401, ""))
        assertEquals(Resultado151.VACIA,
            FuentesExternas148.clasificarHttp151(200, " "))
        assertEquals(Resultado151.CAIDA,
            FuentesExternas148.clasificarHttp151(503, "x"))
        assertEquals(Resultado151.TIEMPO_AGOTADO,
            FuentesExternas148.clasificarExcepcion151(
                SocketTimeoutException()))
        // Reintenta fallo transitorio y no bloqueo/clave.
        var n = 0
        val ok = FuentesExternas148.reintentar151(
            dormir = {}) { _ ->
            n++
            if (n < 3) Resultado151.CAIDA to null
            else Resultado151.RESPONDIO to "dato" }
        assertEquals("dato", ok.second); assertEquals(3, ok.third)
        val bloqueo = FuentesExternas148.reintentar151(
            dormir = {}) { _ -> Resultado151.BLOQUEO to null }
        assertEquals(1, bloqueo.third)
        val vacia = FuentesExternas148.reintentar151(
            dormir = {}) { _ -> Resultado151.VACIA to null }
        assertEquals(3, vacia.third); assertNull(vacia.second)
    }

    @Test fun derivadosCalibrado151() {
        // Ruido normal real de hoy: no aparece ventana.
        val ruido = listOf(
            FuentesExternas148.aporteFunding151("OKX",
                0.00001907, 0.0001, 1.7e9, null),
            FuentesExternas148.aporteFunding151(
                "Hyperliquid", 0.0000125, 0.00005,
                49228.0, null))
        val pRuido = FuentesExternas148
            .puntuacionDerivados151(ruido)!!
        assertTrue(pRuido < 1.0)
        // Presion significativa combinada: si aparece.
        val fuerte = listOf(
            FuentesExternas148.aporteFunding151("OKX",
                0.0002, 0.0001, 110.0, 100.0),
            FuentesExternas148.aporteFunding151(
                "Hyperliquid", 0.0001, 0.00005, 50.0, 50.0),
            FuentesExternas148.aporteDeribit151(1.32))
        assertTrue(FuentesExternas148
            .puntuacionDerivados151(fuerte)!! >= 1.0)
        // Una fuente sola necesita doble umbral.
        val sola = listOf(FuentesExternas148
            .aporteFunding151("OKX", 0.0001, 0.0001,
                100.0, null))
        assertEquals(1.0, FuentesExternas148
            .puntuacionDerivados151(sola)!!, 0.001)
    }

    @Test fun catalogoYConectadas151() {
        assertFalse("SEC EDGAR" in
            FuentesExternas148.conectadas148)
        val binance = CatalogoApis.catalogo
            .first { it.id == "binance" }
        val bybit = CatalogoApis.catalogo
            .first { it.id == "bybit" }
        assertFalse(binance.pideClave)
        assertFalse(bybit.pideClave)
        assertTrue(binance.aporta.contains("sin clave"))
        assertEquals(ApisGratuitasCore.Gratuidad.SIN_CLAVE,
            ApisGratuitasCore.gratuidad(binance).first)
        val soso = CatalogoApis.catalogo
            .first { it.id == "sosovalue" }
        assertTrue(soso.pideClave)
        assertEquals(
            ApisGratuitasCore.Gratuidad.CON_REGISTRO,
            ApisGratuitasCore.gratuidad(soso).first)
        assertTrue(soso.aporta.contains("10.000"))
        // Verificacion Hyperliquid por POST en el codigo.
        val catalogo = File("src/main/java/com/dujani/" +
            "fenxi/apis/CatalogoApis.kt").readText()
        assertTrue(catalogo.contains("metaAndAssetCtxs"))
        assertTrue(catalogo.contains("desde la red del"))
    }

    @Test fun evidenciaYDescarga151() {
        val ui = File("src/main/java/com/dujani/fenxi/" +
            "diseno/PrimitivasPantallasUi.kt").readText()
        assertTrue(ui.contains("hayVelas151"))
        assertTrue(ui.contains("informe151"))
        assertTrue(ui.contains("PRÓXIMAMENTE"))
        val grafico = File("src/main/java/com/dujani/" +
            "fenxi/diseno/GraficoIndicadores121.kt")
            .readText()
        assertTrue(grafico.contains("segundaLinea151"))
        val ia = File("src/main/java/com/dujani/fenxi/" +
            "analisis/Algoritmos31.kt").readText()
        assertTrue(ia.contains("EVIDENCIA FONDOS/ETF"))
        val fuentes = File("src/main/java/com/dujani/" +
            "fenxi/graficas/FuentesExternas148.kt")
            .readText()
        // Fallos no se cachean: solo se guarda al responder.
        assertTrue(fuentes.contains(
            "if (resultado == Resultado151.RESPONDIO"))
        assertTrue(fuentes.contains("newFixedThreadPool(4)"))
        assertTrue(fuentes.contains("enCurso151"))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 154"))
        assertTrue(gradle.contains("1.5.7-fase153"))
    }
}
