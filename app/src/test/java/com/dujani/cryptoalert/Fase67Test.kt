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
