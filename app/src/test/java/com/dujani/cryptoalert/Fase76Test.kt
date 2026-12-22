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
