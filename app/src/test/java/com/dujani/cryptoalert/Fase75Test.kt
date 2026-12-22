// © 2026 Dujani. Todos los derechos reservados.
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

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase75Test {
    @Test fun interiorContornosNegroBrillante() {
        assertEquals(Color(0xFF000000), NegroBrillanteCore.negroBrillante)
        assertEquals(Color(0xFF000000), IndustrialRetrofuturistaCore.fondo)
        assertEquals(Color(0xFF000000), IndustrialRetrofuturistaCore.fondoSecundario)
        assertEquals(Color(0xFF000000), IndustrialRetrofuturistaCore.superficieElevada)
        assertEquals(Color(0xFF000000), IndustrialRetrofuturistaCore.metalOscuro)
        assertEquals(Color(0xFF000000), MotorDiseno.tarjeta)
        assertEquals(Color(0xFF000000), MotorDiseno.chipFondo)
        assertEquals(Color(0xFF000000), MotorDiseno.campoFondo)
        val e = IndustrialGlobalUi.esquemaIndustrial73()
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
        assertEquals(2.5f, Contornos.bordeDp(100).value, 0.001f)
        assertEquals(0f, Contornos.bordeDp(0).value, 0.001f)
        assertEquals(1f, Contornos.escalaAltura(50), 0.001f)
        assertTrue(Contornos.escalaAltura(100) > 1f)
        assertTrue(Contornos.escalaAltura(0) < 1f)
        // Limites 0-100 en ambos, independientes.
        assertEquals(100, Contornos.contorno(150))
        assertEquals(0, Contornos.altura(-5))
        assertEquals(Contornos.bordeDp(60),
            TemaAjustesCore.bordeDp(60))
    }
    @Test fun sinRedondez() {
        val f = IndustrialGlobalUi.formasIndustriales73()
        assertTrue(f.small is androidx.compose.foundation.shape.CutCornerShape)
        assertTrue(f.medium is androidx.compose.foundation.shape.CutCornerShape)
        assertTrue(f.large is androidx.compose.foundation.shape.CutCornerShape)
        assertTrue(Contornos.forma() is
            androidx.compose.foundation.shape.CutCornerShape)
    }
    @Test fun graficosUniversalesOhlc() {
        assertEquals("15S", GraficosVelas.temporalidades.first())
        assertEquals("1MES", GraficosVelas.temporalidades.last())
        assertEquals(15_000L, GraficosVelas.duracionMs("15S"))
        assertEquals(30L * 86_400_000L, GraficosVelas.duracionMs("1MES"))
        val pts = listOf(PuntoGrafico(0L, 10.0),
            PuntoGrafico(5_000L, 12.0), PuntoGrafico(10_000L, 9.0),
            PuntoGrafico(16_000L, 11.0))
        val v = GraficosVelas.velasDesdePuntos(pts, "15S")
        assertEquals(2, v.size)
        assertEquals(10.0, v[0].apertura, 0.001)
        assertEquals(12.0, v[0].maximo, 0.001)
        assertEquals(9.0, v[0].minimo, 0.001)
        assertEquals(9.0, v[0].cierre, 0.001)
        val enCurso = GraficosVelas.actualizarEnCurso(v, 13.0, 20_000L, "15S")
        assertEquals(13.0, enCurso.last().cierre, 0.001)
        assertEquals(13.0, enCurso.last().maximo, 0.001)
        val reag = GraficosVelas.reagrupar(v, "1M")
        assertEquals(1, reag.size)
        assertEquals(11.0, reag[0].cierre, 0.001)
        assertEquals(1, GraficosVelas.intervaloKraken("15S"))
        assertEquals("1mo", GraficosVelas.intervaloYahoo("1MES"))
    }
}
