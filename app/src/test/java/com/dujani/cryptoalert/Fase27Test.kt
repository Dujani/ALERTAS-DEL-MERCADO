package com.dujani.cryptoalert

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
