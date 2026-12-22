// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class Fase76Test {
    @Test fun negroBrillanteTotal() {
        assertEquals(Color(0xFF000000), Fase76Core.negroBrillante)
        val e = Fase73Industrial.esquemaIndustrial73()
        listOf(e.background, e.surface, e.surfaceVariant, e.surfaceTint,
            e.primaryContainer, e.secondaryContainer, e.tertiaryContainer,
            e.errorContainer, e.surfaceBright, e.surfaceDim,
            e.surfaceContainer, e.surfaceContainerHigh,
            e.surfaceContainerHighest, e.surfaceContainerLow,
            e.surfaceContainerLowest, e.inverseSurface)
            .forEach { assertEquals(Color(0xFF000000), it) }
        assertEquals(Color(0xFF000000), Fase47Core.fondo)
        assertEquals(Color(0xFF000000), MotorDiseno.fondo)
        assertEquals(Color(0xFF000000), MotorDiseno.tarjeta)
    }
}
