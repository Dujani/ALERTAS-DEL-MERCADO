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
        assertTrue(gguf!!.motivo.contains("LLAMA.CPP LO EJECUTA"))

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

    @Test fun radarRebotaSinDetenerseYMasLento() {
        assertEquals(0.7f, Fase71Extra.factorVelocidadRadar71)
        assertEquals(10_000L, Fase71Extra.rotacionIconosRadarMs71)
        for (semilla in 1..24) {
            var anterior = Fase71Extra.rebote71(semilla, 0f)
            var cambiosDireccion = 0
            var signoAnterior = 0
            var t = 0f
            while (t < 60f) {
                t += 0.25f
                val p = Fase71Extra.rebote71(semilla, t)
                assertTrue(kotlin.math.abs(p.first) <= 0.92f)
                assertTrue(kotlin.math.abs(p.second) <= 0.92f)
                val dx = p.first - anterior.first
                val signo = when { dx > 0.001f -> 1
                    dx < -0.001f -> -1; else -> 0 }
                if (signo != 0 && signoAnterior != 0 &&
                    signo != signoAnterior) cambiosDireccion++
                if (signo != 0) signoAnterior = signo
                anterior = p
            }
            // Rebota: cambia de direccion varias veces y nunca
            // se queda quieto en un extremo.
            assertTrue(cambiosDireccion >= 2)
        }
    }

    @Test fun catalogo500FuentesSinDuplicados() {
        val json = (1..600).joinToString(",") {
            "{\"family\":\"Fuente $it\"}" }
        val lista = Fase71Extra.catalogo500_71(json)
        assertEquals(500, lista.size)
        assertEquals(500, lista.distinct().size)
        assertEquals(Fase67Core.catalogoFuentes67.first(),
            lista.first())
    }

    @Test fun selectorTodosLosMercados71() {
        val universo = Fase71SelectorCore.universo71()
        assertTrue(universo.size > 50)
        assertEquals(universo.size,
            universo.distinctBy { it.second.id }.size)
        // Todos los mercados de la lista estan representados.
        val mercados = universo.map { it.first }.toSet()
        Mercados54.lista.forEach { assertTrue(it.titulo in mercados) }
        val btc = Fase71SelectorCore.filtrar71(universo, "", "BTC")
        assertTrue(btc.any { it.second.simbolo == "BTC" })
        val cripto = Fase71SelectorCore.filtrar71(
            universo, Mercados54.lista.first().titulo, "")
        assertTrue(cripto.isNotEmpty())
        assertTrue(cripto.all {
            it.first == Mercados54.lista.first().titulo })
    }
}
