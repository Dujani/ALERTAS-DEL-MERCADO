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
import org.junit.Test

class Fase76Test {
    @Test fun negroBrillanteTotal() {
        assertEquals(Color(0xFF000000), NegroBrillanteTotalCore.negroBrillante)
        val e = IndustrialGlobalUi.esquemaIndustrial73()
        listOf(e.background, e.surface, e.surfaceVariant, e.surfaceTint,
            e.primaryContainer, e.secondaryContainer, e.tertiaryContainer,
            e.errorContainer, e.surfaceBright, e.surfaceDim,
            e.surfaceContainer, e.surfaceContainerHigh,
            e.surfaceContainerHighest, e.surfaceContainerLow,
            e.surfaceContainerLowest, e.inverseSurface)
            .forEach { assertEquals(Color(0xFF000000), it) }
        assertEquals(Color(0xFF000000), IndustrialRetrofuturistaCore.fondo)
        assertEquals(Color(0xFF000000), MotorDiseno.fondo)
        assertEquals(Color(0xFF000000), MotorDiseno.tarjeta)
    }
}
