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
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase67Test {
    @Test fun botonesMercadosEnColumnasDeCuatro() {
        assertEquals(4, EtiquetadoNoticiasCore.columnasMercados67)
        val filas = NoticiasUniversalesCore.mercados
            .chunked(EtiquetadoNoticiasCore.columnasMercados67)
        assertTrue(filas.all { it.size <= 4 })
        assertEquals(NoticiasUniversalesCore.mercados.size,
            filas.sumOf { it.size })
    }

    @Test fun etiquetasNoticiaMismoTamano() {
        assertEquals(12, EtiquetadoNoticiasCore.tamanoEtiquetaNoticia67)
    }

    @Test fun barrasTamanoEscalanDeVerdad() {
        assertEquals(1.0f, EtiquetadoNoticiasCore.escalaFuente67(50), 0.001f)
        assertEquals(0.6f, EtiquetadoNoticiasCore.escalaFuente67(0), 0.001f)
        assertEquals(1.4f, EtiquetadoNoticiasCore.escalaFuente67(100), 0.001f)
        // Principal (16 sp) con barra 100 crece; descripcion
        // (11 sp) con barra 0 se reduce, sin mezclarse.
        assertEquals(22.4f,
            EtiquetadoNoticiasCore.tamanoEscalado67(16f, 100, 0), 0.01f)
        assertEquals(6.6f,
            EtiquetadoNoticiasCore.tamanoEscalado67(11f, 100, 0), 0.01f)
        assertTrue(EtiquetadoNoticiasCore.esPrincipal67(14f))
        assertTrue(!EtiquetadoNoticiasCore.esPrincipal67(13f))
    }

    @Test fun catalogoCienFuentesSinRepetir() {
        assertEquals(100, EtiquetadoNoticiasCore.catalogoFuentes67.size)
        assertEquals(100,
            EtiquetadoNoticiasCore.catalogoFuentes67.distinct().size)
        assertTrue(EtiquetadoNoticiasCore.catalogoFuentes67
            .containsAll(RadarAjustesCore.catalogo))
    }
}
