// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase71Test {

    @Test fun detectorReconoceCadaTecnologia() {
        val hf = UniversalAIManager.detectar71(
            "https://huggingface.co/Qwen/Qwen3-8B-GGUF")
        assertEquals(UniversalAIManager.Tecnologia71.HUGGING_FACE,
            hf?.tecnologia)
        assertTrue(hf!!.instalableEnApp)

        val ollama = UniversalAIManager.detectar71("http://127.0.0.1:11434")
        assertEquals(UniversalAIManager.Tecnologia71.OLLAMA,
            ollama?.tecnologia)

        val openai = UniversalAIManager.detectar71(
            "https://api.example.com/v1")
        assertEquals(UniversalAIManager.Tecnologia71.OPENAI_COMPATIBLE,
            openai?.tecnologia)

        val gguf = UniversalAIManager.detectar71(
            "https://example.com/modelos/qwen-q4_k_m.gguf")
        assertEquals(UniversalAIManager.Tecnologia71.LLAMA_CPP,
            gguf?.tecnologia)
        assertTrue(gguf!!.motivo.contains("PRÓXIMAMENTE"))

        val onnx = UniversalAIManager.detectar71(
            "https://example.com/modelo.onnx")
        assertEquals(UniversalAIManager.Tecnologia71.ONNX_RUNTIME,
            onnx?.tecnologia)

        val pte = UniversalAIManager.detectar71(
            "https://example.com/modelo.pte")
        assertEquals(UniversalAIManager.Tecnologia71.EXECUTORCH,
            pte?.tecnologia)
    }

    @Test fun githubEsCodigoNoMotorEjecutable() {
        val d = UniversalAIManager.detectar71(
            "https://github.com/ggml-org/llama.cpp")
        assertEquals(UniversalAIManager.Tecnologia71.LLAMA_CPP,
            d?.tecnologia)
        assertFalse(d!!.instalableEnApp)
        assertTrue(d.motivo.contains("NO SE EJECUTAN"))

        val generico = UniversalAIManager.detectar71(
            "https://github.com/alguien/proyecto")
        assertEquals(UniversalAIManager.Tecnologia71.GITHUB_CODIGO,
            generico?.tecnologia)
        assertFalse(generico!!.instalableEnApp)
    }

    @Test fun freellmapiSeDetectaComoServidorLocal() {
        val d = UniversalAIManager.detectar71(
            "https://github.com/tashfeenahmed/freellmapi")
        assertEquals(UniversalAIManager.Tecnologia71.FREELLMAPI,
            d?.tecnologia)
        assertTrue(d!!.instalableEnApp)
    }

    @Test fun urlInvalidaNoSeClasifica() {
        assertNull(UniversalAIManager.detectar71(""))
        assertNull(UniversalAIManager.detectar71("sinpunto"))
        val desconocida = UniversalAIManager.detectar71(
            "https://example.com/algo")
        assertEquals(UniversalAIManager.Tecnologia71.DESCONOCIDA,
            desconocida?.tecnologia)
        assertFalse(desconocida!!.instalableEnApp)
    }

    @Test fun adaptadoresConCapacidadesReales() {
        val tecnologias = UniversalAIManager.adaptadores
            .map { it.tecnologia }.toSet()
        assertTrue(UniversalAIManager.Tecnologia71.FREELLMAPI in tecnologias)
        assertTrue(UniversalAIManager.Tecnologia71.OLLAMA in tecnologias)
        assertTrue(UniversalAIManager.Tecnologia71.LLAMA_CPP in tecnologias)
        assertTrue(UniversalAIManager.Tecnologia71.EXECUTORCH in tecnologias)
        assertTrue(UniversalAIManager.Tecnologia71.MLC_LLM in tecnologias)
        assertTrue(UniversalAIManager.Tecnologia71.ONNX_RUNTIME in tecnologias)
        // Los runtimes nativos no integrados declaran el motivo,
        // nunca se marcan operativos sin binario en la APK.
        UniversalAIManager.adaptadores.filter { !it.runtimeEnApk }
            .forEach { assertTrue(it.motivoProximamente.isNotBlank()) }
        UniversalAIManager.adaptadores.filter { it.runtimeEnApk }
            .forEach { assertTrue("INFERENCIA" in it.capacidades ||
                "INSTALAR MODELO" in it.capacidades) }
    }

    @Test fun nombreSeguroContraPathTraversal() {
        assertEquals("modelo.gguf",
            UniversalAIManager.nombreSeguro71("../../modelo.gguf"))
        assertEquals("modelo.gguf",
            UniversalAIManager.nombreSeguro71("..\\..\\modelo.gguf"))
        assertEquals("archivo",
            UniversalAIManager.nombreSeguro71("../"))
        assertFalse(UniversalAIManager.nombreSeguro71("a/b/c.onnx")
            .contains("/"))
    }

    @Test fun estadosDeLaEspecificacionExisten() {
        val etiquetas = UniversalAIManager.Estado71.values()
            .map { it.etiqueta }.toSet()
        listOf("SIN INSTALAR", "REPOSITORIO AGREGADO", "VERIFICANDO",
            "COMPATIBLE", "COMPATIBILIDAD PARCIAL", "NO COMPATIBLE",
            "DESCARGANDO", "INSTALANDO RUNTIME", "DESCARGANDO MODELO",
            "INSTALANDO MODELO", "MODELO INSTALADO", "CARGANDO",
            "EN EJECUCION", "EN PAUSA", "DETENIDO", "ERROR")
            .forEach { assertTrue(it in etiquetas) }
        assertNotNull(UniversalAIManager.adaptadorDe(
            UniversalAIManager.Tecnologia71.HUGGING_FACE))
    }
}
