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
    @Test fun barraFase86OportunidadesMercadoSecciones() {
        assertEquals(listOf("INICIO", "OPORTUNIDADES", "MERCADO", "SECCIONES", "AJUSTES"),
            TemaAjustesCore.barraInferior)
        assertEquals(listOf("001", "027", "003", "043", "038"),
            TemaAjustesCore.destinosBarra)
        assertEquals(2, TemaAjustesCore.barraInferior.indexOf("MERCADO"))
        assertEquals(3, TemaAjustesCore.barraInferior.indexOf("SECCIONES"))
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
