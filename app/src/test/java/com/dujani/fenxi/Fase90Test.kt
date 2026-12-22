// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ia.Mlc85
import com.dujani.fenxi.ia.Mlc87
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase90Test {
    @Test fun motivoFuenteEmparejada() {
        assertTrue(Mlc85.MOTIVO.contains("DESDE FUENTE"))
        assertTrue(Mlc85.MOTIVO.contains("EMPAREJADOS"))
        assertTrue(Mlc85.MOTIVO.contains("ACTUALIZABLE"))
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

    @Test fun version90() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(Regex("versionCode = (\\d+)").find(gradle)!!
            .groupValues[1].toInt() >= 92)
        assertTrue(gradle.contains("1.1.75"))
    }
}
