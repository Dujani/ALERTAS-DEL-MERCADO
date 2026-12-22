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
