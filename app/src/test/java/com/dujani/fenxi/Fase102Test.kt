// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.alertas.Redes102
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase102Test {
    @Test fun clasificaTiposCriticos() {
        assertEquals("HAKEO O SEGURIDAD",
            Redes102.clasificar("Exchange hack: funds stolen"))
        assertEquals("PAUSA O RETIROS",
            Redes102.clasificar("Withdrawals paused for maintenance"))
        assertEquals("DESBLOQUEO DE TOKENS",
            Redes102.clasificar("Token unlock cliff tomorrow"))
        assertEquals("AVISO DE RED",
            Redes102.clasificar("New listing announcement today"))
    }

    @Test fun parseaTelegramYAtom() {
        val tg = Redes102.parseTelegram(
            """<div class="tgme_widget_message_text js-message_text" dir="auto">Withdrawals <b>paused</b> until further notice today</div>""",
            "BINANCE")
        assertEquals(1, tg.size)
        assertEquals("PAUSA O RETIROS", tg[0].tipo)
        assertTrue(tg[0].titulo.contains("paused"))
        val yt = Redes102.parseAtom(
            "<feed><entry><title>Bitcoin hack explained</title>" +
            "</entry></feed>", "YOUTUBE")
        assertEquals(1, yt.size)
        assertEquals("HAKEO O SEGURIDAD", yt[0].tipo)
    }

    @Test fun versionYPanelEnAlertas() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 104"))
        assertTrue(gradle.contains("1.1.87-fase102"))
        val pantallas = leer("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasPrincipales.kt")
        assertTrue(pantallas.contains("PanelRedes102()"))
        val redes = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/Redes102.kt")
        assertTrue(redes.contains("NO VERIFICADA"))
        assertTrue(redes.contains("PRÓXIMAMENTE"))
    }
}
