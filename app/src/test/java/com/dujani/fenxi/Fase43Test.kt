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

class Fase43Test {
    @Test fun inventario48() {
        assertEquals(57, InventarioPantallasCore.pantallas.size)
        assertEquals((1..57).map { "%03d".format(it) },
            InventarioPantallasCore.pantallas.map { it.numero })
        assertTrue(InventarioPantallasCore.pantallas.all {
            it.titulo.isNotBlank() && it.cta.isNotBlank() && it.bloques.isNotEmpty()
        })
    }
    @Test fun navegacionDeLasImagenes() {
        assertTrue(InventarioPantallasCore.pantallas.all {
            it.nav in listOf("Inicio", "Radar", "Mercados", "Mercado", "Señales", "Alertas", "Ajustes")
        })
        assertEquals("Inicio", InventarioPantallasCore.porNumero("001").nav)
        assertEquals("Radar", InventarioPantallasCore.porNumero("002").nav)
        assertEquals("Mercados", InventarioPantallasCore.porNumero("003").nav)
        assertEquals("Señales", InventarioPantallasCore.porNumero("005").nav)
        assertEquals("Ajustes", InventarioPantallasCore.porNumero("038").nav)
    }
    @Test fun destinoInicial() {
        assertEquals("001", InventarioPantallasCore.numeroInicial(Seccion.INICIO, false, false, false, false))
        assertEquals("013", InventarioPantallasCore.numeroInicial(Seccion.INICIO, true, false, false, false))
        assertEquals("043", InventarioPantallasCore.numeroInicial(Seccion.INICIO, false, true, false, false))
        assertEquals("004", InventarioPantallasCore.numeroInicial(Seccion.INICIO, false, false, false, true))
    }
    @Test fun salioEntro() {
        assertTrue(InventarioPantallasCore.salio.any { it.contains("cuerpo anterior") })
        assertTrue(InventarioPantallasCore.entro.any { it.contains("desde cero") })
    }
}
