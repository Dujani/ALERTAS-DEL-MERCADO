// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Fase83Test {
    @Test fun vwapIndiceUsaFuturoConVolumen() {
        val dxy = ACTIVOS.first { it.id == "usd" }
        assertEquals("DX=F", simboloFuturoVwap83(dxy))
        assertEquals("ÍNDICE SIN VOLUMEN PROPIO",
            textoSinVolumen83(dxy))
        val sp = ACTIVOS.first { it.id == "sp500" }
        assertEquals("ES=F", simboloFuturoVwap83(sp))
        val btc = ACTIVOS.first { it.id == "btc" }
        assertNull(simboloFuturoVwap83(btc))
        assertEquals("SIN VOLUMEN EN LA FUENTE",
            textoSinVolumen83(btc))
        val mxn = ACTIVOS.first { it.id == "mxn" }
        assertEquals("DIVISA SIN VOLUMEN PROPIO",
            textoSinVolumen83(mxn))
    }
}
