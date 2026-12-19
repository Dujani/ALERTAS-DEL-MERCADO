package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase26Test {
    @Test
    fun ordenCuerpo26CubreLas23Subpantallas() {
        assertEquals(23, ESPEC25.size)
        for (espec in ESPEC25) {
            val orden = ordenCuerpo26(espec.clave)
            assertTrue(espec.clave, orden.isNotEmpty())
            assertEquals(espec.clave, orden.size, orden.toSet().size)
        }
    }

    @Test
    fun ordenCuerpo26SigueLaLamina() {
        assertEquals("Puntuación", ordenCuerpo26("DETALLE_ALERTA").first())
        assertEquals("Matriz", ordenCuerpo26("MATRIZ").first())
        assertEquals("Clave", ordenCuerpo26("CLAVE_GASTO").first())
        assertEquals("Servidor", ordenCuerpo26("BACKEND").first())
        assertEquals("Precio", ordenCuerpo26("DETALLE_ACTIVO").first())
    }

    @Test
    fun ordenCuerpo26DesconocidaNoInventa() {
        assertEquals(listOf("Resumen", "Detalle"), ordenCuerpo26("NO_EXISTE"))
    }
}
