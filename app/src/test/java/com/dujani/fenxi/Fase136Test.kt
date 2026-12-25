// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.BotonesFlotantes130
import com.dujani.fenxi.graficas.SincroniaVelas136
import com.dujani.fenxi.graficas.VelaOHLCV
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase136Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    private fun velas(n: Int = 36) = (0 until n).map { i ->
        val c = 100.0 + (i % 5) * .4
        if (i % 2 == 0)
            VelaOHLCV(i * 900_000L, c, c + .6, c - .6,
                c + .2, 100.0)
        else VelaOHLCV(i * 900_000L, c + .2, c + .6,
            c - .6, c, 100.0)
    }

    @Test fun compraVentaEnTodasLasVelas() {
        val v = velas()
        val botones = BotonesFlotantes130.detectar(v)
        assertTrue(botones.map { it.indiceVela }.toSet()
            .containsAll(v.indices.toSet()))
        // Tambien con serie corta, pasadas y principal.
        val pocas = BotonesFlotantes130.detectar(velas(5))
        assertEquals((0..4).toSet(),
            pocas.map { it.indiceVela }.toSet())
        // Sin fuente no se inventan ETF, derivados, noticia,
        // exchange ni cartera fria.
        assertFalse(botones.any {
            it.tipo in BotonesFlotantes130
                .requierenFuenteExterna })
        assertTrue(BotonesFlotantes130.Tipo.values()
            .any { it.name == "BALLENA_A_CARTERA_FRIA" })
        assertTrue(BotonesFlotantes130.Tipo.values()
            .any { it.name == "ALGORITMOS_COMPRA" })
        assertTrue(BotonesFlotantes130.Tipo.values()
            .any { it.name == "APRENDIZAJE_VENTA" })
    }

    @Test fun organizadoSinEncimarConLineaASuVela() {
        val v = velas()
        val botones = BotonesFlotantes130.detectar(v) +
            listOf(
                BotonesFlotantes130.Boton130(35,
                    BotonesFlotantes130.Tipo.ALGORITMOS_COMPRA,
                    "sincronizado"),
                BotonesFlotantes130.Boton130(35,
                    BotonesFlotantes130.Tipo.IA_COMPRA,
                    "sincronizado"),
                BotonesFlotantes130.Boton130(10,
                    BotonesFlotantes130.Tipo.NOTICIA_VENTA,
                    "noticia real"))
        val colocaciones = BotonesFlotantes130.organizar136(
            botones = botones,
            centroX = { it * 28f + 14f },
            anclaY = { if (it.tipo.compra) 180f else 320f },
            anchoDe = { it.tipo.etiqueta.length * 11f + 26f },
            alto = 40f, anchoGrafico = 1008f,
            arriba = 0f, abajo = 520f, indiceSiempre = 35)
        assertEquals(botones.size, colocaciones.size)
        // Ninguna se encima con otra de su tanda ni con
        // las siempre visibles de la vela de la derecha.
        colocaciones.forEach { a ->
            colocaciones.filter { b -> b !== a &&
                (b.tanda == a.tanda ||
                    b.boton.indiceVela == 35) }
                .forEach { b ->
                    val solapa = a.x < b.x + b.ancho &&
                        a.x + a.ancho > b.x &&
                        a.y < b.y + b.alto &&
                        a.y + a.alto > b.y
                    assertFalse("solapa ${a.boton.tipo} " +
                        "con ${b.boton.tipo}", solapa)
                }
            // Linea a su vela: ancla en el centro de la vela.
            assertEquals(a.boton.indiceVela * 28f + 14f,
                a.anclaX, .01f)
        }
        assertTrue(colocaciones.filter {
            it.boton.indiceVela == 35 }
            .all { it.tanda == -1 && it.activa139 })
    }

    @Test fun horaRealCaeEnSuVela() {
        val v = velas()
        assertEquals(10, SincroniaVelas136
            .indiceVelaParaHora(v, 10 * 900_000L + 60_000L))
        assertEquals(35, SincroniaVelas136
            .indiceVelaParaHora(v, 35 * 900_000L + 60_000L))
        assertEquals(null, SincroniaVelas136
            .indiceVelaParaHora(v, -1L))
        assertEquals(null, SincroniaVelas136
            .indiceVelaParaHora(v, 40 * 900_000L))
    }

    @Test fun uiSincronizadaYVersion() {
        val grafico = leer("src/main/java/com/dujani/fenxi/" +
            "diseno/GraficoIndicadores121.kt")
        assertTrue(grafico.contains("organizar136"))
        assertTrue(grafico.contains("Linea senalando su vela"))
        assertTrue(grafico.contains("externas136"))
        val primitivas = leer("src/main/java/com/dujani/" +
            "fenxi/diseno/PrimitivasPantallasUi.kt")
        assertTrue(primitivas.contains(
            "SincroniaVelas136.externasDesdeEstado"))
        assertTrue(primitivas.contains("Algoritmos31.calcular"))
        assertTrue(primitivas.contains("AprendizajeAvanzado91"))
        assertTrue(primitivas.contains("Complemento128"))
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 141"))
        assertTrue(gradle.contains("1.4.4-fase140"))
    }
}
