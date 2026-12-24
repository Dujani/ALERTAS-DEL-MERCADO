// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.alertas.Alertas101
import com.dujani.fenxi.alertas.Redes102
import com.dujani.fenxi.nucleo.Quote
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

    @Test fun silencioIntervaloSensibilidadTodoMercado() {
        // Mercado fuera del catalogo fijo: simbolo real, no vacio.
        val q = Quote("pepe", 0.001, 20.0, emptyList(),
            "CoinGecko", System.currentTimeMillis())
        assertEquals("PEPE", Alertas101.simboloDe(q))
        assertEquals(0.5, Alertas101.factorSensibilidad("ALTA"), 0.001)
        assertEquals(2.0, Alertas101.factorSensibilidad("BAJA"), 0.001)
        // Sensibilidad BAJA exige el doble: +20% no dispara,
        // con ALTA si dispara.
        val baja = Alertas101.detectar(listOf(q),
            System.currentTimeMillis()) { 2.0 }
        assertTrue(baja.none { it.first == "volumen-volatilidad" })
        val alta = Alertas101.detectar(listOf(q),
            System.currentTimeMillis()) { 0.5 }
        assertTrue(alta.any { it.first == "volumen-volatilidad" })
    }

    @Test fun notificacionTresFormatos() {
        val corto = Alertas101.textoNotificacion("CORTO", "XRP",
            "Titular real", "POSITIVO", "8.8/10", "1", "2", "0.5")
        assertEquals("XRP · Titular real", corto)
        val sent = Alertas101.textoNotificacion("SENTIMIENTO",
            "XRP", "Titular real", "POSITIVO", "8.8/10",
            "1", "2", "0.5")
        assertTrue(sent.contains("ANÁLISIS IA · SENTIMIENTO"))
        assertTrue(sent.contains("IMPACTO 8.8/10"))
        val completo = Alertas101.textoNotificacion("COMPLETO",
            "XRP", "Titular real", "POSITIVO", "8.8/10",
            "1", "2", "0.5")
        assertTrue(completo.contains("MERCADOS AFECTADOS"))
        assertTrue(completo.contains("ENTRADA 1"))
        assertTrue(completo.contains("STOP 0.5"))
    }

    @Test fun versionYPanelEnAlertas() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 115"))
        assertTrue(gradle.contains("1.1.98-fase113"))
        val pantallas = leer("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasPrincipales.kt")
        assertTrue(pantallas.contains("PanelRedes102()"))
        val redes = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/Redes102.kt")
        assertTrue(redes.contains("NO VERIFICADA"))
        assertTrue(redes.contains("PRÓXIMAMENTE"))
    }
}
