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
    @Test fun graficosUniversalesOhlc() {
        assertEquals("15S", Graficos75.temporalidades.first())
        assertEquals("1MES", Graficos75.temporalidades.last())
        assertEquals(15_000L, Graficos75.duracionMs("15S"))
        assertEquals(30L * 86_400_000L, Graficos75.duracionMs("1MES"))
        val pts = listOf(PuntoGrafico(0L, 10.0),
            PuntoGrafico(5_000L, 12.0), PuntoGrafico(10_000L, 9.0),
            PuntoGrafico(16_000L, 11.0))
        val v = Graficos75.velasDesdePuntos(pts, "15S")
        assertEquals(2, v.size)
        assertEquals(10.0, v[0].apertura, 0.001)
        assertEquals(12.0, v[0].maximo, 0.001)
        assertEquals(9.0, v[0].minimo, 0.001)
        assertEquals(9.0, v[0].cierre, 0.001)
        val enCurso = Graficos75.actualizarEnCurso(v, 13.0, 20_000L, "15S")
        assertEquals(13.0, enCurso.last().cierre, 0.001)
        assertEquals(13.0, enCurso.last().maximo, 0.001)
        val reag = Graficos75.reagrupar(v, "1M")
        assertEquals(1, reag.size)
        assertEquals(11.0, reag[0].cierre, 0.001)
        assertEquals(1, Graficos75.intervaloKraken("15S"))
        assertEquals("1mo", Graficos75.intervaloYahoo("1MES"))
    }
}
