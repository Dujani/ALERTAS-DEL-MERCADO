// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ajustes.Carinosa104
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase141Test {
    private fun red(simbolo: String, red: String,
                    etiqueta: Boolean = false) =
        Carinosa104.RedDonacion(
            Carinosa104.claveRed(simbolo, red), simbolo,
            simbolo, red, etiqueta, "")

    @Test fun qrEstandarPorRed141() {
        // BTC BIP-21 sin chain= inventado.
        assertEquals("bitcoin:1Direccion?amount=0.001",
            Carinosa104.qrDonacion(red("BTC", "BITCOIN"),
                "1Direccion", 0.001, null))
        // XRP etiqueta como dt=, nunca memo= generico.
        val xrp = Carinosa104.qrDonacion(
            red("XRP", "XRP Ledger", true),
            "rDireccion", 6.2, "12345")
        assertTrue(xrp.startsWith("ripple:rDireccion?"))
        assertTrue(xrp.contains("amount=6.2"))
        assertTrue(xrp.contains("dt=12345"))
        assertFalse(xrp.contains("chain="))
        assertFalse(xrp.contains("memo="))
        // XLM SEP-7 con memo_type.
        val xlm = Carinosa104.qrDonacion(
            red("XLM", "STELLAR", true), "GDireccion", 10.0, "777")
        assertTrue(xlm.startsWith("stellar:pay?destination="))
        assertTrue(xlm.contains("memo=777"))
        assertTrue(xlm.contains("memo_type=MEMO_TEXT"))
        // ETH nativa EIP-681: chainId 1 y valor en wei.
        assertEquals("ethereum:0xDireccion@1?value=" +
            "1000000000000000000",
            Carinosa104.qrDonacion(red("ETH", "ERC20"),
                "0xDireccion", 1.0, null))
        // BNB nativa BEP20 chainId 56.
        assertTrue(Carinosa104.qrDonacion(red("BNB", "BEP20 BSC"),
            "0xDireccion", 0.5, null)
            .startsWith("ethereum:0xDireccion@56?value="))
        // Tokens sin contrato conocido: solo la direccion,
        // que es lo que espera el retiro de Binance.
        assertEquals("TDireccion", Carinosa104.qrDonacion(
            red("USDT", "TRON TRC20"), "TDireccion", 5.0, null))
        assertEquals("0xDireccion", Carinosa104.qrDonacion(
            red("USDT", "ERC20"), "0xDireccion", 5.0, null))
        assertEquals("0xDireccion", Carinosa104.qrDonacion(
            red("USDT", "BEP20 BSC"), "0xDireccion", 5.0, null))
        // HBAR sin estandar seguro: solo la direccion.
        assertEquals("0.0.123", Carinosa104.qrDonacion(
            red("HBAR", "HEDERA", true), "0.0.123", 10.0, "999"))
        // SOL Solana Pay y TON nanotons con comentario.
        assertEquals("solana:DireccionSol?amount=1.5",
            Carinosa104.qrDonacion(red("SOL", "SOLANA"),
                "DireccionSol", 1.5, null))
        val ton = Carinosa104.qrDonacion(red("TON", "TON", true),
            "UQDireccion", 2.0, "555")
        assertTrue(ton.startsWith("ton://transfer/UQDireccion?"))
        assertTrue(ton.contains("amount=2000000000"))
        assertTrue(ton.contains("text=555"))
    }

    @Test fun cantidadIgualPantallaYQr141() {
        assertEquals("6.2", Carinosa104.formatoCantidad141(6.2))
        assertEquals("6.20123456",
            Carinosa104.formatoCantidad141(6.20123456))
        assertEquals("0", Carinosa104.formatoCantidad141(0.000000001))
        assertEquals("0", Carinosa104.formatoCantidad141(0.0))
        // Cantidad diminuta: el QR no lleva monto cero.
        assertEquals("bitcoin:1Direccion",
            Carinosa104.qrDonacion(red("BTC", "BITCOIN"),
                "1Direccion", 0.000000001, null))
        assertTrue(Carinosa104.qrLlevaMonto141(red("BTC", "BITCOIN")))
        assertTrue(Carinosa104.qrLlevaMonto141(red("ETH", "ERC20")))
        assertFalse(Carinosa104.qrLlevaMonto141(
            red("USDT", "TRON TRC20")))
        assertFalse(Carinosa104.qrLlevaMonto141(
            red("HBAR", "HEDERA", true)))
    }

    @Test fun panelDosCaminos141() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 159"))
        assertTrue(gradle.contains("1.6.2-fase158"))
        val panel = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ajustes/Carinosa104.kt").readText()
        // Dos caminos separados con su escanner declarado.
        listOf("BINANCE PAY", "EN CADENA", "viaBinancePay",
            "Escanea para pagar en Binance",
            "ESCANEA CON BINANCE PAY",
            "NO en Escanea para pagar de ",
            "avisoRed(red)", "ErrorCorrectionLevel.H",
            "COPIAR DIRECCIÓN + ETIQUETA",
            "FontFamily.Monospace", "formatoCantidad141",
            "antiguedad141", "QR SIN MONTO",
            "Monto sugerido").forEach {
            assertTrue(it, panel.contains(it)) }
        // Sin icono tapando el centro del QR y sin la
        // afirmacion de tasa actual sin hora.
        assertFalse(panel.contains("IconoOficial50(red.simbolo, 52)"))
        assertFalse(panel.contains("Tasa actual"))
        // La fila Red muestra la red real, no la moneda.
        assertTrue(panel.contains("else red.red"))
        assertFalse(panel.contains("Text(red.nombre, color = Color.White, fontSize = 15.sp"))
    }
}
