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
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Motor de diseño único: estados completos y adaptación sin deformar.
class MotorDisenoTest {

    @Test
    fun estadosCompletosConMaterialDistinto() {
        val normal = materialEstado(EstadoComponente.NORMAL)
        val presionado = materialEstado(EstadoComponente.PRESIONADO)
        val seleccionado = materialEstado(EstadoComponente.SELECCIONADO)
        val desactivado = materialEstado(EstadoComponente.DESACTIVADO)
        assertEquals(1f, normal.alfa, 0.001f)
        assertTrue(presionado.escala < 1f)
        assertEquals(MotorDiseno.textoSobreNeon, seleccionado.texto)
        assertTrue(desactivado.alfa < 1f)
        assertNotEquals(normal.texto, seleccionado.texto)
        assertNotEquals(presionado.elevacion, seleccionado.elevacion)
    }

    @Test
    fun adaptacionAcotadaSinDeformar() {
        assertTrue(factorAdaptacion(300f, 1f) < 1f)
        assertEquals(1f, factorAdaptacion(400f, 1f), 0.001f)
        assertTrue(factorAdaptacion(800f, 1f) > 1f)
        assertTrue(factorAdaptacion(400f, 2f) <= 1.3f)
        assertTrue(factorAdaptacion(200f, 0.5f) >= 0.85f)
    }

    @Test
    fun altoMinimoCreceConLaLetra() {
        assertEquals(52.dp, altoMinimoAdaptado(52.dp, 1f))
        assertTrue(altoMinimoAdaptado(52.dp, 1.5f) > 52.dp)
        assertEquals(52.dp * 1.6f, altoMinimoAdaptado(52.dp, 3f))
    }
}
