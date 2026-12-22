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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase25Test {
    @Test
    fun espec25MapeaCadaSubpantallaASuReferencia() {
        assertEquals(23, ESPEC25.size)
        assertEquals(
            "fase02-detalle-alerta.webp", espec25("DETALLE_ALERTA").referencia
        )
        assertEquals("fase02-reglas.webp", espec25("REGLAS").referencia)
        assertEquals(
            "fase02-seguimiento.webp", espec25("SEGUIMIENTO").referencia
        )
        assertEquals(
            "fase03-contradicciones.webp",
            espec25("CONTRADICCIONES").referencia
        )
        assertEquals(
            "fase04-matriz-correlaciones.webp", espec25("MATRIZ").referencia
        )
        assertEquals(
            "fase06-clave-limite-gasto.webp",
            espec25("CLAVE_GASTO").referencia
        )
        assertEquals("fase07-backend.webp", espec25("BACKEND").referencia)
        assertEquals(
            "fase09-calibracion-confianza.webp",
            espec25("CALIBRACION").referencia
        )
        assertEquals(
            "fase10-actualizacion-repositorio.webp",
            espec25("ACTUALIZACION").referencia
        )
        // Claves únicas y títulos no vacíos.
        assertEquals(ESPEC25.size, ESPEC25.map { it.clave }.toSet().size)
        assertTrue(ESPEC25.all { it.titulo.isNotBlank() })
    }

    @Test
    fun espec25DesconocidaNoInventaReferencia() {
        val espec = espec25("NO_EXISTE")
        assertEquals("NO_EXISTE", espec.titulo)
        assertTrue(espec.referencia.contains("sin referencia"))
    }

    @Test
    fun conteos25SinDenominadorNoInventan() {
        assertEquals(0f, fraccion25(3, 0))
        assertEquals(0.5f, fraccion25(1, 2))
        assertEquals(1f, fraccion25(5, 2))
        assertNull(pct25(1, 0))
        assertEquals(25, pct25(1, 4))
        assertEquals(100, pct25(9, 4))
    }

    @Test
    fun salud25PonderaEstadosReales() {
        assertNull(salud25(emptyList()))
        assertEquals(100, salud25(listOf("OPERATIVA", "OPERATIVA")))
        assertEquals(0, salud25(listOf("CON ERRORES", "SIN COMPROBAR")))
        // (100 + 55) / 2 = 77 (entero, sin redondear al alza).
        assertEquals(77, salud25(listOf("OPERATIVA", "DEGRADADA")))
    }
}
