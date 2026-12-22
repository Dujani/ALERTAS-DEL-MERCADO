// © 2026 Dujani. Todos los derechos reservados.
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase71Test {

    @Test fun detectorReconoceCadaTecnologia() {
        val hf = AdministradorUniversalIa.detectar71(
            "https://huggingface.co/Qwen/Qwen3-8B-GGUF")
        assertEquals(AdministradorUniversalIa.Tecnologia71.HUGGING_FACE,
            hf?.tecnologia)
        assertTrue(hf!!.instalableEnApp)

        val ollama = AdministradorUniversalIa.detectar71("http://127.0.0.1:11434")
        assertEquals(AdministradorUniversalIa.Tecnologia71.OLLAMA,
            ollama?.tecnologia)

        val openai = AdministradorUniversalIa.detectar71(
            "https://api.example.com/v1")
        assertEquals(AdministradorUniversalIa.Tecnologia71.OPENAI_COMPATIBLE,
            openai?.tecnologia)

        val gguf = AdministradorUniversalIa.detectar71(
            "https://example.com/modelos/qwen-q4_k_m.gguf")
        assertEquals(AdministradorUniversalIa.Tecnologia71.LLAMA_CPP,
            gguf?.tecnologia)
        assertTrue(gguf!!.motivo.contains("LLAMA.CPP LO EJECUTA"))

        val onnx = AdministradorUniversalIa.detectar71(
            "https://example.com/modelo.onnx")
        assertEquals(AdministradorUniversalIa.Tecnologia71.ONNX_RUNTIME,
            onnx?.tecnologia)

        val pte = AdministradorUniversalIa.detectar71(
            "https://example.com/modelo.pte")
        assertEquals(AdministradorUniversalIa.Tecnologia71.EXECUTORCH,
            pte?.tecnologia)
    }

    @Test fun githubEsCodigoNoMotorEjecutable() {
        val d = AdministradorUniversalIa.detectar71(
            "https://github.com/ggml-org/llama.cpp")
        assertEquals(AdministradorUniversalIa.Tecnologia71.LLAMA_CPP,
            d?.tecnologia)
        assertFalse(d!!.instalableEnApp)
        assertTrue(d.motivo.contains("NO SE EJECUTAN"))

        val generico = AdministradorUniversalIa.detectar71(
            "https://github.com/alguien/proyecto")
        assertEquals(AdministradorUniversalIa.Tecnologia71.GITHUB_CODIGO,
            generico?.tecnologia)
        assertFalse(generico!!.instalableEnApp)
    }

    @Test fun freellmapiSeDetectaComoServidorLocal() {
        val d = AdministradorUniversalIa.detectar71(
            "https://github.com/tashfeenahmed/freellmapi")
        assertEquals(AdministradorUniversalIa.Tecnologia71.FREELLMAPI,
            d?.tecnologia)
        assertTrue(d!!.instalableEnApp)
    }

    @Test fun urlInvalidaNoSeClasifica() {
        assertNull(AdministradorUniversalIa.detectar71(""))
        assertNull(AdministradorUniversalIa.detectar71("sinpunto"))
        val desconocida = AdministradorUniversalIa.detectar71(
            "https://example.com/algo")
        assertEquals(AdministradorUniversalIa.Tecnologia71.DESCONOCIDA,
            desconocida?.tecnologia)
        assertFalse(desconocida!!.instalableEnApp)
    }

    @Test fun adaptadoresConCapacidadesReales() {
        val tecnologias = AdministradorUniversalIa.adaptadores
            .map { it.tecnologia }.toSet()
        assertTrue(AdministradorUniversalIa.Tecnologia71.FREELLMAPI in tecnologias)
        assertTrue(AdministradorUniversalIa.Tecnologia71.OLLAMA in tecnologias)
        assertTrue(AdministradorUniversalIa.Tecnologia71.LLAMA_CPP in tecnologias)
        assertTrue(AdministradorUniversalIa.Tecnologia71.EXECUTORCH in tecnologias)
        assertTrue(AdministradorUniversalIa.Tecnologia71.MLC_LLM in tecnologias)
        assertTrue(AdministradorUniversalIa.Tecnologia71.ONNX_RUNTIME in tecnologias)
        // Los runtimes nativos no integrados declaran el motivo,
        // nunca se marcan operativos sin binario en la APK.
        AdministradorUniversalIa.adaptadores.filter { !it.runtimeEnApk }
            .forEach { assertTrue(it.motivoProximamente.isNotBlank()) }
        AdministradorUniversalIa.adaptadores.filter { it.runtimeEnApk }
            .forEach { assertTrue("INFERENCIA" in it.capacidades ||
                "INSTALAR MODELO" in it.capacidades) }
    }

    @Test fun nombreSeguroContraPathTraversal() {
        assertEquals("modelo.gguf",
            AdministradorUniversalIa.nombreSeguro71("../../modelo.gguf"))
        assertEquals("modelo.gguf",
            AdministradorUniversalIa.nombreSeguro71("..\\..\\modelo.gguf"))
        assertEquals("archivo",
            AdministradorUniversalIa.nombreSeguro71("../"))
        assertFalse(AdministradorUniversalIa.nombreSeguro71("a/b/c.onnx")
            .contains("/"))
    }

    @Test fun estadosDeLaEspecificacionExisten() {
        val etiquetas = AdministradorUniversalIa.Estado71.values()
            .map { it.etiqueta }.toSet()
        listOf("SIN INSTALAR", "REPOSITORIO AGREGADO", "VERIFICANDO",
            "COMPATIBLE", "COMPATIBILIDAD PARCIAL", "NO COMPATIBLE",
            "DESCARGANDO", "INSTALANDO RUNTIME", "DESCARGANDO MODELO",
            "INSTALANDO MODELO", "MODELO INSTALADO", "CARGANDO",
            "EN EJECUCION", "EN PAUSA", "DETENIDO", "ERROR")
            .forEach { assertTrue(it in etiquetas) }
        assertNotNull(AdministradorUniversalIa.adaptadorDe(
            AdministradorUniversalIa.Tecnologia71.HUGGING_FACE))
    }

    @Test fun radarRebotaSinDetenerseYMasLento() {
        assertEquals(0.7f, RepositoriosIaExtra.factorVelocidadRadar71)
        assertEquals(10_000L, RepositoriosIaExtra.rotacionIconosRadarMs71)
        for (semilla in 1..24) {
            var anterior = RepositoriosIaExtra.rebote71(semilla, 0f)
            var cambiosDireccion = 0
            var signoAnterior = 0
            var t = 0f
            while (t < 60f) {
                t += 0.25f
                val p = RepositoriosIaExtra.rebote71(semilla, t)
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
        val lista = RepositoriosIaExtra.catalogo500_71(json)
        assertEquals(500, lista.size)
        assertEquals(500, lista.distinct().size)
        assertEquals(EtiquetadoNoticiasCore.catalogoFuentes67.first(),
            lista.first())
    }

    @Test fun selectorTodosLosMercados71() {
        val universo = SelectorMercadoCore.universo71()
        assertTrue(universo.size > 50)
        assertEquals(universo.size,
            universo.distinctBy { it.second.id }.size)
        // Todos los mercados de la lista estan representados.
        val mercados = universo.map { it.first }.toSet()
        Mercados54.lista.forEach { assertTrue(it.titulo in mercados) }
        val btc = SelectorMercadoCore.filtrar71(universo, "", "BTC")
        assertTrue(btc.any { it.second.simbolo == "BTC" })
        val cripto = SelectorMercadoCore.filtrar71(
            universo, Mercados54.lista.first().titulo, "")
        assertTrue(cripto.isNotEmpty())
        assertTrue(cripto.all {
            it.first == Mercados54.lista.first().titulo })
    }
}
