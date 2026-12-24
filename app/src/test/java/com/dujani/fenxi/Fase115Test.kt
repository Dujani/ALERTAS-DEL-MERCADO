// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.puntuacionZ
import com.dujani.fenxi.ia.rsi
import com.dujani.fenxi.ia.serieEma
import com.dujani.fenxi.nucleo.MotorRust115
import com.dujani.fenxi.nucleo.NewsItem
import com.dujani.fenxi.noticias.RelevanciaNoticias114
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Fase 115: Rust puntos 1 a 4. En JVM corre el respaldo
 * Kotlin con la misma matematica; la libreria Rust se
 * prueba con cargo test en CI y va dentro de la APK.
 */
class Fase115Test {
    @Test fun punto1AlgoritmosMediaDesviacion() {
        val (m, d) = MotorRust115.mediaDesviacion(
            listOf(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0))
        assertEquals(5.0, m, 1e-9)
        assertEquals(2.0, d, 1e-9)
        assertEquals(0.0 to 0.0,
            MotorRust115.mediaDesviacion(emptyList()))
    }

    @Test fun punto2CalculosCorrelacionEmaRsi() {
        val a = (0 until 30).map { it.toDouble() }
        val b = a.map { it * 2 + 1 }
        assertEquals(1.0, MotorRust115.correlacion(a, b)!!, 1e-9)
        assertNull(MotorRust115.correlacion(
            a.take(10), b.take(10)))
        val cierres = (1..30).map { it.toDouble() }
        val ema = serieEma(cierres, 12)
        assertEquals(19, ema.size)
        assertEquals(6.5, ema.first(), 1e-9)
        assertEquals(100.0, rsi(cierres, 14)!!, 1e-9)
        assertEquals(50.0, rsi(List(30) { 10.0 }, 14)!!, 1e-9)
        assertNull(rsi(cierres.take(10), 14))
    }

    @Test fun punto3NoticiasFiltradoFrontera() {
        assertTrue(MotorRust115.contienePalabra(
            "el futbol de hoy", listOf("futbol")))
        assertFalse(MotorRust115.contienePalabra(
            "futbolero total", listOf("futbol")))
        assertFalse(MotorRust115.contienePalabra(
            "goleada historica", listOf("gol")))
        fun noticia(titulo: String) = NewsItem(
            titulo = titulo, enlace = "https://e.com/" +
                titulo.hashCode(), fuente = "BBC Mundo",
            idioma = "ES", categoria = "Mercados",
            publicadoEn = 1L, resumen = "")
        assertFalse(RelevanciaNoticias114.afectaMercado(
            noticia("El futbol gana el partido de la liga")))
        assertTrue(RelevanciaNoticias114.afectaMercado(
            noticia("Kraken salida a bolsa y tokeniza acciones")))
    }

    @Test fun punto4VigilanciaPuntuacionZ() {
        val z = puntuacionZ(listOf(1.0, 2.0, 3.0, 4.0, 5.0), 5.0)
        assertEquals(2.0 / sqrt(2.0), z!!, 1e-9)
        assertNull(puntuacionZ(listOf(1.0, 2.0, 3.0), 3.0))
        assertNull(puntuacionZ(List(6) { 3.0 }, 3.0))
        assertTrue(abs(z) > 1.0)
    }

    @Test fun cierresMemoriaPatronesYSinAcentos() {
        assertEquals("futbol y bienestar nandu",
            MotorRust115.sinAcentos("Fútbol y BIENESTAR ñandú"))
        val historial = (1..12).joinToString("---\n") {
            "Error: java.lang.OutOfMemoryError: x\n" }
        val recortado = com.dujani.fenxi.seguridad
            .RegistroCierre113.recortarHistorial(historial)
        assertEquals(10, recortado.split("---").size)
        assertTrue(com.dujani.fenxi.seguridad.RegistroCierre113
            .patron(recortado).contains("OutOfMemoryError x10"))
        assertEquals("SIN CIERRES REGISTRADOS",
            com.dujani.fenxi.seguridad.RegistroCierre113.patron(""))
    }

    @Test fun nucleoRustYCableadoEnCi() {
        val raiz = File("").absoluteFile
        val repo = if (File(raiz, "rust").exists()) raiz
            else raiz.parentFile
        val lib = File(repo,
            "rust/fenxi-core/src/lib.rs").readText()
        assertTrue(lib.contains("Java_com_dujani_fenxi_nucleo_" +
            "MotorRust115_mediaDesviacionRust"))
        assertTrue(lib.contains("contiene_palabra"))
        assertTrue(lib.contains("puntuacion_z"))
        val ci = File(repo,
            ".github/workflows/build.yml").readText()
        assertTrue(ci.contains("fenxi-core"))
        assertTrue(ci.contains("libfenxi_rust.so"))
        assertTrue(ci.contains("cargo test"))
    }
}
