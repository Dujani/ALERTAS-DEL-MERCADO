// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.alertas.Notificaciones111
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase111Test {
    @Test fun tresFormatosDiseno111() {
        assertEquals(Notificaciones111.Formato.SENTIMIENTO,
            Notificaciones111.formatoPara("FĒNXĪ · ALERTA",
                "FUERTES nasdaq,mxn · DÉBILES nvda,plata"))
        assertEquals(Notificaciones111.Formato.IMPACTO,
            Notificaciones111.formatoPara(
                "FĒNXĪ · IMPACTO ALTO · XRP", "titular"))
        assertEquals(Notificaciones111.Formato.NOTICIA,
            Notificaciones111.formatoPara("Noticia confirmada",
                "XRP sube tras anuncio"))
        val lineas = Notificaciones111.lineasDiseno(
            Notificaciones111.Formato.SENTIMIENTO,
            "FĒNXĪ · ALERTA",
            "ANÁLISIS IA · SENTIMIENTO\nMERCADOS AFECTADOS\n" +
                "ENTRADA 1 · OBJETIVO 2 · STOP 0")
        assertEquals("ANÁLISIS IA · SENTIMIENTO", lineas[0])
        assertTrue(lineas.any { it.contains("ENTRADA") })
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 114"))
        assertTrue(gradle.contains("1.1.97-fase112"))
        val alertas = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/alertas/Alertas101.kt").readText()
        assertTrue(alertas.contains("Notificaciones111.aplicar"))
        val motores = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/alertas/MotoresVigilancia.kt").readText()
        assertTrue(motores.split("Notificaciones111.aplicar")
            .size - 1 >= 7)
        // Alertas simplificado + persistente arriba de todo tipo.
        assertTrue(alertas.contains("OPCIONES AVANZADAS"))
        val pantallas = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasPrincipales.kt").readText()
        assertTrue(pantallas.indexOf("PanelSegundoPlano98()") <
            pantallas.indexOf("PanelAlertas101(state, vm)"))
        assertTrue(pantallas.indexOf("PanelAvisosExternos98()") <
            pantallas.indexOf("PanelSegundoPlano98()"))
    }
}
