// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase124Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    @Test fun permisoNotificacionesSePideAlAbrir() {
        // Causa fase 124: POST_NOTIFICATIONS nunca se
        // pedia en tiempo de ejecucion y Android
        // descartaba todos los avisos en silencio.
        val main = leer(
            "src/main/java/com/dujani/fenxi/MainActivity.kt")
        assertTrue(main.contains(
            "Manifest.permission.POST_NOTIFICATIONS"))
        assertTrue(main.contains("requestPermissions("))
        // El ciclo de alertas tambien con la app abierta,
        // no solo en Segundo Plano apagado por defecto.
        assertTrue(main.contains("Alertas101.ciclo(appRef"))
    }

    @Test fun canalesImportanciaAltaYDisenoTarjeta() {
        val alertas = leer(
            "src/main/java/com/dujani/fenxi/alertas/" +
                "Alertas101.kt")
        assertTrue(alertas.contains("\"alertas124\""))
        assertTrue(alertas.contains("IMPORTANCE_HIGH"))
        assertTrue(alertas.contains("PRIORITY_HIGH"))
        assertTrue(alertas.contains("setContentIntent(abrir124)"))
        val motores = leer(
            "src/main/java/com/dujani/fenxi/alertas/" +
                "MotoresVigilancia.kt")
        assertTrue(motores.contains("noticias124_s"))
        // Impacto alto automatico sin regla del usuario.
        assertTrue(motores.contains("noticias_impacto_124"))
        assertTrue(motores.contains(
            "Alertas101.activa(context, \"noticia-confirmada\")"))
        // El diseno de tarjeta de las imagenes sigue.
        val diseno = leer(
            "src/main/java/com/dujani/fenxi/alertas/" +
                "Notificaciones111.kt")
        assertTrue(!diseno.contains("DecoratedCustomViewStyle()"))
        assertTrue(diseno.contains("ANÁLISIS IA · SENTIMIENTO"))
        assertTrue(diseno.contains("IMPACTO ALTO"))
        assertTrue(diseno.contains("NOTICIA · MERCADO AFECTADO"))
    }

    @Test fun version124() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 157"))
        assertTrue(gradle.contains("1.6.1-fase157"))
    }
}
