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

class Fase79Test {
    @Test fun motorIntegradoPuerto3002SinBuscar3001() {
        assertEquals("http://127.0.0.1:3002",
            InstalacionFreellmapiCore.URL_FREELLMAPI_LOCAL)
        assertEquals(3002, MotorInterno.PUERTO78)
        val repo = AdministradoresIa.detectarRepositorio58(
            "https://github.com/tashfeenahmed/freellmapi")
        assertEquals("http://127.0.0.1:3002", repo?.urlBase)
        assertEquals("FREELLMAPI", repo?.tipo)
    }

    @Test fun deteccionLocalEsMotorIntegrado() {
        val det = AdministradorUniversalIa.detectar71(
            "http://127.0.0.1:3002")
        assertEquals(AdministradorUniversalIa.Tecnologia71.FREELLMAPI,
            det?.tecnologia)
        assertTrue(det!!.runtimeNecesario.contains("3002"))
        val detViejo = AdministradorUniversalIa.detectar71(
            "http://127.0.0.1:3001")
        assertEquals(AdministradorUniversalIa.Tecnologia71.FREELLMAPI,
            detViejo?.tecnologia)
    }

    @Test fun compartirUnaSolaImagenSinSolape() {
        assertEquals(listOf(0), CompartirImagenCompletaCore.posiciones79(0, 800))
        assertEquals(listOf(0, 800, 1600, 2000),
            CompartirImagenCompletaCore.posiciones79(2000, 800))
        assertEquals(2800, CompartirImagenCompletaCore.altoTotal79(2000, 800))
        // Sin solape: cada paso avanza el alto visible completo.
        val pos = CompartirImagenCompletaCore.posiciones79(5000, 1000)
        assertTrue(pos.zipWithNext().all { (a, b) -> b > a })
    }
}
