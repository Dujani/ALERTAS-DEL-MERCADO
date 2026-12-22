// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.mercados.Listas88
import com.dujani.fenxi.mercados.Mercados54
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.nucleo.Quote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase88Test {
    private fun def(id: String) = AssetDef(
        id, id.uppercase(), id, Categoria.ACCIONES,
        "Yahoo Finance", id.uppercase())
    private fun q(id: String, v: Double) = Quote(
        id, 100.0, v, emptyList(), "Yahoo Finance", 0L)

    @Test fun listas5y5RotanTodosSinImportarPorcentaje() {
        val defs = (1..12).map { def("a$it") } +
            (1..7).map { def("b$it") }
        val quotes = (1..12).associate { "a$it" to q("a$it", it * 0.1) } +
            (1..7).associate { "b$it" to q("b$it", -it * 0.1) }
        val alc = Listas88.alcistas(defs, quotes)
        val baj = Listas88.bajistas(defs, quotes)
        assertEquals(12, alc.size); assertEquals(7, baj.size)
        assertEquals(5, Listas88.pagina(alc, 0).size)
        assertEquals(5, Listas88.pagina(alc, 1).size)
        assertEquals(2, Listas88.pagina(alc, 2).size)
        // Rota y vuelve: recorre todos sin importar el %.
        assertEquals(Listas88.pagina(alc, 0), Listas88.pagina(alc, 3))
        assertEquals(10_000L, Listas88.ROTACION_MS)
    }

    @Test fun empresasListaAmpliaConMetaYNetflix() {
        val acciones = Mercados54.porTitulo("ACCIONES").activos
        assertTrue(acciones.size >= 60)
        assertTrue(acciones.any { it.simbolo == "META" })
        assertTrue(acciones.any { it.simbolo == "NFLX" })
    }

    @Test fun version88() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(Regex("versionCode = (\\d+)").find(gradle)!!.groupValues[1].toInt() >= 90)
        assertTrue(gradle.contains("versionName"))
        val selector = File(raiz,
            "src/main/java/com/dujani/fenxi/mercados/SelectorMercado.kt")
            .readText()
        assertTrue(selector.contains("buscarTradicional"))
        assertTrue(selector.contains("buscarCripto"))
    }
}
