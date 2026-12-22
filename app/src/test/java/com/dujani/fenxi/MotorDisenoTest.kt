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
