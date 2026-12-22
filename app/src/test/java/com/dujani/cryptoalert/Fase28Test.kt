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
