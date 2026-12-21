package com.dujani.cryptoalert

import org.junit.Assert.*
import org.junit.Test

class Fase54Test {
    @Test fun radar30PorCientoMenos() {
        assertEquals(0.70f, Fase54Core.escalaRadar, 0.001f)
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
}
