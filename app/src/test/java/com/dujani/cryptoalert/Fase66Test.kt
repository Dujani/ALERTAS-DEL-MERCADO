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

class Fase66Test {
    @Test fun rotacionCadaDiezSegundosCincoBotones() {
        assertEquals(10_000L, RadarBotonesCore.rotacionChipsMs)
        assertEquals(5, RadarBotonesCore.cantidadChips)
    }

    @Test fun enVivoReemplazaAlcance360() {
        assertEquals("● EN VIVO", RadarBotonesCore.textoPieRadar)
        assertTrue(!RadarBotonesCore.textoPieRadar.contains("ALCANCE"))
    }

    @Test fun ventanaCincoSinRepetirYciclica() {
        val pool = (1..13).map { "A$it" }
        val v0 = RadarBotonesCore.ventana(pool, 0)
        assertEquals(5, v0.size)
        assertEquals(5, v0.distinct().size)
        val v1 = RadarBotonesCore.ventana(pool, 5)
        assertTrue(v1.none { it in v0 })
        // Al final del pool la ventana sigue ciclica sin repetir.
        val v2 = RadarBotonesCore.ventana(pool, 10)
        assertEquals(5, v2.distinct().size)
    }

    @Test fun poolPequenoNoRepite() {
        assertEquals(listOf("BTC", "ETH"),
            RadarBotonesCore.ventana(listOf("BTC", "ETH"), 0))
        assertTrue(RadarBotonesCore.ventana(emptyList<String>(), 0).isEmpty())
    }

    @Test fun desplazamientoAvanzaYReiniciaAlAgotarse() {
        assertEquals(5, RadarBotonesCore.siguienteDesplazamiento(13, 0))
        assertEquals(10, RadarBotonesCore.siguienteDesplazamiento(13, 5))
        assertEquals(0, RadarBotonesCore.siguienteDesplazamiento(13, 10))
        assertEquals(0, RadarBotonesCore.siguienteDesplazamiento(5, 0))
    }
}
