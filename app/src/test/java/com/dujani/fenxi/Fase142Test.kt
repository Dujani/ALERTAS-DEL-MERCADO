// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ajustes.Carinosa104
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase142Test {
    private fun red(simbolo: String, red: String,
                    etiqueta: Boolean = false) =
        Carinosa104.RedDonacion(
            Carinosa104.claveRed(simbolo, red), simbolo,
            simbolo, red, etiqueta, "")

    @Test fun detectaCarteraBinancePay142() {
        val c = Carinosa104.detectarCartera142(
            red("XRP", "XRP Ledger", true), "rDireccion", true)
        assertEquals("CUENTA BINANCE PAY", c.titulo)
        assertTrue(c.camino.contains("Escanea para pagar"))
        assertTrue(c.coincide)
    }

    @Test fun detectaCarteraEnCadena142() {
        val xrp = Carinosa104.detectarCartera142(
            red("XRP", "XRP Ledger", true),
            "r" + "A".repeat(30), false)
        assertTrue(xrp.titulo.contains("DEPÓSITO EN CADENA"))
        assertTrue(xrp.detalle.contains("XRP"))
        assertTrue(xrp.detalle.contains("obligatoria"))
        assertTrue(xrp.camino.contains("NO Escanea para pagar"))
        assertTrue(xrp.coincide)
        val evm = Carinosa104.detectarCartera142(
            red("USDT", "ERC20"),
            "0x" + "a".repeat(40), false)
        assertTrue(evm.detalle.contains("EVM"))
        assertTrue(evm.coincide)
        val tron = Carinosa104.detectarCartera142(
            red("USDT", "TRON TRC20"),
            "T" + "A".repeat(33), false)
        assertTrue(tron.detalle.contains("TRON"))
        assertTrue(tron.coincide)
    }

    @Test fun formatoQueNoCoincideSeDeclara142() {
        // Direccion EVM elegida como XRP: no coincide y
        // se declara, nunca se finge que coincide.
        val c = Carinosa104.detectarCartera142(
            red("XRP", "XRP Ledger", true),
            "0x" + "a".repeat(40), false)
        assertFalse(c.coincide)
        assertTrue(c.detalle.contains("NO COINCIDE"))
        val sin = Carinosa104.detectarCartera142(
            red("BTC", "BITCOIN"), null, false)
        assertFalse(sin.coincide)
        assertTrue(sin.titulo.contains("SIN DIRECCIÓN"))
    }

    @Test fun placaYVersion142() {
        val raiz = listOf(File("app/src/main/java/com/dujani/" +
            "fenxi/ajustes/Carinosa104.kt"),
            File("src/main/java/com/dujani/fenxi/ajustes/" +
                "Carinosa104.kt")).first { it.exists() }
        val t = raiz.readText()
        assertTrue(t.contains("CARTERA DESTINO DETECTADA"))
        assertTrue(t.contains("detectarCartera142"))
        // Los dos caminos y el formato estandar de la
        // fase 141 siguen dentro.
        assertTrue(t.contains("BINANCE PAY"))
        assertTrue(t.contains("EN CADENA"))
        assertFalse(t.contains("chain=\" +"))
        val gradle = listOf(File("app/build.gradle.kts"),
            File("build.gradle.kts")).first { it.exists() }
            .readText()
        assertTrue(gradle.contains("versionCode = 149"))
        assertTrue(gradle.contains("1.5.2-fase148"))
    }
}
