// © 2026 Dujani. Todos los derechos reservados.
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
