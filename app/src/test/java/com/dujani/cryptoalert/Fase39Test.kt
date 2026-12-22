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
