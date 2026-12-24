// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase108Test {
    @Test fun idiomasNoCongela108() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 111"))
        assertTrue(gradle.contains("1.1.94-fase109"))
        val panel = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ajustes/Idioma.kt").readText()
        // Catalogo fuera del hilo principal y cacheado.
        assertTrue(panel.contains("Dispatchers.Default"))
        assertTrue(panel.contains("catalogoCache"))
        assertTrue(panel.contains("CARGANDO IDIOMAS"))
        // Lista perezosa: solo placas visibles, sin quitar idiomas.
        assertTrue(panel.contains("LazyColumn"))
        assertTrue(panel.contains("items(filtrados"))
        assertFalse(panel.contains("verticalScroll"))
        // Siguen todos: variantes regionales + ISO + buscador.
        assertTrue(panel.contains("getAvailableLocales"))
        assertTrue(panel.contains("getISOLanguages"))
        assertTrue(panel.contains("BUSCAR IDIOMA"))
    }

    @Test fun qrDujaniDentroDeLaApp108() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val panel = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ajustes/Carinosa104.kt").readText()
        // Decodificados de los QR de Dujani, ya dentro de la app.
        assertTrue(panel.contains(
            "https://app.binance.com/uni-qr/3qAnXWSX"))
        assertTrue(panel.contains(
            "https://www.paypal.com/qrcodes/p2pqrc/Q6WA869PUZZKA"))
        assertTrue(panel.contains("BINANCE_PAY_DUJANI"))
        assertTrue(panel.contains("PAYPAL_DUJANI"))
        // Lista: icono oficial izquierda, cadena derecha solo
        // con su nombre oficial de Binance.
        assertTrue(panel.contains("IconoOficial50(r.simbolo, 48)"))
        assertTrue(panel.contains("Text(r.red,"))
        assertFalse(panel.contains(
            "r.simbolo + \" · \" + r.nombre"))
        // Solo buscador en monedas e idiomas, sin lista larga.
        assertTrue(panel.contains(
            "ESCRIBE PARA BUSCAR TU MONEDA O CADENA"))
        val idiomas = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ajustes/Idioma.kt").readText()
        assertTrue(idiomas.contains(
            "ESCRIBE PARA BUSCAR TU IDIOMA"))
        assertTrue(idiomas.contains(
            "if (busqueda.isBlank()) emptyList()"))
    }
}
