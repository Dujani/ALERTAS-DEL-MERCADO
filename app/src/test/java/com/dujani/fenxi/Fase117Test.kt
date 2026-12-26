// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ballenas.TipoMovimiento
import com.dujani.fenxi.ballenas.etiquetaDireccion
import com.dujani.fenxi.ballenas.parseBlockchainCom117
import com.dujani.fenxi.ballenas.parseBlockstreamRecientes117
import com.dujani.fenxi.ballenas.resumenFlujo117
import com.dujani.fenxi.ajustes.Tamanos110
import com.dujani.fenxi.noticias.ClasificacionNoticia
import com.dujani.fenxi.noticias.EstadoVerificacion
import com.dujani.fenxi.noticias.Expediente
import com.dujani.fenxi.noticias.NoticiasUniversalesCore
import com.dujani.fenxi.noticias.TipoAcontecimiento
import com.dujani.fenxi.noticias.TipoActor
import com.dujani.fenxi.nucleo.NewsItem
import com.dujani.fenxi.radar.RadarSinContornoCore
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/**
 * Fase 117: capturas de Dujani en Ballenas. Blockchain.com y
 * Blockstream dicen API publica sin clave pero Entradas,
 * Salidas, Flujo Neto y Ultimos Movimientos seguian en
 * PROXIMAMENTE / sin proveedor. Ahora lo publico sin clave
 * alimenta de verdad, sin inventar etiquetado, y los
 * proveedores que piden clave siguen enlistados.
 */
class Fase117Test {
    @Test fun blockstreamSinClaveMovimientoGrandeReal() {
        val json = """[{"txid":"abc123","fee":564,"vsize":141,""" +
            """"value":137021009},{"txid":"chica","value":1000}]"""
        val r = parseBlockstreamRecientes117(json, 100_000.0, 100_000.0, 123L)
        assertEquals(1, r.size)
        assertEquals("BTC", r[0].simbolo)
        assertEquals(TipoMovimiento.TRANSFERENCIA, r[0].tipo)
        assertEquals(1.37021009, r[0].cantidad, 0.0000001)
        assertTrue(r[0].fuente.contains("Blockstream"))
        assertTrue(r[0].detalle.contains("destino no identificado"))
        assertEquals("btc-tx-abc123", r[0].id)
    }

    @Test fun blockchainComSinClaveMayorSalidaSinEtiquetar() {
        val json = """{"txs":[{"hash":"def456","time":1798133564,""" +
            """"inputs":[{"prev_out":{"addr":"bc1qorigen123456",""" +
            """"value":500000000}}],"out":[{"addr":"bc1qdestino12345",""" +
            """"value":400000000},{"addr":"bc1qcambio123456",""" +
            """"value":90000000}]}]}"""
        val r = parseBlockchainCom117(json, 100_000.0, 250_000.0)
        assertEquals(1, r.size)
        assertEquals(4.0, r[0].cantidad, 0.0000001)
        assertEquals(TipoMovimiento.TRANSFERENCIA, r[0].tipo)
        assertEquals("destino no identificado",
            etiquetaDireccion("bc1qdestino12345"))
        assertTrue(r[0].fuente.contains("Blockchain.com"))
        assertEquals(1798133564000L, r[0].horaEn)
    }

    @Test fun resumenFlujoHonestoSinEtiquetarAparte() {
        val compra = parseBlockstreamRecientes117(
            """[{"txid":"t1","value":100000000}]""",
            100_000.0, 1.0, 1L)[0]
        val resumen = resumenFlujo117(listOf(
            compra.copy(tipo = TipoMovimiento.COMPRA_GRANDE,
                valorUsd = 300_000.0),
            compra.copy(tipo = TipoMovimiento.VENTA_GRANDE,
                valorUsd = 100_000.0),
            compra.copy(tipo = TipoMovimiento.TRANSFERENCIA,
                valorUsd = 500_000.0)
        ))
        assertEquals(300_000.0, resumen.entradasUsd, 0.1)
        assertEquals(100_000.0, resumen.salidasUsd, 0.1)
        assertEquals(200_000.0, resumen.netoUsd, 0.1)
        assertEquals(500_000.0, resumen.sinEtiquetarUsd, 0.1)
    }

    @Test fun proveedoresConClaveSiguenEnlistados() {
        val ids = RadarSinContornoCore.enlaces19.map { it.id }
        // No se quita ninguno: con clave siguen enlistados y
        // los publicos sin clave siguen visibles.
        assertEquals(19, ids.size)
        assertTrue("arkham" in ids && "whalealert" in ids)
        assertTrue("blockchaincom" in ids && "blockstream" in ids)
        val publicos = RadarSinContornoCore.enlaces19
            .filter { !it.pideClave }.map { it.id }
        assertTrue("blockchaincom" in publicos)
        assertTrue("blockstream" in publicos)
    }

    @Test fun pantallaBallenasYaNoEsMarcadorFijo() {
        val pantallas = File(
            "src/main/java/com/dujani/fenxi/pantallas/" +
                "PantallasPrincipales.kt").readText()
        val p013 = pantallas.substringAfter("@Composable fun P013(")
            .substringBefore("@Composable fun P014(")
        assertTrue(p013.contains("cargarBallenas"))
        assertTrue(p013.contains("resumenFlujo117"))
        assertTrue(p013.contains("ENTRADAS RECIENTES"))
        assertFalse(p013.contains("SIN PROVEEDOR CONECTADO"))
        assertFalse(p013.contains("\"sin proveedor\""))
        val datos = File(
            "src/main/java/com/dujani/fenxi/datos/" +
                "BaseDatosLocal.kt").readText()
        assertTrue(datos.contains("blockstream.info/api/mempool/recent"))
        assertTrue(datos.contains("unconfirmed-transactions"))
    }

