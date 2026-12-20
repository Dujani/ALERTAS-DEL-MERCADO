package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase45Test {
    @Test fun pielPropiaEnLas48() {
        assertEquals(48, Fase45Core.pieles.size)
        assertEquals((1..48).map { "%03d".format(it) },
            Fase45Core.pieles.map { it.numero })
        assertEquals(48, Fase45Core.pieles.map { it.subida }.distinct().size)
        assertEquals(48, Fase45Core.pieles.map { it.archivo }.distinct().size)
        assertTrue(Fase45Core.pieles.all {
            it.motivo.isNotBlank() && it.fondo.startsWith("#") &&
            it.panel.startsWith("#") && it.acento.startsWith("#") &&
            it.texturaCaja.split(",").size == 4 &&
            it.emblemaCaja.split(",").size == 4
        })
    }
    @Test fun noSoloLa001() {
        assertTrue(Fase45Core.entro.any { it.contains("001-048") })
        assertTrue(Fase45Core.salio.any { it.contains("solo de la imagen 001") })
        assertEquals("048", Fase45Core.porNumero("048").numero)
        assertEquals("001", Fase45Core.porNumero("999").numero)
    }
}
