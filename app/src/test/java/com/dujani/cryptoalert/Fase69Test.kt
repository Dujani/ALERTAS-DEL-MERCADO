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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase69Test {
    @Test fun en50QuedaComoEstaba() {
        assertEquals(0f, GraficosContornosCore.extra69(50), 0.001f)
        assertEquals(11f, GraficosContornosCore.relleno69(11f, 50), 0.001f)
        assertEquals(46f, GraficosContornosCore.altoIcono69(46f, 50), 0.001f)
    }

    @Test fun en100CadaContornoMasAltoDeVerdad() {
        // 14 dp por lado: una placa gana 28 dp de alto.
        assertEquals(29f, GraficosContornosCore.relleno69(11f, 100), 0.001f)
        assertTrue(GraficosContornosCore.relleno69(7f, 100) > 7f)
        assertTrue(GraficosContornosCore.altoIcono69(46f, 100) > 46f)
    }

    @Test fun en0MenorAlturaSinCortarTexto() {
        assertEquals(2f, GraficosContornosCore.relleno69(11f, 0), 0.001f)
        assertEquals(2f, GraficosContornosCore.relleno69(4f, 0), 0.001f)
        assertTrue(GraficosContornosCore.altoIcono69(46f, 0) < 46f)
        assertTrue(GraficosContornosCore.altoIcono69(46f, 0) >= 46f * 0.6f)
    }

    @Test fun monotonoYSinSalirDeRango() {
        var anterior = -1f
        for (v in 0..100 step 5) {
            val r = GraficosContornosCore.relleno69(11f, v)
            assertTrue(r >= anterior); anterior = r
        }
        assertEquals(GraficosContornosCore.extra69(0), GraficosContornosCore.extra69(-30), 0.001f)
        assertEquals(GraficosContornosCore.extra69(100), GraficosContornosCore.extra69(500), 0.001f)
    }

    @Test fun simuladorRiesgoYApalancamiento0a100() {
        assertEquals(RiesgoSimulador.CONSERVADOR,
            SimuladorCore.exposicion69(0))
        assertEquals(RiesgoSimulador.MODERADO,
            SimuladorCore.exposicion69(50))
        assertEquals(RiesgoSimulador.AGRESIVO,
            SimuladorCore.exposicion69(100))
        // Sin apalancamiento el valor no se mueve; con x10 un
        // +10 % duplica y un -20 % no baja de cero.
        assertEquals(1000.0, SimuladorCore
            .valorConApalancamiento69(1000.0, 10.0, 0), 0.01)
        assertEquals(2000.0, SimuladorCore
            .valorConApalancamiento69(1000.0, 10.0, 10), 0.01)
        assertEquals(0.0, SimuladorCore
            .valorConApalancamiento69(1000.0, -20.0, 10), 0.01)
        assertTrue(SimuladorCore.tamanoPrincipal69 >= 14)
        assertTrue(SimuladorCore.tamanoDescripcion69 < 14)
        assertEquals(listOf("CAPITAL", "ENTRADA", "OBJETIVO", "STOP"),
            SimuladorCore.titulos69)
    }

    @Test fun graficoUltimaBarraSincronizadaAlTiempoReal() {
        // 15M: a las 10:07:30 va la mitad de la barra y
        // cambia a las 10:15 en punto.
        val t = 15 * 60_000L * 40 + 7 * 60_000L + 30_000L
        assertEquals(0.5f, GraficosVelasCore.fraccionBarra69(t, "15M"), 0.01f)
        assertEquals(7 * 60_000L + 30_000L,
            GraficosVelasCore.restanteMs69(t, "15M"))
        assertEquals(t - 7 * 60_000L - 30_000L,
            GraficosVelasCore.inicioBarra69(t, "15M"))
        // Cada tiempo dura lo suyo, de 5M a 1MES.
        assertEquals(5 * 60_000L, GraficosVelasCore.duracionMs69("5M"))
        assertEquals(30 * 24 * 60 * 60_000L,
            GraficosVelasCore.duracionMs69("1MES"))
        assertEquals(12, GraficosVelasCore.tiempos.size)
    }

    @Test fun inventarioCubreMenusYSubmenus() {
        assertTrue(GraficosContornosCore.contornos69.contains("menus y submenus"))
        assertTrue(GraficosContornosCore.contornos69.size >= 12)
    }
}
