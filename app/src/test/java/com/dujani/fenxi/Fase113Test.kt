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
        assertTrue(gradle.contains("versionCode = 116"))
        assertTrue(gradle.contains("1.1.99-fase114"))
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

    @Test fun verificacionIaCaptura113() {
        // Captura: FreeLLMAPI en ejecucion, 369 modelos,
        // elegido AGNES-3.0-FLASH. El conteo sale de la
        // respuesta real del servidor, nada se inventa:
        // 369 ids distintos entran, 369 salen, el elegido
        // esta entre ellos y los duplicados no inflan.
        val ids = (1..368).map { "modelo-$it" } +
            listOf("agnes-3.0-flash", "agnes-3.0-flash")
        val json = "{\"data\":[" + ids.joinToString(",") {
            "{\"id\":\"$it\"}" } + "]}"
        val modelos = com.dujani.fenxi.ia.AdministradoresIa
            .parsearModelos58(json, "FREELLMAPI",
                "MOTOR INTEGRADO", "REMOTO")
        assertEquals(369, modelos.size)
        assertTrue(modelos.any { it.id == "agnes-3.0-flash" })
        // Captura: Mistral instalado, Llama/Gemma/Phi no.
        // El catalogo MLC trae los 8 con su VRAM tal cual.
        val catalogo = com.dujani.fenxi.ia.Mlc85.catalogo
        assertEquals(8, catalogo.size)
        val porNombre = catalogo.associateBy { it.nombre }
        assertEquals("6,0 GB", porNombre["MISTRAL 7B"]?.vramGb)
        assertEquals("3,5 GB", porNombre["LLAMA 3.2 3B"]?.vramGb)
        assertEquals("3,4 GB", porNombre["GEMMA 3 4B"]?.vramGb)
        assertEquals("3,4 GB", porNombre["PHI-4 MINI"]?.vramGb)
        // Tokens: usage real de la respuesta, sin inventar.
        val r = com.dujani.fenxi.ia.parseRespuestaOpenAI(
            "{\"choices\":[{\"message\":{\"content\":\"ok\"}}]," +
                "\"usage\":{\"prompt_tokens\":120," +
                "\"completion_tokens\":30}}")
        assertEquals(120, r.tokensEntrada)
        assertEquals(30, r.tokensSalida)
        val sinUsage = com.dujani.fenxi.ia.parseRespuestaOpenAI(
            "{\"choices\":[{\"message\":{\"content\":\"ok\"}}]}")
        assertEquals(0, sinUsage.tokensEntrada)
        assertEquals(0, sinUsage.tokensSalida)
        // Algoritmos: 50 en total, los 31 primeros son los
        // originales; con serie real calculan, sin serie
        // declaran sin dato en vez de inventar.
        val alg = com.dujani.fenxi.analisis.Algoritmos31
        assertEquals(50, alg.nombres.size)
        assertEquals(50, alg.nombres.distinct().size)
        val serie = (1..220).map { 100.0 + it * 0.25 +
            kotlin.math.sin(it / 5.0) * 3 }
        val resultados = alg.calcular(serie, emptyList(), 65,
            listOf(serie.map { it * 1.01 }), 7.2, 6.0)
        assertEquals(50, resultados.size)
        assertTrue(resultados.count { it.puntuacion != null } >= 31)
        val apartados = alg.apartados(resultados, serie)
        assertTrue(apartados.probabilidadFinal != null)
        val vacio = alg.calcular(emptyList(), emptyList())
        assertEquals(50, vacio.size)
        assertTrue(vacio.all { it.puntuacion == null })
    }

    @Test fun cierreRegistradoYMemoriaMlc113() {
        // Sin Shizuku: el ultimo cierre queda registrado
        // dentro de la aplicacion con causa y pila.
        val texto = com.dujani.fenxi.seguridad
            .RegistroCierre113.formatear("main",
                IllegalStateException("prueba",
                    RuntimeException("causa raiz")), 0L)
        assertTrue(texto.contains("ULTIMO CIERRE"))
        assertTrue(texto.contains("IllegalStateException"))
        assertTrue(texto.contains("causa raiz"))
        // Mistral 7B pide 6,0 GB: sin memoria libre se
        // declara en vez de cerrar la aplicacion por OOM.
        val mlc = com.dujani.fenxi.ia.Mlc99
        assertFalse(mlc.memoriaSuficiente(2_000_000_000L, 6.0))
        assertTrue(mlc.memoriaSuficiente(8_000_000_000L, 6.0))
        assertTrue(mlc.memoriaSuficiente(0L, 0.0))
    }
}
