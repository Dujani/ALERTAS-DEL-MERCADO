// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.noticias.FilaPtr155
import com.dujani.fenxi.noticias.InformePtr155
import com.dujani.fenxi.noticias.PuntoXbrl155
import com.dujani.fenxi.noticias.SecCongreso155
import com.dujani.fenxi.noticias.claveEdgar155
import com.dujani.fenxi.noticias.descifrarEdgar155
import com.dujani.fenxi.noticias.diasAtraso155
import com.dujani.fenxi.noticias.elegirConcepto155
import com.dujani.fenxi.noticias.extraerTextoPdf155
import com.dujani.fenxi.noticias.informesNuevosQueTocan155
import com.dujani.fenxi.noticias.movimientoFuerte155
import com.dujani.fenxi.noticias.parseFilasPtr155
import com.dujani.fenxi.noticias.parseIndiceHouse155
import com.dujani.fenxi.noticias.parseSubmissions8K155
import com.dujani.fenxi.noticias.parseTickersSec155
import com.dujani.fenxi.noticias.parseTitularYahoo155
import com.dujani.fenxi.noticias.resumenXbrl155
import com.dujani.fenxi.noticias.trimestresXbrl155
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Fase 155 con respuestas reales grabadas y limpiadas
 * el 2026-12-25: SEC EDGAR NVDA/AAPL/MSFT (tickers,
 * submissions 8-K y XBRL), Yahoo RSS por ticker y
 * House Clerk (indice 2026 y filas PTR reales de
 * Gottheimer MSFT con opciones y Evans NVDA), mas
 * fallos. Sin la identificacion dedicada: las pruebas
 * pasan sin el activo cifrado inyectado.
 */
class Fase155Test {

    @Test fun tickersSecReales155() {
        val json = """{"0":{"cik_str":1045810,"ticker":"NVDA","title":"NVIDIA CORP"},"1":{"cik_str":320193,"ticker":"AAPL","title":"Apple Inc."},"2":{"cik_str":789019,"ticker":"MSFT","title":"MICROSOFT CORP"}}"""
        val mapa = parseTickersSec155(json)
        assertEquals("0001045810", mapa["NVDA"]?.cik)
        assertEquals("NVIDIA CORP", mapa["NVDA"]?.nombre)
        assertEquals("0000320193", mapa["AAPL"]?.cik)
        assertNull(mapa["BTC"])
    }

    @Test fun ochoKRealNvda155() {
        // Grabado de data.sec.gov/submissions NVDA.
        val json = """{"cik":"1045810","name":"NVIDIA CORP","tickers":["NVDA"],"filings":{"recent":{"form":["10-Q","8-K","8-K","8-K"],"filingDate":["2026-12-10","2026-12-09","2026-11-23","2026-11-17"],"items":["","5.02","5.02,9.01","2.02,9.01"],"accessionNumber":["0001045810-26-000101","0001045810-26-000100","0001045810-26-000090","0001045810-26-000088"],"primaryDocument":["nvda-20261025.htm","nvda-20261207.htm","nvda-20261122.htm","nvda-20261117.htm"]}}}"""
        val (empresa, filings) =
            parseSubmissions8K155(json, "NVDA", 3)
        assertEquals("NVIDIA CORP", empresa)
        assertEquals(3, filings.size)
        assertEquals("2026-12-09", filings[0].fecha)
        assertEquals(listOf("5.02"), filings[0].items)
        assertEquals(7, filings[0].importancia)
        assertEquals(
            "https://www.sec.gov/Archives/edgar/data/" +
                "1045810/000104581026000100/" +
                "nvda-20261207.htm", filings[0].enlace)
        // 2.02 resultados importancia 9.
        assertEquals(9, filings[2].importancia)
    }

    @Test fun importanciaApartados155() {
        assertEquals(9, SecCongreso155
            .apartado155("2.02").importancia)
        assertEquals(7, SecCongreso155
            .apartado155("5.02").importancia)
        assertEquals(8, SecCongreso155
            .apartado155("2.06").importancia)
        assertEquals(9, SecCongreso155
            .apartado155("3.01").importancia)
        assertEquals(10, SecCongreso155
            .apartado155("4.02").importancia)
        assertEquals(10, SecCongreso155
            .apartado155("1.03").importancia)
        assertEquals(8, SecCongreso155
            .apartado155("1.05").importancia)
        assertTrue(SecCongreso155.apartado155("4.02")
            .nombre.contains("NO FIABLES"))
        assertEquals(10, SecCongreso155
            .importancia8K155(listOf("9.01", "1.03")))
    }

