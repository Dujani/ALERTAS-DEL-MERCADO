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
