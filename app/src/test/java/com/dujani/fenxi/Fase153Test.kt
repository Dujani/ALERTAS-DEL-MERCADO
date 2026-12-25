// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Algoritmos31
import com.dujani.fenxi.analisis.CacheCalculo92
import com.dujani.fenxi.analisis.Complemento128
import com.dujani.fenxi.graficas.Vela
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.trading.Escaner153
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Calendar
import java.util.TimeZone

class Fase153Test {

    private val btc = AssetDef("btc", "BTC", "Bitcoin",
        Categoria.CRIPTO, "Kraken", "XXBTZUSD")
    private val nvda = AssetDef("nvda", "NVDA", "Nvidia",
        Categoria.ACCIONES, "Yahoo Finance", "NVDA")

    private fun msUtc(anio: Int, mes: Int, dia: Int,
                      hora: Int, minuto: Int): Long {
        val c = Calendar.getInstance(
            TimeZone.getTimeZone("UTC"))
        c.set(anio, mes - 1, dia, hora, minuto, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun diarias(cierres: List<Double>,
                        volumen: Double = 50_000.0):
            List<Vela> {
        val base = msUtc(2026, 12, 1, 0, 0)
        return cierres.mapIndexed { i, c ->
            Vela(base + i * 86_400_000L, c, c + 1.0,
                maxOf(0.01, c - 1.0), c, volumen) }
    }

    @Test fun rupturaRangoApertura153() {
        val ahora = msUtc(2026, 12, 25, 12, 0)
        val base = msUtc(2026, 12, 25, 0, 0)
        val velas5 = listOf(
            Vela(base, 102.0, 108.0, 100.0, 105.0, 10.0),
            Vela(base + 300_000, 105.0, 110.0, 103.0,
                109.0, 12.0),
            Vela(base + 600_000, 109.0, 109.5, 104.0,
                106.0, 9.0),
            // Primer cierre completo sobre el maximo 110.
            Vela(base + 900_000, 106.0, 112.0, 106.0,
                111.0, 20.0),
            Vela(base + 1_200_000, 111.0, 113.0, 110.5,
                112.0, 22.0))
        val r = Escaner153.detectar153(btc,
            diarias(List(20) { 100.0 }), velas5, null,
            "SIN PREMERCADO EN CRIPTO 24/7", 1.0,
            10_000.0, ahora)
        val c = r.candidatos.firstOrNull {
            it.setup == Escaner153.TipoSetup153
                .RUPTURA_RANGO_APERTURA }
        assertNotNull(c)
        assertEquals(111.0, c!!.entrada, 0.001)
        assertEquals(105.0, c.stop, 0.001)
        assertEquals(123.0, c.objetivo, 0.001)
        assertTrue(c.vigente)
        assertTrue(c.evidencia.any {
            it.contains("VENTANA EQUIVALENTE") })
        // Si el ultimo cierre vuelve bajo el maximo, el
        // setup se declara invalidado, no vigente.
        val velasInvalidas = velas5.dropLast(1) +
            Vela(base + 1_200_000, 111.0, 111.5, 108.0,
                109.0, 22.0)
        val r2 = Escaner153.detectar153(btc,
            diarias(List(20) { 100.0 }), velasInvalidas,
            null, "SIN PREMERCADO", 1.0, 10_000.0, ahora)
        val c2 = r2.candidatos.first {
            it.setup == Escaner153.TipoSetup153
                .RUPTURA_RANGO_APERTURA }
        assertFalse(c2.vigente)
        assertTrue(c2.evidencia.any {
            it.contains("INVALIDADO") })
        // Una mecha sobre el maximo sin cerrar encima no
        // es ruptura.
        val soloMecha = velas5.take(3) +
            Vela(base + 900_000, 106.0, 115.0, 106.0,
                109.0, 20.0)
        val r3 = Escaner153.detectar153(btc,
            diarias(List(20) { 100.0 }), soloMecha, null,
            "SIN PREMERCADO", 1.0, 10_000.0, ahora)
        assertTrue(r3.candidatos.none {
            it.setup == Escaner153.TipoSetup153
                .RUPTURA_RANGO_APERTURA })
    }

    @Test fun banderaAlcista153() {
        val cierres = listOf(100.0, 101.0, 102.0, 103.0,
            104.0, 105.0, 106.0, 107.0, 108.0, 110.0,
            112.0, 112.0, 111.0, 112.5, 111.5, 112.0)
        val r = Escaner153.detectar153(nvda,
            diarias(cierres), emptyList(), null,
            "SIN PREMERCADO REAL HOY", 1.0, 10_000.0,
            msUtc(2026, 12, 25, 12, 0))
        val c = r.candidatos.firstOrNull {
            it.setup == Escaner153.TipoSetup153
                .BANDERA_ALCISTA }
        assertNotNull(c)
        assertEquals(112.0, c!!.entrada, 0.001)
        // Minimo real de las cinco velas de la bandera:
        // cierre 111 menos 1 de minimo de vela.
        assertEquals(110.0, c.stop, 0.001)
        assertEquals(116.0, c.objetivo, 0.001)
        assertTrue(c.evidencia.any {
            it.contains("MASTIL") &&
                it.contains("+12.00 %") })
        // Subida de solo 5 % no es bandera alcista.
        val floja = cierres.mapIndexed { i, v ->
            if (i == 0) 107.0 else v }
        val r2 = Escaner153.detectar153(nvda,
            diarias(floja), emptyList(), null,
            "SIN PREMERCADO", 1.0, 10_000.0,
            msUtc(2026, 12, 25, 12, 0))
        assertTrue(r2.candidatos.none {
            it.setup == Escaner153.TipoSetup153
                .BANDERA_ALCISTA })
    }

    @Test fun reboteSobreventaRsiWilder153() {
        // RSI Wilder: plano 50, todo subida 100, sin
        // cierres suficientes null.
        assertEquals(50.0, Escaner153.rsiWilder153(
            List(20) { 100.0 })!!, 0.001)
        assertEquals(100.0, Escaner153.rsiWilder153(
            (1..20).map { it.toDouble() })!!, 0.001)
        assertNull(Escaner153.rsiWilder153(
            List(10) { 100.0 }))
        val cierres = (0..28).map { 100.0 - it } + 74.0
        val rsiAyer = Escaner153.rsiWilder153(
            cierres.dropLast(1))!!
        assertTrue(rsiAyer < 30.0)
        val r = Escaner153.detectar153(nvda,
            diarias(cierres), emptyList(), null,
            "SIN PREMERCADO", 1.0, 10_000.0,
            msUtc(2026, 12, 25, 12, 0))
        val c = r.candidatos.firstOrNull {
            it.setup == Escaner153.TipoSetup153
                .REBOTE_SOBREVENTA }
        assertNotNull(c)
        assertEquals(74.0, c!!.entrada, 0.001)
        assertTrue(c.evidencia.any {
            it.contains("RSI DE CATORCE WILDER AYER") })
        // Hoy cierre a la baja no es rebote.
        val sigueBajando = (0..29).map { 100.0 - it }
        val r2 = Escaner153.detectar153(nvda,
            diarias(sigueBajando), emptyList(), null,
            "SIN PREMERCADO", 1.0, 10_000.0,
            msUtc(2026, 12, 25, 12, 0))
        assertTrue(r2.candidatos.none {
            it.setup == Escaner153.TipoSetup153
                .REBOTE_SOBREVENTA })
    }

    @Test fun premercadoReal153() {
        val ahora = msUtc(2026, 12, 25, 12, 0)
        // Veinticinco sesiones previas: las ultimas
        // veinte con maximo 108, media sobre el cierre
        // previo 105; hoy diaria aun en 105.
        val previas = List(5) { 100.0 } +
            List(19) { 108.0 } + listOf(105.0)
        val pre = Escaner153.Premetcado153(109.0, ahora,
            12, "YAHOO FINANCE INCLUDEPREPOST")
        val r = Escaner153.detectar153(nvda,
            diarias(previas + 105.0), emptyList(), pre,
            "", 1.0, 10_000.0, ahora)
        assertTrue(r.candidatos.any {
            it.setup == Escaner153.TipoSetup153
                .PREMERCADO_RUPTURA_MAXIMO_20 })
        assertTrue(r.candidatos.any {
            it.setup == Escaner153.TipoSetup153
                .PREMERCADO_RECUPERACION_MEDIA_20 })
        val ruptura = r.candidatos.first {
            it.setup == Escaner153.TipoSetup153
                .PREMERCADO_RUPTURA_MAXIMO_20 }
        assertEquals(109.0, ruptura.entrada, 0.001)
        assertEquals(108.0, ruptura.stop, 0.001)
        assertEquals(111.0, ruptura.objetivo, 0.001)
        assertTrue(ruptura.evidencia.any {
            it.contains("PREMERCADO REAL") })
        // Sobreventa en premercado: caida larga y
        // premercado sobre el cierre anterior sin
        // recuperar media ni maximo.
        val caida = (0..28).map { 100.0 - it }
        val pre2 = Escaner153.Premetcado153(73.0, ahora,
            8, "YAHOO FINANCE INCLUDEPREPOST")
        val r2 = Escaner153.detectar153(nvda,
            diarias(caida + 72.0), emptyList(), pre2, "",
            1.0, 10_000.0, ahora)
        assertTrue(r2.candidatos.any {
            it.setup == Escaner153.TipoSetup153
                .PREMERCADO_SOBREVENTA_RSI30 })
        // Sin premercado real de la fuente no se finge:
        // se declara el motivo y no hay candidato pre.
        val r3 = Escaner153.detectar153(nvda,
            diarias(previas + 105.0), emptyList(), null,
            "YAHOO NO DECLARA PREMERCADO HOY", 1.0,
            10_000.0, ahora)
        assertTrue(r3.candidatos.none {
            it.setup.name.startsWith("PREMERCADO") })
        assertTrue(r3.motivo.contains(
            "SETUPS DE PREMERCADO SIN DATO") ||
            r3.candidatos.isNotEmpty())
    }

    @Test fun filtrosYSinVelas153() {
        val ahora = msUtc(2026, 12, 25, 12, 0)
        val barato = Escaner153.detectar153(nvda,
            diarias(List(20) { 0.50 }), emptyList(),
            null, "SIN PREMERCADO", 1.0, 10_000.0, ahora)
        assertEquals("FILTRADO_PRECIO", barato.estado)
        assertTrue(barato.motivo.contains(
            "PRECIO MINIMO DECLARADO"))
        val sinVolumen = Escaner153.detectar153(nvda,
            diarias(List(20) { 100.0 }, volumen = 10.0),
            emptyList(), null, "SIN PREMERCADO", 1.0,
            10_000.0, ahora)
        assertEquals("FILTRADO_VOLUMEN",
            sinVolumen.estado)
        val pocas = Escaner153.detectar153(nvda,
            diarias(List(5) { 100.0 }), emptyList(),
            null, "SIN PREMERCADO", 1.0, 10_000.0, ahora)
        assertEquals("SIN_VELAS_SUFICIENTES",
            pocas.estado)
        assertTrue(pocas.candidatos.isEmpty())
        val fallo = Escaner153.detectar153(nvda,
            emptyList(), emptyList(), null,
            "SIN PREMERCADO", 1.0, 10_000.0, ahora)
        assertEquals("FALLO", fallo.estado)
    }

    @Test fun directoriosNasdaqTrader153() {
        val nasdaq = "Symbol|Security Name|Market " +
            "Category|Test Issue|Financial Status|" +
            "Round Lot Size|ETF|NextShares\n" +
            "NVDA|NVIDIA Corporation - Common Stock|" +
            "Q|N|N|100|N|N\n" +
            "TEST|Prueba|Q|Y|N|100|N|N\n" +
            "File Creation Time: 1224202617:31||||||"
        val other = "ACT Symbol|Security Name|Exchange|" +
            "CQS Symbol|ETF|Round Lot Size|Test Issue|" +
            "NASDAQ Symbol\n" +
            "BRK.B|Berkshire Hathaway Inc. Class B|N|" +
            "BRK.B|N|100|N|BRK.B\n" +
            "A|Agilent Technologies, Inc. Common " +
            "Stock|N|A|N|100|N|A\n" +
            "File Creation Time: 1224202617:31|||||||"
        val universo = Escaner153.universoNasdaq153(
            nasdaq, other)
        assertEquals(3, universo.size)
        assertTrue(universo.none {
            it.simbolo == "TEST" })
        val brk = universo.first { it.simbolo == "BRK.B" }
        assertEquals("BRK-B", brk.claveFuente)
        assertEquals(Categoria.ACCIONES, brk.categoria)
        assertTrue(brk.fuente.contains("Nasdaq Trader"))
        assertTrue(Escaner153.URL_NASDAQ_LISTED153
            .contains("nasdaqlisted.txt"))
        assertTrue(Escaner153.URL_OTHER_LISTED153
            .contains("otherlisted.txt"))
    }

    @Test fun parsePremetcadoYahoo153() {
        val inicioPre = msUtc(2026, 12, 24, 9, 0) / 1000
        val finPre = msUtc(2026, 12, 24, 14, 30) / 1000
        val t1 = inicioPre + 3600
        val t2 = inicioPre + 7200
        val json = """{"chart":{"result":[{"meta":{
            "hasPrePostMarketData":true,
            "currentTradingPeriod":{"pre":{
            "start":$inicioPre,"end":$finPre}}},
            "timestamp":[$t1,$t2],
            "indicators":{"quote":[{"open":[100.0,101.0],
            "high":[101.0,102.0],"low":[99.0,100.0],
            "close":[101.0,102.0],
            "volume":[1000,2000]}]}}],"error":null}}"""
        val (velas, pre) = Escaner153.parsePremetcado153(
            json, msUtc(2026, 12, 24, 15, 0))
        assertEquals(2, velas.size)
        assertNotNull(pre)
        assertEquals(102.0, pre!!.precio, 0.001)
        assertEquals(2, pre.velasPre)
        // Sin hasPrePostMarketData no hay premercado
        // fingido aunque haya velas.
        val sinPre = json.replace("true", "false")
        assertNull(Escaner153.parsePremetcado153(sinPre,
            msUtc(2026, 12, 24, 15, 0)).second)
    }

    @Test fun complementoIaAlgoritmos153() {
        val candidato = Escaner153.Candidato153(
            def = nvda,
            setup = Escaner153.TipoSetup153
                .BANDERA_ALCISTA,
            precio = 112.0, volumenSesion = 50_000.0,
            entrada = 112.0, objetivo = 116.0,
            stop = 110.0,
            evidencia = listOf("MASTIL +12 %"))
        fun resultado(v: Double?) =
            Complemento128.calcular(
                indicadores = mapOf("RSI" to v?.div(100),
                    "MACD" to v?.div(100)),
                algoritmos = (0 until 50).map {
                    Algoritmos31.Resultado(
                        "Algoritmo $it", v) },
                noticiasImpacto = v,
                noticiasDetalle = "NOTICIAS DEL ACTIVO",
                iaPuntuacion = v,
                iaDetalle = "IA RECIENTE",
                aprendizaje = listOf(v, v),
                miedoCodicia = 60)
        var c = Escaner153.complementar153(candidato,
            resultado(50.0), "AUTOMATICO", "IA RECIENTE",
            "SIN NOTICIA RELEVANTE", "SENAL COMPLETA",
            "MAQUINA DEL TIEMPO OBJETIVO 60 %")
        assertTrue(c.voto31Texto.contains(
            "31 ALGORITMOS DE MERCADO"))
        assertTrue(c.votoNoticiasTexto.contains(
            "CINCUENTA ALGORITMOS"))
        assertTrue(c.indicadoresTexto.contains(
            "INDICADORES"))
        assertTrue(c.aprendizajeTexto.contains(
            "APRENDIZAJE"))
        assertTrue(c.complementoLineas.any {
            it.contains("NO SON LA MISMA INFORMACION") })
        assertTrue(c.complementoLineas.any {
            it.contains("APOYAN ESTE CANDIDATO") })
        c = Escaner153.complementar153(candidato,
            resultado(-50.0), "AUTOMATICO", "",
            "HAY NOTICIA QUE PUEDE MOVER", "SENAL",
            "PRÓXIMAMENTE SIN VELAS")
        assertTrue(c.complementoLineas.any {
            it.contains("CONTRADICEN ESTE CANDIDATO") })
        assertTrue(c.iaTexto.contains(
            "SIN ANALISIS IA RECIENTE"))
        val cobertura = Escaner153.Cobertura153(
            totalUniverso = 13_000, escaneados = 25,
            conCotizacionReal = 24, fallaron = 1,
            universoNasdaq = 12_860,
            universoSeguido = 140)
        assertTrue(cobertura.texto153().contains(
            "25 ESCANEADOS DE 13000"))
        assertTrue(cobertura.texto153().contains(
            "CON COTIZACION REAL"))
    }

    @Test fun conexionYVersion153() {
        fun leer(ruta: String): String {
            var dir = File(".").absoluteFile
            repeat(6) {
                val f = File(dir, ruta)
                if (f.exists()) return f.readText()
                dir = dir.parentFile ?: dir
            }
            return File(ruta).readText()
        }
        val base = "app/src/main/java/com/dujani/fenxi/"
        val pantallas = leer(base +
            "pantallas/PantallasPrincipales.kt")
        // En Mercado y en Senales, mismo panel.
        assertTrue(pantallas.contains(
            "PanelEscaner153(state, nav)"))
        assertTrue(pantallas.contains(
            "PanelEscaner153(state, nav, " +
                "enSenales = true)"))
        val escaner = leer(base +
            "trading/EscanerSetups153.kt")
        assertTrue(escaner.contains("nasdaqlisted.txt"))
        assertTrue(escaner.contains("otherlisted.txt"))
        assertTrue(escaner.contains("includePrePost"))
        assertTrue(escaner.contains(
            "ABRIR SU GRAFICA CON"))
        val catalogo = leer(base +
            "apis/CatalogoApis.kt")
        assertTrue(catalogo.contains(
            "Directorios publicos de simbolos"))
        val gradle = leer("app/build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 155"))
        assertTrue(gradle.contains("1.5.8-fase154"))
    }

    @Test fun cierreCalculoNulo153() {
        // Camino exacto del cierre real 2026-12-25 16:45
        // en el RedMagic (v1.5.6-fase152, data_app_crash):
        // la maquina del tiempo sin plan guardado y sin
        // senal devuelve null y guardarlo como Any
        // lanzaba NullPointerException en el hilo
        // principal. Ahora null no se guarda y no cierra.
        val clave = "cierre153|" +
            System.nanoTime()
        val nulo: String? = null
        assertFalse(CacheCalculo92
            .guardarSiNoNulo92(clave, nulo))
        assertNull(CacheCalculo92.obtener<String>(clave))
        assertTrue(CacheCalculo92
            .guardarSiNoNulo92(clave, "dato real"))
        assertEquals("dato real",
            CacheCalculo92.obtener<String>(clave))
    }
}
