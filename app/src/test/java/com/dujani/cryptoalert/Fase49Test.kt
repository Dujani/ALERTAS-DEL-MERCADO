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
