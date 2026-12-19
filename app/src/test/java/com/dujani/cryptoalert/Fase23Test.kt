package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Test

class Fase23Test {
    private fun alerta(id: Long, precio: Double = 7196.60, datoEn: Long = 1000L) =
        AlertaEntity(
            id = id, reglaId = 7L, assetId = "sp500",
            descripcion = "S&P 500: precio por encima de 7,196.60 pts",
            precio = precio, valorObservado = precio,
            variacion1h = null, variacion24h = 2.13,
            puntuacion = 39, nivel = "BAJO", desglose = "",
            fuente = "Yahoo Finance", datoEn = datoEn,
            disparadaEn = datoEn, notificada = false
        )

    @Test
    fun tresAlertasIdenticasSeMuestranUnaVez() {
        // Captura de Dujani fase 22: 3 tarjetas S&P 500 idénticas.
        val lista = listOf(alerta(3), alerta(2), alerta(1))
        assertEquals(1, deduplicarAlertas(lista).size)
        assertEquals(3L, deduplicarAlertas(lista).first().id)
    }

    @Test
    fun alertasDistintasNoSePierden() {
        val lista = listOf(alerta(3), alerta(2, precio = 7200.0), alerta(1, datoEn = 2000L))
        assertEquals(3, deduplicarAlertas(lista).size)
    }
}