    @Test fun invitameSoloContornosLetrasDentroIconosOficiales() {
        val c = File(
            "src/main/java/com/dujani/fenxi/ajustes/" +
                "Carinosa104.kt").readText()
        // Solo contornos industriales, interior negro.
        assertTrue(c.contains("val placa = Color.Black"))
        assertFalse(c.contains("0xFFFF9A1F"))
        assertFalse(c.contains("0xFFC9A227"))
        // Iconos oficiales moneda y peso MXN sin $.
        assertTrue(c.contains("IconoOficial50(red.simbolo, 48)"))
        // Fase 141: sin icono tapando el centro del QR.
        assertFalse(c.contains("IconoOficial50(red.simbolo, 52)"))
        assertTrue(c.contains("IconoOficial50(\"MXN\", 42)"))
        assertFalse(c.contains("Text(\"$\""))
        assertFalse(c.contains("red.simbolo.take(1)"))
        // PayPal oficial doble P azul oscuro/claro.
        assertTrue(c.contains("0xFF003087"))
        assertTrue(c.contains("0xFF009CDE"))
        // Letras dentro: etiquetas en sus contornos.
        assertTrue(c.contains("MONTO SUGERIDO"))
        assertTrue(c.contains("MONTO LIBRE"))
    }

    @Test fun noticiasIdiomaElegidoYRegulatorioSinMercado() {
        val main = File(
            "src/main/java/com/dujani/fenxi/" +
                "MainActivity.kt").readText()
        assertTrue(main.contains("traducirPendientes()"))
        assertTrue(main.contains("ajustes.idioma"))
        // Regulatoria sin activo en el texto: aunque el feed
        // enlace BTC, no se inventa mercado.
        val e = Expediente(
            "reg117", "El regulador anuncia nuevas reglas",
            listOf(NewsItem("El regulador anuncia nuevas reglas",
                "https://x/1", "Fuente", "es", "cripto", 1000L,
                "La autoridad publico el marco de supervision.")),
            EstadoVerificacion.NO_VERIFICADA, "una fuente",
            listOf("btc"), emptyList(), "Neutral", emptyList(),
            false, emptyList(), 1000L, 1000L, emptyList(),
            ClasificacionNoticia(TipoActor.REGULADOR,
                TipoAcontecimiento.REGULACION, "Regulador"))
        assertTrue(NoticiasUniversalesCore.afectados(e).isEmpty())
        val resumen = NoticiasUniversalesCore.resumenExtenso(e)
        assertTrue(resumen.contains("ANALISIS REGULATORIO"))
        assertTrue(resumen.contains("no se asigna"))
    }

    @Test fun tamanosSenalDestacadaEntradaObjetivoStop() {
        // Etiquetas principal, numeros descripcion, cada
        // barra manda solo sobre su etiqueta.
        assertEquals(16f, Tamanos110.aplicado(
            13f, "SEÑAL DESTACADA IA", null, 50, 50), 0.001f)
        assertEquals(16f, Tamanos110.aplicado(
            13f, "ENTRADA", null, 50, 50), 0.001f)
        assertEquals(13f, Tamanos110.aplicado(
            20f, "97,500", null, 50, 50), 0.001f)
        assertTrue(Tamanos110.aplicado(
            13f, "OBJETIVO", null, 100, 0) > 16f)
        assertEquals(13f * 0.6f, Tamanos110.aplicado(
            13f, "97,500", null, 100, 0), 0.001f)
    }

    @Test fun quitarSegWitKavaEvmLightningTodas() {
        val json = """{"data":[""" +
            """{"coin":"BTC","name":"Bitcoin","networkList":[""" +
            """{"network":"BTC","name":"Bitcoin","depositEnable":true},""" +
            """{"network":"SEGWITBTC","name":"BTC(SegWit)","depositEnable":true},""" +
            """{"network":"LIGHTNING","name":"Lightning Network","depositEnable":true}]},""" +
            """{"coin":"KAVA","name":"Kava","networkList":[""" +
            """{"network":"KAVA","name":"Kava","depositEnable":true},""" +
            """{"network":"KAVAEVM","name":"Kava EVM","depositEnable":true}]},""" +
            """{"coin":"USDT","name":"Tether","networkList":[""" +
            """{"network":"KAVAEVM","name":"Kava EVM","depositEnable":true},""" +
            """{"network":"TRX","name":"Tron","depositEnable":true}]}]}"""
        val redes = com.dujani.fenxi.ajustes.Carinosa104
            .parsearRedesBinance(json)
        assertEquals(listOf("BTC-BITCOIN", "KAVA-KAVA",
            "USDT-TRON"),
            redes.map { it.simbolo + "-" + it.red })
        assertTrue(com.dujani.fenxi.ajustes.Carinosa104
            .filtrarRedes(redes, "segwit").isEmpty())
        assertTrue(com.dujani.fenxi.ajustes.Carinosa104
            .filtrarRedes(redes, "lightning").isEmpty())
        assertTrue(com.dujani.fenxi.ajustes.Carinosa104
            .filtrarRedes(redes, "kava evm").isEmpty())
    }

    @Test fun version117() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 169"))
        assertTrue(gradle.contains("1.7.2-fase168"))
    }
}
