// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase68Test {
    @Test fun etiquetaEsAlturaDeContornos() {
        assertEquals("ALTURA DE CONTORNOS", Fase68Core.etiqueta68)
    }

    @Test fun escalaAltura50EsLaActual() {
        assertEquals(1.0f, Fase68Core.escalaAltura68(50), 0.001f)
        assertEquals(0.65f, Fase68Core.escalaAltura68(0), 0.001f)
        assertEquals(1.35f, Fase68Core.escalaAltura68(100), 0.001f)
        // Fuera de rango se recorta, nunca rompe la altura.
        assertEquals(0.65f, Fase68Core.escalaAltura68(-20), 0.001f)
        assertEquals(1.35f, Fase68Core.escalaAltura68(500), 0.001f)
    }

    @Test fun inteligenciaIaMercadosEnCuatroColumnas() {
        assertEquals(4, Fase68Core.columnasMercados68)
        assertEquals(10, Fase65Core.mercados.size)
        val filas = Fase65Core.mercados
            .chunked(Fase68Core.columnasMercados68)
        assertTrue(filas.all { it.size <= 4 })
        assertEquals(Fase65Core.mercados.size, filas.sumOf { it.size })
    }

    @Test fun titulosPrincipalesYDescripciones() {
        assertEquals(listOf("PRECISIÓN", "SEÑALES", "ACIERTOS"),
            Fase68Core.titulosPrincipales68)
        // Principal >= 14 sp y descripcion < 14 sp: SIN CASOS,
        // 0 y 0/0 caen en la barra de descripcion.
        assertTrue(Fase67Core.esPrincipal67(
            Fase68Core.tamanoTituloPrincipal68.toFloat()))
        assertTrue(!Fase67Core.esPrincipal67(
            Fase68Core.tamanoDescripcion68.toFloat()))
    }

    @Test fun alturaCreceYSoloEnVertical() {
        // Un contorno de 58 dp: en 50 queda igual, en 100 mas
        // alto y en 0 de menor altura.
        assertEquals(58f, Fase68Core.altura68(58f, 50), 0.01f)
        assertTrue(Fase68Core.altura68(58f, 100) > 58f)
        assertTrue(Fase68Core.altura68(58f, 0) < 58f)
        // La misma escala que ya usaban boton/barra/deslizador:
        // el valor guardado de Dujani se conserva sin salto.
        assertEquals(Fase48Core.escalaControles(5),
            Fase68Core.escalaAltura68(5), 0.001f)
    }
}
