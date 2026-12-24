// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ajustes.Carinosa104
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase110Test {
    private fun red(simbolo: String) = Carinosa104.RedDonacion(
        Carinosa104.claveRed(simbolo, simbolo), simbolo,
        simbolo, simbolo, true, "")

    @Test fun memosDujaniDentro110() {
        for (s in listOf("XRP", "HBAR", "XLM")) {
            val memo = Carinosa104.memoDentro(red(s))
            assertNotNull(s, memo)
            assertTrue(memo!!.isNotBlank())
            assertTrue(memo.all { it.isDigit() })
            val dir = Carinosa104.direccionDentro(red(s))!!
            val qr = Carinosa104.qrDonacion(red(s), dir, 1.0, memo)
            assertTrue(qr.contains("memo=" + memo))
        }
        assertNull(Carinosa104.memoDentro(red("TON")))
        assertEquals(setOf("TON"), Carinosa104.memoFaltante)
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 112"))
        assertTrue(gradle.contains("1.1.95-fase110"))
        val panel = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ajustes/Carinosa104.kt").readText()
        assertTrue(panel.contains("memoDentro"))
        assertTrue(panel.contains("MEMO_XRP_DUJANI"))
        assertTrue(panel.contains("destinoCifrado"))
    }
}
