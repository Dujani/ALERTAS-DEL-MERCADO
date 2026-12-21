// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase67Test {
    @Test fun botonesMercadosEnColumnasDeCuatro() {
        assertEquals(4, Fase67Core.columnasMercados67)
        val filas = Fase65Core.mercados
            .chunked(Fase67Core.columnasMercados67)
        assertTrue(filas.all { it.size <= 4 })
        assertEquals(Fase65Core.mercados.size,
            filas.sumOf { it.size })
    }

    @Test fun etiquetasNoticiaMismoTamano() {
        assertEquals(12, Fase67Core.tamanoEtiquetaNoticia67)
    }

    @Test fun barrasTamanoEscalanDeVerdad() {
        assertEquals(1.0f, Fase67Core.escalaFuente67(50), 0.001f)
        assertEquals(0.6f, Fase67Core.escalaFuente67(0), 0.001f)
        assertEquals(1.4f, Fase67Core.escalaFuente67(100), 0.001f)
        // Principal (16 sp) con barra 100 crece; descripcion
        // (11 sp) con barra 0 se reduce, sin mezclarse.
        assertEquals(22.4f,
            Fase67Core.tamanoEscalado67(16f, 100, 0), 0.01f)
        assertEquals(6.6f,
            Fase67Core.tamanoEscalado67(11f, 100, 0), 0.01f)
        assertTrue(Fase67Core.esPrincipal67(14f))
        assertTrue(!Fase67Core.esPrincipal67(13f))
    }

    @Test fun catalogoCienFuentesSinRepetir() {
        assertEquals(100, Fase67Core.catalogoFuentes67.size)
        assertEquals(100,
            Fase67Core.catalogoFuentes67.distinct().size)
        assertTrue(Fase67Core.catalogoFuentes67
            .containsAll(Fase54Core.catalogo))
    }
}
