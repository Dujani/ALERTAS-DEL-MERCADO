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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase51Test {
    @Test fun radarSinContornoFondoAlPanel() {
        assertTrue(RadarSinContornoCore.radarSinContorno)
        assertTrue(RadarSinContornoCore.fondoAmpliadoAlPanel)
        assertEquals(14, RadarSinContornoCore.puntos.size)
    }

    @Test fun campanaLlevaADisparadasVisibles() {
        // Regresion: la insignia contaba 2 disparadas pero la
        // pantalla de alertas solo listaba reglas (0).
        assertEquals("006", RadarSinContornoCore.destinoCampana)
        assertEquals(2, RadarSinContornoCore.insigniaCampana51(2))
        assertTrue(RadarSinContornoCore.disparadasVisibles51("Todas"))
        assertTrue(RadarSinContornoCore.disparadasVisibles51("Disparadas"))
        assertFalse(RadarSinContornoCore.disparadasVisibles51("Pausadas"))
    }

    @Test fun canalesSinExcepcionYTamano() {
        assertEquals("ALPHA", RadarSinContornoCore.canal51("v1.2.0-alpha.1"))
        assertEquals("BETA", RadarSinContornoCore.canal51("v1.2.0", "Beta publica"))
        assertEquals("ESTABLE", RadarSinContornoCore.canal51("v1.2.0-estable"))
        assertEquals("RELEASE", RadarSinContornoCore.canal51("v1.2.0-fase51"))
        assertEquals("137.3 MB", RadarSinContornoCore.tamano51(144_000_000L))
        assertEquals("SIN DATO", RadarSinContornoCore.tamano51(0L))
    }

    @Test fun avisarmeDesactivadoNoAvisaHastaComprobar() {
        assertTrue(RadarSinContornoCore.debeAvisar51(true, false))
        assertFalse(RadarSinContornoCore.debeAvisar51(false, false))
        assertTrue(RadarSinContornoCore.debeAvisar51(false, true))
    }

    @Test fun diecinueveLinksProveedoresExploradores() {
        assertEquals(19, RadarSinContornoCore.enlaces19.size)
        assertEquals(19, RadarSinContornoCore.enlaces19.map { it.id }.distinct().size)
        assertTrue(RadarSinContornoCore.enlaces19.all {
            it.link.startsWith("https://") && it.api.startsWith("https://")
        })
        assertTrue(RadarSinContornoCore.enlaces19.any { it.pideClave })
        assertTrue(RadarSinContornoCore.enlaces19.any { !it.pideClave })
    }

    @Test fun fuentesEtfPedidas() {
        assertEquals(9, RadarSinContornoCore.fuentesEtf51.size)
        val ids = RadarSinContornoCore.fuentesEtf51.map { it.id }
        assertTrue(ids.containsAll(listOf("sosovalue", "farside",
            "farside-btc", "farside-eth", "coinglass-etf",
            "coinflows", "theblock", "glassnode-etf", "arkham-etf")))
        assertTrue(RadarSinContornoCore.fuentesEtf51.all {
            it.link.startsWith("https://") })
    }

    @Test fun regiones29Links() {
        assertEquals(29, RadarSinContornoCore.enlacesRegiones29.size)
        assertEquals(29, RadarSinContornoCore.enlacesRegiones29.map { it.id }.distinct().size)
        assertTrue(RadarSinContornoCore.enlacesRegiones29.all {
            it.link.startsWith("https://") && it.api.startsWith("https://") })
    }

    @Test fun calendario42Links() {
        assertEquals(42, RadarSinContornoCore.enlacesCalendario42.size)
        assertEquals(42, RadarSinContornoCore.enlacesCalendario42.map { it.id }.distinct().size)
        val tipos = RadarSinContornoCore.enlacesCalendario42.groupingBy { it.tipo }.eachCount()
        assertEquals(10, tipos["MEXICO"])
        assertEquals(14, tipos["EEUU"])
        assertEquals(12, tipos["INTERNACIONAL"])
        assertEquals(6, tipos["COMPLEMENTARIO"])
        assertTrue(RadarSinContornoCore.enlacesCalendario42.all {
            it.link.startsWith("https://") })
    }

    @Test fun urlApkRepoNuevoYAnterior() {
        assertTrue(urlApkValida(
            "https://github.com/Dujani/ALERTAS-DEL-MERCADO/releases/download/v1.1.36-fase51/ALERTAS-DEL-MERCADO.apk"))
        assertFalse(urlApkValida(
            "https://github.com/Otro/ALERTAS-DEL-MERCADO/releases/download/v1/x.apk"))
    }
}
