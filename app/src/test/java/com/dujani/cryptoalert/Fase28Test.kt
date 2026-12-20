package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase28Test {
    @Test
    fun seccionInicialSincronaDesdeExtra() {
        assertEquals(Seccion.VIGILANCIA, seccionInicial28("VIGILANCIA"))
        assertEquals(Seccion.CONSOLIDACION, seccionInicial28("CONSOLIDACION"))
        assertEquals(Seccion.NOTICIAS, seccionInicial28("NOTICIAS"))
        assertEquals(Seccion.IA, seccionInicial28("IA"))
        assertEquals(Seccion.INICIO, seccionInicial28(null))
        assertEquals(Seccion.INICIO, seccionInicial28("NO_EXISTE"))
    }

    @Test
    fun sinPanelDuplicadoDondeElCuerpoTraeCabecera() {
        for (s in listOf(
            Seccion.NOTICIAS, Seccion.IA,
            Seccion.VIGILANCIA, Seccion.CONSOLIDACION
        )) assertFalse(s.name, mostrarPanelDuplicado28(s))
        for (s in listOf(
            Seccion.ALERTAS, Seccion.RADAR, Seccion.MERCADOS,
            Seccion.INTERMERCADO, Seccion.EVALUACION
        )) assertTrue(s.name, mostrarPanelDuplicado28(s))
    }
}
