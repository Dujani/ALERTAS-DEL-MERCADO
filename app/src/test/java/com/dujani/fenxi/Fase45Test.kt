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
