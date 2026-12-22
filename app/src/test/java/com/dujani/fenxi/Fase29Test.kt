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
