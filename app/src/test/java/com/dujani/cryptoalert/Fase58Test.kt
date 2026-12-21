package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase58Test {
    @Test fun proveedoresApisIaReconocidos() {
        val ids = Fase58Ia.proveedoresApi.map { it.id }
        listOf("openai", "gemini", "anthropic", "deepseek", "groq",
            "mistral", "xai", "cohere", "together", "fireworks",
            "huggingface-inference").forEach {
            assertTrue("falta $it", it in ids)
        }
        // Conexion unica por proveedor, sin duplicar credenciales.
        assertEquals(ids.size, ids.distinct().size)
        Fase58Ia.proveedoresApi.forEach {
            assertTrue(it.base.startsWith("https://"))
            assertTrue(it.rutaModelos.contains("models"))
        }
    }

    @Test fun iaGratuitaSinHuggingFaceNiClaves() {
        assertFalse(Fase58Ia.proveedoresGratuitos.any {
            it.nombre.contains("Hugging", true) })
        assertTrue(Fase58Ia.proveedoresGratuitos.isNotEmpty())
        Fase58Ia.proveedoresGratuitos.forEach {
            assertTrue(it.urlOficial.startsWith("https://"))
            assertTrue(it.causa.isNotBlank())
        }
    }

    @Test fun parsearModelosRealesSinInventar() {
        val openai = Fase58Ia.parsearModelos58(
            """{"data":[{"id":"claude-sonnet-4-5"},{"id":"claude-haiku-4-5"}]}""",
            "Anthropic", "APIs IA", "REMOTO", 1L)
        assertEquals(2, openai.size)
        assertEquals("Sonnet", Fase58Ia.familiaDe(openai[1].id))
        val gemini = Fase58Ia.parsearModelos58(
            """{"models":[{"name":"models/gemini-2.5-flash","displayName":"Flash"}]}""",
            "Google Gemini", "APIs IA", "REMOTO", 1L)
        assertEquals("gemini-2.5-flash", gemini[0].id)
        assertEquals("Flash", gemini[0].nombre)
        assertTrue(Fase58Ia.parsearModelos58("{}", "X", "Y", "REMOTO")
            .isEmpty())
        assertTrue(Fase58Ia.parsearModelos58("no-json", "X", "Y", "REMOTO")
            .isEmpty())
    }

    @Test fun detectarRepositorioExterno() {
        // Fase 62: el enlace GitHub de FreeLLMAPI se conecta al
        // servidor de su app en el telefono, no queda 0 modelos.
        val github = Fase58Ia.detectarRepositorio58(
            "https://github.com/tashfeenahmed/freellmapi")
        assertEquals("FREELLMAPI", github?.tipo)
        assertEquals(Fase62Core.URL_FREELLMAPI_LOCAL, github?.urlBase)
        val servidor = Fase58Ia.detectarRepositorio58(
            "https://mi-servidor.example.com/v1")
        assertEquals("COMPATIBLE CON OPENAI", servidor?.tipo)
        assertEquals("https://mi-servidor.example.com", servidor?.urlBase)
        assertEquals(null, Fase58Ia.detectarRepositorio58(""))
        assertEquals(null, Fase58Ia.detectarRepositorio58("sinpunto"))
    }

    @Test fun parsearCatalogoHuggingFace() {
        val modelos = Fase58Ia.parsearHf58(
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
        val anthropic = Fase58Ia.proveedoresApi.first { it.id == "anthropic" }
        assertEquals("clave-prueba",
            Fase58Ia.cabecerasAuth(anthropic, "clave-prueba")["x-api-key"])
        val openai = Fase58Ia.proveedoresApi.first { it.id == "openai" }
        assertEquals("Bearer clave-prueba",
            Fase58Ia.cabecerasAuth(openai, "clave-prueba")["Authorization"])
    }
}
