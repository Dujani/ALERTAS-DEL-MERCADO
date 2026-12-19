package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Fase 19: traducción automática + Inicio inferior sin banda. */
class Fase19Test {

    private fun item(
        titulo: String = "Bitcoin rises", idioma: String = "EN",
        estado: String = "SIN_PROCESAR", traducido: String = ""
    ) = NewsItem(
        titulo, "https://example.com/x", "Cointelegraph", idioma,
        "Cripto", 1_700_000_000_000L, "Summary text",
        estadoTraduccion = estado, tituloTraducido = traducido
    )

    @Test fun espanolNoSeTraduce() {
        assertEquals(
            DecisionTraduccion.YA_ESPANOL, decisionTraduccion("es", "EN")
        )
        assertEquals(
            DecisionTraduccion.YA_ESPANOL, decisionTraduccion("und", "ES")
        )
    }

    @Test fun inglesYOtrosSeTraducen() {
        assertEquals(
            DecisionTraduccion.TRADUCIR, decisionTraduccion("en", "EN")
        )
        assertEquals(
            DecisionTraduccion.TRADUCIR, decisionTraduccion("de", "EN")
        )
        assertEquals(
            DecisionTraduccion.TRADUCIR, decisionTraduccion("und", "EN")
        )
    }

    @Test fun sinIdiomaQuedaSinTraducir() {
        assertEquals(
            DecisionTraduccion.SIN_TRADUCIR, decisionTraduccion("und", "")
        )
    }

    @Test fun idiomaOrigenUsaDetectadoOFeed() {
        assertEquals("en", idiomaOrigenTraduccion("en", "ES"))
        assertEquals("en", idiomaOrigenTraduccion("und", "EN"))
        assertEquals("es", idiomaOrigenTraduccion("es-MX", "EN"))
    }

    @Test fun mostradoConservaOriginal() {
        val traducido = item(estado = "TRADUCIDO", traducido = "Bitcoin sube")
        assertEquals("Bitcoin sube", traducido.tituloMostrado)
        assertEquals("Bitcoin rises", traducido.titulo)
        assertEquals("Cointelegraph", traducido.fuente)
        assertEquals("https://example.com/x", traducido.enlace)
        val fallido = item(estado = "SIN_TRADUCIR")
        assertEquals("Bitcoin rises", fallido.tituloMostrado)
        assertFalse(fallido.estaTraducido)
    }

    @Test fun indicadorExacto() {
        assertEquals(
            "Traducido automáticamente · ver original", INDICADOR_TRADUCIDO
        )
    }

    @Test fun motivoLegibleSinJerga() {
        val m = MotorTraduccion.motivoLegible(
            RuntimeException("network connection failed")
        )
        assertTrue(m.contains("Sin conexión"))
        assertTrue(m.contains("original"))
    }

    @Test fun expedienteUsaTituloTraducido() {
        val e = agruparExpedientes(
            listOf(item(estado = "TRADUCIDO", traducido = "Bitcoin sube")),
            1_700_000_100_000L
        ).single()
        assertEquals("Bitcoin sube", e.titulo)
        assertEquals("Bitcoin rises", e.items.single().titulo)
    }
}
