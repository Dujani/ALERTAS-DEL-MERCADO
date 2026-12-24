// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ajustes.Carinosa104
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase109Test {
    private fun red(simbolo: String, red: String,
                    etiqueta: Boolean = false) =
        Carinosa104.RedDonacion(
            Carinosa104.claveRed(simbolo, red), simbolo,
            simbolo, red, etiqueta, "")

    @Test fun direccionesDujaniDentro109() {
        // Identificadas por formato de su lista, sin inventar.
        assertEquals(Carinosa104.DIR_BTC_DUJANI,
            Carinosa104.direccionDentro(red("BTC", "BTC")))
        assertEquals(Carinosa104.DIR_EVM_DUJANI,
            Carinosa104.direccionDentro(red("ETH", "ETH")))
        assertEquals(Carinosa104.DIR_EVM_DUJANI,
            Carinosa104.direccionDentro(red("BNB", "BSC")))
        assertEquals(Carinosa104.DIR_EVM_DUJANI,
            Carinosa104.direccionDentro(
                red("USDT", "ETHEREUM (ERC20)")))
        assertEquals(Carinosa104.DIR_TRON_DUJANI,
            Carinosa104.direccionDentro(red("TRX", "TRX")))
        assertEquals(Carinosa104.DIR_TRON_DUJANI,
            Carinosa104.direccionDentro(
                red("USDT", "TRON (TRC20)")))
        assertEquals(Carinosa104.DIR_SOLANA_DUJANI,
            Carinosa104.direccionDentro(red("SOL", "SOL")))
        assertEquals(Carinosa104.DIR_XRP_DUJANI,
            Carinosa104.direccionDentro(red("XRP", "XRP", true)))
        assertEquals(Carinosa104.DIR_TON_DUJANI,
            Carinosa104.direccionDentro(red("TON", "TON", true)))
        assertEquals(Carinosa104.DIR_CARDANO_DUJANI,
            Carinosa104.direccionDentro(red("ADA", "ADA")))
        assertEquals(Carinosa104.DIR_STELLAR_DUJANI,
            Carinosa104.direccionDentro(red("XLM", "XLM", true)))
        assertEquals(Carinosa104.DIR_HEDERA_DUJANI,
            Carinosa104.direccionDentro(
                red("HBAR", "HBAR", true)))
        assertEquals(Carinosa104.DIR_AXELAR_DUJANI,
            Carinosa104.direccionDentro(red("AXL", "AXL")))
        assertEquals(Carinosa104.DIR_ECASH_DUJANI,
            Carinosa104.direccionDentro(red("XEC", "XEC")))
        // Sin direccion pasada para esa red: null, sin inventar.
        assertNull(Carinosa104.direccionDentro(
            red("DOGE", "DOGE")))
        assertNull(Carinosa104.direccionDentro(
            red("LTC", "LTC")))
        // destinoRed: guardada manda, si no la de dentro.
        assertEquals(Carinosa104.DIR_TRON_DUJANI,
            Carinosa104.destinoRed(emptyMap(), red("TRX", "TRX")))
        assertEquals("guardada",
            Carinosa104.destinoRed(
                mapOf("trx-trx" to "guardada"),
                red("TRX", "TRX")))
    }

    @Test fun memoFaltanteDeclarado109() {
        assertEquals(setOf("XRP", "XLM", "HBAR", "TON"),
            Carinosa104.memoFaltante)
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 111"))
        assertTrue(gradle.contains("1.1.94-fase109"))
        val panel = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ajustes/Carinosa104.kt").readText()
        assertTrue(panel.contains("FALTA TU MEMO"))
        assertTrue(panel.contains("faltaMemo"))
        assertTrue(panel.contains("direccionDentro"))
        // Donaciones en el idioma de la app, completo.
        assertTrue(panel.contains("fun tr(s: String)"))
        assertTrue(panel.contains("Idioma57.t(s)"))
        val idioma = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ajustes/Idioma.kt").readText()
        assertTrue(idioma.contains("ESCANEA PARA DONAR CON"))
        assertTrue(idioma.contains("PAGO SEGURO VÍA PAYPAL"))
        // Destinos cifrados/ofuscados con integridad y firma.
        assertTrue(panel.contains("destinoCifrado"))
        assertTrue(panel.contains("firmaVerificada"))
        assertTrue(panel.contains("FIRMA NO VERIFICADA"))
        assertFalse(panel.contains("12s7rvr3NWvLywE8F7"))
        assertEquals("https://app.binance.com/uni-qr/3qAnXWSX",
            Carinosa104.BINANCE_PAY_DUJANI)
        assertEquals(
            "https://www.paypal.com/qrcodes/p2pqrc/Q6WA869PUZZKA",
            Carinosa104.PAYPAL_DUJANI)
        // Aviso copia alterada como la imagen, DETECTADA rojo.
        assertTrue(panel.contains("AvisoCopiaAlterada109"))
        assertTrue(panel.contains("COPIA ALTERADA"))
        assertTrue(panel.contains("AVISO PARA DUJANI"))
        assertTrue(panel.contains("DONACIONES IMPEDIDAS"))
        assertEquals("", Carinosa104.destinoCifrado(
            "LjE6KDoXa3orMT5nT1heWCgmK3YqQil6Py8nZFxDHwo3BCAAHn4c",
            "0000000000000000"))
    }
}
