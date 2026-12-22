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