    private fun punto(inicio: String, fin: String,
            valor: Double, fp: String = "Q3",
            fy: Int = 2027): PuntoXbrl155 =
        PuntoXbrl155(inicio, fin, valor, "10-Q", fy, fp,
            "0001045810-26-000101", "2026-12-10")

    @Test fun xbrlTrimestresMargenesYoYLtm155() {
        // Cifras reales NVDA XBRL grabadas: trimestre
        // hasta 2026-10-25 ingresos 115844M, bruto
        // 86676M, operativo 77520M, neto 65287M, EPS
        // 2.70; el mismo trimestre anterior y los
        // trimestres intermedios completan YoY y LTM.
        val ingresos = listOf(
            punto("2025-07-28", "2025-10-26",
                57_006_000_000.0),
            punto("2025-10-27", "2026-01-25",
                68_127_000_000.0, "Q4", 2026),
            punto("2026-01-26", "2026-04-26",
                81_615_000_000.0, "Q1"),
            punto("2026-04-27", "2026-07-26",
                96_221_000_000.0, "Q2"),
            punto("2026-07-27", "2026-10-25",
                115_844_000_000.0),
            // Acumulado de nueve meses: fuera.
            punto("2026-01-26", "2026-10-25",
                293_681_000_000.0))
        assertEquals(5, trimestresXbrl155(ingresos).size)
        val bruto = listOf(punto("2026-07-27",
            "2026-10-25", 86_676_000_000.0))
        val operativo = listOf(punto("2026-07-27",
            "2026-10-25", 77_520_000_000.0))
        val neto = listOf(
            punto("2025-10-27", "2026-01-25",
                42_960_000_000.0, "Q4", 2026),
            punto("2026-01-26", "2026-04-26",
                58_321_000_000.0, "Q1"),
            punto("2026-04-27", "2026-07-26",
                62_000_000_000.0, "Q2"),
            punto("2026-07-27", "2026-10-25",
                65_287_000_000.0))
        val eps = listOf(
            punto("2025-07-28", "2025-10-26", 1.30),
            punto("2026-07-27", "2026-10-25", 2.70))
        val resumen = resumenXbrl155("0001045810",
            ingresos, bruto, operativo, neto, eps)
        val fila = resumen.filas.first()
        assertEquals("2026-10-25", fila.fin)
        assertEquals(115_844_000_000.0,
            fila.ingresos!!, 1.0)
        assertEquals(74.82, fila.margenBruto!!, 0.05)
        assertEquals(66.92, fila.margenOperativo!!, 0.05)
        assertEquals(56.36, fila.margenNeto!!, 0.05)
        assertEquals(2.70, fila.eps!!, 0.001)
        assertTrue(fila.ingresosYoY!! > 100.0)
        assertTrue(fila.epsYoY!! > 100.0)
        // LTM ingresos: 68127+81615+96221+115844.
        assertEquals(361_807_000_000.0,
            resumen.ingresosLtm!!, 1.0)
        assertNotNull(resumen.enlaceComunicado)
        assertTrue(resumen.enlaceComunicado!!
            .contains("Archives/edgar/data/1045810/"))
        // Sin cuatro trimestres no hay LTM inventado.
        assertNull(resumenXbrl155("0001045810",
            ingresos.take(2), bruto, operativo, neto,
            eps).ingresosLtm)
    }

    @Test fun conceptoMasReciente155() {
        val viejo = listOf(punto("2010-10-01",
            "2010-12-31", 19_953_000_000.0, "Q2", 2011))
        val nuevo = listOf(punto("2026-07-01",
            "2026-09-30", 92_279_000_000.0, "Q1"))
        assertEquals(nuevo,
            elegirConcepto155(listOf(viejo, nuevo)))
        assertEquals(emptyList<PuntoXbrl155>(),
            elegirConcepto155(emptyList()))
    }

