// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ia.Mlc85
import com.dujani.fenxi.ia.Mlc87
import org.junit.Assert.*
import org.junit.Test

class Fase100Test {
    @Test fun catalogoConSlugYLibreriaPorModelo() {
        assertEquals(6, Mlc85.catalogo.size)
        assertEquals(6, Mlc85.catalogo.map { it.slug }.toSet().size)
        assertTrue(Mlc85.catalogo.all {
            it.slug.isNotBlank() && it.modelLib.isNotBlank() })
        assertTrue(Mlc85.OPERATIVO100.contains("DESCARGADA CON EL MODELO"))
        assertTrue(Mlc85.MOTIVO.startsWith("PRÓXIMAMENTE"))
    }

    @Test fun manifiestoLibreriasPorModelo() {
        val sha = "a".repeat(64)
        val json = """{"motores":[],"modelos":[
            {"modelo":"Phi","slug":"phi-3-5-mini",
             "model_lib":"phi35mini_q4f16_0",
             "chip":"elite adreno generica",
             "url":"https://example.com/libmlc-phi-3-5-mini.so",
             "sha256":"$sha","bytes":12345},
            {"slug":"malo","url":"http://x","sha256":"corto"}]}"""
        val libs = Mlc87.parseLibrerias(json)
        assertEquals(1, libs.size)
        assertEquals("phi-3-5-mini", libs[0].slug)
        assertEquals(12345L, libs[0].bytes)
    }
}
