package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase63Test {
    @Test fun rotacionCadaDiezSegundos() {
        assertEquals(10_000L, Fase63Core.rotacionTarjetasMs)
    }
    @Test fun mayusculasSinExcepcion() {
        assertEquals("LA MÁS FUERTE AHORA · FUERZA MUY ALTA",
            Fase63Core.mayusculas63("La más fuerte ahora · fuerza muy alta"))
        assertEquals("BTC · PRECIO SUPERA $ 45,913 USD",
            Fase63Core.mayusculas63("BTC · Precio supera $ 45,913 USD"))
    }
    @Test fun hbarMarcaOficialVectorial() {
        val marca = marcaOficial50("HBAR")
        assertEquals(TipoMarca50.HEDERA, marca.tipo)
        assertTrue(marca.oficial)
    }
    @Test fun puntosFase63() {
        assertEquals(8, Fase63Core.puntos.size)
    }
}
