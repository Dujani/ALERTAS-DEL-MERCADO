// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.Indicadores121
import com.dujani.fenxi.graficas.MapaCalor146
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase146Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    private fun nivel(precio: Double, cantidad: Double,
                      compra: Boolean) =
        Indicadores121.NivelLibro(precio, cantidad, compra)

    @Test fun neutroAmarilloEquilibrioNoVacio() {
        // Fila equilibrada compra/venta = NEUTRO; fila sin
        // liquidez no aparece (el vacio no es neutro).
        val libro = listOf(
            nivel(100.0, 1.0, true),
            nivel(100.0, 1.0, false),
            nivel(110.0, 2.0, true),
            nivel(90.0, 2.0, false))
        val a = MapaCalor146.analizar(libro, 80.0, 120.0,
            filas = 4, precioActual = 100.0)
        assertTrue(a.filas.any {
            it.tipo == MapaCalor146.Tipo.NEUTRO })
        assertTrue(a.filas.any {
            it.tipo == MapaCalor146.Tipo.COMPRA })
        assertTrue(a.filas.any {
            it.tipo == MapaCalor146.Tipo.VENTA })
        assertTrue(a.filas.all { it.totalUsd > 0 })
        assertTrue(a.filas.size < 4)
        // Sin libro no se inventa mapa.
        val sin = MapaCalor146.analizar(emptyList(),
            80.0, 120.0)
        assertTrue(sin.filas.isEmpty())
        assertNull(sin.desequilibrioPonderado)
        assertNull(sin.compraPctPonderado)
    }

    @Test fun ponderadoPorCercaniaAlPrecio() {
        // Venta enorme lejana y compra cercana: el total
        // crudo diria venta, el ponderado manda la
        // liquidez que el precio toca ya.
        val libro = listOf(
            nivel(99.0, 1.0, true),
            nivel(101.0, 0.1, false),
            nivel(200.0, 100.0, false))
        val d = MapaCalor146.desequilibrioPonderado(
            libro, precioActual = 100.0,
            rangoVisible = 40.0)
        assertTrue(d != null && d > 0)
        assertEquals(100.0,
            MapaCalor146.precioMedio(listOf(
                nivel(99.0, 1.0, true),
                nivel(101.0, 1.0, false))) ?: -1.0, 0.001)
        assertNull(MapaCalor146.precioMedio(
            listOf(nivel(99.0, 1.0, true))))
    }

    @Test fun muroCambioYAbsorcionProbable() {
        val antes = listOf(
            nivel(100.0, 10.0, true),
            nivel(102.0, 0.1, false),
            nivel(98.0, 0.1, true),
            nivel(104.0, 0.1, false),
            nivel(96.0, 0.1, true))
        val ahora = listOf(
            nivel(100.0, 2.0, true),
            nivel(102.0, 0.1, false),
            nivel(98.0, 0.1, true),
            nivel(104.0, 0.1, false),
            nivel(96.0, 0.1, true))
        val a = MapaCalor146.analizar(ahora, 90.0, 110.0,
            filas = 10, anterior = antes,
            precioActual = 100.0)
        val filaMuro = a.filas.maxByOrNull { it.totalUsd }
        assertTrue(filaMuro != null && filaMuro.muro)
        assertTrue(filaMuro!!.cambioRelativo != null &&
            filaMuro.cambioRelativo!! < -0.5)
        assertTrue(filaMuro.absorcionProbable)
        // Sin foto anterior no se inventa absorcion.
        val sinAntes = MapaCalor146.analizar(ahora,
            90.0, 110.0, filas = 10, precioActual = 100.0)
        assertFalse(sinAntes.filas.any {
            it.absorcionProbable })
        assertTrue(sinAntes.filas.all {
            it.cambioRelativo == null })
    }

    @Test fun uiNeutroAmarilloResplandorSinArribaAbajo() {
        val grafico = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "GraficoIndicadores121.kt")
        assertTrue(grafico.contains("MapaCalor146.analizar"))
        assertTrue(grafico.contains(
            "MapaCalor146.Tipo.NEUTRO"))
        assertTrue(grafico.contains("0xFFF5C542"))
        assertTrue(grafico.contains("Brush.radialGradient"))
        assertTrue(grafico.contains("absorcionProbable"))
        assertTrue(grafico.contains("fila.muro"))
        // Ya no el resplandor fijo verde arriba/rojo abajo
        // de la fase 134: manda la liquidez de cada precio.
        assertFalse(grafico.contains("arriba verde"))
        assertFalse(grafico.contains("abajo rojo"))
        val primitivas = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "PrimitivasPantallasUi.kt")
        assertTrue(primitivas.contains("libroAnterior146"))
        assertTrue(primitivas.contains(
            "Sincronia129.refrescoLibroMs"))
    }

    @Test fun version146() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 165"))
        assertTrue(gradle.contains("1.6.8-fase164"))
    }
}
