// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*

import org.junit.Assert.*
import org.junit.Test

class Fase39Test {
    private val btc = ACTIVOS.first { it.id == "btc" }
    private fun q(precio: Double, var24: Double, serie: List<Double>) =
        Quote("btc", precio, var24, serie, "Kraken", 0L)

    @Test fun sinDatoNoHaySenal() {
        assertNull(senalIA39(btc, null))
        assertNull(senalIA39(btc, q(0.0, 1.0, emptyList())))
    }
    @Test fun alcistaNivelesOrdenados() {
        val s = senalIA39(btc, q(100.0, 3.0, listOf(90.0, 92.0, 95.0, 97.0, 99.0, 100.0)))!!
        assertTrue(s.alcista)
        assertTrue(s.objetivo > s.entrada && s.entrada > s.stopLoss)
        assertTrue(s.confianza in 20..88 && s.fuerza in 4..96)
    }
    @Test fun bajistaNivelesInvertidos() {
        val s = senalIA39(btc, q(100.0, -4.0, listOf(110.0, 108.0, 105.0, 103.0, 101.0, 100.0)))!!
        assertFalse(s.alcista)
        assertTrue(s.objetivo < s.entrada && s.entrada < s.stopLoss)
    }
    @Test fun cadaCriptoTieneSenal() {
        ACTIVOS.filter { it.categoria == Categoria.CRIPTO }.forEach { def ->
            assertNotNull(senalIA39(def, Quote(def.id, 10.0, 1.0, listOf(9.0, 9.5, 10.0), "Kraken", 0L)))
        }
    }
    @Test fun ochoApartadosFaltantes() {
        assertEquals(8, APARTADOS_FASE39.size)
        assertEquals("01-proveedores-ballenas", APARTADOS_FASE39.first())
        assertEquals("08-marca-botones-extra", APARTADOS_FASE39.last())
    }
    @Test fun inicioMasCompacto() {
        assertTrue(RADAR_ALTO39 < RADAR_ALTO38)
        assertTrue(VELOCIMETRO_ALTO39 < VELOCIMETRO_ALTO38)
        assertTrue(PANEL_BORDE39 < PANEL_BORDE38)
    }
}
