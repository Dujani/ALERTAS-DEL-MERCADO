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

class Fase34Test {
    @Test
    fun inventarioZip53() {
        assertEquals(53, INVENTARIO_ZIP_34.size)
        assertEquals(53, INVENTARIO_ZIP_34.toSet().size)
        assertTrue(INVENTARIO_ZIP_34.contains("fase01-inicio"))
        assertTrue(INVENTARIO_ZIP_34.contains("fase05-ballenas"))
        assertTrue(INVENTARIO_ZIP_34.contains("fase10-actualizacion-repositorio"))
    }

    @Test
    fun quitadoNoEstaEnZip() {
        assertTrue(QUITADO_34.contains("marca-ai-omega-300-cabecera"))
        assertTrue(QUITADO_34.contains("panel-proveedores-ballenas"))
        assertEquals(3, FALTANTE_34.size)
    }
}