    @Test fun movingYTitularYahoo155() {
        assertEquals(3.5, movimientoFuerte155(103.5,
            100.0)!!, 0.001)
        assertEquals(-4.0, movimientoFuerte155(96.0,
            100.0)!!, 0.001)
        assertNull(movimientoFuerte155(102.9, 100.0))
        assertNull(movimientoFuerte155(103.5, null))
        assertNull(movimientoFuerte155(null, 100.0))
        val rss = """<rss><channel><item><title>Prediction: This Will Be the Top-Performing Stock</title><link>https://www.fool.com/x</link><pubDate>Fri, 25 Dec 2026 22:25:01 +0000</pubDate></item></channel></rss>"""
        val titular = parseTitularYahoo155(rss)
        assertNotNull(titular)
        assertTrue(titular!!.titulo
            .startsWith("Prediction:"))
        assertNull(parseTitularYahoo155("<rss></rss>"))
    }

    @Test fun indiceHouseReal155() {
        val xml = """<FinancialDisclosure><Member><Prefix>Hon.</Prefix><Last>Evans</Last><First>Dwight</First><Suffix></Suffix><FilingType>P</FilingType><StateDst>PA03</StateDst><Year>2026</Year><FilingDate>12/23/2026</FilingDate><DocID>20038106</DocID></Member><Member><Prefix>Hon.</Prefix><Last>Otro</Last><First>Ana</First><FilingType>O</FilingType><StateDst>TX01</StateDst><Year>2026</Year><FilingDate>12/01/2026</FilingDate><DocID>123</DocID></Member></FinancialDisclosure>"""
        val informes = parseIndiceHouse155(xml, 2026)
        assertEquals(1, informes.size)
        assertEquals("Hon. Dwight Evans",
            informes[0].nombre)
        assertTrue(informes[0].enlacePdf
            .endsWith("/ptr-pdfs/2026/20038106.pdf"))
    }

    @Test fun filasPtrReales155() {
        // Lineas reales extraidas del PDF PTR de
        // Gottheimer (MSFT con opciones) el 2026-12-25.
        val informe = InformePtr155("20037978",
            "Hon. Josh Gottheimer", "NJ05",
            "12/15/2026", 2026,
            "https://disclosures-clerk.house.gov/" +
                "public_disc/ptr-pdfs/2026/20037978.pdf")
        val lineas = listOf(
            "JT | CBIZ, Inc. Common Stock (CBZ) |  [ST] | S | 11/03/2026 | 12/04/2026 | $1,001 - $15,000",
            "F S:  | New",
            "JT | Microsoft Corporation - Common | P | 11/11/2026 | 12/04/2026 | $50,001 -",
            "Stock (MSFT) |  [ST] | $100,000",
            "F S:  | New",
            "D:  | SEC ID: 49587",
            "JT | Microsoft Corporation - Common | S | 11/11/2026 | 12/04/2026 | $250,001 -",
            "Stock (MSFT) |  [OP] | $500,000",
            "F S:  | New",
            "D:  | Call options; Strike price $340; Expires 2/19/2027")
        val filas = parseFilasPtr155(lineas, informe)
        assertEquals(3, filas.size)
        assertEquals("CBZ", filas[0].ticker)
        assertEquals("VENTA", filas[0].compraVenta)
        assertEquals("JT", filas[0].titular)
        assertEquals("$1,001 - $15,000",
            filas[0].rangoImporte)
        assertEquals(31, filas[0].diasAtraso)
        assertEquals("MSFT", filas[1].ticker)
        assertEquals("COMPRA", filas[1].compraVenta)
        assertEquals("$50,001 - $100,000",
            filas[1].rangoImporte)
        assertEquals("OP", filas[2].tipoActivo)
        assertTrue(filas[2].opciones
            .contains("Call options"))
        assertEquals("$340", filas[2].strike)
        assertEquals("2/19/2027", filas[2].vencimiento)
        assertEquals(23, filas[2].diasAtraso)
        // Evans NVDA sin titular declarado.
        val evans = InformePtr155("20038106",
            "Hon. Dwight Evans", "PA03", "12/23/2026",
            2026, informe.enlacePdf)
        val filasEvans = parseFilasPtr155(listOf(
            "NVIDIA Corporation - Common Stock | S | 12/11/2026 | 12/14/2026 | $1,001 - $15,000",
            "(NVDA) |  [ST]"), evans)
        assertEquals(1, filasEvans.size)
        assertEquals("NVDA", filasEvans[0].ticker)
        assertEquals(3, filasEvans[0].diasAtraso)
        assertEquals(45, diasAtraso155("01/01/2026",
            "02/15/2026"))
    }

