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
            "Traducido del inglés · ver original", INDICADOR_TRADUCIDO
        )
    }

    @Test fun motivoLegibleSinJerga() {
        val m = motivoTraduccionLegible(
            RuntimeException("network connection failed")
        )
        assertTrue(m.contains("Sin conexión"))
        assertTrue(m.contains("original"))
    }

    @Test fun marcaPorIdiomaDetectado() {
        assertEquals("Traducido del inglés · ver original", marcaTraduccion("en"))
        assertEquals("Traducido del alemán · ver original", marcaTraduccion("de"))
    }

    @Test fun cifrasYTickersIntactos() {
        val original = "BTC rises 12.47% to \$97,842 as ETH/USD gains 3.5%"
        val (protegido, guardados) = protegerDatos(original)
        assertFalse(protegido.contains("97,842"))
        val restaurado = restaurarDatos(protegido, guardados)
        assertEquals(original, restaurado)
        assertEquals(null, restaurarDatos("sin marcadores", guardados))
    }

    @Test fun huellaEstable() {
        assertEquals(huellaTexto("Bitcoin rises"), huellaTexto("Bitcoin rises"))
        assertEquals(64, huellaTexto("x").length)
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
