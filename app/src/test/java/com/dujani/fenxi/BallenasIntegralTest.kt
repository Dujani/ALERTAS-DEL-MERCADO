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

class BallenasIntegralTest {
    private fun movimiento(
        id: String, tipo: TipoMovimiento = TipoMovimiento.TRANSFERENCIA,
        simbolo: String = "BTC", fuente: String = "mempool.space"
    ) = MovimientoGrande(
        id = id, assetId = "btc", simbolo = simbolo, tipo = tipo,
        cantidad = 250.0, valorUsd = 24_650_000.0, precioUsd = 98_600.0,
        horaEn = 1_700_000_000_000L, origen = "bc1qorigen",
        destino = "bc1qdestino", fuente = fuente,
        enlace = "https://mempool.space/tx/$id", detalle = ""
    )

    @Test
    fun clasificacion23Completa() {
        assertEquals(23, ClaseBallena.entries.size)
    }

    @Test
    fun transferenciaSinDestinoConocidoNoSeInventa() {
        assertEquals(
            ClaseBallena.NO_IDENTIFICADA,
            clasificarMovimiento(movimiento("a".repeat(64)))
        )
        assertEquals(
            ClaseBallena.COMPRA_MASIVA,
            clasificarMovimiento(movimiento("b".repeat(64), TipoMovimiento.COMPRA_GRANDE))
        )
        assertEquals(
            ClaseBallena.STABLECOIN_ENTRADA,
            clasificarMovimiento(movimiento("c".repeat(64), simbolo = "USDT"))
        )
    }

    @Test
    fun deduplicacionEntreFuentesMismoHash() {
        val hash = "d".repeat(64)
        val lista = listOf(
            movimiento(hash, fuente = "mempool.space").aUnificado(),
            movimiento(hash, fuente = "Whale Alert").aUnificado()
        )
        val resultado = deduplicarMovimientos(lista)
        assertEquals(1, resultado.size)
        assertEquals(2, resultado.first().fuentes.size)
    }

    @Test
    fun catalogoOchoProveedores() {
        assertEquals(8, PROVEEDORES_BALLENAS.size)
        assertTrue(PROVEEDORES_BALLENAS.all { it.motivoProximamente.isNotBlank() })
        assertTrue(PROVEEDORES_BALLENAS.all { it.docsUrl.startsWith("https://") })
    }

    @Test
    fun confianzaConEvidencias() {
        val (confianza, evidencias) = confianzaMovimiento(movimiento("e".repeat(64)))
        assertTrue(confianza in 1..100)
        assertTrue(evidencias.isNotEmpty())
    }
}
