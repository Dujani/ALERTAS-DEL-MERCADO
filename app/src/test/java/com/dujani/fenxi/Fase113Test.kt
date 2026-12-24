// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase113Test {
    @Test fun limpieza113SinPerderFunciones() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 115"))
        assertTrue(gradle.contains("1.1.98-fase113"))
        val base = File(raiz, "src/main/java/com/dujani/fenxi")
        // Codigo muerto retirado en la fase 113: no vuelve.
        val muertos = listOf(
            "actualizacion/ActualizacionUi.kt" to "Tarjeta10",
            "analisis/AnomaliasUi.kt" to "ChipFase5",
            "diseno/PrimitivasOmegaUi.kt" to "FondoOmega",
            "noticias/EtiquetadoNoticiasUi.kt" to "TarjetaNoticia67",
            "noticias/NoticiasUi.kt" to "TarjetaExpediente")
        muertos.forEach { (ruta, nombre) ->
            assertFalse(nombre, File(base, ruta).readText()
                .contains("fun $nombre"))
        }
        // Recursos huerfanos retirados; el zorro del icono sigue.
        val res = File(raiz, "src/main/res")
        assertFalse(File(res, "drawable-nodpi/" +
            "icono_principal49.png").exists())
        assertFalse(File(res, "drawable-nodpi/" +
            "zorro_carinosa104.png").exists())
        assertTrue(File(res, "drawable-nodpi/" +
            "icono_zorro85.png").exists())
        // Funciones vivas intactas tras la limpieza.
        assertTrue(File(base, "alertas/Notificaciones111.kt")
            .readText().contains("Notificaciones111"))
        assertTrue(File(base, "ajustes/Carinosa104.kt")
            .readText().contains("INVÍTAME"))
    }
}
