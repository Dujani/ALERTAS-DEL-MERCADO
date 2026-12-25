// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ajustes.Tamanos110
import com.dujani.fenxi.alertas.Notificaciones111
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase112Test {
    @Test fun mismoFormatoImagenes112() {
        // Imagen 1: noticia tipo XRP con impacto x/10.
        val noticia = Notificaciones111.datosDesdeTexto(
            "XRP · 06:09 CDMX",
            "XRP FALLS 19% EN UN MES +4.23 % impacto 7.2 / 10")
        assertEquals("XRP", noticia.simbolo)
        assertEquals(7.2, noticia.impacto!!, 0.001)
        assertTrue(noticia.variacion.contains("4.23"))
        // Imagen 3: sentimiento con mercados afectados.
        val sentimiento = Notificaciones111.datosDesdeTexto(
            "FĒNXĪ · ALERTA",
            "FUERTES mxn,nasdaq · DÉBILES nvda,plata")
        assertEquals(Notificaciones111.Formato.SENTIMIENTO,
            sentimiento.formato)
        assertEquals(listOf("MXN", "NASDAQ", "NVDA", "PLATA"),
            sentimiento.mercados.map { it.simbolo })
        // Imagen 2: impacto alto con niveles.
        val impacto = Notificaciones111.datosDesdeTexto(
            "FĒNXĪ · IMPACTO ALTO · BTC",
            "ANÁLISIS IA · SENTIMIENTO\nBTC · TONO NEUTRO · " +
                "IMPACTO 7.3/10\nTitular\nMERCADOS AFECTADOS\n" +
                "BTC\nENTRADA 47046 · OBJETIVO 47394 · STOP 46774")
        assertEquals(Notificaciones111.Formato.IMPACTO,
            impacto.formato)
        assertEquals("47046", impacto.entrada)
        assertEquals("47394", impacto.objetivo)
        assertEquals("46774", impacto.stop)
        // Persistente ya no se disfraza de sentimiento.
        assertEquals(Notificaciones111.Formato.PERSISTENTE,
            Notificaciones111.formatoPara(
                "FĒNXĪ · NOTIFICACIÓN PERSISTENTE",
                "Última revisión: 14 mercados"))
        // Tamanos captura: titulo como titular, descripcion
        // y numeros como descripcion, sin excepcion.
        assertEquals(Tamanos110.TITULO,
            Tamanos110.unificado(17f, "LOS PROYECTOS DE " +
                "CRIPTOGRAFIA", FontWeight.ExtraBold), 0.001f)
        assertEquals(Tamanos110.DESCRIPCION,
            Tamanos110.unificado(12f, "LOS PROYECTOS " +
                "EXPERIMENTALES EN BITCOINTALK", null), 0.001f)
        assertEquals(Tamanos110.DESCRIPCION,
            Tamanos110.unificado(24f, "+4.23 %",
                FontWeight.ExtraBold), 0.001f)
        assertEquals(Tamanos110.DESCRIPCION,
            Tamanos110.unificado(17f, "1.8 / 10",
                FontWeight.ExtraBold), 0.001f)
        assertEquals(Tamanos110.DESCRIPCION,
            Tamanos110.unificado(10f, "PUBLICO",
                FontWeight.Bold), 0.001f)
        // Memos ya pasados: QR automatico sin PRÓXIMAMENTE
        // con los nombres reales de red de Binance.
        for ((simbolo, redNombre) in listOf(
                "XRP" to "XRP Ledger",
                "XRP" to "Ripple (XRP)",
                "HBAR" to "Hedera Hashgraph (HBAR)",
                "XLM" to "Stellar Lumens (XLM)")) {
            val redReal = com.dujani.fenxi.ajustes.Carinosa104
                .RedDonacion(
                    com.dujani.fenxi.ajustes.Carinosa104
                        .claveRed(simbolo, simbolo),
                    simbolo, simbolo, redNombre, true, "")
            val memo = com.dujani.fenxi.ajustes.Carinosa104
                .memoDentro(redReal)
            assertNotNull(simbolo + " " + redNombre, memo)
            assertTrue(memo!!.all { it.isDigit() })
            val dir = com.dujani.fenxi.ajustes.Carinosa104
                .direccionDentro(redReal)
            assertNotNull(dir)
            val qr112 = com.dujani.fenxi.ajustes.Carinosa104
                .qrDonacion(redReal, dir!!, 6.37, memo)
            // Fase 141: HBAR solo direccion en el QR.
            if (simbolo == "HBAR") assertEquals(dir, qr112)
            else assertTrue(qr112.contains(memo))
        }
        // XRP en otra cadena no lleva el memo nativo.
        assertNull(com.dujani.fenxi.ajustes.Carinosa104
            .memoDentro(com.dujani.fenxi.ajustes.Carinosa104
                .RedDonacion("xrp-bsc", "XRP", "XRP",
                    "BNB Smart Chain (BEP20)", false, "")))
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 143"))
        assertTrue(gradle.contains("1.4.6-fase142"))
        // Una por una: sin grupo ni resumen de grupo.
        val motores = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/alertas/MotoresVigilancia.kt").readText()
        assertFalse(motores.contains("setGroupSummary(true)"))
        // Modelos: ELEGIDO visible con conteo y nombre
        // dentro de contorno; ELEGIR propio contorno 80%.
        val admins = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ia/AdministradoresIa.kt").readText()
        assertTrue(admins.contains("ELEGIDOS: $"))
        assertTrue(admins.contains("ELEGIDO ✓"))
        assertTrue(admins.contains("fillMaxWidth(0.8f)"))
        assertFalse(motores.contains(".setGroup(grupo)"))
        assertTrue(motores.contains("aplicarDatos"))
        assertTrue(motores.contains("NoticiasImpacto92.impacto10"))
        val notif = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/alertas/Notificaciones111.kt").readText()
        for (pieza in listOf("MERCADOS AFECTADOS",
            "IA UNIVERSAL · 50 ALGORITMOS",
            "CORRELACIÓN NOTICIA-PRECIO", "PUBLICÓ:",
            "TAMBIÉN AFECTA", "IMPACTO ALTO", "ENTRADA",
            "OBJETIVO", "STOP", "NEGATIVO", "POSITIVO",
            "fenxi114-"))
            assertTrue(pieza, notif.contains(pieza))
        // Ningun archivo escapa del Text central.
        val escapes = File(raiz, "src/main/java")
            .walkTopDown().filter { it.extension == "kt" }
            .filter { it.readText().contains(
                "import androidx.compose.material3.Text\n") }
            .map { it.name }.toList()
        assertTrue("escapes: " + escapes, escapes.isEmpty())
    }
}
