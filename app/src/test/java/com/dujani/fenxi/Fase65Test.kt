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

class Fase65Test {
    private fun expediente(titulo: String, resumen: String,
                           fuente: String = "BBC Mundo") = Expediente(
        id = "x", titulo = titulo,
        items = listOf(NewsItem(titulo, "https://ejemplo.test/1",
            fuente, "ES", "Mercados", 1L, resumen)),
        estado = EstadoVerificacion.NO_VERIFICADA,
        motivoEstado = "Una sola fuente por ahora.",
        activos = activosEnTexto(titulo + " " + resumen),
        entidades = entidadesEnTexto(titulo + " " + resumen),
        tono = "Neutro", contradicciones = emptyList(),
        republicada = false, categorias = listOf("Mercados"),
        primeraVistaEn = 1L, ultimaPublicacionEn = 1L,
        transiciones = emptyList(),
        clasificacion = clasificarExpediente(listOf(NewsItem(titulo,
            "https://ejemplo.test/1", fuente, "ES", "Mercados", 1L,
            resumen))))

    @Test fun botonesSonLosDiezMercados() {
        assertEquals(10, NoticiasUniversalesCore.mercados.size)
        assertTrue("CRIPTO" in NoticiasUniversalesCore.mercados)
        assertTrue("MERCADO MONETARIO" in NoticiasUniversalesCore.mercados)
    }

    @Test fun googleMandaAAlphabetNoABtc() {
        val e = expediente(
            "Otro empleado de IA deja Google por preocupaciones",
            "Investigador de Google DeepMind renunció pidiendo " +
                "intervención del gobierno para el desarrollo de la IA.")
        val af = NoticiasUniversalesCore.afectados(e)
        assertTrue(af.isNotEmpty())
        assertEquals("GOOGL", af.first().simbolo)
        assertEquals("ROJO", af.first().semaforo)
        assertEquals("ACCIONES", af.first().mercado)
        assertTrue(af.none { it.simbolo == "BTC" })
    }

    @Test fun sinActivoNoSeAsignaBtc() {
        val e = expediente(
            "Condenan a cadena perpetua al hombre del caso",
            "El tribunal dictó la sentencia este lunes en audiencia.")
        assertTrue(NoticiasUniversalesCore.afectados(e).isEmpty())
        assertTrue(NoticiasUniversalesCore.resumenExtenso(e)
            .contains("no se asigna a BTC"))
    }

    @Test fun variosAfectadosRojoElQueMasAmarilloElResto() {
        val e = expediente(
            "El petróleo y el oro suben; Bitcoin también avanza",
            "El petróleo WTI y el oro repuntan por la tensión, " +
                "mientras el mercado mira al dólar.")
        val af = NoticiasUniversalesCore.afectados(e)
        assertTrue(af.size >= 3)
        assertEquals("ROJO", af.first().semaforo)
        assertTrue(af.drop(1).all { it.semaforo == "AMARILLO" })
        assertTrue(NoticiasUniversalesCore.perteneceAMercado(e, "MATERIAS PRIMAS"))
    }

    @Test fun quienPublicoYEtiqueta() {
        val e = expediente("China reanudará exportaciones",
            "China anunció la medida comercial.", "El Economista")
        assertTrue(NoticiasUniversalesCore.quienPublico(e)
            .contains("El Economista"))
        val resumen = NoticiasUniversalesCore.resumenExtenso(e)
        assertTrue(resumen.contains("QUE PASO"))
        assertTrue(resumen.contains("QUIEN LO PUBLICO"))
        assertTrue(resumen.contains("VERIFICACION"))
    }
}
