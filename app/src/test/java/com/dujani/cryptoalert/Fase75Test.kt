// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class Fase75Test {
    @Test fun interiorContornosNegroBrillante() {
        assertEquals(Color(0xFF000000), Fase75Core.negroBrillante)
        assertEquals(Color(0xFF000000), Fase47Core.fondo)
        assertEquals(Color(0xFF000000), Fase47Core.fondoSecundario)
        assertEquals(Color(0xFF000000), Fase47Core.superficieElevada)
        assertEquals(Color(0xFF000000), Fase47Core.metalOscuro)
        assertEquals(Color(0xFF000000), MotorDiseno.tarjeta)
        assertEquals(Color(0xFF000000), MotorDiseno.chipFondo)
        assertEquals(Color(0xFF000000), MotorDiseno.campoFondo)
        val e = Fase73Industrial.esquemaIndustrial73()
        assertEquals(Color(0xFF000000), e.background)
        assertEquals(Color(0xFF000000), e.surface)
        assertEquals(Color(0xFF000000), e.surfaceVariant)
        assertEquals(Color(0xFF000000), e.primaryContainer)
        assertEquals(Color(0xFF000000), e.surfaceContainer)
        assertEquals(Color(0xFF000000), e.surfaceContainerHigh)
        assertEquals(Color(0xFF000000), e.surfaceContainerHighest)
    }
}
