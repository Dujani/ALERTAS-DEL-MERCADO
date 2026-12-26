// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase107Test {
    @Test fun carinosaComoImagen107() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 170"))
        assertTrue(gradle.contains("1.7.3-fase169"))
        val panel = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ajustes/Carinosa104.kt").readText()
        listOf("INVÍTAME", "UNA CARIÑOSA", "icono_zorro85",
            "MONTO SUGERIDO", "MONTO LIBRE", "CONVERSIÓN",
            "ESCANEA PARA DONAR CON", "QR generado automáticamente",
            "Pago seguro vía PayPal",
            "El QR se genera automáticamente").forEach {
            assertTrue(it, panel.contains(it)) }
        listOf("META DEL MES", "MURO DE AGRADECIMIENTOS",
            "zorro_carinosa104").forEach {
            assertFalse(it, panel.contains(it)) }
    }
}
