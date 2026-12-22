// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase82Test {
    @Test fun motoresLocalesIntegrados() {
        val porTec = UniversalAIManager.adaptadores
            .associateBy { it.tecnologia }
        assertTrue(porTec[UniversalAIManager.Tecnologia71
            .LLAMA_CPP]!!.runtimeEnApk)
        assertTrue(porTec[UniversalAIManager.Tecnologia71
            .ONNX_RUNTIME]!!.runtimeEnApk)
        assertTrue(porTec[UniversalAIManager.Tecnologia71
            .EXECUTORCH]!!.runtimeEnApk)
        // MLC sigue honesto: sin runtime oficial, motivo exacto.
        val mlc = porTec[UniversalAIManager.Tecnologia71.MLC_LLM]!!
        assertFalse(mlc.runtimeEnApk)
        assertTrue(mlc.motivoProximamente.contains("TVM/NDK/RUST"))
    }

    @Test fun formatoYRuntime() {
        assertEquals("GGUF", Motores82.formatoDe("qwen-q4.gguf"))
        assertEquals("LLAMA.CPP", Motores82.runtimePara("GGUF"))
        assertEquals("ONNX RUNTIME", Motores82.runtimePara("ONNX"))
        assertEquals("EXECUTORCH", Motores82.runtimePara("PTE"))
        assertEquals("", Motores82.runtimePara("SAFETENSORS"))
    }

    @Test fun eligeModeloMasLigeroCompatible() {
        val elegido = Conexion82.elegirMasLigero82(listOf(
            "grande.gguf" to 4_000_000_000L,
            "README.md" to 100L,
            "chico.onnx" to 50_000_000L,
            "medio.pte" to 500_000_000L))
        assertEquals("chico.onnx", elegido?.first)
        assertNull(Conexion82.elegirMasLigero82(
            listOf("install.sh" to 1000L, "uai.py" to 2000L)))
    }

    @Test fun compartirFullHd() {
        // Ancho menor que 1080 se escala hasta Full HD.
        assertEquals(1080f / 720f,
            Compartir82Core.escalaFullHd82(720, 1600), 0.001f)
        // Ya Full HD o mayor: sin reducir resolucion.
        assertEquals(1f, Compartir82Core.escalaFullHd82(1080, 2400),
            0.001f)
        assertEquals(1f, Compartir82Core.escalaFullHd82(1440, 3200),
            0.001f)
    }

    @Test fun vwapConVolumenRealKrakenYahoo() {
        // Kraken OHLC: indice 6 = volumen real por vela.
        val kraken = parseKrakenVelas(
            """{"result":{"XXBTZUSD":[[1700000000,"100","110","90","105","104","2.5",10],[1700003600,"105","115","95","110","109","7.5",20]],"last":1700003600}}""")
        assertEquals(2, kraken.size)
        assertEquals(2.5, kraken[0].volumen, 0.001)
        val vwap = vwap82(kraken)!!
        // tipico1=101.667*2.5 + tipico2=106.667*7.5 / 10
        assertEquals(105.4167, vwap, 0.001)
        // Yahoo chart volume.
        val yahoo = parseYahooVelas(
            """{"chart":{"result":[{"timestamp":[1700000000],"indicators":{"quote":[{"open":[100.0],"high":[110.0],"low":[90.0],"close":[105.0],"volume":[12345]}]}}]}}""")
        assertEquals(12345.0, yahoo[0].volumen, 0.001)
        // Sin volumen: null honesto, no inventado.
        assertNull(vwap82(listOf(Vela(0L, 1.0, 2.0, 1.0, 1.5))))
    }

    @Test fun archivoModeloDirecto() {
        assertTrue(Conexion82.esArchivoModelo82(
            "https://example.com/m/modelo.gguf"))
        assertTrue(Conexion82.esArchivoModelo82(
            "https://example.com/modelo.PTE"))
        assertFalse(Conexion82.esArchivoModelo82(
            "https://github.com/51bodila/all-uncensored-ai"))
    }
}
