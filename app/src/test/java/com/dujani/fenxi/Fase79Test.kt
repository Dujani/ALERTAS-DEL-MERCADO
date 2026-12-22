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
