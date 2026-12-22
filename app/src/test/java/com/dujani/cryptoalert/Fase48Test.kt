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

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase48Test {
    @Test fun docePuntosYNombreNuevo() {
        assertEquals(12, TemaAjustesCore.puntos.size)
        assertEquals("FĒNXĪ", TemaAjustesCore.nombreApp)
        assertEquals("SEÑALES INTELIGENTES", TemaAjustesCore.subtituloApp)
        assertTrue(TemaAjustesCore.puntos.any { it.contains("SECCIONES") })
    }
    @Test fun seccionesAlCentroEntreSenalesYAlertas() {
        assertEquals(listOf("INICIO", "SEÑALES", "SECCIONES", "ALERTAS", "AJUSTES"),
            TemaAjustesCore.barraInferior)
        assertEquals("043", TemaAjustesCore.destinosBarra[2])
        assertEquals(2, TemaAjustesCore.barraInferior.indexOf("SECCIONES"))
    }
    @Test fun temasContornoYAncho0a100() {
        assertEquals(0.dp, TemaAjustesCore.bordeDp(0))
        assertEquals(2.5.dp, TemaAjustesCore.bordeDp(100))
        assertEquals(0.65f, TemaAjustesCore.escalaControles(0), 0.001f)
        assertEquals(1.35f, TemaAjustesCore.escalaControles(100), 0.001f)
        assertEquals(4, TemaAjustesCore.fuentes.size)
        // Fuera de rango se recorta, nunca rompe.
        assertEquals(2.5.dp, TemaAjustesCore.bordeDp(500))
    }
    @Test fun sinPerderFunciones48() {
        assertTrue(ApartadosCore.apartados.flatMap { it.funciones }.size >= 56)
    }
}
