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
