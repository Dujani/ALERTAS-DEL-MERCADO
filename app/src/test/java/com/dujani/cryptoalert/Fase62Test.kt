package com.dujani.cryptoalert

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*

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
