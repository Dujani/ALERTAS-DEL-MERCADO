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
