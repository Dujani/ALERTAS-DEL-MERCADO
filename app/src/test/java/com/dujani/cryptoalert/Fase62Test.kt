package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase62Test {
    @Test fun filePathsDeclaraLaCarpetaDeDescarga() {
        // Regresion del cierre al instalar: la APK vive en
        // filesDir/actualizaciones y file_paths debe declararla.
        val xml = listOf(
            File("src/main/res/xml/file_paths.xml"),
            File("app/src/main/res/xml/file_paths.xml")
        ).firstOrNull { it.exists() }?.readText()
        assertTrue("file_paths.xml no encontrado en la prueba",
            xml != null)
        assertTrue(xml!!.contains("<files-path"))
        assertTrue(xml.contains(
            "path=\"${Fase62Core.CARPETA_ACTUALIZACIONES}/\""))
    }

    @Test fun enlaceGithubFreeLlmApiEsServidorLocal() {
        assertTrue(Fase62Core.esFreeLlmApi62(
            "https://github.com/tashfeenahmed/freellmapi"))
        assertFalse(Fase62Core.esFreeLlmApi62(
            "https://github.com/otro/proyecto"))
        val repo = Fase58Ia.detectarRepositorio58(
            "https://github.com/tashfeenahmed/freellmapi")
        assertEquals("FREELLMAPI", repo?.tipo)
        assertEquals(Fase62Core.URL_FREELLMAPI_LOCAL, repo?.urlBase)
        assertEquals("repo-tashfeenahmed-freellmapi", repo?.id)
    }

    @Test fun otroGithubSigueSiendoCodigoFuente() {
        val repo = Fase58Ia.detectarRepositorio58(
            "https://github.com/ejemplo/modelo")
        assertEquals("REPOSITORIO GITHUB", repo?.tipo)
    }

    @Test fun sinGgufNoApareceEnLaLista() {
        fun modelo(repo: String, gguf: List<String>) =
            Fase58Ia.ModeloLocal58(repo, "autor", 1L, "MIT", gguf, false)
        val filtrados = Fase62Core.soloConGguf62(listOf(
            modelo("facebook/opt-125m", emptyList()),
            modelo("openai/gpt-oss-20b", emptyList()),
            modelo("ornith-ai/Ornith-1.5-9B-GGUF",
                listOf("Ornith-1.5-9B-Q4_K_M.gguf"))
        ))
        assertEquals(listOf("ornith-ai/Ornith-1.5-9B-GGUF"),
            filtrados.map { it.repo })
    }

    @Test fun estadoLegibleSinGuionBajo() {
        assertEquals("EN EJECUCIÓN",
            Fase62Core.etiquetaEstado62("EN_EJECUCION"))
        assertEquals("CONECTADO",
            Fase62Core.etiquetaEstado62("CONECTADO"))
    }
}
