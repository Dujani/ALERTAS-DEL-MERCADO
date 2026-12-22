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
