// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ajustes.Carinosa104
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase105Test {
    @Test fun cadaMonedaSuRedYSuDireccion() {
        val claves = Carinosa104.redes.map { it.clave }
        assertTrue(claves.containsAll(listOf(
            "btc-bitcoin", "trx-tron", "xrp-ripple",
            "usdt-trc20", "usdt-erc20", "usdt-bep20")))
        assertEquals(claves.size, claves.toSet().size)
        val xrp = Carinosa104.red("xrp-ripple")
        assertTrue(xrp.etiqueta)
        assertFalse(Carinosa104.red("btc-bitcoin").etiqueta)
        assertTrue(Carinosa104.avisoRed(xrp)
            .contains("ETIQUETA/MEMO ES OBLIGATORIA"))
        assertTrue(Carinosa104.avisoRed(Carinosa104.red("trx-tron"))
            .contains("SOLO TRX POR LA RED TRON"))
        // La direccion de una red nunca sirve para otra.
        val dirs = mapOf("btc-bitcoin" to "bc1qejemplo")
        assertEquals("bc1qejemplo", Carinosa104.destinoRed(
            dirs, Carinosa104.red("btc-bitcoin")))
        // Fase 109: sin guardada manda la direccion de
        // Dujani ya dentro de la app para esa red.
        assertEquals(Carinosa104.DIR_TRON_DUJANI,
            Carinosa104.destinoRed(
                dirs, Carinosa104.red("trx-tron")))
        assertEquals(Carinosa104.DIR_TRON_DUJANI,
            Carinosa104.destinoRed(
                mapOf("trx-tron" to "  "),
                Carinosa104.red("trx-tron")))
    }

    @Test fun carinosaArribaDeNotificaciones() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 113"))
        assertTrue(gradle.contains("1.1.96-fase111"))
        val secundarias = leer("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasSecundarias.kt")
        val p038 = secundarias.substringAfter("fun P038")
        assertTrue(p038.indexOf("Invítame una cariñosa") in
            0 until p038.indexOf("\"Notificaciones\", notificaciones"))
        val panel = leer("src/main/java/com/dujani/fenxi/" +
            "ajustes/Carinosa104.kt")
        listOf("TRON TRC20", "Etiqueta/memo obligatoria",
            "destinoRed", "avisoRed").forEach {
            assertTrue(it, panel.contains(it)) }
    }
}
