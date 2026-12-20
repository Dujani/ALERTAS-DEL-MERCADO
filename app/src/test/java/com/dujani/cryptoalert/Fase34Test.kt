package com.dujani.cryptoalert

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
