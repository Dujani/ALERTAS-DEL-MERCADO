package com.dujani.cryptoalert

import org.junit.Assert.*
import org.junit.Test

class Fase54Test {
    @Test fun radar30PorCientoMenos() {
        assertEquals(1.0f, Fase54Core.escalaRadar, 0.001f)
        assertEquals(5000, Fase54Core.rotacionRadarMs)
        assertEquals(259, Fase54Core.altoRadarDp)
        assertEquals(370 * 70 / 100, Fase54Core.altoRadarDp)
        assertEquals(231, Fase54Core.altoRadarMinDp)
    }

    @Test fun ajustesSeAplicanConLimites() {
        assertEquals(1, Fase54Core.intervalo54(0))
        assertEquals(60, Fase54Core.intervalo54(999))
        assertEquals(5, Fase54Core.intervalo54(5))
        assertEquals(1.5, Fase54Core.sensibilidad54(0.5), 0.001)
        assertEquals(4.0, Fase54Core.sensibilidad54(9.0), 0.001)
        assertEquals(0, Fase54Core.contorno54(-5))
        assertEquals(100, Fase54Core.ancho54(500))
        // Contorno y ancho mueven de verdad borde y escala.
        assertTrue(Fase48Core.bordeDp(100).value >
            Fase48Core.bordeDp(0).value)
        assertTrue(Fase48Core.escalaControles(100) >
            Fase48Core.escalaControles(0))
    }

    @Test fun fuentesDescargarSubirZip() {
        assertTrue(Fase54Core.catalogo.isNotEmpty())
        assertEquals("https://fonts.googleapis.com/css?family=Exo+2",
            Fase54Core.urlCss54("Exo 2"))
        val css = "@font-face{src:url(https://fonts.gstatic.com/x.ttf)}"
        assertEquals("https://fonts.gstatic.com/x.ttf",
            Fase54Core.urlFuente54(css))
        assertTrue(Fase54Core.esFuente54("a/b/Fuente.TTF"))
        assertTrue(Fase54Core.esFuente54("fuente.otf"))
        assertFalse(Fase54Core.esFuente54("fuente.zip"))
        assertTrue(Fase54Core.esZip54("fuentes.zip", byteArrayOf(1, 2)))
        assertTrue(Fase54Core.esZip54("sin-ext",
            byteArrayOf('P'.code.toByte(), 'K'.code.toByte(), 3)))
        assertTrue(Fase54Core.cabeceraFuente54(
            byteArrayOf(0, 1, 0, 0, 9)))
        assertTrue(Fase54Core.cabeceraFuente54(
            "OTTOxxxx".toByteArray()))
        assertFalse(Fase54Core.cabeceraFuente54(
            "PKxx".toByteArray()))
        assertEquals("Mi_Fuente.ttf",
            Fase54Core.nombreSeguro54("../../Mi Fuente.ttf"))
        assertEquals("fonts/Regular.ttf", Fase54Core.elegirEnZip54(
            listOf("fonts/Bold.ttf" to 900, "fonts/Regular.ttf" to 100,
                "leeme.txt" to 9999)))
        assertNull(Fase54Core.elegirEnZip54(listOf("a.txt" to 10)))
    }
    @Test fun diezMercadosCompletosYApartados() {
        assertEquals(10, Mercados54.lista.size)
        assertEquals(listOf("CRIPTO","ACCIONES","FOREX","MATERIAS PRIMAS",
            "INDICES","BONOS","ETF","DERIVADOS","REITS","MERCADO MONETARIO"),
            Mercados54.lista.map { it.titulo })
        assertTrue(Mercados54.lista.all { it.activos.size >= 8 })
        assertTrue(Mercados54.todos.all { it.claveFuente.isNotBlank() })
        val numeros = Fase46Core.apartados.flatMap { it.funciones }
            .map { it.numero }
        listOf("050","051","052","053","054","055","056","057")
            .forEach { assertTrue(it, it in numeros) }
        val pos = Posicion54("SPY", 2.0, 100.0)
        assertEquals(240.0, Portafolio54.valor(pos, 120.0)!!, 0.001)
        assertEquals(40.0, Portafolio54.pnl(pos, 120.0)!!, 0.001)
    }
    @Test fun iconosOficialesTodosMercados() {
        // Prioritarios sin excepcion.
        assertTrue(marcaOficial50("NVDA").oficial)
        assertEquals(TipoMarca50.NVIDIA, marcaOficial50("NVIDIA").tipo)
        assertEquals(TipoMarca50.SP500, marcaOficial50("S&P 500").tipo)
        assertEquals(TipoMarca50.SP500, marcaOficial50("S&P500").tipo)
        assertTrue(marcaOficial50("HBAR").oficial)
        assertEquals(TipoMarca50.HEDERA, marcaOficial50("Hedera").tipo)
        Mercados54.todos.forEach { def ->
            assertTrue(def.simbolo, marcaOficial50(def.simbolo).oficial)
        }
    }
    @Test fun solMismaFuenteQueBtcYSecciones() {
        val sol = ACTIVOS.first { it.simbolo == "SOL" }
        val btc = ACTIVOS.first { it.simbolo == "BTC" }
        assertEquals(btc.fuente, sol.fuente)
        assertEquals("SOLUSD", sol.claveFuente)
        val visibles = Fase46Core.apartados
            .filter { it.numero !in setOf("001", "006", "038") }
        assertEquals(5, visibles.size)
        // Funciones no eliminadas: siguen en el catalogo.
        assertTrue(Fase46Core.apartados.any { it.numero == "001" })
        assertTrue(Fase46Core.apartados.any { it.numero == "006" })
        assertTrue(Fase46Core.apartados.any { it.numero == "038" })
    }
}
