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

class Fase27Test {
    @Test
    fun componentesEspecificosUnificadosSinDuplicados() {
        assertEquals(
            COMPONENTES_UNIFICADOS_27.size,
            COMPONENTES_UNIFICADOS_27.toSet().size
        )
        for (nombre in listOf(
            "TarjetaAlerta", "TarjetaExpediente", "ChipFiltro",
            "BotonNeon", "BotonCristal", "TarjetaEjemplo",
            "ChipEjemplo", "BotonMotor", "ChipMotor", "TarjetaMotor"
        )) {
            assertTrue(nombre, nombre in COMPONENTES_UNIFICADOS_27)
        }
        assertTrue(COMPONENTES_UNIFICADOS_27.size >= 25)
    }
}
