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

class Fase45Test {
    @Test fun pielPropiaEnLas48() {
        assertEquals(48, PielPantallasCore.pieles.size)
        assertEquals((1..48).map { "%03d".format(it) },
            PielPantallasCore.pieles.map { it.numero })
        assertEquals(48, PielPantallasCore.pieles.map { it.subida }.distinct().size)
        assertEquals(48, PielPantallasCore.pieles.map { it.archivo }.distinct().size)
        assertTrue(PielPantallasCore.pieles.all {
            it.motivo.isNotBlank() && it.fondo.startsWith("#") &&
            it.panel.startsWith("#") && it.acento.startsWith("#") &&
            it.texturaCaja.split(",").size == 4 &&
            it.emblemaCaja.split(",").size == 4
        })
    }
    @Test fun noSoloLa001() {
        assertTrue(PielPantallasCore.entro.any { it.contains("001-048") })
        assertTrue(PielPantallasCore.salio.any { it.contains("solo de la imagen 001") })
        assertEquals("048", PielPantallasCore.porNumero("048").numero)
        assertEquals("001", PielPantallasCore.porNumero("999").numero)
    }
}
