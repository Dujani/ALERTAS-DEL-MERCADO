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
class Fase84Test {
    // Verificacion funcional: inventario completo de secciones y
    // pantallas que el emulador CI recorre (visual 001-048 y
    // scroll por seccion). Si una seccion desaparece en la
    // limpieza, esta prueba lo detecta antes de entregar.
    @Test fun inventarioSeccionesCompleto() {
        assertEquals(19, Seccion.entries.size)
        assertTrue(Seccion.entries.all { it.titulo.isNotBlank() })
        assertEquals(Seccion.entries.size,
            Seccion.entries.map { it.name }.distinct().size)
    }

    @Test fun inventarioPantallasCompleto() {
        val numeros = InventarioPantallasCore.pantallas.map { it.numero }
        assertEquals(57, numeros.size)
        assertEquals(numeros.size, numeros.distinct().size)
        assertTrue("048" in numeros && "001" in numeros)
    }

    // PRÓXIMAMENTE verificados: MLC sigue sin runtime Android
    // listo (motivo exacto); los demas motores locales si tienen
    // runtime integrado desde la fase 82.
    @Test fun proximamenteSoloSinCapacidadReal() {
        val mlc = AdministradorUniversalIa.adaptadores.first {
            it.tecnologia == AdministradorUniversalIa.Tecnologia71.MLC_LLM }
        assertTrue(!mlc.runtimeEnApk)
        assertTrue(mlc.motivoProximamente.contains("MLC"))
        assertTrue(AdministradorUniversalIa.adaptadores.filter {
            it.tecnologia != AdministradorUniversalIa.Tecnologia71.MLC_LLM }
            .all { it.runtimeEnApk })
    }
}
