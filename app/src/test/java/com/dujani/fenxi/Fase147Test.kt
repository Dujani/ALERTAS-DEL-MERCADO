// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.pantallas.MiedoPropio120
import com.dujani.fenxi.radar.RadarSinContornoCore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase147Test {
    private fun leer(ruta: String) = File(ruta).readText()

    @Test fun dominanciaTodoElMercado147() {
        val c = MiedoPropio120.dominanciaTodo147(
            mapOf("btc" to 54.0, "eth" to 12.0, "usdt" to 5.0))
        assertEquals("DOMINANCIA", c.nombre)
        assertNotNull(c.valor)
        val sin = MiedoPropio120.dominanciaTodo147(null)
        assertEquals("DOMINANCIA", sin.nombre)
        assertEquals(null, sin.valor)
        val parse = MiedoPropio120.parseDominanciaTodo147(
            """{"data":{"market_cap_percentage":""" +
            """{"btc":54.1,"eth":12.2}}}""")
        assertEquals(2, parse?.size)
    }

    @Test fun tamanoReal147() {
        // 129.847.717 bytes son 129,8 MB reales, no 123,8.
        assertEquals("129.8 MB",
            RadarSinContornoCore.tamano51(129_847_717L))
    }

    @Test fun nuevePuntos147() {
        val alertas = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/Alertas101.kt")
        assertTrue(alertas.contains("avisoPersistenteUnaVez147"))
        assertTrue(alertas.contains("reiniciarReloj147"))
        assertTrue(alertas.contains("NO VUELVE A APARECER"))
        val segundo = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/SegundoPlano98.kt")
        assertTrue(segundo.contains("delay(60_000L)"))
        assertTrue(segundo.contains("mantenerDespierto147"))
        assertTrue(segundo.contains("ArranqueVigilancia147"))
        val manif = leer("src/main/AndroidManifest.xml")
        assertTrue(manif.contains("RECEIVE_BOOT_COMPLETED"))
        val notif = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/Notificaciones111.kt")
        assertTrue(notif.contains("1440, 810"))
        val ui = leer("src/main/java/com/dujani/fenxi/" +
            "pantallas/PantallasPrincipales.kt")
        // Selector arriba, botones pequenos ajustados.
        assertTrue(ui.indexOf("altoDp147 = 28f") <
            ui.indexOf("Medidor43(propio"))
        assertFalse(ui.contains("c.valor.toInt().toString()"))
        val miedo = leer("src/main/java/com/dujani/fenxi/" +
            "pantallas/MiedoPropio120.kt")
        assertFalse(miedo.contains("\"DOMINANCIA BTC\""))
        assertTrue(miedo.contains("variacionVentana147"))
        assertTrue(miedo.contains("senalIA39"))
        val act = leer("src/main/java/com/dujani/fenxi/" +
            "actualizacion/ActualizacionUi.kt")
        assertTrue(act.contains("tamanoInstalado147"))
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 162"))
        assertTrue(gradle.contains("1.6.5-fase161"))
    }
}
