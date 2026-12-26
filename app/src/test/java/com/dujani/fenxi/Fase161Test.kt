// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.actualizacion.parsearUpdateJson
import com.dujani.fenxi.actualizacion.compararVersiones
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase161Test {
    @Test fun updateJsonCortoDetectado() {
        // Formato exacto publicado en v1.6.0/v1.6.1 que
        // antes no se detectaba.
        val json = "{\"version\":\"1.6.1\"," +
            "\"versionCode\":158," +
            "\"apk\":\"FENXI-v1.6.1-Alfa.apk\"," +
            "\"tamano\":130343398," +
            "\"sha256\":\"be78d670e6ff5253889939d060e79044" +
            "bd3fa232d3acccd74f70ad0646517e57\"}"
        val r = parsearUpdateJson(json)
        assertNotNull(r)
        assertEquals("FENXI-v1.6.1-Alfa.apk", r!!.nombreApk)
        assertEquals(130343398L, r.tamanoBytes)
        assertTrue(r.urlApk.contains(
            "/Dujani/FENXI/releases/download/" +
                "v1.6.1-alfa/FENXI-v1.6.1-Alfa.apk"))
        assertTrue(compararVersiones(r.etiqueta,
            "1.6.0-fase156") > 0)
    }

    @Test fun diagnosticoYRevision60s() {
        val ui = File("src/main/java/com/dujani/fenxi/" +
            "actualizacion/ActualizacionUi.kt").readText()
        assertTrue(ui.contains("actualizacion161"))
        assertTrue(ui.contains("delay(60_000L)"))
        assertTrue(ui.contains("ultimaRevision"))
    }

    @Test fun version161() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("1.7.4-fase170"))
        assertTrue(gradle.contains("versionCode = 171"))
    }
}
