// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.noticias.FilaPtr155
import com.dujani.fenxi.noticias.InformePtr155
import com.dujani.fenxi.noticias.impactoCongreso156
import com.dujani.fenxi.noticias.importeMaximo156
import com.dujani.fenxi.noticias.limpiarActivo156
import com.dujani.fenxi.noticias.parseFilasPtr155
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Fase 156: mismo formato clasificado en Congreso y
 * EDGAR, fechas e importes sin mezclar filas vecinas
 * (capturas de Dujani 2026-12-25 con NVDA repetido y
 * activo con fechas e importes de otras operaciones).
 */
class Fase156Test {

    private fun informe() = InformePtr155("20035402",
        "Hon. Lucia Kay Ms McBath", "GA07", "12/22/2026",
        2026, "https://example.invalid/20035402.pdf")

    @Test fun parcialSiguienteNoSePega156() {
        val filas = parseFilasPtr155(listOf(
            "SP | NVIDIA Corporation - Common Stock | P | 02/05/2026 | 02/28/2026 | $1,001 - $15,000",
            "(NVDA) |  [ST]",
            "SP | NVIDIA Corporation - Common Stock | S (partial) | 05/21/2025 | 05/31/2025 | $1,001 - $15,000",
            "(NVDA) |  [ST]"), informe())
        assertEquals(2, filas.size)
        assertEquals("COMPRA", filas[0].compraVenta)
        assertEquals("02/05/2026", filas[0].fechaOperacion)
        assertEquals(23, filas[0].diasAtraso)
        assertFalse(filas[0].activo.contains("05/21"))
        assertFalse(filas[0].activo.contains("$"))
        assertFalse(filas[0].activo.contains("partial"))
        assertEquals("VENTA PARCIAL", filas[1].compraVenta)
        assertEquals("05/21/2025", filas[1].fechaOperacion)
        assertEquals("NVDA", filas[1].ticker)
    }

    @Test fun limpiarActivo156QuitaMezcla() {
        val limpio = limpiarActivo156(
            "NVIDIA Corporation - Common Stock [ST] SP " +
                "NVIDIA Corporation - Common Stock S " +
                "(PARTIAL) 05/21/2025 05/31/2025 " +
                "$1,001 - $15,000 (NVDA) [ST] [ST]")
        assertFalse(limpio.contains("05/21"))
        assertFalse(limpio.contains("$"))
        assertFalse(limpio.contains("PARTIAL"))
        assertTrue(limpio.contains("(NVDA)"))
        assertEquals(1,
            Regex("\\[ST\\]").findAll(limpio).count())
    }

    @Test fun impactoCongreso156Declarado() {
        val fila = FilaPtr155("Hon. X", "SP",
            "NVIDIA (NVDA) [ST]", "NVDA", "ST", "COMPRA",
            "", "", "", "02/05/2026", "02/28/2026",
            "$1,001 - $15,000", 23, "1", "https://x",
            "12/22/2026")
        assertEquals(15000.0,
            importeMaximo156(fila.rangoImporte)!!, 0.0)
        val seguido = impactoCongreso156(fila, true, -8.72)
        val contexto = impactoCongreso156(fila, false, null)
        assertTrue(seguido > contexto)
        assertTrue(seguido in 0.5..10.0)
    }

    @Test fun tarjetaOficial156MismoFormato() {
        val raiz = File("src/main/java/com/dujani/fenxi")
        val tarjeta = File(raiz,
            "noticias/TarjetaOficial156.kt").readText()
        listOf("BarraSemaforo92", "IconoActivo43",
            "PUBLICÓ:", "DECLARA:",
            "CORRELACIÓN NOTICIA-PRECIO", "TONO ",
            "ENTRADA", "OBJETIVO", "STOP", "Spark43",
            "VER CONSENSO IA Y ALGORITMOS")
            .forEach { assertTrue(it, tarjeta.contains(it)) }
        val paneles = File(raiz,
            "noticias/SecCongreso155.kt").readText()
        assertTrue(paneles.split("TarjetaOficial156(")
            .size >= 4)
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("1.6.2-fase158"))
        assertTrue(gradle.contains("versionCode = 159"))
    }
}
