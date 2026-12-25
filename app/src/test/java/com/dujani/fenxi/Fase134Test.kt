// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.BotonesFlotantes130
import com.dujani.fenxi.graficas.VelaOHLCV
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase134Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    @Test fun todasLasVelasConQuienCompraOVende() {
        // 36 velas visibles, la primera de la derecha bajista
        // con volumen normal: antes no salia ningun cuadrito
        // en la mayoria y la UI recortaba a los ultimos 6.
        val velas = (0 until 36).map { i ->
            val c = 100.0 + (i % 4) * .3
            if (i % 2 == 0)
                VelaOHLCV(i.toLong(), c, c + .5, c - .5,
                    c + .15, 100.0)
            else VelaOHLCV(i.toLong(), c + .15, c + .5,
                c - .5, c, 100.0)
        }
        val botones = BotonesFlotantes130.detectar(velas)
        val conBoton = botones.map { it.indiceVela }.toSet()
        assertTrue(conBoton.containsAll(velas.indices.toSet()))
        assertTrue(botones.any { it.indiceVela == 35 &&
            it.tipo == BotonesFlotantes130.Tipo
                .VENTA_MINORISTA })
        // Todos los tipos enlistados existen; los de fuente
        // externa no se inventan sin fuente.
        assertTrue(BotonesFlotantes130.Tipo.values().size >= 24)
        assertFalse(botones.any { it.tipo in
            BotonesFlotantes130.requierenFuenteExterna })
    }

    @Test fun uiTodasLasVelasYMapaArribaVerdeAbajoRojo() {
        val grafico = leer("src/main/java/com/dujani/fenxi/" +
            "diseno/GraficoIndicadores121.kt")
        assertFalse(grafico.contains(".takeLast(6)"))
        assertTrue(grafico.contains("ciclo134"))
        // Fase 146: ya no resplandor fijo verde arriba y
        // rojo abajo; manda la liquidez de cada precio.
        assertTrue(grafico.contains("MapaCalor146"))
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 150"))
        assertTrue(gradle.contains("1.5.3-fase149"))
    }
}
