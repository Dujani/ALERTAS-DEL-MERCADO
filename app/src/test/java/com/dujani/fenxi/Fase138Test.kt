// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.BotonesFlotantes130
import com.dujani.fenxi.graficas.VelaOHLCV
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase138Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    @Test fun verdesArribaRojasAbajoSinEncimar() {
        val velas = (0 until 36).map { i ->
            val c = 100.0 + (i % 5) * .4
            if (i % 2 == 0) VelaOHLCV(i * 900_000L, c,
                c + .6, c - .6, c + .2, 100.0)
            else VelaOHLCV(i * 900_000L, c + .2, c + .6,
                c - .6, c, 100.0)
        }
        val botones = BotonesFlotantes130.detectar(velas)
        val alto = 24f
        val colocaciones = BotonesFlotantes130.organizar136(
            botones = botones,
            centroX = { it * 28f + 14f },
            anclaY = { if (it.tipo.compra) 180f else 320f },
            anchoDe = { it.tipo.etiqueta.length * 6.6f + 15.6f },
            alto = alto, anchoGrafico = 1008f,
            arriba = 0f, abajo = 520f, indiceSiempre = 35)
        assertEquals(botones.size, colocaciones.size)
        colocaciones.forEach { c ->
            if (c.boton.tipo.compra)
                assertTrue("verde abajo ${c.boton.tipo}",
                    c.y + c.alto <= 260f + .01f)
            else assertTrue("roja arriba ${c.boton.tipo}",
                c.y >= 260f - .01f)
            colocaciones.filter { b -> b !== c &&
                (b.tanda == c.tanda ||
                    b.boton.indiceVela == 35) }
                .forEach { b ->
                    assertFalse(c.x < b.x + b.ancho &&
                        c.x + c.ancho > b.x &&
                        c.y < b.y + b.alto &&
                        c.y + c.alto > b.y)
                }
        }
    }

    @Test fun letraPequenaYTextoOcultoYVersion() {
        val grafico = leer("src/main/java/com/dujani/fenxi/" +
            "diseno/GraficoIndicadores121.kt")
        assertTrue(grafico.contains(".018f * .60f"))
        assertTrue(grafico.contains("coerceIn(9f, 13.8f)"))
        val primitivas = leer("src/main/java/com/dujani/" +
            "fenxi/diseno/PrimitivasPantallasUi.kt")
        assertFalse(primitivas.contains("VELAS REALES ·"))
        assertFalse(primitivas.contains(
            "INDICADORES, ALGORITMOS Y NOTICIAS CON"))
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 148"))
        assertTrue(gradle.contains("1.5.1-fase147"))
    }
}
