package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase43Test {
    @Test fun inventario48() {
        assertEquals(57, Fase43Core.pantallas.size)
        assertEquals((1..57).map { "%03d".format(it) },
            Fase43Core.pantallas.map { it.numero })
        assertTrue(Fase43Core.pantallas.all {
            it.titulo.isNotBlank() && it.cta.isNotBlank() && it.bloques.isNotEmpty()
        })
    }
    @Test fun navegacionDeLasImagenes() {
        assertTrue(Fase43Core.pantallas.all {
            it.nav in listOf("Inicio", "Radar", "Mercados", "Mercado", "Señales", "Alertas", "Ajustes")
        })
        assertEquals("Inicio", Fase43Core.porNumero("001").nav)
        assertEquals("Radar", Fase43Core.porNumero("002").nav)
        assertEquals("Mercados", Fase43Core.porNumero("003").nav)
        assertEquals("Señales", Fase43Core.porNumero("005").nav)
        assertEquals("Ajustes", Fase43Core.porNumero("038").nav)
    }
    @Test fun destinoInicial() {
        assertEquals("001", Fase43Core.numeroInicial(Seccion.INICIO, false, false, false, false))
        assertEquals("013", Fase43Core.numeroInicial(Seccion.INICIO, true, false, false, false))
        assertEquals("043", Fase43Core.numeroInicial(Seccion.INICIO, false, true, false, false))
        assertEquals("004", Fase43Core.numeroInicial(Seccion.INICIO, false, false, false, true))
    }
    @Test fun salioEntro() {
        assertTrue(Fase43Core.salio.any { it.contains("cuerpo anterior") })
        assertTrue(Fase43Core.entro.any { it.contains("desde cero") })
    }
}
