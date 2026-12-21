package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase51Test {
    @Test fun radarSinContornoFondoAlPanel() {
        assertTrue(Fase51Core.radarSinContorno)
        assertTrue(Fase51Core.fondoAmpliadoAlPanel)
        assertEquals(7, Fase51Core.puntos.size)
    }

    @Test fun campanaLlevaADisparadasVisibles() {
        // Regresion: la insignia contaba 2 disparadas pero la
        // pantalla de alertas solo listaba reglas (0).
        assertEquals("006", Fase51Core.destinoCampana)
        assertEquals(2, Fase51Core.insigniaCampana51(2))
        assertTrue(Fase51Core.disparadasVisibles51("Todas"))
        assertTrue(Fase51Core.disparadasVisibles51("Disparadas"))
        assertFalse(Fase51Core.disparadasVisibles51("Pausadas"))
    }
}
