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
            Seccion.VIGILANCIA, Seccion.CONSOLIDACION,
            // Fase 31: Evaluacion trae su cabecera en el cuerpo.
            Seccion.EVALUACION,
            // Fase 35: Radar/Mercados/Fuentes desde cero, sin panel.
            Seccion.RADAR, Seccion.MERCADOS, Seccion.FUENTES,
            // Fase 37: Alertas desde cero como fase02-alertas.
            Seccion.ALERTAS
        )) assertFalse(s.name, mostrarPanelDuplicado28(s))
        for (s in listOf(
            Seccion.INTERMERCADO
        )) assertTrue(s.name, mostrarPanelDuplicado28(s))
    }
}
