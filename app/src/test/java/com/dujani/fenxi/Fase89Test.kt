// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ia.Mlc85
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase89Test {
    @Test fun qwen3ConBuildOficial() {
        val q06 = Mlc85.catalogo.first { it.nombre == "QWEN3 0.6B" }
        val q17 = Mlc85.catalogo.first { it.nombre == "QWEN3 1.7B" }
        assertTrue(q06.repoHf!!.contains("Qwen3-0.6B"))
        assertTrue(q17.repoHf!!.contains("Qwen3-1.7B"))
    }

    @Test fun detalleHorizontalGraficaVisible() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val selector = File(raiz,
            "src/main/java/com/dujani/fenxi/mercados/SelectorMercado.kt")
            .readText()
        assertTrue(selector.contains("softWrap = false"))
        val grafica = File(raiz,
            "src/main/java/com/dujani/fenxi/diseno/PrimitivasPantallasUi.kt")
            .readText()
        // Fase 121: grafica con indicadores de la imagen,
        // mas alta con volumen/RSI/MACD dentro del contorno.
        assertTrue(grafica.contains("GraficoIndicadores121"))
        // Boton COMPRA/LARGO y VENTA/CORTO sin modificar.
        val principal = File(raiz,
            "src/main/java/com/dujani/fenxi/pantallas/PantallasPrincipales.kt")
            .readText()
        assertTrue(principal.contains("↑ COMPRA / LARGO"))
        assertTrue(principal.contains("↓ VENTA / CORTO"))
    }

    @Test fun version89() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(Regex("versionCode = (\\d+)").find(gradle)!!
            .groupValues[1].toInt() >= 91)
        assertTrue(gradle.contains("1.6.9-fase165"))
    }
}
