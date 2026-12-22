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

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase49Test {
    @Test fun colorSegunBarra() {
        assertEquals(Color(0xFFF05B61), colorMiedo49(14))
        assertEquals(Color(0xFFF2B84B), colorMiedo49(50))
        assertEquals(Color(0xFF36D17A), colorMiedo49(90))
    }
    @Test fun iconoAutomatico49() {
        assertTrue(iconoActivo49("NVDA").ojoNvidia)
        assertTrue(iconoActivo49("NVIDIA").ojoNvidia)
        assertEquals(Color(0xFF76B900), iconoActivo49("NVDA").color)
        assertEquals("₮", iconoActivo49("USDT").glifo)
        assertEquals("₿", iconoActivo49("BTC/USDT").glifo)
    }
    @Test fun barrasRojoVerde49() {
        assertEquals(Color(0xFFF05B61), colorBarra49(false))
        assertEquals(Color(0xFF36D17A), colorBarra49(true))
    }
    @Test fun puntos49() {
        assertEquals(10, IconosGraficaCore.puntos.size)
        assertTrue(IconosGraficaCore.puntos.all { it == it.uppercase() })
    }
}
