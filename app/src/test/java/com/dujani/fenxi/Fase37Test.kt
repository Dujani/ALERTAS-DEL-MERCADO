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
import org.junit.Test

class Fase37Test {
    @Test fun inventario() {
        assertEquals(5, IMAGENES_FASE37.size)
        assertEquals("fase01-inicio", IMAGENES_FASE37.first())
    }
    @Test fun hitos() {
        assertEquals("+5 MINUTOS", etiquetaHito37(5))
        assertEquals("+60 MINUTOS", etiquetaHito37(60))
        assertEquals("+4 HORAS", etiquetaHito37(240))
        assertEquals("+24 HORAS", etiquetaHito37(1440))
    }
}
