// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*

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
            "path=\"${InstalacionFreellmapiCore.CARPETA_ACTUALIZACIONES}/\""))
    }

    @Test fun enlaceGithubFreeLlmApiEsServidorLocal() {
        assertTrue(InstalacionFreellmapiCore.esFreeLlmApi62(
            "https://github.com/tashfeenahmed/freellmapi"))
        assertFalse(InstalacionFreellmapiCore.esFreeLlmApi62(
            "https://github.com/otro/proyecto"))
        val repo = AdministradoresIa.detectarRepositorio58(
            "https://github.com/tashfeenahmed/freellmapi")
        assertEquals("FREELLMAPI", repo?.tipo)
        assertEquals(InstalacionFreellmapiCore.URL_FREELLMAPI_LOCAL, repo?.urlBase)
        assertEquals("repo-tashfeenahmed-freellmapi", repo?.id)
    }

    @Test fun otroGithubSigueSiendoCodigoFuente() {
        val repo = AdministradoresIa.detectarRepositorio58(
            "https://github.com/ejemplo/modelo")
        assertEquals("REPOSITORIO GITHUB", repo?.tipo)
    }

    @Test fun sinGgufNoApareceEnLaLista() {
        fun modelo(repo: String, gguf: List<String>) =
            AdministradoresIa.ModeloLocal58(repo, "autor", 1L, "MIT", gguf, false)
        val filtrados = InstalacionFreellmapiCore.soloConGguf62(listOf(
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
            InstalacionFreellmapiCore.etiquetaEstado62("EN_EJECUCION"))
        assertEquals("CONECTADO",
            InstalacionFreellmapiCore.etiquetaEstado62("CONECTADO"))
    }
}
