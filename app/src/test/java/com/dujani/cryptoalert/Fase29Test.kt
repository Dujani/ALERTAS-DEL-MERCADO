package com.dujani.cryptoalert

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
