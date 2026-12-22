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
