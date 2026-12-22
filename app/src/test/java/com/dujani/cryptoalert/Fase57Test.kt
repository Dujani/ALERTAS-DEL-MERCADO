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

class Fase57Test {
    @Test fun tamanosActualizacionUniformes() {
        assertEquals(16, FormatoActualizacionCore.TAMANO_VALOR_ACTUALIZACION_SP)
        assertEquals(FormatoActualizacionCore.TAMANO_AVISARME_SP,
            FormatoActualizacionCore.TAMANO_BOTON_ACTUALIZACION_SP)
    }

    @Test fun dineroSignoCantidadDivisa() {
        assertEquals("$ 1,486.29 USD",
            FormatoActualizacionCore.formatoDinero57("$", "1,486.29", "USD"))
        assertEquals("1,486.29 MXN",
            FormatoActualizacionCore.formatoDinero57("$", "1,486.29", "MXN"))
        Moneda56.fijar("USD", 1.0)
        assertEquals("$ 1,486.29 USD", formatoPrecio(1486.29, 2))
        assertTrue(precio43(ACTIVOS[1],
            Quote("eth", 1496.29, -3.31, listOf(1500.0, 1496.29), "prueba", 0L))
            .startsWith("$ "))
        assertTrue(precio43(ACTIVOS[1],
            Quote("eth", 1496.29, -3.31, listOf(1500.0, 1496.29), "prueba", 0L))
            .endsWith(" USD"))
        Moneda56.fijar("MXN", 17.5)
        assertTrue(formatoPrecio(10.0, 2).endsWith(" MXN"))
        // Fase 71: MXN sin signo $, solo la cantidad y MXN.
        assertTrue(!formatoPrecio(10.0, 2).startsWith("$"))
        Moneda56.fijar("USD", 1.0)
    }

    @Test fun retrocesoAlMomentoAnterior() {
        val historial = FormatoActualizacionCore.registrarHistorial57(
            FormatoActualizacionCore.registrarHistorial57(emptyList(), "001", "038"),
            "038", "039")
        assertEquals(listOf("001", "038"), historial)
        assertEquals("038", FormatoActualizacionCore.destinoAtras57("039", historial))
        assertEquals("001", FormatoActualizacionCore.destinoAtras57("038", listOf("001")))
        assertEquals("001", FormatoActualizacionCore.destinoAtras57("001", emptyList()))
    }

    @Test fun seguridadNoRepetidaEnAjustes() {
        assertEquals(false, FormatoActualizacionCore.mostrarEnSubmenu57("038", "040"))
        assertEquals(false, FormatoActualizacionCore.mostrarEnSubmenu57("038", "039"))
        assertEquals(false, FormatoActualizacionCore.mostrarEnSubmenu57("038", "036"))
        assertEquals(true, FormatoActualizacionCore.mostrarEnSubmenu57("005", "040"))
    }

    @Test fun idiomaUniversalCatalogo() {
        val catalogo = Idioma57.catalogo()
        assertTrue(catalogo.size > 300)
        assertTrue(catalogo.any { it.etiqueta == "es-MX" })
        assertTrue(catalogo.any { it.etiqueta.startsWith("en") })
        assertTrue(catalogo.any { it.etiqueta.startsWith("ja") })
        assertTrue(Idioma57.textosUi().contains("AJUSTES"))
        assertEquals("AJUSTES", Idioma57.t("AJUSTES"))
    }

    @Test fun descargaReanudaYProgreso() {
        assertEquals(null, FormatoActualizacionCore.rangoReanudar57(0))
        assertEquals("bytes=500-", FormatoActualizacionCore.rangoReanudar57(500))
        assertEquals(50, FormatoActualizacionCore.progreso57(500, 1000))
        assertEquals(100, FormatoActualizacionCore.progreso57(1500, 1000))
        assertEquals(0, FormatoActualizacionCore.progreso57(10, 0))
    }
}
