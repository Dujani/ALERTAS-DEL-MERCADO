// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.BotonesFlotantes130
import com.dujani.fenxi.graficas.VelaOHLCV
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase139Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    private fun colocaciones():
        List<BotonesFlotantes130.Colocacion136> {
        val velas = (0 until 36).map { i ->
            val c = 100.0 + (i % 5) * .4
            if (i % 2 == 0) VelaOHLCV(i * 900_000L, c,
                c + .6, c - .6, c + .2, 100.0)
            else VelaOHLCV(i * 900_000L, c + .2, c + .6,
                c - .6, c, 100.0)
        }
        val botones = BotonesFlotantes130.detectar(velas) +
            BotonesFlotantes130.Boton130(35,
                BotonesFlotantes130.Tipo.FONDOS_ETF_COMPRA,
                "fuente real")
        return BotonesFlotantes130.organizar136(
            botones = botones,
            centroX = { it * 28f + 14f },
            anclaY = { if (it.tipo.compra) 180f else 320f },
            anchoDe = { it.tipo.etiqueta.length * 6.6f + 15.6f },
            alto = 24f, anchoGrafico = 1008f,
            arriba = 0f, abajo = 520f, indiceSiempre = 35)
    }

    @Test fun terciosDerechaMedioIzquierdaSinEncimar() {
        val colocaciones = colocaciones()
        // Primera vuelta: tanda 0 derecho, 1 medio,
        // 2 izquierdo; ninguna ventana fuera de su tercio.
        colocaciones.filter { !it.activa139 }.forEach { c ->
            assertEquals(c.tercio139, c.tanda % 3)
            val fisico = 2 - c.tercio139
            assertTrue(c.x >= fisico * 336f - .01f)
            assertTrue(c.x + c.ancho <=
                (fisico + 1) * 336f + .01f)
            if (c.boton.tipo.compra)
                assertTrue(c.y + c.alto <= 260f + .01f)
            else assertTrue(c.y >= 260f - .01f)
        }
        assertTrue(colocaciones.any { it.tanda == 0 })
        assertTrue(colocaciones.any { it.tanda == 1 })
        assertTrue(colocaciones.any { it.tanda == 2 })
        colocaciones.forEach { a ->
            colocaciones.filter { b -> b !== a &&
                (b.tanda == a.tanda || b.activa139) }
                .forEach { b ->
                    assertFalse(a.x < b.x + b.ancho &&
                        a.x + a.ancho > b.x &&
                        a.y < b.y + b.alto &&
                        a.y + a.alto > b.y)
                }
        }
    }

    @Test fun velaActivaIntermitenteSinTercios() {
        val activas = colocaciones().filter { it.activa139 }
        assertTrue(activas.isNotEmpty())
        assertTrue(activas.all {
            it.boton.indiceVela == 35 && it.tanda == -1 })
        assertTrue(activas.any {
            it.boton.tipo ==
                BotonesFlotantes130.Tipo.FONDOS_ETF_COMPRA })
        // Ni la vela activa plana se queda sin aviso.
        val planas = (0 until 15).map {
            VelaOHLCV(it * 60_000L, 100.0, 100.0, 100.0,
                100.0, 10.0) }
        assertTrue(BotonesFlotantes130.detectar(planas)
            .any { it.indiceVela == 14 })
        val grafico = leer("src/main/java/com/dujani/fenxi/" +
            "diseno/GraficoIndicadores121.kt")
        assertTrue(grafico.contains("ahora139 % 10_000L"))
        assertTrue(grafico.contains("it.activa139"))
        assertTrue(grafico.contains(
            "Primero todas las lineas, detras"))
    }

    @Test fun notificacionSinNegroYPersistenteOculta() {
        val notif = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/Notificaciones111.kt")
        assertTrue(notif.contains(
            "sin fondo negro y sin contorno azul arriba"))
        assertTrue(notif.contains(
            "Unico contorno: alrededor de la notificacion"))
        assertFalse(notif.contains("0xFF05080A"))
        val segundo = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/SegundoPlano98.kt")
        assertTrue(segundo.contains("vigilancia_oculta139"))
        assertTrue(segundo.contains("IMPORTANCE_MIN"))
        assertTrue(segundo.contains("setSilent(true)"))
        assertFalse(segundo.contains(
            "manager?.notify(SegundoPlano98.NOTIF_ID"))
        assertFalse(segundo.contains(
            "Notificaciones111.aplicar(ctx,"))
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 164"))
        assertTrue(gradle.contains("1.6.7-fase163"))
    }
}
