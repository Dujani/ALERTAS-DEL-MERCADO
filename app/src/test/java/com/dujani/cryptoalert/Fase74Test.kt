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
import androidx.compose.ui.graphics.Color

class Fase74Test {
    @Test fun selectorUniversoTodosLosMercados() {
        val u = SelectorMercadoCore.universo71()
        assertTrue(u.size > 50)
        assertEquals(u.size, u.distinctBy { it.second.id }.size)
        assertTrue(SelectorMercadoCore.filtrar71(u, "", "BTC")
            .any { it.second.simbolo == "BTC" })
    }
    @Test fun fondoNegroTodaLaApp() {
        assertEquals(Color(0xFF000000), IndustrialRetrofuturistaCore.fondo)
        assertEquals(Color(0xFF000000), IndustrialRetrofuturistaCore.metalOscuro)
        assertEquals(Color(0xFF000000),
            IndustrialGlobalUi.esquemaIndustrial73().background)
        assertEquals(Color(0xFF000000),
            IndustrialGlobalUi.esquemaIndustrial73().surface)
    }
    @Test fun alturaContornosTodas() {
        assertEquals(11f, GraficosContornosCore.relleno69(11f, 50), 0.001f)
        assertTrue(GraficosContornosCore.relleno69(11f, 100) > 25f)
        assertTrue(GraficosContornosCore.relleno69(11f, 0) < 11f)
        assertTrue(AlturaContornosCore.altura68(58f, 100) > 58f)
    }
}
