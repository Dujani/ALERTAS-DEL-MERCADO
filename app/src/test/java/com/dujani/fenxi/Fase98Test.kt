// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.alertas.AvisosExternos98
import com.dujani.fenxi.alertas.Canal98
import com.dujani.fenxi.pantallas.ApartadosCore
import com.dujani.fenxi.pantallas.apartadosSecciones98
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase98Test {
    @Test fun alertasVisibleEnSecciones() {
        assertTrue(apartadosSecciones98.any {
            it.first == "006" && it.second == "ALERTAS" })
        assertEquals(apartadosSecciones98.size,
            apartadosSecciones98.map { it.first }.distinct().size)
    }
    @Test fun marcaBotonesExtraBorradoSoloDeAjustes() {
        val ajustes = ApartadosCore.apartados.first { it.numero == "038" }
        assertFalse(ajustes.funciones.any { it.numero == "048" })
        // Lo demas de Ajustes intacto.
        assertTrue(ajustes.funciones.any { it.numero == "033" })
        assertTrue(ajustes.funciones.any { it.numero == "034" })
        assertTrue(ajustes.funciones.any { it.numero == "040" })
    }
    @Test fun canalesPagoProximamenteSinFingir() {
        for (c in listOf(Canal98.WHATSAPP, Canal98.SMS, Canal98.LLAMADA)) {
            assertTrue(c.pago)
            val motivo = AvisosExternos98.motivoNoEnvia(
                c, "+521234567890", "cuenta", "clave")
            assertTrue(motivo!!.startsWith("PRÓXIMAMENTE"))
        }
        assertFalse(Canal98.TELEGRAM.pago)
        assertFalse(Canal98.CORREO.pago)
    }
    @Test fun telegramYCorreoValidanDatos() {
        assertNull(AvisosExternos98.motivoNoEnvia(
            Canal98.TELEGRAM, "12345", "", "token"))
        assertNotNull(AvisosExternos98.motivoNoEnvia(
            Canal98.TELEGRAM, "", "", "token"))
        assertNull(AvisosExternos98.motivoNoEnvia(Canal98.CORREO,
            "a@b.com", "smtp.gmail.com:465|a@b.com", "clave-app"))
        assertNotNull(AvisosExternos98.motivoNoEnvia(Canal98.CORREO,
            "a@b.com", "sin-formato", "clave-app"))
        assertEquals(Triple("smtp.gmail.com", 465, "a@b.com"),
            AvisosExternos98.extraSmtp("smtp.gmail.com:465|a@b.com"))
    }
    @Test fun servicioYBateriaEnManifiestoYVersion98() {
        val manifiesto = File("src/main/AndroidManifest.xml").readText()
        assertTrue(manifiesto.contains("ServicioVigilancia98"))
        assertTrue(manifiesto.contains(
            "REQUEST_IGNORE_BATTERY_OPTIMIZATIONS"))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 102"))
        assertTrue(gradle.contains("1.1.85-fase100"))
    }
}
