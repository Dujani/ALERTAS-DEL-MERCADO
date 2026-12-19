package com.dujani.cryptoalert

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
