package com.dujani.cryptoalert

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase59Test {
    @Test fun confirmacionMuestraLaAlerta() {
        val texto = Fase59Core.textoConfirmacion("BTC · Precio supera")
        assertTrue(texto.contains("BTC"))
        assertTrue(texto.contains("ELIMINAR"))
    }

    @Test fun soloBorraSiConfirma() {
        assertTrue(Fase59Core.debeBorrar(true))
        assertFalse(Fase59Core.debeBorrar(false))
    }
}
