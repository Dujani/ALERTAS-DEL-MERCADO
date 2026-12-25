// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ajustes.Carinosa104
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase106Test {
    @Test fun parseaTodasLasRedesBinance() {
        val json = """{"code":"000000","data":[
          {"coin":"ADA","name":"Cardano","networkList":[
            {"network":"ADA","name":"Cardano","depositEnable":true}]},
          {"coin":"USDT","name":"Tether","networkList":[
            {"network":"TRX","name":"Tron (TRC20)","depositEnable":true},
            {"network":"MATIC","name":"Polygon","depositEnable":true},
            {"network":"AVAXC","name":"Avalanche C","depositEnable":false}]},
          {"coin":"XRP","name":"Ripple","networkList":[
            {"network":"XRP","name":"Ripple","depositEnable":true,
             "memoRegex":"^[0-9]+$"}]},
          {"coin":"TON","name":"Toncoin","networkList":[
            {"network":"TON","name":"TON","depositEnable":true,
             "specialTips":"memo required"}]}]}"""
        val lista = Carinosa104.parsearRedesBinance(json)
        assertEquals(5, lista.size)
        assertTrue(lista.any { it.clave == "ada-ada" })
        assertTrue(lista.any { it.clave == "usdt-matic" })
        assertFalse(lista.any { it.red.contains("AVALANCHE") })
        assertTrue(lista.first { it.simbolo == "XRP" }.etiqueta)
        assertTrue(lista.first { it.simbolo == "TON" }.etiqueta)
        assertEquals(2, Carinosa104.filtrarRedes(lista, "usdt").size)
        assertEquals(1, Carinosa104.filtrarRedes(lista, "polygon").size)
        // Direccion guardada en fase 105 sigue sirviendo.
        val usdtTrx = lista.first { it.clave == "usdt-trx" }
        assertEquals("Tdireccion", Carinosa104.destinoRed(
            mapOf("usdt-trc20" to "Tdireccion"), usdtTrx))
        assertTrue(Carinosa104.parsearRedesBinance("{}").isEmpty())
    }

    @Test fun qrAutomaticoMonedaMontoCadena() {
        // Fase 141: formato estandar sin parametros
        // inventados; TRX lleva solo la direccion y XRP
        // su etiqueta como dt=.
        val trx = Carinosa104.red("trx-tron")
        assertEquals("Tdireccion",
            Carinosa104.qrDonacion(trx, "Tdireccion", 12.5, null))
        val xrp = Carinosa104.red("xrp-ripple")
        val qrXrp = Carinosa104.qrDonacion(
            xrp, "rDireccion", 3.0, "123")
        assertTrue(qrXrp.startsWith("ripple:rDireccion?"))
        assertTrue(qrXrp.contains("amount=3"))
        assertTrue(qrXrp.contains("dt=123"))
        assertFalse(qrXrp.contains("chain="))
        assertFalse(qrXrp.contains("memo="))
    }

    @Test fun versionYBuscador() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 148"))
        assertTrue(gradle.contains("1.5.1-fase147"))
        val panel = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ajustes/Carinosa104.kt").readText()
        listOf("getNetworkCoinAll", "cargarRedesBinance",
            "BUSCAR MONEDA O RED", "filtrarRedes", "qrDonacion",
            "QR generado automáticamente", "Proteccion106",
            "icono_zorro85").forEach {
            assertTrue(it, panel.contains(it)) }
    }
}
