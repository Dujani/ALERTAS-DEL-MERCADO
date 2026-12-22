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

class Fase63Test {
    @Test fun rotacionCadaDiezSegundos() {
        assertEquals(10_000L, MayusculasCore.rotacionTarjetasMs)
    }
    @Test fun mayusculasSinExcepcion() {
        assertEquals("LA MÁS FUERTE AHORA · FUERZA MUY ALTA",
            MayusculasCore.mayusculas63("La más fuerte ahora · fuerza muy alta"))
        assertEquals("BTC · PRECIO SUPERA $ 45,913 USD",
            MayusculasCore.mayusculas63("BTC · Precio supera $ 45,913 USD"))
    }
    @Test fun hbarMarcaOficialVectorial() {
        val marca = marcaOficial50("HBAR")
        assertEquals(TipoMarca50.HEDERA, marca.tipo)
        assertTrue(marca.oficial)
    }
    @Test fun decimalesEntradaObjetivoStop() {
        assertEquals(0, MayusculasCore.decimales63(45300.0))
        assertEquals(2, MayusculasCore.decimales63(57.70))
        assertEquals(4, MayusculasCore.decimales63(0.0412))
        assertEquals(6, MayusculasCore.decimales63(0.000123))
    }
    @Test fun puntosFase63() {
        assertEquals(8, MayusculasCore.puntos.size)
    }
}
