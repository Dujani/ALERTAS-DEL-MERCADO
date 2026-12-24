// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.alertas.Notificaciones111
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
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 114"))
        assertTrue(gradle.contains("1.1.97-fase112"))
        // Una por una: sin grupo ni resumen de grupo.
        val motores = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/alertas/MotoresVigilancia.kt").readText()
        assertFalse(motores.contains("setGroupSummary(true)"))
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
            "setGroup(null)"))
            assertTrue(pieza, notif.contains(pieza))
    }
}
