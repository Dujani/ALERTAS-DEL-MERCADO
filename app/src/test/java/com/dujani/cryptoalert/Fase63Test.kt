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
