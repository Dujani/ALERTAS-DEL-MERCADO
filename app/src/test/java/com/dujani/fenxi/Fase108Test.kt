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
        assertTrue(gradle.contains("versionCode = 110"))
        assertTrue(gradle.contains("1.1.93-fase108"))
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
}
