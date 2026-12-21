package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase51Test {
    @Test fun radarSinContornoFondoAlPanel() {
        assertTrue(Fase51Core.radarSinContorno)
        assertTrue(Fase51Core.fondoAmpliadoAlPanel)
        assertEquals(14, Fase51Core.puntos.size)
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

    @Test fun canalesSinExcepcionYTamano() {
        assertEquals("ALPHA", Fase51Core.canal51("v1.2.0-alpha.1"))
        assertEquals("BETA", Fase51Core.canal51("v1.2.0", "Beta publica"))
        assertEquals("ESTABLE", Fase51Core.canal51("v1.2.0-estable"))
        assertEquals("RELEASE", Fase51Core.canal51("v1.2.0-fase51"))
        assertEquals("137.3 MB", Fase51Core.tamano51(144_000_000L))
        assertEquals("SIN DATO", Fase51Core.tamano51(0L))
    }

    @Test fun avisarmeDesactivadoNoAvisaHastaComprobar() {
        assertTrue(Fase51Core.debeAvisar51(true, false))
        assertFalse(Fase51Core.debeAvisar51(false, false))
        assertTrue(Fase51Core.debeAvisar51(false, true))
    }

    @Test fun diecinueveLinksProveedoresExploradores() {
        assertEquals(19, Fase51Core.enlaces19.size)
        assertEquals(19, Fase51Core.enlaces19.map { it.id }.distinct().size)
        assertTrue(Fase51Core.enlaces19.all {
            it.link.startsWith("https://") && it.api.startsWith("https://")
        })
        assertTrue(Fase51Core.enlaces19.any { it.pideClave })
        assertTrue(Fase51Core.enlaces19.any { !it.pideClave })
    }

    @Test fun fuentesEtfPedidas() {
        assertEquals(9, Fase51Core.fuentesEtf51.size)
        val ids = Fase51Core.fuentesEtf51.map { it.id }
        assertTrue(ids.containsAll(listOf("sosovalue", "farside",
            "farside-btc", "farside-eth", "coinglass-etf",
            "coinflows", "theblock", "glassnode-etf", "arkham-etf")))
        assertTrue(Fase51Core.fuentesEtf51.all {
            it.link.startsWith("https://") })
    }

    @Test fun regiones29Links() {
        assertEquals(29, Fase51Core.enlacesRegiones29.size)
        assertEquals(29, Fase51Core.enlacesRegiones29.map { it.id }.distinct().size)
        assertTrue(Fase51Core.enlacesRegiones29.all {
            it.link.startsWith("https://") && it.api.startsWith("https://") })
    }

    @Test fun calendario42Links() {
        assertEquals(42, Fase51Core.enlacesCalendario42.size)
        assertEquals(42, Fase51Core.enlacesCalendario42.map { it.id }.distinct().size)
        val tipos = Fase51Core.enlacesCalendario42.groupingBy { it.tipo }.eachCount()
        assertEquals(10, tipos["MEXICO"])
        assertEquals(14, tipos["EEUU"])
        assertEquals(12, tipos["INTERNACIONAL"])
        assertEquals(6, tipos["COMPLEMENTARIO"])
        assertTrue(Fase51Core.enlacesCalendario42.all {
            it.link.startsWith("https://") })
    }

    @Test fun urlApkRepoNuevoYAnterior() {
        assertTrue(urlApkValida(
            "https://github.com/Dujani/ALERTAS-DEL-MERCADO/releases/download/v1.1.36-fase51/ALERTAS-DEL-MERCADO.apk"))
        assertFalse(urlApkValida(
            "https://github.com/Otro/ALERTAS-DEL-MERCADO/releases/download/v1/x.apk"))
    }
}
