package com.dujani.cryptoalert

import org.junit.Assert.assertTrue
import org.junit.Test

class Fase61Test {
    @Test fun fondoGrisNegroSinTinteNaranja() {
        assertTrue(Fase61Core.esNeutro(Fase61Core.fondoOscuro))
        assertTrue(Fase61Core.esNeutro(Fase61Core.fondoElevado))
        assertTrue(Fase61Core.esNeutro(Fase61Core.metalOscuro))
    }

    @Test fun soloElContornoEsNaranja() {
        assertTrue(Fase61Core.esNaranja(Fase61Core.contornoNaranja))
        assertTrue(Fase61Core.esNaranja(Fase61Core.contornoOscuro))
    }
}
