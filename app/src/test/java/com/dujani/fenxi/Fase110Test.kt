// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ajustes.Carinosa104
import com.dujani.fenxi.ajustes.Tamanos110
import androidx.compose.ui.text.font.FontWeight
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
            // Fase 141: XRP/XLM llevan la etiqueta en el
            // QR estandar; HBAR lleva solo la direccion y
            // la etiqueta se muestra/copia en el panel.
            if (s == "HBAR") assertEquals(dir, qr)
            else assertTrue(qr.contains(memo))
        }
        assertNull(Carinosa104.memoDentro(red("TON")))
        assertEquals(setOf("TON"), Carinosa104.memoFaltante)
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 150"))
        assertTrue(gradle.contains("1.5.3-fase149"))
        val panel = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ajustes/Carinosa104.kt").readText()
        assertTrue(panel.contains("memoDentro"))
        assertTrue(panel.contains("MEMO_XRP_DUJANI"))
        assertTrue(panel.contains("destinoCifrado"))
        // XRP nativa nunca direccion EVM, ni guardada mala.
        val xrp = Carinosa104.RedDonacion("xrp-xrp", "XRP",
            "XRP", "XRP", true, "")
        assertTrue(Carinosa104.direccionDentro(xrp)!!
            .startsWith("r"))
        assertEquals(Carinosa104.DIR_XRP_DUJANI,
            Carinosa104.destinoRed(
                mapOf("xrp-xrp" to Carinosa104.DIR_EVM_DUJANI), xrp))
        assertFalse(Carinosa104.formatoCompatible(xrp,
            Carinosa104.DIR_EVM_DUJANI))
        // Conversion precio real todas monedas + tema app.
        assertTrue(panel.contains("precioReal"))
        assertTrue(panel.contains("ticker/price?symbol="))
        assertTrue(panel.contains("cripto.simbolo == red.simbolo"))
        assertTrue(panel.contains(
            "Color(LocalTema48.current.colorContorno)"))
        assertFalse(panel.contains("turquesa.copy(alpha"))
        // Tamanos unificados toda app + altura adaptativa.
        assertEquals(16f, Tamanos110.unificado(19f, "NOTICIAS",
            FontWeight.Bold), 0f)
        assertEquals(13f, Tamanos110.unificado(14f, "Descripcion",
            FontWeight.Normal), 0f)
        assertEquals(13f, Tamanos110.unificado(20f, "47,060 USD",
            FontWeight.Bold), 0f)
        assertTrue(panel.contains("IntrinsicSize.Max"))
        assertTrue(panel.contains("heightIn(min = 78.dp)"))
        val mlc = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ia/Mlc85.kt").readText()
        assertFalse(mlc.contains("Text(Mlc85.MOTIVO"))
        assertFalse(mlc.contains("Text(Mlc85.OPERATIVO99"))
        assertTrue(mlc.contains("Text(Mlc85.OPERATIVO100"))
        val botones = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/trading/AutoTradingUi.kt").readText()
        assertTrue(botones.contains("sin huecos"))
        assertFalse(botones.contains(
            "if (fila.size == 1) Spacer"))
        val admin = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ia/AdministradoresIa.kt").readText()
        assertTrue(admin.contains("modelosVisibles116.chunked(3)"))
        assertTrue(admin.contains("SELECCIONADOS Y VERIFICADOS"))
        assertTrue(admin.contains("elegidosTodos(ctx, repo.id)"))
        val segundo = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/alertas/SegundoPlano98.kt").readText()
        assertTrue(segundo.contains("NOTIFICACIÓN PERSISTENTE"))
        assertTrue(segundo.contains("NotificationsActive"))
        assertTrue(segundo.contains("icono_zorro85"))
    }
}
