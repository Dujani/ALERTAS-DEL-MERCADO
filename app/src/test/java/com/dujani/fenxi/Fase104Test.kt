// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ajustes.Carinosa104
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase104Test {
    @Test fun conversionRealSinInventar() {
        // 100 MXN con tasa 20 MXN/USD y BTC a 100000 USD.
        assertEquals(0.00005,
            Carinosa104.convertir(100.0, 20.0, 100000.0)!!, 1e-12)
        assertNull(Carinosa104.convertir(100.0, null, 100000.0))
        assertNull(Carinosa104.convertir(100.0, 20.0, null))
        assertEquals(5.0,
            Carinosa104.convertirDivisa(100.0, 20.0, 1.0)!!, 1e-9)
        assertEquals(listOf(20, 50, 100, 200),
            Carinosa104.montosRapidos)
        assertEquals(68, Carinosa104.metaPct(2040.0, 3000.0))
        assertEquals(0, Carinosa104.metaPct(0.0, 3000.0))
    }

    @Test fun paypalYBinanceSinInventar() {
        assertNull(Carinosa104.urlPayPal("", 100.0, "MXN"))
        assertEquals("https://www.paypal.me/dujani/100.00MXN",
            Carinosa104.urlPayPal("dujani", 100.0, "MXN"))
        assertEquals("https://www.paypal.me/dujani/50.00USD",
            Carinosa104.urlPayPal(
                "https://www.paypal.me/dujani", 50.0, "USD"))
        assertNull(Carinosa104.destinoBinance("  "))
        assertEquals("bc1qejemplo",
            Carinosa104.destinoBinance(" bc1qejemplo "))
    }

    @Test fun apartadoEnAjustesQuincePuntos() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 109"))
        assertTrue(gradle.contains("1.1.92-fase107"))
        assertTrue(gradle.contains("com.google.zxing:core"))
        val secundarias = leer("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasSecundarias.kt")
        assertTrue(secundarias.contains("Invítame una cariñosa"))
        assertTrue(secundarias.contains("PanelCarinosa104(state)"))
        val panel = leer("src/main/java/com/dujani/fenxi/" +
            "ajustes/Carinosa104.kt")
        listOf("INVÍTAME", "UNA CARIÑOSA", "icono_zorro85",
            "Tu apoyo alimenta al zorro", "MONTO RÁPIDO",
            "MONTO LIBRE", "MONEDA", "CONVERSIÓN", "Tasa actual",
            "ESCANEA PARA DONAR CON", "QR generado automáticamente",
            "Dirección ", "DONAR CON", "PAYPAL",
            "Pago seguro vía PayPal", "PRÓXIMAMENTE",
            "buscarCriptos", "Carinosa104.qr").forEach {
            assertTrue(it, panel.contains(it)) }
        // Sin anuncios al donar: punto quitado por Dujani.
        assertFalse(panel.contains("SIN ANUNCIOS"))
        assertTrue(File(raiz, "src/main/res/drawable-nodpi/" +
            "icono_zorro85.png").exists())
        // Fase 107: fuera la otra interfaz.
        listOf("META DEL MES", "MURO DE AGRADECIMIENTOS",
            "MENSAJE DEL DONANTE", "HISTORIAL PARA TI",
            "CONFIGURACIÓN · TUS DATOS").forEach {
            assertFalse(it, panel.contains(it)) }
    }
}
