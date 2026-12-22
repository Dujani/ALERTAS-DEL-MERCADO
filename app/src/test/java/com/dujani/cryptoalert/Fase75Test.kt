// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
    @Test fun contornoYAlturaIndependientes() {
        // Cambiar contorno no mueve la altura y viceversa.
        assertEquals(2.5f, Contornos75.bordeDp(100).value, 0.001f)
        assertEquals(0f, Contornos75.bordeDp(0).value, 0.001f)
        assertEquals(1f, Contornos75.escalaAltura(50), 0.001f)
        assertTrue(Contornos75.escalaAltura(100) > 1f)
        assertTrue(Contornos75.escalaAltura(0) < 1f)
        // Limites 0-100 en ambos, independientes.
        assertEquals(100, Contornos75.contorno(150))
        assertEquals(0, Contornos75.altura(-5))
        assertEquals(Contornos75.bordeDp(60),
            Fase48Core.bordeDp(60))
    }
    @Test fun sinRedondez() {
        val f = Fase73Industrial.formasIndustriales73()
        assertTrue(f.small is androidx.compose.foundation.shape.CutCornerShape)
        assertTrue(f.medium is androidx.compose.foundation.shape.CutCornerShape)
        assertTrue(f.large is androidx.compose.foundation.shape.CutCornerShape)
        assertTrue(Contornos75.forma() is
            androidx.compose.foundation.shape.CutCornerShape)
    }
}
