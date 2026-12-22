// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase79Test {
    @Test fun motorIntegradoPuerto3002SinBuscar3001() {
        assertEquals("http://127.0.0.1:3002",
            Fase62Core.URL_FREELLMAPI_LOCAL)
        assertEquals(3002, MotorInterno78.PUERTO78)
        val repo = Fase58Ia.detectarRepositorio58(
            "https://github.com/tashfeenahmed/freellmapi")
        assertEquals("http://127.0.0.1:3002", repo?.urlBase)
        assertEquals("FREELLMAPI", repo?.tipo)
    }

    @Test fun deteccionLocalEsMotorIntegrado() {
        val det = UniversalAIManager.detectar71(
            "http://127.0.0.1:3002")
        assertEquals(UniversalAIManager.Tecnologia71.FREELLMAPI,
            det?.tecnologia)
        assertTrue(det!!.runtimeNecesario.contains("3002"))
        val detViejo = UniversalAIManager.detectar71(
            "http://127.0.0.1:3001")
        assertEquals(UniversalAIManager.Tecnologia71.FREELLMAPI,
            detViejo?.tecnologia)
    }

    @Test fun compartirUnaSolaImagenSinSolape() {
        assertEquals(listOf(0), Compartir79Core.posiciones79(0, 800))
        assertEquals(listOf(0, 800, 1600, 2000),
            Compartir79Core.posiciones79(2000, 800))
        assertEquals(2800, Compartir79Core.altoTotal79(2000, 800))
        // Sin solape: cada paso avanza el alto visible completo.
        val pos = Compartir79Core.posiciones79(5000, 1000)
        assertTrue(pos.zipWithNext().all { (a, b) -> b > a })
    }
}
