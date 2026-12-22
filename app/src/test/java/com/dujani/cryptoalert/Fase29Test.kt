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
import org.junit.Test

class Fase29Test {
    @Test
    fun riesgosSinPanelQueEmpujeAnomalias() {
        assertFalse(mostrarPanelDuplicado28(Seccion.RIESGOS))
        assertFalse(mostrarPanelDuplicado28(Seccion.NOTICIAS))
        assertFalse(mostrarPanelDuplicado28(Seccion.CONSOLIDACION))
    }

    @Test
    fun estadosEsConsolidacionReal() {
        assertEquals("Consolidación", PESTANA_ESTADOS_29)
        assertEquals(
            listOf("NOTICIAS", "ESTADOS", "RIESGOS"), PANTALLAS_FASE29
        )
        assertEquals(
            listOf("Estado", "Activo"), FILTROS_VISIBLES_NOTICIAS_29
        )
    }
}
