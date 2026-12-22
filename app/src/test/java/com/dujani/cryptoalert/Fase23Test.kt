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
