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