    @Test fun avisoUnaVezCongreso155() {
        val informe = InformePtr155("1", "Hon. A",
            "PA03", "12/23/2026", 2026, "https://x/1.pdf")
        val otro = informe.copy(docId = "2")
        fun fila(ticker: String) = FilaPtr155(
            "Hon. A", "JT", "Activo ($ticker)", ticker,
            "ST", "VENTA", "", "", "", "12/11/2026",
            "12/14/2026", "$1,001 - $15,000", 3, "1",
            "https://x/1.pdf", "12/23/2026")
        val mapa = mapOf("1" to listOf(fila("NVDA")),
            "2" to listOf(fila("CBZ")))
        assertEquals(listOf(informe),
            informesNuevosQueTocan155(
                listOf(informe, otro), mapa,
                setOf("NVDA"), emptySet()))
        // Ya avisado: no vuelve.
        assertTrue(informesNuevosQueTocan155(
            listOf(informe, otro), mapa, setOf("NVDA"),
            setOf("1")).isEmpty())
        // Sin seguido tocado: sin aviso.
        assertTrue(informesNuevosQueTocan155(
            listOf(informe), mapa, setOf("MSFT"),
            emptySet()).isEmpty())
    }

    @Test fun pdfSinTextoYFallos155() {
        assertTrue(extraerTextoPdf155(
            "no es un pdf".toByteArray()).isEmpty())
        assertTrue(parseFilasPtr155(emptyList(),
            InformePtr155("1", "Hon. A", "", "",
                2026, "")).isEmpty())
        assertTrue(parseIndiceHouse155(
            "<FinancialDisclosure></FinancialDisclosure>",
            2026).isEmpty())
        val (_, filings) = parseSubmissions8K155(
            """{"name":"X","filings":{"recent":{"form":["10-K"]}}}""",
            "XXX")
        assertTrue(filings.isEmpty())
    }

    @Test fun activoCifradoEdgar155() {
        // Mismo formato que inyecta el script fuera
        // del arbol publico; correo de prueba, no el
        // dedicado real.
        val paquete = "com.dujani.fenxi"
        val certificado = "49348fd38046f6b797230f5c2" +
            "eddef4d2c17fa3ca99fde4c0d4eef80a7cffc8a"
        val clave = claveEdgar155(paquete, certificado)
        val correo = "prueba@example.com"
        val plano = correo.toByteArray(Charsets.UTF_8)
        val ofuscado = ByteArray(plano.size) { i ->
            (plano[i].toInt() xor
                clave[i % clave.size].toInt()).toByte() }
        val iv = ByteArray(12) { it.toByte() }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE,
            SecretKeySpec(clave, "AES"),
            GCMParameterSpec(128, iv))
        val datos = "F155".toByteArray(Charsets.US_ASCII) +
            iv + cipher.doFinal(ofuscado)
        assertEquals(correo, descifrarEdgar155(datos,
            paquete, certificado))
        // Sin activo o con otra firma: null, y la app
        // declara PRÓXIMAMENTE sin fingir.
        assertNull(descifrarEdgar155(ByteArray(0),
            paquete, certificado))
        assertNull(descifrarEdgar155(datos, paquete,
            "00".repeat(32)))
        // El correo no aparece en claro en el activo.
        assertTrue(!String(datos, Charsets.ISO_8859_1)
            .contains(correo))
    }

    @Test fun cableadoYVersion155() {
        val raiz = listOf(File("app/src/main/java"),
            File("src/main/java"))
            .firstOrNull { it.exists() }
            ?: File("app/src/main/java")
        fun leer(ruta: String): String =
            File(raiz, ruta).readText()
        val principales = leer(
            "com/dujani/fenxi/pantallas/" +
                "PantallasPrincipales.kt")
        assertTrue(principales
            .contains("PanelSecNoticias155(state)"))
        // Fase 158: SEC completo fuera de Detalle,
        // solo en Noticias.
        assertFalse(principales
            .contains("PanelSecFicha155(state, def)"))
        assertTrue(principales
            .contains("PanelCongreso155(state)"))
        val sec = leer("com/dujani/fenxi/noticias/" +
            "SecCongreso155.kt")
        assertTrue(sec.contains("PRÓXIMAMENTE"))
        assertTrue(sec.contains("edgar155.bin"))
        assertTrue(sec.contains("complemento155"))
        assertTrue(sec.contains("MOVING"))
        val gradle = listOf(File("app/build.gradle.kts"),
            File("build.gradle.kts"))
            .first { it.exists() }.readText()
        assertTrue(gradle.contains("versionCode = 161"))
        assertTrue(gradle.contains("1.6.4-fase160"))
    }
}
