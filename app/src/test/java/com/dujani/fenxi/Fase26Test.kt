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
