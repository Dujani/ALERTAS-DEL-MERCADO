// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.BotonesFlotantes130
import com.dujani.fenxi.graficas.Indicadores121
import com.dujani.fenxi.graficas.VelaOHLCV
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase130Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    private fun base(n: Int = 30): MutableList<VelaOHLCV> =
        (0 until n).map { i ->
            val c = 100.0 + (i % 3) * .2
            VelaOHLCV(i.toLong(), c, c + .6, c - .6, c + .2, 100.0)
        }.toMutableList()

    @Test fun compraBallenaPorVolumenReal() {
        val velas = base()
        velas[29] = VelaOHLCV(29, 100.0, 103.2, 99.8, 103.0, 500.0)
        val botones = BotonesFlotantes130.detectar(velas)
        assertTrue(botones.any {
            it.tipo == BotonesFlotantes130.Tipo.COMPRA_BALLENA &&
                it.indiceVela == 29 })
    }

    @Test fun ventaInstitucionalYMinorista() {
        val velas = base()
        velas[28] = VelaOHLCV(28, 103.0, 103.2, 100.0, 100.2, 300.0)
        velas[29] = VelaOHLCV(29, 100.0, 102.2, 99.8, 102.0, 150.0)
        val tipos = BotonesFlotantes130.detectar(velas)
            .map { it.tipo }
        assertTrue(BotonesFlotantes130.Tipo
            .VENTA_INSTITUCIONAL in tipos)
        assertTrue(BotonesFlotantes130.Tipo
            .COMPRA_MINORISTA in tipos)
    }

    @Test fun sinFuenteExternaNoSeInventa() {
        val botones = BotonesFlotantes130.detectar(base())
        assertFalse(botones.any {
            it.tipo in BotonesFlotantes130
                .requierenFuenteExterna })
        val conFuente = BotonesFlotantes130.detectar(base(),
            externas = listOf(BotonesFlotantes130
                .SenalExterna130(
                    BotonesFlotantes130.Tipo.FONDOS_ETF_COMPRA,
                    29, "fuente real de prueba")))
        assertTrue(conFuente.any {
            it.tipo == BotonesFlotantes130.Tipo
                .FONDOS_ETF_COMPRA })
    }

    @Test fun ballenaEnLibroReal() {
        val libro = listOf(
            Indicadores121.NivelLibro(100.0, 100.0, true),
            Indicadores121.NivelLibro(101.0, 1.0, false),
            Indicadores121.NivelLibro(99.0, 1.0, true))
        val botones = BotonesFlotantes130.detectar(base(), libro)
        assertTrue(botones.any {
            it.tipo == BotonesFlotantes130.Tipo.COMPRA_BALLENA })
    }

    @Test fun dibujoFlotanteYVersion130() {
        val grafico = leer("src/main/java/com/dujani/fenxi/" +
            "diseno/GraficoIndicadores121.kt")
        assertTrue(grafico.contains("botones130"))
        assertTrue(grafico.contains("6_000L"))
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 162"))
        assertTrue(gradle.contains("1.6.5-fase161"))
    }
}
