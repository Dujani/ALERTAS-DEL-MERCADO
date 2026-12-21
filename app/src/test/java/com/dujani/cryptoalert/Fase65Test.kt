// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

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
        assertEquals(10, Fase65Core.mercados.size)
        assertTrue("CRIPTO" in Fase65Core.mercados)
        assertTrue("MERCADO MONETARIO" in Fase65Core.mercados)
    }

    @Test fun googleMandaAAlphabetNoABtc() {
        val e = expediente(
            "Otro empleado de IA deja Google por preocupaciones",
            "Investigador de Google DeepMind renunció pidiendo " +
                "intervención del gobierno para el desarrollo de la IA.")
        val af = Fase65Core.afectados(e)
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
        assertTrue(Fase65Core.afectados(e).isEmpty())
        assertTrue(Fase65Core.resumenExtenso(e)
            .contains("no se asigna a BTC"))
    }

    @Test fun variosAfectadosRojoElQueMasAmarilloElResto() {
        val e = expediente(
            "El petróleo y el oro suben; Bitcoin también avanza",
            "El petróleo WTI y el oro repuntan por la tensión, " +
                "mientras el mercado mira al dólar.")
        val af = Fase65Core.afectados(e)
        assertTrue(af.size >= 3)
        assertEquals("ROJO", af.first().semaforo)
        assertTrue(af.drop(1).all { it.semaforo == "AMARILLO" })
        assertTrue(Fase65Core.perteneceAMercado(e, "MATERIAS PRIMAS"))
    }

    @Test fun quienPublicoYEtiqueta() {
        val e = expediente("China reanudará exportaciones",
            "China anunció la medida comercial.", "El Economista")
        assertTrue(Fase65Core.quienPublico(e)
            .contains("El Economista"))
        val resumen = Fase65Core.resumenExtenso(e)
        assertTrue(resumen.contains("QUE PASO"))
        assertTrue(resumen.contains("QUIEN LO PUBLICO"))
        assertTrue(resumen.contains("VERIFICACION"))
    }
}
