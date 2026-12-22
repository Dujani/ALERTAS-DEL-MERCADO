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
class Fase42Test {
    @Test fun inventario48Detalle() {
        assertEquals(48, InventarioCobreCore.pantallas.size)
        assertEquals("001", InventarioCobreCore.pantallas.first().numero)
        assertEquals("048", InventarioCobreCore.pantallas.last().numero)
        assertEquals("INICIO", InventarioCobreCore.porNumero("001").titulo)
        assertEquals("BALLENAS", InventarioCobreCore.porNumero("013").titulo)
        assertTrue(InventarioCobreCore.pantallas.all { it.titulo.isNotBlank() && it.subtitulo.isNotBlank() })
        assertEquals(48, InventarioCobreCore.pantallas.map { it.numero }.distinct().size)
    }
}
