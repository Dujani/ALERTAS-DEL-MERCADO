// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.Indicadores121
import com.dujani.fenxi.graficas.Sincronia129
import com.dujani.fenxi.graficas.Vela
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase129Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    private fun vela(t: Long, cierre: Double,
                     volumen: Double = 0.0) = Vela(
        t, cierre, cierre + 1, cierre - 1, cierre, volumen)

    @Test fun fusionConservaVelaActivaYVolumenReal() {
        val vistas = listOf(vela(1, 100.0, 10.0),
            vela(2, 105.0, 3.0))
        // La fuente trae la vela 2 con mas volumen real pero
        // cierre anterior al precio en vivo visto (105).
        val deFuente = listOf(vela(1, 100.0, 10.0),
            vela(2, 103.0, 40.0), vela(3, 104.0, 5.0))
        val fusion = Sincronia129.fusionarVelas(vistas, deFuente)
        assertEquals(3, fusion.size)
        val v2 = fusion.first { it.tiempoEn == 2L }
        assertEquals(105.0, v2.cierre, 0.001)
        assertEquals(40.0, v2.volumen, 0.001)
        assertTrue(v2.maximo >= 106.0)
        // Sin descarga nueva no se pierde lo visto.
        assertEquals(vistas,
            Sincronia129.fusionarVelas(vistas, emptyList()))
    }

    @Test fun porcentajeCompraLibroReal() {
        val libro = listOf(
            Indicadores121.NivelLibro(100.0, 3.0, true),
            Indicadores121.NivelLibro(101.0, 1.0, false))
        val pct = Sincronia129.porcentajeCompraLibro(libro)
        assertTrue(pct != null && pct > 70 && pct < 80)
        assertNull(Sincronia129.porcentajeCompraLibro(
            emptyList()))
    }

    @Test fun refrescosSincronizados() {
        assertEquals(3_000L, Sincronia129.refrescoPrecioMs)
        assertEquals(5_000L, Sincronia129.refrescoLibroMs)
        assertEquals(15_000L, Sincronia129.refrescoVelasMs)
        val primitivas = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "PrimitivasPantallasUi.kt")
        // Temporalidad nueva descarga sus velas y el bucle
        // sigue refrescando, no solo con la lista vacia.
        assertTrue(primitivas.contains(
            "remember(def?.id, tiempo)"))
        assertTrue(primitivas.contains("fusionarVelas"))
        // Fase 138: el texto SINCRONIZADO ya no se
        // muestra; la sincronizacion sigue por dentro.
        assertFalse(primitivas.contains(
            "\"SINCRONIZADO \${horaSegundos129"))
        val grafico = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "GraficoIndicadores121.kt")
        assertTrue(grafico.contains("valor129"))
        assertTrue(grafico.contains("COMPRA"))
        val algoritmos = leer(
            "src/main/java/com/dujani/fenxi/analisis/" +
                "Algoritmos31.kt")
        assertTrue(algoritmos.contains("ultimaVela129"))
        assertTrue(algoritmos.contains("ultimaPublicacionEn"))
    }

    @Test fun version129() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 159"))
        assertTrue(gradle.contains("1.6.2-fase158"))
    }
}
