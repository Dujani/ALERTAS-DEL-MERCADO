// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ia.Mlc85
import com.dujani.fenxi.ia.Mlc87
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase90Test {
    @Test fun motivoFuenteEmparejada() {
        assertTrue(Mlc85.OPERATIVO99.contains("DESCARGABLE"))
        assertTrue(Mlc85.MOTIVO.contains("QWEN3"))
        assertTrue(Mlc85.OPERATIVO99.contains("SNAPDRAGON 8"))
    }

    @Test fun chipPrioritarioSeConserva() {
        assertTrue(Mlc87.clasificar("Qualcomm", "SM8750", "sun")
            == Mlc87.Variante.ELITE)
        val libs = Mlc87.libreriaPrioritaria(
            Mlc87.Chip("Qualcomm", "SM8750", "sun",
                Mlc87.Variante.ELITE), "qwen3_0_6b")
        assertTrue(libs.first().contains("elite"))
    }

    @Test fun botonActivoTalCual() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val selector = File(raiz,
            "src/main/java/com/dujani/fenxi/mercados/SelectorMercado.kt")
            .readText()
        // Icono a la izquierda, simbolo, nombre, precio y toca.
        assertTrue(selector.contains("IconoActivo43(def.simbolo, 52)"))
        assertTrue(selector.contains("Text(def.nombre"))
        assertTrue(selector.contains("precio43(def, q)"))
        assertTrue(selector.contains("TOCA PARA ELEGIR MERCADO"))
        assertTrue(selector.contains("alTocar = { verLista = !verLista }"))
    }

    @Test fun todosBotonesIgualesSinVertical() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(ruta: String) = File(raiz, ruta).readText()
        val primitivas = leer(
            "src/main/java/com/dujani/fenxi/diseno/PrimitivasPantallasUi.kt")
        // Chip, etiqueta, proximamente y dato: horizontal con
        // informacion completa (autoSize), nunca vertical.
        assertTrue(primitivas.split("softWrap = false").size >= 5)
        assertTrue(primitivas.contains("TextAutoSize"))
        val ambar = leer(
            "src/main/java/com/dujani/fenxi/diseno/PrimitivasCobreUi.kt")
        assertTrue(ambar.contains("heightIn(min ="))
        assertTrue(ambar.contains("maxLines = 2"))
        val cuerpo = leer(
            "src/main/java/com/dujani/fenxi/diseno/CuerpoTarjetasUi.kt")
        assertTrue(cuerpo.contains("heightIn(min = 50.dp)"))
    }

    @Test fun mercadosVerTodosBajoBuscador() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val pantalla = File(raiz,
            "src/main/java/com/dujani/fenxi/pantallas/PantallasPrincipales.kt")
            .readText()
        val p003 = pantalla.substring(
            pantalla.indexOf("fun P003"),
            pantalla.indexOf("fun P004"))
        // Buscador primero, VER TODOS debajo, sin filtros.
        assertTrue(p003.indexOf("Buscador43") <
            p003.indexOf("VER TODOS LOS MERCADOS"))
        assertTrue(!p003.contains("listOf(\"Todos\""))
        assertTrue(!p003.contains("filtro =="))
        assertTrue(!p003.contains("var filtro"))
        // Lista fija solo 5+5 y buscador funcional.
        assertTrue(p003.contains("ListasAlcistasBajistas88"))
        assertTrue(p003.contains("def.simbolo.contains(busqueda"))
    }

    @Test fun botonCompraVentaDerecha() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val pantalla = File(raiz,
            "src/main/java/com/dujani/fenxi/pantallas/PantallasPrincipales.kt")
            .readText()
        assertTrue(pantalla.contains("↑ COMPRA / LARGO"))
        assertTrue(pantalla.contains("↓ VENTA / CORTO"))
        assertTrue(pantalla.contains(
            "color = if (senal.alcista) Verde43 else Rojo43"))
    }

    @Test fun miedoGraficoTemporalidades() {
        assertTrue(com.dujani.fenxi.pantallas.MiedoGrafico90
            .temporalidades.containsAll(
                listOf("3MESES", "6MESES", "12MESES")))
        assertTrue(com.dujani.fenxi.pantallas.MiedoGrafico90
            .dias("3MESES") == 90)
        assertTrue(com.dujani.fenxi.pantallas.MiedoGrafico90
            .dias("6MESES") == 180)
        assertTrue(com.dujani.fenxi.pantallas.MiedoGrafico90
            .dias("12MESES") == 360)
        assertTrue(com.dujani.fenxi.pantallas.MiedoGrafico90
            .zona(20) == "MIEDO")
        assertTrue(com.dujani.fenxi.pantallas.MiedoGrafico90
            .zona(50) == "NEUTRAL")
        assertTrue(com.dujani.fenxi.pantallas.MiedoGrafico90
            .zona(80) == "CODICIA")
        val velas = com.dujani.fenxi.pantallas.MiedoGrafico90
            .velas((1..90).map { it % 100 }, 30)
        assertTrue(velas.size == 30)
    }

    @Test fun algoritmos31en10Apartados() {
        val serie = (1..160).map { 100.0 + it * 0.35 +
            kotlin.math.sin(it / 5.0) * 3 }
        val velas = serie.mapIndexed { i, cierre ->
            com.dujani.fenxi.graficas.Vela(i.toLong(),
                cierre - 0.5, cierre + 1.0, cierre - 1.0,
                cierre, 1000.0 + i * 10)
        }
        val otras = listOf(
            (1..160).map { 50.0 + it * 0.2 },
            (1..160).map { 80.0 - it * 0.1 },
            (1..160).map { 30.0 + it * 0.15 })
        val resultados = com.dujani.fenxi.analisis
            .Algoritmos31.calcular(serie, velas, 65, otras)
        assertTrue(resultados.size == 50)
        assertTrue(resultados.all {
            it.puntuacion == null ||
                it.puntuacion in -100.0..100.0 })
        val ap = com.dujani.fenxi.analisis
            .Algoritmos31.apartados(resultados, serie)
        assertTrue(ap.probabilidadFinal != null)
        assertTrue(ap.decision.isNotBlank())
        assertTrue(ap.motivoPrincipal.isNotBlank())
        val vacio = com.dujani.fenxi.analisis
            .Algoritmos31.calcular(emptyList(), emptyList())
        assertTrue(vacio.size == 50)
        assertTrue(vacio.all { it.puntuacion == null })
    }

    @Test fun version90() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(Regex("versionCode = (\\d+)").find(gradle)!!
            .groupValues[1].toInt() >= 92)
        assertTrue(gradle.contains("1.7.5-fase171"))
    }
}
