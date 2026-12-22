// © 2026 Dujani. Todos los derechos reservados.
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
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase68Test {
    @Test fun etiquetaEsAlturaDeContornos() {
        assertEquals("ALTURA DE CONTORNOS", AlturaContornosCore.etiqueta68)
    }

    @Test fun escalaAltura50EsLaActual() {
        assertEquals(1.0f, AlturaContornosCore.escalaAltura68(50), 0.001f)
        assertEquals(0.65f, AlturaContornosCore.escalaAltura68(0), 0.001f)
        assertEquals(1.35f, AlturaContornosCore.escalaAltura68(100), 0.001f)
        // Fuera de rango se recorta, nunca rompe la altura.
        assertEquals(0.65f, AlturaContornosCore.escalaAltura68(-20), 0.001f)
        assertEquals(1.35f, AlturaContornosCore.escalaAltura68(500), 0.001f)
    }

    @Test fun inteligenciaIaMercadosEnCuatroColumnas() {
        assertEquals(4, AlturaContornosCore.columnasMercados68)
        assertEquals(10, NoticiasUniversalesCore.mercados.size)
        val filas = NoticiasUniversalesCore.mercados
            .chunked(AlturaContornosCore.columnasMercados68)
        assertTrue(filas.all { it.size <= 4 })
        assertEquals(NoticiasUniversalesCore.mercados.size, filas.sumOf { it.size })
    }

    @Test fun titulosPrincipalesYDescripciones() {
        assertEquals(listOf("PRECISIÓN", "SEÑALES", "ACIERTOS"),
            AlturaContornosCore.titulosPrincipales68)
        // Principal >= 14 sp y descripcion < 14 sp: SIN CASOS,
        // 0 y 0/0 caen en la barra de descripcion.
        assertTrue(EtiquetadoNoticiasCore.esPrincipal67(
            AlturaContornosCore.tamanoTituloPrincipal68.toFloat()))
        assertTrue(!EtiquetadoNoticiasCore.esPrincipal67(
            AlturaContornosCore.tamanoDescripcion68.toFloat()))
    }

    @Test fun alturaCreceYSoloEnVertical() {
        // Un contorno de 58 dp: en 50 queda igual, en 100 mas
        // alto y en 0 de menor altura.
        assertEquals(58f, AlturaContornosCore.altura68(58f, 50), 0.01f)
        assertTrue(AlturaContornosCore.altura68(58f, 100) > 58f)
        assertTrue(AlturaContornosCore.altura68(58f, 0) < 58f)
        // La misma escala que ya usaban boton/barra/deslizador:
        // el valor guardado de Dujani se conserva sin salto.
        assertEquals(TemaAjustesCore.escalaControles(5),
            AlturaContornosCore.escalaAltura68(5), 0.001f)
    }
}
