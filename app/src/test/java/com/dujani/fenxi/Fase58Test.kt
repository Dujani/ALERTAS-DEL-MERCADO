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

class Fase58Test {
    @Test fun proveedoresApisIaReconocidos() {
        val ids = AdministradoresIa.proveedoresApi.map { it.id }
        listOf("openai", "gemini", "anthropic", "deepseek", "groq",
            "mistral", "xai", "cohere", "together", "fireworks",
            "huggingface-inference").forEach {
            assertTrue("falta $it", it in ids)
        }
        // Conexion unica por proveedor, sin duplicar credenciales.
        assertEquals(ids.size, ids.distinct().size)
        AdministradoresIa.proveedoresApi.forEach {
            assertTrue(it.base.startsWith("https://"))
            assertTrue(it.rutaModelos.contains("models"))
        }
    }

    @Test fun iaGratuitaSinHuggingFaceNiClaves() {
        assertFalse(AdministradoresIa.proveedoresGratuitos.any {
            it.nombre.contains("Hugging", true) })
        assertTrue(AdministradoresIa.proveedoresGratuitos.isNotEmpty())
        AdministradoresIa.proveedoresGratuitos.forEach {
            assertTrue(it.urlOficial.startsWith("https://"))
            assertTrue(it.causa.isNotBlank())
        }
    }

    @Test fun parsearModelosRealesSinInventar() {
        val openai = AdministradoresIa.parsearModelos58(
            """{"data":[{"id":"claude-sonnet-4-5"},{"id":"claude-haiku-4-5"}]}""",
            "Anthropic", "APIs IA", "REMOTO", 1L)
        assertEquals(2, openai.size)
        assertEquals("Sonnet", AdministradoresIa.familiaDe(openai[1].id))
        val gemini = AdministradoresIa.parsearModelos58(
            """{"models":[{"name":"models/gemini-2.5-flash","displayName":"Flash"}]}""",
            "Google Gemini", "APIs IA", "REMOTO", 1L)
        assertEquals("gemini-2.5-flash", gemini[0].id)
        assertEquals("Flash", gemini[0].nombre)
        assertTrue(AdministradoresIa.parsearModelos58("{}", "X", "Y", "REMOTO")
            .isEmpty())
        assertTrue(AdministradoresIa.parsearModelos58("no-json", "X", "Y", "REMOTO")
            .isEmpty())
    }

    @Test fun detectarRepositorioExterno() {
        // Fase 62: el enlace GitHub de FreeLLMAPI se conecta al
        // servidor de su app en el telefono, no queda 0 modelos.
        val github = AdministradoresIa.detectarRepositorio58(
            "https://github.com/tashfeenahmed/freellmapi")
        assertEquals("FREELLMAPI", github?.tipo)
        assertEquals(InstalacionFreellmapiCore.URL_FREELLMAPI_LOCAL, github?.urlBase)
        val servidor = AdministradoresIa.detectarRepositorio58(
            "https://mi-servidor.example.com/v1")
        assertEquals("COMPATIBLE CON OPENAI", servidor?.tipo)
        assertEquals("https://mi-servidor.example.com", servidor?.urlBase)
        assertEquals(null, AdministradoresIa.detectarRepositorio58(""))
        assertEquals(null, AdministradoresIa.detectarRepositorio58("sinpunto"))
    }

    @Test fun parsearCatalogoHuggingFace() {
        val modelos = AdministradoresIa.parsearHf58(
            """[{"id":"Qwen/Qwen2.5-1.5B-Instruct-GGUF","author":"Qwen",
            "downloads":1234,"cardData":{"license":"apache-2.0"},
            "siblings":[{"rfilename":"qwen2.5-1.5b-q4_k_m.gguf"},
            {"rfilename":"README.md"}]}]""")
        assertEquals(1, modelos.size)
        assertEquals("apache-2.0", modelos[0].licencia)
        assertEquals(listOf("qwen2.5-1.5b-q4_k_m.gguf"),
            modelos[0].archivosGguf)
        assertFalse(modelos[0].gated)
    }

    @Test fun cabecerasAuthPorProveedor() {
        val anthropic = AdministradoresIa.proveedoresApi.first { it.id == "anthropic" }
        assertEquals("clave-prueba",
            AdministradoresIa.cabecerasAuth(anthropic, "clave-prueba")["x-api-key"])
        val openai = AdministradoresIa.proveedoresApi.first { it.id == "openai" }
        assertEquals("Bearer clave-prueba",
            AdministradoresIa.cabecerasAuth(openai, "clave-prueba")["Authorization"])
    }
}
