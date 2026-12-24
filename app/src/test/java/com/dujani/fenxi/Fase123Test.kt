// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.mercados.Listas88
import com.dujani.fenxi.mercados.SelectorMercadoCore
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.nucleo.Quote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase123Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    private fun def(id: String) = AssetDef(
        id, id.uppercase(), id, Categoria.ACCIONES,
        "Yahoo Finance", id.uppercase())

    @Test fun bajistasSoloBajistasSegunSenalTarjeta() {
        // Captura MSTR: variacion -15.02 % pero serie
        // subiendo fuerte = senal alcista COMPRA/LARGO;
        // no debe salir en BAJISTAS.
        val serieSube = (1..48).map { 50.0 + it * 0.5 }
        val serieBaja = (1..48).map { 100.0 - it * 0.5 }
        val defs = listOf(def("mstr"), def("xrp"), def("sol"))
        val quotes = mapOf(
            "mstr" to Quote("mstr", 65.9, -15.02, serieSube,
                "Yahoo Finance", 0L),
            "xrp" to Quote("xrp", 0.8, -13.76, serieBaja,
                "Yahoo Finance", 0L),
            "sol" to Quote("sol", 60.27, -13.45, serieBaja,
                "Yahoo Finance", 0L))
        val alc = Listas88.alcistas(defs, quotes)
        val baj = Listas88.bajistas(defs, quotes)
        assertTrue(alc.any { it.id == "mstr" })
        assertTrue(baj.none { it.id == "mstr" })
        assertTrue(baj.all { it.id != "mstr" })
        assertEquals(defs.size, alc.size + baj.size)
    }

    @Test fun numeroRealTodosLosMercados() {
        val universo = SelectorMercadoCore.universo71()
            .map { it.second }
            .distinctBy { it.simbolo.uppercase() }
        // Todo el mercado seguido, no solo 15 de cerca.
        assertTrue(universo.size > 60)
        val pantallas = leer(
            "src/main/java/com/dujani/fenxi/pantallas/" +
                "PantallasPrincipales.kt")
        assertTrue(pantallas.contains(
            "\"MERCADOS SEGUIDOS\", \"\${universo.size}\""))
        assertTrue(pantallas.contains("CON COTIZACIÓN REAL DE"))
        assertTrue(pantallas.contains("SIN RESPUESTA: "))
    }

    @Test fun fuentesReintentoYDeclaradas() {
        val red = leer(
            "src/main/java/com/dujani/fenxi/datos/" +
                "BaseDatosLocal.kt")
        assertTrue(red.contains("Fase 123: una fuente que falla"))
        assertTrue(red.contains("Thread.sleep(1500)"))
    }

    @Test fun version123() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 130"))
        assertTrue(gradle.contains("1.3.3-fase129"))
    }
}
