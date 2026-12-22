// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase69Test {
    @Test fun en50QuedaComoEstaba() {
        assertEquals(0f, Fase69Core.extra69(50), 0.001f)
        assertEquals(11f, Fase69Core.relleno69(11f, 50), 0.001f)
        assertEquals(46f, Fase69Core.altoIcono69(46f, 50), 0.001f)
    }

    @Test fun en100CadaContornoMasAltoDeVerdad() {
        // 14 dp por lado: una placa gana 28 dp de alto.
        assertEquals(29f, Fase69Core.relleno69(11f, 100), 0.001f)
        assertTrue(Fase69Core.relleno69(7f, 100) > 7f)
        assertTrue(Fase69Core.altoIcono69(46f, 100) > 46f)
    }

    @Test fun en0MenorAlturaSinCortarTexto() {
        assertEquals(2f, Fase69Core.relleno69(11f, 0), 0.001f)
        assertEquals(2f, Fase69Core.relleno69(4f, 0), 0.001f)
        assertTrue(Fase69Core.altoIcono69(46f, 0) < 46f)
        assertTrue(Fase69Core.altoIcono69(46f, 0) >= 46f * 0.6f)
    }

    @Test fun monotonoYSinSalirDeRango() {
        var anterior = -1f
        for (v in 0..100 step 5) {
            val r = Fase69Core.relleno69(11f, v)
            assertTrue(r >= anterior); anterior = r
        }
        assertEquals(Fase69Core.extra69(0), Fase69Core.extra69(-30), 0.001f)
        assertEquals(Fase69Core.extra69(100), Fase69Core.extra69(500), 0.001f)
    }

    @Test fun simuladorRiesgoYApalancamiento0a100() {
        assertEquals(RiesgoSimulador.CONSERVADOR,
            Fase69SimCore.exposicion69(0))
        assertEquals(RiesgoSimulador.MODERADO,
            Fase69SimCore.exposicion69(50))
        assertEquals(RiesgoSimulador.AGRESIVO,
            Fase69SimCore.exposicion69(100))
        // Sin apalancamiento el valor no se mueve; con x10 un
        // +10 % duplica y un -20 % no baja de cero.
        assertEquals(1000.0, Fase69SimCore
            .valorConApalancamiento69(1000.0, 10.0, 0), 0.01)
        assertEquals(2000.0, Fase69SimCore
            .valorConApalancamiento69(1000.0, 10.0, 10), 0.01)
        assertEquals(0.0, Fase69SimCore
            .valorConApalancamiento69(1000.0, -20.0, 10), 0.01)
        assertTrue(Fase69SimCore.tamanoPrincipal69 >= 14)
        assertTrue(Fase69SimCore.tamanoDescripcion69 < 14)
        assertEquals(listOf("CAPITAL", "ENTRADA", "OBJETIVO", "STOP"),
            Fase69SimCore.titulos69)
    }

    @Test fun graficoUltimaBarraSincronizadaAlTiempoReal() {
        // 15M: a las 10:07:30 va la mitad de la barra y
        // cambia a las 10:15 en punto.
        val t = 15 * 60_000L * 40 + 7 * 60_000L + 30_000L
        assertEquals(0.5f, Fase69GrafCore.fraccionBarra69(t, "15M"), 0.01f)
        assertEquals(7 * 60_000L + 30_000L,
            Fase69GrafCore.restanteMs69(t, "15M"))
        assertEquals(t - 7 * 60_000L - 30_000L,
            Fase69GrafCore.inicioBarra69(t, "15M"))
        // Cada tiempo dura lo suyo, de 5M a 1MES.
        assertEquals(5 * 60_000L, Fase69GrafCore.duracionMs69("5M"))
        assertEquals(30 * 24 * 60 * 60_000L,
            Fase69GrafCore.duracionMs69("1MES"))
        assertEquals(12, Fase69GrafCore.tiempos.size)
    }

    @Test fun inventarioCubreMenusYSubmenus() {
        assertTrue(Fase69Core.contornos69.contains("menus y submenus"))
        assertTrue(Fase69Core.contornos69.size >= 12)
    }
}
